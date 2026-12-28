package com.sunan.almawaqif.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.model.ItemType
import com.sunan.almawaqif.model.SunanItem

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
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Top Row: Category + Title on the right, Favorite (and Delete) on the left
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier
            .weight(1f)
            .padding(end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = item.category.labelAr,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (item.type == ItemType.FORGOTTEN_SUNNAH) {
              MaterialTheme.colorScheme.secondary
            } else {
              MaterialTheme.colorScheme.primary
            },
          )
          Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (item.isCustom && onDeleteCustom != null) {
            IconButton(
              onClick = onDeleteCustom,
              modifier = Modifier.size(44.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "حذف الذكر المضاف",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            IconButton(
              onClick = onToggleFavorite,
              modifier = Modifier.size(44.dp),
            ) {
              Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      // 2. Hero Dhikr Container
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Text(
          text = item.dhikrText,
          style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        )
      }

      // 3. Clean Practical Guidance (no nested boxes)
      if (item.sunnahAction.isNotBlank() || item.modernRevivalNote.isNotBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (item.sunnahAction.isNotBlank()) {
            Text(
              text = buildAnnotatedString {
                withStyle(
                  SpanStyle(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  ),
                ) {
                  append("التطبيق: ")
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                  append(item.sunnahAction)
                }
              },
              style = MaterialTheme.typography.bodyMedium,
            )
          }

          if (item.modernRevivalNote.isNotBlank()) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                  .padding(top = 3.dp)
                  .size(15.dp),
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

      // 4. Optional Repetition Counter (when repeat > 1)
      if (item.repeat > 1) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilledTonalButton(
            onClick = onIncrementCounter,
            modifier = Modifier
              .weight(1f)
              .height(44.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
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
              modifier = Modifier.size(44.dp),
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

      // 5. Optional Gentle "Revived Today" button for Forgotten Sunan
      if (onToggleRevived != null && item.type == ItemType.FORGOTTEN_SUNNAH) {
        FilledTonalButton(
          onClick = onToggleRevived,
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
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
            Text(
              text = "أحييتها اليوم — بارك الله فيك",
              style = MaterialTheme.typography.labelLarge,
            )
          } else {
            Text(
              text = "أحييتها اليوم",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      // 6. Unified Footer Bar: Compact Verified Source + Copy & Share Pills
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .padding(end = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          val shortGrade = item.source.grade.substringBefore(" (").trim()
          val sourceLabel = buildString {
            append(item.source.book.substringBefore(" (").trim())
            if (item.source.number.isNotBlank()) append(" ${item.source.number}")
            if (shortGrade.isNotBlank()) append(" • $shortGrade")
          }
          Text(
            text = sourceLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilledTonalButton(
            onClick = onCopy,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            modifier = Modifier.height(38.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurface,
            ),
          ) {
            Icon(
              imageVector = Icons.Outlined.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "نسخ",
              style = MaterialTheme.typography.labelMedium,
            )
          }

          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            IconButton(
              onClick = onShare,
              modifier = Modifier.size(38.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = "مشاركة",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(17.dp),
              )
            }
          }
        }
      }
    }
  }
}
