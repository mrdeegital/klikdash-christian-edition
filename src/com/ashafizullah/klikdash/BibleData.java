package com.ashafizullah.klikdash;

import android.content.Context;
import android.util.JsonReader;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

/**
 * Repositori 66 kitab Alkitab (Perjanjian Lama 1-39, Perjanjian Baru 40-66) dalam terjemahan Indonesia (TB)
 * dan Inggris Public Domain (WEB). WEB penuh dibundel terkompresi luring; TB menyertakan pasal pilihan luring,
 * otomatis mengunduh per pasal saat dibuka, atau dapat diunduh penuh satu kali lewat streaming {@link JsonReader}.
 */
final class BibleData {
    static final int BOOK_COUNT = 66;
    static final int NT_START = 40;
    static final String TR_TB = "TB", TR_WEB = "WEB";

    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");

    static final class Book {
        final int num;      // 1..66
        final int chapters;
        final String idName;
        final String enName;
        final String idAbbr;
        final String enAbbr;

        Book(int num, int chapters, String idName, String enName, String idAbbr, String enAbbr) {
            this.num = num;
            this.chapters = chapters;
            this.idName = idName;
            this.enName = enName;
            this.idAbbr = idAbbr;
            this.enAbbr = enAbbr;
        }

        String name(boolean en) { return en ? enName : idName; }
        String abbr(boolean en) { return en ? enAbbr : idAbbr; }
        boolean isNt() { return num >= NT_START; }
    }

    static final class Verse {
        final int num;
        final String text;

        Verse(int num, String text) {
            this.num = num;
            this.text = text;
        }
    }

    interface Progress {
        void onProgress(int versesWritten, int percentApprox);
    }

    static final Book[] BOOKS = {
            b(1, 50, "Kejadian", "Genesis", "Kej", "Gen"),
            b(2, 40, "Keluaran", "Exodus", "Kel", "Exo"),
            b(3, 27, "Imamat", "Leviticus", "Ima", "Lev"),
            b(4, 36, "Bilangan", "Numbers", "Bil", "Num"),
            b(5, 34, "Ulangan", "Deuteronomy", "Ula", "Deu"),
            b(6, 24, "Yosua", "Joshua", "Yos", "Jos"),
            b(7, 21, "Hakim-Hakim", "Judges", "Hak", "Jdg"),
            b(8, 4, "Rut", "Ruth", "Rut", "Rut"),
            b(9, 31, "1 Samuel", "1 Samuel", "1Sam", "1Sa"),
            b(10, 24, "2 Samuel", "2 Samuel", "2Sam", "2Sa"),
            b(11, 22, "1 Raja-Raja", "1 Kings", "1Raj", "1Ki"),
            b(12, 25, "2 Raja-Raja", "2 Kings", "2Raj", "2Ki"),
            b(13, 29, "1 Tawarikh", "1 Chronicles", "1Taw", "1Ch"),
            b(14, 36, "2 Tawarikh", "2 Chronicles", "2Taw", "2Ch"),
            b(15, 10, "Ezra", "Ezra", "Ezr", "Ezr"),
            b(16, 13, "Nehemia", "Nehemiah", "Neh", "Neh"),
            b(17, 10, "Ester", "Esther", "Est", "Est"),
            b(18, 42, "Ayub", "Job", "Ayb", "Job"),
            b(19, 150, "Mazmur", "Psalms", "Mzm", "Psa"),
            b(20, 31, "Amsal", "Proverbs", "Ams", "Pro"),
            b(21, 12, "Pengkhotbah", "Ecclesiastes", "Pkh", "Ecc"),
            b(22, 8, "Kidung Agung", "Song of Solomon", "Kid", "Sng"),
            b(23, 66, "Yesaya", "Isaiah", "Yes", "Isa"),
            b(24, 52, "Yeremia", "Jeremiah", "Yer", "Jer"),
            b(25, 5, "Ratapan", "Lamentations", "Rat", "Lam"),
            b(26, 48, "Yehezkiel", "Ezekiel", "Yeh", "Ezk"),
            b(27, 12, "Daniel", "Daniel", "Dan", "Dan"),
            b(28, 14, "Hosea", "Hosea", "Hos", "Hos"),
            b(29, 3, "Yoel", "Joel", "Yoe", "Joe"),
            b(30, 9, "Amos", "Amos", "Amo", "Amo"),
            b(31, 1, "Obaja", "Obadiah", "Oba", "Oba"),
            b(32, 4, "Yunus", "Jonah", "Yun", "Jon"),
            b(33, 7, "Mikha", "Micah", "Mik", "Mic"),
            b(34, 3, "Nahum", "Nahum", "Nah", "Nah"),
            b(35, 3, "Habakuk", "Habakkuk", "Hab", "Hab"),
            b(36, 3, "Zefanya", "Zephaniah", "Zef", "Zep"),
            b(37, 2, "Hagai", "Haggai", "Hag", "Hag"),
            b(38, 14, "Zakharia", "Zechariah", "Zak", "Zec"),
            b(39, 4, "Maleakhi", "Malachi", "Mal", "Mal"),
            b(40, 28, "Matius", "Matthew", "Mat", "Mat"),
            b(41, 16, "Markus", "Mark", "Mrk", "Mrk"),
            b(42, 24, "Lukas", "Luke", "Luk", "Luk"),
            b(43, 21, "Yohanes", "John", "Yoh", "Joh"),
            b(44, 28, "Kisah Para Rasul", "Acts", "Kis", "Act"),
            b(45, 16, "Roma", "Romans", "Rom", "Rom"),
            b(46, 16, "1 Korintus", "1 Corinthians", "1Kor", "1Co"),
            b(47, 13, "2 Korintus", "2 Corinthians", "2Kor", "2Co"),
            b(48, 6, "Galatia", "Galatians", "Gal", "Gal"),
            b(49, 6, "Efesus", "Ephesians", "Efe", "Eph"),
            b(50, 4, "Filipi", "Philippians", "Flp", "Php"),
            b(51, 4, "Kolose", "Colossians", "Kol", "Col"),
            b(52, 5, "1 Tesalonika", "1 Thessalonians", "1Tes", "1Th"),
            b(53, 3, "2 Tesalonika", "2 Thessalonians", "2Tes", "2Th"),
            b(54, 6, "1 Timotius", "1 Timothy", "1Tim", "1Ti"),
            b(55, 4, "2 Timotius", "2 Timothy", "2Tim", "2Ti"),
            b(56, 3, "Titus", "Titus", "Tit", "Tit"),
            b(57, 1, "Filemon", "Philemon", "Flm", "Phm"),
            b(58, 13, "Ibrani", "Hebrews", "Ibr", "Heb"),
            b(59, 5, "Yakobus", "James", "Yak", "Jas"),
            b(60, 5, "1 Petrus", "1 Peter", "1Pet", "1Pe"),
            b(61, 3, "2 Petrus", "2 Peter", "2Pet", "2Pe"),
            b(62, 5, "1 Yohanes", "1 John", "1Yoh", "1Jo"),
            b(63, 1, "2 Yohanes", "2 John", "2Yoh", "2Jo"),
            b(64, 1, "3 Yohanes", "3 John", "3Yoh", "3Jo"),
            b(65, 1, "Yudas", "Jude", "Yud", "Jud"),
            b(66, 22, "Wahyu", "Revelation", "Why", "Rev"),
    };

    private static Book b(int num, int chapters, String idName, String enName, String idAbbr, String enAbbr) {
        return new Book(num, chapters, idName, enName, idAbbr, enAbbr);
    }

    private BibleData() { }

    static Book get(int num) {
        return num >= 1 && num <= BOOK_COUNT ? BOOKS[num - 1] : null;
    }

    static int chaptersOf(int bookNum) {
        Book b = get(bookNum);
        return b != null ? b.chapters : 0;
    }

    static Book find(String query) {
        if (query == null) return null;
        String q = norm(query);
        if (q.isEmpty()) return null;
        try {
            int n = Integer.parseInt(q);
            return get(n);
        } catch (NumberFormatException ignored) { }

        for (Book bk : BOOKS) {
            if (norm(bk.idName).equals(q) || norm(bk.enName).equals(q)
                    || norm(bk.idAbbr).equals(q) || norm(bk.enAbbr).equals(q)) {
                return bk;
            }
        }
        // Alias umum Inggris/Indonesia
        if ("psalm".equals(q)) return get(19);
        if ("songofsongs".equals(q) || "kidung".equals(q)) return get(22);
        if ("kisah".equals(q) || "kpr".equals(q)) return get(44);
        if ("rajaraja".equals(q) || "1raja".equals(q)) return get(11);
        for (Book bk : BOOKS) {
            if (norm(bk.idName).startsWith(q) || norm(bk.enName).startsWith(q)) return bk;
        }
        for (Book bk : BOOKS) {
            if (norm(bk.idName).contains(q) || norm(bk.enName).contains(q)) return bk;
        }
        return null;
    }

    private static String norm(String s) {
        return s.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }

    static File offlineFile(Context c, String tr) {
        String name = TR_WEB.equals(tr) ? "bible-web.tsv" : "bible-tb.tsv";
        return new File(c.getFilesDir(), name);
    }

    static boolean hasFull(Context c, String tr) {
        if (TR_WEB.equals(tr)) return true; // WEB 66 kitab dibundel lengkap di assets/bible-web.tsv.gz
        File f = offlineFile(c, tr);
        return f.isFile() && f.length() > 1_000_000L;
    }

    private static File cacheFile(Context c, String tr, int book, int ch) {
        File dir = new File(c.getCacheDir(), "bible");
        if (!dir.isDirectory()) dir.mkdirs();
        return new File(dir, tr + "_" + book + "_" + ch + ".tsv");
    }

    /** Muat ayat satu pasal (1..N) dari penyimpanan luring, cache, aset APK, atau ambil daring bila perlu. */
    static List<Verse> chapter(Context c, String tr, int book, int ch) {
        if (book < 1 || book > BOOK_COUNT || ch < 1 || ch > chaptersOf(book)) {
            return Collections.emptyList();
        }
        tr = TR_WEB.equals(tr) ? TR_WEB : TR_TB;

        // 1. Berkas TSV lengkap hasil unduhan pengguna (mis. TB lengkap)
        File full = offlineFile(c, tr);
        if (full.isFile() && full.length() > 1_000_000L) {
            try (InputStream in = new FileInputStream(full)) {
                List<Verse> vs = parseTsvChapter(in, false, book, ch);
                if (!vs.isEmpty()) return vs;
            } catch (IOException ignored) { }
        }

        // 2. Aset bawaan APK (WEB lengkap, atau pasal pilihan starter TB)
        String asset = TR_WEB.equals(tr) ? "bible-web.tsv.gz" : "bible-tb-starter.tsv.gz";
        try (InputStream in = c.getAssets().open(asset)) {
            List<Verse> vs = parseTsvChapter(in, true, book, ch);
            if (!vs.isEmpty()) return vs;
        } catch (IOException ignored) { }

        // 3. Cache pasal yang sudah pernah dibuka sebelumnya
        File cf = cacheFile(c, tr, book, ch);
        if (cf.isFile()) {
            try (InputStream in = new FileInputStream(cf)) {
                List<Verse> vs = parseTsvChapter(in, false, book, ch);
                if (!vs.isEmpty()) return vs;
            } catch (IOException ignored) { }
        }

        // 4. Unduh pasal tunggal (~4 KB JSON) dari bolls.life dan simpan ke cache
        try {
            List<Verse> vs = fetchSingleChapter(tr, book, ch);
            if (!vs.isEmpty()) {
                saveChapterCache(cf, book, ch, vs);
                return vs;
            }
        } catch (Exception ignored) { }
        return Collections.emptyList();
    }

    static List<Verse> parseTsvChapter(InputStream in, boolean gzip, int targetBook, int targetChapter) throws IOException {
        InputStream stream = gzip ? new GZIPInputStream(in) : in;
        List<Verse> out = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8), 8192)) {
            String line;
            boolean passedBook = false;
            while ((line = br.readLine()) != null) {
                int t1 = line.indexOf('\t');
                if (t1 <= 0) continue;
                int b = parsePositiveInt(line, 0, t1);
                if (b != targetBook) {
                    if (passedBook && b > targetBook) break;
                    continue;
                }
                passedBook = true;
                int t2 = line.indexOf('\t', t1 + 1);
                if (t2 <= t1) continue;
                int ch = parsePositiveInt(line, t1 + 1, t2);
                if (ch != targetChapter) continue;
                int t3 = line.indexOf('\t', t2 + 1);
                if (t3 <= t2) continue;
                int vs = parsePositiveInt(line, t2 + 1, t3);
                if (vs <= 0) continue;
                out.add(new Verse(vs, line.substring(t3 + 1)));
            }
        }
        return out;
    }

    private static int parsePositiveInt(String s, int start, int end) {
        int val = 0;
        for (int i = start; i < end; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return -1;
            val = val * 10 + (c - '0');
        }
        return start < end ? val : -1;
    }

    private static List<Verse> fetchSingleChapter(String tr, int book, int ch) throws Exception {
        String url = "https://bolls.life/get-text/" + tr + "/" + book + "/" + ch + "/";
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("User-Agent", "KlikDash/" + BuildInfo.NAME);
        try (InputStream in = conn.getInputStream()) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) >= 0) buf.write(b, 0, n);
            JSONArray arr = new JSONArray(new String(buf.toByteArray(), StandardCharsets.UTF_8));
            List<Verse> out = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                int v = o.optInt("verse", i + 1);
                String t = cleanHtml(o.optString("text", ""));
                if (!t.isEmpty()) out.add(new Verse(v, t));
            }
            return out;
        } finally {
            conn.disconnect();
        }
    }

    private static void saveChapterCache(File cf, int book, int ch, List<Verse> vs) {
        File tmp = new File(cf.getPath() + ".tmp");
        try (Writer w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8))) {
            for (Verse v : vs) {
                w.write(book + "\t" + ch + "\t" + v.num + "\t" + v.text + "\n");
            }
            w.flush();
            if (!tmp.renameTo(cf)) {
                cf.delete();
                tmp.renameTo(cf);
            }
        } catch (IOException ignored) { }
    }

    /** Unduh terjemahan lengkap ({@code TB}) dengan streaming {@link JsonReader} agar hemat RAM di headunit. */
    static void downloadFull(Context c, String tr, Progress cb) throws IOException {
        tr = TR_WEB.equals(tr) ? TR_WEB : TR_TB;
        String url = "https://bolls.life/static/translations/" + tr + ".json";
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(12_000);
        conn.setReadTimeout(45_000);
        conn.setRequestProperty("User-Agent", "KlikDash/" + BuildInfo.NAME);
        File dst = offlineFile(c, tr);
        File tmp = new File(dst.getPath() + ".tmp");
        try {
            int code = conn.getResponseCode();
            if (code != 200) throw new IOException("HTTP " + code);
            try (InputStream in = conn.getInputStream();
                 Writer w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8), 32_768)) {
                convertJsonToTsv(in, w, cb);
            }
            if (!tmp.renameTo(dst)) {
                dst.delete();
                if (!tmp.renameTo(dst)) throw new IOException("rename failed");
            }
        } catch (IOException | RuntimeException e) {
            tmp.delete();
            throw e instanceof IOException ? (IOException) e : new IOException(e);
        } finally {
            conn.disconnect();
        }
    }

    static int convertJsonToTsv(InputStream jsonStream, Writer tsvOut, Progress cb) throws IOException {
        int written = 0;
        try (JsonReader jr = new JsonReader(new InputStreamReader(jsonStream, StandardCharsets.UTF_8))) {
            jr.beginArray();
            while (jr.hasNext()) {
                int book = 0, ch = 0, vs = 0;
                String text = "";
                jr.beginObject();
                while (jr.hasNext()) {
                    String name = jr.nextName();
                    if ("book".equals(name)) book = jr.nextInt();
                    else if ("chapter".equals(name)) ch = jr.nextInt();
                    else if ("verse".equals(name)) vs = jr.nextInt();
                    else if ("text".equals(name)) text = jr.nextString();
                    else jr.skipValue();
                }
                jr.endObject();
                if (book >= 1 && book <= BOOK_COUNT && ch >= 1 && ch <= chaptersOf(book) && vs >= 1) {
                    String cleaned = cleanHtml(text);
                    if (!cleaned.isEmpty()) {
                        tsvOut.write(book + "\t" + ch + "\t" + vs + "\t" + cleaned + "\n");
                        written++;
                        if (cb != null && (written % 500 == 0)) {
                            cb.onProgress(written, Math.min(99, (written * 100) / 31102));
                        }
                    }
                }
            }
            jr.endArray();
        }
        tsvOut.flush();
        if (cb != null) cb.onProgress(written, 100);
        return written;
    }

    static String cleanHtml(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String stripped = HTML_TAG.matcher(raw).replaceAll(" ");
        stripped = stripped.replace("&quot;", "\"").replace("&apos;", "'")
                .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&#39;", "'").replace("&nbsp;", " ");
        return MULTI_SPACE.matcher(stripped).replaceAll(" ").trim();
    }

    /** Nama versi Build ringan untuk header HTTP. */
    private static final class BuildInfo {
        static final String NAME = "1.10.6";
    }
}
