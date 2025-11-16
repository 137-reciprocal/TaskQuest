package com.user.taskquest.ui.projectdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.db.ProjectDao
import com.user.taskquest.data.db.TaskDao
import com.user.taskquest.data.models.Project
import com.user.taskquest.data.models.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProjectDetailUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val project: Project? = null,
    val tasks: List<Task> = emptyList(),
    val completedTasksCount: Int = 0,
    val totalTasksCount: Int = 0,
    val totalXpEarned: Int = 0
)

@HiltViewModel
class ProjectDetailViewModel @Inject constructor(
    private val projectDao: ProjectDao,
    private val taskDao: TaskDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val projectId: Long = savedStateHandle.get<Long>("projectId") ?: 0L

    private val _uiState = MutableStateFlow(ProjectDetailUiState())
    val uiState: StateFlow<ProjectDetailUiState> = _uiState.asStateFlow()

    init {
        loadProjectDetails()
    }

    private fun loadProjectDetails() {
        viewModelScope.launch {
            try {
                val project = projectDao.getProjectById(projectId)
                if (project == null) {
                    _uiState.update { it.copy(isLoading = false, error = "Project not found") }
                    return@launch
                }

                taskDao.getTasksByProject(projectId)
                    .catch { e ->
                        _uiState.update { it.copy(isLoading = false, error = e.message) }
                    }
                    .collect { tasks ->
                        val completedTasks = tasks.filter { it.isComplete }
                        val totalXp = completedTasks.sumOf { it.xpGained }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                project = project,
                                tasks = tasks,
                                completedTasksCount = completedTasks.size,
                                totalTasksCount = tasks.size,
                                totalXpEarned = totalXp
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onToggleTaskComplete(task: Task) {
        viewModelScope.launch {
            try {
                taskDao.update(task.copy(isComplete = !task.isComplete))
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to update task: ${e.message}") }
            }
        }
    }

    fun onArchiveProject() {
        viewModelScope.launch {
            try {
                val project = _uiState.value.project
                if (project != null) {
                    projectDao.update(project.copy(isArchived = true))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to archive project: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
