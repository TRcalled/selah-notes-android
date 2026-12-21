# L∫NK — Selah Notes (Android)

> **L∫NK** — *"Life Is Nothing without the King"*

A calm, lightweight, **100% offline-first** Android notes app for Christians, crafted in Kotlin, Jetpack Compose, Material 3, and Room. Built so you stay focused during live sermons and quiet devotions—with zero ads, zero accounts, and zero app-switching.

---

## What's New in v1.1.1 — WYSIWYG Rich Editor & Themed Export

- **Google Docs-Level WYSIWYG Block & Span Editor:** Structured `RichDocument` engine (`Paragraph`, `Heading 1`, `Heading 2`, `Bullet`, `Numbered`, `Checkbox`, `Callout`, `Divider ∫`) with strict 1:1 `OffsetMapping.Identity` inline spans (**Bold**, *Italic*, Underline, Strikethrough, 4 calm Highlight tones, and live VerseRef highlights)—zero raw Markdown clutter and zero `OffsetMapping` crashes.
- **Non-Destructive Upgrade (`Migration(3, 4)`):** Adds `richContentJson` alongside synced plain text `body` so every note from `v1.0.0`/`v1.1.0` upgrades losslessly with Search, Backup, Mentor Check-In, and Remember & Reflect intact.
- **Beginner-Friendly Calm UX:** Subtle `"Saved"` indicator, collapsed mode header with 1-tap starter templates, **Focus Mode**, simple 5-item primary IME bar (`Aa`, `☑ List`, `Verse`, `Photo`, `Tidy`), expandable GDocs formatting ribbon (`Undo`/`Redo`, inline styles, highlights, headings, lists, callout, divider, indent/outdent), live as-you-type triggers (`- `, `* `, `1. `, `[] `, `# `, `## `, `>> `, `---`, English/Tagalog shorthand verses), and offline BSB verse quote insertion inside `CalmVerseBottomSheet`.
- **Unified Share & Export (`.pdf`, `.docx`, Quote Poster, Clean Text):** Native `PdfDocument` export with bundled `Newsreader`, `Plus Jakarta Sans`, and `JetBrains Mono` typography; lightweight pure-Kotlin OOXML `.docx` generator (`ZipOutputStream`, zero Apache POI bloat) with strict XML escaping and embedded images; 4:5 editorial `.png` Quote Poster; 3 Document Themes (**Warm Parchment**, **Classic Print**, **Night Vellum**); and both SAF **Save file** and `FileProvider` **Share**.

## What's New in v1.1.0 — Human Craft Redesign

- **Bundled Editorial Typography (100% Offline):** Ships static `.ttf` weights for **Newsreader**, **Literata**, **Plus Jakarta Sans**, and **JetBrains Mono** with dark-mode optical compensation (+1sp leading, +0.08sp tracking, capped display weight) and a `640dp` tablet reading measure.
- **Custom Calligraphic `∫` Brand System & Christ-Centered Boot Reveal:** Replaces raw Unicode `U+222B` with custom `LinkIntegralMark`, `LinkWordmark`, and `IntegralChapterDivider` graphics anchored in Colossians 1:17. Upgrades the cold-launch flourish to a reverent ~1.3s sequence culminating in `J E S U S  C H R I S T` · *Colossians 1:17* (tap-to-skip, Reduce Motion aware).
- **De-Carded Canvas, Bespoke Strokes & Sanctuary Glass:** Removes nested card clutter in favor of open paper/vellum canvas separated by `0.8dp` hairlines, introduces a cohesive `1.5dp` stroke icon set (`LinkIcons`), softens Liquid Glass rims (`0.5–0.6dp`) and AMOLED depth, adds `NavigationRail` on expanded screens (`>= 600dp`), defaults `NoteEditorScreen` to a calm writing canvas (`headerExpanded = false`), optimizes `GentleRevealText` token caching, and enforces `48×48dp` minimum touch targets.

## Highlights (v1.0.0)

- **Calm Reading Looks & Surface Styles**
  - **Match Phone**, **Warm Paper**, **Night Vellum**, and **Dim Sanctuary** (true black `#000000` for dark church halls) with a 1-tap moon toggle in the header.
  - **Soft Paper** vs **Liquid Glass** translucent card look with crisp specular rims and subtle ambient sanctuary gradients.
  - Contrast-safe **Warm Soft Blue** default accent plus 5 calm presets and a custom color slider.
  - 4 comfortable reading fonts, **Gentle Reading Reveal** (word-by-word fade with tap-to-complete), and full **Reduce Motion** support.
- **Asymmetric Bento Home & Remember & Reflect**
  - Cold-launch drawn `∫` ink flourish with staggered reveal of *"Life Is Nothing without the King"* (tap to skip, auto-skipped when Reduce Motion is on).
  - **Remember & Reflect** hero card resurfacing pinned verses, past `>>` takeaways, and answered prayer testimonies.
  - 1-tap tiles for all 5 note styles: **Personal Devotion** (with weekly streak ring), **Church Sermon**, **Conference**, **Bible Study**, and **Pastor / Outline**.
- **Zero-Friction Smart Live Editor**
  - Collapsible mode-specific headers (Passage, Speaker, Series/Track, Church/Event, Key Verse, Tags, SOAP / Outline boxes).
  - Keyboard-attached quick bar (`+ Verse`, `>> Takeaway`, `• Bullet`, `1. Point`, `+ Prayer`, `Photo`, `Tidy Up`).
  - Live smart list continuation + 1-tap **Tidy Up** with Undo snackbar.
  - **Bilingual English & Tagalog Verse Detector** (all 66 books—including *Awit*, *Juan*, *Mateo*, *Roma*, *Kawikaan*, *Gawa*, *1 Corinto*, *Pahayag*) with a calm bottom sheet offering **Open in Blue Letter Bible** (accurate 3-letter BLB code + preferred translation).
- **Private Photo Attachments & Mentor Check-In**
  - Attach photos via Android **Photo Picker**, **Camera snap**, or **Clipboard paste**. Automatically compressed (max 1600px, JPEG ~82%) and stored privately in app-local storage with full-screen tap-to-zoom.
  - **Photo-Proof Mentor / Accountability Partner Check-In** inside Personal Devotion mode: stays locked until at least 1 Bible photo or verse screenshot is attached, then copies formatted text to clipboard (great for Messenger/Viber) and opens Android's Share Sheet with the photo URI. 100% serverless—no account required.
- **Prayers & Testimonies**
  - Segmented `Praying` | `Answered` tabs + `Testimonies Only` filter.
  - Calm Sanctuary Celebration when marking a prayer answered (drawn checkmark, warm glow ring, gentle haptic tap, optional testimony note).
- **Library, Filters, Backup & Updates**
  - Instant offline search + filters by **Mode**, **Bible Book**, **Speaker**, and **Tag**.
  - **Back Up Everything (`.zip`)** (notes, prayers, settings, photos), **Restore (`.zip`)** with Merge or Replace (hardened against ZIP-slip and zip bombs), and **Export Readable Notes (`.md`)** via Android Storage Access Framework (Phone Storage or Google Drive).
  - Optional Wi-Fi daily **GitHub Releases Update Checker** pointing to [`TRcalled/selah-notes-android`](https://github.com/TRcalled/selah-notes-android).
  - Animated **4-card first-open walkthrough** (replayable anytime in Settings).

---

## Privacy & Security

- Core note-taking, formatting, verse detection, prayer tracking, and search work **100% offline**.
- `INTERNET` permission is used solely for the **opt-in** Wi-Fi-only GitHub Releases update check.
- `android:allowBackup="false"`, strict `FileProvider` `file_paths.xml`, canonical image path validation, and bounded ZIP-slip-safe restore.
- Release builds enable R8 code minification and resource shrinking.

---

## Building from Source

```bash
./gradlew testDebugUnitTest assembleDebug
```

Debug APKs are automatically built, tested, and attached to tagged releases via GitHub Actions (`.github/workflows/android-build.yml`).
