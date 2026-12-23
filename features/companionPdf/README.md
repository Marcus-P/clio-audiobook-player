# Companion PDF (2026-12-23)

Open the companion material from a book's context menu or the playback overflow menu.
Standalone books match PDFs in the same folder by basename (case-insensitive); directory
books offer the PDFs directly in their book folder. Files remain in the selected document tree.
This adds no permission, network request, account, storage schema, or playback-state mutation.

Original mode uses Android PdfRenderer with page navigation, pinch/pan and zoom buttons.
Reading mode extracts text in positional order and reflows it at the selected font size.
Raster XObjects are shown after the text of their source page and can be opened in a zoomable
dialog. Original mode is authoritative for tables, complex layouts, vector or inline graphics,
and textless pages. No OCR. Image extraction is bounded to avoid unbounded bitmap allocation.
PDFs may be cached temporarily for random access, then removed on leaving the reader.

## Dependency and distribution notices

PdfBox-Android 2.0.27.0 (Apache-2.0), including FontBox and bundled resources:
https://github.com/TomRoush/PdfBox-Android/tree/v2.0.27.0
and https://central.sonatype.com/artifact/com.tom-roush/pdfbox-android/2.0.27.0.
Its POM declares Bouncy Castle bcprov, bcpkix and bcutil jdk15to18 1.72 (MIT-style license).
Apache-2.0 and MIT-style terms are compatible with GPLv3; the upstream LICENSE/NOTICE
and Bouncy Castle license are retained in app assets under third_party. The new parser is
intended for trusted local companion documents; track parser/security updates. Before distributing
a modified APK, review the resolved dependency tree, notices and corresponding source.

## Verification

Run the document association unit tests, free debug build and lint with the repository wrapper:

    ./gradlew --no-scan :core:documentfile:testDebugUnitTest :app:assembleFreeDebug :app:lintFreeDebug

On a small Android device: play a book, open its matching PDF, switch modes, resize text,
open/zoom an image, navigate to a textless page, close the PDF and verify unchanged playback.
Also try an inaccessible, malformed or password-protected PDF and multiple PDFs in a book folder.
