package com.legend.mc

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

internal object AssistantQuotaStorage {

    private const val PREFS_NAME = "mc_legend_quota_test"
    private const val KEY_PLAN = "test_plan"
    private const val KEY_PERIOD = "period_key"
    private const val KEY_USED = "questions_used"
    private const val KEY_REQUESTS = "request_ledger"

    private val lock = Any()

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

    private fun readPlan(prefs: SharedPreferences): AssistantPlan? {
        val value = prefs.getString(KEY_PLAN, AssistantPlan.FREE.name)
            ?: AssistantPlan.FREE.name
        return runCatching { AssistantPlan.valueOf(value) }.getOrNull()
    }

    private fun readLedger(
        prefs: SharedPreferences
    ): LinkedHashMap<String, QuotaRequest>? {
        val raw = prefs.getString(KEY_REQUESTS, "{}") ?: "{}"

        return try {
            val json = JSONObject(raw)
            val result = LinkedHashMap<String, QuotaRequest>()
            val keys = json.keys()

            while (keys.hasNext()) {
                val id = keys.next()
                val item = json.optJSONObject(id) ?: return null
                val period = item.optString("periodKey", "")
                val status = runCatching {
                    QuotaRequestStatus.valueOf(item.optString("status", ""))
                }.getOrNull() ?: return null

                if (id.isBlank() || id.length > 128 || period.isBlank()) {
                    return null
                }

                result[id] = QuotaRequest(period, status)
            }

            if (result.size > AssistantQuotaEngine.MAX_REQUEST_HISTORY) {
                return null
            }

            result
        } catch (_: Exception) {
            null
        }
    }

    private fun save(
        prefs: SharedPreferences,
        plan: AssistantPlan,
        periodKey: String,
        used: Int,
        ledger: Map<String, QuotaRequest>
    ): Boolean {
        val json = JSONObject()

        ledger.forEach { (id, request) ->
            json.put(
                id,
                JSONObject()
                    .put("periodKey", request.periodKey)
                    .put("status", request.status.name)
            )
        }

        return prefs.edit()
            .putString(KEY_PLAN, plan.name)
            .putString(KEY_PERIOD, periodKey)
            .putInt(KEY_USED, used.coerceIn(0, plan.limit))
            .putString(KEY_REQUESTS, json.toString())
            .commit()
    }

    private data class State(
        val plan: AssistantPlan,
        val periodKey: String,
        val used: Int,
        val ledger: LinkedHashMap<String, QuotaRequest>
    )

    private fun readState(
        prefs: SharedPreferences,
        nowMillis: Long
    ): State? {
        val plan = readPlan(prefs) ?: return null
        val ledger = readLedger(prefs) ?: return null
        val period = AssistantQuotaEngine.periodKey(plan, nowMillis)
        val savedPeriod = prefs.getString(KEY_PERIOD, null)

        val used = if (savedPeriod == period) {
            prefs.getInt(KEY_USED, 0).coerceIn(0, plan.limit)
        } else {
            0
        }

        if (savedPeriod != period) {
            if (!save(prefs, plan, period, used, ledger)) return null
        }

        return State(plan, period, used, ledger)
    }

    // Snapshot period is calculated using the caller's timestamp.
    fun snapshot(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): QuotaSnapshot? = synchronized(lock) {
        val state = readState(preferences(context), nowMillis)
            ?: return@synchronized null

        AssistantQuotaEngine.snapshot(
            state.plan,
            state.used,
            nowMillis
        )
    }

    // Local testing only. This does not activate a real subscription.
    fun setTestPlan(
        context: Context,
        plan: AssistantPlan,
        nowMillis: Long = System.currentTimeMillis()
    ): QuotaSnapshot? = synchronized(lock) {
        val prefs = preferences(context)
        val ledger = readLedger(prefs) ?: return@synchronized null

        if (!prefs.edit().putString(KEY_PLAN, plan.name).commit()) {
            return@synchronized null
        }

        val state = readState(prefs, nowMillis)
            ?: return@synchronized null

        AssistantQuotaEngine.snapshot(
            state.plan,
            state.used,
            nowMillis
        )
    }

    fun reserve(
        context: Context,
        requestId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): QuotaReserveResult = synchronized(lock) {
        val prefs = preferences(context)
        val state = readState(prefs, nowMillis)
            ?: return@synchronized QuotaReserveResult.STORAGE_ERROR

        val outcome = AssistantQuotaEngine.reserve(
            state.plan,
            state.used,
            state.ledger,
            requestId,
            nowMillis
        )

        if (outcome.result != QuotaReserveResult.RESERVED) {
            return@synchronized outcome.result
        }

        if (!save(
                prefs,
                state.plan,
                state.periodKey,
                outcome.used,
                outcome.requests
            )
        ) {
            QuotaReserveResult.STORAGE_ERROR
        } else {
            QuotaReserveResult.RESERVED
        }
    }

    fun complete(
        context: Context,
        requestId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean = synchronized(lock) {
        val prefs = preferences(context)
        val state = readState(prefs, nowMillis) ?: return@synchronized false

        val outcome = AssistantQuotaEngine.complete(
            state.ledger,
            requestId,
            state.used
        )

        outcome.success && save(
            prefs,
            state.plan,
            state.periodKey,
            outcome.used,
            outcome.requests
        )
    }

    fun refund(
        context: Context,
        requestId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean = synchronized(lock) {
        val prefs = preferences(context)
        val state = readState(prefs, nowMillis) ?: return@synchronized false

        val outcome = AssistantQuotaEngine.refund(
            state.ledger,
            requestId,
            state.periodKey,
            state.used
        )

        outcome.success && save(
            prefs,
            state.plan,
            state.periodKey,
            outcome.used,
            outcome.requests
        )
    }
}
