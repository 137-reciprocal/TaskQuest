package com.user.taskquest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.user.taskquest.ui.onboarding.OnboardingScreen
import com.user.taskquest.ui.today.TodayScreen
import com.user.taskquest.ui.inbox.InboxScreen
import com.user.taskquest.ui.plan.PlanScreen
import com.user.taskquest.ui.profile.ProfileScreen
import com.user.taskquest.ui.settings.SettingsScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val TODAY = "today"
    const val INBOX = "inbox"
    const val PLAN = "plan"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
}

@Composable
fun TaskQuestNavHost(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onOnboardingComplete = {
                    navController.navigate(Routes.TODAY) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.TODAY) {
            TodayScreen(navController = navController)
        }

        composable(Routes.INBOX) {
            InboxScreen(navController = navController)
        }

        composable(Routes.PLAN) {
            PlanScreen(navController = navController)
        }

        composable(Routes.PROFILE) {
            ProfileScreen(navController = navController)
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(navController = navController)
        }
    }
}
