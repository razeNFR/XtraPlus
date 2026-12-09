package com.github.andreyasadchy.xtra.ui.player

import com.github.andreyasadchy.xtra.ui.tv.TvMultiStreamQuality
import com.github.andreyasadchy.xtra.util.C
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Release1417LogicTest {

    @Test
    fun `vod quality defaults to live setting when set to same`() {
        val resolution = BasePlaybackService.resolveDefaultQualitySetting(
            playbackType = BasePlaybackService.VIDEO,
            cellular = false,
            liveDefault = "Source",
            cellularDefault = "720",
            vodDefault = "same",
        )
        assertEquals("Source", resolution.effectiveSetting)
        assertFalse(resolution.useSeparateVodStorage)
        assertEquals(
            C.PLAYER_QUALITY,
            BasePlaybackService.resolveQualitySaveKey(
                playbackType = BasePlaybackService.VIDEO,
                cellular = false,
                liveDefault = "saved",
                cellularDefault = "saved",
                vodDefault = "same",
            ),
        )
    }

    @Test
    fun `vod explicit quality never overwrites live saved quality`() {
        val resolution = BasePlaybackService.resolveDefaultQualitySetting(
            playbackType = BasePlaybackService.VIDEO,
            cellular = false,
            liveDefault = "saved",
            cellularDefault = "saved",
            vodDefault = "720",
        )
        assertEquals("720", resolution.effectiveSetting)
        assertTrue(resolution.useSeparateVodStorage)
        assertNull(
            BasePlaybackService.resolveQualitySaveKey(
                playbackType = BasePlaybackService.VIDEO,
                cellular = false,
                liveDefault = "saved",
                cellularDefault = "saved",
                vodDefault = "720",
            ),
        )
    }

    @Test
    fun `vod saved quality persists to separate PLAYER_VOD_QUALITY key`() {
        assertEquals(
            C.PLAYER_VOD_QUALITY,
            BasePlaybackService.resolveQualitySaveKey(
                playbackType = BasePlaybackService.VIDEO,
                cellular = false,
                liveDefault = "saved",
                cellularDefault = "saved",
                vodDefault = "saved",
            ),
        )
        assertEquals(
            C.PLAYER_QUALITY,
            BasePlaybackService.resolveQualitySaveKey(
                playbackType = BasePlaybackService.STREAM,
                cellular = false,
                liveDefault = "saved",
                cellularDefault = "saved",
                vodDefault = "saved",
            ),
        )
    }

    @Test
    fun `multistream compat secondary cap steps down at four or more streams`() {
        assertEquals(TvMultiStreamQuality.CapSpec(480, 32), TvMultiStreamQuality.compatSecondaryCap(2))
        assertEquals(TvMultiStreamQuality.CapSpec(480, 32), TvMultiStreamQuality.compatSecondaryCap(3))
        assertEquals(TvMultiStreamQuality.CapSpec(360, 32), TvMultiStreamQuality.compatSecondaryCap(4))
        assertEquals(TvMultiStreamQuality.CapSpec(360, 32), TvMultiStreamQuality.compatSecondaryCap(6))
    }

    @Test
    fun `portrait fullscreen auto detection only triggers on mobile vertical streams`() {
        // Mobile vertical 9:16 stream in portrait -> auto ON
        assertTrue(
            PlayerFragment.shouldAutoEnablePortraitFullscreen(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                autoSettingEnabled = true,
                userOverride = null,
                videoWidth = 1080,
                videoHeight = 1920,
            ),
        )
        // Mobile standard 16:9 stream -> OFF unless manually toggled
        assertFalse(
            PlayerFragment.shouldAutoEnablePortraitFullscreen(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                autoSettingEnabled = true,
                userOverride = null,
                videoWidth = 1920,
                videoHeight = 1080,
            ),
        )
        // Manual override ON works even on 16:9 mobile stream
        assertTrue(
            PlayerFragment.shouldAutoEnablePortraitFullscreen(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                autoSettingEnabled = false,
                userOverride = true,
                videoWidth = 1920,
                videoHeight = 1080,
            ),
        )
        // Android TV always OFF
        assertFalse(
            PlayerFragment.shouldAutoEnablePortraitFullscreen(
                isTv = true,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                autoSettingEnabled = true,
                userOverride = true,
                videoWidth = 1080,
                videoHeight = 1920,
            ),
        )
        // Auto setting disabled -> OFF when no override
        assertFalse(
            PlayerFragment.shouldAutoEnablePortraitFullscreen(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                autoSettingEnabled = false,
                userOverride = null,
                videoWidth = 1080,
                videoHeight = 1920,
            ),
        )
    }

    @Test
    fun `portrait fullscreen controls sit above visible chat or system nav bar`() {
        // Chat visible (900px tall) -> controls pushed above chat
        assertEquals(
            900,
            PlayerFragment.computePortraitFullscreenControlsBottomPadding(
                isPortraitFullscreen = true,
                chatVisible = true,
                chatHeightPx = 900,
                fallbackOverlayHeightPx = 800,
                systemBottomInsetPx = 120,
            ),
        )
        // Chat hidden -> controls sit cleanly above Android nav bar inset
        assertEquals(
            120,
            PlayerFragment.computePortraitFullscreenControlsBottomPadding(
                isPortraitFullscreen = true,
                chatVisible = false,
                chatHeightPx = 900,
                fallbackOverlayHeightPx = 800,
                systemBottomInsetPx = 120,
            ),
        )
        // Standard portrait / landscape / TV -> zero extra padding
        assertEquals(
            0,
            PlayerFragment.computePortraitFullscreenControlsBottomPadding(
                isPortraitFullscreen = false,
                chatVisible = true,
                chatHeightPx = 900,
                fallbackOverlayHeightPx = 800,
                systemBottomInsetPx = 120,
            ),
        )
    }
}
