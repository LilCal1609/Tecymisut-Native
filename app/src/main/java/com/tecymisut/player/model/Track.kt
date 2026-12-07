package com.tecymisut.player.model

import androidx.compose.runtime.Immutable

enum class TrackSource {
    YOUTUBE,
    LOCAL,
    COMMUNITY,
}

enum class SearchScope(val label: String, val labelEn: String = label) {
    ALL("Tất cả", "All"),
    YT_MUSIC("YT Music", "YT Music"),
    YOUTUBE("YouTube", "YouTube");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

enum class UiStyle(val label: String, val desc: String, val labelEn: String = label, val descEn: String = desc) {
    DEFAULT("Mặc định (OLED)", "Nền đen thuần OLED tối giản, tiết kiệm pin", "Default (OLED)", "Pure pitch-black OLED minimalist theme, battery friendly"),
    LIQUID_GLASS("Liquid Glass", "Kính mờ dễ đọc, viền bắt sáng & nền loang màu", "Liquid Glass", "Crisp frosted glass, specular highlights & ambient glow");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc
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
    val topArtist: String? = null,
    val avatarFrame: AvatarFrame = AvatarFrame.NONE,
    val nameEffect: NameEffect = NameEffect.DEFAULT,
    val nameFont: NameFont = NameFont.DEFAULT,
    val profileCardEffect: ProfileCardEffect = ProfileCardEffect.NONE,
    val titleId: String? = null,
    val cardColorHex: Long = 0xFF142E27,
)

enum class CosmeticRarity(val label: String, val labelEn: String, val colorHex: Long) {
    BASIC("Cơ bản", "Basic", 0xFF94A3B8),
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
    );

    val isStoreItem: Boolean get() = gemPrice > 0
    val isTitleReward: Boolean get() = rewardTitleId != null

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun displayLabel(lang: AppLanguage, unlocked: Boolean): String =
        if (isSecret && !unlocked) (if (lang == AppLanguage.EN) "??? · Supreme Mystery" else "??? · Bí Ẩn Tối Thượng") else label(lang)
    fun unlockHint(lang: AppLanguage): String = if (lang == AppLanguage.EN) unlockHintEn else unlockHint
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc
    fun displayDesc(lang: AppLanguage, unlocked: Boolean): String =
        if (isSecret && !unlocked) (if (lang == AppLanguage.EN) "A forbidden relic shrouded in cosmic mist. Only those who transcend 10,000 hours may witness its true form..." else "Thánh tích bị phong ấn trong màn sương vũ trụ. Chỉ ai chạm tới 10.000 giờ nghe nhạc mới có thể hé lộ chân diện...") else desc(lang)

    fun isUnlocked(totalListenSec: Int, ownedFrames: Set<String> = emptySet()): Boolean {
        if (name in ownedFrames) return true
        if (gemPrice > 0 || rewardTitleId != null) return false
        return totalListenSec >= minListenMin * 60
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
    );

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
    INFERNO_FLAME_NAME("Lửa Rồng Cháy Rực", "Dragonfire Blaze", "Mua bằng 1.650 Gem hoặc Combo Hắc Long", "Buy for 1,650 Gems or Abyssal Bundle", 0, listOf(0xFFFF3D00, 0xFFFFD54F, 0xFFFF1744, 0xFFFF9100), true, gemPrice = 1650, glowColorHex = 0xAAFF3D00, rarity = CosmeticRarity.LEGENDARY, vfxStyle = NameVfxStyle.FLAME, comboId = "abyssal_inferno");

    val isStoreItem: Boolean get() = gemPrice > 0
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun unlockHint(lang: AppLanguage): String = if (lang == AppLanguage.EN) unlockHintEn else unlockHint

    fun isUnlocked(totalListenSec: Int, ownedEffects: Set<String> = emptySet()): Boolean {
        if (name in ownedEffects) return true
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
) {
    DEFAULT("Mặc định", "Modern Sans", "Miễn phí", "Free", 0, CosmeticRarity.BASIC, 1.0f, 0xFF94A3B8),
    ROYAL_SERIF("Hoàng Gia Serif", "Royal Serif", "Miễn phí", "Free", 0, CosmeticRarity.BASIC, 1.04f, 0xFFFFD54F),
    CYBER_TECH("Chiến Giáp Cyber", "Cyber Tech", "Miễn phí", "Free", 0, CosmeticRarity.BASIC, 1.0f, 0xFF38F9FF),
    CALLIGRAPHY("Thư Pháp Bay Bổng", "Calligraphy", "Mua bằng 450 Gem", "Buy for 450 Gems", 450, CosmeticRarity.RARE, 1.05f, 0xFFFF85B3),
    PIXEL_RETRO("Pixel Retro 8-Bit", "Retro Pixel", "Mua bằng 500 Gem", "Buy for 500 Gems", 500, CosmeticRarity.RARE, 1.22f, 0xFF1ED760),
    STREET_BOLD("Đường Phố Nổi Bật", "Street Block", "Mua bằng 550 Gem", "Buy for 550 Gems", 550, CosmeticRarity.RARE, 0.92f, 0xFFFF9100),
    STENCIL_TACTICAL("Quân Sự Stencil", "Tactical Stencil", "Mua bằng 650 Gem", "Buy for 650 Gems", 650, CosmeticRarity.EPIC, 0.98f, 0xFFC084FC),
    RETRO_SCRIPT("Cổ Điển Quyến Rũ", "Vintage Script", "Mua bằng 750 Gem", "Buy for 750 Gems", 750, CosmeticRarity.EPIC, 1.06f, 0xFFFF4D6D);

    val isStoreItem: Boolean get() = gemPrice > 0
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun unlockHint(lang: AppLanguage): String = if (lang == AppLanguage.EN) unlockHintEn else unlockHint
    fun isUnlocked(ownedNameFonts: Set<String> = emptySet()): Boolean =
        gemPrice <= 0 || name in ownedNameFonts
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
) {
    // --- DANH HIỆU TỐI THƯỢNG BÍ ẨN (10.000 GIỜ NGHE NHẠC) ---
    ETERNAL_SOVEREIGN(
        id = "eternal_sovereign",
        badge = "Vĩnh Hằng Thanh Âm", badgeEn = "Eternal Sovereign",
        icon = "⚜️", colorHex = 0xFFFFE57F,
        requirement = "Bí ẩn tối thượng · Đạt mốc không tưởng 10.000 giờ nghe nhạc",
        requirementEn = "Supreme mystery · Reach the transcendent 10,000 listening hours milestone",
        gemReward = 2000, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.ETERNAL_SOVEREIGN,
        isSecret = true,
    ),

    // --- 3 SIÊU DANH HIỆU CỰC KHÓ (tặng Gem khủng + Khung Thần Thoại Độc Quyền!) ---
    TIME_CONTROLLER(
        id = "time_controller",
        badge = "Kẻ Kiểm Soát Thời Gian", badgeEn = "Time Controller",
        icon = "⏳", colorHex = 0xFF38BDF8,
        requirement = "Nghe cố định 1 khung giờ (Sáng/Chiều/Tối/Đêm) suốt 7 ngày liên tiếp (các khung giờ khác ≤ 10%/ngày)",
        requirementEn = "Listen in 1 fixed time slot (Morning/Afternoon/Evening/Night) for 7 straight days (other slots ≤ 10%/day)",
        gemReward = 400, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.CHRONO_MASTER,
    ),
    MUSIC_IS_LIFE(
        id = "music_is_life",
        badge = "Nhạc Là Mạng Sống", badgeEn = "Music Is Life",
        icon = "🌌", colorHex = 0xFFFF4D6D,
        requirement = "Đạt tổng thời gian nghe nhạc 1.000 giờ",
        requirementEn = "Reach 1,000 total listening hours",
        gemReward = 500, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.SOUL_SYMPHONY,
    ),
    MUSIC_WIZARD(
        id = "music_wizard",
        badge = "Phù Thủy Âm Nhạc", badgeEn = "Music Wizard",
        icon = "🧙", colorHex = 0xFFC084FC,
        requirement = "Đăng tải 100 bài hát hoặc Beat lên Nhạc cộng đồng / Kho Beat",
        requirementEn = "Upload 100 songs or beats to Community Music / Beat Store",
        gemReward = 500, category = TitleCategory.MYTHIC, rewardFrame = AvatarFrame.ARCANE_MAESTRO,
    ),

    // --- 13 Thành tích cũ ---
    NEWBIE("newbie", "Tân Binh Giai Điệu", "Melody Rookie", "🎵", 0xFF7DD3FC, "Mở sẵn cho mọi thành viên Tecymisut", "Unlocked for every Tecymisut member", 30),
    MUSIC_LOVER("music_lover", "Tín Đồ Âm Nhạc", "Music Lover", "🎧", 0xFF1ED760, "Nghe tích luỹ từ 5 giờ trở lên", "Listen for 5+ total hours", 50),
    GRINDER("grinder", "Chiến Thần Cày Nhạc", "Beat Grinder", "⚡", 0xFFFFB300, "Nghe tích luỹ từ 30 giờ trở lên", "Listen for 30+ total hours", 100),
    LEGEND("legend", "Huyền Thoại Thính Giả", "Listener Legend", "👑", 0xFFFFD54F, "Nghe tích luỹ từ 150 giờ trở lên (Tặng khung Hoàng Kim)", "Listen for 150+ hours (Grants Royal Gold Frame)", 200, rewardFrame = AvatarFrame.GOLD_ROYAL),
    IMMORTAL("immortal", "Bậc Thầy Bất Tử", "Immortal Master", "🔥", 0xFFFF5252, "Nghe tích luỹ từ 500 giờ trở lên (Tặng khung Hào Quang 7 Sắc)", "Listen for 500+ hours (Grants Rainbow Halo Frame)", 350, rewardFrame = AvatarFrame.RAINBOW_HALO),
    NIGHT_OWL("night_owl", "Cú Đêm Sâu Lắng", "Night Owl", "🌙", 0xFFA78BFA, "Nghe tích luỹ 5 giờ khung đêm (22h–04h)", "Listen 5+ hours during late night (22:00–04:00)", 80),
    EARLY_BIRD("early_bird", "Người Đón Bình Minh", "Early Bird", "🌅", 0xFFFDBA74, "Nghe tích luỹ 5 giờ khung sáng (05h–11h)", "Listen 5+ hours in the morning (05:00–11:00)", 80),
    LOYAL_HEART("loyal_heart", "Kẻ Chung Tình", "Loyal Heart", "💘", 0xFFF472B6, "Nghe lặp lại 1 bài hát từ 30 lượt trở lên", "Play any single song 30+ times", 90),
    EXPLORER("explorer", "Nhà Thám Hiểm", "Sound Explorer", "🧭", 0xFF34D399, "Khám phá từ 100 bài hát khác nhau", "Discover 100+ unique songs", 100),
    SUPER_FAN("super_fan", "Fan Cứng Chính Hiệu", "True Superfan", "🌟", 0xFFFBBF24, "Nghe 1 nghệ sĩ từ 50 lượt trở lên", "Play one artist 50+ times", 120),
    COLLECTOR("collector", "Sưu Tầm Gia", "Track Collector", "💎", 0xFF38BDF8, "Yêu thích 60+ bài hoặc lưu 5+ playlist/tuyển tập", "Favorite 60+ songs or save 5+ playlists/collections", 100),
    STREAK_MASTER("streak_master", "Chuỗi Bất Bại", "Unbroken Streak", "🔥", 0xFFFB7185, "Nghe nhạc liên tiếp 14 ngày không ngắt quãng", "Listen for 14 consecutive days", 180),
    SOCIAL_STAR("social_star", "Ngôi Sao Cộng Đồng", "Community Star", "✨", 0xFFFDE047, "Gửi 20 bài qua Chat nhạc & thích 20 hồ sơ bạn bè", "Share 20 songs in Music Chat & like 20 profiles", 150),

    // --- 10 DANH HIỆU MỚI (7 danh hiệu tặng 7 Khung AVT AAA độc quyền!) ---
    MIDNIGHT_PHANTOM("midnight_phantom", "Bóng Ma Nửa Đêm", "Midnight Phantom", "👻", 0xFFC084FC, "Nghe tích luỹ 20 giờ khung đêm (22h–04h)", "Listen 20+ hours during midnight (22:00–04:00)", 180, rewardFrame = AvatarFrame.PHANTOM_REAPER),
    SOLAR_EMPEROR("solar_emperor", "Hoàng Đế Bình Minh", "Solar Emperor", "☀️", 0xFFFFB300, "Nghe tích luỹ 20 giờ ban ngày (05h–17h)", "Listen 20+ hours during daytime (05:00–17:00)", 180, rewardFrame = AvatarFrame.SOLAR_PHOENIX),
    INFINITE_LOOP("infinite_loop", "Vòng Lặp Vô Tận", "Infinite Loop", "♾️", 0xFF38F9FF, "Nghe lặp lại 1 bài hát từ 100 lượt trở lên", "Replay any single track 100+ times", 160, rewardFrame = AvatarFrame.CRYSTAL_PRISM),
    GRAND_EXPLORER("grand_explorer", "Chinh Phục Đa Vũ Trụ", "Multiverse Explorer", "🪐", 0xFFA855F7, "Khám phá từ 300 bài hát khác nhau trở lên", "Explore 300+ unique tracks", 180, rewardFrame = AvatarFrame.COSMIC_NEBULA),
    DEVOTED_STAN("devoted_stan", "Tín Đồ Huyền Thoại", "Devoted Legend", "🐉", 0xFF1ED760, "Nghe cùng 1 nghệ sĩ từ 150 lượt trở lên", "Play a single artist 150+ times", 170, rewardFrame = AvatarFrame.ROYAL_DRAGON),
    IRON_STREAK("iron_streak", "Ý Chí Thép 30 Ngày", "30-Day Iron Streak", "⚔️", 0xFFFF1744, "Duy trì chuỗi nghe nhạc 30 ngày liên tiếp", "Maintain a 30-day listening streak", 220, rewardFrame = AvatarFrame.BLOOD_MOON),
    BEAT_ARCHITECT("beat_architect", "Kiến Trúc Sư Giai Điệu", "Melody Architect", "🎹", 0xFF00F5D4, "Đăng 25 bài/beat cộng đồng hoặc sở hữu 10+ playlist/tuyển tập", "Upload 25 community tracks/beats or curate 10+ playlists", 200, rewardFrame = AvatarFrame.CYBER_MECHA),
    WEEKEND_VIBER("weekend_viber", "Chiến Thần Cuối Tuần", "Weekend Warrior", "🎉", 0xFFF472B6, "Nghe tích luỹ 15 giờ vào hai ngày cuối tuần (T7 & CN)", "Listen 15+ hours across Saturdays & Sundays", 110),
    MUSIC_AMBASSADOR("music_ambassador", "Đại Sứ Âm Nhạc", "Music Ambassador", "📡", 0xFF38BDF8, "Chia sẻ 50 bài hát qua phòng Chat nhạc", "Share 50 songs via Music Chat", 130),
    HEART_CURATOR("heart_curator", "Kho Báu Trái Tim", "Heart Curator", "💝", 0xFFFB7185, "Lưu từ 150 bài hát Yêu thích trở lên", "Collect 150+ Favorite songs", 120),

    // --- 10 Danh hiệu theo từng thể loại nhạc người dùng nghe ---
    GENRE_VPOP("genre_vpop", "Trái Tim V-Pop", "V-Pop Heart", "🎤", 0xFFFB7185, "Nghe từ 20 lượt nhạc V-Pop", "Play 20+ V-Pop tracks", 80, TitleCategory.GENRE),
    GENRE_RAP("genre_rap", "Linh Hồn Rap Việt", "Hip-Hop Soul", "🎙️", 0xFFF97316, "Nghe từ 20 lượt nhạc Rap / Hip-Hop / Cloud Rap", "Play 20+ Rap / Hip-Hop / Cloud Rap tracks", 80, TitleCategory.GENRE),
    GENRE_RNB("genre_rnb", "Giai Điệu R&B", "R&B Groove", "💜", 0xFFA855F7, "Nghe từ 20 lượt nhạc R&B / Soul", "Play 20+ R&B / Soul tracks", 80, TitleCategory.GENRE),
    GENRE_BALLAD("genre_ballad", "Kẻ Mộng Mơ Ballad", "Ballad Dreamer", "🌧️", 0xFF60A5FA, "Nghe từ 20 lượt nhạc Ballad / Nhạc Buồn", "Play 20+ Ballad / Emotional tracks", 80, TitleCategory.GENRE),
    GENRE_INDIE("genre_indie", "Kẻ Lang Thang Indie", "Indie Wanderer", "🎸", 0xFF34D399, "Nghe từ 20 lượt nhạc Indie / Acoustic", "Play 20+ Indie / Acoustic tracks", 80, TitleCategory.GENRE),
    GENRE_LOFI("genre_lofi", "Bậc Thầy Lo-Fi", "Lo-Fi Maestro", "☕", 0xFF93C5FD, "Nghe từ 20 lượt nhạc Lo-Fi / Chill / Study", "Play 20+ Lo-Fi / Chill / Study tracks", 80, TitleCategory.GENRE),
    GENRE_EDM("genre_edm", "Sứ Giả EDM & Remix", "EDM & Remix Herald", "⚡", 0xFF22D3EE, "Nghe từ 20 lượt nhạc EDM / Remix / Phonk / Vinahouse", "Play 20+ EDM / Remix / Phonk tracks", 80, TitleCategory.GENRE),
    GENRE_KPOP("genre_kpop", "Tín Đồ K-Pop", "K-Pop Stan", "🌟", 0xFFF472B6, "Nghe từ 20 lượt nhạc K-Pop", "Play 20+ K-Pop tracks", 80, TitleCategory.GENRE),
    GENRE_USUK("genre_usuk", "Công Dân US-UK", "US-UK Citizen", "🌍", 0xFFFBBF24, "Nghe từ 20 lượt nhạc US-UK Pop / Rock", "Play 20+ US-UK Pop / Rock tracks", 80, TitleCategory.GENRE),
    GENRE_JPOP("genre_jpop", "Lữ Khách J-Pop / OST", "J-Pop & OST Traveler", "🌸", 0xFFFDA4AF, "Nghe từ 20 lượt nhạc J-Pop / Anime / OST", "Play 20+ J-Pop / Anime / OST tracks", 80, TitleCategory.GENRE);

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
        nightSeconds: Int,
        weekendSeconds: Int = 0,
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
        // 10 danh hiệu thể loại
        genreCounts.forEach { (title, plays) ->
            if (plays >= 20) add(title)
        }
        // 3 siêu danh hiệu cực khó + 1 danh hiệu Tối Thượng 10.000 giờ
        if (controlledWeekSlot) add(ProfileTitle.TIME_CONTROLLER)
        if (totalListenSec >= 1000 * 3600) add(ProfileTitle.MUSIC_IS_LIFE)
        if (communityUploads >= 100) add(ProfileTitle.MUSIC_WIZARD)
        if (totalListenSec >= 10_000 * 3600) add(ProfileTitle.ETERNAL_SOVEREIGN)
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
        nightSeconds = recap.timeOfDaySeconds.getOrElse(3) { 0 },
        weekendSeconds = weekendListenSeconds(events),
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
    val nameFont: NameFont = NameFont.DEFAULT,
    val profileCardEffect: ProfileCardEffect = ProfileCardEffect.NONE,
    val titleId: String? = null,
    val totalSeconds: Long = 0L,
    val monthSeconds: Long = 0L,
    val totalPlays: Int = 0,
    val topTracks: List<TrackStat> = emptyList(),
    val topArtists: List<ArtistStat> = emptyList(),
    val profileUpdatedAtMs: Long = 0L,
    val nameUpdatedAtMs: Long = 0L,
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

val MUSIC_CHAT_VIBES_EN: List<String> = listOf(
    "🔥 Fire track",
    "🌙 Late night",
    "🎧 For you",
    "💔 In my feels",
    "⚡ Turn it up",
    "☕ Chill vibe",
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
    val nameFont: NameFont = NameFont.DEFAULT,
    val profileCardEffect: ProfileCardEffect = ProfileCardEffect.NONE,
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
