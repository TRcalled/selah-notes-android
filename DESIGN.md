```yaml
# L∫NK (Selah Notes Android) — Design Tokens & Master Specification
# Format: getdesign.md / VoltAgent DESIGN.md + Unslop 9-Pass Craft System
# Attribution: Unslop methodology by Damir Sokolovsky (@heydamir), CC BY 4.0

meta:
  app_name: "L∫NK"
  full_name: "Life Is Nothing without the King"
  repo: "TRcalled/selah-notes-android"
  package: "com.trcalled.linknotes"
  platform: "android_jetpack_compose_m3"
  design_north_star: "Day One & Bear quiet literary sanctuary — 100% offline-first, zero app-switching"
  spec_version: "2.1.0-tactile-sanctuary"

direction:
  product: "An offline-first minimalist Christian notebook for live sermons, daily devotions, Bible study, and prayer."
  character: "quiet, reverent, warm"
  world: "Night sanctuary vellum, fountain ink, ribboned Scripture paper, and warm desk light."
  moments:
    - "The 'A quiet pause' reflection card with book-grade serif Scripture and subtle token-reveal."
    - "The calligraphic ∫ ink draw & 'L∫NK / JESUS CHRIST (Colossians 1:17)' cold-launch boot signature."
  signature: "The bespoke broad-nib calligraphic ∫ mark (Colossians 1:17) — drawn strictly as a clean, balanced S-curve with zero intersecting crossbar inside the stem (optional detached accent dot cleanly above the curve) so L∫NK always reads unambiguously as LINK, never LfNK."

colors:
  policy:
    one_accent_per_screen: true
    max_highlights_per_screen: 1
    no_hue_gradients: true
    no_colored_glows_or_blobs: true
    tactile_sanctuary_craft_authorized: true
    twilight_ambient_depth: true
    corner_line_art_watermarks: true
    frosted_glass_nav_rim: true
    living_icon_animations: true
    hairline_opacity: 0.08
    min_contrast_text: 4.5
    min_contrast_ui: 3.0

  # Default Theme: Night Vellum (Deep Navy-Black Sanctuary)
  night_vellum:
    background: "#0C101B"         # Deep navy-black canvas
    surface: "#131927"            # Muted blue-gray card surface
    surface_elevated: "#1A2234"   # Raised surface / sheets / active inputs
    surface_subtle: "#222C42"     # Pressed states / subtle containers
    nav_pill_bg: "#E6121724"      # 90% opaque navy-gray + RenderEffect frosted blur
    nav_pill_shadow: "#5504070E"
    hairline: "#14EFEBE3"         # ink_primary at 8% alpha
    ink_primary: "#EFEBE3"        # Warm off-white primary ink
    ink_secondary: "#B8B3A8"      # Warm stone secondary ink
    ink_muted: "#7F8699"          # Muted blue-gray metadata & icons
    scrim: "#8006080F"

  # Optional in Settings: Warm Paper (Light)
  warm_paper:
    background: "#FAF7F2"         # Warm vellum paper
    surface: "#F2EDE4"            # Tonal paper card
    surface_elevated: "#FFFFFF"   # Elevated sheets & dialogs
    surface_subtle: "#E8E1D5"
    nav_pill_bg: "#EBFAF7F2"      # 92% opaque warm paper + RenderEffect frosted blur
    nav_pill_shadow: "#1A23201C"
    hairline: "#1423201C"         # ink_primary at 8% alpha
    ink_primary: "#23201C"        # Warm charcoal ink
    ink_secondary: "#524C44"
    ink_muted: "#7A7368"
    scrim: "#5223201C"

  # Optional in Settings: AMOLED Church Mode (True Black)
  amoled:
    background: "#000000"         # True black for dark sanctuaries
    surface: "#0A0D14"            # Subtle navy-black card step
    surface_elevated: "#111622"
    surface_subtle: "#171D2B"
    nav_pill_bg: "#EB0A0D14"
    nav_pill_shadow: "#66000000"
    hairline: "#14E5E1D8"         # ink_primary at 8% alpha
    ink_primary: "#E5E1D8"        # Dimmed warm parchment
    ink_secondary: "#ADA99F"
    ink_muted: "#767985"
    scrim: "#99000000"

  # ONE muted accent active at a time (customizable in Settings)
  accents:
    muted_purple:                 # Default calm sanctuary violet-slate
      hue: 256
      saturation: 0.28
      dark: "#988AC4"
      light: "#695A99"
      on_dark: "#0C101B"
      on_light: "#FAF7F2"
      container_dark: "#211E36"
      container_light: "#ECE9F6"
    warm_soft_blue:               # Optional calm blue preset in Settings
      hue: 211
      saturation: 0.34
      dark: "#7597C2"
      light: "#4B6E99"
      on_dark: "#0C101B"
      on_light: "#FAF7F2"
      container_dark: "#1B263B"
      container_light: "#E6EEF7"
    semantic:
      positive_dark: "#56B889"
      positive_light: "#1E7F53"
      warning_dark: "#D4A359"
      warning_light: "#A37224"
      danger_dark: "#D96565"
      danger_light: "#B83B3B"

typography:
  rule: "Serif (Newsreader/Literata) strictly for headings and Scripture verses ONLY. Plus Jakarta Sans for all UI, body, and controls. JetBrains Mono strictly for tabular figures, dates, and Bible school outlines."
  families:
    display_serif: "Newsreader"        # 400, 500, 600, 400i, 500i (res/font/newsreader_*)
    reading_serif: "Literata"          # 400, 500, 600, 400i (res/font/literata_*)
    interface_sans: "Plus Jakarta Sans" # 400, 500, 600, 700, 400i (res/font/plus_jakarta_sans_*)
    tabular_mono: "JetBrains Mono"     # 400, 500, 600 (res/font/jetbrains_mono_*)
  scale:
    page_title:     { family: "Newsreader", size_sp: 28, line_height_sp: 34, weight: 500, tracking_sp: -0.3 }
    section_title:  { family: "Newsreader", size_sp: 20, line_height_sp: 26, weight: 500, tracking_sp: -0.15 }
    card_headline:  { family: "Newsreader", size_sp: 18, line_height_sp: 24, weight: 500, tracking_sp: -0.1 }
    verse_quote:    { family: "Literata",   size_sp: 17, line_height_sp: 27, weight: 400, tracking_sp: 0.1 }
    body_primary:   { family: "Plus Jakarta Sans", size_sp: 15.5, line_height_sp: 23, weight: 400, tracking_sp: 0.05 }
    body_secondary: { family: "Plus Jakarta Sans", size_sp: 13.5, line_height_sp: 20, weight: 400, tracking_sp: 0.1 }
    ui_label:       { family: "Plus Jakarta Sans", size_sp: 13, line_height_sp: 18, weight: 500, tracking_sp: 0.0 }
    caption_meta:   { family: "Plus Jakarta Sans", size_sp: 12, line_height_sp: 16, weight: 400, tracking_sp: 0.1 }
    tabular_meta:   { family: "JetBrains Mono", size_sp: 12, line_height_sp: 16, weight: 400, tracking_sp: 0.0, feature: "tnum" }
  optical_dark_mode:
    body_line_height_boost_sp: 1
    body_tracking_boost_sp: 0.08
    max_heading_weight: 600
  case_rule: "Sentence case everywhere — zero uppercase tracked labels."

spacing:
  base_grid_dp: 4
  scale_dp: [4, 8, 12, 16, 20, 24, 32, 40, 48, 64]
  screen_horizontal_dp: 20
  card_padding_dp: 16
  hero_card_padding_dp: 20
  grid_gap_dp: 12
  section_gap_dp: 24
  min_touch_target_dp: 48
  reading_measure_max_dp: 640
  floating_nav_clearance_dp: 96   # Minimum bottom contentPadding clearance below scrollables

radii:
  system: "Continuous squircle/rounded hierarchy; nested inner = outer - padding (min 4dp)"
  chip_tag_dp: 8
  control_button_input_dp: 12
  standard_card_dp: 16
  hero_card_dp: 20
  modal_sheet_top_dp: 24
  floating_nav_pill_dp: 999

elevation_and_depth:
  dark_strategy: "Surface luminance steps + 0.8dp hairlines (no drop shadows on cards)"
  light_strategy: "Tonal steps + 0.8dp hairlines; 2dp soft shadow on elevated sheets only"
  floating_nav:
    blur_radius_dp: 20
    backdrop_alpha_dark: 0.90
    backdrop_alpha_light: 0.92
    border_dp: 0.8
    elevation_shadow_dp: 12

icons:
  stroke_width_dp: 1.5
  cap: "Round"
  join: "Round"
  grid_dp: 24
  standard_size_dp: 20
  nav_size_dp: 22
  empty_state_size_dp: 28
  color_rule: "Inherit secondary or muted ink role; accent only on active tab or primary mode mark."

motion:
  curve_name: "LinkEaseOut"
  cubic_bezier: [0.22, 1.0, 0.36, 1.0]
  springs_allowed: false          # Zero bouncy springs
  durations_ms:
    micro_feedback: 150           # Press scale 0.98f, haptics sync
    tab_and_nav_shrink: 260       # Living nav icon animation (240-300ms), scroll-minimize morph to Anchor Pill
    screen_and_card_expand: 280   # Card-to-editor expand, sheet enter/exit, crossfades
    boot_total: 3050              # Intentional ~2.9-3.2s cold-launch sanctuary loading boot
  interruptible: true
  reduce_motion_respected: true
```

---

# L∫NK (`selah-notes-android`) — Master Design System (`DESIGN.md`)

> **Credit & Methodology:** Built on the **Unslop** 9-pass design craft framework by Damir Sokolovsky ([@heydamir](https://x.com/heydamir), CC BY 4.0) combined with the **getdesign.md / VoltAgent** structured token specification.

---

## 1. Overview & Identity to Protect

**L∫NK** (*"Life Is Nothing without the King"*) is an offline-first, zero-lag native Android notebook for Christians. Its design soul sits closer to **Day One** and **Bear** than to a software dashboard: quiet, reverent, warm, literary, and unhurried.

### The Five-Line Unslop Direction
1. **Product:** An offline-first notebook for Christians to capture live sermons, daily devotions, Bible studies, outlines, and answered prayers without app-switching.
2. **Character:** Quiet, reverent, warm.
3. **World:** Sanctuary vellum at dusk, fountain ink on textured paper, ribboned Scripture, and soft pewter light.
4. **Moments:** The compact **A quiet pause** reflection card with book-grade serif Scripture, and the cold-launch calligraphic `∫` ink reveal unveiling **`J E S U S   C H R I S T`** (*Colossians 1:17*).
5. **Signature:** The broad-nib calligraphic **`∫`** mark (Colossians 1:17 — *"in Him all things hold together"*), carried across the `L∫NK` wordmark, boot choreography, launcher icon, and sparse `IntegralChapterDivider` transitions. **No-Crossbar Rule:** Intersecting horizontal crossbars inside the `∫` stem are explicitly **banned** everywhere so `L∫NK` never reads as `LfNK`; draw `∫` as a clean, balanced S-curve with at most a subtle detached accent dot cleanly *above* the curve, never touching or crossing the stem.

### Identity Guardrails
- **Never SaaS, fintech, or glowing AI dashboard:** Zero neon gradients, zero radial color blobs, zero uppercase tracked kickers, zero sparkle/magic-wand AI icons, zero gamified fire streaks, and zero multi-level card nesting.
- **Tactile Sanctuary Craft (v2.1 Authorized):** Whisper-soft top ambient twilight depth (`<= 12%` monochrome/accent warmth tinted from the active reading mode), sleek frosted glass rim on the floating navigation bar, custom living `1.5dp` nav icon animations, delicate low-opacity (`5–8%`) corner architectural line-art watermarks (`∫`, lectern, gathering sheets, ribboned Bible, outline rules), and an intentional `~3.0s` (`2.9–3.2s`) cold-launch sanctuary boot screen with hairline progress track and discreet tap-to-skip.
- **100% Feature Preservation:** All existing features remain intact—5 Note Modes, offline auto-formatter & shorthand verse normalization (`jn 3 16` / `awit 23 1`), inline verse detection + Blue Letter Bible fallback, Milestone 2 inline verse insertion hook, Photo-proof Mentor Check-In, Prayer Tracker (Active vs. Answered testimonies + Sanctuary Celebration), SQLite FTS5 search, SAF `.zip`/`.md` backup, GitHub Releases update checker, Warm Paper / Night Vellum / AMOLED modes, custom accent hues, Gentle Reveal toggle, and Reduce Motion.

---

## 2. Colors

### Default Palette: Deep Navy-Black Sanctuary (`Night Vellum`)
Every surface derives from a single ink-tinted navy-slate ramp so the screen stays calm during early-morning devotions and dim church services:
- **Canvas (`background`):** `#0C101B` — deep navy-black; low glare without harsh `#000000` edge clipping.
- **Card Surface (`surface`):** `#131927` — muted blue-gray; separates content softly from canvas without heavy borders.
- **Raised / Sheet (`surfaceElevated`):** `#1A2234` — bottom sheets, expanded drawers, search bar, active input surfaces.
- **Subtle Fill (`surfaceSubtle`):** `#222C42` — pressed states, secondary chips, inactive pill tracks.
- **Ink Hierarchy (Strict 3 Roles):**
  - `inkPrimary`: `#EFEBE3` — warm off-white for titles, Scripture, and primary prose.
  - `inkSecondary`: `#B8B3A8` — warm stone for body excerpts and descriptions.
  - `inkMuted`: `#7F8699` — muted blue-gray for timestamps, icons, and secondary metadata.
- **Hairlines (`outlineSoft`):** `inkPrimary` at **8% opacity** (`#14EFEBE3`). Never use bright high-contrast strokes.

### Optional Reading Modes (in Settings)
- **Warm Paper (Light):** `#FAF7F2` canvas, `#F2EDE4` card surface, `#FFFFFF` elevated sheet, `#23201C` warm charcoal ink.
- **AMOLED Sanctuary (True Black):** `#000000` canvas, `#0A0D14` card surface, `#111622` elevated sheet, `#E5E1D8` softened parchment ink.

### Single Muted Accent Policy
- **One accent per screen, max 1 highlight element.** Never stack colored pills, colored icons, and colored borders on the same view.
- **Default Calm Accents (Muted, Non-Neon):**
  - **Muted Purple** *(default sanctuary violet-slate)*: `#988AC4` (dark) / `#695A99` (light).
  - **Warm Soft Blue** *(calm blue option)*: `#7597C2` (dark) / `#4B6E99` (light).
  - Additional muted presets (Sage Olive, Soft Terracotta, Muted Amber, Slate Teal) and custom hue slider remain available in Settings with automatic WCAG contrast clamping (`>= 4.5:1` for text on accent, `>= 3.0:1` for UI).

---

## 3. Typography

Zero system fallbacks (`FontFamily.Serif` / `SansSerif` / `Monospace` are banned). All 4 SIL OFL families are bundled in `app/src/main/res/font/`.

| Family | Strict Usage Rule | Weights Bundled |
|---|---|---|
| **Newsreader** | **Headings & display titles ONLY** (`L∫NK` wordmark, screen titles, section headers, note titles, mode card titles, empty-state headline). | 400, 500, 600, 400i, 500i |
| **Literata** | **Scripture quotes & devotional reading ONLY** (`A quiet pause` verse card, inline blockquotes, verse sheet preview). | 400, 500, 600, 400i |
| **Plus Jakarta Sans** | **Everything else** (note prose, UI labels, descriptions, buttons, navigation labels, editor toolbar, settings). | 400, 500, 600, 700, 400i |
| **JetBrains Mono** | **Strictly tabular numbers & Bible school outlines** (`tnum` dates, streaks, verse counts, version strings, hierarchical `Outline` mode). | 400, 500, 600 |

### Typographic Rules
1. **Sentence case everywhere:** `"A quiet pause"`, `"Start a note"`, `"Recent notes"`. Never `REMEMBER & REFLECT` or `NAVIGATION`.
2. **Weights capped at 400–500 (600 rare):** Hierarchy comes from size, serif/sans contrast, and ink role—never heavy `700`/`800` blocks.
3. **Tabular numerals (`tnum`):** Applied to every streak label, date, note count, and timer so columns never jitter.
4. **Balanced headlines:** Short titles wrap evenly without awkward 1-word orphan lines (`TextAlign.Start`, `maxLines = 2`).
5. **Dark-mode optical comfort:** On `Night Vellum` and `AMOLED`, add `+1sp` line-height and `+0.08sp` letter-spacing to long-form body and Scripture styles to prevent halation.

---

## 4. Layout & Safe-Area Architecture

### Edge-to-Edge & Safe-Area Insets (Step 2 Fix)
- **Top & Bottom Insets:** Every screen respects `WindowInsets.statusBars`, `WindowInsets.navigationBars`, and `WindowInsets.ime` properly via `contentPadding` + `imePadding()` (in Editor & Bottom Sheets).
- **Bottom Nav Clearance:** Every scrollable container (`LazyColumn`, `Column.verticalScroll`) reserves `contentPadding.calculateBottomPadding() + 96.dp` (or dynamic bar height + `28.dp`) so the last note card, prayer item, or settings row scrolls cleanly **above** the floating navigation pill—nothing is ever trapped underneath.
- **Reading Measure Cap:** Content columns cap at `widthIn(max = 640.dp)` centered horizontally for tablets and foldables.
- **No Tab Swiping:** Top-level destinations (`Home`, `Library`, `Prayers`, `Settings`) switch strictly via the floating bottom pill (or left `NavigationRail` on `>= 600.dp`) to avoid gesture conflicts with swipe-to-dismiss sheets and predictive back.

### Screen Hierarchy Specifications

#### Home Screen (`HomeScreen.kt`) — Step 4 Hierarchy
Ordered top-to-bottom on a clean `20.dp` horizontal margin and `4.dp`-grid rhythm:
1. **Minimal Masthead:**
   - Left: **`L∫NK`** custom calligraphic wordmark (`LinkWordmark`), clean and uncrowded.
   - Right: **Search shortcut** (48dp icon button jumping to Library search) + **Profile / Settings shortcut** (48dp target). *Theme / Dim Sanctuary quick toggle moves into Settings so the Home header stays serene.*
2. **Compact "A quiet pause" Verse / Reflection Card (Step 3 Fix):**
   - **Never hogs 1/3 of the screen:** Compact `16–20.dp` padding, concise 2–3 line Scripture or past-note excerpt (`maxLines = 4` with tap-to-expand).
   - **Label:** `"A quiet pause"` in calm sentence case (`inkMuted`, no all-caps, no dot separator).
   - **Footer Row:** Translation label (`BSB`, `ESV`, etc. in `inkMuted` mono) + interactive verse reference + **Save / Share** quiet `48dp` icon actions + **real filled primary `"Reflect"` button** (`accent` fill with `onAccent` text, `40dp`–`48dp` touch target) — the **only** filled primary highlight on Home.
3. **Full-Width Personal Devotion Primary Card:**
   - Full width (`fillMaxWidth()`), single calm tonal surface (`surface`).
   - **Mystery "0" circle removed.**
   - **Streak copy fixed:** New users (`0` days) see `"Begin today"` in quiet `inkSecondary`/`inkMuted` text—never `"0d"`. Active streaks show tabular `"7 days"` (or `"3d"` compact) without fire emojis or ring counters.
   - **Dynamic State:** If today's devotion already exists, displays **`"Continue today's devotion"`** + a single-line excerpt (`maxLines = 1, overflow = Ellipsis`) of today's entry; otherwise shows **`"Personal Devotion"`** + calm prompt (`"Scripture, reflection, and prayer"`).
4. **Even 2×2 Note Modes Grid:**
   - Four remaining modes in a **symmetrical 2×2 grid** (`Church Sermon`, `Conference`, `Bible Study`, `Pastor / Outline`).
   - **Identical card size & height** across all four tiles—zero asymmetric orphan row, zero empty caverns.
   - Each tile contains exactly: `20dp` `1.5dp`-stroke icon + `Newsreader` title + 1-line description (`maxLines = 1` or `2` tight).
5. **Artisanal Divider (`IntegralChapterDivider`)** *(optional, max 1 on Home)* separating capture from recent notes.
6. **Recent Notes Section:**
   - Quiet section header `"Recent notes"` (remove `"1 saved"` / count badges—keep header clean).
   - **Real Cards (`surface` with `16dp` radius and `0.8dp` hairline):** Title (`Newsreader` Medium), 2-line excerpt (`Plus Jakarta Sans`), tabular date (`JetBrains Mono`), quiet mode label, and clickable inline verse chips (`6–8dp` radius) inside the card.
   - **Calm Empty State:** When zero notes exist, render a single `1.5dp` line mark (`28dp`), a calm sentence-case prompt (`"Your quiet notes will live here"`), and one gentle action—zero cartoon illustrations or mascot art.

#### Library Screen (`LibraryScreen.kt`)
- **Collapsing Editorial Title:** Large `Newsreader` `"Library"` header collapses smoothly into a compact top bar on scroll.
- **Bottom-Anchored Search:** Search bar sits anchored near the bottom above the floating nav (ergonomic thumb reach, Library-only—removed from Home body), powered by offline Room SQLite FTS5.
- **Quiet Filter Chips:** Mode, Bible Book, Speaker, Tag.
- **Skeleton Loaders:** Calm tonal placeholder bars shown during initial/filter load without shimmer rainbow effects.

#### Prayers Screen (`PrayersScreen.kt`)
- **Collapsing Editorial Title:** `"Prayers"` collapsing header + quiet `+ New prayer` action.
- **Hairline Segment Tabs:** `Active` / `Answered` (counts in subtle `tnum` text, no glowing pills).
- **Answered Testimony Treatment:** `2dp` vertical accent quote bar on the left edge of testimony text.
- **Sanctuary Celebration:** Subtle olive/oil-lamp ring animation + haptic feedback when marking a prayer answered.

#### Note Editor (`NoteEditorScreen.kt`) — Step 5 Level-Up
- **Quiet Autosave Indicator:** Subtle `"Saved"` status in `inkMuted` (`12sp`, fades quietly after local Room write completes).
- **Mode-Specific Template Prompts:** Collapsible or lightweight inline structure per mode:
  - *Personal Devotion:* Scripture · Reflection · Prayer
  - *Church Sermon:* Speaker · Passage · Takeaways
  - *Conference:* Event · Speaker · Action items
  - *Bible Study:* Passage · Context · Questions
  - *Pastor / Outline:* Title · Hierarchical Points (`I. A. 1.`) · Supporting Verses
- **Tap Verse Chip Insert Hook:** Tapping any detected inline verse chip exposes `"Insert verse text"` (ready to wire straight to Milestone 2 offline BSB/WEB/KJV/ADB/OSND Bible lookup, with `"Open in BLB"` fallback when offline translation is unavailable).
- **Keyboard-Attached Toolbar (`imePadding()`):** Clean single-row horizontal bar above the IME with `48dp` touch targets:
  - `Bold` · `Heading` · `Verse` · `Checklist` · `Takeaway` (`>> `) · `Tidy` (uses `LinkIcons.TidyFormat`, never magic wand)
- **Focus Mode:** One-tap distraction-free toggle that smoothly fades out top chrome, metadata drawer, and secondary bars—leaving only the writing canvas and quiet `"Saved"` / exit affordance.
- **Share / Export:** Export current note as clean formatted plain text/Markdown OR generate a calm **shareable quote image** card (warm vellum/navy-black typography card with Scripture/takeaway + `L∫NK` footer).

#### Settings Screen (`SettingsScreen.kt`)
- Houses **Reading Mode** (`Night Vellum` default, `Warm Paper Light`, `AMOLED Sanctuary`), **Accent Color** (Warm Soft Blue, Muted Purple, presets, custom hue), **Surface Look** (`Soft Paper` / `Liquid Glass`), **Typography** (`Newsreader`, `Literata`, `Plus Jakarta Sans`, `JetBrains Mono`), **Gentle Reveal** toggle & speed, **Reduce Motion**, **Tidiness Style**, **SAF Backup & Restore**, **GitHub Releases Update Checker**, and **About / Open-Source Bible Attributions**.

---

## 5. Elevation, Depth & Floating Navigation

### Surface Hierarchy
1. **Tier 0 — Canvas (`background`):** `#0C101B` (Night Vellum). No elevation.
2. **Tier 1 — Card (`surface`):** `#131927` with `0.8dp` hairline (`outlineSoft`). Zero drop shadows in dark mode; depth comes from clean luminance stepping.
3. **Tier 2 — Elevated Sheet / Modal (`surfaceElevated`):** `#1A2234`, `24dp` top radius, swipe-to-dismiss enabled.

### Frosted Floating Bottom Navigation Pill (Steps 2 & 7)
- **Zero Bleed-Through:** Applies sleek frosted Sanctuary Glass (real specular top rim + high-opacity backdrop `#E6121724` / `#EBFAF7F2` / `#EB0A0D14`) **plus** a soft neutral elevation shadow (`12dp`) and `0.8dp` hairline rim so scrolling note text never bleeds transparently behind icons.
- **Scroll-Minimize Morph to Sanctuary Anchor Pill:** As the user scrolls down, non-active tabs condense and dissolve toward center while the floating bar morphs inward into a compact jewel-like **Sanctuary Anchor Pill** (active animated icon + subtle `∫` mark). Tapping that pill, scrolling up, or reaching the top blooms and unfolds the full 4-tab floating bar smoothly back open (`260ms` `LinkEaseOut`).
- **Living Animated Nav Icons (`1.5dp` stroke, `240–300ms` `LinkEaseOut`):** Home `∫` mark gently strokes/pulses, Library book visibly opens, Prayers heart softly fills with a calm pulse, Settings dial turns smoothly—zero bounce.
- **Long-Press Home Tab Shortcut:** Long-pressing the `Home` tab in the floating bar opens a compact quick-action popover: **`New devotion`** / **`New sermon`** (plus subtle haptic tap).

---

## 6. Shapes & Continuous Corner-Radius System

Use one consistent rounded-corner hierarchy everywhere (`RoundedCornerShape` / continuous feel) with strict nested radius math (`inner = outer - padding`, minimum `4.dp`):

| Element | Corner Radius | Notes |
|---|---|---|
| Verse chip / keycap / inline tag | `8.dp` | Nested inside `16.dp` cards with `8–12.dp` gap |
| Buttons / Inputs / Toolbar pills | `12.dp` | Filled `"Reflect"` CTA, text fields, mode filter chips |
| Standard cards (`Recent notes`, `2×2 mode tiles`, `Prayer cards`) | `16.dp` | Uniform across all sibling cards |
| Primary Hero (`Personal Devotion`, `A quiet pause`) | `20.dp` | Distinct focal weight |
| Modal bottom sheets (`CalmVerseBottomSheet`, `PrayerEditor`) | `24.dp` (top) | Swipe-to-dismiss drag handle |
| Floating navigation bar | `999.dp` | True capsule pill |

---

## 7. Icons, Interactions & "Feels Expensive" Details

### Unified `1.5dp` Stroke Iconography (Step 2 & 3)
- **Uniform `1.5dp` stroke**, `StrokeCap.Round`, `StrokeJoin.Round`, `24×24` viewport across **every** icon (`LinkIcons.kt`, `ModeIcons.kt`, nav icons, toolbar icons, empty-state marks).
- **Church Sermon Icon Redraw (Critical Fix):** Replace the current narrow arch (`SermonPulpit`) which reads as a tombstone silhouette. Redraw as a recognizable **Open Word on a Wide Lectern / Sanctuary Roof with Crossed Beam** (clear architectural silhouette with horizontal eaves or stepped lectern base—unmistakably a church/sermon, never a headstone).
- **No emoji icons, no AI sparkles, no magic wands, no flame icons, no rounded colored icon boxes.**

### "Feels Expensive" Tactile Craft (Step 6)
- **Skeleton Loaders:** Calm static/low-contrast tonal skeleton placeholders during note/library query hydration.
- **Optimistic Updates:** Saves, toggles, prayer status changes, and bookmarks update UI state immediately before Room disk commit finishes.
- **Undo Toast on Delete:** Deleting a note or prayer executes optimistically and shows a clean bottom Undo snackbar/toast (`"Note deleted · Undo"`). **Never show `"Are you sure?"` confirmation dialogs.**
- **Local-First Instant Loading:** Zero blocking spinners on cached Room flows.
- **Swipe-to-Dismiss Sheets:** Native vertical drag dismissal on verse, prayer, and export sheets.
- **Interruptible Animations & Predictive Back:** All transitions use cancellable `animate*AsState` / `Animatable` and support Android 14+ predictive back gesture cleanly.
- **Card-to-Editor Expand Transition:** Tapping a note card or mode card expands smoothly into `NoteEditorScreen` (`280ms`, `LinkEaseOut`), rather than an abrupt cut.
- **48dp Minimum Tap Targets:** Enforced on every icon button, chip, verse link, clear button, and nav tab.
- **Subtle Haptics:** `HapticFeedbackType.TextHandleMove` / `LongPress` on tab switch, explicit save/autosave confirm, long-press Home shortcuts, and marking a prayer answered.

### Boot Signature & Divider (Protected)
- **Cold Launch Sanctuary Boot (`BootSplashOverlay.kt`, ~2.9–3.2s):** Intentional unhurried calligraphic `∫` ink draw via `PathMeasure` -> `L∫NK` wordmark lockup -> *"Life Is Nothing without the King"* -> center-outward ink rule unveiling **`J E S U S   C H R I S T`** + *Colossians 1:17* -> slim hairline progress track & *"Preparing your sanctuary…"* whisper -> seamless morph into Home. Tap-to-skip and `ReduceMotion` bypass preserved.
- **`IntegralChapterDivider`:** Centered `12dp` calligraphic `∫` flanked by fading `0.8dp` hairlines—maximum 1–2 per screen.

---

## 8. Do's and Don'ts

| Do | Don't |
|---|---|
| Keep `#0C101B` canvas and `#131927` surfaces calm and low-saturation | Never use purple-to-blue gradients, neon borders, or glowing radial blobs |
| Use **Newsreader / Literata** strictly for headings & Scripture | Never use serif fonts for buttons, nav labels, settings rows, or body prose |
| Write in quiet sentence case (`"A quiet pause"`, `"Begin today"`) | Never use all-caps tracked kickers (`"REMEMBER & REFLECT"`) or `"0d"` / `"1 saved"` badges |
| Use `"Undo"` snackbar on delete with optimistic removal | Never interrupt flow with `"Are you sure?"` delete confirmation modals |
| Enforce `48dp` touch targets & `96dp+` bottom nav scroll clearance | Never trap list items under the floating nav pill or allow text bleed-through |
| Draw every icon at `1.5dp` stroke in `inkSecondary` / `inkMuted` | Never mix stroke weights, use emoji as icons, ship tombstone-like sermon glyphs, or draw intersecting crossbars inside `∫` |
| Use slow `200–300ms` `CubicBezier(0.22, 1, 0.36, 1)` fades/slides | Never use bouncy springs (`DampingRatioMediumBouncy`), `animate-pulse`, or `transition-all` |

---

## 9. Strict 9-Pass Unslop Execution Order

When applying this specification to Kotlin/Compose code, execute **one pass at a time across all affected screens** in this exact sequence. Never skip ahead—spacing alters rhythm, copy alters layout width, and visuals/motion must land on an already-sound structure.

1. **`01 Spacing`:** Lock `4dp` grid (`16dp` cards, `20dp` screen padding, `12dp` grid gaps, `24dp` section gaps), top/bottom `WindowInsets` safe areas, `>= 96dp` bottom scroll clearance above floating nav, and `48dp` minimum tap targets everywhere.
2. **`02 Color`:** Apply `#0C101B` deep navy-black Night Vellum default, `#131927` / `#1A2234` muted blue-gray surfaces, `#EFEBE3` warm off-white text, 3 text roles, `0.08` hairlines, frosted blur + shadow on floating nav, and single muted accent (`Warm Soft Blue` / `Muted Purple`) with Warm Paper & AMOLED preserved in Settings.
3. **`03 Icons`:** Unify all `ImageVector` glyphs at `1.5dp` stroke, redraw `SermonPulpit` so it reads clearly as a church/sanctuary/lectern (never a tombstone), remove mystery `"0"` streak ring/circle, add slow animated nav icons (heart fill, book open), and strip decorative icon boxes.
4. **`04 Copy`:** Replace `"REMEMBER & REFLECT · A QUIET PAUSE"` with `"A quiet pause"`; replace `"0d"` with `"Begin today"`; remove `"1 saved"` and redundant badges (max 1 highlight per screen); enforce sentence case, zero exclamation marks, and zero trailing periods on labels.
5. **`05 Type`:** Enforce strict font separation—`Newsreader`/`Literata` ONLY for headings & Scripture, `Plus Jakarta Sans` for all UI & notes, `JetBrains Mono` strictly for `tnum` dates/streaks and Bible school outlines; verify dark-mode optical leading/tracking and balanced headlines.
6. **`06 Layout`:** Re-architect Home (`L∫NK` + Search/Settings header, theme toggle moved to Settings; compact `A quiet pause` card with translation + save/share + filled `"Reflect"` button; full-width `Personal Devotion` primary card with `"Continue today's devotion"` + 1-line excerpt; even `2×2` mode grid; real `Recent notes` cards), collapsing titles on Library & Prayers, bottom-anchored search in Library only, and no tab swiping.
7. **`07 Details`:** Apply single continuous corner-radius system (`8/12/16/20/24/999dp` with nested math), quiet `"Saved"` autosave indicator, mode template prompts, tap verse chip insert hook, keyboard toolbar (`Bold`, `Heading`, `Verse`, `Checklist`, `Takeaway`, `Tidy`), Focus Mode, clean text & quote-image share/export, Undo delete toast, optimistic updates, skeleton loaders, and long-press Home tab shortcuts.
8. **`08 Visuals`:** Refine calm `1.5dp` empty-state line mark (zero cartoon illustrations), verify `L∫NK / JESUS CHRIST` boot signature & `IntegralChapterDivider` restraint, and tune quote-image export card layout.
9. **`09 Motion`:** Replace all bouncy springs with `CubicBezier(0.22, 1, 0.36, 1)` (`150–280ms`), implement scroll-shrinking floating nav pill, card-to-editor expand transition, swipe-to-dismiss sheets, Android predictive back, subtle haptics, and `ReduceMotion` bypass—then run full Gradle build verification.
