package com.tecymisut.player

import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.data.LibraryStore
import com.tecymisut.player.data.LyricsClient
import com.tecymisut.player.model.ListenEvent
import com.tecymisut.player.model.RecapPeriod
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.formatDuration
import com.tecymisut.player.model.formatListenTotal
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun buildRecap_filtersByMonthAndYearAndRanksCorrectly() {
        val now = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 30, 12, 0, 0) }.timeInMillis
        val sameMonth = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 10, 10, 0, 0) }.timeInMillis
        val prevMonth = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 5, 10, 0, 0) }.timeInMillis
        val prevYear = Calendar.getInstance().apply { set(2025, Calendar.NOVEMBER, 5, 10, 0, 0) }.timeInMillis

        val events = listOf(
            ListenEvent("a", "Bài A", "Ca Sĩ 1", null, sameMonth, 180),
            ListenEvent("a", "Bài A", "Ca Sĩ 1", null, now, 200),
            ListenEvent("b", "Bài B", "Ca Sĩ 2", null, prevMonth, 300),
            ListenEvent("c", "Bài C", "Ca Sĩ 3", null, prevYear, 400),
        )

        val monthRecap = LibraryStore.buildRecap(events, RecapPeriod.MONTH, now)
        assertEquals(2, monthRecap.totalPlays)
        assertEquals(380, monthRecap.totalSeconds)
        assertEquals("a", monthRecap.topTracks.first().trackId)
        assertEquals(2, monthRecap.topTracks.first().playCount)

        val yearRecap = LibraryStore.buildRecap(events, RecapPeriod.YEAR, now)
        assertEquals(3, yearRecap.totalPlays)
        assertEquals(680, yearRecap.totalSeconds)
        assertEquals(2, yearRecap.uniqueArtists)

        val allRecap = LibraryStore.buildRecap(events, RecapPeriod.ALL, now)
        assertEquals(4, allRecap.totalPlays)
        assertEquals(1080, allRecap.totalSeconds)
    }
}
