package app.dreamjar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Our custom color palette
val BluePrimary = Color(0xFF1565C0)   // Deep Blue
val BrownSecondary = Color(0xFF570303) // Dark brown-red
val GoldTertiary = Color(0xFFFFD700)   // Gold
val BackgroundLight = Color(0xFFF5F5F5)

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    secondary = BrownSecondary,
    tertiary = GoldTertiary,
    background = BackgroundLight,
    surface = Color.White
)

@Composable
fun DreamJarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}
