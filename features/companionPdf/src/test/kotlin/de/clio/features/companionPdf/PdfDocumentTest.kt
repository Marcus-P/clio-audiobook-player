package de.clio.features.companionPdf

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PdfDocumentTest {

  @Test
  fun originalOnlyOnOlderAndroid() {
    assertFalse(supportsPdfReading(28, 0))
    assertFalse(supportsPdfReading(30, 18))
    assertFalse(supportsPdfReading(31, 12))
    assertFalse(supportsPdfReading(34, 12))
  }

  @Test
  fun readingAvailableWithPlatformOrExtension() {
    assertTrue(supportsPdfReading(31, 13))
    assertTrue(supportsPdfReading(34, 18))
    assertTrue(supportsPdfReading(35, 0))
    assertTrue(supportsPdfReading(36, 0))
    assertTrue(supportsPdfReading(37, 0))
  }
}
