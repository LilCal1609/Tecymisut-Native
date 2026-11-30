package com.tecymisut.player.model

import androidx.compose.runtime.Immutable

enum class TrackSource {
    YOUTUBE,
    LOCAL,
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
)

@Immutable
data class ListenEvent(
    val trackId: String,
    val title: String,
    val artist: String,
    val thumbUrl: String?,
    val timestampMs: Long,
    val listenedSec: Int,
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

val GENRE_OPTIONS: List<Pair<String, String>> = listOf(
    "V-Pop" to "V-Pop hit mới nhất",
    "Hip-Hop" to "Vietnamese hip hop rap",
    "K-Pop" to "K-Pop top songs",
    "New Wave" to "New Wave synthpop",
    "Cloud Rap" to "Cloud Rap melodic rap",
    "R&B" to "R&B chill",
    "Indie" to "Indie Việt chill",
    "US-UK" to "US UK Pop hits",
    "Lo-Fi" to "Lo-Fi hip hop beats",
    "Ballad" to "Ballad Việt buồn",
    "EDM" to "EDM Vinahouse remix",
    "J-Pop" to "J-Pop anime hits",
    "Phonk" to "Phonk drift",
    "Rock" to "Alternative Rock",
)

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
