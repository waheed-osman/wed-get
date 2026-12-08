package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.UserPreferencesRepository
import com.example.widgets.WidgetRefresher
import com.example.widgets.WidgetSyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val prefs = UserPreferencesRepository(context).currentPreferences()
        PrayerNotificationManager.scheduleUpcomingPrayers(context, prefs)
        WidgetRefresher.refreshAll(context)
        WidgetSyncWorker.schedulePeriodic(context)
      } finally {
        pendingResult.finish()
      }
    }
  }
}
