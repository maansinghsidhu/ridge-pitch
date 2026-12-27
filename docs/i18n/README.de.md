# RidgePitch — Dachneigung, Schindelpakete & NFA-Firstlüftungskalkulator

**RidgePitch** (`com.northfield.ridgepitch`) ist eine kommerzielle Offline-First-Android-Dachdeckersoftware, entwickelt mit Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8 und Firebase AI Logic (`gemini-2.5-flash`).

## Hauptfunktionen
- **Interaktiver Dachneigungs-Winkelmesser & Flächenpolygon-Canvas (`2/12`–`18/12`):** Live-Neigungsmultiplikator $\sqrt{1 + (\text{rise}/12)^2}$, haptische Halbschritt-Raster, Sattel-, Walm-, Mansard- und Kehlengeometrie sowie Schnell-Dachvorlagen.
- **CameraX Optisches Neigungs-Fadenkreuz & Quick Settings Tile:** Dachneigungen direkt von der Einfahrt aus anvisieren mittels CameraX und Beschleunigungssensor (`SightPitchTileService`).
- **Vollständiges Material-Aufmaß (100% Gratis & Offline):** Quadratmeter, Laminat- / 3-Tab- / Designer-Schindelpakete, Grat- und Firstkappen, Eis- und Wassersperre, synthetische Unterlage, Traufbleche, W-Kehlbleche, Anfangsstreifen und Coilnägel.
- **IRC R806.2 1:150 / 1:300 NFA Belüftungsabgleich:** Echtzeit-Vergleich zwischen Firstlüftung und Traufzulüftung.
- **Distributor-Bestellexport:** Sofortige Text-Lieferscheine und formelsichere CSV-Exporte.
- **Pro-Werkzeuge (Play Billing v8):** Gemini 2.5 Flash KI-Luftbildparser, regionale Lohn- und Abrisskosten, kundenfertige PDF-Anbote (Gut/Besser/Best), Margenanalysen und optionaler Cloud-Sync über Firebase Firestore.
