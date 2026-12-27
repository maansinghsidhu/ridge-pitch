# Gizlilik Politikası — RidgePitch

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, UK  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Gizlilik URL'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ridge-pitch

## 1. Çevrimdışı Öncelikli Mimari ve Yerel Veriler
RidgePitch, çatı incelemelerinizi, yüzey ölçülerinizi, shingle şablonlarınızı ve bölgesel işçilik oranlarınızı Android Room ve DataStore kullanarak yerel olarak cihazınızda saklar. Temel çatı eğimi, shingle paketi ve havalandırma hesaplamaları, hesap kaydı gerektirmeden tamamen çevrimdışı çalışır.

## 2. Kamera İzni
İsteğe bağlı `CAMERA` izni, araba yolundan çatı eğimlerini nişan alırken kullanılan CameraX optik eğim retikülü için kesinlikle cihaz üzerinde kullanılır. Kamera görüntüleri asla kaydedilmez, saklanmaz veya iletilmez.

## 3. İsteğe Bağlı Pro Bulut Özellikleri
- **Google ile Oturum Açma ve Cloud Firestore Eşitleme (İsteğe Bağlı):** Tahminleri cihazlar arasında yedeklemek için Google ile oturum açmayı seçerseniz, tahminleriniz ve tercihleriniz Cloud Firestore (`fleet-03-maani` / `ridge-pitch`) içinde kiracı kapsamlı kullanıcı kimliğiniz (`Users/{uid}`) altında saklanır.
- **Firebase AI Logic (İsteğe Bağlı Pro Özellik):** Yapay Zeka Çatı ve Shingle Ayrıştırıcı'da bir fotoğraf seçtiğinizde, bu görsel yalnızca çatı eğimini ve ürün özelliklerini çıkarmak amacıyla şifrelenmiş HTTPS üzerinden Firebase AI Logic aracılığıyla Gemini 2.5 Flash'a gönderilir.
- **Google Play Billing:** Abonelikler ve tek seferlik satın alımlar doğrudan Google Play tarafından işlenir. Northfield Software LTD ödeme kartı detaylarını toplamaz veya saklamaz.

## 4. Veri Saklama ve Silme
Uygulamada kaydedilen herhangi bir incelemeyi silebilir, istediğiniz zaman çıkış yapabilir veya `maanindersinghsidhu@gmail.com` adresine e-posta göndererek tam bulut hesabı silme talebinde bulunabilirsiniz.
