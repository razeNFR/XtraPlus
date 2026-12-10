package com.github.andreyasadchy.xtra.ui.player

import com.github.andreyasadchy.xtra.XtraModule
import com.github.andreyasadchy.xtra.repository.GraphQLRepository
import com.github.andreyasadchy.xtra.repository.PlayerRepository
import com.github.andreyasadchy.xtra.util.C
import com.github.andreyasadchy.xtra.util.TwitchApiHelper
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.Executors
import kotlin.random.Random

class Release1418StreamHttpTest {

    @Test
    fun `stream request sanitizer enforces okhttp 4_12_0 UA and strips forbidden headers`() {
        val original = Request.Builder()
            .url("https://gql.twitch.tv/gql")
            .header("User-Agent", "okhttp/5.5.1")
            .header("Origin", "https://www.twitch.tv")
            .header("Referer", "https://www.twitch.tv/shroud")
            .header("X-Device-Id", "deadbeef1234")
            .header("Client-Integrity", "v4.public.test")
            .header(C.HEADER_CLIENT_ID, "kimne78kx3ncx6brgo4mv6wki5h1ko")
            .header(C.HEADER_TOKEN, "OAuth web_token_123")
            .header("Content-Type", "application/json")
            .build()

        val cleaned = XtraModule.sanitizeStreamRequest(original)

        assertEquals(XtraModule.STREAM_USER_AGENT, cleaned.header("User-Agent"))
        assertEquals("okhttp/4.12.0", cleaned.header("User-Agent"))
        assertNull(cleaned.header("Origin"))
        assertNull(cleaned.header("Referer"))
        assertNull(cleaned.header("X-Device-Id"))
        assertNull(cleaned.header("Client-Integrity"))
        assertEquals("kimne78kx3ncx6brgo4mv6wki5h1ko", cleaned.header(C.HEADER_CLIENT_ID))
        assertEquals("OAuth web_token_123", cleaned.header(C.HEADER_TOKEN))
        assertEquals("application/json", cleaned.header("Content-Type"))
    }

    @Test
    fun `sanitizeStreamTokenHeaders never injects X-Device-Id when integrity is disabled`() {
        val headers = mapOf(
            C.HEADER_CLIENT_ID to "kimne78kx3ncx6brgo4mv6wki5h1ko",
            C.HEADER_TOKEN to "OAuth web_token_123",
            "X-Device-Id" to "should-be-removed",
            "Client-Integrity" to "should-be-removed",
            "Origin" to "https://www.twitch.tv",
            "Referer" to "https://www.twitch.tv/",
        )

        val cleaned = PlayerRepository.sanitizeStreamTokenHeaders(headers, enableIntegrity = false)

        assertEquals(
            mapOf(
                C.HEADER_CLIENT_ID to "kimne78kx3ncx6brgo4mv6wki5h1ko",
                C.HEADER_TOKEN to "OAuth web_token_123",
            ),
            cleaned,
        )
        assertFalse(cleaned.keys.any { it.equals("X-Device-Id", ignoreCase = true) })
    }

    @Test
    fun `sanitizeStreamTokenHeaders preserves integrity headers when enableIntegrity is true`() {
        val headers = mapOf(
            C.HEADER_CLIENT_ID to "kimne78kx3ncx6brgo4mv6wki5h1ko",
            C.HEADER_TOKEN to "OAuth web_token_123",
            "X-Device-Id" to "integrity-device-id",
            "Client-Integrity" to "v4.public.integrity",
        )

        val kept = PlayerRepository.sanitizeStreamTokenHeaders(headers, enableIntegrity = true)

        assertEquals(headers, kept)
    }

    @Test
    fun `android stream headers use ANDROID_STREAM_CLIENT_ID when strictly anonymous`() {
        val resolved = TwitchApiHelper.resolveAndroidStreamHeaders(
            enableIntegrity = false,
            includeToken = false,
            defaultGqlHeaders = {
                mapOf(
                    C.HEADER_CLIENT_ID to "ue6666qo983tsx6so1t0vnawi233wa",
                    C.HEADER_TOKEN to "OAuth tv_code_token",
                )
            },
        )

        assertEquals(
            mapOf(C.HEADER_CLIENT_ID to TwitchApiHelper.ANDROID_STREAM_CLIENT_ID),
            resolved,
        )
        assertEquals("kd1unb4b3q4t58fwlpcbzcbnm76a8fp", resolved[C.HEADER_CLIENT_ID])
        assertNull(resolved[C.HEADER_TOKEN])
    }

    @Test
    fun `android stream headers never pair GQL_TOKEN2 with ANDROID_STREAM_CLIENT_ID`() {
        val tvHeaders = mapOf(
            C.HEADER_CLIENT_ID to "ue6666qo983tsx6so1t0vnawi233wa",
            C.HEADER_TOKEN to "OAuth tv_code_token",
        )

        val resolved = TwitchApiHelper.resolveAndroidStreamHeaders(
            enableIntegrity = false,
            includeToken = true,
            defaultGqlHeaders = { tvHeaders },
        )

        assertEquals("ue6666qo983tsx6so1t0vnawi233wa", resolved[C.HEADER_CLIENT_ID])
        assertEquals("OAuth tv_code_token", resolved[C.HEADER_TOKEN])
    }

    @Test
    fun `android stream headers fall back to ANDROID_STREAM_CLIENT_ID when includeToken has no GQL_TOKEN2`() {
        val resolved = TwitchApiHelper.resolveAndroidStreamHeaders(
            enableIntegrity = false,
            includeToken = true,
            defaultGqlHeaders = { mapOf(C.HEADER_CLIENT_ID to "ue6666qo983tsx6so1t0vnawi233wa") },
        )

        assertEquals(
            mapOf(C.HEADER_CLIENT_ID to TwitchApiHelper.ANDROID_STREAM_CLIENT_ID),
            resolved,
        )
        assertNull(resolved[C.HEADER_TOKEN])
    }

    @Test
    fun `android stream headers bypass ANDROID_STREAM_CLIENT_ID when enableIntegrity is true`() {
        val integrityHeaders = mapOf(
            C.HEADER_CLIENT_ID to "kimne78kx3ncx6brgo4mv6wki5h1ko",
            C.HEADER_TOKEN to "OAuth web_token",
            "Client-Integrity" to "v4.public.valid",
            "X-Device-Id" to "real-device",
        )

        val resolvedAuth = TwitchApiHelper.resolveAndroidStreamHeaders(
            enableIntegrity = true,
            includeToken = true,
            defaultGqlHeaders = { integrityHeaders },
        )
        assertEquals(integrityHeaders, resolvedAuth)

        val resolvedAnon = TwitchApiHelper.resolveAndroidStreamHeaders(
            enableIntegrity = true,
            includeToken = false,
            defaultGqlHeaders = { integrityHeaders },
        )
        assertEquals("kimne78kx3ncx6brgo4mv6wki5h1ko", resolvedAnon[C.HEADER_CLIENT_ID])
        assertEquals("v4.public.valid", resolvedAnon["Client-Integrity"])
        assertNull(resolvedAnon[C.HEADER_TOKEN])
    }

    @Test
    fun `primary fallback to site applies to Swap popout and Swap+ embed only`() {
        assertTrue(ExoPlayerService.shouldFallbackPrimaryToSite(swapPlusActive = true, swapAdblockEnabled = true, resolvedPlayerType = "embed"))
        assertTrue(ExoPlayerService.shouldFallbackPrimaryToSite(swapPlusActive = false, swapAdblockEnabled = true, resolvedPlayerType = "popout"))
        assertFalse(ExoPlayerService.shouldFallbackPrimaryToSite(swapPlusActive = false, swapAdblockEnabled = false, resolvedPlayerType = "popout"))
        assertFalse(ExoPlayerService.shouldFallbackPrimaryToSite(swapPlusActive = false, swapAdblockEnabled = true, resolvedPlayerType = "site"))
        assertFalse(ExoPlayerService.shouldFallbackPrimaryToSite(swapPlusActive = true, swapAdblockEnabled = true, resolvedPlayerType = "site"))
    }

    @Test
    fun `codecs stay intact for Swap 1440p and Swap+ avc1`() {
        assertEquals(
            "av1,h265,h264",
            ExoPlayerService.resolveSupportedCodecs(null, "av1,h265,h264", swapPlusActive = false),
        )
        assertEquals(
            "avc1",
            ExoPlayerService.resolveSupportedCodecs(null, "av1,h265,h264", swapPlusActive = true),
        )
    }

    @Test
    fun `usher random p parameter stays within 100000 to 9999999`() {
        val rng = Random(42)
        repeat(1_000) {
            val p = PlayerRepository.nextUsherRandomParam(rng)
            assertTrue("Expected p >= 100000, got $p", p >= 100_000)
            assertTrue("Expected p <= 9999999, got $p", p <= 9_999_999)
        }
    }

    @Test
    fun `persisted PlaybackAccessToken body normalizes login to lowercase`() {
        val repo = GraphQLRepository(
            httpEngine = lazy { null },
            cronetEngine = lazy { null },
            cronetExecutor = lazy { Executors.newSingleThreadExecutor() },
            okHttpClient = lazy { OkHttpClient() },
            json = Json { ignoreUnknownKeys = true },
        )
        val body = repo.getPlaybackAccessTokenRequestBody("  Caedrel  ", "", "web", "popout")

        assertTrue(body.contains("\"login\":\"caedrel\""))
        assertTrue(body.contains("\"isLive\":true"))
        assertTrue(body.contains("\"isVod\":false"))
        assertTrue(body.contains("\"playerType\":\"popout\""))
        assertTrue(body.contains("\"platform\":\"web\""))
        assertTrue(body.contains("ed230aa1e33e07eebb8928504583da78a5173989fadfb1ac94be06a04f3cdbe9"))
    }
}
