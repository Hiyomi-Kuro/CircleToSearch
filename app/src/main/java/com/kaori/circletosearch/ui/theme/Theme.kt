/*
 * Copyright (C) 2025 Kaori
 */

package com.kaori.circletosearch.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SelectionAccentDark,
    onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF00513E),
    onPrimaryContainer = Color(0xFFA7F2D6),
    secondary = Color(0xFFB2CCC1),
    onSecondary = Color(0xFF1D352C),
    secondaryContainer = Color(0xFF344D42),
    onSecondaryContainer = Color(0xFFCEE9DC),
    tertiary = Color(0xFFA9CBD9),
    onTertiary = Color(0xFF12343F),
    tertiaryContainer = Color(0xFF2B4B56),
    onTertiaryContainer = Color(0xFFC5E8F5),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF101411),
    onBackground = Color(0xFFE0E4DF),
    surface = Color(0xFF101411),
    onSurface = Color(0xFFE0E4DF),
    surfaceVariant = Color(0xFF414943),
    onSurfaceVariant = Color(0xFFC1C9C1),
    outline = Color(0xFF8B938C),
    outlineVariant = Color(0xFF414943),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE0E4DF),
    inverseOnSurface = Color(0xFF2D312D),
    inversePrimary = SelectionAccent,
    surfaceDim = Color(0xFF101411),
    surfaceBright = Color(0xFF363A36),
    surfaceContainerLowest = Color(0xFF0B0F0C),
    surfaceContainerLow = Color(0xFF181C18),
    surfaceContainer = Color(0xFF1C201C),
    surfaceContainerHigh = Color(0xFF262A26),
    surfaceContainerHighest = Color(0xFF313631)
)

private val LightColorScheme = lightColorScheme(
    primary = SelectionAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA7F2D6),
    onPrimaryContainer = Color(0xFF002117),
    secondary = Color(0xFF4B6358),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCEE9DC),
    onSecondaryContainer = Color(0xFF082017),
    tertiary = Color(0xFF45636D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC5E8F5),
    onTertiaryContainer = Color(0xFF001F28),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF9FBF7),
    onBackground = Color(0xFF191D19),
    surface = Color(0xFFF9FBF7),
    onSurface = Color(0xFF191D19),
    surfaceVariant = Color(0xFFDDE5DD),
    onSurfaceVariant = Color(0xFF414943),
    outline = Color(0xFF717971),
    outlineVariant = Color(0xFFC1C9C1),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2D312D),
    inverseOnSurface = Color(0xFFEFF2ED),
    inversePrimary = SelectionAccentDark,
    surfaceDim = Color(0xFFD9DDD8),
    surfaceBright = Color(0xFFF9FBF7),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3F6F1),
    surfaceContainer = Color(0xFFEDF1EC),
    surfaceContainerHigh = Color(0xFFE7EBE6),
    surfaceContainerHighest = Color(0xFFE1E5E0)
)

private val CircleToSearchShapes = Shapes(
    extraSmall = RoundedCornerShape(8),
    small = RoundedCornerShape(12),
    medium = RoundedCornerShape(16),
    large = RoundedCornerShape(24),
    extraLarge = RoundedCornerShape(28)
)

@Composable
fun CircleToSearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    transparentSystemBars: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val systemBarColor = if (transparentSystemBars) {
                android.graphics.Color.TRANSPARENT
            } else {
                colorScheme.surface.toArgb()
            }
            window.statusBarColor = systemBarColor
            window.navigationBarColor = systemBarColor
            val useDarkIcons = if (transparentSystemBars) {
                !darkTheme
            } else {
                colorScheme.surface.luminance() > 0.5f
            }
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = useDarkIcons
                isAppearanceLightNavigationBars = useDarkIcons
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = CircleToSearchShapes,
        content = content
    )
}
