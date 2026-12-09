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
import com.example.data.UserPreferencesRepository
import com.example.domain.prayer.DailyPrayerSchedule
import com.example.domain.prayer.HijriCalendar
import com.example.domain.prayer.HijriDateInfo
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerTimeEntry
import com.example.domain.prayer.PrayerType
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class PrayerWidget : GlanceAppWidget() {

  override val sizeMode =
    SizeMode.Responsive(
      setOf(
        DpSize(140.dp, 80.dp),
        DpSize(240.dp, 110.dp),
        DpSize(280.dp, 200.dp),
      )
    )

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val prefs = UserPreferencesRepository(context).currentPreferences()
    val systemDark =
      (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val colors = WidgetThemeColors.resolve(prefs, systemDark)
    val zone = runCatching { ZoneId.of(prefs.activeTimeZoneId) }.getOrElse { ZoneId.systemDefault() }
    val now = ZonedDateTime.now(zone)
    val (schedule, nextPrayer) =
      PrayerCalculator.nextPrayerAcrossDays(
        now = now,
        latitude = prefs.activeLatitude,
        longitude = prefs.activeLongitude,
        zoneId = zone,
        cityName = prefs.activeCityName,
        method = prefs.calculationMethod,
        madhab = prefs.asrMadhab,
      )
    val hijri = HijriCalendar.fromLocalDate(now.toLocalDate())

    provideContent {
      PrayerWidgetContent(
        colors = colors,
        schedule = schedule,
        nextPrayer = nextPrayer,
        hijri = hijri,
        textScale = prefs.widgetTextScale,
      )
    }
  }
}

@Composable
private fun PrayerWidgetContent(
  colors: WidgetPaletteColors,
  schedule: DailyPrayerSchedule,
  nextPrayer: PrayerTimeEntry,
  hijri: HijriDateInfo,
  textScale: Float,
) {
  val size = LocalSize.current
  val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
  val shortFormatter = DateTimeFormatter.ofPattern("h:mm a")

  Box(
    modifier =
      GlanceModifier.fillMaxSize()
        .cornerRadius(22.dp)
        .background(colors.background)
        .clickable(actionStartActivity<MainActivity>())
        .padding(12.dp)
  ) {
    when {
      // Compact 2x1 widget
      size.width < 220.dp && size.height < 140.dp -> {
        Column(
          modifier = GlanceModifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = schedule.cityName,
            style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (11f * textScale).sp),
            maxLines = 1,
          )
          Spacer(GlanceModifier.height(2.dp))
          Text(
            text = nextPrayer.type.arabicName,
            style =
              TextStyle(
                color = ColorProvider(colors.accent),
                fontSize = (16f * textScale).sp,
                fontWeight = FontWeight.Bold,
              ),
          )
          Text(
            text = nextPrayer.time.format(timeFormatter),
            style =
              TextStyle(
                color = ColorProvider(colors.onSurface),
                fontSize = (18f * textScale).sp,
                fontWeight = FontWeight.Bold,
              ),
          )
        }
      }

      // Large 4x4 widget — Full daily timetable
      size.height >= 175.dp -> {
        Column(modifier = GlanceModifier.fillMaxSize()) {
          Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
              Text(
                text = "${schedule.cityName} • ${hijri.shortArabic}",
                style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (11f * textScale).sp),
                maxLines = 1,
              )
              Text(
                text = "القادمة: ${nextPrayer.type.arabicName} • ${nextPrayer.time.format(timeFormatter)}",
                style =
                  TextStyle(
                    color = ColorProvider(colors.accent),
                    fontSize = (15f * textScale).sp,
                    fontWeight = FontWeight.Bold,
                  ),
                maxLines = 1,
              )
            }
            Box(
              modifier =
                GlanceModifier.cornerRadius(10.dp)
                  .background(colors.secondarySurface)
                  .clickable(actionStartActivity<WidgetConfigActivity>())
                  .padding(horizontal = 7.dp, vertical = 5.dp),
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
            Spacer(GlanceModifier.width(4.dp))
            Box(
              modifier =
                GlanceModifier.cornerRadius(10.dp)
                  .background(colors.secondarySurface)
                  .clickable(actionRunCallback<RefreshPrayerWidgetAction>())
                  .padding(horizontal = 8.dp, vertical = 5.dp),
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

          Spacer(GlanceModifier.height(8.dp))

          val topRow = schedule.entries.take(3)
          val bottomRow = schedule.entries.drop(3)

          PrayerRowGrid(topRow, nextPrayer.type, colors, shortFormatter, textScale)
          Spacer(GlanceModifier.height(6.dp))
          PrayerRowGrid(bottomRow, nextPrayer.type, colors, shortFormatter, textScale)
        }
      }

      // Medium 4x2 widget — Next prayer banner + 3 upcoming
      else -> {
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
          Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
              Text(
                text = "${schedule.cityName} • ${hijri.shortArabic}",
                style = TextStyle(color = ColorProvider(colors.mutedText), fontSize = (11f * textScale).sp),
                maxLines = 1,
              )
              Text(
                text = "الصلاة القادمة: ${nextPrayer.type.arabicName}",
                style =
                  TextStyle(
                    color = ColorProvider(colors.onSurface),
                    fontSize = (14f * textScale).sp,
                    fontWeight = FontWeight.Bold,
                  ),
              )
            }
            Box(
              modifier =
                GlanceModifier.cornerRadius(12.dp)
                  .background(colors.highlightContainer)
                  .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Text(
                text = nextPrayer.time.format(timeFormatter),
                style =
                  TextStyle(
                    color = ColorProvider(colors.onHighlight),
                    fontSize = (13f * textScale).sp,
                    fontWeight = FontWeight.Bold,
                  ),
              )
            }
          }

          Spacer(GlanceModifier.height(8.dp))

          val obligatory = schedule.entries.filter { it.isObligatoryPrayer }
          Row(modifier = GlanceModifier.fillMaxWidth()) {
            obligatory.forEachIndexed { idx, entry ->
              val isNext = entry.type == nextPrayer.type
              Box(
                modifier =
                  GlanceModifier.defaultWeight()
                    .cornerRadius(10.dp)
                    .background(if (isNext) colors.highlightContainer else colors.secondarySurface)
                    .padding(vertical = 5.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = entry.type.arabicName,
                    style =
                      TextStyle(
                        color = ColorProvider(if (isNext) colors.onHighlight else colors.mutedText),
                        fontSize = (10f * textScale).sp,
                        textAlign = TextAlign.Center,
                      ),
                    maxLines = 1,
                  )
                  Text(
                    text = entry.time.format(shortFormatter),
                    style =
                      TextStyle(
                        color = ColorProvider(if (isNext) colors.onHighlight else colors.onSurface),
                        fontSize = (11f * textScale).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                      ),
                    maxLines = 1,
                  )
                }
              }
              if (idx != obligatory.lastIndex) {
                Spacer(GlanceModifier.width(4.dp))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PrayerRowGrid(
  entries: List<PrayerTimeEntry>,
  nextType: PrayerType,
  colors: WidgetPaletteColors,
  formatter: DateTimeFormatter,
  textScale: Float,
) {
  Row(modifier = GlanceModifier.fillMaxWidth()) {
    entries.forEachIndexed { idx, entry ->
      val isNext = entry.type == nextType
      Box(
        modifier =
          GlanceModifier.defaultWeight()
            .cornerRadius(12.dp)
            .background(if (isNext) colors.highlightContainer else colors.secondarySurface)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = entry.type.arabicName,
            style =
              TextStyle(
                color = ColorProvider(if (isNext) colors.onHighlight else colors.mutedText),
                fontSize = (11f * textScale).sp,
              ),
            maxLines = 1,
          )
          Spacer(GlanceModifier.height(2.dp))
          Text(
            text = entry.time.format(formatter),
            style =
              TextStyle(
                color = ColorProvider(if (isNext) colors.onHighlight else colors.onSurface),
                fontSize = (13f * textScale).sp,
                fontWeight = FontWeight.Bold,
              ),
            maxLines = 1,
          )
        }
      }
      if (idx != entries.lastIndex) {
        Spacer(GlanceModifier.width(6.dp))
      }
    }
  }
}

class RefreshPrayerWidgetAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    WidgetRefresher.refreshAll(context)
  }
}

class PrayerWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = PrayerWidget()
}
