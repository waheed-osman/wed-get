package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppThemePalette
import com.example.data.CityCatalog
import com.example.data.OfflineCity
import com.example.data.ThemeMode
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.CalculationMethod
import com.example.domain.prayer.PrayerTimeEntry
import com.example.domain.prayer.PrayerType
import com.example.ui.NoorUiState
import com.example.ui.components.ThemeColorStudioStrip
import com.example.ui.theme.LocalNoorColors
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(
  uiState: NoorUiState,
  onSelectPalette: (AppThemePalette) -> Unit,
  onCycleThemeMode: () -> Unit,
  onSelectCity: (OfflineCity) -> Unit,
  onDetectGps: () -> Unit,
  onSelectMethod: (CalculationMethod) -> Unit,
  onSelectMadhab: (AsrMadhab) -> Unit,
  onToggleMasterNotifications: (Boolean) -> Unit,
  onTogglePrayerNotification: (PrayerType, Boolean) -> Unit,
  onTestNotification: () -> Unit,
  onOpenStandByClock: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showLocationSheet by remember { mutableStateOf(false) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onToggleMasterNotifications(true)
        onTestNotification()
      }
    }

  var askedFineThisSession by remember { mutableStateOf(false) }
  val locationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
      askedFineThisSession = true
      val fine = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
      val coarse = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (fine || coarse) {
        onDetectGps()
      }
    }

  val noorColors = LocalNoorColors.current
  val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
  val schedule = uiState.schedule

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Dynamic Palette Switcher Strip
      item {
        ThemeColorStudioStrip(
          selectedPalette = uiState.prefs.palette,
          themeMode = uiState.prefs.themeMode,
          onSelectPalette = onSelectPalette,
          onCycleThemeMode = onCycleThemeMode,
        )
      }

      // Hero Banner Card with Hijri Date, City & Next Prayer Countdown
      item {
        Card(
          shape = RoundedCornerShape(28.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_islamic_hero_banner),
              contentDescription = "خلفية مواقيت الصلاة",
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier =
                Modifier.matchParentSize()
                  .background(
                    Brush.verticalGradient(
                      listOf(
                        noorColors.heroStart.copy(alpha = 0.78f),
                        noorColors.heroEnd.copy(alpha = 0.92f),
                      )
                    )
                  )
            )
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    onClick = { showLocationSheet = true },
                    modifier = Modifier.testTag("city_picker_button"),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "تغيير المدينة",
                        tint = noorColors.accentGold,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = uiState.prefs.activeCityName,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                      )
                    }
                  }

                  Surface(
                    onClick = {
                      val fineGranted =
                        ContextCompat.checkSelfPermission(
                          context,
                          Manifest.permission.ACCESS_FINE_LOCATION,
                        ) == PackageManager.PERMISSION_GRANTED
                      val coarseGranted =
                        ContextCompat.checkSelfPermission(
                          context,
                          Manifest.permission.ACCESS_COARSE_LOCATION,
                        ) == PackageManager.PERMISSION_GRANTED
                      if (fineGranted || (coarseGranted && askedFineThisSession)) {
                        onDetectGps()
                      } else {
                        locationPermissionLauncher.launch(
                          arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                          )
                        )
                      }
                    },
                    modifier = Modifier.testTag("hero_gps_detect_button"),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, noorColors.accentGold.copy(alpha = 0.55f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      if (uiState.isDetectingGps) {
                        CircularProgressIndicator(
                          modifier = Modifier.size(14.dp),
                          strokeWidth = 2.dp,
                          color = noorColors.accentGold,
                        )
                      } else {
                        Icon(
                          imageVector = Icons.Default.MyLocation,
                          contentDescription = "تحديد المدينة عبر GPS",
                          tint = noorColors.accentGold,
                          modifier = Modifier.size(15.dp),
                        )
                      }
                      Text(
                        text = if (uiState.isDetectingGps) "جاري التحديد..." else "GPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                      )
                    }
                  }
                }

                Surface(
                  shape = RoundedCornerShape(20.dp),
                  color = noorColors.accentGold.copy(alpha = 0.2f),
                ) {
                  Text(
                    text = "بدون إنترنت ✓",
                    style = MaterialTheme.typography.labelMedium,
                    color = noorColors.accentGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }

              Spacer(Modifier.height(14.dp))

              Text(
                text = uiState.hijriDate.formattedArabic,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
              )
              Text(
                text = uiState.gregorianDateText,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f),
              )

              Spacer(Modifier.height(18.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "الصلاة القادمة",
                    style = MaterialTheme.typography.labelMedium,
                    color = noorColors.accentGold,
                  )
                  Text(
                    text = uiState.nextPrayer?.type?.arabicName ?: "--",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                  )
                  Text(
                    text = "الأذان: ${uiState.nextPrayer?.time?.format(timeFormatter) ?: "--:--"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                  )
                }

                // Circular countdown ring
                Box(
                  modifier = Modifier.size(108.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  val progress = uiState.countdownProgress
                  val ringColor = noorColors.accentGold
                  Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                      color = Color.White.copy(alpha = 0.18f),
                      startAngle = -90f,
                      sweepAngle = 360f,
                      useCenter = false,
                      style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                      color = ringColor,
                      startAngle = -90f,
                      sweepAngle = 360f * progress,
                      useCenter = false,
                      style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                  }
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "متبقي",
                      style = MaterialTheme.typography.labelMedium,
                      color = Color.White.copy(alpha = 0.72f),
                    )
                    Text(
                      text = uiState.countdownText,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = Color.White,
                    )
                  }
                }
              }

              Spacer(Modifier.height(14.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FilledTonalButton(
                  onClick = onOpenStandByClock,
                  modifier = Modifier.weight(1f).testTag("open_floating_clock_from_prayer"),
                  colors =
                    ButtonDefaults.filledTonalButtonColors(
                      containerColor = Color.White.copy(alpha = 0.16f),
                      contentColor = Color.White,
                    ),
                ) {
                  Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("ساعة عائمة")
                }

                FilledTonalButton(
                  onClick = { showLocationSheet = true },
                  modifier = Modifier.weight(1f),
                  colors =
                    ButtonDefaults.filledTonalButtonColors(
                      containerColor = noorColors.accentGold,
                      contentColor = Color(0xFF1A1404),
                    ),
                ) {
                  Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("المدينة والحساب")
                }
              }
            }
          }
        }
      }

      // Offline Notifications & Qibla Direction Strip
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Card(
            modifier = Modifier.weight(1.25f),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text("إشعارات الصلاة", style = MaterialTheme.typography.titleMedium)
                }
                Switch(
                  checked = uiState.prefs.notificationsEnabled,
                  onCheckedChange = { enabled ->
                    if (
                      enabled &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                          context,
                          Manifest.permission.POST_NOTIFICATIONS,
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                      onToggleMasterNotifications(enabled)
                    }
                  },
                  modifier = Modifier.testTag("master_notifications_switch"),
                )
              }
              Spacer(Modifier.height(6.dp))
              OutlinedButton(
                onClick = {
                  if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                      ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS,
                      ) != PackageManager.PERMISSION_GRANTED
                  ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  } else {
                    onTestNotification()
                  }
                },
                modifier = Modifier.fillMaxWidth().testTag("test_notification_button"),
                contentPadding = PaddingValues(vertical = 6.dp),
              ) {
                Text("تجربة الإشعار الآن", style = MaterialTheme.typography.labelMedium)
              }
            }
          }

          // Qibla Card
          Card(
            modifier = Modifier.weight(0.75f),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              val bearing = schedule?.qiblaBearingDegrees ?: 0.0
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Explore,
                  contentDescription = null,
                  tint = noorColors.accentGold,
                  modifier = Modifier.size(16.dp),
                )
                Text("القبلة", style = MaterialTheme.typography.titleMedium)
              }
              Spacer(Modifier.height(6.dp))
              QiblaDialMini(
                bearingDegrees = bearing,
                primaryColor = MaterialTheme.colorScheme.primary,
                goldColor = noorColors.accentGold,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "${bearing.roundToInt()}° من الشمال",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Prayer Timetable Header
      item {
        Text(
          text = "مواقيت اليوم • ${uiState.prefs.calculationMethod.arabicName}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      // Daily Prayer Rows
      if (schedule != null) {
        items(schedule.entries, key = { it.type.name }) { entry ->
          val isNext = uiState.nextPrayer?.type == entry.type
          PrayerRowCard(
            entry = entry,
            isNext = isNext,
            formattedTime = entry.time.format(timeFormatter),
            notifyEnabled = uiState.prefs.isPrayerNotificationEnabled(entry.type),
            onToggleNotify = { onTogglePrayerNotification(entry.type, !uiState.prefs.isPrayerNotificationEnabled(entry.type)) },
          )
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }
  }

  if (showLocationSheet) {
    ModalBottomSheet(
      onDismissRequest = { showLocationSheet = false },
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      CityAndMethodSheetContent(
        uiState = uiState,
        onSelectCity = {
          onSelectCity(it)
          showLocationSheet = false
        },
        onDetectGps = {
          val fineGranted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
              PackageManager.PERMISSION_GRANTED
          val coarseGranted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
              PackageManager.PERMISSION_GRANTED
          if (fineGranted || (coarseGranted && askedFineThisSession)) {
            onDetectGps()
            showLocationSheet = false
          } else {
            locationPermissionLauncher.launch(
              arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
              )
            )
            showLocationSheet = false
          }
        },
        onSelectMethod = onSelectMethod,
        onSelectMadhab = onSelectMadhab,
      )
    }
  }
}

@Composable
private fun PrayerRowCard(
  entry: PrayerTimeEntry,
  isNext: Boolean,
  formattedTime: String,
  notifyEnabled: Boolean,
  onToggleNotify: () -> Unit,
) {
  val containerColor =
    if (isNext) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
  val contentColor =
    if (isNext) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border =
      if (isNext) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
      else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(
                if (isNext) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              if (entry.type == PrayerType.SUNRISE) Icons.Default.WbSunny
              else Icons.Default.Schedule,
            contentDescription = null,
            tint =
              if (isNext) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }

        Column {
          Text(
            text = entry.type.arabicName,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
          )
          if (isNext) {
            Text(
              text = "الصلاة القادمة",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = formattedTime,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = contentColor,
        )
        if (entry.isObligatoryPrayer) {
          Spacer(Modifier.width(8.dp))
          IconButton(onClick = onToggleNotify) {
            Icon(
              imageVector =
                if (notifyEnabled) Icons.Outlined.Notifications
                else Icons.Default.NotificationsOff,
              contentDescription = "تبديل إشعار ${entry.type.arabicName}",
              tint =
                if (notifyEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QiblaDialMini(
  bearingDegrees: Double,
  primaryColor: Color,
  goldColor: Color,
) {
  Canvas(modifier = Modifier.size(56.dp)) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2f - 4f
    drawCircle(
      color = primaryColor.copy(alpha = 0.16f),
      radius = radius,
      center = center,
    )
    drawCircle(
      color = primaryColor.copy(alpha = 0.6f),
      radius = radius,
      center = center,
      style = Stroke(width = 2.dp.toPx()),
    )
    val rad = (bearingDegrees - 90.0) * PI / 180.0
    val tip =
      Offset(
        center.x + (radius * 0.78f * cos(rad)).toFloat(),
        center.y + (radius * 0.78f * sin(rad)).toFloat(),
      )
    drawLine(
      color = goldColor,
      start = center,
      end = tip,
      strokeWidth = 3.5.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawCircle(color = primaryColor, radius = 4.dp.toPx(), center = center)
  }
}

@Composable
private fun CityAndMethodSheetContent(
  uiState: NoorUiState,
  onSelectCity: (OfflineCity) -> Unit,
  onDetectGps: () -> Unit,
  onSelectMethod: (CalculationMethod) -> Unit,
  onSelectMadhab: (AsrMadhab) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  val filteredCities =
    remember(searchQuery) {
      if (searchQuery.isBlank()) CityCatalog.cities
      else
        CityCatalog.cities.filter {
          it.arabicName.contains(searchQuery) || it.countryArabic.contains(searchQuery)
        }
    }

  LazyColumn(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Text("تحديد الموقع وطريقة الحساب (بدون إنترنت)", style = MaterialTheme.typography.titleLarge)
      Text(
        text =
          String.format(
            java.util.Locale.US,
            "الموقع الحالي: %s (%.3f°, %.3f°)",
            uiState.prefs.activeCityName,
            uiState.prefs.activeLatitude,
            uiState.prefs.activeLongitude,
          ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(8.dp))
      Button(
        onClick = onDetectGps,
        enabled = !uiState.isDetectingGps,
        modifier = Modifier.fillMaxWidth().testTag("sheet_gps_detect_button"),
      ) {
        if (uiState.isDetectingGps) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        } else {
          Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(
          if (uiState.isDetectingGps) "جاري التقاط إحداثيات GPS..."
          else "تحديد مدينتي عبر GPS تلقائياً",
        )
      }
      Spacer(Modifier.height(10.dp))
      Text("طريقة الحساب الفلكي", style = MaterialTheme.typography.titleMedium)
      Spacer(Modifier.height(6.dp))
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CalculationMethod.entries.forEach { method ->
          FilterChip(
            selected = uiState.prefs.calculationMethod == method,
            onClick = { onSelectMethod(method) },
            label = { Text(method.arabicName) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("مذهب صلاة العصر", style = MaterialTheme.typography.titleMedium)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AsrMadhab.entries.forEach { madhab ->
          FilterChip(
            selected = uiState.prefs.asrMadhab == madhab,
            onClick = { onSelectMadhab(madhab) },
            label = { Text(if (madhab == AsrMadhab.SHAFI) "الجمهور" else "الحنفي") },
          )
        }
      }
      Spacer(Modifier.height(10.dp))
      HorizontalDivider()
      Spacer(Modifier.height(10.dp))
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("ابحث عن مدينتك") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
      )
    }

    items(filteredCities, key = { it.id }) { city ->
      val isSelected = uiState.prefs.selectedCityId == city.id && uiState.prefs.customCityName == null
      Surface(
        modifier = Modifier.fillMaxWidth().clickable { onSelectCity(city) },
        shape = RoundedCornerShape(14.dp),
        color =
          if (isSelected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(city.arabicName, style = MaterialTheme.typography.titleMedium)
          Text(
            city.countryArabic,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
