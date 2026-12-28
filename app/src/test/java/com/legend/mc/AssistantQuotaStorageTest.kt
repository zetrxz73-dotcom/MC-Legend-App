package com.legend.mc

import android.content.Context
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AssistantQuotaStorageTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences(
            "mc_legend_quota_test",
            Context.MODE_PRIVATE
        ).edit().clear().commit()
    }

    @Test
    fun defaultSnapshotUsesFreePlan() {
        val snapshot = AssistantQuotaStorage.snapshot(context)
        assertNotNull(snapshot)
        assertEquals(AssistantPlan.FREE, snapshot?.plan)
        assertEquals(5, snapshot?.limit)
        assertEquals(0, snapshot?.used)
        assertEquals(5, snapshot?.remaining)
    }

    @Test
    fun reserveEnforcesFreeDailyLimit() {
        repeat(5) { index ->
            assertEquals(
                QuotaReserveResult.RESERVED,
                AssistantQuotaStorage.reserve(context, "request-$index")
            )
        }
        assertEquals(
            QuotaReserveResult.LIMIT_REACHED,
            AssistantQuotaStorage.reserve(context, "request-six")
        )
        assertEquals(5, AssistantQuotaStorage.snapshot(context)?.used)
    }

    @Test
    fun duplicateRequestCannotBeReservedTwice() {
        assertEquals(
            QuotaReserveResult.RESERVED,
            AssistantQuotaStorage.reserve(context, "same-request")
        )
        assertEquals(
            QuotaReserveResult.ALREADY_PROCESSED,
            AssistantQuotaStorage.reserve(context, "same-request")
        )
        assertEquals(1, AssistantQuotaStorage.snapshot(context)?.used)
    }

    @Test
    fun completedRequestRemainsChargedAndCannotRepeat() {
        assertEquals(
            QuotaReserveResult.RESERVED,
            AssistantQuotaStorage.reserve(context, "complete-request")
        )
        assertTrue(
            AssistantQuotaStorage.complete(context, "complete-request")
        )
        assertFalse(
            AssistantQuotaStorage.complete(context, "complete-request")
        )
        assertEquals(
            QuotaReserveResult.ALREADY_PROCESSED,
            AssistantQuotaStorage.reserve(context, "complete-request")
        )
        assertEquals(1, AssistantQuotaStorage.snapshot(context)?.used)
    }

    @Test
    fun refundReturnsQuotaOnlyOnce() {
        assertEquals(
            QuotaReserveResult.RESERVED,
            AssistantQuotaStorage.reserve(context, "refund-request")
        )
        assertTrue(
            AssistantQuotaStorage.refund(context, "refund-request")
        )
        assertFalse(
            AssistantQuotaStorage.refund(context, "refund-request")
        )
        assertEquals(
            QuotaReserveResult.ALREADY_REFUNDED,
            AssistantQuotaStorage.reserve(context, "refund-request")
        )
        assertEquals(0, AssistantQuotaStorage.snapshot(context)?.used)
    }

    @Test
    fun dailyRolloverResetsUsageAndKeepsRequestHistory() {
        val dayOne = Instant.parse("2026-12-28T12:00:00Z").toEpochMilli()
        val dayTwo = Instant.parse("2026-12-29T12:00:00Z").toEpochMilli()

        assertEquals(
            QuotaReserveResult.RESERVED,
            AssistantQuotaStorage.reserve(context, "old-request", dayOne)
        )
        val nextDay = AssistantQuotaStorage.snapshot(context, dayTwo)
        assertEquals(0, nextDay?.used)
        assertEquals(5, nextDay?.remaining)
        assertEquals(
            QuotaReserveResult.ALREADY_PROCESSED,
            AssistantQuotaStorage.reserve(context, "old-request", dayTwo)
        )
    }

    @Test
    fun refundFromPreviousPeriodDoesNotReduceCurrentUsage() {
        val dayOne = Instant.parse("2026-12-28T12:00:00Z").toEpochMilli()
        val dayTwo = Instant.parse("2026-12-29T12:00:00Z").toEpochMilli()

        assertEquals(
            QuotaReserveResult.RESERVED,
            AssistantQuotaStorage.reserve(context, "previous-request", dayOne)
        )
        assertEquals(
            QuotaReserveResult.RESERVED,
            AssistantQuotaStorage.reserve(context, "current-request", dayTwo)
        )
        assertTrue(
            AssistantQuotaStorage.refund(context, "previous-request", dayTwo)
        )
        assertEquals(1, AssistantQuotaStorage.snapshot(context, dayTwo)?.used)
        assertEquals(
            QuotaReserveResult.ALREADY_REFUNDED,
            AssistantQuotaStorage.reserve(context, "previous-request", dayTwo)
        )
    }

    @Test
    fun corruptedLedgerFailsClosed() {
        context.getSharedPreferences(
            "mc_legend_quota_test",
            Context.MODE_PRIVATE
        ).edit().putString("request_ledger", "{").commit()

        assertNull(AssistantQuotaStorage.snapshot(context))
        assertEquals(
            QuotaReserveResult.STORAGE_ERROR,
            AssistantQuotaStorage.reserve(context, "request")
        )
    }

    @Test
    fun invalidStoredPlanFailsClosed() {
        context.getSharedPreferences(
            "mc_legend_quota_test",
            Context.MODE_PRIVATE
        ).edit().putString("test_plan", "UNKNOWN_PLAN").commit()

        assertNull(AssistantQuotaStorage.snapshot(context))
        assertEquals(
            QuotaReserveResult.STORAGE_ERROR,
            AssistantQuotaStorage.reserve(context, "request")
        )
    }
}
