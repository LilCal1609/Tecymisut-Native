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
    BANNER_TET_2027_FIREWORKS(
        "Pháo Hoa Giao Thừa 2027", "Midnight Fireworks 2027",
        "Bầu trời đêm mực đen với pháo hoa vàng kim & đỏ son nở rộ đón Tết Đinh Mùi",
        "Obsidian New Year's Eve sky illuminated by vermilion & matte gold fireworks",
        CosmeticRarity.MYTHIC, listOf(0xFF12080A, 0xFFC8281E, 0xFFE5B85B),
        snowballPrice = 1050, isLimit = true, seasonTag = "LIMIT · Xuân 2027",
    ),
    BANNER_TET_2027_BLOSSOM(
        "Mưa Hoa Mai Đào 2027", "Spring Blossom Drift 2027",
        "Nền sơn mài đỏ thẫm cùng cánh mai vàng & hoa đào phai bay lượn 60fps",
        "Deep lacquer backdrop with golden apricot & soft peach petals drifting at 60fps",
        CosmeticRarity.LEGENDARY, listOf(0xFF220A0D, 0xFFE5B85B, 0xFFFDA4AF),
        snowballPrice = 680, isLimit = true, seasonTag = "LIMIT · Xuân 2027",
    ),
    BANNER_TET_2027_LANTERN(
        "Phố Lồng Đèn Đêm 30", "Lantern Street 2027",
        "Dãy lồng đèn lụa đỏ tua vàng đung đưa nhịp nhàng trong đêm trừ tịch ấm áp",
        "Swaying crimson silk lanterns glowing warmly along a quiet New Year street",
        CosmeticRarity.EPIC, listOf(0xFF180A09, 0xFFC8281E, 0xFFFACC15),
        snowballPrice = 400, isLimit = true, seasonTag = "LIMIT · Xuân 2027",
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
    val limitTag: String = "LIMIT · Xuân 2027",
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
    const val SEASON_ID = "TET_2027"
    const val LIMIT_TAG = "LIMIT · Xuân 2027"

    val SHOP_ITEMS: List<XmasShopItem> = listOf(
        XmasShopItem("tshop_frame_dragon", XmasRewardKind.FRAME, AvatarFrame.TET_2027_IMPERIAL_DRAGON.name, 1200),
        XmasShopItem("tshop_banner_fireworks", XmasRewardKind.BANNER, ProfileBanner.BANNER_TET_2027_FIREWORKS.name, 1050),
        XmasShopItem("tshop_name_gold", XmasRewardKind.NAME_EFFECT, NameEffect.TET_2027_GOLD_LEAF.name, 900),
        XmasShopItem("tshop_frame_apricot", XmasRewardKind.FRAME, AvatarFrame.TET_2027_APRICOT_BLOSSOM.name, 750),
        XmasShopItem("tshop_banner_blossom", XmasRewardKind.BANNER, ProfileBanner.BANNER_TET_2027_BLOSSOM.name, 680),
        XmasShopItem("tshop_title_sovereign", XmasRewardKind.TITLE, ProfileTitle.TET_2027_SOVEREIGN.id, 650),
        XmasShopItem("tshop_font_calli", XmasRewardKind.NAME_FONT, NameFont.TET_2027_CALLIGRAPHY.name, 580),
        XmasShopItem("tshop_frame_lantern", XmasRewardKind.FRAME, AvatarFrame.TET_2027_PEACH_LANTERN.name, 450),
        XmasShopItem("tshop_banner_lantern", XmasRewardKind.BANNER, ProfileBanner.BANNER_TET_2027_LANTERN.name, 400),
        XmasShopItem("tshop_title_lucky", XmasRewardKind.TITLE, ProfileTitle.TET_2027_LUCKY_CHARM.id, 350),
        XmasShopItem("tshop_frame_envelope", XmasRewardKind.FRAME, AvatarFrame.TET_2027_LUCKY_ENVELOPE.name, 260),
        XmasShopItem("tshop_gacha_ticket", XmasRewardKind.GACHA_TICKET, "GACHA_TICKET_1", 180, repeatable = true),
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
                claimKey = "tet27:$dKey:checkin",
                title = if (en) "Daily Tet Check-in" else "Điểm danh Khai Xuân hôm nay",
                subtitle = if (en) "Claim 1 free Tet ticket daily" else "Nhận 1 Vé Tết chơi sự kiện mỗi ngày",
                current = 1, target = 1, ticketReward = 1,
                claimed = "tet27:$dKey:checkin" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "tet27:$dKey:listen_10",
                title = if (en) "Listen for 10 mins today" else "Nghe nhạc xuân 10 phút",
                subtitle = if (en) "Listen 10 mins of music to earn 1 ticket" else "Thưởng thức 10 phút nhạc để nhận +1 Vé Tết",
                current = listenMin.coerceAtMost(10), target = 10, ticketReward = 1,
                claimed = "tet27:$dKey:listen_10" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "tet27:$dKey:complete_3",
                title = if (en) "Finish 3 full songs" else "Nghe trọn vẹn 3 bài đầu năm",
                subtitle = if (en) "Complete 3 tracks today" else "Nghe hết 3 bài bất kỳ trong ngày",
                current = completedToday.coerceAtMost(3), target = 3, ticketReward = 1,
                claimed = "tet27:$dKey:complete_3" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "tet27:$dKey:like_3",
                title = if (en) "Favorite 3 songs today" else "Thả tim 3 bài hát hôm nay",
                subtitle = if (en) "Heart 3 songs today" else "Thêm 3 bài yêu thích nhận lộc Vé Tết",
                current = likesToday.coerceAtMost(3), target = 3, ticketReward = 1,
                claimed = "tet27:$dKey:like_3" in eco.claimedQuestKeys,
            ),
            XmasQuestStatus(
                claimKey = "tet27:$dKey:listen_30",
                title = if (en) "Listen for 30 mins today" else "Nghe nhạc 30 phút hôm nay",
                subtitle = if (en) "Bonus Tet milestone +2 Tickets" else "Mốc thưởng chăm chỉ nhận +2 Vé Tết",
                current = listenMin.coerceAtMost(30), target = 30, ticketReward = 2,
                claimed = "tet27:$dKey:listen_30" in eco.claimedQuestKeys,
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
            if (tickets < 1) return NameGachaOutcome(false, eco, error = "Chưa đủ Vé Gacha (đổi bằng Bao Lì Xì ở Sự kiện Tết 2027)")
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
