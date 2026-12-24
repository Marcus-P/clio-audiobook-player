package de.clio.features.companionPdf

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation3.runtime.NavEntry
import de.clio.core.common.rootGraphAs
import de.clio.core.documentfile.CachedDocumentFile
import de.clio.core.documentfile.CompanionPdfFinder
import de.clio.core.ui.icons.ClioIcons
import de.clio.navigation.Destination
import de.clio.navigation.NavEntryProvider
import de.clio.navigation.Navigator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.withContext
import java.io.File
import de.clio.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface CompanionPdfGraph {
  val companionPdfFinder: CompanionPdfFinder
  val companionPdfNavigator: Navigator

  @Provides
  @IntoSet
  fun companionPdfNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.CompanionPdf> { destination ->
    NavEntry(destination) {
      val graph = rootGraphAs<CompanionPdfGraph>()
      val finder = remember(graph) { graph.companionPdfFinder }
      val navigator = graph.companionPdfNavigator
      val documents by produceState<List<CachedDocumentFile>?>(null, destination.bookId) {
        value = try {
          finder.find(destination.bookId.toUri())
        } catch (e: CancellationException) {
          throw e
        } catch (_: Exception) {
          emptyList()
        }
      }
      val files = documents
      if (files == null) {
        Scaffold(topBar = { PdfTopBar(navigator::goBack) }) { padding ->
          Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
      } else {
        CompanionPdfScreen(files, navigator::goBack)
      }
    }
  }
}

@Composable
private fun PdfTopBar(onClose: () -> Unit) {
  TopAppBar(
    title = { Text(stringResource(StringsR.string.companion_pdf_title)) },
    navigationIcon = {
      IconButton(onClick = onClose) {
        Icon(ClioIcons.ArrowBack, stringResource(StringsR.string.common_action_close))
      }
    },
  )
}

@Composable
private fun CompanionPdfScreen(
  files: List<CachedDocumentFile>,
  onClose: () -> Unit,
) {
  var selected by rememberSaveable { mutableStateOf(files.singleOrNull()?.uri?.toString()) }
  val file = files.firstOrNull { it.uri.toString() == selected }
  Scaffold(
    topBar = {
      PdfTopBar {
        if (file != null && files.size > 1) selected = null else onClose()
      }
    },
  ) { padding ->
    Box(Modifier.fillMaxSize().padding(padding)) {
      if (file != null) {
        key(file.uri) {
          PdfReader(file)
        }
      } else if (files.isEmpty()) {
        Text(stringResource(StringsR.string.companion_pdf_empty), Modifier.padding(16.dp))
      } else {
        LazyColumn {
          items(files, key = { it.uri.toString() }) { entry ->
            ListItem(
              modifier = Modifier.clickable { selected = entry.uri.toString() },
              leadingContent = { Icon(ClioIcons.Book, contentDescription = null) },
            ) {
              Text(text = entry.name.orEmpty())
            }
          }
        }
      }
    }
  }
}

private sealed interface DocumentState {
  data object Loading : DocumentState
  data object Failed : DocumentState
  data class Ready(
    val document: PdfDocument,
    val count: Int,
  ) : DocumentState
}

@Composable
private fun PdfReader(file: CachedDocumentFile) {
  val context = LocalContext.current.applicationContext
  val state by produceState<DocumentState>(DocumentState.Loading, file.uri) {
    var temporary: File? = null
    try {
      val document = withContext(Dispatchers.IO) {
        val copy = File.createTempFile("companion-", ".pdf", context.cacheDir)
        temporary = copy
        val input = context.contentResolver.openInputStream(file.uri) ?: error("PDF unavailable")
        input.use { source -> copy.outputStream().use { output -> source.copyTo(output) } }
        PdfDocument(copy)
      }
      val count = withContext(Dispatchers.IO) { document.pageCount() }
      check(count > 0)
      value = DocumentState.Ready(document, count)
      awaitCancellation()
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      value = DocumentState.Failed
    } finally {
      temporary?.delete()
    }
  }

  when (val current = state) {
    DocumentState.Loading -> LoadingPdf()
    DocumentState.Failed -> PdfError()
    is DocumentState.Ready -> PdfPages(current.document, current.count)
  }
}

private sealed interface PageState {
  data object Loading : PageState
  data object Failed : PageState
  data class Original(
    val bitmap: Bitmap,
    val noText: Boolean,
  ) : PageState
  data class Reading(val page: ReadingPage) : PageState
}

@Composable
private fun PdfPages(
  document: PdfDocument,
  count: Int,
) {
  var readingRequested by rememberSaveable { mutableStateOf(false) }
  val reading = document.supportsReading && readingRequested
  var savedIndex by rememberSaveable { mutableIntStateOf(0) }
  val index = savedIndex.coerceIn(0, count - 1)
  var fontSize by rememberSaveable { mutableFloatStateOf(18f) }
  Column(Modifier.fillMaxSize()) {
    if (document.supportsReading) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        if (!reading) {
          FilledTonalButton(onClick = { readingRequested = false }) { Text(stringResource(StringsR.string.companion_pdf_original)) }
          TextButton(onClick = { readingRequested = true }) { Text(stringResource(StringsR.string.companion_pdf_reading)) }
        } else {
          TextButton(onClick = { readingRequested = false }) { Text(stringResource(StringsR.string.companion_pdf_original)) }
          FilledTonalButton(onClick = { readingRequested = true }) { Text(stringResource(StringsR.string.companion_pdf_reading)) }
        }
      }
    }
    if (reading) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { fontSize = (fontSize - 2).coerceAtLeast(12f) }, enabled = fontSize > 12f) {
          Icon(ClioIcons.Remove, stringResource(StringsR.string.companion_pdf_smaller))
        }
        Text(fontSize.toInt().toString())
        IconButton(onClick = { fontSize = (fontSize + 2).coerceAtMost(32f) }, enabled = fontSize < 32f) {
          Icon(ClioIcons.Add, stringResource(StringsR.string.companion_pdf_larger))
        }
      }
    }
    Box(Modifier.weight(1f).fillMaxWidth()) {
      key(document, index, reading) {
        PdfPage(document, index, reading, fontSize)
      }
    }
    HorizontalDivider()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = { savedIndex = index - 1 }, enabled = index > 0) {
        Icon(ClioIcons.ChevronLeft, stringResource(StringsR.string.companion_pdf_previous))
      }
      Text(stringResource(StringsR.string.companion_pdf_page, index + 1, count))
      IconButton(onClick = { savedIndex = index + 1 }, enabled = index < count - 1) {
        Icon(ClioIcons.ChevronRight, stringResource(StringsR.string.companion_pdf_next))
      }
    }
  }
}

@Composable
private fun PdfPage(
  document: PdfDocument,
  index: Int,
  reading: Boolean,
  fontSize: Float,
) {
  val state by produceState<PageState>(PageState.Loading, document, index, reading) {
    value = withContext(Dispatchers.IO) {
      try {
        if (reading) {
          val page = try {
            document.read(index)
          } catch (e: CancellationException) {
            throw e
          } catch (_: Exception) {
            null
          }
          if (page == null || page.text.isBlank()) PageState.Original(document.render(index), true) else PageState.Reading(page)
        } else {
          PageState.Original(document.render(index), false)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        PageState.Failed
      }
    }
  }
  when (val current = state) {
    PageState.Loading -> LoadingPdf()
    PageState.Failed -> PdfError()
    is PageState.Original -> Column(Modifier.fillMaxSize()) {
      if (current.noText) {
        Text(stringResource(StringsR.string.companion_pdf_no_text), Modifier.padding(12.dp))
      }
      ZoomableImage(current.bitmap, Modifier.weight(1f))
    }
    is PageState.Reading -> ReadingContent(current.page, fontSize)
  }
}

@Composable
private fun ReadingContent(
  page: ReadingPage,
  fontSize: Float,
) {
  var expanded by remember { mutableStateOf<Bitmap?>(null) }
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text(
      text = page.text,
      fontSize = fontSize.sp,
      lineHeight = (fontSize * 1.4f).sp,
    )
    page.images.forEach { bitmap ->
      Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = stringResource(StringsR.string.companion_pdf_image),
        modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).clickable { expanded = bitmap },
      )
    }
    Text(
      text = stringResource(StringsR.string.companion_pdf_partial),
      style = MaterialTheme.typography.bodySmall,
    )
  }
  expanded?.let { bitmap ->
    Dialog(onDismissRequest = { expanded = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
      Surface(Modifier.fillMaxSize()) {
        Column {
          IconButton(onClick = { expanded = null }) {
            Icon(ClioIcons.Close, stringResource(StringsR.string.common_action_close))
          }
          ZoomableImage(bitmap, Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun ZoomableImage(
  bitmap: Bitmap,
  modifier: Modifier = Modifier,
) {
  var scale by remember { mutableFloatStateOf(1f) }
  var offset by remember { mutableStateOf(Offset.Zero) }
  Column(modifier.fillMaxWidth()) {
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
      val width = constraints.maxWidth.toFloat()
      val height = constraints.maxHeight.toFloat()
      fun clampOffset(value: Offset): Offset = Offset(
        value.x.coerceIn(-width * (scale - 1f) / 2f, width * (scale - 1f) / 2f),
        value.y.coerceIn(-height * (scale - 1f) / 2f, height * (scale - 1f) / 2f),
      )
      val transform = rememberTransformableState { _, zoom, pan, _ ->
        scale = (scale * zoom).coerceIn(1f, 5f)
        offset = clampOffset(offset + pan)
      }
      Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().fillMaxHeight().transformable(transform).graphicsLayer {
          scaleX = scale
          scaleY = scale
          translationX = offset.x
          translationY = offset.y
        },
      )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = {
          scale = (scale - 0.5f).coerceAtLeast(1f)
          offset = Offset.Zero
        },
        enabled = scale > 1f,
      ) {
        Icon(ClioIcons.Remove, stringResource(StringsR.string.companion_pdf_zoom_out))
      }
      Text("${(scale * 100).toInt()}%")
      IconButton(onClick = { scale = (scale + 0.5f).coerceAtMost(5f) }, enabled = scale < 5f) {
        Icon(ClioIcons.Add, stringResource(StringsR.string.companion_pdf_zoom_in))
      }
    }
  }
}

@Composable
private fun LoadingPdf() {
  Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    CircularProgressIndicator()
  }
}

@Composable
private fun PdfError() {
  Text(stringResource(StringsR.string.companion_pdf_error), Modifier.padding(16.dp))
}
