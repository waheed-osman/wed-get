package com.example.ui

import android.Manifest
import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdhkarCategory
import com.example.data.AdhkarRepository
import com.example.data.AppThemePalette
import com.example.data.CityCatalog
import com.example.data.FloatingClockStyle
import com.example.data.FloatingWidgetKind
import com.example.data.OfflineCity
import com.example.data.QuranRepository
import com.example.data.QuranSurah
import com.example.data.ThemeMode
import com.example.data.UserPreferencesRepository
import com.example.data.UserPreferencesState
import com.example.data.WidgetSizePreset
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.CalculationMethod
import com.example.domain.prayer.DailyPrayerSchedule
import com.example.domain.prayer.HijriCalendar
import com.example.domain.prayer.HijriDateInfo
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerTimeEntry
import com.example.domain.prayer.PrayerType
import com.example.notifications.PrayerNotificationManager
import com.example.widgets.ClockWidgetProvider
import com.example.widgets.CustomTextWidgetReceiver
import com.example.widgets.DhikrWidgetReceiver
import com.example.widgets.PrayerWidgetReceiver
import com.example.widgets.TasbihWidgetReceiver
import com.example.widgets.WidgetRefresher
import com.example.widgets.WidgetSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.resume

enum class MainTab(val arabicTitle: String) {
  PRAYER("الصلاة"),
  QURAN("القرآن"),
  ADHKAR("الذكر"),
  WIDGETS("الويدجت"),
  SETTINGS("الإعدادات"),
}

enum class HomeWidgetKind(val arabicTitle: String, val subtitle: String) {
  PRAYER("ويدجت مواقيت الصلاة", "يعرض الصلاة القادمة أو الجدول الكامل بأحجام متعددة"),
  DHIKR("ويدجت آية وذكر", "آيات مختارة وأذكار يومية مع زر تحديث مباشر"),
  TASBIH("ويدجت المسبحة التفاعلية", "سبّح مباشرة من الشاشة الرئيسية مع حفظ العداد"),
  CLOCK("ويدجت الساعة الإسلامية", "ساعة رقمية حية مع التاريخ الهجري والصلاة القادمة"),
  CUSTOM_TEXT("ويدجت كلماتي المخصصة", "اكتب كلماتك أو أدعيتك الخاصة واعرضها مباشرة على شاشتك"),
}

data class NoorUiState(
  val prefs: UserPreferencesState = UserPreferencesState(),
  val activeTab: MainTab = MainTab.PRAYER,
  val now: ZonedDateTime = ZonedDateTime.now(),
  val schedule: DailyPrayerSchedule? = null,
  val nextPrayer: PrayerTimeEntry? = null,
  val countdownText: String = "00:00:00",
  val countdownProgress: Float = 0f,
  val hijriDate: HijriDateInfo = HijriCalendar.fromLocalDate(ZonedDateTime.now().toLocalDate()),
  val gregorianDateText: String = "",
  val selectedAdhkarCategory: AdhkarCategory = AdhkarCategory.MORNING,
  val adhkarProgress: Map<Int, Int> = emptyMap(),
  val selectedSurah: QuranSurah? = null,
  val quranSearchQuery: String = "",
  val isStandByClockOpen: Boolean = false,
  val isFloatingMiniClockEnabled: Boolean = false,
  val isDetectingGps: Boolean = false,
  val statusBannerMessage: String? = null,
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = UserPreferencesRepository(application)
  private val _uiState = MutableStateFlow(NoorUiState())
  val uiState: StateFlow<NoorUiState> = _uiState.asStateFlow()

  private val gregorianFormatter =
    DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ar"))

  init {
    WidgetSyncWorker.schedulePeriodic(application)

    viewModelScope.launch {
      repo.preferencesFlow.collect { prefs ->
        _uiState.update { current ->
          recomputePrayerSnapshot(current.copy(prefs = prefs))
        }
        PrayerNotificationManager.scheduleUpcomingPrayers(application, prefs)
      }
    }

    viewModelScope.launch {
      while (true) {
        _uiState.update { current -> recomputePrayerSnapshot(current) }
        delay(1000L)
      }
    }
  }

  private fun recomputePrayerSnapshot(state: NoorUiState): NoorUiState {
    val prefs = state.prefs
    val zone =
      runCatching { ZoneId.of(prefs.activeTimeZoneId) }.getOrElse { ZoneId.systemDefault() }
    val now = ZonedDateTime.now(zone)
    val (schedule, nextPrayer) =
      PrayerCalculator.nextPrayerAcrossDays(
        now = now,
        latitude = prefs.activeLatitude,
        longitude = prefs.activeLongitude,
        zoneId = zone,
        cityName = prefs.activeCityName,
        method = prefs.calculationMethod,
        madhab = prefs.asrMadhab,
      )

    val previousEntry =
      schedule.entries.lastOrNull { !it.time.isAfter(now) }
        ?: schedule.entries.first()

    val remaining = Duration.between(now, nextPrayer.time).coerceAtLeast(Duration.ZERO)
    val hours = remaining.toHours()
    val minutes = (remaining.toMinutes() % 60)
    val seconds = (remaining.seconds % 60)
    val countdown = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

    val totalSpanSeconds =
      Duration.between(previousEntry.time, nextPrayer.time).seconds.coerceAtLeast(1L)
    val elapsedSeconds =
      Duration.between(previousEntry.time, now).seconds.coerceIn(0L, totalSpanSeconds)
    val progress = (elapsedSeconds.toFloat() / totalSpanSeconds.toFloat()).coerceIn(0f, 1f)

    return state.copy(
      now = now,
      schedule = schedule,
      nextPrayer = nextPrayer,
      countdownText = countdown,
      countdownProgress = progress,
      hijriDate = HijriCalendar.fromLocalDate(now.toLocalDate()),
      gregorianDateText = now.toLocalDate().format(gregorianFormatter),
    )
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun setPalette(palette: AppThemePalette) {
    viewModelScope.launch {
      repo.setPalette(palette)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch {
      repo.setThemeMode(mode)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setCustomThemeColors(primaryArgb: Long, accentArgb: Long) {
    viewModelScope.launch {
      repo.setCustomThemeColors(primaryArgb, accentArgb)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setUseCustomWidgetColors(enabled: Boolean) {
    viewModelScope.launch {
      repo.setUseCustomWidgetColors(enabled)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setCustomWidgetColors(bgArgb: Long, textArgb: Long) {
    viewModelScope.launch {
      repo.setCustomWidgetColors(bgArgb, textArgb)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setAppFontScale(scale: Float) {
    viewModelScope.launch { repo.setAppFontScale(scale) }
  }

  fun saveCustomPhrase(title: String, body: String, editId: String? = null) {
    if (body.isBlank()) {
      postMessage("يرجى كتابة كلمة أو جملة أولاً")
      return
    }
    viewModelScope.launch {
      repo.saveAndSelectCustomPhrase(title = title, body = body, editId = editId)
      WidgetRefresher.refreshCustomText(getApplication())
      postMessage("تم حفظ الجملة وتحديث ويدجت «كلماتي المخصصة»")
    }
  }

  fun selectCustomPhrase(phraseId: String) {
    viewModelScope.launch {
      repo.selectCustomPhrase(phraseId)
      WidgetRefresher.refreshCustomText(getApplication())
    }
  }

  fun cycleCustomPhrase() {
    viewModelScope.launch {
      repo.cycleCustomPhrase()
      WidgetRefresher.refreshCustomText(getApplication())
    }
  }

  fun deleteCustomPhrase(phraseId: String) {
    viewModelScope.launch {
      repo.deleteCustomPhrase(phraseId)
      WidgetRefresher.refreshCustomText(getApplication())
      postMessage("تم حذف العبارة")
    }
  }

  fun selectCity(city: OfflineCity) {
    viewModelScope.launch {
      repo.selectCity(city)
      WidgetRefresher.refreshAll(getApplication())
      postMessage("تم تحديث المدينة إلى ${city.arabicName} وحساب المواقيت بدون إنترنت")
    }
  }

  fun detectOfflineGpsLocation() {
    if (_uiState.value.isDetectingGps) return
    val ctx = getApplication<Application>()
    val fineGranted =
      ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarseGranted =
      ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    if (!fineGranted && !coarseGranted) {
      postMessage("يرجى السماح بصلاحية الموقع الدقيق (GPS) لتحديد مكانك بدقة")
      return
    }
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (lm == null || !LocationManagerCompat.isLocationEnabled(lm)) {
      postMessage("خدمة الموقع (GPS) غير مفعلة في الهاتف — يرجى تفعيلها من شريط الإعدادات السريعة")
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isDetectingGps = true) }
      try {
        val location = resolveBestGpsLocation(ctx, lm, fineGranted)
        if (location == null) {
          postMessage("تعذر التقاط إشارة GPS حالياً — تأكد من تفعيل الموقع أو حاول في مكان مفتوح")
          return@launch
        }

        val nearest = CityCatalog.nearestCity(location.latitude, location.longitude)
        val geocodedCity = resolveCityNameOfflineOrGeocoder(ctx, location.latitude, location.longitude)
        val displayName = geocodedCity ?: "موقعي (${nearest.arabicName})"
        val tzId = ZoneId.systemDefault().id

        repo.setCustomLocation(
          name = displayName,
          lat = location.latitude,
          lng = location.longitude,
          timeZoneId = tzId,
          recommendedMethod = nearest.defaultMethod,
        )
        WidgetRefresher.refreshAll(ctx)
        val accMeters = location.accuracy.roundToInt().coerceAtLeast(1)
        postMessage(
          String.format(
            Locale.US,
            "تم تحديد موقعك بدقة GPS: %s (%.4f°, %.4f° • دقة ±%dم)",
            displayName,
            location.latitude,
            location.longitude,
            accMeters,
          )
        )
      } finally {
        _uiState.update { it.copy(isDetectingGps = false) }
      }
    }
  }

  @Suppress("MissingPermission")
  private suspend fun resolveBestGpsLocation(
    ctx: Context,
    lm: LocationManager,
    hasFinePermission: Boolean,
  ): Location? = coroutineScope {
    val enabledProviders = lm.getProviders(true)
    val nowMs = System.currentTimeMillis()

    // Only accept a very recent (<= 45s), high-accuracy (<= 35m) hardware GPS fix immediately
    if (hasFinePermission && enabledProviders.contains(LocationManager.GPS_PROVIDER)) {
      val recentGps = runCatching { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
      if (recentGps != null && (nowMs - recentGps.time) <= 45_000L && recentGps.accuracy <= 35f) {
        return@coroutineScope recentGps
      }
    }

    val gpsDeferred =
      if (hasFinePermission && enabledProviders.contains(LocationManager.GPS_PROVIDER)) {
        async { requestFreshProviderFix(ctx, lm, LocationManager.GPS_PROVIDER, 11_000L) }
      } else {
        null
      }

    val secondaryProvider =
      when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          enabledProviders.contains(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
        enabledProviders.contains(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> enabledProviders.firstOrNull { it != LocationManager.GPS_PROVIDER }
      }

    val secondaryDeferred =
      if (secondaryProvider != null) {
        async { requestFreshProviderFix(ctx, lm, secondaryProvider, 6_000L) }
      } else {
        null
      }

    val gpsFix = gpsDeferred?.await()
    val secondaryFix = secondaryDeferred?.await()

    val bestFresh =
      when {
        gpsFix != null && secondaryFix != null ->
          if (gpsFix.accuracy <= secondaryFix.accuracy + 25f) gpsFix else secondaryFix
        gpsFix != null -> gpsFix
        secondaryFix != null -> secondaryFix
        else -> null
      }
    if (bestFresh != null) return@coroutineScope bestFresh

    // Last-resort fallback to newest cached fix if active hardware fix timed out
    var fallback: Location? = null
    for (provider in enabledProviders) {
      val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
      if (fallback == null || loc.time > fallback.time) {
        fallback = loc
      }
    }
    return@coroutineScope fallback
  }

  @Suppress("MissingPermission")
  private suspend fun requestFreshProviderFix(
    ctx: Context,
    lm: LocationManager,
    provider: String,
    timeoutMs: Long,
  ): Location? =
    withTimeoutOrNull(timeoutMs) {
      suspendCancellableCoroutine<Location?> { cont ->
        val signal = CancellationSignal()
        cont.invokeOnCancellation { signal.cancel() }
        try {
          LocationManagerCompat.getCurrentLocation(
            lm,
            provider,
            signal,
            ContextCompat.getMainExecutor(ctx),
          ) { loc ->
            if (cont.isActive) cont.resume(loc)
          }
        } catch (_: Throwable) {
          if (cont.isActive) cont.resume(null)
        }
      }
    }

  private suspend fun resolveCityNameOfflineOrGeocoder(
    ctx: Context,
    lat: Double,
    lng: Double,
  ): String? =
    withContext(Dispatchers.IO) {
      if (!Geocoder.isPresent()) return@withContext null
      runCatching {
        val geocoder = Geocoder(ctx, Locale.forLanguageTag("ar"))
        @Suppress("DEPRECATION")
        val results = geocoder.getFromLocation(lat, lng, 1)
        val addr = results?.firstOrNull() ?: return@runCatching null
        val sub = addr.subLocality?.takeIf { it.isNotBlank() }
        val city = (addr.locality ?: addr.subAdminArea ?: addr.adminArea)?.takeIf { it.isNotBlank() }
        when {
          sub != null && city != null && !city.contains(sub) -> "$sub، $city"
          city != null -> city
          sub != null -> sub
          else -> null
        }
      }.getOrNull()?.takeIf { it.isNotBlank() }
    }

  fun setCalculationMethod(method: CalculationMethod) {
    viewModelScope.launch {
      repo.setCalculationMethod(method)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setAsrMadhab(madhab: AsrMadhab) {
    viewModelScope.launch {
      repo.setAsrMadhab(madhab)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setMasterNotifications(enabled: Boolean) {
    viewModelScope.launch { repo.setMasterNotifications(enabled) }
  }

  fun setPrayerNotification(type: PrayerType, enabled: Boolean) {
    viewModelScope.launch { repo.setPrayerNotification(type, enabled) }
  }

  fun sendTestNotification() {
    val state = _uiState.value
    val next = state.nextPrayer
    val formatter = DateTimeFormatter.ofPattern("hh:mm a")
    PrayerNotificationManager.showPrayerNotification(
      context = getApplication(),
      prayerName = next?.type?.arabicName ?: "العصر",
      cityName = state.prefs.activeCityName,
      formattedTime = next?.time?.format(formatter) ?: "03:30 م",
      isTest = true,
    )
    postMessage("تم إرسال إشعار تجربة محلي بدون إنترنت")
  }

  fun incrementTasbih() {
    viewModelScope.launch {
      repo.incrementTasbih()
      WidgetRefresher.refreshTasbih(getApplication())
    }
  }

  fun resetTasbih() {
    viewModelScope.launch {
      repo.resetTasbih()
      WidgetRefresher.refreshTasbih(getApplication())
    }
  }

  fun setTasbihTarget(target: Int) {
    viewModelScope.launch {
      repo.setTasbihTarget(target)
      WidgetRefresher.refreshTasbih(getApplication())
    }
  }

  fun setTasbihPhrase(index: Int) {
    viewModelScope.launch {
      repo.setTasbihPhrase(index)
      WidgetRefresher.refreshTasbih(getApplication())
    }
  }

  fun selectAdhkarCategory(category: AdhkarCategory) {
    _uiState.update { it.copy(selectedAdhkarCategory = category) }
  }

  fun tapDhikrItem(dhikrId: Int, targetCount: Int) {
    _uiState.update { state ->
      val currentDone = state.adhkarProgress[dhikrId] ?: 0
      val nextDone = if (currentDone < targetCount) currentDone + 1 else targetCount
      state.copy(adhkarProgress = state.adhkarProgress + (dhikrId to nextDone))
    }
  }

  fun resetDhikrCategory(category: AdhkarCategory) {
    val ids =
      AdhkarRepository.adhkarList.filter { it.category == category }.map { it.id }.toSet()
    _uiState.update { state ->
      state.copy(adhkarProgress = state.adhkarProgress - ids)
    }
  }

  fun openSurah(surah: QuranSurah?) {
    _uiState.update { it.copy(selectedSurah = surah) }
  }

  fun updateQuranSearch(query: String) {
    _uiState.update { it.copy(quranSearchQuery = query) }
  }

  fun setQuranFontSize(sizeSp: Float) {
    viewModelScope.launch { repo.setQuranFontSize(sizeSp) }
  }

  fun toggleBookmarkSurah(surahId: Int) {
    viewModelScope.launch { repo.toggleBookmarkSurah(surahId) }
  }

  fun pinAyahOrDhikrToWidget(text: String, reference: String) {
    viewModelScope.launch {
      repo.pinAyahToWidget(text, reference)
      WidgetRefresher.refreshAll(getApplication())
      postMessage("تم تثبيت النص في ويدجت «آية وذكر» على الشاشة الرئيسية")
    }
  }

  fun cycleWidgetDhikr() {
    viewModelScope.launch {
      repo.cycleWidgetDhikr()
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setWidgetSizePreview(preset: WidgetSizePreset) {
    viewModelScope.launch { repo.setWidgetSizePreview(preset) }
  }

  fun setWidgetTextScale(scale: Float) {
    viewModelScope.launch {
      repo.setWidgetTextScale(scale)
      WidgetRefresher.refreshAll(getApplication())
    }
  }

  fun setFloatingClockStyle(style: FloatingClockStyle) {
    viewModelScope.launch { repo.setFloatingClockStyle(style) }
  }

  fun setFloatingWidgetKind(kind: FloatingWidgetKind) {
    viewModelScope.launch { repo.setFloatingWidgetKind(kind) }
  }

  fun cycleFloatingWidgetKind() {
    val entries = FloatingWidgetKind.entries
    val next = entries[(_uiState.value.prefs.floatingWidgetKind.ordinal + 1) % entries.size]
    setFloatingWidgetKind(next)
  }

  fun setFloatingWidgetScale(scale: Float) {
    viewModelScope.launch { repo.setFloatingWidgetScale(scale) }
  }

  fun setStandByClockOpen(open: Boolean) {
    _uiState.update { it.copy(isStandByClockOpen = open) }
  }

  fun toggleFloatingMiniClock() {
    _uiState.update { it.copy(isFloatingMiniClockEnabled = !it.isFloatingMiniClockEnabled) }
  }

  fun requestPinHomeWidget(kind: HomeWidgetKind) {
    val ctx = getApplication<Application>()
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      postMessage("لإضافة الويدجت: اضغط مطولاً على الشاشة الرئيسية واختر «الأدوات / Widgets» ثم ابحث عن «نور الويدجت»")
      return
    }
    val manager = AppWidgetManager.getInstance(ctx)
    if (!manager.isRequestPinAppWidgetSupported) {
      postMessage("مشغّل الشاشة الحالي يطلب الإضافة يدوياً: اضغط مطولاً على الشاشة الرئيسية > الأدوات (Widgets)")
      return
    }
    val component =
      when (kind) {
        HomeWidgetKind.PRAYER -> ComponentName(ctx, PrayerWidgetReceiver::class.java)
        HomeWidgetKind.DHIKR -> ComponentName(ctx, DhikrWidgetReceiver::class.java)
        HomeWidgetKind.TASBIH -> ComponentName(ctx, TasbihWidgetReceiver::class.java)
        HomeWidgetKind.CLOCK -> ComponentName(ctx, ClockWidgetProvider::class.java)
        HomeWidgetKind.CUSTOM_TEXT -> ComponentName(ctx, CustomTextWidgetReceiver::class.java)
      }
    val requested = manager.requestPinAppWidget(component, null, null)
    if (requested) {
      postMessage("جاري إضافة ${kind.arabicTitle} إلى الشاشة الرئيسية")
    } else {
      postMessage("يمكنك سحب ${kind.arabicTitle} مباشرة من قائمة الأدوات (Widgets) على شاشتك الرئيسية")
    }
  }

  fun postMessage(msg: String) {
    _uiState.update { it.copy(statusBannerMessage = msg) }
  }

  fun clearMessage() {
    _uiState.update { it.copy(statusBannerMessage = null) }
  }
}
