# RidgePitch — 屋根勾配・シングル束数・棟換気（NFA）見積もりアプリ

**RidgePitch** (`com.northfield.ridgepitch`) は、Jetpack Compose、Material 3、Room、CameraX、Jetpack Glance、Google Play Billing v8、Firebase AI Logic (`gemini-2.5-flash`) を用いてゼロから構築されたオフライン優先の商用 Android 屋根見積もりアプリです。

## 主な機能
- **インタラクティブ屋根勾配分度器・屋根面ポリゴンキャンバス (`2/12`–`18/12`)**: 勾配倍率 $\sqrt{1 + (\text{rise}/12)^2}$ のリアルタイム計算、半勾配ごとの触覚クリック感、切妻・寄棟・マンサード・谷・片流れ屋根に対応。
- **CameraX 車道光学勾配レチクル & クイック設定タイル**: デバイスの加速度センサーとカメラ映像を融合し、敷地外から切妻勾配を視準測定（`SightPitchTileService`）。
- **完全オフライン資材積算（無料）**: 屋根面積（スクエア）、シングル束数（3タブ／アーキテクチュラル／デザイナー）、棟・隅棟キャップ束、アイス＆ウォーターシート、ルーフィング下葺き材、10フィート水切り、W型谷板金、スターター、コイル釘を自動算出。
- **IRC R806.2 1:150 / 1:300 NFA 換気バランス検証**: 棟換気排気量と軒天吸気量のバランスをリアルタイム判定。
- **資材店向け発注書出力**: テキスト共有および数式インジェクション対策済み CSV エクスポート。
- **RidgePitch Pro ツール**: Gemini 2.5 Flash による航空写真・梱包ラベル画像解析、地域別施工単価設定、Good/Better/Best 見積書 PDF 作成、利益率分析、Google サインインによるクラウド同期。

## ビルドと検証
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest --no-daemon
./gradlew assembleRelease --no-daemon
```
