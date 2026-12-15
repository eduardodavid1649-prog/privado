package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SosDarkColorScheme = darkColorScheme(
    primary = RoyalPurplePrimary,
    onPrimary = RoyalPurpleOnPrimary,
    primaryContainer = RoyalPurpleContainer,
    onPrimaryContainer = RoyalPurpleOnContainer,
    secondary = RadarCyanSecondary,
    onSecondary = RadarCyanOnSecondary,
    secondaryContainer = RadarCyanContainer,
    onSecondaryContainer = RadarCyanOnContainer,
    tertiary = StarGoldTertiary,
    onTertiary = StarGoldOnTertiary,
    tertiaryContainer = StarGoldContainer,
    onTertiaryContainer = StarGoldOnContainer,
    background = NightAsphaltBg,
    onBackground = NightTextPrimary,
    surface = NightSlateSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightCardSurface,
    onSurfaceVariant = NightTextSecondary,
    surfaceContainerLow = NightSlateSurface,
    surfaceContainer = NightCardSurface,
    surfaceContainerHigh = NightCardElevated,
    outline = NightOutline,
    error = CrimsonAlert
)

private val SosLightColorScheme = lightColorScheme(
    primary = LightPurplePrimary,
    onPrimary = LightWorkshopSurface,
    primaryContainer = LightPurpleContainer,
    onPrimaryContainer = LightPurpleOnContainer,
    secondary = LightCyanSecondary,
    onSecondary = LightWorkshopSurface,
    secondaryContainer = LightCyanContainer,
    onSecondaryContainer = LightCyanOnContainer,
    tertiary = LightGoldTertiary,
    onTertiary = LightWorkshopSurface,
    tertiaryContainer = LightGoldContainer,
    onTertiaryContainer = LightGoldOnContainer,
    background = LightWorkshopBg,
    onBackground = LightTextPrimary,
    surface = LightWorkshopSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightWorkshopCard,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLow = LightWorkshopSurface,
    surfaceContainer = LightWorkshopCard,
    surfaceContainerHigh = LightWorkshopBg,
    outline = LightOutline,
    error = CrimsonAlert
)

val SosShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SosMecanicoTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SosDarkColorScheme else SosLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SosTypography,
        shapes = SosShapes,
        content = content
    )
}
