package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarRepository
import com.example.data.AppThemePalette
import com.example.data.FloatingClockStyle
import com.example.data.ThemeMode
import com.example.ui.NoorUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.palettePreviewColor
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ThemeColorStudioStrip(
  selectedPalette: AppThemePalette,
  themeMode: ThemeMode,
  onSelectPalette: (AppThemePalette) -> Unit,
  onCycleThemeMode: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AssistChip(
      onClick = onCycleThemeMode,
      modifier = Modifier.testTag("theme_mode_toggle"),
      label = { Text(themeMode.arabicName, style = MaterialTheme.typography.labelMedium) },
      leadingIcon = {
        Icon(
          imageVector =
            when (themeMode) {
              ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
              ThemeMode.LIGHT -> Icons.Default.LightMode
              ThemeMode.DARK -> Icons.Default.DarkMode
            },
          contentDescription = "تبديل وضع الإضاءة",
          modifier = Modifier.size(18.dp),
        )
      },
      colors =
        AssistChipDefaults.assistChipColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    )

    AppThemePalette.entries.forEach { palette ->
      val isSelected = palette == selectedPalette
      val swatchColor = palettePreviewColor(palette)
      Surface(
        onClick = { onSelectPalette(palette) },
        modifier = Modifier.testTag("palette_${palette.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        color =
          if (isSelected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color =
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
          ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.size(16.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            if (isSelected) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(11.dp),
              )
            }
          }
          Text(
            text = palette.arabicName,
            style = MaterialTheme.typography.labelMedium,
            color =
              if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
fun AnalogIslamicClockCanvas(
  now: ZonedDateTime,
  dialColor: Color,
  accentColor: Color,
  handColor: Color,
  size: Dp = 150.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    val center = Offset(this.size.width / 2f, this.size.height / 2f)
    val radius = this.size.minDimension / 2f - 6f

    // Outer double ring
    drawCircle(color = dialColor, radius = radius, center = center)
    drawCircle(
      color = accentColor.copy(alpha = 0.7f),
      radius = radius,
      center = center,
      style = Stroke(width = 3f),
    )
    drawCircle(
      color = accentColor.copy(alpha = 0.25f),
      radius = radius * 0.84f,
      center = center,
      style = Stroke(width = 1.5f),
    )

    // 12 hour markers
    for (i in 0 until 12) {
      val angle = (i * 30.0 - 90.0) * PI / 180.0
      val inner = radius * if (i % 3 == 0) 0.76f else 0.83f
      val outer = radius * 0.91f
      drawLine(
        color = if (i % 3 == 0) accentColor else handColor.copy(alpha = 0.55f),
        start =
          Offset(
            center.x + (inner * cos(angle)).toFloat(),
            center.y + (inner * sin(angle)).toFloat(),
          ),
        end =
          Offset(
            center.x + (outer * cos(angle)).toFloat(),
            center.y + (outer * sin(angle)).toFloat(),
          ),
        strokeWidth = if (i % 3 == 0) 4f else 2f,
        cap = StrokeCap.Round,
      )
    }

    val sec = now.second.toFloat()
    val min = now.minute.toFloat() + sec / 60f
    val hour = (now.hour % 12).toFloat() + min / 60f

    // Hour hand
    val hourAngle = (hour * 30.0 - 90.0) * PI / 180.0
    drawLine(
      color = handColor,
      start = center,
      end =
        Offset(
          center.x + (radius * 0.50f * cos(hourAngle)).toFloat(),
          center.y + (radius * 0.50f * sin(hourAngle)).toFloat(),
        ),
      strokeWidth = 6f,
      cap = StrokeCap.Round,
    )

    // Minute hand
    val minAngle = (min * 6.0 - 90.0) * PI / 180.0
    drawLine(
      color = handColor,
      start = center,
      end =
        Offset(
          center.x + (radius * 0.72f * cos(minAngle)).toFloat(),
          center.y + (radius * 0.72f * sin(minAngle)).toFloat(),
        ),
      strokeWidth = 4f,
      cap = StrokeCap.Round,
    )

    // Second hand
    val secAngle = (sec * 6.0 - 90.0) * PI / 180.0
    drawLine(
      color = accentColor,
      start = center,
      end =
        Offset(
          center.x + (radius * 0.80f * cos(secAngle)).toFloat(),
          center.y + (radius * 0.80f * sin(secAngle)).toFloat(),
        ),
      strokeWidth = 2f,
      cap = StrokeCap.Round,
    )

    drawCircle(color = accentColor, radius = 6f, center = center)
  }
}

@Composable
fun FloatingMiniClockPill(
  uiState: NoorUiState,
  onOpenStandBy: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var offsetX by remember { mutableFloatStateOf(24f) }
  var offsetY by remember { mutableFloatStateOf(160f) }
  val clockFormatter = remember { DateTimeFormatter.ofPattern("hh:mm:ss a") }
  val noorColors = LocalNoorColors.current

  Surface(
    modifier =
      modifier
        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
        .pointerInput(Unit) {
          detectDragGestures { change, dragAmount ->
            change.consume()
            offsetX += dragAmount.x
            offsetY += dragAmount.y
          }
        }
        .testTag("floating_mini_clock_pill"),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
    shadowElevation = 10.dp,
    border = BorderStroke(1.5.dp, noorColors.accentGold.copy(alpha = 0.7f)),
    onClick = onOpenStandBy,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Default.Schedule,
        contentDescription = "الساعة العائمة",
        tint = noorColors.accentGold,
        modifier = Modifier.size(20.dp),
      )
      Column {
        Text(
          text = uiState.now.format(clockFormatter),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = "${uiState.nextPrayer?.type?.arabicName ?: ""} • ${uiState.countdownText}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
        )
      }
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.size(28.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "إخفاء الساعة العائمة",
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
fun StandByFloatingClockOverlay(
  uiState: NoorUiState,
  onClose: () -> Unit,
  onSelectClockStyle: (FloatingClockStyle) -> Unit,
  onSelectPalette: (AppThemePalette) -> Unit,
) {
  BackHandler(onBack = onClose)

  val infiniteTransition = rememberInfiniteTransition(label = "floating_drift")
  val driftY by
    infiniteTransition.animateFloat(
      initialValue = -8f,
      targetValue = 8f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(4200, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "drift_y",
    )

  val noorColors = LocalNoorColors.current
  val timeWithSeconds = remember { DateTimeFormatter.ofPattern("hh:mm:ss") }
  val amPmFormatter = remember { DateTimeFormatter.ofPattern("a") }
  val nextTimeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
  val dhikrPair =
    AdhkarRepository.widgetShortAdhkar[
      (uiState.now.minute % AdhkarRepository.widgetShortAdhkar.size)
    ]

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(noorColors.heroStart, noorColors.heroEnd, Color(0xFF050B0E)),
          )
        )
        .safeDrawingPadding()
        .padding(20.dp)
  ) {
    // Top bar inside floating ambient mode
    Row(
      modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FloatingClockStyle.entries.forEach { style ->
          FilterChip(
            selected = uiState.prefs.floatingClockStyle == style,
            onClick = { onSelectClockStyle(style) },
            label = { Text(style.arabicName, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }
      Spacer(Modifier.width(8.dp))
      FilledTonalIconButton(
        onClick = onClose,
        modifier = Modifier.testTag("close_standby_clock"),
      ) {
        Icon(Icons.Default.Close, contentDescription = "إغلاق الساعة العائمة")
      }
    }

    // Center floating clock
    Column(
      modifier =
        Modifier.align(Alignment.Center)
          .offset(y = driftY.dp)
          .fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      when (uiState.prefs.floatingClockStyle) {
        FloatingClockStyle.DIGITAL_GLASS -> {
          Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color.White.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, noorColors.accentGold.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "${uiState.prefs.activeCityName} • ${uiState.hijriDate.shortArabic}",
                style = MaterialTheme.typography.bodyMedium,
                color = noorColors.accentGold,
              )
              Spacer(Modifier.height(8.dp))
              Row(verticalAlignment = Alignment.Bottom) {
                Text(
                  text = uiState.now.format(timeWithSeconds),
                  fontSize = 54.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = uiState.now.format(amPmFormatter),
                  style = MaterialTheme.typography.titleLarge,
                  color = noorColors.accentGold,
                  modifier = Modifier.padding(bottom = 8.dp),
                )
              }
              Spacer(Modifier.height(10.dp))
              Text(
                text =
                  "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: ""} (${uiState.nextPrayer?.time?.format(nextTimeFormatter) ?: ""}) • متبقي ${uiState.countdownText}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        FloatingClockStyle.ANALOG_ANDALUS -> {
          AnalogIslamicClockCanvas(
            now = uiState.now,
            dialColor = Color.White.copy(alpha = 0.09f),
            accentColor = noorColors.accentGold,
            handColor = Color.White,
            size = 220.dp,
          )
          Spacer(Modifier.height(18.dp))
          Text(
            text = uiState.hijriDate.formattedArabic,
            style = MaterialTheme.typography.titleMedium,
            color = noorColors.accentGold,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "${uiState.nextPrayer?.type?.arabicName ?: ""} بعد ${uiState.countdownText}",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.9f),
          )
        }

        FloatingClockStyle.MINIMAL_CRESCENT -> {
          Icon(
            imageVector = Icons.Default.NightsStay,
            contentDescription = null,
            tint = noorColors.accentGold,
            modifier = Modifier.size(44.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = uiState.now.format(timeWithSeconds),
            fontSize = 58.sp,
            fontWeight = FontWeight.Light,
            color = Color.White,
          )
          Text(
            text = uiState.hijriDate.formattedArabic,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.75f),
          )
          Spacer(Modifier.height(16.dp))
          Text(
            text = dhikrPair.first,
            fontFamily = AmiriFontFamily,
            fontSize = 22.sp,
            color = noorColors.accentGold,
            textAlign = TextAlign.Center,
          )
        }

        FloatingClockStyle.PRAYER_COUNTDOWN -> {
          Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color.White.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, noorColors.accentGold.copy(alpha = 0.5f)),
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "العد التنازلي لصلاة ${uiState.nextPrayer?.type?.arabicName ?: ""}",
                style = MaterialTheme.typography.titleLarge,
                color = noorColors.accentGold,
              )
              Spacer(Modifier.height(10.dp))
              Text(
                text = uiState.countdownText,
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = "الساعة الآن ${uiState.now.format(nextTimeFormatter)} • ${uiState.prefs.activeCityName}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
              )
            }
          }
        }
      }
    }

    // Bottom palette dots inside StandBy mode
    Row(
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AppThemePalette.entries.forEach { palette ->
        val selected = uiState.prefs.palette == palette
        Box(
          modifier =
            Modifier.size(32.dp)
              .clip(CircleShape)
              .background(palettePreviewColor(palette))
              .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.4f),
                shape = CircleShape,
              )
              .clickable { onSelectPalette(palette) },
        )
      }
    }
  }
}
