package com.sunan.almawaqif.data

object ArabicNormalizer {
  private val TASHKEEL_AND_TATWEEL = Regex("[\u064B-\u065F\u0670\u0640]")
  private val MULTI_SPACE = Regex("\\s+")

  fun normalize(input: String): String {
    if (input.isBlank()) return ""
    val stripped = TASHKEEL_AND_TATWEEL.replace(input, "")
    val sb = StringBuilder(stripped.length)
    for (ch in stripped) {
      val mapped = when (ch) {
        'أ', 'إ', 'آ', 'ٱ' -> 'ا'
        'ى' -> 'ي'
        'ة' -> 'ه'
        'ؤ' -> 'و'
        'ئ' -> 'ي'
        else -> ch
      }
      sb.append(mapped)
    }
    return MULTI_SPACE.replace(sb.toString().trim().lowercase(), " ")
  }
}
