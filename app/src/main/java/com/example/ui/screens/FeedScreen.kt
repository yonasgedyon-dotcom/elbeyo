package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FeedFilter
import com.example.model.LoopPost
import com.example.ui.LoopUiState
import com.example.ui.components.ReelOverlayCard
import com.example.ui.theme.LoopIvory
import com.example.ui.theme.LoopMist
import com.example.ui.theme.LoopVoid

@Composable
fun FeedScreen(
    uiState: LoopUiState,
    onSelectFilter: (FeedFilter) -> Unit,
    onSearchClick: () -> Unit,
    onDoubleTapLike: (LoopPost) -> Unit,
    onToggleLike: (LoopPost) -> Unit,
    onOpenComments: (LoopPost) -> Unit,
    onToggleSave: (LoopPost) -> Unit,
    onToggleFollow: (String) -> Unit,
    onShare: (LoopPost) -> Unit,
    onDeletePost: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val posts = uiState.feedPosts

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LoopVoid),
    ) {
        if (posts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Group,
                    contentDescription = null,
                    tint = LoopMist,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Text(
                    text = stringResource(R.string.empty_following),
                    style = MaterialTheme.typography.bodyLarge,
                    color = LoopMist,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            androidx.compose.runtime.key(uiState.feedFilter) {
                val pagerState = rememberPagerState(pageCount = { posts.size })
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("vertical_feed_pager"),
                    key = { idx -> posts.getOrNull(idx)?.id ?: idx },
                ) { page ->
                    val post = posts[page]
                    ReelOverlayCard(
                        post = post,
                        isActive = pagerState.currentPage == page,
                        isLiked = post.id in uiState.likedIds,
                        isSaved = post.id in uiState.savedIds,
                        isFollowing = post.handle in uiState.followedHandles,
                        onDoubleTapLike = { onDoubleTapLike(post) },
                        onToggleLike = { onToggleLike(post) },
                        onOpenComments = { onOpenComments(post) },
                        onToggleSave = { onToggleSave(post) },
                        onToggleFollow = { onToggleFollow(post.handle) },
                        onShare = { onShare(post) },
                        onDeletePost = if (post.isUserPost) ({ onDeletePost(post.id) }) else null,
                    )
                }
            }
        }

        // Top floating Following | For You switcher + Search button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                FeedTabLabel(
                    text = stringResource(R.string.tab_following),
                    selected = uiState.feedFilter == FeedFilter.FOLLOWING,
                    testTag = "feed_tab_following",
                    onClick = { onSelectFilter(FeedFilter.FOLLOWING) },
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(Color.White.copy(alpha = 0.35f)),
                )
                FeedTabLabel(
                    text = stringResource(R.string.tab_for_you),
                    selected = uiState.feedFilter == FeedFilter.FOR_YOU,
                    testTag = "feed_tab_for_you",
                    onClick = { onSelectFilter(FeedFilter.FOR_YOU) },
                )
            }

            IconButton(
                onClick = onSearchClick,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .testTag("feed_search_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.desc_search),
                    tint = LoopIvory,
                )
            }
        }
    }
}

@Composable
private fun FeedTabLabel(
    text: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) LoopIvory else LoopIvory.copy(alpha = 0.62f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 26.dp else 0.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) LoopIvory else Color.Transparent),
        )
    }
}
