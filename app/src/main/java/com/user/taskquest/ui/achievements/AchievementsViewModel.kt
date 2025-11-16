package com.user.taskquest.ui.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.repository.AchievementWithStatus
import com.user.taskquest.data.repository.AchievementsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AchievementsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val achievements: List<AchievementWithStatus> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = 0
)

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    private val achievementsRepository: AchievementsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AchievementsUiState())
    val uiState: StateFlow<AchievementsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            achievementsRepository.getAllAchievementsWithStatus()
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { achievements ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            achievements = achievements,
                            unlockedCount = achievements.count { it.isUnlocked },
                            totalCount = achievements.size
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
