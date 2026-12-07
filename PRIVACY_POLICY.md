# IronRack — Privacy Policy

**Last Updated:** 2026-12-03 · **Package IDs:** `com.ironrack` (Google Play) · `io.appfactory.ironrack` (FOSS)

> **Languages:** English | [Español](docs/i18n/PRIVACY_POLICY.es.md) | [Português (Brasil)](docs/i18n/PRIVACY_POLICY.pt-BR.md) | [Français](docs/i18n/PRIVACY_POLICY.fr.md) | [Deutsch](docs/i18n/PRIVACY_POLICY.de.md) | [Italiano](docs/i18n/PRIVACY_POLICY.it.md) | [日本語](docs/i18n/PRIVACY_POLICY.ja.md) | [한국어](docs/i18n/PRIVACY_POLICY.ko.md) | [简体中文](docs/i18n/PRIVACY_POLICY.zh-CN.md) | [हिन्दी](docs/i18n/PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](docs/i18n/PRIVACY_POLICY.id.md) | [Türkçe](docs/i18n/PRIVACY_POLICY.tr.md) | [العربية](docs/i18n/PRIVACY_POLICY.ar.md)

## 1. Offline-First Storage
All workouts, sets, personal records, custom exercises, custom routines, mesocycles, and preferences are stored **100% locally on your device** using Android Room and DataStore. Core training features require zero internet connection.

## 2. Zero Ads & Zero Trackers
IronRack contains **no advertising SDKs**, **no behavioral analytics**, and **no third-party tracking libraries**. Your training data is never sold or shared.

## 3. Open-Source Offline Mode (`foss` Flavor)
The open-source `foss` build (distributed on F-Droid, IzzyOnDroid, and GitHub Releases) declares **zero network calls** and zero Firebase or Play Services dependencies. All workout logs and backups remain exclusively in local device storage.

## 4. Optional Cloud Sync (`play` Flavor)
Account sign-in is strictly optional. If you choose to sign in with Google or Email/Password in the Google Play build, your workout backups and training preferences are encrypted in transit and stored in an isolated IronRack Firestore workspace (`iron-rack`) scoped strictly to your user ID. You can log out with one tap or permanently delete your cloud account and synced backups anytime from **Settings**.

Additionally, if you upgrade to IronRack Pro on Google Play and tap **Analyze Training Block**, IronRack sends a concise training summary (session count, mesocycle week, weight unit, fatigue score, deload status, and exercise top-set targets — never your account email or raw database) to **Google Gemini (Firebase AI Logic)** to generate progression tips. Local heuristics run offline automatically whenever disconnected.

Additionally, if you upgrade to IronRack Pro on Google Play and tap **Analyze Training Block**, IronRack sends a concise training summary (session count, mesocycle week, weight unit, fatigue score, deload status, and exercise top-set targets — never your account email or raw database) to **Google Gemini (Firebase AI Logic)** to generate progression tips. Local heuristics run offline automatically whenever disconnected.

## 5. Local Storage Control & Data Portability
You have full control over your data at all times:
- Export your complete logbook to JSON or CSV anytime from **Settings** (or AES-256-GCM encrypted backup in IronRack Pro).
- Clear temporary export cache files with one tap without affecting saved workouts.
- Permanently delete your cloud account and synced backups directly inside the app or via the [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack).

## 6. Official Publisher Policy & Links
- Publisher Privacy Policy: [Northfield Software Ltd Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#iron-rack)
- Web Account & Data Deletion: [Account Deletion Portal](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#iron-rack)

## 7. Fitness & Training Disclaimer
IronRack is a workout log, barbell plate calculator, and progressive overload utility — **not** a medical device or certified coaching service. Estimated 1RM metrics and AI coaching suggestions are informational only. Always lift within your capabilities and verify physical barbell plate loads before lifting.
