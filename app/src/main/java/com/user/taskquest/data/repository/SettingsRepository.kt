package com.user.taskquest.data.repository

import android.content.SharedPreferences
import com.user.taskquest.data.models.ProductivityMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val prefs: SharedPreferences
) {
    private val _productivityMode = MutableStateFlow(getProductivityModeSync())
    private val _gamificationEnabled = MutableStateFlow(isGamificationEnabledSync())
    private val _challengeModeEnabled = MutableStateFlow(isChallengeModeEnabledSync())
    private val _mindfulnessModeEnabled = MutableStateFlow(isMindfulnessModeEnabledSync())
    private val _eatTheFrogEnabled = MutableStateFlow(isEatTheFrogEnabledSync())

    fun getProductivityMode(): Flow<ProductivityMode> = _productivityMode.asStateFlow()

    suspend fun setProductivityMode(mode: ProductivityMode) {
        prefs.edit().putString("productivity_mode", mode.name).apply()
        _productivityMode.value = mode
    }

    private fun getProductivityModeSync(): ProductivityMode {
        val modeName = prefs.getString("productivity_mode", ProductivityMode.GTD.name)
        return try {
            ProductivityMode.valueOf(modeName ?: ProductivityMode.GTD.name)
        } catch (e: Exception) {
            ProductivityMode.GTD
        }
    }

    fun isGamificationEnabled(): Flow<Boolean> = _gamificationEnabled.asStateFlow()

    suspend fun setGamificationEnabled(isEnabled: Boolean) {
        prefs.edit().putBoolean("gamification_enabled", isEnabled).apply()
        _gamificationEnabled.value = isEnabled
    }

    private fun isGamificationEnabledSync(): Boolean {
        return prefs.getBoolean("gamification_enabled", false)
    }

    fun isChallengeModeEnabled(): Flow<Boolean> = _challengeModeEnabled.asStateFlow()

    suspend fun setChallengeModeEnabled(isEnabled: Boolean) {
        prefs.edit().putBoolean("challenge_mode_enabled", isEnabled).apply()
        _challengeModeEnabled.value = isEnabled
    }

    private fun isChallengeModeEnabledSync(): Boolean {
        return prefs.getBoolean("challenge_mode_enabled", false)
    }

    fun isMindfulnessModeEnabled(): Flow<Boolean> = _mindfulnessModeEnabled.asStateFlow()

    suspend fun setMindfulnessModeEnabled(isEnabled: Boolean) {
        prefs.edit().putBoolean("mindfulness_mode_enabled", isEnabled).apply()
        _mindfulnessModeEnabled.value = isEnabled
    }

    private fun isMindfulnessModeEnabledSync(): Boolean {
        return prefs.getBoolean("mindfulness_mode_enabled", false)
    }

    fun isEatTheFrogEnabled(): Flow<Boolean> = _eatTheFrogEnabled.asStateFlow()

    suspend fun setEatTheFrogEnabled(isEnabled: Boolean) {
        prefs.edit().putBoolean("eat_the_frog_enabled", isEnabled).apply()
        _eatTheFrogEnabled.value = isEnabled
    }

    private fun isEatTheFrogEnabledSync(): Boolean {
        return prefs.getBoolean("eat_the_frog_enabled", false)
    }

    fun getActiveTheme(): String {
        return prefs.getString("active_theme", "DEFAULT") ?: "DEFAULT"
    }

    suspend fun setActiveTheme(themeName: String) {
        prefs.edit().putString("active_theme", themeName).apply()
    }

    suspend fun hasCompletedOnboarding(): Boolean {
        return prefs.getBoolean("onboarding_complete", false)
    }

    suspend fun setOnboardingComplete() {
        prefs.edit().putBoolean("onboarding_complete", true).apply()
    }

    suspend fun shouldShowWeeklySummary(): Boolean {
        return prefs.getBoolean("weekly_summary_pending", false)
    }

    suspend fun setWeeklySummaryShown() {
        prefs.edit().putBoolean("weekly_summary_pending", false).apply()
    }

    suspend fun setWeeklySummaryPending(pending: Boolean) {
        prefs.edit().putBoolean("weekly_summary_pending", pending).apply()
    }

    fun getGoogleAccountEmail(): String? {
        return prefs.getString("google_account_email", null)
    }

    fun setGoogleAccountEmail(email: String?) {
        prefs.edit().putString("google_account_email", email).apply()
    }
}
