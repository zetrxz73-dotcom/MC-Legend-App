package com.legend.mc

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object WorldStorage {

    private const val PREFS_NAME = "mc_legend_worlds"
    private const val WORLDS_KEY = "saved_worlds"

    private const val KEY_ALIAS = "MineHubWorldStorageKey"
    private const val ENCRYPTED_PREFIX = "MINEHUB_ENC_V1:"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val AAD = "MineHub.WorldStorage.v1"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getSecretKey(createIfMissing: Boolean): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        check(createIfMissing) {
            "The encryption key is missing; stored worlds cannot be decrypted."
        }

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()

        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey(createIfMissing = true))
        cipher.updateAAD(AAD.toByteArray(Charsets.UTF_8))

        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val data = Base64.encodeToString(encrypted, Base64.NO_WRAP)

        return "$ENCRYPTED_PREFIX$iv:$data"
    }

    private fun decrypt(value: String): String {
        require(value.startsWith(ENCRYPTED_PREFIX)) {
            "Unknown encrypted data format"
        }

        val payload = value.removePrefix(ENCRYPTED_PREFIX)
        val separator = payload.indexOf(':')

        require(separator > 0 && separator < payload.lastIndex) {
            "Invalid encrypted data"
        }

        val iv = Base64.decode(payload.substring(0, separator), Base64.NO_WRAP)
        val encrypted = Base64.decode(payload.substring(separator + 1), Base64.NO_WRAP)

        require(iv.size == 12) {
            "Invalid encryption IV"
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getSecretKey(createIfMissing = false),
            GCMParameterSpec(128, iv)
        )
        cipher.updateAAD(AAD.toByteArray(Charsets.UTF_8))

        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    private fun serialize(worlds: List<WorldCreatorConfig>): String {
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

        return array.toString()
    }

    private fun parse(json: String): List<WorldCreatorConfig> {
        val array = JSONArray(json)
        val worlds = mutableListOf<WorldCreatorConfig>()

        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("سجل عالم تالف في الموضع $index")

            val name = item.optString("name").trim()
            require(name.isNotEmpty()) {
                "اسم عالم مفقود في الموضع $index"
            }

            val worldType = item.optString("worldType", "عالم الجزر")
            val difficulty = item.optString("difficulty", "عادي")
            val gameMode = item.optString("gameMode", "Survival")
            val hardcore = item.optBoolean("hardcore", false)

            require(worldType in WorldConfigTransfer.WORLD_TYPES) { "نوع عالم غير صالح: $name" }
            require(difficulty in WorldConfigTransfer.DIFFICULTIES) { "صعوبة غير صالحة: $name" }
            require(gameMode in WorldConfigTransfer.GAME_MODES) { "نمط لعب غير صالح: $name" }
            require(!hardcore || (difficulty == "جنوني" && gameMode == "Survival")) {
                "إعدادات Hardcore غير متوافقة: $name"
            }

            worlds.add(
                WorldCreatorConfig(
                    name = name,
                    worldType = worldType,
                    difficulty = difficulty,
                    gameMode = gameMode,
                    seed = item.optString("seed", ""),
                    hardcore = hardcore
                )
            )
        }

        return worlds
    }

    private fun readWorlds(context: Context): List<WorldCreatorConfig> {
        val prefs = preferences(context)
        val stored = prefs.getString(WORLDS_KEY, null)
            ?: return emptyList()

        val plainText: String
        val needsMigration: Boolean

        if (stored.startsWith(ENCRYPTED_PREFIX)) {
            plainText = decrypt(stored)
            needsMigration = false
        } else {
            require(stored.trimStart().startsWith("[")) {
                "Unknown or damaged world storage"
            }
            plainText = stored
            needsMigration = true
        }

        val worlds = parse(plainText)

        // Replace legacy plaintext only after successful encryption.
        if (needsMigration) {
            val encrypted = encrypt(plainText)
            check(
                prefs.edit()
                    .putString(WORLDS_KEY, encrypted)
                    .commit()
            ) {
                "Failed to migrate world storage."
            }
        }

        return worlds
    }

    private fun writeWorlds(
        context: Context,
        worlds: List<WorldCreatorConfig>
    ): Boolean {
        val encrypted = encrypt(serialize(worlds))

        return preferences(context).edit()
            .putString(WORLDS_KEY, encrypted)
            .commit()
    }

    fun save(context: Context, config: WorldCreatorConfig): Boolean {
        return try {
            require(config.name.isNotBlank()) { "اسم العالم لا يمكن أن يكون فارغًا" }
            require(config.worldType in WorldConfigTransfer.WORLD_TYPES) { "نوع عالم غير صالح" }
            require(config.difficulty in WorldConfigTransfer.DIFFICULTIES) { "صعوبة غير صالحة" }
            require(config.gameMode in WorldConfigTransfer.GAME_MODES) { "نمط لعب غير صالح" }
            require(!config.hardcore || (config.difficulty == "جنوني" && config.gameMode == "Survival")) {
                "إعدادات Hardcore غير متوافقة"
            }

            val worlds = readWorlds(context).toMutableList()
            worlds.removeAll { it.name == config.name }
            worlds.add(config)
            writeWorlds(context, worlds)
        } catch (_: Exception) {
            false
        }
    }

    fun loadAllResult(context: Context): WorldLoadResult {
        return try {
            WorldLoadResult(
                worlds = readWorlds(context),
                error = null
            )
        } catch (error: Exception) {
            WorldLoadResult(
                worlds = emptyList(),
                error = error.message ?: "تعذرت قراءة بيانات العوالم"
            )
        }
    }

    fun loadAll(context: Context): List<WorldCreatorConfig> {
        return loadAllResult(context).worlds
    }

    fun delete(context: Context, worldName: String): Boolean {
        return try {
            val worlds = readWorlds(context)
                .filterNot { it.name == worldName }

            writeWorlds(context, worlds)
        } catch (_: Exception) {
            false
        }
    }
}


data class WorldLoadResult(
    val worlds: List<WorldCreatorConfig>,
    val error: String?
) {
    val success: Boolean
        get() = error == null
}
