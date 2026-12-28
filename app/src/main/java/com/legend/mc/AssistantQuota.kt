package com.legend.mc

/**
 * Compatibility facade.
 * Quota models and calculations live in AssistantQuotaEngine.
 */
object AssistantQuota {

    fun periodKey(plan: AssistantPlan, nowMillis: Long): String =
        AssistantQuotaEngine.periodKey(plan, nowMillis)
}
