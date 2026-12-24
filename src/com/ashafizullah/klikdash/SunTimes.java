package com.ashafizullah.klikdash;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * Perhitungan posisi matahari (NOAA) untuk tema otomatis Siang/Malam dan jadwal Jam Doa mode Surya.
 * Murni astronomi, tidak terikat kalender keagamaan mana pun.
 */
final class SunTimes {
    private static final double ZENITH = 90.833;

    private static final Map<String, double[]> TZ_COORDS = new HashMap<>();
    private static final Map<String, String> TZ_CITY = new HashMap<>();

    static {
        add("Asia/Jakarta", -6.1754, 106.8272, "JAKARTA");
        add("Asia/Pontianak", -0.0263, 109.3425, "PONTIANAK");
        add("Asia/Makassar", -5.1477, 119.4327, "MAKASSAR");
        add("Asia/Jayapura", -2.5916, 140.6690, "JAYAPURA");
        add("Asia/Singapore", 1.3521, 103.8198, "SINGAPORE");
        add("Asia/Kuala_Lumpur", 3.1390, 101.6869, "KUALA LUMPUR");
        add("Asia/Kuching", 1.5533, 110.3592, "KUCHING");
        add("Asia/Brunei", 4.9031, 114.9398, "BANDAR SERI BEGAWAN");
        add("Asia/Manila", 14.5995, 120.9842, "MANILA");
        add("Asia/Bangkok", 13.7563, 100.5018, "BANGKOK");
        add("Asia/Dili", -8.5569, 125.5603, "DILI");
        add("Australia/Sydney", -33.8688, 151.2093, "SYDNEY");
        add("Australia/Perth", -31.9505, 115.8605, "PERTH");
        add("Asia/Tokyo", 35.6762, 139.6503, "TOKYO");
        add("Asia/Seoul", 37.5665, 126.9780, "SEOUL");
        add("Europe/London", 51.5074, -0.1278, "LONDON");
        add("Europe/Amsterdam", 52.3676, 4.9041, "AMSTERDAM");
        add("America/New_York", 40.7128, -74.0060, "NEW YORK");
        add("America/Los_Angeles", 34.0522, -118.2437, "LOS ANGELES");
    }

    private static void add(String tz, double lat, double lon, String city) {
        TZ_COORDS.put(tz, new double[]{lat, lon});
        TZ_CITY.put(tz, city);
    }

    private SunTimes() { }

    static double[] guess(String tzId) {
        double[] c = tzId != null ? TZ_COORDS.get(tzId) : null;
        if (c != null) return new double[]{c[0], c[1]};
        TimeZone tz = tzId != null ? TimeZone.getTimeZone(tzId) : TimeZone.getDefault();
        double hours = tz.getRawOffset() / 3_600_000.0;
        return new double[]{0.0, hours * 15.0};
    }

    static String guessCity(String tzId) {
        String c = tzId != null ? TZ_CITY.get(tzId) : null;
        return c != null ? c : "LOCAL";
    }

    /** Kembalikan {@code [terbit, tengahHari, terbenam]} dalam menit sejak tengah malam (0..1439). */
    static int[] compute(Calendar day, double lat, double lon) {
        int doy = day.get(Calendar.DAY_OF_YEAR);
        double gamma = (2.0 * Math.PI / 365.0) * (doy - 1);
        double eqTime = 229.18 * (0.000075
                + 0.001868 * Math.cos(gamma) - 0.032077 * Math.sin(gamma)
                - 0.014615 * Math.cos(2 * gamma) - 0.040849 * Math.sin(2 * gamma));
        double decl = 0.006918
                - 0.399912 * Math.cos(gamma) + 0.070257 * Math.sin(gamma)
                - 0.006758 * Math.cos(2 * gamma) + 0.000907 * Math.sin(2 * gamma)
                - 0.002697 * Math.cos(3 * gamma) + 0.00148 * Math.sin(3 * gamma);

        double latRad = Math.toRadians(Math.max(-89.0, Math.min(89.0, lat)));
        double cosHa = (Math.cos(Math.toRadians(ZENITH)) / (Math.cos(latRad) * Math.cos(decl)))
                - Math.tan(latRad) * Math.tan(decl);
        cosHa = Math.max(-0.9999, Math.min(0.9999, cosHa));
        double haDeg = Math.toDegrees(Math.acos(cosHa));

        double tzMin = day.getTimeZone().getOffset(day.getTimeInMillis()) / 60_000.0;
        double noonMin = 720.0 - 4.0 * lon - eqTime + tzMin;
        int sunrise = mod1440((int) Math.round(noonMin - 4.0 * haDeg));
        int noon = mod1440((int) Math.round(noonMin));
        int sunset = mod1440((int) Math.round(noonMin + 4.0 * haDeg));
        return new int[]{sunrise, noon, sunset};
    }

    /** Menit terbit dan terbenam: {@code [terbit, terbenam]}. */
    static int[] sun(Calendar day, double lat, double lon) {
        int[] c = compute(day, lat, lon);
        return new int[]{c[0], c[2]};
    }

    private static int mod1440(int m) {
        int r = m % 1440;
        return r < 0 ? r + 1440 : r;
    }
}
