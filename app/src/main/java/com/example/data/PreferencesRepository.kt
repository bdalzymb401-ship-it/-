package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLang
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "droidcraft_prefs")

class PreferencesRepository(private val context: Context) {
    private val keyLang = stringPreferencesKey("preferred_lang")
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")

    val languageFlow: Flow<AppLang> = context.studioDataStore.data.map { prefs ->
        AppLang.fromCode(prefs[keyLang])
    }

    val darkThemeFlow: Flow<Boolean> = context.studioDataStore.data.map { prefs ->
        prefs[keyDarkTheme] ?: true
    }

    suspend fun setLanguage(lang: AppLang) {
        context.studioDataStore.edit { prefs ->
            prefs[keyLang] = lang.code
        }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[keyDarkTheme] = dark
        }
    }
}
