package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "liked_songs")
data class LikedSongEntity(
  @PrimaryKey val songId: String,
  val likedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "downloaded_songs")
data class DownloadedSongEntity(
  @PrimaryKey val songId: String,
  val filePath: String,
  val fileSizeBytes: Long,
  val downloadedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recent_plays")
data class RecentPlayEntity(
  @PrimaryKey val songId: String,
  val playedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "playlist_songs",
  primaryKeys = ["playlistId", "songId"],
)
data class PlaylistSongCrossRef(
  val playlistId: Long,
  val songId: String,
  val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "imported_songs")
data class ImportedSongEntity(
  @PrimaryKey val id: String,
  val title: String,
  val artist: String,
  val uriString: String,
  val durationSeconds: Int,
  val addedAt: Long = System.currentTimeMillis(),
)
