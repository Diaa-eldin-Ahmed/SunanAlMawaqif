package com.sunan.almawaqif.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.model.ItemType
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

  val gridCategories = remember {
    listOf(
      SituationCategory.HOME,
      SituationCategory.COMMUTE,
      SituationCategory.EMOTIONS,
      SituationCategory.SLEEP,
      SituationCategory.PEOPLE,
      SituationCategory.FORGOTTEN_SUNNAH,
    )
  }

  val countsByCategory = remember(uiState.allItems) {
    uiState.allItems.groupingBy { it.category }.eachCount()
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. 3x2 Bento Situational Grid (All 6 categories visible at once)
    if (uiState.searchQuery.isBlank()) {
      item(key = "bento_categories") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "اختر موقفك الآن",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onBackground,
            )
            TextButton(
              onClick = { onSelectCategory(SituationCategory.ALL) },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
              Text(
                text = if (uiState.selectedCategory == SituationCategory.ALL) {
                  "الكل (${uiState.allItems.size})"
                } else {
                  "عرض الكل (${uiState.allItems.size})"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            gridCategories.chunked(3).forEach { rowCats ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                rowCats.forEach { category ->
                  val selected = uiState.selectedCategory == category
                  val count = countsByCategory[category] ?: 0
                  SituationGridTile(
                    category = category,
                    count = count,
                    selected = selected,
                    onClick = {
                      onSelectCategory(
                        if (selected) SituationCategory.ALL else category,
                      )
                    },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      }
    }

    // 2. Larger, Clearer Daily Forgotten Sunnah Card underneath Categories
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

    // 3. Empty State or Editorial Dhikr Cards
    if (items.isEmpty()) {
      item(key = "empty_search") {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
          shape = RoundedCornerShape(22.dp),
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

@Composable
private fun SituationGridTile(
  category: SituationCategory,
  count: Int,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val icon = categoryIcon(category)
  val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
  val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
  val subFg = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
  val iconTint = when {
    selected -> MaterialTheme.colorScheme.onPrimary
    category == SituationCategory.FORGOTTEN_SUNNAH -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.primary
  }

  Surface(
    onClick = onClick,
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = bg,
    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = category.labelAr,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
      Text(
        text = if (category == SituationCategory.FORGOTTEN_SUNNAH) "$count سنة" else "$count ذكر",
        style = MaterialTheme.typography.labelSmall,
        color = subFg,
      )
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
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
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
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = item.source.book.substringBefore(" (").trim(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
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
          modifier = Modifier
            .weight(1f)
            .height(46.dp),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.filledTonalButtonColors(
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
            Text("أحييتها اليوم — بارك الله فيك", style = MaterialTheme.typography.labelLarge)
          } else {
            Text("أحييتها اليوم", style = MaterialTheme.typography.labelLarge)
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Box(contentAlignment = Alignment.Center) {
            IconButton(
              onClick = onShare,
              modifier = Modifier.size(46.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = "مشاركة سنة اليوم",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }
  }
}

private fun categoryIcon(category: SituationCategory): ImageVector = when (category) {
  SituationCategory.ALL -> Icons.Rounded.AutoAwesome
  SituationCategory.HOME -> Icons.Outlined.Home
  SituationCategory.COMMUTE -> Icons.Outlined.DirectionsCar
  SituationCategory.EMOTIONS -> Icons.Outlined.FavoriteBorder
  SituationCategory.SLEEP -> Icons.Outlined.Bedtime
  SituationCategory.PEOPLE -> Icons.Outlined.Groups
  SituationCategory.FORGOTTEN_SUNNAH -> Icons.Rounded.AutoAwesome
}
