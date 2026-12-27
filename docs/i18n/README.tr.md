# RidgePitch — Çatı Eğimi, Shingle Paketi ve IRC Mahya Havalandırma Hesaplayıcı

**RidgePitch** (`com.northfield.ridgepitch`), Jetpack Compose, Material 3, Room, CameraX, Jetpack Glance, Google Play Billing v8 ve Firebase AI Logic (`gemini-2.5-flash`) kullanılarak geliştirilmiş çevrimdışı öncelikli ticari bir Android çatıcılık uygulamasıdır.

## Temel Özellikler
- **İnteraktif Çatı Eğimi Açıölçeri ve Yüzey Poligonu Tezgahı (`2/12`–`18/12`):** Canlı eğim katsayısı $\sqrt{1 + (\text{rise}/12)^2}$, yarım derece haptik adımlar, beşik, kırma, mansard ve vadi geometrileri ile hızlı çatı şablonları.
- **CameraX Optik Eğim Retikülü ve Hızlı Ayarlar Kutucuğu:** CameraX ve ivmeölçer birleşimiyle çatı eğimlerini doğrudan araba yolundan nişanlayın (`SightPitchTileService`).
- **Eksiksiz Malzeme Metrajı (%100 Ücretsiz & Çevrimdışı):** Çatı kareleri, lamine / 3-tab / tasarım shingle paketleri, mahya ve kalkan başlıkları, buz-su bariyeri, sentetik alt örtü, damlalık profilleri, W-vadi sacı, başlangıç şeridi ve bobin çivileri.
- **IRC R806.2 1:150 / 1:300 NFA Havalandırma Dengesi:** Mahya havalandırma egzozu ile saçak girişi arasında gerçek zamanlı denge kontrolü.
- **Distribütör Sipariş Dışa Aktarımı:** Anında düz metin toplama fişleri ve formül güvenli CSV dışa aktarımları.
- **Pro Araçlar (Play Billing v8):** Gemini 2.5 Flash yapay zeka hava fotoğrafı ayrıştırıcısı, bölgesel işçilik ve söküm fiyatları, İyi/Daha İyi/En İyi kademeli müşteri teklifi PDF'leri, kâr marjı analitiği ve Firebase Firestore ile isteğe bağlı bulut eşitlemesi.
