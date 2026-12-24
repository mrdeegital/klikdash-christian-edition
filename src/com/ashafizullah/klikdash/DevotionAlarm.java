package com.ashafizullah.klikdash;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import java.lang.ref.WeakReference;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Pengingat Jam Doa harian (Pagi, Terce, Tengah Hari, Petang, Malam): notifikasi + spanduk melayang
 * di atas aplikasi lain (Maps, CarPlay) yang langsung membuka {@link DevotionActivity} saat diketuk.
 */
public final class DevotionAlarm extends BroadcastReceiver {
    static final String CHANNEL = "devotion";
    private static final int NOTIFICATION_ID = 2;
    private static final int REQ = 202;

    static WeakReference<HomeActivity> home = new WeakReference<>(null);

    static boolean enabled(SharedPreferences p) {
        return p.getBoolean("prayerAlert", false);
    }

    static void allowOverlay(Context c) {
        if (!enabled(Prefs.of(c))) return;
        if (Settings.canDrawOverlays(c)) return;
        Tweaks.shellAsync("appops set " + c.getPackageName() + " SYSTEM_ALERT_WINDOW allow");
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(c, DevotionAlarm.class);
        PendingIntent pi = PendingIntent.getBroadcast(c, REQ, i, flags());
        am.cancel(pi);

        SharedPreferences p = Prefs.of(c);
        if (!enabled(p) || !Clock.ok(c)) return;

        double[] ll = coords(p);
        int mode = PrayerHours.mode(p);
        Calendar now = Calendar.getInstance();
        int nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        int[] today = PrayerHours.compute(now, ll[0], ll[1], mode);

        int chosen = -1;
        long fireAt = 0;
        for (int idx = 0; idx < today.length; idx++) {
            if (!PrayerHours.notifyEnabled(p, idx)) continue;
            if (today[idx] > nowMin) {
                chosen = idx;
                fireAt = atMinute(now, today[idx]);
                break;
            }
        }
        if (chosen < 0) {
            Calendar tom = (Calendar) now.clone();
            tom.add(Calendar.DAY_OF_MONTH, 1);
            int[] tomorrow = PrayerHours.compute(tom, ll[0], ll[1], mode);
            for (int idx = 0; idx < tomorrow.length; idx++) {
                if (!PrayerHours.notifyEnabled(p, idx)) continue;
                chosen = idx;
                fireAt = atMinute(tom, tomorrow[idx]);
                break;
            }
        }
        if (chosen < 0) return;

        Intent fire = new Intent(c, DevotionAlarm.class)
                .putExtra("which", chosen)
                .putExtra("fireAt", fireAt);
        PendingIntent firePi = PendingIntent.getBroadcast(c, REQ, fire, flags());
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fireAt, firePi);
        } else {
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fireAt, firePi);
            } catch (SecurityException e) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fireAt, firePi);
            }
        }
    }

    @Override public void onReceive(Context c, Intent i) {
        Lang.load(c);
        Theme.load(c);
        int which = i != null ? i.getIntExtra("which", PrayerHours.PAGI) : PrayerHours.PAGI;
        long fireAt = i != null ? i.getLongExtra("fireAt", System.currentTimeMillis()) : System.currentTimeMillis();
        notify(c, which, fireAt);
        schedule(c);
    }

    static void notify(Context c, int which, long fireAt) {
        Context w = Lang.wrap(c);
        Theme.load(c);
        int idx = Math.max(0, Math.min(which, PrayerHours.COUNT - 1));
        String hourName = Lang.prayers != null && idx < Lang.prayers.length ? Lang.prayers[idx] : "";
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(fireAt);
        boolean twelve = Clock.twelve(Prefs.of(c));
        int min = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        String timeStr = Clock.hm(twelve, min) + (twelve ? " " + Clock.ampm(min) : "");
        DailyVerse.Verse verse = DailyVerse.today(Lang.en());

        String title = w.getString(R.string.prayer_notify_title, hourName, timeStr);
        String body = w.getString(R.string.prayer_notify_body, verse.ref, verse.text);

        boolean evening = idx >= PrayerHours.PETANG;
        Intent open = new Intent(c, DevotionActivity.class)
                .putExtra(DevotionActivity.EXTRA_PERIOD, evening ? DevotionActivity.PETANG : DevotionActivity.PAGI)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(c, REQ + idx, open, flags());

        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            Notification.Builder b = Compat.alertNotification(c, CHANNEL, w.getString(R.string.channel_prayer))
                    .setSmallIcon(R.drawable.ic_devotion)
                    .setContentTitle(title)
                    .setContentText(verse.ref)
                    .setStyle(new Notification.BigTextStyle().bigText(body))
                    .setContentIntent(pi)
                    .setAutoCancel(true);
            nm.notify(NOTIFICATION_ID, b.build());
        }

        if (Prefs.of(c).getBoolean("prayerChime", true)) {
            playChime(c);
        }

        HomeActivity h = home.get();
        if (h != null && !h.isFinishing() && h.hasWindowFocus()) {
            h.runOnUiThread(() -> Notice.show(h, Notice.INFO, title, body));
        } else {
            new Handler(Looper.getMainLooper()).post(() -> Notice.overlay(c, Notice.INFO, title, body));
        }
    }

    private static void playChime(Context c) {
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (uri == null) return;
            Ringtone r = RingtoneManager.getRingtone(c, uri);
            if (r != null) r.play();
        } catch (Exception ignored) { }
    }

    static String titleCase(String s) {
        if (s == null || s.isEmpty()) return "";
        Locale loc = Lang.locale();
        String lower = s.toLowerCase(loc);
        StringBuilder out = new StringBuilder(lower.length());
        boolean cap = true;
        for (int i = 0; i < lower.length(); i++) {
            char ch = lower.charAt(i);
            if (cap && Character.isLetter(ch)) {
                out.append(Character.toUpperCase(ch));
                cap = false;
            } else {
                out.append(ch);
                cap = ch == ' ' || ch == '-' || ch == '/' || ch == '(' || ch == '·';
            }
        }
        return out.toString();
    }

    private static double[] coords(SharedPreferences p) {
        double[] ll = SunTimes.guess(TimeZone.getDefault().getID());
        try {
            String la = p.getString("lat", null), lo = p.getString("lon", null);
            if (la != null && lo != null) ll = new double[]{Double.parseDouble(la), Double.parseDouble(lo)};
        } catch (NumberFormatException ignored) { }
        return ll;
    }

    private static long atMinute(Calendar day, int minute) {
        Calendar c = (Calendar) day.clone();
        c.set(Calendar.HOUR_OF_DAY, minute / 60 % 24);
        c.set(Calendar.MINUTE, minute % 60);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private static int flags() {
        return PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
    }
}
