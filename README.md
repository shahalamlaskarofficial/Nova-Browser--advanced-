<div align="center">

<img src="app/src/main/res/drawable/ping.png" alt="NOVA Browser Logo" width="120" height="120" />

# NOVA Browser

### Ultra-Fast, Low-RAM, Privacy-First Android Browser — Liquid Glass Edition

<p>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases/latest">
    <img src="https://img.shields.io/github/v/release/shahalamlaskarofficial/Nova-Browser--advanced-?style=for-the-badge&logo=github&color=00D2FF&labelColor=0A1429" alt="Latest Release" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/actions/workflows/build-apk.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/shahalamlaskarofficial/Nova-Browser--advanced-/build-apk.yml?style=for-the-badge&logo=githubactions&label=APK%20Build&labelColor=0A1429" alt="APK Build Status" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases">
    <img src="https://img.shields.io/github/downloads/shahalamlaskarofficial/Nova-Browser--advanced-/total?style=for-the-badge&logo=android&color=00F5A0&labelColor=0A1429" alt="Total Downloads" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/stargazers">
    <img src="https://img.shields.io/github/stars/shahalamlaskarofficial/Nova-Browser--advanced-?style=for-the-badge&logo=starship&color=FFD000&labelColor=0A1429" alt="GitHub Stars" />
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024--34)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Gradle-8.7-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle 8.7" />
  <img src="https://img.shields.io/badge/Shield%20Rules-175%2C000%2B-00D2FF?style=flat-square&logo=adguard&logoColor=white" alt="175k+ Shield Rules" />
  <img src="https://img.shields.io/badge/Index%20RAM-~1.4%20MB-00F5A0?style=flat-square" alt="~1.4 MB RAM" />
  <img src="https://img.shields.io/badge/Downloader-4x%20Parallel%20128KB-7B2FF7?style=flat-square" alt="4x Parallel Downloader" />
</p>

<p>
  <a href="#-key-features">Features</a> &bull;
  <a href="#-turbo-performance-architecture">Performance</a> &bull;
  <a href="#-download--install">Download APK</a> &bull;
  <a href="#-project-structure">Project Structure</a> &bull;
  <a href="#-developer--updates">Developer</a>
</p>

</div>

---

## Overview

**NOVA Browser v4.7** is a lightweight, high-speed Android web browser engineered for aggressive ad and tracker blocking, persistent multi-segment downloads, disposable email generation, and minimal memory usage. Built around a **Liquid Glass interface** with custom native vector iconography and a **binary-cached 64-bit hash filter engine**, NOVA opens instantly and keeps browsing smooth even on modest hardware.

---

## Key Features

### Liquid Glass UI & Drawn Vector Icons
* **Adaptive Floating Glass Bars:** Translucent rounded top and bottom bars sit at `54dp` on the Home screen, smoothly animate down to `46dp` inside websites, and auto-hide while scrolling for full-screen immersion.
* **Custom Vector Icon Engine:** Every toolbar button, dock icon, and modal control is rendered natively using pre-compiled anti-aliased `Canvas` vector paths (`VectorIconDrawable`) with zero emoji clutter, paired with crisp inline SVG brand logos on the homepage.
* **6 Vibrant Neon-Glass Palettes:** Switch between **Electric Sapphire**, **AMOLED Neon (Pure Black)**, **Neon Cyberpunk**, **Solar Sunset**, **Cyber Emerald**, and **Crystal Frost**.
* **Custom Gallery Wallpapers:** Pick any image from your phone gallery to sit behind the frosted Liquid Glass start page (memory-cached for instant home loads).

### NOVA Shield v5 (Ad, Tracker & Media Protection)
* **175,000+ Domain Blocklist:** Syncs and compiles four major open-source filter lists (*StevenBlack Hosts*, *HaGeZi Multi-Light*, *AdAway*, and *Peter Lowe's AdServers*).
* **YouTube & Spotify Ad Filtering:** Strips `adPlacements` and `playerAds` from YouTube player JSON responses, auto-skips video ads, blocks Spotify web ad/telemetry endpoints, and supports DRM media playback in Desktop Mode.
* **Debounced Interstitial & Pop-Up Killer:** Lightweight incremental `MutationObserver` strips full-screen ad overlays, pop-unders, and scroll locks without causing layout lag.
* **Verifiable Telemetry Dashboard:** Displays real counters for **This Page**, **Session**, **Total Blocked**, **Active Filter Rules**, per-site **Trust / Allowlist**, and one-tap list refreshes.

### NOVA 4x Turbo Download Manager
* **4-Chunk Parallel 128 KB Streaming:** Probes server `Accept-Ranges` support via `HEAD` and splits eligible files into 4 concurrent byte-range threads for faster downloads.
* **Persistent Foreground Service (`DownloadService`):** Uses a live notification bar and `PARTIAL_WAKE_LOCK` so downloads never pause or stop when pressing Back or switching apps.
* **Full Image, Blob & Data URL Support:** Captures in-memory `blob:` images via JS `FileReader`, decodes `data:` URLs natively, supports **long-press image downloading** on any webpage, and forwards browser cookies/referers.
* **Public Storage Export:** Automatically writes completed files via `MediaStore.Downloads` straight into **`Downloads/NOVA Browser/`**, making them instantly visible in your system file manager and built-in category browser.

### Built-In 4-Engine Temp Mail
* **Automatic Multi-Provider Failover:** Generates a unique disposable address for every user across **TempMail.lol v2 → Mail.tm → Mail.gw → Guerrilla Mail**.
* **Live Inbox & Auto OTP Copy:** Refresh your inbox inside the browser, detect 4–8 digit verification codes automatically, and copy them in a single tap.

### 4-Mode Login & Paywall Bypass
1. **Persistent Overlay, Blur & Scroll Unlock:** Injects CSS + a debounced `MutationObserver` to strip login modals, remove blur filters, and restore scrolling.
2. **Google Referer Reload:** Clears session cookies and reloads metered pages with `Referer: https://www.google.com/`.
3. **No-JavaScript Mode:** Temporarily disables JavaScript for the current tab to defeat client-side signup walls.
4. **Clean Reader Extractor:** Extracts article headings and paragraphs into a distraction-free reading layout.

---

## Turbo Performance Architecture

| Subsystem | Engineering Approach | Real-World Impact |
| :--- | :--- | :--- |
| **Blocklist Startup** | Pre-sorted `long[]` saved as raw binary (`nova_shield_v7.bin`) loaded via `FileChannel` + `ByteBuffer` | Loads 175,000+ domains in **~4 ms** with zero `String` allocations |
| **Memory Footprint** | Primitive 64-bit FNV-1a hash array instead of `HashSet<String>` | **~1.4 MB** total index RAM (vs. 20–30 MB for string maps) |
| **Request Filtering** | Lock-free `ConcurrentHashMap` verdict cache (2,048 hosts) + zero-allocation `fnv1a64Range()` + shared `ABORT_STREAM` | Near-instant `shouldInterceptRequest` decisions on repeat hosts |
| **Scroll & Rendering** | Cached `isOnHomePage` scroll state, `setOffscreenPreRaster(true)`, and pre-compiled `Path` vector icons | Eliminates WebView IPC stutter and frame drops while scrolling |
| **Background & Battery** | `WebView.RENDERER_PRIORITY_WAIVED` on inactive tabs + `pauseTimers()` when minimized + pooled `ExecutorService` | Keeps background CPU and battery drain near zero |

---

## Download & Install

Every commit to `main` automatically builds and publishes a signed APK through GitHub Actions using a **persistent signing keystore** and **auto-incrementing `versionCode`** for seamless in-place updates.

<div align="center">
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases/latest">
    <img src="https://img.shields.io/badge/Download%20Latest%20APK-NOVA%20Browser-0072FF?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
  </a>
</div>

1. Tap the **Download Latest APK** button above (or open **[Releases](../../releases)**).
2. Under **Assets**, download the latest **`NOVA-Browser-*.apk`**.
3. Open the downloaded `.apk` and tap **Install** or **Update** *(if Android Play Protect prompts for an unrecognized developer build, tap **More details → Install anyway**)*.

---

## Project Structure

```text
Nova-Browser--advanced-/
├── .github/workflows/
│   └── build-apk.yml                # CI/CD APK build, persistent keystore cache & Releases
├── app/
│   ├── build.gradle                 # Android SDK 34 config & auto-incrementing versionCode
│   └── src/main/
│       ├── AndroidManifest.xml      # App icon, permissions & Foreground DownloadService
│       ├── res/
│       │   ├── drawable/
│       │   │   ├── ping.png         # Custom NOVA Browser launcher icon
│       │   │   └── ic_nova_bg.xml   # Drawable resource background
│       │   └── layout/
│       │       └── activity_main.xml # Adaptive Liquid Glass top bar, find bar & bottom dock
│       └── java/com/nova/browser/
│           ├── MainActivity.java    # Browser core, VectorIconDrawable, Shield v5, Temp Mail & UI
│           └── DownloadService.java # 4x Parallel Foreground Download Engine & MediaStore Export
├── build.gradle                     # Root Gradle plugin configuration
├── gradle.properties                # AndroidX & JVM build flags
└── settings.gradle                  # Google Maven mirror & repository setup
```

---

## Developer & Updates

NOVA Browser is actively maintained with regular updates delivering faster startup optimizations, updated filter lists, UI refinements, and download stability improvements.

<p>
  <a href="https://github.com/shahalamlaskarofficial">
    <img src="https://img.shields.io/badge/GitHub-@shahalamlaskarofficial-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Profile" />
  </a>
  <a href="mailto:shahalamlaskar.official@gmail.com">
    <img src="https://img.shields.io/badge/Email-Shah%20Alam%20Laskar-0072FF?style=for-the-badge&logo=gmail&logoColor=white" alt="Email Developer" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases">
    <img src="https://img.shields.io/badge/Updates-Regular%20Releases-00B09B?style=for-the-badge&logo=dependabot&logoColor=white" alt="Regular Releases" />
  </a>
</p>

* **Developer:** Shah Alam Laskar
* **Contact:** [shahalamlaskar.official@gmail.com](mailto:shahalamlaskar.official@gmail.com)
