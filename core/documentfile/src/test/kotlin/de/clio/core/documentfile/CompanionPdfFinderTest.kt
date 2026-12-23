package de.clio.core.documentfile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CompanionPdfFinderTest {

  @Test
  fun matchesOnlySameBaseNameForStandaloneBook() {
    assertTrue(isCompanionPdf("Book.01.m4a", false, "Book.01.PDF"))
    assertFalse(isCompanionPdf("Book.01.m4a", false, "Book.02.pdf"))
    assertFalse(isCompanionPdf("Book.01.m4a", false, "Book.01.jpg"))
  }

  @Test
  fun includesAllPdfFilesInDedicatedBookFolder() {
    assertTrue(isCompanionPdf("Book", true, "Exercises.pdf"))
    assertFalse(isCompanionPdf("Book", true, "Cover.jpg"))
  }

  @Test
  fun parentStaysInsideGrantedTree() {
    assertEquals("primary:Audiobooks", externalStorageParent("primary:Audiobooks", "primary:Audiobooks/Book.m4a"))
    assertEquals("primary:Audiobooks/Author", externalStorageParent("primary:Audiobooks", "primary:Audiobooks/Author/Book.m4a"))
    assertEquals("primary:", externalStorageParent("primary:", "primary:Book.m4a"))
    assertNull(externalStorageParent("primary:Audiobooks", "primary:AudiobooksElsewhere/Book.m4a"))
    assertNull(externalStorageParent("primary:Audiobooks", "primary:Audiobooks"))
  }

  @Test
  fun providerPathMustContainGrantedRootAndEndAtBook() {
    assertEquals("parent", documentParent("root", "book", listOf("root", "parent", "book")))
    assertEquals("root", documentParent("root", "book", listOf("root", "book")))
    assertNull(documentParent("root", "book", listOf("other", "parent", "book")))
    assertNull(documentParent("root", "book", listOf("root", "parent", "differentBook")))
    assertNull(documentParent("root", "root", listOf("root")))
  }
}
