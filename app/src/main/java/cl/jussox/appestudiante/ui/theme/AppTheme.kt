package cl.jussox.appestudiante.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private data class AppPalette(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val pink: Color
)

private val DarkPalette = AppPalette(
    background = Color(0xFF171421),
    surface = Color(0xFF292538),
    surfaceAlt = Color(0xFF342D45),
    accent = Color(0xFFC18BFF),
    text = Color(0xFFF7F2FC),
    muted = Color(0xFFBDB5C9),
    pink = Color(0xFFE6A4D7)
)
private val LightPalette = AppPalette(
    background = Color(0xFFF7F3FB),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFEDE5F7),
    accent = Color(0xFF8950C8),
    text = Color(0xFF241B2D),
    muted = Color(0xFF716779),
    pink = Color(0xFFB85B9E)
)

private val LocalAppPalette = staticCompositionLocalOf { DarkPalette }

val AppBackground: Color @Composable get() = LocalAppPalette.current.background
val AppSurface: Color @Composable get() = LocalAppPalette.current.surface
val AppSurfaceAlt: Color @Composable get() = LocalAppPalette.current.surfaceAlt
val AppLilac: Color @Composable get() = LocalAppPalette.current.accent
val AppText: Color @Composable get() = LocalAppPalette.current.text
val AppMuted: Color @Composable get() = LocalAppPalette.current.muted
val AppPink: Color @Composable get() = LocalAppPalette.current.pink

private fun accentColor(name: String, dark: Boolean): Color = when (name) {
    "Rosa" -> if (dark) Color(0xFFE6A4D7) else Color(0xFFB84F91)
    "Azul" -> if (dark) Color(0xFF79AFFF) else Color(0xFF326BC0)
    "Verde" -> if (dark) Color(0xFF75D2B2) else Color(0xFF23866A)
    "Naranja" -> if (dark) Color(0xFFFFB36B) else Color(0xFFB96524)
    else -> if (dark) Color(0xFFC18BFF) else Color(0xFF8950C8)
}

@Composable
fun AppEstudianteTheme(
    themeMode: String = "Oscuro",
    accent: String = "Lila",
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        "Claro" -> false
        "Sistema" -> androidx.compose.foundation.isSystemInDarkTheme()
        else -> true
    }
    val base = if (dark) DarkPalette else LightPalette
    val palette = base.copy(accent = accentColor(accent, dark))
    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.pink,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color(0xFF24172F),
            onBackground = palette.text,
            onSurface = palette.text
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.pink,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color.White,
            onBackground = palette.text,
            onSurface = palette.text
        )
    }
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
