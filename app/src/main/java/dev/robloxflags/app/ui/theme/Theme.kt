package dev.robloxflags.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B7A1E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA6F5A8),
    onPrimaryContainer = Color(0xFF002205),
    secondary = Color(0xFF4F6B50),
    tertiary = Color(0xFF3D6B47),
    background = Color(0xFFF5FBF4),
    surface = Color(0xFFF5FBF4),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8EE595),
    onPrimary = Color(0xFF003910),
    primaryContainer = Color(0xFF00531A),
    onPrimaryContainer = Color(0xFFA6F5A8),
    secondary = Color(0xFFB5CCB6),
    tertiary = Color(0xFFA1CFD3),
    background = Color(0xFF0E1510),
    surface = Color(0xFF0E1510),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        content = content
    )
}
