package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarRepository
import com.example.data.AppThemePalette
import com.example.data.FloatingClockStyle
import com.example.data.FloatingWidgetKind
import com.example.data.WidgetSizePreset
import com.example.ui.HomeWidgetKind
import com.example.ui.NoorUiState
import com.example.ui.components.AnalogIslamicClockCanvas
import com.example.ui.components.ThemeColorStudioStrip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun WidgetsStudioScreen(
  uiState: NoorUiState,
  onSelectPalette: (AppThemePalette) -> Unit,
  onCycleThemeMode: () -> Unit,
  onSelectWidgetSize: (WidgetSizePreset) -> Unit,
  onWidgetTextScaleChange: (Float) -> Unit,
  onPinHomeWidget: (HomeWidgetKind) -> Unit,
  onCycleWidgetDhikr: () -> Unit,
  onIncrementTasbih: () -> Unit,
  onSelectClockStyle: (FloatingClockStyle) -> Unit,
  onToggleFloatingMiniClock: () -> Unit,
  onSelectFloatingKind: (FloatingWidgetKind) -> Unit,
  onFloatingScaleChange: (Float) -> Unit,
  onCycleCustomPhrase: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenStandByClock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val noorColors = LocalNoorColors.current
  val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
  val shortTimeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }
  val clockSecondsFormatter = remember { DateTimeFormatter.ofPattern("hh:mm:ss") }

  val dhikrFallback =
    AdhkarRepository.widgetShortAdhkar[
      uiState.prefs.widgetDhikrIndex.coerceIn(0, AdhkarRepository.widgetShortAdhkar.lastIndex)
    ]
  val dhikrText = uiState.prefs.widgetPinnedAyahText ?: dhikrFallback.first
  val dhikrRef = uiState.prefs.widgetPinnedAyahRef ?: dhikrFallback.second

  val wScale = uiState.prefs.widgetTextScale.coerceIn(0.8f, 1.35f)
  val fScale = uiState.prefs.floatingWidgetScale.coerceIn(0.8f, 1.35f)
  val sizePreset = uiState.prefs.widgetSizePreview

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
          text = "خصّص الألوان والأحجام والودجت العائم وأضف الأدوات إلى شاشة هاتفك الرئيسية",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        ThemeColorStudioStrip(
          selectedPalette = uiState.prefs.palette,
          themeMode = uiState.prefs.themeMode,
          onSelectPalette = onSelectPalette,
          onCycleThemeMode = onCycleThemeMode,
          customPrimaryArgb = uiState.prefs.customPrimaryArgb,
        )
      }

      // Floating Widgets & Clocks Section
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
                Text("الودجات والساعات العائمة", style = MaterialTheme.typography.titleLarge)
                Text(
                  text = "ودجت عائم قابل للسحب وتغيير الحجم والمحتوى أثناء استخدامك للتطبيق",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(Modifier.width(8.dp))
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

            // Toggle switch for draggable floating widget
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
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    Icons.Default.PictureInPictureAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    "تفعيل الودجت العائم القابل للسحب وتغيير الحجم",
                    style = MaterialTheme.typography.labelLarge,
                  )
                }
                Switch(
                  checked = uiState.isFloatingMiniClockEnabled,
                  onCheckedChange = { onToggleFloatingMiniClock() },
                  modifier = Modifier.testTag("floating_mini_clock_switch"),
                )
              }
            }

            Spacer(Modifier.height(10.dp))

            // Floating widget kind chips (Clock, Prayer, Dhikr, Tasbih)
            Text("محتوى الودجت العائم:", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FloatingWidgetKind.entries.forEach { kind ->
                FilterChip(
                  selected = uiState.prefs.floatingWidgetKind == kind,
                  onClick = { onSelectFloatingKind(kind) },
                  label = { Text(kind.arabicName) },
                  modifier = Modifier.testTag("floating_kind_${kind.name.lowercase()}"),
                )
              }
            }

            Spacer(Modifier.height(8.dp))

            // Floating widget scale slider
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("حجم الودجت العائم والساعة الكاملة", style = MaterialTheme.typography.labelLarge)
              Text(
                "${(fScale * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Slider(
              value = fScale,
              onValueChange = onFloatingScaleChange,
              valueRange = 0.8f..1.35f,
              modifier = Modifier.fillMaxWidth().testTag("floating_widget_scale_slider"),
            )

            Spacer(Modifier.height(8.dp))

            // 4 Floating Clock Style Cards
            Text("أنماط الساعة العائمة بملء الشاشة:", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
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

      // Widget Size & Text Scale Studio
      item {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Default.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("ضبط وتغيير أحجام الويدجت", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = "معاينة التخطيط (2×1، 4×2، 4×4) مع ضبط مقياس الخط الحقيقي لويدجت الشاشة الرئيسية",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              WidgetSizePreset.entries.forEach { preset ->
                FilterChip(
                  selected = sizePreset == preset,
                  onClick = { onSelectWidgetSize(preset) },
                  label = { Text("${preset.arabicLabel} (${preset.dimensionsLabel})") },
                  modifier = Modifier.testTag("widget_size_${preset.name.lowercase()}"),
                )
              }
            }

            Spacer(Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Default.Tune,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text("حجم خط وعناصر الويدجت", style = MaterialTheme.typography.labelLarge)
              }
              Text(
                "${(wScale * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Slider(
              value = wScale,
              onValueChange = onWidgetTextScaleChange,
              valueRange = 0.8f..1.35f,
              modifier = Modifier.fillMaxWidth().testTag("widget_text_scale_slider"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("صغير 85%" to 0.85f, "قياسي 100%" to 1.0f, "كبير 125%" to 1.25f).forEach { (label, presetValue) ->
                FilterChip(
                  selected = abs(wScale - presetValue) < 0.05f,
                  onClick = { onWidgetTextScaleChange(presetValue) },
                  label = { Text(label) },
                  modifier = Modifier.testTag("widget_scale_preset_${(presetValue * 100).roundToInt()}"),
                )
              }
            }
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
          Surface(
            modifier =
              Modifier.then(
                if (sizePreset == WidgetSizePreset.COMPACT) Modifier.width(205.dp)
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
                  Text(uiState.prefs.activeCityName, fontSize = (12f * wScale).sp)
                  Text(
                    uiState.nextPrayer?.type?.arabicName ?: "--",
                    fontSize = (20f * wScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--",
                    fontSize = (16f * wScale).sp,
                    fontWeight = FontWeight.Bold,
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
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        "${uiState.prefs.activeCityName} • ${uiState.hijriDate.shortArabic}",
                        fontSize = (12f * wScale).sp,
                      )
                      Text(
                        "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: "--"}",
                        fontSize = (16f * wScale).sp,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.primary,
                    ) {
                      Text(
                        text = uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--",
                        fontSize = (13f * wScale).sp,
                        fontWeight = FontWeight.Bold,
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
                            fontSize = (11f * wScale).sp,
                            color =
                              if (isNext) MaterialTheme.colorScheme.onPrimary
                              else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                          )
                          Text(
                            entry.time.format(shortTimeFormatter),
                            fontSize = (12f * wScale).sp,
                            fontWeight = FontWeight.Bold,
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
                    fontSize = (12f * wScale).sp,
                  )
                  Text(
                    "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: "--"} • ${uiState.countdownText}",
                    fontSize = (16f * wScale).sp,
                    fontWeight = FontWeight.Bold,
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
                              fontSize = (12f * wScale).sp,
                              color =
                                if (isNext) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                              entry.time.format(shortTimeFormatter),
                              fontSize = (14f * wScale).sp,
                              fontWeight = FontWeight.Bold,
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
            modifier =
              Modifier.then(
                if (sizePreset == WidgetSizePreset.COMPACT) Modifier.width(215.dp)
                else Modifier.fillMaxWidth()
              ),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            when (sizePreset) {
              WidgetSizePreset.COMPACT -> {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "ذكر",
                      fontSize = (11f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedButton(
                      onClick = onCycleWidgetDhikr,
                      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                      Icon(Icons.Default.Refresh, contentDescription = "ذكر تالي", modifier = Modifier.size(14.dp))
                    }
                  }
                  Text(
                    text = dhikrText,
                    fontFamily = AmiriFontFamily,
                    fontSize = (15f * wScale).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              WidgetSizePreset.MEDIUM -> {
                Column(modifier = Modifier.padding(16.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "آية وذكر",
                      fontSize = (13f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedButton(
                      onClick = onCycleWidgetDhikr,
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    ) {
                      Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("ذكر تالي", fontSize = (12f * wScale).sp)
                    }
                  }
                  Spacer(Modifier.height(6.dp))
                  Text(
                    text = dhikrText,
                    fontFamily = AmiriFontFamily,
                    fontSize = (19f * wScale).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = dhikrRef,
                    fontSize = (12f * wScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }

              WidgetSizePreset.LARGE -> {
                Column(
                  modifier = Modifier.padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "آية وذكر اليوم",
                      fontSize = (14f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedButton(
                      onClick = onCycleWidgetDhikr,
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                      Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("ذكر تالي", fontSize = (12f * wScale).sp)
                    }
                  }
                  Spacer(Modifier.height(12.dp))
                  Text(
                    text = dhikrText,
                    fontFamily = AmiriFontFamily,
                    fontSize = (22f * wScale).sp,
                    lineHeight = (34f * wScale).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                  )
                  Spacer(Modifier.height(10.dp))
                  Text(
                    text = dhikrRef,
                    fontSize = (13f * wScale).sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                  )
                }
              }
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
            modifier =
              Modifier.then(
                if (sizePreset == WidgetSizePreset.COMPACT) Modifier.width(195.dp)
                else Modifier.fillMaxWidth()
              ),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            when (sizePreset) {
              WidgetSizePreset.COMPACT -> {
                Column(
                  modifier = Modifier.padding(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = phrase.arabicText,
                    fontSize = (13f * wScale).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(Modifier.height(6.dp))
                  Surface(
                    onClick = onIncrementTasbih,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                  ) {
                    Text(
                      text = "${uiState.prefs.tasbihCount} / ${uiState.prefs.tasbihTarget}",
                      fontSize = (15f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onPrimary,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                  }
                }
              }

              WidgetSizePreset.MEDIUM -> {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = phrase.arabicText,
                      fontSize = (16f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "الإجمالي: ${uiState.prefs.tasbihTotalLifetime}",
                      fontSize = (12f * wScale).sp,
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
                        fontSize = (16f * wScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                      )
                    }
                  }
                }
              }

              WidgetSizePreset.LARGE -> {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(18.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = phrase.arabicText,
                    fontSize = (20f * wScale).sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = "الإجمالي: ${uiState.prefs.tasbihTotalLifetime} تسبيحة",
                    fontSize = (13f * wScale).sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                  )
                  Spacer(Modifier.height(12.dp))
                  Button(
                    onClick = onIncrementTasbih,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                  ) {
                    Icon(Icons.Default.TouchApp, contentDescription = "تسبيح", modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = "سبّح (${uiState.prefs.tasbihCount} / ${uiState.prefs.tasbihTarget})",
                      fontSize = (16f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                    )
                  }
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
              Modifier.then(
                if (sizePreset == WidgetSizePreset.COMPACT) Modifier.width(205.dp)
                else Modifier.fillMaxWidth()
              )
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(noorColors.heroStart, noorColors.heroEnd)))
                .padding(16.dp),
          ) {
            when (sizePreset) {
              WidgetSizePreset.COMPACT -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                  Text(
                    text = uiState.now.format(shortTimeFormatter),
                    fontSize = (26f * wScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                  Text(
                    text = "${uiState.prefs.activeCityName} • ${uiState.nextPrayer?.type?.arabicName ?: "--"}",
                    fontSize = (12f * wScale).sp,
                    color = noorColors.accentGold,
                  )
                }
              }

              WidgetSizePreset.MEDIUM -> {
                Column {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = uiState.now.format(shortTimeFormatter),
                      fontSize = (34f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                    Text(
                      text = uiState.prefs.activeCityName,
                      fontSize = (14f * wScale).sp,
                      color = noorColors.accentGold,
                    )
                  }
                  Text(
                    text = uiState.hijriDate.formattedArabic,
                    fontSize = (13f * wScale).sp,
                    color = Color.White.copy(alpha = 0.8f),
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: "--"} • ${uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--"}",
                    fontSize = (13f * wScale).sp,
                    color = noorColors.accentGold,
                  )
                }
              }

              WidgetSizePreset.LARGE -> {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = uiState.now.format(shortTimeFormatter),
                      fontSize = (40f * wScale).sp,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                    Text(
                      text = uiState.hijriDate.formattedArabic,
                      fontSize = (14f * wScale).sp,
                      color = Color.White.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                      text = "${uiState.prefs.activeCityName} • ${uiState.nextPrayer?.type?.arabicName ?: "--"} (${uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--"})",
                      fontSize = (13f * wScale).sp,
                      color = noorColors.accentGold,
                    )
                  }
                  Spacer(Modifier.width(12.dp))
                  AnalogIslamicClockCanvas(
                    now = uiState.now,
                    dialColor = Color.White.copy(alpha = 0.1f),
                    accentColor = noorColors.accentGold,
                    handColor = Color.White,
                    size = (76f * wScale.coerceAtMost(1.2f)).dp,
                  )
                }
              }
            }
          }
        }
      }

      // 5. Custom User Words & Sentences Widget Live Preview
      item {
        val activePhrase = uiState.prefs.activeCustomPhrase
        WidgetPreviewHostCard(
          title = HomeWidgetKind.CUSTOM_TEXT.arabicTitle,
          subtitle = HomeWidgetKind.CUSTOM_TEXT.subtitle,
          onPinClick = { onPinHomeWidget(HomeWidgetKind.CUSTOM_TEXT) },
          pinTag = "pin_widget_custom_text",
        ) {
          Surface(
            modifier =
              Modifier.then(
                if (sizePreset == WidgetSizePreset.COMPACT) Modifier.width(215.dp)
                else Modifier.fillMaxWidth()
              ),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Column(modifier = Modifier.padding(if (sizePreset == WidgetSizePreset.COMPACT) 12.dp else 16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = activePhrase.title.ifBlank { "كلماتي" },
                  fontSize = (13f * wScale).sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  OutlinedButton(
                    onClick = onCycleCustomPhrase,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                  ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تبديل", fontSize = (12f * wScale).sp)
                  }
                  OutlinedButton(
                    onClick = onOpenSettings,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("edit_custom_phrase_shortcut"),
                  ) {
                    Text("تعديل", fontSize = (12f * wScale).sp)
                  }
                }
              }
              Spacer(Modifier.height(8.dp))
              Text(
                text = activePhrase.body,
                fontFamily = AmiriFontFamily,
                fontSize =
                  (when (sizePreset) {
                    WidgetSizePreset.COMPACT -> 15f
                    WidgetSizePreset.MEDIUM -> 18f
                    WidgetSizePreset.LARGE -> 22f
                  } * wScale).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                maxLines = if (sizePreset == WidgetSizePreset.COMPACT) 2 else 5,
                overflow = TextOverflow.Ellipsis,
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
