package com.example.domain.prayer

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class HijriDateInfo(
  val day: Int,
  val monthNumber: Int,
  val monthNameArabic: String,
  val year: Int,
  val weekdayArabic: String,
) {
  val formattedArabic: String
    get() = "$weekdayArabic $day $monthNameArabic $year هـ"

  val shortArabic: String
    get() = "$day $monthNameArabic $year هـ"
}

object HijriCalendar {
  private val hijriMonths =
    listOf(
      "محرم",
      "صفر",
      "ربيع الأول",
      "ربيع الآخر",
      "جمادى الأولى",
      "جمادى الآخرة",
      "رجب",
      "شعبان",
      "رمضان",
      "شوال",
      "ذو القعدة",
      "ذو الحجة",
    )

  private val arabicWeekdays =
    mapOf(
      1 to "الاثنين",
      2 to "الثلاثاء",
      3 to "الأربعاء",
      4 to "الخميس",
      5 to "الجمعة",
      6 to "السبت",
      7 to "الأحد",
    )

  fun fromLocalDate(date: LocalDate): HijriDateInfo {
    val hijrah = HijrahDate.from(date)
    val day = hijrah.get(ChronoField.DAY_OF_MONTH)
    val month = hijrah.get(ChronoField.MONTH_OF_YEAR)
    val year = hijrah.get(ChronoField.YEAR)
    val weekday = arabicWeekdays[date.dayOfWeek.value] ?: ""
    val monthName = hijriMonths.getOrElse(month - 1) { "" }
    return HijriDateInfo(
      day = day,
      monthNumber = month,
      monthNameArabic = monthName,
      year = year,
      weekdayArabic = weekday,
    )
  }
}
