package com.example.widgets

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.AdhkarRepository
import com.example.data.UserPreferencesRepository

class DhikrWidget : GlanceAppWidget() {

  override val sizeMode =
    SizeMode.Responsive(
      setOf(
        DpSize(140.dp, 80.dp),
        DpSize(240.dp, 120.dp),
        DpSize(280.dp, 200.dp),
      )
    )

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val prefs = UserPreferencesRepository(context).currentPreferences()
    val systemDark =
      (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val colors = WidgetThemeColors.resolve(prefs, systemDark)

    val fallbackItem =
      AdhkarRepository.widgetShortAdhkar[
        prefs.widgetDhikrIndex.coerceIn(0, AdhkarRepository.widgetShortAdhkar.lastIndex)
      ]
    val mainText = prefs.widgetPinnedAyahText ?: fallbackItem.first
    val refText = prefs.widgetPinnedAyahRef ?: fallbackItem.second

    provideContent {
      DhikrWidgetContent(
        colors = colors,
        mainText = mainText,
        reference = refText,
        textScale = prefs.widgetTextScale,
      )
    }
  }
}

@Composable
private fun DhikrWidgetContent(
  colors: WidgetPaletteColors,
  mainText: String,
  reference: String,
  textScale: Float,
) {
  val size = LocalSize.current
  val isCompact = size.height < 110.dp || size.width < 200.dp
  val isLarge = size.height >= 175.dp

  Box(
    modifier =
      GlanceModifier.fillMaxSize()
        .cornerRadius(22.dp)
        .background(colors.background)
        .clickable(actionStartActivity<MainActivity>())
        .padding(if (isCompact) 10.dp else 14.dp),
  ) {
    Column(
      modifier = GlanceModifier.fillMaxSize(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "آية وذكر",
          style =
            TextStyle(
              color = ColorProvider(colors.accent),
              fontSize = (12f * textScale).sp,
              fontWeight = FontWeight.Bold,
            ),
          modifier = GlanceModifier.defaultWeight(),
        )
        Box(
          modifier =
            GlanceModifier.cornerRadius(10.dp)
              .background(colors.secondarySurface)
              .clickable(actionStartActivity<WidgetConfigActivity>())
              .padding(horizontal = 7.dp, vertical = 4.dp),
        ) {
          Text(
            text = "لون",
            style =
              TextStyle(
                color = ColorProvider(colors.accent),
                fontSize = (11f * textScale).sp,
                fontWeight = FontWeight.Medium,
              ),
          )
        }
        Box(modifier = GlanceModifier.padding(horizontal = 3.dp)) {}
        Box(
          modifier =
            GlanceModifier.cornerRadius(10.dp)
              .background(colors.secondarySurface)
              .clickable(actionRunCallback<CycleDhikrWidgetAction>())
              .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
          Text(
            text = "تحديث",
            style =
              TextStyle(
                color = ColorProvider(colors.onSurface),
                fontSize = (11f * textScale).sp,
                fontWeight = FontWeight.Medium,
              ),
          )
        }
      }

      Spacer(GlanceModifier.height(if (isCompact) 4.dp else 10.dp))

      val bodySize =
        (when {
          isCompact -> 13f
          isLarge -> 19f
          else -> 16f
        }) * textScale

      Text(
        text = mainText,
        style =
          TextStyle(
            color = ColorProvider(colors.onSurface),
            fontSize = bodySize.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          ),
        modifier = GlanceModifier.fillMaxWidth(),
        maxLines = if (isCompact) 2 else if (isLarge) 5 else 3,
      )

      Spacer(GlanceModifier.height(if (isLarge) 8.dp else 4.dp))

      Text(
        text = reference,
        style =
          TextStyle(
            color = ColorProvider(colors.mutedText),
            fontSize = (11f * textScale).sp,
            textAlign = TextAlign.Center,
          ),
        modifier = GlanceModifier.fillMaxWidth(),
        maxLines = 1,
      )
    }
  }
}

class CycleDhikrWidgetAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val repo = UserPreferencesRepository(context)
    repo.cycleWidgetDhikr()
    WidgetRefresher.refreshAll(context)
  }
}

class DhikrWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = DhikrWidget()
}
