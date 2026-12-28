package com.sunan.almawaqif

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sunan.almawaqif.model.SunanItem
import com.sunan.almawaqif.ui.AppDestination
import com.sunan.almawaqif.ui.SunanViewModel
import com.sunan.almawaqif.ui.components.SunanBrandMark
import com.sunan.almawaqif.ui.screens.FavoritesScreen
import com.sunan.almawaqif.ui.screens.ForgottenSunanScreen
import com.sunan.almawaqif.ui.screens.SettingsScreen
import com.sunan.almawaqif.ui.screens.SituationsScreen
import com.sunan.almawaqif.ui.theme.SunanTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        SunanAppRoot(
          onUpdateSystemBars = { isDark ->
            enableEdgeToEdge(
              statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
              navigationBarStyle = if (isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
              } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
              },
            )
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunanAppRoot(
  onUpdateSystemBars: (Boolean) -> Unit = {},
  viewModel: SunanViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val systemDark = isSystemInDarkTheme()
  val isDarkTheme = uiState.darkThemeOverride ?: systemDark

  DisposableEffect(isDarkTheme) {
    onUpdateSystemBars(isDarkTheme)
    onDispose {}
  }
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  fun showMessage(msg: String) {
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
    }
  }

  fun copyItem(item: SunanItem) {
    val text = formatItemForSharing(item)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(item.title, text))
    showMessage("تم نسخ الذكر")
  }

  fun shareItem(item: SunanItem) {
    val text = formatItemForSharing(item)
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة عبر"))
  }

  SunanTheme(
    darkTheme = isDarkTheme,
    fontSizeTier = uiState.fontSizeTier,
  ) {
    if (uiState.isSettingsOpen) {
      SettingsScreen(
        uiState = uiState,
        isDarkTheme = isDarkTheme,
        onBack = { viewModel.setSettingsOpen(false) },
        onSelectFontSize = { tier ->
          viewModel.setFontSizeTier(tier)
          showMessage("حجم الخط: ${tier.labelAr}")
        },
        onToggleDarkTheme = { viewModel.toggleDarkTheme(isDarkTheme) },
        onAddCustomItem = { title, dhikr, action, cat, src ->
          viewModel.addCustomItem(title, dhikr, action, cat, src)
          showMessage("تم حفظ الإضافة")
        },
        onExportBackup = {
          val json = viewModel.exportBackupJson()
          val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, json)
          }
          context.startActivity(Intent.createChooser(intent, "حفظ أو مشاركة النسخة الاحتياطية"))
        },
        onImportBackup = { json ->
          viewModel.importBackupJson(json)
            .onSuccess { count -> showMessage("تم استيراد البيانات ($count عنصر مخصص)") }
            .onFailure { showMessage("تعذر قراءة ملف JSON، تأكد من صحته") }
        },
      )
    } else {
      val headerBg = if (isDarkTheme) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.primary
      val headerFg = if (isDarkTheme) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onPrimary
      val headerSubFg = if (isDarkTheme) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
      val capsuleBg = if (isDarkTheme) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
      val capsuleBorder = if (isDarkTheme) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = headerBg,
              titleContentColor = headerFg,
            ),
            title = {
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                SunanBrandMark(size = 34.dp)
                Column {
                  Text(
                    text = "سنن المواقف",
                    style = MaterialTheme.typography.titleLarge,
                    color = headerFg,
                  )
                  Text(
                    text = "أذكار المواقف والسنن المهجورة",
                    style = MaterialTheme.typography.labelMedium,
                    color = headerSubFg,
                  )
                }
              }
            },
            actions = {
              androidx.compose.material3.Surface(
                shape = CircleShape,
                color = capsuleBg,
                border = BorderStroke(1.dp, capsuleBorder),
                modifier = Modifier.padding(end = 8.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  IconButton(
                    onClick = {
                      val tier = viewModel.cycleFontSize()
                      showMessage("حجم الخط: ${tier.labelAr}")
                    },
                    modifier = Modifier.size(40.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.FormatSize,
                      contentDescription = "تغيير حجم الخط",
                      tint = headerFg,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  IconButton(
                    onClick = { viewModel.toggleDarkTheme(isDarkTheme) },
                    modifier = Modifier.size(40.dp),
                  ) {
                    Icon(
                      imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                      contentDescription = "تبديل الوضع الليلي",
                      tint = if (isDarkTheme) MaterialTheme.colorScheme.secondary else headerFg,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  IconButton(
                    onClick = { viewModel.setSettingsOpen(true) },
                    modifier = Modifier.size(40.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Settings,
                      contentDescription = "الإعدادات المتقدمة",
                      tint = headerFg,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }
            },
          )
        },
        bottomBar = {
          Column {
            androidx.compose.material3.HorizontalDivider(
              color = MaterialTheme.colorScheme.outlineVariant,
            )
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 0.dp,
            ) {
              AppDestination.entries.forEach { destination ->
                val selected = uiState.selectedDestination == destination
                val icon = when (destination) {
                  AppDestination.SITUATIONS ->
                    if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
                  AppDestination.FORGOTTEN_SUNAN ->
                    Icons.Rounded.AutoAwesome
                  AppDestination.FAVORITES ->
                    if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder
                }
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectDestination(destination) },
                  icon = { Icon(imageVector = icon, contentDescription = null) },
                  label = {
                    Text(
                      text = destination.labelAr,
                      style = MaterialTheme.typography.labelMedium,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Crossfade(
          targetState = uiState.selectedDestination,
          modifier = Modifier.padding(innerPadding),
          label = "destination_crossfade",
        ) { dest ->
          when (dest) {
            AppDestination.SITUATIONS -> SituationsScreen(
              uiState = uiState,
              onSearchQueryChange = viewModel::updateSearchQuery,
              onSelectCategory = viewModel::selectCategory,
              onCopy = ::copyItem,
              onShare = ::shareItem,
              onToggleFavorite = { id ->
                val added = viewModel.toggleFavorite(id)
                showMessage(if (added) "أُضيف إلى المفضلة" else "أُزيل من المفضلة")
              },
              onIncrementCounter = viewModel::incrementCounter,
              onResetCounter = viewModel::resetCounter,
              onToggleRevived = { id ->
                val revived = viewModel.toggleRevivedToday(id)
                if (revived) showMessage("بارك الله فيك، تقبل الله")
              },
              onDeleteCustom = { id ->
                viewModel.deleteCustomItem(id)
                showMessage("تم الحذف")
              },
            )

            AppDestination.FORGOTTEN_SUNAN -> ForgottenSunanScreen(
              uiState = uiState,
              onCopy = ::copyItem,
              onShare = ::shareItem,
              onToggleFavorite = { id ->
                val added = viewModel.toggleFavorite(id)
                showMessage(if (added) "أُضيف إلى المفضلة" else "أُزيل من المفضلة")
              },
              onToggleRevived = { id ->
                val revived = viewModel.toggleRevivedToday(id)
                if (revived) showMessage("بارك الله فيك، تقبل الله")
              },
              onDeleteCustom = { id ->
                viewModel.deleteCustomItem(id)
                showMessage("تم الحذف")
              },
            )

            AppDestination.FAVORITES -> FavoritesScreen(
              uiState = uiState,
              onBrowseSituations = { viewModel.selectDestination(AppDestination.SITUATIONS) },
              onCopy = ::copyItem,
              onShare = ::shareItem,
              onToggleFavorite = { id ->
                viewModel.toggleFavorite(id)
                showMessage("أُزيل من المفضلة")
              },
              onIncrementCounter = viewModel::incrementCounter,
              onResetCounter = viewModel::resetCounter,
              onToggleRevived = { id ->
                val revived = viewModel.toggleRevivedToday(id)
                if (revived) showMessage("بارك الله فيك، تقبل الله")
              },
              onDeleteCustom = { id ->
                viewModel.deleteCustomItem(id)
                showMessage("تم الحذف")
              },
            )
          }
        }
      }
    }
  }
}

private fun formatItemForSharing(item: SunanItem): String = buildString {
  append("🌿 ${item.title}\n\n")
  append("${item.dhikrText}\n\n")
  if (item.sunnahAction.isNotBlank()) {
    append("📌 التطبيق العملي: ${item.sunnahAction}\n")
  }
  if (item.modernRevivalNote.isNotBlank()) {
    append("✨ كيف نحييها اليوم؟ ${item.modernRevivalNote}\n")
  }
  append("📚 المصدر: ${item.source.book}")
  if (item.source.number.isNotBlank()) append(" (${item.source.number})")
  if (item.source.grade.isNotBlank()) append(" — ${item.source.grade}")
  append("\n\n— من تطبيق سنن المواقف")
}
