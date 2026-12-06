# IronRack — Deep QA Button, Feature & 13-Language Visual Audit Report

- **App**: IronRack (`io.appfactory.ironrack` FOSS / `com.ironrack` Play)
- **PR**: #5 — `QA: Deep Button, Feature & 13-Language Visual Audit` (`feat/deep-qa-button-i18n-audit`)
- **Verified Green CI Run**: [Run #47642986956](https://github.com/maansinghsidhu/iron-rack/actions/runs/47642986956)
- **Audit Date**: 2026-12-06

---

## 1. CI Gate Verification Summary

| Gate | Scope & Checks | Result | Timing / Metrics |
|---|---|---|---|
| **Stage 1 (`compile-check`)** | `spotlessCheck`, `detekt`, `lintFossDebug`, `testFossDebugUnitTest`, `testPlayDebugUnitTest` | **PASSED** | `5m 17s` (35/35 FOSS tests, 35/35 Play tests) |
| **Stage 2 (`release-and-maestro`)** | Dual-flavor R8 release APKs (`assembleFossRelease`, `assemblePlayRelease`), `assembleFossDebug` | **PASSED** | FOSS `3,703,941` bytes / Play `6,107,817` bytes |
| **FOSS Binary Purity** | `dexdump` scan of FOSS release APK for GMS / Firebase / Play Billing / trackers | **PASSED** | Zero forbidden classes |
| **16 KB Page-Size Alignment** | `zipalign -c -P 16` / pure managed DEX check | **PASSED** | 100% compliant |
| **KVM Maestro E2E (API 33)** | 5 end-to-end button & feature flows (`01`–`05`) | **PASSED (5/5)** | `525.805s`, `0` failures, `58` screenshots |
| **13-Locale Visual Sweep** | Real emulator screenshots (`*_01_home.png`, `*_02_settings.png`) | **PASSED (26/26)** | `13` locales × `2` screens |
| **Logcat 0-Crash Gate** | Full emulator logcat scan (`67,682` bytes) for `FATAL EXCEPTION` / `ANR` | **PASSED** | `0` crashes, `0` ANRs |

---

## 2. Button, Feature & E2E Flow Coverage (58 Screenshots)

All interactive controls across all 5 primary tabs, dialogs, and overlays were exercised on a hardware-accelerated Android API 33 (`pixel_6`) emulator via Maestro (see [BUTTON_AUDIT_MATRIX.md](BUTTON_AUDIT_MATRIX.md)):

| Maestro Suite | Duration | Screenshots | Verified Flows |
|---|---|---|---|
| `01-workout-buttons.yaml` | `100.387s` | `01`–`15` | Onboarding dismiss, quick 90s rest + `+30s` + skip, demo log load & session delete dialog, PPL routine start & discard dialog, freestyle workout, `+ Set` / remove set, weight/reps/notes editing, exercise picker search & add, set completion auto-timer, finish & save to Room DB |
| `02-plate-calculator-buttons.yaml` | `56.243s` | `16`–`25` | `100 kg` IWF/IPF canvas render, `+10`/`+2.5`/`-2.5`/`-10` steppers, `140 kg` preset, `KG` ↔ `LB` switch (`225 lb`), `Bar 15 kg` & `Comp Collars (+5kg)`, `60s` quick rest, Pro unlock navigation, Pro warm-up ramp & custom plate inventory `-`/`+` |
| `03-library-buttons.yaml` | `93.584s` | `26`–`32` | Muscle chip filters (`Chest`/`All`), localized search (`Conventional Barbell Deadlift`), 1-tap clear (`btn_clear_library_search`), `+ Add` to active workout, `+ Custom Lift` dialog (`Belt Squat`, `Quads`, `Machine`, cues), `+ Custom Routine` dialog (`Upper Power`) verified on Workout tab |
| `04-analytics-pro-buttons.yaml` | `69.124s` | `33`–`41` | Free Pro gate card, `Epley`/`Brzycki`/`Lombardi` 1RM formulas, featured exercise switching, Pro unlock, Mesocycle `Next Wk` (`Week 3/6`), `Edit` block (`8` weeks -> `Week 3/8`), native PDF report share sheet, Weekly Muscle Symmetry heatmap, AI Mesocycle & Deload Coach targets |
| `05-settings-subscription-buttons.yaml` | `206.400s` | `42`–`58` | FOSS quick JSON backup, unit/rest/formula/haptics preferences, Chalk Light / Forged Dark themes, Material You toggle, live per-app Spanish (`es`) switch & restore (`en`), JSON/CSV export, backup import dialog, cache clear confirm, Privacy Policy / Terms / Open-Source Licenses dialogs, Rate/Share/Feedback actions, Pro preview tier toggle, AES-256-GCM encrypted backup (`IRONRACK_AES256GCM_V1:`), Subscription Pro & downgrade flow |

---

## 3. 13-Language Visual & RTL Audit (26 Screenshots)

Every supported locale (`en`, `es`, `pt-BR`, `fr`, `de`, `it`, `ja`, `ko`, `zh-CN`, `hi`, `id`, `tr`, `ar`) was verified at full resolution on API 33 (`*_01_home.png` and `*_02_settings.png`):

| Locale | Tag | Layout / RTL | Bottom Nav & Cards | Status |
|---|---|---|---|---|
| English | `en` | LTR | Crisp, zero clipping | Pass |
| Spanish | `es` | LTR | `Entreno / Discos / Biblioteca / Progreso / Ajustes` fit cleanly | Pass |
| Portuguese (Brazil) | `pt-BR` | LTR | `Treino / Anilhas / Biblioteca / Progresso / Ajustes` fit cleanly | Pass |
| French | `fr` | LTR | `Séance / Disques / Exercices / Progrès / Réglages` fit cleanly | Pass |
| German | `de` | LTR | Shortened `Analyse` & `Optionen` eliminated bottom-nav ellipsis | Pass |
| Italian | `it` | LTR | Shortened `Opzioni` eliminated bottom-nav ellipsis | Pass |
| Japanese | `ja` | LTR | Shortened `100%オフライン＆ローカル保護` fits single line without orphan `ー` | Pass |
| Korean | `ko` | LTR | Crisp Hangul wrapping and chips | Pass |
| Chinese (Simplified) | `zh-CN` | LTR | Clean hierarchy and single-line nav labels | Pass |
| Hindi | `hi` | LTR | Devanagari glyph spacing and button fit clean | Pass |
| Indonesian | `id` | LTR | Natural terminology (`60d/90d/120d/180d`) and clean layout | Pass |
| Turkish | `tr` | LTR | `%100 ÇEVRİMDIŞI` & `60sn/90sn` chips clean | Pass |
| Arabic | `ar` | **RTL** | Full RTL mirroring (`التمرين`..`الإعدادات` nav, toggle, badges, Arabic numerals `٩٠ ث`) | Pass |

---

## 4. Key Fixes Implemented During Audit

1. **Compose UI & Accessibility / E2E Testability**:
   - Exposed `Modifier.semantics { testTagsAsResourceId = true }` on all `AlertDialog` roots (`SettingsDialogs.kt`, `WorkoutScreen.kt`, `LibraryScreen.kt`, `AnalyticsScreen.kt`, `AuthScreen.kt`) so UIAutomator/Maestro reliably target dialog controls.
   - Added a trailing `btn_clear_library_search` clear icon button on `LibraryScreen`'s search field for reliable 1-tap query clearing.
2. **Localization & Layout Polish**:
   - Escaped deload `%` formatters across all 13 `strings.xml` files and normalized Arabic digits in `LocalizationTest`.
   - Shortened `de` (`Analyse`, `Optionen`) and `it` (`Opzioni`) bottom-nav labels, allowed `SettingsCard` titles `maxLines = 2`, refined `ar` phrasing (`التدريب المرحلي`), and tightened `ja` `settings_foss_header` (`100%オフライン＆ローカル保護`) to prevent orphan character wrapping.
3. **Test Stability & CI Reliability**:
   - Added `close()` lifecycle cleanup on `AppContainer` and `RestTimerController` and invoked it in Robolectric test teardowns.
   - Configured `1536m` test worker heap, `forkEvery = 1L`, `testLogging`, and sequential `testFossDebugUnitTest` / `testPlayDebugUnitTest` execution in `.github/workflows/ci.yml`, plus Room initial-emission wait in `AuthSyncSubscriptionTest.setUp()` and `Locale.getDefault()` save/restore in `LocalizationTest`.
4. **Maestro E2E & Artifact Pipeline**:
   - Updated `.github/scripts/run-maestro-e2e.sh` with `--test-output-dir` screenshot collection, count assertions (`>= 50` button shots, `26` i18n shots), and Pillow contact-sheet generation (`buttons_contact_sheet.png`, `i18n_contact_sheet.png`).
   - Fixed scroll positioning and `"Open-Source Licenses"` assertion across `.maestro/01`–`05`.
