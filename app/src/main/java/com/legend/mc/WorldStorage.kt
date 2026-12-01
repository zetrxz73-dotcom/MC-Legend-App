package com.legend.mc

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object WorldStorage {

    private const val PREFS_NAME = "mc_legend_worlds"
    private const val WORLDS_KEY = "saved_worlds"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(context: Context, config: WorldCreatorConfig): Boolean {
        return try {
            val worlds = loadAll(context).toMutableList()
            worlds.removeAll { it.name == config.name }
            worlds.add(config)

            val array = JSONArray()

            worlds.forEach { world ->
                array.put(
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

            preferences(context).edit()
                .putString(WORLDS_KEY, array.toString())
                .commit()
        } catch (_: Exception) {
            false
        }
    }

    fun loadAll(context: Context): List<WorldCreatorConfig> {
        return try {
            val saved = preferences(context).getString(WORLDS_KEY, null)
                ?: return emptyList()

            val array = JSONArray(saved)
            val worlds = mutableListOf<WorldCreatorConfig>()

            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue

                val name = item.optString("name").trim()
                if (name.isEmpty()) continue

                worlds.add(
                    WorldCreatorConfig(
                        name = name,
                        worldType = item.optString("worldType", "عالم الجزر"),
                        difficulty = item.optString("difficulty", "عادي"),
                        gameMode = item.optString("gameMode", "Survival"),
                        seed = item.optString("seed", ""),
                        hardcore = item.optBoolean("hardcore", false)
                    )
                )
            }

            worlds
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun delete(context: Context, worldName: String): Boolean {
        return try {
            val worlds = loadAll(context)
                .filterNot { it.name == worldName }

            val array = JSONArray()

            worlds.forEach { world ->
                array.put(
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

            preferences(context).edit()
                .putString(WORLDS_KEY, array.toString())
                .commit()
        } catch (_: Exception) {
            false
        }
    }
}
