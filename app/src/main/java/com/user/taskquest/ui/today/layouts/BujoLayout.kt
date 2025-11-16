package com.user.taskquest.ui.today.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.user.taskquest.data.models.Task
import java.text.SimpleDateFormat
import java.util.*

/**
 * Bullet Journal (BuJo) Layout
 * Displays tasks in a daily log format with rapid logging symbols:
 * • Task (not started)
 * × Task (completed)
 * > Task (migrated/scheduled)
 * - Note
 */
@Composable
fun BujoLayout(
    tasks: List<Task>,
    onTaskClick: (Task) -> Unit,
    onTaskComplete: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Date header (Bullet Journal style)
        item {
            val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
            Text(
                dateFormat.format(Date()),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Divider(modifier = Modifier.padding(vertical = 8.dp))
        }

        // Frog task (if enabled)
        val frogTask = tasks.firstOrNull { it.isFrog && !it.isComplete }
        if (frogTask != null) {
            item {
                Text(
                    "Eat the Frog",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            item {
                BujoTaskItem(
                    task = frogTask,
                    isFrog = true,
                    onClick = { onTaskClick(frogTask) },
                    onComplete = { onTaskComplete(frogTask) }
                )
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Regular tasks
        val regularTasks = tasks.filter { !it.isFrog }
        items(regularTasks) { task ->
            BujoTaskItem(
                task = task,
                isFrog = false,
                onClick = { onTaskClick(task) },
                onComplete = { onTaskComplete(task) }
            )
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

        // Daily gratitude/notes section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Daily Notes",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BujoTaskItem(
    task: Task,
    isFrog: Boolean,
    onClick: () -> Unit,
    onComplete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = if (isFrog) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // BuJo bullet symbol
            if (task.isComplete) {
                Icon(
                    imageVector = Icons.Default.Circle,
                    contentDescription = "Completed",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            } else if (task.scheduledDate != null) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Scheduled",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Circle,
                    contentDescription = "Task",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Checkbox(
                checked = task.isComplete,
                onCheckedChange = { onComplete() }
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isFrog) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                if (task.description.isNotBlank()) {
                    Text(
                        "- ${task.description}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isFrog) {
                            MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                // Tags and metadata
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        task.difficulty.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFrog) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )

                    if (task.estimatedMinutes > 0) {
                        Text(
                            "${task.estimatedMinutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFrog) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        )
                    }

                    if (task.energyLevel > 0) {
                        Text(
                            "Energy: ${task.energyLevel}/5",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFrog) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        )
                    }
                }
            }
        }
    }
}
