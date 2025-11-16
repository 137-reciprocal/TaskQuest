package com.user.taskquest.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.ProductivityMode
import com.user.taskquest.data.models.Task
import com.user.taskquest.data.models.UserProfileStats
import com.user.taskquest.data.models.UserStatValue
import com.user.taskquest.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TodayScreenUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val productivityMode: ProductivityMode = ProductivityMode.GTD,
    val isGamificationEnabled: Boolean = false,
    val tasks: List<Task> = emptyList(),
    val currentStreak: Int = 0,
    val xpProgressPercent: Float = 0f,
    val userProfile: UserProfileStats? = null,
    val userStats: List<UserStatValue> = emptyList(),
    val isEatTheFrogEnabled: Boolean = false
)

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val settingsRepository: SettingsRepository,
    private val userStatsRepository: UserStatsRepository,
    private val dailyStreakRepository: DailyStreakRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayScreenUiState())
    val uiState: StateFlow<TodayScreenUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.getProductivityMode(),
                settingsRepository.isGamificationEnabled(),
                settingsRepository.isEatTheFrogEnabled(),
                userStatsRepository.userProfileStats,
                userStatsRepository.userStatValues,
                dailyStreakRepository.currentStreak,
                taskRepository.getTasksForToday()
            ) { mode, isGamified, isEatTheFrog, profileStats, statValues, streak, tasks ->
                TodayScreenUiState(
                    isLoading = false,
                    productivityMode = mode,
                    isGamificationEnabled = isGamified,
                    isEatTheFrogEnabled = isEatTheFrog,
                    tasks = tasks,
                    currentStreak = streak,
                    userProfile = profileStats,
                    userStats = statValues,
                    xpProgressPercent = if (profileStats.xpToNextLevel > 0) {
                        profileStats.currentXp.toFloat() / profileStats.xpToNextLevel.toFloat()
                    } else {
                        0f
                    }
                )
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onTaskCompleted(task: Task) {
        viewModelScope.launch {
            try {
                userStatsRepository.completeTask(task)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to complete task: ${e.message}") }
            }
        }
    }

    fun onSaveTask(task: Task) {
        viewModelScope.launch {
            try {
                if (task.id == 0L) {
                    // New task
                    taskRepository.insertTask(task)
                } else {
                    // Edit existing task
                    taskRepository.updateTask(task)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to save task: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
