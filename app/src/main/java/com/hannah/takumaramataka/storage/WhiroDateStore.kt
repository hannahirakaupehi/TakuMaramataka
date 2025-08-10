package com.hannah.takumaramataka.storage

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

// ✅ Extension property for DataStore
val Context.whiroDataStore: DataStore<Preferences> by preferencesDataStore(name = "whiro_date_store")

object WhiroDateStore {
    private val WHIRO_DATE_KEY = stringPreferencesKey("whiro_date")

    // ✅ Save Whiro date as ISO string
    suspend fun saveWhiroDate(context: Context, date: LocalDate) {
        Log.d("WhiroDateStore", "Saving Whiro date: $date")
        context.whiroDataStore.edit { prefs ->
            prefs[WHIRO_DATE_KEY] = date.toString()
        }
    }

    // ✅ Load and parse saved date
    suspend fun loadWhiroDate(context: Context): LocalDate? {
        val dateString = context.whiroDataStore.data
            .map { prefs -> prefs[WHIRO_DATE_KEY] }
            .first()

        Log.d("WhiroDateStore", "Loaded Whiro date: $dateString")
        return dateString?.let { LocalDate.parse(it) }
    }
}