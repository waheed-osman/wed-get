package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.TypedValue
import android.view.View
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

  override fun onAppWidgetOptionsChanged(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
    newOptions: Bundle,
  ) {
    super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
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
      val colors = WidgetThemeColors.resolve(prefs, systemDark)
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
      val configIntent =
        PendingIntent.getActivity(
          context,
          402,
          Intent(context, WidgetConfigActivity::class.java),
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val userScale = prefs.widgetTextScale

      for (widgetId in appWidgetIds) {
        val options = appWidgetManager.getAppWidgetOptions(widgetId)
        val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 220)
        val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)

        val isCompact = minWidthDp < 180 || minHeightDp < 90
        val isLarge = minHeightDp >= 165

        val clockSizeSp =
          (when {
            isCompact -> 24f
            isLarge -> 44f
            else -> 34f
          }) * userScale

        val subSizeSp =
          (when {
            isCompact -> 11f
            isLarge -> 15f
            else -> 13f
          }) * userScale

        val views = RemoteViews(context.packageName, R.layout.widget_clock_layout)
        views.setInt(R.id.clock_bg_image, "setColorFilter", colors.backgroundArgb)
        views.setTextColor(R.id.clock_time, colors.textArgb)
        views.setTextColor(R.id.clock_city_badge, colors.accentArgb)
        views.setTextColor(R.id.clock_color_btn, colors.accentArgb)
        views.setTextColor(R.id.clock_hijri_date, colors.mutedArgb)
        views.setTextColor(R.id.clock_next_prayer, colors.accentArgb)

        views.setTextViewTextSize(R.id.clock_time, TypedValue.COMPLEX_UNIT_SP, clockSizeSp)
        views.setTextViewTextSize(R.id.clock_city_badge, TypedValue.COMPLEX_UNIT_SP, subSizeSp)
        views.setTextViewTextSize(R.id.clock_color_btn, TypedValue.COMPLEX_UNIT_SP, (11f * userScale))
        views.setTextViewTextSize(R.id.clock_hijri_date, TypedValue.COMPLEX_UNIT_SP, subSizeSp)
        views.setTextViewTextSize(R.id.clock_next_prayer, TypedValue.COMPLEX_UNIT_SP, subSizeSp)

        views.setViewVisibility(
          R.id.clock_hijri_date,
          if (minHeightDp < 80) View.GONE else View.VISIBLE,
        )

        views.setTextViewText(R.id.clock_city_badge, prefs.activeCityName)
        views.setTextViewText(R.id.clock_hijri_date, hijri.formattedArabic)
        views.setTextViewText(
          R.id.clock_next_prayer,
          "القادمة: ${nextPrayer.type.arabicName} • ${nextPrayer.time.format(timeFormatter)}",
        )
        views.setOnClickPendingIntent(R.id.clock_widget_container, openIntent)
        views.setOnClickPendingIntent(R.id.clock_color_btn, configIntent)
        appWidgetManager.updateAppWidget(widgetId, views)
      }
    }
  }
}
