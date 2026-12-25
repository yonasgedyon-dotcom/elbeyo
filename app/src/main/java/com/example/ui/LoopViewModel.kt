package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LoopRepository
import com.example.model.ActivityEntry
import com.example.model.FeedFilter
import com.example.model.LoopPost
import com.example.model.LoopTab
import com.example.model.ReelComment
import com.example.model.ReelVibe
import com.example.model.StarterReels
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoopUiState(
    val activeTab: LoopTab = LoopTab.HOME,
    val feedFilter: FeedFilter = FeedFilter.FOR_YOU,
    val allPosts: List<LoopPost> = StarterReels.initialPosts,
    val likedIds: Set<String> = emptySet(),
    val savedIds: Set<String> = emptySet(),
    val followedHandles: Set<String> = setOf("maya.frames", "kaleb.visuals"),
    val activity: List<ActivityEntry> = emptyList(),
    val profile: UserProfile = UserProfile(),
    val searchQuery: String = "",
    val activeCommentPostId: String? = null,
    val showCreateSheet: Boolean = false,
    val showEditProfileDialog: Boolean = false,
    val focusedPostId: String? = null,
) {
    val feedPosts: List<LoopPost>
        get() = when (feedFilter) {
            FeedFilter.FOR_YOU -> allPosts
            FeedFilter.FOLLOWING -> allPosts.filter { it.handle in followedHandles || it.isUserPost }
        }

    val userPosts: List<LoopPost>
        get() = allPosts.filter { it.isUserPost }

    val likedPosts: List<LoopPost>
        get() = allPosts.filter { it.id in likedIds }

    val savedPosts: List<LoopPost>
        get() = allPosts.filter { it.id in savedIds }

    val activeCommentPost: LoopPost?
        get() = activeCommentPostId?.let { id -> allPosts.firstOrNull { it.id == id } }

    val focusedPost: LoopPost?
        get() = focusedPostId?.let { id -> allPosts.firstOrNull { it.id == id } }

    val filteredDiscoverPosts: List<LoopPost>
        get() {
            val q = searchQuery.trim().lowercase().removePrefix("#").removePrefix("@")
            if (q.isEmpty()) return allPosts
            return allPosts.filter { post ->
                post.caption.lowercase().contains(q) ||
                    post.handle.lowercase().contains(q) ||
                    post.displayName.lowercase().contains(q) ||
                    post.soundTitle.lowercase().contains(q) ||
                    post.hashtags.any { it.lowercase().contains(q) }
            }
        }
}

class LoopViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LoopRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(LoopUiState())
    val uiState: StateFlow<LoopUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.stateFlow.collect { saved ->
                val combined = (saved.userPosts + StarterReels.initialPosts).map { post ->
                    val extra = saved.userComments[post.id] ?: emptyList()
                    if (extra.isEmpty()) post else post.copy(comments = post.comments + extra)
                }
                _uiState.update { cur ->
                    cur.copy(
                        allPosts = combined,
                        likedIds = saved.likedIds,
                        savedIds = saved.savedIds,
                        followedHandles = saved.followedHandles,
                        activity = saved.activity,
                        profile = saved.profile,
                    )
                }
            }
        }
    }

    fun selectTab(tab: LoopTab) {
        _uiState.update { it.copy(activeTab = tab, focusedPostId = null) }
    }

    fun selectFeedFilter(filter: FeedFilter) {
        _uiState.update { it.copy(feedFilter = filter) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openPostViewer(postId: String) {
        _uiState.update { it.copy(focusedPostId = postId) }
    }

    fun closePostViewer() {
        _uiState.update { it.copy(focusedPostId = null) }
    }

    fun setCreateSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showCreateSheet = visible) }
    }

    fun setEditProfileVisible(visible: Boolean) {
        _uiState.update { it.copy(showEditProfileDialog = visible) }
    }

    fun openComments(postId: String) {
        _uiState.update { it.copy(activeCommentPostId = postId) }
    }

    fun closeComments() {
        _uiState.update { it.copy(activeCommentPostId = null) }
    }

    fun toggleLike(post: LoopPost, forceLike: Boolean = false) {
        val currentlyLiked = post.id in _uiState.value.likedIds
        val nextLiked = if (forceLike) true else !currentlyLiked
        if (nextLiked == currentlyLiked) return
        viewModelScope.launch {
            repository.toggleLike(post.id, nextLiked, post.caption.take(36))
        }
    }

    fun toggleSave(post: LoopPost) {
        val nextSaved = post.id !in _uiState.value.savedIds
        viewModelScope.launch {
            repository.toggleSave(post.id, nextSaved, post.caption.take(36))
        }
    }

    fun toggleFollow(handle: String) {
        val nextFollow = handle !in _uiState.value.followedHandles
        viewModelScope.launch {
            repository.toggleFollow(handle, nextFollow)
        }
    }

    fun postComment(postId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val comment = ReelComment(
            id = "uc_${System.currentTimeMillis()}",
            handle = _uiState.value.profile.handle,
            text = text,
            timeAgo = "Just now",
            likes = 0,
        )
        viewModelScope.launch { repository.addComment(postId, comment) }
    }

    fun publishPost(
        rawCaption: String,
        soundTitle: String,
        vibe: ReelVibe,
        mediaUri: String?,
        isVideo: Boolean,
    ) {
        val trimmed = rawCaption.trim()
        val words = trimmed.split(Regex("\\s+"))
        val tags = words
            .filter { it.startsWith("#") && it.length > 1 }
            .map { it.removePrefix("#").replace(Regex("[^a-zA-Z0-9_]"), "") }
            .filter { it.isNotEmpty() }
            .distinct()
        val cleanCaption = trimmed.ifEmpty { "New loop on Looply" }
        val newPost = LoopPost(
            id = "user_${System.currentTimeMillis()}",
            handle = _uiState.value.profile.handle,
            displayName = _uiState.value.profile.displayName,
            verified = false,
            avatarColorHex = 0xFFFE2C55,
            caption = cleanCaption,
            hashtags = tags,
            soundTitle = soundTitle,
            vibe = vibe,
            durationSec = 12,
            mediaUri = mediaUri,
            isVideo = isVideo,
            isUserPost = true,
            createdAtMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.addUserPost(newPost)
            _uiState.update {
                it.copy(
                    showCreateSheet = false,
                    activeTab = LoopTab.HOME,
                    feedFilter = FeedFilter.FOR_YOU,
                )
            }
        }
    }

    fun deleteUserPost(postId: String) {
        viewModelScope.launch {
            repository.deleteUserPost(postId)
            _uiState.update { cur ->
                if (cur.focusedPostId == postId) cur.copy(focusedPostId = null) else cur
            }
        }
    }

    fun saveProfile(displayName: String, bio: String) {
        viewModelScope.launch {
            repository.updateProfile(displayName, bio)
            _uiState.update { it.copy(showEditProfileDialog = false) }
        }
    }
}
