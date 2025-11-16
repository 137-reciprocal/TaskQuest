package com.user.taskquest.ui.today

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.user.taskquest.data.models.Task
import com.user.taskquest.ui.animations.Animations
import com.user.taskquest.ui.animations.animateProgressAsState
import com.user.taskquest.ui.animations.slideInFromBottom
import com.user.taskquest.ui.components.TaskDialog
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    navController: NavController,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showTaskDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }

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

    // Task creation/editing dialog
    if (showTaskDialog) {
        TaskDialog(
            task = taskToEdit,
            isGamificationEnabled = uiState.isGamificationEnabled,
            onDismiss = {
                showTaskDialog = false
                taskToEdit = null
            },
            onSave = { task ->
                viewModel.onSaveTask(task)
                showTaskDialog = false
                taskToEdit = null
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showTaskDialog = true
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add task")
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Today") },
                actions = {
                    if (uiState.isGamificationEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                Icons.Filled.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = Color(0xFFFF6F00)
                            )
                            Text(
                                "${uiState.currentStreak}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 4.dp, end = 8.dp)
                            )
                            // Animated XP progress
                            val animatedProgress by animateProgressAsState(
                                targetValue = uiState.xpProgressPercent,
                                label = "xpProgress"
                            )
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            )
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
                itemsIndexed(
                    items = uiState.tasks,
                    key = { _, task -> task.id }
                ) { index, task ->
                    TaskItem(
                        task = task,
                        onTaskCompleted = { viewModel.onTaskCompleted(it) },
                        modifier = Modifier
                            .slideInFromBottom(
                                visible = isVisible,
                                delay = index * 50
                            )
                            .animateItem()
                    )
                }

                if (uiState.tasks.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp)
                                .slideInFromBottom(visible = isVisible),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No tasks for today",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onTaskCompleted: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    var isCompleting by remember { mutableStateOf(false) }

    // Completion animation
    val scale by animateFloatAsState(
        targetValue = if (isCompleting) 0.8f else 1f,
        animationSpec = Animations.smoothTween(Animations.DURATION_SHORT),
        label = "taskScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isCompleting) 0f else 1f,
        animationSpec = Animations.smoothTween(Animations.DURATION_SHORT),
        label = "taskAlpha"
    )

    LaunchedEffect(isCompleting) {
        if (isCompleting) {
            delay(Animations.DURATION_SHORT.toLong())
            onTaskCompleted(task)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isComplete,
                onCheckedChange = {
                    if (!task.isComplete) {
                        isCompleting = true
                    }
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.bodyLarge)
                if (task.description.isNotEmpty()) {
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
