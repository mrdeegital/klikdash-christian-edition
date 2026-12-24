package com.ashafizullah.klikdash;

import android.content.SharedPreferences;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Pengujian JVM terpadu untuk modul inti KlikDash yang baru dan diadaptasi:
 * {@link SunTimes}, {@link LiturgicalCalendar}, {@link PrayerHours}, {@link DailyVerse},
 * {@link BibleData}, {@link HeadunitCatalog}, {@link HeadunitPolicy}, {@link HeadunitExecutor}, dan {@link AdbProbe}.
 */
public final class RunTests {
    private static int passed;

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAILED: " + msg);
        passed++;
    }

    public static void main(String[] args) throws Exception {
        testSunTimes();
        testLiturgicalCalendar();
        testPrayerHours();
        testDailyVerse();
        testBibleData();
        testHeadunitCatalogAndPolicy();
        testAdbProbeAndLoopback();
        System.out.println("ALL JVM TESTS PASSED: " + passed + " assertions verified.");
    }

    private static void testSunTimes() {
        Calendar nov = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"));
        nov.set(2026, Calendar.NOVEMBER, 17, 12, 0, 0);
        int[] jakarta = SunTimes.compute(nov, -6.1754, 106.8272);
        check(jakarta.length == 3, "SunTimes returns 3 ints");
        check(jakarta[0] >= 300 && jakarta[0] <= 360, "Jakarta sunrise 05:00..06:00, got " + jakarta[0]);
        check(jakarta[1] >= 670 && jakarta[1] <= 730, "Jakarta solar noon ~11:38, got " + jakarta[1]);
        check(jakarta[2] >= 1040 && jakarta[2] <= 1110, "Jakarta sunset ~17:50, got " + jakarta[2]);
        check(jakarta[0] < jakarta[1] && jakarta[1] < jakarta[2], "Sunrise < Noon < Sunset");

        double[] g = SunTimes.guess("Asia/Makassar");
        check(Math.abs(g[0] - (-5.1477)) < 0.01 && "MAKASSAR".equals(SunTimes.guessCity("Asia/Makassar")),
                "Timezone fallback for Makassar");

        int[] polar = SunTimes.compute(nov, 89.0, 0.0);
        check(polar[0] >= 0 && polar[2] < 1440, "Extreme latitude clamped safely without NaN");
    }

    private static void testLiturgicalCalendar() {
        // Easter Computus verified dates
        check(LiturgicalCalendar.easterDays(2024) == LiturgicalCalendar.daysSince1970(2024, 3, 31), "Easter 2024");
        check(LiturgicalCalendar.easterDays(2025) == LiturgicalCalendar.daysSince1970(2025, 4, 20), "Easter 2025");
        check(LiturgicalCalendar.easterDays(2026) == LiturgicalCalendar.daysSince1970(2026, 4, 5), "Easter 2026");
        check(LiturgicalCalendar.easterDays(2027) == LiturgicalCalendar.daysSince1970(2027, 3, 28), "Easter 2027");
        check(LiturgicalCalendar.easterDays(2030) == LiturgicalCalendar.daysSince1970(2030, 4, 21), "Easter 2030");

        check(LiturgicalCalendar.of(2026, 12, 25).feast == LiturgicalCalendar.FEAST_CHRISTMAS, "Christmas 2026");
        check(LiturgicalCalendar.of(2026, 1, 6).feast == LiturgicalCalendar.FEAST_EPIPHANY, "Epiphany 2026");
        check(LiturgicalCalendar.of(2026, 2, 18).feast == LiturgicalCalendar.FEAST_ASH_WEDNESDAY, "Ash Wednesday 2026");
        check(LiturgicalCalendar.of(2026, 3, 29).feast == LiturgicalCalendar.FEAST_PALM_SUNDAY, "Palm Sunday 2026");
        check(LiturgicalCalendar.of(2026, 4, 2).feast == LiturgicalCalendar.FEAST_MAUNDY_THURSDAY, "Maundy Thursday 2026");
        check(LiturgicalCalendar.of(2026, 4, 3).feast == LiturgicalCalendar.FEAST_GOOD_FRIDAY, "Good Friday 2026");
        check(LiturgicalCalendar.of(2026, 4, 5).feast == LiturgicalCalendar.FEAST_EASTER, "Easter Sunday 2026");
        check(LiturgicalCalendar.of(2026, 5, 14).feast == LiturgicalCalendar.FEAST_ASCENSION, "Ascension 2026");
        check(LiturgicalCalendar.of(2026, 5, 24).feast == LiturgicalCalendar.FEAST_PENTECOST, "Pentecost 2026");
        check(LiturgicalCalendar.of(2026, 5, 31).feast == LiturgicalCalendar.FEAST_TRINITY, "Trinity 2026");

        // 2026-11-29 is First Sunday of Advent (Nov 30 is Monday -> Nov 29)
        LiturgicalCalendar.Info adv = LiturgicalCalendar.of(2026, 11, 29);
        check(adv.season == LiturgicalCalendar.SEASON_ADVENT && adv.week == 1, "Advent 1 in 2026");
        check(LiturgicalCalendar.of(2026, 11, 22).feast == LiturgicalCalendar.FEAST_CHRIST_KING, "Christ the King 2026");

        Calendar c = Calendar.getInstance();
        c.set(2026, Calendar.APRIL, 5);
        String[] seasons = {"ADVEN", "NATAL", "EPIFANI", "PRAPASKAH", "PEKAN SUCI", "PASKAH", "PENTAKOSTA", "BIASA"};
        String[] feasts = {"NATAL", "TAHUN BARU", "EPIFANI", "RABU ABU", "PALMA", "KAMIS PUTIH", "JUMAT AGUNG",
                "HARI PASKAH", "KENAIKAN", "PENTAKOSTA", "TRITUNGGAL", "KRISTUS RAJA"};
        check("HARI PASKAH".equals(LiturgicalCalendar.format(c, seasons, feasts)), "Formatted Easter feast");
    }

    private static void testPrayerHours() {
        Calendar day = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta"));
        day.set(2026, Calendar.NOVEMBER, 17, 10, 0, 0);
        int[] fixed = PrayerHours.compute(day, -6.1754, 106.8272, PrayerHours.MODE_FIXED);
        check(Arrays.equals(fixed, new int[]{360, 540, 720, 1080, 1260}), "Fixed prayer hours 06/09/12/18/21");

        int[] solar = PrayerHours.compute(day, -6.1754, 106.8272, PrayerHours.MODE_SOLAR);
        for (int i = 1; i < solar.length; i++) {
            check(solar[i - 1] < solar[i], "Solar hours strictly increasing at " + i);
        }
        check(!PrayerHours.isEvening(14 * 60 + 59), "14:59 is Morning");
        check(PrayerHours.isEvening(15 * 60), "15:00 is Evening");

        MockPrefs prefs = new MockPrefs();
        check(PrayerHours.mode(prefs) == PrayerHours.MODE_FIXED, "Default mode FIXED");
        check(PrayerHours.notifyEnabled(prefs, PrayerHours.PAGI), "Default notify Pagi on");
        check(!PrayerHours.notifyEnabled(prefs, PrayerHours.TERCE), "Default notify Terce off");
        check(PrayerHours.notifyEnabled(prefs, PrayerHours.PETANG), "Default notify Petang on");
    }

    private static void testDailyVerse() {
        check(DailyVerse.count() >= 31, "At least 31 daily verses");
        for (int i = 0; i < DailyVerse.count(); i++) {
            DailyVerse.Verse id = DailyVerse.at(i, false);
            DailyVerse.Verse en = DailyVerse.at(i, true);
            check(!id.ref.isEmpty() && !id.text.isEmpty(), "ID verse populated " + i);
            check(!en.ref.isEmpty() && !en.text.isEmpty(), "EN verse populated " + i);
            check(id.book >= 1 && id.book <= 66 && id.chapter >= 1 && id.verse >= 1, "Valid book/ch/vs " + i);
        }
        check(DailyVerse.at(-1, true) != null && DailyVerse.today(false) != null, "Wrap-around DailyVerse lookup");
    }

    private static void testBibleData() throws Exception {
        check(BibleData.BOOK_COUNT == 66, "66 canonical Bible books");
        check(BibleData.chaptersOf(1) == 50 && BibleData.chaptersOf(19) == 150 && BibleData.chaptersOf(66) == 22,
                "Canonical chapter counts");
        check(BibleData.find("Yohanes").num == 43, "Find Indonesian book Yohanes");
        check(BibleData.find("John").num == 43, "Find English book John");
        check(BibleData.find("1 Korintus").num == 46, "Find 1 Korintus");
        check(BibleData.find("Psalm").num == 19, "Find alias Psalm -> Psalms");
        check("A Psalm by David Selah.".equals(BibleData.cleanHtml("<b>A Psalm by David</b> <i>Selah.</i>  ")),
                "cleanHtml strips formatting tags cleanly");

        // Verify real compressed assets bundled for APK
        File webGz = new File("assets/bible-web.tsv.gz");
        File tbGz = new File("assets/bible-tb-starter.tsv.gz");
        check(webGz.isFile() && tbGz.isFile(), "Bundled Bible gz assets exist");

        try (FileInputStream in = new FileInputStream(webGz)) {
            List<BibleData.Verse> john3 = BibleData.parseTsvChapter(in, true, 43, 3);
            check(john3.size() == 36, "WEB John 3 has 36 verses, got " + john3.size());
            check(john3.get(15).num == 16 && john3.get(15).text.contains("loved the world"),
                    "WEB John 3:16 exact match");
        }
        try (FileInputStream in = new FileInputStream(webGz)) {
            List<BibleData.Verse> rev22 = BibleData.parseTsvChapter(in, true, 66, 22);
            check(rev22.size() == 21, "WEB Revelation 22 has 21 verses");
        }
        try (FileInputStream in = new FileInputStream(tbGz)) {
            List<BibleData.Verse> mzm121 = BibleData.parseTsvChapter(in, true, 19, 121);
            check(mzm121.size() == 8 && mzm121.get(6).text.contains("kecelakaan"),
                    "TB starter Psalm 121 has 8 verses offline");
        }
    }

    private static void testHeadunitCatalogAndPolicy() {
        check("id -u".equals(HeadunitPolicy.command("identity", "")), "Identity policy command");
        check("pm disable-user --user 0 com.google.android.feedback".equals(
                HeadunitPolicy.command("disable", "com.google.android.feedback")), "Disable catalog package");
        check("pm enable --user 0 com.android.vending".equals(
                HeadunitPolicy.command("enable", "com.android.vending")), "Enable catalog package");
        check(HeadunitPolicy.command("tcp", "5555").contains("service.adb.tcp.port 5555"), "TCP 5555 allowed");
        check(HeadunitPolicy.command("tcp", "8555").contains("service.adb.tcp.port 8555"), "TCP 8555 allowed");

        for (String badOp : new String[]{"rm -rf /", "sh", "arbitrary"}) {
            boolean threw = false;
            try { HeadunitPolicy.command(badOp, ""); } catch (IllegalArgumentException e) { threw = true; }
            check(threw, "Reject unknown op: " + badOp);
        }
        for (String badPkg : new String[]{"com.android.systemui", "android", "com.ashafizullah.klikdash",
                "com.hcn.autoradio", "com.unknown.pkg", "com.foo; reboot"}) {
            boolean threw = false;
            try { HeadunitPolicy.command("disable", badPkg); } catch (IllegalArgumentException e) { threw = true; }
            check(threw, "Reject protected/invalid pkg: " + badPkg);
        }
        boolean badPort = false;
        try { HeadunitPolicy.command("tcp", "2222"); } catch (IllegalArgumentException e) { badPort = true; }
        check(badPort, "Reject non-allowlisted ADB TCP port");

        Set<String> enabled = new HashSet<>(Arrays.asList(
                "com.google.android.feedback", "com.mediatek.mtklogger", "com.android.systemui", "com.hcn.autoradio"));
        Set<String> dynHomeIme = new HashSet<>(Arrays.asList("com.ashafizullah.klikdash", "com.google.android.inputmethod.latin"));
        List<HeadunitCatalog.Candidate> generic = HeadunitCatalog.eligible(enabled, dynHomeIme, false);
        check(generic.size() == 1 && "com.google.android.feedback".equals(generic.get(0).pkg),
                "Generic headunit hides vendor packages & protected packages");

        List<HeadunitCatalog.Candidate> mtk8227 = HeadunitCatalog.eligible(enabled, dynHomeIme, true);
        check(mtk8227.size() == 2, "8227 headunit unlocks vendor catalog candidates");

        check("com.google.android.apps.nexuslauncher".equals(
                HeadunitExecutor.parseComponentPkg("com.google.android.apps.nexuslauncher/.NexusLauncherActivity")),
                "Component package parser extracts package name");
        check(HeadunitExecutor.parsePackages("package:com.a\npackage:com.b\n").size() == 2,
                "pm list packages parser extracts both packages");
    }

    private static void testAdbProbeAndLoopback() throws Exception {
        check(AdbProbe.isValidLanHost("192.168.1.17"), "Accept RFC1918 192.168/16");
        check(AdbProbe.isValidLanHost("10.0.0.5"), "Accept RFC1918 10/8");
        check(AdbProbe.isValidLanHost("172.16.4.2"), "Accept RFC1918 172.16-31");
        check(AdbProbe.isValidLanHost("127.0.0.1"), "Accept localhost");
        check(!AdbProbe.isValidLanHost("8.8.8.8"), "Reject public IPv4");
        check(!AdbProbe.isValidLanHost("172.32.0.1"), "Reject out-of-range 172.32");
        check(!AdbProbe.isValidLanHost("192.168.1.999"), "Reject invalid octet");
        check(AdbProbe.isValidPort(5555) && !AdbProbe.isValidPort(0) && !AdbProbe.isValidPort(70000), "Port bounds check");

        byte[] frame = AdbProbe.encodeCnxnFrame("host::\0".getBytes(StandardCharsets.UTF_8));
        int[] hdr = AdbProbe.parseHeader(frame);
        check(hdr != null && hdr[0] == AdbProbe.A_CNXN && hdr[1] == 7, "ADB CNXN encode/parse round-trip");

        // Loopback Socket test: valid ADB AUTH response -> true
        try (ServerSocket ss = new ServerSocket(0)) {
            int port = ss.getLocalPort();
            Thread server = new Thread(() -> {
                try (Socket s = ss.accept()) {
                    byte[] req = new byte[24];
                    s.getInputStream().read(req);
                    byte[] token = new byte[20];
                    Arrays.fill(token, (byte) 0x42);
                    byte[] resp = ByteBuffer.allocate(24 + token.length).order(ByteOrder.LITTLE_ENDIAN)
                            .putInt(AdbProbe.A_AUTH).putInt(1).putInt(0).putInt(token.length)
                            .putInt(AdbProbe.checksum(token)).putInt(~AdbProbe.A_AUTH).put(token).array();
                    OutputStream out = s.getOutputStream();
                    out.write(resp);
                    out.flush();
                } catch (Exception ignored) { }
            });
            server.start();
            check(AdbProbe.listening("127.0.0.1", port), "Loopback AdbProbe accepts valid AUTH response");
            server.join(2000);
        }

        // Loopback corrupt checksum test -> false
        try (ServerSocket ss = new ServerSocket(0)) {
            int port = ss.getLocalPort();
            Thread server = new Thread(() -> {
                try (Socket s = ss.accept()) {
                    byte[] token = new byte[20];
                    byte[] bad = ByteBuffer.allocate(24 + token.length).order(ByteOrder.LITTLE_ENDIAN)
                            .putInt(AdbProbe.A_AUTH).putInt(1).putInt(0).putInt(token.length)
                            .putInt(999999).putInt(~AdbProbe.A_AUTH).put(token).array();
                    s.getOutputStream().write(bad);
                    s.getOutputStream().flush();
                } catch (Exception ignored) { }
            });
            server.start();
            check(!AdbProbe.listening("127.0.0.1", port), "Loopback AdbProbe rejects corrupt checksum");
            server.join(2000);
        }
    }

    private static final class MockPrefs implements SharedPreferences {
        private final Map<String, Object> m = new HashMap<>();
        @Override public Map<String, ?> getAll() { return m; }
        @Override public String getString(String k, String d) { Object v = m.get(k); return v instanceof String ? (String) v : d; }
        @Override public Set<String> getStringSet(String k, Set<String> d) { return d; }
        @Override public int getInt(String k, int d) { Object v = m.get(k); return v instanceof Integer ? (Integer) v : d; }
        @Override public long getLong(String k, long d) { Object v = m.get(k); return v instanceof Long ? (Long) v : d; }
        @Override public float getFloat(String k, float d) { Object v = m.get(k); return v instanceof Float ? (Float) v : d; }
        @Override public boolean getBoolean(String k, boolean d) { Object v = m.get(k); return v instanceof Boolean ? (Boolean) v : d; }
        @Override public boolean contains(String k) { return m.containsKey(k); }
        @Override public Editor edit() { return null; }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { }
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { }
    }
}
