package com.tecymisut.player.model

import androidx.compose.runtime.Immutable

enum class TrackSource {
    YOUTUBE,
    LOCAL,
    COMMUNITY,
}

enum class SearchScope(
    val label: String,
    val labelEn: String = label,
    val desc: String = "",
    val descEn: String = desc,
) {
    ALL(
        label = "Tất cả",
        labelEn = "All",
        desc = "Gộp cả YouTube Music & YouTube thường",
        descEn = "Combine both YouTube Music & YouTube",
    ),
    YT_MUSIC(
        label = "YT Music",
        labelEn = "YT Music",
        desc = "Chỉ lấy luồng nhạc chuẩn từ YouTube Music",
        descEn = "YouTube Music stream only",
    ),
    YOUTUBE(
        label = "YouTube",
        labelEn = "YouTube",
        desc = "Chỉ lấy luồng video từ YouTube (MV, remix, cover, slowed)",
        descEn = "YouTube video stream only (MV, remix, cover, slowed)",
    );
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc
}

enum class UiStyle(val label: String, val desc: String, val labelEn: String = label, val descEn: String = desc) {
    DEFAULT("Tối giản", "Nền đen trung tính gọn gàng, tập trung nghe nhạc", "Minimal", "Clean neutral dark layout focused on music"),
    CLASSIC("Giao diện cũ", "Banner Hero ảnh mờ, màu nhấn xanh & thẻ Bento", "Classic", "Blurred hero banner, green accent & bento cards"),
    LIQUID_GLASS("Liquid Glass", "Kính mờ nhẹ nhàng, viền bắt sáng & nền loang màu", "Liquid Glass", "Lightweight frosted glass, subtle highlights & ambient glow"),
    LIQUID_GLASS_26(
        label = "Liquid Glass 26",
        desc = "Kính lỏng đơn sắc & giọt nước SDF tách/hợp mượt như nước thật",
        labelEn = "Liquid Glass 26",
        descEn = "Monochrome crystal glass & real SDF water-drop metaball physics",
    ),
    MOTION_PRO(
        label = "Motion Pro",
        desc = "Nền Fluid Mesh chuyển động theo màu bài hát, kính mờ Haze & thanh tua lượn sóng",
        labelEn = "Motion Pro",
        descEn = "Animated Fluid Mesh aura, Haze frosted glass & expressive wavy seekbar",
    ),
    TRANSLUCENT_GLASS(
        label = "Kính Xuyên Thấu",
        desc = "Kéo trình phát lên nhìn xuyên ra màn hình ngoài làm mờ kính, thanh dock đơn sắc",
        labelEn = "Translucent Glass",
        descEn = "See-through frosted player sheet that live-blurs the screen behind it",
    );
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc
    fun isAnyGlass(): Boolean = this == LIQUID_GLASS || this == LIQUID_GLASS_26 || this == MOTION_PRO || this == TRANSLUCENT_GLASS
    fun isLiquid26(): Boolean = this == LIQUID_GLASS_26
    fun isMotionPro(): Boolean = this == MOTION_PRO
    fun isTranslucentGlass(): Boolean = this == TRANSLUCENT_GLASS
}

enum class AppLanguage(val label: String) {
    VI("Tiếng Việt"),
    EN("English"),
}

enum class ClockStyle(val label: String, val labelEn: String = label) {
    DIGITAL("Đồng hồ số", "Digital clock"),
    ANALOG("Đồng hồ tròn", "Analog clock");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class NavBarStyle(val label: String, val labelEn: String = label) {
    LIQUID_3_1("Liquid 3+1", "Liquid 3+1"),
    CLASSIC("Thanh cũ (5 mục)", "Classic (5 tabs)");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class MusicPlatform(val label: String) {
    YOUTUBE_MUSIC("YouTube Music"),
    SPOTIFY("Spotify"),
    SOUNDCLOUD("SoundCloud"),
    TIDAL("Tidal"),
}

enum class CommunityKind(val key: String, val label: String, val labelEn: String = label) {
    SONG("song", "Nhạc cộng đồng", "Community Music"),
    BEAT("beat", "Kho Beat", "Beat Store");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class NotifArtStyle(val label: String, val labelEn: String = label) {
    NORMAL("Ảnh bìa bình thường", "Standard cover"),
    VINYL_DISC("Đĩa nhạc xoay", "Spinning vinyl disc");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class LandscapePlayerStyle(val label: String, val labelEn: String = label) {
    STANDARD("Đầy đủ nút", "Full controls"),
    MINIMAL_ZEN("Chỉ Đĩa & Lyrics", "Vinyl & Lyrics only");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class LyricsStyle(val label: String, val labelEn: String = label) {
    CLASSIC("Từng chữ", "Word Sweep"),
    FULL_LINE("Cả dòng", "Full Line"),
    CODING("Coding IDE", "Coding IDE");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

val LYRICS_COLOR_PALETTE: List<Pair<Long, String>> = listOf(
    0xFFFFFFFFL to "Trắng",
    0xFF4ADE80L to "Xanh ngọc",
    0xFF38BDF8L to "Xanh băng",
    0xFFFACC15L to "Vàng ấm",
    0xFFFB7185L to "Hồng đào",
    0xFFC084FCL to "Tím cực quang",
    0xFFFB923CL to "Cam hoàng hôn",
    0xFF2DD4BFL to "Ngọc lam",
    0xFFA3E635L to "Chanh neon",
    0xFFFDE68AL to "Kem ấm",
)

enum class StreamSourceMode(
    val label: String,
    val desc: String,
    val labelEn: String = label,
    val descEn: String = desc,
    val shortBadge: String,
) {
    AUTO_FASTEST(
        label = "Tự động · Ping thấp nhất",
        desc = "Tự đo ping CDN & chọn luồng chất lượng cao phản hồi nhanh nhất",
        labelEn = "Auto · Lowest Ping",
        descEn = "Benchmarks CDN ping and picks the fastest high-quality audio stream",
        shortBadge = "AUTO",
    ),
    OPUS_HQ(
        label = "Opus 160k · Hi-Res",
        desc = "Luồng âm thanh thuần WebM Opus 48kHz (chi tiết cao, nhẹ băng thông)",
        labelEn = "Opus 160k · Hi-Res",
        descEn = "Audio-only WebM Opus 48kHz (crisp detail, low bandwidth)",
        shortBadge = "OPUS",
    ),
    AAC_STUDIO(
        label = "AAC Studio · M4A",
        desc = "Luồng âm thanh thuần AAC 128–256kbps (chuẩn tai nghe Bluetooth)",
        labelEn = "AAC Studio · M4A",
        descEn = "Audio-only AAC 128–256kbps (ideal for Bluetooth AAC)",
        shortBadge = "AAC+",
    ),
    ANDROID_DIRECT(
        label = "Direct · Siêu tốc",
        desc = "Kết nối trực tiếp độ trễ cực thấp (~200ms), chuyển bài tức thì",
        labelEn = "Direct · Ultra Fast",
        descEn = "Ultra-low latency direct handshake for instant track switching",
        shortBadge = "FAST",
    ),
    HLS_ADAPTIVE(
        label = "HLS Adaptive · Ổn định",
        desc = "Phân mảnh tự thích ứng tốc độ mạng, chống khựng trên 4G yếu",
        labelEn = "HLS Adaptive · Stable",
        descEn = "Adaptive segmented stream built for unstable mobile networks",
        shortBadge = "HLS",
    );
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc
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
    // --- 25 Màu nền Thẻ mở rộng OLED ---
    "Băng Sơn Lam" to 0xFF0E2A3B,
    "Tím Neon Mèo" to 0xFF2B143D,
    "Đỏ Sơn Mài" to 0xFF3A1219,
    "Hoàng Hôn Sen" to 0xFF3A1E2B,
    "Xanh Cánh Bướm" to 0xFF132F36,
    "Đen Phòng Thu" to 0xFF1A1B24,
    "Huyết Hồng Cổ" to 0xFF36101B,
    "Đồng Cổ Điển" to 0xFF332314,
    "Lam Hồ Cẩm Lý" to 0xFF0E2B33,
    "Vũ Trụ Thẳm" to 0xFF0E1530,
    "Rừng Ngọc Bích" to 0xFF0F2D1E,
    "Vàng Chiến Thần" to 0xFF362B12,
    "Hoàng Hôn Synth" to 0xFF2D1236,
    "Lapis Hoàng Gia" to 0xFF132240,
    "Tím Arcade" to 0xFF1F163B,
    "Bạch Ngọc Trời" to 0xFF1A2838,
    "Xanh Phản Ứng" to 0xFF142E14,
    "Huyền Bí Tarot" to 0xFF201536,
    "San Hô Ngọc" to 0xFF113038,
    "Nham Thạch Đen" to 0xFF331510,
    "Hồng Soda Dâu" to 0xFF3D1628,
    "Chàm Nhẫn Giả" to 0xFF15172B,
    "Thạch Anh Tím" to 0xFF2B1640,
    "Titan Xanh Thép" to 0xFF122136,
    "Hắc Kim Nhật Thực" to 0xFF1C1712,
)

fun cardPaletteLabel(viName: String, lang: AppLanguage): String {
    if (lang != AppLanguage.EN) return viName
    return when (viName) {
        "Ngọc lục bảo" -> "Emerald Jade"
        "Đêm xanh" -> "Midnight Blue"
        "Tím khói" -> "Smoky Violet"
        "Đỏ rượu" -> "Crimson Wine"
        "Xanh biển" -> "Ocean Deep"
        "Hổ phách" -> "Warm Amber"
        "Hồng trầm" -> "Velvet Rose"
        "Đen tuyền" -> "Obsidian Black"
        "Băng Sơn Lam" -> "Glacier Slate"
        "Tím Neon Mèo" -> "Neko Neon Plum"
        "Đỏ Sơn Mài" -> "Ronin Lacquer"
        "Hoàng Hôn Sen" -> "Lotus Dusk"
        "Xanh Cánh Bướm" -> "Morpho Teal"
        "Đen Phòng Thu" -> "Studio Charcoal"
        "Huyết Hồng Cổ" -> "Vampire Velvet"
        "Đồng Cổ Điển" -> "Steampunk Bronze"
        "Lam Hồ Cẩm Lý" -> "Koi Pond Jade"
        "Vũ Trụ Thẳm" -> "Deep Space Indigo"
        "Rừng Ngọc Bích" -> "Sylvan Moss"
        "Vàng Chiến Thần" -> "Valhalla Gold"
        "Hoàng Hôn Synth" -> "Synthwave Violet"
        "Lapis Hoàng Gia" -> "Royal Lapis"
        "Tím Arcade" -> "Arcade Indigo"
        "Bạch Ngọc Trời" -> "Celestial Slate"
        "Xanh Phản Ứng" -> "Reactor Acid"
        "Huyền Bí Tarot" -> "Arcane Velvet"
        "San Hô Ngọc" -> "Siren Coral Teal"
        "Nham Thạch Đen" -> "Basalt Magma"
        "Hồng Soda Dâu" -> "Berry Fizz Pink"
        "Chàm Nhẫn Giả" -> "Shinobi Indigo"
        "Thạch Anh Tím" -> "Amethyst Geode"
        "Titan Xanh Thép" -> "Mecha Titanium"
        "Hắc Kim Nhật Thực" -> "Eclipse Obsidian Gold"
        else -> viName
    }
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

enum class LeaderboardTab(val label: String, val labelEn: String = label) {
    MONTH("Tháng này", "This Month"),
    ALL("Tất cả", "All Time"),
    FRIENDS("Bạn bè", "Friends");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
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
    val monthPlays: Int = 0,
    val topArtist: String? = null,
    val avatarFrame: AvatarFrame = AvatarFrame.NONE,
    val nameEffect: NameEffect = NameEffect.DEFAULT,
    val nameFont: NameFont = NameFont.DEFAULT,
    val profileCardEffect: ProfileCardEffect = ProfileCardEffect.NONE,
    val titleId: String? = null,
    val cardColorHex: Long = 0xFF142E27,
    val nowPlaying: NowPlayingStatus? = null,
)

@Immutable
data class NowPlayingStatus(
    val trackId: String,
    val title: String,
    val artist: String,
    val thumbUrl: String? = null,
    val isPlaying: Boolean = false,
    val updatedAtMs: Long = 0L,
) {
    /** Trạng thái nghe trực tiếp còn hiệu lực trong vòng 8 phút kể từ lần cập nhật gần nhất. */
    fun isLive(nowMs: Long = System.currentTimeMillis()): Boolean =
        isPlaying && title.isNotBlank() && updatedAtMs > 0L && (nowMs - updatedAtMs) in 0L..(8 * 60_000L)
}

enum class CosmeticRarity(val label: String, val labelEn: String, val colorHex: Long) {
    BASIC("Cơ bản", "Basic", 0xFF94A3B8),
    UNCOMMON("Phổ Thông", "Uncommon", 0xFF34D399),
    RARE("Hiếm", "Rare", 0xFF38BDF8),
    EPIC("Sử Thi", "Epic", 0xFFC084FC),
    LEGENDARY("Huyền Thoại", "Legendary", 0xFFFFB300),
    MYTHIC("Thần Thoại", "Mythic", 0xFFFF4D6D),
    SUPREME("Tối Thượng", "Supreme", 0xFFFFE57F);
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class AvatarFrame(
    val label: String,
    val labelEn: String,
    val unlockHint: String,
    val unlockHintEn: String,
    val minListenMin: Int,
    val colors: List<Long>,
    val animated: Boolean = false,
    val gemPrice: Int = 0, // > 0 => bán trong Cửa hàng Gem
    val rewardTitleId: String? = null, // != null => tặng riêng khi nhận danh hiệu
    val rarity: CosmeticRarity = CosmeticRarity.BASIC,
    val desc: String = "",
    val descEn: String = "",
    val comboId: String? = null,
    val isSecret: Boolean = false,
    val lottieAsset: String? = null,
    val isPeak: Boolean = false,
    val isLimit: Boolean = false,
    val eventOnly: Boolean = false,
    val seasonTag: String? = null,
) {
    // --- 7 khung cũ (giữ nguyên) ---
    NONE("Mặc định", "Default", "Miễn phí", "Free", 0, listOf(0x33FFFFFF), false, rarity = CosmeticRarity.BASIC, desc = "Viền tối giản tinh gọn", descEn = "Clean minimalist border"),
    EMERALD_NEON("Lục bảo Neon", "Emerald Neon", "Miễn phí", "Free", 0, listOf(0xFF1ED760, 0xFF00E5FF), false, rarity = CosmeticRarity.BASIC, desc = "Viền neon xanh lục bảo đặc trưng", descEn = "Signature glowing emerald neon ring"),
    SAKURA_GLOW("Anh đào", "Sakura Glow", "Miễn phí", "Free", 0, listOf(0xFFFF6B9D, 0xFFFFB6C1), false, rarity = CosmeticRarity.BASIC, desc = "Sắc hồng anh đào cùng cánh hoa nhẹ", descEn = "Soft cherry blossom pink rim with petals"),
    CYBER_PULSE("Sóng Cyber", "Cyber Pulse", "Nghe 30 phút", "Listen 30 mins", 30, listOf(0xFF9B5DE5, 0xFF00F5D4, 0xFF7B2CBF), true, rarity = CosmeticRarity.RARE, desc = "Cung HUD công nghệ xoay mượt", descEn = "Smooth orbiting futuristic HUD arcs"),
    GOLD_ROYAL("Hoàng Kim", "Royal Gold", "Nghe 3 giờ hoặc Danh hiệu Huyền Thoại", "Listen 3h or Listener Legend title", 180, listOf(0xFFFFD54F, 0xFFFF8F00, 0xFFFFF59D), true, rarity = CosmeticRarity.EPIC, desc = "Vương miện hoàng kim rực rỡ", descEn = "Radiant royal golden crown & stars"),
    ETERNAL_FLAME("Lửa Bất Diệt", "Eternal Flame", "Nghe 10 giờ", "Listen 10 hours", 600, listOf(0xFFFF3D00, 0xFFFFAB00, 0xFFFF1744), true, rarity = CosmeticRarity.EPIC, desc = "Vòng lửa rực cháy kèm tia than hồng", descEn = "Blazing fire halo with orbiting embers"),
    RAINBOW_HALO("Hào Quang 7 Sắc", "Rainbow Halo", "Nghe 25 giờ hoặc Danh hiệu Bất Tử", "Listen 25h or Immortal Master title", 1500, listOf(0xFFFF4D6D, 0xFFFFC300, 0xFF1ED760, 0xFF00BBF9, 0xFF9B5DE5), true, rarity = CosmeticRarity.LEGENDARY, desc = "Hào quang cầu vồng lấp lánh", descEn = "Sparkling prismatic rainbow halo"),

    // --- 6 khung Cửa hàng Gem ---
    MOONLIGHT_CLOUD(
        label = "Mây Trăng Bạc", labelEn = "Silver Moonlight",
        unlockHint = "Mua bằng 950 Gem", unlockHintEn = "Buy for 950 Gems",
        minListenMin = 0, colors = listOf(0xFFF8FAFC, 0xFFC4B5FD, 0xFF93C5FD),
        animated = true, gemPrice = 950, rarity = CosmeticRarity.RARE,
        desc = "Vòng ánh trăng bạc bồng bềnh giữa mây trắng & sao lấp lánh",
        descEn = "Floating silver crescent moon amidst soft clouds & twinkling stars",
    ),
    HELLFIRE_VORTEX(
        label = "Hỏa Ngục Tím", labelEn = "Hellfire Vortex",
        unlockHint = "Mua bằng 1.150 Gem", unlockHintEn = "Buy for 1,150 Gems",
        minListenMin = 0, colors = listOf(0xFFFF2E93, 0xFFA855F7, 0xFFFFD1E8),
        animated = true, gemPrice = 1150, rarity = CosmeticRarity.RARE,
        desc = "Xoáy lửa plasma tím hồng rực cháy cuộn quanh ảnh đại diện",
        descEn = "Swirling magenta-violet plasma fire vortex with flying sparks",
    ),
    SHARK_FANG(
        label = "Hàm Cá Mập", labelEn = "Apex Shark Fang",
        unlockHint = "Mua bằng 1.550 Gem", unlockHintEn = "Buy for 1,550 Gems",
        minListenMin = 0, colors = listOf(0xFFF8FAFC, 0xFF1E293B, 0xFFFF3B5C),
        animated = true, gemPrice = 1550, rarity = CosmeticRarity.EPIC,
        desc = "Hàm răng cá mập trắng đen sắc lẹm cùng tia ánh đỏ cực ngầu",
        descEn = "Razor metallic shark jaws with pulsing crimson ruby hinges",
    ),
    FROST_KITSUNE(
        label = "Hồ Ly Băng Kiếm", labelEn = "Frost Kitsune",
        unlockHint = "Mua bằng 2.100 Gem", unlockHintEn = "Buy for 2,100 Gems",
        minListenMin = 0, colors = listOf(0xFF38F9FF, 0xFF0EA5E9, 0xFFE2E8F0),
        animated = true, gemPrice = 2100, rarity = CosmeticRarity.EPIC,
        desc = "Ngọn hồ hỏa băng lam uốn lượn kết hợp kiếm khí bạc sắc bén",
        descEn = "Ethereal ice-blue kitsune spirit flames & drifting frost crystals",
    ),
    INK_ECLIPSE(
        label = "Nhật Thực Thủy Mặc", labelEn = "Ink Eclipse",
        unlockHint = "Mua bằng 2.450 Gem", unlockHintEn = "Buy for 2,450 Gems",
        minListenMin = 0, colors = listOf(0xFFFFFFFF, 0xFF0F172A, 0xFF67E8F9),
        animated = true, gemPrice = 2450, rarity = CosmeticRarity.LEGENDARY,
        desc = "Vòng xoáy mực thủy mặc đen trắng tương phản mạnh cùng ánh nhật thực",
        descEn = "High-contrast monochrome ink vortex glowing with eclipse corona",
    ),
    HADES_FLAME(
        label = "Lửa Minh Giới", labelEn = "Hades Soulfire",
        unlockHint = "Mua bằng 2.850 Gem", unlockHintEn = "Buy for 2,850 Gems",
        minListenMin = 0, colors = listOf(0xFF22D3EE, 0xFF0284C7, 0xFF99F6E4),
        animated = true, gemPrice = 2850, rarity = CosmeticRarity.LEGENDARY,
        desc = "3 đầu lâu hắc diện thạch mắt phát sáng cùng ngọn u hỏa xanh lam",
        descEn = "Obsidian skulls with glowing eyes wreathed in rising cyan soulfire",
    ),

    // --- 3 KHUNG ĐI THEO 3 BỘ COMBO (Khung + Hiệu ứng thẻ + Hiệu ứng tên) ---
    SAKURA_SHRINE(
        label = "Cổng Đền Anh Đào", labelEn = "Sakura Shrine",
        unlockHint = "Mua bằng 1.850 Gem hoặc Combo Anh Đào", unlockHintEn = "Buy for 1,850 Gems or Sakura Bundle",
        minListenMin = 0, colors = listOf(0xFFFF85B3, 0xFFE11D48, 0xFFFFD54F),
        animated = true, gemPrice = 1850, rarity = CosmeticRarity.EPIC,
        desc = "Cổng Torii son vàng cùng chùm hoa anh đào nở rộ & cánh hoa bay",
        descEn = "Crimson-gold Torii shrine crowned with blooming luminous sakura",
        comboId = "sakura_empress",
    ),
    THUNDER_GOD(
        label = "Lôi Thần Giáng Thế", labelEn = "Thunder Overlord",
        unlockHint = "Mua bằng 2.300 Gem hoặc Combo Lôi Thần", unlockHintEn = "Buy for 2,300 Gems or Thunder Bundle",
        minListenMin = 0, colors = listOf(0xFF38F9FF, 0xFFFFD54F, 0xFF1E293B),
        animated = true, gemPrice = 2300, rarity = CosmeticRarity.LEGENDARY,
        desc = "Cánh chiến thần hắc kim mạ vàng kèm tia sét lam-vàng nổ lách tách",
        descEn = "Obsidian-gold winged armor crackling with cyan & golden lightning",
        comboId = "thunder_overlord",
    ),
    ABYSSAL_DEMON(
        label = "Hắc Long Địa Ngục", labelEn = "Abyssal Demon",
        unlockHint = "Mua bằng 2.700 Gem hoặc Combo Hắc Long", unlockHintEn = "Buy for 2,700 Gems or Abyssal Bundle",
        minListenMin = 0, colors = listOf(0xFFFF3D00, 0xFFFFB300, 0xFF7F1D1D),
        animated = true, gemPrice = 2700, rarity = CosmeticRarity.LEGENDARY,
        desc = "Sừng ma vương hắc diện thạch, đầu lâu dung nham & ngọn lửa đỏ rực",
        descEn = "Obsidian demon horns & molten lava skulls blazing with hellfire",
        comboId = "abyssal_inferno",
    ),

    // --- 3 khung Thần Thoại độc quyền tặng kèm 3 siêu danh hiệu ---
    CHRONO_MASTER(
        label = "Vòng Thời Gian", labelEn = "Chrono Astrolabe",
        unlockHint = "Quà danh hiệu Kẻ Kiểm Soát Thời Gian", unlockHintEn = "Reward: Time Controller title",
        minListenMin = 0, colors = listOf(0xFFFFD54F, 0xFF38BDF8, 0xFFFEF08A),
        animated = true, rewardTitleId = "time_controller", rarity = CosmeticRarity.MYTHIC,
        desc = "Vòng đồng hồ thiên văn xoay đều với kim giờ vàng & chòm sao",
        descEn = "Golden astronomical clockwork halo with glowing hourglass & stars",
    ),
    SOUL_SYMPHONY(
        label = "Thiên Hà Thanh Âm", labelEn = "Soul Symphony",
        unlockHint = "Quà danh hiệu Nhạc Là Mạng Sống (1.000g)", unlockHintEn = "Reward: Music Is Life (1,000h)",
        minListenMin = 0, colors = listOf(0xFF1ED760, 0xFFFFD54F, 0xFFFF4D6D, 0xFF38BDF8),
        animated = true, rewardTitleId = "music_is_life", rarity = CosmeticRarity.MYTHIC,
        desc = "Sóng âm thiên hà đa tầng phát sáng dành riêng cho tín đồ 1.000 giờ",
        descEn = "Prismatic cosmic nebula with 16 pulsing equalizer rays for 1,000h legends",
    ),
    ARCANE_MAESTRO(
        label = "Ấn Phù Thủy Âm Nhạc", labelEn = "Arcane Maestro",
        unlockHint = "Quà danh hiệu Phù Thủy Âm Nhạc (100 bài)", unlockHintEn = "Reward: Music Wizard (100 uploads)",
        minListenMin = 0, colors = listOf(0xFFC084FC, 0xFFFFD54F, 0xFF38F9FF),
        animated = true, rewardTitleId = "music_wizard", rarity = CosmeticRarity.MYTHIC,
        desc = "Pháp trận cổ ngữ xoay kép dành riêng cho bậc thầy sáng tạo 100 tác phẩm",
        descEn = "Dual rotating arcane rune seal exclusively for 100-upload creators",
    ),

    // --- 7 KHUNG ĐỘC QUYỀN CHO 10 DANH HIỆU MỚI ---
    PHANTOM_REAPER(
        label = "Lưỡi Hái Bóng Đêm", labelEn = "Phantom Reaper",
        unlockHint = "Quà danh hiệu Bóng Ma Nửa Đêm", unlockHintEn = "Reward: Midnight Phantom title",
        minListenMin = 0, colors = listOf(0xFFA855F7, 0xFF38F9FF, 0xFF3B0764),
        animated = true, rewardTitleId = "midnight_phantom", rarity = CosmeticRarity.EPIC,
        desc = "Song lưỡi hái bạc ánh tím cùng u hồn lửa ma mị giữa màn đêm",
        descEn = "Twin spectral silver scythes & glowing amethyst soulfire skulls",
    ),
    SOLAR_PHOENIX(
        label = "Phượng Hoàng Thái Dương", labelEn = "Solar Phoenix",
        unlockHint = "Quà danh hiệu Hoàng Đế Bình Minh", unlockHintEn = "Reward: Solar Emperor title",
        minListenMin = 0, colors = listOf(0xFFFFD54F, 0xFFFF6D00, 0xFFFFF59D),
        animated = true, rewardTitleId = "solar_emperor", rarity = CosmeticRarity.EPIC,
        desc = "Đôi cánh phượng hoàng rực lửa vàng kim & vầng hào quang mặt trời",
        descEn = "Blazing golden phoenix feathers crowned with radiant sun flares",
    ),
    CRYSTAL_PRISM(
        label = "Lăng Kính Vĩnh Cửu", labelEn = "Eternal Prism",
        unlockHint = "Quà danh hiệu Vòng Lặp Vô Tận", unlockHintEn = "Reward: Infinite Loop title",
        minListenMin = 0, colors = listOf(0xFF38F9FF, 0xFFE879F9, 0xFFFFFFFF),
        animated = true, rewardTitleId = "infinite_loop", rarity = CosmeticRarity.EPIC,
        desc = "Tinh thể kim cương đa diện tán sắc ánh sáng cầu vồng lấp lánh",
        descEn = "Faceted holographic diamond shards refracting cyan-pink starlight",
    ),
    COSMIC_NEBULA(
        label = "Tinh Vân Vô Cực", labelEn = "Cosmic Nebula",
        unlockHint = "Quà danh hiệu Chinh Phục Đa Vũ Trụ", unlockHintEn = "Reward: Multiverse Explorer title",
        minListenMin = 0, colors = listOf(0xFFC084FC, 0xFF38BDF8, 0xFFFFD54F),
        animated = true, rewardTitleId = "grand_explorer", rarity = CosmeticRarity.LEGENDARY,
        desc = "Vành đai quỹ đạo hành tinh xoay quanh đám mây tinh vân sâu thẳm",
        descEn = "Golden planetary orbit sweeping across a deep-space galaxy nebula",
    ),
    ROYAL_DRAGON(
        label = "Long Vương Hoàng Kim", labelEn = "Golden Dragon",
        unlockHint = "Quà danh hiệu Tín Đồ Huyền Thoại", unlockHintEn = "Reward: Devoted Legend title",
        minListenMin = 0, colors = listOf(0xFF1ED760, 0xFFFFD54F, 0xFF065F46),
        animated = true, rewardTitleId = "devoted_stan", rarity = CosmeticRarity.LEGENDARY,
        desc = "Giáp cánh long vương ngọc bích viền vàng cùng châu báu đế vương",
        descEn = "Imperial emerald-and-gold armored dragon wings with jade crest gems",
    ),
    BLOOD_MOON(
        label = "Huyết Nguyệt Ma Giới", labelEn = "Crimson Blood Moon",
        unlockHint = "Quà danh hiệu Ý Chí Thép 30 Ngày", unlockHintEn = "Reward: 30-Day Iron Streak title",
        minListenMin = 0, colors = listOf(0xFFFF1744, 0xFF881337, 0xFFFF8A80),
        animated = true, rewardTitleId = "iron_streak", rarity = CosmeticRarity.LEGENDARY,
        desc = "Vầng trăng máu đỏ thẫm quấn quanh dây gai thép sắc lạnh huyền bí",
        descEn = "Scarlet blood-moon crescent bound in dark gothic iron thorn vines",
    ),
    CYBER_MECHA(
        label = "Giáp Cơ Khí Neon", labelEn = "Neon Mecha",
        unlockHint = "Quà danh hiệu Kiến Trúc Sư Giai Điệu", unlockHintEn = "Reward: Melody Architect title",
        minListenMin = 0, colors = listOf(0xFF00F5D4, 0xFFFF30A8, 0xFF1E293B),
        animated = true, rewardTitleId = "beat_architect", rarity = CosmeticRarity.LEGENDARY,
        desc = "Khung giáp titan công nghệ cao với đèn LED cyan-magenta chớp nhịp",
        descEn = "Hard-surface titanium mecha armor lit with pulsing cyan-magenta LEDs",
    ),

    // --- KHUNG TỐI THƯỢNG BÍ ẨN (10.000 GIỜ NGHE NHẠC) ---
    ETERNAL_SOVEREIGN(
        label = "Vĩnh Hằng Thanh Âm", labelEn = "Eternal Sovereign",
        unlockHint = "Bí ẩn tối thượng · Chỉ hé lộ ở mốc 10.000 giờ nghe nhạc", unlockHintEn = "Supreme mystery · Unveiled only at 10,000 listening hours",
        minListenMin = 0, colors = listOf(0xFFFFE57F, 0xFFC084FC, 0xFF67E8F9, 0xFFFFFFFF),
        animated = true, rewardTitleId = "eternal_sovereign", rarity = CosmeticRarity.SUPREME,
        desc = "Đôi cánh thiên thần vỗ nhịp lồi ngoài khung, vòng hào quang xoay trên vương miện, sấm sét & hiệu ứng Flex tối thượng khi mở hồ sơ",
        descEn = "Oversized flapping seraph wings, spinning angel halo above the crown, crackling lightning & Supreme Profile Flex entrance",
        isSecret = true,
    ),

    // --- 25 KHUNG AVT AAA VFX MỞ RỘNG (BẢN NÂNG CẤP 3D PBR + VOLUMETRIC VFX) ---
    FROST_WYRM(
        label = "Băng Long Bắc Cực", labelEn = "Arctic Frost Wyrm",
        unlockHint = "Mua bằng 1.850 Gem", unlockHintEn = "Buy for 1,850 Gems",
        minListenMin = 0, colors = listOf(0xFF7DD3FC, 0xFFE0F2FE, 0xFF0284C7),
        animated = true, gemPrice = 1850, rarity = CosmeticRarity.EPIC,
        desc = "Cặp sừng băng long sắc bén, vảy pha lê lam & lõi ngọc băng phát sáng",
        descEn = "Twin glacier wyrm horns, frost-crystal scales & glowing sapphire core",
    ),
    NEON_NEKO(
        label = "Mèo Cyber Tai Đèn", labelEn = "Cyber Neon Neko",
        unlockHint = "Mua bằng 1.350 Gem", unlockHintEn = "Buy for 1,350 Gems",
        minListenMin = 0, colors = listOf(0xFFFF4DCA, 0xFF00F5D4, 0xFFC084FC),
        animated = true, gemPrice = 1350, rarity = CosmeticRarity.RARE,
        desc = "Cặp tai mèo LED phát sáng, râu neon 2 bên & chuông cổ vàng kim cực đáng yêu",
        descEn = "Glowing LED cyber cat ears, neon whiskers & golden collar bell",
    ),
    RONIN_BLADE(
        label = "Kiếm Sĩ Lãng Khách", labelEn = "Crimson Ronin",
        unlockHint = "Mua bằng 1.950 Gem", unlockHintEn = "Buy for 1,950 Gems",
        minListenMin = 0, colors = listOf(0xFFFF2E4C, 0xFFE2E8F0, 0xFFFFB300),
        animated = true, gemPrice = 1950, rarity = CosmeticRarity.EPIC,
        desc = "Song kiếm katana bắt chéo đỉnh khung, giáp sơn mài đỏ-đen & tua lụa đỏ",
        descEn = "Crossed katana blades, obsidian-crimson lacquer armor & silk tassels",
    ),
    LOTUS_LANTERN(
        label = "Đèn Hoa Đăng Sen", labelEn = "Midnight Lotus Lantern",
        unlockHint = "Mua bằng 1.750 Gem", unlockHintEn = "Buy for 1,750 Gems",
        minListenMin = 0, colors = listOf(0xFFFFB74D, 0xFFFF85B3, 0xFFFFE082),
        animated = true, gemPrice = 1750, rarity = CosmeticRarity.EPIC,
        desc = "Cánh hoa sen hồng phát sáng ôm viền cùng cặp đèn lồng vàng thả ước hai bên",
        descEn = "Luminous lotus petals embracing the rim with twin golden hanging lanterns",
    ),
    BUTTERFLY_FAIRY(
        label = "Tiên Bướm Pha Lê", labelEn = "Crystal Monarch",
        unlockHint = "Mua bằng 2.350 Gem", unlockHintEn = "Buy for 2,350 Gems",
        minListenMin = 0, colors = listOf(0xFF38F9FF, 0xFFC084FC, 0xFFFF85B3),
        animated = true, gemPrice = 2350, rarity = CosmeticRarity.LEGENDARY,
        desc = "Đôi cánh bướm pha lê ngũ sắc trong suốt vươn rộng 2 bên kèm giọt sương ngọc",
        descEn = "Iridescent crystal butterfly wings blooming outwards with dewdrop gems",
    ),
    VINYL_DJ(
        label = "Đĩa Than Hoàng Kim", labelEn = "Golden Vinyl DJ",
        unlockHint = "Mua bằng 1.300 Gem", unlockHintEn = "Buy for 1,300 Gems",
        minListenMin = 0, colors = listOf(0xFFFFD54F, 0xFF1ED760, 0xFF38BDF8),
        animated = true, gemPrice = 1300, rarity = CosmeticRarity.RARE,
        desc = "Vành đĩa than có rãnh sáng bóng, tai nghe phòng thu đỉnh khung & kim đĩa vàng",
        descEn = "Grooved glossy vinyl record rim, studio headphones arch & gold stylus",
    ),
    VAMPIRE_ROSE(
        label = "Hồng Gai Ma Cà Rồng", labelEn = "Crimson Vampire Rose",
        unlockHint = "Mua bằng 2.050 Gem", unlockHintEn = "Buy for 2,050 Gems",
        minListenMin = 0, colors = listOf(0xFFFF1744, 0xFF881337, 0xFFFDA4AF),
        animated = true, gemPrice = 2050, rarity = CosmeticRarity.EPIC,
        desc = "Đôi cánh dơi gothic đen bóng, dây gai thép cuốn quanh & 3 bông hồng đỏ rực",
        descEn = "Gothic obsidian bat wings, thorny iron vines & glowing blood-ruby roses",
    ),
    STEAMPUNK_GEAR(
        label = "Bánh Răng Hơi Nước", labelEn = "Brass Steampunk",
        unlockHint = "Mua bằng 1.500 Gem", unlockHintEn = "Buy for 1,500 Gems",
        minListenMin = 0, colors = listOf(0xFFD97706, 0xFFFDE68A, 0xFF78350F),
        animated = true, gemPrice = 1500, rarity = CosmeticRarity.RARE,
        desc = "Cụm bánh răng đồng thau cổ điển, đinh tán cơ khí & ống thủy tinh hổ phách",
        descEn = "Interlocking antique brass cogs, copper rivets & glowing amber gauge",
    ),
    OCEAN_KOI(
        label = "Song Ngư Cẩm Lý", labelEn = "Twin Celestial Koi",
        unlockHint = "Mua bằng 2.400 Gem", unlockHintEn = "Buy for 2,400 Gems",
        minListenMin = 0, colors = listOf(0xFFFF6D00, 0xFFF8FAFC, 0xFF22D3EE),
        animated = true, gemPrice = 2400, rarity = CosmeticRarity.LEGENDARY,
        desc = "Cặp cá chép Koi cam-trắng uốn lượn âm dương quanh vòng nước ngọc bích",
        descEn = "Yin-yang twin orange & pearl koi arching around a jade-water rim",
    ),
    GALAXY_ASTRO(
        label = "Phi Hành Gia Ngân Hà", labelEn = "Orbital Astronaut",
        unlockHint = "Mua bằng 1.900 Gem", unlockHintEn = "Buy for 1,900 Gems",
        minListenMin = 0, colors = listOf(0xFF60A5FA, 0xFFC084FC, 0xFFFDE047),
        animated = true, gemPrice = 1900, rarity = CosmeticRarity.EPIC,
        desc = "Vành kính mũ phi hành gia trắng titan, sao Thổ có vành đai & dải ngân hà",
        descEn = "Titanium spacesuit visor bezel, ringed Saturn planet & starlight orbit",
    ),
    EMERALD_ELF(
        label = "Rừng Ngọc Tiên Tộc", labelEn = "Sylvan Emerald Elf",
        unlockHint = "Mua bằng 1.450 Gem", unlockHintEn = "Buy for 1,450 Gems",
        minListenMin = 0, colors = listOf(0xFF10B981, 0xFF6EE7B7, 0xFFFDE68A),
        animated = true, gemPrice = 1450, rarity = CosmeticRarity.RARE,
        desc = "Cành cây bạc cổ đại đan vòng, lá ngọc lục bảo phát sáng & vương miện tiên tộc",
        descEn = "Woven ancient silver branches, glowing emerald leaves & elven tiara",
    ),
    VALKYRIE_WING(
        label = "Chiến Thần Valkyrie", labelEn = "Golden Valkyrie",
        unlockHint = "Mua bằng 2.550 Gem", unlockHintEn = "Buy for 2,550 Gems",
        minListenMin = 0, colors = listOf(0xFFFFD54F, 0xFFF8FAFC, 0xFF38BDF8),
        animated = true, gemPrice = 2550, rarity = CosmeticRarity.LEGENDARY,
        desc = "Đôi cánh chiến giáp bạch kim-vàng vút cao hai bên & khiên rune Bắc Âu ở đáy",
        descEn = "Swept platinum-gold winged helm plumes & Nordic rune shield crest",
    ),
    SYNTHWAVE_80S(
        label = "Hoàng Hôn Retro 80s", labelEn = "Synthwave Horizon",
        unlockHint = "Mua bằng 1.700 Gem", unlockHintEn = "Buy for 1,700 Gems",
        minListenMin = 0, colors = listOf(0xFFFF2E93, 0xFF00F5D4, 0xFFFFB703),
        animated = true, gemPrice = 1700, rarity = CosmeticRarity.EPIC,
        desc = "Mặt trời kẻ sọc thập niên 80 ở đỉnh, viền lưới neon hồng-lam & tam giác laser",
        descEn = "Striped 80s sunset sun crest, neon magenta-cyan bezel & laser triangles",
    ),
    PHARAOH_SUN(
        label = "Mặt Trời Pharaoh", labelEn = "Solar Pharaoh",
        unlockHint = "Mua bằng 2.450 Gem", unlockHintEn = "Buy for 2,450 Gems",
        minListenMin = 0, colors = listOf(0xFFFFD54F, 0xFF1D4ED8, 0xFF00E5FF),
        animated = true, gemPrice = 2450, rarity = CosmeticRarity.LEGENDARY,
        desc = "Vương miện rắn hổ mang vàng ròng, viền lam lapis Ai Cập & bọ hung ngọc ở đáy",
        descEn = "Pure gold uraeus cobra crown, Egyptian lapis-gold bezel & scarab gem",
    ),
    PIXEL_ARCADE(
        label = "Máy Game Thùng 8-Bit", labelEn = "8-Bit Pixel Arcade",
        unlockHint = "Mua bằng 1.250 Gem", unlockHintEn = "Buy for 1,250 Gems",
        minListenMin = 0, colors = listOf(0xFF1ED760, 0xFFFFD54F, 0xFFFF4D6D),
        animated = true, gemPrice = 1250, rarity = CosmeticRarity.RARE,
        desc = "Viền khối vuông 8-bit cổ điển, trái tim pixel đỏ & đồng xu sao vàng",
        descEn = "Chunky retro 8-bit pixel bezel, red pixel hearts & golden star coins",
    ),
    ANGEL_SERAPH(
        label = "Thiên Sứ Bạch Ngọc", labelEn = "Ivory Seraphim",
        unlockHint = "Mua bằng 2.600 Gem", unlockHintEn = "Buy for 2,600 Gems",
        minListenMin = 0, colors = listOf(0xFFFFFFFF, 0xFFBAE6FD, 0xFFFFF59D),
        animated = true, gemPrice = 2600, rarity = CosmeticRarity.LEGENDARY,
        desc = "Vòng lông vũ trắng muốt thuần khiết, ngọc thiên thanh đỉnh khung & hào quang nhẹ",
        descEn = "Pure ivory-pearl feathered rim, sky-sapphire crest & soft white halo",
    ),
    TOXIC_BIO(
        label = "Lò Phản Ứng Độc", labelEn = "Biohazard Reactor",
        unlockHint = "Mua bằng 1.800 Gem", unlockHintEn = "Buy for 1,800 Gems",
        minListenMin = 0, colors = listOf(0xFF84CC16, 0xFF22C55E, 0xFFFACC15),
        animated = true, gemPrice = 1800, rarity = CosmeticRarity.EPIC,
        desc = "Viền thép cảnh báo sọc đen-vàng, ống dung dịch axit xanh neon & bu-lông công nghiệp",
        descEn = "Industrial caution stripes, glowing acid-green vials & titanium bolts",
    ),
    TAROT_MYSTIC(
        label = "Lá Bài Tarot Huyền Bí", labelEn = "Arcane Tarot",
        unlockHint = "Mua bằng 1.950 Gem", unlockHintEn = "Buy for 1,950 Gems",
        minListenMin = 0, colors = listOf(0xFFEAB308, 0xFFA855F7, 0xFFFEF08A),
        animated = true, gemPrice = 1950, rarity = CosmeticRarity.EPIC,
        desc = "Hoa văn chỉ vàng tarot cổ điển, trăng lưỡi liềm đỉnh & con mắt tiên tri ở đáy",
        descEn = "Ornate gold tarot filigree, crescent moon apex & all-seeing eye bottom",
    ),
    CORAL_MERMAID(
        label = "Vỏ Sò Tiên Cá", labelEn = "Pearl Siren Reef",
        unlockHint = "Mua bằng 1.600 Gem", unlockHintEn = "Buy for 1,600 Gems",
        minListenMin = 0, colors = listOf(0xFF2DD4BF, 0xFFF9A8D4, 0xFFE0F2FE),
        animated = true, gemPrice = 1600, rarity = CosmeticRarity.RARE,
        desc = "Vương miện vỏ sò ngọc trai óng ánh, nhánh san hô hồng-ngọc & viên trân châu",
        descEn = "Iridescent pearl shell crown, pastel coral branches & glowing ocean pearls",
    ),
    MAGMA_TITAN(
        label = "Khổng Lồ Dung Nham", labelEn = "Molten Magma Titan",
        unlockHint = "Mua bằng 2.300 Gem", unlockHintEn = "Buy for 2,300 Gems",
        minListenMin = 0, colors = listOf(0xFFFF5722, 0xFFFFC107, 0xFF451A03),
        animated = true, gemPrice = 2300, rarity = CosmeticRarity.LEGENDARY,
        desc = "Vành đá bazan nứt nẻ rực dòng dung nham nóng chảy & gai núi lửa sắc nhọn",
        descEn = "Cracked obsidian basalt armor with glowing molten lava veins & spikes",
    ),
    CHERRY_SODA(
        label = "Soda Dâu Mùa Hè", labelEn = "Sparkling Berry Fizz",
        unlockHint = "Mua bằng 1.200 Gem", unlockHintEn = "Buy for 1,200 Gems",
        minListenMin = 0, colors = listOf(0xFFFF4D8D, 0xFFFFE066, 0xFFFFFFFF),
        animated = true, gemPrice = 1200, rarity = CosmeticRarity.RARE,
        desc = "Vành thủy tinh hồng dâu mọng nước, lát chanh tươi & viên đá lạnh lấp lánh",
        descEn = "Glossy berry-pink glass rim, fresh citrus slice & sparkling ice cubes",
    ),
    SHADOW_NINJA(
        label = "Nhẫn Giả Bóng Tối", labelEn = "Shadow Shinobi",
        unlockHint = "Mua bằng 1.950 Gem", unlockHintEn = "Buy for 1,950 Gems",
        minListenMin = 0, colors = listOf(0xFF818CF8, 0xFF312E81, 0xFFE0E7FF),
        animated = true, gemPrice = 1950, rarity = CosmeticRarity.EPIC,
        desc = "Cặp phi tiêu Shuriken thép đen, dải khói tím chàm & kunai buộc bùa phát sáng",
        descEn = "Twin obsidian shurikens, indigo smoke wrap & glowing violet kunai",
    ),
    AMETHYST_GEODE(
        label = "Tinh Thể Thạch Anh", labelEn = "Amethyst Geode",
        unlockHint = "Mua bằng 1.850 Gem", unlockHintEn = "Buy for 1,850 Gems",
        minListenMin = 0, colors = listOf(0xFFC084FC, 0xFFE9D5FF, 0xFF7E22CE),
        animated = true, gemPrice = 1850, rarity = CosmeticRarity.EPIC,
        desc = "Cụm tinh thể thạch anh tím sắc góc mọc tua tủa từ vành bạc nguyên khối",
        descEn = "Jagged translucent violet amethyst crystal clusters on sculpted silver",
    ),
    MECHA_WING_ZERO(
        label = "Siêu Cơ Giáp Vàng", labelEn = "Hyper Mecha Wing",
        unlockHint = "Mua bằng 2.650 Gem", unlockHintEn = "Buy for 2,650 Gems",
        minListenMin = 0, colors = listOf(0xFFF8FAFC, 0xFFFFD54F, 0xFF38F9FF),
        animated = true, gemPrice = 2650, rarity = CosmeticRarity.LEGENDARY,
        desc = "Sừng V-Fin cơ giáp vàng trên đỉnh, đôi cánh phản lực trắng-xanh & lõi năng lượng",
        descEn = "Golden mecha V-fin crest, twin thruster wings & glowing cyan reactor",
    ),
    CELESTIAL_ECLIPSE(
        label = "Nhật Thực Hắc Kim", labelEn = "Obsidian Solar Eclipse",
        unlockHint = "Mua bằng 3.200 Gem", unlockHintEn = "Buy for 3,200 Gems",
        minListenMin = 0, colors = listOf(0xFFFFD54F, 0xFFFF6D00, 0xFF09090B),
        animated = true, gemPrice = 3200, rarity = CosmeticRarity.MYTHIC,
        desc = "Mặt trời nhật thực đen tuyền bùng cháy nhật hoa vàng rực & song nguyệt xoay quanh",
        descEn = "Pitch-black solar eclipse blazing with golden corona & orbiting twin moons",
    ),
    LOTTIE_ORBIT(
        label = "Quỹ Đạo Bạch Kim", labelEn = "Platinum Orbit (Vector)",
        unlockHint = "Miễn phí · Vector Studio", unlockHintEn = "Free · Vector Studio",
        minListenMin = 0, colors = listOf(0xFFF8FAFC, 0xFFCBD5E1, 0xFF38BDF8),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.EPIC,
        desc = "Quỹ đạo vector 2 trục nghiêng sắc nét 60fps kèm vệ tinh sao bạch kim xoay mượt",
        descEn = "Crisp 60fps dual-axis vector orbital rings with orbiting platinum stars",
        lottieAsset = "lottie_platinum_orbit.json",
    ),
    LOTTIE_PRISM(
        label = "Lăng Kính Mảnh", labelEn = "Prism Halo (Vector)",
        unlockHint = "Miễn phí · Vector Studio", unlockHintEn = "Free · Vector Studio",
        minListenMin = 0, colors = listOf(0xFF38BDF8, 0xFFC084FC, 0xFFF472B6),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.EPIC,
        desc = "Vòng lăng kính vector chuyển sắc mượt với tia sáng đuổi nhịp & sao 4 cánh tinh gọn",
        descEn = "Iridescent vector trim-path arcs chasing smoothly with staggered diamond sparkles",
        lottieAsset = "lottie_prism_halo.json",
    ),
    LOTTIE_SAKURA(
        label = "Anh Đào Vector", labelEn = "Vector Sakura",
        unlockHint = "Miễn phí · Vector Studio", unlockHintEn = "Free · Vector Studio",
        minListenMin = 0, colors = listOf(0xFFFFB3C6, 0xFFFF8FAB, 0xFFFFF0F3),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.RARE,
        desc = "Hoa anh đào vẽ đường cong Bézier thuần vector trong suốt 100%, cánh hoa bay nhẹ không viền đen",
        descEn = "Pure Bézier vector cherry blossoms with softly drifting petals and zero dark fringe",
        lottieAsset = "lottie_sakura_vector.json",
    ),
    LOTTIE_CYBER_HUD(
        label = "Nhịp Xung Tối Giản", labelEn = "Cyber Pulse HUD (Vector)",
        unlockHint = "Miễn phí · Vector Studio", unlockHintEn = "Free · Vector Studio",
        minListenMin = 0, colors = listOf(0xFF2EE6A6, 0xFF38F9FF, 0xFFFFFFFF),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.EPIC,
        desc = "Vành radar phân đoạn sắc gọn chuẩn esports kết hợp cặp sóng năng lượng xoay ngược chiều",
        descEn = "Precision segmented vector radar ring with counter-rotating neon energy arcs",
        lottieAsset = "lottie_cyber_hud.json",
    ),
    // --- 10 Khung PEAK 3D Z-Depth (Trước + Sau Avatar, Phá khung không mùi AI) ---
    PEAK_SOLAR_SERAPH(
        label = "Thiên Dực Nhật Thực", labelEn = "Solar Seraphim (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFFFEF08A, 0xFFF59E0B, 0xFFFFFFFF),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Cánh thiên sứ 6 lớp vỗ nhịp sau lưng, vòng thiên văn 3D quấn trước/sau avatar & vương miện nhật thực",
        descEn = "6-feather articulated wings behind, 3D front/back astrolabe ring & floating angelic crown halo",
        isPeak = true,
    ),
    PEAK_ABYSSAL_VOLT(
        label = "Lôi Thần Sakuga", labelEn = "Abyssal Volt (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFF38F9FF, 0xFFC084FC, 0xFF09090B),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Tia sét phân nhánh giật nhịp 16fps chuẩn sakuga anime, cặp sừng hắc diện & tinh thể bay lơ lửng",
        descEn = "16fps sakuga fractal branching lightning, obsidian cyber-oni horns & levitating crystal shards",
        isPeak = true,
    ),
    PEAK_KINTSUGI_INK(
        label = "Mực Thần Kim Tuyến", labelEn = "Kintsugi Ink (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFFF5D08A, 0xFFDC2626, 0xFF09090B),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Nét bút mực Sumi-e đắp gân vàng lá 24K thủ công kết hợp ấn triện đỏ 音 đung đưa ở góc khung",
        descEn = "Organic Sumi-e ink brushstrokes veined with 24K gold leaf & swaying crimson Hanko seal",
        isPeak = true,
    ),
    PEAK_LYCORIS_BLOOD(
        label = "Hoa Bỉ Ngạn Huyết Nguyệt", labelEn = "Blood Lycoris (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFFEF4444, 0xFFFCA5A5, 0xFF7F1D1D),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Vầng huyết nguyệt lưỡi liềm phía sau cùng hoa bỉ ngạn đỏ rực, nhị hoa uốn lượn & cánh bay trước mặt",
        descEn = "Blood crescent moon behind, sculpted crimson spider-lily blooms & sweeping glowing stamens in front",
        isPeak = true,
    ),
    PEAK_AZUR_DRAGON(
        label = "Thanh Long Ngự Thiên", labelEn = "Azure Ink Dragon (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFF2DD4BF, 0xFFFDE047, 0xFF0F766E),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Thân Thanh Long uốn lượn xuyên mây sau lưng rồi vươn đầu trước mặt đuổi theo Long Châu phát sáng",
        descEn = "Serpentine jade-gold dragon coiling behind clouds & surging across foreground after a glowing pearl",
        isPeak = true,
    ),
    PEAK_CYBER_MECHA(
        label = "Chiến Giáp V-Fin", labelEn = "Mecha Wing V-Fin (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFF38F9FF, 0xFFFACC15, 0xFFF8FAFC),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Sừng chiến giáp V-Fin vàng ròng, đôi cánh phản lực titan phía sau & khóa mục tiêu HUD sắc nét",
        descEn = "Sculpted gold mecha V-fin crest, twin titanium thruster wings behind & precision cyan HUD lock-on",
        isPeak = true,
    ),
    PEAK_MIDNIGHT_MOTH(
        label = "Ngài Bướm Nguyệt Thực", labelEn = "Lunar Eclipse Moth (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFFA78BFA, 0xFFE2E8F0, 0xFF312E81),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Đôi cánh ngài bướm đêm nhung chàm điểm mắt nguyệt phát sáng vỗ nhẹ sau avatar cùng dải bụi sao",
        descEn = "Velvet indigo lunar moth wings with glowing eyespots flapping behind & silver stardust sweeping in front",
        isPeak = true,
    ),
    PEAK_GOTHIC_ROSE(
        label = "Hồng Gai Hắc Ám", labelEn = "Gothic Crimson Rose (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFFE11D48, 0xFFC084FC, 0xFF18181B),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Vòm gai sắt nhà thờ Gothic phía sau, 3 đóa hồng nhung đỏ điêu khắc & dây gai quấn trước viền",
        descEn = "Wrought-iron Gothic thorn arch behind, sculpted crimson roses & falling ruby petals in front",
        isPeak = true,
    ),
    PEAK_NEON_NEKO_3D(
        label = "Mèo Cyber Tai Đèn Pro", labelEn = "Cyber Neko Pro (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFFFF4D9D, 0xFF38F9FF, 0xFFFDE047),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Tai mèo cơ khí đen nhám nháy đèn EQ hồng-xanh phá khung, râu sóng âm hologram & chuông vàng lắc lư",
        descEn = "Sculpted matte-black cyber cat ears with pulsing EQ LEDs, holo audio whiskers & swaying golden bell",
        isPeak = true,
    ),
    PEAK_CHRONO_CLOCK(
        label = "Thiên Cơ Thời Gian", labelEn = "Chrono Astral Clock (PEAK)",
        unlockHint = "Miễn phí · PEAK 3D", unlockHintEn = "Free · PEAK 3D",
        minListenMin = 0, colors = listOf(0xFFFDE047, 0xFF60A5FA, 0xFF1E3A8A),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "3 bánh răng đồng hồ cơ hoàng kim xoay khớp ngược chiều sau lưng, vạch giờ & kim thời gian quét trước mặt",
        descEn = "Counter-rotating skeleton gold clockwork gears behind, sapphire-gold bezel & sweeping hands in front",
        isPeak = true,
    ),
    // --- 4 KHUNG GIÁNG SINH 2026 ĐỘC QUYỀN THEO MÙA (LIMIT · Đông 2026) ---
    XMAS_2026_FROST_CROWN(
        label = "Vương Miện Tuyết 2026", labelEn = "Frost Crown 2026",
        unlockHint = "Sự kiện Giáng Sinh 2026 · LIMIT", unlockHintEn = "Christmas 2026 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFFE0F2FE, 0xFF38BDF8, 0xFFA855F7),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Vương miện băng pha lê 3D khắc tinh thể tuyết xoáy lấp lánh độc quyền mùa đông 2026",
        descEn = "3D faceted crystal frost crown with orbiting winter snowflakes (Winter 2026 Exclusive)",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Đông 2026",
    ),
    XMAS_2026_AURORA_WREATH(
        label = "Vòng Nguyệt Quế Cực Quang", labelEn = "Aurora Pine Wreath 2026",
        unlockHint = "Sự kiện Giáng Sinh 2026 · LIMIT", unlockHintEn = "Christmas 2026 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFF2EE6A6, 0xFFFACC15, 0xFFEF4444),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.LEGENDARY,
        desc = "Vòng lá thông xanh cực quang điểm quả châu đỏ, chuông vàng & sao tuyết 2026",
        descEn = "Glowing aurora pine wreath adorned with crimson berries, gold bells & winter stars",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Đông 2026",
    ),
    XMAS_2026_CANDY_BELL(
        label = "Chuông Vàng Đêm Thánh", labelEn = "Golden Noel Bell 2026",
        unlockHint = "Sự kiện Giáng Sinh 2026 · LIMIT", unlockHintEn = "Christmas 2026 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFFFDE047, 0xFFEF4444, 0xFFFFFFFF),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.EPIC,
        desc = "Cặp chuông vàng Giáng Sinh lắc nhịp cùng ruy-băng đỏ kim tuyến & ánh nến ấm",
        descEn = "Swaying golden Christmas bells with crimson ribbons & twinkling candle sparks",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Đông 2026",
    ),
    XMAS_2026_SNOW_GLOBE(
        label = "Quả Cầu Tuyết Băng", labelEn = "Crystal Snow Globe 2026",
        unlockHint = "Sự kiện Giáng Sinh 2026 · LIMIT", unlockHintEn = "Christmas 2026 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFFBAE6FD, 0xFF38BDF8, 0xFFFFFFFF),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.RARE,
        desc = "Vành thủy tinh băng trong suốt với bông tuyết nhỏ rơi dịu mắt",
        descEn = "Frosted crystal glass rim with softly drifting winter snowflakes",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Đông 2026",
    ),
    // --- 4 KHUNG TẾT ĐINH MÙI 2027 ĐỘC QUYỀN THEO MÙA (LIMIT · Xuân 2027) ---
    TET_2027_IMPERIAL_DRAGON(
        label = "Hoàng Long Khai Xuân 2027", labelEn = "Imperial Spring Dragon 2027",
        unlockHint = "Sự kiện Tết 2027 · LIMIT", unlockHintEn = "Lunar New Year 2027 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFFE5B85B, 0xFFC8281E, 0xFFF4ECE0),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.MYTHIC,
        desc = "Viền sơn mài đỏ son dát vàng kim 24K, ấn triện đầu năm & hoa văn mây rồng xoay mượt",
        descEn = "Vermilion lacquer & 24K matte gold bezel with imperial cloud crest & drifting gold sparks",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Xuân 2027",
    ),
    TET_2027_APRICOT_BLOSSOM(
        label = "Cành Mai Hoàng Kim 2027", labelEn = "Golden Apricot Blossom 2027",
        unlockHint = "Sự kiện Tết 2027 · LIMIT", unlockHintEn = "Lunar New Year 2027 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFFFACC15, 0xFFF59E0B, 0xFF991B1B),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.LEGENDARY,
        desc = "Cành mai vàng năm cánh uốn quanh khung cùng cánh mai bay nhẹ đầu xuân 2027",
        descEn = "Five-petal golden apricot branches framing your avatar with softly drifting petals",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Xuân 2027",
    ),
    TET_2027_PEACH_LANTERN(
        label = "Đèn Lồng Hoa Đào 2027", labelEn = "Crimson Lantern & Peach 2027",
        unlockHint = "Sự kiện Tết 2027 · LIMIT", unlockHintEn = "Lunar New Year 2027 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFFC8281E, 0xFFFDA4AF, 0xFFE5B85B),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.EPIC,
        desc = "Cặp đèn lồng lụa đỏ tua vàng đung đưa cạnh hoa đào phai đêm giao thừa",
        descEn = "Swaying silk crimson lanterns paired with soft pink peach blossoms",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Xuân 2027",
    ),
    TET_2027_LUCKY_ENVELOPE(
        label = "Lì Xì Tài Lộc 2027", labelEn = "Lucky Red Envelope 2027",
        unlockHint = "Sự kiện Tết 2027 · LIMIT", unlockHintEn = "Lunar New Year 2027 Event · LIMIT",
        minListenMin = 0, colors = listOf(0xFFDC2626, 0xFFE5B85B, 0xFFF4ECE0),
        animated = true, gemPrice = 0, rarity = CosmeticRarity.RARE,
        desc = "Vành đỏ son tối giản đính đồng xu kim tiền xoay nhẹ mang lộc đầu năm",
        descEn = "Minimalist vermilion rim accented with rotating golden lucky coins",
        isPeak = true, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Xuân 2027",
    );

    val isStoreItem: Boolean get() = gemPrice > 0
    val isTitleReward: Boolean get() = rewardTitleId != null
    /** 14 khung thử nghiệm (4 Lottie + 10 PEAK thử nghiệm, trừ 4 khung Giáng Sinh LIMIT) không phát hành trong bản chính. */
    val isExperimental: Boolean get() = lottieAsset != null || (isPeak && !eventOnly)

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun displayLabel(lang: AppLanguage, unlocked: Boolean): String =
        if (isSecret && !unlocked) (if (lang == AppLanguage.EN) "??? · Supreme Mystery" else "??? · Bí Ẩn Tối Thượng") else label(lang)
    fun unlockHint(lang: AppLanguage): String = if (lang == AppLanguage.EN) unlockHintEn else unlockHint
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc
    fun displayDesc(lang: AppLanguage, unlocked: Boolean): String =
        if (isSecret && !unlocked) (if (lang == AppLanguage.EN) "A forbidden relic shrouded in cosmic mist. Only those who transcend 10,000 hours may witness its true form..." else "Thánh tích bị phong ấn trong màn sương vũ trụ. Chỉ ai chạm tới 10.000 giờ nghe nhạc mới có thể hé lộ chân diện...") else desc(lang)

    fun isUnlocked(totalListenSec: Int, ownedFrames: Set<String> = emptySet()): Boolean {
        if (isExperimental) return false
        if (name in ownedFrames) return true
        if (eventOnly) return false
        if (gemPrice > 0 || rewardTitleId != null) return false
        return totalListenSec >= minListenMin * 60
    }

    companion object {
        val publicEntries: List<AvatarFrame> get() = entries.filter { !it.isExperimental }
    }
}

enum class ProfileCardEffect(
    val label: String,
    val labelEn: String,
    val unlockHint: String,
    val unlockHintEn: String,
    val colors: List<Long>,
    val gemPrice: Int = 0,
    val rarity: CosmeticRarity = CosmeticRarity.BASIC,
    val desc: String = "",
    val descEn: String = "",
    val comboId: String? = null,
) {
    NONE(
        "Mặc định", "Default",
        "Miễn phí", "Free",
        listOf(0x33FFFFFF), 0, CosmeticRarity.BASIC,
        "Thẻ hồ sơ gọn gàng không hiệu ứng phủ",
        "Clean profile card with no overlay VFX",
    ),
    CARD_CYBER_MATRIX(
        "Mưa Dữ Liệu Cyber", "Cyber Data Rain",
        "Mua bằng 1.400 Gem", "Buy for 1,400 Gems",
        listOf(0xFF00F5D4, 0xFF1ED760, 0xFF38BDF8), 1400, CosmeticRarity.RARE,
        "Dòng mưa mã neon xanh rơi dọc toàn bộ thẻ hồ sơ kiểu Cyber",
        "Neon emerald-cyan digital rain streams falling smoothly across your card",
    ),
    CARD_FROST_BLIZZARD(
        "Bão Tuyết Băng Giá", "Frost Blizzard",
        "Mua bằng 1.550 Gem", "Buy for 1,550 Gems",
        listOf(0xFFE0F2FE, 0xFF38BDF8, 0xFF93C5FD), 1550, CosmeticRarity.EPIC,
        "Bông tuyết pha lê rơi chéo & sương băng phát sáng quanh viền thẻ",
        "Crystalline snowflakes drifting across frost-lit card borders",
    ),
    CARD_STARFALL_AURORA(
        "Mưa Sao Băng Cực Quang", "Starfall Aurora",
        "Mua bằng 1.750 Gem", "Buy for 1,750 Gems",
        listOf(0xFF38F9FF, 0xFFC084FC, 0xFF1ED760), 1750, CosmeticRarity.EPIC,
        "Dải cực quang uốn lượn kết hợp mưa sao băng lướt qua toàn bộ thẻ",
        "Flowing northern lights aurora ribbons & diagonal shooting stars",
    ),
    CARD_SAKURA_STORM(
        "Mưa Hoa Anh Đào", "Sakura Petal Storm",
        "Mua bằng 1.650 Gem hoặc Combo Anh Đào", "Buy for 1,650 Gems or Sakura Bundle",
        listOf(0xFFFF85B3, 0xFFFFD1E8, 0xFFFFD54F), 1650, CosmeticRarity.EPIC,
        "Cánh hoa anh đào hồng bay nghiêng lung linh phủ kín thẻ hồ sơ kiểu Discord",
        "Glowing pink sakura petals drifting smoothly across the entire card",
        comboId = "sakura_empress",
    ),
    CARD_THUNDER_STORM(
        "Sấm Sét Lôi Đình", "Thunderstorm Arcs",
        "Mua bằng 2.050 Gem hoặc Combo Lôi Thần", "Buy for 2,050 Gems or Thunder Bundle",
        listOf(0xFF38F9FF, 0xFFFFD54F, 0xFF60A5FA), 2050, CosmeticRarity.LEGENDARY,
        "Tia sét vàng-lam giật quanh viền thẻ & hạt điện từ bão tố cuồng nộ",
        "Crackling cyan-gold lightning arcs streaking across the card borders",
        comboId = "thunder_overlord",
    ),
    CARD_INFERNO_EMBERS(
        "Bão Lửa Địa Ngục", "Inferno Emberstorm",
        "Mua bằng 2.350 Gem hoặc Combo Hắc Long", "Buy for 2,350 Gems or Abyssal Bundle",
        listOf(0xFFFF3D00, 0xFFFFB300, 0xFFFF1744), 2350, CosmeticRarity.LEGENDARY,
        "Tàn lửa dung nham bốc cháy rực rỡ từ đáy thẻ cùng hào quang hắc long",
        "Rising molten magma embers & fiery crimson aura across the card",
        comboId = "abyssal_inferno",
    ),

    // --- 25 HIỆU ỨNG THẺ DISCORD MỚI (60FPS LIỀN MẠCH) ---
    CARD_ICE_SHARDS("Mảnh Băng Trôi", "Drifting Ice Shards", "Mua bằng 1.450 Gem", "Buy for 1,450 Gems", listOf(0xFF7DD3FC, 0xFFE0F2FE, 0xFF0EA5E9), 1450, CosmeticRarity.RARE, "Các mảnh tinh thể băng sắc cạnh lướt nghiêng kèm sương lam quanh thẻ", "Crystalline ice shards drifting diagonally with glacial mist"),
    CARD_NEON_PAWS("Dấu Chân Mèo Neon", "Neon Paw Trails", "Mua bằng 1.400 Gem", "Buy for 1,400 Gems", listOf(0xFFFF4DCA, 0xFF00F5D4, 0xFFF472B6), 1400, CosmeticRarity.RARE, "Dấu chân mèo phát sáng hồng-cyan lần lượt hiện rồi tan mượt khắp thẻ", "Glowing magenta-cyan cyber paw prints appearing & fading across your card"),
    CARD_KATANA_SLASH("Nhát Chém Ánh Trăng", "Moonlit Blade Slashes", "Mua bằng 1.850 Gem", "Buy for 1,850 Gems", listOf(0xFFFF2E4C, 0xFFFFFFFF, 0xFFFCA5A5), 1850, CosmeticRarity.EPIC, "Những vệt kiếm khí đỏ-trắng sắc lẹm chém xéo loé sáng qua nền thẻ", "Razor crimson-white sword slash arcs flashing across the card"),
    CARD_FLOATING_LANTERNS("Đèn Trời Thả Ước", "Sky Lantern Drift", "Mua bằng 1.750 Gem", "Buy for 1,750 Gems", listOf(0xFFFFB74D, 0xFFFFE082, 0xFFFF8A65), 1750, CosmeticRarity.EPIC, "Hàng chục đèn trời vàng cam lung linh trôi chậm từ đáy lên đỉnh thẻ", "Warm glowing amber sky lanterns rising gently across your profile card"),
    CARD_FAIRY_POLLEN("Phấn Tiên Lấp Lánh", "Iridescent Fairy Dust", "Mua bằng 1.700 Gem", "Buy for 1,700 Gems", listOf(0xFF38F9FF, 0xFFE879F9, 0xFFFFE082), 1700, CosmeticRarity.EPIC, "Dải phấn tiên và bướm nhỏ phát sáng lượn sóng mềm mại khắp mặt thẻ", "Shimmering fairy pollen & tiny luminous butterflies gliding smoothly"),
    CARD_SOUND_WAVES("Sóng Âm Equalizer", "Live Audio Spectrum", "Mua bằng 1.500 Gem", "Buy for 1,500 Gems", listOf(0xFF1ED760, 0xFFFFD54F, 0xFF38BDF8), 1500, CosmeticRarity.RARE, "Các cột sóng nhạc Equalizer neon nhấp nhô mượt mà dọc cạnh đáy thẻ", "Smooth animated neon equalizer spectrum bars pulsing along the card base"),
    CARD_ROSE_PETALS("Mưa Cánh Hồng Máu", "Blood Rose Petals", "Mua bằng 1.800 Gem", "Buy for 1,800 Gems", listOf(0xFFFF1744, 0xFFBE123C, 0xFFFDA4AF), 1800, CosmeticRarity.EPIC, "Cánh hoa hồng đỏ thẫm xoay tròn trôi chéo kết hợp sương đêm huyền bí", "Crimson rose petals spiraling diagonally through dark gothic mist"),
    CARD_STEAM_SPARKS("Tia Lửa Hơi Nước", "Brass Spark & Steam", "Mua bằng 1.500 Gem", "Buy for 1,500 Gems", listOf(0xFFF59E0B, 0xFFFDE68A, 0xFF94A3B8), 1500, CosmeticRarity.RARE, "Làn khói hơi nước ấm áp cuộn lên cùng tia lửa đồng lách tách kiểu Steampunk", "Rising warm steam plumes & crackling golden brass sparks"),
    CARD_WATER_RIPPLES("Gợn Sóng Mặt Hồ", "Zen Water Ripples", "Mua bằng 1.650 Gem", "Buy for 1,650 Gems", listOf(0xFF22D3EE, 0xFF67E8F9, 0xFFFFB74D), 1650, CosmeticRarity.EPIC, "Những vòng tròn gợn nước tĩnh lặng lan tỏa êm ái kèm cánh hoa trôi", "Tranquil concentric water ripples expanding softly across the card"),
    CARD_WARP_STARS("Bước Nhảy Không Gian", "Hyperdrive Star Warp", "Mua bằng 2.150 Gem", "Buy for 2,150 Gems", listOf(0xFFFFFFFF, 0xFF60A5FA, 0xFFC084FC), 2150, CosmeticRarity.LEGENDARY, "Các vệt sao tốc độ ánh sáng phóng từ tâm thẻ ra ngoài cực cuốn", "Lightspeed starfield streaks warping outward from the card center"),
    CARD_FIREFLY_GLADE("Đom Đóm Rừng Đêm", "Enchanted Fireflies", "Mua bằng 1.450 Gem", "Buy for 1,450 Gems", listOf(0xFF6EE7B7, 0xFFFDE047, 0xFF10B981), 1450, CosmeticRarity.RARE, "Đàn đom đóm vàng-lục chớp tắt tự nhiên lượn lờ giữa rừng đêm tĩnh mịch", "Warm golden-emerald fireflies bobbing & glowing softly across the card"),
    CARD_GOLDEN_FEATHERS("Mưa Lông Vũ Vàng", "Golden Feather Fall", "Mua bằng 2.100 Gem", "Buy for 2,100 Gems", listOf(0xFFFFD54F, 0xFFFFF8DC, 0xFFF59E0B), 2100, CosmeticRarity.LEGENDARY, "Lông vũ vàng óng ánh xoay nghiêng rơi chậm khắp nền thẻ hào nhoáng", "Radiant golden feathers drifting & swaying across your profile card"),
    CARD_RETRO_GRID("Lưới Laser Thập Niên 80", "Synthwave Laser Grid", "Mua bằng 1.800 Gem", "Buy for 1,800 Gems", listOf(0xFFFF2E93, 0xFF00F5D4, 0xFF7B2CBF), 1800, CosmeticRarity.EPIC, "Lưới phối cảnh neon chạy vô tận ở nửa dưới kèm mặt trời retro phát sáng", "Scrolling 80s perspective neon laser grid with glowing synth horizon"),
    CARD_DESERT_GOLD("Bão Cát Vàng Kim", "Golden Sandstorm", "Mua bằng 1.750 Gem", "Buy for 1,750 Gems", listOf(0xFFFFD54F, 0xFFD97706, 0xFFFFF8DC), 1750, CosmeticRarity.EPIC, "Dòng bụi cát vàng lấp lánh cuốn ngang thẻ kèm chữ tượng hình mờ ảo", "Swirling golden desert stardust sweeping smoothly across the card"),
    CARD_PIXEL_RAIN("Mưa Khối Pixel 8-Bit", "8-Bit Pixel Cascade", "Mua bằng 1.350 Gem", "Buy for 1,350 Gems", listOf(0xFF1ED760, 0xFFFFD54F, 0xFF38BDF8), 1350, CosmeticRarity.RARE, "Các ô vuông pixel đa sắc & đồng xu 8-bit rơi rả rích kiểu game thùng", "Colorful retro 8-bit pixel blocks & coin glints cascading down"),
    CARD_HEAVEN_RAYS("Tia Sáng Thiên Đường", "Celestial God Rays", "Mua bằng 2.200 Gem", "Buy for 2,200 Gems", listOf(0xFFFFFFFF, 0xFFBAE6FD, 0xFFFFF59D), 2200, CosmeticRarity.LEGENDARY, "Các chùm tia nắng thiên đường rọi chéo từ góc trên cùng bụi ánh sáng trắng", "Warm volumetric celestial god rays streaming softly down your card"),
    CARD_ACID_BUBBLES("Bong Bóng Axit Neon", "Neon Bio Bubbles", "Mua bằng 1.500 Gem", "Buy for 1,500 Gems", listOf(0xFF84CC16, 0xFF4ADE80, 0xFFFACC15), 1500, CosmeticRarity.RARE, "Bong bóng dung dịch axit xanh phát quang nổi từ đáy thẻ lên vỡ tan", "Glowing radioactive acid-green bubbles rising & popping across the card"),
    CARD_TAROT_RUNES("Cổ Ngữ Tarot Xoay", "Floating Tarot Sigils", "Mua bằng 1.850 Gem", "Buy for 1,850 Gems", listOf(0xFFEAB308, 0xFFC084FC, 0xFFFEF08A), 1850, CosmeticRarity.EPIC, "Các ký hiệu trăng-sao-mặt trời vàng kim xoay nhẹ & lấp lánh huyền bí", "Golden celestial moon, sun & star sigils orbiting mystically"),
    CARD_OCEAN_BUBBLES("Bọt Biển Ngọc Trai", "Iridescent Sea Bubbles", "Mua bằng 1.450 Gem", "Buy for 1,450 Gems", listOf(0xFF2DD4BF, 0xFFBAE6FD, 0xFFF9A8D4), 1450, CosmeticRarity.RARE, "Bọt biển phản chiếu cầu vồng ngọc trai nổi nhẹ cùng ánh sáng mặt nước", "Iridescent pearl-tinted ocean bubbles rising gently across the card"),
    CARD_LAVA_FLOW("Dòng Dung Nham Chảy", "Molten Magma Sparks", "Mua bằng 2.050 Gem", "Buy for 2,050 Gems", listOf(0xFFFF5722, 0xFFFFAB00, 0xFFD50000), 2050, CosmeticRarity.LEGENDARY, "Ánh lửa núi lửa rực dưới đáy thẻ cùng mưa tia dung nham bốc cao", "Volcanic underglow with surging molten sparks rising across your card"),
    CARD_FIZZY_SPARKLE("Bọt Ga Lấp Lánh", "Fizzy Soda Bubbles", "Mua bằng 1.350 Gem", "Buy for 1,350 Gems", listOf(0xFFFF4D8D, 0xFFFFE066, 0xFFFFFFFF), 1350, CosmeticRarity.RARE, "Bọt ga hồng-vàng sủi tăm tươi mát bay nhanh khắp mặt thẻ mùa hè", "Refreshing pink-gold soda bubbles fizzing swiftly up your card"),
    CARD_SHADOW_SMOKE("Sương Đen Nhẫn Giả", "Phantom Smoke & Kunai", "Mua bằng 1.850 Gem", "Buy for 1,850 Gems", listOf(0xFF818CF8, 0xFF4F46E5, 0xFFE0E7FF), 1850, CosmeticRarity.EPIC, "Làn khói tím chàm cuộn ẩn hiện cùng vệt phi tiêu lướt nhanh như chớp", "Stealthy indigo shadow wisps & swift phantom shuriken glints"),
    CARD_CRYSTAL_SHIMMER("Mưa Pha Lê Tím", "Amethyst Prism Glints", "Mua bằng 1.750 Gem", "Buy for 1,750 Gems", listOf(0xFFC084FC, 0xFFF5D0FE, 0xFF9333EA), 1750, CosmeticRarity.EPIC, "Những mảnh pha lê hình thoi tím trong suốt phản chiếu ánh sáng lung linh", "Faceted violet amethyst prisms glittering softly across your card"),
    CARD_HUD_RADAR("Radar Cơ Giáp HUD", "Tactical Mecha HUD", "Mua bằng 2.250 Gem", "Buy for 2,250 Gems", listOf(0xFF38F9FF, 0xFFFFD54F, 0xFF0EA5E9), 2250, CosmeticRarity.LEGENDARY, "Vòng radar công nghệ quét 360° kèm khung ngắm mục tiêu góc thẻ kiểu Gundam", "360° tactical holographic radar sweep with futuristic HUD brackets"),
    CARD_ECLIPSE_CORONA("Hào Quang Nhật Thực", "Solar Eclipse Corona", "Mua bằng 2.800 Gem", "Buy for 2,800 Gems", listOf(0xFFFFD54F, 0xFFFF6D00, 0xFFFFF8DC), 2800, CosmeticRarity.MYTHIC, "Nhật hoa vàng rực bùng cháy từ rìa nhật thực đen kèm mưa tia sáng thái dương", "Blazing golden solar corona flares erupting across an obsidian card");

    val isStoreItem: Boolean get() = gemPrice > 0
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun unlockHint(lang: AppLanguage): String = if (lang == AppLanguage.EN) unlockHintEn else unlockHint
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc

    fun isUnlocked(ownedCardEffects: Set<String> = emptySet()): Boolean =
        this == NONE || name in ownedCardEffects
}

enum class NameVfxStyle {
    NONE,
    SPARKLE,
    FLAME,
    THUNDER,
    PETALS,
    FROST,
    PRISM,
    SNOWFALL,
    AURORA,
    EMBER,
}

enum class NameEffect(
    val label: String,
    val labelEn: String,
    val unlockHint: String,
    val unlockHintEn: String,
    val minListenMin: Int,
    val colors: List<Long>,
    val animated: Boolean = false,
    val gemPrice: Int = 0,
    val glowColorHex: Long = 0x00000000,
    val rarity: CosmeticRarity = CosmeticRarity.BASIC,
    val vfxStyle: NameVfxStyle = NameVfxStyle.NONE,
    val comboId: String? = null,
    val isLimit: Boolean = false,
    val eventOnly: Boolean = false,
    val gachaPool: Boolean = false,
    val seasonTag: String? = null,
) {
    // --- 6 hiệu ứng cơ bản ---
    DEFAULT("Trắng sáng", "Crisp White", "Miễn phí", "Free", 0, listOf(0xFFFFFFFF), false, rarity = CosmeticRarity.BASIC),
    EMERALD("Ngọc lục bảo", "Emerald", "Miễn phí", "Free", 0, listOf(0xFF1ED760, 0xFF69F0AE), false, glowColorHex = 0x551ED760, rarity = CosmeticRarity.BASIC),
    SUNSET("Hoàng hôn", "Sunset", "Miễn phí", "Free", 0, listOf(0xFFFF758C, 0xFFFFB199), false, glowColorHex = 0x55FF758C, rarity = CosmeticRarity.BASIC),
    CYBER("Tím Neon", "Neon Cyber", "Nghe 15 phút", "Listen 15 mins", 15, listOf(0xFF00F5D4, 0xFFB388FF, 0xFF00E5FF), true, glowColorHex = 0x6600F5D4, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    GOLD_SHIMMER("Ánh kim", "Gold Shimmer", "Nghe 2 giờ", "Listen 2 hours", 120, listOf(0xFFFFE082, 0xFFFFB300, 0xFFFFF8E1), true, glowColorHex = 0x77FFB300, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    RAINBOW_FLOW("Cầu vồng trôi", "Rainbow Flow", "Nghe 15 giờ", "Listen 15 hours", 900, listOf(0xFFFF595E, 0xFFFFCA3A, 0xFF8AC926, 0xFF1982C4, 0xFF9B5DE5), true, glowColorHex = 0x669B5DE5, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.PRISM),

    // --- 6 hiệu ứng tên cao cấp bán trong Cửa hàng Gem (có hạt VFX) ---
    HELLFIRE_NAME("Hỏa Tím Rực Cháy", "Hellfire Magenta", "Mua bằng 800 Gem", "Buy for 800 Gems", 0, listOf(0xFFFF2E93, 0xFFC084FC, 0xFFFFD1E8), true, gemPrice = 800, glowColorHex = 0x88FF2E93, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.FLAME),
    MOON_SILVER_NAME("Ánh Trăng Bạc", "Silver Moonlight", "Mua bằng 850 Gem", "Buy for 850 Gems", 0, listOf(0xFFF8FAFC, 0xFFC4B5FD, 0xFFE0F2FE), true, gemPrice = 850, glowColorHex = 0x88C4B5FD, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    ICE_BLUE_NAME("Hàn Băng Minh Giới", "Hades Frost", "Mua bằng 950 Gem", "Buy for 950 Gems", 0, listOf(0xFF22D3EE, 0xFF99F6E4, 0xFF38BDF8), true, gemPrice = 950, glowColorHex = 0x8822D3EE, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.FROST),
    INK_SLASH_NAME("Thủy Mặc Đen Trắng", "Ink Eclipse", "Mua bằng 1.450 Gem", "Buy for 1,450 Gems", 0, listOf(0xFFFFFFFF, 0xFF94A3B8, 0xFF67E8F9, 0xFFFFFFFF), true, gemPrice = 1450, glowColorHex = 0x8867E8F9, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SPARKLE),
    CRIMSON_PULSE_NAME("Huyết Ngọc Nhịp Tim", "Crimson Pulse", "Mua bằng 1.800 Gem", "Buy for 1,800 Gems", 0, listOf(0xFFFF1744, 0xFFFF8A80, 0xFFFF5252), true, gemPrice = 1800, glowColorHex = 0x99FF1744, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.FLAME),
    PRISMATIC_GOD_NAME("Thần Quang Đa Sắc", "Prismatic Aura", "Mua bằng 2.400 Gem", "Buy for 2,400 Gems", 0, listOf(0xFFFF4D6D, 0xFFFFD54F, 0xFF1ED760, 0xFF38F9FF, 0xFFC084FC), true, gemPrice = 2400, glowColorHex = 0xAAFFD54F, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.PRISM),

    // --- 3 HIỆU ỨNG TÊN VFX ĐI KÈM 3 BỘ COMBO ---
    SAKURA_BLOOM_NAME("Anh Đào Bay Bổng", "Sakura Blossom", "Mua bằng 1.100 Gem hoặc Combo Anh Đào", "Buy for 1,100 Gems or Sakura Bundle", 0, listOf(0xFFFF85B3, 0xFFFFE4F0, 0xFFFFD54F, 0xFFFF6B9D), true, gemPrice = 1100, glowColorHex = 0x99FF85B3, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.PETALS, comboId = "sakura_empress"),
    THUNDER_SPARK_NAME("Lôi Điện Cuồng Nộ", "Storm Voltage", "Mua bằng 1.450 Gem hoặc Combo Lôi Thần", "Buy for 1,450 Gems or Thunder Bundle", 0, listOf(0xFF38F9FF, 0xFFFFE066, 0xFFFFFFFF, 0xFF38BDF8), true, gemPrice = 1450, glowColorHex = 0xAA38F9FF, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.THUNDER, comboId = "thunder_overlord"),
    INFERNO_FLAME_NAME("Lửa Rồng Cháy Rực", "Dragonfire Blaze", "Mua bằng 1.650 Gem hoặc Combo Hắc Long", "Buy for 1,650 Gems or Abyssal Bundle", 0, listOf(0xFFFF3D00, 0xFFFFD54F, 0xFFFF1744, 0xFFFF9100), true, gemPrice = 1650, glowColorHex = 0xAAFF3D00, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.FLAME, comboId = "abyssal_inferno"),
    // --- Hiệu ứng Tên Giáng Sinh 2026 LIMIT ---
    XMAS_2026_FROST_GLOW("Băng Tuyết Đêm Thánh", "Silent Frost Glow 2026", "Sự kiện Giáng Sinh 2026 · LIMIT", "Christmas 2026 Event · LIMIT", 0, listOf(0xFFE0F2FE, 0xFF38BDF8, 0xFFA855F7, 0xFFFFFFFF), true, glowColorHex = 0xAA38BDF8, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.FROST, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Đông 2026"),
    // --- 15 Hiệu ứng Tên Gacha (2 Mythic · 3 Legendary · 5 Epic · 5 Uncommon) ---
    GACHA_FX_PRISM_NOVA("Thiên Hà Tán Sắc", "Prism Nova Hologram", "Gacha Hiệu ứng Tên (Thần Thoại)", "Name Style Gacha (Mythic)", 0, listOf(0xFFFF4D6D, 0xFFFACC15, 0xFF2EE6A6, 0xFF38F9FF, 0xFFC084FC), true, glowColorHex = 0xBBC084FC, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.PRISM, gachaPool = true),
    GACHA_FX_VOID_GLITCH("Hư Không Glitch RGB", "Void RGB Glitch", "Gacha Hiệu ứng Tên (Thần Thoại)", "Name Style Gacha (Mythic)", 0, listOf(0xFF38F9FF, 0xFFFFFFFF, 0xFFFF2E93, 0xFFA855F7), true, glowColorHex = 0xBBFF2E93, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.THUNDER, gachaPool = true),
    GACHA_FX_SOLAR_CROWN("Thái Dương Hoàng Kim 24K", "Solar 24K Gold", "Gacha Hiệu ứng Tên (Huyền Thoại)", "Name Style Gacha (Legendary)", 0, listOf(0xFFFFFBEB, 0xFFFACC15, 0xFFF59E0B, 0xFFFEF08A), true, glowColorHex = 0xAAFACC15, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.SPARKLE, gachaPool = true),
    GACHA_FX_CYBER_PLASMA("Điện Áp Neon Cyber", "Cyber Plasma Pulse", "Gacha Hiệu ứng Tên (Huyền Thoại)", "Name Style Gacha (Legendary)", 0, listOf(0xFF00F5D4, 0xFF38BDF8, 0xFFFF2E93, 0xFF00F5D4), true, glowColorHex = 0xAA00F5D4, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.THUNDER, gachaPool = true),
    GACHA_FX_AURORA_SILK("Dải Lụa Cực Quang", "Aurora Silk Wave", "Gacha Hiệu ứng Tên (Huyền Thoại)", "Name Style Gacha (Legendary)", 0, listOf(0xFF2EE6A6, 0xFF38F9FF, 0xFFA78BFA, 0xFF2EE6A6), true, glowColorHex = 0xAA2EE6A6, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.FROST, gachaPool = true),
    GACHA_FX_BLOOD_RUBY("Huyết Ngọc Rực Cháy", "Blood Ruby Sheen", "Gacha Hiệu ứng Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, listOf(0xFFFF1744, 0xFFFB7185, 0xFFFECDD3), true, glowColorHex = 0x88FF1744, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.FLAME, gachaPool = true),
    GACHA_FX_SAKURA_MIST("Sương Hoa Anh Đào", "Sakura Silk Mist", "Gacha Hiệu ứng Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, listOf(0xFFF9A8D4, 0xFFFFE4E6, 0xFFF472B6), true, glowColorHex = 0x88F472B6, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.PETALS, gachaPool = true),
    GACHA_FX_GLACIER_ICE("Băng Sơn Pha Lê", "Glacier Crystal", "Gacha Hiệu ứng Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, listOf(0xFFE0F2FE, 0xFF38BDF8, 0xFF7DD3FC), true, glowColorHex = 0x8838BDF8, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.FROST, gachaPool = true),
    GACHA_FX_AMETHYST_WAVE("Thạch Anh Tím Biếc", "Amethyst Wave", "Gacha Hiệu ứng Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, listOf(0xFFE9D5FF, 0xFFC084FC, 0xFF9333EA), true, glowColorHex = 0x88C084FC, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SPARKLE, gachaPool = true),
    GACHA_FX_EMERALD_PULSE("Lục Bảo Nhịp Đập", "Emerald Heartbeat", "Gacha Hiệu ứng Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, listOf(0xFFA7F3D0, 0xFF10B981, 0xFF34D399), true, glowColorHex = 0x8810B981, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SPARKLE, gachaPool = true),
    GACHA_FX_FROST_SILVER("Bạc Sương Mai", "Silver Dew", "Gacha Hiệu ứng Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, listOf(0xFFF8FAFC, 0xFFCBD5E1), false, glowColorHex = 0x44CBD5E1, rarity = CosmeticRarity.UNCOMMON, vfxStyle = NameVfxStyle.NONE, gachaPool = true),
    GACHA_FX_MINT_BREEZE("Gió Bạc Hà", "Mint Breeze", "Gacha Hiệu ứng Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, listOf(0xFF99F6E4, 0xFF5EEAD4), false, glowColorHex = 0x445EEAD4, rarity = CosmeticRarity.UNCOMMON, vfxStyle = NameVfxStyle.NONE, gachaPool = true),
    GACHA_FX_PEACH_DAWN("Đào Bình Minh", "Peach Dawn", "Gacha Hiệu ứng Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, listOf(0xFFFED7AA, 0xFFFDA4AF), false, glowColorHex = 0x44FDA4AF, rarity = CosmeticRarity.UNCOMMON, vfxStyle = NameVfxStyle.NONE, gachaPool = true),
    GACHA_FX_SKY_CLOUD("Lam Mây Trời", "Sky Cloud", "Gacha Hiệu ứng Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, listOf(0xFFBAE6FD, 0xFF93C5FD), false, glowColorHex = 0x4493C5FD, rarity = CosmeticRarity.UNCOMMON, vfxStyle = NameVfxStyle.NONE, gachaPool = true),
    GACHA_FX_LAVENDER_SOFT("Oải Hương Dịu", "Soft Lavender", "Gacha Hiệu ứng Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, listOf(0xFFDDD6FE, 0xFFC4B5FD), false, glowColorHex = 0x44C4B5FD, rarity = CosmeticRarity.UNCOMMON, vfxStyle = NameVfxStyle.NONE, gachaPool = true),

    // --- 10 HIỆU ỨNG TÊN GIÁNG SINH 2026 ĐÃ ĐÓNG BỂ (giữ lại cho người đã sở hữu) ---
    XMAS_GACHA_FX_BLIZZARD_CROWN("Bão Tuyết Đế Vương", "Blizzard Sovereign", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFFFFFFF, 0xFFBAE6FD, 0xFF38BDF8, 0xFFE0F2FE), true, glowColorHex = 0xCC38BDF8, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.SNOWFALL, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_AURORA_NOEL("Cực Quang Đêm Thánh", "Holy Night Aurora", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFF2EE6A6, 0xFF38F9FF, 0xFFC084FC, 0xFFFDE047), true, glowColorHex = 0xCC2EE6A6, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.AURORA, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_SNOWFALL_DREAM("Tuyết Rơi Giáng Sinh", "Christmas Snowfall", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFF8FAFC, 0xFF7DD3FC, 0xFFE0F2FE, 0xFFFFFFFF), true, glowColorHex = 0xAA7DD3FC, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.SNOWFALL, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_HEARTH_EMBER("Lò Sưởi Đêm Đông", "Cozy Hearth Embers", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFFF6B35, 0xFFFDE047, 0xFFEF4444, 0xFFFDBA74), true, glowColorHex = 0xAAF97316, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.EMBER, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_GOLDEN_BELL("Chuông Vàng Ngân Vang", "Golden Jingle Glow", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFFFFBEB, 0xFFFACC15, 0xFFF59E0B, 0xFFFEF08A), true, glowColorHex = 0xAAFACC15, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.SPARKLE, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_CANDY_FROST("Kẹo Gậy Tuyết Phủ", "Candy Cane Snow", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFEF4444, 0xFFFFFFFF, 0xFFFB7185, 0xFFE0F2FE), true, glowColorHex = 0x88EF4444, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SNOWFALL, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_PINE_FROST("Thông Xanh Đóng Băng", "Frosted Pine", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFF34D399, 0xFFE0F2FE, 0xFF10B981, 0xFF7DD3FC), true, glowColorHex = 0x8834D399, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.FROST, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_GINGERBREAD_GLOW("Bánh Gừng Ấm Áp", "Warm Gingerbread", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFF59E0B, 0xFFFDE68A, 0xFFD97706), true, glowColorHex = 0x88F59E0B, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.EMBER, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_STAR_BETHLEHEM("Ngôi Sao Đêm Noel", "Christmas Starlight", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFFEF9C3, 0xFF93C5FD, 0xFFFFFFFF), true, glowColorHex = 0x88FEF08A, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SPARKLE, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),
    XMAS_GACHA_FX_WINTER_MIST("Sương Tuyết Đầu Mùa", "First Snowfall Mist", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, listOf(0xFFE2E8F0, 0xFFBAE6FD, 0xFFF8FAFC), true, glowColorHex = 0x66BAE6FD, rarity = CosmeticRarity.UNCOMMON, vfxStyle = NameVfxStyle.SNOWFALL, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026"),

    // --- HIỆU ỨNG TÊN TẾT ĐINH MÙI 2027 (Shop Sự Kiện + Máy Quay Tết · LIMIT Xuân 2027) ---
    TET_2027_GOLD_LEAF("Dát Vàng Khai Xuân", "Imperial Gold Leaf 2027", "Sự kiện Tết 2027 · LIMIT", "Lunar New Year 2027 · LIMIT", 0, listOf(0xFFFFF3C4, 0xFFE5B85B, 0xFFC8281E, 0xFFFACC15), true, glowColorHex = 0xAAE5B85B, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.SPARKLE, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Xuân 2027"),
    TET_GACHA_FX_FIREWORK_KING("Pháo Hoa Giao Thừa", "Midnight Fireworks", "Máy Quay Tết 2027 (Thần Thoại)", "Tet 2027 Gacha (Mythic)", 0, listOf(0xFFFDE047, 0xFFC8281E, 0xFFFFFBEB, 0xFFF59E0B), true, glowColorHex = 0xCCFACC15, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.SPARKLE, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027"),
    TET_GACHA_FX_IMPERIAL_LACQUER("Sơn Mài Hoàng Cung", "Imperial Lacquer Gold", "Máy Quay Tết 2027 (Thần Thoại)", "Tet 2027 Gacha (Mythic)", 0, listOf(0xFFC8281E, 0xFFE5B85B, 0xFFEF4444, 0xFFF4ECE0), true, glowColorHex = 0xCCC8281E, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.EMBER, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027"),
    TET_GACHA_FX_GOLD_APRICOT("Mai Vàng Rơi Nhẹ", "Golden Apricot Drift", "Máy Quay Tết 2027 (Huyền Thoại)", "Tet 2027 Gacha (Legendary)", 0, listOf(0xFFFEF08A, 0xFFFACC15, 0xFFEAB308, 0xFFF4ECE0), true, glowColorHex = 0xAAFACC15, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.PETALS, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027"),
    TET_GACHA_FX_LANTERN_GLOW("Đèn Lồng Đêm 30", "Lantern Glow", "Máy Quay Tết 2027 (Huyền Thoại)", "Tet 2027 Gacha (Legendary)", 0, listOf(0xFFEF4444, 0xFFF97316, 0xFFFDE047, 0xFFDC2626), true, glowColorHex = 0xAAEF4444, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.EMBER, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027"),
    TET_GACHA_FX_PEACH_PETALS("Cánh Đào Phai Xuân", "Peach Blossom Petals", "Máy Quay Tết 2027 (Sử Thi)", "Tet 2027 Gacha (Epic)", 0, listOf(0xFFFDA4AF, 0xFFF4ECE0, 0xFFFB7185, 0xFFE5B85B), true, glowColorHex = 0x88FDA4AF, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.PETALS, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027"),
    TET_GACHA_FX_SPRING_MIST("Sương Xuân Đầu Năm", "Early Spring Ink", "Máy Quay Tết 2027 (Phổ Thông)", "Tet 2027 Gacha (Uncommon)", 0, listOf(0xFFF4ECE0, 0xFFE5B85B, 0xFFD6CFC4), true, glowColorHex = 0x66E5B85B, rarity = CosmeticRarity.UNCOMMON, vfxStyle = NameVfxStyle.SPARKLE, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027"),

    // --- 40 HIỆU ỨNG TÊN CỬA HÀNG MỚI ---
    SHOP_FX_MIDNIGHT_SAKURA("Anh Đào Đêm Khuya", "Midnight Sakura", "Mua bằng 950 Gem", "Buy for 950 Gems", 0, listOf(0xFFF472B6, 0xFFC084FC, 0xFFFBCFE8), true, gemPrice = 950, glowColorHex = 0x88F472B6, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.PETALS),
    SHOP_FX_SOLAR_FLARE("Bão Lửa Mặt Trời", "Solar Flare", "Mua bằng 1.550 Gem", "Buy for 1,550 Gems", 0, listOf(0xFFFF6D00, 0xFFFACC15, 0xFFFF3D00), true, gemPrice = 1550, glowColorHex = 0x99FF6D00, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.EMBER),
    SHOP_FX_CYBER_LIME("Xanh Chanh Cyber", "Cyber Lime", "Mua bằng 750 Gem", "Buy for 750 Gems", 0, listOf(0xFF84CC16, 0xFF22D3EE, 0xFFBEF264), true, gemPrice = 750, glowColorHex = 0x8884CC16, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_ABYSS_TIDE("Thủy Triều Vực Sâu", "Abyssal Tide", "Mua bằng 1.350 Gem", "Buy for 1,350 Gems", 0, listOf(0xFF0EA5E9, 0xFF6366F1, 0xFF38BDF8), true, gemPrice = 1350, glowColorHex = 0x880EA5E9, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.AURORA),
    SHOP_FX_ROYAL_VELVET("Nhung Tím Hoàng Gia", "Royal Velvet", "Mua bằng 1.250 Gem", "Buy for 1,250 Gems", 0, listOf(0xFFA855F7, 0xFFF472B6, 0xFFFDE047), true, gemPrice = 1250, glowColorHex = 0x88A855F7, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_PHOENIX_ASH("Tro Tàn Phượng Hoàng", "Phoenix Ash", "Mua bằng 2.150 Gem", "Buy for 2,150 Gems", 0, listOf(0xFFFF4D00, 0xFFFDE047, 0xFFFF9100, 0xFFFFFFFF), true, gemPrice = 2150, glowColorHex = 0xAAFF4D00, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.EMBER),
    SHOP_FX_GLACIER_MINT("Băng Hà Bạc Hà", "Glacier Mint", "Mua bằng 850 Gem", "Buy for 850 Gems", 0, listOf(0xFF5EEAD4, 0xFFE0F2FE, 0xFF38BDF8), true, gemPrice = 850, glowColorHex = 0x885EEAD4, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.FROST),
    SHOP_FX_ROSE_GOLD("Vàng Hồng Quý Phái", "Rose Gold", "Mua bằng 900 Gem", "Buy for 900 Gems", 0, listOf(0xFFFDA4AF, 0xFFFDE68A, 0xFFF43F5E), true, gemPrice = 900, glowColorHex = 0x88FDA4AF, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_VOLT_CITRUS("Sét Chanh Cao Áp", "Volt Citrus", "Mua bằng 1.450 Gem", "Buy for 1,450 Gems", 0, listOf(0xFFFACC15, 0xFF4ADE80, 0xFFFFFFFF), true, gemPrice = 1450, glowColorHex = 0x88FACC15, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.THUNDER),
    SHOP_FX_COSMIC_PLUM("Mận Vũ Trụ", "Cosmic Plum", "Mua bằng 1.150 Gem", "Buy for 1,150 Gems", 0, listOf(0xFFC084FC, 0xFF818CF8, 0xFFF472B6), true, gemPrice = 1150, glowColorHex = 0x88C084FC, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.PRISM),
    SHOP_FX_JADE_DRAGON("Ngọc Bích Thanh Long", "Jade Dragon", "Mua bằng 1.850 Gem", "Buy for 1,850 Gems", 0, listOf(0xFF10B981, 0xFF6EE7B7, 0xFFFACC15), true, gemPrice = 1850, glowColorHex = 0x9910B981, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.AURORA),
    SHOP_FX_BLOOD_ECLIPSE("Nhật Thực Huyết Sắc", "Blood Eclipse", "Mua bằng 1.950 Gem", "Buy for 1,950 Gems", 0, listOf(0xFFDC2626, 0xFFFB7185, 0xFFFCA5A5), true, gemPrice = 1950, glowColorHex = 0x99DC2626, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.FLAME),
    SHOP_FX_STARLIGHT_PEARL("Ngọc Trai Ánh Sao", "Starlight Pearl", "Mua bằng 700 Gem", "Buy for 700 Gems", 0, listOf(0xFFF8FAFC, 0xFFBAE6FD, 0xFFF5D0FE), true, gemPrice = 700, glowColorHex = 0x77E0F2FE, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_NEON_TOKYO("Đêm Neon Tokyo", "Neon Tokyo", "Mua bằng 1.650 Gem", "Buy for 1,650 Gems", 0, listOf(0xFFFF2E93, 0xFF38F9FF, 0xFFC084FC), true, gemPrice = 1650, glowColorHex = 0x99FF2E93, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.THUNDER),
    SHOP_FX_AMBER_HONEY("Mật Ong Hổ Phách", "Amber Honey", "Mua bằng 650 Gem", "Buy for 650 Gems", 0, listOf(0xFFF59E0B, 0xFFFDE68A, 0xFFFB923C), true, gemPrice = 650, glowColorHex = 0x77F59E0B, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.EMBER),
    SHOP_FX_ARCTIC_AURORA("Cực Quang Bắc Cực", "Arctic Aurora", "Mua bằng 2.250 Gem", "Buy for 2,250 Gems", 0, listOf(0xFF2EE6A6, 0xFF22D3EE, 0xFF818CF8), true, gemPrice = 2250, glowColorHex = 0xAA2EE6A6, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.AURORA),
    SHOP_FX_CHERRY_SODA("Soda Anh Đào", "Cherry Soda", "Mua bằng 600 Gem", "Buy for 600 Gems", 0, listOf(0xFFFF4D6D, 0xFFFFB3C6, 0xFFFFFFFF), true, gemPrice = 600, glowColorHex = 0x77FF4D6D, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_OBSIDIAN_SILVER("Hắc Diện Bạch Kim", "Obsidian Silver", "Mua bằng 950 Gem", "Buy for 950 Gems", 0, listOf(0xFFE2E8F0, 0xFF94A3B8, 0xFFFFFFFF), true, gemPrice = 950, glowColorHex = 0x77CBD5E1, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_EMERALD_FOREST("Rừng Ngọc Lục Bảo", "Emerald Forest", "Mua bằng 800 Gem", "Buy for 800 Gems", 0, listOf(0xFF22C55E, 0xFF86EFAC, 0xFF14B8A6), true, gemPrice = 800, glowColorHex = 0x7722C55E, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.PETALS),
    SHOP_FX_SUNRISE_CORAL("San Hô Bình Minh", "Sunrise Coral", "Mua bằng 750 Gem", "Buy for 750 Gems", 0, listOf(0xFFFB7185, 0xFFFDBA74, 0xFFFDE047), true, gemPrice = 750, glowColorHex = 0x77FB7185, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_PLASMA_VIOLET("Huyết Tương Tím", "Plasma Violet", "Mua bằng 1.500 Gem", "Buy for 1,500 Gems", 0, listOf(0xFF9333EA, 0xFFE879F9, 0xFF38F9FF), true, gemPrice = 1500, glowColorHex = 0x99E879F9, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.THUNDER),
    SHOP_FX_FROST_CRYSTAL("Tinh Thể Băng Giá", "Frost Crystal", "Mua bằng 1.300 Gem", "Buy for 1,300 Gems", 0, listOf(0xFFBAE6FD, 0xFF38BDF8, 0xFFFFFFFF), true, gemPrice = 1300, glowColorHex = 0x8838BDF8, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SNOWFALL),
    SHOP_FX_MAGMA_CORE("Lõi Dung Nham", "Magma Core", "Mua bằng 1.750 Gem", "Buy for 1,750 Gems", 0, listOf(0xFFEF4444, 0xFFF97316, 0xFFFACC15), true, gemPrice = 1750, glowColorHex = 0x99F97316, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.FLAME),
    SHOP_FX_DREAM_PASTEL("Mộng Mơ Pastel", "Pastel Dream", "Mua bằng 650 Gem", "Buy for 650 Gems", 0, listOf(0xFFFBCFE8, 0xFFBFDBFE, 0xFFDDD6FE), true, gemPrice = 650, glowColorHex = 0x77DDD6FE, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_GOLD_LEAF("Vàng Lá Đế Chế", "Imperial Gold Leaf", "Mua bằng 2.100 Gem", "Buy for 2,100 Gems", 0, listOf(0xFFFEF08A, 0xFFEAB308, 0xFFFFFBEB), true, gemPrice = 2100, glowColorHex = 0xAAEAB308, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_ELECTRIC_BLUE("Lôi Lam Cao Thế", "Electric Blue", "Mua bằng 1.400 Gem", "Buy for 1,400 Gems", 0, listOf(0xFF3B82F6, 0xFF38F9FF, 0xFFFFFFFF), true, gemPrice = 1400, glowColorHex = 0x9938F9FF, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.THUNDER),
    SHOP_FX_LOTUS_SILK("Lụa Sen Hồng", "Lotus Silk", "Mua bằng 900 Gem", "Buy for 900 Gems", 0, listOf(0xFFF9A8D4, 0xFFF43F5E, 0xFFFDE68A), true, gemPrice = 900, glowColorHex = 0x88F9A8D4, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.PETALS),
    SHOP_FX_TOXIC_NEON("Axit Neon Xanh", "Toxic Neon", "Mua bằng 1.200 Gem", "Buy for 1,200 Gems", 0, listOf(0xFFA3E635, 0xFF22C55E, 0xFFFACC15), true, gemPrice = 1200, glowColorHex = 0x88A3E635, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.EMBER),
    SHOP_FX_TWILIGHT_INDIGO("Chạng Vạng Chàm", "Twilight Indigo", "Mua bằng 850 Gem", "Buy for 850 Gems", 0, listOf(0xFF818CF8, 0xFFC084FC, 0xFF38BDF8), true, gemPrice = 850, glowColorHex = 0x88818CF8, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.AURORA),
    SHOP_FX_CHAMPAGNE_FIZZ("Bọt Vàng Sâm Panh", "Champagne Fizz", "Mua bằng 1.050 Gem", "Buy for 1,050 Gems", 0, listOf(0xFFFEF3C7, 0xFFFCD34D, 0xFFFDE68A), true, gemPrice = 1050, glowColorHex = 0x88FCD34D, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_DRACULA_WINE("Rượu Vang Huyết", "Crimson Wine", "Mua bằng 1.350 Gem", "Buy for 1,350 Gems", 0, listOf(0xFF9F1239, 0xFFF43F5E, 0xFFFDA4AF), true, gemPrice = 1350, glowColorHex = 0x88F43F5E, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.EMBER),
    SHOP_FX_OCEAN_BREEZE("Gió Biển Xanh", "Ocean Breeze", "Mua bằng 550 Gem", "Buy for 550 Gems", 0, listOf(0xFF2DD4BF, 0xFF38BDF8, 0xFFBAE6FD), true, gemPrice = 550, glowColorHex = 0x772DD4BF, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.NONE),
    SHOP_FX_CYBER_PEACH("Đào Neon Tương Lai", "Cyber Peach", "Mua bằng 700 Gem", "Buy for 700 Gems", 0, listOf(0xFFFB923C, 0xFFF472B6, 0xFFFDE047), true, gemPrice = 700, glowColorHex = 0x77FB923C, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.SPARKLE),
    SHOP_FX_GALAXY_DUST("Bụi Thiên Hà", "Galaxy Stardust", "Mua bằng 2.300 Gem", "Buy for 2,300 Gems", 0, listOf(0xFF38F9FF, 0xFFA855F7, 0xFFF472B6, 0xFFFDE047), true, gemPrice = 2300, glowColorHex = 0xAAA855F7, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.PRISM),
    SHOP_FX_AUTUMN_MAPLE("Lá Phong Mùa Thu", "Autumn Maple", "Mua bằng 950 Gem", "Buy for 950 Gems", 0, listOf(0xFFEA580C, 0xFFF59E0B, 0xFFFDE047), true, gemPrice = 950, glowColorHex = 0x88EA580C, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.PETALS),
    SHOP_FX_SNOW_DIAMOND("Kim Cương Tuyết", "Snow Diamond", "Mua bằng 1.900 Gem", "Buy for 1,900 Gems", 0, listOf(0xFFFFFFFF, 0xFFE0F2FE, 0xFF7DD3FC, 0xFFC084FC), true, gemPrice = 1900, glowColorHex = 0xAA7DD3FC, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.SNOWFALL),
    SHOP_FX_THUNDER_RUBY("Hồng Ngọc Sấm Sét", "Thunder Ruby", "Mua bằng 1.600 Gem", "Buy for 1,600 Gems", 0, listOf(0xFFFF1744, 0xFFFACC15, 0xFFFFFFFF), true, gemPrice = 1600, glowColorHex = 0x99FF1744, rarity = CosmeticRarity.EPIC, vfxStyle = NameVfxStyle.THUNDER),
    SHOP_FX_VELVET_MOCHA("Cà Phê Nhung Ấm", "Velvet Mocha", "Mua bằng 450 Gem", "Buy for 450 Gems", 0, listOf(0xFFD6B588, 0xFFFDE68A, 0xFFA16207), false, gemPrice = 450, glowColorHex = 0x66D6B588, rarity = CosmeticRarity.RARE, vfxStyle = NameVfxStyle.NONE),
    SHOP_FX_HOLO_OPAL("Ngọc Opal Cầu Vồng", "Holo Opal", "Mua bằng 2.500 Gem", "Buy for 2,500 Gems", 0, listOf(0xFF67E8F9, 0xFFF9A8D4, 0xFFFEF08A, 0xFFC4B5FD), true, gemPrice = 2500, glowColorHex = 0xAA67E8F9, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.PRISM),
    SHOP_FX_CELESTIAL_DAWN("Bình Minh Thiên Giới", "Celestial Dawn", "Mua bằng 2.600 Gem", "Buy for 2,600 Gems", 0, listOf(0xFFFFFFFF, 0xFFFDE047, 0xFF38F9FF, 0xFFF472B6), true, gemPrice = 2600, glowColorHex = 0xAAFDE047, rarity = CosmeticRarity.MYTHIC, vfxStyle = NameVfxStyle.AURORA);

    val isStoreItem: Boolean get() = gemPrice > 0
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun unlockHint(lang: AppLanguage): String = if (lang == AppLanguage.EN) unlockHintEn else unlockHint

    fun isUnlocked(totalListenSec: Int, ownedEffects: Set<String> = emptySet()): Boolean {
        if (name in ownedEffects) return true
        if (eventOnly || gachaPool) return false
        if (gemPrice > 0) return false
        return totalListenSec >= minListenMin * 60
    }
}

enum class NameFont(
    val label: String,
    val labelEn: String,
    val unlockHint: String,
    val unlockHintEn: String,
    val gemPrice: Int = 0,
    val rarity: CosmeticRarity = CosmeticRarity.BASIC,
    val scaleFactor: Float = 1.0f,
    val accentHex: Long = 0xFF94A3B8,
    val isLimit: Boolean = false,
    val eventOnly: Boolean = false,
    val gachaPool: Boolean = false,
    val seasonTag: String? = null,
    val baseFamilyKey: String = "default",
    val italic: Boolean = false,
    val letterSpacingSp: Float = 0f,
    val allCaps: Boolean = false,
) {
    DEFAULT("Mặc định", "Modern Sans", "Miễn phí", "Free", 0, CosmeticRarity.BASIC, 1.0f, 0xFF94A3B8, baseFamilyKey = "default"),
    ROYAL_SERIF("Hoàng Gia Serif", "Royal Serif", "Miễn phí", "Free", 0, CosmeticRarity.BASIC, 1.04f, 0xFFFFD54F, baseFamilyKey = "royal"),
    CYBER_TECH("Chiến Giáp Cyber", "Cyber Tech", "Miễn phí", "Free", 0, CosmeticRarity.BASIC, 1.0f, 0xFF38F9FF, baseFamilyKey = "cyber"),
    CALLIGRAPHY("Thư Pháp Bay Bổng", "Calligraphy", "Mua bằng 450 Gem", "Buy for 450 Gems", 450, CosmeticRarity.RARE, 1.05f, 0xFFFF85B3, baseFamilyKey = "calli"),
    PIXEL_RETRO("Pixel Retro 8-Bit", "Retro Pixel", "Mua bằng 500 Gem", "Buy for 500 Gems", 500, CosmeticRarity.RARE, 1.22f, 0xFF1ED760, baseFamilyKey = "pixel"),
    STREET_BOLD("Đường Phố Nổi Bật", "Street Block", "Mua bằng 550 Gem", "Buy for 550 Gems", 550, CosmeticRarity.RARE, 0.92f, 0xFFFF9100, baseFamilyKey = "street"),
    STENCIL_TACTICAL("Quân Sự Stencil", "Tactical Stencil", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.EPIC, 0.98f, 0xFFC084FC, baseFamilyKey = "stencil"),
    RETRO_SCRIPT("Cổ Điển Quyến Rũ", "Vintage Script", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.06f, 0xFFFF4D6D, baseFamilyKey = "script"),
    // --- Font Tên Giáng Sinh 2026 LIMIT ---
    XMAS_2026_ROYAL("Noel Hoàng Gia 2026", "Noel Royal 2026", "Sự kiện Giáng Sinh 2026 · LIMIT", "Christmas 2026 Event · LIMIT", 0, CosmeticRarity.LEGENDARY, 1.08f, 0xFFFDE047, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "royal", letterSpacingSp = 1.2f),
    // --- 13 Font Tên Gacha gốc ---
    GACHA_FONT_SOVEREIGN("Đế Vương Cổ Điển", "Sovereign Display", "Gacha Font Tên (Thần Thoại)", "Name Style Gacha (Mythic)", 0, CosmeticRarity.MYTHIC, 1.12f, 0xFFFF4D6D, gachaPool = true, baseFamilyKey = "royal", letterSpacingSp = 1.8f, allCaps = true),
    GACHA_FONT_PHANTOM_SCRIPT("Thư Pháp Hoàng Hôn", "Phantom Calligraphy", "Gacha Font Tên (Huyền Thoại)", "Name Style Gacha (Legendary)", 0, CosmeticRarity.LEGENDARY, 1.12f, 0xFFFFB300, gachaPool = true, baseFamilyKey = "calli", letterSpacingSp = 0.5f),
    GACHA_FONT_MECHA_APEX("Chiến Giáp Apex", "Apex Mecha Cyber", "Gacha Font Tên (Huyền Thoại)", "Name Style Gacha (Legendary)", 0, CosmeticRarity.LEGENDARY, 1.04f, 0xFF38F9FF, gachaPool = true, baseFamilyKey = "cyber", letterSpacingSp = 1.4f, allCaps = true),
    GACHA_FONT_STENCIL_OPS("Chiến Thuật Stencil", "Ops Stencil", "Gacha Font Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, CosmeticRarity.EPIC, 1.0f, 0xFFC084FC, gachaPool = true, baseFamilyKey = "stencil", letterSpacingSp = 1.1f),
    GACHA_FONT_VINTAGE_INK("Cổ Điển Mực Nho", "Vintage Ink Script", "Gacha Font Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, CosmeticRarity.EPIC, 1.08f, 0xFFF472B6, gachaPool = true, baseFamilyKey = "script"),
    GACHA_FONT_STREET_TAG("Đường Phố Graffiti", "Street Block Pro", "Gacha Font Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, CosmeticRarity.EPIC, 0.96f, 0xFFFB923C, gachaPool = true, baseFamilyKey = "street", letterSpacingSp = 0.6f),
    GACHA_FONT_PIXEL_HERO("Pixel 8-Bit Arcade", "8-Bit Hero", "Gacha Font Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, CosmeticRarity.EPIC, 1.18f, 0xFF34D399, gachaPool = true, baseFamilyKey = "pixel"),
    GACHA_FONT_EDITORIAL("Tạp Chí Editorial", "Editorial Serif", "Gacha Font Tên (Sử Thi)", "Name Style Gacha (Epic)", 0, CosmeticRarity.EPIC, 1.05f, 0xFFE2E8F0, gachaPool = true, baseFamilyKey = "serif", italic = true, letterSpacingSp = 0.5f),
    GACHA_FONT_MONO_CODE("Code Mono", "Code Mono", "Gacha Font Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, CosmeticRarity.UNCOMMON, 0.96f, 0xFF34D399, gachaPool = true, baseFamilyKey = "mono", letterSpacingSp = 0.6f),
    GACHA_FONT_ROUND_SOFT("Bo Tròn Mềm", "Soft Rounded", "Gacha Font Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, CosmeticRarity.UNCOMMON, 1.02f, 0xFF34D399, gachaPool = true, baseFamilyKey = "sans"),
    GACHA_FONT_CONDENSED_PRO("Cao Gọn Pro", "Condensed Pro", "Gacha Font Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, CosmeticRarity.UNCOMMON, 1.04f, 0xFF34D399, gachaPool = true, baseFamilyKey = "sans", letterSpacingSp = 0.6f),
    GACHA_FONT_ITALIC_LUX("Nghiêng Thanh Thoát", "Sleek Italic", "Gacha Font Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, CosmeticRarity.UNCOMMON, 1.02f, 0xFF34D399, gachaPool = true, baseFamilyKey = "serif", italic = true),
    GACHA_FONT_WIDE_CLEAN("Rộng Tối Giản", "Clean Wide", "Gacha Font Tên (Phổ Thông)", "Name Style Gacha (Uncommon)", 0, CosmeticRarity.UNCOMMON, 0.94f, 0xFF34D399, gachaPool = true, baseFamilyKey = "sans", letterSpacingSp = 1.6f),

    // --- 15 FONT TÊN GIÁNG SINH 2026 ĐÃ ĐÓNG BỂ (giữ lại cho người đã sở hữu) ---
    XMAS_GACHA_FONT_NORTH_STAR("Bắc Đẩu Hoàng Kim", "North Star Imperial", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.MYTHIC, 1.12f, 0xFFFDE047, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "royal", letterSpacingSp = 2.0f, allCaps = true),
    XMAS_GACHA_FONT_FROST_CALLI("Thư Pháp Sương Tuyết", "Frostbite Calligraphy", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.LEGENDARY, 1.12f, 0xFF7DD3FC, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "calli", italic = true, letterSpacingSp = 0.6f),
    XMAS_GACHA_FONT_SLEIGH_SCRIPT("Chữ Ký Đêm Noel", "Santa Sleigh Script", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.LEGENDARY, 1.10f, 0xFFEF4444, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "script", letterSpacingSp = 0.5f),
    XMAS_GACHA_FONT_GLACIER_TECH("Băng Giáp Cyber", "Glacier Cyber", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.EPIC, 1.02f, 0xFF38F9FF, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "cyber", letterSpacingSp = 1.3f, allCaps = true),
    XMAS_GACHA_FONT_PINE_STENCIL("Rừng Thông Stencil", "Alpine Stencil", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.EPIC, 1.0f, 0xFF34D399, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "stencil", letterSpacingSp = 1.2f, allCaps = true),
    XMAS_GACHA_FONT_CANDY_BLOCK("Kẹo Gậy Nổi Bật", "Candy Cane Block", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.EPIC, 0.96f, 0xFFFB7185, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "street", letterSpacingSp = 0.7f),
    XMAS_GACHA_FONT_WINTER_PIXEL("Tuyết Rơi 8-Bit", "Winter 8-Bit", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.EPIC, 1.20f, 0xFFBAE6FD, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "pixel", letterSpacingSp = 0.5f),
    XMAS_GACHA_FONT_AURORA_SERIF("Cực Quang Cổ Điển", "Aurora Editorial", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.EPIC, 1.06f, 0xFF2EE6A6, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "royal", italic = true, letterSpacingSp = 0.8f),
    XMAS_GACHA_FONT_NOEL_GOTHIC("Giáng Sinh Gothic", "Noel Gothic", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.EPIC, 1.04f, 0xFFC084FC, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "serif", letterSpacingSp = 1.4f, allCaps = true),
    XMAS_GACHA_FONT_SNOW_MONO("Bông Tuyết Mono", "Snowflake Mono", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.UNCOMMON, 0.96f, 0xFFE0F2FE, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "mono", letterSpacingSp = 0.9f),
    XMAS_GACHA_FONT_COCOA_SOFT("Ca Cao Ấm Áp", "Warm Cocoa Sans", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.UNCOMMON, 1.02f, 0xFFFDBA74, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "sans", letterSpacingSp = 0.4f),
    XMAS_GACHA_FONT_HOLLY_ITALIC("Nhựa Ruồi Thanh Mảnh", "Holly Italic", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.UNCOMMON, 1.04f, 0xFF4ADE80, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "serif", italic = true, letterSpacingSp = 0.5f),
    XMAS_GACHA_FONT_ICICLE_SLIM("Băng Nhọn Cao Gọn", "Icicle Condensed", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.UNCOMMON, 1.02f, 0xFF93C5FD, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "sans", allCaps = true, letterSpacingSp = 0.8f),
    XMAS_GACHA_FONT_CHIME_WIDE("Chuông Ngân Thưa", "Jingle Wide", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.UNCOMMON, 0.94f, 0xFFFDE68A, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "sans", letterSpacingSp = 1.9f),
    XMAS_GACHA_FONT_HEARTH_SERIF("Lò Sưởi Cổ Điển", "Hearth Serif", "Giáng Sinh 2026 · Đã kết thúc", "Christmas 2026 · Retired", 0, CosmeticRarity.UNCOMMON, 1.04f, 0xFFFB923C, isLimit = true, eventOnly = true, gachaPool = false, seasonTag = "LIMIT · Đông 2026", baseFamilyKey = "serif", letterSpacingSp = 0.6f),

    // --- FONT TÊN TẾT ĐINH MÙI 2027 (Shop Sự Kiện + 8 Font Máy Quay Tết · LIMIT Xuân 2027) ---
    TET_2027_CALLIGRAPHY("Thư Pháp Ông Đồ 2027", "Spring Calligraphy 2027", "Sự kiện Tết 2027 · LIMIT", "Lunar New Year 2027 · LIMIT", 0, CosmeticRarity.LEGENDARY, 1.12f, 0xFFE5B85B, isLimit = true, eventOnly = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "calli", italic = true, letterSpacingSp = 0.6f),
    TET_GACHA_FONT_ONG_DO("Mực Tàu Giấy Đỏ", "Master Calligrapher", "Máy Quay Tết 2027 (Thần Thoại)", "Tet 2027 Gacha (Mythic)", 0, CosmeticRarity.MYTHIC, 1.14f, 0xFFE5B85B, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "calli", letterSpacingSp = 1.1f),
    TET_GACHA_FONT_AN_TRIEN("Ấn Triện Hoàng Gia", "Imperial Seal Caps", "Máy Quay Tết 2027 (Thần Thoại)", "Tet 2027 Gacha (Mythic)", 0, CosmeticRarity.MYTHIC, 1.10f, 0xFFC8281E, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "royal", letterSpacingSp = 2.0f, allCaps = true),
    TET_GACHA_FONT_HOANG_CUNG("Kinh Thành Cổ Tự", "Palace Editorial", "Máy Quay Tết 2027 (Huyền Thoại)", "Tet 2027 Gacha (Legendary)", 0, CosmeticRarity.LEGENDARY, 1.08f, 0xFFFACC15, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "royal", italic = true, letterSpacingSp = 0.9f),
    TET_GACHA_FONT_SON_MAI("Sơn Mài Khắc Chữ", "Lacquer Script", "Máy Quay Tết 2027 (Huyền Thoại)", "Tet 2027 Gacha (Legendary)", 0, CosmeticRarity.LEGENDARY, 1.10f, 0xFFEF4444, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "script", letterSpacingSp = 0.5f),
    TET_GACHA_FONT_PHAO_HOA("Pháo Hoa Khai Hội", "Firework Stencil", "Máy Quay Tết 2027 (Sử Thi)", "Tet 2027 Gacha (Epic)", 0, CosmeticRarity.EPIC, 1.02f, 0xFFF97316, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "stencil", letterSpacingSp = 1.3f, allCaps = true),
    TET_GACHA_FONT_MAI_VANG("Mai Vàng Thanh Nét", "Apricot Serif", "Máy Quay Tết 2027 (Sử Thi)", "Tet 2027 Gacha (Epic)", 0, CosmeticRarity.EPIC, 1.06f, 0xFFFEF08A, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "serif", italic = true, letterSpacingSp = 0.7f),
    TET_GACHA_FONT_XUAN_THU("Xuân Thu Tối Giản", "Spring Mono", "Máy Quay Tết 2027 (Phổ Thông)", "Tet 2027 Gacha (Uncommon)", 0, CosmeticRarity.UNCOMMON, 0.98f, 0xFFF4ECE0, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "mono", letterSpacingSp = 1.0f),
    TET_GACHA_FONT_DINH_MUI("Đinh Mùi 2027 Wide", "Spring 2027 Wide", "Máy Quay Tết 2027 (Phổ Thông)", "Tet 2027 Gacha (Uncommon)", 0, CosmeticRarity.UNCOMMON, 0.96f, 0xFFE5B85B, isLimit = true, gachaPool = true, seasonTag = "LIMIT · Xuân 2027", baseFamilyKey = "sans", letterSpacingSp = 1.8f, allCaps = true),

    // --- 35 FONT TÊN CỬA HÀNG MỚI ---
    SHOP_FONT_IMPERIAL_CAPS("Hoàng Đế In Hoa", "Imperial Caps", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.06f, 0xFFFACC15, baseFamilyKey = "royal", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_VELVET_SCRIPT("Nhung Lụa Thư Pháp", "Velvet Script", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.08f, 0xFFF472B6, baseFamilyKey = "script", italic = true, letterSpacingSp = 0.5f),
    SHOP_FONT_NEON_GRID("Lưới Neon Cyber", "Neon Grid", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.RARE, 1.0f, 0xFF38F9FF, baseFamilyKey = "cyber", letterSpacingSp = 1.5f),
    SHOP_FONT_ARCADE_PRO("Game Thùng Pro", "Arcade Pro", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.24f, 0xFF4ADE80, baseFamilyKey = "pixel", allCaps = true),
    SHOP_FONT_GRAFFITI_WAVE("Sóng Graffiti", "Graffiti Wave", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 0.96f, 0xFFFB923C, baseFamilyKey = "street", italic = true, letterSpacingSp = 0.6f),
    SHOP_FONT_SPEC_OPS("Đặc Nhiệm Ops", "Spec Ops", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.0f, 0xFFA855F7, baseFamilyKey = "stencil", letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_BRUSH_ZEN("Thiền Bút Lông", "Zen Brush", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.10f, 0xFF6EE7B7, baseFamilyKey = "calli", letterSpacingSp = 0.7f),
    SHOP_FONT_VOGUE_ITALIC("Tạp Chí Vogue", "Vogue Italic", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.RARE, 1.06f, 0xFFE2E8F0, baseFamilyKey = "serif", italic = true, letterSpacingSp = 1.0f),
    SHOP_FONT_TERMINAL_DEV("Terminal Lập Trình", "Dev Terminal", "Mua bằng 450 Gem", "Buy for 450 Gems", 450, CosmeticRarity.RARE, 0.95f, 0xFF22C55E, baseFamilyKey = "mono", letterSpacingSp = 0.8f),
    SHOP_FONT_ULTRA_WIDE("Siêu Rộng Điện Ảnh", "Cinema Wide", "Mua bằng 600 Gem", "Buy for 600 Gems", 600, CosmeticRarity.RARE, 0.92f, 0xFF93C5FD, baseFamilyKey = "sans", letterSpacingSp = 2.4f, allCaps = true),
    SHOP_FONT_CROWN_SERIF("Vương Miện Cổ", "Crown Serif", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.LEGENDARY, 1.10f, 0xFFFDE047, baseFamilyKey = "royal", italic = true, letterSpacingSp = 0.9f),
    SHOP_FONT_MECHA_ITALIC("Cơ Giáp Tốc Độ", "Mecha Speed", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.02f, 0xFF22D3EE, baseFamilyKey = "cyber", italic = true, letterSpacingSp = 1.1f),
    SHOP_FONT_INK_POET("Thi Nhân Mực Tàu", "Ink Poet", "Mua bằng 1.050 Gem", "Buy for 1,050 Gems", 1050, CosmeticRarity.LEGENDARY, 1.12f, 0xFFFDA4AF, baseFamilyKey = "calli", italic = true, letterSpacingSp = 0.4f),
    SHOP_FONT_PIXEL_MINI("Pixel Gọn Nhẹ", "Mini Pixel", "Mua bằng 550 Gem", "Buy for 550 Gems", 550, CosmeticRarity.RARE, 1.10f, 0xFF38BDF8, baseFamilyKey = "pixel", letterSpacingSp = 0.9f),
    SHOP_FONT_URBAN_CAPS("Đô Thị Khối Lớn", "Urban Block", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.RARE, 0.94f, 0xFFF97316, baseFamilyKey = "street", letterSpacingSp = 1.0f, allCaps = true),
    SHOP_FONT_ARMOR_WIDE("Thiết Giáp Rộng", "Armor Wide", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 0.96f, 0xFFC084FC, baseFamilyKey = "stencil", letterSpacingSp = 2.0f),
    SHOP_FONT_LOVE_LETTER("Thư Tình Cổ Điển", "Love Letter", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.10f, 0xFFFF85B3, baseFamilyKey = "script", letterSpacingSp = 0.8f),
    SHOP_FONT_CINEMA_TITLE("Tiêu Đề Phim Ảnh", "Cinema Title", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.02f, 0xFFFDE68A, baseFamilyKey = "serif", letterSpacingSp = 2.2f, allCaps = true),
    SHOP_FONT_MATRIX_MONO("Ma Trận Số", "Matrix Mono", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.RARE, 0.96f, 0xFF10B981, baseFamilyKey = "mono", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_MINIMAL_AIR("Tối Giản Thanh Thoát", "Minimal Air", "Mua bằng 350 Gem", "Buy for 350 Gems", 350, CosmeticRarity.RARE, 0.98f, 0xFFCBD5E1, baseFamilyKey = "sans", letterSpacingSp = 1.4f),
    SHOP_FONT_BAROQUE_GOLD("Baroque Hoàng Kim", "Baroque Gold", "Mua bằng 1.350 Gem", "Buy for 1,350 Gems", 1350, CosmeticRarity.LEGENDARY, 1.12f, 0xFFEAB308, baseFamilyKey = "royal", letterSpacingSp = 1.1f),
    SHOP_FONT_SYNTH_84("Synthwave 1984", "Synthwave 84", "Mua bằng 1.150 Gem", "Buy for 1,150 Gems", 1150, CosmeticRarity.LEGENDARY, 1.04f, 0xFFFF2E93, baseFamilyKey = "cyber", italic = true, letterSpacingSp = 1.7f, allCaps = true),
    SHOP_FONT_SILK_BRUSH("Lụa Bút Hoa", "Silk Brush", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.08f, 0xFFE879F9, baseFamilyKey = "calli", letterSpacingSp = 1.1f),
    SHOP_FONT_CHIPTUNE_CAPS("Chiptune 16-Bit", "Chiptune 16-Bit", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.RARE, 1.18f, 0xFFFACC15, baseFamilyKey = "pixel", letterSpacingSp = 1.2f, allCaps = true),
    SHOP_FONT_SKATE_BOLD("Trượt Ván Đường Phố", "Skate Bold", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 0.98f, 0xFFEF4444, baseFamilyKey = "street", italic = true),
    SHOP_FONT_BUNKER_OPS("Hầm Trú Ẩn Stencil", "Bunker Stencil", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.02f, 0xFF94A3B8, baseFamilyKey = "stencil", italic = true, letterSpacingSp = 0.8f),
    SHOP_FONT_CAFE_SCRIPT("Quán Cà Phê Paris", "Paris Cafe Script", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.08f, 0xFFFDBA74, baseFamilyKey = "script", letterSpacingSp = 0.4f),
    SHOP_FONT_MAGAZINE_LUX("Ấn Phẩm Sang Trọng", "Luxury Magazine", "Mua bằng 1.000 Gem", "Buy for 1,000 Gems", 1000, CosmeticRarity.EPIC, 1.08f, 0xFFF8FAFC, baseFamilyKey = "serif", letterSpacingSp = 1.5f),
    SHOP_FONT_HACKER_ITALIC("Hacker Nghiêng", "Cyber Hacker", "Mua bằng 600 Gem", "Buy for 600 Gems", 600, CosmeticRarity.RARE, 0.98f, 0xFF2EE6A6, baseFamilyKey = "mono", italic = true, letterSpacingSp = 0.7f),
    SHOP_FONT_NORDIC_CLEAN("Bắc Âu Tối Giản", "Nordic Clean", "Mua bằng 450 Gem", "Buy for 450 Gems", 450, CosmeticRarity.RARE, 1.0f, 0xFF7DD3FC, baseFamilyKey = "sans", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_OPERA_ROYAL("Nhà Hát Opera", "Opera Royal", "Mua bằng 1.450 Gem", "Buy for 1,450 Gems", 1450, CosmeticRarity.LEGENDARY, 1.14f, 0xFFFDE047, baseFamilyKey = "royal", letterSpacingSp = 2.2f, allCaps = true),
    SHOP_FONT_CYBER_WIDE("Tương Lai Rộng", "Cyber Horizon", "Mua bằng 1.250 Gem", "Buy for 1,250 Gems", 1250, CosmeticRarity.LEGENDARY, 0.96f, 0xFF00F5D4, baseFamilyKey = "cyber", letterSpacingSp = 2.2f, allCaps = true),
    SHOP_FONT_SAKURA_INK("Mực Hoa Anh Đào", "Sakura Calligraphy", "Mua bằng 1.200 Gem", "Buy for 1,200 Gems", 1200, CosmeticRarity.LEGENDARY, 1.14f, 0xFFFF85B3, baseFamilyKey = "calli", letterSpacingSp = 0.6f),
    SHOP_FONT_RETRO_ARCADE("Huyền Thoại 8-Bit", "Legend 8-Bit", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.EPIC, 1.26f, 0xFFA78BFA, baseFamilyKey = "pixel", letterSpacingSp = 0.8f),
    SHOP_FONT_TITAN_BLOCK("Khối Titan Khổng Lồ", "Titan Block", "Mua bằng 1.600 Gem", "Buy for 1,600 Gems", 1600, CosmeticRarity.LEGENDARY, 1.04f, 0xFFFF4D6D, baseFamilyKey = "street", letterSpacingSp = 1.3f, allCaps = true),

    // --- 100 FONT TÊN MỞ RỘNG MỚI (12 BỘ CHỮ TTF MỚI + 100 PHONG CÁCH RIÊNG BIỆT) ---
    SHOP_FONT_BEBAS_CINEMA("Áp Phích Điện Ảnh", "Cinema Poster", "Mua bằng 550 Gem", "Buy for 550 Gems", 550, CosmeticRarity.RARE, 1.16f, 0xFFF8FAFC, baseFamilyKey = "bebas", letterSpacingSp = 1.2f, allCaps = true),
    SHOP_FONT_BEBAS_NOIR("Đêm Noir Cao Mảnh", "Noir Tall", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.RARE, 1.18f, 0xFFE2E8F0, baseFamilyKey = "bebas", letterSpacingSp = 2.0f, allCaps = true),
    SHOP_FONT_BEBAS_CRIMSON("Đỏ Son Màn Ảnh", "Crimson Premiere", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.18f, 0xFFEF4444, baseFamilyKey = "bebas", italic = true, letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_BEBAS_GOLD("Oscar Hoàng Kim", "Golden Premiere", "Mua bằng 1.050 Gem", "Buy for 1,050 Gems", 1050, CosmeticRarity.LEGENDARY, 1.20f, 0xFFE5B85B, baseFamilyKey = "bebas", letterSpacingSp = 2.2f, allCaps = true),
    SHOP_FONT_BEBAS_DRIFT("Đua Xe Tokyo", "Tokyo Drift", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.16f, 0xFF38F9FF, baseFamilyKey = "bebas", italic = true, letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_BEBAS_VINYL("Bìa Đĩa 33 RPM", "Vinyl Sleeve", "Mua bằng 600 Gem", "Buy for 600 Gems", 600, CosmeticRarity.RARE, 1.14f, 0xFFF4ECE0, baseFamilyKey = "bebas", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_BEBAS_TITAN("Cột Trụ Titan", "Titan Pillar", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.20f, 0xFF94A3B8, baseFamilyKey = "bebas", letterSpacingSp = 0.8f, allCaps = true),
    SHOP_FONT_BEBAS_SOLAR("Ánh Nắng Cao Nguyên", "Solar Tall", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.15f, 0xFFFACC15, baseFamilyKey = "bebas", letterSpacingSp = 1.5f, allCaps = true),
    SHOP_FONT_BEBAS_SAKURA("Phố Xuân Tokyo", "Shibuya Tall", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.16f, 0xFFFDA4AF, baseFamilyKey = "bebas", letterSpacingSp = 1.7f, allCaps = true),
    SHOP_FONT_BEBAS_APEX("Đỉnh Cao Sân Khấu", "Apex Headline", "Mua bằng 1.200 Gem", "Buy for 1,200 Gems", 1200, CosmeticRarity.LEGENDARY, 1.22f, 0xFF2EE6A6, baseFamilyKey = "bebas", letterSpacingSp = 2.4f, allCaps = true),
    SHOP_FONT_ANTON_IMPACT("Tác Động Cực Đại", "Heavy Impact", "Mua bằng 600 Gem", "Buy for 600 Gems", 600, CosmeticRarity.RARE, 1.06f, 0xFFFFFFFF, baseFamilyKey = "anton", letterSpacingSp = 0.6f, allCaps = true),
    SHOP_FONT_ANTON_STAGE("Sân Khấu Rock", "Festival Stage", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.08f, 0xFFFF4D6D, baseFamilyKey = "anton", italic = true, letterSpacingSp = 1.0f, allCaps = true),
    SHOP_FONT_ANTON_BASS("Siêu Trầm Bass", "Sub Bass Heavy", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.08f, 0xFFA855F7, baseFamilyKey = "anton", letterSpacingSp = 0.8f, allCaps = true),
    SHOP_FONT_ANTON_MAGMA("Dung Nham Khối", "Magma Block", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.06f, 0xFFF97316, baseFamilyKey = "anton", letterSpacingSp = 1.2f, allCaps = true),
    SHOP_FONT_ANTON_STEEL("Thép Đúc Công Nghiệp", "Cast Steel", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.RARE, 1.04f, 0xFFCBD5E1, baseFamilyKey = "anton", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_ANTON_EMERALD("Ngọc Bích Đậm", "Emerald Slam", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.06f, 0xFF10B981, baseFamilyKey = "anton", letterSpacingSp = 0.9f, allCaps = true),
    SHOP_FONT_ANTON_VOLT("Sấm Sét Cao Áp", "High Voltage", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.LEGENDARY, 1.10f, 0xFFFDE047, baseFamilyKey = "anton", italic = true, letterSpacingSp = 1.3f, allCaps = true),
    SHOP_FONT_ANTON_OBSIDIAN("Hắc Diện Đậm", "Obsidian Press", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.05f, 0xFFE4E4E7, baseFamilyKey = "anton", letterSpacingSp = 0.5f),
    SHOP_FONT_ANTON_NEON("Biển Hiệu Đêm", "Neon Billboard", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.08f, 0xFF22D3EE, baseFamilyKey = "anton", letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_ANTON_CROWN("Đế Chế Sân Khấu", "Stage Monarch", "Mua bằng 1.350 Gem", "Buy for 1,350 Gems", 1350, CosmeticRarity.LEGENDARY, 1.12f, 0xFFE5B85B, baseFamilyKey = "anton", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_PRATA_ATELIER("Xưởng May Paris", "Paris Atelier", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.08f, 0xFFF4ECE0, baseFamilyKey = "prata", letterSpacingSp = 1.0f),
    SHOP_FONT_PRATA_VOGUE("Bìa Tạp Chí Đen", "Editorial Noir", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.10f, 0xFFFFFFFF, baseFamilyKey = "prata", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_PRATA_SILK("Lụa Sâm Panh", "Champagne Silk", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.LEGENDARY, 1.10f, 0xFFFDE68A, baseFamilyKey = "prata", italic = true, letterSpacingSp = 1.2f),
    SHOP_FONT_PRATA_ROSE("Hoa Hồng Nhung", "Velvet Rose Serif", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.08f, 0xFFFDA4AF, baseFamilyKey = "prata", italic = true, letterSpacingSp = 0.8f),
    SHOP_FONT_PRATA_IVORY("Ngà Voi Cổ Điển", "Archival Ivory", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.06f, 0xFFE7E5E4, baseFamilyKey = "prata", letterSpacingSp = 1.5f, allCaps = true),
    SHOP_FONT_PRATA_OPAL("Ngọc Trai Sáng", "Opal Grace", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.08f, 0xFFBAE6FD, baseFamilyKey = "prata", letterSpacingSp = 1.1f),
    SHOP_FONT_PRATA_JADE("Phỉ Thúy Cung Đình", "Imperial Jade", "Mua bằng 1.200 Gem", "Buy for 1,200 Gems", 1200, CosmeticRarity.LEGENDARY, 1.12f, 0xFF34D399, baseFamilyKey = "prata", letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_PRATA_SCARLET("Son Môi Cổ Điển", "Scarlet Muse", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.08f, 0xFFFB7185, baseFamilyKey = "prata", italic = true, letterSpacingSp = 1.3f, allCaps = true),
    SHOP_FONT_PRATA_MOON("Ánh Trăng Sắc Nét", "Moonlight Serif", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.08f, 0xFFC4B5FD, baseFamilyKey = "prata", letterSpacingSp = 0.9f),
    SHOP_FONT_PRATA_HAUTE("Thời Trang Thượng Lưu", "Haute Couture", "Mua bằng 1.550 Gem", "Buy for 1,550 Gems", 1550, CosmeticRarity.MYTHIC, 1.14f, 0xFFE5B85B, baseFamilyKey = "prata", letterSpacingSp = 2.2f, allCaps = true),
    SHOP_FONT_YESEVA_SONATA("Bản Sonata Cổ", "Vintage Sonata", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.08f, 0xFFFEF3C7, baseFamilyKey = "yeseva", letterSpacingSp = 0.6f),
    SHOP_FONT_YESEVA_CHATEAU("Lâu Đài Mùa Thu", "Autumn Chateau", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.08f, 0xFFFDBA74, baseFamilyKey = "yeseva", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_YESEVA_ORCHID("Lan Hồ Điệp", "Velvet Orchid", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.08f, 0xFFE879F9, baseFamilyKey = "yeseva", italic = true, letterSpacingSp = 0.8f),
    SHOP_FONT_YESEVA_NOCTURNE("Dạ Khúc Trầm", "Midnight Nocturne", "Mua bằng 1.050 Gem", "Buy for 1,050 Gems", 1050, CosmeticRarity.LEGENDARY, 1.10f, 0xFF93C5FD, baseFamilyKey = "yeseva", letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_YESEVA_TEA("Trà Chiều Luân Đôn", "London Tea", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.06f, 0xFFD6D3D1, baseFamilyKey = "yeseva", letterSpacingSp = 0.7f),
    SHOP_FONT_YESEVA_AMBER("Hổ Phách Hoàng Hôn", "Sunset Amber", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.08f, 0xFFF59E0B, baseFamilyKey = "yeseva", italic = true, letterSpacingSp = 1.2f),
    SHOP_FONT_YESEVA_PEONY("Mẫu Đơn Đỏ", "Crimson Peony", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.LEGENDARY, 1.10f, 0xFFF43F5E, baseFamilyKey = "yeseva", letterSpacingSp = 1.5f, allCaps = true),
    SHOP_FONT_YESEVA_MINT("Bạc Hà Cổ Điển", "Mint Parlour", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.RARE, 1.06f, 0xFF6EE7B7, baseFamilyKey = "yeseva", letterSpacingSp = 0.9f),
    SHOP_FONT_YESEVA_SYMPHONY("Giao Hưởng Thính Phòng", "Chamber Symphony", "Mua bằng 1.250 Gem", "Buy for 1,250 Gems", 1250, CosmeticRarity.LEGENDARY, 1.12f, 0xFFFDE047, baseFamilyKey = "yeseva", letterSpacingSp = 1.9f, allCaps = true),
    SHOP_FONT_YESEVA_EMPRESS("Nữ Hoàng Đêm Tiệc", "Gala Empress", "Mua bằng 1.650 Gem", "Buy for 1,650 Gems", 1650, CosmeticRarity.MYTHIC, 1.14f, 0xFFFDA4AF, baseFamilyKey = "yeseva", italic = true, letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_ALFA_WESTERN("Cao Bồi Viễn Tây", "Frontier Slab", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.02f, 0xFFFDBA74, baseFamilyKey = "alfaslab", letterSpacingSp = 0.6f, allCaps = true),
    SHOP_FONT_ALFA_PRESS("Bản In Báo Cũ", "Letterpress Bold", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.RARE, 1.00f, 0xFFF4ECE0, baseFamilyKey = "alfaslab", letterSpacingSp = 0.8f),
    SHOP_FONT_ALFA_BRASS("Kèn Đồng Jazz", "Jazz Brass", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.02f, 0xFFE5B85B, baseFamilyKey = "alfaslab", letterSpacingSp = 1.1f, allCaps = true),
    SHOP_FONT_ALFA_RUBY("Hồng Ngọc Nặng", "Ruby Slab", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.02f, 0xFFEF4444, baseFamilyKey = "alfaslab", italic = true, letterSpacingSp = 0.9f, allCaps = true),
    SHOP_FONT_ALFA_FOREST("Rừng Thông Cổ", "Timber Slab", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.00f, 0xFF34D399, baseFamilyKey = "alfaslab", letterSpacingSp = 0.7f),
    SHOP_FONT_ALFA_CHROME("Crôm Cổ Điển", "Vintage Chrome", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.02f, 0xFFE2E8F0, baseFamilyKey = "alfaslab", letterSpacingSp = 1.3f, allCaps = true),
    SHOP_FONT_ALFA_BLUES("Đêm Nhạc Blues", "Midnight Blues", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.04f, 0xFF60A5FA, baseFamilyKey = "alfaslab", italic = true, letterSpacingSp = 1.0f),
    SHOP_FONT_ALFA_COPPER("Đồng Đỏ Thủ Công", "Forged Copper", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.02f, 0xFFFB923C, baseFamilyKey = "alfaslab", letterSpacingSp = 1.2f, allCaps = true),
    SHOP_FONT_ALFA_CHAMP("Nhà Vô Địch", "Heavyweight Champ", "Mua bằng 1.150 Gem", "Buy for 1,150 Gems", 1150, CosmeticRarity.LEGENDARY, 1.06f, 0xFFFACC15, baseFamilyKey = "alfaslab", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_ALFA_ROYAL("Hoàng Gia Đúc Nổi", "Emboss Royal", "Mua bằng 1.450 Gem", "Buy for 1,450 Gems", 1450, CosmeticRarity.LEGENDARY, 1.06f, 0xFFFDF3D7, baseFamilyKey = "alfaslab", letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_ARCHIVO_SWISS("Thụy Sĩ Hiện Đại", "Swiss Grotesk", "Mua bằng 550 Gem", "Buy for 550 Gems", 550, CosmeticRarity.RARE, 1.02f, 0xFFFAFAFA, baseFamilyKey = "archivo", letterSpacingSp = 0.6f, allCaps = true),
    SHOP_FONT_ARCHIVO_STUDIO("Phòng Thu Master", "Studio Master", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.02f, 0xFF2EE6A6, baseFamilyKey = "archivo", letterSpacingSp = 1.2f, allCaps = true),
    SHOP_FONT_ARCHIVO_METRO("Tàu Điện Đô Thị", "Metro Bold", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.RARE, 1.00f, 0xFF38BDF8, baseFamilyKey = "archivo", letterSpacingSp = 0.9f),
    SHOP_FONT_ARCHIVO_RACE("Đường Đua F1", "Grand Prix", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.04f, 0xFFEF4444, baseFamilyKey = "archivo", italic = true, letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_ARCHIVO_MONO("Đơn Sắc Tối Giản", "Monolith Sans", "Mua bằng 600 Gem", "Buy for 600 Gems", 600, CosmeticRarity.RARE, 1.00f, 0xFFD4D4D8, baseFamilyKey = "archivo", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_ARCHIVO_ACID("Axit Chanh Neon", "Acid Lime", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.04f, 0xFFA3E635, baseFamilyKey = "archivo", italic = true, letterSpacingSp = 1.0f, allCaps = true),
    SHOP_FONT_ARCHIVO_CLUB("Sàn Nhạc Đêm", "Underground Club", "Mua bằng 1.000 Gem", "Buy for 1,000 Gems", 1000, CosmeticRarity.EPIC, 1.06f, 0xFFF472B6, baseFamilyKey = "archivo", letterSpacingSp = 1.5f, allCaps = true),
    SHOP_FONT_ARCHIVO_PRIME("Ấn Bản Đặc Biệt", "Prime Edition", "Mua bằng 1.250 Gem", "Buy for 1,250 Gems", 1250, CosmeticRarity.LEGENDARY, 1.06f, 0xFFFDE047, baseFamilyKey = "archivo", letterSpacingSp = 2.0f, allCaps = true),
    SHOP_FONT_BANGERS_COMIC("Truyện Tranh Pop", "Pop Comic", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.RARE, 1.18f, 0xFFFACC15, baseFamilyKey = "bangers", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_BANGERS_HERO("Siêu Anh Hùng", "Hero Action", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.20f, 0xFFEF4444, baseFamilyKey = "bangers", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_BANGERS_ZAP("Tia Chớp Zap!", "Electric Zap", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.18f, 0xFF38F9FF, baseFamilyKey = "bangers", letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_BANGERS_MANGA("Bìa Manga Nóng", "Shonen Burst", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.20f, 0xFFFB923C, baseFamilyKey = "bangers", letterSpacingSp = 1.5f, allCaps = true),
    SHOP_FONT_BANGERS_PUNK("Pop Punk 2000", "Pop Punk", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.16f, 0xFFFF4D8D, baseFamilyKey = "bangers", letterSpacingSp = 1.3f, allCaps = true),
    SHOP_FONT_BANGERS_SLIME("Xanh Độc Đáo", "Toxic Pop", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.16f, 0xFF4ADE80, baseFamilyKey = "bangers", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_BANGERS_ARCADE("Nổ Hũ Siêu Cấp", "Mega Boom", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.LEGENDARY, 1.22f, 0xFFFDE047, baseFamilyKey = "bangers", letterSpacingSp = 2.0f, allCaps = true),
    SHOP_FONT_BANGERS_COSMIC("Truyện Ngân Hà", "Cosmic Comic", "Mua bằng 1.250 Gem", "Buy for 1,250 Gems", 1250, CosmeticRarity.LEGENDARY, 1.20f, 0xFFC084FC, baseFamilyKey = "bangers", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_SEDGWICK_TAG("Chữ Ký Tường Phố", "Street Tag", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.14f, 0xFFFFFFFF, baseFamilyKey = "sedgwick", letterSpacingSp = 0.8f),
    SHOP_FONT_SEDGWICK_HIPHOP("Rap Underground", "Underground Rap", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.16f, 0xFFFACC15, baseFamilyKey = "sedgwick", letterSpacingSp = 1.0f),
    SHOP_FONT_SEDGWICK_SPRAY("Sơn Xịt Đỏ", "Crimson Spray", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.14f, 0xFFEF4444, baseFamilyKey = "sedgwick", letterSpacingSp = 0.9f),
    SHOP_FONT_SEDGWICK_CYBER("Graffiti Tương Lai", "Cyber Graffiti", "Mua bằng 1.050 Gem", "Buy for 1,050 Gems", 1050, CosmeticRarity.LEGENDARY, 1.16f, 0xFF00F5D4, baseFamilyKey = "sedgwick", letterSpacingSp = 1.2f),
    SHOP_FONT_SEDGWICK_NIGHT("Đêm Sài Gòn", "Saigon Midnight", "Mua bằng 1.150 Gem", "Buy for 1,150 Gems", 1150, CosmeticRarity.LEGENDARY, 1.18f, 0xFFFB7185, baseFamilyKey = "sedgwick", letterSpacingSp = 1.1f),
    SHOP_FONT_SEDGWICK_GOLD("Vương Miện Phố", "Street Crown", "Mua bằng 1.350 Gem", "Buy for 1,350 Gems", 1350, CosmeticRarity.LEGENDARY, 1.18f, 0xFFE5B85B, baseFamilyKey = "sedgwick", letterSpacingSp = 1.3f),
    SHOP_FONT_SEDGWICK_INK("Mực Bút Lông Đậm", "Raw Marker", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.12f, 0xFFE2E8F0, baseFamilyKey = "sedgwick", letterSpacingSp = 0.6f),
    SHOP_FONT_SEDGWICK_MYTH("Huyền Thoại Hiphop", "Hip-Hop Legend", "Mua bằng 1.700 Gem", "Buy for 1,700 Gems", 1700, CosmeticRarity.MYTHIC, 1.20f, 0xFFFDE047, baseFamilyKey = "sedgwick", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_SIGMAR_GROOVE("Disco Thập Niên 70", "Groovy 70s", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.04f, 0xFFFDBA74, baseFamilyKey = "sigmar", letterSpacingSp = 0.7f, allCaps = true),
    SHOP_FONT_SIGMAR_BERRY("Kẹo Dâu Ngọt", "Berry Bubble", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.RARE, 1.04f, 0xFFF472B6, baseFamilyKey = "sigmar", letterSpacingSp = 0.8f),
    SHOP_FONT_SIGMAR_MANGO("Xoài Nhiệt Đới", "Tropical Mango", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.04f, 0xFFFACC15, baseFamilyKey = "sigmar", letterSpacingSp = 1.0f, allCaps = true),
    SHOP_FONT_SIGMAR_OCEAN("Sóng Biển Hè", "Summer Wave", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.RARE, 1.04f, 0xFF38BDF8, baseFamilyKey = "sigmar", letterSpacingSp = 0.9f),
    SHOP_FONT_SIGMAR_RETRO("Băng Nhạc Cổ", "Retro Funk", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.06f, 0xFFFB7185, baseFamilyKey = "sigmar", italic = true, letterSpacingSp = 1.2f, allCaps = true),
    SHOP_FONT_SIGMAR_PARTY("Tiệc Tùng Rực Rỡ", "Super Party", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.LEGENDARY, 1.08f, 0xFF34D399, baseFamilyKey = "sigmar", letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_PATRICK_DIARY("Nhật Ký Lofi", "Lofi Diary", "Mua bằng 450 Gem", "Buy for 450 Gems", 450, CosmeticRarity.RARE, 1.12f, 0xFFF4ECE0, baseFamilyKey = "patrick", letterSpacingSp = 0.5f),
    SHOP_FONT_PATRICK_RAIN("Ghi Chú Ngày Mưa", "Rainy Note", "Mua bằng 500 Gem", "Buy for 500 Gems", 500, CosmeticRarity.RARE, 1.12f, 0xFF93C5FD, baseFamilyKey = "patrick", italic = true, letterSpacingSp = 0.6f),
    SHOP_FONT_PATRICK_MATCHA("Trà Xanh Yên Bình", "Matcha Journal", "Mua bằng 500 Gem", "Buy for 500 Gems", 500, CosmeticRarity.RARE, 1.12f, 0xFF86EFAC, baseFamilyKey = "patrick", letterSpacingSp = 0.5f),
    SHOP_FONT_PATRICK_PEACH("Thư Tay Hoa Đào", "Peach Letter", "Mua bằng 600 Gem", "Buy for 600 Gems", 600, CosmeticRarity.RARE, 1.14f, 0xFFFDA4AF, baseFamilyKey = "patrick", italic = true, letterSpacingSp = 0.7f),
    SHOP_FONT_PATRICK_LATTE("Cà Phê Sáng", "Morning Latte", "Mua bằng 550 Gem", "Buy for 550 Gems", 550, CosmeticRarity.RARE, 1.12f, 0xFFFDE68A, baseFamilyKey = "patrick", letterSpacingSp = 0.6f),
    SHOP_FONT_PATRICK_INDIE("Băng Cassette Indie", "Indie Mixtape", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.14f, 0xFFC4B5FD, baseFamilyKey = "patrick", letterSpacingSp = 1.1f, allCaps = true),
    SHOP_FONT_KALAM_SKETCH("Bút Mực Phác Thảo", "Ink Sketch", "Mua bằng 600 Gem", "Buy for 600 Gems", 600, CosmeticRarity.RARE, 1.10f, 0xFFF8FAFC, baseFamilyKey = "kalam", letterSpacingSp = 0.5f),
    SHOP_FONT_KALAM_ACOUSTIC("Đêm Nhạc Acoustic", "Acoustic Live", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.12f, 0xFFFDBA74, baseFamilyKey = "kalam", letterSpacingSp = 0.7f),
    SHOP_FONT_KALAM_SAKURA("Bút Ký Mùa Xuân", "Spring Brush", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.12f, 0xFFFF85B3, baseFamilyKey = "kalam", italic = true, letterSpacingSp = 0.6f),
    SHOP_FONT_KALAM_GOLD("Chữ Ký Nghệ Sĩ", "Artist Autograph", "Mua bằng 1.100 Gem", "Buy for 1,100 Gems", 1100, CosmeticRarity.LEGENDARY, 1.14f, 0xFFE5B85B, baseFamilyKey = "kalam", italic = true, letterSpacingSp = 0.8f),
    SHOP_FONT_KALAM_AZURE("Mực Xanh Cổ Điển", "Azure Pen", "Mua bằng 700 Gem", "Buy for 700 Gems", 700, CosmeticRarity.RARE, 1.10f, 0xFF38BDF8, baseFamilyKey = "kalam", letterSpacingSp = 0.6f),
    SHOP_FONT_KALAM_POEM("Bản Thảo Thơ Ca", "Lyric Manuscript", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.14f, 0xFFA7F3D0, baseFamilyKey = "kalam", italic = true, letterSpacingSp = 0.9f),
    SHOP_FONT_RIGHTEOUS_DECO("Nghệ Thuật Art Deco", "Art Deco", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.06f, 0xFFE5B85B, baseFamilyKey = "righteous", letterSpacingSp = 1.2f, allCaps = true),
    SHOP_FONT_RIGHTEOUS_ORBIT("Quỹ Đạo Không Gian", "Orbital Space", "Mua bằng 850 Gem", "Buy for 850 Gems", 850, CosmeticRarity.EPIC, 1.06f, 0xFF38F9FF, baseFamilyKey = "righteous", letterSpacingSp = 1.6f, allCaps = true),
    SHOP_FONT_RIGHTEOUS_SYNTH("Sóng Điện Tử", "Synth Pulse", "Mua bằng 950 Gem", "Buy for 950 Gems", 950, CosmeticRarity.EPIC, 1.06f, 0xFFF472B6, baseFamilyKey = "righteous", italic = true, letterSpacingSp = 1.4f, allCaps = true),
    SHOP_FONT_RIGHTEOUS_NOVA("Siêu Tân Tinh", "Nova Future", "Mua bằng 1.150 Gem", "Buy for 1,150 Gems", 1150, CosmeticRarity.LEGENDARY, 1.08f, 0xFFC084FC, baseFamilyKey = "righteous", letterSpacingSp = 1.8f, allCaps = true),
    SHOP_FONT_RIGHTEOUS_JADE("Công Nghệ Ngọc", "Jade Future", "Mua bằng 800 Gem", "Buy for 800 Gems", 800, CosmeticRarity.EPIC, 1.04f, 0xFF2EE6A6, baseFamilyKey = "righteous", letterSpacingSp = 1.1f),
    SHOP_FONT_RIGHTEOUS_SOLAR("Bình Minh Đô Thị", "Solar City", "Mua bằng 900 Gem", "Buy for 900 Gems", 900, CosmeticRarity.EPIC, 1.06f, 0xFFFACC15, baseFamilyKey = "righteous", letterSpacingSp = 1.3f, allCaps = true),
    SHOP_FONT_RIGHTEOUS_VELVET("Đêm Neon Mượt", "Velvet Neon", "Mua bằng 1.050 Gem", "Buy for 1,050 Gems", 1050, CosmeticRarity.LEGENDARY, 1.08f, 0xFFFB7185, baseFamilyKey = "righteous", italic = true, letterSpacingSp = 1.5f),
    SHOP_FONT_RIGHTEOUS_PRIME("Tối Thượng Tương Lai", "Future Sovereign", "Mua bằng 1.800 Gem", "Buy for 1,800 Gems", 1800, CosmeticRarity.MYTHIC, 1.12f, 0xFFFDF3D7, baseFamilyKey = "righteous", letterSpacingSp = 2.2f, allCaps = true);

    val isStoreItem: Boolean get() = gemPrice > 0
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun unlockHint(lang: AppLanguage): String = if (lang == AppLanguage.EN) unlockHintEn else unlockHint
    fun isUnlocked(ownedNameFonts: Set<String> = emptySet()): Boolean {
        if (name in ownedNameFonts) return true
        if (eventOnly || gachaPool) return false
        return gemPrice <= 0
    }
}

enum class CosmeticCombo(
    val id: String,
    val label: String,
    val labelEn: String,
    val desc: String,
    val descEn: String,
    val frame: AvatarFrame,
    val cardEffect: ProfileCardEffect,
    val nameEffect: NameEffect,
    val bundleGemPrice: Int,
    val rarity: CosmeticRarity,
    val accentHex: Long,
) {
    SAKURA_EMPRESS(
        id = "sakura_empress",
        label = "Bộ Anh Đào Huyền Ảnh",
        labelEn = "Sakura Spirit Bundle",
        desc = "Trọn bộ đồng điệu: Khung Cổng Đền Anh Đào + Hiệu ứng thẻ Mưa Hoa Anh Đào + Hiệu ứng tên Anh Đào Bay Bổng (VFX cánh hoa)",
        descEn = "Complete matching set: Sakura Shrine Frame + Sakura Petal Storm Card VFX + Sakura Blossom Name VFX",
        frame = AvatarFrame.SAKURA_SHRINE,
        cardEffect = ProfileCardEffect.CARD_SAKURA_STORM,
        nameEffect = NameEffect.SAKURA_BLOOM_NAME,
        bundleGemPrice = 3550,
        rarity = CosmeticRarity.EPIC,
        accentHex = 0xFFFF85B3,
    ),
    THUNDER_OVERLORD(
        id = "thunder_overlord",
        label = "Bộ Lôi Thần Bão Tố",
        labelEn = "Thunder Overlord Bundle",
        desc = "Trọn bộ đồng điệu: Khung Lôi Thần Giáng Thế + Hiệu ứng thẻ Sấm Sét Lôi Đình + Hiệu ứng tên Lôi Điện Cuồng Nộ (VFX tia sét)",
        descEn = "Complete matching set: Thunder Overlord Frame + Thunderstorm Arcs Card VFX + Storm Voltage Name VFX",
        frame = AvatarFrame.THUNDER_GOD,
        cardEffect = ProfileCardEffect.CARD_THUNDER_STORM,
        nameEffect = NameEffect.THUNDER_SPARK_NAME,
        bundleGemPrice = 4450,
        rarity = CosmeticRarity.LEGENDARY,
        accentHex = 0xFF38F9FF,
    ),
    ABYSSAL_INFERNO(
        id = "abyssal_inferno",
        label = "Bộ Địa Ngục Hắc Long",
        labelEn = "Abyssal Inferno Bundle",
        desc = "Trọn bộ đồng điệu: Khung Hắc Long Địa Ngục + Hiệu ứng thẻ Bão Lửa Địa Ngục + Hiệu ứng tên Lửa Rồng Cháy Rực (VFX tàn lửa)",
        descEn = "Complete matching set: Abyssal Demon Frame + Inferno Emberstorm Card VFX + Dragonfire Blaze Name VFX",
        frame = AvatarFrame.ABYSSAL_DEMON,
        cardEffect = ProfileCardEffect.CARD_INFERNO_EMBERS,
        nameEffect = NameEffect.INFERNO_FLAME_NAME,
        bundleGemPrice = 5150,
        rarity = CosmeticRarity.LEGENDARY,
        accentHex = 0xFFFF3D00,
    );

    val originalTotalPrice: Int get() = frame.gemPrice + cardEffect.gemPrice + nameEffect.gemPrice
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc

    fun isFullyOwned(eco: ProfileEconomy): Boolean =
        frame.name in eco.ownedFrames &&
            cardEffect.name in eco.ownedCardEffects &&
            nameEffect.name in eco.ownedNameEffects

    /** Tự trừ giá các món đã sở hữu sẵn trong bộ để người dùng không bao giờ trả trùng. */
    fun effectivePrice(eco: ProfileEconomy): Int {
        if (isFullyOwned(eco)) return 0
        val unownedSum =
            (if (frame.name in eco.ownedFrames) 0 else frame.gemPrice) +
                (if (cardEffect.name in eco.ownedCardEffects) 0 else cardEffect.gemPrice) +
                (if (nameEffect.name in eco.ownedNameEffects) 0 else nameEffect.gemPrice)
        val discountRatio = bundleGemPrice.toDouble() / originalTotalPrice.coerceAtLeast(1).toDouble()
        return ((unownedSum * discountRatio).toInt() / 10) * 10
    }
}

enum class TitleCategory(val label: String, val labelEn: String) {
    MYTHIC("Siêu Danh Hiệu", "Mythic"),
    GENERAL("Thành Tích", "Achievements"),
    GENRE("Thể Loại Nhạc", "Music Genres");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class ProfileTitle(
    val id: String,
    val badge: String,
    val badgeEn: String,
    val icon: String,
    val colorHex: Long,
    val requirement: String,
    val requirementEn: String,
    val gemReward: Int,
    val category: TitleCategory = TitleCategory.GENERAL,
    val rewardFrame: AvatarFrame? = null,
    val isSecret: Boolean = false,
    val isLimit: Boolean = false,
    val seasonTag: String? = null,
) {
    // --- DANH HIỆU TỐI THƯỢNG BÍ ẨN (10.000 GIỜ NGHE NHẠC) ---
    ETERNAL_SOVEREIGN(
        id = "eternal_sovereign",
        badge = "Vĩnh Hằng Thanh Âm", badgeEn = "Eternal Sovereign",
        icon = "supreme_crest", colorHex = 0xFFFFE57F,
        requirement = "Bí ẩn tối thượng · Đạt mốc không tưởng 10.000 giờ nghe nhạc",
        requirementEn = "Supreme mystery · Reach the transcendent 10,000 listening hours milestone",
        gemReward = 2000, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.ETERNAL_SOVEREIGN,
        isSecret = true,
    ),

    // --- 3 SIÊU DANH HIỆU CỰC KHÓ (tặng Gem khủng + Khung Thần Thoại Độc Quyền!) ---
    TIME_CONTROLLER(
        id = "time_controller",
        badge = "Kẻ Kiểm Soát Thời Gian", badgeEn = "Time Controller",
        icon = "hourglass", colorHex = 0xFF38BDF8,
        requirement = "Nghe cố định 1 khung giờ (Sáng/Chiều/Tối/Đêm) suốt 7 ngày liên tiếp (các khung giờ khác ≤ 10%/ngày)",
        requirementEn = "Listen in 1 fixed time slot (Morning/Afternoon/Evening/Night) for 7 straight days (other slots ≤ 10%/day)",
        gemReward = 400, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.CHRONO_MASTER,
    ),
    MUSIC_IS_LIFE(
        id = "music_is_life",
        badge = "Nhạc Là Mạng Sống", badgeEn = "Music Is Life",
        icon = "galaxy", colorHex = 0xFFFF4D6D,
        requirement = "Đạt tổng thời gian nghe nhạc 1.000 giờ",
        requirementEn = "Reach 1,000 total listening hours",
        gemReward = 500, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.SOUL_SYMPHONY,
    ),
    MUSIC_WIZARD(
        id = "music_wizard",
        badge = "Phù Thủy Âm Nhạc", badgeEn = "Music Wizard",
        icon = "wand", colorHex = 0xFFC084FC,
        requirement = "Đăng tải 100 bài hát hoặc Beat lên Nhạc cộng đồng / Kho Beat",
        requirementEn = "Upload 100 songs or beats to Community Music / Beat Store",
        gemReward = 500, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.ARCANE_MAESTRO,
    ),

    // --- 13 Thành tích cũ ---
    NEWBIE("newbie", "Tân Binh Giai Điệu", "Melody Rookie", "music_note", 0xFF7DD3FC, "Mở sẵn cho mọi thành viên Tecymisut", "Unlocked for every Tecymisut member", 30),
    MUSIC_LOVER("music_lover", "Tín Đồ Âm Nhạc", "Music Lover", "headphones", 0xFF1ED760, "Nghe tích luỹ từ 5 giờ trở lên", "Listen for 5+ total hours", 50),
    GRINDER("grinder", "Chiến Thần Cày Nhạc", "Beat Grinder", "lightning", 0xFFFFB300, "Nghe tích luỹ từ 30 giờ trở lên", "Listen for 30+ total hours", 100),
    LEGEND("legend", "Huyền Thoại Thính Giả", "Listener Legend", "crown", 0xFFFFD54F, "Nghe tích luỹ từ 150 giờ trở lên (Tặng khung Hoàng Kim)", "Listen for 150+ hours (Grants Royal Gold Frame)", 200, rewardFrame = AvatarFrame.GOLD_ROYAL),
    IMMORTAL("immortal", "Bậc Thầy Bất Tử", "Immortal Master", "flame", 0xFFFF5252, "Nghe tích luỹ từ 500 giờ trở lên (Tặng khung Hào Quang 7 Sắc)", "Listen for 500+ hours (Grants Rainbow Halo Frame)", 350, rewardFrame = AvatarFrame.RAINBOW_HALO),
    NIGHT_OWL("night_owl", "Cú Đêm Sâu Lắng", "Night Owl", "moon", 0xFFA78BFA, "Nghe tích luỹ 5 giờ khung đêm (22h–04h)", "Listen 5+ hours during late night (22:00–04:00)", 80),
    EARLY_BIRD("early_bird", "Người Đón Bình Minh", "Early Bird", "sun", 0xFFFDBA74, "Nghe tích luỹ 5 giờ khung sáng (05h–11h)", "Listen 5+ hours in the morning (05:00–11:00)", 80),
    LOYAL_HEART("loyal_heart", "Kẻ Chung Tình", "Loyal Heart", "heart", 0xFFF472B6, "Nghe lặp lại 1 bài hát từ 30 lượt trở lên", "Play any single song 30+ times", 90),
    EXPLORER("explorer", "Nhà Thám Hiểm", "Sound Explorer", "compass", 0xFF34D399, "Khám phá từ 100 bài hát khác nhau", "Discover 100+ unique songs", 100),
    SUPER_FAN("super_fan", "Fan Cứng Chính Hiệu", "True Superfan", "star", 0xFFFBBF24, "Nghe 1 nghệ sĩ từ 50 lượt trở lên", "Play one artist 50+ times", 120),
    COLLECTOR("collector", "Sưu Tầm Gia", "Track Collector", "gem", 0xFF38BDF8, "Yêu thích 60+ bài hoặc lưu 5+ playlist/tuyển tập", "Favorite 60+ songs or save 5+ playlists/collections", 100),
    STREAK_MASTER("streak_master", "Chuỗi Bất Bại", "Unbroken Streak", "flame", 0xFFFB7185, "Nghe nhạc liên tiếp 14 ngày không ngắt quãng", "Listen for 14 consecutive days", 180),
    SOCIAL_STAR("social_star", "Ngôi Sao Cộng Đồng", "Community Star", "sparkles", 0xFFFDE047, "Gửi 20 bài qua Chat nhạc & thích 20 hồ sơ bạn bè", "Share 20 songs in Music Chat & like 20 profiles", 150),

    // --- 10 DANH HIỆU MỚI (7 danh hiệu tặng 7 Khung AVT AAA độc quyền!) ---
    MIDNIGHT_PHANTOM("midnight_phantom", "Bóng Ma Nửa Đêm", "Midnight Phantom", "ghost", 0xFFC084FC, "Nghe tích luỹ 20 giờ khung đêm (22h–04h)", "Listen 20+ hours during midnight (22:00–04:00)", 180, rewardFrame = AvatarFrame.PHANTOM_REAPER),
    SOLAR_EMPEROR("solar_emperor", "Hoàng Đế Bình Minh", "Solar Emperor", "sun", 0xFFFFB300, "Nghe tích luỹ 20 giờ ban ngày (05h–17h)", "Listen 20+ hours during daytime (05:00–17:00)", 180, rewardFrame = AvatarFrame.SOLAR_PHOENIX),
    INFINITE_LOOP("infinite_loop", "Vòng Lặp Vô Tận", "Infinite Loop", "infinity", 0xFF38F9FF, "Nghe lặp lại 1 bài hát từ 100 lượt trở lên", "Replay any single track 100+ times", 160, rewardFrame = AvatarFrame.CRYSTAL_PRISM),
    GRAND_EXPLORER("grand_explorer", "Chinh Phục Đa Vũ Trụ", "Multiverse Explorer", "galaxy", 0xFFA855F7, "Khám phá từ 300 bài hát khác nhau trở lên", "Explore 300+ unique tracks", 180, rewardFrame = AvatarFrame.COSMIC_NEBULA),
    DEVOTED_STAN("devoted_stan", "Tín Đồ Huyền Thoại", "Devoted Legend", "dragon", 0xFF1ED760, "Nghe cùng 1 nghệ sĩ từ 150 lượt trở lên", "Play a single artist 150+ times", 170, rewardFrame = AvatarFrame.ROYAL_DRAGON),
    IRON_STREAK("iron_streak", "Ý Chí Thép 30 Ngày", "30-Day Iron Streak", "sword", 0xFFFF1744, "Duy trì chuỗi nghe nhạc 30 ngày liên tiếp", "Maintain a 30-day listening streak", 220, rewardFrame = AvatarFrame.BLOOD_MOON),
    BEAT_ARCHITECT("beat_architect", "Kiến Trúc Sư Giai Điệu", "Melody Architect", "piano", 0xFF00F5D4, "Đăng 25 bài/beat cộng đồng hoặc sở hữu 10+ playlist/tuyển tập", "Upload 25 community tracks/beats or curate 10+ playlists", 200, rewardFrame = AvatarFrame.CYBER_MECHA),
    WEEKEND_VIBER("weekend_viber", "Chiến Thần Cuối Tuần", "Weekend Warrior", "card_vfx", 0xFFF472B6, "Nghe tích luỹ 15 giờ vào hai ngày cuối tuần (T7 & CN)", "Listen 15+ hours across Saturdays & Sundays", 110),
    MUSIC_AMBASSADOR("music_ambassador", "Đại Sứ Âm Nhạc", "Music Ambassador", "signal", 0xFF38BDF8, "Chia sẻ 50 bài hát qua phòng Chat nhạc", "Share 50 songs via Music Chat", 130),
    HEART_CURATOR("heart_curator", "Kho Báu Trái Tim", "Heart Curator", "heart", 0xFFFB7185, "Lưu từ 150 bài hát Yêu thích trở lên", "Collect 150+ Favorite songs", 120),

    // --- 10 Danh hiệu theo từng thể loại nhạc người dùng nghe ---
    GENRE_VPOP("genre_vpop", "Trái Tim V-Pop", "V-Pop Heart", "mic", 0xFFFB7185, "Nghe từ 20 lượt nhạc V-Pop", "Play 20+ V-Pop tracks", 80, TitleCategory.GENRE),
    GENRE_RAP("genre_rap", "Linh Hồn Rap Việt", "Hip-Hop Soul", "mic", 0xFFF97316, "Nghe từ 20 lượt nhạc Rap / Hip-Hop / Cloud Rap", "Play 20+ Rap / Hip-Hop / Cloud Rap tracks", 80, TitleCategory.GENRE),
    GENRE_RNB("genre_rnb", "Giai Điệu R&B", "R&B Groove", "heart", 0xFFA855F7, "Nghe từ 20 lượt nhạc R&B / Soul", "Play 20+ R&B / Soul tracks", 80, TitleCategory.GENRE),
    GENRE_BALLAD("genre_ballad", "Kẻ Mộng Mơ Ballad", "Ballad Dreamer", "cloud", 0xFF60A5FA, "Nghe từ 20 lượt nhạc Ballad / Nhạc Buồn", "Play 20+ Ballad / Emotional tracks", 80, TitleCategory.GENRE),
    GENRE_INDIE("genre_indie", "Kẻ Lang Thang Indie", "Indie Wanderer", "guitar", 0xFF34D399, "Nghe từ 20 lượt nhạc Indie / Acoustic", "Play 20+ Indie / Acoustic tracks", 80, TitleCategory.GENRE),
    GENRE_LOFI("genre_lofi", "Bậc Thầy Lo-Fi", "Lo-Fi Maestro", "coffee", 0xFF93C5FD, "Nghe từ 20 lượt nhạc Lo-Fi / Chill / Study", "Play 20+ Lo-Fi / Chill / Study tracks", 80, TitleCategory.GENRE),
    GENRE_EDM("genre_edm", "Sứ Giả EDM & Remix", "EDM & Remix Herald", "lightning", 0xFF22D3EE, "Nghe từ 20 lượt nhạc EDM / Remix / Phonk / Vinahouse", "Play 20+ EDM / Remix / Phonk tracks", 80, TitleCategory.GENRE),
    GENRE_KPOP("genre_kpop", "Tín Đồ K-Pop", "K-Pop Stan", "star", 0xFFF472B6, "Nghe từ 20 lượt nhạc K-Pop", "Play 20+ K-Pop tracks", 80, TitleCategory.GENRE),
    GENRE_USUK("genre_usuk", "Công Dân US-UK", "US-UK Citizen", "galaxy", 0xFFFBBF24, "Nghe từ 20 lượt nhạc US-UK Pop / Rock", "Play 20+ US-UK Pop / Rock tracks", 80, TitleCategory.GENRE),
    GENRE_JPOP("genre_jpop", "Lữ Khách J-Pop / OST", "J-Pop & OST Traveler", "sakura", 0xFFFDA4AF, "Nghe từ 20 lượt nhạc J-Pop / Anime / OST", "Play 20+ J-Pop / Anime / OST tracks", 80, TitleCategory.GENRE),

    // --- 50 DANH HIỆU MỞ RỘNG (25 WAVE SONG NGỮ VI / EN) ---
    FROST_LISTENER("frost_listener", "Thính Giả Băng Giá", "Frostbound Listener", "snowflake", 0xFF7DD3FC, "Nghe nhạc tích lũy 10 giờ vào ban đêm hoặc sáng sớm", "Listen for 10 total hours during late night or early morning", 90),
    WINTER_MELODY("winter_melody", "Giai Điệu Mùa Đông", "Winter Melody", "snowflake", 0xFF38BDF8, "Nghe 25 lượt các bản Ballad / Acoustic sâu lắng", "Play 25 soothing Ballad or Acoustic tracks", 80, category = TitleCategory.GENRE),
    CAT_CAFE_VIBER("cat_cafe_viber", "Tín Đồ Chill Mèo", "Neko Chill Viber", "cat", 0xFFFF4DCA, "Tạo ít nhất 3 danh sách phát (Playlist) riêng", "Create at least 3 custom playlists", 80),
    LATE_PURR("late_purr", "Mèo Đêm Thức Khuya", "Midnight Neko", "cat", 0xFFF472B6, "Nghe nhạc khung đêm tích lũy 12 giờ", "Listen for 12 total hours during late night", 100),
    BLADE_OF_RHYTHM("blade_of_rhythm", "Kiếm Khách Nhịp Điệu", "Blade of Rhythm", "sword", 0xFFFF2E4C, "Nghe trọn vẹn 100 lượt phát bài hát", "Reach 100 song plays total", 110),
    SILENT_DUELIST("silent_duelist", "Độc Cô Thính Giả", "Lone Ronin", "sword", 0xFFEF4444, "Đạt tổng thời gian nghe 60 giờ", "Reach 60 total listening hours", 120),
    LANTERN_KEEPER("lantern_keeper", "Người Giữ Hoa Đăng", "Lantern Keeper", "orb", 0xFFFFB74D, "Nghe nhạc khung giờ Tối (18h–21h) tích lũy 15 giờ", "Listen for 15 total hours during the evening (18:00–21:00)", 90),
    PEACEFUL_SOUL("peaceful_soul", "Tâm Hồn An Yên", "Peaceful Soul", "sakura", 0xFFF472B6, "Nghe 30 lượt nhạc Lo-Fi / Acoustic / Nhạc không lời", "Play 30 Lo-Fi, Acoustic, or Instrumental tracks", 90, category = TitleCategory.GENRE),
    DREAM_WEAVER("dream_weaver", "Người Dệt Giấc Mơ", "Dream Weaver", "butterfly", 0xFF38F9FF, "Lưu 50 bài hát vào danh sách Yêu thích", "Save 50 songs to Favorites", 100),
    VELVET_VOICE("velvet_voice", "Thính Giả Mộng Mơ", "Velvet Dreamer", "sparkles", 0xFFE879F9, "Nghe 25 lượt nhạc Indie / R&B chill", "Play 25 Indie or chill R&B tracks", 90, category = TitleCategory.GENRE),
    VINYL_COLLECTOR("vinyl_collector", "Nhà Sưu Tầm Đĩa Than", "Vinyl Collector", "vinyl", 0xFFFFD54F, "Khám phá 200 bài hát khác nhau", "Discover 200 unique tracks", 110),
    BASS_DROPPER("bass_dropper", "Bậc Thầy Bass Drop", "Bass Dropper", "headphones", 0xFF1ED760, "Nghe 30 lượt EDM / Vinahouse / Phonk", "Play 30 EDM, Vinahouse, or Phonk tracks", 95, category = TitleCategory.GENRE),
    NIGHT_NOBLE("night_noble", "Quý Tộc Bóng Đêm", "Nocturnal Noble", "butterfly", 0xFFFF1744, "Nghe tích lũy 35 giờ trong khung đêm (22h–04h)", "Accumulate 35 hours of late-night listening (22:00–04:00)", 120),
    CRIMSON_WALTZ("crimson_waltz", "Vũ Điệu Đỏ Thẫm", "Crimson Waltz", "sakura", 0xFFFB7185, "Thả tim hồ sơ của 15 thành viên khác", "Like 15 other member profiles", 85),
    CLOCKWORK_MIND("clockwork_mind", "Bộ Óc Đồng Hồ", "Clockwork Mind", "gear", 0xFFF59E0B, "Duy trì chuỗi nghe nhạc liên tiếp 10 ngày", "Maintain a 10-day listening streak", 100),
    RETRO_ENGINEER("retro_engineer", "Kỹ Sư Âm Thanh Cổ", "Audio Craftsman", "gear", 0xFFD97706, "Nghe tích lũy 20 giờ & khám phá 50 bài hát", "Listen 20+ hours & discover 50+ tracks", 80),
    KOI_FORTUNE("koi_fortune", "Song Ngư May Mắn", "Fortune Koi", "wave", 0xFFFF8F00, "Hoàn thành 20 nhiệm vụ Gem bất kỳ", "Claim 20 Gem quests total", 110),
    FLOW_STATE("flow_state", "Trạng Thái Dòng Chảy", "Flow State", "wave", 0xFF22D3EE, "Nghe tích lũy 15 giờ & ít nhất 5 ngày hoạt động", "Listen 15+ hours across 5+ active days", 95),
    STAR_VOYAGER("star_voyager", "Du Hành Ngân Hà", "Star Voyager", "rocket", 0xFF60A5FA, "Khám phá 80 nghệ sĩ khác nhau", "Discover 80 unique artists", 130),
    ZERO_GRAVITY("zero_gravity", "Không Trọng Lực", "Zero Gravity", "galaxy", 0xFFA78BFA, "Nghe 30 lượt nhạc Rap / Cloud Rap / Chill", "Play 30 Rap, Cloud Rap, or Chill tracks", 100, category = TitleCategory.GENRE),
    FOREST_WHISPER("forest_whisper", "Lời Thì Thầm Rừng Xanh", "Forest Whisper", "leaf", 0xFF34D399, "Nghe 25 giờ nhạc vào buổi sáng hoặc chiều", "Listen for 25 hours during morning or afternoon", 85),
    NATURE_HARMONY("nature_harmony", "Hòa Âm Thiên Nhiên", "Nature Harmony", "leaf", 0xFF6EE7B7, "Nghe 25 lượt nhạc Indie Việt hoặc Acoustic", "Play 25 Indie or Acoustic songs", 80, category = TitleCategory.GENRE),
    VALKYRIE_CHOSEN("valkyrie_chosen", "Chiến Binh Ánh Sáng", "Valkyrie Chosen", "wing", 0xFFFFD54F, "Đạt tổng thời gian nghe 250 giờ", "Reach 250 total listening hours", 150),
    EPIC_ANTHEM("epic_anthem", "Khúc Khải Hoàn", "Epic Anthem", "shield", 0xFFFBBF24, "Nghe tích lũy 100 giờ tổng cộng", "Reach 100 total listening hours", 120),
    RETRO_DRIVER("retro_driver", "Tay Lái Đêm 80s", "Outrun Driver", "volcano", 0xFFFF2E93, "Nghe 25 lượt J-Pop / City Pop / US-UK Retro", "Play 25 J-Pop, City Pop, or US-UK tracks", 95, category = TitleCategory.GENRE),
    NEON_CASSETTE("neon_cassette", "Băng Cassette Neon", "Neon Cassette", "vinyl", 0xFF00F5D4, "Nghe lặp lại 1 bài hát ít nhất 50 lượt", "Replay any single song 50+ times", 85),
    SUN_PHARAOH("sun_pharaoh", "Vị Vua Mặt Trời", "Sun Pharaoh", "sun", 0xFFFFD54F, "Sở hữu ít nhất 5 Khung AVT khác nhau", "Own at least 5 different Avatar Frames", 140),
    GOLDEN_PYRAMID("golden_pyramid", "Huyền Thoại Sa Mạc", "Desert Legend", "volcano", 0xFFF59E0B, "Hoàn thành 50 nhiệm vụ Gem hoặc sở hữu 2.000+ Gem", "Claim 50 Gem quests or hold 2,000+ Gems", 130),
    HIGH_SCORE_KING("high_score_king", "Vua Phá Đảo", "High Score King", "gamepad", 0xFF1ED760, "Hoàn thành ít nhất 10 nhiệm vụ Gem", "Claim at least 10 Gem quests", 100),
    CHIPTUNE_HERO("chiptune_hero", "Chiến Binh 8-Bit", "8-Bit Hero", "gamepad", 0xFFC084FC, "Nghe 25 lượt nhạc EDM / Phonk / Anime OST", "Play 25 EDM, Phonk, or Anime OST tracks", 90, category = TitleCategory.GENRE),
    PURE_MELODY("pure_melody", "Giai Điệu Thuần Khiết", "Pure Melody", "wing", 0xFFE0F2FE, "Gửi tặng 10 bài hát cho bạn bè qua Chat nhạc", "Share 10 songs with friends in Music Chat", 110),
    SKY_GUARDIAN("sky_guardian", "Thiên Sứ Hộ Mệnh", "Sky Guardian", "wing", 0xFFBAE6FD, "Thả tim hồ sơ 10 thành viên & chia sẻ 15 bài nhạc", "Like 10 profiles & share 15 songs", 140),
    TOXIC_BEAT("toxic_beat", "Nhịp Đập Cực Căng", "Biohazard Beat", "signal", 0xFF84CC16, "Nghe 35 lượt Rap / EDM / Phonk năng lượng cao", "Play 35 high-energy Rap, EDM, or Phonk tracks", 100, category = TitleCategory.GENRE),
    OVERDRIVE_CORE("overdrive_core", "Quá Tải Năng Lượng", "Overdrive Core", "lightning", 0xFF4ADE80, "Đạt tổng 500 lượt phát nhạc", "Reach 500 total song plays", 115),
    FATE_READER("fate_reader", "Kẻ Đọc Vận Mệnh", "Fate Reader", "orb", 0xFFC084FC, "Khám phá 40 nghệ sĩ khác nhau", "Discover 40 unique artists", 100),
    MYSTIC_ORACLE("mystic_oracle", "Nhà Tiên Tri Âm Nhạc", "Music Oracle", "orb", 0xFFEAB308, "Nhận ít nhất 15 Danh hiệu bất kỳ", "Claim at least 15 Profile Titles", 130),
    SIREN_CALL("siren_call", "Tiếng Hát Tiên Cá", "Siren Call", "wave", 0xFF2DD4BF, "Nghe 30 lượt nhạc V-Pop / Ballad", "Play 30 V-Pop or Ballad tracks", 95, category = TitleCategory.GENRE),
    DEEP_TIDE("deep_tide", "Thủy Triều Sâu Lắng", "Deep Tide", "wave", 0xFF5EEAD4, "Nghe nhạc tích lũy 40 giờ", "Reach 40 total listening hours", 90),
    VOLCANIC_ENERGY("volcanic_energy", "Năng Lượng Núi Lửa", "Volcanic Energy", "volcano", 0xFFFF5722, "Đạt tổng 1.000 lượt phát nhạc", "Reach 1,000 total song plays", 120),
    TITAN_BASS("titan_bass", "Chấn Động Địa Chấn", "Seismic Bass", "flame", 0xFFFF9100, "Nghe 40 lượt nhạc EDM / Remix / Phonk", "Play 40 EDM, Remix, or Phonk tracks", 100, category = TitleCategory.GENRE),
    SUMMER_CRUSH("summer_crush", "Rung Động Mùa Hè", "Summer Crush", "berry", 0xFFFF4D8D, "Nghe 25 lượt nhạc V-Pop / K-Pop sôi động", "Play 25 upbeat V-Pop or K-Pop tracks", 80, category = TitleCategory.GENRE),
    SWEET_RHYTHM("sweet_rhythm", "Giai Điệu Ngọt Ngào", "Sweet Rhythm", "berry", 0xFFFF85B3, "Lưu 30 bài hát vào Yêu thích", "Save 30 songs to Favorites", 85),
    PHANTOM_STEP("phantom_step", "Bước Chân Vô Ảnh", "Phantom Step", "galaxy", 0xFF818CF8, "Nghe tích lũy 75 giờ tổng cộng", "Accumulate 75 total listening hours", 110),
    SILENT_NIGHT("silent_night", "Nhẫn Giả Đêm Thâu", "Shadow Shinobi", "moon", 0xFF6366F1, "Nghe khung đêm (22h–04h) tích lũy 50 giờ", "Accumulate 50 hours of late-night listening", 120),
    CRYSTAL_EAR("crystal_ear", "Đôi Tai Pha Lê", "Crystal Ears", "gem", 0xFFC084FC, "Sở hữu tổng cộng 3 Hiệu ứng Thẻ hoặc Hiệu ứng Tên", "Own 3 total Card Effects or Name Effects", 115),
    ROYAL_AMETHYST("royal_amethyst", "Quý Tộc Thạch Anh", "Royal Amethyst", "crown", 0xFFA855F7, "Sở hữu ít nhất 2 Phông chữ Tên cao cấp", "Own at least 2 premium Name Fonts", 135),
    MECHA_PILOT("mecha_pilot", "Phi Công Cơ Giáp", "Mecha Pilot", "robot", 0xFF38F9FF, "Sở hữu ít nhất 1 Khung + 1 Hiệu ứng Thẻ + 1 Hiệu ứng Tên", "Own at least 1 Frame, 1 Card Effect & 1 Name Effect", 130),
    HYPER_SYNC("hyper_sync", "Đồng Bộ 100%", "100% Neural Sync", "signal", 0xFF0EA5E9, "Nghe tích lũy 10 giờ & lưu 20 bài Yêu thích", "Listen 10+ hours & favorite 20+ songs", 100),
    ECLIPSE_MONARCH("eclipse_monarch", "Quân Vương Nhật Thực", "Eclipse Monarch", "moon", 0xFFFFB300, "Đạt mốc 2.500 giờ nghe nhạc tích lũy", "Reach 2,500 total listening hours", 350, category = TitleCategory.MYTHIC),
    ETERNAL_LISTENER("eternal_listener", "Huyền Thoại Vượt Thời Gian", "Timeless Legend", "infinity", 0xFFFFE082, "Duy trì chuỗi nghe nhạc liên tiếp 100 ngày", "Maintain an unbroken 100-day listening streak", 500, category = TitleCategory.MYTHIC),
    XMAS_2026_FROST_KING("xmas_2026_frost_king", "Chúa Tể Mùa Đông 2026", "Winter Sovereign 2026", "snowflake", 0xFF38BDF8, "Sự kiện Giáng Sinh 2026 · LIMIT (Đã kết thúc)", "Christmas 2026 Event · LIMIT (Retired)", 0, category = TitleCategory.MYTHIC, isLimit = true, seasonTag = "LIMIT · Đông 2026"),
    XMAS_2026_STAR("xmas_2026_star", "Ngôi Sao Đêm Thánh 2026", "Silent Night Star 2026", "sparkles", 0xFFFDE047, "Sự kiện Giáng Sinh 2026 · LIMIT (Đã kết thúc)", "Christmas 2026 Event · LIMIT (Retired)", 0, category = TitleCategory.GENERAL, isLimit = true, seasonTag = "LIMIT · Đông 2026"),
    TET_2027_SOVEREIGN("tet_2027_sovereign", "Khai Xuân Đại Cát 2027", "Spring Sovereign 2027", "crown", 0xFFE5B85B, "Đổi bằng 650 Bao Lì Xì tại Sự kiện Tết 2027 · LIMIT", "Redeem for 650 Lucky Envelopes in Tet 2027 Event · LIMIT", 0, category = TitleCategory.MYTHIC, isLimit = true, seasonTag = "LIMIT · Xuân 2027"),
    TET_2027_LUCKY_CHARM("tet_2027_lucky_charm", "Hái Lộc Đầu Năm 2027", "First Fortune 2027", "sparkles", 0xFFC8281E, "Đổi bằng 350 Bao Lì Xì tại Sự kiện Tết 2027 · LIMIT", "Redeem for 350 Lucky Envelopes in Tet 2027 Event · LIMIT", 0, category = TitleCategory.GENERAL, isLimit = true, seasonTag = "LIMIT · Xuân 2027");

    fun badge(lang: AppLanguage): String = if (lang == AppLanguage.EN) badgeEn else badge
    fun displayBadge(lang: AppLanguage, revealed: Boolean): String =
        if (isSecret && !revealed) (if (lang == AppLanguage.EN) "??? · Supreme Mystery" else "??? · Bí Ẩn Tối Thượng") else badge(lang)
    fun requirement(lang: AppLanguage): String = if (lang == AppLanguage.EN) requirementEn else requirement
    fun displayRequirement(lang: AppLanguage, revealed: Boolean): String =
        if (isSecret && !revealed) (if (lang == AppLanguage.EN) "Hidden Supreme Trial · Reach 10,000 listening hours to unveil" else "Thử thách Tối Thượng ẩn · Chạm mốc 10.000 giờ nghe nhạc để giải ấn") else requirement(lang)

    companion object {
        fun byId(id: String?): ProfileTitle? = entries.firstOrNull { it.id == id }
    }
}

@Immutable
data class ProfileEconomy(
    val gems: Int = 0,
    val ownedFrames: Set<String> = emptySet(),
    val ownedNameEffects: Set<String> = emptySet(),
    val ownedNameFonts: Set<String> = emptySet(),
    val ownedCardEffects: Set<String> = emptySet(),
    val ownedBanners: Set<String> = emptySet(),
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
    val snowballs: Int = 0,
    val eventTickets: Int = 2,
    val gachaTickets: Int = 1,
    val gachaNamePityMythic: Int = 0,
    val gachaNamePityLegend: Int = 0,
    val gachaNameTotalPulls: Int = 0,
    val eventGamesPlayed: Int = 0,
    val eventBestScore: Int = 0,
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

    fun weekendListenSeconds(events: List<ListenEvent>): Int {
        val cal = java.util.Calendar.getInstance()
        var sum = 0
        events.forEach { ev ->
            if (ev.timestampMs <= 0L || ev.listenedSec <= 0) return@forEach
            cal.timeInMillis = ev.timestampMs
            val dow = cal.get(java.util.Calendar.DAY_OF_WEEK)
            if (dow == java.util.Calendar.SATURDAY || dow == java.util.Calendar.SUNDAY) {
                sum += ev.listenedSec
            }
        }
        return sum
    }

    fun unlockedTitles(
        totalListenSec: Int,
        morningSeconds: Int = 0,
        afternoonSeconds: Int = 0,
        eveningSeconds: Int = 0,
        nightSeconds: Int,
        weekendSeconds: Int = 0,
        totalPlays: Int = 0,
        maxSingleTrackPlays: Int,
        uniqueTracks: Int,
        uniqueArtists: Int = 0,
        maxArtistPlays: Int,
        likedCount: Int,
        collectionCount: Int,
        activeDays: Int = 0,
        longestStreakDays: Int = 0,
        profileLikesGiven: Int = 0,
        musicChatsSent: Int = 0,
        communityUploads: Int = 0,
        controlledWeekSlot: Boolean = false,
        genreCounts: Map<ProfileTitle, Int> = emptyMap(),
        economy: ProfileEconomy = ProfileEconomy(),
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
        // 10 danh hiệu mới (7 danh hiệu tặng khung AAA độc quyền!)
        if (nightSeconds >= 20 * 3600) add(ProfileTitle.MIDNIGHT_PHANTOM)
        if ((morningSeconds + afternoonSeconds) >= 20 * 3600) add(ProfileTitle.SOLAR_EMPEROR)
        if (maxSingleTrackPlays >= 100) add(ProfileTitle.INFINITE_LOOP)
        if (uniqueTracks >= 300) add(ProfileTitle.GRAND_EXPLORER)
        if (maxArtistPlays >= 150) add(ProfileTitle.DEVOTED_STAN)
        if (longestStreakDays >= 30) add(ProfileTitle.IRON_STREAK)
        if (communityUploads >= 25 || collectionCount >= 10) add(ProfileTitle.BEAT_ARCHITECT)
        if (weekendSeconds >= 15 * 3600) add(ProfileTitle.WEEKEND_VIBER)
        if (musicChatsSent >= 50) add(ProfileTitle.MUSIC_AMBASSADOR)
        if (likedCount >= 150) add(ProfileTitle.HEART_CURATOR)
        // 10 danh hiệu thể loại cũ
        genreCounts.forEach { (title, plays) ->
            if (plays >= 20) add(title)
        }
        // 3 siêu danh hiệu cực khó + 1 danh hiệu Tối Thượng 10.000 giờ
        if (controlledWeekSlot) add(ProfileTitle.TIME_CONTROLLER)
        if (totalListenSec >= 1000 * 3600) add(ProfileTitle.MUSIC_IS_LIFE)
        if (communityUploads >= 100) add(ProfileTitle.MUSIC_WIZARD)
        if (totalListenSec >= 10_000 * 3600) add(ProfileTitle.ETERNAL_SOVEREIGN)

        // --- 50 DANH HIỆU MỞ RỘNG (25 WAVE) ---
        val gVpop = genreCounts[ProfileTitle.GENRE_VPOP] ?: 0
        val gRap = genreCounts[ProfileTitle.GENRE_RAP] ?: 0
        val gRnb = genreCounts[ProfileTitle.GENRE_RNB] ?: 0
        val gBallad = genreCounts[ProfileTitle.GENRE_BALLAD] ?: 0
        val gIndie = genreCounts[ProfileTitle.GENRE_INDIE] ?: 0
        val gLofi = genreCounts[ProfileTitle.GENRE_LOFI] ?: 0
        val gEdm = genreCounts[ProfileTitle.GENRE_EDM] ?: 0
        val gKpop = genreCounts[ProfileTitle.GENRE_KPOP] ?: 0
        val gUsuk = genreCounts[ProfileTitle.GENRE_USUK] ?: 0
        val gJpop = genreCounts[ProfileTitle.GENRE_JPOP] ?: 0

        if ((nightSeconds + morningSeconds) >= 10 * 3600) add(ProfileTitle.FROST_LISTENER)
        if ((gBallad + gIndie) >= 25) add(ProfileTitle.WINTER_MELODY)
        if (collectionCount >= 3) add(ProfileTitle.CAT_CAFE_VIBER)
        if (nightSeconds >= 12 * 3600) add(ProfileTitle.LATE_PURR)
        if (totalPlays >= 100) add(ProfileTitle.BLADE_OF_RHYTHM)
        if (totalListenSec >= 60 * 3600) add(ProfileTitle.SILENT_DUELIST)
        if (eveningSeconds >= 15 * 3600) add(ProfileTitle.LANTERN_KEEPER)
        if ((gLofi + gIndie) >= 30) add(ProfileTitle.PEACEFUL_SOUL)
        if (likedCount >= 50) add(ProfileTitle.DREAM_WEAVER)
        if ((gIndie + gRnb) >= 25) add(ProfileTitle.VELVET_VOICE)
        if (uniqueTracks >= 200) add(ProfileTitle.VINYL_COLLECTOR)
        if (gEdm >= 30) add(ProfileTitle.BASS_DROPPER)
        if (nightSeconds >= 35 * 3600) add(ProfileTitle.NIGHT_NOBLE)
        if (profileLikesGiven >= 15) add(ProfileTitle.CRIMSON_WALTZ)
        if (longestStreakDays >= 10) add(ProfileTitle.CLOCKWORK_MIND)
        if (totalListenSec >= 20 * 3600 && uniqueTracks >= 50) add(ProfileTitle.RETRO_ENGINEER)
        if (economy.claimedQuestKeys.size >= 20) add(ProfileTitle.KOI_FORTUNE)
        if (totalListenSec >= 15 * 3600 && activeDays >= 5) add(ProfileTitle.FLOW_STATE)
        if (uniqueArtists >= 80) add(ProfileTitle.STAR_VOYAGER)
        if ((gRap + gLofi) >= 30) add(ProfileTitle.ZERO_GRAVITY)
        if ((morningSeconds + afternoonSeconds) >= 25 * 3600) add(ProfileTitle.FOREST_WHISPER)
        if (gIndie >= 25) add(ProfileTitle.NATURE_HARMONY)
        if (totalListenSec >= 250 * 3600) add(ProfileTitle.VALKYRIE_CHOSEN)
        if (totalListenSec >= 100 * 3600) add(ProfileTitle.EPIC_ANTHEM)
        if ((gJpop + gUsuk) >= 25) add(ProfileTitle.RETRO_DRIVER)
        if (maxSingleTrackPlays >= 50) add(ProfileTitle.NEON_CASSETTE)
        if (economy.ownedFrames.size >= 5) add(ProfileTitle.SUN_PHARAOH)
        if (economy.claimedQuestKeys.size >= 50 || economy.gems >= 2000) add(ProfileTitle.GOLDEN_PYRAMID)
        if (economy.claimedQuestKeys.size >= 10) add(ProfileTitle.HIGH_SCORE_KING)
        if ((gEdm + gJpop) >= 25) add(ProfileTitle.CHIPTUNE_HERO)
        if (musicChatsSent >= 10) add(ProfileTitle.PURE_MELODY)
        if (profileLikesGiven >= 10 && musicChatsSent >= 15) add(ProfileTitle.SKY_GUARDIAN)
        if ((gRap + gEdm) >= 35) add(ProfileTitle.TOXIC_BEAT)
        if (totalPlays >= 500) add(ProfileTitle.OVERDRIVE_CORE)
        if (uniqueArtists >= 40) add(ProfileTitle.FATE_READER)
        if (economy.claimedTitleIds.size >= 15) add(ProfileTitle.MYSTIC_ORACLE)
        if ((gVpop + gBallad) >= 30) add(ProfileTitle.SIREN_CALL)
        if (totalListenSec >= 40 * 3600) add(ProfileTitle.DEEP_TIDE)
        if (totalPlays >= 1000) add(ProfileTitle.VOLCANIC_ENERGY)
        if (gEdm >= 40) add(ProfileTitle.TITAN_BASS)
        if ((gVpop + gKpop) >= 25) add(ProfileTitle.SUMMER_CRUSH)
        if (likedCount >= 30) add(ProfileTitle.SWEET_RHYTHM)
        if (totalListenSec >= 75 * 3600) add(ProfileTitle.PHANTOM_STEP)
        if (nightSeconds >= 50 * 3600) add(ProfileTitle.SILENT_NIGHT)
        if ((economy.ownedCardEffects.size + economy.ownedNameEffects.size) >= 3) add(ProfileTitle.CRYSTAL_EAR)
        if (economy.ownedNameFonts.size >= 2) add(ProfileTitle.ROYAL_AMETHYST)
        if (economy.ownedFrames.isNotEmpty() && economy.ownedCardEffects.isNotEmpty() && economy.ownedNameEffects.isNotEmpty()) add(ProfileTitle.MECHA_PILOT)
        if (totalListenSec >= 10 * 3600 && likedCount >= 20) add(ProfileTitle.HYPER_SYNC)
        if (totalListenSec >= 2_500 * 3600) add(ProfileTitle.ECLIPSE_MONARCH)
        if (longestStreakDays >= 100) add(ProfileTitle.ETERNAL_LISTENER)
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
        afternoonSeconds = recap.timeOfDaySeconds.getOrElse(1) { 0 },
        eveningSeconds = recap.timeOfDaySeconds.getOrElse(2) { 0 },
        nightSeconds = recap.timeOfDaySeconds.getOrElse(3) { 0 },
        weekendSeconds = weekendListenSeconds(events),
        totalPlays = recap.totalPlays,
        maxSingleTrackPlays = recap.topTracks.maxOfOrNull { it.playCount } ?: 0,
        uniqueTracks = recap.uniqueTracks,
        uniqueArtists = recap.uniqueArtists,
        maxArtistPlays = recap.topArtists.maxOfOrNull { it.playCount } ?: 0,
        likedCount = likedCount,
        collectionCount = collectionCount,
        activeDays = recap.activeDays,
        longestStreakDays = recap.longestStreakDays,
        profileLikesGiven = economy.likedProfileIds.size,
        musicChatsSent = economy.totalMusicChatsSent,
        communityUploads = economy.communityUploadCount,
        controlledWeekSlot = hasControlledTimeSlotForWeek(events),
        genreCounts = genrePlayCounts(events),
        economy = economy,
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
    val nameFont: NameFont = NameFont.DEFAULT,
    val profileCardEffect: ProfileCardEffect = ProfileCardEffect.NONE,
    val profileBanner: String = "BANNER_DEFAULT",
    val titleId: String? = null,
    val totalSeconds: Long = 0L,
    val monthSeconds: Long = 0L,
    val totalPlays: Int = 0,
    val monthPlays: Int = 0,
    val monthKey: String = "",
    val topTracks: List<TrackStat> = emptyList(),
    val rankedTracks: List<TrackStat> = emptyList(),
    val topArtists: List<ArtistStat> = emptyList(),
    val profileUpdatedAtMs: Long = 0L,
    val nameUpdatedAtMs: Long = 0L,
    val economy: ProfileEconomy? = null,
    val nowPlaying: NowPlayingStatus? = null,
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
    "Cuốn lắm",
    "Đêm khuya",
    "Tặng bạn",
    "Suy quá",
    "Lên nhạc",
    "Chill nhẹ",
)

val MUSIC_CHAT_VIBES_EN: List<String> = listOf(
    "Fire track",
    "Late night",
    "For you",
    "In my feels",
    "Turn it up",
    "Chill vibe",
)

fun musicChatVibes(lang: AppLanguage): List<String> = if (lang == AppLanguage.EN) MUSIC_CHAT_VIBES_EN else MUSIC_CHAT_VIBES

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
    val alternates: List<List<LyricLine>> = emptyList(),
)

@Immutable
data class UserProfile(
    val name: String = "Cal",
    val avatarPath: String? = null,
    val selectedGenres: List<String> = emptyList(),
    val onboardingDone: Boolean = false,
    val uiStyle: UiStyle = UiStyle.DEFAULT,
    val navBarStyle: NavBarStyle = NavBarStyle.LIQUID_3_1,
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
    val lyricsStyle: LyricsStyle = LyricsStyle.CLASSIC,
    val lyricsColorHex: Long = 0xFFFFFFFFL,
    val smoothEndFade: Boolean = true,
    val crossfadeSec: Int = 5,
    val normalizeVolume: Boolean = true,
    val streamMode: StreamSourceMode = StreamSourceMode.AUTO_FASTEST,
    val searchScope: SearchScope = SearchScope.ALL,
    val profileCardColorHex: Long = 0xFF142E27,
    val avatarFrame: AvatarFrame = AvatarFrame.NONE,
    val nameEffect: NameEffect = NameEffect.DEFAULT,
    val nameFont: NameFont = NameFont.DEFAULT,
    val profileCardEffect: ProfileCardEffect = ProfileCardEffect.NONE,
    val profileBanner: String = "BANNER_DEFAULT",
    val selectedTitleId: String? = ProfileTitle.NEWBIE.id,
    val profileUpdatedAtMs: Long = 0L,
    val nameUpdatedAtMs: Long = 0L,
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
data class AutoMixEntry(
    val track: Track,
    val rank: Int,
    val playCount: Int,
    val totalListenSec: Int,
    val score: Double,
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

enum class RecapPeriod(val label: String, val labelEn: String = label) {
    MONTH("Theo tháng", "Monthly"),
    YEAR("Theo năm", "Yearly"),
    ALL("Tất cả", "All Time");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

@Immutable
data class SavedRecapTicket(
    val id: String,
    val editionYear: String,
    val periodLabel: String,
    val userName: String,
    val totalSeconds: Int,
    val totalPlays: Int,
    val activeDays: Int,
    val longestStreakDays: Int,
    val peakHour: Int,
    val personaTitle: String,
    val topTracks: List<String> = emptyList(),
    val topArtists: List<String> = emptyList(),
    val artistRankLabel: String = "",
    val savedAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class ArtistListenerStanding(
    val artistName: String,
    val rank: Int,
    val totalListeners: Int,
    val topPercent: Int,
    val mySeconds: Int,
    val isCommunityVerified: Boolean,
) {
    fun shortBadge(): String = when {
        totalListeners <= 1 -> "NGƯỜI NGHE #1 TIÊN PHONG · TOP 1%"
        rank == 1 -> "NGƯỜI NGHE NHIỀU NHẤT #1 / $totalListeners · TOP 1%"
        else -> "NGƯỜI NGHE NHIỀU THỨ #$rank / $totalListeners · TOP ${topPercent.coerceIn(1, 99)}%"
    }
}

// Danh sách thể loại hiện đại cho người nghe trẻ Việt Nam (ưu tiên nghệ sĩ 2023-2026, tránh truy vấn chung dễ ra nhạc xưa/liên khúc)
val GENRE_QUERIES: Map<String, List<String>> = mapOf(
    "V-Pop" to listOf(
        "Sơn Tùng M-TP SOOBIN Wren Evans",
        "HIEUTHUHAI Dương Domic Quang Hùng MasterD",
        "RHYDER AMEE Hoàng Dũng tlinh",
    ),
    "R&B Việt" to listOf(
        "tlinh VSTRA Wren Evans R&B",
        "GREY D marzuz Mỹ Anh T.R.I",
        "buitruonglinh Hoàng Tôn JustaTee R&B",
    ),
    "R&B / Soul" to listOf(
        "SZA Summer Walker Frank Ocean",
        "Daniel Caesar Giveon Brent Faiyaz",
        "The Weeknd Kali Uchis Bryson Tiller",
    ),
    "Rap Việt" to listOf(
        "MCK Obito Wxrdie HIEUTHUHAI",
        "Low G Dangrangto B Ray Andree Right Hand",
        "24k.Right Pháp Kiều HURRYKNG Double2T",
    ),
    "Indie Việt" to listOf(
        "Vũ Chillies Thắng Ngọt",
        "Thịnh Suy Madihu Cá Hồi Hoang",
        "Trang The Flob Minh Đinh Hoàng Dũng",
    ),
    "Ballad Việt" to listOf(
        "Hoàng Dũng Quân AP Anh Tú Atus",
        "buitruonglinh Vũ Cát Tường Trung Quân",
        "Hòa Minzy Erik Đức Phúc ballad",
    ),
    "Nhạc Buồn" to listOf(
        "Vũ Thịnh Suy buitruonglinh suy",
        "Obito tlinh Đạt G nhạc buồn",
        "Khói Madihu Low G chill buồn",
    ),
    "New Wave" to listOf(
        "Kiddi Lil Liem",
        "Hoo Eren nhạc",
        "BIG WIND Lil Liem Dangrangto",
    ),
    "Cloud Rap" to listOf(
        "Lil Liem Kiddi cloud rap",
        "Eren Hoo Dangrangto",
        "Khói Obito melodic rap việt",
    ),
    "Bolero & Trữ Tình" to listOf(
        "Bolero trữ tình hay nhất",
        "Lệ Quyên Quang Lê Mạnh Quỳnh Như Quỳnh",
        "nhạc vàng trữ tình chọn lọc",
    ),
    "Remix / Vinahouse" to listOf(
        "nhạc trẻ remix TikTok 2025 hot",
        "Vinahouse remix HIEUTHUHAI SOOBIN",
        "EDM remix nhạc trẻ Việt sôi động",
    ),
    "Acoustic" to listOf(
        "Hoàng Dũng Thịnh Suy acoustic",
        "Vũ Trang Madihu guitar mộc",
        "buitruonglinh GREY D acoustic live",
    ),
    "Jazz" to listOf(
        "Laufey Clairo Beabadoobee jazz pop",
        "Grentperez Berlioz Alfa Mist modern jazz",
        "Tom Misch FKJ Robert Glasper neo soul jazz",
    ),
    "Lo-Fi / Tập Trung" to listOf(
        "Nujabes J Dilla chillhop beats",
        "Lofi Girl chill beats study",
        "Vũ Thịnh Suy lofi chill việt",
    ),
    "Nhạc Phim (OST)" to listOf(
        "K-Drama OST 2024 2025 hits",
        "Anime OST YOASOBI Kenshi Yonezu Ado",
        "OST phim Việt hiện đại",
    ),
    "K-Pop" to listOf(
        "NewJeans aespa LE SSERAFIM",
        "ILLIT BABYMONSTER KISS OF LIFE",
        "Jungkook Jennie Rosé G-Dragon",
    ),
    "US-UK Pop" to listOf(
        "Sabrina Carpenter Billie Eilish Chappell Roan",
        "The Weeknd SZA Olivia Rodrigo",
        "Bruno Mars Dua Lipa Charlie Puth",
    ),
    "EDM" to listOf(
        "Fred again Illenium Gryffin",
        "Martin Garrix Calvin Harris Zedd",
        "Alan Walker Porter Robinson Madeon",
    ),
    "J-Pop / City Pop" to listOf(
        "YOASOBI Fujii Kaze Vaundy",
        "Ado Kenshi Yonezu Creepy Nuts",
        "imase King Gnu Official HIGE DANDism",
    ),
    "Rock" to listOf(
        "Chillies Ngọt The Flob Cá Hồi Hoang",
        "RADWIMPS ONE OK ROCK Linkin Park",
        "Arctic Monkeys The 1975 Maneskin",
    ),
    "Phonk / Gym" to listOf(
        "Phonk drift Kordhell DVRST",
        "Brazilian phonk gym bass",
        "PlayaPhonk Interworld phonk",
    ),
)

/** Bộ lọc chất lượng cho đề xuất thể loại: loại liên khúc dài, nhạc xưa/bolero/karaoke khi người dùng không chọn Bolero. */
object GenreFeedFilter {
    private val OLD_OR_SPAM_REGEX = Regex(
        """(liên\s*khúc|tuyển\s*tập|nhạc\s*xưa|nhạc\s*vàng|bolero|phòng\s*trà|karaoke|nhạc\s*sống|organ|cải\s*lương|quan\s*họ|1\s*giờ|2\s*giờ|3\s*giờ|full\s*album|nonstop\s*201|8x\s*9x|hoài\s*niệm)""",
        RegexOption.IGNORE_CASE,
    )
    private val LONG_OK_GENRES = setOf("Lo-Fi / Tập Trung", "Remix / Vinahouse")
    private val LEGACY_GENRE_ALIASES = mapOf(
        "Hip-Hop" to "Rap Việt",
        "R&B" to "R&B Việt",
        "Indie" to "Indie Việt",
        "Ballad" to "Ballad Việt",
        "US-UK" to "US-UK Pop",
        "Lo-Fi" to "Lo-Fi / Tập Trung",
        "J-Pop" to "J-Pop / City Pop",
        "Phonk" to "Phonk / Gym",
    )

    fun canonicalGenre(genre: String): String = LEGACY_GENRE_ALIASES[genre] ?: genre

    fun queriesFor(genre: String): List<String> {
        val key = canonicalGenre(genre)
        return GENRE_QUERIES[key] ?: listOf("$key 2025", "$key modern hits", "$key top tracks")
    }

    fun filterForGenre(
        genre: String,
        tracks: List<Track>,
        dislikedIds: Set<String> = emptySet(),
    ): List<Track> {
        val canonical = canonicalGenre(genre)
        val allowBolero = canonical.contains("Bolero", ignoreCase = true)
        val allowLong = canonical in LONG_OK_GENRES
        val cleaned = tracks.filter { t ->
            if (t.id in dislikedIds) return@filter false
            if (!allowLong && t.durationSec > 660) return@filter false
            if (!allowBolero && OLD_OR_SPAM_REGEX.containsMatchIn("${t.title} ${t.artist}")) return@filter false
            true
        }
        // Nếu lọc quá chặt làm rỗng hẳn danh sách thì chỉ bỏ bài đã dislike để không bao giờ mất trắng mục đề xuất
        return if (cleaned.isNotEmpty()) cleaned else tracks.filterNot { it.id in dislikedIds }
    }
}

val GENRE_LIST: List<String> = GENRE_QUERIES.keys.toList()

val SPOTIFY_RADIO_PASTELS: List<Long> = listOf(
    0xFFA9A9FA, // Periwinkle Lavender
    0xFF9CF0DF, // Mint Aqua
    0xFFD8A8FA, // Soft Orchid
    0xFFFFC1A1, // Warm Apricot
    0xFFF5E693, // Butter Yellow
    0xFFFCACC8, // Blush Rose
    0xFF9CCEFD, // Sky Mist
)

@Immutable
data class RadioMixCardData(
    val id: String,
    val title: String,
    val badge: String = "RADIO",
    val subtitle: String,
    val centerThumb: String?,
    val leftThumb: String?,
    val rightThumb: String?,
    val pastelHex: Long,
    val tracks: List<Track>,
)

fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

fun formatListenTotal(seconds: Int, lang: AppLanguage = AppLanguage.VI): String {
    val safe = seconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    return if (lang == AppLanguage.EN) {
        when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes} min"
            else -> "${safe}s"
        }
    } else {
        when {
            hours > 0 -> "${hours}g ${minutes}p"
            minutes > 0 -> "${minutes} phút"
            else -> "${safe} giây"
        }
    }
}

/**
 * Danh hiệu độ gắn bó theo tổng giờ nghe của từng bài hát:
 * < 10p: khe trống nhỏ · 10p Sắt · 30p Đồng · 1h Bạc · 5h Vàng · 10h Bạch Kim · 25h Kim Cương.
 */
enum class TrackMasteryTier(
    val minSec: Int,
    val labelVi: String,
    val labelEn: String,
    val colorHex: Long,
) {
    IRON(10 * 60, "Sắt", "Iron", 0xFFA1A9B8L),
    BRONZE(30 * 60, "Đồng", "Bronze", 0xFFE0925EL),
    SILVER(60 * 60, "Bạc", "Silver", 0xFFE6EDF7L),
    GOLD(5 * 3600, "Vàng", "Gold", 0xFFFACC15L),
    PLATINUM(10 * 3600, "Bạch Kim", "Platinum", 0xFF38E8E1L),
    DIAMOND(25 * 3600, "Kim Cương", "Diamond", 0xFFC084FCL);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelVi

    companion object {
        const val FIRST_TIER_SEC: Int = 10 * 60

        fun fromListenSeconds(totalSec: Int): TrackMasteryTier? {
            if (totalSec < FIRST_TIER_SEC) return null
            return entries.lastOrNull { totalSec >= it.minSec }
        }

        fun formatListenShort(totalSec: Int, lang: AppLanguage = AppLanguage.VI): String {
            val safe = totalSec.coerceAtLeast(0)
            val totalMin = safe / 60
            val hours = totalMin / 60
            val remMin = totalMin % 60
            return if (lang == AppLanguage.EN) {
                when {
                    hours > 0 && remMin > 0 -> "${hours}h${remMin}m"
                    hours > 0 -> "${hours}h"
                    else -> "${totalMin}m"
                }
            } else {
                when {
                    hours > 0 && remMin > 0 -> "${hours}g${remMin}p"
                    hours > 0 -> "${hours}g"
                    else -> "${totalMin}p"
                }
            }
        }
    }
}
