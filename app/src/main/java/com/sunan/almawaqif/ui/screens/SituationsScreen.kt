package com.sunan.almawaqif.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.model.SituationCategory
import com.sunan.almawaqif.model.SunanItem
import com.sunan.almawaqif.ui.SunanUiState
import com.sunan.almawaqif.ui.components.SunanCard

@Composable
fun SituationsScreen(
  uiState: SunanUiState,
  onSearchQueryChange: (String) -> Unit,
  onSelectCategory: (SituationCategory) -> Unit,
  onCopy: (SunanItem) -> Unit,
  onShare: (SunanItem) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onIncrementCounter: (String, Int) -> Unit,
  onResetCounter: (String) -> Unit,
  onToggleRevived: (String) -> Unit,
  onDeleteCustom: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val items = uiState.filteredSituations
  val showDailyCard = uiState.searchQuery.isBlank() &&
    uiState.selectedCategory == SituationCategory.ALL &&
    uiState.dailySunnah != null

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Sleek Pill Search Bar (no harsh focus border, crisp 20dp search icon)
    item(key = "search_bar") {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          androidx.compose.foundation.text.BasicTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
              color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
              if (uiState.searchQuery.isEmpty()) {
                Text(
                  text = "ابحث عن موقفك (زعلان، سفر، نوم...)",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
              }
              innerTextField()
            },
          )
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchQueryChange("") },
              modifier = Modifier.size(36.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "مسح البحث",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    // 2. Borderless Full-Pill Situational Quick Filters
    if (uiState.searchQuery.isBlank()) {
      item(key = "category_chips") {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          items(SituationCategory.entries, key = { it.id }) { category ->
            val selected = uiState.selectedCategory == category
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(category) },
              modifier = Modifier.height(42.dp),
              shape = androidx.compose.foundation.shape.CircleShape,
              border = null,
              label = {
                Text(
                  text = category.labelAr,
                  style = MaterialTheme.typography.labelLarge,
                )
              },
              leadingIcon = categoryIcon(category)?.let { icon ->
                {
                  Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                }
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                labelColor = MaterialTheme.colorScheme.onSurface,
                iconColor = MaterialTheme.colorScheme.primary,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            )
          }
        }
      }
    }

    // 3. Calm "Forgotten Sunnah of the Day" Highlight
    if (showDailyCard) {
      item(key = "daily_sunnah") {
        val daily = uiState.dailySunnah!!
        val revived = daily.id in uiState.revivedTodayIds
        DailySunnahHighlightCard(
          item = daily,
          isRevivedToday = revived,
          onToggleRevived = { onToggleRevived(daily.id) },
          onShare = { onShare(daily) },
        )
      }
    }

    // 4. Empty State or Items List
    if (items.isEmpty()) {
      item(key = "empty_search") {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.SearchOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = "لم نجد ذكراً مطابقاً لبحثك",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "جرّب كلمة أبسط مثل: البيت، السفر، النوم، المطر، أو الضيق.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
            OutlinedButton(onClick = { onSearchQueryChange("") }) {
              Text("عرض كل المواقف")
            }
          }
        }
      }
    } else {
      items(items, key = { it.id }) { item ->
        SunanCard(
          item = item,
          isFavorite = item.id in uiState.favoriteIds,
          isRevivedToday = item.id in uiState.revivedTodayIds,
          counterValue = uiState.counters[item.id] ?: 0,
          onCopy = { onCopy(item) },
          onShare = { onShare(item) },
          onToggleFavorite = { onToggleFavorite(item.id) },
          onIncrementCounter = { onIncrementCounter(item.id, item.repeat) },
          onResetCounter = { onResetCounter(item.id) },
          onToggleRevived = if (item.type == com.sunan.almawaqif.model.ItemType.FORGOTTEN_SUNNAH) {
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

@Composable
private fun DailySunnahHighlightCard(
  item: SunanItem,
  isRevivedToday: Boolean,
  onToggleRevived: () -> Unit,
  onShare: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "سنة مهجورة لليوم",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = item.source.book,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = item.title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = item.modernRevivalNote.ifBlank { item.sunnahAction },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FilledTonalButton(
          onClick = onToggleRevived,
          modifier = Modifier.weight(1f).height(48.dp),
          colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
            containerColor = if (isRevivedToday) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.primaryContainer
            },
            contentColor = if (isRevivedToday) {
              MaterialTheme.colorScheme.onPrimary
            } else {
              MaterialTheme.colorScheme.onPrimaryContainer
            },
          ),
        ) {
          if (isRevivedToday) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("أحييتها اليوم — بارك الله فيك")
          } else {
            Text("أحييتها اليوم")
          }
        }

        androidx.compose.foundation.layout.Box {
          Surface(
            shape = androidx.compose.foundation.shape.CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            IconButton(
              onClick = onShare,
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = "مشاركة سنة اليوم",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }
      }
    }
  }
}

private fun categoryIcon(category: SituationCategory): ImageVector? = when (category) {
  SituationCategory.ALL -> null
  SituationCategory.HOME -> Icons.Outlined.Home
  SituationCategory.COMMUTE -> Icons.Outlined.DirectionsCar
  SituationCategory.EMOTIONS -> Icons.Outlined.FavoriteBorder
  SituationCategory.SLEEP -> Icons.Outlined.Bedtime
  SituationCategory.PEOPLE -> Icons.Outlined.Groups
  SituationCategory.FORGOTTEN_SUNNAH -> Icons.Rounded.AutoAwesome
}
