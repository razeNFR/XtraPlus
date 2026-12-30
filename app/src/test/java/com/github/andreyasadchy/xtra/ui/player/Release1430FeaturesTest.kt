package com.github.andreyasadchy.xtra.ui.player

import androidx.media3.common.Player
import com.github.andreyasadchy.xtra.model.VideoQuality
import com.github.andreyasadchy.xtra.ui.chat.ChatViewModel
import com.github.andreyasadchy.xtra.ui.common.VideosAdapter
import com.github.andreyasadchy.xtra.ui.view.PlayerLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Release1430FeaturesTest {

    @Test
    fun compactChatOnly_enablesOnlyInMobilePortraitMaximizedNonCastingChatOnly() {
        assertTrue(
            PlayerFragment.shouldUseMobileCompactChatOnly(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                qualityName = VideoQuality.CHAT_ONLY_QUALITY,
            )
        )
        // Never on TV
        assertFalse(
            PlayerFragment.shouldUseMobileCompactChatOnly(
                isTv = true,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                qualityName = VideoQuality.CHAT_ONLY_QUALITY,
            )
        )
        // Never in landscape
        assertFalse(
            PlayerFragment.shouldUseMobileCompactChatOnly(
                isTv = false,
                isPortrait = false,
                isMaximized = true,
                isCastActive = false,
                qualityName = VideoQuality.CHAT_ONLY_QUALITY,
            )
        )
        // Never when minimized
        assertFalse(
            PlayerFragment.shouldUseMobileCompactChatOnly(
                isTv = false,
                isPortrait = true,
                isMaximized = false,
                isCastActive = false,
                qualityName = VideoQuality.CHAT_ONLY_QUALITY,
            )
        )
        // Never when casting
        assertFalse(
            PlayerFragment.shouldUseMobileCompactChatOnly(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = true,
                qualityName = VideoQuality.CHAT_ONLY_QUALITY,
            )
        )
        // Never for Audio Only or regular video qualities
        assertFalse(
            PlayerFragment.shouldUseMobileCompactChatOnly(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                qualityName = VideoQuality.AUDIO_ONLY_QUALITY,
            )
        )
        assertFalse(
            PlayerFragment.shouldUseMobileCompactChatOnly(
                isTv = false,
                isPortrait = true,
                isMaximized = true,
                isCastActive = false,
                qualityName = VideoQuality.AUTO_QUALITY,
            )
        )
    }

    @Test
    fun playerLayoutPortraitHeight_usesStandard16x9OrClampedCompactHeight() {
        // 1080px wide -> standard 16:9 height = 607px
        assertEquals(607, PlayerLayout.resolvePortraitHeightPx(1080, 0))
        // Compact height of 324px (108dp @ 3x) stays 324px
        assertEquals(324, PlayerLayout.resolvePortraitHeightPx(1080, 324))
        // Compact height never exceeds 16:9 standard height on very narrow views
        assertEquals(180, PlayerLayout.resolvePortraitHeightPx(320, 400))
        // Compact dp conversion scales with density
        assertEquals(324, PlayerFragment.resolveMobileCompactChatOnlyHeightPx(3.0f))
    }

    @Test
    fun mediaSessionPlaybackSpeed_reports1xOnActiveTvLiveStreamsAnd0xWhenPaused() {
        // TV live stream (no seekbar) playing -> 1f (matches MultiStreamFragment)
        assertEquals(
            1f,
            ExoPlayerService.resolveMediaSessionPlaybackSpeed(
                isPlaying = true,
                showSeekbar = false,
                playerSpeed = 1f,
                isTv = true,
            ),
            0.001f,
        )
        // TV live stream paused -> 0f
        assertEquals(
            0f,
            ExoPlayerService.resolveMediaSessionPlaybackSpeed(
                isPlaying = false,
                showSeekbar = false,
                playerSpeed = 1f,
                isTv = true,
            ),
            0.001f,
        )
        // VOD with seekbar at 2x -> reports 2f
        assertEquals(
            2f,
            ExoPlayerService.resolveMediaSessionPlaybackSpeed(
                isPlaying = true,
                showSeekbar = true,
                playerSpeed = 2f,
                isTv = true,
            ),
            0.001f,
        )
        // Mobile live without seekbar keeps existing 0f behavior untouched
        assertEquals(
            0f,
            ExoPlayerService.resolveMediaSessionPlaybackSpeed(
                isPlaying = true,
                showSeekbar = false,
                playerSpeed = 1f,
                isTv = false,
            ),
            0.001f,
        )
    }

    @Test
    fun videoPositionsDiff_returnsOnlyChangedItemIndices() {
        val ids = listOf(101L, 102L, null, 103L)
        val initial = mapOf(101L to 5_000L, 102L to 10_000L)
        // Unchanged map -> zero updates
        assertEquals(emptyList<Int>(), VideosAdapter.findChangedPositionIndices(ids, initial, initial))
        // Single item updated + one new item added -> only those two indices
        val updated = mapOf(101L to 5_000L, 102L to 25_000L, 103L to 1_000L)
        assertEquals(listOf(1, 3), VideosAdapter.findChangedPositionIndices(ids, initial, updated))
        // Removed progress -> only removed item index
        val cleared = mapOf(102L to 25_000L, 103L to 1_000L)
        assertEquals(listOf(0), VideosAdapter.findChangedPositionIndices(ids, updated, cleared))
    }

    @Test
    fun chatDelayMode_bypassesAllDelaysInChatOnlyMode() {
        // Chat-Only bypass overrides Auto (1), Manual (2), and forced experimental Auto delay
        assertEquals(0, ChatViewModel.resolveEffectiveDelayMode(prefMode = 1, forceAuto = false, bypassDelay = true))
        assertEquals(0, ChatViewModel.resolveEffectiveDelayMode(prefMode = 2, forceAuto = false, bypassDelay = true))
        assertEquals(0, ChatViewModel.resolveEffectiveDelayMode(prefMode = 1, forceAuto = true, bypassDelay = true))
        assertEquals(0, ChatViewModel.resolveEffectiveDelayMode(prefMode = 0, forceAuto = true, bypassDelay = true))
        // Normal video playback keeps existing preference & forceAuto semantics untouched
        assertEquals(1, ChatViewModel.resolveEffectiveDelayMode(prefMode = 0, forceAuto = true, bypassDelay = false))
        assertEquals(2, ChatViewModel.resolveEffectiveDelayMode(prefMode = 2, forceAuto = false, bypassDelay = false))
        assertEquals(1, ChatViewModel.resolveEffectiveDelayMode(prefMode = 1, forceAuto = false, bypassDelay = false))
        assertEquals(0, ChatViewModel.resolveEffectiveDelayMode(prefMode = 0, forceAuto = false, bypassDelay = false))
    }

    @Test
    fun streamPictureEpoch_notReportedWhenLocalVideoOffOrIdle() {
        assertFalse(ExoPlayerService.shouldReportStreamPictureEpoch(localVideoOff = true, playbackState = Player.STATE_READY))
        assertFalse(ExoPlayerService.shouldReportStreamPictureEpoch(localVideoOff = false, playbackState = Player.STATE_IDLE))
        assertTrue(ExoPlayerService.shouldReportStreamPictureEpoch(localVideoOff = false, playbackState = Player.STATE_READY))
        assertTrue(ExoPlayerService.shouldReportStreamPictureEpoch(localVideoOff = false, playbackState = Player.STATE_BUFFERING))
    }
}
