# Design Identity — RidgePitch (`com.northfield.ridgepitch`)

## 1. Visual Archetype: High-Altitude Slate & Copper Roofing
RidgePitch is built as a **CameraX Live HUD Workbench** inspired by architectural slate blueprints, oxidized copper flashing, and machined pitch-gauge instruments. Every readout is high-contrast for bright outdoor roof/driveway inspection and low-glare for evening bid review.

## 2. Verified Brand Palette (`>= 4.5:1` WCAG Contrast)
- **Light Mode:**
  - `Surface`: `#F6F4F0` (Warm Limestone Chalkboard)
  - `SurfaceVariant`: `#EAE5DC`
  - `SurfaceContainerHigh`: `#FFFFFF`
  - `OnSurface`: `#18191C` (15.8:1 on `#F6F4F0`)
  - `OnSurfaceVariant`: `#4A4D52` (7.5:1 on `#F6F4F0`)
  - `Primary`: `#B33B22` (Deep Oxidized Copper for accessible text/icons on `#F6F4F0`: 5.14:1; `#C84B31` Copper Accent on white cards & button fills with `#FFFFFF` text: 4.66:1)
  - `PrimaryContainer`: `#FBE4DE` (`OnPrimaryContainer`: `#691B0C`, 9.2:1)
  - `Secondary`: `#2D6A4F` (Standing-Seam Pine, 5.80:1 on `#F6F4F0`; `#FFFFFF` on `#2D6A4F`: 6.40:1)
  - `SecondaryContainer`: `#D8EDE2` (`OnSecondaryContainer`: `#123827`, 9.8:1)
  - `Tertiary`: `#2B4C65` (Slate Steel, 7.8:1 on `#F6F4F0`)
- **Dark Mode:**
  - `Surface`: `#141518` (Wet Architectural Slate)
  - `SurfaceVariant`: `#1E2127`
  - `SurfaceContainerHigh`: `#242830`
  - `OnSurface`: `#F2EFE9` (15.6:1 on `#141518`)
  - `OnSurfaceVariant`: `#B8BCC4` (9.2:1 on `#141518`)
  - `Primary`: `#EF7459` (Sunlit Copper, 5.6:1 on `#141518`)
  - `PrimaryContainer`: `#5C1D10` (`OnPrimaryContainer`: `#FFDAD2`)
  - `Secondary`: `#52B788` (Bright Pine Balance, 6.5:1 on `#141518`)
  - `SecondaryContainer`: `#183D2C` (`OnSecondaryContainer`: `#C7F0DB`)
  - `Tertiary`: `#7EB2D6` (Blueprint Slate Blue, 7.3:1 on `#141518`)
- **Material You Dynamic Color:** Optional toggle in **Sync & Pro** (default **OFF** so the signature High-Altitude Slate & Copper palette leads on launch).

## 3. Expressive Typography Pairing (`res/font/`)
- **Display & Architectural Section Headers:** `Barlow Condensed` (`Bold` / `SemiBold`) — crisp structural authority with tight vertical efficiency for outdoor HUDs.
- **Numeric Metrics, Pitch Factors & Money:** `JetBrains Mono` (`Medium` / `Bold`) with `fontFeatureSettings = "tnum"` across all pitch ratios (`6/12`), multipliers (`1.118x`), squares, bundle counts, NFA sq-in balances, and pricing lines.
- **150% `fontScale` Resilience:** Flexible multi-line wrapping (`maxLines >= 2`), scrollable containers, and responsive segmented HUD tabs prevent clipping at 1.5x system font scale.

## 4. Signature Interactive Canvas & Haptics
- **Interactive Roof Pitch Protractor & Facet Polygon Canvas:**
  - Drag or scrub pitch smoothly from `2/12` (`9.5°`) to `18/12` (`56.3°`), triggering `HapticFeedbackType.TextHandleMove` ticks on half-pitch detents.
  - Real-time vector roof cross-section & facet polygon rendered with slope angle arc, pitch-factor multiplier (`sqrt(1 + (rise/12)^2)`), and live eave/ridge/valley color-coding.
  - Optional **CameraX Driveway Optical Pitch Reticle** overlay fused with device accelerometer slope angle (`Sensor.TYPE_GRAVITY` / `TYPE_ACCELEROMETER`) so contractors can sight a gable edge from the street and tap **Lock Sighted Pitch**.

## 5. Native Android Superpowers
1. **Quick Settings Tile (`SightPitchTileService`):** "Sight Roof Pitch" tile launches directly into the CameraX optical pitch-angle reticle fused with accelerometer orientation.
2. **App Shortcuts (`shortcuts.xml`):** Direct deep links to Sight Roof Pitch & New Gable Takeoff.
3. **Jetpack Glance Widget (`RidgePitchGlanceWidget`):** Live home-screen slate card displaying active roof pitch, multiplier, gross squares, and bundle count.
