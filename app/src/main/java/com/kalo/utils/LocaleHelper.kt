package com.kalo.utils

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    private const val SELECTED_LANGUAGE = "selected_language"

    fun setLocale(context: Context, languageCode: String) {
        persist(context, languageCode)
    }

    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences("kalo_prefs", Context.MODE_PRIVATE)
        return prefs.getString(SELECTED_LANGUAGE, "en") ?: "en"
    }

    private fun persist(context: Context, languageCode: String) {
        val prefs = context.getSharedPreferences("kalo_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString(SELECTED_LANGUAGE, languageCode).apply()
    }

    fun onAttach(context: Context): Context {
        val lang = getLanguage(context)
        return updateResourcesContext(context, lang)
    }

    fun updateResources(context: Context, languageCode: String): Context {
        return updateResourcesContext(context, languageCode)
    }

    private fun updateResourcesContext(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration()
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }
}
