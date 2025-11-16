package com.user.taskquest.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.UserProfileStats
import com.user.taskquest.data.models.UserStatValue
import com.user.taskquest.data.repository.SettingsRepository
import com.user.taskquest.data.repository.StatRecommendation
import com.user.taskquest.data.repository.UserStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val profileStats: UserProfileStats? = null,
    val statValues: List<UserStatValue> = emptyList(),
    val recommendation: StatRecommendation? = null,
    val activeTheme: String = "DEFAULT"
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userStatsRepository: UserStatsRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                userStatsRepository.userProfileStats,
                userStatsRepository.userStatValues,
                userStatsRepository.getStatRecommendation()
            ) { stats, statValues, recommendation ->
                ProfileUiState(
                    isLoading = false,
                    profileStats = stats,
                    statValues = statValues,
                    recommendation = recommendation,
                    activeTheme = settingsRepository.getActiveTheme()
                )
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onApplyStatPoint(statDefinitionId: Long) {
        viewModelScope.launch {
            try {
                userStatsRepository.applyStatPoint(statDefinitionId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to apply stat point: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
