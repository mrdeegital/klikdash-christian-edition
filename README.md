<p align="center">
  <h1>KlikDash</h1>
</p>

<p align="center">
  A free, open-source lightweight launcher for Android car headunits (Android 7 or newer): an instrument-panel home screen with GPS speed, Christian Liturgical calendar, Prayer Hours, Offline Bible &amp; Devotions, Open-Meteo Weather, Custom Wallpaper, Headunit Cleaner &amp; ADB diagnostics, and an optional AI voice assistant. No account needed.
</p>

<p align="center">
  ⚠️ <b>Unofficial.</b> KlikDash is a community-made launcher. It is not made, endorsed or supported by NWD or any headunit manufacturer.
</p>

<p align="center">
  <a href="https://github.com/mrdeegital/klikdash-christian-edition/releases/latest"><img src="https://img.shields.io/github/v/release/mrdeegital/klikdash-christian-edition?label=release" alt="Release"></a>
  <a href="https://github.com/mrdeegital/klikdash-christian-edition/releases"><img src="https://img.shields.io/github/downloads/mrdeegital/klikdash-christian-edition/total?color=1fa77a" alt="Downloads"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/mrdeegital/klikdash-christian-edition?color=blue" alt="MIT License"></a>
  <img src="https://img.shields.io/badge/Android-7%2B-3DDC84?logo=android&logoColor=white" alt="Android 7+">
  <img src="https://img.shields.io/badge/tested%20on-NWD%20K2401%20%C2%B7%201280%C3%97720-lightgrey" alt="Tested on NWD K2401, 1280x720">
  <br>
  <img src="https://img.shields.io/badge/idle%20CPU-~0%25-FFB000" alt="Idle CPU around 0%">
  <img src="https://img.shields.io/badge/offline-after%20first%20download-FFB000" alt="Works offline after the first download">
  <img src="https://img.shields.io/badge/UI-Indonesian%20%7C%20English-lightgrey" alt="Indonesian or English user interface">
</p>

<p align="center">
  <a href="https://trakteer.id/adamshafizullah/tip"><img src="https://img.shields.io/badge/Buy%20me%20an%20AI%20token-Trakteer-C02E2E?style=for-the-badge" alt="Buy me an AI token on Trakteer"></a>
</p>

<p align="center">
  Part of <a href="https://klikapps.ashafizullah.com"><b>Klik Apps</b></a>, a collection of free and open-source apps: <a href="https://klikapps.ashafizullah.com">klikapps.ashafizullah.com</a>
</p>

<p align="center">
  <b>English</b> | <a href="README.id.md">Bahasa Indonesia</a><br>
  <sub>Community project, not affiliated with NWD.</sub>
</p>

> **Modified Community Edition — Shout-out to Original Creator**  
> This repository is a custom **Christian & CleanYourHeadunit Edition** fork built on top of **[KlikDash](https://github.com/ashafizullah/klikdash)** (`v1.10.6`, MIT License), originally created by **[Adam Suchi Hafizullah](https://github.com/ashafizullah)**. Huge credit and appreciation to Adam for the lightweight pure-Java headunit launcher architecture, NWD hardware/trip integration, and open-source foundation.  
> Upstream ADB diagnostics & debloater workflows (`CleanerPanel`) are adapted from **[CleanYourHeadunit](https://github.com/vickyvirgian/CleanYourHeadunit)** by **[vickyvirgian](https://github.com/vickyvirgian)**.

## Screenshots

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

## About

KlikDash replaces the headunit's stock launcher with a static instrument-panel home screen (~0–1% CPU,
~30 MB RAM). Plain Java, no libraries. The interface is in Indonesian or English (**⚙ › Launcher › TAMPILAN / DISPLAY › BAHASA / LANGUAGE**), and the
voice assistant has its own language setting. On the NWD K2401 it was built on, the
stock launcher renders a 3D animation nonstop (~40% CPU).

## Features

- **Home:** large clock, speed from GPS, Gregorian date, Christian Liturgical season & feast calendar, Open-Meteo weather readout, custom wallpaper background, CPU temperature, and up to 11 shortcuts you can rearrange by long-pressing (show 12, 9, 6 or 4 shortcuts).
- **Prayer Hours:** five daily Christian prayer hours (Lauds, Terce, Midday, Vespers, Compline) in Fixed or Solar (sunrise/sunset) schedule mode, live countdown and overlay reminders.
- **Holy Bible:** all 66 Old & New Testament books (English World English Bible bundled completely offline, Indonesian Terjemahan Baru starter chapters offline + instant per-chapter streaming + 1-tap full offline download), verse-by-verse TTS audio playback.
- **Devotions (Saat Teduh):** Morning and Evening Christian readings, Scripture psalms, prayers, guided repeat counter, and TTS audio playback.
- **Headunit Cleaner & ADB:** integrated safe debloater catalog, Root (`su`) / Local ADB / LAN ADB controller, active launcher & keyboard protection, and verified package disable/restore history.
- **Player notch:** while Bible audio, Devotions or music from another app (Spotify, YouTube Music, ...) plays, a small bar at the top of the home shows what is playing, with pause and next.
- **KlikBeam phone mirroring:** show your phone's screen on the headunit over Wi-Fi with the KlikBeam app
  ([Android](https://play.google.com/store/apps/details?id=com.ashafizullah.klikbeam),
  [iPhone](https://apps.apple.com/id/app/klikbeam/id6826742960)). Pair by scanning the QR code or typing the 6-digit
  code (**⚙ › KLIKBEAM**). Full screen, or a floating window over Maps that you move with a finger and resize with two.
  Turn on **BUKA OTOMATIS / OPEN AUTOMATICALLY** (off by default) and the receiver opens by itself when the phone
  starts mirroring; closing it stops mirroring on the phone.
  Mirroring is **free**, and the receiver is part of KlikDash (MIT). KlikBeam has an optional **Pro** subscription
  only for account features that run on its server (1-year trip history, up to 5 cars, statistics and export,
  maintenance reminders); nothing in KlikDash is locked behind it.
- **Quick panel:** tap **☰** at the top left of the home screen, or swipe in from the left edge: media volume,
  screen brightness, split screen, screensaver now, and **⚙ SETTINGS**.
- **Split screen:** two apps side by side, for example YouTube and Maps (**☰ › SPLIT SCREEN**). Drag the handle in
  the middle to resize; tap it to close one app, swap sides, or close both. Needs the headunit's USB debugging.
- **Power saver:** stop apps such as Netflix or Spotify from running in the background.
- **Voice assistant TANYA AI / ASK AI (optional):** say *"read John 3:16"*, *"navigate to the nearest church with
  Waze"* or *"open Zlink"*. Bring your own Claude or OpenAI-compatible key; it listens and speaks with the
  headunit's free Android voice or with ElevenLabs, and looks up current information on the web (Claude's web
  search, or free TinyFish search for any provider).
- **Screen lock:** a 4-digit PIN (**⚙ › Launcher › HOME › KUNCI LAYAR / SCREEN LOCK**) and a padlock on the home screen,
  so children cannot open apps or change settings. The clock and prayer hours stay visible.
- **Screensaver:** the clock and date on black or your own photo, shown after the home screen has been untouched for
  30 seconds to 10 minutes (**⚙ › Launcher › SCREENSAVER**). Never covers other apps such as Maps or CarPlay.
- **Settings & updates:** **⚙ SETTINGS** in the quick panel (**☰**; before 1.9.8 a ⚙ button on the home screen), written
  **⚙ › …** in this guide; four themes (AMBER, EMERALD, DAY, and GLOSSY with glass
  panels), optionally switching between a day and a night theme with the sun; **CEK UPDATE / CHECK UPDATE** installs new versions without a computer, and the optional automatic check
  (off by default) offers them by itself when the headunit turns on.

## Install

▶️ **[Video tutorial on YouTube](https://youtu.be/sSRKIyC3Ato)** (5 minutes, Indonesian with subtitles) ·
👉 **[Step-by-step guide](docs/INSTALL.md)** with screenshots and FAQ ·
📺 **[All video tutorials](https://www.youtube.com/playlist?list=PLEAZ252hW8a4)**: install, TANYA AI / ASK AI, TinyFish web search, updates, USB and Wireless debugging

[![KlikDash install tutorial on YouTube](docs/img/video.png)](https://youtu.be/sSRKIyC3Ato)

1. Download `klikdash-<version>.apk` from [Releases](https://github.com/mrdeegital/klikdash-christian-edition/releases/latest) and
   copy it to a USB stick.
2. On the headunit, open the APK in the file manager and tap **INSTALL**, then **OPEN**.
3. Tap the yellow **JADIKAN TAMPILAN UTAMA / SET AS HOME SCREEN** button (on NWD firmware
   this needs USB debugging on).
4. With internet on, open **Holy Bible / Alkitab** and tap **GET TB / UNDUH TB** if you want the full Indonesian TB Bible offline (English WEB is already bundled offline).
5. Go through the [test-before-you-drive checklist](#disclaimer) with the car parked.

Updating: **⚙ › PEMBARUAN / UPDATES › CEK UPDATE / CHECK UPDATE** (before 1.8.9 under **⚙ › Launcher**), or install the new APK over the old one.
Settings and audio are kept.

## Supported devices

KlikDash needs **Android 7.0 or newer** and is designed for a **1280×720 landscape** screen. The
headunit-specific parts (default launcher, sleep/wake, Zlink, ksmd) target NWD firmware. They run through the
headunit's own ADB, so USB debugging must be on; headunits that ask "Allow USB debugging?" are supported, and on
Android 11 and later ADB usually has to be opened once: without a computer over Wireless debugging, or from a
computer with `adb tcpip 5555` (see [docs/INSTALL.md](docs/INSTALL.md)).

| Device | Screen | Android | Status |
|---|---|---|---|
| NWD K2401 (Allwinner sun50iw10) | 1280×720 | 10 | ✅ tested on a real device |
| Other headunits with NWD firmware | 1280×720 | 7+ | ⚠️ should work, not tested |
| Other Android headunits (FYT, MTK, Rockchip, …) | 1280×720 | 7+ | ⚠️ launcher, Bible, devotions, weather & debloater work; NWD-specific tweaks do not apply |
| Other screen sizes or portrait screens | 800×480 and up | 7+ | ⚠️ the layout adapts (checked on an emulator at several sizes), not tested on a real device |

On Android 7.0–8.1 (checked on an emulator, not yet on a real headunit) everything works, except that the
Power Saver is weaker: Android 8.1 and older lack the stricter background restriction, so blocked apps are only
force-stopped and denied background running.

Zlink was used with wireless CarPlay on an iPhone; Android Auto has not been tested. Reports from other headunits are
welcome: please open an issue with the model, screen size and Android version.

## Changes made on the headunit

Everything KlikDash changes, and how to undo it. **KlikDash does not uninstall or disable any apps**; it
replaces the home screen, and the optional power saver only stops apps you pick from running in the background.

| Change | When | How to undo it |
|---|---|---|
| Default launcher `persist.nwd.launcher.default=com.ashafizullah.klikdash` (NWD) and HOME preference | When you tap **JADIKAN TAMPILAN UTAMA / SET AS HOME SCREEN** | **Settings › Launcher › SISTEM / SYSTEM › LAUNCHER BAWAAN / STOCK LAUNCHER**, or `adb shell setprop persist.nwd.launcher.default com.android.launcher` |
| ksmd turned off | Every boot, while KlikDash is the home screen (needs ADB on) | Switch back to the stock launcher or uninstall KlikDash, then reboot |
| Zlink sent back to home when it opens by itself | First 3 minutes after boot or wake-up | Same as above |
| Apps blocked from running in the background (`appops RUN_ANY_IN_BACKGROUND/RUN_IN_BACKGROUND ignore`) | Only for apps you switch on in **HEMAT DAYA / POWER SAVER**, or ask TANYA AI / ASK AI to | Tap the app again, or **KEMBALIKAN SEMUA / RESTORE ALL** |
| KlikDash's ADB key allowed (headunits that ask "Allow USB debugging?") | Once, when you tick **Always allow** the first time KlikDash needs ADB | **Settings › Developer options › Revoke USB debugging authorizations** (this also removes computers you allowed) |
| KlikDash updated with `pm install` | Only when you tap **Unduh & pasang / Download & install** in Settings | Install an older APK with `adb install -r -d` |

The old NWD launcher is **not removed**. Its process stays because it also handles car info from the CAN bus.

## Notes

- **Crash reports.** When KlikDash closes because of an error, it sends the error message, stack trace, version and
  headunit model to the developer the next time it is online (no location or personal data; linked to a KlikBeam
  account only if the headunit is linked). Kept 30 days. Turn it off under **SETTINGS › UPDATES › CRASH REPORTS**.
- **Voice assistant privacy and cost.** What you say is transcribed by the recognizer chosen under
  **PENGENALAN SUARA / SPEECH RECOGNITION**: Android (the Google app, processed by Google) or ElevenLabs Scribe.
  The text, with the list of installed app names, the current time and, when a command needs it, the location,
  goes to the AI provider of the active profile. Usage is billed to your own accounts. Nothing goes through a
  KlikDash server. The AI can be wrong: check what it did, and do not rely on it for anything safety-critical.
- **Android voice and speech recognition (optional).** **SUARA JAWABAN / ANSWER VOICE** and **PENGENALAN SUARA /
  SPEECH RECOGNITION** each choose ANDROID or ELEVENLABS. ANDROID uses the headunit's own engines through the
  standard Android API, so no ElevenLabs account is needed. If the headunit has none, tapping ANDROID opens the app
  in the Play Store:
  [Speech Recognition & Synthesis](https://play.google.com/store/apps/details?id=com.google.android.tts) (Speech
  Services by Google) to speak and the [Google app](https://play.google.com/store/apps/details?id=com.google.android.googlequicksearchbox)
  to listen. Both are separate, free apps from Google under Google's own terms; KlikDash does not include or
  redistribute them. With the Indonesian voice downloaded in Speech Recognition & Synthesis, answers are spoken
  offline; what the Google app recognizes is processed by Google. Firmware that blocks Google Play services updates
  (such as NWD) may make the Google app ask for one; recognition still works.
- **Security.** Enabled ADB over WiFi gives full access to the headunit. Only connect the headunit to a
  private network (such as your own phone's hotspot), never to public WiFi.

## Disclaimer

**Use at your own risk.** This software is provided "as is", without warranty of any kind (see [LICENSE](LICENSE)).

> ⚠️ **Test before you drive.** After installing KlikDash, with the car parked, check that all of these still work:
> - **Reverse camera**, **360° camera** (if fitted), **CAN door warnings**, **steering-wheel buttons**, **radio & Bluetooth calls**.
> - Do not operate the screen while driving. Changing the default launcher and system settings is reversible via **⚙ › SYSTEM › STOCK LAUNCHER**.

## For developers

Code structure, building without Gradle, Christian liturgical & Bible data, and how NWD firmware behaves: see **[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)**.

## Credits & shout-outs

- **Original KlikDash Creator:** **[Adam Suchi Hafizullah](https://github.com/ashafizullah)** ([`ashafizullah/klikdash`](https://github.com/ashafizullah/klikdash)) — designed and built the pure-Java instrument-panel launcher, hardware/trip HUD, voice assistant core, and open-sourced the codebase under the MIT License (`LICENSE`).
- **Headunit Debloater & ADB Tools:** **[vickyvirgian](https://github.com/vickyvirgian)** ([`vickyvirgian/CleanYourHeadunit`](https://github.com/vickyvirgian/CleanYourHeadunit)) — source of the ADB probe, safety policy rules, and package debloat workflow adapted into the Cleaner tab.
- **Community Edition Notes:** Replaces prior religious modules with offline/online Bible (`WEB` & `TB`), Morning/Evening Devotions, Gregorian liturgical calendar, canonical prayer hours, Open-Meteo weather telemetry, custom background wallpaper support, and integrated `CleanYourHeadunit` diagnostics. *Independent community build; not officially endorsed by the upstream authors.*

## Sources & licenses

- **Code:** [MIT](LICENSE).
- **Fonts:** [SIL Open Font License 1.1](assets/licenses/): Big Shoulders, Martian Mono, and Literata (via Google Fonts).
- **Bible Texts:** World English Bible (WEB, Public Domain) bundled compressed offline; Indonesian Terjemahan Baru (TB) & per-chapter API via [bolls.life](https://bolls.life).
- **Weather:** Forecast & city geocoding via [Open-Meteo](https://open-meteo.com).
- **Prayer hours & Astronomy:** NOAA solar equations (`SunTimes.java`) and Western Gregorian Easter Computus (`LiturgicalCalendar.java`).
- **Headunit Debloater & ADB Diagnostics:** Adapted from [CleanYourHeadunit](https://github.com/vickyvirgian/CleanYourHeadunit).

This project is not affiliated with NWD, Zjinnova (Zlink), Apple, Google, Anthropic, OpenAI, ElevenLabs, or TinyFish. Product names are trademarks of their owners.

<p>
  <a href="https://github.com/ashafizullah"><img src="https://github.com/ashafizullah.png?size=64" width="32" height="32" alt="" align="left" style="border-radius:50%"></a>
  &nbsp;Original KlikDash created by <a href="https://github.com/ashafizullah"><b>Adam Suchi Hafizullah</b></a> (<a href="https://github.com/ashafizullah/klikdash">upstream repo</a>)
</p>
