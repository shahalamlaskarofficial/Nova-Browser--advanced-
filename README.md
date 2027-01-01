<div align="center">

<img src="app/src/main/res/drawable/ping.png" alt="NOVA Browser Logo" width="120" height="120" />

# NOVA Browser

### Ultra-Low RAM, Privacy-First Android Browser — v5.6 Apex Edition

<p>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases/latest">
    <img src="https://img.shields.io/github/v/release/shahalamlaskarofficial/Nova-Browser--advanced-?style=for-the-badge&logo=github&color=0A84FF&labelColor=0B0C0E" alt="Latest Release" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/actions/workflows/build-apk.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/shahalamlaskarofficial/Nova-Browser--advanced-/build-apk.yml?style=for-the-badge&logo=githubactions&label=APK%20Build&labelColor=0B0C0E" alt="APK Build Status" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases">
    <img src="https://img.shields.io/github/downloads/shahalamlaskarofficial/Nova-Browser--advanced-/total?style=for-the-badge&logo=android&color=34D399&labelColor=0B0C0E" alt="Total Downloads" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/stargazers">
    <img src="https://img.shields.io/github/stars/shahalamlaskarofficial/Nova-Browser--advanced-?style=for-the-badge&logo=starship&color=F59E0B&labelColor=0B0C0E" alt="GitHub Stars" />
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024--34)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Gradle-8.7-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle 8.7" />
  <img src="https://img.shields.io/badge/Hard%20RAM%20Cap-15%20MB%20Heap-34D399?style=flat-square" alt="15 MB Hard RAM Cap" />
  <img src="https://img.shields.io/badge/Shield%20v7-550%2C000%20Rules%20(Off--Heap)-0A84FF?style=flat-square&logo=adguard&logoColor=white" alt="550k Off-Heap Shield Rules" />
  <img src="https://img.shields.io/badge/Updates-Direct%20In--App%20OTA-A78BFA?style=flat-square" alt="Direct In-App OTA" />
</p>

<p>
  <a href="#overview">Overview</a> &bull;
  <a href="#key-features">Key Features</a> &bull;
  <a href="#performance--memory-architecture">Architecture</a> &bull;
  <a href="#download--install">Download APK</a> &bull;
  <a href="#project-structure">Project Structure</a> &bull;
  <a href="#developer--contact">Developer</a>
</p>

</div>

---

## Overview

**NOVA Browser v5.6 — Apex Edition** is a lightweight, high-speed, daily-driver Android web browser built around a **Minimal Studio Liquid Glass UI**, a **strict 15 MB JVM heap governor**, an **off-heap memory-mapped ad-blocking engine supporting up to 550,000 rules**, a **4x parallel foreground download manager**, **built-in multi-engine Temp Mail**, and **direct in-app OTA updates**.

Engineered to feel as responsive and effortless as Chrome and Safari while keeping memory usage minimal and zero developer tracking on-device.

---

## Key Features

### 1. Minimal Studio UI & Deep Customization Studio
* **Dual Start Page Themes:** Choose between **NOVA Studio** (default minimalist dashboard) and the optional **iOS Safari Start Page** featuring a time-of-day greeting, frosted squircle Favorites, a live Privacy Report card, and Quick Access pills.
* **Top or Bottom (Safari) Address Bar:** Switch between a classic top URL bar and a one-handed bottom Safari-style address bar right above the navigation dock.
* **6 Studio Color Palettes:** **Obsidian Matte** (default), **AMOLED Carbon (Pure Black)**, **Nordic Slate**, **Warm Titanium**, **Forest Matte**, and **Minimal Paper (Light)**.
* **6 Custom Accent Swatches:** Override highlights with **Auto**, **iOS Blue**, **Emerald**, **Amber**, **Rose**, or **Violet**.
* **Zero-Rebuild In-Place Controls:** Toggle Start Page sections (**Header**, **Stats**, **Favorites**, **Quick Bar**), choose **Sharp / Rounded / Pill** corner geometry, switch between **4-Column** and **5-Column** shortcut grids, toggle **Auto-Hide Bars on Scroll**, pin custom websites via **Manage Custom Favorites**, and apply gallery wallpapers with **Soft / Med / Deep** dim control.
* **Custom Vector Iconography & Adaptive Logo:** Every UI button is drawn natively via pre-compiled anti-aliased `Canvas` vector paths (`VectorIconDrawable`) with zero emoji clutter. Includes a precision Chrome × Safari-inspired Android Adaptive Icon (`@mipmap/ic_launcher_nova`) with Material You monochrome support.

### 2. Daily-Driver Chrome × Safari Gestures & Core Capabilities
* **Selectable Default Android Browser:** Registers `ACTION_VIEW` (`http`/`https`) intent filters with `singleTask` + `onNewIntent()` handling and a 1-tap **Set as Default Browser** shortcut in Settings so links from WhatsApp, Gmail, and Telegram open directly in NOVA.
* **Native Pull-to-Refresh:** Pull down at the top of any webpage to reveal a frosted **Pull to Refresh / Release to Refresh** pill with zero extra library overhead.
* **Horizontal Tab Swipe:** Swipe left or right directly across the address bar to cycle smoothly between open tabs.
* **Smart Address Bar:** Includes a 1-tap **Quick-Clear (`×`)** button, a **Current-Page Quick Action Strip** (Copy Clean Link, Share, Clear) on focus, and a high-opacity floating autocomplete dropdown combining **Bookmarks**, **History**, and **live search suggestions**.
* **Full-Screen 2-Column Visual Tab Switcher:** Hardware-accelerated embedded 120Hz overlay featuring live `RGB_565` website thumbnails, instant lightweight start-page cards, per-tab close animations, **Close All**, **Private Mode**, and **Reopen Closed Tab**.
* **Full Web Compatibility:** Single and multi-file uploads (`onShowFileChooser`), true landscape fullscreen HTML5 video (`onShowCustomView`), `target="_blank"` tab handling, external app deep links (`intent://`, `upi://`, `whatsapp://`, `tel:`, `mailto:`), long-press menus for links (**Open in Background Tab**, **Open in New Tab**, **Copy Clean Link**, **Share**) and images (**Download Image**), **Force Dark Mode** for bright websites, and automatic session tab restore.

### 3. NOVA Shield v7 (Off-Heap 550,000-Rule Ad & Tracker Blocker)
* **3-Segment Protection Modes:** Switch smoothly in-place with a sliding pill between **Standard**, **Strict** (default), and **Extreme**.
* **Up to 550,000 Unique Domains (0.0 MB JVM Heap):** Combines six live open-source lists—**HaGeZi Multi PRO**, **OISD Big**, **HaGeZi Multi Ultimate**, **StevenBlack Hosts**, **AdAway**, and **Peter Lowe's AdServers**—stored as a memory-mapped binary hash index (`nova_shield_v8.bin`).
* **Media, Pop-Up & Privacy Modules:**
  * **YouTube & Spotify Ad Filtering:** Strips `adPlacements` and `playerAds` from YouTube player JSON responses, auto-skips video ads, and filters Spotify web ad/telemetry endpoints.
  * **Pop-Up & Interstitial Killer:** Debounced incremental `MutationObserver` removes ad overlays and scroll locks without causing layout lag.
  * **UTM & Tracker Parameter Stripping:** Automatically cleans `utm_*`, `fbclid`, `gclid`, `si`, `igsh`, and other tracking tags from URLs.
  * **Cookie Banner Hider & Anti-Fingerprinting:** Hides cookie consent banners, blocks `navigator.sendBeacon` trackers, and adds WebRTC leak & hardware spoofing in Extreme mode.
  * **Custom Blocklist & Site Trust:** Block custom domains manually or allowlist specific websites with **Trust Site**.

### 4. Strict 15 MB Hard RAM Guard & Ignition Cold-Start Engine
* **Ignition Frame-1 Startup:** Renders native bars immediately on Frame 1, runs hash initialization off the UI thread, caches homepage HTML per configuration, and restores multi-tab sessions lazily as sleeping tabs so startup stays instant.
* **3-Stage Active 15 MB RAM Governor (`enforceStrict15MbBudget`):**
  1. **Stage 1 (`>= 11 MB` — Soft Trim):** Clears internal caches and background tab thumbnails.
  2. **Stage 2 (`>= 13 MB` — Tab Hibernation):** Suspends inactive tabs (saving URL & title, clearing caches, unloading DOM, and waiving renderer priority) and releases wallpaper cache when browsing. Sleeping tabs wake seamlessly when tapped.
  3. **Stage 3 (`>= 14 MB` — Hard 15 MB Ceiling):** Evicts inactive tabs to `closedTabs`, flushes active cache, and reclaims memory before opening new tabs.
* **Verifiable Diagnostics:** Displays live **Cold Start (ms)**, **JVM Heap Used**, **Auto-Trims**, **Hibernated Tabs**, and **Evicted Tabs** inside the **Hard 15 MB RAM Guard** modal.

### 5. NOVA 4x Turbo Download Manager
* **4-Chunk Parallel 128 KB Streaming:** Probes server byte-range support via `HEAD` and splits eligible files across 4 concurrent threads for faster downloads.
* **Persistent Foreground Service (`DownloadService`):** Runs with a live notification bar and `PARTIAL_WAKE_LOCK` so downloads continue uninterrupted in the background.
* **Images, Blobs & Direct Links:** Captures in-memory `blob:` files via JS `FileReader`, decodes `data:` URLs natively, forwards cookies/referers, and exports directly to **`Downloads/NOVA Browser/`** via `MediaStore.Downloads` with a built-in category browser.

### 6. Built-In 3-Engine Temp Mail & 4-Mode Page Bypass
* **3-Engine Disposable Email:** Automatic failover across **Mail.tm → Mail.gw → Guerrilla Mail** (using cleaner alternate domains) with a 1-tap **Switch** server button, clean Liquid Glass reader (stripping `[OBJ]` placeholders), and an automatic **Verification Code** card with 1-tap OTP copy.
* **4-Mode Login & Readability Bypass:**
  1. Persistent Modal, Blur & Scroll Unlock
  2. Reload via Google Referer (Fresh Session Cookies)
  3. Per-Tab No-JavaScript Mode
  4. Clean Reader Extractor

### 7. Direct In-App OTA Updates, Onboarding & Zero-Tracking Terms
* **Clickable Floating Update Pill & Patch Notes:** Automatically checks GitHub Releases using **4-layer verification** (baked `nova_build_tag`, `nova_build_number`/`versionCode`, release ID confirmation, and pre-install `getPackageArchiveInfo` archive check) to eliminate repeat-update loops. Tap the pill to view full formatted patch notes and install signed updates directly via `FileProvider`.
* **Automatic Post-Update Cleanup:** Automatically deletes leftover downloaded `.apk` and `.tmp` installer files from cache and staging as soon as the new version launches.
* **4-Step Interactive Studio Onboarding:** Features a custom animated `NovaOrbitalLogoView`, live Shield Mode selector, live Palette/Layout/Search Engine preview, and required acceptance of comprehensive, bullet-pointed **Terms & Conditions + Local-Only Privacy Policy**.
* **1-File Rebrand Ready (`BrandConfig.java`):** All visible app names, wordmarks, and repository URLs are centralized in `BrandConfig.java` and `strings.xml` for effortless future renaming without breaking in-place updates.

---

## Performance & Memory Architecture

| Subsystem | Engineering Approach | Practical Impact |
| :--- | :--- | :--- |
| **Cold Start** | Native Frame-1 UI render + off-thread hash init + lazy sleeping-tab restore | Instant app launch even with multiple saved tabs |
| **Filter Database** | Pre-sorted 64-bit FNV-1a hashes memory-mapped off-heap (`MappedByteBuffer`) + off-heap iterative Heapsort | Supports up to **550,000 rules** using **0.0 MB JVM Heap** (~4 ms load) |
| **RAM Enforcement** | 3-stage active 15 MB governor (`Soft Trim` -> `Tab Hibernation` -> `Eviction`) | Keeps JVM heap tightly capped under 15 MB during heavy browsing |
| **Request Filtering** | Lock-free `ConcurrentHashMap` verdict cache + zero-allocation `fnv1a64Range()` + shared `ABORT_STREAM` | Minimal latency inside `shouldInterceptRequest` |
| **UI & Rendering** | Pre-compiled `Path` vector drawables + zero-rebuild in-place modals + embedded 120Hz overlays | Smooth animations with zero modal flash or scroll stutter |

---

## Download & Install

Every commit to `main` automatically builds, signs with a persistent GitHub Secrets keystore, and publishes an installable APK with auto-incrementing `versionCode` for seamless in-place updates.

<div align="center">
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases/latest">
    <img src="https://img.shields.io/badge/Download%20Latest%20APK-NOVA%20Browser%20v5.6-0A84FF?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
  </a>
</div>

1. Tap **Download Latest APK** above (or open **[Releases](../../releases)**).
2. Under **Assets**, download **`NOVA-Browser-v5.6.apk`**.
3. Open the `.apk` and tap **Install** or **Update**.
4. Once installed, all future updates can be installed directly inside the browser via the floating **Update** pill without visiting GitHub.

---

## Project Structure

```text
Nova-Browser--advanced-/
├── .github/workflows/
│   └── build-apk.yml                         # Auto-unzip CI/CD, Secrets signing & Releases
├── app/
│   ├── build.gradle                          # SDK 34, persistent signing & baked build tags
│   └── src/main/
│       ├── AndroidManifest.xml               # Default browser intents, OTA FileProvider & Service
│       ├── res/
│       │   ├── drawable/
│       │   │   ├── ping.png                  # High-res 512px Chrome x Safari emblem
│       │   │   ├── ic_nova_bg.xml            # Adaptive icon white canvas background
│       │   │   └── ic_nova_monochrome.xml    # Android 13+ Material You monochrome icon
│       │   ├── drawable-nodpi/
│       │   │   └── ic_nova_fg.png            # Adaptive icon safe-zone foreground layer
│       │   ├── mipmap-anydpi-v26/
│       │   │   └── ic_launcher_nova.xml      # Adaptive launcher icon definition
│       │   ├── mipmap-xxxhdpi/
│       │   │   └── ic_launcher_nova.png      # Legacy Android launcher icon fallback
│       │   ├── layout/
│       │   │   └── activity_main.xml         # Adaptive bars, pull-to-refresh, overlays & dock
│       │   ├── values/
│       │   │   └── strings.xml               # Launcher app_name resource
│       │   └── xml/
│       │       └── file_paths.xml            # FileProvider paths for direct OTA installs
│       └── java/com/nova/browser/
│           ├── BrandConfig.java              # Centralized app branding & GitHub OTA endpoints
│           ├── MainActivity.java             # Core browser, Shield v7, 15MB Guard, UI & OTA
│           └── DownloadService.java          # 4x parallel foreground downloader & MediaStore
├── build.gradle                              # Root Gradle plugin configuration
├── gradle.properties                         # AndroidX & JVM build flags
└── settings.gradle                           # Repository setup
```

---

## Developer & Contact

NOVA Browser is built and maintained as an independent, zero-tracking Android browser project with regular updates delivered directly via in-app OTA releases.

<p>
  <a href="https://github.com/shahalamlaskarofficial">
    <img src="https://img.shields.io/badge/GitHub-@shahalamlaskarofficial-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Profile" />
  </a>
  <a href="mailto:shahalamlaskar.official@gmail.com">
    <img src="https://img.shields.io/badge/Email-Shah%20Alam%20Laskar-0A84FF?style=for-the-badge&logo=gmail&logoColor=white" alt="Email Developer" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases">
    <img src="https://img.shields.io/badge/OTA%20Channel-GitHub%20Releases-34D399?style=for-the-badge&logo=githubactions&logoColor=041E12" alt="GitHub Releases" />
  </a>
</p>

* **Developer:** Shah Alam Laskar
* **Email:** [shahalamlaskar.official@gmail.com](mailto:shahalamlaskar.official@gmail.com)
* **Privacy Pledge:** All browsing history, bookmarks, preferences, and filter databases stay strictly on your device—zero developer analytics or tracking SDKs.
