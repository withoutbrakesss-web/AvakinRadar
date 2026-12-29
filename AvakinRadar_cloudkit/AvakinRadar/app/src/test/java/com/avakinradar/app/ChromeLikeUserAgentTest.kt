package com.avakinradar.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChromeLikeUserAgentTest {
    private val system = "Mozilla/5.0 (Linux; Android 16; 2407FRK8EG Build/BP2A) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/131.0.0.0 Mobile Safari/537.36; wv"
    private val systemWv = "Mozilla/5.0 (Linux; Android 16; K; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/131.0.0.0 Mobile Safari/537.36"

    @Test fun removesWebViewMarkers() {
        val ua = chromeLikeUserAgent(systemWv)
        assertTrue(!ua.contains("; wv") && !ua.contains("Version/4.0"))
        assertTrue(ua.contains("Chrome/131.0.0.0 Mobile Safari/537.36"))
    }

    @Test fun isIdempotentSoRepeatedSwitchingCannotCorruptTheString() {
        val once = chromeLikeUserAgent(systemWv)
        assertEquals(once, chromeLikeUserAgent(once))
        var ua = systemWv
        repeat(10) { ua = chromeLikeUserAgent(systemWv) } // every switch starts from the system default
        assertEquals(once, ua)
    }

    @Test fun nullNeverBecomesTheTextNull() {
        assertEquals("", chromeLikeUserAgent(null))
        assertTrue(!chromeLikeUserAgent(null).contains("null"))
    }

    @Test fun removesMarkersFromSystemUserAgent() = assertEquals(system.replace("; wv", "").replace("Version/4.0 ", ""), chromeLikeUserAgent(system))

    @Test fun widthComparisonKeepsAllNumbersAndMakesNoCausalClaim() {
        val text = widthComparisonText(widthPx = 1220, density = 2.75f, innerWidth = 375)
        assertTrue(text, text.contains("1220px") && text.contains("2.75") && text.contains("444 css px") && text.contains("375") && text.contains("разница = 69"))
        assertTrue(text, !text.contains("масштабирует") && !text.contains("РАСХОЖДЕНИЕ"))
    }

    @Test fun widthComparisonHandlesMissingData() {
        assertTrue(widthComparisonText(0, 2.75f, 375).contains("нет данных"))
        assertTrue(widthComparisonText(1220, 0f, 375).contains("нет данных"))
        assertTrue(widthComparisonText(1220, 2.75f, -1).contains("нет данных"))
    }
}
