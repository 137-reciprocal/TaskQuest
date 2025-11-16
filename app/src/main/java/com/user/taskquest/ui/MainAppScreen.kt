package com.user.taskquest.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.user.taskquest.ui.navigation.Routes
import com.user.taskquest.ui.navigation.TaskQuestNavHost

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Today : BottomNavItem(Routes.TODAY, "Today", Icons.Filled.Home)
    object Inbox : BottomNavItem(Routes.INBOX, "Inbox", Icons.Filled.Inbox)
    object Plan : BottomNavItem(Routes.PLAN, "Projects", Icons.Filled.List)
    object Profile : BottomNavItem(Routes.PROFILE, "Profile", Icons.Filled.Person)
}

@Composable
fun MainAppScreen(
    isGamificationEnabled: Boolean = false
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = if (isGamificationEnabled) {
        listOf(
            BottomNavItem.Today,
            BottomNavItem.Inbox,
            BottomNavItem.Plan,
            BottomNavItem.Profile
        )
    } else {
        listOf(
            BottomNavItem.Today,
            BottomNavItem.Inbox,
            BottomNavItem.Plan
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }

                // Settings icon
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentDestination?.hierarchy?.any { it.route == Routes.SETTINGS } == true,
                    onClick = {
                        navController.navigate(Routes.SETTINGS) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        TaskQuestNavHost(
            navController = navController,
            startDestination = Routes.TODAY
        )
    }
}
