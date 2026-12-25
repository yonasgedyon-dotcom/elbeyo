package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LoopPost
import com.example.model.formatCount
import com.example.ui.theme.LoopCyan
import com.example.ui.theme.LoopIvory
import com.example.ui.theme.LoopMist
import com.example.ui.theme.LoopRose
import com.example.ui.theme.LoopVoid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ReelOverlayCard(
    post: LoopPost,
    isActive: Boolean,
    isLiked: Boolean,
    isSaved: Boolean,
    isFollowing: Boolean,
    onDoubleTapLike: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
    onShare: () -> Unit,
    onDeletePost: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var isPaused by remember(post.id) { mutableStateOf(false) }
    var isMuted by remember(post.id) { mutableStateOf(false) }
    var isScrubbing by remember(post.id) { mutableStateOf(false) }
    var progress by remember(post.id) { mutableFloatStateOf(0f) }
    var realDurationSec by remember(post.id) { mutableIntStateOf(post.durationSec) }
    var seekToken by remember(post.id) { mutableIntStateOf(0) }
    var seekRequest by remember(post.id) { mutableStateOf<Pair<Int, Float>?>(null) }
    var scrubberWidthPx by remember { mutableIntStateOf(1) }

    var burstOffset by remember { mutableStateOf<Offset?>(null) }
    val burstScale = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    val isPlaying = isActive && !isPaused && !isScrubbing

    // Drive smooth controllable playback progress that ACTUALLY pauses & scrubs!
    LaunchedEffect(isPlaying, post.id, post.isVideo) {
        if (!isPlaying || post.isVideo) return@LaunchedEffect
        var lastNanos = 0L
        val dur = post.durationSec.coerceAtLeast(3).toFloat()
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.1f)
                    progress = (progress + dt / dur) % 1f
                }
                lastNanos = now
            }
        }
    }

    // Auto-reset pause when swiping away
    LaunchedEffect(isActive) {
        if (!isActive) {
            isPaused = false
            isScrubbing = false
        }
    }

    // Spinning vinyl record rotation
    val spinTransition = rememberInfiniteTransition(label = "vinyl_${post.id}")
    val discAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "disc_angle",
    )

    val likeScale by animateFloatAsState(
        targetValue = if (isLiked) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "like_scale",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // LAYER 1: Full-bleed video/photo/canvas + touch surface strictly UNDER all buttons!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(post.id) {
                    detectTapGestures(
                        onTap = { isPaused = !isPaused },
                        onDoubleTap = { offset ->
                            onDoubleTapLike()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            burstOffset = offset
                            scope.launch {
                                burstScale.snapTo(0.2f)
                                burstScale.animateTo(
                                    targetValue = 1.15f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                )
                                delay(320)
                                burstScale.animateTo(0f, tween(180))
                                burstOffset = null
                            }
                        },
                    )
                },
        ) {
            ReelBackdrop(
                post = post,
                isPlaying = isPlaying,
                isMuted = isMuted,
                playbackProgress = progress,
                seekRequest = seekRequest,
                onRealProgress = { curMs, durMs ->
                    if (!isScrubbing && durMs > 0) {
                        progress = (curMs.toFloat() / durMs).coerceIn(0f, 1f)
                        realDurationSec = (durMs / 1000).coerceAtLeast(1)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        // LAYER 2: Centered tap-to-resume Play indicator
        AnimatedVisibility(
            visible = isPaused && !isScrubbing,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0x73000000))
                    .clickable { isPaused = false }
                    .testTag("reel_resume_button_${post.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.desc_pause),
                    tint = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.size(48.dp),
                )
            }
        }

        // Timestamp pill while scrubbing the progress bar
        AnimatedVisibility(
            visible = isScrubbing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp),
        ) {
            val curSec = (progress * realDurationSec).roundToInt()
            val curLabel = String.format("%d:%02d", curSec / 60, curSec % 60)
            val durLabel = String.format("%d:%02d", realDurationSec / 60, realDurationSec % 60)
            Surface(
                color = Color(0xCC000000),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = "$curLabel / $durLabel",
                    style = MaterialTheme.typography.titleMedium,
                    color = LoopIvory,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        // Double-tap heart burst animation at exact finger position!
        burstOffset?.let { pos ->
            val halfPx = with(density) { 46.dp.toPx() }
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = LoopRose,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (pos.x - halfPx).roundToInt(),
                            (pos.y - halfPx).roundToInt(),
                        )
                    }
                    .size((92f * burstScale.value.coerceAtLeast(0.01f)).dp),
            )
        }

        // LAYER 3: Right-side vertical engagement rail (receives clean top-priority touches!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 46.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Avatar + Follow badge
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(62.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(post.avatarColorHex))
                        .border(2.dp, LoopIvory, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = post.displayName.firstOrNull()?.uppercase() ?: "L",
                        style = MaterialTheme.typography.titleLarge,
                        color = LoopVoid,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (!post.isUserPost) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .minimumInteractiveComponentSize()
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (isFollowing) LoopCyan else LoopRose)
                            .clickable(onClick = onToggleFollow)
                            .testTag("follow_button_${post.id}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isFollowing) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.desc_follow),
                            tint = if (isFollowing) LoopVoid else LoopIvory,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            RailActionButton(
                icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                tint = if (isLiked) LoopRose else LoopIvory,
                count = formatCount(post.baseLikes + if (isLiked) 1 else 0),
                contentDescription = stringResource(R.string.desc_like),
                testTag = "like_button_${post.id}",
                iconScale = likeScale,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleLike()
                },
            )

            RailActionButton(
                icon = Icons.Rounded.ChatBubble,
                tint = LoopIvory,
                count = formatCount(post.comments.size),
                contentDescription = stringResource(R.string.desc_comment),
                testTag = "comment_button_${post.id}",
                onClick = onOpenComments,
            )

            RailActionButton(
                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                tint = if (isSaved) LoopCyan else LoopIvory,
                count = formatCount(post.baseBookmarks + if (isSaved) 1 else 0),
                contentDescription = stringResource(R.string.desc_bookmark),
                testTag = "bookmark_button_${post.id}",
                onClick = onToggleSave,
            )

            RailActionButton(
                icon = Icons.Rounded.Share,
                tint = LoopIvory,
                count = formatCount(post.sharesCount),
                contentDescription = stringResource(R.string.desc_share),
                testTag = "share_button_${post.id}",
                onClick = onShare,
            )

            // Mute/Unmute toggle directly on the rail!
            IconButton(
                onClick = { isMuted = !isMuted },
                modifier = Modifier.testTag("mute_button_${post.id}"),
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.desc_sound),
                    tint = if (isMuted) LoopMist else LoopIvory,
                    modifier = Modifier.size(24.dp),
                )
            }

            if (onDeletePost != null) {
                IconButton(
                    onClick = onDeletePost,
                    modifier = Modifier.testTag("delete_post_${post.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = LoopMist,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Spinning vinyl sound disc (tapping toggles play/pause!)
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .rotate(if (isPlaying) discAngle else 0f)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF3E3E4E), Color(0xFF14141A), Color(0xFF282834)),
                        ),
                    )
                    .border(2.dp, Color(0xFF4F4F62), CircleShape)
                    .clickable { isPaused = !isPaused },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(post.vibe.accent),
                )
            }
        }

        // LAYER 4: Bottom-left creator handle, caption with #hashtags, and audio ticker
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.76f)
                .padding(start = 16.dp, bottom = 46.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "@${post.handle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = LoopIvory,
                    fontWeight = FontWeight.Bold,
                )
                if (post.verified) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = stringResource(R.string.desc_verified),
                        tint = LoopCyan,
                        modifier = Modifier.size(16.dp),
                    )
                }
                if (post.isUserPost) {
                    Surface(
                        color = LoopRose.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "You",
                            style = MaterialTheme.typography.labelSmall,
                            color = LoopIvory,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            val captionText = remember(post.caption, post.hashtags) {
                buildAnnotatedString {
                    append(post.caption)
                    val missingTags = post.hashtags.filter { !post.caption.contains("#$it", ignoreCase = true) }
                    if (missingTags.isNotEmpty()) {
                        append("  ")
                        missingTags.forEachIndexed { i, tag ->
                            withStyle(SpanStyle(color = LoopIvory, fontWeight = FontWeight.SemiBold)) {
                                append("#$tag")
                            }
                            if (i < missingTags.lastIndex) append(" ")
                        }
                    }
                }
            }
            Text(
                text = captionText,
                style = MaterialTheme.typography.bodyLarge,
                color = LoopIvory.copy(alpha = 0.94f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = stringResource(R.string.desc_sound),
                    tint = LoopIvory,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = post.soundTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LoopIvory.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // LAYER 5: Interactive Scrubbable Playback Progress Bar (drag OR tap anywhere along bottom!)
        val barHeight by animateFloatAsState(
            targetValue = if (isScrubbing) 8f else 3f,
            label = "scrubber_height",
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
                .onSizeChanged { scrubberWidthPx = it.width.coerceAtLeast(1) }
                .pointerInput(post.id) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / scrubberWidthPx).coerceIn(0f, 1f)
                        progress = frac
                        seekToken += 1
                        seekRequest = seekToken to frac
                    }
                }
                .pointerInput(post.id) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            val frac = (offset.x / scrubberWidthPx).coerceIn(0f, 1f)
                            progress = frac
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val frac = (change.position.x / scrubberWidthPx).coerceIn(0f, 1f)
                            progress = frac
                        },
                        onDragEnd = {
                            isScrubbing = false
                            seekToken += 1
                            seekRequest = seekToken to progress
                        },
                        onDragCancel = {
                            isScrubbing = false
                        },
                    )
                }
                .testTag("reel_scrubber_${post.id}"),
            contentAlignment = Alignment.BottomStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp)
                    .height(barHeight.dp)
                    .background(Color.White.copy(alpha = 0.24f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(barHeight.dp)
                        .background(if (isScrubbing) LoopCyan else LoopIvory.copy(alpha = 0.92f)),
                )
            }
        }
    }
}

@Composable
private fun RailActionButton(
    icon: ImageVector,
    tint: Color,
    count: String,
    contentDescription: String,
    testTag: String,
    iconScale: Float = 1f,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size((30f * iconScale).dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall,
            color = LoopIvory,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
