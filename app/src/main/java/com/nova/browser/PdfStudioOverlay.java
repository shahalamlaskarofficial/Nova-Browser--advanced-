package com.nova.browser;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.text.InputType;
import android.text.TextUtils;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.PathInterpolator;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Soul Browser-Inspired Native PDF Viewer / Reader + Multi-Mode PDF Maker.
 * Single-page RGB_565 bitmap recycling keeps memory strictly inside NOVA's 15 MB heap budget.
 */
public class PdfStudioOverlay {

    private static final PathInterpolator SMOOTH_EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    private final Activity activity;
    private final FrameLayout overlayHost;
    private final ExecutorService bgExecutor;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final float density;

    private PdfRenderer pdfRenderer;
    private ParcelFileDescriptor activePfd;
    private Bitmap currentPageBitmap;
    private Uri activePdfUri;
    private File tempPdfFile;
    private String activePdfTitle = "Document.pdf";
    private int currentPageIndex = 0;
    private int totalPages = 0;
    private boolean isNightInvert = false;
    private boolean hudVisible = true;
    private boolean isOpen = false;

    private ZoomablePdfImageView pageImageView;
    private TextView tvTitle, tvPageCounter;
    private SeekBar pageSeekBar;
    private LinearLayout topHud, bottomHud;
    private Button btnNightToggle;

    public PdfStudioOverlay(Activity activity, FrameLayout overlayHost, ExecutorService bgExecutor) {
        this.activity = activity;
        this.overlayHost = overlayHost;
        this.bgExecutor = bgExecutor;
        this.density = activity.getResources().getDisplayMetrics().density;
    }

    private int dp(int v) {
        return Math.round(v * density);
    }

    private GradientDrawable pillBg(int top, int bot, int stroke, int radDp) {
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{top, bot});
        gd.setCornerRadius(dp(radDp));
        if (stroke != Color.TRANSPARENT) gd.setStroke(dp(1), stroke);
        return gd;
    }

    public boolean isShowing() {
        return isOpen;
    }

    public void openPdfUri(Uri uri, String title) {
        if (uri == null) return;
        closeViewerImmediate();
        activePdfUri = uri;
        activePdfTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "Document.pdf";

        bgExecutor.submit(() -> {
            try {
                ParcelFileDescriptor pfd;
                if ("file".equals(uri.getScheme()) && uri.getPath() != null) {
                    pfd = ParcelFileDescriptor.open(new File(uri.getPath()), ParcelFileDescriptor.MODE_READ_ONLY);
                } else {
                    pfd = activity.getContentResolver().openFileDescriptor(uri, "r");
                }
                if (pfd == null) {
                    uiHandler.post(() -> Toast.makeText(activity, "Could not open PDF file", Toast.LENGTH_SHORT).show());
                    return;
                }
                PdfRenderer renderer = new PdfRenderer(pfd);
                int count = renderer.getPageCount();
                if (count <= 0) {
                    renderer.close();
                    pfd.close();
                    uiHandler.post(() -> Toast.makeText(activity, "PDF has no pages", Toast.LENGTH_SHORT).show());
                    return;
                }
                activePfd = pfd;
                pdfRenderer = renderer;
                totalPages = count;
                currentPageIndex = 0;
                uiHandler.post(this::mountReaderUi);
            } catch (Exception e) {
                uiHandler.post(() -> Toast.makeText(activity, "Invalid or protected PDF: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    public void openRemotePdfUrl(String pdfUrl, String title, String userAgent, String cookie) {
        if (pdfUrl == null || pdfUrl.isEmpty()) return;
        Toast.makeText(activity, "Loading PDF into NOVA Reader...", Toast.LENGTH_SHORT).show();
        bgExecutor.submit(() -> {
            HttpURLConnection conn = null;
            try {
                File dir = new File(activity.getCacheDir(), "pdf_temp");
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "reader_preview.pdf");
                if (out.exists()) out.delete();

                String cur = pdfUrl;
                for (int hops = 0; hops < 5; hops++) {
                    conn = (HttpURLConnection) new URL(cur).openConnection();
                    conn.setInstanceFollowRedirects(false);
                    conn.setConnectTimeout(12000);
                    conn.setReadTimeout(20000);
                    if (userAgent != null) conn.setRequestProperty("User-Agent", userAgent);
                    if (cookie != null) conn.setRequestProperty("Cookie", cookie);
                    int code = conn.getResponseCode();
                    if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                        String loc = conn.getHeaderField("Location");
                        conn.disconnect();
                        if (loc == null || loc.isEmpty()) break;
                        cur = loc;
                        continue;
                    }
                    if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
                    break;
                }
                if (conn == null) throw new Exception("Connection failed");

                try (InputStream in = conn.getInputStream();
                     FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = in.read(buf)) != -1) fos.write(buf, 0, n);
                }
                tempPdfFile = out;
                Uri u = FileProvider.getUriForFile(activity, activity.getPackageName() + ".fileprovider", out);
                uiHandler.post(() -> openPdfUri(u, title));
            } catch (Exception e) {
                uiHandler.post(() -> Toast.makeText(activity, "Could not load PDF: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private void mountReaderUi() {
        isOpen = true;
        hudVisible = true;
        overlayHost.removeAllViews();

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.parseColor("#0A0C10"));

        pageImageView = new ZoomablePdfImageView(activity);
        pageImageView.setOnSingleTapListener(this::toggleHudVisibility);
        root.addView(pageImageView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        topHud = new LinearLayout(activity);
        topHud.setOrientation(LinearLayout.HORIZONTAL);
        topHud.setGravity(Gravity.CENTER_VERTICAL);
        topHud.setPadding(dp(12), dp(12), dp(12), dp(12));
        topHud.setBackground(pillBg(Color.parseColor("#E612151C"), Color.parseColor("#E60B0D12"), Color.parseColor("#2AFFFFFF"), 18));

        Button btnClose = makeHudButton("Close", false);
        btnClose.setOnClickListener(v -> closeViewer());
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        cLp.setMargins(0, 0, dp(10), 0);
        topHud.addView(btnClose, cLp);

        tvTitle = new TextView(activity);
        tvTitle.setText(activePdfTitle);
        tvTitle.setTextColor(Color.parseColor("#F4F4F5"));
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextSize(14f);
        tvTitle.setSingleLine(true);
        tvTitle.setEllipsize(TextUtils.TruncateAt.END);
        topHud.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        btnNightToggle = makeHudButton(isNightInvert ? "Dark: ON" : "Dark", isNightInvert);
        btnNightToggle.setOnClickListener(v -> {
            isNightInvert = !isNightInvert;
            applyNightFilter();
            btnNightToggle.setText(isNightInvert ? "Dark: ON" : "Dark");
            btnNightToggle.setBackground(pillBg(
                    isNightInvert ? Color.parseColor("#F4F4F5") : Color.parseColor("#22FFFFFF"),
                    isNightInvert ? Color.parseColor("#E4E4E7") : Color.parseColor("#14FFFFFF"),
                    Color.parseColor("#33FFFFFF"), 11));
            btnNightToggle.setTextColor(isNightInvert ? Color.parseColor("#0B0C0E") : Color.parseColor("#F4F4F5"));
        });
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        nLp.setMargins(dp(8), 0, dp(6), 0);
        topHud.addView(btnNightToggle, nLp);

        Button btnShare = makeHudButton("Share", false);
        btnShare.setOnClickListener(v -> shareActivePdf());
        topHud.addView(btnShare, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));

        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        topLp.setMargins(dp(10), dp(10), dp(10), 0);
        root.addView(topHud, topLp);

        bottomHud = new LinearLayout(activity);
        bottomHud.setOrientation(LinearLayout.VERTICAL);
        bottomHud.setPadding(dp(14), dp(10), dp(14), dp(12));
        bottomHud.setBackground(pillBg(Color.parseColor("#E612151C"), Color.parseColor("#E60B0D12"), Color.parseColor("#2AFFFFFF"), 20));

        LinearLayout navRow = new LinearLayout(activity);
        navRow.setOrientation(LinearLayout.HORIZONTAL);
        navRow.setGravity(Gravity.CENTER_VERTICAL);

        Button btnPrev = makeHudButton("Prev", false);
        btnPrev.setOnClickListener(v -> renderPage(currentPageIndex - 1));
        navRow.addView(btnPrev, new LinearLayout.LayoutParams(dp(72), dp(36)));

        tvPageCounter = new TextView(activity);
        tvPageCounter.setText("Page 1 / " + totalPages);
        tvPageCounter.setTextColor(Color.parseColor("#F4F4F5"));
        tvPageCounter.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvPageCounter.setTextSize(13f);
        tvPageCounter.setGravity(Gravity.CENTER);
        tvPageCounter.setOnClickListener(v -> showJumpToPageDialog());
        navRow.addView(tvPageCounter, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button btnNext = makeHudButton("Next", true);
        btnNext.setOnClickListener(v -> renderPage(currentPageIndex + 1));
        navRow.addView(btnNext, new LinearLayout.LayoutParams(dp(72), dp(36)));
        bottomHud.addView(navRow);

        if (totalPages > 1) {
            pageSeekBar = new SeekBar(activity);
            pageSeekBar.setMax(totalPages - 1);
            pageSeekBar.setProgress(0);
            pageSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    if (fromUser) tvPageCounter.setText("Page " + (progress + 1) + " / " + totalPages);
                }
                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {
                    renderPage(sb.getProgress());
                }
            });
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.setMargins(0, dp(8), 0, 0);
            bottomHud.addView(pageSeekBar, sLp);
        } else {
            pageSeekBar = null;
        }

        FrameLayout.LayoutParams botLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        botLp.setMargins(dp(10), 0, dp(10), dp(14));
        root.addView(bottomHud, botLp);

        overlayHost.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlayHost.setVisibility(View.VISIBLE);
        overlayHost.setAlpha(0f);
        overlayHost.setScaleX(0.97f);
        overlayHost.setScaleY(0.97f);
        overlayHost.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(180)
                .setInterpolator(SMOOTH_EASE)
                .withLayer()
                .start();

        applyNightFilter();
        renderPage(0);
    }

    private Button makeHudButton(String text, boolean primary) {
        Button b = new Button(activity);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setTextColor(primary ? Color.parseColor("#0B0C0E") : Color.parseColor("#F4F4F5"));
        b.setBackground(pillBg(
                primary ? Color.parseColor("#F4F4F5") : Color.parseColor("#22FFFFFF"),
                primary ? Color.parseColor("#E4E4E7") : Color.parseColor("#14FFFFFF"),
                Color.parseColor("#33FFFFFF"), 11));
        b.setPadding(dp(12), 0, dp(12), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        return b;
    }

    private void renderPage(int index) {
        if (pdfRenderer == null || totalPages <= 0) return;
        final int target = Math.max(0, Math.min(totalPages - 1, index));
        currentPageIndex = target;
        if (tvPageCounter != null) tvPageCounter.setText("Page " + (target + 1) + " / " + totalPages);
        if (pageSeekBar != null) pageSeekBar.setProgress(target);

        bgExecutor.submit(() -> {
            if (pdfRenderer == null) return;
            try {
                PdfRenderer.Page page = pdfRenderer.openPage(target);
                int screenW = activity.getResources().getDisplayMetrics().widthPixels;
                int renderW = Math.min(1440, Math.max(720, screenW));
                int renderH = Math.max(100, Math.round(renderW * (page.getHeight() / (float) Math.max(1, page.getWidth()))));
                if (renderH > 2200) {
                    float s = 2200f / renderH;
                    renderH = 2200;
                    renderW = Math.max(100, Math.round(renderW * s));
                }

                Bitmap argb = Bitmap.createBitmap(renderW, renderH, Bitmap.Config.ARGB_8888);
                argb.eraseColor(Color.WHITE);
                page.render(argb, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();

                Bitmap compact = argb.copy(Bitmap.Config.RGB_565, false);
                argb.recycle();

                uiHandler.post(() -> {
                    if (!isOpen || pageImageView == null) {
                        if (compact != null && !compact.isRecycled()) compact.recycle();
                        return;
                    }
                    Bitmap old = currentPageBitmap;
                    currentPageBitmap = compact;
                    pageImageView.setPageBitmap(compact);
                    if (old != null && !old.isRecycled() && old != compact) old.recycle();
                });
            } catch (Throwable ignored) {}
        });
    }

    private void applyNightFilter() {
        if (pageImageView == null) return;
        if (isNightInvert) {
            ColorMatrix cm = new ColorMatrix(new float[]{
                    -0.92f, 0, 0, 0, 238,
                    0, -0.92f, 0, 0, 240,
                    0, 0, -0.92f, 0, 244,
                    0, 0, 0, 1f, 0
            });
            pageImageView.setColorFilter(new ColorMatrixColorFilter(cm));
        } else {
            pageImageView.clearColorFilter();
        }
    }

    private void toggleHudVisibility() {
        if (topHud == null || bottomHud == null) return;
        hudVisible = !hudVisible;
        topHud.animate()
                .translationY(hudVisible ? 0f : -dp(84))
                .alpha(hudVisible ? 1f : 0f)
                .setDuration(160)
                .setInterpolator(SMOOTH_EASE)
                .withLayer()
                .start();
        bottomHud.animate()
                .translationY(hudVisible ? 0f : dp(110))
                .alpha(hudVisible ? 1f : 0f)
                .setDuration(160)
                .setInterpolator(SMOOTH_EASE)
                .withLayer()
                .start();
    }

    private void showJumpToPageDialog() {
        if (totalPages <= 1) return;
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(16));
        box.setBackground(pillBg(Color.parseColor("#FA151820"), Color.parseColor("#FA0D0F14"), Color.parseColor("#33FFFFFF"), 18));

        TextView tv = new TextView(activity);
        tv.setText("Jump to Page (1 - " + totalPages + ")");
        tv.setTextColor(Color.parseColor("#F4F4F5"));
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setTextSize(15f);
        tv.setPadding(0, 0, 0, dp(10));
        box.addView(tv);

        EditText et = new EditText(activity);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setHint("Page number...");
        et.setTextColor(Color.parseColor("#F4F4F5"));
        et.setHintTextColor(Color.parseColor("#71717A"));
        et.setBackground(pillBg(Color.parseColor("#1AFFFFFF"), Color.parseColor("#12FFFFFF"), Color.parseColor("#30FFFFFF"), 11));
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        eLp.setMargins(0, 0, 0, dp(10));
        box.addView(et, eLp);

        Button bGo = makeHudButton("Go to Page", true);
        bGo.setOnClickListener(v -> {
            try {
                int p = Integer.parseInt(et.getText().toString().trim());
                if (p >= 1 && p <= totalPages) {
                    renderPage(p - 1);
                    d.dismiss();
                } else {
                    Toast.makeText(activity, "Enter a number between 1 and " + totalPages, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception ex) {
                Toast.makeText(activity, "Invalid page number", Toast.LENGTH_SHORT).show();
            }
        });
        box.addView(bGo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        d.setContentView(box);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            d.getWindow().setLayout(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
    }

    private void shareActivePdf() {
        if (activePdfUri == null) return;
        try {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("application/pdf");
            share.putExtra(Intent.EXTRA_STREAM, activePdfUri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(share, "Share PDF"));
        } catch (Exception e) {
            Toast.makeText(activity, "Could not share PDF", Toast.LENGTH_SHORT).show();
        }
    }

    public void closeViewer() {
        if (!isOpen) return;
        isOpen = false;
        overlayHost.animate()
                .alpha(0f).scaleX(0.97f).scaleY(0.97f)
                .setDuration(140)
                .setInterpolator(SMOOTH_EASE)
                .withLayer()
                .withEndAction(this::closeViewerImmediate)
                .start();
    }

    public void closeViewerImmediate() {
        isOpen = false;
        overlayHost.setVisibility(View.GONE);
        overlayHost.removeAllViews();
        pageImageView = null;
        if (currentPageBitmap != null && !currentPageBitmap.isRecycled()) {
            currentPageBitmap.recycle();
        }
        currentPageBitmap = null;
        if (pdfRenderer != null) {
            try { pdfRenderer.close(); } catch (Exception ignored) {}
            pdfRenderer = null;
        }
        if (activePfd != null) {
            try { activePfd.close(); } catch (Exception ignored) {}
            activePfd = null;
        }
        if (tempPdfFile != null && tempPdfFile.exists()) {
            tempPdfFile.delete();
            tempPdfFile = null;
        }
    }

    public void exportWebPageViaPrintManager(WebView webView, String pageTitle) {
        if (webView == null) return;
        try {
            String jobName = sanitizePdfBaseName(pageTitle) + " - " + BrandConfig.SHORT_NAME;
            PrintManager pm = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
            if (pm == null) {
                Toast.makeText(activity, "Print service unavailable", Toast.LENGTH_SHORT).show();
                return;
            }
            PrintDocumentAdapter adapter = webView.createPrintDocumentAdapter(jobName);
            PrintAttributes attrs = new PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setResolution(new PrintAttributes.Resolution("nova_pdf", "PDF", 300, 300))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build();
            pm.print(jobName, adapter, attrs);
            Toast.makeText(activity, "Choose 'Save as PDF' to export crisp vector PDF", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(activity, "PDF export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void saveWebPageDirectlyAsPdf(WebView webView, String pageTitle) {
        if (webView == null || webView.getWidth() <= 0 || webView.getHeight() <= 0) {
            Toast.makeText(activity, "Open a webpage first", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(activity, "Generating PDF directly...", Toast.LENGTH_SHORT).show();
        final String fileName = sanitizePdfBaseName(pageTitle) + ".pdf";
        final int wvWidth = webView.getWidth();
        final int wvContentH = Math.max(webView.getHeight(), Math.round(webView.getContentHeight() * webView.getScale()));
        final int pageW = 595;
        final int pageH = 842;
        final float scale = pageW / (float) Math.max(1, wvWidth);
        final int sliceH = Math.max(1, Math.round(pageH / scale));
        final int maxPages = Math.min(18, Math.max(1, (int) Math.ceil(wvContentH / (float) sliceH)));

        try {
            PdfDocument doc = new PdfDocument();
            for (int p = 0; p < maxPages; p++) {
                PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(pageW, pageH, p + 1).create();
                PdfDocument.Page page = doc.startPage(info);
                Canvas c = page.getCanvas();
                c.drawColor(Color.WHITE);
                c.save();
                c.scale(scale, scale);
                c.translate(0, -p * sliceH);
                webView.draw(c);
                c.restore();
                doc.finishPage(page);
            }

            bgExecutor.submit(() -> {
                try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    doc.writeTo(baos);
                    doc.close();
                    byte[] bytes = baos.toByteArray();
                    Uri savedUri = DownloadService.writeBytesToPublicDownloadsSync(activity, bytes, fileName, "application/pdf");
                    uiHandler.post(() -> {
                        Toast.makeText(activity, "Saved PDF (" + maxPages + " pages): " + fileName, Toast.LENGTH_LONG).show();
                        openPdfUri(savedUri, fileName);
                    });
                } catch (Exception e) {
                    try { doc.close(); } catch (Exception ignored) {}
                    uiHandler.post(() -> Toast.makeText(activity, "Direct PDF save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        } catch (Throwable t) {
            Toast.makeText(activity, "Page too large — use Vector Print PDF instead", Toast.LENGTH_LONG).show();
        }
    }

    public void compileImagesToPdf(List<Uri> imageUris) {
        if (imageUris == null || imageUris.isEmpty()) return;
        Toast.makeText(activity, "Building PDF from " + imageUris.size() + " image(s)...", Toast.LENGTH_SHORT).show();
        final String fileName = "NOVA_Images_" + (System.currentTimeMillis() % 100000) + ".pdf";

        bgExecutor.submit(() -> {
            PdfDocument doc = new PdfDocument();
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
            int pageW = 595;
            int pageH = 842;
            int margin = 24;
            int created = 0;

            try {
                for (Uri uri : imageUris) {
                    BitmapFactory.Options bounds = new BitmapFactory.Options();
                    bounds.inJustDecodeBounds = true;
                    try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                        BitmapFactory.decodeStream(in, null, bounds);
                    }
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) continue;

                    int sample = 1;
                    while ((bounds.outWidth / sample) > 1200 || (bounds.outHeight / sample) > 1600) {
                        sample <<= 1;
                    }
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = sample;
                    opts.inPreferredConfig = Bitmap.Config.RGB_565;

                    Bitmap bmp;
                    try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                        bmp = BitmapFactory.decodeStream(in, null, opts);
                    }
                    if (bmp == null) continue;

                    created++;
                    PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(pageW, pageH, created).create();
                    PdfDocument.Page page = doc.startPage(info);
                    Canvas c = page.getCanvas();
                    c.drawColor(Color.WHITE);

                    float availW = pageW - margin * 2f;
                    float availH = pageH - margin * 2f;
                    float scale = Math.min(availW / bmp.getWidth(), availH / bmp.getHeight());
                    float drawW = bmp.getWidth() * scale;
                    float drawH = bmp.getHeight() * scale;
                    float left = (pageW - drawW) * 0.5f;
                    float top = (pageH - drawH) * 0.5f;

                    Matrix m = new Matrix();
                    m.postScale(scale, scale);
                    m.postTranslate(left, top);
                    c.drawBitmap(bmp, m, paint);
                    doc.finishPage(page);
                    bmp.recycle();
                }

                if (created == 0) {
                    doc.close();
                    uiHandler.post(() -> Toast.makeText(activity, "Could not decode selected images", Toast.LENGTH_SHORT).show());
                    return;
                }

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                doc.writeTo(baos);
                doc.close();
                Uri savedUri = DownloadService.writeBytesToPublicDownloadsSync(activity, baos.toByteArray(), fileName, "application/pdf");
                final int totalCreated = created;
                uiHandler.post(() -> {
                    Toast.makeText(activity, "PDF created (" + totalCreated + " pages): " + fileName, Toast.LENGTH_LONG).show();
                    openPdfUri(savedUri, fileName);
                });
            } catch (Exception e) {
                try { doc.close(); } catch (Exception ignored) {}
                uiHandler.post(() -> Toast.makeText(activity, "Image PDF error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private static String sanitizePdfBaseName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "NOVA_Page_" + (System.currentTimeMillis() % 100000);
        String s = raw.replaceAll("[^a-zA-Z0-9._ -]", "").trim().replace(' ', '_');
        if (s.length() > 42) s = s.substring(0, 42);
        return s.isEmpty() ? ("NOVA_Page_" + (System.currentTimeMillis() % 100000)) : s;
    }

    private static class ZoomablePdfImageView extends ImageView {
        private final Matrix drawMatrix = new Matrix();
        private final float[] vals = new float[9];
        private final ScaleGestureDetector scaleDetector;
        private final GestureDetector gestureDetector;
        private Runnable singleTapListener;
        private float baseScale = 1f;
        private float currentScale = 1f;
        private float lastX, lastY;
        private boolean dragging = false;

        ZoomablePdfImageView(Context ctx) {
            super(ctx);
            setScaleType(ScaleType.MATRIX);

            scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector d) {
                    float factor = d.getScaleFactor();
                    float target = Math.max(1f, Math.min(4.5f, currentScale * factor));
                    float applied = target / currentScale;
                    currentScale = target;
                    drawMatrix.postScale(applied, applied, d.getFocusX(), d.getFocusY());
                    clampTranslation();
                    setImageMatrix(drawMatrix);
                    return true;
                }
            });

            gestureDetector = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    if (singleTapListener != null) singleTapListener.run();
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    if (currentScale > 1.25f) {
                        fitToView();
                    } else {
                        float applied = 2.4f / currentScale;
                        currentScale = 2.4f;
                        drawMatrix.postScale(applied, applied, e.getX(), e.getY());
                        clampTranslation();
                        setImageMatrix(drawMatrix);
                    }
                    return true;
                }
            });
        }

        void setOnSingleTapListener(Runnable r) {
            this.singleTapListener = r;
        }

        void setPageBitmap(Bitmap bmp) {
            setImageBitmap(bmp);
            post(this::fitToView);
        }

        private void fitToView() {
            if (getDrawable() == null || getWidth() <= 0 || getHeight() <= 0) return;
            float dw = getDrawable().getIntrinsicWidth();
            float dh = getDrawable().getIntrinsicHeight();
            if (dw <= 0 || dh <= 0) return;

            baseScale = Math.min(getWidth() / dw, getHeight() / dh);
            currentScale = 1f;
            float dx = (getWidth() - dw * baseScale) * 0.5f;
            float dy = (getHeight() - dh * baseScale) * 0.5f;
            drawMatrix.reset();
            drawMatrix.postScale(baseScale, baseScale);
            drawMatrix.postTranslate(dx, dy);
            setImageMatrix(drawMatrix);
        }

        private void clampTranslation() {
            if (getDrawable() == null) return;
            drawMatrix.getValues(vals);
            float tx = vals[Matrix.MTRANS_X];
            float ty = vals[Matrix.MTRANS_Y];
            float contentW = getDrawable().getIntrinsicWidth() * vals[Matrix.MSCALE_X];
            float contentH = getDrawable().getIntrinsicHeight() * vals[Matrix.MSCALE_Y];
            float vw = getWidth();
            float vh = getHeight();

            float ntx = contentW <= vw ? (vw - contentW) * 0.5f : Math.min(0f, Math.max(vw - contentW, tx));
            float nty = contentH <= vh ? (vh - contentH) * 0.5f : Math.min(0f, Math.max(vh - contentH, ty));
            drawMatrix.postTranslate(ntx - tx, nty - ty);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            scaleDetector.onTouchEvent(event);
            gestureDetector.onTouchEvent(event);
            int act = event.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                lastX = event.getX();
                lastY = event.getY();
                dragging = true;
            } else if (act == MotionEvent.ACTION_MOVE && dragging && !scaleDetector.isInProgress() && currentScale > 1.02f) {
                drawMatrix.postTranslate(event.getX() - lastX, event.getY() - lastY);
                clampTranslation();
                setImageMatrix(drawMatrix);
                lastX = event.getX();
                lastY = event.getY();
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                dragging = false;
            }
            return true;
        }
    }
}
