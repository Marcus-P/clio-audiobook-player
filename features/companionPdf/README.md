# Companion PDF (2026-12-23)

Open the companion material from a book's context menu or the playback overflow menu.
Standalone books match PDFs in the same folder by basename (case-insensitive); directory
books offer the PDFs directly in their book folder. Files remain in the selected document tree.
This adds no permission, network request, account, storage schema, or playback-state mutation.

Original mode uses Android PdfRenderer with page navigation, pinch/pan and zoom buttons.
Reading mode extracts text in positional order and reflows it at the selected font size.
Raster XObjects are shown after the text of their source page and can be opened in a zoomable
dialog. Original mode is authoritative for tables, complex layouts, vector or inline graphics,
and textless pages. No OCR. Image extraction is bounded to reduce bitmap allocation.
PDFs may be cached temporarily for random access, then removed on leaving the reader.

## Dependency and attribution

PdfBox-Android 2.0.27.0: [release source](https://github.com/TomRoush/PdfBox-Android/tree/v2.0.27.0)
and [Maven artifact and POM](https://central.sonatype.com/artifact/com.tom-roush/pdfbox-android/2.0.27.0).
The inspected AAR has SHA-256 `30277f879cfd571db2a137582c95516a0d4ea6778e945519bc58ca93d57d88c7`.

The following notices are retained in `app/src/main/assets/third_party/`:

| Component | Terms / provenance |
| --- | --- |
| PdfBox-Android, PDFBox and FontBox | Apache-2.0 and upstream component-specific notices; exact LICENSE.txt and NOTICE.txt from the release tag |
| Bouncy Castle bcprov, bcpkix and bcutil jdk15to18 1.72 | MIT-style license; release-tag LICENSE.html and the text of the runtime LICENSE.java constant |
| Liberation Sans 2.1.5 | SIL Open Font License 1.1; exact [release LICENSE](https://github.com/liberationfonts/liberation-fonts/blob/2.1.5/LICENSE). The actual bundled TTF identifies the version, license and copyright holders. Font remains unmodified and under its own license; reserved font names remain protected. |
| Adobe font metrics, CMaps and glyph lists | Component-specific redistribution terms and notices in the PDFBox release license and original resources; readable glyph-list notices also included |
| Unicode Scripts-10.0.0.txt | Original 2017 copyright and license reference in the AAR; contemporaneous [Unicode copyright and permission notice](https://github.com/unicode-org/icu/blob/release-60-2/icu4c/LICENSE) |

The names above identify source components and their attribution, not an affiliation,
endorsement, app name or feature brand. No third-party logo or proprietary UI assets were added.
The Apache-2.0 code can be included in GPLv3 software; bundled resources retain their own terms.

The POM is not a resolved runtime dependency report. Check the actual Gradle resolved
dependency graph, APK packaging and third-party notices before distributing a binary.
This parser version and its dependencies are older; review their applicable security advisories
and maintenance status. No embedded-file extraction, JavaScript execution or PDF signature
verification is implemented. No claim is made that arbitrary untrusted PDFs are safe.

## Verification

Run the document association unit tests, free debug build and lint with the repository wrapper:

    ./gradlew :core:documentfile:testDebugUnitTest :app:assembleFreeDebug :app:lintFreeDebug

On a small Android device: play a book, open its matching PDF, switch modes, resize text,
open/zoom an image, navigate to a textless page, close the PDF and verify unchanged playback.
Also try an inaccessible, malformed or password-protected PDF and multiple PDFs in a book folder.
