package com.legend.mc

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class AssistantPlan(
    val limit: Int,
    val monthly: Boolean
) {
    FREE(5, false),
    PRO(300, true),
    VIP(1000, true)
}

data class QuotaSnapshot(
    val plan: AssistantPlan,
    val limit: Int,
    val used: Int,
    val remaining: Int,
    val periodKey: String
)

enum class QuotaReserveResult {
    RESERVED,
    ALREADY_PROCESSED,
    ALREADY_REFUNDED,
    LIMIT_REACHED,
    INVALID_REQUEST,
    STORAGE_ERROR
}

enum class QuotaRequestStatus {
    RESERVED,
    COMPLETED,
    REFUNDED
}

data class QuotaRequest(
    val periodKey: String,
    val status: QuotaRequestStatus
)

data class QuotaReserveOutcome(
    val result: QuotaReserveResult,
    val used: Int,
    val requests: Map<String, QuotaRequest>
)

data class QuotaRequestOutcome(
    val success: Boolean,
    val used: Int,
    val requests: Map<String, QuotaRequest>
)

object AssistantQuotaEngine {

    const val MAX_REQUEST_HISTORY = 10_000

    fun periodKey(plan: AssistantPlan, nowMillis: Long): String {
        val calendar = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"),
            Locale.US
        )
        calendar.timeInMillis = nowMillis

        val year = calendar.get(Calendar.YEAR)

        return if (plan.monthly) {
            String.format(
                Locale.US,
                "%s-%04d-%02d",
                plan.name,
                year,
                calendar.get(Calendar.MONTH) + 1
            )
        } else {
            String.format(
                Locale.US,
                "%s-%04d-%03d",
                plan.name,
                year,
                calendar.get(Calendar.DAY_OF_YEAR)
            )
        }
    }

    fun snapshot(
        plan: AssistantPlan,
        used: Int,
        nowMillis: Long
    ): QuotaSnapshot {
        val safeUsed = used.coerceIn(0, plan.limit)

        return QuotaSnapshot(
            plan = plan,
            limit = plan.limit,
            used = safeUsed,
            remaining = plan.limit - safeUsed,
            periodKey = periodKey(plan, nowMillis)
        )
    }

    fun reserve(
        plan: AssistantPlan,
        used: Int,
        requests: Map<String, QuotaRequest>,
        requestId: String,
        nowMillis: Long
    ): QuotaReserveOutcome {
        val id = requestId.trim()
        val safeUsed = used.coerceIn(0, plan.limit)

        if (id.isEmpty() || id.length > 128) {
            return QuotaReserveOutcome(
                QuotaReserveResult.INVALID_REQUEST,
                safeUsed,
                requests
            )
        }

        when (requests[id]?.status) {
            QuotaRequestStatus.RESERVED,
            QuotaRequestStatus.COMPLETED ->
                return QuotaReserveOutcome(
                    QuotaReserveResult.ALREADY_PROCESSED,
                    safeUsed,
                    requests
                )

            QuotaRequestStatus.REFUNDED ->
                return QuotaReserveOutcome(
                    QuotaReserveResult.ALREADY_REFUNDED,
                    safeUsed,
                    requests
                )

            null -> Unit
        }

        if (safeUsed >= plan.limit) {
            return QuotaReserveOutcome(
                QuotaReserveResult.LIMIT_REACHED,
                safeUsed,
                requests
            )
        }

        if (requests.size >= MAX_REQUEST_HISTORY) {
            return QuotaReserveOutcome(
                QuotaReserveResult.STORAGE_ERROR,
                safeUsed,
                requests
            )
        }

        val updated = requests.toMutableMap()
        updated[id] = QuotaRequest(
            periodKey = periodKey(plan, nowMillis),
            status = QuotaRequestStatus.RESERVED
        )

        return QuotaReserveOutcome(
            QuotaReserveResult.RESERVED,
            safeUsed + 1,
            updated
        )
    }

    fun complete(
        requests: Map<String, QuotaRequest>,
        requestId: String,
        used: Int
    ): QuotaRequestOutcome {
        val id = requestId.trim()
        val entry = requests[id]

        if (id.isEmpty() || entry?.status != QuotaRequestStatus.RESERVED) {
            return QuotaRequestOutcome(
                false,
                used.coerceAtLeast(0),
                requests
            )
        }

        val updated = requests.toMutableMap()
        updated[id] = entry.copy(status = QuotaRequestStatus.COMPLETED)

        return QuotaRequestOutcome(
            true,
            used.coerceAtLeast(0),
            updated
        )
    }

    fun refund(
        requests: Map<String, QuotaRequest>,
        requestId: String,
        currentPeriodKey: String,
        used: Int
    ): QuotaRequestOutcome {
        val id = requestId.trim()
        val entry = requests[id]
        val safeUsed = used.coerceAtLeast(0)

        if (id.isEmpty() || entry?.status != QuotaRequestStatus.RESERVED) {
            return QuotaRequestOutcome(false, safeUsed, requests)
        }

        val updated = requests.toMutableMap()
        updated[id] = entry.copy(status = QuotaRequestStatus.REFUNDED)

        val updatedUsed = if (entry.periodKey == currentPeriodKey) {
            (safeUsed - 1).coerceAtLeast(0)
        } else {
            safeUsed
        }

        return QuotaRequestOutcome(true, updatedUsed, updated)
    }
}
