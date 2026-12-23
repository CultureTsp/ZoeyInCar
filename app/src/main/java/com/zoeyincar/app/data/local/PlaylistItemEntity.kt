package com.zoeyincar.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlist_items")
data class PlaylistItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val videoId: String,
    val title: String,
    val channelName: String,
    val category: String = "Keluarga",
    val createdAt: Long = System.currentTimeMillis()
) {
    val thumbnailUrl: String
        get() = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
}
