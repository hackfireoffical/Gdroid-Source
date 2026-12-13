package com.gmodvr.flat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;
import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/* JADX INFO: loaded from: classes.dex */
public final class IntroActivity extends Activity {
    static final String EXTRA_NEXT = "com.gmodvr.flat.intro.NEXT";
    static final String EXTRA_VIDEO = "com.gmodvr.flat.intro.VIDEO";
    private static final long HINT_MS = 3500;
    private static final long START_TIMEOUT_MS = 8000;
    private static final String TAG = "GDroid";
    private AudioManager audio;
    private boolean done;
    private AudioFocusRequest focus;
    private boolean left;
    private MediaPlayer player;
    private VideoView video;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable startTimeout = new Runnable() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda11
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.lambda$new$0();
        }
    };
    private float volume = 1.0f;

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0() {
        Log.w(TAG, "Intro video did not start in time; skipping it");
        proceed();
    }

    public static File folder(Context context) {
        return new File(context.getFilesDir(), "intro");
    }

    private static SharedPreferences settings(Context context) {
        return context.getSharedPreferences("settings", 0);
    }

    public static File current(Context context, GameContentProfile gameContentProfile) {
        if (!settings(context).getBoolean("intro_video_enabled", false)) {
            return null;
        }
        File fileChosen = IntroVideo.chosen(folder(context));
        return IntroVideo.resolve(true, fileChosen, fileChosen == null ? dropIn(context, gameContentProfile) : null);
    }

    private static File dropIn(Context context, GameContentProfile gameContentProfile) {
        try {
            return IntroVideo.dropIn(new File(Storage.content(context, gameContentProfile), gameContentProfile.gameDir));
        } catch (IOException | RuntimeException unused) {
            return null;
        }
    }

    public static void startGame(Activity activity, Intent intent, File file) {
        if (file == null) {
            activity.startActivity(intent);
        } else {
            activity.startActivity(new Intent(activity, (Class<?>) IntroActivity.class).putExtra(EXTRA_VIDEO, file.getPath()).putExtra(EXTRA_NEXT, intent));
        }
    }

    public static void addSettings(final Activity activity, Skin skin, LinearLayout linearLayout, GameContentProfile gameContentProfile, final int i, final Runnable runnable) {
        String str;
        final SharedPreferences sharedPreferences = settings(activity);
        final TextView textViewTag = skin.tag(sharedPreferences.getBoolean("intro_video_enabled", false) ? "On" : "Off", -7497309);
        linearLayout.addView(skin.row("Play intro video on launch", "Plays a video full screen before the game starts. Tap it to skip.", textViewTag, new Runnable() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                IntroActivity.lambda$addSettings$1(sharedPreferences, textViewTag);
            }
        }));
        File fileChosen = IntroVideo.chosen(folder(activity));
        if (fileChosen != null) {
            str = sharedPreferences.getString("intro_video_name", fileChosen.getName()) + " · " + GmodAddons.sizeText(fileChosen.length());
        } else {
            str = "None chosen (MP4, WebM or 3GP). A pack can instead put intro.mp4 in the game's " + gameContentProfile.gameDir + "/ folder (srceng/" + gameContentProfile.gameDir + "/).";
        }
        linearLayout.addView(skin.row("Choose intro video…", str, null, new Runnable() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                IntroActivity.lambda$addSettings$3(activity, i, runnable);
            }
        }));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$addSettings$1(SharedPreferences sharedPreferences, TextView textView) {
        boolean z = sharedPreferences.getBoolean("intro_video_enabled", false);
        sharedPreferences.edit().putBoolean("intro_video_enabled", !z).apply();
        textView.setText(!z ? "On" : "Off");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$addSettings$3(final Activity activity, final int i, final Runnable runnable) {
        final File fileChosen = IntroVideo.chosen(folder(activity));
        if (fileChosen == null) {
            pick(activity, i);
        } else {
            new AlertDialog.Builder(activity).setTitle("Intro video").setItems(new String[]{"Choose another video…", "Preview", "Remove"}, new DialogInterface.OnClickListener() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda14
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    IntroActivity.lambda$addSettings$2(activity, i, fileChosen, runnable, dialogInterface, i2);
                }
            }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$addSettings$2(Activity activity, int i, File file, Runnable runnable, DialogInterface dialogInterface, int i2) {
        if (i2 == 0) {
            pick(activity, i);
        } else if (i2 == 1) {
            activity.startActivity(new Intent(activity, (Class<?>) IntroActivity.class).putExtra(EXTRA_VIDEO, file.getPath()));
        } else {
            removeChosen(activity);
            runnable.run();
        }
    }

    private static void pick(Activity activity, int i) {
        try {
            activity.startActivityForResult(new Intent("android.intent.action.OPEN_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType("video/*").putExtra("android.intent.extra.MIME_TYPES", new String[]{"video/mp4", "video/webm", "video/3gpp", "video/3gpp2"}), i);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(activity, "No file picker is available on this device.", 1).show();
        }
    }

    public static void removeChosen(Context context) {
        File fileFolder = folder(context);
        for (String str : IntroVideo.EXTENSIONS) {
            new File(fileFolder, "intro." + str).delete();
        }
        settings(context).edit().remove("intro_video_name").apply();
    }

    public static String importVideo(Context context, Uri uri) throws IOException {
        ContentResolver contentResolver = context.getContentResolver();
        String string = null;
        long j = -1;
        try {
            Cursor cursorQuery = contentResolver.query(uri, new String[]{"_display_name", "_size"}, null, null, null);
            if (cursorQuery != null) {
                try {
                    if (cursorQuery.moveToFirst()) {
                        int columnIndex = cursorQuery.getColumnIndex("_display_name");
                        int columnIndex2 = cursorQuery.getColumnIndex("_size");
                        if (columnIndex >= 0 && !cursorQuery.isNull(columnIndex)) {
                            string = cursorQuery.getString(columnIndex);
                        }
                        if (columnIndex2 >= 0 && !cursorQuery.isNull(columnIndex2)) {
                            j = cursorQuery.getLong(columnIndex2);
                        }
                    }
                } catch (Throwable th) {
                    try {
                        cursorQuery.close();
                        throw th;
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                        throw th;
                    }
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        } catch (RuntimeException unused) {
        }
        String strExtension = IntroVideo.extension(contentResolver.getType(uri), string);
        if (strExtension == null) {
            throw new IOException("Choose an MP4, WebM or 3GP video.");
        }
        if (j > 536870912) {
            throw new IOException("This video is larger than 512 MB. Choose a shorter one.");
        }
        File fileFolder = folder(context);
        Storage.mkdir(fileFolder);
        File file = new File(fileFolder, ".incoming." + strExtension);
        try {
            InputStream inputStreamOpenInputStream = contentResolver.openInputStream(uri);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                try {
                    if (inputStreamOpenInputStream == null) {
                        throw new IOException("Cannot open the chosen video.");
                    }
                    byte[] bArr = new byte[Enums.EProtoAppType.k_EAppTypeBeta_VALUE];
                    long j2 = 0;
                    while (true) {
                        int i = inputStreamOpenInputStream.read(bArr);
                        if (i <= 0) {
                            if (j2 == 0) {
                                throw new IOException("The chosen video is empty.");
                            }
                            fileOutputStream.close();
                            inputStreamOpenInputStream.close();
                            if (!playable(file)) {
                                file.delete();
                                throw new IOException("Android cannot play this video. Choose an MP4 (H.264), WebM or 3GP file.");
                            }
                            removeChosen(context);
                            File file2 = new File(fileFolder, "intro." + strExtension);
                            Files.move(file.toPath(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            String name = (string == null || string.trim().isEmpty()) ? file2.getName() : string.trim();
                            settings(context).edit().putString("intro_video_name", name).putBoolean("intro_video_enabled", true).apply();
                            return name;
                        }
                        j2 += (long) i;
                        if (j2 > 536870912) {
                            throw new IOException("This video is larger than 512 MB. Choose a shorter one.");
                        }
                        fileOutputStream.write(bArr, 0, i);
                    }
                } catch (Throwable th3) {
                    try {
                        fileOutputStream.close();
                        throw th3;
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                        throw th3;
                    }
                }
            } catch (Throwable th5) {
                if (inputStreamOpenInputStream == null) {
                    throw th5;
                }
                try {
                    inputStreamOpenInputStream.close();
                    throw th5;
                } catch (Throwable th6) {
                    th5.addSuppressed(th6);
                    throw th5;
                }
            }
        } catch (IOException | RuntimeException e) {
            file.delete();
            if (e instanceof IOException) {
                throw ((IOException) e);
            }
            throw new IOException("Cannot copy the chosen video.", e);
        }
    }

    public static String soundProblem(Context context) {
        File fileChosen = IntroVideo.chosen(folder(context));
        if (fileChosen == null) {
            return null;
        }
        MediaExtractor mediaExtractor = new MediaExtractor();
        try {
            try {
                mediaExtractor.setDataSource(fileChosen.getPath());
                MediaCodecList mediaCodecList = new MediaCodecList(0);
                String str = null;
                for (int i = 0; i < mediaExtractor.getTrackCount(); i++) {
                    MediaFormat trackFormat = mediaExtractor.getTrackFormat(i);
                    String string = trackFormat.getString("mime");
                    if (string != null && string.startsWith("audio/")) {
                        if (mediaCodecList.findDecoderForFormat(MediaFormat.createAudioFormat(string, trackFormat.containsKey("sample-rate") ? trackFormat.getInteger("sample-rate") : 44100, trackFormat.containsKey("channel-count") ? trackFormat.getInteger("channel-count") : 2)) != null) {
                            return null;
                        }
                        str = string;
                    }
                }
                StringBuilder sb = new StringBuilder();
                sb.append("Intro video sound: ");
                sb.append(str == null ? "no audio track" : "no decoder for " + str);
                Log.w(TAG, sb.toString());
                return str == null ? "This video has no sound track, so the intro will be silent." : "This phone cannot play this video's sound (" + str.substring(6) + "), so the intro will be silent. Re-encode it with AAC audio.";
            } catch (IOException | RuntimeException unused) {
                mediaExtractor.release();
                return null;
            }
        } finally {
            mediaExtractor.release();
        }
    }

    private static boolean playable(File file) {
        MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
        boolean z = false;
        try {
            try {
                mediaMetadataRetriever.setDataSource(file.getPath());
                String strExtractMetadata = mediaMetadataRetriever.extractMetadata(17);
                if (!"yes".equals(strExtractMetadata)) {
                    String strExtractMetadata2 = mediaMetadataRetriever.extractMetadata(9);
                    if (strExtractMetadata == null && strExtractMetadata2 != null && Long.parseLong(strExtractMetadata2.trim()) > 0) {
                        z = true;
                    }
                    try {
                        mediaMetadataRetriever.release();
                    } catch (IOException | RuntimeException unused) {
                    }
                    return z;
                }
                try {
                    mediaMetadataRetriever.release();
                } catch (IOException | RuntimeException unused2) {
                }
                return true;
            } catch (IOException | RuntimeException unused3) {
            }
        } catch (RuntimeException unused4) {
            mediaMetadataRetriever.release();
            return false;
        } catch (Throwable th) {
            try {
                mediaMetadataRetriever.release();
            } catch (IOException | RuntimeException unused5) {
            }
            throw th;
        }
        return false;
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        String stringExtra = getIntent().getStringExtra(EXTRA_VIDEO);
        File file = stringExtra == null ? null : new File(stringExtra);
        if (!IntroVideo.usable(file)) {
            proceed();
            return;
        }
        getWindow().addFlags(128);
        setVolumeControlStream(3);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(-16777216);
        this.video = new VideoView(this);
        AudioAttributes audioAttributesBuild = new AudioAttributes.Builder().setUsage(1).setContentType(3).build();
        this.video.setAudioAttributes(audioAttributesBuild);
        this.video.setAudioFocusRequest(0);
        this.video.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda6
            @Override // android.media.MediaPlayer.OnPreparedListener
            public final void onPrepared(MediaPlayer mediaPlayer) {
                this.f$0.lambda$onCreate$4(mediaPlayer);
            }
        });
        this.video.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda7
            @Override // android.media.MediaPlayer.OnCompletionListener
            public final void onCompletion(MediaPlayer mediaPlayer) {
                this.f$0.lambda$onCreate$5(mediaPlayer);
            }
        });
        this.video.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda8
            @Override // android.media.MediaPlayer.OnErrorListener
            public final boolean onError(MediaPlayer mediaPlayer, int i, int i2) {
                return this.f$0.lambda$onCreate$6(mediaPlayer, i, i2);
            }
        });
        frameLayout.addView(this.video, new FrameLayout.LayoutParams(-1, -1, 17));
        final TextView textView = new TextView(this);
        textView.setText(getIntent().hasExtra(EXTRA_NEXT) ? "Tap to skip" : "Tap to close");
        textView.setTextColor(-855638017);
        textView.setTextSize(13.0f);
        textView.setTypeface(Skin.MONO);
        textView.setShadowLayer(4.0f, 0.0f, 1.0f, -16777216);
        int iRound = Math.round(getResources().getDisplayMetrics().density * 16.0f);
        textView.setPadding(iRound, iRound, iRound, iRound);
        frameLayout.addView(textView, new FrameLayout.LayoutParams(-2, -2, 8388693));
        this.ui.postDelayed(new Runnable() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                IntroActivity.lambda$onCreate$7(textView);
            }
        }, HINT_MS);
        setContentView(frameLayout);
        hideSystemBars();
        this.audio = (AudioManager) getSystemService(AudioManager.class);
        AudioFocusRequest audioFocusRequestBuild = new AudioFocusRequest.Builder(2).setAudioAttributes(audioAttributesBuild).setOnAudioFocusChangeListener(new AudioManager.OnAudioFocusChangeListener() { // from class: com.gmodvr.flat.IntroActivity$$ExternalSyntheticLambda10
            @Override // android.media.AudioManager.OnAudioFocusChangeListener
            public final void onAudioFocusChange(int i) {
                this.f$0.focusChanged(i);
            }
        }, this.ui).build();
        this.focus = audioFocusRequestBuild;
        AudioManager audioManager = this.audio;
        boolean z = audioManager != null && audioManager.requestAudioFocus(audioFocusRequestBuild) == 1;
        this.volume = z ? 1.0f : 0.0f;
        if (!z) {
            Log.w(TAG, "Intro video: audio focus refused (a call?); playing muted until it is granted");
        }
        this.ui.postDelayed(this.startTimeout, START_TIMEOUT_MS);
        this.video.setVideoURI(Uri.fromFile(file));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$4(MediaPlayer mediaPlayer) {
        this.ui.removeCallbacks(this.startTimeout);
        this.player = mediaPlayer;
        mediaPlayer.setLooping(false);
        logTracks(mediaPlayer);
        applyVolume();
        this.video.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreate$5(MediaPlayer mediaPlayer) {
        proceed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$onCreate$6(MediaPlayer mediaPlayer, int i, int i2) {
        Log.w(TAG, "Intro video cannot be played (" + i + ", " + i2 + "); skipping it");
        proceed();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$onCreate$7(TextView textView) {
        textView.animate().alpha(0.0f).setDuration(400L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void focusChanged(int i) {
        if (i == 1) {
            this.volume = 1.0f;
        } else if (i == -3) {
            this.volume = 0.2f;
        } else {
            this.volume = 0.0f;
        }
        applyVolume();
    }

    private void applyVolume() {
        MediaPlayer mediaPlayer = this.player;
        if (mediaPlayer == null) {
            return;
        }
        try {
            float f = this.volume;
            mediaPlayer.setVolume(f, f);
        } catch (IllegalStateException unused) {
        }
    }

    private void logTracks(MediaPlayer mediaPlayer) {
        String str;
        String string;
        StringBuilder sb = new StringBuilder();
        try {
            for (MediaPlayer.TrackInfo trackInfo : mediaPlayer.getTrackInfo()) {
                int trackType = trackInfo.getTrackType();
                if (trackType == 2) {
                    str = " audio";
                } else {
                    str = trackType == 1 ? " video" : " other";
                }
                sb.append(str);
                if (Build.VERSION.SDK_INT >= 29 && trackInfo.getFormat() != null && (string = trackInfo.getFormat().getString("mime")) != null) {
                    sb.append('(');
                    sb.append(string);
                    sb.append(')');
                }
            }
        } catch (RuntimeException unused) {
            sb.append(" ?");
        }
        Log.i(TAG, "Intro video tracks:" + ((Object) sb) + "; media volume " + (this.audio == null ? "?" : this.audio.getStreamVolume(3) + "/" + this.audio.getStreamMaxVolume(3)) + "; focus volume " + this.volume);
    }

    private void hideSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController insetsController = getWindow().getInsetsController();
            if (insetsController != null) {
                insetsController.hide(WindowInsets.Type.systemBars());
                insetsController.setSystemBarsBehavior(2);
                return;
            }
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(5894);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getActionMasked() == 1) {
            proceed();
        }
        return true;
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        int keyCode = keyEvent.getKeyCode();
        if (keyCode == 24 || keyCode == 25 || keyCode == 164) {
            return super.dispatchKeyEvent(keyEvent);
        }
        if (keyEvent.getAction() == 1) {
            proceed();
        }
        return true;
    }

    @Override // android.app.Activity
    public void onStop() {
        super.onStop();
        if (this.done) {
            return;
        }
        this.left = true;
        VideoView videoView = this.video;
        if (videoView != null) {
            videoView.pause();
        }
        abandonFocus();
    }

    @Override // android.app.Activity
    public void onRestart() {
        super.onRestart();
        if (this.left) {
            proceed();
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        this.ui.removeCallbacksAndMessages(null);
        abandonFocus();
        VideoView videoView = this.video;
        if (videoView != null) {
            videoView.stopPlayback();
        }
        super.onDestroy();
    }

    private void abandonFocus() {
        AudioFocusRequest audioFocusRequest;
        AudioManager audioManager = this.audio;
        if (audioManager != null && (audioFocusRequest = this.focus) != null) {
            audioManager.abandonAudioFocusRequest(audioFocusRequest);
        }
        this.focus = null;
    }

    private void proceed() {
        if (this.done) {
            return;
        }
        this.done = true;
        this.ui.removeCallbacksAndMessages(null);
        VideoView videoView = this.video;
        if (videoView != null) {
            videoView.stopPlayback();
        }
        this.player = null;
        abandonFocus();
        Intent intent = Build.VERSION.SDK_INT >= 33 ? (Intent) getIntent().getParcelableExtra(EXTRA_NEXT, Intent.class) : (Intent) getIntent().getParcelableExtra(EXTRA_NEXT);
        if (intent != null) {
            try {
                startActivity(intent);
            } catch (RuntimeException e) {
                Log.e(TAG, "Could not start the game after the intro", e);
            }
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
