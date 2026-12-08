package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.data.AppThemePalette
import com.example.data.ThemeMode

@Immutable
data class NoorExtendedColors(
  val accentGold: Color,
  val heroStart: Color,
  val heroEnd: Color,
  val swatchPreview: Color,
)

val LocalNoorColors =
  staticCompositionLocalOf {
    NoorExtendedColors(
      accentGold = EmeraldSecondaryDark,
      heroStart = EmeraldPrimaryLight,
      heroEnd = Color(0xFF072B21),
      swatchPreview = EmeraldPrimaryLight,
    )
  }

fun palettePreviewColor(palette: AppThemePalette): Color {
  return when (palette) {
    AppThemePalette.ANDALUSIAN_EMERALD -> Color(0xFF0C4A3A)
    AppThemePalette.ROYAL_MIDNIGHT -> Color(0xFF16324F)
    AppThemePalette.DESERT_AMBER -> Color(0xFF8C4618)
    AppThemePalette.TURQUOISE_PEARL -> Color(0xFF0E5A66)
    AppThemePalette.DAMASCUS_PLUM -> Color(0xFF5A2342)
    AppThemePalette.DYNAMIC_SYSTEM -> Color(0xFF4A6B5D)
  }
}

@Composable
fun NoorWidgetTheme(
  palette: AppThemePalette = AppThemePalette.ANDALUSIAN_EMERALD,
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> systemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val context = LocalContext.current
  val colorScheme: ColorScheme =
    when (palette) {
      AppThemePalette.DYNAMIC_SYSTEM -> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
          emeraldScheme(isDark)
        }
      }
      AppThemePalette.ANDALUSIAN_EMERALD -> emeraldScheme(isDark)
      AppThemePalette.ROYAL_MIDNIGHT -> midnightScheme(isDark)
      AppThemePalette.DESERT_AMBER -> desertScheme(isDark)
      AppThemePalette.TURQUOISE_PEARL -> turquoiseScheme(isDark)
      AppThemePalette.DAMASCUS_PLUM -> plumScheme(isDark)
    }

  val extended =
    when (palette) {
      AppThemePalette.ANDALUSIAN_EMERALD ->
        NoorExtendedColors(
          accentGold = if (isDark) EmeraldSecondaryDark else EmeraldSecondaryLight,
          heroStart = Color(0xFF0C4A3A),
          heroEnd = Color(0xFF06261E),
          swatchPreview = Color(0xFF0C4A3A),
        )
      AppThemePalette.ROYAL_MIDNIGHT ->
        NoorExtendedColors(
          accentGold = if (isDark) MidnightSecondaryDark else MidnightSecondaryLight,
          heroStart = Color(0xFF16324F),
          heroEnd = Color(0xFF091422),
          swatchPreview = Color(0xFF16324F),
        )
      AppThemePalette.DESERT_AMBER ->
        NoorExtendedColors(
          accentGold = if (isDark) DesertSecondaryDark else DesertSecondaryLight,
          heroStart = Color(0xFF8C4618),
          heroEnd = Color(0xFF3E1E0B),
          swatchPreview = Color(0xFF8C4618),
        )
      AppThemePalette.TURQUOISE_PEARL ->
        NoorExtendedColors(
          accentGold = if (isDark) TurquoiseSecondaryDark else TurquoiseSecondaryLight,
          heroStart = Color(0xFF0E5A66),
          heroEnd = Color(0xFF062B32),
          swatchPreview = Color(0xFF0E5A66),
        )
      AppThemePalette.DAMASCUS_PLUM ->
        NoorExtendedColors(
          accentGold = if (isDark) PlumSecondaryDark else PlumSecondaryLight,
          heroStart = Color(0xFF5A2342),
          heroEnd = Color(0xFF280E1D),
          swatchPreview = Color(0xFF5A2342),
        )
      AppThemePalette.DYNAMIC_SYSTEM ->
        NoorExtendedColors(
          accentGold = colorScheme.tertiary,
          heroStart = colorScheme.primary,
          heroEnd = colorScheme.primaryContainer,
          swatchPreview = colorScheme.primary,
        )
    }

  CompositionLocalProvider(LocalNoorColors provides extended) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}

private fun emeraldScheme(isDark: Boolean): ColorScheme =
  if (isDark) {
    darkColorScheme(
      primary = EmeraldPrimaryDark,
      onPrimary = EmeraldOnPrimaryDark,
      primaryContainer = EmeraldPrimaryContainerDark,
      onPrimaryContainer = EmeraldOnPrimaryContainerDark,
      secondary = EmeraldSecondaryDark,
      onSecondary = Color(0xFF221A02),
      secondaryContainer = Color(0xFF3B3010),
      onSecondaryContainer = Color(0xFFF8E6A8),
      tertiary = EmeraldSecondaryDark,
      background = EmeraldBackgroundDark,
      onBackground = Color(0xFFF3EFE6),
      surface = EmeraldSurfaceDark,
      onSurface = Color(0xFFF3EFE6),
      surfaceVariant = EmeraldSurfaceVariantDark,
      onSurfaceVariant = Color(0xFFC1D6CE),
    )
  } else {
    lightColorScheme(
      primary = EmeraldPrimaryLight,
      onPrimary = EmeraldOnPrimaryLight,
      primaryContainer = EmeraldPrimaryContainerLight,
      onPrimaryContainer = EmeraldOnPrimaryContainerLight,
      secondary = EmeraldSecondaryLight,
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFF7E9C4),
      onSecondaryContainer = Color(0xFF3A2B04),
      tertiary = EmeraldSecondaryLight,
      background = EmeraldBackgroundLight,
      onBackground = Color(0xFF0E2920),
      surface = EmeraldSurfaceLight,
      onSurface = Color(0xFF0E2920),
      surfaceVariant = EmeraldSurfaceVariantLight,
      onSurfaceVariant = Color(0xFF476359),
    )
  }

private fun midnightScheme(isDark: Boolean): ColorScheme =
  if (isDark) {
    darkColorScheme(
      primary = MidnightPrimaryDark,
      onPrimary = Color(0xFF091B2E),
      primaryContainer = MidnightPrimaryContainerDark,
      onPrimaryContainer = Color(0xFFD9EBFC),
      secondary = MidnightSecondaryDark,
      onSecondary = Color(0xFF231903),
      secondaryContainer = Color(0xFF3A2D12),
      onSecondaryContainer = Color(0xFFF8E5B9),
      tertiary = MidnightSecondaryDark,
      background = MidnightBackgroundDark,
      onBackground = Color(0xFFEAF0F7),
      surface = MidnightSurfaceDark,
      onSurface = Color(0xFFEAF0F7),
      surfaceVariant = MidnightSurfaceVariantDark,
      onSurfaceVariant = Color(0xFFB4C6D8),
    )
  } else {
    lightColorScheme(
      primary = MidnightPrimaryLight,
      onPrimary = Color.White,
      primaryContainer = MidnightPrimaryContainerLight,
      onPrimaryContainer = Color(0xFF0E2238),
      secondary = MidnightSecondaryLight,
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFF6E7C3),
      onSecondaryContainer = Color(0xFF362404),
      tertiary = MidnightSecondaryLight,
      background = MidnightBackgroundLight,
      onBackground = Color(0xFF102438),
      surface = MidnightSurfaceLight,
      onSurface = Color(0xFF102438),
      surfaceVariant = MidnightSurfaceVariantLight,
      onSurfaceVariant = Color(0xFF4A6078),
    )
  }

private fun desertScheme(isDark: Boolean): ColorScheme =
  if (isDark) {
    darkColorScheme(
      primary = DesertPrimaryDark,
      onPrimary = Color(0xFF381A07),
      primaryContainer = DesertPrimaryContainerDark,
      onPrimaryContainer = Color(0xFFFCE2CB),
      secondary = DesertSecondaryDark,
      onSecondary = Color(0xFF2B1B03),
      secondaryContainer = Color(0xFF483114),
      onSecondaryContainer = Color(0xFFFAE2B6),
      tertiary = DesertSecondaryDark,
      background = DesertBackgroundDark,
      onBackground = Color(0xFFFAF1E5),
      surface = DesertSurfaceDark,
      onSurface = Color(0xFFFAF1E5),
      surfaceVariant = DesertSurfaceVariantDark,
      onSurfaceVariant = Color(0xFFD7BFA9),
    )
  } else {
    lightColorScheme(
      primary = DesertPrimaryLight,
      onPrimary = Color.White,
      primaryContainer = DesertPrimaryContainerLight,
      onPrimaryContainer = Color(0xFF3D1D08),
      secondary = DesertSecondaryLight,
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFF9E6C8),
      onSecondaryContainer = Color(0xFF3D2505),
      tertiary = DesertSecondaryLight,
      background = DesertBackgroundLight,
      onBackground = Color(0xFF3A1D0B),
      surface = DesertSurfaceLight,
      onSurface = Color(0xFF3A1D0B),
      surfaceVariant = DesertSurfaceVariantLight,
      onSurfaceVariant = Color(0xFF72503B),
    )
  }

private fun turquoiseScheme(isDark: Boolean): ColorScheme =
  if (isDark) {
    darkColorScheme(
      primary = TurquoisePrimaryDark,
      onPrimary = Color(0xFF04272D),
      primaryContainer = TurquoisePrimaryContainerDark,
      onPrimaryContainer = Color(0xFFCEF5FA),
      secondary = TurquoiseSecondaryDark,
      onSecondary = Color(0xFF35130B),
      secondaryContainer = Color(0xFF4C2319),
      onSecondaryContainer = Color(0xFFFCDCD2),
      tertiary = TurquoiseSecondaryDark,
      background = TurquoiseBackgroundDark,
      onBackground = Color(0xFFECF7F8),
      surface = TurquoiseSurfaceDark,
      onSurface = Color(0xFFECF7F8),
      surfaceVariant = TurquoiseSurfaceVariantDark,
      onSurfaceVariant = Color(0xFFACCFD4),
    )
  } else {
    lightColorScheme(
      primary = TurquoisePrimaryLight,
      onPrimary = Color.White,
      primaryContainer = TurquoisePrimaryContainerLight,
      onPrimaryContainer = Color(0xFF08323A),
      secondary = TurquoiseSecondaryLight,
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFF9E0D8),
      onSecondaryContainer = Color(0xFF461B10),
      tertiary = TurquoiseSecondaryLight,
      background = TurquoiseBackgroundLight,
      onBackground = Color(0xFF0A3942),
      surface = TurquoiseSurfaceLight,
      onSurface = Color(0xFF0A3942),
      surfaceVariant = TurquoiseSurfaceVariantLight,
      onSurfaceVariant = Color(0xFF456D74),
    )
  }

private fun plumScheme(isDark: Boolean): ColorScheme =
  if (isDark) {
    darkColorScheme(
      primary = PlumPrimaryDark,
      onPrimary = Color(0xFF381026),
      primaryContainer = PlumPrimaryContainerDark,
      onPrimaryContainer = Color(0xFFFBE1EE),
      secondary = PlumSecondaryDark,
      onSecondary = Color(0xFF331710),
      secondaryContainer = Color(0xFF4A271E),
      onSecondaryContainer = Color(0xFFFCE0D4),
      tertiary = PlumSecondaryDark,
      background = PlumBackgroundDark,
      onBackground = Color(0xFFFAF0F4),
      surface = PlumSurfaceDark,
      onSurface = Color(0xFFFAF0F4),
      surfaceVariant = PlumSurfaceVariantDark,
      onSurfaceVariant = Color(0xFFD8BAC8),
    )
  } else {
    lightColorScheme(
      primary = PlumPrimaryLight,
      onPrimary = Color.White,
      primaryContainer = PlumPrimaryContainerLight,
      onPrimaryContainer = Color(0xFF3A1228),
      secondary = PlumSecondaryLight,
      onSecondary = Color.White,
      secondaryContainer = Color(0xFFF7DFDB),
      onSecondaryContainer = Color(0xFF421914),
      tertiary = PlumSecondaryLight,
      background = PlumBackgroundLight,
      onBackground = Color(0xFF3B152A),
      surface = PlumSurfaceLight,
      onSurface = Color(0xFF3B152A),
      surfaceVariant = PlumSurfaceVariantLight,
      onSurfaceVariant = Color(0xFF734D5F),
    )
  }
