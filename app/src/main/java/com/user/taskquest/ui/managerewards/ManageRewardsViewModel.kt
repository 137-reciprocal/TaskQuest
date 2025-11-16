package com.user.taskquest.ui.managerewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.Reward
import com.user.taskquest.data.models.RewardWeight
import com.user.taskquest.data.repository.RewardsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageRewardsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val rewards: List<Reward> = emptyList()
)

@HiltViewModel
class ManageRewardsViewModel @Inject constructor(
    private val rewardsRepository: RewardsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageRewardsUiState())
    val uiState: StateFlow<ManageRewardsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            rewardsRepository.getAllRewards()
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { rewards ->
                    _uiState.update {
                        it.copy(isLoading = false, rewards = rewards)
                    }
                }
        }
    }

    fun onCreateNewReward(name: String, description: String, weight: RewardWeight) {
        viewModelScope.launch {
            try {
                rewardsRepository.createNewReward(name, description, weight)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to create reward: ${e.message}") }
            }
        }
    }

    fun onDeleteReward(reward: Reward) {
        viewModelScope.launch {
            try {
                rewardsRepository.deleteReward(reward)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to delete reward: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
