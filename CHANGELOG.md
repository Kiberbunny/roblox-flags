# RBFlags Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.4.0] - 2026-12-09

### Changed
- **Shizuku state sync**: Both `ready` and `serviceRunning` flags now updated atomically via `ShizukuState.refresh()` in permission listener and binder death listener
- **Resource cleanup**: `PrivilegedShell.runViaShizuku` guarantees binder process destruction via `try/finally` with `process.destroy()`
- **Code cleanup**: Removed unused `exportPreset()` method and `isTranssion` variable from MainActivity

### Fixed
- **README**: Corrected "Boost FPS" preset description to 60 FPS (matches actual `FlagsWriter.kt` code)

## [2.3.0] - 2026-12-09

### Added
- **Brand identity**: RBFlags branding throughout (app name, icon, README, LICENSE MIT 2026)
- **GitHub Actions CI/CD**: Automatic build and publish to GitHub Releases under persistent `latest` tag
- **Shizuku support**: Full Shizuku integration for non-root operation (Android 11+)
  - `<queries>` in AndroidManifest for package visibility
  - Binder listeners (`OnBinderReceivedListenerSticky`, `OnBinderDeadListener`) with proper registration/unregistration
  - ProGuard rules to preserve Shizuku classes during minification
- **Root support**: Magisk/KernelSU/APatch detection and request via `su -c`
- **FastFlags management**: 
  - 5 built-in presets (Boost FPS, 120 FPS + optimizations, FPS 120, FPS 60, PC Graphics)
  - Custom presets with save/delete/export/import (JSON format)
  - Direct file picker for export destination (not auto-save to Downloads)
  - Scrollable export dialog (max 3 visible, scroll for more)
  - Built-in presets hidden from export menu
  - Import immediately refreshes "My Presets" list via `FlagPrefs.revision` reactive counter
- **UI/UX improvements**:
  - Material 3 design with custom green theme
  - Compact layout: Root + Shizuku cards in horizontal Row (weight 1f, 36dp buttons)
  - VerticalScroll + imePadding for full-screen usability
  - JSON input field fixed height (150dp)
  - Apply button fixed height (48dp)
  - Bottom row: Clear field + Reset to Stock in Row (44dp, CenterVertically, maxLines=1)
  - Scrollable preset drawers (AnimatedVisibility)
  - Telegram button in toolbar (t.me/QRCor)
  - GitHub button in toolbar
  - Adaptive launcher icon from custom SVG
- **Localization**: Full English/Russian support (strings.xml + values-ru/strings.xml)
- **Reset to Stock**: New `FlagsWriter.reset()` method (deletes settings file + force-stops Roblox)
- **Export/Import**: Scrollable dialog (200dp, max ~3 items), file picker for destination
- **Telemetry-free**: No analytics, no crash reporting, fully offline

### Changed
- **Boost FPS preset**: Optimized for mobile (OpenGLES3, disable post-fx/shadows/bloom/DoF, MSAA=0, shadows=0, texture quality=0, grass=0) with 60 FPS target
- **UI texts**: Shortened Shizuku status to single line ("No permission." / "Нет разрешения.")
- **Bottom buttons**: "Clear field" / "Reset Roblox to stock" (EN), "Очистить поле" / "Сбросить в сток Roblox" (RU)
- **Dialogs**: Opaque Surface background (RoundedCornerShape 28dp, surfaceContainerHigh, elevation 6dp), HorizontalDivider, standard Material 3 buttons
- **Shizuku hints**: Removed verbose warnings from main screen (moved to README)

### Fixed
- Export NPE: Properly save pending export data before launching file picker
- Shizuku binder listener leaks: Class properties with proper registration/unregistration in onCreate/onDestroy
- ProGuard: `-keep class rikka.shizuku.** { *; }` + `-dontwarn rikka.shizuku.**`
- TextOverflow import: Correct path `androidx.compose.ui.text.style.TextOverflow`
- PaddingValues import: From `androidx.compose.foundation.layout`
- Duplicate imports cleanup

### Security
- No network permissions
- No analytics/tracking
- Debug/release APKs signed with debug key (CI only)
- Shizuku permission requested at runtime

## [2.2.0] - 2026-11-25
- Initial release with basic FastFlags management
- Root + Shizuku support
- 5 built-in presets
- Export/Import functionality
- Basic Material 3 UI

## [1.0.0] - 2026-10-15
- Initial concept and prototype