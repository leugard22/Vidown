package app.vidown.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import app.vidown.navigation.AppNavigation
import app.vidown.navigation.BottomNavBar
import app.vidown.ui.settings.SettingsViewModel
import app.vidown.ui.theme.Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val settingsViewModel: SettingsViewModel = hiltViewModel()

            LaunchedEffect(Unit) {
                settingsViewModel.checkAppUpdates(manual = false)
            }

            val appTheme by mainViewModel.appTheme.collectAsStateWithLifecycle()
            val useDynamicColor by mainViewModel.useDynamicColor.collectAsStateWithLifecycle()
            val colorAccent by mainViewModel.colorAccent.collectAsStateWithLifecycle()
            val activeDownloadCount by mainViewModel.activeDownloadCount.collectAsStateWithLifecycle()

            Theme(
                appTheme = appTheme,
                dynamicColor = useDynamicColor,
                colorAccent = colorAccent
            ) {
                val navController = rememberNavController()
                Scaffold(
                    bottomBar = {
                        BottomNavBar(
                            navController = navController,
                            activeDownloadCount = activeDownloadCount
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    AppNavigation(
                        navController = navController,
                        paddingValues = paddingValues
                    )
                }
            }
        }
    }
}
