package com.example.widgets

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.UserPreferencesRepository
import com.example.notifications.PrayerNotificationManager
import java.util.concurrent.TimeUnit

object WidgetRefresher {
  suspend fun refreshAll(context: Context) {
    PrayerWidget().updateAll(context)
    DhikrWidget().updateAll(context)
    TasbihWidget().updateAll(context)
    CustomTextWidget().updateAll(context)
    ClockWidgetProvider.updateAll(context)
  }

  suspend fun refreshTasbih(context: Context) {
    TasbihWidget().updateAll(context)
  }

  suspend fun refreshCustomText(context: Context) {
    CustomTextWidget().updateAll(context)
  }
}

class WidgetSyncWorker(
  appContext: Context,
  params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

  override suspend fun doWork(): Result {
    val prefs = UserPreferencesRepository(applicationContext).currentPreferences()
    PrayerNotificationManager.scheduleUpcomingPrayers(applicationContext, prefs)
    WidgetRefresher.refreshAll(applicationContext)
    return Result.success()
  }

  companion object {
    private const val UNIQUE_WORK_NAME = "noor_widget_periodic_sync"

    fun schedulePeriodic(context: Context) {
      val request =
        PeriodicWorkRequestBuilder<WidgetSyncWorker>(15, TimeUnit.MINUTES)
          .build()
      WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork(
          UNIQUE_WORK_NAME,
          ExistingPeriodicWorkPolicy.KEEP,
          request,
        )
    }
  }
}
