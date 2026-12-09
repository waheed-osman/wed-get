package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AppThemePalette
import com.example.data.FloatingWidgetKind
import com.example.data.ThemeMode
import com.example.data.WidgetSizePreset
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.CalculationMethod
import com.example.ui.HomeWidgetKind
import com.example.ui.NoorUiState
import com.example.ui.components.ColorCustomizationCard
import com.example.ui.components.CustomPhraseWidgetBuilderCard
import com.example.ui.theme.AmiriFontFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
  uiState: NoorUiState,
  onSelectPalette: (AppThemePalette) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onCycleThemeMode: () -> Unit,
  onUpdateCustomThemeColors: (Long, Long) -> Unit,
  onToggleCustomWidgetColors: (Boolean) -> Unit,
  onUpdateCustomWidgetColors: (Long, Long) -> Unit,
  onAppFontScaleChange: (Float) -> Unit,
  onQuranFontSizeChange: (Float) -> Unit,
  onSelectWidgetSize: (WidgetSizePreset) -> Unit,
  onWidgetTextScaleChange: (Float) -> Unit,
  onFloatingScaleChange: (Float) -> Unit,
  onSaveCustomPhrase: (title: String, body: String, editId: String?) -> Unit,
  onSelectCustomPhrase: (String) -> Unit,
  onDeleteCustomPhrase: (String) -> Unit,
  onPinHomeWidget: (HomeWidgetKind) -> Unit,
  onShowFloatingCustomText: () -> Unit,
  onDetectGps: () -> Unit,
  onSelectMethod: (CalculationMethod) -> Unit,
  onSelectMadhab: (AsrMadhab) -> Unit,
  onToggleMasterNotifications: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var askedFineThisSession by remember { mutableStateOf(false) }
  val locationLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
      askedFineThisSession = true
      val fine = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
      val coarse = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (fine || coarse) onDetectGps() else onDetectGps()
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text("الإعدادات والتخصيص", style = MaterialTheme.typography.headlineMedium)
        Text(
          text = "تحكم كامل بالألوان، الأحجام، الخطوط، وكتابة جملك الخاصة لعمل ويدجت مميز",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // 1. Write Words / Sentences & Build Widget
      item {
        CustomPhraseWidgetBuilderCard(
          uiState = uiState,
          onSavePhrase = onSaveCustomPhrase,
          onSelectPhrase = onSelectCustomPhrase,
          onDeletePhrase = onDeleteCustomPhrase,
          onPinCustomWidget = { onPinHomeWidget(HomeWidgetKind.CUSTOM_TEXT) },
          onShowFloatingCustomText = onShowFloatingCustomText,
        )
      }

      // 2. Colors Customization (App & Widgets)
      item {
        ColorCustomizationCard(
          uiState = uiState,
          onSelectPalette = onSelectPalette,
          onSelectThemeMode = onSelectThemeMode,
          onCycleThemeMode = onCycleThemeMode,
          onUpdateCustomThemeColors = onUpdateCustomThemeColors,
          onToggleCustomWidgetColors = onToggleCustomWidgetColors,
          onUpdateCustomWidgetColors = onUpdateCustomWidgetColors,
        )
      }

      // 3. Sizes & Font Scales Customization
      item {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Default.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("ضبط الأحجام والخطوط", style = MaterialTheme.typography.titleLarge)
            }

            Spacer(Modifier.height(12.dp))

            // App Font Scale
            ScaleHeaderRow(
              label = "حجم خط التطبيق العام",
              valueText = "${(uiState.prefs.appFontScale * 100).roundToInt()}%",
            )
            Slider(
              value = uiState.prefs.appFontScale,
              onValueChange = onAppFontScaleChange,
              valueRange = 0.88f..1.2f,
              modifier = Modifier.fillMaxWidth().testTag("settings_app_font_scale_slider"),
            )

            Spacer(Modifier.height(6.dp))

            // Home Widget Text Scale
            ScaleHeaderRow(
              label = "حجم خط وعناصر ويدجت الشاشة",
              valueText = "${(uiState.prefs.widgetTextScale * 100).roundToInt()}%",
            )
            Slider(
              value = uiState.prefs.widgetTextScale,
              onValueChange = onWidgetTextScaleChange,
              valueRange = 0.8f..1.35f,
              modifier = Modifier.fillMaxWidth().testTag("settings_widget_scale_slider"),
            )

            Spacer(Modifier.height(6.dp))

            // Widget Preview Size Preset
            Text("حجم معاينة الويدجت الافتراضي:", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              WidgetSizePreset.entries.forEach { preset ->
                FilterChip(
                  selected = uiState.prefs.widgetSizePreview == preset,
                  onClick = { onSelectWidgetSize(preset) },
                  label = { Text("${preset.arabicLabel} (${preset.dimensionsLabel})") },
                  modifier = Modifier.testTag("settings_widget_preset_${preset.name.lowercase()}"),
                )
              }
            }

            Spacer(Modifier.height(10.dp))

            // Floating Widget Scale
            ScaleHeaderRow(
              label = "حجم الودجت العائم والساعة العائمة",
              valueText = "${(uiState.prefs.floatingWidgetScale * 100).roundToInt()}%",
            )
            Slider(
              value = uiState.prefs.floatingWidgetScale,
              onValueChange = onFloatingScaleChange,
              valueRange = 0.8f..1.35f,
              modifier = Modifier.fillMaxWidth().testTag("settings_floating_scale_slider"),
            )

            Spacer(Modifier.height(6.dp))

            // Quran Font Size
            ScaleHeaderRow(
              label = "حجم خط القرآن الكريم",
              valueText = "${uiState.prefs.quranFontSizeSp.roundToInt()} sp",
            )
            Slider(
              value = uiState.prefs.quranFontSizeSp,
              onValueChange = onQuranFontSizeChange,
              valueRange = 16f..34f,
              modifier = Modifier.fillMaxWidth().testTag("settings_quran_font_slider"),
            )
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            ) {
              Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                fontFamily = AmiriFontFamily,
                fontSize = uiState.prefs.quranFontSizeSp.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(10.dp),
              )
            }
          }
        }
      }

      // 4. Prayer, Location & Notifications Quick Settings
      item {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("إعدادات الصلاة والموقع والإشعارات", style = MaterialTheme.typography.titleLarge)
            }

            Spacer(Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("المدينة الحالية", style = MaterialTheme.typography.labelMedium)
                Text(uiState.prefs.activeCityName, style = MaterialTheme.typography.titleMedium)
              }
              OutlinedButton(
                onClick = {
                  val fineGranted =
                    ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.ACCESS_FINE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED
                  val coarseGranted =
                    ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.ACCESS_COARSE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED
                  if (fineGranted || (coarseGranted && askedFineThisSession)) {
                    onDetectGps()
                  } else {
                    locationLauncher.launch(
                      arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                      )
                    )
                  }
                },
                enabled = !uiState.isDetectingGps,
                modifier = Modifier.testTag("settings_gps_detect_button"),
              ) {
                if (uiState.isDetectingGps) {
                  CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                  Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(if (uiState.isDetectingGps) "جاري التحديد..." else "تحديث بـ GPS")
              }
            }

            Spacer(Modifier.height(10.dp))

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text("تفعيل تنبيهات الأذان", style = MaterialTheme.typography.labelLarge)
                }
                Switch(
                  checked = uiState.prefs.notificationsEnabled,
                  onCheckedChange = onToggleMasterNotifications,
                  modifier = Modifier.testTag("settings_notifications_switch"),
                )
              }
            }

            Spacer(Modifier.height(10.dp))

            Text("طريقة الحساب الفلكية:", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CalculationMethod.entries.forEach { method ->
                FilterChip(
                  selected = uiState.prefs.calculationMethod == method,
                  onClick = { onSelectMethod(method) },
                  label = { Text(method.arabicName) },
                )
              }
            }

            Spacer(Modifier.height(8.dp))

            Text("مذهب العصر:", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              AsrMadhab.entries.forEach { madhab ->
                FilterChip(
                  selected = uiState.prefs.asrMadhab == madhab,
                  onClick = { onSelectMadhab(madhab) },
                  label = { Text(madhab.arabicName) },
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }
  }
}

@Composable
private fun ScaleHeaderRow(label: String, valueText: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.labelLarge)
    Text(
      text = valueText,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}
