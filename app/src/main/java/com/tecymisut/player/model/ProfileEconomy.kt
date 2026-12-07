package com.tecymisut.player.model

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.WeekFields
import java.util.Calendar
import java.util.Locale

enum class QuestPeriod(val label: String, val labelEn: String = label) {
    DAILY("Nhiệm vụ ngày", "Daily Quests"),
    WEEKLY("Nhiệm vụ tuần", "Weekly Quests");
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else label
}

@Immutable
data class QuestStatus(
    val claimKey: String,
    val period: QuestPeriod,
    val title: String,
    val subtitle: String,
    val icon: String,
    val current: Int,
    val target: Int,
    val gemReward: Int,
    val claimed: Boolean,
) {
    val completed: Boolean get() = current >= target
    val canClaim: Boolean get() = completed && !claimed
    val progress: Float get() = (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

object QuestEngine {
    const val DAILY_LISTEN_CAP_MIN = 60
    val DAILY_LISTEN_MILESTONES: List<Int> = listOf(10, 20, 30, 40, 50, 60)

    fun dayKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun weekKey(nowMs: Long = System.currentTimeMillis()): String {
        val z = Instant.ofEpochMilli(nowMs).atZone(ZoneId.systemDefault()).toLocalDate()
        val wf = WeekFields.ISO
        val week = z.get(wf.weekOfWeekBasedYear())
        val year = z.get(wf.weekBasedYear())
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    /** Tổng số phút nghe hôm nay (giới hạn tối đa 60 phút để tính mốc thưởng Gem mỗi 10 phút). */
    fun todayListenMinutesCapped(events: List<ListenEvent>, nowMs: Long = System.currentTimeMillis()): Int {
        val dKey = dayKey(nowMs)
        val totalSec = events
            .asSequence()
            .filter { it.timestampMs > 0L && dayKey(it.timestampMs) == dKey }
            .sumOf { it.listenedSec.coerceAtLeast(0) }
        return (totalSec / 60).coerceAtMost(DAILY_LISTEN_CAP_MIN)
    }

    fun evaluateDailyQuests(
        events: List<ListenEvent>,
        economy: ProfileEconomy,
        nowMs: Long = System.currentTimeMillis(),
        lang: AppLanguage = AppLanguage.VI,
    ): List<QuestStatus> {
        val en = lang == AppLanguage.EN
        val dKey = dayKey(nowMs)
        val todayEvents = events.filter { it.timestampMs > 0L && dayKey(it.timestampMs) == dKey }
        val listenMin = (todayEvents.sumOf { it.listenedSec.coerceAtLeast(0) } / 60).coerceAtMost(DAILY_LISTEN_CAP_MIN)
        val uniqueToday = todayEvents.mapTo(HashSet()) { it.trackId }.size
        val completedToday = todayEvents.count { it.completed }
        val sameDay = economy.dailyDateKey == dKey
        val likesToday = if (sameDay) economy.dailyLikes else 0
        val profileLikesToday = if (sameDay) economy.dailyProfileLikes else 0
        val chatsToday = if (sameDay) economy.dailyMusicChats else 0

        val list = mutableListOf<QuestStatus>()
        // 6 mốc nghe nhạc mỗi 10 phút tối đa 60 phút/ngày (+30 Gem mỗi mốc)
        DAILY_LISTEN_MILESTONES.forEach { minTarget ->
            val key = "d:$dKey:listen_$minTarget"
            list += QuestStatus(
                claimKey = key,
                period = QuestPeriod.DAILY,
                title = if (en) "Listen for $minTarget mins today" else "Nghe nhạc $minTarget phút hôm nay",
                subtitle = if (en) "+30 Gems every 10 mins (max 60 mins/day)" else "Mỗi mốc 10 phút nhận +30 Gem (tối đa 60 phút/ngày)",
                icon = "🎧",
                current = listenMin.coerceAtMost(minTarget),
                target = minTarget,
                gemReward = 30,
                claimed = key in economy.claimedQuestKeys,
            )
        }
        val extraDaily = listOf(
            QuestStatus(
                claimKey = "d:$dKey:like_3",
                period = QuestPeriod.DAILY,
                title = if (en) "Favorite 3 songs" else "Yêu thích 3 bài hát",
                subtitle = if (en) "Heart 3 songs you love today" else "Thả tim cho 3 bài nhạc bạn thích hôm nay",
                icon = "❤️",
                current = likesToday.coerceAtMost(3),
                target = 3,
                gemReward = 35,
                claimed = "d:$dKey:like_3" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "d:$dKey:profile_like_2",
                period = QuestPeriod.DAILY,
                title = if (en) "Like 2 member profiles" else "Thích 2 hồ sơ thành viên",
                subtitle = if (en) "Visit Leaderboard or Friends and like 2 profiles" else "Ghé BXH hoặc Bạn bè và bấm Thích hồ sơ của 2 người khác",
                icon = "💖",
                current = profileLikesToday.coerceAtMost(2),
                target = 2,
                gemReward = 40,
                claimed = "d:$dKey:profile_like_2" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "d:$dKey:chat_1",
                period = QuestPeriod.DAILY,
                title = if (en) "Share 1 track in Music Chat" else "Gửi 1 bài qua Chat nhạc",
                subtitle = if (en) "Send a song or playlist in Music Chat" else "Chia sẻ bài hát hoặc playlist trong phòng Chat nhạc",
                icon = "💬",
                current = chatsToday.coerceAtMost(1),
                target = 1,
                gemReward = 40,
                claimed = "d:$dKey:chat_1" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "d:$dKey:unique_5",
                period = QuestPeriod.DAILY,
                title = if (en) "Discover 5 unique tracks" else "Khám phá 5 bài hát khác nhau",
                subtitle = if (en) "Enjoy at least 5 different tracks today" else "Thưởng thức ít nhất 5 bài nhạc khác nhau trong ngày",
                icon = "🧭",
                current = uniqueToday.coerceAtMost(5),
                target = 5,
                gemReward = 35,
                claimed = "d:$dKey:unique_5" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "d:$dKey:complete_5",
                period = QuestPeriod.DAILY,
                title = if (en) "Finish 5 full songs" else "Nghe trọn vẹn 5 bài hát",
                subtitle = if (en) "Listen to 5 tracks without skipping early" else "Nghe hết bài không bấm bỏ qua sớm",
                icon = "🎵",
                current = completedToday.coerceAtMost(5),
                target = 5,
                gemReward = 40,
                claimed = "d:$dKey:complete_5" in economy.claimedQuestKeys,
            ),
        )
        list += extraDaily
        return list
    }

    fun evaluateWeeklyQuests(
        events: List<ListenEvent>,
        economy: ProfileEconomy,
        nowMs: Long = System.currentTimeMillis(),
        lang: AppLanguage = AppLanguage.VI,
    ): List<QuestStatus> {
        val en = lang == AppLanguage.EN
        val wKey = weekKey(nowMs)
        val weekEvents = events.filter { it.timestampMs > 0L && weekKey(it.timestampMs) == wKey }
        val weekMinutes = weekEvents.sumOf { it.listenedSec.coerceAtLeast(0) } / 60
        val activeDays = weekEvents.mapTo(HashSet()) { dayKey(it.timestampMs) }.size
        val uniqueArtists = weekEvents
            .map { it.artist.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotBlank() }
            .toHashSet()
            .size
        val sameWeek = economy.weeklyKey == wKey
        val likesWeek = if (sameWeek) economy.weeklyLikes else 0
        val profileLikesWeek = if (sameWeek) economy.weeklyProfileLikes else 0
        val chatsWeek = if (sameWeek) economy.weeklyMusicChats else 0

        return listOf(
            QuestStatus(
                claimKey = "w:$wKey:listen_300",
                period = QuestPeriod.WEEKLY,
                title = if (en) "Listen for 5 hours this week" else "Nghe tích luỹ 5 giờ trong tuần",
                subtitle = if (en) "Accumulate 300 minutes of music this week" else "Tích luỹ đủ 300 phút thưởng thức âm nhạc tuần này",
                icon = "⏱️",
                current = weekMinutes.coerceAtMost(300),
                target = 300,
                gemReward = 160,
                claimed = "w:$wKey:listen_300" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "w:$wKey:days_5",
                period = QuestPeriod.WEEKLY,
                title = if (en) "Active 5 days this week" else "Chăm chỉ 5 ngày trong tuần",
                subtitle = if (en) "Open & listen on at least 5 different days" else "Mở app nghe nhạc ít nhất 5 ngày khác nhau tuần này",
                icon = "📅",
                current = activeDays.coerceAtMost(5),
                target = 5,
                gemReward = 170,
                claimed = "w:$wKey:days_5" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "w:$wKey:profile_like_10",
                period = QuestPeriod.WEEKLY,
                title = if (en) "Like 10 member profiles" else "Thích 10 hồ sơ thành viên",
                subtitle = if (en) "Show love to 10 community profiles this week" else "Giao lưu và thả tim cho 10 hồ sơ cộng đồng trong tuần",
                icon = "💖",
                current = profileLikesWeek.coerceAtMost(10),
                target = 10,
                gemReward = 120,
                claimed = "w:$wKey:profile_like_10" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "w:$wKey:like_15",
                period = QuestPeriod.WEEKLY,
                title = if (en) "Favorite 15 songs" else "Yêu thích 15 bài hát",
                subtitle = if (en) "Add 15 new songs to your Favorites this week" else "Bổ sung 15 bài nhạc vào bộ sưu tập Yêu thích tuần này",
                icon = "❤️",
                current = likesWeek.coerceAtMost(15),
                target = 15,
                gemReward = 120,
                claimed = "w:$wKey:like_15" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "w:$wKey:chat_5",
                period = QuestPeriod.WEEKLY,
                title = if (en) "Share 5 songs with friends" else "Chia sẻ 5 bài nhạc với bạn bè",
                subtitle = if (en) "Send 5 track/playlist cards via Music Chat" else "Gửi 5 thẻ bài hát/playlist qua phòng Chat nhạc",
                icon = "📨",
                current = chatsWeek.coerceAtMost(5),
                target = 5,
                gemReward = 140,
                claimed = "w:$wKey:chat_5" in economy.claimedQuestKeys,
            ),
            QuestStatus(
                claimKey = "w:$wKey:artists_20",
                period = QuestPeriod.WEEKLY,
                title = if (en) "Explore 20 unique artists" else "Khám phá 20 nghệ sĩ khác nhau",
                subtitle = if (en) "Broaden your taste across 20 artists this week" else "Mở rộng gu âm nhạc qua 20 nghệ sĩ mới trong tuần",
                icon = "🌟",
                current = uniqueArtists.coerceAtMost(20),
                target = 20,
                gemReward = 200,
                claimed = "w:$wKey:artists_20" in economy.claimedQuestKeys,
            ),
        )
    }
}

@Immutable
data class WhatsNewHighlight(
    val icon: String,
    val title: String,
    val desc: String,
)

object AppChangelog {
    val LATEST_HIGHLIGHTS: List<WhatsNewHighlight> = listOf(
        WhatsNewHighlight("🎯", "Khung AVT cố định sắc nét — chỉ chi tiết nổi bật chuyển động!", "Khung nền (đầu lâu, cánh, cổng đền, giáp...) giữ đứng yên vững chắc như Discord Nitro; chỉ lưỡi lửa, mắt phát sáng, tia sét, cánh hoa, vệt sáng & sóng nhạc mới chuyển động 60fps liền mạch."),
        WhatsNewHighlight("✨", "Hiệu ứng Thẻ Hồ Sơ kiểu Discord & VFX Hiệu ứng Tên", "6 Hiệu ứng Thẻ 60fps liền mạch (Mưa Hoa Anh Đào, Sấm Sét Lôi Đình, Bão Lửa Địa Ngục, Mưa Cyber, Bão Tuyết, Cực Quang) & hạt VFX bay quanh tên người dùng!"),
        WhatsNewHighlight("🎁", "3 Bộ Combo 3-in-1 + 10 Khung AVT & 10 Danh Hiệu Mới", "3 Combo đồng điệu (Khung + Hiệu ứng Thẻ + Hiệu ứng Tên VFX) kèm 7 khung AAA độc quyền cho 10 danh hiệu mới — nâng tổng lên 26 khung & 36 danh hiệu."),
        WhatsNewHighlight("🌍", "Hỗ trợ đầy đủ Tiếng Anh (Full English)", "Khi chuyển sang English, toàn bộ Danh hiệu, Khung AVT, Hiệu ứng Thẻ, Hiệu ứng Tên, Combo, Nhiệm vụ & Cửa hàng tự đổi sang Tiếng Anh!"),
    )

    val LATEST_HIGHLIGHTS_EN: List<WhatsNewHighlight> = listOf(
        WhatsNewHighlight("🎯", "Rock-Solid Frames — Only Highlight VFX Elements Animate!", "Solid frame art (skulls, wings, torii shrine, armor) stays crisp & anchored like Discord Nitro, while flames, glowing eyes, lightning bolts, sakura petals, light glints & equalizer rays animate smoothly at 60fps."),
        WhatsNewHighlight("✨", "Discord-Style Profile Card Effects & Name VFX", "6 seamless 60fps Card Effects (Sakura Storm, Thunderstorm Arcs, Inferno Emberstorm, Cyber Rain, Frost Blizzard, Starfall Aurora) plus live particle VFX on animated Name Effects!"),
        WhatsNewHighlight("🎁", "3 Deluxe Bundles + 10 New AAA Frames & 10 New Titles", "3 matching Theme Bundles (Frame + Card VFX + Name VFX) and 7 exclusive AAA frames rewarded from 10 brand-new Titles — now 26 frames & 36 titles total."),
        WhatsNewHighlight("🌍", "Full English Localization", "Switching to English translates every Title, Avatar Frame, Profile Card Effect, Name Effect, Quest, Store Bundle, and customization screen!"),
    )

    fun highlights(lang: AppLanguage): List<WhatsNewHighlight> =
        if (lang == AppLanguage.EN) LATEST_HIGHLIGHTS_EN else LATEST_HIGHLIGHTS
}
