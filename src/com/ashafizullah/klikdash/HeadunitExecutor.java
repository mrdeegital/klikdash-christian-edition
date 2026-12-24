package com.ashafizullah.klikdash;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Mesin eksekutor terpadu untuk {@code CleanYourHeadunit}: mendukung ADB Lokal ({@code 127.0.0.1:5555/8555}),
 * Root ({@code su -c}), maupun ADB Jaringan LAN ({@code ip:port}), lengkap dengan validasi {@link HeadunitPolicy},
 * sidik jari identitas perangkat, perlindungan launcher &amp; keyboard aktif, verifikasi status pasca-eksekusi,
 * serta riwayat paket yang dapat dipulihkan per perangkat.
 */
final class HeadunitExecutor {
    static final int MODE_LOCAL_ADB = 0;
    static final int MODE_ROOT = 1;
    static final int MODE_REMOTE_ADB = 2;

    static final class ScanReport {
        final String identity;
        final String summary;
        final String activeHome;
        final String activeIme;
        final boolean vendor8227;
        final boolean port5555;
        final boolean port8555;
        final String uid;
        final List<HeadunitCatalog.Candidate> eligible;
        final List<HeadunitCatalog.Candidate> restorable;

        ScanReport(String identity, String summary, String activeHome, String activeIme,
                   boolean vendor8227, boolean port5555, boolean port8555, String uid,
                   List<HeadunitCatalog.Candidate> eligible, List<HeadunitCatalog.Candidate> restorable) {
            this.identity = identity;
            this.summary = summary;
            this.activeHome = activeHome;
            this.activeIme = activeIme;
            this.vendor8227 = vendor8227;
            this.port5555 = port5555;
            this.port8555 = port8555;
            this.uid = uid;
            this.eligible = eligible;
            this.restorable = restorable;
        }
    }

    static final class Target {
        final int mode;
        final String host;
        final int port;
        final Runnable onAuthPrompt;

        Target(int mode, String host, int port, Runnable onAuthPrompt) {
            this.mode = mode;
            this.host = host;
            this.port = port;
            this.onAuthPrompt = onAuthPrompt;
        }
    }

    private HeadunitExecutor() { }

    static ScanReport scan(Context c, Target target) throws Exception {
        Tweaks.init(c);
        boolean p5555 = AdbProbe.listening(target.mode == MODE_REMOTE_ADB ? target.host : "127.0.0.1", 5555);
        boolean p8555 = AdbProbe.listening(target.mode == MODE_REMOTE_ADB ? target.host : "127.0.0.1", 8555);

        String uid = run(target, "identity", "").trim();
        if (!"0".equals(uid) && !"2000".equals(uid)) {
            throw new IOException("Privileged access (uid 0/2000) required; got: " + uid);
        }

        String devOut = run(target, "device", "").trim();
        String summary = devOut.replace('\n', ' ').replaceAll("\\s+", " ").trim();
        boolean is8227 = devOut.toLowerCase(Locale.US).contains("8227");
        String identity = readIdentity(target);

        Set<String> enabled = parsePackages(run(target, "enabled", ""));
        Set<String> disabled = parsePackages(run(target, "disabled", ""));

        String home = parseComponentPkg(run(target, "home", ""));
        String ime = parseComponentPkg(run(target, "ime", ""));
        if (home == null || !HeadunitPolicy.PACKAGE_RE.matcher(home).matches()) {
            throw new IOException("Active HOME launcher could not be verified; cleanup blocked for safety.");
        }

        Set<String> dynProtected = new HashSet<>();
        dynProtected.add(home);
        if (ime != null && !ime.isEmpty()) dynProtected.add(ime);

        List<HeadunitCatalog.Candidate> eligible = HeadunitCatalog.eligible(enabled, dynProtected, is8227);
        Set<String> hist = changed(c, identity);
        List<HeadunitCatalog.Candidate> restorable = new ArrayList<>();
        for (HeadunitCatalog.Candidate cand : HeadunitCatalog.ENTRIES) {
            if (hist.contains(cand.pkg) || disabled.contains(cand.pkg)) {
                restorable.add(cand);
            }
        }
        return new ScanReport(identity, summary, home, ime != null ? ime : "", is8227, p5555, p8555, uid, eligible, restorable);
    }

    static void disable(Context c, Target target, String expectedIdentity, String pkg) throws Exception {
        HeadunitPolicy.command("disable", pkg);
        String actualId = readIdentity(target);
        if (expectedIdentity != null && !expectedIdentity.isEmpty() && !expectedIdentity.equals(actualId)) {
            throw new IOException("Target headunit changed; scan again.");
        }
        String devOut = run(target, "device", "");
        boolean is8227 = devOut.toLowerCase(Locale.US).contains("8227");
        HeadunitCatalog.Candidate cand = HeadunitCatalog.find(pkg);
        if (cand == null || (cand.vendor && !is8227)) {
            throw new IOException("Vendor profile mismatch for " + pkg);
        }
        String home = parseComponentPkg(run(target, "home", ""));
        String ime = parseComponentPkg(run(target, "ime", ""));
        if (home == null || pkg.equals(home) || pkg.equals(ime)) {
            throw new IOException("Active HOME or keyboard cannot be disabled.");
        }
        if (!parsePackages(run(target, "enabled", "")).contains(pkg)) {
            throw new IOException("Package is no longer enabled.");
        }

        remember(c, actualId, pkg, true);
        run(target, "disable", pkg);
        if (!parsePackages(run(target, "disabled", "")).contains(pkg)) {
            throw new IOException("Change did not persist; firmware may restrict disabling " + pkg);
        }
    }

    static void restore(Context c, Target target, String expectedIdentity, String pkg) throws Exception {
        HeadunitPolicy.command("enable", pkg);
        String actualId = readIdentity(target);
        if (expectedIdentity != null && !expectedIdentity.isEmpty() && !expectedIdentity.equals(actualId)) {
            throw new IOException("Target headunit changed; scan again.");
        }
        if (parsePackages(run(target, "disabled", "")).contains(pkg)) {
            run(target, "enable", pkg);
        }
        if (!parsePackages(run(target, "enabled", "")).contains(pkg)) {
            throw new IOException("Package is still not enabled: " + pkg);
        }
        remember(c, actualId, pkg, false);
    }

    static String setAdbTcp(Context c, Target target, int port) throws Exception {
        if (port <= 0) {
            return run(target, "tcpOff", "");
        }
        return run(target, "tcp", String.valueOf(port));
    }

    private static String run(Target target, String op, String arg) throws Exception {
        String cmd = HeadunitPolicy.command(op, arg);
        if (target.mode == MODE_ROOT) {
            return execSu(cmd);
        }
        String host = target.mode == MODE_REMOTE_ADB ? target.host : "127.0.0.1";
        int port = target.port;
        if (target.mode == MODE_LOCAL_ADB && !AdbProbe.listening("127.0.0.1", port)) {
            int alt = port == 5555 ? 8555 : 5555;
            if (AdbProbe.listening("127.0.0.1", alt)) port = alt;
        }
        if (!AdbProbe.isValidLanHost(host)) throw new IOException("Use private LAN IPv4 address.");
        if (!AdbProbe.isValidPort(port)) throw new IOException("Port must be 1-65535.");
        return Tweaks.execHost(host, port, cmd, 20_000, target.onAuthPrompt);
    }

    private static String execSu(String script) throws Exception {
        Process p = new ProcessBuilder("su", "-c", script).redirectErrorStream(true).start();
        ExecutorService ex = Executors.newSingleThreadExecutor();
        Future<String> out = ex.submit(() -> {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                char[] buf = new char[4096];
                int n;
                while ((n = r.read(buf)) >= 0) {
                    if (sb.length() + n > 1_048_576) throw new IOException("Output exceeded 1 MB limit.");
                    sb.append(buf, 0, n);
                }
            }
            return sb.toString();
        });
        try {
            if (!p.waitFor(30, TimeUnit.SECONDS)) {
                throw new IOException("Root request timed out; check Superuser prompt.");
            }
            String txt = out.get(2, TimeUnit.SECONDS);
            if (p.exitValue() != 0) {
                throw new IOException(txt.trim().isEmpty() ? "su rejected command" : txt.trim());
            }
            return txt;
        } finally {
            p.destroy();
            out.cancel(true);
            ex.shutdownNow();
        }
    }

    private static String readIdentity(Target target) throws Exception {
        String androidId = run(target, "androidId", "").trim();
        String facts = run(target, "serial", "").trim();
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest((androidId + "\n" + facts).getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(digest.length * 2);
        for (byte b : digest) hex.append(String.format(Locale.US, "%02x", b & 0xFF));
        return hex.toString();
    }

    static Set<String> parsePackages(String output) {
        if (output == null || output.isEmpty()) return Collections.emptySet();
        Set<String> set = new HashSet<>();
        for (String line : output.split("\n")) {
            String t = line.trim();
            if (t.startsWith("package:")) set.add(t.substring(8).trim());
        }
        return set;
    }

    static String parseComponentPkg(String output) {
        if (output == null || output.isEmpty()) return null;
        for (String line : output.split("\n")) {
            String t = line.trim();
            int slash = t.indexOf('/');
            if (slash > 0) return t.substring(0, slash);
        }
        String single = output.trim();
        return HeadunitPolicy.PACKAGE_RE.matcher(single).matches() ? single : null;
    }

    static Set<String> changed(Context c, String identity) {
        SharedPreferences sp = Prefs.of(c);
        return new HashSet<>(sp.getStringSet("clean_hist_" + identity, Collections.emptySet()));
    }

    private static void remember(Context c, String identity, String pkg, boolean add) throws IOException {
        Set<String> next = changed(c, identity);
        if (add) next.add(pkg); else next.remove(pkg);
        if (!Prefs.of(c).edit().putStringSet("clean_hist_" + identity, next).commit()) {
            throw new IOException("Failed to persist disable history.");
        }
    }
}
