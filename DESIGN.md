# L∫NK (`selah-notes-android`) — v1.1.0 Human Craft Design System

> **Design Thesis:** L∫NK is an offline-first Christian notebook built for live sermons, morning devotions, and quiet prayer. `v1.1.0` strips away card-heavy SaaS templates, system font fallbacks, and generic AI icons, replacing them with **Liturgical Editorial + Calm Sanctuary** craft: real bundled typography, a custom calligraphic `∫` brand motif anchored in Colossians 1:17, paper-first whitespace separated by hairlines, and stillness-first motion.

**100% Feature Preservation Guarantee:** All `v1.0.0` capabilities remain intact—5 Note Modes (`Devotion`, `Sermon`, `Conference`, `Bible Study`, `Outline`), offline auto-formatter & shorthand verse normalizer (`jn 3 16` / `awit 23 1`), inline verse detection + Blue Letter Bible sheet, Photo-proof Mentor Check-In, Remember & Reflect deck + Gentle Reading Reveal, Prayer Tracker + Answered testimonies, SQLite FTS5 search, SAF `.zip` / `.md` backup & restore, GitHub Releases update checker, Warm Paper / Night Vellum / Dim Sanctuary (AMOLED) modes, Soft Paper / Liquid Glass looks, custom accent hues, and Reduce Motion.

---

## 1. Bespoke Brand Motif: `∫` — Gathering All Things Together in Christ

### 1.1 Theological & Visual Meaning
- **Why `∫`:** In mathematics, the integral `∫` gathers scattered parts into one whole. In **Colossians 1:17**, *"He is before all things, and in Him all things hold together."* In **L∫NK** (*Life Is Nothing without the King*), the `∫` is both the central letter **"I"** and a visual anchor reminding the reader that every sermon note, prayer, and devotion is gathered into Christ.
- **Replacing the Unicode Math Glyph:** Never render raw Unicode `∫` (`U+222B`) inline inside system font strings for visual brand headings (`HomeScreen`, `OnboardingWalkthrough`, `BootSplashOverlay`). Raw `U+222B` borrows math-font metrics, producing mismatched stroke weight, baseline, and x-height against serif letters.

### 1.2 Custom Calligraphic `∫` Mark (`LinkIntegralMark`)
Create a shared Compose `Canvas` / `ImageVector` component (`core/ui/LinkBrandMark.kt`) and update `res/drawable/ic_launcher_foreground.xml` to match:
- **Calligraphic Nib Stroke:** Drawn with asymmetric cubic Beziers simulating a broad-nib pen held at ~32°—sweeping gracefully from a right-leaning upper finial curl, down a slender vertical spine, into a balanced lower counter-curl (not a uniform-thickness rounded pipe).
- **Subtle Cross / Crown Flourish:**
  - At the upper-middle spine (`~32%` from top), a delicate `1.1dp` horizontal hairline crossbar tapers softly outward (`~38%` of mark width) with rounded ink terminals—whispering a **cross** without turning the mark into clipart.
  - At the upper finial tip, an optional `1.8dp` warm gold/accent ink bead (the subtle **crown/star point** already hinted in the launcher icon, refined to match stroke weight).
  - At small sizes (`<= 18dp`, e.g., inline `L∫NK` wordmark and dividers), omit the bead and keep only the crisp tapered `∫` with its whisper crossbar so it stays razor-sharp on `mdpi`–`xxxhdpi`.
- **Unified `LinkWordmark` Composable:** Renders **`L`** + **`LinkIntegralMark`** + **`NK`** locked optically to baseline and cap height (`Newsreader` SemiBold), guaranteeing identical brand craft across Boot, Onboarding, Home, and Settings.

### 1.3 Artisanal Chapter Divider (`IntegralChapterDivider`)
- **Geometry:** Centered `12dp` calligraphic `∫` (muted at `42%` `inkMuted`, no crossbar clutter at micro scale) flanked by two fading `0.8dp` horizontal hairlines (`outlineSoft` fading cleanly to `Color.Transparent` on both ends, `12dp` gap around the glyph).
- **Usage Rule (Strict Restraint):** Use **sparingly**—at most 1–2 per screen as a chapter transition (e.g., separating the Hero Reflection + Mode Launcher from the Recent Notes index on Home, or separating Theme & Typography from Data & Backup in Settings). Never place between individual list items.

---

## 2. Memorable Christ-Centered Boot Reveal (~1.3s)

Upgrade `BootSplashOverlay.kt` from a generic `1.56s` fade-and-zoom into a reverent, ~`1,300ms` typographic ink reveal that transitions seamlessly into `HomeScreen`.

### 2.1 Choreography Timeline (Normal Motion)
1. **`0ms – 380ms` | Calligraphic Ink Draw & Sanctuary Halo:**
   - A restrained radial tint (`accent` at `12%` + warm parchment gold `#D9B277`/`#E0C28C` at `14%`, halved in `AMOLED`) softly blooms behind center (`FastOutSlowInEasing`).
   - Simultaneously, `LinkIntegralMark` draws top-to-bottom along `PathMeasure` like wet fountain ink (`0–360ms`, ease-out-quart), with the fine cross flourish stroking cleanly across at `240–400ms`.
2. **`240ms – 520ms` | Wordmark Lockup (`L∫NK`):**
   - `L` and `NK` (`Newsreader` SemiBold, `38sp`, `1.8sp` tracking) glide inward/upward (`6dp` vertical rise, `0ms` bounce) to frame the `∫` mark into **`L∫NK`**.
3. **`440ms – 760ms` | Acronym Reveal:**
   - **"Life Is Nothing without the King"** (`Newsreader` Italic, `15sp`) reveals word-by-word in soft opacity waves (`Life` and `King` in `inkPrimary`, connecting words in `inkMuted`).
4. **`680ms – 1020ms` | Delicate Ink Rule & Christ Centerpiece:**
   - A `112dp × 0.8dp` tapered center-outward ink rule (`accent` fading to transparent) parts horizontally (`680–900ms`).
   - Directly beneath the rule, **`J E S U S   C H R I S T`** fades cleanly into focus in spaced small-caps (`Plus Jakarta Sans` Medium, `11sp`, `3.4sp` letter-spacing, `colors.accentText`), paired with a quiet **`Colossians 1:17`** whisper (`Newsreader` Italic, `11.5sp`, `inkMuted` at `74%` alpha) `4dp` below.
5. **`1060ms – 1300ms` | Smooth Morph into Home:**
   - Instead of scaling the whole splash outward to `1.035f`, the overlay background crossfades smoothly (`240ms`, ease-out) while the `L∫NK` wordmark eases gently upward (`-12dp` + subtle scale toward the Home masthead anchor), revealing `HomeScreen` already settled beneath.

### 2.2 Accessibility & User Control
- **Tap-to-Skip:** Full-screen `clickable` (semantic `Role.Button`, `"Skip welcome flourish"`) cancels remaining choreography and crossfades to Home in `120ms`.
- **Reduce Motion (`LocalReduceMotion.current == true`):** Skips all path/translation/stagger choreography; holds the settled Christ-centered lockup briefly or exits immediately via a gentle `100ms` fade (`onFinished()`), preserving zero motion discomfort.

---

## 3. Real Bundled Typography (Zero System Fallbacks)

Remove all `FontFamily.SansSerif` / `FontFamily.Serif` / `FontFamily.Monospace` fallbacks from `LinkTypography.kt`. Bundle the **4 open-source SIL OFL Google Font `.ttf` families** locally in `app/src/main/res/font/` for 100% offline deterministic rendering.

### 3.1 Bundled Font Families (`res/font/`)

| `AppFontChoice` | Family & Designer (License) | Exact Bundled `.ttf` Resources (`res/font/`) | Editorial Role |
|---|---|---|---|
| `EDITORIAL_SERIF` | **Newsreader** — Production Type (SIL OFL) | `newsreader_regular.ttf` (400)<br>`newsreader_medium.ttf` (500)<br>`newsreader_semibold.ttf` (600)<br>`newsreader_italic.ttf` (400i)<br>`newsreader_medium_italic.ttf` (500i) | `L∫NK` wordmark (`L`, `NK`), screen mastheads, note titles, Scripture pull quotes, Boot & Onboarding display. |
| `READING_SERIF` | **Literata** — TypeTogether (SIL OFL) | `literata_regular.ttf` (400)<br>`literata_medium.ttf` (500)<br>`literata_semibold.ttf` (600)<br>`literata_italic.ttf` (400i) | Warm book-grade long-form reading serif for Personal Devotion reading & optional Scripture quote face. |
| `SANS` *(default notes)* | **Plus Jakarta Sans** — Tokotype (SIL OFL) | `plus_jakarta_sans_regular.ttf` (400)<br>`plus_jakarta_sans_medium.ttf` (500)<br>`plus_jakarta_sans_semibold.ttf` (600)<br>`plus_jakarta_sans_bold.ttf` (700)<br>`plus_jakarta_sans_italic.ttf` (400i) | Live-sermon note body, UI controls, navigation labels, section kickers (spaced small-caps), and tags. |
| `CLEAN_MONO` | **JetBrains Mono** — JetBrains (SIL OFL) | `jetbrains_mono_regular.ttf` (400)<br>`jetbrains_mono_medium.ttf` (500)<br>`jetbrains_mono_semibold.ttf` (600) | Structured Pastor/Bible School outlines (`Notebook Mono`), tabular numeric counts (`tnum`), dates, and version strings. |

### 3.2 Editorial Type Scale & Optical Rules (`sp` units only)

| Token / Role | Font Family | Weight | Size | Line Height | Letter Spacing | Notes |
|---|---|---|---|---|---|---|
| `wordmark` | `Newsreader` | `600` SemiBold | `25sp` | `28sp` | `1.4sp` | Pairs with custom `LinkIntegralMark` |
| `headlineLarge` (Screen Masthead) | `Newsreader` | `500` Medium | `28sp` | `34sp` | `-0.3sp` | Editorial calm; avoids heavy bold blocks |
| `headlineMedium` (Editor Title / Hero) | `Newsreader` | `500` Medium | `23sp` | `30sp` | `-0.2sp` | Used for note titles & onboarding headings |
| `titleLarge` (Section Heading) | `Newsreader` | `500` Medium | `19sp` | `25sp` | `-0.1sp` | Distinct editorial anchor above sans body |
| `titleMedium` (Row / Card Title) | `Plus Jakarta Sans` | `600` SemiBold | `15.5sp` | `22sp` | `0.05sp` | Crisp scanability in Library & Prayers |
| `bodyLarge` (`noteBody` default) | User `noteFont` | `400` Normal | `16sp` | `24sp` (`26sp` for `Literata`) | `0.1sp` (`0sp` Mono) | Comfortable 45–70ch prose rhythm |
| `bodyMedium` (Secondary / Snippets) | User `noteFont` | `400` Normal | `14sp` | `21sp` | `0.15sp` | Clean secondary snippets & descriptions |
| `scriptureQuote` | User `scriptureFont` | `400` Italic | `17.5sp` | `28sp` | `0.1sp` | Generous leading for reflective reading |
| `scriptureReference` | `Plus Jakarta Sans` | `600` SemiBold | `12.5sp` | `17sp` | `0.25sp` | Clear citation pill / inline reference |
| `editorialKicker` (replaces `labelSmall` caps) | `Plus Jakarta Sans` | `600` SemiBold | `10.5sp` | `14sp` | `1.6sp` | Uppercase tracked small-caps kickers |
| `labelMedium` / `labelSmall` | `Plus Jakarta Sans` | `500` Medium | `12sp` / `11sp` | `16sp` / `14sp` | `0.25sp` | Nav labels, timestamps (`tnum`), metadata |

**Perceptual Dark-Mode & Responsive Rules:**
- **Dark-Mode Optical Compensation:** On `NIGHT_VELLUM` and `AMOLED`, increase `bodyLarge` / `scriptureQuote` line height by `+1sp` and letter-spacing by `+0.08sp` so pale ink on dark vellum never halates; cap display headings at `FontWeight.Medium` (`500`)–`SemiBold` (`600`), never `700`/`800`.
- **Reading Measure Cap:** Constrain scrollable screen columns and editor prose on tablets/foldables to `widthIn(max = 640.dp)` centered horizontally so lines never stretch edge-to-edge.

---

## 4. Kill "Card-itis" & Generic AI Clichés

### 4.1 Three-Tier Surface Discipline (Canvas First, Cards Last)
1. **Tier 0 — Canvas (`colors.background`):** Screen headers, section headings, note lists, prayer lists, and settings groups sit **directly on the paper/vellum canvas**, separated by generous whitespace (`24dp` section gaps, `16–20dp` inner rhythm) and `0.8dp` hairline dividers (`outlineSoft` at `55%` alpha).
2. **Tier 1 — Subtle Tonal Sheet (No Border Soup):** Interactive focal panels—Remember & Reflect hero, Quick Start mode tiles, collapsible editor details drawer—use soft tonal elevation (`surface` / `glassSurface`) with **no inner nested card boxes**.
3. **Tier 2 — Elevated Sheet / Dialog:** `ModalBottomSheet` and dialogs only (`surfaceElevated`, `28dp` top radius).
4. **Hard Ban on 3-Level Nesting & Rounded Icon Boxes:** Remove every `38dp`/`32dp` `RoundedCornerShape(12.dp)` tinted icon square inside Home Bento tiles, `EmptyStateCard`, `PhotoOptionRow`, and `VerseActionRow`. Render clean `1.5dp`-stroke icons directly beside or above typography.

### 4.2 Bespoke Minimalist Stroke Icons (Replacing Material/AI Clichés)
Author a small, cohesive set of `1.5dp`-stroke `24x24` `ImageVector` glyphs in `core/ui/ModeIcons.kt` / `core/ui/LinkIcons.kt`:
- **Personal Devotion** (replaces `Icons.Outlined.Spa` lotus): **Open Book with Quiet Dawn Arc** (`LinkIcons.DevotionDawn`).
- **Church Sermon** (replaces `Icons.Outlined.Church`): **Minimalist Pulpit / Arch & Cross** (`LinkIcons.SermonPulpit`) or refined thin-stroke sanctuary arch.
- **Conference** (replaces `Icons.Outlined.Groups`): **Overlapping Notebook Pages / Gathering Circles** (`LinkIcons.Conference`).
- **Bible Study** (replaces `Icons.Outlined.AutoStories`): **Ribboned Open Scripture** (`LinkIcons.BibleStudy`).
- **Outline** (replaces `Icons.Outlined.FormatListNumbered`): **Indented Editorial Outline Rules** (`LinkIcons.OutlineRules`).
- **Testimonies / Answered Prayer** (replaces `Icons.Outlined.AutoAwesome` AI sparkles): **Olive Leaf / Quiet Oil Lamp Flame** (`LinkIcons.TestimonyLamp`)—reverent, zero AI-sparkle cliché.
- **Tidy Up** (replaces `Icons.Outlined.AutoFixHigh` magic wand): **Editorial Alignment / Pen Rule** (`LinkIcons.TidyFormat`).
- **Devotion Streak** (replaces `Icons.Outlined.LocalFireDepartment` flame): **Quiet Wax Seal / Day-Arc Ring** (`LinkIcons.StreakArc`) or pure typographic `7d` badge without gamified fire.

### 4.3 Refined Liquid Glass & Paper Tokens (`LinkGlassSurface` & `LinkTheme`)
- **Warm Paper + Liquid Glass:** Replace harsh `0.92f` pure white borders and `0.44f` top plastic sheen with a delicate `0.6dp` rim (`Color.White.copy(alpha = 0.56f)` top -> `outlineSoft.copy(alpha = 0.25f)` bottom), `0.18f` top sheen fading by `40%` height, and calmer `AmbientSanctuaryBackdrop` (`0.10f` accent / `0.13f` warm tint).
- **AMOLED / Dim Sanctuary + Liquid Glass:** Fix floating wireframe rectangles on `#000000`: use `#0B0D12` at `86%` alpha with a barely-there `0.5dp` rim (`Color.White.copy(alpha = 0.09f)` top -> `0.025f` bottom) and zero top white glare (`0.04f` max).
- **Soft Paper:** Matte vellum with `0.8dp` `outlineSoft` hairline or subtle tonal shift—always `shadowElevation = 0.dp`.

### 4.4 Calm Natural Motion & 48dp Touch-Target Floor
- **Natural Deceleration (Zero Rubber Bounce):** Replace `Spring.DampingRatioMediumBouncy` (`tactileScaleClick`) and `DampingRatioLowBouncy` (`FloatingBottomBar`) with `CubicBezierEasing(0.16f, 1f, 0.3f, 1f)` (`180–240ms`) or `Spring.DampingRatioNoBouncy`. Scale down subtly to `0.98f` on press without rebound wobble.
- **Optimized `GentleRevealText`:** Cache span intervals or update opacity smoothly without churning full `AnnotatedString` allocations on idle frames; keep tap-to-reveal-all instant (`0ms`).
- **Strict 48×48dp Touch Targets:** Expand hit zones via `Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)` or outer clickable padding on every compact control (`Dim Sanctuary` toggle, `Shuffle`, `Prayer` edit, `Library` clear search, `Settings` GitHub link, `EditorToolbar` pills).

---

## 5. Screen-by-Screen Refinement Plan (`v1.1.0`)

| Screen / Component | `v1.0.0` Problem | `v1.1.0` Human Craft Refinement |
|---|---|---|
| **`BootSplashOverlay`** | Generic serif `L`+`NK`, plain `Path` pipe, `1.035f` fade-out, no Christ climax. | ~1.3s calligraphic `∫` ink draw -> `L∫NK` lockup -> *"Life Is Nothing without the King"* -> ink rule unveiling **`J E S U S   C H R I S T`** + *Colossians 1:17*, morphing into Home. |
| **`OnboardingWalkthrough`** | Trapped inside a giant `30dp` `LinkSurfaceCard` with `64dp` icon-box & SaaS chip cluster. | Full-bleed editorial canvas pages: `LinkWordmark` header, bare `28dp` bespoke vector mark, centered `Newsreader` heading + generous margin prose, hairline-accented interactive preview pill (Dim Sanctuary / GitHub), and refined pill CTA. |
| **`LinkNotesShell` (`FloatingBottomBar`)** | Bouncy pill (`DampingRatioLowBouncy`), zero tap feedback, no tablet/wide adaptation. | `NoBouncy` spring / `200ms` ease-out pill indicator, crisp `1.5dp` bespoke/outlined nav icons, `48dp`+ targets, subtle ripple/alpha press, `widthIn(max = 440.dp)` bar cap on phones + `NavigationRail` on expanded widths (`>= 600dp`). |
| **`HomeScreen`** | Header streak/moon in nested cards; status-dot hero card; SaaS Bento icon-boxes; stacked `22dp` note boxes. | **Editorial Masthead:** `LinkWordmark` + quiet day-streak pill (`48dp` hit area, no fire icon) + bare circular `48dp` Dim Sanctuary toggle.<br>**Quiet Reflection Sheet:** Single `LinkSurfaceCard` with tracked `editorialKicker` (no colored dot), `Newsreader`/`Literata` quote, `48dp` shuffle icon, and subtle text-link CTA (`Open →`) instead of heavy pill button.<br>**Quick Start Modes:** Clean 2+3 tonal row without inner icon-boxes—just `20dp` bespoke stroke icon + `Newsreader` mode name.<br>**`IntegralChapterDivider`** separating mode launcher from **Recent Notes Index** (borderless hairline-ruled rows directly on canvas). |
| **`NoteEditorScreen` + `HeaderFields` + `Toolbar`** | Devotion opens with `headerExpanded = true` + `MentorCheckInBar` pushing writing canvas down; 3 nested card levels; magic-wand icon; tight `32dp` toolbar pills. | **Immediate Calm Canvas:** `headerExpanded` defaults to `false` across all modes (including Devotion) with a sleek 1-line hairline-bordered summary strip (`Add passage, speaker, or tags ▾`).<br>**Flat Metadata Drawer:** Inside expanded details, remove nested cards and use clean borderless/underline editorial fields (`TextField` with bottom hairline).<br>**Editor Toolbar:** `44–48dp` comfortable hit height, minimalist `LinkIcons.TidyFormat` (replaces magic wand), clean hairline divider above keyboard.<br>**Mentor Check-In:** Quiet hairline-accented banner with `Add photo proof` & `Send` tucked compactly at bottom of metadata or above body without heavy card framing. |
| **`PrayersScreen` & `SanctuaryCelebrationDialog`** | Segmented card wrapper; stacked `22dp` cards with nested testimony box & `30dp` edit button; AI sparkle icons. | **Canvas Layout:** Editorial `Newsreader` masthead + primary `+ Add` tonal button (`48dp` height).<br>**Segment Switcher:** Quiet hairline underline tabs (`Praying · N` / `Answered · N`) + `LinkIcons.TestimonyLamp` filter.<br>**Prayer Rows:** Hairline-divided entries on canvas (answer testimonies marked by a `2dp` vertical `accent` left quote bar instead of a nested box!), `48dp` edit target.<br>**Celebration Dialog:** Calligraphic olive/lamp ring pulse + `Newsreader` title + tactile confirm. |
| **`LibraryScreen`** | `LinkSurfaceCard` search bar + bordered dropdown chips + `28dp` clear X + stacked note cards. | **Editorial Index:** Hairline-bordered quiet search field with `48dp` clear button, `48dp`-tall filter pills, `IntegralChapterDivider` before results, and crisp hairline-separated `NoteSummaryRow` entries (title in `Newsreader` Medium, `JetBrains Mono` relative date, inline muted `VersePillChip`s). |
| **`SettingsScreen` + `CalmVerseBottomSheet`** | 9 stacked `LinkSurfaceCard`s filled with `14dp` bordered pills and nested `BackupActionRow` cards; `18dp` GitHub tap target. | **Chaptered Settings:** Grouped sections directly on canvas separated by `0.8dp` hairlines and `IntegralChapterDivider` between major chapters (Appearance · Writing · Data & Updates · About).<br>**Live Typographic & Paper Swatches:** Font choices preview their real bundled font (`Newsreader`, `Literata`, `Plus Jakarta Sans`, `JetBrains Mono`) right on the selector; Reading Look shows mini paper/vellum/AMOLED swatches.<br>**All `48dp` targets** including GitHub Releases link; `CalmVerseBottomSheet` uses hairline-divided action rows instead of boxed `VerseActionRow` cards. |
