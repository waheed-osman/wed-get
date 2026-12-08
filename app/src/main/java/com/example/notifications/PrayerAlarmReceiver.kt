package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.UserPreferencesRepository
import com.example.widgets.WidgetRefresher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val prayerName = intent.getStringExtra(PrayerNotificationManager.EXTRA_PRAYER_NAME) ?: "الصلاة"
    val cityName = intent.getStringExtra(PrayerNotificationManager.EXTRA_CITY_NAME) ?: "مكة المكرمة"
    val prayerTime = intent.getStringExtra(PrayerNotificationManager.EXTRA_PRAYER_TIME) ?: ""

    PrayerNotificationManager.showPrayerNotification(
      context = context,
      prayerName = prayerName,
      cityName = cityName,
      formattedTime = prayerTime,
    )

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = UserPreferencesRepository(context)
        val prefs = repo.currentPreferences()
        PrayerNotificationManager.scheduleUpcomingPrayers(context, prefs)
        WidgetRefresher.refreshAll(context)
      } finally {
        pendingResult.finish()
      }
    }
  }
}
