package com.example.widgets

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.example.data.AppThemePalette
import com.example.data.ThemeMode
import com.example.data.UserPreferencesState

data class WidgetPaletteColors(
  val background: Color,
  val secondarySurface: Color,
  val onSurface: Color,
  val accent: Color,
  val mutedText: Color,
  val highlightContainer: Color,
  val onHighlight: Color,
  val backgroundArgb: Int,
  val textArgb: Int,
  val accentArgb: Int,
  val mutedArgb: Int,
)

object WidgetThemeColors {

  fun resolve(prefs: UserPreferencesState, systemIsDark: Boolean): WidgetPaletteColors {
    return resolve(
      palette = prefs.palette,
      themeMode = prefs.themeMode,
      systemIsDark = systemIsDark,
      customPrimaryArgb = prefs.customPrimaryArgb,
      customAccentArgb = prefs.customAccentArgb,
      useCustomWidgetColors = prefs.useCustomWidgetColors,
      customWidgetBgArgb = prefs.customWidgetBgArgb,
      customWidgetTextArgb = prefs.customWidgetTextArgb,
    )
  }

  fun resolve(
    palette: AppThemePalette,
    themeMode: ThemeMode,
    systemIsDark: Boolean,
    customPrimaryArgb: Long = 0xFF155E63L,
    customAccentArgb: Long = 0xFFD4AF37L,
    useCustomWidgetColors: Boolean = false,
    customWidgetBgArgb: Long = 0xFF0A2E24L,
    customWidgetTextArgb: Long = 0xFFFBF8F1L,
  ): WidgetPaletteColors {
    if (useCustomWidgetColors) {
      val bgInt = customWidgetBgArgb.toInt()
      val textInt = customWidgetTextArgb.toInt()
      val accentInt = customAccentArgb.toInt()
      val bgLuminance = ColorUtils.calculateLuminance(bgInt)
      val secondaryInt =
        if (bgLuminance < 0.4) ColorUtils.blendARGB(bgInt, 0xFFFFFFFF.toInt(), 0.14f)
        else ColorUtils.blendARGB(bgInt, 0xFF000000.toInt(), 0.08f)
      val mutedInt = ColorUtils.blendARGB(textInt, bgInt, 0.35f)
      val highlightInt = accentInt
      val onHighlightInt =
        if (ColorUtils.calculateLuminance(highlightInt) > 0.45) 0xFF121816.toInt() else 0xFFFFFFFF.toInt()
      return WidgetPaletteColors(
        background = Color(bgInt),
        secondarySurface = Color(secondaryInt),
        onSurface = Color(textInt),
        accent = Color(accentInt),
        mutedText = Color(mutedInt),
        highlightContainer = Color(highlightInt),
        onHighlight = Color(onHighlightInt),
        backgroundArgb = bgInt,
        textArgb = textInt,
        accentArgb = accentInt,
        mutedArgb = mutedInt,
      )
    }

    val useDark =
      when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemIsDark
      }

    return when (palette) {
      AppThemePalette.CUSTOM_COLORS -> {
        val primaryInt = customPrimaryArgb.toInt()
        val accentInt = customAccentArgb.toInt()
        if (useDark) {
          val bgInt = ColorUtils.blendARGB(primaryInt, 0xFF050807.toInt(), 0.72f)
          val secondaryInt = ColorUtils.blendARGB(primaryInt, 0xFF0F1614.toInt(), 0.45f)
          val textInt = 0xFFF7F5EF.toInt()
          val mutedInt = ColorUtils.blendARGB(textInt, bgInt, 0.32f)
          val onHighlightInt =
            if (ColorUtils.calculateLuminance(accentInt) > 0.45) bgInt else 0xFFFFFFFF.toInt()
          WidgetPaletteColors(
            background = Color(bgInt),
            secondarySurface = Color(secondaryInt),
            onSurface = Color(textInt),
            accent = Color(accentInt),
            mutedText = Color(mutedInt),
            highlightContainer = Color(accentInt),
            onHighlight = Color(onHighlightInt),
            backgroundArgb = bgInt,
            textArgb = textInt,
            accentArgb = accentInt,
            mutedArgb = mutedInt,
          )
        } else {
          val bgInt = ColorUtils.blendARGB(primaryInt, 0xFFFAF8F3.toInt(), 0.90f)
          val secondaryInt = ColorUtils.blendARGB(primaryInt, 0xFFEEE9DF.toInt(), 0.76f)
          val textInt = ColorUtils.blendARGB(primaryInt, 0xFF0B1411.toInt(), 0.45f)
          val mutedInt = ColorUtils.blendARGB(textInt, bgInt, 0.38f)
          val onHighlightInt =
            if (ColorUtils.calculateLuminance(primaryInt) > 0.45) 0xFF101816.toInt() else 0xFFFFFFFF.toInt()
          WidgetPaletteColors(
            background = Color(bgInt),
            secondarySurface = Color(secondaryInt),
            onSurface = Color(textInt),
            accent = Color(accentInt),
            mutedText = Color(mutedInt),
            highlightContainer = Color(primaryInt),
            onHighlight = Color(onHighlightInt),
            backgroundArgb = bgInt,
            textArgb = textInt,
            accentArgb = accentInt,
            mutedArgb = mutedInt,
          )
        }
      }

      AppThemePalette.ANDALUSIAN_EMERALD, AppThemePalette.DYNAMIC_SYSTEM -> {
        if (useDark) {
          WidgetPaletteColors(
            background = Color(0xFF0A2E24),
            secondarySurface = Color(0xFF134436),
            onSurface = Color(0xFFFBF8F1),
            accent = Color(0xFFE3C15A),
            mutedText = Color(0xFFB7CFC6),
            highlightContainer = Color(0xFFD4AF37),
            onHighlight = Color(0xFF0A2E24),
            backgroundArgb = 0xFF0A2E24.toInt(),
            textArgb = 0xFFFBF8F1.toInt(),
            accentArgb = 0xFFE3C15A.toInt(),
            mutedArgb = 0xFFB7CFC6.toInt(),
          )
        } else {
          WidgetPaletteColors(
            background = Color(0xFFFBF8F1),
            secondarySurface = Color(0xFFEAE3D2),
            onSurface = Color(0xFF0C3B2E),
            accent = Color(0xFFB88A1E),
            mutedText = Color(0xFF4A6B60),
            highlightContainer = Color(0xFF0C3B2E),
            onHighlight = Color(0xFFFBF8F1),
            backgroundArgb = 0xFFFBF8F1.toInt(),
            textArgb = 0xFF0C3B2E.toInt(),
            accentArgb = 0xFFB88A1E.toInt(),
            mutedArgb = 0xFF4A6B60.toInt(),
          )
        }
      }

      AppThemePalette.ROYAL_MIDNIGHT -> {
        if (useDark) {
          WidgetPaletteColors(
            background = Color(0xFF0D1B2A),
            secondarySurface = Color(0xFF1B2E44),
            onSurface = Color(0xFFF0F4F8),
            accent = Color(0xFFE6BE6A),
            mutedText = Color(0xFFAEBFD1),
            highlightContainer = Color(0xFFE6BE6A),
            onHighlight = Color(0xFF0D1B2A),
            backgroundArgb = 0xFF0D1B2A.toInt(),
            textArgb = 0xFFF0F4F8.toInt(),
            accentArgb = 0xFFE6BE6A.toInt(),
            mutedArgb = 0xFFAEBFD1.toInt(),
          )
        } else {
          WidgetPaletteColors(
            background = Color(0xFFF2F6FA),
            secondarySurface = Color(0xFFDCE6F2),
            onSurface = Color(0xFF102A43),
            accent = Color(0xFF9C6F19),
            mutedText = Color(0xFF486581),
            highlightContainer = Color(0xFF102A43),
            onHighlight = Color(0xFFF2F6FA),
            backgroundArgb = 0xFFF2F6FA.toInt(),
            textArgb = 0xFF102A43.toInt(),
            accentArgb = 0xFF9C6F19.toInt(),
            mutedArgb = 0xFF486581.toInt(),
          )
        }
      }

      AppThemePalette.DESERT_AMBER -> {
        if (useDark) {
          WidgetPaletteColors(
            background = Color(0xFF2B1C12),
            secondarySurface = Color(0xFF3E291B),
            onSurface = Color(0xFFFAF3E8),
            accent = Color(0xFFE5A94C),
            mutedText = Color(0xFFD3BCA5),
            highlightContainer = Color(0xFFE5A94C),
            onHighlight = Color(0xFF2B1C12),
            backgroundArgb = 0xFF2B1C12.toInt(),
            textArgb = 0xFFFAF3E8.toInt(),
            accentArgb = 0xFFE5A94C.toInt(),
            mutedArgb = 0xFFD3BCA5.toInt(),
          )
        } else {
          WidgetPaletteColors(
            background = Color(0xFFFAF3E8),
            secondarySurface = Color(0xFFEDE0CC),
            onSurface = Color(0xFF4A2511),
            accent = Color(0xFFA85C22),
            mutedText = Color(0xFF7B563E),
            highlightContainer = Color(0xFF8C4618),
            onHighlight = Color(0xFFFAF3E8),
            backgroundArgb = 0xFFFAF3E8.toInt(),
            textArgb = 0xFF4A2511.toInt(),
            accentArgb = 0xFFA85C22.toInt(),
            mutedArgb = 0xFF7B563E.toInt(),
          )
        }
      }

      AppThemePalette.TURQUOISE_PEARL -> {
        if (useDark) {
          WidgetPaletteColors(
            background = Color(0xFF0A323A),
            secondarySurface = Color(0xFF144954),
            onSurface = Color(0xFFF2F9FA),
            accent = Color(0xFF56CFE1),
            mutedText = Color(0xFFA8CDD4),
            highlightContainer = Color(0xFF56CFE1),
            onHighlight = Color(0xFF0A323A),
            backgroundArgb = 0xFF0A323A.toInt(),
            textArgb = 0xFFF2F9FA.toInt(),
            accentArgb = 0xFF56CFE1.toInt(),
            mutedArgb = 0xFFA8CDD4.toInt(),
          )
        } else {
          WidgetPaletteColors(
            background = Color(0xFFF3FAFA),
            secondarySurface = Color(0xFFDCEFF1),
            onSurface = Color(0xFF0E4D58),
            accent = Color(0xFFC86D51),
            mutedText = Color(0xFF44747C),
            highlightContainer = Color(0xFF0E4D58),
            onHighlight = Color(0xFFF3FAFA),
            backgroundArgb = 0xFFF3FAFA.toInt(),
            textArgb = 0xFF0E4D58.toInt(),
            accentArgb = 0xFFC86D51.toInt(),
            mutedArgb = 0xFF44747C.toInt(),
          )
        }
      }

      AppThemePalette.DAMASCUS_PLUM -> {
        if (useDark) {
          WidgetPaletteColors(
            background = Color(0xFF2D1424),
            secondarySurface = Color(0xFF442036),
            onSurface = Color(0xFFFCF6F8),
            accent = Color(0xFFE3A88B),
            mutedText = Color(0xFFD4B5C2),
            highlightContainer = Color(0xFFE3A88B),
            onHighlight = Color(0xFF2D1424),
            backgroundArgb = 0xFF2D1424.toInt(),
            textArgb = 0xFFFCF6F8.toInt(),
            accentArgb = 0xFFE3A88B.toInt(),
            mutedArgb = 0xFFD4B5C2.toInt(),
          )
        } else {
          WidgetPaletteColors(
            background = Color(0xFFFCF6F4),
            secondarySurface = Color(0xFFF0E1DC),
            onSurface = Color(0xFF461D35),
            accent = Color(0xFF9F4A54),
            mutedText = Color(0xFF7A5264),
            highlightContainer = Color(0xFF461D35),
            onHighlight = Color(0xFFFCF6F4),
            backgroundArgb = 0xFFFCF6F4.toInt(),
            textArgb = 0xFF461D35.toInt(),
            accentArgb = 0xFF9F4A54.toInt(),
            mutedArgb = 0xFF7A5264.toInt(),
          )
        }
      }
    }
  }
}
