package com.github.andreyasadchy.xtra.ui.player

import com.github.andreyasadchy.xtra.model.VideoQuality
import com.github.andreyasadchy.xtra.util.VodRecoveryHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Release1418LogicTest {

    @Test
    fun pipAspectRatio_returns9by16InPortraitFullscreen() {
        assertEquals(9 to 16, PlayerFragment.resolvePipAspectRatioPair(isPortraitFullscreen = true))
    }

    @Test
    fun pipAspectRatio_returns16by9WhenNotInPortraitFullscreen() {
        assertEquals(16 to 9, PlayerFragment.resolvePipAspectRatioPair(isPortraitFullscreen = false))
    }

    @Test
    fun vodRecovery_sha1PrefixMatchesExpectedTwitchCdnFormat() {
        // Known reference SHA-1 for "shroud_41234567890_1700000000"
        val prefix = VodRecoveryHelper.computeVodSha1Prefix("  Shroud ", "41234567890", 1700000000L)
        assertEquals(20, prefix.length)
        assertTrue(prefix.all { it in '0'..'9' || it in 'a'..'f' })
        // Must normalize case and whitespace identically
        assertEquals(
            prefix,
            VodRecoveryHelper.computeVodSha1Prefix("shroud", "41234567890", 1700000000L)
        )

        val dirUrl = VodRecoveryHelper.buildVodDirectoryUrl(
            domain = "https://d2nvs31859zcd8.cloudfront.net",
            channelLogin = "Shroud",
            streamId = "41234567890",
            epochSec = 1700000000L,
        )
        assertEquals(
            "https://d2nvs31859zcd8.cloudfront.net/${prefix}_shroud_41234567890_1700000000/",
            dirUrl
        )
        assertEquals(
            "${dirUrl}chunked/index-dvr.m3u8",
            VodRecoveryHelper.buildVodPlaylistUrl(dirUrl)
        )
        assertEquals(
            "${dirUrl}720p60/index-dvr.m3u8",
            VodRecoveryHelper.buildVodPlaylistUrl(dirUrl, "720p60")
        )
    }

    @Test
    fun vodRecovery_timestampOffsetsRadiateOutwardFromZero() {
        assertEquals(
            listOf(0L, 1L, -1L, 2L, -2L, 3L, -3L),
            VodRecoveryHelper.buildTimestampOffsets(maxOffsetSec = 3)
        )
        assertEquals(listOf(0L), VodRecoveryHelper.buildTimestampOffsets(maxOffsetSec = 0))
    }

    @Test
    fun vodRecovery_parsesVodVodJsonSortedNewestFirstAndDeduplicates() {
        val sampleJson = """
            [
              {
                "Metadata": {
                  "StreamID": "1001",
                  "StartTime": "2026-12-08T14:00:00Z",
                  "TitleAtStart": "Older Stream",
                  "HlsDurationSeconds": { "Float64": 7320.4, "Valid": true }
                }
              },
              {
                "Metadata": {
                  "StreamID": "1002",
                  "StartTime": "2026-12-09T19:30:15Z",
                  "TitleAtStart": "Newest Stream",
                  "HlsDurationSeconds": { "Float64": 0.0, "Valid": false }
                }
              },
              {
                "Metadata": {
                  "StreamID": "1002",
                  "StartTime": "2026-12-09T19:30:15Z",
                  "TitleAtStart": "Duplicate Entry",
                  "HlsDurationSeconds": { "Float64": 500.0, "Valid": true }
                }
              },
              {
                "Metadata": {
                  "StreamID": "",
                  "StartTime": "2026-12-10T01:00:00Z",
                  "TitleAtStart": "Missing ID"
                }
              },
              {
                "Metadata": {
                  "StreamID": "1003",
                  "StartTime": "not-a-timestamp",
                  "TitleAtStart": "Bad Date"
                }
              }
            ]
        """.trimIndent()

        val entries = VodRecoveryHelper.parseVodVodResponse(sampleJson)
        assertEquals(2, entries.size)

        assertEquals("1002", entries[0].streamId)
        assertEquals("Newest Stream", entries[0].title)
        assertNull(entries[0].durationSeconds)

        assertEquals("1001", entries[1].streamId)
        assertEquals("Older Stream", entries[1].title)
        assertEquals(7320, entries[1].durationSeconds)
    }

    @Test
    fun vodRecovery_buildsOrderedQualityListWithSourceFirstAndAudioLast() {
        val baseDir = "https://d2nvs31859zcd8.cloudfront.net/abcdef0123456789abcd_test_1_2/"
        val qualities = VodRecoveryHelper.buildQualityList(
            baseDirectoryUrl = baseDir,
            availableFolders = listOf("480p30", "audio_only", "1080p60", "720p60", "720p30"),
        )
        assertEquals(
            listOf(
                VideoQuality.SOURCE_QUALITY,
                "1080p60",
                "720p60",
                "720p30",
                "480p30",
                VideoQuality.AUDIO_ONLY_QUALITY,
            ),
            qualities.map { it.name }
        )
        assertEquals("${baseDir}chunked/index-dvr.m3u8", qualities.first().url)
        assertEquals("${baseDir}audio_only/index-dvr.m3u8", qualities.last().url)
        assertEquals(720, qualities[2].resolution)
        assertEquals(60f, qualities[2].frameRate)
    }

    @Test
    fun vodRecovery_formatsDurationCleanly() {
        assertEquals("2h 2m", VodRecoveryHelper.formatDuration(7320))
        assertEquals("1h", VodRecoveryHelper.formatDuration(3600))
        assertEquals("45m", VodRecoveryHelper.formatDuration(2700))
        assertEquals("30s", VodRecoveryHelper.formatDuration(30))
        assertNull(VodRecoveryHelper.formatDuration(0))
        assertNull(VodRecoveryHelper.formatDuration(null))
    }
}
