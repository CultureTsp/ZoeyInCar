package com.zoeyincar.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlaylistItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ZoeyDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao

    companion object {
        @Volatile
        private var INSTANCE: ZoeyDatabase? = null

        fun getInstance(context: Context): ZoeyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ZoeyDatabase::class.java,
                    "zoey_in_car_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
