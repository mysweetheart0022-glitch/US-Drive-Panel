// =========================================================================
// App Name     : US HD Screen Recorder
// Package Name : com.usman.ushdscreenrecorder
// Version      : 1.1
// Compatibility: Android 8 (API 26) to Android 16/17+ (32-bit & 64-bit)
//                * Stereo Internal Audio (Game/Music/Media): Android 10+ (API 29+)
// Single-File  : 100% Self-Contained MainActivity.java (Zero external classes)
// Features     :
//   * 100% English UI, Guide, Description & About (Zero Secrets)
//   * Smart Device Auto-Defaults (Balanced HD Default) + Permanent User Choice
//   * Ultra-Clear & Low-MB Video (2 to 16 Mbps, H.264/HEVC, 30/60 FPS, 3s GOP)
//   * Zero-Break Stereo Internal Audio (Urgent Priority + 4x Buffer + Soft Limiter)
//   * Phone-Tuned Wideband HD Mic (Voice + TTS Clear) & Volume Balance
//   * Start Delay (Off / 0s to 10s) + Countdown Cancel Option
//   * Auto-DND Toggle (Default Off; Silences Ringtones & Notifications When Enabled)
//   * Smart Call Guard (Keeps Recording on Ring; Auto-Pauses Only When Call Answered)
//   * Pause / Resume (Short 2-Note Chimes + Continue Same Video Without Re-Prompt)
//   * Top-Right Jieshuo & TalkBack Floating Button (Right-Swipe + Stop Auto-Open)
//   * Step-by-Step Back Navigation + Double-Back Exit Guard
//   * Built-In Always-On Thermal/Battery Guard & Automatic Storage Cleanup
//   * Android 11-16 Scoped Storage Safe Delete + Safe VideoView Preview
//   * Firebase Auto-Update (Explicit PackageInstaller), Notice, Block & Tracking
//   * Full US TTS Style Diagnostic Feature Report & Crash Logger
// =========================================================================

package com.usman.ushdscreenrecorder;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RecoverableSecurityException;
import android.app.Service;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.audiofx.NoiseSuppressor;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionConfig;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.PowerManager;
import android.os.Process;
import android.os.StatFs;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int REQ_MEDIA_PROJECTION = 1001;
    private static final int REQ_PERMISSIONS = 1002;
    private static final int REQ_OVERLAY_PERMISSION = 1003;
    private static final int REQ_INSTALL_PERMISSION = 1004;
    private static final int REQ_DELETE_VIDEO = 1005;
    private static final int REQ_DND_PERMISSION = 1006;

    private static final String ACTION_INSTALL_STATUS = "com.usman.ushdscreenrecorder.INSTALL_STATUS";

    private static final String PREFS_NAME = "US_ScreenRec_Prefs";
    private static final String KEY_CRASH_LOG = "last_crash_log";

    private static final String APP_NAME = "US HD Screen Recorder";
    private static final String APP_VERSION = "1.1";
    private static final int JOB_UPDATE_CHECK = 7001;
    private static final String BOOT_PERM = Manifest.permission.RECEIVE_BOOT_COMPLETED;
    private static final String SAVE_FOLDER = "US_HD_Screen_Recorder";
    private static final String CREATOR_NAME = "Mohammad Usman";
    private static final String WHATSAPP_NUM = "03261421100";
    private static final String WHATSAPP_INTL = "923261421100";

    private static final String FIREBASE_BASE_URL = "https://mohammad-usman-23-default-rtdb.firebaseio.com/";
    private static final String FIREBASE_APP_ID = "USHDScreenRecorder";

    private static final String AUDIO_MIC_CLEAR = "Mic (Clear Voice - HD)";
    private static final String AUDIO_MIC_STD = "Mic (Standard)";
    private static final String AUDIO_MIC_LOUD = "Mic (Camcorder - Loud)";
    private static final String AUDIO_INTERNAL_ONLY = "Internal Audio Only (Mic Mute)";
    private static final String AUDIO_INTERNAL_MIC = "Internal Audio + Mic";
    private static final String AUDIO_MUTE = "Mute";

    private static final String BAL_BALANCED = "Balanced (Game 100% + Mic 100%)";
    private static final String BAL_BALANCED_SOFT = "Balanced Soft (Game 80% + Mic 100%)";
    private static final String BAL_VOICE = "Voice Priority (Game 50% + Mic 100%)";
    private static final String BAL_GAME = "Game Priority (Game 100% + Mic 65%)";
    private static final String BAL_MAX_GAME = "Max Game (Game 120% + Mic 50%)";
    private static final String BAL_G40 = "Game 40% + Mic 100%";
    private static final String BAL_G50 = "Game 50% + Mic 100% (Default)";
    private static final String BAL_G60 = "Game 60% + Mic 100%";
    private static final String BAL_G70 = "Game 70% + Mic 100%";
    private static final String BAL_G80 = "Game 80% + Mic 100%";
    private static final String BAL_G100 = "Game 100% + Mic 100%";

    private static final String APP_DESCRIPTION =
            "Assalam-o-Alaikum!\n\n"
            + "US HD Screen Recorder is a fast, lightweight, and accessible screen recording app designed to capture "
            + "your phone screen, crystal-clear HD voice, and internal game or media audio with ease.\n\n"
            + "KEY FEATURES:\n"
            + "1. Smart HD & Low-MB Video Recording: Automatically selects balanced HD defaults suited for your phone "
            + "while allowing full manual control over Resolution (720p HD, 1080p Full HD, Screen Native), Frame Rate (30/60 FPS), "
            + "Codec (H.264 or H.265/HEVC), and Bitrate from 2 Mbps (Long Game - Low MB) up to 16 Mbps (Max Pro).\n"
            + "2. Crystal-Clear Stereo Audio & Volume Balance: Supports Stereo Internal Audio Only (Mic Mute), Internal Audio + Mic, "
            + "HD Microphone Voice, and Mute, along with custom Game vs Mic Volume Balance. "
            + "Mic Clean-up (Audio settings: Off, Normal or Strong) reduces the game sound that leaks into the microphone, "
            + "removes low rumble and background noise, and keeps your voice clear in Internal Audio + Mic recordings. "
            + "Choose Off to get the plain microphone. "
            + "Mic Type (Auto by default) picks the best microphone source for your phone, checks that it really records sound, "
            + "and automatically moves to the next one if it does not, even in the middle of a recording. "
            + "Mic Test (in Audio settings) records a few seconds of quiet and a few seconds of your voice with each microphone type and picks the one where your voice stands out most. "
            + "Voice Boost gently lifts quiet speech and evens out loud speech. "
            + "Noise Reduction (Audio settings: Off, Low or High) learns steady background hiss such as a fan, AC or room noise and removes it "
            + "from the microphone. High also quiets far-away voices while you are silent, but it can make the screen reader voice a little softer.\n"
            + "3. Seamless Pause & Resume with Bell Chimes: Pause your recording at any time and continue in the same video file "
            + "without restarting, accompanied by clear start, pause, resume, and stop bell chimes.\n"
            + "4. Accessible Floating Button & Notification Controls: Designed for Jieshuo and TalkBack users. "
            + "Choose where the button sits in Settings > Button Position: Top-Right, Bottom-Center (just above the Home button) or "
            + "Bottom-Right (just above the voice-message button in chat apps). "
            + "Double-tap the floating button and swipe right for Pause/Resume, Stop, Save, and Close. "
            + "Tapping Stop automatically opens the app for instant preview, while tapping Save saves directly in the background with a notification.\n"
            + "5. Flexible Start Delay & Optional Auto-DND: Choose Off (0 Seconds) for instant recording or 3, 5, 7, or 10 seconds delay, "
            + "and optionally enable Auto-DND in Settings to silence ringtones and notification sounds during recording.\n"
            + "6. Built-In Smart Protection: Automatic call guard keeps recording smoothly while a call rings and only pauses if you answer the call, "
            + "resuming automatically once the call ends. Screen-Off Auto-Save, thermal/battery protection, and automatic cleanup keep your device safe and light.\n"
            + "7. My Videos Manager: Play, share, and delete all your saved recordings right inside the app.\n\n"
            + "All recordings stay strictly on your device in Movies/US_HD_Screen_Recorder until you choose to share them.\n\n"
            + "How did you like this app? Please share your valuable feedback! If you notice any bug or issue, "
            + "or would like to suggest a new feature, open About & Support to reach us on WhatsApp.";

    private SharedPreferences prefs;
    private LinearLayout rootViewRef;
    private TextView durationText;
    private VideoView videoView;
    private Button startStopBtn, playPauseBtn, saveBtn, shareBtn, deleteBtn, settingsBtn;
    private boolean saving = false;

    private boolean lastRecState = false;
    private boolean lastPausedState = false;
    private boolean isSaved = false;
    private Uri savedVideoUri = null;
    private boolean isAppBlocked = false;
    private File pendingInstallApk = null;
    private String lastUpdateApkUrl = null;
    private Uri pendingDeleteUri = null;
    private boolean pendingDeleteFromList = false;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    private final BroadcastReceiver stateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String savedUriStr = intent.getStringExtra("saved_uri");
            if (savedUriStr != null) {
                try {
                    Uri su = Uri.parse(savedUriStr);
                    stopPreviewSafely();
                    isSaved = true;
                    savedVideoUri = su;
                    loadedPreviewKey = "U:" + su;
                    videoView.setVisibility(View.VISIBLE);
                    videoView.setVideoURI(su);
                    refreshButtons();
                    toastAndSpeak("Recording saved");
                } catch (Exception e) {
                    saveErrorLog(MainActivity.this, "saved_uri handling failed", e);
                }
                return;
            }
            boolean rec = intent.getBooleanExtra("recording", false);
            boolean paused = intent.getBooleanExtra("paused", false);
            String err = intent.getStringExtra("error");
            String warn = intent.getStringExtra("warning");
            updateUI(rec, paused);
            if (rec != lastRecState) {
                lastRecState = rec;
                lastPausedState = false;
                if (rec) toastAndSpeak("Recording started");
                else if (err == null || err.isEmpty()) toastAndSpeak("Recording stopped");
            } else if (rec && paused != lastPausedState) {
                lastPausedState = paused;
                toastAndSpeak(paused ? "Recording paused" : "Recording resumed");
            }
            if (err != null && !err.isEmpty()) {
                showErrorDialog(err);
            } else if (warn != null && !warn.isEmpty()) {
                Toast.makeText(MainActivity.this, warn, Toast.LENGTH_LONG).show();
            }
        }
    };

    // =========================================================================
    // CRASH & ERROR LOGGER + FULL DIAGNOSTIC EVENT LOG + AUTO-CLEANUP
    // =========================================================================
    public static void installCrashHandler(final Context ctx) {
        final Context appCtx = ctx.getApplicationContext();
        final Thread.UncaughtExceptionHandler defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                saveErrorLog(appCtx, "UNCAUGHT CRASH (Thread: " + thread.getName() + ")", throwable);
            } catch (Exception ignored) {}
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable);
            }
        });
    }

    public static void saveErrorLog(Context ctx, String title, Throwable t) {
        try {
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            StringBuilder sb = new StringBuilder();
            sb.append("=== ").append(time).append(" ===\n");
            sb.append("App: v").append(APP_VERSION)
              .append(" | SDK: ").append(Build.VERSION.SDK_INT)
              .append(" | ").append(is64BitDevice() ? "64-bit" : "32-bit")
              .append(" (").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append(")\n");
            sb.append("Event: ").append(title).append("\n");
            if (t != null) {
                StringWriter sw = new StringWriter();
                t.printStackTrace(new PrintWriter(sw));
                sb.append(sw.toString());
            }
            sb.append("\n");

            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String oldLog = sp.getString(KEY_CRASH_LOG, "");
            String combined = sb.toString() + oldLog;
            if (combined.length() > 10000) {
                combined = combined.substring(0, 10000);
            }
            SharedPreferences.Editor ed = sp.edit().putString(KEY_CRASH_LOG, combined);
            if (title != null && title.startsWith("UNCAUGHT CRASH")) {
                ed.putString("crash_pending", sb.toString());
            }
            ed.commit();
        } catch (Exception ignored) {}
    }

    public static boolean is64BitDevice() {
        return Build.VERSION.SDK_INT >= 21
                && Build.SUPPORTED_64_BIT_ABIS != null
                && Build.SUPPORTED_64_BIT_ABIS.length > 0;
    }

    static int startDelaySec(SharedPreferences sp) {
        try {
            String raw = sp.getString("start_delay", "3 Seconds");
            if (raw == null || raw.toLowerCase(Locale.US).startsWith("off")) return 0;
            String digits = raw.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) return 0;
            int v = Integer.parseInt(digits);
            return Math.max(0, Math.min(30, v));
        } catch (Exception e) {
            return 3;
        }
    }

    static String fmtClock(int sec) {
        if (sec < 0) sec = 0;
        if (sec >= 3600) {
            return String.format(Locale.US, "%d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60);
        }
        return String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60);
    }

    /** Full diagnostic logger for the US TTS style Feature Report. */
    static synchronized void logEvent(Context ctx, String feature, boolean ok, String detail) {
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String time = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date());
            String d = detail == null ? "" : detail.replace('\n', ' ').trim();
            if (d.length() > 240) d = d.substring(0, 240);
            String line = time + " | " + feature + " | " + (ok ? "OK" : "FAIL") + (d.isEmpty() ? "" : " | " + d);
            String all = line + "\n" + sp.getString("feature_log", "");
            if (all.length() > 14000) all = all.substring(0, 14000);
            sp.edit().putString("feature_log", all).putString("fs_" + feature, line).apply();
        } catch (Exception ignored) {}
    }

    private static boolean nameExistsS(Context ctx, String fileName) {
        try (Cursor c = ctx.getContentResolver().query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                new String[]{MediaStore.Video.Media._ID},
                folderSelection() + " AND " + MediaStore.Video.Media.DISPLAY_NAME + " = ?",
                new String[]{folderArg(), fileName}, null)) {
            return c != null && c.getCount() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    static Uri saveTempToMovies(Context ctx, File src, String rawName) {
        Uri uri = null;
        try {
            String base = sanitizeName(rawName);
            if (base.isEmpty()) base = defaultVideoName();
            String fileName = base + ".mp4";
            int n = 1;
            while (nameExistsS(ctx, fileName) && n < 200) {
                fileName = base + " (" + n + ").mp4";
                n++;
            }
            ContentValues values = new ContentValues();
            values.put(MediaStore.Video.Media.DISPLAY_NAME, fileName);
            values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
            if (Build.VERSION.SDK_INT >= 29) {
                values.put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/" + SAVE_FOLDER);
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_MOVIES), SAVE_FOLDER);
                if (!dir.exists()) dir.mkdirs();
                values.put(MediaStore.Video.Media.DATA, new File(dir, fileName).getAbsolutePath());
            }
            uri = ctx.getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IllegalStateException("MediaStore insert returned null");
            try (OutputStream out = ctx.getContentResolver().openOutputStream(uri);
                 FileInputStream in = new FileInputStream(src)) {
                if (out == null) throw new IllegalStateException("Output stream is null");
                byte[] buf = new byte[65536];
                int len;
                while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
                out.flush();
            }
            return uri;
        } catch (Exception e) {
            saveErrorLog(ctx, "saveTempToMovies failed", e);
            if (uri != null) {
                try { ctx.getContentResolver().delete(uri, null, null); } catch (Exception ignored) {}
            }
            return null;
        }
    }

    /** Synthesized start/stop bell sounds (~1.2 s). */
    static void playChime(final Context ctx, final boolean start) {
        new Thread(() -> {
            AudioTrack at = null;
            try {
                final int sr = 44100;
                double[] f = start
                        ? new double[]{784.0, 1046.5, 1318.5, 1568.0}
                        : new double[]{1318.5, 1046.5, 784.0, 523.25};
                double step = start ? 0.17 : 0.20;
                int total = (int) (sr * (start ? 1.15 : 1.25));
                double[] mix = new double[total];
                for (int k = 0; k < f.length; k++) {
                    int off = (int) (k * step * sr);
                    for (int i = 0; off + i < total; i++) {
                        double t = (double) i / sr;
                        double v;
                        if (start) {
                            double idx = 3.0 * Math.exp(-6 * t);
                            v = Math.sin(2 * Math.PI * f[k] * t + idx * Math.sin(2 * Math.PI * f[k] * 3.5 * t))
                                    + 0.35 * Math.sin(2 * Math.PI * f[k] * 2.0 * t) * Math.exp(-3 * t);
                            v *= Math.min(1.0, t / 0.003) * Math.exp(-4.0 * t);
                        } else {
                            v = Math.sin(2 * Math.PI * f[k] * t)
                                    + 0.5 * Math.sin(2 * Math.PI * f[k] * 2.76 * t) * Math.exp(-5 * t)
                                    + 0.25 * Math.sin(2 * Math.PI * f[k] * 5.4 * t) * Math.exp(-9 * t);
                            v *= Math.min(1.0, t / 0.006) * Math.exp(-3.2 * t);
                        }
                        mix[off + i] += v;
                    }
                }
                int[] dl = {(int) (sr * 0.029), (int) (sr * 0.047), (int) (sr * 0.073), (int) (sr * 0.109)};
                double[] g = {0.22, 0.17, 0.12, 0.08};
                double[] out = new double[total];
                double peak = 1e-6;
                for (int i = 0; i < total; i++) {
                    double v = mix[i];
                    for (int d = 0; d < dl.length; d++) {
                        if (i - dl[d] >= 0) v += g[d] * mix[i - dl[d]];
                    }
                    out[i] = v;
                    peak = Math.max(peak, Math.abs(v));
                }
                short[] buf = new short[total];
                int fade = (int) (sr * 0.05);
                for (int i = 0; i < total; i++) {
                    double fd = i >= total - fade ? (double) (total - i) / fade : 1.0;
                    buf[i] = (short) (out[i] / peak * fd * 0.92 * 32767);
                }
                at = new AudioTrack(AudioManager.STREAM_MUSIC, sr, AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT, buf.length * 2, AudioTrack.MODE_STATIC);
                at.write(buf, 0, buf.length);
                at.setStereoVolume(1.0f, 1.0f);
                at.play();
                logEvent(ctx, "CHIME_SOUND", true, start ? "start bell played" : "stop bell played");
                Thread.sleep(buf.length * 1000L / sr + 150);
            } catch (Exception e) {
                logEvent(ctx, "CHIME_SOUND", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            } finally {
                try { if (at != null) at.release(); } catch (Exception ignored) {}
            }
        }).start();
    }

    /** One FM-bell note mixed into out[] (same sound as the approved sample files). */
    private static void addBellNote(double[] out, int sr, double f, double startSec, double durSec, double amp) {
        int off = (int) (startSec * sr);
        int n = (int) (durSec * sr);
        final double decay = 9.0;
        for (int i = 0; i < n && off + i < out.length; i++) {
            double t = (double) i / sr;
            double env = Math.exp(-decay * t) * Math.min(1.0, t / 0.004);
            double mod = 1.6 * Math.exp(-decay * 0.8 * t);
            double v = Math.sin(2 * Math.PI * f * t + mod * Math.sin(2 * Math.PI * f * 2.0 * t))
                    + 0.25 * Math.sin(2 * Math.PI * f * 3.01 * t) * Math.exp(-decay * 1.6 * t);
            out[off + i] += amp * env * v;
        }
    }

    /**
     * Two short, different 2-note bells (~0.4 s):
     * pause = soft, going down (A5 -> D5); resume = bright, going up (D5 -> B5).
     */
    static void playPauseResumeChime(final Context ctx, final boolean resume) {
        new Thread(() -> {
            AudioTrack at = null;
            try {
                final int sr = 44100;
                double totalSec = resume ? 0.38 : 0.42;
                int total = (int) (sr * totalSec);
                double[] out = new double[total];
                if (resume) {
                    addBellNote(out, sr, 587.0, 0.00, 0.22, 0.9);
                    addBellNote(out, sr, 988.0, 0.11, 0.26, 1.0);
                } else {
                    addBellNote(out, sr, 880.0, 0.00, 0.28, 1.0);
                    addBellNote(out, sr, 587.0, 0.13, 0.30, 0.9);
                }
                double peak = 1e-6;
                for (int i = 0; i < total; i++) peak = Math.max(peak, Math.abs(out[i]));
                short[] buf = new short[total];
                int fade = (int) (sr * 0.03);
                for (int i = 0; i < total; i++) {
                    double fd = i >= total - fade ? (double) (total - i) / fade : 1.0;
                    buf[i] = (short) (out[i] / peak * fd * 0.88 * 32767);
                }
                at = new AudioTrack(AudioManager.STREAM_MUSIC, sr, AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT, buf.length * 2, AudioTrack.MODE_STATIC);
                at.write(buf, 0, buf.length);
                at.setStereoVolume(1.0f, 1.0f);
                at.play();
                logEvent(ctx, "CHIME_SOUND", true, resume ? "resume chime played" : "pause chime played");
                Thread.sleep(buf.length * 1000L / sr + 80);
            } catch (Exception e) {
                logEvent(ctx, "CHIME_SOUND", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            } finally {
                try { if (at != null) at.release(); } catch (Exception ignored) {}
            }
        }).start();
    }

    private static int deleteDirContents(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        int count = 0;
        for (File f : files) {
            try {
                if (f.isDirectory()) {
                    count += deleteDirContents(f);
                }
                if (f.delete()) count++;
            } catch (Exception ignored) {}
        }
        return count;
    }

    /** Built-in Always-On automatic storage cleanup (zero manual button needed). */
    public static int cleanupStorage(Context ctx, boolean includeTempVideo) {
        int removed = 0;
        try {
            removed += deleteDirContents(ctx.getCacheDir());
            removed += deleteDirContents(ctx.getExternalCacheDir());
            File updDir = new File(ctx.getExternalFilesDir(null), "updates");
            removed += deleteDirContents(updDir);
            if (includeTempVideo && !ScreenRecordService.isRecording) {
                File tmpDir = new File(ctx.getExternalFilesDir(null), "temp");
                removed += deleteDirContents(tmpDir);
                ScreenRecordService.currentTempPath = null;
            }
            if (removed > 0 || includeTempVideo) {
                logEvent(ctx, "AUTO_CLEANUP", true, "built-in cleaned " + removed + " temp/cache file(s)");
            }
        } catch (Exception e) {
            logEvent(ctx, "AUTO_CLEANUP", false, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        return removed;
    }

    /**
     * Auto-tunes balanced HD defaults once based on device hardware (64-bit/32-bit & Android version).
     * Never defaults to heavy Full HD / 10-16 Mbps; users can manually pick Full HD or any option
     * and their selection remains saved permanently until they change it themselves.
     */
    /** If the app was killed while Auto-DND was active, give the phone its old sound mode back. */
    private void restoreStaleDnd() {
        try {
            if (!prefs.contains("dnd_prev_filter")) return;
            if (ScreenRecordService.isRecording || ScreenRecordService.starting) return;
            if (Build.VERSION.SDK_INT >= 23) {
                NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (nm != null && nm.isNotificationPolicyAccessGranted()) {
                    int old = prefs.getInt("dnd_prev_filter", NotificationManager.INTERRUPTION_FILTER_ALL);
                    nm.setInterruptionFilter(old > 0 ? old : NotificationManager.INTERRUPTION_FILTER_ALL);
                    logEvent(this, "AUTO_DND", true, "restored sound mode left over from an earlier stop");
                }
            }
            prefs.edit().remove("dnd_prev_filter").apply();
        } catch (Exception e) {
            saveErrorLog(this, "restoreStaleDnd failed", e);
        }
    }

    private void initSmartDefaults() {
        boolean is64 = is64BitDevice();
        boolean supportsInternal = Build.VERSION.SDK_INT >= 29;
        SharedPreferences.Editor ed = prefs.edit();
        boolean changed = false;

        String oldAudio = prefs.getString("audio_source", null);
        if ("Mic (Clear Voice - Noise Reduced)".equals(oldAudio)) {
            ed.putString("audio_source", AUDIO_MIC_CLEAR);
            changed = true;
        }

        if (!prefs.contains("resolution")) {
            ed.putString("resolution", "720p (HD)");
            changed = true;
        }
        if (!prefs.contains("bitrate")) {
            ed.putString("bitrate", is64 ? "6 Mbps (HD)" : "4 Mbps (HD - Low MB)");
            changed = true;
        }
        if (!prefs.contains("fps")) {
            ed.putString("fps", "30 FPS");
            changed = true;
        }
        if (!prefs.contains("codec")) {
            ed.putString("codec", "H.264 (Best Compatibility)");
            changed = true;
        }
        if (!prefs.contains("audio_source")) {
            ed.putString("audio_source", supportsInternal ? AUDIO_INTERNAL_MIC : AUDIO_MIC_CLEAR);
            changed = true;
        }
        if (!prefs.contains("audio_quality")) {
            ed.putString("audio_quality", is64 ? "Studio HD (256 kbps)" : "HD (192 kbps)");
            changed = true;
        }
        if (!prefs.contains("audio_balance")) {
            ed.putString("audio_balance", BAL_G50);
            changed = true;
        }
        if (!prefs.contains("orientation")) {
            ed.putString("orientation", "Auto");
            changed = true;
        }
        if (!prefs.contains("start_delay")) {
            ed.putString("start_delay", "3 Seconds");
            changed = true;
        }
        if (!prefs.contains("auto_minimize")) {
            ed.putBoolean("auto_minimize", true);
            changed = true;
        }
        if (!prefs.contains("floating_btn")) {
            ed.putBoolean("floating_btn", false);
            changed = true;
        }
        if (!prefs.contains("auto_dnd")) {
            ed.putBoolean("auto_dnd", false);
            changed = true;
        }
        if (changed) {
            ed.apply();
        }
    }

    private void restoreOrCleanTempVideo() {
        try {
            if (ScreenRecordService.isRecording) return;
            File tmp = new File(new File(getExternalFilesDir(null), "temp"), "temp_screen_rec.mp4");
            if (!tmp.exists()) return;
            boolean fresh = !prefs.getBoolean("auto_delete", true)
                    || System.currentTimeMillis() - tmp.lastModified() < 24L * 3600L * 1000L;
            if (fresh && tmp.length() > 1024) {
                if (ScreenRecordService.currentTempPath == null) {
                    ScreenRecordService.currentTempPath = tmp.getAbsolutePath();
                }
            } else {
                tmp.delete();
                logEvent(this, "AUTO_CLEANUP", true, "expired (>24h) unsaved recording removed");
            }
        } catch (Exception ignored) {}
    }

    // =========================================================================
    // LIFECYCLE
    // =========================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        installCrashHandler(this);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (getActionBar() != null) {
            getActionBar().hide();
        }

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initSmartDefaults();
        restoreStaleDnd();

        cleanupStorage(this, false);
        restoreOrCleanTempVideo();
        lastRecState = ScreenRecordService.isRecording;
        lastPausedState = ScreenRecordService.isPaused;
        buildMainUI();
        scheduleUpdateJob();
        requestRequiredPermissions();

        try {
            IntentFilter stateFilter = new IntentFilter(ScreenRecordService.BROADCAST_STATE);
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(stateReceiver, stateFilter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(stateReceiver, stateFilter);
            }
        } catch (Exception e) {
            saveErrorLog(this, "MainActivity registerReceiver failed", e);
        }

        if (getIntent() != null && ACTION_INSTALL_STATUS.equals(getIntent().getAction())) {
            handleInstallStatusIntent(getIntent());
        }

        runFirebaseStartupChecks(false);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && ACTION_INSTALL_STATUS.equals(intent.getAction())) {
            handleInstallStatusIntent(intent);
        }
    }

    private void handleInstallStatusIntent(Intent intent) {
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            try {
                Intent confirmIntent;
                if (Build.VERSION.SDK_INT >= 33) {
                    confirmIntent = intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class);
                } else {
                    confirmIntent = intent.getParcelableExtra(Intent.EXTRA_INTENT);
                }
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    logEvent(this, "UPDATE_INSTALL", true, "system install confirmation opened");
                    startActivity(confirmIntent);
                } else {
                    logEvent(this, "UPDATE_INSTALL", false, "confirmation intent was null");
                    offerBrowserInstallFallback("Install confirmation screen could not be opened.");
                }
            } catch (Exception e) {
                saveErrorLog(this, "Install confirmation launch failed", e);
                logEvent(this, "UPDATE_INSTALL", false, e.getClass().getSimpleName() + ": " + e.getMessage());
                offerBrowserInstallFallback("Install screen could not be opened: " + e.getMessage());
            }
        } else if (status == PackageInstaller.STATUS_SUCCESS) {
            logEvent(this, "UPDATE_INSTALL", true, "APK updated successfully");
            toastAndSpeak("Update installed successfully!");
        } else if (status == PackageInstaller.STATUS_FAILURE_ABORTED) {
            logEvent(this, "UPDATE_INSTALL", true, "user cancelled install");
            toastAndSpeak("Update install cancelled");
        } else {
            String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
            saveErrorLog(this, "PackageInstaller failed status=" + status + " msg=" + msg, null);
            logEvent(this, "UPDATE_INSTALL", false, "status=" + status + " msg=" + (msg != null ? msg : "unknown"));
            offerBrowserInstallFallback("Direct install failed (" + (msg != null ? msg : "Code " + status) + ").");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (durationText != null) {
            updateUI(ScreenRecordService.isRecording, ScreenRecordService.isPaused);
        }
    }

    @Override
    protected void onDestroy() {
        stopTimer();
        stopPreviewSafely();
        try { unregisterReceiver(stateReceiver); } catch (Exception ignored) {}
        cleanupStorage(this, false);
        super.onDestroy();
    }

    // =========================================================================
    // FIREBASE: AUTO-UPDATE, NOTICE, BLOCK, INSTALLS & ACTIVE USERS
    // =========================================================================
    private String firebaseHttp(String method, String path, String body) throws Exception {
        URL url = new URL(FIREBASE_BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(15000);
        conn.setRequestMethod(method);
        conn.setRequestProperty("Accept", "application/json");
        if (body != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStreamWriter osw = new OutputStreamWriter(conn.getOutputStream(), "UTF-8")) {
                osw.write(body);
                osw.flush();
            }
        }
        int code = conn.getResponseCode();
        if (code < 200 || code >= 300) {
            conn.disconnect();
            throw new Exception("HTTP " + code);
        }
        InputStream is = conn.getInputStream();
        if (is == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString().trim();
    }

    private String deviceId() {
        String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (id == null || id.trim().isEmpty()) {
            id = prefs.getString("anon_uid", "");
            if (id.isEmpty()) {
                id = "dev_" + System.currentTimeMillis();
                prefs.edit().putString("anon_uid", id).apply();
            }
        }
        return id.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private JSONObject fbObj(String path) {
        try {
            String r = firebaseHttp("GET", path + ".json", null);
            if (r == null || r.isEmpty() || "null".equals(r)) return null;
            return new JSONObject(r);
        } catch (Exception e) {
            return null;
        }
    }

    private void runFirebaseStartupChecks(final boolean manualUpdateCheck) {
        new Thread(() -> {
            if (!manualUpdateCheck || !prefs.getBoolean("install_counted", false)) {
                trackInstallAndActiveUser();
            }
            if (!manualUpdateCheck) {
                uploadPendingCrash();
            }

            String stopTitle = null;
            String stopMsg = null;
            JSONObject blk = fbObj("apps/" + FIREBASE_APP_ID + "/block_info");
            if (blk != null && blk.optBoolean("is_blocked", false)) {
                stopTitle = "App Unavailable";
                stopMsg = blk.optString("block_msg",
                        "This app is temporarily unavailable. Please contact support for more information.");
            }
            if (stopMsg == null) {
                JSONObject gm = fbObj("global/maintenance");
                if (gm != null && gm.optBoolean("active", false)) {
                    stopTitle = "Maintenance";
                    stopMsg = gm.optString("message", "The app is currently under maintenance. Please try again shortly.");
                }
            }
            if (stopMsg == null) {
                JSONObject am = fbObj("apps/" + FIREBASE_APP_ID + "/maintenance");
                if (am != null && am.optBoolean("active", false)) {
                    stopTitle = "Maintenance";
                    stopMsg = am.optString("message", "The app is currently under maintenance. Please try again shortly.");
                }
            }
            if (stopMsg == null) {
                JSONObject ban = fbObj("banned_devices/" + deviceId());
                if (ban != null) {
                    stopTitle = "Access Restricted";
                    stopMsg = ban.optString("reason", "Access from this device has been restricted.");
                }
            }
            if (stopMsg != null) {
                logEvent(MainActivity.this, "FIREBASE_BLOCK", true, stopTitle + ": " + stopMsg);
                final String ft = stopTitle;
                final String fm = stopMsg;
                uiHandler.post(() -> {
                    isAppBlocked = true;
                    showBlockedDialog(ft, fm);
                });
                return;
            }
            logEvent(MainActivity.this, "FIREBASE_BLOCK", true, "clear (not blocked)");
            uiHandler.post(() -> isAppBlocked = false);

            boolean updateShown = false;
            try {
                String updRes = firebaseHttp("GET", "apps/" + FIREBASE_APP_ID + "/update_info.json", null);
                if (updRes != null && !updRes.isEmpty() && !"null".equals(updRes)) {
                    JSONObject obj = new JSONObject(updRes);
                    final String remoteVer = obj.optString("version", "").trim();
                    final String apkUrl = obj.optString("update_link", "").trim();
                    String cl = obj.optString("changelog", "").trim();
                    final String changelog = cl.isEmpty() ? "New improvements and bug fixes." : cl;
                    final String minVer = obj.optString("min_version", "").trim();
                    final boolean belowMin = !minVer.isEmpty() && isNewerVersion(minVer, APP_VERSION);
                    final boolean force = obj.optBoolean("force", false) || belowMin;

                    logEvent(MainActivity.this, "UPDATE_CHECK", true,
                            "remote=" + (remoteVer.isEmpty() ? "none" : remoteVer) + " local=" + APP_VERSION + " force=" + force);
                    if (!remoteVer.isEmpty() && !apkUrl.isEmpty() && isNewerVersion(remoteVer, APP_VERSION)) {
                        updateShown = true;
                        lastUpdateApkUrl = apkUrl;
                        uiHandler.post(() -> showUpdateDialog(remoteVer, apkUrl, changelog, force));
                    } else if (manualUpdateCheck) {
                        uiHandler.post(() -> toastAndSpeak("You are already using the latest version (v" + APP_VERSION + ")"));
                    }
                } else {
                    logEvent(MainActivity.this, "UPDATE_CHECK", true, "no update_info node on server");
                    if (manualUpdateCheck) {
                        uiHandler.post(() -> toastAndSpeak("No update available (v" + APP_VERSION + ")"));
                    }
                }
            } catch (Exception e) {
                logEvent(MainActivity.this, "UPDATE_CHECK", false, e.getClass().getSimpleName() + ": " + e.getMessage());
                if (manualUpdateCheck) {
                    uiHandler.post(() -> toastAndSpeak("Update check failed. Please check your internet connection."));
                }
            }

            if (!manualUpdateCheck && !updateShown) {
                JSONObject obj = fbObj("apps/" + FIREBASE_APP_ID + "/notice");
                if (obj != null) {
                    boolean active = obj.optBoolean("active", false);
                    final String msg = obj.optString("message", "").trim();
                    final String noticeId = obj.optString("id", "0");
                    final String btnText = obj.optString("button_text", "").trim();
                    final String btnLink = obj.optString("button_link", "").trim();
                    long nowSec = System.currentTimeMillis() / 1000L;
                    long startAt = obj.optLong("start_at", 0);
                    long endAt = obj.optLong("end_at", 0);
                    boolean inWindow = (startAt <= 0 || nowSec >= startAt) && (endAt <= 0 || nowSec <= endAt);
                    String lastSeenId = prefs.getString("last_notice_id", "");
                    if (active && inWindow && !msg.isEmpty() && !noticeId.equals(lastSeenId)) {
                        logEvent(MainActivity.this, "FIREBASE_NOTICE", true, "showing notice id=" + noticeId);
                        uiHandler.post(() -> showNoticeDialog(msg, noticeId, btnText, btnLink));
                    } else {
                        logEvent(MainActivity.this, "FIREBASE_NOTICE", true, "no new active notice");
                    }
                }
            }
        }).start();
    }

    private void trackInstallAndActiveUser() {
        try {
            final String base = "apps/" + FIREBASE_APP_ID + "/";
            final String inc = "{\".sv\":{\"increment\":1}}";
            final String dec = "{\".sv\":{\"increment\":-1}}";
            final long nowSec = System.currentTimeMillis() / 1000L;

            if (!prefs.getBoolean("install_counted", false)) {
                firebaseHttp("PUT", base + "stats/total_installs.json", inc);
                String day = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                firebaseHttp("PUT", base + "installs_daily/" + day + ".json", inc);
                prefs.edit().putBoolean("install_counted", true).apply();
            }

            String lastVer = prefs.getString("last_tracked_version", "");
            if (!APP_VERSION.equals(lastVer)) {
                firebaseHttp("PUT", base + "version_users/" + APP_VERSION.replace('.', '_') + ".json", inc);
                if (!lastVer.isEmpty()) {
                    firebaseHttp("PUT", base + "version_users/" + lastVer.replace('.', '_') + ".json", dec);
                }
                prefs.edit().putString("last_tracked_version", APP_VERSION).apply();
            }

            String androidId = deviceId();
            firebaseHttp("PUT", base + "online/" + androidId + ".json", "{\"last_seen\":" + nowSec + "}");

            JSONObject userJson = new JSONObject();
            userJson.put("model", Build.MANUFACTURER + " " + Build.MODEL);
            userJson.put("android", Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")");
            userJson.put("arch", is64BitDevice() ? "64-bit" : "32-bit");
            userJson.put("version", APP_VERSION);
            userJson.put("last_seen", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
            firebaseHttp("PUT", base + "users/" + androidId + ".json", userJson.toString());
            logEvent(this, "INSTALL_TRACKING", true, "synced v" + APP_VERSION + " online=" + androidId);
        } catch (Exception e) {
            logEvent(this, "INSTALL_TRACKING", false, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void uploadPendingCrash() {
        try {
            String pending = prefs.getString("crash_pending", "");
            if (pending.isEmpty()) return;
            if (pending.length() > 1800) pending = pending.substring(0, 1800);
            JSONObject j = new JSONObject();
            j.put("time", System.currentTimeMillis() / 1000L);
            j.put("version", APP_VERSION);
            j.put("message", pending);
            firebaseHttp("POST", "apps/" + FIREBASE_APP_ID + "/crash_logs.json", j.toString());
            prefs.edit().remove("crash_pending").apply();
        } catch (Exception ignored) {}
    }

    static boolean isNewerVersion(String remote, String local) {
        try {
            String rClean = remote.toLowerCase(Locale.US).replace("v", "").trim();
            String lClean = local.toLowerCase(Locale.US).replace("v", "").trim();
            if (rClean.equals(lClean)) return false;

            String[] rParts = rClean.split("\\.");
            String[] lParts = lClean.split("\\.");
            int max = Math.max(rParts.length, lParts.length);
            for (int i = 0; i < max; i++) {
                int rv = i < rParts.length ? parseIntSafe(rParts[i]) : 0;
                int lv = i < lParts.length ? parseIntSafe(lParts[i]) : 0;
                if (rv > lv) return true;
                if (rv < lv) return false;
            }
            return false;
        } catch (Exception e) {
            return !remote.equalsIgnoreCase(local);
        }
    }

    static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private void showBlockedDialog(String title, String msg) {
        if (isFinishing()) return;
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setCancelable(false)
                .setPositiveButton("Contact WhatsApp", (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + WHATSAPP_INTL)));
                    } catch (Exception ignored) {}
                    finish();
                })
                .setNegativeButton("Exit", (d, w) -> finish())
                .show();
    }

    private void showNoticeDialog(String msg, final String noticeId, String btnText, final String btnLink) {
        if (isFinishing()) return;
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Notice - " + APP_NAME)
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .setOnDismissListener(d -> prefs.edit().putString("last_notice_id", noticeId).apply());
        if (btnLink != null && (btnLink.startsWith("http://") || btnLink.startsWith("https://"))) {
            b.setNeutralButton(btnText == null || btnText.isEmpty() ? "Open" : btnText, (d, w) -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(btnLink)));
                } catch (Exception e) {
                    saveErrorLog(MainActivity.this, "open notice link failed", e);
                }
            });
        }
        b.show();
    }

    private void showUpdateDialog(String remoteVer, String apkUrl, String changelog, boolean force) {
        if (isFinishing()) return;
        String msg = "Current version: v" + APP_VERSION + "\n"
                + "New version: v" + remoteVer + "\n\n"
                + "What's New:\n" + changelog + "\n\n"
                + (force ? "This update is required to continue using the app.\n\n" : "")
                + "The update will download inside the app and install directly over your current version (no need to uninstall).";

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Update Available: v" + APP_VERSION + " -> v" + remoteVer)
                .setMessage(msg)
                .setCancelable(!force)
                .setPositiveButton("Update Now", (d, w) -> startInAppUpdateDownload(apkUrl, remoteVer, force));

        if (!force) {
            b.setNegativeButton("Later", null);
        } else {
            b.setNegativeButton("Exit", (d, w) -> finish());
        }
        b.show();
    }

    private void startInAppUpdateDownload(final String apkUrl, final String remoteVer, final boolean force) {
        lastUpdateApkUrl = apkUrl;

        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(20), dp(16), dp(20), dp(12));

        final TextView statusTv = new TextView(this);
        statusTv.setText("Connecting to server... 0%");
        statusTv.setTextSize(15);
        statusTv.setPadding(0, 0, 0, dp(10));
        lay.addView(statusTv);

        final ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        pb.setProgress(0);
        lay.addView(pb);

        final Button installBtn = new Button(this);
        installBtn.setText("Install Update (v" + remoteVer + ")");
        installBtn.setTextColor(Color.WHITE);
        installBtn.setBackground(roundedBg(0xFF238636, 10));
        installBtn.setVisibility(View.GONE);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(46));
        bp.setMargins(0, dp(14), 0, 0);
        installBtn.setLayoutParams(bp);
        lay.addView(installBtn);

        final boolean[] cancelled = {false};

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Downloading Update v" + remoteVer)
                .setView(lay)
                .setCancelable(false);

        if (!force) {
            builder.setNegativeButton("Cancel", (d, w) -> cancelled[0] = true);
        }

        final AlertDialog dlg = builder.show();

        new Thread(() -> {
            File outFile = null;
            try {
                File updDir = new File(getExternalFilesDir(null), "updates");
                if (!updDir.exists()) updDir.mkdirs();
                deleteDirContents(updDir);
                outFile = new File(updDir, "US_HD_Screen_Recorder_v" + remoteVer.replaceAll("[^a-zA-Z0-9._-]", "_") + ".apk");

                String currentUrl = apkUrl;
                HttpURLConnection conn = null;
                for (int hops = 0; hops < 6; hops++) {
                    URL u = new URL(currentUrl);
                    conn = (HttpURLConnection) u.openConnection();
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(30000);
                    conn.setInstanceFollowRedirects(true);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    int code = conn.getResponseCode();
                    if (code == HttpURLConnection.HTTP_MOVED_TEMP
                            || code == HttpURLConnection.HTTP_MOVED_PERM
                            || code == HttpURLConnection.HTTP_SEE_OTHER
                            || code == 307 || code == 308) {
                        String loc = conn.getHeaderField("Location");
                        conn.disconnect();
                        if (loc == null || loc.isEmpty()) break;
                        currentUrl = loc;
                    } else {
                        break;
                    }
                }

                if (conn == null || conn.getResponseCode() < 200 || conn.getResponseCode() >= 300) {
                    throw new Exception("Server error: HTTP " + (conn != null ? conn.getResponseCode() : 0));
                }

                long total = conn.getContentLength();
                long downloaded = 0;
                int lastPct = -1;

                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[16384];
                    int len;
                    while ((len = in.read(buf)) > 0) {
                        if (cancelled[0]) {
                            outFile.delete();
                            logEvent(MainActivity.this, "UPDATE_DOWNLOAD", true, "cancelled by user");
                            return;
                        }
                        out.write(buf, 0, len);
                        downloaded += len;
                        if (total > 0) {
                            final int pct = (int) ((downloaded * 100L) / total);
                            if (pct != lastPct) {
                                lastPct = pct;
                                final String mbText = String.format(Locale.US, "%.2f / %.2f MB",
                                        downloaded / 1048576.0, total / 1048576.0);
                                uiHandler.post(() -> {
                                    pb.setIndeterminate(false);
                                    pb.setProgress(pct);
                                    statusTv.setText("Downloading: " + pct + "%  (" + mbText + ")");
                                });
                            }
                        } else {
                            final String mbText = String.format(Locale.US, "%.2f MB", downloaded / 1048576.0);
                            uiHandler.post(() -> {
                                pb.setIndeterminate(true);
                                statusTv.setText("Downloading... " + mbText);
                            });
                        }
                    }
                    out.flush();
                }

                final File readyApk = outFile;
                pendingInstallApk = readyApk;
                logEvent(MainActivity.this, "UPDATE_DOWNLOAD", true,
                        String.format(Locale.US, "v%s downloaded (%.2f MB)", remoteVer, readyApk.length() / 1048576.0));

                uiHandler.post(() -> {
                    pb.setIndeterminate(false);
                    pb.setProgress(100);
                    statusTv.setText("Download Complete: 100%\nTap Install Update to finish.");
                    installBtn.setVisibility(View.VISIBLE);
                    installBtn.setOnClickListener(v -> triggerApkInstall(readyApk));
                    toastAndSpeak("Update downloaded. Starting install.");
                    triggerApkInstall(readyApk);
                });

            } catch (Exception e) {
                saveErrorLog(MainActivity.this, "In-app update download failed", e);
                logEvent(MainActivity.this, "UPDATE_DOWNLOAD", false, e.getClass().getSimpleName() + ": " + e.getMessage());
                if (outFile != null && outFile.exists()) outFile.delete();
                final String errMsg = e.getMessage();
                uiHandler.post(() -> {
                    dlg.dismiss();
                    offerBrowserInstallFallback("Update download failed: " + errMsg);
                });
            }
        }).start();
    }

    private void triggerApkInstall(final File apkFile) {
        if (apkFile == null || !apkFile.exists()) {
            toastAndSpeak("Update APK file not found");
            logEvent(this, "UPDATE_INSTALL", false, "APK file missing");
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
                pendingInstallApk = apkFile;
                logEvent(this, "UPDATE_INSTALL", false, "install unknown apps permission not granted yet");
                toastAndSpeak("Please allow install permission");
                Intent permIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(permIntent, REQ_INSTALL_PERMISSION);
                return;
            }

            if (Build.VERSION.SDK_INT >= 21) {
                new Thread(() -> {
                    PackageInstaller.Session session = null;
                    try {
                        PackageInstaller pi = getPackageManager().getPackageInstaller();
                        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                                PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                        params.setSize(apkFile.length());
                        int sessionId = pi.createSession(params);
                        session = pi.openSession(sessionId);

                        try (InputStream in = new FileInputStream(apkFile);
                             OutputStream out = session.openWrite("us_update_apk", 0, apkFile.length())) {
                            byte[] buf = new byte[32768];
                            int len;
                            while ((len = in.read(buf)) > 0) {
                                out.write(buf, 0, len);
                            }
                            session.fsync(out);
                        }

                        Intent callbackIntent = new Intent(MainActivity.this, MainActivity.class);
                        callbackIntent.setAction(ACTION_INSTALL_STATUS);
                        callbackIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
                        if (Build.VERSION.SDK_INT >= 31) {
                            piFlags |= PendingIntent.FLAG_MUTABLE;
                        }
                        PendingIntent piCallback = PendingIntent.getActivity(
                                MainActivity.this, sessionId, callbackIntent, piFlags);
                        session.commit(piCallback.getIntentSender());
                        logEvent(MainActivity.this, "UPDATE_INSTALL", true, "PackageInstaller session committed");
                    } catch (Exception e) {
                        saveErrorLog(MainActivity.this, "PackageInstaller commit failed", e);
                        logEvent(MainActivity.this, "UPDATE_INSTALL", false, e.getClass().getSimpleName() + ": " + e.getMessage());
                        if (session != null) {
                            try { session.abandon(); } catch (Exception ignored) {}
                        }
                        final String msg = e.getMessage();
                        uiHandler.post(() -> offerBrowserInstallFallback("Could not start installer: " + msg));
                    } finally {
                        if (session != null) {
                            try { session.close(); } catch (Exception ignored) {}
                        }
                    }
                }).start();
            } else {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        } catch (Exception e) {
            saveErrorLog(this, "triggerApkInstall failed", e);
            logEvent(this, "UPDATE_INSTALL", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            offerBrowserInstallFallback("Could not start installer: " + e.getMessage());
        }
    }

    private void offerBrowserInstallFallback(String reason) {
        if (isFinishing()) return;
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Update Install")
                .setMessage(reason + (lastUpdateApkUrl != null ? "\n\nWould you like to download the update in your browser instead?" : ""))
                .setNegativeButton("Close", null);
        if (lastUpdateApkUrl != null && !lastUpdateApkUrl.isEmpty()) {
            b.setPositiveButton("Open Browser", (d, w) -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(lastUpdateApkUrl)));
                } catch (Exception ignored) {}
            });
        }
        b.show();
    }

    // =========================================================================
    // UI HELPERS & SAFE VIDEOVIEW PREVIEW
    // =========================================================================
    private int dp(int val) {
        return (int) (val * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable roundedBg(int color, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(dp(radiusDp));
        gd.setColor(color);
        return gd;
    }

    private Button makeCompactBtn(String text, int bgColor, View.OnClickListener listener) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(11);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        btn.setGravity(Gravity.CENTER);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setMaxLines(2);
        btn.setPadding(dp(2), dp(8), dp(2), dp(8));
        btn.setBackground(roundedBg(bgColor, 10));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1.0f);
        lp.setMargins(dp(3), dp(4), dp(3), dp(4));
        btn.setLayoutParams(lp);
        btn.setOnClickListener(listener);
        return btn;
    }

    private void toastAndSpeak(final String msg) {
        uiHandler.post(() -> {
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
            if (rootViewRef != null) {
                try { rootViewRef.announceForAccessibility(msg); } catch (Exception ignored) {}
            }
        });
    }

    private void showErrorDialog(final String err) {
        durationText.setText("Error occurred (Check Error Log)");
        new AlertDialog.Builder(this)
                .setTitle("Recording Error")
                .setMessage(err)
                .setPositiveButton("Copy Error", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Error", err));
                        toastAndSpeak("Error copied");
                    }
                })
                .setNegativeButton("OK", null)
                .show();
    }

    private void stopPreviewSafely() {
        try {
            if (videoView != null) {
                if (videoView.isPlaying()) {
                    videoView.stopPlayback();
                } else {
                    videoView.suspend();
                }
                videoView.setVisibility(View.INVISIBLE);
            }
        } catch (Exception ignored) {}
        loadedPreviewKey = "";
    }

    private boolean isUriReadable(Uri uri) {
        if (uri == null) return false;
        try (ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(uri, "r")) {
            return pfd != null && pfd.getStatSize() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    // =========================================================================
    // MAIN UI
    // =========================================================================
    private void buildMainUI() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0D1117);
        root.setPadding(dp(10), dp(14), dp(10), dp(10));
        rootViewRef = root;

        TextView title = new TextView(this);
        title.setText(APP_NAME);
        title.setTextSize(19);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFFFFD21E);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        durationText = new TextView(this);
        durationText.setText("Duration: 00:00");
        durationText.setTextSize(14);
        durationText.setTextColor(0xFF58A6FF);
        durationText.setGravity(Gravity.CENTER);
        durationText.setPadding(0, dp(4), 0, dp(8));
        root.addView(durationText);

        LinearLayout videoContainer = new LinearLayout(this);
        videoContainer.setGravity(Gravity.CENTER);
        videoContainer.setBackground(roundedBg(0xFF000000, 10));
        LinearLayout.LayoutParams vcParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        vcParams.setMargins(0, dp(2), 0, dp(8));
        videoContainer.setLayoutParams(vcParams);

        videoView = new VideoView(this);
        videoView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        videoView.setVisibility(View.INVISIBLE);
        videoView.setOnPreparedListener(mp -> {
            try {
                logEvent(MainActivity.this, "PLAYBACK", true, "preview ready (" + formatTime(mp.getDuration() / 1000) + ")");
                if (!videoView.isPlaying()) {
                    videoView.seekTo(100);
                }
            } catch (Exception ignored) {}
        });
        videoView.setOnCompletionListener(mp -> refreshButtons());
        videoView.setOnErrorListener((mp, what, extra) -> {
            if (loadedPreviewKey == null || loadedPreviewKey.isEmpty() || !hasVideo()) {
                videoView.setVisibility(View.INVISIBLE);
                return true;
            }
            saveErrorLog(MainActivity.this, "VideoView playback error what=" + what + " extra=" + extra, null);
            logEvent(MainActivity.this, "PLAYBACK", false, "what=" + what + " extra=" + extra);
            return true;
        });
        videoContainer.addView(videoView);
        root.addView(videoContainer);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);

        startStopBtn = makeCompactBtn("Start Recording", 0xFF238636, v -> toggleRecording());
        playPauseBtn = makeCompactBtn("Play", 0xFF1F6FEB, v -> onPlayPausePressed());
        saveBtn = makeCompactBtn("Save", 0xFF8957E5, v -> promptSaveName());
        shareBtn = makeCompactBtn("Share", 0xFF00897B, v -> shareRecording());
        deleteBtn = makeCompactBtn("Delete", 0xFFDA3633, v -> confirmDelete());
        settingsBtn = makeCompactBtn("Settings", 0xFF30363D, v -> showSettingsDialog());

        row1.addView(startStopBtn);
        row1.addView(playPauseBtn);
        row1.addView(saveBtn);
        row1.addView(shareBtn);
        row1.addView(deleteBtn);
        row1.addView(settingsBtn);
        root.addView(row1);

        setContentView(root);
        updateUI(ScreenRecordService.isRecording, ScreenRecordService.isPaused);
        refreshButtons();
    }

    /** Requests only essential runtime permissions (avoids extra storage popup on Android 10+). */
    private void requestRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= 23) {
            List<String> perms = new ArrayList<>();
            perms.add(Manifest.permission.RECORD_AUDIO);
            if (Build.VERSION.SDK_INT >= 33) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS);
            } else if (Build.VERSION.SDK_INT <= 28) {
                perms.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                perms.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
            requestPermissions(perms.toArray(new String[0]), REQ_PERMISSIONS);
        }
    }

    private boolean hasMicPermission() {
        return Build.VERSION.SDK_INT < 23
                || checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasEnoughStorage() {
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) dir = getFilesDir();
            StatFs stat = new StatFs(dir.getAbsolutePath());
            long availBytes = stat.getAvailableBytes();
            boolean ok = availBytes >= 200L * 1024L * 1024L;
            logEvent(this, "STORAGE_GUARD", ok, "pre-start free=" + (availBytes / 1048576L) + " MB");
            return ok;
        } catch (Exception e) {
            return true;
        }
    }

    private void toggleRecording() {
        if (isAppBlocked) {
            toastAndSpeak("App is currently unavailable");
            return;
        }
        if (ScreenRecordService.starting) {
            Intent cancelIntent = new Intent(this, ScreenRecordService.class);
            cancelIntent.setAction(ScreenRecordService.ACTION_CANCEL_START);
            startService(cancelIntent);
            toastAndSpeak("Recording start cancelled");
            return;
        }
        if (ScreenRecordService.saveInProgress) {
            toastAndSpeak("Saving recording, please wait");
            return;
        }

        try {
            if (ScreenRecordService.isRecording) {
                Intent stopIntent = new Intent(this, ScreenRecordService.class);
                stopIntent.setAction(ScreenRecordService.ACTION_STOP);
                startService(stopIntent);
            } else {
                if (!hasEnoughStorage()) {
                    toastAndSpeak("Storage is too low (under 200 MB). Please free up some space.");
                    return;
                }

                stopPreviewSafely();
                isSaved = false;
                savedVideoUri = null;
                cleanupStorage(this, true);
                refreshButtons();

                String src = prefs.getString("audio_source", Build.VERSION.SDK_INT >= 29 ? AUDIO_INTERNAL_MIC : AUDIO_MIC_CLEAR);
                if (!hasMicPermission() && !AUDIO_MUTE.equals(src)) {
                    Toast.makeText(this, "Audio permission not granted. Recording screen without audio.", Toast.LENGTH_LONG).show();
                }

                MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
                Intent captureIntent;
                if (Build.VERSION.SDK_INT >= 34) {
                    captureIntent = mpm.createScreenCaptureIntent(
                            MediaProjectionConfig.createConfigForDefaultDisplay());
                } else {
                    captureIntent = mpm.createScreenCaptureIntent();
                }
                startActivityForResult(captureIntent, REQ_MEDIA_PROJECTION);
            }
        } catch (Exception e) {
            saveErrorLog(this, "toggleRecording failed", e);
            showErrorDialog(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void togglePauseRecording() {
        if (!ScreenRecordService.isRecording) {
            toastAndSpeak("Recording is not active");
            return;
        }
        if (Build.VERSION.SDK_INT < 24) {
            toastAndSpeak("Pause requires Android 7 or higher");
            return;
        }
        try {
            Intent i = new Intent(this, ScreenRecordService.class);
            i.setAction(ScreenRecordService.isPaused ? ScreenRecordService.ACTION_RESUME : ScreenRecordService.ACTION_PAUSE);
            startService(i);
        } catch (Exception e) {
            saveErrorLog(this, "togglePauseRecording failed", e);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_MEDIA_PROJECTION) {
            if (resultCode == RESULT_OK && data != null) {
                startCountdownThenRecord(resultCode, data);
            } else {
                logEvent(this, "START_RECORDING", false, "screen capture permission denied by user");
                toastAndSpeak("Screen capture permission denied");
            }
        } else if (requestCode == REQ_OVERLAY_PERMISSION) {
            if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) {
                prefs.edit().putBoolean("floating_btn", true).apply();
                logEvent(this, "FLOATING_BUTTON", true, "overlay permission granted & enabled");
                toastAndSpeak("Floating Button enabled");
            } else {
                prefs.edit().putBoolean("floating_btn", false).apply();
                logEvent(this, "FLOATING_BUTTON", false, "overlay permission denied");
                toastAndSpeak("Overlay permission not granted");
            }
            showPermissionSettings();
        } else if (requestCode == REQ_DND_PERMISSION) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            boolean granted = Build.VERSION.SDK_INT < 23
                    || (nm != null && nm.isNotificationPolicyAccessGranted());
            if (granted) {
                prefs.edit().putBoolean("auto_dnd", true).apply();
                logEvent(this, "AUTO_DND", true, "Do Not Disturb access granted & enabled");
                toastAndSpeak("Auto-DND enabled");
            } else {
                prefs.edit().putBoolean("auto_dnd", false).apply();
                logEvent(this, "AUTO_DND", false, "Do Not Disturb access not granted");
                toastAndSpeak("Do Not Disturb permission not granted");
            }
            showPermissionSettings();
        } else if (requestCode == REQ_INSTALL_PERMISSION) {
            if (pendingInstallApk != null && pendingInstallApk.exists()) {
                if (Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls()) {
                    triggerApkInstall(pendingInstallApk);
                } else {
                    logEvent(this, "UPDATE_INSTALL", false, "unknown app sources permission denied");
                    toastAndSpeak("Install permission was not granted");
                }
            }
        } else if (requestCode == REQ_DELETE_VIDEO) {
            Uri uri = pendingDeleteUri;
            boolean fromList = pendingDeleteFromList;
            pendingDeleteUri = null;
            pendingDeleteFromList = false;
            if (resultCode == RESULT_OK) {
                onUriDeletedCleanup(uri);
                logEvent(this, "DELETE", true, "deleted via system permission prompt");
                toastAndSpeak("Video deleted");
            } else {
                logEvent(this, "DELETE", false, "user cancelled system delete confirmation");
                toastAndSpeak("Delete cancelled");
            }
            if (fromList) {
                showMyRecordingsDialog();
            }
        }
    }

    private void onUriDeletedCleanup(Uri uri) {
        if (uri != null && uri.equals(savedVideoUri)) {
            stopPreviewSafely();
            ScreenRecordService.lastDurationSec = 0;
            isSaved = false;
            savedVideoUri = null;
            durationText.setText("Duration: 00:00");
            refreshButtons();
        }
        cleanupStorage(this, false);
    }

    private void deleteMediaStoreUri(Uri uri, boolean fromMyVideosList) {
        if (uri == null) return;
        if (uri.equals(savedVideoUri)) {
            stopPreviewSafely();
        }
        try {
            int rows = getContentResolver().delete(uri, null, null);
            if (rows > 0) {
                onUriDeletedCleanup(uri);
                logEvent(this, "DELETE", true, fromMyVideosList ? "deleted from My Videos" : "deleted saved recording");
                toastAndSpeak("Video deleted");
                if (fromMyVideosList) showMyRecordingsDialog();
                return;
            }
            requestSystemDeletePrompt(uri, fromMyVideosList, null);
        } catch (SecurityException se) {
            requestSystemDeletePrompt(uri, fromMyVideosList, se);
        } catch (Exception e) {
            saveErrorLog(this, "deleteMediaStoreUri failed", e);
            logEvent(this, "DELETE", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            toastAndSpeak("Delete failed");
            if (fromMyVideosList) showMyRecordingsDialog();
        }
    }

    private void requestSystemDeletePrompt(Uri uri, boolean fromMyVideosList, SecurityException se) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                PendingIntent pi = MediaStore.createDeleteRequest(getContentResolver(), Collections.singletonList(uri));
                pendingDeleteUri = uri;
                pendingDeleteFromList = fromMyVideosList;
                startIntentSenderForResult(pi.getIntentSender(), REQ_DELETE_VIDEO, null, 0, 0, 0);
                return;
            } else if (Build.VERSION.SDK_INT == 29 && se instanceof RecoverableSecurityException) {
                IntentSender sender = ((RecoverableSecurityException) se).getUserAction().getActionIntent().getIntentSender();
                pendingDeleteUri = uri;
                pendingDeleteFromList = fromMyVideosList;
                startIntentSenderForResult(sender, REQ_DELETE_VIDEO, null, 0, 0, 0);
                return;
            }
            logEvent(this, "DELETE", false, "delete blocked by OS (" + (se != null ? se.getMessage() : "0 rows") + ")");
            toastAndSpeak("Delete failed");
        } catch (Exception e) {
            saveErrorLog(this, "requestSystemDeletePrompt failed", e);
            logEvent(this, "DELETE", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            toastAndSpeak("Delete failed");
        }
        if (fromMyVideosList) showMyRecordingsDialog();
    }

    private void startCountdownThenRecord(final int resultCode, final Intent data) {
        int delay = startDelaySec(prefs);
        logEvent(this, "START_DELAY", true, delay == 0 ? "Off (0s)" : delay + " second(s)");
        if (delay == 0) {
            toastAndSpeak("Starting recording now");
        } else {
            toastAndSpeak("Recording will start in " + delay + " seconds");
        }
        launchRecordService(resultCode, data);
        if (prefs.getBoolean("auto_minimize", true)) {
            logEvent(this, "AUTO_MINIMIZE", true, "moving app to background");
            uiHandler.postDelayed(() -> moveTaskToBack(true), 250);
        }
    }

    private void launchRecordService(int resultCode, Intent data) {
        try {
            Intent startIntent = new Intent(this, ScreenRecordService.class);
            startIntent.setAction(ScreenRecordService.ACTION_START);
            startIntent.putExtra("resultCode", resultCode);
            startIntent.putExtra("data", data);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(startIntent);
            } else {
                startService(startIntent);
            }
        } catch (Exception e) {
            saveErrorLog(this, "launchRecordService failed", e);
            logEvent(this, "START_RECORDING", false, "service launch failed: " + e.getMessage());
            showErrorDialog("Service launch failed: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void updateUI(boolean recording, boolean paused) {
        if (recording) {
            startTimer();
        } else {
            stopTimer();
            durationText.setText("Duration: " + formatTime(ScreenRecordService.lastDurationSec));
            loadPreviewVideo();
        }
        refreshButtons();
    }

    private boolean hasTempRecording() {
        String p = ScreenRecordService.currentTempPath;
        if (p == null) return false;
        File f = new File(p);
        return f.exists() && f.length() > 1024;
    }

    private boolean hasVideo() {
        return hasTempRecording() || (isSaved && savedVideoUri != null && isUriReadable(savedVideoUri));
    }

    private void refreshButtons() {
        if (startStopBtn == null) return;
        boolean recording = ScreenRecordService.isRecording;
        boolean paused = ScreenRecordService.isPaused;
        boolean isStarting = ScreenRecordService.starting;
        boolean video = !recording && !isStarting && hasVideo() && !ScreenRecordService.saveInProgress;

        if (recording) {
            startStopBtn.setText("Stop Recording");
            startStopBtn.setContentDescription("Stop Recording");
            startStopBtn.setBackground(roundedBg(0xFFDA3633, 10));
        } else if (isStarting) {
            startStopBtn.setText("Cancel Start");
            startStopBtn.setContentDescription("Cancel Recording Start");
            startStopBtn.setBackground(roundedBg(0xFFD29922, 10));
        } else {
            startStopBtn.setText(video ? "Start" : "Start Recording");
            startStopBtn.setContentDescription(video ? "Start New Recording" : "Start Recording");
            startStopBtn.setBackground(roundedBg(0xFF238636, 10));
        }

        if (recording) {
            if (Build.VERSION.SDK_INT >= 24) {
                playPauseBtn.setVisibility(View.VISIBLE);
                playPauseBtn.setText(paused ? "Resume" : "Pause");
                playPauseBtn.setContentDescription(paused ? "Resume Recording" : "Pause Recording");
                playPauseBtn.setBackground(roundedBg(paused ? 0xFF238636 : 0xFFD29922, 10));
            } else {
                playPauseBtn.setVisibility(View.GONE);
            }
        } else if (video) {
            playPauseBtn.setVisibility(View.VISIBLE);
            boolean playing = videoView.isPlaying();
            playPauseBtn.setText(playing ? "Pause" : "Play");
            playPauseBtn.setContentDescription(playing ? "Pause Video" : "Play Video");
            playPauseBtn.setBackground(roundedBg(0xFF1F6FEB, 10));
        } else {
            playPauseBtn.setVisibility(View.GONE);
        }

        saveBtn.setVisibility(video && !isSaved ? View.VISIBLE : View.GONE);
        shareBtn.setVisibility(video ? View.VISIBLE : View.GONE);
        deleteBtn.setVisibility(video ? View.VISIBLE : View.GONE);
    }

    private void onPlayPausePressed() {
        if (ScreenRecordService.isRecording) {
            togglePauseRecording();
        } else {
            togglePlayPause();
        }
    }

    private String loadedPreviewKey = "";

    private void loadPreviewVideo() {
        if (isSaved && savedVideoUri != null) {
            if (!isUriReadable(savedVideoUri)) {
                isSaved = false;
                savedVideoUri = null;
                stopPreviewSafely();
                return;
            }
            String key = "U:" + savedVideoUri;
            if (!key.equals(loadedPreviewKey)) {
                loadedPreviewKey = key;
                videoView.setVisibility(View.VISIBLE);
                videoView.setVideoURI(savedVideoUri);
            }
            return;
        }
        if (ScreenRecordService.currentTempPath != null) {
            File f = new File(ScreenRecordService.currentTempPath);
            if (f.exists() && f.length() > 1024) {
                String key = "P:" + f.getAbsolutePath() + ":" + f.lastModified();
                if (!key.equals(loadedPreviewKey)) {
                    loadedPreviewKey = key;
                    videoView.setVisibility(View.VISIBLE);
                    videoView.setVideoPath(ScreenRecordService.currentTempPath);
                }
            }
        }
    }

    private void togglePlayPause() {
        if (!hasVideo()) {
            toastAndSpeak("No recording found");
            return;
        }
        if (videoView.isPlaying()) {
            videoView.pause();
            logEvent(this, "PLAYBACK", true, "paused preview");
        } else {
            loadPreviewVideo();
            videoView.setVisibility(View.VISIBLE);
            videoView.start();
            logEvent(this, "PLAYBACK", true, "playing preview");
        }
        refreshButtons();
    }

    private interface SaveCallback { void done(Uri uri); }

    static String defaultVideoName() {
        return "US_HD_Rec_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
    }

    static String sanitizeName(String raw) {
        String n = raw == null ? "" : raw.trim();
        n = n.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]", "_");
        if (n.toLowerCase(Locale.US).endsWith(".mp4")) n = n.substring(0, n.length() - 4);
        while (n.startsWith(".")) n = n.substring(1);
        n = n.trim();
        if (n.length() > 80) n = n.substring(0, 80).trim();
        return n;
    }

    static String folderSelection() {
        return Build.VERSION.SDK_INT >= 29
                ? MediaStore.Video.Media.RELATIVE_PATH + " LIKE ?"
                : MediaStore.Video.Media.DATA + " LIKE ?";
    }

    static String folderArg() {
        return Build.VERSION.SDK_INT >= 29 ? "Movies/" + SAVE_FOLDER + "%" : "%/" + SAVE_FOLDER + "/%";
    }

    private boolean nameExists(String fileName) {
        try (Cursor c = getContentResolver().query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                new String[]{MediaStore.Video.Media._ID},
                folderSelection() + " AND " + MediaStore.Video.Media.DISPLAY_NAME + " = ?",
                new String[]{folderArg(), fileName}, null)) {
            return c != null && c.getCount() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private String uniqueFileName(String base) {
        String name = base + ".mp4";
        int n = 1;
        while (nameExists(name) && n < 200) {
            name = base + " (" + n + ").mp4";
            n++;
        }
        return name;
    }

    private void promptSaveName() {
        if (isSaved && savedVideoUri != null) {
            toastAndSpeak("Already saved");
            return;
        }
        if (!hasTempRecording()) {
            toastAndSpeak("No recording to save");
            return;
        }
        final EditText et = new EditText(this);
        et.setSingleLine(true);
        et.setHint("Video name");
        et.setText(defaultVideoName());
        et.setSelectAllOnFocus(true);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setPadding(dp(20), dp(8), dp(20), 0);
        wrap.addView(et, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle("Save Recording")
                .setMessage("Enter a name for your video:")
                .setView(wrap)
                .setPositiveButton("OK", (d, w) -> saveWithName(et.getText().toString(), null))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveWithName(String rawName, final SaveCallback cb) {
        if (saving) return;
        if (!hasTempRecording()) {
            toastAndSpeak("No recording to save");
            return;
        }
        final File src = new File(ScreenRecordService.currentTempPath);
        final long srcBytes = src.length();
        String base = sanitizeName(rawName);
        if (base.isEmpty()) base = defaultVideoName();
        final String baseName = base;

        saving = true;
        AlertDialog w = null;
        try {
            w = new AlertDialog.Builder(this)
                    .setTitle("Saving...")
                    .setMessage("Saving video to your phone storage")
                    .setCancelable(false)
                    .show();
        } catch (Exception ignored) {}
        final AlertDialog waitDlg = w;

        new Thread(() -> {
            Uri uri = null;
            Uri result = null;
            String savedFileName = baseName + ".mp4";
            try {
                savedFileName = uniqueFileName(baseName);
                ContentValues values = new ContentValues();
                values.put(MediaStore.Video.Media.DISPLAY_NAME, savedFileName);
                values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
                if (Build.VERSION.SDK_INT >= 29) {
                    values.put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/" + SAVE_FOLDER);
                } else {
                    File dir = new File(Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_MOVIES), SAVE_FOLDER);
                    if (!dir.exists()) dir.mkdirs();
                    values.put(MediaStore.Video.Media.DATA, new File(dir, savedFileName).getAbsolutePath());
                }
                uri = getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IllegalStateException("MediaStore insert returned null");
                try (OutputStream out = getContentResolver().openOutputStream(uri);
                     FileInputStream in = new FileInputStream(src)) {
                    if (out == null) throw new IllegalStateException("Output stream is null");
                    byte[] buf = new byte[65536];
                    int len;
                    while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
                    out.flush();
                }
                result = uri;
            } catch (Exception e) {
                saveErrorLog(MainActivity.this, "saveWithName failed", e);
                if (uri != null) {
                    try { getContentResolver().delete(uri, null, null); } catch (Exception ignored) {}
                }
            }
            final Uri fr = result;
            final String finalName = savedFileName;
            uiHandler.post(() -> {
                saving = false;
                try { if (waitDlg != null) waitDlg.dismiss(); } catch (Exception ignored) {}
                if (fr != null) {
                    stopPreviewSafely();
                    src.delete();
                    ScreenRecordService.currentTempPath = null;
                    cleanupStorage(MainActivity.this, false);
                    isSaved = true;
                    savedVideoUri = fr;
                    loadedPreviewKey = "U:" + fr;
                    videoView.setVisibility(View.VISIBLE);
                    videoView.setVideoURI(fr);
                    refreshButtons();
                    logEvent(MainActivity.this, "SAVE", true,
                            String.format(Locale.US, "%s (%.2f MB) in Movies/%s", finalName, srcBytes / 1048576.0, SAVE_FOLDER));
                    toastAndSpeak("Recording saved");
                    if (cb != null) cb.done(fr);
                } else {
                    logEvent(MainActivity.this, "SAVE", false, "copy to phone storage failed (see Error Log)");
                    toastAndSpeak("Failed to save recording");
                }
            });
        }).start();
    }

    private void shareRecording() {
        if (isSaved && savedVideoUri != null) {
            shareVideoUri(savedVideoUri);
        } else if (hasTempRecording()) {
            saveWithName(defaultVideoName(), this::shareVideoUri);
        } else {
            toastAndSpeak("No recording to share");
        }
    }

    private void shareVideoUri(Uri uri) {
        try {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("video/mp4");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Share Video"));
            logEvent(this, "SHARE", true, "share sheet opened");
        } catch (Exception e) {
            saveErrorLog(this, "shareVideoUri failed", e);
            logEvent(this, "SHARE", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            toastAndSpeak("Share failed");
        }
    }

    private void confirmDelete() {
        boolean hasTemp = ScreenRecordService.currentTempPath != null
                && new File(ScreenRecordService.currentTempPath).exists();
        boolean hasSaved = isSaved && savedVideoUri != null;
        if (!hasTemp && !hasSaved) {
            toastAndSpeak("No recording to delete");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete Confirmation")
                .setMessage("Are you sure you want to delete this recording?")
                .setPositiveButton("Delete", (d, w) -> {
                    stopPreviewSafely();
                    if (ScreenRecordService.currentTempPath != null) {
                        new File(ScreenRecordService.currentTempPath).delete();
                        ScreenRecordService.currentTempPath = null;
                    }
                    if (isSaved && savedVideoUri != null) {
                        deleteMediaStoreUri(savedVideoUri, false);
                    } else {
                        ScreenRecordService.lastDurationSec = 0;
                        isSaved = false;
                        savedVideoUri = null;
                        durationText.setText("Duration: 00:00");
                        cleanupStorage(MainActivity.this, false);
                        refreshButtons();
                        logEvent(MainActivity.this, "DELETE", true, "temp recording deleted & preview cleared");
                        toastAndSpeak("Recording deleted");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // =========================================================================
    // MY RECORDINGS LIST (Strict Step-by-Step Back Navigation)
    // =========================================================================
    private void showMyRecordingsDialog() {
        final List<String> labels = new ArrayList<>();
        final List<Uri> uris = new ArrayList<>();

        try {
            String[] proj = {
                    MediaStore.Video.Media._ID,
                    MediaStore.Video.Media.DISPLAY_NAME,
                    MediaStore.Video.Media.SIZE,
                    MediaStore.Video.Media.DURATION
            };
            String sel = folderSelection();
            String[] args = new String[]{folderArg()};
            String sort = MediaStore.Video.Media.DATE_ADDED + " DESC";

            try (Cursor c = getContentResolver().query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, proj, sel, args, sort)) {
                if (c != null) {
                    int idCol = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
                    int nameCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
                    int sizeCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE);
                    int durCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION);

                    while (c.moveToNext()) {
                        long id = c.getLong(idCol);
                        String name = c.getString(nameCol);
                        long size = c.getLong(sizeCol);
                        long durMs = c.getLong(durCol);
                        Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
                        String mb = String.format(Locale.US, "%.1f MB", size / 1048576.0);
                        String time = formatTime((int) (durMs / 1000));
                        labels.add(name + "\n(" + time + " | " + mb + ")");
                        uris.add(uri);
                    }
                }
            }
            logEvent(this, "MY_VIDEOS", true, labels.size() + " video(s) found");
        } catch (Exception e) {
            saveErrorLog(this, "showMyRecordingsDialog query failed", e);
            logEvent(this, "MY_VIDEOS", false, e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        if (labels.isEmpty()) {
            toastAndSpeak("No saved recordings found");
            showSettingsDialog();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("My Videos (" + labels.size() + ")")
                .setItems(labels.toArray(new String[0]), (d, idx) -> {
                    final Uri pickedUri = uris.get(idx);
                    final String pickedLabel = labels.get(idx);
                    new AlertDialog.Builder(this)
                            .setTitle("Video Options")
                            .setMessage(pickedLabel)
                            .setPositiveButton("Play", (d2, w2) -> {
                                if (!isUriReadable(pickedUri)) {
                                    toastAndSpeak("Video file is no longer available");
                                    showMyRecordingsDialog();
                                    return;
                                }
                                stopPreviewSafely();
                                isSaved = true;
                                savedVideoUri = pickedUri;
                                loadedPreviewKey = "U:" + pickedUri;
                                videoView.setVisibility(View.VISIBLE);
                                videoView.setVideoURI(pickedUri);
                                videoView.start();
                                refreshButtons();
                            })
                            .setNeutralButton("Share", (d2, w2) -> shareVideoUri(pickedUri))
                            .setNegativeButton("Delete", (d2, w2) -> deleteMediaStoreUri(pickedUri, true))
                            .setOnCancelListener(d3 -> showMyRecordingsDialog())
                            .show();
                })
                .setNegativeButton("Back", (d, w) -> showSettingsDialog())
                .setOnCancelListener(dd -> showSettingsDialog())
                .show();
    }

    // =========================================================================
    // SETTINGS MENU (Clean Cache & Thermal Guard are Built-In Always-On)
    // =========================================================================
    private static final String[][] MAIN_ITEMS = {
            {"video", "Video"}, {"audio", "Audio"}, {"start_delay", "Start Delay"}, {"perm", "Permission Allow"},
            {"float_pos", "Button Position"}, {"videos", "My Videos"}, {"update", "Check Update"}, {"report", "Feature Report"},
            {"errlog", "Error Log"}, {"desc", "Description"}, {"about", "About"}
    };
    private static final String[][] PERM_ITEMS = {
            {"floating_btn", "Floating Btn"}, {"auto_dnd", "Auto-DND"}, {"auto_minimize", "Auto-Minimize"}, {"screen_off_save", "Screen-Off Save"},
            {"auto_delete", "Auto-Delete"}, {"vibrate", "Vibration"}, {"tone", "Sound"}
    };
    private static final String MIC_TYPE_AUTO = "Auto (Best for this phone)";
    private static final String MIC_TYPE_STD = "Standard (MIC)";
    private static final String MIC_TYPE_VR = "Voice Recognition";
    private static final String MIC_TYPE_CAM = "Camcorder (Loud)";
    private static final String MIC_TYPE_RAW = "Unprocessed (Raw)";
    private static final String POS_TOP_RIGHT = "Top-Right";
    private static final String POS_BOTTOM_CENTER = "Bottom-Center (above Home button)";
    private static final String POS_BOTTOM_RIGHT = "Bottom-Right (above voice-message button)";
    private static final String[][] VIDEO_ITEMS = {
            {"resolution", "Resolution"}, {"bitrate", "Bitrate"}, {"fps", "FPS"}, {"codec", "Codec"}, {"orientation", "Orientation"}
    };
    private static final String[][] AUDIO_ITEMS = {
            {"audio_source", "Audio Source"}, {"audio_quality", "Audio Quality"}, {"audio_balance", "Volume Balance"}, {"mic_type", "Mic Type"}, {"mic_test", "Mic Test"}, {"mic_cleanup", "Mic Clean-up"}, {"noise_red", "Noise Reduction"}, {"voice_boost", "Voice Boost"}
    };

    private boolean isBoolId(String id) {
        return id.equals("auto_minimize") || id.equals("floating_btn") || id.equals("auto_dnd")
                || id.equals("screen_off_save") || id.equals("auto_delete") || id.equals("vibrate") || id.equals("tone");
    }

    private boolean boolValue(String id) {
        if ("floating_btn".equals(id) || "auto_dnd".equals(id)) {
            return prefs.getBoolean(id, false);
        }
        return prefs.getBoolean(id, true);
    }

    private String settingValue(String id) {
        if (isBoolId(id)) return boolValue(id) ? "On" : "Off";
        switch (id) {
            case "resolution": return prefs.getString("resolution", "720p (HD)");
            case "bitrate": return prefs.getString("bitrate", is64BitDevice() ? "6 Mbps (HD)" : "4 Mbps (HD - Low MB)");
            case "fps": return prefs.getString("fps", "30 FPS");
            case "codec": return prefs.getString("codec", "H.264 (Best Compatibility)");
            case "orientation": return prefs.getString("orientation", "Auto");
            case "audio_source": return prefs.getString("audio_source", Build.VERSION.SDK_INT >= 29 ? AUDIO_INTERNAL_MIC : AUDIO_MIC_CLEAR);
            case "audio_quality": return prefs.getString("audio_quality", is64BitDevice() ? "Studio HD (256 kbps)" : "HD (192 kbps)");
            case "audio_balance": return prefs.getString("audio_balance", BAL_G50);
            case "start_delay": return prefs.getString("start_delay", "3 Seconds");
            case "mic_cleanup": return prefs.getString("mic_cleanup", "Normal");
            case "noise_red": return prefs.getString("noise_red", "Low");
            case "mic_type": return prefs.getString("mic_type", MIC_TYPE_AUTO);
            case "voice_boost": return prefs.getString("voice_boost", "Off");
            case "float_pos": return prefs.getString("float_pos", POS_TOP_RIGHT);
            default: return "";
        }
    }

    private void styleTile(View tile, String id, String label) {
        String v = settingValue(id);
        tile.setBackground(roundedBg(isBoolId(id) && boolValue(id) ? 0xFF1F6B34 : 0xFF21262D, 10));
        tile.setContentDescription(v.isEmpty() ? label : label + ", " + v);
    }

    private void showSettingsDialog() {
        showSettingsPage("Settings", MAIN_ITEMS, false);
    }

    private void showVideoSettings() {
        showSettingsPage("Video", VIDEO_ITEMS, true);
    }

    private void showAudioSettings() {
        showSettingsPage("Audio", AUDIO_ITEMS, true);
    }

    private void showPermissionSettings() {
        showSettingsPage("Permission Allow", PERM_ITEMS, true);
    }

    private void showSettingsPage(String titleText, final String[][] items, final boolean isSub) {
        final Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(10), dp(8), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF161B22);
        float r = dp(16);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        panel.setBackground(bg);

        TextView head = new TextView(this);
        head.setText(titleText);
        head.setTextColor(0xFFFFD21E);
        head.setTextSize(16);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setGravity(Gravity.CENTER);
        head.setPadding(0, 0, 0, dp(6));
        panel.addView(head);

        final int n = items.length;
        final int cols = 4;
        int rows = (n + cols - 1) / cols;

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);

        for (int row = 0; row < rows; row++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < cols; col++) {
                final int idx = row * cols + col;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(58), 1.0f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                if (idx >= n) {
                    View filler = new View(this);
                    filler.setLayoutParams(lp);
                    line.addView(filler);
                    continue;
                }
                final String id = items[idx][0];
                final String label = items[idx][1];

                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                tile.setPadding(dp(2), dp(4), dp(2), dp(4));
                tile.setLayoutParams(lp);
                tile.setClickable(true);
                tile.setFocusable(true);

                TextView lab = new TextView(this);
                lab.setText(label);
                lab.setTextColor(Color.WHITE);
                lab.setTextSize(12);
                lab.setTypeface(Typeface.DEFAULT_BOLD);
                lab.setGravity(Gravity.CENTER);
                lab.setMaxLines(2);
                lab.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                tile.addView(lab);
                styleTile(tile, id, label);

                tile.setOnClickListener(v -> onSettingTapped(id, label, dlg, tile));
                line.addView(tile);
            }
            grid.addView(line);
        }

        ScrollView sv = new ScrollView(this);
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int needed = rows * dp(64);
        int h = Math.min(needed, (int) (screenH * 0.6f));
        sv.addView(grid);
        panel.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, h));

        Button close = new Button(this);
        close.setText(isSub ? "Back" : "Close");
        close.setAllCaps(false);
        close.setTextColor(Color.WHITE);
        close.setBackground(roundedBg(0xFF30363D, 10));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
        clp.setMargins(dp(3), dp(6), dp(3), 0);
        close.setLayoutParams(clp);
        close.setOnClickListener(v -> {
            dlg.dismiss();
            if (isSub) showSettingsDialog();
        });
        panel.addView(close);

        if (isSub) {
            dlg.setOnCancelListener(dd -> showSettingsDialog());
        }

        dlg.setContentView(panel);
        Window win = dlg.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            win.setGravity(Gravity.BOTTOM);
        }
        dlg.show();
    }

    private void onSettingTapped(String id, String label, Dialog dlg, View tile) {
        if (id.equals("floating_btn")) {
            dlg.dismiss();
            toggleFloatingButtonSetting();
            return;
        }
        if (id.equals("auto_dnd")) {
            dlg.dismiss();
            toggleAutoDndSetting();
            return;
        }
        if (isBoolId(id)) {
            boolean now = !boolValue(id);
            prefs.edit().putBoolean(id, now).apply();
            styleTile(tile, id, label);
            toastAndSpeak(label + (now ? " On" : " Off"));
            return;
        }
        if (id.equals("update")) {
            toastAndSpeak("Checking for updates...");
            runFirebaseStartupChecks(true);
            return;
        }
        dlg.dismiss();
        final Runnable backVideo = this::showVideoSettings;
        final Runnable backAudio = this::showAudioSettings;
        final Runnable backMain = this::showSettingsDialog;
        switch (id) {
            case "video": showVideoSettings(); break;
            case "audio": showAudioSettings(); break;
            case "perm": showPermissionSettings(); break;
            case "resolution": showChoice("Video Resolution", "resolution", new String[]{"720p (HD)", "1080p (Full HD)", "Screen Native"}, backVideo); break;
            case "bitrate":
                showChoice("Video Bitrate", "bitrate", new String[]{
                        "2 Mbps (Long Game - Low MB)",
                        "3 Mbps (Compact HD)",
                        "4 Mbps (HD - Low MB)",
                        "6 Mbps (HD)",
                        "8 Mbps (Full HD)",
                        "10 Mbps (Ultra HD)",
                        "16 Mbps (Max Pro)"
                }, backVideo);
                break;
            case "fps": showChoice("Frame Rate", "fps", new String[]{"30 FPS", "60 FPS"}, backVideo); break;
            case "codec": showChoice("Video Codec", "codec", new String[]{"H.264 (Best Compatibility)", "H.265 / HEVC (Low MB & Sharp)"}, backVideo); break;
            case "orientation": showChoice("Orientation Lock", "orientation", new String[]{"Auto", "Portrait", "Landscape"}, backVideo); break;
            case "audio_source":
                showChoice("Audio Source", "audio_source", new String[]{
                        AUDIO_INTERNAL_MIC,
                        AUDIO_INTERNAL_ONLY,
                        AUDIO_MIC_CLEAR,
                        AUDIO_MIC_STD,
                        AUDIO_MIC_LOUD,
                        AUDIO_MUTE
                }, backAudio);
                break;
            case "audio_quality":
                showChoice("Audio Quality", "audio_quality", new String[]{
                        "Studio HD (256 kbps)",
                        "HD (192 kbps)",
                        "Standard HD (128 kbps)"
                }, backAudio);
                break;
            case "audio_balance":
                showChoice("Volume Balance (Game vs Mic)", "audio_balance", new String[]{
                        BAL_G40,
                        BAL_G50,
                        BAL_G60,
                        BAL_G70,
                        BAL_G80,
                        BAL_G100,
                        BAL_GAME,
                        BAL_MAX_GAME
                }, backAudio);
                break;
            case "mic_cleanup":
                showChoice("Mic Clean-up", "mic_cleanup", new String[]{"Off", "Normal", "Strong"}, backAudio);
                break;
            case "mic_type":
                showChoice("Mic Type (Internal Audio + Mic)", "mic_type", new String[]{
                        MIC_TYPE_AUTO, MIC_TYPE_STD, MIC_TYPE_VR, MIC_TYPE_CAM, MIC_TYPE_RAW}, backAudio);
                break;
            case "mic_test": showMicTest(); break;
            case "voice_boost":
                showChoice("Voice Boost", "voice_boost", new String[]{"Off", "On"}, backAudio);
                break;
            case "noise_red":
                showChoice("Noise Reduction (fan / room hiss)", "noise_red", new String[]{"Off", "Low", "High"}, backAudio);
                break;
            case "float_pos":
                showChoice("Floating Button Position", "float_pos", new String[]{
                        POS_TOP_RIGHT, POS_BOTTOM_CENTER, POS_BOTTOM_RIGHT}, backMain);
                break;
            case "start_delay":
                showChoice("Start Delay", "start_delay", new String[]{
                        "Off (0 Seconds)",
                        "3 Seconds",
                        "5 Seconds",
                        "7 Seconds",
                        "10 Seconds"
                }, backMain);
                break;
            case "videos": showMyRecordingsDialog(); break;
            case "report": showFeatureReport(); break;
            case "errlog": showCrashLogDialog(); break;
            case "desc": showDescriptionDialog(); break;
            case "about": showAboutDialog(); break;
            default: break;
        }
    }

    // =========================================================================
    // MIC TEST: measures the background noise of each microphone source (phone must be quiet) and picks the quietest
    // =========================================================================
    private void showMicTest() {
        if (ScreenRecordService.isRecording || ScreenRecordService.starting) {
            toastAndSpeak("Stop the recording first, then run Mic Test");
            showAudioSettings();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            toastAndSpeak("Microphone permission is needed for Mic Test");
            showAudioSettings();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Mic Test")
                .setMessage("The test takes about 20 seconds. For each microphone type: stay quiet for 2 seconds, then after the beep keep talking (for example: testing, one, two, three) for 3 seconds. The app picks the microphone where your voice stands out most from the background noise.")
                .setPositiveButton("Start", (d, w) -> runMicTest())
                .setNegativeButton("Back", (d, w) -> showAudioSettings())
                .setOnCancelListener(dd -> showAudioSettings())
                .show();
    }

    private void runMicTest() {
        toastAndSpeak("Mic Test running. Stay quiet, then talk after the beep.");
        new Thread(() -> {
            final StringBuilder res = new StringBuilder();
            String bestName = null;
            double bestSnr = -1e9;
            String quietName = null;
            double quietDb = 1e9;
            int[] srcs = {MediaRecorder.AudioSource.MIC, MediaRecorder.AudioSource.VOICE_RECOGNITION,
                          MediaRecorder.AudioSource.CAMCORDER, 9};
            String[] names = {MIC_TYPE_STD, MIC_TYPE_VR, MIC_TYPE_CAM, MIC_TYPE_RAW};
            for (int k = 0; k < srcs.length; k++) {
                if (srcs[k] == 9) {
                    boolean sup = false;
                    try {
                        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
                        sup = Build.VERSION.SDK_INT >= 24 && am != null
                                && "true".equals(am.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED));
                    } catch (Throwable ignored) {}
                    if (!sup) { res.append(names[k]).append(": not supported on this phone\n"); continue; }
                }
                AudioRecord mr = null;
                try {
                    int sr = 48000;
                    int minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
                    if (minBuf <= 0) minBuf = 8192;
                    mr = new AudioRecord(srcs[k], sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(minBuf * 4, 16384));
                    if (mr.getState() != AudioRecord.STATE_INITIALIZED) {
                        res.append(names[k]).append(": not available\n");
                        continue;
                    }
                    mr.startRecording();
                    short[] t = new short[960];
                    int peak = 0;
                    // phase 1: quiet (2 s, first 0.5 s ignored)
                    double nSum = 0; long nCnt = 0;
                    long start = System.currentTimeMillis();
                    while (System.currentTimeMillis() - start < 2000) {
                        int n = mr.read(t, 0, t.length, AudioRecord.READ_NON_BLOCKING);
                        if (n <= 0) { try { Thread.sleep(15); } catch (InterruptedException ignored) {} continue; }
                        if (System.currentTimeMillis() - start < 500) continue;
                        for (int i = 0; i < n; i++) {
                            int v = Math.abs((int) t[i]);
                            if (v > peak) peak = v;
                            nSum += (double) t[i] * t[i];
                            nCnt++;
                        }
                    }
                    // beep: now talk
                    try {
                        android.media.ToneGenerator tg = new android.media.ToneGenerator(AudioManager.STREAM_MUSIC, 80);
                        tg.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 200);
                        Thread.sleep(450);
                        tg.release();
                    } catch (Throwable ignored) {}
                    // phase 2: speech (3 s), 50 ms blocks, level = 80th percentile of block levels
                    java.util.ArrayList<Double> blocks = new java.util.ArrayList<>();
                    double bSum = 0; int bCnt = 0;
                    start = System.currentTimeMillis();
                    while (System.currentTimeMillis() - start < 3000) {
                        int n = mr.read(t, 0, t.length, AudioRecord.READ_NON_BLOCKING);
                        if (n <= 0) { try { Thread.sleep(15); } catch (InterruptedException ignored) {} continue; }
                        for (int i = 0; i < n; i++) {
                            int v = Math.abs((int) t[i]);
                            if (v > peak) peak = v;
                            bSum += (double) t[i] * t[i];
                            bCnt++;
                            if (bCnt == 2400) {
                                blocks.add(Math.sqrt(bSum / bCnt));
                                bSum = 0; bCnt = 0;
                            }
                        }
                    }
                    if (nCnt == 0 || peak == 0 || blocks.isEmpty()) {
                        res.append(names[k]).append(": silent (no sound received)\n");
                    } else {
                        java.util.Collections.sort(blocks);
                        double speech = blocks.get(Math.min(blocks.size() - 1, (int) (blocks.size() * 0.8)));
                        double noise = Math.sqrt(nSum / nCnt);
                        double noiseDb = 20.0 * Math.log10(noise / 32768.0 + 1e-9);
                        double speechDb = 20.0 * Math.log10(speech / 32768.0 + 1e-9);
                        double snr = speechDb - noiseDb;
                        res.append(names[k]).append(String.format(Locale.US,
                                ": voice %.1f dB, noise %.1f dB, difference %.1f dB\n", speechDb, noiseDb, snr));
                        if (snr > bestSnr) { bestSnr = snr; bestName = names[k]; }
                        if (noiseDb < quietDb) { quietDb = noiseDb; quietName = names[k]; }
                    }
                } catch (Throwable th) {
                    res.append(names[k]).append(": error\n");
                } finally {
                    try { if (mr != null) { try { mr.stop(); } catch (Throwable ignored) {} mr.release(); } } catch (Throwable ignored) {}
                }
            }
            final boolean spoke = bestName != null && bestSnr >= 8.0;
            final String best = spoke ? bestName : quietName;
            final String report = res.toString();
            final double snrBest = bestSnr;
            uiHandler.post(() -> {
                String msg;
                if (best != null) {
                    prefs.edit().putString("mic_type", best).apply();
                    if (spoke) {
                        msg = report + "\nBest: " + best + " (your voice stands out most, " + String.format(Locale.US, "%.1f", snrBest)
                                + " dB). It is now set as your Mic Type. (A bigger difference is better.)";
                    } else {
                        msg = report + "\nYour voice was not clearly heard, so the quietest background was chosen: " + best
                                + ". Run the test again and talk louder after the beep for a better pick.";
                    }
                    logEvent(this, "MIC_TEST", true, (spoke ? "best=" : "quietest(no clear voice)=") + best + " | " + report.replace("\n", "; "));
                } else {
                    msg = report + "\nNo microphone type gave sound. Check the microphone permission and the phone's mic privacy switch.";
                    logEvent(this, "MIC_TEST", false, report.replace("\n", "; "));
                }
                new AlertDialog.Builder(this)
                        .setTitle("Mic Test Result")
                        .setMessage(msg)
                        .setPositiveButton("OK", (d, w) -> showAudioSettings())
                        .setOnCancelListener(dd -> showAudioSettings())
                        .show();
            });
        }, "US_MicTest").start();
    }

    private void toggleFloatingButtonSetting() {
        String[] options = {"On", "Off"};
        new AlertDialog.Builder(this)
                .setTitle("Floating Button")
                .setItems(options, (d, idx) -> {
                    boolean turnOn = (idx == 0);
                    if (turnOn && Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                        new AlertDialog.Builder(this)
                                .setTitle("Overlay Permission")
                                .setMessage("Please allow 'Display over other apps' permission to use the Floating Button.")
                                .setPositiveButton("Allow", (d2, w2) -> {
                                    Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:" + getPackageName()));
                                    startActivityForResult(i, REQ_OVERLAY_PERMISSION);
                                })
                                .setNegativeButton("Cancel", (d2, w2) -> showPermissionSettings())
                                .setOnCancelListener(dd -> showPermissionSettings())
                                .show();
                    } else {
                        prefs.edit().putBoolean("floating_btn", turnOn).apply();
                        logEvent(this, "FLOATING_BUTTON", true, "setting changed to " + (turnOn ? "On" : "Off"));
                        toastAndSpeak("Floating Button " + (turnOn ? "On" : "Off"));
                        showPermissionSettings();
                    }
                })
                .setNegativeButton("Back", (d, w) -> showPermissionSettings())
                .setOnCancelListener(dd -> showPermissionSettings())
                .show();
    }

    private void toggleAutoDndSetting() {
        String[] options = {"On", "Off"};
        new AlertDialog.Builder(this)
                .setTitle("Auto-DND (Silent During Recording)")
                .setItems(options, (d, idx) -> {
                    boolean turnOn = (idx == 0);
                    NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                    boolean needsPerm = turnOn && Build.VERSION.SDK_INT >= 23
                            && (nm == null || !nm.isNotificationPolicyAccessGranted());
                    if (needsPerm) {
                        new AlertDialog.Builder(this)
                                .setTitle("Do Not Disturb Permission")
                                .setMessage("Please allow 'Do Not Disturb access' so call ringtones and notification sounds stay silent while recording.")
                                .setPositiveButton("Allow", (d2, w2) -> {
                                    try {
                                        Intent i = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                                        startActivityForResult(i, REQ_DND_PERMISSION);
                                    } catch (Exception e) {
                                        saveErrorLog(this, "open DND settings failed", e);
                                        toastAndSpeak("Could not open Do Not Disturb settings");
                                        showPermissionSettings();
                                    }
                                })
                                .setNegativeButton("Cancel", (d2, w2) -> showPermissionSettings())
                                .setOnCancelListener(dd -> showPermissionSettings())
                                .show();
                    } else {
                        prefs.edit().putBoolean("auto_dnd", turnOn).apply();
                        logEvent(this, "AUTO_DND", true, "setting changed to " + (turnOn ? "On" : "Off"));
                        toastAndSpeak("Auto-DND " + (turnOn ? "On" : "Off"));
                        showPermissionSettings();
                    }
                })
                .setNegativeButton("Back", (d, w) -> showPermissionSettings())
                .setOnCancelListener(dd -> showPermissionSettings())
                .show();
    }

    private void showCrashLogDialog() {
        final String log = prefs.getString(KEY_CRASH_LOG, "No errors or crashes recorded yet.");

        ScrollView scroll = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setText(log);
        tv.setTextSize(12);
        tv.setTextIsSelectable(true);
        tv.setPadding(dp(16), dp(12), dp(16), dp(12));
        scroll.addView(tv);

        new AlertDialog.Builder(this)
                .setTitle("Error / Crash Log")
                .setView(scroll)
                .setPositiveButton("Copy Error", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("CrashLog", log));
                        toastAndSpeak("Error log copied");
                    }
                    showSettingsDialog();
                })
                .setNeutralButton("Clear Log", (d, w) -> {
                    prefs.edit().remove(KEY_CRASH_LOG).commit();
                    toastAndSpeak("Error log cleared");
                    showSettingsDialog();
                })
                .setNegativeButton("Back", (d, w) -> showSettingsDialog())
                .setOnCancelListener(dd -> showSettingsDialog())
                .show();
    }

    private void showChoice(String title, final String key, final String[] options, final Runnable back) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, (d, idx) -> {
                    String picked = options[idx];
                    prefs.edit().putString(key, picked).apply();
                    if ("audio_source".equals(key)
                            && (AUDIO_INTERNAL_ONLY.equals(picked) || AUDIO_INTERNAL_MIC.equals(picked))
                            && Build.VERSION.SDK_INT < 29) {
                        toastAndSpeak("Internal Audio requires Android 10 or higher. Safe Mic fallback will be used on this phone.");
                    } else {
                        toastAndSpeak(title + " set to " + picked);
                    }
                    back.run();
                })
                .setNegativeButton("Back", (d, w) -> back.run())
                .setOnCancelListener(dd -> back.run())
                .show();
    }

    // =========================================================================
    // FULL DIAGNOSTIC FEATURE REPORT (US TTS STYLE)
    // =========================================================================
    private static String fbPing(String path) {
        long t0 = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(FIREBASE_BASE_URL + path + ".json").openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            int code = conn.getResponseCode();
            return "HTTP " + code + " in " + (System.currentTimeMillis() - t0) + " ms";
        } catch (Exception e) {
            return "FAILED: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private void showFeatureReport() {
        toastAndSpeak("Preparing full diagnostic report...");
        new Thread(() -> {
            String rep;
            try {
                rep = buildFeatureReport();
            } catch (Exception e) {
                rep = "Report failed: " + e.getClass().getSimpleName() + " - " + e.getMessage();
            }
            final String text = rep;
            uiHandler.post(() -> showReportDialog(text));
        }).start();
    }

    private void showReportDialog(final String text) {
        ScrollView scroll = new ScrollView(this);
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(11);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setTextIsSelectable(true);
        tv.setPadding(dp(14), dp(10), dp(14), dp(10));
        scroll.addView(tv);
        new AlertDialog.Builder(this)
                .setTitle("Feature Report (Full Diagnostic)")
                .setView(scroll)
                .setPositiveButton("Copy Report", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("FeatureReport", text));
                        toastAndSpeak("Report copied");
                    }
                    showSettingsDialog();
                })
                .setNeutralButton("Reset Log", (d, w) -> {
                    SharedPreferences.Editor ed = prefs.edit().remove("feature_log");
                    for (String k : prefs.getAll().keySet()) {
                        if (k.startsWith("fs_")) ed.remove(k);
                    }
                    ed.apply();
                    toastAndSpeak("Feature log cleared");
                    showSettingsDialog();
                })
                .setNegativeButton("Back", (d, w) -> showSettingsDialog())
                .setOnCancelListener(dd -> showSettingsDialog())
                .show();
    }

    private String buildFeatureReport() {
        StringBuilder sb = new StringBuilder();
        List<String> problems = new ArrayList<>();
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

        sb.append("=== ").append(APP_NAME).append(" - FULL DIAGNOSTIC REPORT ===\n");
        sb.append("Version: ").append(APP_VERSION).append("   Time: ").append(now).append("\n\n");

        sb.append("[DEVICE & COMPATIBILITY]\n");
        sb.append("Model: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("CPU: ").append(is64BitDevice() ? "64-bit" : "32-bit").append("\n");
        sb.append("Internal Audio Support (Android 10+): ").append(Build.VERSION.SDK_INT >= 29 ? "SUPPORTED (Stereo)" : "NOT SUPPORTED (Android < 10)").append("\n");
        sb.append("Pause/Resume Support (Android 7+): ").append(Build.VERSION.SDK_INT >= 24 ? "SUPPORTED" : "NOT SUPPORTED").append("\n");
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) dir = getFilesDir();
            long freeMb = new StatFs(dir.getAbsolutePath()).getAvailableBytes() / 1048576L;
            sb.append("Free storage: ").append(freeMb).append(" MB\n");
            if (freeMb < 200) problems.add("Free storage is below 200 MB: recording will not start.");
        } catch (Exception e) {
            sb.append("Free storage: unknown (").append(e.getMessage()).append(")\n");
        }

        sb.append("\n[PERMISSIONS]\n");
        boolean mic = hasMicPermission();
        sb.append("Microphone / Audio: ").append(mic ? "OK" : "MISSING").append("\n");
        if (!mic) problems.add("Microphone/Audio permission missing: Mic and Internal Audio will not record.");
        if (Build.VERSION.SDK_INT >= 33) {
            boolean n = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
            sb.append("Notifications: ").append(n ? "OK" : "MISSING").append("\n");
            if (!n) problems.add("Notification permission missing: update alerts and recording notification will not show.");
        }
        boolean overlay = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
        sb.append("Display over other apps (Floating Button): ").append(overlay ? "OK" : "NOT GRANTED").append("\n");
        if (!overlay && prefs.getBoolean("floating_btn", false)) {
            problems.add("Floating button is On, but 'Display over other apps' permission is not granted.");
        }
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        boolean dndGranted = Build.VERSION.SDK_INT < 23 || (nm != null && nm.isNotificationPolicyAccessGranted());
        sb.append("Do Not Disturb access (Auto-DND): ").append(dndGranted ? "OK" : "NOT GRANTED (Auto-DND is Off)").append("\n");
        if (!dndGranted && prefs.getBoolean("auto_dnd", false)) {
            problems.add("Auto-DND is On, but 'Do Not Disturb access' permission is not granted.");
        }
        if (Build.VERSION.SDK_INT >= 26) {
            boolean inst = getPackageManager().canRequestPackageInstalls();
            sb.append("Install Unknown Apps (In-App Update): ").append(inst ? "OK" : "NOT GRANTED YET").append("\n");
        }
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
                boolean ign = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
                sb.append("Battery optimization exempt: ").append(ign ? "YES" : "NO (background update alerts may be delayed)").append("\n");
            }
        } catch (Exception ignored) {}

        sb.append("\n[DECLARED IN APK MANIFEST]\n");
        try {
            String[] req = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_PERMISSIONS).requestedPermissions;
            List<String> reqList = new ArrayList<>();
            if (req != null) for (String r : req) reqList.add(r);
            String[] must = {"SYSTEM_ALERT_WINDOW", "ACCESS_NOTIFICATION_POLICY", "POST_NOTIFICATIONS",
                    "FOREGROUND_SERVICE", "FOREGROUND_SERVICE_MEDIA_PROJECTION", "FOREGROUND_SERVICE_MICROPHONE",
                    "RECEIVE_BOOT_COMPLETED", "RECORD_AUDIO", "VIBRATE", "REQUEST_INSTALL_PACKAGES"};
            for (String m : must) {
                boolean has = reqList.contains("android.permission." + m);
                sb.append(m).append(": ").append(has ? "yes" : "NO").append("\n");
                if (!has) {
                    problems.add(m + " is not in the APK manifest (the scanner did not add it).");
                }
            }
        } catch (Exception e) {
            sb.append("Could not read manifest: ").append(e.getMessage()).append("\n");
        }

        sb.append("\n[PHONE VIDEO ENCODER LIMITS]\n");
        try {
            String[][] types = {{"video/avc", "H.264"}, {"video/hevc", "H.265/HEVC"}};
            MediaCodecList mcl = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
            for (String[] t : types) {
                int maxW = 0, maxH = 0, maxFps = 0, maxBr = 0;
                boolean found = false;
                for (MediaCodecInfo ci : mcl.getCodecInfos()) {
                    if (!ci.isEncoder()) continue;
                    boolean has = false;
                    for (String st : ci.getSupportedTypes()) if (st.equalsIgnoreCase(t[0])) has = true;
                    if (!has) continue;
                    try {
                        MediaCodecInfo.VideoCapabilities vc = ci.getCapabilitiesForType(t[0]).getVideoCapabilities();
                        found = true;
                        maxW = Math.max(maxW, vc.getSupportedWidths().getUpper());
                        maxH = Math.max(maxH, vc.getSupportedHeights().getUpper());
                        maxFps = Math.max(maxFps, vc.getSupportedFrameRates().getUpper().intValue());
                        maxBr = Math.max(maxBr, vc.getBitrateRange().getUpper());
                    } catch (Exception ignored) {}
                }
                if (found) {
                    sb.append(t[1]).append(": up to ").append(maxW).append("x").append(maxH)
                      .append(", ").append(maxFps).append(" fps, ").append(maxBr / 1000000).append(" Mbps\n");
                } else {
                    sb.append(t[1]).append(": NOT supported\n");
                    if (t[0].equals("video/avc")) problems.add("H.264 encoder not found on this phone.");
                }
            }
        } catch (Exception e) {
            sb.append("Could not read encoders: ").append(e.getMessage()).append("\n");
        }

        sb.append("\n[INTERNET / FIREBASE]\n");
        String ping = fbPing("apps/" + FIREBASE_APP_ID + "/update_info");
        sb.append("update_info: ").append(ping).append("\n");
        if (ping.startsWith("FAILED") || !ping.contains("HTTP 200")) {
            problems.add("Firebase not reachable (" + ping + "): updates, notices and block checks will not work.");
        }
        try {
            JobScheduler js = (JobScheduler) getSystemService(JOB_SCHEDULER_SERVICE);
            boolean pending = false;
            if (js != null) for (JobInfo ji : js.getAllPendingJobs()) if (ji.getId() == JOB_UPDATE_CHECK) pending = true;
            sb.append("Background alert job scheduled: ").append(pending ? "YES" : "NO").append("\n");
            if (!pending) problems.add("Background update-alert job is not scheduled.");
        } catch (Exception e) {
            sb.append("Job check failed: ").append(e.getMessage()).append("\n");
        }

        sb.append("\n[SETTINGS NOW]\n");
        String[] keys = {"resolution", "bitrate", "fps", "codec", "orientation", "audio_source", "audio_quality", "audio_balance", "mic_type", "mic_cleanup", "noise_red", "voice_boost", "start_delay", "float_pos"};
        for (String k : keys) sb.append(k).append(": ").append(settingValue(k)).append("\n");
        String[] bools = {"auto_minimize", "floating_btn", "auto_dnd", "screen_off_save", "auto_delete", "vibrate", "tone"};
        for (String k : bools) sb.append(k).append(": ").append(boolValue(k) ? "On" : "Off").append("\n");
        sb.append("call_guard: Built-In Always On (Pauses Only on Answered Call)\n");
        sb.append("thermal_guard: Built-In Always On\n");
        sb.append("auto_cleanup: Built-In Always On\n");

        sb.append("\n[STATUS OF EVERY FEATURE]\n");
        String[] feats = {
                "START_RECORDING", "INTERNAL_AUDIO", "AUDIO_QUALITY", "AUTO_DND", "CALL_GUARD",
                "PAUSE", "RESUME", "STOP", "AUTO_OPEN_APP", "SAVE", "AUTO_SAVE", "SHARE", "DELETE",
                "MY_VIDEOS", "PLAYBACK", "FLOATING_BUTTON", "NOTIFICATION_CONTROLS", "START_DELAY",
                "MIC_TEST", "AUDIO_MIC_TYPE", "AUDIO_FILTER", "AUDIO_NR", "AUDIO_BOOST", "AUTO_MINIMIZE", "CHIME_SOUND", "VIBRATION", "SCREEN_OFF_SAVE", "THERMAL_GUARD",
                "STORAGE_GUARD", "AUTO_CLEANUP", "FIREBASE_BLOCK", "FIREBASE_NOTICE",
                "UPDATE_CHECK", "UPDATE_DOWNLOAD", "UPDATE_INSTALL",
                "INSTALL_TRACKING", "ALERT_CHECK", "SCHEDULE_ALERTS"
        };
        for (String f : feats) {
            String v = prefs.getString("fs_" + f, "");
            if (v.isEmpty()) {
                sb.append(f).append(": Not used yet\n");
            } else {
                sb.append(v).append("\n");
                if (v.contains("| FAIL")) problems.add(f + " failed last time: " + v);
            }
        }

        sb.append("\n[RECENT TIMELINE (last 60 events, newest first)]\n");
        String log = prefs.getString("feature_log", "");
        if (log.isEmpty()) {
            sb.append("(none yet)\n");
        } else {
            String[] lines = log.split("\n");
            for (int i = 0; i < Math.min(lines.length, 60); i++) sb.append(lines[i]).append("\n");
        }

        sb.append("\n[LAST ERRORS / CRASH STACK TRACES]\n");
        String err = prefs.getString(KEY_CRASH_LOG, "");
        if (err.isEmpty()) sb.append("(no errors recorded)\n");
        else sb.append(err.length() > 2500 ? err.substring(0, 2500) + "\n..." : err).append("\n");

        StringBuilder head = new StringBuilder();
        head.append("[PROBLEMS FOUND: ").append(problems.size()).append("]\n");
        if (problems.isEmpty()) head.append("No problems detected.\n");
        for (String pr : problems) head.append("- ").append(pr).append("\n");
        head.append("\n");
        int cut = sb.indexOf("[DEVICE & COMPATIBILITY]");
        sb.insert(cut, head.toString());
        return sb.toString();
    }

    private void showDescriptionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Description - " + APP_NAME)
                .setMessage(APP_DESCRIPTION)
                .setNegativeButton("Back", (d, w) -> showSettingsDialog())
                .setOnCancelListener(dd -> showSettingsDialog())
                .show();
    }

    private void showAboutDialog() {
        String info = "App Name: " + APP_NAME + "\n"
                + "Version: " + APP_VERSION + "\n"
                + "Created By: " + CREATOR_NAME + "\n"
                + "WhatsApp: " + WHATSAPP_NUM + "\n\n"
                + "How did you like this app? Please share your valuable feedback!\n\n"
                + "If you experience any bug or issue, or if you would like to request a new feature, "
                + "tap Feedback on WhatsApp below to contact us directly.";
        new AlertDialog.Builder(this)
                .setTitle("About & Support")
                .setMessage(info)
                .setPositiveButton("Feedback on WhatsApp", (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + WHATSAPP_INTL)));
                    } catch (Exception e) {
                        saveErrorLog(this, "open WhatsApp failed", e);
                    }
                })
                .setNeutralButton("Copy Number", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("WhatsApp", WHATSAPP_NUM));
                        toastAndSpeak("WhatsApp number copied");
                    }
                    showSettingsDialog();
                })
                .setNegativeButton("Back", (d, w) -> showSettingsDialog())
                .setOnCancelListener(dd -> showSettingsDialog())
                .show();
    }

    private void scheduleUpdateJob() {
        try {
            JobScheduler js = (JobScheduler) getSystemService(JOB_SCHEDULER_SERVICE);
            if (js == null) return;
            for (JobInfo ji : js.getAllPendingJobs()) {
                if (ji.getId() == JOB_UPDATE_CHECK) return;
            }
            ComponentName cn = new ComponentName(this, UpdateCheckJob.class);
            boolean canPersist = Build.VERSION.SDK_INT < 23
                    || checkSelfPermission(BOOT_PERM) == PackageManager.PERMISSION_GRANTED;
            JobInfo.Builder b = new JobInfo.Builder(JOB_UPDATE_CHECK, cn)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(6L * 3600L * 1000L);
            if (canPersist) b.setPersisted(true);
            try {
                js.schedule(b.build());
                logEvent(this, "SCHEDULE_ALERTS", true, "background check scheduled every 6 h");
            } catch (Exception e) {
                JobInfo.Builder b2 = new JobInfo.Builder(JOB_UPDATE_CHECK, cn)
                        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                        .setPeriodic(6L * 3600L * 1000L);
                js.schedule(b2.build());
                logEvent(this, "SCHEDULE_ALERTS", true, "scheduled (non-persisted)");
            }
        } catch (Exception e) {
            saveErrorLog(this, "scheduleUpdateJob failed", e);
            logEvent(this, "SCHEDULE_ALERTS", false, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void startTimer() {
        stopTimer();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (ScreenRecordService.isRecording) {
                    int sec = ScreenRecordService.getElapsedSeconds();
                    if (ScreenRecordService.isPaused) {
                        durationText.setText("Paused: " + formatTime(sec));
                    } else {
                        durationText.setText("Recording: " + formatTime(sec));
                    }
                    uiHandler.postDelayed(this, 500);
                }
            }
        };
        uiHandler.post(timerRunnable);
    }

    private void stopTimer() {
        if (timerRunnable != null) uiHandler.removeCallbacks(timerRunnable);
    }

    private String formatTime(int sec) {
        if (sec < 0) sec = 0;
        return String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60);
    }

    // =========================================================================
    // BACKGROUND UPDATE / NOTICE ALERTS
    // =========================================================================
    private static JSONObject fbGetStatic(String path) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(FIREBASE_BASE_URL + path + ".json").openConnection();
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(15000);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() != 200) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            String r = sb.toString().trim();
            if (r.isEmpty() || "null".equals(r)) return null;
            return new JSONObject(r);
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void postAlert(Context ctx, int id, String title, String text) {
        try {
            if (Build.VERSION.SDK_INT >= 33
                    && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            String chId = "us_hd_alerts";
            Notification.Builder b;
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel(chId, "Updates & Notices",
                        NotificationManager.IMPORTANCE_DEFAULT));
                b = new Notification.Builder(ctx, chId);
            } else {
                b = new Notification.Builder(ctx);
            }
            Intent open = new Intent(ctx, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int piFlags = (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0)
                    | PendingIntent.FLAG_UPDATE_CURRENT;
            b.setContentTitle(title)
                    .setContentText(text)
                    .setStyle(new Notification.BigTextStyle().bigText(text))
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setAutoCancel(true)
                    .setContentIntent(PendingIntent.getActivity(ctx, id, open, piFlags));
            nm.notify(id, b.build());
        } catch (Exception ignored) {}
    }

    private static void checkAndNotify(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        JSONObject blk = fbGetStatic("apps/" + FIREBASE_APP_ID + "/block_info");
        if (blk != null && blk.optBoolean("is_blocked", false)) return;

        JSONObject upd = fbGetStatic("apps/" + FIREBASE_APP_ID + "/update_info");
        logEvent(ctx, "ALERT_CHECK", upd != null, upd != null ? "background check ran" : "no data or no internet");
        if (upd != null) {
            String ver = upd.optString("version", "").trim();
            String link = upd.optString("update_link", "").trim();
            if (!ver.isEmpty() && !link.isEmpty() && isNewerVersion(ver, APP_VERSION)
                    && !ver.equals(sp.getString("notified_ver", ""))) {
                String cl = upd.optString("changelog", "").trim();
                postAlert(ctx, 7101, "Update available: v" + ver,
                        cl.isEmpty() ? "A new version is available. Open the app to update." : cl);
                sp.edit().putString("notified_ver", ver).apply();
            }
        }

        JSONObject nt = fbGetStatic("apps/" + FIREBASE_APP_ID + "/notice");
        if (nt != null && nt.optBoolean("active", false)) {
            String msg = nt.optString("message", "").trim();
            String nid = nt.optString("id", "0");
            long nowSec = System.currentTimeMillis() / 1000L;
            long st = nt.optLong("start_at", 0);
            long en = nt.optLong("end_at", 0);
            boolean inWin = (st <= 0 || nowSec >= st) && (en <= 0 || nowSec <= en);
            if (inWin && !msg.isEmpty() && !nid.equals(sp.getString("last_notice_id", ""))
                    && !nid.equals(sp.getString("notified_notice", ""))) {
                postAlert(ctx, 7102, APP_NAME, msg);
                sp.edit().putString("notified_notice", nid).apply();
            }
        }
    }

    public static class UpdateCheckJob extends JobService {
        @Override
        public boolean onStartJob(final JobParameters params) {
            new Thread(() -> {
                try {
                    checkAndNotify(getApplicationContext());
                } catch (Exception ignored) {}
                jobFinished(params, false);
            }).start();
            return true;
        }

        @Override
        public boolean onStopJob(JobParameters params) {
            return true;
        }
    }

    // =========================================================================
    // MIC CLEANER (pure Java, no Android classes) - used only by Internal + Mic recording.
    //  * Both modes: removes low rumble (high-pass), keeps the mic quiet while you are silent
    //    (noise gate) and mutes the mic when it only hears the game's own sound from the speaker
    //    (leak gate that knows the game audio).
    //  * Strong mode: also runs an adaptive echo canceller (NLMS) that subtracts the game sound
    //    from the mic. If the phone is too slow it switches itself off.
    // =========================================================================
    static final class MicCleaner {
        private static final int DEC = 3;
        private static final int FIR_LEN = 33;
        private static final int NLMS_N = 1024;
        private static final int DL_LEN = 8192;
        private static final int MAX_LAG_BLOCKS = 30;
        private static final int ENV_LEN = 256;
        private static final int EST_WINDOW = 120;

        private final int sr;
        private final int lr;
        private final int bs;
        private final int lbs;
        private final boolean strong;
        private volatile boolean aecOn;
        private String aecOffReason = "";

        // ---- full-rate high-pass for the mic and DC blocker for the reference ----
        private final double hb0, hb1, hb2, ha1, ha2;
        private double hx1, hx2, hy1, hy2;
        private double dcx, dcy;
        private float[] hm = new float[2048];
        private float[] hr = new float[2048];
        private float[] oo = new float[2048];

        // ---- resampling FIR (down by 3, up by 3) ----
        private final float[] fir = new float[FIR_LEN];
        private final float[] dmHist = new float[FIR_LEN];
        private final float[] drHist = new float[FIR_LEN];
        private int hp = 0;
        private int phase = 0;
        private final float[] eHist = new float[(FIR_LEN + DEC - 1) / DEC];
        private int ep = 0;
        private float[] outq = new float[4096];
        private int qr = 0, qw = 0, qn = 0;

        // ---- NLMS echo canceller (low rate) ----
        private final float[] w = new float[NLMS_N];
        private final float[] xb = new float[2 * NLMS_N];
        private int xp = 0;
        private double pw = 0;
        private final float[] dl = new float[DL_LEN];
        private int dlw = 0;
        private int bulkDelay = 0;
        private boolean adaptOn = false;
        private final float mu = 0.45f;

        // ---- low-rate 10 ms statistics ----
        private int lcnt = 0;
        private double sDm = 0, sDr = 0, sE = 0;
        private float rhoInMin = -1f;
        private boolean refActiveLow = false;
        private final float[] envM = new float[ENV_LEN];
        private final float[] envR = new float[ENV_LEN];
        private int envT = 0;
        private int blocksSinceEst = 0;
        private double erleSm = 1.0;
        private int erleCount = 0;
        private int estimatedLagMs = -1;
        private int lagBlocks = 0;
        private float dmPrev = 0f, xdPrev = 0f, eOutPrev = 0f;
        private static final float EMPH = 0.9f;
        private double gSumPre = 0;

        // ---- gate (full rate, 10 ms blocks, 1 block look-ahead) ----
        private final float[] gd;
        private int gi = 0;
        private int gcount = 0;
        private double gSumM = 0, gSumR = 0;
        private float noiseFloor = -1f;
        private float rhoOut = -1f;
        private int hold = 0;
        private static final int BAND_DELAY = 33;
        private final float[] bandDly = new float[256];
        private int bandW = 0;
        private float emPrev = 0f, erDPrev = 0f;
        private float gain = 1f;
        private float target = 1f;
        private final float closedGain;
        private final float kOpen;
        private final float attack;
        private final float release;
        private int closedBlocks = 0, totalBlocks = 0, echoBlocks = 0;

        // ---- watchdog ----
        private long procNs = 0;
        private long procSamples = 0;
        private double lastLoad = 0;
        private double maxLoad = 0;

        MicCleaner(int sampleRate, boolean strongMode) {
            this.sr = sampleRate;
            this.lr = sampleRate / DEC;
            this.bs = sampleRate / 100;
            this.lbs = lr / 100;
            this.strong = strongMode;
            this.aecOn = strongMode;
            this.gd = new float[bs];

            double fc = strongMode ? 140.0 : 110.0;
            double w0 = 2.0 * Math.PI * fc / sampleRate;
            double cosw = Math.cos(w0);
            double alpha = Math.sin(w0) / (2.0 * 0.7071);
            double a0 = 1.0 + alpha;
            hb0 = ((1.0 + cosw) / 2.0) / a0;
            hb1 = (-(1.0 + cosw)) / a0;
            hb2 = ((1.0 + cosw) / 2.0) / a0;
            ha1 = (-2.0 * cosw) / a0;
            ha2 = (1.0 - alpha) / a0;

            // windowed-sinc low-pass, cut-off at 0.42 of the low rate, gain 1
            double cut = 0.42 * lr / (double) sampleRate;
            double sum = 0;
            int mid = (FIR_LEN - 1) / 2;
            double[] h = new double[FIR_LEN];
            for (int i = 0; i < FIR_LEN; i++) {
                double n = i - mid;
                double s = (n == 0) ? 2.0 * cut : Math.sin(2.0 * Math.PI * cut * n) / (Math.PI * n);
                double win = 0.5 - 0.5 * Math.cos(2.0 * Math.PI * i / (FIR_LEN - 1));
                h[i] = s * win;
                sum += h[i];
            }
            for (int i = 0; i < FIR_LEN; i++) fir[i] = (float) (h[i] / sum);

            closedGain = strongMode ? 0.08f : 0.18f;
            kOpen = strongMode ? 4.0f : 3.0f;
            attack = (float) (1.0 - Math.exp(-1.0 / (0.002 * sampleRate)));
            release = (float) (1.0 - Math.exp(-1.0 / (0.100 * sampleRate)));

            for (int i = 0; i < 3; i++) pushOut(0f);
        }

        boolean isAecOn() {
            return aecOn;
        }

        String summary() {
            StringBuilder sb = new StringBuilder();
            sb.append(strong ? "Strong" : "Normal");
            if (strong) {
                if (aecOn) {
                    sb.append(" | echo canceller ON");
                    if (estimatedLagMs >= 0) sb.append(" delay~").append(estimatedLagMs).append("ms");
                    if (erleCount > 20) {
                        double db = 10.0 * Math.log10(Math.max(1.0, erleSm));
                        sb.append(String.format(java.util.Locale.US, " echo-cut~%.0fdB", db));
                    }
                } else {
                    sb.append(" | echo canceller OFF (").append(aecOffReason.isEmpty() ? "n/a" : aecOffReason).append(")");
                }
            }
            sb.append(String.format(java.util.Locale.US, " | cpu max %.0f%%", maxLoad * 100.0));
            if (totalBlocks > 0) {
                sb.append(String.format(java.util.Locale.US, " | mic muted %d%% of time (echo-only %d%%)",
                        100 * closedBlocks / totalBlocks, 100 * echoBlocks / totalBlocks));
            }
            return sb.toString();
        }

        /** mic and ref are mono, int16 scale, same length n. mic is changed in place. */
        void process(float[] mic, float[] ref, int n) {
            long t0 = System.nanoTime();
            if (n > hm.length) {
                hm = new float[n];
                hr = new float[n];
                oo = new float[n];
            }
            // 1) high-pass the mic, remove DC from the reference
            for (int i = 0; i < n; i++) {
                double x = mic[i];
                double y = hb0 * x + hb1 * hx1 + hb2 * hx2 - ha1 * hy1 - ha2 * hy2;
                hx2 = hx1; hx1 = x; hy2 = hy1; hy1 = y;
                hm[i] = (float) y;
                double r = ref[i];
                double ry = r - dcx + 0.995 * dcy;
                dcx = r; dcy = ry;
                hr[i] = (float) ry;
            }
            // 2) echo canceller (low rate) if on
            float[] src = hm;
            if (aecOn) {
                try {
                    runAec(hm, hr, n, oo);
                    src = oo;
                } catch (Throwable t) {
                    aecOn = false;
                    aecOffReason = "error " + t.getClass().getSimpleName();
                    src = hm;
                }
            }
            // 3) gates (full rate)
            runGate(src, hm, hr, n, mic);

            // 4) watchdog: switch the echo canceller off if the phone is too slow
            procNs += System.nanoTime() - t0;
            procSamples += n;
            if (procSamples >= 2L * sr) {
                double load = procNs / (procSamples * 1.0e9 / sr);
                lastLoad = load;
                if (load > maxLoad) maxLoad = load;
                if (aecOn && load > 0.55) {
                    aecOn = false;
                    aecOffReason = "phone too slow";
                }
                procNs = 0;
                procSamples = 0;
            }
        }

        // ------------------------------------------------------------------
        // Echo canceller path
        // ------------------------------------------------------------------
        private void runAec(float[] m, float[] r, int n, float[] out) {
            ensureQueue(n);
            for (int i = 0; i < n; i++) {
                dmHist[hp] = m[i];
                drHist[hp] = r[i];
                hp++;
                if (hp == FIR_LEN) hp = 0;
                phase++;
                if (phase == DEC) {
                    phase = 0;
                    float dm = 0, dr = 0;
                    int idx = hp;
                    for (int k = 0; k < FIR_LEN; k++) {
                        idx--;
                        if (idx < 0) idx = FIR_LEN - 1;
                        dm += fir[k] * dmHist[idx];
                        dr += fir[k] * drHist[idx];
                    }
                    float e = lowStep(dm, dr);
                    // only the CHANGE made by the echo canceller is sent through the low-rate path; the full-band
                    // microphone signal (delayed to match) stays, so the voice keeps its high frequencies.
                    eHist[ep] = e - dm;
                    ep++;
                    if (ep == eHist.length) ep = 0;
                    // polyphase interpolation: 3 output samples per low-rate sample
                    for (int j = 0; j < DEC; j++) {
                        float acc = 0;
                        int hi = ep;
                        for (int mIdx = 0; j + DEC * mIdx < FIR_LEN; mIdx++) {
                            hi--;
                            if (hi < 0) hi = eHist.length - 1;
                            acc += eHist[hi] * fir[j + DEC * mIdx];
                        }
                        pushOut(acc * DEC);
                    }
                }
            }
            for (int i = 0; i < n; i++) {
                bandDly[bandW] = m[i];
                int rd = bandW - BAND_DELAY;
                if (rd < 0) rd += bandDly.length;
                bandW++;
                if (bandW == bandDly.length) bandW = 0;
                out[i] = popOut() + bandDly[rd];
            }
        }

        private void pushOut(float v) {
            outq[qw] = v;
            qw++;
            if (qw == outq.length) qw = 0;
            if (qn < outq.length) qn++;
        }

        /** make sure the output queue can hold one whole call (n samples + a few spare) */
        private void ensureQueue(int n) {
            if (outq.length >= 2 * n + 16) return;
            float[] bigger = new float[2 * n + 64];
            int cnt = qn;
            for (int i = 0; i < cnt; i++) {
                bigger[i] = outq[(qr + i) % outq.length];
            }
            outq = bigger;
            qr = 0;
            qw = cnt % bigger.length;
            qn = cnt;
        }

        private float popOut() {
            if (qn <= 0) return 0f;
            float v = outq[qr];
            qr++;
            if (qr == outq.length) qr = 0;
            qn--;
            return v;
        }

        private float lowStep(float dm, float dr) {
            // bulk delay for the reference
            dl[dlw] = dr;
            int di = dlw - bulkDelay;
            if (di < 0) di += DL_LEN;
            float xdRaw = dl[di];
            dlw++;
            if (dlw == DL_LEN) dlw = 0;
            // pre-emphasis on both signals (whitening); the residual is de-emphasised again below
            float xd = xdRaw - EMPH * xdPrev;
            xdPrev = xdRaw;
            float dmE = dm - EMPH * dmPrev;
            dmPrev = dm;

            // push into the NLMS window
            double oldest = xb[xp + NLMS_N - 1];
            pw += (double) xd * xd - oldest * oldest;
            if (pw < 0) pw = 0;
            xp--;
            if (xp < 0) xp = NLMS_N - 1;
            xb[xp] = xd;
            xb[xp + NLMS_N] = xd;

            float y = 0;
            int base = xp;
            for (int j = 0; j < NLMS_N; j++) y += w[j] * xb[base + j];
            float e = dmE - y;

            if (adaptOn && refActiveLow) {
                float g = (float) (mu * e / (pw + NLMS_N * 25.0));
                for (int j = 0; j < NLMS_N; j++) w[j] += g * xb[base + j];
            }

            sDm += (double) dmE * dmE;
            sDr += (double) xd * xd;
            sE += (double) e * e;
            lcnt++;
            if (lcnt >= lbs) lowBlock();
            float eOut = e + EMPH * eOutPrev;
            if (eOut > 32000f) eOut = 32000f;
            if (eOut < -32000f) eOut = -32000f;
            eOutPrev = eOut;
            return eOut;
        }

        private void lowBlock() {
            double em = Math.sqrt(sDm / lcnt);
            double er = Math.sqrt(sDr / lcnt);
            double ee = Math.sqrt(sE / lcnt);
            sDm = 0; sDr = 0; sE = 0; lcnt = 0;

            refActiveLow = er > 60.0;
            float rho = (float) (em / (er + 1.0));
            if (refActiveLow) {
                if (rhoInMin < 0) rhoInMin = rho;
                else if (rho < rhoInMin) rhoInMin = rhoInMin * 0.7f + rho * 0.3f;
                else if (rho < 2.5f * rhoInMin) rhoInMin = rhoInMin * 0.9995f + rho * 0.0005f;
            }
            // adapt only when the mic looks like pure echo (no voice on top)
            adaptOn = refActiveLow && rhoInMin >= 0 && rho < 1.8f * rhoInMin + 0.002f;
            if (adaptOn && em > 20.0) {
                double ratio = (em * em) / (ee * ee + 1.0);
                erleSm = 0.97 * erleSm + 0.03 * ratio;
                erleCount++;
            }

        }

        private int envIdx(int t) {
            return ((t % ENV_LEN) + ENV_LEN) % ENV_LEN;
        }

        /** finds how much later the game sound reaches the mic (cross-correlation of 10 ms levels) */
        private void estimateDelay() {
            int active = 0;
            for (int t = envT - EST_WINDOW; t < envT; t++) {
                if (envR[envIdx(t)] > 300f) active++;
            }
            if (active < 40) return;
            double mm = 0;
            for (int t = envT - EST_WINDOW; t < envT; t++) mm += envM[envIdx(t)];
            mm /= EST_WINDOW;
            double vm = 0;
            for (int t = envT - EST_WINDOW; t < envT; t++) {
                double d = envM[envIdx(t)] - mm;
                vm += d * d;
            }
            double bestC = 0;
            int bestLag = -1;
            for (int lag = 0; lag <= MAX_LAG_BLOCKS; lag++) {
                double mr = 0;
                for (int t = envT - EST_WINDOW; t < envT; t++) mr += envR[envIdx(t - lag)];
                mr /= EST_WINDOW;
                double cxy = 0, vr = 0;
                for (int t = envT - EST_WINDOW; t < envT; t++) {
                    double dm = envM[envIdx(t)] - mm;
                    double dr = envR[envIdx(t - lag)] - mr;
                    cxy += dm * dr;
                    vr += dr * dr;
                }
                double c = cxy / Math.sqrt(vm * vr + 1e-9);
                if (c > bestC) {
                    bestC = c;
                    bestLag = lag;
                }
            }
            if (bestLag < 0 || bestC < 0.3) return;
            lagBlocks = bestLag;
            estimatedLagMs = bestLag * 10;
            if (strong) {
                int newD = Math.max(0, bestLag * lbs - lr / 50);
                if (Math.abs(newD - bulkDelay) > (lr * 15) / 1000) {
                    bulkDelay = Math.min(newD, DL_LEN - NLMS_N - 8);
                    java.util.Arrays.fill(w, 0f);
                    java.util.Arrays.fill(xb, 0f);
                    pw = 0;
                }
            }
        }

        // ------------------------------------------------------------------
        // Gates (noise gate + leak gate), full rate
        // ------------------------------------------------------------------
        private void runGate(float[] x, float[] pre, float[] ref, int n, float[] out) {
            for (int i = 0; i < n; i++) {
                float in = x[i];
                float rf = ref[i];
                float delayed = gd[gi];
                gd[gi] = in;
                gi++;
                if (gi == bs) gi = 0;

                gSumM += (double) in * in;
                gSumPre += (double) pre[i] * pre[i];
                gSumR += (double) rf * rf;
                gcount++;
                if (gcount >= bs) gateBlock();

                gain += (target - gain) * (target > gain ? attack : release);
                out[i] = delayed * gain;
            }
        }

        private void gateBlock() {
            double em = Math.sqrt(gSumM / gcount);
            double er = Math.sqrt(gSumR / gcount);
            double ep0 = Math.sqrt(gSumPre / gcount);
            gSumM = 0; gSumR = 0; gSumPre = 0; gcount = 0;
            totalBlocks++;

            // levels history for the delay finder
            envM[envT % ENV_LEN] = (float) ep0;
            envR[envT % ENV_LEN] = (float) er;
            envT++;
            blocksSinceEst++;
            if (blocksSinceEst >= 50 && envT >= EST_WINDOW + MAX_LAG_BLOCKS) {
                blocksSinceEst = 0;
                estimateDelay();
            }
            // game level as the mic hears it now (look back by the delay, take the loudest of 3 blocks)
            double erD = 0;
            for (int d = -1; d <= 1; d++) {
                int t = envT - 1 - lagBlocks + d;
                if (t < 0 || t > envT - 1) continue;
                erD = Math.max(erD, envR[envIdx(t)]);
            }

            if (noiseFloor < 0) noiseFloor = (float) Math.max(em, 5.0);
            else if (em < noiseFloor) noiseFloor = noiseFloor * 0.7f + (float) em * 0.3f;
            else noiseFloor = noiseFloor * 0.9995f + (float) em * 0.0005f;
            if (noiseFloor < 3f) noiseFloor = 3f;

            boolean refActive = erD > 300.0;
            boolean echoOnly = false;
            if (refActive) {
                float rho = (float) ((em + emPrev) / (erD + erDPrev + 1.0));
                if (rhoOut < 0) rhoOut = rho;
                else if (rho < rhoOut) rhoOut = rhoOut * 0.7f + rho * 0.3f;
                else if (rho < 2.5f * rhoOut) rhoOut = rhoOut * 0.9995f + rho * 0.0005f;
                echoOnly = rho < 1.7f * rhoOut + 0.003f;
            }
            emPrev = (float) em;
            erDPrev = (float) erD;
            boolean voice = em > noiseFloor * kOpen + 25.0;
            boolean open = voice && !echoOnly;
            if (echoOnly && voice) echoBlocks++;
            if (open) hold = 15;
            else if (hold > 0) hold--;
            boolean pass = open || hold > 0;
            target = pass ? 1f : closedGain;
            if (!pass) closedBlocks++;
        }
    }

    // =========================================================================
    // NOISE REDUCER (pure Java) - removes steady background hiss (fan, AC, room noise) from the mic.
    //  * Learns the noise of every frequency by itself, so it needs no setup.
    //  * Low: gentle. High: stronger, and also quiets far-away voices while you are silent
    //    (this can also quiet the screen reader voice a little).
    // =========================================================================
    static final class NoiseReducer {
        private static final int N = 512;
        private static final int HOP = 256;
        private static final int BINS = N / 2 + 1;

        private final boolean high;
        private final float over;
        private final float floorG;
        private final float[] win = new float[N];
        private final float[] cosT = new float[N / 2];
        private final float[] sinT = new float[N / 2];
        private final int[] rev = new int[N];
        private final float[] re = new float[N];
        private final float[] im = new float[N];
        private final float[] inBuf = new float[N];
        private final float[] olap = new float[N];
        private final float[] noise = new float[BINS];
        private final float[] smooth = new float[BINS];
        private final float[] gain = new float[BINS];
        private final float[] gTmp = new float[BINS];
        private float[] inQ = new float[4096];
        private int inLen = 0;
        private float[] outQ = new float[4096];
        private int outLen = HOP; // starts with HOP zeros (the algorithm delay)
        private int frames = 0;
        private float speechRef = 0f;
        private float expGain = 1f;
        private double sumIn = 0, sumOut = 0;
        private long cntFrames = 0;
        private long expFrames = 0;

        NoiseReducer(boolean highMode) {
            this.high = highMode;
            this.over = highMode ? 3.2f : 2.4f;
            this.floorG = highMode ? 0.10f : 0.25f;
            for (int i = 0; i < N; i++) {
                win[i] = (float) Math.sqrt(0.5 - 0.5 * Math.cos(2.0 * Math.PI * (i + 0.5) / N));
            }
            for (int i = 0; i < N / 2; i++) {
                cosT[i] = (float) Math.cos(2.0 * Math.PI * i / N);
                sinT[i] = (float) -Math.sin(2.0 * Math.PI * i / N);
            }
            int bits = 9;
            for (int i = 0; i < N; i++) {
                int r = 0;
                for (int b = 0; b < bits; b++) if ((i & (1 << b)) != 0) r |= 1 << (bits - 1 - b);
                rev[i] = r;
            }
            java.util.Arrays.fill(gain, 1f);
        }

        private void fft(boolean inverse) {
            for (int i = 0; i < N; i++) {
                int j = rev[i];
                if (j > i) {
                    float t = re[i]; re[i] = re[j]; re[j] = t;
                    t = im[i]; im[i] = im[j]; im[j] = t;
                }
            }
            for (int len = 2; len <= N; len <<= 1) {
                int half = len >> 1;
                int step = N / len;
                for (int i = 0; i < N; i += len) {
                    for (int k = 0; k < half; k++) {
                        float wr = cosT[k * step];
                        float wi = inverse ? -sinT[k * step] : sinT[k * step];
                        int a = i + k, b = a + half;
                        float xr = re[b] * wr - im[b] * wi;
                        float xi = re[b] * wi + im[b] * wr;
                        re[b] = re[a] - xr; im[b] = im[a] - xi;
                        re[a] += xr; im[a] += xi;
                    }
                }
            }
        }

        /** x is mono int16-scale audio, changed in place. */
        void process(float[] x, int n) {
            if (inLen + n > inQ.length) inQ = java.util.Arrays.copyOf(inQ, inLen + n + 1024);
            System.arraycopy(x, 0, inQ, inLen, n);
            inLen += n;
            int used = 0;
            while (inLen - used >= HOP) {
                System.arraycopy(inBuf, HOP, inBuf, 0, N - HOP);
                System.arraycopy(inQ, used, inBuf, N - HOP, HOP);
                used += HOP;
                frame();
            }
            if (used > 0) {
                System.arraycopy(inQ, used, inQ, 0, inLen - used);
                inLen -= used;
            }
            // hand out exactly n samples
            int give = Math.min(n, outLen);
            int pad = n - give;
            for (int i = 0; i < pad; i++) x[i] = 0f;
            System.arraycopy(outQ, 0, x, pad, give);
            System.arraycopy(outQ, give, outQ, 0, outLen - give);
            outLen -= give;
        }

        private void frame() {
            double e = 0;
            for (int i = 0; i < N; i++) {
                re[i] = inBuf[i] * win[i];
                im[i] = 0f;
                e += (double) inBuf[i] * inBuf[i];
            }
            frames++;
            fft(false);
            float[] pw = gTmp;
            double total = 0;
            for (int k = 0; k < BINS; k++) {
                pw[k] = re[k] * re[k] + im[k] * im[k];
                total += pw[k];
            }
            // noise estimate: smoothed power, minimum tracking with slow rise
            for (int k = 0; k < BINS; k++) {
                if (frames <= 12) {
                    smooth[k] = (frames == 1) ? pw[k] : smooth[k] * 0.7f + pw[k] * 0.3f;
                    noise[k] = (frames == 1) ? pw[k] : noise[k] * 0.8f + pw[k] * 0.2f;
                } else {
                    smooth[k] = smooth[k] * 0.75f + pw[k] * 0.25f;
                    float est = smooth[k] * 1.6f;
                    if (est < noise[k]) noise[k] = noise[k] * 0.5f + est * 0.5f;
                    else noise[k] *= 1.0006f;
                }
            }
            // gain per bin (spectral subtraction on power, then smoothing over time and frequency)
            float[] g = new float[BINS];
            for (int k = 0; k < BINS; k++) {
                float p = pw[k] + 1e-3f;
                float r = 1f - over * noise[k] / p;
                float gg = r <= floorG * floorG ? floorG : (float) Math.sqrt(r);
                if (frames <= 12) gg = 1f;
                g[k] = gg;
            }
            for (int k = 0; k < BINS; k++) {
                float a = g[Math.max(0, k - 1)], b = g[k], c = g[Math.min(BINS - 1, k + 1)];
                float f = 0.25f * a + 0.5f * b + 0.25f * c;
                float prev = gain[k];
                gain[k] = f > prev ? prev * 0.4f + f * 0.6f : prev * 0.75f + f * 0.25f;
            }
            // far-voice quieting (High only): when much quieter than your own loud speech
            float expTarget = 1f;
            if (high && frames > 12) {
                float lvl = (float) Math.sqrt(e / N);
                if (lvl > speechRef) speechRef = speechRef * 0.97f + lvl * 0.03f;
                else speechRef *= 0.99985f;
                if (speechRef > 500f && lvl < speechRef * 0.12f) { expTarget = 0.4f; expFrames++; }
            }
            expGain = expTarget < expGain ? expGain * 0.8f + expTarget * 0.2f : expGain * 0.9f + expTarget * 0.1f;

            for (int k = 0; k < BINS; k++) {
                float gg = gain[k] * expGain;
                re[k] *= gg; im[k] *= gg;
                if (k > 0 && k < N / 2) { re[N - k] = re[k]; im[N - k] = -im[k]; }
            }
            fft(true);
            double eo = 0;
            for (int i = 0; i < N; i++) {
                float v = re[i] / N * win[i];
                olap[i] += v;
            }
            if (outLen + HOP > outQ.length) outQ = java.util.Arrays.copyOf(outQ, outLen + HOP + 1024);
            for (int i = 0; i < HOP; i++) { outQ[outLen + i] = olap[i]; eo += (double) olap[i] * olap[i]; }
            outLen += HOP;
            System.arraycopy(olap, HOP, olap, 0, N - HOP);
            java.util.Arrays.fill(olap, N - HOP, N, 0f);
            sumIn += e / N; sumOut += eo / HOP; cntFrames++;
        }

        String summary() {
            if (cntFrames == 0) return (high ? "High" : "Low") + " | no audio";
            double db = 10.0 * Math.log10((sumIn + 1.0) / (sumOut + 1.0));
            return String.format(java.util.Locale.US, "%s | average level cut %.1f dB | far-voice quieting %d%% of time",
                    high ? "High" : "Low", db, (int) (100 * expFrames / Math.max(1, cntFrames)));
        }
    }

    // =========================================================================
    // VOICE BOOST (pure Java): low rumble filter + a little voice presence + a gentle leveler that lifts quiet
    // speech and tames loud speech. Very quiet background (below the gate level) is never lifted.
    // =========================================================================
    static final class VoiceBoost {
        private final double hb0, hb1, hb2, ha1, ha2;
        private final double pb0, pb1, pb2, pa1, pa2;
        private double hx1, hx2, hy1, hy2, px1, px2, py1, py2;
        private final double envAlpha;
        private final double upCoef, downCoef;
        private double env = 0;
        private double gain = 1.0;
        private double maxGainSeen = 1.0, minGainSeen = 1.0;
        private long lifted = 0, total = 0;
        private static final double TARGET = 2600.0;
        private static final double GATE = 140.0;
        private static final double MAX_GAIN = 2.0;
        private static final double MIN_GAIN = 0.55;

        VoiceBoost(int sampleRate) {
            double w0 = 2.0 * Math.PI * 90.0 / sampleRate;
            double cosw = Math.cos(w0), alpha = Math.sin(w0) / (2.0 * 0.7071);
            double a0 = 1 + alpha;
            hb0 = ((1 + cosw) / 2) / a0; hb1 = -(1 + cosw) / a0; hb2 = hb0;
            ha1 = (-2 * cosw) / a0; ha2 = (1 - alpha) / a0;
            // peaking EQ +2.5 dB around 3 kHz
            double A = Math.pow(10.0, 2.5 / 40.0);
            double wp = 2.0 * Math.PI * 3000.0 / sampleRate;
            double cp = Math.cos(wp), al = Math.sin(wp) / (2.0 * 0.9);
            double pa0 = 1 + al / A;
            pb0 = (1 + al * A) / pa0; pb1 = (-2 * cp) / pa0; pb2 = (1 - al * A) / pa0;
            pa1 = (-2 * cp) / pa0; pa2 = (1 - al / A) / pa0;
            envAlpha = 1.0 - Math.exp(-1.0 / (0.02 * sampleRate));
            downCoef = Math.exp(-1.0 / (0.012 * sampleRate));  // gain falls quickly (loud part)
            upCoef = Math.exp(-1.0 / (0.45 * sampleRate));     // gain rises slowly (quiet part)
        }

        /** mono int16-scale audio, changed in place */
        void process(float[] x, int n) {
            for (int i = 0; i < n; i++) {
                double v = x[i];
                double h = hb0 * v + hb1 * hx1 + hb2 * hx2 - ha1 * hy1 - ha2 * hy2;
                hx2 = hx1; hx1 = v; hy2 = hy1; hy1 = h;
                double p = pb0 * h + pb1 * px1 + pb2 * px2 - pa1 * py1 - pa2 * py2;
                px2 = px1; px1 = h; py2 = py1; py1 = p;
                env += envAlpha * (p * p - env);
                double rms = Math.sqrt(env);
                double want;
                if (rms < GATE) want = 1.0;
                else {
                    want = TARGET / rms;
                    if (want > MAX_GAIN) want = MAX_GAIN;
                    if (want < MIN_GAIN) want = MIN_GAIN;
                    if (rms < GATE * 1.6) { // fade in the lift just above the gate
                        double k = (rms - GATE) / (GATE * 0.6);
                        want = 1.0 + (want - 1.0) * k;
                    }
                }
                if (want < gain) gain = want + (gain - want) * downCoef;
                else gain = want + (gain - want) * upCoef;
                double y = p * gain;
                if (y > 28000) y = 28000 + (y - 28000) * 0.1;
                if (y < -28000) y = -28000 + (y + 28000) * 0.1;
                if (y > 32000) y = 32000;
                if (y < -32000) y = -32000;
                x[i] = (float) y;
                total++;
                if (gain > 1.15) lifted++;
                if (gain > maxGainSeen) maxGainSeen = gain;
                if (gain < minGainSeen) minGainSeen = gain;
            }
        }

        String summary() {
            if (total == 0) return "no audio";
            return String.format(java.util.Locale.US, "gain range %.1fx to %.1fx | lifted %d%% of time",
                    minGainSeen, maxGainSeen, (int) (100 * lifted / total));
        }
    }

    // =========================================================================
    // EMBEDDED SCREEN RECORDING SERVICE
    // =========================================================================
    public static class ScreenRecordService extends Service {

        public static final String ACTION_START = "com.usman.ushdscreenrecorder.START";
        public static final String ACTION_CANCEL_START = "com.usman.ushdscreenrecorder.CANCEL_START";
        public static final String ACTION_PAUSE = "com.usman.ushdscreenrecorder.PAUSE";
        public static final String ACTION_RESUME = "com.usman.ushdscreenrecorder.RESUME";
        public static final String ACTION_STOP = "com.usman.ushdscreenrecorder.STOP";
        public static final String ACTION_SAVE = "com.usman.ushdscreenrecorder.SAVE";
        public static final String BROADCAST_STATE = "com.usman.ushdscreenrecorder.STATE";

        public static volatile boolean isRecording = false;
        public static volatile boolean isPaused = false;
        public static String currentTempPath = null;
        public static long startTimeMs = 0;
        public static long pausedStartMs = 0;
        public static long totalPausedMs = 0;
        public static int lastDurationSec = 0;
        public static volatile boolean starting = false;
        public static volatile boolean saveInProgress = false;

        private Runnable startRunnable = null;
        private Runnable stopRunnable = null;
        private Runnable resumeRunnable = null;
        private Runnable callResumeRunnable = null;
        private volatile boolean pendingSave = false;
        private volatile boolean openAppOnStop = false;
        private volatile boolean autoPausedForCall = false;
        private volatile boolean dndActivatedByService = false;
        private int prevInterruptionFilter = -1;
        private String pendingSaveSource = "Auto";
        private String notifOverride = null;
        private String stopWarning = null;
        private Runnable chimeRunnable = null;
        private Runnable countdownTicker = null;
        private Runnable guardRunnable = null;
        private Runnable callGuardRunnable = null;

        private WindowManager windowManager;
        private View floatingRoot;
        private Button floatingToggleBtn;
        private GradientDrawable floatingDotBg;
        private Button floatingPauseBtn;

        private BroadcastReceiver screenOffReceiver;

        private static final String CHANNEL_ID = "us_hd_rec_channel";
        private static final int NOTIF_ID = 101;

        private MediaProjection mediaProjection;
        private VirtualDisplay virtualDisplay;
        private MediaRecorder mediaRecorder;
        private InternalAudioEngine internalEngine;
        private SharedPreferences prefs;
        private BroadcastReceiver batteryReceiver;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());

        private String warningNote = null;
        private String activeRecSummary = "";

        public static int getElapsedSeconds() {
            if (!isRecording) return lastDurationSec;
            long now = isPaused ? pausedStartMs : System.currentTimeMillis();
            long ms = Math.max(0, now - startTimeMs - totalPausedMs);
            return (int) (ms / 1000L);
        }

        @Override
        public void onCreate() {
            super.onCreate();
            try {
                MainActivity.installCrashHandler(this);
                prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                createNotificationChannel();
                registerBatteryProtection();
                registerScreenOffReceiver();
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "Service onCreate failed", e);
            }
        }

        @Override
        public int onStartCommand(Intent intent, int flags, int startId) {
            String action = intent != null ? intent.getAction() : null;
            boolean fromNotif = intent != null && intent.getBooleanExtra("from_notif", false);

            try {
                if (ACTION_START.equals(action)) {
                    final boolean busyNow = isRecording || starting || saveInProgress;
                    if (!busyNow && stopRunnable != null) {
                        mainHandler.removeCallbacks(stopRunnable);
                        stopRunnable = null;
                    }
                    boolean fgOk = enterForeground();
                    if (!fgOk) {
                        isRecording = false;
                        isPaused = false;
                        sendStateBroadcast(false, false, "Could not start foreground service. Please check the Error Log.");
                        stopSelf();
                        return START_NOT_STICKY;
                    }
                    if (busyNow) {
                        if (saveInProgress && !isRecording && !starting && stopRunnable == null) {
                            // save is still running: make sure the service closes itself after it
                            stopRunnable = new Runnable() {
                                @Override
                                public void run() {
                                    if (isRecording || starting) { stopRunnable = null; return; }
                                    if (saveInProgress) { mainHandler.postDelayed(this, 500); return; }
                                    stopRunnable = null;
                                    stopForegroundCompat();
                                    stopSelf();
                                }
                            };
                            mainHandler.postDelayed(stopRunnable, 500);
                        }
                        return START_NOT_STICKY;
                    }
                    int resultCode = intent.getIntExtra("resultCode", -1);
                    Intent data;
                    if (Build.VERSION.SDK_INT >= 33) {
                        data = intent.getParcelableExtra("data", Intent.class);
                    } else {
                        data = intent.getParcelableExtra("data");
                    }
                    startRecording(resultCode, data);

                } else if (ACTION_CANCEL_START.equals(action)) {
                    if (fromNotif) MainActivity.logEvent(this, "NOTIFICATION_CONTROLS", true, "Cancel Start tapped");
                    cancelPendingStart();
                    stopForegroundCompat();
                    stopSelf();

                } else if (ACTION_PAUSE.equals(action)) {
                    if (fromNotif) MainActivity.logEvent(this, "NOTIFICATION_CONTROLS", true, "Pause tapped");
                    autoPausedForCall = false;
                    pauseRecording(false);

                } else if (ACTION_RESUME.equals(action)) {
                    if (fromNotif) MainActivity.logEvent(this, "NOTIFICATION_CONTROLS", true, "Resume tapped");
                    autoPausedForCall = false;
                    resumeRecording(false);

                } else if (ACTION_STOP.equals(action)) {
                    if (fromNotif) {
                        MainActivity.logEvent(this, "NOTIFICATION_CONTROLS", true, "Stop tapped");
                        openAppOnStop = true;
                    }
                    if (isRecording) {
                        stopRecording();
                    } else {
                        cancelPendingStart();
                        stopForegroundCompat();
                        stopSelf();
                    }
                } else if (ACTION_SAVE.equals(action)) {
                    if (fromNotif) MainActivity.logEvent(this, "NOTIFICATION_CONTROLS", true, "Save tapped");
                    if (isRecording) {
                        openAppOnStop = false;
                        pendingSave = true;
                        pendingSaveSource = fromNotif ? "Notification" : "Action";
                        stopRecording();
                    } else if (starting) {
                        cancelPendingStart();
                        stopForegroundCompat();
                        stopSelf();
                    }
                } else {
                    if (!isRecording) {
                        stopForegroundCompat();
                        stopSelf();
                    }
                }
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "Service onStartCommand failed", e);
                isRecording = false;
                isPaused = false;
                restoreDndIfNeeded();
                removeFloatingButton();
                sendStateBroadcast(false, false, "Service Error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                stopForegroundCompat();
                stopSelf();
            }
            return START_NOT_STICKY;
        }

        private boolean hasAudioPermission() {
            if (Build.VERSION.SDK_INT >= 23) {
                return checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
            }
            return true;
        }

        private Notification buildNotification() {
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(this, CHANNEL_ID)
                    : new Notification.Builder(this);

            String statusText;
            if (notifOverride != null) {
                statusText = notifOverride;
            } else if (autoPausedForCall && isPaused) {
                statusText = "Paused (Call in progress)";
            } else if (isPaused) {
                statusText = "Recording Paused";
            } else {
                statusText = "Recording screen in HD...";
            }

            builder.setContentTitle(APP_NAME)
                    .setContentText(statusText)
                    .setSmallIcon(android.R.drawable.presence_video_online)
                    .setOngoing(true);

            int piFlags = (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0)
                    | PendingIntent.FLAG_UPDATE_CURRENT;

            try {
                Intent open = new Intent(this, MainActivity.class);
                open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                builder.setContentIntent(PendingIntent.getActivity(this, 0, open, piFlags));

                if (starting && notifOverride != null) {
                    Intent cancelIntent = new Intent(this, ScreenRecordService.class);
                    cancelIntent.setAction(ACTION_CANCEL_START);
                    cancelIntent.putExtra("from_notif", true);
                    PendingIntent cancelPi = PendingIntent.getService(this, 4, cancelIntent, piFlags);
                    builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelPi);
                } else if (notifOverride == null) {
                    if (Build.VERSION.SDK_INT >= 24) {
                        Intent prIntent = new Intent(this, ScreenRecordService.class);
                        prIntent.setAction(isPaused ? ACTION_RESUME : ACTION_PAUSE);
                        prIntent.putExtra("from_notif", true);
                        PendingIntent prPi = PendingIntent.getService(this, 1, prIntent, piFlags);
                        builder.addAction(
                                isPaused ? android.R.drawable.ic_media_play : android.R.drawable.ic_media_pause,
                                isPaused ? "Resume" : "Pause",
                                prPi
                        );
                    }

                    Intent stopIntent = new Intent(this, ScreenRecordService.class);
                    stopIntent.setAction(ACTION_STOP);
                    stopIntent.putExtra("from_notif", true);
                    PendingIntent stopPi = PendingIntent.getService(this, 2, stopIntent, piFlags);
                    builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPi);

                    Intent saveIntent = new Intent(this, ScreenRecordService.class);
                    saveIntent.setAction(ACTION_SAVE);
                    saveIntent.putExtra("from_notif", true);
                    PendingIntent savePi = PendingIntent.getService(this, 3, saveIntent, piFlags);
                    builder.addAction(android.R.drawable.ic_menu_save, "Save", savePi);
                }
            } catch (Exception ignored) {}

            return builder.build();
        }

        private void updateNotification() {
            try {
                NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (nm != null) {
                    nm.notify(NOTIF_ID, buildNotification());
                }
            } catch (Exception ignored) {}
        }

        private boolean enterForeground() {
            Notification notif = buildNotification();

            if (Build.VERSION.SDK_INT >= 29) {
                int mp = ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION;
                int[] attempts;
                if (Build.VERSION.SDK_INT >= 30 && hasAudioPermission()) {
                    attempts = new int[]{mp | ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE, mp, 0};
                } else {
                    attempts = new int[]{mp, 0};
                }
                Exception last = null;
                for (int type : attempts) {
                    try {
                        if (type == 0) {
                            startForeground(NOTIF_ID, notif);
                        } else {
                            startForeground(NOTIF_ID, notif, type);
                        }
                        return true;
                    } catch (Exception e) {
                        last = e;
                        MainActivity.saveErrorLog(this, "startForeground(type=" + type + ") failed", e);
                    }
                }
                sendStateBroadcast(false, false, "ForegroundService Error: "
                        + (last != null ? last.getClass().getSimpleName() + " - " + last.getMessage() : "unknown"));
                return false;
            } else {
                try {
                    startForeground(NOTIF_ID, notif);
                    return true;
                } catch (Exception e) {
                    MainActivity.saveErrorLog(this, "startForeground failed", e);
                    sendStateBroadcast(false, false, "ForegroundService Error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                    return false;
                }
            }
        }

        private void stopForegroundCompat() {
            try {
                if (Build.VERSION.SDK_INT >= 24) {
                    stopForeground(Service.STOP_FOREGROUND_REMOVE);
                } else {
                    stopForeground(true);
                }
            } catch (Exception ignored) {}
        }

        private static int evenMult16(int v) {
            int r = (v / 16) * 16;
            return Math.max(r, 16);
        }

        private int parseVideoBitrate(String brPref) {
            if (brPref == null) return 6000000;
            if (brPref.startsWith("2 Mbps")) return 2000000;
            if (brPref.startsWith("3 Mbps")) return 3000000;
            if (brPref.startsWith("4 Mbps")) return 4000000;
            if (brPref.startsWith("6 Mbps")) return 6000000;
            if (brPref.startsWith("8 Mbps")) return 8000000;
            if (brPref.startsWith("10 Mbps")) return 10000000;
            if (brPref.startsWith("16 Mbps")) return 16000000;
            return 6000000;
        }

        private int parseAudioBitrate(String aqPref) {
            if (aqPref == null) return 256000;
            if (aqPref.contains("256")) return 256000;
            if (aqPref.contains("192")) return 192000;
            return 128000;
        }

        /** Reads "Game NN% ... Mic NN%" from the saved choice (old and new names both work). Default: Game 50%, Mic 100%. */
        private float[] resolveVolumeBalance(String balPref) {
            try {
                java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("Game\\s+(\\d+)%.*Mic\\s+(\\d+)%").matcher(balPref == null ? "" : balPref);
                if (m.find()) {
                    float g = Integer.parseInt(m.group(1)) / 100f;
                    float mic = Integer.parseInt(m.group(2)) / 100f;
                    if (g >= 0.05f && g <= 2f && mic >= 0.05f && mic <= 2f) return new float[]{g, mic};
                }
            } catch (Exception ignored) {}
            return new float[]{0.50f, 1.00f};
        }

        private MediaRecorder buildRecorder(String path, int w, int h, int fps, int vBitrate,
                                            boolean useHevc, boolean audio, int audioSrcConst,
                                            int aSampleRate, int aBitrate) throws Exception {
            MediaRecorder mr = Build.VERSION.SDK_INT >= 31 ? new MediaRecorder(this) : new MediaRecorder();
            try {
                if (audio) {
                    mr.setAudioSource(audioSrcConst);
                }
                mr.setVideoSource(MediaRecorder.VideoSource.SURFACE);
                mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mr.setOutputFile(path);
                mr.setVideoSize(w, h);
                if (useHevc && Build.VERSION.SDK_INT >= 29) {
                    mr.setVideoEncoder(MediaRecorder.VideoEncoder.HEVC);
                } else {
                    mr.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
                }
                mr.setVideoEncodingBitRate(vBitrate);
                mr.setVideoFrameRate(fps);
                if (audio) {
                    mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                    mr.setAudioChannels(1);
                    mr.setAudioSamplingRate(aSampleRate);
                    mr.setAudioEncodingBitRate(aBitrate);
                }
                mr.prepare();
                return mr;
            } catch (Exception e) {
                try { mr.reset(); } catch (Exception ignored) {}
                try { mr.release(); } catch (Exception ignored) {}
                throw e;
            }
        }

        private void startRecording(int resultCode, Intent data) {
            try {
                if (data == null) {
                    throw new IllegalStateException("Screen capture permission data is null");
                }

                openAppOnStop = false;
                autoPausedForCall = false;
                File dir = new File(getExternalFilesDir(null), "temp");
                if (!dir.exists()) dir.mkdirs();
                MainActivity.deleteDirContents(dir);
                File tempFile = new File(dir, "temp_screen_rec.mp4");
                currentTempPath = tempFile.getAbsolutePath();

                DisplayMetrics metrics = new DisplayMetrics();
                WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
                wm.getDefaultDisplay().getRealMetrics(metrics);
                int nativeW = metrics.widthPixels;
                int nativeH = metrics.heightPixels;
                int shortSide = Math.min(nativeW, nativeH);
                int longSide = Math.max(nativeW, nativeH);

                String orientPref = prefs.getString("orientation", "Auto");
                boolean portrait;
                if ("Portrait".equals(orientPref)) portrait = true;
                else if ("Landscape".equals(orientPref)) portrait = false;
                else portrait = nativeH >= nativeW;

                String resPref = prefs.getString("resolution", "720p (HD)");
                int targetShort = shortSide;
                if ("720p (HD)".equals(resPref)) targetShort = 720;
                else if ("1080p (Full HD)".equals(resPref)) targetShort = 1080;

                int prefFps = "60 FPS".equals(prefs.getString("fps", "30 FPS")) ? 60 : 30;
                String brPref = prefs.getString("bitrate", MainActivity.is64BitDevice() ? "6 Mbps (HD)" : "4 Mbps (HD - Low MB)");
                int prefBitrate = parseVideoBitrate(brPref);

                boolean wantHevc = prefs.getString("codec", "H.264 (Best Compatibility)").contains("HEVC");
                String audioSource = prefs.getString("audio_source", Build.VERSION.SDK_INT >= 29 ? AUDIO_INTERNAL_MIC : AUDIO_MIC_CLEAR);
                String aqPref = prefs.getString("audio_quality", MainActivity.is64BitDevice() ? "Studio HD (256 kbps)" : "HD (192 kbps)");
                int prefABitrate = parseAudioBitrate(aqPref);
                String balPref = prefs.getString("audio_balance", BAL_G50);
                float[] gains = resolveVolumeBalance(balPref);

                boolean wantInternalOnly = AUDIO_INTERNAL_ONLY.equals(audioSource);
                boolean wantInternalMic = AUDIO_INTERNAL_MIC.equals(audioSource);
                boolean wantInternalMode = wantInternalOnly || wantInternalMic;

                MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
                mediaProjection = mpm.getMediaProjection(resultCode, data);
                if (mediaProjection == null) {
                    throw new IllegalStateException("MediaProjection is null");
                }
                mediaProjection.registerCallback(new MediaProjection.Callback() {
                    @Override
                    public void onStop() {
                        mainHandler.post(() -> {
                            if (isRecording) stopRecording();
                        });
                    }
                }, mainHandler);

                boolean useInternalEngine = false;
                if (wantInternalMode) {
                    if (Build.VERSION.SDK_INT < 29) {
                        MainActivity.logEvent(this, "INTERNAL_AUDIO", false, "Android 10+ required (SDK=" + Build.VERSION.SDK_INT + ")");
                        warningNote = "Internal Audio requires Android 10+. Recording with HD Microphone instead.";
                    } else if (!hasAudioPermission()) {
                        MainActivity.logEvent(this, "INTERNAL_AUDIO", false, "RECORD_AUDIO permission missing");
                        warningNote = "Audio permission not granted. Recording video without sound.";
                    } else {
                        useInternalEngine = true;
                    }
                }

                int chosenW = 0, chosenH = 0;
                int chosenFps = prefFps;
                int chosenBitrate = prefBitrate;
                boolean chosenHevc = wantHevc;

                if (useInternalEngine) {
                    int ts = Math.min(targetShort, shortSide);
                    double scale = (double) ts / (double) shortSide;
                    int s = evenMult16((int) Math.round(shortSide * scale));
                    int l = evenMult16((int) Math.round(longSide * scale));
                    chosenW = portrait ? s : l;
                    chosenH = portrait ? l : s;
                    activeRecSummary = chosenW + "x" + chosenH + " " + chosenFps + "fps "
                            + (chosenBitrate / 1000000) + "Mbps " + (chosenHevc ? "HEVC" : "H264")
                            + " | " + (wantInternalMic ? ("Internal+Mic [" + balPref + "]") : "InternalOnly(MicMute)")
                            + " " + (prefABitrate / 1000) + "kbps";
                } else {
                    prepareMediaRecorderFallback(shortSide, longSide, portrait, targetShort,
                            prefFps, prefBitrate, wantHevc, audioSource, prefABitrate);
                    chosenW = preparedMrW;
                    chosenH = preparedMrH;
                }

                final boolean finalUseInternal = useInternalEngine;
                final boolean finalIncludeMic = wantInternalMic;
                final int fw = chosenW, fh = chosenH, fdpi = metrics.densityDpi;
                final int fFps = chosenFps, fBr = chosenBitrate, fABr = prefABitrate;
                final boolean fHevc = chosenHevc;
                final int fShort = shortSide, fLong = longSide, fTarget = targetShort;
                final boolean fPort = portrait;
                final String fAudioSrc = audioSource;
                final float fGameGain = gains[0], fMicGain = gains[1];

                starting = true;
                final long waitMs = MainActivity.startDelaySec(prefs) * 1000L;
                startRunnable = () -> {
                    startRunnable = null;
                    try {
                        beginCapture(finalUseInternal, finalIncludeMic, fw, fh, fdpi, fFps, fBr, fHevc, fABr,
                                fGameGain, fMicGain, fShort, fLong, fPort, fTarget, fAudioSrc);
                    } catch (Exception e) {
                        failStart(e);
                    }
                };
                chimeRunnable = () -> {
                    chimeRunnable = null;
                    if (!starting) return;
                    long d = announceStart();
                    if (startRunnable != null) mainHandler.postDelayed(startRunnable, d);
                };
                if (waitMs > 0) {
                    beginCountdown(System.currentTimeMillis() + waitMs);
                    mainHandler.postDelayed(chimeRunnable, waitMs);
                } else {
                    notifOverride = "Starting recording...";
                    updateNotification();
                    mainHandler.post(chimeRunnable);
                }
                sendStateBroadcast(false, false, null);
            } catch (Exception e) {
                failStart(e);
            }
        }

        private int preparedMrW = 0, preparedMrH = 0;

        private void prepareMediaRecorderFallback(int shortSide, int longSide, boolean portrait,
                                                  int targetShort, int prefFps, int prefBitrate,
                                                  boolean wantHevc, String audioSource, int prefABitrate) throws Exception {
            boolean wantAudio = !AUDIO_MUTE.equals(audioSource) && !AUDIO_INTERNAL_ONLY.equals(audioSource) && hasAudioPermission();
            int primaryAudioSrc = MediaRecorder.AudioSource.MIC;
            if (AUDIO_MIC_CLEAR.equals(audioSource)) {
                primaryAudioSrc = MediaRecorder.AudioSource.VOICE_RECOGNITION;
            } else if (AUDIO_MIC_LOUD.equals(audioSource)) {
                primaryAudioSrc = MediaRecorder.AudioSource.CAMCORDER;
            }

            if (!AUDIO_MUTE.equals(audioSource) && !hasAudioPermission() && warningNote == null) {
                warningNote = "Microphone permission not granted. Recording video without audio.";
            }

            int mrABitrate = Math.min(prefABitrate, 192000);
            int[][] ladder = new int[][]{
                    {targetShort, prefFps, prefBitrate, wantHevc ? 1 : 0, 1, 1, 48000},
                    {targetShort, prefFps, prefBitrate, 0, 1, 0, 44100},
                    {Math.min(targetShort, 1080), 30, Math.min(prefBitrate, 6000000), 0, 1, 0, 44100},
                    {Math.min(targetShort, 720), 30, Math.min(prefBitrate, 4000000), 0, 1, 0, 44100},
                    {Math.min(targetShort, 720), 30, 3000000, 0, 0, 0, 44100}
            };

            MediaRecorder prepared = null;
            Exception lastPrepErr = null;
            int stepUsed = 0;

            for (int i = 0; i < ladder.length && prepared == null; i++) {
                int ts = Math.min(ladder[i][0], shortSide);
                double scale = (double) ts / (double) shortSide;
                int s = evenMult16((int) Math.round(shortSide * scale));
                int l = evenMult16((int) Math.round(longSide * scale));
                int w = portrait ? s : l;
                int h = portrait ? l : s;
                boolean useHevc = ladder[i][3] == 1;
                boolean useAudio = wantAudio && ladder[i][4] == 1;
                int aSrc = (ladder[i][5] == 1) ? primaryAudioSrc : MediaRecorder.AudioSource.MIC;
                int aSr = ladder[i][6];
                try {
                    prepared = buildRecorder(currentTempPath, w, h, ladder[i][1], ladder[i][2],
                            useHevc, useAudio, aSrc, aSr, mrABitrate);
                    preparedMrW = w;
                    preparedMrH = h;
                    stepUsed = i;
                    activeRecSummary = w + "x" + h + " " + ladder[i][1] + "fps "
                            + (ladder[i][2] / 1000000) + "Mbps " + (useHevc ? "HEVC" : "H264")
                            + " | " + (useAudio ? (audioSource + " " + (mrABitrate / 1000) + "kbps@" + aSr + "Hz") : "Mute")
                            + " (step " + stepUsed + ")";
                    if (useAudio) {
                        MainActivity.logEvent(this, "AUDIO_QUALITY", true,
                                "Wideband HD Mic src=" + aSrc + " " + (mrABitrate / 1000) + "kbps@" + aSr + "Hz");
                    }
                    if (wantAudio && !useAudio) {
                        warningNote = "Microphone could not start. Recording video without audio.";
                    } else if (i >= 2 && warningNote == null) {
                        warningNote = "Adjusted to the best supported HD quality for your device.";
                    }
                } catch (Exception e) {
                    lastPrepErr = e;
                    MainActivity.saveErrorLog(this, "MediaRecorder prepare attempt " + i + " failed ("
                            + w + "x" + h + ", audio=" + useAudio + ")", e);
                    File f = new File(currentTempPath);
                    if (f.exists()) f.delete();
                }
            }

            if (prepared == null) {
                throw new RuntimeException("MediaRecorder prepare failed on all settings: "
                        + (lastPrepErr != null ? lastPrepErr.getMessage() : "unknown"));
            }
            mediaRecorder = prepared;
        }

        private long announceStart() {
            if (prefs.getBoolean("tone", true)) {
                MainActivity.playChime(this, true);
                return 1250;
            }
            return 100;
        }

        private void beginCountdown(final long endAtMs) {
            countdownTicker = new Runnable() {
                @Override
                public void run() {
                    long left = endAtMs - System.currentTimeMillis();
                    if (!starting || left <= 0) {
                        notifOverride = null;
                        countdownTicker = null;
                        return;
                    }
                    notifOverride = "Starting in " + ((left + 999) / 1000) + " s (Tap Cancel to abort)";
                    updateNotification();
                    mainHandler.postDelayed(this, 1000);
                }
            };
            mainHandler.post(countdownTicker);
        }

        private void cancelTimers() {
            if (guardRunnable != null) {
                mainHandler.removeCallbacks(guardRunnable);
                guardRunnable = null;
            }
            if (callGuardRunnable != null) {
                mainHandler.removeCallbacks(callGuardRunnable);
                callGuardRunnable = null;
            }
            if (callResumeRunnable != null) {
                mainHandler.removeCallbacks(callResumeRunnable);
                callResumeRunnable = null;
            }
            if (resumeRunnable != null) {
                mainHandler.removeCallbacks(resumeRunnable);
                resumeRunnable = null;
            }
        }

        private void enableAutoDndIfSet() {
            if (!prefs.getBoolean("auto_dnd", false)) {
                MainActivity.logEvent(this, "AUTO_DND", true, "Off (not enabled)");
                return;
            }
            try {
                if (Build.VERSION.SDK_INT >= 23) {
                    NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                    if (nm != null && nm.isNotificationPolicyAccessGranted()) {
                        prevInterruptionFilter = nm.getCurrentInterruptionFilter();
                        prefs.edit().putInt("dnd_prev_filter", prevInterruptionFilter).commit();
                        dndActivatedByService = true;
                        nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALARMS);
                        MainActivity.logEvent(this, "AUTO_DND", true, "silenced calls & notifications during recording");
                    } else {
                        MainActivity.logEvent(this, "AUTO_DND", false, "skipped: Do Not Disturb access not granted");
                    }
                }
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "enableAutoDndIfSet failed", e);
                MainActivity.logEvent(this, "AUTO_DND", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        private void restoreDndIfNeeded() {
            if (!dndActivatedByService) return;
            dndActivatedByService = false;
            try {
                if (Build.VERSION.SDK_INT >= 23) {
                    NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                    if (nm != null && nm.isNotificationPolicyAccessGranted()) {
                        int restore = (prevInterruptionFilter > 0)
                                ? prevInterruptionFilter
                                : NotificationManager.INTERRUPTION_FILTER_ALL;
                        nm.setInterruptionFilter(restore);
                        prefs.edit().remove("dnd_prev_filter").commit();
                        MainActivity.logEvent(this, "AUTO_DND", true, "restored normal ringer & notification state");
                    }
                }
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "restoreDndIfNeeded failed", e);
                MainActivity.logEvent(this, "AUTO_DND", false, e.getMessage());
            }
        }

        private void startGuard() {
            guardRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!isRecording) return;
                    try {
                        File dir = getExternalFilesDir(null);
                        if (dir == null) dir = getFilesDir();
                        long free = new StatFs(dir.getAbsolutePath()).getAvailableBytes();
                        if (free < 60L * 1024L * 1024L) {
                            MainActivity.logEvent(ScreenRecordService.this, "STORAGE_GUARD", false,
                                    "free space " + (free / 1048576L) + " MB, recording stopped");
                            stopWarning = "Storage almost full. Recording stopped and kept in the app. Free up space, then tap Save.";
                            MainActivity.postAlert(ScreenRecordService.this, 7104, APP_NAME,
                                    "Storage almost full. Recording stopped and kept in the app.");
                            openAppOnStop = false;
                            stopRecording();
                            return;
                        }
                    } catch (Exception ignored) {}
                    mainHandler.postDelayed(this, 5000);
                }
            };
            mainHandler.postDelayed(guardRunnable, 5000);
        }

        /**
         * Built-in Call Guard (zero extra permissions):
         * Keeps recording smoothly while an incoming call rings (MODE_RINGTONE is ignored).
         * Only pauses when the user actually answers the call (MODE_IN_CALL / MODE_IN_COMMUNICATION),
         * and auto-resumes 1.5s after the call ends.
         */
        private void startCallGuard() {
            callGuardRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!isRecording) return;
                    try {
                        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
                        if (am != null) {
                            int mode = am.getMode();
                            boolean answeredCall = (mode == AudioManager.MODE_IN_CALL
                                    || mode == AudioManager.MODE_IN_COMMUNICATION);
                            if (answeredCall && !isPaused) {
                                autoPausedForCall = true;
                                if (callResumeRunnable != null) {
                                    mainHandler.removeCallbacks(callResumeRunnable);
                                    callResumeRunnable = null;
                                }
                                MainActivity.logEvent(ScreenRecordService.this, "CALL_GUARD", true,
                                        "auto-paused because call was answered (mode=" + mode + ")");
                                pauseRecording(true);
                            } else if (!answeredCall && autoPausedForCall && isPaused) {
                                if (callResumeRunnable == null) {
                                    callResumeRunnable = () -> {
                                        callResumeRunnable = null;
                                        if (isRecording && isPaused && autoPausedForCall) {
                                            autoPausedForCall = false;
                                            MainActivity.logEvent(ScreenRecordService.this, "CALL_GUARD", true,
                                                    "call ended - auto-resumed recording");
                                            resumeRecording(true);
                                        }
                                    };
                                    mainHandler.postDelayed(callResumeRunnable, 1500);
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                    mainHandler.postDelayed(this, 1500);
                }
            };
            mainHandler.postDelayed(callGuardRunnable, 1500);
        }

        private void registerScreenOffReceiver() {
            try {
                screenOffReceiver = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context context, Intent intent) {
                        if (!isRecording || !prefs.getBoolean("screen_off_save", true)) return;
                        MainActivity.logEvent(ScreenRecordService.this, "SCREEN_OFF_SAVE", true,
                                "screen turned off - stopping and auto-saving");
                        openAppOnStop = false;
                        pendingSave = true;
                        pendingSaveSource = "Screen-Off";
                        stopRecording();
                    }
                };
                IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_OFF);
                if (Build.VERSION.SDK_INT >= 33) {
                    registerReceiver(screenOffReceiver, f, Context.RECEIVER_NOT_EXPORTED);
                } else {
                    registerReceiver(screenOffReceiver, f);
                }
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "registerScreenOffReceiver failed", e);
            }
        }

        private void startAutoSave(final String trigger) {
            final String path = currentTempPath;
            if (path == null) return;
            saveInProgress = true;
            new Thread(() -> {
                final File src = new File(path);
                final long size = src.length();
                final Uri u = MainActivity.saveTempToMovies(getApplicationContext(), src, MainActivity.defaultVideoName());
                mainHandler.post(() -> {
                    saveInProgress = false;
                    notifOverride = null;
                    if (u != null) {
                        src.delete();
                        if (path.equals(currentTempPath)) currentTempPath = null;
                        MainActivity.cleanupStorage(getApplicationContext(), false);
                        MainActivity.logEvent(this, "AUTO_SAVE", true,
                                String.format(Locale.US, "trigger=%s saved (%.2f MB) in Movies/%s",
                                        trigger, size / 1048576.0, SAVE_FOLDER));
                        doVibrate(120);
                        MainActivity.postAlert(this, 7103, APP_NAME, "Recording saved to your phone");
                        try {
                            Intent i = new Intent(BROADCAST_STATE);
                            i.setPackage(getPackageName());
                            i.putExtra("recording", false);
                            i.putExtra("paused", false);
                            i.putExtra("saved_uri", u.toString());
                            sendBroadcast(i);
                        } catch (Exception ignored) {}
                    } else {
                        MainActivity.logEvent(this, "AUTO_SAVE", false, "trigger=" + trigger + " copy failed (see Error Log)");
                        MainActivity.postAlert(this, 7103, APP_NAME,
                                "Recording could not be saved automatically. Open the app and tap Save.");
                        sendStateBroadcast(false, false, null);
                    }
                    stopForegroundCompat();
                });
            }).start();
        }

        private void beginCapture(boolean useInternal, boolean includeMic, int w, int h, int dpi,
                                  int fps, int vBitrate, boolean useHevc, int aBitrate,
                                  float gameGain, float micGain,
                                  int shortSide, int longSide, boolean portrait, int targetShort,
                                  String audioSource) throws Exception {
            if (mediaProjection == null) {
                throw new IllegalStateException("Recording was cancelled before start");
            }

            Surface targetSurface = null;

            if (useInternal && Build.VERSION.SDK_INT >= 29) {
                try {
                    internalEngine = new InternalAudioEngine(
                            this, mediaProjection, currentTempPath,
                            w, h, fps, vBitrate, useHevc, aBitrate, includeMic, gameGain, micGain);
                    targetSurface = internalEngine.prepareAndStart();
                    MainActivity.logEvent(this, "INTERNAL_AUDIO", true,
                            (includeMic ? "Internal+Mic" : "InternalOnly(MicMute)")
                                    + " " + (internalEngine.internalChannels == 2 ? "Stereo" : "Mono")
                                    + " @" + internalEngine.sampleRate + "Hz " + (aBitrate / 1000) + "kbps"
                                    + (includeMic ? String.format(Locale.US, " (G=%.0f%% M=%.0f%%)", gameGain * 100f, micGain * 100f) : ""));
                } catch (Exception ie) {
                    MainActivity.saveErrorLog(this, "InternalAudioEngine failed, falling back to MediaRecorder", ie);
                    MainActivity.logEvent(this, "INTERNAL_AUDIO", false,
                            "fallback triggered: " + ie.getClass().getSimpleName() + ": " + ie.getMessage());
                    if (internalEngine != null) {
                        try { internalEngine.stopAndRelease(); } catch (Exception ignored) {}
                        internalEngine = null;
                    }
                    File f = new File(currentTempPath);
                    if (f.exists()) f.delete();
                    warningNote = "Internal Audio could not start. Recording in safe HD mode.";
                    prepareMediaRecorderFallback(shortSide, longSide, portrait, targetShort,
                            fps, vBitrate, useHevc, includeMic ? AUDIO_MIC_CLEAR : AUDIO_MUTE, aBitrate);
                    w = preparedMrW;
                    h = preparedMrH;
                    targetSurface = mediaRecorder.getSurface();
                }
            } else {
                if (mediaRecorder == null) {
                    throw new IllegalStateException("MediaRecorder was cancelled before start");
                }
                targetSurface = mediaRecorder.getSurface();
            }

            virtualDisplay = mediaProjection.createVirtualDisplay(
                    "US_HD_Display",
                    w, h, dpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    targetSurface, null, null
            );

            if (mediaRecorder != null && internalEngine == null) {
                mediaRecorder.start();
            }

            isRecording = true;
            isPaused = false;
            starting = false;
            startTimeMs = System.currentTimeMillis();
            totalPausedMs = 0;
            pausedStartMs = 0;

            enableAutoDndIfSet();
            notifOverride = null;
            updateNotification();
            showFloatingButtonIfEnabled();
            startGuard();
            startCallGuard();
            doVibrate(80);
            MainActivity.logEvent(this, "START_RECORDING", true, activeRecSummary);
            sendStateBroadcastFull(true, false, null, warningNote);
            warningNote = null;
        }

        private void failStart(Exception e) {
            isRecording = false;
            isPaused = false;
            starting = false;
            autoPausedForCall = false;
            notifOverride = null;
            cancelTimers();
            restoreDndIfNeeded();
            removeFloatingButton();
            MainActivity.saveErrorLog(this, "startRecording failed", e);
            MainActivity.logEvent(this, "START_RECORDING", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            releaseAll();
            if (currentTempPath != null) {
                new File(currentTempPath).delete();
                currentTempPath = null;
            }
            sendStateBroadcast(false, false, "Recorder Error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            stopForegroundCompat();
            stopSelf();
        }

        private void cancelPendingStart() {
            if (chimeRunnable != null) {
                mainHandler.removeCallbacks(chimeRunnable);
                chimeRunnable = null;
            }
            if (countdownTicker != null) {
                mainHandler.removeCallbacks(countdownTicker);
                countdownTicker = null;
            }
            notifOverride = null;
            if (startRunnable != null) {
                mainHandler.removeCallbacks(startRunnable);
                startRunnable = null;
            }
            if (starting) {
                starting = false;
                releaseAll();
                if (currentTempPath != null) {
                    new File(currentTempPath).delete();
                    currentTempPath = null;
                }
                MainActivity.logEvent(this, "START_DELAY", true, "cancelled before recording began");
                sendStateBroadcast(false, false, null);
            }
        }

        private void pauseRecording(boolean byCallGuard) {
            if (!isRecording || isPaused || Build.VERSION.SDK_INT < 24) return;
            try {
                if (internalEngine != null) {
                    internalEngine.pause();
                } else if (mediaRecorder != null) {
                    mediaRecorder.pause();
                } else {
                    return;
                }
                isPaused = true;
                pausedStartMs = System.currentTimeMillis();
                MainActivity.logEvent(this, "PAUSE", true,
                        "paused at " + MainActivity.fmtClock(getElapsedSeconds())
                                + (byCallGuard ? " (Call Guard)" : "")
                                + (internalEngine != null ? " (InternalEngine)" : " (MediaRecorder)"));
                updateNotification();
                updateFloatingButtonUI();
                doVibrate(40);
                // Play short pause chime AFTER pause so it is never recorded into the video
                if (!byCallGuard && prefs.getBoolean("tone", true)) {
                    MainActivity.playPauseResumeChime(this, false);
                }
                sendStateBroadcast(true, true, null);
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "pauseRecording failed", e);
                MainActivity.logEvent(this, "PAUSE", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        private void resumeRecording(final boolean byCallGuard) {
            if (!isRecording || !isPaused || Build.VERSION.SDK_INT < 24) return;
            if (resumeRunnable != null) return;
            if (!byCallGuard && prefs.getBoolean("tone", true)) {
                // Play short resume chime BEFORE resuming so it does not bleed into the video
                MainActivity.playPauseResumeChime(this, true);
                resumeRunnable = () -> {
                    resumeRunnable = null;
                    performResume(false);
                };
                mainHandler.postDelayed(resumeRunnable, 380);
            } else {
                performResume(byCallGuard);
            }
        }

        private void performResume(boolean byCallGuard) {
            if (!isRecording || !isPaused || Build.VERSION.SDK_INT < 24) return;
            try {
                if (internalEngine != null) {
                    internalEngine.resume();
                } else if (mediaRecorder != null) {
                    mediaRecorder.resume();
                } else {
                    return;
                }
                long pausedForSec = Math.max(0, System.currentTimeMillis() - pausedStartMs) / 1000L;
                isPaused = false;
                totalPausedMs += Math.max(0, System.currentTimeMillis() - pausedStartMs);
                pausedStartMs = 0;
                MainActivity.logEvent(this, "RESUME", true,
                        "resumed after " + pausedForSec + "s pause"
                                + (byCallGuard ? " (Call Guard)" : "")
                                + (internalEngine != null ? " (InternalEngine)" : " (MediaRecorder)"));
                updateNotification();
                updateFloatingButtonUI();
                doVibrate(40);
                sendStateBroadcast(true, false, null);
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "resumeRecording failed", e);
                MainActivity.logEvent(this, "RESUME", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        // =====================================================================
        // TOP-RIGHT JIESHUO & TALKBACK FLOATING BUTTON (RIGHT-SWIPE ORDER)
        // Double-tap "US Recorder Controls" -> Swipe Right: Pause -> Stop -> Save -> Close
        // =====================================================================
        private int dpS(int v) {
            return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
        }

        private int getStatusBarHeight() {
            int resId = getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                return getResources().getDimensionPixelSize(resId);
            }
            return dpS(28);
        }

        private int getNavBarHeight() {
            try {
                int resId = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
                if (resId > 0) return getResources().getDimensionPixelSize(resId);
            } catch (Exception ignored) {}
            return dpS(24);
        }

        private Button makeFloatBtn(String text, String contentDesc, int color, View.OnClickListener l) {
            Button b = new Button(this);
            b.setText(text);
            b.setContentDescription(contentDesc);
            b.setTextColor(color);
            b.setTextSize(12);
            b.setAllCaps(false);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setBackgroundColor(0x00000000);
            b.setGravity(Gravity.CENTER);
            b.setMinWidth(dpS(96));
            b.setMinimumWidth(dpS(96));
            b.setMinHeight(dpS(44));
            b.setMinimumHeight(dpS(44));
            b.setPadding(dpS(12), dpS(4), dpS(12), dpS(4));
            b.setFocusable(true);
            b.setClickable(true);
            b.setOnClickListener(l);
            return b;
        }

        private void showFloatingButtonIfEnabled() {
            if (!prefs.getBoolean("floating_btn", false)) {
                MainActivity.logEvent(this, "FLOATING_BUTTON", true, "not shown: setting is Off");
                return;
            }
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                MainActivity.logEvent(this, "FLOATING_BUTTON", false,
                        "not shown: 'Display over other apps' permission not granted");
                return;
            }

            mainHandler.post(() -> {
                try {
                    removeFloatingNow();
                    windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
                    if (windowManager == null) {
                        MainActivity.logEvent(this, "FLOATING_BUTTON", false, "WindowManager not available");
                        return;
                    }

                    final LinearLayout container = new LinearLayout(this);
                    container.setOrientation(LinearLayout.VERTICAL);
                    container.setGravity(Gravity.END);

                    floatingDotBg = new GradientDrawable();
                    floatingDotBg.setShape(GradientDrawable.OVAL);
                    floatingDotBg.setColor(isPaused ? 0xDDF9A825 : 0xDDD32F2F);
                    floatingDotBg.setStroke(dpS(2), 0xEEFFFFFF);

                    floatingToggleBtn = new Button(this);
                    floatingToggleBtn.setId(View.generateViewId());
                    floatingToggleBtn.setText(isPaused ? "II" : "REC");
                    floatingToggleBtn.setContentDescription("US Recorder Controls");
                    floatingToggleBtn.setTextColor(Color.WHITE);
                    floatingToggleBtn.setTextSize(11);
                    floatingToggleBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    floatingToggleBtn.setAllCaps(false);
                    floatingToggleBtn.setGravity(Gravity.CENTER);
                    floatingToggleBtn.setPadding(0, 0, 0, 0);
                    floatingToggleBtn.setMinWidth(0);
                    floatingToggleBtn.setMinimumWidth(0);
                    floatingToggleBtn.setMinHeight(0);
                    floatingToggleBtn.setMinimumHeight(0);
                    floatingToggleBtn.setClickable(true);
                    floatingToggleBtn.setFocusable(true);
                    floatingToggleBtn.setBackground(floatingDotBg);
                    floatingToggleBtn.setLayoutParams(new LinearLayout.LayoutParams(dpS(50), dpS(50)));

                    final LinearLayout controls = new LinearLayout(this);
                    controls.setOrientation(LinearLayout.VERTICAL);
                    controls.setGravity(Gravity.CENTER_HORIZONTAL);
                    controls.setVisibility(View.GONE);
                    GradientDrawable pillBg = new GradientDrawable();
                    pillBg.setCornerRadius(dpS(14));
                    pillBg.setColor(0xEE161B22);
                    pillBg.setStroke(dpS(1), 0x99FFFFFF);
                    controls.setBackground(pillBg);
                    controls.setPadding(dpS(4), dpS(4), dpS(4), dpS(4));
                    LinearLayout.LayoutParams ctrlLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    ctrlLp.setMargins(0, dpS(6), 0, 0);
                    controls.setLayoutParams(ctrlLp);

                    floatingPauseBtn = makeFloatBtn(
                            isPaused ? "Resume" : "Pause",
                            isPaused ? "Resume Recording" : "Pause Recording",
                            Color.WHITE,
                            v -> {
                                MainActivity.logEvent(ScreenRecordService.this, "FLOATING_BUTTON", true,
                                        isPaused ? "Resume clicked" : "Pause clicked");
                                autoPausedForCall = false;
                                if (isPaused) resumeRecording(false); else pauseRecording(false);
                            });
                    floatingPauseBtn.setId(View.generateViewId());

                    Button stopMini = makeFloatBtn("Stop", "Stop Recording", 0xFFFF5252, v -> {
                        MainActivity.logEvent(ScreenRecordService.this, "FLOATING_BUTTON", true, "Stop clicked");
                        openAppOnStop = true;
                        stopRecording();
                    });
                    stopMini.setId(View.generateViewId());

                    Button saveMini = makeFloatBtn("Save", "Save Recording", 0xFF3FB950, v -> {
                        MainActivity.logEvent(ScreenRecordService.this, "FLOATING_BUTTON", true, "Save clicked");
                        openAppOnStop = false;
                        pendingSave = true;
                        pendingSaveSource = "Floating Button";
                        stopRecording();
                    });
                    saveMini.setId(View.generateViewId());

                    Button closeMini = makeFloatBtn("Close", "Close Controls", 0xFF8B949E, v -> {
                        controls.setVisibility(View.GONE);
                        try { container.announceForAccessibility("Controls closed"); } catch (Exception ignored) {}
                        MainActivity.logEvent(ScreenRecordService.this, "FLOATING_BUTTON", true, "Close clicked");
                    });
                    closeMini.setId(View.generateViewId());

                    if (Build.VERSION.SDK_INT >= 22) {
                        floatingPauseBtn.setAccessibilityTraversalAfter(floatingToggleBtn.getId());
                        stopMini.setAccessibilityTraversalAfter(floatingPauseBtn.getId());
                        saveMini.setAccessibilityTraversalAfter(stopMini.getId());
                        closeMini.setAccessibilityTraversalAfter(saveMini.getId());
                    }

                    controls.addView(floatingPauseBtn);
                    controls.addView(stopMini);
                    controls.addView(saveMini);
                    controls.addView(closeMini);

                    container.addView(floatingToggleBtn);
                    container.addView(controls);

                    int type = Build.VERSION.SDK_INT >= 26
                            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                            : WindowManager.LayoutParams.TYPE_PHONE;

                    final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                            WindowManager.LayoutParams.WRAP_CONTENT,
                            WindowManager.LayoutParams.WRAP_CONTENT,
                            type,
                            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                            PixelFormat.TRANSLUCENT
                    );
                    final String posPref = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                            .getString("float_pos", POS_TOP_RIGHT);
                    final boolean atBottom = POS_BOTTOM_CENTER.equals(posPref) || POS_BOTTOM_RIGHT.equals(posPref);
                    final String posName;
                    if (POS_BOTTOM_CENTER.equals(posPref)) {
                        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                        params.x = 0;
                        params.y = getNavBarHeight() + dpS(24);
                        posName = "Bottom-Center";
                    } else if (POS_BOTTOM_RIGHT.equals(posPref)) {
                        params.gravity = Gravity.BOTTOM | Gravity.END;
                        params.x = dpS(10);
                        params.y = getNavBarHeight() + dpS(88);
                        posName = "Bottom-Right";
                    } else {
                        params.gravity = Gravity.TOP | Gravity.END;
                        params.x = dpS(8);
                        params.y = getStatusBarHeight() + dpS(8);
                        posName = "Top-Right";
                    }
                    final int sideSign = (params.gravity & Gravity.END) == Gravity.END ? -1 : 1;
                    if (POS_BOTTOM_CENTER.equals(posPref)) container.setGravity(Gravity.CENTER_HORIZONTAL);

                    floatingToggleBtn.setOnClickListener(v -> {
                        boolean opening = controls.getVisibility() != View.VISIBLE;
                        controls.setVisibility(opening ? View.VISIBLE : View.GONE);
                        try { windowManager.updateViewLayout(container, params); } catch (Exception ignored) {}
                        String announcement = opening
                                ? "Controls opened. " + MainActivity.fmtClock(getElapsedSeconds()) + ". Swipe right for Pause, Stop, Save, and Close."
                                : "Controls closed.";
                        try { container.announceForAccessibility(announcement); } catch (Exception ignored) {}
                        MainActivity.logEvent(ScreenRecordService.this, "FLOATING_BUTTON", true,
                                opening ? "controls opened (right-swipe ready)" : "controls closed");
                    });

                    floatingToggleBtn.setOnTouchListener(new View.OnTouchListener() {
                        private int initX, initY;
                        private float touchX, touchY;
                        private boolean moved;

                        @Override
                        public boolean onTouch(View v, MotionEvent event) {
                            switch (event.getAction()) {
                                case MotionEvent.ACTION_DOWN:
                                    initX = params.x;
                                    initY = params.y;
                                    touchX = event.getRawX();
                                    touchY = event.getRawY();
                                    moved = false;
                                    return true;
                                case MotionEvent.ACTION_MOVE:
                                    int dx = (int) (event.getRawX() - touchX);
                                    int dy = (int) (event.getRawY() - touchY);
                                    if (Math.abs(dx) > 10 || Math.abs(dy) > 10) moved = true;
                                    if (moved) {
                                        params.x = Math.max(0, initX + (atBottom && sideSign == 1 ? dx : -dx));
                                        params.y = Math.max(0, initY + (atBottom ? -dy : dy));
                                        try { windowManager.updateViewLayout(container, params); } catch (Exception ignored) {}
                                    }
                                    return true;
                                case MotionEvent.ACTION_UP:
                                    if (!moved) {
                                        v.performClick();
                                    }
                                    return true;
                            }
                            return false;
                        }
                    });

                    floatingRoot = container;
                    windowManager.addView(floatingRoot, params);
                    MainActivity.logEvent(this, "FLOATING_BUTTON", true, "shown at " + posName + " (right-swipe accessible)");
                } catch (Exception e) {
                    MainActivity.saveErrorLog(this, "showFloatingButton failed", e);
                    MainActivity.logEvent(this, "FLOATING_BUTTON", false, e.getClass().getSimpleName() + ": " + e.getMessage());
                }
            });
        }

        private void updateFloatingButtonUI() {
            mainHandler.post(() -> {
                if (floatingPauseBtn != null) {
                    floatingPauseBtn.setText(isPaused ? "Resume" : "Pause");
                    floatingPauseBtn.setContentDescription(isPaused ? "Resume Recording" : "Pause Recording");
                }
                if (floatingToggleBtn != null && floatingDotBg != null) {
                    floatingToggleBtn.setText(isPaused ? "II" : "REC");
                    floatingToggleBtn.setContentDescription(isPaused ? "US Recorder Controls, Paused" : "US Recorder Controls");
                    floatingDotBg.setColor(isPaused ? 0xDDF9A825 : 0xDDD32F2F);
                }
            });
        }

        private void removeFloatingNow() {
            try {
                if (windowManager != null && floatingRoot != null) {
                    windowManager.removeView(floatingRoot);
                }
            } catch (Exception ignored) {}
            floatingRoot = null;
            floatingPauseBtn = null;
            floatingToggleBtn = null;
            floatingDotBg = null;
        }

        private void removeFloatingButton() {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                removeFloatingNow();
            } else {
                mainHandler.post(this::removeFloatingNow);
            }
        }

        private void releaseAll() {
            try {
                if (internalEngine != null) {
                    internalEngine.stopAndRelease();
                    internalEngine = null;
                }
            } catch (Exception ignored) {}
            try {
                if (mediaRecorder != null) {
                    try { mediaRecorder.reset(); } catch (Exception ignored) {}
                    try { mediaRecorder.release(); } catch (Exception ignored) {}
                    mediaRecorder = null;
                }
            } catch (Exception ignored) {}
            try {
                if (virtualDisplay != null) {
                    virtualDisplay.release();
                    virtualDisplay = null;
                }
            } catch (Exception ignored) {}
            try {
                if (mediaProjection != null) {
                    mediaProjection.stop();
                    mediaProjection = null;
                }
            } catch (Exception ignored) {}
        }

        private void bringAppToForeground() {
            try {
                Intent open = new Intent(this, MainActivity.class);
                open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(open);
                MainActivity.logEvent(this, "AUTO_OPEN_APP", true, "opened app after Stop");
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "bringAppToForeground failed", e);
                MainActivity.logEvent(this, "AUTO_OPEN_APP", false, e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        private void stopRecording() {
            if (!isRecording) return;
            lastDurationSec = Math.max(1, getElapsedSeconds());
            isRecording = false;
            isPaused = false;
            autoPausedForCall = false;
            cancelTimers();
            restoreDndIfNeeded();
            removeFloatingButton();

            boolean stopOk = true;
            String stopErr = "";
            boolean usedInternal = (internalEngine != null);
            try {
                if (internalEngine != null) {
                    internalEngine.stopAndRelease();
                    internalEngine = null;
                } else if (mediaRecorder != null) {
                    mediaRecorder.stop();
                }
            } catch (Exception e) {
                stopOk = false;
                stopErr = e.getClass().getSimpleName() + ": " + e.getMessage();
                MainActivity.saveErrorLog(this, "Recorder stop failed", e);
            }

            releaseAll();

            long fileSize = 0;
            if (currentTempPath != null) {
                File f = new File(currentTempPath);
                if (f.exists()) {
                    fileSize = f.length();
                    if (!stopOk && fileSize < 1024) {
                        f.delete();
                        currentTempPath = null;
                    }
                }
            }

            final boolean doSave = pendingSave && stopOk && currentTempPath != null && fileSize > 1024;
            final boolean shouldOpenApp = openAppOnStop && !doSave;
            final String saveTrigger = pendingSaveSource;
            pendingSave = false;
            openAppOnStop = false;
            pendingSaveSource = "Auto";

            MainActivity.logEvent(this, "STOP", stopOk,
                    stopOk
                            ? String.format(Locale.US, "duration %s | %.2f MB | %s",
                            MainActivity.fmtClock(lastDurationSec), fileSize / 1048576.0,
                            usedInternal ? "InternalEngine" : "MediaRecorder")
                            : "stop failed: " + stopErr);

            doVibrate(60);

            sendStateBroadcastFull(false, false, stopOk ? null
                    : "Recording was too short or could not be saved. Please record for at least 2 to 3 seconds.", stopWarning);
            stopWarning = null;

            long tail = 300;
            if (prefs.getBoolean("tone", true)) {
                MainActivity.playChime(this, false);
                tail = 1350;
            }

            if (doSave) {
                notifOverride = "Saving recording...";
                updateNotification();
                startAutoSave(saveTrigger);
            } else {
                if (shouldOpenApp) {
                    mainHandler.postDelayed(this::bringAppToForeground, 150);
                }
                stopForegroundCompat();
            }

            stopRunnable = new Runnable() {
                @Override
                public void run() {
                    if (isRecording || starting) {
                        stopRunnable = null;
                        return;
                    }
                    if (saveInProgress) {
                        mainHandler.postDelayed(this, 500);
                        return;
                    }
                    stopRunnable = null;
                    stopSelf();
                }
            };
            mainHandler.postDelayed(stopRunnable, tail);
        }

        /** Built-in Always-On Thermal & Low-Battery Protection. */
        private void registerBatteryProtection() {
            try {
                batteryReceiver = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context context, Intent intent) {
                        if (!isRecording) return;
                        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100);
                        int temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300);
                        if (level <= 5 || temp >= 480) {
                            MainActivity.logEvent(ScreenRecordService.this, "THERMAL_GUARD", true,
                                    "built-in triggered at battery=" + level + "% temp=" + (temp / 10.0) + "C");
                            stopWarning = "Phone too hot or battery very low. Recording stopped and auto-saved.";
                            openAppOnStop = false;
                            pendingSave = true;
                            pendingSaveSource = "Thermal Guard";
                            stopRecording();
                        }
                    }
                };
                IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
                if (Build.VERSION.SDK_INT >= 33) {
                    registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
                } else {
                    registerReceiver(batteryReceiver, filter);
                }
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "registerBatteryProtection failed", e);
            }
        }

        private void sendStateBroadcast(boolean recording, boolean paused, String error) {
            sendStateBroadcastFull(recording, paused, error, null);
        }

        private void sendStateBroadcastFull(boolean recording, boolean paused, String error, String warning) {
            try {
                Intent i = new Intent(BROADCAST_STATE);
                i.setPackage(getPackageName());
                i.putExtra("recording", recording);
                i.putExtra("paused", paused);
                if (error != null) i.putExtra("error", error);
                if (warning != null) i.putExtra("warning", warning);
                sendBroadcast(i);
            } catch (Exception e) {
                MainActivity.saveErrorLog(this, "sendStateBroadcast failed", e);
            }
        }

        private void doVibrate(int ms) {
            if (!prefs.getBoolean("vibrate", true)) return;
            try {
                Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (v != null) {
                    if (Build.VERSION.SDK_INT >= 26) {
                        v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
                    } else {
                        v.vibrate(ms);
                    }
                    MainActivity.logEvent(this, "VIBRATION", true, ms + " ms");
                }
            } catch (Exception e) {
                MainActivity.logEvent(this, "VIBRATION", false, e.getMessage());
            }
        }

        private void createNotificationChannel() {
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL_ID, APP_NAME, NotificationManager.IMPORTANCE_LOW);
                NotificationManager nm = getSystemService(NotificationManager.class);
                if (nm != null) nm.createNotificationChannel(ch);
            }
        }

        @Override
        public void onDestroy() {
            cancelTimers();
            restoreDndIfNeeded();
            if (chimeRunnable != null) {
                mainHandler.removeCallbacks(chimeRunnable);
                chimeRunnable = null;
            }
            if (countdownTicker != null) {
                mainHandler.removeCallbacks(countdownTicker);
                countdownTicker = null;
            }
            if (screenOffReceiver != null) {
                try { unregisterReceiver(screenOffReceiver); } catch (Exception ignored) {}
            }
            if (startRunnable != null) {
                mainHandler.removeCallbacks(startRunnable);
                startRunnable = null;
            }
            starting = false;
            autoPausedForCall = false;
            if (isRecording) {
                isRecording = false;
                isPaused = false;
                try {
                    if (internalEngine != null) internalEngine.stopAndRelease();
                    else if (mediaRecorder != null) mediaRecorder.stop();
                } catch (Exception ignored) {}
            }
            removeFloatingButton();
            releaseAll();
            if (batteryReceiver != null) {
                try { unregisterReceiver(batteryReceiver); } catch (Exception ignored) {}
            }
            super.onDestroy();
        }

        @Override
        public IBinder onBind(Intent intent) {
            return null;
        }

        // =====================================================================
        // ZERO-BREAK STEREO INTERNAL AUDIO + PHONE-TUNED WIDEBAND HD MIC ENGINE
        // Android 10+ (API 29+) | Urgent Audio Priority | 4x Buffers | Zero-Drop Feed
        // =====================================================================
        private static class InternalAudioEngine {
            private final Context ctx;
            private final MediaProjection projection;
            private final String outPath;
            private final int width, height, fps, vBitrate, aBitrate;
            private final boolean useHevc, includeMic;
            private final float gameGain, micGain;
            private int micMode = 1; // 0 Off, 1 Normal, 2 Strong (Mic Clean-up)
            private MicCleaner micCleaner;
            private int nrMode = 1; // 0 Off, 1 Low, 2 High (Noise Reduction)
            private boolean boostOn = false; // Voice Boost
            private VoiceBoost voiceBoost;
            private String micTypePref = "Auto";
            private NoiseReducer noiseReducer;
            private AcousticEchoCanceler micAec;
            private NoiseSuppressor micNs;
            private float[] cleanMic = new float[2048];
            private float[] cleanRef = new float[2048];

            int sampleRate = 48000;
            int internalChannels = 2;

            private MediaCodec videoEncoder;
            private MediaCodec audioEncoder;
            private Surface inputSurface;
            private MediaMuxer muxer;
            private AudioRecord internalRecord;
            private volatile AudioRecord micRecord;
            private volatile int micChosenSrc = -1;
            private int micBufSize = 16384;
            private int micSwitches = 0;
            private final Object micSwapLock = new Object();

            private final Object muxerLock = new Object();
            private volatile boolean muxerStarted = false;
            private int videoTrackIndex = -1;
            private int audioTrackIndex = -1;

            private volatile boolean running = false;
            private volatile boolean paused = false;
            private volatile long pauseStartedUs = 0;
            private volatile long totalPausedUs = 0;
            private volatile long audioStartUs = 0;     // when the audio capture started (nanoTime clock)
            private volatile long videoBaseUs = -1;     // raw time of the first video frame that was written
            private volatile long stopRequestedAtMs = 0;

            private Thread videoThread;
            private Thread audioFeedThread;
            private Thread audioDrainThread;
            private Thread micThread;

            // 64K-sample circular buffer for smooth zero-deadlock Stereo Game + Wideband HD Mic mixing
            private final short[] micRing = new short[65536];
            private int micReadPos = 0;
            private int micWritePos = 0;
            private int micAvailable = 0;
            private final Object micLock = new Object();

            InternalAudioEngine(Context ctx, MediaProjection projection, String outPath,
                                int width, int height, int fps, int vBitrate,
                                boolean useHevc, int aBitrate, boolean includeMic,
                                float gameGain, float micGain) {
                this.ctx = ctx;
                this.projection = projection;
                this.outPath = outPath;
                this.width = width;
                this.height = height;
                this.fps = fps;
                this.vBitrate = vBitrate;
                this.useHevc = useHevc;
                this.aBitrate = aBitrate;
                this.includeMic = includeMic;
                this.gameGain = gameGain;
                this.micGain = micGain;
                try {
                    String m = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString("mic_cleanup", "Normal");
                    micMode = "Off".equals(m) ? 0 : ("Strong".equals(m) ? 2 : 1);
                    String nm = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString("noise_red", "Low");
                    nrMode = "Off".equals(nm) ? 0 : ("High".equals(nm) ? 2 : 1);
                    boostOn = "On".equals(ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString("voice_boost", "Off"));
                    micTypePref = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString("mic_type", MIC_TYPE_AUTO);
                } catch (Exception ignored) {}
            }

            Surface prepareAndStart() throws Exception {
                if (Build.VERSION.SDK_INT < 29) {
                    throw new IllegalStateException("Internal Audio requires Android 10+");
                }

                // 1. Configure Video Encoder (3s keyframe + VBR, HEVC with safe H.264 fallback)
                String vMime = useHevc ? MediaFormat.MIMETYPE_VIDEO_HEVC : MediaFormat.MIMETYPE_VIDEO_AVC;
                try {
                    videoEncoder = createVideoEncoder(vMime);
                } catch (Exception e) {
                    if (useHevc) {
                        videoEncoder = createVideoEncoder(MediaFormat.MIMETYPE_VIDEO_AVC);
                    } else {
                        throw e;
                    }
                }
                inputSurface = videoEncoder.createInputSurface();
                videoEncoder.start();

                // 2. Configure Stereo Internal AudioRecord with 4x buffer (falls back to Mono/44.1kHz if needed)
                AudioPlaybackCaptureConfiguration captureConfig = new AudioPlaybackCaptureConfiguration.Builder(projection)
                        .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                        .addMatchingUsage(AudioAttributes.USAGE_GAME)
                        .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                        .build();

                internalRecord = createInternalAudioRecord(captureConfig, 48000, AudioFormat.CHANNEL_IN_STEREO);
                if (internalRecord != null) {
                    sampleRate = 48000;
                    internalChannels = 2;
                } else {
                    internalRecord = createInternalAudioRecord(captureConfig, 44100, AudioFormat.CHANNEL_IN_STEREO);
                    if (internalRecord != null) {
                        sampleRate = 44100;
                        internalChannels = 2;
                    } else {
                        internalRecord = createInternalAudioRecord(captureConfig, 48000, AudioFormat.CHANNEL_IN_MONO);
                        if (internalRecord != null) {
                            sampleRate = 48000;
                            internalChannels = 1;
                        } else {
                            internalRecord = createInternalAudioRecord(captureConfig, 44100, AudioFormat.CHANNEL_IN_MONO);
                            sampleRate = 44100;
                            internalChannels = 1;
                        }
                    }
                }

                if (internalRecord == null || internalRecord.getState() != AudioRecord.STATE_INITIALIZED) {
                    throw new IllegalStateException("Internal AudioRecord failed to initialize");
                }

                // 3. Optional Phone-Tuned Wideband HD Mic AudioRecord (Voice + TTS Clear)
                if (includeMic) {
                    setupWidebandMicRecord();
                }

                // 4. Configure Crystal-Clear Stereo/Mono AAC Encoder (with safe bitrate fallback)
                audioEncoder = createAudioEncoder(sampleRate, internalChannels, aBitrate);

                // 5. Create Muxer
                muxer = new MediaMuxer(outPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);

                // 6. Start Capturing & Urgent-Priority Worker Threads
                running = true;
                paused = false;
                totalPausedUs = 0;

                audioStartUs = System.nanoTime() / 1000L;
                internalRecord.startRecording();
                if (micRecord != null) {
                    micRecord.startRecording();
                    micThread = new Thread(this::runMicCaptureLoop, "US_MicMix");
                    micThread.start();
                }

                videoThread = new Thread(this::runVideoDrainLoop, "US_VidDrain");
                audioFeedThread = new Thread(this::runAudioFeedLoop, "US_AudFeed");
                audioDrainThread = new Thread(this::runAudioDrainLoop, "US_AudDrain");

                videoThread.start();
                audioFeedThread.start();
                audioDrainThread.start();

                return inputSurface;
            }

            private MediaCodec createAudioEncoder(int sr, int ch, int targetBitrate) throws Exception {
                int[] bitrates = (targetBitrate > 192000)
                        ? new int[]{targetBitrate, 192000, 128000}
                        : (targetBitrate > 128000 ? new int[]{targetBitrate, 128000} : new int[]{128000});
                Exception last = null;
                for (int br : bitrates) {
                    MediaCodec mc = null;
                    try {
                        MediaFormat aFmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sr, ch);
                        aFmt.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
                        aFmt.setInteger(MediaFormat.KEY_BIT_RATE, br);
                        aFmt.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 32768);
                        mc = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
                        mc.configure(aFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                        mc.start();
                        return mc;
                    } catch (Exception e) {
                        last = e;
                        if (mc != null) {
                            try { mc.release(); } catch (Exception ignored) {}
                        }
                    }
                }
                throw last != null ? last : new IllegalStateException("Audio encoder configure failed");
            }

            private AudioRecord createInternalAudioRecord(AudioPlaybackCaptureConfiguration cfg, int sr, int chMask) {
                try {
                    int minBuf = AudioRecord.getMinBufferSize(sr, chMask, AudioFormat.ENCODING_PCM_16BIT);
                    if (minBuf <= 0) return null;
                    int bufSize = Math.max(minBuf * 4, 32768);
                    AudioFormat fmt = new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sr)
                            .setChannelMask(chMask)
                            .build();
                    AudioRecord ar = new AudioRecord.Builder()
                            .setAudioFormat(fmt)
                            .setBufferSizeInBytes(bufSize)
                            .setAudioPlaybackCaptureConfig(cfg)
                            .build();
                    if (ar.getState() == AudioRecord.STATE_INITIALIZED) {
                        return ar;
                    }
                    ar.release();
                } catch (Exception ignored) {}
                return null;
            }

            /** Order in which mic sources are tried. The chosen type goes first, the rest are automatic fallbacks. */
            private int[] micSourceOrder() {
                int[] auto = {MediaRecorder.AudioSource.MIC, MediaRecorder.AudioSource.VOICE_RECOGNITION,
                              MediaRecorder.AudioSource.CAMCORDER};
                int first = -1;
                if (MIC_TYPE_STD.equals(micTypePref)) first = MediaRecorder.AudioSource.MIC;
                else if (MIC_TYPE_VR.equals(micTypePref)) first = MediaRecorder.AudioSource.VOICE_RECOGNITION;
                else if (MIC_TYPE_CAM.equals(micTypePref)) first = MediaRecorder.AudioSource.CAMCORDER;
                else if (MIC_TYPE_RAW.equals(micTypePref) && Build.VERSION.SDK_INT >= 24) {
                    try {
                        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                        String sup = am != null ? am.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED) : null;
                        if ("true".equals(sup)) first = MediaRecorder.AudioSource.UNPROCESSED;
                    } catch (Throwable ignored) {}
                }
                int[] out = new int[first == -1 ? auto.length : auto.length + 1];
                int k = 0;
                if (first != -1) out[k++] = first;
                for (int v : auto) if (v != first) out[k++] = v;
                if (k < out.length) out = java.util.Arrays.copyOf(out, k);
                return out;
            }

            private static String micSrcName(int src) {
                switch (src) {
                    case MediaRecorder.AudioSource.MIC: return "MIC(Standard)";
                    case MediaRecorder.AudioSource.VOICE_RECOGNITION: return "VOICE_RECOGNITION";
                    case MediaRecorder.AudioSource.CAMCORDER: return "CAMCORDER";
                    case 9: return "UNPROCESSED";
                    default: return "src" + src;
                }
            }

            /** Starts the mic briefly and checks that it really delivers sound (some phones give silence on a source). */
            private boolean micDeliversSound(AudioRecord mr) {
                try {
                    mr.startRecording();
                    if (mr.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) return false;
                    short[] t = new short[960];
                    long end = System.currentTimeMillis() + 600;
                    int peak = 0, got = 0;
                    while (System.currentTimeMillis() < end && got < 9600) {
                        int n = mr.read(t, 0, t.length, AudioRecord.READ_NON_BLOCKING);
                        if (n > 0) {
                            got += n;
                            for (int i = 0; i < n; i++) {
                                int v = Math.abs((int) t[i]);
                                if (v > peak) peak = v;
                            }
                        } else {
                            try { Thread.sleep(15); } catch (InterruptedException ignored) {}
                        }
                    }
                    return got > 0 && peak > 0;
                } catch (Throwable th) {
                    return false;
                } finally {
                    try { mr.stop(); } catch (Throwable ignored) {}
                }
            }

            private void setupWidebandMicRecord() {
                int minBuf = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
                if (minBuf <= 0) minBuf = 8192;
                int bufSize = Math.max(minBuf * 4, 16384);
                // No VOICE_COMMUNICATION: its built-in echo canceller treats the screen reader (TTS)
                // voice from the speaker as echo and removes it.
                int[] sources = micSourceOrder();
                int chosenSrc = -1;
                AudioRecord firstOk = null;
                int firstOkSrc = -1;
                StringBuilder tried = new StringBuilder();
                for (int s : sources) {
                    AudioRecord mr = null;
                    try {
                        mr = new AudioRecord(s, sampleRate, AudioFormat.CHANNEL_IN_MONO,
                                AudioFormat.ENCODING_PCM_16BIT, bufSize);
                        if (mr.getState() != AudioRecord.STATE_INITIALIZED) {
                            tried.append(micSrcName(s)).append(":not available; ");
                            mr.release();
                            continue;
                        }
                        if (micDeliversSound(mr)) {
                            if (firstOk != null) { try { firstOk.release(); } catch (Throwable ignored) {} }
                            micRecord = mr;
                            chosenSrc = s;
                            tried.append(micSrcName(s)).append(":OK; ");
                            firstOk = null;
                            break;
                        }
                        tried.append(micSrcName(s)).append(":silent; ");
                        if (firstOk == null) {
                            firstOk = mr; firstOkSrc = s; // keep as last resort if every source is silent
                        } else {
                            mr.release();
                        }
                    } catch (Throwable ignored) {
                        tried.append(micSrcName(s)).append(":error; ");
                        try { if (mr != null) mr.release(); } catch (Throwable ignored2) {}
                    }
                }
                if (micRecord == null && firstOk != null) {
                    micRecord = firstOk;
                    chosenSrc = firstOkSrc;
                    tried.append("(all silent: check the phone's microphone privacy switch)");
                }
                micChosenSrc = chosenSrc;
                micBufSize = bufSize;
                if (micRecord != null) {
                    MainActivity.logEvent(ctx, "AUDIO_QUALITY", true,
                            "Wideband HD Mic src=" + chosenSrc + " @" + sampleRate + "Hz");
                    MainActivity.logEvent(ctx, "AUDIO_MIC_TYPE", true,
                            "chosen=" + micSrcName(chosenSrc) + " | setting=" + micTypePref + " | tried: " + tried);
                    if (micMode != 0) setupMicCleanup(chosenSrc);
                    if (nrMode != 0) {
                        try {
                            noiseReducer = new NoiseReducer(nrMode == 2);
                            MainActivity.logEvent(ctx, "AUDIO_NR", true, (nrMode == 2 ? "High" : "Low") + " | started");
                        } catch (Throwable t) {
                            noiseReducer = null;
                            MainActivity.logEvent(ctx, "AUDIO_NR", false, "init failed: " + t.getClass().getSimpleName() + " (plain mic used)");
                        }
                    }
                    if (boostOn) {
                        try {
                            voiceBoost = new VoiceBoost(sampleRate);
                            MainActivity.logEvent(ctx, "AUDIO_BOOST", true, "started");
                        } catch (Throwable t) {
                            voiceBoost = null;
                            MainActivity.logEvent(ctx, "AUDIO_BOOST", false, "init failed: " + t.getClass().getSimpleName() + " (plain mic used)");
                        }
                    }
                } else {
                    MainActivity.logEvent(ctx, "AUDIO_QUALITY", false, "Mic init failed in Internal+Mic | tried: " + tried);
                    MainActivity.logEvent(ctx, "AUDIO_MIC_TYPE", false, "no mic source worked | tried: " + tried);
                }
            }

            /** Mic Clean-up: phone's echo canceller + noise suppressor (if present) and our own cleaner. */
            private void setupMicCleanup(int chosenSrc) {
                // The phone's own echo canceller and noise suppressor are NOT used: they also remove the
                // screen reader (TTS) voice. Only our own cleaner runs, and it knows only the game sound.
                try {
                    micCleaner = new MicCleaner(sampleRate, micMode == 2);
                } catch (Throwable t) {
                    micCleaner = null;
                    MainActivity.saveErrorLog(ctx, "MicCleaner init failed", new Exception(t));
                }
                MainActivity.logEvent(ctx, "AUDIO_FILTER", micCleaner != null,
                        (micMode == 2 ? "Strong" : "Normal") + " | mic src=" + chosenSrc
                                + " | phone filters=off (keeps TTS voice)"
                                + " | own cleaner=" + (micCleaner != null ? "on" : "FAILED (plain mic used)"));
            }

            private MediaCodec createVideoEncoder(String mime) throws Exception {
                MediaFormat fmt = MediaFormat.createVideoFormat(mime, width, height);
                fmt.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
                fmt.setInteger(MediaFormat.KEY_BIT_RATE, vBitrate);
                fmt.setInteger(MediaFormat.KEY_FRAME_RATE, fps);
                fmt.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 3);
                if (Build.VERSION.SDK_INT >= 21) {
                    fmt.setInteger(MediaFormat.KEY_BITRATE_MODE, MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_VBR);
                }
                MediaCodec mc = MediaCodec.createEncoderByType(mime);
                try {
                    mc.configure(fmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                } catch (Exception e) {
                    mc.release();
                    MediaFormat fmt2 = MediaFormat.createVideoFormat(mime, width, height);
                    fmt2.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
                    fmt2.setInteger(MediaFormat.KEY_BIT_RATE, vBitrate);
                    fmt2.setInteger(MediaFormat.KEY_FRAME_RATE, fps);
                    fmt2.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 3);
                    mc = MediaCodec.createEncoderByType(mime);
                    mc.configure(fmt2, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                }
                return mc;
            }

            /** Smooth soft-limiter prevents harsh crackling/distortion on loud game sounds. */
            private static short softLimit(float x) {
                float absX = Math.abs(x);
                if (absX <= 28000f) {
                    return (short) x;
                }
                float excess = absX - 28000f;
                float compressed = 28000f + (4767f * (excess / (excess + 4767f)));
                if (compressed > 32767f) compressed = 32767f;
                return (short) (x >= 0 ? compressed : -compressed);
            }

            void pause() {
                if (!paused) {
                    paused = true;
                    pauseStartedUs = System.nanoTime() / 1000L;
                }
            }

            void resume() {
                if (paused) {
                    long delta = Math.max(0, (System.nanoTime() / 1000L) - pauseStartedUs);
                    totalPausedUs += delta;
                    paused = false;
                    try {
                        if (videoEncoder != null) {
                            Bundle b = new Bundle();
                            b.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0);
                            videoEncoder.setParameters(b);
                        }
                    } catch (Exception ignored) {}
                }
            }

            private void tryStartMuxerLocked() {
                if (!muxerStarted && videoTrackIndex >= 0 && audioTrackIndex >= 0) {
                    muxer.start();
                    muxerStarted = true;
                    try {
                        Bundle b = new Bundle();
                        b.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0);
                        videoEncoder.setParameters(b);
                    } catch (Exception ignored) {}
                }
            }

            private void runVideoDrainLoop() {
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                long basePtsUs = -1;
                long lastPtsUs = -1;
                boolean gotKeyFrame = false;
                int preKeyFrames = 0;

                while (true) {
                    try {
                        int idx = videoEncoder.dequeueOutputBuffer(info, 15000);
                        if (idx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                            if (!running && stopGraceOver()) break;
                        } else if (idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                            synchronized (muxerLock) {
                                if (videoTrackIndex < 0) {
                                    videoTrackIndex = muxer.addTrack(videoEncoder.getOutputFormat());
                                    tryStartMuxerLocked();
                                }
                            }
                        } else if (idx >= 0) {
                            boolean eos = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                            boolean config = (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0;
                            if (!config && info.size > 0 && !paused) {
                                ByteBuffer outBuf = videoEncoder.getOutputBuffer(idx);
                                if (outBuf != null && muxerStarted) {
                                    boolean isKey = (info.flags & MediaCodec.BUFFER_FLAG_KEY_FRAME) != 0;
                                    if (!gotKeyFrame) {
                                        if (isKey || preKeyFrames >= 15) {
                                            gotKeyFrame = true;
                                        } else {
                                            preKeyFrames++;
                                        }
                                    }
                                    if (gotKeyFrame) {
                                        long rawPts = info.presentationTimeUs;
                                        if (basePtsUs < 0) {
                                            basePtsUs = rawPts;
                                            videoBaseUs = rawPts;
                                        }
                                        long adjPts = rawPts - basePtsUs - totalPausedUs;
                                        if (adjPts <= lastPtsUs) adjPts = lastPtsUs + 1000;
                                        lastPtsUs = adjPts;
                                        info.presentationTimeUs = adjPts;
                                        outBuf.position(info.offset);
                                        outBuf.limit(info.offset + info.size);
                                        synchronized (muxerLock) {
                                            if (muxerStarted) {
                                                muxer.writeSampleData(videoTrackIndex, outBuf, info);
                                            }
                                        }
                                    }
                                }
                            }
                            videoEncoder.releaseOutputBuffer(idx, false);
                            if (eos) break;
                        }
                    } catch (Exception e) {
                        MainActivity.saveErrorLog(ctx, "InternalAudioEngine video loop error", e);
                        break;
                    }
                }
            }

            /** Urgent-priority wideband Mic capture loop. */
            private void runMicCaptureLoop() {
                try { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO); } catch (Exception ignored) {}
                short[] tmp = new short[1024];
                long zeroRun = 0;
                while (running) {
                    try {
                        AudioRecord cur = micRecord;
                        if (cur == null) { try { Thread.sleep(50); } catch (InterruptedException ignored) {} continue; }
                        int n = cur.read(tmp, 0, tmp.length);
                        if (n > 0) {
                            int peak = 0;
                            for (int i = 0; i < n; i++) {
                                int v = tmp[i] < 0 ? -tmp[i] : tmp[i];
                                if (v > peak) peak = v;
                            }
                            if (!paused) {
                                if (peak == 0) zeroRun += n; else zeroRun = 0;
                            }
                            synchronized (micLock) {
                                if (paused) {
                                    micReadPos = 0;
                                    micWritePos = 0;
                                    micAvailable = 0;
                                } else {
                                    for (int i = 0; i < n; i++) {
                                        micRing[micWritePos] = tmp[i];
                                        micWritePos = (micWritePos + 1) % micRing.length;
                                        if (micAvailable < micRing.length) {
                                            micAvailable++;
                                        } else {
                                            micReadPos = (micReadPos + 1) % micRing.length;
                                        }
                                    }
                                }
                            }
                            // Watchdog: the mic has been completely silent for 3 seconds -> try the next source
                            if (zeroRun > 3L * sampleRate && micSwitches < 3 && running) {
                                zeroRun = 0;
                                micSwitches++;
                                trySwitchMicSource();
                            }
                        } else if (n < 0) {
                            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                        }
                    } catch (Exception ignored) {
                        try { Thread.sleep(50); } catch (InterruptedException ignored2) {}
                    }
                }
            }

            /** Mic watchdog: moves to another microphone source when the current one went completely silent. */
            private void trySwitchMicSource() {
                try {
                    int[] order = micSourceOrder();
                    for (int src : order) {
                        if (!running) return;
                        if (src == micChosenSrc) continue;
                        AudioRecord mr = null;
                        try {
                            mr = new AudioRecord(src, sampleRate, AudioFormat.CHANNEL_IN_MONO,
                                    AudioFormat.ENCODING_PCM_16BIT, micBufSize);
                            if (mr.getState() != AudioRecord.STATE_INITIALIZED) { mr.release(); continue; }
                            if (!micDeliversSound(mr)) { mr.release(); continue; }
                            AudioRecord old;
                            synchronized (micSwapLock) {
                                if (!running) { mr.release(); return; }
                                mr.startRecording();
                                old = micRecord;
                                micRecord = mr;
                            }
                            if (old != null) {
                                try { old.stop(); } catch (Throwable ignored) {}
                                try { old.release(); } catch (Throwable ignored) {}
                            }
                            int was = micChosenSrc;
                            micChosenSrc = src;
                            MainActivity.logEvent(ctx, "AUDIO_MIC_TYPE", true,
                                    "WATCHDOG switched mic: " + micSrcName(was) + " went silent -> now " + micSrcName(src));
                            return;
                        } catch (Throwable t) {
                            try { if (mr != null) mr.release(); } catch (Throwable ignored) {}
                        }
                    }
                    MainActivity.logEvent(ctx, "AUDIO_MIC_TYPE", false,
                            "WATCHDOG: mic silent for 3 s and no other source delivered sound (check mic privacy switch / other app using mic)");
                } catch (Throwable t) {
                    MainActivity.logEvent(ctx, "AUDIO_MIC_TYPE", false, "WATCHDOG error: " + t.getClass().getSimpleName());
                }
            }

            /** Urgent-priority zero-drop stereo game audio capture & mix loop. */
            private void runAudioFeedLoop() {
                try { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO); } catch (Exception ignored) {}
                final int ch = internalChannels;
                final int chunkFrames = 1024;
                short[] intBuf = new short[chunkFrames * ch];
                byte[] pcmBytes = new byte[intBuf.length * 2];
                long totalFrames = 0;

                while (running) {
                    try {
                        int nShorts = internalRecord.read(intBuf, 0, intBuf.length);
                        if (nShorts <= 0) {
                            if (nShorts < 0) {
                                try { Thread.sleep(30); } catch (InterruptedException ignored) {}
                            }
                            continue;
                        }
                        if (paused) continue;

                        int frames = nShorts / ch;
                        if (frames <= 0) continue;

                        if (micRecord != null) {
                            if (cleanMic.length < frames) {
                                cleanMic = new float[frames];
                                cleanRef = new float[frames];
                            }
                            synchronized (micLock) {
                                for (int f = 0; f < frames; f++) {
                                    int micS = 0;
                                    if (micAvailable > 0) {
                                        micS = micRing[micReadPos];
                                        micReadPos = (micReadPos + 1) % micRing.length;
                                        micAvailable--;
                                    }
                                    cleanMic[f] = micS;
                                }
                            }
                            if (noiseReducer != null) {
                                try {
                                    noiseReducer.process(cleanMic, frames);
                                } catch (Throwable t) {
                                    MainActivity.logEvent(ctx, "AUDIO_NR", false,
                                            "stopped: " + t.getClass().getSimpleName() + " (plain mic used)");
                                    noiseReducer = null;
                                }
                            }
                            if (micCleaner != null) {
                                try {
                                    for (int f = 0; f < frames; f++) {
                                        cleanRef[f] = (ch == 2)
                                                ? (intBuf[f * 2] + intBuf[f * 2 + 1]) * 0.5f
                                                : intBuf[f];
                                    }
                                    micCleaner.process(cleanMic, cleanRef, frames);
                                } catch (Throwable t) {
                                    MainActivity.logEvent(ctx, "AUDIO_FILTER", false,
                                            "cleaner stopped: " + t.getClass().getSimpleName() + " (plain mic used)");
                                    micCleaner = null;
                                }
                            }
                            if (voiceBoost != null) {
                                try {
                                    voiceBoost.process(cleanMic, frames);
                                } catch (Throwable t) {
                                    MainActivity.logEvent(ctx, "AUDIO_BOOST", false,
                                            "stopped: " + t.getClass().getSimpleName() + " (plain mic used)");
                                    voiceBoost = null;
                                }
                            }
                            for (int f = 0; f < frames; f++) {
                                float micScaled = cleanMic[f] * micGain;
                                if (ch == 2) {
                                    int idx = f * 2;
                                    intBuf[idx] = softLimit(intBuf[idx] * gameGain + micScaled);
                                    intBuf[idx + 1] = softLimit(intBuf[idx + 1] * gameGain + micScaled);
                                } else {
                                    intBuf[f] = softLimit(intBuf[f] * gameGain + micScaled);
                                }
                            }
                        } else {
                            // Internal Audio Only (Mic Mute): crisp full level with soft limiter
                            for (int i = 0; i < frames * ch; i++) {
                                intBuf[i] = softLimit(intBuf[i] * 1.12f);
                            }
                        }

                        int validShorts = frames * ch;
                        int byteLen = validShorts * 2;
                        for (int i = 0; i < validShorts; i++) {
                            pcmBytes[i * 2] = (byte) (intBuf[i] & 0xFF);
                            pcmBytes[i * 2 + 1] = (byte) ((intBuf[i] >> 8) & 0xFF);
                        }

                        // Zero-drop encoder feed with clean retry if encoder buffer is momentarily busy
                        int offset = 0;
                        int retries = 0;
                        while (offset < byteLen && running && !paused) {
                            int inIdx = audioEncoder.dequeueInputBuffer(20000);
                            if (inIdx >= 0) {
                                retries = 0;
                                ByteBuffer inBuf = audioEncoder.getInputBuffer(inIdx);
                                if (inBuf != null) {
                                    inBuf.clear();
                                    int putLen = Math.min(byteLen - offset, inBuf.remaining());
                                    int frameBytes = 2 * ch;
                                    putLen = (putLen / frameBytes) * frameBytes;
                                    if (putLen <= 0) break;
                                    inBuf.put(pcmBytes, offset, putLen);
                                    long ptsUs = (totalFrames * 1_000_000L) / sampleRate;
                                    audioEncoder.queueInputBuffer(inIdx, 0, putLen, ptsUs, 0);
                                    totalFrames += (putLen / frameBytes);
                                    offset += putLen;
                                } else {
                                    break;
                                }
                            } else {
                                retries++;
                                if (retries > 10) break;
                                try { Thread.sleep(2); } catch (InterruptedException ignored) {}
                            }
                        }
                    } catch (Exception e) {
                        MainActivity.saveErrorLog(ctx, "InternalAudioEngine audio feed error", e);
                        break;
                    }
                }

                try {
                    int inIdx = audioEncoder.dequeueInputBuffer(50000);
                    if (inIdx >= 0) {
                        long ptsUs = (totalFrames * 1_000_000L) / sampleRate;
                        audioEncoder.queueInputBuffer(inIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                    }
                } catch (Exception ignored) {}
            }

            /** Urgent-priority AAC drain loop. */
            private void runAudioDrainLoop() {
                try { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO); } catch (Exception ignored) {}
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                long lastPtsUs = -1;

                while (true) {
                    try {
                        int idx = audioEncoder.dequeueOutputBuffer(info, 15000);
                        if (idx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                            if (!running && stopGraceOver()) break;
                        } else if (idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                            synchronized (muxerLock) {
                                if (audioTrackIndex < 0) {
                                    audioTrackIndex = muxer.addTrack(audioEncoder.getOutputFormat());
                                    tryStartMuxerLocked();
                                }
                            }
                        } else if (idx >= 0) {
                            boolean eos = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                            boolean config = (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0;
                            long vBase = videoBaseUs;
                            if (!config && info.size > 0 && muxerStarted && vBase >= 0) {
                                ByteBuffer outBuf = audioEncoder.getOutputBuffer(idx);
                                // audio started earlier than the first picture: cut that part so sound and video stay together
                                long shiftUs = vBase - audioStartUs;
                                if (shiftUs < 0 || shiftUs > 3_000_000L) shiftUs = 0;
                                long pts = info.presentationTimeUs - shiftUs;
                                if (outBuf != null && pts >= 0) {
                                    if (pts <= lastPtsUs) pts = lastPtsUs + 1000;
                                    lastPtsUs = pts;
                                    info.presentationTimeUs = pts;
                                    outBuf.position(info.offset);
                                    outBuf.limit(info.offset + info.size);
                                    synchronized (muxerLock) {
                                        if (muxerStarted) {
                                            muxer.writeSampleData(audioTrackIndex, outBuf, info);
                                        }
                                    }
                                }
                            }
                            audioEncoder.releaseOutputBuffer(idx, false);
                            if (eos) break;
                        }
                    } catch (Exception e) {
                        MainActivity.saveErrorLog(ctx, "InternalAudioEngine audio drain error", e);
                        break;
                    }
                }
            }

            private boolean stopGraceOver() {
                long at = stopRequestedAtMs;
                return at == 0 || System.currentTimeMillis() - at > 1200L;
            }

            void stopAndRelease() {
                stopRequestedAtMs = System.currentTimeMillis();
                running = false;
                try {
                    if (videoEncoder != null) videoEncoder.signalEndOfInputStream();
                } catch (Exception ignored) {}

                try { if (micThread != null) micThread.join(1000); } catch (Exception ignored) {}
                try { if (audioFeedThread != null) audioFeedThread.join(1500); } catch (Exception ignored) {}
                try { if (videoThread != null) videoThread.join(2000); } catch (Exception ignored) {}
                try { if (audioDrainThread != null) audioDrainThread.join(1500); } catch (Exception ignored) {}

                try {
                    if (internalRecord != null) {
                        try { internalRecord.stop(); } catch (Exception ignored) {}
                        internalRecord.release();
                        internalRecord = null;
                    }
                } catch (Exception ignored) {}

                try {
                    if (micCleaner != null) {
                        MainActivity.logEvent(ctx, "AUDIO_FILTER", true, "finished: " + micCleaner.summary());
                    }
                } catch (Throwable ignored) {}
                try {
                    if (noiseReducer != null) {
                        MainActivity.logEvent(ctx, "AUDIO_NR", true, "finished: " + noiseReducer.summary());
                    }
                } catch (Throwable ignored) {}
                try {
                    if (voiceBoost != null) {
                        MainActivity.logEvent(ctx, "AUDIO_BOOST", true, "finished: " + voiceBoost.summary());
                    }
                } catch (Throwable ignored) {}
                try { if (micAec != null) { micAec.release(); micAec = null; } } catch (Throwable ignored) {}
                try { if (micNs != null) { micNs.release(); micNs = null; } } catch (Throwable ignored) {}
                try {
                    synchronized (micSwapLock) {
                        AudioRecord mrel = micRecord;
                        micRecord = null;
                        if (mrel != null) {
                            try { mrel.stop(); } catch (Exception ignored) {}
                            mrel.release();
                        }
                    }
                } catch (Exception ignored) {}

                try {
                    if (videoEncoder != null) {
                        try { videoEncoder.stop(); } catch (Exception ignored) {}
                        videoEncoder.release();
                        videoEncoder = null;
                    }
                } catch (Exception ignored) {}

                try {
                    if (audioEncoder != null) {
                        try { audioEncoder.stop(); } catch (Exception ignored) {}
                        audioEncoder.release();
                        audioEncoder = null;
                    }
                } catch (Exception ignored) {}

                try {
                    if (inputSurface != null) {
                        inputSurface.release();
                        inputSurface = null;
                    }
                } catch (Exception ignored) {}

                synchronized (muxerLock) {
                    try {
                        if (muxer != null) {
                            if (muxerStarted) {
                                muxerStarted = false;
                                try { muxer.stop(); } catch (Exception ignored) {}
                            }
                            muxer.release();
                            muxer = null;
                        }
                    } catch (Exception ignored) {}
                }
            }
        }
    }
}
