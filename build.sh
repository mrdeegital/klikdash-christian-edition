#!/bin/bash
# Build KlikDash tanpa Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
# Pakai: ./build.sh            (build saja)
#        ./build.sh install    (build + pasang ke headunit, jadikan launcher default)
#        DEBUGGABLE=1 ./build.sh install   (sama, tapi debuggable: untuk uji TANYA lewat adb, lebih lambat)
#        ./build.sh release    (APK rilis siap install -> build/klikdash-<versi>.apk)
set -euo pipefail
cd "$(dirname "$0")"

VERSION_NAME=${VERSION_NAME:-1.10.6}
VERSION_CODE=${VERSION_CODE:-81}

to_native() {
    if command -v cygpath >/dev/null 2>&1; then
        cygpath -m "$1"
    else
        printf '%s' "$1"
    fi
}

find_sdk() {
    for cand in "${ANDROID_HOME:-}" "${ANDROID_SDK_ROOT:-}" \
        "${LOCALAPPDATA:-}/Android/Sdk" "$HOME/Library/Android/sdk" "$HOME/Android/Sdk"; do
        if [ -n "$cand" ] && [ -d "$cand/build-tools" ] && [ -d "$cand/platforms" ]; then
            to_native "$cand"
            return 0
        fi
    done
    echo "Android SDK tidak ditemukan. Set ANDROID_HOME terlebih dahulu." >&2
    exit 1
}

SDK=$(find_sdk)
BT=""
for v in 36.0.0 35.0.0 34.0.0; do
    if [ -d "$SDK/build-tools/$v" ]; then BT="$SDK/build-tools/$v"; break; fi
done
[ -n "$BT" ] || BT=$(ls -1d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -n1)

JAR=""
for p in android-35 android-36 android-34; do
    if [ -f "$SDK/platforms/$p/android.jar" ]; then JAR="$SDK/platforms/$p/android.jar"; break; fi
done
[ -n "$JAR" ] || JAR=$(ls -1 "$SDK"/platforms/android-*/android.jar 2>/dev/null | sort -V | tail -n1)
[ -d "$BT" ] && [ -f "$JAR" ] || { echo "build-tools atau android.jar tidak ditemukan di $SDK" >&2; exit 1; }
JAR_NATIVE=$(to_native "$JAR")

tool_bin() {
    local base="$1"
    for ext in "" ".exe" ".bat"; do
        if [ -f "$base$ext" ]; then
            printf '%s' "$base$ext"
            return 0
        fi
    done
    echo "Tool tidak ditemukan: $base" >&2
    exit 1
}

AAPT2=$(tool_bin "$BT/aapt2")
D8=$(tool_bin "$BT/d8")
ZIPALIGN=$(tool_bin "$BT/zipalign")
APKSIGNER=$(tool_bin "$BT/apksigner")
ADB=$(tool_bin "$SDK/platform-tools/adb")

PY=""
for p in python3 python; do
    if "$p" -c "import sys, zipfile" >/dev/null 2>&1; then PY="$p"; break; fi
done

DEVICE=${DEVICE:-192.168.1.17:5555}
MODE=${1:-}

rm -rf build
mkdir -p build/classes build/dex build/gen/com/ashafizullah/klikdash
# Saat build: batas bawah jam yang masuk akal untuk Clock (jam headunit tanpa baterai jam mulai dari tanggal build firmware).
printf 'package com.ashafizullah.klikdash;\n\nfinal class Built {\n    static final long TIME = %s000L;\n\n    private Built() { }\n}\n' \
    "$(date +%s)" > build/gen/com/ashafizullah/klikdash/Built.java

"$AAPT2" compile --dir res -o build/res.zip
mkdir -p build/assets
cp -R assets/. build/assets/

# Bawaan tanpa android:debuggable: Android tidak pernah mengompilasi AOT aplikasi debuggable (dexopt turun ke "quicken")
# dan ART menjalankannya lebih lambat (cold start home +-1,5 dtk vs +-1,1 dtk di headunit K2401).
# DEBUGGABLE=1 ./build.sh install: build pengembangan debuggable, untuk uji TANYA lewat adb (lihat AskActivity).
DEBUG_FLAG=""; [ "$MODE" != "release" ] && [ "${DEBUGGABLE:-0}" = "1" ] && DEBUG_FLAG="--debug-mode"
# PKG=com.ashafizullah.klikdash.demo ./build.sh release: salinan dengan nama paket lain (mis. rekam tutorial "pasang pertama kali"
# tanpa menghapus KlikDash yang terpasang).
[ -n "${PKG:-}" ] && DEBUG_FLAG="$DEBUG_FLAG --rename-manifest-package $PKG"
"$AAPT2" link -o build/base.apk -I "$JAR_NATIVE" --manifest AndroidManifest.xml -A build/assets -0 ttf -0 gz $DEBUG_FLAG \
    --min-sdk-version 24 --target-sdk-version 29 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
    --java build/gen build/res.zip

find src build/gen -name '*.java' | sort > build/sources.txt
javac --release 8 -encoding UTF-8 -classpath "$JAR_NATIVE" -d build/classes @build/sources.txt
jar cf build/classes.jar -C build/classes .
MSYS_NO_PATHCONV=1 "$D8" --release --min-api 24 --lib "$JAR_NATIVE" --output build/dex build/classes.jar

cp build/base.apk build/unaligned.apk
if command -v zip >/dev/null 2>&1; then
    (cd build/dex && zip -q ../unaligned.apk classes*.dex)
elif [ -n "$PY" ]; then
    "$PY" -c 'import glob, os, zipfile
with zipfile.ZipFile("build/unaligned.apk", "a", zipfile.ZIP_DEFLATED) as z:
    for p in sorted(glob.glob("build/dex/classes*.dex")):
        z.write(p, os.path.basename(p))'
else
    echo "Butuh zip atau python untuk mengemas classes.dex ke APK." >&2
    exit 1
fi
"$ZIPALIGN" -f -p 4 build/unaligned.apk build/aligned.apk

# Password keystore disimpan di macOS Keychain (jika ada), file lokal klikdash-keystore.pass, atau env KLIKDASH_KS_PASS.
# Diteruskan ke keytool/apksigner lewat environment, tidak muncul di argumen perintah.
KC_SERVICE=klikdash-keystore
KS_PASS_FILE=klikdash-keystore.pass
KEYCHAIN_PASS=""
if command -v security >/dev/null 2>&1; then
    KEYCHAIN_PASS=$(security find-generic-password -a klikdash -s "$KC_SERVICE" -w 2>/dev/null || true)
fi
FILE_PASS=""
if [ -f "$KS_PASS_FILE" ]; then
    FILE_PASS=$(tr -d '\r\n' < "$KS_PASS_FILE")
fi
export KS_PASS=${KLIKDASH_KS_PASS:-${KEYCHAIN_PASS:-$FILE_PASS}}

if [ ! -f klikdash.keystore ]; then
    if [ -n "$KS_PASS" ]; then
        echo "klikdash.keystore tidak ada, tapi password-nya ditemukan. Pulihkan keystore dari cadangan atau hapus $KS_PASS_FILE;" >&2
        echo "kunci baru akan membuat APK tidak bisa meng-update aplikasi yang sudah terpasang." >&2
        exit 1
    fi
    KS_PASS=$(openssl rand -base64 48 | tr -d '/+=\n' | cut -c1-32)
    if command -v security >/dev/null 2>&1; then
        security add-generic-password -a klikdash -s "$KC_SERVICE" -l "KlikDash APK keystore" -w "$KS_PASS" -U
    else
        umask 077
        printf '%s\n' "$KS_PASS" > "$KS_PASS_FILE"
    fi
    keytool -genkeypair -keystore klikdash.keystore -storepass:env KS_PASS -keypass:env KS_PASS \
        -alias klikdash -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=KlikDash" >/dev/null 2>&1
    echo "Keystore baru dibuat: klikdash.keystore." >&2
fi
if [ -z "$KS_PASS" ]; then
    echo "Password keystore tidak ditemukan di Keychain, $KS_PASS_FILE, maupun env KLIKDASH_KS_PASS." >&2
    exit 1
fi

MSYS_NO_PATHCONV=1 "$APKSIGNER" sign --ks klikdash.keystore --ks-pass env:KS_PASS --key-pass env:KS_PASS \
    --out build/klikdash.apk build/aligned.apk

if [ "$MODE" = "release" ]; then
    cp build/klikdash.apk "build/klikdash-$VERSION_NAME.apk"
    # Ikut dilampirkan di tiap rilis: klikapps.ashafizullah.com/adb mengarah ke releases/latest/download/buka-adb-klikdash.bat.
    cp windows/buka-adb-klikdash.bat build/
    ls -lh "build/klikdash-$VERSION_NAME.apk" build/buka-adb-klikdash.bat
else
    ls -lh build/klikdash.apk
fi

if [ "$MODE" = "install" ]; then
    "$ADB" -s "$DEVICE" install -r build/klikdash.apk
    # AOT sekarang juga: dexopt latar menunggu perangkat diam + dicas, headunit hampir tidak pernah begitu (lihat Tweaks.compileAsync).
    "$ADB" -s "$DEVICE" shell cmd package compile -m speed -f com.ashafizullah.klikdash || true
    "$ADB" -s "$DEVICE" shell pm grant com.ashafizullah.klikdash android.permission.ACCESS_FINE_LOCATION
    "$ADB" -s "$DEVICE" shell pm grant com.ashafizullah.klikdash android.permission.ACCESS_COARSE_LOCATION
    "$ADB" -s "$DEVICE" shell pm grant com.ashafizullah.klikdash android.permission.ACCESS_BACKGROUND_LOCATION || true # Android 10+
    "$ADB" -s "$DEVICE" shell cmd package set-home-activity com.ashafizullah.klikdash/.HomeActivity
    "$ADB" -s "$DEVICE" shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
fi
