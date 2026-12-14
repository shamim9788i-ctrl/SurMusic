package com.example.playback

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.TransferListener
import com.example.audio.AudioSynthesizer
import com.example.data.SurMusicCatalog
import java.io.File
import java.io.IOException

@OptIn(UnstableApi::class)
class SurMusicDataSource(
  private val context: Context,
  private val defaultDataSource: DataSource,
) : DataSource {

  private val fileDataSource = FileDataSource()
  private var activeDataSource: DataSource? = null

  override fun addTransferListener(transferListener: TransferListener) {
    defaultDataSource.addTransferListener(transferListener)
    fileDataSource.addTransferListener(transferListener)
  }

  override fun open(dataSpec: DataSpec): Long {
    val uri = dataSpec.uri
    return if (uri.scheme == SCHEME_SURMUSIC) {
      val songId = uri.lastPathSegment?.takeIf { it.isNotBlank() }
        ?: throw IOException("Missing song ID in SurMusic URI: $uri")
      val song = SurMusicCatalog.findSongById(songId)
        ?: throw IOException("Unknown song ID: $songId")

      val offlineDir = File(context.filesDir, "offline_audio").apply { mkdirs() }
      val streamDir = File(context.filesDir, "stream_audio").apply { mkdirs() }

      val offlineFile = File(offlineDir, "$songId.wav")
      val targetFile = if (AudioSynthesizer.isValidSongFile(song, offlineFile)) {
        offlineFile
      } else {
        AudioSynthesizer.ensureSongWav(song, File(streamDir, "$songId.wav"))
      }

      val resolvedSpec = dataSpec.withUri(Uri.fromFile(targetFile))
      activeDataSource = fileDataSource
      fileDataSource.open(resolvedSpec)
    } else {
      activeDataSource = defaultDataSource
      defaultDataSource.open(dataSpec)
    }
  }

  override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
    return activeDataSource?.read(buffer, offset, length) ?: 0
  }

  override fun getUri(): Uri? = activeDataSource?.uri

  override fun getResponseHeaders(): Map<String, List<String>> {
    return activeDataSource?.responseHeaders ?: emptyMap()
  }

  override fun close() {
    try {
      activeDataSource?.close()
    } finally {
      activeDataSource = null
    }
  }

  class Factory(context: Context) : DataSource.Factory {
    private val appContext = context.applicationContext
    private val defaultFactory = DefaultDataSource.Factory(appContext)

    override fun createDataSource(): DataSource {
      return SurMusicDataSource(appContext, defaultFactory.createDataSource())
    }
  }

  companion object {
    const val SCHEME_SURMUSIC = "surmusic"

    fun buildTrackUri(songId: String): Uri {
      return Uri.parse("$SCHEME_SURMUSIC://track/$songId")
    }
  }
}
