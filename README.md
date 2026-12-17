# Wave (Native Android)

Offline-first, TalkBack-accessible native Android app built with **Kotlin + Jetpack Compose + Material 3** — **zero WebView**.

## Dataset
- **253 flags** extracted directly from the latest `index.html`:
  - **195 Sovereign States** + **58 Territories**
  - Asia: 52, Europe: 54, Africa: 61, North America: 43, South America: 15, Oceania: 28
- **13 variant flags** (Official Government / State & Civil variants)
- **266 flat 2D vector SVG files** stored offline under `app/src/main/assets/flags/` and rendered natively onto Android Canvas via **Coil SVG** (`io.coil-kt:coil-svg`).

## Features
- **Home**: Quick stats overview (Mastered, Accuracy, Streak, Badges) and direct navigation.
- **Study Mode**: Search, Continent (collapsed A–Z by default) / Alphabetical sort, Type, Design Pattern, Color Palette, Symbol/Feature, Tricky Look-Alikes, Bookmarked filters.
- **Flag Detail**: Native vector SVG, metadata, Quick Overview, Full Geometric Description, Symbolism, Variant Flag section, Look-Alike Tip, `My Memory Tip`, Read Aloud TTS, Bookmark, Manual Mastered toggle, Quiz Record, Previous/Next navigation.
- **Quiz Mode**: All 7 quiz styles (`Multiple Choice`, `Reverse`, `Odd One Out`, `Endless Streak`, `Spot the Error (Lie Detector)`, `Flag Chain (Linked Traits)`, `Type Country Name`), all scopes (`Smart Review`, `Tricky`, `Missed`, `Unmastered`, `Bookmarked`, 6 continents, 6 flag families), 2-level hints, Concise/Expand prompts, Auto-Next on Correct, Show Visual Flag During Quiz toggle, Back confirmation dialog, Copy & native Canvas **Share Result PNG**, and **~4.7s synthesized heroic brass fanfare** on 100%.
- **Compare Two Flags**: Side-by-side native SVGs, 6 quick presets, shared traits, detailed descriptions, and Read Comparison TTS.
- **Stats & Achievements**: Overall metrics, continent mastery progress bars, 6 badges, and missed flags review list.
- **Settings & Backup**: System Dynamic Color / Dark / Light / High Contrast themes, Concise prompts, Audio chimes, Mobile Vibration Feedback toggle, Show Visual Flag During Quiz toggle, JSON export/import backup, and Reset Progress.

## Build the APK
### Option 1: GitHub Actions (No Android Studio needed)
1. Unzip `WaveAndroid.zip` and push its contents to a GitHub repository.
2. Open the **Actions** tab and run the included workflow (`.github/workflows/android.yml`).
3. Download the compiled `app-debug.apk` artifact and install it on your Pixel 9a.

### Option 2: Android Studio
1. Open the unzipped `WaveAndroid/` folder in Android Studio (Ladybug or newer).
2. Let Gradle sync (JDK 17, compileSdk 35, minSdk 26).
3. Run on device or choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
