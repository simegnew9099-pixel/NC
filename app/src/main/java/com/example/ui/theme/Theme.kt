package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage

private val CovenantLightColorScheme =
  lightColorScheme(
    primary = CharcoalPrimaryLight,
    onPrimary = OnCharcoalPrimaryLight,
    primaryContainer = CharcoalContainerLight,
    onPrimaryContainer = OnCharcoalContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = OnSlateSecondaryLight,
    secondaryContainer = SlateContainerLight,
    onSecondaryContainer = OnSlateContainerLight,
    tertiary = StoneTertiaryLight,
    onTertiary = OnStoneTertiaryLight,
    tertiaryContainer = StoneContainerLight,
    onTertiaryContainer = OnStoneContainerLight,
    background = GrayBackgroundLight,
    onBackground = CharcoalTextLight,
    surface = GraySurfaceLight,
    onSurface = CharcoalTextLight,
    surfaceVariant = GraySurfaceContainerLight,
    onSurfaceVariant = SlateMutedTextLight,
    surfaceContainerLowest = GraySurfaceLight,
    surfaceContainerLow = GraySurfaceLight,
    surfaceContainer = GraySurfaceContainerLight,
    surfaceContainerHigh = GraySurfaceContainerHighLight,
    outline = GrayOutlineLight,
    outlineVariant = GrayOutlineVariantLight,
    error = MutedAlertRed,
    errorContainer = MutedAlertContainerLight,
    onErrorContainer = OnMutedAlertContainerLight,
  )

private val CovenantDarkColorScheme =
  darkColorScheme(
    primary = CharcoalPrimaryDark,
    onPrimary = OnCharcoalPrimaryDark,
    primaryContainer = CharcoalContainerDark,
    onPrimaryContainer = OnCharcoalContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = OnSlateSecondaryDark,
    secondaryContainer = SlateContainerDark,
    onSecondaryContainer = OnSlateContainerDark,
    tertiary = StoneTertiaryDark,
    onTertiary = OnStoneTertiaryDark,
    tertiaryContainer = StoneContainerDark,
    onTertiaryContainer = OnStoneContainerDark,
    background = GrayBackgroundDark,
    onBackground = CharcoalTextDark,
    surface = GraySurfaceDark,
    onSurface = CharcoalTextDark,
    surfaceVariant = GraySurfaceContainerDark,
    onSurfaceVariant = SlateMutedTextDark,
    surfaceContainerLowest = GraySurfaceDark,
    surfaceContainerLow = GraySurfaceDark,
    surfaceContainer = GraySurfaceContainerDark,
    surfaceContainerHigh = GraySurfaceContainerHighDark,
    outline = GrayOutlineDark,
    outlineVariant = GrayOutlineVariantDark,
    error = MutedAlertRedDark,
    errorContainer = MutedAlertContainerDark,
    onErrorContainer = OnMutedAlertContainerDark,
  )

val CovenantShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun NewCovenantTheme(
  language: AppLanguage = AppLanguage.EN,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) CovenantDarkColorScheme else CovenantLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = covenantTypography(language),
    shapes = CovenantShapes,
    content = content,
  )
}
