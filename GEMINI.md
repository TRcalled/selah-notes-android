# Selah Notes (Android) — Project Rules

An offline-first, lightweight Android notes app for Christians with a calm, soft minimalist design inspired by the Haven Bible app.

## Design & Experience Principles
- **Theme & Aesthetic:** Fully customizable colors, defaulting to warm soft blue. Support three reading modes:
  - Warm Paper light mode
  - Night Vellum dark mode
  - AMOLED church mode (true black for low-light sanctuaries)
- **Typography & Layout:** Generous whitespace, readable serif typography for Scripture, and clean sans-serif typography for notes.
- **Motion:** Subtle, smooth, toggleable typewriter/token-reveal animation for devotions and reminder cards.

## Tech Stack
- **Language & UI:** Native Android using Kotlin, Jetpack Compose, and Material 3.
- **Persistence & Search:** Room + SQLite FTS5.
- **Architecture:** 100% offline-first, lightweight, zero lag. No network dependency for core note-taking, formatting, verse detection, search, or devotion reminders.

## Permanent Engineering Rules
1. **Priority #1 — Radical Ease of Use:** Design for zero app-switching during live sermons. Every frequent action (formatting, inserting verses, creating prayer items, navigating outlines) must be fast and low-friction.
2. **Modular Code:** Keep files small, focused, and modular. Avoid monolithic screens, ViewModels, or repositories.
3. **No Placeholders:** Zero placeholder `TODO`s or stubbed-out fake logic in completed work.
4. **Android Best Practices:**
   - Follow Android edge-to-edge guidelines (proper system bar and IME inset handling, legible system bars across light/dark/AMOLED themes).
   - Follow Jetpack Compose performance best practices (stable state, scoped recompositions, lazy list keys, avoid unnecessary allocations in composition).
5. **Verification Gate:** Never mark a task done until Kotlin/Gradle builds cleanly with zero errors.
