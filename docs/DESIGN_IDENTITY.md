# Design Identity — IronRack (`io.appfactory.ironrack`)

## 1. Archetype & Brand Mood
- **Archetype**: **Forged Iron & Chalkboard Gym** (Tactile Instrument × Industrial Athletic Utility)
- **Brand Mood**: Raw powerlifting rack steel, knurled barbell sleeves, hand-chalked gym slates, and IWF/IPF competition calibrated plate rings. Tactile, zero-clutter, sweat-friendly touch targets (`>= 48.dp`), instant readability under dim gym lighting or bright daylight.

## 2. Color System (Light + Dark)
### Dark Mode (Default Gym Floor — Cast-Iron Graphite)
- `Background / Surface`: `#131518` (Cast-Iron Graphite)
- `Surface Container Low`: `#1A1D22` (Rack Upright Steel)
- `Surface Container`: `#21252C` (Anodized Sleeve Slate)
- `Surface Container High`: `#2A2F38` (Knurled Grip Panel)
- `Primary`: `#EF4444` (Competition 25kg Crimson Red) / `onPrimary`: `#FFFFFF`
- `Primary Container`: `#451417` / `onPrimaryContainer`: `#FFDAD8`
- `Secondary`: `#3B82F6` (Competition 20kg Cobalt Blue) / `onSecondary`: `#FFFFFF`
- `Secondary Container`: `#172B4D` / `onSecondaryContainer`: `#D6E4FF`
- `Tertiary`: `#EAB308` (Competition 15kg Gold) / `onTertiary`: `#1F1600`
- `On Surface`: `#F2F0EB` (Gym Chalk White)
- `On Surface Variant`: `#9CA3AF` (Brushed Steel Muted)
- `Outline / Divider`: `#343A46`

### Light Mode (Chalkboard Linen — Daylight Logbook)
- `Background / Surface`: `#F5F3EE` (Chalk Linen)
- `Surface Container Low`: `#ECE9E1` (Warm Gym Paper)
- `Surface Container`: `#E4E0D5` (Stamped Card Stock)
- `Surface Container High`: `#DAD5C8` (Elevated Slate)
- `Primary`: `#DC2626` (Competition 25kg Crimson) / `onPrimary`: `#FFFFFF`
- `Primary Container`: `#FEE2E2` / `onPrimaryContainer`: `#7F1D1D`
- `Secondary`: `#2563EB` (Competition 20kg Cobalt) / `onSecondary`: `#FFFFFF`
- `Secondary Container`: `#DBEAFE` / `onSecondaryContainer`: `#1E3A8A`
- `Tertiary`: `#B45309` (Calibrated Brass/Gold, 4.5:1+ AA on linen) / `onTertiary`: `#FFFFFF`
- `On Surface`: `#131518` (Cast-Iron Ink)
- `On Surface Variant`: `#4B5563` (Graphite Secondary)
- `Outline / Divider`: `#C8C3B6`

### Competition Calibrated Plate Semantic Tokens
- `25 kg / 55 lb`: `#DC2626` (Crimson)
- `20 kg / 45 lb`: `#2563EB` (Cobalt)
- `15 kg / 35 lb`: `#EAB308` (Gold)
- `10 kg / 25 lb`: `#16A34A` (Emerald)
- `5 kg / 10 lb`: `#E5E7EB` (Chalk White, dark border)
- `2.5 kg / 5 lb`: `#1F2937` (Cast Iron Black)
- `1.25 kg / 2.5 lb`: `#9CA3AF` (Chrome Silver)

### Dynamic Color Strategy
- Material You dynamic color is exposed as an **optional toggle** in Settings (`default = false`) so IronRack's Forged Iron & Competition Plate identity is unmistakable out of the box.

## 3. Typography Pairing (100% Bundled SIL OFL Fonts)
- **Display & Section Headers**: `Barlow Condensed` (`Medium`, `SemiBold`, `Bold`) — condensed industrial gym scoreboard presence for exercise titles, PR banners, and screen headers.
- **Body & Controls**: `IBM Plex Sans` (`Regular`, `Medium`, `SemiBold`, `Bold`) — crisp technical legibility for notes, muscle tags, and settings.
- **Tabular Weights, Timers & Telemetry**: `JetBrains Mono` (`Regular`, `Medium`) with `fontFeatureSettings = "tnum"` so weight increments, 1RM estimates, RPE, and live rest-timer countdowns never jitter horizontally.

## 4. Signature Interactive Canvas & Haptics
- **Interactive Barbell Plate-Loading Sleeve Canvas (`BarbellSleeveCanvas.kt`)**:
  - Draws a precision knurled steel barbell shaft, shoulder collar, sleeve, and color-coded competition plates scaled proportionally by diameter and thickness (25kg/45lb tallest, fractional plates compact), with collar clips and per-side weight badges.
  - Supports tapping plates in the inventory strip to add/remove or dragging/stepping target weight with `HapticFeedbackType.TextHandleMove` ticks and `HapticFeedbackType.LongPress` on new PR detection.
- **Muscle-Group Weekly Volume Symmetry Heatmap Canvas (`VolumeHeatmapCanvas.kt`)**:
  - Visual bar/radar-grid symmetry breakdown across Push, Pull, Quads, Posterior Chain, Shoulders, Arms, and Core with target MEV/MAV/MRV zone markers.

## 5. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`IronRackGlanceWidget`)**: Displays Next Scheduled Workout + Weekly Tonnage (`kg`/`lb`) with 1-tap `Start Workout` and `Plate Calc` buttons.
2. **Quick Settings Tile (`QuickRestTimerTileService`)**: 1-tap `Quick 90s Rest` from the Android Quick Settings shade that launches the live rest timer countdown.
3. **Foreground Notification Live Rest-Timer Countdown (`RestTimerNotificationController` + `RestTimerActionReceiver`)**: Shows active countdown with inline `+30s` and `Skip` notification actions.
4. **Static App Shortcuts (`shortcuts.xml`)**: Direct launch into Log Workout, Plate Calculator, and Quick 90s Rest Timer.

## 6. Accessibility, Rotation & Font-Scale Resilience
- Edge-to-edge (`enableEdgeToEdge()`) with proper `WindowInsets` on every screen and bottom sheet.
- All interactive controls meet `>= 48.dp` minimum touch targets with explicit `contentDescription` and stable `Modifier.testTag(...)` hooks.
- Every single-line header, chip, metric, and list item uses `maxLines` + `TextOverflow.Ellipsis` or `FlowRow` wrapping so `1.5x` system font scaling and landscape rotation never clip or overlap.
- Instant first-run value: launches straight into the Workout Hub with a dismissible 1-card Quick Start Banner (no multi-page onboarding carousel, zero sign-up wall).
