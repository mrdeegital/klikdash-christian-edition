#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/../.."

to_native() {
    command -v cygpath >/dev/null 2>&1 && cygpath -m "$1" || printf '%s' "$1"
}

SDK=""
for cand in "${ANDROID_HOME:-}" "${ANDROID_SDK_ROOT:-}" "${LOCALAPPDATA:-}/Android/Sdk" "$HOME/Library/Android/sdk" "$HOME/Android/Sdk"; do
    if [ -n "$cand" ] && [ -d "$cand/platforms" ]; then SDK=$(to_native "$cand"); break; fi
done
JAR=""
for p in android-35 android-36 android-34; do
    if [ -f "$SDK/platforms/$p/android.jar" ]; then JAR=$(to_native "$SDK/platforms/$p/android.jar"); break; fi
done

PY=""
for p in python python3; do
    if "$p" -c "import xml.etree.ElementTree" >/dev/null 2>&1; then PY="$p"; break; fi
done

OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
OUT_NATIVE=$(to_native "$OUT")

echo "[1/3] Running TripRecorderTest..."
javac --release 8 -encoding UTF-8 -d "$OUT_NATIVE" \
    src/com/ashafizullah/klikdash/TripRecorder.java \
    tools/test/TripRecorderTest.java
java -cp "$OUT_NATIVE" com.ashafizullah.klikdash.TripRecorderTest

echo "[2/3] Running RunTests (Astronomy, Liturgy, PrayerHours, Bible, HeadunitCleaner, AdbProbe)..."
CP_SEP=":"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) CP_SEP=";" ;; esac
[ -f build/gen/com/ashafizullah/klikdash/R.java ] || { echo "Run ./build.sh release first to generate R.java" >&2; exit 1; }
find src build/gen -name '*.java' | sort > "$OUT/sources.txt"
printf 'tools/test/RunTests.java\n' >> "$OUT/sources.txt"
javac --release 8 -encoding UTF-8 -classpath "$JAR" -d "$OUT_NATIVE" "@$(to_native "$OUT/sources.txt")"
java -ea -cp "${OUT_NATIVE}${CP_SEP}${JAR}" com.ashafizullah.klikdash.RunTests

echo "[3/3] Checking resource parity & JSON/asset integrity..."
"$PY" -c '
import glob, json, os, xml.etree.ElementTree as ET

def collect(folder):
    items = {}
    for p in sorted(glob.glob(f"{folder}/*.xml")):
        if os.path.basename(p) == "styles.xml": continue
        root = ET.parse(p).getroot()
        for child in root:
            key = (child.tag, child.attrib.get("name"))
            assert key not in items, f"Duplicate {key} in {p}"
            items[key] = True
    return set(items.keys())

id_keys = collect("res/values")
en_keys = collect("res/values-en")
missing_en = id_keys - en_keys
missing_id = en_keys - id_keys
assert not missing_en, f"Missing in res/values-en: {missing_en}"
assert not missing_id, f"Missing in res/values: {missing_id}"
print(f"XML parity ok: {len(id_keys)} resources match across res/values and res/values-en.")

with open("assets/devotion.json", encoding="utf-8") as f:
    dev = json.load(f)
assert len(dev["morning"]) == 7 and len(dev["evening"]) == 7
for sec in ["morning", "evening"]:
    for it in dev[sec]:
        for k in ["id", "titleId", "titleEn", "textId", "textEn"]:
            assert it.get(k), f"Empty {k} in devotion {it}"
print("devotion.json ok: 7 morning + 7 evening bilingual items.")
'
