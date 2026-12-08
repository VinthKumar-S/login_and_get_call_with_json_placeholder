package com.example.login_and_get_call_with_json_placeholder.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")

class SessionManager(private val context: Context) {

    companion object {
        val IS_LOGGED = booleanPreferencesKey(name = "is_logged")
        val USER_EMAIL = stringPreferencesKey(name = "logged_mail")
    }

    val loggedFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED] ?: false
    }

    val emailFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_EMAIL] ?: ""
    }

    suspend fun saveLogin(email: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED] = true
            preferences[USER_EMAIL] = email
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

}