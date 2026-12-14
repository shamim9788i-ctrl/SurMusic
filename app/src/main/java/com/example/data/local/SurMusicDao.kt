package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SurMusicDao {

  @Query("SELECT * FROM liked_songs ORDER BY likedAt DESC")
  fun observeLikedSongs(): Flow<List<LikedSongEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLikedSong(entity: LikedSongEntity)

  @Query("DELETE FROM liked_songs WHERE songId = :songId")
  suspend fun deleteLikedSong(songId: String)

  @Query("SELECT * FROM downloaded_songs ORDER BY downloadedAt DESC")
  fun observeDownloadedSongs(): Flow<List<DownloadedSongEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDownloadedSong(entity: DownloadedSongEntity)

  @Query("DELETE FROM downloaded_songs WHERE songId = :songId")
  suspend fun deleteDownloadedSong(songId: String)

  @Query("DELETE FROM downloaded_songs")
  suspend fun clearAllDownloads()

  @Query("SELECT * FROM recent_plays ORDER BY playedAt DESC LIMIT 30")
  fun observeRecentPlays(): Flow<List<RecentPlayEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRecentPlay(entity: RecentPlayEntity)

  @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
  fun observePlaylists(): Flow<List<PlaylistEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlaylist(entity: PlaylistEntity): Long

  @Query("DELETE FROM playlists WHERE id = :playlistId")
  suspend fun deletePlaylist(playlistId: Long)

  @Query("SELECT * FROM playlist_songs ORDER BY addedAt ASC")
  fun observePlaylistSongs(): Flow<List<PlaylistSongCrossRef>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertPlaylistSong(crossRef: PlaylistSongCrossRef)

  @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
  suspend fun deleteSongsForPlaylist(playlistId: Long)

  @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
  suspend fun removeSongFromPlaylist(playlistId: Long, songId: String)

  @Query("SELECT * FROM imported_songs ORDER BY addedAt DESC")
  fun observeImportedSongs(): Flow<List<ImportedSongEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertImportedSong(entity: ImportedSongEntity)
}
