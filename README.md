# QR Scanner (Android)

Aplikasi Android sederhana untuk scan QR code.

## Fitur
- Scan QR pakai kamera (tanpa Google Play Services)
- Deteksi otomatis: **Link GitHub**, link biasa, atau teks
- Tombol **Buka**, **Salin**, **Bagikan**
- Riwayat scan (50 terakhir) tersimpan di HP, bisa dihapus

## Cara mendapatkan APK (otomatis lewat GitHub Actions)
1. Upload seluruh isi folder ini ke repo GitHub kamu (branch `main`).
2. Buka tab **Actions** di repo → workflow **Build APK** akan berjalan (±3–5 menit).
3. Setelah selesai (centang hijau), klik run tersebut → bagian **Artifacts** → unduh `QRScanner-apk` (berisi `app-debug.apk`).
4. Pindahkan APK ke HP, izinkan "Instal dari sumber tidak dikenal", lalu instal.

### Bikin Release (APK langsung di halaman Releases)
```bash
git tag v1.0
git push origin v1.0
```
APK akan muncul di halaman **Releases** repo sebagai `QRScanner-v1.0.apk`.

## Build manual (opsional)
Buka folder ini di Android Studio → **Build > Build APK(s)**.

## Spesifikasi
- Kotlin, minSdk 26 (Android 8.0+), targetSdk 34
- Library: [zxing-android-embedded](https://github.com/journeyapps/zxing-android-embedded)
