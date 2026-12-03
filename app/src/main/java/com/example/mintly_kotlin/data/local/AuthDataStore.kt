package com.example.mintly_kotlin.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : AuthLocalDatasource {

    private val tokenKey = stringPreferencesKey("token")

    override val token: Flow<String?> = dataStore.data.map { preferences ->
        preferences[tokenKey]
    }

    override suspend fun saveToken(token: String) {
        dataStore.updateData { preferences ->
            preferences.toMutablePreferences().also { it[tokenKey] = token }
        }
    }

    override suspend fun clearToken() {
        dataStore.updateData { preferences ->
            preferences.toMutablePreferences().also { it.remove(tokenKey) }
        }
    }
}