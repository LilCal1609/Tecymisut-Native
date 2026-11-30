package com.tecymisut.player

import com.tecymisut.player.data.InnerTubeClient
import com.tecymisut.player.model.Track
import com.tecymisut.player.model.TrackSource
import com.tecymisut.player.model.formatDuration
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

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
}
