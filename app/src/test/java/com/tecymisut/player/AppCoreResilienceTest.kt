package com.tecymisut.player

import androidx.media3.common.Player
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.JamRemoteState
import com.tecymisut.player.data.JamSessionManager
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.data.OfflineDownloadManager
import com.tecymisut.player.data.StreamRouteProbe
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.model.AvatarFrame
import com.tecymisut.player.model.ListenEvent
import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsData
import com.tecymisut.player.model.LyricsStyle
import com.tecymisut.player.model.ProfileEconomy
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.SearchScope
import com.tecymisut.player.model.StreamSourceMode
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UiStyle
import com.tecymisut.player.model.UserPlaylist
import com.tecymisut.player.model.UserProfile
import com.tecymisut.player.player.AudioLabEngine
import com.tecymisut.player.player.PlaybackAudioCache
import com.tecymisut.player.player.PlayerController
import com.tecymisut.player.player.QueueOrigin
import com.tecymisut.player.player.RepeatMode
import com.tecymisut.player.player.StreamHeaderRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    @Test
    fun backgroundRecoveryPolicy_retriesThenSkipsWithoutFightingUserPause() {
        assertEquals(500L, PlayerController.computeRetryBackoffMs(1))
        assertEquals(1_400L, PlayerController.computeRetryBackoffMs(2))
        assertEquals(2_800L, PlayerController.computeRetryBackoffMs(3))
        assertEquals(4_800L, PlayerController.computeRetryBackoffMs(4))
        assertNull(PlayerController.computeRetryBackoffMs(5))

        // Không bao giờ tự phát nhạc khi người dùng đã chủ động tạm dừng hoặc nhạc đang chạy/đang đệm bình thường
        assertFalse(PlayerController.shouldAutoRecoverOnNetworkBack(userPaused = true, hasTrack = true, isPlaying = false, hasError = true, playbackState = Player.STATE_IDLE))
        assertFalse(PlayerController.shouldAutoRecoverOnNetworkBack(userPaused = false, hasTrack = true, isPlaying = true, hasError = false, playbackState = Player.STATE_READY))
        assertFalse(PlayerController.shouldAutoRecoverOnNetworkBack(userPaused = false, hasTrack = true, isPlaying = false, hasError = false, playbackState = Player.STATE_BUFFERING))
        // Phải tự hồi phục khi mạng quay lại trong lúc đã dừng IDLE hoặc đang báo lỗi
        assertTrue(PlayerController.shouldAutoRecoverOnNetworkBack(userPaused = false, hasTrack = true, isPlaying = false, hasError = true, playbackState = Player.STATE_IDLE))
        assertTrue(PlayerController.shouldAutoRecoverOnNetworkBack(userPaused = false, hasTrack = true, isPlaying = false, hasError = false, playbackState = Player.STATE_IDLE))

        // Cache key tách riêng theo luồng + bitrate để không bao giờ trộn MP4 với Opus gây khựng giữa bài
        assertNotEquals(
            PlaybackAudioCache.cacheKeyFor("abc12345678", StreamSourceMode.ANDROID_DIRECT, 96),
            PlaybackAudioCache.cacheKeyFor("abc12345678", StreamSourceMode.OPUS_HQ, 160),
        )
        // Sau khi CDN 302 redirect sang URL mới không có trong map, vẫn giữ đúng User-Agent theo tham số c=ANDROID / c=IOS
        assertTrue(StreamHeaderRegistry.userAgentFor("https://rr1---sn-x.googlevideo.com/videoplayback?c=ANDROID&itag=18").contains("com.google.android.youtube/"))
        assertTrue(StreamHeaderRegistry.userAgentFor("https://rr2---sn-y.googlevideo.com/videoplayback?c=IOS&itag=140").contains("com.google.ios.youtube/"))

        // Tự chuyển bài kế tiếp khi một bài hỏng hoàn toàn ở nền, nhưng dừng sau 3 lần liên tiếp để tránh lặp vô tận
        assertTrue(PlayerController.shouldAutoSkipAfterExhaustedError(userPaused = false, queueSize = 5, consecutiveAutoSkips = 0))
        assertTrue(PlayerController.shouldAutoSkipAfterExhaustedError(userPaused = false, queueSize = 5, consecutiveAutoSkips = 2))
        assertFalse(PlayerController.shouldAutoSkipAfterExhaustedError(userPaused = false, queueSize = 5, consecutiveAutoSkips = 3))
        assertFalse(PlayerController.shouldAutoSkipAfterExhaustedError(userPaused = true, queueSize = 5, consecutiveAutoSkips = 0))
        assertFalse(PlayerController.shouldAutoSkipAfterExhaustedError(userPaused = false, queueSize = 1, consecutiveAutoSkips = 0))
    }

    @Test
    fun streamSelector_parsesAdaptiveOpusAacAndRanksLowestPingQuality() {
        val sampleJson = org.json.JSONObject(
            """
            {
              "streamingData": {
                "adaptiveFormats": [
                  { "itag": 140, "url": "https://cdn.example/aac128", "mimeType": "audio/mp4; codecs=\"mp4a.40.2\"", "averageBitrate": 129000 },
                  { "itag": 251, "url": "https://cdn.example/opus160", "mimeType": "audio/webm; codecs=\"opus\"", "averageBitrate": 162000 }
                ]
              }
            }
            """.trimIndent()
        )
        val opus = InnerTubeClient.parseAdaptiveAudioStream(sampleJson, preferOpus = true)
        val aac = InnerTubeClient.parseAdaptiveAudioStream(sampleJson, preferOpus = false)
        assertNotNull(opus)
        assertNotNull(aac)
        assertEquals("https://cdn.example/opus160", opus!!.url)
        assertTrue(opus.isOpus)
        assertEquals(162, opus.bitrateKbps)
        assertEquals("https://cdn.example/aac128", aac!!.url)
        assertFalse(aac.isOpus)

        // Opus 160k ở 40ms thắng AAC 96k ở 36ms và ăn đứt luồng lag 260ms; bỏ qua luồng không kết nối được
        val probes = listOf(
            StreamRouteProbe(StreamSourceMode.ANDROID_DIRECT, "AAC", 96, 36, true),
            StreamRouteProbe(StreamSourceMode.OPUS_HQ, "OPUS", 160, 40, true),
            StreamRouteProbe(StreamSourceMode.AAC_STUDIO, "AAC", 256, 260, true),
            StreamRouteProbe(StreamSourceMode.HLS_ADAPTIVE, "HLS", 128, null, false),
        )
        assertEquals(StreamSourceMode.OPUS_HQ, InnerTubeClient.pickBestLowPingRoute(probes))
        // Khi không có luồng nào phản hồi, phải rơi về tuyến an toàn ANDROID_DIRECT (không dùng adaptive 403)
        assertEquals(StreamSourceMode.ANDROID_DIRECT, InnerTubeClient.pickBestLowPingRoute(emptyList()))
        assertTrue(InnerTubeClient.isPlayableHttpStatus(200))
        assertTrue(InnerTubeClient.isPlayableHttpStatus(206))
        assertFalse(InnerTubeClient.isPlayableHttpStatus(403))
        assertFalse(InnerTubeClient.isPlayableHttpStatus(404))

        val snap = LibrarySnapshot(profile = UserProfile(streamMode = StreamSourceMode.OPUS_HQ, searchScope = SearchScope.YOUTUBE))
        val restored = LibraryStore.decodeSnapshot(LibraryStore.encodeSnapshot(snap))
        assertEquals(StreamSourceMode.OPUS_HQ, restored.profile.streamMode)
        assertEquals(SearchScope.YOUTUBE, restored.profile.searchScope)

        val ytmSnap = LibrarySnapshot(profile = UserProfile(searchScope = SearchScope.YT_MUSIC, lyricsColorHex = 0xFF4ADE80L))
        val ytmRestored = LibraryStore.decodeSnapshot(LibraryStore.encodeSnapshot(ytmSnap))
        assertEquals(SearchScope.YT_MUSIC, ytmRestored.profile.searchScope)
        assertEquals(0xFF4ADE80L, ytmRestored.profile.lyricsColorHex)
        // Snapshot cũ không có trường searchScope/lyricsColorHex phải mặc định về ALL & trắng 0xFFFFFFFF
        val legacyJson = LibraryStore.encodeSnapshot(ytmSnap).apply {
            optJSONObject("profile")?.remove("searchScope")
            optJSONObject("profile")?.remove("lyricsColorHex")
        }
        val legacyRestored = LibraryStore.decodeSnapshot(legacyJson)
        assertEquals(SearchScope.ALL, legacyRestored.profile.searchScope)
        assertEquals(0xFFFFFFFFL, legacyRestored.profile.lyricsColorHex)

        // Liquid Glass 26 theme + lowSpecMode round-trip & helpers
        val lg26Snap = LibrarySnapshot(profile = UserProfile(uiStyle = UiStyle.LIQUID_GLASS_26, lowSpecMode = true))
        val lg26Restored = LibraryStore.decodeSnapshot(LibraryStore.encodeSnapshot(lg26Snap))
        assertEquals(UiStyle.LIQUID_GLASS_26, lg26Restored.profile.uiStyle)
        assertTrue(lg26Restored.profile.uiStyle.isAnyGlass())
        assertTrue(lg26Restored.profile.uiStyle.isLiquid26())
        assertFalse(UiStyle.LIQUID_GLASS.isLiquid26())
        assertTrue(UiStyle.LIQUID_GLASS.isAnyGlass())
        assertTrue(lg26Restored.profile.lowSpecMode)
    }

    @Test
    fun normalizationOfflineQueueAndPersistentLyricsOffset_behaveAccurately() {
        // 1. Volume Normalization (EBU R128 -14 LUFS)
        assertEquals(1f to 0, AudioLabEngine.computeNormalization(6.0f, enabled = false))
        assertEquals(1f to 0, AudioLabEngine.computeNormalization(null, enabled = true))
        val (loudScale, loudBoost) = AudioLabEngine.computeNormalization(6.0f, enabled = true)
        assertTrue(loudScale in 0.45f..0.60f)
        assertEquals(0, loudBoost)
        val (quietScale, quietBoost) = AudioLabEngine.computeNormalization(-6.0f, enabled = true)
        assertEquals(1f, quietScale, 0.001f)
        assertTrue(quietBoost in 450..600)

        val loudnessJson = org.json.JSONObject("""{"playerConfig":{"audioConfig":{"loudnessDb":4.25}}}""")
        assertEquals(4.25f, InnerTubeClient.parseLoudnessDb(loudnessJson)!!, 0.01f)

        // 2. Offline synced lyrics codec + byte formatter
        val sampleLyrics = LyricsData(
            synced = true,
            lines = listOf(LyricLine(1200L, "Hello world"), LyricLine(4500L, "Second line")),
        )
        val decodedLyrics = OfflineDownloadManager.decodeLyricsJson(OfflineDownloadManager.encodeLyricsJson(sampleLyrics))
        assertNotNull(decodedLyrics)
        assertTrue(decodedLyrics!!.synced)
        assertEquals(2, decodedLyrics.lines.size)
        assertEquals(4500L, decodedLyrics.lines[1].timeMs)
        assertEquals("Second line", decodedLyrics.lines[1].text)
        assertEquals("2.5 MB", OfflineDownloadManager.formatBytes((2.5 * 1024 * 1024).toLong()))

        // 3. Persistent per-track lyrics offsets + normalizeVolume round-trip & cloud merge
        val localSnap = LibrarySnapshot(
            profile = UserProfile(normalizeVolume = false),
            lyricsOffsets = mapOf("trkA" to -350L, "trkB" to 500L),
        )
        val restoredSnap = LibraryStore.decodeSnapshot(LibraryStore.encodeSnapshot(localSnap))
        assertFalse(restoredSnap.profile.normalizeVolume)
        assertEquals(-350L, restoredSnap.lyricsOffsets["trkA"])
        assertEquals(500L, restoredSnap.lyricsOffsets["trkB"])

        val cloudSnap = LibrarySnapshot(lyricsOffsets = mapOf("trkA" to 900L, "trkC" to 250L))
        val mergedSnap = LibraryStore.mergeSnapshots(localSnap, cloudSnap)
        assertEquals(-350L, mergedSnap.lyricsOffsets["trkA"]) // local wins
        assertEquals(250L, mergedSnap.lyricsOffsets["trkC"])  // missing cloud offset imported

        // 4. Queue management: Play Next, Add to Queue, Move Up/Down keeping currentIndex locked on active track
        val a = track("a")
        val b = track("b")
        val c = track("c")
        val d = track("d")
        val (qNext, idxNext) = PlayerController.insertPlayNext(listOf(a, b, c), currentIndex = 0, track = d)
        assertEquals(listOf("a", "d", "b", "c"), qNext.map { it.id })
        assertEquals(0, idxNext)

        // Play Next on a track earlier in queue shifts currentIndex accurately
        val (qDedup, idxDedup) = PlayerController.insertPlayNext(listOf(a, b, c), currentIndex = 1, track = a)
        assertEquals(listOf("b", "a", "c"), qDedup.map { it.id })
        assertEquals(0, idxDedup)

        val (qApp, idxApp) = PlayerController.appendToQueue(listOf(a, b, c), currentIndex = 1, track = a)
        assertEquals(listOf("b", "c", "a"), qApp.map { it.id })
        assertEquals(0, idxApp)

        val (qMov1, idxMov1) = PlayerController.moveQueueTrack(listOf(a, b, c, d), currentIndex = 1, fromIndex = 3, toIndex = 0)
        assertEquals(listOf("d", "a", "b", "c"), qMov1.map { it.id })
        assertEquals(2, idxMov1) // active track 'b' stays active at its new index 2

        val (qMov2, idxMov2) = PlayerController.moveQueueTrack(listOf(a, b, c, d), currentIndex = 1, fromIndex = 1, toIndex = 3)
        assertEquals(listOf("a", "c", "d", "b"), qMov2.map { it.id })
        assertEquals(3, idxMov2) // moving active track 'b' follows it to index 3
    }

    @Test
    fun jamListenTogetherAndPlaylistReorder_workAccurately() {
        // 1. Jam room code normalization, generation, drift-compensated position & JSON codec
        assertEquals("K7M2P9", JamSessionManager.normalizeRoomCode(" k7-m2p9!! "))
        assertEquals(6, JamSessionManager.generateRoomCode().length)
        assertEquals(
            45_000L,
            JamSessionManager.computeSyncedPositionMs(
                hostPosMs = 40_000L,
                updatedAtMs = 1_000_000L,
                isPlaying = true,
                durationMs = 180_000L,
                nowMs = 1_005_000L,
            ),
        )
        assertEquals(
            40_000L,
            JamSessionManager.computeSyncedPositionMs(
                hostPosMs = 40_000L,
                updatedAtMs = 1_000_000L,
                isPlaying = false,
                durationMs = 180_000L,
                nowMs = 1_015_000L,
            ),
        )
        assertFalse(JamSessionManager.shouldSeekToSync(42_000L, 44_000L))
        assertTrue(JamSessionManager.shouldSeekToSync(42_000L, 48_000L))

        val sampleJam = JamRemoteState(
            roomCode = "ab12cd",
            hostId = "u1",
            hostName = "Cal",
            track = track("v1", "Sóng Gió"),
            isPlaying = true,
            positionMs = 31_500L,
            updatedAtMs = 1_700_000_000_000L,
            active = true,
        )
        val decodedJam = JamSessionManager.decodeJamState(JamSessionManager.encodeJamState(sampleJam))
        assertNotNull(decodedJam)
        assertEquals("AB12CD", decodedJam!!.roomCode)
        assertEquals("v1", decodedJam.track?.id)
        assertEquals(31_500L, decodedJam.positionMs)
        assertTrue(decodedJam.active)

        // 2. Playlist track reorder
        val t1 = track("p1")
        val t2 = track("p2")
        val t3 = track("p3")
        val snap = LibrarySnapshot(playlists = listOf(UserPlaylist("pl1", "Night", listOf(t1, t2, t3))))
        val reordered = LibraryStore.moveTrackInPlaylistSnapshot(snap, "pl1", fromIndex = 2, toIndex = 0)
        assertEquals(listOf("p3", "p1", "p2"), reordered.playlists.first().tracks.map { it.id })
    }

    @Test
    fun recapRanksTopTracksAndArtistsByListeningTimeFirst() {
        val now = 1_750_000_000_000L
        val events = listOf(
            // Bài A: 1 lượt nghe dài 600s -> phải xếp #1 theo thời gian nghe
            ListenEvent("tA", "Long Song", "Artist A", null, timestampMs = now, listenedSec = 600, completed = true),
            // Bài B: 4 lượt ngắn (mỗi lượt 60s = 240s) -> nhiều lượt hơn nhưng ít thời gian hơn -> xếp #3
            ListenEvent("tB", "Short Song", "Artist B", null, timestampMs = now, listenedSec = 60, completed = true),
            ListenEvent("tB", "Short Song", "Artist B", null, timestampMs = now + 1, listenedSec = 60, completed = true),
            ListenEvent("tB", "Short Song", "Artist B", null, timestampMs = now + 2, listenedSec = 60, completed = true),
            ListenEvent("tB", "Short Song", "Artist B", null, timestampMs = now + 3, listenedSec = 60, completed = true),
            // Bài C: 1 lượt 360s -> xếp #2 theo thời gian nghe
            ListenEvent("tC", "Medium Long", "Artist C", null, timestampMs = now + 4, listenedSec = 360, completed = true),
        )
        val recap = LibraryStore.buildRecap(events, RecapPeriod.ALL, nowMs = now)
        assertEquals(listOf("tA", "tC", "tB"), recap.topTracks.map { it.trackId })
        assertEquals(listOf("Artist A", "Artist C", "Artist B"), recap.topArtists.map { it.artist })
    }
}
