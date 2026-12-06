package com.legend.mc

/**
 * إعدادات إنشاء عوالم تحديات MineHub باستخدام محرك Bridger.
 */
object ChallengeWorldGenerator {

    const val SURVIVAL_CHALLENGE_ID = "survival"
    const val SKY_CHALLENGE_ID = "sky"
    const val VILLAGER_CHALLENGE_ID = "villager"
    const val CAVES_CHALLENGE_ID = "caves"
    const val BUILD_CHALLENGE_ID = "building"

    private fun createConfig(
        worldName: String,
        worldType: String,
        gameMode: String = "Survival",
        seed: String = ""
    ): WorldCreatorConfig {
        return WorldCreatorConfig(
            name = worldName,
            worldType = worldType,
            difficulty = "عادي",
            gameMode = gameMode,
            seed = seed,
            hardcore = false
        )
    }

    fun createSurvivalChallengeConfig(
        worldName: String = "MineHub - تحدي البقاء",
        seed: String = ""
    ): WorldCreatorConfig = createConfig(
        worldName = worldName,
        worldType = "عالم البقاء",
        seed = seed
    )

    fun createSkyChallengeConfig(
        worldName: String = "MineHub - تحدي السماء",
        seed: String = ""
    ): WorldCreatorConfig = createConfig(
        worldName = worldName,
        worldType = "عالم السماء",
        seed = seed
    )

    fun createVillagerChallengeConfig(
        worldName: String = "MineHub - تحدي القروي",
        seed: String = ""
    ): WorldCreatorConfig = createConfig(
        worldName = worldName,
        worldType = "عالم القروي",
        seed = seed
    )

    fun createCavesChallengeConfig(
        worldName: String = "MineHub - تحدي الكهوف",
        seed: String = ""
    ): WorldCreatorConfig = createConfig(
        worldName = worldName,
        worldType = "عالم الكهوف",
        seed = seed
    )

    fun createBuildingChallengeConfig(
        worldName: String = "MineHub - تحدي البناء",
        seed: String = ""
    ): WorldCreatorConfig = createConfig(
        worldName = worldName,
        worldType = "عالم البناء",
        gameMode = "Creative",
        seed = seed
    )
}
