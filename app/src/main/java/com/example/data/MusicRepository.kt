package com.example.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.audio.AudioSynthesizer
import com.example.data.local.DownloadedSongEntity
import com.example.data.local.ImportedSongEntity
import com.example.data.local.LikedSongEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistSongCrossRef
import com.example.data.local.RecentPlayEntity
import com.example.data.local.SurMusicDao
import com.example.data.model.ArtworkTheme
import com.example.data.model.DownloadedTrackInfo
import com.example.data.model.PlaylistUiModel
import com.example.data.model.Song
import com.example.data.model.SongCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class MusicRepository(
  private val context: Context,
  private val dao: SurMusicDao,
) {
  private val offlineDir = File(context.filesDir, "offline_audio").apply { mkdirs() }
  private val streamDir = File(context.filesDir, "stream_audio").apply { mkdirs() }

  val importedSongs: Flow<List<Song>> = dao.observeImportedSongs().map { list ->
    list.map { entity ->
      Song(
        id = entity.id,
        title = entity.title,
        artist = entity.artist,
        album = "Device Audio",
        category = SongCategory.LOCAL_IMPORT,
        durationSeconds = entity.durationSeconds.coerceAtLeast(30),
        bpm = 92,
        scaleFrequencies = listOf(220.0, 261.63, 329.63, 392.0),
        artworkTheme = ArtworkTheme.COSMIC_PULSE,
        tagLabel = "Local Device File",
        localUriString = entity.uriString,
      )
    }
  }

  val allSongs: Flow<List<Song>> = importedSongs.map { imported ->
    SurMusicCatalog.songs + imported
  }

  val likedSongIds: Flow<Set<String>> = dao.observeLikedSongs().map { list ->
    list.map { it.songId }.toSet()
  }

  val recentSongIds: Flow<List<String>> = dao.observeRecentPlays().map { list ->
    list.map { it.songId }
  }

  val downloadedEntities: Flow<List<DownloadedSongEntity>> = dao.observeDownloadedSongs()

  val downloadedTrackInfos: Flow<List<DownloadedTrackInfo>> = combine(
    allSongs,
    downloadedEntities,
  ) { songs, entities ->
    val songMap = songs.associateBy { it.id }
    entities.mapNotNull { entity ->
      val song = songMap[entity.songId] ?: return@mapNotNull null
      DownloadedTrackInfo(
        song = song,
        filePath = entity.filePath,
        fileSizeBytes = entity.fileSizeBytes,
        downloadedAt = entity.downloadedAt,
      )
    }
  }

  val playlists: Flow<List<PlaylistUiModel>> = combine(
    dao.observePlaylists(),
    dao.observePlaylistSongs(),
    likedSongIds,
  ) { customPlaylists, crossRefs, likedIds ->
    val favoritesPlaylist = PlaylistUiModel(
      id = -100L,
      name = "My Favorites",
      songIds = likedIds.toList(),
      artworkTheme = ArtworkTheme.ELECTRIC_ROSE,
      isBuiltIn = true,
    )
    val userPlaylists = customPlaylists.mapIndexed { idx, pl ->
      val songIds = crossRefs.filter { it.playlistId == pl.id }.map { it.songId }
      val themes = ArtworkTheme.entries
      PlaylistUiModel(
        id = pl.id,
        name = pl.name,
        songIds = songIds,
        artworkTheme = themes[(pl.id.toInt() + idx).mod(themes.size)],
        isBuiltIn = false,
      )
    }
    listOf(favoritesPlaylist) + userPlaylists + SurMusicCatalog.builtInPlaylists
  }

  fun resolveMediaUri(song: Song): Uri {
    if (!song.localUriString.isNullOrBlank()) {
      return Uri.parse(song.localUriString)
    }
    return com.example.playback.SurMusicDataSource.buildTrackUri(song.id)
  }

  suspend fun saveOffline(song: Song): DownloadedSongEntity = withContext(Dispatchers.IO) {
    val offlineFile = File(offlineDir, "${song.id}.wav")
    if (!AudioSynthesizer.isValidSongFile(song, offlineFile)) {
      if (!song.localUriString.isNullOrBlank()) {
        context.contentResolver.openInputStream(Uri.parse(song.localUriString))?.use { input ->
          offlineFile.outputStream().use { output -> input.copyTo(output) }
        } ?: AudioSynthesizer.generateSongWav(song, offlineFile)
      } else {
        val streamFile = File(streamDir, "${song.id}.wav")
        if (AudioSynthesizer.isValidSongFile(song, streamFile)) {
          streamFile.copyTo(offlineFile, overwrite = true)
        } else {
          AudioSynthesizer.generateSongWav(song, offlineFile)
        }
      }
    }
    val entity = DownloadedSongEntity(
      songId = song.id,
      filePath = offlineFile.absolutePath,
      fileSizeBytes = offlineFile.length(),
    )
    dao.insertDownloadedSong(entity)
    entity
  }

  suspend fun removeOffline(songId: String) = withContext(Dispatchers.IO) {
    val offlineFile = File(offlineDir, "$songId.wav")
    if (offlineFile.exists()) {
      offlineFile.delete()
    }
    dao.deleteDownloadedSong(songId)
  }

  suspend fun clearAllDownloads() = withContext(Dispatchers.IO) {
    offlineDir.listFiles()?.forEach { it.delete() }
    dao.clearAllDownloads()
  }

  suspend fun toggleLike(songId: String, currentlyLiked: Boolean) {
    if (currentlyLiked) {
      dao.deleteLikedSong(songId)
    } else {
      dao.insertLikedSong(LikedSongEntity(songId = songId))
    }
  }

  suspend fun recordRecentPlay(songId: String) {
    dao.insertRecentPlay(RecentPlayEntity(songId = songId, playedAt = System.currentTimeMillis()))
  }

  suspend fun createPlaylist(name: String): Long {
    return dao.insertPlaylist(PlaylistEntity(name = name.trim()))
  }

  suspend fun addSongToPlaylist(playlistId: Long, songId: String) {
    if (playlistId == -100L) {
      dao.insertLikedSong(LikedSongEntity(songId = songId))
    } else if (playlistId > 0L) {
      dao.insertPlaylistSong(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
    }
  }

  suspend fun deletePlaylist(playlistId: Long) {
    if (playlistId > 0L) {
      dao.deleteSongsForPlaylist(playlistId)
      dao.deletePlaylist(playlistId)
    }
  }

  suspend fun importLocalAudio(uri: Uri): Song? = withContext(Dispatchers.IO) {
    runCatching {
      try {
        context.contentResolver.takePersistableUriPermission(
          uri,
          android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      } catch (_: SecurityException) {
      }

      var displayName = "Imported Track"
      context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIdx >= 0 && cursor.moveToFirst()) {
          displayName = cursor.getString(nameIdx)
            ?.substringBeforeLast('.')
            ?.ifBlank { "Imported Track" }
            ?: "Imported Track"
        }
      }

      var title = displayName
      var artist = "Local Audio"
      var durationSec = 120
      val retriever = MediaMetadataRetriever()
      try {
        retriever.setDataSource(context, uri)
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
          ?.takeIf { it.isNotBlank() }?.let { title = it }
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
          ?.takeIf { it.isNotBlank() }?.let { artist = it }
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
          ?.toLongOrNull()?.let { ms ->
            durationSec = (ms / 1000L).toInt().coerceAtLeast(10)
          }
      } catch (_: Exception) {
      } finally {
        retriever.release()
      }

      val id = "local_${System.currentTimeMillis()}"
      val entity = ImportedSongEntity(
        id = id,
        title = title,
        artist = artist,
        uriString = uri.toString(),
        durationSeconds = durationSec,
      )
      dao.insertImportedSong(entity)

      Song(
        id = id,
        title = title,
        artist = artist,
        album = "Device Audio",
        category = SongCategory.LOCAL_IMPORT,
        durationSeconds = durationSec,
        bpm = 92,
        scaleFrequencies = listOf(220.0, 261.63, 329.63, 392.0),
        artworkTheme = ArtworkTheme.COSMIC_PULSE,
        tagLabel = "Local Device File",
        localUriString = uri.toString(),
      )
    }.getOrNull()
  }
}
