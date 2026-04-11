package com.example.lab.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.lab.domain.repository.SearchPreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val PREFERENCES_NAME = "flight_search_preferences"
private val Context.dataStore by preferencesDataStore(name = PREFERENCES_NAME)

class DataStoreSearchPreferencesRepository(
    private val context: Context
) : SearchPreferencesRepository {

    override fun observeLastSelectedAirportCode(): Flow<String?> {
        return context.dataStore.data
            .catch { throwable ->
                if (throwable is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw throwable
                }
            }
            .map { preferences ->
                preferences[LAST_SELECTED_AIRPORT_CODE]
            }
    }

    override suspend fun saveLastSelectedAirportCode(iataCode: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_SELECTED_AIRPORT_CODE] = iataCode
        }
    }

    override suspend fun clearLastSelectedAirportCode() {
        context.dataStore.edit { preferences ->
            preferences.remove(LAST_SELECTED_AIRPORT_CODE)
        }
    }

    private companion object {
        val LAST_SELECTED_AIRPORT_CODE: Preferences.Key<String> =
            stringPreferencesKey("last_selected_airport_code")
    }
}
