package com.legend.mc

import org.json.JSONArray
import org.json.JSONObject

/**
 * Import/export for MineHub world SETTINGS.
 *
 * Important: this transfers configuration only. It does not create or import
 * a playable Minecraft Bedrock .mcworld file.
 */
object WorldConfigTransfer {

    private const val FORMAT_VERSION = 1

    fun exportJson(context: android.content.Context): String {
        val result = WorldStorage.loadAllResult(context)
        check(result.success) {
            "تعذرت قراءة العوالم المحفوظة: ${result.error}"
        }
        val worlds = result.worlds
        val items = JSONArray()

        worlds.forEach { world ->
            items.put(
                JSONObject().apply {
                    put("name", world.name)
                    put("worldType", world.worldType)
                    put("difficulty", world.difficulty)
                    put("gameMode", world.gameMode)
                    put("seed", world.seed)
                    put("hardcore", world.hardcore)
                }
            )
        }

        return JSONObject().apply {
            put("format", "mc-legend-world-settings")
            put("version", FORMAT_VERSION)
            put("worlds", items)
        }.toString(2)
    }

    /**
     * Imports settings from a JSON string.
     * Existing worlds with the same name are updated by WorldStorage.save().
     */
    fun importJson(
        context: android.content.Context,
        json: String
    ): WorldImportResult {
        return try {
            val currentWorlds = WorldStorage.loadAllResult(context)
            check(currentWorlds.success) {
                "تعذرت قراءة العوالم الحالية، أوقفنا الاستيراد لحماية بياناتك: ${currentWorlds.error}"
            }

            val root = JSONObject(json)
            require(root.optString("format") == "mc-legend-world-settings") {
                "ملف غير تابع لإعدادات عوالم MineHub"
            }
            require(root.optInt("version", -1) == FORMAT_VERSION) {
                "إصدار ملف الإعدادات غير مدعوم"
            }

            val array = root.optJSONArray("worlds")
                ?: throw IllegalArgumentException("قائمة العوالم غير موجودة")

            val parsed = mutableListOf<WorldCreatorConfig>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val name = item.optString("name").trim()
                if (name.isEmpty()) continue

                val type = item.optString("worldType", "عالم الجزر")
                val difficulty = item.optString("difficulty", "عادي")
                val mode = item.optString("gameMode", "Survival")
                val hardcore = item.optBoolean("hardcore", false)

                require(type in WORLD_TYPES) { "نوع عالم غير معروف: $type" }
                require(difficulty in DIFFICULTIES) { "مستوى صعوبة غير معروف: $difficulty" }
                require(mode in GAME_MODES) { "نمط لعب غير معروف: $mode" }
                require(!hardcore || (difficulty == "جنوني" && mode == "Survival")) {
                    "إعدادات Hardcore غير متوافقة"
                }

                parsed.add(
                    WorldCreatorConfig(
                        name = name,
                        worldType = type,
                        difficulty = difficulty,
                        gameMode = mode,
                        seed = item.optString("seed", ""),
                        hardcore = hardcore
                    )
                )
            }

            var imported = 0
            parsed.forEach { config ->
                if (WorldStorage.save(context, config)) imported++
            }

            WorldImportResult(
                success = imported == parsed.size,
                importedCount = imported,
                message = if (imported == parsed.size) {
                    "تم استيراد $imported إعداد عالم"
                } else {
                    "تم استيراد $imported من ${parsed.size} إعداد"
                }
            )
        } catch (error: Exception) {
            WorldImportResult(
                success = false,
                importedCount = 0,
                message = error.message ?: "تعذر قراءة ملف الإعدادات"
            )
        }
    }

    val WORLD_TYPES = setOf(
        "عالم الجزر",
        "عالم الممالك",
        "عالم الغابات",
        "عالم البقاء",
        "عالم الكهوف"
    )

    val DIFFICULTIES = setOf("عادي", "صعب", "جنوني")
    val GAME_MODES = setOf("Survival", "Creative", "Adventure")
}

data class WorldImportResult(
    val success: Boolean,
    val importedCount: Int,
    val message: String
)
