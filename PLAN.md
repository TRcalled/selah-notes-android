# L∫NK — Milestone 1 Blueprint (`PLAN.md`)

> **L∫NK** — *"Life Is Nothing without the King"* (Jesus Christ)
> Render the app name using Unicode `\u222B` (`L\u222BNK`).
> - **Repository:** `TRcalled/selah-notes-android`
> - **Package Name:** `com.trcalled.linknotes` (plain ASCII)
> - **Platform:** Native Android — Kotlin, Jetpack Compose, Material 3, Room + SQLite FTS5
> - **Design North Star:** Calm, soft minimalist aesthetic inspired by the Haven Bible app. 100% offline-first, lightweight, zero app-switching during live sermons.

---

## 1. Brand, Boot Animation & Soft Minimalist Theme

### Boot Animation (~1s, Cold Launch Only)
- **Style:** Soft Fade + Drawn `∫` Flourish on the active reading background (`Warm Paper`, `Night Vellum`, or `AMOLED`).
- **Sequence:**
  1. `L`, `N`, and `K` gently fade in.
  2. The `∫` symbol softly strokes itself vertically into place like ink on paper.
  3. Subtle tagline *"Life Is Nothing without the King"* fades in beneath the wordmark.
  4. Smooth transition straight into the Bento Dashboard.
- **Behavior:** Cold launch only; **tap-to-skip** immediately; **auto-skipped** when Reduce Motion is enabled (or system animator scale is 0).

### Reading Modes & Accent Customization
- **Three Reading Modes:**
  - **Warm Paper Light** (soft warm off-white, comfortable long reading)
  - **Night Vellum Dark** (low-glare warm dark slate/charcoal)
  - **AMOLED Church Mode** (true `#000000` black for low-light sanctuaries)
- **Default Mode:** **Follow System** between Warm Paper Light & Night Vellum Dark, with a **1-tap AMOLED Church Mode** quick toggle in the Dashboard header and Settings.
- **Accent Colors:**
  - Default: **Warm Soft Blue**
  - **6 Curated Calm Presets:** Warm Soft Blue, Sage Olive, Soft Terracotta, Lavender Mist, Muted Amber, Slate Teal
  - **Custom Hue Slider:** Optional slider in Settings with **automatic luminance/contrast clamping** so text, chips, and controls stay readable across Warm Paper, Night Vellum, and AMOLED modes.
- **Edge-to-Edge:** Proper system bar, navigation bar, and IME inset handling with legible system bar icons across all three reading modes.

### Bundled Offline Fonts (4 Eye-Friendly Choices)
Selectable in Settings (plus separate Scripture vs. Note body defaults):
1. **Sans** (clean humanist sans-serif for notes/UI)
2. **Editorial Serif** (high-readability serif for Scripture quotes & devotion headers)
3. **Reading Serif** (warm book-like serif for long-form reflection)
4. **Clean Mono** (lightweight monospace for structured outlines/study notes)

### Typewriter Token-Reveal Animation
- **Default:** On for **Hero Cards only** (Dashboard *"Remember & Reflect"* card and devotion quote banner).
- **Motion:** Gentle word/token fade-in (never harsh letter-chopping).
- **Controls:** Tap the card to complete instantly. Settings includes a toggle and speed selector: **Gentle / Normal / Instant**.
- **Accessibility:** Automatically disabled when **Reduce Motion** is active.

---

## 2. Eye-Catching Bento Dashboard, Navigation & First-Open Walkthrough

### 4-Tab Floating Bottom Bar + Persistent Top Search Pill
1. **Home** — Asymmetric Bento Dashboard
2. **Library** — Full notes list with fast filter chips: **Mode**, **Bible Book**, **Speaker**, and **Tag**
3. **Prayers** — Active prayers + **Answered & Testimonies** filter/view
4. **Settings** — Theme/fonts/motion, Organization Style Presets, Backup/Restore, Bible/BLB preferences, Replay Walkthrough, About (`TRcalled/selah-notes-android`), and Update Checker

### Asymmetric Bento Home Layout
1. **Compact Header:** `L∫NK` wordmark, 1-tap **AMOLED** moon toggle, and daily devotion streak pill.
2. **Persistent Search Pill:** Instant offline search powered by Room + SQLite FTS5 across titles, bodies, tags, speakers, Scripture refs, and prayers/testimonies.
3. **Hero "Remember & Reflect" Card:** Gently resurfaces meaningful past notes, verses, takeaways, **and past answered prayer testimonies** with the toggleable typewriter token-reveal animation, verse chip, and 1-tap open / shuffle.
4. **Asymmetric 2-Row Bento Grid (5 Note Modes — 1-Tap Create):**
   - **Row 1 (Featured):**
     - *Personal Devotion* (wide hero tile with SOAP template + daily streak ring)
     - *Church Sermon* (featured tile with speaker/series/key verse/takeaways)
   - **Row 2 (Compact 3-Up):**
     - *Conference* (event/session/speaker/action items)
     - *Bible Study* (passage/context/questions/group takeaways)
     - *Pastor / Outline* (hierarchical Roman numeral outline, points, sub-points, illustrations)
5. **Recent Notes Timeline:** Soft date headers, mode badges, and clickable Scripture verse chips.

### First-Open Interactive Walkthrough
- Fast **4-card onboarding rundown** shown once on first install (replayable anytime from Settings).
- Highlights:
  1. Welcome to **L∫NK** (*Life Is Nothing without the King*) + theme/AMOLED preview
  2. 5 Note Modes & Zero-Friction Live Sermon Toolbar
  3. Inline Verse Detection (English + Tagalog) & *"Open in BLB"*
  4. Prayers, Remember & Reflect, Offline Backup & GitHub repo (`TRcalled/selah-notes-android`)

---

## 3. UI/UX Animations & Prayer Tracker

- **Global Motion Feel:** Tactile spring taps, smooth shared-axis screen transitions, and a global **Reduce Motion** toggle (respects Android system animator scale).
- **Prayer Tracker (Active vs. Answered & Testimonies):**
  - Linked to a note or standalone.
  - Fields: title, body, linked verse refs, created date, status (`ACTIVE` / `ANSWERED`), **answered date**, and **testimony note**.
  - **Calm Sanctuary Celebration** on mark-as-answered: smooth checkmark path draw + soft warm glow ring pulse + gentle haptic tap, followed by a subtle *"Add testimony note?"* prompt before smoothly animating into **Answered & Testimonies**. No loud confetti.
  - **Remember & Reflect** occasionally resurfaces answered testimonies alongside past notes and key verses.

---

## 4. Zero-Friction Live Editor UX

### Keyboard-Attached Floating IME Toolbar
Quick 1-tap actions positioned cleanly above the keyboard:
- `+ Verse` · `>> Callout` · `• Bullet` · `1. Outline` · `+ Prayer` · `Image` · `Clean`

### Organization Style Presets (Settings)
- **Gentle** (minimal prompts, clean canvas)
- **Structured Sermon** (speaker, series, church, key verse, takeaways pre-visible)
- **Bible School** (hierarchical outline numbers, cross-ref header, observation prompts)
- **Custom Toggles** (individually toggle metadata header, callout styling, live formatting)

### Local Auto-Formatter / Cleaner (Both Live + 1-Tap Clean)
- **Live As-You-Type (toggleable):**
  - `>> ` prefixes convert into highlighted takeaway callout blocks.
  - Smart bullet and numbered outline continuation.
  - Optional shorthand verse normalization on delimiter.
- **1-Tap Clean Button with Instant Undo:**
  - Normalizes English & Tagalog shorthand references (e.g., `jn 3 16` → `John 3:16`, `1 cor 13 4-7` → `1 Corinthians 13:4–7`, `ps 23 1` → `Psalm 23:1`, `awit 23 1` → `Awit 23:1`, `jn` / `juan` normalized cleanly).
  - Cleans bullet/outline indentation and spacing.
  - Converts remaining `>> ` lines into callout blocks.
  - Shows a slim snackbar: *"Formatted X refs · Y callouts"* with **Undo**.

### Inline Auto-Verse Detector + "Open in Blue Letter Bible"
- **Bilingual Book Recognition:** Recognizes both **English** and **Tagalog** Bible book names and abbreviations (e.g., `Awit`, `Juan`, `Mateo`, `Roma`, `Kawikaan`, `Gawa`, `Pahayag`, `Genesis`, `Exodus`, `1 Cor`, `Ps`, `Jn`, etc.).
- **Calm Verse Pill Styling:** Accent-colored highlight with subtle serif underline.
- **Bottom Sheet Actions (on tap):**
  - **Open in BLB** — deep-links directly to the exact chapter/verse in the Blue Letter Bible app (or browser fallback), respecting preferred default translation in Settings (e.g., ESV, KJV, NKJV, NASB, NLT, NIV).
  - **Pin as Key Verse**
  - **Save to Remember & Reflect**
  - **Copy Reference**
  - **Add to Prayers**
- *M2 Ready:* The exact same bottom sheet will gain offline verse preview + 1-tap full-text insert once Milestone 2 offline Bibles are installed.

### Tappable Smart Context Suggestions
Tapping a detected **verse**, **outline point**, or **`>>` takeaway** surfaces lightweight contextual quick actions:
- **Open in BLB** (for verses)
- **Pin as Key Verse**
- **Save to Remember & Reflect**
- **Add to Prayers**

### Local Media Attachments (Slides / Whiteboards)
- Attach from gallery/camera or paste images directly into notes.
- Automatically **compressed and stored locally** inside app-private storage (referenced cleanly by relative filename in Room and bundled inside `.zip` backups).

---

## 5. Offline Data Model (Room + SQLite FTS5)

Planned normalized entities (kept modular and lightweight):
- `notes` — id, mode (`DEVOTION`, `SERMON`, `CONFERENCE`, `BIBLE_STUDY`, `OUTLINE`), title, body, speaker, series, eventOrChurch, keyVerse, isPinnedForReflect, createdAt, updatedAt, archived
- `note_tags` / `tags` — normalized tagging for Library filters
- `note_verse_refs` — extracted English/Tagalog canonical verse references linked to notes (enables fast Bible Book filtering & Remember & Reflect)
- `note_attachments` — id, noteId, localRelativePath, caption, width, height, createdAt
- `prayers` — id, linkedNoteId (nullable), title, body, linkedVerseRef, status (`ACTIVE`, `ANSWERED`), createdAt, answeredAt, testimonyNote
- `devotion_streaks` — date-keyed devotion completion log
- `notes_fts` (FTS5 virtual table) — instant offline search across titles, bodies, speakers, series, tags, and verse references
- `prayers_fts` (FTS5 virtual table) — instant offline search across prayer titles, bodies, and testimony notes
- **Preferences (DataStore):** Theme mode, AMOLED toggle, accent preset/custom hue, selected font, typewriter toggle/speed, Reduce Motion override, Organization Style Preset, live auto-format toggles, preferred BLB translation, walkthrough completed flag, Wi-Fi update check toggle & last check timestamp.

---

## 6. Backup, Export & GitHub Auto-Update Checker

### Dual Backup & Restore (Android SAF — Google Drive Ready)
Uses Android's **Storage Access Framework (SAF)** so it works seamlessly with both local storage and Google Drive with zero extra OAuth/login SDK bloat:
1. **Full Backup Archive (`.zip`):** Lossless JSON snapshot (notes, prayers, testimonies, tags, verse refs, streaks, settings) + attached compressed images. Restore supports **Merge** or **Replace**.
2. **Readable Markdown Export (`.md`):** Clean human-readable Markdown files with YAML frontmatter for Obsidian, Google Docs, or long-term archiving.

### GitHub Releases Auto-Update Checker
- **Source:** `TRcalled/selah-notes-android` GitHub Releases API.
- **Behavior:**
  - Opt-in toggle (on Wi-Fi only, max once per day, never blocks offline launch or editing).
  - Non-intrusive dismissible indicator dot on the **Settings** tab when a newer release exists.
  - Shows an **Update Available** card in Settings with release notes/changelog and **1-tap APK download / open release page**.

---

## 7. Architecture & Modular Folder Layout

```text
app/src/main/java/com/trcalled/linknotes/
├── LinkNotesApp.kt
├── MainActivity.kt
├── core/
│   ├── data/            # Room DB, DAOs, Entities, FTS5, Preferences DataStore
│   ├── backup/          # SAF .zip (JSON + images) backup/restore & .md export
│   ├── formatter/       # Live + 1-tap offline cleaner, English/Tagalog verse parser
│   ├── blb/             # Blue Letter Bible deep-link builder & translation config
│   ├── updates/         # GitHub Releases Wi-Fi-only update checker
│   └── theme/           # Warm Paper / Night Vellum / AMOLED, contrast-clamped hues, 4 fonts, motion
├── feature/
│   ├── boot/            # Cold-launch L∫NK flourish animation
│   ├── onboarding/      # 4-card first-open interactive walkthrough
│   ├── home/            # Asymmetric Bento Dashboard & Remember & Reflect hero card
│   ├── library/         # Notes list + Mode / Bible Book / Speaker / Tag filters
│   ├── editor/          # Live sermon editor, IME toolbar, smart context sheet, attachments
│   ├── prayers/         # Active & Answered/Testimonies tracker + Calm Sanctuary Celebration
│   ├── search/          # Instant SQLite FTS5 search screen
│   └── settings/        # Theme, presets, backup/restore, walkthrough replay, updates, About
```

### Build & CI Target
- Gradle Kotlin DSL + Version Catalog (`libs.versions.toml`).
- **GitHub Actions workflow** (`.github/workflows/build-apk.yml`) to build and upload debug/release APKs cleanly on `TRcalled/selah-notes-android`.

---

## 8. Milestone 1 Execution Order (Next Steps)
1. Scaffold Android Gradle project (`com.trcalled.linknotes`), Compose + Material 3, Room + FTS5, DataStore, Navigation, Kotlinx Serialization, Coil (for local compressed images), and the GitHub Actions APK builder workflow.
2. Implement Theme Engine (3 modes, Warm Soft Blue + 6 presets + contrast-clamped custom hue, 4 bundled offline fonts, motion tokens & Reduce Motion).
3. Implement Room DB + FTS5 + DAOs + Repositories + Preferences DataStore.
4. Implement Bilingual English/Tagalog Verse Parser, Local Auto-Formatter/Cleaner (live + 1-tap with Undo), and BLB deep-link builder.
5. Build Boot Animation, 4-Card Onboarding Walkthrough, 4-Tab Floating Bottom Bar, Bento Home (Hero Remember & Reflect + 5 Note Modes grid + timeline), Library with filters, Live Editor (IME toolbar + smart context bottom sheets + compressed image attachments), Prayers (Calm Sanctuary Celebration + Answered & Testimonies), and FTS5 Search.
6. Build Dual SAF Backup/Restore (`.zip` JSON + images, `.md` export), Organization Style Presets, GitHub Releases update checker, and About screen.
7. Run Gradle build + unit tests (verse parser, formatter, backup serialization) until zero errors.

---

## 9. Roadmap Preview (Milestone 2 & 3)

### Milestone 2 — Offline Bibles & Study Tools
- **In-App Bible Manager (Download Over Wi-Fi):** Backed by legal open-licensed / public-domain sources (such as `bible.helloao.org` / `open.bible`).
  - Keep Milestone 1 APK lightweight using **"Open in BLB"** for copyrighted translations (NIV/ESV/NKJV/NLT).
  - Pre-bundle **BSB** (Berean Standard Bible, CC0) + **Biblica Open Tagalog Contemporary Bible / Open Ang Salita ng Diyos** (CC BY-SA 4.0, with required in-app attribution) or **ADB 1905** (Public Domain).
  - Download additional English, Tagalog, Philippine regional, and literal translations over Wi-Fi for 100% offline use (**WEB**, **KJV**, **ASV**, **Berean Literal Bible**, **LSV**, **ADB 1905**, etc.).
- **True 1-Tap Inline Verse Insert** directly inside the existing Milestone 1 verse bottom sheet (zero app-switching).
- **Offline Strong's Greek/Hebrew Lexicons + Bible Dictionary** with instant lookup & 1-tap copy into notes.

### Milestone 3 — Sync & Polish
- Optional seamless **Google Drive background sync** alongside SAF local backup/restore.
- Performance profiling (Compose recomposition checks, large-library FTS5 benchmarks), accessibility audits, and release hardening.
