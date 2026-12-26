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
import androidx.compose.ui.unit.dp

/** Glowing orb: breathes slowly when idle, pulses quickly while MOTA speaks. */
@Composable
fun VoiceOrb(speaking: Boolean) {
    // key() restarts the animation when the speed changes.
    key(speaking) {
        val transition = rememberInfiniteTransition(label = "orb")
        val pulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (speaking) 450 else 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        Canvas(Modifier.size(200.dp)) {
            val grow = if (speaking) 0.22f else 0.08f
            val core = size.minDimension / 2 * (0.55f + grow * pulse)
            val glow = size.minDimension / 2
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x9900E5FF), Color(0x332979FF), Color.Transparent),
                    center = center,
                    radius = glow
                ),
                radius = glow
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB3F6FF), Color(0xFF00E5FF), Color(0xFF2962FF)),
                    center = center,
                    radius = core
                ),
                radius = core
            )
        }
    }
}
