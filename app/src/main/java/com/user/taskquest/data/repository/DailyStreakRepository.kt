package com.user.taskquest.data.repository

import android.content.SharedPreferences
import com.user.taskquest.data.db.UserProfileStatsDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyStreakRepository @Inject constructor(
    private val prefs: SharedPreferences,
    private val userProfileStatsDao: UserProfileStatsDao
) {
    private val _currentStreak = MutableStateFlow(getCurrentStreakSync())
    val currentStreak: StateFlow<Int> = _currentStreak.asStateFlow()

    private val _streakShields = MutableStateFlow(0)
    val streakShields: StateFlow<Int> = _streakShields.asStateFlow()

    private fun getCurrentStreakSync(): Int {
        return prefs.getInt("current_streak", 0)
    }

    suspend fun updateStreak() {
        val today = LocalDate.now().toEpochDay()
        val lastCompletionDate = prefs.getLong("last_completion_date", 0)
        val protectedUntil = prefs.getLong("streak_protected_until", 0)

        // If already completed today, do nothing
        if (today == lastCompletionDate) {
            return
        }

        val currentStreak = _currentStreak.value
        val profile = userProfileStatsDao.getProfileStatsSync()
        val shields = profile?.streakShields ?: 0

        val newStreak = when {
            // Consecutive day
            today - lastCompletionDate == 1L || today <= protectedUntil -> {
                currentStreak + 1
            }
            // Missed a day but have shield
            shields > 0 -> {
                // Use a shield
                val updatedProfile = profile?.copy(streakShields = shields - 1)
                if (updatedProfile != null) {
                    userProfileStatsDao.update(updatedProfile)
                }
                _streakShields.value = shields - 1
                currentStreak // Maintain streak
            }
            // Streak broken
            else -> {
                1 // Start new streak
            }
        }

        prefs.edit()
            .putInt("current_streak", newStreak)
            .putLong("last_completion_date", today)
            .apply()

        _currentStreak.value = newStreak
    }

    suspend fun logRestDay() {
        val today = LocalDate.now().toEpochDay()
        prefs.edit()
            .putLong("streak_protected_until", today + 1)
            .apply()
    }

    suspend fun addStreakShield(count: Int = 1) {
        val profile = userProfileStatsDao.getProfileStatsSync()
        if (profile != null) {
            val newShields = profile.streakShields + count
            userProfileStatsDao.update(profile.copy(streakShields = newShields))
            _streakShields.value = newShields
        }
    }
}
