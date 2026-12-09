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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.graphics.ColorUtils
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

fun palettePreviewColor(
  palette: AppThemePalette,
  customPrimaryArgb: Long = 0xFF155E63L,
): Color {
  return when (palette) {
    AppThemePalette.ANDALUSIAN_EMERALD -> Color(0xFF0C4A3A)
    AppThemePalette.ROYAL_MIDNIGHT -> Color(0xFF16324F)
    AppThemePalette.DESERT_AMBER -> Color(0xFF8C4618)
    AppThemePalette.TURQUOISE_PEARL -> Color(0xFF0E5A66)
    AppThemePalette.DAMASCUS_PLUM -> Color(0xFF5A2342)
    AppThemePalette.DYNAMIC_SYSTEM -> Color(0xFF4A6B5D)
    AppThemePalette.CUSTOM_COLORS -> Color(customPrimaryArgb)
  }
}

@Composable
fun NoorWidgetTheme(
  palette: AppThemePalette = AppThemePalette.ANDALUSIAN_EMERALD,
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  customPrimaryArgb: Long = 0xFF155E63L,
  customAccentArgb: Long = 0xFFD4AF37L,
  appFontScale: Float = 1.0f,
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
  val customPrimary = Color(customPrimaryArgb)
  val customAccent = Color(customAccentArgb)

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
      AppThemePalette.CUSTOM_COLORS -> customColorScheme(customPrimary, customAccent, isDark)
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
      AppThemePalette.CUSTOM_COLORS -> {
        val heroStart = Color(ColorUtils.blendARGB(customPrimary.toArgb(), 0xFF000000.toInt(), 0.14f))
        val heroEnd = Color(ColorUtils.blendARGB(customPrimary.toArgb(), 0xFF000000.toInt(), 0.56f))
        NoorExtendedColors(
          accentGold = customAccent,
          heroStart = heroStart,
          heroEnd = heroEnd,
          swatchPreview = customPrimary,
        )
      }
    }

  val baseDensity = LocalDensity.current
  val scaledDensity =
    Density(
      density = baseDensity.density,
      fontScale = (baseDensity.fontScale * appFontScale.coerceIn(0.88f, 1.2f)),
    )

  CompositionLocalProvider(
    LocalNoorColors provides extended,
    LocalDensity provides scaledDensity,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}

private fun blend(a: Color, b: Color, ratio: Float): Color =
  Color(ColorUtils.blendARGB(a.toArgb(), b.toArgb(), ratio))

private fun contrastingText(bg: Color): Color =
  if (ColorUtils.calculateLuminance(bg.toArgb()) > 0.42) Color(0xFF101815) else Color.White

private fun customColorScheme(primary: Color, accent: Color, isDark: Boolean): ColorScheme {
  return if (isDark) {
    val lightPrimary = blend(primary, Color.White, 0.42f)
    val container = blend(primary, Color.Black, 0.35f)
    val bg = blend(primary, Color(0xFF090D0C), 0.86f)
    val surface = blend(primary, Color(0xFF111716), 0.80f)
    val surfaceVar = blend(primary, Color(0xFF1B2422), 0.72f)
    val lightAccent = blend(accent, Color.White, 0.25f)
    darkColorScheme(
      primary = lightPrimary,
      onPrimary = contrastingText(lightPrimary),
      primaryContainer = container,
      onPrimaryContainer = Color(0xFFF3F6F4),
      secondary = lightAccent,
      onSecondary = contrastingText(lightAccent),
      secondaryContainer = blend(accent, Color.Black, 0.55f),
      onSecondaryContainer = Color(0xFFFAF6EE),
      tertiary = lightAccent,
      background = bg,
      onBackground = Color(0xFFF3F4F2),
      surface = surface,
      onSurface = Color(0xFFF3F4F2),
      surfaceVariant = surfaceVar,
      onSurfaceVariant = Color(0xFFC5D0CC),
    )
  } else {
    val deepPrimary =
      if (ColorUtils.calculateLuminance(primary.toArgb()) > 0.45) blend(primary, Color.Black, 0.35f)
      else primary
    val container = blend(deepPrimary, Color.White, 0.80f)
    val bg = blend(deepPrimary, Color(0xFFFAF8F5), 0.94f)
    val surface = blend(deepPrimary, Color(0xFFF5F2EC), 0.91f)
    val surfaceVar = blend(deepPrimary, Color(0xFFE7E2D8), 0.85f)
    lightColorScheme(
      primary = deepPrimary,
      onPrimary = contrastingText(deepPrimary),
      primaryContainer = container,
      onPrimaryContainer = Color(0xFF111B18),
      secondary = accent,
      onSecondary = contrastingText(accent),
      secondaryContainer = blend(accent, Color.White, 0.78f),
      onSecondaryContainer = Color(0xFF281E09),
      tertiary = accent,
      background = bg,
      onBackground = Color(0xFF151E1B),
      surface = surface,
      onSurface = Color(0xFF151E1B),
      surfaceVariant = surfaceVar,
      onSurfaceVariant = Color(0xFF4F5D58),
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
