package com.avakinradar.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class CheckSummaryHistoryTest {
    @Test fun successfulBaselineSummaryRoundTripsWithItsCatalogEvent() {
        val original = CheckSummary(
            checkedAt = 1_795_664_320_000L,
            state = CheckState.SUCCEEDED,
            receivedCount = 34,
            newCount = 0,
            changedCount = 0,
            removedCount = 0,
            unchangedCount = 34,
            events = listOf(
                CheckEvent(1_795_664_320_000L, "baseline_captured", "Первый каталог сохранён как базовый снимок: 34 предложений."),
                CheckEvent(1_795_664_320_001L, "result_saved", "Снимок и статистика сохранены.")
            )
        )

        val restored = decodeCheckSummary(encodeCheckSummary(original).toString())

        assertNotNull(restored)
        assertEquals(original.checkedAt, restored!!.checkedAt)
        assertEquals(CheckState.SUCCEEDED, restored.state)
        assertEquals(34, restored.receivedCount)
        assertEquals(0, restored.newCount)
        assertEquals(34, restored.unchangedCount)
        assertEquals(listOf("baseline_captured", "result_saved"), restored.events.map { it.stage })
    }

    @Test fun successfulChangeSummaryRoundTripsOfferCounters() {
        val original = CheckSummary(
            checkedAt = 1_795_664_326_000L,
            state = CheckState.SUCCEEDED,
            receivedCount = 34,
            newCount = 1,
            changedCount = 2,
            removedCount = 1,
            unchangedCount = 30,
            events = listOf(CheckEvent(1_795_664_326_000L, "comparison_completed", "Сравнение завершено."))
        )

        val restored = decodeCheckSummary(encodeCheckSummary(original).toString())

        assertNotNull(restored)
        assertEquals(1, restored!!.newCount)
        assertEquals(2, restored.changedCount)
        assertEquals(1, restored.removedCount)
        assertEquals(30, restored.unchangedCount)
    }
}
