package com.user.taskquest.ui.profile

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.user.taskquest.ui.animations.Animations
import com.user.taskquest.ui.animations.animateProgressAsState
import com.user.taskquest.ui.animations.pulseAnimation
import com.user.taskquest.ui.animations.slideInFromBottom
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Error handling
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            snackbarHostState.showSnackbar(
                message = error,
                actionLabel = "Dismiss"
            )
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("Profile") })
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            var isVisible by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                isVisible = true
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // Profile Stats Card
                item {
                    uiState.profileStats?.let { stats ->
                        val xpProgress = if (stats.xpToNextLevel > 0) {
                            stats.currentXp.toFloat() / stats.xpToNextLevel.toFloat()
                        } else {
                            0f
                        }
                        val isNearLevelUp = xpProgress > 0.8f

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .slideInFromBottom(visible = isVisible)
                                .pulseAnimation(trigger = isNearLevelUp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Level ${stats.level}",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "XP: ${stats.currentXp} / ${stats.xpToNextLevel}",
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                // Animated progress bar
                                val animatedProgress by animateProgressAsState(
                                    targetValue = xpProgress,
                                    label = "xpProgress"
                                )
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                )
                                Text(
                                    "Unspent Stat Points: ${stats.unspentStatPoints}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "Streak Shields: ${stats.streakShields}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // Stats Section
                item {
                    Text(
                        "Stats",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .slideInFromBottom(visible = isVisible, delay = 100)
                    )
                }

                itemsIndexed(
                    items = uiState.statValues,
                    key = { _, stat -> stat.statDefinitionId }
                ) { index, statValue ->
                    var justAllocated by remember { mutableStateOf(false) }

                    // Bounce animation when stat point is allocated
                    val scale by animateFloatAsState(
                        targetValue = if (justAllocated) 1.15f else 1f,
                        animationSpec = Animations.bounceSpring(),
                        label = "statScale",
                        finishedListener = { justAllocated = false }
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .slideInFromBottom(visible = isVisible, delay = 150 + (index * 50))
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Stat ID: ${statValue.statDefinitionId}", style = MaterialTheme.typography.bodyLarge)
                                Text("Value: ${statValue.value}", style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(
                                onClick = {
                                    justAllocated = true
                                    viewModel.onApplyStatPoint(statValue.statDefinitionId)
                                },
                                enabled = (uiState.profileStats?.unspentStatPoints ?: 0) > 0
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Add point")
                            }
                        }
                    }
                }

                // Recommendation
                uiState.recommendation?.let { rec ->
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .slideInFromBottom(
                                    visible = isVisible,
                                    delay = 150 + (uiState.statValues.size * 50)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Recommendation",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "Your dominant stat: ${rec.dominantStatId ?: "None"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // Navigation buttons section
                item {
                    Text(
                        "Manage",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 0.dp)
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { navController.navigate(com.user.taskquest.ui.navigation.Routes.MANAGE_STATS) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text("Manage Custom Stats")
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { navController.navigate(com.user.taskquest.ui.navigation.Routes.MANAGE_REWARDS) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text("Manage Rewards")
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { navController.navigate(com.user.taskquest.ui.navigation.Routes.ACHIEVEMENTS) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text("View Achievements")
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { navController.navigate(com.user.taskquest.ui.navigation.Routes.WEEKLY_SUMMARY) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text("Weekly Summary")
                    }
                }
            }
        }
    }
}
