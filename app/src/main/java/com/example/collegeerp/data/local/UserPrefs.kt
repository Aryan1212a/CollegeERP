package com.example.collegeerp.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore("user_prefs")

class UserPrefs(private val context: Context) {

    private val ERP_ID = stringPreferencesKey("erp_id")
    private val PASSWORD = stringPreferencesKey("password")
    private val LOGGED_IN = booleanPreferencesKey("logged_in")

    val loginState: Flow<Triple<String?, String?, Boolean>> =
        context.dataStore.data.map { prefs ->
            Triple(
                prefs[ERP_ID],
                prefs[PASSWORD],
                prefs[LOGGED_IN] ?: false
            )
        }


    suspend fun saveLogin(id: String, pass: String) {
        context.dataStore.edit {
            it[ERP_ID] = id
            it[PASSWORD] = pass
            it[LOGGED_IN] = true
        }
    }

    fun isLoggedInBlocking(): Boolean = runBlocking {
        loginState.first().third
    }

    suspend fun clearLogin() {
        context.dataStore.edit {
            it.clear()
        }
    }

}
