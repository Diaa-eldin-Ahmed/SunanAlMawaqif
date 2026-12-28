package com.sunan.almawaqif.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.model.ItemType
import com.sunan.almawaqif.model.SunanItem
import com.sunan.almawaqif.ui.SunanUiState
import com.sunan.almawaqif.ui.components.SunanCard

@Composable
fun FavoritesScreen(
  uiState: SunanUiState,
  onBrowseSituations: () -> Unit,
  onCopy: (SunanItem) -> Unit,
  onShare: (SunanItem) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onIncrementCounter: (String, Int) -> Unit,
  onResetCounter: (String) -> Unit,
  onToggleRevived: (String) -> Unit,
  onDeleteCustom: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val favorites = uiState.favoriteItemsList

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (favorites.isEmpty()) {
      item(key = "empty_favorites") {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.FavoriteBorder,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "المفضلة فارغة حالياً",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "اضغط على علامة القلب في أي ذكر أو سنة لتصل إليه هنا في ثانية واحدة.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            OutlinedButton(onClick = onBrowseSituations) {
              Text("تصفح أذكار المواقف")
            }
          }
        }
      }
    } else {
      items(favorites, key = { it.id }) { item ->
        SunanCard(
          item = item,
          isFavorite = true,
          isRevivedToday = item.id in uiState.revivedTodayIds,
          counterValue = uiState.counters[item.id] ?: 0,
          onCopy = { onCopy(item) },
          onShare = { onShare(item) },
          onToggleFavorite = { onToggleFavorite(item.id) },
          onIncrementCounter = { onIncrementCounter(item.id, item.repeat) },
          onResetCounter = { onResetCounter(item.id) },
          onToggleRevived = if (item.type == ItemType.FORGOTTEN_SUNNAH) {
            { onToggleRevived(item.id) }
          } else null,
          onDeleteCustom = if (item.isCustom) {
            { onDeleteCustom(item.id) }
          } else null,
        )
      }
    }
  }
}
