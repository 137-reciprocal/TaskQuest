package com.user.taskquest.data.repository

import com.google.gson.Gson
import com.user.taskquest.data.db.*
import com.user.taskquest.data.models.*
import com.user.taskquest.data.sync.GoogleDriveService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val googleDriveService: GoogleDriveService,
    private val taskDao: TaskDao,
    private val projectDao: ProjectDao,
    private val goalDao: GoalDao,
    private val userProfileStatsDao: UserProfileStatsDao,
    private val statDefinitionDao: StatDefinitionDao,
    private val userStatValueDao: UserStatValueDao,
    private val rewardDao: RewardDao,
    private val userUnlockedAchievementDao: UserUnlockedAchievementDao,
    private val gson: Gson
) {

    suspend fun backupToDrive(): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Gather all data
            val tasks = taskDao.getAllTasks().first()
            val projects = projectDao.getAllProjects().first()
            val goals = goalDao.getAllGoals().first()
            val profileStats = userProfileStatsDao.getProfileStatsSync()
                ?: return@withContext Result.failure(Exception("No profile stats found"))
            val statDefinitions = statDefinitionDao.getAllStatDefinitions().first()
            val statValues = userStatValueDao.getStatValues().first()
            val rewards = rewardDao.getAllRewards().first()
            val unlockedAchievements = userUnlockedAchievementDao.getAllUnlockedAchievements().first()

            // Create sync data object
            val syncData = SyncData(
                version = 1,
                tasks = tasks,
                projects = projects,
                goals = goals,
                userProfileStats = profileStats,
                statDefinitions = statDefinitions,
                userStatValues = statValues,
                rewards = rewards,
                unlockedAchievements = unlockedAchievements
            )

            // Upload to Drive
            googleDriveService.uploadBackup(syncData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreFromDrive(): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Download from Drive
            val result = googleDriveService.downloadBackup()

            if (result.isFailure) {
                return@withContext Result.failure(result.exceptionOrNull()!!)
            }

            val syncData = result.getOrNull()
                ?: return@withContext Result.failure(Exception("No data received"))

            // DESTRUCTIVE RESTORE - Clear existing data
            taskDao.deleteAll()
            projectDao.deleteAll()
            goalDao.deleteAll()

            // Restore data
            syncData.tasks.forEach { taskDao.insert(it) }
            syncData.projects.forEach { projectDao.insert(it) }
            syncData.goals.forEach { goalDao.insert(it) }
            userProfileStatsDao.update(syncData.userProfileStats)

            // Restore custom stats
            syncData.statDefinitions.filter { it.isCustom }.forEach {
                statDefinitionDao.insert(it)
            }

            syncData.userStatValues.forEach { userStatValueDao.insert(it) }

            // Restore rewards (custom only)
            syncData.rewards.filter { it.isCustom }.forEach {
                rewardDao.insert(it)
            }

            // Restore achievements
            syncData.unlockedAchievements.forEach {
                userUnlockedAchievementDao.insert(it)
            }

            Result.success("Restore complete")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(): Result<String> = withContext(Dispatchers.IO) {
        googleDriveService.signIn()
    }

    suspend fun signOut() = withContext(Dispatchers.IO) {
        googleDriveService.signOut()
    }

    fun isSignedIn(): Boolean = googleDriveService.isSignedIn()

    fun getAccountEmail(): String? = googleDriveService.getAccountEmail()
}
