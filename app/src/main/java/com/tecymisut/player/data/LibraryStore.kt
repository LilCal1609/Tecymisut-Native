package com.tecymisut.player.data

import android.content.Context
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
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

data class LibrarySnapshot(
    val liked: List<Track> = emptyList(),
    val recent: List<Track> = emptyList(),
    val searchHistory: List<String> = emptyList(),
) {
    val likedIds: Set<String> = liked.mapTo(HashSet()) { it.id }
}

// shortcut: lưu thư viện trong 1 tệp JSON gọn (atomic write), nâng lên Room SQLite nếu sau này có > vài nghìn bài/playlist
class LibraryStore(context: Context) {
    private val file = File(context.filesDir, "tecymisut_library.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(loadFromDisk())
    val state: StateFlow<LibrarySnapshot> = _state.asStateFlow()

    fun toggleLike(track: Track) {
        val cur = _state.value
        val exists = cur.liked.any { it.id == track.id }
        val nextLiked = if (exists) cur.liked.filterNot { it.id == track.id } else listOf(track) + cur.liked
        commit(cur.copy(liked = nextLiked))
    }

    fun recordPlay(track: Track) {
        val cur = _state.value
        val nextRecent = (listOf(track) + cur.recent.filterNot { it.id == track.id }).take(40)
        commit(cur.copy(recent = nextRecent))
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
            LibrarySnapshot(
                liked = decodeTracks(root.optJSONArray("liked")),
                recent = decodeTracks(root.optJSONArray("recent")),
                searchHistory = decodeStrings(root.optJSONArray("searchHistory")),
            )
        } catch (_: Exception) {
            LibrarySnapshot()
        }
    }

    @Synchronized
    private fun saveToDisk(snapshot: LibrarySnapshot) {
        try {
            val root = JSONObject()
                .put("liked", encodeTracks(snapshot.liked))
                .put("recent", encodeTracks(snapshot.recent))
                .put("searchHistory", JSONArray(snapshot.searchHistory))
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

    private fun decodeStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
    }
}
