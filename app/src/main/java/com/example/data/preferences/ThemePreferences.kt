package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.VehicleType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gigledger_prefs")

class ThemePreferences(context: Context) {
    private val appContext = context.applicationContext

    val darkModeFlow: Flow<Boolean> = appContext.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: true
    }

    val cachedVehicleTypeFlow: Flow<VehicleType> = appContext.dataStore.data.map { prefs ->
        VehicleType.fromRaw(prefs[KEY_VEHICLE_TYPE])
    }

    val languageCodeFlow: Flow<String> = appContext.dataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE_CODE] ?: "en"
    }

    suspend fun setDarkMode(enabled: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = enabled
        }
    }

    suspend fun setCachedVehicleType(vehicleType: VehicleType) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_VEHICLE_TYPE] = vehicleType.name
        }
    }

    suspend fun setLanguageCode(code: String) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE_CODE] = code
        }
    }

    private companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_VEHICLE_TYPE = stringPreferencesKey("vehicle_type")
        val KEY_LANGUAGE_CODE = stringPreferencesKey("language_code")
    }
}
