package com.github.andreyasadchy.xtra.ui.player

import com.github.andreyasadchy.xtra.util.BufferPresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Release1419LogicTest {

    @Test
    fun forceNormalLiveSpeed_locksSecondarySwapBackupAndActiveAdBreaksTo1x() {
        // Secondary Swap backup player always stays at steady 1.0x
        assertTrue(ExoPlayerService.shouldForceNormalLiveSpeed(isSecondary = true, isAdBreakActive = false))
        assertTrue(ExoPlayerService.shouldForceNormalLiveSpeed(isSecondary = true, isAdBreakActive = true))
        // Main player during Swap / Swap+ ad break stays at steady 1.0x
        assertTrue(ExoPlayerService.shouldForceNormalLiveSpeed(isSecondary = false, isAdBreakActive = true))
        // Main player during normal live playback allows configured catch-up
        assertFalse(ExoPlayerService.shouldForceNormalLiveSpeed(isSecondary = false, isAdBreakActive = false))
    }

    @Test
    fun secondaryLiveConfigOffsets_leaveMaxOffsetUnsetWhenCustomSpeedDisabled() {
        // Secondary player passes maxSpeed = null (allowCustomLiveSpeed = false) -> no maxOffsetMs clamp
        assertEquals(
            2000L to null,
            ExoPlayerService.resolveLiveConfigOffsetsMs(
                rawTargetOffsetMs = 2000L,
                preset = BufferPresets.PRESET_CUSTOM,
                swapPlusActive = false,
                maxSpeed = null,
            ),
        )
    }
}
