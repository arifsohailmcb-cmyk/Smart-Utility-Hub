# Smart Utility Hub

A native Android utility app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, and **DataStore**.

## Features

1. **Modern Home Dashboard** — Time-aware greeting, live clock hero card, daily task completion progress, quick-access 2×2 tool grid, and previews of upcoming tasks and recent notes.
2. **Working Calculator** — Exact `BigDecimal` recursive-descent expression evaluator supporting `+`, `−`, `×`, `÷`, `%`, parentheses `( )`, sign toggle `±`, decimals, live result preview, haptic feedback, clipboard copy, and persistent history stored in DataStore.
3. **Live Digital Clock** — Animated circular seconds dial, pulsing colon, 12/24-hour format toggle, seconds toggle, timezone and day-of-year readout, plus built-in **Stopwatch** (with laps) and **Countdown Timer** (with quick presets).
4. **Notes** — Add, edit, delete, search, pin to top, and assign from 6 color accents. Stored locally in Room SQLite.
5. **To-Do List** — Add, edit, delete, toggle completion with animated checkmarks, filter (`All` / `Active` / `Done`), assign priority (`Low` / `Medium` / `High`), track completion progress, and clear completed items. Stored locally in Room SQLite.
6. **Dark & Light Theme** — Choose `System`, `Light`, or `Dark`, plus optional **Dynamic Color (Material You)** on Android 12+.
7. **Settings Screen** — Theme mode, dynamic color, display name, 24-hour clock format, seconds visibility, haptic feedback toggle, and local data management controls.
8. **100% Local Persistence** — Room database for Notes & Tasks; DataStore Preferences for theme, settings, and calculator history.

## Tech Stack

- **Language:** Kotlin 2.0.21
- **UI:** Jetpack Compose (BOM `2024.10.01`), Material 3, Material Icons Extended
- **Navigation:** Navigation Compose 2.8.3
- **Persistence:** Room 2.6.1 (KSP) + DataStore Preferences 1.1.1
- **Build:** Android Gradle Plugin 8.5.2, Gradle 8.8
- **SDK:** `minSdk 26` (Android 8.0+), `targetSdk 35`, `compileSdk 35`

## Build Locally

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

Output APK location: `app/build/outputs/apk/debug/app-debug.apk`

## Automated Build (GitHub Actions)

A workflow is included at `.github/workflows/build-apk.yml`. On every push or pull request to `main`/`master` (or manual dispatch), it runs unit tests, compiles the debug APK, renames it to `Smart-Utility-Hub.apk`, and uploads it as a build artifact.

## Install on an Android Phone

1. Download `Smart-Utility-Hub.apk` onto your Android phone (Android 8.0 / API 26 or newer).
2. Open your phone's **Files** app and tap `Smart-Utility-Hub.apk`.
3. If prompted, tap **Settings** and enable **Allow from this source** for your browser or Files app.
4. Tap **Install**, then **Open** to launch Smart Utility Hub.
