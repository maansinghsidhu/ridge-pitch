# RidgePitch — Estimateur de Pente de Toiture, Paquets de Bardeaux et Ventilation IRC

**RidgePitch** (`com.northfield.ridgepitch`) est une application Android commerciale hors ligne pour couvreurs, conçue avec Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8 et Firebase AI Logic (`gemini-2.5-flash`).

## Capacités Principales
- **Goniomètre Interactif et Canevas de Pans (`2/12`–`18/12`) :** Multiplicateur de pente en temps réel $\sqrt{1 + (\text{rise}/12)^2}$, crots haptiques, géométrie de pignon, quatre pans, mansarde, noue et préréglages rapides.
- **Réticule Optique de Pente CameraX et Quick Settings Tile :** Visez la pente du toit depuis le sol à l'aide de CameraX couplé à l'accéléromètre du téléphone (`SightPitchTileService`).
- **Métrage Complet des Matériaux (100% Gratuit et Hors Ligne) :** Squares de toiture, paquets de bardeaux architecturaux, 3 têtes et designer, faîtages et arêtiers, rouleaux de membrane étanche, sous-couche synthétique, larmier de 10 pieds, solins de vallée en W, bandes de départ et clous en rouleau.
- **Équilibre de Ventilation NFA IRC R806.2 1:150 / 1:300 :** Vérification en temps réel de l'équilibre entre l'extraction en faîtage et l'admission en soffite.
- **Export de Commandes pour Distributeur :** Fiches de retrait en texte brut et CSV compatibles avec les tableurs.
- **Outils Pro (Play Billing v8) :** Analyseur de photos aériennes et de bardeaux par Gemini 2.5 Flash, tarifs régionaux de dépose et de main-d'œuvre, propositions PDF professionnelles Bon/Mieux/Optimal, analyse de marge et synchronisation optionnelle sur Cloud Firestore.

## Compilation et Vérification
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest --no-daemon
./gradlew assembleRelease --no-daemon
```
