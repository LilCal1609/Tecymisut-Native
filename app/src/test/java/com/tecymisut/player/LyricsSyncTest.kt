package com.tecymisut.player

import com.tecymisut.player.data.CodeTokenKind
import com.tecymisut.player.data.CodingLyricsFormatter
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.data.MultiSourceLyricsClient
import com.tecymisut.player.data.NewWaveLyricsEngine
import com.tecymisut.player.model.GENRE_QUERIES
import com.tecymisut.player.model.LyricLine
import com.tecymisut.player.model.LyricsStyle
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.player.CrossfadeBridge
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricsSyncTest {

    @Test
    fun parseLrc_appliesStandardOffsetHeaderTag() {
        val lrcPlus = """
            [offset:+1500]
            [00:05.00] Line A
            [00:10.00] Line B
        """.trimIndent()
        val linesPlus = LyricsClient.parseLrc(lrcPlus)
        assertEquals(2, linesPlus.size)
        assertEquals(3_500L, linesPlus[0].timeMs)
        assertEquals(8_500L, linesPlus[1].timeMs)

        val lrcMinus = """
            [offset:-800]
            [00:05.00] Line A
        """.trimIndent()
        val linesMinus = LyricsClient.parseLrc(lrcMinus)
        assertEquals(5_800L, linesMinus[0].timeMs)
    }

    @Test
    fun pickBestCandidate_prefersRealMvTimestampsOverUnshiftedCopyPaste() {
        // Real LRCLIB scenario for "Chúng Ta Của Tương Lai" (277s MV):
        // Candidate 0 has dur=277 but timestamps copy-pasted from 250s studio (ends 31s early).
        // Candidate 1 has dur=277 with real MV timestamps (starts at 50.8s, ends at 4:29.55).
        val arr = JSONArray()
            .put(
                JSONObject()
                    .put("trackName", "Chúng Ta Của Tương Lai")
                    .put("artistName", "Sơn Tùng M-TP")
                    .put("duration", 277.0)
                    .put(
                        "syncedLyrics",
                        """
                        [00:27.56] Liệu mai sau phai vội mau
                        [01:30.00] Câu giữa bài
                        [02:45.00] Điệp khúc hai
                        [03:35.00] Gần cuối bài
                        [04:06.30] Hết bản studio sớm 31 giây
                        """.trimIndent()
                    )
            )
            .put(
                JSONObject()
                    .put("trackName", "Chúng Ta Của Tương Lai")
                    .put("artistName", "Sơn Tùng M-TP")
                    .put("duration", 277.0)
                    .put(
                        "syncedLyrics",
                        """
                        [00:50.81] Liệu mai sau phai vội mau
                        [01:53.25] Câu giữa bài
                        [03:08.25] Điệp khúc hai
                        [03:58.25] Gần cuối bài
                        [04:29.55] Hết đúng bản MV 277 giây
                        """.trimIndent()
                    )
            )

        val best = LyricsClient.pickBestCandidate(arr, "Chúng Ta Của Tương Lai", "Sơn Tùng M-TP", 276)
        assertNotNull(best)
        assertTrue(best!!.synced)
        assertEquals(50_810L, best.lines.first().timeMs)
        assertTrue("Should keep alternate synced version for 1-tap switching", best.alternates.size >= 2)
    }

    @Test
    fun pickBestCandidate_rejectsCutShortVersionsAndCorruptOverflow() {
        // Real LRCLIB scenario for "Nấu Ăn Cho Em" (245s): arr[0]=110s cut, arr[1]=corrupt overflow, arr[2]=241s full
        val arr = JSONArray()
            .put(
                JSONObject()
                    .put("trackName", "Nấu ăn cho em")
                    .put("artistName", "Đen")
                    .put("duration", 110.0)
                    .put("syncedLyrics", "[00:10.00] A\n[00:40.00] B\n[01:10.00] C\n[01:42.00] D")
            )
            .put(
                JSONObject()
                    .put("trackName", "Nấu ăn cho em")
                    .put("artistName", "Đen")
                    .put("duration", 242.0)
                    .put("syncedLyrics", "[00:10.00] A\n[01:00.00] B\n[02:30.00] C\n[04:55.00] Corrupt past end")
            )
            .put(
                JSONObject()
                    .put("trackName", "Nấu ăn cho em")
                    .put("artistName", "Đen")
                    .put("duration", 241.0)
                    .put("syncedLyrics", "[00:14.20] A\n[01:12.00] B\n[02:45.00] C\n[03:54.00] Full song synced")
            )

        val best = LyricsClient.pickBestCandidate(arr, "Nấu Ăn Cho Em", "Đen", 245)
        assertNotNull(best)
        assertEquals(14_200L, best!!.lines.first().timeMs)
        assertEquals("Full song synced", best.lines.last().text)
    }

    @Test
    fun codingLyricsFormatter_formatsEnglishVietnameseAndAdlibsCleanly() {
        val docEn = CodingLyricsFormatter.format(
            trackTitle = "In Another Life | Official MV",
            trackArtist = "Katy Perry - Topic",
            lines = listOf(
                LyricLine(1_000L, "I should've told you what you meant to me"),
                LyricLine(4_000L, "whoa..."),
                LyricLine(6_000L, "In another life"),
                LyricLine(9_000L, "I would be your girl"),
            ),
        )
        assertEquals("inAnotherLife.ts", docEn.fileName)
        assertEquals("katyPerry.ts", docEn.secondaryTab)
        assertEquals(4, docEn.rows.size)
        assertEquals(CodeTokenKind.COMMENT, docEn.rows[1].tokens.first().kind)
        assertTrue(docEn.rows[1].tokens.first().text.startsWith("// whoa"))
        // Dòng 2 mở khối if (...) { nên dòng 3 được thụt lề cấp 2
        assertEquals(2, docEn.rows[3].indentLevel)

        val docVi = CodingLyricsFormatter.format(
            trackTitle = "Chúng Ta Của Hiện Tại",
            trackArtist = "Sơn Tùng M-TP",
            lines = listOf(
                LyricLine(1_000L, "Em của ngày hôm qua"),
                LyricLine(5_000L, "Nếu mai này chúng ta cách xa"),
                LyricLine(9_000L, "君の名は"),
            ),
        )
        assertEquals("chungTaCuaHienTai.ts", docVi.fileName)
        val joinedVi = docVi.rows[0].tokens.joinToString("") { it.text }
        assertTrue("Phải giữ nguyên dấu tiếng Việt để hát theo", joinedVi.contains("hôm qua"))
        val joinedJp = docVi.rows[2].tokens.joinToString("") { it.text }
        assertTrue("Phải giữ nguyên chữ Nhật/CJK trong chuỗi", joinedJp.contains("君の名は"))
    }

    @Test
    fun newWaveLyricsEngine_resolvesCuratedAndExtractsCommentLyricsWithAutoTiming() {
        val curated = NewWaveLyricsEngine.lookupCurated(
            Track(id = "v_RyiN3nEC0", title = "EREN - ANH SẼ (OFFICIAL VIDEO)", artist = "EREN", durationSec = 164, thumbUrl = null, source = TrackSource.YOUTUBE)
        )
        assertNotNull("Phải khớp lời New Wave tuyển chọn cho ANH SẼ", curated)
        assertTrue(curated!!.synced)
        assertTrue(curated.lines.size >= 25)
        assertTrue("Mốc câu cuối phải nằm gọn trong độ dài bài", curated.lines.last().timeMs < 164_000L)
        assertTrue("Mốc thời gian phải tăng dần", curated.lines.zipWithNext().all { (a, b) -> b.timeMs > a.timeMs })

        val sampleComments = listOf(
            false to "Nhạc cuốn quá anh ơi!!!",
            false to "LYRIC:\nNhững hạt mưa chôn giấu\nTiếng nói của em tưởng chừng đâu đâу\nĐưa vội taу nắm lấу\nƝụ cười của em từng làm anh saу\nAnh đã mất em\nϹhợt nhận ra mọi thứ\nĐã qua lâu rồi",
        )
        val extracted = NewWaveLyricsEngine.extractLyricsFromComments(sampleComments)
        assertNotNull(extracted)
        assertTrue("Phải chuẩn hoá ký tự giả chữ cái trong bình luận", extracted!!.contains("Nụ cười") && extracted.contains("Chợt nhận ra"))

        val timed = NewWaveLyricsEngine.buildTimedLyricsFromRawText(extracted, durationSec = 180)
        assertNotNull(timed)
        assertTrue(timed!!.synced)
        assertEquals(7, timed.lines.size)
    }

    @Test
    fun brokenZeroTimestampLrcIsRejectedAndCrossfadeMaintainsEqualPower() {
        val brokenAllZero = listOf(
            LyricLine(0L, "Line 1"),
            LyricLine(0L, "Line 2"),
            LyricLine(0L, "Line 3"),
            LyricLine(0L, "Line 4"),
        )
        assertFalse("LRC toàn mốc [00:00] phải bị loại để tự canh nhịp, không để lời đứng im", LyricsClient.isUsableSyncedLrc(brokenAllZero, 180))

        val validSynced = listOf(
            LyricLine(12_000L, "Line 1"),
            LyricLine(25_000L, "Line 2"),
            LyricLine(48_000L, "Line 3"),
            LyricLine(95_000L, "Line 4"),
        )
        assertTrue(LyricsClient.isUsableSyncedLrc(validSynced, 180))

        for (t in listOf(0f, 0.25f, 0.5f, 0.75f, 1f)) {
            val (outGain, inGain) = CrossfadeBridge.computeEqualPowerGains(t)
            val power = outGain * outGain + inGain * inGain
            assertEquals("Equal-power crossfade không được hụt âm lượng giữa 2 bài", 1f, power, 0.01f)
        }
    }

    @Test
    fun multiSourceTtmlParser_parsesAppleMusicMillisecondsAndJazzGenreExists() {
        val sampleTtml = """
            <tt xmlns="http://www.w3.org/ns/ttml"><body><div>
              <p begin="8.348" end="12.100"><span>Fly</span> <span>me</span> to the moon &amp; back</p>
              <p begin="01:02.500" end="01:06.000">Let me play among the stars</p>
              <p begin="00:01:45.250" end="00:01:49.000">In other words, hold my hand</p>
            </div></body></tt>
        """.trimIndent()
        val parsed = MultiSourceLyricsClient.parseTtml(sampleTtml)
        assertEquals(3, parsed.size)
        assertEquals(8_348L, parsed[0].timeMs)
        assertEquals("Fly me to the moon & back", parsed[0].text)
        assertEquals(62_500L, parsed[1].timeMs)
        assertEquals(105_250L, parsed[2].timeMs)
        assertTrue("Gu âm nhạc phải có Jazz", GENRE_QUERIES.containsKey("Jazz"))
        assertTrue("Phải có kiểu lời FULL_LINE", LyricsStyle.entries.contains(LyricsStyle.FULL_LINE))
    }

    @Test
    fun vietnameseTitleNormalization_qualityPenalty_andVariantGuard() {
        // 1. Tiêu đề tiếng Việt "(cùng với ...)" + nghệ sĩ "Nie, và" từ YT Music hl=vi
        val q1 = LyricsClient.normalizeTitleAndArtist("Có Hay Từ Bao Giờ? (cùng với KEI)", "Nie, và")
        assertEquals("Có Hay Từ Bao Giờ?", q1.title)
        assertEquals("Nie", q1.artist)
        assertTrue(q1.allArtists.any { it.equals("KEI", ignoreCase = true) })
        assertFalse(q1.allArtists.any { it.equals("và", ignoreCase = true) })

        // 2. Kênh lyric/reup ("Tên bài - Ca sĩ ft. ...") có tên kênh không trùng ca sĩ
        val q2 = LyricsClient.normalizeTitleAndArtist("Có Hay Từ Bao Giờ? - NIEE ft. HAST, KEI", "Chang")
        assertEquals("Có Hay Từ Bao Giờ?", q2.title)
        assertEquals("NIEE", q2.artist)
        assertTrue(q2.allArtists.any { it.equals("HAST", ignoreCase = true) })

        // 3. Bản LRC chuẩn có đủ điệp khúc cuối phải thắng bản LRC dồn nhịp + lỗi dấu tiếng Việt (ca mẫu 39048049 vs 38769024)
        val brokenLrc = """
            [00:31.41] Cơn mưa rơi ngoài hiên rất lâu nào ai biết đâu
            [02:10.57] Em đã quên chưa những lâ'n anh chạy xe đo'n va' đưa
            [02:11.00] Quên kỉ niệm ngây thơ khi xưa hai đư'a chạy trô'n cả mưa
            [02:11.40] A'nh sao trên bâ'u trơ'i rộng, đã chẳng sa'ng như nga'y đâ'u
            [02:11.80] Anh chỉ la' không muô'n rơ'i mộng
            [03:07.35] Lại ngồi ngẩn ngơ một mình đơn côi.
        """.trimIndent()
        val cleanLrc = """
            [00:31.54] Cơn mưa rơi ngoài hiên rất lâu
            [01:14.26] Chào anh nhé đã lâu dạo này anh có vui
            [02:10.47] Em đã quên chưa những lần anh chạy xe đón và đưa
            [02:13.59] Quên kỉ niệm ngây thơ khi xưa hai đứa chạy trốn cả mưa
            [03:07.22] Lại ngồi ngẩn ngơ một mình đơn côi
            [03:30.94] Vì tình đã đi thật xa có hay từ bao giờ
        """.trimIndent()
        val arr = JSONArray()
            .put(JSONObject().put("trackName", "Có Hay Từ Bao Giờ? (cùng với KEI)").put("artistName", "Nie").put("duration", 249.0).put("syncedLyrics", brokenLrc))
            .put(JSONObject().put("trackName", "Có Hay Từ Bao Giờ? (feat. KEI)").put("artistName", "Nie").put("duration", 250.0).put("syncedLyrics", cleanLrc))

        val picked = LyricsClient.pickBestCandidate(arr, q1.title, q1.artist, 250, q1.allArtists, q1.variant)
        assertNotNull(picked)
        assertEquals(210_940L, picked!!.lines.last().timeMs)

        // 4. Bản Lofi/Remix không được ghép nhầm LRC synced của bản gốc khác thời lượng
        val qLofi = LyricsClient.normalizeTitleAndArtist("Có Hay Từ Bao Giờ? (lofi ver.)", "Nie")
        assertEquals("lofi", qLofi.variant)
        val lofiPicked = LyricsClient.pickBestCandidate(arr, qLofi.title, qLofi.artist, 225, qLofi.allArtists, qLofi.variant)
        assertEquals(null, lofiPicked)
    }
}
