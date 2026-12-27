# RidgePitch — Calcolatore di pendenza tetti, pacchi tegole e ventilazione IRC

**RidgePitch** (`com.northfield.ridgepitch`) è un'applicazione Android commerciale per coperturisti, offline-first, sviluppata con Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8 e Firebase AI Logic (`gemini-2.5-flash`).

## Caratteristiche principali
- **Goniometro interattivo e telaio poligonale falde (`2/12`–`18/12`):** Moltiplicatore di pendenza in tempo reale $\sqrt{1 + (\text{rise}/12)^2}$, scatti tattili a mezzo punto, geometrie timpano, padiglione, mansarda e valle, con preset rapidi.
- **Reticolo ottico CameraX e Quick Settings Tile:** Punta le pendenze del tetto direttamente dal vialetto usando CameraX e l'accelerometro del dispositivo (`SightPitchTileService`).
- **Computo metrico completo (100% Gratis e Offline):** Square di copertura, pacchi di tegole laminate / 3-tab / designer, colmi, membrana ghiaccio e acqua, sottofondo sintetico, gocciolatoi, lamiere valle, strisce di partenza e chiodi.
- **Bilanciamento ventilazione NFA IRC R806.2 1:150 / 1:300:** Controllo in tempo reale tra sfiati di colmo e prese d'aria in gronda.
- **Esportazione ordini per distributori:** Fogli di prelievo in formato testo immediato ed esportazioni CSV sicure.
- **Strumenti Pro (Play Billing v8):** Parser IA Gemini 2.5 Flash per foto aeree, tariffe regionali e di rimozione, preventivi PDF professionali (Buono/Migliore/Top), analisi dei margini e sync cloud opzionale tramite Firebase Firestore.
