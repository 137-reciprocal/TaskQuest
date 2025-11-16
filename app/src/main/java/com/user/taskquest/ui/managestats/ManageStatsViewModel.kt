package com.user.taskquest.ui.managestats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.StatDefinition
import com.user.taskquest.data.repository.UserStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageStatsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val statDefinitions: List<StatDefinition> = emptyList()
)

@HiltViewModel
class ManageStatsViewModel @Inject constructor(
    private val userStatsRepository: UserStatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageStatsUiState())
    val uiState: StateFlow<ManageStatsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userStatsRepository.getAllEnabledStatDefinitions()
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { stats ->
                    _uiState.update {
                        it.copy(isLoading = false, statDefinitions = stats)
                    }
                }
        }
    }

    fun onCreateNewStat(name: String, description: String, iconName: String) {
        viewModelScope.launch {
            try {
                userStatsRepository.createNewStat(name, description, iconName)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to create stat: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
