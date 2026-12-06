package com.legend.mc

/**
 * إعدادات عالم تحدي البناء في MineHub.
 *
 * يجهّز إعدادات عالم تحدي البناء ليمررها محرك Bridger إلى مولّد عوالم Bedrock.
 */
object ChallengeWorldGenerator {

    const val BUILD_CHALLENGE_ID = "building"
    const val BUILD_CHALLENGE_NAME = "تحدي البناء"

    /**
     * ينشئ إعدادات العالم الأول لتحدي البناء.
     *
     * @param worldName الاسم الذي سيظهر داخل Minecraft.
     * @param seed بذرة اختيارية؛ اتركها فارغة لاستخدام بذرة عشوائية.
     */
    fun createBuildingChallengeConfig(
        worldName: String = "MineHub - تحدي البناء",
        seed: String = ""
    ): WorldCreatorConfig {
        return WorldCreatorConfig(
            name = worldName,
            worldType = "عالم البناء",
            difficulty = "عادي",
            gameMode = "Creative",
            seed = seed,
            hardcore = false
        )
    }
}
