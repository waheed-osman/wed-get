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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarRepository
import com.example.data.AppThemePalette
import com.example.data.FloatingClockStyle
import com.example.data.FloatingWidgetKind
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
  onCycleKind: () -> Unit,
  onChangeScale: (Float) -> Unit,
  onIncrementTasbih: () -> Unit,
  onCycleDhikr: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val noorColors = LocalNoorColors.current
  val scale = uiState.prefs.floatingWidgetScale.coerceIn(0.8f, 1.35f)
  val kind = uiState.prefs.floatingWidgetKind

  val clockFormatter = remember { DateTimeFormatter.ofPattern("hh:mm:ss a") }
  val nextTimeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }

  val dhikrFallback =
    AdhkarRepository.widgetShortAdhkar[
      uiState.prefs.widgetDhikrIndex.coerceIn(0, AdhkarRepository.widgetShortAdhkar.lastIndex)
    ]
  val dhikrText = uiState.prefs.widgetPinnedAyahText ?: dhikrFallback.first

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }
    var pillWidthPx by remember { mutableIntStateOf(0) }
    var pillHeightPx by remember { mutableIntStateOf(0) }
    var offsetX by remember { mutableFloatStateOf(24f) }
    var offsetY by remember { mutableFloatStateOf(160f) }

    val maxX = (maxWidthPx - pillWidthPx - 12f).coerceAtLeast(12f)
    val maxY = (maxHeightPx - pillHeightPx - 12f).coerceAtLeast(12f)

    Surface(
      modifier =
        Modifier.offset {
          IntOffset(
            offsetX.coerceIn(12f, maxX).roundToInt(),
            offsetY.coerceIn(12f, maxY).roundToInt(),
          )
        }
          .onSizeChanged {
            pillWidthPx = it.width
            pillHeightPx = it.height
          }
          .widthIn(min = (185 * scale).dp, max = (290 * scale).dp)
          .pointerInput(maxX, maxY) {
            detectDragGestures { change, dragAmount ->
              change.consume()
              offsetX = (offsetX + dragAmount.x).coerceIn(12f, maxX)
              offsetY = (offsetY + dragAmount.y).coerceIn(12f, maxY)
            }
          }
          .testTag("floating_mini_clock_pill"),
      shape = RoundedCornerShape((24 * scale).dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
      shadowElevation = 12.dp,
      border = BorderStroke(1.5.dp, noorColors.accentGold.copy(alpha = 0.75f)),
      onClick = {
        when (kind) {
          FloatingWidgetKind.TASBIH -> onIncrementTasbih()
          FloatingWidgetKind.DHIKR -> onCycleDhikr()
          else -> onOpenStandBy()
        }
      },
    ) {
      Column(
        modifier = Modifier.padding(horizontal = (12 * scale).dp, vertical = (9 * scale).dp),
        verticalArrangement = Arrangement.spacedBy((4 * scale).dp),
      ) {
        // Top mini control strip (switch widget mode, resize -, resize +, close)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onCycleKind)
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("floating_widget_cycle_kind"),
          ) {
            Icon(
              imageVector = Icons.Default.SwapHoriz,
              contentDescription = "تبديل نوع الودجت العائم",
              tint = noorColors.accentGold,
              modifier = Modifier.size((15 * scale).dp),
            )
            Text(
              text = kind.arabicName,
              fontSize = (11 * scale).sp,
              fontWeight = FontWeight.Bold,
              color = noorColors.accentGold,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            IconButton(
              onClick = { onChangeScale((scale - 0.1f).coerceAtLeast(0.8f)) },
              modifier = Modifier.size(26.dp).testTag("floating_widget_shrink"),
            ) {
              Icon(
                imageVector = Icons.Default.ZoomOut,
                contentDescription = "تصغير الودجت العائم",
                modifier = Modifier.size(15.dp),
              )
            }
            IconButton(
              onClick = { onChangeScale((scale + 0.1f).coerceAtMost(1.35f)) },
              modifier = Modifier.size(26.dp).testTag("floating_widget_grow"),
            ) {
              Icon(
                imageVector = Icons.Default.ZoomIn,
                contentDescription = "تكبير الودجت العائم",
                modifier = Modifier.size(15.dp),
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(26.dp).testTag("floating_widget_dismiss"),
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "إخفاء الودجت العائم",
                modifier = Modifier.size(15.dp),
              )
            }
          }
        }

        // Body per floating widget kind
        when (kind) {
          FloatingWidgetKind.CLOCK -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = noorColors.accentGold,
                modifier = Modifier.size((20 * scale).dp),
              )
              Column {
                Text(
                  text = uiState.now.format(clockFormatter),
                  fontSize = (16 * scale).sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "${uiState.nextPrayer?.type?.arabicName ?: ""} • ${uiState.countdownText}",
                  fontSize = (11 * scale).sp,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
              }
            }
          }

          FloatingWidgetKind.PRAYER -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "${uiState.prefs.activeCityName} • ${uiState.nextPrayer?.type?.arabicName ?: "--"}",
                  fontSize = (14 * scale).sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "الأذان ${uiState.nextPrayer?.time?.format(nextTimeFormatter) ?: "--:--"}",
                  fontSize = (11 * scale).sp,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
              }
              Text(
                text = uiState.countdownText,
                fontSize = (14 * scale).sp,
                fontWeight = FontWeight.Bold,
                color = noorColors.accentGold,
              )
            }
          }

          FloatingWidgetKind.DHIKR -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = noorColors.accentGold,
                modifier = Modifier.size((18 * scale).dp),
              )
              Text(
                text = dhikrText,
                fontFamily = AmiriFontFamily,
                fontSize = (14 * scale).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
              )
              Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "تبديل الذكر",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size((16 * scale).dp),
              )
            }
          }

          FloatingWidgetKind.TASBIH -> {
            val phrase =
              AdhkarRepository.tasbihPhrases[
                uiState.prefs.tasbihPhraseIndex.coerceIn(0, AdhkarRepository.tasbihPhrases.lastIndex)
              ]
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = phrase.arabicText,
                fontSize = (13 * scale).sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
              )
              Spacer(Modifier.width(6.dp))
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size((14 * scale).dp),
                  )
                  Text(
                    text = "${uiState.prefs.tasbihCount}/${uiState.prefs.tasbihTarget}",
                    fontSize = (13 * scale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                  )
                }
              }
            }
          }
        }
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
  onChangeScale: (Float) -> Unit,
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

  val scale = uiState.prefs.floatingWidgetScale.coerceIn(0.8f, 1.35f)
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

    // Center floating clock scaled by floatingWidgetScale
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
              modifier = Modifier.padding(horizontal = (28 * scale).dp, vertical = (24 * scale).dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "${uiState.prefs.activeCityName} • ${uiState.hijriDate.shortArabic}",
                fontSize = (14 * scale).sp,
                color = noorColors.accentGold,
              )
              Spacer(Modifier.height(8.dp))
              Row(verticalAlignment = Alignment.Bottom) {
                Text(
                  text = uiState.now.format(timeWithSeconds),
                  fontSize = (50 * scale).sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = uiState.now.format(amPmFormatter),
                  fontSize = (20 * scale).sp,
                  fontWeight = FontWeight.Bold,
                  color = noorColors.accentGold,
                  modifier = Modifier.padding(bottom = 8.dp),
                )
              }
              Spacer(Modifier.height(10.dp))
              Text(
                text =
                  "القادمة: ${uiState.nextPrayer?.type?.arabicName ?: ""} (${uiState.nextPrayer?.time?.format(nextTimeFormatter) ?: ""}) • متبقي ${uiState.countdownText}",
                fontSize = (15 * scale).sp,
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
            size = (210 * scale).dp,
          )
          Spacer(Modifier.height(18.dp))
          Text(
            text = uiState.hijriDate.formattedArabic,
            fontSize = (16 * scale).sp,
            color = noorColors.accentGold,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "${uiState.nextPrayer?.type?.arabicName ?: ""} بعد ${uiState.countdownText}",
            fontSize = (15 * scale).sp,
            color = Color.White.copy(alpha = 0.9f),
          )
        }

        FloatingClockStyle.MINIMAL_CRESCENT -> {
          Icon(
            imageVector = Icons.Default.NightsStay,
            contentDescription = null,
            tint = noorColors.accentGold,
            modifier = Modifier.size((42 * scale).dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = uiState.now.format(timeWithSeconds),
            fontSize = (52 * scale).sp,
            fontWeight = FontWeight.Light,
            color = Color.White,
          )
          Text(
            text = uiState.hijriDate.formattedArabic,
            fontSize = (15 * scale).sp,
            color = Color.White.copy(alpha = 0.75f),
          )
          Spacer(Modifier.height(16.dp))
          Text(
            text = dhikrPair.first,
            fontFamily = AmiriFontFamily,
            fontSize = (21 * scale).sp,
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
              modifier = Modifier.padding((26 * scale).dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "العد التنازلي لصلاة ${uiState.nextPrayer?.type?.arabicName ?: ""}",
                fontSize = (19 * scale).sp,
                fontWeight = FontWeight.Bold,
                color = noorColors.accentGold,
              )
              Spacer(Modifier.height(10.dp))
              Text(
                text = uiState.countdownText,
                fontSize = (48 * scale).sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = "الساعة الآن ${uiState.now.format(nextTimeFormatter)} • ${uiState.prefs.activeCityName}",
                fontSize = (14 * scale).sp,
                color = Color.White.copy(alpha = 0.8f),
              )
            }
          }
        }
      }
    }

    // Bottom palette dots & scale controls inside StandBy mode
    Column(
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("صغير" to 0.85f, "متوسط" to 1.0f, "كبير" to 1.25f).forEach { (label, presetScale) ->
          FilterChip(
            selected = kotlin.math.abs(scale - presetScale) < 0.08f,
            onClick = { onChangeScale(presetScale) },
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
}
