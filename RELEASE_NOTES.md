# KlikDash v1.10.6 — Community Edition (Christian Devotion + CleanYourHeadunit)

> **Shout-out to the Original Creator!**  
> Massive thanks & respect to **[Adam Suchi Hafizullah](https://github.com/ashafizullah)** — creator of **[KlikDash](https://github.com/ashafizullah/klikdash)** (`MIT License`).  
> This release is an independent community modification built on top of KlikDash's ultra-light pure-Java headunit launcher (`~0–1%` idle CPU, zero external Android libraries).  
> Headunit ADB cleaner & debloater integration is adapted from **[CleanYourHeadunit](https://github.com/vickyvirgian/CleanYourHeadunit)** by **[vickyvirgian](https://github.com/vickyvirgian)**.

---

## Ringkasan / Highlights

### 1. Fitur Kristiani Terintegrasi (Christian Features)
- **Alkitab 66 Kitab (`BibleActivity`, `BibleData`, `BibleService` + TTS):** Teks World English Bible (`assets/bible-web.tsv.gz`, Public Domain) penuh offline + dukungan Terjemahan Baru (`assets/bible-tb-starter.tsv.gz` & per-chapter API via `bolls.life`), pembacaan suara (TTS), pencarian ayat, dan navigasi pasal.
- **Saat Teduh / Renungan Harian (`DevotionActivity`, `DevotionData`, `DevotionService`, `DevotionAlarm`):** 7 tema renungan pagi & 7 tema renungan malam (`assets/devotion.json`), pengingat terjadwal, dan ayat harian (`DailyVerse`).
- **Jam Doa & Kalender Liturgi (`PrayerHours`, `SunTimes`, `LiturgicalCalendar`):** Jam doa kanonik tetap & perhitungan matahari NOAA (Matahari Terbit/Terbenam), plus kalender liturgi Gregorian Barat (Paskah Computus, Adven, Natal, Prapaskah, Pentakosta).
- **Kartu Sapaan & Asisten Suara (`Welcome`, `AiTools`):** Kartu sapaan bernuansa Kristiani serta tool AI assistant (`AiTools`, `AiPanel`, `AskActivity`) yang telah diperbarui untuk renungan, ayat, dan jam doa.

### 2. Integrasi CleanYourHeadunit (`CleanerPanel`)
- **Diagnostik & Pembersih Headunit (`CleanerPanel`, `HeadunitCatalog`, `HeadunitPolicy`, `AdbProbe`, `HeadunitExecutor`):** Memeriksa status perangkat Android/headunit lewat ADB (lokal / USB / TCP Wi-Fi), mendeteksi paket bloatware umum headunit dengan proteksi sistem aman (`HeadunitPolicy`), serta menjalankan pembersihan terarah dari tab **Cleaner**.
- **Script Pendukung Windows:** `windows/buka-adb-klikdash.bat` (ikut disertakan di folder `release/` sebagai `buka-adb-klikdash.bat`) untuk mempermudah koneksi ADB dari PC Windows.

### 3. Cuaca & Tampilan (Dashboard Extras)
- **Cuaca Open-Meteo (`WeatherReading`, `WeatherStore`):** Prakiraan cuaca dan geocoding kota tanpa API key berbayar.
- **Custom Background Wallpaper:** Dukungan gambar latar belakang kustom yang disimpan ke `home_bg.jpg` melalui `HomeActivity`.

---

## Release Assets & SHA-256 Verification

| File | Size (bytes) | SHA-256 |
| --- | ---: | --- |
| `klikdash-1.10.6.apk` | `2,775,555` | `76AA910E1540A130CFB9B10CB3769CD2970185FB4F9F0698846153FB9B6CF3F8` |
| `buka-adb-klikdash.bat` | `3,628` | `D2B97437D3CB28DC8929418EC70DBCF149B1743E693A64B2F23948ACAF40E5F7` |

- **Package ID:** `com.ashafizullah.klikdash`
- **Version:** `1.10.6` (`versionCode 81`)
- **SDK:** `minSdkVersion 24` (Android 7.0+) / `targetSdkVersion 29`
- **APK Signing:** Verified APK Signature Scheme `v2` & `v3` (`zipalign -c 4` OK, signed with local release keystore — uninstall any prior signature-mismatched APK before installing if upgrading from upstream).

---

## Installation / Cara Pasang

### Opsi A — Via ADB (Rekomendasi / USB / Wi-Fi)
```bash
adb install -r klikdash-1.10.6.apk
```
*(Jika sebelumnya sudah terpasang KlikDash resmi dari tanda tangan developer lain, jalankan `adb uninstall com.ashafizullah.klikdash` terlebih dahulu sebelum `adb install klikdash-1.10.6.apk`.)*

### Opsi B — Langsung di Headunit
1. Salin `klikdash-1.10.6.apk` ke USB flashdisk atau transfer ke memori internal headunit.
2. Buka File Manager di headunit dan ketuk `klikdash-1.10.6.apk`.
3. Ikuti panduan pemasangan & pilih **KlikDash** sebagai Launcher utama (Home App).

---

## Testing & Build Verification Status

- `./tools/test/run-all.sh`:
  - `TripRecorderTest`: PASSED
  - `RunTests`: PASSED (`173` JVM assertions)
  - XML string parity (`res/values` vs `res/values-en`): PASSED (`678` matching entries)
  - `assets/devotion.json`: PASSED (`7` morning + `7` evening entries)
  - Source/asset sweep for prior module remnants: `0` hits
- APK checks: `apksigner verify --verbose --print-certs` (v2/v3 valid), `zipalign -c 4` (`0`), `unzip -t` (`35` entries OK), `aapt2 dump badging` verified.
- **Hardware Note:** Automated build, signing verification, and JVM unit suites passed on the Windows build workstation; direct runtime validation on physical Android 7+ / NWD headunit hardware should be verified after flashing/installing.

---

## Cara Publish ke GitHub (Dari ZIP Full)

1. Ekstrak `klikdash-1.10.6-github-full.zip` ke sebuah folder kerja baru.
2. *(Push Source Code)* — folder `release/` sudah dikecualikan otomatis oleh `.gitignore`, sehingga APK biner dan file rahasia (`*.keystore`, `klikdash-keystore.pass` yang memang tidak disertakan) tidak ikut ter-commit ke riwayat Git:
   ```bash
   git init -b main
   git add .
   git commit -m "KlikDash v1.10.6 Christian & CleanYourHeadunit Community Edition (credit: @ashafizullah)"
   git remote add origin https://github.com/<username-anda>/<nama-repo>.git
   git push -u origin main
   ```
3. *(Buat GitHub Release)* — buka tab **Releases › Draft a new release** di repositori GitHub Anda:
   - Tag: `v1.10.6-community`
   - Deskripsi: salin isi `RELEASE_NOTES.md`
   - Lampiran (Attach binaries): drag-and-drop isi folder `release/` (`klikdash-1.10.6.apk`, `buka-adb-klikdash.bat`, `SHA256SUMS.txt`).

---

## License & Upstream Credits

- Original codebase licensed under **[MIT License](LICENSE)** — `Copyright (c) 2026 Adam Suchi Hafizullah`.
- Original repository: **https://github.com/ashafizullah/klikdash**
- CleanYourHeadunit upstream: **https://github.com/vickyvirgian/CleanYourHeadunit**
