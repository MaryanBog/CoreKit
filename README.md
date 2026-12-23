# COREKIT

**COREKIT** is a modular all-in-one pocket workspace built with **Kotlin Multiplatform & Compose Multiplatform**. Instead of juggling dozens of separate ad-supported utilities, COREKIT brings essential everyday tools together on a single dark hexagonal desk with live interactive module cards.

---

## Implemented Features (MVP)

### 1. Modular Hub (Workspace Desk)
* **Hexagonal UI in Emerald Neon (`#00E676`)**: Deep charcoal background (`#080B0E`), lightweight `Canvas`-rendered honeycomb grid, and high-contrast cards with individual neon accents.
* **Live Card Previews**: Every card on the desk displays real-time data without needing to open the tool (live clock & active countdown timer, current date & next upcoming event, pinned/latest note or checklist progress, and last calculation).
* **Desk Customization (`EDIT DESK`)**:
  * **Drag & Drop**: Freely reorder tool cards across the grid.
  * **Show / Hide Modules**: Hide unused tools from the desk and restore them anytime.
* **Bilingual Localization (`EN` / `RU`)**: All UI strings are stored in `composeResources` (`strings.xml` / `values-ru/strings.xml`) with instant on-the-fly language switching from the settings menu.

### 2. Built-in Tools (4 Core Modules)
* **Calculator (`Calculator`)**: Chained math expressions, percentages, live result preview, one-tap copy to clipboard, calculation history with tap-to-reuse, and automatic live card updates in the hub.
* **Clock (`Clock`)**:
  * **Time**: Large digital system clock with live seconds and date.
  * **Timer**: Quick presets (`1m`, `5m`, `15m`, `25m`), `±1m` step controls, and a background countdown that keeps ticking right on the hub card.
  * **Stopwatch**: High-precision stopwatch with hundredths of a second and lap recording (`Lap`).
* **Notepad (`Notepad`)**: Create plain text notes or interactive checklists with completion tracking, pin important notes to the top, and display the top note directly on the hub card.
* **Calendar (`Calendar`)**: Interactive monthly grid with month navigation, event indicator dots, quick event creation with timestamps, and next-event preview under the date in the hub.

---

## Roadmap (Future Plans)

### Core Enhancements
* **Local Persistence**: Save card ordering, visibility preferences, selected language, calculator history, notes, and calendar events across app restarts.
* **System Back Navigation**: Handle system back gestures/buttons (`BackHandler`) to smoothly return from an open tool to the main desk.
* **Alerts & Reminders**: Sound/vibration feedback on timer completion and scheduled notifications for calendar events.

### Upcoming Module Cards
* **Unit & Currency Converter (`Converter`)**: Instant conversion for length, weight, temperature, speed, volume, and currencies.
* **QR & Password Studio (`QR & Passwords`)**: Strong password generator and fast QR code scanner/generator.
* **Flashlight & Bubble Level (`Utility Tools`)**: Flashlight controller (with SOS mode) and accelerometer-based spirit level.
* **Voice Memo (`Voice Memo`)**: Quick audio note recording directly from the desk.
* **Focus / Pomodoro (`Focus`)**: Extended focus sessions with productivity stats.

---

## Tech Stack & Project Structure

* **Kotlin Multiplatform (`1.9.24`)** + **Compose Multiplatform (`1.6.11`)**
* `androidApp/` — Android entry point, adaptive launcher icons, and manifest
* `shared/src/commonMain/` — Shared hub UI, tool modules, theme, and localization (`composeResources`)
* `shared/src/androidMain/` & `shared/src/iosMain/` — Platform-specific implementations (`expect/actual`) for system date/time, calendar grid, and locale
