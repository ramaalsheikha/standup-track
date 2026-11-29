package com.example.standuptrackapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_ROLE_KEY = stringPreferencesKey("user_role")
        private val ORGANIZATION_ID_KEY = stringPreferencesKey("organization_id")
        private val ORGANIZATION_NAME_KEY = stringPreferencesKey("organization_name")  //  Added
        private val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
    }

    val userId: Flow<String?> = context.dataStore.data.map { it[USER_ID_KEY] }
    val userName: Flow<String?> = context.dataStore.data.map { it[USER_NAME_KEY] }
    val userEmail: Flow<String?> = context.dataStore.data.map { it[USER_EMAIL_KEY] }
    val userRole: Flow<String?> = context.dataStore.data.map { it[USER_ROLE_KEY] }
    val organizationId: Flow<String?> = context.dataStore.data.map { it[ORGANIZATION_ID_KEY] }
    val organizationName: Flow<String?> = context.dataStore.data.map { it[ORGANIZATION_NAME_KEY] }  //  Added
    val authToken: Flow<String?> = context.dataStore.data.map { it[AUTH_TOKEN_KEY] }

    suspend fun saveUserData(
        userId: String,
        name: String,
        email: String,
        role: String,
        organizationId: String,
        organizationName: String  //  Added parameter
    ) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
            preferences[USER_NAME_KEY] = name
            preferences[USER_EMAIL_KEY] = email
            preferences[USER_ROLE_KEY] = role
            preferences[ORGANIZATION_ID_KEY] = organizationId
            preferences[ORGANIZATION_NAME_KEY] = organizationName  //  Added
        }
    }

    suspend fun saveAuthToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[AUTH_TOKEN_KEY] = token
        }
    }

    suspend fun clearUserData() {
        context.dataStore.edit { it.clear() }
    }
}