package com.hannah.takumaramataka.ui.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hannah.takumaramataka.storage.UserKoreroStore
import com.hannah.takumaramataka.model.KoreroEntry
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KoreroArchiveScreen(
    viewModel: MaramatakaViewModel,
    navController: NavController
) {

    Log.d("KoreroArchiveScreen", "🧪 Composable launched")

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var koreroList by remember { mutableStateOf<List<Pair<String, KoreroEntry>>>(emptyList()) }
    var selectedEntry by remember { mutableStateOf<KoreroEntry?>(null) }

    LaunchedEffect(Unit) {
        Log.d("KoreroArchiveScreen", "🧪 LaunchedEffect triggered")
        coroutineScope.launch {
            val allEntries = UserKoreroStore.exportAll(context)
            Log.d("KoreroArchiveScreen", "🧪 Loaded ${allEntries.size} kōrero entries")
            allEntries.forEach { (filename, entry) ->
                Log.d("KoreroArchiveScreen", "🧪 $filename → ${entry.phase} | ${entry.heading}")
            }
            koreroList = allEntries
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var exportFilename by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📚 Kōrero Archive") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            TextField(
                value = exportFilename,
                onValueChange = { exportFilename = it },
                label = { Text("Name your export file") },
                placeholder = { Text("e.g. My_Korero_Archive") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            Button(
                onClick = {
                    coroutineScope.launch {
                        val safeName = exportFilename.trim().ifEmpty {
                            "All_Korero_${System.currentTimeMillis()}"
                        }
                        val success = UserKoreroStore.exportAllToSingleFile(context, koreroList, safeName)
                        val message = if (success) "✅ Exported as '$safeName'" else "❌ Export failed"
                        Log.d("KoreroArchiveScreen", message)
                        snackbarHostState.showSnackbar(message)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                enabled = koreroList.isNotEmpty()
            ) {
                Text("📤 Export All Kōrero")
            }

            if (koreroList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No kōrero found yet.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(koreroList) { (filename, entry) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .clickable { selectedEntry = entry }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("🌙 ${entry.phase}", style = MaterialTheme.typography.titleMedium)
                                Text("📅 ${entry.date}", style = MaterialTheme.typography.bodyMedium)
                                Text("📝 ${entry.heading}", style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row {
                                    TextButton(onClick = { selectedEntry = entry }) {
                                        Text("View")
                                    }
                                    TextButton(onClick = {
                                        coroutineScope.launch {
                                            val success = UserKoreroStore.deleteKorero(context, filename)
                                            if (success) {
                                                val updated = UserKoreroStore.exportAll(context)
                                                koreroList = updated
                                            }
                                        }
                                    }) {
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            selectedEntry?.let { entry ->
                AlertDialog(
                    onDismissRequest = { selectedEntry = null },
                    confirmButton = {
                        TextButton(onClick = { selectedEntry = null }) {
                            Text("Close")
                        }
                    },
                    title = { Text(entry.heading) },
                    text = {
                        Column {
                            Text("🌙 ${entry.phase}")
                            Text("📅 ${entry.date}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(entry.body)
                        }
                    }
                )
            }
        }
    }
}