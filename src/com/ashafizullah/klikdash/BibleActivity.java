package com.ashafizullah.klikdash;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Pembaca Alkitab 66 kitab (Perjanjian Lama &amp; Perjanjian Baru) untuk kabin mobil: pemilih kitab dan pasal cepat,
 * teks serif kontras tinggi, dukungan terjemahan TB &amp; WEB (100% luring untuk WEB dan pasal pilihan TB, dengan
 * pengunduhan penuh TB satu kali serta pemutar suara TTS per ayat di {@link BibleService}).
 */
public final class BibleActivity extends Activity {
    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private static final int TESTAMENT_ALL = 0, TESTAMENT_OT = 1, TESTAMENT_NT = 2;

    private int themeBuilt;
    private float dp, sp;
    private SharedPreferences prefs;
    private Typeface fBold, fMed, fMono, fMonoBold, fSerif;

    private int book = 43, chapter = 3, activeVerse = 16;
    private String trans = BibleData.TR_TB;
    private int testament = TESTAMENT_ALL;
    private boolean downloading;
    private int downloadPct;
    private int loadGen;

    private List<BibleData.Verse> verses = new ArrayList<>();
    private final List<BibleData.Book> filteredBooks = new ArrayList<>();

    private TextView vChapterHead, vStatus;
    private Key vTrans, vDownload, vPlay, vRepeat, kAll, kOt, kNt;
    private ListView bookListView, verseListView;
    private ScrollView chapterGridScroll;
    private LinearLayout leftCard;
    private GridLayout chapterGrid;
    private BookAdapter bookAdapter;
    private VerseAdapter verseAdapter;

    private final Runnable serviceSync = this::onServiceUpdate;

    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(Lang.wrap(base));
    }

    @Override protected void onCreate(Bundle b) {
        themeBuilt = Theme.apply(this);
        super.onCreate(b);
        prefs = Prefs.of(this);
        dp = getResources().getDisplayMetrics().density;
        sp = getResources().getDisplayMetrics().scaledDensity;

        fBold = Compat.font(getAssets(), "display.ttf", "'opsz' 36, 'wght' 700", Typeface.DEFAULT_BOLD);
        fMed = Compat.font(getAssets(), "display.ttf", "'opsz' 36, 'wght' 500", Typeface.DEFAULT);
        fMono = Compat.font(getAssets(), "mono.ttf", "'wdth' 100, 'wght' 400", Typeface.MONOSPACE);
        fMonoBold = Compat.font(getAssets(), "mono.ttf", "'wdth' 100, 'wght' 700", Typeface.MONOSPACE);
        fSerif = Typeface.createFromAsset(getAssets(), "serif.ttf");

        trans = prefs.getString("bibleTrans", Lang.en() ? BibleData.TR_WEB : BibleData.TR_TB);
        if (!BibleData.TR_WEB.equals(trans)) trans = BibleData.TR_TB;
        book = prefs.getInt("bibleBook", 43);
        chapter = prefs.getInt("bibleChapter", 3);
        activeVerse = prefs.getInt("bibleVerse", 16);

        Intent in = getIntent();
        if (in != null) {
            if (in.hasExtra("book")) book = in.getIntExtra("book", book);
            if (in.hasExtra("chapter")) chapter = in.getIntExtra("chapter", chapter);
            if (in.hasExtra("verse")) activeVerse = in.getIntExtra("verse", 1);
            String t = in.getStringExtra("trans");
            if (t != null) trans = BibleData.TR_WEB.equals(t) ? BibleData.TR_WEB : BibleData.TR_TB;
        }
        book = Math.max(1, Math.min(book, BibleData.BOOK_COUNT));
        chapter = Math.max(1, Math.min(chapter, BibleData.chaptersOf(book)));

        buildLayout();
        rebuildBookFilter();
        loadChapter();
    }

    @Override protected void onResume() {
        super.onResume();
        if (Theme.stale(this, themeBuilt)) { recreate(); return; }
        BibleService.listeners.add(serviceSync);
        onServiceUpdate();
    }

    @Override protected void onPause() {
        BibleService.listeners.remove(serviceSync);
        super.onPause();
    }

    private void onServiceUpdate() {
        if (BibleService.active && BibleService.book == book && BibleService.chapter == chapter) {
            if (BibleService.verse != activeVerse) {
                activeVerse = BibleService.verse;
                verseAdapter.notifyDataSetChanged();
                verseListView.smoothScrollToPosition(Math.max(0, activeVerse - 1));
            }
        }
        updateControls();
    }

    private void buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        Theme.fill(root);
        root.setPadding(px(16), px(12), px(16), px(12));

        // Top Bar
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        Key back = key(getString(R.string.common_back), false, this::finish);
        top.addView(back, new LinearLayout.LayoutParams(WRAP, px(44)));

        TextView title = new TextView(this);
        title.setTypeface(fBold);
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(18));
        title.setTextColor(HomeActivity.TEXT);
        title.setLetterSpacing(0.08f);
        title.setText(R.string.app_bible);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(WRAP, WRAP);
        tlp.leftMargin = px(14);
        top.addView(title, tlp);

        View spc = new View(this);
        top.addView(spc, new LinearLayout.LayoutParams(0, 1, 1f));

        vTrans = key(trans, false, this::toggleTranslation);
        top.addView(vTrans, new LinearLayout.LayoutParams(WRAP, px(42)));

        vDownload = key(getString(R.string.bible_download_tb), false, this::startDownloadTb);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(WRAP, px(42));
        dlp.leftMargin = px(8);
        top.addView(vDownload, dlp);

        vRepeat = key(repeatLabel(), false, this::cycleRepeat);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(WRAP, px(42));
        rlp.leftMargin = px(8);
        top.addView(vRepeat, rlp);

        vPlay = key(getString(R.string.devotion_listen), false, this::toggleAudio);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(WRAP, px(42));
        plp.leftMargin = px(8);
        top.addView(vPlay, plp);

        root.addView(top, new LinearLayout.LayoutParams(MATCH, WRAP));

        // Body
        boolean wide = getResources().getConfiguration().screenWidthDp >= 720;
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        blp.topMargin = px(10);
        root.addView(body, blp);

        // Panel kiri: filter PL/PB + daftar kitab + grid pasal
        leftCard = new LinearLayout(this);
        leftCard.setOrientation(LinearLayout.VERTICAL);
        leftCard.setBackground(cardBg());
        leftCard.setPadding(px(12), px(12), px(12), px(12));
        LinearLayout.LayoutParams llp = wide
                ? new LinearLayout.LayoutParams(px(300), MATCH)
                : new LinearLayout.LayoutParams(MATCH, px(210));
        if (wide) llp.rightMargin = px(12); else llp.bottomMargin = px(10);
        body.addView(leftCard, llp);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        kAll = key(getString(R.string.bible_all), true, () -> setTestament(TESTAMENT_ALL));
        kOt = key(getString(R.string.bible_ot), false, () -> setTestament(TESTAMENT_OT));
        kNt = key(getString(R.string.bible_nt), false, () -> setTestament(TESTAMENT_NT));
        tabs.addView(kAll, new LinearLayout.LayoutParams(0, px(38), 1f));
        LinearLayout.LayoutParams otLp = new LinearLayout.LayoutParams(0, px(38), 1f);
        otLp.leftMargin = px(6);
        tabs.addView(kOt, otLp);
        LinearLayout.LayoutParams ntLp = new LinearLayout.LayoutParams(0, px(38), 1f);
        ntLp.leftMargin = px(6);
        tabs.addView(kNt, ntLp);
        leftCard.addView(tabs, new LinearLayout.LayoutParams(MATCH, WRAP));

        bookAdapter = new BookAdapter();
        bookListView = new ListView(this);
        bookListView.setDivider(null);
        bookListView.setAdapter(bookAdapter);
        bookListView.setOnItemClickListener((p, v, pos, id) -> {
            BibleData.Book bk = filteredBooks.get(pos);
            book = bk.num;
            if (bk.chapters == 1) {
                chapter = 1;
                activeVerse = 1;
                loadChapter();
            } else {
                showChapterPicker(bk);
            }
        });
        LinearLayout.LayoutParams lvLp = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        lvLp.topMargin = px(8);
        leftCard.addView(bookListView, lvLp);

        chapterGridScroll = new ScrollView(this);
        chapterGridScroll.setVisibility(View.GONE);
        chapterGrid = new GridLayout(this);
        chapterGrid.setColumnCount(5);
        chapterGridScroll.addView(chapterGrid, new ScrollView.LayoutParams(MATCH, WRAP));
        leftCard.addView(chapterGridScroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        // Panel kanan: header pasal + daftar ayat
        LinearLayout rightCard = new LinearLayout(this);
        rightCard.setOrientation(LinearLayout.VERTICAL);
        rightCard.setBackground(cardBg());
        rightCard.setPadding(px(18), px(14), px(18), px(10));
        body.addView(rightCard, new LinearLayout.LayoutParams(wide ? 0 : MATCH, wide ? MATCH : 0, 1f));

        LinearLayout chBar = new LinearLayout(this);
        chBar.setOrientation(LinearLayout.HORIZONTAL);
        chBar.setGravity(Gravity.CENTER_VERTICAL);

        Key prevCh = key("‹", false, () -> stepChapter(-1));
        chBar.addView(prevCh, new LinearLayout.LayoutParams(px(48), px(40)));

        vChapterHead = new TextView(this);
        vChapterHead.setTypeface(fBold);
        vChapterHead.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(18));
        vChapterHead.setTextColor(HomeActivity.AMBER);
        vChapterHead.setGravity(Gravity.CENTER);
        vChapterHead.setOnClickListener(v -> showChapterPicker(BibleData.get(book)));
        chBar.addView(vChapterHead, new LinearLayout.LayoutParams(0, WRAP, 1f));

        Key nextCh = key("›", false, () -> stepChapter(1));
        chBar.addView(nextCh, new LinearLayout.LayoutParams(px(48), px(40)));

        rightCard.addView(chBar, new LinearLayout.LayoutParams(MATCH, WRAP));

        vStatus = new TextView(this);
        vStatus.setTypeface(fMono);
        vStatus.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(11));
        vStatus.setTextColor(HomeActivity.DIM);
        vStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(MATCH, WRAP);
        slp.bottomMargin = px(6);
        rightCard.addView(vStatus, slp);

        verseAdapter = new VerseAdapter();
        verseListView = new ListView(this);
        verseListView.setDivider(null);
        verseListView.setAdapter(verseAdapter);
        verseListView.setOnItemClickListener((p, v, pos, id) -> {
            if (pos < 0 || pos >= verses.size()) return;
            activeVerse = verses.get(pos).num;
            savePosition();
            verseAdapter.notifyDataSetChanged();
            if (BibleService.active) {
                BibleService.play(this, book, chapter, activeVerse, trans);
            }
        });
        rightCard.addView(verseListView, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        setContentView(root);
        updateControls();
    }

    private void rebuildBookFilter() {
        filteredBooks.clear();
        for (BibleData.Book bk : BibleData.BOOKS) {
            if (testament == TESTAMENT_OT && bk.isNt()) continue;
            if (testament == TESTAMENT_NT && !bk.isNt()) continue;
            filteredBooks.add(bk);
        }
        kAll.setOn(testament == TESTAMENT_ALL);
        kOt.setOn(testament == TESTAMENT_OT);
        kNt.setOn(testament == TESTAMENT_NT);
        bookAdapter.notifyDataSetChanged();
        for (int i = 0; i < filteredBooks.size(); i++) {
            if (filteredBooks.get(i).num == book) {
                bookListView.setSelection(i);
                break;
            }
        }
    }

    private void setTestament(int t) {
        testament = t;
        chapterGridScroll.setVisibility(View.GONE);
        bookListView.setVisibility(View.VISIBLE);
        rebuildBookFilter();
    }

    private void showChapterPicker(BibleData.Book bk) {
        if (bk == null) return;
        book = bk.num;
        bookListView.setVisibility(View.GONE);
        chapterGridScroll.setVisibility(View.VISIBLE);
        chapterGrid.removeAllViews();
        boolean en = Lang.en();

        Key backBooks = key("← " + bk.name(en).toUpperCase(Lang.locale()), false, () -> {
            chapterGridScroll.setVisibility(View.GONE);
            bookListView.setVisibility(View.VISIBLE);
            rebuildBookFilter();
        });
        GridLayout.LayoutParams hdrLp = new GridLayout.LayoutParams();
        hdrLp.columnSpec = GridLayout.spec(0, 5);
        hdrLp.width = MATCH;
        hdrLp.height = px(40);
        hdrLp.bottomMargin = px(8);
        chapterGrid.addView(backBooks, hdrLp);

        for (int c = 1; c <= bk.chapters; c++) {
            final int ch = c;
            Key cell = key(String.valueOf(ch), ch == chapter, () -> {
                chapter = ch;
                activeVerse = 1;
                chapterGridScroll.setVisibility(View.GONE);
                bookListView.setVisibility(View.VISIBLE);
                loadChapter();
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = px(42);
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(px(2), px(2), px(2), px(2));
            chapterGrid.addView(cell, lp);
        }
    }

    private void stepChapter(int delta) {
        if (delta > 0) {
            if (chapter < BibleData.chaptersOf(book)) {
                chapter++;
            } else if (book < BibleData.BOOK_COUNT) {
                book++;
                chapter = 1;
            }
        } else {
            if (chapter > 1) {
                chapter--;
            } else if (book > 1) {
                book--;
                chapter = BibleData.chaptersOf(book);
            }
        }
        activeVerse = 1;
        loadChapter();
    }

    private void loadChapter() {
        savePosition();
        final int gen = ++loadGen;
        final int b = book, ch = chapter;
        final String tr = trans;
        BibleData.Book bk = BibleData.get(b);
        vChapterHead.setText((bk != null ? bk.name(Lang.en()).toUpperCase(Lang.locale()) : b) + " " + ch);
        vStatus.setText(R.string.bible_loading);
        bookAdapter.notifyDataSetChanged();

        new Thread(() -> {
            List<BibleData.Verse> list = BibleData.chapter(BibleActivity.this, tr, b, ch);
            runOnUiThread(() -> {
                if (gen != loadGen) return;
                verses = list;
                verseAdapter.notifyDataSetChanged();
                if (list.isEmpty()) {
                    vStatus.setText(R.string.bible_need_net);
                } else {
                    int idx = Math.max(0, Math.min(activeVerse - 1, list.size() - 1));
                    verseListView.setSelection(idx);
                    vStatus.setText(trans + " · " + list.size() + " " + getString(R.string.bible_verses_unit));
                }
                updateControls();
            });
        }, "bible-ui-load").start();
    }

    private void toggleTranslation() {
        trans = BibleData.TR_TB.equals(trans) ? BibleData.TR_WEB : BibleData.TR_TB;
        prefs.edit().putString("bibleTrans", trans).apply();
        vTrans.setLabel(trans);
        loadChapter();
        if (BibleService.active && BibleService.playing) {
            BibleService.play(this, book, chapter, activeVerse, trans);
        }
    }

    private void startDownloadTb() {
        if (downloading || BibleData.hasFull(this, BibleData.TR_TB)) {
            Notice.ok(this, getString(R.string.bible_offline_ready));
            return;
        }
        downloading = true;
        downloadPct = 0;
        updateControls();
        new Thread(() -> {
            try {
                BibleData.downloadFull(BibleActivity.this, BibleData.TR_TB, (written, pct) -> {
                    if (pct != downloadPct) {
                        downloadPct = pct;
                        runOnUiThread(this::updateControls);
                    }
                });
                runOnUiThread(() -> {
                    downloading = false;
                    updateControls();
                    Notice.ok(BibleActivity.this, getString(R.string.bible_download_done));
                    loadChapter();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    downloading = false;
                    updateControls();
                    Notice.fail(BibleActivity.this, getString(R.string.bible_download_fail,
                            e.getMessage() != null ? e.getMessage() : "network"));
                });
            }
        }, "bible-dl").start();
    }

    private void cycleRepeat() {
        BibleService.repeatMode = (BibleService.repeatMode + 1) % 3;
        updateControls();
    }

    private void toggleAudio() {
        if (!AiVoice.hasAndroidTts(this)) {
            Notice.show(this, Notice.INFO, getString(R.string.devotion_no_tts_title),
                    getString(R.string.devotion_no_tts_msg));
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=com.google.android.tts")));
            } catch (Exception ignored) { }
            return;
        }
        if (BibleService.active && BibleService.book == book && BibleService.chapter == chapter) {
            BibleService.send(this, BibleService.playing ? BibleService.ACTION_PAUSE : BibleService.ACTION_PLAY);
        } else {
            BibleService.play(this, book, chapter, activeVerse, trans);
        }
    }

    private void updateControls() {
        vTrans.setLabel(trans);
        boolean tbReady = BibleData.hasFull(this, BibleData.TR_TB);
        if (downloading) {
            vDownload.setLabel(getString(R.string.bible_downloading, downloadPct));
            vDownload.setOn(true);
        } else if (tbReady) {
            vDownload.setLabel(getString(R.string.bible_offline_ok));
            vDownload.setOn(false);
        } else {
            vDownload.setLabel(getString(R.string.bible_download_tb));
            vDownload.setOn(false);
        }
        vRepeat.setLabel(repeatLabel());
        boolean playingHere = BibleService.active && BibleService.playing
                && BibleService.book == book && BibleService.chapter == chapter;
        vPlay.setLabel(getString(playingHere ? R.string.devotion_pause : R.string.devotion_listen));
        vPlay.setOn(playingHere);
    }

    private String repeatLabel() {
        switch (BibleService.repeatMode) {
            case BibleService.MODE_REPEAT_VERSE: return getString(R.string.bible_rep_verse);
            case BibleService.MODE_REPEAT_CHAPTER: return getString(R.string.bible_rep_chapter);
            default: return getString(R.string.bible_rep_next);
        }
    }

    private void savePosition() {
        prefs.edit().putInt("bibleBook", book)
                .putInt("bibleChapter", chapter)
                .putInt("bibleVerse", activeVerse)
                .putString("bibleTrans", trans)
                .apply();
    }

    /** Subjudul singkat ubin home (mis. "YOH · 3:16"). */
    static String tileSummary(Context c, SharedPreferences p) {
        int b = BibleService.active ? BibleService.book : p.getInt("bibleBook", 43);
        int ch = BibleService.active ? BibleService.chapter : p.getInt("bibleChapter", 3);
        int vs = BibleService.active ? BibleService.verse : p.getInt("bibleVerse", 16);
        BibleData.Book bk = BibleData.get(b);
        if (bk == null) return "";
        return bk.abbr(Lang.en()).toUpperCase(Lang.locale()) + " · " + ch + ":" + vs;
    }

    private final class BookAdapter extends BaseAdapter {
        @Override public int getCount() { return filteredBooks.size(); }
        @Override public BibleData.Book getItem(int pos) { return filteredBooks.get(pos); }
        @Override public long getItemId(int pos) { return filteredBooks.get(pos).num; }

        @Override public View getView(int pos, View convert, ViewGroup parent) {
            LinearLayout row = convert instanceof LinearLayout ? (LinearLayout) convert : new LinearLayout(BibleActivity.this);
            TextView tvTitle, tvCount;
            if (convert == null) {
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(px(10), px(10), px(10), px(10));
                tvTitle = new TextView(BibleActivity.this);
                tvTitle.setTypeface(fMed);
                tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(14));
                tvTitle.setSingleLine(true);
                tvTitle.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(tvTitle, new LinearLayout.LayoutParams(0, WRAP, 1f));

                tvCount = new TextView(BibleActivity.this);
                tvCount.setTypeface(fMono);
                tvCount.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(11));
                row.addView(tvCount, new LinearLayout.LayoutParams(WRAP, WRAP));
            } else {
                tvTitle = (TextView) row.getChildAt(0);
                tvCount = (TextView) row.getChildAt(1);
            }
            BibleData.Book bk = getItem(pos);
            boolean sel = bk.num == book;
            row.setBackgroundColor(sel ? (HomeActivity.AMBER & 0x33FFFFFF) : 0);
            tvTitle.setText(bk.num + ". " + bk.name(Lang.en()));
            tvTitle.setTextColor(sel ? HomeActivity.AMBER : HomeActivity.TEXT);
            tvCount.setText(bk.chapters + "p");
            tvCount.setTextColor(HomeActivity.DIM);
            return row;
        }
    }

    private final class VerseAdapter extends BaseAdapter {
        @Override public int getCount() { return verses.size(); }
        @Override public BibleData.Verse getItem(int pos) { return verses.get(pos); }
        @Override public long getItemId(int pos) { return verses.get(pos).num; }

        @Override public View getView(int pos, View convert, ViewGroup parent) {
            LinearLayout row = convert instanceof LinearLayout ? (LinearLayout) convert : new LinearLayout(BibleActivity.this);
            TextView tvNum, tvBody;
            if (convert == null) {
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(px(12), px(10), px(12), px(10));
                tvNum = new TextView(BibleActivity.this);
                tvNum.setTypeface(fMono);
                tvNum.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(13));
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(px(42), WRAP);
                nlp.topMargin = px(4);
                row.addView(tvNum, nlp);

                tvBody = new TextView(BibleActivity.this);
                tvBody.setTypeface(fSerif);
                tvBody.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(20));
                tvBody.setLineSpacing(0, 1.32f);
                row.addView(tvBody, new LinearLayout.LayoutParams(0, WRAP, 1f));
            } else {
                tvNum = (TextView) row.getChildAt(0);
                tvBody = (TextView) row.getChildAt(1);
            }
            BibleData.Verse v = getItem(pos);
            boolean cur = v.num == activeVerse;
            row.setBackgroundColor(cur ? (HomeActivity.AMBER & 0x26FFFFFF) : 0);
            tvNum.setText(String.valueOf(v.num));
            tvNum.setTextColor(cur ? HomeActivity.AMBER : HomeActivity.DIM);
            tvBody.setText(v.text);
            tvBody.setTextColor(HomeActivity.TEXT);
            return row;
        }
    }

    private GradientDrawable cardBg() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(HomeActivity.PANEL);
        d.setCornerRadius(Theme.corner(dp));
        d.setStroke(px(1), HomeActivity.LINE);
        return d;
    }

    private Key key(String text, boolean active, Runnable action) {
        return new Key(this, fMonoBold, text, active, action);
    }

    private int px(float v) { return Math.round(v * dp); }
    private float sp(float v) { return v * sp; }
}
