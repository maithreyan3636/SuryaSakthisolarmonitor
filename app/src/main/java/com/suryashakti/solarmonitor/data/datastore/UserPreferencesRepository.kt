package com.suryashakti.solarmonitor.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val PER_UNIT_RATE = floatPreferencesKey("per_unit_rate")
    private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    private val USER_EMAIL = stringPreferencesKey("user_email")
    private val USER_MOBILE = stringPreferencesKey("user_mobile")

    val perUnitRate: Flow<Float> = context.dataStore.data
        .map { preferences ->
            preferences[PER_UNIT_RATE] ?: 8.0f
        }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_LOGGED_IN] ?: false
        }

    val userEmail: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[USER_EMAIL] ?: ""
        }

    val userMobile: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[USER_MOBILE] ?: ""
        }

    suspend fun updatePerUnitRate(rate: Float) {
        context.dataStore.edit { preferences ->
            preferences[PER_UNIT_RATE] = rate
        }
    }

    suspend fun saveUserInfo(email: String, mobile: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_EMAIL] = email
            preferences[USER_MOBILE] = mobile
            preferences[IS_LOGGED_IN] = true
        }
    }

    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences[USER_EMAIL] = ""
            preferences[USER_MOBILE] = ""
        }
    }
}
