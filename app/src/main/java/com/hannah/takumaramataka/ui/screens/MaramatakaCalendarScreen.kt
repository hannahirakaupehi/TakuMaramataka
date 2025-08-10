package com.hannah.takumaramataka.ui.screens

import android.util.Log
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import java.time.YearMonth
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.foundation.clickable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.hannah.takumaramataka.utils.loadMaramatakaFromAssets
import com.hannah.takumaramataka.storage.UserKoreroStore
import com.hannah.takumaramataka.model.MaramatakaEntry
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.LaunchedEffect
import com.hannah.takumaramataka.model.KoreroEntry
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaramatakaCalendarScreen(navController: NavController) {
    val currentMonth = remember { mutableStateOf(YearMonth.now()) }
    val viewModel: MaramatakaViewModel = viewModel()
    val context = LocalContext.current

    val showDialog = remember { mutableStateOf(false) }
    var headingInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }

    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedPhase by viewModel.selectedPhase.collectAsState()
    val rawEntries by viewModel.maramatakaEntries.collectAsState()
    val maramatakaEntries = viewModel.getCalendarEntriesWithUserEdits(rawEntries)

    LaunchedEffect(Unit) {
        viewModel.loadWhiroDate(context)
        viewModel.loadAllUserPhaseDetails(context)
    }
    LaunchedEffect(selectedDate) {
        selectedDate?.let { date ->
            val entry = maramatakaEntries.find { it.gregorianDate == date.format(DateTimeFormatter.ISO_LOCAL_DATE) }
            viewModel.setSelectedPhase(entry?.phase ?: "Unknown")
            Log.d("CalendarScreen", "Looking up phase for date: ${date.format(DateTimeFormatter.ISO_LOCAL_DATE)}")
            Log.d("CalendarScreen", "Found entry: ${entry?.phase}")
        }
    }



    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("🌕 Maramataka Calendar") },

                    navigationIcon = {
                        IconButton(onClick = {

                            navController.popBackStack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        currentMonth.value = currentMonth.value.minusMonths(1)
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month")
                    }

                    Text(
                        text = currentMonth.value.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + currentMonth.value.year,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )

                    IconButton(onClick = {
                        currentMonth.value = currentMonth.value.plusMonths(1)
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Month")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            val firstDayOfMonth = LocalDate.of(currentMonth.value.year, currentMonth.value.month, 1)
            val daysInMonth = currentMonth.value.lengthOfMonth()
            val startDayOfWeek = firstDayOfMonth.dayOfWeek.ordinal

            // Day of week headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DayOfWeek.values().forEach { day ->
                    Text(
                        text = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // Spacer before first day
            val calendarDays = List(startDayOfWeek) { null } +
                    List(daysInMonth) { index -> firstDayOfMonth.plusDays(index.toLong()) }

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxSize()
            ) {
                items(calendarDays) { date ->
                    val whiroDate by viewModel.whiroDate.collectAsState()
                    if (whiroDate == null) {
                        Log.w("CalendarTile", "⚠️ Whiro date is null — skipping offset calculation")
                    }
                    val entry = if (whiroDate != null && date != null) {
                        val dayOffset = ChronoUnit.DAYS.between(whiroDate, date).toInt()
                        if (dayOffset in maramatakaEntries.indices) maramatakaEntries[dayOffset] else null
                    } else {
                        null
                    }
                    val userPhaseDetails by viewModel.userPhaseDetails.collectAsState()
                    val userDetails = entry?.originalPhase?.let { userPhaseDetails[it] }
                    val displayPhase = userDetails?.customName ?: entry?.phase ?: "Unknown"


                    Column(
                        modifier = Modifier
                            .padding(4.dp)
                            .fillMaxWidth()
                            .height(100.dp)
                            .clickable {
                                if (date != null) {
                                    viewModel.setSelectedDate(date)
                                    headingInput = ""
                                    bodyInput = ""
                                    showDialog.value = true
                                }
                            },
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (date != null) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = displayPhase,
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                maxLines = 3
                            )
                        }
                    }
                }
            }
        }

        // 🌿 Simple kōrero dialog
        if (showDialog.value && selectedDate!= null) {
            Dialog(onDismissRequest = { showDialog.value = false }) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📅 ${selectedDate?.toString()}", style = MaterialTheme.typography.titleMedium)
                        val enrichedEntry = maramatakaEntries.find { it.gregorianDate == selectedDate?.toString() }
                        val displayPhaseName = enrichedEntry?.customName ?: enrichedEntry?.phase ?: selectedPhase

                        Text("🌕 Phase: $displayPhaseName", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = headingInput,
                            onValueChange = { headingInput = it },
                            label = { Text("Heading") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = bodyInput,
                            onValueChange = { bodyInput = it },
                            label = { Text("Body") },
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showDialog.value = false }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = {
                                val displayPhaseName = enrichedEntry?.customName ?: enrichedEntry?.phase ?: selectedPhase

                                val newEntry = KoreroEntry(
                                    gregorianDate = selectedDate?.toString() ?: "",
                                    date = selectedDate?.toString() ?: "",
                                    phase = displayPhaseName,
                                    heading = headingInput,
                                    body = bodyInput,
                                    activities = "Reflection, Rest",
                                    korero = bodyInput,
                                    moon = displayPhaseName
                                )

                                UserKoreroStore.saveKorero(context, newEntry)
                                showDialog.value = false
                            }) {
                                Text("Save Kōrero")
                            }
                        }
                    }
                }
            }
        }
    }
}