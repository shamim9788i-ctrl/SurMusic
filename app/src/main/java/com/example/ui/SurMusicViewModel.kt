package com.example.ui

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.MusicRepository
import com.example.data.SurMusicCatalog
import com.example.data.local.SurMusicDatabase
import com.example.data.model.DownloadedTrackInfo
import com.example.data.model.PlaylistUiModel
import com.example.data.model.Song
import com.example.data.model.SongCategory
import com.example.data.model.TrendingMix
import com.example.playback.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ExploreFilter(val label: String) {
  ALL("All"),
  SONGS("Songs"),
  ARTISTS("Artists"),
  BANGLA("Bangla"),
  HINDI("Hindi"),
  VIRAL("TikTok Viral"),
}

data class SurMusicUiState(
  val allSongs: List<Song> = SurMusicCatalog.songs,
  val currentSong: Song? = SurMusicCatalog.songs.firstOrNull(),
  val queue: List<Song> = SurMusicCatalog.songs,
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val positionMs: Long = 0L,
  val durationMs: Long = (SurMusicCatalog.songs.firstOrNull()?.durationSeconds ?: 90) * 1000L,
  val shuffleEnabled: Boolean = false,
  val repeatMode: Int = Player.REPEAT_MODE_OFF,
  val likedSongIds: Set<String> = emptySet(),
  val downloadedSongIds: Set<String> = emptySet(),
  val downloadingSongIds: Set<String> = emptySet(),
  val downloadedTracks: List<DownloadedTrackInfo> = emptyList(),
  val recentSongs: List<Song> = emptyList(),
  val playlists: List<PlaylistUiModel> = emptyList(),
  val searchQuery: String = "",
  val exploreFilter: ExploreFilter = ExploreFilter.ALL,
  val selectedArtistFilter: String? = null,
  val sleepTimerMinutesRemaining: Int? = null,
  val statusMessage: String? = null,
)

class SurMusicViewModel(application: Application) : AndroidViewModel(application) {

  private val dao = SurMusicDatabase.getInstance(application).surMusicDao()
  private val repository = MusicRepository(application, dao)

  private val _uiState = MutableStateFlow(SurMusicUiState())
  val uiState: StateFlow<SurMusicUiState> = _uiState.asStateFlow()

  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var mediaController: MediaController? = null
  private var sleepTimerJob: Job? = null

  private val playerListener = object : Player.Listener {
    override fun onIsPlayingChanged(isPlaying: Boolean) {
      _uiState.update { it.copy(isPlaying = isPlaying) }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
      val ctrl = mediaController
      _uiState.update { state ->
        state.copy(
          isBuffering = playbackState == Player.STATE_BUFFERING,
          durationMs = ctrl?.duration?.takeIf { d -> d > 0L }
            ?: ((state.currentSong?.durationSeconds ?: 90) * 1000L),
        )
      }
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
      val mediaId = mediaItem?.mediaId ?: return
      val matched = SurMusicCatalog.findSongById(mediaId)
        ?: _uiState.value.allSongs.find { it.id == mediaId }
        ?: return
      _uiState.update { state ->
        state.copy(
          currentSong = matched,
          durationMs = mediaController?.duration?.takeIf { it > 0L }
            ?: (matched.durationSeconds * 1000L),
          positionMs = 0L,
        )
      }
      viewModelScope.launch {
        repository.recordRecentPlay(matched.id)
      }
    }

    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
      _uiState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
    }

    override fun onRepeatModeChanged(repeatMode: Int) {
      _uiState.update { it.copy(repeatMode = repeatMode) }
    }

    override fun onPlayerError(error: PlaybackException) {
      _uiState.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          statusMessage = "Unable to play this track. Try another song.",
        )
      }
    }
  }

  init {
    connectMediaController()
    observeLibraryData()
    startProgressTicker()
  }

  private fun connectMediaController() {
    val app = getApplication<Application>()
    val sessionToken = SessionToken(app, ComponentName(app, PlaybackService::class.java))
    val future = MediaController.Builder(app, sessionToken).buildAsync()
    controllerFuture = future
    future.addListener(
      {
        runCatching {
          val controller = future.get()
          mediaController = controller
          controller.addListener(playerListener)
          syncFromController(controller)
        }
      },
      MoreExecutors.directExecutor(),
    )
  }

  private fun syncFromController(controller: MediaController) {
    val currentId = controller.currentMediaItem?.mediaId
    val matched = currentId?.let { id ->
      SurMusicCatalog.findSongById(id) ?: _uiState.value.allSongs.find { it.id == id }
    }
    _uiState.update { state ->
      state.copy(
        currentSong = matched ?: state.currentSong,
        isPlaying = controller.isPlaying,
        positionMs = controller.currentPosition.coerceAtLeast(0L),
        durationMs = controller.duration.takeIf { it > 0L }
          ?: ((matched ?: state.currentSong)?.durationSeconds ?: 90) * 1000L,
        shuffleEnabled = controller.shuffleModeEnabled,
        repeatMode = controller.repeatMode,
      )
    }
  }

  private fun observeLibraryData() {
    viewModelScope.launch {
      combine(
        repository.allSongs,
        repository.likedSongIds,
        repository.downloadedTrackInfos,
        repository.recentSongIds,
        repository.playlists,
      ) { songs, likedIds, downloadedTracks, recentIds, playlists ->
        LibrarySnapshot(songs, likedIds, downloadedTracks, recentIds, playlists)
      }.collect { snap ->
        val songMap = snap.songs.associateBy { it.id }
        val recent = snap.recentIds.mapNotNull { songMap[it] }
        val downloadedIds = snap.downloadedTracks.map { it.song.id }.toSet()
        _uiState.update { state ->
          val current = state.currentSong?.let { songMap[it.id] ?: it } ?: snap.songs.firstOrNull()
          state.copy(
            allSongs = snap.songs,
            currentSong = current,
            likedSongIds = snap.likedIds,
            downloadedSongIds = downloadedIds,
            downloadedTracks = snap.downloadedTracks,
            recentSongs = recent,
            playlists = snap.playlists,
          )
        }
      }
    }
  }

  private fun startProgressTicker() {
    viewModelScope.launch {
      while (true) {
        val ctrl = mediaController
        if (ctrl != null && ctrl.isPlaying) {
          val pos = ctrl.currentPosition.coerceAtLeast(0L)
          val dur = ctrl.duration.takeIf { it > 0L }
            ?: ((_uiState.value.currentSong?.durationSeconds ?: 90) * 1000L)
          _uiState.update { it.copy(positionMs = pos, durationMs = dur) }
        }
        delay(250L)
      }
    }
  }

  fun playSong(song: Song, queue: List<Song> = _uiState.value.allSongs) {
    val fullQueue = if (queue.any { it.id == song.id }) queue else listOf(song) + queue
    val rawIndex = fullQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
    val windowedQueue = if (fullQueue.size <= 80) {
      fullQueue
    } else {
      val start = (rawIndex - 15).coerceAtLeast(0)
      val end = (start + 80).coerceAtMost(fullQueue.size)
      fullQueue.subList(start, end)
    }
    val startIndex = windowedQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)

    _uiState.update {
      it.copy(
        currentSong = song,
        queue = windowedQueue,
        isBuffering = true,
        positionMs = 0L,
        durationMs = song.durationSeconds * 1000L,
      )
    }

    val mediaItems = windowedQueue.map { track ->
      val uri = repository.resolveMediaUri(track)
      MediaItem.Builder()
        .setMediaId(track.id)
        .setUri(uri)
        .setMediaMetadata(
          MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .build(),
        )
        .build()
    }
    mediaController?.let { controller ->
      controller.setMediaItems(mediaItems, startIndex, 0L)
      controller.prepare()
      controller.play()
    }
    _uiState.update { it.copy(isBuffering = false) }

    viewModelScope.launch {
      repository.recordRecentPlay(song.id)
    }
  }

  fun playMix(mix: TrendingMix) {
    val songMap = _uiState.value.allSongs.associateBy { it.id }
    val mixSongs = mix.songIds.mapNotNull { songMap[it] }
    if (mixSongs.isNotEmpty()) {
      playSong(mixSongs.first(), mixSongs)
    }
  }

  fun playPlaylist(playlist: PlaylistUiModel) {
    val songMap = _uiState.value.allSongs.associateBy { it.id }
    val listSongs = playlist.songIds.mapNotNull { songMap[it] }
    if (listSongs.isNotEmpty()) {
      playSong(listSongs.first(), listSongs)
    } else {
      showMessage("Playlist \"${playlist.name}\" is empty. Add songs to listen.")
    }
  }

  fun togglePlayPause() {
    val ctrl = mediaController
    if (ctrl == null) return
    if (ctrl.mediaItemCount == 0) {
      val fallback = _uiState.value.currentSong ?: _uiState.value.allSongs.firstOrNull()
      if (fallback != null) {
        playSong(fallback)
      }
      return
    }
    if (ctrl.isPlaying) {
      ctrl.pause()
    } else {
      ctrl.play()
    }
  }

  fun seekTo(positionMs: Long) {
    _uiState.update { it.copy(positionMs = positionMs) }
    mediaController?.seekTo(positionMs)
  }

  fun skipNext() {
    val ctrl = mediaController
    if (ctrl != null && ctrl.mediaItemCount > 1 && ctrl.hasNextMediaItem()) {
      ctrl.seekToNextMediaItem()
    } else {
      val queue = _uiState.value.queue.ifEmpty { _uiState.value.allSongs }
      val currentIdx = queue.indexOfFirst { it.id == _uiState.value.currentSong?.id }
      val nextIdx = if (currentIdx >= 0) (currentIdx + 1) % queue.size else 0
      queue.getOrNull(nextIdx)?.let { playSong(it, queue) }
    }
  }

  fun skipPrevious() {
    val ctrl = mediaController
    if (ctrl != null && ctrl.currentPosition > 3000L) {
      ctrl.seekTo(0L)
      return
    }
    if (ctrl != null && ctrl.mediaItemCount > 1 && ctrl.hasPreviousMediaItem()) {
      ctrl.seekToPreviousMediaItem()
    } else {
      val queue = _uiState.value.queue.ifEmpty { _uiState.value.allSongs }
      val currentIdx = queue.indexOfFirst { it.id == _uiState.value.currentSong?.id }
      val prevIdx = if (currentIdx > 0) currentIdx - 1 else (queue.size - 1).coerceAtLeast(0)
      queue.getOrNull(prevIdx)?.let { playSong(it, queue) }
    }
  }

  fun toggleShuffle() {
    val ctrl = mediaController ?: return
    ctrl.shuffleModeEnabled = !ctrl.shuffleModeEnabled
  }

  fun cycleRepeatMode() {
    val ctrl = mediaController ?: return
    ctrl.repeatMode = when (ctrl.repeatMode) {
      Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
      Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
      else -> Player.REPEAT_MODE_OFF
    }
  }

  fun toggleLike(songId: String) {
    val currentlyLiked = _uiState.value.likedSongIds.contains(songId)
    viewModelScope.launch {
      repository.toggleLike(songId, currentlyLiked)
    }
  }

  fun toggleOfflineSave(song: Song) {
    val isSaved = _uiState.value.downloadedSongIds.contains(song.id)
    viewModelScope.launch {
      if (isSaved) {
        repository.removeOffline(song.id)
        showMessage("Removed \"${song.title}\" from Downloads")
      } else {
        _uiState.update { it.copy(downloadingSongIds = it.downloadingSongIds + song.id) }
        repository.saveOffline(song)
        _uiState.update { it.copy(downloadingSongIds = it.downloadingSongIds - song.id) }
        showMessage("Saved \"${song.title}\" for offline listening")
      }
    }
  }

  fun clearAllDownloads() {
    viewModelScope.launch {
      repository.clearAllDownloads()
      showMessage("Cleared all offline downloads")
    }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun setExploreFilter(filter: ExploreFilter) {
    _uiState.update { it.copy(exploreFilter = filter, selectedArtistFilter = null) }
  }

  fun filterByArtist(artistName: String?) {
    _uiState.update {
      it.copy(
        selectedArtistFilter = artistName,
        searchQuery = artistName ?: "",
        exploreFilter = if (artistName != null) ExploreFilter.ARTISTS else ExploreFilter.ALL,
      )
    }
  }

  fun createPlaylist(name: String, initialSongId: String? = null) {
    val trimmed = name.trim()
    if (trimmed.isBlank()) return
    viewModelScope.launch {
      val id = repository.createPlaylist(trimmed)
      if (initialSongId != null) {
        repository.addSongToPlaylist(id, initialSongId)
      }
      showMessage("Created playlist \"$trimmed\"")
    }
  }

  fun addSongToPlaylist(playlistId: Long, songId: String) {
    viewModelScope.launch {
      repository.addSongToPlaylist(playlistId, songId)
      showMessage("Added to playlist")
    }
  }

  fun deletePlaylist(playlistId: Long) {
    viewModelScope.launch {
      repository.deletePlaylist(playlistId)
      showMessage("Playlist deleted")
    }
  }

  fun importLocalAudio(uri: Uri) {
    viewModelScope.launch {
      val imported = repository.importLocalAudio(uri)
      if (imported != null) {
        showMessage("Imported \"${imported.title}\"")
        playSong(imported)
      } else {
        showMessage("Could not read selected audio file")
      }
    }
  }

  fun setSleepTimer(minutes: Int?) {
    sleepTimerJob?.cancel()
    if (minutes == null || minutes <= 0) {
      _uiState.update { it.copy(sleepTimerMinutesRemaining = null) }
      showMessage("Sleep timer turned off")
      return
    }
    _uiState.update { it.copy(sleepTimerMinutesRemaining = minutes) }
    showMessage("Sleep timer set for $minutes min")
    sleepTimerJob = viewModelScope.launch {
      var remaining = minutes
      while (remaining > 0) {
        delay(60_000L)
        remaining--
        _uiState.update { it.copy(sleepTimerMinutesRemaining = if (remaining > 0) remaining else null) }
      }
      mediaController?.pause()
      showMessage("Sleep timer paused playback")
    }
  }

  fun filteredSongs(): List<Song> {
    val state = _uiState.value
    val q = state.searchQuery.trim().lowercase()
    return state.allSongs.filter { song ->
      val matchesFilter = when (state.exploreFilter) {
        ExploreFilter.ALL, ExploreFilter.SONGS -> true
        ExploreFilter.ARTISTS -> state.selectedArtistFilter == null ||
          song.artist.contains(state.selectedArtistFilter, ignoreCase = true)
        ExploreFilter.BANGLA -> song.category == SongCategory.BANGLA_VIRAL ||
          song.category == SongCategory.TANVIR_EVAN ||
          song.tagLabel.contains("Bangla", ignoreCase = true)
        ExploreFilter.HINDI -> song.category == SongCategory.HINDI_VIRAL ||
          song.category == SongCategory.ARIJIT_SINGH ||
          song.tagLabel.contains("Hindi", ignoreCase = true)
        ExploreFilter.VIRAL -> song.isTikTokViral
      }
      val matchesQuery = q.isEmpty() ||
        song.title.lowercase().contains(q) ||
        song.artist.lowercase().contains(q) ||
        song.album.lowercase().contains(q) ||
        song.tagLabel.lowercase().contains(q)
      matchesFilter && matchesQuery
    }
  }

  fun showMessage(message: String) {
    _uiState.update { it.copy(statusMessage = message) }
  }

  fun clearMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  override fun onCleared() {
    mediaController?.removeListener(playerListener)
    controllerFuture?.let { MediaController.releaseFuture(it) }
    super.onCleared()
  }

  private data class LibrarySnapshot(
    val songs: List<Song>,
    val likedIds: Set<String>,
    val downloadedTracks: List<DownloadedTrackInfo>,
    val recentIds: List<String>,
    val playlists: List<PlaylistUiModel>,
  )
}
