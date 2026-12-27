# Privacy Policy — RidgePitch

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Registered Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Privacy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. Offline-First Architecture & Local Data
RidgePitch stores your roof inspections, facet dimensions, shingle presets, and regional labor rates locally on your device using Android Room and DataStore. Core roof pitch, shingle bundle, and ventilation calculations work completely offline with zero account registration.

## 2. Camera Permission
The optional `CAMERA` permission is used strictly on-device for the CameraX optical pitch-angle reticle when sighting roof slopes from the driveway. Camera frames are never recorded, stored, or transmitted.

## 3. Optional Pro Cloud Features
- **Google Sign-In & Cloud Firestore Sync (Optional):** If you choose to sign in with Google to back up estimates across devices, your estimates and preferences are stored under your tenant-scoped user ID (`Users/{uid}`) in Cloud Firestore (`fleet-03-maani` / `ridge-pitch`).
- **Firebase AI Logic (Optional Pro Feature):** When you select a photo in the AI Roof & Shingle Parser, that image is sent over encrypted HTTPS to Gemini 2.5 Flash via Firebase AI Logic solely to extract roof pitch and shingle wrapper specifications.
- **Google Play Billing:** Subscriptions and lifetime purchases are processed directly by Google Play. Northfield Software LTD does not collect or store payment card details.

## 4. Data Retention & Deletion
You can delete any saved inspection in-app, sign out at any time, or request full cloud account deletion by emailing `maanindersinghsidhu@gmail.com`.
