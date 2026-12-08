package com.example.domain.prayer

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerType(val arabicName: String) {
  FAJR("الفجر"),
  SUNRISE("الشروق"),
  DHUHR("الظهر"),
  ASR("العصر"),
  MAGHRIB("المغرب"),
  ISHA("العشاء"),
}

enum class CalculationMethod(
  val arabicName: String,
  val fajrAngle: Double,
  val ishaAngle: Double,
  val ishaMinutesAfterMaghrib: Int? = null,
) {
  UMM_AL_QURA("أم القرى (مكة المكرمة)", 18.5, 0.0, 90),
  EGYPTIAN("الهيئة المصرية العامة للمساحة", 19.5, 17.5),
  MWL("رابطة العالم الإسلامي", 18.0, 17.0),
  GULF("دول الخليج والكويت", 19.5, 0.0, 90),
  ISNA("أمريكا الشمالية (ISNA)", 15.0, 15.0),
  KARACHI("جامعة كراتشي", 18.0, 18.0),
}

enum class AsrMadhab(val arabicName: String, val shadowFactor: Int) {
  SHAFI("الجمهور (الشافعي والمالكي والحنبلي)", 1),
  HANAFI("المذهب الحنفي", 2),
}

data class PrayerTimeEntry(
  val type: PrayerType,
  val time: ZonedDateTime,
  val isObligatoryPrayer: Boolean,
)

data class DailyPrayerSchedule(
  val date: LocalDate,
  val cityName: String,
  val entries: List<PrayerTimeEntry>,
  val qiblaBearingDegrees: Double,
) {
  fun timeFor(type: PrayerType): ZonedDateTime = entries.first { it.type == type }.time

  fun nextPrayer(now: ZonedDateTime): PrayerTimeEntry? {
    return entries.firstOrNull { it.time.isAfter(now) }
  }
}

object PrayerCalculator {
  private const val KAABA_LAT = 21.422487
  private const val KAABA_LNG = 39.826206

  fun calculate(
    date: LocalDate,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
    cityName: String,
    method: CalculationMethod,
    madhab: AsrMadhab,
  ): DailyPrayerSchedule {
    val startOfDay = date.atStartOfDay(zoneId)
    val tzOffsetHours = startOfDay.offset.totalSeconds / 3600.0
    val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)

    val (declination, equationOfTime) = sunPosition(jd)

    val solarNoonHours = 12.0 + tzOffsetHours - (longitude / 15.0) - equationOfTime
    val dhuhrHours = solarNoonHours + (2.0 / 60.0) // 2 min safety margin after zenith

    val sunriseAngle = 0.833333
    val sunriseHours =
      solarNoonHours - hourAngle(latitude, declination, -sunriseAngle) / 15.0
    val maghribHours =
      solarNoonHours + hourAngle(latitude, declination, -sunriseAngle) / 15.0

    val fajrHours =
      solarNoonHours - hourAngle(latitude, declination, -method.fajrAngle) / 15.0

    val asrAltitude =
      radToDeg(
        atan(1.0 / (madhab.shadowFactor + tan(degToRad(abs(latitude - declination)))))
      )
    val asrHours = solarNoonHours + hourAngle(latitude, declination, asrAltitude) / 15.0

    val ishaHours =
      if (method.ishaMinutesAfterMaghrib != null) {
        maghribHours + (method.ishaMinutesAfterMaghrib / 60.0)
      } else {
        solarNoonHours + hourAngle(latitude, declination, -method.ishaAngle) / 15.0
      }

    val entries =
      listOf(
        PrayerTimeEntry(PrayerType.FAJR, hoursToZonedDateTime(date, zoneId, fajrHours), true),
        PrayerTimeEntry(
          PrayerType.SUNRISE,
          hoursToZonedDateTime(date, zoneId, sunriseHours),
          false,
        ),
        PrayerTimeEntry(PrayerType.DHUHR, hoursToZonedDateTime(date, zoneId, dhuhrHours), true),
        PrayerTimeEntry(PrayerType.ASR, hoursToZonedDateTime(date, zoneId, asrHours), true),
        PrayerTimeEntry(
          PrayerType.MAGHRIB,
          hoursToZonedDateTime(date, zoneId, maghribHours),
          true,
        ),
        PrayerTimeEntry(PrayerType.ISHA, hoursToZonedDateTime(date, zoneId, ishaHours), true),
      )

    return DailyPrayerSchedule(
      date = date,
      cityName = cityName,
      entries = entries,
      qiblaBearingDegrees = calculateQiblaBearing(latitude, longitude),
    )
  }

  fun nextPrayerAcrossDays(
    now: ZonedDateTime,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
    cityName: String,
    method: CalculationMethod,
    madhab: AsrMadhab,
  ): Pair<DailyPrayerSchedule, PrayerTimeEntry> {
    val todaySchedule =
      calculate(now.toLocalDate(), latitude, longitude, zoneId, cityName, method, madhab)
    val upcomingToday = todaySchedule.nextPrayer(now)
    if (upcomingToday != null) {
      return todaySchedule to upcomingToday
    }
    val tomorrowSchedule =
      calculate(
        now.toLocalDate().plusDays(1),
        latitude,
        longitude,
        zoneId,
        cityName,
        method,
        madhab,
      )
    return todaySchedule to tomorrowSchedule.entries.first()
  }

  fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
    val phiK = degToRad(KAABA_LAT)
    val lambdaK = degToRad(KAABA_LNG)
    val phi = degToRad(latitude)
    val lambda = degToRad(longitude)
    val dLambda = lambdaK - lambda
    val y = sin(dLambda)
    val x = cos(phi) * tan(phiK) - sin(phi) * cos(dLambda)
    val bearing = radToDeg(atan2(y, x))
    return (bearing + 360.0) % 360.0
  }

  private fun julianDate(year: Int, month: Int, day: Int): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2.0 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
  }

  private fun sunPosition(jd: Double): Pair<Double, Double> {
    val d = jd - 2451545.0
    val g = fixAngle(357.529 + 0.98560028 * d)
    val q = fixAngle(280.459 + 0.98564736 * d)
    val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))

    val e = 23.439 - 0.00000036 * d
    val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
    val eqt = q / 15.0 - fixHour(ra)
    val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
    return decl to eqt
  }

  private fun hourAngle(lat: Double, decl: Double, altitudeDeg: Double): Double {
    val cosH =
      (sin(degToRad(altitudeDeg)) - sin(degToRad(lat)) * sin(degToRad(decl))) /
        (cos(degToRad(lat)) * cos(degToRad(decl)))
    val clamped = cosH.coerceIn(-0.9999, 0.9999)
    return radToDeg(acos(clamped))
  }

  private fun hoursToZonedDateTime(
    date: LocalDate,
    zoneId: ZoneId,
    hours: Double,
  ): ZonedDateTime {
    val totalMinutes = kotlin.math.round(hours * 60.0).toLong()
    val startOfDayEpoch = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
    val targetMillis = startOfDayEpoch + totalMinutes * 60_000L
    return ZonedDateTime.ofInstant(Instant.ofEpochMilli(targetMillis), zoneId)
  }

  private fun degToRad(deg: Double): Double = deg * PI / 180.0
  private fun radToDeg(rad: Double): Double = rad * 180.0 / PI

  private fun fixAngle(a: Double): Double {
    var v = a % 360.0
    if (v < 0) v += 360.0
    return v
  }

  private fun fixHour(a: Double): Double {
    var v = a % 24.0
    if (v < 0) v += 24.0
    return v
  }
}
