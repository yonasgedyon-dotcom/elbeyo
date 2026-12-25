package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

enum class LoopTab {
    HOME,
    DISCOVER,
    INBOX,
    PROFILE,
}

enum class FeedFilter {
    FOLLOWING,
    FOR_YOU,
}

enum class ReelVibe(
    val id: String,
    val label: String,
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val accent: Color,
) {
    NEON_DRIVE(
        id = "neon_drive",
        label = "Neon Drive",
        topColor = Color(0xFF0E0B24),
        midColor = Color(0xFF28194B),
        bottomColor = Color(0xFFFE2C55),
        accent = Color(0xFF25F4EE),
    ),
    SUNSET_RIDGE(
        id = "sunset_ridge",
        label = "Sunset",
        topColor = Color(0xFF282046),
        midColor = Color(0xFFC85A53),
        bottomColor = Color(0xFFF6AE55),
        accent = Color(0xFFFFE599),
    ),
    OCEAN_DRIFT(
        id = "ocean_drift",
        label = "Ocean",
        topColor = Color(0xFF072235),
        midColor = Color(0xFF10607D),
        bottomColor = Color(0xFF28B5A9),
        accent = Color(0xFF9BF6FF),
    ),
    GOLDEN_BEAT(
        id = "golden_beat",
        label = "Golden",
        topColor = Color(0xFF171312),
        midColor = Color(0xFF4F341D),
        bottomColor = Color(0xFFE9A83B),
        accent = Color(0xFFFFF3B0),
    ),
    MIDNIGHT_RAIN(
        id = "midnight_rain",
        label = "Rain",
        topColor = Color(0xFF0B1320),
        midColor = Color(0xFF1C2D45),
        bottomColor = Color(0xFF3A506B),
        accent = Color(0xFF5BC0BE),
    ),
    AURORA_SKY(
        id = "aurora_sky",
        label = "Aurora",
        topColor = Color(0xFF051821),
        midColor = Color(0xFF144552),
        bottomColor = Color(0xFF2CEAA3),
        accent = Color(0xFFB5FFDF),
    ),
    CHERRY_PULSE(
        id = "cherry_pulse",
        label = "Rose",
        topColor = Color(0xFF1E0D21),
        midColor = Color(0xFF6B1E4B),
        bottomColor = Color(0xFFFF6B9D),
        accent = Color(0xFFFFD6E0),
    ),
    COFFEE_LOFI(
        id = "coffee_lofi",
        label = "Lofi",
        topColor = Color(0xFF1B1615),
        midColor = Color(0xFF4A3728),
        bottomColor = Color(0xFFA27B5C),
        accent = Color(0xFFE6CCB2),
    );

    companion object {
        fun fromId(id: String): ReelVibe =
            entries.firstOrNull { it.id == id } ?: NEON_DRIVE
    }
}

data class ReelComment(
    val id: String,
    val handle: String,
    val text: String,
    val timeAgo: String,
    val likes: Int = 0,
    val likedByMe: Boolean = false,
)

data class LoopPost(
    val id: String,
    val handle: String,
    val displayName: String,
    val verified: Boolean = false,
    val avatarColorHex: Long = 0xFFFE2C55,
    val caption: String,
    val hashtags: List<String> = emptyList(),
    val soundTitle: String,
    val vibe: ReelVibe,
    val durationSec: Int = 12,
    val baseLikes: Int = 0,
    val baseBookmarks: Int = 0,
    val sharesCount: Int = 0,
    val comments: List<ReelComment> = emptyList(),
    val mediaUri: String? = null,
    val isVideo: Boolean = false,
    val isUserPost: Boolean = false,
    val createdAtMs: Long = 0L,
)

enum class ActivityKind {
    LIKE,
    COMMENT,
    FOLLOW,
    POST,
    BOOKMARK,
}

data class ActivityEntry(
    val id: String,
    val kind: ActivityKind,
    val message: String,
    val timeAgo: String,
    val targetPostId: String? = null,
)

data class UserProfile(
    val displayName: String = "You",
    val handle: String = "you",
    val bio: String = "Making short loops on Looply",
)

object SampleSounds {
    val tracks: List<String> = listOf(
        "Midnight Synth · Original",
        "Golden Hour Beats · LoFi",
        "City Pulse · Club Mix",
        "Soft Rain Piano · Chill",
        "Ocean Echo · Ambient",
        "Acoustic Breeze · Indie",
    )
}

object StarterReels {
    val trendingTags: List<String> = listOf(
        "citylights",
        "sunset",
        "beats",
        "travel",
        "lofi",
        "nightdrive",
        "chill",
    )

    val initialPosts: List<LoopPost> = listOf(
        LoopPost(
            id = "loop_1",
            handle = "maya.frames",
            displayName = "Maya Lin",
            verified = true,
            avatarColorHex = 0xFF25F4EE,
            caption = "Late night drive down the avenue when the whole city glows.",
            hashtags = listOf("nightdrive", "citylights", "vibes"),
            soundTitle = "Midnight Synth · Original",
            vibe = ReelVibe.NEON_DRIVE,
            durationSec = 14,
            baseLikes = 14820,
            baseBookmarks = 2410,
            sharesCount = 612,
            comments = listOf(
                ReelComment("c1", "devon.k", "That synth drop hits every time", "2h", 142),
                ReelComment("c2", "sara.m", "Instant save for late drives", "1h", 58),
            ),
        ),
        LoopPost(
            id = "loop_2",
            handle = "kaleb.visuals",
            displayName = "Kaleb T.",
            verified = true,
            avatarColorHex = 0xFFFFAE42,
            caption = "Golden hour over the ridge — stayed until the last spark faded.",
            hashtags = listOf("sunset", "travel", "golden"),
            soundTitle = "Golden Hour Beats · LoFi",
            vibe = ReelVibe.SUNSET_RIDGE,
            durationSec = 11,
            baseLikes = 28410,
            baseBookmarks = 5190,
            sharesCount = 1204,
            comments = listOf(
                ReelComment("c3", "hana.art", "These colors are unbelievable", "4h", 310),
            ),
        ),
        LoopPost(
            id = "loop_3",
            handle = "coastline.daily",
            displayName = "Coastline",
            verified = false,
            avatarColorHex = 0xFF2EC4B6,
            caption = "Take a breath and watch the tide roll in for 10 seconds.",
            hashtags = listOf("chill", "ocean", "calm"),
            soundTitle = "Ocean Echo · Ambient",
            vibe = ReelVibe.OCEAN_DRIFT,
            durationSec = 10,
            baseLikes = 9320,
            baseBookmarks = 1840,
            sharesCount = 415,
            comments = listOf(
                ReelComment("c4", "nina.r", "Needed this pause today", "3h", 77),
            ),
        ),
        LoopPost(
            id = "loop_4",
            handle = "studio.beats",
            displayName = "Studio Beats",
            verified = true,
            avatarColorHex = 0xFFFFCF5C,
            caption = "Built this warm groove in five minutes. Turn volume up!",
            hashtags = listOf("beats", "music", "producer"),
            soundTitle = "City Pulse · Club Mix",
            vibe = ReelVibe.GOLDEN_BEAT,
            durationSec = 13,
            baseLikes = 41200,
            baseBookmarks = 8900,
            sharesCount = 2450,
            comments = listOf(
                ReelComment("c5", "joel.b", "Looping this all morning", "5h", 214),
                ReelComment("c6", "tina.v", "Please drop the full track", "2h", 129),
            ),
        ),
        LoopPost(
            id = "loop_5",
            handle = "rainy.desk",
            displayName = "Rainy Desk",
            verified = false,
            avatarColorHex = 0xFF5BC0BE,
            caption = "Rain on the glass, coffee warm, zero rush tonight.",
            hashtags = listOf("lofi", "rain", "study"),
            soundTitle = "Soft Rain Piano · Chill",
            vibe = ReelVibe.MIDNIGHT_RAIN,
            durationSec = 15,
            baseLikes = 19540,
            baseBookmarks = 6210,
            sharesCount = 890,
            comments = listOf(
                ReelComment("c7", "omar.h", "Study playlist starter pack", "6h", 95),
            ),
        ),
        LoopPost(
            id = "loop_6",
            handle = "north.sky",
            displayName = "North Sky",
            verified = true,
            avatarColorHex = 0xFF2CEAA3,
            caption = "Green ribbons dancing straight across the midnight sky.",
            hashtags = listOf("travel", "aurora", "night"),
            soundTitle = "Ocean Echo · Ambient",
            vibe = ReelVibe.AURORA_SKY,
            durationSec = 12,
            baseLikes = 53700,
            baseBookmarks = 11200,
            sharesCount = 3810,
            comments = listOf(
                ReelComment("c8", "lily.z", "Bucket list moment right here", "1d", 488),
            ),
        ),
        LoopPost(
            id = "loop_7",
            handle = "roast.and.loop",
            displayName = "Roast & Loop",
            verified = false,
            avatarColorHex = 0xFFE6CCB2,
            caption = "Sunday morning pour-over soundtrack.",
            hashtags = listOf("lofi", "coffee", "morning"),
            soundTitle = "Acoustic Breeze · Indie",
            vibe = ReelVibe.COFFEE_LOFI,
            durationSec = 11,
            baseLikes = 7640,
            baseBookmarks = 1320,
            sharesCount = 264,
            comments = emptyList(),
        ),
    )
}

fun formatCount(value: Int): String {
    val n = abs(value)
    return when {
        n >= 1_000_000 -> String.format("%.1fM", n / 1_000_000f).replace(".0M", "M")
        n >= 1_000 -> String.format("%.1fK", n / 1_000f).replace(".0K", "K")
        else -> n.toString()
    }
}
