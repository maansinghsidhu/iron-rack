# IronRack 🏋️‍♂️⚙️

![IronRack Feature Graphic](fastlane/metadata/android/en-US/images/featureGraphic.png)

<!-- SCREENSHOTS:START -->
## Screenshots

| Screen 1 | Screen 2 | Screen 3 | Screen 4 |
| :---: | :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="210" alt="iron-rack screenshot 1" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="210" alt="iron-rack screenshot 2" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="210" alt="iron-rack screenshot 3" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="210" alt="iron-rack screenshot 4" /> |
<!-- SCREENSHOTS:END -->

> **Languages:** English | [Español](docs/i18n/README.es.md) | [Português (Brasil)](docs/i18n/README.pt-BR.md) | [Français](docs/i18n/README.fr.md) | [Deutsch](docs/i18n/README.de.md) | [Italiano](docs/i18n/README.it.md) | [日本語](docs/i18n/README.ja.md) | [한국어](docs/i18n/README.ko.md) | [简体中文](docs/i18n/README.zh-CN.md) | [हिन्दी](docs/i18n/README.hi.md) | [Bahasa Indonesia](docs/i18n/README.id.md) | [Türkçe](docs/i18n/README.tr.md) | [العربية](docs/i18n/README.ar.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-brightgreen.svg)]()
[![Flavor: FOSS & Play](https://img.shields.io/badge/Flavors-FOSS%20%7C%20Play-orange.svg)]()
[![Website](https://img.shields.io/badge/Website-Northfield%20Software-1f6feb.svg)](https://maansinghsidhu.github.io/northfield-software-ltd/apps/iron-rack.html)
[![GitHub Releases](https://img.shields.io/github/v/release/maansinghsidhu/iron-rack?include_prereleases&label=Releases)](https://github.com/maansinghsidhu/iron-rack/releases)

**IronRack** is an elite offline-first gym workout log, progressive overload tracker, and interactive visual barbell plate calculator built for strength athletes who value absolute privacy and zero subscription paywalls. Designed as the ultimate open-source alternative to Strong and Hevy, IronRack requires no account, operates 100% offline, and features a raw industrial aesthetic.

- **Product Page & Privacy Policy**: [maansinghsidhu.github.io/northfield-software-ltd/apps/iron-rack.html](https://maansinghsidhu.github.io/northfield-software-ltd/apps/iron-rack.html)
- **Download FOSS APK**: [GitHub Releases](https://github.com/maansinghsidhu/iron-rack/releases)

---

## 🎨 Design Identity: Forged Iron & Chalkboard Gym
IronRack steps away from generic fitness SaaS designs with a bespoke aesthetic:
- **Surfaces**: Raw cast-iron graphite (`#131518`) paired with chalk-linen (`#F5F3EE`) typography.
- **Accents**: International competition plate color-coding (25kg crimson `#DC2626`, 20kg cobalt `#2563EB`, 15kg gold `#EAB308`, 10kg emerald `#16A34A`).
- **Typography**: Condensed industrial **Barlow Condensed** display headings paired with **JetBrains Mono** tabular weight readouts.
- **Superpower**: Interactive Canvas Barbell Plate-Loading Sleeve Visualizer.

---

## ✨ Features

### Free Tier (100% Offline, Zero Ads, Zero Subscriptions)
- **Unlimited Workout Logging**: Track sets, reps, weight, RPE (Rate of Perceived Exertion), and RIR with superset support.
- **Visual Barbell Plate Calculator**: Interactive canvas sleeve visualizer for kg and lb plates, custom bar weights, and fractional collars.
- **Offline Exercise Library**: 120+ pre-loaded exercises organized by muscle group, plus starter routines (PPL, Upper/Lower, 5x5).
- **Automatic PRs & 1RM**: Real-time personal record detection and estimated 1-Rep Max calculations (Epley, Brzycki, Lombardi).
- **Rest Timer Suite**: Built-in rest timer with Quick Settings tile shortcut and live foreground notification countdown (`+30s` / `Skip`).
- **Data Freedom**: Full offline JSON and CSV backup export/import.

### Pro Tier (IronRack Pro)
- **Mesocycle & Periodization Planner**: Multi-week training blocks with auto-calculated progressive overload targets and deload weeks.
- **Volume Heatmap & Analytics**: Deep-dive weekly muscle-group volume balance and fatigue tracking.
- **Custom Plate Inventory & Warm-Up Generator**: Configure your gym's exact plate inventory and auto-generate warm-up sets with exact plate loads.
- **AI Mesocycle Coach**: Analyzes volume, RPE trends, and PR plateaus to recommend intelligent weight and rep progressions.
- **Encrypted Backups & PDF Training Reports**.

---

## 🛠️ Dual Flavors (`foss` vs `play`)
- **`foss`**: 100% open-source, zero analytics/trackers, zero Firebase/Play Services dependencies, reproducible APK for F-Droid & GitHub Releases.
- **`play`**: Google Play AAB release supporting optional Google OAuth (Credential Manager), Firebase Cloud Sync, and AI Coaching via Firebase AI Logic.

---

## 🚀 Building & Testing

### Prerequisites
- JDK 17
- Android SDK (compileSdk 35, targetSdk 35, minSdk 26)

### Build Commands
```bash
# Build FOSS Debug APK
./gradlew assembleFossDebug

# Build FOSS Release APK (Reproducible)
./gradlew assembleFossRelease

# Run JVM Unit & Robolectric Tests
./gradlew testFossDebugUnitTest
```

---

## 🛡️ Privacy Guarantee
IronRack has **no cloud requirement**, **no telemetry**, and **no third-party ad SDKs**. Your workouts belong exclusively to you.

---

## 📄 License
Licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
