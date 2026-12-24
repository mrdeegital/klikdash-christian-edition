# KlikDash untuk developer

[English](DEVELOPMENT.md) | [Bahasa Indonesia](DEVELOPMENT.id.md) · kembali ke [README](../README.id.md)

## Struktur

```
klikdash/
├── AndroidManifest.xml
├── build.sh                  build + pasang ke headunit
├── klikdash.keystore         kunci tanda tangan APK (jangan hilang, lihat Catatan)
├── src/com/ashafizullah/klikdash/   dikelompokkan per fitur; tiap kelas diawali komentar penjelasan
│   ├── Home*.java, LiturgicalCalendar, DailyVerse, Welcome, ScreenLock, Screensaver   launcher: ubin, laci, panel jam, kalender liturgi, ayat harian, sambutan, kunci PIN, screensaver
│   ├── SunTimes, PrayerHours, DevotionAlarm, Clock   astronomi matahari, jam doa Kristiani (Tetap/Surya), pengingat, jam GPS
│   ├── Bible*.java              pembaca Alkitab 66 kitab (WEB & TB) dan pemutar suara TTS di latar
│   ├── MediaNotch, MediaListener   notch pemutar di home: Alkitab, Saat Teduh, musik aplikasi lain (MediaSession)
│   ├── Devotion*.java           Saat Teduh pagi & petang: bacaan Alkitab, doa, pengakuan iman, penghitung, pemutar TTS
│   ├── SettingsActivity, PowerPanel   Pengaturan: launcher, hemat daya
│   ├── HeadunitCatalog, HeadunitPolicy, AdbProbe, HeadunitExecutor, CleanerPanel   pembersih bloatware & diagnostik ADB (CleanYourHeadunit)
│   ├── WeatherReading, WeatherStore   cuaca & prakiraan Open-Meteo (integrasi DOT DRIVE)
│   ├── Ask*, Ai*.java           TANYA AI: suara, perintah mobil, profil & kunci API terenkripsi, tab pengaturan
│   ├── Beam*.java               KlikBeam (beta): mirror layar HP lewat WiFi
│   ├── Theme, Lang, Key, Notice   palet tema, bahasa antarmuka, tombol, notifikasi
│   └── Updater, UpdatedReceiver, HomeSwitch, Guard, Tweaks, Compat   update, tampilan utama, mode aman, ADB lokal, Android 7–8
├── res/                      tema, ikon vektor, sertifikat root ISRG untuk Android 7.0 (network_security.xml)
├── assets/
│   ├── devotion.json         materi Saat Teduh pagi & petang bilingual (ID/EN)
│   ├── bible-web.tsv.gz      World English Bible 66 kitab penuh luring (Public Domain)
│   ├── bible-tb-starter.tsv.gz   pasal pilihan Terjemahan Baru Indonesia luring
│   ├── display.ttf           Big Shoulders (jam, label)
│   ├── mono.ttf              Martian Mono (angka kecil)
│   ├── serif.ttf             Literata (Alkitab & Saat Teduh; di-instance & subset)
│   └── licenses/             teks SIL OFL tiap font (ikut terbawa di APK)
├── tools/build_static_fonts.py  bangun assets/static/ (butuh fonttools)
├── tools/test/               unit test JVM (`TripRecorderTest.java`, `RunTests.java`)
├── design/                   header README (`header.html`)
└── LICENSE                   MIT (kode); font tetap OFL
```

## Kebutuhan

- macOS dengan JDK 17 dan Android SDK (`build-tools/36.0.0`, `platforms/android-35`)
  di `~/Library/Android/sdk` atau `$ANDROID_HOME`.
- `adb`. Headunit dihubungkan lewat **ADB WiFi** (`192.168.1.17:5555`), karena port USB headunit
  berperan sebagai host.

## Build & pasang

`build.sh` mengompilasi langsung tanpa Gradle lewat `aapt2 -> javac -> d8 -> zipalign -> apksigner`:

```bash
adb connect 192.168.1.17:5555
./build.sh              # build saja → build/klikdash.apk
./build.sh release      # APK rilis siap install → build/klikdash-<versi>.apk
./build.sh install      # build, pasang, beri izin lokasi, jadikan home
DEVICE=1.2.3.4:5555 ./build.sh install   # kalau IP headunit berubah
DEBUGGABLE=1 ./build.sh install          # build debuggable, perlu untuk uji TANYA AI lewat adb (lihat AskActivity)
```

Selalu pasang lewat `./build.sh install`. Kalau memakai `adb install` biasa, preferensi home bisa hilang
sampai `set-home-activity` dijalankan ulang.

## Data Alkitab & Saat Teduh

World English Bible (WEB, Public Domain) terbundel lengkap secara luring terkompresi di `assets/bible-web.tsv.gz`.
Terjemahan Baru (TB) Indonesia menyertakan pasal starter di `assets/bible-tb-starter.tsv.gz`, memuat pasal lain
per permintaan via API `bolls.life`, dan dapat diunduh penuh satu kali lewat streaming `JsonReader` (`BibleData.java`).
Materi Saat Teduh Pagi & Petang tersedia luring penuh di `assets/devotion.json`.

## Terjemahan antarmuka

Tampilan berbahasa Indonesia (`res/values/strings_*.xml`, bawaan) dan Inggris (`res/values-en/strings_*.xml`),
dipilih di **⚙ › Launcher › TAMPILAN › BAHASA**, tidak mengikuti bahasa sistem (`Lang.java`).
- Setiap teks UI baru masuk ke **kedua** folder dengan nama yang sama. Pakai argumen posisional (`%1$s`) dan
  `<plurals>` untuk bilangan. Jangan membandingkan atau menyimpan teks tampilan: simpan kunci terpisah.
- Aktivitas, `BibleService`, dan `DevotionService` membungkus context di `attachBaseContext`. Receiver dan context aplikasi
  memanggil `Lang.wrap(c)` sebelum `getString`.
- Asisten suara punya bahasa sendiri (`AiStore`, **⚙ › Asisten AI**). Prompt dan ucapannya ada di
  `strings_assistant.xml` dan dibaca dengan `Lang.wrap(c, AiStore.lang(c))`.

## Cara kerja khusus firmware

- **Launcher default.** Firmware NWD mengabaikan pilihan home Android dan memakai
  `persist.nwd.launcher.default` (`PackageManagerService.chooseBestActivity`).
- **Direct boot.** Saat boot, penyimpanan terenkripsi (FBE) masih terkunci beberapa detik, dan hanya
  launcher yang `directBootAware` yang bisa dipilih. Karena itu `HomeActivity` dibuat directBootAware dan
  pengaturannya disimpan di penyimpanan DE. Daftar aplikasi dimuat ulang setelah `ACTION_USER_UNLOCKED`.
- **Perintah sistem.** Mematikan ksmd dan kembali ke home butuh hak sistem. `Tweaks.java` menjalankannya
  lewat ADB perangkat itu sendiri (`127.0.0.1`), tanpa mengubah partisi sistem, sehingga ADB harus aktif di
  headunit. Kalau ADB mati, kedua penyetelan ini dilewati, sedangkan fitur lain tetap jalan.
- **Headunit tidur, bukan mati.** Saat ACC off headunit hanya tidur, jadi jendela "baru menyala" untuk
  Zlink juga dimulai dari `SCREEN_ON`, `com.nwd.ACTION_AUTO_SLEEP_WAKE_STATE`, dan
  `com.nwd.android.ACTION_SYSTEM_AUTO_WAKEUP`.
- **Zlink dan WiFi.** Saat menyala, layanan Zlink menyalakan hotspot untuk CarPlay nirkabel, dan chip WiFi
  tidak bisa menjalankan hotspot dan WiFi klien bersamaan. Selama CarPlay nirkabel aktif, **WiFi akan
  mati** dan headunit tidak bisa diakses dari Mac. Untuk mengakses ADB, nyalakan WiFi secara manual.

## Catatan

- **Nama kota tidak terdeteksi otomatis**, karena geocoder di perangkat ini tidak mengembalikan hasil.
  Nama kota bisa diisi manual dan tetap dipakai selama posisi masih dalam radius 15 km:
  ```bash
  adb shell am start -n com.ashafizullah.klikdash/.HomeActivity --es lat -6.1754 --es lon 106.8272 --es city "Jakarta"
  ```
- **`klikdash.keystore`** (alias `klikdash`) wajib dicadangkan di tempat aman, misalnya lampiran password
  manager. File ini tidak ikut di repo. Password-nya ada di **macOS Keychain** (servis `klikdash-keystore`):
  `security find-generic-password -a klikdash -s klikdash-keystore -w`. Untuk CI, isi env `KLIKDASH_KS_PASS`.
  APK yang ditandatangani kunci lain tidak bisa meng-update KlikDash; harus uninstall dulu, dan uninstall
  ikut menghapus data Alkitab terunduh. Clone baru tanpa keystore akan dibuatkan kunci baru oleh `build.sh`.

## Header README

`design/header.png` (EN) dan `design/header.id.png` (ID) dirender dari `design/header.html` memakai
screenshot asli headunit:

```bash
cd design
for l in en id; do
  out=header.png; [ $l = id ] && out=header.id.png
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --hide-scrollbars \
    --window-size=1280,640 --force-device-scale-factor=2 --virtual-time-budget=5000 \
    --screenshot="$PWD/$out" "file://$PWD/header.html?lang=$l"
done
```
