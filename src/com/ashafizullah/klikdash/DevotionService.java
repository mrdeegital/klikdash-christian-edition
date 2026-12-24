package com.ashafizullah.klikdash;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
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
 * Pemutar suara Saat Teduh Pagi & Petang memakai mesin TTS Android bawaan/Play Store, lengkap dengan
 * fokus audio dan {@link MediaSession} untuk tombol setir headunit serta tampilan notch home.
 */
public final class DevotionService extends Service {
    static final String CHANNEL = "devotion_audio";
    private static final int NOTIFICATION_ID = 6;

    static final String ACTION_PLAY = "com.ashafizullah.klikdash.DEVOTION_PLAY";
    static final String ACTION_PAUSE = "com.ashafizullah.klikdash.DEVOTION_PAUSE";
    static final String ACTION_TOGGLE = "com.ashafizullah.klikdash.DEVOTION_TOGGLE";
    static final String ACTION_NEXT = "com.ashafizullah.klikdash.DEVOTION_NEXT";
    static final String ACTION_PREV = "com.ashafizullah.klikdash.DEVOTION_PREV";
    static final String ACTION_STOP = "com.ashafizullah.klikdash.DEVOTION_STOP";

    static volatile boolean active, playing;
    static volatile String period = DevotionData.PAGI;
    static volatile int index, count, rep, reps;
    static volatile String currentTitle = "";
    static final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();

    private final Handler main = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private boolean ttsReady, pendingSpeak;
    private MediaSession session;
    private Compat.Focus focus;
    private List<DevotionData.Item> items;
    private int utterGen;

    static void play(Context c, String period, int idx) {
        Intent i = new Intent(c, DevotionService.class)
                .setAction(ACTION_PLAY)
                .putExtra("period", period)
                .putExtra("index", idx);
        Compat.startForegroundService(c, i);
    }

    static void send(Context c, String action) {
        Compat.startForegroundService(c, new Intent(c, DevotionService.class).setAction(action));
    }

    static void stopIfPlaying(Context c) {
        if (active) c.stopService(new Intent(c, DevotionService.class));
    }

    @Override public void onCreate() {
        super.onCreate();
        Lang.load(this);
        session = new MediaSession(this, "KlikDashDevotion");
        session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { resumeSpeak(); }
            @Override public void onPause() { pauseSpeak(); }
            @Override public void onSkipToNext() { step(1); }
            @Override public void onSkipToPrevious() { step(-1); }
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
                Locale loc = Lang.en() ? Locale.US : new Locale("id", "ID");
                int res = tts.setLanguage(loc);
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.ENGLISH);
                }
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
                    if (!playing || !utteranceId.equals("dev_" + utterGen)) return;
                    if (rep + 1 < reps) {
                        rep++;
                        speakCurrent();
                    } else if (items != null && index + 1 < items.size()) {
                        index++;
                        rep = 0;
                        speakCurrent();
                    } else {
                        shutdown();
                    }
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

    @Override public int onStartCommand(Intent i, int flags, int startId) {
        Lang.load(this);
        Theme.load(this);
        String act = i != null ? i.getAction() : null;
        if (ACTION_STOP.equals(act)) {
            shutdown();
            return START_NOT_STICKY;
        }
        if (ACTION_PAUSE.equals(act)) {
            pauseSpeak();
            return START_NOT_STICKY;
        }
        if (ACTION_TOGGLE.equals(act)) {
            if (playing) pauseSpeak(); else resumeSpeak();
            return START_NOT_STICKY;
        }
        if (ACTION_NEXT.equals(act)) {
            step(1);
            return START_NOT_STICKY;
        }
        if (ACTION_PREV.equals(act)) {
            step(-1);
            return START_NOT_STICKY;
        }

        String p = i != null ? i.getStringExtra("period") : null;
        if (p == null) p = period;
        period = DevotionData.PETANG.equals(p) ? DevotionData.PETANG : DevotionData.PAGI;
        items = DevotionData.load(this, period);
        if (items.isEmpty()) {
            shutdown();
            return START_NOT_STICKY;
        }
        count = items.size();
        int idx = i != null ? i.getIntExtra("index", index) : index;
        index = Math.max(0, Math.min(idx, count - 1));
        if (i != null && i.hasExtra("index")) rep = 0;
        BibleService.stopIfPlaying(this);
        active = true;
        resumeSpeak();
        return START_NOT_STICKY;
    }

    private void resumeSpeak() {
        if (items == null || items.isEmpty()) items = DevotionData.load(this, period);
        if (items.isEmpty()) { shutdown(); return; }
        count = items.size();
        index = Math.max(0, Math.min(index, count - 1));
        active = true;
        playing = true;
        focus.request();
        if (ttsReady) {
            speakCurrent();
        } else {
            pendingSpeak = true;
            updateNotification();
            updateUi();
        }
    }

    private void pauseSpeak() {
        playing = false;
        pendingSpeak = false;
        utterGen++;
        if (tts != null) tts.stop();
        updateNotification();
        updateUi();
    }

    private void step(int delta) {
        if (items == null || items.isEmpty()) return;
        int next = index + delta;
        if (next < 0) next = 0;
        if (next >= items.size()) next = items.size() - 1;
        index = next;
        rep = 0;
        if (playing) speakCurrent(); else updateUi();
    }

    private void speakCurrent() {
        if (items == null || index < 0 || index >= items.size()) return;
        DevotionData.Item item = items.get(index);
        boolean en = Lang.en();
        reps = item.repeat;
        currentTitle = item.title(en);
        updateNotification();
        updateSession();
        updateUi();
        if (tts == null || !ttsReady) { pendingSpeak = true; return; }
        String spoken = (rep == 0 ? item.title(en) + ". " : "") + item.text(en);
        utterGen++;
        tts.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, "dev_" + utterGen);
    }

    private void updateSession() {
        if (session == null) return;
        int state = playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED;
        session.setPlaybackState(new PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                        | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                        | PlaybackState.ACTION_STOP)
                .setState(state, index, 1f)
                .build());
        session.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, currentTitle)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, Lang.wrap(this).getString(R.string.app_devotion))
                .build());
    }

    private void updateNotification() {
        Context w = Lang.wrap(this);
        String pName = DevotionData.PETANG.equals(period)
                ? w.getString(R.string.devotion_evening) : w.getString(R.string.devotion_morning);
        String title = pName + " · " + currentTitle;
        String sub = (index + 1) + "/" + Math.max(1, count) + (reps > 1 ? " · " + (rep + 1) + "/" + reps + "×" : "");

        Intent open = new Intent(this, DevotionActivity.class).putExtra(DevotionActivity.EXTRA_PERIOD, period);
        PendingIntent pi = PendingIntent.getActivity(this, 61, open, flags());
        PendingIntent togglePi = PendingIntent.getService(this, 62,
                new Intent(this, DevotionService.class).setAction(ACTION_TOGGLE), flags());
        PendingIntent nextPi = PendingIntent.getService(this, 63,
                new Intent(this, DevotionService.class).setAction(ACTION_NEXT), flags());
        PendingIntent stopPi = PendingIntent.getService(this, 64,
                new Intent(this, DevotionService.class).setAction(ACTION_STOP), flags());

        Notification n = Compat.notification(this, CHANNEL, w.getString(R.string.channel_devotion))
                .setSmallIcon(R.drawable.ic_devotion)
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
