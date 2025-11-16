package com.user.taskquest.ui.today.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.user.taskquest.data.models.Task

/**
 * Eisenhower Matrix Layout
 * Organizes tasks into 4 quadrants:
 * 1. Urgent + Important (Do First)
 * 2. Not Urgent + Important (Schedule)
 * 3. Urgent + Not Important (Delegate)
 * 4. Not Urgent + Not Important (Eliminate)
 */
@Composable
fun EisenhowerLayout(
    tasks: List<Task>,
    onTaskClick: (Task) -> Unit,
    onTaskComplete: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val doFirstTasks = tasks.filter { it.isUrgent && it.isImportant }
    val scheduleTasks = tasks.filter { !it.isUrgent && it.isImportant }
    val delegateTasks = tasks.filter { it.isUrgent && !it.isImportant }
    val eliminateTasks = tasks.filter { !it.isUrgent && !it.isImportant }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quadrant 1: Urgent + Important (RED)
        if (doFirstTasks.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "DO FIRST",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            "Urgent & Important",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            items(doFirstTasks) { task ->
                EisenhowerTaskCard(
                    task = task,
                    quadrantColor = MaterialTheme.colorScheme.error,
                    onClick = { onTaskClick(task) },
                    onComplete = { onTaskComplete(task) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Quadrant 2: Not Urgent + Important (BLUE)
        if (scheduleTasks.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "SCHEDULE",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Not Urgent but Important",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            items(scheduleTasks) { task ->
                EisenhowerTaskCard(
                    task = task,
                    quadrantColor = MaterialTheme.colorScheme.primary,
                    onClick = { onTaskClick(task) },
                    onComplete = { onTaskComplete(task) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Quadrant 3: Urgent + Not Important (YELLOW)
        if (delegateTasks.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "DELEGATE",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            "Urgent but Not Important",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            items(delegateTasks) { task ->
                EisenhowerTaskCard(
                    task = task,
                    quadrantColor = MaterialTheme.colorScheme.tertiary,
                    onClick = { onTaskClick(task) },
                    onComplete = { onTaskComplete(task) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Quadrant 4: Not Urgent + Not Important (GRAY)
        if (eliminateTasks.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "ELIMINATE",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Not Urgent & Not Important",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(eliminateTasks) { task ->
                EisenhowerTaskCard(
                    task = task,
                    quadrantColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { onTaskClick(task) },
                    onComplete = { onTaskComplete(task) }
                )
            }
        }

        // Empty state
        if (tasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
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

@Composable
fun EisenhowerTaskCard(
    task: Task,
    quadrantColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    onComplete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Colored indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .background(quadrantColor)
            )

            Checkbox(
                checked = task.isComplete,
                onCheckedChange = { onComplete() }
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                if (task.description.isNotBlank()) {
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Metadata
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        task.difficulty.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (task.estimatedMinutes > 0) {
                        Text(
                            "${task.estimatedMinutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}
