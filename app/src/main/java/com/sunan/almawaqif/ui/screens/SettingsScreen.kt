package com.sunan.almawaqif.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sunan.almawaqif.model.FontSizeTier
import com.sunan.almawaqif.model.SituationCategory
import com.sunan.almawaqif.ui.SunanUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  uiState: SunanUiState,
  isDarkTheme: Boolean,
  onBack: () -> Unit,
  onSelectFontSize: (FontSizeTier) -> Unit,
  onToggleDarkTheme: () -> Unit,
  onAddCustomItem: (title: String, dhikr: String, action: String, category: SituationCategory, source: String) -> Unit,
  onExportBackup: () -> Unit,
  onImportBackup: (String) -> Unit,
) {
  BackHandler(onBack = onBack)

  var showAddDialog by remember { mutableStateOf(false) }
  var showImportDialog by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
          titleContentColor = MaterialTheme.colorScheme.onBackground,
          navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
        ),
        title = {
          Text(
            text = "الإعدادات المتقدمة",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "رجوع",
            )
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 1. Display & Accessibility
      item {
        SettingsSectionCard(title = "العرض وسهولة القراءة") {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "حجم الخط",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )

            // Segmented Pill Control (Emerald selected pill, zero clunky borders)
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                FontSizeTier.entries.forEach { tier ->
                  val selected = uiState.fontSizeTier == tier
                  Surface(
                    onClick = { onSelectFontSize(tier) },
                    shape = CircleShape,
                    color = if (selected) {
                      MaterialTheme.colorScheme.primaryContainer
                    } else {
                      Color.Transparent
                    },
                    modifier = Modifier.weight(1f),
                  ) {
                    Text(
                      text = tier.labelAr,
                      style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      ),
                      color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                      textAlign = TextAlign.Center,
                      modifier = Modifier.padding(vertical = 10.dp),
                    )
                  }
                }
              }
            }

            // Live font size preview
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onToggleDarkTheme() }
              .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.DarkMode,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "الوضع الليلي",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "ألوان داكنة مريحة للقراءة ليلاً",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = isDarkTheme,
              onCheckedChange = { onToggleDarkTheme() },
            )
          }
        }
      }

      // 2. Custom Entries & Backup (Clean Setting Rows — zero clipped text!)
      item {
        SettingsSectionCard(title = "الأذكار المخصصة والنسخ الاحتياطي") {
          SettingsActionRow(
            icon = Icons.Outlined.Add,
            iconTint = MaterialTheme.colorScheme.primary,
            title = "إضافة ذكر أو سنة خاصة",
            subtitle = "تُحفظ محلياً على جهازك فقط • الإضافات: ${uiState.customItemsList.size}",
            onClick = { showAddDialog = true },
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          SettingsActionRow(
            icon = Icons.Outlined.Upload,
            iconTint = MaterialTheme.colorScheme.primary,
            title = "تصدير نسخة احتياطية",
            subtitle = "مشاركة أو حفظ المفضلة والإضافات كملف JSON",
            onClick = onExportBackup,
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          SettingsActionRow(
            icon = Icons.Outlined.Download,
            iconTint = MaterialTheme.colorScheme.secondary,
            title = "استيراد نسخة احتياطية",
            subtitle = "استعادة بياناتك السابقة من نص JSON",
            onClick = { showImportDialog = true },
          )
        }
      }

      // 3. Methodology & Authenticity Standard
      item {
        SettingsSectionCard(title = "منهجية التوثيق") {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "الصحيح والحسن فقط",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = "يلتزم تطبيق «سنن المواقف» بالاقتصار على الأحاديث الصحيحة والحسنة من الصحيحين وحصن المسلم وتخريجات أهل العلم (كالدرر السنية والألباني)، مع فصل نص الحديث المشكول عن الشرح العملي المعاصر.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
          ) {
            Text(
              text = "الإصدار 1.0.0 • يعمل أوفلاين بالكامل بدون إعلانات",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }

  if (showAddDialog) {
    AddCustomItemDialog(
      onDismiss = { showAddDialog = false },
      onConfirm = { title, dhikr, action, category, source ->
        onAddCustomItem(title, dhikr, action, category, source)
        showAddDialog = false
      },
    )
  }

  if (showImportDialog) {
    ImportBackupDialog(
      onDismiss = { showImportDialog = false },
      onImport = { json ->
        onImportBackup(json)
        showImportDialog = false
      },
    )
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
      )
      content()
    }
  }
}

@Composable
private fun SettingsActionRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.size(40.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
private fun AddCustomItemDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, String, String, SituationCategory, String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var dhikr by remember { mutableStateOf("") }
  var action by remember { mutableStateOf("") }
  var source by remember { mutableStateOf("") }
  var selectedCat by remember { mutableStateOf(SituationCategory.HOME) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("إضافة ذكر أو سنة خاصة") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("عنوان الموقف") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = dhikr,
          onValueChange = { dhikr = it },
          label = { Text("نص الذكر أو الدعاء") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = action,
          onValueChange = { action = it },
          label = { Text("التطبيق العملي (اختياري)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = source,
          onValueChange = { source = it },
          label = { Text("المصدر (اختياري)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(
            SituationCategory.HOME,
            SituationCategory.EMOTIONS,
            SituationCategory.FORGOTTEN_SUNNAH,
          ).forEach { cat ->
            FilterChip(
              selected = selectedCat == cat,
              onClick = { selectedCat = cat },
              shape = CircleShape,
              border = null,
              colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
              label = { Text(cat.labelAr, style = MaterialTheme.typography.labelMedium) },
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        enabled = title.isNotBlank() && dhikr.isNotBlank(),
        onClick = { onConfirm(title, dhikr, action, selectedCat, source) },
      ) {
        Text("حفظ")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    },
  )
}

@Composable
private fun ImportBackupDialog(
  onDismiss: () -> Unit,
  onImport: (String) -> Unit,
) {
  var jsonText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("استيراد نسخة احتياطية (JSON)") },
    text = {
      OutlinedTextField(
        value = jsonText,
        onValueChange = { jsonText = it },
        label = { Text("ألصق نص الـ JSON هنا") },
        minLines = 4,
        maxLines = 8,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    confirmButton = {
      TextButton(
        enabled = jsonText.isNotBlank(),
        onClick = { onImport(jsonText) },
      ) {
        Text("استيراد")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("إلغاء")
      }
    },
  )
}
