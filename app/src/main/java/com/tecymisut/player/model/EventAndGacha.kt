package com.tecymisut.player.model

import androidx.compose.runtime.Immutable
import kotlin.random.Random

/**
 * Nền ảnh động cho thẻ Hồ sơ kiểu Discord (bao gồm nền Giáng Sinh LIMIT từng năm/mùa).
 */
enum class ProfileBanner(
    val label: String,
    val labelEn: String,
    val desc: String,
    val descEn: String,
    val rarity: CosmeticRarity,
    val colors: List<Long>,
    val gemPrice: Int = 0,
    val snowballPrice: Int = 0,
    val isLimit: Boolean = false,
    val seasonTag: String? = null,
    val animated: Boolean = true,
) {
    BANNER_DEFAULT(
        "OLED Tối Giản", "Minimal OLED",
        "Nền chuyển sắc tối giản ăn theo màu thẻ hồ sơ",
        "Clean atmospheric gradient matching your card color",
        CosmeticRarity.BASIC, listOf(0xFF142E27, 0xFF0A0E14), animated = false,
    ),
    BANNER_XMAS_2026_SNOWFALL(
        "Đêm Tuyết Giáng Sinh 2026", "Christmas Snowfall 2026",
        "Rừng thông đêm đông cùng bông tuyết nhiều lớp & ánh đèn vàng bokeh ấm áp",
        "Midnight pine silhouette with layered falling snow & warm festive bokeh",
        CosmeticRarity.EPIC, listOf(0xFF0B1F3A, 0xFF38BDF8, 0xFFFEF08A),
        snowballPrice = 400, isLimit = true, seasonTag = "LIMIT · Đông 2026",
    ),
    BANNER_XMAS_2026_FIREPLACE(
        "Lò Sưởi Đêm Noel 2026", "Cozy Noel Hearth 2026",
        "Tàn lửa hổ phách bốc lên ấm áp kết hợp ánh sáng lò sưởi nhịp nhàng",
        "Rising warm amber embers with cozy hearth glow and winter frost edges",
        CosmeticRarity.LEGENDARY, listOf(0xFF3B120C, 0xFFF97316, 0xFFFDE047),
        snowballPrice = 680, isLimit = true, seasonTag = "LIMIT · Đông 2026",
    ),
    BANNER_XMAS_2026_AURORA(
        "Bắc Cực Quang 2026", "Polar Aurora 2026",
        "Dải cực quang xanh-tím uốn lượn trên đỉnh núi tuyết & mưa sao băng tuyết",
        "Flowing emerald-violet northern lights over snow peaks & crystal starfall",
        CosmeticRarity.MYTHIC, listOf(0xFF062233, 0xFF2EE6A6, 0xFFA855F7),
        snowballPrice = 1050, isLimit = true, seasonTag = "LIMIT · Đông 2026",
    ),
    BANNER_CYBER_CITY(
        "Phố Đêm Cyber", "Cyber Skyline",
        "Đường chân trời công nghệ neon với lưới ánh sáng chạy mượt 60fps",
        "Neon cyberpunk skyline with sweeping cyan-magenta light beams",
        CosmeticRarity.EPIC, listOf(0xFF0F172A, 0xFF38F9FF, 0xFFFF2E93),
        gemPrice = 950,
    ),
    BANNER_SAKURA_NIGHT(
        "Đêm Hoa Anh Đào", "Moonlit Sakura",
        "Trăng tròn sáng vằng vặc cùng cánh hoa anh đào bay ngang hồ sơ",
        "Luminous full moon with soft glowing cherry petals drifting past",
        CosmeticRarity.LEGENDARY, listOf(0xFF241029, 0xFFFF85B3, 0xFFFDE68A),
        gemPrice = 1450,
    );

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else desc
    fun isUnlocked(ownedBanners: Set<String>): Boolean = this == BANNER_DEFAULT || name in ownedBanners

    companion object {
        fun byId(id: String?): ProfileBanner = entries.firstOrNull { it.name == id } ?: BANNER_DEFAULT
    }
}

enum class XmasRewardKind { FRAME, BANNER, NAME_EFFECT, NAME_FONT, TITLE, GACHA_TICKET }

@Immutable
data class XmasShopItem(
    val id: String,
    val kind: XmasRewardKind,
    val targetId: String,
    val snowballCost: Int,
    val limitTag: String = "LIMIT · Đông 2026",
    val repeatable: Boolean = false,
)

@Immutable
data class XmasQuestStatus(
    val claimKey: String,
    val title: String,
    val subtitle: String,
    val current: Int,
    val target: Int,
    val ticketReward: Int,
    val claimed: Boolean,
) {
    val completed: Boolean get() = current >= target
    val canClaim: Boolean get() = completed && !claimed
}

object XmasEventEngine {
    const val SEASON_ID = "XMAS_2026"
    const val LIMIT_TAG = "LIMIT · Đông 2026"

    val SHOP_ITEMS: List<XmasShopItem> = listOf(
        XmasShopItem("xshop_frame_frost", XmasRewardKind.FRAME, AvatarFrame.XMAS_2026_FROST_CROWN.name, 1200),
        XmasShopItem("xshop_banner_aurora", XmasRewardKind.BANNER, ProfileBanner.BANNER_XMAS_2026_AURORA.name, 1050),
        XmasShopItem("xshop_name_frost", XmasRewardKind.NAME_EFFECT, NameEffect.XMAS_2026_FROST_GLOW.name, 900),
        XmasShopItem("xshop_frame_wreath", XmasRewardKind.FRAME, AvatarFrame.XMAS_2026_AURORA_WREATH.name, 750),
        XmasShopItem("xshop_banner_hearth", XmasRewardKind.BANNER, ProfileBanner.BANNER_XMAS_2026_FIREPLACE.name, 680),
        XmasShopItem("xshop_title_king", XmasRewardKind.TITLE, ProfileTitle.XMAS_2026_FROST_KING.id, 650),
        XmasShopItem("xshop_font_royal", XmasRewardKind.NAME_FONT, NameFont.XMAS_2026_ROYAL.name, 580),
        XmasShopItem("xshop_frame_bell", XmasRewardKind.FRAME, AvatarFrame.XMAS_2026_CANDY_BELL.name, 450),
        XmasShopItem("xshop_banner_snow", XmasRewardKind.BANNER, ProfileBanner.BANNER_XMAS_2026_SNOWFALL.name, 400),
        XmasShopItem("xshop_title_star", XmasRewardKind.TITLE, ProfileTitle.XMAS_2026_STAR.id, 350),
        XmasShopItem("xshop_frame_globe", XmasRewardKind.FRAME, AvatarFrame.XMAS_2026_SNOW_GLOBE.name, 260),
        XmasShopItem("xshop_gacha_ticket", XmasRewardKind.GACHA_TICKET, "GACHA_TICKET_1", 180, repeatable = true),
    )

    fun isOwned(item: XmasShopItem, eco: ProfileEconomy): Boolean {
        if (item.repeatable) return false
        return when (item.kind) {
            XmasRewardKind.FRAME -> item.targetId in eco.ownedFrames
            XmasRewardKind.BANNER -> item.targetId in eco.ownedBanners
            XmasRewardKind.NAME_EFFECT -> item.targetId in eco.ownedNameEffects
            XmasRewardKind.NAME_FONT -> item.targetId in eco.ownedNameFonts
            XmasRewardKind.TITLE -> item.targetId in eco.claimedTitleIds
            XmasRewardKind.GACHA_TICKET -> false
        }
    }

    fun evaluateQuests(
        events: List<ListenEvent>,
        eco: ProfileEconomy,
        lang: AppLanguage = AppLanguage.VI,
        nowMs: Long = System.currentTimeMillis(),
    ): List<XmasQuestStatus> {
        val en = lang == AppLanguage.EN
        val dKey = QuestEngine.dayKey(nowMs)
        val todayEvents = events.filter { it.timestampMs > 0L && QuestEngine.dayKey(it.timestampMs) == dKey }
        val listenMin = todayEvents.sumOf { it.listenedSec.coerceAtLeast(0) } / 60
        val completedToday = todayEvents.count { it.completed }
        val likesToday = if (eco.dailyDateKey == dKey) eco.dailyLikes else 0

        val defs = listOf(
            XmasQuestStatus(
                claimKey = "xmas26:$dKey:checkin",
                title = if (en) "Daily Christmas Check-in" else "Điểm danh Giáng Sinh hôm nay",
                subtitle = if (en) "Claim 1 free event ticket daily" else "Nhận 1 vé chơi sự kiện mỗi ngày",
                current = 1, target = 1, ticketReward = 1,
                claimed = "xmas26:$dKey:checkin" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "xmas26:$dKey:listen_10",
                title = if (en) "Listen for 10 mins today" else "Nghe nhạc 10 phút hôm nay",
                subtitle = if (en) "Listen 10 mins of music to earn 1 ticket" else "Thưởng thức 10 phút nhạc để nhận +1 vé",
                current = listenMin.coerceAtMost(10), target = 10, ticketReward = 1,
                claimed = "xmas26:$dKey:listen_10" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "xmas26:$dKey:complete_3",
                title = if (en) "Finish 3 full songs" else "Nghe trọn vẹn 3 bài hát",
                subtitle = if (en) "Complete 3 tracks today" else "Nghe hết 3 bài bất kỳ trong ngày",
                current = completedToday.coerceAtMost(3), target = 3, ticketReward = 1,
                claimed = "xmas26:$dKey:complete_3" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "xmas26:$dKey:like_3",
                title = if (en) "Favorite 3 songs today" else "Thả tim 3 bài hát hôm nay",
                subtitle = if (en) "Heart 3 songs today" else "Thêm 3 bài yêu thích để nhận vé",
                current = likesToday.coerceAtMost(3), target = 3, ticketReward = 1,
                claimed = "xmas26:$dKey:like_3" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "xmas26:$dKey:listen_30",
                title = if (en) "Listen for 30 mins today" else "Nghe nhạc 30 phút hôm nay",
                subtitle = if (en) "Bonus festival ticket milestone" else "Mốc thưởng chăm chỉ nhận +2 Vé Giáng Sinh",
                current = listenMin.coerceAtMost(30), target = 30, ticketReward = 2,
                claimed = "xmas26:$dKey:listen_30" in eco.claimedQuestKeys,
            ),
        )
        return defs
    }
}

enum class NameGachaBannerMode { XMAS, FX, FONT, ALL }

@Immutable
data class NameGachaEntry(
    val id: String,
    val isFont: Boolean,
    val rarity: CosmeticRarity,
    val labelVi: String,
    val labelEn: String,
    val accentHex: Long,
)

@Immutable
data class NameGachaPullItem(
    val entry: NameGachaEntry,
    val isNew: Boolean,
    val refundGems: Int,
    val triggeredPity: Boolean,
)

@Immutable
data class NameGachaOutcome(
    val success: Boolean,
    val nextEconomy: ProfileEconomy,
    val results: List<NameGachaPullItem> = emptyList(),
    val totalRefund: Int = 0,
    val error: String? = null,
)

/**
 * Gacha Font Tên & Hiệu ứng Tên — phân cấp độ hiếm chuẩn TecyTest nhưng giảm 1 nửa cả số lượng lẫn tỉ lệ Mythic / Legendary / Epic.
 * Tỉ lệ: 0.75% Mythic · 3.25% Legendary · 13.5% Epic · 82.5% Uncommon (Pity 60 Mythic / 20 Legendary).
 */
object NameStyleGachaEngine {
    const val SINGLE_COST = 120
    const val TEN_COST = 1080
    const val PITY_MYTHIC_MAX = 60
    const val PITY_LEGENDARY_MAX = 20
    const val RATE_MYTHIC = 0.0075
    const val RATE_LEGENDARY = 0.0325
    const val RATE_EPIC = 0.135

    fun pool(mode: NameGachaBannerMode = NameGachaBannerMode.XMAS): List<NameGachaEntry> {
        val fxAll = NameEffect.entries.filter { it.gachaPool }.map {
            NameGachaEntry(it.name, false, it.rarity, it.label, it.labelEn, it.colors.firstOrNull() ?: 0xFF38BDF8)
        }
        val fontsAll = NameFont.entries.filter { it.gachaPool }.map {
            NameGachaEntry(it.name, true, it.rarity, it.label, it.labelEn, it.accentHex)
        }
        val xmasFx = NameEffect.entries.filter { it.gachaPool && it.isLimit }.map {
            NameGachaEntry(it.name, false, it.rarity, it.label, it.labelEn, it.colors.firstOrNull() ?: 0xFF7DD3FC)
        }
        val xmasFonts = NameFont.entries.filter { it.gachaPool && it.isLimit }.map {
            NameGachaEntry(it.name, true, it.rarity, it.label, it.labelEn, it.accentHex)
        }
        return when (mode) {
            NameGachaBannerMode.XMAS -> xmasFx + xmasFonts
            NameGachaBannerMode.FX -> xmasFx
            NameGachaBannerMode.FONT -> xmasFonts
            NameGachaBannerMode.ALL -> fxAll + fontsAll
        }
    }

    fun duplicateRefund(rarity: CosmeticRarity): Int = when (rarity) {
        CosmeticRarity.MYTHIC -> 350
        CosmeticRarity.LEGENDARY -> 150
        CosmeticRarity.EPIC -> 55
        else -> 20
    }

    fun pull(
        eco: ProfileEconomy,
        count: Int = 1,
        mode: NameGachaBannerMode = NameGachaBannerMode.ALL,
        useTicket: Boolean = false,
        rng: Random = Random.Default,
    ): NameGachaOutcome {
        val n = if (count >= 10) 10 else 1
        val allPool = pool(mode)
        if (allPool.isEmpty()) return NameGachaOutcome(false, eco, error = "Bể Gacha trống")

        var gems = eco.gems.coerceAtLeast(0)
        var tickets = eco.gachaTickets.coerceAtLeast(0)
        if (useTicket && n == 1) {
            if (tickets < 1) return NameGachaOutcome(false, eco, error = "Chưa đủ Vé Gacha (đổi bằng Bóng Tuyết ở Sự kiện)")
            tickets -= 1
        } else {
            val cost = if (n == 10) TEN_COST else SINGLE_COST
            if (gems < cost) return NameGachaOutcome(false, eco, error = "Cần $cost Gem (hiện có $gems Gem)")
            gems -= cost
        }

        val byRarity = allPool.groupBy { it.rarity }
        var pityM = eco.gachaNamePityMythic
        var pityL = eco.gachaNamePityLegend
        val ownedFx = eco.ownedNameEffects.toMutableSet()
        val ownedFonts = eco.ownedNameFonts.toMutableSet()
        val results = ArrayList<NameGachaPullItem>(n)
        var totalRefund = 0
        var gotEpicOrBetter = false

        for (step in 0 until n) {
            pityM += 1
            pityL += 1
            val isLastTen = n == 10 && step == 9 && !gotEpicOrBetter
            var triggeredPity = false
            val rarity = when {
                pityM >= PITY_MYTHIC_MAX -> {
                    triggeredPity = true; CosmeticRarity.MYTHIC
                }
                pityL >= PITY_LEGENDARY_MAX -> {
                    triggeredPity = true
                    if (rng.nextDouble() < RATE_MYTHIC) CosmeticRarity.MYTHIC else CosmeticRarity.LEGENDARY
                }
                else -> {
                    val r = rng.nextDouble()
                    when {
                        r < RATE_MYTHIC -> CosmeticRarity.MYTHIC
                        r < RATE_MYTHIC + RATE_LEGENDARY -> CosmeticRarity.LEGENDARY
                        r < RATE_MYTHIC + RATE_LEGENDARY + RATE_EPIC -> CosmeticRarity.EPIC
                        isLastTen -> { triggeredPity = true; CosmeticRarity.EPIC }
                        else -> CosmeticRarity.UNCOMMON
                    }
                }
            }
            when (rarity) {
                CosmeticRarity.MYTHIC -> { pityM = 0; pityL = 0; gotEpicOrBetter = true }
                CosmeticRarity.LEGENDARY -> { pityL = 0; gotEpicOrBetter = true }
                CosmeticRarity.EPIC -> gotEpicOrBetter = true
                else -> Unit
            }
            val bucket = byRarity[rarity].orEmpty().ifEmpty { allPool }
            val picked = bucket[rng.nextInt(bucket.size)]
            val isNew = if (picked.isFont) ownedFonts.add(picked.id) else ownedFx.add(picked.id)
            val refund = if (isNew) 0 else duplicateRefund(picked.rarity)
            if (refund > 0) {
                gems += refund
                totalRefund += refund
            }
            results += NameGachaPullItem(picked, isNew, refund, triggeredPity)
        }

        val nextEco = eco.copy(
            gems = gems,
            gachaTickets = tickets,
            ownedNameEffects = ownedFx,
            ownedNameFonts = ownedFonts,
            gachaNamePityMythic = pityM,
            gachaNamePityLegend = pityL,
            gachaNameTotalPulls = eco.gachaNameTotalPulls + n,
            updatedAtMs = System.currentTimeMillis(),
        )
        return NameGachaOutcome(true, nextEco, results, totalRefund)
    }
}
