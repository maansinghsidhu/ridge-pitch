# RidgePitch — Estimador de Pendiente de Techos, Paquetes de Tejas y Ventilación IRC

**RidgePitch** (`com.northfield.ridgepitch`) es una aplicación Android comercial offline para techadores, construida con Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8 y Firebase AI Logic (`gemini-2.5-flash`).

## Capacidades Principales
- **Goniómetro interactivo y lienzo poligonal (`2/12`–`18/12`):** Multiplicador de pendiente en tiempo real $\sqrt{1 + (\text{rise}/12)^2}$, retenes hápticos, geometría a dos aguas, cuatro aguas, granero, valle y cobertizo, con presets rápidos.
- **Retícula óptica de CameraX y Quick Settings Tile:** Calcule la pendiente del techo desde el patio utilizando CameraX fusionado con el acelerómetro del dispositivo (`SightPitchTileService`).
- **Metraje Completo de Materiales (100% Gratis y Offline):** Cuadrados de techo, paquetes de tejas arquitectónicas, de 3 lengüetas y de diseño, cumbreras, rollos de membrana impermeable, fieltro sintético, goterón de 10 pies, molduras de valle en W, tiras de inicio y clavos.
- **Balance de Ventilación NFA IRC R806.2 1:150 / 1:300:** Verificación en tiempo real del equilibrio entre extracción en cumbrera y admisión en soffit.
- **Exportación de Pedidos a Distribuidor:** Hojas de recogida en texto plano y CSV compatibles con fórmulas.
- **Herramientas Pro (Play Billing v8):** Analizador de fotos aéreas y de tejas con Gemini 2.5 Flash, precios regionales de retirada y mano de obra, propuestas PDF profesionales Bueno/Mejor/Óptimo, análisis de margen y sincronización opcional en Cloud Firestore.

## Compilación y Verificación
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest --no-daemon
./gradlew assembleRelease --no-daemon
```
