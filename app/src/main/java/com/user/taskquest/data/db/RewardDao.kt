package com.user.taskquest.data.db

import androidx.room.*
import com.user.taskquest.data.models.Reward
import com.user.taskquest.data.models.RewardWeight
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {
    @Query("SELECT * FROM rewards ORDER BY weight ASC, id ASC")
    fun getAllRewards(): Flow<List<Reward>>

    @Query("SELECT * FROM rewards WHERE weight = :weight")
    suspend fun getRewardsByWeight(weight: RewardWeight): List<Reward>

    @Query("SELECT * FROM rewards WHERE id = :rewardId")
    suspend fun getRewardById(rewardId: Long): Reward?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reward: Reward): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rewards: List<Reward>)

    @Update
    suspend fun update(reward: Reward)

    @Delete
    suspend fun delete(reward: Reward)

    @Query("DELETE FROM rewards")
    suspend fun deleteAll()
}
