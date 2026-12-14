package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    LikedSongEntity::class,
    DownloadedSongEntity::class,
    RecentPlayEntity::class,
    PlaylistEntity::class,
    PlaylistSongCrossRef::class,
    ImportedSongEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class SurMusicDatabase : RoomDatabase() {
  abstract fun surMusicDao(): SurMusicDao

  companion object {
    @Volatile
    private var INSTANCE: SurMusicDatabase? = null

    fun getInstance(context: Context): SurMusicDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          SurMusicDatabase::class.java,
          "surmusic_db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
