package com.zoeyincar.app.model

data class StreamingApp(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val packageName: String,
    val brandHex: Long
)

object OfficialStreamingApps {
    val all: List<StreamingApp> = listOf(
        StreamingApp(
            id = "netflix",
            displayName = "Netflix",
            subtitle = "Film & Serial Keluarga",
            packageName = "com.netflix.mediaclient",
            brandHex = 0xFFE50914
        ),
        StreamingApp(
            id = "disney_plus",
            displayName = "Disney+ Hotstar",
            subtitle = "Pixar, Disney & Animasi",
            packageName = "in.startv.hotstar.dplus",
            brandHex = 0xFF1D4ED8
        ),
        StreamingApp(
            id = "vidio",
            displayName = "Vidio",
            subtitle = "Kartun, TV & Hiburan Lokal",
            packageName = "com.vidio.android",
            brandHex = 0xFFEF233C
        )
    )
}
