package com.zoeyincar.app

import android.app.Application
import com.zoeyincar.app.data.local.ZoeyDatabase
import com.zoeyincar.app.data.repository.PlaylistRepository

class ZoeyApplication : Application() {
    val database: ZoeyDatabase by lazy {
        ZoeyDatabase.getInstance(this)
    }

    val playlistRepository: PlaylistRepository by lazy {
        PlaylistRepository(database.playlistDao())
    }
}
