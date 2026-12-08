package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QuranRepository
import com.example.data.QuranSurah
import com.example.ui.NoorUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun QuranScreen(
  uiState: NoorUiState,
  onOpenSurah: (QuranSurah?) -> Unit,
  onSearchChange: (String) -> Unit,
  onToggleBookmark: (Int) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onPinToWidget: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedSurah = uiState.selectedSurah
  if (selectedSurah != null) {
    SurahReaderView(
      surah = selectedSurah,
      fontSizeSp = uiState.prefs.quranFontSizeSp,
      isBookmarked = selectedSurah.id in uiState.prefs.bookmarkedSurahIds,
      onBack = { onOpenSurah(null) },
      onToggleBookmark = { onToggleBookmark(selectedSurah.id) },
      onFontSizeChange = onFontSizeChange,
      onPinAyah = { ayahText, ayahNum ->
        onPinToWidget(ayahText, "${selectedSurah.arabicName} • آية $ayahNum")
      },
      modifier = modifier,
    )
    return
  }

  var featuredIndex by remember { mutableIntStateOf(0) }
  var showBookmarksOnly by remember { mutableStateOf(false) }
  val featured = QuranRepository.featuredVerses[featuredIndex]
  val noorColors = LocalNoorColors.current

  val filteredSurahs =
    remember(uiState.quranSearchQuery, showBookmarksOnly, uiState.prefs.bookmarkedSurahIds) {
      QuranRepository.surahs.filter { surah ->
        val matchesQuery =
          uiState.quranSearchQuery.isBlank() ||
            surah.arabicName.contains(uiState.quranSearchQuery) ||
            surah.reflection.contains(uiState.quranSearchQuery)
        val matchesBookmark =
          !showBookmarksOnly || (surah.id in uiState.prefs.bookmarkedSurahIds)
        matchesQuery && matchesBookmark
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Featured Daily Ayah Parchment Card
      item {
        Card(
          shape = RoundedCornerShape(26.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_quran_card_bg),
              contentDescription = "زخرفة قرآنية",
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier =
                Modifier.matchParentSize()
                  .background(Color(0xFFFAF3E4).copy(alpha = 0.86f)),
            )
            Column(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0xFF0C4A3A).copy(alpha = 0.12f),
                ) {
                  Text(
                    text = "آية اليوم",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0C4A3A),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                IconButton(
                  onClick = {
                    featuredIndex = (featuredIndex + 1) % QuranRepository.featuredVerses.size
                  },
                  modifier = Modifier.testTag("next_featured_ayah_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "آية أخرى",
                    tint = Color(0xFF0C4A3A),
                  )
                }
              }

              Spacer(Modifier.height(8.dp))
              Text(
                text = "﴿ ${featured.text} ﴾",
                fontFamily = AmiriFontFamily,
                fontSize = 23.sp,
                lineHeight = 38.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF152922),
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = featured.reference,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF9E7015),
              )
              Text(
                text = featured.themeNote,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF475B53),
                textAlign = TextAlign.Center,
              )
              Spacer(Modifier.height(12.dp))
              FilledTonalButton(
                onClick = { onPinToWidget(featured.text, featured.reference) },
                modifier = Modifier.testTag("pin_featured_ayah_button"),
              ) {
                Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("تثبيت الآية في الويدجت")
              }
            }
          }
        }
      }

      // Search & Filter row
      item {
        OutlinedTextField(
          value = uiState.quranSearchQuery,
          onValueChange = onSearchChange,
          modifier = Modifier.fillMaxWidth().testTag("quran_search_field"),
          label = { Text("ابحث عن سورة") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(18.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = !showBookmarksOnly,
            onClick = { showBookmarksOnly = false },
            label = { Text("كل السور (${QuranRepository.surahs.size})") },
          )
          FilterChip(
            selected = showBookmarksOnly,
            onClick = { showBookmarksOnly = true },
            label = { Text("المحفوظة (${uiState.prefs.bookmarkedSurahIds.size})") },
          )
        }
      }

      if (filteredSurahs.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = noorColors.accentGold,
                modifier = Modifier.size(36.dp),
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = "لا توجد سور مطابقة في قائمة البحث أو المحفوظات",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(filteredSurahs, key = { it.id }) { surah ->
          val isBookmarked = surah.id in uiState.prefs.bookmarkedSurahIds
          Card(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onOpenSurah(surah) }
                .testTag("surah_card_${surah.id}"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "${surah.id}",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = surah.arabicName,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                  text = "${surah.revelationPlace} • ${surah.ayahCount} آيات",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = surah.reflection,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
              IconButton(onClick = { onToggleBookmark(surah.id) }) {
                Icon(
                  imageVector =
                    if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                  contentDescription = "حفظ ${surah.arabicName}",
                  tint = if (isBookmarked) noorColors.accentGold else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }
  }
}

@Composable
private fun SurahReaderView(
  surah: QuranSurah,
  fontSizeSp: Float,
  isBookmarked: Boolean,
  onBack: () -> Unit,
  onToggleBookmark: () -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onPinAyah: (String, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)
  val noorColors = LocalNoorColors.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("surah_reader_back")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
            }
            Column {
              Text(surah.arabicName, style = MaterialTheme.typography.titleLarge)
              Text(
                "${surah.revelationPlace} • ${surah.ayahCount} آيات • بدون إنترنت",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          IconButton(onClick = onToggleBookmark) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "حفظ السورة",
              tint = if (isBookmarked) noorColors.accentGold else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        ) {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("حجم خط المصحف", style = MaterialTheme.typography.labelLarge)
              Text("${fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
            }
            Slider(
              value = fontSizeSp,
              onValueChange = onFontSizeChange,
              valueRange = 18f..32f,
            )
          }
        }
      }

      if (surah.hasBasmalah) {
        item {
          Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            fontFamily = AmiriFontFamily,
            fontSize = (fontSizeSp + 2f).sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          )
        }
      }

      items(surah.ayahs, key = { it.numberInSurah }) { ayah ->
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
              text = "${ayah.arabicText} ﴿${ayah.numberInSurah}﴾",
              fontFamily = AmiriFontFamily,
              fontSize = fontSizeSp.sp,
              lineHeight = (fontSizeSp * 1.75f).sp,
              textAlign = TextAlign.Start,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
            ) {
              OutlinedButton(
                onClick = { onPinAyah(ayah.arabicText, ayah.numberInSurah) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
              ) {
                Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("تثبيت في الويدجت", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(72.dp)) }
    }
  }
}
