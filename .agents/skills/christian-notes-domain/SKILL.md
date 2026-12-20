---
name: christian-notes-domain
description: Domain architecture, feature specs, offline Bible licensing rules, and 3-milestone roadmap for Selah Notes (Android), an offline-first minimalist Christian notes app.
---

# Selah Notes — Domain Architecture & Roadmap

Selah Notes is an offline-first, lightweight native Android app for Christians (Kotlin, Jetpack Compose, Material 3, Room + SQLite FTS5). Its calm, soft minimalist design is inspired by the Haven Bible app: customizable colors (default warm soft blue), Warm Paper light mode, Night Vellum dark mode, AMOLED church mode, generous whitespace, readable serif Scripture paired with clean sans-serif notes, and a smooth toggleable typewriter/token-reveal animation for devotions and reminders.

## Core Design Constraint
**Radical ease of use and zero app-switching during live sermons.** Every core workflow must work 100% offline with zero lag.

## Feature Architecture

### 1. Five Note Modes
Each note belongs to a mode that shapes its lightweight template, metadata, and prompts without getting in the way:
1. **Personal Devotion** — SOAP structure (Scripture, Observation, Application, Prayer) + daily streak tracking.
2. **Church Sermon** — Speaker, series, date, church/location, key verse, main points, and takeaway callouts.
3. **Conference** — Event name, session/track, speaker, fast live-capture notes, and action items.
4. **Bible Study** — Passage header, context/cross-references, observation questions, group takeaways.
5. **Pastor / Bible School Outline** — Structured hierarchical outline (Roman numerals, points, sub-points, supporting verses, illustrations) for teaching or class prep.

### 2. Smart Writing UX (100% Offline)
- **Local Auto-Formatter / Cleaner:** One-tap or live offline cleanup without network/LLM calls:
  - Normalizes shorthand Scripture references (e.g., `jn 3 16` → `John 3:16`, `1 cor 13 4-7` → `1 Corinthians 13:4–7`, `ps 23 1` → `Psalm 23:1`).
  - Smart bullet continuation and indentation cleanup.
  - Converts `>> ` prefixes into clean, highlighted takeaway callout blocks.
- **Inline Auto-Verse Detector & 1-Tap Insert:**
  - Detects verse references inline as the user types.
  - Offers a 1-tap action chip/popup to insert the full verse text directly into the note (rendered in serif Scripture styling) so users never have to switch between Blue Letter Bible (BLB) and their notes.
  - When no offline translation is installed yet or the user wants deeper study, offers **"Open in BLB"** as a clean verse deep-link fallback.

### 3. Memory & Resurfacing
- **Prayer Tracker:** Linked to or independent of notes, with clear **Active** vs. **Answered** states, dates, optional answered testimony notes, and quick filtering.
- **Past Notes Devotion Reminder Cards:** Gently resurfaces meaningful past notes, verses, and takeaways on the home/devotion view using a subtle, toggleable typewriter/token-reveal animation.

### 4. Safe & Trusted Offline Bibles (Public-Domain / Open-Licensed Only)
Never bundle copyrighted translations without explicit permission. Only use public-domain or open-licensed texts:
- **English:**
  - **BSB** (Berean Standard Bible) — CC0 Public Domain
  - **WEB** (World English Bible) — Public Domain
  - **KJV** (King James Version) — Public Domain
- **Tagalog:**
  - **Ang Dating Biblia 1905 (ADB 1905)** — Public Domain
  - **Biblica Open Tagalog Contemporary Bible / Open Ang Salita ng Diyos (OSND)** — CC BY-SA 4.0 (must display and preserve required attribution in-app, including in an Attributions/Licenses screen)

### 5. Search, Study Tools, Backup & Updates
- **Full-Text Search:** Room + SQLite FTS5 indexing across note titles, bodies, tags, speakers, Scripture references, and prayer items for instant offline search.
- **Study Links & Lexicons:**
  - **"Open in BLB"** deep-link fallback for any detected or selected verse reference.
  - **Offline Strong's Greek/Hebrew Lexicons + Bible Dictionary** with instant lookup and 1-tap copy into notes.
- **Backup & Sync:**
  - Local Backup Export/Import using **Android Storage Access Framework (SAF)** (user-owned, portable archive).
  - Optional **Google Drive sync** in Milestone 3.
- **Updates & Transparency:**
  - **GitHub Releases update-checker** (non-intrusive check notifying the user if a newer release APK exists).
  - **About & GitHub reference** screen showing app version, repository link, and open-license attributions.

## 3-Milestone Roadmap

### Milestone 1 — Core Offline Notes & Calm Writing UX
- Project foundation: Kotlin, Jetpack Compose, Material 3, edge-to-edge layout, Room + SQLite FTS5 database.
- Theme engine: Customizable accent colors (default warm soft blue) + Warm Paper (light), Night Vellum (dark), and AMOLED church modes; serif Scripture + sans-serif note typography; toggleable typewriter/token-reveal animation.
- All 5 Note Modes (Devotion with SOAP + streak, Sermon, Conference, Bible Study, Pastor/Bible School Outline).
- Offline auto-formatter/cleaner (shorthand verse normalization, smart bullets, `>>` takeaway callouts).
- Inline Auto-Verse Detector with **"Open in BLB"** deep-link fallback.
- Prayer Tracker (Active vs. Answered) and Past Notes Devotion Reminder cards.
- Instant offline search via SQLite FTS5.
- Basic local Backup Export/Import via Android SAF.

### Milestone 2 — Offline Bibles & Study Tools
- Bundled/downloadable open-licensed offline Bibles: English (BSB CC0, WEB, KJV) and Tagalog (ADB 1905, Biblica Open Tagalog Contemporary Bible / Open Ang Salita ng Diyos CC BY-SA 4.0 with required attribution screen).
- True **1-tap inline verse insert** from installed offline Bibles directly inside the editor (zero app-switching).
- Offline Strong's Greek/Hebrew Lexicons + Bible Dictionary with 1-tap copy to note or clipboard.
- Enhanced verse comparison/picker while keeping the live-sermon UX fast and minimal.

### Milestone 3 — Cloud Sync, Releases & Polish
- Optional **Google Drive sync** alongside Android SAF local backup/restore.
- **GitHub Releases update-checker** and About / GitHub reference & attribution screens.
- Performance tuning (Compose recomposition profiling, large-library FTS5 indexing checks), accessibility refinements, and release hardening.
