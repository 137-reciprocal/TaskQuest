package com.user.taskquest.data.repository

import com.user.taskquest.data.db.QuestDao
import com.user.taskquest.data.db.UserQuestDao
import com.user.taskquest.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestRepository @Inject constructor(
    private val questDao: QuestDao,
    private val userQuestDao: UserQuestDao
) {
    val activeQuests: Flow<List<UserQuest>> = userQuestDao.getActiveQuests()

    suspend fun generateWeeklyQuests() = withContext(Dispatchers.IO) {
        // Deactivate old quests
        userQuestDao.deactivateAllQuests()

        // Get all available quests
        val allQuests = questDao.getAllQuests().first()

        // Randomly select 3 quests
        val selectedQuests = allQuests.shuffled().take(3)

        // Create new user quests
        val userQuests = selectedQuests.map { quest ->
            UserQuest(
                questId = quest.id,
                startDate = System.currentTimeMillis(),
                currentProgress = 0,
                isActive = true,
                isCompleted = false
            )
        }

        userQuestDao.insertAll(userQuests)
    }

    suspend fun updateQuestProgress(task: Task, xpGained: Int) = withContext(Dispatchers.IO) {
        val activeQuests = userQuestDao.getActiveQuests().first()

        activeQuests.forEach { userQuest ->
            val quest = questDao.getQuestById(userQuest.questId) ?: return@forEach

            val shouldUpdate = when (quest.criteriaType) {
                QuestCriteriaType.COMPLETE_X_STAT_TASKS -> {
                    task.primaryStatId == quest.statDefinitionId
                }
                QuestCriteriaType.EARN_X_XP -> {
                    true // Update for any task that gives XP
                }
                QuestCriteriaType.COMPLETE_X_TASKS -> {
                    true // Update for any task
                }
            }

            if (shouldUpdate && !userQuest.isCompleted) {
                val incrementBy = when (quest.criteriaType) {
                    QuestCriteriaType.EARN_X_XP -> xpGained
                    else -> 1
                }

                val newProgress = userQuest.currentProgress + incrementBy

                val isNowCompleted = newProgress >= quest.targetValue

                userQuestDao.update(
                    userQuest.copy(
                        currentProgress = newProgress,
                        isCompleted = isNowCompleted,
                        completionDate = if (isNowCompleted) System.currentTimeMillis() else null
                    )
                )
            }
        }
    }
}
