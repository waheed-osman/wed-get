package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarCategory
import com.example.data.AdhkarRepository
import com.example.ui.NoorUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun AdhkarTasbihScreen(
  uiState: NoorUiState,
  onIncrementTasbih: () -> Unit,
  onResetTasbih: () -> Unit,
  onSelectTasbihTarget: (Int) -> Unit,
  onSelectTasbihPhrase: (Int) -> Unit,
  onSelectAdhkarCategory: (AdhkarCategory) -> Unit,
  onTapDhikrItem: (Int, Int) -> Unit,
  onResetDhikrCategory: (AdhkarCategory) -> Unit,
  onPinToWidget: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var subSection by remember { mutableIntStateOf(0) } // 0 = Tasbih, 1 = Adhkar
  val haptic = LocalHapticFeedback.current
  val noorColors = LocalNoorColors.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = subSection == 0,
            onClick = { subSection = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("tab_tasbih_mode"),
          ) {
            Text("المسبحة الإلكترونية")
          }
          SegmentedButton(
            selected = subSection == 1,
            onClick = { subSection = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("tab_adhkar_mode"),
          ) {
            Text("الأذكار والأدعية")
          }
        }
      }

      if (subSection == 0) {
        val currentPhrase =
          AdhkarRepository.tasbihPhrases[
            uiState.prefs.tasbihPhraseIndex.coerceIn(0, AdhkarRepository.tasbihPhrases.lastIndex)
          ]
        val target = uiState.prefs.tasbihTarget.coerceAtLeast(1)
        val count = uiState.prefs.tasbihCount

        // Phrase selector chips
        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AdhkarRepository.tasbihPhrases.forEachIndexed { idx, phrase ->
              FilterChip(
                selected = uiState.prefs.tasbihPhraseIndex == idx,
                onClick = { onSelectTasbihPhrase(idx) },
                label = { Text(phrase.arabicText, maxLines = 1) },
              )
            }
          }
        }

        // Giant Interactive Tasbih Counter Card
        item {
          val animatedSweep by
            animateFloatAsState(
              targetValue = (count.toFloat() / target.toFloat()).coerceIn(0f, 1f),
              animationSpec = spring(),
              label = "tasbih_ring",
            )
          Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = currentPhrase.arabicText,
                fontFamily = AmiriFontFamily,
                fontSize = 26.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = currentPhrase.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )

              Spacer(Modifier.height(20.dp))

              val trackColor = MaterialTheme.colorScheme.surfaceVariant
              val progressColor = MaterialTheme.colorScheme.primary
              val goldColor = noorColors.accentGold

              Box(
                modifier =
                  Modifier.size(220.dp)
                    .clip(CircleShape)
                    .clickable {
                      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      onIncrementTasbih()
                    }
                    .testTag("tasbih_tap_circle"),
                contentAlignment = Alignment.Center,
              ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                  drawCircle(
                    color = trackColor,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                  )
                  drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedSweep,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                  )
                  drawCircle(
                    color = goldColor.copy(alpha = 0.14f),
                    radius = size.minDimension / 2f - 22.dp.toPx(),
                  )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = "$count",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "من $target",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = "اضغط للتسبيح",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Spacer(Modifier.height(18.dp))

              // Target chips & Reset
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOf(33, 99, 100).forEach { targetOpt ->
                    FilterChip(
                      selected = uiState.prefs.tasbihTarget == targetOpt,
                      onClick = { onSelectTasbihTarget(targetOpt) },
                      label = { Text("$targetOpt") },
                    )
                  }
                }
                OutlinedButton(
                  onClick = onResetTasbih,
                  modifier = Modifier.testTag("tasbih_reset_button"),
                ) {
                  Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("تصفير")
                }
              }

              Spacer(Modifier.height(10.dp))
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
              ) {
                Text(
                  text = "إجمالي التسبيحات المحفوظة (متزامن مع الويدجت): ${uiState.prefs.tasbihTotalLifetime}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
              }
            }
          }
        }
      } else {
        // Adhkar categories
        item {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AdhkarCategory.entries.forEach { category ->
              FilterChip(
                selected = uiState.selectedAdhkarCategory == category,
                onClick = { onSelectAdhkarCategory(category) },
                label = { Text(category.arabicTitle) },
              )
            }
          }
        }

        val itemsInCategory =
          AdhkarRepository.adhkarList.filter { it.category == uiState.selectedAdhkarCategory }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = uiState.selectedAdhkarCategory.arabicTitle,
              style = MaterialTheme.typography.titleLarge,
            )
            TextButton(onClick = { onResetDhikrCategory(uiState.selectedAdhkarCategory) }) {
              Text("إعادة العداد")
            }
          }
        }

        items(itemsInCategory, key = { it.id }) { dhikr ->
          val doneCount = uiState.adhkarProgress[dhikr.id] ?: 0
          val completed = doneCount >= dhikr.targetCount
          Card(
            modifier =
              Modifier.fillMaxWidth()
                .clickable {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onTapDhikrItem(dhikr.id, dhikr.targetCount)
                }
                .testTag("dhikr_card_${dhikr.id}"),
            shape = RoundedCornerShape(22.dp),
            colors =
              CardDefaults.cardColors(
                containerColor =
                  if (completed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                  else MaterialTheme.colorScheme.surface,
              ),
            border =
              BorderStroke(
                width = if (completed) 1.5.dp else 0.6.dp,
                color =
                  if (completed) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
              ),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              Text(
                text = dhikr.text,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                lineHeight = 34.sp,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = dhikr.virtue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color =
                    if (completed) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    if (completed) {
                      Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    Text(
                      text =
                        if (completed) "تم بحمد الله"
                        else "التكرار: $doneCount / ${dhikr.targetCount}",
                      style = MaterialTheme.typography.labelLarge,
                      color =
                        if (completed) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                OutlinedButton(
                  onClick = { onPinToWidget(dhikr.text, dhikr.category.arabicTitle) },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                  Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("للويدجت", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }
  }
}
