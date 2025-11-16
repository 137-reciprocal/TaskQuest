package com.user.taskquest.ui.today.layouts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.user.taskquest.data.models.Task

/**
 * GTD (Getting Things Done) Layout
 * Organizes tasks into GTD workflow: Inbox, Next Actions, Scheduled, Waiting
 */
@Composable
fun GtdLayout(
    tasks: List<Task>,
    onTaskClick: (Task) -> Unit,
    onTaskComplete: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val inboxTasks = tasks.filter { it.projectId == null && it.scheduledDate == null }
    val nextActionTasks = tasks.filter { it.projectId != null && it.scheduledDate == null }
    val scheduledTasks = tasks.filter { it.scheduledDate != null }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Inbox
        if (inboxTasks.isNotEmpty()) {
            item {
                Text(
                    "Inbox",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Process these items",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(inboxTasks) { task ->
                GtdTaskCard(
                    task = task,
                    onClick = { onTaskClick(task) },
                    onComplete = { onTaskComplete(task) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Next Actions
        if (nextActionTasks.isNotEmpty()) {
            item {
                Text(
                    "Next Actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Tasks you can do now",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(nextActionTasks) { task ->
                GtdTaskCard(
                    task = task,
                    onClick = { onTaskClick(task) },
                    onComplete = { onTaskComplete(task) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Scheduled
        if (scheduledTasks.isNotEmpty()) {
            item {
                Text(
                    "Scheduled",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Tasks for a specific time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(scheduledTasks) { task ->
                GtdTaskCard(
                    task = task,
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
fun GtdTaskCard(
    task: Task,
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
