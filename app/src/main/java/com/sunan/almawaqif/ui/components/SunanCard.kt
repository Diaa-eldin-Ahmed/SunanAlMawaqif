package com.sunan.almawaqif.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.model.ItemType
import com.sunan.almawaqif.model.SunanItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SunanCard(
  item: SunanItem,
  isFavorite: Boolean,
  isRevivedToday: Boolean,
  counterValue: Int,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onToggleFavorite: () -> Unit,
  onIncrementCounter: () -> Unit,
  onResetCounter: () -> Unit,
  onToggleRevived: (() -> Unit)? = null,
  onDeleteCustom: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header row: Category pill + Title
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = item.category.labelAr,
              style = MaterialTheme.typography.labelMedium,
              color = if (item.type == ItemType.FORGOTTEN_SUNNAH) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.primary
              },
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
          Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        if (item.isCustom && onDeleteCustom != null) {
          IconButton(onClick = onDeleteCustom) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "حذف الذكر المضاف",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      // Vocalized Arabic Dhikr Text (Clean, generous lineHeight, no nested box)
      Text(
        text = item.dhikrText,
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.onSurface,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Sunnah Action
      if (item.sunnahAction.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "التطبيق العملي",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = item.sunnahAction,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Modern Revival Note (when present)
      if (item.modernRevivalNote.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.padding(top = 2.dp).size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "كيف نحييها اليوم؟",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = item.modernRevivalNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Verified Source Badge
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp),
            )
            val sourceLabel = buildString {
              append(item.source.book)
              if (item.source.number.isNotBlank()) append(" (${item.source.number})")
              if (item.source.grade.isNotBlank()) append(" • ${item.source.grade}")
            }
            Text(
              text = sourceLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      // Optional Repetition Counter (only when repeat > 1)
      if (item.repeat > 1) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilledTonalButton(
            onClick = onIncrementCounter,
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(
              text = if (counterValue >= item.repeat) {
                "اكتمل ($counterValue / ${item.repeat})"
              } else {
                "العداد: $counterValue / ${item.repeat}"
              },
              style = MaterialTheme.typography.labelLarge,
            )
          }
          if (counterValue > 0) {
            IconButton(
              onClick = onResetCounter,
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "تصفير العداد",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Optional Gentle "Revived Today" button for Forgotten Sunan
      if (onToggleRevived != null && item.type == ItemType.FORGOTTEN_SUNNAH) {
        if (isRevivedToday) {
          FilledTonalButton(
            onClick = onToggleRevived,
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "أحييتها اليوم — بارك الله فيك",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        } else {
          OutlinedButton(
            onClick = onToggleRevived,
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Text(
              text = "أحييتها اليوم",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      // Bottom Action Row (48dp touch targets with clean spacing)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onCopy,
            modifier = Modifier.size(48.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.ContentCopy,
              contentDescription = "نسخ الذكر",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onShare,
            modifier = Modifier.size(48.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = "مشاركة عبر واتساب أو التطبيقات",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
