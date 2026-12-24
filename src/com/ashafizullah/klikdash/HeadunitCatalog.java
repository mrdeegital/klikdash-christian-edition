package com.ashafizullah.klikdash;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Katalog terkurasi bloatware headunit Android yang aman dinonaktifkan ({@code pm disable-user --user 0})
 * beserta daftar paket inti yang selalu dilindungi, diadaptasi dari CleanYourHeadunit.
 */
final class HeadunitCatalog {
    static final class Candidate {
        final String pkg;
        final String titleId, titleEn;
        final String noteId, noteEn;
        final boolean vendor;

        Candidate(String pkg, String titleId, String titleEn, String noteId, String noteEn, boolean vendor) {
            this.pkg = pkg;
            this.titleId = titleId;
            this.titleEn = titleEn;
            this.noteId = noteId;
            this.noteEn = noteEn;
            this.vendor = vendor;
        }

        String title(boolean en) { return en ? titleEn : titleId; }
        String note(boolean en) { return en ? noteEn : noteId; }
    }

    static final List<Candidate> ENTRIES = Collections.unmodifiableList(Arrays.asList(
            new Candidate("com.google.android.feedback", "Google Feedback", "Google Feedback",
                    "Laporan feedback Google.", "Google crash feedback reporter.", false),
            new Candidate("com.google.android.printservice.recommendation", "Rekomendasi Printer", "Print Service Recommendation",
                    "Saran layanan printer jaringan.", "Printer discovery recommendation service.", false),
            new Candidate("com.google.android.googlequicksearchbox", "Google Search / Assistant", "Google Search / Assistant",
                    "Pencarian dan asisten suara Google akan berhenti.", "Google app search and voice assistant will stop.", false),
            new Candidate("com.google.android.tts", "Google Text-to-Speech", "Google Text-to-Speech",
                    "Suara navigasi dan pembaca Alkitab/Saat Teduh memakai mesin ini dapat berhenti.", "Navigation prompts and Bible/Devotion voice reading using this engine will stop.", false),
            new Candidate("com.android.vending", "Play Store", "Google Play Store",
                    "Unduh dan pembaruan aplikasi melalui Play Store berhenti.", "Play Store app installs and updates will stop.", false),
            new Candidate("com.google.android.backuptransport", "Google Backup", "Google Backup Transport",
                    "Pencadangan akun Google berhenti.", "Google account backup transport stops.", false),
            new Candidate("com.google.android.syncadapters.contacts", "Sinkron Kontak Google", "Google Contacts Sync",
                    "Kontak tidak lagi disinkronkan melalui adaptor ini.", "Contacts stop syncing via this adapter.", false),
            new Candidate("com.google.android.apps.pdfviewer", "Google PDF Viewer", "Google PDF Viewer",
                    "Penampil PDF ini tidak bisa dibuka.", "Built-in PDF viewer stops opening.", false),
            new Candidate("com.mediatek.mtklogger", "MediaTek Logger", "MediaTek Logger",
                    "Pencatatan diagnostik chipset latar berhenti (menghemat CPU & penyimpanan).", "Stops background chipset diagnostic logging to save CPU and storage.", true),
            new Candidate("com.mediatek.mtklogger.proxy", "MediaTek Logger Proxy", "MediaTek Logger Proxy",
                    "Komponen pendamping MediaTek logger.", "Companion proxy for MediaTek logger.", true),
            new Candidate("com.hcn.autouserguide", "Panduan Bawaan Headunit", "Vendor User Guide",
                    "Aplikasi panduan vendor tidak bisa dibuka.", "Vendor user manual app will be disabled.", true),
            new Candidate("com.hcn.appupdate", "Pembaruan Aplikasi Vendor", "Vendor App Updater",
                    "Pembaruan aplikasi vendor otomatis berhenti.", "Vendor background app updater stops.", true),
            new Candidate("com.hcn.autoupdate", "Pembaruan Sistem Vendor", "Vendor System Updater",
                    "Pembaruan sistem otomatis vendor berhenti.", "Vendor automatic update service stops.", true),
            new Candidate("com.adups.fota", "Adups FOTA", "Adups FOTA",
                    "Layanan OTA pihak ketiga Adups dihentikan.", "Disables Adups third-party OTA background service.", true),
            new Candidate("com.adups.fota.sysoper", "Adups FOTA System", "Adups FOTA System",
                    "Komponen pendamping firmware OTA Adups.", "Companion system service for Adups FOTA.", true)
    ));

    static final Set<String> PROTECTED = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "android",
            "com.android.systemui",
            "com.android.settings",
            "com.android.packageinstaller",
            "com.google.android.gms",
            "com.google.android.gsf",
            "app.revanced.android.gms",
            "org.microg.gms",
            "com.android.chrome",
            "com.google.android.webview",
            "com.google.android.ext.services",
            "com.google.android.ext.shared",
            "com.android.bluetooth",
            "com.ashafizullah.klikdash",
            "com.hcn.autoradio",
            "com.hcn.autocan",
            "com.hcn.mcuupgrade",
            "com.hcn.canupgrade",
            "com.hcn.autosetting",
            "com.hcn.autosource"
    )));

    private HeadunitCatalog() { }

    static Candidate find(String pkg) {
        for (Candidate c : ENTRIES) if (c.pkg.equals(pkg)) return c;
        return null;
    }

    static List<Candidate> eligible(Set<String> enabled, Set<String> dynamicProtected, boolean is8227) {
        List<Candidate> out = new ArrayList<>();
        for (Candidate c : ENTRIES) {
            if (!enabled.contains(c.pkg)) continue;
            if (PROTECTED.contains(c.pkg) || c.pkg.contains(".nwd.")) continue;
            if (dynamicProtected != null && dynamicProtected.contains(c.pkg)) continue;
            if (c.vendor && !is8227) continue;
            out.add(c);
        }
        return out;
    }
}
