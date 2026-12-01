# IronRack (`io.appfactory.ironrack`) — Product & Engineering Spec

- **Slug**: `iron-rack`
- **Cluster**: Fitness, Strength & Progressive Overload
- **Tagline**: Offline gym workout log, progressive overload tracker & visual barbell plate calculator with zero subscriptions.
- **Primary ASO Keyword**: `offline gym workout tracker no subscription`
- **Secondary ASO Keywords**: `strong app alternative free offline`, `barbell plate calculator kg lb`, `weightlifting log progressive overload`, `hevy alternative no account android`

## Design Archetype & Visual Identity
Forged Iron & Chalkboard Gym — raw cast-iron graphite (#131518) / chalk-linen (#F5F3EE) surfaces, competition-plate color accents (25kg crimson #DC2626, 20kg cobalt #2563EB, 15kg gold #EAB308, 10kg emerald #16A34A), condensed industrial Barlow Condensed display paired with JetBrains Mono tabular weight readouts, and an interactive Canvas Barbell Plate-Loading Sleeve Visualizer.

## Native Android Superpower
Glance Widget ('Next Workout & Weekly Tonnage') + Quick Settings Tile ('Quick 90s Rest Timer') + Foreground Notification Live Rest-Timer Countdown with '+30s / Skip' actions.

## Core Hardware / Algorithmic Engine
Pure-Kotlin 1RM Estimator (Epley/Brzycki/Lombardi), greedy barbell plate-loading optimizer (configurable bar weight 20kg/45lb/15kg + available plate inventory + kg/lb conversion), PR & progressive-overload detector, Room DB (exportSchema = true) with 120+ bundled exercises & starter programs (PPL, Upper/Lower, 5x5).

## Free Tier Features (Generous, 100% Offline, Zero Ads)
- Unlimited offline workout logging, custom routines, supersets, RPE/RIR tags & automatic rest timer with zero account or subscription
- Interactive Visual Barbell Plate-Loading Calculator (kg & lb, custom bar weights & collar settings)
- 120+ bundled offline exercises by muscle group plus starter templates (PPL, Upper/Lower, Full Body 5x5)
- Automatic PR detection, estimated 1RM (Epley/Brzycki), and per-exercise volume history charts
- Full JSON & CSV workout history export/import offline

## Pro Tier Features (Local `Free <-> Pro Preview` Toggle via `EntitlementRepository`)
- Multi-Week Mesocycle & Deload Periodization Planner with auto-calculated progressive overload targets
- Muscle-Group Weekly Volume Balance Heatmap & Symmetry Analytics (Sets/Tonnage per muscle group)
- Custom Gym Plate Inventory & Warm-Up Ramp Generator (auto-computes 40/60/75/85% warm-up sets with exact plates)
- Printable Training Block Progress PDF Report & AES-256-GCM Encrypted Local Backup
- AI Mesocycle & Deload Coach (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): analyzes recent volume, RPE, and PR plateaus to recommend next-week weight/rep progressions and deload timing.

## PRO Tier AI Feature (Firebase AI Logic / Gemini in `src/play/`, Offline Heuristic in `src/foss/`)
AI Mesocycle & Deload Coach (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): analyzes recent volume, RPE, and PR plateaus to recommend next-week weight/rep progressions and deload timing.

## Required Maestro E2E Flows
- `.maestro/launch-and-log-workout.yaml`
- `.maestro/plate-calculator-and-rest-timer.yaml`
- `.maestro/pro-preview-and-mesocycle.yaml`
