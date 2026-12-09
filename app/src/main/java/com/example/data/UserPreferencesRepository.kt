package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.CalculationMethod
import com.example.domain.prayer.PrayerType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

val Context.noorDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_widget_prefs")

enum class AppThemePalette(val arabicName: String) {
  ANDALUSIAN_EMERALD("الزمرد الأندلسي"),
  ROYAL_MIDNIGHT("الليل الملكي"),
  DESERT_AMBER("الرمال الذهبية"),
  TURQUOISE_PEARL("اللؤلؤ الفيروزي"),
  DAMASCUS_PLUM("العنبر الدمشقي"),
  DYNAMIC_SYSTEM("ألوان النظام"),
  CUSTOM_COLORS("ألوان مخصصة"),
}

enum class ThemeMode(val arabicName: String) {
  SYSTEM("تلقائي"),
  LIGHT("نهاري"),
  DARK("ليلي"),
}

enum class FloatingClockStyle(val arabicName: String) {
  DIGITAL_GLASS("رقمية زجاجية"),
  ANALOG_ANDALUS("عقارب أندلسية"),
  MINIMAL_CRESCENT("هلالية هادئة"),
  PRAYER_COUNTDOWN("العد التنازلي للصلاة"),
}

enum class WidgetSizePreset(val arabicLabel: String, val dimensionsLabel: String) {
  COMPACT("صغير", "2×1"),
  MEDIUM("متوسط", "4×2"),
  LARGE("كبير شامل", "4×4"),
}

enum class FloatingWidgetKind(val arabicName: String) {
  CLOCK("ساعة عائمة"),
  PRAYER("ويدجت الصلاة"),
  DHIKR("ويدجت الذكر"),
  TASBIH("مسبحة عائمة"),
  CUSTOM_TEXT("جملتي العائمة"),
}

data class CustomWidgetPhrase(
  val id: String,
  val title: String,
  val body: String,
)

data class UserPreferencesState(
  val palette: AppThemePalette = AppThemePalette.ANDALUSIAN_EMERALD,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val customPrimaryArgb: Long = 0xFF155E63L,
  val customAccentArgb: Long = 0xFFD4AF37L,
  val useCustomWidgetColors: Boolean = false,
  val customWidgetBgArgb: Long = 0xFF0A2E24L,
  val customWidgetTextArgb: Long = 0xFFFBF8F1L,
  val appFontScale: Float = 1.0f,
  val selectedCityId: String = "makkah",
  val customCityName: String? = null,
  val customLatitude: Double? = null,
  val customLongitude: Double? = null,
  val customTimeZoneId: String? = null,
  val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
  val asrMadhab: AsrMadhab = AsrMadhab.SHAFI,
  val notificationsEnabled: Boolean = true,
  val notifyFajr: Boolean = true,
  val notifyDhuhr: Boolean = true,
  val notifyAsr: Boolean = true,
  val notifyMaghrib: Boolean = true,
  val notifyIsha: Boolean = true,
  val tasbihCount: Int = 0,
  val tasbihTarget: Int = 33,
  val tasbihTotalLifetime: Long = 0L,
  val tasbihPhraseIndex: Int = 0,
  val widgetDhikrIndex: Int = 0,
  val widgetPinnedAyahText: String? = null,
  val widgetPinnedAyahRef: String? = null,
  val widgetSizePreview: WidgetSizePreset = WidgetSizePreset.MEDIUM,
  val widgetTextScale: Float = 1.0f,
  val floatingClockStyle: FloatingClockStyle = FloatingClockStyle.DIGITAL_GLASS,
  val floatingWidgetKind: FloatingWidgetKind = FloatingWidgetKind.CLOCK,
  val floatingWidgetScale: Float = 1.0f,
  val quranFontSizeSp: Float = 22f,
  val bookmarkedSurahIds: Set<Int> = emptySet(),
  val customPhrases: List<CustomWidgetPhrase> = defaultCustomPhrases(),
  val activeCustomPhraseId: String = "starter_1",
) {
  val activeCity: OfflineCity
    get() = CityCatalog.findById(selectedCityId)

  val activeCityName: String
    get() = customCityName ?: activeCity.arabicName

  val activeLatitude: Double
    get() = customLatitude ?: activeCity.latitude

  val activeLongitude: Double
    get() = customLongitude ?: activeCity.longitude

  val activeTimeZoneId: String
    get() = customTimeZoneId ?: activeCity.timeZoneId

  val activeCustomPhrase: CustomWidgetPhrase
    get() =
      customPhrases.firstOrNull { it.id == activeCustomPhraseId }
        ?: customPhrases.firstOrNull()
        ?: CustomWidgetPhrase(
          id = "starter_1",
          title = "رسالتي اليومية",
          body = "اللهم بارك لنا في يومنا واكتب لنا الخير حيث كان",
        )

  fun isPrayerNotificationEnabled(type: PrayerType): Boolean {
    if (!notificationsEnabled) return false
    return when (type) {
      PrayerType.FAJR -> notifyFajr
      PrayerType.SUNRISE -> false
      PrayerType.DHUHR -> notifyDhuhr
      PrayerType.ASR -> notifyAsr
      PrayerType.MAGHRIB -> notifyMaghrib
      PrayerType.ISHA -> notifyIsha
    }
  }

  companion object {
    fun defaultCustomPhrases(): List<CustomWidgetPhrase> =
      listOf(
        CustomWidgetPhrase(
          id = "starter_1",
          title = "رسالتي اليومية",
          body = "اللهم بارك لنا في يومنا واكتب لنا الخير حيث كان",
        ),
        CustomWidgetPhrase(
          id = "starter_2",
          title = "تذكير بالذكر",
          body = "ألا بذكر الله تطمئن القلوب",
        ),
        CustomWidgetPhrase(
          id = "starter_3",
          title = "دعاء مختار",
          body = "يا حي يا قيوم برحمتك أستغيث أصلح لي شأني كله",
        ),
      )
  }
}

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val PALETTE = stringPreferencesKey("palette")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val CUSTOM_PRIMARY_ARGB = longPreferencesKey("custom_primary_argb")
    val CUSTOM_ACCENT_ARGB = longPreferencesKey("custom_accent_argb")
    val USE_CUSTOM_WIDGET_COLORS = booleanPreferencesKey("use_custom_widget_colors")
    val CUSTOM_WIDGET_BG_ARGB = longPreferencesKey("custom_widget_bg_argb")
    val CUSTOM_WIDGET_TEXT_ARGB = longPreferencesKey("custom_widget_text_argb")
    val APP_FONT_SCALE = floatPreferencesKey("app_font_scale")
    val CITY_ID = stringPreferencesKey("city_id")
    val CUSTOM_CITY_NAME = stringPreferencesKey("custom_city_name")
    val CUSTOM_LAT = doublePreferencesKey("custom_lat")
    val CUSTOM_LNG = doublePreferencesKey("custom_lng")
    val CUSTOM_TZ = stringPreferencesKey("custom_tz")
    val CALC_METHOD = stringPreferencesKey("calc_method")
    val ASR_MADHAB = stringPreferencesKey("asr_madhab")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val NOTIFY_FAJR = booleanPreferencesKey("notify_fajr")
    val NOTIFY_DHUHR = booleanPreferencesKey("notify_dhuhr")
    val NOTIFY_ASR = booleanPreferencesKey("notify_asr")
    val NOTIFY_MAGHRIB = booleanPreferencesKey("notify_maghrib")
    val NOTIFY_ISHA = booleanPreferencesKey("notify_isha")
    val TASBIH_COUNT = intPreferencesKey("tasbih_count")
    val TASBIH_TARGET = intPreferencesKey("tasbih_target")
    val TASBIH_LIFETIME = longPreferencesKey("tasbih_lifetime")
    val TASBIH_PHRASE_INDEX = intPreferencesKey("tasbih_phrase_index")
    val WIDGET_DHIKR_INDEX = intPreferencesKey("widget_dhikr_index")
    val WIDGET_PINNED_AYAH_TEXT = stringPreferencesKey("widget_pinned_ayah_text")
    val WIDGET_PINNED_AYAH_REF = stringPreferencesKey("widget_pinned_ayah_ref")
    val WIDGET_SIZE_PREVIEW = stringPreferencesKey("widget_size_preview")
    val WIDGET_TEXT_SCALE = floatPreferencesKey("widget_text_scale")
    val FLOATING_CLOCK_STYLE = stringPreferencesKey("floating_clock_style")
    val FLOATING_WIDGET_KIND = stringPreferencesKey("floating_widget_kind")
    val FLOATING_WIDGET_SCALE = floatPreferencesKey("floating_widget_scale")
    val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
    val BOOKMARKED_SURAHS = stringPreferencesKey("bookmarked_surahs")
    val CUSTOM_PHRASES_JSON = stringPreferencesKey("custom_phrases_json")
    val ACTIVE_CUSTOM_PHRASE_ID = stringPreferencesKey("active_custom_phrase_id")
  }

  val preferencesFlow: Flow<UserPreferencesState> =
    context.noorDataStore.data.map { prefs -> mapFromPreferences(prefs) }

  suspend fun currentPreferences(): UserPreferencesState {
    return mapFromPreferences(context.noorDataStore.data.first())
  }

  private fun mapFromPreferences(prefs: Preferences): UserPreferencesState {
    val palette =
      prefs[Keys.PALETTE]?.let { runCatching { AppThemePalette.valueOf(it) }.getOrNull() }
        ?: AppThemePalette.ANDALUSIAN_EMERALD
    val themeMode =
      prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
        ?: ThemeMode.SYSTEM
    val cityId = prefs[Keys.CITY_ID] ?: "makkah"
    val defaultMethod = CityCatalog.findById(cityId).defaultMethod
    val method =
      prefs[Keys.CALC_METHOD]?.let { runCatching { CalculationMethod.valueOf(it) }.getOrNull() }
        ?: defaultMethod
    val madhab =
      prefs[Keys.ASR_MADHAB]?.let { runCatching { AsrMadhab.valueOf(it) }.getOrNull() }
        ?: AsrMadhab.SHAFI
    val sizePreview =
      prefs[Keys.WIDGET_SIZE_PREVIEW]?.let {
        runCatching { WidgetSizePreset.valueOf(it) }.getOrNull()
      } ?: WidgetSizePreset.MEDIUM
    val clockStyle =
      prefs[Keys.FLOATING_CLOCK_STYLE]?.let {
        runCatching { FloatingClockStyle.valueOf(it) }.getOrNull()
      } ?: FloatingClockStyle.DIGITAL_GLASS
    val floatingKind =
      prefs[Keys.FLOATING_WIDGET_KIND]?.let {
        runCatching { FloatingWidgetKind.valueOf(it) }.getOrNull()
      } ?: FloatingWidgetKind.CLOCK

    val bookmarks =
      prefs[Keys.BOOKMARKED_SURAHS]
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull() }
        ?.toSet()
        ?: emptySet()

    val phrases =
      prefs[Keys.CUSTOM_PHRASES_JSON]?.let { decodePhrases(it) }
        ?: UserPreferencesState.defaultCustomPhrases()

    val activePhraseId =
      prefs[Keys.ACTIVE_CUSTOM_PHRASE_ID]
        ?: phrases.firstOrNull()?.id
        ?: "starter_1"

    return UserPreferencesState(
      palette = palette,
      themeMode = themeMode,
      customPrimaryArgb = prefs[Keys.CUSTOM_PRIMARY_ARGB] ?: 0xFF155E63L,
      customAccentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB] ?: 0xFFD4AF37L,
      useCustomWidgetColors = prefs[Keys.USE_CUSTOM_WIDGET_COLORS] ?: false,
      customWidgetBgArgb = prefs[Keys.CUSTOM_WIDGET_BG_ARGB] ?: 0xFF0A2E24L,
      customWidgetTextArgb = prefs[Keys.CUSTOM_WIDGET_TEXT_ARGB] ?: 0xFFFBF8F1L,
      appFontScale = (prefs[Keys.APP_FONT_SCALE] ?: 1.0f).coerceIn(0.88f, 1.2f),
      selectedCityId = cityId,
      customCityName = prefs[Keys.CUSTOM_CITY_NAME],
      customLatitude = prefs[Keys.CUSTOM_LAT],
      customLongitude = prefs[Keys.CUSTOM_LNG],
      customTimeZoneId = prefs[Keys.CUSTOM_TZ],
      calculationMethod = method,
      asrMadhab = madhab,
      notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
      notifyFajr = prefs[Keys.NOTIFY_FAJR] ?: true,
      notifyDhuhr = prefs[Keys.NOTIFY_DHUHR] ?: true,
      notifyAsr = prefs[Keys.NOTIFY_ASR] ?: true,
      notifyMaghrib = prefs[Keys.NOTIFY_MAGHRIB] ?: true,
      notifyIsha = prefs[Keys.NOTIFY_ISHA] ?: true,
      tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
      tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
      tasbihTotalLifetime = prefs[Keys.TASBIH_LIFETIME] ?: 0L,
      tasbihPhraseIndex = prefs[Keys.TASBIH_PHRASE_INDEX] ?: 0,
      widgetDhikrIndex = prefs[Keys.WIDGET_DHIKR_INDEX] ?: 0,
      widgetPinnedAyahText = prefs[Keys.WIDGET_PINNED_AYAH_TEXT],
      widgetPinnedAyahRef = prefs[Keys.WIDGET_PINNED_AYAH_REF],
      widgetSizePreview = sizePreview,
      widgetTextScale = (prefs[Keys.WIDGET_TEXT_SCALE] ?: 1.0f).coerceIn(0.8f, 1.35f),
      floatingClockStyle = clockStyle,
      floatingWidgetKind = floatingKind,
      floatingWidgetScale = (prefs[Keys.FLOATING_WIDGET_SCALE] ?: 1.0f).coerceIn(0.8f, 1.35f),
      quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 22f,
      bookmarkedSurahIds = bookmarks,
      customPhrases = phrases,
      activeCustomPhraseId = activePhraseId,
    )
  }

  private fun decodePhrases(rawJson: String): List<CustomWidgetPhrase> {
    return runCatching {
      val arr = JSONArray(rawJson)
      val list = ArrayList<CustomWidgetPhrase>(arr.length())
      for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        val id = obj.optString("id")
        val title = obj.optString("title")
        val body = obj.optString("body")
        if (id.isNotBlank() && body.isNotBlank()) {
          list.add(CustomWidgetPhrase(id = id, title = title, body = body))
        }
      }
      list
    }.getOrElse { UserPreferencesState.defaultCustomPhrases() }
  }

  private fun encodePhrases(phrases: List<CustomWidgetPhrase>): String {
    val arr = JSONArray()
    phrases.forEach { phrase ->
      val obj = JSONObject()
      obj.put("id", phrase.id)
      obj.put("title", phrase.title)
      obj.put("body", phrase.body)
      arr.put(obj)
    }
    return arr.toString()
  }

  suspend fun setPalette(palette: AppThemePalette) {
    context.noorDataStore.edit { it[Keys.PALETTE] = palette.name }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.noorDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setCustomThemeColors(primaryArgb: Long, accentArgb: Long) {
    context.noorDataStore.edit { prefs ->
      prefs[Keys.CUSTOM_PRIMARY_ARGB] = primaryArgb
      prefs[Keys.CUSTOM_ACCENT_ARGB] = accentArgb
      prefs[Keys.PALETTE] = AppThemePalette.CUSTOM_COLORS.name
    }
  }

  suspend fun setUseCustomWidgetColors(enabled: Boolean) {
    context.noorDataStore.edit { it[Keys.USE_CUSTOM_WIDGET_COLORS] = enabled }
  }

  suspend fun setCustomWidgetColors(bgArgb: Long, textArgb: Long) {
    context.noorDataStore.edit { prefs ->
      prefs[Keys.CUSTOM_WIDGET_BG_ARGB] = bgArgb
      prefs[Keys.CUSTOM_WIDGET_TEXT_ARGB] = textArgb
      prefs[Keys.USE_CUSTOM_WIDGET_COLORS] = true
    }
  }

  suspend fun setAppFontScale(scale: Float) {
    context.noorDataStore.edit { it[Keys.APP_FONT_SCALE] = scale.coerceIn(0.88f, 1.2f) }
  }

  suspend fun saveAndSelectCustomPhrase(
    title: String,
    body: String,
    editId: String? = null,
  ): CustomWidgetPhrase {
    val cleanBody = body.trim()
    val cleanTitle = title.trim().ifBlank { "كلماتي" }
    var saved = CustomWidgetPhrase(id = editId ?: UUID.randomUUID().toString(), title = cleanTitle, body = cleanBody)

    context.noorDataStore.edit { prefs ->
      val current =
        (prefs[Keys.CUSTOM_PHRASES_JSON]?.let { decodePhrases(it) }
          ?: UserPreferencesState.defaultCustomPhrases()).toMutableList()
      val existingIndex = if (editId != null) current.indexOfFirst { it.id == editId } else -1
      if (existingIndex >= 0) {
        saved = current[existingIndex].copy(title = cleanTitle, body = cleanBody)
        current[existingIndex] = saved
      } else {
        saved = CustomWidgetPhrase(id = UUID.randomUUID().toString(), title = cleanTitle, body = cleanBody)
        current.add(0, saved)
      }
      prefs[Keys.CUSTOM_PHRASES_JSON] = encodePhrases(current)
      prefs[Keys.ACTIVE_CUSTOM_PHRASE_ID] = saved.id
    }
    return saved
  }

  suspend fun selectCustomPhrase(phraseId: String) {
    context.noorDataStore.edit { it[Keys.ACTIVE_CUSTOM_PHRASE_ID] = phraseId }
  }

  suspend fun cycleCustomPhrase() {
    context.noorDataStore.edit { prefs ->
      val current =
        prefs[Keys.CUSTOM_PHRASES_JSON]?.let { decodePhrases(it) }
          ?: UserPreferencesState.defaultCustomPhrases()
      if (current.isEmpty()) return@edit
      val currentId = prefs[Keys.ACTIVE_CUSTOM_PHRASE_ID]
      val currentIdx = current.indexOfFirst { it.id == currentId }
      val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % current.size
      prefs[Keys.ACTIVE_CUSTOM_PHRASE_ID] = current[nextIdx].id
    }
  }

  suspend fun deleteCustomPhrase(phraseId: String) {
    context.noorDataStore.edit { prefs ->
      val current =
        (prefs[Keys.CUSTOM_PHRASES_JSON]?.let { decodePhrases(it) }
          ?: UserPreferencesState.defaultCustomPhrases()).toMutableList()
      if (current.size <= 1) return@edit
      current.removeAll { it.id == phraseId }
      prefs[Keys.CUSTOM_PHRASES_JSON] = encodePhrases(current)
      if (prefs[Keys.ACTIVE_CUSTOM_PHRASE_ID] == phraseId) {
        prefs[Keys.ACTIVE_CUSTOM_PHRASE_ID] = current.first().id
      }
    }
  }

  suspend fun selectCity(city: OfflineCity) {
    context.noorDataStore.edit { prefs ->
      prefs[Keys.CITY_ID] = city.id
      prefs.remove(Keys.CUSTOM_CITY_NAME)
      prefs.remove(Keys.CUSTOM_LAT)
      prefs.remove(Keys.CUSTOM_LNG)
      prefs.remove(Keys.CUSTOM_TZ)
      prefs[Keys.CALC_METHOD] = city.defaultMethod.name
    }
  }

  suspend fun setCustomLocation(
    name: String,
    lat: Double,
    lng: Double,
    timeZoneId: String,
    recommendedMethod: CalculationMethod? = null,
  ) {
    context.noorDataStore.edit { prefs ->
      prefs[Keys.CUSTOM_CITY_NAME] = name
      prefs[Keys.CUSTOM_LAT] = lat
      prefs[Keys.CUSTOM_LNG] = lng
      prefs[Keys.CUSTOM_TZ] = timeZoneId
      if (recommendedMethod != null) {
        prefs[Keys.CALC_METHOD] = recommendedMethod.name
      }
    }
  }

  suspend fun setCalculationMethod(method: CalculationMethod) {
    context.noorDataStore.edit { it[Keys.CALC_METHOD] = method.name }
  }

  suspend fun setAsrMadhab(madhab: AsrMadhab) {
    context.noorDataStore.edit { it[Keys.ASR_MADHAB] = madhab.name }
  }

  suspend fun setMasterNotifications(enabled: Boolean) {
    context.noorDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
  }

  suspend fun setPrayerNotification(type: PrayerType, enabled: Boolean) {
    context.noorDataStore.edit { prefs ->
      when (type) {
        PrayerType.FAJR -> prefs[Keys.NOTIFY_FAJR] = enabled
        PrayerType.DHUHR -> prefs[Keys.NOTIFY_DHUHR] = enabled
        PrayerType.ASR -> prefs[Keys.NOTIFY_ASR] = enabled
        PrayerType.MAGHRIB -> prefs[Keys.NOTIFY_MAGHRIB] = enabled
        PrayerType.ISHA -> prefs[Keys.NOTIFY_ISHA] = enabled
        PrayerType.SUNRISE -> Unit
      }
    }
  }

  suspend fun incrementTasbih(): UserPreferencesState {
    var updated = currentPreferences()
    context.noorDataStore.edit { prefs ->
      val target = prefs[Keys.TASBIH_TARGET] ?: 33
      val current = prefs[Keys.TASBIH_COUNT] ?: 0
      val nextCount = if (target > 0 && current >= target) 1 else current + 1
      val lifetime = (prefs[Keys.TASBIH_LIFETIME] ?: 0L) + 1L
      prefs[Keys.TASBIH_COUNT] = nextCount
      prefs[Keys.TASBIH_LIFETIME] = lifetime
      updated = mapFromPreferences(prefs)
    }
    return updated
  }

  suspend fun resetTasbih() {
    context.noorDataStore.edit { it[Keys.TASBIH_COUNT] = 0 }
  }

  suspend fun setTasbihTarget(target: Int) {
    context.noorDataStore.edit {
      it[Keys.TASBIH_TARGET] = target
      it[Keys.TASBIH_COUNT] = 0
    }
  }

  suspend fun setTasbihPhrase(index: Int) {
    val phrase = AdhkarRepository.tasbihPhrases[index.coerceIn(0, AdhkarRepository.tasbihPhrases.lastIndex)]
    context.noorDataStore.edit {
      it[Keys.TASBIH_PHRASE_INDEX] = index
      it[Keys.TASBIH_TARGET] = phrase.defaultTarget
      it[Keys.TASBIH_COUNT] = 0
    }
  }

  suspend fun cycleWidgetDhikr() {
    context.noorDataStore.edit { prefs ->
      prefs.remove(Keys.WIDGET_PINNED_AYAH_TEXT)
      prefs.remove(Keys.WIDGET_PINNED_AYAH_REF)
      val next = ((prefs[Keys.WIDGET_DHIKR_INDEX] ?: 0) + 1) % AdhkarRepository.widgetShortAdhkar.size
      prefs[Keys.WIDGET_DHIKR_INDEX] = next
    }
  }

  suspend fun pinAyahToWidget(text: String, reference: String) {
    context.noorDataStore.edit { prefs ->
      prefs[Keys.WIDGET_PINNED_AYAH_TEXT] = text
      prefs[Keys.WIDGET_PINNED_AYAH_REF] = reference
    }
  }

  suspend fun setWidgetSizePreview(preset: WidgetSizePreset) {
    context.noorDataStore.edit { it[Keys.WIDGET_SIZE_PREVIEW] = preset.name }
  }

  suspend fun setWidgetTextScale(scale: Float) {
    context.noorDataStore.edit { it[Keys.WIDGET_TEXT_SCALE] = scale.coerceIn(0.8f, 1.35f) }
  }

  suspend fun setFloatingClockStyle(style: FloatingClockStyle) {
    context.noorDataStore.edit { it[Keys.FLOATING_CLOCK_STYLE] = style.name }
  }

  suspend fun setFloatingWidgetKind(kind: FloatingWidgetKind) {
    context.noorDataStore.edit { it[Keys.FLOATING_WIDGET_KIND] = kind.name }
  }

  suspend fun setFloatingWidgetScale(scale: Float) {
    context.noorDataStore.edit { it[Keys.FLOATING_WIDGET_SCALE] = scale.coerceIn(0.8f, 1.35f) }
  }

  suspend fun setQuranFontSize(sizeSp: Float) {
    context.noorDataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(16f, 34f) }
  }

  suspend fun toggleBookmarkSurah(surahId: Int) {
    context.noorDataStore.edit { prefs ->
      val current =
        prefs[Keys.BOOKMARKED_SURAHS]
          ?.split(",")
          ?.mapNotNull { it.toIntOrNull() }
          ?.toMutableSet()
          ?: mutableSetOf()
      if (!current.add(surahId)) {
        current.remove(surahId)
      }
      prefs[Keys.BOOKMARKED_SURAHS] = current.joinToString(",")
    }
  }
}
