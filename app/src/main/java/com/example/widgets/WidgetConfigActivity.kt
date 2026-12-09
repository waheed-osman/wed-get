package com.example.widgets

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UserPreferencesRepository
import com.example.data.UserPreferencesState
import com.example.ui.theme.NoorWidgetTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val configWidgetBgPresets =
  listOf(
    0xFF0A2E24L, // Deep Emerald
    0xFF0D1B2AL, // Midnight Navy
    0xFF14181FL, // Obsidian
    0xFF2B1C12L, // Espresso
    0xFF2D1424L, // Damascus Plum
    0xFF155E63L, // Andalusian Teal
    0xFF8C4618L, // Desert Amber
    0xFFFBF8F1L, // Warm Ivory
    0xFFFFFFFFL, // Pure White
    0xFFF2F6FAL, // Soft Ice
    0xFFFAF3E8L, // Parchment Sand
  )

private val configWidgetTextPresets =
  listOf(
    0xFFFBF8F1L, // Ivory
    0xFFFFFFFFL, // White
    0xFFE3C15AL, // Gold
    0xFF0C3B2EL, // Deep Emerald
    0xFF102A43L, // Midnight Blue
    0xFF3A1D0BL, // Dark Umber
    0xFF141414L, // Ink Black
  )

class WidgetConfigActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val appWidgetId =
      intent?.extras?.getInt(
        AppWidgetManager.EXTRA_APPWIDGET_ID,
        AppWidgetManager.INVALID_APPWIDGET_ID,
      ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

    if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
      setResult(
        RESULT_CANCELED,
        Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
      )
    }

    val repo = UserPreferencesRepository(applicationContext)

    setContent {
      val prefs by repo.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferencesState())
      val scope = rememberCoroutineScope()

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NoorWidgetTheme(
          palette = prefs.palette,
          themeMode = prefs.themeMode,
          customPrimaryArgb = prefs.customPrimaryArgb,
          customAccentArgb = prefs.customAccentArgb,
          appFontScale = prefs.appFontScale,
        ) {
          WidgetConfigScreen(
            prefs = prefs,
            onToggleCustomBg = { enabled ->
              scope.launch {
                repo.setUseCustomWidgetColors(enabled)
                WidgetRefresher.refreshAll(applicationContext)
              }
            },
            onSelectBgAndText = { bg, text ->
              scope.launch {
                repo.setCustomWidgetColors(bg, text)
                WidgetRefresher.refreshAll(applicationContext)
              }
            },
            onScaleChange = { scale ->
              scope.launch {
                repo.setWidgetTextScale(scale)
                WidgetRefresher.refreshAll(applicationContext)
              }
            },
            onConfirmDone = {
              scope.launch {
                WidgetRefresher.refreshAll(applicationContext)
                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                  setResult(
                    RESULT_OK,
                    Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
                  )
                }
                finish()
              }
            },
            onClose = { finish() },
          )
        }
      }
    }
  }
}

@Composable
private fun WidgetConfigScreen(
  prefs: UserPreferencesState,
  onToggleCustomBg: (Boolean) -> Unit,
  onSelectBgAndText: (Long, Long) -> Unit,
  onScaleChange: (Float) -> Unit,
  onConfirmDone: () -> Unit,
  onClose: () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val resolved = WidgetThemeColors.resolve(prefs, systemDark)
  val wScale = prefs.widgetTextScale.coerceIn(0.8f, 1.35f)

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("تخصيص لون وحجم الويدجت", style = MaterialTheme.typography.titleLarge)
          }
          IconButton(onClick = onClose, modifier = Modifier.testTag("widget_config_close")) {
            Icon(Icons.Default.Close, contentDescription = "إغلاق")
          }
        }

        // Live preview card
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = resolved.background,
          border = BorderStroke(1.dp, resolved.accent.copy(alpha = 0.4f)),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "٠٥:٤٧ م",
                fontSize = (28f * wScale).sp,
                fontWeight = FontWeight.Bold,
                color = resolved.onSurface,
              )
              Text(
                text = prefs.activeCityName,
                fontSize = (13f * wScale).sp,
                fontWeight = FontWeight.Bold,
                color = resolved.accent,
              )
            }
            Spacer(Modifier.height(6.dp))
            Text(
              text = "الصلاة القادمة: العشاء • ٠٦:١٦ م",
              fontSize = (13f * wScale).sp,
              color = resolved.accent,
            )
          }
        }

        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("تخصيص لون خلفية الويدجت", style = MaterialTheme.typography.titleMedium)
                Text(
                  "اختر لون الخلفية والنص مباشرة للويدجت",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = prefs.useCustomWidgetColors,
                onCheckedChange = onToggleCustomBg,
                modifier = Modifier.testTag("config_custom_bg_switch"),
              )
            }

            Text("لون خلفية الويدجت:", style = MaterialTheme.typography.labelLarge)
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              configWidgetBgPresets.forEachIndexed { idx, bgArgb ->
                val selected = prefs.useCustomWidgetColors && (bgArgb and 0xFFFFFFFFL) == (prefs.customWidgetBgArgb and 0xFFFFFFFFL)
                val isLightBg =
                  bgArgb == 0xFFFBF8F1L || bgArgb == 0xFFFFFFFFL || bgArgb == 0xFFF2F6FAL || bgArgb == 0xFFFAF3E8L
                val autoText = if (isLightBg) 0xFF0C3B2EL else 0xFFFBF8F1L
                Box(
                  modifier =
                    Modifier.size(42.dp)
                      .clip(CircleShape)
                      .background(Color(bgArgb))
                      .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                      )
                      .clickable { onSelectBgAndText(bgArgb, autoText) }
                      .testTag("config_bg_swatch_$idx"),
                  contentAlignment = Alignment.Center,
                ) {
                  if (selected) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = null,
                      tint = if (isLightBg) Color.Black else Color.White,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }

            Text("لون خط الويدجت:", style = MaterialTheme.typography.labelLarge)
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              configWidgetTextPresets.forEachIndexed { idx, textArgb ->
                val selected = prefs.useCustomWidgetColors && (textArgb and 0xFFFFFFFFL) == (prefs.customWidgetTextArgb and 0xFFFFFFFFL)
                val isLightTxt = textArgb == 0xFFFBF8F1L || textArgb == 0xFFFFFFFFL || textArgb == 0xFFE3C15AL
                Box(
                  modifier =
                    Modifier.size(38.dp)
                      .clip(CircleShape)
                      .background(Color(textArgb))
                      .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                      )
                      .clickable { onSelectBgAndText(prefs.customWidgetBgArgb, textArgb) }
                      .testTag("config_text_swatch_$idx"),
                  contentAlignment = Alignment.Center,
                ) {
                  if (selected) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = null,
                      tint = if (isLightTxt) Color.Black else Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("حجم خط الويدجت", style = MaterialTheme.typography.labelLarge)
              Text("${(wScale * 100).roundToInt()}%", color = MaterialTheme.colorScheme.primary)
            }
            Slider(
              value = wScale,
              onValueChange = onScaleChange,
              valueRange = 0.8f..1.35f,
              modifier = Modifier.fillMaxWidth().testTag("config_scale_slider"),
            )
          }
        }

        Button(
          onClick = onConfirmDone,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("widget_config_apply"),
          shape = RoundedCornerShape(16.dp),
        ) {
          Text("حفظ وتطبيق على الشاشة الرئيسية")
        }
      }
    }
  }
}
