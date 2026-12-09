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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.AdhkarRepository
import com.example.data.UserPreferencesRepository

class TasbihWidget : GlanceAppWidget() {

  override val sizeMode =
    SizeMode.Responsive(
      setOf(
        DpSize(110.dp, 110.dp),
        DpSize(220.dp, 110.dp),
        DpSize(280.dp, 190.dp),
      )
    )

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val prefs = UserPreferencesRepository(context).currentPreferences()
    val systemDark =
      (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val colors = WidgetThemeColors.resolve(prefs, systemDark)
    val phrase =
      AdhkarRepository.tasbihPhrases[
        prefs.tasbihPhraseIndex.coerceIn(0, AdhkarRepository.tasbihPhrases.lastIndex)
      ]

    provideContent {
      TasbihWidgetContent(
        colors = colors,
        phraseText = phrase.arabicText,
        count = prefs.tasbihCount,
        target = prefs.tasbihTarget,
        lifetime = prefs.tasbihTotalLifetime,
        textScale = prefs.widgetTextScale,
      )
    }
  }
}

@Composable
private fun TasbihWidgetContent(
  colors: WidgetPaletteColors,
  phraseText: String,
  count: Int,
  target: Int,
  lifetime: Long,
  textScale: Float,
) {
  val size = LocalSize.current
  val isLarge = size.height >= 175.dp
  val isWide = size.width >= 200.dp

  Box(
    modifier =
      GlanceModifier.fillMaxSize()
        .cornerRadius(22.dp)
        .background(colors.background)
        .padding(12.dp),
  ) {
    when {
      isLarge -> {
        Column(
          modifier = GlanceModifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = phraseText,
            style =
              TextStyle(
                color = ColorProvider(colors.onSurface),
                fontSize = (17f * textScale).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              ),
            maxLines = 2,
          )
          Spacer(GlanceModifier.height(6.dp))
          Text(
            text = "الإجمالي: $lifetime",
            style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (12f * textScale).sp),
          )
          Spacer(GlanceModifier.height(10.dp))
          Box(
            modifier =
              GlanceModifier.fillMaxWidth()
                .cornerRadius(18.dp)
                .background(colors.highlightContainer)
                .clickable(actionRunCallback<IncrementTasbihWidgetAction>())
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "$count / $target",
                style =
                  TextStyle(
                    color = ColorProvider(colors.onHighlight),
                    fontSize = (28f * textScale).sp,
                    fontWeight = FontWeight.Bold,
                  ),
              )
              Text(
                text = "اضغط للتسبيح",
                style = TextStyle(color = ColorProvider(colors.onHighlight), fontSize = (12f * textScale).sp),
              )
            }
          }
          Spacer(GlanceModifier.height(8.dp))
          Box(
            modifier =
              GlanceModifier.cornerRadius(10.dp)
                .background(colors.secondarySurface)
                .clickable(actionRunCallback<ResetTasbihWidgetAction>())
                .padding(horizontal = 14.dp, vertical = 6.dp),
          ) {
            Text(
              text = "تصفير العداد",
              style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (11f * textScale).sp),
            )
          }
        }
      }

      isWide -> {
        Row(
          modifier = GlanceModifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity<MainActivity>()),
          ) {
            Text(
              text = phraseText,
              style =
                TextStyle(
                  color = ColorProvider(colors.onSurface),
                  fontSize = (14f * textScale).sp,
                  fontWeight = FontWeight.Bold,
                ),
              maxLines = 2,
            )
            Spacer(GlanceModifier.height(4.dp))
            Text(
              text = "الإجمالي: $lifetime",
              style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (11f * textScale).sp),
            )
            Spacer(GlanceModifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  GlanceModifier.cornerRadius(8.dp)
                    .background(colors.secondarySurface)
                    .clickable(actionRunCallback<ResetTasbihWidgetAction>())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "تصفير",
                  style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (11f * textScale).sp),
                )
              }
              Spacer(GlanceModifier.width(6.dp))
              Box(
                modifier =
                  GlanceModifier.cornerRadius(8.dp)
                    .background(colors.secondarySurface)
                    .clickable(actionStartActivity<WidgetConfigActivity>())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "لون",
                  style = TextStyle(color = ColorProvider(colors.accent), fontSize = (11f * textScale).sp),
                )
              }
            }
          }

          Spacer(GlanceModifier.width(8.dp))

          Box(
            modifier =
              GlanceModifier.cornerRadius(18.dp)
                .background(colors.highlightContainer)
                .clickable(actionRunCallback<IncrementTasbihWidgetAction>())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "$count",
                style =
                  TextStyle(
                    color = ColorProvider(colors.onHighlight),
                    fontSize = (24f * textScale).sp,
                    fontWeight = FontWeight.Bold,
                  ),
              )
              Text(
                text = "/ $target",
                style = TextStyle(color = ColorProvider(colors.onHighlight), fontSize = (11f * textScale).sp),
              )
            }
          }
        }
      }

      else -> {
        Column(
          modifier =
            GlanceModifier.fillMaxSize()
              .clickable(actionRunCallback<IncrementTasbihWidgetAction>()),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = phraseText,
            style =
              TextStyle(
                color = ColorProvider(colors.accent),
                fontSize = (11f * textScale).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              ),
            maxLines = 1,
          )
          Spacer(GlanceModifier.height(4.dp))
          Text(
            text = "$count",
            style =
              TextStyle(
                color = ColorProvider(colors.onSurface),
                fontSize = (28f * textScale).sp,
                fontWeight = FontWeight.Bold,
              ),
          )
          Text(
            text = "من $target • اضغط للتسبيح",
            style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (10f * textScale).sp),
            maxLines = 1,
          )
        }
      }
    }
  }
}

class IncrementTasbihWidgetAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    UserPreferencesRepository(context).incrementTasbih()
    WidgetRefresher.refreshTasbih(context)
  }
}

class ResetTasbihWidgetAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    UserPreferencesRepository(context).resetTasbih()
    WidgetRefresher.refreshTasbih(context)
  }
}

class TasbihWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = TasbihWidget()
}
