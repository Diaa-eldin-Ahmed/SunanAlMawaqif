package com.sunan.almawaqif.data

import android.content.Context
import com.sunan.almawaqif.model.FontSizeTier
import com.sunan.almawaqif.model.HadithSource
import com.sunan.almawaqif.model.ItemType
import com.sunan.almawaqif.model.SituationCategory
import com.sunan.almawaqif.model.SunanItem
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class SunanRepository(private val context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadAllItems(): List<SunanItem> {
    val builtIn = loadBuiltInItems()
    val custom = loadCustomItems()
    return builtIn + custom
  }

  private fun loadBuiltInItems(): List<SunanItem> {
    val jsonString = context.assets.open("adhkar.json").bufferedReader(Charsets.UTF_8).use {
      it.readText()
    }
    val root = JSONObject(jsonString)
    val array = root.getJSONArray("items")
    return parseItemsArray(array, isCustom = false)
  }

  fun loadCustomItems(): List<SunanItem> {
    val raw = prefs.getString(KEY_CUSTOM_ITEMS, null) ?: return emptyList()
    return runCatching {
      parseItemsArray(JSONArray(raw), isCustom = true)
    }.getOrDefault(emptyList())
  }

  fun addCustomItem(
    title: String,
    dhikrText: String,
    sunnahAction: String,
    category: SituationCategory,
    sourceBook: String,
  ): List<SunanItem> {
    val current = loadCustomItems().toMutableList()
    val id = "custom-${System.currentTimeMillis()}"
    val newItem = buildSunanItem(
      id = id,
      type = if (category == SituationCategory.FORGOTTEN_SUNNAH) {
        ItemType.FORGOTTEN_SUNNAH
      } else {
        ItemType.DHIKR
      },
      category = category,
      title = title.trim(),
      keywords = emptyList(),
      dhikrText = dhikrText.trim(),
      sunnahAction = sunnahAction.trim().ifBlank { "ذكر مضاف شخصياً" },
      modernRevivalNote = "",
      repeat = 1,
      source = HadithSource(
        book = sourceBook.trim().ifBlank { "إضافة شخصية" },
        number = "",
        grade = "مضاف محلياً",
      ),
      isCustom = true,
    )
    current.add(0, newItem)
    saveCustomItems(current)
    return current
  }

  fun deleteCustomItem(id: String): List<SunanItem> {
    val updated = loadCustomItems().filterNot { it.id == id }
    saveCustomItems(updated)
    return updated
  }

  private fun saveCustomItems(items: List<SunanItem>) {
    val array = JSONArray()
    items.forEach { item ->
      array.put(itemToJson(item))
    }
    prefs.edit().putString(KEY_CUSTOM_ITEMS, array.toString()).apply()
  }

  fun getFavorites(): Set<String> =
    prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

  fun toggleFavorite(id: String): Set<String> {
    val next = getFavorites().toMutableSet()
    if (!next.add(id)) {
      next.remove(id)
    }
    prefs.edit().putStringSet(KEY_FAVORITES, next).apply()
    return next
  }

  fun getFontSizeTier(): FontSizeTier =
    FontSizeTier.fromOrdinalSafe(prefs.getInt(KEY_FONT_TIER, FontSizeTier.NORMAL.ordinal))

  fun setFontSizeTier(tier: FontSizeTier) {
    prefs.edit().putInt(KEY_FONT_TIER, tier.ordinal).apply()
  }

  fun getDarkThemePreference(): Boolean? {
    if (!prefs.contains(KEY_DARK_THEME)) return null
    return prefs.getBoolean(KEY_DARK_THEME, false)
  }

  fun setDarkThemePreference(isDark: Boolean) {
    prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
  }

  fun getRevivedTodayIds(): Set<String> {
    val todayKey = currentDayKey()
    val savedDay = prefs.getString(KEY_REVIVED_DAY, "")
    if (savedDay != todayKey) {
      prefs.edit()
        .putString(KEY_REVIVED_DAY, todayKey)
        .putStringSet(KEY_REVIVED_IDS, emptySet())
        .apply()
      return emptySet()
    }
    return prefs.getStringSet(KEY_REVIVED_IDS, emptySet())?.toSet() ?: emptySet()
  }

  fun toggleRevivedToday(id: String): Set<String> {
    val current = getRevivedTodayIds().toMutableSet()
    if (!current.add(id)) {
      current.remove(id)
    }
    prefs.edit()
      .putString(KEY_REVIVED_DAY, currentDayKey())
      .putStringSet(KEY_REVIVED_IDS, current)
      .apply()
    return current
  }

  fun getDailyForgottenSunnah(items: List<SunanItem>): SunanItem? {
    val sunan = items.filter { it.type == ItemType.FORGOTTEN_SUNNAH && !it.isCustom }
    if (sunan.isEmpty()) return null
    val cal = Calendar.getInstance()
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    return sunan[dayOfYear % sunan.size]
  }

  fun exportBackupJson(): String {
    val root = JSONObject()
    root.put("app", "SunanAlMawaqif")
    root.put("version", 1)
    root.put("favorites", JSONArray(getFavorites().toList()))
    val customArray = JSONArray()
    loadCustomItems().forEach { customArray.put(itemToJson(it)) }
    root.put("customItems", customArray)
    return root.toString(2)
  }

  fun importBackupJson(json: String): Result<Int> = runCatching {
    val root = JSONObject(json)
    val favArray = root.optJSONArray("favorites")
    if (favArray != null) {
      val favs = getFavorites().toMutableSet()
      for (i in 0 until favArray.length()) {
        val id = favArray.optString(i)
        if (id.isNotBlank()) favs.add(id)
      }
      prefs.edit().putStringSet(KEY_FAVORITES, favs).apply()
    }
    var importedCustomCount = 0
    val customArray = root.optJSONArray("customItems")
    if (customArray != null) {
      val existing = loadCustomItems().associateBy { it.id }.toMutableMap()
      val parsed = parseItemsArray(customArray, isCustom = true)
      parsed.forEach {
        existing[it.id] = it
        importedCustomCount++
      }
      saveCustomItems(existing.values.toList())
    }
    importedCustomCount
  }

  private fun currentDayKey(): String {
    val cal = Calendar.getInstance()
    return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
  }

  private fun parseItemsArray(array: JSONArray, isCustom: Boolean): List<SunanItem> {
    val list = ArrayList<SunanItem>(array.length())
    for (i in 0 until array.length()) {
      val obj = array.getJSONObject(i)
      val kwArray = obj.optJSONArray("keywords")
      val keywords = buildList {
        if (kwArray != null) {
          for (j in 0 until kwArray.length()) {
            add(kwArray.optString(j))
          }
        }
      }
      val srcObj = obj.optJSONObject("source")
      val source = HadithSource(
        book = srcObj?.optString("book").orEmpty(),
        number = srcObj?.optString("number").orEmpty(),
        grade = srcObj?.optString("grade").orEmpty(),
      )
      list.add(
        buildSunanItem(
          id = obj.getString("id"),
          type = ItemType.fromRaw(obj.optString("type", "dhikr")),
          category = SituationCategory.fromId(obj.optString("category", "home")),
          title = obj.getString("title"),
          keywords = keywords,
          dhikrText = obj.getString("dhikr_text"),
          sunnahAction = obj.optString("sunnah_action", ""),
          modernRevivalNote = obj.optString("modern_revival_note", ""),
          repeat = obj.optInt("repeat", 1).coerceAtLeast(1),
          source = source,
          isCustom = isCustom,
        ),
      )
    }
    return list
  }

  private fun buildSunanItem(
    id: String,
    type: ItemType,
    category: SituationCategory,
    title: String,
    keywords: List<String>,
    dhikrText: String,
    sunnahAction: String,
    modernRevivalNote: String,
    repeat: Int,
    source: HadithSource,
    isCustom: Boolean,
  ): SunanItem {
    val rawSearchable = buildString {
      append(title).append(' ')
      append(dhikrText).append(' ')
      append(sunnahAction).append(' ')
      append(modernRevivalNote).append(' ')
      append(category.labelAr).append(' ')
      keywords.forEach { append(it).append(' ') }
    }
    return SunanItem(
      id = id,
      type = type,
      category = category,
      title = title,
      keywords = keywords,
      dhikrText = dhikrText,
      sunnahAction = sunnahAction,
      modernRevivalNote = modernRevivalNote,
      repeat = repeat,
      source = source,
      isCustom = isCustom,
      searchIndex = ArabicNormalizer.normalize(rawSearchable),
    )
  }

  private fun itemToJson(item: SunanItem): JSONObject = JSONObject().apply {
    put("id", item.id)
    put("type", item.type.raw)
    put("category", item.category.id)
    put("title", item.title)
    put("keywords", JSONArray(item.keywords))
    put("dhikr_text", item.dhikrText)
    put("sunnah_action", item.sunnahAction)
    put("modern_revival_note", item.modernRevivalNote)
    put("repeat", item.repeat)
    put(
      "source",
      JSONObject().apply {
        put("book", item.source.book)
        put("number", item.source.number)
        put("grade", item.source.grade)
      },
    )
  }

  companion object {
    private const val PREFS_NAME = "sunan_almawaqif_prefs_v1"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_FONT_TIER = "font_tier"
    private const val KEY_DARK_THEME = "dark_theme"
    private const val KEY_REVIVED_DAY = "revived_day"
    private const val KEY_REVIVED_IDS = "revived_ids"
    private const val KEY_CUSTOM_ITEMS = "custom_items_json"
  }
}
