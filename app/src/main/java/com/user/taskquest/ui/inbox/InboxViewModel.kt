package com.user.taskquest.ui.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.Task
import com.user.taskquest.data.repository.SettingsRepository
import com.user.taskquest.data.repository.TaskRepository
import com.user.taskquest.data.repository.UserStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InboxUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val tasks: List<Task> = emptyList(),
    val isGamificationEnabled: Boolean = false
)

@HiltViewModel
class InboxViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val userStatsRepository: UserStatsRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InboxUiState())
    val uiState: StateFlow<InboxUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                taskRepository.getInboxTasks(),
                settingsRepository.isGamificationEnabled()
            ) { tasks, isGamified ->
                InboxUiState(
                    isLoading = false,
                    tasks = tasks,
                    isGamificationEnabled = isGamified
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
