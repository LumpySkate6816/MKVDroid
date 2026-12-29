# MKVDroid

A fast, modern, on-device **Matroska (`.mkv`, `.mka`, `.webm`) muxer, header editor, and media inspector** for Android built with Jetpack Compose, Material 3, and FFmpegKit.

> **Current Version:** `v1.2.2`
> **Package:** `com.lumpyskate.mkvdroid`

---

## Screenshots

| Muxer Workspace | Adaptive Landscape Mode |
| :---: | :---: |
| ![Muxer Workspace](media/muxer.png) | ![Adaptive Landscape Mode](media/landscape.png) |

| Container & Stream Inspector | Jobs Queue & Activity Log |
| :---: | :---: |
| ![Container & Stream Inspector](media/inspector.png) | ![Jobs Queue & Activity Log](media/jobs.png) |

---

## Features

### Muxer Workspace
- **Multi-Source Inspection:** Load videos, external audio dubs, and subtitle files (`.mkv`, `.mp4`, `.ac3`, `.dts`, `.aac`, `.srt`, `.ass`, etc.) with automatic stream, bitrate, duration, file size, chapter, and tag probing.
- **Join Parts (Append) Mode:** Concatenate multiple compatible parts into a single `.mkv` output saved straight to `Downloads`.
- **Search & Filter Tracks:** Filter by track type (`All`, `Video`, `Audio`, `Subtitle`) and search instantly by title, codec, language, or source filename.
- **Drag-to-Reorder & Swipe Gestures:** Long-press to reorder tracks/sources with tactile haptic ticks; swipe a track **right** to extract it or **left** to remove it.
- **Track Editing:** Adjust title, ISO language code (with quick ISO preset chips), delay (ms), stretch factor, aspect ratio, rotation, and flags (`Default`, `Forced`, `SDH`, `AD`, `Commentary`, `Original`).
- **Attachments Manager:** Bundle fonts, cover art, and other attachments with automatic MIME detection and file sizes.
- **Batch Rule Dialog & Reusable Templates:** Save custom presets (kept track types, preferred languages, default container, filename suffix) and apply them across loaded tracks with instant Undo support.
- **Undo Snackbar:** Quickly restore accidentally removed tracks, sources, attachments, chapters, tags, or reverted templates.
- **Output Size Estimate & Export Sheet:** Preview estimated output size, choose container (`MKV`, `MKA`, `WebM`), configure trimming/splitting, and choose whether to keep chapters, attachments, or tags.

### Categorized Container & Stream Inspector (`Tools > Media Info`)
- **Structured & Raw Modes:** View media in clean categorized Material 3 cards by default, or switch to the classic monospace FFprobe **Raw** summary with a one-tap **Copy** button.
- **Workspace KPI Bar:** Totals for files, streams (Video / Audio / Subs counts), total size, chapters, tags, and attachments.
- **Filtering & Sorting:** Filter by `All`, `Video`, `Audio`, `Subs`, or `Meta`, and sort streams by `Stream #`, `Type`, `Language`, or `Bitrate`.
- **Collapsible Per-Source Cards:** View a 2-column **Container** metadata grid (`Format`, `Duration`, `File Size`, `Overall Bitrate`, and `Segment Title`) followed by color-coded stream cards showing codec, language, bitrate, technical specs, and flags.
- **Metadata & Extras:** Dedicated sorted lists for chapters (with timestamps), global tags, and attachments (with MIME types and sizes).

### Matroska Header Editor (`Tools > Headers`)
- Load any file directly or pull the first source from your Muxer workspace.
- Edit Segment Title, output filename, track names, ISO languages, aspect ratio, rotation, and flags while keeping streams, chapters, and attachments intact.

### Chapters & Global Tags
- Add, edit, reorder, auto-generate, import, and export chapters (with XML export support).
- Manage global container tags with full Undo support.

### Job Queue, History & Notifications
- **Live Progress & Cancel:** Async cancelable FFmpegKit sessions display live progress bars with elapsed time and ETA.
- **Quick Retry & Duplicate:** Retry cancelled/failed jobs or duplicate queued/completed job setups in a single tap.
- **Persistent Job History:** Keeps completed, cancelled, and failed jobs locally across app restarts.
- **Share Completed Outputs:** Share saved files directly from the completion snackbar or from Job History.
- **Android Progress & Completion Alerts:** Dedicated notification channels for active mux progress and completion/cancellation alerts (tap notification to jump straight to Jobs/History).

### Quick Inspect via Android Share Menu
- Share one or multiple video/audio/MKV files from another app directly into MKVDroid to inspect them immediately in the Muxer workspace.

### Personalization & Motion
- **Themes:** System, Dark, Light, and **AMOLED** true black.
- **Accent Palettes:** Cyan, Emerald, Violet, Amber, and Coral.
- **Adaptive & Predictive UI:** Responsive portrait `NavigationBar` and landscape `NavigationRail` + two-column workspaces that preserve state across rotation, plus smooth Material 3 motion, haptics, and Android predictive back navigation.

---

## Requirements & Tech Stack

- **Android:** `minSdk = 24` (Android 7.0+) / `compileSdk = 37`
- **Language / UI:** Kotlin, Jetpack Compose, Material 3 (self-contained vector icons—no `material-icons-extended` dependency required)
- **Java Target:** Java 11
- **Media Engine:** [`com.moizhassan.ffmpeg:ffmpeg-kit-16kb:6.1.1`](https://github.com/moizhassan/ffmpeg-kit-16kb) (16KB page-size compatible)
- **Storage:** Scoped Storage / `MediaStore` (`Downloads` folder) + `SharedPreferences` JSON persistence for history, preferences, and templates.

---

## Project Setup

### 1. Source Files
Place the four self-contained Kotlin files in your Android app module:

| File | Target Path |
| --- | --- |
| `AppStrings.kt` | `mkvdroid` |
| `MkvEngine.kt` | `mkvdroid` |
| `WorkspaceScreens.kt` | `mkvdroid` |
| `MainActivity.kt` | `mkvdroid` |

### 2. Gradle Dependency (`app/build.gradle.kts`)
```kotlin
dependencies {
    implementation("com.moizhassan.ffmpeg:ffmpeg-kit-16kb:6.1.1")
}
```

> **Release Builds:** Keep `optimization { enable = false }` (or equivalent ProGuard keep rules for FFmpegKit) so FFmpegKit native reflection continues working in release APKs.

### 3. Optional: Smaller APKs with ABI Splits
Because FFmpegKit bundles native binaries per CPU architecture, enabling ABI splits drastically reduces download size per device:

```kotlin
android {
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = false
        }
    }
}
```

### 4. `AndroidManifest.xml` Configuration
Add notification permission above `<application>` (required on Android 13+) and enable predictive back animations on `<application>` (Android 14+):

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<application
    ...
    android:enableOnBackInvokedCallback="true">
```

To let other apps share files straight into MKVDroid, add this `<intent-filter>` inside `<activity android:name=".MainActivity">`:

```xml
<intent-filter>
    <action android:name="android.intent.action.SEND" />
    <action android:name="android.intent.action.SEND_MULTIPLE" />
    <category android:name="android.intent.category.DEFAULT" />
    <data android:mimeType="video/*" />
    <data android:mimeType="audio/*" />
    <data android:mimeType="application/x-matroska" />
</intent-filter>
```

---

## Usage Quick Start

1. **Add Media:** Tap **Add** in **Muxer** (or share files directly from your file manager to MKVDroid).
2. **Inspect Details:** Open **Tools > Media Info** to browse categorized container stats, sorted streams, bitrates, chapters, tags, and attachments—or toggle **Raw** to copy the FFprobe summary.
3. **Organize Streams:** Search, filter, swipe right to extract, swipe left to remove, long-press to reorder, or apply a saved **Template**.
4. **Export & Share:** Tap the **Play / Export** button to review the estimated output size, pick your container (`MKV`, `MKA`, or `WebM`), and run the job. Track progress, cancel if needed, and share the finished file when done.

---

## Changelog Highlights

- **v1.2.2**
  - **Rotation State Persistence:** Moved workspace files, tracks, dialogs, logs, and active jobs into `MkvWorkspaceViewModel` so rotating the screen no longer resets your session
  - **Adaptive Landscape Layout:** Added a left `NavigationRail` and responsive two-column workspaces across all 5 tabs on landscape and wide screens
  - **Android Predictive Back Navigation:** Starts on **Muxer** by default; swiping back from any secondary tab triggers a smooth predictive shrink/slide back to **Muxer**, and pressing back on **Muxer** exits cleanly
  - **Quality-of-Life Tools:** Clickable **Activity Log** bottom sheet (with **Copy** and **Clear**), Muxer summary strip (active tracks, duration, bitrate, total size), quick ISO language preset chips (`pol`, `ron`, etc.), **Duplicate** job setup in Queue & History, and confirmation dialogs before destructive Clear actions
  - Updated all 7 languages (`HU`, `EN`, `DE`, `ES`, `FR`, `PL`, `RO`) with the new v1.2.2 strings
- **v1.2.1**
  - Multi-language localization with **automatic system language detection** and instant live switching in **Settings > Language**
  - **7 supported languages:** Magyar (complete primary translation), English, Deutsch, Español, Français, Polski, and Română
  - Translated all screens, dialogs, bottom sheets, Container & Stream Inspector, status messages, Undo/Share snackbars, and job completion notifications
  - Added `AppStrings.kt` and updated package name to `com.lumpyskate.mkvdroid`
- **v1.2.0**
  - Categorized, filterable, sortable **Container & Stream Inspector** with Raw copy mode
  - Reusable **Track Rule Templates** with Undo support
  - **Android Share menu** quick-inspect (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`)
  - Async **cancelable** FFmpegKit jobs, **Retry**, live **output size estimate**, and direct **Share** button
  - **Undo** snackbars, track **search & type filters**, **swipe** extract/remove gestures, **haptics**, and smooth **Material 3 motion**
- **v1.1.0**
  - Job queue notifications with ETA progress bar, completion alerts, and history persistence

---

## Repository

https://github.com/LumpySkate6816/MKVDroid