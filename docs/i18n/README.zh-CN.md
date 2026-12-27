# RidgePitch — 屋顶坡度、瓦片包数与IRC ridge-vent通风估算器

**RidgePitch** (`com.northfield.ridgepitch`) 是一个离线优先的商业安卓屋顶估算应用，采用 Jetpack Compose、Material 3、Room、CameraX、Jetpack Glance、Google Play Billing v8 以及 Firebase AI Logic (`gemini-2.5-flash`) 构建。

## 核心功能
- **交互式屋顶坡度量角器与面多边形画布 (`2/12`–`18/12`)：** 实时坡度乘数 $\sqrt{1 + (\text{rise}/12)^2}$、半档触觉卡点、双坡/单坡/孟加拉式/山谷/shed几何形状及快速屋顶预设。
- **CameraX 车道光学坡度十字线与快捷设置磁贴：** 结合设备加速度计倾斜，直接从车道测量山墙屋顶坡度 (`SightPitchTileService`)。
- **完整材料用量清单（100% 免费且离线）：** 屋顶平方数 (squares)、建筑型/3-tab/设计师瓦片包数、山脊/屋脊盖片、冰水屏蔽卷材、合成垫层卷材、10英尺滴水边缘、W型山谷闪光板、起始条和卷钉。
- **IRC R806.2 1:150 / 1:300 NFA 通风平衡：** 实时屋脊排气与檐口进气平衡检查。
- **经销商订单导出：** 即时纯文本提货单和公式安全的 CSV 导出。
- **Pro 工具 (Play Billing v8)：** Gemini 2.5 Flash 航空屋顶和瓦片外包装照片解析器、地区拆除/人工定价、好/更好/最佳品牌 PDF 方案、坡度与利润率分析，以及可选的多租户 Cloud Firestore 同步。

## 构建与验证
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest --no-daemon
./gradlew assembleRelease --no-daemon
```
