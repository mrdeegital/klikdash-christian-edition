package com.ashafizullah.klikdash;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pembaca materi Saat Teduh Pagi & Petang dari {@code assets/devotion.json}.
 */
final class DevotionData {
    static final String PAGI = "pagi", PETANG = "petang";

    static final class Item {
        final String id;
        final String titleId, titleEn;
        final String refId, refEn;
        final String textId, textEn;
        final String amenId, amenEn;
        final int repeat;

        Item(String id, String titleId, String titleEn, String refId, String refEn,
             String textId, String textEn, String amenId, String amenEn, int repeat) {
            this.id = id;
            this.titleId = titleId;
            this.titleEn = titleEn;
            this.refId = refId;
            this.refEn = refEn;
            this.textId = textId;
            this.textEn = textEn;
            this.amenId = amenId;
            this.amenEn = amenEn;
            this.repeat = Math.max(1, repeat);
        }

        String title(boolean en) { return en ? titleEn : titleId; }
        String ref(boolean en) { return en ? refEn : refId; }
        String text(boolean en) { return en ? textEn : textId; }
        String amen(boolean en) { return en ? amenEn : amenId; }
    }

    private static List<Item> morningCache, eveningCache;

    private DevotionData() { }

    static synchronized List<Item> load(Context c, String period) {
        boolean eve = PETANG.equals(period);
        List<Item> cached = eve ? eveningCache : morningCache;
        if (cached != null) return cached;
        try (InputStream in = c.getAssets().open("devotion.json")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
            String raw = new String(out.toByteArray(), StandardCharsets.UTF_8);
            morningCache = parse(raw, PAGI);
            eveningCache = parse(raw, PETANG);
            return eve ? eveningCache : morningCache;
        } catch (IOException | JSONException e) {
            return Collections.emptyList();
        }
    }

    static List<Item> parse(String json, String period) throws JSONException {
        JSONObject root = new JSONObject(json);
        String key = PETANG.equals(period) ? "evening" : "morning";
        JSONArray arr = root.getJSONArray(key);
        List<Item> list = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            list.add(new Item(
                    o.getString("id"),
                    o.getString("titleId"),
                    o.getString("titleEn"),
                    o.optString("refId", ""),
                    o.optString("refEn", ""),
                    o.getString("textId"),
                    o.getString("textEn"),
                    o.optString("amenId", ""),
                    o.optString("amenEn", ""),
                    o.optInt("repeat", 1)
            ));
        }
        return Collections.unmodifiableList(list);
    }
}
