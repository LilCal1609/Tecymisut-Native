package com.tecymisut.player.data

import android.content.Context
import android.net.Uri
import com.tecymisut.player.model.ArtistStat
import com.tecymisut.player.model.ListenEvent
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.RecapSummary
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.TrackStat
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.UserProfile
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
    val searchHistory: List<String> = emptyList(),
    val profile: UserProfile = UserProfile(),
    val listenEvents: List<ListenEvent> = emptyList(),
) {
    val likedIds: Set<String> = liked.mapTo(HashSet()) { it.id }
    val dislikedIds: Set<String> = disliked.mapTo(HashSet()) { it.id }
    // Chỉ tính 1 lượt nghe khi đã nghe xong bài đó (completed = true)
    val playCounts: Map<String, Int> = listenEvents.filter { it.completed }.groupingBy { it.trackId }.eachCount()
    val totalCompletedPlays: Int = listenEvents.count { it.completed }
    val totalListenSec: Int = listenEvents.sumOf { it.listenedSec }

    fun playCountOf(trackId: String): Int = playCounts[trackId] ?: 0
}

// shortcut: lưu thư viện + hồ sơ + lịch sử nghe trong 1 tệp JSON gọn (atomic write), nâng lên Room SQLite nếu vượt vài nghìn bản ghi
class LibraryStore(private val context: Context) {
    private val file = File(context.filesDir, "tecymisut_library.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(loadFromDisk())
    val state: StateFlow<LibrarySnapshot> = _state.asStateFlow()

    fun toggleLike(track: Track) {
        val cur = _state.value
        val exists = cur.liked.any { it.id == track.id }
        val nextLiked = if (exists) cur.liked.filterNot { it.id == track.id } else listOf(track) + cur.liked
        // Thích một bài thì tự gỡ khỏi danh sách không thích
        val nextDisliked = if (!exists) cur.disliked.filterNot { it.id == track.id } else cur.disliked
        commit(cur.copy(liked = nextLiked, disliked = nextDisliked))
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
        val nextRecent = (listOf(track) + cur.recent.filterNot { it.id == track.id }).take(40)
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

    fun updateProfileName(name: String) {
        val cleaned = name.trim().take(32)
        if (cleaned.isEmpty()) return
        val cur = _state.value
        commit(cur.copy(profile = cur.profile.copy(name = cleaned)))
    }

    fun saveGenres(genres: List<String>, markOnboarded: Boolean = true) {
        val cur = _state.value
        commit(
            cur.copy(
                profile = cur.profile.copy(
                    selectedGenres = genres.distinct(),
                    onboardingDone = markOnboarded || cur.profile.onboardingDone,
                )
            )
        )
    }

    fun saveAvatarFromUri(sourceUri: Uri) {
        scope.launch {
            try {
                // Đặt tên kèm timestamp để Coil tải ngay ảnh mới không dính cache cũ
                val outFile = File(context.filesDir, "avatar_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                } ?: return@launch

                // Dọn ảnh avatar cũ của app trong filesDir
                val oldPath = _state.value.profile.avatarPath
                commit(_state.value.copy(profile = _state.value.profile.copy(avatarPath = outFile.absolutePath)))
                if (!oldPath.isNullOrBlank() && oldPath != outFile.absolutePath) {
                    runCatching { File(oldPath).delete() }
                }
            } catch (_: Exception) {
            }
        }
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

    private fun commit(next: LibrarySnapshot) {
        _state.value = next
        scope.launch { saveToDisk(next) }
    }

    private fun loadFromDisk(): LibrarySnapshot {
        if (!file.exists()) return LibrarySnapshot()
        return try {
            val root = JSONObject(file.readText())
            val profObj = root.optJSONObject("profile")
            val profile = if (profObj != null) {
                val style = runCatching { UiStyle.valueOf(profObj.optString("uiStyle")) }.getOrDefault(UiStyle.DEFAULT)
                UserProfile(
                    name = profObj.optString("name").ifBlank { "Cal" },
                    avatarPath = profObj.optString("avatarPath").takeIf { it.isNotBlank() && it != "null" },
                    selectedGenres = decodeStrings(profObj.optJSONArray("selectedGenres")),
                    onboardingDone = profObj.optBoolean("onboardingDone", false),
                    uiStyle = style,
                )
            } else UserProfile()
            LibrarySnapshot(
                liked = decodeTracks(root.optJSONArray("liked")),
                disliked = decodeTracks(root.optJSONArray("disliked")),
                recent = decodeTracks(root.optJSONArray("recent")),
                searchHistory = decodeStrings(root.optJSONArray("searchHistory")),
                profile = profile,
                listenEvents = decodeEvents(root.optJSONArray("listenEvents")),
            )
        } catch (_: Exception) {
            LibrarySnapshot()
        }
    }

    @Synchronized
    private fun saveToDisk(snapshot: LibrarySnapshot) {
        try {
            val profJson = JSONObject()
                .put("name", snapshot.profile.name)
                .put("avatarPath", snapshot.profile.avatarPath)
                .put("selectedGenres", JSONArray(snapshot.profile.selectedGenres))
                .put("onboardingDone", snapshot.profile.onboardingDone)
                .put("uiStyle", snapshot.profile.uiStyle.name)

            val root = JSONObject()
                .put("liked", encodeTracks(snapshot.liked))
                .put("disliked", encodeTracks(snapshot.disliked))
                .put("recent", encodeTracks(snapshot.recent))
                .put("searchHistory", JSONArray(snapshot.searchHistory))
                .put("profile", profJson)
                .put("listenEvents", encodeEvents(snapshot.listenEvents))

            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(root.toString())
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
        } catch (_: Exception) {
        }
    }

    private fun encodeTracks(list: List<Track>): JSONArray = JSONArray().apply {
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

    private fun decodeTracks(arr: JSONArray?): List<Track> {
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

    private fun encodeEvents(list: List<ListenEvent>): JSONArray = JSONArray().apply {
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

    private fun decodeEvents(arr: JSONArray?): List<ListenEvent> {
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

    private fun decodeStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
    }

    companion object {
        fun buildRecap(events: List<ListenEvent>, period: RecapPeriod, nowMs: Long = System.currentTimeMillis()): RecapSummary {
            val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH)

            val filtered = when (period) {
                RecapPeriod.ALL -> events
                RecapPeriod.YEAR -> events.filter {
                    val c = Calendar.getInstance().apply { timeInMillis = it.timestampMs }
                    c.get(Calendar.YEAR) == year
                }
                RecapPeriod.MONTH -> events.filter {
                    val c = Calendar.getInstance().apply { timeInMillis = it.timestampMs }
                    c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month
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
                .sortedWith(compareByDescending<TrackStat> { it.playCount }.thenByDescending { it.totalSec })

            val byArtist = filtered
                .groupBy { it.artist.split(",").firstOrNull()?.trim().orEmpty().ifBlank { "Không rõ" } }
                .map { (artist, list) ->
                    ArtistStat(
                        artist = artist,
                        playCount = list.count { it.completed },
                        totalSec = list.sumOf { it.listenedSec },
                    )
                }
                .filter { it.playCount > 0 }
                .sortedWith(compareByDescending<ArtistStat> { it.totalSec }.thenByDescending { it.playCount })

            return RecapSummary(
                totalSeconds = filtered.sumOf { it.listenedSec },
                totalPlays = completedEvents.size,
                uniqueTracks = byTrack.size,
                uniqueArtists = byArtist.size,
                topTracks = byTrack.take(10),
                topArtists = byArtist.take(8),
            )
        }
    }
}
