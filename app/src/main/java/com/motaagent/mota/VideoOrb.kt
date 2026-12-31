package com.motaagent.mota

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView

/** Plays res/raw/orb.mp4 in a loop. */
private class OrbPlayer(private val view: TextureView) : TextureView.SurfaceTextureListener {
    private var player: MediaPlayer? = null
    private var ready = false
    var speed = 1f
        set(value) {
            field = value
            applySpeed()
        }

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        val context = view.context
        player = runCatching {
            MediaPlayer().apply {
                setDataSource(context, Uri.parse("android.resource://${context.packageName}/${R.raw.orb}"))
                setSurface(Surface(texture))
                isLooping = true
                setVolume(0f, 0f)
                setOnPreparedListener {
                    ready = true
                    it.start()
                    applySpeed()
                }
                prepareAsync()
            }
        }.getOrNull()
    }

    private fun applySpeed() {
        val current = player ?: return
        if (ready) runCatching { current.playbackParams = current.playbackParams.setSpeed(speed) }
    }

    fun release() {
        ready = false
        player?.release()
        player = null
    }

    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        release()
        return true
    }

    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {}
    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) {}
}

/** The orb video. It turns faster and pulses while MOTA listens, thinks or speaks. */
@Composable
fun VideoOrb(mode: Mode, size: Dp, background: Color, onTap: () -> Unit = {}) {
    val speed = when (mode) {
        Mode.IDLE -> 0.6f
        Mode.LISTENING -> 1.2f
        Mode.THINKING -> 2.0f
        Mode.SPEAKING -> 1.7f
    }
    val pulse = key(mode) {
        val transition = rememberInfiniteTransition(label = "orb")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = when (mode) {
                Mode.SPEAKING -> 1.09f
                Mode.LISTENING -> 1.05f
                else -> 1.01f
            },
            animationSpec = infiniteRepeatable(tween(if (mode == Mode.SPEAKING) 330 else 900), RepeatMode.Reverse),
            label = "pulse"
        )
        value
    }
    val holder = remember { arrayOfNulls<OrbPlayer>(1) }
    Box(Modifier.size(size).graphicsLayer { scaleX = pulse; scaleY = pulse }.clip(CircleShape).clickable(onClick = onTap)) {
        AndroidView(
            factory = { context ->
                TextureView(context).also { view ->
                    val player = OrbPlayer(view)
                    holder[0] = player
                    view.surfaceTextureListener = player
                }
            },
            update = { holder[0]?.speed = speed },
            onRelease = { holder[0]?.release() },
            modifier = Modifier.fillMaxSize()
        )
        // Fades the square edges of the video into the screen.
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    0.84f to Color.Transparent,
                    1.0f to background,
                    center = center,
                    radius = this.size.minDimension / 2
                )
            )
        }
    }
}
