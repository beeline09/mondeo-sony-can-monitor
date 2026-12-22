package ru.mondeosonycan.adg.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The purple and the teal of the original app, kept so the emulator looks the same as before. */
private val Purple = Color(0xFF6200EE)
private val Teal = Color(0xFF03DAC5)

// The surfaces are named here because the window is painted with them as well, see res/values/colors.xml
private val LightSurface = Color(0xFFFEF7FF)
private val DarkSurface = Color(0xFF1C1B1F)

private val LightColors = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    secondary = Teal,
    onSecondary = Color.Black,
    surface = LightSurface,
    background = LightSurface,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFBB86FC),
    secondary = Teal,
    surface = DarkSurface,
    background = DarkSurface,
)

@Composable
fun MondeoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}
