package com.tecymisut.player

import com.tecymisut.player.data.AppUpdater
import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.LibrarySnapshot
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.data.PlatformImporter
import com.tecymisut.player.data.SecurityManager
import com.tecymisut.player.data.SocialClient
import com.tecymisut.player.data.SupabaseSync
import com.tecymisut.player.data.YouTubeWatchSync
import com.tecymisut.player.model.GENRE_QUERIES
import com.tecymisut.player.model.LandscapePlayerStyle
import com.tecymisut.player.model.LinkedCollection
import com.tecymisut.player.model.ListenEvent
import com.tecymisut.player.model.MusicPlatform
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.UserProfile
import com.tecymisut.player.model.formatDuration
import com.tecymisut.player.model.formatListenTotal
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class InnerTubeParserTest {
    @Test
    fun parseDurationText_handlesMinutesAndHours() {
        assertEquals(215, InnerTubeClient.parseDurationText("3:35"))
        assertEquals(3725, InnerTubeClient.parseDurationText("1:02:05"))
        assertNull(InnerTubeClient.parseDurationText("Bài hát"))
    }

    @Test
    fun formatDuration_formatsCleanly() {
        assertEquals("0:05", formatDuration(5))
        assertEquals("3:35", formatDuration(215))
        assertEquals("1:02:05", formatDuration(3725))
        assertEquals("2g 5p", formatListenTotal(7500))
        assertEquals("45 phút", formatListenTotal(2700))
    }

    @Test
    fun parseTracksFromNode_extractsResponsiveAndTwoRowItems() {
        val sample = JSONObject(
            """
            {
              "contents": [
                {
                  "musicResponsiveListItemRenderer": {
                    "playlistItemData": { "videoId": "qHpE45b4INk" },
                    "thumbnail": {
                      "musicThumbnailRenderer": {
                        "thumbnail": {
                          "thumbnails": [
                            { "url": "https://lh3.googleusercontent.com/abc=w60-h60" },
                            { "url": "https://lh3.googleusercontent.com/abc=w120-h120" }
                          ]
                        }
                      }
                    },
                    "flexColumns": [
                      {
                        "musicResponsiveListItemFlexColumnRenderer": {
                          "text": { "runs": [{ "text": "Nơi Này Có Anh" }] }
                        }
                      },
                      {
                        "musicResponsiveListItemFlexColumnRenderer": {
                          "text": {
                            "runs": [
                              { "text": "Bài hát" },
                              { "text": " • " },
                              { "text": "Sơn Tùng M-TP" },
                              { "text": " • " },
                              { "text": "4:20" }
                            ]
                          }
                        }
                      }
                    ]
                  }
                }
              ]
            }
            """.trimIndent()
        )

        val tracks = InnerTubeClient.parseTracksFromNode(sample)
        assertEquals(1, tracks.size)
        val t = tracks[0]
        assertEquals("qHpE45b4INk", t.id)
        assertEquals("Nơi Này Có Anh", t.title)
        assertEquals("Sơn Tùng M-TP", t.artist)
        assertEquals(260, t.durationSec)
        assertEquals("https://lh3.googleusercontent.com/abc=w544-h544", t.highResThumb(544))
    }

    @Test
    fun localTrack_keepsOriginalThumbUri() {
        val t = Track(
            id = "local:42",
            title = "Demo",
            artist = "Cal",
            thumbUrl = "content://media/external/audio/albumart/9",
            source = TrackSource.LOCAL,
            localUri = "content://media/external/audio/media/42",
        )
        assertEquals("content://media/external/audio/albumart/9", t.highResThumb(544))
    }

    @Test
    fun parseLrc_andActiveLineIndex_workCorrectly() {
        val lrc = """
            [00:12.50] Dòng đầu tiên
            [00:18.00][01:02.25] Điệp khúc lặp lại
            [00:25.100] Dòng tiếp theo
        """.trimIndent()
        val lines = LyricsClient.parseLrc(lrc)
        assertEquals(4, lines.size)
        assertEquals(12_500L, lines[0].timeMs)
        assertEquals("Dòng đầu tiên", lines[0].text)
        assertEquals(62_250L, lines[3].timeMs)
        assertEquals("Điệp khúc lặp lại", lines[3].text)

        assertEquals(-1, LyricsClient.activeLineIndex(lines, 5_000L))
        assertEquals(0, LyricsClient.activeLineIndex(lines, 13_000L))
        assertEquals(2, LyricsClient.activeLineIndex(lines, 25_000L))
    }

    @Test
    fun buildRecap_countsOnlyCompletedPlaysWhileSummingAllListenTime() {
        val now = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 30, 12, 0, 0) }.timeInMillis
        val sameMonth = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 10, 10, 0, 0) }.timeInMillis
        val prevMonth = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 5, 10, 0, 0) }.timeInMillis
        val prevYear = Calendar.getInstance().apply { set(2025, Calendar.NOVEMBER, 5, 10, 0, 0) }.timeInMillis

        val events = listOf(
            ListenEvent("a", "Bài A", "Ca Sĩ 1", null, sameMonth, 180, completed = true),
            ListenEvent("a", "Bài A", "Ca Sĩ 1", null, now, 200, completed = true),
            // Nghe dở 40 giây rồi chuyển bài: vẫn cộng thời gian nhưng KHÔNG tăng lượt nghe
            ListenEvent("a", "Bài A", "Ca Sĩ 1", null, now, 40, completed = false),
            ListenEvent("d", "Bài Dở", "Ca Sĩ 4", null, now, 35, completed = false),
            ListenEvent("b", "Bài B", "Ca Sĩ 2", null, prevMonth, 300, completed = true),
            ListenEvent("c", "Bài C", "Ca Sĩ 3", null, prevYear, 400, completed = true),
        )

        val monthRecap = LibraryStore.buildRecap(events, RecapPeriod.MONTH, now)
        assertEquals(2, monthRecap.totalPlays)
        assertEquals(455, monthRecap.totalSeconds)
        assertEquals(1, monthRecap.uniqueTracks)
        assertEquals("a", monthRecap.topTracks.first().trackId)
        assertEquals(2, monthRecap.topTracks.first().playCount)

        val yearRecap = LibraryStore.buildRecap(events, RecapPeriod.YEAR, now)
        assertEquals(3, yearRecap.totalPlays)
        assertEquals(755, yearRecap.totalSeconds)
        assertEquals(2, yearRecap.uniqueArtists)

        val allRecap = LibraryStore.buildRecap(events, RecapPeriod.ALL, now)
        assertEquals(4, allRecap.totalPlays)
        assertEquals(1155, allRecap.totalSeconds)
    }

    @Test
    fun vietnameseGenres_targetUndergroundArtists() {
        val newWave = GENRE_QUERIES["New Wave"].orEmpty().joinToString(" ")
        val cloudRap = GENRE_QUERIES["Cloud Rap"].orEmpty().joinToString(" ")
        assertTrue(newWave.contains("Kiddi") && newWave.contains("Lil Liem"))
        assertTrue(newWave.contains("Hoo") && newWave.contains("Eren"))
        assertTrue(cloudRap.contains("Lil Liem") && cloudRap.contains("Kiddi"))
        assertTrue(cloudRap.contains("Eren") && cloudRap.contains("Hoo"))
    }

    @Test
    fun supabasePkce_andCloudBackupImport_workTogether() {
        val verifier = SupabaseSync.generateCodeVerifier()
        assertEquals(64, verifier.length)
        val challenge = SupabaseSync.computeCodeChallenge(verifier)
        assertTrue(challenge.length in 40..50 && !challenge.contains("="))
        val authUrl = SupabaseSync.buildGoogleAuthorizeUrl(challenge)
        assertTrue(authUrl.contains("provider=google"))
        assertTrue(authUrl.contains("code_challenge_method=S256"))

        // Giả lập bản backup từ app zyx cũ + nhánh native mới trên Supabase
        val cloudJson = JSONObject(
            """
            {
              "v": 1,
              "tracks": [["vid1", "em đi đi (Remix)", "BIG WIND, Lil Liem", null, 173, "https://img/1"]],
              "liked": [["vid1", 1700000000000]],
              "history": [["vid1", 1700000100000, "home", "", "", null, 170]],
              "native": {
                "profile": { "name": "Cal", "selectedGenres": ["New Wave", "Cloud Rap"], "onboardingDone": true, "uiStyle": "LIQUID_GLASS" },
                "liked": [{ "id": "vid2", "title": "Track 2", "artist": "Kiddi", "durationSec": 180, "source": "YOUTUBE" }]
              }
            }
            """.trimIndent()
        )
        val restored = LibraryStore.parseCloudBackup(cloudJson)
        assertEquals(2, restored.liked.size)
        assertTrue(restored.liked.any { it.id == "vid1" } && restored.liked.any { it.id == "vid2" })
        assertEquals(1, restored.listenEvents.size)
        assertTrue(restored.listenEvents.first().completed)
        assertEquals(listOf("New Wave", "Cloud Rap"), restored.profile.selectedGenres)
    }

    @Test
    fun appUpdater_parsesBuildNumberAndApkAsset() {
        assertEquals(6, AppUpdater.parseBuildNumber("native-build-6"))
        assertEquals(12, AppUpdater.parseBuildNumber("v1.0.12"))
        assertEquals(0, AppUpdater.parseBuildNumber("release"))
        assertEquals("1.0.1", AppUpdater.versionNameForBuild(1))
        assertEquals("1.0.35", AppUpdater.versionNameForBuild(35))
        assertEquals("1.2.0", AppUpdater.versionNameForBuild(36))
        assertEquals("1.2.1", AppUpdater.versionNameForBuild(37))
        assertEquals("1.2.35", AppUpdater.versionNameForBuild(71))
        assertEquals("1.3.0", AppUpdater.versionNameForBuild(72))
        assertEquals("1.4.0", AppUpdater.versionNameForBuild(108))

        val releaseJson = JSONObject(
            """
            {
              "tag_name": "native-build-7",
              "assets": [
                { "name": "notes.txt", "browser_download_url": "https://example.com/notes.txt", "size": 100 },
                { "name": "Tecymisut.apk", "browser_download_url": "https://example.com/Tecymisut.apk", "size": 3200000 }
              ]
            }
            """.trimIndent()
        )
        val info = AppUpdater.parseLatestRelease(releaseJson)
        assertEquals(7, info?.buildNumber)
        assertEquals("https://example.com/Tecymisut.apk", info?.apkUrl)
        assertTrue(AppUpdater.isDismissedToday("2026-11-30", "2026-11-30"))
        assertEquals(false, AppUpdater.isDismissedToday("2026-11-29", "2026-11-30"))
        assertEquals(false, AppUpdater.isDismissedToday(null, "2026-11-30"))

        val listJson = JSONArray(
            """
            [
              { "tag_name": "windows-build-4", "assets": [{ "name": "Tecymisut-Windows-Setup.exe", "browser_download_url": "https://ex/w.exe", "size": 2000 }] },
              { "tag_name": "native-build-9", "assets": [{ "name": "Tecymisut.apk", "browser_download_url": "https://ex/9.apk", "size": 3000 }] },
              { "tag_name": "native-build-12", "assets": [{ "name": "Tecymisut.apk", "browser_download_url": "https://ex/12.apk", "size": 3200 }] }
            ]
            """.trimIndent()
        )
        val bestAndroid = AppUpdater.parseLatestAndroidRelease(listJson)
        assertEquals(12, bestAndroid?.buildNumber)
        assertEquals("https://ex/12.apk", bestAndroid?.apkUrl)
    }

    @Test
    fun securityManager_pinValidationAndSaltedHash_workCorrectly() {
        assertTrue(SecurityManager.isValidPinFormat("1234"))
        assertTrue(SecurityManager.isValidPinFormat("009988"))
        assertEquals(false, SecurityManager.isValidPinFormat("123"))
        assertEquals(false, SecurityManager.isValidPinFormat("12ab"))

        val salt1 = SecurityManager.generateSalt()
        val salt2 = SecurityManager.generateSalt()
        val h1 = SecurityManager.hashPin("2468", salt1)
        val h1Again = SecurityManager.hashPin("2468", salt1)
        val h2 = SecurityManager.hashPin("2468", salt2)
        assertTrue(SecurityManager.constantTimeEquals(h1, h1Again))
        assertEquals(false, SecurityManager.constantTimeEquals(h1, h2))
        assertEquals("user_123_abc", SecurityManager.safeKey("user/123:abc"))
    }

    @Test
    fun vietnameseAutoplayAndSocialHelpers_workCorrectly() {
        assertTrue(InnerTubeClient.isVietnameseTrack("em đi đi (Remix)", "BIG WIND, Lil Liem"))
        assertTrue(InnerTubeClient.isVietnameseTrack("uocgicoaynoiyeutoi", "Lil Liem"))
        assertTrue(InnerTubeClient.isVietnameseTrack("Nơi Này Có Anh", "Sơn Tùng M-TP"))
        assertEquals(false, InnerTubeClient.isVietnameseTrack("Blinding Lights", "The Weeknd"))

        assertTrue(SocialClient.isValidHalfStarRating(1.0f))
        assertTrue(SocialClient.isValidHalfStarRating(2.5f))
        assertTrue(SocialClient.isValidHalfStarRating(5.0f))
        assertEquals(false, SocialClient.isValidHalfStarRating(0.5f))
        assertEquals(false, SocialClient.isValidHalfStarRating(1.3f))
        assertEquals(false, SocialClient.isValidHalfStarRating(5.5f))

        assertEquals("USR#ABC1234567", SocialClient.friendCodeOf("abc12345-6789-ffff"))
    }

    @Test
    fun searchSuggestions_platformImporter_andGuestName_workCorrectly() {
        val raw = """window.google.ac.h(["dang",[["đang",0],["dangrangto",0],["đắng lòng thanh niên",0]]])"""
        val sugs = InnerTubeClient.parseSearchSuggestions(raw)
        assertEquals(listOf("đang", "dangrangto", "đắng lòng thanh niên"), sugs)

        val ytMusicSugJson = JSONObject(
            """
            {
              "contents": [
                {
                  "searchSuggestionsSectionRenderer": {
                    "contents": [
                      { "searchSuggestionRenderer": { "suggestion": { "runs": [{ "text": "dang" }, { "text": "rangto" }] } } },
                      { "searchSuggestionRenderer": { "suggestion": { "runs": [{ "text": "dáng em" }] } } },
                      {
                        "musicResponsiveListItemRenderer": {
                          "flexColumns": [
                            { "musicResponsiveListItemFlexColumnRenderer": { "text": { "runs": [{ "text": "Đáng Ra Anh Không Nên" }] } } }
                          ]
                        }
                      }
                    ]
                  }
                }
              ]
            }
            """.trimIndent()
        )
        assertEquals(
            listOf("dangrangto", "dáng em", "Đáng Ra Anh Không Nên"),
            InnerTubeClient.parseYtMusicSuggestions(ytMusicSugJson),
        )
        assertTrue(GENRE_QUERIES.values.all { it.size >= 3 })
        val defaultFeedText = InnerTubeClient.DEFAULT_YOUTH_SECTIONS.flatMap { it.second }.joinToString(" ")
        assertTrue(defaultFeedText.contains("MCK") && defaultFeedText.contains("B Ray") && defaultFeedText.contains("Lil Liem"))

        val sampleLyrics = listOf(
            com.tecymisut.player.model.LyricLine(1000L, "Line 1"),
            com.tecymisut.player.model.LyricLine(4000L, "Line 2"),
            com.tecymisut.player.model.LyricLine(8000L, "Line 3"),
        )
        assertEquals(1, com.tecymisut.player.data.VinylLyricsExporter.activeLyricIndex(sampleLyrics, 5200L))
        assertEquals(170 to 30, com.tecymisut.player.data.VinylLyricsExporter.clampExportSegment(190, 45, 200))
        assertEquals(10 to 3, com.tecymisut.player.data.VinylLyricsExporter.clampExportSegment(10, 1, 200))
        assertTrue(com.tecymisut.player.data.VinylLyricsExporter.safeExportFileName("Xa Xôi (feat. Obito)", "9x16", "mp4").startsWith("Tecymisut_Xa_Xoi_feat_Obito_9x16_"))

        val playerJson = JSONObject(
            """
            {
              "streamingData": {
                "formats": [
                  { "itag": 22, "mimeType": "video/mp4; codecs=\"avc1.64001F, mp4a.40.2\"", "height": 720, "url": "https://cdn.example/720.mp4" },
                  { "itag": 18, "mimeType": "video/mp4; codecs=\"avc1.42001E, mp4a.40.2\"", "height": 360, "url": "https://cdn.example/18.mp4" }
                ]
              }
            }
            """.trimIndent()
        )
        assertEquals("https://cdn.example/18.mp4", InnerTubeClient.parseProgressiveMp4Url(playerJson))
        assertEquals(0f, com.tecymisut.player.data.VinylLyricsExporter.appleEase(0f), 0.001f)
        assertEquals(1f, com.tecymisut.player.data.VinylLyricsExporter.appleEase(1f), 0.001f)
        assertTrue(com.tecymisut.player.data.VinylLyricsExporter.appleEase(0.5f) > 0.7f)
        assertEquals(1f, com.tecymisut.player.player.PlayerController.computeEndFadeVolume(6_000L), 0.001f)
        assertTrue(com.tecymisut.player.player.PlayerController.computeEndFadeVolume(2_500L) in 0.25f..0.70f)
        assertEquals(0.04f, com.tecymisut.player.player.PlayerController.computeEndFadeVolume(300L), 0.001f)

        // Chuẩn hoá tìm bạn bè & xếp hạng thời lượng nghe nhạc
        assertEquals("USR#ABCD12", com.tecymisut.player.data.SocialClient.normalizeFriendSearchQuery("  @USR#ABCD12(*)  "))
        assertEquals("Nguyen Van", com.tecymisut.player.data.SocialClient.normalizeFriendSearchQuery("Nguyen,  (Van)"))
        val lbRemote = listOf(
            com.tecymisut.player.model.LeaderboardEntry("u1", "USR#1", "An", null, 7200L, 3600L, "2026-12", 40),
            com.tecymisut.player.model.LeaderboardEntry("u2", "USR#2", "Binh", null, 9000L, 1200L, "2026-11", 50),
        )
        val lbMe = com.tecymisut.player.model.LeaderboardEntry("me", "USR#ME", "Cal", null, 5000L, 4800L, "2026-12", 30)
        val rankedMonth = com.tecymisut.player.data.SocialClient.mergeAndRankLeaderboard(
            remote = lbRemote,
            selfEntry = lbMe,
            tab = com.tecymisut.player.model.LeaderboardTab.MONTH,
            currentMonth = "2026-12",
        )
        assertEquals(listOf("me", "u1", "u2"), rankedMonth.map { it.userId })
        val rankedAll = com.tecymisut.player.data.SocialClient.mergeAndRankLeaderboard(
            remote = lbRemote,
            selfEntry = lbMe,
            tab = com.tecymisut.player.model.LeaderboardTab.ALL,
            currentMonth = "2026-12",
        )
        assertEquals(listOf("u2", "u1", "me"), rankedAll.map { it.userId })
        val rankedFriends = com.tecymisut.player.data.SocialClient.mergeAndRankLeaderboard(
            remote = lbRemote,
            selfEntry = lbMe,
            tab = com.tecymisut.player.model.LeaderboardTab.FRIENDS,
            acceptedFriendIds = setOf("u1"),
            currentMonth = "2026-12",
        )
        assertEquals(listOf("u1", "me"), rankedFriends.map { it.userId })

        // Kiểm tra bỏ bài khỏi playlist CHỈ gỡ khỏi playlist, tuyệt đối không cho vào danh sách không yêu thích (disliked)
        val tSample = Track("vid1", "Nhạc Chill", "Artist")
        val tKeep = Track("vid2", "Nhạc Hay", "Artist 2")
        val plSnap = LibrarySnapshot(
            playlists = listOf(com.tecymisut.player.model.UserPlaylist("pl1", "Chill Đêm", listOf(tSample, tKeep))),
            disliked = emptyList(),
        )
        val afterRemove = LibraryStore.removeTrackFromPlaylistSnapshot(plSnap, "pl1", "vid1")
        assertEquals(listOf("vid2"), afterRemove.playlists.first().tracks.map { it.id })
        assertEquals(0, afterRemove.disliked.size)

        // Gộp playlist cục bộ + cloud giữ nguyên bản cục bộ khi trùng ID và không mất playlist mới tạo
        val mergedPls = LibraryStore.mergePlaylists(
            local = listOf(com.tecymisut.player.model.UserPlaylist("pl1", "Chill Mới", listOf(tKeep))),
            cloud = listOf(
                com.tecymisut.player.model.UserPlaylist("pl1", "Chill Cũ", listOf(tSample, tKeep)),
                com.tecymisut.player.model.UserPlaylist("pl2", "Rap Việt", listOf(tSample)),
            ),
        )
        assertEquals(listOf("pl1", "pl2"), mergedPls.map { it.id })
        assertEquals("Chill Mới", mergedPls.first().name)
        assertEquals(listOf("vid2"), mergedPls.first().tracks.map { it.id })

        // Khi đang phát Playlist / Danh sách yêu thích: hết bài cuối phải quay vòng trong danh sách, không nhảy ra ngoài
        assertEquals(0, com.tecymisut.player.player.PlayerController.pickNextIndexInLockedList(2, listOf(0, 1, 2), shuffle = false))
        assertEquals(2, com.tecymisut.player.player.PlayerController.pickNextIndexInLockedList(1, listOf(0, 1, 2), shuffle = false))
        val shufNext = com.tecymisut.player.player.PlayerController.pickNextIndexInLockedList(2, listOf(0, 1, 2), shuffle = true)
        assertTrue(shufNext == 0 || shufNext == 1)

        // Chuẩn hoá tên bài + nghệ sĩ kiểu MV YouTube Việt & chọn ứng viên lyrics khớp thời lượng nhất
        val norm1 = LyricsClient.normalizeTitleAndArtist(
            "tlinh - nếu lúc đó (ft. 2pillz) | OFFICIAL MV",
            "tlinh Official",
        )
        assertEquals("nếu lúc đó", norm1.title)
        assertEquals("tlinh", norm1.artist)
        assertEquals("neu luc do", LyricsClient.foldAscii(norm1.title))

        val candidates = org.json.JSONArray()
            .put(org.json.JSONObject().put("trackName", "nếu lúc đó").put("artistName", "tlinh").put("duration", 300.0).put("syncedLyrics", "[00:40.00]Bản MV lệch intro"))
            .put(org.json.JSONObject().put("trackName", "nếu lúc đó").put("artistName", "tlinh").put("duration", 242.0).put("syncedLyrics", "[00:12.00]Bản khớp nhịp"))
        val picked = LyricsClient.pickBestCandidate(candidates, "nếu lúc đó", "tlinh", 241)
        assertEquals("Bản khớp nhịp", picked?.lines?.firstOrNull()?.text)

        // Chặn tuyệt đối lỗi lộn lời sang bài khác (trùng chữ ngắn, khác ca sĩ, lệch thời lượng)
        val wrongEm = org.json.JSONArray()
            .put(org.json.JSONObject().put("trackName", "Em Beihold - Numb Little Bug").put("artistName", "Em Beihold").put("duration", 169.0).put("syncedLyrics", "[00:05.00]Wrong English lyrics"))
        assertEquals(null, LyricsClient.pickBestCandidate(wrongEm, "Em", "Kiddi", 170))

        val wrongArtist = org.json.JSONArray()
            .put(org.json.JSONObject().put("trackName", "Hoang Tưởng Đêm Khuya (Theme Song From Quỷ Nhập Tràng)").put("artistName", "Nguyễn Đình").put("duration", 170.0).put("syncedLyrics", "[00:05.00]Lời phim khác"))
            .put(org.json.JSONObject().put("trackName", "Đêm Khuya").put("artistName", "Ca Sĩ Khác").put("duration", 175.0).put("syncedLyrics", "[00:05.00]Lời người khác"))
        assertEquals(null, LyricsClient.pickBestCandidate(wrongArtist, "Đêm Khuya", "Lil Liem", 175))

        val wrongDuration = org.json.JSONArray()
            .put(org.json.JSONObject().put("trackName", "Không Thể Say").put("artistName", "HIEUTHUHAI").put("duration", 39.0).put("syncedLyrics", "[00:05.00]Interlude ngắn"))
        assertEquals(null, LyricsClient.pickBestCandidate(wrongDuration, "Không Thể Say", "HIEUTHUHAI", 228))

        val rightPunct = org.json.JSONArray()
            .put(org.json.JSONObject().put("trackName", "HIEUTHUHAI - Không Thể Say (prod. by Kewtiie) [Official Lyric Video]").put("artistName", "HIEUTHUHAI").put("duration", 228.0).put("syncedLyrics", "[00:10.00]Đúng bài rồi"))
        assertEquals("Đúng bài rồi", LyricsClient.pickBestCandidate(rightPunct, "Không Thể Say", "HIEUTHUHAI", 228)?.lines?.firstOrNull()?.text)

        val rightCompactArtist = org.json.JSONArray()
            .put(org.json.JSONObject().put("trackName", "Nơi Này Có Anh").put("artistName", "Son Tung MTP").put("duration", 260.0).put("syncedLyrics", "[00:12.00]Em là ai"))
        assertEquals("Em là ai", LyricsClient.pickBestCandidate(rightCompactArtist, "Nơi Này Có Anh", "Sơn Tùng M-TP", 260)?.lines?.firstOrNull()?.text)

        assertTrue("R&B Việt" in com.tecymisut.player.model.GENRE_QUERIES)
        assertTrue("Bolero & Trữ Tình" in com.tecymisut.player.model.GENRE_QUERIES)

        // Đồng bộ lịch sử & thời gian nghe YouTube (3-scheme SAPISIDHASH + dataSyncId + rt + watchtime URL)
        assertEquals("abc123/xyz", YouTubeWatchSync.extractSapisid("HSID=1; SAPISID=abc123/xyz; SID=2"))
        val hash = YouTubeWatchSync.buildSapisidHash("test_sapisid", "https://music.youtube.com", 1700000000L)
        assertTrue(hash.startsWith("SAPISIDHASH 1700000000_") && hash.length == "SAPISIDHASH 1700000000_".length + 40)
        val multiAuth = YouTubeWatchSync.buildMultiSapisidAuth(
            "SAPISID=base_val; __Secure-1PAPISID=p1_val; __Secure-3PAPISID=p3_val",
            "https://music.youtube.com",
            1700000000L,
        )
        assertTrue(multiAuth.contains("SAPISIDHASH 1700000000_"))
        assertTrue(multiAuth.contains("SAPISID1PHASH 1700000000_"))
        assertTrue(multiAuth.contains("SAPISID3PHASH 1700000000_"))
        assertEquals("10987654321", YouTubeWatchSync.normalizeDataSyncId("10987654321||0"))
        assertTrue(YouTubeWatchSync.isYouTubeVideoId("dQw4w9WgXcQ"))
        assertEquals(false, YouTubeWatchSync.isYouTubeVideoId("local_12345"))
        val pbUrl = YouTubeWatchSync.buildPlaybackUrl(
            baseUrl = YouTubeWatchSync.normalizeStatsHost("https://s.youtube.com/api/stats/playback?docid=dQw4w9WgXcQ&len=214"),
            cpn = "AbCdEfGhIjKlMnOp",
            durationSec = 214,
            rtSec = 0.6f,
        )
        assertTrue(pbUrl.startsWith("https://www.youtube.com/api/stats/playback?"))
        assertTrue(pbUrl.contains("cmt=0.000&rt=0.600"))
        assertEquals(1, Regex("len=").findAll(pbUrl).count())
        val ptUrl = YouTubeWatchSync.buildPtrackingUrl(
            baseUrl = "https://www.youtube.com/ptracking?ei=abc&plid=xyz",
            videoId = "dQw4w9WgXcQ",
            cpn = "AbCdEfGhIjKlMnOp",
        )
        assertTrue(ptUrl.contains("html5=1&video_id=dQw4w9WgXcQ&cpn=AbCdEfGhIjKlMnOp"))
        val wtUrl = YouTubeWatchSync.buildWatchtimeUrl(
            baseUrl = YouTubeWatchSync.normalizeStatsHost("https://s.youtube.com/api/stats/watchtime?docid=dQw4w9WgXcQ"),
            cpn = "AbCdEfGhIjKlMnOp",
            startSec = 0f,
            endSec = 30.5f,
            durationSec = 212,
            playing = true,
            rtSec = 31.0f,
        )
        assertTrue(wtUrl.startsWith("https://www.youtube.com/api/stats/watchtime?"))
        assertTrue(wtUrl.contains("st=0.000&et=30.500&cmt=30.500&rt=31.000&len=212&state=playing"))

        // Trích playbackTracking + LOGGED_IN trực tiếp từ HTML https://www.youtube.com/watch?v=...
        val sampleWatchHtml = """
            "LOGGED_IN":true,"INNERTUBE_CLIENT_VERSION":"2.20261203.03.00","VISITOR_DATA":"CgtTestVis",
            "videostatsPlaybackUrl":{"baseUrl":"https://s.youtube.com/api/stats/playback?docid=FN7ALfpGxiI\u0026ei=e1\u0026len=279"},
            "videostatsWatchtimeUrl":{"baseUrl":"https://s.youtube.com/api/stats/watchtime?docid=FN7ALfpGxiI\u0026ei=e1\u0026len=279"},
            "ptrackingUrl":{"baseUrl":"https://www.youtube.com/ptracking?ei=e1\u0026plid=p1"}
        """.trimIndent()
        val parsedWatch = YouTubeWatchSync.parseWatchPageTracking(sampleWatchHtml)
        assertEquals(true, parsedWatch?.loggedIn)
        assertEquals("2.20261203.03.00", parsedWatch?.clientVersion)
        assertEquals("CgtTestVis", parsedWatch?.visitorData)
        assertEquals("https://s.youtube.com/api/stats/playback?docid=FN7ALfpGxiI&ei=e1&len=279", parsedWatch?.playbackUrl)
        assertEquals("https://www.youtube.com/ptracking?ei=e1&plid=p1", parsedWatch?.ptrackingUrl)
        val expiredWatch = YouTubeWatchSync.parseWatchPageTracking("""{"LOGGED_IN":false}""")
        assertEquals(false, expiredWatch?.loggedIn)

        // Kiểm tra đọc thẻ Kết quả hàng đầu (musicCardShelfRenderer) + tìm video YouTube thường (videoRenderer) + gộp xen kẽ
        val cardShelfJson = JSONObject(
            """
            {
              "musicCardShelfRenderer": {
                "title": { "runs": [{ "text": "Cắt Đôi Nỗi Sầu (Lofi Ver)" }] },
                "subtitle": { "runs": [{ "text": "Video" }, { "text": " • " }, { "text": "NH4T Lofi" }, { "text": " • " }, { "text": "3:02" }] },
                "onTap": { "watchEndpoint": { "videoId": "dpUiDBQN06c" } }
              }
            }
            """.trimIndent()
        )
        val cardTracks = InnerTubeClient.parseTracksFromNode(cardShelfJson)
        assertEquals(1, cardTracks.size)
        assertEquals("dpUiDBQN06c", cardTracks.first().id)
        assertEquals("NH4T Lofi", cardTracks.first().artist)
        assertEquals(182, cardTracks.first().durationSec)

        val ytWebSearchJson = JSONObject(
            """
            {
              "contents": [
                {
                  "videoRenderer": {
                    "videoId": "8HcXhiUx8Fg",
                    "title": { "runs": [{ "text": "0.1 in the end - KIDDI (Slowed)" }] },
                    "ownerText": { "runs": [{ "text": "KIDDI Official" }] },
                    "lengthText": { "simpleText": "2:45" }
                  }
                },
                {
                  "videoRenderer": {
                    "videoId": "live1234567",
                    "title": { "runs": [{ "text": "24/7 Lofi Livestream" }] },
                    "ownerText": { "runs": [{ "text": "Lofi Girl" }] }
                  }
                }
              ]
            }
            """.trimIndent()
        )
        val ytWebTracks = InnerTubeClient.parseYouTubeVideoRenderers(ytWebSearchJson)
        assertEquals(1, ytWebTracks.size)
        assertEquals("8HcXhiUx8Fg", ytWebTracks.first().id)
        assertEquals("KIDDI Official", ytWebTracks.first().artist)
        assertEquals(165, ytWebTracks.first().durationSec)

        val mergedSearch = InnerTubeClient.mergeSearchResults(
            ytmAll = listOf(Track("top1", "Top", "A")),
            ytmSongs = listOf(Track("song1", "S1", "A"), Track("song2", "S2", "A")),
            ytVideos = listOf(Track("vidA", "V1", "B"), Track("song1", "S1 dup", "A")),
        )
        assertEquals(listOf("top1", "song1", "vidA", "song2"), mergedSearch.map { it.id })
        val mergedCk = YouTubeWatchSync.mergeCookies("SID=1; SAPISID=old", "SAPISID=new; HSID=2")
        assertEquals("new", YouTubeWatchSync.extractSapisid(mergedCk))
        assertTrue(YouTubeWatchSync.isValidSpotifyCookie("sp_dc=AQD123; sp_t=xyz"))
        assertEquals(false, YouTubeWatchSync.isValidSpotifyCookie("foo=bar"))

        // Chống nhảy bài kép / bài cũ kích STATE_ENDED khi đang nạp bài mới trong playlist
        assertTrue(com.tecymisut.player.player.PlayerController.shouldHandleTrackEnd(null, "vid1", "vid1", null))
        assertEquals(false, com.tecymisut.player.player.PlayerController.shouldHandleTrackEnd("vid2", "vid1", "vid2", null))
        assertEquals(false, com.tecymisut.player.player.PlayerController.shouldHandleTrackEnd(null, "vid1", "vid2", null))
        assertEquals(false, com.tecymisut.player.player.PlayerController.shouldHandleTrackEnd(null, "vid1", "vid1", "vid1"))

        // Ưu tiên IPv4 trước IPv6 cho DNS (chống treo 15s IPv6 trên CDN googlevideo VN) + lập lịch prefetch 2 bài (trộn bài & quay vòng cuối playlist)
        val ipv6 = java.net.InetAddress.getByName("2405:4800:100:1c::c")
        val ipv4 = java.net.InetAddress.getByName("42.119.210.204")
        val sortedAddrs = InnerTubeClient.sortAddressesIpv4First(listOf(ipv6, ipv4))
        assertEquals(ipv4, sortedAddrs.first())
        assertEquals(ipv6, sortedAddrs.last())
        assertEquals(
            listOf(0, 1),
            com.tecymisut.player.player.PlayerController.planUpcomingIndices(2, listOf(0, 1, 2), shuffle = false, lockedList = true, plannedShuffleIndex = null),
        )
        assertEquals(
            listOf(4, 2),
            com.tecymisut.player.player.PlayerController.planUpcomingIndices(1, listOf(0, 1, 2, 3, 4), shuffle = true, lockedList = true, plannedShuffleIndex = 4),
        )

        // Giới hạn 200 bài cho Playlist & Tuyển tập + trích continuation token phân trang YouTube + bỏ bài không thích khỏi Tuyển tập
        assertEquals(200, LibraryStore.MAX_PLAYLIST_TRACKS)
        assertEquals(200, LibraryStore.MAX_COLLECTION_TRACKS)
        assertEquals(200, PlatformImporter.MAX_IMPORT_TRACKS)
        val contSample = JSONObject("""{"continuations":[{"nextContinuationData":{"continuation":"4qmFsgI0EhhWTFBMNGZHU0kxcERKbjZwdUpkc2VIMg"}}]}""")
        assertEquals("4qmFsgI0EhhWTFBMNGZHU0kxcERKbjZwdUpkc2VIMg", InnerTubeClient.extractContinuationToken(contSample))
        val colSnap = LibrarySnapshot(
            linkedCollections = listOf(
                LinkedCollection("SPOTIFY", "Chill Mix", "https://open.spotify.com/playlist/1", listOf(tSample, tKeep)),
                LinkedCollection("YOUTUBE_MUSIC", "YT Mix", "https://music.youtube.com/playlist?list=PL1", listOf(tSample)),
            )
        )
        val afterColRemove = LibraryStore.removeTrackFromCollectionSnapshot(colSnap, "https://open.spotify.com/playlist/1", "vid1")
        assertEquals(listOf("vid2"), afterColRemove.linkedCollections[0].tracks.map { it.id })
        assertEquals(listOf("vid1"), afterColRemove.linkedCollections[1].tracks.map { it.id })

        // Recap theo từng tháng & từng năm cụ thể (giống YT Music Recap & Spotify Wrapped)
        val oct1 = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 10, 23, 0, 0) }.timeInMillis
        val oct2 = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 11, 23, 30, 0) }.timeInMillis
        val nov1 = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 5, 9, 0, 0) }.timeInMillis
        val recapEvents = listOf(
            ListenEvent("t1", "Đêm Khuya", "tlinh", "https://img/t1", oct1, 240, completed = true),
            ListenEvent("t1", "Đêm Khuya", "tlinh", "https://img/t1", oct2, 240, completed = true),
            ListenEvent("t2", "Sáng Sớm", "Wren Evans", "https://img/t2", nov1, 180, completed = true),
        )
        val months = LibraryStore.availableRecapMonths(recapEvents, nov1)
        assertEquals(listOf("Tháng 11/2026", "Tháng 10/2026"), months.map { it.label })
        val octRecap = LibraryStore.buildRecap(recapEvents, RecapPeriod.MONTH, nov1, targetYear = 2026, targetMonth = 10)
        assertEquals("Tháng 10/2026", octRecap.periodLabel)
        assertEquals(2, octRecap.activeDays)
        assertEquals(2, octRecap.longestStreakDays)
        assertEquals(23, octRecap.peakHour)
        assertEquals(7, octRecap.breakdownLabels.size)
        assertEquals("https://img/t1", octRecap.topArtists.first().thumbUrl)
        assertTrue(octRecap.personaTitle.isNotBlank())
        val yr2026 = LibraryStore.buildRecap(recapEvents, RecapPeriod.YEAR, nov1, targetYear = 2026)
        assertEquals("Năm 2026", yr2026.periodLabel)
        assertEquals(12, yr2026.breakdownLabels.size)
        assertEquals(480, yr2026.breakdownSeconds[9]) // Tháng 10 = index 9
        assertEquals(180, yr2026.breakdownSeconds[10]) // Tháng 11 = index 10

        assertTrue(PlatformImporter.isValidPlatformUrl(MusicPlatform.YOUTUBE_MUSIC, "https://music.youtube.com/playlist?list=PL1234567890abcdef"))
        assertEquals("PL1234567890abcdef", PlatformImporter.extractYouTubePlaylistId("https://music.youtube.com/playlist?list=PL1234567890abcdef&si=xyz"))
        assertTrue(PlatformImporter.isValidPlatformUrl(MusicPlatform.SPOTIFY, "https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M"))
        assertEquals("playlist/37i9dQZF1DXcBWIGoYBM5M", PlatformImporter.extractSpotifyPath("https://open.spotify.com/intl-vi/playlist/37i9dQZF1DXcBWIGoYBM5M?si=1"))
        assertEquals(false, PlatformImporter.isValidPlatformUrl(MusicPlatform.SPOTIFY, "https://example.com/nope"))

        val guest = LibraryStore.generateGuestName()
        assertTrue(Regex("^user\\d{8}$").matches(guest))

        // Hỗ trợ lưu nhiều album/playlist + cấu hình xoay ngang (Chỉ Đĩa & Lyrics + đổi bên)
        val snap = LibrarySnapshot(
            linkedCollections = listOf(
                LinkedCollection("SPOTIFY", "Album A", "https://open.spotify.com/album/1", listOf(Track("t1", "Song 1", "A"))),
                LinkedCollection("SPOTIFY", "Album B", "https://open.spotify.com/album/2", listOf(Track("t2", "Song 2", "B"))),
            ),
            profile = UserProfile(
                landscapeStyle = LandscapePlayerStyle.MINIMAL_ZEN,
                landscapeLyricsOnLeft = true,
                smoothEndFade = false,
                avatarFrame = com.tecymisut.player.model.AvatarFrame.GOLD_ROYAL,
                nameEffect = com.tecymisut.player.model.NameEffect.CYBER,
                selectedTitleId = com.tecymisut.player.model.ProfileTitle.NIGHT_OWL.id,
            ),
        )
        val decoded = LibraryStore.decodeSnapshot(LibraryStore.encodeSnapshot(snap))
        assertEquals(2, decoded.linkedCollections.size)
        assertEquals(listOf("Album A", "Album B"), decoded.linkedCollections.map { it.title })
        assertEquals(LandscapePlayerStyle.MINIMAL_ZEN, decoded.profile.landscapeStyle)
        assertTrue(decoded.profile.landscapeLyricsOnLeft)
        assertEquals(false, decoded.profile.smoothEndFade)
        assertEquals(com.tecymisut.player.model.AvatarFrame.GOLD_ROYAL, decoded.profile.avatarFrame)
        assertEquals(com.tecymisut.player.model.NameEffect.CYBER, decoded.profile.nameEffect)
        assertEquals(com.tecymisut.player.model.ProfileTitle.NIGHT_OWL.id, decoded.profile.selectedTitleId)

        // Khung AVT, hiệu ứng tên, 26 danh hiệu (gồm 3 siêu danh hiệu + thể loại), nhiệm vụ Gem & hồ sơ công khai + Chat chỉ chia sẻ nhạc
        assertTrue(com.tecymisut.player.model.AvatarFrame.EMERALD_NEON.isUnlocked(0))
        assertEquals(false, com.tecymisut.player.model.AvatarFrame.GOLD_ROYAL.isUnlocked(120 * 60))
        assertTrue(com.tecymisut.player.model.AvatarFrame.GOLD_ROYAL.isUnlocked(180 * 60))
        assertEquals(false, com.tecymisut.player.model.AvatarFrame.HADES_FLAME.isUnlocked(999_999))
        assertTrue(com.tecymisut.player.model.AvatarFrame.HADES_FLAME.isUnlocked(0, setOf("HADES_FLAME")))
        assertEquals(false, com.tecymisut.player.model.NameEffect.PRISMATIC_GOD_NAME.isUnlocked(999_999))
        assertTrue(com.tecymisut.player.model.NameEffect.PRISMATIC_GOD_NAME.isUnlocked(0, setOf("PRISMATIC_GOD_NAME")))

        val titles = com.tecymisut.player.model.ProfileCosmetics.unlockedTitles(
            totalListenSec = 35 * 3600,
            morningSeconds = 6 * 3600,
            nightSeconds = 6 * 3600,
            maxSingleTrackPlays = 32,
            uniqueTracks = 105,
            maxArtistPlays = 55,
            likedCount = 65,
            collectionCount = 2,
            longestStreakDays = 15,
            profileLikesGiven = 20,
            musicChatsSent = 20,
            communityUploads = 100,
            controlledWeekSlot = true,
            genreCounts = mapOf(com.tecymisut.player.model.ProfileTitle.GENRE_RAP to 22),
        )
        assertTrue(com.tecymisut.player.model.ProfileTitle.NEWBIE in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.MUSIC_LOVER in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.GRINDER in titles)
        assertEquals(false, com.tecymisut.player.model.ProfileTitle.LEGEND in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.NIGHT_OWL in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.EARLY_BIRD in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.LOYAL_HEART in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.EXPLORER in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.SUPER_FAN in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.COLLECTOR in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.STREAK_MASTER in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.SOCIAL_STAR in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.GENRE_RAP in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.TIME_CONTROLLER in titles)
        assertTrue(com.tecymisut.player.model.ProfileTitle.MUSIC_WIZARD in titles)
        assertEquals(false, com.tecymisut.player.model.ProfileTitle.MUSIC_IS_LIFE in titles)

        // Kiểm tra chính xác siêu danh hiệu "Kẻ Kiểm Soát Thời Gian": 7 ngày liền nghe cố định buổi chiều, lọt khung giờ khác ≤ 10% vẫn tính; >10% bị loại
        val baseCal = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 1, 14, 0, 0); set(Calendar.MILLISECOND, 0) }
        val controlledEvents = mutableListOf<ListenEvent>()
        for (d in 0 until 7) {
            val aft = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, d); set(Calendar.HOUR_OF_DAY, 15) }.timeInMillis
            val eve = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, d); set(Calendar.HOUR_OF_DAY, 20) }.timeInMillis
            controlledEvents += ListenEvent("t$d", "Rap Chill $d", "MCK", null, aft, 950, true) // 95% buổi chiều
            controlledEvents += ListenEvent("e$d", "Late $d", "MCK", null, eve, 50, true)      // 5% buổi tối (≤ 10%)
        }
        assertTrue(com.tecymisut.player.model.ProfileCosmetics.hasControlledTimeSlotForWeek(controlledEvents))
        val brokenEvents = controlledEvents.toMutableList().apply {
            val day3Night = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 3); set(Calendar.HOUR_OF_DAY, 23) }.timeInMillis
            add(ListenEvent("brk", "Break", "MCK", null, day3Night, 250, true)) // làm ngày 3 vượt >10% ngoài buổi chiều
        }
        assertEquals(false, com.tecymisut.player.model.ProfileCosmetics.hasControlledTimeSlotForWeek(brokenEvents))

        // Kiểm tra Nhiệm vụ ngày (10p..60p tối đa 60p/ngày) & Nhiệm vụ tuần (30..200 Gem)
        val dayNow = (baseCal.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 16) }.timeInMillis
        val todayEvents = listOf(ListenEvent("x1", "Song 1", "tlinh", null, dayNow, 4500, true)) // 75p -> cap 60p
        assertEquals(60, com.tecymisut.player.model.QuestEngine.todayListenMinutesCapped(todayEvents, dayNow))
        val dailyQs = com.tecymisut.player.model.QuestEngine.evaluateDailyQuests(todayEvents, com.tecymisut.player.model.ProfileEconomy(), dayNow)
        assertEquals(6, dailyQs.count { it.claimKey.contains(":listen_") && it.completed })
        assertTrue(dailyQs.all { it.gemReward in 30..200 })
        val weeklyQs = com.tecymisut.player.model.QuestEngine.evaluateWeeklyQuests(todayEvents, com.tecymisut.player.model.ProfileEconomy(), dayNow)
        assertTrue(weeklyQs.all { it.gemReward in 30..200 })

        // Round-trip lưu ProfileEconomy (Gem, khung đã mua, danh hiệu đã nhận, số bài đăng cộng đồng)
        val ecoSnap = snap.copy(
            profile = snap.profile.copy(
                economy = com.tecymisut.player.model.ProfileEconomy(
                    gems = 1350,
                    ownedFrames = setOf("HADES_FLAME", "CHRONO_MASTER"),
                    ownedNameEffects = setOf("HELLFIRE_NAME"),
                    claimedTitleIds = setOf("newbie", "time_controller"),
                    likedProfileIds = setOf("u1", "u2"),
                    communityUploadCount = 42,
                )
            )
        )
        val ecoDec = LibraryStore.decodeSnapshot(LibraryStore.encodeSnapshot(ecoSnap)).profile.economy
        assertEquals(1350, ecoDec.gems)
        assertTrue("HADES_FLAME" in ecoDec.ownedFrames)
        assertTrue("HELLFIRE_NAME" in ecoDec.ownedNameEffects)
        assertTrue("time_controller" in ecoDec.claimedTitleIds)
        assertEquals(42, ecoDec.communityUploadCount)

        // AppUpdater đọc releaseNotes từ GitHub release body
        val relJson = JSONObject("""{"tag_name":"native-build-56","body":"### Có gì mới\n- Cửa hàng Gem","assets":[{"name":"Tecymisut.apk","browser_download_url":"https://example.com/a.apk","size":4500000}]}""")
        val relInfo = AppUpdater.parseLatestRelease(relJson)
        assertTrue(relInfo != null && relInfo.releaseNotes.contains("Cửa hàng Gem"))

        val showcase = com.tecymisut.player.model.PublicProfileShowcase(
            userId = "u123",
            friendCode = "USR#U123",
            displayName = "Cal",
            avatarUrl = "https://img/a.jpg",
            cardColorHex = 0xFF281B3E,
            avatarFrame = com.tecymisut.player.model.AvatarFrame.HADES_FLAME,
            nameEffect = com.tecymisut.player.model.NameEffect.HELLFIRE_NAME,
            titleId = com.tecymisut.player.model.ProfileTitle.TIME_CONTROLLER.id,
            totalSeconds = 40_000L,
            monthSeconds = 12_000L,
            totalPlays = 95,
            topTracks = listOf(com.tecymisut.player.model.TrackStat("t1", "Đêm Khuya", "tlinh", "https://img/t1", 12, 2800)),
            topArtists = listOf(com.tecymisut.player.model.ArtistStat("tlinh", 18, 4200, "https://img/t1")),
        )
        val scJson = SocialClient.encodePublicProfileShowcase(showcase)
        val scDecoded = SocialClient.decodePublicProfileShowcase("u123", "USR#U123", "Cal", null, scJson)
        assertEquals(com.tecymisut.player.model.AvatarFrame.HADES_FLAME, scDecoded.avatarFrame)
        assertEquals(com.tecymisut.player.model.NameEffect.HELLFIRE_NAME, scDecoded.nameEffect)
        assertEquals(com.tecymisut.player.model.ProfileTitle.TIME_CONTROLLER.id, scDecoded.titleId)
        assertEquals(0xFF281B3E, scDecoded.cardColorHex)
        assertEquals(1, scDecoded.topTracks.size)
        assertEquals("Đêm Khuya", scDecoded.topTracks.first().title)
        assertEquals(1, scDecoded.topArtists.size)
        assertEquals("tlinh", scDecoded.topArtists.first().artist)
        assertEquals(SocialClient.showcaseFingerprint(showcase), SocialClient.showcaseFingerprint(scDecoded))

        val chatArr = org.json.JSONArray(
            """[
                {"id":"p1","sender_id":"u1","receiver_id":"__profile__","item_kind":"profile_showcase","title":"Cal","subtitle":"","note":"fp_1","payload":{"avatarFrame":"GOLD_ROYAL"},"created_at":"2026-12-07T00:00:00Z"},
                {"id":"l1","sender_id":"u1","receiver_id":"u2","item_kind":"profile_like","title":"like","subtitle":"","note":"","payload":{"like":true},"created_at":"2026-12-07T00:02:00Z"},
                {"id":"m1","sender_id":"u1","receiver_id":"u2","sender_name":"Cal","item_kind":"bài hát","title":"Đêm Khuya","subtitle":"tlinh","note":"🌙 Đêm khuya","payload":{"tracks":[{"id":"t1","title":"Đêm Khuya","artist":"tlinh","durationSec":200,"source":"YOUTUBE"}]},"created_at":"2026-12-07T00:05:00Z"}
            ]"""
        )
        val parsedChat = SocialClient.parseMusicChatRows(chatArr)
        assertEquals(1, parsedChat.size)
        assertEquals("m1", parsedChat.first().id)
        assertEquals("🌙 Đêm khuya", parsedChat.first().note)
        assertEquals("t1", parsedChat.first().tracks.first().id)

        // Đồng bộ 2 điện thoại cùng 1 tài khoản (không bắt nhận lại danh hiệu / không mất khung đã trang bị / không lệch Gem)
        val phoneA = LibrarySnapshot(
            profile = UserProfile(
                name = "Cal VIP",
                avatarPath = "https://cdn/avatars/u1.jpg",
                profileCardColorHex = 0xFF281B3E,
                avatarFrame = com.tecymisut.player.model.AvatarFrame.HADES_FLAME,
                nameEffect = com.tecymisut.player.model.NameEffect.HELLFIRE_NAME,
                selectedTitleId = com.tecymisut.player.model.ProfileTitle.GRINDER.id,
                profileUpdatedAtMs = 2_000L,
                economy = com.tecymisut.player.model.ProfileEconomy(
                    gems = 150,
                    ownedFrames = setOf("HADES_FLAME", "GOLD_ROYAL"),
                    ownedNameEffects = setOf("HELLFIRE_NAME"),
                    claimedTitleIds = setOf("newbie", "grinder"),
                    notifiedTitleIds = setOf("newbie", "grinder"),
                    claimedQuestKeys = setOf("d:2026-12-07:listen_10"),
                    dailyDateKey = "2026-12-07",
                    dailyLikes = 3,
                    updatedAtMs = 2_000L,
                ),
            )
        )
        // Trường hợp 1: Máy B mới đăng nhập (rỗng) → nhận đủ 100% khung, hiệu ứng, danh hiệu, Gem của Máy A
        val freshPhoneB = LibrarySnapshot(profile = UserProfile(joinedAtMs = 5_000L))
        val syncedFreshB = LibraryStore.mergeSnapshots(freshPhoneB, phoneA)
        assertEquals("Cal VIP", syncedFreshB.profile.name)
        assertEquals(com.tecymisut.player.model.AvatarFrame.HADES_FLAME, syncedFreshB.profile.avatarFrame)
        assertEquals(com.tecymisut.player.model.NameEffect.HELLFIRE_NAME, syncedFreshB.profile.nameEffect)
        assertEquals(com.tecymisut.player.model.ProfileTitle.GRINDER.id, syncedFreshB.profile.selectedTitleId)
        assertEquals(0xFF281B3E, syncedFreshB.profile.profileCardColorHex)
        assertEquals(150, syncedFreshB.profile.economy.gems)
        assertTrue("grinder" in syncedFreshB.profile.economy.claimedTitleIds)
        assertTrue("HADES_FLAME" in syncedFreshB.profile.economy.ownedFrames)

        // Trường hợp 2: Máy B từng trang bị khung cũ EMERALD_NEON & có 1.200 Gem trước khi Máy A mua HADES_FLAME (còn 150 Gem)
        // → Khi đồng bộ, Máy B phải chuyển sang HADES_FLAME, danh hiệu GRINDER và giữ đúng 150 Gem (không cộng lại Gem đã tiêu!)
        val stalePhoneB = LibrarySnapshot(
            profile = UserProfile(
                name = "Cal Old",
                avatarFrame = com.tecymisut.player.model.AvatarFrame.EMERALD_NEON,
                nameEffect = com.tecymisut.player.model.NameEffect.EMERALD,
                selectedTitleId = com.tecymisut.player.model.ProfileTitle.MUSIC_LOVER.id,
                profileUpdatedAtMs = 1_000L,
                economy = com.tecymisut.player.model.ProfileEconomy(
                    gems = 1200,
                    claimedTitleIds = setOf("newbie", "music_lover"),
                    updatedAtMs = 1_000L,
                ),
            )
        )
        val syncedStaleB = LibraryStore.mergeSnapshots(stalePhoneB, phoneA)
        assertEquals(com.tecymisut.player.model.AvatarFrame.HADES_FLAME, syncedStaleB.profile.avatarFrame)
        assertEquals(com.tecymisut.player.model.NameEffect.HELLFIRE_NAME, syncedStaleB.profile.nameEffect)
        assertEquals(com.tecymisut.player.model.ProfileTitle.GRINDER.id, syncedStaleB.profile.selectedTitleId)
        // Máy B có danh hiệu music_lover (+50 Gem) mà máy A chưa có -> giữ cả 2 danh hiệu và cộng đúng 50 Gem không mất thưởng!
        assertEquals(200, syncedStaleB.profile.economy.gems)
        assertTrue("music_lover" in syncedStaleB.profile.economy.claimedTitleIds)
        assertTrue("grinder" in syncedStaleB.profile.economy.claimedTitleIds)
        assertTrue("HADES_FLAME" in syncedStaleB.profile.economy.ownedFrames)

        // Showcase mirror trên tecymisut-social giữ đầy đủ profileUpdatedAtMs & economy
        val scWithEco = showcase.copy(profileUpdatedAtMs = 3_000L, economy = phoneA.profile.economy)
        val scEcoDecoded = SocialClient.decodePublicProfileShowcase("u123", "USR#U123", "Cal", null, SocialClient.encodePublicProfileShowcase(scWithEco))
        assertEquals(3_000L, scEcoDecoded.profileUpdatedAtMs)
        assertEquals(150, scEcoDecoded.economy?.gems)
        assertTrue("grinder" in (scEcoDecoded.economy?.claimedTitleIds ?: emptySet()))
    }

    @Test
    fun shuffleDeckVisitsEveryTrackExactlyOncePerCycleWithoutBackToBackRepeats() {
        val n = 30
        val ids = (0 until n).map { "track_$it" }
        val eligible = ids.indices.toList()
        val rng = kotlin.random.Random(20261209)
        val deck = ArrayDeque<String>()

        // Bắt đầu từ bài 0 (giả lập playTrack đã nạp n-1 bài còn lại vào deck)
        var cur = 0
        val initialRest = ids.drop(1).toMutableList().apply { shuffle(rng) }
        deck.addAll(initialRest)

        val cycle1 = mutableListOf(cur)
        repeat(n - 1) {
            val peeked = com.tecymisut.player.player.PlayerController.peekShuffleIndices(ids, cur, eligible, deck, ids[cur], maxCount = 2, rng = rng)
            val next = com.tecymisut.player.player.PlayerController.drawFromShuffleDeck(ids, cur, eligible, deck, ids[cur], consume = true, rng = rng)!!
            assertEquals("Prefetch phải khớp đúng bài tiếp theo của bộ bài trộn", peeked.first(), next)
            assertTrue("Không được lặp liền kề", next != cur)
            cycle1.add(next)
            cur = next
        }
        assertEquals("Vòng 1 phải phát trọn vẹn 100% bài không trùng", n, cycle1.toSet().size)

        // Vòng 2: phải phát lại đủ 30 bài đúng 1 lượt nữa và không trùng liền kề với bài cuối vòng 1
        val lastOfCycle1 = cur
        val cycle2 = mutableListOf<Int>()
        repeat(n) { step ->
            val next = com.tecymisut.player.player.PlayerController.drawFromShuffleDeck(ids, cur, eligible, deck, ids[cur], consume = true, rng = rng)!!
            if (step == 0) assertTrue("Bài đầu vòng 2 không được trùng bài cuối vòng 1", next != lastOfCycle1)
            assertTrue("Không được lặp liền kề ở vòng 2", next != cur)
            cycle2.add(next)
            cur = next
        }
        assertEquals("Vòng 2 phải phát trọn vẹn 100% bài không trùng", n, cycle2.toSet().size)
        val totalCounts = (cycle1 + cycle2).groupingBy { it }.eachCount()
        assertTrue("Sau 2 vòng mỗi bài phải xuất hiện đúng 2 lần", totalCounts.values.all { it == 2 })
    }

    @Test
    fun playbackStateRoundTripPreservesTrackQueueAndPosition() {
        val queue = (0 until 120).map { i ->
            Track(
                id = "vid_$i",
                title = "Bài hát $i",
                artist = "Nghệ sĩ $i",
                durationSec = 210,
                thumbUrl = "https://i.ytimg.com/vi/vid_$i/hqdefault.jpg",
                source = TrackSource.YOUTUBE,
            )
        }
        val cur = queue[75]
        val raw = com.tecymisut.player.player.PlayerController.encodePlaybackStateJson(
            currentTrack = cur,
            queue = queue,
            currentIndex = 75,
            positionMs = 123_456L,
            durationMs = 210_000L,
            shuffle = true,
            repeatMode = com.tecymisut.player.player.RepeatMode.ALL,
            queueOrigin = com.tecymisut.player.player.QueueOrigin.PLAYLIST,
            queueLabel = "Top 50 Nghe Nhiều",
        )
        val decoded = com.tecymisut.player.player.PlayerController.decodePlaybackStateJson(raw)
        assertTrue(decoded != null)
        assertEquals("vid_75", decoded!!.currentTrack.id)
        assertEquals(123_456L, decoded.positionMs)
        assertEquals(210_000L, decoded.durationMs)
        assertEquals(true, decoded.shuffle)
        assertEquals(com.tecymisut.player.player.RepeatMode.ALL, decoded.repeatMode)
        assertEquals(com.tecymisut.player.player.QueueOrigin.PLAYLIST, decoded.queueOrigin)
        assertEquals("Top 50 Nghe Nhiều", decoded.queueLabel)
        assertEquals(100, decoded.queue.size)
        assertEquals("vid_75", decoded.queue[decoded.currentIndex].id)
    }

    @Test
    fun fullHistoryBackfillsFromListenEventsAndAutoTopMixRanksTop50() {
        val now = 1_800_000_000_000L
        val recentTracks = (0 until 10).map { i ->
            Track(id = "rec_$i", title = "Recent $i", artist = "Artist R", durationSec = 200)
        }
        val disliked = listOf(Track(id = "dis_1", title = "Disliked", artist = "X"))
        // Tạo 65 bài khác nhau trong listenEvents (nhiều hơn mốc 50 để kiểm tra cắt đúng Top 50 và thứ hạng)
        val events = mutableListOf<com.tecymisut.player.model.ListenEvent>()
        for (i in 0 until 65) {
            val plays = when (i) {
                42 -> 18 // Bài nghe nhiều nhất phải đứng #1
                7 -> 12  // Bài nghe nhiều nhì phải đứng #2
                else -> (i % 5) + 1
            }
            repeat(plays) { k ->
                events.add(
                    com.tecymisut.player.model.ListenEvent(
                        trackId = "ev_$i",
                        title = "Song $i",
                        artist = "Artist $i",
                        thumbUrl = null,
                        timestampMs = now - (i * 60_000L) - k * 1_000L,
                        listenedSec = 190,
                        completed = true,
                    )
                )
            }
        }
        // Thêm sự kiện của bài bị Dislike để kiểm tra phải bị loại khỏi cả History & Top 50
        events.add(
            com.tecymisut.player.model.ListenEvent(
                trackId = "dis_1",
                title = "Disliked",
                artist = "X",
                thumbUrl = null,
                timestampMs = now,
                listenedSec = 200,
                completed = true,
            )
        )
        val snap = LibrarySnapshot(
            recent = recentTracks,
            disliked = disliked,
            listenEvents = events,
        )

        val history = LibraryStore.buildFullHistory(snap)
        assertEquals("Lịch sử phải tự khôi phục đủ 10 recent + 65 bài từ listenEvents = 75 bài", 75, history.size)
        assertEquals("rec_0", history.first().id)
        assertTrue("Bài đã dislike không được xuất hiện trong lịch sử", history.none { it.id == "dis_1" })

        val topMix = LibraryStore.buildAutoTopMix(snap, limit = LibraryStore.AUTO_TOP_MIX_LIMIT, nowMs = now)
        assertEquals("Tuyển tập tự động phải chốt tối đa 50 bài", 50, topMix.size)
        assertEquals("ev_42", topMix[0].track.id)
        assertEquals(1, topMix[0].rank)
        assertEquals(18, topMix[0].playCount)
        assertEquals("ev_7", topMix[1].track.id)
        assertEquals(2, topMix[1].rank)
        assertEquals(12, topMix[1].playCount)
        assertTrue("Bài dislike không được lọt vào Top 50", topMix.none { it.track.id == "dis_1" })
        assertEquals(50, topMix.map { it.track.id }.toSet().size)
    }

    @Test
    fun responsiveUiMetricsPreservesLargeFlagshipAndCompactsSmallerPhones() {
        val x300p = com.tecymisut.player.ui.ResponsiveUiMetrics.compute(420, 933, 1.0f)
        assertEquals(false, x300p.isCompact)
        assertEquals(1.0f, x300p.effectiveFontScale)
        assertEquals(1.0f, x300p.densityMultiplier)

        val narrowHighFont = com.tecymisut.player.ui.ResponsiveUiMetrics.compute(360, 780, 1.30f)
        assertEquals(true, narrowHighFont.isCompact)
        assertEquals(1.06f, narrowHighFont.effectiveFontScale)
        assertTrue(narrowHighFont.densityMultiplier < 1.0f && narrowHighFont.densityMultiplier >= 0.88f)

        val midShort = com.tecymisut.player.ui.ResponsiveUiMetrics.compute(384, 800, 1.25f)
        assertEquals(true, midShort.isCompact)
        assertEquals(1.12f, midShort.effectiveFontScale)
        assertEquals(1.0f, midShort.densityMultiplier)
    }
}
