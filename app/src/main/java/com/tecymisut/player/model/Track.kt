package com.tecymisut.player.model

import androidx.compose.runtime.Immutable

enum class TrackSource {
    YOUTUBE,
    LOCAL,
}

enum class UiStyle(val label: String, val desc: String) {
    DEFAULT("Mặc định (OLED)", "Nền đen thuần OLED tối giản, tiết kiệm pin"),
    LIQUID_GLASS("Liquid Glass", "Thẻ kính trong suốt, viền bắt sáng & nền loang màu"),
}

@Immutable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val durationSec: Int = 0,
    val thumbUrl: String? = null,
    val source: TrackSource = TrackSource.YOUTUBE,
    val localUri: String? = null,
) {
    fun highResThumb(size: Int = 544): String? {
        val url = thumbUrl ?: return null
        if (source == TrackSource.LOCAL) return url
        return SIZE_REGEX.replace(url, "=w$size-h$size")
    }

    companion object {
        private val SIZE_REGEX = Regex("=(w\\d+-h\\d+|s\\d+)")
    }
}

@Immutable
data class HomeSection(
    val title: String,
    val tracks: List<Track>,
)

@Immutable
data class LyricLine(
    val timeMs: Long,
    val text: String,
)

@Immutable
data class LyricsData(
    val synced: Boolean,
    val lines: List<LyricLine>,
)

@Immutable
data class UserProfile(
    val name: String = "Cal",
    val avatarPath: String? = null,
    val selectedGenres: List<String> = emptyList(),
    val onboardingDone: Boolean = false,
    val uiStyle: UiStyle = UiStyle.DEFAULT,
    val joinedAtMs: Long = 0L,
)

@Immutable
data class MoodCard(
    val title: String,
    val query: String,
    val colorHex: Long,
)

// Thẻ "Tâm trạng & khoảnh khắc" kiểu Mochy cho màn Tìm kiếm
val MOOD_CARDS: List<MoodCard> = listOf(
    MoodCard("Đêm muộn", "Lil Liem Kiddi chill đêm khuya", 0xFF1D2D44),
    MoodCard("Buồn", "nhạc Việt buồn chill ballad", 0xFF3A2338),
    MoodCard("Gaming", "Phonk EDM gaming bass boosted", 0xFF1E3A34),
    MoodCard("Lãng mạn", "R&B Việt tình yêu chill", 0xFF4A2535),
    MoodCard("Tập trung", "Lo-Fi chill study beats", 0xFF233746),
    MoodCard("Party", "Vinahouse hip hop quẩy", 0xFF43301D),
)

@Immutable
data class ListenEvent(
    val trackId: String,
    val title: String,
    val artist: String,
    val thumbUrl: String?,
    val timestampMs: Long,
    val listenedSec: Int,
    val completed: Boolean = false,
)

@Immutable
data class TrackStat(
    val trackId: String,
    val title: String,
    val artist: String,
    val thumbUrl: String?,
    val playCount: Int,
    val totalSec: Int,
)

@Immutable
data class ArtistStat(
    val artist: String,
    val playCount: Int,
    val totalSec: Int,
)

@Immutable
data class RecapSummary(
    val totalSeconds: Int,
    val totalPlays: Int,
    val uniqueTracks: Int,
    val uniqueArtists: Int,
    val topTracks: List<TrackStat>,
    val topArtists: List<ArtistStat>,
)

enum class RecapPeriod(val label: String) {
    MONTH("Tháng này"),
    YEAR("Năm nay"),
    ALL("Tất cả"),
}

// Danh sách thể loại kèm các cụm tìm kiếm nhắm đúng cộng đồng nghe nhạc Việt Nam
val GENRE_QUERIES: Map<String, List<String>> = mapOf(
    "V-Pop" to listOf("V-Pop hit mới nhất"),
    "Hip-Hop" to listOf("Rap Việt underground hip hop", "MCK Obito Wxrdie"),
    "K-Pop" to listOf("K-Pop top songs"),
    "New Wave" to listOf("Kiddi Lil Liem", "Hoo Eren nhạc", "BIG WIND Lil Liem"),
    "Cloud Rap" to listOf("Lil Liem Kiddi cloud rap", "Eren Hoo Dangrangto", "cloud rap việt"),
    "R&B" to listOf("R&B Việt chill"),
    "Indie" to listOf("Indie Việt chill"),
    "US-UK" to listOf("US UK Pop hits"),
    "Lo-Fi" to listOf("Lo-Fi Việt chill beats"),
    "Ballad" to listOf("Ballad Việt buồn"),
    "EDM" to listOf("EDM Vinahouse remix"),
    "J-Pop" to listOf("J-Pop anime hits"),
    "Phonk" to listOf("Phonk drift"),
    "Rock" to listOf("Rock Việt alternative"),
)

val GENRE_LIST: List<String> = GENRE_QUERIES.keys.toList()

fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

fun formatListenTotal(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    return when {
        hours > 0 -> "${hours}g ${minutes}p"
        minutes > 0 -> "${minutes} phút"
        else -> "${safe} giây"
    }
}
