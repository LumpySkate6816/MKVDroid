# MKVDroid

An open-source Material 3 Android Matroska utility built with Kotlin, Jetpack Compose, and FFmpegKit — inspired by the desktop MKVToolNix workflow.

**Repository:** https://github.com/LumpySkate6816/MKVDroid

## Features

- **Muxer (`MKV` / `MKA` / `WebM`)**
  - Lossless stream copying (`-c copy`) into your device's `Downloads` folder
  - Inspect multiple input files with color-coded source cards
  - Bounded long-press drag-to-reorder for source files and individual tracks
  - **Append / Join Parts Mode** to concatenate clips while keeping audio synced
  - Edit track titles, ISO 639-2 language codes, audio/subtitle delay (ms), stretch factor, and video aspect ratio / rotation
  - Full disposition flags: `Default`, `Forced`, `SDH`, `Visual Impaired`, `Commentary`, and `Original`
  - Extract individual audio or subtitle streams
  - Embed attachments (`.ttf`/`.otf` fonts, cover art)
  - Lossless timestamp trimming and splitting by duration or timestamps
- **Chapters & Global Tags**
  - Import and export chapters in **Matroska XML**, **OGM**, and **FFMETADATA1** formats
  - Add custom chapters, edit timestamps, or auto-generate equal chapters
  - Edit global Matroska metadata tags and container title
- **Jobs & History**
  - Queue and run **Batch Episode** jobs with custom language/subtitle rules
  - Live progress bar, percentage, elapsed time, and ETA
  - Saved history of completed and failed jobs
  - Optional Android progress and completion notifications (tap to jump to **Jobs & History**)
- **Tools**
  - **Matroska Header Editor** for updating track headers, titles, languages, and flags
  - **Media Info** inspector powered by FFprobe
- **Customization**
  - Theme modes: `System`, `Dark`, `Light`, and pure black **`AMOLED`**
  - 5 accent color swatches: `Cyan`, `Emerald`, `Violet`, `Amber`, and `Coral`
  - Configurable default output suffix and chapter preservation

## Installation

Download the latest release from the [Releases](https://github.com/LumpySkate6816/MKVDroid/releases) page:

- **`app-arm64-v8a-release.apk`** — Modern 64-bit Android phones *(recommended)*
- **`app-armeabi-v7a-release.apk`** — Older 32-bit Android devices
- **`app-universal-release.apk`** — All-in-one fallback APK

**Requirements:** Android 7.0 (API 24) or higher. On Android 13+, allow the notification permission to see live progress bars and completion alerts.

## Building from Source

1. Clone this repository and open it in **Android Studio**.
2. Core Kotlin source files live in `app/src/main/java/com/example/mkvdroid/`:
   - `MainActivity.kt`
   - `WorkspaceScreens.kt`
   - `MkvEngine.kt`
3. Make sure `app/src/main/AndroidManifest.xml` includes:
   ```xml
   <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

## Legal, Licenses & Third-Party Credits

- **Application Source Code:** Licensed under the **MIT License**. You are free to use, modify, and distribute this code with attribution.
- **FFmpegKit (`ffmpeg-kit-16kb`):** Media inspection and processing are powered by FFmpeg / FFmpegKit under the **GNU Lesser General Public License (LGPL v3.0)**.
- **Inspired by MKVToolNix:** The UI layout and workflow concepts are inspired by [MKVToolNix](https://mkvtoolnix.download/) by Moritz Bunkus. No GPL source code from MKVToolNix is included in this repository.
- **Trademark Notice:** "MKVToolNix" is the name of Moritz Bunkus's desktop software suite. "Android" is a trademark of Google LLC.