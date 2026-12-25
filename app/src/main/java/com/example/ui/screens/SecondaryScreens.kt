package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityKind
import com.example.model.LoopPost
import com.example.model.StarterReels
import com.example.model.formatCount
import com.example.ui.LoopUiState
import com.example.ui.components.ReelBackdrop
import com.example.ui.theme.LoopCyan
import com.example.ui.theme.LoopGold
import com.example.ui.theme.LoopIvory
import com.example.ui.theme.LoopMist
import com.example.ui.theme.LoopOutline
import com.example.ui.theme.LoopRose
import com.example.ui.theme.LoopSurface
import com.example.ui.theme.LoopSurfaceHigh
import com.example.ui.theme.LoopVoid

@Composable
fun DiscoverScreen(
    uiState: LoopUiState,
    onQueryChange: (String) -> Unit,
    onOpenPost: (LoopPost) -> Unit,
    modifier: Modifier = Modifier,
) {
    val results = uiState.filteredDiscoverPosts

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LoopVoid)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 14.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onQueryChange,
            placeholder = { Text(stringResource(R.string.hint_search), color = LoopMist) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = LoopMist) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = null, tint = LoopMist)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(999.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = LoopSurface,
                unfocusedContainerColor = LoopSurface,
                focusedBorderColor = LoopCyan,
                unfocusedBorderColor = LoopOutline,
                focusedTextColor = LoopIvory,
                unfocusedTextColor = LoopIvory,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("discover_search_input"),
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.label_trending),
            style = MaterialTheme.typography.titleMedium,
            color = LoopIvory,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StarterReels.trendingTags) { tag ->
                val selected = uiState.searchQuery.equals(tag, ignoreCase = true)
                Surface(
                    color = if (selected) LoopRose.copy(alpha = 0.24f) else LoopSurface,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .border(1.dp, if (selected) LoopRose else LoopOutline, RoundedCornerShape(999.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onQueryChange(if (selected) "" else tag) }
                        .testTag("tag_chip_$tag"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) LoopIvory else LoopMist,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.empty_search), color = LoopMist)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(results, key = { it.id }) { post ->
                    LoopGridTile(
                        post = post,
                        isLiked = post.id in uiState.likedIds,
                        onClick = { onOpenPost(post) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoopGridTile(
    post: LoopPost,
    isLiked: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("discover_tile_${post.id}"),
    ) {
        ReelBackdrop(post = post, isPlaying = false, isThumbnail = true)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = LoopIvory,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "@${post.handle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LoopIvory.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = LoopIvory,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = formatCount(post.baseLikes + if (isLiked) 1 else 0),
                        style = MaterialTheme.typography.labelSmall,
                        color = LoopIvory,
                    )
                }
            }
        }
    }
}

@Composable
fun InboxScreen(
    uiState: LoopUiState,
    onOpenPost: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LoopVoid)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.label_activity),
            style = MaterialTheme.typography.headlineMedium,
            color = LoopIvory,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (uiState.activity.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsNone,
                    contentDescription = null,
                    tint = LoopMist,
                    modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.empty_inbox),
                    style = MaterialTheme.typography.bodyLarge,
                    color = LoopMist,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(uiState.activity, key = { it.id }) { entry ->
                    val (icon, tint) = when (entry.kind) {
                        ActivityKind.LIKE -> Icons.Rounded.Favorite to LoopRose
                        ActivityKind.COMMENT -> Icons.Rounded.ChatBubble to LoopCyan
                        ActivityKind.FOLLOW -> Icons.Rounded.PersonAdd to LoopGold
                        ActivityKind.POST -> Icons.Rounded.VideoLibrary to LoopCyan
                        ActivityKind.BOOKMARK -> Icons.Rounded.Bookmark to LoopGold
                    }
                    Surface(
                        color = LoopSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = entry.targetPostId != null) {
                                entry.targetPostId?.let(onOpenPost)
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(tint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = LoopIvory,
                                )
                                Text(
                                    text = entry.timeAgo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LoopMist,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    uiState: LoopUiState,
    onEditProfile: () -> Unit,
    onOpenPost: (LoopPost) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Posts, 1 = Liked, 2 = Saved
    val gridPosts = when (selectedSection) {
        0 -> uiState.userPosts
        1 -> uiState.likedPosts
        else -> uiState.savedPosts
    }
    val emptyMessage = when (selectedSection) {
        0 -> stringResource(R.string.empty_posts)
        1 -> stringResource(R.string.empty_liked)
        else -> stringResource(R.string.empty_saved)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LoopVoid)
            .windowInsetsPadding(WindowInsets.statusBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(LoopRose)
                .border(2.5.dp, LoopCyan, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = uiState.profile.displayName.firstOrNull()?.uppercase() ?: "Y",
                style = MaterialTheme.typography.displaySmall,
                color = LoopIvory,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = uiState.profile.displayName,
            style = MaterialTheme.typography.titleLarge,
            color = LoopIvory,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "@${uiState.profile.handle}",
            style = MaterialTheme.typography.bodyMedium,
            color = LoopMist,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(0.84f),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            ProfileStat(count = uiState.followedHandles.size.toString(), label = stringResource(R.string.action_following))
            ProfileStat(count = uiState.userPosts.size.toString(), label = stringResource(R.string.label_posts))
            ProfileStat(count = uiState.likedIds.size.toString(), label = stringResource(R.string.label_likes))
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onEditProfile,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("edit_profile_button"),
        ) {
            Text(stringResource(R.string.action_edit_profile), color = LoopIvory)
        }

        if (uiState.profile.bio.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = uiState.profile.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = LoopMist,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Posts | Liked | Saved tab row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LoopSurface),
        ) {
            ProfileTab(
                icon = Icons.Rounded.GridOn,
                label = stringResource(R.string.label_posts),
                selected = selectedSection == 0,
                testTag = "profile_tab_posts",
                onClick = { selectedSection = 0 },
                modifier = Modifier.weight(1f),
            )
            ProfileTab(
                icon = Icons.Rounded.Favorite,
                label = stringResource(R.string.label_liked),
                selected = selectedSection == 1,
                testTag = "profile_tab_liked",
                onClick = { selectedSection = 1 },
                modifier = Modifier.weight(1f),
            )
            ProfileTab(
                icon = Icons.Rounded.Bookmark,
                label = stringResource(R.string.label_saved),
                selected = selectedSection == 2,
                testTag = "profile_tab_saved",
                onClick = { selectedSection = 2 },
                modifier = Modifier.weight(1f),
            )
        }

        if (gridPosts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = LoopMist,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(gridPosts, key = { it.id }) { post ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.76f)
                            .clickable { onOpenPost(post) },
                    ) {
                        ReelBackdrop(post = post, isPlaying = false, isThumbnail = true)
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = LoopIvory, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = formatCount(post.baseLikes + if (post.id in uiState.likedIds) 1 else 0),
                                style = MaterialTheme.typography.labelSmall,
                                color = LoopIvory,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count, style = MaterialTheme.typography.titleLarge, color = LoopIvory, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = LoopMist)
    }
}

@Composable
private fun ProfileTab(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .height(52.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) LoopIvory else LoopMist, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) LoopIvory else LoopMist,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(2.5.dp)
                .background(if (selected) LoopIvory else Color.Transparent),
        )
    }
}
