package com.ashafizullah.klikdash;

import java.util.Calendar;

/**
 * Kalender Liturgi Kristiani (Ekumenis / Gregorian): menghitung hari Paskah dengan algoritma Computus,
 * menentukan masa liturgi (Adven, Natal, Epifani, Prapaskah, Pekan Suci, Paskah, Pentakosta, Minggu Biasa)
 * serta hari-hari raya besar Kristen sepanjang tahun.
 */
final class LiturgicalCalendar {
    static final int SEASON_ADVENT = 0;
    static final int SEASON_CHRISTMAS = 1;
    static final int SEASON_EPIPHANY = 2;
    static final int SEASON_LENT = 3;
    static final int SEASON_HOLY_WEEK = 4;
    static final int SEASON_EASTER = 5;
    static final int SEASON_PENTECOST = 6;
    static final int SEASON_ORDINARY = 7;

    static final int FEAST_NONE = -1;
    static final int FEAST_CHRISTMAS = 0;
    static final int FEAST_NEW_YEAR = 1;
    static final int FEAST_EPIPHANY = 2;
    static final int FEAST_ASH_WEDNESDAY = 3;
    static final int FEAST_PALM_SUNDAY = 4;
    static final int FEAST_MAUNDY_THURSDAY = 5;
    static final int FEAST_GOOD_FRIDAY = 6;
    static final int FEAST_EASTER = 7;
    static final int FEAST_ASCENSION = 8;
    static final int FEAST_PENTECOST = 9;
    static final int FEAST_TRINITY = 10;
    static final int FEAST_CHRIST_KING = 11;

    static final class Info {
        final int season;
        final int feast;
        final int week; // 1..N bila relevan, 0 bila tidak ditampilkan

        Info(int season, int feast, int week) {
            this.season = season;
            this.feast = feast;
            this.week = week;
        }
    }

    private LiturgicalCalendar() { }

    /** Hari sejak 1970-01-01 (algoritma Howard Hinnant, bebas pergeseran DST). */
    static long daysSince1970(int y, int m, int d) {
        int yy = m <= 2 ? y - 1 : y;
        long era = (yy >= 0 ? yy : yy - 399) / 400;
        long yoe = yy - era * 400;
        int doy = (153 * (m + (m > 2 ? -3 : 9)) + 2) / 5 + d - 1;
        long doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
        return era * 146097 + doe - 719468;
    }

    /** Minggu Paskah Gregorian (Computus Meeus/Jones/Butcher) dalam hari sejak 1970-01-01. */
    static long easterDays(int year) {
        int a = year % 19;
        int b = year / 100;
        int c = year % 100;
        int d = b / 4;
        int e = b % 4;
        int f = (b + 8) / 25;
        int g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4;
        int k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int month = (h + l - 7 * m + 114) / 31;
        int day = ((h + l - 7 * m + 114) % 31) + 1;
        return daysSince1970(year, month, day);
    }

    /** Hari Minggu Adven Pertama: hari Minggu terdekat dengan 30 November (27 Nov - 3 Des). */
    static long firstAdventDays(int year) {
        long nov30 = daysSince1970(year, 11, 30);
        int dow = (int) Math.floorMod(nov30 + 4, 7L); // 0=Minggu .. 6=Sabtu (1970-01-01 = Kamis=4)
        return dow <= 3 ? nov30 - dow : nov30 + (7 - dow);
    }

    static Info of(Calendar cal) {
        return of(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    static Info of(int year, int month1to12, int day) {
        long d = daysSince1970(year, month1to12, day);
        long easter = easterDays(year);
        long ashWed = easter - 46;
        long palmSun = easter - 7;
        long maundyThu = easter - 3;
        long goodFri = easter - 2;
        long ascension = easter + 39;
        long pentecost = easter + 49;
        long trinity = easter + 56;
        long advent1 = firstAdventDays(year);
        long christKing = advent1 - 7;
        long christmas = daysSince1970(year, 12, 25);
        long jan1 = daysSince1970(year, 1, 1);
        long epiphany = daysSince1970(year, 1, 6);

        int feast = FEAST_NONE;
        if (d == christmas) feast = FEAST_CHRISTMAS;
        else if (d == jan1) feast = FEAST_NEW_YEAR;
        else if (d == epiphany) feast = FEAST_EPIPHANY;
        else if (d == ashWed) feast = FEAST_ASH_WEDNESDAY;
        else if (d == palmSun) feast = FEAST_PALM_SUNDAY;
        else if (d == maundyThu) feast = FEAST_MAUNDY_THURSDAY;
        else if (d == goodFri) feast = FEAST_GOOD_FRIDAY;
        else if (d == easter) feast = FEAST_EASTER;
        else if (d == ascension) feast = FEAST_ASCENSION;
        else if (d == pentecost) feast = FEAST_PENTECOST;
        else if (d == trinity) feast = FEAST_TRINITY;
        else if (d == christKing) feast = FEAST_CHRIST_KING;

        int season;
        int week = 0;
        if (d >= advent1 && d < christmas) {
            season = SEASON_ADVENT;
            week = (int) ((d - advent1) / 7) + 1;
        } else if (d >= christmas || d < epiphany) {
            season = SEASON_CHRISTMAS;
        } else if (d < ashWed) {
            season = SEASON_EPIPHANY;
        } else if (d < palmSun) {
            season = SEASON_LENT;
            long firstLentSun = ashWed + 4;
            if (d >= firstLentSun) week = (int) ((d - firstLentSun) / 7) + 1;
        } else if (d < easter) {
            season = SEASON_HOLY_WEEK;
        } else if (d < pentecost) {
            season = SEASON_EASTER;
            week = (int) ((d - easter) / 7) + 1;
        } else if (d <= trinity) {
            season = SEASON_PENTECOST;
        } else {
            season = SEASON_ORDINARY;
        }
        return new Info(season, feast, week);
    }

    /** Format ringkas untuk baris tanggal home: nama hari raya bila ada, atau masa liturgi (+ minggu). */
    static String format(Calendar cal, String[] seasons, String[] feasts) {
        Info info = of(cal);
        if (info.feast != FEAST_NONE && feasts != null && info.feast < feasts.length) {
            return feasts[info.feast];
        }
        if (seasons == null || info.season >= seasons.length) return "";
        String s = seasons[info.season];
        return info.week > 0 ? s + " " + roman(info.week) : s;
    }

    private static String roman(int n) {
        switch (n) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            case 5: return "V";
            case 6: return "VI";
            case 7: return "VII";
            default: return String.valueOf(n);
        }
    }
}
