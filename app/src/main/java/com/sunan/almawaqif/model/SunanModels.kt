package com.sunan.almawaqif.model

enum class ItemType(val raw: String) {
  DHIKR("dhikr"),
  FORGOTTEN_SUNNAH("forgotten_sunnah");

  companion object {
    fun fromRaw(raw: String): ItemType =
      entries.firstOrNull { it.raw == raw } ?: DHIKR
  }
}

enum class SituationCategory(val id: String, val labelAr: String) {
  ALL("all", "الكل"),
  HOME("home", "في البيت"),
  COMMUTE("commute", "الطريق والسفر"),
  EMOTIONS("emotions", "ضيق وقلق"),
  SLEEP("sleep", "النوم والاستيقاظ"),
  PEOPLE("people", "مع الناس"),
  FORGOTTEN_SUNNAH("forgotten_sunnah", "السنن المهجورة");

  companion object {
    fun fromId(id: String): SituationCategory =
      entries.firstOrNull { it.id == id } ?: HOME
  }
}

data class HadithSource(
  val book: String,
  val number: String,
  val grade: String,
)

data class SunanItem(
  val id: String,
  val type: ItemType,
  val category: SituationCategory,
  val title: String,
  val keywords: List<String>,
  val dhikrText: String,
  val sunnahAction: String,
  val modernRevivalNote: String,
  val repeat: Int,
  val source: HadithSource,
  val isCustom: Boolean = false,
  val searchIndex: String = "",
)

enum class FontSizeTier(val scale: Float, val labelAr: String) {
  NORMAL(1.0f, "عادي"),
  LARGE(1.2f, "كبير"),
  EXTRA_LARGE(1.4f, "أكبر");

  fun next(): FontSizeTier = when (this) {
    NORMAL -> LARGE
    LARGE -> EXTRA_LARGE
    EXTRA_LARGE -> NORMAL
  }

  companion object {
    fun fromOrdinalSafe(ordinal: Int): FontSizeTier =
      entries.getOrNull(ordinal) ?: NORMAL
  }
}
