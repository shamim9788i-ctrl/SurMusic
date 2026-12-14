package com.example

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioSynthesizer
import com.example.data.SurMusicCatalog
import com.example.playback.SurMusicDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SurMusic", appName)
  }

  @Test
  fun `catalog contains over 1000 songs with Tanvir Evan Arijit Singh TikTok link and full durations`() {
    assertTrue(SurMusicCatalog.songs.size >= 1000)
    assertTrue(SurMusicCatalog.songs.any { it.artist.contains("Tanvir Evan") })
    assertTrue(SurMusicCatalog.songs.any { it.artist.contains("Arijit Singh") })
    assertTrue(SurMusicCatalog.songs.any { it.isTikTokViral })
    assertTrue(SurMusicCatalog.songs.all { it.durationSeconds >= 192 })
    assertEquals(
      "https://www.tiktok.com/@shamim_1514?_r=1&_t=ZS-9CDIz6VwHH6",
      SurMusicCatalog.TIKTOK_CREATOR_URL,
    )
  }

  @Test
  fun `audio synthesizer creates valid wav file`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val testSong = SurMusicCatalog.songs.first().copy(durationSeconds = 2)
    val outFile = File(context.cacheDir, "test_synth.wav")
    AudioSynthesizer.generateSongWav(testSong, outFile)
    assertTrue(outFile.exists())
    assertTrue(outFile.length() > 44L)
    outFile.delete()
  }

  @UnstableApi
  @Test
  fun `surMusicDataSource resolves hv_pasoori_synth uri without FileNotFoundException`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val factory = SurMusicDataSource.Factory(context)
    val dataSource = factory.createDataSource()
    val uri = SurMusicDataSource.buildTrackUri("hv_pasoori_synth")
    val length = dataSource.open(DataSpec(uri))
    assertTrue(length > 44L)
    val header = ByteArray(4)
    val bytesRead = dataSource.read(header, 0, 4)
    assertEquals(4, bytesRead)
    assertEquals("RIFF", String(header, Charsets.US_ASCII))
    dataSource.close()
  }
}
