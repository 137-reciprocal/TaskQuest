package com.user.taskquest.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.Project
import com.user.taskquest.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class PlanUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val projects: List<Project> = emptyList()
)

@HiltViewModel
class PlanViewModel @Inject constructor(
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlanUiState())
    val uiState: StateFlow<PlanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            projectRepository.getAllActiveProjects()
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { projects ->
                    _uiState.update {
                        it.copy(isLoading = false, projects = projects)
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
