package com.user.taskquest.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.user.taskquest.data.models.Theme
import kotlinx.coroutines.flow.Flow

@Dao
interface ThemeDao {
    @Query("SELECT * FROM themes ORDER BY unlockLevel ASC")
    fun getAllThemes(): Flow<List<Theme>>

    @Query("SELECT * FROM themes WHERE id = :themeId")
    suspend fun getThemeById(themeId: String): Theme?

    @Query("SELECT * FROM themes WHERE isUnlocked = 1 ORDER BY unlockLevel ASC")
    fun getUnlockedThemes(): Flow<List<Theme>>

    @Query("UPDATE themes SET isUnlocked = 1 WHERE unlockLevel <= :userLevel AND isUnlocked = 0")
    suspend fun unlockThemesByLevel(userLevel: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTheme(theme: Theme)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(themes: List<Theme>)

    @Update
    suspend fun updateTheme(theme: Theme)

    @Query("DELETE FROM themes WHERE id = :themeId")
    suspend fun deleteTheme(themeId: String)
}
