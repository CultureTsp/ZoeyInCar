# Zoey in Car — Android Native (Kotlin & Jetpack Compose)

Pusat hiburan penumpang di dalam mobil berbasis **Kotlin**, **Jetpack Compose (Material 3)**, **Room Database**, **YouTube IFrame Player API**, dan **AndroidX Media3 (Android Auto Audio Sync)**.

## Fitur Utama
1. **Konfirmasi Penumpang & Child Touch Lock**:
   - Dialog wajib sekali klik saat aplikasi dibuka: *"Saya adalah penumpang (bukan pengemudi)"*.
   - Tombol floating **Kunci Layar** untuk memblokir seluruh sentuhan tidak sengaja saat anak menonton, dengan mekanisme **tahan 3 detik** untuk membuka kunci.
2. **Pemutar YouTube Terintegrasi & Playlist Lokal**:
   - Menggunakan `AndroidView(WebView)` dengan **YouTube IFrame Player API** resmi dan jembatan `@JavascriptInterface`.
   - Penyimpanan daftar putar lokal menggunakan **Room Database** (`PlaylistItemEntity`, `PlaylistDao`, `ZoeyDatabase`).
   - Layar tetap menyala otomatis (`WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON`) selama video diputar.
3. **Peluncur Cepat Streaming Resmi & Audio Mobil**:
   - Pintasan kartu besar ke aplikasi resmi via `PackageManager.getLaunchIntentForPackage`:
     - Netflix (`com.netflix.mediaclient`)
     - Disney+ Hotstar (`in.startv.hotstar.dplus`)
     - Vidio (`com.vidio.android`)
   - Fallback ramah ke Google Play Store jika aplikasi belum terpasang.
   - Tombol pintas **Pengaturan Bluetooth / Audio Mobil** (`Settings.ACTION_BLUETOOTH_SETTINGS`).
4. **Sinkronisasi Media Android Auto (Tanpa Proyeksi Video)**:
   - `ZoeyMediaLibraryService` berbasis **AndroidX Media3** + `automotive_app_desc.xml`.
   - Menyinkronkan judul tayangan dan kontrol **Play / Pause / Next / Previous** ke layar media Android Auto pengemudi tanpa menampilkan video ke layar kemudi.

## Cara Menjalankan di Android Studio
1. Ekstrak folder `ZoeyInCar` dan buka di **Android Studio Ladybug (2024.2)** atau lebih baru.
2. Pastikan JDK 17 aktif pada *Settings > Build Tools > Gradle*.
3. Klik **Sync Project with Gradle Files**, lalu tekan **Run** pada perangkat Android / Tablet (minSdk 26, targetSdk 35).
4. Untuk menguji sinkronisasi Android Auto, aktifkan *Developer Mode* di aplikasi Android Auto pada ponsel dan gunakan **Android Auto Desktop Head Unit (DHU)**.
