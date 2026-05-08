package com.ashley.receiptly.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "business_prefs")

class BusinessDataStore(private val context: Context) {

    companion object {
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val BUSINESS_LOCATION = stringPreferencesKey("business_location")
        val BUSINESS_CONTACTS = stringPreferencesKey("business_contacts")
    }

    val businessNameFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[BUSINESS_NAME] ?: ""
    }

    val businessLocationFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[BUSINESS_LOCATION] ?: ""
    }

    val businessContactsFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[BUSINESS_CONTACTS] ?: ""
    }

    suspend fun saveBusinessInfo(name: String, location: String, contacts: String) {
        context.dataStore.edit { preferences ->
            preferences[BUSINESS_NAME] = name
            preferences[BUSINESS_LOCATION] = location
            preferences[BUSINESS_CONTACTS] = contacts
        }
    }

    suspend fun clearBusinessInfo() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
