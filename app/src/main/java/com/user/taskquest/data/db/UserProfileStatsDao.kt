package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.UserProfileStats
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileStatsDao {
    @Query("SELECT * FROM user_profile_stats WHERE id = 1")
    fun getProfileStats(): Flow<UserProfileStats>

    @Query("SELECT * FROM user_profile_stats WHERE id = 1")
    suspend fun getProfileStatsSync(): UserProfileStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profileStats: UserProfileStats)

    @Update
    suspend fun update(profileStats: UserProfileStats)

    @Query("DELETE FROM user_profile_stats")
    suspend fun deleteAll()
}
