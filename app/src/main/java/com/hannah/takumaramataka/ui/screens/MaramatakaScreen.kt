package com.hannah.takumaramataka.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hannah.takumaramataka.model.MaramatakaEntry
import com.hannah.takumaramataka.storage.UserKoreroStore
import com.hannah.takumaramataka.model.KoreroEntry
import com.hannah.takumaramataka.storage.KoreroExporter
import com.hannah.takumaramataka.ui.theme.Typography
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.navigation.NavController
import com.hannah.takumaramataka.model.UserPhaseDetails

fun showWhiroDatePicker(context: Context, onDateSelected: (LocalDate) -> Unit) {
    val calendar = Calendar.getInstance()

    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
            onDateSelected(selectedDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}
enum class DialogType {
    EditPhase, AddKorero
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaramatakaScreen(
    viewModel: MaramatakaViewModel,
    onViewArchive: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    navController: NavController
) {


    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedEntry by remember { mutableStateOf<MaramatakaEntry?>(null) }
    var activeDialog by remember { mutableStateOf<DialogType?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val whiroDate by viewModel.whiroDate.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val maramatakaEntries by viewModel.maramatakaEntries.collectAsState()
    var refreshTrigger by remember { mutableStateOf(0) }
    val entries by viewModel.maramatakaEntries.collectAsState()
    val reorderedEntries = remember(entries) {
        viewModel.getReorderedMaramatakaEntries()
    }

    // 🔄 Load saved Whiro date on screen launch
    LaunchedEffect(Unit) {
        viewModel.loadSingleCycle(context)
        viewModel.loadAllUserPhaseDetails(context)
    }
    LaunchedEffect(selectedDate) {
        selectedDate?.let { date ->
            val formattedDate = date.toString() // or use date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val todayEntry = maramatakaEntries.find { it.gregorianDate == formattedDate }
            viewModel.setSelectedPhase(todayEntry?.phase ?: "Unknown")
        }
    }
    var menuExpanded by remember { mutableStateOf(false) }

    val datedEntries = remember(maramatakaEntries, refreshTrigger) {
        viewModel.getReorderedMaramatakaEntries()
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Maramataka", style = Typography.titleLarge) },
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("📅 Maramataka Calendar") },
                            onClick = {
                                onNavigateToCalendar()
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("📚 View My Kōrero") },
                            onClick = {
                                onViewArchive()
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("🌑 Select Whiro Start Date") },
                            onClick = {
                                showDatePicker = true
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Mō tēnei taupānga / About") },
                            onClick = {
                                navController.navigate("about")
                                menuExpanded = false
                            }
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {


            if (showDatePicker) {
                showWhiroDatePicker(context) { newDate ->
                    viewModel.setWhiroDate(newDate, context)
                    showDatePicker = false
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (reorderedEntries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "⛅ Please select Whiro Start Date from menu to begin :)",
                        style = Typography.bodyMedium
                    )
                }
            } else {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(datedEntries) { day ->
                        val displayName = day.customName ?: day.phase
                        val displayActivities = day.activities
                        val displayKorero = day.korero
                        val displayNotes = day.notes

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedEntry = day
                                    activeDialog = DialogType.AddKorero
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = displayName, style = Typography.headlineSmall)
                                Text(text = day.gregorianDate ?: "No date", style = Typography.bodyMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("📖 Kōrero", style = Typography.labelSmall)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = displayKorero ?: "—",
                                    style = Typography.bodySmall,
                                    color = if (displayKorero.isNullOrBlank())
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                // ✏️ Add Edit Button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(onClick = {
                                        selectedEntry = day
                                        activeDialog = DialogType.EditPhase
                                    }) {
                                        Text("✏️ Edit Phase")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (selectedEntry != null && activeDialog == DialogType.EditPhase) {
                val entry = selectedEntry!!
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()

// Load user details if they exist
                val userDetails = viewModel.userPhaseDetails.collectAsState().value[entry.phase]

// Editable fields — reactive to entry + userDetails
                var customName by remember(entry) {
                    mutableStateOf(userDetails?.customName ?: entry.phase)
                }

                var customEnergy by remember(entry) {
                    mutableStateOf(userDetails?.customEnergy ?: entry.energy)
                }

                var customKorero by remember(entry) {
                    mutableStateOf(userDetails?.customKorero ?: entry.korero)
                }

                var customNotes by remember(entry) {
                    mutableStateOf(userDetails?.customNotes ?: entry.notes)
                }

                var customActivitiesText by remember(entry) {
                    mutableStateOf(
                        userDetails?.customActivities?.joinToString("\n")
                            ?: entry.activities.joinToString("\n")
                    )
                }

                Dialog(onDismissRequest = { selectedEntry = null }) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 4.dp
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("✏️ Edit Phase: ${entry.phase}", style = Typography.titleLarge)
                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = customName,
                                onValueChange = { customName = it },
                                label = { Text("Custom Phase Name") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = customEnergy,
                                onValueChange = { customEnergy = it },
                                label = { Text("Energy") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = customActivitiesText,
                                onValueChange = { customActivitiesText = it },
                                label = { Text("Activities (one per line)") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 5
                            )

                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = customKorero,
                                onValueChange = { customKorero = it },
                                label = { Text("Kōrero") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = customNotes,
                                onValueChange = { customNotes = it },
                                label = { Text("Notes") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = {
                                    coroutineScope.launch {
                                        viewModel.resetUserPhaseDetails(entry.phase)
                                        viewModel.loadAllUserPhaseDetails(context)
                                        viewModel.refreshEntries(context)
                                        refreshTrigger++ // ✅ Force recomposition

                                        val refreshed = viewModel.getReorderedMaramatakaEntries()
                                            .find { it.phase == entry.phase && it.gregorianDate == entry.gregorianDate }

                                        // 🧼 Rehydrate dialog fields
                                        customName = refreshed?.phase ?: ""
                                        customEnergy = refreshed?.energy ?: ""
                                        customActivitiesText = refreshed?.activities?.joinToString("\n") ?: ""
                                        customKorero = refreshed?.korero ?: ""
                                        customNotes = refreshed?.notes ?: ""

                                        Toast.makeText(
                                            context,
                                            "🔄 Reset complete for ${entry.phase}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }) {
                                    Text("🔄 Reset")
                                }

                                Row {
                                    TextButton(onClick = { selectedEntry = null }) {
                                        Text("Hoki Atu")
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    TextButton(onClick = {
                                        coroutineScope.launch {
                                            val details = UserPhaseDetails(
                                                phaseId = entry.phase,
                                                customName = customName,
                                                customEnergy = customEnergy,
                                                customActivities = customActivitiesText.lines().filter { it.isNotBlank() },
                                                customKorero = customKorero,
                                                customNotes = customNotes
                                            )

                                            viewModel.saveUserPhaseDetails(details)
                                            viewModel.loadAllUserPhaseDetails(context)
                                            refreshTrigger++ // ✅ Force UI to recompose

                                            viewModel.refreshEntries(context)

                                            Toast.makeText(
                                                context,
                                                "💾 Saved changes for ${entry.phase}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }) {
                                        Text("💾 Save")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (selectedEntry != null && activeDialog == DialogType.AddKorero) {
                val entry = selectedEntry!!
                var userHeading by remember { mutableStateOf("") }
                var userBody by remember { mutableStateOf("") }

                Dialog(onDismissRequest = {
                    selectedEntry = null
                    activeDialog = null
                }) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text("📅 ${entry.gregorianDate.ifBlank { "Unknown" }}", style = Typography.titleLarge)
                            Spacer(Modifier.height(8.dp))

                            val displayPhaseName = entry.customName ?: entry.phase
                            val displayEnergy = entry.energy.ifBlank { "—" }
                            val displayNotes = entry.notes.ifBlank { "—" }
                            val displayKorero = entry.korero.ifBlank { "—" }
                            val displayActivities = entry.activities

                            Text("🌕 $displayPhaseName — ${entry.moon.ifBlank { "Unknown" }}")
                            Text("⚡ Energy: $displayEnergy", style = Typography.bodySmall)

                            Spacer(Modifier.height(12.dp))
                            Text("📝 Notes", style = Typography.titleMedium)
                            Text(displayNotes, style = Typography.bodySmall)

                            Spacer(Modifier.height(12.dp))
                            Text("📖 Kōrero", style = Typography.titleMedium)
                            Text(displayKorero, style = Typography.bodySmall)

                            if (displayActivities.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text("🏃 Recommended Activities", style = Typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                displayActivities.forEach { activity ->
                                    Text("• $activity", style = Typography.bodySmall)
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Text("➕ Add your kōrero", style = Typography.titleMedium)

                            TextField(
                                value = userHeading,
                                onValueChange = { userHeading = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Heading or summary...") }
                            )

                            Spacer(Modifier.height(8.dp))

                            TextField(
                                value = userBody,
                                onValueChange = { userBody = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 100.dp),
                                placeholder = { Text("Write your reflection, story, or insight...") }
                            )

                            Spacer(Modifier.height(24.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            val saveDate = selectedDate?.toString()
                                                ?: entry.gregorianDate.ifBlank { LocalDate.now().toString() }

                                            val koreroEntry = KoreroEntry(
                                                gregorianDate = saveDate,
                                                date = saveDate,
                                                phase = displayPhaseName,
                                                heading = userHeading,
                                                body = userBody
                                            )
                                            refreshTrigger++ // ✅ Force UI to recompose

                                            UserKoreroStore.saveKorero(context, koreroEntry)
                                            Toast.makeText(
                                                context,
                                                "✅ Kōrero saved for $saveDate",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            selectedEntry = null
                                            activeDialog = null
                                        }
                                    }
                                ) {
                                    Text("💾 Save Kōrero")
                                }
                            }
                        }
                    }
                }
            }

        }
    }
}
