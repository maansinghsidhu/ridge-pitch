# RidgePitch (`ridge-pitch`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #33 of 150 (Wave 2 · Position #3/30)
- **Package ID:** `com.northfield.ridgepitch`
- **Google Play Title (`<= 30` chars):** `RidgePitch: Roofing Estimator`
- **Cluster & Pillar:** `A2` — Civil, Exterior, Concrete, Framing, Roofing & Landscape Contractors (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **95/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `ridge-pitch-c6rdu`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `ridge-pitch`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Shingle bundle, pitch factor, flashing & ridge-vent roofing estimator.
- **Competitor Gap Verified:** Roofing apps on Google Play routinely bait contractors with 'Free' listings then block pitch-to-square conversions, valley flashing, or PDF quotes behind steep monthly subscriptions ($15-$40+/mo) or force account registration before calculating a single gable roof. RidgePitch delivers full offline pitch-factor, bundle, underlayment, and NFA ridge-vent math upfront with optional CameraX driveway pitch sighting.
- **Primary ASO Keyword:** `roofing calculator`
- **Secondary ASO Keywords:** `roof pitch calculator`, `shingle bundle estimator`, `roofing bid app`, `ridge vent calculator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **CameraX Live HUD Workbench**
- **Design Archetype:** High-Altitude Slate & Copper Roofing
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F6F4F0` · Dark Surface: `#141518`
  - Primary Accent: `#C84B31` · Secondary Accent: `#2D6A4F`
- **Typography Pairing:** Barlow Condensed + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Roof Pitch Protractor & Facet Polygon Canvas with live 2/12-18/12 angle scrubbing, pitch multiplier readout, and optional CameraX optical reticle overlay
- **Native Android Superpower:** Quick Settings Tile (Sight Roof Pitch) launching a CameraX live optical pitch-angle reticle fused with accelerometer orientation so roofers can sight gable slope from the driveway
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Computes true sloped surface area from horizontal footprint via pitch multiplier sqrt(1 + (rise/12)^2) across gable, hip, gambrel, and intersecting valley facets; roofing squares (100 sq ft/sq) converted to 3-tab or architectural laminate shingle bundles (3 bundles/sq) plus hip/ridge cap bundles; ice-and-water eave/valley rolls, synthetic underlayment rolls (net overlap), 10-ft drip edge sticks, W-valley flashing, starter strip, coil nails, and IRC 1:150/1:300 Net Free Area (NFA) ridge-vent vs soffit intake balance.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline roof pitch multiplier, shingle bundle, underlayment, flashing, and NFA ridge-vent calculator with zero login or ads
- Interactive Roof Pitch Protractor & Facet Polygon Canvas (2/12 to 18/12) with optional CameraX driveway pitch reticle
- Automatic hip/gable/valley waste adjustment and eave/rake drip-edge linear footage calculation
- Instant plain-text & CSV roofing material order export for distributor counter pickup

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`ridgepitch_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`ridgepitch_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`ridgepitch_pro_lifetime`): `$69.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) aerial roof screenshot & shingle wrapper spec parser via Photo Picker
- Multi-device cloud sync & estimator backup via Firebase Auth (Google Sign-In + Identity Platform) and Named Cloud Firestore DB
- Branded client-ready PDF roofing proposal with good/better/best shingle tier comparison and tear-off disposal lines
- Unlimited saved roof inspections, custom regional tear-off/labor square rates, and pitch-vs-cost margin analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Aerial Roof & Shingle Spec Parser via Firebase AI Logic (gemini-2.5-flash): pick an aerial roof screenshot or manufacturer shingle wrapper photo via Photo Picker to classify roof facet complexity, estimate valley/hip multipliers, and import shingle exposure/bundle specs into JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/roof_estimates`, `users/{uid}/roof_estimates/{estimateId}/facets`, `users/{uid}/shingle_catalog_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-gable-hip-roof-takeoff.yaml`
- `.maestro/02-ridge-vent-nfa-balance.yaml`
- `.maestro/03-pro-pdf-roof-proposal.yaml`
