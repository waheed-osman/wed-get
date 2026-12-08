package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarRepository
import com.example.data.AppThemePalette
import com.example.data.FloatingClockStyle
import com.example.data.WidgetSizePreset
import com.example.ui.HomeWidgetKind
import com.example.ui.NoorUiState
import com.example.ui.components.AnalogIslamicClockCanvas
import com.example.ui.components.ThemeColorStudioStrip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import java.time.format.DateTimeFormatter

@Composable
fun WidgetsStudioScreen(
  uiState: NoorUiState,
  onSelectPalette: (AppThemePalette) -> Unit,
  onCycleThemeMode: () -> Unit,
  onSelectWidgetSize: (WidgetSizePreset) -> Unit,
  onPinHomeWidget: (HomeWidgetKind) -> Unit,
  onCycleWidgetDhikr: () -> Unit,
  onIncrementTasbih: () -> Unit,
  onSelectClockStyle: (FloatingClockStyle) -> Unit,
  onToggleFloatingMiniClock: () -> Unit,
  onOpenStandByClock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val noorColors = LocalNoorColors.current
  val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
  val shortTimeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
  val clockSecondsFormatter = remember { DateTimeFormatter.ofPattern("hh:mm:ss") }

  val dhikrFallback =
    AdhkarRepository.widgetShortAdhkar[
      uiState.prefs.widgetDhikrIndex.coerceIn(0, AdhkarRepository.widgetShortAdhkar.lastIndex)
    ]
  val dhikrText = uiState.prefs.widgetPinnedAyahText ?: dhikrFallback.first
  val dhikrRef = uiState.prefs.widgetPinnedAyahRef ?: dhikrFallback.second

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Dynamic Theme Studio
      item {
        Text("استوديو الويدجت والساعات العائمة", style = MaterialTheme.typography.headlineMedium)
        Text(
          text = "خصّص الألوان والأحجام وأضف الويدجت مباشرة إلى شاشة هاتفك الرئيسية",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        ThemeColorStudioStrip(
          selectedPalette = uiState.prefs.palette,
          themeMode = uiState.prefs.themeMode,
          onSelectPalette = onSelectPalette,
          onCycleThemeMode = onCycleThemeMode,
        )
      }

      // Floating Clocks Section ("ساعات مختلفة عائمة")
      item {
        Card(
          shape = RoundedCornerShape(26.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, noorColors.accentGold.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("الساعات العائمة المختلفة", style = MaterialTheme.typography.titleLarge)
                Text(
                  text = "اختر شكل الساعة العائمة أو شغّلها بملء الشاشة",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Button(
                onClick = onOpenStandByClock,
                modifier = Modifier.testTag("launch_standby_clock"),
              ) {
                Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("عرض عائم")
              }
            }

            Spacer(Modifier.height(12.dp))

            // Switch for floating draggable mini pill inside app
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    Icons.Default.PictureInPictureAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text("إظهار ساعة عائمة مصغرة قابلة للسحب", style = MaterialTheme.typography.labelLarge)
                }
                Switch(
                  checked = uiState.isFloatingMiniClockEnabled,
                  onCheckedChange = { onToggleFloatingMiniClock() },
                  modifier = Modifier.testTag("floating_mini_clock_switch"),
                )
              }
            }

            Spacer(Modifier.height(12.dp))

            // 4 Floating Clock Style Cards (2x2)
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              FloatingClockStyle.entries.forEach { style ->
                val isSelected = uiState.prefs.floatingClockStyle == style
                Surface(
                  onClick = { onSelectClockStyle(style) },
                  modifier = Modifier.width(175.dp).testTag("clock_style_${style.name.lowercase()}"),
                  shape = RoundedCornerShape(22.dp),
                  color = Color.Transparent,
                  border =
                    BorderStroke(
                      width = if (isSelected) 2.dp else 1.dp,
                      color =
                        if (isSelected) noorColors.accentGold
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                  Column(
                    modifier =
                      Modifier.background(
                        Brush.verticalGradient(listOf(noorColors.heroStart, noorColors.heroEnd))
                      ).padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    when (style) {
                      FloatingClockStyle.DIGITAL_GLASS -> {
                        Text(
                          text = uiState.now.format(clockSecondsFormatter),
                          fontSize = 24.sp,
                          fontWeight = FontWeight.Bold,
                          color = Color.White,
                        )
                        Text(
                          text = uiState.hijriDate.shortArabic,
                          style = MaterialTheme.typography.labelMedium,
                          color = noorColors.accentGold,
                          maxLines = 1,
                        )
                      }
                      FloatingClockStyle.ANALOG_ANDALUS -> {
                        AnalogIslamicClockCanvas(
                          now = uiState.now,
                          dialColor = Color.White.copy(alpha = 0.08f),
                          accentColor = noorColors.accentGold,
                          handColor = Color.White,
                          size = 64.dp,
                        )
                      }
                      FloatingClockStyle.MINIMAL_CRESCENT -> {
                        Icon(
                          Icons.Default.NightsStay,
                          contentDescription = null,
                          tint = noorColors.accentGold,
                          modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                          text = uiState.now.format(shortTimeFormatter),
                          fontSize = 24.sp,
                          fontWeight = FontWeight.Light,
                          color = Color.White,
                        )
                      }
                      FloatingClockStyle.PRAYER_COUNTDOWN -> {
                        Text(
                          text = uiState.nextPrayer?.type?.arabicName ?: "--",
                          style = MaterialTheme.typography.labelLarge,
                          color = noorColors.accentGold,
                        )
                        Text(
                          text = uiState.countdownText,
                          fontSize = 22.sp,
                          fontWeight = FontWeight.Bold,
                          color = Color.White,
                        )
                      }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                      text = style.arabicName,
                      style = MaterialTheme.typography.labelLarge,
                      color = Color.White,
                      textAlign = TextAlign.Center,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Widget Size Selector
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Default.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("معاينة أحجام الويدجت", style = MaterialTheme.typography.titleLarge)
          }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          WidgetSizePreset.entries.forEach { preset ->
            FilterChip(
              selected = uiState.prefs.widgetSizePreview == preset,
              onClick = { onSelectWidgetSize(preset) },
              label = { Text("${preset.arabicLabel} (${preset.dimensionsLabel})") },
              modifier = Modifier.testTag("widget_size_${preset.name.lowercase()}"),
            )
          }
        }
      }

      // 1. Prayer Times Widget Live Preview
      item {
        WidgetPreviewHostCard(
          title = HomeWidgetKind.PRAYER.arabicTitle,
          subtitle = HomeWidgetKind.PRAYER.subtitle,
          onPinClick = { onPinHomeWidget(HomeWidgetKind.PRAYER) },
          pinTag = "pin_widget_prayer",
        ) {
          val sizePreset = uiState.prefs.widgetSizePreview
          Surface(
            modifier =
              Modifier.then(
                if (sizePreset == WidgetSizePreset.COMPACT) Modifier.width(190.dp)
                else Modifier.fillMaxWidth()
              ),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            when (sizePreset) {
              WidgetSizePreset.COMPACT -> {
                Column(
                  modifier = Modifier.padding(14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(uiState.prefs.activeCityName, style = MaterialTheme.typography.labelMedium)
                  Text(
                    uiState.nextPrayer?.type?.arabicName ?: "--",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  )
                }
              }
              WidgetSizePreset.MEDIUM -> {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column {
                      Text(
                        "${uiState.prefs.activeCityName} • ${uiState.hijriDate.shortArabic}",
                        style = MaterialTheme.typography.labelMedium,
                      )
                      Text(
                        "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: "--"}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      )
                    }
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.primary,
                    ) {
                      Text(
                        text = uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      )
                    }
                  }
                  Spacer(Modifier.height(10.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    uiState.schedule?.entries?.filter { it.isObligatoryPrayer }?.forEach { entry ->
                      val isNext = entry.type == uiState.nextPrayer?.type
                      Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color =
                          if (isNext) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                      ) {
                        Column(
                          modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                          horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                          Text(
                            entry.type.arabicName,
                            style = MaterialTheme.typography.labelMedium,
                            color =
                              if (isNext) MaterialTheme.colorScheme.onPrimary
                              else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                          )
                          Text(
                            entry.time.format(shortTimeFormatter),
                            style = MaterialTheme.typography.labelLarge,
                            color =
                              if (isNext) MaterialTheme.colorScheme.onPrimary
                              else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                          )
                        }
                      }
                    }
                  }
                }
              }
              WidgetSizePreset.LARGE -> {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    "${uiState.prefs.activeCityName} • ${uiState.hijriDate.formattedArabic}",
                    style = MaterialTheme.typography.labelMedium,
                  )
                  Text(
                    "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: "--"} • ${uiState.countdownText}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(Modifier.height(10.dp))
                  val entries = uiState.schedule?.entries.orEmpty()
                  val rows = listOf(entries.take(3), entries.drop(3))
                  rows.forEach { rowEntries ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      rowEntries.forEach { entry ->
                        val isNext = entry.type == uiState.nextPrayer?.type
                        Surface(
                          modifier = Modifier.weight(1f),
                          shape = RoundedCornerShape(12.dp),
                          color =
                            if (isNext) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        ) {
                          Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                          ) {
                            Text(
                              entry.type.arabicName,
                              style = MaterialTheme.typography.labelMedium,
                              color =
                                if (isNext) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                              entry.time.format(shortTimeFormatter),
                              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                              color =
                                if (isNext) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                            )
                          }
                        }
                      }
                    }
                    Spacer(Modifier.height(6.dp))
                  }
                }
              }
            }
          }
        }
      }

      // 2. Quran & Dhikr Widget Live Preview
      item {
        WidgetPreviewHostCard(
          title = HomeWidgetKind.DHIKR.arabicTitle,
          subtitle = HomeWidgetKind.DHIKR.subtitle,
          onPinClick = { onPinHomeWidget(HomeWidgetKind.DHIKR) },
          pinTag = "pin_widget_dhikr",
        ) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "آية وذكر",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
                OutlinedButton(
                  onClick = onCycleWidgetDhikr,
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                ) {
                  Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("ذكر تالي", style = MaterialTheme.typography.labelMedium)
                }
              }
              Spacer(Modifier.height(6.dp))
              Text(
                text = dhikrText,
                fontFamily = AmiriFontFamily,
                fontSize = 19.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = dhikrRef,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }

      // 3. Interactive Tasbih Widget Live Preview
      item {
        val phrase =
          AdhkarRepository.tasbihPhrases[
            uiState.prefs.tasbihPhraseIndex.coerceIn(0, AdhkarRepository.tasbihPhrases.lastIndex)
          ]
        WidgetPreviewHostCard(
          title = HomeWidgetKind.TASBIH.arabicTitle,
          subtitle = HomeWidgetKind.TASBIH.subtitle,
          onPinClick = { onPinHomeWidget(HomeWidgetKind.TASBIH) },
          pinTag = "pin_widget_tasbih",
        ) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = phrase.arabicText,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                  text = "الإجمالي: ${uiState.prefs.tasbihTotalLifetime}",
                  style = MaterialTheme.typography.labelMedium,
                )
              }
              Surface(
                onClick = onIncrementTasbih,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    Icons.Default.TouchApp,
                    contentDescription = "تسبيح",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "${uiState.prefs.tasbihCount} / ${uiState.prefs.tasbihTarget}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary,
                  )
                }
              }
            }
          }
        }
      }

      // 4. Islamic Clock Widget Live Preview
      item {
        WidgetPreviewHostCard(
          title = HomeWidgetKind.CLOCK.arabicTitle,
          subtitle = HomeWidgetKind.CLOCK.subtitle,
          onPinClick = { onPinHomeWidget(HomeWidgetKind.CLOCK) },
          pinTag = "pin_widget_clock",
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(noorColors.heroStart, noorColors.heroEnd)))
                .padding(16.dp),
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = uiState.now.format(shortTimeFormatter),
                  fontSize = 34.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = uiState.prefs.activeCityName,
                  style = MaterialTheme.typography.labelLarge,
                  color = noorColors.accentGold,
                )
              }
              Text(
                text = uiState.hijriDate.formattedArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: "--"} • ${uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--"}",
                style = MaterialTheme.typography.labelLarge,
                color = noorColors.accentGold,
              )
            }
          }
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }
  }
}

@Composable
private fun WidgetPreviewHostCard(
  title: String,
  subtitle: String,
  onPinClick: () -> Unit,
  pinTag: String,
  content: @Composable () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
      Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(12.dp))
      content()
      Spacer(Modifier.height(12.dp))
      FilledTonalButton(
        onClick = onPinClick,
        modifier = Modifier.fillMaxWidth().testTag(pinTag),
      ) {
        Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("إضافة إلى الشاشة الرئيسية")
      }
    }
  }
}
