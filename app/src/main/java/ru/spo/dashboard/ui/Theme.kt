package ru.spo.dashboard.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Цвета-акценты из `const colors` в HTML. */
val AccentColors = listOf(
    0xFF6750A4, 0xFF006A60, 0xFF0061A4, 0xFF8C4A60, 0xFF7A5900, 0xFF465F91, 0xFF52634A,
).map { it.toInt() }

/**
 * CSS-переменные из :root → ColorScheme.
 * --primary → primary, --bg → background, --surface → surface,
 * --surface2 → surfaceVariant, --text → onSurface, --muted → onSurfaceVariant, --outline → outline.
 */
@Composable
fun SpoTheme(accent: Color, dark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            background = Color(0xFF141218),
            onBackground = Color(0xFFE7E1E9),
            surface = Color(0xFF211F26),
            onSurface = Color(0xFFE7E1E9),
            surfaceVariant = Color(0xFF302D37),
            onSurfaceVariant = Color(0xFFC9C3CF),
            outline = Color(0xFF49454F),
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            background = Color(0xFFF7F5FB),
            onBackground = Color(0xFF1D1B20),
            surface = Color.White,
            onSurface = Color(0xFF1D1B20),
            surfaceVariant = Color(0xFFF0EDF7),
            onSurfaceVariant = Color(0xFF686570),
            outline = Color(0xFFDED9E5),
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
