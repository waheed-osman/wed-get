package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FloatingWidgetKind
import com.example.data.ThemeMode
import com.example.ui.MainTab
import com.example.ui.NoorViewModel
import com.example.ui.components.FloatingMiniClockPill
import com.example.ui.components.StandByFloatingClockOverlay
import com.example.ui.screens.AdhkarTasbihScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WidgetsStudioScreen
import com.example.ui.theme.NoorWidgetTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: NoorViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NoorWidgetTheme(
          palette = uiState.prefs.palette,
          themeMode = uiState.prefs.themeMode,
          customPrimaryArgb = uiState.prefs.customPrimaryArgb,
          customAccentArgb = uiState.prefs.customAccentArgb,
          appFontScale = uiState.prefs.appFontScale,
        ) {
          NoorRootScreen(viewModel = viewModel)
        }
      }
    }
  }
}

@Composable
private fun NoorRootScreen(viewModel: NoorViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.statusBannerMessage) {
    val msg = uiState.statusBannerMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessage()
    }
  }

  if (uiState.activeTab != MainTab.PRAYER && !uiState.isStandByClockOpen && uiState.selectedSurah == null) {
    BackHandler { viewModel.selectTab(MainTab.PRAYER) }
  }

  val cycleThemeMode = {
    val next =
      when (uiState.prefs.themeMode) {
        ThemeMode.SYSTEM -> ThemeMode.DARK
        ThemeMode.DARK -> ThemeMode.LIGHT
        ThemeMode.LIGHT -> ThemeMode.SYSTEM
      }
    viewModel.setThemeMode(next)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 700.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar {
            MainTab.entries.forEach { tab ->
              val selected = uiState.activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                icon = { TabIcon(tab = tab, selected = selected) },
                label = { Text(tab.arabicTitle, maxLines = 1) },
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            MainTab.entries.forEach { tab ->
              val selected = uiState.activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                icon = { TabIcon(tab = tab, selected = selected) },
                label = { Text(tab.arabicTitle) },
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (uiState.activeTab) {
            MainTab.PRAYER ->
              PrayerScreen(
                uiState = uiState,
                onSelectPalette = viewModel::setPalette,
                onCycleThemeMode = cycleThemeMode,
                onSelectCity = viewModel::selectCity,
                onDetectGps = viewModel::detectOfflineGpsLocation,
                onSelectMethod = viewModel::setCalculationMethod,
                onSelectMadhab = viewModel::setAsrMadhab,
                onToggleMasterNotifications = viewModel::setMasterNotifications,
                onTogglePrayerNotification = viewModel::setPrayerNotification,
                onTestNotification = viewModel::sendTestNotification,
                onOpenStandByClock = { viewModel.setStandByClockOpen(true) },
              )

            MainTab.QURAN ->
              QuranScreen(
                uiState = uiState,
                onOpenSurah = viewModel::openSurah,
                onSearchChange = viewModel::updateQuranSearch,
                onToggleBookmark = viewModel::toggleBookmarkSurah,
                onFontSizeChange = viewModel::setQuranFontSize,
                onPinToWidget = viewModel::pinAyahOrDhikrToWidget,
              )

            MainTab.ADHKAR ->
              AdhkarTasbihScreen(
                uiState = uiState,
                onIncrementTasbih = viewModel::incrementTasbih,
                onResetTasbih = viewModel::resetTasbih,
                onSelectTasbihTarget = viewModel::setTasbihTarget,
                onSelectTasbihPhrase = viewModel::setTasbihPhrase,
                onSelectAdhkarCategory = viewModel::selectAdhkarCategory,
                onTapDhikrItem = viewModel::tapDhikrItem,
                onResetDhikrCategory = viewModel::resetDhikrCategory,
                onPinToWidget = viewModel::pinAyahOrDhikrToWidget,
              )

            MainTab.WIDGETS ->
              WidgetsStudioScreen(
                uiState = uiState,
                onSelectPalette = viewModel::setPalette,
                onCycleThemeMode = cycleThemeMode,
                onSelectWidgetSize = viewModel::setWidgetSizePreview,
                onWidgetTextScaleChange = viewModel::setWidgetTextScale,
                onPinHomeWidget = viewModel::requestPinHomeWidget,
                onCycleWidgetDhikr = viewModel::cycleWidgetDhikr,
                onIncrementTasbih = viewModel::incrementTasbih,
                onSelectClockStyle = viewModel::setFloatingClockStyle,
                onToggleFloatingMiniClock = viewModel::toggleFloatingMiniClock,
                onSelectFloatingKind = viewModel::setFloatingWidgetKind,
                onFloatingScaleChange = viewModel::setFloatingWidgetScale,
                onCycleCustomPhrase = viewModel::cycleCustomPhrase,
                onOpenSettings = { viewModel.selectTab(MainTab.SETTINGS) },
                onOpenStandByClock = { viewModel.setStandByClockOpen(true) },
              )

            MainTab.SETTINGS ->
              SettingsScreen(
                uiState = uiState,
                onSelectPalette = viewModel::setPalette,
                onSelectThemeMode = viewModel::setThemeMode,
                onCycleThemeMode = cycleThemeMode,
                onUpdateCustomThemeColors = viewModel::setCustomThemeColors,
                onToggleCustomWidgetColors = viewModel::setUseCustomWidgetColors,
                onUpdateCustomWidgetColors = viewModel::setCustomWidgetColors,
                onAppFontScaleChange = viewModel::setAppFontScale,
                onQuranFontSizeChange = viewModel::setQuranFontSize,
                onSelectWidgetSize = viewModel::setWidgetSizePreview,
                onWidgetTextScaleChange = viewModel::setWidgetTextScale,
                onFloatingScaleChange = viewModel::setFloatingWidgetScale,
                onSaveCustomPhrase = viewModel::saveCustomPhrase,
                onSelectCustomPhrase = viewModel::selectCustomPhrase,
                onDeleteCustomPhrase = viewModel::deleteCustomPhrase,
                onPinHomeWidget = viewModel::requestPinHomeWidget,
                onShowFloatingCustomText = {
                  viewModel.setFloatingWidgetKind(FloatingWidgetKind.CUSTOM_TEXT)
                  if (!uiState.isFloatingMiniClockEnabled) {
                    viewModel.toggleFloatingMiniClock()
                  }
                  viewModel.postMessage("تم تفعيل «جملتي العائمة» على الشاشة")
                },
                onDetectGps = viewModel::detectOfflineGpsLocation,
                onSelectMethod = viewModel::setCalculationMethod,
                onSelectMadhab = viewModel::setAsrMadhab,
                onToggleMasterNotifications = viewModel::setMasterNotifications,
              )
          }

          if (uiState.isFloatingMiniClockEnabled && !uiState.isStandByClockOpen) {
            FloatingMiniClockPill(
              uiState = uiState,
              onOpenStandBy = { viewModel.setStandByClockOpen(true) },
              onCycleKind = viewModel::cycleFloatingWidgetKind,
              onChangeScale = viewModel::setFloatingWidgetScale,
              onSelectWidgetColors = viewModel::setCustomWidgetColors,
              onResetWidgetColors = { viewModel.setUseCustomWidgetColors(false) },
              onIncrementTasbih = viewModel::incrementTasbih,
              onCycleDhikr = viewModel::cycleWidgetDhikr,
              onCycleCustomPhrase = viewModel::cycleCustomPhrase,
              onDismiss = viewModel::toggleFloatingMiniClock,
            )
          }
        }
      }
    }

    AnimatedVisibility(
      visible = uiState.isStandByClockOpen,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      StandByFloatingClockOverlay(
        uiState = uiState,
        onClose = { viewModel.setStandByClockOpen(false) },
        onSelectClockStyle = viewModel::setFloatingClockStyle,
        onSelectPalette = viewModel::setPalette,
        onChangeScale = viewModel::setFloatingWidgetScale,
      )
    }
  }
}

@Composable
private fun TabIcon(tab: MainTab, selected: Boolean) {
  val icon =
    when (tab) {
      MainTab.PRAYER -> if (selected) Icons.Filled.AccessTime else Icons.Outlined.AccessTime
      MainTab.QURAN -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
      MainTab.ADHKAR -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
      MainTab.WIDGETS -> if (selected) Icons.Filled.Widgets else Icons.Outlined.Widgets
      MainTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
  Icon(imageVector = icon, contentDescription = tab.arabicTitle)
}
