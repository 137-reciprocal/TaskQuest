package com.user.taskquest.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.ProductivityMode
import com.user.taskquest.data.repository.SettingsRepository
import com.user.taskquest.data.repository.UserStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainAppUiState(
    val isLoading: Boolean = true,
    val activeTheme: String = "DEFAULT",
    val isGamificationEnabled: Boolean = false,
    val productivityMode: ProductivityMode = ProductivityMode.GTD,
    val shouldShowWeeklySummary: Boolean = false,
    val burnoutWarning: Boolean = false,
    val userLevel: Int = 1
)

sealed class MainAppEvent {
    data class LevelUp(val newLevel: Int, val statPoints: Int) : MainAppEvent()
    data class AchievementUnlocked(val title: String, val description: String) : MainAppEvent()
    data class LootUnlocked(val rewardName: String) : MainAppEvent()
    data class ShowBurnoutWarning(val message: String) : MainAppEvent()
}

@HiltViewModel
class MainAppViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val userStatsRepository: UserStatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainAppUiState())
    val uiState: StateFlow<MainAppUiState> = _uiState.asStateFlow()

    // Events for one-time UI feedback (haptics, dialogs, etc.)
    private val _events = MutableSharedFlow<MainAppEvent>()
    val events: SharedFlow<MainAppEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.isGamificationEnabled(),
                settingsRepository.getProductivityMode(),
                userStatsRepository.userProfileStats
            ) { isGamified, mode, stats ->
                MainAppUiState(
                    isLoading = false,
                    activeTheme = settingsRepository.getActiveTheme(),
                    isGamificationEnabled = isGamified,
                    productivityMode = mode,
                    shouldShowWeeklySummary = settingsRepository.shouldShowWeeklySummary(),
                    userLevel = stats.level
                )
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false) }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onWeeklySummaryShown() {
        viewModelScope.launch {
            settingsRepository.setWeeklySummaryShown()
            _uiState.update { it.copy(shouldShowWeeklySummary = false) }
        }
    }

    fun emitLevelUpEvent(newLevel: Int, statPoints: Int) {
        viewModelScope.launch {
            _events.emit(MainAppEvent.LevelUp(newLevel, statPoints))
        }
    }

    fun emitAchievementUnlockedEvent(title: String, description: String) {
        viewModelScope.launch {
            _events.emit(MainAppEvent.AchievementUnlocked(title, description))
        }
    }

    fun emitLootUnlockedEvent(rewardName: String) {
        viewModelScope.launch {
            _events.emit(MainAppEvent.LootUnlocked(rewardName))
        }
    }

    fun checkBurnoutWarning() {
        viewModelScope.launch {
            // Check shared prefs for burnout warning flag
            // This would be set by BurnoutDetectionWorker
            // For now, simplified
        }
    }
}
