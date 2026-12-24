<div align="center">

# 📺 SmartTube TV

**Ad-free YouTube experience for Android TV & Mobile with real-time ad-blocking stats, Desktop/Mobile view switching, Cinema Fullscreen mode, and bilingual English / বাংলা UI.**

![Platform](https://img.shields.io/badge/Platform-Android%20%26%20Android%20TV-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-blue?style=flat-square)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-blue?style=flat-square)
![Branch](https://img.shields.io/badge/Branch-main-brightgreen?style=flat-square)

</div>

---

## ✨ Overview

**SmartTube TV** is a modern Android YouTube client designed for both **Google / Android TV** and **Android smartphones**. Built with **Kotlin** and **Jetpack Compose**, it combines TV-friendly D-Pad navigation with a built-in dual-layer ad blocker and real-time protection statistics.

> **বাংলা সংক্ষিপ্তসার:** SmartTube TV হলো YouTube-এর সব ফিচার এবং বিল্ট-ইন অ্যাড ব্লকিং সহ গুগল ও অ্যান্ড্রয়েড টিভি এবং অ্যান্ড্রয়েড মোবাইলের জন্য একটি আধুনিক ইউটিউব প্লেয়ার। এই **`main`** ব্রাঞ্চে টিভি ভিউ, ডেস্কটপ/মোবাইল ভিউ সুইচ, সিনেমা ফুলস্ক্রিন এবং রিয়েল-টাইম অ্যাড-ব্লকিং স্ট্যাটস রয়েছে। শুধুমাত্র মোবাইল ভিউয়ের জন্য **`only-mobile-view`** ব্রাঞ্চটি দেখুন।

---

## 🌿 Branch Strategy (Versions)

This repository maintains **two separate branches** for version control:

| Branch | Edition | Key Focus |
| :--- | :--- | :--- |
| **`main`** *(current)* | **Full TV & Desktop/Mobile Edition** | TV Leanback layout, Desktop/Mobile User-Agent toggle, Cinema Fullscreen mode, widened sidebar with settings labels, D-Pad remote control guide, and real-time ad-blocking stats. |
| [`only-mobile-view`](https://github.com/rahatislamayon/smarttube-tv/tree/only-mobile-view) | **Mobile-Only Edition** | Streamlined mobile-only experience with `android:hardwareAccelerated="true"`, enhanced visual ad removal & parent-container collapsing, annoyance popup cleanup, and rendering fixes. |

## 🚀 Key Features (`main`)

- **TV & Mobile Unified Experience**
  - **Leanback TV Support:** Declares `LEANBACK_LAUNCHER` and optional touchscreen support for seamless Google TV / Android TV installation.
  - **Widened Navigation Sidebar:** Clear navigation links (Home, Music) and labeled settings controls optimized for large screens and remotes.
  - **Desktop / Mobile Agent Toggle:** Switch between PC/Desktop layout and compact Mobile view anytime.
  - **Cinema Fullscreen Mode:** Expand playback into an immersive distraction-free screen.
- **Dual-Layer Ad Blocker**
  - **Network-Level Blocking:** Intercepts known ad & tracking domains (`doubleclick.net`, `googleadservices.com`, `googlesyndication.com`, `moatads.com`, `adservice.google.com`, midroll info requests, etc.).
  - **Visual Ad & Popup Cleanup:** Automatically skips video ads and removes promoted/banner/overlay ad slots and YouTube Premium upsell popups.
  - **Real-Time Protection Stats:** Live counters for blocked network requests and removed visual elements.
- **Bilingual Interface (English & বাংলা)** — Switch effortlessly between English and Bangla directly from Settings.
- **OLED Dark & Light Themes** — Toggle between high-contrast OLED Dark mode and Day Light mode.
- **Built-In D-Pad Remote Control Guide** — On-screen guide explaining remote shortcuts.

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
│       │   ├── AndroidManifest.xml   # Permissions & TV Leanback config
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
# Clone the default branch (main — TV & Desktop/Mobile)
git clone https://github.com/rahatislamayon/smarttube-tv.git
cd smarttube-tv

# Or switch to the Mobile-Only branch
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
3. Select your emulator, Android TV, or Android mobile device.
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
| **Desktop View Toggle** | Switch between Desktop/PC layout and Mobile layout |

---

## 🤝 Contributing

Contributions and improvements are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request so changes land on the right branch (`main` vs `only-mobile-view`).

---

## 📄 Disclaimer & Notes

- This project is developed for **educational and personal use**.
- **YouTube** is a trademark of Google LLC. This app is not affiliated with, endorsed by, or sponsored by YouTube or Google.
- Release signing reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` from environment variables (never commit keystore files or `.env`).
