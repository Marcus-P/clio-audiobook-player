# Companion PDF

Open the companion material from a book's context menu or the playback overflow menu.
Standalone books match PDFs in the same folder by basename (case-insensitive); directory
books offer the PDFs directly in their book folder. Files remain in the selected document tree.
This adds no permission, network request, account, storage schema, or playback-state mutation.

## Android capabilities

Original mode uses Android PdfRenderer with page navigation, pinch/pan and zoom buttons
on every supported Android version. The reading-mode toggle is only shown when the
system provides native text extraction. Capabilities are checked at runtime.

| Capability | Required platform or SDK extension |
| --- | --- |
| Original view and zoom | All supported versions (Android 9 and newer) |
| Reflowed text and adjustable font size | Android API 35 or S extension 13 (Android 12 and newer) |
| Extracted raster images with zoom | Android API 36.1 or S extension 18 |

Reading mode uses the platform's text order and displays supported raster images after
the source page's text. The original view remains authoritative for tables, complex
layouts, unsupported graphics and textless pages. No OCR. If text extraction fails or
returns no text, the original page is shown. If image extraction is unavailable or fails,
text remains readable. Displayed images are limited in number and scaled after extraction;
the platform may allocate image data before this limit can be applied.
PDFs may be cached temporarily for random access, then removed on leaving the reader.

## Dependencies and security

Only Android framework PDF APIs are used; no additional PDF parser or associated
third-party libraries or resources are bundled by this feature. Android system and
SDK extension security updates remain relevant. Android recommends a separate isolated
process for rendering untrusted PDFs; this implementation retains the existing in-process
architecture and makes no claim that arbitrary untrusted PDFs are safe.

See the Android API references for
[PdfRenderer.Page](https://developer.android.com/reference/android/graphics/pdf/PdfRenderer.Page),
[PdfRendererPreV.Page](https://developer.android.com/reference/android/graphics/pdf/PdfRendererPreV.Page)
and [PdfRendererPreV](https://developer.android.com/reference/android/graphics/pdf/PdfRendererPreV).

## Verification

Run the document association and capability unit tests, free debug build and lint with
the repository wrapper:

    ./gradlew :core:documentfile:testDebugUnitTest :features:companionPdf:testDebugUnitTest :app:assembleFreeDebug :app:lintFreeDebug

On Android 9, verify original view, zoom and page navigation without a reading toggle.
On devices with text extraction, switch modes, resize text, and navigate to a textless
page. With image extraction available, open and zoom an image. Close the PDF and verify
unchanged playback. Also try inaccessible, malformed or password-protected PDFs and
multiple PDFs in a book folder.
