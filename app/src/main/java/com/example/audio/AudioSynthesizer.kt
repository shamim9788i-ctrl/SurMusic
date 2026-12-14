package com.example.audio

import com.example.data.model.Song
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object AudioSynthesizer {

  private const val SAMPLE_RATE = 16000
  private const val TABLE_SIZE = 4096
  private const val TABLE_MASK = TABLE_SIZE - 1
  private val songLocks = ConcurrentHashMap<String, Any>()

  private val sinTable = FloatArray(TABLE_SIZE) { i ->
    sin(2.0 * PI * i / TABLE_SIZE).toFloat()
  }

  private fun fastSin(phaseCycles: Double): Double {
    val idx = ((phaseCycles * TABLE_SIZE).toLong() and TABLE_MASK.toLong()).toInt()
    return sinTable[idx].toDouble()
  }

  fun expectedFileSizeBytes(song: Song): Long {
    val totalSamples = SAMPLE_RATE.toLong() * song.durationSeconds.coerceAtLeast(2)
    return 44L + totalSamples * 2L
  }

  fun isValidSongFile(song: Song, file: File): Boolean {
    return file.exists() && file.length() == expectedFileSizeBytes(song)
  }

  fun ensureSongWav(song: Song, destinationFile: File): File {
    val lock = songLocks.getOrPut(song.id) { Any() }
    synchronized(lock) {
      if (isValidSongFile(song, destinationFile)) {
        return destinationFile
      }
      return generateSongWav(song, destinationFile)
    }
  }

  fun generateSongWav(song: Song, destinationFile: File): File {
    val parent = destinationFile.parentFile ?: throw IllegalStateException("Missing parent directory")
    if (!parent.exists()) {
      parent.mkdirs()
    }
    val tempFile = File.createTempFile("${song.id}_", ".wav.tmp", parent)

    val durationSec = song.durationSeconds.coerceAtLeast(2)
    val totalSamples = SAMPLE_RATE * durationSec
    val scale = song.scaleFrequencies.ifEmpty { listOf(220.0, 261.63, 329.63, 392.0, 440.0) }
    val beatSeconds = 60.0 / song.bpm.coerceIn(60, 140)
    val halfBeatSeconds = beatSeconds * 0.5
    val samplesPerHalfBeat = (SAMPLE_RATE * halfBeatSeconds).toInt().coerceAtLeast(1)
    val samplesPerBeat = (SAMPLE_RATE * beatSeconds).toInt().coerceAtLeast(1)

    try {
      BufferedOutputStream(FileOutputStream(tempFile), 64 * 1024).use { out ->
        writeWavHeader(out, totalSamples)

        val chunkSize = 8192
        val buffer = ByteArray(chunkSize * 2)
        var bufferIndex = 0

        val seed = kotlin.math.abs(song.id.hashCode())
        val verseOffsets = intArrayOf(0, 2, 4, 2, 1, 3, 4, 5, 4, 3, 2, 1, 0, 2, 3, 1)
        val chorusOffsets = intArrayOf(4, 5, 3, 4, 2, 4, 5, 3, 5, 4, 2, 3, 4, 2, 1, 0)
        val bridgeOffsets = intArrayOf(1, 3, 5, 4, 2, 0, 3, 2, 4, 5, 3, 1, 2, 4, 3, 0)

        for (i in 0 until totalSamples) {
          val t = i.toDouble() / SAMPLE_RATE
          val beatIndex = i / samplesPerBeat
          val beatPhase = (i % samplesPerBeat).toDouble() / samplesPerBeat

          // Musical section arrangement (Intro/Verse -> Chorus -> Bridge -> Finale)
          val section = (beatIndex / 16) % 4
          val barIndex = (beatIndex / 4) % 4
          val rootNoteIdx = when (section) {
            1 -> when (barIndex) {
              0 -> 3 % scale.size
              1 -> 4 % scale.size
              2 -> 2 % scale.size
              else -> 0
            }
            2 -> when (barIndex) {
              0 -> 1 % scale.size
              1 -> 3 % scale.size
              2 -> 4 % scale.size
              else -> 2 % scale.size
            }
            else -> when (barIndex) {
              0 -> 0
              1 -> 2 % scale.size
              2 -> 3 % scale.size
              else -> 1 % scale.size
            }
          }

          val rootFreq = scale[rootNoteIdx] * 0.5
          val fifthFreq = rootFreq * 1.5
          val octaveFreq = rootFreq * 2.0

          val pad = 0.24 * fastSin(rootFreq * t) +
            0.16 * fastSin(fifthFreq * t) +
            0.12 * fastSin(octaveFreq * t)

          val stepIndex = (i / samplesPerHalfBeat + seed) % 16
          val stepPhase = (i % samplesPerHalfBeat).toDouble() / samplesPerHalfBeat
          val activeOffsets = when (section) {
            1 -> chorusOffsets
            2 -> bridgeOffsets
            else -> verseOffsets
          }
          val noteFreq = scale[activeOffsets[stepIndex] % scale.size] * if (section == 1) 1.0 else 1.0
          val pluckEnvelope = exp(-stepPhase * 3.8) * (1.0 - exp(-stepPhase * 45.0))
          val melody = 0.28 * pluckEnvelope * (
            fastSin(noteFreq * t) + 0.3 * fastSin(noteFreq * 2.0 * t)
            )

          val bassFreq = rootFreq * 0.5
          val bassEnvelope = exp(-beatPhase * 4.5)
          val bass = (if (section == 1) 0.26 else 0.20) * bassEnvelope * fastSin(bassFreq * t)

          val fadeIn = (t / 1.8).coerceIn(0.0, 1.0)
          val fadeOut = ((durationSec - t) / 2.5).coerceIn(0.0, 1.0)
          val masterEnv = fadeIn * fadeOut

          val sampleFloat = ((pad + melody + bass) * masterEnv).coerceIn(-0.92, 0.92)
          val sampleShort = (sampleFloat * 32767.0).toInt().toShort()

          buffer[bufferIndex++] = (sampleShort.toInt() and 0xFF).toByte()
          buffer[bufferIndex++] = ((sampleShort.toInt() shr 8) and 0xFF).toByte()

          if (bufferIndex == buffer.size) {
            out.write(buffer, 0, bufferIndex)
            bufferIndex = 0
          }
        }

        if (bufferIndex > 0) {
          out.write(buffer, 0, bufferIndex)
        }
        out.flush()
      }

      if (destinationFile.exists()) {
        destinationFile.delete()
      }
      if (!tempFile.renameTo(destinationFile)) {
        tempFile.copyTo(destinationFile, overwrite = true)
        tempFile.delete()
      }
    } catch (t: Throwable) {
      tempFile.delete()
      throw t
    }
    return destinationFile
  }

  private fun writeWavHeader(out: BufferedOutputStream, totalSamples: Int) {
    val byteRate = SAMPLE_RATE * 2
    val dataSize = totalSamples * 2
    val totalDataLen = dataSize + 36

    val header = ByteArray(44)
    header[0] = 'R'.code.toByte()
    header[1] = 'I'.code.toByte()
    header[2] = 'F'.code.toByte()
    header[3] = 'F'.code.toByte()
    writeIntLE(header, 4, totalDataLen)
    header[8] = 'W'.code.toByte()
    header[9] = 'A'.code.toByte()
    header[10] = 'V'.code.toByte()
    header[11] = 'E'.code.toByte()
    header[12] = 'f'.code.toByte()
    header[13] = 'm'.code.toByte()
    header[14] = 't'.code.toByte()
    header[15] = ' '.code.toByte()
    writeIntLE(header, 16, 16)
    header[20] = 1
    header[21] = 0
    header[22] = 1
    header[23] = 0
    writeIntLE(header, 24, SAMPLE_RATE)
    writeIntLE(header, 28, byteRate)
    header[32] = 2
    header[33] = 0
    header[34] = 16
    header[35] = 0
    header[36] = 'd'.code.toByte()
    header[37] = 'a'.code.toByte()
    header[38] = 't'.code.toByte()
    header[39] = 'a'.code.toByte()
    writeIntLE(header, 40, dataSize)
    out.write(header)
  }

  private fun writeIntLE(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 0xFF).toByte()
    data[offset + 1] = ((value shr 8) and 0xFF).toByte()
    data[offset + 2] = ((value shr 16) and 0xFF).toByte()
    data[offset + 3] = ((value shr 24) and 0xFF).toByte()
  }
}
