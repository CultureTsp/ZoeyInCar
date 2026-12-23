package com.zoeyincar.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CabinObsidian = Color(0xFF0B0D11)
val CabinSurface = Color(0xFF141820)
val CabinSurfaceRaised = Color(0xFF1C222E)
val CabinAmber = Color(0xFFF59E0B)
val CabinTextPrimary = Color(0xFFF3F5F8)
val CabinTextSecondary = Color(0xFF9AA4B2)

private val ZoeyDarkColorScheme = darkColorScheme(
    primary = CabinAmber,
    onPrimary = Color(0xFF1A1204),
    background = CabinObsidian,
    onBackground = CabinTextPrimary,
    surface = CabinSurface,
    onSurface = CabinTextPrimary,
    surfaceVariant = CabinSurfaceRaised,
    onSurfaceVariant = CabinTextSecondary
)

@Composable
fun ZoeyInCarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ZoeyDarkColorScheme,
        content = content
    )
}
