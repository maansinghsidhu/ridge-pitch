# 隐私政策 — RidgePitch

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**隐私链接：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. 离线优先架构与本地数据
RidgePitch 使用 Android Room 和 DataStore 将您的屋顶勘测、屋面尺寸、瓦片预设和地区人工费率本地存储在您的设备上。核心屋顶坡度、瓦片包数和通风计算完全离线运行，无需注册账号。

## 2. 相机权限
可选的 `CAMERA` 权限严格在设备本地用于在车道上 sighting 屋顶坡度时的 CameraX 光学坡度十字线。相机画面绝不会被录制、存储或传输。

## 3. 可选的 Pro 云功能
- **Google 登录与 Cloud Firestore 同步（可选）：** 如果您选择使用 Google 登录以便在多台设备之间备份估算，您的估算和偏好将存储在租户范围的用户 ID (`Users/{uid}`) 下的 Cloud Firestore (`fleet-03-maani` / `ridge-pitch`) 中。
- **Firebase AI Logic（可选 Pro 功能）：** 当您在 AI 屋顶与瓦片解析器中选择照片时，该图像将通过加密的 HTTPS 发送到 Firebase AI Logic 交由 Gemini 2.5 Flash 处理，仅用于提取屋顶坡度和瓦片包装规格。
- **Google Play Billing：** 订阅和终身购买由 Google Play 直接处理。Northfield Software LTD 不收集或存储支付卡详细信息。

## 4. 数据保留与删除
您随时可以在应用内删除任何已保存的勘测、登出账号，或发送电子邮件至 `maanindersinghsidhu@gmail.com` 请求彻底删除云端账号。
