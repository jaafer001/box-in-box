package com.example.boxinbox.ui.them

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PlayerXColor = Color(0xFF378ADD)   // Blue
val PlayerOColor = Color(0xFFD85A30)   // Coral
val ActiveBoardColor = Color(0xFF1D9E75)
val WonXColor = Color(0xFF85B7EB)
val WonOColor = Color(0xFFF0997B)
val DrawColor = Color(0xFFB4B2A9)
val NeutralColor = Color(0xFFF1EFE8)

private val LightColors = lightColorScheme(
    primary = Color(0xFF534AB7),
    onPrimary = Color.White,
    background = Color(0xFFF8F7F4),
    surface = Color.White,
    onBackground = Color(0xFF2C2C2A),
    onSurface = Color(0xFF2C2C2A),
)

@Composable
fun UltimateTTTTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}