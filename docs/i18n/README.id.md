# RidgePitch — Estimator Kemiringan Atap, Bundel Sirap & Ventilasi Bubungan NFA

**RidgePitch** (`com.northfield.ridgepitch`) adalah estimator atap komersial Android offline-first yang dibangun dengan Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8, dan Firebase AI Logic (`gemini-2.5-flash`).

## Kapabilitas Utama
- **Busur Kemiringan Atap Interaktif & Kanvas Poligon Sisi (`2/12`–`18/12`):** Pengali kemiringan langsung $\sqrt{1 + (\text{rise}/12)^2}$, detent haptik setengah kemiringan, geometri gable/hip/gambrel/valley/shed, dan preset atap cepat.
- **Retikel Kemiringan Optik Jalan Masuk CameraX & Tombol Pengaturan Cepat:** Ukur kemiringan atap gable dari jalan masuk menggunakan CameraX yang dipadukan dengan kemiringan akselerometer perangkat (`SightPitchTileService`).
- **Takeoff Material Lengkap (100% Gratis & Offline):** Square atap, bundel sirap arsitektural/3-tab/desainer, bundel penutup hip & bubungan, gulungan perisai es & air, gulungan underlayment sintetis, batang tepi tetes 10-ft, flashing lembah W, strip awal, dan paku kumparan.
- **Keseimbangan Ventilasi NFA IRC R806.2 1:150 / 1:300:** Pemeriksaan keseimbangan pembuangan ventilasi bubungan vs udara masuk soffit secara real-time.
- **Ekspor Pesanan Distributor:** Lembar pengambilan teks biasa instan dan ekspor CSV yang aman untuk rumus.
- **Alat Pro (Play Billing v8):** Parser foto udara atap & pembungkus sirap Gemini 2.5 Flash, penetapan harga pembongkaran/tenaga kerja regional, proposal PDF bermerek Bagus/Lebih Baik/Terbaik, analitik kemiringan vs margin, dan sinkronisasi Cloud Firestore multi-tenant opsional.
