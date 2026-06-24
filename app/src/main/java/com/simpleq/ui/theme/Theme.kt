package com.simpleq.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Indigo900,
    onPrimary = SurfaceLight,
    secondary = Amber400,
    onSecondary = CharcoalDark,
    background = Cream,
    onBackground = CharcoalDark,
    surface = SurfaceLight,
    onSurface = CharcoalDark,
    surfaceVariant = Cream,
    onSurfaceVariant = CharcoalMid,
    outline = MutedGray
)

private val DarkColors = darkColorScheme(
    primary = Amber200,
    onPrimary = Indigo900,
    secondary = Amber400,
    onSecondary = CharcoalDark,
    background = BackgroundDark,
    onBackground = Cream,
    surface = SurfaceDark,
    onSurface = Cream,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = MutedGray,
    outline = CharcoalMid
)

@Composable
fun SimpleQTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
