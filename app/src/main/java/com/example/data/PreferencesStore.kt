package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nexoraDataStore by preferencesDataStore(name = "nexora_preferences")

data class LocalPrefs(
    val darkMode: Boolean = true,
    val currency: String = "PKR",
    val language: String = "en",
    val marketCountry: String = "Pakistan"
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val CURRENCY = stringPreferencesKey("currency")
        val LANGUAGE = stringPreferencesKey("language")
        val MARKET_COUNTRY = stringPreferencesKey("market_country")
    }

    val preferencesFlow: Flow<LocalPrefs> = context.nexoraDataStore.data.map { prefs ->
        LocalPrefs(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            currency = prefs[Keys.CURRENCY] ?: "PKR",
            language = prefs[Keys.LANGUAGE] ?: "en",
            marketCountry = prefs[Keys.MARKET_COUNTRY] ?: "Pakistan"
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.nexoraDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setCurrency(code: String) {
        context.nexoraDataStore.edit { it[Keys.CURRENCY] = code }
    }

    suspend fun setLanguage(lang: String) {
        context.nexoraDataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setMarketCountry(country: String) {
        context.nexoraDataStore.edit { it[Keys.MARKET_COUNTRY] = country }
    }
}
