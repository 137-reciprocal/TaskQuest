package com.user.taskquest.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.user.taskquest.data.models.ProductivityMode
import com.user.taskquest.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val productivityMode: ProductivityMode = ProductivityMode.GTD,
    val isGamificationEnabled: Boolean = false,
    val isChallengeModeEnabled: Boolean = false,
    val isMindfulnessModeEnabled: Boolean = false,
    val isEatTheFrogEnabled: Boolean = false,
    val activeTheme: String = "DEFAULT",
    val googleAccountEmail: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.getProductivityMode(),
                settingsRepository.isGamificationEnabled(),
                settingsRepository.isChallengeModeEnabled(),
                settingsRepository.isMindfulnessModeEnabled(),
                settingsRepository.isEatTheFrogEnabled()
            ) { mode, gamification, challenge, mindfulness, frog ->
                SettingsUiState(
                    isLoading = false,
                    productivityMode = mode,
                    isGamificationEnabled = gamification,
                    isChallengeModeEnabled = challenge,
                    isMindfulnessModeEnabled = mindfulness,
                    isEatTheFrogEnabled = frog,
                    activeTheme = settingsRepository.getActiveTheme(),
                    googleAccountEmail = settingsRepository.getGoogleAccountEmail()
                )
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onProductivityModeChanged(mode: ProductivityMode) {
        viewModelScope.launch {
            settingsRepository.setProductivityMode(mode)
        }
    }

    fun onGamificationToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setGamificationEnabled(enabled)
        }
    }

    fun onChallengeModeToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setChallengeModeEnabled(enabled)
        }
    }

    fun onMindfulnessModeToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setMindfulnessModeEnabled(enabled)
        }
    }

    fun onEatTheFrogToggled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setEatTheFrogEnabled(enabled)
        }
    }

    fun onThemeSelected(themeName: String) {
        viewModelScope.launch {
            settingsRepository.setActiveTheme(themeName)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
