# Kebijakan Privasi — RidgePitch

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  

## 1. Arsitektur Offline-First & Data Lokal
RidgePitch menyimpan inspeksi atap, dimensi sisi, preset sirap, dan tarif tenaga kerja regional Anda secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Perhitungan kemiringan atap inti, bundel sirap, dan ventilasi bekerja sepenuhnya offline tanpa pendaftaran akun.

## 2. Izin Kamera
Izin `CAMERA` opsional digunakan secara ketat pada perangkat untuk retikel sudut kemiringan optik CameraX saat mengukur kemiringan atap dari jalan masuk. Bingkai kamera tidak pernah direkam, disimpan, atau ditransmisikan.

## 3. Fitur Cloud Pro Opsional
- **Google Sign-In & Sinkronisasi Cloud Firestore (Opsional):** Jika Anda memilih untuk masuk dengan Google untuk mencadangkan estimasi di berbagai perangkat, estimasi dan preferensi Anda disimpan di bawah ID pengguna cakupan penyewa Anda (`Users/{uid}`) di Cloud Firestore (`fleet-03-maani` / `ridge-pitch`).
- **Firebase AI Logic (Fitur Pro Opsional):** Ketika Anda memilih foto di Parser Atap & Sirap AI, gambar tersebut dikirim melalui HTTPS terenkripsi ke Gemini 2.5 Flash melalui Firebase AI Logic semata-mata untuk mengekstrak spesifikasi kemiringan atap dan pembungkus sirap.
- **Google Play Billing:** Langganan dan pembelian seumur hidup diproses langsung oleh Google Play. Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 4. Retensi & Penghapusan Data
Anda dapat menghapus inspeksi yang disimpan di dalam aplikasi, keluar kapan saja, atau meminta penghapusan akun cloud penuh dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
