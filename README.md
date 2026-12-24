# CoreKit

**CoreKit** is a modular all-in-one pocket workspace developed by **Lockrion** using Kotlin Multiplatform and Compose Multiplatform. It combines essential everyday tools in a single customizable dashboard with a dark hexagonal design and individual module accents.

## Current Release

- **Version:** 1.0.1 (versionCode 2)
- **Status:** Closed beta preparation / Google Play testing
- **Android package:** `com.lockrion.corekit`
- **Available modules:** 4 of 12
- **Languages:** English and Russian

## Available Tools

### Calculator
- Basic and scientific calculations, percentages and discounts.
- Live results, calculation history and clipboard copying.

### Clock
- Clock, alarm clock, countdown timer, stopwatch and world clock.
- Circular time selection for alarms and timers.
- World clock with searchable cities and multiple time zones.

### Notepad
- Plain text notes and interactive checklists.
- Pin important notes and track checklist completion.
- Grid and list layouts, with pinned notes displayed first.

### Calendar
- Monthly calendar with month navigation and event indicators.
- Create, edit and delete timed or all-day events.
- Simplified event editor with circular time selection.

## Workspace and Settings

- Dark interface with emerald accents and a hexagonal background.
- Live module previews on the dashboard.
- Drag-and-drop card ordering and visibility settings for released modules.
- English and Russian localization.
- Local storage for settings and supported tool data.
- No account or registration required for the available tools.

## Modules in Development

The following eight modules remain in the source code but are intentionally hidden from the dashboard and visibility settings in version 1.0.1. They will be enabled individually after refinement and testing.

| Module | Release status |
| --- | --- |
| Unit and Currency Converter | Hidden |
| QR Scanner and Generator | Hidden |
| Password Generator | Hidden |
| Voice Recorder | Hidden |
| Flashlight | Hidden |
| Measurement Tools | Hidden |
| Document Scanner | Hidden |
| Randomizer | Hidden |

The release allowlist is maintained in `CoreKitModels.kt` (`releasedCoreToolIds`). Hiding modules does not remove their implementation or stored data.

## Automated Testing

Latest reported Android debug unit test results for version 1.0.1:

| Module | Passed | Failed |
| --- | ---: | ---: |
| Calculator | 58 | 0 |
| Clock | 32 | 0 |
| Notepad | 32 | 0 |
| Calendar | 36 | 0 |
| **Total** | **158** | **0** |

```text
COREKIT | Total: 158 | PASS: 158 | FAIL: 0 | SKIP: 0
BUILD SUCCESSFUL
```

These results cover automated module logic tests, not all Android hardware behavior, UI interactions or iOS functionality.

## Build and Test

Open the project in Android Studio or use the Gradle wrapper from the repository root.

Build the Android debug APK:

```bash
./gradlew :androidApp:assembleDebug
```

Run all Android debug unit tests:

```bash
./gradlew :shared:testDebugUnitTest --console=plain
```

For Google Play distribution, generate a signed release Android App Bundle (AAB) using the existing signing key. Keep signing keys and passwords outside version control.

## Technology and Project Structure

- **Kotlin Multiplatform** and **Compose Multiplatform**.
- `androidApp/` — Android application entry point, launcher resources and release configuration.
- `shared/src/commonMain/` — shared UI, dashboard, tool modules, themes and localization resources.
- `shared/src/androidMain/` — Android-specific implementations.
- `shared/src/iosMain/` — iOS-specific implementations; iOS feature parity is not yet verified.

## Roadmap

- Complete Google Play closed testing and address tester feedback.
- Refine and test the eight hidden modules before enabling them in future releases.
- Improve platform integration, reliability and usability.

## Website and Support

- Website: https://lockrion.com/corekit/
- Privacy Policy: https://lockrion.com/corekit/privacy.html
- Developer: Lockrion
