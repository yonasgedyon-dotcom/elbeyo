package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.LoopPost
import com.example.model.LoopTab
import com.example.ui.components.CommentsSheet
import com.example.ui.components.CreateLoopSheet
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.ReelOverlayCard
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.LoopCyan
import com.example.ui.theme.LoopIvory
import com.example.ui.theme.LoopMist
import com.example.ui.theme.LoopRose
import com.example.ui.theme.LoopVoid

@Composable
fun LoopApp(
    viewModel: LoopViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    fun sharePost(post: LoopPost) {
        val text = context.getString(R.string.share_message_template, post.handle, post.caption)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.share_chooser_title))
        runCatching { context.startActivity(chooser) }
    }

    BackHandler(enabled = uiState.activeCommentPostId != null) { viewModel.closeComments() }
    BackHandler(enabled = uiState.showCreateSheet) { viewModel.setCreateSheetVisible(false) }
    BackHandler(enabled = uiState.focusedPostId != null) { viewModel.closePostViewer() }
    BackHandler(enabled = uiState.activeTab != LoopTab.HOME && uiState.focusedPostId == null) {
        viewModel.selectTab(LoopTab.HOME)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LoopVoid),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (uiState.activeTab) {
                LoopTab.HOME -> FeedScreen(
                    uiState = uiState,
                    onSelectFilter = viewModel::selectFeedFilter,
                    onSearchClick = { viewModel.selectTab(LoopTab.DISCOVER) },
                    onDoubleTapLike = { viewModel.toggleLike(it, forceLike = true) },
                    onToggleLike = { viewModel.toggleLike(it) },
                    onOpenComments = { viewModel.openComments(it.id) },
                    onToggleSave = viewModel::toggleSave,
                    onToggleFollow = viewModel::toggleFollow,
                    onShare = ::sharePost,
                    onDeletePost = viewModel::deleteUserPost,
                )
                LoopTab.DISCOVER -> DiscoverScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::updateSearchQuery,
                    onOpenPost = { viewModel.openPostViewer(it.id) },
                )
                LoopTab.INBOX -> InboxScreen(
                    uiState = uiState,
                    onOpenPost = viewModel::openPostViewer,
                )
                LoopTab.PROFILE -> ProfileScreen(
                    uiState = uiState,
                    onEditProfile = { viewModel.setEditProfileVisible(true) },
                    onOpenPost = { viewModel.openPostViewer(it.id) },
                )
            }

            // Full-screen post viewer overlay when tapping a Discover/Profile/Inbox tile
            uiState.focusedPost?.let { post ->
                Box(modifier = Modifier.fillMaxSize()) {
                    ReelOverlayCard(
                        post = post,
                        isActive = true,
                        isLiked = post.id in uiState.likedIds,
                        isSaved = post.id in uiState.savedIds,
                        isFollowing = post.handle in uiState.followedHandles,
                        onDoubleTapLike = { viewModel.toggleLike(post, forceLike = true) },
                        onToggleLike = { viewModel.toggleLike(post) },
                        onOpenComments = { viewModel.openComments(post.id) },
                        onToggleSave = { viewModel.toggleSave(post) },
                        onToggleFollow = { viewModel.toggleFollow(post.handle) },
                        onShare = { sharePost(post) },
                        onDeletePost = if (post.isUserPost) ({ viewModel.deleteUserPost(post.id) }) else null,
                    )
                    IconButton(
                        onClick = viewModel::closePostViewer,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(8.dp)
                            .testTag("viewer_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.desc_close),
                            tint = LoopIvory,
                        )
                    }
                }
            }
        }

        // Sleek 5-slot TikTok-style Bottom Navigation Bar respecting system nav bar insets
        LoopBottomBar(
            activeTab = uiState.activeTab,
            onSelectTab = viewModel::selectTab,
            onCreateClick = { viewModel.setCreateSheetVisible(true) },
        )
    }

    // Comments Sheet
    uiState.activeCommentPost?.let { post ->
        CommentsSheet(
            post = post,
            onPostComment = { text -> viewModel.postComment(post.id, text) },
            onDismiss = viewModel::closeComments,
        )
    }

    // Create Loop Sheet (real video/photo picker or animated vibe!)
    if (uiState.showCreateSheet) {
        CreateLoopSheet(
            onPublish = viewModel::publishPost,
            onDismiss = { viewModel.setCreateSheetVisible(false) },
        )
    }

    // Edit Profile Dialog
    if (uiState.showEditProfileDialog) {
        EditProfileDialog(
            profile = uiState.profile,
            onSave = viewModel::saveProfile,
            onDismiss = { viewModel.setEditProfileVisible(false) },
        )
    }
}

@Composable
private fun LoopBottomBar(
    activeTab: LoopTab,
    onSelectTab: (LoopTab) -> Unit,
    onCreateClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF50A0A0F))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(60.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        NavItem(
            label = stringResource(R.string.nav_home),
            icon = if (activeTab == LoopTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
            selected = activeTab == LoopTab.HOME,
            testTag = "nav_home",
            onClick = { onSelectTab(LoopTab.HOME) },
            modifier = Modifier.weight(1f),
        )
        NavItem(
            label = stringResource(R.string.nav_discover),
            icon = if (activeTab == LoopTab.DISCOVER) Icons.Rounded.Explore else Icons.Outlined.Explore,
            selected = activeTab == LoopTab.DISCOVER,
            testTag = "nav_discover",
            onClick = { onSelectTab(LoopTab.DISCOVER) },
            modifier = Modifier.weight(1f),
        )

        // Iconic dual-tone cyan/rose center Create (+) button
        Box(
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clickable(onClick = onCreateClick)
                .testTag("nav_create"),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.width(50.dp).height(32.dp)) {
                Box(
                    modifier = Modifier
                        .offset(x = (-3).dp)
                        .width(44.dp)
                        .height(32.dp)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LoopCyan),
                )
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp)
                        .width(44.dp)
                        .height(32.dp)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LoopRose),
                )
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(32.dp)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LoopIvory),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.desc_create),
                        tint = LoopVoid,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        NavItem(
            label = stringResource(R.string.nav_inbox),
            icon = if (activeTab == LoopTab.INBOX) Icons.Rounded.Inbox else Icons.Outlined.Inbox,
            selected = activeTab == LoopTab.INBOX,
            testTag = "nav_inbox",
            onClick = { onSelectTab(LoopTab.INBOX) },
            modifier = Modifier.weight(1f),
        )
        NavItem(
            label = stringResource(R.string.nav_profile),
            icon = if (activeTab == LoopTab.PROFILE) Icons.Rounded.Person else Icons.Outlined.Person,
            selected = activeTab == LoopTab.PROFILE,
            testTag = "nav_profile",
            onClick = { onSelectTab(LoopTab.PROFILE) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) LoopIvory else LoopMist.copy(alpha = 0.72f),
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) LoopIvory else LoopMist.copy(alpha = 0.72f),
        )
    }
}
