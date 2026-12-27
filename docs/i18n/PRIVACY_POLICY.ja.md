# プライバシーポリシー — RidgePitch

**発効日:** 2026年12月27日  
**開発元:** Northfield Software LTD (Maani Singh)  
**所在地:** 89 Queens Head Road, Birmingham, UK  
**連絡先メール:** maanindersinghsidhu@gmail.com  
**プライバシーポリシー URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. オフライン優先設計とローカルデータ
RidgePitch は、屋根点検データ、屋根面寸法、シングル仕様、地域単価を Android Room および DataStore を用いて端末内に保存します。主要な屋根勾配・資材積算・換気計算はアカウント登録不要で完全にオフラインで動作します。

## 2. カメラ権限について
任意の `CAMERA` 権限は、車道や地上から屋根勾配を視準するための CameraX 光学レチクル表示にのみ端末上で使用されます。カメラ映像が録画・保存・外部送信されることはありません。

## 3. 任意の Pro クラウド機能
- **Google サインインと Cloud Firestore 同期（任意）:** 複数端末間でデータをバックアップするために Google サインインを選択した場合、見積データおよび設定はテナント分離されたユーザー ID (`Users/{uid}`) 配下の Cloud Firestore (`fleet-03-maani` / `ridge-pitch`) に保存されます。
- **Firebase AI Logic（任意の Pro 機能）:** AI 屋根・シングル仕様パーサーで画像を選択した場合、選択した画像のみが勾配と仕様を抽出する目的で暗号化された HTTPS 経由で Gemini 2.5 Flash に送信されます。
- **Google Play 課金:** サブスクリプションおよび買い切り購入は Google Play によって直接処理されます。Northfield Software LTD がクレジットカード情報等を収集・保存することはありません。

## 4. データ保持と削除
アプリ内から保存済み見積をいつでも削除でき、サインアウトも可能です。クラウドデータの完全削除をご希望の場合は `maanindersinghsidhu@gmail.com` までご連絡ください。
