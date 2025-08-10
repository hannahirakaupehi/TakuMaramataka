package com.hannah.takumaramataka.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.hannah.takumaramataka.model.UserPhaseDetails
import kotlinx.coroutines.flow.first

private val Context.userPhaseDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_phase_store")

class UserPhaseStore(private val context: Context) {
    private val gson = Gson()
    private val PHASE_KEY_PREFIX = "phase_"

    suspend fun saveUserPhaseDetails(details: UserPhaseDetails) {
        val key = stringPreferencesKey(PHASE_KEY_PREFIX + details.phaseId)
        context.userPhaseDataStore.edit { prefs ->
            prefs[key] = gson.toJson(details)
        }
    }

    suspend fun getUserPhaseDetails(phaseId: String): UserPhaseDetails? {
        val key = stringPreferencesKey(PHASE_KEY_PREFIX + phaseId)
        val prefs = context.userPhaseDataStore.data.first()
        return prefs[key]?.let { json -> gson.fromJson(json, UserPhaseDetails::class.java) }
    }

    suspend fun clearUserPhaseDetails(phaseId: String) {
        val key = stringPreferencesKey(PHASE_KEY_PREFIX + phaseId)
        context.userPhaseDataStore.edit { prefs ->
            prefs.remove(key)
        }
    }

    suspend fun loadAllUserPhaseDetails(): Map<String, UserPhaseDetails> {
        val prefs = context.userPhaseDataStore.data.first()
        return prefs.asMap().mapNotNull { (key, value) ->
            val keyName = key.name
            if (keyName.startsWith(PHASE_KEY_PREFIX)) {
                val json = value as? String
                json?.let {
                    try {
                        val details = gson.fromJson(it, UserPhaseDetails::class.java)
                        details.phaseId to details
                    } catch (e: Exception) {
                        null
                    }
                }
            } else null
        }.toMap()
    }
}