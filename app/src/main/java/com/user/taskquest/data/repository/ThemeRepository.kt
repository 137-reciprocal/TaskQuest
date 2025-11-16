package com.user.taskquest.data.repository

import com.user.taskquest.data.db.ThemeDao
import com.user.taskquest.data.models.Theme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeRepository @Inject constructor(
    private val themeDao: ThemeDao
) {
    val allThemes: Flow<List<Theme>> = themeDao.getAllThemes()
    val unlockedThemes: Flow<List<Theme>> = themeDao.getUnlockedThemes()

    suspend fun getThemeById(themeId: String): Theme? = withContext(Dispatchers.IO) {
        themeDao.getThemeById(themeId)
    }

    suspend fun unlockThemesByLevel(userLevel: Int) = withContext(Dispatchers.IO) {
        themeDao.unlockThemesByLevel(userLevel)
    }

    suspend fun insertTheme(theme: Theme) = withContext(Dispatchers.IO) {
        themeDao.insertTheme(theme)
    }

    suspend fun updateTheme(theme: Theme) = withContext(Dispatchers.IO) {
        themeDao.updateTheme(theme)
    }

    suspend fun deleteTheme(themeId: String) = withContext(Dispatchers.IO) {
        themeDao.deleteTheme(themeId)
    }
}
