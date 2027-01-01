package com.saad.mahamyoutube;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.media.PlaybackParams;
import android.util.Rational;
import android.view.MotionEvent;
import android.app.AlertDialog;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.Outline;
import android.view.ViewOutlineProvider;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.os.PowerManager;
import android.os.Build;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.HorizontalScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Switch;
import android.content.res.ColorStateList;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.widget.SeekBar;
import android.widget.VideoView;
import android.media.MediaPlayer;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.audiofx.Equalizer;
import java.nio.ByteBuffer;
import java.io.OutputStream;
import java.security.MessageDigest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    // v5.3 themes: palette is mutable, set by applyTheme() before UI.
    static int BG = Color.parseColor("#1A120B");
    static int CARD = Color.parseColor("#2B1D14");
    static int CARD_NEXT = Color.parseColor("#33200F");
    static int GOLD = Color.parseColor("#D4AF37");
    static int TEXT = Color.parseColor("#F5E6C4");
    static int MUTED = Color.parseColor("#CBB79A");
    static int BORDER = Color.parseColor("#8C6A3A");
    static int HERO1 = Color.parseColor("#6B4218");
    static int HERO2 = Color.parseColor("#3A2412");
    static int HERO3 = Color.parseColor("#1C1008");
    static int NAV_ACTIVE = Color.parseColor("#3D2812");
    static int CHIP_BG = Color.parseColor("#33200F");
    static final int ON_GOLD = Color.parseColor("#2A1A05");
    boolean lightTheme = false;

    // theme_mode: 0 = حسب التليفون, 1 = ليلي, 2 = نهاري
    void applyTheme() {
        int mode = prefs.getInt("theme_mode", 0);
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        lightTheme = mode == 2 || (mode == 0 && !night);
        if (lightTheme) {
            BG = Color.parseColor("#FFF6E5"); CARD = Color.parseColor("#FFFDF7");
            CARD_NEXT = Color.parseColor("#FBEBC8"); GOLD = Color.parseColor("#9A6B12");
            TEXT = Color.parseColor("#33200F"); MUTED = Color.parseColor("#7A5C3E");
            BORDER = Color.parseColor("#D9BE8C"); HERO1 = Color.parseColor("#F2D27C");
            HERO2 = Color.parseColor("#E8C476"); HERO3 = Color.parseColor("#D9A94E");
            NAV_ACTIVE = Color.parseColor("#FBEBC8"); CHIP_BG = Color.parseColor("#FFF1D6");
        } else {
            // v6.9 softer night: warm cocoa, gentler contrast/glare
            BG = Color.parseColor("#140D08"); CARD = Color.parseColor("#1E140D");
            CARD_NEXT = Color.parseColor("#261A10"); GOLD = Color.parseColor("#D9B45C");
            TEXT = Color.parseColor("#F1E3C8"); MUTED = Color.parseColor("#C4AB8A");
            BORDER = Color.parseColor("#8C6A3A"); HERO1 = Color.parseColor("#6B4A22");
            HERO2 = Color.parseColor("#33200F"); HERO3 = Color.parseColor("#180F08");
            NAV_ACTIVE = Color.parseColor("#33220F"); CHIP_BG = Color.parseColor("#2A1C11");
        }
        // v6.1 custom accent color
        int accent = prefs.getInt("accent_idx", 0);
        String[] darkAccents = {"#D9B45C", "#C98A4B", "#2DD4BF", "#C084FC", "#60A5FA", "#F87171"};
        String[] lightAccents = {"#9A6B12", "#8A4B12", "#0F766E", "#7C3AED", "#2563EB", "#DC2626"};
        if (accent >= 0 && accent < darkAccents.length)
            GOLD = Color.parseColor(lightTheme ? lightAccents[accent] : darkAccents[accent]);
    }

    static class Video {
        int position; String ytId; String title; int durationSecs; boolean doneDefault; boolean added;
    }
    static class Playlist {
        int id; String title; String ytId; List<Video> videos = new ArrayList<>();
    }

    static final String CHROME_UA = "Mozilla/5.0 (Linux; Android 13; Redmi 10C) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.6099.43 Mobile Safari/537.36";

    final List<Playlist> playlists = new ArrayList<>();
    SharedPreferences prefs;
    int screen = 0; // 0 home, 1 playlist, 2 player
    Playlist currentPlaylist;
    Video currentVideo;
    WebView webView;
    FrameLayout rootFrame;
    View customView;
    WebChromeClient.CustomViewCallback customCallback;
    int scrollYPlaylist = 0;
    ScrollView playlistScroll;
    int filter = 0; // 0 الكل, 1 لسه, 2 خلصت
    VideoView videoView;
    SeekBar seekBar;
    TextView timeLabel;
    Button playPauseBtn;
    boolean playerActive = false;
    boolean seekTracking = false;
    String trackingPlaybackUrl;
    String trackingWatchtimeUrl;
    List<String> streamCandidates = new ArrayList<>();
    int streamCandidateIdx = 0;
    String audioOnlyUrl;
    // v3.1: lightest audio for background (itag 139 ~48kbps first),
    // plus the HLS audio-rendition playlist URL. The first successful
    // extraction client (IOS_PRODUCER) often has NO adaptiveFormats,
    // so audioOnlyUrl stayed null and background playback fell back
    // to the full muxed VIDEO stream -> lag/stutter in background.
    String audioOnlyUrlLow;
    String hlsAudioUrl;
    Button qualityBtn;
    Button summaryBtn;
    EditText homeSearch;
    String pendingVoiceQuery = "";
    int homeFilter = 0; // 0 الكل 1 قيد التنفيذ 2 مكتملة 3 الأحدث
    // v7.0 collapsible sections / tabs state
    boolean homeFiltersOpen = false;
    boolean statsMonthlyOpen = false;
    int statsPeriod = 1; // v7.9: 0 يوم 1 أسبوع 2 شهر 3 سنة
    int continueFilter = 0; // v7.9: 0 الكل 1 لسه في الأول 2 قربت تخلص
    int playlistsFilter = 0; // v7.9: 0 الكل 1 المثبتة 2 قيد التنفيذ 3 مكتملة 4 الأخيرة
    int downloadsFilter = 0; // v8.2: 0 الكل 1 فيديو 2 صوت
    int watchLaterFilter = 0; // v8.2: 0 الكل 1 لسه 2 خلصت
    boolean watchLaterSelect = false;
    LinearLayout playerChipRows;
    String playlistsQuery = "";
    boolean statsAchOpen = false;
    int achFilter = 0; // v8.5: 0 الكل 1 مفتوحة 2 قيد التقدم 3 مقفلة
    int streakMonthOffset = 0; // v8.5 streak calendar month offset
    int streakSelectedDay = 0; // v8.5 selected dayNum, 0 = today
    // v8.6 search / bookmarks / sleep pages
    int searchPageFilter = 0; // 0 الكل 1 فيديوهات 2 قوائم 3 ملاحظات 4 لسه 5 خلصت
    String searchPageQuery = "";
    int bookmarksFilter = 0; // 0 الكل 1 لسه 2 خلصت
    int bookmarksSort = 0; // 0 الأحدث 1 حسب الوقت 2 حسب القائمة
    int sleepSelMins = 30;
    Runnable sleepFadeRunnable; Runnable sleepTick;
    boolean statsReportOpen = false;
    boolean playerToolsOpen = false;
    int playerTab = 0; // 0 summary, 1 bookmarks, 2 notes
    // v6.9 search filters: type/duration/state + persisted query
    int searchType = 0; // 0 الكل 1 فيديو 2 قائمة 3 ملاحظات
    int searchDur = 0; // 0 الكل 1 <5د 2 5-15د 3 15-30د 4 >30د
    int searchState = 0; // 0 الكل 1 لسه 2 خلصت
    String homeQuery = "";
    // v6.9 mini player (actual playback via PlaybackService)
    Playlist miniPlaylist;
    Video miniVideo;
    boolean miniActive = false;
    View miniBarView;
    TextView miniPlayBtn;
    ProgressBar miniProgress;
    TextView miniTimeLabel;
    Runnable miniTick;
    boolean splashShown = false;
    Button sleepBtn; Button downloadBtn; Button bookmarkBtn;
    Button videoDownloadBtn; Button autoPipBtn;
    String progressiveUrl; String pendingOfflinePath; boolean offlinePlaying = false;
    LinearLayout bookmarkList; ProgressBar downloadBar;
    Runnable sleepRunnable; long sleepEndAt=0;
    boolean wasPlayingBeforePause=false;
    List<Integer> availableQualities = new ArrayList<>();
    Map<Integer, String> qualityUrls = new LinkedHashMap<>();
    int currentQuality = 0;
    int resumePosMs = 0;
    // v2.5 resume verification: while a resume seek is pending and
    // not yet verified in actual playback position, position saves
    // must NOT overwrite the saved place with the near-zero position
    // the player reports before the HLS seek lands (root cause of
    // "starts from the beginning": the 1s progress tick deleted the
    // saved position before the seek applied).
    int pendingResumeMs = 0;
    String pendingResumeVideoId = "";
    // v2.6 exact resume: playback stays paused until the seek lands
    // within ~1s of the saved place, so buffering/keyframe jumps
    // cannot carry it ahead of where Saad stopped.
    boolean pendingResumeAutoplay = false;
    int pendingResumeAttempt = 0;
    // Exact seek state for audio-only mode (shared saved position).
    int audioSeekTargetMs = 0;
    boolean audioSeekAutoplay = false;
    int audioSeekAttempts = 0;
    String lastExtractError = "";
    MediaPlayer nativeMp;
    // YouTube-style player controls (v2.1)
    FrameLayout videoBox;
    LinearLayout playerCol;
    View playerTopBar;
    View playerContentScroll;
    boolean resumeFromSaved = false;
    long lastPosSavedAt = 0;
    // v3.7: only an explicit user seek to the start may clear a
    // saved place from the near-zero branch of saveCurrentPosition.
    boolean userSeekedToStart = false;
    LinearLayout controlsRow;
    TextView seekIndicator;
    TextView captionLabel;
    Button speedBtn;
    Button captionsBtn;
    Button loopBtn;
    float playbackSpeed = 1f;
    boolean loopOn = false;
    boolean captionsOn = false;
    boolean captionsLoading = false;
    List<long[]> captionTimes = new ArrayList<>();
    List<String> captionTexts = new ArrayList<>();
    boolean isFullscreen = false;
    boolean inPip = false;
    Button fsBtnRef;
    // v9.2: duplicated controls removed; quality/speed/brightness/
    // captions/share/volume live ONLY on the video (mockup).
    Button overlayQualityBtn; Button overlaySpeedBtn;
    // v9.3 side-controls player (style 3, Saad's pick): screen
    // lock state + side volume/brightness slider parts, synced
    // with the swipe gestures so rails never lie.
    boolean controlsLocked = false;
    View sideVolTrack; View sideBrightTrack;
    View sideVolFill; View sideBrightFill;
    View sideVolKnob; View sideBrightKnob;
    View unlockChip;
    List<View> lockHideViews = new ArrayList<>();
    TextView overlayTitleLabel; TextView overlayChannelLabel;
    long manualFsExitAt = 0;
    View controlsOverlay;
    boolean controlsVisible = true;
    Runnable hideControlsRunnable;
    ViewGroup.LayoutParams videoBoxOrigLp;
    ViewGroup.LayoutParams controlsOrigLp;
    long lastTapAt = 0;
    Runnable pendingSingleTap;
    boolean noMusicOn = false;
    Button noMusicBtn;
    // v2.4: channel, background playback, audio-only
    String channelName = "";
    String channelId = "";
    String channelAvatarUrl = "";
    String channelUrl = "";
    TextView channelNameLabel;
    ImageView channelAvatarView;
    TextView channelAvatarInitial;
    boolean bgPlayOn = true;
    Button bgPlayBtn;
    boolean bgHandoff = false;
    boolean suppressBgOnce = false;
    boolean audioOnlyOn = false;
    boolean focusOn = false;
    Button focusBtn;
    // v8.7: surround/wider audio, focus exit chip, gesture state,
    // animated audio-only bars
    boolean surroundOn = false;
    Button surroundBtn;
    android.media.audiofx.Virtualizer surroundFx;
    Equalizer surroundEq;
    View focusExitView;
    ViewGroup.LayoutParams focusOrigLp;
    // v8.8: driving mode (big buttons, audio-focused), audio
    // summary (device TTS), focus-mode polish (vignette + title)
    boolean drivingOn = false;
    boolean drivingWasAudioOnly = false;
    Button drivingBtn;
    View drivingOverlay;
    Button drivingPlayBtn;
    Button drivingSummaryBtn;
    TextView drivingTimeLabel;
    ProgressBar drivingProgress;
    Runnable drivingTick;
    View focusVignetteView;
    View focusTitleView;
    TextToSpeech tts;
    boolean ttsReady = false;
    boolean ttsSpeaking = false;
    boolean ttsWasPlaying = false;
    String ttsPendingText = null;
    Button audioSummaryBtn;
    View brightFillView;
    float brightLevel = 0.85f;
    LinearLayout audioBarsBox;
    Runnable audioBarsTick;
    boolean nightOn = false;
    Button nightBtn;
    View nightDim;
    int reviewIdx = 0;
    long lastWatchTickAt = 0;
    String endAlertShownFor = "";
    boolean reviewRevealed = false;
    Button audioOnlyBtn;
    Button watchLaterBtn;
    MediaPlayer audioMp;
    boolean audioPrepared = false;
    int audioGen = 0; // v2.8: ignore stale callbacks from released players
    int switchGen = 0; // v2.9: watchdog generation for audio/video toggles
    View audioPanel;
    VocalFilterPlayer vocalPlayer;
    boolean vocalDecodeActive = false; // v3.0: decode path owns sound
    Equalizer vocalEq;
    boolean userPaused = false;
    int vocalWatchdogGen = 0;
    long lastWatchtimeSent = 0;
    final ExecutorService netPool = Executors.newCachedThreadPool();
    // Session cache of resolved streams so reopening a video starts
    // instantly instead of re-running extraction.
    static class CachedStream {
        List<String> candidates; String audio; String audioLow; String hlsAudio;
        String pb; String wt; long at; String progressive;
        Map<Integer, String> qualities;
        String author; String channelId;
    }
    // Tiny localhost server that serves cleaned single-variant HLS
    // master manifests (see hlsQualityManifests). YouTube's variant
    // playlists are VIDEO-ONLY: the audio lives in a separate
    // EXT-X-MEDIA rendition referenced by AUDIO="234" in the master.
    // Handing VideoView a bare variant URL (v1.6-v1.8) plays silent.
    static ServerSocket manifestServer;
    static int manifestPort = 0;
    static int manifestSeq = 0;
    static final Map<String, byte[]> manifestStore =
            Collections.synchronizedMap(new HashMap<String, byte[]>());
    final Map<String, CachedStream> streamCache = new HashMap<>();

    final LruCache<String, Bitmap> thumbCache = new LruCache<>(8 * 1024 * 1024);
    final ExecutorService thumbPool = Executors.newFixedThreadPool(4);
    final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        // Never let an unexpected player/extraction error kill the app:
        // return to the current playlist (or home) with a toast instead.
        final Thread.UncaughtExceptionHandler prev =
                Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, err) -> {
            try {
                mainHandler.post(() -> {
                    try {
                        Toast.makeText(this, "حصلت مشكلة في المشغل، رجعناك للقائمة",
                                Toast.LENGTH_LONG).show();
                        if (currentPlaylist != null) showPlaylist(currentPlaylist);
                        else showHome();
                    } catch (Exception ignored) {}
                });
            } catch (Exception ignored) {
                if (prev != null) prev.uncaughtException(thread, err);
            }
        });
        prefs = getSharedPreferences("done", MODE_PRIVATE);
        applyTheme();
        loadData();
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        if (Build.VERSION.SDK_INT >= 23) {
            int flags = getWindow().getDecorView().getSystemUiVisibility();
            if (lightTheme) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }
        prefs.edit().putLong("last_open_ms", System.currentTimeMillis()).apply();
        maybeWeeklyBackup();
        scheduleReminder();
        scheduleInactivity();
        rootFrame = new FrameLayout(this);
        rootFrame.setBackgroundColor(BG);
        setContentView(rootFrame);
        if (!handleOpenIntent(getIntent())) {
            if (prefs.getBoolean("reopen_settings", false)) {
                prefs.edit().remove("reopen_settings").apply();
                showSettings();
            } else showSplash();
        }
    }


    // ---------- v5.7: widget / shortcut / voice search / reading ----------
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleOpenIntent(intent);
    }
    boolean handleOpenIntent(Intent intent) {
        if (intent == null) return false;
        String action = intent.getAction();
        if ("com.saad.mahamyoutube.CONTINUE_LAST".equals(action)) {
            int pid = prefs.getInt("last_playlist_id", -1);
            String yid = prefs.getString("last_video_ytid", "");
            for (Playlist p : playlists) if (p.id == pid)
                for (Video v : p.videos) if (v.ytId.equals(yid)) {
                    showPlayer(p, v); return true;
                }
            // fallback: any video with a saved position
            for (Playlist p : playlists) for (Video v : p.videos)
                if (prefs.getInt("pos_" + v.ytId, 0) > 5000) {
                    showPlayer(p, v); return true;
                }
            showHome();
            Toast.makeText(this, "لسه مفيش فيديو أخير، اختار قائمة وابدأ",
                    Toast.LENGTH_LONG).show();
            return true;
        }
        if ("com.saad.mahamyoutube.OPEN_TODAY".equals(action)) {
            int pid = intent.getIntExtra("playlistId", -1);
            String yid = intent.getStringExtra("ytId");
            if (yid != null) for (Playlist p : playlists) if (p.id == pid)
                for (Video v : p.videos) if (v.ytId.equals(yid)) {
                    showPlayer(p, v); return true;
                }
            showHome(); return true;
        }
        return false;
    }
    void refreshWidget() {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(this);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(this,
                    TodayWidgetProvider.class));
            if (ids.length > 0) TodayWidgetProvider.updateAll(this, mgr, ids);
        } catch (Exception ignored) {}
    }
    void startVoiceSearch() {
        // v6.6: visible feedback + fallbacks so the mic button always does something
        try {
            Intent probe = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            if (getPackageManager().resolveActivity(probe, 0) == null) {
                Toast.makeText(this, "البحث بالصوت مش متاح على موبايلك، اكتب البحث في الخانة",
                        Toast.LENGTH_LONG).show();
                if (homeSearch != null) homeSearch.requestFocus();
                return;
            }
            Toast.makeText(this, "قول اسم القائمة أو الفيديو…", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG");
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-EG");
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "قول اسم القائمة أو الفيديو…");
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
            startActivityForResult(i, 992);
        } catch (Exception e) {
            try {
                Intent i2 = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                i2.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                i2.putExtra(RecognizerIntent.EXTRA_PROMPT, "قول اسم القائمة أو الفيديو…");
                startActivityForResult(i2, 992);
            } catch (Exception e2) {
                Toast.makeText(this, "البحث بالصوت مش متاح على موبايلك، اكتب البحث في الخانة",
                        Toast.LENGTH_LONG).show();
                if (homeSearch != null) homeSearch.requestFocus();
            }
        }
    }
    // ---------- v6.9 splash screen (approved mockup) ----------
    void showSplash() {
        splashShown = true;
        FrameLayout splash = new FrameLayout(this);
        GradientDrawable bgGrad = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{HERO3, BG, HERO2});
        splash.setBackground(bgGrad);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(36), dp(48), dp(36), dp(36));
        View spacer1 = new View(this);
        col.addView(spacer1, new LinearLayout.LayoutParams(1, 0, 1.1f));
        // logo: gold rounded square, play triangle, check badge
        FrameLayout logo = new FrameLayout(this);
        logo.setBackground(rounded(Color.argb(28, 212, 175, 55), GOLD, 1, 36));
        logo.setElevation(dp(12));
        IconView logoPlay = new IconView("play", GOLD);
        FrameLayout.LayoutParams lpLp = new FrameLayout.LayoutParams(dp(74), dp(74));
        lpLp.gravity = Gravity.CENTER;
        logo.addView(logoPlay, lpLp);
        FrameLayout checkBadge = new FrameLayout(this);
        checkBadge.setBackground(goldGradient(999));
        checkBadge.setElevation(dp(8));
        IconView logoCheck = new IconView("check", ON_GOLD);
        FrameLayout.LayoutParams lcLp = new FrameLayout.LayoutParams(dp(30), dp(30));
        lcLp.gravity = Gravity.CENTER;
        checkBadge.addView(logoCheck, lcLp);
        FrameLayout.LayoutParams cbLp = new FrameLayout.LayoutParams(dp(52), dp(52));
        cbLp.gravity = Gravity.BOTTOM | Gravity.END;
        cbLp.setMargins(0, 0, dp(6), dp(6));
        logo.addView(checkBadge, cbLp);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(148), dp(148));
        logoLp.gravity = Gravity.CENTER_HORIZONTAL;
        logoLp.bottomMargin = dp(30);
        col.addView(logo, logoLp);
        TextView appName = tv("مهام يوتيوب", 44, TEXT, true);
        appName.setGravity(Gravity.CENTER);
        appName.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        col.addView(appName);
        TextView appSub = tv("Y O U T U B E   T A S K S", 14, GOLD, true);
        appSub.setGravity(Gravity.CENTER);
        appSub.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        appSub.setPadding(0, dp(10), 0, dp(22));
        col.addView(appSub);
        View dividerLine = new View(this);
        dividerLine.setBackground(goldGradient(2));
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(dp(190), dp(2));
        divLp.gravity = Gravity.CENTER_HORIZONTAL;
        divLp.bottomMargin = dp(20);
        col.addView(dividerLine, divLp);
        TextView tagline = tv("خلّص فيديوهاتك · تابع تقدمك · كمل يا بطل",
                16, MUTED, false);
        tagline.setGravity(Gravity.CENTER);
        tagline.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        col.addView(tagline);
        View spacer2 = new View(this);
        col.addView(spacer2, new LinearLayout.LayoutParams(1, 0, 1f));
        ProgressBar loadBar = goldBar(100, 12);
        LinearLayout.LayoutParams lbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        lbLp.bottomMargin = dp(12);
        col.addView(loadBar, lbLp);
        TextView loading = tv("جاري التحميل…", 14, MUTED, false);
        loading.setGravity(Gravity.CENTER);
        loading.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        col.addView(loading);
        TextView ver = tv("نسخة 9.3", 13, GOLD, true);
        ver.setGravity(Gravity.CENTER);
        ver.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        ver.setPadding(0, dp(34), 0, 0);
        col.addView(ver);
        splash.addView(col, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        rootFrame.removeAllViews();
        rootFrame.addView(splash, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        col.setAlpha(0f); col.setScaleX(0.96f); col.setScaleY(0.96f);
        col.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(520).start();
        // animate loading bar, then home; tap skips
        final long startAt = System.currentTimeMillis();
        Runnable tick = new Runnable() {
            @Override public void run() {
                if (!splashShown) return;
                long elapsed = System.currentTimeMillis() - startAt;
                int pct = (int) Math.min(100, 12 + elapsed * 88 / 1250);
                loadBar.setProgress(pct);
                if (elapsed >= 1400) {
                    splashShown = false;
                    splash.animate().alpha(0f).setDuration(260)
                            .withEndAction(() -> restoreLastScreen()).start();
                } else {
                    mainHandler.postDelayed(this, 60);
                }
            }
        };
        mainHandler.postDelayed(tick, 60);
        splash.setOnClickListener(v -> {
            if (!splashShown) return;
            splashShown = false;
            restoreLastScreen();
        });
    }

    // ---------- v6.9 mini player ----------
    void attachMiniPlayer() {
        if (miniBarView != null && miniBarView.getParent() != null) {
            ((ViewGroup) miniBarView.getParent()).removeView(miniBarView);
        }
        miniBarView = null; miniPlayBtn = null; miniProgress = null;
        if (!miniActive || miniVideo == null || miniPlaylist == null) return;
        if (!PlaybackService.active
                || !PlaybackService.isActiveFor(miniVideo.ytId)) {
            // service may still be starting; keep bar, tick verifies
            if (!PlaybackService.active) { /* keep optimistic bar */ }
        }
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bar.setBackground(rounded(CARD, GOLD, 1, 20));
        bar.setElevation(dp(18));
        bar.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout thumbWrap = new FrameLayout(this);
        clipRounded(thumbWrap, 14);
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        loadThumb(thumb, miniVideo.ytId);
        thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(76), dp(56));
        twLp.setMarginEnd(dp(12));
        row.addView(thumbWrap, twLp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView t = tv(miniVideo.title, 15.5f, TEXT, true);
        t.setMaxLines(1); t.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(t);
        TextView sub = tv(miniPlaylist.title + " · صوت شغال", 12.5f, GOLD, false);
        sub.setMaxLines(1); sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setPadding(0, dp(3), 0, 0);
        texts.addView(sub);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final FrameLayout miniHeart = iconBadge("heart", 42, 21,
                prefs.getBoolean("fav_" + miniVideo.ytId, false) ? ON_GOLD : GOLD,
                CARD, 999);
        if (prefs.getBoolean("fav_" + miniVideo.ytId, false))
            miniHeart.setBackground(goldGradient(999));
        miniHeart.setForeground(ripple()); miniHeart.setClickable(true);
        miniHeart.setContentDescription("مفضلة");
        LinearLayout.LayoutParams mhLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        mhLp.setMarginStart(dp(8)); miniHeart.setLayoutParams(mhLp);
        final Video miniFavVideo = miniVideo;
        miniHeart.setOnClickListener(v -> {
            boolean on = !prefs.getBoolean("fav_" + miniFavVideo.ytId, false);
            prefs.edit().putBoolean("fav_" + miniFavVideo.ytId, on).apply();
            miniHeart.setBackground(on ? goldGradient(999)
                    : rounded(CARD, BORDER, 1, 999));
            IconView hic = (IconView) miniHeart.getChildAt(0);
            hic.color = on ? ON_GOLD : GOLD; hic.invalidate();
            Toast.makeText(this, on ? "اتضاف لمفضلتك" : "اتشال من المفضلة",
                    Toast.LENGTH_SHORT).show();
        });
        row.addView(miniHeart);
        miniPlayBtn = tv(PlaybackService.playing ? "\u275A\u275A" : "\u25B6",
                20, ON_GOLD, true);
        miniPlayBtn.setGravity(Gravity.CENTER);
        miniPlayBtn.setIncludeFontPadding(false);
        miniPlayBtn.setBackground(goldGradient(999));
        miniPlayBtn.setElevation(dp(6));
        miniPlayBtn.setClickable(true); miniPlayBtn.setForeground(ripple());
        miniPlayBtn.setContentDescription("تشغيل / إيقاف");
        LinearLayout.LayoutParams mpLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        mpLp.setMarginStart(dp(10));
        miniPlayBtn.setLayoutParams(mpLp);
        miniPlayBtn.setOnClickListener(v -> {
            v.performHapticFeedback(
                    android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            Intent i = new Intent(this, PlaybackService.class);
            i.setAction(PlaybackService.ACTION_TOGGLE);
            startService(i);
            mainHandler.postDelayed(() -> {
                if (miniPlayBtn != null) miniPlayBtn.setText(
                        PlaybackService.playing ? "\u275A\u275A" : "\u25B6");
            }, 250);
        });
        row.addView(miniPlayBtn);
        TextView closeBtn = tv("\u2715", 17, MUTED, true);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setIncludeFontPadding(false);
        closeBtn.setBackground(rounded(CARD, BORDER, 1, 999));
        closeBtn.setClickable(true); closeBtn.setForeground(ripple());
        closeBtn.setContentDescription("اقفل المشغل المصغر");
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        clLp.setMarginStart(dp(8));
        closeBtn.setLayoutParams(clLp);
        closeBtn.setOnClickListener(v -> {
            saveMiniPosition();
            stopBackgroundService();
            miniActive = false; miniVideo = null; miniPlaylist = null;
            if (miniBarView != null && miniBarView.getParent() != null) {
                ((ViewGroup) miniBarView.getParent()).removeView(miniBarView);
            }
            miniBarView = null;
            Toast.makeText(this, "وقفنا التشغيل، مكانك محفوظ",
                    Toast.LENGTH_SHORT).show();
        });
        row.addView(closeBtn);
        bar.addView(row);
        miniProgress = goldBar(Math.max(miniVideo.durationSecs * 1000, 1),
                PlaybackService.currentPosition());
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5));
        progLp.topMargin = dp(9);
        bar.addView(miniProgress, progLp);
        LinearLayout miniTimes = new LinearLayout(this);
        miniTimes.setOrientation(LinearLayout.HORIZONTAL);
        miniTimes.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        miniTimeLabel = tv(fmtDur(PlaybackService.currentPosition() / 1000),
                11.5f, MUTED, false);
        miniTimes.addView(miniTimeLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView miniDur = tv(fmtDur(miniVideo.durationSecs), 11.5f, MUTED, false);
        miniDur.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        miniTimes.addView(miniDur);
        bar.addView(miniTimes);
        bar.setClickable(true); bar.setForeground(ripple());
        final Playlist mp2 = miniPlaylist;
        final Video mv2 = miniVideo;
        bar.setOnClickListener(v -> {
            saveMiniPosition();
            miniActive = false;
            showPlayer(mp2, mv2);
        });
        miniBarView = bar;
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.gravity = Gravity.BOTTOM;
        barLp.setMargins(dp(12), 0, dp(12), dp(104));
        rootFrame.addView(bar, barLp);
        startMiniTick();
    }
    void saveMiniPosition() {
        try {
            if (miniVideo == null) return;
            int pos = PlaybackService.currentPosition();
            if (pos > 5000) {
                prefs.edit().putInt("pos_" + miniVideo.ytId, pos).commit();
            }
        } catch (Exception ignored) {}
    }
    void startMiniTick() {
        if (miniTick != null) mainHandler.removeCallbacks(miniTick);
        miniTick = new Runnable() {
            @Override public void run() {
                if (!miniActive || miniVideo == null) return;
                if (screen == 2) return;
                if (!PlaybackService.active) {
                    // playback ended/stopped in service
                    miniActive = false;
                    if (miniBarView != null && miniBarView.getParent() != null) {
                        ((ViewGroup) miniBarView.getParent())
                                .removeView(miniBarView);
                    }
                    miniBarView = null;
                    return;
                }
                if (miniProgress != null) {
                    miniProgress.setProgress(PlaybackService.currentPosition());
                }
                if (miniTimeLabel != null) {
                    miniTimeLabel.setText(fmtDur(
                            PlaybackService.currentPosition() / 1000));
                }
                if (miniPlayBtn != null) {
                    miniPlayBtn.setText(PlaybackService.playing
                            ? "\u275A\u275A" : "\u25B6");
                }
                mainHandler.postDelayed(this, 1000);
            }
        };
        mainHandler.postDelayed(miniTick, 1000);
    }


    // ---------- v8.6: search / bookmarks / sleep pages (mockups) ----------
    LinearLayout pageTitle86(String title, String subtitle,
            View.OnClickListener backAction, String leftIcon,
            String leftDesc, View.OnClickListener leftAction) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout back = iconBadge("chevron", 48, 24, GOLD, CARD, 999);
        back.setForeground(ripple()); back.setClickable(true);
        back.setContentDescription("رجوع");
        back.setOnClickListener(backAction);
        row.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView big = centerTv(title, 32, TEXT, true);
        big.setIncludeFontPadding(false);
        texts.addView(big);
        texts.addView(ornamentDivider());
        TextView sub = centerTv(subtitle, 14, MUTED, false);
        sub.setIncludeFontPadding(false);
        texts.addView(sub);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout left = iconBadge(leftIcon, 48, 24, GOLD, CARD, 999);
        left.setForeground(ripple()); left.setClickable(true);
        left.setContentDescription(leftDesc);
        left.setOnClickListener(leftAction);
        row.addView(left, new LinearLayout.LayoutParams(dp(48), dp(48)));
        wrap.addView(row);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16); wrap.setLayoutParams(lp);
        return wrap;
    }
    FrameLayout thumbBox86(String ytId, int wDp, int hDp, int radiusDp) {
        FrameLayout tw = new FrameLayout(this);
        clipRounded(tw, radiusDp);
        tw.setBackground(rounded(CARD_NEXT, BORDER, 1, radiusDp));
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (ytId != null && !ytId.isEmpty()) loadThumb(thumb, ytId);
        tw.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        tw.setLayoutParams(new LinearLayout.LayoutParams(dp(wDp), dp(hDp)));
        return tw;
    }
    java.util.List<String> recentSearches() {
        java.util.List<String> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("recent_searches", "[]"));
            for (int i = 0; i < arr.length(); i++) out.add(arr.optString(i));
        } catch (Exception ignored) {}
        return out;
    }
    void saveRecentSearch(String q) {
        if (q == null || q.trim().isEmpty()) return;
        java.util.List<String> list = recentSearches();
        list.remove(q.trim());
        list.add(0, q.trim());
        while (list.size() > 8) list.remove(list.size() - 1);
        JSONArray arr = new JSONArray();
        for (String x : list) arr.put(x);
        prefs.edit().putString("recent_searches", arr.toString()).apply();
    }
    LinearLayout searchResultRow(final Playlist p, final Video v, String meta) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(CARD, BORDER, 1, 18));
        row.setElevation(dp(3));
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setForeground(ripple()); row.setClickable(true);
        FrameLayout tw = thumbBox86(v != null ? v.ytId
                : (p.videos.isEmpty() ? "" : p.videos.get(0).ytId), 104, 64, 12);
        LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(104), dp(64));
        twLp.setMarginEnd(dp(12)); tw.setLayoutParams(twLp);
        row.addView(tw);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView t = tv(v != null ? v.title : p.title, 16, TEXT, true);
        t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(t);
        TextView m = tv(meta, 13, MUTED, false);
        m.setPadding(0, dp(4), 0, 0);
        texts.addView(m);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout play = goldPlayCircle(44);
        LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        plLp.setMarginStart(dp(10)); play.setLayoutParams(plLp);
        row.addView(play);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10); row.setLayoutParams(lp);
        row.setOnClickListener(view -> {
            saveRecentSearch(searchPageQuery);
            if (v != null) showPlayer(p, v); else showPlaylist(p);
        });
        return row;
    }
    void fillSearchResults(LinearLayout box) {
        box.removeAllViews();
        String q = searchPageQuery.trim();
        if (q.isEmpty() && searchPageFilter == 0 && searchDur == 0) {
            box.setVisibility(View.GONE);
            return;
        }
        box.setVisibility(View.VISIBLE);
        box.addView(mockSectionHead("نتائج البحث", "مسح", v -> {
            searchPageQuery = ""; searchPageFilter = 0; searchDur = 0;
            showSearchPage();
        }));
        int shown = 0;
        // playlists
        if (searchPageFilter == 0 || searchPageFilter == 2) {
            for (Playlist p : playlists) {
                if (shown >= 30) break;
                if (!q.isEmpty() && !p.title.contains(q)) continue;
                if (searchPageFilter == 2 || !q.isEmpty()) {
                    box.addView(searchResultRow(p, null,
                            "قائمة · " + doneCount(p) + " من " + p.videos.size() + " فيديو"));
                    shown++;
                }
            }
        }
        // videos + notes
        if (searchPageFilter != 2) {
            for (Playlist p : playlists) {
                for (Video v : p.videos) {
                    if (shown >= 30) break;
                    boolean done = isDone(p, v);
                    if (searchPageFilter == 4 && done) continue;
                    if (searchPageFilter == 5 && !done) continue;
                    String note = noteOf(v);
                    boolean noteHit = !note.isEmpty() && note.contains(q);
                    if (searchPageFilter == 3 && !noteHit) continue;
                    if (!q.isEmpty() && !v.title.contains(q)
                            && !p.title.contains(q) && !noteHit) continue;
                    if (searchDur == 1 && !(v.durationSecs > 0 && v.durationSecs < 300)) continue;
                    if (searchDur == 2 && !(v.durationSecs >= 300 && v.durationSecs < 900)) continue;
                    if (searchDur == 3 && !(v.durationSecs >= 900 && v.durationSecs <= 1800)) continue;
                    if (searchDur == 4 && !(v.durationSecs > 1800)) continue;
                    box.addView(searchResultRow(p, v,
                            p.title + " · " + fmtDur(v.durationSecs)
                            + (done ? " · خلصته ✓" : " · لسه")
                            + (noteHit ? " · من ملاحظاتك ✎" : "")));
                    shown++;
                }
            }
        }
        if (shown == 0)
            box.addView(tv("مفيش نتائج مطابقة، جرّب كلمة تانية أو غيّر الفلتر.",
                    15, MUTED, false));
    }
    void showSearchPage() {
        rememberScreen("search", -1);
        screen = 4; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        col.addView(pageTitle86("بحث", "ابحث في قوائمك وفيديوهاتك وملاحظاتك",
                v -> showHome(), "bell",
                "حالة التذكير اليومي", v -> Toast.makeText(this,
                        prefs.getBoolean("reminder_on", false)
                            ? "التذكير اليومي شغال الساعة "
                                + prefs.getInt("reminder_hour", 20) + ":"
                                + String.format(Locale.US, "%02d",
                                    prefs.getInt("reminder_min", 0))
                            : "التذكير اليومي مطفي، شغّله من الإعدادات",
                        Toast.LENGTH_LONG).show()));
        // search field + gold sliders + mic (mockup)
        LinearLayout sRow = new LinearLayout(this);
        sRow.setOrientation(LinearLayout.HORIZONTAL);
        sRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sRow.setGravity(Gravity.CENTER_VERTICAL);
        final EditText field = mockSearchField("ابحث عن فيديو، قائمة، ملاحظة...");
        if (!searchPageQuery.isEmpty()) {
            field.setText(searchPageQuery);
            field.setSelection(field.getText().length());
        }
        sRow.addView(field, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout sliders = iconBadge("filter", 54, 27, ON_GOLD, GOLD, 16);
        sliders.setBackground(goldGradient(16));
        sliders.setForeground(ripple()); sliders.setClickable(true);
        sliders.setContentDescription("فلتر مدة الفيديو");
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        slLp.setMarginStart(dp(10)); sliders.setLayoutParams(slLp);
        sliders.setOnClickListener(v -> {
            String[] items = {"كل المدد", "أقل من 5 دقائق", "من 5 لـ15 دقيقة",
                    "من 15 لـ30 دقيقة", "أكتر من 30 دقيقة"};
            new AlertDialog.Builder(this).setTitle("مدة الفيديو")
                    .setItems(items, (d, w) -> {
                        searchDur = w; showSearchPage();
                    }).show();
        });
        sRow.addView(sliders);
        FrameLayout mic = iconBadge("mic", 54, 27, GOLD, CARD, 999);
        mic.setForeground(ripple()); mic.setClickable(true);
        mic.setContentDescription("بحث بالصوت");
        LinearLayout.LayoutParams micLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        micLp.setMarginStart(dp(10)); mic.setLayoutParams(micLp);
        mic.setOnClickListener(v -> startVoiceSearch());
        sRow.addView(mic);
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.bottomMargin = dp(14); sRow.setLayoutParams(srLp);
        col.addView(sRow);
        String[] chips = {"الكل ✦", "فيديوهات", "قوائم", "ملاحظات", "لسه", "خلصت"};
        col.addView(mockChipsRow(chips, searchPageFilter, idx -> {
            searchPageFilter = idx; showSearchPage();
        }));
        final LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        results.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(results);
        fillSearchResults(results);
        field.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) {
                searchPageQuery = c.toString();
                fillSearchResults(results);
            }
            public void afterTextChanged(Editable e) {}
        });
        field.setOnEditorActionListener((tv2, actionId, event) -> {
            saveRecentSearch(searchPageQuery);
            Toast.makeText(this, "اتحفظ البحث في عملياتك الأخيرة",
                    Toast.LENGTH_SHORT).show();
            return true;
        });
        // categories (mockup circles) = real playlists + bookmarks
        col.addView(mockSectionHead("تصفح حسب الفئة", "عرض الكل ‹",
                v -> showPlaylists()));
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout catRow = new LinearLayout(this);
        catRow.setOrientation(LinearLayout.HORIZONTAL);
        catRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        String[] catIcons = {"list", "play", "cards", "target", "star",
                "heart", "flame", "crown", "compass", "chart"};
        for (int i = 0; i < playlists.size(); i++) {
            final Playlist p = playlists.get(i);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setClickable(true); cell.setForeground(ripple());
            FrameLayout circle = iconBadge(catIcons[i % catIcons.length],
                    68, 32, i == 0 ? ON_GOLD : GOLD, i == 0 ? GOLD : CARD, 999);
            if (i == 0) circle.setBackground(goldGradient(999));
            cell.addView(circle, new LinearLayout.LayoutParams(dp(68), dp(68)));
            TextView lab = tv(shortPlaylistName(p.title), 13, TEXT, false);
            lab.setGravity(Gravity.CENTER);
            lab.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            lab.setMaxLines(1); lab.setEllipsize(TextUtils.TruncateAt.END);
            lab.setPadding(0, dp(6), 0, 0);
            cell.addView(lab, new LinearLayout.LayoutParams(dp(84),
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) cLp.setMarginStart(dp(10));
            cell.setLayoutParams(cLp);
            cell.setOnClickListener(v -> showPlaylist(p));
            catRow.addView(cell);
        }
        // bookmarks category
        LinearLayout bmCell = new LinearLayout(this);
        bmCell.setOrientation(LinearLayout.VERTICAL);
        bmCell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bmCell.setGravity(Gravity.CENTER_HORIZONTAL);
        bmCell.setClickable(true); bmCell.setForeground(ripple());
        bmCell.addView(iconBadge("bookmark", 68, 32, GOLD, CARD, 999),
                new LinearLayout.LayoutParams(dp(68), dp(68)));
        TextView bmLab = tv("علاماتي", 13, TEXT, false);
        bmLab.setGravity(Gravity.CENTER);
        bmLab.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        bmLab.setPadding(0, dp(6), 0, 0);
        bmCell.addView(bmLab, new LinearLayout.LayoutParams(dp(84),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams bmLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        bmLp.setMarginStart(dp(10)); bmCell.setLayoutParams(bmLp);
        bmCell.setOnClickListener(v -> showBookmarksPage());
        catRow.addView(bmCell);
        hsv.addView(catRow);
        LinearLayout.LayoutParams hsvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hsvLp.bottomMargin = dp(18); hsv.setLayoutParams(hsvLp);
        col.addView(hsv);
        // recent searches (mockup chips with clock + x)
        java.util.List<String> recent = recentSearches();
        col.addView(mockSectionHead("عمليات بحث أخيرة",
                recent.isEmpty() ? "" : "مسح الكل", v -> {
                    prefs.edit().remove("recent_searches").apply();
                    showSearchPage();
                }));
        if (recent.isEmpty()) {
            col.addView(tv("لسه مفيش بحث محفوظ، اكتب فوق ودوس بحث في الكيبورد.",
                    14.5f, MUTED, false));
        } else {
            LinearLayout wrap = new LinearLayout(this);
            wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout line = null;
            for (int i = 0; i < recent.size(); i++) {
                if (i % 2 == 0) {
                    line = new LinearLayout(this);
                    line.setOrientation(LinearLayout.HORIZONTAL);
                    line.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                    LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    lLp.bottomMargin = dp(10); line.setLayoutParams(lLp);
                    wrap.addView(line);
                }
                final String q = recent.get(i);
                LinearLayout chip = new LinearLayout(this);
                chip.setOrientation(LinearLayout.HORIZONTAL);
                chip.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                chip.setGravity(Gravity.CENTER_VERTICAL);
                chip.setBackground(rounded(CARD, BORDER, 1, 999));
                chip.setPadding(dp(14), dp(9), dp(14), dp(9));
                chip.setClickable(true); chip.setForeground(ripple());
                IconView clock = new IconView("clock", GOLD);
                LinearLayout.LayoutParams ckLp = new LinearLayout.LayoutParams(dp(20), dp(20));
                ckLp.setMarginEnd(dp(8)); chip.addView(clock, ckLp);
                TextView qt = tv(q, 15, TEXT, false);
                qt.setMaxLines(1); qt.setEllipsize(TextUtils.TruncateAt.END);
                chip.addView(qt, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView x = tv("✕", 15, MUTED, true);
                x.setPadding(dp(10), 0, dp(2), 0);
                x.setClickable(true);
                x.setOnClickListener(v -> {
                    java.util.List<String> l = recentSearches();
                    l.remove(q);
                    JSONArray arr = new JSONArray();
                    for (String z : l) arr.put(z);
                    prefs.edit().putString("recent_searches", arr.toString()).apply();
                    showSearchPage();
                });
                chip.addView(x);
                chip.setOnClickListener(v -> {
                    searchPageQuery = q; showSearchPage();
                });
                LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i % 2 == 1) chLp.setMarginStart(dp(10));
                chip.setLayoutParams(chLp);
                line.addView(chip);
            }
            col.addView(wrap);
        }
        // trending (mockup cards) = playlists with most remaining
        LinearLayout trendHead = mockSectionHead("عمليات بحث رائجة", "عرض الكل",
                v -> showPlaylists());
        col.addView(trendHead);
        java.util.List<Playlist> trend = new ArrayList<>(playlists);
        Collections.sort(trend, (a, b) -> Integer.compare(
                b.videos.size() - doneCount(b), a.videos.size() - doneCount(a)));
        for (int i = 0; i < Math.min(3, trend.size()); i++) {
            final Playlist p = trend.get(i);
            int left = p.videos.size() - doneCount(p);
            int pct = p.videos.isEmpty() ? 0 : left * 100 / p.videos.size();
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackground(rounded(CARD, BORDER, 1, 18));
            card.setElevation(dp(3));
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            card.setClickable(true); card.setForeground(ripple());
            FrameLayout tw = thumbBox86(p.videos.isEmpty() ? ""
                    : p.videos.get(0).ytId, 118, 72, 12);
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(118), dp(72));
            twLp.setMarginEnd(dp(12)); tw.setLayoutParams(twLp);
            card.addView(tw);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            texts.addView(tv(p.title, 16.5f, TEXT, true));
            TextView meta = tv("فاضل " + left + " فيديو · خلصت "
                    + doneCount(p) + " من " + p.videos.size(), 13, MUTED, false);
            meta.setPadding(0, dp(4), 0, 0);
            texts.addView(meta);
            card.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout trendBox = new LinearLayout(this);
            trendBox.setOrientation(LinearLayout.VERTICAL);
            trendBox.setGravity(Gravity.CENTER_HORIZONTAL);
            IconView chart = new IconView("chart", GOLD);
            trendBox.addView(chart, new LinearLayout.LayoutParams(dp(26), dp(26)));
            TextView pctTv = tv(pct + "%", 15, GOLD, true);
            pctTv.setGravity(Gravity.CENTER);
            trendBox.addView(pctTv);
            card.addView(trendBox);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.bottomMargin = dp(10); card.setLayoutParams(cLp);
            card.setOnClickListener(v -> showPlaylist(p));
            col.addView(card);
        }
        // featured banner (mockup) = next unfinished playlist
        Playlist featured = null;
        for (Playlist p : playlists)
            if (nextVideo(p) != null) { featured = p; break; }
        if (featured != null) {
            final Playlist fp = featured;
            FrameLayout banner = new FrameLayout(this);
            clipRounded(banner, 22);
            banner.setBackground(gradientHero());
            banner.setElevation(dp(8));
            ImageView bg = new ImageView(this);
            bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            bg.setAlpha(0.55f);
            if (!fp.videos.isEmpty()) loadThumb(bg, fp.videos.get(0).ytId);
            banner.addView(bg, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout bTexts = new LinearLayout(this);
            bTexts.setOrientation(LinearLayout.VERTICAL);
            bTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            bTexts.setPadding(dp(20), dp(18), dp(20), dp(18));
            bTexts.addView(tv("قائمة مميزة", 14, GOLD, true));
            TextView bt = tv("اكتشف «" + fp.title + "»", 23, TEXT, true);
            bt.setPadding(0, dp(4), 0, dp(4));
            bTexts.addView(bt);
            Video nx = nextVideo(fp);
            bTexts.addView(tv(nx != null ? "التالي عليك: " + nx.title : "",
                    14, MUTED, false));
            Button explore = goldButton("استكشف الآن ‹");
            LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(48));
            eLp.topMargin = dp(12); explore.setLayoutParams(eLp);
            explore.setOnClickListener(v -> showPlaylist(fp));
            bTexts.addView(explore);
            banner.addView(bTexts, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(190));
            bLp.topMargin = dp(8); bLp.bottomMargin = dp(14);
            banner.setLayoutParams(bLp);
            col.addView(banner);
        }
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(6), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 0));
    }

    int allBookmarksCount() {
        int n = 0;
        for (Playlist p : playlists) for (Video v : p.videos)
            n += bookmarksOf(v).length();
        return n;
    }
    void fillBookmarks(LinearLayout box, String q) {
        box.removeAllViews();
        java.util.List<Object[]> items = new ArrayList<>();
        for (Playlist p : playlists) for (Video v : p.videos) {
            JSONArray arr = bookmarksOf(v);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                items.add(new Object[]{p, v, o, i});
            }
        }
        if (bookmarksSort == 0)
            Collections.sort(items, (a, b) -> Long.compare(
                    ((JSONObject) b[2]).optLong("ts"),
                    ((JSONObject) a[2]).optLong("ts")));
        else if (bookmarksSort == 1)
            Collections.sort(items, (a, b) -> Integer.compare(
                    ((JSONObject) a[2]).optInt("pos"),
                    ((JSONObject) b[2]).optInt("pos")));
        else
            Collections.sort(items, (a, b) -> ((Playlist) a[0]).title
                    .compareTo(((Playlist) b[0]).title));
        int shown = 0;
        for (Object[] it : items) {
            final Playlist p = (Playlist) it[0];
            final Video v = (Video) it[1];
            JSONObject o = (JSONObject) it[2];
            final int idx = (Integer) it[3];
            boolean done = isDone(p, v);
            if (bookmarksFilter == 1 && done) continue;
            if (bookmarksFilter == 2 && !done) continue;
            final int pos = o.optInt("pos");
            String label = o.optString("label", "");
            if (!q.isEmpty() && !v.title.contains(q) && !p.title.contains(q)
                    && !label.contains(q)) continue;
            shown++;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setBackground(rounded(CARD, BORDER, 1, 20));
            card.setElevation(dp(4));
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setClickable(true); card.setForeground(ripple());
            FrameLayout tw = thumbBox86(v.ytId, 92, 104, 14);
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(92), dp(104));
            twLp.setMarginEnd(dp(14)); tw.setLayoutParams(twLp);
            card.addView(tw);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView chip = metaPill(p.title, false);
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            chipLp.bottomMargin = dp(8); chip.setLayoutParams(chipLp);
            texts.addView(chip);
            TextView t = tv(label.isEmpty() ? v.title : label, 17, TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(t);
            TextView meta = tv((label.isEmpty() ? "" : v.title + " · ")
                    + "عند " + fmtDur(pos / 1000) + " · مدة الفيديو "
                    + fmtDur(v.durationSecs) + (done ? " · خلصته ✓" : ""),
                    13, MUTED, false);
            meta.setMaxLines(2); meta.setEllipsize(TextUtils.TruncateAt.END);
            meta.setPadding(0, dp(5), 0, 0);
            texts.addView(meta);
            long ts = o.optLong("ts");
            String when = ts > 0 ? "اتحفظت من "
                    + Math.max(1, (System.currentTimeMillis() - ts) / 3600000L)
                    + " ساعة" : "علامة محفوظة";
            LinearLayout whenRow = new LinearLayout(this);
            whenRow.setOrientation(LinearLayout.HORIZONTAL);
            whenRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            whenRow.setGravity(Gravity.CENTER_VERTICAL);
            whenRow.setPadding(0, dp(8), 0, 0);
            IconView clock = new IconView("clock", GOLD);
            LinearLayout.LayoutParams ckLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            ckLp.setMarginEnd(dp(6)); whenRow.addView(clock, ckLp);
            whenRow.addView(tv(when, 13, MUTED, false));
            texts.addView(whenRow);
            card.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout side = new LinearLayout(this);
            side.setOrientation(LinearLayout.VERTICAL);
            side.setGravity(Gravity.CENTER_HORIZONTAL);
            IconView ribbon = new IconView("bookmark", GOLD);
            side.addView(ribbon, new LinearLayout.LayoutParams(dp(26), dp(26)));
            LinearLayout dots = mockDotsMenu(
                    new String[]{"شغّل من العلامة", "انسخ لينك الفيديو", "احذف العلامة"},
                    w -> {
                        if (w == 0) {
                            prefs.edit().putInt("pos_" + v.ytId, pos).apply();
                            showPlayer(p, v);
                        } else if (w == 1) {
                            copyText("https://www.youtube.com/watch?v=" + v.ytId
                                    + "&t=" + (pos / 1000) + "s");
                        } else {
                            try {
                                JSONArray a = bookmarksOf(v);
                                // find by pos+label (index may shift after sort)
                                for (int j = 0; j < a.length(); j++) {
                                    JSONObject x = a.optJSONObject(j);
                                    if (x != null && x.optInt("pos") == pos
                                            && x.optString("label", "").equals(label)) {
                                        a.remove(j); break;
                                    }
                                }
                                prefs.edit().putString("bm_" + v.ytId,
                                        a.toString()).apply();
                            } catch (Exception ignored) {}
                            Toast.makeText(this, "اتحذفت العلامة",
                                    Toast.LENGTH_SHORT).show();
                            showBookmarksPage();
                        }
                    });
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(42), dp(42));
            dLp.topMargin = dp(16); dots.setLayoutParams(dLp);
            side.addView(dots);
            card.addView(side);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.bottomMargin = dp(12); card.setLayoutParams(cLp);
            card.setOnClickListener(view -> {
                prefs.edit().putInt("pos_" + v.ytId, pos).apply();
                showPlayer(p, v);
            });
            box.addView(card);
        }
        if (shown == 0)
            box.addView(tv(items.isEmpty()
                    ? "لسه مفيش علامات محفوظة. شغّل أي فيديو ودوس «علامة مرجعية» عند الحتة المهمة."
                    : "مفيش علامات مطابقة للبحث أو الفلتر ده.",
                    15, MUTED, false));
    }
    void showBookmarksPage() {
        rememberScreen("bookmarks", -1);
        screen = 4; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        int count = allBookmarksCount();
        col.addView(pageTitle86("المحفوظة", "عناصر محفوظة للرجوع إليها",
                v -> showHome(), "dots", "اختيارات المحفوظة", v ->
                        new AlertDialog.Builder(this)
                                .setItems(new String[]{"ابحث في قوائمك",
                                        "أكمل لاحقًا", "رجوع للرئيسية"},
                                        (d, w) -> {
                                            if (w == 0) showSearchPage();
                                            else if (w == 1) showWatchLater();
                                            else showHome();
                                        }).show()));
        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        java.util.List<Object[]> tagged = new ArrayList<>();
        LinearLayout sRow = mockSearchRow("ابحث في المحفوظة...", tagged, v -> {
            String[] items = {"الأحدث", "حسب وقت العلامة", "حسب القائمة"};
            new AlertDialog.Builder(this).setTitle("رتّب المحفوظة إزاي؟")
                    .setItems(items, (d, w) -> {
                        bookmarksSort = w; showBookmarksPage();
                    }).show();
        });
        // replace mockSearchRow filtering with real bookmark fill
        EditText field = (EditText) sRow.getChildAt(0);
        field.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) {
                fillBookmarks(box, c.toString().trim());
            }
            public void afterTextChanged(Editable e) {}
        });
        col.addView(sRow);
        String[] chips = {"الكل " + count, "لسه ما خلصتش", "خلصتها"};
        col.addView(mockChipsRow(chips, bookmarksFilter, idx -> {
            bookmarksFilter = idx; showBookmarksPage();
        }));
        String[] sortNames = {"الأحدث", "حسب وقت العلامة", "حسب القائمة"};
        col.addView(mockSectionHead(count + " علامة محفوظة",
                sortNames[bookmarksSort] + " ⇅", v -> {
                    new AlertDialog.Builder(this).setTitle("رتّب المحفوظة إزاي؟")
                            .setItems(sortNames, (d, w) -> {
                                bookmarksSort = w; showBookmarksPage();
                            }).show();
                }));
        col.addView(box);
        fillBookmarks(box, "");
        // storage card (mockup)
        LinearLayout storage = designedCard();
        LinearLayout sHead = new LinearLayout(this);
        sHead.setOrientation(LinearLayout.HORIZONTAL);
        sHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sHead.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout badge = iconBadge("bookmark", 52, 26, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        sHead.addView(badge);
        LinearLayout sTexts = new LinearLayout(this);
        sTexts.setOrientation(LinearLayout.VERTICAL);
        sTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sTexts.addView(tv("مساحة المحفوظة", 17, TEXT, true));
        sTexts.addView(tv("تم استخدام " + count + " من 100 علامة",
                13.5f, MUTED, false));
        sHead.addView(sTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sHead.addView(tv(Math.min(100, count) + "%", 16, GOLD, true));
        storage.addView(sHead);
        ProgressBar bar = goldBar(100, Math.min(100, count));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(9));
        barLp.topMargin = dp(14); storage.addView(bar, barLp);
        col.addView(storage);
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(6), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 0));
    }

    // sleep timer (mockup page, real timer)
    class SleepRingView extends View {
        int mins; int pct;
        SleepRingView(int mins, int pct) {
            super(MainActivity.this); this.mins = mins; this.pct = pct;
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float stroke = dp(13);
            RectF rect = new RectF(stroke, stroke,
                    getWidth() - stroke, getHeight() - stroke);
            Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
            track.setStyle(Paint.Style.STROKE); track.setStrokeWidth(stroke);
            track.setColor(Color.argb(80, Color.red(GOLD), Color.green(GOLD),
                    Color.blue(GOLD)));
            c.drawArc(rect, 0, 360, false, track);
            Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
            arc.setStyle(Paint.Style.STROKE); arc.setStrokeWidth(stroke);
            arc.setStrokeCap(Paint.Cap.ROUND); arc.setColor(GOLD);
            c.drawArc(rect, -90, 360f * Math.max(0, Math.min(100, pct)) / 100f,
                    false, arc);
            Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
            txt.setColor(TEXT); txt.setTextSize(dp(40));
            txt.setTypeface(Typeface.DEFAULT_BOLD);
            txt.setTextAlign(Paint.Align.CENTER);
            c.drawText(String.format(Locale.US, "%d:00", mins),
                    getWidth() / 2f, getHeight() / 2f + dp(6), txt);
            Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
            sub.setColor(GOLD); sub.setTextSize(dp(15));
            sub.setTextAlign(Paint.Align.CENTER);
            c.drawText("دقيقة", getWidth() / 2f, getHeight() / 2f + dp(32), sub);
            Paint sub2 = new Paint(Paint.ANTI_ALIAS_FLAG);
            sub2.setColor(MUTED); sub2.setTextSize(dp(13));
            sub2.setTextAlign(Paint.Align.CENTER);
            c.drawText("الوقت المتبقي", getWidth() / 2f,
                    getHeight() / 2f + dp(54), sub2);
        }
    }
    void cancelSleepTimer() {
        if (sleepRunnable != null) mainHandler.removeCallbacks(sleepRunnable);
        if (sleepFadeRunnable != null) mainHandler.removeCallbacks(sleepFadeRunnable);
        sleepRunnable = null; sleepFadeRunnable = null; sleepEndAt = 0;
        try {
            if (audioMp != null) audioMp.setVolume(1f, 1f);
            if (nativeMp != null) nativeMp.setVolume(1f, 1f);
        } catch (Exception ignored) {}
        if (sleepBtn != null) sleepBtn.setText(sleepLabel());
    }
    void startSleepTimer(final int mins) {
        cancelSleepTimer();
        sleepEndAt = System.currentTimeMillis() + mins * 60000L;
        if (prefs.getBoolean("sleep_fade", true) && mins > 1) {
            sleepFadeRunnable = () -> {
                try {
                    if (audioMp != null && audioPrepared)
                        audioMp.setVolume(0.35f, 0.35f);
                    if (nativeMp != null) nativeMp.setVolume(0.35f, 0.35f);
                } catch (Exception ignored) {}
            };
            mainHandler.postDelayed(sleepFadeRunnable, (mins - 1) * 60000L);
        }
        sleepRunnable = () -> {
            sleepEndAt = 0; sleepRunnable = null; sleepFadeRunnable = null;
            try {
                saveCurrentPosition();
                saveMiniPosition();
                if (prefs.getBoolean("sleep_auto_stop", true)) {
                    if (audioOnlyOn && audioMp != null && audioPrepared) audioMp.pause();
                    else if (videoView != null) videoView.pause();
                    if (vocalPlayer != null) vocalPlayer.setPaused(true);
                    PlaybackService.stopNow();
                    miniActive = false;
                    userPaused = true;
                    if (playPauseBtn != null) playPauseBtn.setText("▶");
                }
                if (audioMp != null) audioMp.setVolume(1f, 1f);
                if (nativeMp != null) nativeMp.setVolume(1f, 1f);
            } catch (Exception ignored) {}
            if (sleepBtn != null) sleepBtn.setText(sleepLabel());
            Toast.makeText(this, "انتهى مؤقت النوم، وقفنا الفيديو. تصبح على خير",
                    Toast.LENGTH_LONG).show();
        };
        mainHandler.postDelayed(sleepRunnable, mins * 60000L);
        if (sleepBtn != null) sleepBtn.setText(sleepLabel());
        Toast.makeText(this, "مؤقت النوم شغال: هيوقف بعد " + mins + " دقيقة",
                Toast.LENGTH_SHORT).show();
    }
    void showSleepTimerPage() {
        screen = 4;
        final Playlist backP = currentPlaylist;
        final Video backV = currentVideo;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        col.addView(pageTitle86("مؤقت النوم", "لنوم أعمق وصباح أجمل",
                v -> { if (backP != null && backV != null) showPlayer(backP, backV);
                        else showHome(); },
                "dots", "اختيارات مؤقت النوم", v ->
                        new AlertDialog.Builder(this)
                                .setItems(new String[]{"إلغاء المؤقت",
                                        "رجوع للفيديو", "رجوع للرئيسية"},
                                        (d, w) -> {
                                            if (w == 0) {
                                                cancelSleepTimer();
                                                Toast.makeText(this,
                                                        "اتلغى مؤقت النوم",
                                                        Toast.LENGTH_SHORT).show();
                                                showSleepTimerPage();
                                            } else if (w == 1 && backP != null
                                                    && backV != null) {
                                                showPlayer(backP, backV);
                                            } else showHome();
                                        }).show()));
        boolean running = sleepEndAt > System.currentTimeMillis();
        int remainMins = running ? (int) Math.max(1,
                (sleepEndAt - System.currentTimeMillis() + 59999) / 60000)
                : sleepSelMins;
        int pct = running ? Math.max(4, Math.min(100,
                remainMins * 100 / Math.max(1, sleepSelMins))) : 100;
        // hero arch with moon + ring (mockup)
        FrameLayout hero = new FrameLayout(this);
        clipRounded(hero, 36);
        hero.setBackground(gradientHero());
        hero.setElevation(dp(10));
        LinearLayout heroCol = new LinearLayout(this);
        heroCol.setOrientation(LinearLayout.VERTICAL);
        heroCol.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        heroCol.setGravity(Gravity.CENTER_HORIZONTAL);
        heroCol.setPadding(dp(18), dp(22), dp(18), dp(22));
        IconView moon = new IconView("moonstar", GOLD);
        LinearLayout.LayoutParams moonLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        moonLp.gravity = Gravity.CENTER_HORIZONTAL;
        heroCol.addView(moon, moonLp);
        final SleepRingView ring = new SleepRingView(remainMins, pct);
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(dp(218), dp(218));
        ringLp.gravity = Gravity.CENTER_HORIZONTAL;
        ringLp.topMargin = dp(10);
        heroCol.addView(ring, ringLp);
        TextView heroSub = centerTv(running
                ? "المؤقت شغال، هيوقف الفيديو لوحده"
                : "اختار المدة ودوس ابدأ المؤقت", 14, MUTED, false);
        heroSub.setPadding(0, dp(12), 0, 0);
        heroCol.addView(heroSub);
        hero.addView(heroCol, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        // +/- circles
        FrameLayout minus = iconBadge("chevron", 46, 22, GOLD, CARD, 999);
        minus.setRotation(180f);
        minus.setForeground(ripple()); minus.setClickable(true);
        minus.setContentDescription("قلل خمس دقائق");
        FrameLayout.LayoutParams minLp = new FrameLayout.LayoutParams(dp(46), dp(46));
        minLp.gravity = Gravity.CENTER_VERTICAL | Gravity.START;
        minLp.setMarginStart(dp(14));
        minus.setLayoutParams(minLp);
        minus.setOnClickListener(v -> {
            sleepSelMins = Math.max(5, sleepSelMins - 5);
            showSleepTimerPage();
        });
        hero.addView(minus);
        FrameLayout plus = iconBadge("plus", 46, 22, GOLD, CARD, 999);
        plus.setForeground(ripple()); plus.setClickable(true);
        plus.setContentDescription("زود خمس دقائق");
        FrameLayout.LayoutParams plusLp = new FrameLayout.LayoutParams(dp(46), dp(46));
        plusLp.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
        plusLp.setMarginEnd(dp(14));
        plus.setLayoutParams(plusLp);
        plus.setOnClickListener(v -> {
            sleepSelMins = Math.min(480, sleepSelMins + 5);
            showSleepTimerPage();
        });
        hero.addView(plus);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(18); hero.setLayoutParams(heroLp);
        col.addView(hero);
        if (running) {
            if (sleepTick != null) mainHandler.removeCallbacks(sleepTick);
            sleepTick = new Runnable() {
                public void run() {
                    if (!ring.isAttachedToWindow()) return;
                    long left = sleepEndAt - System.currentTimeMillis();
                    if (left <= 0) { showSleepTimerPage(); return; }
                    ring.mins = (int) Math.max(1, (left + 59999) / 60000);
                    ring.pct = Math.max(4, Math.min(100,
                            ring.mins * 100 / Math.max(1, sleepSelMins)));
                    ring.invalidate();
                    mainHandler.postDelayed(this, 20000);
                }
            };
            mainHandler.postDelayed(sleepTick, 20000);
        }
        col.addView(mockSectionHead("مدة المؤقت", "تخصيص ‹", v ->
                Toast.makeText(this, "استخدم + و− على الصورة عشان تظبط الدقائق",
                        Toast.LENGTH_SHORT).show()));
        int[][] durRows = {{45, 30, 15}, {480, 120, 60}};
        String[][] durLabels = {{"45 دقيقة", "30 دقيقة", "15 دقيقة"},
                {"طوال الليل", "ساعتان", "ساعة واحدة"}};
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            for (int c = 0; c < 3; c++) {
                final int mins = durRows[r][c];
                Button b = chipButton(durLabels[r][c]);
                b.setTextSize(15.5f);
                styleChip(b, sleepSelMins == mins);
                b.setOnClickListener(v -> {
                    sleepSelMins = mins; showSleepTimerPage();
                });
                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(0, dp(54), 1f);
                if (c > 0) bLp.setMarginStart(dp(10));
                row.addView(b, bLp);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(10); row.setLayoutParams(rowLp);
            col.addView(row);
        }
        col.addView(mockSectionHead("لما يخلص المؤقت", "", null));
        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        actRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        String[][] acts = {{"moon", "إيقاف الفيديو"}, {"bookmark", "حفظ الموضع"},
                {"volume", "خفت الصوت"}, {"clock", "تنبيه بس"}};
        for (int i = 0; i < acts.length; i++) {
            final int idx = i;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            boolean sel = (idx == 0 && prefs.getBoolean("sleep_auto_stop", true))
                    || (idx == 2 && prefs.getBoolean("sleep_fade", true))
                    || (idx == 3 && !prefs.getBoolean("sleep_auto_stop", true));
            cell.setBackground(sel ? rounded(CARD_NEXT, GOLD, 1, 18)
                    : rounded(CARD, BORDER, 1, 18));
            cell.setElevation(dp(3));
            cell.setPadding(dp(6), dp(14), dp(6), dp(12));
            cell.setClickable(true); cell.setForeground(ripple());
            IconView iv = new IconView(acts[i][0], GOLD);
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(30), dp(30));
            ivLp.gravity = Gravity.CENTER_HORIZONTAL;
            cell.addView(iv, ivLp);
            TextView lab = tv(acts[i][1], 13, TEXT, sel);
            lab.setGravity(Gravity.CENTER);
            lab.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            lab.setPadding(0, dp(7), 0, 0);
            cell.addView(lab);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) cLp.setMarginStart(dp(10));
            cell.setLayoutParams(cLp);
            cell.setOnClickListener(v -> {
                if (idx == 0) prefs.edit().putBoolean("sleep_auto_stop", true).apply();
                else if (idx == 1) {
                    saveCurrentPosition(); saveMiniPosition();
                    Toast.makeText(this, "اتحفظ موضعك، هتكمل من نفس الحتة",
                            Toast.LENGTH_SHORT).show();
                    return;
                } else if (idx == 2) prefs.edit().putBoolean("sleep_fade",
                        !prefs.getBoolean("sleep_fade", true)).apply();
                else prefs.edit().putBoolean("sleep_auto_stop", false).apply();
                showSleepTimerPage();
            });
            actRow.addView(cell);
        }
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.bottomMargin = dp(16); actRow.setLayoutParams(actLp);
        col.addView(actRow);
        LinearLayout toggles = designedCard();
        toggles.addView(settingToggleRow("volume", "تلاشي الصوت تدريجيًا",
                "يقل الصوت قبل نهاية المؤقت بدقيقة",
                prefs.getBoolean("sleep_fade", true),
                on -> prefs.edit().putBoolean("sleep_fade", on).apply()));
        toggles.addView(divider());
        toggles.addView(settingToggleRow("moonstar", "إيقاف تلقائي",
                "إيقاف الفيديو عند انتهاء الوقت",
                prefs.getBoolean("sleep_auto_stop", true),
                on -> prefs.edit().putBoolean("sleep_auto_stop", on).apply()));
        col.addView(toggles);
        Button start = goldButton(running ? "إلغاء المؤقت" : "▶  ابدأ المؤقت");
        start.setTextSize(18);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60));
        stLp.bottomMargin = dp(14); start.setLayoutParams(stLp);
        start.setOnClickListener(v -> {
            if (running) {
                cancelSleepTimer();
                Toast.makeText(this, "اتلغى مؤقت النوم", Toast.LENGTH_SHORT).show();
                showSleepTimerPage();
            } else {
                startSleepTimer(sleepSelMins);
                if (backP != null && backV != null) showPlayer(backP, backV);
                else showSleepTimerPage();
            }
        });
        col.addView(start);
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(6), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 0));
    }

    void showReading(final Playlist p, final Video v) {
        try { saveCurrentPosition();
            if (videoView != null && videoView.isPlaying()) videoView.pause();
            if (audioMp != null && audioPrepared && audioMp.isPlaying()) audioMp.pause();
        } catch (Exception ignored) {}
        screen = 3; currentPlaylist = p; currentVideo = v;
        final int fontIdx = Math.max(0, Math.min(3,
                prefs.getInt("reading_font", 1)));
        final int bgIdx = Math.max(0, Math.min(3,
                prefs.getInt("reading_bg", 0)));
        float[] fontSizes = {16f, 18f, 20f, 22.5f};
        int[] bgColors = {CARD, Color.parseColor("#F7ECD2"),
                Color.parseColor("#22301F"), Color.parseColor("#1D2A3D")};
        int bodyColor = bgIdx == 1 ? Color.parseColor("#3A2412") : TEXT;
        int subColor = bgIdx == 1 ? Color.parseColor("#7A5C3E") : MUTED;
        LinearLayout col = column();
        col.setPadding(dp(20), dp(18), dp(20), dp(28));
        // top bar: back, brand, dots (mockup)
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout back = iconBadge("chevron", 48, 24, GOLD, CARD, 999);
        back.setForeground(ripple()); back.setClickable(true);
        back.setContentDescription("ارجع للفيديو");
        back.setOnClickListener(view -> showPlayer(p, v));
        top.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        brand.setGravity(Gravity.CENTER);
        IconView bookIc = new IconView("bookmark", GOLD);
        LinearLayout.LayoutParams biLp = new LinearLayout.LayoutParams(dp(26), dp(26));
        biLp.setMarginEnd(dp(8)); brand.addView(bookIc, biLp);
        TextView brandTv = tv("وضع القراءة", 24, GOLD, true);
        brandTv.setTypeface(Typeface.SERIF, Typeface.BOLD);
        brand.addView(brandTv);
        top.addView(brand, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final EditText[] noteRef = new EditText[1];
        final TextView[] sumRef = new TextView[1];
        LinearLayout dots = mockDotsMenu(new String[]{"ارجع للفيديو",
                "كل علاماتي", "شارك التلخيص", "احفظ الملاحظة"}, w -> {
            if (w == 0) showPlayer(p, v);
            else if (w == 1) showBookmarksPage();
            else if (w == 2) shareText(v.title,
                    sumRef[0] != null ? sumRef[0].getText().toString() : v.title);
            else if (noteRef[0] != null) {
                prefs.edit().putString("note_" + v.ytId,
                        noteRef[0].getText().toString().trim()).apply();
                Toast.makeText(this, "اتحفظت ملاحظتك", Toast.LENGTH_SHORT).show();
            }
        });
        top.addView(dots, new LinearLayout.LayoutParams(dp(42), dp(42)));
        col.addView(top);
        col.addView(ornamentDivider());
        // meta row: playlist chip + position (mockup chapter/page)
        LinearLayout metaRow = new LinearLayout(this);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView chip = metaPill(shortPlaylistName(p.title), false);
        metaRow.addView(chip);
        TextView pageMeta = tv("فيديو " + v.position + " من " + p.videos.size()
                + " · " + fmtDur(v.durationSecs), 13.5f, MUTED, false);
        pageMeta.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        metaRow.addView(pageMeta, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        metaLp.bottomMargin = dp(14); metaRow.setLayoutParams(metaLp);
        col.addView(metaRow);
        TextView title = centerTv(v.title, 27, TEXT, true);
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setLineSpacing(dp(4), 1.2f);
        col.addView(title);
        col.addView(ornamentDivider());
        TextView from = centerTv("من قائمة: " + p.title, 15, GOLD, false);
        from.setTypeface(Typeface.SERIF);
        col.addView(from);
        TextView state = centerTv(isDone(p, v) ? "خلصت الفيديو ده ✓"
                : "لسه ما خلصتوش، كمل من مكان ما وقفت", 13.5f, MUTED, false);
        state.setPadding(0, dp(6), 0, dp(14));
        col.addView(state);
        // summary body (mockup book page)
        final TextView sumBody = tv("بنجهز التلخيص من ترجمة الفيديو…",
                fontSizes[fontIdx], bodyColor, false);
        sumRef[0] = sumBody;
        sumBody.setTypeface(Typeface.SERIF);
        sumBody.setLineSpacing(dp(7), 1.35f);
        sumBody.setPadding(dp(22), dp(20), dp(22), dp(20));
        sumBody.setBackground(rounded(bgColors[bgIdx], BORDER, 1, 22));
        sumBody.setElevation(dp(4));
        col.addView(sumBody);
        String cached = prefs.getString("summary_" + v.ytId, "");
        if (!cached.isEmpty()) sumBody.setText(cached);
        else netPool.execute(() -> {
            String summary = null;
            try { summary = fetchCaptionSummary(v.ytId, v.title); }
            catch (Exception ignored) {}
            final String result = summary;
            mainHandler.post(() -> {
                if (result != null && !result.trim().isEmpty()) {
                    prefs.edit().putString("summary_" + v.ytId, result).apply();
                    sumBody.setText(result);
                } else sumBody.setText("الفيديو ده مالوش ترجمة متاحة أقدر ألخص منها "
                        + "جوّه التطبيق. ملاحظاتك وعلاماتك تحت موجودة، "
                        + "وتقدر ترجع للفيديو وتكمل من مكان ما وقفت.");
            });
        });
        TextView quote = centerTv("«خطوة صغيرة اليوم، تصنع فرقًا كبيرًا غدًا»",
                16, GOLD, true);
        quote.setTypeface(Typeface.SERIF, Typeface.BOLD);
        quote.setPadding(0, dp(18), 0, dp(4));
        col.addView(quote);
        col.addView(ornamentDivider());
        // reading progress (mockup slider) = video position
        int posMs = prefs.getInt("pos_" + v.ytId, 0);
        int durMs = Math.max(1, v.durationSecs * 1000);
        int pct = Math.max(0, Math.min(100, posMs * 100 / durMs));
        LinearLayout progRow = new LinearLayout(this);
        progRow.setOrientation(LinearLayout.HORIZONTAL);
        progRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        progRow.setGravity(Gravity.CENTER_VERTICAL);
        progRow.addView(tv(pct + "%", 15, GOLD, true));
        ProgressBar prog = goldBar(100, pct);
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(0, dp(9), 1f);
        progLp.setMarginStart(dp(12)); progLp.setMarginEnd(dp(12));
        progRow.addView(prog, progLp);
        progRow.addView(tv("من الفيديو", 13.5f, MUTED, false));
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.bottomMargin = dp(18); progRow.setLayoutParams(prLp);
        col.addView(progRow);
        // note
        col.addView(sectionTitleRow("pencil", "ملاحظتي"));
        final EditText noteInput = new EditText(this);
        noteRef[0] = noteInput;
        noteInput.setHint("اكتب ملاحظتك هنا…");
        noteInput.setText(noteOf(v));
        noteInput.setTextSize(fontSizes[fontIdx]);
        noteInput.setTypeface(Typeface.SERIF);
        noteInput.setTextColor(bodyColor);
        noteInput.setHintTextColor(subColor);
        noteInput.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        noteInput.setGravity(Gravity.TOP | Gravity.START);
        noteInput.setMinLines(3);
        noteInput.setLineSpacing(dp(5), 1.3f);
        noteInput.setBackground(rounded(bgColors[bgIdx], BORDER, 1, 18));
        noteInput.setPadding(dp(18), dp(14), dp(18), dp(14));
        col.addView(noteInput);
        Button noteSave = goldButton("احفظ الملاحظة");
        LinearLayout.LayoutParams nsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        nsLp.topMargin = dp(10); nsLp.bottomMargin = dp(18);
        noteSave.setLayoutParams(nsLp);
        noteSave.setOnClickListener(view -> {
            prefs.edit().putString("note_" + v.ytId,
                    noteInput.getText().toString().trim()).apply();
            Toast.makeText(this, "اتحفظت ملاحظتك", Toast.LENGTH_SHORT).show();
        });
        col.addView(noteSave);
        // bookmarks
        LinearLayout bmHead = mockSectionHead("علاماتي المرجعية", "كل علاماتي ‹",
                view -> showBookmarksPage());
        col.addView(bmHead);
        JSONArray arr = bookmarksOf(v);
        if (arr.length() == 0)
            col.addView(tv("لسه مفيش علامات على الفيديو ده.", 15, MUTED, false));
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i); if (o == null) continue;
            final int pos = o.optInt("pos");
            String label = o.optString("label", "");
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(CARD, BORDER, 1, 16));
            row.setPadding(dp(14), dp(10), dp(14), dp(10));
            row.setClickable(true); row.setForeground(ripple());
            IconView rib = new IconView("bookmark", GOLD);
            LinearLayout.LayoutParams ribLp = new LinearLayout.LayoutParams(dp(24), dp(24));
            ribLp.setMarginEnd(dp(10)); row.addView(rib, ribLp);
            TextView t = tv(fmtDur(pos / 1000)
                    + (label.isEmpty() ? "" : "  ·  " + label), 15.5f, TEXT, true);
            row.addView(t, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            FrameLayout play = goldPlayCircle(40);
            row.addView(play, new LinearLayout.LayoutParams(dp(40), dp(40)));
            LinearLayout.LayoutParams bmLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            bmLp.bottomMargin = dp(8); row.setLayoutParams(bmLp);
            row.setOnClickListener(view -> {
                prefs.edit().putInt("pos_" + v.ytId, pos).apply();
                showPlayer(p, v);
            });
            col.addView(row);
        }
        ScrollView sc = scroll(col);
        // bottom toolbar (mockup): Aa / index / brightness / night / share / save
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(BG);
        root.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.VERTICAL);
        toolbar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        toolbar.setBackground(rounded(CARD, GOLD, 1, 22));
        toolbar.setElevation(dp(14));
        toolbar.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.setMargins(dp(14), dp(6), dp(14), dp(8));
        toolbar.setLayoutParams(tbLp);
        LinearLayout tools = new LinearLayout(this);
        tools.setOrientation(LinearLayout.HORIZONTAL);
        tools.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        // Aa font size
        TextView aa = tv("Aa", 19, ON_GOLD, true);
        aa.setGravity(Gravity.CENTER);
        aa.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        aa.setIncludeFontPadding(false);
        aa.setBackground(goldGradient(14));
        aa.setClickable(true); aa.setForeground(ripple());
        aa.setContentDescription("حجم الخط");
        aa.setOnClickListener(view -> {
            int next = (fontIdx + 1) % 4;
            prefs.edit().putInt("reading_font", next).apply();
            Toast.makeText(this, "حجم خط القراءة: " + (next + 1) + " من 4",
                    Toast.LENGTH_SHORT).show();
            showReading(p, v);
        });
        tools.addView(aa, new LinearLayout.LayoutParams(dp(54), dp(48)));
        String[][] toolDefs = {{"list", "الفهرس"}, {"sun", "السطوع"},
                {"moon", "الوضع الليلي"}, {"share", "مشاركة"},
                {"bookmark", "حفظ"}};
        for (int i = 0; i < toolDefs.length; i++) {
            final int idx = i;
            LinearLayout cell = circleAction(toolDefs[i][0], toolDefs[i][1],
                    idx == 2 && bgIdx == 0, view -> {
                if (idx == 0) {
                    sc.post(() -> sc.smoothScrollTo(0, bmHead.getTop()));
                } else if (idx == 1) {
                    int next = (bgIdx + 1) % 4;
                    prefs.edit().putInt("reading_bg", next).apply();
                    showReading(p, v);
                } else if (idx == 2) {
                    prefs.edit().putInt("reading_bg", bgIdx == 0 ? 1 : 0).apply();
                    showReading(p, v);
                } else if (idx == 3) {
                    shareText(v.title, sumBody.getText().toString());
                } else {
                    prefs.edit().putString("note_" + v.ytId,
                            noteInput.getText().toString().trim()).apply();
                    Toast.makeText(this, "اتحفظت ملاحظتك", Toast.LENGTH_SHORT).show();
                }
            });
            tools.addView(cell, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        toolbar.addView(tools);
        // font slider + bg colour dots (mockup second row)
        LinearLayout sliderRow = new LinearLayout(this);
        sliderRow.setOrientation(LinearLayout.HORIZONTAL);
        sliderRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sliderRow.setGravity(Gravity.CENTER_VERTICAL);
        sliderRow.setPadding(0, dp(8), 0, 0);
        sliderRow.addView(tv("−", 18, MUTED, true));
        SeekBar fontSeek = new SeekBar(this);
        fontSeek.setMax(3);
        fontSeek.setProgress(fontIdx);
        try {
            fontSeek.getProgressDrawable().setColorFilter(GOLD,
                    android.graphics.PorterDuff.Mode.SRC_IN);
            fontSeek.getThumb().setColorFilter(GOLD,
                    android.graphics.PorterDuff.Mode.SRC_IN);
        } catch (Exception ignored) {}
        fontSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int prog2, boolean fromUser) {}
            public void onStartTrackingTouch(SeekBar sb) {}
            public void onStopTrackingTouch(SeekBar sb) {
                prefs.edit().putInt("reading_font", sb.getProgress()).apply();
                showReading(p, v);
            }
        });
        LinearLayout.LayoutParams fsLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        fsLp.setMarginStart(dp(8)); fsLp.setMarginEnd(dp(14));
        sliderRow.addView(fontSeek, fsLp);
        sliderRow.addView(tv("+", 18, GOLD, true));
        int[] dotColors = {Color.parseColor("#3A2412"),
                Color.parseColor("#F7ECD2"), Color.parseColor("#44553A"),
                Color.parseColor("#2E4A6B")};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            FrameLayout dot = new FrameLayout(this);
            dot.setBackground(rounded(dotColors[i],
                    bgIdx == i ? GOLD : BORDER, bgIdx == i ? 2 : 1, 999));
            dot.setClickable(true); dot.setForeground(ripple());
            dot.setContentDescription("لون خلفية القراءة " + (i + 1));
            if (bgIdx == i) {
                IconView ck = new IconView("check", GOLD);
                FrameLayout.LayoutParams ckLp = new FrameLayout.LayoutParams(dp(20), dp(20));
                ckLp.gravity = Gravity.CENTER; dot.addView(ck, ckLp);
            }
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(38), dp(38));
            dotLp.setMarginStart(dp(8)); dot.setLayoutParams(dotLp);
            dot.setOnClickListener(view -> {
                prefs.edit().putInt("reading_bg", idx).apply();
                showReading(p, v);
            });
            sliderRow.addView(dot);
        }
        toolbar.addView(sliderRow);
        root.addView(toolbar);
        setScreen(withBottomNav(root, 0));
    }

    void loadData() {
        playlists.clear();
        try {
            InputStream in = getAssets().open("data.json");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            JSONArray arr = new JSONArray(out.toString("UTF-8"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject p = arr.getJSONObject(i);
                Playlist pl = new Playlist();
                pl.id = p.getInt("id"); pl.title = p.getString("title"); pl.ytId = p.optString("ytId");
                JSONArray vs = p.getJSONArray("videos");
                for (int j = 0; j < vs.length(); j++) {
                    JSONObject v = vs.getJSONObject(j);
                    Video vid = new Video();
                    vid.position = v.getInt("position");
                    vid.ytId = v.getString("ytVideoId");
                    vid.title = v.getString("title");
                    vid.durationSecs = v.optInt("durationSecs");
                    vid.doneDefault = v.optBoolean("done");
                    pl.videos.add(vid);
                }
                playlists.add(pl);
            }
        } catch (Exception e) {
            Toast.makeText(this, "حصلت مشكلة في تحميل القوائم", Toast.LENGTH_LONG).show();
        }
        loadAddedVideos();
        applyVideoOrders();
        applyPlaylistOrder();
    }
    // ---------- v7.5: drag reorder playlists (persisted) ----------
    void applyPlaylistOrder() {
        try {
            String ord = prefs.getString("playlist_order", "");
            if (ord == null || ord.isEmpty()) return;
            final java.util.Map<Integer,Integer> rank = new HashMap<>();
            String[] parts = ord.split(",");
            for (int i = 0; i < parts.length; i++)
                rank.put(Integer.parseInt(parts[i].trim()), i);
            Collections.sort(playlists, (a, b) -> Integer.compare(
                    rank.containsKey(a.id) ? rank.get(a.id) : 1000 + a.id,
                    rank.containsKey(b.id) ? rank.get(b.id) : 1000 + b.id));
        } catch (Exception ignored) {}
    }
    void savePlaylistOrder() {
        StringBuilder sb = new StringBuilder();
        for (Playlist pl : playlists) {
            if (sb.length() > 0) sb.append(',');
            sb.append(pl.id);
        }
        // manual order is the default sort, so it shows everywhere
        prefs.edit().putString("playlist_order", sb.toString())
                .putInt("sort_mode", 0).apply();
    }
    // ---------- v8.7: drag reorder videos inside a playlist ----------
    // Order is stored per playlist as video positions; done keys,
    // positions and resume places are untouched, only list order.
    void applyVideoOrders() {
        try {
            for (Playlist pl : playlists) {
                String ord = prefs.getString("video_order_" + pl.id, "");
                if (ord == null || ord.isEmpty()) continue;
                final java.util.Map<Integer,Integer> rank = new HashMap<>();
                String[] parts = ord.split(",");
                for (int i = 0; i < parts.length; i++)
                    rank.put(Integer.parseInt(parts[i].trim()), i);
                Collections.sort(pl.videos, (a, b) -> Integer.compare(
                        rank.containsKey(a.position) ? rank.get(a.position)
                                : 10000 + a.position,
                        rank.containsKey(b.position) ? rank.get(b.position)
                                : 10000 + b.position));
            }
        } catch (Exception ignored) {}
    }
    void saveVideoOrder(Playlist pl) {
        StringBuilder sb = new StringBuilder();
        for (Video v : pl.videos) {
            if (sb.length() > 0) sb.append(',');
            sb.append(v.position);
        }
        prefs.edit().putString("video_order_" + pl.id, sb.toString())
                .putInt("vid_sort", 0).apply();
    }
    void showReorderVideos(final Playlist p) {
        rememberScreen("playlist", p.id);
        screen = 4; currentPlaylist = p; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        col.addView(pageTitle86("ترتيب الفيديوهات", p.title,
                v -> showPlaylist(p), "list", "رتّب قوائمك",
                v -> showReorderPlaylists()));
        LinearLayout hint = new LinearLayout(this);
        hint.setOrientation(LinearLayout.HORIZONTAL);
        hint.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hint.setGravity(Gravity.CENTER_VERTICAL);
        hint.setBackground(rounded(CARD, BORDER, 1, 20));
        hint.setElevation(dp(4));
        hint.setPadding(dp(16), dp(14), dp(16), dp(14));
        FrameLayout hintIcon = iconBadge("list", 56, 30, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(dp(56), dp(56));
        hiLp.setMarginEnd(dp(14)); hintIcon.setLayoutParams(hiLp);
        hint.addView(hintIcon);
        LinearLayout hintTexts = new LinearLayout(this);
        hintTexts.setOrientation(LinearLayout.VERTICAL);
        hintTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hintTexts.addView(tv("اسحب الفيديو لمكانه", 18, TEXT, true));
        TextView hintSub = tv("امسك المقبض الدهبي واسحب لفوق أو لتحت، "
                + "والترتيب بيتحفظ لوحده وبيبان في القائمة على طول",
                13.5f, MUTED, false);
        hintSub.setPadding(0, dp(3), 0, dp(8));
        hintTexts.addView(hintSub);
        TextView editChip = metaPill("✓ وضع التعديل", true);
        LinearLayout.LayoutParams ecLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        editChip.setLayoutParams(ecLp);
        hintTexts.addView(editChip);
        hint.addView(hintTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.bottomMargin = dp(14); hint.setLayoutParams(hintLp);
        col.addView(hint);
        final LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listBox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(listBox);
        final java.util.List<View> rows = new ArrayList<>();
        final java.util.List<TextView> posChips = new ArrayList<>();
        for (int vi = 0; vi < p.videos.size(); vi++) {
            final Video vid = p.videos.get(vi);
            final boolean done = isDone(p, vid);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(CARD, BORDER, 1, 20));
            row.setElevation(dp(5));
            row.setPadding(dp(10), dp(10), dp(10), dp(10));
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(98));
            rLp.bottomMargin = dp(10); row.setLayoutParams(rLp);
            row.setTag(vid);
            LinearLayout handle = new LinearLayout(this);
            handle.setOrientation(LinearLayout.VERTICAL);
            handle.setGravity(Gravity.CENTER);
            handle.setContentDescription("اسحب لترتيب " + vid.title);
            for (int d = 0; d < 5; d++) {
                View dot = new View(this);
                dot.setBackground(rounded(GOLD, GOLD, 0, 999));
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(6), dp(6));
                dotLp.topMargin = dp(3); dotLp.bottomMargin = dp(3);
                handle.addView(dot, dotLp);
            }
            LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(30),
                    ViewGroup.LayoutParams.MATCH_PARENT);
            hLp.setMarginEnd(dp(6)); handle.setLayoutParams(hLp);
            row.addView(handle);
            FrameLayout tw = thumbBox86(vid.ytId, 78, 78, 14);
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(78), dp(78));
            twLp.setMarginEnd(dp(12)); tw.setLayoutParams(twLp);
            row.addView(tw);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView t = tv(vid.title, 16, done ? MUTED : TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(t);
            TextView meta = tv(fmtDur(vid.durationSecs)
                    + (done ? " · خلصته ✓" : " · لسه ما خلصش"),
                    13, MUTED, false);
            meta.setPadding(0, dp(4), 0, dp(8));
            texts.addView(meta);
            TextView posChip = metaPill("⇅ الموضع " + (vi + 1), false);
            LinearLayout.LayoutParams pcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            posChip.setLayoutParams(pcLp);
            texts.addView(posChip);
            posChips.add(posChip);
            row.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            FrameLayout play = goldPlayCircle(52);
            play.setClickable(true); play.setForeground(ripple());
            play.setContentDescription("شغّل " + vid.title);
            LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(dp(52), dp(52));
            playLp.setMarginStart(dp(8)); play.setLayoutParams(playLp);
            play.setOnClickListener(v -> showPlayer(p, vid));
            row.addView(play);
            final float[] startY = new float[1];
            final float[] startTrans = new float[1];
            View.OnTouchListener drag = (view, event) -> {
                int idx = rows.indexOf(row);
                if (idx < 0) return false;
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    startY[0] = event.getRawY();
                    startTrans[0] = row.getTranslationY();
                    row.setElevation(dp(18));
                    row.setScaleX(1.02f); row.setScaleY(1.02f);
                    row.setBackground(rounded(CARD_NEXT, GOLD, 2, 20));
                    posChips.get(idx).setText("جارِ السحب · الموضع " + (idx + 1));
                    view.performHapticFeedback(
                            android.view.HapticFeedbackConstants.LONG_PRESS);
                    try { if (row.getParent() != null)
                        row.getParent().requestDisallowInterceptTouchEvent(true);
                    } catch (Exception ignored) {}
                    return true;
                } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    float dy = event.getRawY() - startY[0];
                    row.setTranslationY(startTrans[0] + dy);
                    int rowH = dp(108);
                    int target = Math.max(0, Math.min(rows.size() - 1,
                            idx + Math.round((startTrans[0] + dy) / rowH)));
                    if (target != idx) {
                        Video moved = p.videos.remove(idx);
                        p.videos.add(target, moved);
                        rows.remove(idx); rows.add(target, row);
                        TextView movedChip = posChips.remove(idx);
                        posChips.add(target, movedChip);
                        listBox.removeView(row);
                        listBox.addView(row, target);
                        startY[0] = event.getRawY();
                        startTrans[0] = 0;
                        row.setTranslationY(0);
                        for (int i = 0; i < posChips.size(); i++)
                            posChips.get(i).setText(i == target
                                    ? "جارِ السحب · الموضع " + (i + 1)
                                    : "⇅ الموضع " + (i + 1));
                        saveVideoOrder(p);
                        view.performHapticFeedback(
                                android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    }
                    return true;
                } else if (event.getAction() == MotionEvent.ACTION_UP
                        || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    row.setTranslationY(0);
                    row.setElevation(dp(5));
                    row.setScaleX(1f); row.setScaleY(1f);
                    row.setBackground(rounded(CARD, BORDER, 1, 20));
                    int now = rows.indexOf(row);
                    for (int i = 0; i < posChips.size(); i++)
                        posChips.get(i).setText("⇅ الموضع " + (i + 1));
                    saveVideoOrder(p);
                    Toast.makeText(this, "تم النقل إلى الموضع " + (now + 1)
                            + " واتحفظ ترتيب الفيديوهات", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            };
            handle.setOnTouchListener(drag);
            rows.add(row);
            listBox.addView(row);
        }
        Button save = goldButton("✓  حفظ الترتيب ورجوع للقائمة");
        save.setTextSize(17);
        save.setOnClickListener(v -> {
            saveVideoOrder(p);
            Toast.makeText(this, "اتحفظ ترتيب الفيديوهات", Toast.LENGTH_SHORT).show();
            showPlaylist(p);
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60));
        saveLp.topMargin = dp(6); saveLp.bottomMargin = dp(12);
        save.setLayoutParams(saveLp);
        col.addView(save);
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(6), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 1));
    }
    void showReorderPlaylists() {
        rememberScreen("reorder", -1);
        screen = 4; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        int total = 0, done = 0; long remainSecs = 0;
        for (Playlist pl : playlists) {
            total += pl.videos.size(); done += doneCount(pl);
            for (Video v : pl.videos) if (!isDone(pl, v)) remainSecs += v.durationSecs;
        }
        col.addView(pageTitle86("قوائم التشغيل", "ترتيب مخصص",
                v -> showPlaylists(), "search", "ابحث في قوائمك",
                v -> showSearchPage()));
        // instruction card (mockup)
        LinearLayout hint = new LinearLayout(this);
        hint.setOrientation(LinearLayout.HORIZONTAL);
        hint.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hint.setGravity(Gravity.CENTER_VERTICAL);
        hint.setBackground(rounded(CARD, BORDER, 1, 20));
        hint.setElevation(dp(4));
        hint.setPadding(dp(16), dp(14), dp(16), dp(14));
        FrameLayout hintIcon = iconBadge("list", 56, 30, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(dp(56), dp(56));
        hiLp.setMarginEnd(dp(14)); hintIcon.setLayoutParams(hiLp);
        hint.addView(hintIcon);
        LinearLayout hintTexts = new LinearLayout(this);
        hintTexts.setOrientation(LinearLayout.VERTICAL);
        hintTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hintTexts.addView(tv("اسحب لإعادة الترتيب", 18, TEXT, true));
        TextView hintSub = tv("اضغط مطولًا على المقبض ثم اسحب القائمة للموضع المطلوب",
                13.5f, MUTED, false);
        hintSub.setPadding(0, dp(3), 0, dp(8));
        hintTexts.addView(hintSub);
        TextView editChip = metaPill("✓ وضع التعديل", true);
        LinearLayout.LayoutParams ecLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        editChip.setLayoutParams(ecLp);
        hintTexts.addView(editChip);
        hint.addView(hintTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.bottomMargin = dp(14); hint.setLayoutParams(hintLp);
        col.addView(hint);
        col.addView(mockStatStrip(new String[][]{
                {playlists.size() + " قوائم", "قائمة تشغيل"},
                {total + " فيديو", "كل الفيديوهات"},
                {fmtRemain(remainSecs), "إجمالي المتبقي"}}));
        final LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listBox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(listBox);
        final java.util.List<View> rows = new ArrayList<>();
        final java.util.List<TextView> posChips = new ArrayList<>();
        for (int pi = 0; pi < playlists.size(); pi++) {
            final Playlist pl = playlists.get(pi);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(CARD, BORDER, 1, 20));
            row.setElevation(dp(5));
            row.setPadding(dp(10), dp(10), dp(10), dp(10));
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(98));
            rLp.bottomMargin = dp(10); row.setLayoutParams(rLp);
            row.setTag(pl);
            // drag dots handle (mockup far edge)
            LinearLayout handle = new LinearLayout(this);
            handle.setOrientation(LinearLayout.VERTICAL);
            handle.setGravity(Gravity.CENTER);
            handle.setContentDescription("اسحب لترتيب " + pl.title);
            for (int d = 0; d < 5; d++) {
                View dot = new View(this);
                dot.setBackground(rounded(GOLD, GOLD, 0, 999));
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(6), dp(6));
                dotLp.topMargin = dp(3); dotLp.bottomMargin = dp(3);
                handle.addView(dot, dotLp);
            }
            LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(30),
                    ViewGroup.LayoutParams.MATCH_PARENT);
            hLp.setMarginEnd(dp(6)); handle.setLayoutParams(hLp);
            row.addView(handle);
            FrameLayout tw = thumbBox86(pl.videos.isEmpty() ? ""
                    : pl.videos.get(0).ytId, 78, 78, 14);
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(78), dp(78));
            twLp.setMarginEnd(dp(12)); tw.setLayoutParams(twLp);
            row.addView(tw);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView t = tv(pl.title, 17, TEXT, true);
            t.setMaxLines(1); t.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(t);
            long plSecs = 0;
            for (Video v : pl.videos) plSecs += v.durationSecs;
            TextView meta = tv(pl.videos.size() + " فيديو · " + fmtRemain(plSecs)
                    + " · خلصت " + doneCount(pl), 13, MUTED, false);
            meta.setPadding(0, dp(4), 0, dp(8));
            texts.addView(meta);
            TextView posChip = metaPill("⇅ الموضع " + (pi + 1), false);
            LinearLayout.LayoutParams pcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            posChip.setLayoutParams(pcLp);
            texts.addView(posChip);
            posChips.add(posChip);
            row.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout dots = mockDotsMenu(new String[]{"افتح القائمة",
                    isPinned(pl) ? "شيل التثبيت من فوق" : "ثبّت فوق",
                    "شغّل الفيديو التالي"}, w -> {
                if (w == 0) showPlaylist(pl);
                else if (w == 1) togglePin(pl, () -> showReorderPlaylists());
                else {
                    Video nx = nextVideo(pl);
                    if (nx != null) showPlayer(pl, nx);
                    else Toast.makeText(this, "القائمة دي خلصت كلها",
                            Toast.LENGTH_SHORT).show();
                }
            });
            row.addView(dots, new LinearLayout.LayoutParams(dp(42), dp(42)));
            FrameLayout play = goldPlayCircle(52);
            play.setClickable(true); play.setForeground(ripple());
            play.setContentDescription("شغّل التالي من " + pl.title);
            LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(dp(52), dp(52));
            playLp.setMarginStart(dp(8)); play.setLayoutParams(playLp);
            play.setOnClickListener(v -> {
                Video nx = nextVideo(pl);
                if (nx != null) showPlayer(pl, nx);
                else showPlaylist(pl);
            });
            row.addView(play);
            final float[] startY = new float[1];
            final float[] startTrans = new float[1];
            View.OnTouchListener drag = (view, event) -> {
                int idx = rows.indexOf(row);
                if (idx < 0) return false;
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    startY[0] = event.getRawY();
                    startTrans[0] = row.getTranslationY();
                    row.setElevation(dp(18));
                    row.setScaleX(1.02f); row.setScaleY(1.02f);
                    row.setBackground(rounded(CARD_NEXT, GOLD, 2, 20));
                    posChips.get(idx).setText("جارِ السحب · الموضع " + (idx + 1));
                    view.performHapticFeedback(
                            android.view.HapticFeedbackConstants.LONG_PRESS);
                    try { if (row.getParent() != null)
                        row.getParent().requestDisallowInterceptTouchEvent(true);
                    } catch (Exception ignored) {}
                    return true;
                } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    float dy = event.getRawY() - startY[0];
                    row.setTranslationY(startTrans[0] + dy);
                    int rowH = dp(108);
                    int target = Math.max(0, Math.min(rows.size() - 1,
                            idx + Math.round((startTrans[0] + dy) / rowH)));
                    if (target != idx) {
                        Playlist moved = playlists.remove(idx);
                        playlists.add(target, moved);
                        rows.remove(idx); rows.add(target, row);
                        TextView movedChip = posChips.remove(idx);
                        posChips.add(target, movedChip);
                        listBox.removeView(row);
                        listBox.addView(row, target);
                        startY[0] = event.getRawY();
                        startTrans[0] = 0;
                        row.setTranslationY(0);
                        for (int i = 0; i < posChips.size(); i++)
                            posChips.get(i).setText(i == target
                                    ? "جارِ السحب · الموضع " + (i + 1)
                                    : "⇅ الموضع " + (i + 1));
                        savePlaylistOrder();
                        view.performHapticFeedback(
                                android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    }
                    return true;
                } else if (event.getAction() == MotionEvent.ACTION_UP
                        || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    row.setTranslationY(0);
                    row.setElevation(dp(5));
                    row.setScaleX(1f); row.setScaleY(1f);
                    row.setBackground(rounded(CARD, BORDER, 1, 20));
                    int now = rows.indexOf(row);
                    for (int i = 0; i < posChips.size(); i++)
                        posChips.get(i).setText("⇅ الموضع " + (i + 1));
                    savePlaylistOrder();
                    Toast.makeText(this, "تم النقل إلى الموضع " + (now + 1)
                            + " واتحفظ ترتيب قوائمك", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            };
            handle.setOnTouchListener(drag);
            rows.add(row);
            listBox.addView(row);
        }
        // bottom: save order + add new (mockup)
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        Button save = goldButton("✓  حفظ الترتيب");
        save.setTextSize(17);
        save.setOnClickListener(v -> {
            savePlaylistOrder();
            Toast.makeText(this, "اتحفظ ترتيب قوائمك", Toast.LENGTH_SHORT).show();
            showPlaylists();
        });
        bottom.addView(save, new LinearLayout.LayoutParams(0, dp(60), 1f));
        LinearLayout addBox = new LinearLayout(this);
        addBox.setOrientation(LinearLayout.VERTICAL);
        addBox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        addBox.setGravity(Gravity.CENTER_HORIZONTAL);
        addBox.setClickable(true); addBox.setForeground(ripple());
        FrameLayout addBtn = iconBadge("plus", 52, 26, GOLD, CARD, 16);
        addBox.addView(addBtn, new LinearLayout.LayoutParams(dp(52), dp(52)));
        TextView addLab = tv("إضافة جديدة", 12.5f, MUTED, false);
        addLab.setGravity(Gravity.CENTER);
        addLab.setPadding(0, dp(4), 0, 0);
        addBox.addView(addLab);
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        addLp.setMarginStart(dp(14)); addBox.setLayoutParams(addLp);
        addBox.setOnClickListener(v -> showAddByLink());
        bottom.addView(addBox);
        LinearLayout.LayoutParams botLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        botLp.topMargin = dp(6); botLp.bottomMargin = dp(12);
        bottom.setLayoutParams(botLp);
        col.addView(bottom);
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(6), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 1));
    }
    void loadAddedVideos() {
        try {
            JSONArray arr = new JSONArray(prefs.getString("added_videos", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                for (Playlist pl : playlists) if (pl.id == o.optInt("playlistId")) {
                    Video vid = new Video();
                    vid.position = o.optInt("position");
                    vid.ytId = o.optString("ytId");
                    vid.title = o.optString("title");
                    vid.durationSecs = o.optInt("durationSecs");
                    vid.added = true;
                    boolean exists = false;
                    for (Video x : pl.videos) if (x.ytId.equals(vid.ytId)) exists = true;
                    if (!exists && !vid.ytId.isEmpty()) pl.videos.add(vid);
                }
            }
        } catch (Exception ignored) {}
    }
    void saveAddedVideos() {
        try {
            JSONArray arr = new JSONArray();
            for (Playlist pl : playlists) for (Video v : pl.videos) if (v.added) {
                JSONObject o = new JSONObject();
                o.put("playlistId", pl.id); o.put("position", v.position);
                o.put("ytId", v.ytId); o.put("title", v.title);
                o.put("durationSecs", v.durationSecs);
                arr.put(o);
            }
            prefs.edit().putString("added_videos", arr.toString()).apply();
        } catch (Exception ignored) {}
    }
    String noteOf(Video v) { return prefs.getString("note_" + v.ytId, ""); }

    boolean isDone(Playlist p, Video v) {
        return prefs.getBoolean(p.id + "_" + v.position, v.doneDefault);
    }
    // v8.7: celebrate a newly earned badge once, with a designed
    // dialog + haptic. Already-earned badges never re-celebrate.
    java.util.Set<String> earnedBadgeTitles() {
        java.util.Set<String> out = new HashSet<>();
        try {
            for (String[] b : allBadges())
                if ("1".equals(b[3])) out.add(b[1]);
        } catch (Exception ignored) {}
        return out;
    }
    void celebrateNewBadges(java.util.Set<String> before) {
        try {
            java.util.Set<String> celebrated = new HashSet<>(
                    prefs.getStringSet("celebrated_badges",
                            new HashSet<String>()));
            String[] fresh = null;
            for (String[] b : allBadges()) {
                if ("1".equals(b[3]) && !before.contains(b[1])
                        && !celebrated.contains(b[1])) { fresh = b; break; }
            }
            // record every currently earned badge as seen, so an old
            // badge (e.g. خلصت 10 فيديو) never pops up later
            for (String t : earnedBadgeTitles()) celebrated.add(t);
            prefs.edit().putStringSet("celebrated_badges", celebrated).apply();
            if (fresh == null) return;
            final String[] badge = fresh;
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            box.setGravity(Gravity.CENTER_HORIZONTAL);
            box.setBackground(rounded(CARD, GOLD, 2, 24));
            box.setPadding(dp(22), dp(24), dp(22), dp(18));
            FrameLayout circ = iconBadge(badge[0], 84, 44, ON_GOLD, GOLD, 999);
            circ.setBackground(goldGradient(999));
            circ.setElevation(dp(8));
            box.addView(circ, new LinearLayout.LayoutParams(dp(84), dp(84)));
            TextView head = centerTv("شارة جديدة يا بطل! 🎉", 22, GOLD, true);
            head.setPadding(0, dp(14), 0, dp(4));
            box.addView(head);
            box.addView(centerTv(badge[1], 19, TEXT, true));
            TextView sub = centerTv(badge[2] + " · مستواك " + levelOf()
                    + " · " + pointsTotal() + " نقطة", 14, MUTED, false);
            sub.setPadding(0, dp(6), 0, dp(14));
            box.addView(sub);
            Button ok = goldButton("برافو عليّا، كمّل");
            box.addView(ok, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
            Button see = chipButton("شوف إنجازاتي");
            LinearLayout.LayoutParams seeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
            seeLp.topMargin = dp(10); see.setLayoutParams(seeLp);
            box.addView(see);
            AlertDialog dlg = new AlertDialog.Builder(this)
                    .setView(box).create();
            try {
                if (dlg.getWindow() != null)
                    dlg.getWindow().setBackgroundDrawable(
                            new android.graphics.drawable.ColorDrawable(
                                    Color.TRANSPARENT));
            } catch (Exception ignored) {}
            ok.setOnClickListener(v -> dlg.dismiss());
            see.setOnClickListener(v -> { dlg.dismiss(); showAchievements(); });
            dlg.show();
            box.setScaleX(0.85f); box.setScaleY(0.85f); box.setAlpha(0f);
            box.animate().scaleX(1f).scaleY(1f).alpha(1f)
                    .setDuration(320).start();
            circ.animate().rotationBy(360f).setDuration(650).start();
            try {
                box.performHapticFeedback(Build.VERSION.SDK_INT >= 30
                        ? android.view.HapticFeedbackConstants.CONFIRM
                        : android.view.HapticFeedbackConstants.LONG_PRESS);
            } catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }
    void setDone(Playlist p, Video v, boolean done) {
        final java.util.Set<String> badgesBefore =
                done ? earnedBadgeTitles() : null;
        SharedPreferences.Editor ed = prefs.edit()
                .putBoolean(p.id + "_" + v.position, done);
        if (done) ed.putInt("doneat_" + p.id + "_" + v.position,
                dayNum(System.currentTimeMillis()));
        ed.apply();
        if (done) recordGoalDay();
        refreshWidget();
        if (done) {
            int left = p.videos.size() - doneCount(p);
            if (left > 0 && left <= 3)
                Toast.makeText(this, "قربت تخلص قائمة " + p.title + "، فاضل لك " + left + " فيديو بس", Toast.LENGTH_LONG).show();
            else if (left == 0)
                Toast.makeText(this, "كملت قائمة " + p.title + " كلها، برافو عليك!", Toast.LENGTH_LONG).show();
            if (badgesBefore != null)
                mainHandler.postDelayed(
                        () -> celebrateNewBadges(badgesBefore), 350);
        }
    }
    int dayNum(long t){ java.util.Calendar c=java.util.Calendar.getInstance(); c.setTimeInMillis(t);
        return c.get(java.util.Calendar.YEAR)*10000+(c.get(java.util.Calendar.MONTH)+1)*100+c.get(java.util.Calendar.DAY_OF_MONTH); }
    int dailyGoalTarget(){
        return Math.max(1, Math.min(7, prefs.getInt("daily_goal_target", 1)));
    }
    int finishedOnDay(int dn){
        int n=0;
        for(Playlist pl:playlists) for(Video v:pl.videos)
            if(isDone(pl,v) && prefs.getInt("doneat_"+pl.id+"_"+v.position,0)==dn) n++;
        return n;
    }
    int finishedToday(){ return finishedOnDay(dayNum(System.currentTimeMillis())); }
    void recordGoalDay(){
        if(finishedToday() < dailyGoalTarget()) return;
        int today=dayNum(System.currentTimeMillis());
        int last=prefs.getInt("goal_last_day",0);
        if(last==today) return;
        int yest=dayNum(System.currentTimeMillis()-86400000L);
        int streak=(last==yest)?prefs.getInt("goal_streak",0)+1:1;
        String days = prefs.getString("goal_days", "");
        if (!("," + days + ",").contains("," + today + ","))
            days = days.isEmpty() ? "" + today : days + "," + today;
        prefs.edit().putInt("goal_last_day",today).putInt("goal_streak",streak)
                .putString("goal_days", days).apply();
    }
    int displayStreak(){
        int last=prefs.getInt("goal_last_day",0);
        int today=dayNum(System.currentTimeMillis());
        int yest=dayNum(System.currentTimeMillis()-86400000L);
        return (last==today||last==yest)?prefs.getInt("goal_streak",0):0;
    }
    boolean goalDoneToday(){ return finishedToday() >= dailyGoalTarget(); }
    String goalText(){
        int st=displayStreak();
        return "هدفك اليومي: " + dailyGoalTarget() + " فيديو في اليوم\n"
            +(goalDoneToday()?"✓ خلصت هدف النهاردة، برافو عليك"
                :"خلصت " + finishedToday() + " من " + dailyGoalTarget() + " النهاردة")
            +" · سلسلة أيامك: "+st+" يوم";
    }
    int challengeDone(){
        java.util.Calendar c=java.util.Calendar.getInstance();
        c.set(java.util.Calendar.HOUR_OF_DAY,0); c.set(java.util.Calendar.MINUTE,0);
        c.set(java.util.Calendar.SECOND,0); c.set(java.util.Calendar.MILLISECOND,0);
        int dow=c.get(java.util.Calendar.DAY_OF_WEEK);
        int back=(dow==java.util.Calendar.SUNDAY)?6:dow-java.util.Calendar.MONDAY;
        c.add(java.util.Calendar.DAY_OF_YEAR,-back);
        int start=dayNum(c.getTimeInMillis());
        int n=0;
        for(Playlist pl:playlists) for(Video v:pl.videos){
            int da=prefs.getInt("doneat_"+pl.id+"_"+v.position,0);
            if(da>=start && isDone(pl,v)) n++;
        }
        return n;
    }
    String challengeText(){
        int n=challengeDone();
        return "تحدي الأسبوع: خلّص 5 فيديوهات\n"
            +(n>=5?"✓ كسبت تحدي الأسبوع، برافو عليك!":"خلصت "+n+" من 5 · فاضل لك "+(5-n))
            +" · بيتصفر كل يوم اتنين";
    }
    LinearLayout challengeCard(){
        int n=challengeDone();
        LinearLayout card=designedCard();
        card.addView(cardHeader("target","تحدي الأسبوع",
            n>=5?"كسبت تحدي الأسبوع، برافو عليك!":"خلّص 5 فيديوهات · بيتصفر كل يوم اتنين"));
        LinearLayout dots=new LinearLayout(this);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        dots.setGravity(Gravity.CENTER_VERTICAL);
        dots.setPadding(0,dp(6),0,dp(4));
        for(int i=0;i<5;i++){
            FrameLayout dot=new FrameLayout(this);
            dot.setBackground(i<n?goldGradient(999):rounded(CHIP_BG,BORDER,1,999));
            dot.setElevation(dp(3));
            if(i<n){
                IconView iv=new IconView("check",ON_GOLD);
                FrameLayout.LayoutParams ivLp=new FrameLayout.LayoutParams(dp(24),dp(24));
                ivLp.gravity=Gravity.CENTER; dot.addView(iv,ivLp);
            } else {
                TextView num=tv(""+(i+1),16,MUTED,true);
                num.setGravity(Gravity.CENTER);
                num.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                num.setIncludeFontPadding(false);
                FrameLayout.LayoutParams nLp=new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                nLp.gravity=Gravity.CENTER; dot.addView(num,nLp);
            }
            LinearLayout.LayoutParams dLp=new LinearLayout.LayoutParams(dp(46),dp(46));
            if(i>0) dLp.setMarginStart(dp(10));
            dot.setLayoutParams(dLp); dots.addView(dot);
        }
        TextView cnt=tv(n+" / 5",18,GOLD,true);
        LinearLayout.LayoutParams cLp=new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.setMarginStart(dp(14)); cnt.setLayoutParams(cLp); dots.addView(cnt);
        card.addView(dots);
        ProgressBar chBar = goldBar(5, n);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(9));
        chLp.topMargin = dp(12); card.addView(chBar, chLp);
        TextView sub=tv(n>=5?"خلصت التحدي كله الأسبوع ده":"خلصت "+n+" من 5 · فاضل لك "+(5-n),14.5f,MUTED,false);
        sub.setPadding(0,dp(8),0,0); card.addView(sub);
        return card;
    }
    LinearLayout goalCard(){
        LinearLayout card=designedCard();
        card.addView(cardHeader("target","هدفي اليومي",
            dailyGoalTarget() + " فيديو في اليوم · دوس عشان تفتحه"));
        card.addView(statRow(goalDoneToday()?"check":"target","تقدم النهاردة",
            finishedToday() + " من " + dailyGoalTarget()));
        card.addView(divider());
        card.addView(statRow("flame","سلسلة أيامك",displayStreak()+" يوم"));
        card.setClickable(true); card.setForeground(ripple());
        card.setContentDescription("افتح هدفي اليومي");
        card.setOnClickListener(v -> showDailyGoal());
        return card;
    }

    // ---------- v8.4: daily-goal page (mockup) ----------
    // Greeting + streak pill, big progress ring with real today
    // count / points / watch time, last-7-days strip, today's
    // tasks (finished today + next videos), quote, add-goal
    // button (choose 1-7 videos/day, persisted).
    void showDailyGoalPicker() {
        String[] items = new String[7];
        for (int i = 0; i < 7; i++)
            items[i] = (i + 1) + (i == 0 ? " فيديو في اليوم" : " فيديوهات في اليوم")
                    + (dailyGoalTarget() == i + 1 ? "  ✓" : "");
        new AlertDialog.Builder(this)
                .setTitle("هدفك اليومي كام فيديو؟")
                .setItems(items, (d, which) -> {
                    prefs.edit().putInt("daily_goal_target", which + 1).apply();
                    recordGoalDay();
                    Toast.makeText(this, "هدفك اليومي بقى " + (which + 1)
                            + " فيديو في اليوم", Toast.LENGTH_SHORT).show();
                    showDailyGoal();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    void showDailyGoal() {
        rememberScreen("dailygoal", -1);
        screen = 4; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(24));
        int target = dailyGoalTarget();
        int todayDone = finishedToday();
        int pct = Math.min(100, todayDone * 100 / target);
        int streak = displayStreak();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int hour = cal.get(java.util.Calendar.HOUR_OF_DAY);
        String[] dayNames = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء",
                "الخميس", "الجمعة", "السبت"};
        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو",
                "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        String dateText = dayNames[cal.get(java.util.Calendar.DAY_OF_WEEK) - 1]
                + "، " + cal.get(java.util.Calendar.DAY_OF_MONTH) + " "
                + monthNames[cal.get(java.util.Calendar.MONTH)] + " "
                + cal.get(java.util.Calendar.YEAR);

        // top: back + avatar + greeting (right), bell (left)
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        topLp.bottomMargin = dp(14); top.setLayoutParams(topLp);
        FrameLayout backBtn = iconBadge("chevron", 46, 24, GOLD, CARD, 999);
        backBtn.setForeground(ripple()); backBtn.setClickable(true);
        backBtn.setContentDescription("رجوع");
        backBtn.setOnClickListener(v -> showHome());
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(46), dp(46));
        backLp.setMarginEnd(dp(12)); top.addView(backBtn, backLp);
        TextView avatar = centerTv("س", 24, GOLD, true);
        avatar.setBackground(rounded(CARD, GOLD, 2, 999));
        avatar.setElevation(dp(6)); avatar.setPadding(0, 0, 0, dp(3));
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(56), dp(56));
        avLp.setMarginEnd(dp(12)); top.addView(avatar, avLp);
        LinearLayout greetTexts = new LinearLayout(this);
        greetTexts.setOrientation(LinearLayout.VERTICAL);
        greetTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        greetTexts.addView(tv(hour < 12 ? "صباح الخير،" : "مساء الخير،", 14, MUTED, false));
        TextView greetName = tv("سعد", 26, TEXT, true);
        greetName.setIncludeFontPadding(false);
        greetTexts.addView(greetName);
        top.addView(greetTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout bellBtn = iconBadge("bell", 48, 24, GOLD, CARD, 999);
        bellBtn.setForeground(ripple()); bellBtn.setClickable(true);
        bellBtn.setContentDescription("التنبيهات");
        bellBtn.setOnClickListener(v -> Toast.makeText(this,
                prefs.getBoolean("reminder_on", false)
                        ? "التذكير اليومي شغال" : "التذكير اليومي واقف، شغّله من الإعدادات",
                Toast.LENGTH_SHORT).show());
        top.addView(bellBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        col.addView(top);

        // title + streak pill, date under title
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titleTexts = new LinearLayout(this);
        titleTexts.setOrientation(LinearLayout.VERTICAL);
        titleTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView title = tv("هدفي اليومي", 32, TEXT, true);
        title.setIncludeFontPadding(false);
        titleTexts.addView(title);
        titleTexts.addView(ornamentDivider());
        LinearLayout dateRow = new LinearLayout(this);
        dateRow.setOrientation(LinearLayout.HORIZONTAL);
        dateRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        dateRow.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout calBadge = iconBadge("calendar", 30, 17, GOLD, CHIP_BG, 9);
        LinearLayout.LayoutParams calLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        calLp.setMarginEnd(dp(8)); dateRow.addView(calBadge, calLp);
        dateRow.addView(tv(dateText, 14.5f, MUTED, false));
        titleTexts.addView(dateRow);
        titleRow.addView(titleTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout streakPill = new LinearLayout(this);
        streakPill.setOrientation(LinearLayout.HORIZONTAL);
        streakPill.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        streakPill.setGravity(Gravity.CENTER_VERTICAL);
        streakPill.setBackground(rounded(CHIP_BG, GOLD, 1, 18));
        streakPill.setElevation(dp(5));
        streakPill.setPadding(dp(14), dp(10), dp(14), dp(10));
        IconView flame = new IconView("flame", GOLD);
        LinearLayout.LayoutParams flLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        flLp.setMarginEnd(dp(9)); streakPill.addView(flame, flLp);
        LinearLayout streakTexts = new LinearLayout(this);
        streakTexts.setOrientation(LinearLayout.VERTICAL);
        streakTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView streakBig = tv(streak + (streak == 1 ? " يوم" : " يومًا"), 19, TEXT, true);
        streakBig.setIncludeFontPadding(false);
        streakTexts.addView(streakBig);
        streakTexts.addView(tv("سلسلة الالتزام", 12, MUTED, false));
        streakPill.addView(streakTexts);
        streakPill.setForeground(ripple()); streakPill.setClickable(true);
        streakPill.setContentDescription("افتح سلسلة أيامي");
        streakPill.setOnClickListener(v -> showStreak());
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.setMarginStart(dp(12)); titleRow.addView(streakPill, spLp);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.bottomMargin = dp(16); titleRow.setLayoutParams(trLp);
        col.addView(titleRow);

        // progress card: big ring + today stats
        LinearLayout prog = new LinearLayout(this);
        prog.setOrientation(LinearLayout.HORIZONTAL);
        prog.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        prog.setGravity(Gravity.CENTER_VERTICAL);
        prog.setBackground(gradientHero());
        prog.setElevation(dp(12));
        prog.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        progLp.bottomMargin = dp(14); prog.setLayoutParams(progLp);
        FrameLayout ringWrap = new FrameLayout(this);
        RingView ring = new RingView(pct, "من هدفك");
        ringWrap.addView(ring, new FrameLayout.LayoutParams(dp(148), dp(148)));
        TextView ringSub = centerTv("أنجزت " + Math.min(todayDone, target)
                + " من " + target, 12.5f, MUTED, false);
        FrameLayout.LayoutParams rsLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rsLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        rsLp.bottomMargin = dp(24); ringWrap.addView(ringSub, rsLp);
        LinearLayout.LayoutParams rwLp = new LinearLayout.LayoutParams(dp(148), dp(148));
        rwLp.setMarginEnd(dp(16)); prog.addView(ringWrap, rwLp);
        LinearLayout progTexts = new LinearLayout(this);
        progTexts.setOrientation(LinearLayout.VERTICAL);
        progTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        progTexts.addView(tv("تقدم اليوم", 22, TEXT, true));
        TextView progMsg = tv(goalDoneToday()
                ? "أتممت هدفك اليوم بنجاح، برافو عليك"
                : todayDone > 0
                        ? "أنت قريب من إتمام يومك بنجاح، واصل التقدم"
                        : "ابدأ بفيديو واحد وهتلاقي يومك اتحرك",
                14, MUTED, false);
        progMsg.setPadding(0, dp(5), 0, dp(14));
        progTexts.addView(progMsg);
        long watchMins = totalWatchMs() / 60000;
        String watchVal = watchMins >= 60
                ? String.format(Locale.US, "%.1f", watchMins / 60f)
                : "" + watchMins;
        String watchLab = watchMins >= 60 ? "ساعات مشاهدة" : "دقيقة مشاهدة";
        String[][] stats = {
                {"clock", watchVal, watchLab},
                {"star", "" + pointsTotal(), "نقطة ذهبية"},
                {"check", Math.min(todayDone, target) + "/" + target, "مهام منجزة"}};
        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        statsRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (int i = 0; i < stats.length; i++) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            IconView ic = new IconView(stats[i][0], GOLD);
            LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(24), dp(24));
            icLp.gravity = Gravity.CENTER_HORIZONTAL; cell.addView(ic, icLp);
            TextView val = centerTv(stats[i][1], 19, TEXT, true);
            val.setPadding(0, dp(5), 0, dp(2)); cell.addView(val);
            TextView lab = centerTv(stats[i][2], 11.5f, MUTED, false);
            lab.setMaxLines(1); lab.setEllipsize(TextUtils.TruncateAt.END);
            cell.addView(lab);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) cLp.setMarginStart(dp(6));
            statsRow.addView(cell, cLp);
        }
        progTexts.addView(statsRow);
        LinearLayout segs = new LinearLayout(this);
        segs.setOrientation(LinearLayout.HORIZONTAL);
        segs.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams segsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        segsLp.topMargin = dp(14); segs.setLayoutParams(segsLp);
        for (int i = 0; i < target; i++) {
            View seg = new View(this);
            seg.setBackground(rounded(i < todayDone ? GOLD : CHIP_BG,
                    i < todayDone ? GOLD : BORDER, 1, 999));
            LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(0, dp(6), 1f);
            if (i > 0) segLp.setMarginStart(dp(6));
            segs.addView(seg, segLp);
        }
        progTexts.addView(segs);
        prog.addView(progTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(prog);

        // last 7 days strip (oldest right -> today left, today gold)
        LinearLayout week = new LinearLayout(this);
        week.setOrientation(LinearLayout.HORIZONTAL);
        week.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        week.setBackground(rounded(CARD, BORDER, 1, 22));
        week.setElevation(dp(6));
        week.setPadding(dp(12), dp(14), dp(12), dp(12));
        LinearLayout.LayoutParams weekLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        weekLp.bottomMargin = dp(18); week.setLayoutParams(weekLp);
        for (int i = 6; i >= 0; i--) {
            java.util.Calendar dc = java.util.Calendar.getInstance();
            dc.add(java.util.Calendar.DAY_OF_YEAR, -i);
            int dn = dayNum(dc.getTimeInMillis());
            boolean isToday = i == 0;
            boolean achieved = finishedOnDay(dn) >= target
                    || ("," + prefs.getString("goal_days", "") + ",")
                            .contains("," + dn + ",");
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout circ = new FrameLayout(this);
            circ.setBackground(isToday ? goldGradient(999)
                    : rounded(CHIP_BG, achieved ? GOLD : BORDER, 1, 999));
            circ.setElevation(isToday ? dp(7) : dp(2));
            if (achieved && !isToday) {
                IconView ck = new IconView("check", GOLD);
                FrameLayout.LayoutParams ckLp = new FrameLayout.LayoutParams(dp(20), dp(20));
                ckLp.gravity = Gravity.CENTER; circ.addView(ck, ckLp);
            } else {
                TextView num = centerTv("" + dc.get(java.util.Calendar.DAY_OF_MONTH),
                        16, isToday ? ON_GOLD : TEXT, true);
                FrameLayout.LayoutParams numLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                numLp.gravity = Gravity.CENTER; circ.addView(num, numLp);
            }
            LinearLayout.LayoutParams circLp = new LinearLayout.LayoutParams(dp(42), dp(42));
            circLp.gravity = Gravity.CENTER_HORIZONTAL;
            cell.addView(circ, circLp);
            TextView dnLab = centerTv(isToday ? "النهاردة"
                    : dayNames[dc.get(java.util.Calendar.DAY_OF_WEEK) - 1],
                    12, isToday ? GOLD : MUTED, isToday);
            dnLab.setMaxLines(1); dnLab.setEllipsize(TextUtils.TruncateAt.END);
            dnLab.setPadding(0, dp(7), 0, 0);
            cell.addView(dnLab);
            week.addView(cell, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(week);

        // today's tasks: finished today + next videos
        java.util.List<Object[]> tasks = new ArrayList<>();
        int todayDn = dayNum(System.currentTimeMillis());
        for (Playlist pl : playlists) for (Video v : pl.videos)
            if (isDone(pl, v)
                    && prefs.getInt("doneat_" + pl.id + "_" + v.position, 0) == todayDn)
                tasks.add(new Object[]{pl, v, Boolean.TRUE});
        int want = Math.max(5, target);
        java.util.List<Playlist> ordered = new ArrayList<>(playlists);
        pinnedFirst(ordered);
        for (Playlist pl : ordered) {
            if (tasks.size() >= want) break;
            Video nv = nextVideo(pl);
            if (nv != null) tasks.add(new Object[]{pl, nv, Boolean.FALSE});
        }
        for (Playlist pl : ordered) {
            if (tasks.size() >= want) break;
            for (Video v : pl.videos) {
                if (tasks.size() >= want) break;
                if (isDone(pl, v)) continue;
                boolean dup = false;
                for (Object[] t : tasks) if (t[1] == v) dup = true;
                if (!dup) tasks.add(new Object[]{pl, v, Boolean.FALSE});
            }
        }
        LinearLayout tasksHead = new LinearLayout(this);
        tasksHead.setOrientation(LinearLayout.HORIZONTAL);
        tasksHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        tasksHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        thLp.bottomMargin = dp(12); tasksHead.setLayoutParams(thLp);
        tasksHead.addView(tv("مهام اليوم", 22, TEXT, true));
        TextView tasksCount = tv("  " + tasks.size() + " مهام", 14, MUTED, false);
        tasksHead.addView(tasksCount, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView showAll = tv("عرض الكل  ‹", 14.5f, GOLD, true);
        showAll.setPadding(dp(10), dp(7), dp(4), dp(7));
        showAll.setForeground(ripple()); showAll.setClickable(true);
        showAll.setOnClickListener(v -> showPlaylists());
        tasksHead.addView(showAll);
        col.addView(tasksHead);

        if (tasks.isEmpty()) {
            TextView empty = centerTv("خلصت كل قوائمك، مفيش مهام لليوم",
                    15, MUTED, false);
            empty.setPadding(0, dp(24), 0, dp(24));
            col.addView(empty);
        }
        for (Object[] t : tasks) {
            final Playlist pl = (Playlist) t[0];
            final Video v = (Video) t[1];
            final boolean done = (Boolean) t[2];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(done ? CHIP_BG : CARD,
                    done ? GOLD : BORDER, 1, 20));
            row.setElevation(dp(5));
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            row.setForeground(ripple()); row.setClickable(true);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(11); row.setLayoutParams(rowLp);
            FrameLayout check = new FrameLayout(this);
            check.setBackground(done ? goldGradient(999)
                    : rounded(CARD, BORDER, 1, 999));
            check.setElevation(dp(3));
            check.setForeground(ripple()); check.setClickable(true);
            check.setContentDescription(done ? "شيل علامة الإنجاز" : "علّم كمُنجز");
            if (done) {
                IconView ck = new IconView("check", ON_GOLD);
                FrameLayout.LayoutParams ckLp = new FrameLayout.LayoutParams(dp(22), dp(22));
                ckLp.gravity = Gravity.CENTER; check.addView(ck, ckLp);
            }
            LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(dp(42), dp(42));
            checkLp.setMarginEnd(dp(13)); row.addView(check, checkLp);
            check.setOnClickListener(view -> {
                checkHaptic(view);
                setDone(pl, v, !done);
                showDailyGoal();
            });
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView vt = tv(v.title, 16.5f, TEXT, true);
            vt.setMaxLines(2); vt.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(vt);
            TextView meta = tv(pl.title + "  •  " + fmtDur(v.durationSecs)
                    + (done ? "  •  خلصته النهاردة" : "  •  التالي عليك"),
                    13, MUTED, false);
            meta.setMaxLines(1); meta.setEllipsize(TextUtils.TruncateAt.END);
            meta.setPadding(0, dp(4), 0, 0);
            texts.addView(meta);
            row.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            clipRounded(thumb, 14);
            LinearLayout.LayoutParams thLp2 = new LinearLayout.LayoutParams(dp(62), dp(62));
            thLp2.setMarginStart(dp(13)); row.addView(thumb, thLp2);
            loadThumb(thumb, v.ytId);
            row.setOnClickListener(view -> showPlayer(pl, v));
            col.addView(row);
        }

        // quote card
        LinearLayout quote = new LinearLayout(this);
        quote.setOrientation(LinearLayout.VERTICAL);
        quote.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        quote.setBackground(rounded(CARD, GOLD, 1, 20));
        quote.setElevation(dp(6));
        quote.setPadding(dp(18), dp(14), dp(18), dp(12));
        LinearLayout.LayoutParams qLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qLp.topMargin = dp(6); qLp.bottomMargin = dp(16); quote.setLayoutParams(qLp);
        TextView qMark = tv("❝", 22, GOLD, true);
        qMark.setIncludeFontPadding(false);
        quote.addView(qMark);
        TextView qText = centerTv("خطوة صغيرة اليوم، تصنع فرقًا كبيرًا غدًا",
                17, TEXT, true);
        qText.setPadding(0, dp(2), 0, 0);
        quote.addView(qText);
        quote.addView(ornamentDivider());
        col.addView(quote);

        Button addBtn = goldButton("＋  إضافة هدف جديد");
        addBtn.setTextSize(17);
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        addLp.bottomMargin = dp(12); addBtn.setLayoutParams(addLp);
        addBtn.setOnClickListener(v -> showDailyGoalPicker());
        col.addView(addBtn);
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(4), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 0));
    }


    // ---------- v6.0: total watch time ----------
    long totalWatchMs() { return prefs.getLong("total_watch_ms", 0); }
    String watchTimeText() {
        long mins = totalWatchMs() / 60000;
        long h = mins / 60, m = mins % 60;
        if (h > 0) return "وقت مشاهدتك الكلي: " + h + " ساعة و" + m + " دقيقة";
        if (m > 0) return "وقت مشاهدتك الكلي: " + m + " دقيقة";
        return "وقت مشاهدتك الكلي: أقل من دقيقة لحد دلوقتي";
    }
    String watchTimeValue() {
        long mins = totalWatchMs() / 60000;
        long h = mins / 60, m = mins % 60;
        if (h > 0) return h + " ساعة و" + m + " دقيقة";
        if (m > 0) return m + " دقيقة";
        return "أقل من دقيقة";
    }
    LinearLayout watchTimeCard() {
        LinearLayout card = designedCard();
        card.addView(cardHeader("clock","وقت مشاهدتك الكلي","من أول ما بدأت لحد دلوقتي"));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(4), 0, dp(2));
        TextView big = tv(watchTimeValue(), 30, GOLD, true);
        big.setIncludeFontPadding(false);
        row.addView(big);
        TextView note = tv("وقت حقيقي قضيته بتتفرج جوّه التطبيق", 13.5f, MUTED, false);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nLp.setMarginStart(dp(14)); note.setLayoutParams(nLp);
        row.addView(note);
        card.addView(row);
        return card;
    }

    // ---------- v7.4 (kept in 7.5): weekly report + watch-later ----------
    int finishedLast7Days() {
        int weekAgo = dayNum(System.currentTimeMillis() - 6L * 86400000L);
        int n = 0;
        for (Playlist pl : playlists) for (Video v : pl.videos) {
            int da = prefs.getInt("doneat_" + pl.id + "_" + v.position, 0);
            if (da >= weekAgo && isDone(pl, v)) n++;
        }
        return n;
    }
    int[] last7Counts() {
        int[] counts = new int[7];
        for (int i = 0; i < 7; i++) {
            int dn = dayNum(System.currentTimeMillis() - (long) i * 86400000L);
            int n = 0;
            for (Playlist pl : playlists) for (Video v : pl.videos)
                if (isDone(pl, v) && prefs.getInt("doneat_" + pl.id + "_" + v.position, 0) == dn) n++;
            counts[i] = n;
        }
        return counts;
    }
    String weeklyReportText() {
        return "تقريري الأسبوعي · مهام يوتيوب\n"
                + "· فيديوهات خلصتها آخر 7 أيام: " + finishedLast7Days() + "\n"
                + "· تحدي الأسبوع: " + Math.min(challengeDone(), 5) + " من 5\n"
                + "· سلسلة أيامي: " + displayStreak() + " يوم\n"
                + "· أحسن قائمة: " + bestPlaylistThisMonth() + "\n"
                + "· " + watchTimeText();
    }
    void shareWeeklyReportImage() {
        try {
            int fin = finishedLast7Days();
            int[] counts = last7Counts();
            int max = 1; for (int c : counts) if (c > max) max = c;
            Bitmap bmp = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888);
            Canvas cv = new Canvas(bmp);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.parseColor("#120905")); cv.drawRect(0, 0, 1080, 1350, paint);
            paint.setColor(Color.parseColor("#2B1D14"));
            cv.drawRoundRect(new RectF(50, 50, 1030, 1300), 48, 48, paint);
            paint.setColor(Color.parseColor("#D4AF37"));
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(5);
            cv.drawRoundRect(new RectF(50, 50, 1030, 1300), 48, 48, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(76); paint.setColor(Color.parseColor("#D4AF37"));
            cv.drawText("التقرير الأسبوعي", 540, 190, paint);
            paint.setTextSize(56); paint.setColor(Color.parseColor("#F5E6C4"));
            cv.drawText("سعد", 540, 285, paint);
            paint.setTextSize(44); paint.setColor(Color.parseColor("#C9A86A"));
            cv.drawText("أسبوع من الإنجاز والتقدم", 540, 355, paint);
            paint.setTextSize(120); paint.setColor(Color.parseColor("#F5E6C4"));
            cv.drawText("" + fin, 540, 530, paint);
            paint.setTextSize(46); paint.setColor(Color.parseColor("#D4AF37"));
            cv.drawText("فيديو خلصته آخر 7 أيام", 540, 600, paint);
            paint.setTextSize(42); paint.setColor(Color.parseColor("#F5E6C4"));
            cv.drawText("سلسلة أيامي: " + displayStreak() + " يوم · تحدي الأسبوع: "
                    + Math.min(challengeDone(), 5) + " من 5", 540, 690, paint);
            String[] dayNames = {"", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
            int baseY = 1030;
            for (int i = 0; i < 7; i++) {
                int x = 900 - i * 120;
                int h = 24 + (int) (210f * counts[i] / max);
                paint.setColor(Color.parseColor(i == 0 ? "#E3B94E" : "#8C6A3A"));
                cv.drawRoundRect(new RectF(x - 34, baseY - h, x + 34, baseY), 14, 14, paint);
                java.util.Calendar c = java.util.Calendar.getInstance();
                c.setTimeInMillis(System.currentTimeMillis() - (long) i * 86400000L);
                paint.setTextSize(30); paint.setColor(Color.parseColor("#C9A86A"));
                cv.drawText(i == 0 ? "النهاردة" : dayNames[c.get(java.util.Calendar.DAY_OF_WEEK)], x, baseY + 52, paint);
                if (counts[i] > 0) {
                    paint.setTextSize(34); paint.setColor(Color.parseColor("#F5E6C4"));
                    cv.drawText("" + counts[i], x, baseY - h - 18, paint);
                }
            }
            paint.setTextSize(40); paint.setColor(Color.parseColor("#D4AF37"));
            cv.drawText("مهام يوتيوب · كمل يا بطل", 540, 1210, paint);
            Uri uri = null;
            if (Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues vals = new android.content.ContentValues();
                vals.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,
                        "maham-weekly-" + System.currentTimeMillis() + ".png");
                vals.put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png");
                vals.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MahamYouTube");
                uri = getContentResolver().insert(
                        android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, vals);
                if (uri != null) {
                    OutputStream out = getContentResolver().openOutputStream(uri);
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out); out.close();
                }
            }
            if (uri == null) {
                Toast.makeText(this, "معرفناش نعمل صورة التقرير", Toast.LENGTH_LONG).show();
                return;
            }
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("image/png");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_TEXT, weeklyReportText());
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "شارك تقريرك الأسبوعي فين؟"));
        } catch (Exception e) {
            Toast.makeText(this, "معرفناش نشارك صورة التقرير", Toast.LENGTH_LONG).show();
        }
    }
    LinearLayout weeklyReportCard() {
        LinearLayout card = designedCard();
        card.addView(cardHeader("chart", "تقريرك الأسبوعي", "آخر 7 أيام من تقدمك"));
        card.addView(statRow("play", "فيديوهات خلصتها", "" + finishedLast7Days()));
        card.addView(divider());
        card.addView(statRow("target", "تحدي الأسبوع", Math.min(challengeDone(), 5) + " من 5"));
        card.addView(divider());
        card.addView(statRow("flame", "سلسلة أيامك", displayStreak() + " يوم"));
        Button shareTxt = goldButton("شارك التقرير الأسبوعي كنص");
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        stLp.topMargin = dp(14); shareTxt.setLayoutParams(stLp);
        shareTxt.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "تقريري الأسبوعي · مهام يوتيوب");
            send.putExtra(Intent.EXTRA_TEXT, weeklyReportText());
            startActivity(Intent.createChooser(send, "شارك تقريرك الأسبوعي فين؟"));
        });
        card.addView(shareTxt);
        Button shareImg = chipButton("شارك التقرير الأسبوعي كصورة");
        LinearLayout.LayoutParams siLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        siLp.topMargin = dp(10); shareImg.setLayoutParams(siLp);
        shareImg.setOnClickListener(v -> shareWeeklyReportImage());
        card.addView(shareImg);
        return card;
    }
    boolean isWatchLater(Video v) { return prefs.getBoolean("watchlater_" + v.ytId, false); }
    void toggleWatchLater(Video v) {
        boolean now = !isWatchLater(v);
        prefs.edit().putBoolean("watchlater_" + v.ytId, now).apply();
        Toast.makeText(this, now ? "اتضاف لأكمل لاحقًا" : "اتشال من أكمل لاحقًا",
                Toast.LENGTH_SHORT).show();
    }
    int watchLaterCount() {
        int n = 0;
        for (Playlist pl : playlists) for (Video v : pl.videos) if (isWatchLater(v)) n++;
        return n;
    }
    void showWatchLater() {
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(20), dp(18), dp(28));
        // v8.2 mockup header: clock circle, title+subtitle, dots menu
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout clockBtn = iconBadge("clock", 52, 26, GOLD, CARD, 999);
        clockBtn.setForeground(ripple()); clockBtn.setClickable(true);
        clockBtn.setContentDescription("أكمل المشاهدة");
        clockBtn.setOnClickListener(v -> showContinue());
        LinearLayout.LayoutParams ckLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        ckLp.setMarginEnd(dp(12)); clockBtn.setLayoutParams(ckLp);
        head.addView(clockBtn);
        LinearLayout headTexts = new LinearLayout(this);
        headTexts.setOrientation(LinearLayout.VERTICAL);
        headTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        headTexts.addView(tv("المشاهدة لاحقًا", 27, TEXT, true));
        TextView headSub = tv("فيديوهاتك المحفوظة في مكان واحد", 13.5f, MUTED, false);
        headSub.setPadding(0, dp(3), 0, 0);
        headTexts.addView(headSub);
        head.addView(headTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(mockDotsMenu(new String[]{"أكمل المشاهدة", "تنزيلاتي",
                "امسح كل المحفوظات"}, idx -> {
            if (idx == 0) showContinue();
            else if (idx == 1) showDownloads();
            else new AlertDialog.Builder(this)
                    .setTitle("تمسح كل المحفوظات؟")
                    .setMessage("هتتشال كل الفيديوهات من أكمل لاحقًا")
                    .setPositiveButton("امسح الكل", (d, w) -> {
                        for (Playlist pl2 : playlists) for (Video v2 : pl2.videos)
                            if (isWatchLater(v2)) prefs.edit()
                                    .remove("watchlater_" + v2.ytId).apply();
                        watchLaterSelect = false;
                        showWatchLater();
                    }).setNegativeButton("إلغاء", null).show();
        }));
        LinearLayout.LayoutParams headLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        headLp.bottomMargin = dp(14); head.setLayoutParams(headLp);
        col.addView(head);
        // count pill + تحديد (remove mode)
        LinearLayout countRow = new LinearLayout(this);
        countRow.setOrientation(LinearLayout.HORIZONTAL);
        countRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        countRow.setGravity(Gravity.CENTER_VERTICAL);
        countRow.addView(metaPill("\u25CF  " + watchLaterCount()
                + " فيديو محفوظ", false));
        View countSpacer = new View(this);
        countRow.addView(countSpacer, new LinearLayout.LayoutParams(0, dp(1), 1f));
        TextView selectBtn = tv(watchLaterSelect ? "تم" : "تحديد", 15, GOLD, true);
        selectBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
        selectBtn.setClickable(true); selectBtn.setForeground(ripple());
        selectBtn.setOnClickListener(v -> {
            watchLaterSelect = !watchLaterSelect;
            if (watchLaterSelect) Toast.makeText(this,
                    "دوس على أي فيديو عشان تشيله من المحفوظات",
                    Toast.LENGTH_LONG).show();
            showWatchLater();
        });
        countRow.addView(selectBtn);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        crLp.bottomMargin = dp(14); countRow.setLayoutParams(crLp);
        col.addView(countRow);
        final java.util.List<Object[]> tagged = new ArrayList<>();
        col.addView(mockSearchRow("ابحث في المحفوظات...", tagged, v -> {
            final String[] sorts = {"الترتيب الافتراضي", "الأقصر الأول",
                    "الأطول الأول", "بالاسم"};
            int cur = prefs.getInt("wl_sort", 0);
            if (cur < 0 || cur >= sorts.length) cur = 0;
            new AlertDialog.Builder(this)
                    .setTitle("رتّب المحفوظات إزاي؟")
                    .setSingleChoiceItems(sorts, cur, (dlg, which) -> {
                        prefs.edit().putInt("wl_sort", which).apply();
                        dlg.dismiss(); showWatchLater();
                    }).setNegativeButton("إلغاء", null).show();
        }));
        col.addView(mockChipsRow(new String[]{"الكل", "لسه ما خلصتش", "خلصت"},
                watchLaterFilter, idx -> {
                    watchLaterFilter = idx; showWatchLater();
                }));
        // collect + sort
        java.util.List<Object[]> items = new ArrayList<>();
        for (Playlist pl : playlists) for (Video v : pl.videos) {
            if (!isWatchLater(v)) continue;
            if (watchLaterFilter == 1 && isDone(pl, v)) continue;
            if (watchLaterFilter == 2 && !isDone(pl, v)) continue;
            items.add(new Object[]{pl, v});
        }
        int wlSort = prefs.getInt("wl_sort", 0);
        if (wlSort == 1) Collections.sort(items, (a, b) -> Integer.compare(
                ((Video) a[1]).durationSecs, ((Video) b[1]).durationSecs));
        else if (wlSort == 2) Collections.sort(items, (a, b) -> Integer.compare(
                ((Video) b[1]).durationSecs, ((Video) a[1]).durationSecs));
        else if (wlSort == 3) Collections.sort(items, (a, b) ->
                ((Video) a[1]).title.compareTo(((Video) b[1]).title));
        boolean allDone = watchLaterCount() > 0;
        for (Object[] it : items) {
            final Playlist pl = (Playlist) it[0];
            final Video v = (Video) it[1];
            if (!isDone(pl, v)) allDone = false;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackground(rounded(CARD,
                    watchLaterSelect ? GOLD : BORDER, watchLaterSelect ? 2 : 1, 20));
            card.setElevation(dp(5));
            card.setForeground(ripple()); card.setClickable(true);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(14); card.setLayoutParams(lp);
            FrameLayout thumbWrap = new FrameLayout(this);
            clipRounded(thumbWrap, 14);
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            loadThumb(thumb, v.ytId);
            thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            FrameLayout play = goldPlayCircle(42);
            FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(dp(42), dp(42));
            playLp.gravity = Gravity.CENTER; thumbWrap.addView(play, playLp);
            TextView dur = durBadge(fmtDur(v.durationSecs));
            FrameLayout.LayoutParams durLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            durLp.gravity = Gravity.BOTTOM | Gravity.START;
            durLp.setMargins(dp(6), 0, 0, dp(6));
            thumbWrap.addView(dur, durLp);
            LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(dp(148), dp(92));
            thLp.setMarginEnd(dp(14)); thumbWrap.setLayoutParams(thLp);
            card.addView(thumbWrap);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView t = tv(v.title, 16.5f, TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(t);
            TextView info = tv(pl.title + " · "
                    + (isDone(pl, v) ? "خلصته" : "لسه ما خلصش"),
                    13, MUTED, false);
            info.setMaxLines(1); info.setEllipsize(TextUtils.TruncateAt.END);
            info.setPadding(0, dp(6), 0, 0);
            texts.addView(info);
            card.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout side = new LinearLayout(this);
            side.setOrientation(LinearLayout.VERTICAL);
            side.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout bm = iconBadge("bookmark", 40, 21, ON_GOLD, GOLD, 12);
            bm.setBackground(goldGradient(12));
            bm.setForeground(ripple()); bm.setClickable(true);
            bm.setContentDescription("شيله من المحفوظات");
            bm.setOnClickListener(view -> { toggleWatchLater(v); showWatchLater(); });
            side.addView(bm, new LinearLayout.LayoutParams(dp(40), dp(40)));
            LinearLayout dotsWrap = mockDotsMenu(new String[]{"شغّله",
                    "شيله من لاحقًا", "انسخ اللينك", "افتح القائمة"}, idx -> {
                if (idx == 0) showPlayer(pl, v);
                else if (idx == 1) { toggleWatchLater(v); showWatchLater(); }
                else if (idx == 2) copyText(
                        "https://www.youtube.com/watch?v=" + v.ytId);
                else showPlaylist(pl);
            });
            LinearLayout.LayoutParams dwLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            dwLp.topMargin = dp(8); dotsWrap.setLayoutParams(dwLp);
            side.addView(dotsWrap);
            LinearLayout.LayoutParams sideLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            sideLp.setMarginStart(dp(10)); side.setLayoutParams(sideLp);
            card.addView(side);
            card.setOnClickListener(view -> {
                if (watchLaterSelect) { toggleWatchLater(v); showWatchLater(); }
                else showPlayer(pl, v);
            });
            tagged.add(new Object[]{card, v.title + " " + pl.title});
            col.addView(card);
        }
        if (items.isEmpty()) {
            TextView empty = tv(watchLaterCount() == 0
                    ? "لسه مفيش حاجة في أكمل لاحقًا.\nافتح أي فيديو ودوس «أكمل لاحقًا» وهتلاقيه هنا."
                    : "مفيش فيديوهات في التصنيف ده",
                    16.5f, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(40), 0, dp(40));
            col.addView(empty);
        } else {
            LinearLayout foot = ornamentDivider();
            col.addView(foot);
            TextView footTv = tv(allDone ? "تمت مشاهدة كل المحفوظات"
                    : "دي كل فيديوهاتك المحفوظة", 13.5f, MUTED, false);
            footTv.setGravity(Gravity.CENTER);
            col.addView(footTv);
        }
        TextView ver = tv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(10), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 0));
    }
    // ---------- v6.1: monthly report ----------
    String monthKey() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        return String.format(Locale.US, "%04d%02d", c.get(java.util.Calendar.YEAR),
                c.get(java.util.Calendar.MONTH) + 1);
    }
    String monthNameAr() {
        String[] names = {"يناير","فبراير","مارس","أبريل","مايو","يونيو",
                "يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"};
        java.util.Calendar c = java.util.Calendar.getInstance();
        return names[c.get(java.util.Calendar.MONTH)] + " " + c.get(java.util.Calendar.YEAR);
    }
    int finishedThisMonth() {
        int prefix = Integer.parseInt(monthKey()), n = 0;
        for (Playlist pl : playlists) for (Video v : pl.videos) {
            int da = prefs.getInt("doneat_" + pl.id + "_" + v.position, 0);
            if (da / 100 == prefix && isDone(pl, v)) n++;
        }
        return n;
    }
    String bestPlaylistThisMonth() {
        int prefix = Integer.parseInt(monthKey());
        Playlist best = null; int bestN = 0;
        for (Playlist pl : playlists) {
            int n = 0;
            for (Video v : pl.videos) {
                int da = prefs.getInt("doneat_" + pl.id + "_" + v.position, 0);
                if (da / 100 == prefix && isDone(pl, v)) n++;
            }
            if (n > bestN) { bestN = n; best = pl; }
        }
        if (best != null) return best.title + " (" + bestN + " فيديو الشهر ده)";
        Playlist bp = null; int bpPct = -1;
        for (Playlist pl : playlists) {
            int t = pl.videos.size(), d = doneCount(pl);
            int pct = t == 0 ? 0 : d * 100 / t;
            if (pct > bpPct) { bpPct = pct; bp = pl; }
        }
        return bp == null ? "لسه مفيش" : bp.title + " (" + bpPct + "% لحد دلوقتي)";
    }
    String monthlyWatchText() {
        long mins = prefs.getLong("watch_ms_" + monthKey(), 0) / 60000;
        long h = mins / 60, m = mins % 60;
        if (h > 0) return h + " ساعة و" + m + " دقيقة";
        if (m > 0) return m + " دقيقة";
        return "أقل من دقيقة لحد دلوقتي";
    }
    String monthlyReportText() {
        return "تقريري الشهري · " + monthNameAr() + "\n"
                + "· فيديوهات خلصتها الشهر ده: " + finishedThisMonth() + "\n"
                + "· وقت مشاهدتي الشهر ده: " + monthlyWatchText() + "\n"
                + "· سلسلة أيامي الحالية: " + displayStreak() + " يوم\n"
                + "· أحسن قائمة: " + bestPlaylistThisMonth() + "\n"
                + "· " + watchTimeText();
    }
    LinearLayout monthlyReportCard() {
        if (!statsMonthlyOpen) {
            LinearLayout banner = new LinearLayout(this);
            banner.setOrientation(LinearLayout.HORIZONTAL);
            banner.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            banner.setGravity(Gravity.CENTER_VERTICAL);
            banner.setBackground(gradientHero());
            banner.setElevation(dp(6));
            banner.setPadding(dp(18), dp(16), dp(18), dp(16));
            LinearLayout.LayoutParams bnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            bnLp.bottomMargin = dp(16); banner.setLayoutParams(bnLp);
            FrameLayout bnBadge = iconBadge("calendar", 46, 24, GOLD, CHIP_BG, 999);
            LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(dp(46), dp(46));
            bbLp.setMarginEnd(dp(12)); banner.addView(bnBadge, bbLp);
            LinearLayout bnTexts = new LinearLayout(this);
            bnTexts.setOrientation(LinearLayout.VERTICAL);
            bnTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            bnTexts.addView(tv("تقريرك الشهري", 18, TEXT, true));
            TextView bnSub = tv(monthNameAr() + " · خلصت "
                    + finishedThisMonth() + " فيديو الشهر ده", 13, MUTED, false);
            bnSub.setPadding(0, dp(3), 0, 0); bnTexts.addView(bnSub);
            banner.addView(bnTexts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView bnBtn = metaPill("عرض التقرير ‹", true);
            bnBtn.setPadding(dp(16), dp(11), dp(16), dp(11));
            banner.addView(bnBtn);
            banner.setClickable(true); banner.setForeground(ripple());
            banner.setOnClickListener(v -> { statsMonthlyOpen = true; showStats(); });
            return banner;
        }
        LinearLayout card = designedCard();
        LinearLayout head = cardHeader("calendar","تقريرك الشهري",
                monthNameAr() + " · دوس عشان تقفله");
        head.setClickable(true); head.setForeground(ripple());
        head.setOnClickListener(v -> { statsMonthlyOpen = !statsMonthlyOpen; showStats(); });
        card.addView(head);
        card.addView(statRow("play","فيديوهات خلصتها الشهر ده",""+finishedThisMonth()));
        card.addView(divider());
        card.addView(statRow("clock","وقت مشاهدتك الشهر ده",monthlyWatchText()));
        card.addView(divider());
        card.addView(statRow("trophy","أحسن قائمة",bestPlaylistThisMonth()));
        Button shareTxt = goldButton("شارك التقرير الشهري كنص");
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        stLp.topMargin = dp(14); shareTxt.setLayoutParams(stLp);
        shareTxt.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "تقريري الشهري · مهام يوتيوب");
            send.putExtra(Intent.EXTRA_TEXT, monthlyReportText());
            startActivity(Intent.createChooser(send, "شارك تقريرك الشهري فين؟"));
        });
        card.addView(shareTxt);
        Button shareImg = chipButton("شارك التقرير الشهري كصورة");
        LinearLayout.LayoutParams siLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        siLp.topMargin = dp(10); shareImg.setLayoutParams(siLp);
        shareImg.setOnClickListener(v -> shareProgressImage());
        card.addView(shareImg);
        return card;
    }
    // ---------- v6.0: achievements, nearly-finished, quick review ----------
    // v6.6: every badge, earned + locked, so the card is never mostly empty
    // each: icon, title, subtitle, earned(1/0), progressText
    java.util.List<String[]> allBadges() {
        java.util.List<String[]> out = new ArrayList<>();
        int totalDone = 0;
        for (Playlist pl : playlists) totalDone += doneCount(pl);
        int[] totals = {10, 25, 50, 100, 200};
        for (int m : totals)
            out.add(new String[]{"star", "خلصت " + m + " فيديو",
                    "مجموع اللي خلصته", totalDone >= m ? "1" : "0",
                    Math.min(totalDone, m) + " / " + m});
        int st = displayStreak();
        int[] streaks = {3, 7, 14, 30};
        for (int m : streaks)
            out.add(new String[]{"flame", "سلسلة " + m + " أيام",
                    "مشاهدة يومية متواصلة", st >= m ? "1" : "0",
                    Math.min(st, m) + " / " + m + " يوم"});
        int ch = challengeDone();
        out.add(new String[]{"target", "تحدي الأسبوع",
                "خلص 5 فيديوهات في أسبوع", ch >= 5 ? "1" : "0",
                Math.min(ch, 5) + " / 5"});
        Playlist donePl = null; Playlist closest = null; int closestPct = -1;
        for (Playlist pl : playlists) {
            int d = doneCount(pl), t = pl.videos.size();
            if (t > 0 && d >= t && donePl == null) donePl = pl;
            int pct = t == 0 ? 0 : d * 100 / t;
            if (pct > closestPct) { closestPct = pct; closest = pl; }
        }
        out.add(new String[]{"trophy",
                donePl != null ? "كملت قائمة " + donePl.title : "أول قائمة كاملة",
                donePl != null ? "خلصت كل فيديوهاتها" : "أقرب قائمة: "
                        + (closest == null ? "" : closest.title),
                donePl != null ? "1" : "0",
                donePl != null ? "تم" : closestPct + "%"});
        return out;
    }
    LinearLayout achievementsCard() {
        LinearLayout card = designedCard();
        java.util.List<String[]> badges = allBadges();
        int earned = 0;
        for (String[] b : badges) if ("1".equals(b[3])) earned++;
        card.addView(cardHeader("trophy","إنجازاتك وشاراتك",
                "كسبت " + earned + " من " + badges.size() + " شارة"));
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout row = null;
        for (int i = 0; i < badges.size(); i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.bottomMargin = dp(10); row.setLayoutParams(rLp);
                grid.addView(row);
            }
            String[] b = badges.get(i);
            boolean got = "1".equals(b[3]);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(rounded(got ? CHIP_BG : CARD, got ? GOLD : BORDER, 1, 20));
            cell.setPadding(dp(6), dp(10), dp(6), dp(9));
            if (!got) cell.setAlpha(0.72f);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 3 != 0) cLp.setMarginStart(dp(10));
            cell.setLayoutParams(cLp);
            FrameLayout circ = iconBadge(got ? b[0] : "lock", 44, 24,
                    got ? ON_GOLD : MUTED, got ? GOLD : CHIP_BG, 999);
            if (got) circ.setBackground(goldGradient(999));
            cell.addView(circ);
            TextView t = tv(b[1], 13.5f, got ? TEXT : MUTED, true);
            t.setGravity(Gravity.CENTER); t.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(0, dp(7), 0, dp(2)); cell.addView(t);
            TextView prog = tv(got ? "كسبتها" : b[4], 12, got ? GOLD : MUTED, true);
            prog.setGravity(Gravity.CENTER);
            prog.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            prog.setPadding(dp(10), dp(3), dp(10), dp(3));
            prog.setBackground(rounded(CHIP_BG, BORDER, 1, 999));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pLp.topMargin = dp(6); pLp.gravity = Gravity.CENTER_HORIZONTAL;
            prog.setLayoutParams(pLp);
            cell.addView(prog);
            row.addView(cell);
        }
        // fill last row so cells keep equal width
        if (row != null && badges.size() % 3 != 0) {
            for (int i = badges.size() % 3; i < 3; i++) {
                View sp = new View(this);
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, dp(1), 1f);
                sLp.setMarginStart(dp(10)); sp.setLayoutParams(sLp);
                row.addView(sp);
            }
        }
        card.addView(grid);
        return card;
    }

    // ---------- v8.5: achievements + streak pages (mockups) ----------
    // UI only: real badges/points/level/streak/calendar data,
    // no new feature (no smart reminder, per Saad).
    float badgeRatio(String[] b) {
        if ("1".equals(b[3])) return 1f;
        try {
            String t = b[4].replace("يوم", "").trim();
            if (t.contains("/")) {
                String[] parts = t.split("/");
                float cur = Float.parseFloat(parts[0].trim());
                float max = Float.parseFloat(parts[1].trim());
                return max <= 0 ? 0f : Math.min(1f, cur / max);
            }
            if (t.contains("%"))
                return Math.min(1f, Float.parseFloat(
                        t.replace("%", "").trim()) / 100f);
        } catch (Exception ignored) {}
        return 0f;
    }
    LinearLayout mockPageTitle(String title, String subtitle,
                               String leftIcon, String leftDesc,
                               View.OnClickListener leftAction) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout back = iconBadge("chevron", 48, 24, GOLD, CARD, 999);
        back.setForeground(ripple()); back.setClickable(true);
        back.setContentDescription("رجوع للتقدم");
        back.setOnClickListener(v -> showStats());
        row.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView big = centerTv(title, 32, TEXT, true);
        big.setIncludeFontPadding(false);
        texts.addView(big);
        texts.addView(ornamentDivider());
        TextView sub = centerTv(subtitle, 14, MUTED, false);
        sub.setIncludeFontPadding(false);
        texts.addView(sub);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout left = iconBadge(leftIcon, 48, 24, GOLD, CARD, 999);
        left.setForeground(ripple()); left.setClickable(true);
        left.setContentDescription(leftDesc);
        left.setOnClickListener(leftAction);
        row.addView(left, new LinearLayout.LayoutParams(dp(48), dp(48)));
        wrap.addView(row);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16); wrap.setLayoutParams(lp);
        return wrap;
    }

    void showAchievements() {
        rememberScreen("achievements", -1);
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        java.util.List<String[]> badges = allBadges();
        int earned = 0;
        for (String[] b : badges) if ("1".equals(b[3])) earned++;
        int total = 0, done = 0;
        for (Playlist p : playlists) { total += p.videos.size(); done += doneCount(p); }
        int pct = total == 0 ? 0 : done * 100 / total;
        final int earnedF = earned;
        final int doneF = done;
        final int totalF = total;
        final int pctF = pct;
        col.addView(mockPageTitle("إنجازاتي", "شاراتك تروي قصة تقدمك",
                "share", "شارك إنجازاتي", v -> shareText("إنجازاتي في مهام يوتيوب",
                        "إنجازاتي في مهام يوتيوب\nمستواي " + levelOf() + " · "
                        + levelName() + " · " + pointsTotal() + " نقطة\n"
                        + "كسبت " + earnedF + " من " + badges.size() + " شارة\n"
                        + "خلصت " + doneF + " من " + totalF + " فيديو (" + pctF + "%)\n"
                        + "سلسلة أيامي: " + displayStreak() + " يوم")));

        // hero: crown medallion + level, points progress (mockup)
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setBackground(gradientHero());
        hero.setElevation(dp(12));
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(14); hero.setLayoutParams(heroLp);
        LinearLayout medal = new LinearLayout(this);
        medal.setOrientation(LinearLayout.VERTICAL);
        medal.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        medal.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout crownCirc = new FrameLayout(this);
        crownCirc.setBackground(rounded(CHIP_BG, GOLD, 2, 999));
        crownCirc.setElevation(dp(8));
        IconView crown = new IconView("crown", GOLD);
        FrameLayout.LayoutParams crownLp = new FrameLayout.LayoutParams(dp(52), dp(52));
        crownLp.gravity = Gravity.CENTER; crownCirc.addView(crown, crownLp);
        medal.addView(crownCirc, new LinearLayout.LayoutParams(dp(96), dp(96)));
        TextView ribbon = centerTv("" + levelOf(), 17, ON_GOLD, true);
        ribbon.setPadding(dp(26), dp(4), dp(26), dp(4));
        ribbon.setBackground(goldGradient(8));
        ribbon.setElevation(dp(6));
        LinearLayout.LayoutParams ribLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ribLp.topMargin = dp(-13); ribLp.gravity = Gravity.CENTER_HORIZONTAL;
        medal.addView(ribbon, ribLp);
        TextView medalLab = centerTv("المستوى الحالي", 12.5f, MUTED, false);
        medalLab.setPadding(0, dp(7), 0, 0);
        medal.addView(medalLab);
        LinearLayout.LayoutParams medalLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        medalLp.setMarginEnd(dp(16)); hero.addView(medal, medalLp);
        LinearLayout heroTexts = new LinearLayout(this);
        heroTexts.setOrientation(LinearLayout.VERTICAL);
        heroTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView lvlName = tv(levelName() + " ذهبي", 27, GOLD, true);
        lvlName.setIncludeFontPadding(false);
        heroTexts.addView(lvlName);
        TextView lvlSub = tv("أنت على بعد خطوات من المستوى التالي",
                14, MUTED, false);
        lvlSub.setPadding(0, dp(6), 0, dp(14));
        heroTexts.addView(lvlSub);
        int inLevel = pointsTotal() % 100;
        ProgressBar lvlBar = goldBar(100, inLevel);
        heroTexts.addView(lvlBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(11)));
        LinearLayout lvlRow = new LinearLayout(this);
        lvlRow.setOrientation(LinearLayout.HORIZONTAL);
        lvlRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams lvlRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lvlRowLp.topMargin = dp(8); lvlRow.setLayoutParams(lvlRowLp);
        lvlRow.addView(tv(inLevel + "%", 14, TEXT, true),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        lvlRow.addView(tv(pointsTotal() + " نقطة خبرة", 13.5f, MUTED, false));
        heroTexts.addView(lvlRow);
        TextView remain = tv("✦  المتبقي " + (100 - inLevel)
                + " نقطة للوصول إلى المستوى " + (levelOf() + 1) + "  ‹",
                13.5f, GOLD, true);
        remain.setPadding(0, dp(10), 0, 0);
        heroTexts.addView(remain);
        hero.addView(heroTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(hero);

        // 3 stat cards (mockup): badges / points / real percent
        String[][] kpis = {
                {"trophy", "" + earned, "شارة مفتوحة"},
                {"star", String.format(Locale.US, "%,d", pointsTotal()),
                        "نقطة مكتسبة"},
                {"target", pct + "%", "نسبة إنجازك الكلية"}};
        LinearLayout kpiRow = new LinearLayout(this);
        kpiRow.setOrientation(LinearLayout.HORIZONTAL);
        kpiRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams kpiRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        kpiRowLp.bottomMargin = dp(14); kpiRow.setLayoutParams(kpiRowLp);
        for (int i = 0; i < kpis.length; i++) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.HORIZONTAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_VERTICAL);
            cell.setBackground(rounded(CARD, BORDER, 1, 18));
            cell.setElevation(dp(5));
            cell.setPadding(dp(12), dp(13), dp(12), dp(13));
            FrameLayout circ = iconBadge(kpis[i][0], 42, 23,
                    i == 1 ? ON_GOLD : GOLD, CHIP_BG, 999);
            if (i == 1) circ.setBackground(goldGradient(999));
            LinearLayout.LayoutParams circLp = new LinearLayout.LayoutParams(dp(42), dp(42));
            circLp.setMarginEnd(dp(9)); cell.addView(circ, circLp);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView val = tv(kpis[i][1], 21, TEXT, true);
            val.setIncludeFontPadding(false);
            texts.addView(val);
            TextView lab = tv(kpis[i][2], 11.5f, MUTED, false);
            lab.setMaxLines(2); lab.setEllipsize(TextUtils.TruncateAt.END);
            lab.setPadding(0, dp(3), 0, 0);
            texts.addView(lab);
            cell.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) cLp.setMarginStart(dp(10));
            kpiRow.addView(cell, cLp);
        }
        col.addView(kpiRow);

        // filter chips (mockup): الكل / مفتوحة / قيد التقدم / مقفلة
        col.addView(mockChipsRow(
                new String[]{"▦  الكل", "✓  مفتوحة", "◷  قيد التقدم", "🔒  مقفلة"},
                achFilter, idx -> { achFilter = idx; showAchievements(); }));

        // badges head + grid
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        headLp.bottomMargin = dp(12); head.setLayoutParams(headLp);
        head.addView(tv("الشارات", 22, TEXT, true),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView all = tv("عرض الكل  ‹", 14.5f, GOLD, true);
        all.setPadding(dp(10), dp(7), dp(4), dp(7));
        all.setForeground(ripple()); all.setClickable(true);
        all.setOnClickListener(v -> { achFilter = 0; showAchievements(); });
        head.addView(all);
        col.addView(head);

        java.util.List<String[]> shown = new ArrayList<>();
        for (String[] b : badges) {
            boolean got = "1".equals(b[3]);
            float r = badgeRatio(b);
            if (achFilter == 1 && !got) continue;
            if (achFilter == 2 && (got || r <= 0f)) continue;
            if (achFilter == 3 && (got || r > 0f)) continue;
            shown.add(b);
        }
        if (shown.isEmpty()) {
            TextView empty = centerTv(achFilter == 1
                    ? "لسه مفيش شارات مفتوحة، خلّص أول فيديوهاتك وهتفتح"
                    : achFilter == 3 ? "مفيش شارات مقفلة خالص، كله بدأ"
                    : "مفيش شارات في التصنيف ده دلوقتي",
                    15, MUTED, false);
            empty.setPadding(0, dp(28), 0, dp(28));
            col.addView(empty);
        }
        LinearLayout row = null;
        for (int i = 0; i < shown.size(); i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.bottomMargin = dp(12); row.setLayoutParams(rLp);
                col.addView(row);
            }
            String[] b = shown.get(i);
            boolean got = "1".equals(b[3]);
            float ratio = badgeRatio(b);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(rounded(got ? CHIP_BG : CARD,
                    got ? GOLD : BORDER, got ? 2 : 1, 20));
            cell.setElevation(got ? dp(9) : dp(4));
            cell.setPadding(dp(8), dp(16), dp(8), dp(13));
            if (!got && ratio <= 0f) cell.setAlpha(0.72f);
            cell.setForeground(ripple()); cell.setClickable(true);
            cell.setContentDescription(b[1]);
            final String[] bf = b;
            cell.setOnClickListener(v -> Toast.makeText(this,
                    bf[1] + "\n" + bf[2] + "\n"
                    + ("1".equals(bf[3]) ? "✓ مفتوحة، كسبتها"
                            : "تقدمك: " + bf[4]),
                    Toast.LENGTH_LONG).show());
            FrameLayout circ = new FrameLayout(this);
            circ.setBackground(rounded(CARD, got ? GOLD : BORDER,
                    got ? 2 : 1, 999));
            circ.setElevation(got ? dp(8) : dp(3));
            IconView iv = new IconView(b[0], got ? GOLD : MUTED);
            FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(34), dp(34));
            ivLp.gravity = Gravity.CENTER; circ.addView(iv, ivLp);
            if (!got && ratio <= 0f) {
                FrameLayout lockBadge = iconBadge("lock", 24, 14, ON_GOLD, GOLD, 999);
                lockBadge.setBackground(goldGradient(999));
                FrameLayout.LayoutParams lbLp = new FrameLayout.LayoutParams(dp(24), dp(24));
                lbLp.gravity = Gravity.BOTTOM | Gravity.END;
                circ.addView(lockBadge, lbLp);
            }
            cell.addView(circ, new LinearLayout.LayoutParams(dp(66), dp(66)));
            TextView t = centerTv(b[1], 14.5f, got ? TEXT : MUTED, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(0, dp(11), 0, dp(3));
            cell.addView(t);
            TextView sub = centerTv(b[2], 11.5f, MUTED, false);
            sub.setMaxLines(2); sub.setEllipsize(TextUtils.TruncateAt.END);
            cell.addView(sub);
            if (got) {
                TextView open = centerTv("✓  مفتوحة", 12.5f, GOLD, true);
                open.setPadding(0, dp(10), 0, 0);
                cell.addView(open);
            } else if (ratio > 0f) {
                ProgressBar bar = goldBar(100, Math.round(ratio * 100));
                LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
                barLp.topMargin = dp(12); barLp.bottomMargin = dp(6);
                cell.addView(bar, barLp);
                cell.addView(centerTv(b[4], 12, MUTED, true));
            } else {
                TextView locked = centerTv("مقفلة", 12.5f, MUTED, true);
                locked.setPadding(0, dp(10), 0, 0);
                cell.addView(locked);
            }
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 3 != 0) cLp.setMarginStart(dp(11));
            cell.setLayoutParams(cLp);
            row.addView(cell);
        }
        if (row != null && shown.size() % 3 != 0) {
            for (int i = shown.size() % 3; i < 3; i++) {
                View sp = new View(this);
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, dp(1), 1f);
                sLp.setMarginStart(dp(11)); sp.setLayoutParams(sLp);
                row.addView(sp);
            }
        }

        // next achievement banner (mockup): closest unearned badge
        String[] next = null; float nextRatio = -1f;
        for (String[] b : badges) {
            if ("1".equals(b[3])) continue;
            float r = badgeRatio(b);
            if (r > nextRatio) { nextRatio = r; next = b; }
        }
        if (next != null) {
            LinearLayout banner = new LinearLayout(this);
            banner.setOrientation(LinearLayout.HORIZONTAL);
            banner.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            banner.setGravity(Gravity.CENTER_VERTICAL);
            banner.setBackground(gradientHero());
            banner.setElevation(dp(10));
            banner.setPadding(dp(18), dp(16), dp(18), dp(16));
            LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            bannerLp.topMargin = dp(6); bannerLp.bottomMargin = dp(14);
            banner.setLayoutParams(bannerLp);
            FrameLayout circ = iconBadge(next[0], 64, 32, GOLD, CHIP_BG, 999);
            LinearLayout.LayoutParams circLp = new LinearLayout.LayoutParams(dp(64), dp(64));
            circLp.setMarginEnd(dp(14)); banner.addView(circ, circLp);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            texts.addView(tv("الإنجاز التالي", 13, MUTED, false));
            TextView nt = tv(next[1], 19, TEXT, true);
            nt.setPadding(0, dp(3), 0, dp(3));
            texts.addView(nt);
            texts.addView(tv(next[2] + " · تقدمك " + next[4], 13, MUTED, false));
            ProgressBar bar = goldBar(100, Math.round(nextRatio * 100));
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(9));
            barLp.topMargin = dp(10); barLp.bottomMargin = dp(6);
            texts.addView(bar, barLp);
            texts.addView(tv(Math.round(nextRatio * 100) + "% من الشارة",
                    12.5f, GOLD, true));
            banner.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView follow = centerTv("متابعة  ‹", 14.5f, ON_GOLD, true);
            follow.setPadding(dp(18), dp(12), dp(18), dp(12));
            follow.setBackground(goldGradient(999));
            follow.setElevation(dp(6));
            follow.setForeground(ripple()); follow.setClickable(true);
            follow.setContentDescription("تابع الإنجاز التالي");
            final boolean streakBadge = "flame".equals(next[0]);
            follow.setOnClickListener(v -> {
                if (streakBadge) showStreak(); else showDailyGoal();
            });
            LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            fLp.setMarginStart(dp(12)); banner.addView(follow, fLp);
            col.addView(banner);
        }
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(4), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 3));
    }

    void showStreak() {
        rememberScreen("streak", -1);
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        int streak = displayStreak();
        int todayDn = dayNum(System.currentTimeMillis());
        if (streakSelectedDay <= 0) streakSelectedDay = todayDn;
        String[] monthNames = {"يناير", "فبراير", "مارس", "أبريل", "مايو",
                "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
        String[] dayNames = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء",
                "الخميس", "الجمعة", "السبت"};

        // top: brand right, bell + search left (mockup)
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        topLp.bottomMargin = dp(16); top.setLayoutParams(topLp);
        FrameLayout back = iconBadge("chevron", 48, 24, GOLD, CARD, 999);
        back.setForeground(ripple()); back.setClickable(true);
        back.setContentDescription("رجوع للتقدم");
        back.setOnClickListener(v -> showStats());
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        backLp.setMarginEnd(dp(12)); top.addView(back, backLp);
        FrameLayout logo = iconBadge("flame", 52, 28, GOLD, CARD, 999);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        logoLp.setMarginEnd(dp(12)); top.addView(logo, logoLp);
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView brandName = tv("سلسلة أيامي", 26, TEXT, true);
        brandName.setIncludeFontPadding(false);
        brand.addView(brandName);
        brand.addView(tv("تقويمك بلمسة فاخرة", 13, MUTED, false));
        top.addView(brand, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout bell = iconBadge("bell", 48, 24, GOLD, CARD, 999);
        bell.setForeground(ripple()); bell.setClickable(true);
        bell.setContentDescription("التنبيهات");
        bell.setOnClickListener(v -> Toast.makeText(this,
                prefs.getBoolean("reminder_on", false)
                        ? "التذكير اليومي شغال" : "التذكير اليومي واقف، شغّله من الإعدادات",
                Toast.LENGTH_SHORT).show());
        LinearLayout.LayoutParams bellLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        bellLp.setMarginEnd(dp(10)); top.addView(bell, bellLp);
        FrameLayout search = iconBadge("search", 48, 24, GOLD, CARD, 999);
        search.setForeground(ripple()); search.setClickable(true);
        search.setContentDescription("ابحث في قوائمك");
        search.setOnClickListener(v -> showSearchPage());
        top.addView(search, new LinearLayout.LayoutParams(dp(48), dp(48)));
        col.addView(top);

        // streak card: flame, count, milestone dots, keep button (mockup)
        int[] milestones = {3, 7, 14, 30, 60, 100};
        int nextMile = milestones[milestones.length - 1];
        for (int m : milestones) if (streak < m) { nextMile = m; break; }
        LinearLayout streakCard = new LinearLayout(this);
        streakCard.setOrientation(LinearLayout.HORIZONTAL);
        streakCard.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        streakCard.setGravity(Gravity.CENTER_VERTICAL);
        streakCard.setBackground(gradientHero());
        streakCard.setElevation(dp(10));
        streakCard.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        scLp.bottomMargin = dp(14); streakCard.setLayoutParams(scLp);
        FrameLayout flameCirc = iconBadge("flame", 62, 34, ON_GOLD, GOLD, 999);
        flameCirc.setBackground(goldGradient(999));
        LinearLayout.LayoutParams fcLp = new LinearLayout.LayoutParams(dp(62), dp(62));
        fcLp.setMarginEnd(dp(14)); streakCard.addView(flameCirc, fcLp);
        LinearLayout streakTexts = new LinearLayout(this);
        streakTexts.setOrientation(LinearLayout.VERTICAL);
        streakTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        streakTexts.addView(tv("سلسلة الالتزام", 20, TEXT, true));
        TextView streakSub = tv(streak + (streak == 1 ? " يوم متتالٍ"
                : " يومًا متتاليًا")
                + (streak >= nextMile ? " · كسبت كل الشارات"
                        : " · فاضل " + (nextMile - streak)
                                + " يوم لشارة سلسلة " + nextMile),
                13.5f, MUTED, false);
        streakSub.setPadding(0, dp(4), 0, dp(10));
        streakTexts.addView(streakSub);
        LinearLayout dots = new LinearLayout(this);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int filledDots = nextMile <= 0 ? 10
                : Math.min(10, Math.round(10f * streak / nextMile));
        for (int i = 0; i < 10; i++) {
            View dot = new View(this);
            dot.setBackground(rounded(i < filledDots ? GOLD : CHIP_BG,
                    i < filledDots ? GOLD : BORDER, 1, 999));
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(9), dp(9));
            if (i > 0) dLp.setMarginStart(dp(6));
            dots.addView(dot, dLp);
        }
        streakTexts.addView(dots);
        streakCard.addView(streakTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView keep = centerTv("حافظ على السلسلة  ‹", 13.5f, GOLD, true);
        keep.setPadding(dp(14), dp(10), dp(14), dp(10));
        keep.setBackground(rounded(CHIP_BG, GOLD, 1, 999));
        keep.setForeground(ripple()); keep.setClickable(true);
        keep.setContentDescription("افتح هدفي اليومي");
        keep.setOnClickListener(v -> showDailyGoal());
        LinearLayout.LayoutParams keepLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        keepLp.setMarginStart(dp(12)); streakCard.addView(keep, keepLp);
        col.addView(streakCard);

        // calendar card (mockup): month, nav, weekday head, day grid
        java.util.Calendar monthCal = java.util.Calendar.getInstance();
        monthCal.set(java.util.Calendar.DAY_OF_MONTH, 1);
        monthCal.add(java.util.Calendar.MONTH, streakMonthOffset);
        int year = monthCal.get(java.util.Calendar.YEAR);
        int month = monthCal.get(java.util.Calendar.MONTH);
        int daysInMonth = monthCal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        int firstDow = monthCal.get(java.util.Calendar.DAY_OF_WEEK); // 1 Sun..7 Sat
        int leadBlanks = firstDow % 7; // columns start Saturday (right)
        LinearLayout calCard = new LinearLayout(this);
        calCard.setOrientation(LinearLayout.VERTICAL);
        calCard.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        calCard.setBackground(rounded(CARD, BORDER, 1, 24));
        calCard.setElevation(dp(7));
        calCard.setPadding(dp(16), dp(16), dp(16), dp(14));
        LinearLayout.LayoutParams calLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        calLp.bottomMargin = dp(18); calCard.setLayoutParams(calLp);
        LinearLayout calHead = new LinearLayout(this);
        calHead.setOrientation(LinearLayout.HORIZONTAL);
        calHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        calHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout calTitles = new LinearLayout(this);
        calTitles.setOrientation(LinearLayout.VERTICAL);
        calTitles.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView monthTitle = tv(monthNames[month] + " " + year, 24, TEXT, true);
        monthTitle.setIncludeFontPadding(false);
        calTitles.addView(monthTitle);
        int monthDone = 0;
        for (int d = 1; d <= daysInMonth; d++)
            monthDone += finishedOnDay(year * 10000 + (month + 1) * 100 + d);
        calTitles.addView(tv("خلصت " + monthDone + " فيديو في الشهر ده",
                13, MUTED, false));
        calHead.addView(calTitles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView todayBtn = centerTv("اليوم", 14, GOLD, true);
        todayBtn.setPadding(dp(16), dp(9), dp(16), dp(9));
        todayBtn.setBackground(rounded(CHIP_BG, GOLD, 1, 999));
        todayBtn.setForeground(ripple()); todayBtn.setClickable(true);
        todayBtn.setContentDescription("ارجع لليوم");
        todayBtn.setOnClickListener(v -> {
            streakMonthOffset = 0; streakSelectedDay = todayDn; showStreak();
        });
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.setMarginEnd(dp(10)); calHead.addView(todayBtn, tbLp);
        String[] navGlyphs = {"›", "‹"};
        String[] navDesc = {"الشهر اللي فات", "الشهر اللي جاي"};
        for (int i = 0; i < 2; i++) {
            final int dir = i == 0 ? -1 : 1;
            TextView nav = centerTv(navGlyphs[i], 22, GOLD, true);
            nav.setIncludeFontPadding(false);
            nav.setBackground(rounded(CARD, BORDER, 1, 999));
            nav.setForeground(ripple()); nav.setClickable(true);
            nav.setContentDescription(navDesc[i]);
            nav.setOnClickListener(v -> {
                streakMonthOffset += dir; showStreak();
            });
            LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(dp(42), dp(42));
            if (i > 0) nLp.setMarginStart(dp(8));
            calHead.addView(nav, nLp);
        }
        calCard.addView(calHead);
        String[] weekHead = {"سبت", "أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة"};
        LinearLayout weekRow = new LinearLayout(this);
        weekRow.setOrientation(LinearLayout.HORIZONTAL);
        weekRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams weekLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        weekLp.topMargin = dp(16); weekLp.bottomMargin = dp(8);
        weekRow.setLayoutParams(weekLp);
        for (int i = 0; i < 7; i++) {
            TextView h = centerTv(weekHead[i], 13,
                    i == 6 ? GOLD : MUTED, i == 6);
            weekRow.addView(h, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        calCard.addView(weekRow);
        String goalDays = "," + prefs.getString("goal_days", "") + ",";
        int cells = leadBlanks + daysInMonth;
        int rows = (cells + 6) / 7;
        for (int r = 0; r < rows; r++) {
            LinearLayout weekCells = new LinearLayout(this);
            weekCells.setOrientation(LinearLayout.HORIZONTAL);
            weekCells.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout.LayoutParams wcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            wcLp.bottomMargin = dp(4); weekCells.setLayoutParams(wcLp);
            for (int c = 0; c < 7; c++) {
                int day = r * 7 + c - leadBlanks + 1;
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                cell.setGravity(Gravity.CENTER_HORIZONTAL);
                cell.setPadding(0, dp(3), 0, dp(3));
                if (day >= 1 && day <= daysInMonth) {
                    final int dn = year * 10000 + (month + 1) * 100 + day;
                    boolean isToday = dn == todayDn;
                    boolean selected = dn == streakSelectedDay;
                    boolean future = dn > todayDn;
                    int finished = finishedOnDay(dn);
                    boolean active = finished > 0
                            || goalDays.contains("," + dn + ",");
                    FrameLayout circ = new FrameLayout(this);
                    if (isToday) {
                        circ.setBackground(goldGradient(999));
                        circ.setElevation(dp(7));
                    } else if (selected) {
                        circ.setBackground(rounded(CHIP_BG, GOLD, 2, 999));
                    }
                    TextView num = centerTv("" + day, 16,
                            isToday ? ON_GOLD : future ? MUTED : TEXT,
                            isToday || selected || active);
                    if (future && !isToday) num.setAlpha(0.45f);
                    FrameLayout.LayoutParams numLp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT);
                    numLp.gravity = Gravity.CENTER; circ.addView(num, numLp);
                    LinearLayout.LayoutParams circLp = new LinearLayout.LayoutParams(dp(42), dp(42));
                    circLp.gravity = Gravity.CENTER_HORIZONTAL;
                    cell.addView(circ, circLp);
                    View dot = new View(this);
                    dot.setBackground(rounded(active ? GOLD : Color.TRANSPARENT,
                            Color.TRANSPARENT, 0, 999));
                    LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(6), dp(6));
                    dotLp.topMargin = dp(3); dotLp.gravity = Gravity.CENTER_HORIZONTAL;
                    cell.addView(dot, dotLp);
                    cell.setForeground(ripple()); cell.setClickable(true);
                    cell.setContentDescription(day + " " + monthNames[month]
                            + "، خلصت " + finished + " فيديو");
                    cell.setOnClickListener(v -> {
                        streakSelectedDay = dn; showStreak();
                    });
                } else {
                    cell.addView(new View(this),
                            new LinearLayout.LayoutParams(dp(42), dp(51)));
                }
                weekCells.addView(cell, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            calCard.addView(weekCells);
        }
        calCard.addView(ornamentDivider());
        TextView legend = centerTv("النقطة الدهبي يعني خلصت فيديو في اليوم ده، ودوس على أي يوم تشوف تفاصيله",
                12.5f, MUTED, false);
        calCard.addView(legend);
        col.addView(calCard);

        // selected day detail (mockup list)
        int selYear = streakSelectedDay / 10000;
        int selMonth = (streakSelectedDay / 100) % 100 - 1;
        int selDay = streakSelectedDay % 100;
        java.util.Calendar selCal = java.util.Calendar.getInstance();
        selCal.set(selYear, selMonth, selDay);
        java.util.List<Object[]> dayVideos = new ArrayList<>();
        for (Playlist pl : playlists) for (Video v : pl.videos)
            if (isDone(pl, v) && prefs.getInt(
                    "doneat_" + pl.id + "_" + v.position, 0) == streakSelectedDay)
                dayVideos.add(new Object[]{pl, v});
        LinearLayout dayHead = new LinearLayout(this);
        dayHead.setOrientation(LinearLayout.HORIZONTAL);
        dayHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        dayHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams dayHeadLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        dayHeadLp.bottomMargin = dp(12); dayHead.setLayoutParams(dayHeadLp);
        LinearLayout dayTitles = new LinearLayout(this);
        dayTitles.setOrientation(LinearLayout.VERTICAL);
        dayTitles.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        dayTitles.addView(tv(dayNames[selCal.get(java.util.Calendar.DAY_OF_WEEK) - 1]
                + " " + selDay + " " + monthNames[selMonth], 21, TEXT, true));
        dayTitles.addView(tv(dayVideos.isEmpty()
                ? (streakSelectedDay == todayDn
                        ? "لسه ما خلصتش فيديو النهاردة"
                        : "مفيش فيديوهات خلصتها في اليوم ده")
                : "●  خلصت " + dayVideos.size() + " فيديو في اليوم ده",
                13.5f, MUTED, false));
        dayHead.addView(dayTitles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView all = tv("عرض الكل  ‹", 14.5f, GOLD, true);
        all.setPadding(dp(10), dp(7), dp(4), dp(7));
        all.setForeground(ripple()); all.setClickable(true);
        all.setOnClickListener(v -> showDailyGoal());
        dayHead.addView(all);
        col.addView(dayHead);

        if (dayVideos.isEmpty()) {
            LinearLayout empty = designedCard();
            empty.addView(cardHeader("calendar",
                    streakSelectedDay == todayDn
                            ? "يومك لسه بيبدأ" : "يوم هادي",
                    streakSelectedDay == todayDn
                            ? "خلّص فيديو واحد وهتظهر نقطته الدهبي هنا"
                            : "مفيش نشاط متسجل في اليوم ده"));
            col.addView(empty);
        }
        for (Object[] t : dayVideos) {
            final Playlist pl = (Playlist) t[0];
            final Video v = (Video) t[1];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(CARD, BORDER, 1, 18));
            row.setElevation(dp(5));
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            row.setForeground(ripple()); row.setClickable(true);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(11); row.setLayoutParams(rowLp);
            FrameLayout badge = iconBadge("check", 44, 23, ON_GOLD, GOLD, 14);
            badge.setBackground(goldGradient(14));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(dp(44), dp(44));
            badgeLp.setMarginEnd(dp(13)); row.addView(badge, badgeLp);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView vt = tv(v.title, 16, TEXT, true);
            vt.setMaxLines(2); vt.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(vt);
            TextView meta = tv(pl.title + "  •  " + fmtDur(v.durationSecs),
                    13, MUTED, false);
            meta.setMaxLines(1); meta.setEllipsize(TextUtils.TruncateAt.END);
            meta.setPadding(0, dp(4), 0, 0);
            texts.addView(meta);
            row.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(metaPill("منجز", true));
            row.setOnClickListener(view -> showPlayer(pl, v));
            col.addView(row);
        }

        Button addBtn = goldButton("＋  أكمل فيديو النهاردة");
        addBtn.setTextSize(17);
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        addLp.topMargin = dp(6); addLp.bottomMargin = dp(12);
        addBtn.setLayoutParams(addLp);
        addBtn.setOnClickListener(v -> showDailyGoal());
        col.addView(addBtn);
        TextView ver = centerTv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setPadding(0, dp(4), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 3));
    }

    LinearLayout nearlyFinishedCard() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (final Playlist pl : playlists) {
            int d = doneCount(pl), left = pl.videos.size() - d;
            if (d == 0 || left <= 0 || left > 3) continue;
            LinearLayout card = designedCard();
            card.setForeground(ripple());
            card.setClickable(true);
            card.addView(cardHeader("flag","قربت تخلص قائمة " + pl.title,
                    "فاضل لك " + left + " فيديو بس، دوس عشان تكملها"));
            card.setOnClickListener(view -> showPlaylist(pl));
            wrap.addView(card);
        }
        return wrap;
    }
    java.util.List<String[]> reviewCards() {
        java.util.List<String[]> out = new ArrayList<>();
        for (Playlist pl : playlists) for (Video v : pl.videos) {
            String note = noteOf(v).trim();
            if (!note.isEmpty())
                out.add(new String[]{v.title, pl.title, "ملاحظتك", note});
            String sum = prefs.getString("summary_" + v.ytId, "").trim();
            if (!sum.isEmpty()) {
                for (String line : sum.split("\n")) {
                    String t = line.trim();
                    if (t.length() < 25) continue;
                    if (t.startsWith("الفكرة") || t.startsWith("أهم") || t.startsWith("خطوات")) continue;
                    out.add(new String[]{v.title, pl.title, "من التلخيص", t});
                }
            }
        }
        return out;
    }
    void showReview() {
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(20), dp(18), dp(28));
        int total = 0, done = 0;
        for (Playlist p : playlists) { total += p.videos.size(); done += doneCount(p); }
        col.addView(heroHeader("مراجعة سريعة",
                "بطاقات من ملاحظاتك وتلخيصاتك",
                total == 0 ? 0 : done * 100 / total));
        final java.util.List<String[]> cards = reviewCards();
        if (cards.isEmpty()) {
            TextView e = tv("لسه مفيش بطاقات مراجعة.\nاكتب ملاحظة على فيديو أو اعمل تلخيص، وهتلاقيهم هنا كبطاقات تراجعها.",
                    17, MUTED, false);
            e.setGravity(Gravity.CENTER); e.setPadding(0, dp(40), 0, dp(40));
            col.addView(e);
        } else {
            if (reviewIdx >= cards.size()) reviewIdx = 0;
            if (reviewIdx < 0) reviewIdx = cards.size() - 1;
            String[] c = cards.get(reviewIdx);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setBackground(rounded(CARD_NEXT, GOLD, 1, 24));
            card.setPadding(dp(20), dp(20), dp(20), dp(20));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(18); card.setLayoutParams(lp);
            card.addView(tv("بطاقة " + (reviewIdx + 1) + " من " + cards.size()
                    + " · " + c[2], 14, GOLD, true));
            TextView q = tv("فاكر إيه عن: " + c[0] + "؟", 19, TEXT, true);
            q.setPadding(0, dp(12), 0, dp(6)); card.addView(q);
            card.addView(tv(c[1], 14, MUTED, false));
            if (reviewRevealed) {
                TextView a = tv(c[3], 17, TEXT, false);
                a.setPadding(0, dp(16), 0, 0); card.addView(a);
            }
            col.addView(card);
            Button reveal = goldButton(reviewRevealed ? "اخفي الإجابة" : "اظهر الإجابة");
            reveal.setOnClickListener(view -> { reviewRevealed = !reviewRevealed; showReview(); });
            col.addView(reveal);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            rLp.topMargin = dp(12); row.setLayoutParams(rLp);
            Button next = chipButton("البطاقة اللي بعدها  ›");
            next.setOnClickListener(view -> { reviewIdx++; reviewRevealed = false; showReview(); });
            row.addView(next, new LinearLayout.LayoutParams(0, dp(52), 1f));
            Button prev = chipButton("‹  اللي قبلها");
            prev.setOnClickListener(view -> { reviewIdx--; reviewRevealed = false; showReview(); });
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, dp(52), 1f);
            pLp.setMarginStart(dp(10)); row.addView(prev, pLp);
            col.addView(row);
        }
        Button backHome = chipButton("رجوع لقوائمي");
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        bLp.topMargin = dp(18); backHome.setLayoutParams(bLp);
        backHome.setOnClickListener(view -> showHome());
        col.addView(backHome);
        setScreen(withBottomNav(scroll(col), 0));
    }

    // ---------- smart watch plan ----------
    LinearLayout smartPlanCard(boolean onHome) {
        final int minutes = prefs.getInt("smart_minutes", 20);
        final int skip = prefs.getInt("smart_skip", 0);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setBackground(rounded(CARD_NEXT, BORDER, 1, 24));
        card.setPadding(dp(18), dp(onHome ? 12 : 16), dp(18), dp(onHome ? 12 : 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(onHome ? 14 : 18); card.setLayoutParams(lp);
        card.addView(cardHeader("compass","خطة مشاهدة ذكية","اختار وقتك وهنقترح لك فيديو"));
        TextView q = tv("عندك وقت قد إيه؟", 16, TEXT, true);
        q.setPadding(0, dp(6), 0, dp(10));
        card.addView(q);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int[] opts = {10, 20, 30, 60};
        for (int i = 0; i < opts.length; i++) {
            final int m = opts[i];
            Button b = chipButton((minutes == m ? "\u2713 " : "") + m + " دقيقة");
            b.setOnClickListener(v -> {
                prefs.edit().putInt("smart_minutes", m).putInt("smart_skip", 0).apply();
                if (onHome) showHome(); else showPlaylists();
            });
            chips.addView(b, rowLp(i == 0));
        }
        card.addView(chips);

        // collect candidates: unfinished, remaining fits the time
        final java.util.List<Object[]> cand = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (Playlist pl : playlists) {
            int d = doneCount(pl), t = Math.max(pl.videos.size(), 1);
            long lastW = prefs.getLong("lastwatched_" + pl.id, 0);
            for (Video v : pl.videos) {
                if (isDone(pl, v) || v.durationSecs <= 0) continue;
                int posSec = prefs.getInt("pos_" + v.ytId, 0) / 1000;
                int remain = Math.max(v.durationSecs - posSec, 0);
                if (remain <= 0 || remain > minutes * 60 + 60) continue;
                double score = 0;
                if (posSec > 5) score += 50;                       // already started
                score += (d * 30.0 / t);                            // playlist progress
                if (lastW > 0) score += Math.max(0, 20 - (now - lastW) / 86400000.0); // recency
                score += 20.0 * remain / (minutes * 60.0);          // fills the time well
                cand.add(new Object[]{pl, v, remain, score});
            }
        }
        Collections.sort(cand, (a, b) -> Double.compare((Double) b[3], (Double) a[3]));

        if (cand.isEmpty()) {
            TextView none = tv("مفيش فيديو يخلص في " + minutes + " دقيقة، جرّب وقت أطول",
                    15, MUTED, false);
            none.setPadding(0, dp(12), 0, dp(4));
            card.addView(none);
            return card;
        }
        Object[] pick = cand.get(skip % cand.size());
        final Playlist pl = (Playlist) pick[0];
        final Video v = (Video) pick[1];
        int remain = (Integer) pick[2];
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(onHome ? 10 : 14), 0, dp(onHome ? 8 : 12));
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        loadThumb(thumb, v.ytId);
        LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(dp(onHome ? 104 : 130), dp(onHome ? 62 : 76));
        thLp.setMarginEnd(dp(12));
        row.addView(thumb, thLp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView title = tv(v.title, 16, TEXT, true);
        title.setMaxLines(2); title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);
        int posSec = prefs.getInt("pos_" + v.ytId, 0) / 1000;
        String meta = pl.title + " · " + (posSec > 5
                ? "فاضل لك منه " + fmtDur(remain) + " من " + fmtDur(v.durationSecs)
                : "مدته " + fmtDur(v.durationSecs));
        TextView metaTv = tv(meta, 14, MUTED, false);
        metaTv.setPadding(0, dp(6), 0, 0);
        texts.addView(metaTv);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(row);
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Button play = goldButton("شغّله");
        play.setOnClickListener(view -> showPlayer(pl, v));
        btns.addView(play, new LinearLayout.LayoutParams(0, dp(50), 1f));
        Button other = chipButton("غيره");
        other.setOnClickListener(view -> {
            prefs.edit().putInt("smart_skip", skip + 1).apply();
            if (onHome) showHome(); else showPlaylists();
        });
        LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(0, dp(50), 1f);
        oLp.setMarginStart(dp(10));
        btns.addView(other, oLp);
        card.addView(btns);
        return card;
    }
    void scheduleReminder(){
        try{
            AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
            Intent i=new Intent(this,ReminderReceiver.class);
            PendingIntent pi=PendingIntent.getBroadcast(this,77,i,
                PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            if(!prefs.getBoolean("reminder_on",false)){ am.cancel(pi); return; }
            java.util.Calendar c=java.util.Calendar.getInstance();
            c.set(java.util.Calendar.HOUR_OF_DAY,prefs.getInt("reminder_hour",20));
            c.set(java.util.Calendar.MINUTE,prefs.getInt("reminder_min",0));
            c.set(java.util.Calendar.SECOND,0);
            if(c.getTimeInMillis()<=System.currentTimeMillis()) c.add(java.util.Calendar.DAY_OF_YEAR,1);
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);
        }catch(Exception ignored){}
    }
    void scheduleInactivity(){
        try{
            AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
            Intent i=new Intent(this,InactivityReceiver.class);
            PendingIntent pi=PendingIntent.getBroadcast(this,79,i,
                PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            if(!prefs.getBoolean("inactivity_on",false)){ am.cancel(pi); return; }
            long when=prefs.getLong("last_open_ms",System.currentTimeMillis())
                +2L*24*60*60*1000;
            if(when<=System.currentTimeMillis()) when=System.currentTimeMillis()+60000;
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);
        }catch(Exception ignored){}
    }
    // v6.9 remember last screen/tab
    void rememberScreen(String name, int playlistId) {
        try {
            prefs.edit().putString("last_screen", name)
                    .putInt("last_screen_playlist", playlistId).apply();
        } catch (Exception ignored) {}
    }
    void restoreLastScreen() {
        String last = prefs.getString("last_screen", "home");
        if ("playlists".equals(last)) { showPlaylists(); return; }
        if ("stats".equals(last)) { showStats(); return; }
        if ("settings".equals(last)) { showSettings(); return; }
        if ("continue".equals(last)) { showContinue(); return; }
        if ("dailygoal".equals(last)) { showDailyGoal(); return; }
        if ("achievements".equals(last)) { showAchievements(); return; }
        if ("streak".equals(last)) { showStreak(); return; }
        if ("search".equals(last)) { showSearchPage(); return; }
        if ("bookmarks".equals(last)) { showBookmarksPage(); return; }
        if ("reorder".equals(last)) { showReorderPlaylists(); return; }
        if ("playlist".equals(last)) {
            int pid = prefs.getInt("last_screen_playlist", -1);
            for (Playlist pl : playlists) if (pl.id == pid) {
                filter = 0; scrollYPlaylist = 0; showPlaylist(pl); return;
            }
        }
        showHome();
    }
    // v6.9 automatic weekly local backup (keeps last 4)
    File weeklyBackupDir() {
        File dir = new File(getFilesDir(), "backups");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }
    File latestWeeklyBackup() {
        try {
            File[] files = weeklyBackupDir().listFiles(
                    (d, name) -> name.startsWith("maham-backup-")
                            && name.endsWith(".json"));
            if (files == null || files.length == 0) return null;
            File latest = files[0];
            for (File f : files) if (f.lastModified() > latest.lastModified()) latest = f;
            return latest;
        } catch (Exception e) { return null; }
    }
    String weeklyBackupLabel() {
        long at = prefs.getLong("last_weekly_backup_ms", 0);
        File latest = latestWeeklyBackup();
        if (latest != null && latest.lastModified() > at) at = latest.lastModified();
        if (at <= 0) return "لسه ما اتعملتش، هتتعمل تلقائيًا";
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat(
                "d/M/yyyy h:mm a", new Locale("ar", "EG"));
        return "آخر نسخة تلقائية: " + fmt.format(new java.util.Date(at));
    }
    boolean writeWeeklyBackup(boolean force) {
        try {
            long now = System.currentTimeMillis();
            long last = prefs.getLong("last_weekly_backup_ms", 0);
            if (!force && last > 0 && now - last < 7L * 24 * 3600 * 1000) {
                return false;
            }
            String stamp = new java.text.SimpleDateFormat(
                    "yyyyMMdd-HHmmss", Locale.US).format(new java.util.Date(now));
            File out = new File(weeklyBackupDir(),
                    "maham-backup-" + stamp + ".json");
            FileOutputStream fos = new FileOutputStream(out);
            fos.write(exportBackup().getBytes("UTF-8"));
            fos.close();
            prefs.edit().putLong("last_weekly_backup_ms", now).apply();
            // keep last 4 only
            File[] files = weeklyBackupDir().listFiles(
                    (d, name) -> name.startsWith("maham-backup-")
                            && name.endsWith(".json"));
            if (files != null && files.length > 4) {
                java.util.Arrays.sort(files, (a, b) ->
                        Long.compare(a.lastModified(), b.lastModified()));
                for (int i = 0; i < files.length - 4; i++) files[i].delete();
            }
            return true;
        } catch (Exception e) { return false; }
    }
    void maybeWeeklyBackup() {
        netPool.execute(() -> writeWeeklyBackup(false));
    }
    void restoreWeeklyBackup() {
        File latest = latestWeeklyBackup();
        if (latest == null) {
            Toast.makeText(this, "لسه مفيش نسخة تلقائية محفوظة",
                    Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("استرجع النسخة التلقائية؟")
                .setMessage(weeklyBackupLabel()
                        + "\nعلاماتك ومواضعك وملاحظاتك هيرجعوا زي وقت النسخة.")
                .setPositiveButton("استرجع", (dlg, which) -> {
                    try {
                        FileInputStream in = new FileInputStream(latest);
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        byte[] buf = new byte[8192]; int n;
                        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                        in.close();
                        boolean ok = importBackup(out.toString("UTF-8"));
                        Toast.makeText(this, ok
                                ? "اترجعت النسخة التلقائية، علاماتك ومواضعك رجعوا"
                                : "النسخة التلقائية مش سليمة",
                                Toast.LENGTH_LONG).show();
                        if (ok) showSettings();
                    } catch (Exception e) {
                        Toast.makeText(this, "معرفناش نقرا النسخة التلقائية",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
    String exportBackup(){
        try{
            JSONObject o=new JSONObject(); o.put("app","maham-youtube"); o.put("version",1);
            JSONObject done=new JSONObject(), pos=new JSONObject();
            for(Playlist pl:playlists) for(Video v:pl.videos){
                if(isDone(pl,v)) done.put(pl.id+"_"+v.position,true);
                int pp=prefs.getInt("pos_"+v.ytId,0); if(pp>0) pos.put(v.ytId,pp);
            }
            o.put("done",done); o.put("pos",pos);
            JSONObject notes=new JSONObject(), doneAt=new JSONObject();
            for(Playlist pl:playlists) for(Video v:pl.videos){
                String nt=noteOf(v); if(!nt.isEmpty()) notes.put(v.ytId,nt);
                int da=prefs.getInt("doneat_"+pl.id+"_"+v.position,0);
                if(da>0) doneAt.put(pl.id+"_"+v.position,da);
            }
            o.put("notes",notes); o.put("doneAt",doneAt);
            JSONObject bms=new JSONObject();
            for(Playlist pl:playlists) for(Video v:pl.videos){
                String bm=prefs.getString("bm_"+v.ytId,"");
                if(!bm.isEmpty()) bms.put(v.ytId,bm);
            }
            o.put("bookmarks",bms);
            o.put("added",new JSONArray(prefs.getString("added_videos","[]")));
            o.put("goal_days",prefs.getString("goal_days",""));
            o.put("goal_last_day",prefs.getInt("goal_last_day",0));
            o.put("goal_streak",prefs.getInt("goal_streak",0));
            o.put("daily_goal_target",prefs.getInt("daily_goal_target",1));
            o.put("total_watch_ms",totalWatchMs());
            o.put("accent_idx",prefs.getInt("accent_idx",0));
            o.put("watch_ms_month",prefs.getLong("watch_ms_"+monthKey(),0));
            o.put("watch_month_key",monthKey());
            JSONObject vord=new JSONObject();
            for(Playlist pl:playlists){
                String vo=prefs.getString("video_order_"+pl.id,"");
                if(!vo.isEmpty()) vord.put(String.valueOf(pl.id),vo);
            }
            o.put("video_orders",vord);
            o.put("playlist_order",prefs.getString("playlist_order",""));
            o.put("surround_on",prefs.getBoolean("surround_on",false));
            return o.toString(2);
        }catch(Exception e){ return "{}"; }
    }
    boolean importBackup(String txt){
        try{
            JSONObject o=new JSONObject(txt);
            SharedPreferences.Editor ed=prefs.edit();
            JSONObject done=o.optJSONObject("done");
            if(done!=null){ java.util.Iterator<String> it=done.keys();
                while(it.hasNext()){ String k=it.next(); ed.putBoolean(k,done.optBoolean(k)); } }
            JSONObject pos=o.optJSONObject("pos");
            if(pos!=null){ java.util.Iterator<String> it=pos.keys();
                while(it.hasNext()){ String k=it.next(); ed.putInt("pos_"+k,pos.optInt(k)); } }
            JSONObject notes=o.optJSONObject("notes");
            if(notes!=null){ java.util.Iterator<String> it=notes.keys();
                while(it.hasNext()){ String k=it.next(); ed.putString("note_"+k,notes.optString(k)); } }
            JSONObject doneAt=o.optJSONObject("doneAt");
            if(doneAt!=null){ java.util.Iterator<String> it=doneAt.keys();
                while(it.hasNext()){ String k=it.next(); ed.putInt("doneat_"+k,doneAt.optInt(k)); } }
            JSONObject bms=o.optJSONObject("bookmarks");
            if(bms!=null){ java.util.Iterator<String> it=bms.keys();
                while(it.hasNext()){ String k=it.next(); ed.putString("bm_"+k,bms.optString(k)); } }
            if(o.has("added")) ed.putString("added_videos",o.optJSONArray("added").toString());
            if(o.has("goal_days")) ed.putString("goal_days",o.optString("goal_days"));
            if(o.has("goal_last_day")) ed.putInt("goal_last_day",o.optInt("goal_last_day"));
            if(o.has("goal_streak")) ed.putInt("goal_streak",o.optInt("goal_streak"));
            if(o.has("daily_goal_target")) ed.putInt("daily_goal_target",o.optInt("daily_goal_target"));
            if(o.has("total_watch_ms")) ed.putLong("total_watch_ms",o.optLong("total_watch_ms"));
            if(o.has("accent_idx")) ed.putInt("accent_idx",o.optInt("accent_idx"));
            if(o.has("watch_ms_month")&&o.has("watch_month_key")) ed.putLong("watch_ms_"+o.optString("watch_month_key"),o.optLong("watch_ms_month"));
            JSONObject vord=o.optJSONObject("video_orders");
            if(vord!=null){ java.util.Iterator<String> it=vord.keys();
                while(it.hasNext()){ String k=it.next();
                    ed.putString("video_order_"+k,vord.optString(k)); } }
            if(o.has("playlist_order"))
                ed.putString("playlist_order",o.optString("playlist_order"));
            if(o.has("surround_on"))
                ed.putBoolean("surround_on",o.optBoolean("surround_on"));
            ed.commit(); loadData(); return true;
        }catch(Exception e){ return false; }
    }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req==992){
            java.util.ArrayList<String> heard = (res==RESULT_OK && data!=null)
                    ? data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS) : null;
            if(heard!=null && !heard.isEmpty() && heard.get(0)!=null
                    && !heard.get(0).trim().isEmpty()){
                String q = heard.get(0).trim();
                Toast.makeText(this,"سمعتك: "+q,Toast.LENGTH_SHORT).show();
                if(homeSearch!=null && homeSearch.isAttachedToWindow()){
                    homeSearch.setText(q);
                    homeSearch.setSelection(homeSearch.getText().length());
                } else {
                    pendingVoiceQuery = q;
                    showHome();
                }
            } else if(res!=RESULT_OK){
                Toast.makeText(this,"ما سمعتش حاجة، دوس المايك وحاول تاني",
                        Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if(req==991 && res==RESULT_OK && data!=null && data.getData()!=null){
            try{
                InputStream in=getContentResolver().openInputStream(data.getData());
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                byte[] buf=new byte[8192]; int n;
                while((n=in.read(buf))>0) out.write(buf,0,n);
                in.close();
                boolean ok=importBackup(out.toString("UTF-8"));
                Toast.makeText(this, ok?"اترجعت النسخة الاحتياطية، علاماتك ومواضعك رجعوا":"الملف ده مش نسخة احتياطية صح", Toast.LENGTH_LONG).show();
                if(ok) showSettings();
            }catch(Exception e){
                Toast.makeText(this,"معرفناش نقرا الملف",Toast.LENGTH_LONG).show();
            }
        }
    }
    // Resume position per video (v2.3): persisted across restarts.
    void saveCurrentPosition() {
        try {
            if (!playerActive || currentVideo == null) return;
            int pos = currentPosMs();
            // Never overwrite a saved place while its resume seek is
            // still pending: the player reports ~0 until HLS seek
            // lands, and saving that deleted the saved position.
            // (Done videos also keep their place; only marking done
            // or truly finishing clears it.)
            if (pendingResumeMs > 0
                    && currentVideo.ytId.equals(pendingResumeVideoId)
                    && Math.abs(pos - pendingResumeMs) > 1000) {
                return;
            }
            int dur = currentDurMs();
            if (pos < 5000) {
                // v3.7 regression fix: a near-zero report (player
                // not prepared yet, stream candidate retry, PiP /
                // background handoff races in 3.2-3.6) must NEVER
                // delete an existing saved place. Only an explicit
                // user seek to the start clears it.
                int existing = prefs.getInt(
                        "pos_" + currentVideo.ytId, 0);
                if (existing >= 5000 && !userSeekedToStart) return;
                prefs.edit().remove("pos_" + currentVideo.ytId).commit();
            } else if (dur > 0 && pos >= dur - 10000) {
                prefs.edit().remove("pos_" + currentVideo.ytId).commit();
            } else {
                // commit(), not apply(): leaving the app must not lose it.
                prefs.edit().putInt("pos_" + currentVideo.ytId, pos).commit();
            }
        } catch (Exception ignored) {}
    }
    int currentPosMs() {
        try {
            if (audioOnlyOn && audioMp != null && audioPrepared) {
                return audioMp.getCurrentPosition();
            }
            if (videoView != null) return videoView.getCurrentPosition();
        } catch (Exception ignored) {}
        return 0;
    }
    int currentDurMs() {
        try {
            if (audioOnlyOn && audioMp != null && audioPrepared) {
                return audioMp.getDuration();
            }
            if (videoView != null) return videoView.getDuration();
        } catch (Exception ignored) {}
        return 0;
    }
    boolean isCurrentlyPlaying() {
        try {
            if (audioOnlyOn && audioMp != null && audioPrepared) {
                return audioMp.isPlaying();
            }
            return videoView != null && videoView.isPlaying();
        } catch (Exception e) { return false; }
    }
    int doneCount(Playlist p) {
        int c = 0; for (Video v : p.videos) if (isDone(p, v)) c++; return c;
    }
    Video nextVideo(Playlist p) {
        for (Video v : p.videos) if (!isDone(p, v)) return v;
        return null;
    }
    String fmtDur(int secs) {
        int h = secs / 3600, m = (secs % 3600) / 60, s = secs % 60;
        if (h > 0) return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        return String.format(Locale.US, "%d:%02d", m, s);
    }
    String fmtRemain(long secs) {
        long h = secs / 3600, m = (secs % 3600) / 60;
        if (h > 0) return h + " س " + m + " د";
        return Math.max(m, 1) + " د";
    }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
    // v6.9 light haptic on checkmark
    void checkHaptic(View view) {
        try {
            int constant = Build.VERSION.SDK_INT >= 30
                    ? android.view.HapticFeedbackConstants.CONFIRM
                    : android.view.HapticFeedbackConstants.KEYBOARD_TAP;
            view.performHapticFeedback(constant);
        } catch (Exception ignored) {}
    }

    GradientDrawable rounded(int fill, int strokeColor, int strokeDp, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill); g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) g.setStroke(dp(strokeDp), strokeColor);
        return g;
    }

    android.graphics.drawable.Drawable gradientHero() {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{HERO1, HERO2, HERO3});
        g.setCornerRadius(dp(28));
        g.setStroke(dp(1), GOLD);
        return g;
    }
    android.graphics.drawable.Drawable ripple() {
        return new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(Color.parseColor("#33C9A24A")),
                null, rounded(Color.WHITE, Color.WHITE, 0, 20));
    }
    TextView tv(String text, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(size); t.setTextColor(color);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        t.setLineSpacing(dp(2), 1.18f);
        if (size >= 20) t.setLetterSpacing(0.01f);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        l.setBackgroundColor(BG);
        l.setPadding(dp(18), dp(18), dp(18), dp(28));
        return l;
    }
    ScrollView scroll(LinearLayout content) {
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(BG);
        s.addView(content);
        return s;
    }
    void setScreen(View v) {
        drivingOn = false;
        if (drivingTick != null) {
            mainHandler.removeCallbacks(drivingTick); drivingTick = null;
        }
        stopAudioSummary(false);
        saveCurrentPosition();
        // v6.9 mini player: leaving the player while playing hands
        // actual playback to PlaybackService and shows the mini bar.
        boolean handedToMini = false;
        if (playerActive && currentVideo != null && currentPlaylist != null
                && isCurrentlyPlaying() && !userPaused) {
            Playlist mp = currentPlaylist;
            Video mv = currentVideo;
            if (startBackgroundPlayback()) {
                miniPlaylist = mp; miniVideo = mv; miniActive = true;
                handedToMini = true;
            }
        }
        stopNativePlayer(handedToMini);
        destroyWebView();
        rootFrame.removeAllViews();
        rootFrame.addView(v, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        v.setAlpha(0f); v.setTranslationY(dp(14));
        v.animate().alpha(1f).translationY(0).setDuration(240).start();
        attachMiniPlayer();
    }
    void copyText(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("youtube", text));
        Toast.makeText(this, "اتنسخ اللينك", Toast.LENGTH_SHORT).show();
    }


    // ---------- v6.5 vector icons (drawn, no emoji/glyphs) ----------
    class IconView extends View {
        String name; int color;
        IconView(String name, int color) { super(MainActivity.this); this.name=name; this.color=color; }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight(), u=Math.min(w,h)/24f;
            float ox=(w-24*u)/2f, oy=(h-24*u)/2f;
            Paint pt=new Paint(Paint.ANTI_ALIAS_FLAG);
            pt.setColor(color); pt.setStyle(Paint.Style.STROKE);
            pt.setStrokeWidth(1.9f*u); pt.setStrokeCap(Paint.Cap.ROUND); pt.setStrokeJoin(Paint.Join.ROUND);
            Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG); fill.setColor(color); fill.setStyle(Paint.Style.FILL);
            Path path=new Path();
            java.util.function.BiFunction<Float,Float,Float> X=(a,b)->ox+a*u;
            // helper via arrays: use direct coords below
            switch(name){
                case "search":
                    c.drawCircle(ox+10.5f*u,oy+10.5f*u,6.2f*u,pt);
                    c.drawLine(ox+15.2f*u,oy+15.2f*u,ox+20.5f*u,oy+20.5f*u,pt); break;
                case "bell":
                    path.moveTo(ox+12*u,oy+3.5f*u);
                    path.cubicTo(ox+8.5f*u,oy+3.5f*u,ox+6.5f*u,oy+6*u,ox+6.5f*u,oy+10*u);
                    path.cubicTo(ox+6.5f*u,oy+14*u,ox+5*u,oy+16*u,ox+4*u,oy+17.5f*u);
                    path.lineTo(ox+20*u,oy+17.5f*u);
                    path.cubicTo(ox+19*u,oy+16*u,ox+17.5f*u,oy+14*u,ox+17.5f*u,oy+10*u);
                    path.cubicTo(ox+17.5f*u,oy+6*u,ox+15.5f*u,oy+3.5f*u,ox+12*u,oy+3.5f*u);
                    c.drawPath(path,pt);
                    c.drawArc(new RectF(ox+9.8f*u,oy+18.6f*u,ox+14.2f*u,oy+22*u),0,180,false,pt); break;
                case "mic":
                    c.drawRoundRect(new RectF(ox+9*u,oy+2.8f*u,ox+15*u,oy+13.5f*u),3*u,3*u,pt);
                    path.moveTo(ox+5.5f*u,oy+11*u);
                    path.cubicTo(ox+5.5f*u,oy+16.5f*u,ox+8.3f*u,oy+19*u,ox+12*u,oy+19*u);
                    path.cubicTo(ox+15.7f*u,oy+19*u,ox+18.5f*u,oy+16.5f*u,ox+18.5f*u,oy+11*u);
                    c.drawPath(path,pt);
                    c.drawLine(ox+12*u,oy+19*u,ox+12*u,oy+21.6f*u,pt);
                    c.drawLine(ox+8.6f*u,oy+21.6f*u,ox+15.4f*u,oy+21.6f*u,pt); break;
                case "filter":
                    c.drawLine(ox+4*u,oy+6.5f*u,ox+20*u,oy+6.5f*u,pt);
                    c.drawCircle(ox+15.5f*u,oy+6.5f*u,2.3f*u,fill);
                    c.drawLine(ox+4*u,oy+12*u,ox+20*u,oy+12*u,pt);
                    c.drawCircle(ox+8.5f*u,oy+12*u,2.3f*u,fill);
                    c.drawLine(ox+4*u,oy+17.5f*u,ox+20*u,oy+17.5f*u,pt);
                    c.drawCircle(ox+13.5f*u,oy+17.5f*u,2.3f*u,fill); break;
                case "home":
                    path.moveTo(ox+4*u,oy+11*u); path.lineTo(ox+12*u,oy+4*u); path.lineTo(ox+20*u,oy+11*u);
                    path.moveTo(ox+6.2f*u,oy+9.4f*u); path.lineTo(ox+6.2f*u,oy+20*u); path.lineTo(ox+17.8f*u,oy+20*u); path.lineTo(ox+17.8f*u,oy+9.4f*u);
                    c.drawPath(path,pt); break;
                case "list":
                    c.drawLine(ox+8.5f*u,oy+6*u,ox+20*u,oy+6*u,pt);
                    c.drawLine(ox+8.5f*u,oy+12*u,ox+20*u,oy+12*u,pt);
                    c.drawLine(ox+8.5f*u,oy+18*u,ox+20*u,oy+18*u,pt);
                    c.drawCircle(ox+4.8f*u,oy+6*u,1.15f*u,fill);
                    c.drawCircle(ox+4.8f*u,oy+12*u,1.15f*u,fill);
                    c.drawCircle(ox+4.8f*u,oy+18*u,1.15f*u,fill); break;
                case "grid":
                    c.drawRoundRect(new RectF(ox+4*u,oy+4*u,ox+10.8f*u,oy+10.8f*u),1.6f*u,1.6f*u,pt);
                    c.drawRoundRect(new RectF(ox+13.2f*u,oy+4*u,ox+20*u,oy+10.8f*u),1.6f*u,1.6f*u,pt);
                    c.drawRoundRect(new RectF(ox+4*u,oy+13.2f*u,ox+10.8f*u,oy+20*u),1.6f*u,1.6f*u,pt);
                    c.drawRoundRect(new RectF(ox+13.2f*u,oy+13.2f*u,ox+20*u,oy+20*u),1.6f*u,1.6f*u,pt); break;
                case "chart":
                    c.drawLine(ox+4.5f*u,oy+20*u,ox+20*u,oy+20*u,pt);
                    pt.setStrokeWidth(2.6f*u);
                    c.drawLine(ox+8*u,oy+20*u,ox+8*u,oy+13*u,pt);
                    c.drawLine(ox+12.5f*u,oy+20*u,ox+12.5f*u,oy+9*u,pt);
                    c.drawLine(ox+17*u,oy+20*u,ox+17*u,oy+5.5f*u,pt); break;
                case "gear": {
                    // real toothed gear (filled), not a sun
                    Path gear = new Path();
                    int teeth = 8;
                    for (int i = 0; i < teeth; i++) {
                        double a = i * Math.PI * 2 / teeth;
                        double step = Math.PI * 2 / teeth;
                        float[][] pts = {
                            {(float)(12+6.4*Math.cos(a)), (float)(12+6.4*Math.sin(a))},
                            {(float)(12+9.2*Math.cos(a+step*0.18)), (float)(12+9.2*Math.sin(a+step*0.18))},
                            {(float)(12+9.2*Math.cos(a+step*0.42)), (float)(12+9.2*Math.sin(a+step*0.42))},
                            {(float)(12+6.4*Math.cos(a+step*0.60)), (float)(12+6.4*Math.sin(a+step*0.60))}};
                        for (int k = 0; k < pts.length; k++) {
                            float px = ox + pts[k][0]*u, py = oy + pts[k][1]*u;
                            if (i == 0 && k == 0) gear.moveTo(px, py); else gear.lineTo(px, py);
                        }
                    }
                    gear.close();
                    Paint hole = new Paint(Paint.ANTI_ALIAS_FLAG);
                    hole.setStyle(Paint.Style.FILL);
                    hole.setColor(Color.TRANSPARENT);
                    hole.setXfermode(new android.graphics.PorterDuffXfermode(
                            android.graphics.PorterDuff.Mode.CLEAR));
                    // punch centre by drawing bg-coloured circle via saveLayer trick:
                    c.saveLayer(ox, oy, ox+24*u, oy+24*u, null);
                    c.drawPath(gear, fill);
                    c.drawCircle(ox+12*u, oy+12*u, 3.1f*u, hole);
                    c.restore();
                    break; }
                case "plus":
                    pt.setStrokeWidth(2.6f*u);
                    c.drawLine(ox+12*u,oy+5*u,ox+12*u,oy+19*u,pt);
                    c.drawLine(ox+5*u,oy+12*u,ox+19*u,oy+12*u,pt); break;
                case "play":
                    path.moveTo(ox+8*u,oy+5*u); path.lineTo(ox+19*u,oy+12*u); path.lineTo(ox+8*u,oy+19*u); path.close();
                    c.drawPath(path,fill); break;
                case "clock":
                    c.drawCircle(ox+12*u,oy+12*u,8.4f*u,pt);
                    c.drawLine(ox+12*u,oy+7.6f*u,ox+12*u,oy+12*u,pt);
                    c.drawLine(ox+12*u,oy+12*u,ox+15.4f*u,oy+14.2f*u,pt); break;
                case "target":
                    c.drawCircle(ox+12*u,oy+12*u,8.4f*u,pt);
                    c.drawCircle(ox+12*u,oy+12*u,4.8f*u,pt);
                    c.drawCircle(ox+12*u,oy+12*u,1.4f*u,fill); break;
                case "flame":
                    path.moveTo(ox+12*u,oy+3*u);
                    path.cubicTo(ox+13.5f*u,oy+7*u,ox+18*u,oy+9.5f*u,ox+18*u,oy+14.5f*u);
                    path.cubicTo(ox+18*u,oy+18.5f*u,ox+15.4f*u,oy+21*u,ox+12*u,oy+21*u);
                    path.cubicTo(ox+8.6f*u,oy+21*u,ox+6*u,oy+18.5f*u,ox+6*u,oy+14.8f*u);
                    path.cubicTo(ox+6*u,oy+11.5f*u,ox+8*u,oy+9.8f*u,ox+9.4f*u,oy+7.6f*u);
                    path.cubicTo(ox+10.2f*u,oy+9.4f*u,ox+11*u,oy+10.4f*u,ox+12*u,oy+11*u);
                    path.cubicTo(ox+11.4f*u,oy+8*u,ox+11.5f*u,oy+5.4f*u,ox+12*u,oy+3*u);
                    c.drawPath(path,pt); break;
                case "trophy":
                    path.moveTo(ox+7*u,oy+4*u); path.lineTo(ox+17*u,oy+4*u); path.lineTo(ox+17*u,oy+9.5f*u);
                    path.cubicTo(ox+17*u,oy+13*u,ox+15*u,oy+15*u,ox+12*u,oy+15*u);
                    path.cubicTo(ox+9*u,oy+15*u,ox+7*u,oy+13*u,ox+7*u,oy+9.5f*u); path.close();
                    c.drawPath(path,pt);
                    path.reset(); path.moveTo(ox+7*u,oy+5.8f*u);
                    path.cubicTo(ox+4*u,oy+5.8f*u,ox+4*u,oy+10.5f*u,ox+7.2f*u,oy+11.2f*u);
                    path.moveTo(ox+17*u,oy+5.8f*u);
                    path.cubicTo(ox+20*u,oy+5.8f*u,ox+20*u,oy+10.5f*u,ox+16.8f*u,oy+11.2f*u);
                    c.drawPath(path,pt);
                    c.drawLine(ox+12*u,oy+15*u,ox+12*u,oy+18.4f*u,pt);
                    c.drawLine(ox+8.4f*u,oy+20.4f*u,ox+15.6f*u,oy+20.4f*u,pt); break;
                case "star":
                    for(int i=0;i<10;i++){ double a=-Math.PI/2+i*Math.PI/5; float r=(i%2==0?8.6f:3.9f);
                        float px=ox+(float)(12+r*Math.cos(a))*u, py=oy+(float)(12+r*Math.sin(a))*u;
                        if(i==0) path.moveTo(px,py); else path.lineTo(px,py); }
                    path.close(); c.drawPath(path,pt); break;
                case "calendar":
                    c.drawRoundRect(new RectF(ox+4*u,oy+5.4f*u,ox+20*u,oy+20*u),2*u,2*u,pt);
                    c.drawLine(ox+4*u,oy+9.8f*u,ox+20*u,oy+9.8f*u,pt);
                    c.drawLine(ox+8.2f*u,oy+3.4f*u,ox+8.2f*u,oy+7.4f*u,pt);
                    c.drawLine(ox+15.8f*u,oy+3.4f*u,ox+15.8f*u,oy+7.4f*u,pt);
                    c.drawCircle(ox+8.6f*u,oy+13.8f*u,1.1f*u,fill);
                    c.drawCircle(ox+12*u,oy+13.8f*u,1.1f*u,fill);
                    c.drawCircle(ox+15.4f*u,oy+13.8f*u,1.1f*u,fill); break;
                case "check":
                    path.moveTo(ox+4.6f*u,oy+12.6f*u); path.lineTo(ox+9.8f*u,oy+17.6f*u); path.lineTo(ox+19.4f*u,oy+6.4f*u);
                    c.drawPath(path,pt); break;
                case "arrow":
                    c.drawLine(ox+19.5f*u,oy+12*u,ox+5.5f*u,oy+12*u,pt);
                    path.moveTo(ox+11*u,oy+6*u); path.lineTo(ox+5.2f*u,oy+12*u); path.lineTo(ox+11*u,oy+18*u);
                    c.drawPath(path,pt); break;
                case "cards":
                    c.drawRoundRect(new RectF(ox+4*u,oy+7*u,ox+16.5f*u,oy+20*u),2*u,2*u,pt);
                    path.moveTo(ox+8*u,oy+7*u); path.lineTo(ox+8*u,oy+5.4f*u);
                    path.cubicTo(ox+8*u,oy+4.2f*u,ox+9*u,oy+3.4f*u,ox+10.2f*u,oy+3.4f*u);
                    path.lineTo(ox+18*u,oy+3.4f*u);
                    path.cubicTo(ox+19.4f*u,oy+3.4f*u,ox+20.4f*u,oy+4.4f*u,ox+20.4f*u,oy+5.8f*u);
                    path.lineTo(ox+20.4f*u,oy+14*u);
                    c.drawPath(path,pt); break;
                case "refresh":
                    c.drawArc(new RectF(ox+5*u,oy+5*u,ox+19*u,oy+19*u),-40,270,false,pt);
                    path.moveTo(ox+19.4f*u,oy+4.4f*u); path.lineTo(ox+19.2f*u,oy+9.4f*u); path.lineTo(ox+14.4f*u,oy+8.2f*u);
                    c.drawPath(path,pt); break;
                case "pencil":
                    path.moveTo(ox+5*u,oy+19*u); path.lineTo(ox+6.2f*u,oy+14.8f*u);
                    path.lineTo(ox+16.8f*u,oy+4.2f*u); path.lineTo(ox+19.8f*u,oy+7.2f*u);
                    path.lineTo(ox+9.2f*u,oy+17.8f*u); path.close(); c.drawPath(path,pt);
                    c.drawLine(ox+14.6f*u,oy+6.4f*u,ox+17.6f*u,oy+9.4f*u,pt); break;
                case "flag":
                    c.drawLine(ox+6*u,oy+21*u,ox+6*u,oy+3.6f*u,pt);
                    path.moveTo(ox+6*u,oy+4.4f*u); path.lineTo(ox+18.4f*u,oy+7.6f*u);
                    path.lineTo(ox+6*u,oy+11.4f*u); c.drawPath(path,pt); break;
                case "copy":
                    c.drawRoundRect(new RectF(ox+8.6f*u,oy+8.6f*u,ox+20*u,oy+20*u),2*u,2*u,pt);
                    path.moveTo(ox+15.4f*u,oy+8.6f*u); path.lineTo(ox+15.4f*u,oy+6*u);
                    path.cubicTo(ox+15.4f*u,oy+4.6f*u,ox+14.4f*u,oy+3.8f*u,ox+13*u,oy+3.8f*u);
                    path.lineTo(ox+6.2f*u,oy+3.8f*u);
                    path.cubicTo(ox+4.8f*u,oy+3.8f*u,ox+3.8f*u,oy+4.8f*u,ox+3.8f*u,oy+6.2f*u);
                    path.lineTo(ox+3.8f*u,oy+13*u);
                    path.cubicTo(ox+3.8f*u,oy+14.4f*u,ox+4.6f*u,oy+15.4f*u,ox+6*u,oy+15.4f*u);
                    path.lineTo(ox+8.6f*u,oy+15.4f*u); c.drawPath(path,pt); break;
                case "compass":
                    c.drawCircle(ox+12*u,oy+12*u,8.6f*u,pt);
                    path.moveTo(ox+15.8f*u,oy+8.2f*u); path.lineTo(ox+13.4f*u,oy+13.4f*u);
                    path.lineTo(ox+8.2f*u,oy+15.8f*u); path.lineTo(ox+10.6f*u,oy+10.6f*u);
                    path.close(); c.drawPath(path,pt);
                    c.drawCircle(ox+12*u,oy+12*u,1.1f*u,fill); break;
                case "lock":
                    c.drawRoundRect(new RectF(ox+5.4f*u,oy+10.6f*u,ox+18.6f*u,oy+20.4f*u),2.2f*u,2.2f*u,pt);
                    path.moveTo(ox+8.4f*u,oy+10.6f*u); path.lineTo(ox+8.4f*u,oy+7.8f*u);
                    path.cubicTo(ox+8.4f*u,oy+5.2f*u,ox+10*u,oy+3.6f*u,ox+12*u,oy+3.6f*u);
                    path.cubicTo(ox+14*u,oy+3.6f*u,ox+15.6f*u,oy+5.2f*u,ox+15.6f*u,oy+7.8f*u);
                    path.lineTo(ox+15.6f*u,oy+10.6f*u); c.drawPath(path,pt);
                    c.drawCircle(ox+12*u,oy+15.4f*u,1.5f*u,fill); break;
                case "share":
                    c.drawCircle(ox+6.4f*u,oy+12*u,2.7f*u,pt);
                    c.drawCircle(ox+17.4f*u,oy+5.6f*u,2.7f*u,pt);
                    c.drawCircle(ox+17.4f*u,oy+18.4f*u,2.7f*u,pt);
                    c.drawLine(ox+8.8f*u,oy+10.8f*u,ox+15*u,oy+6.8f*u,pt);
                    c.drawLine(ox+8.8f*u,oy+13.2f*u,ox+15*u,oy+17.2f*u,pt); break;
                case "archive":
                    c.drawRoundRect(new RectF(ox+3.8f*u,oy+4.6f*u,ox+20.2f*u,oy+9.4f*u),1.6f*u,1.6f*u,pt);
                    path.moveTo(ox+5.6f*u,oy+9.4f*u); path.lineTo(ox+5.6f*u,oy+18.6f*u);
                    path.cubicTo(ox+5.6f*u,oy+19.8f*u,ox+6.6f*u,oy+20.6f*u,ox+7.8f*u,oy+20.6f*u);
                    path.lineTo(ox+16.2f*u,oy+20.6f*u);
                    path.cubicTo(ox+17.4f*u,oy+20.6f*u,ox+18.4f*u,oy+19.8f*u,ox+18.4f*u,oy+18.6f*u);
                    path.lineTo(ox+18.4f*u,oy+9.4f*u); c.drawPath(path,pt);
                    c.drawLine(ox+9.6f*u,oy+13.6f*u,ox+14.4f*u,oy+13.6f*u,pt); break;
                case "user":
                    c.drawCircle(ox+12*u,oy+8.2f*u,3.8f*u,pt);
                    path.moveTo(ox+5*u,oy+20*u);
                    path.cubicTo(ox+5.6f*u,oy+15.8f*u,ox+8.6f*u,oy+13.8f*u,ox+12*u,oy+13.8f*u);
                    path.cubicTo(ox+15.4f*u,oy+13.8f*u,ox+18.4f*u,oy+15.8f*u,ox+19*u,oy+20*u);
                    c.drawPath(path,pt); break;
                case "palette":
                    c.drawCircle(ox+12*u,oy+12*u,8.4f*u,pt);
                    c.drawCircle(ox+8.6f*u,oy+9.6f*u,1.3f*u,fill);
                    c.drawCircle(ox+13.4f*u,oy+7.8f*u,1.3f*u,fill);
                    c.drawCircle(ox+16.6f*u,oy+12.2f*u,1.3f*u,fill);
                    c.drawCircle(ox+9.4f*u,oy+15.2f*u,1.3f*u,fill); break;
                case "sparkle":
                    path.moveTo(ox+12*u,oy+3.4f*u);
                    path.cubicTo(ox+13*u,oy+8*u,ox+16*u,oy+11*u,ox+20.6f*u,oy+12*u);
                    path.cubicTo(ox+16*u,oy+13*u,ox+13*u,oy+16*u,ox+12*u,oy+20.6f*u);
                    path.cubicTo(ox+11*u,oy+16*u,ox+8*u,oy+13*u,ox+3.4f*u,oy+12*u);
                    path.cubicTo(ox+8*u,oy+11*u,ox+11*u,oy+8*u,ox+12*u,oy+3.4f*u);
                    c.drawPath(path,pt); break;
                case "download":
                    c.drawLine(ox+12*u,oy+4*u,ox+12*u,oy+15*u,pt);
                    path.moveTo(ox+6.4f*u,oy+10*u); path.lineTo(ox+12*u,oy+15.8f*u);
                    path.lineTo(ox+17.6f*u,oy+10*u); c.drawPath(path,pt);
                    c.drawLine(ox+4.6f*u,oy+20*u,ox+19.4f*u,oy+20*u,pt); break;
                case "upload":
                    c.drawLine(ox+12*u,oy+15.8f*u,ox+12*u,oy+4.6f*u,pt);
                    path.moveTo(ox+6.4f*u,oy+9.6f*u); path.lineTo(ox+12*u,oy+4*u);
                    path.lineTo(ox+17.6f*u,oy+9.6f*u); c.drawPath(path,pt);
                    c.drawLine(ox+4.6f*u,oy+20*u,ox+19.4f*u,oy+20*u,pt); break;
                case "bookmark":
                    path.moveTo(ox+7*u,oy+3.6f*u); path.lineTo(ox+17*u,oy+3.6f*u);
                    path.lineTo(ox+17*u,oy+20.6f*u); path.lineTo(ox+12*u,oy+16.4f*u);
                    path.lineTo(ox+7*u,oy+20.6f*u); path.close(); c.drawPath(path,pt); break;
                case "shuffle":
                    path.moveTo(ox+4*u,oy+7*u); path.cubicTo(ox+10*u,oy+7*u,ox+14*u,oy+17*u,ox+20*u,oy+17*u);
                    path.moveTo(ox+4*u,oy+17*u); path.cubicTo(ox+10*u,oy+17*u,ox+14*u,oy+7*u,ox+20*u,oy+7*u);
                    c.drawPath(path,pt);
                    path.reset(); path.moveTo(ox+16.4f*u,oy+3.8f*u); path.lineTo(ox+20.2f*u,oy+7*u); path.lineTo(ox+16.4f*u,oy+10.2f*u);
                    path.moveTo(ox+16.4f*u,oy+13.8f*u); path.lineTo(ox+20.2f*u,oy+17*u); path.lineTo(ox+16.4f*u,oy+20.2f*u);
                    c.drawPath(path,pt); break;
                case "heart":
                    path.moveTo(ox+12*u,oy+20.2f*u);
                    path.cubicTo(ox+5*u,oy+15.4f*u,ox+3.6f*u,oy+11.6f*u,ox+3.6f*u,oy+8.4f*u);
                    path.cubicTo(ox+3.6f*u,oy+5.4f*u,ox+5.8f*u,oy+3.6f*u,ox+8.4f*u,oy+3.6f*u);
                    path.cubicTo(ox+10.2f*u,oy+3.6f*u,ox+11.4f*u,oy+4.6f*u,ox+12*u,oy+5.8f*u);
                    path.cubicTo(ox+12.6f*u,oy+4.6f*u,ox+13.8f*u,oy+3.6f*u,ox+15.6f*u,oy+3.6f*u);
                    path.cubicTo(ox+18.2f*u,oy+3.6f*u,ox+20.4f*u,oy+5.4f*u,ox+20.4f*u,oy+8.4f*u);
                    path.cubicTo(ox+20.4f*u,oy+11.6f*u,ox+19*u,oy+15.4f*u,ox+12*u,oy+20.2f*u);
                    c.drawPath(path,pt); break;
                case "crown":
                    path.moveTo(ox+4*u,oy+18.6f*u); path.lineTo(ox+3.4f*u,oy+7.4f*u);
                    path.lineTo(ox+8.6f*u,oy+11.6f*u); path.lineTo(ox+12*u,oy+5.2f*u);
                    path.lineTo(ox+15.4f*u,oy+11.6f*u); path.lineTo(ox+20.6f*u,oy+7.4f*u);
                    path.lineTo(ox+20*u,oy+18.6f*u); path.close(); c.drawPath(path,pt);
                    c.drawLine(ox+5*u,oy+21*u,ox+19*u,oy+21*u,pt); break;
                case "dots":
                    c.drawCircle(ox+12*u,oy+5.4f*u,1.7f*u,fill);
                    c.drawCircle(ox+12*u,oy+12*u,1.7f*u,fill);
                    c.drawCircle(ox+12*u,oy+18.6f*u,1.7f*u,fill); break;
                case "volume":
                    path.moveTo(ox+4*u,oy+9.4f*u); path.lineTo(ox+8*u,oy+9.4f*u);
                    path.lineTo(ox+13.4f*u,oy+4.8f*u); path.lineTo(ox+13.4f*u,oy+19.2f*u);
                    path.lineTo(ox+8*u,oy+14.6f*u); path.lineTo(ox+4*u,oy+14.6f*u); path.close();
                    c.drawPath(path,pt);
                    c.drawArc(new RectF(ox+14.6f*u,oy+8.6f*u,ox+20.4f*u,oy+15.4f*u),-55,110,false,pt);
                    c.drawArc(new RectF(ox+16.4f*u,oy+6.2f*u,ox+22.4f*u,oy+17.8f*u),-55,110,false,pt); break;
                case "sun":
                    c.drawCircle(ox+12*u,oy+12*u,4.2f*u,pt);
                    for(int i=0;i<8;i++){ double a=i*Math.PI/4;
                        c.drawLine(ox+(float)(12+6.4*Math.cos(a))*u,oy+(float)(12+6.4*Math.sin(a))*u,
                                ox+(float)(12+8.8*Math.cos(a))*u,oy+(float)(12+8.8*Math.sin(a))*u,pt); }
                    break;
                case "cast":
                    c.drawRoundRect(new RectF(ox+3.6f*u,oy+5*u,ox+20.4f*u,oy+17.6f*u),2*u,2*u,pt);
                    c.drawArc(new RectF(ox+4.6f*u,oy+11.6f*u,ox+11.4f*u,oy+18.4f*u),180,90,false,pt);
                    c.drawArc(new RectF(ox+4.6f*u,oy+8.8f*u,ox+14.2f*u,oy+18.4f*u),180,90,false,pt);
                    c.drawCircle(ox+6.6f*u,oy+15.6f*u,1.2f*u,fill); break;
                case "pin":
                    path.moveTo(ox+14.6f*u,oy+3.8f*u); path.lineTo(ox+20.2f*u,oy+9.4f*u);
                    path.lineTo(ox+16.4f*u,oy+11.2f*u); path.lineTo(ox+13.6f*u,oy+14.2f*u);
                    path.lineTo(ox+14.8f*u,oy+17.8f*u); path.lineTo(ox+12.8f*u,oy+19.8f*u);
                    path.lineTo(ox+10.4f*u,oy+15.6f*u); path.lineTo(ox+6.2f*u,oy+19.8f*u);
                    path.lineTo(ox+4.2f*u,oy+17.8f*u); path.lineTo(ox+8.4f*u,oy+13.6f*u);
                    path.lineTo(ox+4.2f*u,oy+11.2f*u); path.lineTo(ox+6.2f*u,oy+9.2f*u);
                    path.lineTo(ox+9.8f*u,oy+10.4f*u); path.lineTo(ox+12.8f*u,oy+7.6f*u);
                    path.close(); c.drawPath(path,pt); break;
                case "chevron":
                    path.moveTo(ox+15*u,oy+5*u); path.lineTo(ox+8.5f*u,oy+12*u);
                    path.lineTo(ox+15*u,oy+19*u); c.drawPath(path,pt); break;
                case "moon":
                    path.moveTo(ox+19.5f*u,oy+14.5f*u);
                    path.cubicTo(ox+16*u,oy+17.5f*u,ox+11*u,oy+18.5f*u,ox+7.5f*u,oy+15.5f*u);
                    path.cubicTo(ox+4.2f*u,oy+12.6f*u,ox+4.2f*u,oy+7.4f*u,ox+7.5f*u,oy+4.5f*u);
                    path.cubicTo(ox+10.5f*u,oy+2*u,ox+14.5f*u,oy+2.2f*u,ox+17*u,oy+4.2f*u);
                    path.cubicTo(ox+13.8f*u,oy+5.6f*u,ox+12.2f*u,oy+8.4f*u,ox+12.8f*u,oy+11.6f*u);
                    path.cubicTo(ox+13.4f*u,oy+14.6f*u,ox+16.2f*u,oy+15.4f*u,ox+19.5f*u,oy+14.5f*u);
                    c.drawPath(path,pt); break;
                case "moonstar":
                    path.moveTo(ox+17.5f*u,oy+15.5f*u);
                    path.cubicTo(ox+14.4f*u,oy+18.2f*u,ox+9.8f*u,oy+18.8f*u,ox+6.8f*u,oy+16f*u);
                    path.cubicTo(ox+3.8f*u,oy+13.2f*u,ox+3.8f*u,oy+8.4f*u,ox+6.8f*u,oy+5.8f*u);
                    path.cubicTo(ox+9.4f*u,oy+3.6f*u,ox+13f*u,oy+3.8f*u,ox+15.2f*u,oy+5.4f*u);
                    path.cubicTo(ox+12.4f*u,oy+6.8f*u,ox+11.2f*u,oy+9.4f*u,ox+11.8f*u,oy+12.2f*u);
                    path.cubicTo(ox+12.4f*u,oy+14.8f*u,ox+14.8f*u,oy+15.8f*u,ox+17.5f*u,oy+15.5f*u);
                    c.drawPath(path,pt);
                    path.reset();
                    path.moveTo(ox+18.6f*u,oy+3.4f*u);
                    path.lineTo(ox+19.3f*u,oy+5.6f*u); path.lineTo(ox+21.4f*u,oy+6.2f*u);
                    path.lineTo(ox+19.3f*u,oy+6.9f*u); path.lineTo(ox+18.6f*u,oy+9f*u);
                    path.lineTo(ox+17.9f*u,oy+6.9f*u); path.lineTo(ox+15.8f*u,oy+6.2f*u);
                    path.lineTo(ox+17.9f*u,oy+5.6f*u); path.close();
                    c.drawPath(path,fill); break;
                case "shield":
                    path.moveTo(ox+12*u,oy+3.2f*u); path.lineTo(ox+18.6f*u,oy+5.6f*u);
                    path.lineTo(ox+18.6f*u,oy+11.4f*u);
                    path.cubicTo(ox+18.6f*u,oy+16.4f*u,ox+15.6f*u,oy+19.4f*u,ox+12*u,oy+20.8f*u);
                    path.cubicTo(ox+8.4f*u,oy+19.4f*u,ox+5.4f*u,oy+16.4f*u,ox+5.4f*u,oy+11.4f*u);
                    path.lineTo(ox+5.4f*u,oy+5.6f*u); path.close(); c.drawPath(path,pt);
                    path.reset(); path.moveTo(ox+8.8f*u,oy+11.8f*u);
                    path.lineTo(ox+11.2f*u,oy+14.2f*u); path.lineTo(ox+15.4f*u,oy+9.4f*u);
                    c.drawPath(path,pt); break;
                case "exit":
                    path.moveTo(ox+10*u,oy+4.6f*u); path.lineTo(ox+5.8f*u,oy+4.6f*u);
                    path.cubicTo(ox+4.6f*u,oy+4.6f*u,ox+3.8f*u,oy+5.4f*u,ox+3.8f*u,oy+6.6f*u);
                    path.lineTo(ox+3.8f*u,oy+17.4f*u);
                    path.cubicTo(ox+3.8f*u,oy+18.6f*u,ox+4.6f*u,oy+19.4f*u,ox+5.8f*u,oy+19.4f*u);
                    path.lineTo(ox+10*u,oy+19.4f*u); c.drawPath(path,pt);
                    c.drawLine(ox+9.4f*u,oy+12*u,ox+20.2f*u,oy+12*u,pt);
                    path.reset(); path.moveTo(ox+16.2f*u,oy+7.6f*u);
                    path.lineTo(ox+20.4f*u,oy+12*u); path.lineTo(ox+16.2f*u,oy+16.4f*u);
                    c.drawPath(path,pt); break;
                case "info":
                    c.drawCircle(ox+12*u,oy+12*u,8.6f*u,pt);
                    c.drawCircle(ox+12*u,oy+7.8f*u,1.25f*u,fill);
                    c.drawLine(ox+12*u,oy+11*u,ox+12*u,oy+16.6f*u,pt); break;
                case "headphones":
                    path.moveTo(ox+5*u,oy+15*u); path.lineTo(ox+5*u,oy+12*u);
                    path.cubicTo(ox+5*u,oy+7*u,ox+8*u,oy+4*u,ox+12*u,oy+4*u);
                    path.cubicTo(ox+16*u,oy+4*u,ox+19*u,oy+7*u,ox+19*u,oy+12*u);
                    path.lineTo(ox+19*u,oy+15*u); c.drawPath(path,pt);
                    c.drawRoundRect(new RectF(ox+3.6f*u,oy+13.4f*u,ox+7.4f*u,oy+19.4f*u),1.8f*u,1.8f*u,pt);
                    c.drawRoundRect(new RectF(ox+16.6f*u,oy+13.4f*u,ox+20.4f*u,oy+19.4f*u),1.8f*u,1.8f*u,pt);
                    path.reset(); path.moveTo(ox+19*u,oy+19.4f*u);
                    path.cubicTo(ox+19*u,oy+21f*u,ox+17f*u,oy+21.4f*u,ox+15f*u,oy+21.4f*u);
                    c.drawPath(path,pt); break;
                case "gauge":
                    c.drawArc(new RectF(ox+4*u,oy+5*u,ox+20*u,oy+21*u),180,180,false,pt);
                    c.drawLine(ox+12*u,oy+13*u,ox+16.4f*u,oy+8.6f*u,pt);
                    c.drawCircle(ox+12*u,oy+13*u,1.5f*u,fill);
                    c.drawLine(ox+5.4f*u,oy+13*u,ox+7.4f*u,oy+13*u,pt);
                    c.drawLine(ox+16.6f*u,oy+13*u,ox+18.6f*u,oy+13*u,pt);
                    c.drawLine(ox+4.6f*u,oy+19.6f*u,ox+19.4f*u,oy+19.6f*u,pt); break;
                case "captions":
                    c.drawRoundRect(new RectF(ox+3.4f*u,oy+5.4f*u,ox+20.6f*u,oy+18.6f*u),2.2f*u,2.2f*u,pt);
                    c.drawLine(ox+6.4f*u,oy+10f*u,ox+11.4f*u,oy+10f*u,pt);
                    c.drawLine(ox+13.4f*u,oy+10f*u,ox+17.6f*u,oy+10f*u,pt);
                    c.drawLine(ox+6.4f*u,oy+14.2f*u,ox+14.6f*u,oy+14.2f*u,pt);
                    c.drawLine(ox+16.4f*u,oy+14.2f*u,ox+17.6f*u,oy+14.2f*u,pt); break;
                case "music":
                    path.moveTo(ox+9*u,oy+18.4f*u); path.lineTo(ox+9*u,oy+5.4f*u);
                    path.lineTo(ox+18.6f*u,oy+3.8f*u); path.lineTo(ox+18.6f*u,oy+16.4f*u);
                    c.drawPath(path,pt);
                    c.drawCircle(ox+6.6f*u,oy+18.4f*u,2.6f*u,pt);
                    c.drawCircle(ox+16.2f*u,oy+16.4f*u,2.6f*u,pt); break;
                case "steering":
                    c.drawCircle(ox+12*u,oy+12*u,8.6f*u,pt);
                    c.drawCircle(ox+12*u,oy+12*u,2.6f*u,pt);
                    c.drawLine(ox+3.8f*u,oy+10.6f*u,ox+9.6f*u,oy+11.2f*u,pt);
                    c.drawLine(ox+20.2f*u,oy+10.6f*u,ox+14.4f*u,oy+11.2f*u,pt);
                    c.drawLine(ox+12*u,oy+14.6f*u,ox+12*u,oy+20.4f*u,pt); break;
                case "globe":
                    c.drawCircle(ox+12*u,oy+12*u,8.6f*u,pt);
                    c.drawArc(new RectF(ox+7.6f*u,oy+3.4f*u,ox+16.4f*u,oy+20.6f*u),90,180,false,pt);
                    c.drawArc(new RectF(ox+7.6f*u,oy+3.4f*u,ox+16.4f*u,oy+20.6f*u),270,180,false,pt);
                    c.drawLine(ox+3.8f*u,oy+9.4f*u,ox+20.2f*u,oy+9.4f*u,pt);
                    c.drawLine(ox+3.8f*u,oy+14.6f*u,ox+20.2f*u,oy+14.6f*u,pt); break;
                case "expand":
                    path.moveTo(ox+9*u,oy+4*u); path.lineTo(ox+4*u,oy+4*u); path.lineTo(ox+4*u,oy+9*u);
                    path.moveTo(ox+15*u,oy+4*u); path.lineTo(ox+20*u,oy+4*u); path.lineTo(ox+20*u,oy+9*u);
                    path.moveTo(ox+20*u,oy+15*u); path.lineTo(ox+20*u,oy+20*u); path.lineTo(ox+15*u,oy+20*u);
                    path.moveTo(ox+9*u,oy+20*u); path.lineTo(ox+4*u,oy+20*u); path.lineTo(ox+4*u,oy+15*u);
                    c.drawPath(path,pt); break;
                default:
                    c.drawCircle(ox+12*u,oy+12*u,7*u,pt);
            }
        }
    }
    IconView iconView(String name, int sizeDp, int color) {
        IconView v = new IconView(name, color);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return v;
    }
    FrameLayout iconBadge(String name, int boxDp, int iconDp, int fg, int bg, int radiusDp) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(rounded(bg, BORDER, 1, radiusDp));
        f.setElevation(dp(3));
        IconView iv = new IconView(name, fg);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(iconDp), dp(iconDp));
        lp.gravity = Gravity.CENTER; f.addView(iv, lp);
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(boxDp), dp(boxDp)));
        return f;
    }
    void clipRounded(View v, final int radiusDp) {
        v.setClipToOutline(true);
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(radiusDp));
            }
        });
    }
    // designed stat row: icon badge + label + value
    LinearLayout statRow(String icon, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(7), 0, dp(7));
        FrameLayout badge = iconBadge(icon, 40, 21, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        row.addView(badge);
        TextView l = tv(label, 15.5f, MUTED, false);
        row.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView v = tv(value, 16.5f, TEXT, true);
        v.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        row.addView(v);
        return row;
    }
    LinearLayout designedCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setBackground(rounded(CARD, BORDER, 1, 18));
        card.setElevation(dp(2));
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16); card.setLayoutParams(lp);
        return card;
    }
    LinearLayout cardHeader(String icon, String title, String subtitle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout badge = iconBadge(icon, 44, 23, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        row.addView(badge);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.addView(tv(title, 18, TEXT, true));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = tv(subtitle, 13.5f, MUTED, false);
            sub.setPadding(0, dp(2), 0, 0); texts.addView(sub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8); row.setLayoutParams(lp);
        return row;
    }
    View divider() {
        View d = new View(this);
        d.setBackgroundColor(BORDER);
        d.setAlpha(0.35f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        lp.setMarginStart(dp(52)); d.setLayoutParams(lp);
        return d;
    }

    // v6.6 designed helpers: icon+text buttons, section titles, setting rows
    LinearLayout iconTextButton(String icon, String label, boolean gold) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        b.setGravity(Gravity.CENTER);
        b.setBackground(gold ? goldGradient(16) : rounded(CARD, BORDER, 1, 16));
        b.setElevation(dp(4));
        b.setForeground(ripple());
        b.setClickable(true);
        b.setPadding(dp(16), dp(13), dp(16), dp(13));
        IconView iv = new IconView(icon, gold ? ON_GOLD : GOLD);
        LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(23), dp(23));
        ivLp.setMarginEnd(dp(10)); b.addView(iv, ivLp);
        TextView t = tv(label, 16, gold ? ON_GOLD : TEXT, true);
        t.setIncludeFontPadding(false);
        b.addView(t);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14); b.setLayoutParams(lp);
        return b;
    }
    LinearLayout sectionTitleRow(String icon, String title) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout badge = iconBadge(icon, 38, 21, GOLD, CHIP_BG, 12);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        bLp.setMarginEnd(dp(10)); badge.setLayoutParams(bLp);
        row.addView(badge);
        row.addView(tv(title, 20, TEXT, true));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12); lp.topMargin = dp(4); row.setLayoutParams(lp);
        return row;
    }
    interface ToggleAction { void run(boolean on); }
    LinearLayout settingToggleRow(String icon, String title, String subtitle,
                                  boolean checked, final ToggleAction action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(9), 0, dp(9));
        FrameLayout badge = iconBadge(icon, 44, 23, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        row.addView(badge);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.addView(tv(title, 16.5f, TEXT, true));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = tv(subtitle, 13.5f, MUTED, false);
            sub.setPadding(0, dp(2), 0, 0); texts.addView(sub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView state = tv(checked ? "شغال" : "مطفي", 12,
                checked ? ON_GOLD : MUTED, true);
        state.setGravity(Gravity.CENTER);
        state.setIncludeFontPadding(false);
        state.setPadding(dp(10), dp(5), dp(10), dp(5));
        state.setBackground(checked ? goldGradient(999)
                : rounded(CHIP_BG, BORDER, 1, 999));
        LinearLayout.LayoutParams stLp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp2.setMarginEnd(dp(8)); state.setLayoutParams(stLp2);
        row.addView(state);
        final Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setShowText(false);
        sw.setSwitchMinWidth(dp(52));
        try {
            sw.setThumbTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{Color.WHITE, Color.parseColor("#E8DCC4")}));
            sw.setTrackTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{GOLD, Color.parseColor("#6B543A")}));
        } catch (Exception ignored) {}
        sw.setOnCheckedChangeListener((btn, on) -> {
            state.setText(on ? "شغال" : "مطفي");
            state.setTextColor(on ? ON_GOLD : MUTED);
            state.setBackground(on ? goldGradient(999)
                    : rounded(CHIP_BG, BORDER, 1, 999));
            action.run(on);
        });
        row.addView(sw);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        return row;
    }
    LinearLayout settingActionRow(String icon, String title, String subtitle,
                                  View.OnClickListener action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(9), dp(4), dp(9));
        row.setForeground(ripple());
        row.setClickable(true);
        FrameLayout badge = iconBadge(icon, 44, 23, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        row.addView(badge);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.addView(tv(title, 16.5f, TEXT, true));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = tv(subtitle, 13.5f, MUTED, false);
            sub.setPadding(0, dp(2), 0, 0); texts.addView(sub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        IconView arrow = new IconView("arrow", MUTED);
        row.addView(arrow, new LinearLayout.LayoutParams(dp(22), dp(22)));
        row.setOnClickListener(action);
        return row;
    }

    // v6.9 mockup helpers: meta pill + gold progress bar
    TextView metaPill(String text, boolean gold) {
        TextView t = tv(text, 12.5f, gold ? ON_GOLD : GOLD, true);
        t.setGravity(Gravity.CENTER);
        t.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        t.setIncludeFontPadding(false);
        t.setPadding(dp(12), dp(6), dp(12), dp(6));
        t.setBackground(gold ? goldGradient(999) : rounded(CHIP_BG, BORDER, 1, 999));
        t.setElevation(dp(2));
        return t;
    }

    // v7.8 mockup helpers: ornament divider, circular labelled
    // action (playlist + player), share sheet.
    LinearLayout ornamentDivider() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View l1 = new View(this);
        l1.setBackgroundColor(BORDER); l1.setAlpha(0.55f);
        row.addView(l1, new LinearLayout.LayoutParams(0, Math.max(1, dp(1)), 1f));
        TextView diamond = tv("\u2726", 13, GOLD, true);
        diamond.setGravity(Gravity.CENTER);
        diamond.setPadding(dp(10), 0, dp(10), 0);
        row.addView(diamond);
        View l2 = new View(this);
        l2.setBackgroundColor(BORDER); l2.setAlpha(0.55f);
        row.addView(l2, new LinearLayout.LayoutParams(0, Math.max(1, dp(1)), 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8); lp.bottomMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }
    LinearLayout circleAction(String icon, String label, boolean active,
                              View.OnClickListener listener) {
        LinearLayout colA = new LinearLayout(this);
        colA.setOrientation(LinearLayout.VERTICAL);
        colA.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        colA.setGravity(Gravity.CENTER_HORIZONTAL);
        colA.setClickable(true); colA.setForeground(ripple());
        colA.setContentDescription(label);
        FrameLayout circle = new FrameLayout(this);
        circle.setBackground(active ? goldGradient(999)
                : rounded(Color.argb(70, Color.red(CARD), Color.green(CARD),
                        Color.blue(CARD)), BORDER, 1, 999));
        circle.setElevation(dp(3));
        IconView iv = new IconView(icon, active ? ON_GOLD : GOLD);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(24), dp(24));
        ivLp.gravity = Gravity.CENTER;
        circle.addView(iv, ivLp);
        colA.addView(circle, new LinearLayout.LayoutParams(dp(52), dp(52)));
        TextView lb = tv(label, 12.5f, active ? GOLD : MUTED, active);
        lb.setGravity(Gravity.CENTER);
        lb.setPadding(0, dp(5), 0, 0);
        colA.addView(lb);
        colA.setOnClickListener(listener);
        return colA;
    }
    void shareText(String title, String text) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, title);
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, "شارك فين؟"));
    }
    ProgressBar goldBar(int max, int progress) {
        ProgressBar bar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(max, 1));
        bar.setProgress(Math.max(0, Math.min(progress, Math.max(max, 1))));
        try {
            GradientDrawable rail = rounded(Color.argb(70, Color.red(BORDER),
                    Color.green(BORDER), Color.blue(BORDER)),
                    Color.TRANSPARENT, 0, 999);
            rail.setSize(-1, dp(6));
            GradientDrawable prog = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{Color.parseColor("#B8862B"), GOLD,
                            Color.parseColor("#F2D27C")});
            prog.setCornerRadius(dp(999)); prog.setSize(-1, dp(6));
            android.graphics.drawable.ClipDrawable clip =
                    new android.graphics.drawable.ClipDrawable(prog,
                            Gravity.START,
                            android.graphics.drawable.ClipDrawable.HORIZONTAL);
            android.graphics.drawable.LayerDrawable layers =
                    new android.graphics.drawable.LayerDrawable(
                            new android.graphics.drawable.Drawable[]{rail, clip});
            layers.setId(0, android.R.id.background);
            layers.setId(1, android.R.id.progress);
            bar.setProgressDrawable(layers);
        } catch (Exception ignored) {
            bar.getProgressDrawable().setColorFilter(GOLD,
                    android.graphics.PorterDuff.Mode.SRC_IN);
        }
        return bar;
    }

    // ---------- progress ring ----------
    class RingView extends View {
        int percent;
        String subLabel = "مكتمل";
        RingView(int percent) { super(MainActivity.this); this.percent = percent; }
        RingView(int percent, String sub) {
            super(MainActivity.this); this.percent = percent; this.subLabel = sub;
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float stroke = getHeight() > dp(90) ? dp(16) : dp(10);
            RectF rect = new RectF(stroke, stroke, getWidth() - stroke, getHeight() - stroke);
            Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
            track.setStyle(Paint.Style.STROKE); track.setStrokeWidth(stroke);
            track.setColor(Color.argb(90, Color.red(GOLD), Color.green(GOLD), Color.blue(GOLD)));
            c.drawArc(rect, 0, 360, false, track);
            Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
            arc.setStyle(Paint.Style.STROKE); arc.setStrokeWidth(stroke);
            arc.setStrokeCap(Paint.Cap.ROUND); arc.setColor(GOLD);
            c.drawArc(rect, -90, 360f * percent / 100f, false, arc);
            Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
            txt.setColor(TEXT); txt.setTextSize(dp(17));
            txt.setTypeface(Typeface.DEFAULT_BOLD);
            txt.setTextAlign(Paint.Align.CENTER);
            String s = percent + "%";
            boolean big = getHeight() > dp(90);
            if (big) txt.setTextSize(dp(27));
            c.drawText(s, getWidth() / 2f,
                    getHeight() / 2f - (txt.descent() + txt.ascent()) / 2f - (big ? dp(8) : 0), txt);
            if (big) {
                Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
                sub.setColor(MUTED); sub.setTextSize(dp(12));
                sub.setTextAlign(Paint.Align.CENTER);
                c.drawText(subLabel, getWidth() / 2f, getHeight() / 2f + dp(20), sub);
            }
        }
    }

    // ---------- thumbnails ----------
    void loadThumb(final ImageView iv, final String ytId) {
        iv.setTag(ytId);
        Bitmap cached = thumbCache.get(ytId);
        if (cached != null) { iv.animate().cancel(); iv.setAlpha(1f); iv.setImageBitmap(cached); return; }
        iv.setImageDrawable(rounded(CARD_NEXT, BORDER, 0, 10));
        iv.setAlpha(0.55f);
        iv.animate().alpha(0.9f).setDuration(650)
                .withEndAction(() -> { if (iv.getDrawable() != null
                        && iv.getTag() != null) iv.animate().alpha(0.55f)
                        .setDuration(650).start(); }).start();
        thumbPool.execute(() -> {
            Bitmap bmp = null;
            try {
                File dir = new File(getCacheDir(), "thumbs");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, ytId + ".jpg");
                if (f.exists() && f.length() > 0) {
                    bmp = BitmapFactory.decodeStream(new FileInputStream(f));
                }
                if (bmp == null) {
                    HttpURLConnection conn = (HttpURLConnection) new URL(
                            "https://i.ytimg.com/vi/" + ytId + "/hqdefault.jpg").openConnection();
                    conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
                    InputStream in = conn.getInputStream();
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192]; int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    in.close(); conn.disconnect();
                    byte[] bytes = out.toByteArray();
                    FileOutputStream fos = new FileOutputStream(f);
                    fos.write(bytes); fos.close();
                    bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                }
            } catch (Exception ignored) {}
            if (bmp != null) {
                thumbCache.put(ytId, bmp);
                final Bitmap result = bmp;
                mainHandler.post(() -> {
                    if (ytId.equals(iv.getTag())) {
                        iv.animate().cancel();
                        iv.setImageBitmap(result);
                        iv.setAlpha(0f);
                        iv.animate().alpha(1f).setDuration(280).start();
                    }
                });
            }
        });
    }



    // ---------- v7.9: level/points, pinned playlists, mockup headers ----------
    int totalDoneAll() {
        int n = 0; for (Playlist p : playlists) n += doneCount(p); return n;
    }
    // Real points: 10 per finished video + 5 per streak day (same
    // formula the stats screen already showed). 100 points = a level.
    int pointsTotal() { return totalDoneAll() * 10 + displayStreak() * 5; }
    int levelOf() { return 1 + pointsTotal() / 100; }
    String levelName() {
        String[] names = {"مبتدئ", "متابع", "مثابر", "بطل", "نجم", "أسطورة"};
        return names[Math.min(levelOf() - 1, names.length - 1)];
    }
    LinearLayout levelCard() {
        LinearLayout card = designedCard();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout badge = iconBadge("crown", 52, 28, ON_GOLD, GOLD, 999);
        badge.setBackground(goldGradient(999));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        bLp.setMarginEnd(dp(14)); head.addView(badge, bLp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.addView(tv("مستواك " + levelOf() + " · " + levelName(), 20, TEXT, true));
        TextView sub = tv("كل فيديو تخلصه بـ10 نقاط، وكل يوم سلسلة بـ5",
                13.5f, MUTED, false);
        sub.setPadding(0, dp(3), 0, 0); texts.addView(sub);
        head.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(metaPill(pointsTotal() + " نقطة", true));
        card.addView(head);
        int inLevel = pointsTotal() % 100;
        ProgressBar bar = goldBar(100, inLevel);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        barLp.topMargin = dp(14); barLp.bottomMargin = dp(8);
        card.addView(bar, barLp);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.addView(tv("فاضل " + (100 - inLevel) + " نقطة للمستوى "
                + (levelOf() + 1), 14, GOLD, true),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv(inLevel + " / 100", 14, MUTED, false));
        card.addView(row);
        card.setClickable(true); card.setForeground(ripple());
        card.setOnClickListener(v -> showStats());
        return card;
    }
    boolean isPinned(Playlist p) {
        return prefs.getBoolean("pinned_" + p.id, false);
    }
    void togglePin(Playlist p, Runnable refresh) {
        boolean now = !isPinned(p);
        prefs.edit().putBoolean("pinned_" + p.id, now).apply();
        Toast.makeText(this, now
                ? "اتثبتت «" + p.title + "» فوق في الرئيسية وقوائمي"
                : "اتشال تثبيت «" + p.title + "»", Toast.LENGTH_SHORT).show();
        if (refresh != null) refresh.run();
    }
    FrameLayout pinButton(final Playlist p, final Runnable refresh) {
        boolean pinned = isPinned(p);
        FrameLayout btn = new FrameLayout(this);
        btn.setBackground(pinned ? goldGradient(999)
                : rounded(Color.argb(200, 24, 15, 7), BORDER, 1, 999));
        btn.setElevation(dp(6));
        btn.setForeground(ripple()); btn.setClickable(true);
        btn.setContentDescription(pinned ? "شيل تثبيت القائمة" : "ثبّت القائمة فوق");
        IconView iv = new IconView("pin", pinned ? ON_GOLD : GOLD);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(21), dp(21));
        ivLp.gravity = Gravity.CENTER; btn.addView(iv, ivLp);
        btn.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            togglePin(p, refresh);
        });
        return btn;
    }
    void pinnedFirst(java.util.List<Playlist> list) {
        java.util.List<Playlist> pinned = new ArrayList<>();
        java.util.List<Playlist> rest = new ArrayList<>();
        for (Playlist p : list) (isPinned(p) ? pinned : rest).add(p);
        list.clear(); list.addAll(pinned); list.addAll(rest);
    }
    // Mockup top bar: circle buttons both sides, kicker + big centred
    // title, ornament divider under it.
    LinearLayout mockTopBar(String kicker, String title,
                            String rightIcon, View.OnClickListener rightAction,
                            String leftIcon, View.OnClickListener leftAction) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout rightBtn = iconBadge(rightIcon, 48, 24, GOLD, CARD, 999);
        rightBtn.setForeground(ripple()); rightBtn.setClickable(true);
        rightBtn.setOnClickListener(rightAction);
        row.addView(rightBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView kick = tv(kicker, 14, GOLD, false);
        kick.setGravity(Gravity.CENTER);
        kick.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        kick.setIncludeFontPadding(false);
        texts.addView(kick);
        TextView big = tv(title, 31, TEXT, true);
        big.setGravity(Gravity.CENTER);
        big.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        big.setIncludeFontPadding(false);
        big.setPadding(0, dp(2), 0, 0);
        texts.addView(big);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout leftBtn = iconBadge(leftIcon, 48, 24, GOLD, CARD, 999);
        leftBtn.setForeground(ripple()); leftBtn.setClickable(true);
        leftBtn.setOnClickListener(leftAction);
        row.addView(leftBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        wrap.addView(row);
        wrap.addView(ornamentDivider());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8); wrap.setLayoutParams(lp);
        return wrap;
    }
    TextView mockSectionLabel(String text) {
        TextView t = tv(text, 14.5f, GOLD, true);
        t.setPadding(dp(4), dp(10), dp(4), dp(8));
        return t;
    }
    // Mockup stat strip: divided columns inside one outlined card.
    LinearLayout mockStatStrip(String[][] cols) {
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setBackground(rounded(CARD, BORDER, 1, 20));
        strip.setElevation(dp(5));
        strip.setPadding(dp(10), dp(14), dp(10), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16); strip.setLayoutParams(lp);
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) {
                View div = new View(this);
                div.setBackgroundColor(BORDER); div.setAlpha(0.45f);
                strip.addView(div, new LinearLayout.LayoutParams(
                        Math.max(1, dp(1)), dp(44)));
            }
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView val = tv(cols[i][0], 23, GOLD, true);
            val.setGravity(Gravity.CENTER);
            val.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            val.setIncludeFontPadding(false);
            cell.addView(val);
            TextView lab = tv(cols[i][1], 13, MUTED, false);
            lab.setGravity(Gravity.CENTER);
            lab.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            lab.setIncludeFontPadding(false);
            lab.setPadding(0, dp(4), 0, 0);
            cell.addView(lab);
            strip.addView(cell, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return strip;
    }
    LinearLayout mockChipsRow(String[] labels, int active,
                              final java.util.function.IntConsumer onPick) {
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button chip = chipButton(labels[i]);
            chip.setTextSize(15);
            styleChip(chip, active == i);
            chip.setOnClickListener(v -> {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                onPick.accept(idx);
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
            if (i > 0) cLp.setMarginStart(dp(9));
            row.addView(chip, cLp);
        }
        hsv.addView(row);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        wrap.addView(hsv);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16); wrap.setLayoutParams(lp);
        return wrap;
    }


    // ---------- v8.2 mockup helpers (home/player/channel/downloads/later) ----------
    LinearLayout mockSectionHead(String title, String action,
                                 View.OnClickListener listener) {
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(tv(title, 21, TEXT, true), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (action != null && !action.isEmpty()) {
            TextView act = tv(action, 14.5f, GOLD, true);
            act.setPadding(dp(8), dp(6), dp(8), dp(6));
            act.setClickable(true); act.setForeground(ripple());
            act.setOnClickListener(listener);
            head.addView(act);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12); head.setLayoutParams(lp);
        return head;
    }
    FrameLayout goldPlayCircle(int sizeDp) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(goldGradient(999));
        f.setElevation(dp(6));
        IconView ic = new IconView("play", ON_GOLD);
        FrameLayout.LayoutParams icLp = new FrameLayout.LayoutParams(
                dp(sizeDp * 45 / 100), dp(sizeDp * 45 / 100));
        icLp.gravity = Gravity.CENTER; f.addView(ic, icLp);
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return f;
    }
    TextView durBadge(String text) {
        TextView t = tv(text, 11.5f, Color.WHITE, true);
        t.setPadding(dp(7), dp(2), dp(7), dp(2));
        t.setIncludeFontPadding(false);
        t.setBackground(rounded(Color.argb(205, 15, 8, 3),
                Color.TRANSPARENT, 0, 7));
        return t;
    }
    EditText mockSearchField(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(15.5f);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        e.setBackground(rounded(CARD, BORDER, 1, 999));
        e.setPadding(dp(20), dp(13), dp(20), dp(13));
        e.setSingleLine(true);
        return e;
    }
    // search pill + gold sliders square, filters cards in place by tag title
    LinearLayout mockSearchRow(String hint,
            final java.util.List<Object[]> taggedCards,
            View.OnClickListener slidersAction) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        final EditText field = mockSearchField(hint);
        row.addView(field, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout sliders = iconBadge("filter", 52, 26, ON_GOLD, GOLD, 16);
        sliders.setBackground(goldGradient(16));
        sliders.setForeground(ripple()); sliders.setClickable(true);
        sliders.setContentDescription("ترتيب وفلترة");
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        slLp.setMarginStart(dp(10)); sliders.setLayoutParams(slLp);
        sliders.setOnClickListener(slidersAction);
        row.addView(sliders);
        field.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) {
                String q = c.toString().trim();
                for (Object[] it : taggedCards) {
                    View card = (View) it[0];
                    String title = (String) it[1];
                    card.setVisibility(q.isEmpty() || title.contains(q)
                            ? View.VISIBLE : View.GONE);
                }
            }
            public void afterTextChanged(Editable e) {}
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14); row.setLayoutParams(lp);
        return row;
    }
    LinearLayout mockDotsMenu(final String[] items,
            final java.util.function.IntConsumer onPick) {
        FrameLayout dots = iconBadge("dots", 42, 20, GOLD, CARD, 999);
        dots.setForeground(ripple()); dots.setClickable(true);
        dots.setContentDescription("اختيارات");
        dots.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setItems(items, (d, w) -> onPick.accept(w)).show());
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(dots, new LinearLayout.LayoutParams(dp(42), dp(42)));
        return wrap;
    }

    // ---------- v5.1 bold redesign: bottom nav + continue + search + settings ----------
    View withBottomNav(View content, int active) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(BG);
        root.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        FrameLayout navWrap = new FrameLayout(this);
        navWrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        navWrap.setBackgroundColor(BG);
        navWrap.setPadding(dp(12), dp(4), dp(12), dp(10));
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        nav.setBackground(rounded(CARD, BORDER, 1, 28));
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));
        nav.setElevation(dp(16));
        String[] icons = {"home", "list", "plus", "chart", "gear"};
        String[] labels = {"الرئيسية", "قوائمي", "", "التقدم", "الإعدادات"};
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            FrameLayout item = new FrameLayout(this);
            item.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            if (i == 2) {
                FrameLayout plus = new FrameLayout(this);
                plus.setBackground(goldGradient(999));
                plus.setElevation(dp(10));
                IconView piv = new IconView("plus", ON_GOLD);
                FrameLayout.LayoutParams pivLp = new FrameLayout.LayoutParams(dp(30), dp(30));
                pivLp.gravity = Gravity.CENTER; plus.addView(piv, pivLp);
                FrameLayout.LayoutParams plusLp = new FrameLayout.LayoutParams(dp(58), dp(58));
                plusLp.gravity = Gravity.CENTER; item.addView(plus, plusLp);
            } else {
                LinearLayout inner = new LinearLayout(this);
                inner.setOrientation(LinearLayout.VERTICAL);
                inner.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                inner.setGravity(Gravity.CENTER);
                inner.setPadding(dp(2), dp(7), dp(2), dp(7));
                if (active == i) inner.setBackground(rounded(NAV_ACTIVE, GOLD, 1, 20));
                IconView ic = new IconView(icons[i], active == i ? GOLD : MUTED);
                LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(27), dp(27));
                icLp.gravity = Gravity.CENTER_HORIZONTAL; inner.addView(ic, icLp);
                TextView lb = tv(labels[i], 12.5f, active == i ? GOLD : MUTED, active == i);
                lb.setGravity(Gravity.CENTER);
                lb.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                lb.setIncludeFontPadding(false);
                lb.setPadding(0, dp(3), 0, 0);
                inner.addView(lb, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                FrameLayout.LayoutParams inLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(64));
                inLp.gravity = Gravity.CENTER; item.addView(inner, inLp);
            }
            item.setOnClickListener(v -> {
                if (idx == 0) showHome();
                else if (idx == 1) showPlaylists();
                else if (idx == 2) showAddByLink();
                else if (idx == 3) showStats();
                else showSettings();
            });
            nav.addView(item, new LinearLayout.LayoutParams(0, dp(68), 1f));
        }
        navWrap.addView(nav, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(navWrap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return root;
    }

    LinearLayout heroHeader(String title, String subtitle, int percent) {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setBackground(gradientHero());
        hero.setElevation(dp(12));
        hero.setPadding(dp(22), dp(22), dp(22), dp(22));
        RingView ring = new RingView(percent);
        hero.addView(ring, new LinearLayout.LayoutParams(dp(98), dp(98)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        texts.setPadding(dp(16), 0, 0, 0);
        texts.addView(tv(title, 32, GOLD, true));
        TextView sub = tv(subtitle, 15, MUTED, false);
        sub.setPadding(0, dp(6), 0, 0);
        texts.addView(sub);
        hero.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(18);
        hero.setLayoutParams(lp);
        return hero;
    }

    void showContinue() {
        rememberScreen("continue", -1);
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(20), dp(18), dp(28));
        // v7.9 mockup: avatar + brand right, search/bell circles left,
        // big title, category chips, poster cards with progress.
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView avatar = tv("س", 24, ON_GOLD, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        avatar.setIncludeFontPadding(false);
        avatar.setPadding(0, 0, 0, dp(3));
        avatar.setBackground(rounded(CARD_NEXT, GOLD, 2, 999));
        avatar.setTextColor(GOLD);
        avatar.setElevation(dp(6));
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        avLp.setMarginEnd(dp(12)); head.addView(avatar, avLp);
        LinearLayout headTexts = new LinearLayout(this);
        headTexts.setOrientation(LinearLayout.VERTICAL);
        headTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        headTexts.addView(tv("مهام يوتيوب", 15, GOLD, true));
        headTexts.addView(tv("مستوى " + levelOf() + " · " + pointsTotal() + " نقطة",
                13.5f, MUTED, false));
        head.addView(headTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout bellBtn = iconBadge("bell", 48, 24, GOLD, CARD, 999);
        bellBtn.setForeground(ripple()); bellBtn.setClickable(true);
        bellBtn.setContentDescription("التنبيهات");
        LinearLayout.LayoutParams bellLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        bellLp.setMarginEnd(dp(10)); head.addView(bellBtn, bellLp);
        bellBtn.setOnClickListener(v -> Toast.makeText(this,
                prefs.getBoolean("reminder_on", false)
                        ? "التذكير اليومي شغال" : "التذكير اليومي واقف، شغّله من الإعدادات",
                Toast.LENGTH_SHORT).show());
        FrameLayout searchBtn = iconBadge("search", 48, 24, GOLD, CARD, 999);
        searchBtn.setForeground(ripple()); searchBtn.setClickable(true);
        searchBtn.setContentDescription("ابحث في قوائمك");
        searchBtn.setOnClickListener(v -> showSearchPage());
        head.addView(searchBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        col.addView(head);
        TextView bigTitle = tv("متابعة المشاهدة", 32, TEXT, true);
        bigTitle.setPadding(0, dp(18), 0, 0);
        col.addView(bigTitle);
        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
        subRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        subRow.setGravity(Gravity.CENTER_VERTICAL);
        subRow.addView(tv("أكمل من حيث توقفت", 15, MUTED, false),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView manage = tv("إدارة القائمة", 14.5f, GOLD, true);
        manage.setClickable(true); manage.setForeground(ripple());
        manage.setPadding(dp(8), dp(6), dp(8), dp(6));
        manage.setOnClickListener(v -> showPlaylists());
        subRow.addView(manage);
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.bottomMargin = dp(14); subRow.setLayoutParams(srLp);
        col.addView(subRow);
        col.addView(mockChipsRow(
                new String[]{"الكل", "لسه في الأول", "قربت تخلص"},
                continueFilter, idx -> { continueFilter = idx; showContinue(); }));

        java.util.List<Object[]> items = new ArrayList<>();
        for (Playlist p : playlists) for (Video v : p.videos) {
            int pos = prefs.getInt("pos_" + v.ytId, 0);
            if (pos <= 5000 || isDone(p, v)) continue;
            int pct = v.durationSecs > 0
                    ? Math.min(100, pos / 1000 * 100 / v.durationSecs) : 0;
            if (continueFilter == 1 && pct >= 50) continue;
            if (continueFilter == 2 && pct < 50) continue;
            items.add(new Object[]{p, v, pos, pct});
        }
        Collections.sort(items, (a, b) -> Long.compare(
                prefs.getLong("lastwatched_" + ((Playlist) b[0]).id, 0),
                prefs.getLong("lastwatched_" + ((Playlist) a[0]).id, 0)));
        for (Object[] it : items) {
            final Playlist p = (Playlist) it[0];
            final Video v = (Video) it[1];
            final int pos = (Integer) it[2];
            final int pct = (Integer) it[3];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setBackground(rounded(CARD, BORDER, 1, 24));
            card.setElevation(dp(7));
            card.setForeground(ripple());
            card.setClickable(true);
            card.setPadding(dp(14), dp(14), dp(14), dp(14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(16); card.setLayoutParams(lp);
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            FrameLayout thumbWrap = new FrameLayout(this);
            clipRounded(thumbWrap, 16);
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(158), dp(100));
            twLp.setMarginEnd(dp(14)); thumbWrap.setLayoutParams(twLp);
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            loadThumb(thumb, v.ytId);
            thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            FrameLayout play = new FrameLayout(this);
            play.setBackground(goldGradient(999)); play.setElevation(dp(6));
            IconView playIc = new IconView("play", ON_GOLD);
            FrameLayout.LayoutParams picLp = new FrameLayout.LayoutParams(dp(22), dp(22));
            picLp.gravity = Gravity.CENTER; play.addView(playIc, picLp);
            FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(dp(46), dp(46));
            playLp.gravity = Gravity.CENTER; thumbWrap.addView(play, playLp);
            TextView remainPill = tv("باقي " + fmtDur(Math.max(0,
                    v.durationSecs - pos / 1000)), 12, TEXT, true);
            remainPill.setPadding(dp(8), dp(3), dp(8), dp(3));
            remainPill.setBackground(rounded(Color.argb(200, 20, 12, 5),
                    Color.TRANSPARENT, 0, 8));
            FrameLayout.LayoutParams rpLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rpLp.gravity = Gravity.BOTTOM | Gravity.START;
            rpLp.setMargins(dp(6), 0, 0, dp(6));
            thumbWrap.addView(remainPill, rpLp);
            topRow.addView(thumbWrap);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout chipRow = new LinearLayout(this);
            chipRow.setOrientation(LinearLayout.HORIZONTAL);
            chipRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            chipRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView plChip = tv(shortPlaylistName(p.title), 12.5f, GOLD, true);
            plChip.setPadding(dp(11), dp(4), dp(11), dp(4));
            plChip.setBackground(rounded(CHIP_BG, BORDER, 1, 999));
            plChip.setMaxLines(1); plChip.setEllipsize(TextUtils.TruncateAt.END);
            chipRow.addView(plChip, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            FrameLayout removeBtn = iconBadge("dots", 36, 20, MUTED, CARD_NEXT, 999);
            removeBtn.setForeground(ripple()); removeBtn.setClickable(true);
            removeBtn.setContentDescription("شيل من أكمل المشاهدة");
            LinearLayout.LayoutParams rmLp = new LinearLayout.LayoutParams(dp(36), dp(36));
            rmLp.setMarginStart(dp(8)); chipRow.addView(removeBtn, rmLp);
            removeBtn.setOnClickListener(x -> new AlertDialog.Builder(this)
                    .setTitle("تشيله من أكمل المشاهدة؟")
                    .setMessage("«" + v.title + "»\nموضعك المحفوظ هيتمسح.")
                    .setPositiveButton("شيله", (d, w) -> {
                        prefs.edit().remove("pos_" + v.ytId).apply();
                        Toast.makeText(this, "اتشال من أكمل المشاهدة",
                                Toast.LENGTH_SHORT).show();
                        showContinue();
                    })
                    .setNegativeButton("خليه", null).show());
            texts.addView(chipRow);
            TextView t = tv(v.title, 18, TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(0, dp(8), 0, 0);
            texts.addView(t);
            TextView info = tv("وقفت عند " + fmtDur(pos / 1000)
                    + " من " + fmtDur(v.durationSecs), 14, MUTED, false);
            info.setPadding(0, dp(6), 0, 0);
            texts.addView(info);
            topRow.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(topRow);
            ProgressBar bar = goldBar(Math.max(v.durationSecs, 1),
                    Math.min(pos / 1000, v.durationSecs));
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(9));
            barLp.topMargin = dp(14); barLp.bottomMargin = dp(8);
            card.addView(bar, barLp);
            LinearLayout pctRow = new LinearLayout(this);
            pctRow.setOrientation(LinearLayout.HORIZONTAL);
            pctRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            pctRow.addView(tv("تمت المشاهدة " + pct + "%", 14, GOLD, true),
                    new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            pctRow.addView(tv("باقي " + fmtRemain(Math.max(0,
                    v.durationSecs - pos / 1000)), 13.5f, MUTED, false));
            card.addView(pctRow);
            card.setOnClickListener(view -> showPlayer(p, v));
            col.addView(card);
        }
        if (items.isEmpty()) {
            LinearLayout empty = designedCard();
            TextView e1 = tv("لسه مفيش فيديو واقف في النص", 19, TEXT, true);
            e1.setGravity(Gravity.CENTER);
            e1.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            empty.addView(e1);
            TextView e2 = tv("شغّل أي فيديو واخرج، وهتلاقيه هنا مستنيك تكمل من نفس الحتة.",
                    14.5f, MUTED, false);
            e2.setGravity(Gravity.CENTER);
            e2.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            e2.setPadding(0, dp(8), 0, dp(14));
            empty.addView(e2);
            Button go = goldButton("افتح قوائمي");
            go.setOnClickListener(v -> showPlaylists());
            empty.addView(go);
            col.addView(empty);
        }
        // mockup bottom banner
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setBackground(gradientHero());
        banner.setElevation(dp(8));
        banner.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams banLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        banLp.bottomMargin = dp(16); banner.setLayoutParams(banLp);
        LinearLayout banTexts = new LinearLayout(this);
        banTexts.setOrientation(LinearLayout.VERTICAL);
        banTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        banTexts.addView(tv("استمتع بكل جديد", 19, TEXT, true));
        TextView banSub = tv("قوائمك كلها مستنياك، اختار وكمّل", 13.5f, MUTED, false);
        banSub.setPadding(0, dp(3), 0, 0);
        banTexts.addView(banSub);
        banner.addView(banTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView discover = metaPill("اكتشف الآن ‹", true);
        discover.setClickable(true); discover.setForeground(ripple());
        discover.setOnClickListener(v -> showPlaylists());
        banner.addView(discover);
        col.addView(banner);
        TextView ver = tv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setGravity(Gravity.CENTER);
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 1));
    }


    // v6.8 simple charts for التقدم (approved mockup): donut + bars + weekly activity
    String shortPlaylistName(String title) {
        String t = title;
        int cut = t.indexOf(" - ");
        if (cut > 0) t = t.substring(0, cut);
        cut = t.indexOf(" | ");
        if (cut > 0) t = t.substring(0, cut);
        if (t.length() > 24) t = t.substring(0, 23) + "…";
        return t;
    }
    LinearLayout legendRow(int dotColor, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        View dot = new View(this);
        dot.setBackground(rounded(dotColor, dotColor, 0, 999));
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(12), dp(12));
        dLp.setMarginEnd(dp(10)); row.addView(dot, dLp);
        row.addView(tv(label, 15.5f, MUTED, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv(value, 16.5f, TEXT, true));
        return row;
    }
    LinearLayout overallDonutCard(int done, int total) {
        int pct = total == 0 ? 0 : done * 100 / total;
        LinearLayout card = designedCard();
        card.addView(cardHeader("chart", "نسبة تقدمك الكلي", "خلصت " + done + " من " + total + " فيديو"));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body.setGravity(Gravity.CENTER_VERTICAL);
        body.setPadding(0, dp(6), 0, dp(4));
        RingView ring = new RingView(pct);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(148), dp(148));
        rLp.setMarginEnd(dp(18)); body.addView(ring, rLp);
        LinearLayout legend = new LinearLayout(this);
        legend.setOrientation(LinearLayout.VERTICAL);
        legend.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        legend.addView(legendRow(GOLD, "خلصته", done + " فيديو"));
        legend.addView(divider());
        legend.addView(legendRow(BORDER, "المتبقي", (total - done) + " فيديو"));
        legend.addView(divider());
        legend.addView(legendRow(MUTED, "كل الفيديوهات", total + " فيديو"));
        body.addView(legend, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(body);
        return card;
    }
    LinearLayout playlistBarsCard() {
        LinearLayout card = designedCard();
        card.addView(cardHeader("list", "تقدم كل قائمة", "دوس على أي قائمة عشان تفتحها"));
        boolean firstRow = true;
        for (final Playlist p : playlists) {
            int d = doneCount(p), t = p.videos.size();
            int pct = t == 0 ? 0 : d * 100 / t;
            if (!firstRow) card.addView(divider());
            firstRow = false;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setPadding(dp(2), dp(10), dp(2), dp(10));
            row.setForeground(ripple());
            row.setClickable(true);
            LinearLayout nameRow = new LinearLayout(this);
            nameRow.setOrientation(LinearLayout.HORIZONTAL);
            nameRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            nameRow.setGravity(Gravity.CENTER_VERTICAL);
            FrameLayout tw = new FrameLayout(this);
            clipRounded(tw, 12);
            tw.setBackground(rounded(CHIP_BG, BORDER, 1, 12));
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            if (!p.videos.isEmpty()) loadThumb(thumb, p.videos.get(0).ytId);
            tw.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(72), dp(50));
            twLp.setMarginEnd(dp(12)); nameRow.addView(tw, twLp);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView name = tv(p.title, 15.5f, TEXT, true);
            name.setMaxLines(2); name.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(name);
            TextView sub = tv(d + " من " + t + " فيديو"
                    + (t - d > 0 ? " · فاضل " + (t - d) : " · كملتها كلها"),
                    13, MUTED, false);
            sub.setPadding(0, dp(3), 0, 0); texts.addView(sub);
            nameRow.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView pctPill = metaPill(pct + "%", pct >= 100);
            LinearLayout.LayoutParams ppLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            ppLp.setMarginStart(dp(10)); pctPill.setLayoutParams(ppLp);
            nameRow.addView(pctPill);
            row.addView(nameRow);
            ProgressBar bar = goldBar(100, pct);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
            barLp.topMargin = dp(10); row.addView(bar, barLp);
            row.setOnClickListener(v -> { filter = 0; scrollYPlaylist = 0; showPlaylist(p); });
            card.addView(row);
        }
        return card;
    }
    LinearLayout weeklyActivityCard() {
        LinearLayout card = designedCard();
        card.addView(cardHeader("calendar", "نشاطك الأسبوعي", "فيديوهات خلصتها كل يوم"));
        String[] dayNames = {"", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
        int[] counts = new int[7];
        String[] labels = new String[7];
        int max = 0, sum = 0;
        for (int i = 0; i < 7; i++) {
            long when = System.currentTimeMillis() - (long) i * 86400000L;
            int dn = dayNum(when);
            java.util.Calendar c = java.util.Calendar.getInstance();
            c.setTimeInMillis(when);
            labels[i] = i == 0 ? "النهاردة" : dayNames[c.get(java.util.Calendar.DAY_OF_WEEK)];
            int n = 0;
            for (Playlist p : playlists) for (Video v : p.videos) {
                if (isDone(p, v) && prefs.getInt("doneat_" + p.id + "_" + v.position, 0) == dn) n++;
            }
            counts[i] = n; sum += n; if (n > max) max = n;
        }
        LinearLayout bars = new LinearLayout(this);
        bars.setOrientation(LinearLayout.HORIZONTAL);
        bars.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bars.setGravity(Gravity.BOTTOM);
        bars.setPadding(0, dp(10), 0, 0);
        for (int i = 0; i < 7; i++) {
            LinearLayout colBar = new LinearLayout(this);
            colBar.setOrientation(LinearLayout.VERTICAL);
            colBar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            colBar.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            TextView val = tv(counts[i] > 0 ? "" + counts[i] : "", 13.5f,
                    i == 0 ? GOLD : MUTED, true);
            val.setGravity(Gravity.CENTER);
            val.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            colBar.addView(val, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            int h = max == 0 ? 6 : 6 + (int) (104f * counts[i] / max);
            View bar = new View(this);
            bar.setBackground(i == 0 || counts[i] == max && max > 0
                    ? goldGradient(8) : rounded(CHIP_BG, BORDER, 1, 8));
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(30), dp(h));
            bLp.topMargin = dp(5); bLp.bottomMargin = dp(8);
            bLp.gravity = Gravity.CENTER_HORIZONTAL;
            colBar.addView(bar, bLp);
            TextView lab = tv(labels[i], 12, i == 0 ? GOLD : MUTED, i == 0);
            lab.setGravity(Gravity.CENTER);
            lab.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            lab.setMaxLines(1);
            colBar.addView(lab, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            bars.addView(colBar, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        card.addView(bars);
        TextView note = tv(sum == 0
                ? "لسه مفيش فيديوهات خلصتها الأسبوع ده، ابدأ بواحد النهاردة"
                : "خلصت " + sum + " فيديو في آخر 7 أيام", 13.5f, MUTED, false);
        note.setGravity(Gravity.CENTER);
        note.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        note.setPadding(0, dp(12), 0, 0);
        card.addView(note);
        return card;
    }

    // ---------- v7.8: stats screen redesigned literally like Saad's mockup ----------
    int finishedBetweenDays(int fromDay, int toDay) {
        int n = 0;
        for (Playlist p : playlists) for (Video v : p.videos) {
            int da = prefs.getInt("doneat_" + p.id + "_" + v.position, 0);
            if (da >= fromDay && da <= toDay && isDone(p, v)) n++;
        }
        return n;
    }
    int finishedInPeriod() {
        long now = System.currentTimeMillis();
        if (statsPeriod == 0) return finishedBetweenDays(dayNum(now), dayNum(now));
        if (statsPeriod == 1) return finishedLast7Days();
        if (statsPeriod == 2) return finishedThisMonth();
        int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        return finishedBetweenDays(year * 10000 + 101, year * 10000 + 1231);
    }
    String statsPeriodLabel() {
        String[] labels = {"اليوم", "هذا الأسبوع", "هذا الشهر", "هذه السنة"};
        return labels[Math.max(0, Math.min(3, statsPeriod))];
    }
    int inProgressVideos() {
        int n = 0;
        for (Playlist p : playlists) for (Video v : p.videos)
            if (!isDone(p, v) && prefs.getInt("pos_" + v.ytId, 0) > 5000) n++;
        return n;
    }
    LinearLayout statsMockCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setBackground(rounded(CARD, BORDER, 1, 22));
        card.setElevation(dp(6));
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14); card.setLayoutParams(lp);
        return card;
    }
    TextView centerTv(String text, float size, int color, boolean bold) {
        TextView t = tv(text, size, color, bold);
        t.setGravity(Gravity.CENTER);
        t.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        t.setIncludeFontPadding(false);
        return t;
    }
    int statsGreen() {
        return Color.parseColor(lightTheme ? "#15803D" : "#4ADE80");
    }

    void showStats() {
        rememberScreen("stats", -1);
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(16), dp(18), dp(16), dp(28));
        int total = 0, done = 0;
        for (Playlist p : playlists) { total += p.videos.size(); done += doneCount(p); }
        int pct = total == 0 ? 0 : done * 100 / total;
        int periodDone = finishedInPeriod();
        int challenge = challengeDone();

        // --- mockup top: greeting (avatar + name right, calendar + bell left) ---
        LinearLayout greet = new LinearLayout(this);
        greet.setOrientation(LinearLayout.HORIZONTAL);
        greet.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        greet.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams greetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        greetLp.bottomMargin = dp(16); greet.setLayoutParams(greetLp);
        TextView avatar = centerTv("س", 26, GOLD, true);
        avatar.setBackground(rounded(CARD, GOLD, 2, 999));
        avatar.setElevation(dp(6));
        avatar.setPadding(0, 0, 0, dp(3));
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(58), dp(58));
        avLp.setMarginEnd(dp(12)); greet.addView(avatar, avLp);
        LinearLayout greetTexts = new LinearLayout(this);
        greetTexts.setOrientation(LinearLayout.VERTICAL);
        greetTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        greetTexts.addView(tv(hour < 12 ? "صباح الخير،" : "مساء الخير،", 14, MUTED, false));
        greetTexts.addView(tv("سعد", 27, TEXT, true));
        TextView greetSub = tv("إليك ملخص إنجازاتك " + statsPeriodLabel(), 13.5f, MUTED, false);
        greetSub.setPadding(0, dp(2), 0, 0);
        greetTexts.addView(greetSub);
        greet.addView(greetTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout calBtn = iconBadge("calendar", 48, 24, GOLD, CARD, 999);
        calBtn.setForeground(ripple()); calBtn.setClickable(true);
        calBtn.setContentDescription("التقرير الشهري");
        LinearLayout.LayoutParams calLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        calLp.setMarginEnd(dp(10)); calBtn.setLayoutParams(calLp);
        calBtn.setOnClickListener(v -> {
            statsMonthlyOpen = !statsMonthlyOpen;
            Toast.makeText(this, statsMonthlyOpen
                    ? "التقرير الشهري مفتوح تحت في تفاصيل تقدمك"
                    : "اتقفل التقرير الشهري", Toast.LENGTH_SHORT).show();
            showStats();
        });
        greet.addView(calBtn);
        FrameLayout bellBtn = iconBadge("bell", 48, 24, GOLD, CARD, 999);
        bellBtn.setForeground(ripple()); bellBtn.setClickable(true);
        bellBtn.setContentDescription("التنبيهات");
        bellBtn.setOnClickListener(v -> Toast.makeText(this,
                prefs.getBoolean("reminder_on", false)
                        ? "التذكير اليومي شغال" : "التذكير اليومي واقف، شغّله من الإعدادات",
                Toast.LENGTH_SHORT).show());
        greet.addView(bellBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        col.addView(greet);

        // --- mockup period tabs: current-period label + يوم/أسبوع/شهر/سنة ---
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        tabs.setGravity(Gravity.CENTER_VERTICAL);
        tabs.setBackground(rounded(CARD, BORDER, 1, 999));
        tabs.setElevation(dp(5));
        tabs.setPadding(dp(5), dp(5), dp(5), dp(5));
        LinearLayout.LayoutParams tabsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabsLp.bottomMargin = dp(14); tabs.setLayoutParams(tabsLp);
        TextView periodLabel = centerTv(statsPeriodLabel() + "  ⌄", 15, GOLD, true);
        periodLabel.setPadding(dp(8), dp(10), dp(8), dp(10));
        periodLabel.setForeground(ripple()); periodLabel.setClickable(true);
        periodLabel.setOnClickListener(v -> {
            statsPeriod = (statsPeriod + 1) % 4; showStats();
        });
        tabs.addView(periodLabel, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.35f));
        String[] tabNames = {"يوم", "أسبوع", "شهر", "سنة"};
        for (int i = 0; i < tabNames.length; i++) {
            final int pi = i;
            boolean selected = statsPeriod == i;
            TextView tab = centerTv(tabNames[i], 15,
                    selected ? ON_GOLD : MUTED, selected);
            tab.setPadding(dp(4), dp(10), dp(4), dp(10));
            if (selected) {
                tab.setBackground(goldGradient(999));
                tab.setElevation(dp(4));
            }
            tab.setForeground(ripple()); tab.setClickable(true);
            tab.setOnClickListener(v -> { statsPeriod = pi; showStats(); });
            tabs.addView(tab, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(tabs);

        // --- mockup 3 stat cards: نقاطي / وقت مشاهدتك / فيديوهات منجزة ---
        long watchMins = totalWatchMs() / 60000;
        String watchValue = watchMins >= 60
                ? String.format(Locale.US, "%.1f", watchMins / 60f) + " ساعة"
                : watchMins > 0 ? watchMins + " دقيقة" : "أقل من دقيقة";
        int points = pointsTotal();
        String[][] kpis = {
                {"star", "نقاطي", String.format(Locale.US, "%,d", points),
                        "↑ +" + (periodDone * 10) + " نقطة", statsPeriodLabel()},
                {"clock", "وقت مشاهدتك", watchValue,
                        "الشهر ده: " + monthlyWatchText(), "وقت حقيقي جوّه التطبيق"},
                {"check", "فيديوهات منجزة", "" + periodDone,
                        "↑ من أصل " + done + " الكلي", statsPeriodLabel()}};
        LinearLayout kpiRow = new LinearLayout(this);
        kpiRow.setOrientation(LinearLayout.HORIZONTAL);
        kpiRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams kpiRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        kpiRowLp.bottomMargin = dp(14); kpiRow.setLayoutParams(kpiRowLp);
        for (int i = 0; i < kpis.length; i++) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setBackground(rounded(CARD, BORDER, 1, 20));
            cell.setElevation(dp(6));
            cell.setPadding(dp(12), dp(13), dp(12), dp(12));
            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            FrameLayout circ = iconBadge(kpis[i][0], 38, 21,
                    i == 0 ? ON_GOLD : GOLD, i == 0 ? GOLD : CHIP_BG, 999);
            if (i == 0) circ.setBackground(goldGradient(999));
            LinearLayout.LayoutParams circLp = new LinearLayout.LayoutParams(dp(38), dp(38));
            circLp.setMarginEnd(dp(8)); circ.setLayoutParams(circLp);
            top.addView(circ);
            TextView lab = tv(kpis[i][1], 13.5f, MUTED, true);
            lab.setMaxLines(2);
            top.addView(lab, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            cell.addView(top);
            TextView val = tv(kpis[i][2], 25, TEXT, true);
            val.setMaxLines(1); val.setEllipsize(TextUtils.TruncateAt.END);
            val.setIncludeFontPadding(false);
            val.setPadding(0, dp(9), 0, dp(3));
            cell.addView(val);
            TextView green = tv(kpis[i][3], 12.5f, statsGreen(), true);
            green.setMaxLines(1); green.setEllipsize(TextUtils.TruncateAt.END);
            cell.addView(green);
            TextView sub = tv(kpis[i][4], 11.5f, MUTED, false);
            sub.setMaxLines(1); sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setPadding(0, dp(2), 0, 0);
            cell.addView(sub);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) cLp.setMarginStart(dp(10));
            kpiRow.addView(cell, cLp);
        }
        col.addView(kpiRow);
        col.addView(levelCard());
        col.addView(goalCard());

        // --- mockup middle: تقدم المهام (donut) + هدف الأسبوع side by side ---
        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        mid.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        midLp.bottomMargin = dp(14); mid.setLayoutParams(midLp);

        LinearLayout progCard = statsMockCard();
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(0, dp(252), 1.35f);
        progLp.bottomMargin = 0; progCard.setLayoutParams(progLp);
        LinearLayout progHead = new LinearLayout(this);
        progHead.setOrientation(LinearLayout.HORIZONTAL);
        progHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        progHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout progTitles = new LinearLayout(this);
        progTitles.setOrientation(LinearLayout.VERTICAL);
        progTitles.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        progTitles.addView(tv("تقدم المهام", 18, TEXT, true));
        progTitles.addView(tv("نسبة الإنجاز", 12.5f, MUTED, false));
        progHead.addView(progTitles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pctChip = centerTv(pct + "% ↗", 12.5f, GOLD, true);
        pctChip.setPadding(dp(10), dp(5), dp(10), dp(5));
        pctChip.setBackground(rounded(CHIP_BG, BORDER, 1, 999));
        progHead.addView(pctChip);
        progCard.addView(progHead);
        LinearLayout progBody = new LinearLayout(this);
        progBody.setOrientation(LinearLayout.HORIZONTAL);
        progBody.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        progBody.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams progBodyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        progBodyLp.topMargin = dp(8); progBody.setLayoutParams(progBodyLp);
        RingView ring = new RingView(pct);
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(dp(126), dp(126));
        ringLp.setMarginEnd(dp(12)); progBody.addView(ring, ringLp);
        LinearLayout legend = new LinearLayout(this);
        legend.setOrientation(LinearLayout.VERTICAL);
        legend.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        String[][] legendRows = {
                {"منجزة", done + " فيديو"},
                {"قيد التنفيذ", inProgressVideos() + " فيديو"},
                {"متبقية", (total - done) + " فيديو"}};
        int[] legendDots = {GOLD, BORDER, MUTED};
        for (int i = 0; i < legendRows.length; i++) {
            LinearLayout lr = new LinearLayout(this);
            lr.setOrientation(LinearLayout.HORIZONTAL);
            lr.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            lr.setPadding(0, dp(6), 0, dp(6));
            View dot = new View(this);
            dot.setBackground(rounded(legendDots[i], legendDots[i], 0, 999));
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(11), dp(11));
            dLp.setMarginEnd(dp(9)); dLp.topMargin = dp(6);
            lr.addView(dot, dLp);
            LinearLayout lt = new LinearLayout(this);
            lt.setOrientation(LinearLayout.VERTICAL);
            lt.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            lt.addView(tv(legendRows[i][0], 14, TEXT, true));
            lt.addView(tv(legendRows[i][1], 12.5f, MUTED, false));
            lr.addView(lt);
            legend.addView(lr);
        }
        progBody.addView(legend, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        progCard.addView(progBody);
        mid.addView(progCard);

        LinearLayout goalCard2 = statsMockCard();
        LinearLayout.LayoutParams goalLp = new LinearLayout.LayoutParams(0, dp(252), 1f);
        goalLp.bottomMargin = 0; goalLp.setMarginStart(dp(12));
        goalCard2.setLayoutParams(goalLp);
        goalCard2.setForeground(ripple()); goalCard2.setClickable(true);
        goalCard2.setOnClickListener(v -> Toast.makeText(this, challengeText(),
                Toast.LENGTH_LONG).show());
        LinearLayout goalHead = new LinearLayout(this);
        goalHead.setOrientation(LinearLayout.HORIZONTAL);
        goalHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        goalHead.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout trophy = iconBadge("trophy", 38, 22, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        trLp.setMarginEnd(dp(9)); trophy.setLayoutParams(trLp);
        goalHead.addView(trophy);
        goalHead.addView(tv("هدف الأسبوع", 17, TEXT, true));
        goalCard2.addView(goalHead);
        TextView goalBig = centerTv(Math.min(challenge, 5) + " / 5", 36, TEXT, true);
        goalBig.setPadding(0, dp(16), 0, dp(4));
        goalCard2.addView(goalBig);
        goalCard2.addView(centerTv("فيديوهات الأسبوع", 13.5f, MUTED, false));
        ProgressBar goalBar = goldBar(5, Math.min(challenge, 5));
        LinearLayout.LayoutParams gbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        gbLp.topMargin = dp(16); gbLp.bottomMargin = dp(10);
        goalBar.setLayoutParams(gbLp);
        goalCard2.addView(goalBar);
        goalCard2.addView(centerTv(challenge >= 5 ? "كسبت تحدي الأسبوع"
                : "متبقي " + (5 - challenge) + " فيديو", 13.5f, MUTED, false));
        LinearLayout flameRow = new LinearLayout(this);
        flameRow.setOrientation(LinearLayout.HORIZONTAL);
        flameRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        flameRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams frLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        frLp.topMargin = dp(12); flameRow.setLayoutParams(frLp);
        IconView flame = new IconView("flame", GOLD);
        LinearLayout.LayoutParams flLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        flLp.setMarginEnd(dp(6)); flameRow.addView(flame, flLp);
        flameRow.addView(tv("استمر! · سلسلة " + displayStreak() + " يوم", 13.5f, GOLD, true));
        goalCard2.addView(flameRow);
        mid.addView(goalCard2);
        col.addView(mid);

        // --- mockup نشاطك اليومي: gold bars, chronological right-to-left ---
        LinearLayout actCard = statsMockCard();
        LinearLayout actHead = new LinearLayout(this);
        actHead.setOrientation(LinearLayout.HORIZONTAL);
        actHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        actHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout actTitles = new LinearLayout(this);
        actTitles.setOrientation(LinearLayout.VERTICAL);
        actTitles.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        actTitles.addView(tv("نشاطك اليومي", 18, TEXT, true));
        actTitles.addView(tv("عدد الفيديوهات المنجزة", 12.5f, MUTED, false));
        actHead.addView(actTitles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        int last7 = finishedLast7Days();
        int prev7 = finishedBetweenDays(
                dayNum(System.currentTimeMillis() - 13L * 86400000L),
                dayNum(System.currentTimeMillis() - 7L * 86400000L));
        String actChipText = prev7 > 0
                ? ((last7 - prev7) * 100 / prev7 >= 0 ? "+" : "")
                        + ((last7 - prev7) * 100 / prev7) + "% ↗"
                : "+" + last7 + " فيديو ↗";
        TextView actChip = centerTv(actChipText, 12.5f, statsGreen(), true);
        actChip.setPadding(dp(10), dp(5), dp(10), dp(5));
        actChip.setBackground(rounded(CHIP_BG, BORDER, 1, 999));
        actHead.addView(actChip);
        actCard.addView(actHead);
        String[] dayNames = {"", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
        int[] counts = new int[7];
        String[] labels = new String[7];
        int max = 0, sum = 0;
        for (int i = 0; i < 7; i++) {
            long when = System.currentTimeMillis() - (long) (6 - i) * 86400000L;
            int dn = dayNum(when);
            java.util.Calendar c = java.util.Calendar.getInstance();
            c.setTimeInMillis(when);
            labels[i] = dayNames[c.get(java.util.Calendar.DAY_OF_WEEK)];
            int n = 0;
            for (Playlist p : playlists) for (Video v : p.videos)
                if (isDone(p, v) && prefs.getInt("doneat_" + p.id + "_" + v.position, 0) == dn) n++;
            counts[i] = n; sum += n; if (n > max) max = n;
        }
        LinearLayout bars = new LinearLayout(this);
        bars.setOrientation(LinearLayout.HORIZONTAL);
        bars.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bars.setGravity(Gravity.BOTTOM);
        LinearLayout.LayoutParams barsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barsLp.topMargin = dp(14); bars.setLayoutParams(barsLp);
        for (int i = 0; i < 7; i++) {
            boolean today = i == 6;
            LinearLayout colBar = new LinearLayout(this);
            colBar.setOrientation(LinearLayout.VERTICAL);
            colBar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            colBar.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            if (counts[i] > 0 && (counts[i] == max || today)) {
                TextView bubble = centerTv("" + counts[i], 12.5f, ON_GOLD, true);
                bubble.setPadding(dp(9), dp(3), dp(9), dp(3));
                bubble.setBackground(goldGradient(8));
                bubble.setElevation(dp(4));
                LinearLayout.LayoutParams bubLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bubLp.bottomMargin = dp(6); bubLp.gravity = Gravity.CENTER_HORIZONTAL;
                bubble.setLayoutParams(bubLp);
                colBar.addView(bubble);
            } else {
                TextView val = centerTv(counts[i] > 0 ? "" + counts[i] : " ", 12.5f, MUTED, true);
                LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                valLp.bottomMargin = dp(6); val.setLayoutParams(valLp);
                colBar.addView(val);
            }
            int h = max == 0 ? 14 : 14 + (int) (96f * counts[i] / max);
            View bar = new View(this);
            if (today || (max > 0 && counts[i] == max)) {
                bar.setBackground(goldGradient(9));
                bar.setElevation(dp(5));
            } else {
                bar.setBackground(rounded(BORDER, BORDER, 0, 9));
                bar.setAlpha(0.55f);
            }
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(32), dp(h));
            bLp.gravity = Gravity.CENTER_HORIZONTAL;
            colBar.addView(bar, bLp);
            bars.addView(colBar, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        actCard.addView(bars);
        View baseline = new View(this);
        baseline.setBackgroundColor(BORDER);
        baseline.setAlpha(0.45f);
        LinearLayout.LayoutParams baseLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        baseLp.topMargin = dp(8); baseLp.bottomMargin = dp(8);
        baseline.setLayoutParams(baseLp);
        actCard.addView(baseline);
        LinearLayout dayRow = new LinearLayout(this);
        dayRow.setOrientation(LinearLayout.HORIZONTAL);
        dayRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (int i = 0; i < 7; i++) {
            boolean today = i == 6;
            TextView lab = centerTv(today ? "النهاردة" : labels[i], 11.5f,
                    today ? GOLD : MUTED, today);
            lab.setMaxLines(1); lab.setEllipsize(TextUtils.TruncateAt.END);
            dayRow.addView(lab, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        actCard.addView(dayRow);
        if (sum == 0) {
            TextView note = centerTv("لسه مفيش فيديوهات خلصتها الأسبوع ده، ابدأ بواحد النهاردة",
                    13, MUTED, false);
            note.setPadding(0, dp(10), 0, 0);
            actCard.addView(note);
        }
        col.addView(actCard);

        // --- mockup الإنجازات row + عرض الكل ---
        LinearLayout achHead = new LinearLayout(this);
        achHead.setOrientation(LinearLayout.HORIZONTAL);
        achHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        achHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams achHeadLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        achHeadLp.bottomMargin = dp(12); achHeadLp.topMargin = dp(2);
        achHead.setLayoutParams(achHeadLp);
        achHead.addView(tv("الإنجازات", 20, TEXT, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView showAll = tv("عرض الكل ‹", 14, GOLD, true);
        showAll.setPadding(dp(8), dp(6), dp(8), dp(6));
        showAll.setForeground(ripple()); showAll.setClickable(true);
        showAll.setContentDescription("افتح إنجازاتي");
        showAll.setOnClickListener(v -> showAchievements());
        achHead.addView(showAll);
        col.addView(achHead);
        java.util.List<String[]> badges = allBadges();
        int[] pick = {6, 2, 10, 9};
        String[][] pickTitles = {
                {"7 أيام", "متتالية"}, {"50 فيديو", "منجزة"},
                {"أول قائمة", "كاملة"}, {"هدف", "أسبوعي"}};
        LinearLayout achRow = new LinearLayout(this);
        achRow.setOrientation(LinearLayout.HORIZONTAL);
        achRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams achRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        achRowLp.bottomMargin = dp(14); achRow.setLayoutParams(achRowLp);
        for (int i = 0; i < pick.length; i++) {
            String[] b = badges.get(Math.min(pick[i], badges.size() - 1));
            boolean got = "1".equals(b[3]);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(rounded(got ? CHIP_BG : CARD, got ? GOLD : BORDER,
                    got ? 2 : 1, 20));
            cell.setElevation(got ? dp(9) : dp(4));
            cell.setPadding(dp(6), dp(14), dp(6), dp(12));
            if (!got) cell.setAlpha(0.78f);
            cell.setForeground(ripple()); cell.setClickable(true);
            cell.setOnClickListener(v -> showAchievements());
            FrameLayout circ = iconBadge(got ? b[0] : "lock", 50, 26,
                    got ? ON_GOLD : GOLD, got ? GOLD : CHIP_BG, 999);
            if (got) circ.setBackground(goldGradient(999));
            cell.addView(circ);
            TextView t1 = centerTv(pickTitles[i][0], 14.5f, TEXT, true);
            t1.setMaxLines(1); t1.setEllipsize(TextUtils.TruncateAt.END);
            t1.setPadding(0, dp(9), 0, dp(2));
            cell.addView(t1);
            TextView t2 = centerTv(pickTitles[i][1], 12.5f, MUTED, false);
            t2.setMaxLines(1); t2.setEllipsize(TextUtils.TruncateAt.END);
            cell.addView(t2);
            TextView prog = centerTv(got ? "كسبتها" : b[4], 11.5f,
                    got ? GOLD : MUTED, true);
            prog.setPadding(dp(8), dp(3), dp(8), dp(3));
            prog.setBackground(rounded(CHIP_BG, BORDER, 1, 999));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pLp.topMargin = dp(8); pLp.gravity = Gravity.CENTER_HORIZONTAL;
            prog.setLayoutParams(pLp);
            cell.addView(prog);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) cLp.setMarginStart(dp(10));
            achRow.addView(cell, cLp);
        }
        col.addView(achRow);
        if (statsAchOpen) col.addView(achievementsCard());

        // --- mockup report banner ---
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setBackground(gradientHero());
        banner.setElevation(dp(10));
        banner.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bannerLp.bottomMargin = dp(16); banner.setLayoutParams(bannerLp);
        LinearLayout bannerTexts = new LinearLayout(this);
        bannerTexts.setOrientation(LinearLayout.VERTICAL);
        bannerTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bannerTexts.addView(tv(last7 > 0 ? "أنت في أفضل حالاتك!" : "بداية أسبوعك من هنا!",
                19, TEXT, true));
        TextView bannerSub = tv(last7 > 0
                ? "خلصت " + last7 + " فيديو آخر 7 أيام، كمل على نفس النفس"
                : "خلّص أول فيديو الأسبوع ده وابدأ سلسلتك", 13, MUTED, false);
        bannerSub.setPadding(0, dp(4), 0, 0);
        bannerTexts.addView(bannerSub);
        banner.addView(bannerTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        IconView bannerIcon = new IconView("chart", GOLD);
        LinearLayout.LayoutParams biLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        biLp.setMarginStart(dp(10)); biLp.setMarginEnd(dp(12));
        banner.addView(bannerIcon, biLp);
        TextView reportBtn = centerTv(statsReportOpen ? "اقفل التقرير" : "عرض التقرير ‹",
                14, ON_GOLD, true);
        reportBtn.setPadding(dp(16), dp(11), dp(16), dp(11));
        reportBtn.setBackground(goldGradient(999));
        reportBtn.setElevation(dp(6));
        reportBtn.setForeground(ripple()); reportBtn.setClickable(true);
        reportBtn.setOnClickListener(v -> {
            statsReportOpen = !statsReportOpen; showStats();
        });
        banner.addView(reportBtn);
        col.addView(banner);
        if (statsReportOpen) col.addView(weeklyReportCard());

        // --- details below (all previous stats features stay accessible) ---
        LinearLayout detailsHead = new LinearLayout(this);
        detailsHead.setOrientation(LinearLayout.HORIZONTAL);
        detailsHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        detailsHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams dhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dhLp.bottomMargin = dp(12); dhLp.topMargin = dp(4);
        detailsHead.setLayoutParams(dhLp);
        FrameLayout dhBadge = iconBadge("list", 40, 21, GOLD, CHIP_BG, 999);
        LinearLayout.LayoutParams dhbLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        dhbLp.setMarginEnd(dp(10)); dhBadge.setLayoutParams(dhbLp);
        detailsHead.addView(dhBadge);
        detailsHead.addView(tv("تفاصيل تقدمك", 20, TEXT, true));
        col.addView(detailsHead);
        col.addView(playlistBarsCard());
        int weekAgo = dayNum(System.currentTimeMillis() - 6L * 86400000L);
        String[] goalDays = prefs.getString("goal_days", "").split(",");
        int watchWeek = 0, watchTotal = 0;
        for (String d : goalDays) {
            if (d.trim().isEmpty()) continue;
            watchTotal++;
            try { if (Integer.parseInt(d.trim()) >= weekAgo) watchWeek++; }
            catch (Exception ignored) {}
        }
        LinearLayout summary = designedCard();
        summary.addView(cardHeader("chart", "آخر 7 أيام", "نشاطك الأسبوع ده"));
        LinearLayout miniRow = new LinearLayout(this);
        miniRow.setOrientation(LinearLayout.HORIZONTAL);
        miniRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        mrLp.topMargin = dp(4); mrLp.bottomMargin = dp(6);
        miniRow.setLayoutParams(mrLp);
        String[][] minis = {
                {"play", "" + last7, "فيديوهات خلصتها"},
                {"calendar", "" + watchWeek, "أيام مشاهدة"},
                {"flame", displayStreak() + " يوم", "سلسلة أيامك"}};
        for (int mi = 0; mi < minis.length; mi++) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(rounded(CHIP_BG, BORDER, 1, 16));
            cell.setPadding(dp(8), dp(13), dp(8), dp(13));
            FrameLayout circ = iconBadge(minis[mi][0], 40, 21,
                    mi == 0 ? ON_GOLD : GOLD, CHIP_BG, 999);
            if (mi == 0) circ.setBackground(goldGradient(999));
            LinearLayout.LayoutParams circLp = new LinearLayout.LayoutParams(dp(40), dp(40));
            circLp.gravity = Gravity.CENTER_HORIZONTAL;
            cell.addView(circ, circLp);
            TextView mv = centerTv(minis[mi][1], 21, TEXT, true);
            mv.setPadding(0, dp(8), 0, 0); cell.addView(mv);
            TextView ml = centerTv(minis[mi][2], 12.5f, MUTED, false);
            ml.setPadding(0, dp(3), 0, 0); cell.addView(ml);
            if (mi == 2) {
                cell.setForeground(ripple()); cell.setClickable(true);
                cell.setContentDescription("افتح سلسلة أيامي");
                cell.setOnClickListener(v -> showStreak());
            }
            LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (mi > 0) cellLp.setMarginStart(dp(10));
            miniRow.addView(cell, cellLp);
        }
        summary.addView(miniRow);
        summary.addView(statRow("calendar", "أيام مشاهدة (المجموع)",
                watchTotal + " يوم"));
        summary.addView(statRow(goalDoneToday() ? "check" : "flag", "هدفك اليومي",
                goalDoneToday() ? "خلصته النهاردة" : "لسه ما خلصتش"));
        summary.addView(divider());
        summary.addView(statRow("clock", "وقت مشاهدتك الكلي", watchTimeValue()));
        col.addView(summary);
        col.addView(challengeCard());
        col.addView(monthlyReportCard());
        TextView ver = tv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setGravity(Gravity.CENTER); col.addView(ver);
        setScreen(withBottomNav(scroll(col), 3));
    }

    void showAddByLink() {
        final EditText input = new EditText(this);
        input.setHint("الصق لينك فيديو يوتيوب هنا");
        input.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        input.setPadding(dp(20), dp(16), dp(20), dp(16));
        new AlertDialog.Builder(this)
                .setTitle("أضف فيديو باللينك")
                .setView(input)
                .setPositiveButton("التالي", (d, w) -> {
                    String url = input.getText().toString().trim();
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                            "(?:v=|youtu\\.be/|shorts/|embed/)([A-Za-z0-9_-]{11})")
                            .matcher(url);
                    if (!m.find()) {
                        Toast.makeText(this, "اللينك ده مش لينك فيديو يوتيوب صح",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    final String vidId = m.group(1);
                    String[] names = new String[playlists.size()];
                    for (int i = 0; i < playlists.size(); i++)
                        names[i] = playlists.get(i).title;
                    new AlertDialog.Builder(this)
                            .setTitle("يتحط في أنهي قائمة؟")
                            .setItems(names, (d2, which) ->
                                    addVideoByLink(playlists.get(which), vidId))
                            .setNegativeButton("إلغاء", null).show();
                })
                .setNegativeButton("إلغاء", null).show();
    }
    void addVideoByLink(final Playlist p, final String vidId) {
        for (Video v : p.videos) if (v.ytId.equals(vidId)) {
            Toast.makeText(this, "الفيديو ده موجود أصلًا في القائمة دي",
                    Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, "بنجيب اسم الفيديو…", Toast.LENGTH_SHORT).show();
        netPool.execute(() -> {
            String title = "فيديو مضاف باللينك";
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                        new java.net.URL("https://www.youtube.com/oembed?url="
                        + java.net.URLEncoder.encode(
                        "https://www.youtube.com/watch?v=" + vidId, "UTF-8")
                        + "&format=json").openConnection();
                c.setRequestProperty("User-Agent", CHROME_UA);
                c.setConnectTimeout(10000); c.setReadTimeout(10000);
                InputStream in = c.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close();
                title = new JSONObject(out.toString("UTF-8"))
                        .optString("title", title);
            } catch (Exception ignored) {}
            final String ft = title;
            mainHandler.post(() -> {
                Video vid = new Video();
                int maxPos = 0;
                for (Video v : p.videos) maxPos = Math.max(maxPos, v.position);
                vid.position = maxPos + 1;
                vid.ytId = vidId; vid.title = ft; vid.added = true;
                p.videos.add(vid);
                saveAddedVideos();
                Toast.makeText(this, "اتضاف الفيديو لقائمة " + p.title,
                        Toast.LENGTH_LONG).show();
                showPlaylist(p);
            });
        });
    }

    void refreshPlaylistsFromYouTube() {
        Toast.makeText(this, "بنحدّث القوائم من يوتيوب…", Toast.LENGTH_LONG).show();
        netPool.execute(() -> {
            int addedTotal = 0; int checked = 0;
            for (Playlist pl : playlists) {
                if (pl.ytId == null || pl.ytId.isEmpty()) continue;
                try {
                    java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                            new java.net.URL("https://www.youtube.com/feeds/videos.xml?playlist_id="
                                    + java.net.URLEncoder.encode(pl.ytId, "UTF-8")).openConnection();
                    c.setRequestProperty("User-Agent", CHROME_UA);
                    c.setConnectTimeout(12000); c.setReadTimeout(12000);
                    InputStream in = c.getInputStream();
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192]; int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    in.close();
                    String xml = out.toString("UTF-8");
                    checked++;
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                            "<yt:videoId>([A-Za-z0-9_-]{11})</yt:videoId>\\s*<yt:channelId>[^<]*</yt:channelId>\\s*<title>([^<]*)</title>")
                            .matcher(xml);
                    java.util.List<String[]> found = new ArrayList<>();
                    while (m.find()) found.add(new String[]{m.group(1),
                            m.group(2).replace("&amp;", "&").replace("&quot;", "\"")
                                    .replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">")});
                    // RSS is newest first; add in playlist order (oldest of the new first)
                    for (int i = found.size() - 1; i >= 0; i--) {
                        String vidId = found.get(i)[0];
                        boolean exists = false;
                        for (Video v : pl.videos) if (v.ytId.equals(vidId)) { exists = true; break; }
                        if (exists) continue;
                        Video vid = new Video();
                        int maxPos = 0;
                        for (Video v : pl.videos) maxPos = Math.max(maxPos, v.position);
                        vid.position = maxPos + 1;
                        vid.ytId = vidId; vid.title = found.get(i)[1]; vid.added = true;
                        pl.videos.add(vid);
                        addedTotal++;
                    }
                } catch (Exception ignored) {}
            }
            final int fa = addedTotal, fc = checked;
            mainHandler.post(() -> {
                if (fa > 0) saveAddedVideos();
                Toast.makeText(this, fc == 0
                        ? "معرفناش نوصل ليوتيوب، اتأكد من النت وحاول تاني"
                        : fa == 0 ? "القوائم محدثة، مفيش فيديوهات جديدة"
                        : "اتضاف " + fa + " فيديو جديد لقوائمك",
                        Toast.LENGTH_LONG).show();
                showHome();
            });
        });
    }

    void deleteAddedVideo(final Playlist p, final Video v) {
        new AlertDialog.Builder(this)
                .setTitle("احذف الفيديو المضاف؟")
                .setMessage(v.title)
                .setPositiveButton("احذف", (d, w) -> {
                    p.videos.remove(v);
                    prefs.edit().remove(p.id + "_" + v.position)
                            .remove("note_" + v.ytId)
                            .remove("pos_" + v.ytId).apply();
                    saveAddedVideos();
                    Toast.makeText(this, "اتحذف الفيديو", Toast.LENGTH_SHORT).show();
                    showPlaylist(p);
                })
                .setNegativeButton("لأ", null).show();
    }

    // ---------- v8.1 settings: exact mockup proportions ----------
    int mockSetBorder() {
        return Color.argb(lightTheme ? 130 : 100, Color.red(BORDER),
                Color.green(BORDER), Color.blue(BORDER));
    }
    LinearLayout mockSetCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        card.setBackground(rounded(CARD, mockSetBorder(), 1, 16));
        card.setPadding(dp(14), dp(4), dp(14), dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        card.setLayoutParams(lp);
        return card;
    }
    View mockSetDivider() {
        View d = new View(this);
        d.setBackgroundColor(BORDER);
        d.setAlpha(0.20f);
        d.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
        return d;
    }
    TextView mockSetLabel(String text) {
        TextView t = tv(text, 13, MUTED, false);
        t.setPadding(dp(4), dp(17), dp(4), dp(8));
        return t;
    }
    FrameLayout mockSetIcon(String icon) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(rounded(Color.argb(70, Color.red(CHIP_BG),
                Color.green(CHIP_BG), Color.blue(CHIP_BG)),
                mockSetBorder(), 1, 999));
        IconView iv = new IconView(icon, GOLD);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(19), dp(19));
        lp.gravity = Gravity.CENTER; f.addView(iv, lp);
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        return f;
    }
    LinearLayout mockSetTexts(String title, String subtitle) {
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView t = tv(title, 15, TEXT, true);
        t.setIncludeFontPadding(false);
        texts.addView(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = tv(subtitle, 11.5f, MUTED, false);
            sub.setIncludeFontPadding(false);
            sub.setPadding(0, dp(3), 0, 0);
            texts.addView(sub);
        }
        return texts;
    }
    LinearLayout mockSetRow(String icon, String title, String subtitle,
                            boolean chevron, View.OnClickListener action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(subtitle == null || subtitle.isEmpty() ? 50 : 57));
        row.setPadding(0, dp(7), 0, dp(7));
        row.setForeground(ripple()); row.setClickable(true);
        FrameLayout badge = mockSetIcon(icon);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        row.addView(badge);
        row.addView(mockSetTexts(title, subtitle),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (chevron) {
            IconView ch = new IconView("chevron", MUTED);
            row.addView(ch, new LinearLayout.LayoutParams(dp(17), dp(17)));
        }
        row.setOnClickListener(action);
        return row;
    }
    // gold ON pill exactly like the mockup: ON inside, cream knob right
    FrameLayout mockGoldToggle(boolean checked, final ToggleAction action) {
        final FrameLayout pill = new FrameLayout(this);
        pill.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        pill.setClickable(true);
        pill.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(27)));
        final TextView onTxt = new TextView(this);
        onTxt.setTextSize(9); onTxt.setTypeface(Typeface.DEFAULT_BOLD);
        onTxt.setIncludeFontPadding(false);
        onTxt.setGravity(Gravity.CENTER_VERTICAL);
        pill.addView(onTxt, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        final View knob = new View(this);
        pill.addView(knob, new FrameLayout.LayoutParams(dp(21), dp(21)));
        final boolean[] state = {checked};
        final Runnable render = () -> {
            boolean on = state[0];
            pill.setBackground(on ? goldGradient(999)
                    : rounded(Color.parseColor(lightTheme ? "#E7DCC4" : "#3A2A1A"),
                            mockSetBorder(), 1, 999));
            onTxt.setText(on ? "ON" : "OFF");
            onTxt.setTextColor(on ? ON_GOLD : MUTED);
            onTxt.setPadding(on ? dp(8) : 0, 0, on ? 0 : dp(6), 0);
            onTxt.setGravity((on ? Gravity.LEFT : Gravity.RIGHT)
                    | Gravity.CENTER_VERTICAL);
            GradientDrawable kd = new GradientDrawable();
            kd.setShape(GradientDrawable.OVAL);
            kd.setColor(Color.parseColor(on ? "#FFF6E0"
                    : (lightTheme ? "#FFFFFF" : "#CBB79A")));
            knob.setBackground(kd);
            knob.setElevation(dp(2));
            FrameLayout.LayoutParams kLp =
                    (FrameLayout.LayoutParams) knob.getLayoutParams();
            kLp.gravity = (on ? Gravity.RIGHT : Gravity.LEFT)
                    | Gravity.CENTER_VERTICAL;
            kLp.leftMargin = dp(3); kLp.rightMargin = dp(3);
            knob.setLayoutParams(kLp);
            pill.setContentDescription(on ? "شغال" : "مطفي");
        };
        render.run();
        pill.setOnClickListener(v -> {
            v.performHapticFeedback(
                    android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            state[0] = !state[0];
            render.run();
            action.run(state[0]);
        });
        return pill;
    }
    LinearLayout mockSetToggleRow(String icon, String title, String subtitle,
                                  boolean checked, ToggleAction action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(subtitle == null || subtitle.isEmpty() ? 50 : 57));
        row.setPadding(0, dp(7), 0, dp(7));
        FrameLayout badge = mockSetIcon(icon);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        row.addView(badge);
        row.addView(mockSetTexts(title, subtitle),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final FrameLayout pill = mockGoldToggle(checked, action);
        row.addView(pill);
        row.setOnClickListener(v -> pill.performClick());
        return row;
    }
    LinearLayout mockSetValueRow(String icon, String title, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(50));
        row.setPadding(0, dp(7), 0, dp(7));
        FrameLayout badge = mockSetIcon(icon);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        bLp.setMarginEnd(dp(12)); badge.setLayoutParams(bLp);
        row.addView(badge);
        row.addView(mockSetTexts(title, null),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView v = tv(value, 14.5f, GOLD, true);
        v.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        row.addView(v);
        return row;
    }
    LinearLayout mockSetOrnament(int lineDp) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER);
        View l1 = new View(this);
        l1.setBackgroundColor(BORDER); l1.setAlpha(0.55f);
        row.addView(l1, new LinearLayout.LayoutParams(dp(lineDp), Math.max(1, dp(1))));
        TextView diamond = tv("\u2726", 10, GOLD, true);
        diamond.setGravity(Gravity.CENTER);
        diamond.setPadding(dp(8), 0, dp(8), 0);
        row.addView(diamond);
        View l2 = new View(this);
        l2.setBackgroundColor(BORDER); l2.setAlpha(0.55f);
        row.addView(l2, new LinearLayout.LayoutParams(dp(lineDp), Math.max(1, dp(1))));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        row.setLayoutParams(lp);
        return row;
    }
    void mockSetCollapsible(LinearLayout col, String icon, String title,
                            LinearLayout content) {
        LinearLayout card = mockSetCard();
        LinearLayout.LayoutParams cLp = (LinearLayout.LayoutParams)
                card.getLayoutParams();
        cLp.bottomMargin = dp(12); card.setLayoutParams(cLp);
        content.setVisibility(View.GONE);
        content.setPadding(0, 0, 0, dp(6));
        card.addView(mockSetRow(icon, title, null, true, v -> {
            content.setVisibility(content.getVisibility() == View.VISIBLE
                    ? View.GONE : View.VISIBLE);
        }));
        card.addView(content);
        col.addView(card);
    }
    LinearLayout mockSetContent() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return c;
    }

    void showSettings() {
        rememberScreen("settings", -1);
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(14), dp(18), dp(24));
        int total = 0, done = 0;
        for (Playlist p : playlists) { total += p.videos.size(); done += doneCount(p); }

        // title right + small outline circle back left, like the mockup
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = tv("الإعدادات", 26, TEXT, true);
        title.setIncludeFontPadding(false);
        titleRow.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout backBtn = new FrameLayout(this);
        backBtn.setBackground(rounded(Color.TRANSPARENT, mockSetBorder(), 1, 999));
        backBtn.setForeground(ripple()); backBtn.setClickable(true);
        backBtn.setContentDescription("رجوع للرئيسية");
        IconView backIcon = new IconView("chevron", GOLD);
        FrameLayout.LayoutParams biLp = new FrameLayout.LayoutParams(dp(18), dp(18));
        biLp.gravity = Gravity.CENTER; backBtn.addView(backIcon, biLp);
        backBtn.setOnClickListener(v -> showHome());
        titleRow.addView(backBtn, new LinearLayout.LayoutParams(dp(38), dp(38)));
        col.addView(titleRow);
        LinearLayout orn = mockSetOrnament(46);
        LinearLayout.LayoutParams ornLp = (LinearLayout.LayoutParams)
                orn.getLayoutParams();
        ornLp.topMargin = dp(7); ornLp.bottomMargin = dp(15);
        orn.setLayoutParams(ornLp);
        col.addView(orn);

        // compact profile card: gold-ring avatar, name, one sub line,
        // outline crown chip, chevron left (no progress bar inside)
        LinearLayout profile = new LinearLayout(this);
        profile.setOrientation(LinearLayout.HORIZONTAL);
        profile.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        profile.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable profBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{HERO2, CARD_NEXT, CARD});
        profBg.setCornerRadius(dp(16));
        profBg.setStroke(Math.max(1, dp(1)), Color.argb(150, Color.red(GOLD),
                Color.green(GOLD), Color.blue(GOLD)));
        profile.setBackground(profBg);
        profile.setPadding(dp(14), dp(13), dp(14), dp(13));
        LinearLayout.LayoutParams profLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        profLp.bottomMargin = dp(14); profile.setLayoutParams(profLp);
        FrameLayout avatar = new FrameLayout(this);
        GradientDrawable avBg = new GradientDrawable();
        avBg.setShape(GradientDrawable.OVAL);
        avBg.setColor(CARD_NEXT);
        avBg.setStroke(Math.max(2, dp(1)), GOLD);
        avatar.setBackground(avBg);
        TextView avLetter = tv("س", 23, GOLD, true);
        avLetter.setGravity(Gravity.CENTER);
        avLetter.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        avLetter.setIncludeFontPadding(false);
        FrameLayout.LayoutParams avLp = new FrameLayout.LayoutParams(dp(56), dp(56));
        avLp.gravity = Gravity.CENTER;
        avatar.addView(avLetter, avLp);
        LinearLayout.LayoutParams avatarLp =
                new LinearLayout.LayoutParams(dp(56), dp(56));
        avatarLp.setMarginEnd(dp(12));
        profile.addView(avatar, avatarLp);
        LinearLayout profTexts = new LinearLayout(this);
        profTexts.setOrientation(LinearLayout.VERTICAL);
        profTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView profName = tv("سعد", 18, TEXT, true);
        profName.setIncludeFontPadding(false);
        profTexts.addView(profName);
        TextView profSub = tv("خلصت " + done + " من " + total + " فيديو · "
                + (total == 0 ? 0 : done * 100 / total) + "%",
                12, MUTED, false);
        profSub.setIncludeFontPadding(false);
        profSub.setPadding(0, dp(4), 0, dp(7));
        profTexts.addView(profSub);
        LinearLayout crownChip = new LinearLayout(this);
        crownChip.setOrientation(LinearLayout.HORIZONTAL);
        crownChip.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        crownChip.setGravity(Gravity.CENTER_VERTICAL);
        crownChip.setBackground(rounded(Color.argb(36, Color.red(GOLD),
                Color.green(GOLD), Color.blue(GOLD)),
                Color.argb(130, Color.red(GOLD), Color.green(GOLD),
                        Color.blue(GOLD)), 1, 999));
        crownChip.setPadding(dp(10), dp(4), dp(10), dp(4));
        IconView crownIcon = new IconView("crown", GOLD);
        LinearLayout.LayoutParams ciLp =
                new LinearLayout.LayoutParams(dp(14), dp(14));
        ciLp.setMarginEnd(dp(6)); crownChip.addView(crownIcon, ciLp);
        TextView crownTxt = tv("مستوى " + levelOf() + " · " + levelName()
                + " · " + pointsTotal() + " نقطة", 11.5f, GOLD, true);
        crownTxt.setIncludeFontPadding(false);
        crownChip.addView(crownTxt);
        LinearLayout chipWrap = new LinearLayout(this);
        chipWrap.setOrientation(LinearLayout.HORIZONTAL);
        chipWrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        chipWrap.addView(crownChip);
        profTexts.addView(chipWrap);
        profile.addView(profTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        IconView profArrow = new IconView("chevron", MUTED);
        profile.addView(profArrow, new LinearLayout.LayoutParams(dp(17), dp(17)));
        profile.setClickable(true); profile.setForeground(ripple());
        profile.setOnClickListener(v -> showStats());
        col.addView(profile);

        // first group, no label: profile / account / notifications ON
        LinearLayout firstGroup = mockSetCard();
        firstGroup.addView(mockSetRow("user", "الملف الشخصي",
                "تقدمك ومستواك ونقاطك", false, v -> showStats()));
        firstGroup.addView(mockSetDivider());
        firstGroup.addView(mockSetRow("shield", "الحساب والأمان",
                "تسجيل دخول يوتيوب لمشاهداتك", false, v -> showSignIn()));
        firstGroup.addView(mockSetDivider());
        firstGroup.addView(mockSetToggleRow("bell", "الإشعارات",
                "إدارة التنبيهات والتذكير",
                prefs.getBoolean("reminder_on", false), on -> {
                    prefs.edit().putBoolean("reminder_on", on).apply();
                    if (on) requestNotificationPermission();
                    scheduleReminder();
                    Toast.makeText(this, on ? "هنفكرك كل يوم بفيديو النهاردة"
                            : "التذكير وقف", Toast.LENGTH_SHORT).show();
                }));
        col.addView(firstGroup);

        // التفضيلات: appearance / accent colour / dark mode ON
        col.addView(mockSetLabel("التفضيلات"));
        String[] themeLabels = {"حسب التليفون", "ليلي", "نهاري"};
        int curTheme = prefs.getInt("theme_mode", 0);
        String[] accentLabels = {"ذهبي", "بني", "تركوازي", "بنفسجي", "أزرق", "أحمر"};
        String[] accentHex = {"#E3B94E", "#C98A4B", "#2DD4BF", "#C084FC", "#60A5FA", "#F87171"};
        int curAccent = prefs.getInt("accent_idx", 0);
        LinearLayout look = mockSetCard();
        final LinearLayout lookPanel = mockSetContent();
        lookPanel.setVisibility(View.GONE);
        lookPanel.setPadding(0, dp(4), 0, dp(8));
        View.OnClickListener togglePanel = v -> lookPanel.setVisibility(
                lookPanel.getVisibility() == View.VISIBLE
                        ? View.GONE : View.VISIBLE);
        look.addView(mockSetRow("moon", "المظهر",
                themeLabels[curTheme], true, togglePanel));
        look.addView(mockSetDivider());
        look.addView(mockSetRow("palette", "لون التطبيق",
                accentLabels[curAccent], true, togglePanel));
        // expandable theme + accent controls, hidden at first sight
        LinearLayout themeRow = new LinearLayout(this);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);
        themeRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        themeRow.setBackground(rounded(CHIP_BG, mockSetBorder(), 1, 12));
        themeRow.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        thLp.topMargin = dp(8); thLp.bottomMargin = dp(10);
        themeRow.setLayoutParams(thLp);
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            TextView tb = tv(themeLabels[i], 14,
                    curTheme == i ? ON_GOLD : MUTED, true);
            tb.setGravity(Gravity.CENTER);
            tb.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tb.setIncludeFontPadding(false);
            tb.setPadding(0, dp(9), 0, dp(9));
            if (curTheme == i) tb.setBackground(goldGradient(9));
            tb.setClickable(true);
            tb.setOnClickListener(v -> {
                v.performHapticFeedback(
                        android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                prefs.edit().putInt("theme_mode", mode)
                        .putBoolean("reopen_settings", true).commit();
                recreate();
            });
            themeRow.addView(tb, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        lookPanel.addView(themeRow);
        LinearLayout accentRow = new LinearLayout(this);
        accentRow.setOrientation(LinearLayout.HORIZONTAL);
        accentRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (int i = 0; i < accentLabels.length; i++) {
            final int idx = i;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setClickable(true);
            cell.setForeground(ripple());
            cell.setPadding(0, dp(3), 0, dp(3));
            FrameLayout circ = new FrameLayout(this);
            GradientDrawable cd = new GradientDrawable();
            cd.setShape(GradientDrawable.OVAL);
            cd.setColor(Color.parseColor(accentHex[i]));
            if (curAccent == i) cd.setStroke(Math.max(2, dp(2)), TEXT);
            circ.setBackground(cd);
            if (curAccent == i) {
                IconView ck = new IconView("check", ON_GOLD);
                FrameLayout.LayoutParams ckLp =
                        new FrameLayout.LayoutParams(dp(20), dp(20));
                ckLp.gravity = Gravity.CENTER; circ.addView(ck, ckLp);
            }
            cell.addView(circ, new LinearLayout.LayoutParams(dp(38), dp(38)));
            TextView lb = tv(accentLabels[i], 11.5f,
                    curAccent == i ? GOLD : MUTED, curAccent == i);
            lb.setGravity(Gravity.CENTER);
            lb.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            lb.setPadding(0, dp(5), 0, 0);
            cell.addView(lb);
            cell.setOnClickListener(v -> {
                v.performHapticFeedback(
                        android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                prefs.edit().putInt("accent_idx", idx)
                        .putBoolean("reopen_settings", true).commit();
                recreate();
            });
            accentRow.addView(cell, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        lookPanel.addView(accentRow);
        look.addView(lookPanel);
        look.addView(mockSetDivider());
        look.addView(mockSetToggleRow("moonstar", "الوضع الداكن", null,
                !lightTheme, on -> {
                    prefs.edit().putInt("theme_mode", on ? 1 : 2)
                            .putBoolean("reopen_settings", true).commit();
                    recreate();
                }));
        col.addView(look);

        // الدعم وعن التطبيق: four single-line rows with chevrons
        col.addView(mockSetLabel("الدعم وعن التطبيق"));
        LinearLayout support = mockSetCard();
        // v8.3: reorder + refresh removed from Settings (Saad's request);
        // they stay in قوائمي (reorder) and on home quick row (refresh)
        support.addView(mockSetRow("download", "تنزيلاتي", null, true,
                v -> showDownloads()));
        support.addView(mockSetDivider());
        support.addView(mockSetRow("share", "شارك تقدمي كصورة", null, true,
                v -> shareProgressImage()));
        col.addView(support);

        // red-outline bottom button like the mockup (exit settings)
        LinearLayout exitBtn = new LinearLayout(this);
        exitBtn.setOrientation(LinearLayout.HORIZONTAL);
        exitBtn.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        exitBtn.setGravity(Gravity.CENTER);
        exitBtn.setMinimumHeight(dp(50));
        int exitRed = Color.parseColor(lightTheme ? "#B91C1C" : "#F87171");
        exitBtn.setBackground(rounded(Color.argb(24, Color.red(exitRed),
                Color.green(exitRed), Color.blue(exitRed)),
                Color.argb(170, Color.red(exitRed), Color.green(exitRed),
                        Color.blue(exitRed)), 1, 12));
        exitBtn.setPadding(dp(16), dp(13), dp(16), dp(13));
        exitBtn.setForeground(ripple()); exitBtn.setClickable(true);
        IconView exitIcon = new IconView("exit", exitRed);
        LinearLayout.LayoutParams eiLp =
                new LinearLayout.LayoutParams(dp(19), dp(19));
        eiLp.setMarginEnd(dp(9)); exitBtn.addView(exitIcon, eiLp);
        TextView exitTxt = tv("رجوع للرئيسية", 15.5f, exitRed, true);
        exitTxt.setIncludeFontPadding(false);
        exitBtn.addView(exitTxt);
        LinearLayout.LayoutParams exitLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        exitLp.topMargin = dp(16); exitLp.bottomMargin = dp(14);
        exitBtn.setLayoutParams(exitLp);
        exitBtn.setOnClickListener(v -> showHome());
        col.addView(exitBtn);

        // footer: ornament, app name, version (like the mockup)
        col.addView(mockSetOrnament(34));
        TextView footName = tv("مهام يوتيوب", 14.5f, TEXT, true);
        footName.setGravity(Gravity.CENTER);
        footName.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        footName.setIncludeFontPadding(false);
        footName.setPadding(0, dp(7), 0, dp(3));
        col.addView(footName);
        TextView footVer = tv("الإصدار 9.2", 11.5f, MUTED, false);
        footVer.setGravity(Gravity.CENTER);
        footVer.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        footVer.setIncludeFontPadding(false);
        col.addView(footVer);

        // everything else stays reachable below, collapsed, same style
        col.addView(mockSetLabel("المزيد من الإعدادات"));
        int remH = prefs.getInt("reminder_hour", 20);
        int remM = prefs.getInt("reminder_min", 0);
        LinearLayout notifExtra = mockSetContent();
        notifExtra.addView(mockSetDivider());
        notifExtra.addView(mockSetRow("clock", "وقت التذكير",
                String.format(Locale.US, "%02d:%02d · دوس عشان تغيّره", remH, remM),
                true, v -> new TimePickerDialog(this, (tp, h, m) -> {
                    prefs.edit().putInt("reminder_hour", h)
                            .putInt("reminder_min", m).apply();
                    scheduleReminder(); showSettings();
                }, prefs.getInt("reminder_hour", 20),
                        prefs.getInt("reminder_min", 0), false).show()));
        notifExtra.addView(mockSetDivider());
        notifExtra.addView(mockSetToggleRow("bell", "تنبيه لو ما فتحتش التطبيق",
                "بعد يومين من غير فتح",
                prefs.getBoolean("inactivity_on", false), on -> {
                    prefs.edit().putBoolean("inactivity_on", on)
                            .putLong("last_open_ms", System.currentTimeMillis())
                            .apply();
                    if (on) requestNotificationPermission();
                    scheduleInactivity();
                    Toast.makeText(this, on
                            ? "هنبهك لو عدى يومين من غير ما تفتح التطبيق"
                            : "تنبيه عدم الفتح وقف", Toast.LENGTH_SHORT).show();
                }));
        notifExtra.addView(mockSetDivider());
        notifExtra.addView(mockSetToggleRow("flag", "تنبيه قبل نهاية الفيديو",
                "قبل النهاية بدقيقة",
                prefs.getBoolean("end_alert_on", true), on -> {
                    prefs.edit().putBoolean("end_alert_on", on).apply();
                    Toast.makeText(this, on ? "هنبهك قبل نهاية الفيديو بدقيقة"
                            : "تنبيه نهاية الفيديو وقف",
                            Toast.LENGTH_SHORT).show();
                }));
        mockSetCollapsible(col, "bell", "تنبيهات إضافية", notifExtra);

        LinearLayout watchExtra = mockSetContent();
        watchExtra.addView(mockSetDivider());
        watchExtra.addView(mockSetToggleRow("sparkle", "صورة في صورة تلقائي",
                pipSupported()
                        ? "لو خرجت والفيديو شغال يكمل في نافذة صغيرة"
                        : "مش متاحة على الموبايل ده",
                autoPipOn(), on -> {
                    prefs.edit().putBoolean("auto_pip", on).apply();
                    updatePipParams();
                    Toast.makeText(this, on
                            ? "صورة في صورة التلقائية اشتغلت"
                            : "صورة في صورة التلقائية وقفت",
                            Toast.LENGTH_SHORT).show();
                }));
        watchExtra.addView(mockSetDivider());
        watchExtra.addView(mockSetRow("download", "تنزيلاتي",
                downloadsSummary() + " · تشتغل من غير نت", true,
                v -> showDownloads()));
        mockSetCollapsible(col, "play", "المشاهدة والتنزيلات", watchExtra);

        LinearLayout dataExtra = mockSetContent();
        dataExtra.addView(mockSetDivider());
        dataExtra.addView(mockSetRow("upload", "صدّر نسخة احتياطية",
                "ابعتها لنفسك واحفظها في مكان أمين", true, v -> {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("application/json");
                    send.putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية مهام يوتيوب");
                    send.putExtra(Intent.EXTRA_TEXT, exportBackup());
                    startActivity(Intent.createChooser(send,
                            "ابعت النسخة الاحتياطية فين؟"));
                }));
        dataExtra.addView(mockSetDivider());
        dataExtra.addView(mockSetRow("download", "استرجع نسخة احتياطية من ملف",
                "علاماتك ومواضعك وسلسلة أيامك يرجعوا", true, v -> {
                    Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    pick.setType("*/*");
                    pick.addCategory(Intent.CATEGORY_OPENABLE);
                    try { startActivityForResult(pick, 991); }
                    catch (Exception e) {
                        Toast.makeText(this, "معرفناش نفتح اختيار الملفات",
                                Toast.LENGTH_LONG).show();
                    }
                }));
        dataExtra.addView(mockSetDivider());
        dataExtra.addView(mockSetRow("archive", "استرجع آخر نسخة تلقائية",
                weeklyBackupLabel() + " · بتتعمل كل أسبوع لوحدها", true,
                v -> restoreWeeklyBackup()));
        dataExtra.addView(mockSetDivider());
        dataExtra.addView(mockSetRow("check", "اعمل نسخة تلقائية دلوقتي",
                "احفظ نسخة محلية على موبايلك حالًا", true, v -> {
                    boolean ok = writeWeeklyBackup(true);
                    Toast.makeText(this, ok
                            ? "اتعملت نسخة احتياطية محلية دلوقتي"
                            : "معرفناش نعمل النسخة دلوقتي",
                            Toast.LENGTH_LONG).show();
                    if (ok) showSettings();
                }));
        mockSetCollapsible(col, "archive", "قوائمك وبياناتك", dataExtra);

        LinearLayout aboutExtra = mockSetContent();
        aboutExtra.addView(mockSetDivider());
        aboutExtra.addView(mockSetValueRow("list", "قوائمك",
                playlists.size() + " قائمة"));
        aboutExtra.addView(mockSetDivider());
        aboutExtra.addView(mockSetValueRow("play", "فيديوهاتك", total + " فيديو"));
        aboutExtra.addView(mockSetDivider());
        aboutExtra.addView(mockSetValueRow("check", "خلصت", done + " فيديو"));
        aboutExtra.addView(mockSetDivider());
        aboutExtra.addView(mockSetValueRow("crown", "مستواك",
                levelOf() + " · " + levelName()));
        aboutExtra.addView(mockSetDivider());
        aboutExtra.addView(mockSetValueRow("star", "نقاطك",
                pointsTotal() + " نقطة"));
        int inLevel = pointsTotal() % 100;
        ProgressBar lvlBar = goldBar(100, inLevel);
        LinearLayout.LayoutParams lvlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(7));
        lvlLp.topMargin = dp(10); lvlLp.bottomMargin = dp(6);
        aboutExtra.addView(lvlBar, lvlLp);
        LinearLayout lvlRow = new LinearLayout(this);
        lvlRow.setOrientation(LinearLayout.HORIZONTAL);
        lvlRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        lvlRow.addView(tv("فاضل " + (100 - inLevel) + " نقطة للمستوى "
                + (levelOf() + 1), 12.5f, GOLD, true),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        lvlRow.addView(tv(inLevel + " / 100", 12.5f, MUTED, false));
        aboutExtra.addView(lvlRow);
        TextView aboutNote = tv("علاماتك ومواضعك محفوظة على موبايلك.",
                12.5f, MUTED, false);
        aboutNote.setPadding(0, dp(9), 0, dp(2));
        aboutExtra.addView(aboutNote);
        mockSetCollapsible(col, "info", "عن التطبيق وأرقامك", aboutExtra);

        setScreen(withBottomNav(scroll(col), 4));
    }

    // ---------- قوائمي: dedicated playlists screen (v6.6) ----------
    void showPlaylists() {
        rememberScreen("playlists", -1);
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(20), dp(18), dp(28));
        int total = 0, done = 0; long totalSecs = 0;
        for (Playlist p : playlists) {
            total += p.videos.size(); done += doneCount(p);
            for (Video v : p.videos) totalSecs += v.durationSecs;
        }
        // v7.9 mockup: centred title, stat strip, search, chips, cards
        col.addView(mockTopBar("مكتبتي", "قوائم التشغيل",
                "arrow", v -> showHome(),
                "dots", v -> showReorderPlaylists()));
        col.addView(mockStatStrip(new String[][]{
                {"" + playlists.size(), "قائمة تشغيل"},
                {"" + total, "فيديو"},
                {"" + (totalSecs / 3600), "ساعة مشاهدة"}}));
        // search row: field + filter circle (cycles the chips)
        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText search = new EditText(this);
        search.setHint("ابحث عن فيديو، قائمة تشغيل...");
        search.setTextSize(16);
        search.setTextColor(TEXT);
        search.setHintTextColor(MUTED);
        search.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        search.setBackground(rounded(CARD, BORDER, 1, 999));
        search.setPadding(dp(20), dp(14), dp(20), dp(14));
        search.setSingleLine(true);
        if (!playlistsQuery.isEmpty()) {
            search.setText(playlistsQuery);
            search.setSelection(search.getText().length());
        }
        searchRow.addView(search, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout filterBtn = iconBadge("filter", 52, 25, GOLD, CARD, 999);
        filterBtn.setForeground(ripple()); filterBtn.setClickable(true);
        filterBtn.setContentDescription("غيّر تصنيف القوائم");
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        fLp.setMarginStart(dp(10)); filterBtn.setLayoutParams(fLp);
        filterBtn.setOnClickListener(v -> {
            playlistsFilter = (playlistsFilter + 1) % 5;
            showPlaylists();
        });
        searchRow.addView(filterBtn);
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.bottomMargin = dp(14); searchRow.setLayoutParams(srLp);
        col.addView(searchRow);
        col.addView(mockChipsRow(
                new String[]{"الكل", "المثبتة", "قيد التنفيذ", "مكتملة", "الأخيرة"},
                playlistsFilter, idx -> { playlistsFilter = idx; showPlaylists(); }));

        java.util.List<Playlist> ordered = new ArrayList<>(playlists);
        if (playlistsFilter == 4) {
            Collections.sort(ordered, (a, b) -> Long.compare(
                    prefs.getLong("lastwatched_" + b.id, 0),
                    prefs.getLong("lastwatched_" + a.id, 0)));
        }
        pinnedFirst(ordered);
        final LinearLayout cardsBox = new LinearLayout(this);
        cardsBox.setOrientation(LinearLayout.VERTICAL);
        cardsBox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(cardsBox);
        final Runnable[] render = new Runnable[1];
        render[0] = () -> {
            cardsBox.removeAllViews();
            String q = playlistsQuery.trim();
            int shown = 0;
            for (final Playlist p : ordered) {
                int d = doneCount(p), t = p.videos.size();
                if (!q.isEmpty() && !p.title.contains(q)) continue;
                if (playlistsFilter == 1 && !isPinned(p)) continue;
                if (playlistsFilter == 2 && !(d > 0 && d < t)) continue;
                if (playlistsFilter == 3 && !(t > 0 && d == t)) continue;
                shown++;
                int pct = t == 0 ? 0 : d * 100 / t;
                long remain = 0;
                for (Video v : p.videos) if (!isDone(p, v)) remain += v.durationSecs;
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setBackground(rounded(CARD, BORDER, 1, 24));
                card.setElevation(dp(7));
                card.setForeground(ripple());
                card.setClickable(true);
                card.setPadding(dp(12), dp(12), dp(12), dp(12));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(14); card.setLayoutParams(lp);
                FrameLayout thumbWrap = new FrameLayout(this);
                LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(132), dp(96));
                twLp.setMarginEnd(dp(14)); thumbWrap.setLayoutParams(twLp);
                ImageView thumb = new ImageView(this);
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                clipRounded(thumbWrap, 16);
                if (!p.videos.isEmpty()) loadThumb(thumb, p.videos.get(0).ytId);
                thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                if (isPinned(p)) {
                    TextView pinTag = tv("مثبتة", 11.5f, ON_GOLD, true);
                    pinTag.setPadding(dp(9), dp(3), dp(9), dp(3));
                    pinTag.setBackground(goldGradient(999));
                    FrameLayout.LayoutParams ptLp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    ptLp.gravity = Gravity.TOP | Gravity.START;
                    ptLp.setMargins(dp(6), dp(6), 0, 0);
                    thumbWrap.addView(pinTag, ptLp);
                }
                TextView dur = tv(fmtDur((int) Math.min(remain, Integer.MAX_VALUE)),
                        11.5f, TEXT, true);
                dur.setGravity(Gravity.CENTER);
                dur.setPadding(dp(7), dp(2), dp(7), dp(2));
                dur.setBackground(rounded(Color.argb(190, 20, 12, 5), BORDER, 0, 8));
                FrameLayout.LayoutParams durLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                durLp.gravity = Gravity.BOTTOM | Gravity.START;
                durLp.setMargins(dp(5), 0, 0, dp(5));
                thumbWrap.addView(dur, durLp);
                card.addView(thumbWrap);
                LinearLayout texts = new LinearLayout(this);
                texts.setOrientation(LinearLayout.VERTICAL);
                texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                TextView title = tv(p.title, 18, TEXT, true);
                title.setMaxLines(2); title.setEllipsize(TextUtils.TruncateAt.END);
                texts.addView(title);
                Video next = nextVideo(p);
                TextView sub = tv(t + " فيديو · فاضل " + fmtRemain(remain)
                        + (next != null ? "\nالتالي: " + next.title
                                        : " · خلصتها كلها"),
                        13.5f, MUTED, false);
                sub.setMaxLines(3); sub.setEllipsize(TextUtils.TruncateAt.END);
                sub.setLineSpacing(dp(2), 1f);
                sub.setPadding(0, dp(5), 0, dp(9));
                texts.addView(sub);
                ProgressBar bar = goldBar(Math.max(t, 1), d);
                texts.addView(bar, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(8)));
                LinearLayout pctRow = new LinearLayout(this);
                pctRow.setOrientation(LinearLayout.HORIZONTAL);
                pctRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                pctRow.setPadding(0, dp(5), 0, 0);
                pctRow.addView(tv(pct + "%", 14, GOLD, true),
                        new LinearLayout.LayoutParams(0,
                                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                pctRow.addView(tv(d + " / " + t, 13, MUTED, false));
                texts.addView(pctRow);
                card.addView(texts, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                // mockup left column: gold play circle + pin under it
                LinearLayout sideCol = new LinearLayout(this);
                sideCol.setOrientation(LinearLayout.VERTICAL);
                sideCol.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                sideCol.setGravity(Gravity.CENTER_HORIZONTAL);
                LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                scLp.setMarginStart(dp(10)); sideCol.setLayoutParams(scLp);
                FrameLayout playBtn = new FrameLayout(this);
                playBtn.setBackground(goldGradient(999));
                playBtn.setElevation(dp(6));
                playBtn.setForeground(ripple()); playBtn.setClickable(true);
                playBtn.setContentDescription("شغّل التالي من القائمة");
                IconView playIc = new IconView("play", ON_GOLD);
                FrameLayout.LayoutParams picLp = new FrameLayout.LayoutParams(dp(23), dp(23));
                picLp.gravity = Gravity.CENTER; playBtn.addView(playIc, picLp);
                playBtn.setOnClickListener(v -> {
                    Video nx = nextVideo(p);
                    if (nx != null) showPlayer(p, nx);
                    else { filter = 0; scrollYPlaylist = 0; showPlaylist(p); }
                });
                sideCol.addView(playBtn, new LinearLayout.LayoutParams(dp(50), dp(50)));
                FrameLayout pin = pinButton(p, () -> showPlaylists());
                LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(dp(42), dp(42));
                pinLp.topMargin = dp(10);
                pinLp.gravity = Gravity.CENTER_HORIZONTAL;
                sideCol.addView(pin, pinLp);
                card.addView(sideCol);
                card.setOnClickListener(v -> {
                    filter = 0; scrollYPlaylist = 0; showPlaylist(p);
                });
                cardsBox.addView(card);
            }
            if (shown == 0) {
                TextView empty = tv(playlistsFilter == 1
                        ? "لسه ما ثبتّش أي قائمة. دوس على الدبوس جنب أي قائمة عشان تفضل فوق."
                        : "مفيش قوائم في التصنيف ده", 16, MUTED, false);
                empty.setGravity(Gravity.CENTER);
                empty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                empty.setPadding(dp(16), dp(28), dp(16), dp(28));
                cardsBox.addView(empty);
            }
        };
        render[0].run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence cs, int a, int b, int c) {}
            public void onTextChanged(CharSequence cs, int a, int b, int c) {
                playlistsQuery = cs.toString();
                render[0].run();
            }
            public void afterTextChanged(Editable e) {}
        });
        // mockup gold CTA (existing reorder feature)
        LinearLayout reorderCta = iconTextButton("list", "رتّب قوائمك بالسحب", true);
        reorderCta.setOnClickListener(v -> showReorderPlaylists());
        col.addView(reorderCta);
        col.addView(nearlyFinishedCard());
        TextView ver = tv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(6), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 1));
    }

    // ---------- home (v6.4 mockup 1 layout) ----------
    TextView iconCircle(String icon, int sizeDp) {
        TextView t = tv(icon, 20, GOLD, true);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setBackground(rounded(CARD, BORDER, 1, 999));
        t.setElevation(dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
        lp.setMarginEnd(dp(10));
        t.setLayoutParams(lp);
        return t;
    }
    LinearLayout statCol(String icon, String value, String label) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        c.setGravity(Gravity.CENTER);
        IconView ic = new IconView(icon, GOLD);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(24), dp(24));
        icLp.gravity = Gravity.CENTER_HORIZONTAL; c.addView(ic, icLp);
        TextView v = tv(value, 19, TEXT, true);
        v.setGravity(Gravity.CENTER); v.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        v.setIncludeFontPadding(false);
        v.setPadding(0, dp(4), 0, dp(2));
        c.addView(v);
        TextView l = tv(label, 12, MUTED, false);
        l.setGravity(Gravity.CENTER); l.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        l.setIncludeFontPadding(false);
        c.addView(l);
        return c;
    }

    // v7.3 home mockup: horizontal continue-watching poster row
    View continueRowHome() {
        java.util.List<Object[]> items = new ArrayList<>();
        for (Playlist pl : playlists) for (Video v : pl.videos) {
            int pos = prefs.getInt("pos_" + v.ytId, 0);
            if (pos > 5000 && !isDone(pl, v)) items.add(new Object[]{pl, v, pos});
        }
        if (items.isEmpty()) return null;
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wLp.bottomMargin = dp(16); wrap.setLayoutParams(wLp);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        View bar = new View(this); bar.setBackground(goldGradient(3));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(5), dp(26));
        barLp.setMarginEnd(dp(10)); head.addView(bar, barLp);
        head.addView(tv("متابعة المشاهدة", 21, TEXT, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView all = tv("عرض الكل ‹", 14.5f, GOLD, true);
        all.setClickable(true); all.setForeground(ripple());
        all.setPadding(dp(8), dp(6), dp(8), dp(6));
        all.setOnClickListener(v -> showContinue());
        head.addView(all);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = dp(12); head.setLayoutParams(hLp);
        wrap.addView(head);
        android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        for (Object[] it : items) {
            final Playlist pl = (Playlist) it[0];
            final Video v = (Video) it[1];
            int pos = (Integer) it[2];
            int pct = v.durationSecs > 0
                    ? Math.min(100, pos / 1000 * 100 / v.durationSecs) : 0;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setBackground(rounded(CARD, BORDER, 1, 20));
            card.setElevation(dp(6)); card.setForeground(ripple());
            card.setClickable(true);
            card.setPadding(dp(10), dp(10), dp(10), dp(12));
            FrameLayout thumbWrap = new FrameLayout(this);
            clipRounded(thumbWrap, 14);
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            loadThumb(thumb, v.ytId);
            thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            FrameLayout play = goldPlayCircle(46);
            FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(dp(46), dp(46));
            playLp.gravity = Gravity.CENTER; thumbWrap.addView(play, playLp);
            card.addView(thumbWrap, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(94)));
            TextView t = tv(v.title, 15, TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(dp(2), dp(9), dp(2), 0);
            card.addView(t);
            TextView meta = tv(pl.title, 12.5f, MUTED, false);
            meta.setMaxLines(1); meta.setEllipsize(TextUtils.TruncateAt.END);
            meta.setPadding(dp(2), dp(3), dp(2), dp(8));
            card.addView(meta);
            ProgressBar pb = goldBar(Math.max(v.durationSecs, 1),
                    Math.min(pos / 1000, v.durationSecs));
            card.addView(pb, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(6)));
            LinearLayout pctRow = new LinearLayout(this);
            pctRow.setOrientation(LinearLayout.HORIZONTAL);
            pctRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            pctRow.setPadding(dp(2), dp(7), dp(2), 0);
            pctRow.addView(tv("متبقي " + fmtDur(Math.max(0,
                    v.durationSecs - pos / 1000)), 12.5f, MUTED, false),
                    new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            pctRow.addView(tv(pct + "%", 12.5f, GOLD, true));
            card.addView(pctRow);
            card.setOnClickListener(x -> showPlayer(pl, v));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(172),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            pLp.setMarginEnd(dp(12)); row.addView(card, pLp);
        }
        hsv.addView(row);
        wrap.addView(hsv);
        return wrap;
    }
    // v7.3 stats mockup: compact KPI mini-cards row
    View statsKpiRow(int done, int total) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rLp.bottomMargin = dp(14); row.setLayoutParams(rLp);
        String[][] kpis = {{"star", "" + done, "فيديو خلصته"},
                {"flame", displayStreak() + " يوم", "سلسلة أيامك"},
                {"clock", watchTimeValue(), "وقت مشاهدتك"}};
        for (int i = 0; i < kpis.length; i++) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(rounded(CARD, BORDER, 1, 20));
            cell.setElevation(dp(5));
            cell.setPadding(dp(8), dp(14), dp(8), dp(12));
            FrameLayout circ = iconBadge(kpis[i][0], 42, 23, ON_GOLD, GOLD, 999);
            circ.setBackground(goldGradient(999));
            cell.addView(circ);
            TextView val = tv(kpis[i][1], 19, TEXT, true);
            val.setGravity(Gravity.CENTER); val.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            val.setMaxLines(1); val.setEllipsize(TextUtils.TruncateAt.END);
            val.setPadding(0, dp(8), 0, dp(2)); cell.addView(val);
            TextView lab = tv(kpis[i][2], 12.5f, MUTED, false);
            lab.setGravity(Gravity.CENTER); lab.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            lab.setMaxLines(1); lab.setEllipsize(TextUtils.TruncateAt.END);
            cell.addView(lab);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) cLp.setMarginStart(dp(10));
            row.addView(cell, cLp);
        }
        return row;
    }

    void showHome() {
        rememberScreen("home", -1);
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(24));
        int total = 0, done = 0; long remainAll = 0;
        for (Playlist p : playlists) {
            total += p.videos.size(); done += doneCount(p);
            for (Video v : p.videos) if (!isDone(p, v)) remainAll += v.durationSecs;
        }
        int percent = total == 0 ? 0 : done * 100 / total;

        // greeting row: avatar + greeting (right in RTL), search + bell (left)
        LinearLayout greet = new LinearLayout(this);
        greet.setOrientation(LinearLayout.HORIZONTAL);
        greet.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        greet.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams greetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        greetLp.bottomMargin = dp(16); greet.setLayoutParams(greetLp);
        TextView avatar = tv("س", 25, ON_GOLD, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        avatar.setIncludeFontPadding(false);
        avatar.setPadding(0, 0, 0, dp(3));
        avatar.setBackground(goldGradient(999));
        avatar.setElevation(dp(6));
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        avLp.setMarginEnd(dp(12)); avatar.setLayoutParams(avLp);
        greet.addView(avatar);
        LinearLayout greetTexts = new LinearLayout(this);
        greetTexts.setOrientation(LinearLayout.VERTICAL);
        greetTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        // v8.3: greeting + level each on ONE line (brand moved below the
        // row so the weighted texts get the full width and never wrap)
        TextView greetTitle = tv((hour < 12 ? "صباح الخير، سعد" : "مساء الخير، سعد"), 21, TEXT, true);
        greetTitle.setSingleLine(true);
        greetTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        greetTitle.setIncludeFontPadding(false);
        greetTexts.addView(greetTitle);
        TextView greetSub = tv("مستوى " + levelOf() + " · " + pointsTotal()
                + " نقطة · واصل تقدمك اليوم", 14, MUTED, false);
        greetSub.setSingleLine(true);
        greetSub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        greetSub.setIncludeFontPadding(false);
        greetSub.setPadding(0, dp(4), 0, 0);
        greetTexts.addView(greetSub);
        LinearLayout.LayoutParams gtLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        gtLp.setMarginEnd(dp(10));
        greet.addView(greetTexts, gtLp);
        FrameLayout bellBtn = iconBadge("bell", 48, 25, GOLD, CARD, 999);
        bellBtn.setForeground(ripple()); bellBtn.setClickable(true);
        LinearLayout.LayoutParams bellLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        bellLp.setMarginEnd(dp(10)); bellBtn.setLayoutParams(bellLp);
        bellBtn.setOnClickListener(v -> showSettings());
        greet.addView(bellBtn);
        FrameLayout searchBtn = iconBadge("list", 48, 25, GOLD, CARD, 999);
        searchBtn.setForeground(ripple()); searchBtn.setClickable(true);
        searchBtn.setContentDescription("قوائمي");
        searchBtn.setOnClickListener(v -> showPlaylists());
        greet.addView(searchBtn);
        greetLp.bottomMargin = dp(8);
        col.addView(greet);
        // v8.3: brand on its own centred single line under the greeting
        TextView brandLine = tv("مهام يوتيوب · قوائمك بذوقك", 15, GOLD, true);
        brandLine.setSingleLine(true);
        brandLine.setGravity(Gravity.CENTER);
        brandLine.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        brandLine.setIncludeFontPadding(false);
        LinearLayout.LayoutParams brandLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        brandLp.bottomMargin = dp(14);
        brandLine.setLayoutParams(brandLp);
        col.addView(brandLine);

        // search bar + filter + mic
        EditText search = new EditText(this);
        search.setHint("ابحث في قوائمك…");
        search.setTextSize(16);
        search.setTextColor(TEXT);
        search.setHintTextColor(MUTED);
        search.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        search.setBackground(rounded(CARD, BORDER, 1, 999));
        search.setPadding(dp(18), dp(15), dp(18), dp(15));
        search.setSingleLine(true);
        homeSearch = search;
        if (!homeQuery.isEmpty() && pendingVoiceQuery.isEmpty()) {
            search.setText(homeQuery);
            search.setSelection(search.getText().length());
        }
        if (!pendingVoiceQuery.isEmpty()) {
            search.setText(pendingVoiceQuery);
            search.setSelection(search.getText().length());
            pendingVoiceQuery = "";
        }
        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.addView(search, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout micBtn = iconBadge("mic", 54, 27, GOLD, CARD, 16);
        micBtn.setForeground(ripple());
        micBtn.setClickable(true);
        micBtn.setContentDescription("بحث بالصوت");
        LinearLayout.LayoutParams micLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        micLp.setMarginStart(dp(10)); micBtn.setLayoutParams(micLp);
        micBtn.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            startVoiceSearch();
        });
        searchRow.addView(micBtn);
        FrameLayout filterBtn = iconBadge("filter", 54, 27, ON_GOLD, GOLD, 16);
        filterBtn.setBackground(goldGradient(16));
        filterBtn.setForeground(ripple());
        filterBtn.setClickable(true);
        filterBtn.setContentDescription("ترتيب وفلترة القوائم");
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        fLp.setMarginStart(dp(10)); filterBtn.setLayoutParams(fLp);
        filterBtn.setOnClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            homeFiltersOpen = !homeFiltersOpen;
            showHome();
        });
        searchRow.addView(filterBtn);
        FrameLayout searchPageBtn = iconBadge("search", 54, 27, GOLD, CARD, 999);
        searchPageBtn.setForeground(ripple());
        searchPageBtn.setClickable(true);
        searchPageBtn.setContentDescription("افتح صفحة البحث");
        LinearLayout.LayoutParams spbLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        spbLp.setMarginStart(dp(10)); searchPageBtn.setLayoutParams(spbLp);
        searchPageBtn.setOnClickListener(v -> showSearchPage());
        searchRow.addView(searchPageBtn);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.bottomMargin = dp(14); searchRow.setLayoutParams(sLp);
        col.addView(searchRow);

        // filter chips placeholder (populated after render is defined)
        LinearLayout chipsRow = new LinearLayout(this);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams chipsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipsLp.bottomMargin = dp(12); chipsRow.setLayoutParams(chipsLp);
        col.addView(chipsRow);

        // v6.9 search filters panel (type / duration / state + reset)
        LinearLayout filterPanel = designedCard();
        LinearLayout fpHead = new LinearLayout(this);
        fpHead.setOrientation(LinearLayout.HORIZONTAL);
        fpHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        fpHead.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout fpBadge = iconBadge("filter", 38, 21, GOLD, CHIP_BG, 12);
        LinearLayout.LayoutParams fpBadgeLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        fpBadgeLp.setMarginEnd(dp(10)); fpBadge.setLayoutParams(fpBadgeLp);
        fpHead.addView(fpBadge);
        fpHead.addView(tv("تصفية البحث", 18, TEXT, true),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView resultCount = tv("", 13.5f, GOLD, true);
        fpHead.addView(resultCount);
        TextView resetBtn = tv("إعادة تعيين", 14, GOLD, true);
        resetBtn.setPadding(dp(12), dp(6), dp(4), dp(6));
        resetBtn.setClickable(true); resetBtn.setForeground(ripple());
        fpHead.addView(resetBtn);
        LinearLayout.LayoutParams fpHeadLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fpHeadLp.bottomMargin = dp(10); fpHead.setLayoutParams(fpHeadLp);
        filterPanel.addView(fpHead);
        final LinearLayout typeRow = new LinearLayout(this);
        typeRow.setOrientation(LinearLayout.HORIZONTAL);
        typeRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        filterPanel.addView(typeRow);
        TextView durTitle = tv("المدة", 15, TEXT, true);
        durTitle.setPadding(0, dp(12), 0, dp(8));
        filterPanel.addView(durTitle);
        final LinearLayout durRow = new LinearLayout(this);
        durRow.setOrientation(LinearLayout.HORIZONTAL);
        durRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        filterPanel.addView(durRow);
        TextView stateTitle = tv("الحالة", 15, TEXT, true);
        stateTitle.setPadding(0, dp(12), 0, dp(8));
        filterPanel.addView(stateTitle);
        final LinearLayout stateRow = new LinearLayout(this);
        stateRow.setOrientation(LinearLayout.HORIZONTAL);
        stateRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        filterPanel.addView(stateRow);
        Button sortBtn = chipButton("رتّب قوائمك");
        LinearLayout.LayoutParams sortLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        sortLp.topMargin = dp(14); sortBtn.setLayoutParams(sortLp);
        sortBtn.setOnClickListener(v -> {
            final String[] sortLabels = {"الترتيب الافتراضي", "آخر مشاهدة",
                    "الأكثر تقدمًا", "الأقل تقدمًا", "الأقصر وقت متبقي",
                    "الأطول وقت متبقي"};
            int cur = prefs.getInt("sort_mode", 0);
            if (cur < 0 || cur >= sortLabels.length) cur = 0;
            new AlertDialog.Builder(this)
                    .setTitle("رتّب قوائمك إزاي؟")
                    .setSingleChoiceItems(sortLabels, cur, (dlg, which) -> {
                        prefs.edit().putInt("sort_mode", which).apply();
                        dlg.dismiss();
                        Toast.makeText(this, "الترتيب: " + sortLabels[which],
                                Toast.LENGTH_SHORT).show();
                        showHome();
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
        });
        filterPanel.addView(sortBtn);
        // v7.2 (was v7.1): collapsed by default; only the filter button opens it
        filterPanel.setVisibility(homeFiltersOpen ? View.VISIBLE : View.GONE);
        col.addView(filterPanel);

        // v8.2 mockup featured hero: قائمة الأسبوع
        {
            Playlist feat = null;
            for (Playlist pl2 : playlists) if (isPinned(pl2)) { feat = pl2; break; }
            if (feat == null) {
                int bestPct = -1;
                for (Playlist pl2 : playlists) {
                    int d2 = doneCount(pl2), t2 = pl2.videos.size();
                    int pct2 = t2 == 0 ? 0 : d2 * 100 / t2;
                    if (d2 > 0 && d2 < t2 && pct2 > bestPct) {
                        bestPct = pct2; feat = pl2;
                    }
                }
            }
            if (feat == null && !playlists.isEmpty()) feat = playlists.get(0);
            if (feat != null) {
                final Playlist featP = feat;
                final Video featNext = nextVideo(featP);
                long featRemain = 0;
                for (Video vv : featP.videos)
                    if (!isDone(featP, vv)) featRemain += vv.durationSecs;
                FrameLayout hero = new FrameLayout(this);
                hero.setBackground(gradientHero());
                hero.setElevation(dp(10));
                clipRounded(hero, 24);
                hero.setForeground(ripple()); hero.setClickable(true);
                LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(196));
                heroLp.bottomMargin = dp(18); hero.setLayoutParams(heroLp);
                if (!featP.videos.isEmpty()) {
                    ImageView heroImg = new ImageView(this);
                    heroImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    heroImg.setAlpha(0.9f);
                    loadThumb(heroImg, featNext != null
                            ? featNext.ytId : featP.videos.get(0).ytId);
                    hero.addView(heroImg, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
                }
                View heroScrim = new View(this);
                heroScrim.setBackground(new GradientDrawable(
                        GradientDrawable.Orientation.RIGHT_LEFT,
                        new int[]{Color.argb(238, 24, 15, 7),
                                Color.argb(190, 24, 15, 7),
                                Color.argb(40, 24, 15, 7)}));
                hero.addView(heroScrim, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                LinearLayout heroTexts = new LinearLayout(this);
                heroTexts.setOrientation(LinearLayout.VERTICAL);
                heroTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                heroTexts.setPadding(dp(20), dp(16), dp(20), dp(16));
                TextView featPill = metaPill("قائمة الأسبوع \u2726", false);
                LinearLayout.LayoutParams fpLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                fpLp.gravity = Gravity.START; featPill.setLayoutParams(fpLp);
                heroTexts.addView(featPill);
                TextView featTitle = tv(featP.title, 27, Color.WHITE, true);
                featTitle.setMaxLines(1);
                featTitle.setEllipsize(TextUtils.TruncateAt.END);
                featTitle.setPadding(0, dp(8), 0, 0);
                featTitle.setShadowLayer(dp(4), 0, dp(2), Color.BLACK);
                heroTexts.addView(featTitle);
                TextView featSub = tv(featNext != null
                        ? "التالي: " + featNext.title
                        : "خلصت القائمة كلها، برافو", 14,
                        Color.parseColor("#E8D9B8"), false);
                featSub.setMaxLines(2);
                featSub.setEllipsize(TextUtils.TruncateAt.END);
                featSub.setPadding(0, dp(5), 0, dp(12));
                heroTexts.addView(featSub);
                LinearLayout heroPlayRow = new LinearLayout(this);
                heroPlayRow.setOrientation(LinearLayout.HORIZONTAL);
                heroPlayRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                heroPlayRow.setGravity(Gravity.CENTER_VERTICAL);
                FrameLayout heroPlay = goldPlayCircle(54);
                heroPlay.setClickable(true); heroPlay.setForeground(ripple());
                heroPlay.setContentDescription("تشغيل الكل");
                heroPlay.setOnClickListener(v -> {
                    if (featNext != null) showPlayer(featP, featNext);
                    else showPlaylist(featP);
                });
                LinearLayout.LayoutParams hpLp = new LinearLayout.LayoutParams(dp(54), dp(54));
                hpLp.setMarginEnd(dp(12)); heroPlay.setLayoutParams(hpLp);
                heroPlayRow.addView(heroPlay);
                LinearLayout heroPlayTexts = new LinearLayout(this);
                heroPlayTexts.setOrientation(LinearLayout.VERTICAL);
                heroPlayTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                heroPlayTexts.addView(tv("تشغيل الكل", 16, Color.WHITE, true));
                heroPlayTexts.addView(tv(featP.videos.size() + " فيديو · فاضل "
                        + fmtRemain(featRemain), 12.5f,
                        Color.parseColor("#E8D9B8"), false));
                heroPlayRow.addView(heroPlayTexts);
                heroTexts.addView(heroPlayRow);
                FrameLayout.LayoutParams htLp = new FrameLayout.LayoutParams(
                        (int) (getResources().getDisplayMetrics().widthPixels * 0.78f),
                        ViewGroup.LayoutParams.MATCH_PARENT);
                htLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
                hero.addView(heroTexts, htLp);
                TextView heroDots = tv("\u25CF  \u25CB  \u25CB  \u25CB",
                        9, GOLD, true);
                heroDots.setGravity(Gravity.CENTER);
                FrameLayout.LayoutParams hdLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                hdLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                hdLp.bottomMargin = dp(8);
                hero.addView(heroDots, hdLp);
                hero.setOnClickListener(v -> {
                    filter = 0; scrollYPlaylist = 0; showPlaylist(featP);
                });
                col.addView(hero);
            }
        }

        View contRow = continueRowHome();
        if (contRow != null) col.addView(contRow);

        // section header
        LinearLayout sectionRow = new LinearLayout(this);
        sectionRow.setOrientation(LinearLayout.HORIZONTAL);
        sectionRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        sectionRow.setGravity(Gravity.CENTER_VERTICAL);
        View bar = new View(this);
        bar.setBackground(goldGradient(3));
        LinearLayout.LayoutParams barLp2 = new LinearLayout.LayoutParams(dp(5), dp(28));
        barLp2.setMarginEnd(dp(10)); bar.setLayoutParams(barLp2);
        sectionRow.addView(bar);
        TextView section = tv("قوائم التشغيل المميزة", 21, TEXT, true);
        sectionRow.addView(section, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView showAll = tv("عرض الكل ‹", 15, GOLD, true);
        showAll.setOnClickListener(v -> {
            homeFilter = 0; searchType = 0; searchDur = 0; searchState = 0;
            homeQuery = ""; showHome();
        });
        sectionRow.addView(showAll);
        LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        secLp.bottomMargin = dp(14); sectionRow.setLayoutParams(secLp);
        col.addView(sectionRow);

        final LinearLayout cardsBox = new LinearLayout(this);
        cardsBox.setOrientation(LinearLayout.VERTICAL);
        cardsBox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        col.addView(cardsBox);

        final Runnable[] render = new Runnable[1];
        final LinearLayout[] gridRow = new LinearLayout[1];
        final int[] gridCount = new int[1];
        render[0] = () -> {
            String q = search.getText().toString().trim();
            homeQuery = q;
            cardsBox.removeAllViews();
            gridRow[0] = null; gridCount[0] = 0;
            int resultTotal = 0;
            java.util.function.Predicate<Video> durOk = v -> {
                int dsec = v.durationSecs;
                if (searchDur == 1) return dsec > 0 && dsec < 300;
                if (searchDur == 2) return dsec >= 300 && dsec < 900;
                if (searchDur == 3) return dsec >= 900 && dsec <= 1800;
                if (searchDur == 4) return dsec > 1800;
                return true;
            };
            java.util.List<Playlist> ordered = new ArrayList<>(playlists);
            final int sortMode = homeFilter == 3 ? 1 : prefs.getInt("sort_mode", 0);
            if (sortMode == 1) {
                Collections.sort(ordered, (a, b) -> Long.compare(
                        prefs.getLong("lastwatched_" + b.id, 0),
                        prefs.getLong("lastwatched_" + a.id, 0)));
            } else if (sortMode == 2 || sortMode == 3) {
                Collections.sort(ordered, (a, b) -> {
                    int pa = a.videos.isEmpty() ? 0
                            : doneCount(a) * 100 / a.videos.size();
                    int pb = b.videos.isEmpty() ? 0
                            : doneCount(b) * 100 / b.videos.size();
                    return sortMode == 2 ? Integer.compare(pb, pa)
                            : Integer.compare(pa, pb);
                });
            } else if (sortMode == 4 || sortMode == 5) {
                Collections.sort(ordered, (a, b) -> {
                    long ra = 0, rb = 0;
                    for (Video v : a.videos) if (!isDone(a, v)) ra += v.durationSecs;
                    for (Video v : b.videos) if (!isDone(b, v)) rb += v.durationSecs;
                    return sortMode == 4 ? Long.compare(ra, rb)
                            : Long.compare(rb, ra);
                });
            }
            pinnedFirst(ordered);
            if (!q.isEmpty() && (searchType == 0 || searchType == 3)) {
                boolean anyNote = false;
                for (final Playlist np : playlists) for (final Video nv : np.videos) {
                    String nt = noteOf(nv);
                    if (nt.isEmpty() || !nt.contains(q)) continue;
                    if (!durOk.test(nv)) continue;
                    if (searchState == 1 && isDone(np, nv)) continue;
                    if (searchState == 2 && !isDone(np, nv)) continue;
                    resultTotal++;
                    if (!anyNote) {
                        TextView nh = tv("من ملاحظاتك", 20, GOLD, true);
                        nh.setPadding(0, 0, 0, dp(10)); cardsBox.addView(nh);
                        anyNote = true;
                    }
                    LinearLayout nc = new LinearLayout(this);
                    nc.setOrientation(LinearLayout.VERTICAL);
                    nc.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                    nc.setBackground(rounded(CARD_NEXT, BORDER, 1, 24));
                    nc.setForeground(ripple());
                    nc.setPadding(dp(16), dp(14), dp(16), dp(14));
                    LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    nlp.bottomMargin = dp(12); nc.setLayoutParams(nlp);
                    nc.addView(tv(nv.title, 17, TEXT, true));
                    TextView npl = tv(np.title, 13, MUTED, false);
                    npl.setPadding(0, dp(4), 0, dp(6)); nc.addView(npl);
                    nc.addView(tv(nt, 15, TEXT, false));
                    nc.setOnClickListener(v -> showPlayer(np, nv));
                    cardsBox.addView(nc);
                }
            }
            // matching videos (search type فيديو, or any query in الكل)
            if ((searchType == 1 || (searchType == 0 && !q.isEmpty()))
                    && !(q.isEmpty() && searchDur == 0 && searchState == 0)) {
                boolean anyVideo = false;
                int shownVideos = 0;
                for (final Playlist vp : ordered) {
                    for (final Video vv : vp.videos) {
                        if (!q.isEmpty() && !vv.title.contains(q)
                                && !vp.title.contains(q)) continue;
                        if (!durOk.test(vv)) continue;
                        if (searchState == 1 && isDone(vp, vv)) continue;
                        if (searchState == 2 && !isDone(vp, vv)) continue;
                        if (!anyVideo) {
                            TextView vh = tv("فيديوهات مطابقة", 20, GOLD, true);
                            vh.setPadding(0, dp(6), 0, dp(10));
                            cardsBox.addView(vh);
                            anyVideo = true;
                        }
                        resultTotal++;
                        if (shownVideos >= 40) continue;
                        shownVideos++;
                        LinearLayout vc = new LinearLayout(this);
                        vc.setOrientation(LinearLayout.HORIZONTAL);
                        vc.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                        vc.setGravity(Gravity.CENTER_VERTICAL);
                        vc.setBackground(rounded(CARD, BORDER, 1, 20));
                        vc.setElevation(dp(4));
                        vc.setForeground(ripple());
                        vc.setPadding(dp(10), dp(10), dp(10), dp(10));
                        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                        vlp.bottomMargin = dp(12); vc.setLayoutParams(vlp);
                        FrameLayout vThumbWrap = new FrameLayout(this);
                        clipRounded(vThumbWrap, 14);
                        ImageView vThumb = new ImageView(this);
                        vThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        loadThumb(vThumb, vv.ytId);
                        vThumbWrap.addView(vThumb, new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT));
                        TextView vDur = tv(fmtDur(vv.durationSecs), 11.5f,
                                Color.WHITE, true);
                        vDur.setPadding(dp(6), dp(2), dp(6), dp(2));
                        vDur.setBackground(rounded(Color.argb(200, 15, 8, 3),
                                Color.TRANSPARENT, 0, 7));
                        FrameLayout.LayoutParams vDurLp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                        vDurLp.gravity = Gravity.BOTTOM | Gravity.START;
                        vDurLp.setMargins(dp(5), 0, 0, dp(5));
                        vThumbWrap.addView(vDur, vDurLp);
                        LinearLayout.LayoutParams vtwLp = new LinearLayout.LayoutParams(
                                dp(124), dp(72));
                        vtwLp.setMarginEnd(dp(12));
                        vc.addView(vThumbWrap, vtwLp);
                        LinearLayout vTexts = new LinearLayout(this);
                        vTexts.setOrientation(LinearLayout.VERTICAL);
                        vTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                        TextView vTitle = tv(vv.title, 16, TEXT, true);
                        vTitle.setMaxLines(2);
                        vTitle.setEllipsize(TextUtils.TruncateAt.END);
                        vTexts.addView(vTitle);
                        TextView vMeta = tv(vp.title + " · "
                                + (isDone(vp, vv) ? "خلصته" : "لسه"),
                                13, MUTED, false);
                        vMeta.setPadding(0, dp(5), 0, 0);
                        vTexts.addView(vMeta);
                        vc.addView(vTexts, new LinearLayout.LayoutParams(0,
                                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        vc.setOnClickListener(v -> showPlayer(vp, vv));
                        cardsBox.addView(vc);
                    }
                }
                if (anyVideo && resultTotal > shownVideos) {
                    TextView more = tv("وفيه نتائج أكتر، ضيّق البحث أو الفلاتر",
                            13.5f, MUTED, false);
                    more.setGravity(Gravity.CENTER);
                    more.setPadding(0, dp(4), 0, dp(12));
                    cardsBox.addView(more);
                }
            }
            for (final Playlist p : ordered) {
                if (searchType == 1 || searchType == 3) break;
                int d = doneCount(p), t = p.videos.size();
                if (homeFilter == 1 && !(d > 0 && d < t)) continue;
                if (homeFilter == 2 && !(t > 0 && d == t)) continue;
                if (searchState == 1 && t > 0 && d == t) continue;
                if (searchState == 2 && !(t > 0 && d == t)) continue;
                if (searchDur != 0) {
                    boolean anyDur = false;
                    for (Video v : p.videos) if (durOk.test(v)) { anyDur = true; break; }
                    if (!anyDur) continue;
                }
                boolean match = q.isEmpty() || p.title.contains(q);
                if (!match && searchType == 0) {
                    for (Video v : p.videos) if (v.title.contains(q) || noteOf(v).contains(q)) { match = true; break; }
                }
                if (!match) continue;
                resultTotal++;
                long remain = 0;
                for (Video v : p.videos) if (!isDone(p, v)) remain += v.durationSecs;
                int pct = t == 0 ? 0 : d * 100 / t;

                LinearLayout card = new LinearLayout(this);
                // v7.6: vertical grid card (thumbnail on top, texts below).
                // Horizontal + MATCH_PARENT children made huge empty cards.
                card.setOrientation(LinearLayout.VERTICAL);
                card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                card.setGravity(Gravity.FILL_HORIZONTAL);
                card.setBackground(rounded(CARD, BORDER, 1, 24));
                card.setElevation(dp(8));
                card.setForeground(ripple());
                card.setPadding(dp(10), dp(10), dp(10), dp(10));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                card.setLayoutParams(lp);

                // thumbnail (right in RTL) with play overlay + duration
                FrameLayout thumbWrap = new FrameLayout(this);
                LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(96));
                thumbWrap.setLayoutParams(twLp);
                ImageView thumb = new ImageView(this);
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                clipRounded(thumbWrap, 16);
                if (!p.videos.isEmpty()) loadThumb(thumb, p.videos.get(0).ytId);
                thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                FrameLayout play = new FrameLayout(this);
                play.setBackground(goldGradient(999));
                play.setElevation(dp(6));
                IconView playIc = new IconView("play", ON_GOLD);
                FrameLayout.LayoutParams playIcLp = new FrameLayout.LayoutParams(dp(22), dp(22));
                playIcLp.gravity = Gravity.CENTER; play.addView(playIc, playIcLp);
                FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(dp(44), dp(44));
                playLp.gravity = Gravity.CENTER;
                thumbWrap.addView(play, playLp);
                TextView dur = tv(fmtDur((int) Math.min(remain, Integer.MAX_VALUE)), 12, TEXT, true);
                dur.setGravity(Gravity.CENTER);
                dur.setPadding(dp(8), dp(2), dp(8), dp(2));
                dur.setBackground(rounded(Color.argb(190, 20, 12, 5), BORDER, 0, 8));
                FrameLayout.LayoutParams durLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                durLp.gravity = Gravity.BOTTOM | Gravity.START;
                durLp.setMargins(dp(6), 0, 0, dp(6));
                thumbWrap.addView(dur, durLp);
                FrameLayout pin = pinButton(p, () -> showHome());
                FrameLayout.LayoutParams pinLp = new FrameLayout.LayoutParams(dp(40), dp(40));
                pinLp.gravity = Gravity.TOP | Gravity.START;
                pinLp.setMargins(dp(6), dp(6), 0, 0);
                thumbWrap.addView(pin, pinLp);
                card.addView(thumbWrap);

                LinearLayout texts = new LinearLayout(this);
                texts.setOrientation(LinearLayout.VERTICAL);
                texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                texts.setPadding(dp(4), dp(10), dp(4), dp(2));
                TextView title = tv(p.title, 16.5f, TEXT, true);
                title.setMaxLines(2); title.setEllipsize(TextUtils.TruncateAt.END);
                texts.addView(title);
                LinearLayout metaRow = new LinearLayout(this);
                metaRow.setOrientation(LinearLayout.HORIZONTAL);
                metaRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                metaRow.setGravity(Gravity.CENTER_VERTICAL);
                metaRow.setPadding(0, dp(6), 0, dp(2));
                IconView listIc = new IconView("list", GOLD);
                LinearLayout.LayoutParams liLp = new LinearLayout.LayoutParams(dp(18), dp(18));
                liLp.setMarginEnd(dp(6)); metaRow.addView(listIc, liLp);
                metaRow.addView(tv(t + " فيديو · تم إنجاز " + d, 14, MUTED, false));
                texts.addView(metaRow);
                Video nextV = nextVideo(p);
                LinearLayout nextRow = new LinearLayout(this);
                nextRow.setOrientation(LinearLayout.HORIZONTAL);
                nextRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                nextRow.setGravity(Gravity.CENTER_VERTICAL);
                nextRow.setPadding(0, dp(3), 0, dp(2));
                IconView playIc2 = new IconView("play", GOLD);
                LinearLayout.LayoutParams piLp = new LinearLayout.LayoutParams(dp(16), dp(16));
                piLp.setMarginEnd(dp(6)); nextRow.addView(playIc2, piLp);
                TextView nextTv = tv(nextV != null
                        ? "التالي: " + nextV.title : "خلصت القائمة كلها، برافو",
                        13.5f, TEXT, false);
                nextTv.setMaxLines(2);
                nextTv.setEllipsize(TextUtils.TruncateAt.END);
                nextRow.addView(nextTv, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                // v7.3 grid: next-video row omitted for compact cards
                LinearLayout timeRow = new LinearLayout(this);
                timeRow.setOrientation(LinearLayout.HORIZONTAL);
                timeRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                timeRow.setGravity(Gravity.CENTER_VERTICAL);
                timeRow.setPadding(0, dp(3), 0, 0);
                IconView clockIc = new IconView("clock", GOLD);
                LinearLayout.LayoutParams ciLp = new LinearLayout.LayoutParams(dp(17), dp(17));
                ciLp.setMarginEnd(dp(6)); timeRow.addView(clockIc, ciLp);
                timeRow.addView(tv("فاضل لك " + fmtRemain(remain) + " مشاهدة",
                        13.5f, MUTED, false));
                // v7.3 grid: remaining-time row omitted (duration on thumb)
                ProgressBar bar2 = new ProgressBar(this, null,
                        android.R.attr.progressBarStyleHorizontal);
                bar2.setMax(Math.max(t, 1)); bar2.setProgress(d);
                bar2.getProgressDrawable().setColorFilter(GOLD,
                        android.graphics.PorterDuff.Mode.SRC_IN);
                LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
                barLp.topMargin = dp(8); barLp.bottomMargin = dp(3);
                texts.addView(bar2, barLp);
                LinearLayout pctRow = new LinearLayout(this);
                pctRow.setOrientation(LinearLayout.HORIZONTAL);
                pctRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                TextView pctTv = tv(pct + "%", 14, GOLD, true);
                pctRow.addView(pctTv, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                pctRow.addView(tv(d + " / " + t, 14, MUTED, false));
                texts.addView(pctRow);
                LinearLayout bottomRow = new LinearLayout(this);
                bottomRow.setOrientation(LinearLayout.HORIZONTAL);
                bottomRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                bottomRow.setGravity(Gravity.CENTER_VERTICAL);
                bottomRow.setPadding(0, dp(7), 0, 0);
                String status = isPinned(p) ? "مثبتة فوق"
                        : t > 0 && d == t ? "مكتملة"
                         : d > 0 ? "قيد التنفيذ"
                        : "لسه ما بدأتش";
                TextView statusChip = tv(status, 12.5f, GOLD, true);
                statusChip.setPadding(dp(12), dp(5), dp(12), dp(5));
                statusChip.setBackground(rounded(CHIP_BG, BORDER, 1, 999));
                statusChip.setGravity(Gravity.CENTER);
                statusChip.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                statusChip.setIncludeFontPadding(false);
                bottomRow.addView(statusChip, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                View spacer = new View(this);
                bottomRow.addView(spacer, new LinearLayout.LayoutParams(0, dp(1), 1f));
                FrameLayout arrow = iconBadge("arrow", 36, 20, GOLD, CARD_NEXT, 999);
                bottomRow.addView(arrow, new LinearLayout.LayoutParams(dp(36), dp(36)));
                texts.addView(bottomRow);
                card.addView(texts, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                card.setOnClickListener(v -> { filter = 0; scrollYPlaylist = 0; showPlaylist(p); });
                // v7.3: two-column elegant grid
                if (gridRow[0] == null || gridCount[0] % 2 == 0) {
                    gridRow[0] = new LinearLayout(this);
                    gridRow[0].setOrientation(LinearLayout.HORIZONTAL);
                    gridRow[0].setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                    LinearLayout.LayoutParams grLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    grLp.bottomMargin = dp(14); gridRow[0].setLayoutParams(grLp);
                    cardsBox.addView(gridRow[0]);
                } else {
                    LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(12), dp(1));
                    gridRow[0].addView(new View(this), spLp);
                }
                gridRow[0].addView(card);
                gridCount[0]++;
            }
            if (gridCount[0] % 2 == 1 && gridRow[0] != null) {
                LinearLayout.LayoutParams spLp2 = new LinearLayout.LayoutParams(dp(12), dp(1));
                gridRow[0].addView(new View(this), spLp2);
                View filler = new View(this);
                gridRow[0].addView(filler, new LinearLayout.LayoutParams(0, dp(1), 1f));
            }
            if (cardsBox.getChildCount() == 0) {
                TextView empty = tv(q.isEmpty() && searchType == 0
                        && searchDur == 0 && searchState == 0
                        ? "مفيش قوائم في التصنيف ده"
                        : "مفيش حاجة مطابقة، جرّب تغيّر الفلاتر",
                        16, MUTED, false);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, dp(24), 0, dp(24));
                cardsBox.addView(empty);
            }
            resultCount.setText(resultTotal + " نتيجة");
        };

        // build search filter chips (functional, update in place)
        String[] typeLabels = {"الكل", "فيديو", "قائمة", "ملاحظات"};
        final Button[] typeBtns = new Button[4];
        for (int i = 0; i < 4; i++) {
            final int mode = i;
            Button cb = chipButton(typeLabels[i]);
            cb.setTextSize(14.5f);
            styleChip(cb, searchType == i);
            typeBtns[i] = cb;
            cb.setOnClickListener(v -> {
                searchType = mode;
                for (int j = 0; j < 4; j++) styleChip(typeBtns[j], j == mode);
                render[0].run();
            });
            LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            if (i > 0) cbLp.setMarginStart(dp(8));
            typeRow.addView(cb, cbLp);
        }
        String[] durLabels = {"الكل", "أقل من 5د", "5 - 15د", "15 - 30د", "أكتر من 30د"};
        final Button[] durBtns = new Button[5];
        for (int i = 0; i < 5; i++) {
            final int mode = i;
            Button cb = chipButton(durLabels[i]);
            cb.setTextSize(13.5f);
            cb.setPadding(dp(6), 0, dp(6), 0);
            styleChip(cb, searchDur == i);
            durBtns[i] = cb;
            cb.setOnClickListener(v -> {
                searchDur = mode;
                for (int j = 0; j < 5; j++) styleChip(durBtns[j], j == mode);
                render[0].run();
            });
            LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            if (i > 0) cbLp.setMarginStart(dp(7));
            durRow.addView(cb, cbLp);
        }
        String[] stateLabels = {"الكل", "لسه ما خلصتش", "خلصت"};
        final Button[] stateBtns = new Button[3];
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            Button cb = chipButton(stateLabels[i]);
            cb.setTextSize(14.5f);
            styleChip(cb, searchState == i);
            stateBtns[i] = cb;
            cb.setOnClickListener(v -> {
                searchState = mode;
                for (int j = 0; j < 3; j++) styleChip(stateBtns[j], j == mode);
                render[0].run();
            });
            LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            if (i > 0) cbLp.setMarginStart(dp(8));
            stateRow.addView(cb, cbLp);
        }
        resetBtn.setOnClickListener(v -> {
            searchType = 0; searchDur = 0; searchState = 0; homeFilter = 0;
            homeQuery = "";
            search.setText("");
            for (int j = 0; j < 4; j++) styleChip(typeBtns[j], j == 0);
            for (int j = 0; j < 5; j++) styleChip(durBtns[j], j == 0);
            for (int j = 0; j < 3; j++) styleChip(stateBtns[j], j == 0);
            render[0].run();
            Toast.makeText(this, "رجعنا الفلاتر زي ما كانت",
                    Toast.LENGTH_SHORT).show();
        });

        String[] chipLabels = {"الكل \u2726", "قيد التنفيذ", "مكتملة", "الأحدث", "أكثر"};
        final Button[] chipBtns = new Button[5];
        for (int i = 0; i < 5; i++) {
            final int mode = i;
            Button cb = chipButton(chipLabels[i]);
            cb.setTextSize(14.5f);
            cb.setPadding(dp(8), 0, dp(8), 0);
            styleChip(cb, mode < 4 && homeFilter == mode);
            chipBtns[i] = cb;
            cb.setOnClickListener(v -> {
                if (mode == 4) {
                    homeFiltersOpen = !homeFiltersOpen;
                    showHome();
                    return;
                }
                homeFilter = mode;
                for (int j = 0; j < 4; j++) styleChip(chipBtns[j], j == mode);
                render[0].run();
            });
            LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            if (i > 0) cbLp.setMarginStart(dp(8));
            chipsRow.addView(cb, cbLp);
        }
        render[0].run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            public void onTextChanged(CharSequence c, int a, int b, int d) { render[0].run(); }
            public void afterTextChanged(Editable e) {}
        });

        // v7.2 (was v7.1): smart plan prominent at top of home
        col.addView(smartPlanCard(true));
        // تقدمك الكلي card
        LinearLayout prog = new LinearLayout(this);
        prog.setOrientation(LinearLayout.HORIZONTAL);
        prog.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        prog.setGravity(Gravity.CENTER_VERTICAL);
        prog.setBackground(gradientHero());
        prog.setElevation(dp(12));
        prog.setPadding(dp(20), dp(20), dp(20), dp(20));
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        progLp.bottomMargin = dp(18); prog.setLayoutParams(progLp);
        LinearLayout progTexts = new LinearLayout(this);
        progTexts.setOrientation(LinearLayout.VERTICAL);
        progTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        progTexts.addView(tv("تقدمك الكلي", 24, TEXT, true));
        TextView progSub = tv(percent >= 50 ? "أحسنت! أنت قريب من هدفك"
                : "خلصت " + done + " من " + total + " فيديو، كمل يا بطل", 14, MUTED, false);
        progSub.setPadding(0, dp(4), 0, dp(16));
        progTexts.addView(progSub);
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        stats.addView(statCol("list", "" + playlists.size(), "قائمة تشغيل"),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stats.addView(statCol("play", "" + done, "فيديو خلصته"),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stats.addView(statCol("clock", String.format(Locale.US, "%d:%02d",
                remainAll / 3600, (remainAll % 3600) / 60), "ساعة متبقية"),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        progTexts.addView(stats);
        prog.addView(progTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.25f));
        RingView ring = new RingView(percent);
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(dp(118), dp(118));
        ringLp.setMarginStart(dp(14));
        prog.addView(ring, ringLp);
        col.addView(prog);
        col.addView(goalCard());

        // ---- v7.0 compact quick actions (sections moved to their tabs:
        // continue screen, smart plan + nearly-finished in قوائمي,
        // goal/watch-time in التقدم) ----
        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        quick.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams quickLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        quickLp.topMargin = dp(4); quickLp.bottomMargin = dp(14);
        quick.setLayoutParams(quickLp);
        String[][] quickItems = {{"play","أكمل"},{"clock","لاحقًا"},{"cards","مراجعة"},
                {"plus","أضف"},{"refresh","حدّث"}};
        for (int i = 0; i < quickItems.length; i++) {
            final int qi = i;
            LinearLayout qb = new LinearLayout(this);
            qb.setOrientation(LinearLayout.VERTICAL);
            qb.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            qb.setGravity(Gravity.CENTER);
            qb.setBackground(rounded(CARD, BORDER, 1, 18));
            qb.setElevation(dp(4));
            qb.setForeground(ripple());
            qb.setClickable(true);
            qb.setPadding(dp(6), dp(12), dp(6), dp(10));
            IconView qic = new IconView(quickItems[i][0], GOLD);
            LinearLayout.LayoutParams qicLp = new LinearLayout.LayoutParams(dp(26), dp(26));
            qicLp.gravity = Gravity.CENTER_HORIZONTAL; qb.addView(qic, qicLp);
            TextView qlb = tv(quickItems[i][1], 13.5f, TEXT, true);
            qlb.setGravity(Gravity.CENTER);
            qlb.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            qlb.setIncludeFontPadding(false);
            qlb.setPadding(0, dp(5), 0, 0);
            qb.addView(qlb, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            qb.setContentDescription(quickItems[i][1]);
            qb.setOnClickListener(v -> {
                if (qi == 0) showContinue();
                else if (qi == 1) showWatchLater();
                else if (qi == 2) { reviewIdx = 0; reviewRevealed = false; showReview(); }
                else if (qi == 3) showAddByLink();
                else refreshPlaylistsFromYouTube();
            });
            LinearLayout.LayoutParams qbLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) qbLp.setMarginStart(dp(10));
            quick.addView(qb, qbLp);
        }
        col.addView(quick);

        TextView verHome = tv("نسخة 9.3", 12, MUTED, false);
        verHome.setGravity(Gravity.CENTER);
        verHome.setPadding(0, dp(6), 0, dp(6));
        col.addView(verHome);
        setScreen(withBottomNav(scroll(col), 0));
    }

    // ---------- playlist ----------
    void showPlaylist(final Playlist p) {
        rememberScreen("playlist", p.id);
        screen = 1; currentPlaylist = p; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(0, 0, 0, dp(28));

        // v7.8 playlist mockup: full-bleed cover, ornamented top bar,
        // status pill, big gold play overlapping the cover bottom.
        long totalDur = 0;
        for (Video vv : p.videos) totalDur += vv.durationSecs;
        final long totalDurF = totalDur;
        Video coverTmp = nextVideo(p);
        if (coverTmp == null && !p.videos.isEmpty()) coverTmp = p.videos.get(0);
        final Video coverVideo = coverTmp;
        FrameLayout coverWrap = new FrameLayout(this);
        coverWrap.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(348)));
        FrameLayout cover = new FrameLayout(this);
        cover.setBackground(gradientHero());
        cover.setElevation(dp(12));
        clipRounded(cover, 30);
        FrameLayout.LayoutParams coverLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(306));
        coverLp.gravity = Gravity.TOP;
        cover.setLayoutParams(coverLp);
        if (coverVideo != null) {
            ImageView headerImg = new ImageView(this);
            headerImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            headerImg.setAlpha(0.96f);
            loadThumb(headerImg, coverVideo.ytId);
            cover.addView(headerImg, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }
        View coverScrim = new View(this);
        GradientDrawable scrim = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(150, 10, 5, 2), Color.argb(25, 0, 0, 0),
                        Color.argb(70, 10, 5, 2), Color.argb(225, 26, 18, 11)});
        coverScrim.setBackground(scrim);
        cover.addView(coverScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout coverTop = new LinearLayout(this);
        coverTop.setOrientation(LinearLayout.HORIZONTAL);
        coverTop.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        coverTop.setGravity(Gravity.CENTER_VERTICAL);
        coverTop.setPadding(dp(16), dp(16), dp(16), 0);
        FrameLayout back = new FrameLayout(this);
        back.setBackground(rounded(Color.argb(130, 20, 11, 6),
                Color.argb(180, 227, 185, 78), 1, 999));
        back.setElevation(dp(4));
        back.setClickable(true); back.setForeground(ripple());
        back.setContentDescription("رجوع لقوائمي");
        IconView backIcon = new IconView("arrow", Color.WHITE);
        backIcon.setRotation(180f);
        FrameLayout.LayoutParams biLp = new FrameLayout.LayoutParams(dp(24), dp(24));
        biLp.gravity = Gravity.CENTER;
        back.addView(backIcon, biLp);
        back.setOnClickListener(v -> { scrollYPlaylist = 0; showPlaylists(); });
        coverTop.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView coverTitle = tv("\u2726  قائمة تشغيل  \u2726", 16, GOLD, true);
        coverTitle.setGravity(Gravity.CENTER);
        coverTitle.setShadowLayer(dp(3), 0, dp(1), Color.BLACK);
        coverTop.addView(coverTitle, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout dotsBtn = iconBadge("dots", 48, 24, Color.WHITE,
                Color.argb(130, 20, 11, 6), 999);
        dotsBtn.setForeground(ripple()); dotsBtn.setClickable(true);
        dotsBtn.setContentDescription("اختيارات القائمة");
        dotsBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(p.title)
                .setItems(new String[]{"افتحها في يوتيوب", "انسخ لينك القائمة",
                        "شارك القائمة", "رتّب الفيديوهات بالسحب",
                        "رتّب قوائمك بالسحب", "تنزيلاتي"},
                        (d, w) -> {
                            if (w == 0) openGreenTuberPlaylist(p);
                            else if (w == 1) copyText(
                                    "https://www.youtube.com/playlist?list=" + p.ytId);
                            else if (w == 2) shareText(p.title,
                                    "https://www.youtube.com/playlist?list=" + p.ytId);
                            else if (w == 3) showReorderVideos(p);
                            else if (w == 4) showReorderPlaylists();
                            else showDownloads();
                        }).show());
        LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        dotsLp.setMarginEnd(dp(10));
        coverTop.addView(dotsBtn, dotsLp);
        FrameLayout sharePlBtn = iconBadge("share", 48, 24, Color.WHITE,
                Color.argb(130, 20, 11, 6), 999);
        sharePlBtn.setForeground(ripple()); sharePlBtn.setClickable(true);
        sharePlBtn.setContentDescription("شارك القائمة");
        sharePlBtn.setOnClickListener(v -> shareText(p.title,
                "https://www.youtube.com/playlist?list=" + p.ytId));
        coverTop.addView(sharePlBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        FrameLayout.LayoutParams ctLp3 = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ctLp3.gravity = Gravity.TOP;
        cover.addView(coverTop, ctLp3);
        int done0 = doneCount(p);
        String statusText = p.videos.isEmpty() ? "قائمة تشغيل"
                : done0 >= p.videos.size() ? "\u265B مكتملة"
                : done0 > 0 ? "\u265B قيد التنفيذ" : "\u265B مميزة";
        TextView statusPill = metaPill(statusText, false);
        statusPill.setBackground(rounded(Color.argb(150, 20, 11, 6),
                Color.argb(200, 227, 185, 78), 1, 999));
        statusPill.setTextColor(GOLD);
        FrameLayout.LayoutParams spLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.gravity = Gravity.BOTTOM | Gravity.START;
        spLp.setMargins(dp(18), 0, 0, dp(24));
        cover.addView(statusPill, spLp);
        coverWrap.addView(cover);
        FrameLayout coverPlay = new FrameLayout(this);
        coverPlay.setBackground(goldGradient(999));
        coverPlay.setElevation(dp(12));
        coverPlay.setForeground(ripple()); coverPlay.setClickable(true);
        coverPlay.setContentDescription("شغّل التالي");
        IconView coverPlayIcon = new IconView("play", ON_GOLD);
        FrameLayout.LayoutParams cpiLp = new FrameLayout.LayoutParams(dp(42), dp(42));
        cpiLp.gravity = Gravity.CENTER;
        coverPlay.addView(coverPlayIcon, cpiLp);
        FrameLayout.LayoutParams cpLp2 = new FrameLayout.LayoutParams(dp(84), dp(84));
        cpLp2.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        coverWrap.addView(coverPlay, cpLp2);
        coverPlay.setOnClickListener(v -> {
            Video nx = nextVideo(p);
            if (nx != null) showPlayer(p, nx);
            else if (!p.videos.isEmpty()) showPlayer(p, p.videos.get(0));
        });
        col.addView(coverWrap);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body.setPadding(dp(20), dp(10), dp(20), 0);
        col.addView(body);

        final LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body.addView(header);

        // Actions like the mockup: big gold play-all + circular
        // save / downloads / shuffle, all working.
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        btnRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.topMargin = dp(16); brLp.bottomMargin = dp(8);
        btnRow.setLayoutParams(brLp);
        LinearLayout playAllBtn = iconTextButton("play", "تشغيل الكل", true);
        playAllBtn.setBackground(goldGradient(999));
        playAllBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        ((TextView) playAllBtn.getChildAt(1)).setTextSize(15);
        LinearLayout.LayoutParams paLp = new LinearLayout.LayoutParams(0, dp(60), 1.25f);
        paLp.setMarginEnd(dp(12)); paLp.bottomMargin = 0;
        playAllBtn.setLayoutParams(paLp);
        playAllBtn.setOnClickListener(v -> {
            Video nx = nextVideo(p);
            if (nx != null) showPlayer(p, nx);
            else if (!p.videos.isEmpty()) showPlayer(p, p.videos.get(0));
        });
        btnRow.addView(playAllBtn);
        LinearLayout saveBtn = circleAction("bookmark", "حفظ", false, v -> {
            Video nx = nextVideo(p);
            if (nx == null && !p.videos.isEmpty()) nx = p.videos.get(0);
            if (nx != null) {
                toggleWatchLater(nx);
                Toast.makeText(this, isWatchLater(nx)
                        ? "اتحفظ التالي في أكمل لاحقًا"
                        : "اتشال التالي من أكمل لاحقًا", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(dp(58),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        svLp.setMarginEnd(dp(6));
        btnRow.addView(saveBtn, svLp);
        LinearLayout dlBtn = circleAction("download", "تنزيل", false,
                v -> showDownloads());
        LinearLayout.LayoutParams dlLp = new LinearLayout.LayoutParams(dp(58),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        dlLp.setMarginEnd(dp(6));
        btnRow.addView(dlBtn, dlLp);
        LinearLayout shuffleBtn = circleAction("shuffle", "عشوائي", false, v -> {
            java.util.List<Video> pool = new ArrayList<>();
            for (Video vv : p.videos) if (!isDone(p, vv)) pool.add(vv);
            if (pool.isEmpty()) pool.addAll(p.videos);
            if (!pool.isEmpty()) showPlayer(p,
                    pool.get(new java.util.Random().nextInt(pool.size())));
        });
        btnRow.addView(shuffleBtn, new LinearLayout.LayoutParams(dp(58),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(btnRow);
        body.addView(ornamentDivider());

        final LinearLayout sectionBox = new LinearLayout(this);
        sectionBox.setOrientation(LinearLayout.VERTICAL);
        sectionBox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body.addView(sectionBox);

        final LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        HorizontalScrollView chipsScroll = new HorizontalScrollView(this);
        chipsScroll.setHorizontalScrollBarEnabled(false);
        chipsScroll.addView(chips);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chLp.bottomMargin = dp(14);
        chipsScroll.setLayoutParams(chLp);
        body.addView(chipsScroll);

        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body.addView(list);

        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            int d = doneCount(p), t = p.videos.size();
            long remain = 0;
            for (Video v : p.videos) if (!isDone(p, v)) remain += v.durationSecs;
            int pct = t == 0 ? 0 : d * 100 / t;
            Video next = nextVideo(p);

            header.removeAllViews();
            TextView plTitle = tv(p.title, 30, TEXT, true);
            plTitle.setLineSpacing(0, 1.12f);
            header.addView(plTitle);
            header.addView(ornamentDivider());
            TextView info = tv(t + " فيديو · خلصت " + d + " · فاضل لك "
                    + fmtRemain(remain), 15, MUTED, false);
            header.addView(info);
            // Channel-style row: avatar + name + open-in-YouTube pill
            // (the mockup's subscribe button, mapped to a real action).
            LinearLayout chanRow = new LinearLayout(this);
            chanRow.setOrientation(LinearLayout.HORIZONTAL);
            chanRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            chanRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams chanLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            chanLp.topMargin = dp(16); chanLp.bottomMargin = dp(4);
            chanRow.setLayoutParams(chanLp);
            FrameLayout avatarBox = new FrameLayout(this);
            avatarBox.setBackground(rounded(CARD_NEXT, GOLD, 2, 999));
            avatarBox.setPadding(dp(3), dp(3), dp(3), dp(3));
            clipRounded(avatarBox, 999);
            if (coverVideo != null) {
                ImageView avImg = new ImageView(this);
                avImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                loadThumb(avImg, coverVideo.ytId);
                avatarBox.addView(avImg, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            }
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(58), dp(58));
            avLp.setMarginEnd(dp(14));
            chanRow.addView(avatarBox, avLp);
            LinearLayout chanTexts = new LinearLayout(this);
            chanTexts.setOrientation(LinearLayout.VERTICAL);
            chanTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            chanTexts.addView(tv("قائمتك \u2713", 17, TEXT, true));
            TextView chanSub = tv(next != null ? "التالي: " + next.title
                    : "خلصت القائمة كلها، برافو", 13, MUTED, false);
            chanSub.setMaxLines(1);
            chanSub.setEllipsize(TextUtils.TruncateAt.END);
            chanTexts.addView(chanSub);
            chanRow.addView(chanTexts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView openPill = metaPill("افتحها في يوتيوب", false);
            openPill.setTextSize(14);
            openPill.setPadding(dp(16), dp(9), dp(16), dp(9));
            openPill.setClickable(true); openPill.setForeground(ripple());
            openPill.setOnClickListener(v -> openGreenTuberPlaylist(p));
            chanRow.addView(openPill);
            header.addView(chanRow);
            // Stats row with dividers, like the mockup.
            LinearLayout statsRow = new LinearLayout(this);
            statsRow.setOrientation(LinearLayout.HORIZONTAL);
            statsRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            statsRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            stLp.topMargin = dp(14);
            statsRow.setLayoutParams(stLp);
            String[][] stats = {
                    {"list", t + " فيديو"},
                    {"clock", fmtRemain(totalDurF)},
                    {"chart", pct + "% مكتمل"}};
            for (int i = 0; i < stats.length; i++) {
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.HORIZONTAL);
                cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                cell.setGravity(Gravity.CENTER);
                IconView sIcon = new IconView(stats[i][0], GOLD);
                LinearLayout.LayoutParams siLp = new LinearLayout.LayoutParams(dp(20), dp(20));
                siLp.setMarginEnd(dp(7));
                cell.addView(sIcon, siLp);
                cell.addView(tv(stats[i][1], 14.5f, TEXT, true));
                statsRow.addView(cell, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                if (i < stats.length - 1) {
                    View div = new View(this);
                    div.setBackgroundColor(BORDER); div.setAlpha(0.5f);
                    statsRow.addView(div, new LinearLayout.LayoutParams(
                            Math.max(1, dp(1)), dp(26)));
                }
            }
            header.addView(statsRow);
            LinearLayout progHead = new LinearLayout(this);
            progHead.setOrientation(LinearLayout.HORIZONTAL);
            progHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            phLp.topMargin = dp(14); phLp.bottomMargin = dp(7);
            progHead.setLayoutParams(phLp);
            progHead.addView(tv("تقدمك في القائمة", 14, MUTED, true),
                    new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView progVal = tv(d + " من " + t, 14, GOLD, true);
            progVal.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
            progHead.addView(progVal);
            header.addView(progHead);
            header.addView(goldBar(t, d), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(8)));

            sectionBox.removeAllViews();
            LinearLayout secRow = new LinearLayout(this);
            secRow.setOrientation(LinearLayout.HORIZONTAL);
            secRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            secRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout secTexts = new LinearLayout(this);
            secTexts.setOrientation(LinearLayout.VERTICAL);
            secTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            secTexts.addView(tv("الفيديوهات في القائمة", 20, TEXT, true));
            secTexts.addView(tv(t + " فيديو", 13, MUTED, false));
            secRow.addView(secTexts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            String[] sortLabels2 = {"الافتراضي", "الأقصر", "الأطول", "الأحدث إضافة"};
            String[] sortItems2 = {"الافتراضي (ترتيبك بالسحب)", "الأقصر",
                    "الأطول", "الأحدث إضافة", "⇅ رتّب الفيديوهات بالسحب"};
            int vidSort = prefs.getInt("vid_sort", 0);
            TextView sortBtn = tv(sortLabels2[vidSort] + "  \u2304", 15, GOLD, true);
            sortBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
            sortBtn.setClickable(true); sortBtn.setForeground(ripple());
            sortBtn.setContentDescription("ترتيب الفيديوهات");
            sortBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("رتّب الفيديوهات إزاي؟")
                    .setItems(sortItems2, (dlg, w) -> {
                        if (w == 4) { showReorderVideos(p); return; }
                        prefs.edit().putInt("vid_sort", w).apply();
                        refresh[0].run();
                    }).show());
            secRow.addView(sortBtn);
            LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            secLp.bottomMargin = dp(12);
            secRow.setLayoutParams(secLp);
            sectionBox.addView(secRow);

            chips.removeAllViews();
            String[] labels = {"الكل (" + t + ")", "لسه (" + (t - d) + ")",
                    "خلصت (" + d + ")"};
            for (int i = 0; i < 3; i++) {
                final int idx = i;
                Button chip = new Button(this);
                chip.setText(labels[i]); chip.setTextSize(15);
                chip.setAllCaps(false);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                if (filter == idx) {
                    chip.setTextColor(ON_GOLD);
                    chip.setBackground(goldGradient(24));
                } else {
                    chip.setTextColor(TEXT);
                    chip.setBackground(rounded(CARD, BORDER, 1, 24));
                }
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(44));
                clp.setMarginEnd(dp(8));
                chip.setLayoutParams(clp);
                chip.setPadding(dp(18), 0, dp(18), 0);
                chip.setOnClickListener(v -> { filter = idx; refresh[0].run(); });
                chips.addView(chip);
            }
            boolean hideDone = prefs.getBoolean("hide_done", false);
            Button hideChip = new Button(this);
            hideChip.setText((hideDone ? "\u2713 " : "") + "إخفاء المخلص");
            hideChip.setTextSize(14); hideChip.setAllCaps(false);
            hideChip.setTypeface(Typeface.DEFAULT_BOLD);
            if (hideDone) { hideChip.setTextColor(ON_GOLD); hideChip.setBackground(goldGradient(24)); }
            else { hideChip.setTextColor(TEXT); hideChip.setBackground(rounded(CARD, BORDER, 1, 24)); }
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(44));
            hideChip.setLayoutParams(hlp);
            hideChip.setPadding(dp(14), 0, dp(14), 0);
            hideChip.setOnClickListener(v -> {
                prefs.edit().putBoolean("hide_done", !hideDone).apply();
                refresh[0].run();
            });
            chips.addView(hideChip);

            list.removeAllViews();
            java.util.List<Video> orderedV = new ArrayList<>(p.videos);
            if (vidSort == 1) Collections.sort(orderedV, (a, b) -> Integer.compare(
                    a.durationSecs <= 0 ? Integer.MAX_VALUE : a.durationSecs,
                    b.durationSecs <= 0 ? Integer.MAX_VALUE : b.durationSecs));
            if (vidSort == 2) Collections.sort(orderedV, (a, b) -> Integer.compare(b.durationSecs, a.durationSecs));
            if (vidSort == 3) Collections.sort(orderedV, (a, b) -> {
                if (a.added != b.added) return a.added ? -1 : 1;
                return Integer.compare(b.position, a.position);
            });
            for (final Video v : orderedV) {
                boolean done = isDone(p, v);
                if (hideDone && done) continue;
                if (filter == 1 && done) continue;
                if (filter == 2 && !done) continue;
                boolean isNext = next != null && v.position == next.position;
                list.addView(videoRow(p, v, done, isNext, refresh[0]));
            }
            if (list.getChildCount() == 0) {
                TextView empty = tv(filter == 2 ? "لسه ما خلصتش حاجة هنا" : "برافو، خلصت كل اللي هنا",
                        16, MUTED, false);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, dp(24), 0, dp(24));
                list.addView(empty);
            }
        };
        refresh[0].run();

        TextView verPl = tv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        verPl.setGravity(Gravity.CENTER);
        verPl.setPadding(0, dp(6), 0, dp(6));
        body.addView(verPl);
        playlistScroll = scroll(col);
        setScreen(withBottomNav(playlistScroll, 0));
        if (scrollYPlaylist > 0) playlistScroll.post(() -> playlistScroll.scrollTo(0, scrollYPlaylist));
    }

    View videoRow(final Playlist p, final Video v, boolean done, boolean isNext,
                  final Runnable refresh) {
        // v7.8 mockup row: number, thumb, title/meta, check + copy.
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(isNext ? CARD_NEXT : CARD, isNext ? GOLD : BORDER,
                isNext ? 2 : 1, 18));
        row.setPadding(dp(10), dp(10), dp(10), dp(10));
        row.setElevation(dp(isNext ? 7 : 3));
        row.setForeground(ripple());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        row.setLayoutParams(lp);

        TextView num = tv(String.valueOf(v.position), 17, isNext ? GOLD : MUTED, true);
        num.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams numLp = new LinearLayout.LayoutParams(dp(30),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        numLp.setMarginEnd(dp(8));
        row.addView(num, numLp);

        FrameLayout thumbBox = new FrameLayout(this);
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(dp(116), dp(70));
        tbLp.setMarginEnd(dp(12));
        thumbBox.setLayoutParams(tbLp);
        clipRounded(thumbBox, 12);
        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbBox.addView(thumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        loadThumb(thumb, v.ytId);
        if (isNext) {
            FrameLayout playBadge = new FrameLayout(this);
            playBadge.setBackground(goldGradient(999));
            playBadge.setElevation(dp(5));
            IconView pbIcon = new IconView("play", ON_GOLD);
            FrameLayout.LayoutParams pbIconLp = new FrameLayout.LayoutParams(dp(18), dp(18));
            pbIconLp.gravity = Gravity.CENTER;
            playBadge.addView(pbIcon, pbIconLp);
            FrameLayout.LayoutParams pbLp = new FrameLayout.LayoutParams(dp(34), dp(34));
            pbLp.gravity = Gravity.CENTER;
            thumbBox.addView(playBadge, pbLp);
        }
        TextView badge = new TextView(this);
        badge.setText(fmtDur(v.durationSecs));
        badge.setTextSize(11);
        badge.setTextColor(Color.WHITE);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setIncludeFontPadding(false);
        badge.setBackground(rounded(Color.argb(200, 15, 8, 3), Color.TRANSPARENT, 0, 7));
        badge.setPadding(dp(6), dp(2), dp(6), dp(2));
        FrameLayout.LayoutParams bdLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bdLp.gravity = Gravity.BOTTOM | Gravity.START;
        bdLp.setMargins(dp(5), 0, 0, dp(5));
        thumbBox.addView(badge, bdLp);
        row.addView(thumbBox);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if (isNext) {
            TextView nxt = metaPill("التالي عليك", true);
            LinearLayout.LayoutParams nxtLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            nxtLp.bottomMargin = dp(5);
            nxt.setLayoutParams(nxtLp);
            texts.addView(nxt);
        }
        TextView t = tv(v.title, 16, done ? MUTED : TEXT, isNext);
        t.setMaxLines(2);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setLineSpacing(0, 1.12f);
        if (done) t.setPaintFlags(t.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        texts.addView(t);
        StringBuilder metaSb = new StringBuilder();
        metaSb.append(fmtDur(v.durationSecs));
        if (!noteOf(v).isEmpty()) metaSb.append(" · فيه ملاحظة");
        if (audioFile(v).exists()) metaSb.append(" · صوت محمل");
        if (bookmarksOf(v).length() > 0) metaSb.append(" · فيه علامات");
        if (isWatchLater(v)) metaSb.append(" · أكمل لاحقًا");
        TextView meta = tv(metaSb.toString(), 12.5f, MUTED, false);
        meta.setPadding(0, dp(3), 0, dp(7));
        texts.addView(meta);
        int posSec = prefs.getInt("pos_" + v.ytId, 0) / 1000;
        int pct = done ? 100 : (v.durationSecs > 0
                ? Math.min(100, posSec * 100 / v.durationSecs) : 0);
        texts.addView(goldBar(100, pct), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5)));
        LinearLayout pctRow = new LinearLayout(this);
        pctRow.setOrientation(LinearLayout.HORIZONTAL);
        pctRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        pctRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView pctTv = tv(done ? "مكتمل" : (pct > 0 ? "تمت مشاهدة " + pct + "%" : "لسه ما بدأتش"),
                12, done || pct > 0 ? GOLD : MUTED, done || pct > 0);
        pctTv.setPadding(0, dp(4), 0, 0);
        pctRow.addView(pctTv, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (isNext) {
            TextView wave = tv("\u2581\u2583\u2585\u2587\u2585\u2583\u2581",
                    13, GOLD, true);
            wave.setPadding(0, dp(4), 0, 0);
            pctRow.addView(wave);
        }
        texts.addView(pctRow);
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout checkCol = new LinearLayout(this);
        checkCol.setOrientation(LinearLayout.VERTICAL);
        checkCol.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        checkCol.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams ccLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ccLp.setMarginStart(dp(8));
        checkCol.setLayoutParams(ccLp);
        FrameLayout check = new FrameLayout(this);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(done ? GOLD : Color.TRANSPARENT);
        circle.setStroke(dp(2), done ? GOLD : MUTED);
        check.setBackground(circle);
        check.setElevation(dp(done ? 4 : 0));
        check.setClickable(true); check.setForeground(ripple());
        check.setContentDescription(done ? "خلصته، دوس للإلغاء" : "علّم إنه خلص");
        if (done) {
            IconView ck = new IconView("check", ON_GOLD);
            FrameLayout.LayoutParams ckLp = new FrameLayout.LayoutParams(dp(20), dp(20));
            ckLp.gravity = Gravity.CENTER;
            check.addView(ck, ckLp);
        }
        check.setOnClickListener(view -> {
            checkHaptic(view);
            setDone(p, v, !isDone(p, v));
            refresh.run();
        });
        checkCol.addView(check, new LinearLayout.LayoutParams(dp(34), dp(34)));
        FrameLayout copy = iconBadge("copy", 34, 17, GOLD, CARD_NEXT, 11);
        copy.setForeground(ripple());
        copy.setClickable(true);
        copy.setContentDescription("انسخ لينك الفيديو");
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        cpLp.topMargin = dp(8);
        copy.setLayoutParams(cpLp);
        copy.setOnClickListener(view ->
                copyText("https://www.youtube.com/watch?v=" + v.ytId));
        checkCol.addView(copy);
        row.addView(checkCol);

        row.setOnClickListener(view -> {
            if (playlistScroll != null) scrollYPlaylist = playlistScroll.getScrollY();
            showPlayer(p, v);
        });
        if (v.added) row.setOnLongClickListener(view -> {
            deleteAddedVideo(p, v); return true;
        });
        return row;
    }

    Button goldButton(String text) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(16); b.setTextColor(ON_GOLD);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(rounded(GOLD, GOLD, 0, 14));
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.bottomMargin = dp(10);
        b.setLayoutParams(lp);
        return b;
    }
    Button darkButton(String text) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(16); b.setTextColor(GOLD);
        b.setBackground(rounded(CARD, GOLD, 1, 14));
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.bottomMargin = dp(10);
        b.setLayoutParams(lp);
        return b;
    }
    Button iconButton(String text) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(18); b.setTextColor(GOLD);
        b.setBackground(rounded(CARD, BORDER, 1, 14));
        b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        return b;
    }


    // ---------- player UI helpers (v2.2 professional redesign) ----------
    // v5.2: cinematic top/bottom scrim for the player overlay.
    android.graphics.drawable.Drawable cinematicScrim() {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(165, 10, 5, 2), Color.argb(28, 0, 0, 0),
                        Color.argb(28, 0, 0, 0), Color.argb(190, 10, 5, 2)});
        g.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        return g;
    }
    android.graphics.drawable.Drawable goldGradient(int radiusDp) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#F2D27C"), GOLD,
                        Color.parseColor("#B8862B")});
        g.setCornerRadius(dp(radiusDp));
        return g;
    }
    Button chipButton(String text) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(13.5f); b.setTextColor(TEXT);
        b.setAllCaps(false);
        b.setPadding(dp(14), 0, dp(14), 0);
        b.setBackground(rounded(CHIP_BG, BORDER, 1, 999));
        b.setStateListAnimator(null);
        b.setElevation(dp(2));
        return b;
    }
    void styleChip(Button b, boolean on) {
        if (b == null) return;
        if (on) {
            b.setBackground(goldGradient(999));
            b.setTextColor(ON_GOLD);
            b.setTypeface(Typeface.DEFAULT_BOLD);
        } else {
            b.setBackground(rounded(CARD, BORDER, 1, 999));
            b.setTextColor(TEXT);
            b.setTypeface(Typeface.DEFAULT);
        }
    }
    void refreshToggleChips() {
        if (loopBtn != null) {
            loopBtn.setText(loopOn ? "\u2713 تكرار" : "تكرار");
            styleToolTile(loopBtn, loopOn);
        }
        if (noMusicBtn != null) {
            noMusicBtn.setText(noMusicOn ? "\u2713 بدون موسيقى" : "بدون موسيقى");
            styleToolTile(noMusicBtn, noMusicOn);
        }
        if (bgPlayBtn != null) {
            bgPlayBtn.setText(bgPlayOn ? "\u2713 تشغيل في الخلفية" : "تشغيل في الخلفية");
            styleToolTile(bgPlayBtn, bgPlayOn);
        }
        if (autoPipBtn != null) {
            autoPipBtn.setText(autoPipOn()
                    ? "\u2713 صورة داخل صورة" : "صورة داخل صورة");
            styleToolTile(autoPipBtn, autoPipOn());
        }
        if (audioOnlyBtn != null) {
            audioOnlyBtn.setText(audioOnlyOn ? "\u2713 صوت فقط" : "صوت فقط");
            styleToolTile(audioOnlyBtn, audioOnlyOn);
        }
        if (surroundBtn != null) {
            surroundBtn.setText(surroundOn ? "\u2713 محيطي" : "محيطي");
            styleToolTile(surroundBtn, surroundOn);
        }
        if (focusBtn != null) {
            focusBtn.setText(focusOn ? "\u2713 تركيز" : "تركيز");
            styleToolTile(focusBtn, focusOn);
        }
        if (drivingBtn != null) {
            drivingBtn.setText(drivingOn ? "\u2713 قيادة" : "قيادة");
            styleToolTile(drivingBtn, drivingOn);
        }
        if (audioSummaryBtn != null) {
            audioSummaryBtn.setText(ttsSpeaking
                    ? "\u23F9  وقف الملخص الصوتي" : "\uD83D\uDD0A  اسمع الملخص صوتيًا");
            styleChip(audioSummaryBtn, ttsSpeaking);
        }
    }
    Button overlayIcon(String glyph, float sizeSp) {
        Button b = new Button(this);
        b.setText(glyph); b.setTextSize(sizeSp); b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(rounded(Color.argb(105, 20, 11, 6),
                Color.argb(150, 227, 185, 78), 1, 999));
        b.setElevation(dp(3));
        b.setStateListAnimator(null);
        return b;
    }
    // v9.2 mockup on-video tool: gold icon above, small label
    // below, no pill/crowd. Used for quality/speed/brightness/
    // captions/share/volume/settings on the video only.
    LinearLayout overlayTool(String icon, String label, String desc,
            View.OnClickListener l) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(2), dp(2), dp(2), dp(2));
        box.setClickable(true); box.setForeground(ripple());
        box.setContentDescription(desc);
        box.setOnClickListener(l);
        IconView iv = new IconView(icon, GOLD);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
        box.addView(iv);
        TextView lb = tv(label, 10, Color.WHITE, false);
        lb.setGravity(Gravity.CENTER);
        lb.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        box.addView(lb);
        return box;
    }
    // v9.2 mockup tool tile: gold-ring circle icon above, label below,
    // the real Button fills the tile so every handler/state stays.
    FrameLayout toolTile(Button b, String icon) {
        FrameLayout tile = new FrameLayout(this);
        IconView iv = new IconView(icon, GOLD);
        iv.setBackground(rounded(CHIP_BG, GOLD, 1, 999));
        iv.setElevation(dp(2));
        tile.setTag(iv);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(46), dp(46));
        ivLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        ivLp.topMargin = dp(2);
        tile.addView(iv, ivLp);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setTextColor(TEXT); b.setTextSize(11);
        b.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        b.setPadding(dp(1), dp(50), dp(1), dp(2));
        b.setMaxLines(2); b.setEllipsize(TextUtils.TruncateAt.END);
        b.setIncludeFontPadding(false);
        b.setStateListAnimator(null); b.setElevation(0);
        tile.addView(b, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return tile;
    }
    FrameLayout toolWideTile(Button b, String icon) {
        FrameLayout tile = new FrameLayout(this);
        tile.setBackground(rounded(CHIP_BG, BORDER, 1, 14));
        tile.setElevation(dp(2));
        IconView iv = new IconView(icon, GOLD);
        tile.setTag(iv);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(dp(25), dp(25));
        ivLp.gravity = Gravity.CENTER_VERTICAL | Gravity.RIGHT;
        ivLp.rightMargin = dp(18);
        tile.addView(iv, ivLp);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setTextColor(TEXT); b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(8), 0, dp(52), 0);
        b.setMaxLines(1); b.setEllipsize(TextUtils.TruncateAt.END);
        b.setIncludeFontPadding(false);
        b.setStateListAnimator(null); b.setElevation(0);
        tile.addView(b, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return tile;
    }
    LinearLayout.LayoutParams tileLp(boolean first, int heightDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(heightDp), 1f);
        if (!first) lp.setMarginStart(dp(8));
        lp.bottomMargin = dp(8);
        return lp;
    }
    void styleToolTile(Button b, boolean on) {
        if (b == null) return;
        if (!(b.getParent() instanceof FrameLayout)) { styleChip(b, on); return; }
        FrameLayout tile = (FrameLayout) b.getParent();
        b.setTextColor(on ? GOLD : TEXT);
        b.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        Object tag = tile.getTag();
        if (tag instanceof IconView) {
            ((IconView) tag).setBackground(on ? goldGradient(999)
                    : rounded(CHIP_BG, GOLD, 1, 999));
            ((IconView) tag).color = on ? ON_GOLD : GOLD;
            ((IconView) tag).invalidate();
        }
    }
    String speedNum() {
        float sp = playbackSpeed;
        return sp == (int) sp ? String.valueOf((int) sp)
                : String.valueOf(sp).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
    void syncOverlayQualitySpeed() {
        if (overlayQualityBtn != null)
            overlayQualityBtn.setText("الجودة\n" + (currentQuality > 0
                    ? currentQuality + "p" : "تلقائي"));
        if (overlaySpeedBtn != null)
            overlaySpeedBtn.setText(speedNum() + "x");
    }

    // v9.3 side-controls (style 3): translucent brown pill rail
    // with a thin gold stroke, like the mockup side columns.
    LinearLayout sidePill() {
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.VERTICAL);
        pill.setGravity(Gravity.CENTER_HORIZONTAL);
        pill.setBackground(rounded(Color.argb(125, 20, 11, 6),
                Color.argb(150, 227, 185, 78), 1, 999));
        pill.setElevation(dp(4));
        pill.setPadding(dp(2), dp(7), dp(2), dp(7));
        return pill;
    }
    // One item in the side column: gold icon above, tiny label
    // below, whole item is the touch target.
    LinearLayout sideItem(String icon, String label, String desc,
            View.OnClickListener l) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setClickable(true); box.setForeground(ripple());
        box.setContentDescription(desc);
        box.setOnClickListener(l);
        IconView iv = new IconView(icon, GOLD);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(17), dp(17)));
        box.addView(iv);
        TextView lb = tv(label, 8.5f, Color.WHITE, false);
        lb.setGravity(Gravity.CENTER);
        lb.setIncludeFontPadding(false);
        lb.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        box.addView(lb);
        return box;
    }
    // Vertical side slider rail (volume left / brightness right,
    // style 3): icon + label on top, gold fill + knob on a thin
    // track. Dragging anywhere on the rail sets the value.
    LinearLayout sideSlider(String icon, String label, String desc,
            boolean isVolume) {
        LinearLayout pill = sidePill();
        pill.setContentDescription(desc);
        IconView iv = new IconView(icon, GOLD);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(17), dp(17)));
        pill.addView(iv);
        TextView lb = tv(label, 8.5f, Color.WHITE, false);
        lb.setGravity(Gravity.CENTER);
        lb.setIncludeFontPadding(false);
        lb.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        pill.addView(lb);
        FrameLayout track = new FrameLayout(this);
        track.setBackground(rounded(Color.argb(80, 255, 255, 255),
                Color.argb(80, 255, 255, 255), 0, 999));
        LinearLayout.LayoutParams trackLp = new LinearLayout.LayoutParams(
                dp(5), 0, 1f);
        trackLp.topMargin = dp(6); trackLp.bottomMargin = dp(4);
        track.setLayoutParams(trackLp);
        View fill = new View(this);
        fill.setBackground(goldGradient(999));
        FrameLayout.LayoutParams fillLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        fillLp.gravity = Gravity.BOTTOM;
        track.addView(fill, fillLp);
        View knob = new View(this);
        knob.setBackground(rounded(GOLD, Color.WHITE, 2, 999));
        knob.setElevation(dp(3));
        FrameLayout.LayoutParams knobLp = new FrameLayout.LayoutParams(
                dp(14), dp(14));
        knobLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        track.addView(knob, knobLp);
        pill.addView(track);
        if (isVolume) {
            sideVolTrack = track; sideVolFill = fill; sideVolKnob = knob;
        } else {
            sideBrightTrack = track; sideBrightFill = fill;
            sideBrightKnob = knob;
        }
        pill.setOnTouchListener((view, event) -> {
            if (controlsLocked) return true;
            int act = event.getAction();
            if (act == MotionEvent.ACTION_DOWN
                    || act == MotionEvent.ACTION_MOVE) {
                int h = Math.max(view.getHeight(), 1);
                float frac = 1f - (event.getY() - dp(34))
                        / Math.max(1f, h - dp(42));
                frac = Math.max(0f, Math.min(1f, frac));
                if (isVolume) applySideVolume(frac);
                else applySideBrightness(frac);
                return true;
            }
            if (act == MotionEvent.ACTION_UP
                    || act == MotionEvent.ACTION_CANCEL) {
                mainHandler.postDelayed(() -> {
                    if (seekIndicator != null && !controlsLocked)
                        seekIndicator.setVisibility(View.GONE);
                }, 600);
                showControls(true);
                return true;
            }
            return true;
        });
        return pill;
    }
    void applySideVolume(float frac) {
        try {
            android.media.AudioManager am = (android.media.AudioManager)
                    getSystemService(Context.AUDIO_SERVICE);
            int max = am.getStreamMaxVolume(
                    android.media.AudioManager.STREAM_MUSIC);
            am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                    Math.round(frac * max), 0);
        } catch (Exception ignored) {}
        if (seekIndicator != null) {
            seekIndicator.setText("🔊 الصوت " + Math.round(frac * 100) + "%");
            seekIndicator.setVisibility(View.VISIBLE);
        }
        syncSideSliders();
    }
    void applySideBrightness(float frac) {
        float val = Math.max(0.15f, Math.min(1f, frac));
        brightLevel = val;
        prefs.edit().putFloat("video_brightness", val).apply();
        if (nightDim != null) {
            nightDim.setAlpha(nightOn ? 0.75f : (1f - val) * 0.8f);
            nightDim.setVisibility(nightOn || val < 0.98f
                    ? View.VISIBLE : View.GONE);
        }
        if (seekIndicator != null) {
            seekIndicator.setText("☀ السطوع " + Math.round(val * 100) + "%");
            seekIndicator.setVisibility(View.VISIBLE);
        }
        syncSideSliders();
    }
    // Keep both rails honest: fill + knob follow the real
    // volume / saved brightness, whoever changed them.
    void syncSideSliders() {
        float volFrac = 0.5f;
        try {
            android.media.AudioManager am = (android.media.AudioManager)
                    getSystemService(Context.AUDIO_SERVICE);
            int max = am.getStreamMaxVolume(
                    android.media.AudioManager.STREAM_MUSIC);
            if (max > 0) volFrac = am.getStreamVolume(
                    android.media.AudioManager.STREAM_MUSIC) / (float) max;
        } catch (Exception ignored) {}
        float brightFrac = Math.max(0.15f, Math.min(1f,
                prefs.getFloat("video_brightness", brightLevel)));
        syncOneRail(sideVolTrack, sideVolFill, sideVolKnob, volFrac);
        syncOneRail(sideBrightTrack, sideBrightFill, sideBrightKnob,
                brightFrac);
    }
    void syncOneRail(View track, View fill, View knob, float frac) {
        if (track == null || fill == null || knob == null) return;
        int h = track.getHeight();
        if (h <= 0) { track.post(this::syncSideSliders); return; }
        int fillH = Math.max(dp(6), Math.round(h * frac));
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, fillH);
        flp.gravity = Gravity.BOTTOM;
        fill.setLayoutParams(flp);
        FrameLayout.LayoutParams klp = new FrameLayout.LayoutParams(
                dp(14), dp(14));
        klp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        klp.bottomMargin = Math.max(0, fillH - dp(7));
        knob.setLayoutParams(klp);
    }
    // v9.3 screen lock (style 3 column): everything on the video
    // hides and taps/gestures are ignored; only the unlock chip
    // stays, so Saad can never get stuck locked.
    void toggleControlsLock() {
        controlsLocked = !controlsLocked;
        for (View v : lockHideViews)
            v.setVisibility(controlsLocked ? View.GONE : View.VISIBLE);
        if (unlockChip != null)
            unlockChip.setVisibility(controlsLocked
                    ? View.VISIBLE : View.GONE);
        if (controlsLocked) {
            if (hideControlsRunnable != null)
                mainHandler.removeCallbacks(hideControlsRunnable);
            if (controlsOverlay != null) {
                controlsOverlay.setVisibility(View.VISIBLE);
                controlsOverlay.setAlpha(1f);
            }
            if (seekIndicator != null)
                seekIndicator.setVisibility(View.GONE);
            Toast.makeText(this,
                    "اتقفلت الشاشة، دوس «افتح القفل» عشان ترجع التحكم",
                    Toast.LENGTH_SHORT).show();
        } else {
            showControls(true);
            Toast.makeText(this, "اتفتح القفل", Toast.LENGTH_SHORT).show();
        }
    }
    void cycleBrightness() {
        float cur = prefs.getFloat("video_brightness", 0.85f);
        float nxt = cur > 0.9f ? 0.7f : (cur > 0.55f ? 0.4f : 1f);
        brightLevel = nxt;
        prefs.edit().putFloat("video_brightness", nxt).apply();
        if (nightDim != null) {
            nightDim.setAlpha(nightOn ? 0.75f : (1f - nxt) * 0.8f);
            nightDim.setVisibility(nightOn || nxt < 0.98f
                    ? View.VISIBLE : View.GONE);
        }
        Toast.makeText(this, "إضاءة الفيديو " + Math.round(nxt * 100) + "%",
                Toast.LENGTH_SHORT).show();
        syncSideSliders();
    }
    void toggleMute() {
        try {
            android.media.AudioManager am = (android.media.AudioManager)
                    getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                        android.media.AudioManager.ADJUST_TOGGLE_MUTE, 0);
                Toast.makeText(this, am.isStreamMute(
                        android.media.AudioManager.STREAM_MUSIC)
                        ? "الصوت اتكتم" : "الصوت رجع", Toast.LENGTH_SHORT).show();
                syncSideSliders();
            }
        } catch (Exception ignored) {}
    }
    void showControls(boolean autoHide) {
        if (controlsOverlay == null) return;
        controlsVisible = true;
        controlsOverlay.setVisibility(View.VISIBLE);
        controlsOverlay.animate().cancel();
        controlsOverlay.animate().alpha(1f).setDuration(180).start();
        if (hideControlsRunnable != null) {
            mainHandler.removeCallbacks(hideControlsRunnable);
        }
        if (autoHide) {
            hideControlsRunnable = () -> {
                if (videoView != null && videoView.isPlaying()) hideControls();
            };
            mainHandler.postDelayed(hideControlsRunnable, 3000);
        }
    }
    void hideControls() {
        if (controlsOverlay == null) return;
        // v9.3: while locked the unlock chip must stay reachable.
        if (controlsLocked && !focusOn) return;
        controlsVisible = false;
        controlsOverlay.animate().cancel();
        controlsOverlay.animate().alpha(0f).setDuration(220)
                .withEndAction(() -> {
                    if (!controlsVisible && controlsOverlay != null) {
                        controlsOverlay.setVisibility(View.GONE);
                    }
                }).start();
    }
    void toggleControlsOverlay() {
        if (controlsVisible) hideControls(); else showControls(true);
    }

    // ---------- player (native, You Do style) ----------

    // ---------- v5.6: sleep timer / offline audio / bookmarks / share ----------
    String sleepLabel(){
        if(sleepEndAt>System.currentTimeMillis()){
            long m=Math.max(1,(sleepEndAt-System.currentTimeMillis()+59999)/60000);
            return "✓ مؤقت النوم: "+m+" د";
        }
        return "مؤقت النوم";
    }
    void showSleepPicker(){ showSleepTimerPage(); }
    File audioFile(Video v){
        File dir=new File(getFilesDir(),"audio"); dir.mkdirs();
        return new File(dir,v.ytId+".m4a");
    }
    String downloadLabel(Video v){
        return audioFile(v).exists()?"الصوت متنزّل":"تنزيل الصوت";
    }
    void onDownloadTap(final Playlist p, final Video v){
        final File f=audioFile(v);
        if(f.exists()){
            new AlertDialog.Builder(this).setTitle("الصوت متنزّل على موبايلك")
                .setMessage("حجمه "+Math.max(1,f.length()/1024/1024)+" ميجا تقريبًا")
                .setPositiveButton("شغّله من غير نت",(d,w)->playOffline(p,v))
                .setNegativeButton("احذف التنزيل",(d,w)->{
                    f.delete();
                    if(downloadBtn!=null) downloadBtn.setText(downloadLabel(v));
                    Toast.makeText(this,"اتحذف الصوت المتنزّل",Toast.LENGTH_SHORT).show();
                }).setNeutralButton("إلغاء",null).show();
            return;
        }
        Toast.makeText(this,"بننزّل الصوت… سيبه يكمل",Toast.LENGTH_SHORT).show();
        if(downloadBar!=null){downloadBar.setProgress(0);downloadBar.setVisibility(View.VISIBLE);}
        netPool.execute(()->{
            boolean ok=false; String err="";
            try{
                String url=audioOnlyUrlLow!=null?audioOnlyUrlLow:audioOnlyUrl;
                if(url==null){ extractStreamCandidates(v.ytId);
                    url=audioOnlyUrlLow!=null?audioOnlyUrlLow:audioOnlyUrl; }
                if(url==null) throw new Exception("no audio");
                HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
                c.setRequestProperty("User-Agent",CHROME_UA);
                c.setConnectTimeout(15000); c.setReadTimeout(30000);
                long total=c.getContentLengthLong();
                File tmp=new File(f.getParentFile(),v.ytId+".part");
                InputStream in=c.getInputStream();
                FileOutputStream out=new FileOutputStream(tmp);
                byte[] buf=new byte[65536]; int n; long got=0;
                while((n=in.read(buf))>0){ out.write(buf,0,n); got+=n;
                    if(total>0){ final int pct=(int)(got*100/total);
                        mainHandler.post(()->{ if(downloadBar!=null) downloadBar.setProgress(pct); }); } }
                out.close(); in.close(); c.disconnect();
                ok=tmp.renameTo(f);
                if(!ok) tmp.delete();
            }catch(Exception e){ err=String.valueOf(e.getMessage()); }
            final boolean fok=ok;
            mainHandler.post(()->{
                if(downloadBar!=null) downloadBar.setVisibility(View.GONE);
                if(downloadBtn!=null&&currentVideo==v) downloadBtn.setText(downloadLabel(v));
                Toast.makeText(this,fok?"اتنزّل الصوت، تقدر تسمعه من غير نت":"التنزيل ما كملش، جرّب تاني",
                        Toast.LENGTH_LONG).show();
            });
        });
    }
    void playOffline(final Playlist p, final Video v){
        try{
            saveCurrentPosition();
            stopVocalPlayer(); noMusicOn=false;
            audioOnlyOn=false;
            int pos=prefs.getInt("pos_"+v.ytId,0);
            resumePosMs=pos>5000?pos:0; resumeFromSaved=resumePosMs>0;
            pendingResumeMs=resumePosMs; pendingResumeVideoId=resumePosMs>0?v.ytId:"";
            videoView.setVideoPath(audioFile(v).getAbsolutePath());
            videoView.requestFocus();
            Toast.makeText(this,"بنشتغل من الصوت المتنزّل، من غير نت",Toast.LENGTH_SHORT).show();
        }catch(Exception e){
            Toast.makeText(this,"معرفناش نشغّل الصوت المتنزّل",Toast.LENGTH_LONG).show();
        }
    }

    // ---------- v7.5: offline video download + downloads screen ----------
    File videoFile(Video v) {
        File dir = new File(getFilesDir(), "videos"); dir.mkdirs();
        return new File(dir, v.ytId + ".mp4");
    }
    String videoDownloadLabel(Video v) {
        return videoFile(v).exists() ? "الفيديو متنزّل" : "تنزيل الفيديو";
    }
    String fmtSize(long bytes) {
        if (bytes >= 1024L * 1024 * 1024)
            return String.format(Locale.US, "%.1f جيجا", bytes / 1073741824.0);
        if (bytes >= 1024L * 1024)
            return Math.max(1, bytes / 1024 / 1024) + " ميجا";
        return Math.max(1, bytes / 1024) + " كيلو";
    }
    int downloadsCount() {
        int n = 0;
        File[] a = new File(getFilesDir(), "audio").listFiles();
        File[] vd = new File(getFilesDir(), "videos").listFiles();
        if (a != null) for (File f : a) if (f.getName().endsWith(".m4a")) n++;
        if (vd != null) for (File f : vd) if (f.getName().endsWith(".mp4")) n++;
        return n;
    }
    String downloadsSummary() {
        int n = downloadsCount();
        return n == 0 ? "لسه ما نزّلتش حاجة"
                : n + " تنزيل على موبايلك، يشتغلوا من غير نت";
    }
    void onVideoDownloadTap(final Playlist p, final Video v) {
        final File f = videoFile(v);
        if (f.exists()) {
            new AlertDialog.Builder(this).setTitle("الفيديو متنزّل على موبايلك")
                .setMessage("حجمه " + fmtSize(f.length())
                        + " تقريبًا، ويشتغل من غير نت خالص")
                .setPositiveButton("شغّله من غير نت", (d, w) -> {
                    pendingOfflinePath = f.getAbsolutePath();
                    showPlayer(p, v);
                })
                .setNegativeButton("احذف التنزيل", (d, w) -> {
                    f.delete();
                    if (videoDownloadBtn != null)
                        videoDownloadBtn.setText(videoDownloadLabel(v));
                    Toast.makeText(this, "اتحذف الفيديو المتنزّل",
                            Toast.LENGTH_SHORT).show();
                }).setNeutralButton("إلغاء", null).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle("نزّل الفيديو للمشاهدة أوفلاين؟")
            .setMessage("بصراحة: التنزيل بجودة خفيفة (360p تقريبًا حسب "
                    + "المتاح من يوتيوب) عشان الحجم يبقى صغير، "
                    + "وممكن ما ينفعش لبعض الفيديوهات. "
                    + "لو ما نفعش، تنزيل الصوت لسه موجود.")
            .setPositiveButton("نزّله", (d, w) -> startVideoDownload(p, v))
            .setNegativeButton("إلغاء", null).show();
    }
    void startVideoDownload(final Playlist p, final Video v) {
        final File f = videoFile(v);
        Toast.makeText(this, "بننزّل الفيديو… سيبه يكمل، "
                + "تقدر تتابع النسبة تحت", Toast.LENGTH_SHORT).show();
        if (downloadBar != null) {
            downloadBar.setProgress(0);
            downloadBar.setVisibility(View.VISIBLE);
        }
        netPool.execute(() -> {
            boolean ok = false; String why = "";
            try {
                String url = progressiveUrl;
                if (url == null) {
                    extractStreamCandidates(v.ytId);
                    url = progressiveUrl;
                }
                if (url == null) throw new Exception("no progressive");
                HttpURLConnection c = (HttpURLConnection)
                        new URL(url).openConnection();
                c.setRequestProperty("User-Agent", CHROME_UA);
                c.setConnectTimeout(15000); c.setReadTimeout(60000);
                long total = c.getContentLengthLong();
                File tmp = new File(f.getParentFile(), v.ytId + ".part");
                InputStream in = c.getInputStream();
                FileOutputStream out = new FileOutputStream(tmp);
                byte[] buf = new byte[65536]; int n; long got = 0;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n); got += n;
                    if (total > 0) {
                        final int pct = (int) (got * 100 / total);
                        mainHandler.post(() -> {
                            if (downloadBar != null)
                                downloadBar.setProgress(pct);
                        });
                    }
                }
                out.close(); in.close(); c.disconnect();
                ok = got > 100000 && tmp.renameTo(f);
                if (!ok) tmp.delete();
            } catch (Exception e) {
                why = String.valueOf(e.getMessage());
            }
            final boolean fok = ok;
            final String fwhy = why;
            mainHandler.post(() -> {
                if (downloadBar != null)
                    downloadBar.setVisibility(View.GONE);
                if (videoDownloadBtn != null && currentVideo == v)
                    videoDownloadBtn.setText(videoDownloadLabel(v));
                Toast.makeText(this, fok
                        ? "اتنزّل الفيديو، هتلاقيه في تنزيلاتي ويشتغل من غير نت"
                        : ("no progressive".equals(fwhy)
                            ? "الفيديو ده ما ينفعش يتنزّل كفيديو، جرّب تنزيل الصوت"
                            : "تنزيل الفيديو ما كملش، جرّب تاني على نت أقوى"),
                        Toast.LENGTH_LONG).show();
            });
        });
    }
    void showDownloads() {
        screen = 0; currentPlaylist = null; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(20), dp(18), dp(28));
        // collect downloads first (for storage card + sorting)
        java.util.List<Object[]> items = new ArrayList<>();
        long dlBytes = 0;
        for (Playlist pl : playlists) for (Video v : pl.videos) {
            File vf = videoFile(v);
            File af = audioFile(v);
            if (!vf.exists() && !af.exists()) continue;
            boolean isVideo = vf.exists();
            long size = isVideo ? vf.length() : af.length();
            long mtime = isVideo ? vf.lastModified() : af.lastModified();
            dlBytes += (vf.exists() ? vf.length() : 0)
                    + (af.exists() ? af.length() : 0);
            if (downloadsFilter == 1 && !isVideo) continue;
            if (downloadsFilter == 2 && isVideo) continue;
            items.add(new Object[]{pl, v, isVideo, size, mtime});
        }
        int dlSort = prefs.getInt("dl_sort", 0);
        if (dlSort == 1) Collections.sort(items, (a, b) ->
                Long.compare((Long) b[3], (Long) a[3]));
        else if (dlSort == 2) Collections.sort(items, (a, b) ->
                ((Video) a[1]).title.compareTo(((Video) b[1]).title));
        else Collections.sort(items, (a, b) ->
                Long.compare((Long) b[4], (Long) a[4]));
        // v8.2 mockup header: back circle, title+subtitle, dots
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout backBtn = iconBadge("arrow", 48, 23, GOLD, CARD, 999);
        ((IconView) backBtn.getChildAt(0)).setRotation(180f);
        backBtn.setForeground(ripple()); backBtn.setClickable(true);
        backBtn.setContentDescription("رجوع");
        backBtn.setOnClickListener(v -> showHome());
        head.addView(backBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout headTexts = new LinearLayout(this);
        headTexts.setOrientation(LinearLayout.VERTICAL);
        headTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        headTexts.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView headTitle = tv("التنزيلات", 27, TEXT, true);
        headTitle.setGravity(Gravity.CENTER);
        headTitle.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        headTitle.setIncludeFontPadding(false);
        headTexts.addView(headTitle);
        TextView headSub = tv("إدارة ملفاتك بسهولة", 13.5f, MUTED, false);
        headSub.setGravity(Gravity.CENTER);
        headSub.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        headSub.setIncludeFontPadding(false);
        headSub.setPadding(0, dp(3), 0, 0);
        headTexts.addView(headSub);
        head.addView(headTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final long dlBytesFinal = dlBytes;
        head.addView(mockDotsMenu(new String[]{"قوائمي", "أكمل لاحقًا",
                "احذف كل التنزيلات"}, idx -> {
            if (idx == 0) showPlaylists();
            else if (idx == 1) showWatchLater();
            else new AlertDialog.Builder(this)
                    .setTitle("تحذف كل التنزيلات؟")
                    .setMessage("هيتحذف " + downloadsCount()
                            + " تنزيل بحجم " + fmtSize(dlBytesFinal))
                    .setPositiveButton("احذف الكل", (d, w) -> {
                        for (Playlist pl2 : playlists)
                            for (Video v2 : pl2.videos) {
                                File vf2 = videoFile(v2);
                                File af2 = audioFile(v2);
                                if (vf2.exists()) vf2.delete();
                                if (af2.exists()) af2.delete();
                            }
                        Toast.makeText(this, "اتحذفت كل التنزيلات",
                                Toast.LENGTH_SHORT).show();
                        showDownloads();
                    }).setNegativeButton("إلغاء", null).show();
        }));
        LinearLayout.LayoutParams headLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        headLp.bottomMargin = dp(16); head.setLayoutParams(headLp);
        col.addView(head);
        final java.util.List<Object[]> tagged = new ArrayList<>();
        col.addView(mockSearchRow("ابحث في التنزيلات...", tagged, v -> {
            final String[] sorts = {"الأحدث الأول", "الأكبر حجمًا", "بالاسم"};
            int cur = prefs.getInt("dl_sort", 0);
            if (cur < 0 || cur >= sorts.length) cur = 0;
            new AlertDialog.Builder(this)
                    .setTitle("رتّب التنزيلات إزاي؟")
                    .setSingleChoiceItems(sorts, cur, (dlg, which) -> {
                        prefs.edit().putInt("dl_sort", which).apply();
                        dlg.dismiss(); showDownloads();
                    }).setNegativeButton("إلغاء", null).show();
        }));
        col.addView(mockChipsRow(new String[]{"الكل", "فيديو", "صوت"},
                downloadsFilter, idx -> {
                    downloadsFilter = idx; showDownloads();
                }));
        // storage card (real device storage)
        long totalSpace = 0, freeSpace = 0;
        try {
            android.os.StatFs sf = new android.os.StatFs(
                    getFilesDir().getAbsolutePath());
            totalSpace = sf.getTotalBytes();
            freeSpace = sf.getAvailableBytes();
        } catch (Exception ignored) {}
        int usedPct = totalSpace > 0
                ? (int) ((totalSpace - freeSpace) * 100 / totalSpace) : 0;
        LinearLayout storage = new LinearLayout(this);
        storage.setOrientation(LinearLayout.HORIZONTAL);
        storage.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        storage.setGravity(Gravity.CENTER_VERTICAL);
        storage.setBackground(gradientHero());
        storage.setElevation(dp(8));
        storage.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.bottomMargin = dp(18); storage.setLayoutParams(stLp);
        RingView ring = new RingView(usedPct);
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(dp(92), dp(92));
        ringLp.setMarginEnd(dp(16)); storage.addView(ring, ringLp);
        LinearLayout stTexts = new LinearLayout(this);
        stTexts.setOrientation(LinearLayout.VERTICAL);
        stTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        stTexts.addView(tv("مساحة التخزين", 19, TEXT, true));
        TextView stSub = tv("تنزيلاتك " + fmtSize(dlBytes) + " · "
                + downloadsCount() + " تنزيل يشتغل من غير نت",
                13.5f, MUTED, false);
        stSub.setPadding(0, dp(4), 0, dp(10));
        stTexts.addView(stSub);
        ProgressBar stBar = goldBar(100, usedPct);
        stTexts.addView(stBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(7)));
        LinearLayout stRow = new LinearLayout(this);
        stRow.setOrientation(LinearLayout.HORIZONTAL);
        stRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        stRow.setPadding(0, dp(9), 0, 0);
        stRow.addView(tv("متبقي " + fmtSize(freeSpace), 13, MUTED, false),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView manage = tv("إدارة المساحة ‹", 13.5f, GOLD, true);
        manage.setClickable(true); manage.setForeground(ripple());
        manage.setPadding(dp(8), dp(4), dp(8), dp(4));
        manage.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("إدارة المساحة")
                .setMessage("تنزيلاتك واخدة " + fmtSize(dlBytesFinal)
                        + " من موبايلك.\nالفيديو المتنزّل بجودة خفيفة، "
                        + "والصوت أخف بكتير.")
                .setPositiveButton("تمام", null).show());
        stRow.addView(manage);
        stTexts.addView(stRow);
        storage.addView(stTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(storage);
        if (!items.isEmpty()) {
            LinearLayout doneHead = ornamentDivider();
            col.addView(doneHead);
            TextView doneTv = tv("مكتمل", 14, GOLD, true);
            doneTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams dtLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            dtLp.bottomMargin = dp(12); doneTv.setLayoutParams(dtLp);
            col.addView(doneTv);
        }
        for (Object[] it : items) {
            final Playlist pl = (Playlist) it[0];
            final Video v = (Video) it[1];
            final boolean isVideo = (Boolean) it[2];
            long size = (Long) it[3];
            final File vf = videoFile(v);
            final File af = audioFile(v);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setBackground(rounded(CARD, BORDER, 1, 20));
            card.setElevation(dp(5));
            card.setPadding(dp(14), dp(14), dp(14), dp(14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(14); card.setLayoutParams(lp);
            LinearLayout topRow = new LinearLayout(this);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);
            FrameLayout tw = new FrameLayout(this);
            clipRounded(tw, 14);
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            loadThumb(thumb, v.ytId);
            tw.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            FrameLayout play = goldPlayCircle(40);
            FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(dp(40), dp(40));
            playLp.gravity = Gravity.CENTER; tw.addView(play, playLp);
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(116), dp(74));
            twLp.setMarginEnd(dp(14)); tw.setLayoutParams(twLp);
            topRow.addView(tw);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView t = tv(v.title, 16, TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(t);
            TextView meta = tv((isVideo ? "فيديو" : "صوت بس") + " · "
                    + fmtSize(size) + " · " + pl.title, 13, MUTED, false);
            meta.setMaxLines(1); meta.setEllipsize(TextUtils.TruncateAt.END);
            meta.setPadding(0, dp(5), 0, 0);
            texts.addView(meta);
            topRow.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            FrameLayout check = iconBadge("check", 42, 22, GOLD, CARD, 999);
            LinearLayout.LayoutParams chkLp = new LinearLayout.LayoutParams(dp(42), dp(42));
            chkLp.setMarginStart(dp(10)); check.setLayoutParams(chkLp);
            topRow.addView(check);
            card.addView(topRow);
            ProgressBar bar = goldBar(100, 100);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(7));
            barLp.topMargin = dp(14); barLp.bottomMargin = dp(10);
            card.addView(bar, barLp);
            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            btnRow.setGravity(Gravity.CENTER_VERTICAL);
            FrameLayout playBtn = goldPlayCircle(48);
            playBtn.setClickable(true); playBtn.setForeground(ripple());
            playBtn.setContentDescription("شغّل أوفلاين");
            playBtn.setOnClickListener(view -> {
                pendingOfflinePath = (vf.exists() ? vf : af).getAbsolutePath();
                showPlayer(pl, v);
            });
            LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(dp(48), dp(48));
            pbLp.setMarginEnd(dp(10)); playBtn.setLayoutParams(pbLp);
            btnRow.addView(playBtn);
            btnRow.addView(mockDotsMenu(new String[]{"شغّل أوفلاين",
                    "انسخ اللينك", "احذف التنزيل"}, idx -> {
                if (idx == 0) {
                    pendingOfflinePath = (vf.exists() ? vf : af).getAbsolutePath();
                    showPlayer(pl, v);
                } else if (idx == 1) {
                    copyText("https://www.youtube.com/watch?v=" + v.ytId);
                } else new AlertDialog.Builder(this)
                        .setTitle("تحذف التنزيل ده؟")
                        .setMessage(v.title)
                        .setPositiveButton("احذف", (d, w) -> {
                            if (vf.exists()) vf.delete();
                            if (af.exists()) af.delete();
                            Toast.makeText(this, "اتحذف التنزيل",
                                    Toast.LENGTH_SHORT).show();
                            showDownloads();
                        }).setNegativeButton("إلغاء", null).show();
            }));
            btnRow.addView(tv(fmtSize(size) + " · يشتغل من غير نت",
                    13, MUTED, false), new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            btnRow.addView(tv("100%", 15, GOLD, true));
            card.addView(btnRow);
            card.setClickable(true); card.setForeground(ripple());
            card.setOnClickListener(view -> {
                pendingOfflinePath = (vf.exists() ? vf : af).getAbsolutePath();
                showPlayer(pl, v);
            });
            tagged.add(new Object[]{card, v.title + " " + pl.title});
            col.addView(card);
        }
        if (items.isEmpty()) {
            LinearLayout empty = designedCard();
            empty.addView(cardHeader("download", "لسه مفيش تنزيلات",
                    "افتح أي فيديو ودوس «نزّل الفيديو» أو «نزّل الصوت» "
                    + "من أدوات المشاهدة"));
            col.addView(empty);
        }
        // bottom banner like the mockup
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setBackground(gradientHero());
        banner.setElevation(dp(8));
        banner.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams bnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        bnLp.topMargin = dp(4); bnLp.bottomMargin = dp(14);
        banner.setLayoutParams(bnLp);
        FrameLayout crown = iconBadge("crown", 52, 28, ON_GOLD, GOLD, 999);
        crown.setBackground(goldGradient(999));
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        crLp.setMarginEnd(dp(14)); crown.setLayoutParams(crLp);
        banner.addView(crown);
        LinearLayout bnTexts = new LinearLayout(this);
        bnTexts.setOrientation(LinearLayout.VERTICAL);
        bnTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bnTexts.addView(tv("شاهد من غير نت", 18, TEXT, true));
        TextView bnSub = tv("نزّل فيديوهاتك وخلّيها معاك في أي مكان",
                13, MUTED, false);
        bnSub.setPadding(0, dp(3), 0, 0);
        bnTexts.addView(bnSub);
        banner.addView(bnTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button bnBtn = chipButton("افتح قوائمك ‹");
        bnBtn.setBackground(goldGradient(999));
        bnBtn.setTextColor(ON_GOLD);
        bnBtn.setTypeface(Typeface.DEFAULT_BOLD);
        bnBtn.setOnClickListener(v -> showPlaylists());
        banner.addView(bnBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(46)));
        col.addView(banner);
        TextView ver = tv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(6), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 4));
    }
    JSONArray bookmarksOf(Video v){
        try{ return new JSONArray(prefs.getString("bm_"+v.ytId,"[]")); }
        catch(Exception e){ return new JSONArray(); }
    }
    void addBookmark(final Playlist p, final Video v){
        final int pos=currentPosMs();
        if(pos<1000){ Toast.makeText(this,"شغّل الفيديو الأول وبعدين حط العلامة",Toast.LENGTH_SHORT).show(); return; }
        final EditText input=new EditText(this);
        input.setHint("اسم العلامة (اختياري)…");
        input.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        new AlertDialog.Builder(this)
            .setTitle("علامة مرجعية عند "+fmtDur(pos/1000))
            .setView(input)
            .setPositiveButton("احفظها",(d,w)->{
                try{
                    JSONArray arr=bookmarksOf(v);
                    JSONObject o=new JSONObject();
                    o.put("pos",pos);
                    o.put("label",input.getText().toString().trim());
                    o.put("ts",System.currentTimeMillis());
                    arr.put(o);
                    // sort by pos
                    java.util.List<JSONObject> list=new ArrayList<>();
                    for(int i=0;i<arr.length();i++) list.add(arr.getJSONObject(i));
                    Collections.sort(list,(a,b)->a.optInt("pos")-b.optInt("pos"));
                    JSONArray sorted=new JSONArray();
                    for(JSONObject x:list) sorted.put(x);
                    prefs.edit().putString("bm_"+v.ytId,sorted.toString()).apply();
                    refreshBookmarks(p,v);
                    Toast.makeText(this,"اتحفظت العلامة عند "+fmtDur(pos/1000),Toast.LENGTH_SHORT).show();
                }catch(Exception ignored){}
            }).setNegativeButton("إلغاء",null).show();
    }
    void refreshBookmarks(final Playlist p, final Video v){
        if(bookmarkList==null) return;
        bookmarkList.removeAllViews();
        JSONArray arr=bookmarksOf(v);
        if(arr.length()==0){
            bookmarkList.addView(tv("لسه مفيش علامات. شغّل الفيديو ودوس «علامة مرجعية» عند الحتة المهمة.",14,MUTED,false));
            return;
        }
        for(int i=0;i<arr.length();i++){
            final int idx=i;
            JSONObject o=arr.optJSONObject(i); if(o==null) continue;
            final int pos=o.optInt("pos");
            String label=o.optString("label","");
            LinearLayout row=new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(rounded(CARD,BORDER,1,16));
            row.setPadding(dp(14),dp(8),dp(14),dp(8));
            TextView t=tv(fmtDur(pos/1000)+(label.isEmpty()?"":"  ·  "+label),15,TEXT,true);
            row.addView(t,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            Button del=iconButton("\u2715");
            del.setLayoutParams(new LinearLayout.LayoutParams(dp(40),dp(40)));
            del.setOnClickListener(view->{
                try{ JSONArray a=bookmarksOf(v); a.remove(idx);
                    prefs.edit().putString("bm_"+v.ytId,a.toString()).apply();
                }catch(Exception ignored){}
                refreshBookmarks(p,v);
            });
            row.addView(del);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin=dp(8); row.setLayoutParams(lp);
            row.setOnClickListener(view->{
                try{
                    userSeekedToStart=pos<5000;
                    pendingResumeMs=0; pendingResumeVideoId="";
                    if(audioOnlyOn&&audioMp!=null&&audioPrepared) audioMp.seekTo(pos);
                    else if(videoView!=null) videoView.seekTo(pos);
                    if(noMusicOn) startVocalPlayer(pos);
                    Toast.makeText(this,"رحنا لعلامتك عند "+fmtDur(pos/1000),Toast.LENGTH_SHORT).show();
                }catch(Exception ignored){}
            });
            bookmarkList.addView(row);
        }
    }
    void shareProgressImage(){
        try{
            int total=0,done=0;
            for(Playlist pl:playlists){total+=pl.videos.size();done+=doneCount(pl);}
            int pct=total==0?0:done*100/total;
            Bitmap bmp=Bitmap.createBitmap(1080,1350,Bitmap.Config.ARGB_8888);
            Canvas cv=new Canvas(bmp);
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.parseColor("#120905")); cv.drawRect(0,0,1080,1350,paint);
            paint.setColor(Color.parseColor("#3A2412"));
            cv.drawRoundRect(new RectF(60,60,1020,1290),48,48,paint);
            paint.setColor(Color.parseColor("#E3B94E"));
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(6);
            cv.drawRoundRect(new RectF(60,60,1020,1290),48,48,paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(84); paint.setColor(Color.parseColor("#E3B94E"));
            cv.drawText("مهام يوتيوب",540,220,paint);
            paint.setTextSize(200); paint.setColor(Color.parseColor("#F5E9D5"));
            cv.drawText(pct+"%",540,470,paint);
            paint.setTextSize(54);
            cv.drawText("خلصت "+done+" من "+total+" فيديو",540,580,paint);
            paint.setTextSize(50); paint.setColor(Color.parseColor("#E3B94E"));
            cv.drawText("سلسلة أيامي: "+displayStreak()+" يوم",540,680,paint);
            paint.setTextSize(46); cv.drawText(watchTimeText(),540,760,paint);
            int y=860; paint.setTextSize(44); paint.setColor(Color.parseColor("#F5E9D5"));
            for(Playlist pl:playlists){
                if(y>1220) break;
                int d=doneCount(pl),t=pl.videos.size();
                if(d==0) continue;
                cv.drawText(pl.title+": "+d+" من "+t,540,y,paint); y+=72;
            }
            Uri uri=null;
            if(Build.VERSION.SDK_INT>=29){
                android.content.ContentValues vals=new android.content.ContentValues();
                vals.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,
                        "maham-progress-"+System.currentTimeMillis()+".png");
                vals.put(android.provider.MediaStore.Images.Media.MIME_TYPE,"image/png");
                vals.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH,"Pictures/MahamYouTube");
                uri=getContentResolver().insert(
                        android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,vals);
                if(uri!=null){
                    OutputStream out=getContentResolver().openOutputStream(uri);
                    bmp.compress(Bitmap.CompressFormat.PNG,100,out); out.close();
                }
            }
            if(uri==null){ Toast.makeText(this,"معرفناش نعمل صورة التقدم",Toast.LENGTH_LONG).show(); return; }
            Intent send=new Intent(Intent.ACTION_SEND);
            send.setType("image/png");
            send.putExtra(Intent.EXTRA_STREAM,uri);
            send.putExtra(Intent.EXTRA_TEXT,"تقدمي في مهام يوتيوب: "+pct+"%");
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send,"شارك تقدمك فين؟"));
        }catch(Exception e){
            Toast.makeText(this,"معرفناش نشارك صورة التقدم",Toast.LENGTH_LONG).show();
        }
    }
    // v8.7 nicer focus: video fills the screen, everything else
    // hides (top bar, content, controls, system bars), small exit
    // chip stays. Resize is in place, playback never restarts.
    void toggleFocus() {
        focusOn = !focusOn;
        int savedPos = 0; boolean wasPlaying = false;
        try {
            if (videoView != null) {
                savedPos = videoView.getCurrentPosition();
                wasPlaying = videoView.isPlaying();
            }
        } catch (Exception ignored) {}
        if (playerContentScroll != null)
            playerContentScroll.setVisibility(focusOn ? View.GONE : View.VISIBLE);
        if (playerTopBar != null)
            playerTopBar.setVisibility(focusOn ? View.GONE : View.VISIBLE);
        if (focusExitView != null) {
            focusExitView.setVisibility(focusOn ? View.VISIBLE : View.GONE);
            if (focusOn) {
                focusExitView.setAlpha(0f);
                focusExitView.animate().alpha(1f).setDuration(260).start();
            }
        }
        if (focusVignetteView != null)
            focusVignetteView.setVisibility(focusOn ? View.VISIBLE : View.GONE);
        if (focusTitleView != null) {
            focusTitleView.setVisibility(focusOn ? View.VISIBLE : View.GONE);
            if (focusOn) {
                focusTitleView.setAlpha(0f);
                focusTitleView.animate().alpha(1f).setDuration(320).start();
                // title settles to a whisper so the picture owns
                // the screen, exit chip stays fully visible
                mainHandler.postDelayed(() -> {
                    if (focusOn && focusTitleView != null)
                        focusTitleView.animate().alpha(0.35f)
                                .setDuration(600).start();
                }, 3000);
            }
        }
        if (focusBtn != null) {
            focusBtn.setText(focusOn ? "✓ تركيز" : "تركيز");
            styleToolTile(focusBtn, focusOn);
        }
        try {
            if (focusOn) {
                hideControls();
                if (!isFullscreen && videoBox != null) {
                    focusOrigLp = videoBox.getLayoutParams();
                    videoBox.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
                }
                getWindow().addFlags(
                        WindowManager.LayoutParams.FLAG_FULLSCREEN);
                getWindow().getDecorView().setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            } else {
                if (!isFullscreen) {
                    if (videoBox != null && focusOrigLp != null)
                        videoBox.setLayoutParams(focusOrigLp);
                    getWindow().clearFlags(
                            WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    getWindow().getDecorView().setSystemUiVisibility(
                            View.SYSTEM_UI_FLAG_VISIBLE);
                }
                showControls(true);
            }
        } catch (Exception ignored) {}
        guardPositionAfterResize(savedPos, wasPlaying);
        Toast.makeText(this, focusOn
                ? "وضع التركيز شغال، دوس «خروج» أو على الفيديو عشان تخرج"
                : "خرجت من وضع التركيز", Toast.LENGTH_SHORT).show();
    }
    // ---------- v8.7: surround / wider audio ----------
    // Honest limit: phone speakers cannot do true surround. This
    // uses Android Virtualizer (headphone widening) + a gentle wide
    // EQ on the player session, so sound feels wider/clearer,
    // best with headphones. It never mutes or restarts playback.
    boolean applySurround() {
        try {
            if (!surroundOn || nativeMp == null) return false;
            releaseSurroundFx();
            int session = nativeMp.getAudioSessionId();
            boolean any = false;
            try {
                surroundFx = new android.media.audiofx.Virtualizer(0, session);
                if (surroundFx.getStrengthSupported())
                    surroundFx.setStrength((short) 1000);
                surroundFx.setEnabled(true);
                any = true;
            } catch (Exception ignored) { surroundFx = null; }
            // skip our EQ if the no-music voice EQ owns the session
            if (vocalEq == null) {
                try {
                    surroundEq = new Equalizer(0, session);
                    short bands = surroundEq.getNumberOfBands();
                    short[] range = surroundEq.getBandLevelRange();
                    for (short i = 0; i < bands; i++) {
                        int freq = surroundEq.getCenterFreq(i) / 1000;
                        short level;
                        if (freq < 250)
                            level = (short) Math.min(range[1], 450);
                        else if (freq > 6000)
                            level = (short) Math.min(range[1], 550);
                        else level = -150;
                        surroundEq.setBandLevel(i, level);
                    }
                    surroundEq.setEnabled(true);
                    any = true;
                } catch (Exception ignored) { surroundEq = null; }
            }
            return any;
        } catch (Exception e) {
            releaseSurroundFx();
            return false;
        }
    }
    void releaseSurroundFx() {
        try { if (surroundFx != null) {
            surroundFx.setEnabled(false); surroundFx.release(); } }
        catch (Exception ignored) {}
        surroundFx = null;
        try { if (surroundEq != null) {
            surroundEq.setEnabled(false); surroundEq.release(); } }
        catch (Exception ignored) {}
        surroundEq = null;
    }
    void toggleSurround() {
        surroundOn = !surroundOn;
        prefs.edit().putBoolean("surround_on", surroundOn).apply();
        refreshToggleChips();
        if (!surroundOn) {
            releaseSurroundFx();
            Toast.makeText(this, "الصوت المحيطي وقف، رجعنا الصوت العادي",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (nativeMp == null) {
            Toast.makeText(this, "الصوت المحيطي هيشتغل أول ما الفيديو يبدأ، "
                    + "وأحلى حاجة بالسماعات", Toast.LENGTH_LONG).show();
        } else if (applySurround()) {
            Toast.makeText(this, "صوت أوسع شغال، أحلى حاجة بالسماعات "
                    + "(مش محيطي حقيقي من سماعة الموبايل)",
                    Toast.LENGTH_LONG).show();
        } else {
            surroundOn = false;
            prefs.edit().putBoolean("surround_on", false).apply();
            refreshToggleChips();
            Toast.makeText(this, "الصوت المحيطي ما نفعش في الفيديو ده",
                    Toast.LENGTH_LONG).show();
        }
    }
    // ---------- v8.8: driving mode + audio summary ----------
    // Driving: full-screen, audio-focused, huge touch targets so
    // Saad never has to look for a small button. Same player and
    // exact position underneath; entering switches the picture to
    // the audio-only panel, leaving restores how it was.
    Button drivingBigButton(String text, boolean gold, float size) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(size); b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(gold ? ON_GOLD : GOLD);
        b.setBackground(gold ? goldGradient(28)
                : rounded(CARD, BORDER, 1, 28));
        b.setStateListAnimator(null);
        b.setElevation(dp(4));
        b.setPadding(dp(6), 0, dp(6), 0);
        return b;
    }
    void buildDrivingOverlay(final Playlist p, final Video v) {
        LinearLayout ov = new LinearLayout(this);
        ov.setOrientation(LinearLayout.VERTICAL);
        ov.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        GradientDrawable bgGrad = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{HERO2, BG, Color.parseColor("#0D0805")});
        ov.setBackground(bgGrad);
        ov.setPadding(dp(22), dp(20), dp(22), dp(24));
        ov.setClickable(true);
        ov.setElevation(dp(20));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView chip = tv("🚗  وضع القيادة", 16, ON_GOLD, true);
        chip.setGravity(Gravity.CENTER);
        chip.setBackground(goldGradient(999));
        chip.setPadding(dp(18), dp(8), dp(18), dp(8));
        top.addView(chip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        top.addView(new View(this), new LinearLayout.LayoutParams(
                0, dp(1), 1f));
        Button exit = drivingBigButton("✕  خروج", false, 17);
        exit.setOnClickListener(view -> toggleDriving(p, v));
        top.addView(exit, new LinearLayout.LayoutParams(dp(128), dp(60)));
        ov.addView(top);
        TextView title = tv(v.title, 27, TEXT, true);
        title.setMaxLines(3);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(0, dp(26), 0, dp(6));
        ov.addView(title);
        TextView sub = tv(p.title + " · فيديو " + v.position
                + " من " + p.videos.size()
                + (channelName.isEmpty() ? "" : " · " + channelName),
                16, MUTED, false);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        ov.addView(sub);
        ov.addView(new View(this), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        drivingTimeLabel = centerTv("0:00 / " + fmtDur(v.durationSecs),
                19, GOLD, true);
        ov.addView(drivingTimeLabel);
        drivingProgress = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        drivingProgress.setMax(1000);
        try {
            drivingProgress.getProgressDrawable().setTint(GOLD);
        } catch (Exception ignored) {}
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        prLp.topMargin = dp(10); prLp.bottomMargin = dp(22);
        drivingProgress.setLayoutParams(prLp);
        ov.addView(drivingProgress);
        LinearLayout transport = new LinearLayout(this);
        transport.setOrientation(LinearLayout.HORIZONTAL);
        transport.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        transport.setGravity(Gravity.CENTER_VERTICAL);
        Button prev = drivingBigButton("⏮\nالسابق", false, 16);
        prev.setOnClickListener(view -> { checkHaptic(view); stepVideo(p, v, -1); });
        transport.addView(prev, new LinearLayout.LayoutParams(0, dp(96), 1f));
        Button back30 = drivingBigButton("↺\n30", false, 20);
        back30.setOnClickListener(view -> { checkHaptic(view); seekBy(-30000); });
        LinearLayout.LayoutParams b30Lp = new LinearLayout.LayoutParams(0, dp(96), 1f);
        b30Lp.setMarginStart(dp(10));
        transport.addView(back30, b30Lp);
        drivingPlayBtn = drivingBigButton("▶", true, 44);
        drivingPlayBtn.setContentDescription("تشغيل أو إيقاف");
        drivingPlayBtn.setOnClickListener(view -> {
            checkHaptic(view); togglePlayPause(); updateDrivingUi();
        });
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(0, dp(132), 1.35f);
        playLp.setMarginStart(dp(10));
        transport.addView(drivingPlayBtn, playLp);
        Button fwd30 = drivingBigButton("↻\n30", false, 20);
        fwd30.setOnClickListener(view -> { checkHaptic(view); seekBy(30000); });
        LinearLayout.LayoutParams f30Lp = new LinearLayout.LayoutParams(0, dp(96), 1f);
        f30Lp.setMarginStart(dp(10));
        transport.addView(fwd30, f30Lp);
        Button next = drivingBigButton("⏭\nالتالي", false, 16);
        next.setOnClickListener(view -> { checkHaptic(view); stepVideo(p, v, 1); });
        LinearLayout.LayoutParams nxLp = new LinearLayout.LayoutParams(0, dp(96), 1f);
        nxLp.setMarginStart(dp(10));
        transport.addView(next, nxLp);
        ov.addView(transport);
        LinearLayout second = new LinearLayout(this);
        second.setOrientation(LinearLayout.HORIZONTAL);
        second.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(84));
        secLp.topMargin = dp(16);
        second.setLayoutParams(secLp);
        Button done = drivingBigButton("✓  خلصت الفيديو", false, 19);
        done.setOnClickListener(view -> {
            checkHaptic(view);
            setDone(p, v, true);
            Toast.makeText(this, "برافو عليك، اتعلّم عليه إنه خلص",
                    Toast.LENGTH_SHORT).show();
            int idx = p.videos.indexOf(v);
            if (idx >= 0 && idx + 1 < p.videos.size())
                showPlayer(p, p.videos.get(idx + 1));
            else { drivingOn = false; showPlaylist(p); }
        });
        second.addView(done, new LinearLayout.LayoutParams(0, dp(84), 1f));
        drivingSummaryBtn = drivingBigButton("🔊  ملخص صوتي", false, 19);
        drivingSummaryBtn.setOnClickListener(view -> {
            checkHaptic(view); toggleAudioSummary(v); updateDrivingUi();
        });
        LinearLayout.LayoutParams dsLp = new LinearLayout.LayoutParams(0, dp(84), 1f);
        dsLp.setMarginStart(dp(12));
        second.addView(drivingSummaryBtn, dsLp);
        ov.addView(second);
        TextView hint = centerTv("ركّز في الطريق يا بطل، الزراير كبيرة والصوت شغال",
                13.5f, MUTED, false);
        hint.setPadding(0, dp(18), 0, 0);
        ov.addView(hint);
        ov.setVisibility(drivingOn ? View.VISIBLE : View.GONE);
        drivingOverlay = ov;
        rootFrame.addView(ov, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        if (drivingOn) startDrivingTick();
        updateDrivingUi();
    }
    void updateDrivingUi() {
        try {
            if (drivingPlayBtn != null)
                drivingPlayBtn.setText(isCurrentlyPlaying() ? "❚❚" : "▶");
            if (drivingSummaryBtn != null)
                drivingSummaryBtn.setText(ttsSpeaking
                        ? "⏹  وقف الملخص" : "🔊  ملخص صوتي");
            int pos = currentPosMs(), dur = currentDurMs();
            if (drivingTimeLabel != null)
                drivingTimeLabel.setText(fmtDur(pos / 1000) + " / "
                        + fmtDur(dur > 0 ? dur / 1000
                                : (currentVideo == null ? 0
                                        : currentVideo.durationSecs)));
            if (drivingProgress != null)
                drivingProgress.setProgress(dur > 0
                        ? (int) Math.min(1000, pos * 1000L / dur) : 0);
        } catch (Exception ignored) {}
    }
    void startDrivingTick() {
        if (drivingTick != null) mainHandler.removeCallbacks(drivingTick);
        drivingTick = new Runnable() {
            @Override public void run() {
                if (!drivingOn) return;
                updateDrivingUi();
                mainHandler.postDelayed(this, 500);
            }
        };
        mainHandler.post(drivingTick);
    }
    void toggleDriving(final Playlist p, final Video v) {
        drivingOn = !drivingOn;
        if (drivingOn) {
            drivingWasAudioOnly = audioOnlyOn;
            if (!audioOnlyOn) {
                // audio-focused: hide the picture, same player,
                // same exact position, no reload
                audioOnlyOn = true;
                if (audioPanel != null)
                    audioPanel.setVisibility(View.VISIBLE);
                startAudioBars();
            }
            if (drivingOverlay != null) {
                drivingOverlay.setVisibility(View.VISIBLE);
                drivingOverlay.setAlpha(0f);
                drivingOverlay.animate().alpha(1f).setDuration(220).start();
            }
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            startDrivingTick();
            Toast.makeText(this, "وضع القيادة شغال، زراير كبيرة والصوت بس",
                    Toast.LENGTH_SHORT).show();
        } else {
            if (drivingTick != null) {
                mainHandler.removeCallbacks(drivingTick); drivingTick = null;
            }
            if (drivingOverlay != null)
                drivingOverlay.setVisibility(View.GONE);
            if (!drivingWasAudioOnly && audioOnlyOn) {
                audioOnlyOn = false;
                if (audioPanel != null)
                    audioPanel.setVisibility(View.GONE);
                if (audioBarsTick != null) {
                    mainHandler.removeCallbacks(audioBarsTick);
                    audioBarsTick = null;
                }
            }
            Toast.makeText(this, "خرجت من وضع القيادة",
                    Toast.LENGTH_SHORT).show();
        }
        refreshToggleChips();
        updateDrivingUi();
    }
    // Audio summary: reads the same in-app extractive summary
    // aloud with the phone's own text-to-speech. Honest limits:
    // it needs an Arabic voice on the phone, and a video with no
    // captions has no summary to read.
    void toggleAudioSummary(final Video v) {
        if (ttsSpeaking) { stopAudioSummary(true); return; }
        String cached = prefs.getString("summary_" + v.ytId, "");
        if (!cached.trim().isEmpty()) { speakSummary(v, cached); return; }
        Toast.makeText(this, "بنجهز الملخص الأول وبعدين نقراه لك...",
                Toast.LENGTH_SHORT).show();
        netPool.execute(() -> {
            String summary = null;
            try { summary = fetchCaptionSummary(v.ytId, v.title); }
            catch (Exception ignored) {}
            final String result = summary;
            mainHandler.post(() -> {
                if (currentVideo != v) return;
                if (result != null && !result.trim().isEmpty()) {
                    prefs.edit().putString("summary_" + v.ytId, result).apply();
                    speakSummary(v, result);
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle("الملخص الصوتي")
                            .setMessage("الفيديو ده مالوش ترجمة متاحة أقدر "
                                    + "ألخص منها جوّه التطبيق، فمفيش ملخص "
                                    + "يتقري صوتيًا. جرّب «تلخيص الفيديو» "
                                    + "أو اكتب ملاحظتك تحت الفيديو.")
                            .setPositiveButton("تمام", null)
                            .show();
                }
            });
        });
    }
    String cleanForSpeech(String text) {
        if (text == null) return "";
        return text.replaceAll("[#*_`>•·\\[\\](){}|\\\\]", " ")
                .replaceAll("\\s+", " ").trim();
    }
    void speakSummary(final Video v, String summary) {
        final String text = cleanForSpeech("ملخص فيديو " + v.title
                + ". " + summary);
        if (text.isEmpty()) return;
        if (tts != null && ttsReady) { startSpeaking(text); return; }
        ttsPendingText = text;
        Toast.makeText(this, "بنجهز الصوت...", Toast.LENGTH_SHORT).show();
        try {
            if (tts != null) { tts.shutdown(); tts = null; }
            tts = new TextToSpeech(this, status -> {
                if (status != TextToSpeech.SUCCESS) {
                    ttsReady = false; ttsPendingText = null;
                    mainHandler.post(() -> ttsUnavailable());
                    return;
                }
                int res = tts.setLanguage(new Locale("ar", "EG"));
                if (res == TextToSpeech.LANG_MISSING_DATA
                        || res == TextToSpeech.LANG_NOT_SUPPORTED)
                    res = tts.setLanguage(new Locale("ar"));
                if (res == TextToSpeech.LANG_MISSING_DATA
                        || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsReady = false; ttsPendingText = null;
                    mainHandler.post(() -> ttsUnavailable());
                    return;
                }
                ttsReady = true;
                try { tts.setSpeechRate(0.95f); } catch (Exception ignored) {}
                tts.setOnUtteranceProgressListener(
                        new UtteranceProgressListener() {
                    @Override public void onStart(String id) {}
                    @Override public void onDone(String id) {
                        if (id != null && id.startsWith("summary_last"))
                            mainHandler.post(() -> finishSpeaking());
                    }
                    @Override public void onError(String id) {
                        mainHandler.post(() -> finishSpeaking());
                    }
                });
                String pending = ttsPendingText;
                ttsPendingText = null;
                if (pending != null)
                    mainHandler.post(() -> startSpeaking(pending));
            });
        } catch (Exception e) {
            ttsReady = false; ttsPendingText = null;
            ttsUnavailable();
        }
    }
    void ttsUnavailable() {
        new AlertDialog.Builder(this)
                .setTitle("الملخص الصوتي")
                .setMessage("الصوت العربي مش متاح على موبايلك دلوقتي، "
                        + "فمش هنقدر نقرا الملخص. تقدر تنزّل صوت عربي "
                        + "من إعدادات تحويل النص إلى كلام في الموبايل، "
                        + "والملخص المكتوب موجود في «تلخيص الفيديو».")
                .setPositiveButton("تمام", null)
                .setNeutralButton("إعدادات الصوت", (d, w) -> {
                    try {
                        startActivity(new Intent(
                                "com.android.settings.TTS_SETTINGS"));
                    } catch (Exception e) {
                        Toast.makeText(this,
                                "افتح إعدادات الموبايل وابحث عن تحويل النص إلى كلام",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }
    void startSpeaking(String text) {
        if (tts == null || !ttsReady) return;
        // pause the video while the summary is read, resume after
        ttsWasPlaying = isCurrentlyPlaying() && !userPaused;
        if (ttsWasPlaying) togglePlayPause();
        ttsSpeaking = true;
        refreshToggleChips(); updateDrivingUi();
        // chunk on sentence ends, well under the TTS length limit
        java.util.List<String> chunks = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String part : text.split("(?<=[.!؟?])\\s+")) {
            if (cur.length() + part.length() > 900 && cur.length() > 0) {
                chunks.add(cur.toString()); cur = new StringBuilder();
            }
            if (cur.length() > 0) cur.append(' ');
            cur.append(part);
        }
        if (cur.length() > 0) chunks.add(cur.toString());
        if (chunks.isEmpty()) { finishSpeaking(); return; }
        for (int i = 0; i < chunks.size(); i++) {
            String id = (i == chunks.size() - 1 ? "summary_last_" : "summary_") + i;
            int mode = i == 0 ? TextToSpeech.QUEUE_FLUSH
                    : TextToSpeech.QUEUE_ADD;
            tts.speak(chunks.get(i), mode, null, id);
        }
        Toast.makeText(this, "بنقرا لك الملخص، دوس تاني عشان توقفه",
                Toast.LENGTH_SHORT).show();
    }
    void finishSpeaking() {
        boolean resume = ttsSpeaking && ttsWasPlaying;
        ttsSpeaking = false; ttsWasPlaying = false;
        refreshToggleChips(); updateDrivingUi();
        if (resume && playerActive && !isCurrentlyPlaying())
            togglePlayPause();
    }
    void stopAudioSummary(boolean resume) {
        if (!ttsSpeaking && ttsPendingText == null) return;
        ttsPendingText = null;
        try { if (tts != null) tts.stop(); } catch (Exception ignored) {}
        if (resume) finishSpeaking();
        else { ttsSpeaking = false; ttsWasPlaying = false;
            refreshToggleChips(); updateDrivingUi(); }
    }
    void showPlayer(final Playlist p, final Video v) {
        final String offlinePath = pendingOfflinePath;
        pendingOfflinePath = null;
        offlinePlaying = offlinePath != null;
        if (playerActive && currentVideo != null && currentVideo != v) {
            saveCurrentPosition();
        }
        screen = 2; currentPlaylist = p; currentVideo = v;
        focusOn = false; focusExitView = null; focusOrigLp = null;
        focusVignetteView = null; focusTitleView = null;
        drivingOverlay = null; drivingPlayBtn = null;
        drivingSummaryBtn = null; drivingTimeLabel = null;
        drivingProgress = null;
        surroundOn = prefs.getBoolean("surround_on", false);
        releaseSurroundFx();
        prefs.edit().putLong("lastwatched_" + p.id, System.currentTimeMillis())
                .putInt("last_playlist_id", p.id)
                .putString("last_video_ytid", v.ytId).apply();
        refreshWidget();
        stopNativePlayer();
        destroyWebView();
        trackingPlaybackUrl = null; trackingWatchtimeUrl = null;
        audioOnlyUrl = null; audioOnlyUrlLow = null; hlsAudioUrl = null; progressiveUrl = null;
        nativeMp = null; noMusicOn = false;
        availableQualities = new ArrayList<>();
        qualityUrls = new LinkedHashMap<>();
        currentQuality = 0;
        resumePosMs = prefs.getInt("pos_" + v.ytId, 0);
        if (resumePosMs < 5000
                || (v.durationSecs > 0
                    && resumePosMs >= v.durationSecs * 1000 - 10000)) {
            resumePosMs = 0;
            prefs.edit().remove("pos_" + v.ytId).apply();
        }
        resumeFromSaved = resumePosMs > 0;
        userSeekedToStart = false;
        // v3.7: arm the pending-resume guard immediately, before
        // extraction/prepared. Clearing it here (3.2-3.6) left a
        // window where onPause/onStop/progress saves saw pos ~0
        // with no guard and deleted the saved place, so the video
        // restarted from the beginning.
        pendingResumeMs = resumePosMs;
        pendingResumeVideoId = resumePosMs > 0 ? v.ytId : "";
        pendingResumeAttempt = 0;
        stopVocalPlayer();
        playbackSpeed = prefs.getFloat("speed", 1f);
        loopOn = prefs.getBoolean("loop", false);
        captionsOn = prefs.getBoolean("captions", false);
        captionsLoading = false;
        captionTimes = new ArrayList<>();
        captionTexts = new ArrayList<>();
        isFullscreen = false; inPip = false; userPaused = false;
        controlsLocked = false; lockHideViews.clear();
        bgPlayOn = prefs.getBoolean("bgplay", true);
        audioOnlyOn = false; audioPrepared = false; audioPanel = null;
        stopAudioPlayer();
        channelName = prefs.getString("chan_name_" + v.ytId, "");
        channelId = prefs.getString("chan_id_" + v.ytId, "");
        channelAvatarUrl = channelId.isEmpty() ? ""
                : prefs.getString("chan_avatar_" + channelId, "");
        channelUrl = prefs.getString("chan_url_" + v.ytId, "");
        LinearLayout col = column();
        col.setPadding(0, 0, 0, 0);
        playerCol = col;

        // v9.1: no brand bar above the video (mockup); back, cast
        // and options live neatly on the video overlay instead.
        playerTopBar = null;

        // Full-bleed 16:9 video with overlay controls.
        videoBox = new FrameLayout(this);
        videoBox.setBackgroundColor(Color.BLACK);
        int width = getResources().getDisplayMetrics().widthPixels;
        videoBox.setLayoutParams(new LinearLayout.LayoutParams(width, width * 9 / 16));
        videoView = new VideoView(this);
        videoBox.addView(videoView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        final ProgressBar spinner = new ProgressBar(this);
        try { spinner.getIndeterminateDrawable().setTint(GOLD); }
        catch (Exception ignored) {}
        FrameLayout.LayoutParams spLp = new FrameLayout.LayoutParams(dp(44), dp(44));
        spLp.gravity = Gravity.CENTER;
        videoBox.addView(spinner, spLp);
        final TextView status = tv("بنجهز الفيديو...", 14, GOLD, true);
        status.setGravity(Gravity.CENTER);
        status.setBackground(rounded(Color.argb(150, 0, 0, 0),
                Color.argb(150, 0, 0, 0), 0, 999));
        status.setPadding(dp(14), dp(5), dp(14), dp(5));
        FrameLayout.LayoutParams stLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        stLp.bottomMargin = dp(52);
        videoBox.addView(status, stLp);
        captionLabel = tv("", 15, Color.WHITE, true);
        captionLabel.setGravity(Gravity.CENTER);
        captionLabel.setBackground(rounded(Color.argb(175, 0, 0, 0),
                Color.argb(175, 0, 0, 0), 0, 8));
        captionLabel.setPadding(dp(10), dp(4), dp(10), dp(4));
        captionLabel.setVisibility(View.GONE);
        FrameLayout.LayoutParams capLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        capLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        capLp.bottomMargin = dp(56);
        capLp.leftMargin = dp(16); capLp.rightMargin = dp(16);
        videoBox.addView(captionLabel, capLp);
        seekIndicator = tv("", 17, Color.WHITE, true);
        seekIndicator.setGravity(Gravity.CENTER);
        seekIndicator.setBackground(rounded(Color.argb(150, 0, 0, 0),
                Color.argb(150, 0, 0, 0), 0, 999));
        seekIndicator.setPadding(dp(16), dp(8), dp(16), dp(8));
        seekIndicator.setVisibility(View.GONE);
        FrameLayout.LayoutParams siLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        siLp.gravity = Gravity.CENTER;
        videoBox.addView(seekIndicator, siLp);
        // v8.7 nicer audio-only panel: dimmed cover, gold chip,
        // title, animated equalizer bars. Same player underneath,
        // centre transport + seek stay on top and working.
        FrameLayout ap = new FrameLayout(this);
        ap.setBackgroundColor(BG);
        ImageView apThumb = new ImageView(this);
        apThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        apThumb.setAlpha(0.38f);
        ap.addView(apThumb, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        loadThumb(apThumb, v.ytId);
        View apScrim = new View(this);
        GradientDrawable apGrad = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(90, 10, 6, 3),
                        Color.argb(215, 10, 6, 3)});
        apScrim.setBackground(apGrad);
        ap.addView(apScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        TextView apChip = tv("🎧  صوت بس", 14, ON_GOLD, true);
        apChip.setGravity(Gravity.CENTER);
        apChip.setBackground(goldGradient(999));
        apChip.setPadding(dp(16), dp(6), dp(16), dp(6));
        apChip.setElevation(dp(6));
        FrameLayout.LayoutParams apChipLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        apChipLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        apChipLp.topMargin = dp(12);
        ap.addView(apChip, apChipLp);
        LinearLayout apCol = new LinearLayout(this);
        apCol.setOrientation(LinearLayout.VERTICAL);
        apCol.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        apCol.setGravity(Gravity.CENTER_HORIZONTAL);
        apCol.setPadding(dp(20), 0, dp(20), 0);
        TextView apTitle = centerTv(v.title, 16, Color.WHITE, true);
        apTitle.setMaxLines(1);
        apTitle.setEllipsize(TextUtils.TruncateAt.END);
        apTitle.setShadowLayer(dp(3), 0, dp(1), Color.BLACK);
        apCol.addView(apTitle);
        TextView apSub = centerTv((channelName.isEmpty() ? p.title
                : channelName) + " · " + fmtDur(v.durationSecs),
                12.5f, Color.parseColor("#E8D9B8"), false);
        apSub.setMaxLines(1);
        apSub.setEllipsize(TextUtils.TruncateAt.END);
        apSub.setPadding(0, dp(3), 0, dp(10));
        apCol.addView(apSub);
        LinearLayout bars = new LinearLayout(this);
        bars.setOrientation(LinearLayout.HORIZONTAL);
        bars.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        bars.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        int[] barH = {14, 24, 34, 20, 30, 38, 24, 34, 18, 28,
                38, 22, 32, 16, 26, 36, 20, 30};
        for (int bh : barH) {
            View bar = new View(this);
            bar.setBackground(goldGradient(999));
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    dp(4), dp(bh));
            barLp.setMargins(dp(2), 0, dp(2), 0);
            bar.setLayoutParams(barLp);
            bar.setPivotY(dp(bh));
            bars.addView(bar);
        }
        audioBarsBox = bars;
        apCol.addView(bars, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)));
        TextView apHint = centerTv("اسحب يمين وشمال للتقديم والتأخير",
                11.5f, Color.parseColor("#CBB79A"), false);
        apHint.setPadding(0, dp(8), 0, 0);
        apCol.addView(apHint);
        FrameLayout.LayoutParams apColLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        apColLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        apColLp.bottomMargin = dp(58);
        ap.addView(apCol, apColLp);
        ap.setVisibility(View.GONE);
        audioPanel = ap;
        videoBox.addView(ap, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // v9.3 overlay: player style 3 «Side Controls» (Saad's
        // pick from the four mockups), brown/gold. Volume rail on
        // the left, brightness rail on the right, and a side
        // column (lock / rotate / speed / captions / more) beside
        // it; centre pause with ±10, gold progress at the bottom.
        // Dedup kept: quality/share live only in the top bar,
        // speed/captions only in the column, volume/brightness
        // only on the rails — none of them in the tools below.
        FrameLayout overlay = new FrameLayout(this);
        controlsOverlay = overlay;
        overlay.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        overlay.setBackground(cinematicScrim());
        lockHideViews.clear();
        // Top bar: back + quality + share (only place for both).
        LinearLayout ovTop = new LinearLayout(this);
        ovTop.setOrientation(LinearLayout.HORIZONTAL);
        ovTop.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        ovTop.setGravity(Gravity.CENTER_VERTICAL);
        ovTop.setPadding(dp(10), dp(7), dp(10), 0);
        FrameLayout ovBack = iconBadge("arrow", 34, 18, Color.WHITE,
                Color.argb(105, 20, 11, 6), 999);
        ((IconView) ovBack.getChildAt(0)).setRotation(180f);
        ovBack.setForeground(ripple()); ovBack.setClickable(true);
        ovBack.setContentDescription("رجوع للقائمة");
        ovBack.setOnClickListener(view -> showPlaylist(p));
        ovTop.addView(ovBack, new LinearLayout.LayoutParams(dp(34), dp(34)));
        overlayTitleLabel = null; overlayChannelLabel = null;
        LinearLayout ovQuality = new LinearLayout(this);
        ovQuality.setOrientation(LinearLayout.HORIZONTAL);
        ovQuality.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        ovQuality.setGravity(Gravity.CENTER_VERTICAL);
        ovQuality.setBackground(rounded(Color.argb(110, 20, 11, 6),
                Color.argb(150, 227, 185, 78), 1, 999));
        ovQuality.setPadding(dp(10), dp(3), dp(10), dp(3));
        ovQuality.setClickable(true); ovQuality.setForeground(ripple());
        ovQuality.setContentDescription("جودة الفيديو");
        ovQuality.setOnClickListener(view -> showQualityPicker(p, v));
        IconView ovQIv = new IconView("cards", GOLD);
        ovQIv.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        ovQuality.addView(ovQIv);
        overlayQualityBtn = overlayIcon("الجودة\nتلقائي", 9.5f);
        overlayQualityBtn.setBackgroundColor(Color.TRANSPARENT);
        overlayQualityBtn.setTextColor(Color.WHITE);
        overlayQualityBtn.setGravity(Gravity.CENTER);
        overlayQualityBtn.setIncludeFontPadding(false);
        overlayQualityBtn.setContentDescription("جودة الفيديو");
        overlayQualityBtn.setOnClickListener(view -> showQualityPicker(p, v));
        LinearLayout.LayoutParams ovQLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ovQLp.setMarginStart(dp(5));
        ovQuality.addView(overlayQualityBtn, ovQLp);
        LinearLayout.LayoutParams ovQualityLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ovQualityLp.setMarginStart(dp(8));
        ovTop.addView(ovQuality, ovQualityLp);
        LinearLayout ovShare = overlayTool("share", "مشاركة", "مشاركة",
                view -> shareText(v.title,
                        "https://www.youtube.com/watch?v=" + v.ytId));
        LinearLayout.LayoutParams ovShareLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ovShareLp.setMarginStart(dp(6));
        ovTop.addView(ovShare, ovShareLp);
        FrameLayout.LayoutParams ovTopLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ovTopLp.gravity = Gravity.TOP;
        overlay.addView(ovTop, ovTopLp);
        lockHideViews.add(ovTop);
        // Left rail: volume. Right rail: brightness (style 3).
        LinearLayout volRail = sideSlider("volume", "الصوت",
                "مستوى الصوت، اسحب لفوق وتحت", true);
        FrameLayout.LayoutParams volLp = new FrameLayout.LayoutParams(
                dp(34), ViewGroup.LayoutParams.MATCH_PARENT);
        volLp.gravity = Gravity.LEFT;
        volLp.setMargins(dp(8), dp(46), 0, dp(56));
        overlay.addView(volRail, volLp);
        lockHideViews.add(volRail);
        LinearLayout brightRail = sideSlider("sun", "سطوع",
                "سطوع الفيديو، اسحب لفوق وتحت", false);
        FrameLayout.LayoutParams brightLp = new FrameLayout.LayoutParams(
                dp(34), ViewGroup.LayoutParams.MATCH_PARENT);
        brightLp.gravity = Gravity.RIGHT;
        brightLp.setMargins(0, dp(46), dp(8), dp(56));
        overlay.addView(brightRail, brightLp);
        lockHideViews.add(brightRail);
        // Side column beside the brightness rail: lock / rotate /
        // speed / captions / more, items spread over the height.
        LinearLayout sideCol = sidePill();
        sideCol.setPadding(dp(2), dp(4), dp(2), dp(4));
        LinearLayout lockItem = sideItem("lock", "قفل", "قفل الشاشة",
                view -> { checkHaptic(view); toggleControlsLock(); });
        sideCol.addView(lockItem, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout rotateItem = sideItem("expand", "تدوير",
                "تشغيل أفقي ملء الشاشة",
                view -> { checkHaptic(view); toggleFullscreen(); });
        sideCol.addView(rotateItem, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout speedItem = new LinearLayout(this);
        speedItem.setOrientation(LinearLayout.VERTICAL);
        speedItem.setGravity(Gravity.CENTER);
        speedItem.setClickable(true); speedItem.setForeground(ripple());
        speedItem.setContentDescription("سرعة التشغيل");
        speedItem.setOnClickListener(view -> showSpeedPicker());
        overlaySpeedBtn = overlayIcon(speedNum() + "x", 13);
        overlaySpeedBtn.setBackgroundColor(Color.TRANSPARENT);
        overlaySpeedBtn.setTextColor(GOLD);
        overlaySpeedBtn.setTypeface(Typeface.DEFAULT_BOLD);
        overlaySpeedBtn.setGravity(Gravity.CENTER);
        overlaySpeedBtn.setIncludeFontPadding(false);
        overlaySpeedBtn.setContentDescription("سرعة التشغيل");
        overlaySpeedBtn.setOnClickListener(view -> showSpeedPicker());
        speedItem.addView(overlaySpeedBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView speedLb = tv("السرعة", 8.5f, Color.WHITE, false);
        speedLb.setGravity(Gravity.CENTER);
        speedLb.setIncludeFontPadding(false);
        speedLb.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        speedItem.addView(speedLb);
        sideCol.addView(speedItem, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout captionsItem = sideItem("captions", "ترجمة",
                "الترجمة", view -> toggleCaptions(v));
        sideCol.addView(captionsItem, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        // «المزيد» keeps only non-duplicated actions.
        LinearLayout moreItem = sideItem("dots", "المزيد", "المزيد",
                view -> new AlertDialog.Builder(this)
                        .setTitle("المزيد")
                        .setItems(new String[]{"انسخ اللينك",
                                "افتح في GreenTuber"},
                                (d, w) -> {
                                    if (w == 0) copyText(
                                            "https://www.youtube.com/watch?v="
                                                    + v.ytId);
                                    else openGreenTuber(v);
                                }).show());
        sideCol.addView(moreItem, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        FrameLayout.LayoutParams sideColLp = new FrameLayout.LayoutParams(
                dp(44), ViewGroup.LayoutParams.MATCH_PARENT);
        sideColLp.gravity = Gravity.RIGHT;
        sideColLp.setMargins(0, dp(46), dp(48), dp(56));
        overlay.addView(sideCol, sideColLp);
        lockHideViews.add(sideCol);
        // Centre transport: تقديم 10 (left, as the mockup) /
        // pause / رجوع 10 (right).
        LinearLayout transport = new LinearLayout(this);
        transport.setOrientation(LinearLayout.HORIZONTAL);
        transport.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        transport.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout fwdItem = new LinearLayout(this);
        fwdItem.setOrientation(LinearLayout.VERTICAL);
        fwdItem.setGravity(Gravity.CENTER_HORIZONTAL);
        Button fwdBtn = overlayIcon("↻ 10", 14);
        fwdBtn.setTextColor(Color.WHITE);
        fwdBtn.setTypeface(Typeface.DEFAULT_BOLD);
        fwdBtn.setContentDescription("تقديم 10 ثواني");
        fwdBtn.setOnClickListener(view -> {
            checkHaptic(view); seekBy(10000); showControls(true);
        });
        fwdItem.addView(fwdBtn, new LinearLayout.LayoutParams(dp(46), dp(46)));
        TextView fwdLb = tv("تقديم 10 ثواني", 9.5f, Color.WHITE, false);
        fwdLb.setGravity(Gravity.CENTER);
        fwdLb.setIncludeFontPadding(false);
        fwdLb.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        fwdItem.addView(fwdLb);
        transport.addView(fwdItem, new LinearLayout.LayoutParams(
                dp(58), ViewGroup.LayoutParams.WRAP_CONTENT));
        playPauseBtn = overlayIcon("❚❚", 23);
        playPauseBtn.setBackground(rounded(Color.argb(125, 20, 11, 6),
                GOLD, 2, 999));
        playPauseBtn.setTextColor(GOLD);
        playPauseBtn.setElevation(dp(8));
        playPauseBtn.setContentDescription("تشغيل / إيقاف");
        LinearLayout.LayoutParams ppLp = new LinearLayout.LayoutParams(
                dp(60), dp(60));
        ppLp.setMargins(dp(12), 0, dp(12), 0);
        transport.addView(playPauseBtn, ppLp);
        LinearLayout backItem = new LinearLayout(this);
        backItem.setOrientation(LinearLayout.VERTICAL);
        backItem.setGravity(Gravity.CENTER_HORIZONTAL);
        Button backBtn = overlayIcon("↺ 10", 14);
        backBtn.setTextColor(Color.WHITE);
        backBtn.setTypeface(Typeface.DEFAULT_BOLD);
        backBtn.setContentDescription("رجوع 10 ثواني");
        backBtn.setOnClickListener(view -> {
            checkHaptic(view); seekBy(-10000); showControls(true);
        });
        backItem.addView(backBtn,
                new LinearLayout.LayoutParams(dp(46), dp(46)));
        TextView backLb = tv("رجوع 10 ثواني", 9.5f, Color.WHITE, false);
        backLb.setGravity(Gravity.CENTER);
        backLb.setIncludeFontPadding(false);
        backLb.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        backItem.addView(backLb);
        transport.addView(backItem, new LinearLayout.LayoutParams(
                dp(58), ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams transportLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        transportLp.gravity = Gravity.CENTER;
        overlay.addView(transport, transportLp);
        lockHideViews.add(transport);
        // Bottom: gold progress + time + swipe hint. No second
        // fullscreen button here (تدوير in the column is it).
        fsBtnRef = null;
        LinearLayout controls = new LinearLayout(this);
        controlsRow = controls;
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        controls.setPadding(dp(14), dp(2), dp(14), dp(7));
        seekBar = new SeekBar(this);
        seekBar.setPadding(dp(6), 0, dp(6), 0);
        try {
            GradientDrawable rail = rounded(Color.argb(90, 255, 255, 255),
                    Color.argb(90, 255, 255, 255), 0, 999);
            rail.setSize(-1, dp(3));
            GradientDrawable prog = rounded(GOLD, GOLD, 0, 999);
            prog.setSize(-1, dp(3));
            android.graphics.drawable.ClipDrawable clip =
                    new android.graphics.drawable.ClipDrawable(prog,
                            Gravity.START,
                            android.graphics.drawable.ClipDrawable.HORIZONTAL);
            android.graphics.drawable.LayerDrawable layers =
                    new android.graphics.drawable.LayerDrawable(
                            new android.graphics.drawable.Drawable[]{rail, clip});
            layers.setId(0, android.R.id.background);
            layers.setId(1, android.R.id.progress);
            seekBar.setProgressDrawable(layers);
            GradientDrawable thumb = rounded(GOLD, Color.WHITE, 2, 999);
            thumb.setSize(dp(16), dp(16));
            seekBar.setThumb(thumb);
        } catch (Exception ignored) {}
        controls.addView(seekBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(26)));
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        btnRow.setGravity(Gravity.CENTER_VERTICAL);
        timeLabel = tv("0:00 / " + fmtDur(v.durationSecs), 12.5f,
                Color.WHITE, true);
        timeLabel.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        timeLabel.setBackground(rounded(Color.argb(110, 20, 11, 6),
                Color.argb(110, 20, 11, 6), 0, 999));
        timeLabel.setPadding(dp(10), dp(3), dp(10), dp(3));
        btnRow.addView(timeLabel);
        TextView swipeHint = tv(
                "اسحب على الجانب الأيسر للصوت • الأيمن للسطوع",
                10.5f, Color.parseColor("#E8D9B8"), false);
        swipeHint.setGravity(Gravity.CENTER);
        swipeHint.setMaxLines(1);
        swipeHint.setEllipsize(TextUtils.TruncateAt.END);
        swipeHint.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        btnRow.addView(swipeHint, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        controls.addView(btnRow);
        FrameLayout.LayoutParams ctLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ctLp.gravity = Gravity.BOTTOM;
        overlay.addView(controls, ctLp);
        lockHideViews.add(controls);
        // Unlock chip: the only thing visible while locked.
        LinearLayout unlock = new LinearLayout(this);
        unlock.setOrientation(LinearLayout.HORIZONTAL);
        unlock.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        unlock.setGravity(Gravity.CENTER_VERTICAL);
        unlock.setBackground(rounded(Color.argb(150, 20, 11, 6),
                GOLD, 1, 999));
        unlock.setPadding(dp(14), dp(8), dp(14), dp(8));
        unlock.setElevation(dp(9));
        unlock.setClickable(true); unlock.setForeground(ripple());
        unlock.setContentDescription("افتح قفل الشاشة");
        unlock.setOnClickListener(view -> {
            checkHaptic(view); toggleControlsLock();
        });
        IconView unlockIv = new IconView("lock", GOLD);
        unlockIv.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        unlock.addView(unlockIv);
        TextView unlockLb = tv("افتح القفل", 13.5f, GOLD, true);
        LinearLayout.LayoutParams unlockLbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        unlockLbLp.setMarginStart(dp(7));
        unlock.addView(unlockLb, unlockLbLp);
        unlock.setVisibility(View.GONE);
        unlockChip = unlock;
        FrameLayout.LayoutParams unlockLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        unlockLp.gravity = Gravity.CENTER_VERTICAL | Gravity.RIGHT;
        unlockLp.setMargins(0, 0, dp(12), 0);
        overlay.addView(unlock, unlockLp);
        overlay.post(this::syncSideSliders);
        videoBox.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        nightDim = new View(this);
        nightDim.setBackgroundColor(Color.argb(150, 0, 0, 0));
        float savedBright = prefs.getFloat("video_brightness", 0.85f);
        nightDim.setAlpha(nightOn ? 0.75f : (1f - savedBright) * 0.8f);
        nightDim.setVisibility(nightOn || savedBright < 0.98f
                ? View.VISIBLE : View.GONE);
        nightDim.setClickable(false);
        videoBox.addView(nightDim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // v8.8 focus polish: soft vignette + quiet title chip,
        // both only visible in focus mode, never block touches
        View focusVignette = new View(this);
        GradientDrawable vig = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(120, 0, 0, 0),
                        Color.argb(0, 0, 0, 0),
                        Color.argb(0, 0, 0, 0),
                        Color.argb(150, 0, 0, 0)});
        focusVignette.setBackground(vig);
        focusVignette.setClickable(false);
        focusVignette.setVisibility(View.GONE);
        focusVignetteView = focusVignette;
        videoBox.addView(focusVignette, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        TextView focusTitle = tv(v.title, 13, Color.WHITE, true);
        focusTitle.setGravity(Gravity.CENTER);
        focusTitle.setMaxLines(1);
        focusTitle.setEllipsize(TextUtils.TruncateAt.END);
        focusTitle.setBackground(rounded(Color.argb(130, 20, 11, 6),
                Color.argb(140, 227, 185, 78), 1, 999));
        focusTitle.setPadding(dp(16), dp(6), dp(16), dp(6));
        focusTitle.setClickable(false);
        focusTitle.setVisibility(View.GONE);
        focusTitleView = focusTitle;
        FrameLayout.LayoutParams ftLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ftLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        ftLp.setMargins(dp(20), 0, dp(20), dp(14));
        videoBox.addView(focusTitle, ftLp);
        // v8.7 focus exit chip (only visible in focus mode)
        TextView focusExit = tv("✕  خروج من التركيز", 14, GOLD, true);
        focusExit.setGravity(Gravity.CENTER);
        focusExit.setBackground(rounded(Color.argb(150, 20, 11, 6),
                Color.argb(180, 227, 185, 78), 1, 999));
        focusExit.setPadding(dp(18), dp(10), dp(18), dp(10));
        focusExit.setElevation(dp(9));
        focusExit.setClickable(true); focusExit.setForeground(ripple());
        focusExit.setContentDescription("خروج من وضع التركيز");
        focusExit.setOnClickListener(view -> { if (focusOn) toggleFocus(); });
        focusExit.setVisibility(View.GONE);
        focusExitView = focusExit;
        FrameLayout.LayoutParams feLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        feLp.gravity = Gravity.TOP | Gravity.END;
        feLp.setMargins(dp(12), dp(12), dp(12), 0);
        videoBox.addView(focusExit, feLp);
        col.addView(videoBox);

        // Content under the video.
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        content.setPadding(dp(16), dp(14), dp(16), dp(20));
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = tv(v.title, 22, TEXT, true);
        title.setMaxLines(3);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setLineSpacing(0, 1.15f);
        titleRow.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(titleRow);
        LinearLayout metaPills = new LinearLayout(this);
        metaPills.setOrientation(LinearLayout.HORIZONTAL);
        metaPills.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams mpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mpLp.topMargin = dp(12); mpLp.bottomMargin = dp(12);
        metaPills.setLayoutParams(mpLp);
        int resumeSecs = Math.max(resumePosMs, pendingResumeMs) / 1000;
        TextView statePill = metaPill(isDone(p, v) ? "الحالة: مكتمل ✓"
                : resumeSecs > 0
                        ? "●  الحالة: يُستأنف من " + fmtDur(resumeSecs)
                        : "الحالة: لسه ما خلصش", false);
        LinearLayout.LayoutParams stPLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stPLp.setMarginEnd(dp(8)); statePill.setLayoutParams(stPLp);
        metaPills.addView(statePill);
        metaPills.addView(metaPill("المدة  " + fmtDur(v.durationSecs), false));
        content.addView(metaPills);
        // v9.0: action circles row (download/save/share/favourite/
        // info) removed at Saad's request; every useful action now
        // lives inside أدوات المشاهدة below, nothing lost.
        Button resumePill = goldButton(resumePosMs > 0 || pendingResumeMs > 0
                ? "\u25B6  متابعة من حيث توقفت · "
                        + fmtDur(Math.max(resumePosMs, pendingResumeMs) / 1000)
                : "\u25B6  تشغيل");
        resumePill.setBackground(goldGradient(14));
        resumePill.setTextSize(16);
        LinearLayout.LayoutParams rpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        rpLp.bottomMargin = dp(14); resumePill.setLayoutParams(rpLp);
        resumePill.setOnClickListener(view -> {
            togglePlayPause();
            showControls(true);
        });
        content.addView(resumePill);
        // Channel row: avatar + name, tap opens the channel in-app.
        LinearLayout chanRow = new LinearLayout(this);
        chanRow.setOrientation(LinearLayout.HORIZONTAL);
        chanRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        chanRow.setGravity(Gravity.CENTER_VERTICAL);
        chanRow.setBackground(rounded(CARD, BORDER, 1, 18));
        chanRow.setElevation(dp(5));
        chanRow.setForeground(ripple());
        chanRow.setPadding(dp(16), dp(14), dp(16), dp(14));
        FrameLayout avatarBox = new FrameLayout(this);
        channelAvatarView = new ImageView(this);
        channelAvatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatarBox.addView(channelAvatarView, new FrameLayout.LayoutParams(
                dp(54), dp(54)));
        channelAvatarInitial = tv("", 17, BG, true);
        channelAvatarInitial.setGravity(Gravity.CENTER);
        channelAvatarInitial.setBackground(rounded(GOLD, GOLD, 0, 999));
        avatarBox.addView(channelAvatarInitial, new FrameLayout.LayoutParams(
                dp(54), dp(54)));
        clipRounded(avatarBox, 999);
        LinearLayout.LayoutParams avBoxLp = new LinearLayout.LayoutParams(dp(54), dp(54));
        avBoxLp.setMarginEnd(dp(14));
        chanRow.addView(avatarBox, avBoxLp);
        LinearLayout chanTexts = new LinearLayout(this);
        chanTexts.setOrientation(LinearLayout.VERTICAL);
        chanTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        channelNameLabel = tv("", 17, TEXT, true);
        channelNameLabel.setMaxLines(1);
        channelNameLabel.setEllipsize(TextUtils.TruncateAt.END);
        chanTexts.addView(channelNameLabel);
        chanTexts.addView(tv(p.title + " · فيديو " + v.position + " من "
                + p.videos.size(), 12, MUTED, false));
        LinearLayout.LayoutParams ctLp2 = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ctLp2.setMarginStart(dp(12));
        chanRow.addView(chanTexts, ctLp2);
        chanRow.addView(metaPill("افتح القناة", false));
        LinearLayout.LayoutParams chanLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        chanLp.bottomMargin = dp(14);
        chanRow.setLayoutParams(chanLp);
        chanRow.setOnClickListener(view -> openChannelInGreenTuber());
        chanRow.setOnLongClickListener(view -> { openChannel(); return true; });
        content.addView(chanRow);
        updateChannelRow();
        if (channelName.isEmpty() || channelId.isEmpty()) {
            fetchChannelInfoFallback(v.ytId, 0);
        }
        if (bgPlayOn) requestNotificationPermission();

        // v9.2 mockup tools: 17 non-duplicated tools, 5 per row,
        // gold-ring circle icons. Quality/speed/brightness/
        // captions/share/volume are ONLY on the video above.
        playerToolsOpen = true;
        LinearLayout chipRows = new LinearLayout(this);
        playerChipRows = chipRows;
        chipRows.setOrientation(LinearLayout.VERTICAL);
        chipRows.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        qualityBtn = null; speedBtn = null; captionsBtn = null;
        audioOnlyBtn = chipButton("صوت فقط");
        audioOnlyBtn.setOnClickListener(view -> toggleAudioOnly(p, v));
        loopBtn = chipButton("تكرار");
        loopBtn.setOnClickListener(view -> toggleLoop());
        noMusicBtn = chipButton("بدون موسيقى");
        noMusicBtn.setOnClickListener(view -> toggleNoMusic(p, v));
        surroundBtn = chipButton("محيطي");
        surroundBtn.setOnClickListener(view -> toggleSurround());
        focusBtn = chipButton("تركيز");
        focusBtn.setOnClickListener(view -> toggleFocus());
        drivingBtn = chipButton("قيادة");
        drivingBtn.setOnClickListener(view -> toggleDriving(p, v));
        bgPlayBtn = chipButton("تشغيل في الخلفية");
        bgPlayBtn.setOnClickListener(view -> {
            bgPlayOn = !bgPlayOn;
            prefs.edit().putBoolean("bgplay", bgPlayOn).apply();
            refreshToggleChips();
            if (bgPlayOn) requestNotificationPermission();
            Toast.makeText(this, bgPlayOn
                    ? "الصوت هيكمل لو خرجت من التطبيق أو قفلت الشاشة"
                    : "التشغيل في الخلفية وقف", Toast.LENGTH_LONG).show();
        });
        bookmarkBtn = chipButton("إشارة مرجعية");
        bookmarkBtn.setOnClickListener(view -> addBookmark(p, v));
        sleepBtn = chipButton(sleepLabel());
        sleepBtn.setOnClickListener(view -> showSleepPicker());
        videoDownloadBtn = chipButton(videoDownloadLabel(v));
        videoDownloadBtn.setOnClickListener(view -> onVideoDownloadTap(p, v));
        downloadBtn = chipButton(downloadLabel(v));
        downloadBtn.setOnClickListener(view -> onDownloadTap(p, v));
        autoPipBtn = chipButton("صورة داخل صورة");
        autoPipBtn.setOnClickListener(view -> {
            boolean on = !autoPipOn();
            prefs.edit().putBoolean("auto_pip", on).apply();
            refreshToggleChips(); updatePipParams();
            Toast.makeText(this, on
                    ? "لو خرجت والفيديو شغال هيكمل في نافذة صغيرة"
                    : "صورة في صورة التلقائية وقفت، الزرار اليدوي لسه شغال",
                    Toast.LENGTH_LONG).show();
        });
        Button downloadsBtn = chipButton("التنزيلات");
        downloadsBtn.setOnClickListener(view -> showDownloads());
        nightBtn = chipButton(nightOn ? "✓ وضع ليلي" : "وضع ليلي");
        nightBtn.setOnClickListener(view -> {
            nightOn = !nightOn;
            if (nightDim != null) nightDim.setVisibility(nightOn ? View.VISIBLE : View.GONE);
            nightBtn.setText(nightOn ? "✓ وضع ليلي" : "وضع ليلي");
            styleToolTile(nightBtn, nightOn);
            Toast.makeText(this, nightOn ? "الوضع الليلي شغال، إضاءة الفيديو أقل" : "الوضع الليلي وقف", Toast.LENGTH_SHORT).show();
        });
        final Button favChip = chipButton(prefs.getBoolean("fav_" + v.ytId, false)
                ? "✓ مفضلة" : "مفضلة");
        favChip.setOnClickListener(view -> {
            boolean on = !prefs.getBoolean("fav_" + v.ytId, false);
            prefs.edit().putBoolean("fav_" + v.ytId, on).apply();
            favChip.setText(on ? "✓ مفضلة" : "مفضلة");
            styleToolTile(favChip, on);
            Toast.makeText(this, on ? "اتضاف لمفضلتك" : "اتشال من المفضلة",
                    Toast.LENGTH_SHORT).show();
        });
        final Button saveChip = chipButton(isWatchLater(v)
                ? "✓ أكمل لاحقًا" : "حفظ لاحقًا");
        saveChip.setOnClickListener(view -> {
            toggleWatchLater(v);
            boolean on = isWatchLater(v);
            saveChip.setText(on ? "✓ أكمل لاحقًا" : "حفظ لاحقًا");
            styleToolTile(saveChip, on);
            if (watchLaterBtn != null) watchLaterBtn.setText(on
                    ? "✓ في أكمل لاحقًا" : "أكمل لاحقًا");
            Toast.makeText(this, on ? "اتحفظ في أكمل لاحقًا"
                    : "اتشال من أكمل لاحقًا", Toast.LENGTH_SHORT).show();
        });
        Button infoChip = chipButton("معلومات");
        infoChip.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle(v.title)
                .setMessage("القائمة: " + p.title
                        + "\nفيديو " + v.position + " من " + p.videos.size()
                        + "\nالمدة: " + fmtDur(v.durationSecs)
                        + (channelName.isEmpty() ? ""
                            : "\nالقناة: " + channelName)
                        + "\nالحالة: " + (isDone(p, v)
                            ? "خلصته" : "لسه ما خلصش"))
                .setPositiveButton("تمام", null).show());
        Button[][] toolTiles = {
                {audioOnlyBtn, loopBtn, noMusicBtn, surroundBtn, focusBtn},
                {drivingBtn, bgPlayBtn, bookmarkBtn, sleepBtn, videoDownloadBtn},
                {downloadBtn, autoPipBtn, nightBtn, downloadsBtn, favChip},
                {saveChip, infoChip}};
        String[][] toolIcons = {
                {"headphones", "refresh", "music", "volume", "target"},
                {"steering", "play", "bookmark", "moon", "download"},
                {"download", "cast", "moonstar", "archive", "heart"},
                {"clock", "info"}};
        for (int r = 0; r < toolTiles.length; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            for (int c = 0; c < 5; c++) {
                if (c < toolTiles[r].length)
                    row.addView(toolTile(toolTiles[r][c], toolIcons[r][c]),
                            tileLp(c == 0, 80));
                else
                    row.addView(new View(this), tileLp(false, 80));
            }
            chipRows.addView(row);
        }
        styleToolTile(nightBtn, nightOn);
        styleToolTile(favChip, prefs.getBoolean("fav_" + v.ytId, false));
        styleToolTile(saveChip, isWatchLater(v));
        LinearLayout toolsCard = new LinearLayout(this);
        toolsCard.setOrientation(LinearLayout.VERTICAL);
        toolsCard.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout toolsHead = new LinearLayout(this);
        toolsHead.setOrientation(LinearLayout.HORIZONTAL);
        toolsHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        toolsHead.setGravity(Gravity.CENTER_VERTICAL);
        toolsHead.addView(tv("أدوات الفيديو", 18, TEXT, true));
        View headLine = new View(this);
        headLine.setBackgroundColor(BORDER);
        headLine.setAlpha(0.55f);
        LinearLayout.LayoutParams hlLp = new LinearLayout.LayoutParams(
                0, Math.max(1, dp(1)), 1f);
        hlLp.setMarginStart(dp(12)); hlLp.setMarginEnd(dp(12));
        toolsHead.addView(headLine, hlLp);
        toolsHead.addView(tv("17 أداة", 13, MUTED, false));
        LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        thLp.bottomMargin = dp(12);
        toolsHead.setLayoutParams(thLp);
        toolsHead.setClickable(true); toolsHead.setForeground(ripple());
        toolsHead.setContentDescription("أدوات المشاهدة، دوس عشان تفتحها وتقفلها");
        toolsHead.setOnClickListener(view -> {
            playerToolsOpen = !playerToolsOpen;
            chipRows.setVisibility(playerToolsOpen ? View.VISIBLE : View.GONE);
        });
        toolsCard.addView(toolsHead);
        chipRows.setVisibility(View.VISIBLE);
        toolsCard.addView(chipRows);
        content.addView(toolsCard);
        refreshToggleChips();

        // v9.1 mockup tabs: الملخص / الإشارات المرجعية / الملاحظات
        // with a gold underline on the selected tab.
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams tabLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabLp.bottomMargin = dp(14); tabRow.setLayoutParams(tabLp);
        String[] tabLabels = {"الملخص", "الإشارات المرجعية", "الملاحظات"};
        final LinearLayout[] tabBodies = new LinearLayout[3];
        final TextView[] tabBtns = new TextView[3];
        final View[] tabLines = new View[3];
        for (int i = 0; i < 3; i++) {
            final int ti = i;
            LinearLayout tabCol = new LinearLayout(this);
            tabCol.setOrientation(LinearLayout.VERTICAL);
            tabCol.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            tabCol.setGravity(Gravity.CENTER_HORIZONTAL);
            tabCol.setClickable(true); tabCol.setForeground(ripple());
            tabCol.setContentDescription(tabLabels[i]);
            TextView tb = tv(tabLabels[i], 15.5f,
                    playerTab == i ? GOLD : MUTED, playerTab == i);
            tb.setGravity(Gravity.CENTER);
            tb.setMaxLines(1);
            tb.setEllipsize(TextUtils.TruncateAt.END);
            tb.setPadding(dp(4), dp(8), dp(4), dp(8));
            tabBtns[i] = tb;
            tabCol.addView(tb, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            View line = new View(this);
            line.setBackgroundColor(playerTab == i ? GOLD : BORDER);
            line.setAlpha(playerTab == i ? 1f : 0.35f);
            tabLines[i] = line;
            tabCol.addView(line, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    playerTab == i ? dp(3) : Math.max(1, dp(1))));
            tabCol.setOnClickListener(view -> {
                playerTab = ti;
                for (int j = 0; j < 3; j++) {
                    tabBtns[j].setTextColor(j == ti ? GOLD : MUTED);
                    tabBtns[j].setTypeface(j == ti
                            ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    tabLines[j].setBackgroundColor(j == ti ? GOLD : BORDER);
                    tabLines[j].setAlpha(j == ti ? 1f : 0.35f);
                    tabLines[j].setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            j == ti ? dp(3) : Math.max(1, dp(1))));
                    if (tabBodies[j] != null)
                        tabBodies[j].setVisibility(j == ti ? View.VISIBLE : View.GONE);
                }
            });
            tabRow.addView(tabCol, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout body = new LinearLayout(this);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            body.setVisibility(playerTab == i ? View.VISIBLE : View.GONE);
            tabBodies[i] = body;
        }
        content.addView(tabRow);

        // Secondary actions: summary + prev/next.
        LinearLayout secondary = new LinearLayout(this);
        secondary.setOrientation(LinearLayout.HORIZONTAL);
        secondary.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        summaryBtn = chipButton("تلخيص الفيديو");
        summaryBtn.setBackground(goldGradient(999));
        summaryBtn.setTextColor(ON_GOLD);
        summaryBtn.setTypeface(Typeface.DEFAULT_BOLD);
        summaryBtn.setOnClickListener(view -> summarizeVideo(v));
        secondary.addView(summaryBtn, rowLp(true));
        Button prevBtn = chipButton("\u2039  السابق");
        prevBtn.setOnClickListener(view -> stepVideo(p, v, -1));
        secondary.addView(prevBtn, rowLp(false));
        Button nextBtn = chipButton("التالي  \u203A");
        nextBtn.setOnClickListener(view -> stepVideo(p, v, 1));
        secondary.addView(nextBtn, rowLp(false));
        Button readingBtn = chipButton("وضع القراءة");
        readingBtn.setOnClickListener(view -> showReading(p, v));
        secondary.addView(readingBtn, rowLp(false));
        LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        secLp.bottomMargin = dp(18);
        secondary.setLayoutParams(secLp);
        tabBodies[0].addView(secondary);
        audioSummaryBtn = chipButton("\uD83D\uDD0A  اسمع الملخص صوتيًا");
        audioSummaryBtn.setTextSize(15);
        LinearLayout.LayoutParams asLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        asLp.bottomMargin = dp(14);
        audioSummaryBtn.setLayoutParams(asLp);
        audioSummaryBtn.setOnClickListener(view -> toggleAudioSummary(v));
        tabBodies[0].addView(audioSummaryBtn);
        content.addView(tabBodies[0]);

        downloadBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        downloadBar.setMax(100); downloadBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams dbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        dbLp.bottomMargin = dp(14); downloadBar.setLayoutParams(dbLp);
        tabBodies[0].addView(downloadBar);
        LinearLayout bmCard = designedCard();
        bmCard.addView(cardHeader("flag", "علاماتي المرجعية",
                "الحتت المهمة اللي علمت عليها"));
        bookmarkList = new LinearLayout(this);
        bookmarkList.setOrientation(LinearLayout.VERTICAL);
        bookmarkList.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bmCard.addView(bookmarkList);
        Button allBmBtn = goldButton("كل علاماتي المحفوظة");
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        abLp.topMargin = dp(12); allBmBtn.setLayoutParams(abLp);
        allBmBtn.setOnClickListener(view -> showBookmarksPage());
        bmCard.addView(allBmBtn);
        tabBodies[1].addView(bmCard);
        content.addView(tabBodies[1]);
        refreshBookmarks(p, v);
        LinearLayout noteCard = designedCard();
        noteCard.addView(cardHeader("pencil", "ملاحظتي على الفيديو",
                "اكتب اللي فهمته عشان يثبت"));
        tabBodies[2].addView(noteCard);
        content.addView(tabBodies[2]);
        final EditText noteInput = new EditText(this);
        noteInput.setHint("اكتب ملاحظتك هنا…");
        noteInput.setText(noteOf(v));
        noteInput.setTextSize(16); noteInput.setTextColor(TEXT);
        noteInput.setHintTextColor(MUTED);
        noteInput.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        noteInput.setGravity(Gravity.TOP | Gravity.START);
        noteInput.setMinLines(2);
        noteInput.setBackground(rounded(CARD, BORDER, 1, 16));
        noteInput.setPadding(dp(16), dp(12), dp(16), dp(12));
        noteCard.addView(noteInput);
        Button noteSave = chipButton("احفظ الملاحظة");
        noteSave.setBackground(goldGradient(999));
        noteSave.setTextColor(ON_GOLD);
        noteSave.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams nsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        nsLp.topMargin = dp(12); nsLp.bottomMargin = dp(2);
        noteSave.setLayoutParams(nsLp);
        noteSave.setOnClickListener(view -> {
            prefs.edit().putString("note_" + v.ytId,
                    noteInput.getText().toString().trim()).apply();
            Toast.makeText(this, "اتحفظت ملاحظتك", Toast.LENGTH_SHORT).show();
        });
        noteCard.addView(noteSave);
        // v7.8 "قد يعجبك أيضًا": next videos from the same playlist.
        LinearLayout relHead = new LinearLayout(this);
        relHead.setOrientation(LinearLayout.HORIZONTAL);
        relHead.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        relHead.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rhLp.topMargin = dp(6); rhLp.bottomMargin = dp(10);
        relHead.setLayoutParams(rhLp);
        relHead.addView(tv("قد يعجبك أيضًا", 19, TEXT, true),
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView relAll = tv("عرض الكل \u2039", 14, GOLD, true);
        relAll.setPadding(dp(10), dp(6), dp(10), dp(6));
        relAll.setClickable(true); relAll.setForeground(ripple());
        relAll.setOnClickListener(view -> showPlaylist(p));
        relHead.addView(relAll);
        content.addView(relHead);
        LinearLayout relRow = new LinearLayout(this);
        relRow.setOrientation(LinearLayout.HORIZONTAL);
        relRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        int relShown = 0;
        int curIdx = Math.max(0, p.videos.indexOf(v));
        for (int k = 1; k <= p.videos.size() && relShown < 8; k++) {
            final Video rv = p.videos.get((curIdx + k) % p.videos.size());
            if (rv == v) continue;
            relShown++;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            card.setClickable(true); card.setForeground(ripple());
            card.setContentDescription(rv.title);
            FrameLayout rThumbBox = new FrameLayout(this);
            clipRounded(rThumbBox, 14);
            ImageView rThumb = new ImageView(this);
            rThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            rThumbBox.addView(rThumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            loadThumb(rThumb, rv.ytId);
            TextView rBadge = new TextView(this);
            rBadge.setText(fmtDur(rv.durationSecs));
            rBadge.setTextSize(11); rBadge.setTextColor(Color.WHITE);
            rBadge.setTypeface(Typeface.DEFAULT_BOLD);
            rBadge.setIncludeFontPadding(false);
            rBadge.setBackground(rounded(Color.argb(200, 15, 8, 3),
                    Color.TRANSPARENT, 0, 7));
            rBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
            FrameLayout.LayoutParams rbLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rbLp.gravity = Gravity.BOTTOM | Gravity.START;
            rbLp.setMargins(dp(5), 0, 0, dp(5));
            rThumbBox.addView(rBadge, rbLp);
            card.addView(rThumbBox, new LinearLayout.LayoutParams(dp(152), dp(86)));
            TextView rTitle = tv(rv.title, 13.5f, TEXT, true);
            rTitle.setMaxLines(2);
            rTitle.setEllipsize(TextUtils.TruncateAt.END);
            rTitle.setPadding(0, dp(7), 0, dp(2));
            card.addView(rTitle);
            card.addView(tv("فيديو " + rv.position + " · "
                    + fmtDur(rv.durationSecs), 12, MUTED, false));
            card.setOnClickListener(view -> showPlayer(p, rv));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(dp(152),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.setMarginEnd(dp(12));
            relRow.addView(card, cardLp);
        }
        HorizontalScrollView relScroll = new HorizontalScrollView(this);
        relScroll.setHorizontalScrollBarEnabled(false);
        relScroll.addView(relRow);
        LinearLayout.LayoutParams rsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rsLp.bottomMargin = dp(18);
        relScroll.setLayoutParams(rsLp);
        content.addView(relScroll);
        Button doneBtn = goldButton(isDone(p, v) ? "\u2713 خلصته قبل كده" : "\u2713  خلصت الفيديو ده");
        doneBtn.setBackground(goldGradient(18));
        doneBtn.setTextSize(17);
        doneBtn.setElevation(dp(4));
        doneBtn.setOnClickListener(view -> {
            checkHaptic(view);
            setDone(p, v, true);
            Toast.makeText(this, "برافو عليك، اتعلّم عليه إنه خلص", Toast.LENGTH_SHORT).show();
            showPlaylist(p);
        });
        content.addView(doneBtn);
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        brLp.topMargin = dp(10); bottomRow.setLayoutParams(brLp);
        final Button laterBtn = chipButton(isWatchLater(v)
                ? "\u2713 في أكمل لاحقًا" : "أكمل لاحقًا");
        watchLaterBtn = laterBtn;
        laterBtn.setTextColor(GOLD);
        laterBtn.setOnClickListener(view -> {
            toggleWatchLater(v);
            laterBtn.setText(isWatchLater(v) ? "\u2713 في أكمل لاحقًا" : "أكمل لاحقًا");
        });
        bottomRow.addView(laterBtn, rowLp(true));
        Button gt = chipButton("افتح في GreenTuber");
        gt.setTextColor(GOLD);
        gt.setOnClickListener(view -> openGreenTuber(v));
        bottomRow.addView(gt, rowLp(false));
        content.addView(bottomRow);

        ScrollView contentScroll = new ScrollView(this);
        contentScroll.setBackgroundColor(BG);
        contentScroll.addView(content);
        playerContentScroll = contentScroll;
        col.addView(contentScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        rootFrame.removeAllViews();
        rootFrame.addView(col, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        buildDrivingOverlay(p, v);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        playerActive = true;
        playPauseBtn.setOnClickListener(view -> togglePlayPause());
        // v8.7 swipe gestures on the video, taps preserved:
        // horizontal swipe = seek preview then jump on release.
        // v9.3 style 3: vertical swipe LEFT half = volume (left
        // rail), RIGHT half = brightness (right rail).
        final float[] gDown = new float[2];
        final int[] gMode = {0}; // 0 tap, 1 seek, 2 volume, 3 brightness
        final float[] gStart = new float[2]; // volume frac, brightness
        final int[] gSeekMs = {0};
        View.OnTouchListener tapHandler = (view, event) -> {
            int w = Math.max(videoBox.getWidth(), 1);
            int h = Math.max(videoBox.getHeight(), 1);
            if (controlsLocked) return true;
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                gDown[0] = event.getX(); gDown[1] = event.getY();
                gMode[0] = 0; gSeekMs[0] = 0;
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                float dx = event.getX() - gDown[0];
                float dy = event.getY() - gDown[1];
                if (gMode[0] == 0
                        && Math.max(Math.abs(dx), Math.abs(dy)) > dp(24)) {
                    if (pendingSingleTap != null) {
                        mainHandler.removeCallbacks(pendingSingleTap);
                        pendingSingleTap = null;
                    }
                    lastTapAt = 0;
                    if (Math.abs(dx) > Math.abs(dy)) {
                        gMode[0] = 1;
                    } else if (gDown[0] < w / 2f) {
                        gMode[0] = 2;
                        try {
                            android.media.AudioManager am =
                                    (android.media.AudioManager)
                                    getSystemService(Context.AUDIO_SERVICE);
                            int max = am.getStreamMaxVolume(
                                    android.media.AudioManager.STREAM_MUSIC);
                            gStart[0] = max <= 0 ? 0.5f
                                    : am.getStreamVolume(
                                            android.media.AudioManager
                                                    .STREAM_MUSIC)
                                            / (float) max;
                        } catch (Exception ignored) { gStart[0] = 0.5f; }
                    } else {
                        gMode[0] = 3;
                        gStart[1] = brightLevel;
                    }
                }
                if (gMode[0] == 1) {
                    int delta = (int) (dx / w * 90000);
                    delta = Math.max(-120000, Math.min(120000, delta));
                    gSeekMs[0] = delta;
                    int target = Math.max(0, currentPosMs() + delta);
                    if (seekIndicator != null) {
                        seekIndicator.setText((delta >= 0 ? "⏩ +" : "⏪ ")
                                + (delta / 1000) + " ث · "
                                + fmtDur(target / 1000));
                        seekIndicator.setVisibility(View.VISIBLE);
                    }
                } else if (gMode[0] == 2) {
                    float frac = Math.max(0f, Math.min(1f,
                            gStart[0] - dy / h));
                    try {
                        android.media.AudioManager am =
                                (android.media.AudioManager)
                                getSystemService(Context.AUDIO_SERVICE);
                        int max = am.getStreamMaxVolume(
                                android.media.AudioManager.STREAM_MUSIC);
                        am.setStreamVolume(
                                android.media.AudioManager.STREAM_MUSIC,
                                Math.round(frac * max), 0);
                    } catch (Exception ignored) {}
                    if (seekIndicator != null) {
                        seekIndicator.setText("🔊 الصوت "
                                + Math.round(frac * 100) + "%");
                        seekIndicator.setVisibility(View.VISIBLE);
                    }
                    syncSideSliders();
                } else if (gMode[0] == 3) {
                    float val = Math.max(0.15f, Math.min(1f,
                            gStart[1] - dy / h));
                    brightLevel = val;
                    prefs.edit().putFloat("video_brightness", val).apply();
                    if (nightDim != null) {
                        nightDim.setAlpha((1f - val) * 0.8f);
                        nightDim.setVisibility(val < 0.98f || nightOn
                                ? View.VISIBLE : View.GONE);
                    }
                    syncSideSliders();
                    if (seekIndicator != null) {
                        seekIndicator.setText("☀ السطوع "
                                + Math.round(val * 100) + "%");
                        seekIndicator.setVisibility(View.VISIBLE);
                    }
                }
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP
                    || event.getAction() == MotionEvent.ACTION_CANCEL) {
                if (gMode[0] != 0) {
                    if (gMode[0] == 1
                            && event.getAction() == MotionEvent.ACTION_UP
                            && Math.abs(gSeekMs[0]) >= 1000) {
                        seekBy(gSeekMs[0]);
                    } else if (seekIndicator != null) {
                        mainHandler.postDelayed(() -> {
                            if (seekIndicator != null)
                                seekIndicator.setVisibility(View.GONE);
                        }, 600);
                    }
                    gMode[0] = 0;
                    return true;
                }
                if (event.getAction() != MotionEvent.ACTION_UP) return true;
                long now = System.currentTimeMillis();
                float x = event.getX();
                if (now - lastTapAt < 300) {
                    // Double tap: left third back, right third forward.
                    lastTapAt = 0;
                    if (pendingSingleTap != null) {
                        mainHandler.removeCallbacks(pendingSingleTap);
                        pendingSingleTap = null;
                    }
                    if (x < w / 3f) seekBy(-10000);
                    else if (x > w * 2f / 3f) seekBy(10000);
                    else togglePlayPause();
                } else {
                    lastTapAt = now;
                    pendingSingleTap = () -> { pendingSingleTap = null; if (focusOn) toggleFocus(); else toggleControlsOverlay(); };
                    mainHandler.postDelayed(pendingSingleTap, 300);
                }
                return true;
            }
            return true;
        };
        videoView.setOnTouchListener(tapHandler);
        videoBox.setOnTouchListener(tapHandler);
        if (captionsOn) loadCaptions(v);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && videoView != null && videoView.getDuration() > 0) {
                    timeLabel.setText(fmtDur(progress / 1000) + " / "
                            + fmtDur(videoView.getDuration() / 1000));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { seekTracking = true; }
            @Override public void onStopTrackingTouch(SeekBar sb) {
                seekTracking = false;
                userSeekedToStart = sb.getProgress() < 5000;
                if (audioOnlyOn && audioMp != null && audioPrepared) {
                    try { audioMp.seekTo(sb.getProgress()); }
                    catch (Exception ignored) {}
                } else if (videoView != null) {
                    pendingResumeMs = 0; pendingResumeVideoId = "";
                    videoView.seekTo(sb.getProgress());
                    if (noMusicOn) startVocalPlayer(sb.getProgress());
                }
            }
        });
        videoView.setOnInfoListener((mp, what, extra) -> {
            if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) {
                spinner.setVisibility(View.VISIBLE);
            } else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END
                    || what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                spinner.setVisibility(View.GONE);
                status.setVisibility(View.GONE);
            }
            return true;
        });
        videoView.setOnPreparedListener(mp -> {
          try {
            nativeMp = mp;
            try {
                mp.setOnSeekCompleteListener(mpx -> {
                    if (pendingResumeMs > 0 && currentVideo == v) {
                        verifyResumeSeek(pendingResumeAttempt);
                    }
                });
            } catch (Exception ignored) {}
            try {
                mp.setWakeMode(this, PowerManager.SCREEN_BRIGHT_WAKE_LOCK);
                mp.setScreenOnWhilePlaying(true);
            } catch (Exception ignored) {}
            if (noMusicOn) {
                if (vocalDecodeActive) {
                    // v3.0: decode path owns sound; a fresh session
                    // (quality switch) must start muted or both play.
                    try { mp.setVolume(0f, 0f); } catch (Exception ignored) {}
                } else {
                    // New session (quality switch etc.): keep sound on
                    // with voice equalizer until decode path proves audible.
                    try { mp.setVolume(1f, 1f); } catch (Exception ignored) {}
                    if (vocalPlayer == null) applyVocalEq();
                }
            }
            applySpeed();
            if (surroundOn) applySurround();
            try { mp.setLooping(loopOn); } catch (Exception ignored) {}
            spinner.setVisibility(View.GONE);
            status.setVisibility(View.GONE);
            seekBar.setMax(videoView.getDuration());
            boolean resuming = resumePosMs > 0;
            if (resuming) {
                final int target = resumePosMs;
                resumePosMs = 0;
                // Exact resume (v2.6): stay paused until the seek
                // lands within ~1s of the saved place, then start.
                // Starting immediately let buffering carry playback
                // ahead of the stopped moment ("يجري شوية").
                seekWithRetry(target, 0);
                if (resumeFromSaved) {
                    resumeFromSaved = false;
                    Toast.makeText(this, "كملنا من مكان ما وقفت",
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                videoView.start();
            }
            playPauseBtn.setText("\u275A\u275A");
            showControls(true);
            updatePipParams();
            fireTracking(trackingPlaybackUrl, 0);
            scheduleProgressTick(p, v);
          } catch (Exception e) {
            try { showWebPlayer(p, v); } catch (Exception ignored) {}
          }
        });
        videoView.setOnCompletionListener(mp -> {
            playPauseBtn.setText("\u25B6");
            // Only a real finish clears the saved place; a spurious
            // completion near the start must not delete it.
            try {
                int dur = mp.getDuration();
                int pos = mp.getCurrentPosition();
                if (dur <= 0 || pos >= dur - 15000) {
                    prefs.edit().remove("pos_" + v.ytId).commit();
                    pendingResumeMs = 0; pendingResumeVideoId = "";
                }
            } catch (Exception ignored) {}
            stopVocalPlayer();
        });
        videoView.setOnErrorListener((mp, what, extra) -> {
          try {
            if (offlinePlaying && playerActive && currentVideo == v) {
                Toast.makeText(this, "الملف المتنزّل ما اشتغلش، "
                        + "ممكن يكون ناقص، احذفه ونزّله تاني",
                        Toast.LENGTH_LONG).show();
                return true;
            }
            if (playerActive && currentVideo == v) {
                // Try the next candidate stream (different quality/client)
                // before giving up to the web player.
                streamCandidateIdx++;
                if (streamCandidateIdx < streamCandidates.size()) {
                    // v3.7: re-preparing the next candidate must
                    // seek back to where he was (or the pending
                    // resume target), not restart from 0: onPrepared
                    // consumes resumePosMs, so refill it here.
                    int keepPos = pendingResumeMs > 0
                            ? pendingResumeMs : currentPosMs();
                    if (keepPos > 5000) resumePosMs = keepPos;
                    status.setVisibility(View.VISIBLE);
                    status.setText("بنحاول بجودة تانية...");
                    spinner.setVisibility(View.VISIBLE);
                    setStreamUri(streamCandidates.get(streamCandidateIdx));
                    videoView.requestFocus();
                } else {
                    Toast.makeText(this, "المشغل الداخلي ما نفعش (" + lastExtractError
                            + ")، بنفتح بالطريقة التانية", Toast.LENGTH_LONG).show();
                    showWebPlayer(p, v);
                }
            }
          } catch (Exception e) {
            try { showWebPlayer(p, v); } catch (Exception ignored) {}
          }
            return true;
        });

        if (offlinePath != null) {
            status.setText("بنشتغل من التنزيل، من غير نت");
            videoView.setVideoPath(offlinePath);
            videoView.requestFocus();
            updatePipParams();
            return;
        }
        netPool.execute(() -> {
          try {
            final List<String> candidates = extractStreamCandidates(v.ytId);
            mainHandler.post(() -> {
              try {
                if (!playerActive || currentVideo != v || videoView == null) return;
                if (candidates.isEmpty()) {
                    Toast.makeText(this, "المشغل الداخلي ما نفعش (" + lastExtractError
                            + ")، بنفتح بالطريقة التانية", Toast.LENGTH_LONG).show();
                    showWebPlayer(p, v);
                } else {
                    streamCandidates = candidates;
                    streamCandidateIdx = 0;
                    if (qualityBtn != null && currentQuality > 0) {
                        qualityBtn.setText("الجودة\n" + currentQuality + "p");
                        syncOverlayQualitySpeed();
                    }
                    status.setText("بيحمّل...");
                    setStreamUri(candidates.get(0));
                    videoView.requestFocus();
                }
              } catch (Exception e) {
                try {
                    Toast.makeText(this, "المشغل الداخلي ما نفعش، بنفتح بالطريقة التانية",
                            Toast.LENGTH_LONG).show();
                    showWebPlayer(p, v);
                } catch (Exception ignored) {}
              }
            });
          } catch (Exception e) {
            mainHandler.post(() -> {
                if (playerActive && currentVideo == v) {
                    try { showWebPlayer(p, v); } catch (Exception ignored) {}
                }
            });
          }
        });
    }

    void scheduleProgressTick(final Playlist p, final Video v) {
        mainHandler.postDelayed(() -> {
            if (!playerActive || currentVideo != v || videoView == null) return;
            try {
                int pos = currentPosMs();
                int durMs = currentDurMs();
                if (!seekTracking && durMs > 0) {
                    seekBar.setMax(durMs);
                    seekBar.setProgress(pos);
                    timeLabel.setText(fmtDur(pos / 1000) + " / " + fmtDur(durMs / 1000));
                }
                if (captionsOn) updateCaption(pos);
                // Total watch time: add real elapsed time while playing.
                long nowTick = System.currentTimeMillis();
                if (isCurrentlyPlaying() && lastWatchTickAt > 0) {
                    long delta = nowTick - lastWatchTickAt;
                    if (delta > 0 && delta <= 2500)
                        prefs.edit().putLong("total_watch_ms",
                                totalWatchMs() + delta)
                                .putLong("watch_ms_" + monthKey(),
                                        prefs.getLong("watch_ms_" + monthKey(), 0) + delta)
                                .apply();
                }
                lastWatchTickAt = nowTick;
                // Alert 1 minute before the video ends.
                if (prefs.getBoolean("end_alert_on", true) && isCurrentlyPlaying()
                        && durMs > 70000) {
                    int remainMs = durMs - pos;
                    if (remainMs <= 60000 && remainMs > 45000
                            && !v.ytId.equals(endAlertShownFor)) {
                        endAlertShownFor = v.ytId;
                        Toast.makeText(this, "فاضل دقيقة واحدة والفيديو يخلص",
                                Toast.LENGTH_LONG).show();
                        try {
                            android.os.Vibrator vib = (android.os.Vibrator)
                                    getSystemService(VIBRATOR_SERVICE);
                            if (vib != null) vib.vibrate(
                                    android.os.VibrationEffect.createOneShot(250,
                                    android.os.VibrationEffect.DEFAULT_AMPLITUDE));
                        } catch (Exception ignored) {}
                    }
                }
                // Save ~every 1s playing or paused (guarded by
                // pending-resume / near-zero rules), so pausing
                // then leaving/killing the app keeps the exact place.
                if (System.currentTimeMillis() - lastPosSavedAt > 900) {
                    lastPosSavedAt = System.currentTimeMillis();
                    saveCurrentPosition();
                }
                if (isCurrentlyPlaying()
                        && System.currentTimeMillis() - lastWatchtimeSent > 30000) {
                    lastWatchtimeSent = System.currentTimeMillis();
                    fireTracking(trackingWatchtimeUrl, pos / 1000);
                }
            } catch (Exception ignored) {}
            scheduleProgressTick(p, v);
        }, captionsOn ? 400 : 1000);
    }

    // ---------- YouTube-style controls (v2.1) ----------
    Button smallDarkButton(String text) {
        Button b = darkButton(text);
        b.setTextSize(14);
        return b;
    }
    LinearLayout.LayoutParams chipLp(boolean first) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        if (!first) lp.setMarginStart(dp(8));
        return lp;
    }
    LinearLayout.LayoutParams rowLp(boolean first) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        if (!first) lp.setMarginStart(dp(6));
        lp.bottomMargin = dp(10);
        return lp;
    }
    String speedLabel() {
        return "السرعة\n" + speedNum() + "x";
    }
    void togglePlayPause() {
        if (audioOnlyOn && audioMp != null && audioPrepared) {
            try {
                if (audioMp.isPlaying()) {
                    userPaused = true;
                    saveCurrentPosition();
                    audioMp.pause();
                    showControls(false);
                    if (playPauseBtn != null) playPauseBtn.setText("\u25B6");
                } else {
                    userPaused = false;
                    audioMp.start();
                    showControls(true);
                    if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
                }
            } catch (Exception ignored) {}
            return;
        }
        if (videoView == null) return;
        try {
            if (!videoView.isPlaying() && pendingResumeMs > 0
                    && currentVideo != null
                    && currentVideo.ytId.equals(pendingResumeVideoId)
                    && Math.abs(videoView.getCurrentPosition()
                            - pendingResumeMs) > 1000) {
                // Resume seek never landed: retry it paused-first
                // instead of playing from the beginning.
                userPaused = false;
                seekWithRetry(pendingResumeMs, 0);
                return;
            }
            if (videoView.isPlaying()) {
                userPaused = true;
                saveCurrentPosition();
                videoView.pause();
                showControls(false);
                if (playPauseBtn != null) playPauseBtn.setText("\u25B6");
                if (vocalPlayer != null) vocalPlayer.setPaused(true);
            } else {
                userPaused = false;
                videoView.start();
                showControls(true);
                if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
                if (vocalPlayer != null) vocalPlayer.setPaused(false);
            }
        } catch (Exception ignored) {}
    }
    void seekBy(int deltaMs) {
        if (videoView == null && !audioOnlyOn) return;
        try {
            int dur = currentDurMs();
            int pos = currentPosMs();
            int target = Math.max(0, pos + deltaMs);
            userSeekedToStart = target < 5000;
            if (dur > 0) target = Math.min(target, Math.max(0, dur - 500));
            if (audioOnlyOn && audioMp != null && audioPrepared) {
                audioMp.seekTo(target);
            } else if (videoView != null) {
                videoView.seekTo(target);
            }
            if (seekBar != null && dur > 0) {
                seekBar.setMax(dur); seekBar.setProgress(target);
            }
            if (timeLabel != null && dur > 0) {
                timeLabel.setText(fmtDur(target / 1000) + " / " + fmtDur(dur / 1000));
            }
            if (noMusicOn && vocalPlayer != null) startVocalPlayer(target);
            int secs = Math.max(1, Math.abs(deltaMs) / 1000);
            showSeekIndicator(deltaMs < 0
                    ? "\u21BA  " + secs + " ثانية"
                    : secs + " ثانية  \u21BB");
        } catch (Exception ignored) {}
    }
    void showSeekIndicator(String text) {
        if (seekIndicator == null) return;
        seekIndicator.setText(text);
        seekIndicator.setVisibility(View.VISIBLE);
        mainHandler.postDelayed(() -> {
            if (seekIndicator != null) seekIndicator.setVisibility(View.GONE);
        }, 700);
    }
    void showSpeedPicker() {
        final float[] speeds = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f};
        String[] items = new String[speeds.length];
        int checked = 2;
        for (int i = 0; i < speeds.length; i++) {
            float sp = speeds[i];
            String num = sp == (int) sp ? String.valueOf((int) sp)
                    : String.valueOf(sp).replaceAll("0+$", "").replaceAll("\\.$", "");
            items[i] = num + "x" + (sp == playbackSpeed ? "  ✓" : "");
            if (sp == playbackSpeed) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle("سرعة التشغيل")
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    dialog.dismiss();
                    playbackSpeed = speeds[which];
                    prefs.edit().putFloat("speed", playbackSpeed).apply();
                    if (speedBtn != null) speedBtn.setText(speedLabel());
                    syncOverlayQualitySpeed();
                    applySpeed();
                    if (playbackSpeed != 1f && noMusicOn && vocalPlayer != null) {
                        // Decode path cannot track speed; EQ path keeps
                        // sound audible and in sync.
                        fallbackNoMusic();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
    void applySpeed() {
        if (audioOnlyOn && audioMp != null && audioPrepared) {
            try {
                boolean wasPlaying = audioMp.isPlaying();
                audioMp.setPlaybackParams(
                        new PlaybackParams().setSpeed(playbackSpeed));
                if (!wasPlaying && userPaused) {
                    audioMp.pause();
                    if (playPauseBtn != null) playPauseBtn.setText("\u25B6");
                }
            } catch (Exception ignored) {}
            return;
        }
        if (nativeMp == null) return;
        try {
            boolean wasPlaying = videoView != null && videoView.isPlaying();
            nativeMp.setPlaybackParams(
                    new PlaybackParams().setSpeed(playbackSpeed));
            if (!wasPlaying && userPaused && videoView != null) {
                videoView.pause();
                if (playPauseBtn != null) playPauseBtn.setText("\u25B6");
            }
        } catch (Exception e) {
            Toast.makeText(this, "السرعة دي ما نفعتش في الفيديو ده",
                    Toast.LENGTH_SHORT).show();
        }
    }
    void toggleLoop() {
        loopOn = !loopOn;
        prefs.edit().putBoolean("loop", loopOn).apply();
        refreshToggleChips();
        if (nativeMp != null) {
            try { nativeMp.setLooping(loopOn); } catch (Exception ignored) {}
        }
        if (audioMp != null) {
            try { audioMp.setLooping(loopOn); } catch (Exception ignored) {}
        }
        Toast.makeText(this, loopOn ? "التكرار شغال" : "التكرار وقف",
                Toast.LENGTH_SHORT).show();
    }
    void stepVideo(final Playlist p, final Video v, int dir) {
        int idx = p.videos.indexOf(v);
        int target = idx + dir;
        if (idx < 0 || target < 0 || target >= p.videos.size()) {
            Toast.makeText(this, dir > 0 ? "ده آخر فيديو في القائمة"
                    : "ده أول فيديو في القائمة", Toast.LENGTH_SHORT).show();
            return;
        }
        exitFullscreenLayout();
        showPlayer(p, p.videos.get(target));
    }
    void toggleCaptions(final Video v) {
        captionsOn = !captionsOn;
        prefs.edit().putBoolean("captions", captionsOn).apply();
        refreshToggleChips();
        if (!captionsOn) {
            if (captionLabel != null) captionLabel.setVisibility(View.GONE);
            return;
        }
        if (!captionTexts.isEmpty()) return;
        loadCaptions(v);
    }
    void loadCaptions(final Video v) {
        if (captionsLoading || !captionTexts.isEmpty()) return;
        captionsLoading = true;
        Toast.makeText(this, "بنجيب الترجمة...", Toast.LENGTH_SHORT).show();
        netPool.execute(() -> {
            Object[] result = null;
            try { result = fetchCaptionCues(v.ytId); }
            catch (Exception ignored) {}
            final Object[] res = result;
            mainHandler.post(() -> {
                captionsLoading = false;
                if (currentVideo != v) return;
                if (res == null) {
                    captionsOn = false;
                    prefs.edit().putBoolean("captions", false).apply();
                    refreshToggleChips();
                    Toast.makeText(this, "الفيديو ده مالوش ترجمة جاهزة",
                            Toast.LENGTH_LONG).show();
                } else {
                    @SuppressWarnings("unchecked")
                    List<long[]> times = (List<long[]>) res[0];
                    @SuppressWarnings("unchecked")
                    List<String> texts = (List<String>) res[1];
                    captionTimes = times;
                    captionTexts = texts;
                    if (captionsOn && videoView != null) {
                        updateCaption(videoView.getCurrentPosition());
                    }
                }
            });
        });
    }
    void updateCaption(int posMs) {
        if (captionLabel == null || captionTexts.isEmpty()) return;
        String found = null;
        // Cues are chronological; linear scan is fine at 400ms ticks
        // for typical cue counts, break once past the position.
        for (int i = 0; i < captionTimes.size(); i++) {
            long[] t = captionTimes.get(i);
            if (posMs >= t[0] && posMs <= t[1]) { found = captionTexts.get(i); break; }
            if (t[0] > posMs) break;
        }
        if (found == null) {
            captionLabel.setVisibility(View.GONE);
        } else {
            if (!found.equals(captionLabel.getText().toString())) {
                captionLabel.setText(found);
            }
            captionLabel.setVisibility(View.VISIBLE);
        }
    }
    // Fullscreen resizes videoBox IN PLACE and hides the rest of the
    // column. It must never reparent videoBox: removing it destroys
    // the SurfaceView and VideoView restarts playback from 0.
    void guardPositionAfterResize(final int savedPos, final boolean wasPlaying) {
        mainHandler.postDelayed(() -> {
            try {
                if (!playerActive || videoView == null) return;
                int pos = videoView.getCurrentPosition();
                if (savedPos > 5000 && pos < savedPos - 3000) {
                    videoView.seekTo(savedPos);
                }
                if (wasPlaying && !videoView.isPlaying() && !userPaused) {
                    videoView.start();
                    if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
                }
            } catch (Exception ignored) {}
        }, 800);
    }
    void toggleFullscreen() {
        if (videoBox == null || playerCol == null) return;
        int savedPos = 0; boolean wasPlaying = false;
        try {
            if (videoView != null) {
                savedPos = videoView.getCurrentPosition();
                wasPlaying = videoView.isPlaying();
            }
        } catch (Exception ignored) {}
        if (!isFullscreen) {
            isFullscreen = true;
            if (fsBtnRef != null) fsBtnRef.setText("\u26F6");
            videoBoxOrigLp = videoBox.getLayoutParams();
            if (playerTopBar != null) playerTopBar.setVisibility(View.GONE);
            if (playerContentScroll != null) {
                playerContentScroll.setVisibility(View.GONE);
            }
            applyFullscreenLayout();
            showControls(true);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            // Rotation finishes after this call; re-apply exact display
            // size once landscape settles so no portrait margins remain.
            mainHandler.postDelayed(() -> {
                if (isFullscreen) applyFullscreenLayout();
            }, 350);
            mainHandler.postDelayed(() -> {
                if (isFullscreen) applyFullscreenLayout();
            }, 900);
        } else {
            exitFullscreenLayout();
        }
        guardPositionAfterResize(savedPos, wasPlaying);
    }
    // True fullscreen: immersive bars hidden, cutout area used, and
    // videoBox sized to the exact display bounds (not the portrait
    // layout size), video fitted to fill height/width preserving aspect.
    void applyFullscreenLayout() {
        try {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams
                        .LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                getWindow().setAttributes(lp);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                getWindow().setDecorFitsSystemWindows(false);
                WindowInsetsController c =
                        getWindow().getInsetsController();
                if (c != null) {
                    c.hide(WindowInsets.Type.statusBars()
                            | WindowInsets.Type.navigationBars());
                    c.setSystemBarsBehavior(WindowInsetsController
                            .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            }
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            if (playerCol != null) playerCol.setPadding(0, 0, 0, 0);
            if (rootFrame != null) rootFrame.setPadding(0, 0, 0, 0);
            android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
            getWindowManager().getDefaultDisplay().getRealMetrics(dm);
            int dw = Math.max(dm.widthPixels, dm.heightPixels);
            int dh = Math.min(dm.widthPixels, dm.heightPixels);
            if (getResources().getConfiguration().orientation
                    == Configuration.ORIENTATION_LANDSCAPE) {
                dw = dm.widthPixels; dh = dm.heightPixels;
            }
            if (videoBox != null) {
                videoBox.setLayoutParams(new LinearLayout.LayoutParams(dw, dh));
            }
            if (videoView != null) {
                double aspect = 16.0 / 9.0;
                try {
                    if (nativeMp != null && nativeMp.getVideoWidth() > 0
                            && nativeMp.getVideoHeight() > 0) {
                        aspect = (double) nativeMp.getVideoWidth()
                                / nativeMp.getVideoHeight();
                    }
                } catch (Exception ignored) {}
                int vw = dw, vh = (int) (dw / aspect);
                if (vh > dh) { vh = dh; vw = (int) (dh * aspect); }
                FrameLayout.LayoutParams vlp =
                        new FrameLayout.LayoutParams(vw, vh);
                vlp.gravity = Gravity.CENTER;
                videoView.setLayoutParams(vlp);
            }
        } catch (Exception ignored) {}
    }
    @Override public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // v8.9: rotating the phone sideways enters fullscreen,
        // rotating back upright exits it (like YouTube).
        if (playerActive && videoBox != null && !inPip && !focusOn
                && !drivingOn) {
            if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
                    && !isFullscreen
                    && System.currentTimeMillis() - manualFsExitAt > 2000) {
                toggleFullscreen();
                return;
            }
            if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT
                    && isFullscreen) {
                exitFullscreenLayout();
                // fall through to resize below
            }
        }
        if (!isFullscreen && playerActive && videoBox != null) {
            int w = getResources().getDisplayMetrics().widthPixels;
            int h = Math.min(w * 9 / 16,
                    getResources().getDisplayMetrics().heightPixels * 3 / 5);
            videoBox.setLayoutParams(new LinearLayout.LayoutParams(w, h));
            videoBoxOrigLp = videoBox.getLayoutParams();
        }
        if (isFullscreen) {
            mainHandler.post(() -> { if (isFullscreen) applyFullscreenLayout(); });
            mainHandler.postDelayed(() -> {
                if (isFullscreen) applyFullscreenLayout();
            }, 300);
        }
    }
    void exitFullscreenLayout() {
        if (videoBox == null || playerCol == null) { isFullscreen = false; return; }
        if (!isFullscreen && !inPip) return;
        isFullscreen = false;
        manualFsExitAt = System.currentTimeMillis();
        if (fsBtnRef != null) fsBtnRef.setText("\u26F6");
        try {
            if (playerTopBar != null) playerTopBar.setVisibility(View.VISIBLE);
            if (playerContentScroll != null) {
                playerContentScroll.setVisibility(View.VISIBLE);
            }
            videoBox.setLayoutParams(videoBoxOrigLp != null ? videoBoxOrigLp
                    : new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(220)));
            if (videoView != null) {
                videoView.setLayoutParams(new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            }
        } catch (Exception ignored) {}
        try { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED); }
        catch (Exception ignored) {}
        try {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams
                        .LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;
                getWindow().setAttributes(lp);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                getWindow().setDecorFitsSystemWindows(true);
                WindowInsetsController c =
                        getWindow().getInsetsController();
                if (c != null) {
                    c.show(WindowInsets.Type.statusBars()
                            | WindowInsets.Type.navigationBars());
                }
            }
        } catch (Exception ignored) {}
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
    }
    boolean autoPipOn() { return prefs.getBoolean("auto_pip", true); }
    boolean pipSupported() {
        return Build.VERSION.SDK_INT >= 26
                && getPackageManager().hasSystemFeature(
                        PackageManager.FEATURE_PICTURE_IN_PICTURE);
    }
    // v7.5: tell the system PiP may auto-enter when Saad leaves
    // while a video is playing (Android 12+), honoring his toggle.
    void updatePipParams() {
        if (!pipSupported()) return;
        try {
            PictureInPictureParams.Builder b =
                    new PictureInPictureParams.Builder()
                            .setAspectRatio(new Rational(16, 9));
            if (Build.VERSION.SDK_INT >= 31) {
                b.setAutoEnterEnabled(autoPipOn() && playerActive
                        && !userPaused && isCurrentlyPlaying());
                b.setSeamlessResizeEnabled(true);
            }
            setPictureInPictureParams(b.build());
        } catch (Exception ignored) {}
    }
    void enterPip() {
        if (android.os.Build.VERSION.SDK_INT < 26
                || !getPackageManager().hasSystemFeature(
                        PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
            Toast.makeText(this, "صورة في صورة مش متاحة على الموبايل ده",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (videoView == null || !playerActive) {
            Toast.makeText(this, "شغّل الفيديو الأول", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            // v3.2: set the flag BEFORE entering PiP. onPause fires
            // before onPictureInPictureModeChanged, and with the
            // flag still false onPause handed playback to the
            // background service and paused the VideoView, leaving
            // a clear but frozen PiP picture.
            inPip = true;
            PictureInPictureParams.Builder b =
                    new PictureInPictureParams.Builder()
                            .setAspectRatio(new Rational(16, 9));
            if (Build.VERSION.SDK_INT >= 31) {
                b.setAutoEnterEnabled(autoPipOn());
                b.setSeamlessResizeEnabled(true);
            }
            enterPictureInPictureMode(b.build());
            // PiP video must keep playing, never pause on entry.
            if (videoView != null && !userPaused) {
                try { videoView.start(); } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            inPip = false;
            Toast.makeText(this, "صورة في صورة ما نفعتش دلوقتي",
                    Toast.LENGTH_LONG).show();
        }
    }
    @Override public void onPictureInPictureModeChanged(boolean isInPip,
            Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPip, newConfig);
        inPip = isInPip;
        if (videoBox == null || playerCol == null) return;
        int savedPos = 0; boolean wasPlaying = false;
        try {
            if (videoView != null) {
                savedPos = videoView.getCurrentPosition();
                wasPlaying = videoView.isPlaying();
            }
        } catch (Exception ignored) {}
        try {
            if (isInPip) {
                if (isFullscreen) exitFullscreenLayout();
                videoBoxOrigLp = videoBox.getLayoutParams();
                if (playerTopBar != null) playerTopBar.setVisibility(View.GONE);
                if (playerContentScroll != null) {
                    playerContentScroll.setVisibility(View.GONE);
                }
                videoBox.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                if (captionLabel != null) captionLabel.setVisibility(View.GONE);
                if (seekIndicator != null) seekIndicator.setVisibility(View.GONE);
                if (controlsOverlay != null) controlsOverlay.setVisibility(View.GONE);
            } else {
                if (playerTopBar != null) playerTopBar.setVisibility(View.VISIBLE);
                if (playerContentScroll != null) {
                    playerContentScroll.setVisibility(View.VISIBLE);
                }
                videoBox.setLayoutParams(videoBoxOrigLp != null ? videoBoxOrigLp
                        : new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(220)));
                showControls(true);
            }
        } catch (Exception ignored) {}
        if (isInPip && videoView != null && !userPaused) {
            try { videoView.start(); } catch (Exception ignored) {}
        }
        guardPositionAfterResize(savedPos, wasPlaying || isInPip);
    }

    // v3.2: leaving via Home while playing enters PiP (video keeps
    // playing in the floating window) instead of pausing; the
    // background audio service remains the fallback when PiP is
    // unavailable or bgPlayOn hand-off happens from onPause.
    @Override protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        try {
            if (playerActive && currentVideo != null && autoPipOn()
                    && !suppressBgOnce && !userPaused
                    && isCurrentlyPlaying() && !inPip
                    && Build.VERSION.SDK_INT >= 26
                    && getPackageManager().hasSystemFeature(
                            PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
                enterPip();
            }
        } catch (Exception ignored) {}
    }

    // ---------- resume seek with verification (v2.5) ----------
    // Root cause of resume failing: (1) the progress tick saved the
    // near-zero position (deleting the saved place) before the HLS
    // seek landed; (2) retries stopped after ~4s and a single
    // optimistic getCurrentPosition could fool them. Now: pending
    // target is protected from saves, seek uses SEEK_CLOSEST_SYNC,
    // and a verification loop keeps seeking until the actual
    // position is within 2s of target (up to ~20s).
    void seekWithRetry(final int targetMs, final int attempt) {
        if (targetMs <= 0 || videoView == null) return;
        pendingResumeMs = targetMs;
        pendingResumeVideoId = currentVideo != null ? currentVideo.ytId : "";
        pendingResumeAutoplay = !userPaused;
        pendingResumeAttempt = attempt;
        // Pause first: while paused, buffering time cannot move the
        // position ahead of the exact stopped moment.
        try { videoView.pause(); } catch (Exception ignored) {}
        doSeek(targetMs);
        verifyResumeSeek(attempt);
    }
    void doSeek(int targetMs) {
        try {
            if (nativeMp != null
                    && Build.VERSION.SDK_INT >= 26) {
                // SEEK_CLOSEST (not CLOSEST_SYNC): land on the exact
                // frame, not the next keyframe seconds ahead.
                nativeMp.seekTo(targetMs, MediaPlayer.SEEK_CLOSEST);
                return;
            }
        } catch (Exception ignored) {}
        try { if (videoView != null) videoView.seekTo(targetMs); }
        catch (Exception ignored) {}
    }
    void finishResumeSeek() {
        pendingResumeMs = 0; pendingResumeVideoId = "";
        if (pendingResumeAutoplay && !userPaused && videoView != null) {
            try { videoView.start(); } catch (Exception ignored) {}
            if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
        }
        pendingResumeAutoplay = false;
    }
    void verifyResumeSeek(final int attempt) {
        if (pendingResumeMs <= 0) return;
        final int target = pendingResumeMs;
        mainHandler.postDelayed(() -> {
            try {
                if (!playerActive || videoView == null) return;
                if (pendingResumeMs != target) return;
                int pos = videoView.getCurrentPosition();
                if (Math.abs(pos - target) <= 1000) {
                    // Exact: within ~1s of where he stopped.
                    finishResumeSeek();
                    return;
                }
                if (attempt >= 40) {
                    // v3.7: do NOT give up into playback from the
                    // beginning (that also let saves delete the
                    // place). Stay paused, keep the pending target
                    // protected; pressing play retries the seek.
                    try { videoView.pause(); } catch (Exception ignored) {}
                    if (playPauseBtn != null) playPauseBtn.setText("\u25B6");
                    Toast.makeText(this,
                            "لسه بنوصل لمكان ما وقفت، دوس تشغيل وهنكمل من هناك",
                            Toast.LENGTH_LONG).show();
                    return;
                }
                // Off in either direction (keyframe overshoot ahead
                // or seek not landed yet): stay paused, seek again.
                try { videoView.pause(); } catch (Exception ignored) {}
                pendingResumeAttempt = attempt + 1;
                doSeek(target);
                verifyResumeSeek(attempt + 1);
            } catch (Exception ignored) {}
        }, attempt == 0 ? 500 : 400);
    }

    // ---------- v2.4: channel ----------
    void onChannelKnown(final String videoId, final String author,
            final String cid) {
        if (author == null || author.isEmpty()) return;
        try {
            prefs.edit()
                    .putString("chan_name_" + videoId, author)
                    .putString("chan_id_" + videoId, cid == null ? "" : cid)
                    .apply();
        } catch (Exception ignored) {}
        mainHandler.post(() -> {
            if (currentVideo != null && videoId.equals(currentVideo.ytId)) {
                channelName = author;
                channelId = cid == null ? "" : cid;
                if (!channelId.isEmpty()) {
                    channelAvatarUrl = prefs.getString(
                            "chan_avatar_" + channelId, "");
                }
                updateChannelRow();
                if (!channelId.isEmpty() && channelAvatarUrl.isEmpty()) {
                    fetchChannelAvatar(channelId);
                }
            }
        });
    }
    void updateChannelRow() {
        if (channelNameLabel == null) return;
        channelNameLabel.setText(channelName.isEmpty()
                ? "بنعرف القناة..." : channelName);
        if (overlayChannelLabel != null)
            overlayChannelLabel.setText(channelName);
        if (channelAvatarInitial != null) {
            String initial = channelName.isEmpty() ? "؟"
                    : channelName.substring(0, 1);
            channelAvatarInitial.setText(initial);
            channelAvatarInitial.setVisibility(
                    channelAvatarUrl.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (channelAvatarView != null && !channelAvatarUrl.isEmpty()) {
            loadAvatar(channelAvatarView, channelAvatarUrl);
        }
    }
    void loadAvatar(final ImageView iv, final String url) {
        iv.setTag(url);
        thumbPool.execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection)
                        new URL(url).openConnection();
                conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
                InputStream in = conn.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close(); conn.disconnect();
                final Bitmap bmp = BitmapFactory.decodeByteArray(
                        out.toByteArray(), 0, out.size());
                if (bmp != null) {
                    mainHandler.post(() -> {
                        if (url.equals(iv.getTag())) iv.setImageBitmap(bmp);
                    });
                }
            } catch (Exception ignored) {}
        });
    }
    JSONObject innertubeBrowse(String browseId, String params) throws Exception {
        return innertubeBrowse(browseId, params, true);
    }
    JSONObject innertubeBrowse(String browseId, String params, boolean useAuth)
            throws Exception {
        String body = "{\"context\":{\"client\":{\"clientName\":\"WEB\","
                + "\"clientVersion\":\"2.20250101.00.00\",\"hl\":\"ar\","
                + "\"gl\":\"EG\"}},\"browseId\":\"" + browseId + "\""
                + (params == null ? "" : ",\"params\":\"" + params + "\"")
                + "}";
        URL url = new URL("https://www.youtube.com/youtubei/v1/browse"
                + "?key=AIzaSyAO_FJ2SlqU8Q4STEHLGCilw_Y9_11qcW8&prettyPrint=false");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
                + " (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        conn.setRequestProperty("X-YouTube-Client-Name", "1");
        conn.setRequestProperty("X-YouTube-Client-Version", "2.20250101.00.00");
        if (useAuth) addAuthHeaders(conn);
        conn.setDoOutput(true);
        OutputStream os = conn.getOutputStream();
        os.write(body.getBytes("UTF-8")); os.close();
        InputStream in = conn.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close(); conn.disconnect();
        return new JSONObject(out.toString("UTF-8"));
    }
    String findAvatarUrl(Object node) {
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            JSONObject dav = o.optJSONObject("decoratedAvatarViewModel");
            if (dav != null) {
                try {
                    JSONArray sources = dav.getJSONObject("avatar")
                            .getJSONObject("avatarViewModel")
                            .getJSONObject("image").getJSONArray("sources");
                    if (sources.length() > 0) {
                        return sources.getJSONObject(
                                Math.min(1, sources.length() - 1))
                                .optString("url", "");
                    }
                } catch (Exception ignored) {}
            }
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                String r = findAvatarUrl(o.opt(keys.next()));
                if (r != null && !r.isEmpty()) return r;
            }
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) {
                String r = findAvatarUrl(a.opt(i));
                if (r != null && !r.isEmpty()) return r;
            }
        }
        return null;
    }
    void fetchChannelAvatar(final String cid) {
        netPool.execute(() -> {
            try {
                JSONObject resp = innertubeBrowse(cid, null);
                final String avatar = findAvatarUrl(resp);
                if (avatar != null && !avatar.isEmpty()) {
                    prefs.edit().putString("chan_avatar_" + cid, avatar).apply();
                    mainHandler.post(() -> {
                        if (cid.equals(channelId)) {
                            channelAvatarUrl = avatar;
                            updateChannelRow();
                        }
                    });
                }
            } catch (Exception ignored) {}
        });
    }
    void collectLockups(Object node, List<Video> out, Set<String> seen) {
        if (out.size() >= 60) return;
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            JSONObject lock = o.optJSONObject("lockupViewModel");
            if (lock != null) {
                String vid = lock.optString("contentId", "");
                if (!vid.isEmpty() && seen.add(vid)) {
                    Video v = new Video();
                    v.ytId = vid;
                    v.position = out.size() + 1;
                    v.title = vid;
                    try {
                        v.title = lock.getJSONObject("metadata")
                                .getJSONObject("lockupMetadataViewModel")
                                .getJSONObject("title").optString("content", vid);
                    } catch (Exception ignored) {}
                    v.durationSecs = parseBadgeDuration(lock);
                    out.add(v);
                }
            }
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext() && out.size() < 60) {
                collectLockups(o.opt(keys.next()), out, seen);
            }
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length() && out.size() < 60; i++) {
                collectLockups(a.opt(i), out, seen);
            }
        }
    }
    int parseBadgeDuration(Object node) {
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            JSONObject badge = o.optJSONObject("thumbnailBadgeViewModel");
            if (badge != null) {
                String t = badge.optString("text", "");
                String[] parts = t.split(":");
                try {
                    int secs = 0;
                    for (String part : parts) {
                        secs = secs * 60 + Integer.parseInt(part.trim());
                    }
                    if (secs > 0) return secs;
                } catch (Exception ignored) {}
            }
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                int r = parseBadgeDuration(o.opt(keys.next()));
                if (r > 0) return r;
            }
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) {
                int r = parseBadgeDuration(a.opt(i));
                if (r > 0) return r;
            }
        }
        return 0;
    }
    // v2.7: oEmbed gives only @handle URL; resolve it to UC id so
    // channel videos load in-app instead of leaving to GreenTuber.
    String findBrowseId(Object node) {
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            String bid = o.optString("browseId", "");
            if (bid.startsWith("UC") && bid.length() >= 20) return bid;
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                String r = findBrowseId(o.opt(keys.next()));
                if (r != null && !r.isEmpty()) return r;
            }
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) {
                String r = findBrowseId(a.opt(i));
                if (r != null && !r.isEmpty()) return r;
            }
        }
        return null;
    }
    String resolveChannelId(String url) {
        if (url == null || url.isEmpty()) return "";
        int idx = url.indexOf("/channel/");
        if (idx >= 0) {
            String rest = url.substring(idx + 9);
            int slash = rest.indexOf('/');
            return slash >= 0 ? rest.substring(0, slash) : rest;
        }
        try {
            String body = "{\"context\":{\"client\":{\"clientName\":\"WEB\","
                    + "\"clientVersion\":\"2.20250101.00.00\",\"hl\":\"ar\","
                    + "\"gl\":\"EG\"}},\"url\":\"" + url + "\"}";
            URL u = new URL("https://www.youtube.com/youtubei/v1/navigation/resolve_url"
                    + "?key=AIzaSyAO_FJ2SlqU8Q4STEHLGCilw_Y9_11qcW8&prettyPrint=false");
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
                    + " (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            conn.setRequestProperty("X-YouTube-Client-Name", "1");
            conn.setRequestProperty("X-YouTube-Client-Version", "2.20250101.00.00");
            conn.setDoOutput(true);
            OutputStream os = conn.getOutputStream();
            os.write(body.getBytes("UTF-8")); os.close();
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close(); conn.disconnect();
            String cid = findBrowseId(new JSONObject(out.toString("UTF-8")));
            return cid == null ? "" : cid;
        } catch (Exception e) {
            return "";
        }
    }
    // v2.5: channel info must never silently stay blank. If InnerTube
    // extraction has not supplied author/channelId, oEmbed reliably
    // returns author_name + author_url; retry a few times.
    void fetchChannelInfoFallback(final String videoId, final int attempt) {
        netPool.execute(() -> {
            try {
                String u = "https://www.youtube.com/oembed?url="
                        + java.net.URLEncoder.encode(
                                "https://www.youtube.com/watch?v=" + videoId,
                                "UTF-8")
                        + "&format=json";
                HttpURLConnection conn = (HttpURLConnection)
                        new URL(u).openConnection();
                conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
                conn.setRequestProperty("User-Agent",
                        "Mozilla/5.0 (Linux; Android 13; Redmi 10C) "
                        + "AppleWebKit/537.36 (KHTML, like Gecko) "
                        + "Chrome/120.0.6099.43 Mobile Safari/537.36");
                InputStream in = conn.getInputStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close(); conn.disconnect();
                JSONObject o = new JSONObject(out.toString("UTF-8"));
                final String author = o.optString("author_name", "");
                final String authorUrl = o.optString("author_url", "");
                if (!author.isEmpty()) {
                    final String resolvedCid = resolveChannelId(authorUrl);
                    prefs.edit()
                            .putString("chan_name_" + videoId, author)
                            .putString("chan_url_" + videoId, authorUrl)
                            .putString("chan_id_" + videoId, resolvedCid)
                            .apply();
                    mainHandler.post(() -> {
                        if (currentVideo != null
                                && videoId.equals(currentVideo.ytId)) {
                            if (channelName.isEmpty()) channelName = author;
                            if (!authorUrl.isEmpty()) channelUrl = authorUrl;
                            if (!resolvedCid.isEmpty()) channelId = resolvedCid;
                            updateChannelRow();
                        }
                    });
                    return;
                }
            } catch (Exception ignored) {}
            if (attempt < 2) {
                mainHandler.postDelayed(
                        () -> fetchChannelInfoFallback(videoId, attempt + 1),
                        4000);
            } else {
                mainHandler.post(() -> {
                    if (currentVideo != null
                            && videoId.equals(currentVideo.ytId)
                            && channelName.isEmpty()
                            && channelNameLabel != null) {
                        channelNameLabel.setText(
                                "القناة: دوس هنا وهنحاول تاني");
                    }
                });
            }
        });
    }
    // v2.8: channel uploads via public RSS, parsed in-app.
    List<Video> fetchChannelRss(String cid) throws Exception {
        List<Video> out = new ArrayList<>();
        HttpURLConnection conn = (HttpURLConnection) new URL(
                "https://www.youtube.com/feeds/videos.xml?channel_id=" + cid)
                .openConnection();
        conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
        InputStream in = conn.getInputStream();
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] b = new byte[8192]; int n;
        while ((n = in.read(b)) > 0) buf.write(b, 0, n);
        in.close(); conn.disconnect();
        String xml = buf.toString("UTF-8");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "<entry>.*?<yt:videoId>([^<]+)</yt:videoId>.*?<title>([^<]+)</title>",
                java.util.regex.Pattern.DOTALL).matcher(xml);
        int pos = 1;
        while (m.find() && out.size() < 50) {
            Video v = new Video();
            v.position = pos++;
            v.ytId = m.group(1).trim();
            v.title = m.group(2).replace("&amp;", "&")
                    .replace("&quot;", "\"").replace("&#39;", "'")
                    .replace("&lt;", "<").replace("&gt;", ">");
            v.durationSecs = 0;
            out.add(v);
        }
        return out;
    }
    // v3.3: Saad wants the CHANNEL ITSELF in GreenTuber on tap
    // (in-app channel videos moved to long-press). GreenTuber is a
    // NewPipe derivative: its RouterActivity handles ACTION_SEND
    // text/plain and ACTION_VIEW deep links for LinkType.CHANNEL
    // and LinkType.PLAYLIST. Class names are obfuscated, so we
    // discover the exported router activity at runtime via
    // PackageManager instead of hard-coding a component.
    // v4.1: Saad decided channel may open in YouTube.
    void openChannelInGreenTuber() {
        suppressBgOnce = true;
        saveCurrentPosition();
        String url = "";
        if (channelId != null && !channelId.isEmpty()) {
            url = "https://www.youtube.com/channel/" + channelId;
        } else if (channelUrl != null && !channelUrl.isEmpty()) {
            url = channelUrl;
        }
        if (url.isEmpty()) {
            if (currentVideo != null) fetchChannelInfoFallback(currentVideo.ytId, 0);
            Toast.makeText(this, "لسه بنعرف القناة، استنى ثواني ودوس تاني",
                    Toast.LENGTH_LONG).show();
            return;
        }
        openPlainUrl(url);
    }
    void openChannelInGreenTuber(String url) {
        suppressBgOnce = true;
        saveCurrentPosition();
        openPlainUrl(url);
    }
    // v4.1: plain ACTION_VIEW, no package restriction —
    // playlist/channel open in YouTube per Saad's decision.
    void openPlainUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "معرفناش نفتح اللينك",
                    Toast.LENGTH_LONG).show();
        }
    }
    // v3.5: v3.4 toast appeared but GreenTuber never came to
    // front: step (1) resolved and startActivity returned
    // without exception, yet the router activity finished
    // instantly / never took focus, and success was assumed.
    // Now every launch uses explicit component where possible
    // + FLAG_ACTIVITY_NEW_TASK|CLEAR_TOP, and is VERIFIED:
    // 900ms after launching, if this activity still has window
    // focus, the launch did not take and we fall through to
    // the next fallback with a toast naming the failure.
    boolean openUrlInGreenTuberRouter(String url, String copyToast) {
        java.util.List<Intent> chain = new java.util.ArrayList<>();
        java.util.List<String> labels = new java.util.ArrayList<>();
        // Build candidate intents: VIEW/SEND, explicit component
        // first, then explicit package.
        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        view.setPackage("by.green.tuber");
        view.addCategory(Intent.CATEGORY_BROWSABLE);
        view.addCategory(Intent.CATEGORY_DEFAULT);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, url);
        send.putExtra(Intent.EXTRA_SUBJECT, url);
        send.setPackage("by.green.tuber");
        for (Intent probe : new Intent[]{view, send}) {
            try {
                java.util.List<android.content.pm.ResolveInfo> list =
                        getPackageManager().queryIntentActivities(probe,
                                PackageManager.MATCH_ALL);
                java.util.Collections.sort(list, (a, b) -> {
                    String an = a.activityInfo == null || a.activityInfo.name == null
                            ? "" : a.activityInfo.name.toLowerCase();
                    String bn = b.activityInfo == null || b.activityInfo.name == null
                            ? "" : b.activityInfo.name.toLowerCase();
                    return Boolean.compare(!an.contains("router"),
                            !bn.contains("router"));
                });
                for (android.content.pm.ResolveInfo ri : list) {
                    if (ri.activityInfo == null
                            || !"by.green.tuber".equals(ri.activityInfo.packageName)
                            || !ri.activityInfo.exported) continue;
                    Intent i = new Intent(probe);
                    i.setComponent(new android.content.ComponentName(
                            ri.activityInfo.packageName, ri.activityInfo.name));
                    chain.add(i);
                    labels.add(probe.getAction() + " مكوّن صريح");
                }
            } catch (Exception ignored) {}
            chain.add(new Intent(probe));
            labels.add(probe.getAction() + " باكدج صريح");
        }
        launchChainStep(url, copyToast, chain, labels, 0);
        return true;
    }
    void launchChainStep(String url, String copyToast,
            java.util.List<Intent> chain, java.util.List<String> labels,
            int idx) {
        launchChainStep(url, copyToast, chain, labels, idx, false);
    }
    void launchChainStep(String url, String copyToast,
            java.util.List<Intent> chain, java.util.List<String> labels,
            int idx, boolean copyOnlyIfAbsent) {
        if (idx >= chain.size()) {
            // Final fallback. v3.7 playlist: copy the link ONLY
            // if GreenTuber is truly absent; if it is installed
            // but every direct route failed, open it directly and
            // say so instead of asking Saad to paste.
            boolean gtPresent = false;
            try {
                getPackageManager().getPackageInfo("by.green.tuber", 0);
                gtPresent = true;
            } catch (Exception ignored) {}
            if (!copyOnlyIfAbsent || !gtPresent) {
                try {
                    ClipboardManager cm = (ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(
                            ClipData.newPlainText("youtube", url));
                } catch (Exception ignored) {}
                Toast.makeText(this, copyToast, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this,
                        "بنفتح GreenTuber على طول",
                        Toast.LENGTH_LONG).show();
            }
            try {
                Intent main = getPackageManager()
                        .getLaunchIntentForPackage("by.green.tuber");
                if (main != null) {
                    main.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(main);
                    return;
                }
            } catch (Exception e) {
                Toast.makeText(this, "GreenTuber مش متاح: "
                        + e.getClass().getSimpleName(),
                        Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, "GreenTuber مش متاح، اللينك اتنسخ",
                    Toast.LENGTH_LONG).show();
            return;
        }
        Intent i = chain.get(idx);
        // Chooser keeps the plain v1.4 launch (no extra flags);
        // direct intents get NEW_TASK|CLEAR_TOP.
        if (!Intent.ACTION_CHOOSER.equals(i.getAction())) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        }
        try {
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "محاولة فتح فشلت ("
                    + e.getClass().getSimpleName() + ")، بنجرّب غيرها",
                    Toast.LENGTH_SHORT).show();
            launchChainStep(url, copyToast, chain, labels, idx + 1,
                        copyOnlyIfAbsent);
            return;
        }
        // Verify GreenTuber actually took focus; if we still
        // have it after 900ms the router finished instantly.
        mainHandler.postDelayed(() -> {
            if (hasWindowFocus() && !isFinishing()) {
                Toast.makeText(this,
                        "GreenTuber ما فتحش بالطريقة دي، بنجرّب غيرها",
                        Toast.LENGTH_SHORT).show();
                launchChainStep(url, copyToast, chain, labels, idx + 1,
                        copyOnlyIfAbsent);
            } else {
                Toast.makeText(this, "فتحنا اللينك في GreenTuber",
                        Toast.LENGTH_LONG).show();
            }
        }, 900);
    }
    void openChannel() {
        if ((channelId == null || channelId.isEmpty())
                && channelUrl != null && !channelUrl.isEmpty()) {
            final String url = channelUrl;
            Toast.makeText(this, "بنجيب فيديوهات القناة...",
                    Toast.LENGTH_SHORT).show();
            netPool.execute(() -> {
                final String resolved = resolveChannelId(url);
                mainHandler.post(() -> {
                    if (!resolved.isEmpty()) {
                        channelId = resolved;
                        if (currentVideo != null) {
                            prefs.edit().putString(
                                    "chan_id_" + currentVideo.ytId, resolved)
                                    .apply();
                        }
                        openChannel();
                    } else {
                        Toast.makeText(this,
                                "معرفناش نوصل للقناة جوّه التطبيق",
                                Toast.LENGTH_LONG).show();
                        openChannelInGreenTuber(url);
                    }
                });
            });
            return;
        }
        if (channelId == null || channelId.isEmpty()) {
            if (currentVideo != null) {
                fetchChannelInfoFallback(currentVideo.ytId, 0);
            }
            Toast.makeText(this, "لسه بنعرف القناة، استنى ثواني ودوس تاني",
                    Toast.LENGTH_LONG).show();
            return;
        }
        final String cid = channelId;
        final String cname = channelName.isEmpty() ? "القناة" : channelName;
        Toast.makeText(this, "بنجيب فيديوهات " + cname + "...",
                Toast.LENGTH_SHORT).show();
        netPool.execute(() -> {
            List<Video> videos = new ArrayList<>();
            String avatar = "";
            String browseError = "";
            for (boolean useAuth : new boolean[]{true, false}) {
                if (!videos.isEmpty()) break;
                try {
                    JSONObject resp = innertubeBrowse(
                            cid, "EgZ2aWRlb3PyBgQKAjoA", useAuth);
                    collectLockups(resp, videos, new HashSet<String>());
                    if (avatar == null || avatar.isEmpty()) {
                        avatar = findAvatarUrl(resp);
                    }
                } catch (Exception e) {
                    browseError = e.getClass().getSimpleName();
                }
                if (videos.isEmpty()) {
                    try {
                        JSONObject resp = innertubeBrowse(
                                "VL" + "UU" + cid.substring(2), null, useAuth);
                        collectLockups(resp, videos, new HashSet<String>());
                    } catch (Exception e) {
                        browseError = e.getClass().getSimpleName();
                    }
                }
            }
            if (videos.isEmpty()) {
                // v2.8: uploads RSS needs no auth and reliably lists
                // the channel's latest videos in-app.
                try {
                    videos.addAll(fetchChannelRss(cid));
                } catch (Exception e) {
                    browseError = e.getClass().getSimpleName();
                }
            }
            final String browseErr = browseError;
            final List<Video> result = videos;
            final String avatarUrl = avatar;
            mainHandler.post(() -> {
                if (avatarUrl != null && !avatarUrl.isEmpty()) {
                    prefs.edit().putString("chan_avatar_" + cid, avatarUrl)
                            .apply();
                }
                if (result.isEmpty()) {
                    Toast.makeText(this, "معرفناش نجيب فيديوهات القناة"
                            + (browseErr.isEmpty() ? "" : " (" + browseErr + ")")
                            + "، هنفتحها في يوتيوب",
                            Toast.LENGTH_LONG).show();
                    openChannelInGreenTuber(
                            "https://www.youtube.com/channel/" + cid);
                    return;
                }
                saveCurrentPosition();
                Playlist cp = new Playlist();
                cp.id = -Math.abs(cid.hashCode() % 100000) - 1;
                cp.title = cname;
                cp.ytId = "UU" + cid.substring(2);
                cp.videos = result;
                filter = 0; scrollYPlaylist = 0;
                showChannelPage(cp, cid, avatarUrl);
            });
        });
    }


    // ---------- v7.4 (kept in 7.5): chic in-app channel page (approved mockup) ----------
    void showChannelPage(final Playlist cp, final String cid, final String avatarUrl) {
        screen = 1; currentPlaylist = cp; currentVideo = null;
        LinearLayout col = column();
        col.setPadding(dp(18), dp(18), dp(18), dp(28));
        // v8.2 mockup banner: cover, back/search/dots, big gold name
        FrameLayout banner = new FrameLayout(this);
        banner.setBackground(gradientHero());
        banner.setElevation(dp(10));
        clipRounded(banner, 26);
        LinearLayout.LayoutParams banLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(186));
        banLp.bottomMargin = dp(18); banner.setLayoutParams(banLp);
        if (!cp.videos.isEmpty()) {
            ImageView banImg = new ImageView(this);
            banImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
            banImg.setAlpha(0.88f);
            loadThumb(banImg, cp.videos.get(0).ytId);
            banner.addView(banImg, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        View scrim = new View(this);
        scrim.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(150, 10, 5, 2), Color.argb(60, 0, 0, 0),
                        Color.argb(225, 20, 13, 7)}));
        banner.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout banTop = new LinearLayout(this);
        banTop.setOrientation(LinearLayout.HORIZONTAL);
        banTop.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        banTop.setGravity(Gravity.CENTER_VERTICAL);
        banTop.setPadding(dp(14), dp(14), dp(14), 0);
        FrameLayout backBtn = iconBadge("arrow", 44, 22, Color.WHITE,
                Color.argb(140, 20, 11, 6), 999);
        ((IconView) backBtn.getChildAt(0)).setRotation(180f);
        backBtn.setForeground(ripple()); backBtn.setClickable(true);
        backBtn.setContentDescription("رجوع");
        backBtn.setOnClickListener(v -> showPlaylists());
        banTop.addView(backBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));
        View banSpacer = new View(this);
        banTop.addView(banSpacer, new LinearLayout.LayoutParams(0, dp(1), 1f));
        FrameLayout searchBtn = iconBadge("search", 44, 22, Color.WHITE,
                Color.argb(140, 20, 11, 6), 999);
        searchBtn.setForeground(ripple()); searchBtn.setClickable(true);
        searchBtn.setContentDescription("ابحث في قوائمك");
        searchBtn.setOnClickListener(v -> showSearchPage());
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        sbLp.setMarginEnd(dp(10)); searchBtn.setLayoutParams(sbLp);
        banTop.addView(searchBtn);
        FrameLayout dotsBtn = iconBadge("dots", 44, 22, Color.WHITE,
                Color.argb(140, 20, 11, 6), 999);
        dotsBtn.setForeground(ripple()); dotsBtn.setClickable(true);
        dotsBtn.setContentDescription("اختيارات القناة");
        dotsBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(cp.title)
                .setItems(new String[]{"افتح القناة في يوتيوب", "انسخ اللينك",
                        "شارك القناة"}, (d, w) -> {
                    if (w == 0) openChannelInGreenTuber(
                            "https://www.youtube.com/channel/" + cid);
                    else if (w == 1) copyText(
                            "https://www.youtube.com/channel/" + cid);
                    else shareText(cp.title,
                            "https://www.youtube.com/channel/" + cid);
                }).show());
        banTop.addView(dotsBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));
        FrameLayout.LayoutParams btLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        btLp.gravity = Gravity.TOP;
        banner.addView(banTop, btLp);
        LinearLayout banTexts = new LinearLayout(this);
        banTexts.setOrientation(LinearLayout.VERTICAL);
        banTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        banTexts.setPadding(dp(20), dp(10), dp(20), dp(16));
        TextView banName = tv(cp.title, 30, GOLD, true);
        banName.setMaxLines(1); banName.setEllipsize(TextUtils.TruncateAt.END);
        banName.setShadowLayer(dp(4), 0, dp(2), Color.BLACK);
        banTexts.addView(banName);
        TextView banSub = tv("قناة يوتيوب · " + cp.videos.size()
                + " فيديو هنا", 14, Color.parseColor("#E8D9B8"), false);
        banSub.setPadding(0, dp(4), 0, 0);
        banTexts.addView(banSub);
        FrameLayout.LayoutParams btxLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        btxLp.gravity = Gravity.BOTTOM;
        banner.addView(banTexts, btxLp);
        col.addView(banner);
        // header: big avatar with gold ring + name + meta
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout avatarRing = new FrameLayout(this);
        avatarRing.setBackground(goldGradient(999));
        avatarRing.setPadding(dp(3), dp(3), dp(3), dp(3));
        clipRounded(avatarRing, 999);
        FrameLayout avatarBox = new FrameLayout(this);
        avatarBox.setBackground(rounded(GOLD, GOLD, 0, 999));
        clipRounded(avatarBox, 999);
        ImageView avatar = new ImageView(this);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatarBox.addView(avatar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView initial = tv(cp.title.isEmpty() ? "؟" : cp.title.substring(0, 1), 32, ON_GOLD, true);
        initial.setGravity(Gravity.CENTER);
        avatarBox.addView(initial, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        String av = (avatarUrl != null && !avatarUrl.isEmpty()) ? avatarUrl
                : prefs.getString("chan_avatar_" + cid, "");
        if (!av.isEmpty()) { initial.setVisibility(View.GONE); loadAvatar(avatar, av); }
        avatarRing.addView(avatarBox, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(88), dp(88));
        avLp.setMarginEnd(dp(16)); head.addView(avatarRing, avLp);
        LinearLayout headTexts = new LinearLayout(this);
        headTexts.setOrientation(LinearLayout.VERTICAL);
        headTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = tv(cp.title, 25, TEXT, true);
        name.setMaxLines(2); name.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        FrameLayout verified = iconBadge("check", 28, 16, ON_GOLD, GOLD, 999);
        verified.setBackground(goldGradient(999));
        LinearLayout.LayoutParams vfLp = new LinearLayout.LayoutParams(dp(28), dp(28));
        vfLp.setMarginStart(dp(8)); verified.setLayoutParams(vfLp);
        nameRow.addView(verified);
        headTexts.addView(nameRow);
        TextView sub = tv(cp.videos.size() + " فيديو · أحدث فيديوهات القناة هنا",
                14, MUTED, false);
        sub.setPadding(0, dp(5), 0, 0); headTexts.addView(sub);
        head.addView(headTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(head);
        // actions like the mockup: bell outline + gold open + copy circle
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(18); actLp.bottomMargin = dp(18);
        actions.setLayoutParams(actLp);
        final boolean[] bellOn = {prefs.getBoolean("chan_bell_" + cid, false)};
        final Button bellBtn = chipButton(bellOn[0]
                ? "\u2713 جرس التنبيهات" : "جرس التنبيهات");
        bellBtn.setTextSize(15);
        styleChip(bellBtn, bellOn[0]);
        bellBtn.setOnClickListener(v -> {
            bellOn[0] = !bellOn[0];
            prefs.edit().putBoolean("chan_bell_" + cid, bellOn[0]).apply();
            bellBtn.setText(bellOn[0] ? "\u2713 جرس التنبيهات" : "جرس التنبيهات");
            styleChip(bellBtn, bellOn[0]);
            Toast.makeText(this, bellOn[0]
                    ? "هنفكرك بفيديوهات القناة دي"
                    : "وقفنا تنبيهات القناة دي", Toast.LENGTH_SHORT).show();
        });
        actions.addView(bellBtn, new LinearLayout.LayoutParams(0, dp(52), 1f));
        Button openYt = goldButton("افتح في يوتيوب");
        openYt.setBackground(goldGradient(999));
        openYt.setOnClickListener(v -> openChannelInGreenTuber(
                "https://www.youtube.com/channel/" + cid));
        LinearLayout.LayoutParams oyLp = new LinearLayout.LayoutParams(0, dp(52), 1.1f);
        oyLp.setMarginStart(dp(10)); openYt.setLayoutParams(oyLp);
        actions.addView(openYt);
        FrameLayout copyBtn = iconBadge("copy", 52, 24, GOLD, CARD, 999);
        copyBtn.setForeground(ripple()); copyBtn.setClickable(true);
        copyBtn.setContentDescription("انسخ اللينك");
        copyBtn.setOnClickListener(v -> copyText(
                "https://www.youtube.com/channel/" + cid));
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(dp(52), dp(52));
        cpLp.setMarginStart(dp(10)); copyBtn.setLayoutParams(cpLp);
        actions.addView(copyBtn);
        col.addView(actions);
        // tabs like the mockup: الرئيسية / الفيديوهات / حول (underline style)
        final LinearLayout gridWrap = new LinearLayout(this);
        gridWrap.setOrientation(LinearLayout.VERTICAL);
        gridWrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final LinearLayout listWrap = new LinearLayout(this);
        listWrap.setOrientation(LinearLayout.VERTICAL);
        listWrap.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        listWrap.setVisibility(View.GONE);
        final LinearLayout aboutCard = designedCard();
        aboutCard.addView(cardHeader("user", "حول القناة", cp.title));
        aboutCard.addView(statRow("play", "فيديوهات باينة هنا", "" + cp.videos.size()));
        aboutCard.addView(divider());
        aboutCard.addView(statRow("list", "قوائمك", playlists.size() + " قائمة"));
        TextView aboutNote = tv("دي أحدث فيديوهات القناة جوّه التطبيق، دوس على أي فيديو عشان يشتغل هنا، ودوسة طويلة تحطه في أكمل لاحقًا.",
                14.5f, MUTED, false);
        aboutNote.setPadding(0, dp(12), 0, dp(2));
        aboutCard.addView(aboutNote);
        aboutCard.setVisibility(View.GONE);
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout.LayoutParams tabsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabsLp.bottomMargin = dp(16); tabs.setLayoutParams(tabsLp);
        String[] tabLabels = {"الرئيسية", "الفيديوهات", "حول"};
        final TextView[] tabTvs = new TextView[3];
        final View[] tabBars = new View[3];
        for (int i = 0; i < 3; i++) {
            final int ti = i;
            LinearLayout tabCol = new LinearLayout(this);
            tabCol.setOrientation(LinearLayout.VERTICAL);
            tabCol.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            tabCol.setGravity(Gravity.CENTER_HORIZONTAL);
            tabCol.setClickable(true); tabCol.setForeground(ripple());
            tabCol.setPadding(0, dp(8), 0, 0);
            TextView tabTv = tv(tabLabels[i], 16, i == 0 ? GOLD : MUTED, i == 0);
            tabTv.setGravity(Gravity.CENTER);
            tabTv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tabTv.setIncludeFontPadding(false);
            tabCol.addView(tabTv);
            View tabBar = new View(this);
            tabBar.setBackground(goldGradient(3));
            tabBar.setVisibility(i == 0 ? View.VISIBLE : View.INVISIBLE);
            LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(dp(56), dp(3));
            tbLp.topMargin = dp(9); tbLp.gravity = Gravity.CENTER_HORIZONTAL;
            tabCol.addView(tabBar, tbLp);
            tabTvs[i] = tabTv; tabBars[i] = tabBar;
            tabCol.setOnClickListener(v -> {
                gridWrap.setVisibility(ti == 0 ? View.VISIBLE : View.GONE);
                listWrap.setVisibility(ti == 1 ? View.VISIBLE : View.GONE);
                aboutCard.setVisibility(ti == 2 ? View.VISIBLE : View.GONE);
                for (int j = 0; j < 3; j++) {
                    tabTvs[j].setTextColor(j == ti ? GOLD : MUTED);
                    tabTvs[j].setTypeface(j == ti
                            ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    tabBars[j].setVisibility(j == ti
                            ? View.VISIBLE : View.INVISIBLE);
                }
            });
            tabs.addView(tabCol, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(tabs);
        col.addView(aboutCard);
        // list rows like the mockup (الفيديوهات tab)
        for (final Video v : cp.videos) {
            LinearLayout rowCard = new LinearLayout(this);
            rowCard.setOrientation(LinearLayout.HORIZONTAL);
            rowCard.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            rowCard.setGravity(Gravity.CENTER_VERTICAL);
            rowCard.setBackground(rounded(CARD, BORDER, 1, 20));
            rowCard.setElevation(dp(4));
            rowCard.setForeground(ripple()); rowCard.setClickable(true);
            rowCard.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rcLp.bottomMargin = dp(14); rowCard.setLayoutParams(rcLp);
            FrameLayout thumbWrap = new FrameLayout(this);
            clipRounded(thumbWrap, 14);
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            loadThumb(thumb, v.ytId);
            thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            if (v.durationSecs > 0) {
                TextView dur = durBadge(fmtDur(v.durationSecs));
                FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                dLp.gravity = Gravity.BOTTOM | Gravity.START;
                dLp.setMargins(dp(6), 0, 0, dp(6));
                thumbWrap.addView(dur, dLp);
            }
            LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(dp(152), dp(90));
            twLp.setMarginEnd(dp(14)); thumbWrap.setLayoutParams(twLp);
            rowCard.addView(thumbWrap);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            TextView t = tv(v.title, 16, TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(t);
            TextView meta = tv(isWatchLater(v) ? "في أكمل لاحقًا" : cp.title,
                    13, MUTED, false);
            meta.setMaxLines(1); meta.setEllipsize(TextUtils.TruncateAt.END);
            meta.setPadding(0, dp(6), 0, 0);
            texts.addView(meta);
            rowCard.addView(texts, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout dotsWrap = mockDotsMenu(new String[]{"شغّله",
                    isWatchLater(v) ? "شيله من لاحقًا" : "حطه في أكمل لاحقًا",
                    "انسخ اللينك"}, idx -> {
                if (idx == 0) showPlayer(cp, v);
                else if (idx == 1) {
                    toggleWatchLater(v);
                    showChannelPage(cp, cid, avatarUrl);
                } else copyText("https://www.youtube.com/watch?v=" + v.ytId);
            });
            LinearLayout.LayoutParams dwLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            dwLp.setMarginStart(dp(8)); dotsWrap.setLayoutParams(dwLp);
            rowCard.addView(dotsWrap);
            rowCard.setOnClickListener(view -> showPlayer(cp, v));
            rowCard.setOnLongClickListener(view -> {
                toggleWatchLater(v);
                showChannelPage(cp, cid, avatarUrl);
                return true;
            });
            listWrap.addView(rowCard);
        }
        col.addView(listWrap);
        // videos grid, two columns (الرئيسية tab)
        LinearLayout row = null;
        for (int i = 0; i < cp.videos.size(); i++) {
            final Video v = cp.videos.get(i);
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.bottomMargin = dp(12); row.setLayoutParams(rLp);
                gridWrap.addView(row);
            }
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            cell.setBackground(rounded(CARD, BORDER, 1, 20));
            cell.setElevation(dp(3));
            cell.setForeground(ripple()); cell.setClickable(true);
            cell.setPadding(dp(10), dp(10), dp(10), dp(12));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 2 != 0) cLp.setMarginStart(dp(12));
            cell.setLayoutParams(cLp);
            FrameLayout thumbWrap = new FrameLayout(this);
            clipRounded(thumbWrap, 14);
            ImageView thumb = new ImageView(this);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            loadThumb(thumb, v.ytId);
            thumbWrap.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            if (v.durationSecs > 0) {
                TextView dur = durBadge(fmtDur(v.durationSecs));
                FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                dLp.gravity = Gravity.BOTTOM | Gravity.END;
                dLp.setMargins(dp(8), dp(8), dp(8), dp(8));
                thumbWrap.addView(dur, dLp);
            }
            cell.addView(thumbWrap, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(96)));
            TextView t = tv(v.title, 15, TEXT, true);
            t.setMaxLines(2); t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(0, dp(9), 0, dp(4));
            cell.addView(t);
            TextView meta = tv(isWatchLater(v) ? "في أكمل لاحقًا" : cp.title, 12.5f, GOLD, false);
            meta.setMaxLines(1); meta.setEllipsize(TextUtils.TruncateAt.END);
            cell.addView(meta);
            cell.setOnClickListener(view -> showPlayer(cp, v));
            cell.setOnLongClickListener(view -> {
                toggleWatchLater(v);
                showChannelPage(cp, cid, avatarUrl);
                return true;
            });
            row.addView(cell);
        }
        if (row != null && cp.videos.size() % 2 != 0) {
            View sp = new View(this);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, dp(1), 1f);
            sLp.setMarginStart(dp(12)); sp.setLayoutParams(sLp);
            row.addView(sp);
        }
        col.addView(gridWrap);
        TextView ver = tv("مهام يوتيوب · نسخة 9.3", 12, MUTED, false);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(8), 0, dp(6));
        col.addView(ver);
        setScreen(withBottomNav(scroll(col), 0));
    }

    // ---------- audio-only mode (v2.9 single-player redesign) ----------
    // Root cause of the switching failures: every toggle tore down
    // one player and built another (new MediaPlayer + network
    // prepare + exact-seek verification loop on the way back), so
    // the second switch could stop, go silent, or sit in a long
    // seek/retry loop. Now there is ONE player: the same VideoView
    // keeps playing the same muxed stream at the exact same
    // position, and «صوت بس» only shows/hides the audio panel over
    // the picture. No seek, no reload, no second player, so rapid
    // repeated toggles cannot stop or desync playback. Background
    // playback still hands off to PlaybackService on leaving the
    // app, and no-music processing is untouched by the toggle.
    void toggleAudioOnly(final Playlist p, final Video v) {
        if (videoView == null) {
            Toast.makeText(this, "لسه بنجهز الفيديو، جرّب بعد ما يشتغل",
                    Toast.LENGTH_LONG).show();
            return;
        }
        boolean wasPlaying = isCurrentlyPlaying();
        saveCurrentPosition();
        audioOnlyOn = !audioOnlyOn;
        refreshToggleChips();
        if (audioPanel != null) {
            audioPanel.setVisibility(audioOnlyOn ? View.VISIBLE : View.GONE);
        }
        if (audioOnlyOn) startAudioBars();
        else if (audioBarsTick != null) {
            mainHandler.removeCallbacks(audioBarsTick);
            audioBarsTick = null;
        }
        // Sound must stay audible: restore full volume unless the
        // no-music decode path is proven audible (it owns sound then).
        if (nativeMp != null && !vocalDecodeActive) {
            try { nativeMp.setVolume(1f, 1f); } catch (Exception ignored) {}
        }
        if (wasPlaying && !userPaused) {
            try { videoView.start(); } catch (Exception ignored) {}
            if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
        }
        // Watchdog: if playback somehow stopped during the toggle,
        // restart the SAME player in place (no seek, no rebuild).
        final int gen = ++switchGen;
        mainHandler.postDelayed(() -> {
            try {
                if (gen != switchGen || !playerActive || userPaused
                        || videoView == null) return;
                if (!videoView.isPlaying()) {
                    if (nativeMp != null && !vocalDecodeActive) {
                        try { nativeMp.setVolume(1f, 1f); }
                        catch (Exception ignored) {}
                    }
                    videoView.start();
                    if (playPauseBtn != null) {
                        playPauseBtn.setText("\u275A\u275A");
                    }
                }
            } catch (Exception ignored) {}
        }, 1200);
        Toast.makeText(this, audioOnlyOn
                ? "صوت بس شغال من نفس الحتة"
                : "رجعنا للفيديو من نفس الحتة",
                Toast.LENGTH_SHORT).show();
    }
    // v8.7 animated equalizer bars on the audio-only panel
    void startAudioBars() {
        if (audioBarsTick != null)
            mainHandler.removeCallbacks(audioBarsTick);
        audioBarsTick = new Runnable() {
            @Override public void run() {
                if (!audioOnlyOn || !playerActive || audioBarsBox == null)
                    return;
                boolean playing = isCurrentlyPlaying();
                long t = System.currentTimeMillis();
                for (int i = 0; i < audioBarsBox.getChildCount(); i++) {
                    View bar = audioBarsBox.getChildAt(i);
                    float k = playing
                            ? 0.35f + 0.65f * (float) Math.abs(
                                    Math.sin(t / 280.0 + i * 0.9))
                            : 0.35f;
                    bar.setScaleY(k);
                    bar.setAlpha(playing ? 1f : 0.55f);
                }
                mainHandler.postDelayed(this, 130);
            }
        };
        mainHandler.post(audioBarsTick);
    }
    void stopAudioPlayer() {
        audioGen++; // invalidate every callback of the old player
        if (audioMp != null) {
            try { audioMp.setOnErrorListener(null); } catch (Exception ignored) {}
            try { audioMp.setOnCompletionListener(null); } catch (Exception ignored) {}
            try { audioMp.setOnPreparedListener(null); } catch (Exception ignored) {}
            try { audioMp.setOnSeekCompleteListener(null); } catch (Exception ignored) {}
            try { audioMp.stop(); } catch (Exception ignored) {}
            try { audioMp.release(); } catch (Exception ignored) {}
            audioMp = null;
        }
        audioPrepared = false;
        audioSeekTargetMs = 0;
    }

    // ---------- v2.4: background playback ----------
    void requestNotificationPermission() {
        try {
            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                            != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{"android.permission.POST_NOTIFICATIONS"}, 42);
            }
        } catch (Exception ignored) {}
    }
    boolean startBackgroundPlayback() {
        try {
            // v3.1: background = audio only, lightest first. Never
            // hand the service the muxed video/HLS stream while an
            // audio stream exists (that was the background lag).
            java.util.List<String> bgUrls = new ArrayList<>();
            if (audioOnlyUrlLow != null) bgUrls.add(audioOnlyUrlLow);
            if (hlsAudioUrl != null && !bgUrls.contains(hlsAudioUrl)) {
                bgUrls.add(hlsAudioUrl);
            }
            if (audioOnlyUrl != null && !bgUrls.contains(audioOnlyUrl)) {
                bgUrls.add(audioOnlyUrl);
            }
            // Progressive mp4 candidate next; localhost HLS manifests
            // (video) only as a true last resort.
            for (String cand : streamCandidates) {
                if (cand != null && !cand.contains("127.0.0.1")
                        && !cand.contains(".m3u8")
                        && !bgUrls.contains(cand)) bgUrls.add(cand);
            }
            for (String cand : streamCandidates) {
                if (cand != null && !bgUrls.contains(cand)) bgUrls.add(cand);
            }
            String url = bgUrls.isEmpty() ? null : bgUrls.get(0);
            String fallbackUrl = bgUrls.size() > 1 ? bgUrls.get(1) : null;
            if (url == null || url.isEmpty() || currentVideo == null) {
                return false;
            }
            int pos = currentPosMs();
            Intent i = new Intent(this, PlaybackService.class);
            i.setAction(PlaybackService.ACTION_START);
            i.putExtra("url", url);
            i.putExtra("fallbackUrl", fallbackUrl);
            i.putExtra("title", currentVideo.title);
            i.putExtra("videoId", currentVideo.ytId);
            i.putExtra("positionMs", pos);
            i.putExtra("speed", playbackSpeed);
            i.putExtra("ua",
                    "com.google.ios.youtubeproducer/0.147.945 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)");
            i.putExtra("trackingPlayback", trackingPlaybackUrl);
            i.putExtra("trackingWatchtime", trackingWatchtimeUrl);
            // v3.0: silence every in-app source BEFORE the service
            // starts, so service audio never overlaps in-app audio.
            if (videoView != null) {
                try { videoView.pause(); } catch (Exception ignored) {}
            }
            if (nativeMp != null) {
                try { nativeMp.setVolume(0f, 0f); } catch (Exception ignored) {}
            }
            if (vocalPlayer != null) vocalPlayer.setPaused(true);
            stopAudioPlayer();
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i);
            else startService(i);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    void stopBackgroundService() {
        // v3.0: release the service player synchronously on this
        // thread first; the async ACTION_STOP intent alone let the
        // service keep playing over the resumed in-app video.
        try { PlaybackService.stopNow(); } catch (Exception ignored) {}
        try {
            Intent i = new Intent(this, PlaybackService.class);
            i.setAction(PlaybackService.ACTION_STOP);
            startService(i);
        } catch (Exception ignored) {}
    }

    void stopNativePlayer() { stopNativePlayer(false); }
    void stopNativePlayer(boolean preserveMiniService) {
        stopAudioSummary(false);
        playerActive = false;
        stopAudioPlayer();
        audioOnlyOn = false;
        if (!preserveMiniService) stopBackgroundService();
        if (isFullscreen || inPip) exitFullscreenLayout();
        try { setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED); }
        catch (Exception ignored) {}
        try { getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); }
        catch (Exception ignored) {}
        noMusicOn = false;
        vocalDecodeActive = false;
        vocalWatchdogGen++;
        stopVocalPlayer();
        releaseVocalEq();
        releaseSurroundFx();
        if (audioBarsTick != null) {
            mainHandler.removeCallbacks(audioBarsTick);
            audioBarsTick = null;
        }
        focusOn = false;
        nativeMp = null;
        if (videoView != null) {
            try { videoView.stopPlayback(); } catch (Exception ignored) {}
            videoView = null;
        }
    }

    // ---------- «من غير موسيقى» vocal emphasis ----------
    // Best-effort on-device music reduction: decode the audio-only
    // stream, apply mid-side processing (keep the centre channel where
    // the voice usually sits, strongly attenuate the stereo side where
    // background music usually sits), and play it through AudioTrack
    // while the VideoView picture plays muted in sync. Toggling off
    // restores normal sound at the same position. This reduces music;
    // it cannot remove music mixed dead-centre with the voice.
    void toggleNoMusic(final Playlist p, final Video v) {
        if (!noMusicOn) {
            if (audioOnlyUrl == null || playbackSpeed != 1f) {
                noMusicOn = true;
                refreshToggleChips();
                if (nativeMp != null) {
                    try { nativeMp.setVolume(1f, 1f); } catch (Exception ignored) {}
                }
                if (!applyVocalEq()) {
                    noMusicOn = false;
                    refreshToggleChips();
                    Toast.makeText(this, "لسه بنجهز الصوت، جرّب بعد ما الفيديو يشتغل",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "تقليل الموسيقى شغال بوضع الصوت الواضح",
                            Toast.LENGTH_SHORT).show();
                }
                return;
            }
            noMusicOn = true;
            refreshToggleChips();
            // Do NOT mute yet: only mute once the processed path is
            // proven audible, so there is never a silent gap.
            int pos = videoView != null ? videoView.getCurrentPosition() : 0;
            startVocalPlayer(pos);
            Toast.makeText(this, "شغّلنا تقليل الموسيقى، الصوت هيبقى أوضح",
                    Toast.LENGTH_SHORT).show();
        } else {
            noMusicOn = false;
            vocalDecodeActive = false;
            vocalWatchdogGen++;
            refreshToggleChips();
            stopVocalPlayer(); // synchronous: track stopped+released
            releaseVocalEq();
            if (nativeMp != null) {
                try { nativeMp.setVolume(1f, 1f); } catch (Exception ignored) {}
            }
        }
    }

    // Fallback music reduction that can never go silent: keep the
    // normal muxed sound and shape it with an Equalizer on the
    // player's audio session — cut bass/treble where music sits,
    // boost the voice band. Used if the separate decode path fails.
    boolean applyVocalEq() {
        try {
            if (nativeMp == null) return false;
            releaseVocalEq();
            vocalEq = new Equalizer(0, nativeMp.getAudioSessionId());
            short bands = vocalEq.getNumberOfBands();
            short[] range = vocalEq.getBandLevelRange();
            for (short i = 0; i < bands; i++) {
                int freq = vocalEq.getCenterFreq(i) / 1000; // Hz
                short level;
                if (freq < 200) level = (short) Math.max(range[0], -1200);
                else if (freq < 400) level = -600;
                else if (freq <= 4000) level = (short) Math.min(range[1], 700);
                else level = (short) Math.max(range[0], -1000);
                vocalEq.setBandLevel(i, level);
            }
            vocalEq.setEnabled(true);
            return true;
        } catch (Exception e) {
            releaseVocalEq();
            return false;
        }
    }
    void releaseVocalEq() {
        try { if (vocalEq != null) { vocalEq.setEnabled(false); vocalEq.release(); } }
        catch (Exception ignored) {}
        vocalEq = null;
    }

    void startVocalPlayer(int positionMs) {
        stopVocalPlayer();
        releaseVocalEq();
        if (audioOnlyUrl == null) { fallbackNoMusic(); return; }
        vocalDecodeActive = true;
        final int gen = ++vocalWatchdogGen;
        final VocalFilterPlayer vp = new VocalFilterPlayer(audioOnlyUrl, positionMs,
                () -> mainHandler.post(() -> {
                    if (gen == vocalWatchdogGen && noMusicOn && playerActive) {
                        fallbackNoMusic();
                    }
                }));
        // v3.0: the decode thread waits on a latch until the main
        // thread has muted the video; only then does its AudioTrack
        // play. Native sound stays on during extraction (no silent
        // gap) yet the two sources are never audible together.
        vp.onReady = () -> mainHandler.post(() -> {
            if (gen == vocalWatchdogGen && noMusicOn && playerActive
                    && nativeMp != null) {
                try { nativeMp.setVolume(0f, 0f); } catch (Exception ignored) {}
            }
            vp.readyLatch.countDown();
        });
        vocalPlayer = vp;
        vp.start();
        if (userPaused) vp.setPaused(true);
        // Poll: mute the video only once processed PCM is audible;
        // if nothing audible within 5s, switch to the equalizer path.
        // Either way he never sits in silence.
        final long deadline = System.currentTimeMillis() + 5000;
        mainHandler.post(new Runnable() {
            @Override public void run() {
                if (gen != vocalWatchdogGen || !noMusicOn || !playerActive) return;
                if (vp.audible) {
                    if (nativeMp != null) {
                        try { nativeMp.setVolume(0f, 0f); } catch (Exception ignored) {}
                    }
                    return;
                }
                if (System.currentTimeMillis() > deadline && !userPaused) {
                    fallbackNoMusic();
                    return;
                }
                mainHandler.postDelayed(this, 400);
            }
        });
    }

    // Decode path failed/silent: restore normal sound shaped by the
    // voice equalizer so music is reduced but voice is always audible.
    void fallbackNoMusic() {
        vocalWatchdogGen++;
        vocalDecodeActive = false;
        stopVocalPlayer();
        if (nativeMp != null) {
            try { nativeMp.setVolume(1f, 1f); } catch (Exception ignored) {}
        }
        if (applyVocalEq()) {
            Toast.makeText(this, "تقليل الموسيقى شغال بوضع الصوت الواضح",
                    Toast.LENGTH_SHORT).show();
        } else {
            noMusicOn = false;
            refreshToggleChips();
            Toast.makeText(this, "تقليل الموسيقى ما نفعش في الفيديو ده، رجعنا الصوت العادي",
                    Toast.LENGTH_LONG).show();
        }
    }

    void stopVocalPlayer() {
        if (vocalPlayer != null) {
            vocalPlayer.stop();
            vocalPlayer = null;
        }
    }

    static class VocalFilterPlayer {
        final String url;
        final int startMs;
        final Runnable onError;
        volatile boolean stopped = false;
        volatile boolean paused = false;
        volatile boolean audible = false;
        volatile boolean readySignalled = false;
        Runnable onReady;
        final java.util.concurrent.CountDownLatch readyLatch =
                new java.util.concurrent.CountDownLatch(1);
        Thread thread;
        AudioTrack track;

        VocalFilterPlayer(String url, int startMs, Runnable onError) {
            this.url = url; this.startMs = startMs; this.onError = onError;
        }
        void setPaused(boolean p) {
            paused = p;
            try {
                if (track != null) {
                    if (p) track.pause();
                    // Never start before the ready latch: the video
                    // must be muted first (v3.0 single-source rule).
                    else if (readySignalled) track.play();
                }
            } catch (Exception ignored) {}
        }
        void stop() {
            stopped = true;
            readyLatch.countDown();
            // Synchronous silence: pause+flush+stop+release now, so
            // buffered PCM cannot overlap the next source.
            try {
                if (track != null) {
                    track.pause(); track.flush(); track.stop();
                    track.release(); track = null;
                }
            } catch (Exception ignored) {}
            if (thread != null) thread.interrupt();
        }
        void start() {
            thread = new Thread(this::run, "vocal-filter");
            thread.setDaemon(true);
            thread.start();
        }
        void run() {
            MediaExtractor extractor = new MediaExtractor();
            MediaCodec codec = null;
            boolean failed = false;
            try {
                // googlevideo can reject header-less extractor requests;
                // present the same UA family that obtained the stream.
                java.util.Map<String, String> headers = new java.util.HashMap<>();
                headers.put("User-Agent",
                    "com.google.ios.youtubeproducer/0.147.945 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)");
                headers.put("Referer", "https://www.youtube.com/");
                extractor.setDataSource(url, headers);
                int audioTrack = -1;
                MediaFormat format = null;
                for (int i = 0; i < extractor.getTrackCount(); i++) {
                    MediaFormat f = extractor.getTrackFormat(i);
                    String mime = f.getString(MediaFormat.KEY_MIME);
                    if (mime != null && mime.startsWith("audio/")) {
                        audioTrack = i; format = f; break;
                    }
                }
                if (audioTrack < 0 || format == null) { failed = true; return; }
                extractor.selectTrack(audioTrack);
                if (startMs > 0) {
                    extractor.seekTo(startMs * 1000L,
                            MediaExtractor.SEEK_TO_CLOSEST_SYNC);
                }
                int sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                int channels = format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                        ? format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
                String mime = format.getString(MediaFormat.KEY_MIME);
                codec = MediaCodec.createDecoderByType(mime);
                codec.configure(format, null, null, 0);
                codec.start();
                int channelMask = channels >= 2
                        ? AudioFormat.CHANNEL_OUT_STEREO
                        : AudioFormat.CHANNEL_OUT_MONO;
                int minBuf = AudioTrack.getMinBufferSize(sampleRate, channelMask,
                        AudioFormat.ENCODING_PCM_16BIT);
                track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setSampleRate(sampleRate)
                                .setChannelMask(channelMask)
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .build())
                        .setBufferSizeInBytes(Math.max(minBuf, sampleRate))
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build();
                if (stopped) return;
                // Wait until main thread muted the video (or timeout)
                // before any processed PCM becomes audible.
                if (onReady != null) {
                    onReady.run();
                    readyLatch.await(2, java.util.concurrent.TimeUnit.SECONDS);
                }
                readySignalled = true;
                if (stopped) return;
                if (!paused && track != null) track.play();
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                boolean inputDone = false;
                while (!stopped) {
                    if (paused) { Thread.sleep(80); continue; }
                    if (!inputDone) {
                        int inIdx = codec.dequeueInputBuffer(10000);
                        if (inIdx >= 0) {
                            ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                            int size = extractor.readSampleData(inBuf, 0);
                            if (size < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0,
                                        MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                inputDone = true;
                            } else {
                                codec.queueInputBuffer(inIdx, 0, size,
                                        extractor.getSampleTime(), 0);
                                extractor.advance();
                            }
                        }
                    }
                    int outIdx = codec.dequeueOutputBuffer(info, 10000);
                    if (outIdx >= 0) {
                        ByteBuffer outBuf = codec.getOutputBuffer(outIdx);
                        byte[] pcm = new byte[info.size];
                        outBuf.position(info.offset);
                        outBuf.get(pcm, 0, info.size);
                        if (channels >= 2) processMidSide(pcm);
                        if (!stopped && !paused && track != null) {
                            int written = track.write(pcm, 0, pcm.length);
                            if (written > 0) {
                                // Confirm non-silent PCM actually played.
                                for (int i = 1; i < pcm.length; i += 2) {
                                    if (pcm[i] != 0) { audible = true; break; }
                                }
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false);
                        if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break;
                    } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        // Keep initial AudioTrack config; AAC output format
                        // matches the track format in practice.
                    }
                }
            } catch (Exception e) {
                if (!stopped) failed = true;
            } finally {
                try { if (codec != null) { codec.stop(); codec.release(); } }
                catch (Exception ignored) {}
                try { extractor.release(); } catch (Exception ignored) {}
                try { if (track != null) { track.stop(); track.release(); } }
                catch (Exception ignored) {}
                track = null;
                if (failed && !stopped && onError != null) onError.run();
            }
        }
        // Keep centre (voice), attenuate stereo side (music) to 12%.
        static void processMidSide(byte[] pcm) {
            for (int i = 0; i + 3 < pcm.length; i += 4) {
                int l = (short) ((pcm[i] & 0xff) | (pcm[i + 1] << 8));
                int r = (short) ((pcm[i + 2] & 0xff) | (pcm[i + 3] << 8));
                int mid = (l + r) / 2;
                int side = (l - r) / 2;
                int nl = clamp(mid + (int) (side * 0.12));
                int nr = clamp(mid - (int) (side * 0.12));
                pcm[i] = (byte) (nl & 0xff);
                pcm[i + 1] = (byte) ((nl >> 8) & 0xff);
                pcm[i + 2] = (byte) (nr & 0xff);
                pcm[i + 3] = (byte) ((nr >> 8) & 0xff);
            }
        }
        static int clamp(int v) {
            return Math.max(-32768, Math.min(32767, v));
        }
    }

    void setStreamUri(String url) {
        if (videoView == null || url == null || url.isEmpty())
            throw new IllegalStateException("no stream");
        // googlevideo segment URLs can reject unknown user agents;
        // present the same UA family that obtained the stream.
        java.util.Map<String, String> headers = new java.util.HashMap<>();
        headers.put("User-Agent",
                "com.google.ios.youtubeproducer/0.147.945 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)");
        headers.put("Referer", "https://www.youtube.com/");
        videoView.setVideoURI(Uri.parse(url), headers);
    }

    // Validate a candidate before handing it to VideoView: HLS variant
    // playlists must fetch as #EXTM3U with a fetchable first segment;
    // direct mp4 must answer a range request. Mimic a plain player UA.
    boolean validateStreamUrl(String url) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(5000); conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent",
                    "com.google.ios.youtubeproducer/0.147.945 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)");
            boolean isHls = url.contains("hls_playlist") || url.contains("hls_variant")
                    || url.contains(".m3u8") || url.contains("/manifest/");
            if (!isHls) conn.setRequestProperty("Range", "bytes=0-1023");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 400) { conn.disconnect(); return false; }
            InputStream in = conn.getInputStream();
            byte[] buf = new byte[8192];
            int n = in.read(buf);
            in.close(); conn.disconnect();
            if (n <= 0) return false;
            if (isHls) {
                String head = new String(buf, 0, n, "UTF-8");
                if (!head.contains("#EXTM3U")) return false;
                // Also check the first segment is fetchable when visible.
                for (String line : head.split("\\n")) {
                    line = line.trim();
                    if (line.startsWith("http")) {
                        HttpURLConnection seg = (HttpURLConnection)
                                new URL(line).openConnection();
                        seg.setConnectTimeout(5000); seg.setReadTimeout(5000);
                        seg.setRequestProperty("User-Agent",
                                "com.google.ios.youtubeproducer/0.147.945 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)");
                        seg.setRequestProperty("Range", "bytes=0-1023");
                        int sc = seg.getResponseCode();
                        seg.disconnect();
                        return sc >= 200 && sc < 400;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- stream extraction (InnerTube) ----------
    // Tries several client contexts; returns an HLS manifest URL or a
    // progressive mp4 URL, or null. Also captures playback/watchtime
    // tracking URLs so a signed-in view can register in history.
    // Returns candidate stream URLs in preference order. For HLS we do
    // NOT hand VideoView the master manifest: videos with subtitle
    // renditions (e.g. أسماء الله الحسنى) make Android's MediaPlayer
    // HLS parser fail on the master playlist (SUBTITLES="vtt" +
    // timedtext EXT-X-MEDIA entries), which caused the web fallback.
    // Instead we parse the master ourselves and return direct variant
    // playlist URLs (360p first, then 480p, 240p), which are clean
    // muxed VOD playlists. Progressive mp4 and the raw master are kept
    // as later candidates.
    List<String> extractStreamCandidates(String videoId) {
        CachedStream cached = streamCache.get(videoId);
        if (cached != null && System.currentTimeMillis() - cached.at < 3L * 3600 * 1000
                && !cached.candidates.isEmpty()) {
            audioOnlyUrl = cached.audio; progressiveUrl = cached.progressive;
            audioOnlyUrlLow = cached.audioLow;
            hlsAudioUrl = cached.hlsAudio;
            trackingPlaybackUrl = cached.pb;
            trackingWatchtimeUrl = cached.wt;
            if (cached.qualities != null) {
                qualityUrls = new LinkedHashMap<>(cached.qualities);
                availableQualities = new ArrayList<>(qualityUrls.keySet());
                currentQuality = preferredQuality(availableQualities);
            }
            if (cached.author != null && !cached.author.isEmpty()) {
                onChannelKnown(videoId, cached.author, cached.channelId);
            }
            return new ArrayList<>(cached.candidates);
        }
        List<String> out = new ArrayList<>();
        lastExtractError = "";
        String[][] clients = {
            // name, version, userAgent, clientId, extraJson
            {"IOS_PRODUCER", "0.147.945",
             "com.google.ios.youtubeproducer/0.147.945 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
             "92", "\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone16,2\",\"osName\":\"iPhone\",\"osVersion\":\"18.3.2.22D82\""},
            {"ANDROID_VR", "1.60.19",
             "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
             "28", "\"deviceMake\":\"Oculus\",\"deviceModel\":\"Quest 3\",\"androidSdkVersion\":32,\"osName\":\"Android\",\"osVersion\":\"12L\""},
            {"IOS", "21.26.4",
             "com.google.ios.youtube/21.26.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
             "5", "\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone16,2\",\"osName\":\"iPhone\",\"osVersion\":\"18.3.2.22D82\""},
            {"ANDROID", "21.26.364",
             "com.google.android.youtube/21.26.364 (Linux; U; Android 11) gzip",
             "3", "\"androidSdkVersion\":30,\"osName\":\"Android\",\"osVersion\":\"11\""},
            {"IOS_PRODUCER", "0.147.902",
             "com.google.ios.youtubeproducer/0.147.902 (iPhone15,3; U; CPU iOS 17_5_1 like Mac OS X;)",
             "92", "\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone15,3\",\"osName\":\"iPhone\",\"osVersion\":\"17.5.1.21F90\""},
            {"ANDROID_VR", "1.61.48",
             "com.google.android.apps.youtube.vr.oculus/1.61.48 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
             "28", "\"deviceMake\":\"Oculus\",\"deviceModel\":\"Quest 3\",\"androidSdkVersion\":32,\"osName\":\"Android\",\"osVersion\":\"12L\""},
            {"IOS", "20.11.6",
             "com.google.ios.youtube/20.11.6 (iPhone15,3; U; CPU iOS 17_5_1 like Mac OS X;)",
             "5", "\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone15,3\",\"osName\":\"iPhone\",\"osVersion\":\"17.5.1.21F90\""},
        };
        // Signed-in cookies sometimes trigger bot-checks on some clients
        // and help on others, so try every client both ways. Collect
        // candidates from all of them (validated), not just the first.
        boolean[] authModes = {true, false};
        for (int attempt = 0; attempt < 2 && out.isEmpty(); attempt++) {
            if (attempt > 0) {
                try { Thread.sleep(800L); } catch (Exception ignored) {}
            }
            for (String[] c : clients) {
                for (boolean useAuth : authModes) {
                    if (!out.isEmpty()) break;
                    try {
                        JSONObject resp = innertubePlayer(videoId, c, useAuth);
                        if (resp == null) continue;
                        JSONObject ps = resp.optJSONObject("playabilityStatus");
                        String status = ps == null ? "?" : ps.optString("status");
                        if (!"OK".equals(status)) {
                            lastExtractError = c[0] + ": " + status;
                            continue;
                        }
                        JSONObject vd = resp.optJSONObject("videoDetails");
                        if (vd != null) {
                            onChannelKnown(videoId, vd.optString("author", ""),
                                    vd.optString("channelId", ""));
                        }
                        JSONObject sd = resp.optJSONObject("streamingData");
                        if (sd == null) {
                            lastExtractError = c[0] + ": no streamingData";
                            continue;
                        }
                        JSONArray adaptive = sd.optJSONArray("adaptiveFormats");
                        if (adaptive != null && audioOnlyUrl == null) {
                            String a140 = null, a139 = null, aAny = null;
                            for (int i = 0; i < adaptive.length(); i++) {
                                JSONObject f = adaptive.getJSONObject(i);
                                String fu = f.optString("url", "");
                                if (fu.isEmpty()) continue;
                                if (!f.optString("mimeType", "").startsWith("audio/mp4")) continue;
                                int itag = f.optInt("itag");
                                if (itag == 140) a140 = fu;
                                else if (itag == 139) a139 = fu;
                                else if (aAny == null) aAny = fu;
                            }
                            audioOnlyUrl = a140 != null ? a140
                                    : (a139 != null ? a139 : aAny);
                            // Background prefers the lightest stream
                            // (139) so it never stutters on weak net.
                            audioOnlyUrlLow = a139 != null ? a139
                                    : (a140 != null ? a140 : aAny);
                        }
                        // Light but safe first: progressive mp4 itag 18
                        // (360p single file), then HLS AAC-LC variants
                        // (360p/240p; HE-AAC variants filtered out after
                        // the v1.7 exit-on-open), heavier as fallbacks.
                        // No pre-validation: it delayed start by seconds;
                        // the player's error listener advances candidates.
                        List<String> found = new ArrayList<>();
                        String hls = sd.optString("hlsManifestUrl", "");
                        Map<Integer, String> qmap = hls.isEmpty()
                                ? new LinkedHashMap<>()
                                : hlsQualityManifests(hls, c[2]);
                        String f22 = null, f18 = null, fAny = null;
                        JSONArray formats = sd.optJSONArray("formats");
                        if (formats != null) {
                            for (int i = 0; i < formats.length(); i++) {
                                JSONObject f = formats.getJSONObject(i);
                                String fu = f.optString("url", "");
                                if (fu.isEmpty()) continue;
                                int itag = f.optInt("itag");
                                if (itag == 22) f22 = fu;
                                else if (itag == 18) f18 = fu;
                                else if (fAny == null && f.optString("mimeType", "")
                                        .startsWith("video/mp4")) fAny = fu;
                            }
                        }
                        // Muxed quality manifests first (sound guaranteed
                        // via the audio rendition in the cleaned master),
                        // starting at his remembered quality. Progressive
                        // mp4 (also muxed) next, raw master last. Bare
                        // variant playlists are NEVER candidates: they
                        // are video-only and play silent.
                        if (!qmap.isEmpty()) {
                            qualityUrls = new LinkedHashMap<>(qmap);
                            availableQualities = new ArrayList<>(qmap.keySet());
                            currentQuality = preferredQuality(availableQualities);
                            for (int h : qualityOrder(availableQualities)) {
                                found.add(qmap.get(h));
                            }
                        }
                        progressiveUrl = f18 != null ? f18
                                : (fAny != null ? fAny : f22);
                        if (f18 != null) found.add(f18);
                        if (fAny != null) found.add(fAny);
                        if (f22 != null) found.add(f22);
                        if (!hls.isEmpty()) found.add(hls);
                        // Minimal validation of the first candidate only
                        // (fetchable playlist/segment) to avoid handing
                        // VideoView a dead URL, without v1.6's slow
                        // validate-everything delay. If it fails, drop it.
                        if (!found.isEmpty() && !validateStreamUrl(found.get(0))) {
                            found.remove(0);
                        }
                        boolean anyValid = !found.isEmpty();
                        for (String u : found) {
                            if (!out.contains(u)) out.add(u);
                            if (out.size() >= 10) break;
                        }
                        if (anyValid) {
                            JSONObject tracking = resp.optJSONObject("playbackTracking");
                            if (tracking != null) {
                                JSONObject pb = tracking.optJSONObject("videostatsPlaybackUrl");
                                if (pb != null) trackingPlaybackUrl = pb.optString("baseUrl", null);
                                JSONObject wt = tracking.optJSONObject("videostatsWatchtimeUrl");
                                if (wt != null) trackingWatchtimeUrl = wt.optString("baseUrl", null);
                            }
                        }
                        if (!out.isEmpty()) {
                            CachedStream cs = new CachedStream();
                            cs.candidates = new ArrayList<>(out);
                            cs.qualities = new LinkedHashMap<>(qualityUrls);
                            cs.audio = audioOnlyUrl; cs.progressive = progressiveUrl;
                            cs.audioLow = audioOnlyUrlLow;
                            cs.hlsAudio = hlsAudioUrl;
                            cs.pb = trackingPlaybackUrl;
                            cs.wt = trackingWatchtimeUrl;
                            cs.author = channelName;
                            cs.channelId = channelId;
                            cs.at = System.currentTimeMillis();
                            streamCache.put(videoId, cs);
                            return out;
                        }
                    } catch (Exception e) {
                        lastExtractError = c[0] + ": " + e.getClass().getSimpleName();
                    }
                }
            }
        }
        if (out.isEmpty() && lastExtractError.isEmpty()) {
            lastExtractError = "no stream";
        }
        return out;
    }

    int preferredQuality(List<Integer> heights) {
        if (heights == null || heights.isEmpty()) return 0;
        int want = prefs != null ? prefs.getInt("quality", 360) : 360;
        if (heights.contains(want)) return want;
        int[] pref = {360, 240, 480, 144, 720, 1080};
        for (int h : pref) if (heights.contains(h)) return h;
        return heights.get(0);
    }

    // Candidate order: his quality first, then nearest lighter ones
    // (smooth on his phone), then heavier fallbacks.
    List<Integer> qualityOrder(List<Integer> heights) {
        List<Integer> order = new ArrayList<>();
        int first = preferredQuality(heights);
        if (first > 0) order.add(first);
        int[] pref = {360, 240, 480, 144, 720, 1080, 2160};
        for (int h : pref) {
            if (heights.contains(h) && !order.contains(h)) order.add(h);
        }
        for (int h : heights) if (!order.contains(h)) order.add(h);
        return order;
    }

    static String hlsAttr(String line, String name) {
        String key = name + "=\"";
        int i = line.indexOf(key);
        if (i < 0) {
            key = name + "=";
            i = line.indexOf(key);
            if (i < 0) return null;
            String rest = line.substring(i + key.length());
            int comma = rest.indexOf(',');
            return (comma >= 0 ? rest.substring(0, comma) : rest).trim();
        }
        int j = line.indexOf('"', i + key.length());
        return j > i ? line.substring(i + key.length(), j) : null;
    }

    // Parse YouTube's HLS master and build, per quality height, a
    // cleaned single-variant master manifest served from localhost.
    // Why: each variant playlist is VIDEO-ONLY; audio is a separate
    // EXT-X-MEDIA rendition (AUDIO="234", AAC-LC itag 140) that only
    // the master references, so a bare variant URL plays silent
    // (v1.6-v1.8 bug). The raw master has sound but its SUBTITLES="vtt"
    // timedtext renditions break Android's HLS parser on some videos
    // (أسماء الله الحسنى). The cleaned master keeps exactly one
    // AAC-LC variant + its audio rendition and drops subtitles, so
    // VideoView gets muxed sound at exactly the chosen quality.
    // HE-AAC (mp4a.40.5, AUDIO="233") variants are excluded: they
    // were implicated in the v1.7 exit-on-open.
    Map<Integer, String> hlsQualityManifests(String masterUrl, String ua) {
        Map<Integer, String> result = new LinkedHashMap<>();
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(masterUrl).openConnection();
            conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", ua);
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] b = new byte[16384]; int n;
            while ((n = in.read(b)) > 0) buf.write(b, 0, n);
            in.close(); conn.disconnect();
            String[] lines = buf.toString("UTF-8").split("\\n");
            Map<String, String> audioRenditions = new HashMap<>();
            for (String raw : lines) {
                String line = raw.trim();
                if (line.startsWith("#EXT-X-MEDIA")
                        && "AUDIO".equals(hlsAttr(line, "TYPE"))) {
                    String gid = hlsAttr(line, "GROUP-ID");
                    if (gid != null) audioRenditions.put(gid, line);
                }
            }
            for (int i = 0; i + 1 < lines.length; i++) {
                String line = lines[i].trim();
                if (!line.startsWith("#EXT-X-STREAM-INF")) continue;
                String url = lines[i + 1].trim();
                if (!url.startsWith("http")) continue;
                String codecs = hlsAttr(line, "CODECS");
                // Only variants whose CODECS include AAC-LC audio.
                if (codecs == null || !codecs.contains("mp4a.40.2")) continue;
                if (codecs.contains("mp4a.40.5")) continue;
                String audioGroup = hlsAttr(line, "AUDIO");
                if (audioGroup == null
                        || !audioRenditions.containsKey(audioGroup)) continue;
                // v3.1: remember the AAC-LC audio rendition playlist
                // itself; background playback can stream audio only
                // even when no adaptive itag 139/140 was returned.
                if (hlsAudioUrl == null) {
                    String aUri = hlsAttr(audioRenditions.get(audioGroup), "URI");
                    if (aUri != null && aUri.startsWith("http")) {
                        hlsAudioUrl = aUri;
                    }
                }
                int height = 0;
                String res = hlsAttr(line, "RESOLUTION");
                if (res != null && res.contains("x")) {
                    try {
                        height = Integer.parseInt(
                                res.substring(res.indexOf('x') + 1).trim());
                    } catch (Exception ignored) {}
                }
                if (height <= 0 || result.containsKey(height)) continue;
                String streamInf = line
                        .replaceAll(",SUBTITLES=\"[^\"]*\"", "")
                        .replaceAll(",CLOSED-CAPTIONS=[^,]*", "");
                String cleaned = "#EXTM3U\n#EXT-X-VERSION:3\n"
                        + "#EXT-X-INDEPENDENT-SEGMENTS\n"
                        + audioRenditions.get(audioGroup) + "\n"
                        + streamInf + "\n" + url + "\n";
                String local = serveManifest(cleaned);
                if (local != null) result.put(height, local);
            }
        } catch (Exception ignored) {}
        // Present heights ascending for the picker.
        List<Integer> heights = new ArrayList<>(result.keySet());
        Collections.sort(heights);
        Map<Integer, String> sorted = new LinkedHashMap<>();
        for (int h : heights) sorted.put(h, result.get(h));
        return sorted;
    }

    String serveManifest(String content) {
        try {
            ensureManifestServer();
            if (manifestPort <= 0) return null;
            String path;
            synchronized (MainActivity.class) {
                path = "/m/" + (++manifestSeq) + ".m3u8";
            }
            manifestStore.put(path, content.getBytes("UTF-8"));
            return "http://127.0.0.1:" + manifestPort + path;
        } catch (Exception e) {
            return null;
        }
    }

    static synchronized void ensureManifestServer() throws Exception {
        if (manifestServer != null && !manifestServer.isClosed()) return;
        manifestServer = new ServerSocket(0, 50,
                java.net.InetAddress.getByName("127.0.0.1"));
        manifestPort = manifestServer.getLocalPort();
        Thread t = new Thread(() -> {
            while (manifestServer != null && !manifestServer.isClosed()) {
                Socket sock = null;
                try {
                    sock = manifestServer.accept();
                    BufferedReader rd = new BufferedReader(
                            new InputStreamReader(sock.getInputStream(), "UTF-8"));
                    String req = rd.readLine();
                    String path = null;
                    if (req != null) {
                        String[] parts = req.split(" ");
                        if (parts.length >= 2) path = parts[1];
                    }
                    byte[] body = path != null ? manifestStore.get(path) : null;
                    OutputStream os = sock.getOutputStream();
                    if (body == null) {
                        os.write(("HTTP/1.1 404 Not Found\r\n"
                                + "Content-Length: 0\r\n\r\n").getBytes("UTF-8"));
                    } else {
                        os.write(("HTTP/1.1 200 OK\r\n"
                                + "Content-Type: application/vnd.apple.mpegurl\r\n"
                                + "Content-Length: " + body.length + "\r\n"
                                + "Connection: close\r\n\r\n").getBytes("UTF-8"));
                        os.write(body);
                    }
                    os.flush();
                } catch (Exception ignored) {
                } finally {
                    try { if (sock != null) sock.close(); } catch (Exception ignored) {}
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }

    // ---------- «الجودة» quality picker ----------
    void showQualityPicker(final Playlist p, final Video v) {
        if (availableQualities.isEmpty() || qualityUrls.isEmpty()) {
            Toast.makeText(this, "الجودات لسه بتتجهز، جرّب بعد ما الفيديو يشتغل",
                    Toast.LENGTH_LONG).show();
            return;
        }
        final List<Integer> heights = new ArrayList<>(availableQualities);
        Collections.sort(heights);
        String[] items = new String[heights.size()];
        int checked = -1;
        for (int i = 0; i < heights.size(); i++) {
            items[i] = heights.get(i) + "p"
                    + (heights.get(i) == currentQuality ? "  ✓" : "");
            if (heights.get(i) == currentQuality) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle("اختار الجودة")
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    dialog.dismiss();
                    switchQuality(p, v, heights.get(which));
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    void switchQuality(final Playlist p, final Video v, int height) {
        String url = qualityUrls.get(height);
        if (url == null || videoView == null) return;
        if (height == currentQuality && videoView.isPlaying()) {
            Toast.makeText(this, "إنت على " + height + "p أصلًا",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        prefs.edit().putInt("quality", height).apply();
        currentQuality = height;
        if (qualityBtn != null) qualityBtn.setText("الجودة\n" + height + "p");
        syncOverlayQualitySpeed();
        // Keep his place: onPrepared seeks back to resumePosMs.
        saveCurrentPosition();
        try { resumePosMs = videoView.getCurrentPosition(); }
        catch (Exception ignored) { resumePosMs = 0; }
        if (resumePosMs < 5000) {
            int keep = pendingResumeMs > 0 ? pendingResumeMs
                    : prefs.getInt("pos_" + v.ytId, 0);
            if (keep >= 5000) resumePosMs = keep;
        }
        int idx = streamCandidates.indexOf(url);
        if (idx >= 0) streamCandidateIdx = idx;
        try {
            setStreamUri(url);
            videoView.requestFocus();
            Toast.makeText(this, "بنبدّل لجودة " + height + "p",
                    Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "ما عرفناش نبدّل الجودة، الفيديو زي ما هو",
                    Toast.LENGTH_LONG).show();
        }
    }

    // ---------- «تلخيص الفيديو» summarize ----------
    // Fetches the video's captions (InnerTube timedtext via the IOS /
    // ANDROID clients, which expose captionTracks) and shows an
    // extractive summary: the key sentences scored by word frequency.
    // If the video has no captions, falls back to sharing the video
    // to لولو on WhatsApp with «لولو لخصيلي الفيديو ده».
    void summarizeVideo(final Video v) {
        String cached = prefs.getString("summary_" + v.ytId, "");
        if (!cached.isEmpty()) { showSummaryDialog(v, cached); return; }
        Toast.makeText(this, "بنجهز التلخيص هنا جوّه التطبيق...", Toast.LENGTH_SHORT).show();
        netPool.execute(() -> {
            String summary = null;
            try { summary = fetchCaptionSummary(v.ytId, v.title); }
            catch (Exception ignored) {}
            final String result = summary;
            mainHandler.post(() -> {
                if (result != null && !result.trim().isEmpty()) {
                    prefs.edit().putString("summary_" + v.ytId, result).apply();
                    showSummaryDialog(v, result);
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle("تلخيص الفيديو")
                            .setMessage("الفيديو ده مالوش ترجمة متاحة أقدر ألخص منها "
                                    + "جوّه التطبيق، حتى بعد ما جربنا كل الترجمات "
                                    + "واللغات المتاحة. تقدر تكتب ملاحظتك تحت الفيديو "
                                    + "أو تفتح وضع القراءة لملاحظاتك وعلاماتك.")
                            .setPositiveButton("تمام", null)
                            .show();
                }
            });
        });
    }
    void showSummaryDialog(final Video v, String result) {
        ScrollView sv = new ScrollView(this);
        TextView body = tv(result, 16, TEXT, false);
        body.setLineSpacing(dp(4), 1.15f);
        body.setPadding(dp(20), dp(16), dp(20), dp(16));
        sv.addView(body);
        new AlertDialog.Builder(this)
                .setTitle("تلخيص الفيديو")
                .setView(sv)
                .setNeutralButton(ttsSpeaking ? "وقف الصوت" : "اسمعه صوتيًا",
                        (d, w) -> toggleAudioSummary(v))
                .setPositiveButton("قفل", null)
                .show();
    }

    void shareToLolo(Video v) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, "لولو لخصيلي الفيديو ده\n"
                    + v.title + "\nhttps://youtu.be/" + v.ytId);
            suppressBgOnce = true;
            startActivity(Intent.createChooser(send, "ابعت للولو"));
        } catch (Exception e) {
            Toast.makeText(this, "ما عرفناش نفتح المشاركة", Toast.LENGTH_LONG).show();
        }
    }

    String fetchCaptionSummary(String videoId, String title) throws Exception {
        String[][] capClients = {
            {"IOS", "21.26.4",
             "com.google.ios.youtube/21.26.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
             "5", "\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone16,2\",\"osName\":\"iPhone\",\"osVersion\":\"18.3.2.22D82\""},
            {"ANDROID", "21.26.364",
             "com.google.android.youtube/21.26.364 (Linux; U; Android 11) gzip",
             "3", "\"androidSdkVersion\":30,\"osName\":\"Android\",\"osVersion\":\"11\""},
            {"ANDROID_VR", "1.65.10",
             "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
             "28", "\"androidSdkVersion\":32,\"osName\":\"Android\",\"osVersion\":\"12L\""},
            {"WEB", "2.20250101.00.00", CHROME_UA,
             "1", "\"osName\":\"Windows\",\"osVersion\":\"10.0\""},
        };
        // Collect tracks from EVERY client/auth combo, deduped by
        // language+kind, so a track one client hides still gets tried.
        java.util.LinkedHashMap<String, JSONObject> trackMap =
                new java.util.LinkedHashMap<>();
        String usedUa = capClients[0][2];
        for (String[] c : capClients) {
            for (boolean useAuth : new boolean[]{false, true}) {
                try {
                    JSONObject resp = innertubePlayer(videoId, c, useAuth);
                    JSONObject caps = resp == null ? null
                            : resp.optJSONObject("captions");
                    JSONObject renderer = caps == null ? null
                            : caps.optJSONObject("playerCaptionsTracklistRenderer");
                    JSONArray t = renderer == null ? null
                            : renderer.optJSONArray("captionTracks");
                    if (t != null) for (int i = 0; i < t.length(); i++) {
                        JSONObject tr = t.getJSONObject(i);
                        String key = tr.optString("languageCode", "") + "|"
                                + tr.optString("kind", "");
                        if (!trackMap.containsKey(key)) {
                            trackMap.put(key, tr); usedUa = c[2];
                        }
                    }
                } catch (Exception ignored) {}
            }
        }
        if (trackMap.isEmpty()) return null;
        // Order: Arabic manual, Arabic auto, English manual, English
        // auto, then every other language. Try each until text comes.
        java.util.List<JSONObject> ordered =
                new java.util.ArrayList<>(trackMap.values());
        Collections.sort(ordered, (a, b2) -> {
            java.util.function.ToIntFunction<JSONObject> score = t -> {
                String lang = t.optString("languageCode", "");
                boolean asr = "asr".equals(t.optString("kind", ""));
                if (lang.startsWith("ar")) return asr ? 3 : 4;
                if (lang.startsWith("en")) return asr ? 1 : 2;
                return 0;
            };
            return score.applyAsInt(b2) - score.applyAsInt(a);
        });
        for (JSONObject track : ordered) {
            String base = track.optString("baseUrl", "");
            if (base.isEmpty()) continue;
            // Plain track first; if it is not Arabic, also try
            // YouTube's auto-translate to Arabic (tlang=ar).
            String[] urls = track.optString("languageCode", "").startsWith("ar")
                    ? new String[]{base}
                    : new String[]{base + (base.contains("?") ? "&" : "?") + "tlang=ar", base};
            for (String u0 : urls) {
                try {
                    String url = u0 + (u0.contains("?") ? "&" : "?") + "fmt=json3";
                    HttpURLConnection conn =
                            (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
                    conn.setRequestProperty("User-Agent", usedUa);
                    InputStream in = conn.getInputStream();
                    ByteArrayOutputStream buf = new ByteArrayOutputStream();
                    byte[] b = new byte[16384]; int n;
                    while ((n = in.read(b)) > 0) buf.write(b, 0, n);
                    in.close(); conn.disconnect();
                    JSONObject json = new JSONObject(buf.toString("UTF-8"));
                    JSONArray events = json.optJSONArray("events");
                    if (events == null) continue;
                    StringBuilder text = new StringBuilder();
                    for (int i = 0; i < events.length(); i++) {
                        JSONArray segs = events.getJSONObject(i).optJSONArray("segs");
                        if (segs == null) continue;
                        for (int j = 0; j < segs.length(); j++) {
                            String utf8 = segs.getJSONObject(j).optString("utf8", "");
                            if (!utf8.isEmpty()) text.append(utf8).append(' ');
                        }
                    }
                    String sum = extractiveSummary(text.toString(), title);
                    if (sum != null && !sum.trim().isEmpty()) return sum;
                } catch (Exception ignored) {}
            }
        }
        return null;
    }

    // Timed caption cues for the الترجمة overlay: same track choice
    // as the summary (Arabic manual, Arabic auto, English, any).
    // Returns parallel lists via captionTimes/captionTexts fields of
    // a throwaway holder pattern: [times, texts] as Object[].
    Object[] fetchCaptionCues(String videoId) throws Exception {
        String[][] capClients = {
            {"IOS", "21.26.4",
             "com.google.ios.youtube/21.26.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
             "5", "\"deviceMake\":\"Apple\",\"deviceModel\":\"iPhone16,2\",\"osName\":\"iPhone\",\"osVersion\":\"18.3.2.22D82\""},
            {"ANDROID", "21.26.364",
             "com.google.android.youtube/21.26.364 (Linux; U; Android 11) gzip",
             "3", "\"androidSdkVersion\":30,\"osName\":\"Android\",\"osVersion\":\"11\""},
        };
        JSONArray tracks = null;
        String usedUa = capClients[0][2];
        for (String[] c : capClients) {
            for (boolean useAuth : new boolean[]{false, true}) {
                try {
                    JSONObject resp = innertubePlayer(videoId, c, useAuth);
                    JSONObject caps = resp == null ? null
                            : resp.optJSONObject("captions");
                    JSONObject renderer = caps == null ? null
                            : caps.optJSONObject("playerCaptionsTracklistRenderer");
                    JSONArray t = renderer == null ? null
                            : renderer.optJSONArray("captionTracks");
                    if (t != null && t.length() > 0) {
                        tracks = t; usedUa = c[2]; break;
                    }
                } catch (Exception ignored) {}
            }
            if (tracks != null) break;
        }
        if (tracks == null) return null;
        JSONObject best = null;
        int bestScore = -1;
        for (int i = 0; i < tracks.length(); i++) {
            JSONObject t = tracks.getJSONObject(i);
            String lang = t.optString("languageCode", "");
            boolean asr = "asr".equals(t.optString("kind", ""));
            int score = lang.startsWith("ar") ? (asr ? 3 : 4)
                    : (lang.startsWith("en") ? 2 : 1);
            if (score > bestScore) { bestScore = score; best = t; }
        }
        if (best == null) return null;
        String base = best.optString("baseUrl", "");
        if (base.isEmpty()) return null;
        String url = base + (base.contains("?") ? "&" : "?") + "fmt=json3";
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", usedUa);
        InputStream in = conn.getInputStream();
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] b = new byte[16384]; int n;
        while ((n = in.read(b)) > 0) buf.write(b, 0, n);
        in.close(); conn.disconnect();
        JSONObject json = new JSONObject(buf.toString("UTF-8"));
        JSONArray events = json.optJSONArray("events");
        if (events == null) return null;
        List<long[]> times = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (int i = 0; i < events.length(); i++) {
            JSONObject ev = events.getJSONObject(i);
            JSONArray segs = ev.optJSONArray("segs");
            if (segs == null) continue;
            StringBuilder cue = new StringBuilder();
            for (int j = 0; j < segs.length(); j++) {
                cue.append(segs.getJSONObject(j).optString("utf8", ""));
            }
            String cueText = cue.toString().replace("\n", " ")
                    .replaceAll("\\s+", " ").trim();
            if (cueText.isEmpty()) continue;
            long start = ev.optLong("tStartMs", -1);
            long dur = ev.optLong("dDurationMs", 3000);
            if (start < 0) continue;
            times.add(new long[]{start, start + Math.max(dur, 800)});
            texts.add(cueText);
        }
        if (times.isEmpty()) return null;
        return new Object[]{times, texts};
    }

    // Rich structured extractive summary (v2.3): core idea, 8-12 key
    // points covering the whole video in order (best sentence from
    // each segment of the transcript), and practical steps when the
    // video contains actionable advice. Extractive, not AI-written:
    // sentences come from the captions themselves, cleaned of filler
    // and repetition, so quality follows caption quality.
    String cleanCaptionText(String raw) {
        String text = raw.replaceAll("\\[[^\\]]*\\]", " ")
                .replaceAll("\\([^)]*\\)", " ")
                .replace(">>", " ")
                .replaceAll("https?://\\S+", " ")
                .replaceAll("\\s+", " ").trim();
        Set<String> filler = new HashSet<>();
        Collections.addAll(filler, "يعني", "طبعا", "طبعاً", "بص", "شوف",
                "اه", "آه", "امم", "ممم", "كده", "كدا", "تمام", "ماشي",
                "اوكي", "أوكي", "like", "um", "uh", "yeah", "okay");
        StringBuilder out = new StringBuilder();
        String prev = "";
        for (String w : text.split(" ")) {
            String bare = w.replaceAll("[^\\p{L}\\p{N}]", "");
            if (filler.contains(bare)) continue;
            if (bare.equals(prev) && bare.length() > 2) continue; // stutter
            prev = bare;
            out.append(w).append(' ');
        }
        return out.toString().replaceAll("\\s+", " ").trim();
    }

    Set<String> wordSet(String snt) {
        Set<String> set = new HashSet<>();
        for (String w : snt.toLowerCase(Locale.US).split("[^\\p{L}\\p{N}]+")) {
            if (w.length() > 3) set.add(w);
        }
        return set;
    }
    boolean tooSimilar(String a, List<String> others) {
        Set<String> wa = wordSet(a);
        if (wa.isEmpty()) return true;
        for (String o : others) {
            Set<String> wo = wordSet(o);
            int inter = 0;
            for (String w : wa) if (wo.contains(w)) inter++;
            double j = (double) inter / Math.max(1, Math.min(wa.size(), wo.size()));
            if (j > 0.55) return true;
        }
        return false;
    }

    String extractiveSummary(String raw, String title) {
        String text = cleanCaptionText(raw);
        if (text.length() < 80) return null;
        List<String> sentences = new ArrayList<>();
        for (String part : text.split("(?<=[.؟!])\\s+")) {
            String snt = part.trim();
            if (snt.length() >= 30 && snt.length() <= 340) sentences.add(snt);
        }
        if (sentences.size() < 10) {
            // Auto-captions often lack punctuation: chunk by words.
            sentences.clear();
            String[] words = text.split(" ");
            StringBuilder chunk = new StringBuilder();
            int count = 0;
            for (String w : words) {
                chunk.append(w).append(' ');
                if (++count >= 24) {
                    sentences.add(chunk.toString().trim());
                    chunk.setLength(0); count = 0;
                }
            }
            if (chunk.length() > 50) sentences.add(chunk.toString().trim());
        }
        if (sentences.isEmpty()) return null;
        Set<String> stop = new HashSet<>();
        Collections.addAll(stop, "في", "من", "على", "إلى", "أن", "إن", "ما",
                "لا", "هو", "هي", "ده", "دي", "اللي", "عشان", "بس",
                "أو", "و", "ثم", "كان", "يكون", "مع", "عن", "بعد",
                "قبل", "عند", "لما", "لو", "مش", "أنا", "إنت", "احنا",
                "هذا", "هذه", "ذلك", "كل", "أي", "عندك", "عندنا", "the",
                "and", "that", "this", "with", "for", "you", "are", "have",
                "will", "your", "what", "when", "they", "them", "then");
        Map<String, Integer> freq = new HashMap<>();
        for (String w : text.toLowerCase(Locale.US).split("[^\\p{L}\\p{N}]+")) {
            if (w.length() > 3 && !stop.contains(w)) {
                Integer cur = freq.get(w);
                freq.put(w, cur == null ? 1 : cur + 1);
            }
        }
        String[] keyMarkers = {"المهم", "الأهم", "الأساسي", "الخلاصة",
                "الفكرة", "النتيجة", "السبب", "لذلك", "بالتالي", "أولا",
                "أولاً", "ثانيا", "ثانياً", "أخيرا", "أخيراً", "ركز",
                "خلي بالك", "انتبه", "الحقيقة", "المشكلة", "الحل",
                "important", "key", "result", "because", "finally"};
        String[] actionMarkers = {"لازم", "يجب", "ابدأ", "ابدأ", "حاول",
                "اعمل", "ركز", "تجنب", "اكتب", "حدد", "قلل", "زود",
                "مارس", "التزم", "خطوة", "خطوات", "طبق", "جرب", "امنع",
                "وقف", "شيل", "حط", "خلي", "نظم", "خطط", "راجع",
                "you should", "you need", "start", "try to", "avoid",
                "make sure", "step"};
        final double[] scores = new double[sentences.size()];
        final boolean[] actionable = new boolean[sentences.size()];
        for (int i = 0; i < sentences.size(); i++) {
            String snt = sentences.get(i);
            String low = snt.toLowerCase(Locale.US);
            double sum = 0; int counted = 0;
            for (String w : low.split("[^\\p{L}\\p{N}]+")) {
                Integer f = freq.get(w);
                if (f != null) { sum += Math.min(f, 12); counted++; }
            }
            double score = counted > 0 ? sum / counted : 0;
            // Title keywords: sentences about the video's topic win.
            if (title != null) {
                for (String w : title.toLowerCase(Locale.US)
                        .split("[^\\p{L}\\p{N}]+")) {
                    if (w.length() > 3 && !stop.contains(w)
                            && low.contains(w)) score += 0.9;
                }
            }
            // Numbers, percentages and named entities signal substance.
            if (low.matches(".*[0-9٠-٩].*")) score += 0.8;
            if (low.contains("%") || low.contains("في المية")
                    || low.contains("بالمية")) score += 0.5;
            for (String w : snt.split("\\s+")) {
                if (w.length() > 2 && Character.isUpperCase(w.charAt(0))
                        && !w.equals(w.toUpperCase(Locale.US))) score += 0.25;
            }
            // Filler / greeting / subscribe chatter is not a key point.
            String[] filler = {"اشترك", "subscribe", "لايك", "like and",
                    "أهلا بيكم", "اهلا بيكم", "welcome back", "يعني يعني",
                    "um ", "uh ", "شكرا على المشاهدة", "thanks for watching"};
            for (String f : filler) if (low.contains(f)) score -= 2.5;
            // Sweet-spot length for a key sentence.
            if (snt.length() >= 60 && snt.length() <= 220) score += 0.5;
            if (snt.length() < 45) score -= 0.6;
            for (String m : keyMarkers) if (low.contains(m)) score += 1.2;
            for (String m : actionMarkers) {
                if (low.contains(m)) { score += 0.7; actionable[i] = true; }
            }
            if (i < 3) score += 0.6;
            // Conclusion sentences often carry the takeaway.
            if (i >= sentences.size() - 3) score += 0.5;
            if (snt.length() > 260) score -= 0.8;
            scores[i] = score;
        }
        // Core idea: strongest sentence in the first third.
        int coreIdx = 0;
        int firstThird = Math.max(1, sentences.size() / 3);
        for (int i = 1; i < firstThird; i++) {
            if (scores[i] > scores[coreIdx]) coreIdx = i;
        }
        // Key points: best sentence from each segment, in order.
        int target = Math.max(4, Math.min(12, sentences.size()));
        if (sentences.size() >= 24) target = Math.max(8, target);
        List<String> points = new ArrayList<>();
        List<Integer> pointIdx = new ArrayList<>();
        for (int seg = 0; seg < target; seg++) {
            int from = seg * sentences.size() / target;
            int to = Math.max(from + 1, (seg + 1) * sentences.size() / target);
            List<Integer> cand = new ArrayList<>();
            for (int i = from; i < Math.min(to, sentences.size()); i++) {
                if (i != coreIdx) cand.add(i);
            }
            Collections.sort(cand, (a, b2) -> Double.compare(scores[b2], scores[a]));
            for (int i : cand) {
                if (!tooSimilar(sentences.get(i), points)
                        && !tooSimilar(sentences.get(i),
                                Collections.singletonList(sentences.get(coreIdx)))) {
                    points.add(sentences.get(i));
                    pointIdx.add(i);
                    break;
                }
            }
        }
        // Practical steps: actionable sentences, best first then order.
        List<Integer> act = new ArrayList<>();
        for (int i = 0; i < sentences.size(); i++) {
            if (actionable[i] && i != coreIdx) act.add(i);
        }
        Collections.sort(act, (a, b2) -> Double.compare(scores[b2], scores[a]));
        List<String> steps = new ArrayList<>();
        List<Integer> stepIdx = new ArrayList<>();
        for (int i : act) {
            if (steps.size() >= 6) break;
            if (!tooSimilar(sentences.get(i), steps)
                    && !tooSimilar(sentences.get(i), points)) {
                steps.add(sentences.get(i));
                stepIdx.add(i);
            }
        }
        if (steps.size() < 2) { steps.clear(); stepIdx.clear(); }
        else {
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < steps.size(); i++) order.add(i);
            Collections.sort(order, (a, b2) -> stepIdx.get(a) - stepIdx.get(b2));
            List<String> sorted = new ArrayList<>();
            for (int i : order) sorted.add(steps.get(i));
            steps = sorted;
        }
        StringBuilder out = new StringBuilder();
        out.append("الفكرة الأساسية:\n").append(trimPoint(sentences.get(coreIdx)));
        out.append("\n\nأهم النقاط الجوهرية:\n");
        for (int i = 0; i < points.size(); i++) {
            out.append(i + 1).append(". ").append(trimPoint(points.get(i)))
                    .append("\n");
        }
        if (!steps.isEmpty()) {
            out.append("\nمهام وخطوات عملية:\n");
            for (String st : steps) {
                out.append("• ").append(trimPoint(st)).append("\n");
            }
        }
        out.append("\n(جمل مفتاحية مستخرجة من ترجمة الفيديو نفسه جوّه التطبيق)");
        return out.toString().trim();
    }
    String trimPoint(String snt) {
        String t = snt.trim();
        if (t.length() > 280) t = t.substring(0, 280).trim() + "…";
        return t;
    }

    JSONObject innertubePlayer(String videoId, String[] c, boolean useAuth) throws Exception {
        String body = "{\"context\":{\"client\":{\"clientName\":\"" + c[0]
                + "\",\"clientVersion\":\"" + c[1] + "\",\"hl\":\"ar\",\"gl\":\"EG\""
                + ",\"userAgent\":\"" + c[2] + "\"," + c[4]
                + "}},\"videoId\":\"" + videoId
                + "\",\"racyCheckOk\":true,\"contentCheckOk\":true}";
        URL url = new URL("https://www.youtube.com/youtubei/v1/player"
                + "?key=AIzaSyAO_FJ2SlqU8Q4STEHLGCilw_Y9_11qcW8&prettyPrint=false");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(8000); conn.setReadTimeout(8000);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("User-Agent", c[2]);
        conn.setRequestProperty("X-YouTube-Client-Name", c[3]);
        conn.setRequestProperty("X-YouTube-Client-Version", c[1]);
        if (useAuth) addAuthHeaders(conn);
        conn.setDoOutput(true);
        OutputStream os = conn.getOutputStream();
        os.write(body.getBytes("UTF-8")); os.close();
        InputStream in = conn.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close(); conn.disconnect();
        return new JSONObject(out.toString("UTF-8"));
    }

    // Attach the signed-in YouTube cookies (from the sign-in WebView) so
    // playback counts toward his watch history. Password is never seen.
    void addAuthHeaders(HttpURLConnection conn) {
        try {
            String cookies = CookieManager.getInstance().getCookie("https://www.youtube.com");
            if (cookies == null || cookies.isEmpty()) return;
            conn.setRequestProperty("Cookie", cookies);
            String sapisid = null;
            for (String part : cookies.split(";")) {
                String kv = part.trim();
                if (kv.startsWith("SAPISID=")) sapisid = kv.substring(8);
                if (kv.startsWith("__Secure-3PAPISID=") && sapisid == null)
                    sapisid = kv.substring(17);
            }
            if (sapisid != null) {
                long ts = System.currentTimeMillis() / 1000;
                MessageDigest md = MessageDigest.getInstance("SHA-1");
                byte[] hash = md.digest((ts + " " + sapisid + " https://www.youtube.com")
                        .getBytes("UTF-8"));
                StringBuilder sb = new StringBuilder();
                for (byte b : hash) sb.append(String.format(Locale.US, "%02x", b));
                conn.setRequestProperty("Authorization", "SAPISIDHASH " + ts + "_" + sb);
                conn.setRequestProperty("X-Origin", "https://www.youtube.com");
            }
        } catch (Exception ignored) {}
    }

    void fireTracking(final String baseUrl, final int positionSecs) {
        if (baseUrl == null || baseUrl.isEmpty()) return;
        netPool.execute(() -> {
            try {
                String u = baseUrl.replace("[VSS_CMT]", String.valueOf(positionSecs))
                        .replace("[VSS_CONN]", "wifi");
                if (u.contains("/api/stats/watchtime")) {
                    u += "&st=" + Math.max(0, positionSecs - 30) + "&et=" + positionSecs
                            + "&cmt=" + positionSecs + "&state=playing";
                }
                HttpURLConnection conn = (HttpURLConnection) new URL(u).openConnection();
                conn.setConnectTimeout(5000); conn.setReadTimeout(5000);
                conn.setRequestProperty("User-Agent", CHROME_UA);
                addAuthHeaders(conn);
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception ignored) {}
        });
    }

    // ---------- fallback web player (v1.4 behaviour) ----------
    void showWebPlayer(final Playlist p, final Video v) {
        screen = 2; currentPlaylist = p; currentVideo = v;
        stopNativePlayer();
        LinearLayout col = column();
        Button back = chipButton("\u2039  رجوع");
        back.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));
        back.setOnClickListener(view -> showPlaylist(p));
        col.addView(back);
        TextView title = tv(v.position + ". " + v.title, 17, TEXT, true);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(0, dp(6), 0, dp(4));
        col.addView(title);
        TextView noteTop = tv("الفيديو ده اشتغل بالطريقة البديلة.", 13, MUTED, false);
        noteTop.setPadding(0, 0, 0, dp(12));
        col.addView(noteTop);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setUserAgentString(CHROME_UA);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                String host = req.getUrl().getHost();
                if (host != null && (host.endsWith("youtube.com")
                        || host.endsWith("youtube-nocookie.com")
                        || host.endsWith("google.com") || host.endsWith("gstatic.com")
                        || host.endsWith("googlevideo.com") || host.endsWith("ytimg.com")
                        || host.endsWith("googleusercontent.com"))) {
                    return false;
                }
                return true;
            }
            @Override public void onPageFinished(WebView view, String url) {
                CookieManager.getInstance().flush();
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                customView = view; customCallback = callback;
                rootFrame.addView(view, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            @Override public void onHideCustomView() {
                if (customView != null) rootFrame.removeView(customView);
                customView = null;
                if (customCallback != null) customCallback.onCustomViewHidden();
                customCallback = null;
            }
        });
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        wlp.bottomMargin = dp(12);
        col.addView(webView, wlp);
        webView.loadUrl("https://m.youtube.com/watch?v=" + v.ytId);

        Button doneBtn = goldButton(isDone(p, v) ? "✓ خلصته قبل كده" : "خلصت الفيديو ده");
        doneBtn.setOnClickListener(view -> {
            checkHaptic(view);
            setDone(p, v, true);
            Toast.makeText(this, "برافو عليك، اتعلّم عليه إنه خلص", Toast.LENGTH_SHORT).show();
            showPlaylist(p);
        });
        col.addView(doneBtn);
        Button gt = chipButton("افتح في GreenTuber");
        gt.setTextColor(MUTED);
        LinearLayout.LayoutParams gtLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        gtLp.gravity = Gravity.CENTER_HORIZONTAL;
        gt.setLayoutParams(gtLp);
        gt.setOnClickListener(view -> openGreenTuber(v));
        col.addView(gt);
        rootFrame.removeAllViews();
        rootFrame.addView(col, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // ---------- YouTube sign-in (optional, for watch history) ----------
    void showSignIn() {
        screen = 3;
        destroyWebView();
        LinearLayout col = column();
        col.setPadding(dp(18), dp(20), dp(18), dp(20));
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setBackground(gradientHero());
        hero.setElevation(dp(6));
        hero.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView logo = tv("\u25B6", 24, BG, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(rounded(GOLD, GOLD, 0, 999));
        hero.addView(logo, new LinearLayout.LayoutParams(dp(54), dp(54)));
        LinearLayout heroTexts = new LinearLayout(this);
        heroTexts.setOrientation(LinearLayout.VERTICAL);
        heroTexts.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        heroTexts.setPadding(dp(14), 0, 0, 0);
        heroTexts.addView(tv("تسجيل دخول يوتيوب", 24, GOLD, true));
        heroTexts.addView(tv("مهام يوتيوب · نسخة 9.3", 13, MUTED, false));
        hero.addView(heroTexts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = dp(14);
        hero.setLayoutParams(heroLp);
        col.addView(hero);
        Button back = darkButton("‹ رجوع");
        back.setOnClickListener(view -> showHome());
        col.addView(back);
        TextView note = tv("سجّل دخولك بحساب يوتيوب بتاعك بنفسك مرة واحدة، وبعدها "
                + "الفيديوهات اللي تشوفها جوّه التطبيق هتتحسب في سجل مشاهدات يوتيوب بتاعك.",
                14, MUTED, false);
        note.setPadding(0, dp(4), 0, dp(12));
        col.addView(note);

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setUserAgentString(CHROME_UA);
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                CookieManager.getInstance().flush();
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        col.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        rootFrame.removeAllViews();
        rootFrame.addView(col, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        webView.loadUrl("https://accounts.google.com/ServiceLogin?service=youtube"
                + "&continue=https://www.youtube.com/");
    }

    void openGreenTuber(Video v) {
        suppressBgOnce = true;
        openInGreenTuberOnly(
                "https://www.youtube.com/watch?v=" + v.ytId,
                "https://www.youtube.com/watch?v=" + v.ytId);
    }
    // v4.0: GreenTuber itself must open the playlist page.
    // Plain chooser goes to YouTube (default handler), and
    // www.youtube.com/playlist explicit-package opened the
    // first video on Saad's phone. NewPipe's RouterActivity
    // distinguishes LinkType.PLAYLIST and its Preferred
    // 'open' action applies to shared video links, not
    // playlist links, so a playlist URL should land on the
    // playlist/info page. Use the YouTube Music playlist
    // host, which NewPipe-family extractors parse as a
    // playlist, targeted explicitly at GreenTuber with
    // BROWSABLE; never a chooser, never YouTube. Fall back
    // to www host explicit-package, then copy-link.
    // v4.1: Saad decided playlist may open in YouTube.
    void openGreenTuberPlaylist(Playlist p) {
        suppressBgOnce = true;
        openPlainUrl("https://www.youtube.com/playlist?list=" + p.ytId);
    }
    // Explicit-package VIEW with resolve check inside GreenTuber
    // itself. Returns false (and copies copyUrl + toast) instead
    // of ever falling through to YouTube or a chooser.
    boolean openInGreenTuberOnly(String url, String copyUrl) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.setPackage("by.green.tuber");
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            android.content.pm.ResolveInfo ri =
                    getPackageManager().resolveActivity(i,
                            PackageManager.MATCH_DEFAULT_ONLY);
            if (ri != null && ri.activityInfo != null
                    && "by.green.tuber".equals(ri.activityInfo.packageName)) {
                startActivity(i);
                return true;
            }
        } catch (Exception ignored) {}
        try {
            ClipboardManager cm = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(
                    ClipData.newPlainText("youtube", copyUrl));
        } catch (Exception ignored) {}
        Toast.makeText(this,
                "اتنسخ اللينك، الصقه في بحث GreenTuber",
                Toast.LENGTH_LONG).show();
        return false;
    }
    void destroyWebView() {
        if (webView != null) {
            try { webView.stopLoading(); webView.destroy(); } catch (Exception ignored) {}
            webView = null;
        }
        customView = null; customCallback = null;
    }

    @Override public void onBackPressed() {
        if (customView != null) {
            if (webView != null && webView.getWebChromeClient() != null) {
                webView.getWebChromeClient().onHideCustomView();
            }
            return;
        }
        if (screen == 3) {
            if (webView != null && webView.canGoBack()) { webView.goBack(); return; }
            if (currentPlaylist != null && currentVideo != null) {
                showPlayer(currentPlaylist, currentVideo); return;
            }
            showHome(); return;
        }
        if (drivingOn && currentPlaylist != null && currentVideo != null) {
            toggleDriving(currentPlaylist, currentVideo); return;
        }
        if (focusOn) { toggleFocus(); return; }
        if (isFullscreen) { toggleFullscreen(); return; }
        if (screen == 2 && currentPlaylist != null) { showPlaylist(currentPlaylist); return; }
        if (screen == 1) { scrollYPlaylist = 0; showHome(); return; }
        if (screen == 4) { showHome(); return; }
        super.onBackPressed();
    }

    @Override protected void onPause() {
        // v5.6 seamless return: remember playback state; the prepared
        // player is kept alive (never stopped/re-extracted) so coming
        // back resumes instantly at the same place, no reload.
        wasPlayingBeforePause = playerActive && isCurrentlyPlaying() && !userPaused;
        saveCurrentPosition();
        super.onPause();
        CookieManager.getInstance().flush();
        // v3.2: trust the system PiP state too; in PiP playback
        // continues in the floating window, so never hand off to
        // the audio service and never pause the VideoView.
        boolean pipActive = inPip || (Build.VERSION.SDK_INT >= 24
                && isInPictureInPictureMode());
        if (pipActive) {
            inPip = true;
            if (videoView != null && playerActive && !userPaused) {
                try { videoView.start(); } catch (Exception ignored) {}
            }
            suppressBgOnce = false;
            return;
        }
        boolean handed = false;
        if (playerActive && currentVideo != null && !inPip
                && bgPlayOn && !suppressBgOnce
                && isCurrentlyPlaying() && !userPaused) {
            handed = startBackgroundPlayback();
        }
        bgHandoff = handed;
        if (!handed && playerActive && currentVideo != null && !inPip
                && bgPlayOn && !suppressBgOnce && !userPaused
                && isCurrentlyPlaying()) {
            Toast.makeText(this,
                    "التشغيل في الخلفية ما نفعش المرة دي، الصوت هيقف",
                    Toast.LENGTH_LONG).show();
        }
        suppressBgOnce = false;
        if (!handed && videoView != null && videoView.isPlaying() && !inPip) {
            videoView.pause();
            if (playPauseBtn != null) playPauseBtn.setText("\u25B6");
        }
        if (!handed && vocalPlayer != null) vocalPlayer.setPaused(true);
        if (audioOnlyOn && audioMp != null && audioPrepared
                && audioMp.isPlaying()) {
            try { audioMp.pause(); } catch (Exception ignored) {}
            if (!handed && playPauseBtn != null) playPauseBtn.setText("\u25B6");
        }
        saveCurrentPosition();
        if (webView != null) webView.onPause();
    }
    @Override protected void onStop() {
        saveCurrentPosition();
        super.onStop();
    }
    @Override protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
        // v3.0: if the background service is audible for ANY video,
        // silence it synchronously before in-app sound can resume.
        if (PlaybackService.active && !bgHandoff && !miniActive) stopBackgroundService();
        if (miniActive) attachMiniPlayer();
        if (bgHandoff && currentVideo != null
                && PlaybackService.isActiveFor(currentVideo.ytId)) {
            int pos = PlaybackService.currentPosition();
            boolean wasPlaying = PlaybackService.playing;
            stopBackgroundService();
            bgHandoff = false;
            // Never move his place backwards if the service
            // reports a stale/zero position.
            int savedPos = prefs.getInt("pos_" + currentVideo.ytId, 0);
            if (pos <= 0 && savedPos > 0) pos = savedPos;
            if (pos > 0) {
                prefs.edit().putInt("pos_" + currentVideo.ytId, pos).commit();
            }
            // Restore in-app volume ownership: muted only while the
            // no-music decode path owns sound.
            if (nativeMp != null) {
                try { nativeMp.setVolume(vocalDecodeActive ? 0f : 1f,
                        vocalDecodeActive ? 0f : 1f); }
                catch (Exception ignored) {}
            }
            if (vocalPlayer != null && !userPaused) {
                vocalPlayer.setPaused(false);
            }
            if (videoView != null) {
                if (!wasPlaying) userPaused = true;
                // v5.6: seamless return, no reload. The in-app player
                // stayed prepared while away; if it is already near
                // the background position, just press play again
                // instead of seeking (seek = buffering/reload feel).
                int inAppPos = 0;
                try { inAppPos = videoView.getCurrentPosition(); }
                catch (Exception ignored) {}
                if (pos > 0 && Math.abs(inAppPos - pos) > 4000) {
                    seekWithRetry(pos, 0);
                } else if (wasPlaying && !userPaused) {
                    try { videoView.start(); } catch (Exception ignored) {}
                    if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
                    showControls(true);
                }
            }
        } else {
            bgHandoff = false;
            // v5.6: no background handoff (short leave / bg off):
            // resume the same prepared player in place, no seek,
            // no re-extraction, exact same position.
            if (playerActive && wasPlayingBeforePause && !userPaused
                    && videoView != null && !videoView.isPlaying()
                    && !audioOnlyOn) {
                try { videoView.start(); } catch (Exception ignored) {}
                if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
                if (vocalPlayer != null) vocalPlayer.setPaused(false);
                showControls(true);
            }
            if (playerActive && wasPlayingBeforePause && !userPaused
                    && audioOnlyOn && audioMp != null && audioPrepared
                    && !audioMp.isPlaying()) {
                try { audioMp.start(); } catch (Exception ignored) {}
                if (playPauseBtn != null) playPauseBtn.setText("\u275A\u275A");
            }
        }
        wasPlayingBeforePause = false;
    }
    @Override protected void onDestroy() {
        if (drivingTick != null) mainHandler.removeCallbacks(drivingTick);
        stopAudioSummary(false);
        try { if (tts != null) { tts.stop(); tts.shutdown(); } }
        catch (Exception ignored) {}
        tts = null; ttsReady = false;
        saveCurrentPosition();
        stopNativePlayer();
        destroyWebView();
        thumbPool.shutdownNow();
        super.onDestroy();
    }
}
