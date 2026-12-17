# MKVDroid

A clean, modern Material 3 Android utility for inspecting, multiplexing, trimming, splitting, and joining Matroska (`.mkv`) media files—inspired by the desktop **MKVToolNix** workflow.

> **Disclaimer:** MKVDroid is an independent, community-built Android project and is **not** affiliated with, endorsed by, or an official release of Moritz Bunkus or the official MKVToolNix project.

---

## Features

### 1. Multi-Source Multiplexer (`Input` Tab)
- **Multiple Input Files:** Combine video, audio (`.mka`, `.aac`, `.ac3`, `.dts`, `.flac`, `.opus`), and subtitle (`.srt`, `.ass`, `.sup`, `.vtt`) tracks from multiple sources into a single `.mkv` file.
- **Color-Coded Tracks:** Each added source file receives a distinct color badge so you can easily tell which file every track belongs to.
- **Drag-to-Reorder:** Long-press and drag any source file or track card to change stream ordering.
- **Track Property & Sync Editor:** Tap any track to edit:
  - Track Name / Title
  - 3-letter ISO Language Code (`eng`, `hun`, `jpn`, etc.)
  - Audio / Subtitle Delay in milliseconds (`+` or `-` offset)
  - Video Display Aspect Ratio (`16:9`, `4:3`) and Rotation (`90`, `180`, `270`)
  - Track Flags: **Default**, **Forced**, **Hearing Impaired (SDH)**, **Commentary**, and **Original Language**
- **One-Tap Stream Extraction:** Extract individual audio or subtitle tracks directly to your device's `Downloads` folder.

### 2. Seamless Append Mode (`Join Parts`)
- Switch to **Append Mode** in the `Input` tab to join multiple video parts sequentially into a single continuous `.mkv` file with synchronized audio and clean seeking across clip transitions.

### 3. Chapter Editor (`Chapters` Tab)
- Automatically imports existing chapters from your primary source file.
- Add, delete, or edit chapter titles and `HH:MM:SS.mmm` start/end timestamps.
- **Auto-Generate Chapters:** Automatically divide a video's duration into an equal number of chapters with one tap.

### 4. Attachments & Global Tags (`Attach` & `Tags` Tabs)
- **Attachments:** Embed `.ttf` / `.otf` fonts (for styled `.ass` subtitles) or cover images with automatic MIME type detection.
- **Global Metadata Tags:** View, add, or remove Matroska container tags (`ARTIST`, `DIRECTOR`, `DATE_RELEASED`, `COMMENT`, etc.).

### 5. Trimming, Splitting & Media Inspector (`Output & Info` Tab)
- **Lossless Trimming:** Cut out segments by specifying `Start` and `End` timestamps (`HH:MM:SS`).
- **Timed Splitting:** Split long outputs into sequential `.mkv` parts by duration in seconds.
- **Media Info Inspector:** View detailed container formats, durations, resolutions, sample rates, and stream codecs.

---

## Installation

### Option A: Install Pre-Built APK (Recommended)
1. Go to the [**Releases**](../../releases) section of this repository.
2. Download the latest `MKVDroid.apk` file on your Android device (Android 8.0 / API 26 or newer).
3. Open the downloaded file and allow installation from your browser/file manager if prompted.

### Option B: Build from Source
1. Clone this repository:
   ```bash
   git clone https://github.com/LumpySkate6816/MKVDroid.git
   ```
2. Open the project in **Android Studio** (Ladybug or newer).
3. Let Gradle sync dependencies and click **Run** to deploy to an Android device or emulator.

---

## Legal, Licenses & Third-Party Credits

- **Application Source Code:** Licensed under the **MIT License**. You are free to use, modify, and distribute this code with attribution.
- **FFmpegKit (`ffmpeg-kit-16kb`):** Media inspection and processing are powered by FFmpeg / FFmpegKit under the **GNU Lesser General Public License (LGPL v3.0)**.
- **Inspired by MKVToolNix:** The UI layout and workflow concepts are inspired by [MKVToolNix](https://mkvtoolnix.download/) by Moritz Bunkus. No GPL source code from MKVToolNix is included in this repository.
- **Trademark Notice:** "MKVToolNix" is the name of Moritz Bunkus's desktop software suite. "Android" is a trademark of Google LLC.
