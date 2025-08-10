package com.hannah.takumaramataka.ui.screens

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hannah.takumaramataka.storage.WhiroDateStore
import com.hannah.takumaramataka.storage.UserKoreroStore
import com.hannah.takumaramataka.storage.UserPhaseStore
import com.hannah.takumaramataka.model.MaramatakaEntry
import com.hannah.takumaramataka.model.UserPhaseDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MaramatakaViewModel : ViewModel() {

    private var userPhaseStore: UserPhaseStore? = null
    private var cachedBaseEntries: List<MaramatakaEntry>? = null

    fun initUserPhaseStore(context: Context) {
        userPhaseStore = UserPhaseStore(context)
    }

    private val _whiroDate = MutableStateFlow<LocalDate?>(null)
    val whiroDate: StateFlow<LocalDate?> = _whiroDate

    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate: StateFlow<LocalDate?> = _selectedDate

    private val _selectedPhase = MutableStateFlow("")
    val selectedPhase: StateFlow<String> = _selectedPhase

    private val _maramatakaEntries = MutableStateFlow<List<MaramatakaEntry>>(emptyList())
    val maramatakaEntries: StateFlow<List<MaramatakaEntry>> = _maramatakaEntries

    private val _userPhaseDetails = MutableStateFlow<Map<String, UserPhaseDetails>>(emptyMap())
    val userPhaseDetails: StateFlow<Map<String, UserPhaseDetails>> = _userPhaseDetails

    fun setSelectedDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun setSelectedPhase(phase: String) {
        _selectedPhase.value = phase
    }

    fun setWhiroDate(date: LocalDate, context: Context) {
        _selectedDate.value = date
        _whiroDate.value = date
        viewModelScope.launch {
            WhiroDateStore.saveWhiroDate(context, date)
            _maramatakaEntries.value = generatePhaseEntries(context, date)
        }
    }

    fun loadAllUserPhaseDetails(context: Context) {
        initUserPhaseStore(context)
        viewModelScope.launch {
            val detailsMap = userPhaseStore?.loadAllUserPhaseDetails() ?: emptyMap()
            _userPhaseDetails.value = detailsMap
        }
    }

    fun loadWhiroDate(context: Context) {
        initUserPhaseStore(context)
        viewModelScope.launch {
            val savedDate = WhiroDateStore.loadWhiroDate(context)
            _whiroDate.value = savedDate
            _selectedDate.value = savedDate

            val userDetailsMap = userPhaseStore?.loadAllUserPhaseDetails() ?: emptyMap()
            _userPhaseDetails.value = userDetailsMap

            savedDate?.let {
                val rawEntries = generatePhaseEntries(context, it, daysToGenerate = 365)
                val enrichedEntries = getCalendarEntriesWithUserEdits(rawEntries)
                _maramatakaEntries.value = enrichedEntries

                val today = LocalDate.now()
                val todayEntry = enrichedEntries.find { entry -> entry.gregorianDate == today.toString() }
                _selectedPhase.value = todayEntry?.phase ?: "Unknown"
            }
        }
    }

    private fun loadBaseMaramatakaFromJson(context: Context): List<MaramatakaEntry> {
        val inputStream = context.assets.open("maramataka.json")
        val reader = InputStreamReader(inputStream)
        val type = object : TypeToken<List<MaramatakaEntry>>() {}.type
        return Gson().fromJson(reader, type)
    }

    fun getBaseMaramatakaEntries(context: Context): List<MaramatakaEntry> {
        if (cachedBaseEntries == null) {
            cachedBaseEntries = loadBaseMaramatakaFromJson(context)
        }
        return cachedBaseEntries!!
    }

    fun generatePhaseEntries(context: Context, startDate: LocalDate, daysToGenerate: Int = 365): List<MaramatakaEntry> {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val basePhases = getBaseMaramatakaEntries(context)

        return List(daysToGenerate) { index ->
            val calculatedDate = startDate.plusDays(index.toLong())
            val baseEntry = basePhases[index % basePhases.size]

            baseEntry.copy(
                gregorianDate = calculatedDate.format(formatter)
            )
        }
    }

    fun getMaramatakaWithDates(entries: List<MaramatakaEntry>): List<MaramatakaEntry> {
        val whiro = _selectedDate.value
        return if (whiro != null) {
            entries.mapIndexed { index, entry ->
                val calculatedDate = whiro.plusDays(index.toLong())
                entry.copy(gregorianDate = calculatedDate.toString())
            }
        } else {
            entries
        }
    }

    fun loadUserPhaseDetails(phaseIds: List<String>) {
        viewModelScope.launch {
            val detailsMap = phaseIds.mapNotNull { id ->
                val details = userPhaseStore?.getUserPhaseDetails(id)
                details?.let { id to it }
            }.toMap()
            _userPhaseDetails.value = detailsMap
        }
    }

    fun saveUserPhaseDetails(details: UserPhaseDetails) {
        viewModelScope.launch {
            userPhaseStore?.saveUserPhaseDetails(details)
            _userPhaseDetails.update { current ->
                current + (details.phaseId to details)
            }

            val currentEntries = _maramatakaEntries.value
            val enriched = getCalendarEntriesWithUserEdits(currentEntries)
            _maramatakaEntries.value = enriched
        }
    }

    fun resetUserPhaseDetails(phaseId: String) {
        viewModelScope.launch {
            userPhaseStore?.clearUserPhaseDetails(phaseId)
            _userPhaseDetails.update { it - phaseId }

            val currentEntries = _maramatakaEntries.value
            val enriched = getCalendarEntriesWithUserEdits(currentEntries)
            _maramatakaEntries.value = enriched
        }
    }

    fun getCalendarEntriesWithUserEdits(entries: List<MaramatakaEntry>): List<MaramatakaEntry> {
        val userDetailsMap = _userPhaseDetails.value

        return entries.map { entry ->
            val phaseKey = entry.phase.trim()

            val userDetails = userDetailsMap.entries.find { (key, _) ->
                key.trim().equals(phaseKey, ignoreCase = true)
            }?.value

            if (userDetails != null) {
                Log.d("PhaseMatch", "🔍 Trying to match '${entry.phase}' → keys: ${userDetailsMap.keys}")
                Log.d("Enrichment", "✅ Enriching '${entry.phase}' with '${userDetails.customName}'")

                entry.copy(
                    originalPhase = entry.phase,
                    customName = userDetails.customName,
                    energy = userDetails.customEnergy ?: entry.energy,
                    activities = userDetails.customActivities ?: entry.activities,
                    korero = userDetails.customKorero ?: entry.korero,
                    notes = userDetails.customNotes ?: entry.notes,
                    moon = entry.moon,
                    userKorero = entry.userKorero,
                    maramataka = entry.maramataka,
                    gregorianDate = entry.gregorianDate
                )
            } else {
                Log.w("Enrichment", "⚠️ No match for phase: '${entry.phase}'")
                entry
            }
        }
    }

    fun getReorderedMaramatakaEntries(): List<MaramatakaEntry> {
        val today = LocalDate.now()
        val entries = _maramatakaEntries.value

        val todayIndex = entries.indexOfFirst { it.gregorianDate == today.toString() }
        if (todayIndex == -1) return entries

        val reordered = entries.drop(todayIndex) + entries.take(todayIndex)

        val todayPhase = entries[todayIndex].phase
        val nextOccurrence = entries.drop(todayIndex + 1).find { it.phase == todayPhase }

        val nextPhaseEntry = nextOccurrence?.copy(phase = "$todayPhase (Next)")

        return if (nextPhaseEntry != null) reordered + nextPhaseEntry else reordered
    }
    fun refreshEntries(context: Context) {
        val current = _maramatakaEntries.value
        val refreshed = getCalendarEntriesWithUserEdits(current)
        _maramatakaEntries.value = refreshed
    }

    fun loadSingleCycle(context: Context) {
        initUserPhaseStore(context)
        viewModelScope.launch {
            val detailsMap = userPhaseStore?.loadAllUserPhaseDetails() ?: emptyMap()
            _userPhaseDetails.value = detailsMap

            Log.d("PhaseKeys", "🔍 Loaded userPhaseDetails keys: ${detailsMap.keys}")
            Log.d("BasePhases", "🌕 Base phases: ${getBaseMaramatakaEntries(context).map { it.phase }}")

            val savedDate = WhiroDateStore.loadWhiroDate(context)
            _whiroDate.value = savedDate

            _selectedDate.value = savedDate

            savedDate?.let { startDate ->
                val cycleLength = getBaseMaramatakaEntries(context).size
                val rawEntries = generatePhaseEntries(context, startDate, daysToGenerate = cycleLength)
                val enrichedEntries = getCalendarEntriesWithUserEdits(rawEntries)
                _maramatakaEntries.value = enrichedEntries

                val today = LocalDate.now()
                val todayEntry = enrichedEntries.find { entry -> entry.gregorianDate == today.toString() }
                _selectedPhase.value = todayEntry?.phase ?: "Unknown"
            }
        }
    }
}