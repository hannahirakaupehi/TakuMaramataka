package com.hannah.takumaramataka.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hannah.takumaramataka.model.MaramatakaEntry

@Composable
fun MaramatakaList(entries: List<MaramatakaEntry>?) {
    if (entries.isNullOrEmpty()) {
        // Fallback UI if no data is available
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(
                text = "⛅ Kāore he raraunga — no maramataka data found.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            items(entries) { entry ->
                MaramatakaCard(entry)
            }
        }
    }
}

@Composable
fun MaramatakaCard(entry: MaramatakaEntry) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📅 ${entry.gregorianDate.orEmpty()}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "🌕 ${entry.maramataka.orEmpty()} — ${entry.moon.orEmpty()}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "⚡ Energy: ${entry.energy.orEmpty()}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "📝 ${entry.notes.orEmpty()}",
                style = MaterialTheme.typography.bodySmall
            )
            HorizontalDivider(modifier = Modifier.padding(top = 12.dp))
        }
    }
}