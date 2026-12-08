package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.UserPreferencesRepository
import com.example.domain.prayer.HijriCalendar
import com.example.domain.prayer.PrayerCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class ClockWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        updateWidgets(context, appWidgetManager, appWidgetIds)
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

    suspend fun updateAll(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val ids = manager.getAppWidgetIds(ComponentName(context, ClockWidgetProvider::class.java))
      if (ids.isNotEmpty()) {
        updateWidgets(context, manager, ids)
      }
    }

    private suspend fun updateWidgets(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetIds: IntArray,
    ) {
      val prefs = UserPreferencesRepository(context).currentPreferences()
      val systemDark =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
          Configuration.UI_MODE_NIGHT_YES
      val colors = WidgetThemeColors.resolve(prefs.palette, prefs.themeMode, systemDark)
      val zone = runCatching { ZoneId.of(prefs.activeTimeZoneId) }.getOrElse { ZoneId.systemDefault() }
      val now = ZonedDateTime.now(zone)
      val hijri = HijriCalendar.fromLocalDate(now.toLocalDate())
      val (_, nextPrayer) =
        PrayerCalculator.nextPrayerAcrossDays(
          now = now,
          latitude = prefs.activeLatitude,
          longitude = prefs.activeLongitude,
          zoneId = zone,
          cityName = prefs.activeCityName,
          method = prefs.calculationMethod,
          madhab = prefs.asrMadhab,
        )

      val openIntent =
        PendingIntent.getActivity(
          context,
          401,
          Intent(context, MainActivity::class.java),
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      for (widgetId in appWidgetIds) {
        val views = RemoteViews(context.packageName, R.layout.widget_clock_layout)
        views.setInt(R.id.clock_bg_image, "setColorFilter", colors.backgroundArgb)
        views.setTextColor(R.id.clock_time, colors.textArgb)
        views.setTextColor(R.id.clock_city_badge, colors.accentArgb)
        views.setTextColor(R.id.clock_hijri_date, colors.mutedArgb)
        views.setTextColor(R.id.clock_next_prayer, colors.accentArgb)

        views.setTextViewText(R.id.clock_city_badge, prefs.activeCityName)
        views.setTextViewText(R.id.clock_hijri_date, hijri.formattedArabic)
        views.setTextViewText(
          R.id.clock_next_prayer,
          "الصلاة القادمة: ${nextPrayer.type.arabicName} • ${nextPrayer.time.format(timeFormatter)}",
        )
        views.setOnClickPendingIntent(R.id.clock_widget_container, openIntent)
        appWidgetManager.updateAppWidget(widgetId, views)
      }
    }
  }
}
