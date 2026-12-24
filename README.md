<div align="center">

# 📺 SmartTube TV — Mobile View Edition

**Ad-free YouTube experience for Android Mobile & TV devices with real-time ad-blocking stats, hardware-accelerated playback, and bilingual English / বাংলা UI.**

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-blue?style=flat-square)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-blue?style=flat-square)
![Branch](https://img.shields.io/badge/Branch-only--mobile--view-orange?style=flat-square)

</div>

---

## ✨ Overview

**SmartTube TV** is a modern Android YouTube client built with **Kotlin** and **Jetpack Compose** featuring a built-in dual-layer ad blocker (network request filtering + visual DOM cleanup).

> **বাংলা সংক্ষিপ্তসার:** SmartTube TV হলো YouTube-এর সব প্রয়োজনীয় ফিচার এবং বিল্ট-ইন অ্যাড ব্লকিং সহ অ্যান্ড্রয়েড মোবাইল ও অ্যান্ড্রয়েড টিভির জন্য তৈরি একটি আধুনিক ভিডিও প্লেয়ার। এই **`only-mobile-view`** ব্রাঞ্চটি বিশেষভাবে মোবাইল-অনলি ভিউ, হার্ডওয়্যার অ্যাক্সিলারেশন এবং উন্নত অ্যাড-ক্লিনআপের জন্য অপ্টিমাইজ করা হয়েছে।

---

## 🌿 Branch Strategy (Versions)

This repository maintains **two separate branches** for version control:

| Branch | Edition | Key Focus |
| :--- | :--- | :--- |
| [`main`](https://github.com/rahatislamayon/smarttube-tv/tree/main) | **Full TV & Desktop/Mobile Edition** | TV Leanback layout, Desktop/Mobile User-Agent toggle, Cinema Fullscreen mode, widened sidebar, D-Pad remote control guide, and real-time ad-blocking stats. |
| **`only-mobile-view`** *(current)* | **Mobile-Only Edition** | Streamlined mobile-only experience with `android:hardwareAccelerated="true"`, enhanced visual ad removal & parent-container collapsing, annoyance popup cleanup, and rendering fixes. |

---

## 🚀 Key Features (`only-mobile-view`)

- **Dual-Layer Ad Blocker**
  - **Network-Level Blocking:** Intercepts known ad & tracking domains (`doubleclick.net`, `googleadservices.com`, `googlesyndication.com`, `moatads.com`, `adservice.google.com`, midroll info requests, etc.).
  - **Visual Ad & Popup Cleanup:** Automatically skips video ads, removes promoted/banner/overlay ad slots, collapses parent ad containers (`ytm-rich-item-renderer`, `ytm-item-section-renderer`), and clears annoyance dialogs (upsells, mealbars, consent popups).
  - **Real-Time Protection Stats:** Live counters for blocked network requests and removed visual elements.
- **Hardware-Accelerated Rendering** — Enabled at the application manifest level (`android:hardwareAccelerated="true"`) for smoother video playback and scrolling.
- **Bilingual Interface (English & বাংলা)** — Toggle seamlessly between English and Bangla directly from Settings.
- **OLED Dark & Light Themes** — Switch between high-contrast OLED Dark mode and Day Light mode.
- **Persistent Preferences** — Remembers user settings via `SharedPreferences`.
- **Android TV & Mobile Ready** — Declares both `LAUNCHER` and `LEANBACK_LAUNCHER` intent filters with optional touchscreen support.

---

## 🛠️ Tech Stack

| Category | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Playback Engine** | Android `WebView` with JS Bridge (`AdBlockerInterface`) |
| **Networking & Data** | OkHttp, Retrofit, Moshi, Room, Coroutines |
| **Build System** | Gradle (Kotlin DSL) + Version Catalog (`libs.versions.toml`) |
| **Testing** | JUnit 4, Robolectric, Roborazzi Screenshot Testing, Espresso |
| **SDK Range** | `minSdk 24` — `targetSdk 36` |

---

## 📁 Project Structure

```text
smarttube-tv/
├── app/
│   ├── build.gradle.kts              # App module configuration & dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml   # Permissions, TV Leanback & hardware accel
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt   # Core UI, WebView, AdBlocker & i18n
│       │   │   └── ui/theme/         # Material 3 Color, Theme & Typography
│       │   └── res/                  # Icons, drawables, strings, themes
│       ├── test/                     # Unit & Roborazzi screenshot tests
│       └── androidTest/              # Instrumented UI tests
├── gradle/
│   ├── libs.versions.toml            # Dependency version catalog
│   └── wrapper/                      # Gradle wrapper files
├── .env.example                      # Environment variable template
├── build.gradle.kts                  # Root Gradle build script
├── settings.gradle.kts               # Gradle settings & repositories
├── CHANGELOG.md                      # Version & branch change history
├── CONTRIBUTING.md                   # Branching & contribution workflow
└── README.md                         # Project documentation
```

---

## ⚙️ Setup & Build

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (latest stable)
- **JDK 11** or higher
- Android SDK **API 36** (with device/emulator running API 24+)

### 1. Clone the Repository

```bash
# Clone the default branch (main)
git clone https://github.com/rahatislamayon/smarttube-tv.git
cd smarttube-tv

# Switch to the Mobile-Only branch
git checkout only-mobile-view
```

### 2. Configure Environment (Optional)

Copy `.env.example` to `.env` if you need local build secrets configured by the Secrets Gradle Plugin:

```bash
cp .env.example .env
```

### 3. Build & Run

**Using Android Studio:**
1. Open the `smarttube-tv` folder in Android Studio.
2. Let Gradle sync all dependencies.
3. Select your emulator, Android phone, or Android TV device.
4. Click **Run ▶**.

**Using Gradle CLI:**

```bash
# Debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

# Windows PowerShell
.\gradlew.bat assembleDebug
```

---

## 🎮 Remote Control Guide (TV / D-Pad)

| Button | Action |
| :--- | :--- |
| **D-Pad / Arrows** | Navigate between sidebar menus, settings, and video items |
| **OK / Enter** | Select an item or start video playback |
| **Back** | Navigate back or minimize the active player |

---

## 🤝 Contributing

Contributions and improvements are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request so changes land on the right branch (`main` vs `only-mobile-view`).

---

## 📄 Disclaimer & Notes

- This project is developed for **educational and personal use**.
- **YouTube** is a trademark of Google LLC. This app is not affiliated with, endorsed by, or sponsored by YouTube or Google.
- Release signing reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` from environment variables (never commit keystore files or `.env`).
