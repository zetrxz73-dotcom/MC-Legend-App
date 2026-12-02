package com.legend.mc

import android.content.ContentResolver
import android.net.Uri
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.SecureRandom

/**
 * Android facade for the native Bridger world writer.
 *
 * The first integration milestone deliberately creates a verified starter
 * superflat Hardcore world. It does not yet generate the app's island/forest/
 * cave terrain presets or wire a button into WorldCreatorScreen.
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
        cacheDirectory: String
    ): ByteArray

    /** Creates an actual Bedrock .mcworld archive in memory. */
    fun createHardcoreWorld(config: WorldCreatorConfig): ByteArray {
        require(config.hardcore) { "فعّل وضع Hardcore أولاً" }
        require(HardcoreWorld.validate(config)) {
            "يتطلب Hardcore صعوبة جنوني ونمط Survival"
        }

        val worldName = config.name.trim().ifEmpty { "MineHub Hardcore" }
        val seed = config.seed.trim().toLongOrNull() ?: SecureRandom().nextLong()
        return nativeCreateWorld(worldName, seed, appContext.cacheDir.absolutePath)
    }

    /** Writes the generated .mcworld bytes to a URI returned by Android's SAF picker. */
    suspend fun exportHardcoreWorld(
        config: WorldCreatorConfig,
        contentResolver: ContentResolver,
        destination: Uri
    ) {
        val archive = withContext(Dispatchers.IO) { createHardcoreWorld(config) }
        withContext(Dispatchers.IO) {
            val output = contentResolver.openOutputStream(destination)
                ?: throw IOException("تعذّر فتح ملف التصدير")
            output.use { it.write(archive) }
        }
    }
}
