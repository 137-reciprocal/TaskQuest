package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.UserStatValue
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStatValueDao {
    @Query("SELECT * FROM user_stat_values")
    fun getStatValues(): Flow<List<UserStatValue>>

    @Query("SELECT * FROM user_stat_values WHERE statDefinitionId = :statId")
    suspend fun getStatValueByStatId(statId: Long): UserStatValue?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(userStatValue: UserStatValue)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(userStatValues: List<UserStatValue>)

    @Update
    suspend fun update(userStatValue: UserStatValue)

    @Delete
    suspend fun delete(userStatValue: UserStatValue)

    @Query("DELETE FROM user_stat_values")
    suspend fun deleteAll()
}
