package com.github.andreyasadchy.xtra.ui.player

import androidx.media3.common.C as Media3C
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassicSwapAdDetectionTest {

    @Test
    fun isAdSegmentMetaDetectsStitchedUrlsAndDiverseAdBrands() {
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "live",
                segmentUrl = "https://video-edge.example/stitched/ad_seg_001.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
            )
        )
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "Amazon|12345",
                segmentUrl = "https://video-edge.example/seg_001.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
            )
        )
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "DoubleClick|99887",
                segmentUrl = "https://video-edge.example/seg_002.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
            )
        )
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "CustomAgency|ad_pod_3",
                segmentUrl = "https://video-edge.example/seg_003.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
            )
        )
    }

    @Test
    fun isAdSegmentMetaHandlesOpenAndBoundedDateRangesWithoutFalsePositivesOnLive() {
        val openRange = listOf(ExoPlayerService.Companion.AdDateRangeWindow(startUs = 10_000_000L, endUs = null))
        // Empty title inside open ad range -> treated as ad
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "",
                segmentUrl = "https://video-edge.example/seg_010.ts",
                segmentStartTimeUs = 12_000_000L,
                adRanges = openRange,
            )
        )
        // Explicit "live" title once live resumes -> NOT falsely flagged by an open range
        assertFalse(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "live",
                segmentUrl = "https://video-edge.example/seg_012.ts",
                segmentStartTimeUs = 14_000_000L,
                adRanges = openRange,
            )
        )
        // Bounded ad range still catches segments strictly inside [start, end)
        val boundedRange = listOf(ExoPlayerService.Companion.AdDateRangeWindow(startUs = 10_000_000L, endUs = 20_000_000L))
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "live",
                segmentUrl = "https://video-edge.example/seg_011.ts",
                segmentStartTimeUs = 15_000_000L,
                adRanges = boundedRange,
            )
        )
        assertFalse(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "live",
                segmentUrl = "https://video-edge.example/seg_020.ts",
                segmentStartTimeUs = 20_000_000L,
                adRanges = boundedRange,
            )
        )
    }

    @Test
    fun resolveCurrentSegmentIndexReturnsMinusOneWhenBufferedAdIsBehindPlaylistStart() {
        // Playlist currently spans epoch 100s..110s (6 segments of 2s each)
        val relStarts = listOf(0L, 2_000_000L, 4_000_000L, 6_000_000L, 8_000_000L, 10_000_000L)
        val playlistStartUs = 100_000_000L
        // Timeline window started at epoch 80s; player is at pos 13s (= epoch 93s, 7s BEFORE playlist start!)
        // Previously comparing posMs (13s) vs relStarts (0..10s) falsely returned index 5 (segments.lastIndex)!
        val idx = ExoPlayerService.resolveCurrentSegmentIndex(
            segmentRelativeStartUs = relStarts,
            playlistStartTimeUs = playlistStartUs,
            hasProgramDateTime = true,
            windowStartTimeMs = 80_000L,
            currentPositionMs = 13_000L,
        )
        assertEquals(-1, idx)

        // Once player drains past epoch 106s (windowStart 80s + pos 26.5s = 106.5s), it resolves segment index 3
        val liveIdx = ExoPlayerService.resolveCurrentSegmentIndex(
            segmentRelativeStartUs = relStarts,
            playlistStartTimeUs = playlistStartUs,
            hasProgramDateTime = true,
            windowStartTimeMs = 80_000L,
            currentPositionMs = 26_500L,
        )
        assertEquals(3, liveIdx)
    }

    @Test
    fun resolveCurrentSegmentIndexFallsBackToRelativeTimeWhenNoProgramDateTime() {
        val relStarts = listOf(0L, 2_000_000L, 4_000_000L, 6_000_000L)
        val idx = ExoPlayerService.resolveCurrentSegmentIndex(
            segmentRelativeStartUs = relStarts,
            playlistStartTimeUs = 0L,
            hasProgramDateTime = false,
            windowStartTimeMs = Media3C.TIME_UNSET,
            currentPositionMs = 4_500L,
        )
        assertEquals(2, idx)
    }

    @Test
    fun isAdSegmentMetaDetectsNumericTitlesExtraAdUrlsAndNonLiveStreamSource() {
        // Purely numeric 6+ digit creative IDs
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "123456789",
                segmentUrl = "https://video-edge.example/v1/segment/abc.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
            )
        )
        // Extra ad URL patterns matching TvShadowAdblock
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "live",
                segmentUrl = "https://aax.amazon-adsystem.com/v1/seg.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
            )
        )
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "live",
                segmentUrl = "https://cdn.example.com/ads/seg001.m4s",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
            )
        )
        // Non-live X-TV-TWITCH-STREAM-SOURCE catches untitled/non-live segments without false-positiving explicit "live"
        assertTrue(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "",
                segmentUrl = "https://video-edge.example/v1/segment/abc.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
                streamSourceNotLive = true,
            )
        )
        assertFalse(
            ExoPlayerService.isAdSegmentMeta(
                segmentTitle = "live",
                segmentUrl = "https://video-edge.example/v1/segment/abc.ts",
                segmentStartTimeUs = 1_000_000L,
                adRanges = emptyList(),
                streamSourceNotLive = true,
            )
        )
    }

    @Test
    fun resolveSwapBackupNetworkLibraryForcesOkHttpOnlyForAnonymousTwitchSwaps() {
        // Anonymous Twitch VAFT backups always isolate onto stateless OkHttp regardless of main Cronet/HttpEngine
        assertEquals(
            com.github.andreyasadchy.xtra.util.C.OKHTTP,
            ExoPlayerService.resolveSwapBackupNetworkLibrary(
                configuredNetworkLibrary = com.github.andreyasadchy.xtra.util.C.CRONET,
                isProxy = false,
                isCustomAdProxy = false,
            ),
        )
        assertEquals(
            com.github.andreyasadchy.xtra.util.C.OKHTTP,
            ExoPlayerService.resolveSwapBackupNetworkLibrary(
                configuredNetworkLibrary = com.github.andreyasadchy.xtra.util.C.HTTP_ENGINE,
                isProxy = false,
                isCustomAdProxy = false,
            ),
        )
        // Stream proxies and custom ad proxies preserve user-configured network library
        assertEquals(
            com.github.andreyasadchy.xtra.util.C.CRONET,
            ExoPlayerService.resolveSwapBackupNetworkLibrary(
                configuredNetworkLibrary = com.github.andreyasadchy.xtra.util.C.CRONET,
                isProxy = true,
                isCustomAdProxy = false,
            ),
        )
        assertEquals(
            com.github.andreyasadchy.xtra.util.C.CRONET,
            ExoPlayerService.resolveSwapBackupNetworkLibrary(
                configuredNetworkLibrary = com.github.andreyasadchy.xtra.util.C.CRONET,
                isProxy = false,
                isCustomAdProxy = true,
            ),
        )
    }

    @Test
    fun pickClassicSwapVariantUrlPreserves1440pSkipsPortraitAndAudioAndAvoidsIndexDrift() {
        val master = """
            #EXTM3U
            #EXT-X-STREAM-INF:BANDWIDTH=160000,CODECS="mp4a.40.2",VIDEO="audio_only",STABLE-VARIANT-ID="audio_only"
            https://weaver.ttvnw.net/v1/playlist/audio.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=4200000,RESOLUTION=1080x1920,FRAME-RATE=60.000,CODECS="avc1.64002A,mp4a.40.2",VIDEO="1080p60-portrait",STABLE-VARIANT-ID="1080p60-portrait"
            https://weaver.ttvnw.net/v1/playlist/portrait.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=6500000,RESOLUTION=1920x1080,FRAME-RATE=60.000,CODECS="avc1.64002A,mp4a.40.2",VIDEO="1080p60",STABLE-VARIANT-ID="1080p60"
            https://weaver.ttvnw.net/v1/playlist/1080p.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=9500000,RESOLUTION=2560x1440,FRAME-RATE=60.000,CODECS="hvc1.1.6.L150.B0,mp4a.40.2",VIDEO="chunked",STABLE-VARIANT-ID="source"
            https://weaver.ttvnw.net/v1/playlist/1440p_hevc.m3u8
        """.trimIndent()
        assertEquals(
            "https://weaver.ttvnw.net/v1/playlist/1440p_hevc.m3u8",
            ExoPlayerService.pickClassicSwapVariantUrl("https://usher.ttvnw.net/api/v2/channel/hls/test.m3u8", master),
        )

        // Master without STABLE-VARIANT-ID (e.g. custom proxy) and missing FRAME-RATE on one rendition
        val customProxyMaster = """
            #EXTM3U
            #EXT-X-STREAM-INF:BANDWIDTH=600000,RESOLUTION=640x360
            variants/360p.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=6000000,RESOLUTION=1920x1080,FRAME-RATE=60.000
            variants/1080p.m3u8
        """.trimIndent()
        assertEquals(
            "https://proxy.example.com/hls/variants/1080p.m3u8",
            ExoPlayerService.pickClassicSwapVariantUrl("https://proxy.example.com/hls/master.m3u8", customProxyMaster),
        )

        // Direct media playlist returned by a custom proxy
        val directMedia = """
            #EXTM3U
            #EXT-X-TARGETDURATION:2
            #EXTINF:2.000,live
            https://cdn.example.com/seg1.ts
        """.trimIndent()
        assertEquals(
            "https://proxy.example.com/hls/direct.m3u8",
            ExoPlayerService.pickClassicSwapVariantUrl("https://proxy.example.com/hls/direct.m3u8", directMedia),
        )
    }

    @Test
    fun isBackupMediaPlaylistCleanAcceptsCleanAndRejectsAdAndPrefetchAdPlaylists() {
        val cleanPlaylist = """
            #EXTM3U
            #EXT-X-VERSION:3
            #EXT-X-TARGETDURATION:2
            #EXT-X-MEDIA-SEQUENCE:100
            #EXT-X-PROGRAM-DATE-TIME:2026-12-11T10:30:00.000Z
            #EXTINF:2.000,live
            https://video-edge.ttvnw.net/v1/segment/seg100.ts
            #EXTINF:2.000,live
            https://video-edge.ttvnw.net/v1/segment/seg101.ts
            #EXT-X-TWITCH-PREFETCH:https://video-edge.ttvnw.net/v1/segment/seg102.ts
        """.trimIndent()
        assertTrue(
            ExoPlayerService.isBackupMediaPlaylistClean(
                "https://weaver.ttvnw.net/v1/playlist/clean.m3u8",
                cleanPlaylist,
            )
        )

        val stitchedAdPlaylist = """
            #EXTM3U
            #EXT-X-VERSION:3
            #EXT-X-TARGETDURATION:2
            #EXT-X-MEDIA-SEQUENCE:100
            #EXT-X-DATERANGE:ID="stitched-ad-123",CLASS="twitch-stitched-ad",START-DATE="2026-12-11T10:30:00.000Z",DURATION=15.0
            #EXT-X-PROGRAM-DATE-TIME:2026-12-11T10:30:00.000Z
            #EXTINF:2.000,Amazon|99999
            https://video-edge.ttvnw.net/v1/segment/ad100.ts
        """.trimIndent()
        assertFalse(
            ExoPlayerService.isBackupMediaPlaylistClean(
                "https://weaver.ttvnw.net/v1/playlist/ad.m3u8",
                stitchedAdPlaylist,
            )
        )

        val prefetchAdPlaylist = """
            #EXTM3U
            #EXT-X-VERSION:3
            #EXT-X-TARGETDURATION:2
            #EXT-X-MEDIA-SEQUENCE:100
            #EXT-X-DATERANGE:ID="stitched-ad-999",CLASS="twitch-stitched-ad",START-DATE="2026-12-11T10:30:04.000Z",DURATION=15.0
            #EXT-X-PROGRAM-DATE-TIME:2026-12-11T10:30:00.000Z
            #EXTINF:2.000,live
            https://video-edge.ttvnw.net/v1/segment/seg100.ts
            #EXTINF:2.000,live
            https://video-edge.ttvnw.net/v1/segment/seg101.ts
            #EXT-X-TWITCH-PREFETCH:https://video-edge.ttvnw.net/v1/segment/seg102.ts
        """.trimIndent()
        assertFalse(
            ExoPlayerService.isBackupMediaPlaylistClean(
                "https://weaver.ttvnw.net/v1/playlist/prefad.m3u8",
                prefetchAdPlaylist,
            )
        )

        assertFalse(ExoPlayerService.isBackupMediaPlaylistClean("https://weaver.ttvnw.net/v1/playlist/empty.m3u8", ""))
    }

    @Test
    fun usesWebClientIdForPlatformMatchesVaftForPs5IosAndWebWhileKeepingAndroidSeparate() {
        assertTrue(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform("web"))
        assertTrue(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform("ps5"))
        assertTrue(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform("ios"))
        assertTrue(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform("IOS"))
        assertTrue(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform(null))
        assertTrue(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform(""))
        assertFalse(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform("android"))
        assertFalse(com.github.andreyasadchy.xtra.util.TwitchApiHelper.usesWebClientIdForPlatform("ANDROID"))
    }
}
