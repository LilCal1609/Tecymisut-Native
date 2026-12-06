package com.tecymisut.player.model

import androidx.compose.runtime.Immutable

enum class TrackSource {
    YOUTUBE,
    LOCAL,
    COMMUNITY,
}

enum class SearchScope(val label: String) {
    ALL("Tất cả"),
    YT_MUSIC("YT Music"),
    YOUTUBE("YouTube"),
}

enum class UiStyle(val label: String, val desc: String) {
    DEFAULT("Mặc định (OLED)", "Nền đen thuần OLED tối giản, tiết kiệm pin"),
    LIQUID_GLASS("Liquid Glass", "Kính mờ dễ đọc, viền bắt sáng & nền loang màu"),
}

enum class AppLanguage(val label: String) {
    VI("Tiếng Việt"),
    EN("English"),
}

enum class ClockStyle(val label: String) {
    DIGITAL("Đồng hồ số"),
    ANALOG("Đồng hồ tròn"),
}

enum class MusicPlatform(val label: String) {
    YOUTUBE_MUSIC("YouTube Music"),
    SPOTIFY("Spotify"),
    SOUNDCLOUD("SoundCloud"),
    TIDAL("Tidal"),
}

enum class CommunityKind(val key: String, val label: String) {
    SONG("song", "Nhạc cộng đồng"),
    BEAT("beat", "Kho Beat"),
}

enum class NotifArtStyle(val label: String) {
    NORMAL("Ảnh bìa bình thường"),
    VINYL_DISC("Đĩa nhạc xoay"),
}

enum class LandscapePlayerStyle(val label: String) {
    STANDARD("Đầy đủ nút"),
    MINIMAL_ZEN("Chỉ Đĩa & Lyrics"),
}

@Immutable
data class AudioLabSettings(
    val enabled: Boolean = false,
    val preset: String = "Phẳng",
    val bassBoost: Int = 0, // 0..100%
    val virtualizer: Int = 0, // 0..100%
    val bandLevels: List<Int> = listOf(0, 0, 0, 0, 0), // 5 bands: 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz (-12..+12 dB)
    val playbackSpeed: Float = 1.0f,
)

@Immutable
data class LinkedCollection(
    val platform: String,
    val title: String,
    val sourceUrl: String,
    val tracks: List<Track> = emptyList(),
)

val AUDIO_LAB_PRESETS: List<Pair<String, AudioLabSettings>> = listOf(
    "Phẳng" to AudioLabSettings(enabled = true, preset = "Phẳng", bassBoost = 0, virtualizer = 0, bandLevels = listOf(0, 0, 0, 0, 0)),
    "Siêu Bass" to AudioLabSettings(enabled = true, preset = "Siêu Bass", bassBoost = 82, virtualizer = 35, bandLevels = listOf(9, 6, 1, 2, 4)),
    "Pop" to AudioLabSettings(enabled = true, preset = "Pop", bassBoost = 35, virtualizer = 25, bandLevels = listOf(2, 4, 2, 4, 3)),
    "Rock" to AudioLabSettings(enabled = true, preset = "Rock", bassBoost = 50, virtualizer = 40, bandLevels = listOf(6, 3, -1, 4, 7)),
    "Lo-Fi" to AudioLabSettings(enabled = true, preset = "Lo-Fi", bassBoost = 45, virtualizer = 55, bandLevels = listOf(5, 3, 0, -3, -5)),
    "Giọng hát" to AudioLabSettings(enabled = true, preset = "Giọng hát", bassBoost = 15, virtualizer = 20, bandLevels = listOf(-2, 1, 6, 5, 2)),
)

val PROFILE_CARD_PALETTE: List<Pair<String, Long>> = listOf(
    "Ngọc lục bảo" to 0xFF142E27,
    "Đêm xanh" to 0xFF13223D,
    "Tím khói" to 0xFF281B3E,
    "Đỏ rượu" to 0xFF3E1924,
    "Xanh biển" to 0xFF12343D,
    "Hổ phách" to 0xFF3A2914,
    "Hồng trầm" to 0xFF3B1F30,
    "Đen tuyền" to 0xFF14151B,
)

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
        if (source != TrackSource.YOUTUBE) return url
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
data class AlbumItem(
    val id: String,
    val title: String,
    val artist: String,
    val thumbUrl: String?,
    val query: String,
)

@Immutable
data class UserPlaylist(
    val id: String,
    val name: String,
    val tracks: List<Track> = emptyList(),
)

@Immutable
data class TrackReview(
    val id: String,
    val trackId: String,
    val userId: String,
    val userName: String,
    val rating: Float,
    val comment: String,
    val createdAtMs: Long = 0L,
)

@Immutable
data class CommunityUpload(
    val id: String,
    val kind: CommunityKind,
    val title: String,
    val artist: String,
    val genre: String,
    val bpm: Int?,
    val audioUrl: String,
    val coverUrl: String?,
    val playCount: Int,
    val uploaderName: String,
) {
    fun toTrack(): Track = Track(
        id = "comm:$id",
        title = if (kind == CommunityKind.BEAT && bpm != null) "$title (${bpm} BPM)" else title,
        artist = "$artist · ${if (kind == CommunityKind.BEAT) "Beat" else uploaderName}",
        thumbUrl = coverUrl,
        source = TrackSource.COMMUNITY,
        localUri = audioUrl,
    )
}

@Immutable
data class FriendEntry(
    val userId: String,
    val friendCode: String,
    val displayName: String,
    val avatarUrl: String?,
    val status: String,
    val incoming: Boolean,
)

@Immutable
data class DirectorySearchResult(
    val users: List<FriendEntry>,
    val matchedSelf: Boolean = false,
    val error: String? = null,
)

enum class LeaderboardTab(val label: String) {
    MONTH("Tháng này"),
    ALL("Tất cả"),
    FRIENDS("Bạn bè"),
}

@Immutable
data class LeaderboardEntry(
    val userId: String,
    val friendCode: String,
    val displayName: String,
    val avatarUrl: String?,
    val totalSeconds: Long,
    val monthSeconds: Long,
    val monthKey: String,
    val totalPlays: Int,
    val topArtist: String? = null,
    val avatarFrame: AvatarFrame = AvatarFrame.NONE,
    val nameEffect: NameEffect = NameEffect.DEFAULT,
    val titleId: String? = null,
    val cardColorHex: Long = 0xFF142E27,
)

enum class AvatarFrame(
    val label: String,
    val unlockHint: String,
    val minListenMin: Int,
    val colors: List<Long>,
    val animated: Boolean = false,
) {
    NONE("Mặc định", "Miễn phí", 0, listOf(0x33FFFFFF), false),
    EMERALD_NEON("Lục bảo Neon", "Miễn phí", 0, listOf(0xFF1ED760, 0xFF00E5FF), false),
    SAKURA_GLOW("Anh đào", "Miễn phí", 0, listOf(0xFFFF6B9D, 0xFFFFB6C1), false),
    CYBER_PULSE("Sóng Cyber", "Nghe 30 phút", 30, listOf(0xFF9B5DE5, 0xFF00F5D4, 0xFF7B2CBF), true),
    GOLD_ROYAL("Hoàng Kim", "Nghe 3 giờ", 180, listOf(0xFFFFD54F, 0xFFFF8F00, 0xFFFFF59D), true),
    ETERNAL_FLAME("Lửa Bất Diệt", "Nghe 10 giờ", 600, listOf(0xFFFF3D00, 0xFFFFAB00, 0xFFFF1744), true),
    RAINBOW_HALO("Hào Quang 7 Sắc", "Nghe 25 giờ", 1500, listOf(0xFFFF4D6D, 0xFFFFC300, 0xFF1ED760, 0xFF00BBF9, 0xFF9B5DE5), true);

    fun isUnlocked(totalListenSec: Int): Boolean = totalListenSec >= minListenMin * 60
}

enum class NameEffect(
    val label: String,
    val unlockHint: String,
    val minListenMin: Int,
    val colors: List<Long>,
    val animated: Boolean = false,
) {
    DEFAULT("Trắng sáng", "Miễn phí", 0, listOf(0xFFFFFFFF), false),
    EMERALD("Ngọc lục bảo", "Miễn phí", 0, listOf(0xFF1ED760, 0xFF69F0AE), false),
    SUNSET("Hoàng hôn", "Miễn phí", 0, listOf(0xFFFF758C, 0xFFFFB199), false),
    CYBER("Tím Neon", "Nghe 15 phút", 15, listOf(0xFF00F5D4, 0xFFB388FF, 0xFF00E5FF), true),
    GOLD_SHIMMER("Ánh kim", "Nghe 2 giờ", 120, listOf(0xFFFFE082, 0xFFFFB300, 0xFFFFF8E1), true),
    RAINBOW_FLOW("Cầu vồng trôi", "Nghe 15 giờ", 900, listOf(0xFFFF595E, 0xFFFFCA3A, 0xFF8AC926, 0xFF1982C4, 0xFF9B5DE5), true);

    fun isUnlocked(totalListenSec: Int): Boolean = totalListenSec >= minListenMin * 60
}

enum class ProfileTitle(
    val id: String,
    val badge: String,
    val icon: String,
    val colorHex: Long,
    val requirement: String,
) {
    NEWBIE("newbie", "Tân Binh Giai Điệu", "🎵", 0xFF7DD3FC, "Mở sẵn cho mọi thành viên"),
    MUSIC_LOVER("music_lover", "Tín Đồ Âm Nhạc", "🎧", 0xFF1ED760, "Nghe tích luỹ từ 1 giờ trở lên"),
    GRINDER("grinder", "Chiến Thần Cày Nhạc", "⚡", 0xFFFFB300, "Nghe tích luỹ từ 10 giờ trở lên"),
    LEGEND("legend", "Huyền Thoại Thính Giả", "👑", 0xFFFFD54F, "Nghe tích luỹ từ 50 giờ trở lên"),
    IMMORTAL("immortal", "Bậc Thầy Bất Tử", "🔥", 0xFFFF5252, "Nghe tích luỹ từ 150 giờ trở lên"),
    NIGHT_OWL("night_owl", "Cú Đêm Sâu Lắng", "🌙", 0xFFA78BFA, "Nghe từ 30 phút khung đêm (22h–04h)"),
    LOYAL_HEART("loyal_heart", "Kẻ Chung Tình", "💘", 0xFFF472B6, "Nghe lặp 1 bài từ 10 lượt trở lên"),
    EXPLORER("explorer", "Nhà Thám Hiểm", "🧭", 0xFF34D399, "Khám phá từ 30 bài hát khác nhau"),
    SUPER_FAN("super_fan", "Fan Cứng Chính Hiệu", "🌟", 0xFFFBBF24, "Nghe 1 nghệ sĩ từ 15 lượt trở lên"),
    COLLECTOR("collector", "Sưu Tầm Gia", "💎", 0xFF38BDF8, "Thích 20+ bài hoặc lưu 2+ playlist/tuyển tập");

    companion object {
        fun byId(id: String?): ProfileTitle? = entries.firstOrNull { it.id == id }
    }
}

object ProfileCosmetics {
    fun unlockedTitles(
        totalListenSec: Int,
        nightSeconds: Int,
        maxSingleTrackPlays: Int,
        uniqueTracks: Int,
        maxArtistPlays: Int,
        likedCount: Int,
        collectionCount: Int,
    ): Set<ProfileTitle> = buildSet {
        add(ProfileTitle.NEWBIE)
        if (totalListenSec >= 3600) add(ProfileTitle.MUSIC_LOVER)
        if (totalListenSec >= 36_000) add(ProfileTitle.GRINDER)
        if (totalListenSec >= 180_000) add(ProfileTitle.LEGEND)
        if (totalListenSec >= 540_000) add(ProfileTitle.IMMORTAL)
        if (nightSeconds >= 1800) add(ProfileTitle.NIGHT_OWL)
        if (maxSingleTrackPlays >= 10) add(ProfileTitle.LOYAL_HEART)
        if (uniqueTracks >= 30) add(ProfileTitle.EXPLORER)
        if (maxArtistPlays >= 15) add(ProfileTitle.SUPER_FAN)
        if (likedCount >= 20 || collectionCount >= 2) add(ProfileTitle.COLLECTOR)
    }

    fun unlockedTitlesFor(
        recap: RecapSummary,
        likedCount: Int,
        collectionCount: Int,
    ): Set<ProfileTitle> = unlockedTitles(
        totalListenSec = recap.totalSeconds,
        nightSeconds = recap.timeOfDaySeconds.getOrElse(3) { 0 },
        maxSingleTrackPlays = recap.topTracks.maxOfOrNull { it.playCount } ?: 0,
        uniqueTracks = recap.uniqueTracks,
        maxArtistPlays = recap.topArtists.maxOfOrNull { it.playCount } ?: 0,
        likedCount = likedCount,
        collectionCount = collectionCount,
    )
}

@Immutable
data class PublicProfileShowcase(
    val userId: String,
    val friendCode: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val cardColorHex: Long = 0xFF142E27,
    val avatarFrame: AvatarFrame = AvatarFrame.NONE,
    val nameEffect: NameEffect = NameEffect.DEFAULT,
    val titleId: String? = null,
    val totalSeconds: Long = 0L,
    val monthSeconds: Long = 0L,
    val totalPlays: Int = 0,
    val topTracks: List<TrackStat> = emptyList(),
    val topArtists: List<ArtistStat> = emptyList(),
)

@Immutable
data class MusicChatMessage(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val senderName: String,
    val itemKind: String,
    val title: String,
    val subtitle: String,
    val note: String,
    val tracks: List<Track>,
    val createdAtMs: Long = 0L,
)

val MUSIC_CHAT_VIBES: List<String> = listOf(
    "🔥 Cuốn lắm",
    "🌙 Đêm khuya",
    "🎧 Tặng bạn",
    "💔 Suy quá",
    "⚡ Lên nhạc",
    "☕ Chill nhẹ",
)

@Immutable
data class SharedMusicItem(
    val id: String,
    val senderName: String,
    val itemKind: String,
    val title: String,
    val subtitle: String,
    val note: String,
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
    val language: AppLanguage = AppLanguage.VI,
    val lowSpecMode: Boolean = false,
    val clockStyle: ClockStyle = ClockStyle.DIGITAL,
    val linkedPlatforms: List<String> = emptyList(),
    val lyricsOffsetMs: Long = 0L,
    val vinylMode: Boolean = false,
    val notifArtStyle: NotifArtStyle = NotifArtStyle.NORMAL,
    val dynamicIslandEnabled: Boolean = true,
    val landscapeStyle: LandscapePlayerStyle = LandscapePlayerStyle.STANDARD,
    val landscapeLyricsOnLeft: Boolean = false,
    val smoothEndFade: Boolean = true,
    val profileCardColorHex: Long = 0xFF142E27,
    val avatarFrame: AvatarFrame = AvatarFrame.NONE,
    val nameEffect: NameEffect = NameEffect.DEFAULT,
    val selectedTitleId: String? = ProfileTitle.NEWBIE.id,
    val audioLab: AudioLabSettings = AudioLabSettings(),
)

@Immutable
data class MoodCard(
    val title: String,
    val query: String,
    val colorHex: Long,
    val iconKey: String = "music",
)

// Thẻ "Tâm trạng & khoảnh khắc" kèm icon cho màn Tìm kiếm
val MOOD_CARDS: List<MoodCard> = listOf(
    MoodCard("Đêm muộn", "Lil Liem Kiddi chill đêm khuya", 0xFF1D2D44, "night"),
    MoodCard("Buồn", "nhạc Việt buồn chill ballad", 0xFF3A2338, "rain"),
    MoodCard("Gaming", "Phonk EDM gaming bass boosted", 0xFF1E3A34, "game"),
    MoodCard("Lãng mạn", "R&B Việt tình yêu chill", 0xFF4A2535, "love"),
    MoodCard("Tập trung", "Lo-Fi chill study beats", 0xFF233746, "focus"),
    MoodCard("Party", "Vinahouse hip hop quẩy", 0xFF43301D, "party"),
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
    val thumbUrl: String? = null,
)

@Immutable
data class RecapMonthKey(
    val year: Int,
    val month: Int, // 1..12
) {
    val label: String get() = "Tháng $month/$year"
    val shortLabel: String get() = "T$month/$year"
}

@Immutable
data class RecapSummary(
    val totalSeconds: Int,
    val totalPlays: Int,
    val uniqueTracks: Int,
    val uniqueArtists: Int,
    val topTracks: List<TrackStat>,
    val topArtists: List<ArtistStat>,
    val periodLabel: String = "",
    val activeDays: Int = 0,
    val longestStreakDays: Int = 0,
    val peakHour: Int = -1,
    // 4 khung giờ trong ngày (giây): Sáng (5-11), Chiều (12-17), Tối (18-21), Đêm (22-4)
    val timeOfDaySeconds: List<Int> = listOf(0, 0, 0, 0),
    // Biểu đồ nhịp nghe: 12 tháng (khi xem Năm) hoặc 7 ngày trong tuần T2..CN (khi xem Tháng)
    val breakdownLabels: List<String> = emptyList(),
    val breakdownSeconds: List<Int> = emptyList(),
    val personaTitle: String = "",
    val personaDesc: String = "",
    val topArtistSharePct: Int = 0,
)

enum class RecapPeriod(val label: String) {
    MONTH("Theo tháng"),
    YEAR("Theo năm"),
    ALL("Tất cả"),
}

// Danh sách thể loại hướng tới người nghe Việt Nam (lấy cảm hứng từ YouTube Music & Spotify VN)
val GENRE_QUERIES: Map<String, List<String>> = mapOf(
    "V-Pop" to listOf("V-Pop hit mới nhất", "nhạc trẻ Việt Nam hay nhất", "Sơn Tùng M-TP SOOBIN Wren Evans HIEUTHUHAI"),
    "R&B Việt" to listOf("R&B Việt chill hay nhất", "tlinh VSTRA Grey D JustaTee Wren Evans", "nhạc R&B Việt Nam nhẹ nhàng"),
    "R&B / Soul" to listOf("R&B Soul chill hits", "SZA The Weeknd Frank Ocean Daniel Caesar", "smooth R&B late night"),
    "Rap Việt" to listOf("Rap Việt underground hip hop", "MCK Obito Wxrdie HIEUTHUHAI", "Low G B Ray Andree Right Hand Karik"),
    "Indie Việt" to listOf("Indie Việt chill hay nhất", "Vũ Ngọt Chillies Cá Hồi Hoang", "Thịnh Suy Madihu nhạc indie Việt"),
    "Ballad Việt" to listOf("Ballad Việt buồn hay nhất", "Hà Anh Tuấn Quân AP Phan Mạnh Quỳnh", "Hòa Minzy Erik Đức Phúc ballad"),
    "Nhạc Buồn" to listOf("nhạc buồn tâm trạng đêm khuya Việt", "ballad suy lofi buồn Việt Nam", "nhạc Việt nghe lúc buồn"),
    "New Wave" to listOf("Kiddi Lil Liem", "Hoo Eren nhạc", "BIG WIND Lil Liem", "new wave việt underground"),
    "Cloud Rap" to listOf("Lil Liem Kiddi cloud rap", "Eren Hoo Dangrangto", "cloud rap việt", "melodic rap việt chill"),
    "Bolero & Trữ Tình" to listOf("Bolero trữ tình hay nhất", "Lệ Quyên Quang Lê Mạnh Quỳnh Như Quỳnh", "nhạc vàng nhạc xưa trữ tình"),
    "Remix / Vinahouse" to listOf("nhạc remix TikTok hot nhất Việt Nam", "Vinahouse cực căng remix hay nhất", "nhạc trẻ remix sôi động"),
    "Acoustic" to listOf("Acoustic Việt cover hay nhất", "nhạc mộc guitar chill Việt Nam", "acoustic phòng trà nhẹ nhàng"),
    "Lo-Fi / Tập Trung" to listOf("Lo-Fi Việt chill beats", "lofi chill nhạc Việt học bài làm việc", "lofi hip hop study beats"),
    "Nhạc Phim (OST)" to listOf("nhạc phim Việt Nam OST hay nhất", "OST phim Hàn Quốc hay nhất", "anime OST emotional hits"),
    "K-Pop" to listOf("K-Pop top songs", "K-Pop hits mới nhất", "NewJeans aespa BLACKPINK BTS BIGBANG"),
    "US-UK Pop" to listOf("US UK Pop hits", "The Weeknd Billie Eilish Taylor Swift Bruno Mars", "Billboard top pop songs"),
    "EDM" to listOf("EDM dance hits", "Alan Walker Martin Garrix Avicii Illenium", "nhạc EDM sôi động hay nhất"),
    "J-Pop / City Pop" to listOf("J-Pop anime hits", "YOASOBI Kenshi Yonezu Fujii Kaze", "Japanese city pop chill"),
    "Rock" to listOf("Rock Việt alternative", "Bức Tường Ngọt Cá Hồi Hoang", "Linkin Park alternative rock hits"),
    "Phonk / Gym" to listOf("Phonk drift", "Brazilian phonk bass boosted", "nhạc tập gym phonk cực cháy"),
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
