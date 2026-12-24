package com.ashafizullah.klikdash;

import android.content.SharedPreferences;

import java.util.Calendar;

/**
 * Lima Jam Doa Kristiani Harian (Ofisi Harian: Pagi/Lauds, Terce, Tengah Hari/Sext, Petang/Vesper, Malam/Compline).
 * Mode Tetap memakai 06:00, 09:00, 12:00, 18:00, 21:00; Mode Surya menyesuaikan jam Pagi, Tengah Hari, dan Petang
 * dengan terbit, kulminasi, dan terbenam matahari dari {@link SunTimes}.
 */
final class PrayerHours {
    static final int COUNT = 5;
    static final int PAGI = 0, TERCE = 1, TENGAH = 2, PETANG = 3, MALAM = 4;

    static final int MODE_FIXED = 0;
    static final int MODE_SOLAR = 1;

    private static final int[] FIXED_MINUTES = {6 * 60, 9 * 60, 12 * 60, 18 * 60, 21 * 60};

    private PrayerHours() { }

    static int mode(SharedPreferences p) {
        return p.getInt("prayMode", MODE_FIXED) == MODE_SOLAR ? MODE_SOLAR : MODE_FIXED;
    }

    /** Menit sejak tengah malam untuk kelima jam doa hari {@code day}. */
    static int[] compute(Calendar day, double lat, double lon, int mode) {
        if (mode != MODE_SOLAR) return FIXED_MINUTES.clone();
        int[] sun = SunTimes.compute(day, lat, lon);
        int pagi = sun[0];
        int tengah = Math.max(pagi + 60, sun[1]);
        int petang = Math.max(tengah + 60, sun[2]);
        int terce = clamp(9 * 60, pagi + 30, tengah - 30);
        int malam = Math.max(petang + 45, 21 * 60);
        if (malam >= 1440) malam = 23 * 60 + 30;
        return new int[]{pagi, terce, tengah, petang, malam};
    }

    private static int clamp(int v, int lo, int hi) {
        return lo > hi ? v : Math.max(lo, Math.min(hi, v));
    }

    /** Sejak pukul 15:00 beralih ke Saat Teduh Petang; sebelumnya Saat Teduh Pagi. */
    static boolean isEvening(int minuteOfDay) {
        return minuteOfDay >= 15 * 60;
    }

    static boolean notifyEnabled(SharedPreferences p, int index) {
        if (index < 0 || index >= COUNT) return false;
        boolean def = index == PAGI || index == PETANG;
        return p.getBoolean("prayRemind_" + index, def);
    }
}
