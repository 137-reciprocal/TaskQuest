package com.user.taskquest.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Default Theme Colors
private val md_theme_light_primary = Color(0xFF6200EE)
private val md_theme_light_onPrimary = Color(0xFFFFFFFF)
private val md_theme_light_secondary = Color(0xFF03DAC6)
private val md_theme_light_onSecondary = Color(0xFF000000)
private val md_theme_light_background = Color(0xFFFFFFFF)
private val md_theme_light_onBackground = Color(0xFF000000)
private val md_theme_light_surface = Color(0xFFFFFFFF)
private val md_theme_light_onSurface = Color(0xFF000000)

private val md_theme_dark_primary = Color(0xFFBB86FC)
private val md_theme_dark_onPrimary = Color(0xFF000000)
private val md_theme_dark_secondary = Color(0xFF03DAC6)
private val md_theme_dark_onSecondary = Color(0xFF000000)
private val md_theme_dark_background = Color(0xFF121212)
private val md_theme_dark_onBackground = Color(0xFFFFFFFF)
private val md_theme_dark_surface = Color(0xFF121212)
private val md_theme_dark_onSurface = Color(0xFFFFFFFF)

val LightColors = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface
)

val DarkColors = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface
)

// Hogwarts Theme
val HogwartsLightColors = lightColorScheme(
    primary = Color(0xFF740001),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFD3A625),
    onSecondary = Color(0xFF000000),
    background = Color(0xFFFFF8E1),
    onBackground = Color(0xFF000000)
)

val HogwartsDarkColors = darkColorScheme(
    primary = Color(0xFF740001),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFD3A625),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF1A1A1A),
    onBackground = Color(0xFFFFFFFF)
)

// Cyberpunk Theme
val CyberpunkLightColors = lightColorScheme(
    primary = Color(0xFFF000B8),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF00F0FF),
    onSecondary = Color(0xFF000000),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000)
)

val CyberpunkDarkColors = darkColorScheme(
    primary = Color(0xFFF000B8),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF00F0FF),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF0D0221),
    onBackground = Color(0xFFFFFFFF)
)

// Iron Man Theme
val IronManColors = lightColorScheme(
    primary = Color(0xFFAA0000),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFFFD700),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF1A1A1A),
    onBackground = Color(0xFFFFFFFF)
)

// D&D Sheet Theme
val DndLightColors = lightColorScheme(
    primary = Color(0xFF8B4513),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFD4AF37),
    onSecondary = Color(0xFF000000),
    background = Color(0xFFF5E8C7),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFF5E8C7),
    onSurface = Color(0xFF000000)
)

val DndDarkColors = darkColorScheme(
    primary = Color(0xFF8B4513),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFD4AF37),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF2C1810),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF2C1810),
    onSurface = Color(0xFFFFFFFF)
)
