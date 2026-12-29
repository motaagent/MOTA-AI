package com.motaagent.mota

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val Cyan = Color(0xFF12E8FF)
private val Blue = Color(0xFF2458FF)
private val Violet = Color(0xFF8B1CFF)

/** The opening animation: rings turn around the logo, then the name appears. A tap skips it. */
@Composable
fun Splash(onDone: () -> Unit) {
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        time.animateTo(1f, tween(2800, easing = LinearEasing))
        onDone()
    }
    val t = time.value
    val grow = min(1f, t / 0.35f)
    val fade = if (t > 0.9f) (1f - t) / 0.1f else 1f
    Box(
        Modifier.fillMaxSize().alpha(fade).background(Color(0xFF020218))
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onDone),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val unit = size.minDimension * 0.5f
            val middle = center
            // Small lights flying out from the middle.
            for (i in 0 until 60) {
                val angle = i * 2.39996f
                val far = ((t * 1.3f + i * 0.037f) % 1f)
                val at = middle + Offset(cos(angle), sin(angle)) * (unit * (0.35f + far * 1.2f))
                drawCircle(if (i % 3 == 0) Violet else Cyan, unit * 0.008f, at, alpha = (1f - far) * grow)
            }
            fun arc(radius: Float, start: Float, sweep: Float, color: Color, width: Float) {
                val r = unit * radius * (0.6f + 0.4f * grow)
                drawArc(
                    color, start, sweep, false, middle - Offset(r, r), Size(r * 2, r * 2),
                    alpha = grow, style = Stroke(unit * width, cap = StrokeCap.Round)
                )
            }
            for (k in 0..2) arc(0.9f, t * 300f + k * 120f, 70f, Cyan, 0.012f)
            for (k in 0..1) arc(0.78f, -t * 420f + k * 180f, 130f, Blue, 0.022f)
            for (k in 0..5) arc(0.68f, t * 200f + k * 60f, 24f, Violet, 0.01f)
            arc(1.02f, -t * 150f, 300f, Blue.copy(alpha = 0.45f), 0.004f)
        }
        Image(
            painterResource(R.drawable.logo), null,
            Modifier.size(150.dp).scale(0.5f + 0.5f * grow).alpha(grow)
        )
        Column(
            Modifier.fillMaxSize().padding(bottom = 90.dp).alpha(((t - 0.35f) / 0.25f).coerceIn(0f, 1f)),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("MOTA", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = 12.sp)
            Text(tr("সব সময় আপনার পাশে, বস", "Always at your side, boss"), color = Cyan, fontSize = 14.sp)
        }
    }
}
