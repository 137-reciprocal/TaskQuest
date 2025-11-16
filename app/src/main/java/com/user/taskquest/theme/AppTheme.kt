package com.user.taskquest.theme

import androidx.compose.material3.ColorScheme

data class AppThemeData(
    val name: String,
    val lightColors: ColorScheme,
    val darkColors: ColorScheme,
    val unlockedAtLevel: Int,
    val isSkin: Boolean = false
)

object AppThemes {
    val DEFAULT = AppThemeData("Default", LightColors, DarkColors, 0)
    val HOGWARTS = AppThemeData("Hogwarts", HogwartsLightColors, HogwartsDarkColors, 5)
    val CYBERPUNK = AppThemeData("Cyberpunk", CyberpunkLightColors, CyberpunkDarkColors, 10)
    val IRON_MAN = AppThemeData("Stark Tech", IronManColors, IronManColors, 15)
    val DND_SHEET = AppThemeData("D&D Sheet", DndLightColors, DndDarkColors, 20, isSkin = true)

    fun getAllThemes() = listOf(DEFAULT, HOGWARTS, CYBERPUNK, IRON_MAN, DND_SHEET)

    fun getThemeByName(name: String): AppThemeData {
        return getAllThemes().find { it.name == name } ?: DEFAULT
    }
}
