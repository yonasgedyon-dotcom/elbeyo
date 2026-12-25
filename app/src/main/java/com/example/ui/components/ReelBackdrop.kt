package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.model.LoopPost
import com.example.model.ReelVibe
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ReelBackdrop(
    post: LoopPost,
    isPlaying: Boolean,
    isThumbnail: Boolean = false,
    isMuted: Boolean = false,
    playbackProgress: Float = 0f,
    seekRequest: Pair<Int, Float>? = null,
    onRealProgress: ((currentMs: Int, durationMs: Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "reel_anim_${post.id}")
    val kenBurns by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ken_burns",
    )

    val phase = if (isThumbnail) 0.22f else playbackProgress

    Box(modifier = modifier.fillMaxSize()) {
        when {
            post.mediaUri != null && post.isVideo && !isThumbnail -> {
                LocalVideoPlayer(
                    uriString = post.mediaUri,
                    isPlaying = isPlaying,
                    isMuted = isMuted,
                    seekRequest = seekRequest,
                    onRealProgress = onRealProgress,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            post.mediaUri != null -> {
                AsyncImage(
                    model = Uri.parse(post.mediaUri),
                    contentDescription = stringResource(R.string.desc_user_media),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = if (isPlaying && !isThumbnail) kenBurns else 1f
                            scaleX = s
                            scaleY = s
                        },
                )
            }
            else -> {
                VibeCanvasArtwork(
                    vibe = post.vibe,
                    phase = phase,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Subtle readability gradient scrim at top & bottom (stronger on full feed)
        if (!isThumbnail) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x66000000),
                            0.22f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1f to Color(0xCC000000),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.6f to Color.Transparent,
                            1f to Color(0xB3000000),
                        ),
                    ),
            )
        }
    }
}

private class VideoPlayerHolder {
    var view: VideoView? = null
    var mediaPlayer: android.media.MediaPlayer? = null
    var lastSeekToken: Int = -1
}

@Composable
private fun LocalVideoPlayer(
    uriString: String,
    isPlaying: Boolean,
    isMuted: Boolean,
    seekRequest: Pair<Int, Float>?,
    onRealProgress: ((currentMs: Int, durationMs: Int) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val uri = remember(uriString) { Uri.parse(uriString) }
    val holder = remember(uriString) { VideoPlayerHolder() }

    DisposableEffect(uriString) {
        onDispose {
            runCatching { holder.view?.stopPlayback() }
            holder.view = null
            holder.mediaPlayer = null
        }
    }

    // Apply mute state live when toggled
    androidx.compose.runtime.LaunchedEffect(isMuted, holder.mediaPlayer) {
        runCatching {
            val vol = if (isMuted) 0f else 1f
            holder.mediaPlayer?.setVolume(vol, vol)
        }
    }

    // Poll real playback position while playing
    androidx.compose.runtime.LaunchedEffect(isPlaying, uriString) {
        while (isPlaying) {
            val view = holder.view
            if (view != null && view.duration > 0) {
                onRealProgress?.invoke(view.currentPosition, view.duration)
            }
            kotlinx.coroutines.delay(120)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            VideoView(context).apply {
                holder.view = this
                // Never let VideoView swallow Compose swipes, taps, or double-taps
                isClickable = false
                isFocusable = false
                isFocusableInTouchMode = false
                setOnTouchListener { _, _ -> false }
                setVideoURI(uri)
                setOnPreparedListener { mp ->
                    holder.mediaPlayer = mp
                    mp.isLooping = true
                    mp.setVideoScalingMode(android.media.MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                    val vol = if (isMuted) 0f else 1f
                    mp.setVolume(vol, vol)
                    if (isPlaying) start() else pause()
                }
            }
        },
        update = { view ->
            runCatching {
                val vol = if (isMuted) 0f else 1f
                holder.mediaPlayer?.setVolume(vol, vol)
                if (seekRequest != null && seekRequest.first != holder.lastSeekToken && view.duration > 0) {
                    holder.lastSeekToken = seekRequest.first
                    val targetMs = (seekRequest.second.coerceIn(0f, 1f) * view.duration).toInt()
                    view.seekTo(targetMs)
                }
                if (isPlaying && !view.isPlaying) {
                    view.start()
                } else if (!isPlaying && view.isPlaying) {
                    view.pause()
                }
            }
        },
    )
}

@Composable
fun VibeCanvasArtwork(
    vibe: ReelVibe,
    phase: Float,
    modifier: Modifier = Modifier,
) {
    val t = phase * (PI * 2.0).toFloat()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(vibe.topColor, vibe.midColor, vibe.bottomColor),
            ),
        )

        when (vibe) {
            ReelVibe.NEON_DRIVE -> drawNeonDrive(w, h, phase, t, vibe.accent)
            ReelVibe.SUNSET_RIDGE -> drawSunsetRidge(w, h, phase, t, vibe.accent)
            ReelVibe.OCEAN_DRIFT -> drawOceanDrift(w, h, t, vibe.accent)
            ReelVibe.GOLDEN_BEAT -> drawGoldenBeat(w, h, phase, t, vibe.accent)
            ReelVibe.MIDNIGHT_RAIN -> drawMidnightRain(w, h, phase, vibe.accent)
            ReelVibe.AURORA_SKY -> drawAuroraSky(w, h, t, vibe.accent)
            ReelVibe.CHERRY_PULSE -> drawBokehOrbs(w, h, t, vibe.accent, Color(0xFFFF80B5))
            ReelVibe.COFFEE_LOFI -> drawCoffeeLofi(w, h, t, vibe.accent)
        }
    }
}

private fun DrawScope.drawNeonDrive(w: Float, h: Float, phase: Float, t: Float, accent: Color) {
    val horizonY = h * 0.48f
    // Glowing synth sun
    val sunCenter = Offset(w * 0.5f, horizonY - h * 0.06f)
    val sunR = w * 0.24f
    drawCircle(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFFE66D), Color(0xFFFE2C55)),
            startY = sunCenter.y - sunR,
            endY = sunCenter.y + sunR,
        ),
        radius = sunR,
        center = sunCenter,
    )
    // Retro scanlines across sun
    for (i in 0..5) {
        val sy = sunCenter.y + i * (sunR * 0.16f)
        drawRect(Color(0xFF28194B), Offset(sunCenter.x - sunR, sy), Size(sunR * 2f, sunR * 0.055f))
    }
    // Perspective grid lines converging at horizon
    for (i in -5..5) {
        drawLine(
            color = accent.copy(alpha = 0.42f),
            start = Offset(w * 0.5f + i * w * 0.04f, horizonY),
            end = Offset(w * 0.5f + i * w * 0.24f, h),
            strokeWidth = 2.5f,
        )
    }
    for (i in 0..9) {
        val p = ((i / 10f + phase * 3f) % 1f)
        val y = horizonY + p * p * (h - horizonY)
        drawLine(
            color = accent.copy(alpha = 0.2f + p * 0.5f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 2f + p * 2.5f,
        )
    }
    // Pulsing equalizer hint
    drawCircle(
        color = accent.copy(alpha = 0.14f + 0.08f * sin(t * 2f)),
        radius = sunR * 1.45f,
        center = sunCenter,
    )
}

private fun DrawScope.drawSunsetRidge(w: Float, h: Float, phase: Float, t: Float, accent: Color) {
    val sunY = h * (0.36f + 0.03f * sin(t))
    drawCircle(
        brush = Brush.radialGradient(
            listOf(accent, Color(0xFFF6AE55), Color.Transparent),
            center = Offset(w * 0.5f, sunY),
            radius = w * 0.52f,
        ),
        radius = w * 0.52f,
        center = Offset(w * 0.5f, sunY),
    )
    drawCircle(accent, radius = w * 0.16f, center = Offset(w * 0.5f, sunY))

    // Layered silhouette mountain ridges
    val layers = listOf(
        Triple(0.56f, Color(0xFF7D3E52), 0.14f),
        Triple(0.67f, Color(0xFF4C2847), 0.18f),
        Triple(0.78f, Color(0xFF23182E), 0.12f),
    )
    layers.forEachIndexed { idx, (baseY, color, amp) ->
        val path = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * baseY)
            for (step in 1..6) {
                val x = w * (step / 6f)
                val peak = sin(step * 1.7f + idx * 1.3f + phase * 0.4f) * h * amp * 0.35f
                lineTo(x, h * baseY - abs(peak))
            }
            lineTo(w, h)
            close()
        }
        drawPath(path, color = color)
    }
}

private fun DrawScope.drawOceanDrift(w: Float, h: Float, t: Float, accent: Color) {
    drawCircle(
        color = accent.copy(alpha = 0.85f),
        radius = w * 0.12f,
        center = Offset(w * 0.68f, h * 0.24f),
    )
    drawCircle(
        color = accent.copy(alpha = 0.18f),
        radius = w * 0.32f,
        center = Offset(w * 0.68f, h * 0.24f),
    )
    for (row in 0..5) {
        val baseY = h * (0.46f + row * 0.095f)
        val alpha = 0.20f + row * 0.12f
        val path = Path().apply {
            moveTo(0f, h)
            var x = 0f
            while (x <= w + 24f) {
                val y = baseY + sin(x * 0.015f + t * (1f + row * 0.22f) + row) * (16f + row * 3f)
                lineTo(x, y)
                x += 24f
            }
            lineTo(w, h)
            close()
        }
        drawPath(path, color = accent.copy(alpha = alpha * 0.55f))
    }
}

private fun DrawScope.drawGoldenBeat(w: Float, h: Float, phase: Float, t: Float, accent: Color) {
    val center = Offset(w * 0.5f, h * 0.44f)
    for (ring in 1..4) {
        val r = w * (0.12f + ring * 0.10f) + sin(t * 2f + ring) * 14f
        drawCircle(
            color = accent.copy(alpha = (0.55f - ring * 0.1f).coerceAtLeast(0.1f)),
            radius = r,
            center = center,
            style = Stroke(width = 3.5f),
        )
    }
    // Animated circular equalizer bars
    val bars = 18
    val barW = (w * 0.68f) / bars
    val startX = w * 0.16f
    val midY = h * 0.44f
    for (i in 0 until bars) {
        val amp = 0.22f + 0.78f * abs(sin(t * 3.0f + i * 0.55f + phase * 6f))
        val bh = h * 0.22f * amp
        drawRoundRect(
            color = accent.copy(alpha = 0.72f),
            topLeft = Offset(startX + i * barW + 3f, midY - bh * 0.5f),
            size = Size((barW - 6f).coerceAtLeast(3f), bh),
            cornerRadius = CornerRadius(8f),
        )
    }
}

private fun DrawScope.drawMidnightRain(w: Float, h: Float, phase: Float, accent: Color) {
    // Distant city bokeh lights
    for (i in 0..8) {
        val bx = w * ((i * 0.14f + 0.08f) % 0.92f)
        val by = h * (0.56f + (i % 3) * 0.09f)
        drawCircle(
            color = accent.copy(alpha = 0.14f),
            radius = w * (0.05f + (i % 3) * 0.025f),
            center = Offset(bx, by),
        )
    }
    // Falling diagonal rain streaks
    for (i in 0..34) {
        val rx = ((i * 73.7f) % 100f) / 100f * w
        val speed = 2.0f + (i % 4) * 0.7f
        val py = (((i * 0.19f) + phase * speed) % 1.15f) * h - 40f
        drawLine(
            color = Color.White.copy(alpha = 0.18f + (i % 3) * 0.09f),
            start = Offset(rx, py),
            end = Offset(rx - 10f, py + 44f + (i % 3) * 18f),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawAuroraSky(w: Float, h: Float, t: Float, accent: Color) {
    // Stars
    for (i in 0..36) {
        val sx = ((i * 37.3f) % 100f) / 100f * w
        val sy = ((i * 23.9f) % 62f) / 100f * h
        val alpha = 0.35f + 0.55f * abs(sin(t + i * 0.7f))
        drawCircle(Color.White.copy(alpha = alpha), radius = (1.8f + (i % 3)), center = Offset(sx, sy))
    }
    // Sweeping aurora ribbons
    for (band in 0..2) {
        val path = Path()
        val yBase = h * (0.28f + band * 0.12f)
        path.moveTo(0f, yBase)
        for (s in 1..8) {
            val x = w * (s / 8f)
            val y = yBase + sin(t + s * 0.9f + band * 1.4f) * h * 0.07f
            path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = accent.copy(alpha = 0.28f + band * 0.08f),
            style = Stroke(width = h * 0.09f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawBokehOrbs(w: Float, h: Float, t: Float, accent: Color, secondary: Color) {
    for (i in 0..11) {
        val ox = w * (0.1f + ((i * 0.19f) % 0.85f)) + sin(t + i * 1.2f) * 26f
        val oy = h * (0.14f + ((i * 0.23f) % 0.72f)) + cos(t * 0.9f + i) * 28f
        val r = w * (0.06f + (i % 4) * 0.04f)
        drawCircle(
            color = (if (i % 2 == 0) accent else secondary).copy(alpha = 0.16f + (i % 3) * 0.05f),
            radius = r,
            center = Offset(ox, oy),
        )
    }
}

private fun DrawScope.drawCoffeeLofi(w: Float, h: Float, t: Float, accent: Color) {
    // Warm sunlit window circle
    drawCircle(
        color = accent.copy(alpha = 0.22f),
        radius = w * 0.34f,
        center = Offset(w * 0.5f, h * 0.42f),
    )
    // Gentle rising steam curls
    for (i in -1..1) {
        val path = Path()
        val bx = w * (0.5f + i * 0.11f)
        path.moveTo(bx, h * 0.58f)
        for (step in 1..6) {
            val sy = h * (0.58f - step * 0.05f)
            val sx = bx + sin(t * 1.5f + step * 0.9f + i) * 18f
            path.lineTo(sx, sy)
        }
        drawPath(
            path = path,
            color = accent.copy(alpha = 0.45f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )
    }
    // Cozy mug silhouette
    drawRoundRect(
        color = Color(0xFF281C17),
        topLeft = Offset(w * 0.34f, h * 0.55f),
        size = Size(w * 0.32f, h * 0.14f),
        cornerRadius = CornerRadius(28f),
    )
    drawArc(
        color = Color(0xFF281C17),
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.59f, h * 0.575f),
        size = Size(w * 0.14f, h * 0.085f),
        style = Stroke(width = 16f, cap = StrokeCap.Round),
    )
}
