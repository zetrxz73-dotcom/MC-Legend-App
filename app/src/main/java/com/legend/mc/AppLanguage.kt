package com.legend.mc

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object AppLanguage {

    private const val PREFS_NAME = "minehub_language"
    private const val LANGUAGE_KEY = "selected_language"
    private const val DEFAULT_LANGUAGE = "ar"

    val supportedLanguages = listOf(
        "ar", "en", "fr", "es", "pt", "tr"
    )

    fun applySavedLanguage(context: Context) {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val language = preferences.getString(
            LANGUAGE_KEY,
            DEFAULT_LANGUAGE
        ) ?: DEFAULT_LANGUAGE

        val current = AppCompatDelegate
            .getApplicationLocales()
            .toLanguageTags()

        if (current != language) {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(language)
            )
        }
    }

    fun setLanguage(context: Context, language: String) {
        if (language !in supportedLanguages) return

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(LANGUAGE_KEY, language)
            .apply()

        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(language)
        )
    }

    fun getSelectedLanguage(context: Context): String {
        return context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).getString(LANGUAGE_KEY, DEFAULT_LANGUAGE)
            ?: DEFAULT_LANGUAGE
    }
}
