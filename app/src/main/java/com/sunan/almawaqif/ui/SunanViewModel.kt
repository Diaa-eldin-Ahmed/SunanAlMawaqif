package com.sunan.almawaqif.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.sunan.almawaqif.data.ArabicNormalizer
import com.sunan.almawaqif.data.SunanRepository
import com.sunan.almawaqif.model.FontSizeTier
import com.sunan.almawaqif.model.ItemType
import com.sunan.almawaqif.model.SituationCategory
import com.sunan.almawaqif.model.SunanItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppDestination(val labelAr: String) {
  SITUATIONS("المواقف"),
  FORGOTTEN_SUNAN("السنن المهجورة"),
  FAVORITES("المفضلة"),
}

data class SunanUiState(
  val allItems: List<SunanItem> = emptyList(),
  val selectedDestination: AppDestination = AppDestination.SITUATIONS,
  val selectedCategory: SituationCategory = SituationCategory.ALL,
  val searchQuery: String = "",
  val favoriteIds: Set<String> = emptySet(),
  val revivedTodayIds: Set<String> = emptySet(),
  val dailySunnah: SunanItem? = null,
  val fontSizeTier: FontSizeTier = FontSizeTier.NORMAL,
  val darkThemeOverride: Boolean? = null,
  val counters: Map<String, Int> = emptyMap(),
  val isSettingsOpen: Boolean = false,
) {
  val filteredSituations: List<SunanItem>
    get() {
      val normQuery = ArabicNormalizer.normalize(searchQuery)
      return allItems.filter { item ->
        val matchesCategory = when {
          normQuery.isNotEmpty() -> true
          selectedCategory == SituationCategory.ALL -> true
          else -> item.category == selectedCategory
        }
        val matchesQuery = if (normQuery.isEmpty()) {
          true
        } else {
          item.searchIndex.contains(normQuery)
        }
        matchesCategory && matchesQuery
      }
    }

  val forgottenSunanList: List<SunanItem>
    get() {
      val normQuery = ArabicNormalizer.normalize(searchQuery)
      return allItems.filter { item ->
        item.type == ItemType.FORGOTTEN_SUNNAH &&
          (normQuery.isEmpty() || item.searchIndex.contains(normQuery))
      }
    }

  val favoriteItemsList: List<SunanItem>
    get() = allItems.filter { it.id in favoriteIds }

  val customItemsList: List<SunanItem>
    get() = allItems.filter { it.isCustom }
}

class SunanViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = SunanRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(SunanUiState())
  val uiState: StateFlow<SunanUiState> = _uiState.asStateFlow()

  init {
    refreshData()
  }

  fun refreshData() {
    val items = repo.loadAllItems()
    _uiState.update { state ->
      state.copy(
        allItems = items,
        favoriteIds = repo.getFavorites(),
        revivedTodayIds = repo.getRevivedTodayIds(),
        dailySunnah = repo.getDailyForgottenSunnah(items),
        fontSizeTier = repo.getFontSizeTier(),
        darkThemeOverride = repo.getDarkThemePreference(),
      )
    }
  }

  fun selectDestination(destination: AppDestination) {
    _uiState.update { it.copy(selectedDestination = destination) }
  }

  fun selectCategory(category: SituationCategory) {
    _uiState.update { it.copy(selectedCategory = category) }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun toggleFavorite(id: String): Boolean {
    val updated = repo.toggleFavorite(id)
    _uiState.update { it.copy(favoriteIds = updated) }
    return id in updated
  }

  fun toggleRevivedToday(id: String): Boolean {
    val updated = repo.toggleRevivedToday(id)
    _uiState.update { it.copy(revivedTodayIds = updated) }
    return id in updated
  }

  fun incrementCounter(id: String, target: Int) {
    _uiState.update { state ->
      val current = state.counters[id] ?: 0
      val next = if (current >= target) 0 else current + 1
      state.copy(counters = state.counters + (id to next))
    }
  }

  fun resetCounter(id: String) {
    _uiState.update { state ->
      state.copy(counters = state.counters - id)
    }
  }

  fun cycleFontSize(): FontSizeTier {
    val next = _uiState.value.fontSizeTier.next()
    repo.setFontSizeTier(next)
    _uiState.update { it.copy(fontSizeTier = next) }
    return next
  }

  fun setFontSizeTier(tier: FontSizeTier) {
    repo.setFontSizeTier(tier)
    _uiState.update { it.copy(fontSizeTier = tier) }
  }

  fun toggleDarkTheme(currentIsDark: Boolean) {
    val next = !currentIsDark
    repo.setDarkThemePreference(next)
    _uiState.update { it.copy(darkThemeOverride = next) }
  }

  fun setSettingsOpen(open: Boolean) {
    _uiState.update { it.copy(isSettingsOpen = open) }
  }

  fun addCustomItem(
    title: String,
    dhikrText: String,
    sunnahAction: String,
    category: SituationCategory,
    sourceBook: String,
  ) {
    repo.addCustomItem(title, dhikrText, sunnahAction, category, sourceBook)
    refreshData()
  }

  fun deleteCustomItem(id: String) {
    repo.deleteCustomItem(id)
    refreshData()
  }

  fun exportBackupJson(): String = repo.exportBackupJson()

  fun importBackupJson(json: String): Result<Int> {
    val result = repo.importBackupJson(json)
    if (result.isSuccess) {
      refreshData()
    }
    return result
  }
}
