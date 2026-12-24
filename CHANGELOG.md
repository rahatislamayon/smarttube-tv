# Changelog

All notable changes to **SmartTube TV** are documented in this file.

## Branches

This repository tracks two parallel editions:
- **`main`** — Full Android TV & Desktop/Mobile edition
- **`only-mobile-view`** — Streamlined Mobile-Only edition with rendering fixes and enhanced ad cleanup

---

## [`only-mobile-view`]

### Added
- Enabled `android:hardwareAccelerated="true"` in `AndroidManifest.xml` for smoother rendering and video playback.
- Added `SharedPreferences` support for persisting user preferences.
- Added parent-container collapsing for removed visual ad slots (`ytm-rich-item-renderer`, `ytm-item-section-renderer`) to eliminate empty ad gaps.
- Added expanded annoyance popup cleanup (mealbars, upsell dialogs, interstitials, consent popups).
- Added professional GitHub documentation (`README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`).

### Changed
- Removed Desktop User-Agent toggle and Cinema Fullscreen controls to focus cleanly on the mobile-only experience.
- Improved visual ad-skipping interval logic and DOM selector coverage.

### Reference Commit
- `b09327d` — *Implement mobile-only view with ad-blocking and rendering fixes*

---

## [`main`]

### Added
- Widened sidebar navigation layout with clear settings labels.
- Real-time ad-blocking statistics panel (network requests blocked & visual elements cleaned).
- Desktop/Mobile User-Agent toggle and Cinema Fullscreen mode.
- Bilingual UI support (English & বাংলা).
- D-Pad Remote Control Guide dialog for Android TV navigation.
- OLED Dark & Day Light theme switcher.

### Reference Commit
- `57b7558` — *Enhance UI: Widen sidebar, add settings labels, and real-time ad-blocking stats*
