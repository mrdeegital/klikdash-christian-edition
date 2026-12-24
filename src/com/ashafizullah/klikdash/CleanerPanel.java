package com.ashafizullah.klikdash;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import static com.ashafizullah.klikdash.HomeActivity.DIM;
import static com.ashafizullah.klikdash.HomeActivity.LINE;
import static com.ashafizullah.klikdash.HomeActivity.TEXT;
import static com.ashafizullah.klikdash.SettingsActivity.MATCH;
import static com.ashafizullah.klikdash.SettingsActivity.WRAP;

/**
 * Tab Pengaturan › Pembersih & ADB ({@code CleanYourHeadunit}): diagnostik port ADB TCP (5555/8555),
 * kontrol mode ADB Lokal / Root ({@code su}) / ADB LAN jarak jauh, serta penonaktifan &amp; pemulihan
 * bloatware headunit secara aman (dilengkapi perlindungan launcher &amp; keyboard aktif serta verifikasi pasca-eksekusi).
 */
final class CleanerPanel {
    final SettingsActivity a;
    final View view;
    private final LinearLayout body;

    private HeadunitExecutor.ScanReport lastReport;
    private String lastError;
    private boolean busy;
    private boolean p5555, p8555;

    CleanerPanel(SettingsActivity a) {
        this.a = a;
        body = a.column();
        view = a.scroll(body);
        render();
        probePortsAsync();
    }

    private SharedPreferences prefs() {
        return a.prefs;
    }

    private int mode() {
        int m = prefs().getInt("cleanMode", HeadunitExecutor.MODE_LOCAL_ADB);
        return m >= 0 && m <= 2 ? m : HeadunitExecutor.MODE_LOCAL_ADB;
    }

    private String host() {
        return prefs().getString("cleanHost", "192.168.1.17");
    }

    private int port() {
        return prefs().getInt("cleanPort", 5555);
    }

    private HeadunitExecutor.Target currentTarget() {
        int m = mode();
        Runnable prompt = () -> a.runOnUiThread(() -> Notice.show(a, Notice.INFO,
                a.getString(R.string.cleaner_adb_prompt_title),
                a.getString(R.string.home_adb_allow)));
        return new HeadunitExecutor.Target(m, host(), port(), prompt);
    }

    private void probePortsAsync() {
        final String targetHost = mode() == HeadunitExecutor.MODE_REMOTE_ADB ? host() : "127.0.0.1";
        new Thread(() -> {
            final boolean a5 = AdbProbe.listening(targetHost, 5555);
            final boolean a8 = AdbProbe.listening(targetHost, 8555);
            a.runOnUiThread(() -> {
                if (a.isFinishing()) return;
                p5555 = a5;
                p8555 = a8;
                render();
            });
        }, "cleaner-probe").start();
    }

    void render() {
        body.removeAllViews();
        boolean en = Lang.en();
        int m = mode();

        // Intro & mode eksekusi
        body.addView(a.row(a.getString(R.string.cleaner_title), a.getString(R.string.cleaner_desc),
                a.key(a.getString(R.string.cleaner_mode_adb), m == HeadunitExecutor.MODE_LOCAL_ADB, () -> setMode(HeadunitExecutor.MODE_LOCAL_ADB)),
                a.key(a.getString(R.string.cleaner_mode_root), m == HeadunitExecutor.MODE_ROOT, () -> setMode(HeadunitExecutor.MODE_ROOT)),
                a.key(a.getString(R.string.cleaner_mode_lan), m == HeadunitExecutor.MODE_REMOTE_ADB, () -> setMode(HeadunitExecutor.MODE_REMOTE_ADB))));

        if (m == HeadunitExecutor.MODE_REMOTE_ADB) {
            body.addView(a.row(a.getString(R.string.cleaner_lan_title),
                    a.getString(R.string.cleaner_lan_desc, host(), port()),
                    a.key(a.getString(R.string.cleaner_lan_edit), false, this::editLanTarget)));
        }

        // Diagnostik port & kontrol ADB TCP
        String portState = a.getString(R.string.cleaner_ports_desc,
                a.getString(p5555 ? R.string.cleaner_open : R.string.cleaner_closed),
                a.getString(p8555 ? R.string.cleaner_open : R.string.cleaner_closed),
                Build.MODEL, Build.VERSION.RELEASE);
        body.addView(a.row(a.getString(R.string.cleaner_adb_title), portState,
                a.key(busy ? a.getString(R.string.cleaner_scanning) : a.getString(R.string.cleaner_scan), true, this::scan),
                a.key("5555", p5555, () -> toggleTcp(5555)),
                a.key("8555", p8555, () -> toggleTcp(8555)),
                a.key(a.getString(R.string.cleaner_tcp_off), false, () -> toggleTcp(-1))));

        if (lastError != null) {
            TextView err = a.paragraph(lastError);
            err.setTextColor(HomeActivity.WARN);
            err.setPadding(0, a.px(14), 0, a.px(14));
            body.addView(err);
            body.addView(a.rule(), a.ruleParams(true, 0, 0));
        }

        if (lastReport == null) return;

        // Ringkasan target terverifikasi & proteksi aktif
        String info = a.getString(R.string.cleaner_target_summary,
                lastReport.summary.isEmpty() ? Build.MODEL : lastReport.summary,
                lastReport.uid,
                lastReport.vendor8227 ? "8227/Vendor" : a.getString(R.string.cleaner_generic),
                lastReport.activeHome,
                lastReport.activeIme.isEmpty() ? "—" : lastReport.activeIme);
        TextView meta = a.paragraph(info);
        meta.setTextColor(TEXT);
        meta.setPadding(0, a.px(16), 0, a.px(16));
        body.addView(meta);
        body.addView(a.rule(), a.ruleParams(true, 0, 0));

        // Kandidat bloatware aktif
        addSectionHeader(a.getString(R.string.cleaner_candidates_header, lastReport.eligible.size()));
        if (lastReport.eligible.isEmpty()) {
            TextView none = a.paragraph(a.getString(R.string.cleaner_candidates_empty));
            none.setTextColor(DIM);
            none.setPadding(0, a.px(10), 0, a.px(16));
            body.addView(none);
            body.addView(a.rule(), a.ruleParams(true, 0, 0));
        } else {
            for (HeadunitCatalog.Candidate c : lastReport.eligible) {
                String desc = c.pkg + "\n" + c.note(en)
                        + (c.vendor ? " · [" + a.getString(R.string.cleaner_vendor_tag) + "]" : "");
                body.addView(a.row(c.title(en), desc,
                        a.key(a.getString(R.string.cleaner_disable_btn), false, () -> confirmDisable(c))));
            }
        }

        // Riwayat paket nonaktif yang bisa dipulihkan
        if (!lastReport.restorable.isEmpty()) {
            addSectionHeader(a.getString(R.string.cleaner_restore_header, lastReport.restorable.size()));
            for (HeadunitCatalog.Candidate c : lastReport.restorable) {
                body.addView(a.row(c.title(en), c.pkg + "\n" + c.note(en),
                        a.key(a.getString(R.string.cleaner_restore_btn), true, () -> doRestore(c))));
            }
        }
    }

    private void addSectionHeader(String title) {
        LinearLayout box = a.column();
        box.setPadding(0, a.px(22), 0, a.px(8));
        TextView t = a.label(title.toUpperCase(Lang.locale()));
        box.addView(t);
        body.addView(box);
        View r = new View(a);
        r.setBackgroundColor(LINE);
        body.addView(r, new LinearLayout.LayoutParams(MATCH, a.px(1)));
    }

    private void setMode(int m) {
        prefs().edit().putInt("cleanMode", m).apply();
        lastReport = null;
        lastError = null;
        render();
        probePortsAsync();
    }

    private void editLanTarget() {
        LinearLayout form = a.column();
        int pad = a.px(24);
        form.setPadding(pad, pad, pad, 0);
        EditText ip = a.field("192.168.1.17", host(), false);
        EditText prt = a.field("5555", String.valueOf(port()), false);
        a.addField(form, a.getString(R.string.cleaner_lan_ip), ip);
        a.addField(form, a.getString(R.string.cleaner_lan_port), prt);
        AlertDialog d = SettingsActivity.showDark(new AlertDialog.Builder(a)
                .setTitle(a.getString(R.string.cleaner_lan_title))
                .setView(a.scroll(form))
                .setNegativeButton(a.getString(R.string.common_cancel), null)
                .setPositiveButton(a.getString(R.string.common_save), null));
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String h = ip.getText().toString().trim();
            int p;
            try {
                p = Integer.parseInt(prt.getText().toString().trim());
            } catch (NumberFormatException e) {
                Notice.info(a, a.getString(R.string.cleaner_lan_bad_port));
                return;
            }
            if (!AdbProbe.isValidLanHost(h)) {
                Notice.info(a, a.getString(R.string.cleaner_lan_bad_ip));
                return;
            }
            if (!AdbProbe.isValidPort(p)) {
                Notice.info(a, a.getString(R.string.cleaner_lan_bad_port));
                return;
            }
            prefs().edit().putString("cleanHost", h).putInt("cleanPort", p).apply();
            d.dismiss();
            lastReport = null;
            render();
            probePortsAsync();
        });
    }

    private void scan() {
        if (busy) return;
        busy = true;
        lastError = null;
        render();
        final HeadunitExecutor.Target t = currentTarget();
        new Thread(() -> {
            HeadunitExecutor.ScanReport r = null;
            String err = null;
            try {
                r = HeadunitExecutor.scan(a, t);
            } catch (Exception e) {
                err = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            }
            final HeadunitExecutor.ScanReport fr = r;
            final String fe = err;
            a.runOnUiThread(() -> {
                if (a.isFinishing()) return;
                busy = false;
                if (fr != null) {
                    lastReport = fr;
                    p5555 = fr.port5555;
                    p8555 = fr.port8555;
                } else {
                    lastError = fe;
                }
                render();
            });
        }, "cleaner-scan").start();
    }

    private void toggleTcp(int port) {
        if (busy) return;
        busy = true;
        render();
        final HeadunitExecutor.Target t = currentTarget();
        new Thread(() -> {
            String err = null;
            try {
                HeadunitExecutor.setAdbTcp(a, t, port);
            } catch (Exception e) {
                err = e.getMessage() != null ? e.getMessage() : "ADB TCP failed";
            }
            final String fe = err;
            a.runOnUiThread(() -> {
                if (a.isFinishing()) return;
                busy = false;
                if (fe != null) {
                    lastError = fe;
                    Notice.fail(a, fe);
                    render();
                } else {
                    Notice.ok(a, port > 0
                            ? a.getString(R.string.cleaner_tcp_opened, port)
                            : a.getString(R.string.cleaner_tcp_closed));
                    probePortsAsync();
                }
            });
        }, "cleaner-tcp").start();
    }

    private void confirmDisable(HeadunitCatalog.Candidate c) {
        boolean en = Lang.en();
        SettingsActivity.showDark(new AlertDialog.Builder(a)
                .setTitle(c.title(en))
                .setMessage(a.getString(R.string.cleaner_disable_confirm, c.pkg, c.note(en)))
                .setNegativeButton(a.getString(R.string.common_cancel), null)
                .setPositiveButton(a.getString(R.string.cleaner_disable_btn), (d, w) -> doDisable(c)));
    }

    private void doDisable(HeadunitCatalog.Candidate c) {
        if (busy || lastReport == null) return;
        busy = true;
        render();
        final HeadunitExecutor.Target t = currentTarget();
        final String expectedId = lastReport.identity;
        new Thread(() -> {
            String err = null;
            HeadunitExecutor.ScanReport updated = null;
            try {
                HeadunitExecutor.disable(a, t, expectedId, c.pkg);
                updated = HeadunitExecutor.scan(a, t);
            } catch (Exception e) {
                err = e.getMessage() != null ? e.getMessage() : "Failed";
            }
            final String fe = err;
            final HeadunitExecutor.ScanReport fu = updated;
            a.runOnUiThread(() -> {
                if (a.isFinishing()) return;
                busy = false;
                if (fe != null) {
                    lastError = fe;
                    Notice.fail(a, fe);
                } else if (fu != null) {
                    lastReport = fu;
                    Notice.ok(a, a.getString(R.string.cleaner_disable_done, c.title(Lang.en())));
                }
                render();
            });
        }, "cleaner-disable").start();
    }

    private void doRestore(HeadunitCatalog.Candidate c) {
        if (busy || lastReport == null) return;
        busy = true;
        render();
        final HeadunitExecutor.Target t = currentTarget();
        final String expectedId = lastReport.identity;
        new Thread(() -> {
            String err = null;
            HeadunitExecutor.ScanReport updated = null;
            try {
                HeadunitExecutor.restore(a, t, expectedId, c.pkg);
                updated = HeadunitExecutor.scan(a, t);
            } catch (Exception e) {
                err = e.getMessage() != null ? e.getMessage() : "Failed";
            }
            final String fe = err;
            final HeadunitExecutor.ScanReport fu = updated;
            a.runOnUiThread(() -> {
                if (a.isFinishing()) return;
                busy = false;
                if (fe != null) {
                    lastError = fe;
                    Notice.fail(a, fe);
                } else if (fu != null) {
                    lastReport = fu;
                    Notice.ok(a, a.getString(R.string.cleaner_restore_done, c.title(Lang.en())));
                }
                render();
            });
        }, "cleaner-restore").start();
    }
}
