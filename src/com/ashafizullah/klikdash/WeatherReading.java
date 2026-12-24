package com.ashafizullah.klikdash;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Pembaca dan validator respon JSON Open-Meteo (suhu saat ini, kelembapan, kecepatan angin, kode kondisi WMO,
 * dan prakiraan per jam), diadaptasi dari proyek DOT DRIVE / CleanYourHeadunit.
 */
final class WeatherReading {
    final double temperature, humidity, wind;
    final int code;
    final String forecast;

    WeatherReading(JSONObject json, long nowMs) throws Exception {
        JSONObject current = json.getJSONObject("current");
        temperature = current.getDouble("temperature_2m");
        humidity = current.getDouble("relative_humidity_2m");
        wind = current.getDouble("wind_speed_10m");
        code = current.getInt("weather_code");
        if (Double.isNaN(temperature) || Double.isInfinite(temperature)
                || Double.isNaN(humidity) || Double.isInfinite(humidity)
                || Double.isNaN(wind) || Double.isInfinite(wind)
                || humidity < 0 || humidity > 100 || wind < 0 || code < 0) {
            throw new IllegalArgumentException("Invalid weather reading");
        }
        StringBuilder line = new StringBuilder();
        JSONObject hourly = json.optJSONObject("hourly");
        if (hourly != null) {
            JSONArray times = hourly.getJSONArray("time");
            JSONArray values = hourly.getJSONArray("temperature_2m");
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone(json.optString("timezone", "UTC")));
            int count = 0;
            for (int i = 0; i < times.length() && count < 4; i++) {
                String t = times.getString(i);
                Date date;
                try {
                    date = f.parse(t);
                } catch (ParseException e) {
                    continue;
                }
                if (date == null || date.getTime() < nowMs || i >= values.length() || values.isNull(i)) continue;
                if (count > 0) line.append("  ·  ");
                line.append(t.length() >= 16 ? t.substring(11, 16) : t)
                        .append(' ').append(Math.round(values.getDouble(i))).append("°C");
                count++;
                i++; // lompat per 2 jam agar ringkas
            }
        }
        forecast = line.toString();
    }

    int displayTemp(boolean fahrenheit) {
        return (int) Math.round(fahrenheit ? (temperature * 9.0 / 5.0 + 32.0) : temperature);
    }

    static String label(int code, boolean en) {
        if (code == 0) return en ? "Clear" : "Cerah";
        if (code >= 1 && code <= 3) return en ? "Cloudy" : "Berawan";
        if (code == 45 || code == 48) return en ? "Foggy" : "Berkabut";
        if (code >= 51 && code <= 57) return en ? "Drizzle" : "Gerimis";
        if (code >= 61 && code <= 67) return en ? "Rain" : "Hujan";
        if (code >= 71 && code <= 77) return en ? "Snow" : "Salju";
        if (code >= 80 && code <= 82) return en ? "Showers" : "Hujan lokal";
        if (code >= 85 && code <= 86) return en ? "Snow showers" : "Salju lokal";
        if (code >= 95 && code <= 99) return en ? "Thunderstorm" : "Badai petir";
        return en ? "Mixed" : "Lainnya";
    }
}
