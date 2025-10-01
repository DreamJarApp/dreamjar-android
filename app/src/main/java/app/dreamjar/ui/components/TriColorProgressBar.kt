package app.dreamjar.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A three-layer progress bar:
 * - Grey base (track)
 * - Blue (or light brown) for current saved progress
 * - Green overlay for the extra progress (animated)
 */
@Composable
fun TriColorProgressBar(
    savedProgress: Float,      // saved / target
    newProgress: Float,        // (saved+typed) / target
    modifier: Modifier = Modifier,
    baseColor: Color = Color.LightGray,
    savedColor: Color = Color(0xFF1565C0), // blue
    deltaColor: Color = Color(0xFF2E7D32)  // green
) {
    val animatedDelta by animateFloatAsState(
        targetValue = newProgress,
        animationSpec = tween(durationMillis = 2000) // slow noticeable animation
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .background(baseColor)
    ) {
        // Saved portion
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = savedProgress.coerceIn(0f, 1f))
                .height(10.dp)
                .background(savedColor)
        )
        // Delta portion
        if (animatedDelta > savedProgress) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedDelta.coerceIn(0f, 1f))
                    .height(10.dp)
                    .background(deltaColor)
            )
        }
    }
}
