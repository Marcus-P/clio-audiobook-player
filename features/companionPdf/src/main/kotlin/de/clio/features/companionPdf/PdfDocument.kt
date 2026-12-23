package de.clio.features.companionPdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDResources
import com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File
import kotlin.math.ceil
import kotlin.math.sqrt

internal data class ReadingPage(
  val text: String,
  val images: List<Bitmap>,
)

internal class PdfDocument(
  private val context: Context,
  private val file: File,
) {

  fun pageCount(): Int = withRenderer { it.pageCount }

  fun render(index: Int): Bitmap = withRenderer { renderer ->
    renderer.openPage(index).use { page ->
      val scale = 1800f / maxOf(page.width, page.height)
      val bitmap = Bitmap.createBitmap(
        (page.width * scale).toInt().coerceAtLeast(1),
        (page.height * scale).toInt().coerceAtLeast(1),
        Bitmap.Config.ARGB_8888,
      )
      bitmap.eraseColor(Color.WHITE)
      page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
      bitmap
    }
  }

  fun read(index: Int): ReadingPage {
    PDFBoxResourceLoader.init(context.applicationContext)
    val memory = MemoryUsageSetting.setupTempFileOnly().setTempDir(context.cacheDir)
    return PDDocument.load(file, memory).use { document ->
      val text = PDFTextStripper().apply {
        startPage = index + 1
        endPage = index + 1
        sortByPosition = true
        lineSeparator = " "
        paragraphEnd = "\n\n"
      }.getText(document).trim()
      val images = if (text.isBlank()) {
        emptyList()
      } else {
        extractImages(document.getPage(index).resources)
      }
      ReadingPage(text, images)
    }
  }

  private fun <T> withRenderer(block: (PdfRenderer) -> T): T {
    val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    val renderer = try {
      PdfRenderer(descriptor)
    } catch (e: Exception) {
      descriptor.close()
      throw e
    }
    return renderer.use(block)
  }

  private fun extractImages(resources: PDResources?): List<Bitmap> {
    val seen = mutableSetOf<Any>()
    val images = mutableListOf<Bitmap>()

    fun visit(
      resources: PDResources?,
      depth: Int,
    ) {
      if (resources == null || depth > 8 || images.size >= 8) return
      for (name in resources.xObjectNames) {
        if (images.size >= 8) return
        val objectValue = try {
          resources.getXObject(name) ?: continue
        } catch (_: Exception) {
          continue
        }
        if (!seen.add(objectValue.cosObject)) continue
        when (objectValue) {
          is PDFormXObject -> visit(objectValue.resources, depth + 1)
          is PDImageXObject -> {
            val pixels = objectValue.width.toLong() * objectValue.height
            if (pixels <= 0 || pixels > 64_000_000) continue
            val sample = ceil(sqrt(pixels / 1_000_000.0)).toInt().coerceAtLeast(1)
            val bitmap = try {
              objectValue.getImage(null, sample)
            } catch (_: Exception) {
              null
            }
            if (bitmap != null) images += bitmap
          }
        }
      }
    }

    visit(resources, 0)
    return images
  }
}
