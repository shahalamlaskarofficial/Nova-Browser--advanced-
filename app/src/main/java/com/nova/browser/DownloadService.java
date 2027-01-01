package com.nova.browser;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class DownloadService extends Service {

    public static final List<TurboDownloadTask> TASKS = new CopyOnWriteArrayList<>();

    private static final String CHANNEL_ID = "nova_turbo_downloads_v2";
    private static final int NOTIF_ID = 7041;
    private static final int CHUNK_COUNT = 4;
    private static final int IO_BUFFER_SIZE = 131072; // 128 KB stream buffer
    private static final long MIN_MULTI_SEGMENT_BYTES = 1024L * 1024L;
    private static final String PUBLIC_REL_DIR = "Download/NOVA Browser";

    private static final ExecutorService TASK_POOL = Executors.newFixedThreadPool(3);
    private static final ExecutorService CHUNK_POOL = Executors.newFixedThreadPool(8);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private PowerManager.WakeLock wakeLock;
    private final Runnable notifTicker = new Runnable() {
        @Override
        public void run() {
            if (!hasActiveDownloads()) {
                releaseWakeLock();
                stopForeground(STOP_FOREGROUND_REMOVE);
                stopSelf();
                return;
            }
            updateNotification();
            MAIN_HANDLER.postDelayed(this, 600);
        }
    };

    public static class TurboDownloadTask {
        public static final int STATUS_DOWNLOADING = 0;
        public static final int STATUS_PAUSED = 1;
        public static final int STATUS_COMPLETED = 2;
        public static final int STATUS_CANCELLED = 3;
        public static final int STATUS_FAILED = 4;

        public final String url;
        public volatile String resolvedUrl;
        public String fileName;
        public final String userAgent;
        public final String cookie;
        public final String referer;

        public volatile int status = STATUS_DOWNLOADING;
        public volatile long totalBytes = -1L;
        public final AtomicLong downloadedBytes = new AtomicLong(0L);
        public volatile long speedBytesPerSec = 0L;
        public volatile boolean isMultiSegment = false;
        public volatile File stagingFile;
        public volatile String savedDisplayPath = "Downloads/NOVA Browser";
        public volatile String errorMsg = "";
        public volatile String probedMime = null;

        // Per-chunk resumable state for true 4x parallel Pause & Resume
        public volatile boolean chunksInitialized = false;
        public final long[] chunkStarts = new long[CHUNK_COUNT];
        public final long[] chunkEnds = new long[CHUNK_COUNT];
        public final long[] chunkCurrent = new long[CHUNK_COUNT];

        // Synchronization & instant socket abort on Pause/Cancel
        public final Object workerLock = new Object();
        public final CopyOnWriteArrayList<HttpURLConnection> activeConnections = new CopyOnWriteArrayList<>();

        public TurboDownloadTask(String url, String fileName, String userAgent, String cookie, String referer) {
            this.url = url;
            this.resolvedUrl = url;
            this.fileName = sanitizeFileName(fileName);
            this.userAgent = userAgent;
            this.cookie = cookie;
            this.referer = referer;
        }

        public void abortActiveSocketsAsync() {
            if (activeConnections.isEmpty()) return;
            final List<HttpURLConnection> snapshot = new java.util.ArrayList<>(activeConnections);
            activeConnections.clear();
            CHUNK_POOL.submit(() -> {
                for (HttpURLConnection c : snapshot) {
                    try { c.disconnect(); } catch (Exception ignored) {}
                }
            });
        }
    }

    public static File getStagingDir(Context ctx) {
        File dir = new File(ctx.getCacheDir(), "nova_dl_staging");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static int getActiveCount() {
        int c = 0;
        for (TurboDownloadTask t : TASKS) {
            if (t.status == TurboDownloadTask.STATUS_DOWNLOADING) c++;
        }
        return c;
    }

    public static boolean hasActiveDownloads() {
        return getActiveCount() > 0;
    }

    public static String formatBytes(long bytes) {
        if (bytes < 0) return "Unknown";
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024.0) return String.format(Locale.US, "%.2f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }

    private static String sanitizeFileName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "nova_file_" + System.currentTimeMillis();
        }
        String clean = name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        return clean.isEmpty() ? ("nova_file_" + System.currentTimeMillis()) : clean;
    }

    private static String guessMimeType(String fileName, String fallback) {
        if (fallback != null && !fallback.isEmpty() && !"application/octet-stream".equals(fallback)) {
            int semi = fallback.indexOf(';');
            return semi != -1 ? fallback.substring(0, semi).trim() : fallback.trim();
        }
        int dot = fileName.lastIndexOf('.');
        if (dot > 0 && dot < fileName.length() - 1) {
            String ext = fileName.substring(dot + 1).toLowerCase(Locale.US);
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
            if (mime != null && !mime.isEmpty()) return mime;
        }
        return "application/octet-stream";
    }

    public static void startNewDownload(Context ctx, String url, String fileName,
                                        String userAgent, String cookie, String referer) {
        Context appCtx = ctx.getApplicationContext();
        TurboDownloadTask task = new TurboDownloadTask(url, fileName, userAgent, cookie, referer);
        task.stagingFile = new File(getStagingDir(appCtx), System.currentTimeMillis() + "_" + task.fileName + ".part");
        TASKS.add(0, task);
        ensureServiceStarted(appCtx);
        TASK_POOL.submit(() -> executeDownloadTask(appCtx, task));
    }

    public static void pauseDownload(TurboDownloadTask task) {
        if (task == null) return;
        if (task.status == TurboDownloadTask.STATUS_DOWNLOADING) {
            task.status = TurboDownloadTask.STATUS_PAUSED;
            task.speedBytesPerSec = 0L;
            task.abortActiveSocketsAsync();
        }
    }

    public static void cancelDownload(TurboDownloadTask task) {
        if (task == null) return;
        task.status = TurboDownloadTask.STATUS_CANCELLED;
        task.speedBytesPerSec = 0L;
        task.abortActiveSocketsAsync();
        TASK_POOL.submit(() -> {
            synchronized (task.workerLock) {
                if (task.stagingFile != null && task.stagingFile.exists()) {
                    task.stagingFile.delete();
                }
            }
        });
    }

    public static void resumeDownload(Context ctx, TurboDownloadTask task) {
        if (task == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (task.status == TurboDownloadTask.STATUS_DOWNLOADING
                || task.status == TurboDownloadTask.STATUS_COMPLETED
                || task.status == TurboDownloadTask.STATUS_CANCELLED) {
            return;
        }
        task.status = TurboDownloadTask.STATUS_DOWNLOADING;
        task.errorMsg = "";
        task.speedBytesPerSec = 0L;
        ensureServiceStarted(appCtx);
        TASK_POOL.submit(() -> executeDownloadTask(appCtx, task));
    }

    public static void saveDataUrl(Context ctx, String dataUrl, String suggestedName) {
        if (dataUrl == null || !dataUrl.startsWith("data:")) return;
        Context appCtx = ctx.getApplicationContext();
        TASK_POOL.submit(() -> {
            try {
                int comma = dataUrl.indexOf(',');
                if (comma <= 5) return;
                String header = dataUrl.substring(5, comma);
                String mime = header.split(";")[0];
                byte[] data = Base64.decode(dataUrl.substring(comma + 1), Base64.DEFAULT);
                saveBytesDirectly(appCtx, data, suggestedName, mime);
            } catch (Exception e) {
                MAIN_HANDLER.post(() -> Toast.makeText(appCtx, "Failed to decode image data", Toast.LENGTH_SHORT).show());
            }
        });
    }

    public static void saveBytesDirectly(Context ctx, byte[] data, String fileName, String mimeType) {
        if (data == null || data.length == 0) return;
        Context appCtx = ctx.getApplicationContext();
        String safeName = sanitizeFileName(fileName);
        String mime = guessMimeType(safeName, mimeType);
        if (!safeName.contains(".") && mime.startsWith("image/")) {
            String ext = mime.substring(6).replace("jpeg", "jpg");
            safeName = safeName + "." + ext;
        }
        final String finalName = safeName;
        TASK_POOL.submit(() -> {
            try {
                writeBytesToMediaStore(appCtx, data, finalName, mime);
                TurboDownloadTask done = new TurboDownloadTask("memory://blob", finalName, null, null, null);
                done.totalBytes = data.length;
                done.downloadedBytes.set(data.length);
                done.status = TurboDownloadTask.STATUS_COMPLETED;
                done.savedDisplayPath = "Downloads/NOVA Browser";
                TASKS.add(0, done);
                MAIN_HANDLER.post(() -> Toast.makeText(appCtx, "Saved: " + finalName, Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                MAIN_HANDLER.post(() -> Toast.makeText(appCtx, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private static void ensureServiceStarted(Context appCtx) {
        Intent svc = new Intent(appCtx, DownloadService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appCtx.startForegroundService(svc);
        } else {
            appCtx.startService(svc);
        }
    }

    /** Follows all HTTP/HTTPS redirects manually (fixes CDN redirects on HEAD, GET, and Range calls). */
    private static HttpURLConnection openConnectionWithRedirects(
            String urlStr, String method, String ua, String cookie, String referer, String rangeHeader, TurboDownloadTask task) throws IOException {
        String current = urlStr;
        for (int hops = 0; hops < 7; hops++) {
            URL u = new URL(current);
            HttpURLConnection conn = (HttpURLConnection) u.openConnection();
            conn.setRequestMethod(method);
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(20000);
            if (ua != null && !ua.isEmpty()) conn.setRequestProperty("User-Agent", ua);
            if (cookie != null && !cookie.isEmpty()) conn.setRequestProperty("Cookie", cookie);
            if (referer != null && !referer.isEmpty()) conn.setRequestProperty("Referer", referer);
            if (rangeHeader != null && !rangeHeader.isEmpty()) conn.setRequestProperty("Range", rangeHeader);
            if (task != null) task.activeConnections.add(conn);

            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String next = conn.getHeaderField("Location");
                if (task != null) task.activeConnections.remove(conn);
                conn.disconnect();
                if (next == null || next.isEmpty()) throw new IOException("Broken redirect");
                // Support relative redirect URLs cleanly
                current = new URL(u, next).toString();
                if (task != null) task.resolvedUrl = current;
                continue;
            }
            if (task != null) task.resolvedUrl = current;
            return conn;
        }
        throw new IOException("Too many redirects");
    }

    private static void executeDownloadTask(Context appCtx, TurboDownloadTask task) {
        synchronized (task.workerLock) {
            if (task.status != TurboDownloadTask.STATUS_DOWNLOADING) return;
            try {
                if (task.stagingFile == null) {
                    task.stagingFile = new File(getStagingDir(appCtx), System.currentTimeMillis() + "_" + task.fileName + ".part");
                }

                // If resuming an already-initialized 4x multi-segment task, jump straight into 4x chunk resume!
                if (task.chunksInitialized && task.isMultiSegment && task.totalBytes > 0 && task.stagingFile.exists()) {
                    downloadMultiSegment(task);
                } else {
                    // Fresh download (or single-stream resume): probe metadata via HEAD if totalBytes unknown
                    boolean supportsRanges = false;
                    if (task.totalBytes <= 0 || !task.chunksInitialized) {
                        HttpURLConnection head = null;
                        try {
                            head = openConnectionWithRedirects(task.resolvedUrl, "HEAD",
                                    task.userAgent, task.cookie, task.referer, null, task);
                            int code = head.getResponseCode();
                            if (code >= 200 && code < 300) {
                                long len = head.getContentLengthLong();
                                if (len > 0) task.totalBytes = len;
                                String ct = head.getContentType();
                                if (ct != null && !ct.isEmpty()) task.probedMime = ct;
                                String ar = head.getHeaderField("Accept-Ranges");
                                supportsRanges = ar != null && ar.toLowerCase(Locale.US).contains("bytes");
                            }
                        } catch (Exception ignored) {
                        } finally {
                            if (head != null) {
                                task.activeConnections.remove(head);
                                head.disconnect();
                            }
                        }
                    }

                    if (task.status != TurboDownloadTask.STATUS_DOWNLOADING) return;

                    boolean canMulti = supportsRanges
                            && task.totalBytes >= MIN_MULTI_SEGMENT_BYTES
                            && task.downloadedBytes.get() == 0L;

                    if (canMulti) {
                        task.isMultiSegment = true;
                        downloadMultiSegment(task);
                    } else {
                        task.isMultiSegment = false;
                        downloadSingleStream(task);
                    }
                }

                if (task.status == TurboDownloadTask.STATUS_DOWNLOADING) {
                    exportStagingFileToMediaStore(appCtx, task, guessMimeType(task.fileName, task.probedMime));
                    if (task.stagingFile.exists()) task.stagingFile.delete();
                    task.status = TurboDownloadTask.STATUS_COMPLETED;
                    task.speedBytesPerSec = 0L;
                    MAIN_HANDLER.post(() -> Toast.makeText(appCtx, "Downloaded: " + task.fileName, Toast.LENGTH_SHORT).show());
                } else if (task.status == TurboDownloadTask.STATUS_CANCELLED) {
                    if (task.stagingFile.exists()) task.stagingFile.delete();
                }
            } catch (Exception e) {
                if (task.status == TurboDownloadTask.STATUS_DOWNLOADING) {
                    task.status = TurboDownloadTask.STATUS_FAILED;
                    task.errorMsg = e.getMessage() != null ? e.getMessage() : "Network error";
                }
                task.speedBytesPerSec = 0L;
            }
        }
    }

    /** True Resumable 4x Parallel Chunk Downloader with Smooth EMA Speedometer. */
    private static void downloadMultiSegment(TurboDownloadTask task) throws Exception {
        final long total = task.totalBytes;

        if (!task.chunksInitialized) {
            try (RandomAccessFile raf = new RandomAccessFile(task.stagingFile, "rw")) {
                raf.setLength(total);
            }
            long chunkSize = total / CHUNK_COUNT;
            for (int i = 0; i < CHUNK_COUNT; i++) {
                task.chunkStarts[i] = i * chunkSize;
                task.chunkEnds[i] = (i == CHUNK_COUNT - 1) ? (total - 1) : ((i + 1) * chunkSize - 1);
                task.chunkCurrent[i] = task.chunkStarts[i];
            }
            task.downloadedBytes.set(0L);
            task.chunksInitialized = true;
        } else {
            // Recompute exact downloadedBytes from chunk cursors before resuming
            long sumDone = 0L;
            for (int i = 0; i < CHUNK_COUNT; i++) {
                sumDone += Math.max(0L, task.chunkCurrent[i] - task.chunkStarts[i]);
            }
            task.downloadedBytes.set(sumDone);
        }

        // Count how many chunks still have remaining bytes
        int remainingChunks = 0;
        for (int i = 0; i < CHUNK_COUNT; i++) {
            if (task.chunkCurrent[i] <= task.chunkEnds[i]) remainingChunks++;
        }
        if (remainingChunks == 0) return;

        final CountDownLatch latch = new CountDownLatch(remainingChunks);
        final AtomicBoolean failed = new AtomicBoolean(false);
        final Exception[] firstErr = new Exception[1];

        final long[] prevBytes = {task.downloadedBytes.get()};
        final long[] prevTime = {System.currentTimeMillis()};
        final double[] emaSpeed = {0.0};

        for (int i = 0; i < CHUNK_COUNT; i++) {
            if (task.chunkCurrent[i] > task.chunkEnds[i]) continue;
            final int chunkIdx = i;
            final long startPos = task.chunkCurrent[chunkIdx];
            final long endPos = task.chunkEnds[chunkIdx];

            CHUNK_POOL.submit(() -> {
                HttpURLConnection conn = null;
                try {
                    conn = openConnectionWithRedirects(
                            task.resolvedUrl, "GET",
                            task.userAgent, task.cookie, task.referer,
                            "bytes=" + startPos + "-" + endPos, task);

                    int code = conn.getResponseCode();
                    if (code != 206 && !(code == 200 && startPos == 0)) {
                        throw new IOException("HTTP " + code);
                    }

                    byte[] buf = new byte[IO_BUFFER_SIZE];
                    long pos = startPos;
                    try (InputStream in = conn.getInputStream();
                         RandomAccessFile out = new RandomAccessFile(task.stagingFile, "rw")) {
                        out.seek(pos);
                        int n;
                        while ((n = in.read(buf)) != -1) {
                            if (task.status != TurboDownloadTask.STATUS_DOWNLOADING || failed.get()) {
                                return;
                            }
                            long leftInChunk = (endPos - pos) + 1L;
                            int toWrite = (int) Math.min(n, leftInChunk);
                            if (toWrite <= 0) break;

                            out.write(buf, 0, toWrite);
                            pos += toWrite;
                            task.chunkCurrent[chunkIdx] = pos;
                            long nowTotal = task.downloadedBytes.addAndGet(toWrite);

                            long nowMs = System.currentTimeMillis();
                            synchronized (prevTime) {
                                long dt = nowMs - prevTime[0];
                                if (dt >= 750) {
                                    double inst = ((nowTotal - prevBytes[0]) * 1000.0) / dt;
                                    emaSpeed[0] = (emaSpeed[0] <= 1.0) ? inst : (0.35 * inst + 0.65 * emaSpeed[0]);
                                    task.speedBytesPerSec = Math.max(0L, Math.round(emaSpeed[0]));
                                    prevBytes[0] = nowTotal;
                                    prevTime[0] = nowMs;
                                }
                            }
                            if (pos > endPos) break;
                        }
                    }
                } catch (Exception e) {
                    if (task.status == TurboDownloadTask.STATUS_DOWNLOADING && failed.compareAndSet(false, true)) {
                        firstErr[0] = e;
                    }
                } finally {
                    if (conn != null) {
                        task.activeConnections.remove(conn);
                        try { conn.disconnect(); } catch (Exception ignored) {}
                    }
                    latch.countDown();
                }
            });
        }

        latch.await();
        if (failed.get() && task.status == TurboDownloadTask.STATUS_DOWNLOADING) {
            throw firstErr[0] != null ? firstErr[0] : new IOException("Segment error");
        }
    }

    private static void downloadSingleStream(TurboDownloadTask task) throws Exception {
        long existing = (task.stagingFile.exists()) ? task.stagingFile.length() : 0L;
        HttpURLConnection conn = null;
        try {
            boolean resuming = false;
            if (existing > 0L) {
                conn = openConnectionWithRedirects(
                        task.resolvedUrl, "GET",
                        task.userAgent, task.cookie, task.referer,
                        "bytes=" + existing + "-", task);
                int code = conn.getResponseCode();
                if (code == 206) {
                    resuming = true;
                    long rem = conn.getContentLengthLong();
                    if (rem > 0) task.totalBytes = existing + rem;
                    task.downloadedBytes.set(existing);
                } else if (code == 416) {
                    // Stale/oversized part file -> restart cleanly from byte 0
                    task.activeConnections.remove(conn);
                    conn.disconnect();
                    if (task.stagingFile.exists()) task.stagingFile.delete();
                    existing = 0L;
                    task.downloadedBytes.set(0L);
                    conn = openConnectionWithRedirects(
                            task.resolvedUrl, "GET",
                            task.userAgent, task.cookie, task.referer,
                            null, task);
                    int retryCode = conn.getResponseCode();
                    if (retryCode < 200 || retryCode >= 300) throw new IOException("HTTP " + retryCode);
                    long len = conn.getContentLengthLong();
                    if (len > 0) task.totalBytes = len;
                } else if (code >= 200 && code < 300) {
                    existing = 0L;
                    task.downloadedBytes.set(0L);
                    long len = conn.getContentLengthLong();
                    if (len > 0) task.totalBytes = len;
                } else {
                    throw new IOException("HTTP " + code);
                }
            } else {
                conn = openConnectionWithRedirects(
                        task.resolvedUrl, "GET",
                        task.userAgent, task.cookie, task.referer,
                        null, task);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
                long len = conn.getContentLengthLong();
                if (len > 0) task.totalBytes = len;
                String ct = conn.getContentType();
                if (ct != null && !ct.isEmpty()) task.probedMime = ct;
            }

            byte[] buf = new byte[IO_BUFFER_SIZE];
            long lastMs = System.currentTimeMillis();
            long lastBytes = task.downloadedBytes.get();
            double emaSpeed = 0.0;

            try (InputStream in = conn.getInputStream();
                 FileOutputStream fos = new FileOutputStream(task.stagingFile, resuming)) {
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (task.status != TurboDownloadTask.STATUS_DOWNLOADING) {
                        return;
                    }
                    fos.write(buf, 0, n);
                    long cur = task.downloadedBytes.addAndGet(n);
                    long now = System.currentTimeMillis();
                    if (now - lastMs >= 750) {
                        double inst = ((cur - lastBytes) * 1000.0) / (now - lastMs);
                        emaSpeed = (emaSpeed <= 1.0) ? inst : (0.35 * inst + 0.65 * emaSpeed);
                        task.speedBytesPerSec = Math.max(0L, Math.round(emaSpeed));
                        lastMs = now;
                        lastBytes = cur;
                    }
                }
            }
        } finally {
            if (conn != null) {
                task.activeConnections.remove(conn);
                try { conn.disconnect(); } catch (Exception ignored) {}
            }
        }
    }

    public static File getLegacyScopedDownloadsDir(Context appCtx) {
        File ext = appCtx.getExternalFilesDir("Downloads");
        if (ext == null) ext = new File(appCtx.getFilesDir(), "Downloads");
        if (!ext.exists()) ext.mkdirs();
        return ext;
    }

    private static void exportStagingFileToMediaStore(Context appCtx, TurboDownloadTask task, String mimeType) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver cr = appCtx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, task.fileName);
            cv.put(MediaStore.Downloads.MIME_TYPE, mimeType);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, PUBLIC_REL_DIR);
            cv.put(MediaStore.Downloads.IS_PENDING, 1);

            Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new IOException("MediaStore insert failed");

            try (InputStream in = new FileInputStream(task.stagingFile);
                 OutputStream out = cr.openOutputStream(uri)) {
                if (out == null) throw new IOException("Could not open MediaStore stream");
                byte[] buf = new byte[IO_BUFFER_SIZE];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }

            cv.clear();
            cv.put(MediaStore.Downloads.IS_PENDING, 0);
            cr.update(uri, cv, null, null);
            task.savedDisplayPath = "Downloads/NOVA Browser";
        } else {
            File outFile = new File(getLegacyScopedDownloadsDir(appCtx), task.fileName);
            try (InputStream in = new FileInputStream(task.stagingFile);
                 FileOutputStream out = new FileOutputStream(outFile)) {
                byte[] buf = new byte[IO_BUFFER_SIZE];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
            task.savedDisplayPath = "NOVA Downloads";
        }
    }

    public static Uri writeBytesToPublicDownloadsSync(Context appCtx, byte[] data, String fileName, String mimeType) throws IOException {
        String safe = sanitizeFileName(fileName);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver cr = appCtx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, safe);
            cv.put(MediaStore.Downloads.MIME_TYPE, mimeType);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, PUBLIC_REL_DIR);
            cv.put(MediaStore.Downloads.IS_PENDING, 1);

            Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new IOException("MediaStore insert failed");

            try (OutputStream out = cr.openOutputStream(uri)) {
                if (out == null) throw new IOException("Could not open MediaStore stream");
                out.write(data);
            }

            cv.clear();
            cv.put(MediaStore.Downloads.IS_PENDING, 0);
            cr.update(uri, cv, null, null);
            return uri;
        } else {
            File outFile = new File(getLegacyScopedDownloadsDir(appCtx), safe);
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                out.write(data);
            }
            return Uri.fromFile(outFile);
        }
    }

    private static void writeBytesToMediaStore(Context appCtx, byte[] data, String fileName, String mimeType) throws IOException {
        writeBytesToPublicDownloadsSync(appCtx, data, fileName, mimeType);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm != null) {
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "nova:download_wakelock");
            wakeLock.setReferenceCounted(false);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (wakeLock != null && !wakeLock.isHeld()) {
            wakeLock.acquire(30 * 60 * 1000L);
        }
        Notification notif = buildNotification();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } else {
            startForeground(NOTIF_ID, notif);
        }
        MAIN_HANDLER.removeCallbacks(notifTicker);
        MAIN_HANDLER.postDelayed(notifTicker, 500);
        return START_NOT_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "NOVA Downloads", NotificationManager.IMPORTANCE_LOW);
            ch.setSound(null, null);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification() {
        int active = getActiveCount();
        String title = active > 0
                ? ("Downloading " + active + (active == 1 ? " file" : " files"))
                : "NOVA Downloads";
        String sub = "Running in background";
        for (TurboDownloadTask t : TASKS) {
            if (t.status == TurboDownloadTask.STATUS_DOWNLOADING) {
                long dl = t.downloadedBytes.get();
                int pct = t.totalBytes > 0 ? (int) Math.min(100, (dl * 100L) / t.totalBytes) : 0;
                sub = t.fileName + " • " + pct + "% • " + formatBytes(t.speedBytesPerSec) + "/s";
                break;
            }
        }
        Notification.Builder b = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return b.setContentTitle(title)
                .setContentText(sub)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setOngoing(true)
                .build();
    }

    private void updateNotification() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(NOTIF_ID, buildNotification());
    }

    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            try { wakeLock.release(); } catch (Exception ignored) {}
        }
    }

    @Override
    public void onDestroy() {
        MAIN_HANDLER.removeCallbacks(notifTicker);
        releaseWakeLock();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
