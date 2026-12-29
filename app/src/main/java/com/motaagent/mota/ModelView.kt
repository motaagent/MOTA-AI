package com.motaagent.mota

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Shows a model that turns by itself until the finger takes over. */
@Composable
fun ModelDialog(model: Model, onClose: () -> Unit) {
    var yaw by remember(model) { mutableStateOf(0.6f) }
    var pitch by remember(model) { mutableStateOf(0.4f) }
    var touched by remember(model) { mutableStateOf(false) }
    LaunchedEffect(model) {
        var last = withFrameMillis { it }
        while (!touched) {
            val now = withFrameMillis { it }
            yaw += (now - last) * 0.0006f
            last = now
        }
    }
    val reach = remember(model) {
        model.faces.flatMap { it.points }.maxOfOrNull { sqrt(it.x * it.x + it.y * it.y + it.z * it.z) }?.coerceAtLeast(1f) ?: 1f
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(tr("থ্রিডি: ", "3D: ") + model.name) },
        text = {
            Canvas(
                Modifier.fillMaxWidth().height(300.dp).pointerInput(model) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        touched = true
                        yaw += drag.x * 0.01f
                        pitch = (pitch + drag.y * 0.01f).coerceIn(-1.4f, 1.4f)
                    }
                }
            ) {
                val scale = size.minDimension * 0.46f / reach
                fun turn(p: V3): V3 {
                    val x = p.x * cos(yaw) + p.z * sin(yaw)
                    val z = -p.x * sin(yaw) + p.z * cos(yaw)
                    return V3(x, p.y * cos(pitch) - z * sin(pitch), p.y * sin(pitch) + z * cos(pitch))
                }
                // Far faces are painted first so that near ones cover them.
                model.faces.map { face -> face to face.points.map { turn(it) } }
                    .sortedBy { (_, p) -> p.sumOf { it.z.toDouble() } / p.size }
                    .forEach { (face, p) ->
                        val a = V3(p[1].x - p[0].x, p[1].y - p[0].y, p[1].z - p[0].z)
                        val last = p[p.size - 2]
                        val b = V3(last.x - p[0].x, last.y - p[0].y, last.z - p[0].z)
                        val nx = a.y * b.z - a.z * b.y
                        val ny = a.z * b.x - a.x * b.z
                        val nz = a.x * b.y - a.y * b.x
                        val length = sqrt(nx * nx + ny * ny + nz * nz)
                        val light = if (length < 1e-4f) 0.7f else 0.45f + 0.55f * abs(nx * 0.3f + ny * 0.6f + nz * 0.74f) / length
                        val base = Color(face.color)
                        val path = Path()
                        p.forEachIndexed { i, v ->
                            val at = Offset(center.x + v.x * scale, center.y - v.y * scale)
                            if (i == 0) path.moveTo(at.x, at.y) else path.lineTo(at.x, at.y)
                        }
                        path.close()
                        drawPath(path, Color(base.red * light, base.green * light, base.blue * light))
                    }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(tr("বন্ধ", "Close")) } }
    )
}
