# IronRack — Complete Button, Feature & Screen Audit Matrix

**App**: IronRack (`io.appfactory.ironrack` FOSS / `com.ironrack` Play)
**Audit Date**: 2026-12-06
**Branch**: `feat/deep-qa-button-i18n-audit`

---

## 1. Global Navigation & Persistent Chrome

| Screen / Component | Control / Element | `testTag` / Identifier | Expected Real Function | Code Status |
|---|---|---|---|---|
| Bottom Nav Bar | Lift Tab | `tab_workout` | Navigates to `WorkoutScreen` (`IronRackTab.WORKOUT`) & clears overlay | Verified |
| Bottom Nav Bar | Plates Tab | `tab_plates` | Navigates to `PlateCalculatorScreen` (`IronRackTab.PLATES`) | Verified |
| Bottom Nav Bar | Library Tab | `tab_library` | Navigates to `LibraryScreen` (`IronRackTab.LIBRARY`) | Verified |
| Bottom Nav Bar | Progress Tab | `tab_progress` | Navigates to `AnalyticsScreen` (`IronRackTab.PROGRESS`) | Verified |
| Bottom Nav Bar | Settings Tab | `tab_settings` | Navigates to `SettingsScreen` (`IronRackTab.SETTINGS`) | Verified |
| Persistent Banner | Rest Timer `+30s` | `rest_timer_add_30` | Adds +30s to active rest countdown & updates notification | Verified |
| Persistent Banner | Rest Timer `Skip` | `rest_timer_skip` | Stops rest countdown & dismisses banner + notification | Verified |

---

## 2. WorkoutScreen (`workout_screen`)

| Component / Dialog | Control / Element | `testTag` / Identifier | Expected Real Function | Code Status |
|---|---|---|---|---|
| First-Run Onboarding | `First Lift` | `btn_onboarding_first_lift` | Starts empty `Freestyle Iron Session` draft (`StartEmptyWorkout`) | Verified |
| First-Run Onboarding | `Demo Log` | `btn_onboarding_demo_log` | Populates sample sessions in Room DB & dismisses onboarding | Verified |
| First-Run Onboarding | `Dismiss` | `btn_onboarding_dismiss` | Persists `onboardingDismissed = true` in DataStore | Verified |
| Quick Action Row | `Start Workout` | `btn_start_empty_workout` | Creates active workout draft with Barbell Bench Press starter set | Verified |
| Quick Action Row | `90s` Quick Rest | `btn_quick_rest` | Starts rest timer banner for `preferences.defaultRestSeconds` | Verified |
| Routine Cards (×6) | `Start` (`ppl_push`..`full_body_5x5`) | `btn_start_routine_<id>` | Starts active workout draft pre-loaded with routine exercises & sets | Verified |
| Recent Sessions Header | `Load Demo Log` | `btn_load_sample_data` | Loads sample training sessions into Room DB (shown when 0 sessions) | Verified |
| Completed Session Card | Delete Session Icon | `btn_delete_session_<id>` | Opens delete confirmation dialog for that session | Verified |
| Delete Session Dialog | `Delete` / `Cancel` | `btn_confirm_delete_session` / `btn_cancel_delete_session` | Deletes session from Room DB or dismisses dialog | Verified |
| Active Workout Card | `Cancel` (Discard) | `btn_discard_workout` | Opens discard confirmation dialog | Verified |
| Discard Workout Dialog | `Discard` / `Keep Lifting` | `btn_confirm_discard` / `btn_keep_lifting` | Discards active draft or keeps active workout open | Verified |
| Active Exercise Block | `+ Set` | `btn_add_set_<exerciseId>` | Appends new set copying previous weight/reps/RPE | Verified |
| Active Set Row | Weight & Reps Inputs | `input_weight_<exId>_<num>`, `input_reps_<exId>_<num>` | Updates set weight (locale decimal `.` / `,`) & reps and recomputes live est 1RM | Verified |
| Active Set Row | Complete Set Check | `btn_complete_set_<num>` | Toggles set completion & auto-starts rest timer | Verified |
| Active Set Row | Remove Set Trash | `btn_remove_set_<num>` | Removes set from draft (shown when >1 set in group) | Verified |
| Active Workout Card | Session Notes | `input_workout_notes` | Updates draft notes persisted in `SavedStateHandle` | Verified |
| Active Workout Card | `Add Lift` | `btn_add_exercise_to_workout` | Opens `ExercisePickerDialog` | Verified |
| Active Workout Card | `Finish Workout` | `btn_finish_workout` | Saves completed sets to Room DB, detects PRs, refreshes Glance widget | Verified |
| Exercise Picker Dialog | Search + Exercise Row + Close | `input_picker_search`, `picker_item_<id>`, `btn_picker_close` | Filters 120+ exercises (localized & English) and adds selected lift to draft | Verified |

---

## 3. PlateCalculatorScreen (`plate_calculator_screen`)

| Component | Control / Element | `testTag` / Identifier | Expected Real Function | Code Status |
|---|---|---|---|---|
| Header | `KG` / `LB` Unit Chips | `chip_unit_kg`, `chip_unit_lb` | Switches weight unit, updates bar/target defaults & canvas plates | Verified |
| Target Load Controls | `-10/-25`, `-2.5/-5`, `+2.5/+5`, `+10/+25` | `btn_plate_minus_big`, `btn_plate_minus_small`, `btn_plate_plus_small`, `btn_plate_plus_big` | Steps target barbell weight & redraws IWF/IPF color-coded sleeve plates | Verified |
| Target Presets | `60/100/140/180 kg` (or LB) | `chip_preset_<weight>` | Sets exact target weight & updates plate pills | Verified |
| Bar & Collars | Bar Weight Chips (`20/15/10 kg`) | `chip_bar_<weight>` | Persists bar weight preference & recalculates sleeve plates | Verified |
| Bar & Collars | `Comp Collars (+5kg)` | `chip_collars` | Toggles 2.5 kg / 5 lb per-side competition collars & draws gold collars | Verified |
| Quick Rest Timer | `60s`, `90s`, `120s`, `180s` | `btn_rest_60s` .. `btn_rest_180s` | Starts rest timer banner & notification for selected duration | Verified |
| Warm-Up & Inventory (Free) | `Explore IronRack Pro` | `btn_unlock_pro_from_plates` | Opens `SubscriptionScreen` overlay | Verified |
| Warm-Up & Inventory (Pro) | Plate Pair `-` / `+` | `btn_inv_minus_<weight>`, `btn_inv_plus_<weight>` | Adjusts home gym available pairs (`0..12`), persisted in DataStore, recalculates load | Verified |

---

## 4. LibraryScreen (`library_screen`)

| Component / Dialog | Control / Element | `testTag` / Identifier | Expected Real Function | Code Status |
|---|---|---|---|---|
| Header | `+ Custom Lift` | `btn_add_custom_exercise` | Opens `AddCustomExerciseDialog` | Verified |
| Header | `+ Custom Routine` | `btn_add_custom_routine` | Opens `AddCustomRoutineDialog` | Verified |
| Search Bar | Search Input & Clear Button | `input_library_search`, `btn_clear_library_search` | Filters 120+ exercises by localized name, English name, or equipment; 1-tap clears query | Verified |
| Muscle Filter Strip | `All` + 12 Muscle Chips | `chip_muscle_all`, `chip_muscle_<name>` | Filters exercise list by primary muscle group | Verified |
| Exercise Card | `+ Add` (when active workout) | `btn_library_add_<id>` | Adds exercise directly into current active workout draft | Verified |
| New Custom Exercise Dialog | Name, Muscle chips, Equip chips, Cues, Save, Cancel | `input_custom_exercise_name`, `chip_custom_muscle_*`, `chip_custom_equip_*`, `input_custom_exercise_cues`, `btn_save_custom_exercise`, `btn_cancel_custom_exercise` | Saves custom exercise to Room DB & updates Library count; scrollable to avoid clipping | Fixed & Verified |
| New Custom Routine Dialog | Name, Desc, Sets/Reps chips, Lift search/checkboxes, Create, Cancel | `input_custom_routine_name`, `input_custom_routine_desc`, `chip_routine_sets`, `chip_routine_reps`, `input_custom_routine_filter`, `btn_save_custom_routine`, `btn_cancel_custom_routine` | Saves custom routine to Room DB & displays it on WorkoutScreen | Verified |

---

## 5. AnalyticsScreen (`analytics_screen`)

| Component / Dialog | Control / Element | `testTag` / Identifier | Expected Real Function | Code Status |
|---|---|---|---|---|
| Header | 1RM Formula Chips (`Epley`, `Brzycki`, `Lombardi`) | `chip_formula_epley`, `chip_formula_brzycki`, `chip_formula_lombardi` | Persists 1RM formula & recalculates chart est. 1RM | Verified |
| Header | Featured Lift Chips (×5) | `chip_analytics_ex_<id>` | Switches exercise progress chart data series | Verified |
| Pro Gate (Free) | `Explore IronRack Pro` | `btn_unlock_pro_analytics` | Opens `SubscriptionScreen` overlay | Verified |
| Mesocycle Planner (Pro) | `Next Wk` | `btn_advance_mesocycle_week` | Advances mesocycle week (`1..weeksCount`) & persists in Room | Verified |
| Mesocycle Planner (Pro) | `Edit` | `btn_edit_mesocycle` | Opens `EditMesocycleDialog` | Verified |
| Edit Mesocycle Dialog | Name, Weeks chips (`4/6/8/12`), Increment, Save | `input_meso_name`, `chip_meso_weeks_<w>`, `input_meso_increment`, `btn_save_mesocycle` | Saves custom mesocycle plan & regenerates week targets | Verified |
| Mesocycle Planner (Pro) | `PDF` | `btn_export_pdf_report` | Generates native Android `PdfDocument` report & triggers FileProvider share sheet | Verified |
| AI Mesocycle Coach (Pro) | `Analyze My Block` | `btn_run_ai_coach` | Runs local Heuristic / Play Gemini coach & displays localized targets | Fixed & Verified |

---

## 6. SettingsScreen, Language Picker, Auth & Subscription Overlays

| Component / Dialog | Control / Element | `testTag` / Identifier | Expected Real Function | Code Status |
|---|---|---|---|---|
| FOSS Vault (FOSS) | `Quick Local Backup` | `btn_foss_local_backup` | Exports JSON backup & displays export preview + Share button | Verified |
| Play Cloud Account (Play) | `Sign In / Sync`, `Sync Now`, `Restore`, `Sign Out`, `Delete Account`, `Deletion Portal` | `btn_open_auth`, `btn_sync_now`, `btn_restore_cloud`, `btn_logout`, `btn_delete_account`, `btn_account_deletion_portal` | Opens Auth overlay, syncs/restores Firestore backup, handles 2-step delete + reauth | Verified |
| Subscription Summary | `Compare Plans` / `Manage Plan` | `btn_open_subscription` | Opens `SubscriptionScreen` overlay | Verified |
| Training Preferences | Unit chips (`KG`/`LB`), Rest chips (`60s..180s`), Formula chips, Haptics switch | `chip_settings_unit_*`, `chip_settings_rest_*`, `chip_settings_formula_*`, `switch_haptics` | Persists all training preferences to DataStore | Verified |
| Appearance | Theme chips (`System`, `Forged Dark`, `Chalk Light`), Dynamic Color switch | `chip_theme_*`, `switch_dynamic_color` | Switches light/dark/system & Material You dynamic color immediately | Verified |
| Language Picker | Language Card + 14 Radio Options (`System` + 13 locales) | `settings_language_card`, `lang_option_<tag>` | Switches per-app locale via `LocaleManager` / configuration wrapper | Verified |
| Data & Privacy | `Export JSON`, `Export CSV`, `Import Backup`, `Clear Cache` | `btn_export_json`, `btn_export_csv`, `btn_import_backup`, `btn_clear_cache` | Generates JSON/CSV export, opens Import dialog (`btn_pick_import_file`, `input_import_backup`, `btn_confirm_import`), clears cache (`btn_confirm_clear_cache`) | Verified |
| Encrypted Vault (Pro) | Passphrase input + `Encrypt & Export Vault` + `Share Export File` | `input_backup_passphrase`, `btn_export_encrypted`, `btn_share_last_export` | Encrypts payload with AES-256-GCM (`IRONRACK_AES256GCM_V1:`) & shares via FileProvider | Verified |
| Legal Dialogs | `Privacy Policy`, `Terms of Service`, `Open Source Licenses` | `btn_privacy_policy`, `btn_terms_of_service`, `btn_open_licenses` | Opens scrollable localized legal dialogs with external links | Verified |
| About & Growth | `Rate IronRack`, `Share IronRack`, `Send Feedback` | `btn_rate_app`, `btn_share_app`, `btn_send_feedback` | Launches Play Store / Share Sheet / mailto intent with graceful fallback notice | Verified |
| Developer Preview | Expand Toggle + `Free Core` / `IronRack Pro` | `developer_preview_toggle`, `tier_switch_free`, `tier_switch_pro` | Switches `EntitlementRepository` between Free and Pro in real time | Verified |
| Subscription Screen | Back, Plan Cards (Play), Upgrade/Enable Pro, Return to Free, Legal links | `btn_subscription_back`, `plan_monthly/yearly/lifetime`, `btn_subscription_upgrade`, `btn_subscription_downgrade`, `btn_sub_terms`, `btn_sub_privacy` | Updates `AppTier`, opens terms/privacy dialogs, closes overlay | Verified |

---

## 7. Native Android Superpowers

| Feature | Entry Point | Expected Real Function | Code Status |
|---|---|---|---|
| Jetpack Glance Home Widget | `IronRackWidgetReceiver` / `IronRackGlanceWidget` | Displays weekly tonnage, sessions count, next routine; `Start Lift` & `Plate Calc` deep-link buttons | Verified |
| Quick Settings Tile | `QuickRestTimerTileService` | 1-tap `90s Rest` tile launches `MainActivity` with `ACTION_QUICK_REST_TIMER` | Verified |
| Static App Shortcuts | `shortcuts.xml` (`ACTION_START_WORKOUT`, `ACTION_OPEN_PLATE_CALC`, `ACTION_QUICK_REST_TIMER`) | Deep-links into empty workout, plate calculator, or 90s rest timer | Verified |
| Notification Inline Actions | `RestTimerController` + `RestTimerActionReceiver` | Ongoing rest countdown notification with `+30s` and `Skip` BroadcastReceiver actions | Verified |
