package com.legend.mc

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.SecureRandom

/**
 * Creates Bedrock .mcworld archives through the native Bridger writer.
 * Terrain presets are not generated yet; the current native starter is superflat.
 */
class BridgerEngine(context: Context) {
    private val appContext = context.applicationContext

    companion object {
        init {
            System.loadLibrary("bridger_native")
        }
    }

    private external fun nativeCreateWorld(
        worldName: String,
        seed: Long,
        cacheDirectory: String,
        gameType: Int,
        difficulty: Int,
        hardcore: Boolean,
        worldType: String
    ): ByteArray

    fun createWorld(config: WorldCreatorConfig): ByteArray {
        val gameType = when (config.gameMode) {
            "Survival" -> 0
            "Creative" -> 1
            "Adventure" -> 2
            else -> throw IllegalArgumentException("نمط اللعب غير صالح")
        }

        val difficulty = when (config.difficulty) {
            "سلمي" -> 0
            "سهل" -> 1
            "عادي" -> 2
            "صعب", "جنوني" -> 3
            else -> throw IllegalArgumentException("مستوى الصعوبة غير صالح")
        }

        require(!config.hardcore || (gameType == 0 && config.difficulty == "جنوني")) {
            "يتطلب Hardcore نمط Survival والصعوبة جنوني"
        }

        val worldName = config.name.trim().ifEmpty { "MineHub World" }
        val seed = config.seed.trim().toLongOrNull() ?: SecureRandom().nextLong()

        return nativeCreateWorld(
            worldName,
            seed,
            appContext.cacheDir.absolutePath,
            gameType,
            difficulty,
            config.hardcore,
            config.worldType
        )
    }

    suspend fun exportWorld(
        config: WorldCreatorConfig,
        contentResolver: ContentResolver,
        destination: Uri
    ) {
        val archive = withContext(Dispatchers.IO) { createWorld(config) }
        withContext(Dispatchers.IO) {
            val output = contentResolver.openOutputStream(destination)
                ?: throw IOException("تعذّر فتح ملف التصدير")
            output.use { it.write(archive) }
        }
    }
}
