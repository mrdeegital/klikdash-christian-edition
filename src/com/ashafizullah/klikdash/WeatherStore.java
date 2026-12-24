package com.ashafizullah.klikdash;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Penyimpanan cache dan pembaruan cuaca Open-Meteo (otomatis mengikuti GPS home atau kota pilihan pengguna)
 * dalam penyimpanan DE agar selalu tersedia sejak menyala.
 */
final class WeatherStore {
    private static final long STALE_MS = 30 * 60 * 1000L;
    private static volatile long lastAttemptAt;
    private static volatile boolean fetching;
    static final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private WeatherStore() { }

    static boolean useFahrenheit(Context c) {
        return Prefs.of(c).getBoolean("weatherF", false);
    }

    static WeatherReading cached(Context c) {
        String raw = Prefs.of(c).getString("weatherJson", "");
        if (raw.isEmpty()) return null;
        try {
            return new WeatherReading(new JSONObject(raw), System.currentTimeMillis());
        } catch (Exception e) {
            return null;
        }
    }

    static String summary(Context c) {
        WeatherReading r = cached(c);
        if (r == null) return "";
        boolean f = useFahrenheit(c);
        boolean en = Lang.en();
        return r.displayTemp(f) + (f ? "°F · " : "°C · ") + WeatherReading.label(r.code, en).toUpperCase(Lang.locale());
    }

    static void maybeRefresh(Context c, double lat, double lon) {
        long updated = Prefs.of(c).getLong("weatherUpdated", 0);
        long now = System.currentTimeMillis();
        if (fetching || now - Math.max(updated, lastAttemptAt) < STALE_MS) return;
        refreshAsync(c, lat, lon, null);
    }

    static void refreshAsync(Context c, double lat, double lon, Runnable onDone) {
        final double useLat = customLat(c, lat);
        final double useLon = customLon(c, lon);
        if (fetching) { if (onDone != null) MAIN.post(onDone); return; }
        fetching = true;
        lastAttemptAt = System.currentTimeMillis();
        final Context app = c.getApplicationContext();
        new Thread(() -> {
            try {
                String url = "https://api.open-meteo.com/v1/forecast?latitude="
                        + URLEncoder.encode(String.valueOf(useLat), "UTF-8")
                        + "&longitude=" + URLEncoder.encode(String.valueOf(useLon), "UTF-8")
                        + "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
                        + "&hourly=temperature_2m&forecast_days=2&timezone=auto";
                JSONObject json = readJson(url);
                new WeatherReading(json, System.currentTimeMillis());
                Prefs.of(app).edit()
                        .putString("weatherJson", json.toString())
                        .putLong("weatherUpdated", System.currentTimeMillis())
                        .apply();
            } catch (Exception ignored) {
            } finally {
                fetching = false;
                MAIN.post(() -> {
                    for (Runnable l : listeners) l.run();
                    if (onDone != null) onDone.run();
                });
            }
        }, "weather-sync").start();
    }

    static void showDialog(HomeActivity h) {
        boolean en = Lang.en();
        SharedPreferences p = Prefs.of(h);
        WeatherReading r = cached(h);
        String city = p.getString("weatherCity", h.loc.city != null ? h.loc.city : "GPS");
        boolean f = useFahrenheit(h);

        Sheet s = new Sheet(h, HomeActivity.AMBER, h.getString(R.string.weather_tag),
                h.getString(R.string.weather_title, city), HelpVideo.NONE);
        if (r != null) {
            String temp = r.displayTemp(f) + (f ? "°F" : "°C") + " — " + WeatherReading.label(r.code, en);
            s.text(temp, HomeActivity.AMBER);
            s.text(h.getString(R.string.weather_metrics, Math.round(r.humidity), Math.round(r.wind)), 0);
            if (!r.forecast.isEmpty()) s.text(h.getString(R.string.weather_forecast, r.forecast), 0);
        } else {
            s.text(h.getString(R.string.weather_empty), 0);
        }
        s.key(h.getString(R.string.weather_refresh), true, () -> {
            refreshAsync(h, h.loc.lat, h.loc.lon, h::updateWeather);
        });
        s.key(h.getString(f ? R.string.weather_unit_c : R.string.weather_unit_f), false, () -> {
            p.edit().putBoolean("weatherF", !f).apply();
            h.updateWeather();
            showDialog(h);
        });
        s.key(h.getString(R.string.weather_pick_city), false, () -> {
            showCitySearch(h);
        });
        if (p.contains("weatherLat")) {
            s.key(h.getString(R.string.weather_use_gps), false, () -> {
                p.edit().remove("weatherLat").remove("weatherLon").remove("weatherCity").remove("weatherUpdated").apply();
                refreshAsync(h, h.loc.lat, h.loc.lon, h::updateWeather);
            });
        }
        s.show();
    }

    private static void showCitySearch(HomeActivity h) {
        EditText input = new EditText(h);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint(h.getString(R.string.weather_city_hint));
        int pad = h.px(18);
        LinearLayout box = new LinearLayout(h);
        box.setPadding(pad, pad, pad, 0);
        box.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        SettingsActivity.showDark(new AlertDialog.Builder(h)
                .setTitle(h.getString(R.string.weather_pick_city))
                .setView(box)
                .setNegativeButton(h.getString(R.string.common_cancel), null)
                .setPositiveButton(h.getString(R.string.home_search_short), (d, w) -> {
                    String q = input.getText().toString().trim();
                    if (q.length() < 2) return;
                    new Thread(() -> {
                        try {
                            String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                                    + URLEncoder.encode(q, "UTF-8") + "&count=5&language="
                                    + (Lang.en() ? "en" : "id") + "&format=json";
                            JSONArray arr = readJson(url).optJSONArray("results");
                            h.runOnUiThread(() -> pickFromResults(h, arr));
                        } catch (Exception e) {
                            h.runOnUiThread(() -> Notice.fail(h, h.getString(R.string.weather_search_fail)));
                        }
                    }, "weather-geo").start();
                }));
    }

    private static void pickFromResults(HomeActivity h, JSONArray arr) {
        if (arr == null || arr.length() == 0) {
            Notice.info(h, h.getString(R.string.weather_city_none));
            return;
        }
        List<JSONObject> places = new ArrayList<>();
        String[] labels = new String[arr.length()];
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            places.add(o);
            String admin = o.optString("admin1", "");
            String country = o.optString("country", "");
            labels[i] = o.optString("name", "") + (admin.isEmpty() ? "" : ", " + admin)
                    + (country.isEmpty() ? "" : " (" + country + ")");
        }
        SettingsActivity.showDark(new AlertDialog.Builder(h)
                .setTitle(h.getString(R.string.weather_pick_city))
                .setItems(labels, (d, which) -> {
                    if (which < 0 || which >= places.size()) return;
                    JSONObject o = places.get(which);
                    double la = o.optDouble("latitude");
                    double lo = o.optDouble("longitude");
                    String name = o.optString("name", "").toUpperCase(Lang.locale());
                    Prefs.of(h).edit()
                            .putString("weatherCity", name)
                            .putString("weatherLat", String.valueOf(la))
                            .putString("weatherLon", String.valueOf(lo))
                            .remove("weatherUpdated")
                            .apply();
                    refreshAsync(h, la, lo, h::updateWeather);
                }));
    }

    private static double customLat(Context c, double defLat) {
        try {
            String s = Prefs.of(c).getString("weatherLat", null);
            return s != null ? Double.parseDouble(s) : defLat;
        } catch (NumberFormatException e) {
            return defLat;
        }
    }

    private static double customLon(Context c, double defLon) {
        try {
            String s = Prefs.of(c).getString("weatherLon", null);
            return s != null ? Double.parseDouble(s) : defLon;
        } catch (NumberFormatException e) {
            return defLon;
        }
    }

    private static JSONObject readJson(String address) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(address).openConnection();
        conn.setConnectTimeout(7000);
        conn.setReadTimeout(7000);
        conn.setInstanceFollowRedirects(false);
        try {
            int code = conn.getResponseCode();
            if (code != 200) throw new IOException("HTTP " + code);
            try (BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder out = new StringBuilder();
                char[] buf = new char[4096];
                int n;
                while ((n = r.read(buf)) >= 0) {
                    if (out.length() + n > 262_144) throw new IOException("Response too large");
                    out.append(buf, 0, n);
                }
                return new JSONObject(out.toString());
            }
        } finally {
            conn.disconnect();
        }
    }
}
