package com.user.taskquest.ui.weeklysummary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.db.TaskDao
import com.user.taskquest.data.db.UserProfileStatsDao
import com.user.taskquest.data.db.UserStatValueDao
import com.user.taskquest.data.repository.DailyStreakRepository
import com.user.taskquest.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class WeeklySummaryData(
    val tasksCompleted: Int = 0,
    val xpEarned: Int = 0,
    val uniqueStatsUsed: Int = 0,
    val currentStreak: Int = 0,
    val balanceBonusEarned: Boolean = false,
    val burnoutWarning: String? = null,
    val recommendation: String? = null
)

data class WeeklySummaryUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val summaryData: WeeklySummaryData = WeeklySummaryData()
)

@HiltViewModel
class WeeklySummaryViewModel @Inject constructor(
    private val taskDao: TaskDao,
    private val userProfileStatsDao: UserProfileStatsDao,
    private val userStatValueDao: UserStatValueDao,
    private val dailyStreakRepository: DailyStreakRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeeklySummaryUiState())
    val uiState: StateFlow<WeeklySummaryUiState> = _uiState.asStateFlow()

    init {
        loadWeeklySummary()
    }

    private fun loadWeeklySummary() {
        viewModelScope.launch {
            try {
                val today = LocalDate.now().toEpochDay()
                val weekStart = today - 6 // Last 7 days

                // Get task stats
                val tasksCompleted = taskDao.getCompletedTaskCount(weekStart, today)
                val uniqueStatsUsed = taskDao.getUniqueStatsUsed(weekStart, today)

                // Get profile stats
                val profileStats = userProfileStatsDao.getProfileStatsSync()
                val previousXp = profileStats?.currentXp ?: 0

                // Calculate XP earned this week (approximate - would need a better tracking system)
                // For now, just show current XP
                val xpEarned = previousXp

                // Get streak
                val currentStreak = dailyStreakRepository.currentStreak.first()

                // Check for balance bonus (if 4+ unique stats used)
                val balanceBonusEarned = uniqueStatsUsed >= 4

                // Check for burnout warning (if one stat is over-used)
                var burnoutWarning: String? = null
                val last50Tasks = taskDao.getLastCompletedTasks(50)
                val statCounts = last50Tasks.mapNotNull { it.primaryStatId }.groupingBy { it }.eachCount()
                val maxStatUsage = statCounts.values.maxOrNull() ?: 0
                if (maxStatUsage > 30) { // Over 60% usage
                    burnoutWarning = "You're focusing too much on one stat. Try diversifying your tasks!"
                }

                // Recommendation
                val recommendation = when {
                    tasksCompleted < 5 -> "Try to complete at least 5 tasks this week for steady progress."
                    uniqueStatsUsed < 3 -> "Diversify your tasks to use more stats and earn balance bonuses."
                    currentStreak < 7 -> "Keep building your streak! Complete tasks daily."
                    else -> "Great work! You're maintaining excellent balance and consistency."
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        summaryData = WeeklySummaryData(
                            tasksCompleted = tasksCompleted,
                            xpEarned = xpEarned,
                            uniqueStatsUsed = uniqueStatsUsed,
                            currentStreak = currentStreak,
                            balanceBonusEarned = balanceBonusEarned,
                            burnoutWarning = burnoutWarning,
                            recommendation = recommendation
                        )
                    )
                }

                // Mark weekly summary as shown
                settingsRepository.setWeeklySummaryPending(false)

            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
