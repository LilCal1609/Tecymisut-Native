package com.tecymisut.player

import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.LyricsStyle
import com.tecymisut.player.model.ProfileEconomy
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.UserPlaylist
import com.tecymisut.player.model.UserProfile
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.player.QueueOrigin
import com.tecymisut.player.player.RepeatMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCoreResilienceTest {

    private fun track(id: String, title: String = "Track $id") = Track(
        id = id,
        title = title,
        artist = "Artist $id",
        durationSec = 180,
        thumbUrl = null,
        source = TrackSource.YOUTUBE,
    )

    @Test
    fun libraryMerge_mergesPlaylistsPreservesHigherGemsAndBlocksDisliked() {
        val t1 = track("t1")
        val t2 = track("t2")
        val tDisliked = track("t3")

        val local = LibrarySnapshot(
            liked = listOf(t1, tDisliked),
            disliked = listOf(tDisliked),
            playlists = listOf(UserPlaylist("p1", "Chill", listOf(t1))),
            profile = UserProfile(
                name = "LocalUser",
                profileUpdatedAtMs = 1_000L,
                avatarFrame = AvatarFrame.NONE,
                economy = ProfileEconomy(gems = 150, updatedAtMs = 1_000L),
            ),
        )
        val cloud = LibrarySnapshot(
            liked = listOf(t2, tDisliked),
            disliked = emptyList(),
            playlists = listOf(UserPlaylist("p1", "Chill", listOf(t2)), UserPlaylist("p2", "Jazz", listOf(t2))),
            profile = UserProfile(
                name = "CloudUser",
                profileUpdatedAtMs = 5_000L,
                avatarFrame = AvatarFrame.EMERALD_NEON,
                economy = ProfileEconomy(gems = 900, updatedAtMs = 5_000L),
            ),
        )

        val merged = LibraryStore.mergeSnapshots(local, cloud)
        assertFalse("Bài đã Dislike không được quay lại danh sách Thích", merged.liked.any { it.id == "t3" })
        assertTrue(merged.liked.any { it.id == "t1" } && merged.liked.any { it.id == "t2" })
        assertEquals(2, merged.playlists.size)
        val chill = merged.playlists.first { it.id == "p1" }
        // Danh sách cục bộ cùng ID được ưu tiên giữ nguyên để không làm sống lại bài người dùng vừa xoá khỏi playlist
        assertEquals(1, chill.tracks.size)
        assertEquals("t1", chill.tracks.first().id)
        assertTrue("Playlist mới từ Cloud phải được gộp vào", merged.playlists.any { it.id == "p2" && it.name == "Jazz" })
        assertEquals(AvatarFrame.EMERALD_NEON, merged.profile.avatarFrame)
        assertEquals(900, merged.profile.economy.gems)
    }

    @Test
    fun snapshotEncodeDecode_roundtripsLyricsStyleCrossfadeAndGenres() {
        val original = LibrarySnapshot(
            liked = listOf(track("jazz01", "Take Five")),
            profile = UserProfile(
                name = "Cal",
                uiStyle = UiStyle.CLASSIC,
                lyricsStyle = LyricsStyle.FULL_LINE,
                crossfadeSec = 8,
                smoothEndFade = true,
                selectedGenres = listOf("Jazz", "New Wave"),
            ),
        )
        val json = LibraryStore.encodeSnapshot(original)
        val decoded = LibraryStore.decodeSnapshot(json)
        assertEquals(UiStyle.CLASSIC, decoded.profile.uiStyle)
        assertEquals(LyricsStyle.FULL_LINE, decoded.profile.lyricsStyle)
        assertEquals(8, decoded.profile.crossfadeSec)
        assertEquals(listOf("Jazz", "New Wave"), decoded.profile.selectedGenres)
        assertEquals("jazz01", decoded.liked.first().id)
    }

    @Test
    fun lyricsCache_evictsOldEntriesWhenExceedingMaxCap() {
        val dummy = LyricsData(synced = true, lines = listOf(LyricLine(1000L, "Hello")))
        for (i in 0 until (LyricsClient.MAX_CACHE_ENTRIES + 40)) {
            LyricsClient.putCache("cap_test_$i:180", dummy)
        }
        assertTrue(
            "Bộ nhớ đệm lời phải bị giới hạn tối đa ${LyricsClient.MAX_CACHE_ENTRIES} mục",
            LyricsClient.cacheSize() <= LyricsClient.MAX_CACHE_ENTRIES,
        )
    }

    @Test
    fun pkceAndPlaybackStatePersistence_preserveResumePositionAndWindow() {
        val v1 = SupabaseSync.generateCodeVerifier(64)
        val v2 = SupabaseSync.generateCodeVerifier(64)
        assertEquals(64, v1.length)
        assertNotEquals(v1, v2)

        val queue = (0 until 150).map { track("q$it") }
        val raw = PlayerController.encodePlaybackStateJson(
            currentTrack = queue[120],
            queue = queue,
            currentIndex = 120,
            positionMs = 94_500L,
            durationMs = 210_000L,
            shuffle = true,
            repeatMode = RepeatMode.ALL,
            queueOrigin = QueueOrigin.PLAYLIST,
            queueLabel = "Jazz Đêm",
        )
        val restored = PlayerController.decodePlaybackStateJson(raw)
        assertNotNull(restored)
        assertEquals("q120", restored!!.currentTrack.id)
        assertEquals(94_500L, restored.positionMs)
        assertTrue("Hàng đợi lưu đĩa phải cắt gọn <= 100 bài", restored.queue.size <= 100)
        assertEquals("q120", restored.queue[restored.currentIndex].id)
        assertEquals(QueueOrigin.PLAYLIST, restored.queueOrigin)
    }
}
