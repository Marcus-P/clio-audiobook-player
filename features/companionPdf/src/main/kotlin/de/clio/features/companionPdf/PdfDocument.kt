package de.clio.features.companionPdf

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.graphics.pdf.PdfRendererPreV
import android.graphics.pdf.component.PdfPageImageObject
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.ext.SdkExtensions
import androidx.annotation.RequiresApi
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import java.io.File
import kotlin.math.sqrt

internal data class ReadingPage(
  val text: String,
  val images: List<Bitmap>,
)

internal fun supportsPdfReading(
  sdkInt: Int,
  sExtensionVersion: Int,
): Boolean = sdkInt >= 35 || (sdkInt >= 31 && sExtensionVersion >= 13)

internal class PdfDocument(private val file: File) {

  val supportsReading: Boolean
    get() = supportsPdfReading(
      sdkInt = Build.VERSION.SDK_INT,
      sExtensionVersion = if (Build.VERSION.SDK_INT >= 31) SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) else 0,
    )

  fun pageCount(): Int = withRenderer(file, ::PdfRenderer) { it.pageCount }

  fun render(index: Int): Bitmap = withRenderer(file, ::PdfRenderer) { renderer ->
    renderer.openPage(index).use { page ->
      val scale = 1800f / maxOf(page.width, page.height)
      val bitmap = createBitmap(
        (page.width * scale).toInt().coerceAtLeast(1),
        (page.height * scale).toInt().coerceAtLeast(1),
        Bitmap.Config.ARGB_8888,
      )
      bitmap.eraseColor(Color.WHITE)
      page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
      bitmap
    }
  }

  fun read(index: Int): ReadingPage = when {
    Build.VERSION.SDK_INT >= 36 && Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1 -> readPlatform(index)
    Build.VERSION.SDK_INT >= 31 && SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 18 -> ExtensionPdfReader.read(file, index)
    Build.VERSION.SDK_INT >= 35 -> readPlatform(index)
    Build.VERSION.SDK_INT >= 31 && SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 13 -> ExtensionPdfReader.read(file, index)
    else -> error("PDF reading mode unavailable")
  }

  @RequiresApi(35)
  private fun readPlatform(index: Int): ReadingPage = withRenderer(file, ::PdfRenderer) { renderer ->
    renderer.openPage(index).use { page ->
      val text = page.textContents.joinToString("\n\n") { it.text }.trim()
      val images = if (text.isNotBlank() && Build.VERSION.SDK_INT >= 36 &&
        Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1
      ) {
        readImages {
          page.pageObjects.asSequence().mapNotNull { (it.second as? PdfPageImageObject)?.bitmap }
        }
      } else {
        emptyList()
      }
      ReadingPage(text, images)
    }
  }
}

private object ExtensionPdfReader {
  fun read(
    file: File,
    index: Int,
  ): ReadingPage {
    if (Build.VERSION.SDK_INT >= 31 && SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 13) {
      return withRenderer(file, ::PdfRendererPreV) { renderer ->
        renderer.openPage(index).use { page ->
          val text = page.textContents.joinToString("\n\n") { it.text }.trim()
          val images = if (text.isNotBlank() && SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 18) {
            readImages {
              page.pageObjects.asSequence().mapNotNull { (it.second as? PdfPageImageObject)?.bitmap }
            }
          } else {
            emptyList()
          }
          ReadingPage(text, images)
        }
      }
    }
    error("PDF reading mode unavailable")
  }
}

private fun <T : AutoCloseable, R> withRenderer(
  file: File,
  create: (ParcelFileDescriptor) -> T,
  block: (T) -> R,
): R {
  val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
  val renderer = try {
    create(descriptor)
  } catch (e: Exception) {
    descriptor.close()
    throw e
  }
  return renderer.use(block)
}

private fun readImages(extract: () -> Sequence<Bitmap>): List<Bitmap> = try {
  extract().take(8).mapNotNull { bitmap ->
    val pixels = bitmap.width.toLong() * bitmap.height
    when {
      pixels <= 0 || pixels > 64_000_000 -> null
      pixels <= 1_000_000 -> bitmap
      else -> {
        val scale = sqrt(1_000_000.0 / pixels)
        bitmap.scale(
          (bitmap.width * scale).toInt().coerceAtLeast(1),
          (bitmap.height * scale).toInt().coerceAtLeast(1),
          true,
        )
      }
    }
  }.toList()
} catch (_: Exception) {
  emptyList()
}
