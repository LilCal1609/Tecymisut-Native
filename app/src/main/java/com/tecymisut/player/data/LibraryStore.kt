package com.tecymisut.player.data

import android.content.Context
import android.net.Uri
import com.tecymisut.player.model.AppLanguage
import com.tecymisut.player.model.ArtistStat
import com.tecymisut.player.model.AudioLabSettings
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.ClockStyle
import com.tecymisut.player.model.CosmeticCombo
import com.tecymisut.player.model.LandscapePlayerStyle
import com.tecymisut.player.model.LinkedCollection
import com.tecymisut.player.model.ListenEvent
import com.tecymisut.player.model.LyricsStyle
import com.tecymisut.player.model.NameEffect
import com.tecymisut.player.model.NameFont
import com.tecymisut.player.model.NameGachaBannerMode
import com.tecymisut.player.model.NameGachaOutcome
import com.tecymisut.player.model.NameStyleGachaEngine
import com.tecymisut.player.model.NotifArtStyle
import com.tecymisut.player.model.ProfileBanner
import com.tecymisut.player.model.ProfileCardEffect
import com.tecymisut.player.model.ProfileEconomy
import com.tecymisut.player.model.ProfileTitle
import com.tecymisut.player.model.PublicProfileShowcase
import com.tecymisut.player.model.QuestEngine
import com.tecymisut.player.model.RecapMonthKey
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.RecapSummary
import com.tecymisut.player.model.SavedRecapTicket
import com.tecymisut.player.model.SearchScope
import com.tecymisut.player.model.StreamSourceMode
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.TrackStat
import com.tecymisut.player.model.NavBarStyle
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.UserPlaylist
import com.tecymisut.player.model.UserProfile
import com.tecymisut.player.model.XmasEventEngine
import com.tecymisut.player.model.XmasRewardKind
import com.tecymisut.player.model.XmasShopItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

data class LibrarySnapshot(
    val liked: List<Track> = emptyList(),
    val disliked: List<Track> = emptyList(),
    val recent: List<Track> = emptyList(),
    val playlists: List<UserPlaylist> = emptyList(),
    val linkedCollections: List<LinkedCollection> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    val profile: UserProfile = UserProfile(),
    val listenEvents: List<ListenEvent> = emptyList(),
    val lyricsOffsets: Map<String, Long> = emptyMap(),
    val savedRecapTickets: List<SavedRecapTicket> = emptyList(),
) {
    val likedIds: Set<String> = liked.mapTo(HashSet()) { it.id }
    val dislikedIds: Set<String> = disliked.mapTo(HashSet()) { it.id }
    // Chỉ tính 1 lượt nghe khi đã nghe xong bài đó (completed = true)
    val playCounts: Map<String, Int> = listenEvents.filter { it.completed }.groupingBy { it.trackId }.eachCount()
    val listenSecondsByTrack: Map<String, Int> = listenEvents
        .groupBy { it.trackId }
        .mapValues { (_, list) -> list.sumOf { it.listenedSec } }
    val totalCompletedPlays: Int = listenEvents.count { it.completed }
    val totalListenSec: Int = listenEvents.sumOf { it.listenedSec }

    fun playCountOf(trackId: String): Int = playCounts[trackId] ?: 0
    fun listenSecOf(trackId: String): Int = listenSecondsByTrack[trackId] ?: 0
}

// shortcut: lưu thư viện + hồ sơ + lịch sử nghe trong 1 tệp JSON tách riêng theo từng tài khoản (atomic write), nâng lên Room SQLite nếu vượt vài nghìn bản ghi
class LibraryStore(private val context: Context) {
    private val legacyFile = File(context.filesDir, "tecymisut_library.json")

    @Volatile
    private var activeAccountKey: String = "guest"

    @Volatile
    private var file: File = resolveFile("guest")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
    private val _state = MutableStateFlow(loadFromDisk(file))
    val state: StateFlow<LibrarySnapshot> = _state.asStateFlow()

    @Volatile
    private var onLocalChange: ((urgent: Boolean) -> Unit)? = null

    fun setOnLocalChangeListener(listener: ((urgent: Boolean) -> Unit)?) {
        onLocalChange = listener
    }

    /** Tách hoàn toàn dữ liệu theo từng tài khoản khi nhiều người dùng chung máy. */
    @Synchronized
    fun switchAccount(accountKey: String) {
        val safe = SecurityManager.safeKey(accountKey)
        if (safe == activeAccountKey && file.exists()) return
        val target = resolveFile(safe)
        // Di trú dữ liệu bản cũ sang tài khoản đăng nhập đầu tiên nếu file riêng chưa có
        if (!target.exists() && legacyFile.exists()) {
            runCatching { legacyFile.copyTo(target, overwrite = false) }
        }
        activeAccountKey = safe
        file = target
        _state.value = loadFromDisk(target)
    }

    private fun resolveFile(safeKey: String): File =
        File(context.filesDir, "tecymisut_library_$safeKey.json")

    fun toggleLike(track: Track) {
        val cur = _state.value
        val exists = cur.liked.any { it.id == track.id }
        val nextLiked = if (exists) cur.liked.filterNot { it.id == track.id } else listOf(track) + cur.liked
        // Thích một bài thì tự gỡ khỏi danh sách không thích + tính tiến độ nhiệm vụ yêu thích hôm nay/tuần này
        val nextDisliked = if (!exists) cur.disliked.filterNot { it.id == track.id } else cur.disliked
        val nextProfile = if (!exists) {
            val eco = bumpPeriodCounters(cur.profile.economy)
            cur.profile.copy(
                economy = eco.copy(
                    dailyLikes = eco.dailyLikes + 1,
                    weeklyLikes = eco.weeklyLikes + 1,
                    updatedAtMs = System.currentTimeMillis(),
                )
            )
        } else cur.profile
        commit(cur.copy(liked = nextLiked, disliked = nextDisliked, profile = nextProfile))
    }

    fun toggleDislike(track: Track): Boolean {
        val cur = _state.value
        val exists = cur.disliked.any { it.id == track.id }
        val nextDisliked = if (exists) cur.disliked.filterNot { it.id == track.id } else listOf(track) + cur.disliked
        val nextLiked = if (!exists) cur.liked.filterNot { it.id == track.id } else cur.liked
        val nextRecent = if (!exists) cur.recent.filterNot { it.id == track.id } else cur.recent
        commit(cur.copy(disliked = nextDisliked, liked = nextLiked, recent = nextRecent))
        return !exists
    }

    fun recordPlay(track: Track) {
        val cur = _state.value
        if (track.id in cur.dislikedIds) return
        val nextRecent = (listOf(track) + cur.recent.filterNot { it.id == track.id }).take(MAX_RECENT_TRACKS)
        commit(cur.copy(recent = nextRecent))
    }

    fun recordListen(track: Track, listenedSec: Int, completed: Boolean) {
        if (!completed && listenedSec < 5) return
        val cur = _state.value
        val event = ListenEvent(
            trackId = track.id,
            title = track.title,
            artist = track.artist,
            thumbUrl = track.thumbUrl,
            timestampMs = System.currentTimeMillis(),
            listenedSec = listenedSec.coerceIn(0, 3600),
            completed = completed,
        )
        val nextEvents = (listOf(event) + cur.listenEvents).take(5000)
        commit(cur.copy(listenEvents = nextEvents))
    }

    fun updateUiStyle(style: UiStyle) {
        val cur = _state.value
        if (cur.profile.uiStyle == style) return
        commit(cur.copy(profile = cur.profile.copy(uiStyle = style)))
    }

    fun updateNavBarStyle(style: NavBarStyle) {
        val cur = _state.value
        if (cur.profile.navBarStyle == style) return
        commit(cur.copy(profile = cur.profile.copy(navBarStyle = style)))
    }

    fun updateLanguage(language: AppLanguage) {
        val cur = _state.value
        if (cur.profile.language == language) return
        commit(cur.copy(profile = cur.profile.copy(language = language)))
    }

    fun updateLowSpecMode(enabled: Boolean) {
        val cur = _state.value
        if (cur.profile.lowSpecMode == enabled) return
        commit(cur.copy(profile = cur.profile.copy(lowSpecMode = enabled)))
    }

    fun updateClockStyle(style: ClockStyle) {
        val cur = _state.value
        if (cur.profile.clockStyle == style) return
        commit(cur.copy(profile = cur.profile.copy(clockStyle = style)))
    }

    fun toggleLinkedPlatform(platformName: String) {
        val cur = _state.value
        val existing = cur.profile.linkedPlatforms
        val next = if (platformName in existing) existing - platformName else existing + platformName
        commit(cur.copy(profile = cur.profile.copy(linkedPlatforms = next)))
    }

    fun updateLyricsOffsetMs(offsetMs: Long) {
        val clamped = offsetMs.coerceIn(-5000L, 5000L)
        val cur = _state.value
        commit(cur.copy(profile = cur.profile.copy(lyricsOffsetMs = clamped)))
    }

    /** Lưu độ lệch lời bài hát (ms) theo từng bài bền vững & đồng bộ cloud (tối đa 300 bài gần nhất). */
    fun setTrackLyricsOffset(trackId: String, offsetMs: Long) {
        if (trackId.isBlank()) return
        val clamped = offsetMs.coerceIn(-15_000L, 15_000L)
        val cur = _state.value
        val next = LinkedHashMap(cur.lyricsOffsets)
        if (clamped == 0L) {
            if (!next.containsKey(trackId)) return
            next.remove(trackId)
        } else {
            if (next[trackId] == clamped) return
            next.remove(trackId)
            next[trackId] = clamped
            while (next.size > 300) {
                val oldestKey = next.keys.firstOrNull() ?: break
                next.remove(oldestKey)
            }
        }
        commit(cur.copy(lyricsOffsets = next))
    }

    fun saveRecapTicket(ticket: SavedRecapTicket) {
        if (ticket.id.isBlank()) return
        val cur = _state.value
        val next = (listOf(ticket) + cur.savedRecapTickets.filterNot { it.id == ticket.id })
            .sortedByDescending { it.savedAtMs }
            .take(24)
        commit(cur.copy(savedRecapTickets = next))
    }

    fun removeRecapTicket(ticketId: String) {
        if (ticketId.isBlank()) return
        val cur = _state.value
        val next = cur.savedRecapTickets.filterNot { it.id == ticketId }
        if (next.size != cur.savedRecapTickets.size) {
            commit(cur.copy(savedRecapTickets = next))
        }
    }

    fun updateNormalizeVolume(enabled: Boolean) {
        val cur = _state.value
        if (cur.profile.normalizeVolume == enabled) return
        commit(cur.copy(profile = cur.profile.copy(normalizeVolume = enabled)))
    }

    fun toggleVinylMode() {
        val cur = _state.value
        commit(cur.copy(profile = cur.profile.copy(vinylMode = !cur.profile.vinylMode)))
    }

    fun assignRandomGuestName() {
        val cur = _state.value
        commit(cur.copy(profile = cur.profile.copy(name = generateGuestName())))
    }

    fun updateNotifArtStyle(style: NotifArtStyle) {
        val cur = _state.value
        if (cur.profile.notifArtStyle == style) return
        commit(cur.copy(profile = cur.profile.copy(notifArtStyle = style)))
    }

    fun updateDynamicIslandEnabled(enabled: Boolean) {
        val cur = _state.value
        if (cur.profile.dynamicIslandEnabled == enabled) return
        commit(cur.copy(profile = cur.profile.copy(dynamicIslandEnabled = enabled)))
    }

    fun updateLandscapeStyle(style: LandscapePlayerStyle) {
        val cur = _state.value
        if (cur.profile.landscapeStyle == style) return
        commit(cur.copy(profile = cur.profile.copy(landscapeStyle = style)))
    }

    fun updateLandscapeLyricsOnLeft(onLeft: Boolean) {
        val cur = _state.value
        if (cur.profile.landscapeLyricsOnLeft == onLeft) return
        commit(cur.copy(profile = cur.profile.copy(landscapeLyricsOnLeft = onLeft)))
    }

    fun updateLyricsStyle(style: LyricsStyle) {
        val cur = _state.value
        if (cur.profile.lyricsStyle == style) return
        commit(cur.copy(profile = cur.profile.copy(lyricsStyle = style)))
    }

    fun updateLyricsColor(colorHex: Long) {
        val cur = _state.value
        val safeHex = (colorHex or 0xFF000000L)
        if (cur.profile.lyricsColorHex == safeHex) return
        commit(cur.copy(profile = cur.profile.copy(lyricsColorHex = safeHex)))
    }

    fun toggleLyricsStyle() {
        val all = LyricsStyle.entries
        val curIdx = all.indexOf(_state.value.profile.lyricsStyle).coerceAtLeast(0)
        updateLyricsStyle(all[(curIdx + 1) % all.size])
    }

    fun updateSmoothEndFade(enabled: Boolean) {
        val cur = _state.value
        val nextSec = if (enabled) cur.profile.crossfadeSec.takeIf { it > 0 } ?: 5 else 0
        if (cur.profile.smoothEndFade == enabled && cur.profile.crossfadeSec == nextSec) return
        commit(cur.copy(profile = cur.profile.copy(smoothEndFade = enabled, crossfadeSec = nextSec)))
    }

    fun updateCrossfadeSec(seconds: Int) {
        val clamped = seconds.coerceIn(0, 12)
        val cur = _state.value
        if (cur.profile.crossfadeSec == clamped && cur.profile.smoothEndFade == (clamped > 0)) return
        commit(cur.copy(profile = cur.profile.copy(crossfadeSec = clamped, smoothEndFade = clamped > 0)))
    }

    fun updateStreamMode(mode: StreamSourceMode) {
        val cur = _state.value
        if (cur.profile.streamMode == mode) return
        commit(cur.copy(profile = cur.profile.copy(streamMode = mode)))
    }

    fun updateSearchScope(scope: SearchScope) {
        val cur = _state.value
        if (cur.profile.searchScope == scope) return
        commit(cur.copy(profile = cur.profile.copy(searchScope = scope)))
    }

    fun updateProfileCardColor(colorHex: Long) {
        val cur = _state.value
        if (cur.profile.profileCardColorHex == colorHex) return
        commit(cur.copy(profile = cur.profile.copy(profileCardColorHex = colorHex, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    fun updateAvatarFrame(frame: AvatarFrame) {
        if (frame.isExperimental) return
        val cur = _state.value
        if (cur.profile.avatarFrame == frame) return
        commit(cur.copy(profile = cur.profile.copy(avatarFrame = frame, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    fun updateNameEffect(effect: NameEffect) {
        val cur = _state.value
        val eco = cur.profile.economy
        if ((effect.gachaPool || effect.eventOnly || effect.gemPrice > 0) && effect.name !in eco.ownedNameEffects) return
        if (cur.profile.nameEffect == effect) return
        commit(cur.copy(profile = cur.profile.copy(nameEffect = effect, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    fun updateNameFont(font: NameFont) {
        val cur = _state.value
        if (!font.isUnlocked(cur.profile.economy.ownedNameFonts)) return
        if (cur.profile.nameFont == font) return
        commit(cur.copy(profile = cur.profile.copy(nameFont = font, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    fun updateProfileCardEffect(effect: ProfileCardEffect) {
        val cur = _state.value
        if (cur.profile.profileCardEffect == effect) return
        commit(cur.copy(profile = cur.profile.copy(profileCardEffect = effect, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    fun updateProfileBanner(banner: ProfileBanner) {
        val cur = _state.value
        if (!banner.isUnlocked(cur.profile.economy.ownedBanners)) return
        if (cur.profile.profileBanner == banner.name) return
        commit(cur.copy(profile = cur.profile.copy(profileBanner = banner.name, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    fun purchaseProfileBanner(banner: ProfileBanner): Result<Unit> {
        val cur = _state.value
        val eco = cur.profile.economy
        if (banner.isUnlocked(eco.ownedBanners)) {
            updateProfileBanner(banner)
            return Result.success(Unit)
        }
        if (banner.gemPrice <= 0) return Result.failure(IllegalStateException("Nền sự kiện LIMIT chỉ đổi bằng Bóng Tuyết"))
        if (eco.gems < banner.gemPrice) return Result.failure(IllegalStateException("Cần ${banner.gemPrice} Gem"))
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    profileBanner = banner.name,
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        gems = eco.gems - banner.gemPrice,
                        ownedBanners = eco.ownedBanners + banner.name,
                        updatedAtMs = now,
                    ),
                ),
            ),
            urgent = true,
        )
        return Result.success(Unit)
    }

    fun claimXmasQuest(claimKey: String, ticketReward: Int): Boolean {
        val cur = _state.value
        val eco = cur.profile.economy
        if (claimKey in eco.claimedQuestKeys) return false
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    economy = eco.copy(
                        eventTickets = eco.eventTickets + ticketReward.coerceAtLeast(1),
                        claimedQuestKeys = eco.claimedQuestKeys + claimKey,
                        updatedAtMs = now,
                    ),
                ),
            ),
            urgent = true,
        )
        return true
    }

    fun spendEventTicketForGame(): Boolean {
        val cur = _state.value
        val eco = cur.profile.economy
        if (eco.eventTickets < 1) return false
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    economy = eco.copy(
                        eventTickets = eco.eventTickets - 1,
                        eventGamesPlayed = eco.eventGamesPlayed + 1,
                        updatedAtMs = now,
                    ),
                ),
            ),
            urgent = true,
        )
        return true
    }

    fun awardSnowballs(earned: Int, score: Int) {
        val cur = _state.value
        val eco = cur.profile.economy
        val gain = earned.coerceAtLeast(0)
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    economy = eco.copy(
                        snowballs = eco.snowballs + gain,
                        eventBestScore = maxOf(eco.eventBestScore, score.coerceAtLeast(0)),
                        updatedAtMs = now,
                    ),
                ),
            ),
            urgent = true,
        )
    }

    fun redeemXmasShopItem(item: XmasShopItem): Result<String> {
        val cur = _state.value
        val eco = cur.profile.economy
        if (XmasEventEngine.isOwned(item, eco)) return Result.failure(IllegalStateException("Bạn đã sở hữu vật phẩm này"))
        if (eco.snowballs < item.snowballCost) return Result.failure(IllegalStateException("Cần ${item.snowballCost} Bóng Tuyết (hiện có ${eco.snowballs})"))
        val now = System.currentTimeMillis()
        val nextEco = when (item.kind) {
            XmasRewardKind.FRAME -> eco.copy(snowballs = eco.snowballs - item.snowballCost, ownedFrames = eco.ownedFrames + item.targetId, updatedAtMs = now)
            XmasRewardKind.BANNER -> eco.copy(snowballs = eco.snowballs - item.snowballCost, ownedBanners = eco.ownedBanners + item.targetId, updatedAtMs = now)
            XmasRewardKind.NAME_EFFECT -> eco.copy(snowballs = eco.snowballs - item.snowballCost, ownedNameEffects = eco.ownedNameEffects + item.targetId, updatedAtMs = now)
            XmasRewardKind.NAME_FONT -> eco.copy(snowballs = eco.snowballs - item.snowballCost, ownedNameFonts = eco.ownedNameFonts + item.targetId, updatedAtMs = now)
            XmasRewardKind.TITLE -> eco.copy(snowballs = eco.snowballs - item.snowballCost, claimedTitleIds = eco.claimedTitleIds + item.targetId, updatedAtMs = now)
            XmasRewardKind.GACHA_TICKET -> eco.copy(snowballs = eco.snowballs - item.snowballCost, gachaTickets = eco.gachaTickets + 1, updatedAtMs = now)
        }
        val nextProfile = when (item.kind) {
            XmasRewardKind.FRAME -> runCatching { AvatarFrame.valueOf(item.targetId) }.getOrNull()?.let { cur.profile.copy(avatarFrame = it, economy = nextEco, profileUpdatedAtMs = now) } ?: cur.profile.copy(economy = nextEco)
            XmasRewardKind.BANNER -> cur.profile.copy(profileBanner = item.targetId, economy = nextEco, profileUpdatedAtMs = now)
            XmasRewardKind.NAME_EFFECT -> runCatching { NameEffect.valueOf(item.targetId) }.getOrNull()?.let { cur.profile.copy(nameEffect = it, economy = nextEco, profileUpdatedAtMs = now) } ?: cur.profile.copy(economy = nextEco)
            XmasRewardKind.NAME_FONT -> runCatching { NameFont.valueOf(item.targetId) }.getOrNull()?.let { cur.profile.copy(nameFont = it, economy = nextEco, profileUpdatedAtMs = now) } ?: cur.profile.copy(economy = nextEco)
            XmasRewardKind.TITLE -> cur.profile.copy(selectedTitleId = item.targetId, economy = nextEco, profileUpdatedAtMs = now)
            XmasRewardKind.GACHA_TICKET -> cur.profile.copy(economy = nextEco)
        }
        commit(cur.copy(profile = nextProfile), urgent = true)
        return Result.success("Đã đổi thành công!")
    }

    fun pullNameStyleGacha(count: Int, mode: NameGachaBannerMode, useTicket: Boolean = false): NameGachaOutcome {
        val cur = _state.value
        val outcome = NameStyleGachaEngine.pull(cur.profile.economy, count, mode, useTicket)
        if (outcome.success) {
            commit(cur.copy(profile = cur.profile.copy(economy = outcome.nextEconomy, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
        }
        return outcome
    }

    fun equipCombo(combo: CosmeticCombo) {
        val cur = _state.value
        val eco = cur.profile.economy
        if (!combo.isFullyOwned(eco)) return
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    avatarFrame = combo.frame,
                    profileCardEffect = combo.cardEffect,
                    nameEffect = combo.nameEffect,
                    profileUpdatedAtMs = System.currentTimeMillis(),
                )
            ),
            urgent = true,
        )
    }

    fun updateSelectedTitle(titleId: String?) {
        val cur = _state.value
        if (cur.profile.selectedTitleId == titleId) return
        commit(cur.copy(profile = cur.profile.copy(selectedTitleId = titleId, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    private fun bumpPeriodCounters(eco: ProfileEconomy, nowMs: Long = System.currentTimeMillis()): ProfileEconomy {
        val dKey = QuestEngine.dayKey(nowMs)
        val wKey = QuestEngine.weekKey(nowMs)
        return eco.copy(
            dailyDateKey = dKey,
            dailyLikes = if (eco.dailyDateKey == dKey) eco.dailyLikes else 0,
            dailyProfileLikes = if (eco.dailyDateKey == dKey) eco.dailyProfileLikes else 0,
            dailyMusicChats = if (eco.dailyDateKey == dKey) eco.dailyMusicChats else 0,
            weeklyKey = wKey,
            weeklyLikes = if (eco.weeklyKey == wKey) eco.weeklyLikes else 0,
            weeklyProfileLikes = if (eco.weeklyKey == wKey) eco.weeklyProfileLikes else 0,
            weeklyMusicChats = if (eco.weeklyKey == wKey) eco.weeklyMusicChats else 0,
        )
    }

    fun claimQuest(claimKey: String, gemReward: Int): Boolean {
        val cur = _state.value
        val eco = cur.profile.economy
        if (claimKey in eco.claimedQuestKeys || gemReward <= 0) return false
        val prunedKeys = (eco.claimedQuestKeys + claimKey).toList().takeLast(180).toSet()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    economy = eco.copy(
                        gems = (eco.gems + gemReward).coerceAtLeast(0),
                        claimedQuestKeys = prunedKeys,
                        updatedAtMs = System.currentTimeMillis(),
                    )
                )
            ),
            urgent = true,
        )
        return true
    }

    /** Nhận danh hiệu mới: cộng Gem + tự mở khoá khung độc quyền (nếu danh hiệu có tặng khung). */
    fun claimTitle(title: ProfileTitle): Boolean {
        val cur = _state.value
        val eco = cur.profile.economy
        if (title.id in eco.claimedTitleIds) return false
        val nextOwnedFrames = if (title.rewardFrame != null) eco.ownedFrames + title.rewardFrame.name else eco.ownedFrames
        val now = System.currentTimeMillis()
        val nextEco = eco.copy(
            gems = (eco.gems + title.gemReward).coerceAtLeast(0),
            claimedTitleIds = eco.claimedTitleIds + title.id,
            notifiedTitleIds = eco.notifiedTitleIds + title.id,
            ownedFrames = nextOwnedFrames,
            updatedAtMs = now,
        )
        commit(cur.copy(profile = cur.profile.copy(economy = nextEco)), urgent = true)
        return true
    }

    fun markTitlesNotified(titleIds: Set<String>) {
        if (titleIds.isEmpty()) return
        val cur = _state.value
        val eco = cur.profile.economy
        if (titleIds.all { it in eco.notifiedTitleIds }) return
        commit(cur.copy(profile = cur.profile.copy(economy = eco.copy(notifiedTitleIds = eco.notifiedTitleIds + titleIds))))
    }

    /** Quyền Admin (xác thực SHA-256 email chủ sở hữu): mở khóa toàn bộ mỹ phẩm, danh hiệu & nạp Gem. */
    fun adminUnlockAll(sessionEmail: String?): Boolean {
        if (!com.tecymisut.player.ui.AdminAccess.isAdminEmail(sessionEmail)) return false
        val cur = _state.value
        val eco = cur.profile.economy
        val now = System.currentTimeMillis()
        val allFrames = AvatarFrame.publicEntries.filter { it != AvatarFrame.NONE }.map { it.name }.toSet()
        val allCards = ProfileCardEffect.entries.filter { it != ProfileCardEffect.NONE }.map { it.name }.toSet()
        val allNames = NameEffect.entries.filter { it != NameEffect.DEFAULT }.map { it.name }.toSet()
        val allFonts = NameFont.entries.filter { it != NameFont.DEFAULT }.map { it.name }.toSet()
        val allTitles = ProfileTitle.entries.map { it.id }.toSet()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        gems = maxOf(eco.gems, 999_999),
                        ownedFrames = eco.ownedFrames + allFrames,
                        ownedCardEffects = eco.ownedCardEffects + allCards,
                        ownedNameEffects = eco.ownedNameEffects + allNames,
                        ownedNameFonts = eco.ownedNameFonts + allFonts,
                        claimedTitleIds = eco.claimedTitleIds + allTitles,
                        notifiedTitleIds = eco.notifiedTitleIds + allTitles,
                        updatedAtMs = now,
                    ),
                )
            ),
            urgent = true,
        )
        return true
    }

    fun adminUnlockCategory(sessionEmail: String?, category: String): Boolean {
        if (!com.tecymisut.player.ui.AdminAccess.isAdminEmail(sessionEmail)) return false
        val cur = _state.value
        val eco = cur.profile.economy
        val now = System.currentTimeMillis()
        val nextEco = when (category) {
            "frames" -> eco.copy(ownedFrames = eco.ownedFrames + AvatarFrame.publicEntries.filter { it != AvatarFrame.NONE }.map { it.name }, updatedAtMs = now)
            "cards" -> eco.copy(ownedCardEffects = eco.ownedCardEffects + ProfileCardEffect.entries.filter { it != ProfileCardEffect.NONE }.map { it.name }, updatedAtMs = now)
            "names" -> eco.copy(ownedNameEffects = eco.ownedNameEffects + NameEffect.entries.filter { it != NameEffect.DEFAULT }.map { it.name }, updatedAtMs = now)
            "fonts" -> eco.copy(ownedNameFonts = eco.ownedNameFonts + NameFont.entries.filter { it != NameFont.DEFAULT }.map { it.name }, updatedAtMs = now)
            "titles" -> {
                val ids = ProfileTitle.entries.map { it.id }.toSet()
                eco.copy(claimedTitleIds = eco.claimedTitleIds + ids, notifiedTitleIds = eco.notifiedTitleIds + ids, updatedAtMs = now)
            }
            else -> return false
        }
        commit(cur.copy(profile = cur.profile.copy(profileUpdatedAtMs = now, economy = nextEco)), urgent = true)
        return true
    }

    fun adminAddGems(sessionEmail: String?, amount: Int): Boolean {
        if (!com.tecymisut.player.ui.AdminAccess.isAdminEmail(sessionEmail) || amount <= 0) return false
        val cur = _state.value
        val eco = cur.profile.economy
        val now = System.currentTimeMillis()
        val nextGems = (eco.gems.toLong() + amount.toLong()).coerceAtMost(9_999_999L).toInt()
        commit(cur.copy(profile = cur.profile.copy(economy = eco.copy(gems = nextGems, updatedAtMs = now))), urgent = true)
        return true
    }

    fun adminQuickEquip(
        sessionEmail: String?,
        frame: AvatarFrame,
        card: ProfileCardEffect,
        nameEffect: NameEffect,
        titleId: String?,
    ): Boolean {
        if (!com.tecymisut.player.ui.AdminAccess.isAdminEmail(sessionEmail)) return false
        val cur = _state.value
        val eco = cur.profile.economy
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    avatarFrame = frame,
                    profileCardEffect = card,
                    nameEffect = nameEffect,
                    selectedTitleId = titleId,
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        ownedFrames = eco.ownedFrames + frame.name,
                        ownedCardEffects = eco.ownedCardEffects + card.name,
                        ownedNameEffects = eco.ownedNameEffects + nameEffect.name,
                        claimedTitleIds = if (titleId != null) eco.claimedTitleIds + titleId else eco.claimedTitleIds,
                        updatedAtMs = now,
                    ),
                )
            ),
            urgent = true,
        )
        return true
    }

    fun purchaseFrame(frame: AvatarFrame): Result<Unit> {
        val cur = _state.value
        val eco = cur.profile.economy
        val en = cur.profile.language == AppLanguage.EN
        if (frame.name in eco.ownedFrames) {
            updateAvatarFrame(frame)
            return Result.success(Unit)
        }
        if (frame.gemPrice <= 0) return Result.failure(IllegalStateException(if (en) "This frame is not sold in the Store" else "Khung này không bán trong Cửa hàng"))
        if (eco.gems < frame.gemPrice) return Result.failure(IllegalStateException(if (en) "Need ${frame.gemPrice - eco.gems} more Gems" else "Cần thêm ${frame.gemPrice - eco.gems} Gem để mua khung này"))
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    avatarFrame = frame,
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        gems = eco.gems - frame.gemPrice,
                        ownedFrames = eco.ownedFrames + frame.name,
                        updatedAtMs = now,
                    ),
                )
            ),
            urgent = true,
        )
        return Result.success(Unit)
    }

    fun purchaseNameEffect(effect: NameEffect): Result<Unit> {
        val cur = _state.value
        val eco = cur.profile.economy
        val en = cur.profile.language == AppLanguage.EN
        if (effect.name in eco.ownedNameEffects) {
            updateNameEffect(effect)
            return Result.success(Unit)
        }
        if (effect.gachaPool || effect.eventOnly || effect.gemPrice <= 0) {
            return Result.failure(IllegalStateException(if (en) "Obtain this effect from Christmas Event / Gacha Machine" else "Hiệu ứng này chỉ nhận qua Sự kiện Giáng Sinh / Máy Gacha"))
        }
        if (eco.gems < effect.gemPrice) return Result.failure(IllegalStateException(if (en) "Need ${effect.gemPrice - eco.gems} more Gems" else "Cần thêm ${effect.gemPrice - eco.gems} Gem để mua hiệu ứng này"))
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    nameEffect = effect,
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        gems = eco.gems - effect.gemPrice,
                        ownedNameEffects = eco.ownedNameEffects + effect.name,
                        updatedAtMs = now,
                    ),
                )
            ),
            urgent = true,
        )
        return Result.success(Unit)
    }

    fun purchaseNameFont(font: NameFont): Result<Unit> {
        val cur = _state.value
        val eco = cur.profile.economy
        val en = cur.profile.language == AppLanguage.EN
        if (font.isUnlocked(eco.ownedNameFonts)) {
            updateNameFont(font)
            return Result.success(Unit)
        }
        if (font.gachaPool || font.eventOnly || font.gemPrice <= 0) {
            return Result.failure(IllegalStateException(if (en) "Obtain this font from Christmas Event / Gacha Machine" else "Phông chữ này chỉ nhận qua Sự kiện Giáng Sinh / Máy Gacha"))
        }
        if (eco.gems < font.gemPrice) return Result.failure(IllegalStateException(if (en) "Need ${font.gemPrice - eco.gems} more Gems" else "Cần thêm ${font.gemPrice - eco.gems} Gem để mua phông chữ này"))
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    nameFont = font,
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        gems = eco.gems - font.gemPrice,
                        ownedNameFonts = eco.ownedNameFonts + font.name,
                        updatedAtMs = now,
                    ),
                )
            ),
            urgent = true,
        )
        return Result.success(Unit)
    }

    fun purchaseCardEffect(effect: ProfileCardEffect): Result<Unit> {
        val cur = _state.value
        val eco = cur.profile.economy
        val en = cur.profile.language == AppLanguage.EN
        if (effect == ProfileCardEffect.NONE || effect.name in eco.ownedCardEffects) {
            updateProfileCardEffect(effect)
            return Result.success(Unit)
        }
        if (effect.gemPrice <= 0) return Result.failure(IllegalStateException(if (en) "This card effect is not sold in the Store" else "Hiệu ứng thẻ này không bán trong Cửa hàng"))
        if (eco.gems < effect.gemPrice) return Result.failure(IllegalStateException(if (en) "Need ${effect.gemPrice - eco.gems} more Gems" else "Cần thêm ${effect.gemPrice - eco.gems} Gem để mua hiệu ứng thẻ này"))
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    profileCardEffect = effect,
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        gems = eco.gems - effect.gemPrice,
                        ownedCardEffects = eco.ownedCardEffects + effect.name,
                        updatedAtMs = now,
                    ),
                )
            ),
            urgent = true,
        )
        return Result.success(Unit)
    }

    fun purchaseCombo(combo: CosmeticCombo): Result<Unit> {
        val cur = _state.value
        val eco = cur.profile.economy
        val en = cur.profile.language == AppLanguage.EN
        if (combo.isFullyOwned(eco)) {
            equipCombo(combo)
            return Result.success(Unit)
        }
        val cost = combo.effectivePrice(eco)
        if (eco.gems < cost) return Result.failure(IllegalStateException(if (en) "Need ${cost - eco.gems} more Gems for this bundle" else "Cần thêm ${cost - eco.gems} Gem để mua bộ Combo này"))
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    avatarFrame = combo.frame,
                    profileCardEffect = combo.cardEffect,
                    nameEffect = combo.nameEffect,
                    profileUpdatedAtMs = now,
                    economy = eco.copy(
                        gems = (eco.gems - cost).coerceAtLeast(0),
                        ownedFrames = eco.ownedFrames + combo.frame.name,
                        ownedCardEffects = eco.ownedCardEffects + combo.cardEffect.name,
                        ownedNameEffects = eco.ownedNameEffects + combo.nameEffect.name,
                        updatedAtMs = now,
                    ),
                )
            ),
            urgent = true,
        )
        return Result.success(Unit)
    }

    fun recordProfileLiked(targetUserId: String): Boolean {
        if (targetUserId.isBlank()) return false
        val cur = _state.value
        val eco = bumpPeriodCounters(cur.profile.economy)
        if (targetUserId in eco.likedProfileIds) return false
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    economy = eco.copy(
                        likedProfileIds = eco.likedProfileIds + targetUserId,
                        dailyProfileLikes = eco.dailyProfileLikes + 1,
                        weeklyProfileLikes = eco.weeklyProfileLikes + 1,
                        updatedAtMs = System.currentTimeMillis(),
                    )
                )
            ),
            urgent = true,
        )
        return true
    }

    fun recordMusicChatSent() {
        val cur = _state.value
        val eco = bumpPeriodCounters(cur.profile.economy)
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    economy = eco.copy(
                        dailyMusicChats = eco.dailyMusicChats + 1,
                        weeklyMusicChats = eco.weeklyMusicChats + 1,
                        totalMusicChatsSent = eco.totalMusicChatsSent + 1,
                        updatedAtMs = System.currentTimeMillis(),
                    )
                )
            ),
            urgent = true,
        )
    }

    fun recordCommunityUpload(minServerCount: Int = 0) {
        val cur = _state.value
        val eco = cur.profile.economy
        val nextCount = if (minServerCount > 0) maxOf(eco.communityUploadCount, minServerCount) else eco.communityUploadCount + 1
        if (nextCount == eco.communityUploadCount) return
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    economy = eco.copy(
                        communityUploadCount = nextCount,
                        updatedAtMs = System.currentTimeMillis(),
                    )
                )
            ),
            urgent = true,
        )
    }

    fun updateAudioLab(lab: AudioLabSettings) {
        val cur = _state.value
        commit(cur.copy(profile = cur.profile.copy(audioLab = lab)))
    }

    fun saveLinkedCollection(collection: LinkedCollection) {
        val cur = _state.value
        val key = collection.sourceUrl.trim().lowercase()
        val capped = collection.copy(tracks = collection.tracks.distinctBy { it.id }.take(MAX_COLLECTION_TRACKS))
        // Giữ nguyên tất cả các album/playlist đã liên kết trước đó, chỉ cập nhật nếu trùng đúng URL (tối đa 200 bài/tuyển tập)
        val nextCols = listOf(capped) + cur.linkedCollections.filterNot { it.sourceUrl.trim().lowercase() == key }
        val nextPlats = nextCols.map { it.platform }.distinct()
        commit(
            cur.copy(
                linkedCollections = nextCols,
                profile = cur.profile.copy(linkedPlatforms = nextPlats),
            )
        )
    }

    /** Bỏ 1 bài không yêu thích khỏi tuyển tập YT/Spotify (hoặc toàn bộ tuyển tập khi sourceUrl == null). */
    fun removeTrackFromCollection(sourceUrl: String?, trackId: String) {
        val cur = _state.value
        commit(removeTrackFromCollectionSnapshot(cur, sourceUrl, trackId))
    }

    fun removeLinkedCollection(sourceUrl: String) {
        val cur = _state.value
        val key = sourceUrl.trim().lowercase()
        val nextCols = cur.linkedCollections.filterNot { it.sourceUrl.trim().lowercase() == key }
        val nextPlats = nextCols.map { it.platform }.distinct()
        commit(
            cur.copy(
                linkedCollections = nextCols,
                profile = cur.profile.copy(linkedPlatforms = nextPlats),
            )
        )
    }

    fun unlinkPlatform(platformName: String) {
        val cur = _state.value
        val nextCols = cur.linkedCollections.filterNot { it.platform == platformName }
        commit(
            cur.copy(
                linkedCollections = nextCols,
                profile = cur.profile.copy(linkedPlatforms = nextCols.map { it.platform }.distinct()),
            )
        )
    }

    fun createPlaylist(name: String, initialTrack: Track? = null): UserPlaylist? {
        val clean = name.trim().take(48)
        if (clean.isEmpty()) return null
        val cur = _state.value
        val pl = UserPlaylist(
            id = "pl_${System.currentTimeMillis()}",
            name = clean,
            tracks = listOfNotNull(initialTrack),
        )
        commit(cur.copy(playlists = listOf(pl) + cur.playlists))
        return pl
    }

    /** Thêm bài vào playlist (tối đa 200 bài/playlist). Trả về true nếu vừa thêm thành công. */
    fun addTrackToPlaylist(playlistId: String, track: Track): Boolean {
        val cur = _state.value
        var added = false
        val next = cur.playlists.map { pl ->
            if (pl.id == playlistId && pl.tracks.none { it.id == track.id } && pl.tracks.size < MAX_PLAYLIST_TRACKS) {
                added = true
                pl.copy(tracks = pl.tracks + track)
            } else pl
        }
        if (added) commit(cur.copy(playlists = next))
        return added
    }

    /** Thêm bài vào playlist (hoặc bỏ ra nếu đã có; giới hạn 200 bài/playlist). Trả về true nếu vừa thêm, false nếu vừa bỏ hoặc đã đầy. */
    fun toggleTrackInPlaylist(playlistId: String, track: Track): Boolean {
        val cur = _state.value
        var added = false
        var changed = false
        val next = cur.playlists.map { pl ->
            if (pl.id != playlistId) pl
            else if (pl.tracks.any { it.id == track.id }) {
                added = false
                changed = true
                pl.copy(tracks = pl.tracks.filterNot { it.id == track.id })
            } else if (pl.tracks.size < MAX_PLAYLIST_TRACKS) {
                added = true
                changed = true
                pl.copy(tracks = pl.tracks + track)
            } else pl
        }
        if (changed) commit(cur.copy(playlists = next))
        return added
    }

    /** Chỉ bỏ bài ra khỏi playlist (tuyệt đối KHÔNG cho vào danh sách không yêu thích / disliked). */
    fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        val cur = _state.value
        commit(removeTrackFromPlaylistSnapshot(cur, playlistId, trackId))
    }

    /** Đổi thứ tự 1 bài lên/xuống bên trong playlist. */
    fun moveTrackInPlaylist(playlistId: String, fromIndex: Int, toIndex: Int) {
        val cur = _state.value
        val next = moveTrackInPlaylistSnapshot(cur, playlistId, fromIndex, toIndex)
        if (next !== cur) commit(next)
    }

    fun deletePlaylist(playlistId: String) {
        val cur = _state.value
        commit(cur.copy(playlists = cur.playlists.filterNot { it.id == playlistId }))
    }

    fun updateProfileName(name: String) {
        val cleaned = name.trim().take(32)
        if (cleaned.isEmpty()) return
        val cur = _state.value
        val now = System.currentTimeMillis()
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    name = cleaned,
                    profileUpdatedAtMs = now,
                    nameUpdatedAtMs = now,
                )
            ),
            urgent = true,
        )
    }

    fun saveGenres(genres: List<String>, markOnboarded: Boolean = true) {
        val cur = _state.value
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    selectedGenres = genres.distinct(),
                    onboardingDone = markOnboarded || cur.profile.onboardingDone,
                    profileUpdatedAtMs = System.currentTimeMillis(),
                )
            ),
            urgent = true,
        )
    }

    fun saveAvatarFromUri(sourceUri: Uri, cloudUserId: String? = null) {
        scope.launch {
            try {
                val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                    ?: return@launch
                saveCroppedAvatarBytesInternal(rawBytes, cloudUserId)
            } catch (_: Exception) {
            }
        }
    }

    fun saveCroppedAvatarBytes(jpegBytes: ByteArray, cloudUserId: String? = null) {
        if (jpegBytes.isEmpty()) return
        scope.launch {
            try {
                saveCroppedAvatarBytesInternal(jpegBytes, cloudUserId)
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun saveCroppedAvatarBytesInternal(rawBytes: ByteArray, cloudUserId: String?) {
        // Đặt tên kèm timestamp để Coil tải ngay ảnh mới không dính cache cũ
        val outFile = File(context.filesDir, "avatar_${System.currentTimeMillis()}.jpg")
        outFile.writeBytes(rawBytes)

        // Dọn ảnh avatar cũ của app trong filesDir
        val oldPath = _state.value.profile.avatarPath
        commit(_state.value.copy(profile = _state.value.profile.copy(avatarPath = outFile.absolutePath, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
        if (!oldPath.isNullOrBlank() && oldPath != outFile.absolutePath && !oldPath.startsWith("http", ignoreCase = true)) {
            runCatching { File(oldPath).delete() }
        }

        // Tải ảnh đại diện lên đám mây (nếu đã đăng nhập Google) để không bao giờ mất ảnh khi cập nhật / cài lại
        if (!cloudUserId.isNullOrBlank()) {
            val publicUrl = SocialClient.uploadProfileAvatar(cloudUserId, rawBytes)
            if (!publicUrl.isNullOrBlank()) {
                commit(_state.value.copy(profile = _state.value.profile.copy(avatarPath = publicUrl, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
            }
        }
    }

    fun updateAvatarUrl(publicUrl: String) {
        if (publicUrl.isBlank()) return
        val cur = _state.value
        if (cur.profile.avatarPath == publicUrl) return
        commit(cur.copy(profile = cur.profile.copy(avatarPath = publicUrl, profileUpdatedAtMs = System.currentTimeMillis())), urgent = true)
    }

    fun addSearchHistory(query: String) {
        val q = query.trim()
        if (q.isEmpty()) return
        val cur = _state.value
        val next = (listOf(q) + cur.searchHistory.filterNot { it.equals(q, ignoreCase = true) }).take(12)
        commit(cur.copy(searchHistory = next))
    }

    fun removeSearchHistory(query: String) {
        val cur = _state.value
        commit(cur.copy(searchHistory = cur.searchHistory.filterNot { it == query }))
    }

    fun applyGoogleAccountDefaults(displayName: String?, avatarUrl: String?, joinedAtMs: Long) {
        val cur = _state.value
        val p = cur.profile
        // Chỉ điền tên mặc định từ Google nếu người dùng CHƯA từng tự đặt tên (nameUpdatedAtMs == 0L)
        val nextName = if (p.nameUpdatedAtMs == 0L && (p.name.isBlank() || p.name == "Cal") && !displayName.isNullOrBlank()) {
            displayName.trim().take(32)
        } else {
            p.name
        }
        val nextAvatar = if (p.avatarPath.isNullOrBlank() && !avatarUrl.isNullOrBlank()) avatarUrl else p.avatarPath
        val nextJoined = if (p.joinedAtMs <= 0L && joinedAtMs > 0L) joinedAtMs else p.joinedAtMs
        if (nextName == p.name && nextAvatar == p.avatarPath && nextJoined == p.joinedAtMs) return
        commit(cur.copy(profile = p.copy(name = nextName, avatarPath = nextAvatar, joinedAtMs = nextJoined)))
    }

    fun exportSnapshotJson(): JSONObject = encodeSnapshot(_state.value)

    /** Gộp dữ liệu tải về từ Supabase vào máy — giữ đồng bộ tuyệt đối giữa nhiều điện thoại đăng nhập cùng 1 tài khoản. */
    fun mergeFromCloud(cloud: LibrarySnapshot) {
        val targetFile = file
        val next = mergeSnapshots(_state.value, cloud)
        _state.value = next
        scope.launch { saveToDisk(next, targetFile) }
    }

    /** Khôi phục / gộp thêm bản sao hồ sơ & ví Gem từ `tecymisut-social` (kênh dự phòng siêu nhanh khi đổi điện thoại). */
    fun mergeFromSocialShowcase(showcase: PublicProfileShowcase) {
        val eco = showcase.economy ?: ProfileEconomy(
            ownedFrames = if (showcase.avatarFrame != AvatarFrame.NONE) setOf(showcase.avatarFrame.name) else emptySet(),
            ownedNameEffects = if (showcase.nameEffect != NameEffect.DEFAULT) setOf(showcase.nameEffect.name) else emptySet(),
            ownedNameFonts = if (showcase.nameFont != NameFont.DEFAULT) setOf(showcase.nameFont.name) else emptySet(),
            ownedCardEffects = if (showcase.profileCardEffect != ProfileCardEffect.NONE) setOf(showcase.profileCardEffect.name) else emptySet(),
            claimedTitleIds = setOfNotNull(showcase.titleId),
            notifiedTitleIds = setOfNotNull(showcase.titleId),
        )
        val overlay = LibrarySnapshot(
            profile = UserProfile(
                name = showcase.displayName,
                avatarPath = showcase.avatarUrl,
                profileCardColorHex = showcase.cardColorHex,
                avatarFrame = showcase.avatarFrame,
                nameEffect = showcase.nameEffect,
                nameFont = showcase.nameFont,
                profileCardEffect = showcase.profileCardEffect,
                profileBanner = showcase.profileBanner,
                selectedTitleId = showcase.titleId,
                profileUpdatedAtMs = showcase.profileUpdatedAtMs,
                nameUpdatedAtMs = showcase.nameUpdatedAtMs,
                economy = eco,
            )
        )
        mergeFromCloud(overlay)
    }

    private fun commit(next: LibrarySnapshot, urgent: Boolean = false) {
        val targetFile = file
        val withJoin = if (next.profile.joinedAtMs <= 0L) {
            next.copy(profile = next.profile.copy(joinedAtMs = System.currentTimeMillis()))
        } else next
        _state.value = withJoin
        scope.launch { saveToDisk(withJoin, targetFile) }
        onLocalChange?.invoke(urgent)
    }

    private fun loadFromDisk(targetFile: File = file): LibrarySnapshot {
        val source = when {
            targetFile.exists() -> targetFile
            activeAccountKey == "guest" && legacyFile.exists() -> legacyFile
            else -> return LibrarySnapshot(profile = UserProfile(joinedAtMs = System.currentTimeMillis()))
        }
        return try {
            decodeSnapshot(JSONObject(source.readText()))
        } catch (_: Exception) {
            LibrarySnapshot(profile = UserProfile(joinedAtMs = System.currentTimeMillis()))
        }
    }

    @Synchronized
    private fun saveToDisk(snapshot: LibrarySnapshot, target: File = file) {
        try {
            val root = encodeSnapshot(snapshot)
            val tmp = File(target.parentFile, "${target.name}.tmp")
            tmp.writeText(root.toString())
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
        } catch (_: Exception) {
        }
    }

    companion object {
        const val MAX_PLAYLIST_TRACKS = 200
        const val MAX_COLLECTION_TRACKS = 200
        const val MAX_RECENT_TRACKS = 300
        const val AUTO_TOP_MIX_LIMIT = 50

        /** Gộp 2 snapshot cục bộ & đám mây theo mốc thời gian mới nhất (Last-Write-Wins cho trang bị & Gem, hợp nhất cho kho vật phẩm/danh hiệu/nhạc). */
        fun mergeSnapshots(local: LibrarySnapshot, cloud: LibrarySnapshot): LibrarySnapshot {
            val mergedLiked = (local.liked + cloud.liked).distinctBy { it.id }
            val mergedDisliked = (local.disliked + cloud.disliked).distinctBy { it.id }
            val dislikedSet = mergedDisliked.mapTo(HashSet()) { it.id }
            val mergedRecent = (local.recent + cloud.recent)
                .distinctBy { it.id }
                .filterNot { it.id in dislikedSet }
                .take(MAX_RECENT_TRACKS)
            val mergedHistory = (local.searchHistory + cloud.searchHistory)
                .distinctBy { it.lowercase() }
                .take(12)
            val mergedEvents = (local.listenEvents + cloud.listenEvents)
                .distinctBy { "${it.trackId}:${it.timestampMs}" }
                .sortedByDescending { it.timestampMs }
                .take(5000)

            val cp = cloud.profile
            val lp = local.profile
            val cloudHasAnyIdentity = cp.profileUpdatedAtMs > 0L ||
                cp.avatarFrame != AvatarFrame.NONE ||
                cp.nameEffect != NameEffect.DEFAULT ||
                cp.nameFont != NameFont.DEFAULT ||
                cp.profileCardEffect != ProfileCardEffect.NONE ||
                cp.profileCardColorHex != 0xFF142E27 ||
                (!cp.selectedTitleId.isNullOrBlank() && cp.selectedTitleId != ProfileTitle.NEWBIE.id)
            val cloudProfileNewer = cp.profileUpdatedAtMs > lp.profileUpdatedAtMs ||
                (lp.profileUpdatedAtMs == 0L && cloudHasAnyIdentity)

            val localIsCustomFile = !lp.avatarPath.isNullOrBlank() &&
                !lp.avatarPath.startsWith("http", ignoreCase = true) &&
                File(lp.avatarPath).exists()
            val localIsCustomCloud = lp.avatarPath?.contains("/community_audio/avatars/", ignoreCase = true) == true
            val cloudIsCustomCloud = cp.avatarPath?.contains("/community_audio/avatars/", ignoreCase = true) == true
            val mergedAvatar = when {
                cloudProfileNewer && !cp.avatarPath.isNullOrBlank() && cp.avatarPath.startsWith("http", ignoreCase = true) -> cp.avatarPath
                localIsCustomFile || localIsCustomCloud -> lp.avatarPath
                cloudIsCustomCloud -> cp.avatarPath
                !lp.avatarPath.isNullOrBlank() -> lp.avatarPath
                !cp.avatarPath.isNullOrBlank() -> cp.avatarPath
                else -> lp.avatarPath
            }
            val mergedNameUpdatedAt = maxOf(lp.nameUpdatedAtMs, cp.nameUpdatedAtMs)
            val localIsPlaceholder = lp.nameUpdatedAtMs == 0L && (lp.name.isBlank() || lp.name == "Cal" || lp.name == "Member" || Regex("^user\\d{8}$").matches(lp.name))
            val cloudIsPlaceholder = cp.nameUpdatedAtMs == 0L && (cp.name.isBlank() || cp.name == "Cal" || cp.name == "Member" || Regex("^user\\d{8}$").matches(cp.name))
            val mergedName = when {
                lp.nameUpdatedAtMs > cp.nameUpdatedAtMs && lp.name.isNotBlank() -> lp.name
                cp.nameUpdatedAtMs > lp.nameUpdatedAtMs && cp.name.isNotBlank() -> cp.name
                lp.nameUpdatedAtMs > 0L && lp.name.isNotBlank() -> lp.name
                cp.nameUpdatedAtMs > 0L && cp.name.isNotBlank() -> cp.name
                localIsPlaceholder && !cloudIsPlaceholder -> cp.name
                cloudProfileNewer && !cloudIsPlaceholder -> cp.name
                else -> lp.name
            }
            val mergedGenres = (lp.selectedGenres + cp.selectedGenres).distinct()
            val mergedOnboarded = lp.onboardingDone || cp.onboardingDone || mergedGenres.isNotEmpty()
            val mergedUiStyle = when {
                cloudProfileNewer && cp.profileUpdatedAtMs > 0L -> cp.uiStyle
                lp.uiStyle == UiStyle.DEFAULT && cp.uiStyle != UiStyle.DEFAULT -> cp.uiStyle
                else -> lp.uiStyle
            }
            val mergedJoined = listOf(lp.joinedAtMs, cp.joinedAtMs).filter { it > 0L }.minOrNull() ?: System.currentTimeMillis()
            val mergedCardColor = when {
                cloudProfileNewer -> cp.profileCardColorHex
                lp.profileCardColorHex == 0xFF142E27 && cp.profileCardColorHex != 0xFF142E27 -> cp.profileCardColorHex
                else -> lp.profileCardColorHex
            }
            val mergedFrame = when {
                cloudProfileNewer -> cp.avatarFrame
                lp.avatarFrame == AvatarFrame.NONE && cp.avatarFrame != AvatarFrame.NONE -> cp.avatarFrame
                else -> lp.avatarFrame
            }.let { if (it.isExperimental) AvatarFrame.NONE else it }
            val mergedNameEffect = when {
                cloudProfileNewer -> cp.nameEffect
                lp.nameEffect == NameEffect.DEFAULT && cp.nameEffect != NameEffect.DEFAULT -> cp.nameEffect
                else -> lp.nameEffect
            }
            val mergedNameFont = when {
                cloudProfileNewer -> cp.nameFont
                lp.nameFont == NameFont.DEFAULT && cp.nameFont != NameFont.DEFAULT -> cp.nameFont
                else -> lp.nameFont
            }
            val mergedCardEffect = when {
                cloudProfileNewer -> cp.profileCardEffect
                lp.profileCardEffect == ProfileCardEffect.NONE && cp.profileCardEffect != ProfileCardEffect.NONE -> cp.profileCardEffect
                else -> lp.profileCardEffect
            }
            val mergedSelectedTitle = when {
                cloudProfileNewer -> cp.selectedTitleId
                (lp.selectedTitleId.isNullOrBlank() || lp.selectedTitleId == ProfileTitle.NEWBIE.id) &&
                    !cp.selectedTitleId.isNullOrBlank() && cp.selectedTitleId != ProfileTitle.NEWBIE.id -> cp.selectedTitleId
                else -> lp.selectedTitleId
            }

            // Gộp ProfileEconomy chính xác giữa nhiều máy (không mất danh hiệu/khung đã mua, không nhân đôi hay làm mất Gem đã chi)
            val le = lp.economy
            val ce = cp.economy
            val cloudEcoNewer = ce.updatedAtMs > le.updatedAtMs
            val mergedOwnedFrames = le.ownedFrames + ce.ownedFrames
            val mergedOwnedEffects = le.ownedNameEffects + ce.ownedNameEffects
            val mergedOwnedFonts = le.ownedNameFonts + ce.ownedNameFonts
            val mergedOwnedCardEffects = le.ownedCardEffects + ce.ownedCardEffects
            val mergedClaimedTitles = le.claimedTitleIds + ce.claimedTitleIds
            val mergedNotifiedTitles = le.notifiedTitleIds + ce.notifiedTitleIds + mergedClaimedTitles
            val mergedClaimedQuests = (le.claimedQuestKeys + ce.claimedQuestKeys).toList().takeLast(200).toSet()
            val mergedLikedProfiles = le.likedProfileIds + ce.likedProfileIds

            val mergedGems = when {
                ce.updatedAtMs > le.updatedAtMs -> {
                    val offlineLocalTitlesBonus = (le.claimedTitleIds - ce.claimedTitleIds)
                        .sumOf { ProfileTitle.byId(it)?.gemReward ?: 0 }
                    (ce.gems + offlineLocalTitlesBonus).coerceAtLeast(0)
                }
                le.updatedAtMs > ce.updatedAtMs -> {
                    val offlineCloudTitlesBonus = (ce.claimedTitleIds - le.claimedTitleIds)
                        .sumOf { ProfileTitle.byId(it)?.gemReward ?: 0 }
                    (le.gems + offlineCloudTitlesBonus).coerceAtLeast(0)
                }
                else -> maxOf(le.gems, ce.gems)
            }

            val (dKey, dLikes, dProfLikes, dChats) = when {
                ce.dailyDateKey > le.dailyDateKey -> listOf(ce.dailyDateKey, ce.dailyLikes, ce.dailyProfileLikes, ce.dailyMusicChats)
                le.dailyDateKey > ce.dailyDateKey -> listOf(le.dailyDateKey, le.dailyLikes, le.dailyProfileLikes, le.dailyMusicChats)
                else -> listOf(
                    le.dailyDateKey.ifBlank { ce.dailyDateKey },
                    maxOf(le.dailyLikes, ce.dailyLikes),
                    maxOf(le.dailyProfileLikes, ce.dailyProfileLikes),
                    maxOf(le.dailyMusicChats, ce.dailyMusicChats),
                )
            }
            val (wKey, wLikes, wProfLikes, wChats) = when {
                ce.weeklyKey > le.weeklyKey -> listOf(ce.weeklyKey, ce.weeklyLikes, ce.weeklyProfileLikes, ce.weeklyMusicChats)
                le.weeklyKey > ce.weeklyKey -> listOf(le.weeklyKey, le.weeklyLikes, le.weeklyProfileLikes, le.weeklyMusicChats)
                else -> listOf(
                    le.weeklyKey.ifBlank { ce.weeklyKey },
                    maxOf(le.weeklyLikes, ce.weeklyLikes),
                    maxOf(le.weeklyProfileLikes, ce.weeklyProfileLikes),
                    maxOf(le.weeklyMusicChats, ce.weeklyMusicChats),
                )
            }

            val mergedPlaylists = mergePlaylists(local.playlists, cloud.playlists)
            val mergedLinked = (local.linkedCollections + cloud.linkedCollections).distinctBy { it.sourceUrl.trim().lowercase() }
            val mergedOffsets = LinkedHashMap<String, Long>().apply {
                cloud.lyricsOffsets.forEach { (k, v) -> if (k.isNotBlank() && v != 0L) put(k, v.coerceIn(-15_000L, 15_000L)) }
                local.lyricsOffsets.forEach { (k, v) -> if (k.isNotBlank() && v != 0L) put(k, v.coerceIn(-15_000L, 15_000L)) }
                while (size > 300) {
                    val first = keys.firstOrNull() ?: break
                    remove(first)
                }
            }
            val mergedTickets = LinkedHashMap<String, SavedRecapTicket>().apply {
                (cloud.savedRecapTickets + local.savedRecapTickets)
                    .sortedByDescending { it.savedAtMs }
                    .forEach { t ->
                        if (t.id.isNotBlank()) {
                            val prev = this[t.id]
                            if (prev == null || t.savedAtMs >= prev.savedAtMs) put(t.id, t)
                        }
                    }
            }.values.sortedByDescending { it.savedAtMs }.take(24)
            return LibrarySnapshot(
                liked = mergedLiked.filterNot { it.id in dislikedSet },
                disliked = mergedDisliked,
                recent = mergedRecent,
                playlists = mergedPlaylists,
                linkedCollections = mergedLinked,
                searchHistory = mergedHistory,
                profile = UserProfile(
                    name = mergedName,
                    avatarPath = mergedAvatar,
                    selectedGenres = mergedGenres,
                    onboardingDone = mergedOnboarded,
                    uiStyle = mergedUiStyle,
                    navBarStyle = lp.navBarStyle,
                    joinedAtMs = mergedJoined,
                    language = lp.language,
                    lowSpecMode = lp.lowSpecMode,
                    clockStyle = lp.clockStyle,
                    linkedPlatforms = (lp.linkedPlatforms + cp.linkedPlatforms + mergedLinked.map { it.platform }).distinct(),
                    lyricsOffsetMs = lp.lyricsOffsetMs,
                    vinylMode = lp.vinylMode,
                    notifArtStyle = lp.notifArtStyle,
                    dynamicIslandEnabled = lp.dynamicIslandEnabled,
                    landscapeStyle = lp.landscapeStyle,
                    landscapeLyricsOnLeft = lp.landscapeLyricsOnLeft,
                    lyricsStyle = lp.lyricsStyle,
                    lyricsColorHex = lp.lyricsColorHex,
                    smoothEndFade = lp.smoothEndFade,
                    crossfadeSec = lp.crossfadeSec,
                    normalizeVolume = lp.normalizeVolume,
                    streamMode = lp.streamMode,
                    searchScope = lp.searchScope,
                    profileCardColorHex = mergedCardColor,
                    avatarFrame = mergedFrame,
                    nameEffect = mergedNameEffect,
                    nameFont = mergedNameFont,
                    profileCardEffect = mergedCardEffect,
                    profileBanner = if (cloudProfileNewer && cp.profileBanner != "BANNER_DEFAULT") cp.profileBanner else lp.profileBanner,
                    selectedTitleId = mergedSelectedTitle,
                    profileUpdatedAtMs = maxOf(lp.profileUpdatedAtMs, cp.profileUpdatedAtMs),
                    nameUpdatedAtMs = mergedNameUpdatedAt,
                    economy = ProfileEconomy(
                        gems = mergedGems,
                        ownedFrames = mergedOwnedFrames,
                        ownedNameEffects = mergedOwnedEffects,
                        ownedNameFonts = mergedOwnedFonts,
                        ownedCardEffects = mergedOwnedCardEffects,
                        ownedBanners = le.ownedBanners + ce.ownedBanners,
                        claimedTitleIds = mergedClaimedTitles,
                        notifiedTitleIds = mergedNotifiedTitles,
                        claimedQuestKeys = mergedClaimedQuests,
                        dailyDateKey = dKey as String,
                        dailyLikes = dLikes as Int,
                        dailyProfileLikes = dProfLikes as Int,
                        dailyMusicChats = dChats as Int,
                        weeklyKey = wKey as String,
                        weeklyLikes = wLikes as Int,
                        weeklyProfileLikes = wProfLikes as Int,
                        weeklyMusicChats = wChats as Int,
                        likedProfileIds = mergedLikedProfiles,
                        totalMusicChatsSent = maxOf(le.totalMusicChatsSent, ce.totalMusicChatsSent),
                        communityUploadCount = maxOf(le.communityUploadCount, ce.communityUploadCount),
                        snowballs = if (cloudEcoNewer) ce.snowballs else le.snowballs,
                        eventTickets = if (cloudEcoNewer) ce.eventTickets else le.eventTickets,
                        gachaTickets = if (cloudEcoNewer) ce.gachaTickets else le.gachaTickets,
                        gachaNamePityMythic = if (cloudEcoNewer) ce.gachaNamePityMythic else le.gachaNamePityMythic,
                        gachaNamePityLegend = if (cloudEcoNewer) ce.gachaNamePityLegend else le.gachaNamePityLegend,
                        gachaNameTotalPulls = maxOf(le.gachaNameTotalPulls, ce.gachaNameTotalPulls),
                        eventGamesPlayed = maxOf(le.eventGamesPlayed, ce.eventGamesPlayed),
                        eventBestScore = maxOf(le.eventBestScore, ce.eventBestScore),
                        updatedAtMs = maxOf(le.updatedAtMs, ce.updatedAtMs),
                    ),
                    audioLab = lp.audioLab,
                ),
                listenEvents = mergedEvents,
                lyricsOffsets = mergedOffsets,
                savedRecapTickets = mergedTickets,
            )
        }

        fun encodeEconomyJson(eco: ProfileEconomy): JSONObject = JSONObject()
            .put("gems", eco.gems)
            .put("ownedFrames", JSONArray(eco.ownedFrames.toList()))
            .put("ownedNameEffects", JSONArray(eco.ownedNameEffects.toList()))
            .put("ownedNameFonts", JSONArray(eco.ownedNameFonts.toList()))
            .put("ownedCardEffects", JSONArray(eco.ownedCardEffects.toList()))
            .put("ownedBanners", JSONArray(eco.ownedBanners.toList()))
            .put("claimedTitleIds", JSONArray(eco.claimedTitleIds.toList()))
            .put("notifiedTitleIds", JSONArray(eco.notifiedTitleIds.toList()))
            .put("claimedQuestKeys", JSONArray(eco.claimedQuestKeys.toList()))
            .put("dailyDateKey", eco.dailyDateKey)
            .put("dailyLikes", eco.dailyLikes)
            .put("dailyProfileLikes", eco.dailyProfileLikes)
            .put("dailyMusicChats", eco.dailyMusicChats)
            .put("weeklyKey", eco.weeklyKey)
            .put("weeklyLikes", eco.weeklyLikes)
            .put("weeklyProfileLikes", eco.weeklyProfileLikes)
            .put("weeklyMusicChats", eco.weeklyMusicChats)
            .put("likedProfileIds", JSONArray(eco.likedProfileIds.toList()))
            .put("totalMusicChatsSent", eco.totalMusicChatsSent)
            .put("communityUploadCount", eco.communityUploadCount)
            .put("snowballs", eco.snowballs)
            .put("eventTickets", eco.eventTickets)
            .put("gachaTickets", eco.gachaTickets)
            .put("gachaNamePityMythic", eco.gachaNamePityMythic)
            .put("gachaNamePityLegend", eco.gachaNamePityLegend)
            .put("gachaNameTotalPulls", eco.gachaNameTotalPulls)
            .put("eventGamesPlayed", eco.eventGamesPlayed)
            .put("eventBestScore", eco.eventBestScore)
            .put("updatedAtMs", eco.updatedAtMs)

        fun decodeEconomyJson(ecoObj: JSONObject?): ProfileEconomy {
            if (ecoObj == null) return ProfileEconomy()
            return ProfileEconomy(
                gems = ecoObj.optInt("gems", 0).coerceAtLeast(0),
                ownedFrames = decodeStringsStatic(ecoObj.optJSONArray("ownedFrames")).toSet(),
                ownedNameEffects = decodeStringsStatic(ecoObj.optJSONArray("ownedNameEffects")).toSet(),
                ownedNameFonts = decodeStringsStatic(ecoObj.optJSONArray("ownedNameFonts")).toSet(),
                ownedCardEffects = decodeStringsStatic(ecoObj.optJSONArray("ownedCardEffects")).toSet(),
                ownedBanners = decodeStringsStatic(ecoObj.optJSONArray("ownedBanners")).toSet(),
                claimedTitleIds = decodeStringsStatic(ecoObj.optJSONArray("claimedTitleIds")).toSet(),
                notifiedTitleIds = decodeStringsStatic(ecoObj.optJSONArray("notifiedTitleIds")).toSet(),
                claimedQuestKeys = decodeStringsStatic(ecoObj.optJSONArray("claimedQuestKeys")).toSet(),
                dailyDateKey = ecoObj.optString("dailyDateKey"),
                dailyLikes = ecoObj.optInt("dailyLikes", 0).coerceAtLeast(0),
                dailyProfileLikes = ecoObj.optInt("dailyProfileLikes", 0).coerceAtLeast(0),
                dailyMusicChats = ecoObj.optInt("dailyMusicChats", 0).coerceAtLeast(0),
                weeklyKey = ecoObj.optString("weeklyKey"),
                weeklyLikes = ecoObj.optInt("weeklyLikes", 0).coerceAtLeast(0),
                weeklyProfileLikes = ecoObj.optInt("weeklyProfileLikes", 0).coerceAtLeast(0),
                weeklyMusicChats = ecoObj.optInt("weeklyMusicChats", 0).coerceAtLeast(0),
                likedProfileIds = decodeStringsStatic(ecoObj.optJSONArray("likedProfileIds")).toSet(),
                totalMusicChatsSent = ecoObj.optInt("totalMusicChatsSent", 0).coerceAtLeast(0),
                communityUploadCount = ecoObj.optInt("communityUploadCount", 0).coerceAtLeast(0),
                snowballs = ecoObj.optInt("snowballs", 0).coerceAtLeast(0),
                eventTickets = ecoObj.optInt("eventTickets", 2).coerceAtLeast(0),
                gachaTickets = ecoObj.optInt("gachaTickets", 1).coerceAtLeast(0),
                gachaNamePityMythic = ecoObj.optInt("gachaNamePityMythic", 0).coerceAtLeast(0),
                gachaNamePityLegend = ecoObj.optInt("gachaNamePityLegend", 0).coerceAtLeast(0),
                gachaNameTotalPulls = ecoObj.optInt("gachaNameTotalPulls", 0).coerceAtLeast(0),
                eventGamesPlayed = ecoObj.optInt("eventGamesPlayed", 0).coerceAtLeast(0),
                eventBestScore = ecoObj.optInt("eventBestScore", 0).coerceAtLeast(0),
                updatedAtMs = ecoObj.optLong("updatedAtMs", 0L).coerceAtLeast(0L),
            )
        }

        /** Gộp danh sách phát từ máy & đám mây: ưu tiên bản cục bộ khi trùng ID và giữ nguyên toàn bộ playlist đã tạo. */
        internal fun mergePlaylists(local: List<UserPlaylist>, cloud: List<UserPlaylist>): List<UserPlaylist> {
            val map = LinkedHashMap<String, UserPlaylist>()
            local.forEach { map[it.id] = it }
            cloud.forEach { cp ->
                if (cp.id !in map) map[cp.id] = cp
            }
            return map.values.toList()
        }

        /** Pure helper: gỡ đúng 1 bài ra khỏi playlist chỉ định mà giữ nguyên danh sách disliked/liked. */
        internal fun removeTrackFromPlaylistSnapshot(
            snapshot: LibrarySnapshot,
            playlistId: String,
            trackId: String,
        ): LibrarySnapshot {
            val next = snapshot.playlists.map { pl ->
                if (pl.id == playlistId) pl.copy(tracks = pl.tracks.filterNot { it.id == trackId }) else pl
            }
            return snapshot.copy(playlists = next)
        }

        /** Pure helper: di chuyển vị trí 1 bài trong playlist (từ fromIndex sang toIndex). */
        internal fun moveTrackInPlaylistSnapshot(
            snapshot: LibrarySnapshot,
            playlistId: String,
            fromIndex: Int,
            toIndex: Int,
        ): LibrarySnapshot {
            var changed = false
            val next = snapshot.playlists.map { pl ->
                if (pl.id != playlistId || fromIndex !in pl.tracks.indices || toIndex !in pl.tracks.indices || fromIndex == toIndex) {
                    pl
                } else {
                    changed = true
                    val list = pl.tracks.toMutableList()
                    val moved = list.removeAt(fromIndex)
                    list.add(toIndex, moved)
                    pl.copy(tracks = list)
                }
            }
            return if (changed) snapshot.copy(playlists = next) else snapshot
        }

        /** Pure helper: bỏ 1 bài không yêu thích khỏi tuyển tập YT/Spotify (sourceUrl == null sẽ bỏ ở mọi tuyển tập chứa bài đó). */
        internal fun removeTrackFromCollectionSnapshot(
            snapshot: LibrarySnapshot,
            sourceUrl: String?,
            trackId: String,
        ): LibrarySnapshot {
            val targetKey = sourceUrl?.trim()?.lowercase()
            val next = snapshot.linkedCollections.map { col ->
                if (targetKey == null || col.sourceUrl.trim().lowercase() == targetKey) {
                    col.copy(tracks = col.tracks.filterNot { it.id == trackId })
                } else col
            }
            return snapshot.copy(linkedCollections = next)
        }

        fun generateGuestName(): String =
            "user" + String.format(java.util.Locale.US, "%08d", java.security.SecureRandom().nextInt(100_000_000))

        fun encodeSnapshot(snapshot: LibrarySnapshot): JSONObject {
            val avatarToStore = snapshot.profile.avatarPath
            val lab = snapshot.profile.audioLab
            val labJson = JSONObject()
                .put("enabled", lab.enabled)
                .put("preset", lab.preset)
                .put("bassBoost", lab.bassBoost)
                .put("virtualizer", lab.virtualizer)
                .put("bandLevels", JSONArray(lab.bandLevels))
                .put("playbackSpeed", lab.playbackSpeed.toDouble())

            val ecoJson = encodeEconomyJson(snapshot.profile.economy)

            val profJson = JSONObject()
                .put("name", snapshot.profile.name)
                .put("avatarPath", avatarToStore)
                .put("selectedGenres", JSONArray(snapshot.profile.selectedGenres))
                .put("onboardingDone", snapshot.profile.onboardingDone)
                .put("uiStyle", snapshot.profile.uiStyle.name)
                .put("navBarStyle", snapshot.profile.navBarStyle.name)
                .put("joinedAtMs", snapshot.profile.joinedAtMs)
                .put("language", snapshot.profile.language.name)
                .put("lowSpecMode", snapshot.profile.lowSpecMode)
                .put("clockStyle", snapshot.profile.clockStyle.name)
                .put("linkedPlatforms", JSONArray(snapshot.profile.linkedPlatforms))
                .put("lyricsOffsetMs", snapshot.profile.lyricsOffsetMs)
                .put("vinylMode", snapshot.profile.vinylMode)
                .put("notifArtStyle", snapshot.profile.notifArtStyle.name)
                .put("dynamicIslandEnabled", snapshot.profile.dynamicIslandEnabled)
                .put("landscapeStyle", snapshot.profile.landscapeStyle.name)
                .put("landscapeLyricsOnLeft", snapshot.profile.landscapeLyricsOnLeft)
                .put("lyricsStyle", snapshot.profile.lyricsStyle.name)
                .put("lyricsColorHex", snapshot.profile.lyricsColorHex)
                .put("smoothEndFade", snapshot.profile.smoothEndFade)
                .put("crossfadeSec", snapshot.profile.crossfadeSec)
                .put("normalizeVolume", snapshot.profile.normalizeVolume)
                .put("streamMode", snapshot.profile.streamMode.name)
                .put("searchScope", snapshot.profile.searchScope.name)
                .put("profileCardColorHex", snapshot.profile.profileCardColorHex)
                .put("avatarFrame", snapshot.profile.avatarFrame.name)
                .put("nameEffect", snapshot.profile.nameEffect.name)
                .put("nameFont", snapshot.profile.nameFont.name)
                .put("profileCardEffect", snapshot.profile.profileCardEffect.name)
                .put("profileBanner", snapshot.profile.profileBanner)
                .put("selectedTitleId", snapshot.profile.selectedTitleId ?: JSONObject.NULL)
                .put("profileUpdatedAtMs", snapshot.profile.profileUpdatedAtMs)
                .put("nameUpdatedAtMs", snapshot.profile.nameUpdatedAtMs)
                .put("economy", ecoJson)
                .put("audioLab", labJson)

            val playlistsArr = JSONArray().apply {
                snapshot.playlists.forEach { pl ->
                    put(
                        JSONObject()
                            .put("id", pl.id)
                            .put("name", pl.name)
                            .put("tracks", encodeTracksStatic(pl.tracks))
                    )
                }
            }

            val linkedArr = JSONArray().apply {
                snapshot.linkedCollections.forEach { col ->
                    put(
                        JSONObject()
                            .put("platform", col.platform)
                            .put("title", col.title)
                            .put("sourceUrl", col.sourceUrl)
                            .put("tracks", encodeTracksStatic(col.tracks))
                    )
                }
            }

            val offsetsObj = JSONObject().apply {
                snapshot.lyricsOffsets.forEach { (k, v) -> if (k.isNotBlank() && v != 0L) put(k, v) }
            }

            val ticketsArr = JSONArray().apply {
                snapshot.savedRecapTickets.take(24).forEach { tk ->
                    put(
                        JSONObject()
                            .put("id", tk.id)
                            .put("editionYear", tk.editionYear)
                            .put("periodLabel", tk.periodLabel)
                            .put("userName", tk.userName)
                            .put("totalSeconds", tk.totalSeconds)
                            .put("totalPlays", tk.totalPlays)
                            .put("activeDays", tk.activeDays)
                            .put("longestStreakDays", tk.longestStreakDays)
                            .put("peakHour", tk.peakHour)
                            .put("personaTitle", tk.personaTitle)
                            .put("topTracks", JSONArray(tk.topTracks))
                            .put("topArtists", JSONArray(tk.topArtists))
                            .put("artistRankLabel", tk.artistRankLabel)
                            .put("savedAtMs", tk.savedAtMs),
                    )
                }
            }

            return JSONObject()
                .put("liked", encodeTracksStatic(snapshot.liked))
                .put("disliked", encodeTracksStatic(snapshot.disliked))
                .put("recent", encodeTracksStatic(snapshot.recent))
                .put("playlists", playlistsArr)
                .put("linkedCollections", linkedArr)
                .put("searchHistory", JSONArray(snapshot.searchHistory))
                .put("profile", profJson)
                .put("listenEvents", encodeEventsStatic(snapshot.listenEvents))
                .put("lyricsOffsets", offsetsObj)
                .put("savedRecapTickets", ticketsArr)
        }

        fun decodeSnapshot(root: JSONObject): LibrarySnapshot {
            val profObj = root.optJSONObject("profile")
            val profile = if (profObj != null) {
                val style = runCatching { UiStyle.valueOf(profObj.optString("uiStyle")) }.getOrDefault(UiStyle.DEFAULT)
                val navBarStyle = runCatching { NavBarStyle.valueOf(profObj.optString("navBarStyle")) }.getOrDefault(NavBarStyle.LIQUID_3_1)
                val lang = runCatching { AppLanguage.valueOf(profObj.optString("language")) }.getOrDefault(AppLanguage.VI)
                val clock = runCatching { ClockStyle.valueOf(profObj.optString("clockStyle")) }.getOrDefault(ClockStyle.DIGITAL)
                val notifStyle = runCatching { NotifArtStyle.valueOf(profObj.optString("notifArtStyle")) }.getOrDefault(NotifArtStyle.NORMAL)
                val landStyle = runCatching { LandscapePlayerStyle.valueOf(profObj.optString("landscapeStyle")) }.getOrDefault(LandscapePlayerStyle.STANDARD)
                val lyricsStyle = runCatching { LyricsStyle.valueOf(profObj.optString("lyricsStyle")) }.getOrDefault(LyricsStyle.CLASSIC)
                val streamMode = runCatching { StreamSourceMode.valueOf(profObj.optString("streamMode")) }.getOrDefault(StreamSourceMode.AUTO_FASTEST)
                val searchScope = runCatching { SearchScope.valueOf(profObj.optString("searchScope")) }.getOrDefault(SearchScope.ALL)
                val avatarFrame = runCatching { AvatarFrame.valueOf(profObj.optString("avatarFrame")) }.getOrDefault(AvatarFrame.NONE).let { if (it.isExperimental) AvatarFrame.NONE else it }
                val nameEffect = runCatching { NameEffect.valueOf(profObj.optString("nameEffect")) }.getOrDefault(NameEffect.DEFAULT)
                val nameFont = runCatching { NameFont.valueOf(profObj.optString("nameFont")) }.getOrDefault(NameFont.DEFAULT)
                val cardEffect = runCatching { ProfileCardEffect.valueOf(profObj.optString("profileCardEffect")) }.getOrDefault(ProfileCardEffect.NONE)
                val selectedTitleId = profObj.optString("selectedTitleId").takeIf { it.isNotBlank() && it != "null" }
                    ?: if (profObj.has("selectedTitleId")) null else ProfileTitle.NEWBIE.id
                val labObj = profObj.optJSONObject("audioLab")
                val lab = if (labObj != null) {
                    val bandsArr = labObj.optJSONArray("bandLevels")
                    val bands = if (bandsArr != null && bandsArr.length() == 5) {
                        (0 until 5).map { bandsArr.optInt(it, 0).coerceIn(-12, 12) }
                    } else listOf(0, 0, 0, 0, 0)
                    AudioLabSettings(
                        enabled = labObj.optBoolean("enabled", false),
                        preset = labObj.optString("preset").ifBlank { "Phẳng" },
                        bassBoost = labObj.optInt("bassBoost", 0).coerceIn(0, 100),
                        virtualizer = labObj.optInt("virtualizer", 0).coerceIn(0, 100),
                        bandLevels = bands,
                        playbackSpeed = labObj.optDouble("playbackSpeed", 1.0).toFloat().coerceIn(0.5f, 2.0f),
                    )
                } else AudioLabSettings()
                val eco = decodeEconomyJson(profObj.optJSONObject("economy"))
                UserProfile(
                    name = profObj.optString("name").ifBlank { "Cal" },
                    avatarPath = profObj.optString("avatarPath").takeIf { it.isNotBlank() && it != "null" },
                    selectedGenres = decodeStringsStatic(profObj.optJSONArray("selectedGenres")),
                    onboardingDone = profObj.optBoolean("onboardingDone", false),
                    uiStyle = style,
                    navBarStyle = navBarStyle,
                    joinedAtMs = profObj.optLong("joinedAtMs", 0L),
                    language = lang,
                    lowSpecMode = profObj.optBoolean("lowSpecMode", false),
                    clockStyle = clock,
                    linkedPlatforms = decodeStringsStatic(profObj.optJSONArray("linkedPlatforms")),
                    lyricsOffsetMs = profObj.optLong("lyricsOffsetMs", 0L),
                    vinylMode = profObj.optBoolean("vinylMode", false),
                    notifArtStyle = notifStyle,
                    dynamicIslandEnabled = profObj.optBoolean("dynamicIslandEnabled", true),
                    landscapeStyle = landStyle,
                    landscapeLyricsOnLeft = profObj.optBoolean("landscapeLyricsOnLeft", false),
                    lyricsStyle = lyricsStyle,
                    lyricsColorHex = profObj.optLong("lyricsColorHex", 0xFFFFFFFFL).let { if (it == 0L) 0xFFFFFFFFL else (it or 0xFF000000L) },
                    smoothEndFade = profObj.optBoolean("smoothEndFade", true),
                    crossfadeSec = if (profObj.has("crossfadeSec")) {
                        profObj.optInt("crossfadeSec", 5).coerceIn(0, 12)
                    } else {
                        if (profObj.optBoolean("smoothEndFade", true)) 5 else 0
                    },
                    normalizeVolume = profObj.optBoolean("normalizeVolume", true),
                    streamMode = streamMode,
                    searchScope = searchScope,
                    profileCardColorHex = profObj.optLong("profileCardColorHex", 0xFF142E27),
                    avatarFrame = avatarFrame,
                    nameEffect = nameEffect,
                    nameFont = nameFont,
                    profileCardEffect = cardEffect,
                    profileBanner = profObj.optString("profileBanner").ifBlank { "BANNER_DEFAULT" },
                    selectedTitleId = selectedTitleId,
                    profileUpdatedAtMs = profObj.optLong("profileUpdatedAtMs", 0L).coerceAtLeast(0L),
                    nameUpdatedAtMs = profObj.optLong("nameUpdatedAtMs", 0L).coerceAtLeast(0L),
                    economy = eco,
                    audioLab = lab,
                )
            } else UserProfile()
            val playlists = mutableListOf<UserPlaylist>()
            val plArr = root.optJSONArray("playlists")
            if (plArr != null) {
                for (i in 0 until plArr.length()) {
                    val o = plArr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val name = o.optString("name")
                    if (id.isNotBlank() && name.isNotBlank()) {
                        playlists.add(UserPlaylist(id = id, name = name, tracks = decodeTracksStatic(o.optJSONArray("tracks"))))
                    }
                }
            }
            val linkedCols = mutableListOf<LinkedCollection>()
            val lcArr = root.optJSONArray("linkedCollections")
            if (lcArr != null) {
                for (i in 0 until lcArr.length()) {
                    val o = lcArr.optJSONObject(i) ?: continue
                    val plat = o.optString("platform")
                    val title = o.optString("title")
                    val srcUrl = o.optString("sourceUrl")
                    if (plat.isNotBlank()) {
                        linkedCols.add(LinkedCollection(plat, title, srcUrl, decodeTracksStatic(o.optJSONArray("tracks"))))
                    }
                }
            }
            val decodedOffsets = LinkedHashMap<String, Long>()
            val offObj = root.optJSONObject("lyricsOffsets")
            if (offObj != null) {
                val keys = offObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = offObj.optLong(k, 0L).coerceIn(-15_000L, 15_000L)
                    if (k.isNotBlank() && v != 0L) decodedOffsets[k] = v
                }
            }
            val decodedTickets = mutableListOf<SavedRecapTicket>()
            val tkArr = root.optJSONArray("savedRecapTickets")
            if (tkArr != null) {
                for (i in 0 until tkArr.length()) {
                    val o = tkArr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    decodedTickets.add(
                        SavedRecapTicket(
                            id = id,
                            editionYear = o.optString("editionYear").ifBlank { "2026" },
                            periodLabel = o.optString("periodLabel").ifBlank { "Năm 2026" },
                            userName = o.optString("userName").ifBlank { "Tecymisut" },
                            totalSeconds = o.optInt("totalSeconds", 0).coerceAtLeast(0),
                            totalPlays = o.optInt("totalPlays", 0).coerceAtLeast(0),
                            activeDays = o.optInt("activeDays", 0).coerceAtLeast(0),
                            longestStreakDays = o.optInt("longestStreakDays", 0).coerceAtLeast(0),
                            peakHour = o.optInt("peakHour", -1),
                            personaTitle = o.optString("personaTitle"),
                            topTracks = decodeStringsStatic(o.optJSONArray("topTracks")),
                            topArtists = decodeStringsStatic(o.optJSONArray("topArtists")),
                            artistRankLabel = o.optString("artistRankLabel"),
                            savedAtMs = o.optLong("savedAtMs", 0L).coerceAtLeast(0L),
                        ),
                    )
                }
            }
            return LibrarySnapshot(
                liked = decodeTracksStatic(root.optJSONArray("liked")),
                disliked = decodeTracksStatic(root.optJSONArray("disliked")),
                recent = decodeTracksStatic(root.optJSONArray("recent")),
                playlists = playlists,
                linkedCollections = linkedCols,
                searchHistory = decodeStringsStatic(root.optJSONArray("searchHistory")),
                profile = profile,
                listenEvents = decodeEventsStatic(root.optJSONArray("listenEvents")),
                lyricsOffsets = decodedOffsets,
                savedRecapTickets = decodedTickets.sortedByDescending { it.savedAtMs }.take(24),
            )
        }

        /**
         * Đọc bản sao lưu trên Supabase (bảng library_backups):
         * - Hỗ trợ cả định dạng mới ("native") của Tecymisut Native
         * - Lẫn định dạng cũ (tracks/liked/history) từ Tecymisut React Native (zyx) để tự khôi phục không mất bài thích!
         */
        fun parseCloudBackup(root: JSONObject): LibrarySnapshot {
            val nativeSnap = root.optJSONObject("native")?.let(::decodeSnapshot) ?: LibrarySnapshot()

            // Khôi phục thêm từ bản sao zyx cũ nếu có
            val trackMap = HashMap<String, Track>()
            val zyxTracks = root.optJSONArray("tracks")
            if (zyxTracks != null) {
                for (i in 0 until zyxTracks.length()) {
                    val row = zyxTracks.optJSONArray(i) ?: continue
                    val id = row.optString(0)
                    if (id.isBlank()) continue
                    val title = row.optString(1)
                    val artist = row.optString(2)
                    val dur = row.optInt(4, 0)
                    val thumb = row.optString(5).takeIf { it.isNotBlank() && it != "null" }
                    trackMap[id] = Track(id = id, title = title, artist = artist, durationSec = dur, thumbUrl = thumb)
                }
            }

            val legacyLiked = mutableListOf<Track>()
            val zyxLiked = root.optJSONArray("liked")
            if (zyxLiked != null) {
                for (i in 0 until zyxLiked.length()) {
                    val row = zyxLiked.optJSONArray(i) ?: continue
                    val id = row.optString(0)
                    trackMap[id]?.let { legacyLiked.add(it) }
                }
            }

            val legacyEvents = mutableListOf<ListenEvent>()
            val zyxHistory = root.optJSONArray("history")
            if (zyxHistory != null) {
                for (i in 0 until zyxHistory.length()) {
                    val row = zyxHistory.optJSONArray(i) ?: continue
                    val id = row.optString(0)
                    val at = row.optLong(1, 0L)
                    val t = trackMap[id] ?: continue
                    val rawSecs = if (row.length() > 6 && !row.isNull(6)) row.optInt(6, 0) else t.durationSec.coerceAtLeast(180)
                    val secs = rawSecs.coerceIn(0, 3600)
                    val isDone = t.durationSec <= 0 || secs >= (t.durationSec * 0.85).toInt()
                    legacyEvents.add(
                        ListenEvent(
                            trackId = t.id,
                            title = t.title,
                            artist = t.artist,
                            thumbUrl = t.thumbUrl,
                            timestampMs = at,
                            listenedSec = secs,
                            completed = isDone,
                        )
                    )
                }
            }

            return nativeSnap.copy(
                liked = (nativeSnap.liked + legacyLiked).distinctBy { it.id },
                listenEvents = (nativeSnap.listenEvents + legacyEvents)
                    .distinctBy { "${it.trackId}:${it.timestampMs}" }
                    .sortedByDescending { it.timestampMs }
                    .take(5000),
            )
        }

        private fun encodeTracksStatic(list: List<Track>): JSONArray = JSONArray().apply {
            list.forEach { t ->
                put(
                    JSONObject()
                        .put("id", t.id)
                        .put("title", t.title)
                        .put("artist", t.artist)
                        .put("durationSec", t.durationSec)
                        .put("thumbUrl", t.thumbUrl)
                        .put("source", t.source.name)
                        .put("localUri", t.localUri)
                )
            }
        }

        private fun decodeTracksStatic(arr: JSONArray?): List<Track> {
            if (arr == null) return emptyList()
            val out = mutableListOf<Track>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id")
                if (id.isBlank()) continue
                val src = runCatching { TrackSource.valueOf(o.optString("source")) }.getOrDefault(TrackSource.YOUTUBE)
                out.add(
                    Track(
                        id = id,
                        title = o.optString("title"),
                        artist = o.optString("artist"),
                        durationSec = o.optInt("durationSec", 0),
                        thumbUrl = o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                        source = src,
                        localUri = o.optString("localUri").takeIf { it.isNotBlank() && it != "null" },
                    )
                )
            }
            return out
        }

        private fun encodeEventsStatic(list: List<ListenEvent>): JSONArray = JSONArray().apply {
            list.forEach { e ->
                put(
                    JSONObject()
                        .put("trackId", e.trackId)
                        .put("title", e.title)
                        .put("artist", e.artist)
                        .put("thumbUrl", e.thumbUrl)
                        .put("timestampMs", e.timestampMs)
                        .put("listenedSec", e.listenedSec)
                        .put("completed", e.completed)
                )
            }
        }

        private fun decodeEventsStatic(arr: JSONArray?): List<ListenEvent> {
            if (arr == null) return emptyList()
            val out = mutableListOf<ListenEvent>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("trackId")
                if (id.isBlank()) continue
                out.add(
                    ListenEvent(
                        trackId = id,
                        title = o.optString("title"),
                        artist = o.optString("artist"),
                        thumbUrl = o.optString("thumbUrl").takeIf { it.isNotBlank() && it != "null" },
                        timestampMs = o.optLong("timestampMs", 0L),
                        listenedSec = o.optInt("listenedSec", 0),
                        completed = o.optBoolean("completed", true),
                    )
                )
            }
            return out
        }

        private fun decodeStringsStatic(arr: JSONArray?): List<String> {
            if (arr == null) return emptyList()
            return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        }

        /** Danh sách các tháng có lịch sử nghe (luôn gồm tháng hiện tại), sắp xếp mới nhất trước. */
        fun availableRecapMonths(events: List<ListenEvent>, nowMs: Long = System.currentTimeMillis()): List<RecapMonthKey> {
            val nowCal = Calendar.getInstance().apply { timeInMillis = nowMs }
            val set = LinkedHashSet<RecapMonthKey>()
            set.add(RecapMonthKey(nowCal.get(Calendar.YEAR), nowCal.get(Calendar.MONTH) + 1))
            events.forEach { e ->
                if (e.timestampMs > 0L) {
                    val c = Calendar.getInstance().apply { timeInMillis = e.timestampMs }
                    set.add(RecapMonthKey(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1))
                }
            }
            return set.sortedWith(compareByDescending<RecapMonthKey> { it.year }.thenByDescending { it.month })
        }

        /**
         * Chọn mốc mặc định thông minh khi mở Recap:
         * - Nếu tháng hiện tại chưa có dữ liệu (ví dụ vừa sang 01/01/2027) mà năm trước (2026) có lịch sử nghe,
         *   tự mở thẳng Recap Năm 2026 thay vì màn trống 0s.
         * - Nếu tháng hiện tại có dữ liệu, vẫn ưu tiên năm có dữ liệu gần nhất nếu đang ở đầu tháng 1 (< 3 bài) hoặc mở tháng hiện tại.
         */
        fun resolveDefaultRecapSelection(
            events: List<ListenEvent>,
            nowMs: Long = System.currentTimeMillis(),
        ): Pair<RecapPeriod, Int> {
            val nowCal = Calendar.getInstance().apply { timeInMillis = nowMs }
            val curYear = nowCal.get(Calendar.YEAR)
            val curMonth = nowCal.get(Calendar.MONTH)
            val hasCurMonth = events.any { e ->
                if (e.timestampMs <= 0L) return@any false
                val c = Calendar.getInstance().apply { timeInMillis = e.timestampMs }
                c.get(Calendar.YEAR) == curYear && c.get(Calendar.MONTH) == curMonth && (e.listenedSec > 0 || e.completed)
            }
            val prevYear = curYear - 1
            val hasPrevYear = events.any { e ->
                if (e.timestampMs <= 0L) return@any false
                val c = Calendar.getInstance().apply { timeInMillis = e.timestampMs }
                c.get(Calendar.YEAR) == prevYear && (e.listenedSec > 0 || e.completed)
            }
            // Đầu năm mới (Tháng 1) ưu tiên mở thẳng Tập San Năm trước (2026) nếu có dữ liệu
            if (curMonth == Calendar.JANUARY && hasPrevYear) {
                return RecapPeriod.YEAR to prevYear
            }
            if (!hasCurMonth && hasPrevYear) {
                return RecapPeriod.YEAR to prevYear
            }
            val years = availableRecapYears(events, nowMs)
            val bestYear = years.firstOrNull { yr ->
                events.any { e ->
                    if (e.timestampMs <= 0L) return@any false
                    val c = Calendar.getInstance().apply { timeInMillis = e.timestampMs }
                    c.get(Calendar.YEAR) == yr && (e.listenedSec > 0 || e.completed)
                }
            } ?: curYear
            return if (!hasCurMonth && events.isNotEmpty()) RecapPeriod.YEAR to bestYear else RecapPeriod.MONTH to curYear
        }

        /** Danh sách các năm có lịch sử nghe (luôn gồm năm hiện tại), sắp xếp mới nhất trước. */
        fun availableRecapYears(events: List<ListenEvent>, nowMs: Long = System.currentTimeMillis()): List<Int> {
            val nowCal = Calendar.getInstance().apply { timeInMillis = nowMs }
            val set = LinkedHashSet<Int>()
            set.add(nowCal.get(Calendar.YEAR))
            events.forEach { e ->
                if (e.timestampMs > 0L) {
                    val c = Calendar.getInstance().apply { timeInMillis = e.timestampMs }
                    set.add(c.get(Calendar.YEAR))
                }
            }
            return set.sortedDescending()
        }

        fun buildRecap(
            events: List<ListenEvent>,
            period: RecapPeriod,
            nowMs: Long = System.currentTimeMillis(),
            targetYear: Int? = null,
            targetMonth: Int? = null, // 1..12
        ): RecapSummary {
            val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
            val year = targetYear ?: cal.get(Calendar.YEAR)
            val monthZeroBased = ((targetMonth ?: (cal.get(Calendar.MONTH) + 1)) - 1).coerceIn(0, 11)

            val periodLabel = when (period) {
                RecapPeriod.MONTH -> "Tháng ${monthZeroBased + 1}/$year"
                RecapPeriod.YEAR -> "Năm $year"
                RecapPeriod.ALL -> "Tất cả thời gian"
            }

            val filtered = when (period) {
                RecapPeriod.ALL -> events
                RecapPeriod.YEAR -> events.filter {
                    val c = Calendar.getInstance().apply { timeInMillis = it.timestampMs }
                    c.get(Calendar.YEAR) == year
                }
                RecapPeriod.MONTH -> events.filter {
                    val c = Calendar.getInstance().apply { timeInMillis = it.timestampMs }
                    c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == monthZeroBased
                }
            }

            val completedEvents = filtered.filter { it.completed }
            val byTrack = filtered.groupBy { it.trackId }.map { (id, list) ->
                val sample = list.first()
                TrackStat(
                    trackId = id,
                    title = sample.title,
                    artist = sample.artist,
                    thumbUrl = sample.thumbUrl,
                    playCount = list.count { it.completed },
                    totalSec = list.sumOf { it.listenedSec },
                )
            }
                .filter { it.playCount > 0 }
                .sortedWith(compareByDescending<TrackStat> { it.totalSec }.thenByDescending { it.playCount })

            val byArtist = filtered
                .groupBy { it.artist.split(",").firstOrNull()?.trim().orEmpty().ifBlank { "Không rõ" } }
                .map { (artist, list) ->
                    ArtistStat(
                        artist = artist,
                        playCount = list.count { it.completed },
                        totalSec = list.sumOf { it.listenedSec },
                        thumbUrl = list.firstOrNull { !it.thumbUrl.isNullOrBlank() }?.thumbUrl,
                    )
                }
                .filter { it.playCount > 0 }
                .sortedWith(compareByDescending<ArtistStat> { it.totalSec }.thenByDescending { it.playCount })

            val totalSeconds = filtered.sumOf { it.listenedSec }
            val hourBuckets = IntArray(24)
            val todBuckets = IntArray(4) // 0: Sáng 5-11, 1: Chiều 12-17, 2: Tối 18-21, 3: Đêm 22-4
            val monthBuckets = IntArray(12)
            val weekdayBuckets = IntArray(7) // 0=T2..6=CN
            val activeDayEpochDays = HashSet<Long>()

            filtered.forEach { e ->
                if (e.timestampMs <= 0L) return@forEach
                val c = Calendar.getInstance().apply { timeInMillis = e.timestampMs }
                val sec = e.listenedSec.coerceAtLeast(0)
                val hr = c.get(Calendar.HOUR_OF_DAY)
                hourBuckets[hr] += sec
                val todIdx = when (hr) {
                    in 5..11 -> 0
                    in 12..17 -> 1
                    in 18..21 -> 2
                    else -> 3
                }
                todBuckets[todIdx] += sec
                monthBuckets[c.get(Calendar.MONTH)] += sec
                val dow = c.get(Calendar.DAY_OF_WEEK) // Sunday=1, Monday=2..Saturday=7
                val monFirstIdx = if (dow == Calendar.SUNDAY) 6 else (dow - Calendar.MONDAY)
                weekdayBuckets[monFirstIdx] += sec
                // Quy đổi sang ngày liên tục (epoch day theo múi giờ cục bộ) để tính chuỗi ngày chính xác cả khi giao thừa
                val utcDay = (e.timestampMs + c.timeZone.getOffset(e.timestampMs)) / 86_400_000L
                activeDayEpochDays.add(utcDay)
            }

            val sortedDays = activeDayEpochDays.sorted()
            var longestStreak = if (sortedDays.isEmpty()) 0 else 1
            var curStreak = longestStreak
            for (i in 1 until sortedDays.size) {
                if (sortedDays[i] == sortedDays[i - 1] + 1L) {
                    curStreak++
                    if (curStreak > longestStreak) longestStreak = curStreak
                } else {
                    curStreak = 1
                }
            }

            val peakHour = if (totalSeconds > 0) hourBuckets.indices.maxByOrNull { hourBuckets[it] } ?: -1 else -1
            val topArtistSec = byArtist.firstOrNull()?.totalSec ?: 0
            val topArtistSharePct = if (totalSeconds > 0 && topArtistSec > 0) {
                ((topArtistSec * 100L) / totalSeconds).toInt().coerceIn(1, 100)
            } else 0

            val (breakdownLabels, breakdownSeconds) = when (period) {
                RecapPeriod.MONTH -> listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN") to weekdayBuckets.toList()
                RecapPeriod.YEAR, RecapPeriod.ALL -> (1..12).map { "T$it" } to monthBuckets.toList()
            }

            val (personaTitle, personaDesc) = computeListeningPersona(
                totalPlays = completedEvents.size,
                uniqueTracks = byTrack.size,
                topArtistName = byArtist.firstOrNull()?.artist,
                topArtistSharePct = topArtistSharePct,
                todBuckets = todBuckets,
            )

            return RecapSummary(
                totalSeconds = totalSeconds,
                totalPlays = completedEvents.size,
                uniqueTracks = byTrack.size,
                uniqueArtists = byArtist.size,
                topTracks = byTrack.take(10),
                topArtists = byArtist.take(8),
                periodLabel = periodLabel,
                activeDays = activeDayEpochDays.size,
                longestStreakDays = longestStreak,
                peakHour = peakHour,
                timeOfDaySeconds = todBuckets.toList(),
                breakdownLabels = breakdownLabels,
                breakdownSeconds = breakdownSeconds,
                personaTitle = personaTitle,
                personaDesc = personaDesc,
                topArtistSharePct = topArtistSharePct,
            )
        }

        private fun indexKnownTracks(snapshot: LibrarySnapshot): Map<String, Track> {
            val map = LinkedHashMap<String, Track>()
            snapshot.liked.forEach { map.putIfAbsent(it.id, it) }
            snapshot.playlists.forEach { pl -> pl.tracks.forEach { map.putIfAbsent(it.id, it) } }
            snapshot.linkedCollections.forEach { col -> col.tracks.forEach { map.putIfAbsent(it.id, it) } }
            snapshot.recent.forEach { map.putIfAbsent(it.id, it) }
            return map
        }

        fun buildRankedTrackStats(snapshot: LibrarySnapshot, limit: Int = 80): List<TrackStat> {
            val known = indexKnownTracks(snapshot)
            val playsByTrack = snapshot.listenEvents.groupingBy { it.trackId }.eachCount()
            val eventMetaByTrack = HashMap<String, ListenEvent>()
            snapshot.listenEvents.forEach { ev ->
                if (ev.title.isNotBlank()) eventMetaByTrack.putIfAbsent(ev.trackId, ev)
            }
            return snapshot.listenSecondsByTrack.entries
                .asSequence()
                .filter { it.value >= com.tecymisut.player.model.TrackMasteryTier.FIRST_TIER_SEC }
                .sortedByDescending { it.value }
                .mapNotNull { (tid, sec) ->
                    val tk = known[tid]
                    val ev = eventMetaByTrack[tid]
                    val title = tk?.title?.takeIf { it.isNotBlank() } ?: ev?.title?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val artist = tk?.artist?.takeIf { it.isNotBlank() } ?: ev?.artist.orEmpty()
                    val thumb = tk?.thumbUrl?.takeIf { it.isNotBlank() } ?: ev?.thumbUrl
                    TrackStat(
                        trackId = tid,
                        title = title,
                        artist = artist,
                        thumbUrl = thumb,
                        playCount = playsByTrack[tid] ?: 1,
                        totalSec = sec,
                    )
                }
                .take(limit.coerceAtLeast(1))
                .toList()
        }

        fun mergeRankedTrackStats(vararg lists: List<TrackStat>, limit: Int = 80): List<TrackStat> {
            val minSec = com.tecymisut.player.model.TrackMasteryTier.FIRST_TIER_SEC
            val merged = LinkedHashMap<String, TrackStat>()
            for (list in lists) {
                for (st in list) {
                    if (st.trackId.isBlank() || st.title.isBlank() || st.totalSec < minSec) continue
                    val prev = merged[st.trackId]
                    merged[st.trackId] = if (prev == null) st else TrackStat(
                        trackId = st.trackId,
                        title = prev.title.ifBlank { st.title },
                        artist = prev.artist.ifBlank { st.artist },
                        thumbUrl = prev.thumbUrl?.takeIf { it.isNotBlank() } ?: st.thumbUrl,
                        playCount = maxOf(prev.playCount, st.playCount),
                        totalSec = maxOf(prev.totalSec, st.totalSec),
                    )
                }
            }
            return merged.values
                .sortedByDescending { it.totalSec }
                .take(limit.coerceAtLeast(1))
        }

        private fun trackFromEvent(e: ListenEvent, known: Map<String, Track>): Track =
            known[e.trackId] ?: Track(
                id = e.trackId,
                title = e.title.ifBlank { "Không rõ tên bài" },
                artist = e.artist.ifBlank { "Không rõ nghệ sĩ" },
                thumbUrl = e.thumbUrl,
                source = if (e.trackId.startsWith("local:")) TrackSource.LOCAL else TrackSource.YOUTUBE,
            )

        /**
         * Dựng danh sách Lịch sử nghe đầy đủ (tối đa 300 bài):
         * kết hợp danh sách phát gần đây + tự khôi phục thêm các bài đã nghe trước đó từ toàn bộ listenEvents.
         */
        fun buildFullHistory(snapshot: LibrarySnapshot, limit: Int = MAX_RECENT_TRACKS): List<Track> {
            val disliked = snapshot.dislikedIds
            val known = indexKnownTracks(snapshot)
            val seen = HashSet<String>()
            val out = ArrayList<Track>(minOf(limit, 64))
            for (t in snapshot.recent) {
                if (out.size >= limit) break
                if (t.id !in disliked && seen.add(t.id)) out.add(t)
            }
            if (out.size < limit && snapshot.listenEvents.isNotEmpty()) {
                val sortedEvents = snapshot.listenEvents.sortedByDescending { it.timestampMs }
                for (e in sortedEvents) {
                    if (out.size >= limit) break
                    if (e.trackId.isNotBlank() && e.trackId !in disliked && seen.add(e.trackId)) {
                        out.add(trackFromEvent(e, known))
                    }
                }
            }
            return out
        }

        /**
         * Tuyển tập tự động kiểu YouTube Music Replay Mix (tối đa 50 bài):
         * tự động xếp hạng theo số lượt nghe hoàn chỉnh, tổng thời lượng nghe, độ gần đây (7/30 ngày) và bài yêu thích.
         */
        fun buildAutoTopMix(
            snapshot: LibrarySnapshot,
            limit: Int = AUTO_TOP_MIX_LIMIT,
            nowMs: Long = System.currentTimeMillis(),
        ): List<com.tecymisut.player.model.AutoMixEntry> {
            if (limit <= 0) return emptyList()
            val disliked = snapshot.dislikedIds
            val likedIds = snapshot.likedIds
            val known = indexKnownTracks(snapshot)

            class Acc(var sample: ListenEvent, var completed: Int = 0, var starts: Int = 0, var totalSec: Int = 0, var lastMs: Long = 0L)
            val byId = LinkedHashMap<String, Acc>()
            for (e in snapshot.listenEvents) {
                if (e.trackId.isBlank() || e.trackId in disliked) continue
                val acc = byId.getOrPut(e.trackId) { Acc(e) }
                if (e.completed) acc.completed += 1
                acc.starts += 1
                acc.totalSec += e.listenedSec.coerceAtLeast(0)
                if (e.timestampMs >= acc.lastMs) {
                    acc.lastMs = e.timestampMs
                    if (!e.thumbUrl.isNullOrBlank() || acc.sample.thumbUrl.isNullOrBlank()) {
                        acc.sample = e
                    }
                }
            }

            val dayMs = 86_400_000L
            class Scored(val track: Track, val playCount: Int, val totalSec: Int, val lastMs: Long, val score: Double)
            val ranked = byId.values.map { acc ->
                val ageMs = (nowMs - acc.lastMs).coerceAtLeast(0L)
                val recencyMult = when {
                    ageMs <= 7L * dayMs -> 1.25
                    ageMs <= 30L * dayMs -> 1.12
                    else -> 1.0
                }
                val likedBonus = if (acc.sample.trackId in likedIds) 30.0 else 0.0
                val base = acc.completed * 120.0 + (acc.totalSec / 15.0) + acc.starts * 15.0
                val score = base * recencyMult + likedBonus
                Scored(
                    track = trackFromEvent(acc.sample, known),
                    playCount = acc.completed,
                    totalSec = acc.totalSec,
                    lastMs = acc.lastMs,
                    score = score,
                )
            }.sortedWith(
                compareByDescending<Scored> { it.score }
                    .thenByDescending { it.playCount }
                    .thenByDescending { it.totalSec }
                    .thenByDescending { it.lastMs }
            )

            val out = ArrayList<com.tecymisut.player.model.AutoMixEntry>(limit)
            val seen = HashSet<String>()
            for (item in ranked) {
                if (out.size >= limit) break
                if (seen.add(item.track.id)) {
                    out.add(
                        com.tecymisut.player.model.AutoMixEntry(
                            track = item.track,
                            rank = out.size + 1,
                            playCount = item.playCount,
                            totalListenSec = item.totalSec,
                            score = item.score,
                        )
                    )
                }
            }
            // Nếu tài khoản mới nghe ít hơn 50 bài khác nhau -> tự bổ sung từ Phát gần đây & Yêu thích cho đầy đủ tuyển tập
            if (out.size < limit) {
                for (t in snapshot.recent + snapshot.liked) {
                    if (out.size >= limit) break
                    if (t.id !in disliked && seen.add(t.id)) {
                        out.add(
                            com.tecymisut.player.model.AutoMixEntry(
                                track = t,
                                rank = out.size + 1,
                                playCount = 0,
                                totalListenSec = 0,
                                score = 0.0,
                            )
                        )
                    }
                }
            }
            return out
        }

        /**
         * Tạo danh sách thẻ Radio / Mix kiểu Spotify (bìa pastel + 3 chân dung tròn lồng nhau)
         * từ lịch sử nghe, bài yêu thích và feed hiện có — hoàn toàn tức thì không tốn thêm request mạng.
         */
        fun buildRadioMixes(
            pool: List<Track>,
            autoTopMix: List<com.tecymisut.player.model.AutoMixEntry> = emptyList(),
            limit: Int = 7,
        ): List<com.tecymisut.player.model.RadioMixCardData> {
            val cleanPool = pool.distinctBy { it.id }.filter { it.title.isNotBlank() }
            if (cleanPool.isEmpty() || limit <= 0) return emptyList()

            fun primaryArtistOf(raw: String): String {
                val cut = raw.split(Regex("[,&×]|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bx\\b", RegexOption.IGNORE_CASE))
                    .firstOrNull()?.trim().orEmpty()
                return cut.ifBlank { raw.trim().ifBlank { "Tecymisut" } }
            }

            val palette = com.tecymisut.player.model.SPOTIFY_RADIO_PASTELS
            val result = ArrayList<com.tecymisut.player.model.RadioMixCardData>(limit)

            val byArtist = LinkedHashMap<String, MutableList<Track>>()
            for (t in cleanPool) {
                val key = primaryArtistOf(t.artist)
                if (key.equals("Unknown", true) || key.equals("Trên máy", true)) continue
                byArtist.getOrPut(key) { mutableListOf() }.add(t)
            }
            val rankedArtists = byArtist.entries
                .sortedWith(compareByDescending<Map.Entry<String, MutableList<Track>>> { it.value.size })
                .map { it.key to it.value.toList() }

            if (autoTopMix.size >= 3) {
                val topTracks = autoTopMix.map { it.track }
                val distinctThumbs = topTracks.mapNotNull { it.highResThumb(260) }.distinct()
                val topArtistNames = topTracks.map { primaryArtistOf(it.artist) }.distinct().take(5)
                result.add(
                    com.tecymisut.player.model.RadioMixCardData(
                        id = "radio_auto_top50",
                        title = "Top 50",
                        badge = "MIX",
                        subtitle = topArtistNames.joinToString(", "),
                        centerThumb = distinctThumbs.getOrNull(0),
                        leftThumb = distinctThumbs.getOrNull(1) ?: distinctThumbs.getOrNull(0),
                        rightThumb = distinctThumbs.getOrNull(2) ?: distinctThumbs.getOrNull(0),
                        pastelHex = palette[1],
                        tracks = topTracks,
                    )
                )
            }

            rankedArtists.forEachIndexed { idx, (artist, artistTracks) ->
                if (result.size >= limit) return@forEachIndexed
                val companions = rankedArtists.filter { it.first != artist }
                val comp1 = companions.getOrNull(idx % companions.size.coerceAtLeast(1))
                val comp2 = companions.getOrNull((idx + 1) % companions.size.coerceAtLeast(1))
                val companionNames = companions.drop(idx % companions.size.coerceAtLeast(1)).plus(companions)
                    .map { it.first }.distinct().take(4)
                val queue = buildList {
                    addAll(artistTracks)
                    for ((_, list) in companions) {
                        for (t in list.take(2)) {
                            if (size >= 25) break
                            if (none { it.id == t.id }) add(t)
                        }
                        if (size >= 25) break
                    }
                }
                val centerArt = artistTracks.firstOrNull { !it.thumbUrl.isNullOrBlank() }?.highResThumb(300)
                val leftArt = comp1?.second?.firstOrNull { !it.thumbUrl.isNullOrBlank() }?.highResThumb(240)
                    ?: artistTracks.getOrNull(1)?.highResThumb(240) ?: centerArt
                val rightArt = comp2?.second?.firstOrNull { !it.thumbUrl.isNullOrBlank() }?.highResThumb(240)
                    ?: artistTracks.getOrNull(2)?.highResThumb(240) ?: centerArt
                val colorIdx = if (result.isEmpty()) 0 else (result.size + 1) % palette.size
                result.add(
                    com.tecymisut.player.model.RadioMixCardData(
                        id = "radio_art_${artist.lowercase()}",
                        title = artist,
                        badge = "RADIO",
                        subtitle = (listOf(artist) + companionNames).distinct().take(5).joinToString(", "),
                        centerThumb = centerArt,
                        leftThumb = leftArt,
                        rightThumb = rightArt,
                        pastelHex = palette[colorIdx],
                        tracks = queue,
                    )
                )
            }
            return result
        }

        private fun computeListeningPersona(
            totalPlays: Int,
            uniqueTracks: Int,
            topArtistName: String?,
            topArtistSharePct: Int,
            todBuckets: IntArray,
        ): Pair<String, String> {
            val totalTod = todBuckets.sum()
            val nightShare = if (totalTod > 0) (todBuckets[3] * 100) / totalTod else 0
            val morningShare = if (totalTod > 0) (todBuckets[0] * 100) / totalTod else 0
            val repeatRatio = if (uniqueTracks > 0) totalPlays.toFloat() / uniqueTracks.toFloat() else 0f
            return when {
                topArtistSharePct >= 40 && !topArtistName.isNullOrBlank() ->
                    "Fan Cứng Chính Hiệu" to "$topArtistName chiếm tới $topArtistSharePct% thời lượng nghe của bạn!"
                nightShare >= 42 ->
                    "Cú Đêm Sâu Lắng" to "Âm nhạc đồng hành cùng bạn nhiều nhất vào khung giờ đêm muộn (22h–04h)."
                morningShare >= 40 ->
                    "Năng Lượng Sáng Sớm" to "Bạn luôn mở đầu ngày mới bằng những giai điệu đầy cảm hứng."
                repeatRatio >= 3.0f && totalPlays >= 6 ->
                    "Kẻ Chung Tình" to "Đã mê bài nào là bạn bật lặp đi lặp lại không biết chán."
                uniqueTracks >= 15 && repeatRatio <= 1.5f ->
                    "Nhà Thám Hiểm Âm Nhạc" to "Bạn luôn tìm tòi nhiều bài hát & màu sắc mới mẻ mỗi ngày."
                else ->
                    "Người Yêu Nhạc Toàn Diện" to "Gu nghe cân bằng, kết hợp hài hoà giữa bài tủ và giai điệu mới."
            }
        }
    }
}
