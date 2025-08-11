package com.game.application.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferences(private val dataStore: DataStore<Preferences>) {
    
    companion object {
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val IS_ANONYMOUS = booleanPreferencesKey("is_anonymous")
    }
    
    val isLoggedIn: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }
    
    val userEmail: Flow<String> = dataStore.data.map { preferences ->
        preferences[USER_EMAIL] ?: ""
    }
    
    val isAnonymous: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_ANONYMOUS] ?: false
    }
    
    suspend fun saveLoginState(email: String, isAnonymous: Boolean = false) {
        dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_EMAIL] = email
            preferences[IS_ANONYMOUS] = isAnonymous
        }
    }
    
    suspend fun clearLoginState() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
} 