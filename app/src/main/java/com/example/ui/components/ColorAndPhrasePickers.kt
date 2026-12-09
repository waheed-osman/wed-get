package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppThemePalette
import com.example.data.CustomWidgetPhrase
import com.example.data.ThemeMode
import com.example.data.WidgetSizePreset
import com.example.ui.NoorUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.widgets.WidgetThemeColors

private val primaryColorPresets =
  listOf(
    0xFF0C4A3AL, // Emerald
    0xFF155E63L, // Deep Teal
    0xFF16324FL, // Royal Navy
    0xFF283593L, // Indigo
    0xFF5A2342L, // Damascus Plum
    0xFF7B241CL, // Crimson
    0xFF8C4618L, // Desert Amber
    0xFF3E4E50L, // Slate Charcoal
    0xFF2E5B2EL, // Olive Mosque
    0xFF4A235AL, // Royal Violet
  )

private val accentColorPresets =
  listOf(
    0xFFD4AF37L, // Classic Gold
    0xFFE5A94CL, // Warm Amber
    0xFF56CFE1L, // Turquoise
    0xFF7FD4B8L, // Mint Jade
    0xFFF0987DL, // Coral
    0xFFEAB2CEL, // Rose Gold
    0xFF9BC5F0L, // Sky Blue
    0xFFF4D03FL, // Saffron
  )

private val widgetBgPresets =
  listOf(
    0xFF0A2E24L, // Deep Emerald
    0xFF0D1B2AL, // Midnight Navy
    0xFF1E1E24L, // Charcoal Night
    0xFF2B1C12L, // Warm Espresso
    0xFF2D1424L, // Deep Plum
    0xFFFBF8F1L, // Cream Parchment
    0xFFF2F6FAL, // Soft Ice
    0xFFFAF3E8L, // Warm Sand
  )

private val widgetTextPresets =
  listOf(
    0xFFFBF8F1L, // Ivory White
    0xFFFFFFFFL, // Pure White
    0xFFE3C15AL, // Gold
    0xFF0C3B2EL, // Deep Emerald
    0xFF102A43L, // Midnight Blue
    0xFF3A1D0BL, // Dark Umber
  )

@Composable
fun CustomPhraseWidgetBuilderCard(
  uiState: NoorUiState,
  onSavePhrase: (title: String, body: String, editId: String?) -> Unit,
  onSelectPhrase: (String) -> Unit,
  onDeletePhrase: (String) -> Unit,
  onPinCustomWidget: () -> Unit,
  onShowFloatingCustomText: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var editingId by remember { mutableStateOf<String?>(null) }
  var titleInput by remember { mutableStateOf("") }
  var bodyInput by remember { mutableStateOf("") }

  val systemDark = isSystemInDarkTheme()
  val previewColors = WidgetThemeColors.resolve(uiState.prefs, systemDark)
  val wScale = uiState.prefs.widgetTextScale.coerceIn(0.8f, 1.35f)
  val activePhrase = uiState.prefs.activeCustomPhrase

  val previewTitle = if (titleInput.isNotBlank()) titleInput else activePhrase.title
  val previewBody = if (bodyInput.isNotBlank()) bodyInput else activePhrase.body

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Default.EditNote,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text("اكتب كلماتك واعمل ويدجت خاصاً", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "اكتب دعاءً أو حكمةً أو تذكيراً يومياً واحفظه لعرضه على شاشتك الرئيسية أو عائماً",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      OutlinedTextField(
        value = titleInput,
        onValueChange = { titleInput = it },
        label = { Text("عنوان الويدجت (مثلاً: دعائي / تذكير)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("custom_phrase_title_input"),
      )

      Spacer(Modifier.height(8.dp))

      OutlinedTextField(
        value = bodyInput,
        onValueChange = { bodyInput = it },
        label = { Text("اكتب الكلمة أو الجملة هنا...") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("custom_phrase_body_input"),
      )

      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = {
            if (bodyInput.isNotBlank()) {
              onSavePhrase(titleInput, bodyInput, editingId)
              editingId = null
              titleInput = ""
              bodyInput = ""
            }
          },
          enabled = bodyInput.isNotBlank(),
          modifier = Modifier.weight(1f).testTag("save_custom_phrase_button"),
        ) {
          Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (editingId == null) "حفظ وتفعيل في الويدجت" else "تحديث العبارة")
        }

        if (editingId != null) {
          OutlinedButton(
            onClick = {
              editingId = null
              titleInput = ""
              bodyInput = ""
            },
          ) {
            Text("إلغاء")
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      // Live Preview of the Custom Text Widget
      Text("معاينة ويدجت «كلماتي المخصصة»:", style = MaterialTheme.typography.labelLarge)
      Spacer(Modifier.height(6.dp))

      Surface(
        modifier =
          Modifier.then(
            if (uiState.prefs.widgetSizePreview == WidgetSizePreset.COMPACT) Modifier.width(215.dp)
            else Modifier.fillMaxWidth()
          ),
        shape = RoundedCornerShape(22.dp),
        color = previewColors.background,
        border = BorderStroke(1.dp, previewColors.accent.copy(alpha = 0.45f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = previewTitle.ifBlank { "كلماتي" },
              fontSize = (12f * wScale).sp,
              fontWeight = FontWeight.Bold,
              color = previewColors.accent,
              maxLines = 1,
            )
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = previewColors.secondarySurface,
            ) {
              Text(
                text = "تبديل",
                fontSize = (11f * wScale).sp,
                color = previewColors.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Spacer(Modifier.height(8.dp))
          Text(
            text = previewBody,
            fontFamily = AmiriFontFamily,
            fontSize = (18f * wScale).sp,
            fontWeight = FontWeight.Bold,
            color = previewColors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onPinCustomWidget,
          modifier = Modifier.weight(1f).testTag("pin_custom_phrase_widget_button"),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(Modifier.width(4.dp))
          Text("إضافة للشاشة", maxLines = 1)
        }
        OutlinedButton(
          onClick = onShowFloatingCustomText,
          modifier = Modifier.weight(1f).testTag("float_custom_phrase_button"),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Icon(Icons.Default.PictureInPictureAlt, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(Modifier.width(4.dp))
          Text("إظهار كويدجت عائم", maxLines = 1)
        }
      }

      if (uiState.prefs.customPhrases.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        Text("جملك وكلماتك المحفوظة (${uiState.prefs.customPhrases.size}):", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        uiState.prefs.customPhrases.forEach { phrase ->
          SavedPhraseRow(
            phrase = phrase,
            isSelected = phrase.id == uiState.prefs.activeCustomPhraseId,
            canDelete = uiState.prefs.customPhrases.size > 1,
            onSelect = { onSelectPhrase(phrase.id) },
            onEdit = {
              editingId = phrase.id
              titleInput = phrase.title
              bodyInput = phrase.body
            },
            onDelete = { onDeletePhrase(phrase.id) },
          )
          Spacer(Modifier.height(6.dp))
        }
      }
    }
  }
}

@Composable
private fun SavedPhraseRow(
  phrase: CustomWidgetPhrase,
  isSelected: Boolean,
  canDelete: Boolean,
  onSelect: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    onClick = onSelect,
    shape = RoundedCornerShape(16.dp),
    color =
      if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      BorderStroke(
        width = if (isSelected) 1.5.dp else 0.7.dp,
        color =
          if (isSelected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("saved_phrase_${phrase.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = phrase.title.ifBlank { "كلماتي" },
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = phrase.body,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
        Icon(Icons.Default.Edit, contentDescription = "تعديل العبارة", modifier = Modifier.size(18.dp))
      }
      if (canDelete) {
        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
          Icon(
            Icons.Default.DeleteOutline,
            contentDescription = "حذف العبارة",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
fun ColorCustomizationCard(
  uiState: NoorUiState,
  onSelectPalette: (AppThemePalette) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onCycleThemeMode: () -> Unit,
  onUpdateCustomThemeColors: (primaryArgb: Long, accentArgb: Long) -> Unit,
  onToggleCustomWidgetColors: (Boolean) -> Unit,
  onUpdateCustomWidgetColors: (bgArgb: Long, textArgb: Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = uiState.prefs
  val primaryColor = Color(prefs.customPrimaryArgb)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Default.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text("الألوان والمظهر", style = MaterialTheme.typography.titleLarge)
      }

      Spacer(Modifier.height(10.dp))

      // Theme Mode selector
      Text("وضع الإضاءة:", style = MaterialTheme.typography.labelLarge)
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEach { mode ->
          FilterChip(
            selected = prefs.themeMode == mode,
            onClick = { onSelectThemeMode(mode) },
            label = { Text(mode.arabicName) },
            modifier = Modifier.testTag("settings_theme_mode_${mode.name.lowercase()}"),
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      // Palettes Strip
      Text("الثيمات الجاهزة أو المخصصة:", style = MaterialTheme.typography.labelLarge)
      Spacer(Modifier.height(6.dp))
      ThemeColorStudioStrip(
        selectedPalette = prefs.palette,
        themeMode = prefs.themeMode,
        onSelectPalette = onSelectPalette,
        onCycleThemeMode = onCycleThemeMode,
        customPrimaryArgb = prefs.customPrimaryArgb,
      )

      Spacer(Modifier.height(12.dp))

      // Custom Primary & Accent Color Picker
      Text("اختيار لون التطبيق الرئيسي:", style = MaterialTheme.typography.labelLarge)
      Spacer(Modifier.height(6.dp))
      ColorSwatchRow(
        colors = primaryColorPresets,
        selectedArgb = prefs.customPrimaryArgb,
        onSelect = { chosen -> onUpdateCustomThemeColors(chosen, prefs.customAccentArgb) },
        tagPrefix = "custom_primary",
      )

      Spacer(Modifier.height(10.dp))

      Text("اختيار لون التمييز الذهبي / الثانوي:", style = MaterialTheme.typography.labelLarge)
      Spacer(Modifier.height(6.dp))
      ColorSwatchRow(
        colors = accentColorPresets,
        selectedArgb = prefs.customAccentArgb,
        onSelect = { chosen -> onUpdateCustomThemeColors(prefs.customPrimaryArgb, chosen) },
        tagPrefix = "custom_accent",
      )

      Spacer(Modifier.height(8.dp))

      // Fine RGB tuning sliders for the primary color
      Text("ضبط درجة اللون الرئيسي بدقة (RGB):", style = MaterialTheme.typography.labelMedium)
      val r = (primaryColor.red * 255f).toInt()
      val g = (primaryColor.green * 255f).toInt()
      val b = (primaryColor.blue * 255f).toInt()

      RgbChannelSlider(
        label = "أحمر ($r)",
        value = primaryColor.red,
        trackColor = Color(0xFFD32F2F),
        onValueChange = { newRed ->
          val updated =
            Color(red = newRed, green = primaryColor.green, blue = primaryColor.blue, alpha = 1f)
              .toArgb().toLong() and 0xFFFFFFFFL
          onUpdateCustomThemeColors(updated, prefs.customAccentArgb)
        },
      )
      RgbChannelSlider(
        label = "أخضر ($g)",
        value = primaryColor.green,
        trackColor = Color(0xFF2E7D32),
        onValueChange = { newGreen ->
          val updated =
            Color(red = primaryColor.red, green = newGreen, blue = primaryColor.blue, alpha = 1f)
              .toArgb().toLong() and 0xFFFFFFFFL
          onUpdateCustomThemeColors(updated, prefs.customAccentArgb)
        },
      )
      RgbChannelSlider(
        label = "أزرق ($b)",
        value = primaryColor.blue,
        trackColor = Color(0xFF1565C0),
        onValueChange = { newBlue ->
          val updated =
            Color(red = primaryColor.red, green = primaryColor.green, blue = newBlue, alpha = 1f)
              .toArgb().toLong() and 0xFFFFFFFFL
          onUpdateCustomThemeColors(updated, prefs.customAccentArgb)
        },
      )

      Spacer(Modifier.height(10.dp))

      // Independent Widget Colors
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("ألوان خاصة للويدجت", style = MaterialTheme.typography.labelLarge)
              Text(
                "تحديد خلفية ولون نص مختلفين لويدجت الشاشة الرئيسية",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = prefs.useCustomWidgetColors,
              onCheckedChange = onToggleCustomWidgetColors,
              modifier = Modifier.testTag("custom_widget_colors_switch"),
            )
          }

          if (prefs.useCustomWidgetColors) {
            Spacer(Modifier.height(10.dp))
            Text("لون خلفية الويدجت:", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            ColorSwatchRow(
              colors = widgetBgPresets,
              selectedArgb = prefs.customWidgetBgArgb,
              onSelect = { bg -> onUpdateCustomWidgetColors(bg, prefs.customWidgetTextArgb) },
              tagPrefix = "widget_bg",
            )
            Spacer(Modifier.height(8.dp))
            Text("لون نص الويدجت:", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            ColorSwatchRow(
              colors = widgetTextPresets,
              selectedArgb = prefs.customWidgetTextArgb,
              onSelect = { txt -> onUpdateCustomWidgetColors(prefs.customWidgetBgArgb, txt) },
              tagPrefix = "widget_text",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ColorSwatchRow(
  colors: List<Long>,
  selectedArgb: Long,
  onSelect: (Long) -> Unit,
  tagPrefix: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    colors.forEachIndexed { idx, argb ->
      val selected = (argb and 0xFFFFFFFFL) == (selectedArgb and 0xFFFFFFFFL)
      val color = Color(argb)
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(CircleShape)
            .background(color)
            .border(
              width = if (selected) 2.5.dp else 1.dp,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
              shape = CircleShape,
            )
            .clickable { onSelect(argb) }
            .testTag("${tagPrefix}_$idx"),
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          val checkTint =
            if (argb == 0xFFFBF8F1L || argb == 0xFFFFFFFFL || argb == 0xFFF2F6FAL || argb == 0xFFFAF3E8L) {
              Color.Black
            } else {
              Color.White
            }
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = checkTint,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun RgbChannelSlider(
  label: String,
  value: Float,
  trackColor: Color,
  onValueChange: (Float) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      modifier = Modifier.width(68.dp),
    )
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = 0f..1f,
      colors = SliderDefaults.colors(thumbColor = trackColor, activeTrackColor = trackColor),
      modifier = Modifier.weight(1f),
    )
  }
}
