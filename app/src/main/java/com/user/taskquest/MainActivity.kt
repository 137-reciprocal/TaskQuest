package com.user.taskquest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.user.taskquest.data.repository.SettingsRepository
import com.user.taskquest.theme.AppThemes
import com.user.taskquest.theme.TaskQuestTheme
import com.user.taskquest.ui.MainAppScreen
import com.user.taskquest.ui.navigation.Routes
import com.user.taskquest.ui.navigation.TaskQuestNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val scope = rememberCoroutineScope()
            var hasCompletedOnboarding by remember { mutableStateOf<Boolean?>(null) }
            var activeThemeName by remember { mutableStateOf("DEFAULT") }
            var isGamificationEnabled by remember { mutableStateOf(false) }

            // Check onboarding status and settings
            LaunchedEffect(Unit) {
                scope.launch {
                    hasCompletedOnboarding = settingsRepository.hasCompletedOnboarding()
                    activeThemeName = settingsRepository.getActiveTheme()
                    isGamificationEnabled = settingsRepository.isGamificationEnabled().first()
                }
            }

            val themeData = AppThemes.getThemeByName(activeThemeName)

            TaskQuestTheme(themeData = themeData) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (hasCompletedOnboarding) {
                        null -> {
                            // Loading
                        }
                        true -> {
                            MainAppScreen(isGamificationEnabled = isGamificationEnabled)
                        }
                        false -> {
                            val navController = rememberNavController()
                            TaskQuestNavHost(
                                navController = navController,
                                startDestination = Routes.ONBOARDING
                            )
                        }
                    }
                }
            }
        }
    }
}
