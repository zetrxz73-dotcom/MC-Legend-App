package com.legend.mc

data class HardcoreWorldRules(
    val difficulty: String = "جنوني",
    val gameMode: String = "Survival",
    val allowCheats: Boolean = false,
    val keepInventory: Boolean = false,
    val permanentDeath: Boolean = true
)

object HardcoreWorld {

    fun createRules(enabled: Boolean): HardcoreWorldRules? {
        if (!enabled) return null

        return HardcoreWorldRules()
    }

    fun validate(config: WorldCreatorConfig): Boolean {
        return config.hardcore &&
            config.difficulty == "جنوني" &&
            config.gameMode == "Survival"
    }
}
