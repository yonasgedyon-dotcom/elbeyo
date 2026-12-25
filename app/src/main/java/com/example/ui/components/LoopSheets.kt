package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LoopPost
import com.example.model.ReelVibe
import com.example.model.SampleSounds
import com.example.model.UserProfile
import com.example.ui.theme.LoopCyan
import com.example.ui.theme.LoopIvory
import com.example.ui.theme.LoopMist
import com.example.ui.theme.LoopOutline
import com.example.ui.theme.LoopRose
import com.example.ui.theme.LoopSurface
import com.example.ui.theme.LoopSurfaceHigh
import com.example.ui.theme.LoopVoid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(
    post: LoopPost,
    onPostComment: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(post.id) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LoopSurface,
        contentColor = LoopIvory,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.label_comments_title, post.comments.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = LoopIvory,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("comments_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.desc_close), tint = LoopIvory)
                }
            }

            if (post.comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.empty_comments),
                        style = MaterialTheme.typography.bodyMedium,
                        color = LoopMist,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    items(post.comments, key = { it.id }) { comment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(LoopSurfaceHigh),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = comment.handle.firstOrNull()?.uppercase() ?: "U",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LoopCyan,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "@${comment.handle}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LoopMist,
                                    )
                                    Text(
                                        text = comment.timeAgo,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LoopMist.copy(alpha = 0.7f),
                                    )
                                }
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = LoopIvory,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(stringResource(R.string.hint_comment), color = LoopMist) },
                    singleLine = true,
                    shape = RoundedCornerShape(999.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LoopCyan,
                        unfocusedBorderColor = LoopOutline,
                        focusedTextColor = LoopIvory,
                        unfocusedTextColor = LoopIvory,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onPostComment(draft)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) LoopRose else LoopSurfaceHigh)
                        .testTag("comment_send_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.action_send),
                        tint = LoopIvory,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateLoopSheet(
    onPublish: (caption: String, sound: String, vibe: ReelVibe, mediaUri: String?, isVideo: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var caption by remember { mutableStateOf("") }
    var selectedVibe by remember { mutableStateOf(ReelVibe.NEON_DRIVE) }
    var selectedSound by remember { mutableStateOf(SampleSounds.tracks.first()) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedIsVideo by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val mime = context.contentResolver.getType(uri).orEmpty()
            pickedIsVideo = mime.startsWith("video/")
            pickedUri = uri
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LoopSurface,
        contentColor = LoopIvory,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_create_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = LoopIvory,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("create_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.desc_close), tint = LoopIvory)
                }
            }

            // Real zero-permission Android Photo Picker for videos or photos!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        mediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("pick_media_button"),
                ) {
                    Icon(
                        imageVector = if (pickedIsVideo) Icons.Rounded.Videocam else Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = LoopCyan,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            pickedUri != null && pickedIsVideo -> stringResource(R.string.media_video_selected)
                            pickedUri != null -> stringResource(R.string.media_photo_selected)
                            else -> stringResource(R.string.action_pick_media)
                        },
                        color = LoopIvory,
                    )
                }
                if (pickedUri != null) {
                    TextButton(
                        onClick = {
                            pickedUri = null
                            pickedIsVideo = false
                        },
                        modifier = Modifier.height(52.dp),
                    ) {
                        Text(stringResource(R.string.action_clear_media), color = LoopRose)
                    }
                }
            }

            // Caption input
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text(stringResource(R.string.hint_caption), color = LoopMist) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LoopCyan,
                    unfocusedBorderColor = LoopOutline,
                    focusedTextColor = LoopIvory,
                    unfocusedTextColor = LoopIvory,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_caption_input"),
            )

            // Backdrop vibe picker (used when no custom photo/video is picked)
            if (pickedUri == null) {
                Text(
                    text = stringResource(R.string.label_pick_vibe),
                    style = MaterialTheme.typography.labelLarge,
                    color = LoopMist,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ReelVibe.entries) { vibe ->
                        val selected = selectedVibe == vibe
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedVibe = vibe }
                                .testTag("vibe_${vibe.id}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 62.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.verticalGradient(listOf(vibe.topColor, vibe.midColor, vibe.bottomColor)),
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) LoopCyan else LoopOutline,
                                        shape = RoundedCornerShape(14.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = LoopIvory)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = vibe.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) LoopIvory else LoopMist,
                            )
                        }
                    }
                }
            }

            // Sound track selector
            Text(
                text = stringResource(R.string.label_pick_sound),
                style = MaterialTheme.typography.labelLarge,
                color = LoopMist,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SampleSounds.tracks) { track ->
                    val selected = selectedSound == track
                    Surface(
                        color = if (selected) LoopCyan.copy(alpha = 0.2f) else LoopVoid,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .border(1.dp, if (selected) LoopCyan else LoopOutline, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedSound = track },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = if (selected) LoopCyan else LoopMist,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = track,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) LoopIvory else LoopMist,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onPublish(
                        caption,
                        selectedSound,
                        selectedVibe,
                        pickedUri?.toString(),
                        pickedIsVideo,
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoopRose,
                    contentColor = LoopIvory,
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_post_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_post),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(profile) { mutableStateOf(profile.displayName) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LoopSurface,
        title = {
            Text(stringResource(R.string.action_edit_profile), color = LoopIvory)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.hint_display_name)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LoopCyan,
                        unfocusedBorderColor = LoopOutline,
                        focusedTextColor = LoopIvory,
                        unfocusedTextColor = LoopIvory,
                    ),
                    modifier = Modifier.testTag("edit_name_input"),
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(stringResource(R.string.hint_bio)) },
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LoopCyan,
                        unfocusedBorderColor = LoopOutline,
                        focusedTextColor = LoopIvory,
                        unfocusedTextColor = LoopIvory,
                    ),
                    modifier = Modifier.testTag("edit_bio_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, bio) },
                colors = ButtonDefaults.buttonColors(containerColor = LoopRose, contentColor = LoopIvory),
                modifier = Modifier.testTag("save_profile_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = LoopMist)
            }
        },
    )
}
