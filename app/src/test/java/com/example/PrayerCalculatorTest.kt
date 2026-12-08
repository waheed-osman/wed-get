package com.example

import com.example.data.CityCatalog
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.HijriCalendar
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class PrayerCalculatorTest {

  @Test
  fun makkahPrayerTimesAreStrictlyChronologicalAndReasonable() {
    val makkah = CityCatalog.findById("makkah")
    val date = LocalDate.of(2026, 6, 15)
    val schedule =
      PrayerCalculator.calculate(
        date = date,
        latitude = makkah.latitude,
        longitude = makkah.longitude,
        zoneId = ZoneId.of(makkah.timeZoneId),
        cityName = makkah.arabicName,
        method = makkah.defaultMethod,
        madhab = AsrMadhab.SHAFI,
      )

    assertEquals(6, schedule.entries.size)
    for (i in 0 until schedule.entries.lastIndex) {
      assertTrue(
        "Expected ${schedule.entries[i].type} before ${schedule.entries[i + 1].type}",
        schedule.entries[i].time.isBefore(schedule.entries[i + 1].time),
      )
    }

    val fajr = schedule.timeFor(PrayerType.FAJR)
    val dhuhr = schedule.timeFor(PrayerType.DHUHR)
    val maghrib = schedule.timeFor(PrayerType.MAGHRIB)
    assertTrue(fajr.hour in 3..5)
    assertTrue(dhuhr.hour in 11..13)
    assertTrue(maghrib.hour in 18..20)
  }

  @Test
  fun qiblaBearingFromCairoPointsSoutheastTowardMakkah() {
    val cairo = CityCatalog.findById("cairo")
    val bearing = PrayerCalculator.calculateQiblaBearing(cairo.latitude, cairo.longitude)
    assertTrue("Cairo Qibla should be ~136 deg, got $bearing", bearing in 125.0..145.0)
  }

  @Test
  fun hijriCalendarProducesValidArabicDate() {
    val hijri = HijriCalendar.fromLocalDate(LocalDate.of(2026, 3, 1))
    assertTrue(hijri.year >= 1447)
    assertTrue(hijri.day in 1..30)
    assertTrue(hijri.monthNameArabic.isNotBlank())
    assertTrue(hijri.formattedArabic.contains("هـ"))
  }
}
