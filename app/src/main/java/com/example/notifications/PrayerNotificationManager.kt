package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.UserPreferencesState
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerType
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object PrayerNotificationManager {
  const val CHANNEL_ID = "noor_prayer_times_channel"
  const val EXTRA_PRAYER_NAME = "extra_prayer_name"
  const val EXTRA_CITY_NAME = "extra_city_name"
  const val EXTRA_PRAYER_TIME = "extra_prayer_time"

  private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(NotificationManager::class.java) ?: return
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel =
          NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_prayer_name),
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = context.getString(R.string.notification_channel_prayer_desc)
            enableVibration(true)
            setSound(
              RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
              null,
            )
          }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun scheduleUpcomingPrayers(context: Context, prefs: UserPreferencesState) {
    ensureChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

    // Cancel existing prayer alarms first
    PrayerType.entries.forEachIndexed { idx, _ ->
      cancelAlarm(context, alarmManager, 2000 + idx)
      cancelAlarm(context, alarmManager, 3000 + idx)
    }

    if (!prefs.notificationsEnabled) return

    val zone = runCatching { ZoneId.of(prefs.activeTimeZoneId) }.getOrElse { ZoneId.systemDefault() }
    val now = ZonedDateTime.now(zone)

    val todaySchedule =
      PrayerCalculator.calculate(
        date = now.toLocalDate(),
        latitude = prefs.activeLatitude,
        longitude = prefs.activeLongitude,
        zoneId = zone,
        cityName = prefs.activeCityName,
        method = prefs.calculationMethod,
        madhab = prefs.asrMadhab,
      )

    val tomorrowSchedule =
      PrayerCalculator.calculate(
        date = now.toLocalDate().plusDays(1),
        latitude = prefs.activeLatitude,
        longitude = prefs.activeLongitude,
        zoneId = zone,
        cityName = prefs.activeCityName,
        method = prefs.calculationMethod,
        madhab = prefs.asrMadhab,
      )

    todaySchedule.entries
      .filter { it.isObligatoryPrayer && prefs.isPrayerNotificationEnabled(it.type) && it.time.isAfter(now) }
      .forEach { entry ->
        scheduleAlarm(
          context = context,
          alarmManager = alarmManager,
          requestCode = 2000 + entry.type.ordinal,
          triggerMillis = entry.time.toInstant().toEpochMilli(),
          prayerName = entry.type.arabicName,
          cityName = prefs.activeCityName,
          formattedTime = entry.time.format(timeFormatter),
        )
      }

    tomorrowSchedule.entries
      .filter { it.isObligatoryPrayer && prefs.isPrayerNotificationEnabled(it.type) }
      .forEach { entry ->
        scheduleAlarm(
          context = context,
          alarmManager = alarmManager,
          requestCode = 3000 + entry.type.ordinal,
          triggerMillis = entry.time.toInstant().toEpochMilli(),
          prayerName = entry.type.arabicName,
          cityName = prefs.activeCityName,
          formattedTime = entry.time.format(timeFormatter),
        )
      }
  }

  private fun scheduleAlarm(
    context: Context,
    alarmManager: AlarmManager,
    requestCode: Int,
    triggerMillis: Long,
    prayerName: String,
    cityName: String,
    formattedTime: String,
  ) {
    val intent =
      Intent(context, PrayerAlarmReceiver::class.java).apply {
        putExtra(EXTRA_PRAYER_NAME, prayerName)
        putExtra(EXTRA_CITY_NAME, cityName)
        putExtra(EXTRA_PRAYER_TIME, formattedTime)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val canExact =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        alarmManager.canScheduleExactAlarms()
      } else {
        true
      }

    if (canExact) {
      alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
    } else {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
    }
  }

  private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
    val intent = Intent(context, PrayerAlarmReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  fun showPrayerNotification(
    context: Context,
    prayerName: String,
    cityName: String,
    formattedTime: String,
    isTest: Boolean = false,
  ) {
    ensureChannel(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }

    val openAppIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        101,
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val title =
      if (isTest) {
        "تنبيه تجريبي: صلاة $prayerName"
      } else {
        "حان الآن موعد صلاة $prayerName"
      }
    val body = "حسب التوقيت المحلي لمدينة $cityName ($formattedTime) • أقم صلاتك يرحمك الله"

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setAutoCancel(true)
        .setContentIntent(contentPendingIntent)
        .build()

    NotificationManagerCompat.from(context).notify(
      if (isTest) 999 else prayerName.hashCode(),
      notification,
    )
  }
}
