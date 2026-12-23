package de.clio.core.documentfile

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Inject
class CompanionPdfFinder(
  private val context: Context,
  private val factory: CachedDocumentFileFactory,
) {

  suspend fun find(bookUri: Uri): List<CachedDocumentFile> = withContext(Dispatchers.IO) {
    try {
      val book = factory.create(bookUri)
      val candidates = if (book.isDirectory) {
        book.children
      } else {
        parentUri(bookUri)?.let { factory.create(it).children }.orEmpty()
      }
      candidates.filter { candidate ->
        candidate.isFile && isCompanionPdf(book.name, book.isDirectory, candidate.name)
      }.sortedBy { it.name }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun parentUri(uri: Uri): Uri? {
    if (!DocumentsContract.isTreeUri(uri)) return null
    val root = DocumentsContract.getTreeDocumentId(uri)
    val document = DocumentsContract.getDocumentId(uri)
    if (document == root) return null
    val parent = try {
      DocumentsContract.findDocumentPath(context.contentResolver, uri)?.path?.let { documentParent(root, document, it) }
    } catch (_: Exception) {
      null
    } ?: if (uri.authority == "com.android.externalstorage.documents") {
      externalStorageParent(root, document)
    } else {
      null
    }
    return parent?.let { DocumentsContract.buildDocumentUriUsingTree(uri, it) }
  }
}

internal fun isCompanionPdf(
  bookName: String?,
  directory: Boolean,
  candidate: String?,
): Boolean {
  if (candidate == null || !candidate.endsWith(".pdf", ignoreCase = true)) return false
  if (directory) return true
  return bookName != null && bookName.substringBeforeLast('.').equals(candidate.substringBeforeLast('.'), ignoreCase = true)
}

internal fun externalStorageParent(
  root: String,
  document: String,
): String? {
  val rootPrefix = if (root.endsWith(':')) root else "$root/"
  if (!document.startsWith(rootPrefix) || document == root) return null
  return document.substringBeforeLast('/', missingDelimiterValue = document.substringBefore(':') + ":")
}

internal fun documentParent(
  root: String,
  document: String,
  path: List<String>,
): String? {
  val rootIndex = path.indexOf(root)
  if (rootIndex < 0 || path.lastOrNull() != document || path.lastIndex <= rootIndex) return null
  return path[path.lastIndex - 1]
}
