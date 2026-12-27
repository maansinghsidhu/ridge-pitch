package com.northfield.ridgepitch.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = CopperPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CopperContainerLight,
    onPrimaryContainer = CopperOnContainerLight,
    secondary = PineSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = PineContainerLight,
    onSecondaryContainer = PineOnContainerLight,
    tertiary = SlateBlueTertiaryLight,
    onTertiary = Color.White,
    tertiaryContainer = SlateBlueContainerLight,
    onTertiaryContainer = SlateBlueOnContainerLight,
    background = LimestoneSurfaceLight,
    onBackground = SlateInkLight,
    surface = LimestoneSurfaceLight,
    onSurface = SlateInkLight,
    surfaceVariant = LimestoneSurfaceVariantLight,
    onSurfaceVariant = SlateMutedLight,
    surfaceContainerHigh = LimestoneCardLight,
    outline = SlateOutlineLight,
    error = AlertRedLight,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = CopperPrimaryDark,
    onPrimary = Color(0xFF2B0802),
    primaryContainer = CopperContainerDark,
    onPrimaryContainer = CopperOnContainerDark,
    secondary = PineSecondaryDark,
    onSecondary = Color(0xFF062617),
    secondaryContainer = PineContainerDark,
    onSecondaryContainer = PineOnContainerDark,
    tertiary = SlateBlueTertiaryDark,
    onTertiary = Color(0xFF0A2030),
    tertiaryContainer = SlateBlueContainerDark,
    onTertiaryContainer = SlateBlueOnContainerDark,
    background = SlateSurfaceDark,
    onBackground = LimestoneInkDark,
    surface = SlateSurfaceDark,
    onSurface = LimestoneInkDark,
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = SlateMutedDark,
    surfaceContainerHigh = SlateCardDark,
    outline = SlateOutlineDark,
    error = AlertRedDark,
    onError = Color(0xFF3A0805),
)

@Composable
fun RidgePitchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RidgePitchTypography,
        content = content,
    )
}
