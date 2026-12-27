# RidgePitch — Estimador de Inclinação de Telhados, Pacotes de Telhas e Ventilação IRC

**RidgePitch** (`com.northfield.ridgepitch`) é um aplicativo Android comercial offline para telhadistas, construído com Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8 e Firebase AI Logic (`gemini-2.5-flash`).

## Principais Capacidades
- **Transferidor Interativo e Tela Poligonal (`2/12`–`18/12`):** Multiplicador de inclinação em tempo real $\sqrt{1 + (\text{rise}/12)^2}$, travas hápticas, geometria de duas águas, quatro águas, celeiro, vale e pré-definições rápidas.
- **Retícula Óptica via CameraX e Quick Settings Tile:** Meça a inclinação do telhado a partir do quintal usando CameraX fundido com o acelerômetro do dispositivo (`SightPitchTileService`).
- **Medição Completa de Materiais (100% Gratuito e Offline):** Squares de telhado, pacotes de telhas arquitetônicas, de 3 abas e designer, cumeeiras, rolos de membrana impermeável, subcobertura sintética, pingadeiras de 10 pés, rufos de vale em W, fitas iniciais e pregos.
- **Balanço de Ventilación NFA IRC R806.2 1:150 / 1:300:** Verificação em tempo real do equilíbrio entre exaustão na cumeeira e entrada no soffit.
- **Exportação de Pedidos para Distribuidor:** Folhas de coleta em texto simples e CSV compatíveis com fórmulas.
- **Ferramentas Pro (Play Billing v8):** Analisador de fotos aéreas e de telhas com Gemini 2.5 Flash, preços regionais de remoção e mão de obra, propostas PDF profissionais Bom/Melhor/Ótimo, análise de margem e sincronização opcional no Cloud Firestore.

## Compilação e Verificação
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest --no-daemon
./gradlew assembleRelease --no-daemon
```
