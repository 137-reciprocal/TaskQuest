package com.user.taskquest.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.user.taskquest.data.models.Task
import com.user.taskquest.data.models.TaskDifficulty
import java.text.SimpleDateFormat
import java.util.*

/**
 * Dialog for creating or editing a task.
 * Supports all task fields and includes validation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    task: Task? = null,
    isGamificationEnabled: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    val isEditing = task != null

    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var dueDate by remember { mutableStateOf<Long?>(task?.dueDate) }
    var difficulty by remember { mutableStateOf(task?.difficulty ?: TaskDifficulty.MEDIUM) }
    var primaryStatId by remember { mutableStateOf<Long?>(task?.primaryStatId) }
    var projectId by remember { mutableStateOf<Long?>(task?.projectId) }
    var goalId by remember { mutableStateOf<Long?>(task?.goalId) }
    var isRestDay by remember { mutableStateOf(task?.isRestDay ?: false) }

    var showDifficultyMenu by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEditing) "Edit Task" else "Create Task")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Title field (required)
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = it.isBlank()
                    },
                    label = { Text("Title *") },
                    isError = titleError,
                    supportingText = {
                        if (titleError) {
                            Text("Title is required")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description field
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Due Date picker
                OutlinedButton(
                    onClick = { /* TODO: Show date picker */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DateRange, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (dueDate != null) {
                            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                                .format(Date(dueDate!!))
                        } else {
                            "Set Due Date"
                        }
                    )
                }

                if (dueDate != null) {
                    TextButton(
                        onClick = { dueDate = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear Due Date")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Gamification fields (only show if enabled)
                AnimatedVisibility(
                    visible = isGamificationEnabled,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        // Difficulty dropdown
                        ExposedDropdownMenuBox(
                            expanded = showDifficultyMenu,
                            onExpandedChange = { showDifficultyMenu = it }
                        ) {
                            OutlinedTextField(
                                value = difficulty.name,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Difficulty") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = showDifficultyMenu)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = showDifficultyMenu,
                                onDismissRequest = { showDifficultyMenu = false }
                            ) {
                                TaskDifficulty.entries.forEach { diff ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(diff.name)
                                                Text(
                                                    getDifficultyDescription(diff),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            difficulty = diff
                                            showDifficultyMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Primary Stat (TODO: Make this a proper dropdown with actual stat definitions)
                        OutlinedTextField(
                            value = primaryStatId?.toString() ?: "",
                            onValueChange = { primaryStatId = it.toLongOrNull() },
                            label = { Text("Primary Stat ID") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Rest Day checkbox
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Rest Day (protects streak)",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Switch(
                                checked = isRestDay,
                                onCheckedChange = { isRestDay = it }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Project and Goal IDs (simplified for now)
                OutlinedTextField(
                    value = projectId?.toString() ?: "",
                    onValueChange = { projectId = it.toLongOrNull() },
                    label = { Text("Project ID (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = goalId?.toString() ?: "",
                    onValueChange = { goalId = it.toLongOrNull() },
                    label = { Text("Goal ID (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@TextButton
                    }

                    val newTask = Task(
                        id = task?.id ?: 0,
                        title = title.trim(),
                        description = description.trim(),
                        dueDate = dueDate,
                        scheduledDate = task?.scheduledDate ?: System.currentTimeMillis(),
                        difficulty = difficulty,
                        primaryStatId = primaryStatId,
                        projectId = projectId,
                        goalId = goalId,
                        isComplete = task?.isComplete ?: false,
                        completionDate = task?.completionDate,
                        isRestDay = isRestDay
                    )

                    onSave(newTask)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Returns a description for each difficulty level.
 */
private fun getDifficultyDescription(difficulty: TaskDifficulty): String {
    return when (difficulty) {
        TaskDifficulty.TINY -> "Quick task, <15 min"
        TaskDifficulty.SMALL -> "Short task, 15-30 min"
        TaskDifficulty.MEDIUM -> "Standard task, 30-60 min"
        TaskDifficulty.LARGE -> "Big task, 1-2 hours (10% loot chance)"
        TaskDifficulty.EPIC -> "Major project, 2+ hours"
    }
}
