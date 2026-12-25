package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ActivityEntry
import com.example.model.ActivityKind
import com.example.model.LoopPost
import com.example.model.ReelComment
import com.example.model.ReelVibe
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.looplyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "looply_prefs",
)

data class SavedLoopState(
    val likedIds: Set<String> = emptySet(),
    val savedIds: Set<String> = emptySet(),
    val followedHandles: Set<String> = setOf("maya.frames", "kaleb.visuals"),
    val userPosts: List<LoopPost> = emptyList(),
    val userComments: Map<String, List<ReelComment>> = emptyMap(),
    val activity: List<ActivityEntry> = emptyList(),
    val profile: UserProfile = UserProfile(),
)

class LoopRepository(private val context: Context) {

    private object Keys {
        val LIKED_IDS = stringSetPreferencesKey("liked_ids")
        val SAVED_IDS = stringSetPreferencesKey("saved_ids")
        val FOLLOWED_HANDLES = stringSetPreferencesKey("followed_handles")
        val USER_POSTS_JSON = stringPreferencesKey("user_posts_json")
        val USER_COMMENTS_JSON = stringPreferencesKey("user_comments_json")
        val ACTIVITY_JSON = stringPreferencesKey("activity_json")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_BIO = stringPreferencesKey("profile_bio")
    }

    val stateFlow: Flow<SavedLoopState> = context.looplyDataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            SavedLoopState(
                likedIds = prefs[Keys.LIKED_IDS] ?: emptySet(),
                savedIds = prefs[Keys.SAVED_IDS] ?: emptySet(),
                followedHandles = prefs[Keys.FOLLOWED_HANDLES] ?: setOf("maya.frames", "kaleb.visuals"),
                userPosts = parsePosts(prefs[Keys.USER_POSTS_JSON]),
                userComments = parseComments(prefs[Keys.USER_COMMENTS_JSON]),
                activity = parseActivity(prefs[Keys.ACTIVITY_JSON]),
                profile = UserProfile(
                    displayName = prefs[Keys.PROFILE_NAME] ?: "You",
                    handle = "you",
                    bio = prefs[Keys.PROFILE_BIO] ?: "Making short loops on Looply",
                ),
            )
        }

    suspend fun toggleLike(postId: String, nowLiked: Boolean, captionHint: String) {
        context.looplyDataStore.edit { prefs ->
            val current = prefs[Keys.LIKED_IDS] ?: emptySet()
            prefs[Keys.LIKED_IDS] = if (nowLiked) current + postId else current - postId
            if (nowLiked) {
                appendActivity(
                    prefs,
                    ActivityEntry(
                        id = "act_${System.currentTimeMillis()}",
                        kind = ActivityKind.LIKE,
                        message = "You liked \"$captionHint\"",
                        timeAgo = "Just now",
                        targetPostId = postId,
                    ),
                )
            }
        }
    }

    suspend fun toggleSave(postId: String, nowSaved: Boolean, captionHint: String) {
        context.looplyDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_IDS] ?: emptySet()
            prefs[Keys.SAVED_IDS] = if (nowSaved) current + postId else current - postId
            if (nowSaved) {
                appendActivity(
                    prefs,
                    ActivityEntry(
                        id = "act_${System.currentTimeMillis()}",
                        kind = ActivityKind.BOOKMARK,
                        message = "Saved \"$captionHint\" to bookmarks",
                        timeAgo = "Just now",
                        targetPostId = postId,
                    ),
                )
            }
        }
    }

    suspend fun toggleFollow(handle: String, nowFollowing: Boolean) {
        context.looplyDataStore.edit { prefs ->
            val current = prefs[Keys.FOLLOWED_HANDLES] ?: setOf("maya.frames", "kaleb.visuals")
            prefs[Keys.FOLLOWED_HANDLES] = if (nowFollowing) current + handle else current - handle
            if (nowFollowing) {
                appendActivity(
                    prefs,
                    ActivityEntry(
                        id = "act_${System.currentTimeMillis()}",
                        kind = ActivityKind.FOLLOW,
                        message = "Started following @$handle",
                        timeAgo = "Just now",
                    ),
                )
            }
        }
    }

    suspend fun addComment(postId: String, comment: ReelComment) {
        context.looplyDataStore.edit { prefs ->
            val map = parseComments(prefs[Keys.USER_COMMENTS_JSON]).toMutableMap()
            val list = (map[postId] ?: emptyList()) + comment
            map[postId] = list
            prefs[Keys.USER_COMMENTS_JSON] = encodeComments(map)
            appendActivity(
                prefs,
                ActivityEntry(
                    id = "act_${System.currentTimeMillis()}",
                    kind = ActivityKind.COMMENT,
                    message = "You commented: \"${comment.text.take(40)}\"",
                    timeAgo = "Just now",
                    targetPostId = postId,
                ),
            )
        }
    }

    suspend fun addUserPost(post: LoopPost) {
        context.looplyDataStore.edit { prefs ->
            val existing = parsePosts(prefs[Keys.USER_POSTS_JSON])
            prefs[Keys.USER_POSTS_JSON] = encodePosts(listOf(post) + existing)
            appendActivity(
                prefs,
                ActivityEntry(
                    id = "act_${System.currentTimeMillis()}",
                    kind = ActivityKind.POST,
                    message = "Published a new loop!",
                    timeAgo = "Just now",
                    targetPostId = post.id,
                ),
            )
        }
    }

    suspend fun deleteUserPost(postId: String) {
        context.looplyDataStore.edit { prefs ->
            val existing = parsePosts(prefs[Keys.USER_POSTS_JSON]).filterNot { it.id == postId }
            prefs[Keys.USER_POSTS_JSON] = encodePosts(existing)
            prefs[Keys.LIKED_IDS] = (prefs[Keys.LIKED_IDS] ?: emptySet()) - postId
            prefs[Keys.SAVED_IDS] = (prefs[Keys.SAVED_IDS] ?: emptySet()) - postId
        }
    }

    suspend fun updateProfile(displayName: String, bio: String) {
        context.looplyDataStore.edit { prefs ->
            prefs[Keys.PROFILE_NAME] = displayName.trim().ifEmpty { "You" }.take(28)
            prefs[Keys.PROFILE_BIO] = bio.trim().take(120)
        }
    }

    private fun appendActivity(prefs: androidx.datastore.preferences.core.MutablePreferences, entry: ActivityEntry) {
        val updated = (listOf(entry) + parseActivity(prefs[Keys.ACTIVITY_JSON])).take(40)
        prefs[Keys.ACTIVITY_JSON] = encodeActivity(updated)
    }

    private fun parsePosts(raw: String?): List<LoopPost> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val tagsArr = o.optJSONArray("hashtags")
                    val tags = buildList {
                        if (tagsArr != null) {
                            for (j in 0 until tagsArr.length()) add(tagsArr.getString(j))
                        }
                    }
                    add(
                        LoopPost(
                            id = o.getString("id"),
                            handle = o.optString("handle", "you"),
                            displayName = o.optString("displayName", "You"),
                            verified = false,
                            avatarColorHex = 0xFFFE2C55,
                            caption = o.optString("caption", ""),
                            hashtags = tags,
                            soundTitle = o.optString("soundTitle", "Original Sound"),
                            vibe = ReelVibe.fromId(o.optString("vibe")),
                            durationSec = o.optInt("durationSec", 12),
                            baseLikes = 0,
                            baseBookmarks = 0,
                            sharesCount = 0,
                            comments = emptyList(),
                            mediaUri = o.optString("mediaUri").takeIf { it.isNotBlank() },
                            isVideo = o.optBoolean("isVideo", false),
                            isUserPost = true,
                            createdAtMs = o.optLong("createdAtMs", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodePosts(posts: List<LoopPost>): String {
        val arr = JSONArray()
        posts.forEach { p ->
            val o = JSONObject().apply {
                put("id", p.id)
                put("handle", p.handle)
                put("displayName", p.displayName)
                put("caption", p.caption)
                put("hashtags", JSONArray(p.hashtags))
                put("soundTitle", p.soundTitle)
                put("vibe", p.vibe.id)
                put("durationSec", p.durationSec)
                put("mediaUri", p.mediaUri ?: "")
                put("isVideo", p.isVideo)
                put("createdAtMs", p.createdAtMs)
            }
            arr.put(o)
        }
        return arr.toString()
    }

    private fun parseComments(raw: String?): Map<String, List<ReelComment>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, List<ReelComment>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val postId = keys.next()
                val arr = root.getJSONArray(postId)
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            ReelComment(
                                id = o.getString("id"),
                                handle = o.optString("handle", "you"),
                                text = o.optString("text", ""),
                                timeAgo = o.optString("timeAgo", "Just now"),
                                likes = o.optInt("likes", 0),
                            ),
                        )
                    }
                }
                result[postId] = list
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeComments(map: Map<String, List<ReelComment>>): String {
        val root = JSONObject()
        map.forEach { (postId, list) ->
            val arr = JSONArray()
            list.forEach { c ->
                arr.put(
                    JSONObject().apply {
                        put("id", c.id)
                        put("handle", c.handle)
                        put("text", c.text)
                        put("timeAgo", c.timeAgo)
                        put("likes", c.likes)
                    },
                )
            }
            root.put(postId, arr)
        }
        return root.toString()
    }

    private fun parseActivity(raw: String?): List<ActivityEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val kind = ActivityKind.entries.firstOrNull { it.name == o.optString("kind") }
                        ?: ActivityKind.LIKE
                    add(
                        ActivityEntry(
                            id = o.getString("id"),
                            kind = kind,
                            message = o.optString("message", ""),
                            timeAgo = o.optString("timeAgo", "Just now"),
                            targetPostId = o.optString("targetPostId").takeIf { it.isNotBlank() },
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeActivity(list: List<ActivityEntry>): String {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("kind", a.kind.name)
                    put("message", a.message)
                    put("timeAgo", a.timeAgo)
                    put("targetPostId", a.targetPostId ?: "")
                },
            )
        }
        return arr.toString()
    }
}
