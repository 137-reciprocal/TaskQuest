package com.user.taskquest.data.repository

import com.user.taskquest.data.db.RewardDao
import com.user.taskquest.data.models.Reward
import com.user.taskquest.data.models.RewardWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RewardsRepository @Inject constructor(
    private val rewardDao: RewardDao
) {

    fun getAllRewards(): Flow<List<Reward>> = rewardDao.getAllRewards()

    suspend fun getRewardsByWeight(weight: RewardWeight): List<Reward> = withContext(Dispatchers.IO) {
        rewardDao.getRewardsByWeight(weight)
    }

    suspend fun createNewReward(
        name: String,
        description: String,
        weight: RewardWeight
    ) = withContext(Dispatchers.IO) {
        val reward = Reward(
            name = name,
            description = description,
            weight = weight,
            isCustom = true
        )
        rewardDao.insert(reward)
    }

    suspend fun deleteReward(reward: Reward) = withContext(Dispatchers.IO) {
        if (reward.isCustom) {
            rewardDao.delete(reward)
        }
    }
}
