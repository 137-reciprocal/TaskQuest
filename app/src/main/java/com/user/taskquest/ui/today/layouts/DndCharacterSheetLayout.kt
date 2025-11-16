package com.user.taskquest.ui.today.layouts

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.user.taskquest.data.models.Task
import com.user.taskquest.data.models.UserProfileStats
import com.user.taskquest.data.models.UserStatValue

/**
 * D&D Character Sheet Layout
 * Displays user stats and tasks in a fantasy RPG character sheet style
 */
@Composable
fun DndCharacterSheetLayout(
    tasks: List<Task>,
    userProfile: UserProfileStats?,
    userStats: List<UserStatValue>,
    onTaskClick: (Task) -> Unit,
    onTaskComplete: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Character Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Adventurer",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Level ${userProfile?.level ?: 1} Productivity Hero",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // XP Bar
                    Column {
                        LinearProgressIndicator(
                            progress = {
                                val current = userProfile?.currentXp?.toFloat() ?: 0f
                                val needed = userProfile?.xpToNextLevel?.toFloat() ?: 1f
                                (current / needed).coerceIn(0f, 1f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                        Text(
                            "XP: ${userProfile?.currentXp ?: 0} / ${userProfile?.xpToNextLevel ?: 100}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Ability Scores (Stats)
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Ability Scores",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Display stats in a grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        userStats.chunked(2).forEach { statPair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                statPair.forEach { stat ->
                                    AbilityScoreBox(
                                        name = getStatName(stat.statDefinitionId),
                                        value = stat.value,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                // Fill empty space if odd number
                                if (statPair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (userProfile != null && userProfile.unspentStatPoints > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Unspent Points: ${userProfile.unspentStatPoints}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }

        // Quests (Tasks)
        item {
            Text(
                "Active Quests",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(tasks) { task ->
            DndQuestCard(
                task = task,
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
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No active quests",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AbilityScoreBox(
    name: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            // Modifier (D&D style)
            val modifier = (value - 10) / 2
            Text(
                if (modifier >= 0) "+$modifier" else modifier.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DndQuestCard(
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
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        task.title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    // Quest difficulty as D&D challenge rating
                    Text(
                        "CR ${getDifficultyCR(task.difficulty.name)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                if (task.description.isNotBlank()) {
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Quest rewards
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    if (task.xpGained > 0) {
                        Text(
                            "Reward: ${task.xpGained} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (task.difficulty.name == "LARGE" || task.difficulty.name == "EPIC") {
                        Text(
                            "Loot drop possible!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

// Helper functions
private fun getStatName(statDefId: Long): String {
    // Map stat definition IDs to D&D style names
    // This is a placeholder - ideally would fetch from StatDefinition
    return when (statDefId) {
        1L -> "STR"
        2L -> "DEX"
        3L -> "CON"
        4L -> "INT"
        5L -> "WIS"
        6L -> "CHA"
        else -> "STAT"
    }
}

private fun getDifficultyCR(difficulty: String): String {
    return when (difficulty) {
        "TINY" -> "1/4"
        "SMALL" -> "1/2"
        "MEDIUM" -> "1"
        "LARGE" -> "3"
        "EPIC" -> "5"
        else -> "1"
    }
}
