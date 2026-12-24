# KlikDash for developers

[English](DEVELOPMENT.md) | [Bahasa Indonesia](DEVELOPMENT.id.md) · back to the [README](../README.md)

## Structure

```
klikdash/
├── AndroidManifest.xml
├── build.sh                  build + install on the headunit
├── klikdash.keystore         APK signing key (do not lose it, see Notes)
├── src/com/ashafizullah/klikdash/   grouped by feature; each class starts with a comment explaining it
│   ├── Home*.java, LiturgicalCalendar, DailyVerse, Welcome, ScreenLock, Screensaver   launcher: tiles, drawer, clock panel, liturgical calendar, daily verse, welcome card, PIN lock, screensaver
│   ├── SunTimes, PrayerHours, DevotionAlarm, Clock   solar astronomy, Christian prayer hours (Fixed/Solar), alerts, GPS clock
│   ├── Bible*.java              66-book Bible reader (WEB & TB) and background TTS player
│   ├── MediaNotch, MediaListener   home player notch: Bible, Devotions, other apps' music (MediaSession)
│   ├── Devotion*.java           morning & evening devotions: Scripture reading, prayers, creed, counter, TTS player
│   ├── SettingsActivity, PowerPanel   settings: launcher, power saver
│   ├── HeadunitCatalog, HeadunitPolicy, AdbProbe, HeadunitExecutor, CleanerPanel   bloatware cleaner & ADB diagnostics (CleanYourHeadunit)
│   ├── WeatherReading, WeatherStore   Open-Meteo weather & forecast (DOT DRIVE integration)
│   ├── Ask*, Ai*.java           TANYA AI: voice, car commands, profiles & encrypted API keys, settings tab
│   ├── Beam*.java               KlikBeam (beta): phone screen mirroring over WiFi
│   ├── Theme, Lang, Key, Notice   theme palette, interface language, buttons, notices
│   └── Updater, UpdatedReceiver, HomeSwitch, Guard, Tweaks, Compat   updates, home screen switch, safe mode, local ADB, Android 7–8
├── res/                      theme, vector icons, ISRG root certificates for Android 7.0 (network_security.xml)
├── assets/
│   ├── devotion.json         bilingual morning & evening Christian devotions (ID/EN)
│   ├── bible-web.tsv.gz      World English Bible 66-book complete offline corpus (Public Domain)
│   ├── bible-tb-starter.tsv.gz   Indonesian Terjemahan Baru offline starter chapters
│   ├── display.ttf           Big Shoulders (clock, labels)
│   ├── mono.ttf              Martian Mono (small numbers)
│   ├── serif.ttf             Literata (Scripture & Devotions; instanced & subset)
│   ├── static/               static instances of display/mono for Android 7–8.1 (tools/build_static_fonts.py)
│   └── licenses/             SIL OFL text for each font (shipped inside the APK)
├── tools/build_static_fonts.py  builds assets/static/ (needs fonttools)
├── tools/test/               JVM unit tests (`TripRecorderTest.java`, `RunTests.java`)
├── design/                   README header (`header.html`)
└── LICENSE                   MIT (code); fonts stay under the OFL
```

## Requirements

- macOS with JDK 17 and the Android SDK (`build-tools/36.0.0`, `platforms/android-35`) in
  `~/Library/Android/sdk` or `$ANDROID_HOME`.
- `adb`. The headunit is reached over **ADB WiFi** (`192.168.1.17:5555`), because its USB port works in
  host mode.

## Build & install

`build.sh` works cross-platform on Windows Git Bash, Linux, and macOS using `aapt2`, `javac`, `d8`, `zipalign`, and `apksigner` with zero external Gradle/library dependencies:

```bash
adb connect 192.168.1.17:5555
./build.sh              # build only → build/klikdash.apk
./build.sh release      # signed release APK → build/klikdash-<version>.apk
./build.sh install      # build, install, grant location, make it the home app
DEVICE=1.2.3.4:5555 ./build.sh install   # if the headunit's IP changes
DEBUGGABLE=1 ./build.sh install          # debuggable build, needed for the adb TANYA AI tests (see AskActivity)
```

Always install with `./build.sh install`. With a plain `adb install`, the home preference can be lost until
`set-home-activity` is run again.

## Bible & Devotions Data

World English Bible (WEB, Public Domain) is bundled completely offline in `assets/bible-web.tsv.gz`.
Indonesian Terjemahan Baru (TB) includes curated starter chapters in `assets/bible-tb-starter.tsv.gz`, fetches
individual chapters on demand from `bolls.life`, and supports 1-tap full offline download via streaming `JsonReader` (`BibleData.java`).
Morning & Evening Devotions are bundled offline in `assets/devotion.json`.

## Translations

The interface is in Indonesian (`res/values/strings_*.xml`, the default) and English
(`res/values-en/strings_*.xml`), chosen in **⚙ › Launcher › TAMPILAN › BAHASA** and not from the system language (`Lang.java`).
- Every new piece of UI text goes into **both** folders under the same name. Use positional arguments
  (`%1$s`) and `<plurals>` for counts. Never compare or save displayed text: keep a separate key.
- Activities, `BibleService`, and `DevotionService` wrap their context in `attachBaseContext`. Receivers and the application context
  call `Lang.wrap(c)` before `getString`.
- The voice assistant has its own language (`AiStore`, **⚙ › Asisten AI**). Its prompts and spoken replies are in
  `strings_assistant.xml` and are read with `Lang.wrap(c, AiStore.lang(c))`.

## Firmware-specific behaviour

- **Default launcher.** The NWD firmware ignores Android's home choice and uses
  `persist.nwd.launcher.default` (`PackageManagerService.chooseBestActivity`).
- **Direct boot.** During boot, the encrypted storage (FBE) stays locked for a few seconds, and only
  `directBootAware` launchers can be chosen. That is why `HomeActivity` is directBootAware and keeps its
  settings in DE storage. The app list is reloaded after `ACTION_USER_UNLOCKED`.
- **System commands.** Turning off ksmd and returning to home need system privileges. `Tweaks.java` runs
  them through the device's own ADB (`127.0.0.1`), without modifying the system partition, so ADB must be
  enabled on the headunit. If ADB is off, these two tweaks are skipped and everything else still works.
- **The headunit sleeps rather than shuts down.** On ACC off the headunit only goes to sleep, so the
  "just started" window for Zlink also begins on `SCREEN_ON`, `com.nwd.ACTION_AUTO_SLEEP_WAKE_STATE`, and
  `com.nwd.android.ACTION_SYSTEM_AUTO_WAKEUP`.
- **Zlink and WiFi.** On startup, the Zlink service turns on a hotspot for wireless CarPlay, and the WiFi
  chip cannot run a hotspot and client WiFi at the same time. While wireless CarPlay is active, **WiFi is
  off** and the headunit cannot be reached from a computer. To use ADB, turn WiFi on manually.

## Notes

- **The city name is not detected automatically**, because the geocoder on this device returns no results.
  It can be set manually and is kept while the position stays within 15 km:
  ```bash
  adb shell am start -n com.ashafizullah.klikdash/.HomeActivity --es lat -6.1754 --es lon 106.8272 --es city "Jakarta"
  ```
- **`klikdash.keystore`** (alias `klikdash`) must be backed up somewhere safe, for example as a password-manager
  attachment. It is not in the repo. Its password is in the **macOS Keychain** (service `klikdash-keystore`):
  `security find-generic-password -a klikdash -s klikdash-keystore -w`. For CI, set the `KLIKDASH_KS_PASS`
  env variable. An APK signed with a different key cannot update KlikDash; you would have to uninstall
  first, and uninstalling also deletes downloaded offline Bible data. A fresh clone without a keystore gets a new
  key generated by `build.sh`.

## README header

`design/header.png` (EN) and `design/header.id.png` (ID) are rendered from `design/header.html` using real
headunit screenshots:

```bash
cd design
for l in en id; do
  out=header.png; [ $l = id ] && out=header.id.png
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --hide-scrollbars \
    --window-size=1280,640 --force-device-scale-factor=2 --virtual-time-budget=5000 \
    --screenshot="$PWD/$out" "file://$PWD/header.html?lang=$l"
done
```
