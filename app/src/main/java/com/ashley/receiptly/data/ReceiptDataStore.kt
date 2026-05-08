package com.ashley.receiptly.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Receipt(
    val id: String,
    val itemName: String,
    val amount: Double,
    val date: String,
    val paymentMode: String,
    val customerPhone: String
)

private val Context.receiptDataStore: DataStore<Preferences> by preferencesDataStore(name = "receipt_prefs")

class ReceiptDataStore(private val context: Context) {
    private val gson = Gson()
    
    companion object {
        val RECEIPTS_KEY = stringPreferencesKey("receipts_list")
    }

    val receiptsFlow: Flow<List<Receipt>> = context.receiptDataStore.data.map { preferences ->
        val json = preferences[RECEIPTS_KEY] ?: "[]"
        val type = object : TypeToken<List<Receipt>>() {}.type
        gson.fromJson(json, type)
    }

    suspend fun saveReceipt(receipt: Receipt) {
        context.receiptDataStore.edit { preferences ->
            val currentJson = preferences[RECEIPTS_KEY] ?: "[]"
            val type = object : TypeToken<List<Receipt>>() {}.type
            val currentList: MutableList<Receipt> = gson.fromJson(currentJson, type)
            currentList.add(receipt)
            preferences[RECEIPTS_KEY] = gson.toJson(currentList)
        }
    }
}
