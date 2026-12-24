# Contributing to SmartTube TV

Thank you for your interest in contributing to **SmartTube TV**!

## Branching Workflow

Because this repository maintains two editions side by side, please target the correct branch for your pull request:

| Branch | Purpose |
| :--- | :--- |
| `main` | Full TV & Desktop/Mobile edition (sidebar, Cinema Fullscreen, Desktop User-Agent toggle, D-Pad guide). |
| `only-mobile-view` | Mobile-Only edition (hardware acceleration, mobile layout fixes, enhanced visual ad cleanup). |

### Recommended Steps

1. Fork the repository and clone it locally.
2. Check out the branch you want to improve:
   ```bash
   git checkout main
   # or
   git checkout only-mobile-view
   ```
3. Create a feature or fix branch:
   ```bash
   git checkout -b feat/your-feature-name
   ```
4. Make your changes and verify the project builds cleanly:
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```
5. Commit using a clear, concise message:
   ```bash
   git commit -m "feat: describe your change"
   ```
6. Push your branch and open a Pull Request against the matching base branch.

## Coding & Security Guidelines

- Follow existing Kotlin & Jetpack Compose conventions in `MainActivity.kt` and `ui/theme/`.
- Keep bilingual strings (`Trans` class) updated in **both English and Bangla** when modifying UI text.
- Never commit `.env`, `local.properties`, `*.jks`, `debug.keystore`, or API keys.
