package com.ashafizullah.klikdash;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Layanan pemutar audio Alkitab ayat demi ayat menggunakan TTS Android, terhubung ke fokus audio,
 * tombol media setir, notifikasi foreground, serta notch dan screensaver home.
 */
public final class BibleService extends Service {
    static final String CHANNEL = "bible";
    private static final int NOTIFICATION_ID = 1;

    static final int MODE_STOP = 0, MODE_REPEAT_VERSE = 1, MODE_REPEAT_CHAPTER = 2;

    static final String ACTION_PLAY = "com.ashafizullah.klikdash.BIBLE_PLAY";
    static final String ACTION_PAUSE = "com.ashafizullah.klikdash.BIBLE_PAUSE";
    static final String ACTION_TOGGLE = "com.ashafizullah.klikdash.BIBLE_TOGGLE";
    static final String ACTION_NEXT = "com.ashafizullah.klikdash.BIBLE_NEXT";
    static final String ACTION_PREV = "com.ashafizullah.klikdash.BIBLE_PREV";
    static final String ACTION_STOP = "com.ashafizullah.klikdash.BIBLE_STOP";

    static volatile boolean active, playing;
    static volatile int book = 43, chapter = 3, verse = 16, verseCount = 36;
    static volatile String trans = BibleData.TR_TB;
    static volatile int repeatMode = MODE_STOP;
    static final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();

    private final Handler main = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private String ttsLangTag = "";
    private boolean ttsReady, pendingSpeak;
    private MediaSession session;
    private Compat.Focus focus;
    private List<BibleData.Verse> verses;
    private int utterGen;
    private int loadGen;

    static void play(Context c, int b, int ch, int vs, String tr) {
        Intent i = new Intent(c, BibleService.class)
                .setAction(ACTION_PLAY)
                .putExtra("book", b)
                .putExtra("chapter", ch)
                .putExtra("verse", vs)
                .putExtra("trans", tr);
        Compat.startForegroundService(c, i);
    }

    static void send(Context c, String action) {
        Compat.startForegroundService(c, new Intent(c, BibleService.class).setAction(action));
    }

    static void stopIfPlaying(Context c) {
        if (active) c.stopService(new Intent(c, BibleService.class));
    }

    @Override public void onCreate() {
        super.onCreate();
        Lang.load(this);
        session = new MediaSession(this, "KlikDashBible");
        session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { resumeSpeak(); }
            @Override public void onPause() { pauseSpeak(); }
            @Override public void onSkipToNext() { stepVerse(1); }
            @Override public void onSkipToPrevious() { stepVerse(-1); }
            @Override public void onStop() { shutdown(); }
        });
        session.setActive(true);
        focus = new Compat.Focus(this, AudioManager.AUDIOFOCUS_GAIN,
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                change -> {
                    if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        pauseSpeak();
                    }
                });
        initTts();
    }

    private void initTts() {
        String engine = AiVoice.androidEngine(this);
        TextToSpeech.OnInitListener cb = status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                applyTtsLanguage();
                tts.setSpeechRate(0.95f);
                ttsReady = true;
                if (pendingSpeak) {
                    pendingSpeak = false;
                    speakCurrent();
                }
            } else {
                ttsReady = false;
                playing = false;
                updateUi();
            }
        };
        tts = engine != null ? new TextToSpeech(this, cb, engine) : new TextToSpeech(this, cb);
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String utteranceId) { }

            @Override public void onDone(String utteranceId) {
                main.post(() -> {
                    if (!playing || !utteranceId.equals("bib_" + utterGen)) return;
                    onVerseFinished();
                });
            }

            @Override public void onError(String utteranceId) {
                main.post(() -> {
                    playing = false;
                    updateUi();
                });
            }
        });
    }

    private void applyTtsLanguage() {
        if (tts == null) return;
        String want = BibleData.TR_WEB.equals(trans) ? "en" : "id";
        if (want.equals(ttsLangTag)) return;
        ttsLangTag = want;
        Locale loc = "en".equals(want) ? Locale.US : new Locale("id", "ID");
        int res = tts.setLanguage(loc);
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.ENGLISH);
        }
    }

    @Override public int onStartCommand(Intent i, int flags, int startId) {
        Lang.load(this);
        Theme.load(this);
        String act = i != null ? i.getAction() : null;
        if (ACTION_STOP.equals(act)) { shutdown(); return START_NOT_STICKY; }
        if (ACTION_PAUSE.equals(act)) { pauseSpeak(); return START_NOT_STICKY; }
        if (ACTION_TOGGLE.equals(act)) {
            if (playing) pauseSpeak(); else resumeSpeak();
            return START_NOT_STICKY;
        }
        if (ACTION_NEXT.equals(act)) { stepVerse(1); return START_NOT_STICKY; }
        if (ACTION_PREV.equals(act)) { stepVerse(-1); return START_NOT_STICKY; }

        if (i != null && i.hasExtra("book")) {
            int nb = i.getIntExtra("book", book);
            int nc = i.getIntExtra("chapter", chapter);
            int nv = i.getIntExtra("verse", verse);
            String nt = i.getStringExtra("trans");
            if (nt != null) trans = BibleData.TR_WEB.equals(nt) ? BibleData.TR_WEB : BibleData.TR_TB;
            boolean reload = nb != book || nc != chapter || verses == null || verses.isEmpty();
            book = Math.max(1, Math.min(nb, BibleData.BOOK_COUNT));
            chapter = Math.max(1, Math.min(nc, BibleData.chaptersOf(book)));
            verse = Math.max(1, nv);
            if (reload) verses = null;
        }
        DevotionService.stopIfPlaying(this);
        active = true;
        resumeSpeak();
        return START_NOT_STICKY;
    }

    private void resumeSpeak() {
        active = true;
        playing = true;
        focus.request();
        if (verses == null || verses.isEmpty()) {
            loadAndPlay(book, chapter, verse);
        } else if (ttsReady) {
            speakCurrent();
        } else {
            pendingSpeak = true;
            updateNotification();
            updateUi();
        }
    }

    private void loadAndPlay(int b, int ch, int targetVerse) {
        final int gen = ++loadGen;
        final String tr = trans;
        updateNotification();
        updateUi();
        new Thread(() -> {
            List<BibleData.Verse> loaded = BibleData.chapter(BibleService.this, tr, b, ch);
            main.post(() -> {
                if (gen != loadGen || !active) return;
                if (loaded.isEmpty()) {
                    playing = false;
                    updateNotification();
                    updateUi();
                    return;
                }
                verses = loaded;
                verseCount = loaded.size();
                verse = Math.max(1, Math.min(targetVerse, verseCount));
                savePos();
                if (playing) {
                    if (ttsReady) speakCurrent(); else pendingSpeak = true;
                }
                updateNotification();
                updateUi();
            });
        }, "bible-load").start();
    }

    private void pauseSpeak() {
        playing = false;
        pendingSpeak = false;
        utterGen++;
        if (tts != null) tts.stop();
        updateNotification();
        updateUi();
    }

    private void stepVerse(int delta) {
        if (verses == null || verses.isEmpty()) {
            loadAndPlay(book, chapter, verse);
            return;
        }
        int next = verse + delta;
        if (next >= 1 && next <= verses.size()) {
            verse = next;
            savePos();
            if (playing) speakCurrent(); else { updateNotification(); updateUi(); }
            return;
        }
        // Pindah pasal berikutnya / sebelumnya
        if (delta > 0) {
            if (chapter < BibleData.chaptersOf(book)) {
                chapter++;
                verse = 1;
            } else if (book < BibleData.BOOK_COUNT) {
                book++;
                chapter = 1;
                verse = 1;
            } else {
                shutdown();
                return;
            }
        } else {
            if (chapter > 1) {
                chapter--;
                verse = 1;
            } else if (book > 1) {
                book--;
                chapter = BibleData.chaptersOf(book);
                verse = 1;
            } else {
                verse = 1;
            }
        }
        loadAndPlay(book, chapter, verse);
    }

    private void onVerseFinished() {
        if (repeatMode == MODE_REPEAT_VERSE) {
            speakCurrent();
            return;
        }
        if (verses != null && verse < verses.size()) {
            verse++;
            savePos();
            speakCurrent();
            return;
        }
        if (repeatMode == MODE_REPEAT_CHAPTER) {
            verse = 1;
            savePos();
            speakCurrent();
            return;
        }
        stepVerse(1);
    }

    private void speakCurrent() {
        if (verses == null || verses.isEmpty()) return;
        int idx = Math.max(0, Math.min(verse - 1, verses.size() - 1));
        verse = idx + 1;
        verseCount = verses.size();
        savePos();
        updateNotification();
        updateUi();
        if (tts == null || !ttsReady) { pendingSpeak = true; return; }
        applyTtsLanguage();
        utterGen++;
        String txt = verses.get(idx).text;
        tts.speak(txt, TextToSpeech.QUEUE_FLUSH, null, "bib_" + utterGen);
    }

    private void savePos() {
        SharedPreferences p = Prefs.of(this);
        p.edit().putInt("bibleBook", book)
                .putInt("bibleChapter", chapter)
                .putInt("bibleVerse", verse)
                .putString("bibleTrans", trans)
                .apply();
    }

    private void updateSession() {
        if (session == null) return;
        int state = playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED;
        session.setPlaybackState(new PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                        | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                        | PlaybackState.ACTION_STOP)
                .setState(state, verse, 1f)
                .build());
        BibleData.Book bk = BibleData.get(book);
        String name = bk != null ? bk.name(BibleData.TR_WEB.equals(trans)) : ("Kitab " + book);
        session.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, name + " " + chapter + ":" + verse)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, trans)
                .build());
    }

    private void updateNotification() {
        Context w = Lang.wrap(this);
        BibleData.Book bk = BibleData.get(book);
        String bookName = bk != null ? bk.name(Lang.en()) : ("Book " + book);
        String title = bookName + " " + chapter + ":" + verse;
        String sub = trans + " · " + verse + "/" + Math.max(1, verseCount);

        Intent open = new Intent(this, BibleActivity.class)
                .putExtra("book", book)
                .putExtra("chapter", chapter);
        PendingIntent pi = PendingIntent.getActivity(this, 11, open, flags());
        PendingIntent togglePi = PendingIntent.getService(this, 12,
                new Intent(this, BibleService.class).setAction(ACTION_TOGGLE), flags());
        PendingIntent nextPi = PendingIntent.getService(this, 13,
                new Intent(this, BibleService.class).setAction(ACTION_NEXT), flags());
        PendingIntent stopPi = PendingIntent.getService(this, 14,
                new Intent(this, BibleService.class).setAction(ACTION_STOP), flags());

        Notification n = Compat.notification(this, CHANNEL, w.getString(R.string.channel_bible))
                .setSmallIcon(R.drawable.ic_bible)
                .setContentTitle(title)
                .setContentText(sub)
                .setContentIntent(pi)
                .addAction(0, w.getString(playing ? R.string.devotion_pause : R.string.devotion_play), togglePi)
                .addAction(0, w.getString(R.string.devotion_next_btn), nextPi)
                .addAction(0, w.getString(R.string.devotion_stop), stopPi)
                .setOngoing(playing)
                .build();
        startForeground(NOTIFICATION_ID, n);
    }

    private void updateUi() {
        updateSession();
        main.post(() -> {
            for (Runnable r : listeners) r.run();
        });
    }

    private void shutdown() {
        playing = false;
        active = false;
        pendingSpeak = false;
        utterGen++;
        loadGen++;
        if (tts != null) tts.stop();
        if (focus != null) focus.abandon();
        stopForeground(true);
        stopSelf();
        updateUi();
    }

    @Override public void onDestroy() {
        active = false;
        playing = false;
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        if (session != null) { session.setActive(false); session.release(); session = null; }
        if (focus != null) focus.abandon();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private static int flags() {
        return PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
    }
}
