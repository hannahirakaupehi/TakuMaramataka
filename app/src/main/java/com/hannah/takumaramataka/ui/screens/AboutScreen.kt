package com.hannah.takumaramataka.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.material.icons.automirrored.filled.ArrowBack


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mō tēnei taupānga", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("🌿 Taku Maramataka", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("He taupānga i hangaia hei tautoko i te oranga o te whānau mā te maramataka Māori. This app was created to support whānau wellbeing through lunar reflection and kaupapa Māori design.")

            Spacer(Modifier.height(16.dp))
            Text("🔍 Resources & Acknowledgements", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text("• Maramataka knowledge shared by tohunga and community educators")
            Text("• Tāwhai, W. (2013). Living by the Moon")
            Text("• www.allright.org.nz/tools/maramataka")
            Text("• Android Studio, Jetpack Compose, Material 3")
            Text("• Unicode and emoji libraries for visual storytelling")
            Text("• Microsoft Copilot — for debugging, scaffolding, and creative support")

            Spacer(Modifier.height(16.dp))
            Text("🧠 Guided by kaupapa Māori principles of:", style = MaterialTheme.typography.titleMedium)
            Text("• Manaakitanga, Whakapapa, Kaitiakitanga, Mātauranga Māori")

            Spacer(Modifier.height(16.dp))
            Text("✨ Created by Hannah Irakau Pehi", style = MaterialTheme.typography.bodyLarge)
            Text("Kairāranga, systems designer, and whānau educator")

            Spacer(Modifier.height(24.dp))
            Text("Version 1.0.0", style = MaterialTheme.typography.labelMedium)
        }
    }
}