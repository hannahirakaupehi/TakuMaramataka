package com.hannah.takumaramataka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hannah.takumaramataka.model.MaramatakaEntry
import com.hannah.takumaramataka.ui.screens.MaramatakaScreen
import com.hannah.takumaramataka.ui.screens.KoreroArchiveScreen
import com.hannah.takumaramataka.ui.theme.TakuMaramatakaTheme
import com.hannah.takumaramataka.utils.loadMaramatakaFromAssets
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hannah.takumaramataka.ui.screens.MaramatakaViewModel
import com.hannah.takumaramataka.ui.screens.MaramatakaCalendarScreen
import com.hannah.takumaramataka.ui.screens.AboutScreen



// ✅ Add these missing imports
import androidx.navigation.NavType


const val ROUTE_MARAMATAKA = "maramataka"
const val ROUTE_KORERO_ARCHIVE = "korero_archive"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TakuMaramatakaTheme {
                MaramatakaAppContent()
            }
        }
    }
}

@Composable
fun MaramatakaAppContent() {

    val context = LocalContext.current
    val viewModel: MaramatakaViewModel = viewModel()
    val navController = rememberNavController()
    val maramatakaEntries: List<MaramatakaEntry>? = remember {
        loadMaramatakaFromAssets(context)
    }

    NavHost(navController = navController, startDestination = ROUTE_MARAMATAKA) {
        composable(ROUTE_MARAMATAKA) {
            MaramatakaScreen(
                viewModel = viewModel,

                onViewArchive = { navController.navigate(ROUTE_KORERO_ARCHIVE) },
                onNavigateToCalendar = { navController.navigate("calendar") },
                navController = navController // ✅ Comma added above, now this is valid
            )
        }

        composable(ROUTE_KORERO_ARCHIVE) {
            KoreroArchiveScreen(
                viewModel = viewModel,
                navController = navController
            )

        }
        composable("calendar") {
            MaramatakaCalendarScreen(navController = navController)
        }
        composable("about") {
            AboutScreen(navController = navController)
        }
    }
}