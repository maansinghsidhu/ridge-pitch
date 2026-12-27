# RidgePitch — Roofing Pitch, Shingle Bundle & NFA Ridge-Vent Estimator

**RidgePitch** (`com.northfield.ridgepitch`) is an offline-first commercial Android roofing estimator built with Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8, and Firebase AI Logic (`gemini-2.5-flash`).

## Core Capabilities
- **Interactive Roof Pitch Protractor & Facet Polygon Canvas (`2/12`–`18/12`):** Live pitch multiplier $\sqrt{1 + (\text{rise}/12)^2}$, half-pitch haptic detents, gable/hip/gambrel/valley/shed geometry, and quick roof presets.
- **CameraX Driveway Optical Pitch Reticle & Quick Settings Tile:** Sight gable roof slopes from the driveway using CameraX fused with device accelerometer tilt (`SightPitchTileService`).
- **Complete Material Takeoff (100% Free & Offline):** Roofing squares, architectural/3-tab/designer shingle bundles, hip & ridge cap bundles, ice-and-water shield rolls, synthetic underlayment rolls, 10-ft drip edge sticks, W-valley flashing, starter strip, and coil nails.
- **IRC R806.2 1:150 / 1:300 NFA Ventilation Balance:** Real-time ridge-vent exhaust vs soffit intake balance check.
- **Distributor Order Export:** Instant plain-text pickup sheets and formula-safe CSV exports.
- **Pro Tools (Play Billing v8):** Gemini 2.5 Flash aerial roof & shingle wrapper photo parser, regional tear-off/labor pricing, Good/Better/Best branded PDF proposals, pitch-vs-margin analytics, and optional multi-tenant Cloud Firestore sync.

## Build & Verification
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest --no-daemon
./gradlew assembleRelease --no-daemon
```
