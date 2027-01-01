package com.saad.mahamyoutube;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;

import java.util.HashMap;
import java.util.Map;

// Foreground service for background playback (v2.4, like GreenTuber):
// when Saad leaves the app or turns the screen off, the video's audio
// keeps playing from here with a media notification (play/pause/stop),
// a media session (lock-screen / headset controls) and a wake lock.
// The activity hands over the audio stream URL + position on pause and
// takes the position back on resume, so playback continues seamlessly.
public class PlaybackService extends Service {
    public static final String ACTION_START = "com.saad.mahamyoutube.BG_START";
    public static final String ACTION_TOGGLE = "com.saad.mahamyoutube.BG_TOGGLE";
    public static final String ACTION_STOP = "com.saad.mahamyoutube.BG_STOP";

    // Live state the activity reads when it comes back.
    public static volatile boolean active = false;
    public static volatile String activeVideoId = null;
    public static volatile boolean playing = false;
    static PlaybackService instance;

    MediaPlayer mp;
    MediaSession session;
    PowerManager.WakeLock wakeLock;
    WifiManager.WifiLock wifiLock;
    // v3.1: smooth background: fallback audio URL + bounded retries
    // on error/stall instead of stopping or stuttering forever.
    String currentUrl;
    String fallbackUrl;
    String currentUa;
    int retryCount = 0;
    boolean buffering = false;
    Runnable stallWatchdog;
    String title = "";
    String videoId = "";
    float speed = 1f;
    boolean prepared = false;
    int pendingSeekMs = 0;
    String trackingPlayback;
    String trackingWatchtime;
    final Handler handler = new Handler(Looper.getMainLooper());
    Runnable trackingTick;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        NotificationManager nm = (NotificationManager)
                getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null && Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    "playback", "تشغيل في الخلفية",
                    NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("صوت الفيديو شغال في الخلفية");
            nm.createNotificationChannel(ch);
        }
        session = new MediaSession(this, "maham-youtube");
        session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { resume(); }
            @Override public void onPause() { pause(); }
            @Override public void onStop() { stopSelfClean(); }
            @Override public void onSeekTo(long pos) {
                if (mp != null && prepared) {
                    try { mp.seekTo((int) pos); } catch (Exception ignored) {}
                    updateState();
                }
            }
        });
        session.setActive(true);
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                    "maham-youtube:bg-playback");
            wakeLock.setReferenceCounted(false);
        } catch (Exception ignored) {}
        try {
            WifiManager wm = (WifiManager) getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                wifiLock = wm.createWifiLock(
                        WifiManager.WIFI_MODE_FULL_LOW_LATENCY,
                        "maham-youtube:bg-audio");
                wifiLock.setReferenceCounted(false);
            }
        } catch (Exception ignored) {}
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;
        String action = intent.getAction();
        if (ACTION_TOGGLE.equals(action)) {
            if (playing) pause(); else resume();
            return START_STICKY;
        }
        if (ACTION_STOP.equals(action)) {
            stopSelfClean();
            return START_NOT_STICKY;
        }
        // ACTION_START
        String url = intent.getStringExtra("url");
        fallbackUrl = intent.getStringExtra("fallbackUrl");
        retryCount = 0;
        title = intent.getStringExtra("title");
        if (title == null) title = "";
        videoId = intent.getStringExtra("videoId");
        if (videoId == null) videoId = "";
        pendingSeekMs = intent.getIntExtra("positionMs", 0);
        speed = intent.getFloatExtra("speed", 1f);
        String ua = intent.getStringExtra("ua");
        trackingPlayback = intent.getStringExtra("trackingPlayback");
        trackingWatchtime = intent.getStringExtra("trackingWatchtime");
        if (url == null || url.isEmpty()) { stopSelfClean(); return START_NOT_STICKY; }
        startForegroundWith(buildNotification(true));
        startPlayer(url, ua);
        return START_STICKY;
    }

    void startForegroundWith(Notification n) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(77, n,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            } else {
                startForeground(77, n);
            }
        } catch (Exception e) {
            try { startForeground(77, n); } catch (Exception ignored) {}
        }
    }

    void acquireLocks() {
        try {
            if (wakeLock != null && !wakeLock.isHeld()) {
                wakeLock.acquire(4L * 3600 * 1000);
            }
        } catch (Exception ignored) {}
        try {
            if (wifiLock != null && !wifiLock.isHeld()) wifiLock.acquire();
        } catch (Exception ignored) {}
    }
    void releaseLocks() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        } catch (Exception ignored) {}
        try {
            if (wifiLock != null && wifiLock.isHeld()) wifiLock.release();
        } catch (Exception ignored) {}
    }
    // v3.1: on error or a long buffering stall, restart the SAME
    // position on the fallback (or same) audio URL with backoff,
    // at most 3 times, instead of stopping dead in background.
    void retryPlayback(String why) {
        if (!active) return;
        if (retryCount >= 3) { stopSelfClean(); return; }
        retryCount++;
        int pos = currentPosition();
        if (pos > 0) pendingSeekMs = pos;
        final String next = (fallbackUrl != null
                && !fallbackUrl.equals(currentUrl)) ? fallbackUrl : currentUrl;
        if (next == null) { stopSelfClean(); return; }
        handler.postDelayed(() -> {
            if (active) startPlayer(next, currentUa);
        }, 800L * retryCount);
    }
    void startPlayer(final String url, final String ua) {
        currentUrl = url;
        currentUa = ua;
        buffering = false;
        acquireLocks();
        releasePlayer();
        prepared = false;
        active = true;
        activeVideoId = videoId;
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build());
            mp.setWakeMode(getApplicationContext(),
                    PowerManager.PARTIAL_WAKE_LOCK);
            Map<String, String> headers = new HashMap<>();
            if (ua != null && !ua.isEmpty()) headers.put("User-Agent", ua);
            headers.put("Referer", "https://www.youtube.com/");
            mp.setDataSource(this, android.net.Uri.parse(url), headers);
            final MediaPlayer created = mp;
            mp.setOnPreparedListener(player -> {
                if (!active || mp != created) return;
                prepared = true;
                try {
                    if (pendingSeekMs > 0) player.seekTo(pendingSeekMs);
                    if (speed != 1f) {
                        player.setPlaybackParams(
                                new PlaybackParams().setSpeed(speed));
                    }
                } catch (Exception ignored) {}
                player.start();
                playing = true;
                retryCount = 0;
                acquireLocks();
                updateState();
                refreshNotification();
                // Keep YouTube history counting in background mode.
                fireTracking(trackingPlayback, currentPosition() / 1000);
                scheduleTracking();
            });
            mp.setOnCompletionListener(player -> {
                playing = false;
                savePosition(0, true);
                updateState();
                stopSelfClean();
            });
            mp.setOnErrorListener((player, what, extra) -> {
                if (mp != created) return true;
                playing = false;
                updateState();
                retryPlayback("error " + what + "/" + extra);
                return true;
            });
            mp.setOnInfoListener((player, what, extra) -> {
                if (mp != created) return true;
                if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) {
                    buffering = true;
                    if (stallWatchdog != null) {
                        handler.removeCallbacks(stallWatchdog);
                    }
                    stallWatchdog = () -> {
                        if (active && buffering) retryPlayback("stall");
                    };
                    handler.postDelayed(stallWatchdog, 15000);
                } else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END) {
                    buffering = false;
                    if (stallWatchdog != null) {
                        handler.removeCallbacks(stallWatchdog);
                    }
                }
                return true;
            });
            mp.prepareAsync();
        } catch (Exception e) {
            stopSelfClean();
        }
    }

    void scheduleTracking() {
        if (trackingTick != null) handler.removeCallbacks(trackingTick);
        trackingTick = () -> {
            if (active && playing) {
                fireTracking(trackingWatchtime, currentPosition() / 1000);
                savePosition(currentPosition(), false);
                handler.postDelayed(trackingTick, 30000);
            }
        };
        handler.postDelayed(trackingTick, 30000);
    }
    void fireTracking(final String baseUrl, final int positionSecs) {
        if (baseUrl == null || baseUrl.isEmpty()) return;
        new Thread(() -> {
            try {
                String u = baseUrl.replace("[VSS_CMT]",
                                String.valueOf(positionSecs))
                        .replace("[VSS_CONN]", "wifi");
                if (u.contains("/api/stats/watchtime")) {
                    u += "&st=" + Math.max(0, positionSecs - 30)
                            + "&et=" + positionSecs + "&cmt=" + positionSecs
                            + "&state=playing";
                }
                HttpURLConnection conn =
                        (HttpURLConnection) new URL(u).openConnection();
                conn.setConnectTimeout(5000); conn.setReadTimeout(5000);
                conn.setRequestProperty("User-Agent",
                        "Mozilla/5.0 (Linux; Android 13; Redmi 10C) "
                        + "AppleWebKit/537.36 (KHTML, like Gecko) "
                        + "Chrome/120.0.6099.43 Mobile Safari/537.36");
                String cookies = CookieManager.getInstance()
                        .getCookie("https://www.youtube.com");
                if (cookies != null && !cookies.isEmpty()) {
                    conn.setRequestProperty("Cookie", cookies);
                    String sapisid = null;
                    for (String part : cookies.split(";")) {
                        String kv = part.trim();
                        if (kv.startsWith("SAPISID=")) sapisid = kv.substring(8);
                        if (kv.startsWith("__Secure-3PAPISID=")
                                && sapisid == null) {
                            sapisid = kv.substring(17);
                        }
                    }
                    if (sapisid != null) {
                        long ts = System.currentTimeMillis() / 1000;
                        MessageDigest md = MessageDigest.getInstance("SHA-1");
                        byte[] hash = md.digest((ts + " " + sapisid
                                + " https://www.youtube.com")
                                .getBytes("UTF-8"));
                        StringBuilder sb = new StringBuilder();
                        for (byte b : hash) {
                            sb.append(String.format(Locale.US, "%02x", b));
                        }
                        conn.setRequestProperty("Authorization",
                                "SAPISIDHASH " + ts + "_" + sb);
                        conn.setRequestProperty("X-Origin",
                                "https://www.youtube.com");
                    }
                }
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception ignored) {}
        }).start();
    }
    void pause() {
        if (mp != null && prepared) {
            try { mp.pause(); } catch (Exception ignored) {}
            playing = false;
            savePosition(currentPosition(), false);
            releaseLocks();
            updateState();
            refreshNotification();
        }
    }

    void resume() {
        acquireLocks();
        if (mp != null && prepared) {
            try { mp.start(); } catch (Exception ignored) {}
            playing = true;
            updateState();
            refreshNotification();
        }
    }

    public static int currentPosition() {
        PlaybackService s = instance;
        if (s == null || s.mp == null || !s.prepared) {
            return s == null ? 0 : s.pendingSeekMs;
        }
        try { return s.mp.getCurrentPosition(); }
        catch (Exception e) { return s.pendingSeekMs; }
    }

    public static boolean isActiveFor(String vid) {
        return active && vid != null && vid.equals(activeVideoId);
    }

    void savePosition(int posMs, boolean finished) {
        try {
            if (videoId == null || videoId.isEmpty()) return;
            SharedPreferences prefs =
                    getSharedPreferences("done", Context.MODE_PRIVATE);
            // apply(): async disk write, no main-thread stall every
            // 30s in background. Exact position on return comes
            // from the live service position, not this save.
            if (finished || posMs < 5000) {
                prefs.edit().remove("pos_" + videoId).apply();
            } else {
                prefs.edit().putInt("pos_" + videoId, posMs).apply();
            }
        } catch (Exception ignored) {}
    }

    void updateState() {
        if (session == null) return;
        try {
            long pos = currentPosition();
            long dur = 0;
            if (mp != null && prepared) {
                try { dur = mp.getDuration(); } catch (Exception ignored) {}
            }
            session.setMetadata(new MediaMetadata.Builder()
                    .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                    .putString(MediaMetadata.METADATA_KEY_ARTIST, "مهام يوتيوب")
                    .putLong(MediaMetadata.METADATA_KEY_DURATION, dur)
                    .build());
            session.setPlaybackState(new PlaybackState.Builder()
                    .setActions(PlaybackState.ACTION_PLAY
                            | PlaybackState.ACTION_PAUSE
                            | PlaybackState.ACTION_STOP
                            | PlaybackState.ACTION_SEEK_TO)
                    .setState(playing ? PlaybackState.STATE_PLAYING
                                    : PlaybackState.STATE_PAUSED,
                            pos, playing ? speed : 0f)
                    .build());
        } catch (Exception ignored) {}
    }

    Notification buildNotification(boolean isPlaying) {
        Intent open = new Intent(this, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(this, 1, open,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
        Intent toggle = new Intent(this, PlaybackService.class)
                .setAction(ACTION_TOGGLE);
        PendingIntent togglePi = PendingIntent.getService(this, 2, toggle,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
        Intent stop = new Intent(this, PlaybackService.class)
                .setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 3, stop,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "playback")
                : new Notification.Builder(this);
        b.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle(title.isEmpty() ? "مهام يوتيوب" : title)
                .setContentText("الصوت شغال في الخلفية")
                .setContentIntent(openPi)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .addAction(isPlaying
                                ? android.R.drawable.ic_media_pause
                                : android.R.drawable.ic_media_play,
                        isPlaying ? "إيقاف مؤقت" : "تشغيل", togglePi)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                        "إيقاف", stopPi);
        if (session != null) {
            b.setStyle(new Notification.MediaStyle()
                    .setMediaSession(session.getSessionToken())
                    .setShowActionsInCompactView(0, 1));
        }
        return b.build();
    }

    void refreshNotification() {
        NotificationManager nm = (NotificationManager)
                getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            try { nm.notify(77, buildNotification(playing)); }
            catch (Exception ignored) {}
        }
    }

    // v3.0: synchronous silence from the activity thread when he
    // returns to the app, so service audio never overlaps the
    // resumed in-app video while ACTION_STOP is in flight.
    public static void stopNow() {
        PlaybackService s = instance;
        if (s == null) { active = false; activeVideoId = null; playing = false; return; }
        s.handler.removeCallbacksAndMessages(null);
        s.active = false;
        active = false;
        activeVideoId = null;
        s.releasePlayer();
        s.releaseLocks();
        try { s.stopForeground(true); } catch (Exception ignored) {}
        try { s.stopSelf(); } catch (Exception ignored) {}
    }

    void releasePlayer() {
        if (mp != null) {
            // Clear listeners first: a late prepared/error callback
            // from a released player must never restart sound.
            try { mp.setOnPreparedListener(null); } catch (Exception ignored) {}
            try { mp.setOnCompletionListener(null); } catch (Exception ignored) {}
            try { mp.setOnErrorListener(null); } catch (Exception ignored) {}
            try { mp.setOnInfoListener(null); } catch (Exception ignored) {}
            try { mp.pause(); } catch (Exception ignored) {}
            try { mp.stop(); } catch (Exception ignored) {}
            try { mp.release(); } catch (Exception ignored) {}
            mp = null;
        }
        prepared = false;
        playing = false;
    }

    void stopSelfClean() {
        if (trackingTick != null) handler.removeCallbacks(trackingTick);
        if (mp != null && prepared) savePosition(currentPosition(), false);
        active = false;
        activeVideoId = null;
        releasePlayer();
        releaseLocks();
        try { stopForeground(true); } catch (Exception ignored) {}
        stopSelf();
    }

    @Override public void onDestroy() {
        if (mp != null && prepared) savePosition(currentPosition(), false);
        active = false;
        activeVideoId = null;
        releasePlayer();
        if (session != null) {
            try { session.setActive(false); session.release(); }
            catch (Exception ignored) {}
        }
        releaseLocks();
        instance = null;
        super.onDestroy();
    }
}
