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

enum class CosmeticRarity(val label: String, val colorHex: Long) {
    BASIC("Cơ bản", 0xFF94A3B8),
    RARE("Hiếm", 0xFF38BDF8),
    EPIC("Sử Thi", 0xFFC084FC),
    LEGENDARY("Huyền Thoại", 0xFFFFB300),
    MYTHIC("Thần Thoại", 0xFFFF4D6D),
}

enum class AvatarFrame(
    val label: String,
    val unlockHint: String,
    val minListenMin: Int,
    val colors: List<Long>,
    val animated: Boolean = false,
    val gemPrice: Int = 0, // > 0 => bán trong Cửa hàng Gem
    val rewardTitleId: String? = null, // != null => tặng riêng khi nhận danh hiệu
    val rarity: CosmeticRarity = CosmeticRarity.BASIC,
    val desc: String = "",
) {
    // --- 7 khung cũ (giữ nguyên) ---
    NONE("Mặc định", "Miễn phí", 0, listOf(0x33FFFFFF), false, rarity = CosmeticRarity.BASIC, desc = "Viền tối giản tinh gọn"),
    EMERALD_NEON("Lục bảo Neon", "Miễn phí", 0, listOf(0xFF1ED760, 0xFF00E5FF), false, rarity = CosmeticRarity.BASIC, desc = "Viền neon xanh lục bảo đặc trưng"),
    SAKURA_GLOW("Anh đào", "Miễn phí", 0, listOf(0xFFFF6B9D, 0xFFFFB6C1), false, rarity = CosmeticRarity.BASIC, desc = "Sắc hồng anh đào cùng cánh hoa nhẹ"),
    CYBER_PULSE("Sóng Cyber", "Nghe 30 phút", 30, listOf(0xFF9B5DE5, 0xFF00F5D4, 0xFF7B2CBF), true, rarity = CosmeticRarity.RARE, desc = "Cung HUD công nghệ xoay mượt"),
    GOLD_ROYAL("Hoàng Kim", "Nghe 3 giờ hoặc Danh hiệu Huyền Thoại", 180, listOf(0xFFFFD54F, 0xFFFF8F00, 0xFFFFF59D), true, rarity = CosmeticRarity.EPIC, desc = "Vương miện hoàng kim rực rỡ"),
    ETERNAL_FLAME("Lửa Bất Diệt", "Nghe 10 giờ", 600, listOf(0xFFFF3D00, 0xFFFFAB00, 0xFFFF1744), true, rarity = CosmeticRarity.EPIC, desc = "Vòng lửa rực cháy kèm tia than hồng"),
    RAINBOW_HALO("Hào Quang 7 Sắc", "Nghe 25 giờ hoặc Danh hiệu Bất Tử", 1500, listOf(0xFFFF4D6D, 0xFFFFC300, 0xFF1ED760, 0xFF00BBF9, 0xFF9B5DE5), true, rarity = CosmeticRarity.LEGENDARY, desc = "Hào quang cầu vồng lấp lánh"),

    // --- 6 khung mới lấy cảm hứng từ 6 mẫu video (mua bằng Gem trong Cửa hàng) ---
    MOONLIGHT_CLOUD(
        label = "Mây Trăng Bạc",
        unlockHint = "Mua bằng 950 Gem",
        minListenMin = 0,
        colors = listOf(0xFFF8FAFC, 0xFFC4B5FD, 0xFF93C5FD),
        animated = true,
        gemPrice = 950,
        rarity = CosmeticRarity.RARE,
        desc = "Vòng ánh trăng bạc bồng bềnh giữa mây trắng & sao lấp lánh",
    ),
    HELLFIRE_VORTEX(
        label = "Hỏa Ngục Tím",
        unlockHint = "Mua bằng 1.150 Gem",
        minListenMin = 0,
        colors = listOf(0xFFFF2E93, 0xFFA855F7, 0xFFFFD1E8),
        animated = true,
        gemPrice = 1150,
        rarity = CosmeticRarity.RARE,
        desc = "Xoáy lửa plasma tím hồng rực cháy cuộn quanh ảnh đại diện",
    ),
    SHARK_FANG(
        label = "Hàm Cá Mập",
        unlockHint = "Mua bằng 1.550 Gem",
        minListenMin = 0,
        colors = listOf(0xFFF8FAFC, 0xFF1E293B, 0xFFFF3B5C),
        animated = true,
        gemPrice = 1550,
        rarity = CosmeticRarity.EPIC,
        desc = "Hàm răng cá mập trắng đen sắc lẹm cùng tia ánh đỏ cực ngầu",
    ),
    FROST_KITSUNE(
        label = "Hồ Ly Băng Kiếm",
        unlockHint = "Mua bằng 2.100 Gem",
        minListenMin = 0,
        colors = listOf(0xFF38F9FF, 0xFF0EA5E9, 0xFFE2E8F0),
        animated = true,
        gemPrice = 2100,
        rarity = CosmeticRarity.EPIC,
        desc = "Ngọn hồ hỏa băng lam uốn lượn kết hợp kiếm khí bạc sắc bén",
    ),
    INK_ECLIPSE(
        label = "Nhật Thực Thủy Mặc",
        unlockHint = "Mua bằng 2.450 Gem",
        minListenMin = 0,
        colors = listOf(0xFFFFFFFF, 0xFF0F172A, 0xFF67E8F9),
        animated = true,
        gemPrice = 2450,
        rarity = CosmeticRarity.LEGENDARY,
        desc = "Vòng xoáy mực thủy mặc đen trắng tương phản mạnh cùng ánh nhật thực",
    ),
    HADES_FLAME(
        label = "Lửa Minh Giới",
        unlockHint = "Mua bằng 2.850 Gem",
        minListenMin = 0,
        colors = listOf(0xFF22D3EE, 0xFF0284C7, 0xFF99F6E4),
        animated = true,
        gemPrice = 2850,
        rarity = CosmeticRarity.LEGENDARY,
        desc = "Ngọn u hỏa xanh lam bùng lên từ ấn ký minh giới huyền bí",
    ),

    // --- 3 khung Thần Thoại độc quyền tặng kèm 3 siêu danh hiệu ---
    CHRONO_MASTER(
        label = "Vòng Thời Gian",
        unlockHint = "Quà danh hiệu Kẻ Kiểm Soát Thời Gian",
        minListenMin = 0,
        colors = listOf(0xFFFFD54F, 0xFF38BDF8, 0xFFFEF08A),
        animated = true,
        rewardTitleId = "time_controller",
        rarity = CosmeticRarity.MYTHIC,
        desc = "Vòng đồng hồ thiên văn xoay đều với kim giờ vàng & chòm sao",
    ),
    SOUL_SYMPHONY(
        label = "Thiên Hà Thanh Âm",
        unlockHint = "Quà danh hiệu Nhạc Là Mạng Sống (1.000g)",
        minListenMin = 0,
        colors = listOf(0xFF1ED760, 0xFFFFD54F, 0xFFFF4D6D, 0xFF38BDF8),
        animated = true,
        rewardTitleId = "music_is_life",
        rarity = CosmeticRarity.MYTHIC,
        desc = "Sóng âm thiên hà đa tầng phát sáng dành riêng cho tín đồ 1.000 giờ",
    ),
    ARCANE_MAESTRO(
        label = "Ấn Phù Thủy Âm Nhạc",
        unlockHint = "Quà danh hiệu Phù Thủy Âm Nhạc (100 bài)",
        minListenMin = 0,
        colors = listOf(0xFFC084FC, 0xFFFFD54F, 0xFF38F9FF),
        animated = true,
        rewardTitleId = "music_wizard",
        rarity = CosmeticRarity.MYTHIC,
        desc = "Pháp trận cổ ngữ xoay kép dành riêng cho bậc thầy sáng tạo 100 tác phẩm",
    );

    val isStoreItem: Boolean get() = gemPrice > 0
    val isTitleReward: Boolean get() = rewardTitleId != null

    fun isUnlocked(totalListenSec: Int, ownedFrames: Set<String> = emptySet()): Boolean {
        if (name in ownedFrames) return true
        if (gemPrice > 0 || rewardTitleId != null) return false
        return totalListenSec >= minListenMin * 60
    }
}

enum class NameEffect(
    val label: String,
    val unlockHint: String,
    val minListenMin: Int,
    val colors: List<Long>,
    val animated: Boolean = false,
    val gemPrice: Int = 0,
    val glowColorHex: Long = 0x00000000,
    val rarity: CosmeticRarity = CosmeticRarity.BASIC,
) {
    // --- 6 hiệu ứng cơ bản ---
    DEFAULT("Trắng sáng", "Miễn phí", 0, listOf(0xFFFFFFFF), false, rarity = CosmeticRarity.BASIC),
    EMERALD("Ngọc lục bảo", "Miễn phí", 0, listOf(0xFF1ED760, 0xFF69F0AE), false, glowColorHex = 0x551ED760, rarity = CosmeticRarity.BASIC),
    SUNSET("Hoàng hôn", "Miễn phí", 0, listOf(0xFFFF758C, 0xFFFFB199), false, glowColorHex = 0x55FF758C, rarity = CosmeticRarity.BASIC),
    CYBER("Tím Neon", "Nghe 15 phút", 15, listOf(0xFF00F5D4, 0xFFB388FF, 0xFF00E5FF), true, glowColorHex = 0x6600F5D4, rarity = CosmeticRarity.RARE),
    GOLD_SHIMMER("Ánh kim", "Nghe 2 giờ", 120, listOf(0xFFFFE082, 0xFFFFB300, 0xFFFFF8E1), true, glowColorHex = 0x77FFB300, rarity = CosmeticRarity.RARE),
    RAINBOW_FLOW("Cầu vồng trôi", "Nghe 15 giờ", 900, listOf(0xFFFF595E, 0xFFFFCA3A, 0xFF8AC926, 0xFF1982C4, 0xFF9B5DE5), true, glowColorHex = 0x669B5DE5, rarity = CosmeticRarity.EPIC),

    // --- 6 hiệu ứng tên cao cấp bán trong Cửa hàng Gem ---
    HELLFIRE_NAME("Hỏa Tím Rực Cháy", "Mua bằng 800 Gem", 0, listOf(0xFFFF2E93, 0xFFC084FC, 0xFFFFD1E8), true, gemPrice = 800, glowColorHex = 0x88FF2E93, rarity = CosmeticRarity.RARE),
    MOON_SILVER_NAME("Ánh Trăng Bạc", "Mua bằng 850 Gem", 0, listOf(0xFFF8FAFC, 0xFFC4B5FD, 0xFFE0F2FE), true, gemPrice = 850, glowColorHex = 0x88C4B5FD, rarity = CosmeticRarity.RARE),
    ICE_BLUE_NAME("Hàn Băng Minh Giới", "Mua bằng 950 Gem", 0, listOf(0xFF22D3EE, 0xFF99F6E4, 0xFF38BDF8), true, gemPrice = 950, glowColorHex = 0x8822D3EE, rarity = CosmeticRarity.RARE),
    INK_SLASH_NAME("Thủy Mặc Đen Trắng", "Mua bằng 1.450 Gem", 0, listOf(0xFFFFFFFF, 0xFF94A3B8, 0xFF67E8F9, 0xFFFFFFFF), true, gemPrice = 1450, glowColorHex = 0x8867E8F9, rarity = CosmeticRarity.EPIC),
    CRIMSON_PULSE_NAME("Huyết Ngọc Nhịp Tim", "Mua bằng 1.800 Gem", 0, listOf(0xFFFF1744, 0xFFFF8A80, 0xFFFF5252), true, gemPrice = 1800, glowColorHex = 0x99FF1744, rarity = CosmeticRarity.EPIC),
    PRISMATIC_GOD_NAME("Thần Quang Đa Sắc", "Mua bằng 2.400 Gem", 0, listOf(0xFFFF4D6D, 0xFFFFD54F, 0xFF1ED760, 0xFF38F9FF, 0xFFC084FC), true, gemPrice = 2400, glowColorHex = 0xAAFFD54F, rarity = CosmeticRarity.LEGENDARY);

    val isStoreItem: Boolean get() = gemPrice > 0

    fun isUnlocked(totalListenSec: Int, ownedEffects: Set<String> = emptySet()): Boolean {
        if (name in ownedEffects) return true
        if (gemPrice > 0) return false
        return totalListenSec >= minListenMin * 60
    }
}

enum class TitleCategory(val label: String) {
    MYTHIC("Siêu Danh Hiệu"),
    GENERAL("Thành Tích"),
    GENRE("Thể Loại Nhạc"),
}

enum class ProfileTitle(
    val id: String,
    val badge: String,
    val icon: String,
    val colorHex: Long,
    val requirement: String,
    val gemReward: Int,
    val category: TitleCategory = TitleCategory.GENERAL,
    val rewardFrame: AvatarFrame? = null,
) {
    // --- 3 SIÊU DANH HIỆU CỰC KHÓ (tặng Gem khủng + Khung Độc Quyền!) ---
    TIME_CONTROLLER(
        id = "time_controller",
        badge = "Kẻ Kiểm Soát Thời Gian",
        icon = "⏳",
        colorHex = 0xFF38BDF8,
        requirement = "Nghe cố định 1 khung giờ (Sáng/Chiều/Tối/Đêm) suốt 7 ngày liên tiếp (các khung giờ khác ≤ 10%/ngày)",
        gemReward = 400,
        category = TitleCategory.MYTHIC,
        rewardFrame = AvatarFrame.CHRONO_MASTER,
    ),
    MUSIC_IS_LIFE(
        id = "music_is_life",
        badge = "Nhạc Là Mạng Sống",
        icon = "🌌",
        colorHex = 0xFFFF4D6D,
        requirement = "Đạt tổng thời gian nghe nhạc 1.000 giờ",
        gemReward = 500,
        category = TitleCategory.MYTHIC,
        rewardFrame = AvatarFrame.SOUL_SYMPHONY,
    ),
    MUSIC_WIZARD(
        id = "music_wizard",
        badge = "Phù Thủy Âm Nhạc",
        icon = "🧙",
        colorHex = 0xFFC084FC,
        requirement = "Đăng tải 100 bài hát hoặc Beat lên Nhạc cộng đồng / Kho Beat",
        gemReward = 500,
        category = TitleCategory.MYTHIC,
        rewardFrame = AvatarFrame.ARCANE_MAESTRO,
    ),

    // --- Thành tích tổng hợp (độ khó cao hơn, tặng Gem + khung cho mốc khó) ---
    NEWBIE("newbie", "Tân Binh Giai Điệu", "🎵", 0xFF7DD3FC, "Mở sẵn cho mọi thành viên Tecymisut", 30),
    MUSIC_LOVER("music_lover", "Tín Đồ Âm Nhạc", "🎧", 0xFF1ED760, "Nghe tích luỹ từ 5 giờ trở lên", 50),
    GRINDER("grinder", "Chiến Thần Cày Nhạc", "⚡", 0xFFFFB300, "Nghe tích luỹ từ 30 giờ trở lên", 100),
    LEGEND("legend", "Huyền Thoại Thính Giả", "👑", 0xFFFFD54F, "Nghe tích luỹ từ 150 giờ trở lên (Tặng khung Hoàng Kim)", 200, rewardFrame = AvatarFrame.GOLD_ROYAL),
    IMMORTAL("immortal", "Bậc Thầy Bất Tử", "🔥", 0xFFFF5252, "Nghe tích luỹ từ 500 giờ trở lên (Tặng khung Hào Quang 7 Sắc)", 350, rewardFrame = AvatarFrame.RAINBOW_HALO),
    NIGHT_OWL("night_owl", "Cú Đêm Sâu Lắng", "🌙", 0xFFA78BFA, "Nghe tích luỹ 5 giờ khung đêm (22h–04h)", 80),
    EARLY_BIRD("early_bird", "Người Đón Bình Minh", "🌅", 0xFFFDBA74, "Nghe tích luỹ 5 giờ khung sáng (05h–11h)", 80),
    LOYAL_HEART("loyal_heart", "Kẻ Chung Tình", "💘", 0xFFF472B6, "Nghe lặp lại 1 bài hát từ 30 lượt trở lên", 90),
    EXPLORER("explorer", "Nhà Thám Hiểm", "🧭", 0xFF34D399, "Khám phá từ 100 bài hát khác nhau", 100),
    SUPER_FAN("super_fan", "Fan Cứng Chính Hiệu", "🌟", 0xFFFBBF24, "Nghe 1 nghệ sĩ từ 50 lượt trở lên", 120),
    COLLECTOR("collector", "Sưu Tầm Gia", "💎", 0xFF38BDF8, "Yêu thích 60+ bài hoặc lưu 5+ playlist/tuyển tập", 100),
    STREAK_MASTER("streak_master", "Chuỗi Bất Bại", "🔥", 0xFFFB7185, "Nghe nhạc liên tiếp 14 ngày không ngắt quãng", 180),
    SOCIAL_STAR("social_star", "Ngôi Sao Cộng Đồng", "✨", 0xFFFDE047, "Gửi 20 bài qua Chat nhạc & thích 20 hồ sơ bạn bè", 150),

    // --- 10 Danh hiệu theo từng thể loại nhạc người dùng nghe ---
    GENRE_VPOP("genre_vpop", "Trái Tim V-Pop", "🎤", 0xFFFB7185, "Nghe từ 20 lượt nhạc V-Pop", 80, TitleCategory.GENRE),
    GENRE_RAP("genre_rap", "Linh Hồn Rap Việt", "🎙️", 0xFFF97316, "Nghe từ 20 lượt nhạc Rap / Hip-Hop / Cloud Rap", 80, TitleCategory.GENRE),
    GENRE_RNB("genre_rnb", "Giai Điệu R&B", "💜", 0xFFA855F7, "Nghe từ 20 lượt nhạc R&B / Soul", 80, TitleCategory.GENRE),
    GENRE_BALLAD("genre_ballad", "Kẻ Mộng Mơ Ballad", "🌧️", 0xFF60A5FA, "Nghe từ 20 lượt nhạc Ballad / Nhạc Buồn", 80, TitleCategory.GENRE),
    GENRE_INDIE("genre_indie", "Kẻ Lang Thang Indie", "🎸", 0xFF34D399, "Nghe từ 20 lượt nhạc Indie / Acoustic", 80, TitleCategory.GENRE),
    GENRE_LOFI("genre_lofi", "Bậc Thầy Lo-Fi", "☕", 0xFF93C5FD, "Nghe từ 20 lượt nhạc Lo-Fi / Chill / Study", 80, TitleCategory.GENRE),
    GENRE_EDM("genre_edm", "Sứ Giả EDM & Remix", "⚡", 0xFF22D3EE, "Nghe từ 20 lượt nhạc EDM / Remix / Phonk / Vinahouse", 80, TitleCategory.GENRE),
    GENRE_KPOP("genre_kpop", "Tín Đồ K-Pop", "🌟", 0xFFF472B6, "Nghe từ 20 lượt nhạc K-Pop", 80, TitleCategory.GENRE),
    GENRE_USUK("genre_usuk", "Công Dân US-UK", "🌍", 0xFFFBBF24, "Nghe từ 20 lượt nhạc US-UK Pop / Rock", 80, TitleCategory.GENRE),
    GENRE_JPOP("genre_jpop", "Lữ Khách J-Pop / OST", "🌸", 0xFFFDA4AF, "Nghe từ 20 lượt nhạc J-Pop / Anime / OST", 80, TitleCategory.GENRE);

    companion object {
        fun byId(id: String?): ProfileTitle? = entries.firstOrNull { it.id == id }
    }
}

@Immutable
data class ProfileEconomy(
    val gems: Int = 0,
    val ownedFrames: Set<String> = emptySet(),
    val ownedNameEffects: Set<String> = emptySet(),
    val claimedTitleIds: Set<String> = emptySet(),
    val notifiedTitleIds: Set<String> = emptySet(),
    val claimedQuestKeys: Set<String> = emptySet(),
    val dailyDateKey: String = "",
    val dailyLikes: Int = 0,
    val dailyProfileLikes: Int = 0,
    val dailyMusicChats: Int = 0,
    val weeklyKey: String = "",
    val weeklyLikes: Int = 0,
    val weeklyProfileLikes: Int = 0,
    val weeklyMusicChats: Int = 0,
    val likedProfileIds: Set<String> = emptySet(),
    val totalMusicChatsSent: Int = 0,
    val communityUploadCount: Int = 0,
    val updatedAtMs: Long = 0L,
)

object ProfileCosmetics {
    /** Kiểm tra 1 khung giờ cố định suốt 7 ngày liên tiếp, các khung giờ khác ≤ 10% mỗi ngày. */
    fun hasControlledTimeSlotForWeek(events: List<ListenEvent>): Boolean {
        if (events.size < 7) return false
        val byDay = HashMap<Long, IntArray>() // epochDay -> [sang, chieu, toi, dem] seconds
        val cal = java.util.Calendar.getInstance()
        events.forEach { ev ->
            if (ev.timestampMs <= 0L || ev.listenedSec <= 0) return@forEach
            cal.timeInMillis = ev.timestampMs
            val dayKey = cal.get(java.util.Calendar.YEAR).toLong() * 400L + cal.get(java.util.Calendar.DAY_OF_YEAR).toLong()
            // Convert to true contiguous epoch day in local timezone
            val localDay = java.time.Instant.ofEpochMilli(ev.timestampMs)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
                .toEpochDay()
            val bucket = when (cal.get(java.util.Calendar.HOUR_OF_DAY)) {
                in 5..11 -> 0   // Sáng
                in 12..17 -> 1  // Chiều
                in 18..21 -> 2  // Tối
                else -> 3       // Đêm (22h-4h)
            }
            val arr = byDay.getOrPut(localDay) { IntArray(4) }
            arr[bucket] += ev.listenedSec
        }
        if (byDay.size < 7) return false
        val sortedDays = byDay.keys.sorted()
        for (bucket in 0..3) {
            var streak = 0
            var prevDay = Long.MIN_VALUE
            for (day in sortedDays) {
                val arr = byDay[day] ?: continue
                val total = arr[0] + arr[1] + arr[2] + arr[3]
                val outside = total - arr[bucket]
                val qualifies = total >= 60 && (outside.toDouble() / total.toDouble()) <= 0.10
                if (qualifies) {
                    streak = if (day == prevDay + 1L) streak + 1 else 1
                    prevDay = day
                    if (streak >= 7) return true
                } else {
                    streak = 0
                    prevDay = Long.MIN_VALUE
                }
            }
        }
        return false
    }

    private val GENRE_KEYWORDS: Map<ProfileTitle, List<String>> = mapOf(
        ProfileTitle.GENRE_VPOP to listOf("v-pop", "vpop", "sơn tùng", "son tung", "soobin", "wren evans", "hieuthuhai", "hòa minzy", "erik", "đức phúc", "mono", "amee", "hoàng thùy linh", "bích phương", "jack", "nhạc trẻ"),
        ProfileTitle.GENRE_RAP to listOf("rap", "hip hop", "hiphop", "mck", "obito", "wxrdie", "low g", "b ray", "andree", "karik", "lil liem", "kiddi", "dangrangto", "eren", "hoo", "24k.right", "rhyder", "tlinh", "double2t", "freestyle", "cypher", "trap", "drill"),
        ProfileTitle.GENRE_RNB to listOf("r&b", "rnb", "soul", "vstra", "grey d", "justatee", "sza", "the weeknd", "frank ocean", "daniel caesar", "keshi", "marzuz", "tlinh", "my anh", "mỹ anh"),
        ProfileTitle.GENRE_BALLAD to listOf("ballad", "buồn", "suy", "hà anh tuấn", "quân a.p", "quan ap", "phan mạnh quỳnh", "trung quân", "hương tràm", "noo phước thịnh", "bùi anh tuấn", "khắc việt", "mr. siro", "mr siro", "trữ tình", "bolero"),
        ProfileTitle.GENRE_INDIE to listOf("indie", "acoustic", "vũ.", "thịnh suy", "ngọt", "chillies", "cá hồi hoang", "madihu", "đá số tới", "the flob", "nguyên hà", "trang", "guitar", "mộc"),
        ProfileTitle.GENRE_LOFI to listOf("lo-fi", "lofi", "chill", "study", "sleep", "beats", "ambient", "coffee", "rain", "piano chill", "nhạc không lời"),
        ProfileTitle.GENRE_EDM to listOf("edm", "remix", "vinahouse", "phonk", "alan walker", "martin garrix", "avicii", "illenium", "marshmello", "calvin harris", "david guetta", "bass boosted", "nonstop", "dj ", "house", "techno"),
        ProfileTitle.GENRE_KPOP to listOf("k-pop", "kpop", "newjeans", "aespa", "blackpink", "bts", "bigbang", "twice", "ive", "le sserafim", "jungkook", "jennie", "rosé", "rose", "g-dragon", "iu ", "exo", "seventeen", "stray kids"),
        ProfileTitle.GENRE_USUK to listOf("taylor swift", "billie eilish", "bruno mars", "ed sheeran", "ariana grande", "justin bieber", "dua lipa", "charlie puth", "shawn mendes", "coldplay", "imagine dragons", "linkin park", "adele", "lana del rey", "post malone", "drake", "eminem", "rock", "pop"),
        ProfileTitle.GENRE_JPOP to listOf("j-pop", "jpop", "yoasobi", "kenshi yonezu", "fujii kaze", "ado ", "liSa", "anime", "ost", "city pop", "radwimps", "official hige", "aimyon", "vaundy"),
    )

    fun genrePlayCounts(events: List<ListenEvent>): Map<ProfileTitle, Int> {
        val counts = HashMap<ProfileTitle, Int>()
        events.forEach { ev ->
            val hay = "${ev.title} ${ev.artist}".lowercase(java.util.Locale.ROOT)
            GENRE_KEYWORDS.forEach { (title, keys) ->
                if (keys.any { k -> hay.contains(k) }) {
                    counts[title] = (counts[title] ?: 0) + 1
                }
            }
        }
        return counts
    }

    fun unlockedTitles(
        totalListenSec: Int,
        morningSeconds: Int = 0,
        nightSeconds: Int,
        maxSingleTrackPlays: Int,
        uniqueTracks: Int,
        maxArtistPlays: Int,
        likedCount: Int,
        collectionCount: Int,
        longestStreakDays: Int = 0,
        profileLikesGiven: Int = 0,
        musicChatsSent: Int = 0,
        communityUploads: Int = 0,
        controlledWeekSlot: Boolean = false,
        genreCounts: Map<ProfileTitle, Int> = emptyMap(),
    ): Set<ProfileTitle> = buildSet {
        add(ProfileTitle.NEWBIE)
        if (totalListenSec >= 5 * 3600) add(ProfileTitle.MUSIC_LOVER)
        if (totalListenSec >= 30 * 3600) add(ProfileTitle.GRINDER)
        if (totalListenSec >= 150 * 3600) add(ProfileTitle.LEGEND)
        if (totalListenSec >= 500 * 3600) add(ProfileTitle.IMMORTAL)
        if (nightSeconds >= 5 * 3600) add(ProfileTitle.NIGHT_OWL)
        if (morningSeconds >= 5 * 3600) add(ProfileTitle.EARLY_BIRD)
        if (maxSingleTrackPlays >= 30) add(ProfileTitle.LOYAL_HEART)
        if (uniqueTracks >= 100) add(ProfileTitle.EXPLORER)
        if (maxArtistPlays >= 50) add(ProfileTitle.SUPER_FAN)
        if (likedCount >= 60 || collectionCount >= 5) add(ProfileTitle.COLLECTOR)
        if (longestStreakDays >= 14) add(ProfileTitle.STREAK_MASTER)
        if (profileLikesGiven >= 20 && musicChatsSent >= 20) add(ProfileTitle.SOCIAL_STAR)
        // 10 danh hiệu thể loại
        genreCounts.forEach { (title, plays) ->
            if (plays >= 20) add(title)
        }
        // 3 siêu danh hiệu cực khó
        if (controlledWeekSlot) add(ProfileTitle.TIME_CONTROLLER)
        if (totalListenSec >= 1000 * 3600) add(ProfileTitle.MUSIC_IS_LIFE)
        if (communityUploads >= 100) add(ProfileTitle.MUSIC_WIZARD)
    }

    fun unlockedTitlesFor(
        recap: RecapSummary,
        likedCount: Int,
        collectionCount: Int,
        events: List<ListenEvent> = emptyList(),
        economy: ProfileEconomy = ProfileEconomy(),
    ): Set<ProfileTitle> = unlockedTitles(
        totalListenSec = recap.totalSeconds,
        morningSeconds = recap.timeOfDaySeconds.getOrElse(0) { 0 },
        nightSeconds = recap.timeOfDaySeconds.getOrElse(3) { 0 },
        maxSingleTrackPlays = recap.topTracks.maxOfOrNull { it.playCount } ?: 0,
        uniqueTracks = recap.uniqueTracks,
        maxArtistPlays = recap.topArtists.maxOfOrNull { it.playCount } ?: 0,
        likedCount = likedCount,
        collectionCount = collectionCount,
        longestStreakDays = recap.longestStreakDays,
        profileLikesGiven = economy.likedProfileIds.size,
        musicChatsSent = economy.totalMusicChatsSent,
        communityUploads = economy.communityUploadCount,
        controlledWeekSlot = hasControlledTimeSlotForWeek(events),
        genreCounts = genrePlayCounts(events),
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
    val profileUpdatedAtMs: Long = 0L,
    val economy: ProfileEconomy? = null,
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
    val profileUpdatedAtMs: Long = 0L,
    val economy: ProfileEconomy = ProfileEconomy(),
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
