package dev.jason.gboardpatches.extension.diagnostics;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Process;
import android.provider.MediaStore;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardWhatsNewSheet;

/**
 * Lightweight, Direct-Boot-safe diagnostic logger and crash capture manager.
 * Logging is OFF by default and only records patch events when explicitly enabled by the user.
 */
public final class GboardLogManager {
    public static final String PREF_KEY_LOG_ENABLED = "pref_diagnostics_log_enabled";
    private static final String LOG_TAG = "GboardSamsung";
    private static final String DOWNLOAD_SUBDIR = "GboardSamsung-logs";
    private static final String LAST_CRASH_FILE = "gboard_last_crash.txt";
    private static final int MAX_EVENTS = 600;
    private static final int MAX_LOGCAT_LINES = 1500;
    private static final int MAX_SHARE_CHARS = 100_000;

    private static final Object LOCK = new Object();
    private static final ArrayDeque<String> EVENTS = new ArrayDeque<String>(MAX_EVENTS);
    private static volatile boolean cachedEnabled = false;
    private static volatile boolean enabledLoaded = false;
    private static volatile boolean crashHandlerInstalled = false;

    private GboardLogManager() {
    }

    public static boolean isEnabled() {
        return cachedEnabled;
    }

    public static boolean isEnabled(Context context) {
        if (enabledLoaded) {
            return cachedEnabled;
        }
        if (context == null) {
            return cachedEnabled;
        }
        if (!GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        boolean value = GboardPatchesSettings.readRuntimeSetting(
                context,
                prefs -> prefs.getBoolean(PREF_KEY_LOG_ENABLED, false),
                false);
        cachedEnabled = value;
        enabledLoaded = true;
        return value;
    }

    public static boolean setEnabled(Context context, boolean enabled) {
        cachedEnabled = enabled;
        enabledLoaded = true;
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            boolean ok = prefs.edit().putBoolean(PREF_KEY_LOG_ENABLED, enabled).commit();
            if (enabled) {
                log("Diag", "Verbose diagnostics logging enabled");
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Installs a chained uncaught exception handler once per process. */
    public static void installCrashHandler(Context context) {
        if (crashHandlerInstalled || context == null) {
            return;
        }
        synchronized (LOCK) {
            if (crashHandlerInstalled) {
                return;
            }
            Context app = context.getApplicationContext();
            Context safeContext = app != null ? app : context;
            Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                try {
                    recordCrash(safeContext, thread, throwable);
                } catch (Throwable ignored) {
                    // Never mask the original crash.
                }
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            });
            crashHandlerInstalled = true;
        }
    }

    public static void log(String tag, String message) {
        if (!cachedEnabled) {
            return;
        }
        String line = formatLine("I", tag, message);
        addEvent(line);
        try {
            Log.i(LOG_TAG, "[" + safeTag(tag) + "] " + message);
        } catch (Throwable ignored) {
        }
    }

    public static void logWarn(String tag, String message) {
        if (!cachedEnabled) {
            return;
        }
        String line = formatLine("W", tag, message);
        addEvent(line);
        try {
            Log.w(LOG_TAG, "[" + safeTag(tag) + "] " + message);
        } catch (Throwable ignored) {
        }
    }

    public static void logError(String tag, String message, Throwable throwable) {
        if (!cachedEnabled && throwable == null) {
            return;
        }
        String details = message == null ? "" : message;
        if (throwable != null) {
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            details = details.isEmpty() ? sw.toString() : details + "\n" + sw;
        }
        if (cachedEnabled) {
            addEvent(formatLine("E", tag, details));
        }
        try {
            Log.e(LOG_TAG, "[" + safeTag(tag) + "] " + details);
        } catch (Throwable ignored) {
        }
    }

    public static String readLastCrash(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return "";
        }
        File file = lastCrashFile(context);
        if (file == null || !file.isFile()) {
            return "";
        }
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[(int) Math.min(file.length(), 128 * 1024)];
            int read = in.read(buf);
            return read <= 0 ? "" : new String(buf, 0, read, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void clearLogs(Context context) {
        synchronized (LOCK) {
            EVENTS.clear();
        }
        if (context != null && GboardPatchesSettings.isUserUnlocked(context)) {
            try {
                File file = lastCrashFile(context);
                if (file != null && file.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            java.lang.Process process = Runtime.getRuntime().exec(new String[]{"logcat", "-c"});
            process.waitFor();
        } catch (Throwable ignored) {
        }
    }

    public static String buildFullLogReport(Context context) {
        StringBuilder sb = new StringBuilder(16 * 1024);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
        sb.append("=== GboardSamsung Diagnostic Log ===\n");
        sb.append("Time: ").append(sdf.format(new Date())).append('\n');
        sb.append("Patches version: ").append(GboardWhatsNewSheet.getCurrentPatchesVersion()).append('\n');
        sb.append("Gboard base: ").append(GboardWhatsNewSheet.getGboardBaseVersion()).append('\n');
        if (context != null) {
            sb.append("Package: ").append(context.getPackageName()).append('\n');
            sb.append("Verbose logging enabled: ").append(isEnabled(context)).append('\n');
        }
        sb.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ')
                .append(Build.MODEL).append(" (").append(Build.DEVICE).append(")\n");
        sb.append("PID: ").append(Process.myPid()).append("\n\n");

        sb.append("--- Patch Events (").append(eventCount()).append(") ---\n");
        synchronized (LOCK) {
            if (EVENTS.isEmpty()) {
                sb.append("(none recorded yet; enable verbose logging to capture events)\n");
            } else {
                for (String line : EVENTS) {
                    sb.append(line).append('\n');
                }
            }
        }

        sb.append("\n--- Last Crash Report ---\n");
        String crash = readLastCrash(context);
        if (crash.isEmpty()) {
            sb.append("(none)\n");
        } else {
            sb.append(crash).append('\n');
        }

        sb.append("\n--- Process Logcat (tail ").append(MAX_LOGCAT_LINES).append(") ---\n");
        sb.append(captureLogcat());
        return sb.toString();
    }

    /**
     * Saves the full diagnostic report to Download/GboardSamsung-logs/ using MediaStore on
     * Android 10+ (no storage permission required) and direct file I/O on Android 9 and below.
     *
     * @return display path on success, or null on failure
     */
    public static String saveLogToDownloads(Context context) {
        if (context == null) {
            return null;
        }
        String content = buildFullLogReport(context);
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        String fileName = "gboardsamsung-log-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                + ".txt";
        String relativeDir = Environment.DIRECTORY_DOWNLOADS + "/" + DOWNLOAD_SUBDIR;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);

                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    return null;
                }
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) {
                        return null;
                    }
                    out.write(bytes);
                    out.flush();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(uri, done, null, null);
                return "Download/" + DOWNLOAD_SUBDIR + "/" + fileName;
            } catch (Throwable error) {
                logError("Diag", "MediaStore save failed", error);
                return null;
            }
        }

        try {
            File dir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    DOWNLOAD_SUBDIR);
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }
            File outFile = new File(dir, fileName);
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                out.write(bytes);
                out.flush();
            }
            return "Download/" + DOWNLOAD_SUBDIR + "/" + fileName;
        } catch (Throwable error) {
            logError("Diag", "Legacy save failed", error);
            return null;
        }
    }

    public static void shareText(Context context, String chooserTitle, String text) {
        if (context == null || text == null) {
            return;
        }
        String payload = text;
        if (payload.length() > MAX_SHARE_CHARS) {
            payload = "[...truncated to last " + MAX_SHARE_CHARS + " chars...]\n"
                    + payload.substring(payload.length() - MAX_SHARE_CHARS);
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "GboardSamsung Log "
                + GboardWhatsNewSheet.getCurrentPatchesVersion());
        send.putExtra(Intent.EXTRA_TEXT, payload);
        Intent chooser = Intent.createChooser(send, chooserTitle);
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(chooser);
    }

    private static void recordCrash(Context context, Thread thread, Throwable throwable) {
        if (!GboardPatchesSettings.isUserUnlocked(context)) {
            return;
        }
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
        pw.println("Time: " + sdf.format(new Date()));
        pw.println("Patches version: " + GboardWhatsNewSheet.getCurrentPatchesVersion());
        pw.println("Gboard base: " + GboardWhatsNewSheet.getGboardBaseVersion());
        pw.println("Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        pw.println("Device: " + Build.MANUFACTURER + " " + Build.MODEL);
        pw.println("Thread: " + (thread == null ? "unknown" : thread.getName()));
        pw.println();
        if (throwable != null) {
            throwable.printStackTrace(pw);
        }
        pw.flush();
        File file = lastCrashFile(context);
        if (file == null) {
            return;
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(sw.toString().getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (Throwable ignored) {
            // Never mask the original crash.
        }
    }

    private static File lastCrashFile(Context context) {
        try {
            File dir = context.getFilesDir();
            return dir == null ? null : new File(dir, LAST_CRASH_FILE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String captureLogcat() {
        StringBuilder sb = new StringBuilder();
        java.lang.Process process = null;
        try {
            String[] cmd = new String[]{
                    "logcat", "-d", "-v", "time",
                    "--pid=" + Process.myPid(),
                    "-t", String.valueOf(MAX_LOGCAT_LINES)
            };
            process = Runtime.getRuntime().exec(cmd);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            process.waitFor();
        } catch (Throwable error) {
            sb.append("(failed to read logcat: ").append(error.getMessage()).append(")\n");
        } finally {
            if (process != null) {
                try {
                    process.destroy();
                } catch (Throwable ignored) {
                }
            }
        }
        return sb.toString();
    }

    private static void addEvent(String line) {
        synchronized (LOCK) {
            if (EVENTS.size() >= MAX_EVENTS) {
                EVENTS.removeFirst();
            }
            EVENTS.addLast(line);
        }
    }

    private static int eventCount() {
        synchronized (LOCK) {
            return EVENTS.size();
        }
    }

    private static String formatLine(String level, String tag, String message) {
        String time = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
        return time + " " + level + "/" + safeTag(tag) + ": " + (message == null ? "" : message);
    }

    private static String safeTag(String tag) {
        return tag == null || tag.isEmpty() ? "Patch" : tag;
    }
}
