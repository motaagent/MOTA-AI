package com.motaagent.mota

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/** Glowing orb whose colour and pulse show what MOTA is doing. */
@Composable
fun VoiceOrb(mode: Mode, size: Dp) {
    // key() restarts the animation when the speed changes.
    key(mode) {
        val duration = when (mode) {
            Mode.IDLE -> 2200
            Mode.LISTENING -> 800
            Mode.THINKING -> 300
            Mode.SPEAKING -> 450
        }
        val grow = when (mode) {
            Mode.IDLE -> 0.08f
            Mode.LISTENING -> 0.30f
            Mode.THINKING -> 0.12f
            Mode.SPEAKING -> 0.22f
        }
        // Listening glows green, thinking purple, otherwise cyan.
        val tint = when (mode) {
            Mode.LISTENING -> Color(0xFF1DE9B6)
            Mode.THINKING -> Color(0xFF7C4DFF)
            else -> Color(0xFF00E5FF)
        }
        val transition = rememberInfiniteTransition(label = "orb")
        val pulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(duration, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        Canvas(Modifier.size(size)) {
            val core = this.size.minDimension / 2 * (0.55f + grow * pulse)
            val glow = this.size.minDimension / 2
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = 0.6f), Color(0x332979FF), Color.Transparent),
                    center = center,
                    radius = glow
                ),
                radius = glow
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB3F6FF), tint, Color(0xFF2962FF)),
                    center = center,
                    radius = core
                ),
                radius = core
            )
        }
    }
}
