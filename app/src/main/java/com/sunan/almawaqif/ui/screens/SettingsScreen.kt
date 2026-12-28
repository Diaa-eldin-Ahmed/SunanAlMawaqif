package com.sunan.almawaqif.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    topBar = {
      TopAppBar(
        title = { Text("الإعدادات المتقدمة") },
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
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. Display & Accessibility
      item {
        SettingsSectionCard(title = "العرض وسهولة القراءة") {
          Text(
            text = "حجم الخط",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FontSizeTier.entries.forEach { tier ->
              FilterChip(
                selected = uiState.fontSizeTier == tier,
                onClick = { onSelectFontSize(tier) },
                modifier = Modifier.weight(1f).height(44.dp),
                label = {
                  Text(
                    text = tier.labelAr,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  )
                },
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "الوضع الليلي",
                style = MaterialTheme.typography.bodyMedium,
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

      // 2. Custom Entries & Backup
      item {
        SettingsSectionCard(title = "الأذكار المخصصة والنسخ الاحتياطي") {
          Text(
            text = "تُحفظ الإضافات والمفضلة محلياً على جهازك فقط. عدد إضافاتك الحالية: ${uiState.customItemsList.size}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("إضافة ذكر أو سنة خاصة")
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onExportBackup,
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Icon(Icons.Outlined.Upload, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("تصدير JSON")
            }
            OutlinedButton(
              onClick = { showImportDialog = true },
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Icon(Icons.Outlined.Download, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("استيراد JSON")
            }
          }
        }
      }

      // 3. Methodology & Authenticity Standard
      item {
        SettingsSectionCard(title = "منهجية التوثيق") {
          Text(
            text = "يلتزم تطبيق «سنن المواقف» بالاقتصار على الأحاديث الصحيحة والحسنة من الصحيحين وحصن المسلم وتخريجات أهل العلم (كالدرر السنية والألباني)، مع فصل نص الحديث المشكول عن الشرح العملي المعاصر.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "الإصدار 1.0.0 — يعمل أوفلاين بالكامل بدون إعلانات.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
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
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      content()
    }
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
