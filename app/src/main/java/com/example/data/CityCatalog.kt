package com.example.data

import com.example.domain.prayer.CalculationMethod
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class OfflineCity(
  val id: String,
  val arabicName: String,
  val countryArabic: String,
  val latitude: Double,
  val longitude: Double,
  val timeZoneId: String,
  val defaultMethod: CalculationMethod,
)

object CityCatalog {
  val cities: List<OfflineCity> =
    listOf(
      OfflineCity("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
      OfflineCity("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6111, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
      OfflineCity("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
      OfflineCity("jeddah", "جدة", "السعودية", 21.5433, 39.1728, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
      OfflineCity("dammam", "الدمام", "السعودية", 26.4207, 50.0888, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
      OfflineCity("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPTIAN),
      OfflineCity("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPTIAN),
      OfflineCity("dubai", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.GULF),
      OfflineCity("abudhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai", CalculationMethod.GULF),
      OfflineCity("doha", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar", CalculationMethod.GULF),
      OfflineCity("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait", CalculationMethod.GULF),
      OfflineCity("manama", "المنامة", "البحرين", 26.2285, 50.5860, "Asia/Bahrain", CalculationMethod.GULF),
      OfflineCity("muscat", "مسقط", "عُمان", 23.5880, 58.3829, "Asia/Muscat", CalculationMethod.GULF),
      OfflineCity("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.MWL),
      OfflineCity("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", CalculationMethod.MWL),
      OfflineCity("beirut", "بيروت", "لبنان", 33.8938, 35.5018, "Asia/Beirut", CalculationMethod.MWL),
      OfflineCity("damascus", "دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus", CalculationMethod.MWL),
      OfflineCity("baghdad", "بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad", CalculationMethod.MWL),
      OfflineCity("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, "Asia/Aden", CalculationMethod.UMM_AL_QURA),
      OfflineCity("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, "Africa/Khartoum", CalculationMethod.EGYPTIAN),
      OfflineCity("tunis", "تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis", CalculationMethod.MWL),
      OfflineCity("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers", CalculationMethod.MWL),
      OfflineCity("rabat", "الرباط", "المغرب", 34.0209, -6.8416, "Africa/Casablanca", CalculationMethod.MWL),
      OfflineCity("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca", CalculationMethod.MWL),
      OfflineCity("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.MWL),
      OfflineCity("kualalumpur", "كوالالمبور", "ماليزيا", 3.1390, 101.6869, "Asia/Kuala_Lumpur", CalculationMethod.MWL),
      OfflineCity("jakarta", "جاكرتا", "إندونيسيا", -6.2088, 106.8456, "Asia/Jakarta", CalculationMethod.MWL),
      OfflineCity("london", "لندن", "بريطانيا", 51.5074, -0.1278, "Europe/London", CalculationMethod.MWL),
      OfflineCity("paris", "باريس", "فرنسا", 48.8566, 2.3522, "Europe/Paris", CalculationMethod.MWL),
      OfflineCity("newyork", "نيويورك", "أمريكا", 40.7128, -74.0060, "America/New_York", CalculationMethod.ISNA),
    )

  fun findById(id: String): OfflineCity = cities.firstOrNull { it.id == id } ?: cities.first()

  fun nearestCity(lat: Double, lng: Double): OfflineCity {
    return cities.minBy { haversineKm(lat, lng, it.latitude, it.longitude) }
  }

  private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a =
      sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
  }
}
