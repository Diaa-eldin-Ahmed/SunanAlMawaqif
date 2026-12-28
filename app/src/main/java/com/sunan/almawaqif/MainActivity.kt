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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
      val heroBg = if (isDarkTheme) {
        MaterialTheme.colorScheme.surfaceContainerLow
      } else {
        MaterialTheme.colorScheme.primary
      }
      val heroFg = if (isDarkTheme) {
        MaterialTheme.colorScheme.onBackground
      } else {
        MaterialTheme.colorScheme.onPrimary
      }
      val heroSubFg = if (isDarkTheme) {
        MaterialTheme.colorScheme.onSurfaceVariant
      } else {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
      }
      val actionBtnBg = if (isDarkTheme) {
        MaterialTheme.colorScheme.surfaceVariant
      } else {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
      }
      val searchBg = if (isDarkTheme) {
        MaterialTheme.colorScheme.surfaceVariant
      } else {
        Color.White
      }

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          Surface(
            color = heroBg,
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              // Top Brand & Action Row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  SunanBrandMark(size = 42.dp)
                  Column {
                    Text(
                      text = "سنن المواقف",
                      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                      color = heroFg,
                    )
                    Text(
                      text = "${uiState.allItems.size} ذكراً وسنةً صحيحة",
                      style = MaterialTheme.typography.labelMedium,
                      color = heroSubFg,
                    )
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Surface(
                    onClick = {
                      val tier = viewModel.cycleFontSize()
                      showMessage("حجم الخط: ${tier.labelAr}")
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = actionBtnBg,
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Outlined.FormatSize,
                        contentDescription = "تغيير حجم الخط",
                        tint = heroFg,
                        modifier = Modifier.size(19.dp),
                      )
                    }
                  }
                  Surface(
                    onClick = { viewModel.toggleDarkTheme(isDarkTheme) },
                    shape = RoundedCornerShape(12.dp),
                    color = actionBtnBg,
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = "تبديل الوضع الليلي",
                        tint = if (isDarkTheme) MaterialTheme.colorScheme.secondary else heroFg,
                        modifier = Modifier.size(19.dp),
                      )
                    }
                  }
                  Surface(
                    onClick = { viewModel.setSettingsOpen(true) },
                    shape = RoundedCornerShape(12.dp),
                    color = actionBtnBg,
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "الإعدادات والمحتوى",
                        tint = heroFg,
                        modifier = Modifier.size(19.dp),
                      )
                    }
                  }
                }
              }

              // Integrated Search Bar (on Situations tab)
              if (uiState.selectedDestination == AppDestination.SITUATIONS) {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(16.dp),
                  color = searchBg,
                  shadowElevation = if (isDarkTheme) 0.dp else 2.dp,
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                      .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Search,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                    BasicTextField(
                      value = uiState.searchQuery,
                      onValueChange = viewModel::updateSearchQuery,
                      singleLine = true,
                      textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                      ),
                      cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                      modifier = Modifier.weight(1f),
                      decorationBox = { innerTextField ->
                        if (uiState.searchQuery.isEmpty()) {
                          Text(
                            text = "ابحث عن موقفك (زعلان، سفر، نوم...)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                        innerTextField()
                      },
                    )
                    if (uiState.searchQuery.isNotEmpty()) {
                      IconButton(
                        onClick = { viewModel.updateSearchQuery("") },
                        modifier = Modifier.size(34.dp),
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
            }
          }
        },
        bottomBar = {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(64.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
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
                  val contentColor = if (selected) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  }

                  Column(
                    modifier = Modifier
                      .weight(1f)
                      .height(64.dp)
                      .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                      ) { viewModel.selectDestination(destination) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                  ) {
                    // Sleek Top Indicator Bar
                    if (selected) {
                      Box(
                        modifier = Modifier
                          .width(40.dp)
                          .height(3.dp)
                          .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp),
                          ),
                      )
                    } else {
                      Spacer(modifier = Modifier.height(3.dp))
                    }

                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(3.dp),
                      modifier = Modifier.padding(bottom = 8.dp),
                    ) {
                      Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp),
                      )
                      Text(
                        text = destination.labelAr,
                        style = MaterialTheme.typography.labelMedium.copy(
                          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = contentColor,
                        maxLines = 1,
                      )
                    }
                  }
                }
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
