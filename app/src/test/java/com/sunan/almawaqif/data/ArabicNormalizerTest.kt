package com.sunan.almawaqif.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ArabicNormalizerTest {
  @Test
  fun normalizesTashkeelHamzasAndEndings() {
    val input = "بِسْمِ اللَّهِ، أَإِآ ٱلْحَمْدُ لِلَّهِ عَلَىٰ نِعْمَةٍ"
    val expected = "بسم الله، ااا الحمد لله علي نعمه"
    assertEquals(expected, ArabicNormalizer.normalize(input))
  }

  @Test
  fun handlesEmptyAndWhitespace() {
    assertEquals("", ArabicNormalizer.normalize("   \n\t  "))
  }
}
