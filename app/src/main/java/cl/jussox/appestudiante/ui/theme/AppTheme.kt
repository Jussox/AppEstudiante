package cl.jussox.appestudiante.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AppBackground = Color(0xFF171421)
val AppSurface = Color(0xFF292538)
val AppSurfaceAlt = Color(0xFF342D45)
val AppLilac = Color(0xFFC18BFF)
val AppText = Color(0xFFF7F2FC)
val AppMuted = Color(0xFFBDB5C9)
val AppPink = Color(0xFFE6A4D7)

private val AppColors = darkColorScheme(
    primary = AppLilac,
    secondary = AppPink,
    background = AppBackground,
    surface = AppSurface,
    onPrimary = Color(0xFF24172F),
    onBackground = AppText,
    onSurface = AppText
)

@Composable
fun AppEstudianteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, content = content)
}
