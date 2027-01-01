<div align="center">

<img src="app/src/main/res/drawable/ping.png" alt="NOVA Browser Logo" width="128" height="128" />

# NOVA Browser

### Ultra-Fast, Hard-15MB RAM, Privacy-First Android Browser — v5.6 Apex Edition

<p>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases/latest">
    <img src="https://img.shields.io/github/v/release/shahalamlaskarofficial/Nova-Browser--advanced-?style=for-the-badge&logo=github&color=007AFF&labelColor=0B0C0E" alt="Latest Release" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/actions/workflows/build-apk.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/shahalamlaskarofficial/Nova-Browser--advanced-/build-apk.yml?style=for-the-badge&logo=githubactions&label=APK%20Build&labelColor=0B0C0E" alt="APK Build Status" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases">
    <img src="https://img.shields.io/github/downloads/shahalamlaskarofficial/Nova-Browser--advanced-/total?style=for-the-badge&logo=android&color=10B981&labelColor=0B0C0E" alt="Total Downloads" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/stargazers">
    <img src="https://img.shields.io/github/stars/shahalamlaskarofficial/Nova-Browser--advanced-?style=for-the-badge&logo=starship&color=F59E0B&labelColor=0B0C0E" alt="GitHub Stars" />
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024--34)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Gradle-8.7-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle 8.7" />
  <img src="https://img.shields.io/badge/Shield%20v7-330K--550K%20Rules-007AFF?style=flat-square&logo=adguard&logoColor=white" alt="330K-550K Shield Rules" />
  <img src="https://img.shields.io/badge/JVM%20Heap-Hard%2015%20MB%20Guard-10B981?style=flat-square" alt="Hard 15 MB RAM Guard" />
  <img src="https://img.shields.io/badge/Updates-Direct%20In--App%20OTA-8B5CF6?style=flat-square" alt="Direct In-App OTA" />
  <img src="https://img.shields.io/badge/Downloader-4x%20Parallel%20128KB-F43F5E?style=flat-square" alt="4x Parallel Downloader" />
</p>

<p>
  <a href="#overview">Overview</a> &bull;
  <a href="#key-features">Features</a> &bull;
  <a href="#turbo-performance-architecture">Architecture</a> &bull;
  <a href="#download--install">Download APK</a> &bull;
  <a href="#project-structure">Project Structure</a> &bull;
  <a href="#developer--updates">Developer</a>
</p>

</div>

---

## Overview

**NOVA Browser v5.6 — Apex Edition** is a lightweight, professional daily-driver Android web browser engineered for instant cold starts, a strict **15 MB JVM heap budget**, massive **330,000–550,000 off-heap ad/tracker filter rules**, direct **in-app OTA updates**, and a refined **Minimal Studio UI** with optional **iOS Safari** ergonomics.

Built with zero third-party ad SDKs, zero analytics, and custom native vector iconography, NOVA delivers Chrome/Safari-grade usability in a fraction of the memory footprint.

---

## Key Features

### 1. Minimal Studio UI & Deep Customization Studio
* **6 Studio-Grade Color Palettes:** Switch live in-place between **Obsidian Matte** *(default)*, **AMOLED Carbon**, **Nordic Slate**, **Warm Titanium**, **Forest Matte**, and **Minimal Paper (Light)**.
* **7 Accent Swatch Overrides:** Pair any palette with **Auto**, **iOS Blue**, **Emerald**, **Amber**, **Rose**, or **Violet** accents.
* **Optional iOS Safari Start Page:** Toggle between **NOVA Studio** and **iOS Safari** start pages—complete with a time-of-day greeting, frosted search capsule, squircle Favorites grid, interactive Privacy Report card, and Quick Access bar.
* **Top or Bottom (Safari) Address Bar:** Move the address bar right above the bottom dock for comfortable one-handed browsing, with automatic anchor repositioning for search suggestions and update pills.
* **Granular Layout Controls:** Independently toggle Header, Stats/Privacy Card, Favorites Grid, and Quick Bar; customize **Corner Style** (*Sharp / Rounded / Pill*), **Grid Density** (*4 or 5 Columns*), **Auto-Hide Bars on Scroll**, **Custom Pinned Favorites**, and **Gallery Wallpapers** with adjustable dim levels.
* **Zero-Emoji Native Vector Icons & Adaptive Logo:** Every UI button is rendered via pre-compiled anti-aliased `Canvas` paths (`VectorIconDrawable`), paired with a crisp Chrome × Safari-inspired Android **Adaptive Icon** (`@mipmap/ic_launcher_nova`) with Material You monochrome support.

### 2. Daily-Driver Chrome × Safari Browsing Experience
* **Selectable Default Android Browser:** Registers `ACTION_VIEW` (`http`/`https`) intent filters so links from WhatsApp, Gmail, Telegram, and other apps open directly inside NOVA.
* **Native Pull-to-Refresh:** Pull down at the top of any webpage to reveal a frosted reload pill with zero extra library overhead.
* **Horizontal Tab Swipe:** Swipe left or right directly across the address bar to jump between open tabs instantly.
* **Live Address-Bar Autocomplete & Quick Actions:** Real-time dropdown combining Bookmarks, History, and live search suggestions, plus a 1-tap **`×`** quick-clear button and a current-page **Copy Clean Link / Share / Clear** strip.
* **Full-Screen 2-Column Visual Tab Switcher:** Hardware-accelerated embedded tab grid with live `RGB_565` website thumbnails, instant native cards for Home tabs, individual close buttons, **Private** tab mode, **Reopen Closed Tab**, and automatic **Session Restore** on relaunch.
* **Complete Web Compatibility:** Supports real file uploads (`onShowFileChooser`), true landscape fullscreen HTML5 video (`onShowCustomView`), **Force Dark Web** for bright pages, long-press link/image context menus, and external app deep links (`intent://`, `upi://`, `whatsapp://`, `tg://`, `tel:`, `market://`).

### 3. NOVA Shield v7 (330,000–550,000 Off-Heap Filter Rules)
* **3-Mode Protection Bar (`Standard | Strict | Extreme`):** Smooth sliding-pill selector with in-place toggling and zero modal flicker:
  * **Standard:** Core + synced hosts, cosmetic ad hiding, and YouTube/Spotify ad filtering.
  * **Strict *(Default)*:** Adds aggressive subdomain/telemetry heuristics, `navigator.sendBeacon` blocking, Cookie Banner hiding, Pop-Up Killer, and URL tracking parameter stripping (`utm_*`, `fbclid`, `gclid`, `si`, `igsh`).
  * **Extreme:** Adds **Anti-Fingerprint Protection** (hardware concurrency/device memory spoofing + WebRTC leak protection) and crypto-miner blocking.
* **Mega-Blocklist Sync (Up to 550K Domains):** Compiles **HaGeZi Multi PRO**, **OISD Big**, **HaGeZi Multi Ultimate**, **StevenBlack Hosts**, **AdAway**, and **Peter Lowe's AdServers** into an off-heap binary index (`nova_shield_v8.bin`).
* **YouTube & Spotify Ad Filtering:** Strips `adPlacements` and `playerAds` from YouTube player JSON responses, auto-skips video ads, blocks Spotify web ad/telemetry endpoints, and supports DRM media playback.
* **Custom Controls & Live Telemetry:** Includes per-site **Trust / Allowlist**, custom **Block Domain** rules, and real-time counters for **This Page**, **Session**, **Total Blocked**, and **Active Rules**.

### 4. Strict 15 MB Hard RAM Guard & Ignition Cold-Start Engine
* **Off-Heap `MappedByteBuffer` Index (`0.0 MB` JVM Heap):** All 330K–550K filter rules are memory-mapped read-only off-heap and sorted during updates via in-place off-heap **Heapsort**—consuming **0 bytes** on the Java heap.
* **Active 3-Stage 15 MB Memory Governor:**
  1. **Stage 1 (`>= 11 MB` — Soft Trim):** Clears host/icon caches, recycles background thumbnails, and trims inactive WebView caches.
  2. **Stage 2 (`>= 13 MB` — Tab Hibernation):** Suspends background tabs by saving their URL/title, unloading their DOM, and waiving renderer priority; seamlessly wakes them when tapped.
  3. **Stage 3 (`>= 14 MB` — Hard Ceiling Lock):** Evicts excess inactive WebViews (preserving URLs in `closedTabs`), flushes active cache, and forces GC.
* **Ignition Cold-Start:** Renders Frame 1 immediately on the UI thread, defers `WebView` attachment by 1 frame, initializes filter hashes off-thread, caches Home HTML, and lazily restores background tabs in a hibernated state.

### 5. Direct In-App OTA Updater (Zero GitHub Visit)
* **Clickable Floating Update Pill:** Automatically checks GitHub Releases on launch (or manually via **Settings → Check for App Updates**) and slides in a pulsing update pill.
* **Formatted Patch Notes Sheet:** Tapping the pill opens a dedicated **Update & Patch Notes** modal displaying the version jump, APK size, signed badge, and bulleted changelog.
* **1-Tap Direct Download & Install:** Downloads the signed `.apk` directly inside the app with live speed/MB progress and launches Android's installer via `FileProvider`.
* **4-Layer Version Verification & Auto-Cleanup:** Verifies exact baked build tags (`v5.6.xx`), numeric `versionCode`, and `PackageArchiveInfo` to prevent repeat update loops—and automatically deletes leftover installer `.apk` files on the first boot after updating.

### 6. NOVA 4x Turbo Download Manager
* **4-Chunk Parallel 128 KB Engine:** Probes `Accept-Ranges` via `HEAD` and splits eligible files into 4 concurrent byte-range threads.
* **Persistent Foreground Service (`DownloadService`):** Uses a live notification bar and `PARTIAL_WAKE_LOCK` so downloads continue uninterrupted in the background.
* **Images, Blob & Data URL Capture:** Handles `blob:` downloads via JS `FileReader`, decodes `data:` URLs natively, supports **long-press image downloading**, and exports completed files via `MediaStore.Downloads` directly to **`Downloads/NOVA Browser/`**.

### 7. Built-In 3-Engine Temp Mail & 4-Mode Login Bypass
* **3-Engine Disposable Email:** Automatic failover across **Mail.tm → Mail.gw → Guerrilla Mail** with a 1-tap **Switch** server button, clean Obsidian Glass inbox/reader, stripped `[OBJ]` placeholders, and automatic **OTP code detection** with 1-tap **Copy Code**.
* **4-Mode Login & Readability Tools:** Persistent Modal/Blur/Scroll Unlock, Google Referer fresh-session reload, per-tab **No-JavaScript Mode**, and **Clean Reader Extractor**.

### 8. Studio Onboarding, Legal Protection & Modular Rebranding
* **4-Step Interactive Onboarding:** Custom native `NovaOrbitalLogoView`, live Shield Mode selector, real-time Palette & Search Engine preview, and required legal terms acceptance.
* **Comprehensive Terms & Conditions + Zero-Tracking Privacy Policy:** 9 clear bullet-pointed sections covering "AS IS" software, neutral client status, download copyright compliance, local-only privacy, and liability protection.
* **1-File Rebrand Ready (`BrandConfig.java`):** All visible app titles, wordmarks, and strings are centralized in `BrandConfig.java` and `strings.xml` while keeping `applicationId` stable for seamless OTA updates.

---

## Turbo Performance Architecture

| Subsystem | Engineering Approach | Real-World Impact |
| :--- | :--- | :--- |
| **Filter Index Storage** | Pre-sorted 64-bit FNV-1a hashes memory-mapped via `FileChannel.MapMode.READ_ONLY` (`nova_shield_v8.bin`) | Loads **330K–550K rules in ~4 ms** using **0.0 MB JVM Heap** |
| **Memory Governor** | 3-stage `enforceStrict15MbBudget()` with real tab hibernation & eviction | Strictly holds NOVA's JVM heap under **15 MB** (typically **5–12 MB**) |
| **Cold-Start Boot** | Off-thread hash init + 1-frame deferred WebView + lazy hibernated tab restore | Instant Frame-1 native UI launch |
| **Request Filtering** | Lock-free `ConcurrentHashMap` verdict cache + zero-allocation `fnv1a64Range()` + shared `ABORT_STREAM` | Near-instant `shouldInterceptRequest` decisions |
| **UI & Animations** | Pre-compiled `VectorIconDrawable` paths + hardware-accelerated in-place overlays & sliding pills | Smooth 60–120fps scrolling and zero modal flicker |
| **OTA Updates** | Baked `resValue` build tags + `PackageArchiveInfo` verification + auto-cleanup | Zero infinite update loops and zero leftover `.apk` clutter |

---

## Download & Install

Every push to `main` automatically builds, signs with a **permanent GitHub Secrets keystore**, and publishes a release APK via GitHub Actions—allowing seamless in-place updates without ever uninstalling.

<div align="center">
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases/latest">
    <img src="https://img.shields.io/badge/Download%20Latest%20APK-NOVA%20Browser%20v5.6-007AFF?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
  </a>
</div>

1. Tap **Download Latest APK** above (or open **[Releases](../../releases)**).
2. Under **Assets**, download **`NOVA-Browser-v5.6.apk`**.
3. Open the `.apk` and tap **Install** *(if Android Play Protect prompts for an unrecognized developer build, tap **More details → Install anyway**)*.
4. Once installed, all future updates will appear directly inside NOVA via the floating **Update Now** pill—no manual GitHub visits needed.

---

## Project Structure

```text
Nova-Browser--advanced-/
├── .github/workflows/
│   └── build-apk.yml                         # Auto-unzip, permanent keystore signing & GitHub Releases
├── app/
│   ├── build.gradle                          # SDK 34, auto-incrementing versionCode & baked build tags
│   └── src/main/
│       ├── AndroidManifest.xml               # Default browser intents, FileProvider, Adaptive Icon & Service
│       ├── res/
│       │   ├── drawable/
│       │   │   ├── ping.png                  # High-res Chrome x Safari NOVA emblem
│       │   │   ├── ic_nova_bg.xml            # Adaptive icon pure-white studio background
│       │   │   └── ic_nova_monochrome.xml    # Android 13+ Material You themed icon
│       │   ├── drawable-nodpi/
│       │   │   └── ic_nova_fg.png            # Adaptive icon foreground emblem
│       │   ├── mipmap-anydpi-v26/
│       │   │   └── ic_launcher_nova.xml      # Adaptive launcher icon definition
│       │   ├── mipmap-xxxhdpi/
│       │   │   └── ic_launcher_nova.png      # Legacy launcher icon fallback
│       │   ├── layout/
│       │   │   └── activity_main.xml         # Adaptive bars, Pull-to-Refresh, Tab Grid, Onboarding & OTA Pill
│       │   ├── values/
│       │   │   └── strings.xml               # Centralized launcher app_name
│       │   └── xml/
│       │       └── file_paths.xml            # FileProvider paths for direct OTA APK installs
│       └── java/com/nova/browser/
│           ├── BrandConfig.java              # Centralized branding & GitHub OTA repository config
│           ├── MainActivity.java             # Core browser, Off-Heap Shield v7, RAM Guard, OTA, Temp Mail & Studio UI
│           └── DownloadService.java          # 4x Parallel Foreground Download Engine & MediaStore Export
├── build.gradle                              # Root Gradle plugin configuration
├── gradle.properties                         # AndroidX & JVM build flags
└── settings.gradle                           # Repository configuration
```

---

## Developer & Updates

NOVA Browser is actively maintained with regular updates delivering performance optimizations, expanded filter lists, UI refinements, and daily-driver features.

<p>
  <a href="https://github.com/shahalamlaskarofficial">
    <img src="https://img.shields.io/badge/GitHub-@shahalamlaskarofficial-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Profile" />
  </a>
  <a href="mailto:shahalamlaskar.official@gmail.com">
    <img src="https://img.shields.io/badge/Email-Shah%20Alam%20Laskar-007AFF?style=for-the-badge&logo=gmail&logoColor=white" alt="Email Developer" />
  </a>
  <a href="https://github.com/shahalamlaskarofficial/Nova-Browser--advanced-/releases">
    <img src="https://img.shields.io/badge/Updates-Direct%20OTA%20Releases-10B981?style=for-the-badge&logo=dependabot&logoColor=white" alt="Regular Releases" />
  </a>
</p>

* **Developer:** Shah Alam Laskar
* **Contact:** [shahalamlaskar.official@gmail.com](mailto:shahalamlaskar.official@gmail.com)