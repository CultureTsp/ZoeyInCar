package com.zoeyincar.app.data.repository

import com.zoeyincar.app.data.local.PlaylistDao
import com.zoeyincar.app.data.local.PlaylistItemEntity
import kotlinx.coroutines.flow.Flow

class PlaylistRepository(private val dao: PlaylistDao) {

    val playlistFlow: Flow<List<PlaylistItemEntity>> = dao.observeAll()

    suspend fun ensureStarterPlaylist() {
        if (dao.count() == 0) {
            dao.insertAll(
                listOf(
                    PlaylistItemEntity(
                        videoId = "aqz-KE-bpKQ",
                        title = "Petualangan Terumbu Karang & Penyu Laut",
                        channelName = "Zoey Nature Kids",
                        category = "Alam & Edukasi"
                    ),
                    PlaylistItemEntity(
                        videoId = "YE7VzlLtp-4",
                        title = "Ekspres Kereta Pegunungan & Cerita Perjalanan",
                        channelName = "Cerita Penumpang Cilik",
                        category = "Animasi Keluarga"
                    ),
                    PlaylistItemEntity(
                        videoId = "jfKfPfyJRdk",
                        title = "Musik Pengantar Tidur Perjalanan Malam",
                        channelName = "Lullaby Kabin Mobil",
                        category = "Tidur & Tenang"
                    )
                )
            )
        }
    }

    suspend fun addVideo(videoId: String, title: String, channelName: String, category: String) {
        dao.insert(
            PlaylistItemEntity(
                videoId = videoId,
                title = title.ifBlank { "Video YouTube ($videoId)" },
                channelName = channelName.ifBlank { "Favorit Penumpang" },
                category = category.ifBlank { "Keluarga" }
            )
        )
    }

    suspend fun deleteVideo(item: PlaylistItemEntity) {
        dao.delete(item)
    }
}
