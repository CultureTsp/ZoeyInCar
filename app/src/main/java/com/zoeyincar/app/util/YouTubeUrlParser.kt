package com.zoeyincar.app.util

object YouTubeUrlParser {
    private val rawIdRegex = Regex("^[a-zA-Z0-9_-]{11}$")
    private val patterns = listOf(
        Regex("(?:youtube\\.com/watch\\?(?:.*&)?v=)([a-zA-Z0-9_-]{11})"),
        Regex("(?:youtu\\.be/)([a-zA-Z0-9_-]{11})"),
        Regex("(?:youtube\\.com/shorts/)([a-zA-Z0-9_-]{11})"),
        Regex("(?:youtube\\.com/embed/)([a-zA-Z0-9_-]{11})"),
        Regex("(?:youtube\\.com/live/)([a-zA-Z0-9_-]{11})")
    )

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (rawIdRegex.matches(trimmed)) return trimmed

        for (regex in patterns) {
            val match = regex.find(trimmed)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return null
    }
}
