package com.user.taskquest.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun TaskQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeData: AppThemeData = AppThemes.DEFAULT,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        themeData.darkColors
    } else {
        themeData.lightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
