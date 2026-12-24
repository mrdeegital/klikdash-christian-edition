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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;
import java.util.List;

/**
 * Layar Saat Teduh Pagi & Petang: renungan Alkitab, doa perjalanan, pengakuan iman, penghitung ketuk
 * untuk doa berulang, dan pembacaan audio TTS yang terhubung dengan notch home ({@link DevotionService}).
 */
public final class DevotionActivity extends Activity {
    static final String EXTRA_PERIOD = "period";
    static final String PAGI = DevotionData.PAGI;
    static final String PETANG = DevotionData.PETANG;

    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private int themeBuilt;
    private float dp, sp;
    private SharedPreferences prefs;
    private Typeface fBold, fMed, fMono, fMonoBold, fSerif;

    private String period;
    private List<DevotionData.Item> list;
    private int index;
    private int[] reps;

    private Key vTabPagi, vTabPetang, vAudio, vTapBtn;
    private TextView vCount, vTitle, vRef, vText, vAmen, vCounter;
    private LinearLayout railLayout;
    private ScrollView textScroll;
    private TextView[] listRows;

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

        Intent in = getIntent();
        String p = in != null ? in.getStringExtra(EXTRA_PERIOD) : null;
        if (!PAGI.equals(p) && !PETANG.equals(p)) {
            int min = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60 + Calendar.getInstance().get(Calendar.MINUTE);
            p = PrayerHours.isEvening(min) ? PETANG : PAGI;
        }
        period = p;
        loadPeriod(period, true);
    }

    @Override protected void onResume() {
        super.onResume();
        if (Theme.stale(this, themeBuilt)) { recreate(); return; }
        DevotionService.listeners.add(serviceSync);
        onServiceUpdate();
    }

    @Override protected void onPause() {
        DevotionService.listeners.remove(serviceSync);
        super.onPause();
    }

    private void onServiceUpdate() {
        if (DevotionService.active && period.equals(DevotionService.period)) {
            if (DevotionService.index >= 0 && DevotionService.index < list.size() && DevotionService.index != index) {
                index = DevotionService.index;
                renderCard();
            }
            if (DevotionService.playing && DevotionService.rep > reps[index]) {
                reps[index] = Math.min(DevotionService.rep, list.get(index).repeat);
                saveProgress();
                renderCounter();
            }
        }
        updateAudioButton();
    }

    private void loadPeriod(String newPeriod, boolean buildUi) {
        period = newPeriod;
        list = DevotionData.load(this, period);
        reps = new int[list.size()];
        loadProgress();
        if (DevotionService.active && period.equals(DevotionService.period)
                && DevotionService.index >= 0 && DevotionService.index < list.size()) {
            index = DevotionService.index;
        } else {
            index = 0;
            for (int i = 0; i < list.size(); i++) {
                if (reps[i] < list.get(i).repeat) { index = i; break; }
            }
        }
        if (buildUi) buildLayout();
        populateRail();
        renderCard();
        updateHeaderTabs();
    }

    private void buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        Theme.fill(root);
        root.setPadding(px(18), px(12), px(18), px(14));

        // Header
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        Key back = key(getString(R.string.common_back), false, this::finish);
        head.addView(back, new LinearLayout.LayoutParams(WRAP, px(44)));

        TextView appTitle = new TextView(this);
        appTitle.setTypeface(fBold);
        appTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(18));
        appTitle.setTextColor(HomeActivity.TEXT);
        appTitle.setLetterSpacing(0.08f);
        appTitle.setText(R.string.app_devotion);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(WRAP, WRAP);
        tp.leftMargin = px(14);
        head.addView(appTitle, tp);

        vTabPagi = key(getString(R.string.devotion_morning), PAGI.equals(period), () -> switchPeriod(PAGI));
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(WRAP, px(42));
        p1.leftMargin = px(18);
        head.addView(vTabPagi, p1);

        vTabPetang = key(getString(R.string.devotion_evening), PETANG.equals(period), () -> switchPeriod(PETANG));
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(WRAP, px(42));
        p2.leftMargin = px(8);
        head.addView(vTabPetang, p2);

        View spacer = new View(this);
        head.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        vCount = new TextView(this);
        vCount.setTypeface(fMono);
        vCount.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(12));
        vCount.setTextColor(HomeActivity.AMBER);
        vCount.setLetterSpacing(0.12f);
        head.addView(vCount, new LinearLayout.LayoutParams(WRAP, WRAP));

        vAudio = key(getString(R.string.devotion_listen), false, this::toggleAudio);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(WRAP, px(42));
        ap.leftMargin = px(14);
        head.addView(vAudio, ap);

        root.addView(head, new LinearLayout.LayoutParams(MATCH, WRAP));

        boolean wide = getResources().getConfiguration().screenWidthDp >= 720;
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        bp.topMargin = px(12);
        bp.bottomMargin = px(12);
        root.addView(body, bp);

        // Daftar bacaan (kiri pada layar lebar, strip horizontal pada potret/sempit)
        railLayout = new LinearLayout(this);
        railLayout.setOrientation(wide ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        if (wide) {
            ScrollView railScroll = new ScrollView(this);
            railScroll.addView(railLayout);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(px(270), MATCH);
            rp.rightMargin = px(14);
            body.addView(railScroll, rp);
        } else {
            android.widget.HorizontalScrollView hRail = new android.widget.HorizontalScrollView(this);
            hRail.setHorizontalScrollBarEnabled(false);
            hRail.addView(railLayout);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(MATCH, WRAP);
            rp.bottomMargin = px(10);
            body.addView(hRail, rp);
        }

        // Panel bacaan utama
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HomeActivity.PANEL);
        bg.setCornerRadius(Theme.corner(dp));
        bg.setStroke(px(1), HomeActivity.LINE);
        card.setBackground(bg);
        card.setPadding(px(26), px(22), px(26), px(22));
        body.addView(card, new LinearLayout.LayoutParams(wide ? 0 : MATCH, MATCH, 1f));

        vTitle = new TextView(this);
        vTitle.setTypeface(fBold);
        vTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(22));
        vTitle.setTextColor(HomeActivity.AMBER);
        card.addView(vTitle, new LinearLayout.LayoutParams(MATCH, WRAP));

        vRef = new TextView(this);
        vRef.setTypeface(fMono);
        vRef.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(12));
        vRef.setTextColor(HomeActivity.DIM);
        vRef.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams rfp = new LinearLayout.LayoutParams(MATCH, WRAP);
        rfp.topMargin = px(4);
        card.addView(vRef, rfp);

        textScroll = new ScrollView(this);
        LinearLayout.LayoutParams tsp = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        tsp.topMargin = px(16);
        tsp.bottomMargin = px(14);
        card.addView(textScroll, tsp);

        vText = new TextView(this);
        vText.setTypeface(fSerif);
        vText.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(22));
        vText.setTextColor(HomeActivity.TEXT);
        vText.setLineSpacing(0, 1.38f);
        textScroll.addView(vText, new ScrollView.LayoutParams(MATCH, WRAP));

        vAmen = new TextView(this);
        vAmen.setTypeface(fMed);
        vAmen.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(15));
        vAmen.setTextColor(HomeActivity.SOFT);
        card.addView(vAmen, new LinearLayout.LayoutParams(MATCH, WRAP));

        // Bar interaksi bawah
        LinearLayout foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.CENTER_VERTICAL);

        Key prev = key(getString(R.string.devotion_prev_btn), false, () -> select(index - 1));
        foot.addView(prev, new LinearLayout.LayoutParams(WRAP, px(48)));

        Key reset = key(getString(R.string.devotion_reset_btn), false, this::resetDay);
        LinearLayout.LayoutParams rtp = new LinearLayout.LayoutParams(WRAP, px(48));
        rtp.leftMargin = px(10);
        foot.addView(reset, rtp);

        vCounter = new TextView(this);
        vCounter.setTypeface(fMono);
        vCounter.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(13));
        vCounter.setTextColor(HomeActivity.DIM);
        vCounter.setGravity(Gravity.CENTER);
        foot.addView(vCounter, new LinearLayout.LayoutParams(0, WRAP, 1f));

        vTapBtn = key(getString(R.string.devotion_amen_btn), true, this::tapItem);
        LinearLayout.LayoutParams tbp = new LinearLayout.LayoutParams(px(220), px(52));
        tbp.rightMargin = px(10);
        foot.addView(vTapBtn, tbp);

        Key next = key(getString(R.string.devotion_next_btn), false, () -> select(index + 1));
        foot.addView(next, new LinearLayout.LayoutParams(WRAP, px(48)));

        root.addView(foot, new LinearLayout.LayoutParams(MATCH, WRAP));
        setContentView(root);
    }

    private void populateRail() {
        railLayout.removeAllViews();
        listRows = new TextView[list.size()];
        boolean wide = railLayout.getOrientation() == LinearLayout.VERTICAL;
        boolean en = Lang.en();
        for (int i = 0; i < list.size(); i++) {
            final int pos = i;
            DevotionData.Item it = list.get(i);
            TextView tv = new TextView(this);
            tv.setTypeface(fMed);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp(14));
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setGravity(wide ? (Gravity.CENTER_VERTICAL | Gravity.START) : Gravity.CENTER);
            tv.setPadding(px(14), px(10), px(14), px(10));
            tv.setText((i + 1) + ". " + it.title(en));
            tv.setOnClickListener(v -> select(pos));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(wide ? MATCH : WRAP, px(46));
            if (wide) lp.bottomMargin = px(6); else lp.rightMargin = px(8);
            railLayout.addView(tv, lp);
            listRows[i] = tv;
        }
    }

    private void renderCard() {
        if (list.isEmpty()) return;
        DevotionData.Item it = list.get(index);
        boolean en = Lang.en();
        vTitle.setText(it.title(en));
        vRef.setText(it.ref(en).toUpperCase(Lang.locale()));
        vText.setText(it.text(en));
        vAmen.setText(it.amen(en));
        textScroll.scrollTo(0, 0);
        updateRailStates();
        renderCounter();
    }

    private void updateRailStates() {
        if (listRows == null) return;
        boolean en = Lang.en();
        for (int i = 0; i < listRows.length; i++) {
            boolean done = reps[i] >= list.get(i).repeat;
            boolean cur = i == index;
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(cur ? HomeActivity.AMBER : HomeActivity.PANEL);
            bg.setCornerRadius(Theme.corner(dp));
            if (!cur) bg.setStroke(px(1), HomeActivity.LINE);
            listRows[i].setBackground(bg);
            listRows[i].setTextColor(cur ? HomeActivity.INK : done ? HomeActivity.DIM : HomeActivity.TEXT);
            listRows[i].setText((done ? "✓ " : (i + 1) + ". ") + list.get(i).title(en));
        }
    }

    private void renderCounter() {
        int doneItems = 0;
        for (int i = 0; i < list.size(); i++) if (reps[i] >= list.get(i).repeat) doneItems++;
        vCount.setText(doneItems + " / " + list.size());

        DevotionData.Item cur = list.get(index);
        int curRep = reps[index];
        boolean done = curRep >= cur.repeat;
        if (cur.repeat > 1) {
            vCounter.setText(curRep + " / " + cur.repeat + "×");
            vTapBtn.setLabel(done ? getString(R.string.devotion_done_next)
                    : getString(R.string.devotion_tap_count, curRep + 1, cur.repeat));
        } else {
            vCounter.setText((index + 1) + " / " + list.size());
            vTapBtn.setLabel(done ? getString(R.string.devotion_done_next)
                    : getString(R.string.devotion_amen_btn));
        }
        vTapBtn.setOn(!done);
        updateRailStates();
    }

    private void updateHeaderTabs() {
        vTabPagi.setOn(PAGI.equals(period));
        vTabPetang.setOn(PETANG.equals(period));
    }

    private void updateAudioButton() {
        boolean same = DevotionService.active && period.equals(DevotionService.period) && DevotionService.playing;
        vAudio.setLabel(getString(same ? R.string.devotion_pause : R.string.devotion_listen));
        vAudio.setOn(same);
    }

    private void switchPeriod(String next) {
        if (next.equals(period)) return;
        loadPeriod(next, false);
        updateAudioButton();
    }

    private void select(int pos) {
        if (list.isEmpty()) return;
        index = Math.max(0, Math.min(pos, list.size() - 1));
        renderCard();
        if (DevotionService.active && period.equals(DevotionService.period)) {
            DevotionService.play(this, period, index);
        }
    }

    private void tapItem() {
        if (list.isEmpty()) return;
        DevotionData.Item cur = list.get(index);
        if (reps[index] < cur.repeat) {
            reps[index]++;
            saveProgress();
            renderCounter();
            if (reps[index] >= cur.repeat && index + 1 < list.size()) {
                select(index + 1);
            }
        } else if (index + 1 < list.size()) {
            select(index + 1);
        }
    }

    private void resetDay() {
        java.util.Arrays.fill(reps, 0);
        index = 0;
        saveProgress();
        renderCard();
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
        if (DevotionService.active && period.equals(DevotionService.period)) {
            DevotionService.send(this, DevotionService.playing ? DevotionService.ACTION_PAUSE : DevotionService.ACTION_PLAY);
        } else {
            DevotionService.play(this, period, index);
        }
    }

    private void loadProgress() {
        String key = dayKey();
        if (!key.equals(prefs.getString("devDay", ""))) return;
        String raw = prefs.getString("devProg_" + period, "");
        if (raw.isEmpty()) return;
        String[] parts = raw.split(",");
        for (int i = 0; i < Math.min(parts.length, reps.length); i++) {
            try {
                reps[i] = Math.max(0, Math.min(Integer.parseInt(parts[i]), list.get(i).repeat));
            } catch (NumberFormatException ignored) { }
        }
    }

    private void saveProgress() {
        StringBuilder sb = new StringBuilder();
        int done = 0;
        for (int i = 0; i < reps.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(reps[i]);
            if (reps[i] >= list.get(i).repeat) done++;
        }
        prefs.edit()
                .putString("devDay", dayKey())
                .putString("devProg_" + period, sb.toString())
                .putInt("devDone_" + period, done)
                .putInt("devTotal_" + period, list.size())
                .apply();
    }

    /** Ringkasan singkat untuk subjudul ubin home (mis. "PAGI · 3/7" atau "PETANG · SELESAI"). */
    static String tileSummary(Context c, SharedPreferences p) {
        int min = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60 + Calendar.getInstance().get(Calendar.MINUTE);
        String per = PrayerHours.isEvening(min) ? PETANG : PAGI;
        String perLabel = c.getString(PETANG.equals(per) ? R.string.home_tile_evening : R.string.home_tile_morning);
        if (!dayKey().equals(p.getString("devDay", ""))) return perLabel;
        int done = p.getInt("devDone_" + per, 0);
        int total = p.getInt("devTotal_" + per, 0);
        if (total <= 0) return perLabel;
        return done >= total
                ? perLabel + " · " + c.getString(R.string.devotion_done_short)
                : perLabel + " · " + done + "/" + total;
    }

    private static String dayKey() {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.YEAR) + "-" + c.get(Calendar.DAY_OF_YEAR);
    }

    private Key key(String text, boolean active, Runnable action) {
        return new Key(this, fMonoBold, text, active, action);
    }

    private int px(float v) { return Math.round(v * dp); }
    private float sp(float v) { return v * sp; }
}
