package com.legend.mc

import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class AssistantQuotaEngineTest {

    private fun time(value: String) = Instant.parse(value).toEpochMilli()

    @Test
    fun planLimitsAreCorrect() {
        assertEquals(5, AssistantPlan.FREE.limit)
        assertEquals(300, AssistantPlan.PRO.limit)
        assertEquals(1000, AssistantPlan.VIP.limit)
        assertFalse(AssistantPlan.FREE.monthly)
        assertTrue(AssistantPlan.PRO.monthly)
        assertTrue(AssistantPlan.VIP.monthly)
    }

    @Test
    fun snapshotClampsUsageToPlanLimit() {
        val now = time("2026-12-25T12:00:00Z")
        val over = AssistantQuotaEngine.snapshot(AssistantPlan.FREE, 99, now)
        val negative = AssistantQuotaEngine.snapshot(AssistantPlan.FREE, -4, now)

        assertEquals(5, over.used)
        assertEquals(0, over.remaining)
        assertEquals(0, negative.used)
        assertEquals(5, negative.remaining)
    }

    @Test
    fun freePlanAllowsFiveReservationsOnly() {
        val now = time("2026-12-25T12:00:00Z")
        var used = 0
        var requests = emptyMap<String, QuotaRequest>()

        repeat(5) { index ->
            val result = AssistantQuotaEngine.reserve(
                AssistantPlan.FREE, used, requests, "free-$index", now
            )
            assertEquals(QuotaReserveResult.RESERVED, result.result)
            used = result.used
            requests = result.requests
        }

        val sixth = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, used, requests, "free-sixth", now
        )
        assertEquals(QuotaReserveResult.LIMIT_REACHED, sixth.result)
        assertEquals(5, sixth.used)
    }

    @Test
    fun paidPlansRespectTheirLimits() {
        val now = time("2026-12-25T12:00:00Z")

        listOf(
            AssistantPlan.PRO to 300,
            AssistantPlan.VIP to 1000
        ).forEach { (plan, limit) ->
            var used = 0
            var requests = emptyMap<String, QuotaRequest>()

            repeat(limit) { index ->
                val result = AssistantQuotaEngine.reserve(
                    plan, used, requests, "${plan.name}-$index", now
                )
                assertEquals(QuotaReserveResult.RESERVED, result.result)
                used = result.used
                requests = result.requests
            }

            val extra = AssistantQuotaEngine.reserve(
                plan, used, requests, "${plan.name}-extra", now
            )
            assertEquals(QuotaReserveResult.LIMIT_REACHED, extra.result)
            assertEquals(limit, extra.used)
        }
    }

    @Test
    fun dailyPeriodChangesAtUtcMidnight() {
        val before = AssistantQuotaEngine.periodKey(
            AssistantPlan.FREE, time("2026-12-25T23:59:59Z")
        )
        val after = AssistantQuotaEngine.periodKey(
            AssistantPlan.FREE, time("2026-12-26T00:00:00Z")
        )
        assertNotEquals(before, after)
    }

    @Test
    fun monthlyPeriodChangesAtUtcMonthBoundary() {
        val before = AssistantQuotaEngine.periodKey(
            AssistantPlan.PRO, time("2026-12-31T23:59:59Z")
        )
        val after = AssistantQuotaEngine.periodKey(
            AssistantPlan.PRO, time("2027-01-01T00:00:00Z")
        )
        assertNotEquals(before, after)
    }

    @Test
    fun sameRequestCannotBeReservedTwice() {
        val now = time("2026-12-25T12:00:00Z")
        val first = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, 0, emptyMap(), "request-1", now
        )
        val second = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, first.used, first.requests, "request-1", now
        )

        assertEquals(QuotaReserveResult.RESERVED, first.result)
        assertEquals(QuotaReserveResult.ALREADY_PROCESSED, second.result)
        assertEquals(1, second.used)
    }

    @Test
    fun completedRequestCannotBeReservedAgain() {
        val now = time("2026-12-25T12:00:00Z")
        val reserved = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, 0, emptyMap(), "request-2", now
        )
        val completed = AssistantQuotaEngine.complete(
            reserved.requests, "request-2", reserved.used
        )
        val repeated = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, completed.used, completed.requests, "request-2", now
        )

        assertTrue(completed.success)
        assertEquals(
            QuotaRequestStatus.COMPLETED,
            completed.requests["request-2"]?.status
        )
        assertEquals(QuotaReserveResult.ALREADY_PROCESSED, repeated.result)
        assertEquals(1, repeated.used)
    }

    @Test
    fun completingRequestDoesNotChangeUsage() {
        val now = time("2026-12-25T12:00:00Z")
        val reserved = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, 0, emptyMap(), "request-3", now
        )
        val completed = AssistantQuotaEngine.complete(
            reserved.requests, "request-3", reserved.used
        )

        assertTrue(completed.success)
        assertEquals(1, completed.used)
        assertFalse(
            AssistantQuotaEngine.complete(
                completed.requests, "request-3", completed.used
            ).success
        )
    }

    @Test
    fun refundDecrementsUsageOnlyOnce() {
        val now = time("2026-12-25T12:00:00Z")
        val reserved = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, 0, emptyMap(), "request-4", now
        )
        val period = AssistantQuotaEngine.periodKey(AssistantPlan.FREE, now)
        val refunded = AssistantQuotaEngine.refund(
            reserved.requests, "request-4", period, reserved.used
        )
        val repeated = AssistantQuotaEngine.refund(
            refunded.requests, "request-4", period, refunded.used
        )

        assertTrue(refunded.success)
        assertEquals(0, refunded.used)
        assertFalse(repeated.success)
        assertEquals(0, repeated.used)
    }

    @Test
    fun oldPeriodRefundDoesNotReduceCurrentUsage() {
        val oldTime = time("2026-12-25T23:00:00Z")
        val newTime = time("2026-12-26T01:00:00Z")
        val reserved = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, 0, emptyMap(), "old-request", oldTime
        )
        val newPeriod = AssistantQuotaEngine.periodKey(
            AssistantPlan.FREE, newTime
        )
        val refunded = AssistantQuotaEngine.refund(
            reserved.requests, "old-request", newPeriod, 2
        )

        assertTrue(refunded.success)
        assertEquals(2, refunded.used)
    }

    @Test
    fun requestHistoryLimitFailsWithoutEvictingEntries() {
        val requests = (0 until AssistantQuotaEngine.MAX_REQUEST_HISTORY)
            .associate { "id-$it" to QuotaRequest("period", QuotaRequestStatus.COMPLETED) }

        val result = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, 0, requests, "new-id",
            time("2026-12-25T12:00:00Z")
        )

        assertEquals(QuotaReserveResult.STORAGE_ERROR, result.result)
        assertEquals(AssistantQuotaEngine.MAX_REQUEST_HISTORY, result.requests.size)
    }

    @Test
    fun invalidRequestIdsAreRejected() {
        val now = time("2026-12-25T12:00:00Z")
        listOf("", "   ", "x".repeat(129)).forEach { id ->
            val result = AssistantQuotaEngine.reserve(
                AssistantPlan.FREE, 0, emptyMap(), id, now
            )
            assertEquals(QuotaReserveResult.INVALID_REQUEST, result.result)
        }
    }

    @Test
    fun requestIdIsTrimmedConsistently() {
        val now = time("2026-12-25T12:00:00Z")
        val first = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, 0, emptyMap(), "  request-5  ", now
        )
        val second = AssistantQuotaEngine.reserve(
            AssistantPlan.FREE, first.used, first.requests, "request-5", now
        )

        assertEquals(QuotaReserveResult.RESERVED, first.result)
        assertTrue(first.requests.containsKey("request-5"))
        assertEquals(QuotaReserveResult.ALREADY_PROCESSED, second.result)
    }
}
