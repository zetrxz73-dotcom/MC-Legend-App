package com.legend.mc

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Shared, lightweight click sound for Compose controls and the floating command panel. */
internal object ButtonSound {

    private const val PREFS_NAME = "mc_legend_settings"
    private const val KEY_ENABLED = "button_sounds_enabled"

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile
    private var soundId: Int = 0

    @Volatile
    private var isLoaded: Boolean = false

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    @Synchronized
    fun initialize(context: Context) {
        if (soundPool != null) return

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val pool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(attributes)
            .build()

        soundPool = pool

        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0 && sampleId == soundId) {
                isLoaded = true
            }
        }

        soundId = pool.load(
            context.applicationContext,
            R.raw.button_click,
            1
        )
    }

    fun play(context: Context) {
        if (!isEnabled(context)) return

        initialize(context.applicationContext)

        val pool = soundPool
        val id = soundId

        if (pool != null && id != 0 && isLoaded) {
            pool.play(id, 0.42f, 0.42f, 1, 0, 1f)
        }
    }
}

@Composable
internal fun rememberSoundClick(onClick: () -> Unit): () -> Unit {
    val context = LocalContext.current

    return remember(context, onClick) {
        {
            ButtonSound.play(context)
            onClick()
        }
    }
}
