package com.user.taskquest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.user.taskquest.ui.onboarding.OnboardingScreen
import com.user.taskquest.ui.today.TodayScreen
import com.user.taskquest.ui.inbox.InboxScreen
import com.user.taskquest.ui.plan.PlanScreen
import com.user.taskquest.ui.profile.ProfileScreen
import com.user.taskquest.ui.settings.SettingsScreen
import com.user.taskquest.ui.managestats.ManageStatsScreen
import com.user.taskquest.ui.managerewards.ManageRewardsScreen
import com.user.taskquest.ui.achievements.AchievementsScreen
import com.user.taskquest.ui.weeklysummary.WeeklySummaryScreen
import com.user.taskquest.ui.projectdetail.ProjectDetailScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val TODAY = "today"
    const val INBOX = "inbox"
    const val PLAN = "plan"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val MANAGE_STATS = "manage_stats"
    const val MANAGE_REWARDS = "manage_rewards"
    const val ACHIEVEMENTS = "achievements"
    const val WEEKLY_SUMMARY = "weekly_summary"
    const val PROJECT_DETAIL = "project_detail/{projectId}"

    fun projectDetailRoute(projectId: Long) = "project_detail/$projectId"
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

        composable(Routes.MANAGE_STATS) {
            ManageStatsScreen(navController = navController)
        }

        composable(Routes.MANAGE_REWARDS) {
            ManageRewardsScreen(navController = navController)
        }

        composable(Routes.ACHIEVEMENTS) {
            AchievementsScreen(navController = navController)
        }

        composable(Routes.WEEKLY_SUMMARY) {
            WeeklySummaryScreen(navController = navController)
        }

        composable(
            route = Routes.PROJECT_DETAIL,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
            ProjectDetailScreen(
                projectId = projectId,
                navController = navController
            )
        }
    }
}
