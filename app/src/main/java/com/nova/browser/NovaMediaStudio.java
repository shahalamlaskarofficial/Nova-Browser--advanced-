package com.nova.browser;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Built-In Native Music Player (with Floating Mini-Player Pill & Playlist)
 * + Soul / MX-Style Full-Screen Gesture Video Player.
 */
public class NovaMediaStudio {

    private static final PathInterpolator SMOOTH_EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    public static class TrackItem {
        public final Uri uri;
        public final String title;
        public TrackItem(Uri uri, String title) {
            this.uri = uri;
            this.title = title;
        }
    }

    private final Activity activity;
    private final FrameLayout videoOverlayHost;
    private final FrameLayout miniMusicHost;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final float density;

    private final List<TrackItem> playlist = new ArrayList<>();
    private int currentTrackIdx = -1;
    private MediaPlayer musicPlayer;
    private int musicLoopMode = 0; // 0 = Off, 1 = Repeat One, 2 = Repeat All
    private float musicSpeed = 1.0f;
    private int sleepMinutes = 0;
    private Runnable sleepStopRunnable;

    private Dialog activeMusicDialog;
    private TextView tvMusicTitle, tvMusicTimeCur, tvMusicTimeDur, tvMiniTitle;
    private SeekBar sbMusic;
    private Button btnMusicPlayPause, btnMiniPlayPause;

    private final Runnable musicTick = new Runnable() {
        @Override
        public void run() {
            if (musicPlayer != null) {
                try {
                    if (musicPlayer.isPlaying()) {
                        int pos = musicPlayer.getCurrentPosition();
                        int dur = Math.max(1, musicPlayer.getDuration());
                        if (sbMusic != null) {
                            sbMusic.setMax(dur);
                            sbMusic.setProgress(pos);
                        }
                        if (tvMusicTimeCur != null) tvMusicTimeCur.setText(formatMs(pos));
                        if (tvMusicTimeDur != null) tvMusicTimeDur.setText(formatMs(dur));
                    }
                } catch (Exception ignored) {}
                uiHandler.postDelayed(this, 450);
            }
        }
    };

    private boolean isVideoOpen = false;
    private VideoView videoView;
    private MediaPlayer videoMediaPlayer;
    private float videoSpeed = 1.0f;
    private boolean videoLoop = false;
    private boolean videoLocked = false;
    private boolean videoHudVisible = true;
    private boolean videoLandscape = false;
    private LinearLayout vTopHud, vBotHud;
    private Button vBtnUnlock;
    private TextView vTvHudFeedback, vTvCur, vTvDur;
    private SeekBar vSeekBar;
    private Button vBtnPlayPause;

    private final Runnable videoHudAutoHide = () -> {
        if (isVideoOpen && videoHudVisible && !videoLocked) {
            setVideoHudVisible(false);
        }
    };

    private final Runnable videoTick = new Runnable() {
        @Override
        public void run() {
            if (!isVideoOpen || videoView == null) return;
            try {
                if (videoView.isPlaying()) {
                    int pos = videoView.getCurrentPosition();
                    int dur = Math.max(1, videoView.getDuration());
                    if (vSeekBar != null) {
                        vSeekBar.setMax(dur);
                        vSeekBar.setProgress(pos);
                    }
                    if (vTvCur != null) vTvCur.setText(formatMs(pos));
                    if (vTvDur != null) vTvDur.setText(formatMs(dur));
                }
            } catch (Exception ignored) {}
            uiHandler.postDelayed(this, 400);
        }
    };

    public NovaMediaStudio(Activity activity, FrameLayout videoOverlayHost, FrameLayout miniMusicHost) {
        this.activity = activity;
        this.videoOverlayHost = videoOverlayHost;
        this.miniMusicHost = miniMusicHost;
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

    private Button makeBtn(String label, boolean primary) {
        Button b = new Button(activity);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(12f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setTextColor(primary ? Color.parseColor("#0B0C0E") : Color.parseColor("#F4F4F5"));
        b.setBackground(pillBg(
                primary ? Color.parseColor("#F4F4F5") : Color.parseColor("#22FFFFFF"),
                primary ? Color.parseColor("#E4E4E7") : Color.parseColor("#14FFFFFF"),
                Color.parseColor("#33FFFFFF"), 12));
        b.setPadding(dp(11), 0, dp(11), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setSingleLine(true);
        return b;
    }

    private String resolveDisplayName(Uri uri, String fallback) {
        if (fallback != null && !fallback.trim().isEmpty()) return fallback.trim();
        if (uri == null) return "Media Track";
        try (Cursor c = activity.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && !n.trim().isEmpty()) return n.trim();
            }
        } catch (Exception ignored) {}
        String seg = uri.getLastPathSegment();
        return (seg != null && !seg.isEmpty()) ? seg : "Media Track";
    }

    private static String formatMs(int ms) {
        if (ms < 0) ms = 0;
        int totalSec = ms / 1000;
        int m = totalSec / 60;
        int s = totalSec % 60;
        return String.format(Locale.US, "%02d:%02d", m, s);
    }

    public void addAndPlayAudioUris(List<Uri> uris, Runnable onPickMoreAudio) {
        if (uris == null || uris.isEmpty()) return;
        int startIdx = playlist.size();
        for (Uri u : uris) {
            playlist.add(new TrackItem(u, resolveDisplayName(u, null)));
        }
        playTrackAt(startIdx);
        showMusicPlayerModal(onPickMoreAudio);
    }

    public void playSingleAudioUri(Uri uri, String title, Runnable onPickMoreAudio) {
        if (uri == null) return;
        int idx = playlist.size();
        playlist.add(new TrackItem(uri, resolveDisplayName(uri, title)));
        playTrackAt(idx);
        showMusicPlayerModal(onPickMoreAudio);
    }

    private void playTrackAt(int index) {
        if (playlist.isEmpty()) return;
        if (index < 0) index = playlist.size() - 1;
        if (index >= playlist.size()) index = 0;
        currentTrackIdx = index;
        TrackItem track = playlist.get(currentTrackIdx);

        releaseMusicPlayerOnly();
        try {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build());
            mp.setDataSource(activity, track.uri);
            mp.setOnPreparedListener(player -> {
                applyMusicSpeed(player);
                player.start();
                updateMusicUiState();
                uiHandler.removeCallbacks(musicTick);
                uiHandler.post(musicTick);
            });
            mp.setOnCompletionListener(player -> {
                if (musicLoopMode == 1) {
                    player.seekTo(0);
                    player.start();
                } else if (musicLoopMode == 2 || currentTrackIdx < playlist.size() - 1) {
                    playTrackAt(currentTrackIdx + 1);
                } else {
                    updateMusicUiState();
                }
            });
            mp.setOnErrorListener((p, what, extra) -> {
                Toast.makeText(activity, "Could not play audio track", Toast.LENGTH_SHORT).show();
                return true;
            });
            mp.prepareAsync();
            musicPlayer = mp;
            updateMusicUiState();
        } catch (Exception e) {
            Toast.makeText(activity, "Audio playback error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void applyMusicSpeed(MediaPlayer mp) {
        if (mp != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                PlaybackParams pp = mp.getPlaybackParams();
                pp.setSpeed(musicSpeed);
                mp.setPlaybackParams(pp);
            } catch (Exception ignored) {}
        }
    }

    private void toggleMusicPlayPause() {
        if (musicPlayer == null) {
            if (!playlist.isEmpty()) playTrackAt(Math.max(0, currentTrackIdx));
            return;
        }
        try {
            if (musicPlayer.isPlaying()) musicPlayer.pause();
            else musicPlayer.start();
            updateMusicUiState();
        } catch (Exception ignored) {}
    }

    private void updateMusicUiState() {
        boolean playing = false;
        try { playing = musicPlayer != null && musicPlayer.isPlaying(); } catch (Exception ignored) {}
        String curName = (currentTrackIdx >= 0 && currentTrackIdx < playlist.size())
                ? playlist.get(currentTrackIdx).title
                : "No Track Selected";

        if (tvMusicTitle != null) tvMusicTitle.setText(curName);
        if (tvMiniTitle != null) tvMiniTitle.setText(curName);
        if (btnMusicPlayPause != null) btnMusicPlayPause.setText(playing ? "Pause" : "Play");
        if (btnMiniPlayPause != null) btnMiniPlayPause.setText(playing ? "II" : "Play");
    }

    public void showMusicPlayerModal(Runnable onPickAudioFromDevice) {
        hideMiniMusicPill();
        if (activeMusicDialog != null && activeMusicDialog.isShowing()) {
            activeMusicDialog.dismiss();
        }

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        activeMusicDialog = dialog;

        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(dp(16), dp(14), dp(16), dp(16));
        outer.setBackground(pillBg(Color.parseColor("#FA14171F"), Color.parseColor("#FA0C0E13"), Color.parseColor("#33FFFFFF"), 22));

        LinearLayout hdr = new LinearLayout(activity);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(0, 0, 0, dp(12));

        TextView tvHdr = new TextView(activity);
        tvHdr.setText("NOVA Music Player");
        tvHdr.setTextColor(Color.parseColor("#F4F4F5"));
        tvHdr.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvHdr.setTextSize(16.5f);
        hdr.addView(tvHdr, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button btnMin = makeBtn("Minimize", false);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(33));
        mLp.setMargins(0, 0, dp(6), 0);
        btnMin.setOnClickListener(v -> {
            dialog.dismiss();
            if (musicPlayer != null && !playlist.isEmpty()) {
                showMiniMusicPill(onPickAudioFromDevice);
            }
        });
        hdr.addView(btnMin, mLp);

        Button btnStop = makeBtn("Stop", false);
        btnStop.setTextColor(Color.parseColor("#F87171"));
        btnStop.setOnClickListener(v -> {
            stopMusicCompletely();
            dialog.dismiss();
        });
        hdr.addView(btnStop, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(33)));
        outer.addView(hdr);

        LinearLayout npCard = new LinearLayout(activity);
        npCard.setOrientation(LinearLayout.VERTICAL);
        npCard.setPadding(dp(14), dp(14), dp(14), dp(14));
        npCard.setBackground(pillBg(Color.parseColor("#E81B1F28"), Color.parseColor("#E813161D"), Color.parseColor("#24FFFFFF"), 16));
        LinearLayout.LayoutParams npLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        npLp.setMargins(0, 0, 0, dp(10));

        TextView tvSub = new TextView(activity);
        tvSub.setText("NOW PLAYING");
        tvSub.setTextColor(Color.parseColor("#34D399"));
        tvSub.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvSub.setTextSize(10f);
        tvSub.setLetterSpacing(0.1f);
        npCard.addView(tvSub);

        tvMusicTitle = new TextView(activity);
        tvMusicTitle.setTextColor(Color.parseColor("#F4F4F5"));
        tvMusicTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvMusicTitle.setTextSize(15.5f);
        tvMusicTitle.setSingleLine(true);
        tvMusicTitle.setEllipsize(TextUtils.TruncateAt.END);
        tvMusicTitle.setPadding(0, dp(4), 0, dp(10));
        npCard.addView(tvMusicTitle);

        sbMusic = new SeekBar(activity);
        sbMusic.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (fromUser && musicPlayer != null) {
                    try { musicPlayer.seekTo(p); } catch (Exception ignored) {}
                    if (tvMusicTimeCur != null) tvMusicTimeCur.setText(formatMs(p));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        npCard.addView(sbMusic);

        LinearLayout timeRow = new LinearLayout(activity);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        tvMusicTimeCur = new TextView(activity);
        tvMusicTimeCur.setText("00:00");
        tvMusicTimeCur.setTextColor(Color.parseColor("#A1A1AA"));
        tvMusicTimeCur.setTextSize(11f);
        timeRow.addView(tvMusicTimeCur, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        tvMusicTimeDur = new TextView(activity);
        tvMusicTimeDur.setText("00:00");
        tvMusicTimeDur.setTextColor(Color.parseColor("#A1A1AA"));
        tvMusicTimeDur.setTextSize(11f);
        timeRow.addView(tvMusicTimeDur);
        npCard.addView(timeRow);

        LinearLayout ctrlRow = new LinearLayout(activity);
        ctrlRow.setOrientation(LinearLayout.HORIZONTAL);
        ctrlRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crLp.setMargins(0, dp(12), 0, dp(10));

        Button btnPrev = makeBtn("Prev", false);
        btnPrev.setOnClickListener(v -> playTrackAt(currentTrackIdx - 1));
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(40), 0.85f);
        b1.setMargins(0, 0, dp(8), 0);
        ctrlRow.addView(btnPrev, b1);

        btnMusicPlayPause = makeBtn("Play", true);
        btnMusicPlayPause.setOnClickListener(v -> toggleMusicPlayPause());
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, dp(40), 1.3f);
        b2.setMargins(0, 0, dp(8), 0);
        ctrlRow.addView(btnMusicPlayPause, b2);

        Button btnNext = makeBtn("Next", false);
        btnNext.setOnClickListener(v -> playTrackAt(currentTrackIdx + 1));
        ctrlRow.addView(btnNext, new LinearLayout.LayoutParams(0, dp(40), 0.85f));
        npCard.addView(ctrlRow, crLp);

        LinearLayout utilRow = new LinearLayout(activity);
        utilRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnLoop = makeBtn(loopLabel(), false);
        btnLoop.setTextSize(11f);
        LinearLayout.LayoutParams u1 = new LinearLayout.LayoutParams(0, dp(34), 1f);
        u1.setMargins(0, 0, dp(6), 0);
        btnLoop.setOnClickListener(v -> {
            musicLoopMode = (musicLoopMode + 1) % 3;
            btnLoop.setText(loopLabel());
        });
        utilRow.addView(btnLoop, u1);

        Button btnSpd = makeBtn(String.format(Locale.US, "%.2gx", musicSpeed), false);
        btnSpd.setTextSize(11f);
        LinearLayout.LayoutParams u2 = new LinearLayout.LayoutParams(0, dp(34), 1f);
        u2.setMargins(0, 0, dp(6), 0);
        btnSpd.setOnClickListener(v -> {
            float[] spds = {0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
            int next = 1;
            for (int i = 0; i < spds.length; i++) {
                if (Math.abs(spds[i] - musicSpeed) < 0.05f) { next = (i + 1) % spds.length; break; }
            }
            musicSpeed = spds[next];
            applyMusicSpeed(musicPlayer);
            btnSpd.setText(String.format(Locale.US, "%.2gx", musicSpeed));
        });
        utilRow.addView(btnSpd, u2);

        Button btnSleep = makeBtn(sleepMinutes > 0 ? ("Sleep: " + sleepMinutes + "m") : "Sleep: Off", false);
        btnSleep.setTextSize(11f);
        btnSleep.setOnClickListener(v -> {
            int[] mins = {0, 15, 30, 60};
            int next = 0;
            for (int i = 0; i < mins.length; i++) {
                if (mins[i] == sleepMinutes) { next = (i + 1) % mins.length; break; }
            }
            sleepMinutes = mins[next];
            if (sleepStopRunnable != null) uiHandler.removeCallbacks(sleepStopRunnable);
            if (sleepMinutes > 0) {
                sleepStopRunnable = () -> {
                    stopMusicCompletely();
                    Toast.makeText(activity, "Sleep timer finished — music stopped", Toast.LENGTH_SHORT).show();
                };
                uiHandler.postDelayed(sleepStopRunnable, sleepMinutes * 60_000L);
            }
            btnSleep.setText(sleepMinutes > 0 ? ("Sleep: " + sleepMinutes + "m") : "Sleep: Off");
        });
        utilRow.addView(btnSleep, new LinearLayout.LayoutParams(0, dp(34), 1f));
        npCard.addView(utilRow);
        outer.addView(npCard, npLp);

        Button btnPickAudio = makeBtn("+ Add Audio Files from Device", true);
        LinearLayout.LayoutParams pkLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(39));
        pkLp.setMargins(0, 0, 0, dp(10));
        btnPickAudio.setOnClickListener(v -> {
            dialog.dismiss();
            if (onPickAudioFromDevice != null) onPickAudioFromDevice.run();
        });
        outer.addView(btnPickAudio, pkLp);

        ScrollView sc = new ScrollView(activity);
        sc.setVerticalScrollBarEnabled(false);
        LinearLayout qList = new LinearLayout(activity);
        qList.setOrientation(LinearLayout.VERTICAL);
        if (playlist.isEmpty()) {
            TextView tvE = new TextView(activity);
            tvE.setText("Queue is empty — tap '+ Add Audio Files from Device' or open any audio file from Downloads.");
            tvE.setTextColor(Color.parseColor("#A1A1AA"));
            tvE.setTextSize(12f);
            tvE.setPadding(dp(4), dp(8), dp(4), dp(8));
            qList.addView(tvE);
        } else {
            for (int i = 0; i < playlist.size(); i++) {
                final int idx = i;
                boolean cur = (i == currentTrackIdx);
                Button tb = makeBtn((i + 1) + ". " + playlist.get(i).title, cur);
                tb.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(37));
                tLp.setMargins(0, 0, 0, dp(6));
                tb.setOnClickListener(v -> {
                    playTrackAt(idx);
                    dialog.dismiss();
                    showMusicPlayerModal(onPickAudioFromDevice);
                });
                qList.addView(tb, tLp);
            }
        }
        sc.addView(qList);
        outer.addView(sc, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));

        FrameLayout wrap = new FrameLayout(activity);
        wrap.setPadding(dp(12), dp(14), dp(12), dp(14));
        wrap.addView(outer);
        dialog.setContentView(wrap);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setWindowAnimations(0);
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setDimAmount(0.65f);
        }
        dialog.setOnCancelListener(d -> {
            if (musicPlayer != null && !playlist.isEmpty()) showMiniMusicPill(onPickAudioFromDevice);
        });
        updateMusicUiState();
        dialog.show();
    }

    private String loopLabel() {
        if (musicLoopMode == 1) return "Loop: One";
        if (musicLoopMode == 2) return "Loop: All";
        return "Loop: Off";
    }

    private void showMiniMusicPill(Runnable onPickAudio) {
        if (miniMusicHost == null) return;
        miniMusicHost.removeAllViews();

        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(12), dp(7), dp(8), dp(7));
        pill.setBackground(pillBg(Color.parseColor("#F5141720"), Color.parseColor("#F50C0E14"), Color.parseColor("#5534D399"), 18));

        View dot = new View(activity);
        dot.setBackground(pillBg(Color.parseColor("#34D399"), Color.parseColor("#34D399"), Color.TRANSPARENT, 4));
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(8), dp(8));
        dLp.setMargins(0, 0, dp(8), 0);
        pill.addView(dot, dLp);

        tvMiniTitle = new TextView(activity);
        tvMiniTitle.setTextColor(Color.parseColor("#F4F4F5"));
        tvMiniTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvMiniTitle.setTextSize(12.2f);
        tvMiniTitle.setSingleLine(true);
        tvMiniTitle.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(tvMiniTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        btnMiniPlayPause = makeBtn("II", true);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(44), dp(30));
        pLp.setMargins(dp(8), 0, dp(6), 0);
        btnMiniPlayPause.setOnClickListener(v -> toggleMusicPlayPause());
        pill.addView(btnMiniPlayPause, pLp);

        Button btnCloseMini = makeBtn("X", false);
        btnCloseMini.setOnClickListener(v -> stopMusicCompletely());
        pill.addView(btnCloseMini, new LinearLayout.LayoutParams(dp(30), dp(30)));

        pill.setOnClickListener(v -> showMusicPlayerModal(onPickAudio));

        miniMusicHost.addView(pill, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        miniMusicHost.setVisibility(View.VISIBLE);
        miniMusicHost.setAlpha(0f);
        miniMusicHost.setTranslationY(dp(20));
        miniMusicHost.animate()
                .alpha(1f).translationY(0f)
                .setDuration(170)
                .setInterpolator(SMOOTH_EASE)
                .withLayer()
                .start();
        updateMusicUiState();
    }

    private void hideMiniMusicPill() {
        if (miniMusicHost == null) return;
        miniMusicHost.setVisibility(View.GONE);
        miniMusicHost.removeAllViews();
        tvMiniTitle = null;
        btnMiniPlayPause = null;
    }

    private void releaseMusicPlayerOnly() {
        uiHandler.removeCallbacks(musicTick);
        if (musicPlayer != null) {
            try { musicPlayer.stop(); } catch (Exception ignored) {}
            try { musicPlayer.release(); } catch (Exception ignored) {}
            musicPlayer = null;
        }
    }

    public void stopMusicCompletely() {
        if (sleepStopRunnable != null) {
            uiHandler.removeCallbacks(sleepStopRunnable);
            sleepStopRunnable = null;
        }
        releaseMusicPlayerOnly();
        hideMiniMusicPill();
    }

    public boolean isVideoShowing() {
        return isVideoOpen;
    }

    public void openVideoUri(Uri uri, String title) {
        if (uri == null) return;
        stopMusicCompletely();
        closeVideoImmediate();

        isVideoOpen = true;
        videoLocked = false;
        videoHudVisible = true;
        videoSpeed = 1.0f;
        videoLandscape = false;
        String safeTitle = resolveDisplayName(uri, title);

        videoOverlayHost.removeAllViews();

        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(Color.BLACK);

        videoView = new VideoView(activity);
        FrameLayout.LayoutParams vvLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER);
        root.addView(videoView, vvLp);

        vTvHudFeedback = new TextView(activity);
        vTvHudFeedback.setTextColor(Color.WHITE);
        vTvHudFeedback.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        vTvHudFeedback.setTextSize(15f);
        vTvHudFeedback.setPadding(dp(18), dp(10), dp(18), dp(10));
        vTvHudFeedback.setBackground(pillBg(Color.parseColor("#CC0D1017"), Color.parseColor("#CC0D1017"), Color.parseColor("#44FFFFFF"), 16));
        vTvHudFeedback.setVisibility(View.GONE);
        root.addView(vTvHudFeedback, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        View gestureLayer = new View(activity);
        setupVideoGestures(gestureLayer);
        root.addView(gestureLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        vTopHud = new LinearLayout(activity);
        vTopHud.setOrientation(LinearLayout.HORIZONTAL);
        vTopHud.setGravity(Gravity.CENTER_VERTICAL);
        vTopHud.setPadding(dp(10), dp(10), dp(10), dp(10));
        vTopHud.setBackground(pillBg(Color.parseColor("#D810131A"), Color.parseColor("#D80A0C10"), Color.parseColor("#2AFFFFFF"), 16));

        Button btnClose = makeBtn("Close", false);
        btnClose.setOnClickListener(v -> closeVideo());
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(33));
        cLp.setMargins(0, 0, dp(8), 0);
        vTopHud.addView(btnClose, cLp);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(safeTitle);
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextSize(13.5f);
        tvTitle.setSingleLine(true);
        tvTitle.setEllipsize(TextUtils.TruncateAt.END);
        vTopHud.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button btnRot = makeBtn("Rotate", false);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(33));
        rLp.setMargins(dp(6), 0, dp(6), 0);
        btnRot.setOnClickListener(v -> {
            videoLandscape = !videoLandscape;
            activity.setRequestedOrientation(videoLandscape
                    ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            scheduleVideoHudAutoHide();
        });
        vTopHud.addView(btnRot, rLp);

        Button btnSpd = makeBtn("1x", false);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(33));
        sLp.setMargins(0, 0, dp(6), 0);
        btnSpd.setOnClickListener(v -> {
            float[] spds = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
            int next = 2;
            for (int i = 0; i < spds.length; i++) {
                if (Math.abs(spds[i] - videoSpeed) < 0.05f) { next = (i + 1) % spds.length; break; }
            }
            videoSpeed = spds[next];
            applyVideoSpeed();
            btnSpd.setText(String.format(Locale.US, "%.2gx", videoSpeed));
            showVideoFeedback("Speed " + String.format(Locale.US, "%.2gx", videoSpeed));
            scheduleVideoHudAutoHide();
        });
        vTopHud.addView(btnSpd, sLp);

        Button btnLock = makeBtn("Lock", false);
        btnLock.setOnClickListener(v -> {
            videoLocked = true;
            setVideoHudVisible(false);
            vBtnUnlock.setVisibility(View.VISIBLE);
            showVideoFeedback("Screen Locked");
        });
        vTopHud.addView(btnLock, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(33)));

        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        topLp.setMargins(dp(10), dp(10), dp(10), 0);
        root.addView(vTopHud, topLp);

        vBtnUnlock = makeBtn("Unlock Screen", true);
        vBtnUnlock.setVisibility(View.GONE);
        vBtnUnlock.setOnClickListener(v -> {
            videoLocked = false;
            vBtnUnlock.setVisibility(View.GONE);
            setVideoHudVisible(true);
            showVideoFeedback("Unlocked");
        });
        FrameLayout.LayoutParams ulLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36), Gravity.START | Gravity.CENTER_VERTICAL);
        ulLp.setMargins(dp(14), 0, 0, 0);
        root.addView(vBtnUnlock, ulLp);

        vBotHud = new LinearLayout(activity);
        vBotHud.setOrientation(LinearLayout.VERTICAL);
        vBotHud.setPadding(dp(12), dp(10), dp(12), dp(12));
        vBotHud.setBackground(pillBg(Color.parseColor("#D810131A"), Color.parseColor("#D80A0C10"), Color.parseColor("#2AFFFFFF"), 18));

        LinearLayout tRow = new LinearLayout(activity);
        tRow.setOrientation(LinearLayout.HORIZONTAL);
        tRow.setGravity(Gravity.CENTER_VERTICAL);

        vTvCur = new TextView(activity);
        vTvCur.setText("00:00");
        vTvCur.setTextColor(Color.WHITE);
        vTvCur.setTextSize(11.5f);
        tRow.addView(vTvCur);

        vSeekBar = new SeekBar(activity);
        vSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (fromUser && videoView != null) {
                    videoView.seekTo(p);
                    if (vTvCur != null) vTvCur.setText(formatMs(p));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { uiHandler.removeCallbacks(videoHudAutoHide); }
            @Override public void onStopTrackingTouch(SeekBar sb) { scheduleVideoHudAutoHide(); }
        });
        tRow.addView(vSeekBar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        vTvDur = new TextView(activity);
        vTvDur.setText("00:00");
        vTvDur.setTextColor(Color.parseColor("#A1A1AA"));
        vTvDur.setTextSize(11.5f);
        tRow.addView(vTvDur);
        vBotHud.addView(tRow);

        LinearLayout cRow = new LinearLayout(activity);
        cRow.setOrientation(LinearLayout.HORIZONTAL);
        cRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crLp.setMargins(0, dp(8), 0, 0);

        Button btnBack10 = makeBtn("-10s", false);
        btnBack10.setOnClickListener(v -> seekVideoBy(-10000));
        LinearLayout.LayoutParams k1 = new LinearLayout.LayoutParams(0, dp(36), 0.9f);
        k1.setMargins(0, 0, dp(6), 0);
        cRow.addView(btnBack10, k1);

        vBtnPlayPause = makeBtn("Pause", true);
        vBtnPlayPause.setOnClickListener(v -> {
            if (videoView == null) return;
            if (videoView.isPlaying()) {
                videoView.pause();
                vBtnPlayPause.setText("Play");
            } else {
                videoView.start();
                vBtnPlayPause.setText("Pause");
            }
            scheduleVideoHudAutoHide();
        });
        LinearLayout.LayoutParams k2 = new LinearLayout.LayoutParams(0, dp(36), 1.2f);
        k2.setMargins(0, 0, dp(6), 0);
        cRow.addView(vBtnPlayPause, k2);

        Button btnFwd10 = makeBtn("+10s", false);
        btnFwd10.setOnClickListener(v -> seekVideoBy(10000));
        LinearLayout.LayoutParams k3 = new LinearLayout.LayoutParams(0, dp(36), 0.9f);
        k3.setMargins(0, 0, dp(6), 0);
        cRow.addView(btnFwd10, k3);

        Button btnLoop = makeBtn("Loop: Off", false);
        btnLoop.setOnClickListener(v -> {
            videoLoop = !videoLoop;
            if (videoMediaPlayer != null) videoMediaPlayer.setLooping(videoLoop);
            btnLoop.setText(videoLoop ? "Loop: On" : "Loop: Off");
            scheduleVideoHudAutoHide();
        });
        cRow.addView(btnLoop, new LinearLayout.LayoutParams(0, dp(36), 0.95f));
        vBotHud.addView(cRow, crLp);

        FrameLayout.LayoutParams botLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        botLp.setMargins(dp(10), 0, dp(10), dp(14));
        root.addView(vBotHud, botLp);

        videoOverlayHost.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        videoOverlayHost.setVisibility(View.VISIBLE);
        videoOverlayHost.setAlpha(0f);
        videoOverlayHost.animate().alpha(1f).setDuration(180).setInterpolator(SMOOTH_EASE).withLayer().start();

        activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        videoView.setVideoURI(uri);
        videoView.setOnPreparedListener(mp -> {
            videoMediaPlayer = mp;
            mp.setLooping(videoLoop);
            applyVideoSpeed();
            videoView.start();
            if (vBtnPlayPause != null) vBtnPlayPause.setText("Pause");
            uiHandler.removeCallbacks(videoTick);
            uiHandler.post(videoTick);
            scheduleVideoHudAutoHide();
        });
        videoView.setOnCompletionListener(mp -> {
            if (!videoLoop && vBtnPlayPause != null) vBtnPlayPause.setText("Replay");
            setVideoHudVisible(true);
        });
        videoView.setOnErrorListener((mp, what, extra) -> {
            Toast.makeText(activity, "Could not play this video format", Toast.LENGTH_LONG).show();
            closeVideo();
            return true;
        });
    }

    private void setupVideoGestures(View layer) {
        final float[] downX = {0f};
        final float[] downY = {0f};
        final float[] startBright = {0.5f};
        final int[] startVol = {0};
        final int[] dragMode = {0};

        AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
        int maxVol = am != null ? Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)) : 15;

        GestureDetector gd = new GestureDetector(activity, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                if (videoLocked) {
                    vBtnUnlock.setVisibility(View.VISIBLE);
                    showVideoFeedback("Tap 'Unlock Screen'");
                } else {
                    setVideoHudVisible(!videoHudVisible);
                }
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (videoLocked) return true;
                boolean rightSide = e.getX() > layer.getWidth() * 0.5f;
                seekVideoBy(rightSide ? 10000 : -10000);
                return true;
            }
        });

        layer.setOnTouchListener((v, event) -> {
            gd.onTouchEvent(event);
            if (videoLocked) return true;
            int act = event.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                downX[0] = event.getX();
                downY[0] = event.getY();
                dragMode[0] = 0;
                WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
                startBright[0] = lp.screenBrightness < 0 ? 0.5f : lp.screenBrightness;
                startVol[0] = am != null ? am.getStreamVolume(AudioManager.STREAM_MUSIC) : 5;
            } else if (act == MotionEvent.ACTION_MOVE) {
                float dy = downY[0] - event.getY();
                float dx = Math.abs(event.getX() - downX[0]);
                if (dragMode[0] == 0 && Math.abs(dy) > dp(22) && Math.abs(dy) > dx * 1.4f) {
                    dragMode[0] = (downX[0] < v.getWidth() * 0.5f) ? 1 : 2;
                }
                if (dragMode[0] == 1) {
                    float delta = dy / (float) Math.max(1, v.getHeight() * 0.65f);
                    float nb = Math.max(0.05f, Math.min(1f, startBright[0] + delta));
                    WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
                    lp.screenBrightness = nb;
                    activity.getWindow().setAttributes(lp);
                    showVideoFeedback("Brightness " + Math.round(nb * 100) + "%");
                } else if (dragMode[0] == 2 && am != null) {
                    float delta = dy / (float) Math.max(1, v.getHeight() * 0.65f);
                    int nv = Math.max(0, Math.min(maxVol, Math.round(startVol[0] + delta * maxVol)));
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, nv, 0);
                    showVideoFeedback("Volume " + Math.round((nv * 100f) / maxVol) + "%");
                }
            }
            return true;
        });
    }

    private void seekVideoBy(int deltaMs) {
        if (videoView == null) return;
        int cur = videoView.getCurrentPosition();
        int dur = Math.max(1, videoView.getDuration());
        int target = Math.max(0, Math.min(dur, cur + deltaMs));
        videoView.seekTo(target);
        showVideoFeedback((deltaMs > 0 ? "+10s  (" : "-10s  (") + formatMs(target) + ")");
        scheduleVideoHudAutoHide();
    }

    private void applyVideoSpeed() {
        if (videoMediaPlayer != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                PlaybackParams pp = videoMediaPlayer.getPlaybackParams();
                pp.setSpeed(videoSpeed);
                videoMediaPlayer.setPlaybackParams(pp);
            } catch (Exception ignored) {}
        }
    }

    private void showVideoFeedback(String text) {
        if (vTvHudFeedback == null) return;
        vTvHudFeedback.setText(text);
        vTvHudFeedback.setVisibility(View.VISIBLE);
        vTvHudFeedback.animate().cancel();
        vTvHudFeedback.setAlpha(1f);
        vTvHudFeedback.animate().alpha(0f).setStartDelay(650).setDuration(220)
                .withEndAction(() -> { if (vTvHudFeedback != null) vTvHudFeedback.setVisibility(View.GONE); })
                .start();
    }

    private void setVideoHudVisible(boolean visible) {
        videoHudVisible = visible;
        uiHandler.removeCallbacks(videoHudAutoHide);
        if (vTopHud != null) {
            vTopHud.animate().translationY(visible ? 0f : -dp(84)).alpha(visible ? 1f : 0f)
                    .setDuration(150).setInterpolator(SMOOTH_EASE).withLayer().start();
        }
        if (vBotHud != null) {
            vBotHud.animate().translationY(visible ? 0f : dp(120)).alpha(visible ? 1f : 0f)
                    .setDuration(150).setInterpolator(SMOOTH_EASE).withLayer().start();
        }
        if (visible && !videoLocked) scheduleVideoHudAutoHide();
    }

    private void scheduleVideoHudAutoHide() {
        uiHandler.removeCallbacks(videoHudAutoHide);
        uiHandler.postDelayed(videoHudAutoHide, 3400);
    }

    public void closeVideo() {
        if (!isVideoOpen) return;
        isVideoOpen = false;
        videoOverlayHost.animate()
                .alpha(0f).setDuration(140).setInterpolator(SMOOTH_EASE).withLayer()
                .withEndAction(this::closeVideoImmediate)
                .start();
    }

    public void closeVideoImmediate() {
        isVideoOpen = false;
        uiHandler.removeCallbacks(videoTick);
        uiHandler.removeCallbacks(videoHudAutoHide);
        if (videoView != null) {
            try { videoView.stopPlayback(); } catch (Exception ignored) {}
            videoView = null;
        }
        videoMediaPlayer = null;
        videoOverlayHost.setVisibility(View.GONE);
        videoOverlayHost.removeAllViews();
        activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
        lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        activity.getWindow().setAttributes(lp);
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }

    public void releaseAll() {
        stopMusicCompletely();
        closeVideoImmediate();
    }
}
