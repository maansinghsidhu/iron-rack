package io.appfactory.ironrack.ui.screens

object IronRackLegalCopy {
    val privacyPolicySections: List<Pair<String, String>> =
        listOf(
            "Offline-First Storage" to
                "All workouts, sets, personal records, custom exercises, and preferences are stored " +
                "locally on your device using Android Room and DataStore. Core training features " +
                "require zero internet connection.",
            "Optional Cloud Account & Sync" to
                "In the Google Play build, you may optionally sign in with Google or Email/Password " +
                "to back up your workouts. Backups are encrypted in transit and stored in an isolated " +
                "IronRack database scoped strictly to your user ID. The FOSS build makes zero " +
                "network calls.",
            "Data Deletion & Control" to
                "You can export your complete logbook to JSON or CSV at any time. To permanently " +
                "erase your cloud account and synced backups, open Settings -> Account -> Delete " +
                "Account.",
            "Zero Ads & Zero Trackers" to
                "IronRack contains zero third-party ad networks, zero behavioral analytics SDKs, " +
                "and never sells or shares your training data.",
        )

    val termsOfServiceSections: List<Pair<String, String>> =
        listOf(
            "Fitness & Training Disclaimer" to
                "IronRack is a workout log, barbell plate calculator, and progressive overload " +
                "utility. Recommendations, estimated 1RM metrics, and AI coaching tips are " +
                "informational only and do not constitute medical or coaching advice. Lift within " +
                "your capabilities and verify plate loads before lifting.",
            "Local Backups & Data Responsibility" to
                "When using IronRack offline without Cloud Sync, your workout history resides " +
                "solely on your device. Export periodic JSON or encrypted backups before " +
                "uninstalling or switching devices.",
            "Optional Pro Subscriptions" to
                "IronRack Pro unlocks advanced periodization, symmetry analytics, warm-up " +
                "ramps, PDF reports, and encrypted backups. Subscriptions billed through Google Play " +
                "can be managed or cancelled anytime in Google Play Subscriptions.",
        )

    val openSourceLicenses: List<Pair<String, String>> =
        listOf(
            "Kotlin & Coroutines" to "Apache License 2.0 — JetBrains & Kotlin contributors.",
            "AndroidX, Jetpack Compose & Material 3" to
                "Apache License 2.0 — The Android Open Source Project (Room, DataStore, Glance).",
            "Kotlinx Serialization" to "Apache License 2.0 — JetBrains.",
            "Barlow Condensed, IBM Plex Sans & JetBrains Mono" to
                "SIL Open Font License 1.1 (OFL) — Bundled locally in app resources.",
        )
}
