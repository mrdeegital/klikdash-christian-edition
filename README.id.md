<p align="center">
  <h1>KlikDash</h1>
</p>

<p align="center">
  Launcher ringan, gratis, dan open source untuk headunit Android mobil (Android 7 atau lebih baru): home bergaya panel instrumen dengan kecepatan GPS, Kalender Liturgi Kristiani, Jam Doa Harian, Alkitab &amp; Saat Teduh, Cuaca Open-Meteo, Wallpaper Beranda, Pembersih &amp; Diagnostik ADB headunit, dan asisten suara opsional. Tanpa akun.
</p>

<p align="center">
  ⚠️ <b>Tidak resmi.</b> KlikDash adalah launcher buatan komunitas. Tidak dibuat, didukung, maupun disahkan oleh NWD atau produsen headunit.
</p>

<p align="center">
  <a href="https://github.com/mrdeegital/klikdash-christian-edition/releases/latest"><img src="https://img.shields.io/github/v/release/mrdeegital/klikdash-christian-edition?label=release" alt="Release"></a>
  <a href="https://github.com/mrdeegital/klikdash-christian-edition/releases"><img src="https://img.shields.io/github/downloads/mrdeegital/klikdash-christian-edition/total?color=1fa77a" alt="Downloads"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/mrdeegital/klikdash-christian-edition?color=blue" alt="MIT License"></a>
  <img src="https://img.shields.io/badge/Android-7%2B-3DDC84?logo=android&logoColor=white" alt="Android 7+">
  <img src="https://img.shields.io/badge/diuji%20di-NWD%20K2401%20%C2%B7%201280%C3%97720-lightgrey" alt="Diuji di NWD K2401, 1280x720">
  <br>
  <img src="https://img.shields.io/badge/CPU%20saat%20diam-~0%25-FFB000" alt="CPU saat diam sekitar 0%">
  <img src="https://img.shields.io/badge/offline-setelah%20unduhan%20pertama-FFB000" alt="Bisa offline setelah unduhan pertama">
  <img src="https://img.shields.io/badge/tampilan-Indonesia%20%7C%20English-lightgrey" alt="Tampilan berbahasa Indonesia atau Inggris">
</p>

<p align="center">
  <a href="https://trakteer.id/adamshafizullah/tip"><img src="https://img.shields.io/badge/Traktir%20token%20AI-Trakteer-C02E2E?style=for-the-badge" alt="Traktir token AI di Trakteer"></a>
</p>

<p align="center">
  Bagian dari <a href="https://klikapps.ashafizullah.com"><b>Klik Apps</b></a>, kumpulan aplikasi gratis dan open source: <a href="https://klikapps.ashafizullah.com">klikapps.ashafizullah.com</a>
</p>

<p align="center">
  <a href="README.md">English</a> | <b>Bahasa Indonesia</b><br>
  <sub>Proyek komunitas, tidak berafiliasi dengan NWD.</sub>
</p>

> **Edisi Kustom Komunitas — Shout-out untuk Kreator Asli**  
> Repositori ini merupakan edisi turunan (**Christian & CleanYourHeadunit Edition**) yang dibangun di atas **[KlikDash](https://github.com/ashafizullah/klikdash)** (`v1.10.6`, Lisensi MIT), karya asli **[Adam Suchi Hafizullah](https://github.com/ashafizullah)**. Apresiasi dan terima kasih sebesar-besarnya kepada Adam atas arsitektur launcher Java murni yang ringan, integrasi panel instrumen NWD, dan fondasi open-source-nya.  
> Fitur pembersih & diagnostik ADB (`CleanerPanel`) diadaptasi dari **[CleanYourHeadunit](https://github.com/vickyvirgian/CleanYourHeadunit)** oleh **[vickyvirgian](https://github.com/vickyvirgian)**.

## Tangkapan Layar

<p align="center">
  <img src="docs/img/home-chip.png" width="49%" alt="KlikDash home screen">
  <img src="docs/img/home-settings.png" width="49%" alt="KlikDash home and settings">
</p>
<p align="center">
  <img src="docs/img/settings.png" width="49%" alt="KlikDash settings">
  <img src="docs/img/tanya.png" width="49%" alt="KlikDash AI assistant">
</p>
<p align="center">
  <img src="docs/img/power.png" width="49%" alt="KlikDash power menu">
</p>

## Tentang

KlikDash menggantikan launcher bawaan headunit dengan home statis bergaya panel instrumen (~0–1% CPU, ~30 MB RAM).
Ditulis dengan Java murni tanpa library. Tampilan berbahasa Indonesia atau Inggris (**⚙ › Launcher › TAMPILAN › BAHASA**),
dan asisten suara punya pengaturan bahasanya sendiri. Di NWD K2401 tempat KlikDash dikembangkan, launcher bawaannya terus
merender animasi 3D (~40% CPU).

## Fitur

- **Home:** jam besar, kecepatan dari GPS, tanggal Masehi, Kalender Liturgi Kristiani, cuaca Open-Meteo, wallpaper beranda kustom, suhu CPU, serta hingga 11 pintasan (tampilkan 12, 9, 6, atau 4 pintasan).
- **Jam Doa Harian:** lima jam doa Kristiani (Pagi/Lauds, Terce, Tengah Hari, Petang/Vesper, Malam/Compline) mode Tetap maupun Surya (terbit–terbenam matahari), hitung mundur langsung, dan pengingat melayang.
- **Alkitab:** seluruh 66 kitab Perjanjian Lama & Baru (World English Bible lengkap offline + pasal starter Terjemahan Baru Indonesia offline + unduhan otomatis per pasal & 1 ketuk unduh TB penuh), pembacaan audio TTS per ayat.
- **Saat Teduh:** bacaan Pagi dan Petang dengan mazmur, doa perjalanan, pengakuan iman, penghitung ketuk berulang, serta pemutar suara TTS di latar.
- **Pembersih & ADB (CleanYourHeadunit):** katalog aman penonaktifan bloatware tanpa hapus permanen, kontrol via Root (`su`), ADB Lokal, atau ADB LAN, perlindungan otomatis launcher & keyboard aktif, serta riwayat pemulihan.
- **Notch pemutar:** selama audio Alkitab, Saat Teduh, atau musik aplikasi lain (Spotify, YouTube Music, ...) diputar, bilah
  kecil di atas home menampilkan yang diputar, dengan tombol jeda dan berikutnya.
- **KlikBeam (mirror HP):** tampilkan layar HP di headunit lewat Wi-Fi dengan aplikasi KlikBeam
  ([Android](https://play.google.com/store/apps/details?id=com.ashafizullah.klikbeam),
  [iPhone](https://apps.apple.com/id/app/klikbeam/id6826742960)). Pairing dengan memindai QR atau mengetik kode 6 angka
  (**⚙ › KLIKBEAM**). Layar penuh, atau jendela melayang di atas Maps yang bisa digeser dan diubah ukurannya dengan dua
  jari. Nyalakan **BUKA OTOMATIS** (bawaan mati) supaya penerima terbuka sendiri saat HP mulai
  mirror; menutupnya menghentikan mirror di HP.
  Mirror **gratis**, dan penerimanya bagian dari KlikDash (MIT). KlikBeam punya langganan **Pro** opsional
  hanya untuk fitur akun yang berjalan di servernya (riwayat perjalanan 1 tahun, sampai 5 mobil, statistik dan
  ekspor, pengingat servis); tidak ada fitur KlikDash yang dikunci.
- **Panel cepat:** ketuk **☰** di kiri atas home, atau geser dari tepi kiri layar: volume media, kecerahan layar,
  layar terbagi, screensaver sekarang, dan **⚙ PENGATURAN**.
- **Layar terbagi:** dua aplikasi berdampingan, misalnya YouTube dan Maps (**☰ › LAYAR TERBAGI**). Geser pegangan
  di tengah untuk mengubah ukuran; ketuk untuk menutup salah satu, menukar sisi, atau menutup keduanya. Butuh USB
  debugging headunit.
- **Hemat Daya:** larang aplikasi seperti Netflix atau Spotify berjalan di latar.
- **Asisten suara TANYA AI (opsional):** ucapkan *"bacakan Yohanes pasal 3 ayat 16"*, *"navigasi ke gereja terdekat pakai Waze"*,
  atau *"buka Zlink"*. Pakai key Claude atau OpenAI-compatible sendiri; mendengar dan berbicara dengan suara
  Android headunit (gratis) atau ElevenLabs, dan mencari info terkini di web.
- **Kunci layar:** PIN 4 angka (**⚙ › Launcher › HOME › KUNCI LAYAR**) dan ikon gembok di home, supaya anak-anak tidak
  membuka aplikasi atau mengubah pengaturan. Jam dan jadwal jam doa tetap tampil.
- **Screensaver:** jam dan tanggal di atas latar hitam atau foto sendiri, muncul bila home tidak disentuh 30 detik
  sampai 10 menit (**⚙ › Launcher › SCREENSAVER**). Tidak pernah menutupi aplikasi lain seperti Maps atau CarPlay.
- **Pengaturan & pembaruan:** **⚙ PENGATURAN** di panel cepat (**☰**; sebelum 1.9.8 tombol ⚙ di home), ditulis
  **⚙ › …** di panduan ini; empat tema (AMBER, ZAMRUD, SIANG, dan KILAP berpanel kaca),
  yang bisa berganti sendiri antara tema siang dan malam mengikuti matahari (opsional);
  **CEK UPDATE** memasang versi baru tanpa komputer, dan **CEK UPDATE OTOMATIS** (opsional, bawaan mati)
  menawarkannya sendiri saat headunit menyala.

## Pemasangan

▶️ **[Video tutorial di YouTube](https://youtu.be/sSRKIyC3Ato)** (5 menit, dengan subtitle) ·
👉 **[Panduan langkah demi langkah](docs/INSTALL.id.md)** dengan screenshot dan tanya jawab ·
📺 **[Semua video tutorial](https://www.youtube.com/playlist?list=PLEAZ252hW8a4)**: pemasangan, TANYA AI, pencarian web TinyFish, update, USB dan Wireless debugging

[![Tutorial pemasangan KlikDash di YouTube](docs/img/video.png)](https://youtu.be/sSRKIyC3Ato)

1. Unduh `klikdash-<versi>.apk` dari [Releases](https://github.com/mrdeegital/klikdash-christian-edition/releases/latest), lalu
   salin ke flashdisk.
2. Di headunit, buka APK-nya lewat file manager, ketuk **INSTALL**, lalu **OPEN**.
3. Ketuk tombol kuning **JADIKAN TAMPILAN UTAMA** (di firmware NWD butuh USB debugging aktif).
4. Saat ada internet, buka **Alkitab** dan ketuk **UNDUH TB** jika ingin menyimpan Alkitab Indonesia lengkap secara offline (versi Inggris WEB sudah penuh offline).
5. Jalankan [daftar uji sebelum berkendara](#disclaimer) dalam keadaan mobil diam.

Memperbarui: **⚙ › PEMBARUAN › CEK UPDATE** (sebelum 1.8.9 di **⚙ › Launcher**), atau pasang APK baru di atas yang lama. Pengaturan dan
audio tetap ada.

## Perangkat yang didukung

KlikDash butuh **Android 7.0 atau lebih baru** dan dirancang untuk layar **1280×720 landscape**.
Bagian yang khusus headunit (launcher default, tidur/bangun, Zlink, ksmd) ditujukan untuk firmware NWD. Bagian ini
berjalan lewat ADB headunit itu sendiri, jadi USB debugging harus aktif; headunit yang bertanya "Allow USB
debugging?" didukung, dan di Android 11 ke atas ADB biasanya perlu dibuka sekali: tanpa komputer lewat Wireless
debugging, atau dari komputer dengan `adb tcpip 5555` (lihat [docs/INSTALL.id.md](docs/INSTALL.id.md)).

| Perangkat | Layar | Android | Status |
|---|---|---|---|
| NWD K2401 (Allwinner sun50iw10) | 1280×720 | 10 | ✅ diuji di perangkat asli |
| Headunit lain dengan firmware NWD | 1280×720 | 7+ | ⚠️ seharusnya jalan, belum diuji |
| Headunit Android lain (FYT, MTK, Rockchip, …) | 1280×720 | 7+ | ⚠️ launcher, Alkitab, Saat Teduh, cuaca, dan pembersih bloatware jalan; penyetelan khusus NWD tidak berlaku |
| Ukuran layar lain atau layar portrait | 800×480 ke atas | 7+ | ⚠️ tata letak menyesuaikan (dicek di emulator berbagai ukuran), belum diuji di perangkat asli |

Di Android 7.0–8.1 (dicek di emulator, belum di headunit asli) semua fitur jalan, hanya Hemat Daya yang lebih
lemah: Android 8.1 ke bawah belum punya pembatasan latar yang ketat, jadi aplikasi yang diblokir hanya dihentikan
paksa dan dilarang berjalan di latar.

Zlink dipakai dengan CarPlay nirkabel di iPhone; Android Auto belum diuji. Laporan dari headunit lain sangat membantu:
buka issue dengan menyebut model, ukuran layar, dan versi Android.

## Perubahan pada headunit

Semua yang diubah KlikDash, dan cara mengembalikannya. **KlikDash tidak menghapus atau mematikan aplikasi apa
pun**; ia mengganti tampilan home, dan fitur Hemat Daya (opsional) hanya melarang aplikasi pilihan Anda berjalan
di latar.

| Perubahan | Kapan | Cara mengembalikan |
|---|---|---|
| Launcher default `persist.nwd.launcher.default=com.ashafizullah.klikdash` (NWD) dan preferensi HOME | Saat Anda mengetuk **JADIKAN TAMPILAN UTAMA** | **Pengaturan › Launcher › SISTEM › LAUNCHER BAWAAN**, atau `adb shell setprop persist.nwd.launcher.default com.android.launcher` |
| ksmd dimatikan | Setiap boot, selama KlikDash jadi tampilan home (butuh ADB aktif) | Kembali ke launcher bawaan atau uninstall KlikDash, lalu reboot |
| Zlink dikembalikan ke home bila terbuka sendiri | 3 menit pertama setelah boot atau bangun dari tidur | Sama seperti di atas |
| Aplikasi dilarang jalan di latar (`appops RUN_ANY_IN_BACKGROUND/RUN_IN_BACKGROUND ignore`) | Hanya untuk aplikasi yang Anda nyalakan di **HEMAT DAYA**, atau atas permintaan ke TANYA AI | Ketuk aplikasinya lagi, atau **KEMBALIKAN SEMUA** |
| Kunci ADB KlikDash diizinkan (headunit yang bertanya "Allow USB debugging?") | Sekali, saat Anda mencentang **Always allow** pertama kali KlikDash butuh ADB | **Pengaturan › Opsi pengembang › Cabut otorisasi debug USB** (komputer yang pernah diizinkan juga ikut dicabut) |
| KlikDash diperbarui dengan `pm install` | Hanya saat Anda mengetuk **Unduh & pasang** di Pengaturan | Pasang APK lama dengan `adb install -r -d` |

Launcher NWD lama **tidak dihapus**. Prosesnya tetap ada karena juga menangani info mobil dari CAN.

## Catatan

- **Laporan crash.** Bila KlikDash tertutup karena error, pesan error, jejak kode, versi, dan model headunit dikirim
  ke pengembang saat online berikutnya (tanpa lokasi atau data pribadi; dikaitkan ke akun KlikBeam hanya bila
  headunit terhubung). Disimpan 30 hari. Matikan lewat **PENGATURAN › PEMBARUAN › LAPORAN CRASH**.
- **Privasi dan biaya asisten suara.** Ucapan Anda ditranskripsi oleh pengenal yang dipilih di **Pengenalan
  suara**: Android (aplikasi Google, diproses Google) atau ElevenLabs Scribe. Teksnya, beserta
  daftar nama aplikasi terpasang, jam sekarang, dan lokasi bila perintahnya butuh, dikirim ke penyedia AI profil
  yang aktif. Pemakaian ditagihkan ke akun Anda sendiri. Tidak ada yang lewat server KlikDash. AI bisa keliru:
  periksa apa yang dilakukannya, dan jangan andalkan untuk hal yang menyangkut keselamatan.
- **Suara dan pengenal suara Android (opsional).** **Suara jawaban** dan **Pengenalan suara** masing-masing bisa
  ANDROID atau ELEVENLABS. ANDROID memakai mesin headunit sendiri lewat API standar Android, jadi tidak butuh akun
  ElevenLabs. Bila headunit belum punya, ketuk ANDROID untuk membuka aplikasinya di Play Store:
  [Speech Recognition & Synthesis](https://play.google.com/store/apps/details?id=com.google.android.tts) (Speech Services by Google) untuk berbicara dan
  [aplikasi Google](https://play.google.com/store/apps/details?id=com.google.android.googlequicksearchbox) untuk mendengar.
  Keduanya aplikasi terpisah dan gratis dari Google dengan ketentuan Google sendiri; KlikDash tidak menyertakan
  atau menyebarkannya ulang. Setelah suara bahasa Indonesia diunduh di Speech Recognition & Synthesis, jawaban
  dibacakan offline; ucapan yang dikenali aplikasi Google diproses Google. Firmware yang memblokir pembaruan Google
  Play services (seperti NWD) bisa membuat aplikasi Google meminta pembaruan; pengenal suaranya tetap berfungsi.
- **Keamanan.** ADB WiFi yang aktif memberi akses penuh ke headunit. Hanya sambungkan headunit ke jaringan
  pribadi (misalnya hotspot HP sendiri), jangan ke WiFi publik.
## Disclaimer

**Gunakan dengan risiko sendiri.** Perangkat lunak ini diberikan "apa adanya", tanpa jaminan apa pun
(lihat [LICENSE](LICENSE)).

> ⚠️ **Uji dulu sebelum berkendara.** Setelah memasang KlikDash, dalam keadaan mobil diam, pastikan kamera mundur, kamera 360°, peringatan pintu terbuka CAN, tombol setir, radio, dan telepon Bluetooth berjalan normal. Jangan berkendara dengan kamera mundur yang tidak berfungsi, dan jangan mengoperasikan layar sambil menyetir.

- Mengganti launcher default dapat dikembalikan kapan saja lewat **⚙ › SISTEM › LAUNCHER BAWAAN**.
- KlikDash adalah proyek komunitas dan tidak berafiliasi dengan maupun didukung oleh NWD.

## Untuk developer

Struktur kode, build tanpa Gradle, modul Alkitab & Saat Teduh, kalender liturgi, cuaca Open-Meteo, serta pembersih ADB (`CleanYourHeadunit`): lihat **[docs/DEVELOPMENT.id.md](docs/DEVELOPMENT.id.md)**.

## Kredit & apresiasi (Shout-out)

- **Kreator Asli KlikDash:** **[Adam Suchi Hafizullah](https://github.com/ashafizullah)** ([`ashafizullah/klikdash`](https://github.com/ashafizullah/klikdash)) — pencipta dan penulis arsitektur KlikDash (Java murni tanpa library eksternal), HUD trip/kecepatan, asisten suara, dan merilisnya secara terbuka di bawah Lisensi MIT (`LICENSE`).
- **Pembersih Headunit & Diagnostik ADB:** **[vickyvirgian](https://github.com/vickyvirgian)** ([`vickyvirgian/CleanYourHeadunit`](https://github.com/vickyvirgian/CleanYourHeadunit)) — inspirasi dan dasar sistem deteksi ADB, aturan keamanan paket, serta pembersih headunit di tab Cleaner.
- **Catatan Edisi Komunitas:** Menggantikan modul religi sebelumnya dengan Alkitab 66 kitab (`WEB` & `TB`), Renungan Pagi/Malam, kalender liturgi Gregorian, jam doa kanonik, prakiraan cuaca Open-Meteo, wallpaper kustom, serta diagnostik `CleanYourHeadunit` terintegrasi. *Modifikasi komunitas independen; tidak berafiliasi atau disponsori langsung oleh penulis upstream.*

## Sumber & lisensi

- **Kode:** [MIT](LICENSE).
- **Font:** [SIL Open Font License 1.1](assets/licenses/): Big Shoulders, Martian Mono, dan Literata (via Google Fonts).
- **Teks Alkitab:** World English Bible (WEB, Public Domain) penuh offline; Terjemahan Baru Indonesia (TB) via [bolls.life](https://bolls.life).
- **Cuaca:** Prakiraan & pencarian kota via [Open-Meteo](https://open-meteo.com).
- **Jam Doa & Kalender Liturgi:** Perhitungan matahari NOAA (`SunTimes.java`) dan Computus Paskah Gregorian (`LiturgicalCalendar.java`).
- **Pembersih Headunit & Diagnostik ADB:** Diadaptasi dari [CleanYourHeadunit](https://github.com/vickyvirgian/CleanYourHeadunit).

Proyek ini tidak berafiliasi dengan NWD, Zjinnova (Zlink), Apple, Google, Anthropic, OpenAI, ElevenLabs, maupun TinyFish. Nama produk adalah merek dagang pemiliknya.

<p>
  <a href="https://github.com/ashafizullah"><img src="https://github.com/ashafizullah.png?size=64" width="32" height="32" alt="" align="left" style="border-radius:50%"></a>
  &nbsp;KlikDash asli dibuat oleh <a href="https://github.com/ashafizullah"><b>Adam Suchi Hafizullah</b></a> (<a href="https://github.com/ashafizullah/klikdash">repo upstream</a>)
</p>
