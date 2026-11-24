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
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE8CE),
    onSecondaryContainer = Color(0xFF092010),
    tertiary = Color(0xFF3D6B47),
    background = Color(0xFFF5FBF4),
    onBackground = Color(0xFF161D17),
    surface = Color(0xFFF5FBF4),
    onSurface = Color(0xFF161D17),
    surfaceVariant = Color(0xFFDCE8DC),
    onSurfaceVariant = Color(0xFF404B41),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF6EE),
    surfaceContainer = Color(0xFFE8F1E8),
    surfaceContainerHigh = Color(0xFFE2EBE2),
    surfaceContainerHighest = Color(0xFFDCE5DC),
    outline = Color(0xFF707D72),
    outlineVariant = Color(0xFFC0CCC1),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8EE595),
    onPrimary = Color(0xFF003910),
    primaryContainer = Color(0xFF00531A),
    onPrimaryContainer = Color(0xFFA6F5A8),
    secondary = Color(0xFFB5CCB6),
    onSecondary = Color(0xFF1F3522),
    secondaryContainer = Color(0xFF3A4D3D),
    onSecondaryContainer = Color(0xFFD0E9D0),
    tertiary = Color(0xFFA1CFD3),
    background = Color(0xFF0E1510),
    onBackground = Color(0xFFE0EBE1),
    surface = Color(0xFF0E1510),
    onSurface = Color(0xFFE0EBE1),
    surfaceVariant = Color(0xFF3D4A40),
    onSurfaceVariant = Color(0xFFC0CCC2),
    surfaceContainerLowest = Color(0xFF0A110C),
    surfaceContainerLow = Color(0xFF131C16),
    surfaceContainer = Color(0xFF172019),
    surfaceContainerHigh = Color(0xFF212B25),
    surfaceContainerHighest = Color(0xFF2C362F),
    outline = Color(0xFF8A9689),
    outlineVariant = Color(0xFF404C43),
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
