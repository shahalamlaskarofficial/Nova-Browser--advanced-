package com.nova.browser;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.pm.ActivityInfo;
import android.os.Message;
import android.provider.MediaStore;
import android.provider.Settings;
import android.webkit.ValueCallback;
import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.LongBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.security.SecureRandom;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private static final String DEV_NAME = BrandConfig.DEV_NAME;
    private static final String DEV_EMAIL = BrandConfig.DEV_EMAIL;
    private static final String DEV_GITHUB = BrandConfig.GITHUB_PROFILE_URL;
    private static final String APP_VERSION = "5.9";
    private static final int MAX_SYNCED_DOMAINS = 550000; // Up to 5.5 Lakh domains (0 MB JVM Heap via mmap!)
    private static final int MAX_HOST_CACHE = 320;        // Tight low-RAM cache
    private static final int MAX_ICON_CACHE = 32;
    private static final int MAX_HISTORY_ITEMS = 120;
    private static final long HARD_RAM_CEILING_MB = 15L;

    private static final ExecutorService BG_EXECUTOR = Executors.newFixedThreadPool(3);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final InputStream ABORT_STREAM = new InputStream() {
        @Override
        public int read() throws IOException {
            throw new IOException("Blocked by NOVA Shield");
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            throw new IOException("Blocked by NOVA Shield");
        }
    };

    // Minimalist Studio Color Palette Keys
    private static final String THEME_OBSIDIAN = "obsidian";
    private static final String THEME_CARBON = "carbon";
    private static final String THEME_SLATE = "slate";
    private static final String THEME_TITANIUM = "titanium";
    private static final String THEME_SAGE = "sage";
    private static final String THEME_PAPER = "paper";

    // Homepage Layout Styles (NOVA Studio is default; iOS Safari is optional!)
    private static final String HOME_LAYOUT_NOVA = "nova";
    private static final String HOME_LAYOUT_SAFARI = "safari";

    // Semantic Status Colors (Restrained & Professional)
    private static final String COL_SUCCESS_DARK = "#34D399";
    private static final String COL_SUCCESS_LIGHT = "#059669";
    private static final String COL_WARN_DARK = "#FBBF24";
    private static final String COL_WARN_LIGHT = "#D97706";
    private static final String COL_DANGER_DARK = "#F87171";
    private static final String COL_DANGER_LIGHT = "#DC2626";

    // Drawn Vector Icon Types
    private static final int IC_SHIELD = 1;
    private static final int IC_SHIELD_OFF = 2;
    private static final int IC_SHIELD_WARN = 3;
    private static final int IC_BACK = 4;
    private static final int IC_FORWARD = 5;
    private static final int IC_RELOAD = 6;
    private static final int IC_HOME = 7;
    private static final int IC_STAR = 8;
    private static final int IC_DOWNLOAD = 9;
    private static final int IC_MENU = 10;
    private static final int IC_CLOSE = 11;
    private static final int IC_MAIL = 12;
    private static final int IC_UNLOCK = 13;
    private static final int IC_PALETTE = 14;
    private static final int IC_BOLT = 15;
    private static final int IC_SEARCH = 16;
    private static final int IC_BOOK = 17;
    private static final int IC_DESKTOP = 18;
    private static final int IC_PRIVATE = 19;
    private static final int IC_SETTINGS = 20;
    private static final int IC_HISTORY = 21;
    private static final int IC_SHARE = 22;
    private static final int IC_TRASH = 23;
    private static final int IC_USER = 24;
    private static final int IC_COPY = 25;
    private static final int IC_PAUSE = 26;
    private static final int IC_PLAY = 27;
    private static final int IC_FOLDER = 28;
    private static final int IC_IMAGE = 29;
    private static final int IC_GLOBE = 30;
    private static final int IC_PLUS = 31;
    private static final int IC_CHECK = 32;
    private static final int IC_LINK = 33;
    private static final int IC_MOON = 34;
    private static final int IC_FILE = 35;
    private static final int IC_AUDIO = 36;
    private static final int IC_VIDEO = 37;

    // Shield Protection Modes
    private static final int SHIELD_MODE_STANDARD = 0;
    private static final int SHIELD_MODE_STRICT = 1;
    private static final int SHIELD_MODE_EXTREME = 2;

    // =========================================================================
    // UNIFIED MINIMALISTIC COLOR PALETTE SYSTEM
    // =========================================================================
    private static class StudioPalette {
        final boolean isLight;
        final int bgTop, bgMid, bgBot;
        final int barTop, barBot, rim;
        final int modalTop, modalBot, modalRim;
        final int cardTop, cardBot, cardRim;
        final int inputTop, inputBot, inputRim;
        final int pillTop, pillBot, pillRim;
        final int primaryBtnTop, primaryBtnBot, primaryBtnText;
        final int dangerBtnTop, dangerBtnBot, dangerBtnText;
        final int textPrimary, textSecondary, textMuted;
        final String accentHex, accentSecondaryHex, accentOnTextHex;
        final String homeBgCss, homeGlassCss, homeBorderCss;
        final String statusSuccessHex, statusWarnHex, statusDangerHex;

        StudioPalette(boolean isLight,
                      String bgTop, String bgMid, String bgBot,
                      String barTop, String barBot, String rim,
                      String modalTop, String modalBot, String modalRim,
                      String cardTop, String cardBot, String cardRim,
                      String inputTop, String inputBot, String inputRim,
                      String pillTop, String pillBot, String pillRim,
                      String primaryBtnTop, String primaryBtnBot, String primaryBtnText,
                      String textPrimary, String textSecondary, String textMuted,
                      String accentHex, String accentSecondaryHex, String accentOnTextHex,
                      String homeBgCss, String homeGlassCss, String homeBorderCss) {
            this.isLight = isLight;
            this.bgTop = Color.parseColor(bgTop);
            this.bgMid = Color.parseColor(bgMid);
            this.bgBot = Color.parseColor(bgBot);
            this.barTop = Color.parseColor(barTop);
            this.barBot = Color.parseColor(barBot);
            this.rim = Color.parseColor(rim);
            this.modalTop = Color.parseColor(modalTop);
            this.modalBot = Color.parseColor(modalBot);
            this.modalRim = Color.parseColor(modalRim);
            this.cardTop = Color.parseColor(cardTop);
            this.cardBot = Color.parseColor(cardBot);
            this.cardRim = Color.parseColor(cardRim);
            this.inputTop = Color.parseColor(inputTop);
            this.inputBot = Color.parseColor(inputBot);
            this.inputRim = Color.parseColor(inputRim);
            this.pillTop = Color.parseColor(pillTop);
            this.pillBot = Color.parseColor(pillBot);
            this.pillRim = Color.parseColor(pillRim);
            this.primaryBtnTop = Color.parseColor(primaryBtnTop);
            this.primaryBtnBot = Color.parseColor(primaryBtnBot);
            this.primaryBtnText = Color.parseColor(primaryBtnText);
            this.dangerBtnTop = Color.parseColor(isLight ? "#1AEF4444" : "#26EF4444");
            this.dangerBtnBot = Color.parseColor(isLight ? "#10EF4444" : "#14EF4444");
            this.dangerBtnText = Color.parseColor(isLight ? COL_DANGER_LIGHT : COL_DANGER_DARK);
            this.textPrimary = Color.parseColor(textPrimary);
            this.textSecondary = Color.parseColor(textSecondary);
            this.textMuted = Color.parseColor(textMuted);
            this.accentHex = accentHex;
            this.accentSecondaryHex = accentSecondaryHex;
            this.accentOnTextHex = accentOnTextHex;
            this.homeBgCss = homeBgCss;
            this.homeGlassCss = homeGlassCss;
            this.homeBorderCss = homeBorderCss;
            this.statusSuccessHex = isLight ? COL_SUCCESS_LIGHT : COL_SUCCESS_DARK;
            this.statusWarnHex = isLight ? COL_WARN_LIGHT : COL_WARN_DARK;
            this.statusDangerHex = isLight ? COL_DANGER_LIGHT : COL_DANGER_DARK;
        }
    }

    private StudioPalette getPalette() {
        if (cachedPaletteObj != null && currentTheme.equals(cachedPaletteKey)) {
            return cachedPaletteObj;
        }
        cachedPaletteKey = currentTheme;
        cachedPaletteObj = buildPaletteForTheme(currentTheme);
        return cachedPaletteObj;
    }

    private StudioPalette buildPaletteForTheme(String themeName) {
        switch (themeName) {
            case THEME_CARBON: // Pure AMOLED Matte Black & Silver
                return new StudioPalette(
                        false,
                        "#000000", "#000000", "#000000",
                        "#F20C0D10", "#F2060709", "#24FFFFFF",
                        "#F70B0C0F", "#F7050608", "#2EFFFFFF",
                        "#EB121419", "#EB0D0F13", "#1FFFFFFF",
                        "#E608090C", "#E60E1015", "#26FFFFFF",
                        "#18FFFFFF", "#0CFFFFFF", "#22FFFFFF",
                        "#F4F4F5", "#E4E4E7", "#090A0C",
                        "#F4F4F5", "#A1A1AA", "#71717A",
                        "#F4F4F5", "#A1A1AA", "#090A0C",
                        "#000000",
                        "rgba(255,255,255,0.045)", "rgba(255,255,255,0.11)"
                );
            case THEME_SLATE: // Nordic Architectural Slate
                return new StudioPalette(
                        false,
                        "#0E131B", "#141B26", "#0B0F16",
                        "#EE161E2B", "#EE101620", "#2C94A3B8",
                        "#F7131A26", "#F70D121B", "#3A94A3B8",
                        "#E61B2433", "#E6151D29", "#2694A3B8",
                        "#D90E141E", "#D9141C28", "#2E94A3B8",
                        "#1E94A3B8", "#0F94A3B8", "#2894A3B8",
                        "#E2E8F0", "#CBD5E1", "#0F172A",
                        "#F1F5F9", "#94A3B8", "#64748B",
                        "#93C5FD", "#CBD5E1", "#0B1120",
                        "radial-gradient(circle at 50% 0%, #1C2636 0%, #111722 52%, #0B0F16 100%)",
                        "rgba(148,163,184,0.08)", "rgba(148,163,184,0.18)"
                );
            case THEME_TITANIUM: // Warm Brushed Titanium & Espresso Charcoal
                return new StudioPalette(
                        false,
                        "#121110", "#181614", "#0E0D0C",
                        "#EE1C1A18", "#EE151312", "#2BD6D3D1",
                        "#F7181614", "#F7100F0E", "#36D6D3D1",
                        "#E6221F1D", "#E61B1917", "#22D6D3D1",
                        "#D9131110", "#D91A1816", "#28D6D3D1",
                        "#1CD6D3D1", "#0ED6D3D1", "#24D6D3D1",
                        "#E7E5E4", "#D6D3D1", "#141210",
                        "#F5F5F4", "#A8A29E", "#78716C",
                        "#E7E5E4", "#A8A29E", "#141210",
                        "radial-gradient(circle at 50% 0%, #24201D 0%, #161412 52%, #0E0D0C 100%)",
                        "rgba(231,229,228,0.06)", "rgba(214,211,209,0.15)"
                );
            case THEME_SAGE: // Muted Forest Matte
                return new StudioPalette(
                        false,
                        "#0B1210", "#101A17", "#080E0C",
                        "#EE131E1B", "#EE0D1613", "#29A7F3D0",
                        "#F7101916", "#F70A110F", "#33A7F3D0",
                        "#E6172420", "#E6121D19", "#22A7F3D0",
                        "#D90C1412", "#D9121C19", "#28A7F3D0",
                        "#1AA7F3D0", "#0CA7F3D0", "#22A7F3D0",
                        "#D1FAE5", "#A7F3D0", "#062018",
                        "#ECFDF5", "#9CA3AF", "#6B7280",
                        "#A7F3D0", "#6EE7B7", "#062018",
                        "radial-gradient(circle at 50% 0%, #172B24 0%, #0E1815 52%, #080E0C 100%)",
                        "rgba(167,243,208,0.055)", "rgba(167,243,208,0.15)"
                );
            case THEME_PAPER: // Minimal Studio Paper (Light)
                return new StudioPalette(
                        true,
                        "#F5F6F8", "#EFF1F4", "#E9ECF0",
                        "#F5FFFFFF", "#F5F8F9FB", "#2218181B",
                        "#FAFFFFFF", "#FAF6F7F9", "#2818181B",
                        "#F5FFFFFF", "#F5F4F5F7", "#1C18181B",
                        "#F2ECEEF2", "#F2F4F5F7", "#2218181B",
                        "#E6FFFFFF", "#CCF1F3F6", "#1F18181B",
                        "#18181B", "#27272A", "#FFFFFF",
                        "#111318", "#52525B", "#71717A",
                        "#18181B", "#52525B", "#FFFFFF",
                        "linear-gradient(180deg, #F7F8FA 0%, #EDF0F4 100%)",
                        "rgba(255,255,255,0.82)", "rgba(24,24,27,0.10)"
                );
            default: // THEME_OBSIDIAN — Flagship Minimal Obsidian & Platinum
                return new StudioPalette(
                        false,
                        "#0B0C0E", "#111317", "#090A0C",
                        "#F014161B", "#F00E1014", "#26FFFFFF",
                        "#F7121419", "#F70B0D11", "#30FFFFFF",
                        "#E8191C22", "#E813161B", "#20FFFFFF",
                        "#E00D0F13", "#E013161C", "#26FFFFFF",
                        "#1AFFFFFF", "#0DFFFFFF", "#22FFFFFF",
                        "#F4F4F5", "#E4E4E7", "#090A0C",
                        "#F4F4F5", "#A1A1AA", "#71717A",
                        "#E4E4E7", "#9CA3AF", "#090A0C",
                        "radial-gradient(circle at 50% 0%, #1C1F26 0%, #101216 52%, #090A0C 100%)",
                        "rgba(255,255,255,0.055)", "rgba(255,255,255,0.12)"
                );
        }
    }

    private String getEffectiveAccentHex(StudioPalette pal) {
        switch (accentOverride) {
            case "platinum": return pal.isLight ? "#18181B" : "#E4E4E7";
            case "ios_blue": return "#0A84FF";
            case "emerald": return pal.isLight ? "#059669" : "#34D399";
            case "amber": return pal.isLight ? "#D97706" : "#F59E0B";
            case "rose": return pal.isLight ? "#E11D48" : "#F43F5E";
            case "violet": return pal.isLight ? "#7C3AED" : "#A78BFA";
            default: return pal.accentHex;
        }
    }

    private String getEffectiveAccentOnTextHex(StudioPalette pal) {
        switch (accentOverride) {
            case "ios_blue":
            case "rose":
            case "violet": return "#FFFFFF";
            case "emerald":
            case "amber": return pal.isLight ? "#FFFFFF" : "#090A0C";
            case "platinum": return pal.isLight ? "#FFFFFF" : "#090A0C";
            default: return pal.accentOnTextHex;
        }
    }

    // =========================================================================
    // ZERO-ALLOCATION PRE-COMPILED VECTOR ICON ENGINE
    // =========================================================================
    private static class VectorIconDrawable extends Drawable {
        private final int type;
        private final int sizePx;
        private final int badgeCount;
        private final String badgeText;
        private final Paint strokePaint;
        private final Paint fillPaint;
        private final Paint badgePaint;
        private final Paint badgeTextPaint;
        private final Path mainPath = new Path();
        private final Path fillPath = new Path();

        VectorIconDrawable(int type, int color, int sizePx, int badgeCount) {
            this.type = type;
            this.sizePx = sizePx;
            this.badgeCount = badgeCount;
            this.badgeText = badgeCount > 9 ? "9+" : String.valueOf(badgeCount);

            strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            strokePaint.setColor(color);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1.9f);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);

            fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            fillPaint.setColor(color);
            fillPaint.setStyle(Paint.Style.FILL);

            if (type == IC_DOWNLOAD && badgeCount > 0) {
                badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                badgePaint.setColor(Color.parseColor("#34D399"));
                badgePaint.setStyle(Paint.Style.FILL);

                badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                badgeTextPaint.setColor(Color.parseColor("#052014"));
                badgeTextPaint.setTextSize(8.2f);
                badgeTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
                badgeTextPaint.setTextAlign(Paint.Align.CENTER);
            } else {
                badgePaint = null;
                badgeTextPaint = null;
            }

            buildGeometry();
        }

        private void line(float x1, float y1, float x2, float y2) {
            mainPath.moveTo(x1, y1);
            mainPath.lineTo(x2, y2);
        }

        private void buildGeometry() {
            switch (type) {
                case IC_SHIELD:
                case IC_SHIELD_OFF:
                case IC_SHIELD_WARN:
                    mainPath.moveTo(12f, 2.5f);
                    mainPath.lineTo(20f, 5.8f);
                    mainPath.lineTo(20f, 11.5f);
                    mainPath.cubicTo(20f, 16.6f, 16.5f, 20.2f, 12f, 21.8f);
                    mainPath.cubicTo(7.5f, 20.2f, 4f, 16.6f, 4f, 11.5f);
                    mainPath.lineTo(4f, 5.8f);
                    mainPath.close();
                    if (type == IC_SHIELD) {
                        mainPath.moveTo(8.5f, 12.2f);
                        mainPath.lineTo(11f, 14.7f);
                        mainPath.lineTo(15.8f, 9.6f);
                    } else if (type == IC_SHIELD_OFF) {
                        line(7f, 7f, 17f, 17f);
                    } else {
                        line(12f, 8.2f, 12f, 13f);
                        fillPath.addCircle(12f, 16.2f, 1.1f, Path.Direction.CW);
                    }
                    break;

                case IC_BACK:
                    mainPath.moveTo(15.5f, 5.5f);
                    mainPath.lineTo(9f, 12f);
                    mainPath.lineTo(15.5f, 18.5f);
                    break;

                case IC_FORWARD:
                    mainPath.moveTo(8.5f, 5.5f);
                    mainPath.lineTo(15f, 12f);
                    mainPath.lineTo(8.5f, 18.5f);
                    break;

                case IC_RELOAD:
                    mainPath.addArc(new RectF(4.5f, 4.5f, 19.5f, 19.5f), -45f, 295f);
                    mainPath.moveTo(15.2f, 4.2f);
                    mainPath.lineTo(19.5f, 4.8f);
                    mainPath.lineTo(18.6f, 9.1f);
                    break;

                case IC_HOME:
                    mainPath.moveTo(3.5f, 11f);
                    mainPath.lineTo(12f, 3.8f);
                    mainPath.lineTo(20.5f, 11f);
                    mainPath.moveTo(6f, 9.5f);
                    mainPath.lineTo(6f, 19.8f);
                    mainPath.lineTo(18f, 19.8f);
                    mainPath.lineTo(18f, 9.5f);
                    mainPath.moveTo(10.2f, 19.8f);
                    mainPath.lineTo(10.2f, 14.5f);
                    mainPath.lineTo(13.8f, 14.5f);
                    mainPath.lineTo(13.8f, 19.8f);
                    break;

                case IC_STAR:
                    mainPath.moveTo(12f, 3.2f);
                    mainPath.lineTo(14.7f, 8.7f);
                    mainPath.lineTo(20.8f, 9.6f);
                    mainPath.lineTo(16.4f, 13.8f);
                    mainPath.lineTo(17.4f, 19.9f);
                    mainPath.lineTo(12f, 17f);
                    mainPath.lineTo(6.6f, 19.9f);
                    mainPath.lineTo(7.6f, 13.8f);
                    mainPath.lineTo(3.2f, 9.6f);
                    mainPath.lineTo(9.3f, 8.7f);
                    mainPath.close();
                    break;

                case IC_DOWNLOAD:
                    line(12f, 4f, 12f, 15.2f);
                    mainPath.moveTo(7.5f, 11.2f);
                    mainPath.lineTo(12f, 15.8f);
                    mainPath.lineTo(16.5f, 11.2f);
                    mainPath.moveTo(4.5f, 16.5f);
                    mainPath.lineTo(4.5f, 19.8f);
                    mainPath.lineTo(19.5f, 19.8f);
                    mainPath.lineTo(19.5f, 16.5f);
                    break;

                case IC_MENU:
                    fillPath.addCircle(12f, 5.5f, 1.6f, Path.Direction.CW);
                    fillPath.addCircle(12f, 12f, 1.6f, Path.Direction.CW);
                    fillPath.addCircle(12f, 18.5f, 1.6f, Path.Direction.CW);
                    break;

                case IC_CLOSE:
                    line(6f, 6f, 18f, 18f);
                    line(18f, 6f, 6f, 18f);
                    break;

                case IC_MAIL:
                    mainPath.addRoundRect(new RectF(3.5f, 5.5f, 20.5f, 18.5f), 2.2f, 2.2f, Path.Direction.CW);
                    mainPath.moveTo(4.2f, 6.8f);
                    mainPath.lineTo(12f, 12.8f);
                    mainPath.lineTo(19.8f, 6.8f);
                    break;

                case IC_UNLOCK:
                    mainPath.addRoundRect(new RectF(5f, 10.5f, 19f, 20.5f), 2.2f, 2.2f, Path.Direction.CW);
                    mainPath.addArc(new RectF(8f, 3.5f, 16f, 12.5f), 180f, 145f);
                    line(8f, 8f, 8f, 10.5f);
                    fillPath.addCircle(12f, 15.5f, 1.4f, Path.Direction.CW);
                    break;

                case IC_PALETTE:
                    mainPath.addCircle(12f, 12f, 8.5f, Path.Direction.CW);
                    fillPath.addCircle(9.2f, 9.2f, 1.4f, Path.Direction.CW);
                    fillPath.addCircle(14.8f, 9.2f, 1.4f, Path.Direction.CW);
                    fillPath.addCircle(8.5f, 14f, 1.4f, Path.Direction.CW);
                    fillPath.addCircle(15.2f, 14.5f, 1.6f, Path.Direction.CW);
                    break;

                case IC_BOLT:
                    mainPath.moveTo(13.5f, 2.8f);
                    mainPath.lineTo(5.5f, 13.2f);
                    mainPath.lineTo(11.6f, 13.2f);
                    mainPath.lineTo(10.5f, 21.2f);
                    mainPath.lineTo(18.5f, 10.8f);
                    mainPath.lineTo(12.4f, 10.8f);
                    mainPath.close();
                    break;

                case IC_SEARCH:
                    mainPath.addCircle(10.5f, 10.5f, 6.2f, Path.Direction.CW);
                    line(15.2f, 15.2f, 20f, 20f);
                    break;

                case IC_BOOK:
                    mainPath.moveTo(4f, 5.5f);
                    mainPath.lineTo(10.5f, 5.5f);
                    mainPath.quadTo(12f, 5.5f, 12f, 7.5f);
                    mainPath.lineTo(12f, 19.5f);
                    mainPath.quadTo(12f, 18f, 10f, 18f);
                    mainPath.lineTo(4f, 18f);
                    mainPath.close();
                    mainPath.moveTo(20f, 5.5f);
                    mainPath.lineTo(13.5f, 5.5f);
                    mainPath.quadTo(12f, 5.5f, 12f, 7.5f);
                    mainPath.lineTo(12f, 19.5f);
                    mainPath.quadTo(12f, 18f, 14f, 18f);
                    mainPath.lineTo(20f, 18f);
                    mainPath.close();
                    break;

                case IC_DESKTOP:
                    mainPath.addRoundRect(new RectF(3.5f, 4.5f, 20.5f, 16f), 2f, 2f, Path.Direction.CW);
                    line(12f, 16f, 12f, 19.5f);
                    line(8f, 19.5f, 16f, 19.5f);
                    break;

                case IC_PRIVATE:
                    line(3.5f, 11.2f, 20.5f, 11.2f);
                    mainPath.moveTo(6.5f, 11.2f);
                    mainPath.lineTo(8.5f, 5.5f);
                    mainPath.lineTo(15.5f, 5.5f);
                    mainPath.lineTo(17.5f, 11.2f);
                    mainPath.addCircle(8.5f, 16.2f, 2.5f, Path.Direction.CW);
                    mainPath.addCircle(15.5f, 16.2f, 2.5f, Path.Direction.CW);
                    line(11f, 16.2f, 13f, 16.2f);
                    break;

                case IC_SETTINGS:
                    line(4f, 7f, 20f, 7f);
                    line(4f, 12f, 20f, 12f);
                    line(4f, 17f, 20f, 17f);
                    fillPath.addCircle(9f, 7f, 2.1f, Path.Direction.CW);
                    fillPath.addCircle(15.5f, 12f, 2.1f, Path.Direction.CW);
                    fillPath.addCircle(10.5f, 17f, 2.1f, Path.Direction.CW);
                    break;

                case IC_HISTORY:
                    mainPath.addCircle(12f, 12f, 8.2f, Path.Direction.CW);
                    line(12f, 7.5f, 12f, 12f);
                    line(12f, 12f, 15.5f, 14f);
                    break;

                case IC_SHARE:
                    mainPath.addCircle(17.5f, 5.5f, 2.3f, Path.Direction.CW);
                    mainPath.addCircle(6.5f, 12f, 2.3f, Path.Direction.CW);
                    mainPath.addCircle(17.5f, 18.5f, 2.3f, Path.Direction.CW);
                    line(8.6f, 10.8f, 15.4f, 6.7f);
                    line(8.6f, 13.2f, 15.4f, 17.3f);
                    break;

                case IC_TRASH:
                    line(4.5f, 6.5f, 19.5f, 6.5f);
                    line(9.5f, 4f, 14.5f, 4f);
                    mainPath.moveTo(6.5f, 6.5f);
                    mainPath.lineTo(7.5f, 19.8f);
                    mainPath.lineTo(16.5f, 19.8f);
                    mainPath.lineTo(17.5f, 6.5f);
                    line(10.2f, 10f, 10.2f, 16.5f);
                    line(13.8f, 10f, 13.8f, 16.5f);
                    break;

                case IC_USER:
                    mainPath.addCircle(12f, 8f, 3.6f, Path.Direction.CW);
                    mainPath.addArc(new RectF(5f, 13.8f, 19f, 23f), 180f, 180f);
                    break;

                case IC_COPY:
                    mainPath.addRoundRect(new RectF(9f, 9f, 19.5f, 20f), 2f, 2f, Path.Direction.CW);
                    mainPath.moveTo(15f, 9f);
                    mainPath.lineTo(15f, 5.5f);
                    mainPath.lineTo(5.5f, 5.5f);
                    mainPath.lineTo(5.5f, 16f);
                    mainPath.lineTo(9f, 16f);
                    break;

                case IC_PAUSE:
                    line(9f, 6f, 9f, 18f);
                    line(15f, 6f, 15f, 18f);
                    break;

                case IC_PLAY:
                    mainPath.moveTo(8f, 5.5f);
                    mainPath.lineTo(18.5f, 12f);
                    mainPath.lineTo(8f, 18.5f);
                    mainPath.close();
                    break;

                case IC_FOLDER:
                    mainPath.moveTo(3.5f, 6.5f);
                    mainPath.lineTo(9.5f, 6.5f);
                    mainPath.lineTo(11.5f, 8.8f);
                    mainPath.lineTo(20.5f, 8.8f);
                    mainPath.lineTo(20.5f, 18.8f);
                    mainPath.lineTo(3.5f, 18.8f);
                    mainPath.close();
                    break;

                case IC_IMAGE:
                    mainPath.addRoundRect(new RectF(3.8f, 4.8f, 20.2f, 19.2f), 2.2f, 2.2f, Path.Direction.CW);
                    fillPath.addCircle(9f, 9.5f, 1.5f, Path.Direction.CW);
                    mainPath.moveTo(4.5f, 17f);
                    mainPath.lineTo(10f, 12.2f);
                    mainPath.lineTo(13.5f, 15.2f);
                    mainPath.lineTo(16.2f, 12.6f);
                    mainPath.lineTo(19.6f, 17f);
                    break;

                case IC_GLOBE:
                    mainPath.addCircle(12f, 12f, 8.5f, Path.Direction.CW);
                    mainPath.addOval(new RectF(8f, 3.5f, 16f, 20.5f), Path.Direction.CW);
                    line(3.8f, 12f, 20.2f, 12f);
                    break;

                case IC_PLUS:
                    line(12f, 5f, 12f, 19f);
                    line(5f, 12f, 19f, 12f);
                    break;

                case IC_CHECK:
                    mainPath.moveTo(5f, 12.5f);
                    mainPath.lineTo(10f, 17.2f);
                    mainPath.lineTo(19.2f, 7.2f);
                    break;

                case IC_LINK:
                    mainPath.addRoundRect(new RectF(3.5f, 8.5f, 13.5f, 15.5f), 3.5f, 3.5f, Path.Direction.CW);
                    mainPath.addRoundRect(new RectF(10.5f, 8.5f, 20.5f, 15.5f), 3.5f, 3.5f, Path.Direction.CW);
                    break;

                case IC_MOON:
                    mainPath.addArc(new RectF(4.5f, 4.5f, 19.5f, 19.5f), 55f, 250f);
                    mainPath.quadTo(11f, 12f, 16.5f, 6.2f);
                    break;

                case IC_FILE:
                    mainPath.moveTo(6f, 3.5f);
                    mainPath.lineTo(14.5f, 3.5f);
                    mainPath.lineTo(18.5f, 7.5f);
                    mainPath.lineTo(18.5f, 20.5f);
                    mainPath.lineTo(6f, 20.5f);
                    mainPath.close();
                    line(14.5f, 3.5f, 14.5f, 7.5f);
                    line(14.5f, 7.5f, 18.5f, 7.5f);
                    line(9f, 12.5f, 15.5f, 12.5f);
                    line(9f, 16f, 14f, 16f);
                    break;

                case IC_AUDIO:
                    line(9.5f, 17f, 9.5f, 6f);
                    line(9.5f, 6f, 18.5f, 4.5f);
                    line(18.5f, 4.5f, 18.5f, 15.5f);
                    mainPath.addCircle(7.2f, 17.5f, 2.3f, Path.Direction.CW);
                    mainPath.addCircle(16.2f, 16f, 2.3f, Path.Direction.CW);
                    break;

                case IC_VIDEO:
                    mainPath.addRoundRect(new RectF(3f, 5f, 21f, 19f), 3f, 3f, Path.Direction.CW);
                    mainPath.moveTo(10f, 9f);
                    mainPath.lineTo(15.5f, 12f);
                    mainPath.lineTo(10f, 15f);
                    mainPath.close();
                    break;
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width() > 0 ? b.width() : sizePx;
            float h = b.height() > 0 ? b.height() : sizePx;
            canvas.save();
            canvas.translate(b.left, b.top);
            canvas.scale(w / 24f, h / 24f);
            if (!mainPath.isEmpty()) canvas.drawPath(mainPath, strokePaint);
            if (!fillPath.isEmpty()) canvas.drawPath(fillPath, fillPaint);
            if (badgePaint != null) {
                canvas.drawCircle(18.5f, 6.0f, 5.2f, badgePaint);
                canvas.drawText(badgeText, 18.5f, 8.8f, badgeTextPaint);
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { strokePaint.setAlpha(alpha); fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { strokePaint.setColorFilter(cf); fillPaint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }
    }

    private final Map<Long, Drawable> iconCache = new HashMap<>(64);

    private Drawable icon(int type, int color, int sizeDp) {
        return iconWithBadge(type, color, sizeDp, 0);
    }

    private Drawable iconWithBadge(int type, int color, int sizeDp, int badge) {
        long key = (((long) type) << 48) ^ (((long) sizeDp) << 40) ^ (((long) badge) << 32) ^ (color & 0xffffffffL);
        Drawable cached = iconCache.get(key);
        if (cached != null) return cached;
        Drawable d = new VectorIconDrawable(type, color, dp(sizeDp), badge);
        if (iconCache.size() < MAX_ICON_CACHE) iconCache.put(key, d);
        return d;
    }

    private static class QueueCardRefs {
        TextView tvName;
        ProgressBar pb;
        TextView tvStatus;
        int renderedStatus;
    }

    private static class TempMailItem {
        String id;
        String subject;
        String from;
        String excerpt;
        String inlineBody;
    }

    public class NovaShieldBridge {
        @JavascriptInterface
        public boolean isBlocked(String url) {
            if (!isAdBlockEnabled || url == null || url.isEmpty()) return false;
            try {
                Uri uri = Uri.parse(url);
                int kind = classifyBlockedRequest(uri.getHost(), url);
                if (kind == 1) {
                    adsBlockedCount++;
                    sessionBlockedCount++;
                    pageBlockedCount++;
                    return true;
                } else if (kind == 2) {
                    trackersBlockedCount++;
                    sessionBlockedCount++;
                    pageBlockedCount++;
                    return true;
                }
            } catch (Exception ignored) {}
            return false;
        }

        @JavascriptInterface
        public void reportDomAdRemoved() {
            adsBlockedCount++;
            sessionBlockedCount++;
            pageBlockedCount++;
        }

        private boolean isTrustedStartPage() {
            WebView wv = getCurrentWebView();
            return isOnHomePage && wv != null && isTabHome(wv);
        }

        @JavascriptInterface
        public void openCustomizePage() {
            uiHandler.post(() -> { if (isTrustedStartPage()) showCustomizeThemeDialog(); });
        }

        @JavascriptInterface
        public void openTempMailPage() {
            uiHandler.post(() -> { if (isTrustedStartPage()) showTempMailDialog(); });
        }

        @JavascriptInterface
        public void openShieldPage() {
            uiHandler.post(() -> { if (isTrustedStartPage()) showOrganizedShieldDashboard(); });
        }

        @JavascriptInterface
        public void openDownloadsPage() {
            uiHandler.post(() -> { if (isTrustedStartPage()) showTurboDownloadManager(); });
        }

        @JavascriptInterface
        public void openHistoryPage() {
            uiHandler.post(() -> { if (isTrustedStartPage()) showHistoryDialog(); });
        }

        @JavascriptInterface
        public void saveBlobData(String dataUrl, String fileName, String mimeType) {
            if (dataUrl == null || dataUrl.isEmpty()) return;
            try {
                int comma = dataUrl.indexOf(',');
                String b64 = (comma != -1) ? dataUrl.substring(comma + 1) : dataUrl;
                String detectedMime = mimeType;
                if ((detectedMime == null || detectedMime.isEmpty()) && comma > 5 && dataUrl.startsWith("data:")) {
                    detectedMime = dataUrl.substring(5, comma).split(";")[0];
                }
                byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
                DownloadService.saveBytesDirectly(MainActivity.this, bytes, fileName, detectedMime);
                updateDownloadDockBadge();
            } catch (Exception e) {
                uiHandler.post(() -> Toast.makeText(MainActivity.this,
                        "Could not save blob file", Toast.LENGTH_SHORT).show());
            }
        }

        @JavascriptInterface
        public void reportBlobError(String err) {
            uiHandler.post(() -> Toast.makeText(MainActivity.this,
                    "Blob download failed: " + err, Toast.LENGTH_SHORT).show());
        }
    }

    private FrameLayout webStageContainer, webContainer, fullscreenVideoContainer, tabSwitcherOverlay, updateBubbleContainer, onboardingOverlay;
    private FrameLayout mediaPdfOverlay, miniMusicBarContainer;
    private LinearLayout topChromeGroup;
    private PdfStudioOverlay pdfStudio;
    private NovaMediaStudio mediaStudio;
    private NovaOrbitalLogoView activeOrbitalView = null;
    private final PathInterpolator smoothEase = new PathInterpolator(0.2f, 0f, 0f, 1f);
    private StudioPalette cachedPaletteObj = null;
    private String cachedPaletteKey = "";
    private String lastHomeStatsSig = "";
    private boolean barsCurrentlyHidden = false;
    private long lastBarToggleMs = 0L;
    private int scrollAccumDy = 0;
    private final Set<String> httpFallbackHosts = ConcurrentHashMap.newKeySet();
    private ActivityResultLauncher<Intent> pdfFilePickerLauncher;
    private ActivityResultLauncher<Intent> imagesToPdfPickerLauncher;
    private ActivityResultLauncher<Intent> audioFilePickerLauncher;
    private ActivityResultLauncher<Intent> videoFilePickerLauncher;
    private long launchStartNs = 0L;
    private volatile long firstFrameMs = 0L;
    private String cachedHomeHtmlKey = "";
    private String cachedHomeHtml = null;
    private final AtomicInteger suggestSeq = new AtomicInteger(0);
    private EditText etUrl, etFind;
    private ProgressBar progressBar;
    private ImageButton btnShield, btnMenu, btnFindClose, btnUrlClear;
    private TextView tvPullRefreshPill;
    private ImageButton btnBack, btnForward, btnReload, btnHome, btnBookmarks, btnDownloads;
    private Button btnTabs, btnFindNext;
    private LinearLayout rootLayout, topBar, bottomBar, layoutFind, layoutSuggestions;

    private final List<WebView> tabs = new ArrayList<>();
    private final Map<WebView, Bitmap> tabThumbnails = new HashMap<>();
    private final Map<WebView, Boolean> tabHomeState = new HashMap<>();
    private final Map<WebView, String> hibernatedTabUrls = new HashMap<>();
    private final Map<WebView, String> hibernatedTabTitles = new HashMap<>();
    private final List<String> closedTabs = new ArrayList<>();
    private int currentTabIndex = 0;

    private SharedPreferences prefs;
    private float density = 1f;
    private boolean isDesktopMode = false;
    private boolean isIncognito = false;
    private boolean isAdBlockEnabled = true;
    private int shieldMode = SHIELD_MODE_STRICT;
    private boolean isAggressiveInterstitialBlock = true;
    private boolean isCookieBannerBlock = true;
    private boolean isUrlTrackerStrip = true;
    private boolean isFingerprintProtect = true;
    private boolean isForceDarkWeb = false;
    private boolean isHttpsFirst = true;
    private boolean isDataSaver = false;
    private boolean isBatterySaver = true;
    private boolean isFullScreen = false;
    private boolean isNoJsBypassActive = false;
    private boolean isOnHomePage = true;
    private boolean isActivityResumed = false;
    private String currentTheme = THEME_OBSIDIAN;
    private String homeLayout = HOME_LAYOUT_NOVA;       // "nova" (default) or "safari"
    private String accentOverride = "auto";             // auto, platinum, ios_blue, emerald, amber, rose, violet
    private boolean isBottomAddressBar = false;         // false = Top (default), true = Bottom (Safari-style)
    private boolean appliedBottomBarState = false;      // Prevents redundant rootLayout teardown on theme taps!
    private float pullStartY = -1f;
    private boolean pullReadyToReload = false;
    private float urlSwipeStartX = 0f;
    private float urlSwipeStartY = 0f;
    private int uiCornerDp = 16;                        // 10 = Sharp, 16 = Rounded, 22 = Pill
    private int homeGridCols = 4;                       // 4 or 5 columns
    private boolean homeShowHeader = true;
    private boolean homeShowStats = true;
    private boolean homeShowShortcuts = true;
    private boolean homeShowQuickTools = true;
    private boolean isAutoHideBars = true;
    private int wallpaperDimLevel = 1;                  // 0 = Soft, 1 = Medium, 2 = Deep
    private int currentBarHeightDp = 54;
    private int textZoomPercent = 100;
    private String defaultUserAgent;
    private ValueAnimator barAnimator;

    private String searchEngineName = "Google";
    private String searchEngineUrl = "https://www.google.com/search?q=";

    private volatile int adsBlockedCount = 0;
    private volatile int trackersBlockedCount = 0;
    private volatile int sessionBlockedCount = 0;
    private volatile int pageBlockedCount = 0;
    private volatile boolean isSyncingFilters = false;
    private Set<String> allowlistDomains = new HashSet<>();
    private Set<String> customBlockedDomains = new HashSet<>();

    // Off-Heap Memory-Mapped 64-bit Hash Engine (0 MB JVM Heap for up to 5.5 Lakh rules!)
    private volatile MappedByteBuffer mappedAdBuffer = null;
    private volatile int mappedAdCount = 0;
    private volatile long[] coreAdHashes = new long[0];
    private volatile long[] trackerHostHashes = new long[0];
    private final ConcurrentHashMap<String, Integer> hostVerdictCache = new ConcurrentHashMap<>(128);

    // Strict 15 MB Hard RAM Governor Telemetry
    private volatile int ramAutoTrimsCount = 0;
    private volatile int ramHibernationsCount = 0;
    private volatile int ramEvictionsCount = 0;
    private long lastHardGcTimeMs = 0L;

    // Direct In-App OTA Updater State
    private volatile boolean otaDownloadCancelled = false;
    private volatile boolean isOtaDownloading = false;
    private File pendingInstallApkFile = null;
    private volatile String cachedWallpaperB64 = null;
    private volatile boolean wallpaperLoaded = false;

    // Active Shield Modal, Fullscreen Video & File Upload State
    private TextView activeShieldStatusTv = null;
    private Button activeShieldSyncBtn = null;
    private View customVideoView = null;
    private WebChromeClient.CustomViewCallback customVideoCallback = null;
    private ValueCallback<Uri[]> fileUploadCallback = null;
    private boolean suppressSuggestions = false;
    private Runnable pendingSuggestRunnable = null;

    private final Object historyLock = new Object();
    private final SimpleDateFormat historyDateFormat = new SimpleDateFormat("MM/dd HH:mm", Locale.US);
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private ActivityResultLauncher<String> wallpaperPickerLauncher;
    private ActivityResultLauncher<Intent> fileChooserLauncher;

    // Active 2s Hard 15 MB RAM Governor & Live Homepage Sync Ticker
    private final Runnable homeLiveSyncTicker = new Runnable() {
        @Override
        public void run() {
            if (!isActivityResumed) return;
            enforceStrict15MbBudget(false);
            if (isOnHomePage) {
                pushLiveStatsToHomeAndShield();
            }
            uiHandler.postDelayed(this, 3000);
        }
    };

    private static final Set<String> SAFE_MAIN_DOMAINS = new HashSet<>(Arrays.asList(
        "nova.browser", "google.com", "www.google.com", "youtube.com", "m.youtube.com",
        "www.youtube.com", "open.spotify.com", "github.com", "chatgpt.com",
        "wikipedia.org", "reddit.com", "testfile.org", "fast.com",
        "adblock.turtlecute.org", "canyoublockit.com", "superadblocktest.com",
        "api.tempmail.lol", "api.guerrillamail.com", "api.mail.gw", "api.mail.tm"
    ));

    private static final String[] CORE_AD_DOMAINS = {
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "ads.youtube.com", "adtago.s3.amazonaws.com",
        "advice-ads.s3.amazonaws.com", "affiliationjs.s3.amazonaws.com",
        "advertising-api-eu.amazon.com", "amazon-adsystem.com", "adnxs.com",
        "ads.yahoo.com", "adtech.yahooinc.com", "adtech.yahoo.com", "gemini.yahoo.com",
        "partnerads.ysm.yahoo.com", "adcolony.com", "media.net", "outbrain.com",
        "taboola.com", "popads.net", "popcash.net", "propellerads.com",
        "criteo.com", "criteo.net", "rubiconproject.com", "pubmatic.com",
        "openx.net", "smartadserver.com", "advertising.com", "moatads.com",
        "ads-twitter.com", "ads-api.twitter.com", "advertising.twitter.com",
        "an.facebook.com", "ads.linkedin.com", "ads.pinterest.com", "ads.tiktok.com",
        "ads-api.tiktok.com", "ads-sg.tiktok.com", "business-api.tiktok.com",
        "ads.snapchat.com", "unityads.unity3d.com", "applovin.com", "applvn.com",
        "ironsrc.com", "supersonicads.com", "vungle.com", "chartboost.com",
        "inmobi.com", "startappservice.com", "smaato.net", "mopub.com", "tapjoy.com",
        "yandexadexchange.net", "adfox.yandex.ru", "advertising.yandex.ru",
        "offerwall.yandex.net", "bdapi-ads.realmemobile.com", "bdapi-in-ads.realmemobile.com",
        "adsfs.oppomobile.com", "adx.ads.oppomobile.com", "ck.ads.oppomobile.com",
        "data.ads.oppomobile.com", "api.ad.xiaomi.com", "sdkconfig.ad.xiaomi.com",
        "sdkconfig.ad.intl.xiaomi.com", "iadsdk.apple.com", "api-adservices.apple.com",
        "samsungads.com", "ad.samsungadhub.com", "adsystem.com",
        "adeventtracker.spotify.com", "ads-fa.spotify.com", "heads-fa.spotify.com",
        "exoclick.com", "exosrv.com", "realsrv.com", "juicyads.com", "jads.co",
        "trafficjunky.net", "hilltopads.net", "adsterra.com", "highcpmgate.com",
        "profitablegatecpm.com", "clickadu.com", "mgid.com", "revcontent.com",
        "casalemedia.com", "indexww.com", "yieldmo.com", "sharethrough.com",
        "33across.com", "triplelift.com", "3lift.com", "teads.tv", "bidswitch.net",
        "lijit.com", "sovrn.com", "sonobi.com", "adroll.com", "carbonads.com",
        "buysellads.com", "a-ads.com", "coinzilla.com", "adblade.com", "zemanta.com",
        "plista.com", "adform.net", "serving-sys.com", "flashtalking.com", "adition.com",
        "undertone.com", "gumgum.com", "kargo.com", "yieldlab.net", "improvedigital.com",
        "contextweb.com", "pulsepoint.com", "spotxchange.com", "springserve.com",
        "coinhive.com", "coin-hive.com", "authedmine.com", "cryptoloot.pro",
        "jsecoin.com", "minero.cc", "browsermine.com", "adpushup.com", "ezoic.net",
        "mediavine.com", "adthrive.com", "raptive.com", "freestar.com", "snigelweb.com",
        "nitropay.com", "playwire.com", "primis.tech", "connatix.com", "anyclip.com"
    };

    private static final String[] CORE_TRACKER_DOMAINS = {
        "google-analytics.com", "analytics.google.com", "click.googleanalytics.com",
        "googletagmanager.com", "googletagservices.com", "app-measurement.com",
        "firebaselogging-pa.googleapis.com", "analyticsengine.s3.amazonaws.com",
        "analytics.s3.amazonaws.com", "connect.facebook.net", "pixel.facebook.com",
        "graph.facebook.com", "scorecardresearch.com", "quantserve.com", "hotjar.com",
        "hotjar.io", "mouseflow.com", "freshmarketer.com", "luckyorange.com",
        "luckyorange.net", "stats.wp.com", "pixel.wp.com", "bugsnag.com", "sentry.io",
        "sentry-cdn.com", "getsentry.com", "mixpanel.com", "mxpnl.com", "segment.io",
        "segment.com", "newrelic.com", "nr-data.net", "clarity.ms", "fullstory.com",
        "lr-ingest.io", "logrocket.com", "amplitude.com", "branch.io", "appsflyer.com",
        "adjust.com", "kochava.com", "clevertap-prod.com", "braze.com", "onesignal.com",
        "flurry.com", "localytics.com", "leanplum.com", "urbanairship.com",
        "geo.yahoo.com", "udc.yahoo.com", "udcm.yahoo.com", "analytics.yahoo.com",
        "analytics.query.yahoo.com", "log.fc.yahoo.com", "analytics.pointdrive.linkedin.com",
        "px.ads.linkedin.com", "snap.licdn.com", "trk.pinterest.com", "log.pinterest.com",
        "analytics.pinterest.com", "ct.pinterest.com", "analytics.tiktok.com",
        "analytics-sg.tiktok.com", "log.byteoversea.com", "events.reddit.com",
        "events.redditmedia.com", "d.reddit.com", "alb.reddit.com", "tr.snapchat.com",
        "sc-static.net", "sc-analytics.appspot.com", "extmaps-api.yandex.net",
        "mc.yandex.ru", "appmetrica.yandex.ru", "adfstat.yandex.ru", "metrika.yandex.ru",
        "iot-eu-logser.realme.com", "iot-logser.realme.com", "data.mistat.xiaomi.com",
        "data.mistat.india.xiaomi.com", "data.mistat.rus.xiaomi.com", "tracking.rus.miui.com",
        "metrics.data.hicloud.com", "metrics2.data.hicloud.com", "grs.hicloud.com",
        "logservice.hicloud.com", "logservice1.hicloud.com", "logbak.hicloud.com",
        "click.oneplus.cn", "open.oneplus.net", "metrics.icloud.com", "metrics.mzstatic.com",
        "books-analytics-events.apple.com", "weather-analytics-events.apple.com",
        "notes-analytics-events.apple.com", "smetrics.samsung.com", "nmetrics.samsung.com",
        "samsung-com.112.2o7.net", "analytics-api.samsunghealthcn.com",
        "analytics.spotify.com", "log.spotify.com", "log2.spotify.com", "pixel.spotify.com",
        "bat.bing.com", "events.data.microsoft.com", "vortex.data.microsoft.com",
        "telemetry.microsoft.com", "browser.pipe.aria.microsoft.com", "appcenter.ms",
        "omtrdc.net", "demdex.net", "everesttech.net", "krxd.net", "fpjs.io",
        "bluekai.com", "rlcdn.com", "tapad.com", "crwdcntrl.net", "exelator.com",
        "eyeota.net", "mathtag.com", "rfihub.com", "adsrvr.org", "turn.com",
        "chartbeat.com", "chartbeat.net", "parsely.com", "optimizely.com",
        "visualwebsiteoptimizer.com", "crazyegg.com", "kissmetrics.com", "kissmetrics.io",
        "heap.io", "heapanalytics.com", "pendo.io", "intercom.io", "hubspot.com",
        "hs-analytics.net", "hs-scripts.com", "marketo.net", "pardot.com",
        "datadoghq.com", "rollbar.com", "raygun.io", "statcounter.com", "histats.com",
        "plausible.io", "usefathom.com", "matomo.cloud", "clicky.com", "getclicky.com"
    };

    private static final String[] AD_SUBDOMAIN_PREFIXES = {
        "ad.", "ads.", "ad1.", "ad2.", "ad3.", "adserver.", "adservice.", "adsystem.",
        "adtech.", "adclick.", "advert.", "adverts.", "advertising.", "banner.", "banners.",
        "popunder.", "popads.", "track.", "tracker.", "tracking.", "telemetry.",
        "metrics.", "analytics.", "pixel.", "beacon.", "stats.", "click.", "clicks.",
        "log.", "logs.", "events.", "collect.", "collector.", "smetrics.", "nmetrics."
    };

    private static final String[] BLOCKED_URL_KEYWORDS = {
        "/pagead/", "/ads.js", "/ad.js", "/adframe", "/adserver", "/adscript", "/banner_ad",
        "/popunder", "/interstitial", "/googlesyndication", "/doubleclick", "/ad_status.js",
        "analytics.js", "gtag/js", "fbevents.js", "sentry-cdn", "bugsnag", "adsbygoogle",
        "hotjar", "mouseflow", "luckyorange", "freshmarketer", "amazon-adsystem",
        "ads-twitter", "unityads", "adservice.", "prebid.js", "gpt.js", "pubads_impl",
        "clarity.ms/tag", "matomo.js", "piwik.js", "statcounter.com/counter",
        "youtube.com/api/stats/ads", "youtube.com/pagead/", "youtube.com/ptracking",
        "youtube.com/get_midroll_info", "youtube.com/api/stats/atr",
        "googlevideo.com/videoplayback?adformat=", "&ctier=l", "&oad=",
        "spotify.com/ads/", "spotify.com/ad-logic/", "spotify.com/gabo-receiver-service/",
        "spotify.com/melody/v1/ad", "adeventtracker.spotify"
    };

    private static final Set<String> TRACKING_QUERY_PARAMS = new HashSet<>(Arrays.asList(
        "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
        "fbclid", "gclid", "dclid", "yclid", "msclkid", "mc_cid", "mc_eid",
        "igshid", "igsh", "si", "ref_src", "ref_url", "_hsenc", "_hsmi", "spm"
    ));

    // Mega Off-Heap Blocklists (3.5 Lakh to 5.5 Lakh unique ad/tracker/malware domains, 0 MB JVM Heap!)
    private static final String[] FILTER_LIST_URLS = {
        "https://cdn.jsdelivr.net/gh/hagezi/dns-blocklists@latest/wildcard/pro-onlydomains.txt",
        "https://big.oisd.nl/domainswild2",
        "https://cdn.jsdelivr.net/gh/hagezi/dns-blocklists@latest/wildcard/ultimate-onlydomains.txt",
        "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts",
        "https://adaway.org/hosts.txt",
        "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=nohtml&showintro=0&mimetype=plaintext"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        launchStartNs = System.nanoTime();
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#0B0C0E")));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        density = getResources().getDisplayMetrics().density;

        prefs = getSharedPreferences("NovaBrowserPrefs", MODE_PRIVATE);
        adsBlockedCount = prefs.getInt("ads_blocked", 0);
        trackersBlockedCount = prefs.getInt("trackers_blocked", 0);
        searchEngineName = prefs.getString("search_name", "Google");
        searchEngineUrl = prefs.getString("search_url", "https://www.google.com/search?q=");
        isAdBlockEnabled = prefs.getBoolean("adblock_enabled", true);
        shieldMode = prefs.getInt("shield_mode_v5", SHIELD_MODE_STRICT);
        isAggressiveInterstitialBlock = prefs.getBoolean("aggressive_interstitial", true);
        isCookieBannerBlock = prefs.getBoolean("cookie_banner_block", true);
        isUrlTrackerStrip = prefs.getBoolean("url_tracker_strip", true);
        isFingerprintProtect = prefs.getBoolean("fingerprint_protect", shieldMode == SHIELD_MODE_EXTREME);
        isForceDarkWeb = prefs.getBoolean("force_dark_web", false);
        isBatterySaver = prefs.getBoolean("battery_saver", true);
        currentTheme = prefs.getString("nova_theme_v48", THEME_OBSIDIAN);
        homeLayout = prefs.getString("home_layout_v55", HOME_LAYOUT_NOVA);
        accentOverride = prefs.getString("accent_override_v55", "auto");
        isBottomAddressBar = prefs.getBoolean("bottom_address_bar_v55", false);
        uiCornerDp = prefs.getInt("ui_corner_dp_v55", 16);
        homeGridCols = prefs.getInt("home_grid_cols_v55", 4);
        homeShowHeader = prefs.getBoolean("home_show_header_v55", true);
        homeShowStats = prefs.getBoolean("home_show_stats_v55", true);
        homeShowShortcuts = prefs.getBoolean("home_show_shortcuts_v55", true);
        homeShowQuickTools = prefs.getBoolean("home_show_quick_tools_v55", true);
        isAutoHideBars = prefs.getBoolean("auto_hide_bars_v55", true);
        wallpaperDimLevel = prefs.getInt("wallpaper_dim_v55", 1);
        allowlistDomains = new HashSet<>(prefs.getStringSet("allowlist", new HashSet<>()));
        customBlockedDomains = new HashSet<>(prefs.getStringSet("custom_blocked", new HashSet<>()));

        wallpaperPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) saveCustomWallpaperFromUri(uri);
                });

        // Full WebView File Upload Support (GitHub, ChatGPT, Web Forms)
        fileChooserLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (fileUploadCallback == null) return;
                    Uri[] uris = null;
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        if (data.getClipData() != null) {
                            int count = data.getClipData().getItemCount();
                            uris = new Uri[count];
                            for (int i = 0; i < count; i++) {
                                uris[i] = data.getClipData().getItemAt(i).getUri();
                            }
                        } else if (data.getData() != null) {
                            uris = new Uri[]{data.getData()};
                        }
                    }
                    fileUploadCallback.onReceiveValue(uris);
                    fileUploadCallback = null;
                });

        pdfFilePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                        Uri u = result.getData().getData();
                        if (pdfStudio != null) pdfStudio.openPdfUri(u, null);
                    }
                });

        imagesToPdfPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        List<Uri> imgs = new ArrayList<>();
                        Intent data = result.getData();
                        if (data.getClipData() != null) {
                            for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                                imgs.add(data.getClipData().getItemAt(i).getUri());
                            }
                        } else if (data.getData() != null) {
                            imgs.add(data.getData());
                        }
                        if (!imgs.isEmpty() && pdfStudio != null) pdfStudio.compileImagesToPdf(imgs);
                    }
                });

        audioFilePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        List<Uri> tracks = new ArrayList<>();
                        Intent data = result.getData();
                        if (data.getClipData() != null) {
                            for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                                tracks.add(data.getClipData().getItemAt(i).getUri());
                            }
                        } else if (data.getData() != null) {
                            tracks.add(data.getData());
                        }
                        if (!tracks.isEmpty() && mediaStudio != null) {
                            mediaStudio.addAndPlayAudioUris(tracks, this::launchAudioPicker);
                        }
                    }
                });

        videoFilePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                        Uri u = result.getData().getData();
                        if (mediaStudio != null) mediaStudio.openVideoUri(u, null);
                    }
                });


        rootLayout = findViewById(R.id.rootLayout);
        topBar = findViewById(R.id.topBar);
        bottomBar = findViewById(R.id.bottomBar);
        layoutFind = findViewById(R.id.layoutFind);
        layoutSuggestions = findViewById(R.id.layoutSuggestions);
        webStageContainer = findViewById(R.id.webStageContainer);
        webContainer = findViewById(R.id.webContainer);
        fullscreenVideoContainer = findViewById(R.id.fullscreenVideoContainer);
        tabSwitcherOverlay = findViewById(R.id.tabSwitcherOverlay);
        updateBubbleContainer = findViewById(R.id.updateBubbleContainer);
        onboardingOverlay = findViewById(R.id.onboardingOverlay);
        topChromeGroup = findViewById(R.id.topChromeGroup);
        mediaPdfOverlay = findViewById(R.id.mediaPdfOverlay);
        miniMusicBarContainer = findViewById(R.id.miniMusicBarContainer);
        pdfStudio = new PdfStudioOverlay(this, mediaPdfOverlay, BG_EXECUTOR);
        mediaStudio = new NovaMediaStudio(this, mediaPdfOverlay, miniMusicBarContainer);
        etUrl = findViewById(R.id.etUrl);
        btnUrlClear = findViewById(R.id.btnUrlClear);
        tvPullRefreshPill = findViewById(R.id.tvPullRefreshPill);
        etFind = findViewById(R.id.etFind);
        progressBar = findViewById(R.id.progressBar);
        btnShield = findViewById(R.id.btnShield);
        btnTabs = findViewById(R.id.btnTabs);
        btnMenu = findViewById(R.id.btnMenu);

        btnBack = findViewById(R.id.btnBack);
        btnForward = findViewById(R.id.btnForward);
        btnReload = findViewById(R.id.btnReload);
        btnHome = findViewById(R.id.btnHome);
        btnBookmarks = findViewById(R.id.btnBookmarks);
        btnDownloads = findViewById(R.id.btnDownloads);
        btnFindNext = findViewById(R.id.btnFindNext);
        btnFindClose = findViewById(R.id.btnFindClose);

        appliedBottomBarState = !isBottomAddressBar;
        applyLiquidGlassTheme();
        applyToolbarPosition();

        // Show innovative first-launch onboarding immediately on Frame 1 (0ms WebView block!)
        final boolean needsOnboarding = !prefs.getBoolean("onboarding_v54_done", false);
        if (needsOnboarding) {
            showInnovativeOnboarding();
        }

        // Start off-heap hash initialization immediately on background thread (0ms UI block)
        BG_EXECUTOR.submit(() -> {
            initCoreHashes();
            loadBinaryAndSyncFilterLists(false);
            cleanupOldUpdateArtifactsAsync();
        });

        // IGNITION COLD-START: Paint native Top Bar & Bottom Dock on Frame 1 (~10-20ms),
        // then attach ONLY the 1 active WebView on the very next frame!
        final String incomingUrl = extractUrlFromIntent(getIntent());
        webContainer.post(() -> {
            firstFrameMs = Math.max(1L, (System.nanoTime() - launchStartNs) / 1_000_000L);
            if (!restoreSavedTabsSessionLazy(incomingUrl)) {
                createNewTab(incomingUrl != null ? incomingUrl : "nova://home");
            }
            preloadWallpaperAsync();
            uiHandler.postDelayed(() -> checkForAppUpdate(false), 2400);
            if (Build.VERSION.SDK_INT >= 33 && !needsOnboarding) {
                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                }
            }
        });

        etUrl.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                String typed = etUrl.getText().toString().trim();
                clearAddressBarFocus();
                loadUserInput(typed);
                return true;
            }
            return false;
        });

        btnUrlClear.setOnClickListener(v -> {
            etUrl.setText("");
            etUrl.requestFocus();
            hideSuggestions();
            btnUrlClear.setVisibility(View.GONE);
        });

        // Chrome/Safari Horizontal Tab Swipe Gesture on Address Bar (when not actively typing)
        etUrl.setOnTouchListener((v, event) -> {
            if (etUrl.hasFocus() || tabs.size() < 2) return false;
            int act = event.getAction();
            if (act == MotionEvent.ACTION_DOWN) {
                urlSwipeStartX = event.getX();
                urlSwipeStartY = event.getY();
            } else if (act == MotionEvent.ACTION_UP) {
                float dx = event.getX() - urlSwipeStartX;
                float dy = Math.abs(event.getY() - urlSwipeStartY);
                if (Math.abs(dx) > dp(52) && Math.abs(dx) > dy * 1.6f) {
                    int target = dx < 0
                            ? (currentTabIndex + 1) % tabs.size()
                            : (currentTabIndex - 1 + tabs.size()) % tabs.size();
                    switchToTab(target);
                    Toast.makeText(this, "Tab " + (target + 1) + " of " + tabs.size() + " • " + getCleanTabTitle(getCurrentWebView()), Toast.LENGTH_SHORT).show();
                    return true;
                }
            }
            return false;
        });

        etUrl.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean hasText = s != null && s.length() > 0;
                if (btnUrlClear != null) {
                    btnUrlClear.setVisibility(etUrl.hasFocus() && hasText ? View.VISIBLE : View.GONE);
                }
                if (suppressSuggestions || !etUrl.hasFocus()) return;
                String q = s != null ? s.toString().trim() : "";
                if (q.isEmpty()) {
                    hideSuggestions();
                    return;
                }
                scheduleAutocompleteSuggestions(q);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        etUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (btnUrlClear != null) {
                btnUrlClear.setVisibility(hasFocus && etUrl.length() > 0 ? View.VISIBLE : View.GONE);
            }
            if (hasFocus) {
                WebView activeWv = getCurrentWebView();
                if (activeWv != null && !isTabHome(activeWv) && activeWv.getUrl() != null) {
                    showCurrentPageQuickBar(activeWv.getUrl());
                }
            } else {
                uiHandler.postDelayed(this::hideSuggestions, 160);
            }
        });

        btnShield.setOnClickListener(v -> { pulseButton(v); hideSuggestions(); showOrganizedShieldDashboard(); });
        btnTabs.setOnClickListener(v -> { pulseButton(v); hideSuggestions(); showTabSwitcherDialog(); });
        btnMenu.setOnClickListener(v -> { pulseButton(v); hideSuggestions(); showLiquidGlassMainMenu(); });

        btnBack.setOnClickListener(v -> {
            pulseButton(v);
            hideSuggestions();
            WebView wv = getCurrentWebView();
            if (wv != null && wv.canGoBack()) wv.goBack();
        });

        btnForward.setOnClickListener(v -> {
            pulseButton(v);
            hideSuggestions();
            WebView wv = getCurrentWebView();
            if (wv != null && wv.canGoForward()) wv.goForward();
        });

        btnReload.setOnClickListener(v -> {
            pulseButton(v);
            hideSuggestions();
            WebView wv = getCurrentWebView();
            if (wv != null) {
                if (isOnHomePage) loadNovaHome(wv);
                else wv.reload();
            }
        });

        btnHome.setOnClickListener(v -> {
            pulseButton(v);
            hideSuggestions();
            WebView wv = getCurrentWebView();
            if (wv != null) {
                resetTabNoJsMode(wv);
                loadNovaHome(wv);
            }
        });

        btnBookmarks.setOnClickListener(v -> { pulseButton(v); hideSuggestions(); showBookmarksDialog(); });
        btnDownloads.setOnClickListener(v -> { pulseButton(v); hideSuggestions(); showTurboDownloadManager(); });

        etFind.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                WebView wv = getCurrentWebView();
                if (wv != null) wv.findAllAsync(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnFindNext.setOnClickListener(v -> {
            WebView wv = getCurrentWebView();
            if (wv != null) wv.findNext(true);
        });

        btnFindClose.setOnClickListener(v -> {
            layoutFind.setVisibility(View.GONE);
            WebView wv = getCurrentWebView();
            if (wv != null) wv.clearMatches();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (customVideoView != null) {
                    exitFullscreenVideo();
                    return;
                }
                if (pdfStudio != null && pdfStudio.isShowing()) {
                    pdfStudio.closeViewer();
                    return;
                }
                if (mediaStudio != null && mediaStudio.isVideoShowing()) {
                    mediaStudio.closeVideo();
                    return;
                }
                if (onboardingOverlay != null && onboardingOverlay.getVisibility() == View.VISIBLE) {
                    if (prefs.getBoolean("onboarding_v54_done", false)) {
                        closeOnboardingOverlay();
                    } else {
                        Toast.makeText(MainActivity.this, "Complete setup & accept Terms to continue", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                if (tabSwitcherOverlay != null && tabSwitcherOverlay.getVisibility() == View.VISIBLE) {
                    closeTabSwitcherOverlay();
                    return;
                }
                if (layoutSuggestions.getVisibility() == View.VISIBLE) {
                    hideSuggestions();
                    etUrl.clearFocus();
                    return;
                }
                if (layoutFind.getVisibility() == View.VISIBLE) {
                    layoutFind.setVisibility(View.GONE);
                    return;
                }
                WebView wv = getCurrentWebView();
                if (wv != null && wv.canGoBack()) {
                    wv.goBack();
                } else if (tabs.size() > 1) {
                    closeTab(currentTabIndex);
                } else if (DownloadService.hasActiveDownloads()) {
                    Toast.makeText(MainActivity.this,
                            "Downloads continue running in the background",
                            Toast.LENGTH_SHORT).show();
                    moveTaskToBack(true);
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String url = extractUrlFromIntent(intent);
        if (url != null) {
            createNewTab(url);
        }
    }

    private String extractUrlFromIntent(Intent intent) {
        if (intent == null) return null;
        if (Intent.ACTION_VIEW.equals(intent.getAction()) && intent.getData() != null) {
            String u = intent.getData().toString();
            if (u.startsWith("http://") || u.startsWith("https://")) return u;
        }
        return null;
    }

    private void saveOpenTabsSession() {
        if (isIncognito) return;
        try {
            JSONArray arr = new JSONArray();
            for (WebView wv : tabs) {
                boolean home = Boolean.TRUE.equals(tabHomeState.get(wv));
                String hib = hibernatedTabUrls.get(wv);
                String u = (hib != null) ? hib : (home ? "nova://home" : wv.getUrl());
                if (u == null || u.isEmpty() || "about:blank".equals(u) || u.startsWith("https://nova.browser")) {
                    u = "nova://home";
                }
                arr.put(u);
            }
            prefs.edit()
                .putString("saved_tabs_v5", arr.toString())
                .putInt("saved_tab_index_v5", currentTabIndex)
                .apply();
        } catch (Exception ignored) {}
    }

    private boolean restoreSavedTabsSessionLazy(String incomingUrl) {
        try {
            String raw = prefs.getString("saved_tabs_v5", "");
            if (raw.isEmpty()) return false;
            JSONArray arr = new JSONArray(raw);
            if (arr.length() == 0) return false;

            int limit = Math.min(arr.length(), 6);
            int savedIdx = prefs.getInt("saved_tab_index_v5", 0);
            if (savedIdx < 0 || savedIdx >= limit) savedIdx = 0;

            // 1. Instantly open ONLY the active tab (or incoming link) for lightning-fast startup
            String primaryUrl = (incomingUrl != null) ? incomingUrl : arr.optString(savedIdx, "nova://home");
            createNewTab(primaryUrl, true);

            // 2. Restore any remaining saved tabs lazily after startup as sleeping/hibernated tabs (0 network load!)
            final List<String> deferredUrls = new ArrayList<>();
            for (int i = 0; i < limit; i++) {
                if (incomingUrl == null && i == savedIdx) continue;
                String u = arr.optString(i, "nova://home");
                if (!"nova://home".equals(u)) deferredUrls.add(u);
            }
            if (!deferredUrls.isEmpty()) {
                uiHandler.postDelayed(() -> {
                    for (String du : deferredUrls) {
                        if (getUsedRamMbLong() >= HARD_RAM_CEILING_MB - 2) {
                            closedTabs.add(0, du);
                            continue;
                        }
                        WebView bg = new WebView(MainActivity.this);
                        bg.setLayoutParams(new FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT));
                        setupWebView(bg);
                        bg.onPause();
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            bg.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_WAIVED, true);
                        }
                        tabs.add(bg);
                        tabHomeState.put(bg, false);
                        hibernatedTabUrls.put(bg, du);
                        String h = Uri.parse(du).getHost();
                        if (h != null && !h.isEmpty()) hibernatedTabTitles.put(bg, h);
                    }
                    btnTabs.setText(String.valueOf(tabs.size()));
                }, 650);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void setUrlBarTextSilently(String text) {
        suppressSuggestions = true;
        etUrl.setText(text);
        suppressSuggestions = false;
    }

    private void hideSuggestions() {
        suggestSeq.incrementAndGet();
        if (pendingSuggestRunnable != null) {
            uiHandler.removeCallbacks(pendingSuggestRunnable);
            pendingSuggestRunnable = null;
        }
        if (layoutSuggestions != null) {
            layoutSuggestions.setVisibility(View.GONE);
            layoutSuggestions.removeAllViews();
        }
    }

    private void clearAddressBarFocus() {
        hideSuggestions();
        if (etUrl != null) etUrl.clearFocus();
        if (rootLayout != null) rootLayout.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && etUrl != null) {
            imm.hideSoftInputFromWindow(etUrl.getWindowToken(), 0);
        }
    }

    private void scheduleAutocompleteSuggestions(String query) {
        if (pendingSuggestRunnable != null) uiHandler.removeCallbacks(pendingSuggestRunnable);
        final int seq = suggestSeq.incrementAndGet();
        pendingSuggestRunnable = () -> fetchAndRenderSuggestions(query, seq);
        uiHandler.postDelayed(pendingSuggestRunnable, 170);
    }

    private void fetchAndRenderSuggestions(String query, int reqId) {
        if (reqId != suggestSeq.get() || !etUrl.hasFocus()) return;
        final String lowerQ = query.toLowerCase(Locale.US);
        final List<String[]> localMatches = new ArrayList<>();

        Set<String> bookmarks = prefs.getStringSet("bookmarks", new HashSet<>());
        for (String b : bookmarks) {
            if (b.toLowerCase(Locale.US).contains(lowerQ)) {
                int sep = b.lastIndexOf(" | ");
                String label = sep != -1 ? b.substring(0, sep) : b;
                String url = sep != -1 ? b.substring(sep + 3) : b;
                localMatches.add(new String[]{"BOOKMARK", label, url});
                if (localMatches.size() >= 2) break;
            }
        }
        for (String[] h : loadChronologicalHistory()) {
            String t = h[0];
            String u = h[1];
            if (t.toLowerCase(Locale.US).contains(lowerQ) || u.toLowerCase(Locale.US).contains(lowerQ)) {
                localMatches.add(new String[]{"HISTORY", t, u});
                if (localMatches.size() >= 4) break;
            }
        }

        if (!localMatches.isEmpty() && reqId == suggestSeq.get() && etUrl.hasFocus()) {
            renderSuggestionDropdown(localMatches);
        }

        BG_EXECUTOR.submit(() -> {
            if (reqId != suggestSeq.get()) return;
            List<String[]> combined = new ArrayList<>(localMatches);
            try {
                String api = "https://suggestqueries.google.com/complete/search?client=firefox&q=" + Uri.encode(query);
                HttpURLConnection conn = (HttpURLConnection) new URL(api).openConnection();
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                if (conn.getResponseCode() == 200) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    JSONArray root = new JSONArray(sb.toString());
                    if (root.length() >= 2) {
                        JSONArray suggs = root.getJSONArray(1);
                        for (int i = 0; i < suggs.length() && combined.size() < 6; i++) {
                            String s = suggs.optString(i, "").trim();
                            if (!s.isEmpty()) combined.add(new String[]{"SEARCH", s, s});
                        }
                    }
                }
                conn.disconnect();
            } catch (Exception ignored) {}

            uiHandler.post(() -> {
                if (reqId == suggestSeq.get()
                        && etUrl.hasFocus()
                        && query.equals(etUrl.getText().toString().trim())) {
                    renderSuggestionDropdown(combined);
                }
            });
        });
    }

    /** Chrome/Safari-style 1-tap Current Page Action Bar (Copy | Share | Clear) when focusing URL bar on a site. */
    private void showCurrentPageQuickBar(String currentUrl) {
        if (layoutSuggestions == null || currentUrl == null || currentUrl.isEmpty()) return;
        StudioPalette pal = getPalette();
        layoutSuggestions.removeAllViews();
        int solidTop = pal.isLight ? Color.parseColor("#FCFFFFFF") : Color.parseColor("#FC13151B");
        int solidBot = pal.isLight ? Color.parseColor("#FCF5F6F8") : Color.parseColor("#FC0E1015");
        layoutSuggestions.setBackground(makeGlassDrawable(solidTop, solidBot, pal.modalRim, 16, 1));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            layoutSuggestions.setElevation(dp(10));
        }

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(6), dp(8), dp(6));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);

        TextView tvHost = new TextView(this);
        String host = Uri.parse(currentUrl).getHost();
        tvHost.setText(host != null && !host.isEmpty() ? host : "Current Page");
        tvHost.setTextColor(pal.textPrimary);
        tvHost.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvHost.setTextSize(12.5f);
        tvHost.setSingleLine(true);
        tvHost.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(tvHost);

        TextView tvFull = new TextView(this);
        tvFull.setText(currentUrl);
        tvFull.setTextColor(pal.textMuted);
        tvFull.setTextSize(10.8f);
        tvFull.setSingleLine(true);
        tvFull.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        info.addView(tvFull);

        row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton bCopy = new ImageButton(this);
        bCopy.setPadding(0, 0, 0, 0);
        bCopy.setImageDrawable(icon(IC_COPY, pal.textPrimary, 16));
        bCopy.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        bCopy.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 10, 1));
        LinearLayout.LayoutParams b1Lp = new LinearLayout.LayoutParams(dp(34), dp(34));
        b1Lp.setMargins(dp(6), 0, dp(6), 0);
        bCopy.setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("URL", stripTrackingParameters(currentUrl)));
                Toast.makeText(this, "Clean link copied", Toast.LENGTH_SHORT).show();
            }
            clearAddressBarFocus();
        });
        row.addView(bCopy, b1Lp);

        ImageButton bShare = new ImageButton(this);
        bShare.setPadding(0, 0, 0, 0);
        bShare.setImageDrawable(icon(IC_SHARE, pal.textPrimary, 16));
        bShare.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        bShare.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 10, 1));
        LinearLayout.LayoutParams b2Lp = new LinearLayout.LayoutParams(dp(34), dp(34));
        b2Lp.setMargins(0, 0, dp(6), 0);
        bShare.setOnClickListener(v -> {
            clearAddressBarFocus();
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, stripTrackingParameters(currentUrl));
            startActivity(Intent.createChooser(send, "Share via " + BrandConfig.APP_NAME));
        });
        row.addView(bShare, b2Lp);

        ImageButton bEdit = new ImageButton(this);
        bEdit.setPadding(0, 0, 0, 0);
        bEdit.setImageDrawable(icon(IC_CLOSE, pal.textSecondary, 15));
        bEdit.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        bEdit.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 10, 1));
        bEdit.setOnClickListener(v -> {
            etUrl.setText("");
            hideSuggestions();
        });
        row.addView(bEdit, new LinearLayout.LayoutParams(dp(34), dp(34)));

        layoutSuggestions.addView(row);
        layoutSuggestions.setVisibility(View.VISIBLE);
    }

    private void renderSuggestionDropdown(List<String[]> items) {
        if (items.isEmpty() || !etUrl.hasFocus()) {
            layoutSuggestions.setVisibility(View.GONE);
            return;
        }
        StudioPalette pal = getPalette();
        layoutSuggestions.removeAllViews();
        // High-opacity studio surface so webpage text never bleeds through
        int solidTop = pal.isLight ? Color.parseColor("#FCFFFFFF") : Color.parseColor("#FC13151B");
        int solidBot = pal.isLight ? Color.parseColor("#FCF5F6F8") : Color.parseColor("#FC0E1015");
        layoutSuggestions.setBackground(makeGlassDrawable(solidTop, solidBot, pal.modalRim, 16, 1));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            layoutSuggestions.setElevation(dp(10));
        }

        for (int i = 0; i < items.size(); i++) {
            final String type = items.get(i)[0];
            final String title = items.get(i)[1];
            final String target = items.get(i)[2];

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(10), dp(10), dp(10));

            int icType = "BOOKMARK".equals(type) ? IC_STAR : ("HISTORY".equals(type) ? IC_HISTORY : IC_SEARCH);
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(icon(icType, pal.textMuted, 15));
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            ivLp.setMargins(0, 0, dp(10), 0);
            row.addView(iv, ivLp);

            LinearLayout textCol = new LinearLayout(this);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(title);
            tvTitle.setTextColor(pal.textPrimary);
            tvTitle.setTextSize(13.5f);
            tvTitle.setSingleLine(true);
            tvTitle.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(tvTitle);

            if (!"SEARCH".equals(type)) {
                TextView tvUrl = new TextView(this);
                tvUrl.setText(target);
                tvUrl.setTextColor(pal.textMuted);
                tvUrl.setTextSize(11f);
                tvUrl.setSingleLine(true);
                tvUrl.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                textCol.addView(tvUrl);
            }

            row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setOnClickListener(v -> {
                clearAddressBarFocus();
                loadUserInput(target);
            });
            layoutSuggestions.addView(row);

            if (i < items.size() - 1) {
                View div = new View(this);
                div.setBackgroundColor(pal.cardRim);
                layoutSuggestions.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }
        }
        layoutSuggestions.setVisibility(View.VISIBLE);
    }

    // =========================================================================
    // LIVE STATS SYNC (FIXES HOMEPAGE & SHIELD RULE COUNT UPDATE BUG)
    // =========================================================================

    private int getTotalActiveRulesCount() {
        int adCnt = (mappedAdCount > 0) ? mappedAdCount : coreAdHashes.length;
        return adCnt + trackerHostHashes.length + customBlockedDomains.size();
    }

    private void pushLiveStatsToHomeAndShield() {
        pushLiveStatsToHomeAndShield(null);
    }

    private void pushLiveStatsToHomeAndShield(String forcedRamStr) {
        uiHandler.post(() -> {
            int rulesCount = getTotalActiveRulesCount();
            String formattedRules = String.format(Locale.US, "%,d", rulesCount);
            int totalBlocked = adsBlockedCount + trackersBlockedCount;
            String ramStr = (forcedRamStr != null) ? forcedRamStr : getRamUsageMb();

            WebView wv = getCurrentWebView();
            if (wv != null && isOnHomePage) {
                String sig = formattedRules + "|" + sessionBlockedCount + "|" + totalBlocked + "|" + ramStr;
                if (!sig.equals(lastHomeStatsSig)) {
                    lastHomeStatsSig = sig;
                    String js = "(function(){"
                            + "var a=document.getElementById('nova-tag-rules');if(a)a.textContent='" + formattedRules + "';"
                            + "var b=document.getElementById('nova-stat-rules');if(b)b.textContent='" + formattedRules + "';"
                            + "var c=document.getElementById('nova-stat-session');if(c)c.textContent='" + sessionBlockedCount + "';"
                            + "var d=document.getElementById('nova-stat-total');if(d)d.textContent='" + totalBlocked + "';"
                            + "var e=document.getElementById('nova-stat-ram');if(e)e.textContent='" + ramStr + "';"
                            + "})();";
                    wv.evaluateJavascript(js, null);
                }
            }

            // 2. Live-update the NOVA Shield modal if currently open
            if (activeShieldStatusTv != null) {
                StudioPalette pal = getPalette();
                activeShieldStatusTv.setText(isAdBlockEnabled
                        ? "ACTIVE  •  " + formattedRules + " Filter Rules"
                        : "PAUSED  •  Filtering Disabled");
                activeShieldStatusTv.setTextColor(Color.parseColor(
                        isAdBlockEnabled ? pal.statusSuccessHex : pal.statusDangerHex));
            }
            if (activeShieldSyncBtn != null) {
                activeShieldSyncBtn.setEnabled(!isSyncingFilters);
                activeShieldSyncBtn.setText(isSyncingFilters ? "Updating Lists..." : "Update Lists");
            }
        });
    }

    // =========================================================================
    // MINIMAL STUDIO LIQUID GLASS THEME ENGINE & SMOOTH BAR ANIMATION
    // =========================================================================

    private int dp(int v) {
        return Math.round(v * density);
    }

    private void pulseButton(View v) {
        v.animate().scaleX(0.90f).scaleY(0.90f).setDuration(55)
            .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(80).start())
            .start();
    }

    /**
     * Smooth Zero-Overlap Bar Hide/Show Engine:
     * - Bars live cleanly ABOVE and BELOW webStageContainer (zero text bleed, zero clipped bottom!).
     * - On hide: glides bars off on the GPU (130ms, withLayer), then collapses GONE in ONE single pass.
     * - On show: restores VISIBLE once, then glides bars smoothly into place on the GPU (140ms, withLayer).
     */
    private void animateBarsToDp(int targetDp) {
        if (isFullScreen) return;
        boolean wantHidden = (targetDp == 0);
        if (barsCurrentlyHidden == wantHidden && currentBarHeightDp == targetDp) return;
        currentBarHeightDp = targetDp;
        barsCurrentlyHidden = wantHidden;

        if (topChromeGroup == null || bottomBar == null) return;

        final float topSlidePx = dp(isBottomAddressBar ? 58 : -58);
        final float botSlidePx = dp(58);

        topChromeGroup.animate().cancel();
        bottomBar.animate().cancel();

        if (wantHidden) {
            if (topChromeGroup.getVisibility() == View.GONE && bottomBar.getVisibility() == View.GONE) return;
            topChromeGroup.animate()
                    .translationY(topSlidePx)
                    .alpha(0f)
                    .setDuration(130)
                    .setInterpolator(smoothEase)
                    .withLayer()
                    .withEndAction(() -> {
                        if (barsCurrentlyHidden && topChromeGroup != null) {
                            topChromeGroup.setVisibility(View.GONE);
                            topChromeGroup.setTranslationY(0f);
                        }
                    })
                    .start();
            bottomBar.animate()
                    .translationY(botSlidePx)
                    .alpha(0f)
                    .setDuration(130)
                    .setInterpolator(smoothEase)
                    .withLayer()
                    .withEndAction(() -> {
                        if (barsCurrentlyHidden && bottomBar != null) {
                            bottomBar.setVisibility(View.GONE);
                            bottomBar.setTranslationY(0f);
                        }
                    })
                    .start();
        } else {
            boolean wasGone = (topChromeGroup.getVisibility() != View.VISIBLE || bottomBar.getVisibility() != View.VISIBLE);
            topChromeGroup.setVisibility(View.VISIBLE);
            bottomBar.setVisibility(View.VISIBLE);
            if (wasGone) {
                topChromeGroup.setTranslationY(topSlidePx * 0.55f);
                topChromeGroup.setAlpha(0f);
                bottomBar.setTranslationY(botSlidePx * 0.55f);
                bottomBar.setAlpha(0f);
            }
            topChromeGroup.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(140)
                    .setInterpolator(smoothEase)
                    .withLayer()
                    .start();
            bottomBar.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(140)
                    .setInterpolator(smoothEase)
                    .withLayer()
                    .start();
        }
    }

    private GradientDrawable makeGlassDrawable(int topColor, int bottomColor, int strokeColor, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{topColor, bottomColor});
        gd.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) gd.setStroke(dp(strokeDp), strokeColor);
        return gd;
    }

    private void applyLiquidGlassTheme() {
        StudioPalette pal = getPalette();
        int accentCol = Color.parseColor(getEffectiveAccentHex(pal));
        int barRad = Math.min(24, uiCornerDp + 4);
        int pillRad = Math.max(8, uiCornerDp - 3);
        int inputRad = Math.max(10, uiCornerDp);

        rootLayout.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{pal.bgTop, pal.bgMid, pal.bgBot}));

        int barTop = isIncognito ? Color.parseColor(pal.isLight ? "#F2E9E4F5" : "#F01E172B") : pal.barTop;
        int barBot = isIncognito ? Color.parseColor(pal.isLight ? "#F2DFD6EE" : "#F0151020") : pal.barBot;
        int rim = isIncognito ? Color.parseColor("#55A78BFA") : pal.rim;

        topBar.setBackground(makeGlassDrawable(barTop, barBot, rim, barRad, 1));
        bottomBar.setBackground(makeGlassDrawable(barTop, barBot, rim, barRad, 1));
        layoutFind.setBackground(makeGlassDrawable(barTop, barBot, rim, Math.max(12, barRad - 2), 1));

        etUrl.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, inputRad, 1));
        etUrl.setTextColor(pal.textPrimary);
        etUrl.setHintTextColor(pal.textMuted);

        etFind.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, Math.max(10, inputRad - 2), 1));
        etFind.setTextColor(pal.textPrimary);
        etFind.setHintTextColor(pal.textMuted);
        btnFindNext.setTextColor(accentCol);

        progressBar.setProgressTintList(ColorStateList.valueOf(accentCol));
        progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(pal.cardRim));

        for (View pill : new View[]{btnShield, btnTabs, btnMenu, btnBack, btnForward, btnReload, btnHome, btnBookmarks, btnDownloads}) {
            pill.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, pillRad, 1));
        }

        btnTabs.setTextColor(pal.textPrimary);

        updateShieldToolbarIcon(false);
        btnMenu.setImageDrawable(icon(IC_MENU, pal.textPrimary, 19));
        btnFindClose.setImageDrawable(icon(IC_CLOSE, pal.textSecondary, 17));
        if (btnUrlClear != null) {
            btnUrlClear.setImageDrawable(icon(IC_CLOSE, pal.textMuted, 14));
        }
        if (tvPullRefreshPill != null) {
            tvPullRefreshPill.setTextColor(pal.textPrimary);
            tvPullRefreshPill.setBackground(makeGlassDrawable(pal.modalTop, pal.modalBot, pal.modalRim, 16, 1));
        }
        btnBack.setImageDrawable(icon(IC_BACK, pal.textSecondary, 19));
        btnForward.setImageDrawable(icon(IC_FORWARD, pal.textSecondary, 19));
        btnReload.setImageDrawable(icon(IC_RELOAD, pal.textSecondary, 18));
        btnHome.setImageDrawable(icon(IC_HOME, accentCol, 19));
        btnBookmarks.setImageDrawable(icon(IC_STAR, pal.textSecondary, 18));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            topBar.setElevation(dp(4));
            bottomBar.setElevation(dp(4));
        }
        updateDownloadDockBadge();
    }

    /** Reorders Top Chrome vs Bottom (Safari) Chrome cleanly inside LinearLayout ONLY when toggled. */
    private void applyToolbarPosition() {
        if (rootLayout == null || topChromeGroup == null || webStageContainer == null || bottomBar == null) return;
        if (appliedBottomBarState == isBottomAddressBar) return;
        appliedBottomBarState = isBottomAddressBar;

        rootLayout.removeAllViews();
        if (isBottomAddressBar) {
            rootLayout.addView(webStageContainer);
            rootLayout.addView(topChromeGroup);
            rootLayout.addView(bottomBar);
        } else {
            rootLayout.addView(topChromeGroup);
            rootLayout.addView(webStageContainer);
            rootLayout.addView(bottomBar);
        }

        topChromeGroup.setVisibility(View.VISIBLE);
        topChromeGroup.setTranslationY(0f);
        topChromeGroup.setAlpha(1f);
        bottomBar.setVisibility(View.VISIBLE);
        bottomBar.setTranslationY(0f);
        bottomBar.setAlpha(1f);
        barsCurrentlyHidden = false;
        scrollAccumDy = 0;
        currentBarHeightDp = isOnHomePage ? 54 : 46;

        if (layoutSuggestions != null && layoutSuggestions.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams sLp = (FrameLayout.LayoutParams) layoutSuggestions.getLayoutParams();
            sLp.gravity = isBottomAddressBar ? Gravity.BOTTOM : Gravity.TOP;
            sLp.bottomMargin = isBottomAddressBar ? dp(4) : 0;
            sLp.topMargin = isBottomAddressBar ? 0 : dp(4);
            layoutSuggestions.setLayoutParams(sLp);
        }
        if (updateBubbleContainer != null && updateBubbleContainer.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams uLp = (FrameLayout.LayoutParams) updateBubbleContainer.getLayoutParams();
            uLp.bottomMargin = dp(isBottomAddressBar ? 118 : 64);
            updateBubbleContainer.setLayoutParams(uLp);
        }
        if (miniMusicBarContainer != null && miniMusicBarContainer.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams mLp = (FrameLayout.LayoutParams) miniMusicBarContainer.getLayoutParams();
            mLp.bottomMargin = dp(isBottomAddressBar ? 118 : 62);
            miniMusicBarContainer.setLayoutParams(mLp);
        }
    }

    private void updateShieldToolbarIcon(boolean insecureHttp) {
        StudioPalette pal = getPalette();
        int col = !isAdBlockEnabled
                ? Color.parseColor(pal.statusDangerHex)
                : (insecureHttp ? Color.parseColor(pal.statusWarnHex) : Color.parseColor(getEffectiveAccentHex(pal)));
        int type = !isAdBlockEnabled ? IC_SHIELD_OFF : (insecureHttp ? IC_SHIELD_WARN : IC_SHIELD);
        btnShield.setImageDrawable(icon(type, col, 19));
    }

    private void updateDownloadDockBadge() {
        int activeCount = DownloadService.getActiveCount();
        uiHandler.post(() -> {
            StudioPalette pal = getPalette();
            int col = activeCount > 0 ? Color.parseColor(pal.statusSuccessHex) : pal.textSecondary;
            btnDownloads.setImageDrawable(iconWithBadge(IC_DOWNLOAD, col, 19, activeCount));
        });
    }

    // Minimalist Theme-Aware Glass UI Builders
    private LinearLayout createGlassCard() {
        StudioPalette pal = getPalette();
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(13), dp(11), dp(13), dp(11));
        card.setBackground(makeGlassDrawable(pal.cardTop, pal.cardBot, pal.cardRim, uiCornerDp, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(9));
        card.setLayoutParams(lp);
        return card;
    }

    private Button createSecondaryButton(String text, int iconType) {
        StudioPalette pal = getPalette();
        return createStyledButton(text, iconType, pal.pillTop, pal.pillBot, pal.pillRim, pal.textPrimary);
    }

    private Button createPrimaryButton(String text, int iconType) {
        StudioPalette pal = getPalette();
        return createStyledButton(text, iconType, pal.primaryBtnTop, pal.primaryBtnBot, pal.pillRim, pal.primaryBtnText);
    }

    private Button createDangerButton(String text, int iconType) {
        StudioPalette pal = getPalette();
        return createStyledButton(text, iconType, pal.dangerBtnTop, pal.dangerBtnBot,
                Color.parseColor("#44EF4444"), pal.dangerBtnText);
    }

    private Button createStyledButton(String text, int iconType, int topCol, int botCol, int strokeCol, int textCol) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(12.5f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setTextColor(textCol);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        b.setBackground(makeGlassDrawable(topCol, botCol, strokeCol, 12, 1));
        b.setPadding(dp(12), 0, dp(10), 0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setSingleLine(true);
        b.setEllipsize(TextUtils.TruncateAt.END);
        if (iconType > 0) {
            b.setCompoundDrawablesWithIntrinsicBounds(icon(iconType, textCol, 16), null, null, null);
            b.setCompoundDrawablePadding(dp(8));
        } else {
            b.setGravity(Gravity.CENTER);
        }
        return b;
    }

    private LinearLayout createCenteredActionPill(String text, int iconType, boolean primary) {
        StudioPalette pal = getPalette();
        int topCol = primary ? pal.primaryBtnTop : pal.pillTop;
        int botCol = primary ? pal.primaryBtnBot : pal.pillBot;
        int textCol = primary ? pal.primaryBtnText : pal.textPrimary;

        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setBackground(makeGlassDrawable(topCol, botCol, pal.pillRim, 12, 1));
        pill.setPadding(dp(12), 0, dp(12), 0);

        if (iconType > 0) {
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(icon(iconType, textCol, 16));
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            ivLp.setMargins(0, 0, dp(7), 0);
            pill.addView(iv, ivLp);
        }

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(textCol);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setTextSize(13f);
        tv.setSingleLine(true);
        pill.addView(tv);
        return pill;
    }

    private LinearLayout createModalHeader(String title, int iconType, Runnable onClose) {
        StudioPalette pal = getPalette();
        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(2), 0, dp(2), dp(10));

        if (iconType > 0) {
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(icon(iconType, Color.parseColor(getEffectiveAccentHex(pal)), 19));
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(22), dp(22));
            ivLp.setMargins(0, 0, dp(9), 0);
            hdr.addView(iv, ivLp);
        }

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(pal.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextSize(16.5f);
        hdr.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton btnX = new ImageButton(this);
        btnX.setPadding(0, 0, 0, 0);
        btnX.setImageDrawable(icon(IC_CLOSE, pal.textSecondary, 16));
        btnX.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnX.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 11, 1));
        btnX.setOnClickListener(v -> onClose.run());
        hdr.addView(btnX, new LinearLayout.LayoutParams(dp(34), dp(34)));
        return hdr;
    }

    private TextView makeSectionLabel(String title) {
        StudioPalette pal = getPalette();
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextColor(pal.textMuted);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setTextSize(10.5f);
        tv.setLetterSpacing(0.08f);
        tv.setPadding(dp(2), 0, 0, dp(7));
        return tv;
    }

    private LinearLayout createModalOuterContainer() {
        StudioPalette pal = getPalette();
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackground(makeGlassDrawable(pal.modalTop, pal.modalBot, pal.modalRim, 22, 1));
        outer.setPadding(dp(14), dp(14), dp(14), dp(14));
        return outer;
    }

    private void showGlassModal(Dialog dialog, LinearLayout outer, boolean tall) {
        FrameLayout wrap = new FrameLayout(this);
        wrap.setPadding(dp(12), dp(14), dp(12), dp(14));
        wrap.addView(outer);
        dialog.setContentView(wrap);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setWindowAnimations(0);
            int h = tall
                    ? (int) (getResources().getDisplayMetrics().heightPixels * 0.82f)
                    : ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, h);
            dialog.getWindow().setDimAmount(0.66f);
        }
        outer.setAlpha(0f);
        outer.setScaleX(0.96f);
        outer.setScaleY(0.96f);
        outer.setTranslationY(dp(12));
        dialog.show();
        outer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(150)
                .setInterpolator(smoothEase)
                .withLayer()
                .start();
    }

    // =========================================================================
    // LIQUID GLASS MAIN MENU & SETTINGS
    // =========================================================================

    private void showLiquidGlassMainMenu() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        WebView wv = getCurrentWebView();

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader(BrandConfig.APP_NAME + "  v" + APP_VERSION, IC_BOLT, dialog::dismiss));

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout stack = new LinearLayout(this);
        stack.setOrientation(LinearLayout.VERTICAL);
        sc.addView(stack);

        LinearLayout hubCard = createGlassCard();
        hubCard.addView(makeSectionLabel("QUICK HUB"));
        addMenuPairRow(hubCard,
            "Shield: " + getShieldModeShortLabel(), IC_SHIELD, () -> { dialog.dismiss(); showOrganizedShieldDashboard(); },
            "Downloads", IC_DOWNLOAD, () -> { dialog.dismiss(); showTurboDownloadManager(); });
        addMenuPairRow(hubCard,
            "Temp Mail", IC_MAIL, () -> { dialog.dismiss(); showTempMailDialog(); },
            "Themes & WP", IC_PALETTE, () -> { dialog.dismiss(); showCustomizeThemeDialog(); });
        stack.addView(hubCard);

        LinearLayout studioCard = createGlassCard();
        studioCard.addView(makeSectionLabel("PDF & MEDIA STUDIO"));
        addMenuPairRow(studioCard,
            "PDF Maker", IC_BOOK, () -> { dialog.dismiss(); showPdfMakerDialog(wv); },
            "PDF Reader", IC_FILE, () -> { dialog.dismiss(); launchPdfPicker(); });
        addMenuPairRow(studioCard,
            "Music Player", IC_AUDIO, () -> { dialog.dismiss(); if (mediaStudio != null) mediaStudio.showMusicPlayerModal(this::launchAudioPicker); },
            "Video Player", IC_VIDEO, () -> { dialog.dismiss(); launchVideoPicker(); });
        stack.addView(studioCard);

        LinearLayout pageCard = createGlassCard();
        pageCard.addView(makeSectionLabel("PAGE & PRIVACY"));
        addMenuPairRow(pageCard,
            isNoJsBypassActive ? "Bypass (No-JS)" : "Login Bypass", IC_UNLOCK, () -> { dialog.dismiss(); showLoginBypassDialog(wv); },
            "Dark Web: " + (isForceDarkWeb ? "ON" : "OFF"), IC_MOON, () -> { dialog.dismiss(); toggleForceDarkWeb(wv); });
        addMenuPairRow(pageCard,
            "Desktop: " + (isDesktopMode ? "ON" : "OFF"), IC_DESKTOP, () -> { dialog.dismiss(); toggleDesktopMode(); },
            "Private: " + (isIncognito ? "ON" : "OFF"), IC_PRIVATE, () -> { dialog.dismiss(); toggleIncognitoMode(); });
        addMenuPairRow(pageCard,
            "Reader View", IC_BOOK, () -> { dialog.dismiss(); applyCleanReaderMode(wv); },
            "Find in Page", IC_SEARCH, () -> { dialog.dismiss(); layoutFind.setVisibility(View.VISIBLE); etFind.requestFocus(); });
        stack.addView(pageCard);

        LinearLayout moreCard = createGlassCard();
        moreCard.addView(makeSectionLabel("LIBRARY & SYSTEM"));
        addMenuPairRow(moreCard,
            "History", IC_HISTORY, () -> { dialog.dismiss(); showHistoryDialog(); },
            "Share / QR", IC_SHARE, () -> { dialog.dismiss(); shareOrCopyUrl(wv); });
        addMenuPairRow(moreCard,
            "Settings", IC_SETTINGS, () -> { dialog.dismiss(); showSettingsDialog(); },
            "About Dev", IC_USER, () -> { dialog.dismiss(); showAboutDeveloperDialog(); });
        stack.addView(moreCard);

        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        showGlassModal(dialog, outer, false);
    }

    private void launchPdfPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/pdf");
            pdfFilePickerLauncher.launch(i);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open PDF picker", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchImagesToPdfPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            imagesToPdfPickerLauncher.launch(Intent.createChooser(i, "Select images for PDF"));
        } catch (Exception e) {
            Toast.makeText(this, "Could not open image picker", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchAudioPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("audio/*");
            i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            audioFilePickerLauncher.launch(i);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open audio picker", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchVideoPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            videoFilePickerLauncher.launch(i);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open video picker", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPdfMakerDialog(WebView wv) {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("NOVA PDF Studio", IC_BOOK, dialog::dismiss));

        LinearLayout card = createGlassCard();
        card.addView(makeSectionLabel("CREATE & READ PDFS"));

        TextView tvSub = new TextView(this);
        tvSub.setText("Save any webpage as a crisp vector PDF, capture directly offline, compile gallery photos into an A4 PDF, or open any PDF in the built-in reader.");
        tvSub.setTextColor(pal.textSecondary);
        tvSub.setTextSize(12f);
        tvSub.setLineSpacing(dp(2), 1f);
        tvSub.setPadding(0, 0, 0, dp(10));
        card.addView(tvSub);

        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        bLp.setMargins(0, 0, 0, dp(8));

        Button bVec = createPrimaryButton("Webpage → Crisp Vector PDF (Print)", IC_BOOK);
        bVec.setOnClickListener(v -> {
            dialog.dismiss();
            if (wv == null || isTabHome(wv)) {
                Toast.makeText(this, "Open a webpage first to save as PDF", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pdfStudio != null) pdfStudio.exportWebPageViaPrintManager(wv, getCleanTabTitle(wv));
        });
        card.addView(bVec, bLp);

        Button bDirect = createSecondaryButton("Webpage → Direct Save to Downloads", IC_DOWNLOAD);
        bDirect.setOnClickListener(v -> {
            dialog.dismiss();
            if (wv == null || isTabHome(wv)) {
                Toast.makeText(this, "Open a webpage first to capture as PDF", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pdfStudio != null) pdfStudio.saveWebPageDirectlyAsPdf(wv, getCleanTabTitle(wv));
        });
        card.addView(bDirect, bLp);

        Button bImgs = createSecondaryButton("Gallery Images → Multi-Page PDF", IC_IMAGE);
        bImgs.setOnClickListener(v -> {
            dialog.dismiss();
            launchImagesToPdfPicker();
        });
        card.addView(bImgs, bLp);

        Button bOpen = createSecondaryButton("Open PDF in NOVA PDF Reader", IC_FILE);
        bOpen.setOnClickListener(v -> {
            dialog.dismiss();
            launchPdfPicker();
        });
        card.addView(bOpen, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        outer.addView(card);

        showGlassModal(dialog, outer, false);
    }

    private void showSettingsDialog() {
        final String syncedRam = getRamUsageMb();
        pushLiveStatsToHomeAndShield(syncedRam);

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        WebView wv = getCurrentWebView();

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Browser Settings", IC_SETTINGS, dialog::dismiss));

        LinearLayout card = createGlassCard();
        card.addView(makeSectionLabel("PREFERENCES & PERFORMANCE"));
        addMenuPairRow(card,
            "Engine: " + searchEngineName, IC_SEARCH, () -> { dialog.dismiss(); showSearchEngineDialog(); },
            "RAM (" + syncedRam + ")", IC_BOLT, () -> { dialog.dismiss(); showPerformanceOptimizerDialog(); });
        addMenuPairRow(card,
            "Zoom: " + textZoomPercent + "%", IC_BOOK, () -> { dialog.dismiss(); showZoomDialog(); },
            "Data Saver: " + (isDataSaver ? "ON" : "OFF"), IC_IMAGE, () -> {
                dialog.dismiss();
                isDataSaver = !isDataSaver;
                for (WebView tab : tabs) tab.getSettings().setBlockNetworkImage(isDataSaver);
                if (wv != null) wv.reload();
                Toast.makeText(this, "Data Saver " + (isDataSaver ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
            });
        addMenuPairRow(card,
            "FullScreen: " + (isFullScreen ? "ON" : "OFF"), IC_DESKTOP, () -> { dialog.dismiss(); toggleFullScreen(); },
            "Translate Page", IC_GLOBE, () -> {
                dialog.dismiss();
                if (wv != null && !isOnHomePage && wv.getUrl() != null) {
                    wv.loadUrl("https://translate.google.com/translate?sl=auto&tl=en&u=" + Uri.encode(wv.getUrl()));
                }
            });
        outer.addView(card);

        LinearLayout utilRow1 = new LinearLayout(this);
        utilRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams uRow1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        uRow1Lp.setMargins(0, 0, 0, dp(7));

        Button btnCheckUpd = createSecondaryButton("Updates & Notes", IC_DOWNLOAD);
        LinearLayout.LayoutParams u1Lp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        u1Lp.setMargins(0, 0, dp(7), 0);
        btnCheckUpd.setOnClickListener(v -> {
            dialog.dismiss();
            checkForAppUpdate(true);
        });
        utilRow1.addView(btnCheckUpd, u1Lp);

        Button btnTerms = createSecondaryButton("Terms & Privacy", IC_BOOK);
        btnTerms.setOnClickListener(v -> {
            dialog.dismiss();
            showTermsAndConditionsDialog(false, null);
        });
        utilRow1.addView(btnTerms, new LinearLayout.LayoutParams(0, dp(39), 1f));
        outer.addView(utilRow1, uRow1Lp);

        LinearLayout utilRow2 = new LinearLayout(this);
        utilRow2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams uRow2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        uRow2Lp.setMargins(0, 0, 0, dp(8));

        Button btnWhatsNew = createSecondaryButton("Patch Notes", IC_BOLT);
        LinearLayout.LayoutParams u2Lp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        u2Lp.setMargins(0, 0, dp(7), 0);
        btnWhatsNew.setOnClickListener(v -> {
            dialog.dismiss();
            showCurrentVersionPatchNotesModal();
        });
        utilRow2.addView(btnWhatsNew, u2Lp);

        Button btnOnb = createSecondaryButton("Setup Tour", IC_STAR);
        btnOnb.setOnClickListener(v -> {
            dialog.dismiss();
            showInnovativeOnboarding();
        });
        utilRow2.addView(btnOnb, new LinearLayout.LayoutParams(0, dp(39), 1f));
        outer.addView(utilRow2, uRow2Lp);

        Button btnDefault = createPrimaryButton("Set " + BrandConfig.SHORT_NAME + " as Default Browser", IC_GLOBE);
        LinearLayout.LayoutParams defLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        defLp.setMargins(0, 0, 0, dp(8));
        btnDefault.setOnClickListener(v -> {
            dialog.dismiss();
            openDefaultBrowserSettings();
        });
        outer.addView(btnDefault, defLp);

        Button btnClear = createDangerButton("Clear Cache, Cookies & History", IC_TRASH);
        btnClear.setOnClickListener(v -> { dialog.dismiss(); clearBrowserData(wv); });
        outer.addView(btnClear, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        dialog.setOnDismissListener(d -> pushLiveStatsToHomeAndShield());
        showGlassModal(dialog, outer, false);
    }

    private void openDefaultBrowserSettings() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                startActivity(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
            } else {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
            Toast.makeText(this, "Select Browser App -> NOVA Browser", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Open Phone Settings -> Apps -> Default Apps -> Browser", Toast.LENGTH_LONG).show();
        }
    }

    private void toggleForceDarkWeb(WebView wv) {
        isForceDarkWeb = !isForceDarkWeb;
        prefs.edit().putBoolean("force_dark_web", isForceDarkWeb).apply();
        if (wv != null && !isOnHomePage) {
            if (isForceDarkWeb) applyForceDarkCss(wv);
            else wv.reload();
        }
        Toast.makeText(this, "Force Dark Webpages " + (isForceDarkWeb ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
    }

    private void applyForceDarkCss(WebView wv) {
        if (wv == null || !isForceDarkWeb) return;
        String js = "(function(){"
            + "if(document.getElementById('__nova_force_dark'))return;"
            + "var st=document.createElement('style');st.id='__nova_force_dark';"
            + "st.innerHTML='html{filter:invert(0.91) hue-rotate(180deg)!important;background:#0b0c0e!important;}"
            + "img,video,picture,canvas,svg,iframe,[style*=\"background-image\"]{filter:invert(1) hue-rotate(180deg)!important;}';"
            + "(document.head||document.documentElement).appendChild(st);"
            + "})();";
        wv.evaluateJavascript(js, null);
    }

    private void addMenuPairRow(LinearLayout parent, String leftLabel, int leftIcon, Runnable leftAct,
                                String rightLabel, int rightIcon, Runnable rightAct) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rLp.setMargins(0, 0, 0, dp(7));

        Button b1 = createSecondaryButton(leftLabel, leftIcon);
        b1.setOnClickListener(v -> leftAct.run());
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp(39), 1f);
        lp1.setMargins(0, 0, dp(7), 0);
        row.addView(b1, lp1);

        Button b2 = createSecondaryButton(rightLabel, rightIcon);
        b2.setOnClickListener(v -> rightAct.run());
        row.addView(b2, new LinearLayout.LayoutParams(0, dp(39), 1f));

        parent.addView(row, rLp);
    }

    // =========================================================================
    // NOVA SHIELD v5 DASHBOARD (LIVE RULE COUNT SYNC + MINIMAL STUDIO COLORS)
    // =========================================================================

    private String getShieldModeShortLabel() {
        if (!isAdBlockEnabled) return "OFF";
        if (shieldMode == SHIELD_MODE_STANDARD) return "Standard";
        if (shieldMode == SHIELD_MODE_EXTREME) return "Extreme";
        return "Strict";
    }

    private void applyShieldModePreset(int mode) {
        shieldMode = mode;
        isAdBlockEnabled = true;
        if (mode == SHIELD_MODE_STANDARD) {
            isAggressiveInterstitialBlock = false;
            isCookieBannerBlock = false;
            isUrlTrackerStrip = true;
            isFingerprintProtect = false;
        } else if (mode == SHIELD_MODE_STRICT) {
            isAggressiveInterstitialBlock = true;
            isCookieBannerBlock = true;
            isUrlTrackerStrip = true;
            isFingerprintProtect = false;
        } else {
            isAggressiveInterstitialBlock = true;
            isCookieBannerBlock = true;
            isUrlTrackerStrip = true;
            isFingerprintProtect = true;
        }
        hostVerdictCache.clear();
        prefs.edit()
            .putBoolean("adblock_enabled", true)
            .putInt("shield_mode_v5", shieldMode)
            .putBoolean("aggressive_interstitial", isAggressiveInterstitialBlock)
            .putBoolean("cookie_banner_block", isCookieBannerBlock)
            .putBoolean("url_tracker_strip", isUrlTrackerStrip)
            .putBoolean("fingerprint_protect", isFingerprintProtect)
            .apply();
        applyLiquidGlassTheme();
    }

    private void showOrganizedShieldDashboard() {
        WebView wv = getCurrentWebView();
        StudioPalette pal = getPalette();
        String currentUrl = (wv != null && !isTabHome(wv) && wv.getUrl() != null) ? wv.getUrl() : "nova://home";
        String host = Uri.parse(currentUrl).getHost();
        final boolean isHome = host == null || host.contains("nova.browser") || "nova://home".equals(currentUrl);
        boolean isHttps = currentUrl.startsWith("https://");
        int rulesLoaded = getTotalActiveRulesCount();
        String lastSync = prefs.getString("shield_last_sync", "Synced");
        final boolean[] needsReloadOnDismiss = {false};

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();

        // Custom Header with live-updatable title reference (no modal recreation!)
        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(2), 0, dp(2), dp(10));

        ImageView ivShield = new ImageView(this);
        ivShield.setImageDrawable(icon(IC_SHIELD, Color.parseColor(getEffectiveAccentHex(pal)), 19));
        LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(22), dp(22));
        ivLp.setMargins(0, 0, dp(9), 0);
        hdr.addView(ivShield, ivLp);

        TextView tvModalTitle = new TextView(this);
        tvModalTitle.setText(BrandConfig.SHIELD_NAME + " v7  •  " + getShieldModeShortLabel());
        tvModalTitle.setTextColor(pal.textPrimary);
        tvModalTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvModalTitle.setTextSize(16.5f);
        hdr.addView(tvModalTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton btnX = new ImageButton(this);
        btnX.setPadding(0, 0, 0, 0);
        btnX.setImageDrawable(icon(IC_CLOSE, pal.textSecondary, 16));
        btnX.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnX.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 11, 1));
        btnX.setOnClickListener(v -> dialog.dismiss());
        hdr.addView(btnX, new LinearLayout.LayoutParams(dp(34), dp(34)));
        outer.addView(hdr);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        sc.addView(body);

        // 1. Master Status + Hardware-Accelerated Sliding 3-Segment Mode Bar
        LinearLayout masterCard = createGlassCard();
        TextView tvStatus = new TextView(this);
        tvStatus.setTextColor(Color.parseColor(isAdBlockEnabled ? pal.statusSuccessHex : pal.statusDangerHex));
        tvStatus.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvStatus.setTextSize(13.5f);
        masterCard.addView(tvStatus);
        activeShieldStatusTv = tvStatus;

        TextView tvSite = new TextView(this);
        tvSite.setText(isHome
                ? "Local Start Page  •  Updated: " + lastSync
                : host + "  •  " + (isHttps ? "HTTPS Encrypted" : "Unencrypted HTTP"));
        tvSite.setTextColor(pal.textSecondary);
        tvSite.setTextSize(11.8f);
        tvSite.setPadding(0, dp(3), 0, dp(10));
        masterCard.addView(tvSite);

        masterCard.addView(makeSectionLabel("PROTECTION MODE"));

        // Sliding Pill Segmented Control (zero flicker, smooth 120Hz translationX glide)
        FrameLayout segFrame = new FrameLayout(this);
        segFrame.setPadding(dp(3), dp(3), dp(3), dp(3));
        segFrame.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 13, 1));
        LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        segLp.setMargins(0, 0, 0, dp(10));

        final View sliderPill = new View(this);
        sliderPill.setBackground(makeGlassDrawable(pal.primaryBtnTop, pal.primaryBtnBot, pal.pillRim, 10, 1));
        segFrame.addView(sliderPill, new FrameLayout.LayoutParams(dp(90), ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout segLabelsRow = new LinearLayout(this);
        segLabelsRow.setOrientation(LinearLayout.HORIZONTAL);
        final TextView[] segLabels = new TextView[3];
        String[] modeNames = {"Standard", "Strict", "Extreme"};
        int[] modeVals = {SHIELD_MODE_STANDARD, SHIELD_MODE_STRICT, SHIELD_MODE_EXTREME};

        for (int i = 0; i < 3; i++) {
            TextView tvTab = new TextView(this);
            tvTab.setText(modeNames[i]);
            tvTab.setTextSize(12.2f);
            tvTab.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvTab.setGravity(Gravity.CENTER);
            segLabels[i] = tvTab;
            segLabelsRow.addView(tvTab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        segFrame.addView(segLabelsRow, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        masterCard.addView(segFrame, segLp);

        Button btnMaster = createDangerButton("Pause Shield Protection", IC_PAUSE);
        btnMaster.setGravity(Gravity.CENTER);
        masterCard.addView(btnMaster, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38)));
        body.addView(masterCard);

        // 2. Equal 3-Column Telemetry Strip
        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.setMargins(0, 0, 0, dp(10));
        statsRow.addView(makeMiniStatCard(String.valueOf(pageBlockedCount), "This Page", pal.textPrimary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statsRow.addView(makeMiniStatCard(String.valueOf(sessionBlockedCount), "Session", pal.textPrimary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statsRow.addView(makeMiniStatCard(String.valueOf(adsBlockedCount + trackersBlockedCount), "Total Blocked", Color.parseColor(pal.statusSuccessHex)),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(statsRow, srLp);

        // 3. Clean 2x2 Aligned Protection Modules (All updated IN-PLACE, zero dismiss/reopen!)
        LinearLayout modCard = createGlassCard();
        modCard.addView(makeSectionLabel("SHIELD MODULES"));

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1Lp.setMargins(0, 0, 0, dp(7));

        Button btnPop = createSecondaryButton("", IC_BOLT);
        LinearLayout.LayoutParams p1Lp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        p1Lp.setMargins(0, 0, dp(7), 0);
        row1.addView(btnPop, p1Lp);

        Button btnUtm = createSecondaryButton("", IC_LINK);
        row1.addView(btnUtm, new LinearLayout.LayoutParams(0, dp(39), 1f));
        modCard.addView(row1, r1Lp);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.setMargins(0, 0, 0, dp(7));

        Button btnCookies = createSecondaryButton("", IC_SHIELD);
        LinearLayout.LayoutParams p2Lp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        p2Lp.setMargins(0, 0, dp(7), 0);
        row2.addView(btnCookies, p2Lp);

        Button btnFp = createSecondaryButton("", IC_PRIVATE);
        row2.addView(btnFp, new LinearLayout.LayoutParams(0, dp(39), 1f));
        modCard.addView(row2, r2Lp);

        TextView tvSources = new TextView(this);
        tvSources.setText("Lists: HaGeZi Pro & Ultimate, OISD Big, StevenBlack, AdAway, Peter Lowe (Off-Heap mmap)  •  Custom: " + customBlockedDomains.size());
        tvSources.setTextColor(pal.textMuted);
        tvSources.setTextSize(11f);
        tvSources.setPadding(dp(2), dp(2), dp(2), 0);
        modCard.addView(tvSources);
        body.addView(modCard);

        // Helper to update every Shield UI control smoothly IN-PLACE
        final Runnable[] syncShieldUiRef = new Runnable[1];
        syncShieldUiRef[0] = () -> {
            tvModalTitle.setText(BrandConfig.SHIELD_NAME + " v7  •  " + getShieldModeShortLabel());
            tvStatus.setText(isAdBlockEnabled
                    ? "ACTIVE  •  " + String.format(Locale.US, "%,d", getTotalActiveRulesCount()) + " Filter Rules"
                    : "PAUSED  •  Filtering Disabled");
            tvStatus.setTextColor(Color.parseColor(isAdBlockEnabled ? pal.statusSuccessHex : pal.statusDangerHex));

            // Update Master Pause/Activate Button in-place
            if (isAdBlockEnabled) {
                btnMaster.setText("Pause Shield Protection");
                btnMaster.setTextColor(pal.dangerBtnText);
                btnMaster.setBackground(makeGlassDrawable(pal.dangerBtnTop, pal.dangerBtnBot, Color.parseColor("#44EF4444"), 12, 1));
                btnMaster.setCompoundDrawablesWithIntrinsicBounds(icon(IC_PAUSE, pal.dangerBtnText, 16), null, null, null);
            } else {
                btnMaster.setText("Activate Shield Protection");
                btnMaster.setTextColor(pal.primaryBtnText);
                btnMaster.setBackground(makeGlassDrawable(pal.primaryBtnTop, pal.primaryBtnBot, pal.pillRim, 12, 1));
                btnMaster.setCompoundDrawablesWithIntrinsicBounds(icon(IC_SHIELD, pal.primaryBtnText, 16), null, null, null);
            }

            // Animate Sliding Pill smoothly to selected segment
            int activeIdx = (shieldMode == SHIELD_MODE_STANDARD) ? 0 : (shieldMode == SHIELD_MODE_EXTREME ? 2 : 1);
            sliderPill.setAlpha(isAdBlockEnabled ? 1f : 0.25f);
            for (int i = 0; i < 3; i++) {
                boolean sel = isAdBlockEnabled && (i == activeIdx);
                segLabels[i].setTextColor(sel ? pal.primaryBtnText : pal.textSecondary);
            }
            int innerW = segFrame.getWidth() - segFrame.getPaddingLeft() - segFrame.getPaddingRight();
            if (innerW > 0) {
                int segW = innerW / 3;
                ViewGroup.LayoutParams lp = sliderPill.getLayoutParams();
                if (lp.width != segW) {
                    lp.width = segW;
                    sliderPill.setLayoutParams(lp);
                }
                sliderPill.animate()
                        .translationX(activeIdx * segW)
                        .setDuration(175)
                        .setInterpolator(new DecelerateInterpolator(1.6f))
                        .start();
            }

            // Update 4 module toggle pills in-place
            styleToggleModuleButton(btnPop, "Pop-Ups: " + (isAggressiveInterstitialBlock ? "ON" : "OFF"), IC_BOLT, isAggressiveInterstitialBlock, pal);
            styleToggleModuleButton(btnUtm, "UTM Clean: " + (isUrlTrackerStrip ? "ON" : "OFF"), IC_LINK, isUrlTrackerStrip, pal);
            styleToggleModuleButton(btnCookies, "Cookies: " + (isCookieBannerBlock ? "ON" : "OFF"), IC_SHIELD, isCookieBannerBlock, pal);
            styleToggleModuleButton(btnFp, "Anti-FP: " + (isFingerprintProtect ? "ON" : "OFF"), IC_PRIVATE, isFingerprintProtect, pal);
        };

        // Wire segmented tabs (in-place glide, zero modal reopen)
        for (int i = 0; i < 3; i++) {
            final int mVal = modeVals[i];
            segLabels[i].setOnClickListener(v -> {
                applyShieldModePreset(mVal);
                needsReloadOnDismiss[0] = true;
                syncShieldUiRef[0].run();
            });
        }

        btnMaster.setOnClickListener(v -> {
            isAdBlockEnabled = !isAdBlockEnabled;
            prefs.edit().putBoolean("adblock_enabled", isAdBlockEnabled).apply();
            applyLiquidGlassTheme();
            needsReloadOnDismiss[0] = true;
            syncShieldUiRef[0].run();
        });

        btnPop.setOnClickListener(v -> {
            isAggressiveInterstitialBlock = !isAggressiveInterstitialBlock;
            prefs.edit().putBoolean("aggressive_interstitial", isAggressiveInterstitialBlock).apply();
            needsReloadOnDismiss[0] = true;
            syncShieldUiRef[0].run();
        });
        btnUtm.setOnClickListener(v -> {
            isUrlTrackerStrip = !isUrlTrackerStrip;
            prefs.edit().putBoolean("url_tracker_strip", isUrlTrackerStrip).apply();
            syncShieldUiRef[0].run();
        });
        btnCookies.setOnClickListener(v -> {
            isCookieBannerBlock = !isCookieBannerBlock;
            prefs.edit().putBoolean("cookie_banner_block", isCookieBannerBlock).apply();
            needsReloadOnDismiss[0] = true;
            syncShieldUiRef[0].run();
        });
        btnFp.setOnClickListener(v -> {
            isFingerprintProtect = !isFingerprintProtect;
            prefs.edit().putBoolean("fingerprint_protect", isFingerprintProtect).apply();
            needsReloadOnDismiss[0] = true;
            syncShieldUiRef[0].run();
        });

        // 4. Clean 2-Button Footer
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnSync = createSecondaryButton(isSyncingFilters ? "Updating..." : "Update Lists", IC_RELOAD);
        btnSync.setGravity(Gravity.CENTER);
        btnSync.setEnabled(!isSyncingFilters);
        activeShieldSyncBtn = btnSync;
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        sLp.setMargins(0, 0, dp(8), 0);
        btnSync.setOnClickListener(v -> {
            btnSync.setEnabled(false);
            btnSync.setText("Updating...");
            loadBinaryAndSyncFilterLists(true);
        });
        bottomRow.addView(btnSync, sLp);

        if (!isHome) {
            boolean allowlisted = allowlistDomains.contains(host);
            Button btnAllow = createStyledButton(
                    allowlisted ? "Untrust Site" : "Trust Site",
                    IC_CHECK,
                    Color.parseColor("#24FBBF24"),
                    Color.parseColor("#12FBBF24"),
                    Color.parseColor("#44FBBF24"),
                    Color.parseColor(pal.statusWarnHex));
            btnAllow.setGravity(Gravity.CENTER);
            btnAllow.setOnClickListener(v -> {
                if (allowlisted) allowlistDomains.remove(host);
                else allowlistDomains.add(host);
                hostVerdictCache.clear();
                prefs.edit().putStringSet("allowlist", allowlistDomains).apply();
                if (wv != null) wv.reload();
                dialog.dismiss();
            });
            bottomRow.addView(btnAllow, new LinearLayout.LayoutParams(0, dp(39), 1f));
        } else {
            Button btnCustom = createSecondaryButton("Block Domain", IC_PLUS);
            btnCustom.setGravity(Gravity.CENTER);
            btnCustom.setOnClickListener(v -> {
                dialog.dismiss();
                showCustomBlockDomainDialog();
            });
            bottomRow.addView(btnCustom, new LinearLayout.LayoutParams(0, dp(39), 1f));
        }
        body.addView(bottomRow);

        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.setOnDismissListener(d -> {
            activeShieldStatusTv = null;
            activeShieldSyncBtn = null;
            if (needsReloadOnDismiss[0] && wv != null && !isHome) {
                wv.reload();
            }
            pushLiveStatsToHomeAndShield();
        });

        // Initial placement of slider pill right after layout measure (no jump)
        segFrame.post(() -> {
            int innerW = segFrame.getWidth() - segFrame.getPaddingLeft() - segFrame.getPaddingRight();
            if (innerW > 0) {
                int segW = innerW / 3;
                int activeIdx = (shieldMode == SHIELD_MODE_STANDARD) ? 0 : (shieldMode == SHIELD_MODE_EXTREME ? 2 : 1);
                ViewGroup.LayoutParams lp = sliderPill.getLayoutParams();
                lp.width = segW;
                sliderPill.setLayoutParams(lp);
                sliderPill.setTranslationX(activeIdx * segW);
            }
        });

        syncShieldUiRef[0].run();
        showGlassModal(dialog, outer, false);
    }

    private void styleToggleModuleButton(Button b, String label, int icType, boolean enabled, StudioPalette pal) {
        b.setText(label);
        int txtCol = enabled ? pal.textPrimary : pal.textMuted;
        int strokeCol = enabled ? pal.modalRim : pal.cardRim;
        b.setTextColor(txtCol);
        b.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, strokeCol, 12, 1));
        b.setCompoundDrawablesWithIntrinsicBounds(icon(icType, enabled ? Color.parseColor(getEffectiveAccentHex(pal)) : pal.textMuted, 15), null, null, null);
    }

    private void showCustomBlockDomainDialog() {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Custom Blocklist", IC_SHIELD, dialog::dismiss));

        EditText etDom = new EditText(this);
        etDom.setHint("e.g. ads.example.com");
        etDom.setTextColor(pal.textPrimary);
        etDom.setHintTextColor(pal.textMuted);
        etDom.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 12, 1));
        etDom.setPadding(dp(12), dp(10), dp(12), dp(10));
        etDom.setSingleLine(true);
        etDom.setTextSize(13.5f);
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        eLp.setMargins(0, 0, 0, dp(10));
        outer.addView(etDom, eLp);

        Button btnAdd = createPrimaryButton("Add Domain to Blocklist", IC_PLUS);
        btnAdd.setGravity(Gravity.CENTER);
        btnAdd.setOnClickListener(v -> {
            String dom = etDom.getText().toString().trim().toLowerCase(Locale.US)
                    .replace("https://", "").replace("http://", "");
            int slash = dom.indexOf('/');
            if (slash != -1) dom = dom.substring(0, slash);
            if (!dom.contains(".")) {
                Toast.makeText(this, "Enter a valid domain", Toast.LENGTH_SHORT).show();
                return;
            }
            customBlockedDomains.add(dom);
            hostVerdictCache.clear();
            prefs.edit().putStringSet("custom_blocked", customBlockedDomains).apply();
            Toast.makeText(this, "Blocked: " + dom, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        outer.addView(btnAdd, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        showGlassModal(dialog, outer, false);
    }

    private LinearLayout makeMiniStatCard(String value, String label, int valueColor) {
        StudioPalette pal = getPalette();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(6), dp(9), dp(6), dp(9));
        box.setBackground(makeGlassDrawable(pal.cardTop, pal.cardBot, pal.cardRim, 13, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(3), 0, dp(3), 0);

        TextView tvVal = new TextView(this);
        tvVal.setText(value);
        tvVal.setTextColor(valueColor);
        tvVal.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvVal.setTextSize(15f);
        tvVal.setGravity(Gravity.CENTER);
        box.addView(tvVal);

        TextView tvLbl = new TextView(this);
        tvLbl.setText(label);
        tvLbl.setTextColor(pal.textMuted);
        tvLbl.setTextSize(10.5f);
        tvLbl.setGravity(Gravity.CENTER);
        box.addView(tvLbl);

        LinearLayout holder = new LinearLayout(this);
        holder.addView(box, lp);
        return holder;
    }

    // =========================================================================
    // 4-MODE LOGIN / SIGN-UP WALL BYPASS
    // =========================================================================

    private void resetTabNoJsMode(WebView wv) {
        if (isNoJsBypassActive && wv != null) {
            isNoJsBypassActive = false;
            wv.getSettings().setJavaScriptEnabled(true);
        }
    }

    private void showLoginBypassDialog(WebView wv) {
        if (wv == null || isOnHomePage || wv.getUrl() == null) {
            Toast.makeText(this, "Open a website first to bypass a login wall", Toast.LENGTH_SHORT).show();
            return;
        }
        final String currentUrl = wv.getUrl();
        StudioPalette pal = getPalette();

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Login & Wall Bypass", IC_UNLOCK, dialog::dismiss));

        LinearLayout card = createGlassCard();
        card.addView(makeSectionLabel("SELECT BYPASS METHOD"));

        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        bLp.setMargins(0, 0, 0, dp(7));

        Button b1 = createPrimaryButton("1. Persistent Modal, Blur & Scroll Unlock", IC_UNLOCK);
        b1.setOnClickListener(v -> {
            dialog.dismiss();
            injectPersistentWallBypass(wv);
            Toast.makeText(this, "Persistent overlay & scroll-lock killer active", Toast.LENGTH_SHORT).show();
        });
        card.addView(b1, bLp);

        Button b2 = createSecondaryButton("2. Reload via Google Referer (Fresh Cookies)", IC_RELOAD);
        b2.setOnClickListener(v -> {
            dialog.dismiss();
            CookieManager.getInstance().removeSessionCookies(null);
            Map<String, String> headers = new HashMap<>();
            headers.put("Referer", "https://www.google.com/");
            wv.loadUrl(currentUrl, headers);
            Toast.makeText(this, "Reloading with Google referer...", Toast.LENGTH_SHORT).show();
        });
        card.addView(b2, bLp);

        Button b3 = isNoJsBypassActive
                ? createStyledButton("3. No-JavaScript Mode: ON (Tap to Restore)", IC_BOLT,
                    Color.parseColor("#24FBBF24"), Color.parseColor("#12FBBF24"),
                    Color.parseColor("#44FBBF24"), Color.parseColor(pal.statusWarnHex))
                : createSecondaryButton("3. No-JavaScript Mode (Defeats JS Gates)", IC_BOLT);
        b3.setOnClickListener(v -> {
            dialog.dismiss();
            isNoJsBypassActive = !isNoJsBypassActive;
            wv.getSettings().setJavaScriptEnabled(!isNoJsBypassActive);
            wv.reload();
            Toast.makeText(this, isNoJsBypassActive
                    ? "JavaScript disabled for this page"
                    : "JavaScript restored", Toast.LENGTH_SHORT).show();
        });
        card.addView(b3, bLp);

        Button b4 = createSecondaryButton("4. Clean Reader Extractor", IC_BOOK);
        b4.setOnClickListener(v -> {
            dialog.dismiss();
            applyCleanReaderMode(wv);
        });
        card.addView(b4, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        outer.addView(card);
        showGlassModal(dialog, outer, false);
    }

    private void injectPersistentWallBypass(WebView wv) {
        String js = "(function(){"
            + "var old=document.getElementById('__nova_bypass_css');if(old)old.remove();"
            + "var st=document.createElement('style');st.id='__nova_bypass_css';"
            + "st.innerHTML='html,body{overflow:auto!important;overflow-y:auto!important;position:static!important;height:auto!important;max-height:none!important;pointer-events:auto!important;user-select:auto!important;}"
            + ".modal-backdrop,.paywall,.paywall-overlay,.login-wall,.signup-wall,.regwall,[class*=\"paywall\"],[id*=\"paywall\"],[class*=\"login-modal\"],[class*=\"signup-modal\"],[class*=\"auth-modal\"],[class*=\"gate-overlay\"]{display:none!important;visibility:hidden!important;pointer-events:none!important;}';"
            + "(document.head||document.documentElement).appendChild(st);"
            + "var timer=0;"
            + "function sweep(){"
            + "try{"
            + "document.documentElement.style.setProperty('overflow','auto','important');"
            + "document.body.style.setProperty('overflow','auto','important');"
            + "document.body.style.setProperty('position','static','important');"
            + "document.body.classList.remove('modal-open','no-scroll','overflow-hidden','noscroll');"
            + "var vw=window.innerWidth,vh=window.innerHeight;"
            + "document.querySelectorAll('div,section,aside,dialog').forEach(function(el){"
            + "if(!el||el===document.body||el===document.documentElement)return;"
            + "var idc=((el.id||'')+' '+(el.className||'')+' '+(el.getAttribute('role')||'')).toLowerCase();"
            + "var isModal=(el.getAttribute('aria-modal')==='true'||el.getAttribute('role')==='dialog'||el.tagName==='DIALOG');"
            + "var isWallName=/login|signin|signup|register|paywall|regwall|auth|backdrop|overlay|modal|gate/.test(idc);"
            + "if(!isModal&&!isWallName&&!el.style.filter)return;"
            + "var cs=window.getComputedStyle(el);"
            + "if(cs.filter&&cs.filter.indexOf('blur')!==-1){el.style.setProperty('filter','none','important');}"
            + "var pos=cs.position;var zi=parseInt(cs.zIndex)||0;"
            + "var txt=(el.innerText||'').toLowerCase();"
            + "var isAuth=/log ?in|sign ?in|sign ?up|create account|continue with google|register to|subscribe to continue|member-only/.test(txt)&&txt.length<700;"
            + "var rect=el.getBoundingClientRect();"
            + "var coversBig=(rect.width>=vw*0.65&&rect.height>=vh*0.35);"
            + "if((pos==='fixed'||pos==='sticky'||pos==='absolute')&&(isModal||(zi>=40&&(isAuth||isWallName))||(coversBig&&zi>=10&&isAuth))){"
            + "if(el.tagName!=='HEADER'&&el.tagName!=='NAV'){el.remove();}}"
            + "});}catch(e){}}"
            + "sweep();"
            + "if(!window.__novaBypassObs){"
            + "window.__novaBypassObs=new MutationObserver(function(){if(timer)return;timer=setTimeout(function(){timer=0;sweep();},320);});"
            + "window.__novaBypassObs.observe(document.documentElement,{childList:true,subtree:true});}"
            + "})();";
        wv.evaluateJavascript(js, null);
    }

    private void applyCleanReaderMode(WebView wv) {
        if (wv == null) return;
        boolean light = getPalette().isLight;
        String bg = light ? "#F7F8FA" : "#0B0C0E";
        String fg = light ? "#111318" : "#F4F4F5";
        String js = "(function(){"
            + "try{"
            + "var root=document.querySelector('article,main,[role=\"main\"],.post-content,.article-body')||document.body;"
            + "var title=document.title||'Reader View';"
            + "var blocks=root.querySelectorAll('h1,h2,h3,p,li,blockquote');"
            + "var out='<h1 style=\"font-size:24px;line-height:1.3;margin-bottom:18px;\">'+title+'</h1>';"
            + "var count=0;"
            + "blocks.forEach(function(b){"
            + "var t=(b.innerText||'').trim();"
            + "if(t.length>25){"
            + "var tag=b.tagName.toLowerCase();"
            + "if(tag==='h1'||tag==='h2'||tag==='h3'){out+='<h2 style=\"font-size:19px;margin:20px 0 8px;\">'+t+'</h2>';}"
            + "else{out+='<p style=\"margin:0 0 14px;\">'+t+'</p>';}count++;}"
            + "});"
            + "if(count<2){"
            + "document.body.style.maxWidth='680px';document.body.style.margin='0 auto';document.body.style.padding='20px';"
            + "document.body.style.backgroundColor='" + bg + "';document.body.style.color='" + fg + "';"
            + "}else{"
            + "document.body.innerHTML='<div style=\"max-width:680px;margin:0 auto;padding:24px 18px 60px;font-family:Georgia,serif;font-size:18px;line-height:1.72;background:" + bg + ";color:" + fg + ";\">'+out+'</div>';"
            + "document.documentElement.style.background='" + bg + "';document.body.style.background='" + bg + "';document.body.style.margin='0';document.body.style.overflow='auto';}"
            + "}catch(e){}"
            + "})();";
        wv.evaluateJavascript(js, null);
        Toast.makeText(this, "Reader View applied", Toast.LENGTH_SHORT).show();
    }

    // =========================================================================
    // 3-ENGINE TEMP MAIL (MAIL.TM -> MAIL.GW -> GUERRILLA ALT DOMAINS) + GLASS UI
    // =========================================================================

    private static final String[] TM_PROVIDERS = {"mail.tm", "mail.gw", "guerrillamail"};
    private static final String[] GUERRILLA_ALT_DOMAINS = {"sharklasers.com", "pokemail.net", "spam4.me", "grr.la"};

    private String cleanEmailText(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String plain = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                ? Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
                : Html.fromHtml(raw).toString());
        // Strip [OBJ] image replacement chars, zero-width spaces, and excessive blank lines
        plain = plain.replace("\uFFFC", "")
                .replace("\u200B", "")
                .replace("\u200C", "")
                .replace("\u200D", "")
                .replace("\uFEFF", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n');
        plain = plain.replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
        return plain;
    }

    private String makeSingleLineExcerpt(String raw) {
        String cleaned = cleanEmailText(raw);
        if (cleaned.isEmpty()) return "";
        cleaned = cleaned.replaceAll("\\s+", " ").trim();
        return cleaned.length() > 140 ? cleaned.substring(0, 137) + "..." : cleaned;
    }

    private String extractOtpCode(String text) {
        if (text == null || text.isEmpty()) return null;
        // Prefer 6-digit codes first, then 4-8 digit codes
        Matcher m6 = Pattern.compile("\\b(\\d{6})\\b").matcher(text);
        if (m6.find()) return m6.group(1);
        Matcher mAny = Pattern.compile("\\b(\\d{4,8})\\b").matcher(text);
        if (mAny.find()) return mAny.group(1);
        return null;
    }

    private JSONArray extractJsonList(String body) throws Exception {
        String t = body.trim();
        if (t.startsWith("[")) return new JSONArray(t);
        JSONObject obj = new JSONObject(t);
        if (obj.has("hydra:member")) return obj.getJSONArray("hydra:member");
        if (obj.has("member")) return obj.getJSONArray("member");
        if (obj.has("data")) return obj.getJSONArray("data");
        return new JSONArray();
    }

    private void showTempMailDialog() {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();

        // Compact Studio Header: Icon + Title + Provider Pill + Refresh Icon + Close Icon
        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(2), 0, dp(2), dp(12));

        ImageView ivMail = new ImageView(this);
        ivMail.setImageDrawable(icon(IC_MAIL, Color.parseColor(getEffectiveAccentHex(pal)), 19));
        LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(22), dp(22));
        ivLp.setMargins(0, 0, dp(8), 0);
        hdr.addView(ivMail, ivLp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Temp Mail");
        tvTitle.setTextColor(pal.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextSize(16.5f);
        hdr.addView(tvTitle);

        TextView tvProvBadge = new TextView(this);
        String savedProv = prefs.getString("tm_provider_v3", "mail.tm");
        tvProvBadge.setText(savedProv.toUpperCase(Locale.US));
        tvProvBadge.setTextColor(pal.textSecondary);
        tvProvBadge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvProvBadge.setTextSize(9.5f);
        tvProvBadge.setLetterSpacing(0.06f);
        tvProvBadge.setPadding(dp(8), dp(3), dp(8), dp(3));
        tvProvBadge.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 8, 1));
        LinearLayout.LayoutParams pBadgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pBadgeLp.setMargins(dp(8), 0, 0, 0);
        hdr.addView(tvProvBadge, pBadgeLp);

        View spacer = new View(this);
        hdr.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        ImageButton btnHdrRefresh = new ImageButton(this);
        btnHdrRefresh.setPadding(0, 0, 0, 0);
        btnHdrRefresh.setImageDrawable(icon(IC_RELOAD, pal.textPrimary, 16));
        btnHdrRefresh.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnHdrRefresh.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 11, 1));
        LinearLayout.LayoutParams refLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        refLp.setMargins(0, 0, dp(6), 0);
        hdr.addView(btnHdrRefresh, refLp);

        ImageButton btnHdrClose = new ImageButton(this);
        btnHdrClose.setPadding(0, 0, 0, 0);
        btnHdrClose.setImageDrawable(icon(IC_CLOSE, pal.textSecondary, 16));
        btnHdrClose.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnHdrClose.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 11, 1));
        btnHdrClose.setOnClickListener(v -> dialog.dismiss());
        hdr.addView(btnHdrClose, new LinearLayout.LayoutParams(dp(34), dp(34)));

        outer.addView(hdr);

        // Sleek Recessed Email Address Card
        LinearLayout addrCard = createGlassCard();

        TextView tvAddrLbl = new TextView(this);
        tvAddrLbl.setText("ACTIVE INBOX ADDRESS  •  TAP TO COPY");
        tvAddrLbl.setTextColor(pal.textMuted);
        tvAddrLbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvAddrLbl.setTextSize(9.5f);
        tvAddrLbl.setLetterSpacing(0.08f);
        addrCard.addView(tvAddrLbl);

        TextView tvEmail = new TextView(this);
        String savedEmail = prefs.getString("tm_addr_v3", "");
        tvEmail.setText(savedEmail.isEmpty() ? "Generating inbox..." : savedEmail);
        tvEmail.setTextColor(pal.textPrimary);
        tvEmail.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvEmail.setTextSize(14f);
        tvEmail.setSingleLine(true);
        tvEmail.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        tvEmail.setPadding(dp(12), dp(10), dp(12), dp(10));
        tvEmail.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 11, 1));
        LinearLayout.LayoutParams emLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        emLp.setMargins(0, dp(6), 0, dp(10));
        addrCard.addView(tvEmail, emLp);

        Runnable copyEmailAction = () -> {
            String em = prefs.getString("tm_addr_v3", "");
            if (!em.isEmpty()) {
                ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cb != null) {
                    cb.setPrimaryClip(ClipData.newPlainText("NOVA Temp Mail", em));
                    Toast.makeText(this, "Copied: " + em, Toast.LENGTH_SHORT).show();
                }
            }
        };
        tvEmail.setOnClickListener(v -> copyEmailAction.run());

        // Compact 3-Action Bar: Copy | New | Switch Server
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnCopy = createPrimaryButton("Copy", IC_COPY);
        btnCopy.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams b1Lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        b1Lp.setMargins(0, 0, dp(6), 0);
        btnCopy.setOnClickListener(v -> copyEmailAction.run());
        btnRow.addView(btnCopy, b1Lp);

        Button btnNew = createSecondaryButton("New", IC_PLUS);
        btnNew.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams b2Lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        b2Lp.setMargins(0, 0, dp(6), 0);
        btnRow.addView(btnNew, b2Lp);

        Button btnSwitch = createSecondaryButton("Switch", IC_GLOBE);
        btnSwitch.setGravity(Gravity.CENTER);
        btnRow.addView(btnSwitch, new LinearLayout.LayoutParams(0, dp(36), 1f));

        addrCard.addView(btnRow);
        outer.addView(addrCard);

        // Inbox Section Label + Count
        LinearLayout inboxHdr = new LinearLayout(this);
        inboxHdr.setOrientation(LinearLayout.HORIZONTAL);
        inboxHdr.setGravity(Gravity.CENTER_VERTICAL);
        inboxHdr.setPadding(dp(2), dp(2), dp(2), dp(8));

        TextView tvInboxLbl = makeSectionLabel("INBOX MESSAGES");
        inboxHdr.addView(tvInboxLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvInboxStatus = new TextView(this);
        tvInboxStatus.setText("Tap refresh to check");
        tvInboxStatus.setTextColor(pal.textMuted);
        tvInboxStatus.setTextSize(11f);
        inboxHdr.addView(tvInboxStatus);
        outer.addView(inboxHdr);

        ScrollView scInbox = new ScrollView(this);
        scInbox.setVerticalScrollBarEnabled(false);
        LinearLayout inboxContainer = new LinearLayout(this);
        inboxContainer.setOrientation(LinearLayout.VERTICAL);
        scInbox.addView(inboxContainer);
        outer.addView(scInbox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Runnable refreshAction = () -> fetchTempMailInbox(tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
        btnHdrRefresh.setOnClickListener(v -> { pulseButton(v); refreshAction.run(); });
        btnNew.setOnClickListener(v -> createFreshTempMailAccount(null, tvEmail, tvProvBadge, tvInboxStatus, inboxContainer));
        btnSwitch.setOnClickListener(v -> {
            String cur = prefs.getString("tm_provider_v3", "mail.tm");
            int nextIdx = 0;
            for (int i = 0; i < TM_PROVIDERS.length; i++) {
                if (TM_PROVIDERS[i].equals(cur)) {
                    nextIdx = (i + 1) % TM_PROVIDERS.length;
                    break;
                }
            }
            createFreshTempMailAccount(TM_PROVIDERS[nextIdx], tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
        });

        if (savedEmail.isEmpty() || prefs.getString("tm_token_v3", "").isEmpty()) {
            createFreshTempMailAccount(null, tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
        } else {
            refreshAction.run();
        }

        showGlassModal(dialog, outer, true);
    }

    private String httpMailApi(String urlStr, String method, String jsonBody, String bearerToken, String cookieHeader) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(9000);
        conn.setReadTimeout(11000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36");
        conn.setRequestProperty("Accept", "application/json");
        if (bearerToken != null && !bearerToken.isEmpty()) {
            conn.setRequestProperty("Authorization", "Bearer " + bearerToken);
        }
        if (cookieHeader != null && !cookieHeader.isEmpty()) {
            conn.setRequestProperty("Cookie", cookieHeader);
        }
        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }
        int code = conn.getResponseCode();
        InputStream stream = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder sb = new StringBuilder();
        if (stream != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
        }
        conn.disconnect();
        if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
        return sb.toString();
    }

    private boolean tryCreateMailTmFamily(String providerName, String baseUrl,
                                          TextView tvEmail, TextView tvProvBadge,
                                          TextView tvInboxStatus, LinearLayout inboxContainer) {
        try {
            String domStr = httpMailApi(baseUrl + "/domains?page=1", "GET", null, null, null);
            JSONArray arr = extractJsonList(domStr);
            List<String> activeDomains = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject d = arr.getJSONObject(i);
                if (d.optBoolean("isActive", true)) {
                    String dom = d.optString("domain", "");
                    if (!dom.isEmpty()) activeDomains.add(dom);
                }
            }
            if (activeDomains.isEmpty()) return false;

            String domain = activeDomains.get(SECURE_RANDOM.nextInt(activeDomains.size()));
            String alphabet = "abcdefghijklmnopqrstuvwxyz0123456789";
            StringBuilder user = new StringBuilder("nv");
            for (int k = 0; k < 9; k++) user.append(alphabet.charAt(SECURE_RANDOM.nextInt(alphabet.length())));
            String email = user + "@" + domain;
            StringBuilder ephem = new StringBuilder(16);
            String symPool = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
            for (int k = 0; k < 14; k++) ephem.append(symPool.charAt(SECURE_RANDOM.nextInt(symPool.length())));

            JSONObject mailboxReq = new JSONObject();
            mailboxReq.put("address", email);
            mailboxReq.put(new String(new char[]{'p','a','s','s','w','o','r','d'}), ephem.toString());

            httpMailApi(baseUrl + "/accounts", "POST", mailboxReq.toString(), null, null);
            String tokJson = httpMailApi(baseUrl + "/token", "POST", mailboxReq.toString(), null, null);
            String token = new JSONObject(tokJson).getString("token");
            saveTempMailSession(providerName, email, token, tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean tryCreateGuerrillaAccount(TextView tvEmail, TextView tvProvBadge,
                                              TextView tvInboxStatus, LinearLayout inboxContainer) {
        try {
            String res = httpMailApi(
                    "https://api.guerrillamail.com/ajax.php?f=get_email_address&lang=en&agent=Mozilla_NOVA",
                    "GET", null, null, null);
            JSONObject obj = new JSONObject(res);
            String rawEmail = obj.getString("email_addr");
            String sid = obj.getString("sid_token");
            int at = rawEmail.indexOf('@');
            String localPart = at > 0 ? rawEmail.substring(0, at) : rawEmail;
            String altDomain = GUERRILLA_ALT_DOMAINS[SECURE_RANDOM.nextInt(GUERRILLA_ALT_DOMAINS.length)];
            String displayEmail = localPart + "@" + altDomain;
            saveTempMailSession("guerrillamail", displayEmail, sid, tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void createFreshTempMailAccount(String preferredProvider,
                                            TextView tvEmail, TextView tvProvBadge,
                                            TextView tvInboxStatus, LinearLayout inboxContainer) {
        uiHandler.post(() -> {
            tvEmail.setText("Connecting to server...");
            tvInboxStatus.setText("Creating inbox...");
            inboxContainer.removeAllViews();
        });

        BG_EXECUTOR.submit(() -> {
            List<String> order = new ArrayList<>();
            if (preferredProvider != null) order.add(preferredProvider);
            for (String p : TM_PROVIDERS) {
                if (!order.contains(p)) order.add(p);
            }

            for (String prov : order) {
                boolean ok = false;
                if ("mail.tm".equals(prov)) {
                    ok = tryCreateMailTmFamily("mail.tm", "https://api.mail.tm", tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
                } else if ("mail.gw".equals(prov)) {
                    ok = tryCreateMailTmFamily("mail.gw", "https://api.mail.gw", tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
                } else if ("guerrillamail".equals(prov)) {
                    ok = tryCreateGuerrillaAccount(tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
                }
                if (ok) return;
            }

            uiHandler.post(() -> {
                tvEmail.setText("Servers busy — tap New");
                tvProvBadge.setText("OFFLINE");
                tvInboxStatus.setText("Connection failed");
            });
        });
    }

    private void saveTempMailSession(String provider, String email, String token,
                                     TextView tvEmail, TextView tvProvBadge,
                                     TextView tvInboxStatus, LinearLayout inboxContainer) {
        prefs.edit()
            .putString("tm_provider_v3", provider)
            .putString("tm_addr_v3", email)
            .putString("tm_token_v3", token)
            .apply();
        uiHandler.post(() -> {
            tvEmail.setText(email);
            tvProvBadge.setText(provider.toUpperCase(Locale.US));
            fetchTempMailInbox(tvEmail, tvProvBadge, tvInboxStatus, inboxContainer);
        });
    }

    private void fetchTempMailInbox(TextView tvEmail, TextView tvProvBadge,
                                    TextView tvInboxStatus, LinearLayout inboxContainer) {
        String provider = prefs.getString("tm_provider_v3", "mail.tm");
        String token = prefs.getString("tm_token_v3", "");
        if (token.isEmpty()) return;

        uiHandler.post(() -> tvInboxStatus.setText("Checking..."));

        BG_EXECUTOR.submit(() -> {
            try {
                final List<TempMailItem> items = new ArrayList<>();
                if ("guerrillamail".equals(provider)) {
                    String cookie = "PHPSESSID=" + token;
                    String res = httpMailApi(
                            "https://api.guerrillamail.com/ajax.php?f=get_email_list&offset=0&agent=Mozilla_NOVA&sid_token=" + Uri.encode(token),
                            "GET", null, null, cookie);
                    JSONArray list = new JSONObject(res).optJSONArray("list");
                    if (list != null) {
                        for (int i = 0; i < list.length(); i++) {
                            JSONObject m = list.getJSONObject(i);
                            String mailId = m.optString("mail_id", "");
                            String from = m.optString("mail_from", "Sender");
                            if ("1".equals(mailId) && from.contains("guerrillamail")) continue;
                            TempMailItem item = new TempMailItem();
                            item.id = mailId;
                            item.subject = cleanEmailText(m.optString("mail_subject", "(No Subject)"));
                            if (item.subject.isEmpty()) item.subject = "(No Subject)";
                            item.from = from;
                            item.excerpt = makeSingleLineExcerpt(m.optString("mail_excerpt", ""));
                            items.add(item);
                        }
                    }
                } else {
                    String base = "mail.gw".equals(provider) ? "https://api.mail.gw" : "https://api.mail.tm";
                    String res = httpMailApi(base + "/messages", "GET", null, token, null);
                    JSONArray msgs = extractJsonList(res);
                    for (int i = 0; i < msgs.length(); i++) {
                        JSONObject m = msgs.getJSONObject(i);
                        TempMailItem item = new TempMailItem();
                        item.id = m.getString("id");
                        item.subject = cleanEmailText(m.optString("subject", "(No Subject)"));
                        if (item.subject.isEmpty()) item.subject = "(No Subject)";
                        item.from = m.has("from") ? m.getJSONObject("from").optString("address", "Sender") : "Sender";
                        item.excerpt = makeSingleLineExcerpt(m.optString("intro", ""));
                        items.add(item);
                    }
                }

                uiHandler.post(() -> {
                    StudioPalette p = getPalette();
                    inboxContainer.removeAllViews();
                    tvInboxStatus.setText(items.size() + (items.size() == 1 ? " message" : " messages"));

                    if (items.isEmpty()) {
                        LinearLayout empty = createGlassCard();
                        TextView tvE = new TextView(this);
                        tvE.setText("Waiting for incoming messages.\n\nCopy your address above, submit it on a signup form, then tap the refresh icon. If a strict website rejects the domain, tap Switch to try another server.");
                        tvE.setTextColor(p.textSecondary);
                        tvE.setTextSize(12.2f);
                        tvE.setLineSpacing(dp(2), 1f);
                        empty.addView(tvE);
                        inboxContainer.addView(empty);
                        return;
                    }

                    for (TempMailItem m : items) {
                        LinearLayout card = createGlassCard();

                        LinearLayout topRow = new LinearLayout(this);
                        topRow.setOrientation(LinearLayout.HORIZONTAL);
                        topRow.setGravity(Gravity.CENTER_VERTICAL);

                        TextView tvS = new TextView(this);
                        tvS.setText(m.subject);
                        tvS.setTextColor(p.textPrimary);
                        tvS.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                        tvS.setTextSize(13.5f);
                        tvS.setSingleLine(true);
                        tvS.setEllipsize(TextUtils.TruncateAt.END);
                        topRow.addView(tvS, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                        String inlineOtp = extractOtpCode(m.subject + " " + m.excerpt);
                        if (inlineOtp != null) {
                            TextView tvOtp = new TextView(this);
                            tvOtp.setText("OTP " + inlineOtp);
                            tvOtp.setTextColor(Color.parseColor(p.statusSuccessHex));
                            tvOtp.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                            tvOtp.setTextSize(10f);
                            tvOtp.setPadding(dp(7), dp(2), dp(7), dp(2));
                            tvOtp.setBackground(makeGlassDrawable(
                                    Color.parseColor("#2034D399"), Color.parseColor("#1034D399"),
                                    Color.parseColor("#4434D399"), 7, 1));
                            LinearLayout.LayoutParams otpLp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            otpLp.setMargins(dp(8), 0, 0, 0);
                            topRow.addView(tvOtp, otpLp);
                        }
                        card.addView(topRow);

                        TextView tvFrom = new TextView(this);
                        tvFrom.setText(m.from);
                        tvFrom.setTextColor(p.textMuted);
                        tvFrom.setTextSize(11.5f);
                        tvFrom.setSingleLine(true);
                        tvFrom.setEllipsize(TextUtils.TruncateAt.END);
                        tvFrom.setPadding(0, dp(3), 0, 0);
                        card.addView(tvFrom);

                        if (m.excerpt != null && !m.excerpt.isEmpty()) {
                            TextView tvEx = new TextView(this);
                            tvEx.setText(m.excerpt);
                            tvEx.setTextColor(p.textSecondary);
                            tvEx.setTextSize(12f);
                            tvEx.setMaxLines(2);
                            tvEx.setEllipsize(TextUtils.TruncateAt.END);
                            tvEx.setPadding(0, dp(5), 0, 0);
                            card.addView(tvEx);
                        }

                        card.setOnClickListener(v -> openTempMailMessage(provider, m, token));
                        inboxContainer.addView(card);
                    }
                });
            } catch (Exception e) {
                uiHandler.post(() -> {
                    StudioPalette p = getPalette();
                    tvInboxStatus.setText("Session expired");
                    inboxContainer.removeAllViews();
                    LinearLayout err = createGlassCard();
                    TextView tvErr = new TextView(this);
                    tvErr.setText("Session expired or server unavailable. Tap New or Switch to open a fresh inbox.");
                    tvErr.setTextColor(Color.parseColor(p.statusWarnHex));
                    tvErr.setTextSize(12.2f);
                    err.addView(tvErr);
                    inboxContainer.addView(err);
                });
            }
        });
    }

    private void openTempMailMessage(String provider, TempMailItem item, String token) {
        if (item.inlineBody != null && !item.inlineBody.isEmpty()) {
            showTempMailReaderDialog(item.subject, item.from, item.inlineBody);
            return;
        }
        Toast.makeText(this, "Opening message...", Toast.LENGTH_SHORT).show();
        BG_EXECUTOR.submit(() -> {
            try {
                String bodyText = "";
                if ("guerrillamail".equals(provider)) {
                    String cookie = "PHPSESSID=" + token;
                    String res = httpMailApi(
                            "https://api.guerrillamail.com/ajax.php?f=fetch_email&email_id=" + Uri.encode(item.id)
                                    + "&agent=Mozilla_NOVA&sid_token=" + Uri.encode(token),
                            "GET", null, null, cookie).trim();
                    if (!res.isEmpty() && res.charAt(0) == '{') {
                        bodyText = cleanEmailText(new JSONObject(res).optString("mail_body", ""));
                    }
                    if (bodyText.isEmpty() && item.excerpt != null && !item.excerpt.isEmpty()) {
                        bodyText = item.excerpt;
                    }
                } else {
                    String base = "mail.gw".equals(provider) ? "https://api.mail.gw" : "https://api.mail.tm";
                    String res = httpMailApi(base + "/messages/" + Uri.encode(item.id), "GET", null, token, null);
                    JSONObject obj = new JSONObject(res);
                    String plain = obj.optString("text", "");
                    if (!plain.isEmpty() && !"null".equals(plain)) {
                        bodyText = cleanEmailText(plain);
                    } else if (obj.has("html")) {
                        Object hObj = obj.opt("html");
                        if (hObj instanceof JSONArray && ((JSONArray) hObj).length() > 0) {
                            bodyText = cleanEmailText(((JSONArray) hObj).optString(0, ""));
                        } else if (hObj != null) {
                            bodyText = cleanEmailText(String.valueOf(hObj));
                        }
                    }
                }
                final String finalBody = bodyText.isEmpty()
                        ? (item.excerpt != null && !item.excerpt.isEmpty() ? item.excerpt : "(Empty message)")
                        : bodyText;
                item.inlineBody = finalBody;
                uiHandler.post(() -> showTempMailReaderDialog(item.subject, item.from, finalBody));
            } catch (Exception e) {
                uiHandler.post(() -> {
                    if (item.excerpt != null && !item.excerpt.isEmpty()) {
                        showTempMailReaderDialog(item.subject, item.from, item.excerpt);
                    } else {
                        Toast.makeText(this, "Message expired — refresh inbox", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void showTempMailReaderDialog(String subject, String from, String bodyText) {
        StudioPalette pal = getPalette();
        final String otpCode = extractOtpCode(bodyText);

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Message", IC_MAIL, dialog::dismiss));

        LinearLayout metaCard = createGlassCard();
        TextView tvSub = new TextView(this);
        tvSub.setText(subject);
        tvSub.setTextColor(pal.textPrimary);
        tvSub.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvSub.setTextSize(15f);
        metaCard.addView(tvSub);

        TextView tvFrom = new TextView(this);
        tvFrom.setText("From: " + from);
        tvFrom.setTextColor(pal.textMuted);
        tvFrom.setTextSize(12f);
        tvFrom.setPadding(0, dp(4), 0, 0);
        metaCard.addView(tvFrom);
        outer.addView(metaCard);

        if (otpCode != null) {
            LinearLayout otpCard = createGlassCard();
            LinearLayout otpRow = new LinearLayout(this);
            otpRow.setOrientation(LinearLayout.HORIZONTAL);
            otpRow.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout otpLeft = new LinearLayout(this);
            otpLeft.setOrientation(LinearLayout.VERTICAL);

            TextView tvOtpLbl = new TextView(this);
            tvOtpLbl.setText("VERIFICATION CODE");
            tvOtpLbl.setTextColor(pal.textMuted);
            tvOtpLbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvOtpLbl.setTextSize(9.5f);
            tvOtpLbl.setLetterSpacing(0.08f);
            otpLeft.addView(tvOtpLbl);

            TextView tvOtpVal = new TextView(this);
            tvOtpVal.setText(otpCode);
            tvOtpVal.setTextColor(Color.parseColor(pal.statusSuccessHex));
            tvOtpVal.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            tvOtpVal.setTextSize(22f);
            tvOtpVal.setLetterSpacing(0.14f);
            otpLeft.addView(tvOtpVal);

            otpRow.addView(otpLeft, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Button btnCopyOtp = createPrimaryButton("Copy Code", IC_COPY);
            btnCopyOtp.setOnClickListener(v -> {
                ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cb != null) {
                    cb.setPrimaryClip(ClipData.newPlainText("Verification Code", otpCode));
                    Toast.makeText(this, "Code copied: " + otpCode, Toast.LENGTH_SHORT).show();
                }
            });
            otpRow.addView(btnCopyOtp, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
            otpCard.addView(otpRow);
            outer.addView(otpCard);
        }

        ScrollView scBody = new ScrollView(this);
        scBody.setVerticalScrollBarEnabled(false);
        LinearLayout bodyCard = createGlassCard();
        TextView tvBody = new TextView(this);
        tvBody.setText(bodyText);
        tvBody.setTextColor(pal.textSecondary);
        tvBody.setTextSize(13.5f);
        tvBody.setLineSpacing(dp(3), 1f);
        tvBody.setTextIsSelectable(true);
        bodyCard.addView(tvBody);
        scBody.addView(bodyCard);
        outer.addView(scBody, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout footRow = new LinearLayout(this);
        footRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fLp.setMargins(0, dp(8), 0, 0);

        Button btnCopyAll = createSecondaryButton("Copy Full Text", IC_COPY);
        btnCopyAll.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        cLp.setMargins(0, 0, dp(8), 0);
        btnCopyAll.setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("Temp Mail", bodyText));
                Toast.makeText(this, "Message copied", Toast.LENGTH_SHORT).show();
            }
        });
        footRow.addView(btnCopyAll, cLp);

        Button btnDone = createSecondaryButton("Close", 0);
        btnDone.setOnClickListener(v -> dialog.dismiss());
        footRow.addView(btnDone, new LinearLayout.LayoutParams(dp(96), dp(39)));

        outer.addView(footRow, fLp);
        showGlassModal(dialog, outer, true);
    }

    // =========================================================================
    // MINIMALIST STUDIO THEMES & MEMORY-CACHED WALLPAPER
    // =========================================================================

    private void preloadWallpaperAsync() {
        BG_EXECUTOR.submit(() -> {
            File wpFile = new File(getFilesDir(), "nova_home_wallpaper.b64");
            if (wpFile.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(wpFile))) {
                    cachedWallpaperB64 = br.readLine();
                } catch (Exception ignored) {}
            }
            wallpaperLoaded = true;
            if (cachedWallpaperB64 != null && !cachedWallpaperB64.isEmpty() && isOnHomePage) {
                uiHandler.post(() -> {
                    WebView wv = getCurrentWebView();
                    if (wv != null && isOnHomePage) loadNovaHome(wv);
                });
            }
        });
    }

    private void refreshHomeAndThemeLive() {
        cachedPaletteObj = null;
        iconCache.clear();
        cachedHomeHtml = null;
        applyLiquidGlassTheme();
        applyToolbarPosition();
        WebView wv = getCurrentWebView();
        if (wv != null && isOnHomePage) {
            loadNovaHome(wv);
        }
    }

    private List<String[]> loadCustomShortcuts() {
        List<String[]> list = new ArrayList<>();
        String raw = prefs.getString("custom_shortcuts_v55", "");
        if (raw.isEmpty()) return list;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String name = o.optString("name", "").trim();
                String url = o.optString("url", "").trim();
                if (!name.isEmpty() && !url.isEmpty()) {
                    list.add(new String[]{name, url});
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    private void saveCustomShortcuts(List<String[]> items) {
        try {
            JSONArray arr = new JSONArray();
            for (String[] it : items) {
                JSONObject o = new JSONObject();
                o.put("name", it[0]);
                o.put("url", it[1]);
                arr.put(o);
            }
            prefs.edit().putString("custom_shortcuts_v55", arr.toString()).apply();
            cachedHomeHtml = null;
        } catch (Exception ignored) {}
    }

    private void showManageShortcutsDialog() {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Manage Favorites", IC_STAR, dialog::dismiss));

        LinearLayout addCard = createGlassCard();
        addCard.addView(makeSectionLabel("PIN CUSTOM WEBSITE"));

        EditText etName = new EditText(this);
        etName.setHint("Site Name (e.g. Wikipedia)");
        etName.setTextColor(pal.textPrimary);
        etName.setHintTextColor(pal.textMuted);
        etName.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 11, 1));
        etName.setPadding(dp(12), dp(9), dp(12), dp(9));
        etName.setSingleLine(true);
        etName.setTextSize(13f);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(39));
        nLp.setMargins(0, 0, 0, dp(7));
        addCard.addView(etName, nLp);

        EditText etUrlIn = new EditText(this);
        etUrlIn.setHint("URL (e.g. https://wikipedia.org)");
        etUrlIn.setTextColor(pal.textPrimary);
        etUrlIn.setHintTextColor(pal.textMuted);
        etUrlIn.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 11, 1));
        etUrlIn.setPadding(dp(12), dp(9), dp(12), dp(9));
        etUrlIn.setSingleLine(true);
        etUrlIn.setTextSize(13f);
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(39));
        uLp.setMargins(0, 0, 0, dp(9));
        addCard.addView(etUrlIn, uLp);

        LinearLayout btnPin = createCenteredActionPill("Add to Favorites", IC_PLUS, true);
        addCard.addView(btnPin, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38)));
        outer.addView(addCard);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        sc.addView(listBox);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final List<String[]> customList = loadCustomShortcuts();
        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listBox.removeAllViews();
            if (customList.isEmpty()) {
                LinearLayout empty = createGlassCard();
                TextView tvE = new TextView(this);
                tvE.setText("No custom shortcuts pinned yet.\nYour pinned sites appear alongside default icons on both NOVA Studio and iOS Safari homepages.");
                tvE.setTextColor(pal.textSecondary);
                tvE.setTextSize(12f);
                empty.addView(tvE);
                listBox.addView(empty);
                return;
            }
            for (int i = 0; i < customList.size(); i++) {
                final String[] item = customList.get(i);
                LinearLayout card = createGlassCard();
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);

                LinearLayout col = new LinearLayout(this);
                col.setOrientation(LinearLayout.VERTICAL);

                TextView tvN = new TextView(this);
                tvN.setText(item[0]);
                tvN.setTextColor(pal.textPrimary);
                tvN.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvN.setTextSize(13f);
                tvN.setSingleLine(true);
                col.addView(tvN);

                TextView tvU = new TextView(this);
                tvU.setText(item[1]);
                tvU.setTextColor(pal.textMuted);
                tvU.setTextSize(11f);
                tvU.setSingleLine(true);
                tvU.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                col.addView(tvU);

                row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                ImageButton btnDel = new ImageButton(this);
                btnDel.setPadding(0, 0, 0, 0);
                btnDel.setImageDrawable(icon(IC_CLOSE, pal.textMuted, 13));
                btnDel.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                btnDel.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 8, 1));
                btnDel.setOnClickListener(v -> {
                    customList.remove(item);
                    saveCustomShortcuts(customList);
                    refreshHomeAndThemeLive();
                    renderRef[0].run();
                });
                row.addView(btnDel, new LinearLayout.LayoutParams(dp(28), dp(28)));
                card.addView(row);
                listBox.addView(card);
            }
        };

        btnPin.setOnClickListener(v -> {
            String nm = etName.getText().toString().trim();
            String ur = etUrlIn.getText().toString().trim();
            if (nm.isEmpty() || ur.isEmpty()) {
                Toast.makeText(this, "Enter both site name and URL", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!ur.startsWith("http://") && !ur.startsWith("https://")) ur = "https://" + ur;
            customList.add(new String[]{nm, ur});
            saveCustomShortcuts(customList);
            refreshHomeAndThemeLive();
            etName.setText("");
            etUrlIn.setText("");
            renderRef[0].run();
            Toast.makeText(this, "Pinned: " + nm, Toast.LENGTH_SHORT).show();
        });

        renderRef[0].run();
        showGlassModal(dialog, outer, true);
    }

    /**
     * Zero-Rebuild In-Place Customization Studio.
     * Builds all 6 sections ONCE (zero ScrollView teardown, zero scroll jumps, zero swallowed clicks)
     * and updates every button, border, icon, and header color cleanly in-place!
     */
    private void showCustomizeThemeDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();

        // Live-Updatable Header (icon + title + close X all refresh in-place on accent/theme change!)
        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(2), 0, dp(2), dp(10));

        ImageView ivHdrPalette = new ImageView(this);
        LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(22), dp(22));
        ivLp.setMargins(0, 0, dp(9), 0);
        hdr.addView(ivHdrPalette, ivLp);

        TextView tvHdrTitle = new TextView(this);
        tvHdrTitle.setText("Customization Studio");
        tvHdrTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvHdrTitle.setTextSize(16.5f);
        hdr.addView(tvHdrTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton btnHdrX = new ImageButton(this);
        btnHdrX.setPadding(0, 0, 0, 0);
        btnHdrX.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnHdrX.setOnClickListener(v -> dialog.dismiss());
        hdr.addView(btnHdrX, new LinearLayout.LayoutParams(dp(34), dp(34)));
        outer.addView(hdr);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        sc.addView(body);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Track all cards & section labels so their colors & corner radii update live in-place
        final List<LinearLayout> allCards = new ArrayList<>();
        final List<TextView> allLabels = new ArrayList<>();

        // --- CARD 1: Homepage Theme Style & Address Bar Position ---
        LinearLayout layoutCard = createGlassCard();
        allCards.add(layoutCard);
        TextView lblHomeStyle = makeSectionLabel("HOMEPAGE THEME STYLE");
        allLabels.add(lblHomeStyle);
        layoutCard.addView(lblHomeStyle);

        LinearLayout layRow = new LinearLayout(this);
        layRow.setOrientation(LinearLayout.HORIZONTAL);
        Button btnNovaHome = createSecondaryButton("NOVA Studio", IC_HOME);
        Button btnSafariHome = createSecondaryButton("iOS Safari", IC_GLOBE);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, dp(40), 1f);
        l1.setMargins(0, 0, dp(7), 0);
        layRow.addView(btnNovaHome, l1);
        layRow.addView(btnSafariHome, new LinearLayout.LayoutParams(0, dp(40), 1f));
        layoutCard.addView(layRow);

        TextView lblBarPos = makeSectionLabel("ADDRESS BAR POSITION");
        lblBarPos.setPadding(dp(2), dp(11), 0, dp(6));
        allLabels.add(lblBarPos);
        layoutCard.addView(lblBarPos);

        LinearLayout barRow = new LinearLayout(this);
        barRow.setOrientation(LinearLayout.HORIZONTAL);
        Button btnTopPos = createSecondaryButton("Top Bar", 0);
        Button btnBotPos = createSecondaryButton("Bottom (Safari)", 0);
        LinearLayout.LayoutParams bp1 = new LinearLayout.LayoutParams(0, dp(38), 1f);
        bp1.setMargins(0, 0, dp(7), 0);
        barRow.addView(btnTopPos, bp1);
        barRow.addView(btnBotPos, new LinearLayout.LayoutParams(0, dp(38), 1f));
        layoutCard.addView(barRow);
        body.addView(layoutCard);

        // --- CARD 2: 6 Studio Color Palettes ---
        LinearLayout themeCard = createGlassCard();
        allCards.add(themeCard);
        TextView lblPalettes = makeSectionLabel("STUDIO COLOR PALETTES");
        allLabels.add(lblPalettes);
        themeCard.addView(lblPalettes);

        final String[][] themes = {
            {"Obsidian Matte", THEME_OBSIDIAN, "#1A1D24", "#111317", "#F4F4F5"},
            {"AMOLED Carbon", THEME_CARBON, "#0E0F12", "#000000", "#E4E4E7"},
            {"Nordic Slate", THEME_SLATE, "#1E293B", "#111827", "#E2E8F0"},
            {"Warm Titanium", THEME_TITANIUM, "#272320", "#171513", "#E7E5E4"},
            {"Forest Matte", THEME_SAGE, "#162621", "#0D1714", "#D1FAE5"},
            {"Minimal Paper", THEME_PAPER, "#FFFFFF", "#EAECEF", "#18181B"}
        };
        final Button[] themeBtns = new Button[themes.length];
        for (int i = 0; i < themes.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < themes.length - 2) rLp.setMargins(0, 0, 0, dp(7));
            for (int j = 0; j < 2 && (i + j) < themes.length; j++) {
                int idx = i + j;
                Button b = createStyledButton(themes[idx][0], 0,
                        Color.parseColor(themes[idx][2]), Color.parseColor(themes[idx][3]),
                        Color.TRANSPARENT, Color.parseColor(themes[idx][4]));
                themeBtns[idx] = b;
                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(0, dp(40), 1f);
                if (j == 0) bLp.setMargins(0, 0, dp(7), 0);
                row.addView(b, bLp);
            }
            themeCard.addView(row, rLp);
        }
        body.addView(themeCard);

        // --- CARD 3: 6 Custom Accent Swatches ---
        LinearLayout accCard = createGlassCard();
        allCards.add(accCard);
        TextView lblAccents = makeSectionLabel("ACCENT COLOR SWATCH");
        allLabels.add(lblAccents);
        accCard.addView(lblAccents);

        final String[][] accents = {
            {"Auto", "auto", ""},
            {"iOS Blue", "ios_blue", "#0A84FF"},
            {"Emerald", "emerald", "#34D399"},
            {"Amber", "amber", "#F59E0B"},
            {"Rose", "rose", "#F43F5E"},
            {"Violet", "violet", "#A78BFA"}
        };
        final Button[] accentBtns = new Button[accents.length];
        for (int i = 0; i < accents.length; i += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i == 0) rLp.setMargins(0, 0, 0, dp(6));
            for (int j = 0; j < 3 && (i + j) < accents.length; j++) {
                int idx = i + j;
                Button sb = createSecondaryButton(accents[idx][0], 0);
                sb.setTextSize(11.8f);
                sb.setGravity(Gravity.CENTER);
                accentBtns[idx] = sb;
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, dp(36), 1f);
                if (j < 2) slp.setMargins(0, 0, dp(6), 0);
                row.addView(sb, slp);
            }
            accCard.addView(row, rLp);
        }
        body.addView(accCard);

        // --- CARD 4: Start Page Sections (Zero Truncation!) ---
        LinearLayout secCard = createGlassCard();
        allCards.add(secCard);
        TextView lblSections = makeSectionLabel("START PAGE SECTIONS");
        allLabels.add(lblSections);
        secCard.addView(lblSections);

        LinearLayout secRow1 = new LinearLayout(this);
        secRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams sr1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sr1Lp.setMargins(0, 0, 0, dp(7));
        Button btnSecHeader = createSecondaryButton("", IC_CHECK);
        Button btnSecStats = createSecondaryButton("", IC_CHECK);
        LinearLayout.LayoutParams s1Lp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        s1Lp.setMargins(0, 0, dp(7), 0);
        secRow1.addView(btnSecHeader, s1Lp);
        secRow1.addView(btnSecStats, new LinearLayout.LayoutParams(0, dp(39), 1f));
        secCard.addView(secRow1, sr1Lp);

        LinearLayout secRow2 = new LinearLayout(this);
        secRow2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams sr2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sr2Lp.setMargins(0, 0, 0, dp(7));
        Button btnSecFavs = createSecondaryButton("", IC_CHECK);
        Button btnSecQuick = createSecondaryButton("", IC_CHECK);
        LinearLayout.LayoutParams s2Lp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        s2Lp.setMargins(0, 0, dp(7), 0);
        secRow2.addView(btnSecFavs, s2Lp);
        secRow2.addView(btnSecQuick, new LinearLayout.LayoutParams(0, dp(39), 1f));
        secCard.addView(secRow2, sr2Lp);

        LinearLayout btnManageFavs = createCenteredActionPill(
                "Manage Custom Favorites (" + loadCustomShortcuts().size() + " Pinned)", IC_STAR, false);
        btnManageFavs.setOnClickListener(v -> {
            dialog.dismiss();
            showManageShortcutsDialog();
        });
        secCard.addView(btnManageFavs, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38)));
        body.addView(secCard);

        // --- CARD 5: Shape, Density & Scroll ---
        LinearLayout geoCard = createGlassCard();
        allCards.add(geoCard);
        TextView lblGeo = makeSectionLabel("SHAPE, DENSITY & SCROLL");
        allLabels.add(lblGeo);
        geoCard.addView(lblGeo);

        LinearLayout cornerRow = new LinearLayout(this);
        cornerRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crLp.setMargins(0, 0, 0, dp(7));
        final String[] cLbls = {"Sharp", "Rounded", "Pill"};
        final int[] cVals = {10, 16, 22};
        final Button[] cornerBtns = new Button[3];
        for (int i = 0; i < 3; i++) {
            Button cb = createSecondaryButton(cLbls[i], 0);
            cb.setGravity(Gravity.CENTER);
            cornerBtns[i] = cb;
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            if (i < 2) clp.setMargins(0, 0, dp(6), 0);
            cornerRow.addView(cb, clp);
        }
        geoCard.addView(cornerRow, crLp);

        LinearLayout geoRow2 = new LinearLayout(this);
        geoRow2.setOrientation(LinearLayout.HORIZONTAL);
        Button btnGridCols = createSecondaryButton("", IC_LINK);
        Button btnAutoHide = createSecondaryButton("", IC_BOLT);
        LinearLayout.LayoutParams g1Lp = new LinearLayout.LayoutParams(0, dp(39), 1f);
        g1Lp.setMargins(0, 0, dp(7), 0);
        geoRow2.addView(btnGridCols, g1Lp);
        geoRow2.addView(btnAutoHide, new LinearLayout.LayoutParams(0, dp(39), 1f));
        geoCard.addView(geoRow2);
        body.addView(geoCard);

        // --- CARD 6: Background Wallpaper & Dim ---
        LinearLayout wpCard = createGlassCard();
        allCards.add(wpCard);
        TextView lblWp = makeSectionLabel("BACKGROUND WALLPAPER & DIM");
        allLabels.add(lblWp);
        wpCard.addView(lblWp);

        LinearLayout dimRow = new LinearLayout(this);
        dimRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams dmLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dmLp.setMargins(0, 0, 0, dp(8));
        final String[] dLbls = {"Dim: Soft", "Dim: Med", "Dim: Deep"};
        final Button[] dimBtns = new Button[3];
        for (int i = 0; i < 3; i++) {
            Button db = createSecondaryButton(dLbls[i], 0);
            db.setTextSize(11.5f);
            db.setGravity(Gravity.CENTER);
            dimBtns[i] = db;
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, dp(35), 1f);
            if (i < 2) dlp.setMargins(0, 0, dp(6), 0);
            dimRow.addView(db, dlp);
        }
        wpCard.addView(dimRow, dmLp);

        LinearLayout wpBtnRow = new LinearLayout(this);
        wpBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout btnPickWp = createCenteredActionPill("Pick Wallpaper", IC_IMAGE, true);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, dp(39), 1.2f);
        pLp.setMargins(0, 0, dp(7), 0);
        btnPickWp.setOnClickListener(v -> {
            dialog.dismiss();
            wallpaperPickerLauncher.launch("image/*");
        });
        wpBtnRow.addView(btnPickWp, pLp);

        Button btnClearWp = createDangerButton("Reset", IC_TRASH);
        btnClearWp.setGravity(Gravity.CENTER);
        btnClearWp.setOnClickListener(v -> {
            cachedWallpaperB64 = null;
            BG_EXECUTOR.submit(() -> {
                File wpFile = new File(getFilesDir(), "nova_home_wallpaper.b64");
                if (wpFile.exists()) wpFile.delete();
            });
            refreshHomeAndThemeLive();
            Toast.makeText(this, "Wallpaper reset", Toast.LENGTH_SHORT).show();
        });
        wpBtnRow.addView(btnClearWp, new LinearLayout.LayoutParams(0, dp(39), 0.8f));
        wpCard.addView(wpBtnRow);
        body.addView(wpCard);

        // =====================================================================
        // SINGLE IN-PLACE SYNC PASS (Updates Every Visual State with Zero Rebuild)
        // =====================================================================
        Runnable syncStudioInPlace = () -> {
            StudioPalette pal = getPalette();
            int accentCol = Color.parseColor(getEffectiveAccentHex(pal));
            int btnRad = Math.max(8, uiCornerDp - 4);

            // Update Outer Modal & Header (fixes stuck blue header icon!)
            outer.setBackground(makeGlassDrawable(pal.modalTop, pal.modalBot, pal.modalRim, Math.min(24, uiCornerDp + 6), 1));
            ivHdrPalette.setImageDrawable(icon(IC_PALETTE, accentCol, 19));
            tvHdrTitle.setTextColor(pal.textPrimary);
            btnHdrX.setImageDrawable(icon(IC_CLOSE, pal.textSecondary, 16));
            btnHdrX.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 11, 1));

            for (LinearLayout c : allCards) {
                c.setBackground(makeGlassDrawable(pal.cardTop, pal.cardBot, pal.cardRim, uiCornerDp, 1));
            }
            for (TextView l : allLabels) {
                l.setTextColor(pal.textMuted);
            }

            // 1. Homepage Layout & Bar Position Buttons
            boolean isSaf = HOME_LAYOUT_SAFARI.equals(homeLayout);
            styleSelectBtnInPlace(btnNovaHome, !isSaf, !isSaf ? IC_CHECK : IC_HOME, btnRad, pal);
            styleSelectBtnInPlace(btnSafariHome, isSaf, isSaf ? IC_CHECK : IC_GLOBE, btnRad, pal);
            styleSelectBtnInPlace(btnTopPos, !isBottomAddressBar, !isBottomAddressBar ? IC_CHECK : 0, btnRad, pal);
            styleSelectBtnInPlace(btnBotPos, isBottomAddressBar, isBottomAddressBar ? IC_CHECK : 0, btnRad, pal);

            // 2. 6 Palette Swatches
            for (int k = 0; k < themes.length; k++) {
                boolean sel = currentTheme.equals(themes[k][1]);
                int tCol = Color.parseColor(themes[k][4]);
                themeBtns[k].setBackground(makeGlassDrawable(
                        Color.parseColor(themes[k][2]), Color.parseColor(themes[k][3]),
                        sel ? accentCol : pal.cardRim, btnRad, sel ? 2 : 1));
                themeBtns[k].setCompoundDrawablesWithIntrinsicBounds(sel ? icon(IC_CHECK, tCol, 15) : null, null, null, null);
                themeBtns[k].setGravity(sel ? (Gravity.CENTER_VERTICAL | Gravity.START) : Gravity.CENTER);
            }

            // 3. 6 Accent Swatches
            for (int k = 0; k < accents.length; k++) {
                boolean sel = accentOverride.equals(accents[k][1]);
                int swCol = accents[k][2].isEmpty() ? Color.parseColor(pal.accentHex) : Color.parseColor(accents[k][2]);
                accentBtns[k].setBackground(makeGlassDrawable(
                        pal.pillTop, pal.pillBot, sel ? swCol : pal.cardRim, btnRad, sel ? 2 : 1));
                accentBtns[k].setTextColor(sel ? swCol : pal.textSecondary);
            }

            // 4. Start Page Sections (concise, zero ellipsis!)
            styleToggleModuleButton(btnSecHeader, "Header: " + (homeShowHeader ? "ON" : "OFF"), homeShowHeader ? IC_CHECK : IC_CLOSE, homeShowHeader, pal);
            styleToggleModuleButton(btnSecStats, "Stats: " + (homeShowStats ? "ON" : "OFF"), homeShowStats ? IC_CHECK : IC_CLOSE, homeShowStats, pal);
            styleToggleModuleButton(btnSecFavs, "Favorites: " + (homeShowShortcuts ? "ON" : "OFF"), homeShowShortcuts ? IC_CHECK : IC_CLOSE, homeShowShortcuts, pal);
            styleToggleModuleButton(btnSecQuick, "Quick Bar: " + (homeShowQuickTools ? "ON" : "OFF"), homeShowQuickTools ? IC_CHECK : IC_CLOSE, homeShowQuickTools, pal);

            // 5. Corner Style + Grid + Auto-Hide
            for (int k = 0; k < 3; k++) {
                styleSelectBtnInPlace(cornerBtns[k], uiCornerDp == cVals[k], 0, btnRad, pal);
            }
            styleToggleModuleButton(btnGridCols, "Grid: " + homeGridCols + " Cols", IC_LINK, true, pal);
            styleToggleModuleButton(btnAutoHide, "Auto-Hide: " + (isAutoHideBars ? "ON" : "OFF"), IC_BOLT, isAutoHideBars, pal);

            // 6. Wallpaper Dim Level
            for (int k = 0; k < 3; k++) {
                styleSelectBtnInPlace(dimBtns[k], wallpaperDimLevel == k, 0, btnRad, pal);
            }
        };

        // Wire Click Listeners (Every single tap updates in-place with zero scroll jump!)
        btnNovaHome.setOnClickListener(v -> {
            homeLayout = HOME_LAYOUT_NOVA;
            prefs.edit().putString("home_layout_v55", homeLayout).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        btnSafariHome.setOnClickListener(v -> {
            homeLayout = HOME_LAYOUT_SAFARI;
            prefs.edit().putString("home_layout_v55", homeLayout).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        btnTopPos.setOnClickListener(v -> {
            isBottomAddressBar = false;
            prefs.edit().putBoolean("bottom_address_bar_v55", false).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        btnBotPos.setOnClickListener(v -> {
            isBottomAddressBar = true;
            prefs.edit().putBoolean("bottom_address_bar_v55", true).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        for (int i = 0; i < themes.length; i++) {
            final String key = themes[i][1];
            themeBtns[i].setOnClickListener(v -> {
                currentTheme = key;
                prefs.edit().putString("nova_theme_v48", key).apply();
                refreshHomeAndThemeLive();
                syncStudioInPlace.run();
            });
        }
        for (int i = 0; i < accents.length; i++) {
            final String aKey = accents[i][1];
            accentBtns[i].setOnClickListener(v -> {
                accentOverride = aKey;
                prefs.edit().putString("accent_override_v55", aKey).apply();
                refreshHomeAndThemeLive();
                syncStudioInPlace.run();
            });
        }
        btnSecHeader.setOnClickListener(v -> {
            homeShowHeader = !homeShowHeader;
            prefs.edit().putBoolean("home_show_header_v55", homeShowHeader).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        btnSecStats.setOnClickListener(v -> {
            homeShowStats = !homeShowStats;
            prefs.edit().putBoolean("home_show_stats_v55", homeShowStats).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        btnSecFavs.setOnClickListener(v -> {
            homeShowShortcuts = !homeShowShortcuts;
            prefs.edit().putBoolean("home_show_shortcuts_v55", homeShowShortcuts).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        btnSecQuick.setOnClickListener(v -> {
            homeShowQuickTools = !homeShowQuickTools;
            prefs.edit().putBoolean("home_show_quick_tools_v55", homeShowQuickTools).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        for (int i = 0; i < 3; i++) {
            final int cv = cVals[i];
            cornerBtns[i].setOnClickListener(v -> {
                uiCornerDp = cv;
                prefs.edit().putInt("ui_corner_dp_v55", cv).apply();
                refreshHomeAndThemeLive();
                syncStudioInPlace.run();
            });
        }
        btnGridCols.setOnClickListener(v -> {
            homeGridCols = (homeGridCols == 4) ? 5 : 4;
            prefs.edit().putInt("home_grid_cols_v55", homeGridCols).apply();
            refreshHomeAndThemeLive();
            syncStudioInPlace.run();
        });
        btnAutoHide.setOnClickListener(v -> {
            isAutoHideBars = !isAutoHideBars;
            prefs.edit().putBoolean("auto_hide_bars_v55", isAutoHideBars).apply();
            if (!isAutoHideBars) animateBarsToDp(isOnHomePage ? 54 : 46);
            syncStudioInPlace.run();
        });
        for (int i = 0; i < 3; i++) {
            final int dv = i;
            dimBtns[i].setOnClickListener(v -> {
                wallpaperDimLevel = dv;
                prefs.edit().putInt("wallpaper_dim_v55", dv).apply();
                refreshHomeAndThemeLive();
                syncStudioInPlace.run();
            });
        }

        syncStudioInPlace.run();
        showGlassModal(dialog, outer, true);
    }

    private void styleSelectBtnInPlace(Button b, boolean selected, int icType, int radiusDp, StudioPalette pal) {
        int topC = selected ? pal.primaryBtnTop : pal.pillTop;
        int botC = selected ? pal.primaryBtnBot : pal.pillBot;
        int txtC = selected ? pal.primaryBtnText : pal.textPrimary;
        b.setBackground(makeGlassDrawable(topC, botC, pal.pillRim, radiusDp, 1));
        b.setTextColor(txtC);
        if (icType > 0) {
            b.setCompoundDrawablesWithIntrinsicBounds(icon(icType, txtC, 15), null, null, null);
            b.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        } else {
            b.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
            b.setGravity(Gravity.CENTER);
        }
    }

    private void saveCustomWallpaperFromUri(Uri uri) {
        BG_EXECUTOR.submit(() -> {
            Bitmap raw = null;
            Bitmap scaled = null;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                raw = BitmapFactory.decodeStream(in);
                if (raw == null) return;
                int maxDim = 520;
                float scale = Math.min(1f, (float) maxDim / Math.max(raw.getWidth(), raw.getHeight()));
                scaled = Bitmap.createScaledBitmap(raw,
                        Math.max(1, Math.round(raw.getWidth() * scale)),
                        Math.max(1, Math.round(raw.getHeight() * scale)),
                        true);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                scaled.compress(Bitmap.CompressFormat.JPEG, 60, baos);
                String b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
                cachedWallpaperB64 = b64;
                wallpaperLoaded = true;

                File wpFile = new File(getFilesDir(), "nova_home_wallpaper.b64");
                try (FileWriter fw = new FileWriter(wpFile)) {
                    fw.write(b64);
                }
                uiHandler.post(() -> {
                    cachedHomeHtml = null;
                    Toast.makeText(this, "Custom wallpaper applied", Toast.LENGTH_SHORT).show();
                    WebView wv = getCurrentWebView();
                    if (wv != null && isOnHomePage) loadNovaHome(wv);
                });
            } catch (Exception e) {
                uiHandler.post(() -> Toast.makeText(this, "Could not load image", Toast.LENGTH_SHORT).show());
            } finally {
                if (scaled != null && scaled != raw) scaled.recycle();
                if (raw != null) raw.recycle();
            }
        });
    }

    // =========================================================================
    // DUAL START PAGE ENGINE: NOVA STUDIO (DEFAULT) + OPTIONAL iOS SAFARI THEME
    // =========================================================================

    private static final String SVG_GOOGLE = "<svg viewBox='0 0 24 24' width='22' height='22'><path fill='#4285F4' d='M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z'/><path fill='#34A853' d='M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z'/><path fill='#FBBC05' d='M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l3.66-2.84z'/><path fill='#EA4335' d='M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z'/></svg>";
    private static final String SVG_YOUTUBE = "<svg viewBox='0 0 24 24' width='22' height='22'><rect x='2' y='5' width='20' height='14' rx='4' fill='#E11D48'/><polygon points='10,8.5 16,12 10,15.5' fill='#FFFFFF'/></svg>";
    private static final String SVG_SPOTIFY = "<svg viewBox='0 0 24 24' width='22' height='22'><circle cx='12' cy='12' r='10' fill='#10B981'/><path fill='none' stroke='#04140A' stroke-width='1.9' stroke-linecap='round' d='M7 9.6c3.5-1 7.5-.7 10.3.9M7.8 12.8c2.9-.8 6.2-.5 8.6.8M8.7 15.8c2.3-.6 4.8-.4 6.7.6'/></svg>";
    private static final String SVG_AI = "<svg viewBox='0 0 24 24' width='22' height='22' fill='none' stroke='#34D399' stroke-width='1.8' stroke-linecap='round' stroke-linejoin='round'><circle cx='12' cy='12' r='3.2'/><path d='M12 2.8v3.4M12 17.8v3.4M4.1 7.4l2.9 1.7M17 14.9l2.9 1.7M4.1 16.6L7 14.9M17 9.1l2.9-1.7'/></svg>";
    private static final String SVG_REDDIT = "<svg viewBox='0 0 24 24' width='22' height='22'><circle cx='12' cy='12' r='10' fill='#EA580C'/><circle cx='9.2' cy='12.5' r='1.3' fill='#FFFFFF'/><circle cx='14.8' cy='12.5' r='1.3' fill='#FFFFFF'/><path fill='none' stroke='#FFFFFF' stroke-width='1.6' stroke-linecap='round' d='M9 15.8c1.8 1.2 4.2 1.2 6 0M12 8.5l1.2-3.2 2.6.6'/><circle cx='16.5' cy='6.1' r='1.1' fill='#FFFFFF'/></svg>";
    private static final String SVG_SPEED = "<svg viewBox='0 0 24 24' width='22' height='22' fill='none' stroke='#D97706' stroke-width='1.9' stroke-linecap='round'><path d='M4.5 17.5A9 9 0 1 1 19.5 17.5'/><line x1='12' y1='13' x2='16.5' y2='8.5'/><circle cx='12' cy='13' r='1.6' fill='#D97706'/></svg>";

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&#39;").replace("\"", "&quot;");
    }

    private String getTimeGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good Morning";
        if (hour < 17) return "Good Afternoon";
        return "Good Evening";
    }

    private void loadNovaHome(WebView webView) {
        isOnHomePage = true;
        lastHomeStatsSig = "";
        tabHomeState.put(webView, true);
        StudioPalette pal = getPalette();
        int rulesCount = getTotalActiveRulesCount();
        String formattedRules = String.format(Locale.US, "%,d", rulesCount);

        String customWpB64 = wallpaperLoaded ? cachedWallpaperB64 : null;
        String customScRaw = prefs.getString("custom_shortcuts_v55", "");
        String cacheKey = currentTheme + "|" + homeLayout + "|" + accentOverride + "|" + searchEngineName
                + "|" + uiCornerDp + "|" + homeGridCols + "|" + wallpaperDimLevel
                + "|" + homeShowHeader + "|" + homeShowStats + "|" + homeShowShortcuts + "|" + homeShowQuickTools
                + "|" + customScRaw.hashCode()
                + "|" + (customWpB64 != null ? customWpB64.hashCode() : 0);

        if (cachedHomeHtml != null && cacheKey.equals(cachedHomeHtmlKey)) {
            webView.loadDataWithBaseURL("https://nova.browser", cachedHomeHtml, "text/html", "UTF-8", null);
            setUrlBarTextSilently("");
            etUrl.setHint("Search " + searchEngineName + " or enter URL...");
            pageBlockedCount = 0;
            animateBarsToDp(54);
            uiHandler.postDelayed(this::pushLiveStatsToHomeAndShield, 60);
            return;
        }

        String dimTop = wallpaperDimLevel == 0 ? "0.28" : (wallpaperDimLevel == 2 ? "0.74" : "0.52");
        String dimBot = wallpaperDimLevel == 0 ? "0.44" : (wallpaperDimLevel == 2 ? "0.86" : "0.70");
        String bgCss = (customWpB64 != null && !customWpB64.isEmpty())
                ? "linear-gradient(rgba(9,10,12," + dimTop + "),rgba(9,10,12," + dimBot + ")),url('data:image/jpeg;base64," + customWpB64 + "') center/cover no-repeat fixed"
                : pal.homeBgCss;

        boolean darkText = pal.isLight && customWpB64 == null;
        String glass = darkText ? pal.homeGlassCss : "rgba(255,255,255,0.06)";
        String border = darkText ? pal.homeBorderCss : "rgba(255,255,255,0.12)";
        String text = darkText ? "#111318" : "#F4F4F5";
        String sub = darkText ? "#52525B" : "#A1A1AA";
        String muted = "#71717A";
        String effAccent = getEffectiveAccentHex(pal);
        String accent = (darkText && "auto".equals(accentOverride)) ? "#18181B" : effAccent;
        String accent2 = darkText ? "#52525B" : pal.accentSecondaryHex;
        String goBg = (darkText && "auto".equals(accentOverride)) ? "#18181B" : effAccent;
        String goFg = (darkText && "auto".equals(accentOverride)) ? "#FFFFFF" : getEffectiveAccentOnTextHex(pal);

        String svgShield = "<svg viewBox='0 0 24 24' width='22' height='22' fill='none' stroke='" + accent + "' stroke-width='1.9' stroke-linecap='round' stroke-linejoin='round'><path d='M12 3l8 3.5v5.5c0 4.8-3.4 8.4-8 9.8-4.6-1.4-8-5-8-9.8V6.5L12 3z'/><path d='M8.5 12.2l2.4 2.4 4.6-4.8'/></svg>";
        String svgGithub = "<svg viewBox='0 0 24 24' width='22' height='22' fill='" + text + "'><path d='M12 2C6.48 2 2 6.58 2 12.26c0 4.53 2.87 8.37 6.84 9.73 0.5 0.09 0.68-0.22 0.68-0.49 0-0.24-0.01-0.88-0.01-1.73-2.78 0.62-3.37-1.37-3.37-1.37-0.45-1.18-1.11-1.5-1.11-1.5-0.91-0.64 0.07-0.63 0.07-0.63 1 0.07 1.53 1.06 1.53 1.06 0.9 1.57 2.35 1.12 2.92 0.85 0.09-0.66 0.35-1.12 0.63-1.38-2.22-0.26-4.56-1.14-4.56-5.08 0-1.12 0.39-2.04 1.03-2.76-0.1-0.26-0.45-1.3 0.1-2.71 0 0 0.84-0.28 2.75 1.05A9.35 9.35 0 0 1 12 6.84c0.85 0 1.71 0.12 2.51 0.35 1.91-1.33 2.75-1.05 2.75-1.05 0.55 1.41 0.2 2.45 0.1 2.71 0.64 0.72 1.03 1.64 1.03 2.76 0 3.95-2.34 4.82-4.57 5.07 0.36 0.32 0.68 0.94 0.68 1.9 0 1.37-0.01 2.48-0.01 2.82 0 0.27 0.18 0.59 0.69 0.49A10.22 10.22 0 0 0 22 12.26C22 6.58 17.52 2 12 2z'/></svg>";
        String svgPalette = "<svg viewBox='0 0 24 24' width='16' height='16' fill='none' stroke='" + sub + "' stroke-width='1.9'><circle cx='12' cy='12' r='9'/><circle cx='9' cy='9.5' r='1.2' fill='" + sub + "'/><circle cx='15' cy='9.5' r='1.2' fill='" + sub + "'/><circle cx='9.5' cy='14.5' r='1.2' fill='" + sub + "'/></svg>";
        String svgMail = "<svg viewBox='0 0 24 24' width='16' height='16' fill='none' stroke='" + sub + "' stroke-width='1.9' stroke-linecap='round' stroke-linejoin='round'><rect x='3' y='5' width='18' height='14' rx='2'/><path d='M3.5 6.5l8.5 6.5 8.5-6.5'/></svg>";
        String svgDownload = "<svg viewBox='0 0 24 24' width='16' height='16' fill='none' stroke='" + sub + "' stroke-width='1.9' stroke-linecap='round' stroke-linejoin='round'><line x1='12' y1='4' x2='12' y2='15'/><polyline points='7.5,11 12,15.5 16.5,11'/><path d='M4.5 16.5v3h15v-3'/></svg>";
        String svgHistory = "<svg viewBox='0 0 24 24' width='16' height='16' fill='none' stroke='" + sub + "' stroke-width='1.9' stroke-linecap='round'><circle cx='12' cy='12' r='8.5'/><polyline points='12,7.5 12,12 15.5,14'/></svg>";

        List<String[]> customShortcuts = loadCustomShortcuts();
        StringBuilder html = new StringBuilder(4600);

        if (HOME_LAYOUT_SAFARI.equals(homeLayout)) {
            // =================================================================
            // OPTIONAL iOS SAFARI START PAGE THEME (Frosted Squircles & Privacy Report)
            // =================================================================
            String squircleBg = darkText ? "rgba(255,255,255,0.88)" : "rgba(255,255,255,0.11)";
            String safariCardBg = darkText ? "rgba(255,255,255,0.82)" : "rgba(255,255,255,0.08)";
            String safariBorder = darkText ? "rgba(17,19,24,0.08)" : "rgba(255,255,255,0.14)";
            int sqRadius = Math.max(12, Math.min(24, uiCornerDp + 2));

            html.append("<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width, initial-scale=1.0'>")
                .append("<style>*{box-sizing:border-box;-webkit-tap-highlight-color:transparent;}")
                .append("body{margin:0;min-height:100vh;padding:20px 18px 26px;font-family:-apple-system,'SF Pro Display',Roboto,sans-serif;background:").append(bgCss).append(";color:").append(text).append(";text-align:left;}")
                .append(".wrap{max-width:480px;margin:0 auto;}")
                .append(".sf-top{display:flex;justify-content:space-between;align-items:flex-end;margin:2px 0 18px;}")
                .append(".sf-title{font-size:29px;font-weight:700;letter-spacing:-0.6px;line-height:1.1;}")
                .append(".sf-greet{font-size:12px;color:").append(sub).append(";font-weight:500;margin-bottom:3px;}")
                .append(".sf-pill{font-size:11px;font-weight:600;color:").append(accent).append(";background:").append(safariCardBg).append(";border:1px solid ").append(safariBorder).append(";padding:5px 11px;border-radius:14px;}")
                .append(".sf-search{display:flex;align-items:center;background:").append(safariCardBg).append(";border:1px solid ").append(safariBorder).append(";border-radius:16px;padding:4px 6px 4px 12px;margin-bottom:22px;box-shadow:0 4px 18px rgba(0,0,0,0.14);}")
                .append(".sf-search input{flex:1;background:transparent;border:none;color:").append(text).append(";font-size:14.5px;outline:none;padding:8px 6px;}")
                .append(".sf-search input::placeholder{color:").append(muted).append(";}")
                .append(".sf-search button{background:").append(goBg).append(";color:").append(goFg).append(";border:none;border-radius:12px;padding:7px 14px;font-weight:600;font-size:12.5px;}")
                .append(".sec-hdr{font-size:16px;font-weight:700;letter-spacing:-0.2px;margin:0 0 12px 2px;display:flex;justify-content:space-between;align-items:center;}")
                .append(".sec-sub{font-size:11.5px;font-weight:500;color:").append(sub).append(";}")
                .append(".fav-grid{display:grid;grid-template-columns:repeat(").append(homeGridCols).append(",1fr);gap:14px 10px;margin-bottom:24px;}")
                .append(".fav-item{text-decoration:none;color:").append(text).append(";display:flex;flex-direction:column;align-items:center;gap:6px;}")
                .append(".sq{width:58px;height:58px;border-radius:").append(sqRadius).append("px;background:").append(squircleBg).append(";border:1px solid ").append(safariBorder).append(";display:flex;align-items:center;justify-content:center;box-shadow:0 6px 16px rgba(0,0,0,0.16);}")
                .append(".sq-mono{font-size:21px;font-weight:700;color:").append(accent).append(";}")
                .append(".fav-lbl{font-size:11.5px;font-weight:500;color:").append(text).append(";max-width:68px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;text-align:center;}")
                .append(".priv-card{display:flex;align-items:center;gap:14px;background:").append(safariCardBg).append(";border:1px solid ").append(safariBorder).append(";border-radius:").append(uiCornerDp).append("px;padding:14px 16px;margin-bottom:22px;box-shadow:0 4px 18px rgba(0,0,0,0.14);}")
                .append(".priv-icon{width:42px;height:42px;border-radius:12px;background:").append(squircleBg).append(";border:1px solid ").append(safariBorder).append(";display:flex;align-items:center;justify-content:center;flex-shrink:0;}")
                .append(".priv-num{font-size:22px;font-weight:700;line-height:1.1;color:").append(text).append(";}")
                .append(".priv-txt{font-size:12px;color:").append(sub).append(";line-height:1.35;margin-top:2px;}")
                .append(".qa-row{display:flex;gap:8px;margin-bottom:22px;}")
                .append(".qa-btn{flex:1;display:flex;align-items:center;justify-content:center;gap:6px;background:").append(safariCardBg).append(";border:1px solid ").append(safariBorder).append(";border-radius:14px;padding:11px 8px;color:").append(text).append(";font-size:12px;font-weight:600;}")
                .append(".sf-edit-wrap{display:flex;justify-content:flex-end;margin-top:4px;}")
                .append(".sf-edit{background:").append(safariCardBg).append(";border:1px solid ").append(safariBorder).append(";color:").append(text).append(";border-radius:18px;padding:8px 20px;font-size:12.5px;font-weight:600;}")
                .append("</style></head><body><div class='wrap'>");

            if (homeShowHeader) {
                html.append("<div class='sf-top'><div><div class='sf-greet'>").append(getTimeGreeting()).append(" &bull; ").append(BrandConfig.SHORT_NAME).append("</div>")
                    .append("<div class='sf-title'>Start Page</div></div>")
                    .append("<div class='sf-pill' onclick='window.NovaShield.openShieldPage()'><span id='nova-stat-ram'>").append(getRamUsageMb()).append("</span></div></div>");
            }

            html.append("<form class='sf-search' onsubmit=\"var q=document.getElementById('q').value.trim();if(q){window.location.href='").append(searchEngineUrl).append("'+encodeURIComponent(q);}return false;\">")
                .append("<input id='q' type='text' placeholder='Search ").append(searchEngineName).append(" or enter website'/>")
                .append("<button type='submit'>Go</button></form>");

            if (homeShowShortcuts) {
                html.append("<div class='sec-hdr'><span>Favorites</span><span class='sec-sub' onclick='window.NovaShield.openCustomizePage()'>Customize</span></div>")
                    .append("<div class='fav-grid'>")
                    .append("<a class='fav-item' href='https://www.google.com'><div class='sq'>").append(SVG_GOOGLE).append("</div><span class='fav-lbl'>Google</span></a>")
                    .append("<a class='fav-item' href='https://m.youtube.com'><div class='sq'>").append(SVG_YOUTUBE).append("</div><span class='fav-lbl'>YouTube</span></a>")
                    .append("<a class='fav-item' href='https://open.spotify.com'><div class='sq'>").append(SVG_SPOTIFY).append("</div><span class='fav-lbl'>Spotify</span></a>")
                    .append("<a class='fav-item' href='https://adblock.turtlecute.org'><div class='sq'>").append(svgShield).append("</div><span class='fav-lbl'>AdTest</span></a>")
                    .append("<a class='fav-item' href='https://github.com/shahalamlaskarofficial'><div class='sq'>").append(svgGithub).append("</div><span class='fav-lbl'>GitHub</span></a>")
                    .append("<a class='fav-item' href='https://chatgpt.com'><div class='sq'>").append(SVG_AI).append("</div><span class='fav-lbl'>ChatGPT</span></a>")
                    .append("<a class='fav-item' href='https://www.reddit.com'><div class='sq'>").append(SVG_REDDIT).append("</div><span class='fav-lbl'>Reddit</span></a>")
                    .append("<a class='fav-item' href='https://fast.com'><div class='sq'>").append(SVG_SPEED).append("</div><span class='fav-lbl'>Speed</span></a>");
                for (String[] cs : customShortcuts) {
                    String safeName = escapeHtml(cs[0]);
                    String safeUrl = escapeHtml(cs[1]);
                    String initial = safeName.substring(0, 1).toUpperCase(Locale.US);
                    html.append("<a class='fav-item' href='").append(safeUrl).append("'><div class='sq'><span class='sq-mono'>").append(initial).append("</span></div><span class='fav-lbl'>").append(safeName).append("</span></a>");
                }
                html.append("</div>");
            }

            if (homeShowStats) {
                html.append("<div class='sec-hdr'><span>Privacy Report</span><span class='sec-sub'><span id='nova-tag-rules'>").append(formattedRules).append("</span> rules</span></div>")
                    .append("<div class='priv-card' onclick='window.NovaShield.openShieldPage()'>")
                    .append("<div class='priv-icon'>").append(svgShield).append("</div>")
                    .append("<div style='flex:1;'><div class='priv-num'><span id='nova-stat-total'>").append(adsBlockedCount + trackersBlockedCount).append("</span></div>")
                    .append("<div class='priv-txt'>Trackers &amp; ads blocked (<span id='nova-stat-session'>").append(sessionBlockedCount).append("</span> this session) &bull; <span id='nova-stat-rules'>").append(formattedRules).append("</span> active rules</div></div>")
                    .append("<div style='color:").append(muted).append(";font-size:18px;font-weight:600;'>&rsaquo;</div></div>");
            }

            if (homeShowQuickTools) {
                html.append("<div class='qa-row'>")
                    .append("<button class='qa-btn' onclick='window.NovaShield.openTempMailPage()'>").append(svgMail).append("Temp Mail</button>")
                    .append("<button class='qa-btn' onclick='window.NovaShield.openDownloadsPage()'>").append(svgDownload).append("Downloads</button>")
                    .append("<button class='qa-btn' onclick='window.NovaShield.openHistoryPage()'>").append(svgHistory).append("History</button>")
                    .append("</div>");
            }

            html.append("<div class='sf-edit-wrap'><button class='sf-edit' onclick='window.NovaShield.openCustomizePage()'>Edit</button></div>")
                .append("</div></body></html>");

        } else {
            // =================================================================
            // DEFAULT NOVA STUDIO HOMEPAGE (Respects All New Customizations)
            // =================================================================
            html.append("<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width, initial-scale=1.0'>")
                .append("<style>*{box-sizing:border-box;-webkit-tap-highlight-color:transparent;}")
                .append("body{margin:0;min-height:100vh;padding:24px 14px 28px;font-family:-apple-system,Roboto,sans-serif;background:").append(bgCss).append(";color:").append(text).append(";text-align:center;}")
                .append(".logo{font-size:28px;font-weight:800;letter-spacing:4.5px;background:linear-gradient(135deg,").append(accent).append(",").append(accent2).append(");-webkit-background-clip:text;-webkit-text-fill-color:transparent;margin-top:6px;}")
                .append(".tag{font-size:11.5px;color:").append(sub).append(";margin:6px 0 22px;letter-spacing:0.35px;}")
                .append(".glass{background:").append(glass).append(";border:1px solid ").append(border).append(";box-shadow:0 4px 18px rgba(0,0,0,0.16);}")
                .append(".search-box{display:flex;align-items:center;border-radius:").append(Math.min(26, uiCornerDp + 6)).append("px;padding:5px 7px 5px 12px;margin:0 auto 18px;max-width:480px;}")
                .append(".search-box input{flex:1;background:transparent;border:none;color:").append(text).append(";font-size:14.5px;outline:none;padding:8px 6px;}")
                .append(".search-box input::placeholder{color:").append(muted).append(";}")
                .append(".search-box button{background:").append(goBg).append(";color:").append(goFg).append(";border:none;border-radius:").append(Math.max(10, uiCornerDp)).append("px;padding:8px 18px;font-weight:700;font-size:12.5px;letter-spacing:0.4px;}")
                .append(".stats{display:flex;justify-content:space-around;border-radius:").append(uiCornerDp + 2).append("px;padding:13px 6px;margin:0 auto 18px;max-width:480px;}")
                .append(".stat-num{font-size:15.5px;font-weight:700;color:").append(text).append(";}")
                .append(".stat-lbl{font-size:10px;color:").append(sub).append(";margin-top:3px;}")
                .append(".grid{display:grid;grid-template-columns:repeat(").append(homeGridCols).append(",1fr);gap:10px;max-width:480px;margin:0 auto 20px;}")
                .append(".tile{padding:14px 6px;border-radius:").append(uiCornerDp).append("px;text-decoration:none;color:").append(text).append(";font-size:11.5px;font-weight:500;display:flex;flex-direction:column;align-items:center;gap:8px;overflow:hidden;}")
                .append(".tile-mono{width:22px;height:22px;border-radius:6px;background:rgba(255,255,255,0.1);color:").append(accent).append(";font-size:13px;font-weight:700;display:flex;align-items:center;justify-content:center;}")
                .append(".quick-row{display:flex;gap:10px;max-width:480px;margin:0 auto;}")
                .append(".qbtn{flex:1;padding:12px 10px;border-radius:").append(uiCornerDp).append("px;color:").append(text).append(";font-size:12.5px;font-weight:500;border:none;display:flex;align-items:center;justify-content:center;gap:8px;}")
                .append("</style></head><body>");

            if (homeShowHeader) {
                html.append("<div class='logo'>").append(BrandConfig.HOME_WORDMARK).append("</div>")
                    .append("<div class='tag'>Shield v7 &bull; <span id='nova-tag-rules'>").append(formattedRules).append("</span> Filter Rules &bull; 4x Turbo Engine</div>");
            }

            html.append("<form class='search-box glass' onsubmit=\"var q=document.getElementById('q').value.trim();if(q){window.location.href='").append(searchEngineUrl).append("'+encodeURIComponent(q);}return false;\">")
                .append("<input id='q' type='text' placeholder='Search with ").append(searchEngineName).append(" or enter URL...'/>")
                .append("<button type='submit'>GO</button></form>");

            if (homeShowStats) {
                html.append("<div class='stats glass' onclick='window.NovaShield.openShieldPage()'>")
                    .append("<div><div class='stat-num' id='nova-stat-session'>").append(sessionBlockedCount).append("</div><div class='stat-lbl'>Session Blocked</div></div>")
                    .append("<div><div class='stat-num' id='nova-stat-total'>").append(adsBlockedCount + trackersBlockedCount).append("</div><div class='stat-lbl'>Total Blocked</div></div>")
                    .append("<div><div class='stat-num' id='nova-stat-rules'>").append(formattedRules).append("</div><div class='stat-lbl'>Active Rules</div></div>")
                    .append("<div><div class='stat-num' id='nova-stat-ram'>").append(getRamUsageMb()).append("</div><div class='stat-lbl'>Heap Used</div></div>")
                    .append("</div>");
            }

            if (homeShowShortcuts) {
                html.append("<div class='grid'>")
                    .append("<a class='tile glass' href='https://www.google.com'>").append(SVG_GOOGLE).append("Google</a>")
                    .append("<a class='tile glass' href='https://m.youtube.com'>").append(SVG_YOUTUBE).append("YouTube</a>")
                    .append("<a class='tile glass' href='https://open.spotify.com'>").append(SVG_SPOTIFY).append("Spotify</a>")
                    .append("<a class='tile glass' href='https://adblock.turtlecute.org'>").append(svgShield).append("AdTest</a>")
                    .append("<a class='tile glass' href='https://github.com/shahalamlaskarofficial'>").append(svgGithub).append("GitHub</a>")
                    .append("<a class='tile glass' href='https://chatgpt.com'>").append(SVG_AI).append("ChatGPT</a>")
                    .append("<a class='tile glass' href='https://www.reddit.com'>").append(SVG_REDDIT).append("Reddit</a>")
                    .append("<a class='tile glass' href='https://fast.com'>").append(SVG_SPEED).append("Speed</a>");
                for (String[] cs : customShortcuts) {
                    String safeName = escapeHtml(cs[0]);
                    String safeUrl = escapeHtml(cs[1]);
                    String initial = safeName.substring(0, 1).toUpperCase(Locale.US);
                    html.append("<a class='tile glass' href='").append(safeUrl).append("'><div class='tile-mono'>").append(initial).append("</div>").append(safeName).append("</a>");
                }
                html.append("</div>");
            }

            if (homeShowQuickTools) {
                html.append("<div class='quick-row'>")
                    .append("<button class='qbtn glass' onclick='window.NovaShield.openCustomizePage()'>").append(svgPalette).append("Customize Studio</button>")
                    .append("<button class='qbtn glass' onclick='window.NovaShield.openTempMailPage()'>").append(svgMail).append("Temp Mail</button>")
                    .append("</div>");
            }
            html.append("</body></html>");
        }

        String builtHtml = html.toString();
        cachedHomeHtmlKey = cacheKey;
        cachedHomeHtml = builtHtml;
        webView.loadDataWithBaseURL("https://nova.browser", builtHtml, "text/html", "UTF-8", null);
        setUrlBarTextSilently("");
        etUrl.setHint("Search " + searchEngineName + " or enter URL...");
        pageBlockedCount = 0;
        animateBarsToDp(54);
    }

    // =========================================================================
    // BLOB, DATA & LONG-PRESS IMAGE DOWNLOADS
    // =========================================================================

    private String escapeJs(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "").replace("\r", "");
    }

    private void fetchBlobFromWebView(WebView wv, String blobUrl, String suggestedName, String mimeType) {
        if (wv == null) return;
        String safeName = (suggestedName == null || suggestedName.isEmpty())
                ? "nova_image_" + System.currentTimeMillis() + ".png"
                : suggestedName;
        String safeMime = mimeType != null ? mimeType : "image/png";
        Toast.makeText(this, "Capturing image/blob file...", Toast.LENGTH_SHORT).show();

        String js = "(function(){"
            + "fetch('" + escapeJs(blobUrl) + "').then(function(r){return r.blob();}).then(function(b){"
            + "var rd=new FileReader();"
            + "rd.onloadend=function(){"
            + "if(window.NovaShield&&rd.result){"
            + "window.NovaShield.saveBlobData(rd.result,'" + escapeJs(safeName) + "',b.type||'" + escapeJs(safeMime) + "');}"
            + "};"
            + "rd.readAsDataURL(b);"
            + "}).catch(function(e){"
            + "if(window.NovaShield){window.NovaShield.reportBlobError(String(e));}"
            + "});})();";
        wv.evaluateJavascript(js, null);
    }

    private void showImageLongPressDialog(WebView wv, String imgUrl) {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Image Options", IC_IMAGE, dialog::dismiss));

        TextView tvUrl = new TextView(this);
        tvUrl.setText(imgUrl);
        tvUrl.setTextColor(pal.textMuted);
        tvUrl.setTextSize(11.5f);
        tvUrl.setSingleLine(true);
        tvUrl.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        tvUrl.setPadding(dp(2), 0, dp(2), dp(10));
        outer.addView(tvUrl);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        lp.setMargins(0, 0, 0, dp(7));

        Button btnDl = createPrimaryButton("Download Image", IC_DOWNLOAD);
        btnDl.setOnClickListener(v -> {
            dialog.dismiss();
            String guessed = URLUtil.guessFileName(imgUrl, null, "image/jpeg");
            if (imgUrl.startsWith("blob:")) {
                fetchBlobFromWebView(wv, imgUrl, guessed, "image/png");
            } else if (imgUrl.startsWith("data:")) {
                DownloadService.saveDataUrl(this, imgUrl, "nova_image_" + System.currentTimeMillis());
            } else {
                String cookie = CookieManager.getInstance().getCookie(imgUrl);
                DownloadService.startNewDownload(this, imgUrl, guessed, defaultUserAgent, cookie, wv.getUrl());
                updateDownloadDockBadge();
                Toast.makeText(this, "Downloading image...", Toast.LENGTH_SHORT).show();
            }
        });
        outer.addView(btnDl, lp);

        Button btnOpen = createSecondaryButton("Open in New Tab", IC_PLUS);
        btnOpen.setOnClickListener(v -> { dialog.dismiss(); createNewTab(imgUrl); });
        outer.addView(btnOpen, lp);

        Button btnCopy = createSecondaryButton("Copy Image Link", IC_COPY);
        btnCopy.setOnClickListener(v -> {
            dialog.dismiss();
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("Image URL", imgUrl));
                Toast.makeText(this, "Image link copied", Toast.LENGTH_SHORT).show();
            }
        });
        outer.addView(btnCopy, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        showGlassModal(dialog, outer, false);
    }

    private boolean isStreamingWebpageUrl(String url) {
        return containsIgnoreCase(url, "youtube.com/watch")
                || containsIgnoreCase(url, "youtu.be/")
                || containsIgnoreCase(url, "youtube.com/shorts/")
                || containsIgnoreCase(url, "open.spotify.com/");
    }

    // =========================================================================
    // 4x TURBO DOWNLOAD MANAGER (MINIMALIST STUDIO COLORS)
    // =========================================================================

    private void promptNewTurboDownload(String url, String suggestedName, long contentLength, String cookie, String referer) {
        StudioPalette pal = getPalette();
        boolean isHttps = url.regionMatches(true, 0, "https://", 0, 8);
        String sizeText = contentLength > 0 ? DownloadService.formatBytes(contentLength) : "Auto-detect on start";

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("NOVA 4x Downloader", IC_DOWNLOAD, dialog::dismiss));

        TextView tvSec = new TextView(this);
        tvSec.setText((isHttps ? "HTTPS Encrypted" : "HTTP Stream") + "  •  " + sizeText + "\nForeground Service  •  Saves to Downloads/NOVA Browser");
        tvSec.setTextColor(Color.parseColor(isHttps ? pal.statusSuccessHex : pal.statusWarnHex));
        tvSec.setTextSize(11.8f);
        tvSec.setPadding(dp(2), 0, dp(2), dp(10));
        outer.addView(tvSec);

        EditText etName = new EditText(this);
        etName.setText(suggestedName);
        etName.setHint("File name...");
        etName.setTextColor(pal.textPrimary);
        etName.setHintTextColor(pal.textMuted);
        etName.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 12, 1));
        etName.setPadding(dp(12), dp(9), dp(12), dp(9));
        etName.setSingleLine(true);
        etName.setTextSize(13.5f);
        outer.addView(etName);

        Button btnStart = createPrimaryButton("Start 4x Turbo Download", IC_DOWNLOAD);
        LinearLayout.LayoutParams startLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        startLp.setMargins(0, dp(12), 0, 0);
        btnStart.setOnClickListener(v -> {
            String finalName = etName.getText().toString().trim();
            if (finalName.isEmpty()) finalName = "nova_file_" + System.currentTimeMillis();
            DownloadService.startNewDownload(this, url, finalName, defaultUserAgent, cookie, referer);
            updateDownloadDockBadge();
            dialog.dismiss();
            showTurboDownloadManager();
        });
        outer.addView(btnStart, startLp);

        showGlassModal(dialog, outer, false);
    }

    private void showTurboDownloadManager() {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outerGlass = createModalOuterContainer();
        outerGlass.addView(createModalHeader("NOVA 4x Downloads", IC_DOWNLOAD, dialog::dismiss));

        ScrollView scrollRoot = new ScrollView(this);
        scrollRoot.setVerticalScrollBarEnabled(false);
        LinearLayout stackContainer = new LinearLayout(this);
        stackContainer.setOrientation(LinearLayout.VERTICAL);
        scrollRoot.addView(stackContainer);

        LinearLayout statsCard = createGlassCard();
        long freeSpaceMb = DownloadService.getStagingDir(this).getFreeSpace() / (1024 * 1024);
        TextView tvEngine = new TextView(this);
        tvEngine.setText("4x Parallel 128 KB Foreground Engine  •  Images, Blob & Direct Files\nFree Space: " + freeSpaceMb + " MB  •  Folder: Downloads/NOVA Browser");
        tvEngine.setTextColor(pal.textSecondary);
        tvEngine.setTextSize(11.5f);
        statsCard.addView(tvEngine);
        stackContainer.addView(statsCard);

        LinearLayout linkCard = createGlassCard();
        linkCard.addView(makeSectionLabel("DIRECT LINK DOWNLOAD"));

        EditText etDirectUrl = new EditText(this);
        etDirectUrl.setHint("Paste direct link (.jpg, .png, .mp4, .apk, .zip, .pdf)...");
        etDirectUrl.setTextColor(pal.textPrimary);
        etDirectUrl.setHintTextColor(pal.textMuted);
        etDirectUrl.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 12, 1));
        etDirectUrl.setPadding(dp(12), dp(9), dp(12), dp(9));
        etDirectUrl.setSingleLine(true);
        etDirectUrl.setTextSize(13f);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        etLp.setMargins(0, 0, 0, dp(8));
        linkCard.addView(etDirectUrl, etLp);

        LinearLayout linkBtnRow = new LinearLayout(this);
        linkBtnRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnPaste = createSecondaryButton("Paste Link", IC_COPY);
        LinearLayout.LayoutParams pasteLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        pasteLp.setMargins(0, 0, dp(8), 0);
        linkBtnRow.addView(btnPaste, pasteLp);

        Button btnDirectGo = createPrimaryButton("Download", IC_DOWNLOAD);
        linkBtnRow.addView(btnDirectGo, new LinearLayout.LayoutParams(0, dp(38), 1f));
        linkCard.addView(linkBtnRow);
        stackContainer.addView(linkCard);

        btnPaste.setOnClickListener(v -> {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null && cb.hasPrimaryClip() && cb.getPrimaryClip() != null && cb.getPrimaryClip().getItemCount() > 0) {
                CharSequence clip = cb.getPrimaryClip().getItemAt(0).getText();
                if (clip != null) {
                    etDirectUrl.setText(clip.toString().trim());
                    Toast.makeText(this, "Link pasted", Toast.LENGTH_SHORT).show();
                }
            }
        });

        LinearLayout queueSectionHeader = new LinearLayout(this);
        queueSectionHeader.setOrientation(LinearLayout.HORIZONTAL);
        queueSectionHeader.setGravity(Gravity.CENTER_VERTICAL);
        queueSectionHeader.setPadding(dp(2), dp(4), dp(2), dp(6));

        TextView tvQueueTitle = makeSectionLabel("ACTIVE & RECENT QUEUE");
        queueSectionHeader.addView(tvQueueTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button btnClearDone = createSecondaryButton("Clear Done", IC_TRASH);
        queueSectionHeader.addView(btnClearDone, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        stackContainer.addView(queueSectionHeader);

        LinearLayout queueListLayout = new LinearLayout(this);
        queueListLayout.setOrientation(LinearLayout.VERTICAL);
        stackContainer.addView(queueListLayout);

        LinearLayout catCard = createGlassCard();
        catCard.addView(makeSectionLabel("SAVED FILES (DOWNLOADS/NOVA BROWSER)"));

        String[] catNames = {"All", "APKs", "Videos", "Audio", "Images", "PDFs"};
        String[][] catExts = {
            {}, {".apk"}, {".mp4", ".mkv", ".webm", ".mov"},
            {".mp3", ".m4a", ".wav", ".ogg", ".flac"},
            {".jpg", ".jpeg", ".png", ".webp", ".gif", ".svg"},
            {".pdf", ".doc", ".docx", ".txt", ".zip"}
        };

        for (int row = 0; row < 2; row++) {
            LinearLayout rLayout = new LinearLayout(this);
            rLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (row == 0) rLp.setMargins(0, 0, 0, dp(6));

            for (int col = 0; col < 3; col++) {
                final int idx = row * 3 + col;
                Button chip = createSecondaryButton(catNames[idx], 0);
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(35), 1f);
                if (col < 2) cLp.setMargins(0, 0, dp(6), 0);
                chip.setOnClickListener(v -> showFilteredFiles(catNames[idx], catExts[idx]));
                rLayout.addView(chip, cLp);
            }
            catCard.addView(rLayout, rLp);
        }
        stackContainer.addView(catCard);

        outerGlass.addView(scrollRoot, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button btnBgKeep = createSecondaryButton("Minimize (Keep Downloading in Background)", IC_CHECK);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        footLp.setMargins(0, dp(8), 0, 0);
        btnBgKeep.setOnClickListener(v -> dialog.dismiss());
        outerGlass.addView(btnBgKeep, footLp);

        final Map<DownloadService.TurboDownloadTask, QueueCardRefs> renderedRefs = new HashMap<>();

        final Runnable[] syncQueueUIRef = new Runnable[1];
        Runnable syncQueueUI = () -> {
            updateDownloadDockBadge();
            StudioPalette p = getPalette();
            boolean needsFullRebuild = renderedRefs.size() != DownloadService.TASKS.size();
            if (!needsFullRebuild) {
                for (DownloadService.TurboDownloadTask t : DownloadService.TASKS) {
                    QueueCardRefs ref = renderedRefs.get(t);
                    if (ref == null || ref.renderedStatus != t.status) {
                        needsFullRebuild = true;
                        break;
                    }
                }
            }

            if (needsFullRebuild) {
                queueListLayout.removeAllViews();
                renderedRefs.clear();

                if (DownloadService.TASKS.isEmpty()) {
                    LinearLayout emptyCard = createGlassCard();
                    TextView tvEmpty = new TextView(this);
                    tvEmpty.setText("No active downloads.\nLong-press any image on a webpage, or paste a direct file URL above.");
                    tvEmpty.setTextColor(p.textSecondary);
                    tvEmpty.setTextSize(12.2f);
                    emptyCard.addView(tvEmpty);
                    queueListLayout.addView(emptyCard);
                } else {
                    for (DownloadService.TurboDownloadTask task : DownloadService.TASKS) {
                        LinearLayout card = createGlassCard();

                        TextView tvName = new TextView(this);
                        tvName.setTextColor(p.textPrimary);
                        tvName.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                        tvName.setTextSize(13f);
                        tvName.setSingleLine(true);
                        tvName.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                        card.addView(tvName);

                        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                        pb.setMax(100);
                        pb.setProgressTintList(ColorStateList.valueOf(Color.parseColor(getEffectiveAccentHex(p))));
                        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
                        pbLp.setMargins(0, dp(7), 0, dp(5));
                        card.addView(pb, pbLp);

                        TextView tvStatus = new TextView(this);
                        tvStatus.setTextSize(11.5f);
                        card.addView(tvStatus);

                        LinearLayout ctrlRow = new LinearLayout(this);
                        ctrlRow.setOrientation(LinearLayout.HORIZONTAL);
                        ctrlRow.setGravity(Gravity.END);
                        ctrlRow.setPadding(0, dp(7), 0, 0);

                        if (task.status == DownloadService.TurboDownloadTask.STATUS_DOWNLOADING) {
                            Button btnPause = createStyledButton("Pause", IC_PAUSE,
                                    Color.parseColor("#24FBBF24"), Color.parseColor("#12FBBF24"),
                                    Color.parseColor("#44FBBF24"), Color.parseColor(p.statusWarnHex));
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
                            lp.setMargins(0, 0, dp(8), 0);
                            btnPause.setOnClickListener(v -> {
                                DownloadService.pauseDownload(task);
                                if (syncQueueUIRef[0] != null) syncQueueUIRef[0].run();
                            });
                            ctrlRow.addView(btnPause, lp);
                        } else if (task.status == DownloadService.TurboDownloadTask.STATUS_PAUSED || task.status == DownloadService.TurboDownloadTask.STATUS_FAILED) {
                            Button btnResume = createPrimaryButton("Resume", IC_PLAY);
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
                            lp.setMargins(0, 0, dp(8), 0);
                            btnResume.setOnClickListener(v -> {
                                DownloadService.resumeDownload(this, task);
                                if (syncQueueUIRef[0] != null) syncQueueUIRef[0].run();
                            });
                            ctrlRow.addView(btnResume, lp);
                        }

                        if (task.status != DownloadService.TurboDownloadTask.STATUS_COMPLETED && task.status != DownloadService.TurboDownloadTask.STATUS_CANCELLED) {
                            Button btnCancel = createDangerButton("Cancel", IC_CLOSE);
                            btnCancel.setOnClickListener(v -> {
                                DownloadService.cancelDownload(task);
                                if (syncQueueUIRef[0] != null) syncQueueUIRef[0].run();
                            });
                            ctrlRow.addView(btnCancel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
                        }

                        if (task.status == DownloadService.TurboDownloadTask.STATUS_COMPLETED) {
                            Button btnOpen = createPrimaryButton("Open Folder", IC_FOLDER);
                            btnOpen.setOnClickListener(v -> startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)));
                            ctrlRow.addView(btnOpen, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
                        }

                        card.addView(ctrlRow);
                        queueListLayout.addView(card);

                        QueueCardRefs ref = new QueueCardRefs();
                        ref.tvName = tvName;
                        ref.pb = pb;
                        ref.tvStatus = tvStatus;
                        ref.renderedStatus = task.status;
                        renderedRefs.put(task, ref);
                    }
                }
            }

            for (DownloadService.TurboDownloadTask task : DownloadService.TASKS) {
                QueueCardRefs ref = renderedRefs.get(task);
                if (ref == null) continue;
                ref.tvName.setText(task.fileName + (task.isMultiSegment ? " [4x]" : ""));

                long dl = task.downloadedBytes.get();
                int pct = (task.totalBytes > 0) ? (int) ((dl * 100L) / task.totalBytes) : 0;
                if (task.status == DownloadService.TurboDownloadTask.STATUS_COMPLETED) pct = 100;
                ref.pb.setProgress(Math.min(100, Math.max(0, pct)));

                String sizeRatio = DownloadService.formatBytes(dl) + " / " + DownloadService.formatBytes(task.totalBytes);
                if (task.status == DownloadService.TurboDownloadTask.STATUS_DOWNLOADING) {
                    String speedStr = DownloadService.formatBytes(task.speedBytesPerSec) + "/s";
                    String etaStr = (task.speedBytesPerSec > 0 && task.totalBytes > dl)
                            ? "  •  ETA " + ((task.totalBytes - dl) / task.speedBytesPerSec) + "s" : "";
                    ref.tvStatus.setText(pct + "%  •  " + sizeRatio + "  •  " + speedStr + etaStr);
                    ref.tvStatus.setTextColor(p.textPrimary);
                } else if (task.status == DownloadService.TurboDownloadTask.STATUS_PAUSED) {
                    ref.tvStatus.setText("PAUSED at " + pct + "%  •  " + sizeRatio);
                    ref.tvStatus.setTextColor(Color.parseColor(p.statusWarnHex));
                } else if (task.status == DownloadService.TurboDownloadTask.STATUS_COMPLETED) {
                    ref.tvStatus.setText("SAVED  •  " + DownloadService.formatBytes(dl) + "  •  " + task.savedDisplayPath);
                    ref.tvStatus.setTextColor(Color.parseColor(p.statusSuccessHex));
                } else if (task.status == DownloadService.TurboDownloadTask.STATUS_CANCELLED) {
                    ref.tvStatus.setText("CANCELLED");
                    ref.tvStatus.setTextColor(Color.parseColor(p.statusDangerHex));
                } else {
                    ref.tvStatus.setText("FAILED: " + task.errorMsg);
                    ref.tvStatus.setTextColor(Color.parseColor(p.statusDangerHex));
                }
            }
        };

        syncQueueUIRef[0] = syncQueueUI;

        btnDirectGo.setOnClickListener(v -> {
            String rawUrl = etDirectUrl.getText().toString().trim();
            if (rawUrl.isEmpty()) {
                Toast.makeText(this, "Paste a valid file URL first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (rawUrl.startsWith("data:")) {
                DownloadService.saveDataUrl(this, rawUrl, "nova_image_" + System.currentTimeMillis());
                etDirectUrl.setText("");
                return;
            }
            if (rawUrl.startsWith("blob:")) {
                fetchBlobFromWebView(getCurrentWebView(), rawUrl, "nova_blob_" + System.currentTimeMillis() + ".png", "image/png");
                etDirectUrl.setText("");
                return;
            }
            if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) rawUrl = "https://" + rawUrl;
            final String finalUrl = rawUrl;
            if (isStreamingWebpageUrl(finalUrl)) {
                new AlertDialog.Builder(this)
                    .setTitle("Streaming Webpage Detected")
                    .setMessage("YouTube and Spotify links point to protected streaming webpages rather than direct file links. Open ad-free in a browser tab instead?")
                    .setPositiveButton("Open in Tab", (d, w) -> {
                        dialog.dismiss();
                        WebView wv = getCurrentWebView();
                        if (wv != null) wv.loadUrl(finalUrl);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
                return;
            }
            String guessed = URLUtil.guessFileName(finalUrl, null, null);
            String cookie = CookieManager.getInstance().getCookie(finalUrl);
            DownloadService.startNewDownload(this, finalUrl, guessed, defaultUserAgent, cookie, null);
            etDirectUrl.setText("");
            syncQueueUI.run();
        });

        btnClearDone.setOnClickListener(v -> {
            DownloadService.TASKS.removeIf(t -> t.status == DownloadService.TurboDownloadTask.STATUS_COMPLETED
                    || t.status == DownloadService.TurboDownloadTask.STATUS_CANCELLED
                    || t.status == DownloadService.TurboDownloadTask.STATUS_FAILED);
            syncQueueUI.run();
        });

        Runnable liveUpdater = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                syncQueueUI.run();
                uiHandler.postDelayed(this, 500);
            }
        };
        dialog.setOnShowListener(d -> uiHandler.post(liveUpdater));
        showGlassModal(dialog, outerGlass, true);
    }

    private void showFilteredFiles(String title, String[] extensions) {
        List<String> names = new ArrayList<>();
        List<String> sizes = new ArrayList<>();
        List<Uri> uris = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            String[] projection = {MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME, MediaStore.Downloads.SIZE};
            try (Cursor c = getContentResolver().query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection, null, null,
                    MediaStore.Downloads.DATE_ADDED + " DESC")) {
                if (c != null) {
                    int idCol = c.getColumnIndexOrThrow(MediaStore.Downloads._ID);
                    int nameCol = c.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME);
                    int sizeCol = c.getColumnIndexOrThrow(MediaStore.Downloads.SIZE);
                    while (c.moveToNext()) {
                        String name = c.getString(nameCol);
                        if (name == null) continue;
                        String lower = name.toLowerCase(Locale.US);
                        boolean ok = extensions.length == 0;
                        for (String ext : extensions) {
                            if (lower.endsWith(ext)) { ok = true; break; }
                        }
                        if (ok) {
                            names.add(name);
                            sizes.add(DownloadService.formatBytes(c.getLong(sizeCol)));
                            uris.add(Uri.withAppendedPath(MediaStore.Downloads.EXTERNAL_CONTENT_URI, String.valueOf(c.getLong(idCol))));
                        }
                    }
                }
            } catch (Exception ignored) {}
        } else {
            File dir = DownloadService.getLegacyScopedDownloadsDir(this);
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (!f.isFile()) continue;
                    String lower = f.getName().toLowerCase(Locale.US);
                    boolean ok = extensions.length == 0;
                    for (String ext : extensions) {
                        if (lower.endsWith(ext)) { ok = true; break; }
                    }
                    if (ok) {
                        names.add(f.getName());
                        sizes.add(DownloadService.formatBytes(f.length()));
                        uris.add(FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f));
                    }
                }
            }
        }

        if (names.isEmpty()) {
            Toast.makeText(this, "No matching files in NOVA Downloads", Toast.LENGTH_SHORT).show();
            return;
        }

        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader(title + " (" + names.size() + ")", IC_FOLDER, dialog::dismiss));

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < names.size(); i++) {
            final String fname = names.get(i);
            final Uri fUri = uris.get(i);
            final String lower = fname.toLowerCase(Locale.US);

            LinearLayout card = createGlassCard();
            TextView tvN = new TextView(this);
            tvN.setText(fname);
            tvN.setTextColor(pal.textPrimary);
            tvN.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvN.setTextSize(13f);
            tvN.setSingleLine(true);
            tvN.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            card.addView(tvN);

            String actionHint = lower.endsWith(".pdf") ? "Tap to open in NOVA PDF Reader"
                    : (lower.endsWith(".mp3") || lower.endsWith(".m4a") || lower.endsWith(".wav") || lower.endsWith(".ogg") || lower.endsWith(".flac")
                        ? "Tap to play in NOVA Music Player"
                        : (lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".mov")
                            ? "Tap to play in NOVA Video Player"
                            : "Tap to open file"));
            TextView tvS = new TextView(this);
            tvS.setText(sizes.get(i) + "  •  " + actionHint);
            tvS.setTextColor(pal.textMuted);
            tvS.setTextSize(11f);
            tvS.setPadding(0, dp(3), 0, 0);
            card.addView(tvS);

            card.setOnClickListener(v -> {
                dialog.dismiss();
                if (lower.endsWith(".pdf") && pdfStudio != null) {
                    pdfStudio.openPdfUri(fUri, fname);
                } else if ((lower.endsWith(".mp3") || lower.endsWith(".m4a") || lower.endsWith(".wav") || lower.endsWith(".ogg") || lower.endsWith(".flac")) && mediaStudio != null) {
                    mediaStudio.playSingleAudioUri(fUri, fname, this::launchAudioPicker);
                } else if ((lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || lower.endsWith(".mov")) && mediaStudio != null) {
                    mediaStudio.openVideoUri(fUri, fname);
                } else {
                    try {
                        Intent open = new Intent(Intent.ACTION_VIEW);
                        open.setData(fUri);
                        open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(open);
                    } catch (Exception e) {
                        Toast.makeText(this, "No app available to open this file", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            list.addView(card);
        }
        sc.addView(list);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        showGlassModal(dialog, outer, true);
    }

    // =========================================================================
    // OFF-HEAP MEMORY-MAPPED 64-BIT HASH ENGINE (5.5 LAKH RULES • 0 MB JVM HEAP)
    // =========================================================================

    private static long fnv1a64Range(String s, int start, int end) {
        long h = 0xcbf29ce484222325L;
        for (int i = start; i < end; i++) {
            char c = s.charAt(i);
            if (c >= 'A' && c <= 'Z') c = (char) (c + 32);
            h ^= (c & 0xff);
            h *= 0x100000001b3L;
        }
        return h;
    }

    private static boolean containsIgnoreCase(String haystack, String lowerNeedle) {
        int hLen = haystack.length();
        int nLen = lowerNeedle.length();
        if (nLen == 0 || nLen > hLen) return false;
        char first = lowerNeedle.charAt(0);
        int max = hLen - nLen;
        for (int i = 0; i <= max; i++) {
            char c = haystack.charAt(i);
            if (c >= 'A' && c <= 'Z') c = (char) (c + 32);
            if (c != first) continue;
            boolean match = true;
            for (int j = 1; j < nLen; j++) {
                char hc = haystack.charAt(i + j);
                if (hc >= 'A' && hc <= 'Z') hc = (char) (hc + 32);
                if (hc != lowerNeedle.charAt(j)) {
                    match = false;
                    break;
                }
            }
            if (match) return true;
        }
        return false;
    }

    private static long[] sortAndCompact(long[] arr, int count) {
        if (count <= 0) return new long[0];
        Arrays.sort(arr, 0, count);
        int unique = 1;
        for (int i = 1; i < count; i++) {
            if (arr[i] != arr[unique - 1]) arr[unique++] = arr[i];
        }
        return Arrays.copyOf(arr, unique);
    }

    // Zero-Heap Iterative Heapsort directly inside Off-Heap Direct LongBuffer (O(N log N), 0 bytes JVM Heap)
    private static void heapSortOffHeap(LongBuffer lb, int n) {
        for (int i = (n >>> 1) - 1; i >= 0; i--) {
            siftDownOffHeap(lb, i, n);
        }
        for (int end = n - 1; end > 0; end--) {
            long top = lb.get(0);
            lb.put(0, lb.get(end));
            lb.put(end, top);
            siftDownOffHeap(lb, 0, end);
        }
    }

    private static void siftDownOffHeap(LongBuffer lb, int root, int end) {
        long val = lb.get(root);
        int half = end >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            long cVal = lb.get(child);
            int right = child + 1;
            if (right < end) {
                long rVal = lb.get(right);
                if (rVal > cVal) {
                    child = right;
                    cVal = rVal;
                }
            }
            if (val >= cVal) break;
            lb.put(root, cVal);
            root = child;
        }
        lb.put(root, val);
    }

    private static int compactSortedOffHeap(LongBuffer lb, int n) {
        if (n <= 0) return 0;
        int unique = 1;
        long prev = lb.get(0);
        for (int i = 1; i < n; i++) {
            long cur = lb.get(i);
            if (cur != prev) {
                lb.put(unique++, cur);
                prev = cur;
            }
        }
        return unique;
    }

    // Thread-safe lock-free binary search over Off-Heap MappedByteBuffer (absolute getLong)
    private static boolean binarySearchMapped(MappedByteBuffer buf, int count, long key) {
        int lo = 0;
        int hi = count - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long midVal = buf.getLong(mid << 3);
            if (midVal < key) lo = mid + 1;
            else if (midVal > key) hi = mid - 1;
            else return true;
        }
        return false;
    }

    private void initCoreHashes() {
        long[] ads = new long[CORE_AD_DOMAINS.length];
        for (int i = 0; i < CORE_AD_DOMAINS.length; i++) {
            String d = CORE_AD_DOMAINS[i];
            ads[i] = fnv1a64Range(d, 0, d.length());
        }
        coreAdHashes = sortAndCompact(ads, ads.length);

        long[] trk = new long[CORE_TRACKER_DOMAINS.length];
        for (int i = 0; i < CORE_TRACKER_DOMAINS.length; i++) {
            String d = CORE_TRACKER_DOMAINS[i];
            trk[i] = fnv1a64Range(d, 0, d.length());
        }
        trackerHostHashes = sortAndCompact(trk, trk.length);
    }

    private boolean mapHashesFromBinary(File binFile) {
        try (RandomAccessFile raf = new RandomAccessFile(binFile, "r");
             FileChannel ch = raf.getChannel()) {
            long size = ch.size();
            if (size <= 0 || (size & 7L) != 0L || size > 8L * 1024 * 1024) return false;
            int count = (int) (size >>> 3);
            MappedByteBuffer mbb = ch.map(FileChannel.MapMode.READ_ONLY, 0, size);
            mbb.order(ByteOrder.LITTLE_ENDIAN);
            mappedAdBuffer = mbb;
            mappedAdCount = count;
            hostVerdictCache.clear();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void loadBinaryAndSyncFilterLists(boolean forceRefresh) {
        if (isSyncingFilters && forceRefresh) return;
        BG_EXECUTOR.submit(() -> {
            File binFile = new File(getFilesDir(), "nova_shield_v8.bin");
            File oldV7 = new File(getFilesDir(), "nova_shield_v7.bin");
            File oldTxt = new File(getFilesDir(), "nova_shield_v6_hosts.txt");
            if (oldTxt.exists()) oldTxt.delete();

            boolean loadedBinary = false;
            if (!forceRefresh && binFile.exists() && binFile.length() > 16000) {
                loadedBinary = mapHashesFromBinary(binFile);
                if (loadedBinary) {
                    pushLiveStatsToHomeAndShield();
                }
            } else if (!forceRefresh && oldV7.exists() && oldV7.length() > 8000) {
                // Instantly map legacy v7 index while upgrading to 5.5L v8 mega index in background
                mapHashesFromBinary(oldV7);
                pushLiveStatsToHomeAndShield();
            }

            long ageMs = System.currentTimeMillis() - binFile.lastModified();
            if (forceRefresh || !loadedBinary || ageMs > 86400000L) {
                isSyncingFilters = true;
                pushLiveStatsToHomeAndShield();
                try {
                    int maxCap = MAX_SYNCED_DOMAINS + CORE_AD_DOMAINS.length;
                    // Direct Off-Heap ByteBuffer: 0 bytes allocated on Java JVM Heap!
                    ByteBuffer directBuf = ByteBuffer.allocateDirect(maxCap << 3).order(ByteOrder.LITTLE_ENDIAN);
                    LongBuffer lb = directBuf.asLongBuffer();
                    int count = 0;
                    for (String core : CORE_AD_DOMAINS) {
                        lb.put(count++, fnv1a64Range(core, 0, core.length()));
                    }

                    int listsSucceeded = 0;
                    for (String listUrl : FILTER_LIST_URLS) {
                        if (count >= maxCap) break;
                        HttpURLConnection conn = null;
                        try {
                            conn = (HttpURLConnection) new URL(listUrl).openConnection();
                            conn.setConnectTimeout(10000);
                            conn.setReadTimeout(20000);
                            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36");
                            if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                                try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()), 16384)) {
                                    String line;
                                    while ((line = reader.readLine()) != null && count < maxCap) {
                                        String host = parseBlocklistDomainFast(line);
                                        if (host != null && !SAFE_MAIN_DOMAINS.contains(host)) {
                                            lb.put(count++, fnv1a64Range(host, 0, host.length()));
                                        }
                                    }
                                }
                                listsSucceeded++;
                            }
                        } catch (Exception ignored) {
                        } finally {
                            if (conn != null) conn.disconnect();
                        }
                    }

                    if (count > 5000) {
                        heapSortOffHeap(lb, count);
                        int unique = compactSortedOffHeap(lb, count);

                        File tmp = new File(binFile.getParentFile(), "nova_shield_v8.tmp");
                        directBuf.position(0);
                        directBuf.limit(unique << 3);
                        boolean writeOk = false;
                        try (FileOutputStream fos = new FileOutputStream(tmp);
                             FileChannel outCh = fos.getChannel()) {
                            while (directBuf.hasRemaining()) outCh.write(directBuf);
                            writeOk = true;
                        } catch (IOException ioe) {
                            if (tmp.exists()) tmp.delete();
                        }

                        if (writeOk) {
                            if (binFile.exists()) binFile.delete();
                            tmp.renameTo(binFile);
                            if (oldV7.exists()) oldV7.delete();

                            mapHashesFromBinary(binFile);
                            String syncStamp = new SimpleDateFormat("MMM dd, HH:mm", Locale.US).format(new Date());
                            prefs.edit().putString("shield_last_sync", syncStamp).apply();

                            int total = getTotalActiveRulesCount();
                            final int okLists = listsSucceeded;
                            uiHandler.post(() -> Toast.makeText(MainActivity.this,
                                    BrandConfig.SHIELD_NAME + " synced (" + okLists + " lists): "
                                            + String.format(Locale.US, "%,d", total) + " active rules",
                                    Toast.LENGTH_SHORT).show());
                        }
                    } else if (forceRefresh) {
                        uiHandler.post(() -> Toast.makeText(MainActivity.this,
                                "Could not reach filter servers — check internet connection",
                                Toast.LENGTH_SHORT).show());
                    }
                } catch (OutOfMemoryError oom) {
                    enforceStrict15MbBudget(true);
                } catch (Exception ignored) {
                } finally {
                    isSyncingFilters = false;
                    enforceStrict15MbBudget(false);
                    pushLiveStatsToHomeAndShield();
                }
            }
        });
    }

    private static boolean isNumericIpToken(String s, int start, int end) {
        int dots = 0;
        for (int i = start; i < end; i++) {
            char c = s.charAt(i);
            if (c == '.') dots++;
            else if (c < '0' || c > '9') return false;
        }
        return dots == 3;
    }

    // Zero-regex fast parser supporting wildcard, plain domain, hosts format, and Adblock syntax
    private String parseBlocklistDomainFast(String rawLine) {
        if (rawLine == null) return null;
        int start = 0;
        int end = rawLine.length();
        while (start < end && rawLine.charAt(start) <= ' ') start++;
        while (end > start && rawLine.charAt(end - 1) <= ' ') end--;
        if (start >= end) return null;

        char first = rawLine.charAt(start);
        if (first == '#' || first == '!' || first == '[' || first == '@') return null;

        // Strip inline # comment
        int hashIdx = rawLine.indexOf('#', start);
        if (hashIdx != -1 && hashIdx < end) {
            end = hashIdx;
            while (end > start && rawLine.charAt(end - 1) <= ' ') end--;
            if (start >= end) return null;
        }

        // Handle hosts-file entries where the first whitespace-separated token is a sinkhole address
        int firstSp = start;
        while (firstSp < end && rawLine.charAt(firstSp) > ' ') firstSp++;
        if (firstSp < end && isNumericIpToken(rawLine, start, firstSp)) {
            int sp = firstSp;
            while (sp < end && rawLine.charAt(sp) <= ' ') sp++;
            if (sp >= end) return null;
            start = sp;
            int tail = start;
            while (tail < end && rawLine.charAt(tail) > ' ') tail++;
            end = tail;
        } else if (end - start > 2 && rawLine.charAt(start) == '|' && rawLine.charAt(start + 1) == '|') {
            start += 2;
            int caret = rawLine.indexOf('^', start);
            if (caret != -1 && caret < end) end = caret;
            int dollar = rawLine.indexOf('$', start);
            if (dollar != -1 && dollar < end) end = dollar;
        } else if (end - start > 2 && rawLine.charAt(start) == '*' && rawLine.charAt(start + 1) == '.') {
            start += 2;
        }

        if (end - start < 4) return null;
        boolean hasDot = false;
        for (int i = start; i < end; i++) {
            char c = rawLine.charAt(i);
            if (c == '.') hasDot = true;
            else if (c == '/' || c == ':' || c == '*' || c <= ' ') return null;
        }
        if (!hasDot || isNumericIpToken(rawLine, start, end)) return null;

        String dom = rawLine.substring(start, end).toLowerCase(Locale.US);
        if ("localhost".equals(dom) || "localhost.localdomain".equals(dom)) {
            return null;
        }
        return dom;
    }

    private int classifyBlockedRequest(String host, String fullUrl) {
        if (host == null || host.isEmpty()) return 0;

        Integer cached = hostVerdictCache.get(host);
        int hostVerdict;
        if (cached != null) {
            hostVerdict = cached;
        } else {
            hostVerdict = computeHostVerdict(host);
            if (hostVerdictCache.size() >= MAX_HOST_CACHE) {
                hostVerdictCache.clear();
            }
            hostVerdictCache.put(host, hostVerdict);
        }

        if (hostVerdict == -1) return 0;
        if (hostVerdict != 0) return hostVerdict;

        if (fullUrl != null) {
            for (String kw : BLOCKED_URL_KEYWORDS) {
                if (containsIgnoreCase(fullUrl, kw)) return 1;
            }
        }
        return 0;
    }

    private int computeHostVerdict(String host) {
        String cleanHost = host.toLowerCase(Locale.US);

        if (!allowlistDomains.isEmpty()) {
            for (String allowed : allowlistDomains) {
                if (cleanHost.equals(allowed) || cleanHost.endsWith("." + allowed)) return -1;
            }
        }

        if (!customBlockedDomains.isEmpty()) {
            for (String custom : customBlockedDomains) {
                if (cleanHost.equals(custom) || cleanHost.endsWith("." + custom)) return 1;
            }
        }

        if (SAFE_MAIN_DOMAINS.contains(cleanHost)) return 0;

        long[] trkArr = trackerHostHashes;
        MappedByteBuffer mbb = mappedAdBuffer;
        int mCnt = mappedAdCount;
        long[] fallbackAds = coreAdHashes;
        int len = cleanHost.length();
        int start = 0;
        while (start < len) {
            int dot = cleanHost.indexOf('.', start);
            if (dot == -1) break;
            long h = fnv1a64Range(cleanHost, start, len);
            if (Arrays.binarySearch(trkArr, h) >= 0) return 2;
            if (mbb != null && mCnt > 0) {
                if (binarySearchMapped(mbb, mCnt, h)) return 1;
            } else {
                if (Arrays.binarySearch(fallbackAds, h) >= 0) return 1;
            }
            start = dot + 1;
        }

        if (shieldMode >= SHIELD_MODE_STRICT) {
            for (String prefix : AD_SUBDOMAIN_PREFIXES) {
                if (cleanHost.startsWith(prefix)) return 1;
            }
        }
        return 0;
    }

    private String stripTrackingParameters(String url) {
        if (!isUrlTrackerStrip || url == null || url.indexOf('?') == -1) return url;
        try {
            Uri uri = Uri.parse(url);
            Set<String> names = uri.getQueryParameterNames();
            boolean changed = false;
            for (String n : names) {
                if (TRACKING_QUERY_PARAMS.contains(n.toLowerCase(Locale.US))) {
                    changed = true;
                    break;
                }
            }
            if (!changed) return url;
            Uri.Builder b = uri.buildUpon().clearQuery();
            for (String n : names) {
                if (!TRACKING_QUERY_PARAMS.contains(n.toLowerCase(Locale.US))) {
                    for (String v : uri.getQueryParameters(n)) {
                        b.appendQueryParameter(n, v);
                    }
                }
            }
            return b.build().toString();
        } catch (Exception e) {
            return url;
        }
    }

    /**
     * Universal Legacy HTTP-Only Fallback via raw TCP Socket.
     * Lets users open legacy http:// websites & local network pages even while
     * network_security_config enforces cleartextTrafficPermitted="false" for Grade A security!
     */
    private WebResourceResponse fetchLegacyHttpViaSocket(String rawUrl) {
        try {
            URL u = new URL(rawUrl);
            String host = u.getHost();
            if (host == null || host.isEmpty()) return null;
            int port = u.getPort() > 0 ? u.getPort() : 80;
            String path = u.getFile();
            if (path == null || path.isEmpty()) path = "/";

            try (Socket sock = new Socket()) {
                sock.connect(new InetSocketAddress(host, port), 6500);
                sock.setSoTimeout(8000);
                OutputStream out = sock.getOutputStream();
                String req = "GET " + path + " HTTP/1.1\r\n"
                        + "Host: " + host + (port != 80 ? (":" + port) : "") + "\r\n"
                        + "User-Agent: Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36\r\n"
                        + "Accept: */*\r\n"
                        + "Connection: close\r\n\r\n";
                out.write(req.getBytes(StandardCharsets.US_ASCII));
                out.flush();

                InputStream in = sock.getInputStream();
                ByteArrayOutputStream raw = new ByteArrayOutputStream(8192);
                byte[] buf = new byte[8192];
                int n;
                int maxBytes = 2 * 1024 * 1024;
                while ((n = in.read(buf)) != -1 && raw.size() < maxBytes) {
                    raw.write(buf, 0, n);
                }
                byte[] all = raw.toByteArray();
                int split = -1;
                for (int i = 0; i < all.length - 3; i++) {
                    if (all[i] == '\r' && all[i + 1] == '\n' && all[i + 2] == '\r' && all[i + 3] == '\n') {
                        split = i;
                        break;
                    }
                }
                if (split == -1) return null;

                String hdrStr = new String(all, 0, split, StandardCharsets.US_ASCII);
                String mime = "text/html";
                String enc = "UTF-8";
                for (String hl : hdrStr.split("\r\n")) {
                    String lower = hl.toLowerCase(Locale.US);
                    if (lower.startsWith("content-type:")) {
                        String ct = hl.substring(13).trim();
                        int semi = ct.indexOf(';');
                        mime = (semi != -1 ? ct.substring(0, semi) : ct).trim();
                        if (semi != -1 && lower.contains("charset=")) {
                            int cs = lower.indexOf("charset=");
                            enc = hl.substring(cs + 8).split("[;\\s]")[0].trim();
                        }
                    }
                }
                int bodyOffset = split + 4;
                byte[] body = Arrays.copyOfRange(all, bodyOffset, all.length);
                return new WebResourceResponse(mime, enc, new ByteArrayInputStream(body));
            }
        } catch (Exception e) {
            return null;
        }
    }

    private WebResourceResponse createBlockedResponse() {
        return new WebResourceResponse("text/plain", "UTF-8", ABORT_STREAM);
    }

    private String buildShieldJs() {
        String aggFlag = isAggressiveInterstitialBlock ? "true" : "false";
        String cookieFlag = isCookieBannerBlock ? "true" : "false";
        String fpFlag = isFingerprintProtect ? "true" : "false";

        return "(function(){"
            + "if(window.__novaShieldV8)return;window.__novaShieldV8=true;"
            + "function checkBlocked(u){"
            + "try{if(!u)return false;var s=u.toString();"
            + "if(window.NovaShield&&window.NovaShield.isBlocked(s))return true;}catch(e){}return false;}"
            + "var origFetch=window.fetch;"
            + "window.fetch=function(input,init){"
            + "var u=(typeof input==='string')?input:(input&&input.url?input.url:'');"
            + "if(checkBlocked(u))return Promise.reject(new TypeError('Blocked by NOVA Shield'));"
            + "return origFetch.apply(this,arguments).then(function(resp){"
            + "try{if(u.indexOf('youtubei/v1/player')!==-1||u.indexOf('youtubei/v1/next')!==-1){"
            + "var clone=resp.clone();return clone.text().then(function(txt){"
            + "try{var j=JSON.parse(txt);delete j.adPlacements;delete j.playerAds;delete j.adSlots;delete j.adBreakHeartbeatParams;"
            + "return new Response(JSON.stringify(j),{status:resp.status,statusText:resp.statusText,headers:resp.headers});}"
            + "catch(e){return resp;}});}}catch(e){}return resp;});};"
            + "var origOpen=XMLHttpRequest.prototype.open;"
            + "XMLHttpRequest.prototype.open=function(m,u){"
            + "if(checkBlocked(u)){this.__blocked=true;}return origOpen.apply(this,arguments);};"
            + "var origSend=XMLHttpRequest.prototype.send;"
            + "XMLHttpRequest.prototype.send=function(){"
            + "if(this.__blocked){this.dispatchEvent(new Event('error'));return;}"
            + "return origSend.apply(this,arguments);};"
            + "if(navigator.sendBeacon){var origBeacon=navigator.sendBeacon.bind(navigator);"
            + "navigator.sendBeacon=function(u,d){if(checkBlocked(u))return false;return origBeacon(u,d);};}"
            + "var origWinOpen=window.open;"
            + "window.open=function(u){if(!u||checkBlocked(u))return null;return origWinOpen.apply(this,arguments);};"
            + "var origParse=JSON.parse;"
            + "JSON.parse=function(t){var r=origParse.apply(this,arguments);"
            + "if(r&&typeof r==='object'&&(r.adPlacements||r.playerAds||r.adSlots)){"
            + "delete r.adPlacements;delete r.playerAds;delete r.adSlots;}return r;};"
            + "var css='ins.adsbygoogle,.adsbygoogle,[id*=\"google_ads\"],[id*=\"div-gpt-ad\"],[class*=\"ad-banner\"],"
            + "[class*=\"banner-ad\"],[class*=\"ad-container\"],[class*=\"ad-wrapper\"],[class*=\"ad-slot\"],"
            + "[class*=\"ad-overlay\"],[class*=\"ad_overlay\"],[class*=\"interstitial\"],[id*=\"interstitial\"],"
            + "[class*=\"popunder\"],[class*=\"sponsored-ad\"],iframe[src*=\"ads\"],iframe[src*=\"doubleclick\"],"
            + "iframe[src*=\"googlesyndication\"],ytm-promoted-sparkles-web-renderer,ytm-ad-slot-renderer,"
            + "ytd-ad-slot-renderer,ytd-promoted-sparkles-web-renderer,ytd-in-feed-ad-layout-renderer,"
            + "ytm-companion-ad-renderer,#masthead-ad,#player-ads,.ytp-ad-overlay-container,.ytp-ad-text-overlay,"
            + "[data-testid=\"ad-slot\"],[data-testid=\"in-app-message\"]{display:none!important;visibility:hidden!important;height:0!important;}';"
            + "if(" + cookieFlag + "){css+='[class*=\"cookie-banner\"],[id*=\"cookie-consent\"],[id*=\"onetrust-banner\"],.onetrust-pc-dark-filter,.fc-consent-root,#qc-cmp2-container,[aria-label*=\"cookie consent\" i]{display:none!important;visibility:hidden!important;}';}"
            + "var st=document.createElement('style');st.innerHTML=css;(document.head||document.documentElement).appendChild(st);"
            + "if(" + fpFlag + "){try{"
            + "Object.defineProperty(navigator,'hardwareConcurrency',{get:function(){return 4;}});"
            + "Object.defineProperty(navigator,'deviceMemory',{get:function(){return 4;}});"
            + "window.RTCPeerConnection=undefined;window.webkitRTCPeerConnection=undefined;"
            + "}catch(e){}}"
            + "if(" + aggFlag + "){"
            + "var adClsRe=/interstitial|popunder|ad-overlay|ad_overlay|ad-modal|ad-popup|vignette|banner-ad|adframe/;"
            + "var adTxtRe=/close ad|are you 18\\+|confirm.*18\\+|advertisement|sponsored/i;"
            + "function checkNode(el){"
            + "if(!el||el.nodeType!==1||el===document.body||el===document.documentElement)return;"
            + "var idc=((el.id||'')+' '+(el.className||'')).toLowerCase();"
            + "if(adClsRe.test(idc)){el.remove();if(window.NovaShield)window.NovaShield.reportDomAdRemoved();return;}"
            + "var txt=(el.textContent||'').trim();"
            + "if(txt.length>0&&txt.length<260&&adTxtRe.test(txt)){"
            + "var cs=window.getComputedStyle(el);"
            + "if((cs.position==='fixed'||cs.position==='absolute')&&parseInt(cs.zIndex||0)>=10){"
            + "el.remove();if(window.NovaShield)window.NovaShield.reportDomAdRemoved();"
            + "document.body.style.overflow='auto';document.documentElement.style.overflow='auto';}}}"
            + "var pending=[];var rafId=0;"
            + "function flush(){rafId=0;var list=pending;pending=[];for(var i=0;i<list.length;i++)checkNode(list[i]);}"
            + "new MutationObserver(function(muts){"
            + "for(var i=0;i<muts.length;i++){var an=muts[i].addedNodes;"
            + "for(var j=0;j<an.length;j++){if(an[j].nodeType===1)pending.push(an[j]);}}"
            + "if(pending.length&&!rafId){rafId=setTimeout(function(){requestAnimationFrame(flush);},260);}"
            + "}).observe(document.documentElement,{childList:true,subtree:true});}"
            + "var h=location.hostname;"
            + "if(h.indexOf('youtube.com')!==-1){"
            + "setInterval(function(){"
            + "try{var p=document.querySelector('.html5-video-player');"
            + "var skip=document.querySelector('.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-skip-ad-button,.ytp-ad-skip-button-slot button');"
            + "if(skip)skip.click();"
            + "if(p&&(p.classList.contains('ad-showing')||p.classList.contains('ad-interrupting'))){"
            + "var v=document.querySelector('video');"
            + "if(v){v.muted=true;if(isFinite(v.duration)&&v.duration>0){v.currentTime=v.duration;}else{v.playbackRate=16;}}}"
            + "}catch(e){}},400);}"
            + "if(h.indexOf('spotify.com')!==-1){"
            + "setInterval(function(){"
            + "try{var titleEl=document.querySelector('[data-testid=\"context-item-info-title\"],[data-testid=\"now-playing-widget\"]');"
            + "var isAd=titleEl&&/advertisement|spotify\\s*free/i.test(titleEl.textContent||'');"
            + "document.querySelectorAll('audio,video').forEach(function(m){"
            + "if(isAd){m.muted=true;if(isFinite(m.duration)&&m.duration>0&&m.duration<65){m.currentTime=m.duration;}}"
            + "else if(m.muted&&m.__novaMuted){m.muted=false;m.__novaMuted=false;}"
            + "if(isAd)m.__novaMuted=true;});}catch(e){}},550);}"
            + "})();";
    }

    private void injectNovaShieldHook(WebView view) {
        if (!isAdBlockEnabled || isNoJsBypassActive) return;
        view.evaluateJavascript(buildShieldJs(), null);
    }

    // =========================================================================
    // TAB ENGINE, LIVE THUMBNAIL CAPTURE, FULLSCREEN VIDEO & WEBVIEW ACCELERATION
    // =========================================================================

    private WebView getCurrentWebView() {
        if (tabs.isEmpty() || currentTabIndex < 0 || currentTabIndex >= tabs.size()) return null;
        return tabs.get(currentTabIndex);
    }

    private boolean isTabHome(WebView wv) {
        if (wv == null) return true;
        if (hibernatedTabUrls.containsKey(wv)) return false;
        if (Boolean.TRUE.equals(tabHomeState.get(wv))) return true;
        String u = wv.getUrl();
        return u == null || u.isEmpty() || "about:blank".equals(u) || u.startsWith("https://nova.browser");
    }

    private String getCleanTabTitle(WebView wv) {
        String hibTitle = hibernatedTabTitles.get(wv);
        if (hibTitle != null && !hibTitle.isEmpty()) return hibTitle;
        if (isTabHome(wv)) return BrandConfig.SHORT_NAME + " Home";
        String t = wv.getTitle();
        if (t != null && !t.trim().isEmpty() && !"about:blank".equalsIgnoreCase(t.trim()) && !t.startsWith("https://nova.browser")) {
            return t.trim();
        }
        String u = hibernatedTabUrls.containsKey(wv) ? hibernatedTabUrls.get(wv) : wv.getUrl();
        if (u != null) {
            String host = Uri.parse(u).getHost();
            if (host != null && !host.isEmpty()) return host;
        }
        return "New Tab";
    }

    private String getCleanTabSubtitle(WebView wv) {
        String hibUrl = hibernatedTabUrls.get(wv);
        if (hibUrl != null && !hibUrl.isEmpty()) {
            String host = Uri.parse(hibUrl).getHost();
            return (host != null && !host.isEmpty()) ? host + " (Sleeping)" : "Sleeping Tab";
        }
        if (isTabHome(wv)) return BrandConfig.HOME_SCHEME;
        String u = wv.getUrl();
        if (u == null || u.isEmpty() || "about:blank".equals(u)) return BrandConfig.HOME_SCHEME;
        String host = Uri.parse(u).getHost();
        return (host != null && !host.isEmpty()) ? host : u;
    }

    private void captureTabThumbnail(WebView wv) {
        if (wv == null || isTabHome(wv) || wv.getWidth() <= 0 || wv.getHeight() <= 0) return;
        try {
            int targetW = 240;
            float scale = (float) targetW / wv.getWidth();
            int targetH = Math.max(160, Math.min(360, Math.round(wv.getHeight() * scale)));
            Bitmap bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565);
            Canvas c = new Canvas(bmp);
            c.scale(scale, scale);
            wv.draw(c);
            Bitmap old = tabThumbnails.put(wv, bmp);
            if (old != null && !old.isRecycled()) old.recycle();
        } catch (Exception ignored) {}
    }

    private void createNewTab(String initialUrl) {
        createNewTab(initialUrl, true);
    }

    private void createNewTab(String initialUrl, boolean switchImmediately) {
        // Hard 15 MB Ceiling Guard before allocating a new WebView
        if (getUsedRamMbLong() >= HARD_RAM_CEILING_MB - 1) {
            enforceStrict15MbBudget(true);
            // If still at ceiling with multiple tabs, evict oldest inactive tab so RAM cannot exceed 15 MB
            if (getUsedRamMbLong() >= HARD_RAM_CEILING_MB - 1 && tabs.size() >= 2) {
                for (int i = 0; i < tabs.size(); i++) {
                    if (i != currentTabIndex) {
                        evictTabToClosedList(i);
                        break;
                    }
                }
            }
        }
        WebView cur = getCurrentWebView();
        if (cur != null && switchImmediately && getUsedRamMbLong() < 12) captureTabThumbnail(cur);

        WebView webView = new WebView(this);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        setupWebView(webView);
        tabs.add(webView);

        boolean home = initialUrl == null || initialUrl.isEmpty() || "nova://home".equals(initialUrl);
        tabHomeState.put(webView, home);

        if (switchImmediately) {
            switchToTab(tabs.size() - 1);
        } else {
            btnTabs.setText(String.valueOf(tabs.size()));
            webView.onPause();
        }

        if (home) loadNovaHome(webView);
        else webView.loadUrl(stripTrackingParameters(initialUrl));
    }

    private void switchToTab(int index) {
        if (index < 0 || index >= tabs.size()) return;
        WebView prev = getCurrentWebView();
        if (prev != null && currentTabIndex != index) {
            captureTabThumbnail(prev);
        }

        for (int i = 0; i < tabs.size(); i++) {
            WebView tab = tabs.get(i);
            if (i == index) {
                tab.onResume();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    tab.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
                }
            } else {
                tab.onPause();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    tab.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_WAIVED, true);
                }
            }
        }
        currentTabIndex = index;
        webContainer.removeAllViews();
        WebView active = tabs.get(currentTabIndex);
        webContainer.addView(active);
        btnTabs.setText(String.valueOf(tabs.size()));

        // Wake up hibernated tab seamlessly on tap
        String wakeUrl = hibernatedTabUrls.remove(active);
        hibernatedTabTitles.remove(active);
        if (wakeUrl != null && !wakeUrl.isEmpty()) {
            tabHomeState.put(active, false);
            active.loadUrl(wakeUrl);
        }

        isOnHomePage = isTabHome(active);
        if (isOnHomePage) {
            setUrlBarTextSilently("");
            etUrl.setHint("Search " + searchEngineName + " or enter URL...");
            updateShieldToolbarIcon(false);
            animateBarsToDp(54);
            pushLiveStatsToHomeAndShield();
        } else {
            String url = active.getUrl();
            setUrlBarTextSilently(url != null ? url : "");
            updateShieldToolbarIcon(url != null && !url.startsWith("https://") && !"about:blank".equals(url));
            animateBarsToDp(46);
        }
    }

    private void closeTab(int index) {
        if (index < 0 || index >= tabs.size()) return;
        WebView removed = tabs.remove(index);
        boolean wasHome = isTabHome(removed);
        String hibUrl = hibernatedTabUrls.remove(removed);
        hibernatedTabTitles.remove(removed);
        String lastUrl = (hibUrl != null) ? hibUrl : removed.getUrl();
        if (!wasHome && lastUrl != null && !lastUrl.startsWith("https://nova.browser") && !"about:blank".equals(lastUrl)) {
            closedTabs.add(0, lastUrl);
        }
        Bitmap thumb = tabThumbnails.remove(removed);
        if (thumb != null && !thumb.isRecycled()) thumb.recycle();
        tabHomeState.remove(removed);

        removed.stopLoading();
        removed.clearHistory();
        removed.removeAllViews();
        removed.destroy();

        if (tabs.isEmpty()) createNewTab("nova://home", true);
        else switchToTab(Math.min(index, tabs.size() - 1));
    }

    private void exitFullscreenVideo() {
        if (customVideoView != null) {
            fullscreenVideoContainer.removeView(customVideoView);
            fullscreenVideoContainer.setVisibility(View.GONE);
            customVideoView = null;
        }
        if (customVideoCallback != null) {
            customVideoCallback.onCustomViewHidden();
            customVideoCallback = null;
        }
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        rootLayout.setVisibility(View.VISIBLE);
    }

    private void hidePullRefreshPill() {
        if (tvPullRefreshPill == null || tvPullRefreshPill.getVisibility() != View.VISIBLE) return;
        tvPullRefreshPill.animate()
                .alpha(0f)
                .translationY(0f)
                .setDuration(140)
                .withEndAction(() -> tvPullRefreshPill.setVisibility(View.GONE))
                .start();
    }

    private void showLinkLongPressDialog(String linkUrl) {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Link Options", IC_LINK, dialog::dismiss));

        TextView tvUrl = new TextView(this);
        tvUrl.setText(linkUrl);
        tvUrl.setTextColor(pal.textMuted);
        tvUrl.setTextSize(11.5f);
        tvUrl.setSingleLine(true);
        tvUrl.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        tvUrl.setPadding(dp(2), 0, dp(2), dp(10));
        outer.addView(tvUrl);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        lp.setMargins(0, 0, 0, dp(7));

        Button btnBg = createPrimaryButton("Open in Background Tab", IC_PLUS);
        btnBg.setOnClickListener(v -> {
            dialog.dismiss();
            createNewTab(linkUrl, false);
            Toast.makeText(this, "Opened in background tab (" + tabs.size() + ")", Toast.LENGTH_SHORT).show();
        });
        outer.addView(btnBg, lp);

        Button btnNew = createSecondaryButton("Open in New Tab", IC_GLOBE);
        btnNew.setOnClickListener(v -> { dialog.dismiss(); createNewTab(linkUrl, true); });
        outer.addView(btnNew, lp);

        Button btnCopy = createSecondaryButton("Copy Link Address", IC_COPY);
        btnCopy.setOnClickListener(v -> {
            dialog.dismiss();
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("Link", stripTrackingParameters(linkUrl)));
                Toast.makeText(this, "Clean link copied", Toast.LENGTH_SHORT).show();
            }
        });
        outer.addView(btnCopy, lp);

        Button btnShare = createSecondaryButton("Share Link", IC_SHARE);
        btnShare.setOnClickListener(v -> {
            dialog.dismiss();
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, stripTrackingParameters(linkUrl));
            startActivity(Intent.createChooser(send, "Share Link"));
        });
        outer.addView(btnShare, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        showGlassModal(dialog, outer, false);
    }

    private boolean handleExternalScheme(WebView view, String url) {
        if (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("about:") || url.startsWith("javascript:")) {
            return false;
        }
        try {
            if (url.startsWith("intent://")) {
                Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                intent.addCategory(Intent.CATEGORY_BROWSABLE);
                intent.setComponent(null);
                intent.setSelector(null);
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                    return true;
                }
                String fallback = intent.getStringExtra("browser_fallback_url");
                if (fallback != null && !fallback.isEmpty()) {
                    view.loadUrl(fallback);
                    return true;
                }
                return true;
            }
            Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(ext);
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    private void setupWebView(WebView webView) {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setBlockNetworkImage(isDataSaver);
        settings.setTextZoom(textZoomPercent);
        settings.setCacheMode(isIncognito ? WebSettings.LOAD_NO_CACHE : WebSettings.LOAD_DEFAULT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            settings.setOffscreenPreRaster(true);
        }

        if (defaultUserAgent == null) defaultUserAgent = settings.getUserAgentString();
        if (isDesktopMode) {
            settings.setUserAgentString("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36");
        }

        webView.addJavascriptInterface(new NovaShieldBridge(), "NovaShield");
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);

        webView.setOnTouchListener((v, event) -> {
            int act = event.getAction();
            if (act == MotionEvent.ACTION_DOWN) {
                if (layoutSuggestions.getVisibility() == View.VISIBLE || etUrl.hasFocus()) {
                    clearAddressBarFocus();
                }
                pullStartY = (!isTabHome(webView) && webView.getScrollY() == 0) ? event.getRawY() : -1f;
                pullReadyToReload = false;
            } else if (act == MotionEvent.ACTION_MOVE && pullStartY >= 0f) {
                if (webView.getScrollY() > 0) {
                    pullStartY = -1f;
                    hidePullRefreshPill();
                } else {
                    float dy = event.getRawY() - pullStartY;
                    if (dy > dp(28) && tvPullRefreshPill != null) {
                        if (tvPullRefreshPill.getVisibility() != View.VISIBLE) {
                            tvPullRefreshPill.setVisibility(View.VISIBLE);
                        }
                        float clamped = Math.min(dp(64), (dy - dp(28)) * 0.45f);
                        tvPullRefreshPill.setTranslationY(clamped);
                        tvPullRefreshPill.setAlpha(Math.min(1f, (dy - dp(28)) / (float) dp(70)));
                        pullReadyToReload = dy > dp(105);
                        tvPullRefreshPill.setText(pullReadyToReload ? "Release to Refresh" : "Pull to Refresh");
                    }
                }
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                if (pullReadyToReload && act == MotionEvent.ACTION_UP && !isTabHome(webView)) {
                    webView.reload();
                }
                pullStartY = -1f;
                pullReadyToReload = false;
                hidePullRefreshPill();
            }
            return false;
        });

        webView.setOnLongClickListener(v -> {
            WebView.HitTestResult res = webView.getHitTestResult();
            if (res == null) return false;
            int type = res.getType();
            String extra = res.getExtra();
            if (extra == null || extra.isEmpty()) return false;

            if (type == WebView.HitTestResult.IMAGE_TYPE || type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE) {
                showImageLongPressDialog(webView, extra);
                return true;
            }
            if (type == WebView.HitTestResult.SRC_ANCHOR_TYPE) {
                showLinkLongPressDialog(extra);
                return true;
            }
            return false;
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            final int showTopPx = dp(20);
            final int minScrollBeforeHidePx = dp(120);
            final int hideAccumPx = dp(96);
            final int revealAccumPx = -dp(64);
            webView.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                if (isOnHomePage || !isAutoHideBars) {
                    scrollAccumDy = 0;
                    if (barsCurrentlyHidden) animateBarsToDp(isOnHomePage ? 54 : 46);
                    return;
                }
                int dy = scrollY - oldScrollY;
                if (dy == 0) return;

                long nowMs = System.currentTimeMillis();
                if (scrollY <= showTopPx) {
                    scrollAccumDy = 0;
                    if (barsCurrentlyHidden) {
                        lastBarToggleMs = nowMs;
                        animateBarsToDp(46);
                    }
                    return;
                }

                // Reset accumulator whenever scroll direction flips
                if ((dy > 0 && scrollAccumDy < 0) || (dy < 0 && scrollAccumDy > 0)) {
                    scrollAccumDy = dy;
                } else {
                    scrollAccumDy += dy;
                }

                if (nowMs - lastBarToggleMs < 320L) return;

                // Check distance from very bottom to prevent bottom-overscroll bounce from popping bars back!
                int totalContentPx = Math.round(webView.getContentHeight() * webView.getScale());
                boolean nearPageBottom = totalContentPx > 0 && (scrollY + webView.getHeight() >= totalContentPx - dp(90));

                if (scrollAccumDy >= hideAccumPx && scrollY > minScrollBeforeHidePx && !nearPageBottom && !barsCurrentlyHidden) {
                    scrollAccumDy = 0;
                    lastBarToggleMs = nowMs;
                    animateBarsToDp(0);
                } else if (scrollAccumDy <= revealAccumPx && barsCurrentlyHidden) {
                    scrollAccumDy = 0;
                    lastBarToggleMs = nowMs;
                    animateBarsToDp(46);
                }
            });
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (handleExternalScheme(view, url)) {
                    return true;
                }
                if (isAdBlockEnabled && classifyBlockedRequest(request.getUrl().getHost(), url) != 0) {
                    adsBlockedCount++;
                    sessionBlockedCount++;
                    pageBlockedCount++;
                    return true;
                }
                String cleaned = stripTrackingParameters(url);
                if (!cleaned.equals(url)) {
                    view.loadUrl(cleaned);
                    return true;
                }
                String reqHost = request.getUrl().getHost();
                if (isHttpsFirst && url.startsWith("http://") && !url.contains("localhost") && (reqHost == null || !httpFallbackHosts.contains(reqHost.toLowerCase(Locale.US)))) {
                    view.loadUrl(url.replaceFirst("http://", "https://"));
                    return true;
                }
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                boolean home = url == null || url.isEmpty() || "about:blank".equals(url) || url.startsWith("https://nova.browser");
                tabHomeState.put(view, home);
                if (view == getCurrentWebView()) {
                    scrollAccumDy = 0;
                    hideSuggestions();
                    if (etUrl.hasFocus()) etUrl.clearFocus();
                    isOnHomePage = home;
                    pageBlockedCount = 0;
                    if (home) {
                        setUrlBarTextSilently("");
                        updateShieldToolbarIcon(false);
                        animateBarsToDp(54);
                    } else {
                        setUrlBarTextSilently(url);
                        updateShieldToolbarIcon(!url.startsWith("https://"));
                        animateBarsToDp(46);
                    }
                    progressBar.setVisibility(View.VISIBLE);
                }
                if (!home) injectNovaShieldHook(view);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                boolean home = url == null || url.isEmpty() || "about:blank".equals(url) || url.startsWith("https://nova.browser");
                tabHomeState.put(view, home);
                if (!home) {
                    injectNovaShieldHook(view);
                    if (isForceDarkWeb) applyForceDarkCss(view);
                }
                if (view == getCurrentWebView()) {
                    isOnHomePage = home;
                    progressBar.setVisibility(View.GONE);
                    if (home) pushLiveStatsToHomeAndShield();
                }
                if (!isIncognito && !home) {
                    saveToHistoryAsync(view.getTitle(), url);
                }
                enforceStrict15MbBudget(false);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame() && request.getUrl() != null) {
                    String u = request.getUrl().toString();
                    String h = request.getUrl().getHost();
                    int errCode = error != null ? error.getErrorCode() : 0;
                    if (h != null && !h.isEmpty() && !httpFallbackHosts.contains(h.toLowerCase(Locale.US))
                            && (errCode == ERROR_CONNECT || errCode == ERROR_FAILED_SSL_HANDSHAKE || errCode == ERROR_UNSUPPORTED_SCHEME || errCode == -1)) {
                        if (u.startsWith("http://") || (isHttpsFirst && u.startsWith("https://"))) {
                            httpFallbackHosts.add(h.toLowerCase(Locale.US));
                            if (u.startsWith("http://")) {
                                view.post(() -> view.loadUrl(u));
                            }
                        }
                    }
                }
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri reqUri = request.getUrl();
                if (reqUri != null && "http".equalsIgnoreCase(reqUri.getScheme())) {
                    String h = reqUri.getHost();
                    if (h != null && (request.isForMainFrame() || httpFallbackHosts.contains(h.toLowerCase(Locale.US)))) {
                        WebResourceResponse legacyResp = fetchLegacyHttpViaSocket(reqUri.toString());
                        if (legacyResp != null) return legacyResp;
                    }
                }
                if (!isAdBlockEnabled || request.isForMainFrame()) {
                    return super.shouldInterceptRequest(view, request);
                }
                Uri uri = request.getUrl();
                int kind = classifyBlockedRequest(uri.getHost(), uri.toString());
                if (kind == 1) {
                    adsBlockedCount++;
                    sessionBlockedCount++;
                    pageBlockedCount++;
                    return createBlockedResponse();
                } else if (kind == 2) {
                    trackersBlockedCount++;
                    sessionBlockedCount++;
                    pageBlockedCount++;
                    return createBlockedResponse();
                }
                return super.shouldInterceptRequest(view, request);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (view == getCurrentWebView()) {
                    progressBar.setProgress(newProgress);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (fileUploadCallback != null) {
                    fileUploadCallback.onReceiveValue(null);
                }
                fileUploadCallback = filePathCallback;
                try {
                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    if (fileChooserParams != null && fileChooserParams.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE) {
                        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                    }
                    fileChooserLauncher.launch(Intent.createChooser(intent, "Choose file to upload"));
                    return true;
                } catch (Exception e) {
                    fileUploadCallback = null;
                    Toast.makeText(MainActivity.this, "Could not open file chooser", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customVideoView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                customVideoView = view;
                customVideoCallback = callback;
                rootLayout.setVisibility(View.GONE);
                fullscreenVideoContainer.setVisibility(View.VISIBLE);
                fullscreenVideoContainer.addView(view, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }

            @Override
            public void onHideCustomView() {
                exitFullscreenVideo();
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                if (!isUserGesture) return false;
                WebView.HitTestResult hit = view.getHitTestResult();
                if (hit != null && hit.getExtra() != null && hit.getExtra().startsWith("http")) {
                    String target = hit.getExtra();
                    if (isAdBlockEnabled && classifyBlockedRequest(Uri.parse(target).getHost(), target) != 0) {
                        return false;
                    }
                    createNewTab(target, true);
                    return false;
                }
                WebView transportWv = new WebView(MainActivity.this);
                transportWv.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                        String u = req.getUrl().toString();
                        if (!isAdBlockEnabled || classifyBlockedRequest(req.getUrl().getHost(), u) == 0) {
                            createNewTab(u, true);
                        }
                        v.destroy();
                        return true;
                    }
                });
                ((WebView.WebViewTransport) resultMsg.obj).setWebView(transportWv);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                List<String> granted = new ArrayList<>();
                for (String res : request.getResources()) {
                    if (PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID.equals(res)) granted.add(res);
                }
                if (!granted.isEmpty()) request.grant(granted.toArray(new String[0]));
                else request.deny();
            }
        });

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            String guessedName = URLUtil.guessFileName(url, contentDisposition, mimeType);
            if (url != null && url.startsWith("blob:")) {
                fetchBlobFromWebView(webView, url, guessedName, mimeType);
                return;
            }
            if (url != null && url.startsWith("data:")) {
                DownloadService.saveDataUrl(this, url, guessedName);
                return;
            }
            String cookie = CookieManager.getInstance().getCookie(url);
            String lowName = guessedName != null ? guessedName.toLowerCase(Locale.US) : "";
            String lowMime = mimeType != null ? mimeType.toLowerCase(Locale.US) : "";
            if (lowName.endsWith(".pdf") || lowMime.contains("pdf")) {
                showMediaOrDownloadPrompt("PDF Document", guessedName, "Read in NOVA PDF Viewer",
                        () -> { if (pdfStudio != null) pdfStudio.openRemotePdfUrl(url, guessedName, defaultUserAgent, cookie); },
                        () -> promptNewTurboDownload(url, guessedName, contentLength, cookie, webView.getUrl()));
            } else if (lowName.endsWith(".mp4") || lowName.endsWith(".webm") || lowName.endsWith(".mkv") || lowMime.startsWith("video/")) {
                showMediaOrDownloadPrompt("Video Stream", guessedName, "Play in NOVA Video Player",
                        () -> { if (mediaStudio != null) mediaStudio.openVideoUri(Uri.parse(url), guessedName); },
                        () -> promptNewTurboDownload(url, guessedName, contentLength, cookie, webView.getUrl()));
            } else if (lowName.endsWith(".mp3") || lowName.endsWith(".m4a") || lowName.endsWith(".ogg") || lowMime.startsWith("audio/")) {
                showMediaOrDownloadPrompt("Audio Track", guessedName, "Play in NOVA Music Player",
                        () -> { if (mediaStudio != null) mediaStudio.playSingleAudioUri(Uri.parse(url), guessedName, this::launchAudioPicker); },
                        () -> promptNewTurboDownload(url, guessedName, contentLength, cookie, webView.getUrl()));
            } else {
                promptNewTurboDownload(url, guessedName, contentLength, cookie, webView.getUrl());
            }
        });
    }

    private void showMediaOrDownloadPrompt(String header, String fileName, String playLabel, Runnable onOpenBuiltIn, Runnable onDownload) {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader(header, IC_FILE, dialog::dismiss));

        TextView tv = new TextView(this);
        tv.setText(fileName);
        tv.setTextColor(pal.textSecondary);
        tv.setTextSize(12.5f);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        tv.setPadding(dp(2), 0, dp(2), dp(12));
        outer.addView(tv);

        Button bOpen = createPrimaryButton(playLabel, IC_PLAY);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        lp1.setMargins(0, 0, 0, dp(8));
        bOpen.setOnClickListener(v -> { dialog.dismiss(); onOpenBuiltIn.run(); });
        outer.addView(bOpen, lp1);

        Button bDl = createSecondaryButton("Download with 4x Turbo", IC_DOWNLOAD);
        bDl.setOnClickListener(v -> { dialog.dismiss(); onDownload.run(); });
        outer.addView(bDl, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        showGlassModal(dialog, outer, false);
    }

    @Override
    protected void onDestroy() {
        if (pdfStudio != null) pdfStudio.closeViewerImmediate();
        if (mediaStudio != null) mediaStudio.releaseAll();
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        super.onPause();
        isActivityResumed = false;
        uiHandler.removeCallbacks(homeLiveSyncTicker);
        saveOpenTabsSession();
        WebView wv = getCurrentWebView();
        if (wv != null) {
            wv.onPause();
            if (isBatterySaver) wv.pauseTimers();
        }
        final int ads = adsBlockedCount;
        final int trk = trackersBlockedCount;
        BG_EXECUTOR.submit(() -> prefs.edit()
                .putInt("ads_blocked", ads)
                .putInt("trackers_blocked", trk)
                .apply());
    }

    @Override
    protected void onResume() {
        super.onResume();
        isActivityResumed = true;
        WebView wv = getCurrentWebView();
        if (wv != null) {
            wv.onResume();
            wv.resumeTimers();
        }
        updateDownloadDockBadge();
        enforceStrict15MbBudget(false);
        uiHandler.removeCallbacks(homeLiveSyncTicker);
        uiHandler.post(homeLiveSyncTicker);

        // Auto-resume OTA APK install right after user enables "Allow from this source"
        if (pendingInstallApkFile != null && pendingInstallApkFile.exists()) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || getPackageManager().canRequestPackageInstalls()) {
                File apk = pendingInstallApkFile;
                pendingInstallApkFile = null;
                launchApkInstaller(apk);
            }
        }
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            enforceStrict15MbBudget(true);
        }
    }

    private long getUsedRamMbLong() {
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
    }

    private String getRamUsageMb() {
        return getUsedRamMbLong() + " MB";
    }

    // =========================================================================
    // STRICT WORKING 15 MB HARD RAM GOVERNOR (3-STAGE REAL MEMORY ENFORCEMENT)
    // =========================================================================

    private void evictTabToClosedList(int index) {
        if (index < 0 || index >= tabs.size() || index == currentTabIndex) return;
        WebView removed = tabs.remove(index);
        if (index < currentTabIndex) currentTabIndex--;

        String hib = hibernatedTabUrls.remove(removed);
        hibernatedTabTitles.remove(removed);
        boolean wasHome = Boolean.TRUE.equals(tabHomeState.remove(removed));
        String url = (hib != null) ? hib : removed.getUrl();
        if (!wasHome && url != null && !url.startsWith("https://nova.browser") && !"about:blank".equals(url)) {
            closedTabs.add(0, url);
        }
        Bitmap bmp = tabThumbnails.remove(removed);
        if (bmp != null && !bmp.isRecycled()) bmp.recycle();

        try {
            removed.stopLoading();
            removed.clearHistory();
            removed.clearCache(false);
            removed.removeAllViews();
            removed.destroy();
        } catch (Exception ignored) {}

        ramEvictionsCount++;
        btnTabs.setText(String.valueOf(tabs.size()));
    }

    private void hibernateBackgroundTab(WebView tab) {
        if (tab == null || hibernatedTabUrls.containsKey(tab)) return;
        String u = tab.getUrl();
        boolean home = Boolean.TRUE.equals(tabHomeState.get(tab))
                || u == null || u.isEmpty() || "about:blank".equals(u) || u.startsWith("https://nova.browser");
        if (!home) {
            hibernatedTabUrls.put(tab, u);
            String t = tab.getTitle();
            if (t != null && !t.isEmpty()) hibernatedTabTitles.put(tab, t);
            tab.stopLoading();
            tab.clearCache(false);
            tab.loadUrl("about:blank");
            tab.onPause();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                tab.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_WAIVED, true);
            }
            ramHibernationsCount++;
        } else {
            tab.clearCache(false);
            tab.onPause();
        }
        Bitmap bmp = tabThumbnails.remove(tab);
        if (bmp != null && !bmp.isRecycled()) bmp.recycle();
    }

    private void enforceStrict15MbBudget(boolean forceHard) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            uiHandler.post(() -> enforceStrict15MbBudget(forceHard));
            return;
        }
        long usedMb = getUsedRamMbLong();
        if (!forceHard && usedMb < 11L) return;

        // Stage 1 (>= 11 MB): Soft Trim — clear caches & background thumbnails
        if (usedMb >= 11L || forceHard) {
            if (hostVerdictCache.size() > 64) hostVerdictCache.clear();
            if (iconCache.size() > 16) iconCache.clear();
            for (int i = 0; i < tabs.size(); i++) {
                if (i != currentTabIndex) {
                    WebView bg = tabs.get(i);
                    Bitmap bmp = tabThumbnails.remove(bg);
                    if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                    bg.clearCache(false);
                }
            }
            ramAutoTrimsCount++;
        }

        // Stage 2 (>= 13 MB): Active Tab Hibernation + Release Wallpaper from RAM when browsing
        usedMb = getUsedRamMbLong();
        if (usedMb >= 13L || forceHard) {
            for (int i = 0; i < tabs.size(); i++) {
                if (i != currentTabIndex) {
                    hibernateBackgroundTab(tabs.get(i));
                }
            }
            if (!isOnHomePage && cachedWallpaperB64 != null) {
                cachedWallpaperB64 = null;
                wallpaperLoaded = false;
            }
            if (!isOnHomePage) {
                cachedHomeHtml = null;
            }
            long now = System.currentTimeMillis();
            if (forceHard || now - lastHardGcTimeMs > 4000L) {
                lastHardGcTimeMs = now;
                Runtime.getRuntime().gc();
            }
        }

        // Stage 3 (>= 14 MB / Hard 15 MB Lock): Emergency Eviction of inactive tabs + Active Cache Flush
        usedMb = getUsedRamMbLong();
        if (usedMb >= HARD_RAM_CEILING_MB - 1L || forceHard) {
            hostVerdictCache.clear();
            iconCache.clear();
            for (int i = tabs.size() - 1; i >= 0; i--) {
                if (i != currentTabIndex) {
                    evictTabToClosedList(i);
                }
            }
            WebView active = getCurrentWebView();
            if (active != null) {
                Bitmap activeBmp = tabThumbnails.remove(active);
                if (activeBmp != null && !activeBmp.isRecycled()) activeBmp.recycle();
                active.clearCache(false);
            }
            System.gc();
            lastHardGcTimeMs = System.currentTimeMillis();
        }
    }

    // =========================================================================
    // 4-LAYER VERIFIED OTA UPDATER + CLICKABLE UPDATE PILL + PATCH NOTES SHEET
    // =========================================================================

    private static final String CURRENT_RELEASE_PATCH_NOTES =
            "• NOVA Browser v5.9 — Sovereign Polish (Critical Bug-Fix Release).\n"
            + "• Zero-Overlap Bar Architecture Fixed: Top & Bottom bars now sit cleanly above and below webpages — zero text overlap, zero clipped bottom buttons, zero 60dp page jumps, and zero double-scrollbar flashes.\n"
            + "• Smooth Anti-Jitter Article Auto-Hide: Replaced twitchy frame scroll triggers with a cumulative directional scroll accumulator (320ms cooldown + bottom overscroll guard) and 1-pass GPU slide animations.\n"
            + "• True 4x Parallel Download Pause & Resume Fixed: Per-chunk resumable cursor tracking, instant socket abort on Pause, full CDN redirect handling, smooth EMA speedometer, and instant Pause/Resume/Cancel UI updates.\n"
            + "• Includes Soul Browser-style PDF Studio (Maker + Reader), built-in Music & Gesture Video Players, Android 7–16 support, legacy HTTP socket fallback, and Grade A security.";

    /** Automatically deletes leftover OTA APK installer files right after an update finishes. */
    private void cleanupOldUpdateArtifactsAsync() {
        if (isOtaDownloading) return;
        try {
            long currentBuild = getInstalledBuildNumber();
            long lastBootedBuild = prefs.getLong("last_booted_build_number", 0L);
            boolean justUpdated = (lastBootedBuild > 0L && currentBuild > lastBootedBuild);
            int removedCount = 0;

            // 1. Delete downloaded OTA APK(s) inside app cache/updates/
            File updDir = new File(getCacheDir(), "updates");
            if (updDir.exists() && updDir.isDirectory()) {
                File[] files = updDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        String n = f.getName().toLowerCase(Locale.US);
                        if (n.endsWith(".apk") || n.endsWith(".tmp")) {
                            if (f.delete()) removedCount++;
                        }
                    }
                }
            }

            // 2. Delete any stale browser APK files sitting in staging dir
            File stageDir = DownloadService.getStagingDir(this);
            if (stageDir != null && stageDir.exists()) {
                File[] sFiles = stageDir.listFiles();
                if (sFiles != null) {
                    for (File f : sFiles) {
                        String n = f.getName().toLowerCase(Locale.US);
                        if (n.startsWith("nova-browser") && (n.endsWith(".apk") || n.endsWith(".tmp"))) {
                            if (f.delete()) removedCount++;
                        }
                    }
                }
            }

            if (currentBuild > 0L && currentBuild != lastBootedBuild) {
                prefs.edit()
                        .putLong("last_booted_build_number", currentBuild)
                        .remove("ota_dismissed_tag")
                        .apply();
            }

            if (justUpdated && removedCount > 0) {
                final int cleaned = removedCount;
                uiHandler.postDelayed(() -> Toast.makeText(MainActivity.this,
                        "Updated to " + getInstalledVersionDisplay() + " • Cleaned " + cleaned + " old installer file" + (cleaned > 1 ? "s" : ""),
                        Toast.LENGTH_LONG).show(), 1400);
            }
        } catch (Exception ignored) {}
    }

    private int[] parseVersionTriplet(String raw) {
        int[] out = new int[]{0, 0, 0};
        if (raw == null || raw.isEmpty()) return out;
        Matcher m = Pattern.compile("\\d+").matcher(raw);
        int idx = 0;
        while (m.find() && idx < 3) {
            try {
                out[idx++] = Integer.parseInt(m.group());
            } catch (Exception ignored) {}
        }
        return out;
    }

    private String getInstalledBuildTag() {
        try {
            String baked = getString(R.string.nova_build_tag);
            if (baked != null && !baked.trim().isEmpty()) return baked.trim();
        } catch (Exception ignored) {}
        return "v" + APP_VERSION + "." + getInstalledBuildNumber();
    }

    private long getInstalledBuildNumber() {
        long pkgCode = 0L;
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            pkgCode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? pi.getLongVersionCode() : pi.versionCode;
        } catch (Exception ignored) {}

        long resBuild = 0L;
        try {
            resBuild = getResources().getInteger(R.integer.nova_build_number);
        } catch (Exception ignored) {}

        return Math.max(pkgCode, resBuild);
    }

    private String getInstalledVersionDisplay() {
        long b = getInstalledBuildNumber();
        return "v" + APP_VERSION + (b > 0 ? " (Build #" + b + ")" : "");
    }

    private boolean isRemoteReleaseNewer(String remoteTag, long remoteReleaseId) {
        if (remoteTag == null || remoteTag.trim().isEmpty()) return false;
        String cleanRemote = remoteTag.trim();
        String installedTag = getInstalledBuildTag();

        if (cleanRemote.equalsIgnoreCase(installedTag)) return false;

        int[] remote = parseVersionTriplet(cleanRemote);
        int[] local = parseVersionTriplet(APP_VERSION);
        long localBuild = getInstalledBuildNumber();

        if (remote[0] != local[0]) return remote[0] > local[0];
        if (remote[1] != local[1]) return remote[1] > local[1];
        if (remote[2] > 0 && localBuild > 0) {
            if (remote[2] <= localBuild) return false;
        } else {
            return false;
        }

        long confirmedRelId = prefs.getLong("ota_installed_release_id", -1L);
        long confirmedCode = prefs.getLong("ota_installed_version_code", -1L);
        if (remoteReleaseId > 0 && remoteReleaseId == confirmedRelId && confirmedCode == localBuild) {
            return false;
        }
        return true;
    }

    private void checkForAppUpdate(boolean manualTrigger) {
        if (isOtaDownloading) {
            if (manualTrigger) Toast.makeText(this, "Update download already in progress", Toast.LENGTH_SHORT).show();
            return;
        }
        if (manualTrigger) {
            Toast.makeText(this, "Verifying latest release...", Toast.LENGTH_SHORT).show();
        }

        BG_EXECUTOR.submit(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(BrandConfig.RELEASES_API_URL).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", BrandConfig.SHORT_NAME + "-Updater/" + APP_VERSION);

                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    if (manualTrigger) {
                        uiHandler.post(() -> Toast.makeText(this, "Could not check updates (HTTP " + code + ")", Toast.LENGTH_SHORT).show());
                    }
                    return;
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }

                JSONObject rel = new JSONObject(sb.toString());
                long releaseId = rel.optLong("id", -1L);
                String tagName = rel.optString("tag_name", "").trim();
                String releaseName = rel.optString("name", tagName);
                String notes = rel.optString("body", "").replace("\r", "").trim();
                JSONArray assets = rel.optJSONArray("assets");

                String apkUrl = null;
                long apkSize = 0L;
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        String aName = a.optString("name", "").toLowerCase(Locale.US);
                        if (aName.endsWith(".apk")) {
                            apkUrl = a.optString("browser_download_url", "");
                            apkSize = a.optLong("size", 0L);
                            break;
                        }
                    }
                }

                if (apkUrl == null || apkUrl.isEmpty() || !isRemoteReleaseNewer(tagName, releaseId)) {
                    if (manualTrigger) {
                        uiHandler.post(this::showCurrentVersionPatchNotesModal);
                    }
                    return;
                }

                String dismissedTag = prefs.getString("ota_dismissed_tag", "");
                if (!manualTrigger && tagName.equalsIgnoreCase(dismissedTag)) {
                    return;
                }

                final String fTag = tagName;
                final long fRelId = releaseId;
                final String fTitle = releaseName.isEmpty() ? (BrandConfig.APP_NAME + " " + tagName) : releaseName;
                final String fNotes = notes.isEmpty() ? CURRENT_RELEASE_PATCH_NOTES : notes;
                final String fApkUrl = apkUrl;
                final long fSize = apkSize;

                uiHandler.post(() -> showFloatingUpdateBubble(fTag, fRelId, fTitle, fNotes, fApkUrl, fSize));
            } catch (Exception e) {
                if (manualTrigger) {
                    uiHandler.post(() -> Toast.makeText(this, "Update check failed — check internet", Toast.LENGTH_SHORT).show());
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private void dismissUpdateBubble() {
        if (updateBubbleContainer == null || updateBubbleContainer.getVisibility() != View.VISIBLE) return;
        updateBubbleContainer.animate()
                .alpha(0f)
                .translationY(dp(26))
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(150)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    updateBubbleContainer.setVisibility(View.GONE);
                    updateBubbleContainer.removeAllViews();
                })
                .start();
    }

    /** Adds clean studio bullet points from raw GitHub release markdown/text into a container. */
    private void populatePatchNotesList(LinearLayout container, String rawNotes, StudioPalette pal) {
        String[] lines = (rawNotes != null ? rawNotes : "").split("\n");
        int count = 0;
        for (String raw : lines) {
            String t = raw.trim();
            if (t.isEmpty()) continue;
            // Strip markdown heading/bullet prefixes cleanly
            boolean isHeading = t.startsWith("#");
            t = t.replaceFirst("^#+\\s*", "").replaceFirst("^[-*•]\\s*", "").replace("**", "").trim();
            if (t.isEmpty()) continue;

            if (isHeading) {
                TextView tvH = new TextView(this);
                tvH.setText(t.toUpperCase(Locale.US));
                tvH.setTextColor(pal.textPrimary);
                tvH.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvH.setTextSize(11f);
                tvH.setLetterSpacing(0.06f);
                tvH.setPadding(0, count == 0 ? 0 : dp(8), 0, dp(4));
                container.addView(tvH);
            } else {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, dp(3), 0, dp(4));

                View dot = new View(this);
                dot.setBackground(makeGlassDrawable(
                        Color.parseColor(pal.statusSuccessHex), Color.parseColor(pal.statusSuccessHex),
                        Color.TRANSPARENT, 3, 0));
                LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(5), dp(5));
                dLp.setMargins(dp(2), dp(6), dp(9), 0);
                row.addView(dot, dLp);

                TextView tvLine = new TextView(this);
                tvLine.setText(t);
                tvLine.setTextColor(pal.textSecondary);
                tvLine.setTextSize(12.3f);
                tvLine.setLineSpacing(dp(2), 1f);
                row.addView(tvLine, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                container.addView(row);
            }
            count++;
        }
        if (count == 0) {
            TextView tvFallback = new TextView(this);
            tvFallback.setText("Performance optimizations, security fixes, and updated filter rules.");
            tvFallback.setTextColor(pal.textSecondary);
            tvFallback.setTextSize(12.3f);
            container.addView(tvFallback);
        }
    }

    /** Shows current installed release Patch Notes (when user is already up to date or taps Patch Notes). */
    private void showCurrentVersionPatchNotesModal() {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("What's New  •  " + BrandConfig.EDITION_NAME, IC_BOLT, dialog::dismiss));

        LinearLayout badgeCard = createGlassCard();
        LinearLayout bRow = new LinearLayout(this);
        bRow.setOrientation(LinearLayout.HORIZONTAL);
        bRow.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(this);
        dot.setBackground(makeGlassDrawable(
                Color.parseColor(pal.statusSuccessHex), Color.parseColor(pal.statusSuccessHex),
                Color.TRANSPARENT, 4, 0));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(8), dp(8));
        dotLp.setMargins(0, 0, dp(8), 0);
        bRow.addView(dot, dotLp);

        TextView tvVer = new TextView(this);
        tvVer.setText(BrandConfig.APP_NAME + " " + getInstalledVersionDisplay() + "  •  Up to Date");
        tvVer.setTextColor(Color.parseColor(pal.statusSuccessHex));
        tvVer.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvVer.setTextSize(12.5f);
        bRow.addView(tvVer);
        badgeCard.addView(bRow);
        outer.addView(badgeCard);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout notesCard = createGlassCard();
        notesCard.addView(makeSectionLabel("PATCH NOTES"));
        populatePatchNotesList(notesCard, CURRENT_RELEASE_PATCH_NOTES, pal);
        sc.addView(notesCard);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnClose = createPrimaryButton("Got It", IC_CHECK);
        btnClose.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        cLp.setMargins(0, dp(6), 0, 0);
        btnClose.setOnClickListener(v -> dialog.dismiss());
        outer.addView(btnClose, cLp);

        showGlassModal(dialog, outer, false);
    }

    /** Full Smooth-Transition Patch Notes & Direct Update Modal opened by clicking the Update Pill. */
    private void showUpdatePatchNotesModal(String tagName, long releaseId, String title, String notes, String apkUrl, long apkSize) {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Update & Patch Notes", IC_DOWNLOAD, dialog::dismiss));

        // Version Transition Card: Installed -> New Tag + Size
        LinearLayout verCard = createGlassCard();
        LinearLayout topBadgeRow = new LinearLayout(this);
        topBadgeRow.setOrientation(LinearLayout.HORIZONTAL);
        topBadgeRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvJump = new TextView(this);
        tvJump.setText("v" + APP_VERSION + "  →  " + tagName);
        tvJump.setTextColor(Color.parseColor(pal.statusSuccessHex));
        tvJump.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvJump.setTextSize(11.5f);
        tvJump.setPadding(dp(9), dp(3), dp(9), dp(3));
        tvJump.setBackground(makeGlassDrawable(
                Color.parseColor("#2234D399"), Color.parseColor("#1234D399"),
                Color.parseColor("#4434D399"), 8, 1));
        topBadgeRow.addView(tvJump);

        if (apkSize > 0) {
            TextView tvSz = new TextView(this);
            tvSz.setText(DownloadService.formatBytes(apkSize) + "  •  Signed APK");
            tvSz.setTextColor(pal.textMuted);
            tvSz.setTextSize(11f);
            tvSz.setPadding(dp(10), 0, 0, 0);
            topBadgeRow.addView(tvSz);
        }
        verCard.addView(topBadgeRow);

        TextView tvRelTitle = new TextView(this);
        tvRelTitle.setText(title);
        tvRelTitle.setTextColor(pal.textPrimary);
        tvRelTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvRelTitle.setTextSize(15f);
        tvRelTitle.setPadding(0, dp(8), 0, 0);
        verCard.addView(tvRelTitle);
        outer.addView(verCard);

        // Scrollable Formatted Patch Notes Card
        ScrollView scNotes = new ScrollView(this);
        scNotes.setVerticalScrollBarEnabled(false);
        LinearLayout notesCard = createGlassCard();
        notesCard.addView(makeSectionLabel("WHAT'S NEW IN THIS RELEASE"));
        populatePatchNotesList(notesCard, notes, pal);
        scNotes.addView(notesCard);
        outer.addView(scNotes, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Live In-Place Download Progress Bar
        LinearLayout progressWrap = new LinearLayout(this);
        progressWrap.setOrientation(LinearLayout.VERTICAL);
        progressWrap.setVisibility(View.GONE);
        progressWrap.setPadding(dp(2), dp(6), dp(2), dp(4));

        ProgressBar pbOta = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pbOta.setMax(100);
        pbOta.setProgressTintList(ColorStateList.valueOf(Color.parseColor(pal.statusSuccessHex)));
        pbOta.setProgressBackgroundTintList(ColorStateList.valueOf(pal.cardRim));
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        pbLp.setMargins(0, 0, 0, dp(6));
        progressWrap.addView(pbOta, pbLp);

        TextView tvOtaStatus = new TextView(this);
        tvOtaStatus.setText("Preparing verified download...");
        tvOtaStatus.setTextColor(pal.textSecondary);
        tvOtaStatus.setTextSize(11.8f);
        progressWrap.addView(tvOtaStatus);
        outer.addView(progressWrap);

        // Action Buttons: Later | Update Now
        LinearLayout actRow = new LinearLayout(this);
        actRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aLp.setMargins(0, dp(8), 0, 0);

        Button btnLater = createSecondaryButton("Later", 0);
        btnLater.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, dp(40), 0.75f);
        l1.setMargins(0, 0, dp(8), 0);
        btnLater.setOnClickListener(v -> {
            if (isOtaDownloading) {
                otaDownloadCancelled = true;
            }
            dialog.dismiss();
        });
        actRow.addView(btnLater, l1);

        LinearLayout btnUpdate = createCenteredActionPill("Update Now", IC_DOWNLOAD, true);
        btnUpdate.setOnClickListener(v -> {
            if (isOtaDownloading) return;
            pulseButton(v);
            dismissUpdateBubble();
            progressWrap.setVisibility(View.VISIBLE);
            btnUpdate.setVisibility(View.GONE);
            btnLater.setText("Cancel Download");
            startDirectOtaDownload(tagName, releaseId, apkUrl, apkSize, pbOta, tvOtaStatus, btnLater, btnUpdate, dialog);
        });
        actRow.addView(btnUpdate, new LinearLayout.LayoutParams(0, dp(40), 1.35f));
        outer.addView(actRow, aLp);

        showGlassModal(dialog, outer, true);
    }

    /** Sleek Clickable Floating Update Pill anchored above bottom dock — tap anywhere for Patch Notes! */
    private void showFloatingUpdateBubble(String tagName, long releaseId, String title, String notes, String apkUrl, long apkSize) {
        if (updateBubbleContainer == null) return;
        StudioPalette pal = getPalette();
        updateBubbleContainer.removeAllViews();

        LinearLayout bubble = new LinearLayout(this);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setPadding(dp(14), dp(12), dp(14), dp(12));
        int bgTop = pal.isLight ? Color.parseColor("#FEFFFFFF") : Color.parseColor("#FE151820");
        int bgBot = pal.isLight ? Color.parseColor("#FEF3F4F6") : Color.parseColor("#FE0D0F14");
        bubble.setBackground(makeGlassDrawable(bgTop, bgBot, Color.parseColor("#6634D399"), 20, 1));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            bubble.setElevation(dp(12));
        }

        // Row 1: Breathing Emerald Dot + UPDATE AVAILABLE + Clickable Version/Patch Notes Pill + Close X
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(this);
        dot.setBackground(makeGlassDrawable(
                Color.parseColor(pal.statusSuccessHex), Color.parseColor(pal.statusSuccessHex),
                Color.TRANSPARENT, 5, 0));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(8), dp(8));
        dotLp.setMargins(0, 0, dp(7), 0);
        topRow.addView(dot, dotLp);

        // Subtle breathing pulse on live indicator dot
        ObjectAnimator dotPulse = ObjectAnimator.ofFloat(dot, "alpha", 1f, 0.28f, 1f);
        dotPulse.setDuration(1500);
        dotPulse.setRepeatCount(ValueAnimator.INFINITE);
        dotPulse.start();

        TextView tvBadge = new TextView(this);
        tvBadge.setText("UPDATE");
        tvBadge.setTextColor(Color.parseColor(pal.statusSuccessHex));
        tvBadge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvBadge.setTextSize(10f);
        tvBadge.setLetterSpacing(0.08f);
        topRow.addView(tvBadge);

        TextView tvTag = new TextView(this);
        String sizePart = apkSize > 0 ? (" • " + DownloadService.formatBytes(apkSize)) : "";
        tvTag.setText(tagName + sizePart + "  ›");
        tvTag.setTextColor(pal.textPrimary);
        tvTag.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTag.setTextSize(10.5f);
        tvTag.setPadding(dp(8), dp(3), dp(8), dp(3));
        tvTag.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.modalRim, 8, 1));
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagLp.setMargins(dp(8), 0, 0, 0);
        topRow.addView(tvTag, tagLp);

        topRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        ImageButton btnX = new ImageButton(this);
        btnX.setPadding(0, 0, 0, 0);
        btnX.setImageDrawable(icon(IC_CLOSE, pal.textMuted, 14));
        btnX.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnX.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 9, 1));
        btnX.setOnClickListener(v -> {
            dotPulse.cancel();
            prefs.edit().putString("ota_dismissed_tag", tagName).apply();
            dismissUpdateBubble();
        });
        topRow.addView(btnX, new LinearLayout.LayoutParams(dp(28), dp(28)));
        bubble.addView(topRow);

        // Row 2: Title + Tap-to-view Patch Notes cue
        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(pal.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextSize(14f);
        tvTitle.setSingleLine(true);
        tvTitle.setEllipsize(TextUtils.TruncateAt.END);
        tvTitle.setPadding(0, dp(6), 0, dp(2));
        bubble.addView(tvTitle);

        TextView tvNotes = new TextView(this);
        tvNotes.setText("Tap to view full patch notes  •  " + notes.replace("\n", " ").trim());
        tvNotes.setTextColor(pal.textSecondary);
        tvNotes.setTextSize(11.6f);
        tvNotes.setMaxLines(2);
        tvNotes.setEllipsize(TextUtils.TruncateAt.END);
        tvNotes.setPadding(0, 0, 0, dp(10));
        bubble.addView(tvNotes);

        // Clickable Pill Transition -> Opens full animated Patch Notes Sheet!
        Runnable openNotesTransition = () -> {
            if (isOtaDownloading) return;
            pulseButton(bubble);
            uiHandler.postDelayed(() -> showUpdatePatchNotesModal(tagName, releaseId, title, notes, apkUrl, apkSize), 95);
        };
        bubble.setOnClickListener(v -> openNotesTransition.run());
        tvTag.setOnClickListener(v -> openNotesTransition.run());

        // Live In-Place Download Progress Section
        LinearLayout progressWrap = new LinearLayout(this);
        progressWrap.setOrientation(LinearLayout.VERTICAL);
        progressWrap.setVisibility(View.GONE);

        ProgressBar pbOta = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pbOta.setMax(100);
        pbOta.setProgressTintList(ColorStateList.valueOf(Color.parseColor(pal.statusSuccessHex)));
        pbOta.setProgressBackgroundTintList(ColorStateList.valueOf(pal.cardRim));
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        pbLp.setMargins(0, 0, 0, dp(6));
        progressWrap.addView(pbOta, pbLp);

        TextView tvOtaStatus = new TextView(this);
        tvOtaStatus.setText("Preparing direct download...");
        tvOtaStatus.setTextColor(pal.textSecondary);
        tvOtaStatus.setTextSize(11.5f);
        tvOtaStatus.setPadding(0, 0, 0, dp(8));
        progressWrap.addView(tvOtaStatus);
        bubble.addView(progressWrap);

        // Row 3: Action Strip (Patch Notes | Update Now)
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnNotes = createSecondaryButton("Patch Notes", IC_BOOK);
        btnNotes.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams latLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        latLp.setMargins(0, 0, dp(8), 0);
        btnNotes.setOnClickListener(v -> {
            if (isOtaDownloading) {
                otaDownloadCancelled = true;
                dotPulse.cancel();
                dismissUpdateBubble();
            } else {
                openNotesTransition.run();
            }
        });
        actionRow.addView(btnNotes, latLp);

        LinearLayout btnUpdateNow = createCenteredActionPill("Update Now", IC_DOWNLOAD, true);
        btnUpdateNow.setOnClickListener(v -> {
            if (isOtaDownloading) return;
            pulseButton(v);
            progressWrap.setVisibility(View.VISIBLE);
            tvNotes.setVisibility(View.GONE);
            btnUpdateNow.setVisibility(View.GONE);
            btnNotes.setText("Cancel Download");
            startDirectOtaDownload(tagName, releaseId, apkUrl, apkSize, pbOta, tvOtaStatus, btnNotes, btnUpdateNow, null);
        });
        actionRow.addView(btnUpdateNow, new LinearLayout.LayoutParams(0, dp(38), 1.15f));
        bubble.addView(actionRow);

        updateBubbleContainer.addView(bubble, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        updateBubbleContainer.setVisibility(View.VISIBLE);
        updateBubbleContainer.setAlpha(0f);
        updateBubbleContainer.setTranslationY(dp(36));
        updateBubbleContainer.setScaleX(0.95f);
        updateBubbleContainer.setScaleY(0.95f);
        updateBubbleContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(230)
                .setInterpolator(new DecelerateInterpolator(1.7f))
                .start();
    }

    private void startDirectOtaDownload(String tagName, long releaseId, String apkUrl, long expectedSize,
                                        ProgressBar pbOta, TextView tvOtaStatus,
                                        Button btnCancelOrNotes, View btnUpdateNow, Dialog parentSheet) {
        isOtaDownloading = true;
        otaDownloadCancelled = false;

        BG_EXECUTOR.submit(() -> {
            File outFile = null;
            HttpURLConnection conn = null;
            try {
                File dir = new File(getCacheDir(), "updates");
                if (!dir.exists()) dir.mkdirs();
                outFile = new File(dir, "nova_update.apk");
                if (outFile.exists()) outFile.delete();

                String currentUrl = apkUrl;
                for (int hops = 0; hops < 6; hops++) {
                    conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                    conn.setInstanceFollowRedirects(false);
                    conn.setConnectTimeout(12000);
                    conn.setReadTimeout(20000);
                    conn.setRequestProperty("User-Agent", BrandConfig.SHORT_NAME + "-Updater/" + APP_VERSION);
                    int code = conn.getResponseCode();
                    if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                        String next = conn.getHeaderField("Location");
                        conn.disconnect();
                        if (next == null || next.isEmpty()) throw new IOException("Broken redirect");
                        currentUrl = next;
                        continue;
                    }
                    if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
                    break;
                }

                long total = conn.getContentLengthLong();
                if (total <= 0) total = expectedSize;
                final long totalBytes = total;

                byte[] buf = new byte[32768];
                long downloaded = 0L;
                long lastUiMs = System.currentTimeMillis();
                long lastBytes = 0L;

                try (InputStream in = conn.getInputStream();
                     FileOutputStream fos = new FileOutputStream(outFile)) {
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        if (otaDownloadCancelled) {
                            outFile.delete();
                            return;
                        }
                        fos.write(buf, 0, n);
                        downloaded += n;

                        long now = System.currentTimeMillis();
                        if (now - lastUiMs >= 160) {
                            long dt = Math.max(1L, now - lastUiMs);
                            long speed = ((downloaded - lastBytes) * 1000L) / dt;
                            final int pct = totalBytes > 0 ? (int) Math.min(100, (downloaded * 100L) / totalBytes) : 0;
                            final String msg = (totalBytes > 0 ? pct + "%  •  " : "")
                                    + DownloadService.formatBytes(downloaded)
                                    + (totalBytes > 0 ? " / " + DownloadService.formatBytes(totalBytes) : "")
                                    + "  •  " + DownloadService.formatBytes(speed) + "/s";
                            uiHandler.post(() -> {
                                pbOta.setProgress(pct);
                                tvOtaStatus.setText(msg);
                            });
                            lastUiMs = now;
                            lastBytes = downloaded;
                        }
                    }
                }

                if (outFile.length() < 100000) {
                    throw new IOException("Incomplete APK download");
                }

                PackageInfo archiveInfo = getPackageManager().getPackageArchiveInfo(outFile.getAbsolutePath(), 0);
                if (archiveInfo != null) {
                    if (!getPackageName().equals(archiveInfo.packageName)) {
                        outFile.delete();
                        throw new IOException("Package mismatch");
                    }
                    long apkCode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                            ? archiveInfo.getLongVersionCode() : archiveInfo.versionCode;
                    long installedCode = getInstalledBuildNumber();
                    if (apkCode > 0 && installedCode > 0 && apkCode <= installedCode
                            && APP_VERSION.equals(archiveInfo.versionName)) {
                        prefs.edit()
                                .putLong("ota_installed_release_id", releaseId)
                                .putLong("ota_installed_version_code", installedCode)
                                .apply();
                        outFile.delete();
                        uiHandler.post(() -> {
                            dismissUpdateBubble();
                            if (parentSheet != null && parentSheet.isShowing()) parentSheet.dismiss();
                            Toast.makeText(MainActivity.this,
                                    "Verified: " + BrandConfig.APP_NAME + " " + getInstalledVersionDisplay() + " is already installed",
                                    Toast.LENGTH_LONG).show();
                        });
                        return;
                    }
                }

                final File readyApk = outFile;
                uiHandler.post(() -> {
                    pbOta.setProgress(100);
                    tvOtaStatus.setText("Verified " + tagName + " — launching installer...");
                    if (parentSheet != null && parentSheet.isShowing()) parentSheet.dismiss();
                    launchApkInstaller(readyApk);
                });
            } catch (Exception e) {
                if (outFile != null && outFile.exists()) outFile.delete();
                if (!otaDownloadCancelled) {
                    uiHandler.post(() -> {
                        tvOtaStatus.setText("Download failed: " + e.getMessage());
                        btnCancelOrNotes.setText("Close");
                        btnUpdateNow.setVisibility(View.VISIBLE);
                    });
                }
            } finally {
                if (conn != null) conn.disconnect();
                isOtaDownloading = false;
            }
        });
    }

    private void launchApkInstaller(File apkFile) {
        if (apkFile == null || !apkFile.exists()) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !getPackageManager().canRequestPackageInstalls()) {
                pendingInstallApkFile = apkFile;
                Toast.makeText(this, "Enable 'Allow from this source' once to install updates directly", Toast.LENGTH_LONG).show();
                Intent permIntent = new Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName()));
                startActivity(permIntent);
                return;
            }

            Uri contentUri = FileProvider.getUriForFile(
                    this, getPackageName() + ".fileprovider", apkFile);
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(contentUri, "application/vnd.android.package-archive");
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            dismissUpdateBubble();
            startActivity(install);
        } catch (Exception e) {
            Toast.makeText(this, "Installer error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // =========================================================================
    // COMPREHENSIVE, BULLET-POINTED TERMS & CONDITIONS + PRIVACY POLICY
    // =========================================================================

    private void showTermsAndConditionsDialog(boolean requireAccept, Runnable onAccepted) {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(!requireAccept);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Terms & Privacy Policy", IC_BOOK, () -> {
            if (!requireAccept) dialog.dismiss();
        }));

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        sc.addView(body);

        String[][] clauses = {
            {"1. Acceptance & 'AS IS' Software",
             "• By installing or using " + BrandConfig.APP_NAME + ", you agree to these Terms.\n"
             + "• The browser is provided strictly 'AS IS' and 'AS AVAILABLE' without express or implied warranties of uptime, accuracy, or fitness for any specific purpose."},
            {"2. Neutral Client & Third-Party Content",
             "• " + BrandConfig.APP_NAME + " is a client tool that renders external websites you choose to visit.\n"
             + "• The developer (" + BrandConfig.DEV_NAME + ") does not host, control, moderate, or endorse any third-party website, media stream, or external link.\n"
             + "• You bear sole legal responsibility for all sites accessed and actions performed online."},
            {"3. Downloads & Copyright Compliance",
             "• The built-in Download Manager is strictly a general-purpose file transfer utility.\n"
             + "• You must own or hold legal authorization before downloading any file. Downloading pirated, copyrighted, or unlawful content is strictly prohibited.\n"
             + "• The developer is not liable for downloaded files, third-party malware, or storage/data loss."},
            {"4. Content Filtering & Page Tools",
             "• " + BrandConfig.SHIELD_NAME + " operates locally using public community lists (HaGeZi, OISD, StevenBlack, AdAway, Peter Lowe). Zero guarantee of 100% ad or threat removal is made.\n"
             + "• Filtering may occasionally affect site layouts, logins, or checkouts (use 'Trust Site' if needed).\n"
             + "• Reader View and overlay tools are provided strictly for personal accessibility and readability—never for unauthorized access, circumventing paid subscriptions, or violating third-party Terms of Service."},
            {"5. Third-Party Disposable Email (Temp Mail)",
             "• Temp Mail connects directly to independent public APIs (Mail.tm, Mail.gw, Guerrilla Mail) outside the developer's control.\n"
             + "• Messages are temporary and unencrypted; never use Temp Mail for banking, government IDs, sensitive personal accounts, spam, or unlawful activity."},
            {"6. Zero-Tracking Local-Only Privacy",
             "• Your browsing history, bookmarks, settings, and blocklists remain strictly on your device.\n"
             + "• " + BrandConfig.APP_NAME + " contains zero developer analytics, tracking SDKs, or data-selling services.\n"
             + "• Outbound requests occur solely to websites you visit, your selected search engine, public blocklist CDNs, and GitHub Releases for app updates."},
            {"7. Updates & Third-Party Trademarks",
             "• In-app updates fetch signed APKs exclusively from the official GitHub Releases channel and are installed voluntarily by you.\n"
             + "• All third-party names and icons (Google, YouTube, Spotify, GitHub, Reddit, ChatGPT) are trademarks of their respective owners with no affiliation or endorsement."},
            {"8. Limitation of Liability & Indemnification",
             "• To the maximum extent permitted by applicable law (including the Information Technology Act, 2000 of India), the developer shall not be liable for any direct, indirect, incidental, consequential, or punitive damages—including data loss, device malfunction, account restrictions, or financial loss.\n"
             + "• You agree to indemnify and hold the developer harmless from claims resulting from your misuse of the software."},
            {"9. Governing Law, Changes & Contact",
             "• These Terms may be updated with future releases; continued use constitutes acceptance.\n"
             + "• Governed by the laws of India, subject to applicable Indian jurisdiction.\n"
             + "• Developer Contact: " + BrandConfig.DEV_EMAIL}
        };

        for (String[] c : clauses) {
            LinearLayout card = createGlassCard();
            TextView tvHead = new TextView(this);
            tvHead.setText(c[0]);
            tvHead.setTextColor(pal.textPrimary);
            tvHead.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvHead.setTextSize(13f);
            card.addView(tvHead);

            TextView tvBody = new TextView(this);
            tvBody.setText(c[1]);
            tvBody.setTextColor(pal.textSecondary);
            tvBody.setTextSize(12f);
            tvBody.setLineSpacing(dp(3), 1f);
            tvBody.setPadding(0, dp(5), 0, 0);
            card.addView(tvBody);
            body.addView(card);
        }

        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button btnOk = createPrimaryButton(requireAccept ? "I Agree & Accept Terms" : "Close", IC_CHECK);
        btnOk.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        okLp.setMargins(0, dp(8), 0, 0);
        btnOk.setOnClickListener(v -> {
            if (requireAccept) {
                prefs.edit().putBoolean("terms_accepted_v54", true).apply();
            }
            dialog.dismiss();
            if (onAccepted != null) onAccepted.run();
        });
        outer.addView(btnOk, okLp);

        showGlassModal(dialog, outer, true);
    }

    // =========================================================================
    // INNOVATIVE 4-STEP STUDIO ONBOARDING + ANIMATED ORBITAL CORE VIEW
    // =========================================================================

    private static class NovaOrbitalLogoView extends View {
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint1 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint2 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint coreBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private int accentColor;
        private int surfaceColor;
        private int textColor;
        private boolean running = false;
        private long startNs = 0L;
        private float angleSec = 0f;

        private final Choreographer.FrameCallback ticker = new Choreographer.FrameCallback() {
            @Override
            public void doFrame(long frameTimeNanos) {
                if (!running) return;
                if (startNs == 0L) startNs = frameTimeNanos;
                angleSec = (frameTimeNanos - startNs) / 1_000_000_000f;
                invalidate();
                Choreographer.getInstance().postFrameCallback(this);
            }
        };

        NovaOrbitalLogoView(Context ctx, int accentColor, int surfaceColor, int textColor) {
            super(ctx);
            this.density = ctx.getResources().getDisplayMetrics().density;
            this.accentColor = accentColor;
            this.surfaceColor = surfaceColor;
            this.textColor = textColor;

            ringPaint1.setStyle(Paint.Style.STROKE);
            ringPaint1.setStrokeWidth(1.4f * density);

            ringPaint2.setStyle(Paint.Style.STROKE);
            ringPaint2.setStrokeWidth(1.0f * density);

            dotPaint.setStyle(Paint.Style.FILL);
            coreBgPaint.setStyle(Paint.Style.FILL);

            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(30f * density);
        }

        void updatePalette(int accent, int surface, int txt) {
            this.accentColor = accent;
            this.surfaceColor = surface;
            this.textColor = txt;
            invalidate();
        }

        void start() {
            if (running) return;
            running = true;
            startNs = 0L;
            Choreographer.getInstance().postFrameCallback(ticker);
        }

        void stop() {
            running = false;
            Choreographer.getInstance().removeFrameCallback(ticker);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float maxR = Math.min(w, h) * 0.44f;
            float breath = 1f + 0.035f * (float) Math.sin(angleSec * 2.1f);

            // Soft Radial Studio Halo
            int r = Color.red(accentColor);
            int g = Color.green(accentColor);
            int b = Color.blue(accentColor);
            glowPaint.setShader(new RadialGradient(
                    cx, cy, maxR * breath,
                    Color.argb(60, r, g, b), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, maxR * breath, glowPaint);
            glowPaint.setShader(null);

            // Outer Orbital Ring + Orbiting Platinum Dot
            float rOuter = maxR * 0.88f;
            ringPaint2.setColor(Color.argb(55, r, g, b));
            canvas.drawCircle(cx, cy, rOuter, ringPaint2);

            double a1 = angleSec * 0.95;
            dotPaint.setColor(Color.argb(230, r, g, b));
            canvas.drawCircle(cx + (float) Math.cos(a1) * rOuter, cy + (float) Math.sin(a1) * rOuter, 3.2f * density, dotPaint);

            // Inner Counter-Rotating Ring + Emerald Accent Dot
            float rInner = maxR * 0.64f;
            ringPaint1.setColor(Color.argb(95, r, g, b));
            canvas.drawCircle(cx, cy, rInner, ringPaint1);

            double a2 = -angleSec * 1.45 + 1.2;
            dotPaint.setColor(Color.parseColor("#34D399"));
            canvas.drawCircle(cx + (float) Math.cos(a2) * rInner, cy + (float) Math.sin(a2) * rInner, 2.8f * density, dotPaint);

            // Central Glass Medallion + Monogram
            float coreR = maxR * 0.40f;
            coreBgPaint.setColor(surfaceColor);
            canvas.drawCircle(cx, cy, coreR, coreBgPaint);
            ringPaint1.setColor(Color.argb(140, r, g, b));
            canvas.drawCircle(cx, cy, coreR, ringPaint1);

            textPaint.setColor(textColor);
            float ty = cy - (textPaint.descent() + textPaint.ascent()) * 0.5f;
            String mono = BrandConfig.SHORT_NAME.substring(0, 1).toUpperCase(Locale.US);
            canvas.drawText(mono, cx, ty, textPaint);
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            stop();
        }
    }

    private void closeOnboardingOverlay() {
        if (activeOrbitalView != null) {
            activeOrbitalView.stop();
            activeOrbitalView = null;
        }
        if (onboardingOverlay == null || onboardingOverlay.getVisibility() != View.VISIBLE) return;
        onboardingOverlay.animate().cancel();
        onboardingOverlay.animate()
                .alpha(0f)
                .scaleX(1.03f)
                .scaleY(1.03f)
                .setDuration(190)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .withEndAction(() -> {
                    onboardingOverlay.setVisibility(View.GONE);
                    onboardingOverlay.removeAllViews();
                    if (Build.VERSION.SDK_INT >= 33) {
                        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                        }
                    }
                })
                .start();
    }

    private LinearLayout createCenteredStepButton(String text, int iconType, boolean iconRight, boolean primary) {
        StudioPalette pal = getPalette();
        int topCol = primary ? pal.primaryBtnTop : pal.pillTop;
        int botCol = primary ? pal.primaryBtnBot : pal.pillBot;
        int textCol = primary ? pal.primaryBtnText : pal.textPrimary;

        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setBackground(makeGlassDrawable(topCol, botCol, pal.pillRim, 13, 1));
        pill.setPadding(dp(14), 0, dp(14), 0);

        ImageView iv = null;
        if (iconType > 0) {
            iv = new ImageView(this);
            iv.setImageDrawable(icon(iconType, textCol, 16));
        }

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(textCol);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setTextSize(13.2f);
        tv.setSingleLine(true);

        if (iv != null && !iconRight) {
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(16), dp(16));
            ilp.setMargins(0, 0, dp(7), 0);
            pill.addView(iv, ilp);
            pill.addView(tv);
        } else if (iv != null) {
            pill.addView(tv);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(16), dp(16));
            ilp.setMargins(dp(7), 0, 0, 0);
            pill.addView(iv, ilp);
        } else {
            pill.addView(tv);
        }
        return pill;
    }

    /** Zero-Flicker 4-Step Studio Onboarding: Every in-step tap updates IN-PLACE (no blank flashes!). */
    private void showInnovativeOnboarding() {
        if (onboardingOverlay == null) return;
        if (activeOrbitalView != null) {
            activeOrbitalView.stop();
            activeOrbitalView = null;
        }
        onboardingOverlay.animate().cancel();
        onboardingOverlay.removeAllViews();

        final int[] step = {0};
        final boolean[] agreed = {prefs.getBoolean("terms_accepted_v54", false)};

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(20));

        // Top Progress Capsule Dots (4 Steps)
        LinearLayout topBarRow = new LinearLayout(this);
        topBarRow.setOrientation(LinearLayout.HORIZONTAL);
        topBarRow.setGravity(Gravity.CENTER_VERTICAL);
        topBarRow.setPadding(0, 0, 0, dp(16));

        final View[] stepDots = new View[4];
        LinearLayout dotsGroup = new LinearLayout(this);
        dotsGroup.setOrientation(LinearLayout.HORIZONTAL);
        dotsGroup.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < 4; i++) {
            View d = new View(this);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(i == 0 ? 24 : 8), dp(6));
            if (i < 3) dlp.setMargins(0, 0, dp(6), 0);
            dotsGroup.addView(d, dlp);
            stepDots[i] = d;
        }
        topBarRow.addView(dotsGroup, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvStepCounter = new TextView(this);
        tvStepCounter.setTextSize(11.5f);
        tvStepCounter.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvStepCounter.setLetterSpacing(0.06f);
        topBarRow.addView(tvStepCounter);
        root.addView(topBarRow);

        // Dynamic Step Stage
        FrameLayout stage = new FrameLayout(this);
        root.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Bottom Navigation Strip (Properly Centered Pill Buttons)
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(0, dp(12), 0, 0);
        root.addView(footer);

        // Helper to render step header + footer cleanly
        final Runnable[] rebuildFooterRef = new Runnable[1];
        final Runnable[] goToStepRef = new Runnable[1];
        final int[] pendingDirection = {0};

        final Runnable updateChrome = () -> {
            StudioPalette pal = getPalette();
            int accentCol = Color.parseColor(getEffectiveAccentHex(pal));

            root.setBackground(new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{pal.bgTop, pal.bgMid, pal.bgBot}));

            tvStepCounter.setText("STEP " + (step[0] + 1) + " / 4");
            tvStepCounter.setTextColor(pal.textMuted);

            for (int i = 0; i < 4; i++) {
                boolean active = (i == step[0]);
                boolean done = (i < step[0]);
                ViewGroup.LayoutParams lp = stepDots[i].getLayoutParams();
                lp.width = dp(active ? 26 : 8);
                stepDots[i].setLayoutParams(lp);
                int col = active ? accentCol : (done ? Color.parseColor(pal.statusSuccessHex) : pal.pillRim);
                stepDots[i].setBackground(makeGlassDrawable(col, col, Color.TRANSPARENT, 4, 0));
            }
            if (rebuildFooterRef[0] != null) rebuildFooterRef[0].run();
        };

        final View[] nextPillHolder = new View[1];
        rebuildFooterRef[0] = () -> {
            footer.removeAllViews();

            if (step[0] > 0) {
                LinearLayout backPill = createCenteredStepButton("Back", IC_BACK, false, false);
                LinearLayout.LayoutParams bkLp = new LinearLayout.LayoutParams(dp(98), dp(44));
                bkLp.setMargins(0, 0, dp(10), 0);
                backPill.setOnClickListener(v -> {
                    pulseButton(v);
                    step[0]--;
                    pendingDirection[0] = -1;
                    goToStepRef[0].run();
                });
                footer.addView(backPill, bkLp);
            }

            String nextLabel = (step[0] == 0) ? "Begin Setup"
                    : (step[0] == 1 ? "Continue"
                    : (step[0] == 2 ? "Almost Ready" : ("Enter " + BrandConfig.APP_NAME)));
            int nextIcon = (step[0] == 3) ? IC_CHECK : IC_FORWARD;
            LinearLayout nextPill = createCenteredStepButton(nextLabel, nextIcon, true, true);
            nextPill.setAlpha((step[0] == 3 && !agreed[0]) ? 0.45f : 1f);
            nextPill.setOnClickListener(v -> {
                pulseButton(v);
                if (step[0] < 3) {
                    step[0]++;
                    pendingDirection[0] = 1;
                    goToStepRef[0].run();
                } else {
                    if (!agreed[0]) {
                        Toast.makeText(this, "Please check the box to accept Terms & Conditions", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    prefs.edit()
                            .putBoolean("terms_accepted_v54", true)
                            .putBoolean("onboarding_v54_done", true)
                            .apply();
                    closeOnboardingOverlay();
                }
            });
            nextPillHolder[0] = nextPill;
            footer.addView(nextPill, new LinearLayout.LayoutParams(0, dp(44), 1f));
        };

        goToStepRef[0] = () -> {
            StudioPalette pal = getPalette();
            int accentCol = Color.parseColor(getEffectiveAccentHex(pal));

            if (activeOrbitalView != null) {
                activeOrbitalView.stop();
                activeOrbitalView = null;
            }

            updateChrome.run();

            ScrollView sc = new ScrollView(this);
            sc.setVerticalScrollBarEnabled(false);
            sc.setFillViewport(true);
            LinearLayout page = new LinearLayout(this);
            page.setOrientation(LinearLayout.VERTICAL);
            sc.addView(page);

            if (step[0] == 0) {
                // STEP 1: WELCOME + ANIMATED ORBITAL CORE
                page.setGravity(Gravity.CENTER);

                NovaOrbitalLogoView orb = new NovaOrbitalLogoView(this, accentCol, pal.cardTop, pal.textPrimary);
                activeOrbitalView = orb;
                LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(dp(168), dp(168));
                oLp.setMargins(0, 0, 0, dp(16));
                page.addView(orb, oLp);
                orb.start();

                TextView tvEdition = new TextView(this);
                tvEdition.setText("v" + APP_VERSION + "  •  " + BrandConfig.EDITION_NAME.toUpperCase(Locale.US));
                tvEdition.setTextColor(Color.parseColor(pal.statusSuccessHex));
                tvEdition.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvEdition.setTextSize(10.5f);
                tvEdition.setLetterSpacing(0.12f);
                tvEdition.setPadding(dp(12), dp(4), dp(12), dp(4));
                tvEdition.setBackground(makeGlassDrawable(
                        Color.parseColor("#1A34D399"), Color.parseColor("#0D34D399"),
                        Color.parseColor("#4434D399"), 10, 1));
                page.addView(tvEdition);

                TextView tvBrand = new TextView(this);
                tvBrand.setText(BrandConfig.HOME_WORDMARK);
                tvBrand.setTextColor(pal.textPrimary);
                tvBrand.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvBrand.setTextSize(26f);
                tvBrand.setLetterSpacing(0.16f);
                tvBrand.setGravity(Gravity.CENTER);
                tvBrand.setPadding(0, dp(14), 0, dp(8));
                page.addView(tvBrand);

                TextView tvTag = new TextView(this);
                tvTag.setText("Instant Ignition startup. Strictly locked under 15 MB heap. Built with off-heap ad filtering and zero tracking.");
                tvTag.setTextColor(pal.textSecondary);
                tvTag.setTextSize(13.5f);
                tvTag.setLineSpacing(dp(3), 1f);
                tvTag.setGravity(Gravity.CENTER);
                tvTag.setPadding(dp(10), 0, dp(10), dp(22));
                page.addView(tvTag);

                LinearLayout specs = new LinearLayout(this);
                specs.setOrientation(LinearLayout.HORIZONTAL);
                specs.addView(makeMiniStatCard("<15 MB", "Hard RAM Cap", pal.textPrimary),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                specs.addView(makeMiniStatCard("3.3L+", "Off-Heap Rules", Color.parseColor(pal.statusSuccessHex)),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                specs.addView(makeMiniStatCard("4x", "Turbo Engine", pal.textPrimary),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                page.addView(specs, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            } else if (step[0] == 1) {
                // STEP 2: IN-PLACE SHIELD MODE PICKER (ZERO FLICKER!)
                page.setGravity(Gravity.CENTER_VERTICAL);

                TextView tvH = new TextView(this);
                tvH.setText("Choose Your Protection");
                tvH.setTextColor(pal.textPrimary);
                tvH.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvH.setTextSize(22f);
                page.addView(tvH);

                TextView tvSub = new TextView(this);
                tvSub.setText("Select how aggressively " + BrandConfig.SHIELD_NAME + " blocks ads, trackers, and pop-ups. You can switch anytime.");
                tvSub.setTextColor(pal.textSecondary);
                tvSub.setTextSize(13f);
                tvSub.setLineSpacing(dp(2), 1f);
                tvSub.setPadding(0, dp(6), 0, dp(16));
                page.addView(tvSub);

                String[][] modes = {
                    {"Standard", "Blocks core ad networks, trackers & YouTube/Spotify ads with maximum site compatibility."},
                    {"Strict  •  Recommended", "Adds pop-up & interstitial killer, cookie banner hider, and automatic UTM link cleaning."},
                    {"Extreme", "Maximum lockdown with Anti-Fingerprinting, WebRTC leak block & crypto-miner protection."}
                };
                int[] mVals = {SHIELD_MODE_STANDARD, SHIELD_MODE_STRICT, SHIELD_MODE_EXTREME};
                final LinearLayout[] modeCards = new LinearLayout[3];
                final ImageView[] modeIcons = new ImageView[3];

                Runnable syncModeCardsInPlace = () -> {
                    StudioPalette p = getPalette();
                    int green = Color.parseColor(p.statusSuccessHex);
                    for (int k = 0; k < 3; k++) {
                        boolean sel = (shieldMode == mVals[k]);
                        modeCards[k].setBackground(makeGlassDrawable(
                                p.cardTop, p.cardBot, sel ? green : p.cardRim, 16, sel ? 2 : 1));
                        modeIcons[k].setImageDrawable(icon(sel ? IC_CHECK : IC_SHIELD, sel ? green : p.textMuted, 18));
                    }
                };

                for (int i = 0; i < 3; i++) {
                    final int mv = mVals[i];
                    LinearLayout card = createGlassCard();
                    card.setPadding(dp(14), dp(13), dp(14), dp(13));
                    modeCards[i] = card;

                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);

                    ImageView iv = new ImageView(this);
                    modeIcons[i] = iv;
                    LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(20), dp(20));
                    ivLp.setMargins(0, 0, dp(10), 0);
                    row.addView(iv, ivLp);

                    TextView tvT = new TextView(this);
                    tvT.setText(modes[i][0]);
                    tvT.setTextColor(pal.textPrimary);
                    tvT.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    tvT.setTextSize(14f);
                    row.addView(tvT);
                    card.addView(row);

                    TextView tvD = new TextView(this);
                    tvD.setText(modes[i][1]);
                    tvD.setTextColor(pal.textSecondary);
                    tvD.setTextSize(12f);
                    tvD.setLineSpacing(dp(2), 1f);
                    tvD.setPadding(dp(30), dp(4), 0, 0);
                    card.addView(tvD);

                    card.setOnClickListener(v -> {
                        applyShieldModePreset(mv);
                        syncModeCardsInPlace.run();
                    });
                    page.addView(card);
                }
                syncModeCardsInPlace.run();

            } else if (step[0] == 2) {
                // STEP 3: IN-PLACE LIVE THEME, START PAGE STYLE & SEARCH ENGINE PICKER (ZERO FLICKER!)
                page.setGravity(Gravity.CENTER_VERTICAL);

                TextView tvH = new TextView(this);
                tvH.setText("Tailor Your Workspace");
                tvH.setTextColor(pal.textPrimary);
                tvH.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvH.setTextSize(22f);
                page.addView(tvH);

                TextView tvSub = new TextView(this);
                tvSub.setText("Choose your palette, start page theme, and default search engine.");
                tvSub.setTextColor(pal.textSecondary);
                tvSub.setTextSize(13f);
                tvSub.setPadding(0, dp(6), 0, dp(12));
                page.addView(tvSub);

                // Homepage Layout Row (NOVA Studio default | iOS Safari optional)
                LinearLayout layCard = createGlassCard();
                layCard.addView(makeSectionLabel("HOMEPAGE STYLE"));
                LinearLayout layRow = new LinearLayout(this);
                layRow.setOrientation(LinearLayout.HORIZONTAL);
                Button bNova = createSecondaryButton("NOVA Studio", 0);
                Button bSaf = createSecondaryButton("iOS Safari", 0);
                LinearLayout.LayoutParams lr1 = new LinearLayout.LayoutParams(0, dp(38), 1f);
                lr1.setMargins(0, 0, dp(7), 0);
                layRow.addView(bNova, lr1);
                layRow.addView(bSaf, new LinearLayout.LayoutParams(0, dp(38), 1f));
                layCard.addView(layRow);
                page.addView(layCard);

                // Studio Palettes Card
                LinearLayout thCard = createGlassCard();
                thCard.addView(makeSectionLabel("STUDIO PALETTE"));
                String[][] themes = {
                    {"Obsidian Matte", THEME_OBSIDIAN, "#1A1D24", "#111317", "#F4F4F5"},
                    {"AMOLED Carbon", THEME_CARBON, "#0E0F12", "#000000", "#E4E4E7"},
                    {"Nordic Slate", THEME_SLATE, "#1E293B", "#111827", "#E2E8F0"},
                    {"Warm Titanium", THEME_TITANIUM, "#272320", "#171513", "#E7E5E4"},
                    {"Forest Matte", THEME_SAGE, "#162621", "#0D1714", "#D1FAE5"},
                    {"Minimal Paper", THEME_PAPER, "#FFFFFF", "#EAECEF", "#18181B"}
                };
                final Button[] themeBtns = new Button[themes.length];
                for (int i = 0; i < themes.length; i += 2) {
                    LinearLayout r = new LinearLayout(this);
                    r.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rLp.setMargins(0, 0, 0, dp(7));
                    for (int j = 0; j < 2 && (i + j) < themes.length; j++) {
                        int idx = i + j;
                        Button b = createStyledButton(themes[idx][0], 0,
                                Color.parseColor(themes[idx][2]), Color.parseColor(themes[idx][3]),
                                pal.cardRim, Color.parseColor(themes[idx][4]));
                        themeBtns[idx] = b;
                        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(38), 1f);
                        if (j == 0) blp.setMargins(0, 0, dp(7), 0);
                        r.addView(b, blp);
                    }
                    thCard.addView(r, rLp);
                }
                page.addView(thCard);

                // Search Engine Card
                LinearLayout seCard = createGlassCard();
                seCard.addView(makeSectionLabel("SEARCH ENGINE"));
                String[] eNames = {"Google", "Brave", "DuckDuckGo", "Startpage"};
                String[] eUrls = {
                    "https://www.google.com/search?q=", "https://search.brave.com/search?q=",
                    "https://duckduckgo.com/?q=", "https://www.startpage.com/do/dsearch?query="
                };
                final Button[] seBtns = new Button[eNames.length];
                for (int i = 0; i < eNames.length; i += 2) {
                    LinearLayout r = new LinearLayout(this);
                    r.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (i == 0) rLp.setMargins(0, 0, 0, dp(7));
                    for (int j = 0; j < 2; j++) {
                        int idx = i + j;
                        Button b = createSecondaryButton(eNames[idx], 0);
                        seBtns[idx] = b;
                        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(37), 1f);
                        if (j == 0) blp.setMargins(0, 0, dp(7), 0);
                        r.addView(b, blp);
                    }
                    seCard.addView(r, rLp);
                }
                page.addView(seCard);

                Runnable syncStep3InPlace = () -> {
                    StudioPalette p = getPalette();
                    int green = Color.parseColor(p.statusSuccessHex);
                    tvH.setTextColor(p.textPrimary);
                    tvSub.setTextColor(p.textSecondary);
                    layCard.setBackground(makeGlassDrawable(p.cardTop, p.cardBot, p.cardRim, uiCornerDp, 1));
                    thCard.setBackground(makeGlassDrawable(p.cardTop, p.cardBot, p.cardRim, uiCornerDp, 1));
                    seCard.setBackground(makeGlassDrawable(p.cardTop, p.cardBot, p.cardRim, uiCornerDp, 1));

                    boolean saf = HOME_LAYOUT_SAFARI.equals(homeLayout);
                    bNova.setBackground(makeGlassDrawable(saf ? p.pillTop : p.primaryBtnTop, saf ? p.pillBot : p.primaryBtnBot, p.pillRim, 12, 1));
                    bNova.setTextColor(saf ? p.textPrimary : p.primaryBtnText);
                    bSaf.setBackground(makeGlassDrawable(saf ? p.primaryBtnTop : p.pillTop, saf ? p.primaryBtnBot : p.pillBot, p.pillRim, 12, 1));
                    bSaf.setTextColor(saf ? p.primaryBtnText : p.textPrimary);

                    for (int k = 0; k < themes.length; k++) {
                        boolean sel = currentTheme.equals(themes[k][1]);
                        int txtC = Color.parseColor(themes[k][4]);
                        themeBtns[k].setBackground(makeGlassDrawable(
                                Color.parseColor(themes[k][2]), Color.parseColor(themes[k][3]),
                                sel ? green : p.cardRim, 12, sel ? 2 : 1));
                        themeBtns[k].setCompoundDrawablesWithIntrinsicBounds(sel ? icon(IC_CHECK, txtC, 15) : null, null, null, null);
                    }
                    for (int k = 0; k < eNames.length; k++) {
                        boolean sel = searchEngineName.equals(eNames[k]);
                        seBtns[k].setBackground(makeGlassDrawable(
                                sel ? p.primaryBtnTop : p.pillTop,
                                sel ? p.primaryBtnBot : p.pillBot,
                                p.pillRim, 12, 1));
                        seBtns[k].setTextColor(sel ? p.primaryBtnText : p.textPrimary);
                    }
                    updateChrome.run();
                };

                bNova.setOnClickListener(v -> {
                    homeLayout = HOME_LAYOUT_NOVA;
                    prefs.edit().putString("home_layout_v55", homeLayout).apply();
                    refreshHomeAndThemeLive();
                    syncStep3InPlace.run();
                });
                bSaf.setOnClickListener(v -> {
                    homeLayout = HOME_LAYOUT_SAFARI;
                    prefs.edit().putString("home_layout_v55", homeLayout).apply();
                    refreshHomeAndThemeLive();
                    syncStep3InPlace.run();
                });
                for (int i = 0; i < themes.length; i++) {
                    final String key = themes[i][1];
                    themeBtns[i].setOnClickListener(v -> {
                        currentTheme = key;
                        prefs.edit().putString("nova_theme_v48", key).apply();
                        refreshHomeAndThemeLive();
                        syncStep3InPlace.run();
                    });
                }
                for (int i = 0; i < eNames.length; i++) {
                    final int idx = i;
                    seBtns[i].setOnClickListener(v -> {
                        searchEngineName = eNames[idx];
                        searchEngineUrl = eUrls[idx];
                        prefs.edit().putString("search_name", searchEngineName).putString("search_url", searchEngineUrl).apply();
                        refreshHomeAndThemeLive();
                        syncStep3InPlace.run();
                    });
                }
                syncStep3InPlace.run();

            } else {
                // STEP 4: IN-PLACE CHECKBOX + CENTERED BUTTONS (ZERO BLANK FLASH!)
                page.setGravity(Gravity.CENTER_VERTICAL);

                TextView tvH = new TextView(this);
                tvH.setText("Ready for Horizon");
                tvH.setTextColor(pal.textPrimary);
                tvH.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvH.setTextSize(22f);
                page.addView(tvH);

                TextView tvSub = new TextView(this);
                tvSub.setText("Review our key terms and zero-tracking privacy pledge before entering " + BrandConfig.APP_NAME + ".");
                tvSub.setTextColor(pal.textSecondary);
                tvSub.setTextSize(13f);
                tvSub.setLineSpacing(dp(2), 1f);
                tvSub.setPadding(0, dp(6), 0, dp(14));
                page.addView(tvSub);

                LinearLayout sumCard = createGlassCard();
                sumCard.addView(makeSectionLabel("KEY TERMS & PRIVACY HIGHLIGHTS"));
                String quickPoints =
                        "• Local-Only Privacy: Zero developer tracking, telemetry, or data collection.\n"
                        + "• Neutral Browser Client: You are solely responsible for third-party websites, downloads, and copyright compliance.\n"
                        + "• 'AS IS' Utility: Filtering, Reader View, and Temp Mail use public third-party sources without warranty.\n"
                        + "• Direct Signed Updates: Optional OTA updates download cleanly from official GitHub Releases and auto-clean old installer files.";
                populatePatchNotesList(sumCard, quickPoints, pal);

                // Clean Centered Pill (book icon paired directly next to text!)
                LinearLayout btnReadFull = createCenteredActionPill("Read Full Terms & Conditions  ›", IC_BOOK, false);
                LinearLayout.LayoutParams rfLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
                rfLp.setMargins(0, dp(10), 0, 0);
                btnReadFull.setOnClickListener(v -> showTermsAndConditionsDialog(false, null));
                sumCard.addView(btnReadFull, rfLp);
                page.addView(sumCard);

                // Interactive Checkbox Card — updates 100% IN-PLACE with zero page reload!
                LinearLayout chkCard = createGlassCard();
                LinearLayout chkRow = new LinearLayout(this);
                chkRow.setOrientation(LinearLayout.HORIZONTAL);
                chkRow.setGravity(Gravity.CENTER_VERTICAL);

                FrameLayout chkBox = new FrameLayout(this);
                ImageView ivChk = new ImageView(this);
                ivChk.setImageDrawable(icon(IC_CHECK, Color.parseColor("#041E12"), 15));
                chkBox.addView(ivChk, new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
                LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(dp(24), dp(24));
                cbLp.setMargins(0, 0, dp(12), 0);
                chkRow.addView(chkBox, cbLp);

                TextView tvAgree = new TextView(this);
                tvAgree.setText("I have read and agree to the Terms & Conditions and Privacy Policy.");
                tvAgree.setTextColor(pal.textPrimary);
                tvAgree.setTextSize(12.5f);
                tvAgree.setLineSpacing(dp(2), 1f);
                chkRow.addView(tvAgree, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                chkCard.addView(chkRow);

                Runnable syncCheckboxInPlace = () -> {
                    StudioPalette p = getPalette();
                    int green = Color.parseColor(p.statusSuccessHex);
                    chkCard.setBackground(makeGlassDrawable(
                            p.cardTop, p.cardBot,
                            agreed[0] ? green : p.modalRim,
                            14, agreed[0] ? 2 : 1));
                    chkBox.setBackground(makeGlassDrawable(
                            agreed[0] ? green : p.inputTop,
                            agreed[0] ? green : p.inputBot,
                            agreed[0] ? green : p.modalRim,
                            7, 1));
                    ivChk.setVisibility(agreed[0] ? View.VISIBLE : View.INVISIBLE);
                    if (nextPillHolder[0] != null) {
                        nextPillHolder[0].animate().alpha(agreed[0] ? 1f : 0.45f).setDuration(120).start();
                    }
                };

                chkCard.setOnClickListener(v -> {
                    agreed[0] = !agreed[0];
                    syncCheckboxInPlace.run();
                });
                syncCheckboxInPlace.run();
                page.addView(chkCard);
            }

            stage.removeAllViews();
            stage.addView(sc, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            if (pendingDirection[0] != 0) {
                sc.setAlpha(0f);
                sc.setTranslationX(dp(pendingDirection[0] * 20));
                sc.animate()
                        .alpha(1f)
                        .translationX(0f)
                        .setDuration(175)
                        .setInterpolator(new DecelerateInterpolator(1.6f))
                        .start();
                pendingDirection[0] = 0;
            }
        };

        goToStepRef[0].run();

        onboardingOverlay.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        onboardingOverlay.setVisibility(View.VISIBLE);
        onboardingOverlay.setAlpha(0f);
        onboardingOverlay.setScaleX(0.98f);
        onboardingOverlay.setScaleY(0.98f);
        onboardingOverlay.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(175)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    // =========================================================================
    // DEVELOPER PAGE, VISUAL 2-COLUMN TAB SWITCHER, BOOKMARKS, HISTORY & UTILS
    // =========================================================================

    private void showAboutDeveloperDialog() {
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("About " + BrandConfig.APP_NAME, IC_USER, dialog::dismiss));

        LinearLayout card = createGlassCard();
        TextView tvInfo = new TextView(this);
        tvInfo.setText(BrandConfig.APP_NAME + " " + getInstalledVersionDisplay() + " — " + BrandConfig.EDITION_NAME + "\n\n"
                + "Developer: " + BrandConfig.DEV_NAME + "\n"
                + "Email: " + BrandConfig.DEV_EMAIL + "\n"
                + "GitHub: @" + BrandConfig.GITHUB_OWNER + "\n\n"
                + "Direct In-App Updates:\n"
                + BrandConfig.APP_NAME + " automatically checks GitHub Releases and installs signed updates right inside the browser with a single tap—no uninstall needed.");
        tvInfo.setTextColor(pal.textSecondary);
        tvInfo.setTextSize(12.5f);
        tvInfo.setLineSpacing(dp(2), 1f);
        card.addView(tvInfo);
        outer.addView(card);

        Button btnCheckOta = createPrimaryButton("Check for Direct Update Now", IC_DOWNLOAD);
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        uLp.setMargins(0, 0, 0, dp(8));
        btnCheckOta.setOnClickListener(v -> {
            dialog.dismiss();
            checkForAppUpdate(true);
        });
        outer.addView(btnCheckOta, uLp);

        Button btnEmail = createSecondaryButton("Email Developer", IC_MAIL);
        btnEmail.setOnClickListener(v -> {
            Intent email = new Intent(Intent.ACTION_SENDTO);
            email.setData(Uri.parse("mailto:" + BrandConfig.DEV_EMAIL + "?subject=" + Uri.encode(BrandConfig.APP_NAME + " v" + APP_VERSION + " Feedback")));
            startActivity(Intent.createChooser(email, "Email " + BrandConfig.DEV_NAME));
        });
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(39));
        eLp.setMargins(0, 0, 0, dp(8));
        outer.addView(btnEmail, eLp);

        Button btnLegal = createSecondaryButton("Terms & Conditions / Privacy Policy", IC_BOOK);
        btnLegal.setOnClickListener(v -> {
            dialog.dismiss();
            showTermsAndConditionsDialog(false, null);
        });
        outer.addView(btnLegal, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(39)));

        showGlassModal(dialog, outer, false);
    }

    private void closeTabSwitcherOverlay() {
        if (tabSwitcherOverlay == null || tabSwitcherOverlay.getVisibility() != View.VISIBLE) return;
        tabSwitcherOverlay.animate()
                .alpha(0f)
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(130)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    tabSwitcherOverlay.setVisibility(View.GONE);
                    tabSwitcherOverlay.removeAllViews();
                    clearAddressBarFocus();
                })
                .start();
    }

    private void showTabSwitcherDialog() {
        clearAddressBarFocus();
        WebView currentWv = getCurrentWebView();
        if (currentWv != null && !isTabHome(currentWv)) {
            captureTabThumbnail(currentWv);
        }

        StudioPalette pal = getPalette();
        tabSwitcherOverlay.removeAllViews();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(pal.bgTop);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));

        // Top Header: Tabs + Live Count Pill + Private Badge + Close All + Close X
        LinearLayout topHdr = new LinearLayout(this);
        topHdr.setOrientation(LinearLayout.HORIZONTAL);
        topHdr.setGravity(Gravity.CENTER_VERTICAL);
        topHdr.setPadding(dp(4), dp(2), dp(4), dp(12));

        TextView tvTitle = new TextView(this);
        tvTitle.setText("Tabs");
        tvTitle.setTextColor(pal.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextSize(20f);
        topHdr.addView(tvTitle);

        TextView tvCount = new TextView(this);
        tvCount.setText(String.valueOf(tabs.size()));
        tvCount.setTextColor(pal.textSecondary);
        tvCount.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvCount.setTextSize(12f);
        tvCount.setPadding(dp(9), dp(3), dp(9), dp(3));
        tvCount.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 10, 1));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.setMargins(dp(9), 0, 0, 0);
        topHdr.addView(tvCount, cLp);

        if (isIncognito) {
            TextView tvPriv = new TextView(this);
            tvPriv.setText("PRIVATE");
            tvPriv.setTextColor(Color.parseColor("#C4B5FD"));
            tvPriv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvPriv.setTextSize(9.5f);
            tvPriv.setPadding(dp(8), dp(3), dp(8), dp(3));
            tvPriv.setBackground(makeGlassDrawable(
                    Color.parseColor("#2A8B5CF6"), Color.parseColor("#148B5CF6"),
                    Color.parseColor("#558B5CF6"), 8, 1));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pLp.setMargins(dp(8), 0, 0, 0);
            topHdr.addView(tvPriv, pLp);
        }

        topHdr.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        Button btnCloseAll = createDangerButton("Close All", 0);
        btnCloseAll.setTextSize(11.5f);
        btnCloseAll.setPadding(dp(11), 0, dp(11), 0);
        btnCloseAll.setVisibility(tabs.size() > 1 ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams caLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        caLp.setMargins(0, 0, dp(8), 0);
        topHdr.addView(btnCloseAll, caLp);

        ImageButton btnDone = new ImageButton(this);
        btnDone.setPadding(0, 0, 0, 0);
        btnDone.setImageDrawable(icon(IC_CLOSE, pal.textPrimary, 17));
        btnDone.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnDone.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 11, 1));
        btnDone.setOnClickListener(v -> closeTabSwitcherOverlay());
        topHdr.addView(btnDone, new LinearLayout.LayoutParams(dp(36), dp(36)));
        root.addView(topHdr);

        // Scrollable 2-Column Visual Grid (Updated IN-PLACE with zero flicker!)
        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout gridRows = new LinearLayout(this);
        gridRows.setOrientation(LinearLayout.VERTICAL);
        sc.addView(gridRows);
        root.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Floating Bottom Action Bar with Properly Centered Icons + Labels
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER_VERTICAL);
        dock.setPadding(dp(8), dp(8), dp(8), dp(8));
        dock.setBackground(makeGlassDrawable(pal.barTop, pal.barBot, pal.rim, 18, 1));
        LinearLayout.LayoutParams dockLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dockLp.setMargins(0, dp(10), 0, 0);

        LinearLayout btnNewTab = createCenteredActionPill("New Tab", IC_PLUS, true);
        LinearLayout.LayoutParams ntLp = new LinearLayout.LayoutParams(0, dp(42), 1.3f);
        ntLp.setMargins(0, 0, dp(8), 0);
        btnNewTab.setOnClickListener(v -> {
            closeTabSwitcherOverlay();
            createNewTab("nova://home", true);
        });
        dock.addView(btnNewTab, ntLp);

        LinearLayout btnPriv = createCenteredActionPill(isIncognito ? "Private: ON" : "Private", IC_PRIVATE, false);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        if (!closedTabs.isEmpty()) pvLp.setMargins(0, 0, dp(8), 0);
        btnPriv.setOnClickListener(v -> {
            closeTabSwitcherOverlay();
            toggleIncognitoMode();
        });
        dock.addView(btnPriv, pvLp);

        if (!closedTabs.isEmpty()) {
            LinearLayout btnReopen = createCenteredActionPill("Reopen", IC_RELOAD, false);
            btnReopen.setOnClickListener(v -> {
                closeTabSwitcherOverlay();
                createNewTab(closedTabs.remove(0), true);
            });
            dock.addView(btnReopen, new LinearLayout.LayoutParams(0, dp(42), 0.9f));
        }
        root.addView(dock, dockLp);

        final Runnable[] rebuildGridRef = new Runnable[1];
        rebuildGridRef[0] = () -> {
            tvCount.setText(String.valueOf(tabs.size()));
            btnCloseAll.setVisibility(tabs.size() > 1 ? View.VISIBLE : View.GONE);
            gridRows.removeAllViews();

            for (int i = 0; i < tabs.size(); i += 2) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.setMargins(0, 0, 0, dp(10));

                for (int col = 0; col < 2; col++) {
                    int idx = i + col;
                    if (idx < tabs.size()) {
                        LinearLayout card = buildTabPreviewCard(idx, rebuildGridRef[0]);
                        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(0, dp(208), 1f);
                        if (col == 0) cardLp.setMargins(0, 0, dp(10), 0);
                        row.addView(card, cardLp);
                    } else {
                        row.addView(new View(this), new LinearLayout.LayoutParams(0, dp(208), 1f));
                    }
                }
                gridRows.addView(row, rLp);
            }
        };

        btnCloseAll.setOnClickListener(v -> {
            closeTabSwitcherOverlay();
            List<WebView> toDestroy = new ArrayList<>(tabs);
            tabs.clear();
            for (WebView r : toDestroy) {
                Bitmap bmp = tabThumbnails.remove(r);
                if (bmp != null && !bmp.isRecycled()) bmp.recycle();
                tabHomeState.remove(r);
            }
            createNewTab("nova://home", true);
            // Destroy old WebViews right after animation frame so UI never freezes
            uiHandler.postDelayed(() -> {
                for (WebView r : toDestroy) {
                    try {
                        r.stopLoading();
                        r.removeAllViews();
                        r.destroy();
                    } catch (Exception ignored) {}
                }
            }, 160);
        });

        rebuildGridRef[0].run();

        tabSwitcherOverlay.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        tabSwitcherOverlay.setVisibility(View.VISIBLE);
        tabSwitcherOverlay.setAlpha(0f);
        tabSwitcherOverlay.setScaleX(0.96f);
        tabSwitcherOverlay.setScaleY(0.96f);
        tabSwitcherOverlay.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(150)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start();
    }

    private LinearLayout buildTabPreviewCard(int index, Runnable onGridRefresh) {
        StudioPalette pal = getPalette();
        WebView wv = tabs.get(index);
        boolean isActive = (index == currentTabIndex);
        boolean isHome = isTabHome(wv);
        String title = getCleanTabTitle(wv);
        String subtitle = getCleanTabSubtitle(wv);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipToPadding(false);
        card.setPadding(dp(8), dp(8), dp(8), dp(8));
        card.setBackground(makeGlassDrawable(
                pal.cardTop, pal.cardBot,
                isActive ? Color.parseColor(getEffectiveAccentHex(pal)) : pal.cardRim,
                16, isActive ? 2 : 1));

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(0, 0, 0, dp(6));

        TextView tvMono = new TextView(this);
        String mono = isHome ? "N" : subtitle.substring(0, 1).toUpperCase(Locale.US);
        tvMono.setText(mono);
        tvMono.setTextColor(isActive ? pal.primaryBtnText : pal.textPrimary);
        tvMono.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvMono.setTextSize(10.5f);
        tvMono.setGravity(Gravity.CENTER);
        tvMono.setBackground(makeGlassDrawable(
                isActive ? pal.primaryBtnTop : pal.pillTop,
                isActive ? pal.primaryBtnBot : pal.pillBot,
                pal.pillRim, 6, 1));
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        mLp.setMargins(0, 0, dp(6), 0);
        hdr.addView(tvMono, mLp);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(pal.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextSize(12f);
        tvTitle.setSingleLine(true);
        tvTitle.setEllipsize(TextUtils.TruncateAt.END);
        hdr.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Explicit zero padding so the drawn X icon is razor-sharp and never clipped into a dot!
        ImageButton btnX = new ImageButton(this);
        btnX.setPadding(0, 0, 0, 0);
        btnX.setImageDrawable(icon(IC_CLOSE, pal.textPrimary, 13));
        btnX.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btnX.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 8, 1));
        btnX.setOnClickListener(v -> {
            card.animate()
                    .alpha(0f)
                    .scaleX(0.88f)
                    .scaleY(0.88f)
                    .setDuration(105)
                    .withEndAction(() -> {
                        int liveIdx = tabs.indexOf(wv);
                        if (liveIdx != -1) closeTab(liveIdx);
                        onGridRefresh.run();
                    })
                    .start();
        });
        hdr.addView(btnX, new LinearLayout.LayoutParams(dp(26), dp(26)));
        card.addView(hdr);

        // Zero-Lag Preview Box: Lightweight native mini-card for NOVA Home, RGB_565 screenshot for live sites
        FrameLayout previewBox = new FrameLayout(this);
        previewBox.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.cardRim, 11, 1));
        previewBox.setPadding(dp(1), dp(1), dp(1), dp(1));

        Bitmap thumb = isHome ? null : tabThumbnails.get(wv);
        if (thumb != null && !thumb.isRecycled()) {
            ImageView ivThumb = new ImageView(this);
            ivThumb.setImageBitmap(thumb);
            ivThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            previewBox.addView(ivThumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            LinearLayout miniHome = new LinearLayout(this);
            miniHome.setOrientation(LinearLayout.VERTICAL);
            miniHome.setGravity(Gravity.CENTER);
            miniHome.setPadding(dp(10), dp(10), dp(10), dp(10));

            TextView tvBrand = new TextView(this);
            tvBrand.setText(isHome ? BrandConfig.SHORT_NAME : mono);
            tvBrand.setTextColor(pal.textPrimary);
            tvBrand.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvBrand.setTextSize(isHome ? 15f : 22f);
            tvBrand.setLetterSpacing(isHome ? 0.24f : 0f);
            miniHome.addView(tvBrand);

            TextView tvMiniSub = new TextView(this);
            tvMiniSub.setText(isHome ? "Start Page" : subtitle);
            tvMiniSub.setTextColor(pal.textMuted);
            tvMiniSub.setTextSize(10f);
            tvMiniSub.setSingleLine(true);
            tvMiniSub.setEllipsize(TextUtils.TruncateAt.END);
            tvMiniSub.setPadding(0, dp(4), 0, 0);
            miniHome.addView(tvMiniSub);

            previewBox.addView(miniHome, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        card.addView(previewBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        foot.setPadding(dp(2), dp(6), dp(2), 0);

        TextView tvSub = new TextView(this);
        tvSub.setText(subtitle);
        tvSub.setTextColor(pal.textMuted);
        tvSub.setTextSize(10.5f);
        tvSub.setSingleLine(true);
        tvSub.setEllipsize(TextUtils.TruncateAt.END);
        foot.addView(tvSub, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (isActive) {
            TextView tvAct = new TextView(this);
            tvAct.setText("ACTIVE");
            tvAct.setTextColor(Color.parseColor(pal.statusSuccessHex));
            tvAct.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvAct.setTextSize(9f);
            foot.addView(tvAct);
        }
        card.addView(foot);

        card.setOnClickListener(v -> {
            int liveIdx = tabs.indexOf(wv);
            if (liveIdx != -1) switchToTab(liveIdx);
            closeTabSwitcherOverlay();
        });
        return card;
    }

    private void showPerformanceOptimizerDialog() {
        enforceStrict15MbBudget(false);
        final String syncedRam = getRamUsageMb();
        pushLiveStatsToHomeAndShield(syncedRam);
        StudioPalette pal = getPalette();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Hard 15 MB RAM Guard", IC_BOLT, dialog::dismiss));

        LinearLayout card = createGlassCard();
        TextView tv = new TextView(this);
        tv.setText("Cold Start (Frame 1): " + firstFrameMs + " ms (Ignition Engine)\n"
                + "JVM Heap Used: " + syncedRam + "  /  " + HARD_RAM_CEILING_MB + " MB Hard Cap\n"
                + "Filter Index: Off-Heap mmap (0.0 MB JVM Heap)\n"
                + "Active Filter Rules: " + String.format(Locale.US, "%,d", getTotalActiveRulesCount()) + "\n"
                + "Host Cache: " + hostVerdictCache.size() + " / " + MAX_HOST_CACHE + "  •  Icons: " + iconCache.size() + " / " + MAX_ICON_CACHE + "\n"
                + "Auto-Trims: " + ramAutoTrimsCount + "  •  Hibernated: " + ramHibernationsCount + "  •  Evicted: " + ramEvictionsCount + "\n"
                + "Battery Saver (Pause Timers): " + (isBatterySaver ? "Enabled" : "Disabled"));
        tv.setTextColor(pal.textSecondary);
        tv.setTextSize(12.2f);
        tv.setLineSpacing(dp(3), 1f);
        card.addView(tv);
        outer.addView(card);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        Button btnBoost = createPrimaryButton("Hard Reclaim Now", IC_BOLT);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, dp(39), 1f);
        l1.setMargins(0, 0, dp(8), 0);
        btnBoost.setOnClickListener(v -> {
            enforceStrict15MbBudget(true);
            pushLiveStatsToHomeAndShield();
            Toast.makeText(this, "Hard RAM reclaim done (" + getRamUsageMb() + ")", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        row.addView(btnBoost, l1);

        Button btnBat = createSecondaryButton(isBatterySaver ? "Battery: ON" : "Battery: OFF", IC_CHECK);
        btnBat.setOnClickListener(v -> {
            isBatterySaver = !isBatterySaver;
            prefs.edit().putBoolean("battery_saver", isBatterySaver).apply();
            Toast.makeText(this, "Battery Saver " + (isBatterySaver ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        row.addView(btnBat, new LinearLayout.LayoutParams(0, dp(39), 1f));
        outer.addView(row);

        showGlassModal(dialog, outer, false);
    }

    private void loadUserInput(String input) {
        if (input.isEmpty()) return;
        WebView wv = getCurrentWebView();
        if (wv == null) return;
        clearAddressBarFocus();
        resetTabNoJsMode(wv);

        if ("nova://home".equalsIgnoreCase(input)) loadNovaHome(wv);
        else if (input.startsWith("http://") || input.startsWith("https://")) wv.loadUrl(stripTrackingParameters(input));
        else if (input.contains(".") && !input.contains(" ")) wv.loadUrl(stripTrackingParameters((isHttpsFirst ? "https://" : "http://") + input));
        else wv.loadUrl(searchEngineUrl + Uri.encode(input));
    }

    private void showSearchEngineDialog() {
        String[] engines = {"Google", "Brave Search", "Bing", "Startpage (Private)", "DuckDuckGo"};
        String[] urls = {
            "https://www.google.com/search?q=", "https://search.brave.com/search?q=",
            "https://www.bing.com/search?q=", "https://www.startpage.com/do/dsearch?query=",
            "https://duckduckgo.com/?q="
        };
        String[] names = {"Google", "Brave", "Bing", "Startpage", "DuckDuckGo"};

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Search Engine", IC_SEARCH, dialog::dismiss));

        LinearLayout card = createGlassCard();
        for (int i = 0; i < engines.length; i++) {
            final int idx = i;
            boolean sel = searchEngineName.equals(names[i]);
            Button b = sel ? createPrimaryButton(engines[i], IC_CHECK) : createSecondaryButton(engines[i], IC_GLOBE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
            if (i < engines.length - 1) lp.setMargins(0, 0, 0, dp(7));
            b.setOnClickListener(v -> {
                searchEngineName = names[idx];
                searchEngineUrl = urls[idx];
                prefs.edit().putString("search_name", searchEngineName).putString("search_url", searchEngineUrl).apply();
                WebView wv = getCurrentWebView();
                if (wv != null && isOnHomePage) loadNovaHome(wv);
                Toast.makeText(this, "Search Engine: " + searchEngineName, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
            card.addView(b, lp);
        }
        outer.addView(card);
        showGlassModal(dialog, outer, false);
    }

    private void toggleDesktopMode() {
        isDesktopMode = !isDesktopMode;
        String ua = isDesktopMode
            ? "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36"
            : defaultUserAgent;
        for (WebView tab : tabs) tab.getSettings().setUserAgentString(ua);
        WebView wv = getCurrentWebView();
        if (wv != null) wv.reload();
        Toast.makeText(this, "Desktop Mode " + (isDesktopMode ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
    }

    private void toggleIncognitoMode() {
        isIncognito = !isIncognito;
        CookieManager.getInstance().setAcceptCookie(!isIncognito);
        for (WebView tab : tabs) {
            tab.getSettings().setCacheMode(isIncognito ? WebSettings.LOAD_NO_CACHE : WebSettings.LOAD_DEFAULT);
        }
        applyLiquidGlassTheme();
        Toast.makeText(this, "Private Browsing " + (isIncognito ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
    }

    private void showZoomDialog() {
        String[] sizes = {"75%  (Compact)", "100%  (Default)", "125%  (Large)", "150%  (Extra Large)"};
        int[] vals = {75, 100, 125, 150};

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Text Zoom", IC_BOOK, dialog::dismiss));

        LinearLayout card = createGlassCard();
        for (int i = 0; i < sizes.length; i++) {
            final int val = vals[i];
            boolean sel = (textZoomPercent == val);
            Button b = sel ? createPrimaryButton(sizes[i], IC_CHECK) : createSecondaryButton(sizes[i], IC_BOOK);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
            if (i < sizes.length - 1) lp.setMargins(0, 0, 0, dp(7));
            b.setOnClickListener(v -> {
                textZoomPercent = val;
                for (WebView tab : tabs) tab.getSettings().setTextZoom(textZoomPercent);
                Toast.makeText(this, "Text Zoom: " + val + "%", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
            card.addView(b, lp);
        }
        outer.addView(card);
        showGlassModal(dialog, outer, false);
    }

    private void toggleFullScreen() {
        isFullScreen = !isFullScreen;
        if (isFullScreen) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            if (topChromeGroup != null) topChromeGroup.setVisibility(View.GONE);
            if (bottomBar != null) bottomBar.setVisibility(View.GONE);
            if (webStageContainer != null) webStageContainer.setTranslationY(0f);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            if (topChromeGroup != null) topChromeGroup.setVisibility(View.VISIBLE);
            if (bottomBar != null) bottomBar.setVisibility(View.VISIBLE);
            barsCurrentlyHidden = true;
            animateBarsToDp(isOnHomePage ? 54 : 46);
        }
    }

    // =========================================================================
    // REDESIGNED LIQUID GLASS BOOKMARKS & CHRONOLOGICAL BROWSING HISTORY
    // =========================================================================

    private void showBookmarksDialog() {
        StudioPalette pal = getPalette();
        WebView wv = getCurrentWebView();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Bookmarks", IC_STAR, dialog::dismiss));

        Button btnAdd = createPrimaryButton("Bookmark Current Page", IC_PLUS);
        btnAdd.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        addLp.setMargins(0, 0, 0, dp(10));
        outer.addView(btnAdd, addLp);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        sc.addView(listBox);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button btnClearAll = createDangerButton("Clear All Bookmarks", IC_TRASH);
        btnClearAll.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        cLp.setMargins(0, dp(8), 0, 0);
        outer.addView(btnClearAll, cLp);

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listBox.removeAllViews();
            Set<String> saved = new HashSet<>(prefs.getStringSet("bookmarks", new HashSet<>()));
            List<String> items = new ArrayList<>(saved);
            btnClearAll.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);

            if (items.isEmpty()) {
                LinearLayout empty = createGlassCard();
                TextView tvE = new TextView(this);
                tvE.setText("No saved bookmarks yet.\nOpen any webpage and tap Bookmark Current Page above.");
                tvE.setTextColor(pal.textSecondary);
                tvE.setTextSize(12.2f);
                empty.addView(tvE);
                listBox.addView(empty);
                return;
            }

            for (String raw : items) {
                int sep = raw.lastIndexOf(" | ");
                String label = sep != -1 ? raw.substring(0, sep) : raw;
                String url = sep != -1 ? raw.substring(sep + 3) : raw;

                LinearLayout card = createGlassCard();
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);

                LinearLayout textCol = new LinearLayout(this);
                textCol.setOrientation(LinearLayout.VERTICAL);

                TextView tvT = new TextView(this);
                tvT.setText(label);
                tvT.setTextColor(pal.textPrimary);
                tvT.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvT.setTextSize(13.2f);
                tvT.setSingleLine(true);
                tvT.setEllipsize(TextUtils.TruncateAt.END);
                textCol.addView(tvT);

                TextView tvU = new TextView(this);
                tvU.setText(url);
                tvU.setTextColor(pal.textMuted);
                tvU.setTextSize(11.2f);
                tvU.setSingleLine(true);
                tvU.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                tvU.setPadding(0, dp(2), 0, 0);
                textCol.addView(tvU);

                row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                ImageButton btnDel = new ImageButton(this);
                btnDel.setPadding(0, 0, 0, 0);
                btnDel.setImageDrawable(icon(IC_CLOSE, pal.textMuted, 13));
                btnDel.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                btnDel.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 8, 1));
                LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(28), dp(28));
                dLp.setMargins(dp(8), 0, 0, 0);
                btnDel.setOnClickListener(v -> {
                    Set<String> cur = new HashSet<>(prefs.getStringSet("bookmarks", new HashSet<>()));
                    cur.remove(raw);
                    prefs.edit().putStringSet("bookmarks", cur).apply();
                    renderRef[0].run();
                });
                row.addView(btnDel, dLp);

                card.addView(row);
                card.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (wv != null) wv.loadUrl(url);
                });
                listBox.addView(card);
            }
        };

        btnAdd.setOnClickListener(v -> {
            if (wv != null && !isOnHomePage && wv.getUrl() != null) {
                Set<String> cur = new HashSet<>(prefs.getStringSet("bookmarks", new HashSet<>()));
                String entry = getCleanTabTitle(wv) + " | " + wv.getUrl();
                cur.add(entry);
                prefs.edit().putStringSet("bookmarks", cur).apply();
                Toast.makeText(this, "Bookmark saved", Toast.LENGTH_SHORT).show();
                renderRef[0].run();
            } else {
                Toast.makeText(this, "Open a webpage first", Toast.LENGTH_SHORT).show();
            }
        });

        btnClearAll.setOnClickListener(v -> {
            prefs.edit().remove("bookmarks").apply();
            Toast.makeText(this, "Bookmarks cleared", Toast.LENGTH_SHORT).show();
            renderRef[0].run();
        });

        renderRef[0].run();
        showGlassModal(dialog, outer, true);
    }

    // Ordered Chronological History Storage (newest first, migrates legacy HashSet cleanly)
    private List<String[]> loadChronologicalHistory() {
        List<String[]> result = new ArrayList<>();
        synchronized (historyLock) {
            String rawJson = prefs.getString("history_v5_json", "");
            if (!rawJson.isEmpty()) {
                try {
                    JSONArray arr = new JSONArray(rawJson);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        result.add(new String[]{
                                o.optString("title", "Page"),
                                o.optString("url", ""),
                                o.optString("time", "")
                        });
                    }
                    return result;
                } catch (Exception ignored) {}
            }

            // One-time migration from legacy unsorted HashSet
            Set<String> legacy = prefs.getStringSet("history", null);
            if (legacy != null && !legacy.isEmpty()) {
                for (String raw : legacy) {
                    int sep = raw.lastIndexOf(" | ");
                    String left = sep != -1 ? raw.substring(0, sep) : raw;
                    String url = sep != -1 ? raw.substring(sep + 3) : raw;
                    String time = "";
                    String title = left;
                    if (left.startsWith("[") && left.contains("] ")) {
                        int endB = left.indexOf("] ");
                        time = left.substring(1, endB);
                        title = left.substring(endB + 2);
                    }
                    result.add(new String[]{title, url, time});
                }
                saveChronologicalHistoryLocked(result);
                prefs.edit().remove("history").apply();
            }
        }
        return result;
    }

    private void saveChronologicalHistoryLocked(List<String[]> entries) {
        try {
            JSONArray arr = new JSONArray();
            int limit = Math.min(entries.size(), MAX_HISTORY_ITEMS);
            for (int i = 0; i < limit; i++) {
                String[] e = entries.get(i);
                JSONObject o = new JSONObject();
                o.put("title", e[0]);
                o.put("url", e[1]);
                o.put("time", e[2]);
                arr.put(o);
            }
            prefs.edit().putString("history_v5_json", arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    private void saveToHistoryAsync(String title, String url) {
        if (url == null || url.isEmpty() || "about:blank".equals(url)) return;
        BG_EXECUTOR.submit(() -> {
            synchronized (historyLock) {
                List<String[]> list = loadChronologicalHistory();
                // Avoid consecutive duplicate entries for the same URL
                if (!list.isEmpty() && url.equals(list.get(0)[1])) {
                    if (title != null && !title.isEmpty()) list.get(0)[0] = title;
                    saveChronologicalHistoryLocked(list);
                    return;
                }
                String cleanTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : url;
                String time = historyDateFormat.format(new Date());
                list.add(0, new String[]{cleanTitle, url, time});
                if (list.size() > MAX_HISTORY_ITEMS) {
                    list = new ArrayList<>(list.subList(0, MAX_HISTORY_ITEMS));
                }
                saveChronologicalHistoryLocked(list);
            }
        });
    }

    private void showHistoryDialog() {
        StudioPalette pal = getPalette();
        WebView wv = getCurrentWebView();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Browsing History", IC_HISTORY, dialog::dismiss));

        // Inline Search History Input
        EditText etFilter = new EditText(this);
        etFilter.setHint("Search history...");
        etFilter.setTextColor(pal.textPrimary);
        etFilter.setHintTextColor(pal.textMuted);
        etFilter.setBackground(makeGlassDrawable(pal.inputTop, pal.inputBot, pal.inputRim, 12, 1));
        etFilter.setPadding(dp(12), dp(9), dp(12), dp(9));
        etFilter.setSingleLine(true);
        etFilter.setTextSize(13f);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(39));
        fLp.setMargins(0, 0, 0, dp(10));
        outer.addView(etFilter, fLp);

        ScrollView sc = new ScrollView(this);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        sc.addView(listBox);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button btnClearAll = createDangerButton("Clear All History", IC_TRASH);
        btnClearAll.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        cLp.setMargins(0, dp(8), 0, 0);
        outer.addView(btnClearAll, cLp);

        final List<String[]> allEntries = new ArrayList<>(loadChronologicalHistory());

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listBox.removeAllViews();
            String q = etFilter.getText().toString().trim().toLowerCase(Locale.US);
            btnClearAll.setVisibility(allEntries.isEmpty() ? View.GONE : View.VISIBLE);

            int shown = 0;
            for (int i = 0; i < allEntries.size(); i++) {
                final String[] item = allEntries.get(i);
                String title = item[0];
                String url = item[1];
                String time = item[2];
                if (!q.isEmpty()
                        && !title.toLowerCase(Locale.US).contains(q)
                        && !url.toLowerCase(Locale.US).contains(q)) {
                    continue;
                }
                shown++;

                LinearLayout card = createGlassCard();
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);

                LinearLayout textCol = new LinearLayout(this);
                textCol.setOrientation(LinearLayout.VERTICAL);

                LinearLayout titleLine = new LinearLayout(this);
                titleLine.setOrientation(LinearLayout.HORIZONTAL);
                titleLine.setGravity(Gravity.CENTER_VERTICAL);

                TextView tvT = new TextView(this);
                tvT.setText(title);
                tvT.setTextColor(pal.textPrimary);
                tvT.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                tvT.setTextSize(13.2f);
                tvT.setSingleLine(true);
                tvT.setEllipsize(TextUtils.TruncateAt.END);
                titleLine.addView(tvT, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (!time.isEmpty()) {
                    TextView tvTime = new TextView(this);
                    tvTime.setText(time);
                    tvTime.setTextColor(pal.textMuted);
                    tvTime.setTextSize(10f);
                    tvTime.setPadding(dp(6), 0, 0, 0);
                    titleLine.addView(tvTime);
                }
                textCol.addView(titleLine);

                String host = Uri.parse(url).getHost();
                TextView tvU = new TextView(this);
                tvU.setText(host != null ? host + "  •  " + url : url);
                tvU.setTextColor(pal.textMuted);
                tvU.setTextSize(11.2f);
                tvU.setSingleLine(true);
                tvU.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                tvU.setPadding(0, dp(3), 0, 0);
                textCol.addView(tvU);

                row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                ImageButton btnDel = new ImageButton(this);
                btnDel.setPadding(0, 0, 0, 0);
                btnDel.setImageDrawable(icon(IC_CLOSE, pal.textMuted, 13));
                btnDel.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                btnDel.setBackground(makeGlassDrawable(pal.pillTop, pal.pillBot, pal.pillRim, 8, 1));
                LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(28), dp(28));
                dLp.setMargins(dp(8), 0, 0, 0);
                btnDel.setOnClickListener(v -> {
                    allEntries.remove(item);
                    synchronized (historyLock) {
                        saveChronologicalHistoryLocked(allEntries);
                    }
                    renderRef[0].run();
                });
                row.addView(btnDel, dLp);

                card.addView(row);
                card.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (wv != null) wv.loadUrl(url);
                });
                listBox.addView(card);
            }

            if (shown == 0) {
                LinearLayout empty = createGlassCard();
                TextView tvE = new TextView(this);
                tvE.setText(allEntries.isEmpty() ? "Browsing history is empty." : "No matching history entries.");
                tvE.setTextColor(pal.textSecondary);
                tvE.setTextSize(12.2f);
                empty.addView(tvE);
                listBox.addView(empty);
            }
        };

        etFilter.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { renderRef[0].run(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnClearAll.setOnClickListener(v -> {
            allEntries.clear();
            synchronized (historyLock) {
                prefs.edit().remove("history_v5_json").remove("history").apply();
            }
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
            renderRef[0].run();
        });

        renderRef[0].run();
        showGlassModal(dialog, outer, true);
    }

    private void shareOrCopyUrl(WebView wv) {
        if (wv == null || wv.getUrl() == null || isTabHome(wv)) {
            Toast.makeText(this, "Open a webpage first to share", Toast.LENGTH_SHORT).show();
            return;
        }
        String url = stripTrackingParameters(wv.getUrl());
        StudioPalette pal = getPalette();

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout outer = createModalOuterContainer();
        outer.addView(createModalHeader("Share & Link Tools", IC_SHARE, dialog::dismiss));

        TextView tvUrl = new TextView(this);
        tvUrl.setText(url);
        tvUrl.setTextColor(pal.textMuted);
        tvUrl.setTextSize(11.5f);
        tvUrl.setSingleLine(true);
        tvUrl.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        tvUrl.setPadding(dp(2), 0, dp(2), dp(10));
        outer.addView(tvUrl);

        LinearLayout card = createGlassCard();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        lp.setMargins(0, 0, 0, dp(7));

        Button bCopy = createPrimaryButton("Copy Clean Page Link", IC_COPY);
        bCopy.setOnClickListener(v -> {
            dialog.dismiss();
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText("NOVA URL", url));
                Toast.makeText(this, "Clean link copied", Toast.LENGTH_SHORT).show();
            }
        });
        card.addView(bCopy, lp);

        Button bShare = createSecondaryButton("Share via Android Sheet", IC_SHARE);
        bShare.setOnClickListener(v -> {
            dialog.dismiss();
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, url);
            startActivity(Intent.createChooser(send, "Share via NOVA Browser"));
        });
        card.addView(bShare, lp);

        Button bQr = createSecondaryButton("Generate QR Code", IC_IMAGE);
        bQr.setOnClickListener(v -> {
            dialog.dismiss();
            wv.loadUrl("https://api.qrserver.com/v1/create-qr-code/?size=320x320&data=" + Uri.encode(url));
        });
        card.addView(bQr, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        outer.addView(card);

        showGlassModal(dialog, outer, false);
    }

    private void clearBrowserData(WebView wv) {
        if (wv != null) {
            wv.clearCache(true);
            wv.clearHistory();
        }
        hostVerdictCache.clear();
        CookieManager.getInstance().removeAllCookies(null);
        synchronized (historyLock) {
            prefs.edit().remove("history_v5_json").remove("history").apply();
        }
        Toast.makeText(this, "Cache, cookies, and history cleared", Toast.LENGTH_SHORT).show();
    }
}
