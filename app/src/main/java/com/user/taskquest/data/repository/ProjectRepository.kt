package com.user.taskquest.data.repository

import com.user.taskquest.data.db.ProjectDao
import com.user.taskquest.data.models.Project
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao
) {
    fun getAllActiveProjects(): Flow<List<Project>> {
        return projectDao.getAllActiveProjects()
    }

    suspend fun getProjectById(projectId: Long): Project? {
        return projectDao.getProjectById(projectId)
    }

    suspend fun insertProject(project: Project): Long {
        return projectDao.insert(project)
    }

    suspend fun updateProject(project: Project) {
        projectDao.update(project)
    }

    suspend fun deleteProject(project: Project) {
        projectDao.delete(project)
    }
}
