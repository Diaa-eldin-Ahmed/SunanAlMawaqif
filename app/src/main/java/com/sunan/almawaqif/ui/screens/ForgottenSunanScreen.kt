package com.sunan.almawaqif.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.model.SunanItem
import com.sunan.almawaqif.ui.SunanUiState
import com.sunan.almawaqif.ui.components.SunanCard

@Composable
fun ForgottenSunanScreen(
  uiState: SunanUiState,
  onCopy: (SunanItem) -> Unit,
  onShare: (SunanItem) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onToggleRevived: (String) -> Unit,
  onDeleteCustom: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val sunan = uiState.forgottenSunanList

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "sunan_header") {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 2.dp).size(22.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "إحياء السنن المهجورة",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "عادات نبوية يسيرة من الصحيح والحسن لإحيائها في يومنا بهدوء، دون ضغط أو عدادات تنافسية.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    items(sunan, key = { it.id }) { item ->
      SunanCard(
        item = item,
        isFavorite = item.id in uiState.favoriteIds,
        isRevivedToday = item.id in uiState.revivedTodayIds,
        counterValue = uiState.counters[item.id] ?: 0,
        onCopy = { onCopy(item) },
        onShare = { onShare(item) },
        onToggleFavorite = { onToggleFavorite(item.id) },
        onIncrementCounter = {},
        onResetCounter = {},
        onToggleRevived = { onToggleRevived(item.id) },
        onDeleteCustom = if (item.isCustom) {
          { onDeleteCustom(item.id) }
        } else null,
      )
    }
  }
}
