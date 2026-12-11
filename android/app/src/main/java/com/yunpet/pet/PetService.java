/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.animation.Animator
 *  android.animation.Animator$AnimatorListener
 *  android.animation.AnimatorListenerAdapter
 *  android.animation.ObjectAnimator
 *  android.animation.TimeInterpolator
 *  android.animation.ValueAnimator
 *  android.app.AlertDialog
 *  android.app.AlertDialog$Builder
 *  android.app.AppOpsManager
 *  android.app.Notification
 *  android.app.Notification$Builder
 *  android.app.NotificationChannel
 *  android.app.NotificationManager
 *  android.app.PendingIntent
 *  android.app.Service
 *  android.app.usage.UsageEvents
 *  android.app.usage.UsageEvents$Event
 *  android.app.usage.UsageStatsManager
 *  android.content.BroadcastReceiver
 *  android.content.Context
 *  android.content.Intent
 *  android.content.IntentFilter
 *  android.content.SharedPreferences
 *  android.content.pm.ApplicationInfo
 *  android.content.res.ColorStateList
 *  android.graphics.Bitmap
 *  android.graphics.Bitmap$CompressFormat
 *  android.graphics.BitmapFactory
 *  android.graphics.drawable.Drawable
 *  android.graphics.drawable.GradientDrawable
 *  android.media.ToneGenerator
 *  android.net.Uri
 *  android.os.BatteryManager
 *  android.os.Build$VERSION
 *  android.os.Bundle
 *  android.os.Handler
 *  android.os.IBinder
 *  android.os.Looper
 *  android.os.PowerManager
 *  android.os.Process
 *  android.os.SystemClock
 *  android.os.VibrationEffect
 *  android.os.Vibrator
 *  android.provider.Settings
 *  android.speech.RecognitionListener
 *  android.speech.SpeechRecognizer
 *  android.speech.tts.TextToSpeech
 *  android.util.Base64
 *  android.util.Log
 *  android.view.View
 *  android.view.ViewGroup$LayoutParams
 *  android.view.WindowManager
 *  android.view.WindowManager$LayoutParams
 *  android.view.animation.DecelerateInterpolator
 *  android.view.inputmethod.InputMethodManager
 *  android.widget.Button
 *  android.widget.CheckBox
 *  android.widget.EditText
 *  android.widget.FrameLayout
 *  android.widget.FrameLayout$LayoutParams
 *  android.widget.ImageView
 *  android.widget.ImageView$ScaleType
 *  android.widget.LinearLayout
 *  android.widget.LinearLayout$LayoutParams
 *  android.widget.ProgressBar
 *  android.widget.ScrollView
 *  android.widget.SeekBar
 *  android.widget.SeekBar$OnSeekBarChangeListener
 *  android.widget.TextView
 *  android.widget.Toast
 *  org.json.JSONArray
 *  org.json.JSONObject
 */
package com.yunpet.pet;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.app.AppOpsManager;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.util.Base64;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import com.yunpet.pet.FireworksView;
import com.yunpet.pet.ImagePickActivity;
import com.yunpet.pet.PetBubbleView;
import com.yunpet.pet.PetView;
import com.yunpet.pet.PhotoToolActivity;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;

public class PetService
extends Service {
    public static final String ACTION_SHOW = "com.yunpet.pet.SHOW";
    public static final String ACTION_HIDE = "com.yunpet.pet.HIDE";
    public static final String ACTION_TOGGLE = "com.yunpet.pet.TOGGLE";
    public static final String ACTION_DETAIL = "com.yunpet.pet.DETAIL";
    public static final String ACTION_CHECK_UPDATE = "com.yunpet.pet.CHECK_UPDATE";
    public static final String ACTION_TEST_EVENT = "com.yunpet.pet.TEST_EVENT";
    public static final String ACTION_TREE_OPEN = "com.yunpet.pet.TREE_OPEN";
    public static final String ACTION_TREE_CLOSE = "com.yunpet.pet.TREE_CLOSE";
    public static final String ACTION_BIRTHDAY_REPLAY = "com.yunpet.pet.BIRTHDAY_REPLAY";
    public static final String ACTION_SPEAK_TEXT = "com.yunpet.pet.SPEAK_TEXT";
    public static final String ACTION_STOP_SPEAK = "com.yunpet.pet.STOP_SPEAK";
    public static final String ACTION_SPEECH_TO_BUBBLE = "com.yunpet.pet.SPEECH_TO_BUBBLE";
    public static final String ACTION_APP_OPEN = "com.yunpet.pet.APP_OPEN";
    public static final String ACTION_APP_CLOSE = "com.yunpet.pet.APP_CLOSE";
    public static final String ACTION_CHAT = "com.yunpet.pet.CHAT";
    public static final String ACTION_FEED = "com.yunpet.pet.FEED";
    public static final String ACTION_SHOP = "com.yunpet.pet.SHOP";
    public static final String ACTION_BAG = "com.yunpet.pet.BAG";
    public static final String ACTION_COLLECTION = "com.yunpet.pet.COLLECTION";
    public static final String ACTION_ACTIONS = "com.yunpet.pet.ACTIONS";
    public static final String ACTION_CAMERA = "com.yunpet.pet.CAMERA";
    public static final String ACTION_PLAY_ACTION = "com.yunpet.pet.PLAY_ACTION";
    private WindowManager windowManager;
    private PetView petView;
    private WindowManager.LayoutParams petParams;
    private final List<View> menuViews = new ArrayList<View>();
    private final List<Prop> props = new ArrayList<Prop>();
    private final Map<String, Prop> propMap = new HashMap<String, Prop>();
    private final Queue<PointLog> pointQueue = new ConcurrentLinkedQueue<PointLog>();
    private final Set<Integer> queuedPointIds = ConcurrentHashMap.newKeySet();
    private final Queue<Message> messageQueue = new ConcurrentLinkedQueue<Message>();
    private final Set<Integer> queuedMessageIds = ConcurrentHashMap.newKeySet();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private ScheduledExecutorService poller;
    private SharedPreferences prefs;
    private float density;
    private int growthValue = 0;
    private int growthProgress = 0;
    private int stage = 0;
    private String stageName = "\u86cb";
    private String equippedSkin = "";
    private int lastStage = -1;
    private boolean menuOpen = false;
    private boolean panelOpen = false;
    private boolean hatching = false;
    private boolean dragging = false;
    private boolean roam = false;
    private boolean destroyed = false;
    private int homeX = 0;
    private int homeY = 0;
    private int savedX = -1;
    private int savedY = -1;
    private View panelView;
    private ValueAnimator anim;
    private TextView walkBubble;
    private boolean pendingRoamApply = false;
    private boolean playing = false;
    private int eatToken = 0;
    private int warmToken = 0;
    private boolean warmBusy = false;
    private android.animation.ValueAnimator warmAnimator;
    private final ArrayDeque<String> warmQueue = new ArrayDeque();
    private View playScene;
    private final List<ObjectAnimator> playAnimators = new ArrayList<ObjectAnimator>();
    private Prop wandProp;
    private boolean wandFollowing = false;
    private int wandReturnX;
    private int wandReturnY;
    private float wandTargetX;
    private float wandTargetY;
    private PetBubbleView pointBubble;
    private boolean showingPoint = false;
    private PointLog currentPoint;
    private volatile int lastPointId = -1;
    private volatile int lastMessageId = -1;
    private volatile int lastProactiveId = 0;
    private volatile int lastReminderId = 0;
    private JSONObject shopData;
    private LinearLayout shopList;
    private TextView shopBalance;
    private LinearLayout foodList;
    private JSONObject foodShop;
    private View buySheetView;
    private PetBubbleView speechBubble;
    private final Runnable speechDismissTask = this::dismissSpeechBubble;
    private PetBubbleView messageBubble;
    private boolean showingMessage = false;
    private Message currentMessage;
    private final Runnable messageDismissTask = this::dismissMessageBubble;
    private long screenOnSince = 0L;
    private long serviceStartedAt = 0L;
    private long lastUnlockGreetAt = 0L;
    private long appSince = 0L;
    private String currentAppPackage = "";
    private String currentAppLabel = "";
    private boolean waterEnabled = false;
    private boolean standEnabled = false;
    private int waterInterval = 60;
    private int waterStart = 9;
    private int waterEnd = 22;
    private int waterMax = 8;
    private int standInterval = 60;
    private int standStart = 9;
    private int standEnd = 22;
    private int standMax = 6;
    private long lastWaterAt = 0L;
    private long lastStandAt = 0L;
    private boolean gameMode = false;
    private int gamePrevX = 0;
    private int gamePrevY = 0;
    private long lastUsageEventTime = 0L;
    private int restLevel = 0;
    private long lastRestAt = 0L;
    private int restCountToday = 0;
    private int restDay = -1;
    private long lastSpokeAt = 0L;
    private int idleCountHour = 0;
    private int idleHour = -1;
    private final Random speechRandom = new Random();
    private String weatherCity = "";
    private String weatherCondition = "";
    private int weatherTemp = Integer.MIN_VALUE;
    private long weatherFetchedAt = 0L;
    private boolean weatherLoading = false;
    private boolean weatherCardOpen = false;
    private boolean weatherSpokenForCard = false;
    private TextView weatherDetailView;
    private TextView weatherLineView;
    private String personality = "warm";
    private int displayForm = -1;
    private volatile String themeTitle = "";
    private volatile String themeMessage = "";
    private volatile String todayDateTitle = "";
    private long dateFetchedAt = 0L;
    private boolean outfitEnabled = true;
    private TextToSpeech tts;
    private android.media.MediaPlayer ttsPlayer;
    private int speechToken = 0;
    private String speakingText = "";
    private boolean speakingWantsBubble = false;
    private Runnable speechReadyCallback;
    private final List<String> storyChunks = new ArrayList<>();
    private int storyIndex = 0;
    private boolean storyActive = false;
    private final StringBuilder storyShown = new StringBuilder();
    private boolean voiceEnabled = true;
    private float ttsRate = 0.9f;
    private float ttsPitch = 1.3f;
    private long voiceFetchedAt = 0L;
    private SpeechRecognizer voiceRecognizer;
    private boolean voiceListening = false;
    private long profileFetchedAt = 0L;
    private FrameLayout chatRoot;
    private LinearLayout chatCard;
    private float chatDragX = 0f;
    private float chatDragY = 0f;
    private ScrollView chatScroll;
    private LinearLayout chatMessages;
    private LinearLayout chatQuickRow;
    private EditText chatInput;
    private TextView chatPetTab;
    private TextView chatKeeperTab;
    private TextView chatExpand;
    private WindowManager.LayoutParams chatParams;
    private String chatThread = "pet";
    private boolean chatExpanded = false;
    private boolean chatSending = false;
    private boolean chatSession = false;
    private boolean chatUnread = false;
    private boolean chatKeeperUnread = false;
    private boolean comfortAfterChat = false;
    private String emotionAfterChat = "";
    private TextView typingBubble;
    private StringBuilder streamingText = new StringBuilder();
    private View collectionOverlay;
    private LinearLayout collectionList;
    private String collectionType = "wardrobe";
    private boolean collectionFull = false;
    private JSONArray collectionStatuses;
    private final Map<String, Bitmap> collectionImages = new HashMap<String, Bitmap>();
    private JSONArray petChat = new JSONArray();
    private JSONArray keeperChat = new JSONArray();
    private String keeperLabel = "\u5b83";
    private String petChatName = "\u56e2\u5b50";
    private PetBubbleView inviteBubble;
    private boolean inviting = false;
    private final Runnable inviteDismissTask = this::dismissInviteBubble;
    private int moodValue = 70;
    private int satietyValue = 80;
    private int userSatietyValue = 70;
    private long lastBehaviorAt = 0L;
    private int behaviorHour = -1;
    private int behaviorCount = 0;
    private boolean behaviorDeciding = false;
    private final Random behaviorRandom = new Random();
    private boolean sleeping = false;
    private FrameLayout eventOverlay;
    private View birthdayWishOverlay;
    private View readingOverlay;
    private boolean forceQuietSpeech = false;
    private boolean birthdayReplay = false;
    private String birthdayWishInitial = "";
    private String birthdayWishDraft = "";
    private FireworksView fireworksView;
    private MediaPlayer birthdayMusic;
    private int smallPlayToken = 0;
    private boolean smallPlaying = false;
    private Prop smallPlayProp = null;
    private long lastSmallTapAt = 0L;
    private long eventFetchedAt = 0L;
    private final Runnable eventDismissTask = this::dismissEventOverlay;
    private File contentDir;
    private long contentSyncedAt = 0L;
    private boolean hidden = false;
    private boolean treeWasHidden = false;
    private boolean appWasHidden = false;
    private boolean appHiddenByOpen = false;
    private boolean userHidden = false;
    private boolean appMode = false;
    private boolean treeMode = false;
    private int proactiveCount = 0;
    private long lastHungryPromptAt = 0L;
    private long lastNightWishAt = 0L;
    private boolean nightWishSending = false;
    private boolean unreadShelf = false;
    private int chatUnreadCount = 0;
    private final java.util.Set<Integer> seenMessageIds = new java.util.HashSet<>();
    private String proactiveDay = "";
    private final Runnable proactiveTask = new Runnable() {
        @Override
        public void run() {
            try {
                maybeProactiveAppear();
            } catch (Exception ignored) {
            }
            main.postDelayed(this, 6 * 60 * 1000L + behaviorRandom.nextInt(4 * 60 * 1000));
        }
    };
    private final Runnable visibilityWatchdog = new Runnable() {
        @Override
        public void run() {
            if (!userHidden && !appMode && !treeMode && Settings.canDrawOverlays((Context)PetService.this)
                    && (hidden || petView == null || petView.getParent() == null)) {
                showPet();
            }
            main.postDelayed(this, 5000L);
        }
    };
    private BroadcastReceiver screenReceiver;
    private BroadcastReceiver imagePickReceiver;
    private View collectionEditor;
    private ImageView editorImage;
    private JSONObject editingCollectionItem;
    private Uri pickedImageUri;
    private boolean chatImagePick = false;
    private boolean chatStreamRenderPosted = false;
    private final java.util.Map<String, Bitmap> chatImageCache = new java.util.HashMap<>();
    private ToneGenerator tone;
    private final Runnable pointDismissTask = this::dismissPointBubble;
    private final Runnable closeMenuTask = this::closeMenu;
    private final Runnable wanderTask = new Runnable(){

        @Override
        public void run() {
            if (PetService.this.destroyed) {
                return;
            }
            if (PetService.this.dragging || PetService.this.panelOpen || PetService.this.menuOpen || PetService.this.hatching || PetService.this.playing || PetService.this.wandFollowing || PetService.this.petView.isPeeking()) {
                PetService.this.scheduleWander();
                return;
            }
            PowerManager power = (PowerManager)PetService.this.getSystemService("power");
            if (power != null && !power.isInteractive()) {
                PetService.this.scheduleWander();
                return;
            }
            int[] target = PetService.this.pickTarget();
            PetService.this.moveTo(target[0], target[1]);
        }
    };
    private final Runnable wandFollowTask = new Runnable(){

        @Override
        public void run() {
            if (!PetService.this.wandFollowing || PetService.this.wandProp == null || PetService.this.destroyed) {
                return;
            }
            int petWidth = PetService.this.petView.getWidth() > 0 ? PetService.this.petView.getWidth() : PetService.this.dp(156);
            int petHeight = PetService.this.petView.getHeight() > 0 ? PetService.this.petView.getHeight() : PetService.this.dp(190);
            int screenWidth = PetService.this.getResources().getDisplayMetrics().widthPixels;
            int screenHeight = PetService.this.getResources().getDisplayMetrics().heightPixels;
            int targetX = (int)(PetService.this.wandTargetX - (float)petWidth / 2.0f);
            int targetY = (int)(PetService.this.wandTargetY - (float)petHeight / 2.0f);
            targetX = Math.max(0, Math.min(targetX, screenWidth - petWidth));
            targetY = Math.max(PetService.this.dp(40), Math.min(targetY, screenHeight - petHeight - PetService.this.dp(70)));
            int dx = targetX - PetService.this.petParams.x;
            int dy = targetY - PetService.this.petParams.y;
            PetService.this.petParams.x += Math.round((float)dx * 0.18f);
            PetService.this.petParams.y += Math.round((float)dy * 0.18f);
            if (Math.abs(dx) > PetService.this.dp(4)) {
                PetService.this.petView.setFacing(dx > 0 ? 1 : -1);
            }
            PetService.this.petView.setMoving(true);
            if (PetService.this.petView.getParent() != null) {
                PetService.this.windowManager.updateViewLayout((View)PetService.this.petView, (ViewGroup.LayoutParams)PetService.this.petParams);
            }
            PetService.this.main.postDelayed((Runnable)this, 30L);
        }
    };
    private final Runnable idleChatTask = new Runnable(){

        @Override
        public void run() {
            if (PetService.this.destroyed) {
                return;
            }
            if (PetService.this.canSpeakNow()) {
                Calendar calendar = Calendar.getInstance();
                int hour = calendar.get(11);
                if (hour != PetService.this.idleHour) {
                    PetService.this.idleHour = hour;
                    PetService.this.idleCountHour = 0;
                }
                if (PetService.this.idleCountHour < 3) {
                    ++PetService.this.idleCountHour;
                    String line = PetService.this.idleLine();
                    String today = PetService.this.dayKey();
                    if (hour >= 6 && hour < 9) {
                        PetService.this.prefs.edit().putString("morningDay", today).apply();
                    }
                    if (hour == 23 && calendar.get(12) >= 40) {
                        PetService.this.prefs.edit().putString("sleepDay", today).apply();
                    }
                    if (calendar.get(7) == 1 && hour >= 8 && hour < 12) {
                        PetService.this.prefs.edit().putString("sundayDay", today).apply();
                    }
                    PetService.this.showSpeechBubble(line, 4500);
                }
            }
            PetService.this.main.postDelayed((Runnable)this, PetService.this.nextIdleDelay());
        }
    };
    private final Runnable behaviorTask = new Runnable(){

        @Override
        public void run() {
            if (PetService.this.destroyed) {
                return;
            }
            PetService.this.maybeAutoBehavior();
            PetService.this.main.postDelayed((Runnable)this, PetService.this.nextBehaviorDelay());
        }
    };
    private final Runnable warmActionTask = new Runnable(){

        @Override
        public void run() {
            Calendar calendar;
            int hour;
            if (PetService.this.destroyed) {
                return;
            }
            if (!(PetService.this.hidden || PetService.this.chatSession || PetService.this.chatRoot != null || PetService.this.panelOpen || PetService.this.menuOpen || PetService.this.petView.isPeeking() || (hour = (calendar = Calendar.getInstance()).get(11)) < 7 || PetService.this.behaviorRandom.nextInt(100) >= 45)) {
                String[] stringArray;
                if (PetService.this.moodValue < 45) {
                    String[] stringArray2 = new String[5];
                    stringArray2[0] = "hug";
                    stringArray2[1] = "nuzzle";
                    stringArray2[2] = "lean";
                    stringArray2[3] = "watch";
                    stringArray = stringArray2;
                    stringArray2[4] = "pat";
                } else {
                    String[] stringArray3 = new String[8];
                    stringArray3[0] = "hug";
                    stringArray3[1] = "nuzzle";
                    stringArray3[2] = "lean";
                    stringArray3[3] = "cling";
                    stringArray3[4] = "pat";
                    stringArray3[5] = "read";
                    stringArray3[6] = "watch";
                    stringArray = stringArray3;
                    stringArray3[7] = "stretch";
                }
                String[] kinds = stringArray;
                PetService.this.playWarmAction(kinds[PetService.this.behaviorRandom.nextInt(kinds.length)]);
            }
            PetService.this.main.postDelayed((Runnable)this, (long)((20 + PetService.this.behaviorRandom.nextInt(21)) * 60) * 1000L);
        }
    };
    private long updateCheckedAt = 0L;
    private int lastUpdateNotice = 0;

    public void onCreate() {
        super.onCreate();
        this.startForeground(1, this.buildNotification());
        this.density = this.getResources().getDisplayMetrics().density;
        this.prefs = this.getSharedPreferences("pet", 0);
        this.userHidden = this.prefs.getBoolean("userHidden", false);
        this.hidden = this.userHidden;
        this.ttsRate = this.prefs.getFloat("ttsRate", 0.9f);
        this.ttsPitch = this.prefs.getFloat("ttsPitch", 1.3f);
        this.contentDir = new File(this.getFilesDir(), "content");
        if (!this.contentDir.exists()) {
            this.contentDir.mkdirs();
        }
        int storedLocalVersion = this.prefs.getInt("localVersionCode", 0);
        int currentLocalVersion = this.currentVersionCode();
        if (storedLocalVersion > 0 && currentLocalVersion > storedLocalVersion) {
            File[] cached = this.contentDir.listFiles();
            if (cached != null) {
                for (File file : cached) {
                    try {
                        file.delete();
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                }
            }
            this.prefs.edit().remove("contentVersion").apply();
        }
        this.prefs.edit().putInt("localVersionCode", currentLocalVersion).apply();
        this.roam = this.prefs.getBoolean("roam", false);
        this.lastPointId = this.prefs.getInt("lastPointId", -1);
        this.lastMessageId = this.prefs.getInt("lastMessageId", -1);
        this.lastProactiveId = this.prefs.getInt("lastProactiveId", 0);
        this.lastReminderId = this.prefs.getInt("lastReminderId", 0);
        this.lastUpdateNotice = this.prefs.getInt("lastUpdateNotice", 0);
        PowerManager startupPower = (PowerManager)this.getSystemService("power");
        if (startupPower != null && startupPower.isInteractive()) {
            this.screenOnSince = System.currentTimeMillis();
        }
        this.lastUsageEventTime = System.currentTimeMillis() - 300000L;
        try {
            this.tone = new ToneGenerator(3, 25);
        }
        catch (Exception ignored) {
            this.tone = null;
        }
        this.windowManager = (WindowManager)this.getSystemService("window");
        this.petView = new PetView((Context)this);
        this.petView.loadContentSprites(this.contentDir);
        this.refreshWeatherForTool();
        this.imagePickReceiver = new BroadcastReceiver(){

            public void onReceive(Context context, Intent intent) {
                String uri;
                String string = uri = intent == null ? "" : intent.getStringExtra("uri");
                if (uri == null || uri.isEmpty()) {
                    return;
                }
                PetService.this.pickedImageUri = Uri.parse((String)uri);
                if (PetService.this.chatImagePick) {
                    PetService.this.chatImagePick = false;
                    PetService.this.sendChatImage(PetService.this.pickedImageUri);
                    return;
                }
                if (PetService.this.editorImage != null) {
                    PetService.this.editorImage.setImageURI(PetService.this.pickedImageUri);
                }
            }
        };
        IntentFilter pickFilter = new IntentFilter("com.yunpet.pet.IMAGE_PICKED");
        if (Build.VERSION.SDK_INT >= 33) {
            this.registerReceiver(this.imagePickReceiver, pickFilter, 4);
        } else {
            this.registerReceiver(this.imagePickReceiver, pickFilter);
        }
        this.petParams = new WindowManager.LayoutParams(-2, -2, this.overlayType(), 520, -3);
        this.petParams.gravity = 0x800033;
        this.petParams.x = this.prefs.getInt("x", this.dp(60));
        this.petParams.y = this.prefs.getInt("y", this.dp(360));
        this.homeX = this.prefs.getInt("homeX", this.petParams.x);
        this.homeY = this.prefs.getInt("homeY", this.petParams.y);
        this.petView.attach(this.windowManager, this.petParams);
        this.petView.setOnTap(this::handleTap);
        this.petView.setOnDrag(this::handleDrag);
        this.petView.setOnDragEnd(this::savePosition);
        this.petView.setOnPeek(this::peek);
        this.petView.setOnLongPress(() -> {
            this.toast("\u770b\u770b\u8be6\u60c5");
            this.showPetDetail();
        });
        this.poller = Executors.newSingleThreadScheduledExecutor();
        this.poller.scheduleWithFixedDelay(this::refresh, 0L, 1L, TimeUnit.SECONDS);
        this.poller.scheduleWithFixedDelay(this::heartbeat, 0L, 30L, TimeUnit.SECONDS);
        this.poller.scheduleWithFixedDelay(this::checkRest, 0L, 60L, TimeUnit.SECONDS);
        this.poller.scheduleWithFixedDelay(this::checkDaily, 0L, 60L, TimeUnit.SECONDS);
        this.poller.scheduleWithFixedDelay(this::checkWeatherForChat, 10L, 120L, TimeUnit.MINUTES);
        this.poller.scheduleWithFixedDelay(this::fetchReminderSettings, 5L, 300L, TimeUnit.SECONDS);
        this.poller.scheduleWithFixedDelay(this::checkReminders, 30L, 60L, TimeUnit.SECONDS);
        this.poller.scheduleWithFixedDelay(this::maybeInviteChat, 5L, 30L, TimeUnit.MINUTES);
        if (!this.hidden && Settings.canDrawOverlays((Context)this)) {
            try {
                this.windowManager.addView((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
            }
            catch (Throwable t) {
                this.hidden = true;
                Log.e((String)"PetService", (String)"cannot show overlay", (Throwable)t);
            }
        } else {
            this.hidden = true;
            this.updateNotification();
        }
        this.main.postDelayed(this.visibilityWatchdog, 5000L);
        this.main.postDelayed(this.proactiveTask, 45_000L);
        this.registerScreenReceiver();
        this.scheduleWander();
        this.main.postDelayed(this::greetOnShow, 1500L);
        this.main.postDelayed(this.idleChatTask, 60000L);
        this.main.postDelayed(this.behaviorTask, 180000L);
        this.main.postDelayed(this.warmActionTask, 1080000L);
        this.serviceStartedAt = SystemClock.elapsedRealtime();
        this.tts = new TextToSpeech((Context)this, status -> {
            if (status == 0 && this.tts != null) {
                this.tts.setLanguage(Locale.CHINA);
                this.applyTtsSettings();
            }
        });
    }

    private void registerScreenReceiver() {
        this.screenReceiver = new BroadcastReceiver(){

            public void onReceive(Context context, Intent intent) {
                if ("android.intent.action.SCREEN_ON".equals(intent.getAction())) {
                    PetService.this.screenOnSince = System.currentTimeMillis();
                    PetService.this.appSince = 0L;
                    PetService.this.restLevel = 0;
                    PetService.this.main.postDelayed(PetService.this::maybeShowPoint, 500L);
                    PetService.this.main.postDelayed(PetService.this::maybeShowMessage, 800L);
                } else if ("android.intent.action.USER_PRESENT".equals(intent.getAction())) {
                    if (PetService.this.hidden) {
                        PetService.this.showPet();
                    }
                    PetService.this.main.postDelayed(PetService.this::greetOnUnlock, 900L);
                } else if ("android.intent.action.SCREEN_OFF".equals(intent.getAction())) {
                    PetService.this.screenOnSince = 0L;
                    PetService.this.appSince = 0L;
                    PetService.this.restLevel = 0;
                    if (PetService.this.showingPoint) {
                        PetService.this.main.post(PetService.this::dismissPointBubble);
                    }
                    if (PetService.this.showingMessage) {
                        PetService.this.main.post(PetService.this::dismissMessageBubble);
                    }
                }
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.SCREEN_ON");
        filter.addAction("android.intent.action.SCREEN_OFF");
        filter.addAction("android.intent.action.USER_PRESENT");
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                this.registerReceiver(this.screenReceiver, filter, 4);
            }
            catch (Exception ignored) {
                this.screenReceiver = null;
            }
        } else {
            try {
                this.registerReceiver(this.screenReceiver, filter);
            }
            catch (Exception ignored) {
                this.screenReceiver = null;
            }
        }
    }

    private void handleTap() {
        this.feedback();
        if (this.smallPlaying) {
            long now = System.currentTimeMillis();
            if (now - this.lastSmallTapAt < 1600L) {
                this.lastSmallTapAt = 0L;
                this.stopSmallPlay();
                return;
            }
            this.lastSmallTapAt = now;
            return;
        }
        if (this.sleeping) {
            this.sleeping = false;
            this.petView.endManualSprite();
            this.toast("\u9192\u5566");
            return;
        }
        if (this.petView.isPeeking()) {
            this.markShelfRead();
            this.unpeek();
            return;
        }
        this.toggleMenu();
        if (this.poller != null) {
            this.poller.execute(this::refresh);
        }
    }

    private void handleDrag() {
        this.dragging = true;
        if (this.sleeping) {
            this.sleeping = false;
            this.petView.endManualSprite();
        }
        this.stopWandFollow(false);
        this.pauseWander();
        this.closeMenu();
        if (this.panelOpen) {
            this.closePanel();
        }
    }

    private void savePosition() {
        this.dragging = false;
        if (this.prefs == null || this.petView.isPeeking()) {
            this.scheduleWander();
            return;
        }
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        if (this.petParams.x <= this.dp(10) || this.petParams.x + this.petView.getWidth() >= screenWidth - this.dp(10)) {
            this.scheduleWander();
            return;
        }
        this.homeX = this.petParams.x;
        this.homeY = this.petParams.y;
        this.prefs.edit().putInt("x", this.petParams.x).putInt("y", this.petParams.y).putInt("homeX", this.homeX).putInt("homeY", this.homeY).apply();
        if (!this.roam) {
            this.layoutProps();
        }
        if (!this.panelOpen && !this.menuOpen) {
            this.applyPendingRoam();
        }
        this.scheduleWander();
    }

    private void scheduleWander() {
        if (this.destroyed) {
            return;
        }
        this.main.removeCallbacks(this.wanderTask);
        long delay = this.roam ? 8000L + (long)this.random.nextInt(12000) : 20000L + (long)this.random.nextInt(30000);
        this.main.postDelayed(this.wanderTask, delay);
    }

    private void pauseWander() {
        this.main.removeCallbacks(this.wanderTask);
        if (this.anim != null) {
            this.anim.cancel();
            this.anim = null;
        }
        if (this.petView != null) {
            this.petView.setMoving(false);
        }
    }

    private void updateWandTarget(Prop prop) {
        if (prop == null) {
            return;
        }
        this.wandTargetX = (float)prop.params.x + (float)this.dp(prop.widthDp) * 0.8f;
        this.wandTargetY = (float)prop.params.y + (float)this.dp(prop.heightDp) * 0.2f;
    }

    private void startWandFollow(Prop prop) {
        if (prop == null) {
            return;
        }
        this.pauseWander();
        this.wandProp = prop;
        this.wandFollowing = true;
        this.wandReturnX = this.petParams.x;
        this.wandReturnY = this.petParams.y;
        this.updateWandTarget(prop);
        this.main.removeCallbacks(this.wandFollowTask);
        this.main.post(this.wandFollowTask);
    }

    private void stopWandFollow(boolean returnHome) {
        if (!this.wandFollowing) {
            return;
        }
        this.wandFollowing = false;
        this.wandProp = null;
        this.main.removeCallbacks(this.wandFollowTask);
        if (this.petView != null) {
            this.petView.setMoving(false);
        }
        if (returnHome && !this.destroyed) {
            this.main.postDelayed(() -> this.moveTo(this.wandReturnX, this.wandReturnY, null), 700L);
        }
    }

    private void playWandCatch(Prop prop) {
        if (this.petView == null || this.stage == 0 || this.playing || this.hatching) {
            return;
        }
        int form = this.currentForm();
        String asset = form == 1 ? "wand_baby" : (form >= 3 ? "wand_adult" : "wand");
        if (!this.petView.hasSprite(asset)) {
            asset = "wand";
        }
        if (!this.petView.hasSprite(asset)) {
            return;
        }
        this.playing = true;
        this.pauseWander();
        try {
            this.windowManager.removeView((View)prop.view);
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.petView.setSprite(asset);
        this.petBounce();
        if (this.behaviorRandom.nextBoolean()) {
            String[] lines = new String[]{"\u6293\u5230\u5566\uff01", "\u4f60\u8dd1\u4e0d\u6389\u5566\u3002", "\u518d\u966a\u6211\u73a9\u4e00\u4f1a\u513f\u561b\u3002", "\u563f\u563f\uff0c\u662f\u6211\u7684\u4e86\u3002"};
            this.showSpeechBubble(lines[this.behaviorRandom.nextInt(lines.length)], 2200);
        }
        this.main.postDelayed(() -> {
            if (this.destroyed) {
                return;
            }
            this.petView.endManualSprite();
            this.playing = false;
            try {
                this.windowManager.addView((View)prop.view, (ViewGroup.LayoutParams)prop.params);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.scheduleWander();
        }, 2200L);
    }

    private int[] pickTarget() {
        int y;
        int x;
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int petHeight = this.petView.getHeight() > 0 ? this.petView.getHeight() : this.dp(190);
        int minX = 0;
        int maxX = Math.max(0, screenWidth - petWidth);
        int minY = this.dp(46);
        int maxY = Math.max(minY, screenHeight - petHeight - this.dp(76));
        if (this.roam) {
            x = minX + this.random.nextInt(Math.max(1, maxX - minX + 1));
            y = minY + this.random.nextInt(Math.max(1, maxY - minY + 1));
        } else {
            int centerX = Math.max(minX, Math.min(this.homeX, maxX));
            int centerY = Math.max(minY, Math.min(this.homeY, maxY));
            int radius = this.dp(120);
            int left = Math.max(minX, centerX - radius);
            int right = Math.min(maxX, centerX + radius);
            int top = Math.max(minY, centerY - radius);
            int bottom = Math.min(maxY, centerY + radius);
            x = left + this.random.nextInt(Math.max(1, right - left + 1));
            y = top + this.random.nextInt(Math.max(1, bottom - top + 1));
        }
        return new int[]{x, y};
    }

    private void moveTo(int targetX, int targetY) {
        this.moveTo(targetX, targetY, null);
    }

    private void moveTo(int targetX, int targetY, final Runnable onDone) {
        if (this.destroyed || this.petView.getParent() == null) {
            return;
        }
        if (this.anim != null) {
            this.anim.cancel();
        }
        int startX = this.petParams.x;
        int startY = this.petParams.y;
        int dx = targetX - startX;
        int dy = targetY - startY;
        if (Math.abs(dx) < this.dp(6) && Math.abs(dy) < this.dp(6)) {
            if (onDone != null) {
                onDone.run();
            } else {
                this.scheduleWander();
            }
            return;
        }
        if (Math.abs(dx) > this.dp(8)) {
            this.petView.setFacing(dx > 0 ? 1 : -1);
        }
        this.petView.setMoving(true);
        int fromX = startX;
        int fromY = startY;
        ValueAnimator animation = ValueAnimator.ofFloat((float[])new float[]{0.0f, 1.0f});
        int duration = 1200 + Math.min(900, (int)(Math.hypot(dx, dy) * 2.0));
        animation.setDuration((long)duration);
        animation.setInterpolator((TimeInterpolator)new DecelerateInterpolator());
        animation.addUpdateListener(value -> {
            float fraction = ((Float)value.getAnimatedValue()).floatValue();
            this.petParams.x = fromX + (int)((float)dx * fraction);
            this.petParams.y = fromY + (int)((float)dy * fraction);
            if (this.petView.getParent() != null) {
                this.windowManager.updateViewLayout((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
            }
        });
        animation.addListener((Animator.AnimatorListener)new AnimatorListenerAdapter(){

            public void onAnimationEnd(Animator value) {
                if (PetService.this.anim == value) {
                    PetService.this.anim = null;
                }
                if (PetService.this.petView != null) {
                    PetService.this.petView.setMoving(false);
                }
                if (onDone != null) {
                    onDone.run();
                } else {
                    PetService.this.scheduleWander();
                }
            }

            public void onAnimationCancel(Animator value) {
                if (PetService.this.anim == value) {
                    PetService.this.anim = null;
                }
                if (PetService.this.petView != null) {
                    PetService.this.petView.setMoving(false);
                }
            }
        });
        this.anim = animation;
        animation.start();
    }

    private void goHome() {
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int petHeight = this.petView.getHeight() > 0 ? this.petView.getHeight() : this.dp(190);
        int maxY = Math.max(this.dp(46), screenHeight - petHeight - this.dp(76));
        int x = Math.max(0, Math.min(this.homeX, screenWidth - petWidth));
        int y = Math.max(this.dp(46), Math.min(this.homeY, maxY));
        this.moveTo(x, y);
    }

    private void syncProps(JSONObject shop) {
        JSONArray items = shop.optJSONArray("items");
        JSONArray placed = shop.optJSONArray("placed");
        if (items == null || placed == null) {
            return;
        }
        HashMap<String, JSONObject> catalog = new HashMap<String, JSONObject>();
        for (int i = 0; i < items.length(); ++i) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            catalog.put(item.optString("id"), item);
        }
        HashSet<String> placedIds = new HashSet<String>();
        for (int i = 0; i < placed.length(); ++i) {
            placedIds.add(placed.optString(i));
        }
        Iterator<Prop> iterator = this.props.iterator();
        while (iterator.hasNext()) {
            Prop prop = iterator.next();
            if (placedIds.contains(prop.id)) continue;
            if (prop.anim != null) prop.anim.cancel();
            if (prop.idleAnim != null) prop.idleAnim.cancel();
            if (prop.view.getParent() != null) {
                try {
                    this.windowManager.removeView((View)prop.view);
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            this.propMap.remove(prop.id);
            iterator.remove();
        }
        for (String id : placedIds) {
            JSONObject item;
            if (this.propMap.containsKey(id) || (item = (JSONObject)catalog.get(id)) == null) continue;
            this.createProp(item);
        }
    }

    private void createProp(JSONObject item) {
        String id = item.optString("id");
        String name = item.optString("name");
        String asset = item.optString("asset");
        int widthDp = item.optInt("width", 64);
        int heightDp = item.optInt("height", 64);
        if (id.isEmpty() || asset.isEmpty()) {
            return;
        }
        Bitmap bitmap = this.loadAsset(asset);
        if (bitmap == null) {
            return;
        }
        Prop prop = new Prop();
        prop.id = id;
        prop.name = name;
        prop.widthDp = widthDp;
        prop.heightDp = heightDp;
        prop.bitmap = bitmap;
        prop.scale = this.prefs.getFloat("prop_" + id + "_scale", 1f);
        prop.scale = Math.max(0.5f, Math.min(2.2f, prop.scale));
        prop.pose = "swing".equals(id) ? "sit" : "hold";
        int index = this.props.size();
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int defaultX = this.dp(16) + (index % 3) * this.dp(92);
        int defaultY = this.homeY + this.dp(24) + (index / 3) * this.dp(78);
        prop.freeX = this.prefs.getInt("prop_" + id + "_x", defaultX);
        prop.freeY = this.prefs.getInt("prop_" + id + "_y", defaultY);
        prop.freeX = Math.max(this.dp(8), Math.min(prop.freeX, screenWidth - this.dp(widthDp) - this.dp(8)));
        prop.freeY = Math.max(this.dp(40), Math.min(prop.freeY, screenHeight - this.dp(heightDp) - this.dp(70)));
        this.avoidPropOverlap(prop, screenWidth, screenHeight);
        ImageView view = new ImageView((Context)this);
        view.setImageBitmap(bitmap);
        prop.view = view;
        final Prop scaleProp = prop;
        prop.scaleDetector = new android.view.ScaleGestureDetector(this,
                new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(android.view.ScaleGestureDetector detector) {
                        scaleProp.scale = Math.max(0.5f, Math.min(2.2f,
                                scaleProp.scale * detector.getScaleFactor()));
                        applyPropScale(scaleProp);
                        return true;
                    }
                });
        prop.params = new WindowManager.LayoutParams(this.dp(widthDp), this.dp(heightDp), this.overlayType(), 8, -3);
        prop.params.gravity = 0x800033;
        prop.params.x = prop.freeX;
        prop.params.y = prop.freeY;
        this.applyPropScale(prop);
        this.attachPropTouch(prop);
        if (this.roam && !this.hidden) {
            try {
                this.windowManager.addView((View)view, (ViewGroup.LayoutParams)prop.params);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.props.add(prop);
        this.propMap.put(id, prop);
        this.startLampIdle(prop);
    }

    private void avoidPropOverlap(Prop prop, int screenWidth, int screenHeight) {
        int gap = this.dp(12);
        int w = this.dp(prop.widthDp);
        int h = this.dp(prop.heightDp);
        for (int pass = 0; pass < 8; pass++) {
            boolean hit = false;
            for (Prop other : this.props) {
                if (other == prop) continue;
                int ox = other.freeX;
                int oy = other.freeY;
                int ow = this.dp(other.widthDp);
                int oh = this.dp(other.heightDp);
                if (prop.freeX < ox + ow + gap && prop.freeX + w + gap > ox
                        && prop.freeY < oy + oh + gap && prop.freeY + h + gap > oy) {
                    prop.freeY = oy + oh + gap;
                    hit = true;
                    break;
                }
            }
            if (prop.freeY + h + gap > screenHeight - this.dp(70)) {
                prop.freeY = this.dp(40);
                prop.freeX += w + gap;
                if (prop.freeX + w > screenWidth - this.dp(8)) prop.freeX = this.dp(8);
                hit = true;
            }
            if (!hit) break;
        }
    }

    private void startLampIdle(Prop prop) {
        if (prop == null || !prop.id.startsWith("cl_lantern")) return;
        ValueAnimator idle = ValueAnimator.ofFloat(0f, 1f);
        idle.setDuration("cl_lantern_1".equals(prop.id) ? 2800L
                : "cl_lantern_2".equals(prop.id) ? 3800L
                : "cl_lantern_3".equals(prop.id) ? 3200L : 5000L);
        idle.setRepeatCount(-1);
        idle.setRepeatMode(ValueAnimator.REVERSE);
        idle.addUpdateListener(a -> {
            float f = (float)a.getAnimatedValue();
            if ("cl_lantern_1".equals(prop.id)) {
                prop.view.setTranslationY(-2.5f * f);
            } else if ("cl_lantern_2".equals(prop.id)) {
                prop.view.setRotation(-1.1f + 2.2f * f);
            } else if ("cl_lantern_3".equals(prop.id)) {
                prop.view.setAlpha(0.9f + 0.1f * f);
            } else {
                prop.view.setScaleX(1f + 0.01f * f);
                prop.view.setScaleY(1f + 0.01f * f);
            }
        });
        prop.idleAnim = idle;
        idle.start();
    }

    private void fetchShop() {
        try {
            String json = this.get("/api/shop");
            JSONObject shop = new JSONObject(json);
            this.main.post(() -> {
                this.shopData = shop;
                this.syncProps(shop);
            });
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void syncContentIfDue() {
        if (System.currentTimeMillis() - this.contentSyncedAt < 1800000L) {
            return;
        }
        this.contentSyncedAt = System.currentTimeMillis();
        try {
            JSONObject manifest = new JSONObject(this.get("/api/content/manifest"));
            String version = manifest.optString("version", "0");
            if (version.isEmpty() || version.equals(this.prefs.getString("contentVersion", ""))) {
                return;
            }
            JSONArray files = manifest.optJSONArray("files");
            if (files != null) {
                for (int i = 0; i < files.length(); ++i) {
                    JSONObject file = files.optJSONObject(i);
                    if (file == null) continue;
                    this.downloadContentFile(file.optString("name", ""));
                }
            }
            this.prefs.edit().putString("contentVersion", version).apply();
            if (this.petView != null) {
                this.petView.loadContentSprites(this.contentDir);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void downloadContentFile(String name) throws Exception {
        String safe = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (safe.isEmpty()) {
            return;
        }
        HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + "/content/" + safe).openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(15000);
        int code = connection.getResponseCode();
        if (code != 200) {
            throw new IOException("content HTTP " + code);
        }
        File temp = new File(this.contentDir, safe + ".tmp");
        try (InputStream input = connection.getInputStream();
             FileOutputStream output = new FileOutputStream(temp);){
            int read;
            byte[] buffer = new byte[8192];
            while ((read = input.read(buffer)) != -1) {
                ((OutputStream)output).write(buffer, 0, read);
            }
        }
        File target = new File(this.contentDir, safe);
        if (target.exists() && !target.delete()) {
            throw new IOException("cannot replace " + safe);
        }
        if (!temp.renameTo(target)) {
            throw new IOException("cannot save " + safe);
        }
    }

    private Bitmap loadContentAsset(String name) {
        Bitmap bitmap;
        File file = new File(this.contentDir, name);
        if (file.exists() && (bitmap = BitmapFactory.decodeFile((String)file.getAbsolutePath())) != null) {
            return bitmap;
        }
        return this.loadAsset(name);
    }

    private Bitmap loadAsset(String name) {
        try (InputStream input = this.getAssets().open(name)) {
            return BitmapFactory.decodeStream(input);
        } catch (IOException e) {
            return null;
        }
    }

    private void attachPropTouch(Prop prop) {
        prop.view.setOnTouchListener((view, event) -> {
            if (prop.scaleDetector != null) {
                prop.scaleDetector.onTouchEvent(event);
                if (prop.scaleDetector.isInProgress()) return true;
            }
            switch (event.getActionMasked()) {
                case 0: {
                    prop.downX = event.getRawX();
                    prop.downY = event.getRawY();
                    prop.startX = prop.params.x;
                    prop.startY = prop.params.y;
                    prop.moved = false;
                    return true;
                }
                case 2: {
                    if (!this.roam) {
                        return true;
                    }
                    float dx = event.getRawX() - prop.downX;
                    float dy = event.getRawY() - prop.downY;
                    if (Math.abs(dx) + Math.abs(dy) > 10.0f) {
                        prop.moved = true;
                    }
                    if (prop.moved) {
                        prop.params.x = prop.startX + (int)dx;
                        prop.params.y = prop.startY + (int)dy;
                        this.windowManager.updateViewLayout((View)prop.view, (ViewGroup.LayoutParams)prop.params);
                        if ("wand".equals(prop.id)) {
                            if (!this.wandFollowing) {
                                this.startWandFollow(prop);
                            }
                            this.updateWandTarget(prop);
                        }
                    }
                    return true;
                }
                case 1: {
                    if ("wand".equals(prop.id) && this.wandFollowing) {
                        float petCenterX = (float)this.petParams.x + (this.petView.getWidth() > 0 ? (float)this.petView.getWidth() / 2.0f : (float)this.dp(78));
                        float petCenterY = (float)this.petParams.y + (this.petView.getHeight() > 0 ? (float)this.petView.getHeight() / 2.0f : (float)this.dp(95));
                        float distance = (float)Math.hypot(petCenterX - this.wandTargetX, petCenterY - this.wandTargetY);
                        this.stopWandFollow(false);
                        if (distance <= (float)this.dp(95)) {
                            this.playWandCatch(prop);
                        }
                    }
                    if (prop.moved) {
                        prop.freeX = prop.params.x;
                        prop.freeY = prop.params.y;
                        this.saveProp(prop);
                    } else {
                        this.showPropMenu(prop);
                    }
                    return true;
                }
            }
            return false;
        });
    }

    private void applyPropScale(Prop prop) {
        if (prop == null || prop.params == null) return;
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int w = Math.max(this.dp(32), Math.round(this.dp(prop.widthDp) * prop.scale));
        int h = Math.max(this.dp(32), Math.round(this.dp(prop.heightDp) * prop.scale));
        prop.params.width = w;
        prop.params.height = h;
        prop.params.x = Math.max(0, Math.min(prop.params.x, screenWidth - w));
        prop.params.y = Math.max(this.dp(40), Math.min(prop.params.y, screenHeight - h - this.dp(70)));
        if (prop.view != null && prop.view.getParent() != null) {
            try {
                this.windowManager.updateViewLayout(prop.view, prop.params);
            } catch (Exception ignored) {}
        }
    }

    private void resetPropScale(Prop prop) {
        if (prop == null) return;
        prop.scale = 1f;
        applyPropScale(prop);
        saveProp(prop);
    }

    private void saveProp(Prop prop) {
        this.prefs.edit()
                .putInt("prop_" + prop.id + "_x", prop.freeX)
                .putInt("prop_" + prop.id + "_y", prop.freeY)
                .putFloat("prop_" + prop.id + "_scale", prop.scale)
                .apply();
    }

    private void showPropMenu(Prop prop) {
        this.closeMenu();
        this.pauseWander();
        LinearLayout card = this.card();
        card.setGravity(1);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)prop.name);
        title.setTextSize(16.0f);
        title.setTextColor(-9745846);
        title.setGravity(17);
        card.addView((View)title);
        TextView hint = new TextView((Context)this);
        hint.setText((CharSequence)(this.roam ? "\u6492\u6b22\u4e2d\uff0c\u53ef\u4ee5\u62d6\u7740\u653e" : "\u770b\u5bb6\u4e2d\uff0c\u5148\u5207\u6492\u6b22\u624d\u80fd\u79fb\u52a8"));
        hint.setTextSize(11.0f);
        hint.setTextColor(-1718986150);
        hint.setGravity(17);
        hint.setPadding(0, this.dp(6), 0, this.dp(12));
        card.addView((View)hint);
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        row.setGravity(17);
        TextView play = this.pill(this.propActionLabel(prop.id));
        play.setOnClickListener(v -> {
            this.closePanel();
            if ("wand".equals(prop.id)) {
                this.toast("\u6309\u4f4f\u5b83\u62d6\u52a8\uff0c\u5b83\u5c31\u4f1a\u8ffd");
                return;
            }
            this.playWith(prop);
        });
        row.addView((View)play, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(38), 1.0f));
        TextView move = this.pill("\u79fb\u52a8");
        move.setOnClickListener(v -> {
            if (!this.roam) {
                this.roam = true;
                this.prefs.edit().putBoolean("roam", this.roam).apply();
                this.layoutProps();
                this.toast("\u5207\u5230\u6492\u6b22\u4e86\uff0c\u62d6\u7740\u5b83\u653e");
            } else {
                this.toast("\u76f4\u63a5\u62d6\u7740\u5b83\u653e");
            }
            this.closePanel();
        });
        LinearLayout.LayoutParams moveParams = new LinearLayout.LayoutParams(0, this.dp(38), 1.0f);
        moveParams.leftMargin = this.dp(8);
        row.addView((View)move, (ViewGroup.LayoutParams)moveParams);
        card.addView((View)row);
        if ("cloud_bookshelf".equals(prop.id)) {
            TextView study = this.pill("诗文");
            study.setTextSize(12.0f);
            study.setOnClickListener(v -> {
                this.closePanel();
                this.showReadingPanel();
            });
            LinearLayout.LayoutParams studyParams = new LinearLayout.LayoutParams(-1, this.dp(36));
            studyParams.topMargin = this.dp(8);
            card.addView((View)study, (ViewGroup.LayoutParams)studyParams);
        }
        TextView cancel = this.pill("\u53d6\u6d88");
        cancel.setOnClickListener(v -> this.closePanel());
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(-1, this.dp(36));
        cancelParams.topMargin = this.dp(12);
        card.addView((View)cancel, (ViewGroup.LayoutParams)cancelParams);
        this.showPanel((View)card, 240, 210);
    }

    private String propActionLabel(String id) {
        if ("cloud_bed".equals(id)) return "睡觉";
        if ("cloud_bookshelf".equals(id)) return "阅读";
        if ("cloud_window".equals(id)) return "看窗外";
        if ("cloud_table".equals(id)) return "待着";
        if ("swing".equals(id)) return "荡秋千";
        if ("ball".equals(id)) return "玩球";
        if (id != null && id.startsWith("cl_lantern")) return "看看灯";
        return "玩";
    }

    private void showReadingPanel() {
        this.dismissReadingOverlay();
        this.pauseWander();
        FrameLayout overlay = new FrameLayout((Context)this);
        overlay.setBackgroundColor(0xCC2A2026);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(20), this.dp(18), this.dp(20), this.dp(18));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFDFB);
        bg.setCornerRadius(this.dp(20));
        bg.setStroke(this.dp(1), 0x33C9A45C);
        card.setBackground(bg);
        TextView title = new TextView((Context)this);
        title.setText("高三古诗文");
        title.setTextSize(23);
        title.setTextColor(0xFF5A4650);
        title.setGravity(17);
        card.addView(title);
        TextView sub = new TextView((Context)this);
        sub.setText("点一篇，团子陪你读。\n原文 · 拼音 · 注释 · 翻译");
        sub.setTextSize(11);
        sub.setTextColor(0xFF8A5A5A);
        sub.setGravity(17);
        sub.setPadding(0, this.dp(4), 0, this.dp(10));
        card.addView(sub);

        String[][] books = {
                {"劝学（节选）", "君子曰：学不可以已。青，取之于蓝，而青于蓝；冰，水为之，而寒于水。",
                        "jūn zǐ yuē：xué bù kě yǐ yǐ。qīng，qǔ zhī yú lán，ér qīng yú lán；bīng，shuǐ wéi zhī，ér hán yú shuǐ。",
                        "已：停止。青：靛青。蓝：蓝草。",
                        "君子说：学习不可以停止。靛青从蓝草中提取，却比蓝草更青；冰是水凝成的，却比水更寒。"},
                {"静夜思", "床前明月光，疑是地上霜。举头望明月，低头思故乡。",
                        "chuáng qián míng yuè guāng，yí shì dì shàng shuāng。jǔ tóu wàng míng yuè，dī tóu sī gù xiāng。",
                        "疑：好像。举头：抬头。",
                        "床前明月光，好像地上霜。抬头望月，低头想家。"},
                {"云朵邮差", "小团子每天把一朵云送到窗边，云上写着很小很小的字。她读完，云就变成一颗糖。",
                        "", "小故事，慢慢读。", "这是一个我们自己写的小故事。"},
                {"师说（节选）", "古之学者必有师。师者，所以传道受业解惑也。人非生而知之者，孰能无惑？惑而不从师，其为惑也，终不解矣。",
                        "gǔ zhī xué zhě bì yǒu shī。shī zhě，suǒ yǐ chuán dào shòu yè jiě huò yě。rén fēi shēng ér zhī zhī zhě，shú néng wú huò？huò ér bù cóng shī，qí wéi huò yě，zhōng bù jiě yǐ。",
                        "学者：求学的人。所以：用来……的。受：通“授”。惑：疑难。",
                        "古代求学的人一定有老师。老师，是传授道理、教授学业、解答疑难的人。人不是生下来就懂得道理的，谁能没有疑难？有疑难却不向老师学习，疑难终究不能解决。"},
                {"赤壁赋（节选）", "寄蜉蝣于天地，渺沧海之一粟。哀吾生之须臾，羡长江之无穷。挟飞仙以遨游，抱明月而长终。知不可乎骤得，托遗响于悲风。",
                        "jì fú yóu yú tiān dì，miǎo cāng hǎi zhī yī sù。āi wú shēng zhī xū yú，xiàn cháng jiāng zhī wú qióng。xié fēi xiān yǐ áo yóu，bào míng yuè ér cháng zhōng。zhī bù kě hū zhòu dé，tuō yí xiǎng yú bēi fēng。",
                        "蜉蝣：朝生暮死的小虫。渺：小。须臾：片刻。骤得：轻易得到。遗响：余音。",
                        "像蜉蝣一样寄身天地，像大海里的一粒米。哀叹生命短暂，羡慕长江无穷。想与飞仙遨游，抱明月长存；知道不能轻易得到，只能把余音托付给悲风。"},
                {"登高", "风急天高猿啸哀，渚清沙白鸟飞回。无边落木萧萧下，不尽长江滚滚来。万里悲秋常作客，百年多病独登台。艰难苦恨繁霜鬓，潦倒新停浊酒杯。",
                        "fēng jí tiān gāo yuán xiào āi，zhǔ qīng shā bái niǎo fēi huí。wú biān luò mù xiāo xiāo xià，bù jìn cháng jiāng gǔn gǔn lái。wàn lǐ bēi qiū cháng zuò kè，bǎi nián duō bìng dú dēng tái。jiān nán kǔ hèn fán shuāng bìn，liáo dǎo xīn tíng zhuó jiǔ bēi。",
                        "渚：水中小洲。落木：落叶。百年：一生。苦恨：极恨。新停：刚刚停止。",
                        "风急天高，猿声哀切；水清沙白，鸟儿回旋。无边落叶萧萧而下，不尽长江滚滚而来。漂泊万里，常年作客；一生多病，独自登台。艰难苦恨使鬓发斑白，穷困潦倒，刚刚停下浊酒杯。"},
                {"锦瑟", "锦瑟无端五十弦，一弦一柱思华年。庄生晓梦迷蝴蝶，望帝春心托杜鹃。沧海月明珠有泪，蓝田日暖玉生烟。此情可待成追忆，只是当时已惘然。",
                        "jǐn sè wú duān wǔ shí xián，yī xián yī zhù sī huá nián。zhuāng shēng xiǎo mèng mí hú dié，wàng dì chūn xīn tuō dù juān。cāng hǎi yuè míng zhū yǒu lèi，lán tián rì nuǎn yù shēng yān。cǐ qíng kě dài chéng zhuī yì，zhǐ shì dāng shí yǐ wǎng rán。",
                        "无端：无缘无故。华年：青春年华。惘然：迷惘。",
                        "锦瑟为何有五十弦？一弦一柱都让人想起青春。庄生梦蝶，望帝托鹃；沧海月明，鲛人泪珠；蓝田日暖，良玉生烟。这份感情何必等到追忆，当时就已经惘然。"},
                {"念奴娇·赤壁怀古", "大江东去，浪淘尽，千古风流人物。故垒西边，人道是，三国周郎赤壁。乱石穿空，惊涛拍岸，卷起千堆雪。江山如画，一时多少豪杰。",
                        "dà jiāng dōng qù，làng táo jìn，qiān gǔ fēng liú rén wù。gù lěi xī biān，rén dào shì，sān guó zhōu láng chì bì。luàn shí chuān kōng，jīng tāo pāi àn，juǎn qǐ qiān duī xuě。jiāng shān rú huà，yī shí duō shǎo háo jié。",
                        "故垒：旧营垒。周郎：周瑜。雪：比喻浪花。",
                        "大江滚滚东去，浪花淘尽千古英雄。旧营垒西边，人们说那是三国周瑜的赤壁。乱石穿空，惊涛拍岸，卷起千堆雪浪。江山如画，一时多少豪杰。"},
                {"永遇乐·京口北固亭怀古", "千古江山，英雄无觅，孙仲谋处。舞榭歌台，风流总被，雨打风吹去。斜阳草树，寻常巷陌，人道寄奴曾住。想当年，金戈铁马，气吞万里如虎。",
                        "qiān gǔ jiāng shān，yīng xióng wú mì，sūn zhòng móu chù。wǔ xiè gē tái，fēng liú zǒng bèi，yǔ dǎ fēng chuī qù。xié yáng cǎo shù，xún cháng xiàng mò，rén dào jì nú céng zhù。xiǎng dāng nián，jīn gē tiě mǎ，qì tūn wàn lǐ rú hǔ。",
                        "孙仲谋：孙权。寄奴：刘裕。金戈铁马：形容军队威武。",
                        "千古江山依旧，却找不到孙权那样的英雄。舞榭歌台，风流都被雨打风吹去。斜阳草树，寻常巷陌，人们说刘裕曾住这里。想当年，金戈铁马，气吞万里如虎。"},
                {"短歌行（节选）", "对酒当歌，人生几何！譬如朝露，去日苦多。慨当以慷，忧思难忘。何以解忧？唯有杜康。",
                        "duì jiǔ dāng gē，rén shēng jǐ hé！pì rú zhāo lù，qù rì kǔ duō。kǎi dāng yǐ kāng，yōu sī nán wàng。hé yǐ jiě yōu？wéi yǒu dù kāng。",
                        "几何：多少。去日：过去的日子。杜康：代指酒。",
                        "面对酒宴应当高歌，人生能有多久？像朝露一样短暂，过去的日子太多。慷慨激昂，忧思难忘。用什么解忧？只有酒。"},
                {"归园田居（其一）", "少无适俗韵，性本爱丘山。误落尘网中，一去三十年。羁鸟恋旧林，池鱼思故渊。开荒南野际，守拙归园田。",
                        "shào wú shì sú yùn，xìng běn ài qiū shān。wù luò chén wǎng zhōng，yī qù sān shí nián。jī niǎo liàn jiù lín，chí yú sī gù yuān。kāi huāng nán yě jì，shǒu zhuō guī yuán tián。",
                        "适俗：迎合世俗。韵：本性。尘网：仕途。守拙：保持本真。",
                        "少年时没有迎合世俗的性情，本性喜爱山林。误入仕途，一去三十年。笼中鸟眷恋旧林，池中鱼思念故渊。到南野开荒，守着本真回到田园。"}
        };
        TextView storiesButton = this.pill("看故事");
        storiesButton.setTextSize(12.0f);
        storiesButton.setOnClickListener(v -> this.showStoryPanel());
        LinearLayout.LayoutParams storiesParams = new LinearLayout.LayoutParams(-1, this.dp(38));
        storiesParams.setMargins(0, 0, 0, this.dp(8));
        card.addView(storiesButton, storiesParams);
        for (String[] book : books) {
            TextView row = new TextView((Context)this);
            row.setText(book[0]);
            row.setTextSize(15);
            row.setTextColor(0xFF6B4A4A);
            row.setPadding(this.dp(12), this.dp(12), this.dp(12), this.dp(12));
            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setColor(0xFFFFF5F8);
            rowBg.setCornerRadius(this.dp(12));
            rowBg.setStroke(this.dp(1), 0x22C9A45C);
            row.setBackground(rowBg);
            final String[] target = book;
            row.setOnClickListener(v -> this.showReadingText(target));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 0, 0, this.dp(6));
            card.addView(row, lp);
        }
        scroll.addView(card);
        overlay.addView(scroll, new FrameLayout.LayoutParams(-1, -2, 17));
        overlay.setOnClickListener(v -> this.dismissReadingOverlay());
        card.setOnClickListener(v -> { });
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, this.overlayType(), 0, -3);
        params.gravity = 0x800033;
        this.windowManager.addView(overlay, params);
        this.readingOverlay = overlay;
    }

    private void showReadingText(String[] book) {
        this.dismissReadingOverlay();
        FrameLayout overlay = new FrameLayout((Context)this);
        overlay.setBackgroundColor(0xCC2A2026);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(20), this.dp(18), this.dp(20), this.dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFDFB);
        bg.setCornerRadius(this.dp(18));
        bg.setStroke(this.dp(1), 0x33C9A45C);
        card.setBackground(bg);
        TextView title = new TextView((Context)this);
        title.setText(book[0]);
        title.setTextSize(21);
        title.setTextColor(0xFF5A4650);
        card.addView(title);
        TextView original = new TextView((Context)this);
        original.setText(book[1]);
        original.setTextSize(16);
        original.setTextColor(0xFF4A3A3A);
        original.setLineSpacing(this.dp(6), 1f);
        original.setPadding(0, this.dp(10), 0, this.dp(8));
        card.addView(original);
        if (!book[2].isEmpty()) {
            TextView pinyin = new TextView((Context)this);
            pinyin.setText(book[2]);
            pinyin.setTextSize(10);
            pinyin.setTextColor(0xFFA07A7A);
            pinyin.setLineSpacing(this.dp(3), 1f);
            card.addView(pinyin);
        }
        TextView note = new TextView((Context)this);
        note.setText("注释：" + book[3]);
        note.setTextSize(11);
        note.setTextColor(0xFF8A5A5A);
        note.setPadding(0, this.dp(10), 0, 0);
        card.addView(note);
        TextView translation = new TextView((Context)this);
        translation.setText("翻译：" + book[4]);
        translation.setTextSize(12);
        translation.setTextColor(0xFF6B4A4A);
        translation.setLineSpacing(this.dp(4), 1f);
        translation.setPadding(0, this.dp(6), 0, this.dp(10));
        card.addView(translation);
        LinearLayout buttons = new LinearLayout((Context)this);
        buttons.setOrientation(0);
        TextView listen = this.pill("读给我听");
        listen.setOnClickListener(v -> this.speakReading(book[1]));
        TextView stop = this.pill("停止");
        stop.setOnClickListener(v -> this.stopSpeaking());
        TextView back = this.pill("返回");
        back.setOnClickListener(v -> this.showReadingPanel());
        buttons.addView(listen, new LinearLayout.LayoutParams(0, this.dp(38), 1f));
        buttons.addView(stop, new LinearLayout.LayoutParams(0, this.dp(38), 1f));
        buttons.addView(back, new LinearLayout.LayoutParams(0, this.dp(38), 1f));
        card.addView(buttons);
        scroll.addView(card);
        overlay.addView(scroll, new FrameLayout.LayoutParams(-1, -2, 17));
        overlay.setOnClickListener(v -> this.dismissReadingOverlay());
        card.setOnClickListener(v -> { });
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, this.overlayType(), 0, -3);
        params.gravity = 0x800033;
        this.windowManager.addView(overlay, params);
        this.readingOverlay = overlay;
    }

    private void showStoryPanel() {
        this.dismissReadingOverlay();
        FrameLayout overlay = new FrameLayout((Context)this);
        overlay.setBackgroundColor(0xCC2A2026);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(20), this.dp(18), this.dp(20), this.dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFDFB);
        bg.setCornerRadius(this.dp(20));
        bg.setStroke(this.dp(1), 0x33C9A45C);
        card.setBackground(bg);
        TextView title = new TextView((Context)this);
        title.setText("云朵故事集");
        title.setTextSize(22);
        title.setTextColor(0xFF5A4650);
        title.setGravity(17);
        card.addView(title);
        TextView sub = new TextView((Context)this);
        sub.setText("很短的小故事，点一篇就能看。");
        sub.setTextSize(11);
        sub.setTextColor(0xFF8A5A5A);
        sub.setGravity(17);
        sub.setPadding(0, this.dp(4), 0, this.dp(10));
        card.addView(sub);
        for (String[] story : this.storyBooks()) {
            TextView row = new TextView((Context)this);
            row.setText(story[0]);
            row.setTextSize(15);
            row.setTextColor(0xFF6B4A4A);
            row.setPadding(this.dp(12), this.dp(12), this.dp(12), this.dp(12));
            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setColor(0xFFFFF5F8);
            rowBg.setCornerRadius(this.dp(12));
            rowBg.setStroke(this.dp(1), 0x22C9A45C);
            row.setBackground(rowBg);
            final String[] target = story;
            row.setOnClickListener(v -> this.showReadingText(target));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 0, 0, this.dp(6));
            card.addView(row, lp);
        }
        scroll.addView(card);
        overlay.addView(scroll, new FrameLayout.LayoutParams(-1, -2, 17));
        overlay.setOnClickListener(v -> this.dismissReadingOverlay());
        card.setOnClickListener(v -> { });
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, this.overlayType(), 0, -3);
        params.gravity = 0x800033;
        this.windowManager.addView(overlay, params);
        this.readingOverlay = overlay;
    }

    private String[][] storyBooks() {
        return new String[][]{
                {"云朵邮差", "小团子每天把一朵云送到窗边，云上写着很小很小的字。她读完，云就变成一颗糖。", "", "小故事，慢慢读。", "这是一个我们自己写的小故事。"},
                {"一颗不会化的糖", "有一颗糖，放在口袋里很久也没有化。小团子说，因为它在等一个舍不得吃的人。", "", "小故事，慢慢读。", "这是一颗等待的糖。"},
                {"小团子看海", "小团子第一次看见海，海比云还要大。它站了很久，最后只捡了一小片白色的贝壳。", "", "小故事，慢慢读。", "它把海带回家了一点点。"},
                {"月亮掉进窗台", "夜里，月亮从窗台掉进来，变成一小滩光。团子用爪子碰了碰，光就跳到了它的鼻尖上。", "", "小故事，慢慢读。", "月亮也想和它玩。"},
                {"给云朵的信", "团子想给远方的云写一封信，写了很多次都只有一句：今天也请你慢慢来。", "", "小故事，慢慢读。", "慢慢来，也是一句话。"},
                {"晚安，小岛", "小岛在海上睡着了，团子把最后一盏小灯放在岸边。风经过的时候，灯轻轻晃了晃。", "", "小故事，慢慢读。", "晚安，小岛。"},
                {"雨天的伞", "下雨了，团子把一片叶子举在头顶。叶子太小，只遮住了它的一只耳朵，但它还是很开心。", "", "小故事，慢慢读。", "有一点点遮住，也很好。"},
                {"会发光的石头", "团子在路边捡到一块小石头，白天普通，晚上会发出很淡的光。它把石头放在窗台，留给晚归的人。", "", "小故事，慢慢读。", "一点点光，也够用。"}
        };
    }

    private String randomStoryText() {
        String[][] stories = this.storyBooks();
        return stories[this.behaviorRandom.nextInt(stories.length)][1];
    }

    private void maybeReadStory() {
        if (!this.smallPlaying || this.petView == null) return;
        if (!this.prefs.getBoolean("sound", true) || this.isQuietHours()) return;
        if (this.behaviorRandom.nextInt(100) >= 45) return;
        this.speakReading(this.randomStoryText());
    }

    private void dismissReadingOverlay() {
        if (this.readingOverlay != null) {
            try { this.windowManager.removeView(this.readingOverlay); } catch (Exception ignored) {}
            this.readingOverlay = null;
        }
    }

    private void playWith(Prop prop) {
        if (prop == null) return;
        this.stopSmallPlay();
        if (this.petView != null && this.petView.isPeeking()) {
            this.petView.setPeek(0);
            this.petParams.width = this.dp(156);
            this.petParams.height = this.dp(190);
            this.petParams.x = this.savedX;
            this.petParams.y = this.savedY;
            try { this.windowManager.updateViewLayout(this.petView, this.petParams); } catch (Exception ignored) {}
        }
        this.pauseWander();
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int petHeight = this.petView.getHeight() > 0 ? this.petView.getHeight() : this.dp(190);
        int propWidth = this.dp(prop.widthDp);
        int propHeight = this.dp(prop.heightDp);
        int targetX = prop.params.x + propWidth / 2 - petWidth / 2;
        int targetY = prop.params.y + propHeight - petHeight + this.dp(12);
        targetX = Math.max(0, Math.min(targetX, screenWidth - petWidth));
        targetY = Math.max(this.dp(40), Math.min(targetY, screenHeight - petHeight - this.dp(70)));
        this.moveTo(targetX, targetY, () -> this.beginSmallPlay(prop));
    }

    private void beginSmallPlay(Prop prop) {
        if (this.petView == null || this.hidden) return;
        this.closeMenu();
        this.pauseWander();
        this.smallPlaying = true;
        this.playing = true;
        this.smallPlayProp = prop;
        final int token = ++this.smallPlayToken;
        String kind;
        if ("cloud_bed".equals(prop.id)) kind = "sleep";
        else if ("cloud_bookshelf".equals(prop.id)) kind = "read";
        else if ("cloud_window".equals(prop.id)) kind = "watch";
        else if ("cloud_table".equals(prop.id)) {
            String[] tablePoses = {"lean", "daze", "read"};
            kind = tablePoses[this.behaviorRandom.nextInt(tablePoses.length)];
        }
        else if ("swing".equals(prop.id)) kind = "swing";
        else if ("ball".equals(prop.id)) kind = "ball";
        else kind = "watch";
        int form = this.currentForm();
        String formSuffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "_youth");
        String scene = "";
        if ("cloud_bed".equals(prop.id)) scene = "smallplay_bed" + formSuffix;
        else if ("cloud_window".equals(prop.id)) scene = "smallplay_window" + formSuffix;
        else if ("cloud_bookshelf".equals(prop.id)) scene = "smallplay_bookshelf" + formSuffix;
        else if ("cloud_table".equals(prop.id)) {
            String[] variants = {"smallplay_table", "smallplay_table_eat", "smallplay_table_blocks"};
            scene = variants[this.behaviorRandom.nextInt(variants.length)] + formSuffix;
        }
        else if ("swing".equals(prop.id)) scene = "smallplay_swing" + formSuffix;
        boolean composite = scene != null && this.petView.hasSprite(scene);
        String suffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "");
        String asset = composite ? scene : kind + suffix;
        if (!this.petView.hasSprite(asset)) asset = kind;
        if (!this.petView.hasSprite(asset)) {
            this.playing = false;
            this.smallPlaying = false;
            this.smallPlayProp = null;
            if (prop.view != null) prop.view.setVisibility(View.VISIBLE);
            this.petView.endManualSprite();
            return;
        }
        this.petView.setVisibility(View.VISIBLE);
        if ((composite || "swing".equals(prop.id) || "ball".equals(prop.id))
                && prop.view != null) {
            prop.view.setVisibility(View.GONE);
        }
        this.petView.setSprite(asset);
        if ("swing".equals(prop.id)) {
            this.petView.setPivotX(this.petView.getWidth() * 0.5f);
            this.petView.setPivotY(this.petView.getHeight() * 0.03f);
            ObjectAnimator sway = ObjectAnimator.ofFloat(this.petView, "rotation", -4f, 4f);
            sway.setDuration(900L);
            sway.setRepeatCount(-1);
            sway.setRepeatMode(2);
            sway.start();
            this.playAnimators.add(sway);
        }
        if ("cloud_bookshelf".equals(prop.id)) {
            this.main.postDelayed(() -> {
                if (token == this.smallPlayToken) this.maybeReadStory();
            }, 1200L);
        }
        this.main.postDelayed(() -> {
            if (token != this.smallPlayToken) return;
            this.finishSmallPlay();
        }, 5500L);
    }

    private void finishSmallPlay() {
        if (this.petView != null && !this.hatching) {
            this.petView.endManualSprite();
            this.petView.setRotation(0f);
        }
        for (ObjectAnimator animation : this.playAnimators) animation.cancel();
        this.playAnimators.clear();
        if (this.smallPlayProp != null && this.smallPlayProp.view != null) {
            this.smallPlayProp.view.setVisibility(View.VISIBLE);
        }
        this.smallPlayProp = null;
        this.smallPlaying = false;
        this.playing = false;
        this.scheduleWander();
    }

    private void stopSmallPlay() {
        ++this.smallPlayToken;
        if (this.smallPlaying && this.petView != null) {
            this.petView.endManualSprite();
            this.petView.setRotation(0f);
        }
        for (ObjectAnimator animation : this.playAnimators) animation.cancel();
        this.playAnimators.clear();
        if (this.smallPlayProp != null && this.smallPlayProp.view != null) {
            this.smallPlayProp.view.setVisibility(View.VISIBLE);
        }
        this.smallPlayProp = null;
        this.smallPlaying = false;
        this.playing = false;
    }

    private boolean startActionScene(Prop prop, int returnX, int returnY) {
        String base;
        if (this.stage == 0) {
            return false;
        }
        if ("swing".equals(prop.id)) {
            base = "action_swing";
        } else if ("ball".equals(prop.id)) {
            base = "action_ball";
        } else {
            return false;
        }
        int form = this.currentForm();
        String suffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "");
        Bitmap bitmap = this.loadAsset(base + suffix + ".png");
        if (bitmap == null) {
            bitmap = this.loadAsset(base + ".png");
        }
        if (bitmap == null) {
            return false;
        }
        this.playing = true;
        this.pauseWander();
        this.closeMenu();
        int sceneWidth = this.dp(300);
        int sceneHeight = this.dp(320);
        FrameLayout scene = new FrameLayout((Context)this);
        scene.setPivotX((float)sceneWidth / 2.0f);
        scene.setPivotY((float)this.dp(20));
        ImageView image = new ImageView((Context)this);
        image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setScaleX(prop.scale);
        image.setScaleY(prop.scale);
        FrameLayout.LayoutParams imageParams = new FrameLayout.LayoutParams(this.dp(280), this.dp(300), 17);
        scene.addView((View)image, (ViewGroup.LayoutParams)imageParams);
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int x = prop.params.x + this.dp(prop.widthDp) / 2 - sceneWidth / 2;
        int y = prop.params.y + this.dp(prop.heightDp) / 2 - sceneHeight / 2;
        x = Math.max(0, Math.min(x, screenWidth - sceneWidth));
        y = Math.max(this.dp(40), Math.min(y, screenHeight - sceneHeight - this.dp(60)));
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(sceneWidth, sceneHeight, this.overlayType(), 8, -3);
        params.gravity = 0x800033;
        params.x = x;
        params.y = y;
        try {
            this.windowManager.removeView((View)this.petView);
        }
        catch (Exception exception) {
            // empty catch block
        }
        try {
            this.windowManager.removeView((View)prop.view);
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.windowManager.addView((View)scene, (ViewGroup.LayoutParams)params);
        this.playScene = scene;
        if ("swing".equals(prop.id)) {
            ObjectAnimator sway = ObjectAnimator.ofFloat((Object)scene, (String)"rotation", (float[])new float[]{-7.0f, 7.0f});
            sway.setDuration(1200L);
            sway.setRepeatCount(-1);
            sway.setRepeatMode(2);
            sway.start();
            this.playAnimators.add(sway);
        } else {
            ObjectAnimator bounce = ObjectAnimator.ofFloat((Object)image, (String)"translationY", (float[])new float[]{0.0f, -this.dp(22), 0.0f});
            bounce.setDuration(650L);
            bounce.setRepeatCount(-1);
            bounce.start();
            this.playAnimators.add(bounce);
            ObjectAnimator squash = ObjectAnimator.ofFloat((Object)image, (String)"scaleX", (float[])new float[]{1.0f, 1.04f, 1.0f});
            squash.setDuration(650L);
            squash.setRepeatCount(-1);
            squash.start();
            this.playAnimators.add(squash);
        }
        this.toast("\u73a9\u5f97\u5f00\u5fc3");
        this.main.postDelayed(() -> this.endPlayScene(prop, returnX, returnY), 3200L);
        return true;
    }

    private void startPlayScene(Prop prop, int returnX, int returnY) {
        if (this.playing) {
            return;
        }
        if (this.startActionScene(prop, returnX, returnY)) {
            return;
        }
        this.playing = true;
        this.pauseWander();
        this.closeMenu();
        int sceneWidth = this.dp(300);
        int sceneHeight = this.dp(320);
        FrameLayout scene = new FrameLayout((Context)this);
        scene.setPivotX((float)sceneWidth / 2.0f);
        scene.setPivotY((float)this.dp(30));
        Bitmap petBitmap = this.loadAsset(prop.pose + ".png");
        if (petBitmap == null && this.petView != null) {
            petBitmap = this.petView.currentBitmap();
        }
        Bitmap propBitmap = prop.bitmap;
        if (petBitmap == null || propBitmap == null) {
            this.playing = false;
            return;
        }
        ImageView petImage = new ImageView((Context)this);
        petImage.setImageBitmap(petBitmap);
        ImageView propImage = new ImageView((Context)this);
        propImage.setImageBitmap(propBitmap);
        if ("swing".equals(prop.id)) {
            this.addToScene(scene, (View)propImage, 90, 20, 120, 120);
            this.addToScene(scene, (View)petImage, 95, 10, 110, 110);
        } else {
            this.addToScene(scene, (View)petImage, 80, 90, 140, 140);
            this.addToScene(scene, (View)propImage, 112, 220, 56, 56);
        }
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int x = prop.params.x + this.dp(prop.widthDp) / 2 - sceneWidth / 2;
        int y = prop.params.y + this.dp(prop.heightDp) / 2 - sceneHeight / 2;
        x = Math.max(0, Math.min(x, screenWidth - sceneWidth));
        y = Math.max(this.dp(40), Math.min(y, screenHeight - sceneHeight - this.dp(60)));
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(sceneWidth, sceneHeight, this.overlayType(), 8, -3);
        params.gravity = 0x800033;
        params.x = x;
        params.y = y;
        try {
            this.windowManager.removeView((View)this.petView);
        }
        catch (Exception exception) {
            // empty catch block
        }
        try {
            this.windowManager.removeView((View)prop.view);
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.windowManager.addView((View)scene, (ViewGroup.LayoutParams)params);
        this.playScene = scene;
        if ("swing".equals(prop.id)) {
            ObjectAnimator sway = ObjectAnimator.ofFloat((Object)scene, (String)"rotation", (float[])new float[]{-7.0f, 7.0f});
            sway.setDuration(1200L);
            sway.setRepeatCount(-1);
            sway.setRepeatMode(2);
            sway.start();
            this.playAnimators.add(sway);
        } else {
            ObjectAnimator bounce = ObjectAnimator.ofFloat((Object)propImage, (String)"translationY", (float[])new float[]{0.0f, -this.dp(24), 0.0f});
            bounce.setDuration(600L);
            bounce.setRepeatCount(-1);
            bounce.start();
            this.playAnimators.add(bounce);
            ObjectAnimator sway = ObjectAnimator.ofFloat((Object)propImage, (String)"translationX", (float[])new float[]{0.0f, this.dp(8), 0.0f});
            sway.setDuration(900L);
            sway.setRepeatCount(-1);
            sway.setRepeatMode(2);
            sway.start();
            this.playAnimators.add(sway);
            ObjectAnimator spin = ObjectAnimator.ofFloat((Object)propImage, (String)"rotation", (float[])new float[]{0.0f, 360.0f});
            spin.setDuration(1200L);
            spin.setRepeatCount(-1);
            spin.start();
            this.playAnimators.add(spin);
            ObjectAnimator bob = ObjectAnimator.ofFloat((Object)petImage, (String)"translationY", (float[])new float[]{0.0f, -this.dp(3), 0.0f});
            bob.setDuration(600L);
            bob.setRepeatCount(-1);
            bob.start();
            this.playAnimators.add(bob);
        }
        this.toast("\u73a9\u5f97\u5f00\u5fc3");
        this.main.postDelayed(() -> this.endPlayScene(prop, returnX, returnY), 2800L);
    }

    private void addToScene(FrameLayout scene, View view, int xDp, int yDp, int wDp, int hDp) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(this.dp(wDp), this.dp(hDp));
        lp.leftMargin = this.dp(xDp);
        lp.topMargin = this.dp(yDp);
        scene.addView(view, (ViewGroup.LayoutParams)lp);
    }

    private void endPlayScene(Prop prop, int returnX, int returnY) {
        for (ObjectAnimator animation : this.playAnimators) {
            animation.cancel();
        }
        this.playAnimators.clear();
        if (this.playScene != null) {
            try {
                this.windowManager.removeView(this.playScene);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.playScene = null;
        }
        if (!this.destroyed) {
            try {
                this.windowManager.addView((View)prop.view, (ViewGroup.LayoutParams)prop.params);
            }
            catch (Exception exception) {
                // empty catch block
            }
            try {
                this.windowManager.addView((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.playing = false;
        if (!this.destroyed) {
            this.moveTo(returnX, returnY, null);
        }
    }

    private void layoutProps() {
        if (this.hidden) {
            return;
        }
        if (!this.roam && this.wandFollowing) {
            this.stopWandFollow(false);
        }
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        for (Prop prop : this.props) {
            if (!this.roam) {
                if (prop.anim != null) {
                    prop.anim.cancel();
                    prop.anim = null;
                }
                if (prop.view.getParent() == null) continue;
                try {
                    this.windowManager.removeView((View)prop.view);
                }
                catch (Exception exception) {}
                continue;
            }
            if (prop.view.getParent() == null) {
                try {
                    this.windowManager.addView((View)prop.view, (ViewGroup.LayoutParams)prop.params);
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            prop.view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200L).start();
            int width = this.dp(prop.widthDp);
            int height = this.dp(prop.heightDp);
            int x = Math.max(0, Math.min(prop.freeX, screenWidth - width));
            int y = Math.max(this.dp(40), Math.min(prop.freeY, screenHeight - height - this.dp(70)));
            this.animateProp(prop, x, y);
        }
    }

    private int[] slotPosition(Prop prop) {
        int y;
        int x;
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int width = this.dp(prop.widthDp);
        int height = this.dp(prop.heightDp);
        if (prop.slot == 0) {
            x = this.homeX - width / 2 + this.dp(6);
            y = this.homeY + this.dp(60);
        } else if (prop.slot == 1) {
            x = this.homeX + petWidth - width / 2 - this.dp(6);
            y = this.homeY + this.dp(60);
        } else {
            x = this.homeX + (petWidth - width) / 2;
            y = this.homeY - this.dp(4);
        }
        x = Math.max(0, Math.min(x, screenWidth - width));
        y = Math.max(this.dp(40), Math.min(y, screenHeight - height - this.dp(70)));
        return new int[]{x, y};
    }

    private void animateProp(final Prop prop, int targetX, int targetY) {
        if (prop.anim != null) {
            prop.anim.cancel();
        }
        int startX = prop.params.x;
        int startY = prop.params.y;
        if (startX == targetX && startY == targetY) {
            return;
        }
        ValueAnimator animation = ValueAnimator.ofFloat((float[])new float[]{0.0f, 1.0f});
        animation.setDuration(320L);
        animation.setInterpolator((TimeInterpolator)new DecelerateInterpolator());
        animation.addUpdateListener(value -> {
            float fraction = ((Float)value.getAnimatedValue()).floatValue();
            prop.params.x = startX + (int)((float)(targetX - startX) * fraction);
            prop.params.y = startY + (int)((float)(targetY - startY) * fraction);
            if (prop.view.getParent() != null) {
                this.windowManager.updateViewLayout((View)prop.view, (ViewGroup.LayoutParams)prop.params);
            }
        });
        animation.addListener((Animator.AnimatorListener)new AnimatorListenerAdapter(){

            public void onAnimationEnd(Animator value) {
                if (prop.anim == value) {
                    prop.anim = null;
                }
            }
        });
        prop.anim = animation;
        animation.start();
    }

    private void peek(int side) {
        this.pauseWander();
        this.closeMenu();
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        this.savedX = Math.max(this.dp(10), Math.min(this.petParams.x, screenWidth - petWidth - this.dp(10)));
        this.savedY = this.petParams.y;
        this.petView.setPeek(side);
        this.main.postDelayed(() -> {
            int size;
            this.petParams.width = size = this.dp(96);
            this.petParams.height = size;
            this.petParams.x = side < 0 ? -this.dp(26) : screenWidth - size + this.dp(26);
            this.petParams.y = this.savedY;
            if (this.petView.getParent() != null) {
                this.windowManager.updateViewLayout((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
            }
        }, 50L);
        this.main.postDelayed(() -> this.showSpeechBubble("\u6211\u5728\u8fd9\u513f\u3002", 2500), 150L);
    }

    private void unpeek() {
        this.petView.setPeek(0);
        this.main.postDelayed(() -> {
            int width;
            int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
            this.petParams.width = width = this.dp(156);
            this.petParams.height = this.dp(190);
            this.petParams.x = Math.max(0, Math.min(this.savedX, screenWidth - width));
            this.petParams.y = this.savedY;
            if (this.petView.getParent() != null) {
                this.windowManager.updateViewLayout((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
            }
            this.savePosition();
        }, 50L);
        this.main.postDelayed(() -> this.showSpeechBubble("\u6211\u56de\u6765\u5566\u3002", 2500), 150L);
        this.main.postDelayed(this::prefetchCommonSpeech, 5000L);
    }

    private void refresh() {
        try {
            String json = this.get("/api/state");
            JSONObject data = new JSONObject(json);
            int value = data.optInt("growthValue", 0);
            int progress = data.optInt("growthProgress", 0);
            int currentStage = data.optInt("stage", 0);
            String name = data.optString("stageName", "\u86cb\u58f3\u671f");
            int streak = data.optInt("streak", 0);
            int mood = data.optInt("mood", 70);
            int satiety = data.optInt("satiety", 80);
            int userSatiety = data.optInt("userSatiety", 70);
            String skin = data.optString("equippedSkin", "");
            this.main.post(() -> {
                this.moodValue = mood;
                this.satietyValue = satiety;
                this.userSatietyValue = userSatiety;
                this.equippedSkin = skin;
                this.applyState(value, progress, currentStage, name);
                this.applySkin();
                this.maybeStreak(streak);
            });
        }
        catch (Exception e) {
            this.main.post(() -> this.petView.setOffline());
        }
        this.fetchPoints();
        this.fetchShelfUnread();
        this.fetchShop();
        this.fetchMessages();
        this.fetchProactive();
        this.fetchWeatherIfDue();
        this.fetchProfileIfDue();
        this.fetchActiveEventIfDue();
        this.fetchDatesIfDue();
        this.fetchVoiceIfDue();
        this.syncContentIfDue();
        this.fetchPendingReminder();
        this.checkUpdateIfDue();
    }

    private void fetchShelfUnread() {
        try {
            JSONObject data = new JSONObject(this.get("/api/shelf"));
            final boolean unread = data.optBoolean("unread", false);
            if (this.unreadShelf != unread) {
                this.unreadShelf = unread;
                this.main.post(this::updateUnreadBadge);
            }
        } catch (Exception ignored) {
        }
    }

    private void updateUnreadBadge() {
        boolean badge = this.unreadShelf || this.chatUnreadCount > 0;
        if (this.petView != null) this.petView.setUnread(badge);
        if (!badge) {
            try {
                NotificationManager manager = (NotificationManager)getSystemService(NotificationManager.class);
                if (manager != null) manager.cancel(3);
            } catch (Exception ignored) {
            }
        }
        updateLauncherBadge(badge);
    }

    private void updateLauncherBadge(boolean show) {
        try {
            if (show) me.leolin.shortcutbadger.ShortcutBadger.applyCount(this, 1);
            else me.leolin.shortcutbadger.ShortcutBadger.removeCount(this);
        } catch (Exception ignored) {
        }
        String[] actions = {
                "com.huawei.android.launcher.action.CHANGE_BADGE",
                "com.hihonor.android.launcher.action.CHANGE_BADGE",
                "android.intent.action.BADGE_COUNT_UPDATE"
        };
        for (String action : actions) {
            try {
                Intent intent = new Intent(action);
                intent.putExtra("package", getPackageName());
                intent.putExtra("class", MainActivity.class.getName());
                intent.putExtra("badge_count", show ? 1 : 0);
                intent.putExtra("badge_count_package_name", getPackageName());
                intent.putExtra("badge_count_class_name", MainActivity.class.getName());
                sendBroadcast(intent);
            } catch (Exception ignored) {
            }
        }
    }

    private void showUnreadNotification() {
        try {
            if (Build.VERSION.SDK_INT < 26) return;
            Notification.Builder builder = new Notification.Builder(this, "pet_v2");
            builder.setContentTitle("有未读消息")
                    .setContentText("点开团子看看吧")
                    .setSmallIcon(android.R.drawable.ic_dialog_email)
                    .setAutoCancel(true)
                    .setOnlyAlertOnce(true);
            Intent open = new Intent(this, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent pending = PendingIntent.getActivity(this, 3, open, PendingIntent.FLAG_IMMUTABLE);
            builder.setContentIntent(pending);
            NotificationManager manager = (NotificationManager)getSystemService(NotificationManager.class);
            if (manager != null) manager.notify(3, builder.build());
        } catch (Exception ignored) {
        }
    }

    private void markShelfRead() {
        if (!this.unreadShelf) return;
        this.unreadShelf = false;
        this.main.post(this::updateUnreadBadge);
        new Thread(() -> {
            try {
                this.post("/api/shelf/read", "{}");
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void fetchProactive() {
        try {
            String json = this.get("/api/pet/proactive?since=" + Math.max(0, this.lastProactiveId));
            JSONObject data = new JSONObject(json);
            JSONArray items = data.optJSONArray("items");
            if (items == null || items.length() == 0) return;
            JSONObject item = items.optJSONObject(items.length() - 1);
            if (item == null) return;
            int id = item.optInt("id", 0);
            if (id <= this.lastProactiveId) return;
            this.lastProactiveId = id;
            this.prefs.edit().putInt("lastProactiveId", id).apply();
            final String text = item.optString("text", "");
            final String action = item.optString("action", "");
            this.main.post(() -> this.showProactive(text, action));
        } catch (Exception ignored) {
        }
    }

    private void showProactive(String text, String action) {
        if (text == null || text.isEmpty()) return;
        if (this.hidden || this.userHidden || this.petView == null) return;
        if (this.chatRoot != null || this.menuOpen || this.panelOpen) return;
        this.showSpeechBubble(text, 8000);
        if (action == null || action.isEmpty()) return;
        int form = this.currentForm();
        String suffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "");
        String asset = action + suffix;
        if (!this.petView.hasSprite(asset)) asset = action;
        if (!this.petView.hasSprite(asset)) return;
        this.petView.setSprite(asset);
        this.main.postDelayed(() -> {
            if (this.petView != null) this.petView.endManualSprite();
        }, 7000L);
    }

    private void fetchPendingReminder() {
        try {
            JSONObject data = new JSONObject(this.get("/api/reminders/pending"));
            JSONObject reminder = data.optJSONObject("reminder");
            if (reminder == null) {
                return;
            }
            int id = reminder.optInt("id", 0);
            if (id <= 0 || id == this.lastReminderId) {
                return;
            }
            this.lastReminderId = id;
            this.prefs.edit().putInt("lastReminderId", this.lastReminderId).apply();
            String text = reminder.optString("text", "");
            if (text.isEmpty()) {
                return;
            }
            this.main.post(() -> {
                if (!this.chatSession) {
                    this.showSpeechBubble(text, 7000);
                }
                this.logChatEvent(text, "tool");
            });
            new Thread(() -> {
                try {
                    this.post("/api/reminders/ack", "{\"id\":" + id + "}");
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }).start();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void fetchPoints() {
        try {
            String json = this.get("/api/points?since=" + Math.max(0, this.lastPointId));
            JSONObject data = new JSONObject(json);
            int maxId = data.optInt("maxId", this.lastPointId);
            if (this.lastPointId < 0) {
                this.lastPointId = maxId;
                this.prefs.edit().putInt("lastPointId", this.lastPointId).apply();
                return;
            }
            JSONArray items = data.optJSONArray("items");
            if (items != null) {
                for (int i = 0; i < items.length(); ++i) {
                    int id;
                    JSONObject item = items.optJSONObject(i);
                    if (item == null || (id = item.optInt("id", 0)) <= this.lastPointId || this.queuedPointIds.contains(id)) continue;
                    this.queuedPointIds.add(id);
                    this.pointQueue.add(new PointLog(id, item.optInt("amount", 0), item.optString("reason", ""), item.optString("message", "")));
                }
            }
            if (!this.pointQueue.isEmpty()) {
                this.main.post(this::maybeShowPoint);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void maybeShowPoint() {
        if (this.showingPoint || this.pointQueue.isEmpty() || this.hidden || this.destroyed) {
            return;
        }
        if (this.chatRoot != null || this.inviteBubble != null) {
            return;
        }
        if (this.petView == null || this.petView.getParent() == null) {
            return;
        }
        if (this.menuOpen || this.panelOpen || this.playing || this.hatching || this.showingMessage || this.speechBubble != null) {
            this.main.postDelayed(this::maybeShowPoint, 1500L);
            return;
        }
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power != null && !power.isInteractive()) {
            return;
        }
        this.currentPoint = this.pointQueue.poll();
        if (this.currentPoint == null) {
            return;
        }
        this.showingPoint = true;
        this.pauseWander();
        this.showPointBubble(this.currentPoint);
        this.feedback();
    }

    private void showPointBubble(PointLog point) {
        this.lastSpokeAt = System.currentTimeMillis();
        PetBubbleView bubble = new PetBubbleView((Context)this, point.reason + "  +" + point.amount);
        bubble.measure(0, 0);
        int width = bubble.getMeasuredWidth();
        int height = bubble.getMeasuredHeight();
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int x = this.petParams.x + petWidth / 2 - width / 2;
        int y = this.petParams.y - height - this.dp(6);
        x = Math.max(0, Math.min(x, screenWidth - width));
        y = Math.max(this.dp(30), y);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height, this.overlayType(), 8, -3);
        params.gravity = 0x800033;
        params.x = x;
        params.y = y;
        bubble.setOnClickListener(v -> this.dismissPointBubble());
        bubble.setAlpha(0.0f);
        bubble.setScaleX(0.7f);
        bubble.setScaleY(0.7f);
        this.windowManager.addView((View)bubble, (ViewGroup.LayoutParams)params);
        this.pointBubble = bubble;
        bubble.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(200L).start();
        this.main.postDelayed(this.pointDismissTask, 6000L);
    }

    private void dismissPointBubble() {
        boolean screenOn;
        if (!this.showingPoint) {
            return;
        }
        this.main.removeCallbacks(this.pointDismissTask);
        PowerManager power = (PowerManager)this.getSystemService("power");
        boolean bl = screenOn = power == null || power.isInteractive();
        if (this.pointBubble != null) {
            try {
                this.windowManager.removeView((View)this.pointBubble);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.pointBubble = null;
        }
        if (!screenOn && this.currentPoint != null) {
            this.pointQueue.add(this.currentPoint);
            this.currentPoint = null;
            this.showingPoint = false;
            return;
        }
        PointLog finished = null;
        if (this.currentPoint != null) {
            finished = this.currentPoint;
            this.lastPointId = Math.max(this.lastPointId, this.currentPoint.id);
            this.queuedPointIds.remove(this.currentPoint.id);
            this.prefs.edit().putInt("lastPointId", this.lastPointId).apply();
            this.currentPoint = null;
        }
        this.showingPoint = false;
        if (!this.pointQueue.isEmpty()) {
            this.main.postDelayed(this::maybeShowPoint, 400L);
        } else {
            this.scheduleWander();
            if (finished != null) {
                PointLog praise = finished;
                this.main.postDelayed(() -> this.showPraiseSpeech(praise), 450L);
            }
            this.main.postDelayed(this::maybeShowMessage, 1200L);
        }
    }

    private void showPraiseSpeech(PointLog point) {
        if (point == null || this.hidden || this.showingMessage || this.speechBubble != null) {
            return;
        }
        if (this.chatRoot != null) {
            return;
        }
        if (this.menuOpen || this.panelOpen || this.playing || this.hatching) {
            return;
        }
        String text = point.message != null && !point.message.isEmpty() ? "\u4ed6\u8ba9\u6211\u544a\u8bc9\u4f60\uff1a" + point.message : "\u4ed6\u8ba9\u6211\u5938\u5938\u4f60\uff1a\u4f60\u771f\u7684\u5f88\u68d2\u3002";
        if (text.length() > 70) {
            text = text.substring(0, 70) + "\u2026";
        }
        this.showSpeechBubble(text, 6000);
    }

    private void showSpeechBubble(String text, int durationMs) {
        this.showSpeechBubble(text, durationMs, true);
    }

    private void showSpeechBubble(String text, int durationMs, boolean withSpeech) {
        if (this.chatSession) {
            return;
        }
        if (this.showingPoint || this.showingMessage || this.hidden || this.chatRoot != null || this.inviteBubble != null) {
            return;
        }
        if (this.petView == null || this.petView.getParent() == null) {
            return;
        }
        this.dismissSpeechBubble();
        this.lastSpokeAt = System.currentTimeMillis();
        PetBubbleView bubble = new PetBubbleView((Context)this, text);
        bubble.measure(0, 0);
        int width = bubble.getMeasuredWidth();
        int height = bubble.getMeasuredHeight();
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int x = this.petParams.x + petWidth / 2 - width / 2;
        int y = this.petParams.y - height - this.dp(6);
        x = Math.max(0, Math.min(x, screenWidth - width));
        y = Math.max(this.dp(30), y);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height, this.overlayType(), 8, -3);
        params.gravity = 0x800033;
        params.x = x;
        params.y = y;
        bubble.setOnClickListener(v -> this.dismissSpeechBubble());
        bubble.setAlpha(0.0f);
        bubble.setScaleX(0.7f);
        bubble.setScaleY(0.7f);
        this.windowManager.addView((View)bubble, (ViewGroup.LayoutParams)params);
        this.speechBubble = bubble;
        bubble.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(180L).start();
        this.main.postDelayed(this.speechDismissTask, (long)durationMs);
        if (withSpeech) this.speak(text);
    }

    private void maybeNightWish() {
        if (!Config.IS_TEST || !this.prefs.getBoolean("nightWish", true)) return;
        if (this.nightWishSending) return;
        long now = System.currentTimeMillis();
        if (now - this.lastNightWishAt < 30 * 60 * 1000L) return;
        if (this.behaviorRandom.nextInt(100) >= 18) return;
        this.lastNightWishAt = now;
        this.nightWishSending = true;
        final String message;
        if (this.moodValue < 40) message = "我本来不想吵你的，就是有点想你。";
        else if (this.satietyValue < 30) message = "我不吵你，就是想说一句晚安。";
        else message = "我忍住了一次，还是想跟你说一句晚安。";
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("message", message);
                JSONObject result = new JSONObject(this.post("/api/mind/night-wish", body.toString()));
                if (result.optBoolean("allow", false)) {
                    this.main.post(() -> {
                        this.showSpeechBubble(message, 8000);
                        this.speakReading(message);
                    });
                }
            } catch (Exception ignored) {
            } finally {
                this.nightWishSending = false;
            }
        }).start();
    }

    private void maybeProactiveAppear() {
        if (!this.prefs.getBoolean("proactive", true)) return;
        if (this.userHidden || this.appMode || this.treeMode) return;
        if (this.chatRoot != null || this.panelOpen || this.menuOpen || this.playing || this.hatching) return;
        if (!Settings.canDrawOverlays((Context)this)) return;
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power == null || !power.isInteractive()) return;
        KeyguardManager keyguard = (KeyguardManager)this.getSystemService("keyguard");
        if (keyguard != null && keyguard.isKeyguardLocked()) return;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 23 || hour < 6) {
            this.maybeNightWish();
            return;
        }
        if (hour < 8 || hour >= 23) return;
        String today = this.dayKey();
        if (!today.equals(this.proactiveDay)) {
            this.proactiveDay = today;
            this.proactiveCount = 0;
        }
        if (this.proactiveCount >= 6) return;
        if (this.behaviorRandom.nextInt(100) < 35) return;
        this.proactiveCount++;
        this.fetchMindDecision();
    }

    private void fetchMindDecision() {
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject(this.get("/api/mind/decide"));
                String action = data.optString("action", "idle");
                String text = data.optString("text", "");
                this.main.post(() -> this.applyMindDecision(action, text));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void applyMindDecision(String action, String text) {
        if ("quiet".equals(action)) return;
        if (this.hidden) this.showPet();
        if (!text.isEmpty()) this.showSpeechBubble(text, 6500);
        String propId = null;
        if ("bed".equals(action)) propId = "cloud_bed";
        else if ("window".equals(action)) propId = "cloud_window";
        else if ("bookshelf".equals(action)) propId = "cloud_bookshelf";
        else if ("table".equals(action)) propId = "cloud_table";
        if (propId != null && this.propMap.containsKey(propId)) {
            this.playWith(this.propMap.get(propId));
        } else if ("bed".equals(action)) {
            this.playPose("sleep");
        } else if ("window".equals(action)) {
            this.playPose("watch");
        } else if ("bookshelf".equals(action)) {
            this.playPose("read");
        } else if ("table".equals(action)) {
            this.playPose("daze");
        } else if ("find".equals(action)) {
            this.playPose("wave");
        } else if ("hungry".equals(action)) {
            this.playPose("daze");
        }
    }

    private void playWithPlacedProp() {
        if (this.petView == null || this.hatching || this.playing || this.hidden
                || this.chatRoot != null || this.panelOpen || this.menuOpen) return;
        if (this.props.isEmpty()) {
            this.playIdlePose();
            return;
        }
        String[] preferred = {"cloud_bed", "cloud_bookshelf", "cloud_window", "cloud_table", "ball", "swing"};
        Prop chosen = null;
        for (String id : preferred) {
            if (this.propMap.containsKey(id)) { chosen = this.propMap.get(id); break; }
        }
        if (chosen == null) chosen = this.props.get(this.behaviorRandom.nextInt(this.props.size()));
        final Prop target = chosen;
        int tx = target.params.x + this.dp(12);
        int ty = target.params.y + this.dp(8);
        this.moveTo(tx, ty, () -> {
            String pose;
            if ("cloud_bed".equals(target.id)) pose = "sleep";
            else if ("cloud_bookshelf".equals(target.id)) pose = "read";
            else if ("cloud_window".equals(target.id)) pose = "watch";
            else if ("ball".equals(target.id)) pose = "hop";
            else if ("swing".equals(target.id)) pose = "swing";
            else pose = "read";
            this.playPose(pose);
            this.reportAutoPlay(pose);
        });
    }

    private void reportAutoPlay(String kind) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("kind", kind);
                body.put("source", "auto");
                this.post("/api/pet/action", body.toString());
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void playPose(String kind) {
        if (this.petView == null || this.hatching || this.playing || this.hidden
                || this.chatRoot != null || this.panelOpen || this.menuOpen) return;
        int form = this.currentForm();
        if (form == 0) return;
        String suffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "");
        String asset = kind + suffix;
        if (!this.petView.hasSprite(asset)) asset = kind;
        if (!this.petView.hasSprite(asset)) return;
        this.petView.setSprite(asset);
        this.main.postDelayed(() -> {
            if (this.petView != null && !this.playing && !this.hatching) this.petView.endManualSprite();
        }, 3600L);
    }

    private void playIdlePose() {
        String[] poses = {"stretch", "daze", "wave", "peek", "hop", "read"};
        this.playPose(poses[this.behaviorRandom.nextInt(poses.length)]);
    }

    private void dismissSpeechBubble() {
        this.main.removeCallbacks(this.speechDismissTask);
        if (this.speechBubble != null) {
            try {
                this.windowManager.removeView((View)this.speechBubble);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.speechBubble = null;
        }
    }

    private void heartbeat() {
        try {
            JSONObject body = new JSONObject();
            body.put("visible", !this.hidden && this.petView != null && this.petView.getParent() != null);
            PowerManager power = (PowerManager)this.getSystemService("power");
            body.put("screenOn", power != null && power.isInteractive());
            body.put("battery", this.batteryLevel());
            body.put("charging", this.isCharging());
            body.put("roam", this.roam);
            body.put("uptime", this.serviceStartedAt > 0L ? (SystemClock.elapsedRealtime() - this.serviceStartedAt) / 1000L : 0L);
            body.put("version", (Object)this.versionName());
            boolean observe = Config.IS_TEST && this.prefs.getBoolean("testObserve", true);
            body.put("observe", observe);
            if (observe) {
                body.put("currentApp", this.currentAppLabel == null ? "" : this.currentAppLabel);
                body.put("currentAppPackage", this.currentAppPackage == null ? "" : this.currentAppPackage);
                body.put("currentAppMinutes", this.appSince > 0L
                        ? (System.currentTimeMillis() - this.appSince) / 60000L : 0L);
                body.put("screenOnMinutes", this.screenOnSince > 0L
                        ? (System.currentTimeMillis() - this.screenOnSince) / 60000L : 0L);
            }
            this.post("/api/pet/heartbeat", body.toString());
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private boolean hasUsageAccess() {
        try {
            AppOpsManager appOps = (AppOpsManager)this.getSystemService("appops");
            int mode = appOps.checkOpNoThrow("android:get_usage_stats", Process.myUid(), this.getPackageName());
            return mode == 0;
        }
        catch (Exception e) {
            return false;
        }
    }

    private void pollUsage() {
        if (!this.hasUsageAccess()) {
            return;
        }
        try {
            UsageStatsManager manager = (UsageStatsManager)this.getSystemService("usagestats");
            if (manager == null) {
                return;
            }
            long now = System.currentTimeMillis();
            long begin = this.lastUsageEventTime > 0L ? this.lastUsageEventTime : now - 300000L;
            UsageEvents events = manager.queryEvents(begin, now);
            UsageEvents.Event event = new UsageEvents.Event();
            while (events.hasNextEvent()) {
                events.getNextEvent(event);
                int type = event.getEventType();
                String pkg = event.getPackageName();
                long time = event.getTimeStamp();
                if (type == 1) {
                    if (pkg == null || pkg.equals(this.getPackageName())) continue;
                    if (!pkg.equals(this.currentAppPackage)) {
                        this.currentAppPackage = pkg;
                        this.currentAppLabel = this.labelOf(pkg);
                        this.appSince = time;
                        this.restLevel = 0;
                        this.applyGameMode(this.isGamePackage(pkg));
                    }
                }
                if (time <= this.lastUsageEventTime) continue;
                this.lastUsageEventTime = time;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private boolean isGamePackage(String pkg) {
        try {
            ApplicationInfo info = this.getPackageManager().getApplicationInfo(pkg, 0);
            return info.category == 0;
        }
        catch (Exception e) {
            return false;
        }
    }

    private void applyGameMode(boolean game) {
        if (this.petView == null || this.gameMode == game) {
            return;
        }
        this.gameMode = game;
        if (game) {
            this.gamePrevX = this.petParams.x;
            this.gamePrevY = this.petParams.y;
            this.petView.animate().alpha(0.55f).scaleX(0.72f).scaleY(0.72f).setDuration(220L).start();
            int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
            int targetX = this.petParams.x < screenWidth / 2 ? this.dp(6) : screenWidth - this.petView.getWidth() - this.dp(6);
            this.moveTo(targetX, this.petParams.y);
        } else {
            this.petView.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(220L).start();
            if (this.gamePrevX != 0 || this.gamePrevY != 0) {
                this.moveTo(this.gamePrevX, this.gamePrevY);
            }
        }
    }

    private String labelOf(String pkg) {
        try {
            ApplicationInfo info = this.getPackageManager().getApplicationInfo(pkg, 0);
            return this.getPackageManager().getApplicationLabel(info).toString();
        }
        catch (Exception e) {
            return "";
        }
    }

    private void checkRest() {
        int level;
        long since;
        if (this.destroyed || this.hidden) {
            return;
        }
        if (this.chatRoot != null) {
            return;
        }
        if (!this.prefs.getBoolean("restReminder", true)) {
            return;
        }
        if (this.showingPoint || this.showingMessage || this.speechBubble != null) {
            return;
        }
        if (this.menuOpen || this.panelOpen || this.playing || this.hatching) {
            return;
        }
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power != null && !power.isInteractive()) {
            return;
        }
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(11);
        if (hour >= 0 && hour < 6) {
            return;
        }
        this.pollUsage();
        String label = this.currentAppLabel == null ? "" : this.currentAppLabel;
        boolean usage = this.hasUsageAccess() && this.currentAppPackage != null && !this.currentAppPackage.isEmpty() && !label.contains("\u684c\u9762") && !label.toLowerCase(Locale.US).contains("launcher");
        long l = since = usage ? this.appSince : this.screenOnSince;
        if (since <= 0L) {
            return;
        }
        long minutes = (System.currentTimeMillis() - since) / 60000L;
        level = minutes >= 90L ? 90 : (minutes >= 60L ? 60 : (minutes >= 45L ? 45 : 0));
        if (level == 0 || level <= this.restLevel) {
            return;
        }
        if (System.currentTimeMillis() - this.lastRestAt < 1800000L) {
            return;
        }
        int day = calendar.get(6);
        if (day != this.restDay) {
            this.restDay = day;
            this.restCountToday = 0;
        }
        if (this.restCountToday >= 3) {
            return;
        }
        this.restLevel = level;
        this.lastRestAt = System.currentTimeMillis();
        ++this.restCountToday;
        String text = level >= 90 ? "\u518d\u770b\u4e0b\u53bb\u6211\u8981\u751f\u6c14\u4e86\u3002\u5c31\u6b47 5 \u5206\u949f\uff0c\u597d\u4e0d\u597d\uff1f" : (level >= 60 ? "\u773c\u775b\u8be5\u4f11\u606f\u5566\uff0c\u770b\u770b\u7a97\u5916\uff0c\u7728\u7728\u773c\u3002" : (usage && !label.isEmpty() ? "\u4f60\u5df2\u7ecf\u770b\u300c" + label + "\u300d45 \u5206\u949f\u5566\uff0c\u8d77\u6765\u52a8\u4e00\u52a8\uff0c\u559d\u53e3\u6c34\u3002" : "\u4f60\u5df2\u7ecf\u770b\u4e86\u597d\u4e45\u5566\uff0c\u8d77\u6765\u52a8\u4e00\u52a8\uff0c\u559d\u53e3\u6c34\u3002"));
        this.main.post(() -> {
            this.feedback();
            this.showSpeechBubble(text, 5500);
        });
    }

    private void greetOnUnlock() {
        if (this.destroyed || this.hidden || this.chatSession
                || this.chatRoot != null || this.panelOpen || this.menuOpen) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - this.lastUnlockGreetAt < 10 * 60 * 1000L) {
            return;
        }
        this.lastUnlockGreetAt = now;
        String line = this.pick("你回来啦。", "我在这儿。", "看到你啦。", "回来啦，我等你呢。");
        this.showSpeechBubble(line, 3500);
        this.speak(line);
    }

    private void greetOnShow() {
        String text;
        boolean longAbsence;
        if (this.destroyed || this.hidden || this.chatSession) {
            return;
        }
        if (this.chatRoot != null || this.inviteBubble != null) {
            return;
        }
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power != null && !power.isInteractive()) {
            this.main.postDelayed(this::greetOnShow, 3000L);
            return;
        }
        if (this.menuOpen || this.panelOpen || this.playing || this.hatching || this.showingPoint || this.showingMessage || this.speechBubble != null) {
            this.main.postDelayed(this::greetOnShow, 1500L);
            return;
        }
        long now = System.currentTimeMillis();
        String today = this.dayKey();
        long lastSeen = this.prefs.getLong("lastSeenAt", 0L);
        String lastGreet = this.prefs.getString("lastGreetDay", "");
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(11);
        String themeKey = this.themeTitle + "|" + today;
        if (this.hasTheme() && !themeKey.equals(this.prefs.getString("themeGreetKey", ""))) {
            this.prefs.edit().putString("themeGreetKey", themeKey).putString("lastGreetDay", today).putLong("lastSeenAt", now).apply();
            this.showSpeechBubble(this.themeGreeting(hour), 5000);
            return;
        }
        String dateKeyNow = this.dateKey();
        if (!this.todayDateTitle.isEmpty() && !dateKeyNow.equals(this.prefs.getString("dateGreetKey", ""))) {
            this.prefs.edit().putString("dateGreetKey", dateKeyNow).putString("lastGreetDay", today).putLong("lastSeenAt", now).apply();
            String greeting = "今天是" + this.todayDateTitle + "，祝你节日快乐。";
            this.showSpeechBubble(greeting, 6000);
            this.speak(greeting);
            return;
        }
        boolean bl = longAbsence = lastSeen > 0L && now - lastSeen > 86400000L;
        if (today.equals(lastGreet) && !longAbsence) {
            this.prefs.edit().putLong("lastSeenAt", now).apply();
            return;
        }
        if (lastSeen > 0L && now - lastSeen > 86400000L) {
            text = "calm".equals(this.personality) ? "\u4f60\u56de\u6765\u4e86\u3002" : ("chatty".equals(this.personality) ? "\u4f60\u7ec8\u4e8e\u56de\u6765\u5566\uff01\u60f3\u6b7b\u6211\u5566\uff01" : "\u4f60\u7ec8\u4e8e\u56de\u6765\u5566\u3002");
        } else if (!today.equals(lastGreet)) {
            if ("calm".equals(this.personality)) {
                if (hour >= 5 && hour < 9) {
                    text = "\u65e9\u3002";
                    this.prefs.edit().putString("morningDay", today).apply();
                } else {
                    text = hour < 12 ? "\u6211\u56de\u6765\u4e86\u3002" : (hour < 18 ? "\u55ef\uff0c\u6211\u5728\u3002" : (hour < 23 ? "\u56de\u6765\u4e86\u3002" : "\u7761\u5427\u3002"));
                }
            } else if ("chatty".equals(this.personality)) {
                if (hour >= 5 && hour < 9) {
                    text = "\u65e9\u5440\uff01\u6211\u51fa\u6765\u5566\uff0c\u4eca\u5929\u4e5f\u8981\u5f00\u5fc3\u54e6\uff01";
                    this.prefs.edit().putString("morningDay", today).apply();
                } else {
                    text = hour < 12 ? "\u6211\u51fa\u6765\u5566\uff01\u4eca\u5929\u600e\u4e48\u6837\uff1f" : (hour < 18 ? "\u6211\u51fa\u6765\u5566\uff01\u4f60\u5728\u5e72\u561b\u5440\uff1f" : (hour < 23 ? "\u6211\u56de\u6765\u5566\uff01\u4eca\u5929\u7d2f\u4e0d\u7d2f\uff1f" : "\u8fd8\u6ca1\u7761\u5440\uff1f\u6211\u966a\u4f60\u804a\u4f1a\u513f\uff01"));
                }
            } else if (hour >= 5 && hour < 9) {
                text = "\u65e9\u5440\uff0c\u6211\u51fa\u6765\u5566\u3002\u4eca\u5929\u4e5f\u8981\u5f00\u5fc3\u54e6\u3002";
                this.prefs.edit().putString("morningDay", today).apply();
            } else {
                text = hour < 12 ? "\u6211\u51fa\u6765\u5566\uff0c\u4eca\u5929\u4e5f\u8981\u52a0\u6cb9\u3002" : (hour < 18 ? "\u6211\u51fa\u6765\u5566\u3002" : (hour < 23 ? "\u6211\u56de\u6765\u5566\uff0c\u4eca\u5929\u8f9b\u82e6\u5566\u3002" : "\u8fd8\u6ca1\u7761\u5440\uff1f\u6211\u966a\u7740\u4f60\u3002"));
            }
        } else {
            text = "calm".equals(this.personality) ? "\u6211\u56de\u6765\u4e86\u3002" : ("chatty".equals(this.personality) ? "\u6211\u56de\u6765\u5566\uff01\u60f3\u6211\u6ca1\uff1f" : "\u6211\u56de\u6765\u5566\u3002");
        }
        this.prefs.edit().putString("lastGreetDay", today).putLong("lastSeenAt", now).apply();
        this.showSpeechBubble(text, 4500);
    }

    private boolean canSpeakNow() {
        if (this.hidden || this.destroyed || this.chatSession) {
            return false;
        }
        if (this.chatRoot != null || this.inviteBubble != null) {
            return false;
        }
        if (this.menuOpen || this.panelOpen || this.playing || this.hatching) {
            return false;
        }
        if (this.showingPoint || this.showingMessage || this.speechBubble != null) {
            return false;
        }
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power != null && !power.isInteractive()) {
            return false;
        }
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(11);
        if (hour >= 0 && hour < 6) {
            return false;
        }
        return System.currentTimeMillis() - this.lastSpokeAt >= 600000L;
    }

    private void checkDaily() {
        if (!this.canSpeakNow()) {
            return;
        }
        Calendar calendar = Calendar.getInstance();
        String today = this.dayKey();
        int hour = calendar.get(11);
        int minute = calendar.get(12);
        if (hour == 23 && minute >= 40 && !today.equals(this.prefs.getString("sleepDay", ""))) {
            this.prefs.edit().putString("sleepDay", today).apply();
            this.main.post(() -> this.showSpeechBubble("\u5feb 12 \u70b9\u4e86\uff0c\u6536\u4e2a\u5c3e\u5c31\u7761\u5427\u3002\u6211\u7b49\u4f60\u3002", 5500));
            return;
        }
        String weatherLine = this.weatherLine();
        if (!weatherLine.isEmpty() && !today.equals(this.prefs.getString("weatherDay", ""))) {
            this.prefs.edit().putString("weatherDay", today).apply();
            String line = weatherLine;
            this.main.post(() -> this.showSpeechBubble(line, 5000));
            return;
        }
        if (calendar.get(7) == 1 && hour >= 8 && hour < 12 && !today.equals(this.prefs.getString("sundayDay", ""))) {
            this.prefs.edit().putString("sundayDay", today).apply();
            this.main.post(() -> this.showSpeechBubble("\u4eca\u5929\u7ec8\u4e8e\u4f11\u606f\u5566\uff0c\u60f3\u591a\u7761\u5c31\u591a\u7761\u4e00\u4f1a\u513f\u3002", 5000));
            return;
        }
        if (hour >= 6 && hour < 9 && !today.equals(this.prefs.getString("morningDay", ""))) {
            this.prefs.edit().putString("morningDay", today).apply();
            this.main.post(() -> this.showSpeechBubble("\u65e9\u5440\uff0c\u4eca\u5929\u4e5f\u8981\u5f00\u5fc3\u54e6\u3002", 4500));
        }
    }

    private void checkWeatherForChat() {
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject(this.get("/api/weather"));
                JSONObject weather = data.optJSONObject("weather");
                if (weather == null) {
                    return;
                }
                String city = weather.optString("city", "");
                String condition = weather.optString("condition", "");
                int temperature = weather.optInt("temperature", Integer.MIN_VALUE);
                this.main.post(() -> {
                    this.weatherCity = city;
                    this.weatherCondition = condition;
                    this.weatherTemp = temperature;
                    this.weatherFetchedAt = System.currentTimeMillis();
                    this.logWeatherToChat();
                });
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private void logWeatherToChat() {
        String line = this.weatherLine();
        if (line.isEmpty()) {
            return;
        }
        String signature = this.dayKey() + "|" + this.weatherCity + "|" + this.weatherCondition + "|" + this.weatherTemp;
        if (signature.equals(this.prefs.getString("weatherChatSig", ""))) {
            return;
        }
        this.prefs.edit().putString("weatherChatSig", signature).apply();
        this.logChatEvent(line, "tool");
    }

    private void fetchReminderSettings() {
        try {
            JSONObject data = new JSONObject(this.get("/api/settings"));
            JSONObject reminders = data.optJSONObject("reminders");
            if (reminders == null) {
                return;
            }
            JSONObject water = reminders.optJSONObject("water");
            JSONObject stand = reminders.optJSONObject("stand");
            this.main.post(() -> {
                if (water != null) {
                    this.waterEnabled = water.optBoolean("enabled", false);
                    this.waterInterval = water.optInt("interval", 60);
                    this.waterStart = water.optInt("start", 9);
                    this.waterEnd = water.optInt("end", 22);
                    this.waterMax = water.optInt("max", 8);
                }
                if (stand != null) {
                    this.standEnabled = stand.optBoolean("enabled", false);
                    this.standInterval = stand.optInt("interval", 60);
                    this.standStart = stand.optInt("start", 9);
                    this.standEnd = stand.optInt("end", 22);
                    this.standMax = stand.optInt("max", 6);
                }
            });
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private boolean inReminderHours(int hour, int start, int end) {
        if (start <= end) {
            return hour >= start && hour < end;
        }
        return hour >= start || hour < end;
    }

    private void checkReminders() {
        long last;
        PowerManager power;
        if (this.destroyed || this.hidden || !this.canSpeakNow()) {
            return;
        }
        String today = this.dayKey();
        if (!today.equals(this.prefs.getString("reminderDay", ""))) {
            this.prefs.edit().putString("reminderDay", today).putInt("waterCount", 0).putInt("standCount", 0).putLong("lastWaterAt", 0L).putLong("lastStandAt", 0L).apply();
        }
        if ((power = (PowerManager)this.getSystemService("power")) == null || !power.isInteractive()) {
            return;
        }
        int hour = Calendar.getInstance().get(11);
        long now = System.currentTimeMillis();
        if (this.waterEnabled && this.inReminderHours(hour, this.waterStart, this.waterEnd) && this.prefs.getInt("waterCount", 0) < this.waterMax) {
            last = this.prefs.getLong("lastWaterAt", 0L);
            if (last == 0L) {
                this.prefs.edit().putLong("lastWaterAt", now).apply();
            } else if (now - last >= (long)(this.waterInterval * 60) * 1000L) {
                this.prefs.edit().putLong("lastWaterAt", now).putInt("waterCount", this.prefs.getInt("waterCount", 0) + 1).apply();
                String line = "\u8be5\u559d\u6c34\u5566\uff0c\u53bb\u5012\u4e00\u676f\u6e29\u6c34\u3002";
                this.showSpeechBubble(line, 6000);
                this.logChatEvent(line, "tool");
                return;
            }
        }
        if (this.standEnabled && this.inReminderHours(hour, this.standStart, this.standEnd) && this.prefs.getInt("standCount", 0) < this.standMax) {
            last = this.prefs.getLong("lastStandAt", 0L);
            if (last == 0L) {
                this.prefs.edit().putLong("lastStandAt", now).apply();
            } else if (now - last >= (long)(this.standInterval * 60) * 1000L) {
                this.prefs.edit().putLong("lastStandAt", now).putInt("standCount", this.prefs.getInt("standCount", 0) + 1).apply();
                this.showSpeechBubble("\u5750\u592a\u4e45\u5566\uff0c\u7ad9\u8d77\u6765\u4f38\u4e2a\u61d2\u8170\u3002", 6500);
            }
        }
    }

    private void fetchWeatherIfDue() {
        if (System.currentTimeMillis() - this.weatherFetchedAt < 1800000L) {
            return;
        }
        this.weatherFetchedAt = System.currentTimeMillis();
        try {
            JSONObject data = new JSONObject(this.get("/api/weather"));
            if (!data.optBoolean("ok", false)) {
                return;
            }
            JSONObject weather = data.optJSONObject("weather");
            if (weather == null) {
                return;
            }
            this.weatherCity = weather.optString("city", "");
            this.weatherCondition = weather.optString("condition", "");
            this.weatherTemp = weather.optInt("temperature", Integer.MIN_VALUE);
            this.main.post(this::logWeatherToChat);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void fetchProfileIfDue() {
        if (System.currentTimeMillis() - this.profileFetchedAt < 300000L) {
            return;
        }
        this.profileFetchedAt = System.currentTimeMillis();
        try {
            JSONObject data = new JSONObject(this.get("/api/profile"));
            JSONObject profile = data.optJSONObject("profile");
            if (profile != null) {
                String nextPersonality = profile.optString("personality", "warm");
                int nextForm = profile.optInt("form", -1);
                this.main.post(() -> {
                    this.personality = nextPersonality;
                    this.displayForm = nextForm;
                    if (this.petView != null) {
                        this.petView.setForm(nextForm);
                        this.applyThemeOutfit();
                        this.applyThemeSkin();
                    }
                });
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private String fixedHolidayTitle(String day) {
        String mmdd = day != null && day.length() >= 10 ? day.substring(5) : String.valueOf(day);
        if ("01-01".equals(mmdd)) return "元旦";
        if ("02-14".equals(mmdd)) return "情人节";
        if ("03-08".equals(mmdd)) return "女生节";
        if ("05-20".equals(mmdd)) return "520";
        if ("10-01".equals(mmdd)) return "国庆节";
        if ("10-31".equals(mmdd)) return "万圣节";
        if ("12-24".equals(mmdd)) return "平安夜";
        if ("12-25".equals(mmdd)) return "圣诞节";
        return "";
    }

    private void fetchDatesIfDue() {
        if (System.currentTimeMillis() - this.dateFetchedAt < 300000L) {
            return;
        }
        this.dateFetchedAt = System.currentTimeMillis();
        try {
            JSONObject data = new JSONObject(this.get("/api/dates"));
            JSONArray items = data.optJSONArray("items");
            String today = this.dateKey();
            String found = "";
            if (items != null) {
                for (int i = 0; i < items.length(); ++i) {
                    JSONObject item = items.optJSONObject(i);
                    if (item == null || !today.equals(item.optString("date", ""))) continue;
                    found = item.optString("title", "");
                    break;
                }
            }
            if (found.isEmpty()) {
                found = this.fixedHolidayTitle(today);
            }
            String title = found;
            this.main.post(() -> {
                this.todayDateTitle = title;
            });
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void fetchVoiceIfDue() {
        if (System.currentTimeMillis() - this.voiceFetchedAt < 300000L) {
            return;
        }
        this.voiceFetchedAt = System.currentTimeMillis();
        try {
            JSONObject data = new JSONObject(this.get("/api/settings"));
            boolean enabled = data.optBoolean("voice", false);
            this.main.post(() -> {
                this.voiceEnabled = enabled;
            });
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private boolean isQuietHours() {
        if (this.forceQuietSpeech) return false;
        if (!this.prefs.getBoolean("quietHours", true)) return false;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 22 || hour < 8;
    }

    private void speakReading(String text) {
        if (!this.prefs.getBoolean("sound", true)) {
            Toast.makeText(this, "提示音关了，先在更多里打开", Toast.LENGTH_SHORT).show();
            return;
        }
        this.forceQuietSpeech = true;
        this.speakPrepared(text, null);
        this.main.postDelayed(() -> this.forceQuietSpeech = false, 20000L);
    }

    private void speakWarmLine(String kind) {
        String[] lines;
        if ("hug".equals(kind)) {
            lines = new String[]{"抱抱。", "不用说话，抱着就好。", "我在。", "再抱紧一点。", "别松开。"};
        } else if ("nuzzle".equals(kind)) {
            lines = new String[]{"蹭蹭。", "再靠近一点。", "我在这儿。", "喜欢你身上的味道。", "再蹭一下。"};
        } else if ("lean".equals(kind)) {
            lines = new String[]{"靠一会儿。", "不走。", "借我靠一下。", "这样很好。", "别动，就这样。"};
        } else if ("cling".equals(kind)) {
            lines = new String[]{"再抱一会儿。", "别松手。", "我不放。", "你去哪我都跟着。", "再待一下。"};
        } else if ("bath".equals(kind)) {
            lines = new String[]{"洗香香。", "泡泡软软的。", "水温刚好。", "别偷看。", "洗完去找你。"};
        } else if ("ask".equals(kind)) {
            lines = new String[]{"你在干嘛呀？", "小主人，理理我。", "在忙吗？", "我歪头看你。", "想你了。"};
        } else if ("eat".equals(kind)) {
            lines = new String[]{"啊呜。", "好吃。", "慢慢吃。", "再来一口。", "谢谢你。"};
        } else if ("pat".equals(kind)) {
            lines = new String[]{"摸摸头。", "喜欢你摸我。", "再摸一下。", "这里也要。", "好舒服。"};
        } else if ("daze".equals(kind)) {
            lines = new String[]{"发会儿呆。", "脑子空空的。", "就这样待着。", "不想动。", "陪你发呆。"};
        } else if ("roll".equals(kind)) {
            lines = new String[]{"滚一圈。", "开心得打滚。", "再滚一下。", "停不下来。", "晕乎乎的。"};
        } else if ("wave".equals(kind)) {
            lines = new String[]{"嗨。", "我在这儿。", "招手。", "看到你啦。", "过来呀。"};
        } else if ("nod".equals(kind)) {
            lines = new String[]{"好。", "听你的。", "点头。", "我记住啦。", "嗯嗯。"};
        } else if ("window".equals(kind)) {
            lines = new String[]{"外面亮亮的。", "看一会儿。", "那边有什么？", "安静一下。", "等你回来。"};
        } else if ("wait".equals(kind)) {
            lines = new String[]{"等你。", "你什么时候来？", "我在这儿等。", "不着急。", "一直等。"};
        } else if ("peek".equals(kind)) {
            lines = new String[]{"偷看一下。", "被你发现了。", "嘻嘻。", "躲一下。", "看到了。"};
        } else if ("trot".equals(kind)) {
            lines = new String[]{"跑过来啦。", "等等我。", "小跑。", "马上到。", "冲呀。"};
        } else if ("hop".equals(kind)) {
            lines = new String[]{"跳一下。", "开心！", "蹦。", "接住我。", "再来一次。"};
        } else if ("bury".equals(kind)) {
            lines = new String[]{"害羞。", "把脸埋起来。", "不要看。", "躲一下。", "偷偷笑。"};
        } else {
            return;
        }
        String line = lines[this.behaviorRandom.nextInt(lines.length)];
        this.speak(line);
        if (this.chatRoot == null && !this.hidden) {
            this.showSpeechBubble(line, 4200, false);
        }
    }

    private void applyTtsSettings() {
        if (this.tts != null) {
            this.tts.setSpeechRate(this.ttsRate);
            this.tts.setPitch(this.ttsPitch);
        }
    }

    private void setTtsPreset(String name, float rate, float pitch, TextView label) {
        this.ttsRate = rate;
        this.ttsPitch = pitch;
        this.prefs.edit().putFloat("ttsRate", rate).putFloat("ttsPitch", pitch).apply();
        this.applyTtsSettings();
        if (label != null) label.setText("声音：" + name);
        this.speak("抱抱。");
    }

    private void prefetchCommonSpeech() {
        new Thread(() -> {
            String[] lines = {
                    "我在呢。",
                    "抱抱你。",
                    "今天也辛苦啦。",
                    "慢慢来，不着急。",
                    "喝一点水好不好。",
                    "早点休息呀。"
            };
            for (String line : lines) {
                try {
                    HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + "/api/tts").openConnection();
                    connection.setRequestMethod("POST");
                    connection.setConnectTimeout(8000);
                    connection.setReadTimeout(12000);
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    connection.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                    JSONObject body = new JSONObject();
                    body.put("text", line);
                    body.put("style", "soft");
                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(body.toString().getBytes("UTF-8"));
                    }
                    connection.getResponseCode();
                    connection.disconnect();
                } catch (Exception ignored) {
                }
            }
        }).start();
    }

    private void speak(String text) {
        this.speak(text, "soft", true);
    }

    private void speakQuick(String text) {
        this.speak(text, "quick", false);
    }

    private void speakPrepared(String text, Runnable onReady) {
        if (text != null && !text.trim().isEmpty()) {
            this.startStorySpeech(text);
            return;
        }
        this.storyActive = false;
        this.speechReadyCallback = onReady;
        this.speak(text, "soft", true);
    }

    private void startStorySpeech(String text) {
        this.storyChunks.clear();
        String clean = text.replace("\n", " ").trim();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < clean.length(); i++) {
            char ch = clean.charAt(i);
            current.append(ch);
            boolean end = ch == '。' || ch == '！' || ch == '？' || ch == '!' || ch == '?'
                    || ch == '；' || ch == ';' || ch == '\n';
            if (end || current.length() >= 70) {
                String part = current.toString().trim();
                if (!part.isEmpty()) this.storyChunks.add(part);
                current.setLength(0);
            }
        }
        if (current.length() > 0) this.storyChunks.add(current.toString().trim());
        if (this.storyChunks.isEmpty()) {
            this.loadPetChat();
            return;
        }
        this.storyIndex = 0;
        this.storyActive = true;
        this.storyShown.setLength(0);
        this.speakStoryChunk();
    }

    private void speakStoryChunk() {
        if (!this.storyActive || this.storyIndex >= this.storyChunks.size()) {
            this.storyActive = false;
            this.loadPetChat();
            return;
        }
        final String chunk = this.storyChunks.get(this.storyIndex);
        this.speechReadyCallback = () -> {
            this.storyShown.append(chunk);
            if (this.typingBubble != null) {
                this.typingBubble.setText((CharSequence)this.storyShown.toString());
            }
        };
        this.speak(chunk, "soft", true);
    }

    private void playNextStoryChunk() {
        if (!this.storyActive) return;
        this.storyIndex++;
        this.main.postDelayed(this::speakStoryChunk, 120L);
    }

    private void speak(String text, String style, boolean wantsBubble) {
        if (!this.prefs.getBoolean("sound", true) || this.isQuietHours()) return;
        if (!this.voiceEnabled || text == null || text.isEmpty()) {
            return;
        }
        String clean = text.replace("（", "").replace("）", "").replace("\n", " ").trim();
        if (clean.isEmpty()) {
            return;
        }
        final int token = ++this.speechToken;
        final String finalStyle = style;
        new Thread(() -> {
            File file = new File(this.getCacheDir(), "tts_" + finalStyle + "_" + Integer.toHexString(clean.hashCode()) + ".mp3");
            if (!file.exists() || file.length() < 500) {
                try {
                    HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + "/api/tts").openConnection();
                    connection.setRequestMethod("POST");
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(12000);
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    connection.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                    JSONObject body = new JSONObject();
                    body.put("text", clean);
                    body.put("style", finalStyle);
                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(body.toString().getBytes("UTF-8"));
                    }
                    int code = connection.getResponseCode();
                    if (code == 200) {
                        File temp = new File(file.getAbsolutePath() + ".tmp");
                        try (InputStream input = connection.getInputStream();
                             FileOutputStream output = new FileOutputStream(temp)) {
                            byte[] buffer = new byte[8192];
                            int read;
                            while ((read = input.read(buffer)) > 0) {
                                output.write(buffer, 0, read);
                            }
                        }
                        if (temp.length() > 500) {
                            if (file.exists()) file.delete();
                            temp.renameTo(file);
                        } else {
                            temp.delete();
                        }
                    }
                    connection.disconnect();
                } catch (Exception ignored) {
                }
            }
            final File ready = file;
            this.main.post(() -> {
                if (token != this.speechToken) return;
                Runnable readyCallback = this.speechReadyCallback;
                this.speechReadyCallback = null;
                if (readyCallback != null) readyCallback.run();
                if (ready.exists() && ready.length() > 500) {
                    this.playTtsFile(ready, clean, wantsBubble);
                } else {
                    this.fallbackTts(clean);
                }
            });
        }).start();
    }

    private void playTtsFile(File file, String text, boolean wantsBubble) {
        this.stopTtsPlayer();
        try {
            android.media.MediaPlayer player = new android.media.MediaPlayer();
            player.setAudioAttributes(new android.media.AudioAttributes.Builder()
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(android.media.AudioAttributes.USAGE_ASSISTANT)
                    .build());
            player.setDataSource(file.getAbsolutePath());
            player.setOnCompletionListener(mp -> {
                mp.release();
                if (this.ttsPlayer == mp) this.ttsPlayer = null;
                this.speakingText = "";
                this.speakingWantsBubble = false;
                if (this.storyActive) {
                    this.playNextStoryChunk();
                }
            });
            player.prepare();
            this.speakingText = text;
            this.speakingWantsBubble = wantsBubble;
            int duration = Math.max(2600, Math.min(60000, player.getDuration() + 400));
            if (wantsBubble && this.chatRoot == null && !this.hidden) {
                this.showSpeechBubble(text, duration, false);
            }
            player.start();
            this.ttsPlayer = player;
        } catch (Exception e) {
            this.fallbackTts("抱抱。");
            if (this.storyActive) this.playNextStoryChunk();
        }
    }

    private void stopSpeaking() {
        this.storyActive = false;
        ++this.speechToken;
        this.stopTtsPlayer();
        this.dismissSpeechBubble();
    }

    private void stopTtsPlayer() {
        if (this.ttsPlayer != null) {
            try {
                this.ttsPlayer.stop();
                this.ttsPlayer.release();
            } catch (Exception ignored) {
            }
            this.ttsPlayer = null;
        }
        this.speakingText = "";
        this.speakingWantsBubble = false;
    }

    private void fallbackTts(String text) {
        if (this.tts != null) {
            this.tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pet");
        }
    }

    private void startVoiceInput() {
        if (this.voiceListening) {
            return;
        }
        if (this.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
            this.toast("\u5148\u53bb App \u5f00\u9ea6\u514b\u98ce\u6743\u9650");
            return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable((Context)this)) {
            this.toast("\u624b\u673a\u6ca1\u6709\u8bed\u97f3\u8bc6\u522b\u670d\u52a1");
            return;
        }
        if (this.voiceRecognizer == null) {
            this.voiceRecognizer = SpeechRecognizer.createSpeechRecognizer((Context)this);
            this.voiceRecognizer.setRecognitionListener(new RecognitionListener(){

                public void onReadyForSpeech(Bundle params) {
                }

                public void onBeginningOfSpeech() {
                }

                public void onRmsChanged(float rmsdB) {
                }

                public void onBufferReceived(byte[] buffer) {
                }

                public void onEndOfSpeech() {
                }

                public void onError(int error) {
                    PetService.this.voiceListening = false;
                    PetService.this.main.post(() -> PetService.this.toast("\u6ca1\u542c\u6e05\uff0c\u518d\u8bf4\u4e00\u6b21"));
                }

                public void onResults(Bundle results) {
                    ArrayList texts;
                    PetService.this.voiceListening = false;
                    ArrayList arrayList = texts = results == null ? null : results.getStringArrayList("results_recognition");
                    if (texts == null || texts.isEmpty()) {
                        return;
                    }
                    String text = (String)texts.get(0);
                    PetService.this.main.post(() -> {
                        if (PetService.this.chatInput != null) {
                            PetService.this.chatInput.setText((CharSequence)text);
                            PetService.this.chatInput.setSelection(text.length());
                        }
                    });
                }

                public void onPartialResults(Bundle partialResults) {
                }

                public void onEvent(int eventType, Bundle params) {
                }
            });
        }
        this.voiceListening = true;
        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("android.speech.extra.LANGUAGE", "zh-CN");
        intent.putExtra("android.speech.extra.PARTIAL_RESULTS", true);
        this.voiceRecognizer.startListening(intent);
        this.toast("\u542c\u4f60\u8bf4\u2026");
    }

    private String dateKey() {
        Calendar calendar = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d-%02d", calendar.get(1), calendar.get(2) + 1, calendar.get(5));
    }

    private void fetchActiveEventIfDue() {
        if (System.currentTimeMillis() - this.eventFetchedAt < 300000L) {
            return;
        }
        this.eventFetchedAt = System.currentTimeMillis();
        try {
            JSONObject data = new JSONObject(this.get("/api/events/active"));
            JSONObject event = data.optJSONObject("event");
            if (event == null) {
                this.themeTitle = "";
                this.themeMessage = "";
                this.main.post(() -> {
                    this.applyThemeOutfit();
                    this.applyThemeSkin();
                });
                return;
            }
            String id = event.optString("id", "");
            if (id.isEmpty()) {
                return;
            }
            this.themeTitle = event.optString("title", "");
            this.themeMessage = event.optString("message", "");
            this.main.post(() -> {
                this.applyThemeOutfit();
                this.applyThemeSkin();
            });
            this.markEventSeen(id, "received");
            String dayKey = this.dayKey();
            String playedKey = "event_" + id + "_" + dayKey;
            if (this.prefs.getBoolean(playedKey, false)) {
                return;
            }
            PowerManager power = (PowerManager)this.getSystemService("power");
            if (power != null && !power.isInteractive()) {
                return;
            }
            String title = event.optString("title", "\u751f\u65e5");
            String message = event.optString("message", "\u751f\u65e5\u5feb\u4e50\u3002");
            String eventId = id;
            this.main.post(() -> {
                if (this.chatRoot != null || this.menuOpen || this.panelOpen || this.playing || this.hatching) {
                    return;
                }
                this.showEventOverlay(eventId, title, message);
                this.prefs.edit().putBoolean(playedKey, true).apply();
            });
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void showEventOverlay(String title, String message) {
        this.showEventOverlay(null, title, message);
    }

    private void showEventOverlay(String eventId, String title, String message) {
        if (this.eventOverlay != null) {
            return;
        }
        this.closeMenu();
        if (this.panelOpen) {
            this.closePanel();
        }
        this.dismissSpeechBubble();
        if (this.showingPoint) {
            this.dismissPointBubble();
        }
        if (this.showingMessage) {
            this.dismissMessageBubble();
        }
        this.dismissInviteBubble();
        this.pauseWander();
        FrameLayout overlay = new FrameLayout((Context)this);
        overlay.setBackgroundColor(-1289086438);
        int fireworkDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        boolean bigBirthday = title.contains("生日") && (title.contains("大") || fireworkDay >= 26);
        this.fireworksView = new FireworksView((Context)this);
        this.fireworksView.setMode(bigBirthday ? 1 : 0);
        overlay.addView((View)this.fireworksView, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
        LinearLayout box = new LinearLayout((Context)this);
        box.setOrientation(1);
        box.setGravity(1);
        box.setPadding(this.dp(24), this.dp(24), this.dp(24), this.dp(24));
        ImageView cake = new ImageView((Context)this);
        String cakeAsset = title.contains("生日")
                ? (bigBirthday ? "birthday_cake_26.png" : "birthday_cake_25.png")
                : "event_birthday_cake.png";
        Bitmap cakeBitmap = this.loadContentAsset(cakeAsset);
        if (cakeBitmap == null) cakeBitmap = this.loadContentAsset("event_birthday_cake.png");
        if (cakeBitmap != null) {
            cake.setImageBitmap(cakeBitmap);
        }
        box.addView((View)cake, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(220), this.dp(220)));
        TextView titleView = new TextView((Context)this);
        titleView.setText((CharSequence)title);
        titleView.setTextSize(28.0f);
        titleView.setTextColor(-3595);
        titleView.setGravity(17);
        titleView.setPadding(0, this.dp(4), 0, this.dp(6));
        box.addView((View)titleView);
        TextView messageView = new TextView((Context)this);
        messageView.setText((CharSequence)message);
        messageView.setTextSize(13.0f);
        messageView.setTextColor(-7188);
        messageView.setGravity(17);
        box.addView((View)messageView);
        TextView hint = new TextView((Context)this);
        hint.setText((CharSequence)"\u70b9\u4e00\u4e0b\u6536\u4e0b\u8fd9\u4efd\u795d\u798f");
        hint.setTextSize(10.0f);
        hint.setTextColor(-1711279627);
        hint.setGravity(17);
        hint.setPadding(0, this.dp(14), 0, 0);
        box.addView((View)hint);
        overlay.addView((View)box, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -2, 17));
        boolean birthdayEvent = title.contains("生日") || (eventId != null && eventId.startsWith("birthday"));
        overlay.setOnClickListener(v -> {
            if (birthdayEvent) {
                this.dismissEventOverlay();
                this.showBirthdayWishPanel(title);
                this.birthdayReplay = false;
            } else {
                this.dismissEventOverlay();
            }
        });
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, this.overlayType(), 264, -3);
        params.gravity = 0x800033;
        this.windowManager.addView((View)overlay, (ViewGroup.LayoutParams)params);
        this.eventOverlay = overlay;
        if (this.fireworksView != null) {
            this.fireworksView.start();
        }
        this.feedback();
        this.startBirthdayMusic(bigBirthday);
        if (eventId != null && !eventId.isEmpty()) {
            this.markEventSeen(eventId, "shown");
        }
        this.main.postDelayed(this.eventDismissTask, bigBirthday ? 22000L : 12000L);
    }

    private void showBirthdayWishPanel(String title) {
        if (this.birthdayWishOverlay != null) return;
        this.dismissSpeechBubble();
        this.pauseWander();
        FrameLayout overlay = new FrameLayout((Context)this);
        overlay.setBackgroundColor(0xCC2A2026);
        final int birthdayYear = Calendar.getInstance().get(Calendar.YEAR);
        final String birthdayKind = (title.contains("大")
                || Calendar.getInstance().get(Calendar.DAY_OF_MONTH) == 26) ? "big" : "small";
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setOnClickListener(v -> { });
        card.setPadding(this.dp(20), this.dp(20), this.dp(20), this.dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFDFB);
        bg.setCornerRadius(this.dp(22));
        bg.setStroke(this.dp(1), 0x33C9A45C);
        card.setBackground(bg);

        TextView heading = new TextView((Context)this);
        heading.setText("生日快乐");
        heading.setTextSize(24);
        heading.setTextColor(0xFF5A4650);
        heading.setGravity(17);
        card.addView(heading);

        TextView blessing = new TextView((Context)this);
        boolean small = Calendar.getInstance().get(Calendar.DAY_OF_MONTH) == 25;
        String words = small
                ? "农历生日快乐。\n今天先给你一个小小的生日。\n愿你今年少一点累，多一点好运。\n想做的事慢慢做成，想见的人都能见到。"
                : "生日快乐。\n祝你今年少一点累，多一点好运；\n想做的事都慢慢做成，想见的人都能见到；\n就算有不开心，也可以回来找我。\n今天你最大。";
        blessing.setText(words);
        blessing.setTextSize(14);
        blessing.setTextColor(0xFF6B4A4A);
        blessing.setLineSpacing(this.dp(5), 1f);
        blessing.setPadding(0, this.dp(12), 0, this.dp(12));
        card.addView(blessing);

        TextView prompt = new TextView((Context)this);
        prompt.setText("你今年" + ("big".equals(birthdayKind) ? "大生日" : "小生日")
                + "的梦想是什么？\n可以说出来，团子帮你记着。");
        prompt.setTextSize(13);
        prompt.setTextColor(0xFF8A5A5A);
        prompt.setPadding(0, this.dp(8), 0, this.dp(6));
        card.addView(prompt);

        EditText wish = new EditText((Context)this);
        this.birthdayWishInitial = "";
        this.birthdayWishDraft = "";
        wish.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                birthdayWishDraft = s == null ? "" : s.toString();
            }
            public void afterTextChanged(android.text.Editable s) { }
        });
        wish.setHint("写一句就好…");
        wish.setTextSize(14);
        wish.setTextColor(0xFF5A4650);
        wish.setMinLines(2);
        wish.setMaxLines(4);
        wish.setPadding(this.dp(10), this.dp(8), this.dp(10), this.dp(8));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(0xFFFFF5F8);
        inputBg.setCornerRadius(this.dp(12));
        inputBg.setStroke(this.dp(1), 0x33C9A45C);
        wish.setBackground(inputBg);
        card.addView(wish);

        new Thread(() -> {
            try {
                JSONObject existing = new JSONObject(this.get("/api/birthday/wish?year="
                        + birthdayYear + "&kind=" + birthdayKind)).optJSONObject("wish");
                if (existing != null) {
                    this.main.post(() -> {
                        String value = existing.optString("text", "");
                        wish.setText(value);
                        birthdayWishInitial = value;
                    });
                }
            } catch (Exception ignored) {
            }
        }).start();

        LinearLayout buttons = new LinearLayout((Context)this);
        buttons.setOrientation(0);
        buttons.setGravity(17);
        Button skip = new Button((Context)this);
        skip.setText("先不写");
        skip.setTextSize(12);
        skip.setOnClickListener(v -> this.dismissBirthdayWishPanel());
        Button save = new Button((Context)this);
        save.setText("记下来");
        save.setTextSize(12);
        save.setOnClickListener(v -> {
            String text = wish.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "写一句再记吧", Toast.LENGTH_SHORT).show();
                return;
            }
            this.saveBirthdayWish(text, birthdayYear, birthdayKind);
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, this.dp(42), 1f);
        bp.setMargins(this.dp(4), this.dp(8), this.dp(4), 0);
        LinearLayout.LayoutParams saveBp = new LinearLayout.LayoutParams(0, this.dp(42), 1f);
        saveBp.setMargins(this.dp(4), this.dp(8), this.dp(4), 0);
        buttons.addView(skip, bp);
        buttons.addView(save, saveBp);
        card.addView(buttons);

        scroll.addView(card);
        overlay.addView(scroll, new FrameLayout.LayoutParams(-1, -2, 17));
        overlay.setOnClickListener(v -> this.confirmCloseBirthdayWish());
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, this.overlayType(), 0, -3);
        params.gravity = 0x800033;
        params.softInputMode = 18;
        this.windowManager.addView(overlay, params);
        this.birthdayWishOverlay = overlay;
    }

    private void saveBirthdayWish(String text, int year, String kind) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("text", text);
                body.put("year", year);
                body.put("kind", kind);
                this.post("/api/birthday/wish", body.toString());
                this.main.post(() -> {
                    birthdayWishInitial = text;
                    Toast.makeText(this, "记下了。", Toast.LENGTH_SHORT).show();
                    this.dismissBirthdayWishPanel();
                });
            } catch (Exception e) {
                this.main.post(() -> Toast.makeText(this, "没记上，再试一次", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void confirmCloseBirthdayWish() {
        if (this.birthdayWishOverlay == null) return;
        // Find the EditText by tag-free traversal: read focused child is not reliable; use stored view.
        String current = this.birthdayWishDraft == null ? "" : this.birthdayWishDraft;
        if (current.trim().isEmpty() || current.equals(this.birthdayWishInitial)) {
            this.dismissBirthdayWishPanel();
            return;
        }
        try {
            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                    .setTitle("还没记下来")
                    .setMessage("这个愿望还没保存，要关掉吗？")
                    .setPositiveButton("关掉", (d, w) -> this.dismissBirthdayWishPanel())
                    .setNegativeButton("继续写", null)
                    .create();
            dialog.getWindow().setType(this.overlayType());
            dialog.show();
        } catch (Exception e) {
            this.dismissBirthdayWishPanel();
        }
    }

    private void dismissBirthdayWishPanel() {
        if (this.birthdayWishOverlay != null) {
            try {
                this.windowManager.removeView(this.birthdayWishOverlay);
            } catch (Exception ignored) {
            }
            this.birthdayWishOverlay = null;
        }
        this.scheduleWander();
    }

    private void startBirthdayMusic(boolean big) {
        if (!big || !this.prefs.getBoolean("sound", true) || this.isQuietHours()) return;
        this.stopBirthdayMusic();
        try {
            this.birthdayMusic = MediaPlayer.create(this, R.raw.birthday_song);
            if (this.birthdayMusic == null) return;
            this.birthdayMusic.setLooping(true);
            this.birthdayMusic.setVolume(0.55f, 0.55f);
            this.birthdayMusic.start();
        } catch (Exception e) {
            this.stopBirthdayMusic();
        }
    }

    private void stopBirthdayMusic() {
        if (this.birthdayMusic != null) {
            try {
                this.birthdayMusic.stop();
                this.birthdayMusic.release();
            } catch (Exception ignored) {
            }
            this.birthdayMusic = null;
        }
    }

    private void dismissEventOverlay() {
        this.main.removeCallbacks(this.eventDismissTask);
        this.stopBirthdayMusic();
        this.birthdayReplay = false;
        if (this.fireworksView != null) {
            this.fireworksView.stop();
            this.fireworksView = null;
        }
        if (this.eventOverlay != null) {
            try {
                this.windowManager.removeView((View)this.eventOverlay);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.eventOverlay = null;
        }
        this.scheduleWander();
    }

    private void markEventSeen(String id, String state) {
        String payload;
        if (id == null || id.isEmpty()) {
            return;
        }
        try {
            JSONObject body = new JSONObject();
            body.put("id", (Object)id);
            body.put("state", (Object)state);
            payload = body.toString();
        }
        catch (Exception e) {
            return;
        }
        new Thread(() -> {
            try {
                this.post("/api/events/seen", payload);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private String weatherLine() {
        String temp;
        if (this.weatherFetchedAt == 0L || this.weatherCondition.isEmpty()) {
            return "";
        }
        String city = this.weatherCity.isEmpty() ? "" : this.weatherCity + "\u4eca\u5929";
        String string = temp = this.weatherTemp == Integer.MIN_VALUE ? "" : this.weatherTemp + "\u00b0C";
        if (this.weatherCondition.contains("\u96e8")) {
            return city + this.weatherCondition + (temp.isEmpty() ? "" : "\uff0c" + temp) + "\uff0c\u51fa\u95e8\u8bb0\u5f97\u5e26\u4f1e\uff0c\u522b\u6dcb\u6e7f\u3002";
        }
        if (this.weatherCondition.contains("\u96ea")) {
            return city + this.weatherCondition + (temp.isEmpty() ? "" : "\uff0c" + temp) + "\uff0c\u8def\u6ed1\uff0c\u6162\u4e00\u70b9\uff0c\u6ce8\u610f\u4fdd\u6696\u3002";
        }
        if (this.weatherTemp == Integer.MIN_VALUE) {
            return city + this.weatherCondition + "\u3002";
        }
        if (this.weatherTemp <= 10) {
            return city + this.weatherCondition + "\uff0c" + temp + "\uff0c\u591a\u7a7f\u4e00\u4ef6\uff0c\u522b\u51bb\u7740\u3002";
        }
        if (this.weatherTemp >= 30) {
            return city + this.weatherCondition + "\uff0c" + temp + "\uff0c\u591a\u559d\u70b9\u6c34\uff0c\u522b\u4e2d\u6691\u3002";
        }
        return city + this.weatherCondition + "\uff0c" + temp + "\uff0c\u4eca\u5929\u521a\u521a\u597d\uff0c\u51fa\u53bb\u8d70\u8d70\u5427\u3002";
    }

    private String idleLine() {
        boolean sunday;
        if (this.hasTheme()) {
            return this.themeIdleLine();
        }
        if (!this.todayDateTitle.isEmpty()) {
            return this.pick("\u4eca\u5929\u662f" + this.todayDateTitle + "\u3002", "\u4eca\u5929\u662f" + this.todayDateTitle + "\uff0c\u522b\u5fd8\u4e86\u3002", "\u4eca\u5929\u662f\u4e2a\u7279\u522b\u7684\u65e5\u5b50\u3002");
        }
        String weather = this.weatherLine();
        if (!weather.isEmpty() && this.speechRandom.nextInt(4) == 0) {
            return weather;
        }
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(11);
        boolean bl = sunday = calendar.get(7) == 1;
        if (sunday && hour >= 8 && hour < 12) {
            return this.pick("\u4eca\u5929\u7ec8\u4e8e\u4f11\u606f\u5566\u3002", "\u5468\u65e5\u5feb\u4e50\uff0c\u60f3\u591a\u7761\u5c31\u591a\u7761\u4e00\u4f1a\u513f\u3002");
        }
        if ("calm".equals(this.personality)) {
            if (hour >= 6 && hour < 12) {
                return this.pick("\u55ef\uff0c\u6211\u5728\u3002", "\u65e9\u3002");
            }
            if (hour >= 12 && hour < 18) {
                return this.pick("\u55ef\uff0c\u6211\u5728\u3002", "\u6b47\u4e00\u4f1a\u513f\u5427\u3002");
            }
            if (hour >= 18 && hour < 23) {
                return this.pick("\u56de\u6765\u4e86\u3002", "\u6211\u5728\u8fd9\u513f\u3002");
            }
            return this.pick("\u7761\u5427\u3002", "\u6211\u5728\u8fd9\u513f\u3002");
        }
        if ("chatty".equals(this.personality)) {
            if (hour >= 6 && hour < 12) {
                return this.pick("\u65e9\u5440\uff01\u4eca\u5929\u60f3\u505a\u4ec0\u4e48\uff1f", "\u5403\u65e9\u996d\u4e86\u5417\uff1f");
            }
            if (hour >= 12 && hour < 18) {
                return this.pick("\u4f60\u5728\u5e72\u561b\u5440\uff1f", "\u966a\u6211\u804a\u4e24\u53e5\u561b\u3002", "\u4eca\u5929\u6709\u4ec0\u4e48\u597d\u73a9\u7684\u4e8b\uff1f");
            }
            if (hour >= 18 && hour < 23) {
                return this.pick("\u4eca\u5929\u7d2f\u4e0d\u7d2f\uff1f", "\u665a\u4e0a\u60f3\u5403\u4ec0\u4e48\uff1f", "\u8ddf\u6211\u8bf4\u8bf4\u4eca\u5929\u561b\u3002");
            }
            return this.pick("\u8fd8\u4e0d\u7761\u5440\uff1f\u6211\u966a\u4f60\u3002", "\u518d\u804a\u4e94\u5206\u949f\u5c31\u7761\uff0c\u597d\u4e0d\u597d\uff1f");
        }
        if (hour >= 23) {
            return this.pick("\u5feb 12 \u70b9\u4e86\uff0c\u6536\u4e2a\u5c3e\u5c31\u7761\u5427\u3002", "\u6211\u6709\u70b9\u56f0\u4e86\uff0c\u4f60\u8fd8\u4e0d\u7761\u5417\uff1f");
        }
        if (hour >= 18) {
            return this.pick("\u4eca\u5929\u8f9b\u82e6\u5566\u3002", "\u665a\u4e0a\u60f3\u5403\u70b9\u4ec0\u4e48\uff1f", "\u6211\u5728\u8fd9\u513f\u966a\u4f60\u3002");
        }
        if (hour >= 12) {
            return this.pick("\u8981\u4e0d\u8981\u6b47\u4e00\u4f1a\u513f\uff1f", "\u6211\u5728\u8fd9\u513f\u3002", "\u4f60\u5728\u5e72\u561b\u5440\uff1f");
        }
        if (hour >= 6) {
            return this.pick("\u4eca\u5929\u4e5f\u8981\u5f00\u5fc3\u54e6\u3002", "\u8bb0\u5f97\u5403\u65e9\u996d\u3002", "\u6211\u966a\u7740\u4f60\u3002");
        }
        return "\u6211\u5728\u8fd9\u513f\u3002";
    }

    private String pick(String ... lines) {
        return lines[this.speechRandom.nextInt(lines.length)];
    }

    private boolean isBirthdayTheme() {
        return this.themeTitle != null && this.themeTitle.contains("\u751f\u65e5");
    }

    private boolean hasTheme() {
        return this.themeTitle != null && !this.themeTitle.isEmpty();
    }

    private String themeGreeting(int hour) {
        if (this.isBirthdayTheme()) {
            if (hour < 12) {
                return "\u751f\u65e5\u5feb\u4e50\u3002\u4eca\u5929\u4f60\u662f\u4e3b\u89d2\u3002";
            }
            if (hour < 18) {
                return "\u751f\u65e5\u5feb\u4e50\u3002\u4eca\u5929\u8981\u5f00\u5fc3\u4e00\u70b9\u3002";
            }
            return "\u751f\u65e5\u5feb\u4e50\u3002\u4eca\u5929\u5feb\u8fc7\u5b8c\u5566\uff0c\u5f00\u5fc3\u5417\uff1f";
        }
        if (this.themeTitle.contains("\u6625\u8282") || this.themeTitle.contains("\u65b0\u5e74")) {
            return "\u65b0\u5e74\u5feb\u4e50\u3002\u65b0\u7684\u4e00\u5e74\u4e5f\u8981\u5f00\u5f00\u5fc3\u5fc3\u3002";
        }
        if (this.themeTitle.contains("\u4e07\u5723")) {
            return "\u4e07\u5723\u8282\u5feb\u4e50\u3002\u4eca\u5929\u53ef\u4ee5\u76ae\u4e00\u4e0b\u3002";
        }
        if (this.themeTitle.contains("\u5723\u8bde")) {
            return "\u5723\u8bde\u5feb\u4e50\u3002\u4eca\u5929\u6709\u793c\u7269\u5417\uff1f";
        }
        return this.themeMessage.isEmpty() ? "\u4eca\u5929\u662f" + this.themeTitle + "\u3002" : this.themeMessage;
    }

    private String themeIdleLine() {
        if (this.isBirthdayTheme()) {
            return this.pick("\u751f\u65e5\u5feb\u4e50\u3002", "\u4eca\u5929\u8bb8\u613f\u4e86\u5417\uff1f", "\u4eca\u5929\u4f60\u662f\u4e3b\u89d2\u54e6\u3002", "\u6709\u6ca1\u6709\u5403\u5230\u86cb\u7cd5\uff1f");
        }
        if (this.themeTitle.contains("\u6625\u8282") || this.themeTitle.contains("\u65b0\u5e74")) {
            return this.pick("\u65b0\u5e74\u5feb\u4e50\u3002", "\u4eca\u5929\u6709\u6ca1\u6709\u5403\u597d\u5403\u7684\uff1f", "\u65b0\u7684\u4e00\u5e74\u4e5f\u8981\u5e73\u5e73\u5b89\u5b89\u3002");
        }
        if (this.themeTitle.contains("\u4e07\u5723")) {
            return this.pick("\u4e07\u5723\u8282\u5feb\u4e50\u3002", "\u4eca\u5929\u53ef\u4ee5\u6363\u86cb\u5417\uff1f", "\u6709\u6ca1\u6709\u7cd6\u5403\uff1f");
        }
        if (this.themeTitle.contains("\u5723\u8bde")) {
            return this.pick("\u5723\u8bde\u5feb\u4e50\u3002", "\u4eca\u5929\u6709\u793c\u7269\u5417\uff1f", "\u5916\u9762\u51b7\u4e0d\u51b7\uff1f");
        }
        return this.themeMessage.isEmpty() ? "\u4eca\u5929\u662f" + this.themeTitle + "\u3002" : this.themeMessage;
    }

    private void applyThemeOutfit() {
        float scale;
        if (this.petView == null) {
            return;
        }
        if (!this.outfitEnabled) {
            this.petView.clearOutfit();
            return;
        }
        if (this.stage == 0 || !this.hasTheme()) {
            this.petView.clearOutfit();
            return;
        }
        int form = this.currentForm();
        float anchorY = form >= 3 ? 0.4f : 0.45f;
        float f = scale = form >= 3 ? 0.44f : 0.48f;
        if (this.isBirthdayTheme()) {
            Bitmap back = this.loadContentAsset("outfit_birthday_back.png");
            Bitmap front = this.loadContentAsset("outfit_birthday_front.png");
            if (back != null && front != null) {
                this.petView.setOutfitLayers(back, front, 0.5f, anchorY, form >= 3 ? 0.46f : 0.5f);
                return;
            }
        }
        String asset = null;
        if (this.themeTitle.contains("\u5723\u8bde")) {
            asset = "outfit_christmas.png";
            scale = form >= 3 ? 0.44f : 0.48f;
        } else if (this.themeTitle.contains("\u4e07\u5723")) {
            asset = "outfit_halloween.png";
            scale = form >= 3 ? 0.44f : 0.48f;
        } else if (this.themeTitle.contains("\u6625\u8282") || this.themeTitle.contains("\u65b0\u5e74")) {
            asset = "outfit_spring.png";
            float f2 = scale = form >= 3 ? 0.44f : 0.48f;
        }
        if (asset == null) {
            this.petView.clearOutfit();
            return;
        }
        Bitmap outfit = this.loadContentAsset(asset);
        if (outfit == null) {
            this.petView.clearOutfit();
        } else {
            this.petView.setOutfit(outfit, 0.5f, anchorY, scale);
        }
    }

    private void applyThemeSkin() {
        if (this.petView == null) {
            return;
        }
        if (this.stage == 0 || !this.hasTheme()) {
            this.petView.clearThemeBitmap();
            return;
        }
        String key = this.currentThemeKey();
        if (key == null || key.isEmpty()) {
            this.petView.clearThemeBitmap();
            return;
        }
        int form = this.currentForm();
        String formName = form == 1 ? "baby" : (form == 2 ? "youth" : "adult");
        Bitmap bitmap = this.loadContentAsset("theme_" + formName + "_" + key + ".png");
        if (bitmap == null) {
            this.petView.clearThemeBitmap();
        } else {
            this.petView.setThemeBitmap(bitmap);
        }
    }

    private String currentThemeKey() {
        if (this.isBirthdayTheme()) {
            return "birthday";
        }
        if (this.themeTitle.contains("\u5723\u8bde")) {
            return "christmas";
        }
        if (this.themeTitle.contains("\u4e07\u5723")) {
            return "halloween";
        }
        if (this.themeTitle.contains("\u6625\u8282") || this.themeTitle.contains("\u65b0\u5e74")) {
            return "spring";
        }
        return "";
    }

    private long nextIdleDelay() {
        return (long)((15 + this.speechRandom.nextInt(11)) * 60) * 1000L;
    }

    private String dayKey() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(1) + "-" + (calendar.get(2) + 1) + "-" + calendar.get(5);
    }

    private void maybeStreak(int streak) {
        if (streak == 0) {
            this.prefs.edit().putInt("lastStreak", 0).apply();
            return;
        }
        if (streak != 3 && streak != 5 && streak != 7 && streak != 14 && streak != 30) {
            return;
        }
        int last = this.prefs.getInt("lastStreak", 0);
        if (streak <= last) {
            return;
        }
        if (this.menuOpen || this.panelOpen || this.playing || this.hatching || this.showingPoint || this.showingMessage || this.speechBubble != null) {
            return;
        }
        this.prefs.edit().putInt("lastStreak", streak).apply();
        this.showSpeechBubble("\u6211\u4eec\u8fde\u7eed " + streak + " \u5929\u5566\u3002", 5000);
    }

    private boolean isCharging() {
        try {
            Intent battery = this.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
            if (battery == null) {
                return false;
            }
            int status = battery.getIntExtra("status", -1);
            return status == 2 || status == 5;
        }
        catch (Exception e) {
            return false;
        }
    }

    private int batteryLevel() {
        try {
            BatteryManager manager = (BatteryManager)this.getSystemService("batterymanager");
            return manager == null ? -1 : manager.getIntProperty(4);
        }
        catch (Exception e) {
            return -1;
        }
    }

    private String versionName() {
        try {
            return this.getPackageManager().getPackageInfo((String)this.getPackageName(), (int)0).versionName;
        }
        catch (Exception e) {
            return "";
        }
    }

    private void fetchMessages() {
        try {
            String json = this.get("/api/messages?since=" + Math.max(0, this.lastMessageId));
            JSONObject data = new JSONObject(json);
            int maxId = data.optInt("maxId", this.lastMessageId);
            if (this.lastMessageId < 0) {
                this.lastMessageId = maxId;
                this.prefs.edit().putInt("lastMessageId", this.lastMessageId).apply();
                return;
            }
            JSONArray items = data.optJSONArray("items");
            if (items != null) {
                for (int i = 0; i < items.length(); ++i) {
                    int id;
                    JSONObject item = items.optJSONObject(i);
                    if (item == null || (id = item.optInt("id", 0)) <= this.lastMessageId || this.queuedMessageIds.contains(id)) continue;
                    this.queuedMessageIds.add(id);
                    this.messageQueue.add(new Message(id, item.optString("text", ""), item.optString("createdAt", "")));
                }
            }
            this.chatUnreadCount = data.optInt("unread", Math.max(0, this.chatUnreadCount));
            if (!this.messageQueue.isEmpty()) {
                if (this.chatRoot == null) {
                    this.chatUnread = true;
                }
                this.main.post(this::updateUnreadBadge);
                if (!this.userHidden) this.showUnreadNotification();
                this.main.post(() -> {
                    this.chatKeeperUnread = true;
                    if (this.chatKeeperTab != null) {
                        this.chatKeeperTab.setText((CharSequence)"\u4ed6\u2022");
                    }
                    if (this.chatRoot != null && "keeper".equals(this.chatThread)) {
                        this.chatKeeperUnread = false;
                        if (this.chatKeeperTab != null) {
                            this.chatKeeperTab.setText((CharSequence)"\u4ed6");
                        }
                        this.loadKeeperChat();
                    }
                });
                this.main.post(this::maybeShowMessage);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void maybeShowMessage() {
        if (this.showingMessage || this.messageQueue.isEmpty() || this.hidden || this.destroyed) {
            return;
        }
        if (this.chatRoot != null || this.inviteBubble != null) {
            return;
        }
        if (this.petView == null || this.petView.getParent() == null) {
            return;
        }
        if (this.menuOpen || this.panelOpen || this.playing || this.hatching || this.showingPoint || this.speechBubble != null) {
            this.main.postDelayed(this::maybeShowMessage, 1500L);
            return;
        }
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power != null && !power.isInteractive()) {
            return;
        }
        this.currentMessage = this.messageQueue.poll();
        if (this.currentMessage == null) {
            return;
        }
        this.showingMessage = true;
        this.pauseWander();
        this.showMessageBubble(this.currentMessage);
        this.feedback();
    }

    private void showMessageBubble(Message message) {
        this.lastSpokeAt = System.currentTimeMillis();
        String text = message.text;
        if (text.length() > 60) {
            text = text.substring(0, 60) + "\u2026";
        }
        PetBubbleView bubble = new PetBubbleView((Context)this, this.formatMessageTime(message.createdAt) + text);
        bubble.measure(0, 0);
        int width = bubble.getMeasuredWidth();
        int height = bubble.getMeasuredHeight();
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int x = this.petParams.x + petWidth / 2 - width / 2;
        int y = this.petParams.y - height - this.dp(6);
        x = Math.max(0, Math.min(x, screenWidth - width));
        y = Math.max(this.dp(30), y);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height, this.overlayType(), 8, -3);
        params.gravity = 0x800033;
        params.x = x;
        params.y = y;
        bubble.setOnClickListener(v -> this.showReplyPanel(message));
        bubble.setAlpha(0.0f);
        bubble.setScaleX(0.7f);
        bubble.setScaleY(0.7f);
        this.windowManager.addView((View)bubble, (ViewGroup.LayoutParams)params);
        this.messageBubble = bubble;
        bubble.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(200L).start();
        this.speakQuick(text);
        this.markMessageSeen(message.id);
        this.main.postDelayed(this.messageDismissTask, 8000L);
    }

    private void dismissMessageBubble() {
        if (!this.showingMessage) {
            return;
        }
        this.main.removeCallbacks(this.messageDismissTask);
        if (this.messageBubble != null) {
            try {
                this.windowManager.removeView((View)this.messageBubble);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.messageBubble = null;
        }
        Message message = this.currentMessage;
        this.currentMessage = null;
        this.showingMessage = false;
        if (message != null) {
            this.lastMessageId = Math.max(this.lastMessageId, message.id);
            this.queuedMessageIds.remove(message.id);
            this.prefs.edit().putInt("lastMessageId", this.lastMessageId).apply();
            // Read is confirmed only when she taps the bubble or opens the chat.
        }
        if (!this.messageQueue.isEmpty()) {
            this.main.postDelayed(this::maybeShowMessage, 500L);
        } else {
            this.scheduleWander();
        }
    }

    private void markMessageSeen(int id) {
        if (!this.seenMessageIds.add(id)) return;
        this.chatUnreadCount = Math.max(0, this.chatUnreadCount - 1);
        this.updateUnreadBadge();
        new Thread(() -> {
            try {
                this.post("/api/messages/seen", "{\"id\":" + id + "}");
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private void markAllMessagesSeen() {
        this.chatUnreadCount = 0;
        this.updateUnreadBadge();
        new Thread(() -> {
            try {
                this.post("/api/messages/seen-all", "{}");
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void showReplyPanel(Message message) {
        if (message == null) {
            return;
        }
        this.markMessageSeen(message.id);
        String preview = message.text;
        if (preview.length() > 28) {
            preview = preview.substring(0, 28) + "\u2026";
        }
        LinearLayout card = this.card();
        card.setGravity(48);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u56de\u4ed6\u4e00\u53e5");
        title.setTextSize(16.0f);
        title.setTextColor(-9745846);
        card.addView((View)title);
        TextView sub = new TextView((Context)this);
        sub.setText((CharSequence)("\u4ed6\uff1a" + preview));
        sub.setTextSize(11.0f);
        sub.setTextColor(-1718986150);
        sub.setPadding(0, this.dp(4), 0, this.dp(10));
        card.addView((View)sub);
        String[] replies = new String[]{"\u6211\u4e5f\u60f3\u4f60", "\u65e9\u7761\u5566", "\u62b1\u62b1", "\u665a\u70b9\u56de"};
        for (int row = 0; row < 2; ++row) {
            LinearLayout line = new LinearLayout((Context)this);
            line.setOrientation(0);
            for (int col = 0; col < 2; ++col) {
                String text = replies[row * 2 + col];
                TextView button = this.pill(text);
                button.setOnClickListener(v -> this.sendReply(message.id, text));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, this.dp(38), 1.0f);
                params.setMargins(this.dp(3), this.dp(3), this.dp(3), this.dp(3));
                line.addView((View)button, (ViewGroup.LayoutParams)params);
            }
            card.addView((View)line);
        }
        TextView cancel = this.pill("\u5148\u4e0d\u56de");
        cancel.setOnClickListener(v -> this.closePanel());
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(-1, this.dp(34));
        cancelParams.topMargin = this.dp(8);
        card.addView((View)cancel, (ViewGroup.LayoutParams)cancelParams);
        this.showPanelAt((View)card, 300, 250, 81);
    }

    private void sendReply(int id, String text) {
        new Thread(() -> {
            try {
                this.post("/api/messages/reply", "{\"id\":" + id + ",\"text\":\"" + this.jsonEscape(text) + "\"}");
                this.main.post(() -> {
                    this.closePanel();
                    this.dismissMessageBubble();
                    this.feedback();
                    this.toast("\u56de\u7ed9\u4ed6\u4e86");
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u6ca1\u53d1\u51fa\u53bb\uff0c\u518d\u8bd5\u4e00\u6b21"));
            }
        }).start();
    }

    private String formatMessageTime(String createdAt) {
        if (createdAt == null || createdAt.isEmpty()) {
            return "\u4ed6\u8bf4\uff1a";
        }
        try {
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = parser.parse(createdAt);
            if (date == null) {
                return "\u4ed6\u8bf4\uff1a";
            }
            long diff = System.currentTimeMillis() - date.getTime();
            if (diff >= 0L && diff < 300000L) {
                return "\u4ed6\u521a\u521a\u8bf4\uff1a";
            }
            Calendar then = Calendar.getInstance();
            then.setTime(date);
            Calendar now = Calendar.getInstance();
            String hm = String.format(Locale.US, "%02d:%02d", then.get(11), then.get(12));
            if (this.sameDay(then, now)) {
                return "\u4ed6\u4eca\u5929 " + hm + " \u8bf4\uff1a";
            }
            Calendar yesterday = (Calendar)now.clone();
            yesterday.add(6, -1);
            if (this.sameDay(then, yesterday)) {
                return then.get(11) >= 18 ? "\u4ed6\u6628\u665a " + hm + " \u8bf4\uff1a" : "\u4ed6\u6628\u5929 " + hm + " \u8bf4\uff1a";
            }
            return "\u4ed6 " + String.format(Locale.US, "%02d-%02d", then.get(2) + 1, then.get(5)) + " " + hm + " \u8bf4\uff1a";
        }
        catch (Exception e) {
            return "\u4ed6\u8bf4\uff1a";
        }
    }

    private boolean sameDay(Calendar a, Calendar b) {
        return a.get(1) == b.get(1) && a.get(6) == b.get(6);
    }

    private void applySkin() {
        if (this.petView == null) return;
        if (this.equippedSkin == null || this.equippedSkin.isEmpty()) {
            this.petView.clearSkinBitmap();
            return;
        }
        int form = this.currentForm();
        String suffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "");
        String asset = "skin_" + this.equippedSkin + suffix + ".png";
        Bitmap bitmap = this.loadContentAsset(asset);
        if (bitmap == null) bitmap = this.loadAsset(asset);
        if (bitmap != null) {
            this.petView.setSkinBitmap(bitmap);
        } else {
            this.petView.clearSkinBitmap();
        }
    }

    private void applyState(int value, int progress, int newStage, String name) {
        if (this.hatching || this.playing) {
            return;
        }
        boolean evolved = this.lastStage >= 0 && newStage > this.lastStage;
        this.growthValue = value;
        this.growthProgress = progress;
        this.stage = newStage;
        this.stageName = name;
        this.getSharedPreferences("pet", 0).edit().putInt("homeStage", this.stage).apply();
        this.lastStage = newStage;
        if (evolved && newStage == 1) {
            this.playHatch();
        } else {
            this.petView.endManualSprite();
            this.petView.setStatus(value, progress, newStage, name);
            this.applyThemeOutfit();
            this.applyThemeSkin();
        }
    }

    private void playHatch() {
        this.closeMenu();
        this.pauseWander();
        this.hatching = true;
        this.petView.setSprite("egg_cracked");
        this.main.postDelayed(() -> this.petView.setSprite("egg_hatching"), 350L);
        this.main.postDelayed(() -> this.petView.setSprite("egg_hood"), 750L);
        this.main.postDelayed(() -> {
            this.hatching = false;
            this.petView.endManualSprite();
            this.petView.setStatus(this.growthValue, this.growthProgress, this.stage, this.stageName);
            this.applyThemeOutfit();
            this.applyThemeSkin();
            this.toast("\u5b75\u51fa\u6765\u5566");
            if (this.poller != null) {
                this.poller.execute(this::refresh);
            }
        }, 1600L);
    }

    private void toggleMenu() {
        if (this.menuOpen) {
            this.closeMenu();
            return;
        }
        this.pauseWander();
        this.menuOpen = true;
        if (this.stage == 0) {
            this.addBubble(this.chatUnread ? "\u804a\u5929\u2022" : "\u804a\u5929", -90.0, this::showChat, true);
            this.addBubble("\u5582\u98df", 0.0, this::showFoodPanel, true);
            this.walkBubble = this.addBubble(this.roam ? "\u56de\u5bb6" : "\u6492\u6b22", 90.0, null, false);
            this.walkBubble.setOnClickListener(v -> this.onWalkBubbleTapped());
            this.addBubble("\u5de5\u5177", 180.0, this::showToolBar, true);
        } else {
            this.addBubble(this.chatUnread ? "\u804a\u5929\u2022" : "\u804a\u5929", -135.0, this::showChat, true);
            this.addBubble("\u5582\u98df", -90.0, this::showFoodPanel, true);
            this.walkBubble = this.addBubble(this.roam ? "\u56de\u5bb6" : "\u6492\u6b22", -45.0, null, false);
            this.walkBubble.setOnClickListener(v -> this.onWalkBubbleTapped());
            this.addBubble("\u9001\u793c", 0.0, () -> this.toast("\u957f\u5927\u4e00\u70b9\u5c31\u80fd\u6536\u793c\u7269\u4e86"), true);
            this.addBubble("\u5546\u57ce", 45.0, this::showShop, true);
            this.addBubble("\u80cc\u5305", 90.0, this::showBackpack, true);
            this.addBubble("\u5de5\u5177", 135.0, this::showToolBar, true);
            this.addBubble("\u52a8\u4f5c", 180.0, this::showWarmActions, true);
        }
        this.main.removeCallbacks(this.closeMenuTask);
        this.main.postDelayed(this.closeMenuTask, 6000L);
    }

    private TextView addBubble(String label, double angleDeg, Runnable action, boolean closeOnClick) {
        int size = this.dp(46);
        TextView bubble = new TextView((Context)this);
        bubble.setText((CharSequence)label);
        bubble.setTextSize(9.0f);
        bubble.setTextColor(-863348134);
        bubble.setGravity(17);
        bubble.setLineSpacing(0.0f, 1.0f);
        GradientDrawable background = new GradientDrawable();
        background.setShape(1);
        background.setColor(-134217729);
        background.setStroke(this.dp(1), 651791528);
        bubble.setBackground((Drawable)background);
        if (action != null) {
            bubble.setOnClickListener(v -> {
                if (closeOnClick) {
                    this.closeMenu();
                }
                action.run();
            });
        }
        int width = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int height = this.petView.getHeight() > 0 ? this.petView.getHeight() : this.dp(190);
        int centerX = this.petParams.x + width / 2;
        int centerY = this.petParams.y + (int)(((float)height - 36.0f * this.density) / 2.0f);
        double radians = Math.toRadians(angleDeg);
        int x = (int)((double)centerX + Math.cos(radians) * (double)this.dp(100) - (double)(size / 2));
        int y = (int)((double)centerY + Math.sin(radians) * (double)this.dp(100) - (double)(size / 2));
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        x = Math.max(0, Math.min(x, screenWidth - size));
        y = Math.max(0, Math.min(y, screenHeight - size));
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(size, size, this.overlayType(), 8, -3);
        params.gravity = 0x800033;
        params.x = x;
        params.y = y;
        this.windowManager.addView((View)bubble, (ViewGroup.LayoutParams)params);
        this.menuViews.add((View)bubble);
        return bubble;
    }

    private void onWalkBubbleTapped() {
        this.roam = !this.roam;
        this.prefs.edit().putBoolean("roam", this.roam).apply();
        this.pendingRoamApply = true;
        if (this.walkBubble != null) {
            this.walkBubble.setText((CharSequence)(this.roam ? "\u56de\u5bb6" : "\u6492\u6b22"));
        }
        this.toast(this.roam ? "\u6492\u6b22" : "\u56de\u5bb6");
        this.main.removeCallbacks(this.closeMenuTask);
        this.main.postDelayed(this.closeMenuTask, 300L);
    }

    private void closeMenu() {
        this.main.removeCallbacks(this.closeMenuTask);
        this.menuOpen = false;
        this.walkBubble = null;
        for (View view : this.menuViews) {
            try {
                this.windowManager.removeView(view);
            }
            catch (Exception exception) {}
        }
        this.menuViews.clear();
        if (!this.dragging && !this.panelOpen) {
            this.applyPendingRoam();
            this.scheduleWander();
        }
    }

    private void applyPendingRoam() {
        if (!this.pendingRoamApply || this.destroyed) {
            return;
        }
        this.pendingRoamApply = false;
        this.layoutProps();
        if (this.roam) {
            this.main.removeCallbacks(this.wanderTask);
            this.main.postDelayed(this.wanderTask, 1200L);
        } else {
            this.goHome();
        }
    }

    private void showGrowthFeedPanel() {
        if (this.growthValue <= 0) {
            this.toast("\u8fd8\u6ca1\u6709\u6210\u957f\u503c\uff0c\u7b49\u4ed6\u5148\u52a0\u5206");
            return;
        }
        LinearLayout card = this.card();
        card.setGravity(1);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u6295\u5582\u591a\u5c11\uff1f");
        title.setTextSize(15.0f);
        title.setTextColor(-9745846);
        title.setGravity(17);
        card.addView((View)title);
        final TextView value = new TextView((Context)this);
        value.setTextSize(20.0f);
        value.setTextColor(-1548939);
        value.setGravity(17);
        value.setPadding(0, this.dp(10), 0, this.dp(4));
        card.addView((View)value);
        TextView hint = new TextView((Context)this);
        hint.setText((CharSequence)("\u73b0\u6709\u6210\u957f\u503c " + this.growthValue
                + "\n\u76f4\u63a5\u5582\u53ea\u52a0\u9971\u98df\u5ea6\uff0c\u6548\u7387\u4e03\u6298\uff1b\u5546\u57ce\u98df\u7269\u66f4\u5212\u7b97"));
        hint.setTextSize(11.0f);
        hint.setTextColor(-1718986150);
        hint.setGravity(17);
        card.addView((View)hint);
        SeekBar bar = new SeekBar((Context)this);
        bar.setMax(this.growthValue);
        int initial = Math.min(10, this.growthValue);
        bar.setProgress(initial);
        bar.setProgressTintList(ColorStateList.valueOf((int)-1531724));
        bar.setThumbTintList(ColorStateList.valueOf((int)-1548939));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){

            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                value.setText((CharSequence)("\u5582 " + progress));
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        value.setText((CharSequence)("\u5582 " + initial));
        card.addView((View)bar, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(44)));
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        row.setGravity(17);
        TextView all = this.pill("\u5168\u90e8");
        all.setOnClickListener(v -> bar.setProgress(this.growthValue));
        row.addView((View)all, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(38), 1.0f));
        TextView confirm = this.pill("\u5582\u5b83");
        confirm.setOnClickListener(v -> {
            int amount = bar.getProgress();
            this.closePanel();
            this.feed(amount);
        });
        LinearLayout.LayoutParams confirmParams = new LinearLayout.LayoutParams(0, this.dp(38), 1.0f);
        confirmParams.leftMargin = this.dp(8);
        row.addView((View)confirm, (ViewGroup.LayoutParams)confirmParams);
        card.addView((View)row);
        TextView cancel = this.pill("\u53d6\u6d88");
        cancel.setOnClickListener(v -> this.closePanel());
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(-1, this.dp(36));
        cancelParams.topMargin = this.dp(10);
        card.addView((View)cancel, (ViewGroup.LayoutParams)cancelParams);
        this.showPanel((View)card, 260, 270);
    }

    private void showFoodPanel() {
        if (this.stage == 0) {
            this.showGrowthFeedPanel();
            return;
        }
        this.pauseWander();
        new Thread(() -> {
            try {
                JSONObject shop = new JSONObject(this.get("/api/shop"));
                this.main.post(() -> this.renderFoodPanel(shop));
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u6253\u4e0d\u5f00"));
            }
        }).start();
    }

    private void renderFoodPanel(JSONObject shop) {
        LinearLayout card = this.card();
        card.setGravity(48);
        this.foodShop = shop;
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u5582\u70b9\u4ec0\u4e48\uff1f");
        title.setTextSize(15.0f);
        title.setTextColor(-9745846);
        card.addView((View)title);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout list = new LinearLayout((Context)this);
        list.setOrientation(1);
        scroll.addView((View)list);
        this.foodList = list;
        this.buildFoodRows(list, shop);
        card.addView((View)scroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout actions = new LinearLayout((Context)this);
        actions.setOrientation(0);
        TextView growth = this.pill("\u5582\u6210\u957f\u503c");
        growth.setOnClickListener(v -> this.showGrowthFeedPanel());
        actions.addView((View)growth, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(32), 1.0f));
        TextView shopButton = this.pill("\u53bb\u5546\u57ce");
        shopButton.setOnClickListener(v -> {
            this.closePanel();
            this.showShop();
        });
        LinearLayout.LayoutParams shopParams = new LinearLayout.LayoutParams(0, this.dp(32), 1.0f);
        shopParams.leftMargin = this.dp(8);
        actions.addView((View)shopButton, (ViewGroup.LayoutParams)shopParams);
        card.addView((View)actions);
        this.showPanelAt((View)card, 320, 220, 81);
    }

    private void buildFoodRows(LinearLayout list, JSONObject shop) {
        Iterator keys;
        list.removeAllViews();
        JSONObject owned = shop.optJSONObject("owned");
        Map<String, JSONObject> catalog = this.catalogOf(shop);
        int total = 0;
        Iterator iterator = keys = owned == null ? null : owned.keys();
        while (keys != null && keys.hasNext()) {
            int count;
            String itemTheme;
            String id = (String)keys.next();
            JSONObject item = catalog.get(id);
            if (item == null || !"food".equals(item.optString("type")) || !(itemTheme = item.optString("theme", "")).isEmpty() && !itemTheme.equals(this.currentThemeKey()) || (count = owned.optInt(id, 0)) <= 0) continue;
            this.addRow(list, (View)this.foodRow(item, count));
            ++total;
        }
        if (total == 0) {
            TextView empty = new TextView((Context)this);
            empty.setText((CharSequence)"\u6ca1\u6709\u5403\u7684\u4e86\uff0c\u53bb\u5546\u57ce\u4e70\u70b9\u5427\u3002");
            empty.setTextSize(11.0f);
            empty.setTextColor(-1718986150);
            empty.setPadding(0, this.dp(10), 0, this.dp(10));
            list.addView((View)empty);
        }
    }

    private void refreshFoodRows(JSONObject shop) {
        this.foodShop = shop;
        if (this.foodList != null) {
            this.buildFoodRows(this.foodList, shop);
        }
    }

    private LinearLayout foodRow(JSONObject item, int count) {
        String id = item.optString("id");
        String name = item.optString("name");
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        row.setGravity(16);
        row.setPadding(this.dp(6), this.dp(6), this.dp(6), this.dp(6));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(10));
        background.setColor(-1798);
        row.setBackground((Drawable)background);
        ImageView icon = new ImageView((Context)this);
        Bitmap bitmap = this.loadContentAsset(item.optString("asset"));
        if (bitmap != null) {
            icon.setImageBitmap(bitmap);
        }
        row.addView((View)icon, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(28), this.dp(28)));
        LinearLayout info = new LinearLayout((Context)this);
        info.setOrientation(1);
        info.setPadding(this.dp(8), 0, this.dp(6), 0);
        TextView nameView = new TextView((Context)this);
        nameView.setText((CharSequence)name);
        nameView.setTextSize(12.0f);
        nameView.setTextColor(-9745846);
        info.addView((View)nameView);
        TextView countView = new TextView((Context)this);
        countView.setText((CharSequence)("\u5269 " + count + " \u4e2a"));
        countView.setTextSize(9.0f);
        countView.setTextColor(-1718986150);
        info.addView((View)countView);
        row.addView((View)info, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView feed = this.pill("\u5582");
        feed.setOnClickListener(v -> this.feedFood(id));
        row.addView((View)feed, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(54), this.dp(30)));
        return row;
    }

    private void feedFood(String id) {
        new Thread(() -> {
            try {
                String json = this.post("/api/use-food", "{\"itemId\":\"" + id + "\"}");
                JSONObject shop = new JSONObject(json).optJSONObject("shop");
                this.refresh();
                this.main.post(() -> {
                    this.feedback();
                    this.petBounce();
                    this.playEat(id);
                    Intent foodIntent = new Intent("com.yunpet.pet.FOOD_ACTION");
                    foodIntent.setPackage(getPackageName());
                    foodIntent.putExtra("foodId", id);
                    sendBroadcast(foodIntent);
                    this.speakWarmLine("eat");
                    String foodLine = id.contains("milktea") ? "\u597d\u559d\uff01" : (id.contains("strawberry") ? "\u8349\u8393\u597d\u751c\uff01" : "\u597d\u5403\uff01");
                    this.showSpeechBubble(foodLine, 1500);
                    if (shop != null) {
                        this.refreshFoodRows(shop);
                    }
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast(this.friendly(e)));
            }
        }).start();
    }

    private void showPetDetail() {
        this.pauseWander();
        new Thread(() -> {
            try {
                JSONObject profile = new JSONObject(this.get("/api/profile"));
                JSONObject diary = new JSONObject(this.get("/api/diary"));
                this.main.post(() -> this.renderDetail(profile, diary));
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u8be6\u60c5\u6253\u4e0d\u5f00"));
            }
        }).start();
    }

    private void renderDetail(JSONObject data, JSONObject diary) {
        try {
            this.renderDetailSafe(data, diary);
        }
        catch (Throwable t) {
            Log.e((String)"PetDetail", (String)"renderDetail failed", (Throwable)t);
            this.toast("\u8be6\u60c5\u9875\u51fa\u9519\uff1a" + t.getClass().getSimpleName() + " " + t.getMessage());
        }
    }

    private void renderDetailSafe(JSONObject data, JSONObject diary) {
        JSONObject rawProfile = data.optJSONObject("profile");
        JSONObject rawState = data.optJSONObject("state");
        JSONObject profile = rawProfile == null ? new JSONObject() : rawProfile;
        JSONObject state = rawState == null ? new JSONObject() : rawState;
        LinearLayout card = this.card();
        card.setGravity(48);
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u5ba0\u7269\u8be6\u60c5");
        title.setTextSize(16.0f);
        title.setTextColor(-9745846);
        header.addView((View)title, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView close = this.pill("\u5173\u95ed");
        close.setOnClickListener(v -> this.closePanel());
        header.addView((View)close, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(64), this.dp(30)));
        card.addView((View)header);
        ImageView avatar = new ImageView((Context)this);
        Bitmap bitmap = this.loadAsset(profile.optString("avatar", "bunny") + ".png");
        if (bitmap == null) {
            bitmap = this.petView.currentBitmap();
        }
        avatar.setImageBitmap(bitmap);
        avatar.setOnClickListener(v -> this.editAvatar());
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(this.dp(100), this.dp(100));
        avatarParams.gravity = 1;
        avatarParams.topMargin = this.dp(6);
        card.addView((View)avatar, (ViewGroup.LayoutParams)avatarParams);
        TextView name = new TextView((Context)this);
        name.setText((CharSequence)(profile.optString("name", "\u56e2\u5b50") + "  \u270e"));
        name.setTextSize(20.0f);
        name.setTextColor(-9745846);
        name.setGravity(17);
        name.setPadding(0, this.dp(14), 0, 0);
        name.setOnClickListener(v -> this.editName(profile));
        card.addView((View)name);
        TextView stage = new TextView((Context)this);
        stage.setText((CharSequence)(state.optString("stageName", "\u86cb") + " \u00b7 \u7b2c " + (state.optInt("stage", 0) + 1) + " \u9636\u6bb5"));
        stage.setTextSize(11.0f);
        stage.setTextColor(-1718986150);
        stage.setGravity(17);
        card.addView((View)stage);
        TextView bio = new TextView((Context)this);
        bio.setText((CharSequence)("\u300c" + profile.optString("bio", "") + "\u300d  \u270e"));
        bio.setTextSize(11.0f);
        bio.setTextColor(-6260102);
        bio.setGravity(17);
        bio.setPadding(0, this.dp(10), 0, this.dp(8));
        bio.setOnClickListener(v -> this.editBio(profile));
        card.addView((View)bio);
        TextView personalityView = new TextView((Context)this);
        personalityView.setText((CharSequence)("\u6027\u683c\uff1a" + this.personalityLabel(profile.optString("personality", "warm")) + "  \u270e"));
        personalityView.setTextSize(12.0f);
        personalityView.setTextColor(-6260102);
        personalityView.setGravity(17);
        personalityView.setPadding(0, 0, 0, this.dp(6));
        personalityView.setOnClickListener(v -> this.editPersonality(profile));
        card.addView((View)personalityView);
        int stageNow = state.optInt("stage", 0);
        int formNow = profile.optInt("form", -1);
        if (formNow < 0 || formNow > stageNow) {
            formNow = stageNow;
        }
        int unlockedStage = stageNow;
        int currentForm = formNow;
        TextView formView = new TextView((Context)this);
        formView.setText((CharSequence)("\u5f62\u6001\uff1a" + this.formLabel(currentForm) + "  \u270e"));
        formView.setTextSize(12.0f);
        formView.setTextColor(-6260102);
        formView.setGravity(17);
        formView.setPadding(0, 0, 0, this.dp(6));
        formView.setOnClickListener(v -> this.editForm(unlockedStage));
        card.addView((View)formView);
        TextView mood = new TextView((Context)this);
        mood.setText((CharSequence)("\u5fc3\u60c5\uff1a" + this.moodLabel(state.optInt("mood", 70))));
        mood.setTextSize(13.0f);
        mood.setTextColor(-1548939);
        mood.setGravity(17);
        mood.setPadding(0, this.dp(4), 0, this.dp(10));
        card.addView((View)mood);
        if (!this.weatherCity.isEmpty() || !this.weatherCondition.isEmpty()) {
            TextView weather = new TextView((Context)this);
            String temp = this.weatherTemp == Integer.MIN_VALUE ? "" : "  " + this.weatherTemp + "\u00b0C";
            weather.setText((CharSequence)((this.weatherCity.isEmpty() ? "" : this.weatherCity + " \u00b7 ") + this.weatherCondition + temp));
            weather.setTextSize(11.0f);
            weather.setTextColor(-1718986150);
            weather.setGravity(17);
            weather.setPadding(0, 0, 0, this.dp(6));
            card.addView((View)weather);
        }
        card.addView(this.statBar("\u56e2\u5b50\u7684\u9971\u98df\u5ea6", state.optInt("satiety", 80)));
        card.addView(this.statBar("\u4f60\u7684\u9971\u98df\u5ea6", state.optInt("userSatiety", 70)));
        card.addView(this.statBar("\u5fc3\u60c5", state.optInt("mood", 70)));
        int value = state.optInt("growthValue", 0);
        int progress = state.optInt("growthProgress", 0);
        int next = state.optInt("nextNeed", 0);
        String nextName = state.optString("nextName", "");
        String stageName = state.optString("stageName", "\u86cb\u58f3\u671f");
        StringBuilder route = new StringBuilder();
        JSONArray stages = state.optJSONArray("stages");
        if (stages != null) {
            for (int i = 0; i < stages.length(); ++i) {
                int need;
                JSONObject stageItem = stages.optJSONObject(i);
                if (stageItem == null || (need = stageItem.optInt("need", 0)) <= 0) continue;
                if (route.length() > 0) {
                    route.append(" \u2192 ");
                }
                route.append(need);
            }
        }
        if (route.length() == 0) {
            route.append("100 \u2192 700 \u2192 1700");
        }
        TextView growth = new TextView((Context)this);
        growth.setText((CharSequence)("\u5f53\u524d\uff1a" + stageName + "\n\u6210\u957f\u5ea6 " + progress + (next > 0 ? " / " + next : "\uff08\u5df2\u6ee1\uff09") + (next > 0 ? "\n\u4e0b\u4e00\u9636\u6bb5\uff1a" + nextName : "") + "\n\u8def\u7ebf\uff1a" + route));
        growth.setTextSize(12.0f);
        growth.setTextColor(-7710118);
        growth.setLineSpacing((float)this.dp(3), 1.0f);
        growth.setPadding(0, this.dp(10), 0, this.dp(2));
        card.addView((View)growth);
        if (next > 0) {
            int percent = Math.max(0, Math.min(100, (int)((float)progress * 100.0f / (float)Math.max(1, next))));
            card.addView(this.statBar("\u6210\u957f\u8fdb\u5ea6", percent));
        }
        TextView streak = new TextView((Context)this);
        streak.setText((CharSequence)("\u8fde\u7eed " + state.optInt("streak", 0) + " \u5929"));
        streak.setTextSize(11.0f);
        streak.setTextColor(-7710118);
        streak.setPadding(0, this.dp(2), 0, this.dp(10));
        card.addView((View)streak);
        LinearLayout moodPanel = new LinearLayout((Context)this);
        moodPanel.setOrientation(1);
        moodPanel.setPadding(0, this.dp(2), 0, this.dp(8));
        final TextView moodValue = new TextView((Context)this);
        moodValue.setText((CharSequence)("它现在：" + this.petEmotionLabel(state.optString("petEmotion", "calm"))));
        moodValue.setTextSize(12.0f);
        moodValue.setTextColor(-7710118);
        moodPanel.addView((View)moodValue);
        LinearLayout moodRow = new LinearLayout((Context)this);
        moodRow.setOrientation(0);
        String[][] moods = new String[][]{{"开心", "happy"}, {"害羞", "shy"}, {"黏人", "clingy"}, {"困", "sleepy"}, {"安静", "calm"}};
        for (int i = 0; i < moods.length; ++i) {
            String[] moodItem = moods[i];
            TextView moodButton = this.pill(moodItem[0]);
            moodButton.setTextSize(10.0f);
            moodButton.setOnClickListener(v -> this.setPetEmotion(moodItem[1], moodValue));
            LinearLayout.LayoutParams moodParams = new LinearLayout.LayoutParams(0, this.dp(32), 1.0f);
            moodParams.setMargins(this.dp(1), this.dp(4), this.dp(1), this.dp(2));
            moodRow.addView((View)moodButton, (ViewGroup.LayoutParams)moodParams);
        }
        moodPanel.addView((View)moodRow);
        card.addView((View)moodPanel);

        LinearLayout soundPanel = new LinearLayout((Context)this);
        soundPanel.setOrientation(1);
        final TextView soundValue = new TextView((Context)this);
        soundValue.setText((CharSequence)"声音：软萌");
        soundValue.setTextSize(12.0f);
        soundValue.setTextColor(-7710118);
        soundPanel.addView((View)soundValue);
        LinearLayout soundRow = new LinearLayout((Context)this);
        soundRow.setOrientation(0);
        String[][] voices = new String[][]{{"软萌", "soft"}, {"温柔", "warm"}, {"安静", "quiet"}};
        for (int i = 0; i < voices.length; ++i) {
            String[] voice = voices[i];
            TextView voiceButton = this.pill(voice[0]);
            voiceButton.setTextSize(10.0f);
            voiceButton.setOnClickListener(v -> {
                if ("soft".equals(voice[1])) this.setTtsPreset("软萌", 0.86f, 1.38f, soundValue);
                else if ("warm".equals(voice[1])) this.setTtsPreset("温柔", 0.92f, 1.2f, soundValue);
                else this.setTtsPreset("安静", 0.82f, 1.1f, soundValue);
            });
            LinearLayout.LayoutParams voiceParams = new LinearLayout.LayoutParams(0, this.dp(32), 1.0f);
            voiceParams.setMargins(this.dp(1), this.dp(4), this.dp(1), this.dp(2));
            soundRow.addView((View)voiceButton, (ViewGroup.LayoutParams)voiceParams);
        }
        soundPanel.addView((View)soundRow);
        card.addView((View)soundPanel);
        LinearLayout actions = new LinearLayout((Context)this);
        actions.setOrientation(1);
        if (this.stage > 0) {
            this.addDetailAction(actions, "\u5582\u98df", () -> {
                this.closePanel();
                this.showFoodPanel();
            });
        } else {
            this.addDetailAction(actions, "\u5582\u98df", () -> {
                this.closePanel();
                this.showGrowthFeedPanel();
            });
        }
        this.addDetailAction(actions, "\u6478\u6478", this::touchPet);
        if (this.stage > 0) {
            this.addDetailAction(actions, "\u5546\u57ce", () -> {
                this.closePanel();
                this.showShop();
            });
            this.addDetailAction(actions, "\u80cc\u5305", () -> {
                this.closePanel();
                this.showBackpack();
            });
        }
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, -2);
        actionParams.bottomMargin = this.dp(6);
        card.addView((View)actions, (ViewGroup.LayoutParams)actionParams);
        LinearLayout tools = new LinearLayout((Context)this);
        tools.setOrientation(1);
        this.addDetailAction(tools, "\u6536\u85cf", this::openCollection);
        this.addDetailAction(tools, "\u5e03\u4e01\u76f8\u673a", this::openPhotoTool);
        if (this.stage > 0) {
            this.addDetailAction(tools, "\u52a8\u4f5c", this::showWarmActions);
        }
        LinearLayout.LayoutParams toolParams = new LinearLayout.LayoutParams(-1, -2);
        toolParams.topMargin = this.dp(2);
        toolParams.bottomMargin = this.dp(6);
        card.addView((View)tools, (ViewGroup.LayoutParams)toolParams);
        TextView diaryTitle = new TextView((Context)this);
        diaryTitle.setText((CharSequence)"\u6700\u8fd1\u65e5\u8bb0");
        diaryTitle.setTextSize(12.0f);
        diaryTitle.setTextColor(-7710118);
        diaryTitle.setPadding(0, this.dp(12), 0, this.dp(4));
        card.addView((View)diaryTitle);
        JSONArray items = diary.optJSONArray("items");
        int shown = 0;
        if (items != null) {
            for (int i = 0; i < items.length() && shown < 3; ++i) {
                JSONObject item = items.optJSONObject(i);
                if (item == null) continue;
                TextView line = new TextView((Context)this);
                line.setText((CharSequence)(item.optString("reason", "") + "   +" + item.optInt("amount", 0)));
                line.setTextSize(11.0f);
                line.setTextColor(-9745846);
                line.setPadding(0, this.dp(2), 0, 0);
                card.addView((View)line);
                ++shown;
            }
        }
        if (shown == 0) {
            TextView empty = new TextView((Context)this);
            empty.setText((CharSequence)"\u8fd8\u6ca1\u6709\u65e5\u8bb0");
            empty.setTextSize(11.0f);
            empty.setTextColor(-1718986150);
            card.addView((View)empty);
        }
        ScrollView detailScroll = new ScrollView((Context)this);
        detailScroll.setFillViewport(true);
        detailScroll.addView((View)card);
        this.showPanel((View)detailScroll, 330, 580);
    }

    private View statBar(String label, int value) {
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(1);
        row.setPadding(0, this.dp(4), 0, 0);
        TextView text = new TextView((Context)this);
        text.setText((CharSequence)(label + "  " + value));
        text.setTextSize(11.0f);
        text.setTextColor(-7710118);
        row.addView((View)text);
        ProgressBar bar = new ProgressBar((Context)this, null, 16842872);
        bar.setMax(100);
        bar.setProgress(Math.max(0, Math.min(100, value)));
        bar.setProgressTintList(ColorStateList.valueOf((int)-1531724));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf((int)-596758));
        row.addView((View)bar, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(6)));
        return row;
    }

    private void showToolBar() {
        this.pauseWander();
        LinearLayout card = this.card();
        card.setGravity(48);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u5de5\u5177");
        title.setTextSize(16.0f);
        title.setTextColor(-9745846);
        card.addView((View)title);
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        TextView collection = this.pill("\u6536\u85cf");
        collection.setOnClickListener(v -> {
            this.closePanel();
            this.openCollection();
        });
        row.addView((View)collection, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(40), 1.0f));
        TextView photo = this.pill("\u5e03\u4e01\u76f8\u673a");
        photo.setOnClickListener(v -> {
            this.closePanel();
            this.openPhotoTool();
        });
        row.addView((View)photo, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(40), 1.0f));
        card.addView((View)row);
        TextView weather = this.pill("\u5929\u6c14");
        weather.setOnClickListener(v -> this.showWeatherTool());
        LinearLayout.LayoutParams weatherParams = new LinearLayout.LayoutParams(-1, this.dp(40));
        weatherParams.topMargin = this.dp(6);
        card.addView((View)weather, (ViewGroup.LayoutParams)weatherParams);
        this.showPanelAt((View)card, 300, 200, 81);
    }

    private void showWeatherTool() {
        try {
            String line = this.weatherLine();
            this.weatherCardOpen = true;
            this.weatherSpokenForCard = !line.isEmpty();
            LinearLayout card = this.card();
            card.setGravity(48);
            TextView title = new TextView((Context)this);
            title.setText((CharSequence)"\u5929\u6c14");
            title.setTextSize(15.0f);
            title.setTextColor(-9745846);
            card.addView((View)title);
            this.weatherDetailView = new TextView((Context)this);
            this.weatherDetailView.setText((CharSequence)this.weatherDetailText());
            this.weatherDetailView.setTextSize(20.0f);
            this.weatherDetailView.setTextColor(-1548939);
            this.weatherDetailView.setGravity(17);
            this.weatherDetailView.setPadding(0, this.dp(8), 0, this.dp(4));
            card.addView((View)this.weatherDetailView);
            this.weatherLineView = new TextView((Context)this);
            this.weatherLineView.setText((CharSequence)(line.isEmpty() ? "\u7b49\u6211\u770b\u770b\u5929\u2026" : line));
            this.weatherLineView.setTextSize(12.0f);
            this.weatherLineView.setTextColor(-7710118);
            this.weatherLineView.setGravity(17);
            this.weatherLineView.setPadding(0, 0, 0, this.dp(4));
            card.addView((View)this.weatherLineView);
            this.showPanelAt((View)card, 260, 175, 81);
            this.weatherCardOpen = true;
            if (!line.isEmpty()) {
                this.speak(line);
                this.logChatEvent(line, "tool");
            } else {
                this.refreshWeatherForTool();
            }
        }
        catch (Throwable t) {
            this.toast("\u5929\u6c14\u5361\u6253\u4e0d\u5f00\uff0c\u7a0d\u540e\u518d\u8bd5");
        }
    }

    private String weatherDetailText() {
        if (this.weatherCondition.isEmpty()) {
            return "\u6b63\u5728\u770b\u5929\u6c14\u2026";
        }
        return (this.weatherCity.isEmpty() ? "" : this.weatherCity + " \u00b7 ") + this.weatherCondition + (this.weatherTemp == Integer.MIN_VALUE ? "" : " \u00b7 " + this.weatherTemp + "\u00b0C");
    }

    private void refreshWeatherForTool() {
        if (this.weatherLoading) {
            return;
        }
        this.weatherLoading = true;
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject(this.get("/api/weather"));
                JSONObject weather = data.optJSONObject("weather");
                if (weather == null) {
                    return;
                }
                String city = weather.optString("city", "");
                String condition = weather.optString("condition", "");
                int temperature = weather.optInt("temperature", Integer.MIN_VALUE);
                this.main.post(() -> {
                    this.weatherCity = city;
                    this.weatherCondition = condition;
                    this.weatherTemp = temperature;
                    this.weatherFetchedAt = System.currentTimeMillis();
                    this.weatherLoading = false;
                    this.updateWeatherCard();
                });
            }
            catch (Exception ignored) {
                this.main.post(() -> {
                    this.weatherLoading = false;
                });
            }
        }).start();
    }

    private void updateWeatherCard() {
        if (!this.weatherCardOpen) {
            return;
        }
        if (this.weatherDetailView != null) {
            this.weatherDetailView.setText((CharSequence)this.weatherDetailText());
        }
        String line = this.weatherLine();
        if (this.weatherLineView != null) {
            this.weatherLineView.setText((CharSequence)(line.isEmpty() ? "\u7b49\u6211\u770b\u770b\u5929\u2026" : line));
        }
        if (!line.isEmpty() && !this.weatherSpokenForCard) {
            this.weatherSpokenForCard = true;
            this.speak(line);
            this.logChatEvent(line, "tool");
        }
    }

    private void showWarmActions() {
        if (this.stage == 0) {
            this.toast("它还没长大，先陪它说说话吧");
            return;
        }
        this.pauseWander();
        LinearLayout card = this.card();
        card.setGravity(48);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"让它做点什么");
        title.setTextSize(16.0f);
        title.setTextColor(-9745846);
        card.addView((View)title);

        final String[][] emotions = new String[][]{
                {"抱抱", "hug"}, {"蹭蹭", "nuzzle"}, {"贴贴", "lean"},
                {"扒着", "cling"}, {"蹭手心", "pat"}, {"把脸埋起来", "bury"}
        };
        final String[][] daily = new String[][]{
                {"发呆", "daze"}, {"打滚", "roll"}, {"招手", "wave"},
                {"点头", "nod"}, {"看窗外", "window"}, {"等她", "wait"},
                {"偷看", "peek"}, {"小跑", "trot"}, {"跳", "hop"},
                {"看书", "read"}, {"盯着我看", "watch"}, {"伸懒腰", "stretch"},
                {"后空翻", "flip"}
        };

        LinearLayout tabs = new LinearLayout((Context)this);
        tabs.setOrientation(0);
        final TextView emotionTab = this.pill("情绪");
        final TextView dailyTab = this.pill("日常");
        emotionTab.setTextSize(11.0f);
        dailyTab.setTextSize(11.0f);
        tabs.addView((View)emotionTab, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(34), 1.0f));
        LinearLayout.LayoutParams dailyTabParams = new LinearLayout.LayoutParams(0, this.dp(34), 1.0f);
        dailyTabParams.leftMargin = this.dp(6);
        tabs.addView((View)dailyTab, (ViewGroup.LayoutParams)dailyTabParams);
        card.addView((View)tabs, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(38)));

        ScrollView actionScroll = new ScrollView((Context)this);
        final LinearLayout actionGrid = new LinearLayout((Context)this);
        actionGrid.setOrientation(1);
        actionScroll.addView((View)actionGrid);
        card.addView((View)actionScroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(250)));

        this.fillActionGrid(actionGrid, emotions);
        emotionTab.setOnClickListener(v -> {
            this.fillActionGrid(actionGrid, emotions);
            emotionTab.setTextColor(-9745846);
            dailyTab.setTextColor(-6710886);
        });
        dailyTab.setOnClickListener(v -> {
            this.fillActionGrid(actionGrid, daily);
            emotionTab.setTextColor(-6710886);
            dailyTab.setTextColor(-9745846);
        });
        emotionTab.setTextColor(-9745846);
        dailyTab.setTextColor(-6710886);

        TextView random = this.pill("随机一个");
        random.setOnClickListener(v -> {
            this.closePanel();
            String[] kinds = new String[]{"hug", "nuzzle", "lean", "cling", "pat", "bury",
                    "daze", "roll", "wave", "nod", "window", "wait", "peek", "trot", "hop",
                    "read", "watch", "stretch", "flip"};
            this.playWarmAction(kinds[this.behaviorRandom.nextInt(kinds.length)], true);
        });
        LinearLayout.LayoutParams randomParams = new LinearLayout.LayoutParams(-1, this.dp(42));
        randomParams.topMargin = this.dp(4);
        card.addView((View)random, (ViewGroup.LayoutParams)randomParams);
        this.showPanelAt((View)card, 330, 450, 81);
    }

    private void fillActionGrid(LinearLayout grid, String[][] actions) {
        grid.removeAllViews();
        for (int startIndex = 0; startIndex < actions.length; startIndex += 3) {
            LinearLayout row = new LinearLayout((Context)this);
            row.setOrientation(0);
            for (int col = 0; col < 3; ++col) {
                int index = startIndex + col;
                if (index >= actions.length) {
                    View spacer = new View((Context)this);
                    row.addView(spacer, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(42), 1.0f));
                    continue;
                }
                String[] action = actions[index];
                TextView button = this.pill(action[0]);
                button.setTextSize(11.0f);
                button.setOnClickListener(v -> {
                    this.closePanel();
                    this.playWarmAction(action[1], true);
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, this.dp(40), 1.0f);
                params.setMargins(this.dp(2), this.dp(3), this.dp(2), this.dp(3));
                row.addView((View)button, (ViewGroup.LayoutParams)params);
            }
            grid.addView((View)row);
        }
    }

    private void playWarmAction(String kind) {
        this.playWarmAction(kind, false);
    }

    private void playWarmAction(String kind, boolean userTriggered) {
        if (this.petView == null || this.hatching || this.playing || this.hidden) {
            return;
        }
        if (this.currentForm() == 0) {
            return;
        }
        if (this.warmBusy) {
            if (!userTriggered) {
                if (this.warmQueue.size() < 4) {
                    this.warmQueue.add(kind);
                }
                return;
            }
            ++this.warmToken;
            this.warmQueue.clear();
            if (this.warmAnimator != null) {
                this.warmAnimator.cancel();
                this.warmAnimator = null;
            }
            this.petView.setRotationX(0.0f);
            this.petView.setTranslationY(0.0f);
            this.petView.endManualSprite();
            this.warmBusy = false;
        }
        this.warmBusy = true;
        this.startWarmAction(kind, userTriggered);
    }

    private void startWarmAction(String kind, boolean userTriggered) {
        if (this.petView == null || this.hatching || this.playing) {
            this.finishWarmAction(-1);
            return;
        }
        int form = this.currentForm();
        if (form == 0) {
            this.finishWarmAction(-1);
            return;
        }
        String suffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "");
        int token = ++this.warmToken;
        this.recordPetAction(kind, userTriggered);
        if ("flip".equals(kind)) {
            this.playFlipAnimation(token, userTriggered);
            return;
        }
        String asset = kind + suffix;
        if (!this.petView.hasSprite(asset)) {
            this.finishWarmAction(-1);
            return;
        }
        int duration;
        if (userTriggered) {
            if ("read".equals(kind)) duration = 8000;
            else if ("watch".equals(kind)) duration = 9000;
            else if ("stretch".equals(kind)) duration = 6500;
            else if ("hug".equals(kind)) duration = 7500;
            else if ("nuzzle".equals(kind)) duration = 7000;
            else if ("lean".equals(kind)) duration = 9000;
            else if ("cling".equals(kind)) duration = 8500;
            else if ("pat".equals(kind)) duration = 7500;
            else if ("daze".equals(kind)) duration = 8000;
            else if ("roll".equals(kind)) duration = 7000;
            else if ("wave".equals(kind)) duration = 6500;
            else if ("nod".equals(kind)) duration = 6000;
            else if ("window".equals(kind)) duration = 9000;
            else if ("wait".equals(kind)) duration = 9000;
            else if ("peek".equals(kind)) duration = 7000;
            else if ("trot".equals(kind)) duration = 7000;
            else if ("hop".equals(kind)) duration = 6500;
            else if ("bury".equals(kind)) duration = 8000;
            else duration = 6000;
        } else {
            if ("bath".equals(kind)) duration = 6500;
            else if ("ask".equals(kind)) duration = 5000;
            else if ("read".equals(kind)) duration = 5500;
            else if ("watch".equals(kind)) duration = 6500;
            else if ("stretch".equals(kind)) duration = 4500;
            else if ("hug".equals(kind)) duration = 5500;
            else if ("nuzzle".equals(kind)) duration = 5000;
            else if ("lean".equals(kind)) duration = 6500;
            else if ("cling".equals(kind)) duration = 6000;
            else if ("pat".equals(kind)) duration = 5500;
            else if ("daze".equals(kind)) duration = 6000;
            else if ("roll".equals(kind)) duration = 5000;
            else if ("wave".equals(kind)) duration = 4500;
            else if ("nod".equals(kind)) duration = 4200;
            else if ("window".equals(kind)) duration = 6500;
            else if ("wait".equals(kind)) duration = 6500;
            else if ("peek".equals(kind)) duration = 5000;
            else if ("trot".equals(kind)) duration = 5000;
            else if ("hop".equals(kind)) duration = 4500;
            else if ("bury".equals(kind)) duration = 6000;
            else duration = 4500;
            duration += this.behaviorRandom.nextInt(1200);
        }
        this.petView.setSprite(asset);
        this.speakWarmLine(kind);
        this.main.postDelayed(() -> this.finishWarmAction(token), (long)duration);
    }

    private void playFlipAnimation(int token, boolean userTriggered) {
        if (this.petView == null) {
            this.finishWarmAction(-1);
            return;
        }
        int form = this.currentForm();
        String sprite = "flip" + (form == 1 ? "_baby" : (form >= 3 ? "_adult" : ""));
        if (!this.petView.hasSprite(sprite)) {
            this.finishWarmAction(-1);
            return;
        }
        this.petView.setSprite(sprite);
        this.petView.setCameraDistance((float)this.dp(8000));
        this.petView.setRotationX(0.0f);
        this.petView.setTranslationY(0.0f);
        int duration = userTriggered ? 1800 : 1400;
        android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(0.0f, 1.0f);
        animator.setDuration((long)duration);
        animator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float progress = ((Float)animation.getAnimatedValue()).floatValue();
            this.petView.setRotationX(progress * 360.0f);
            this.petView.setTranslationY((float)(-this.dp(78)) * (float)Math.sin(Math.PI * (double)progress));
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (PetService.this.warmAnimator == animation) {
                    PetService.this.warmAnimator = null;
                }
                if (PetService.this.petView != null) {
                    PetService.this.petView.setRotationX(0.0f);
                    PetService.this.petView.setTranslationY(0.0f);
                }
                PetService.this.finishWarmAction(token);
            }
        });
        this.warmAnimator = animator;
        animator.start();
    }

    private void recordPetAction(String kind, boolean userTriggered) {
        new Thread(() -> {
            try {
                org.json.JSONObject body = new org.json.JSONObject();
                body.put("kind", kind);
                body.put("source", userTriggered ? "user" : "auto");
                this.post("/api/pet/action", body.toString());
            } catch (Exception ignored) {
            }
        }).start();
    }

    private String petEmotionLabel(String emotion) {
        if ("happy".equals(emotion)) return "开心";
        if ("shy".equals(emotion)) return "害羞";
        if ("clingy".equals(emotion)) return "黏人";
        if ("sleepy".equals(emotion)) return "困";
        return "安静";
    }

    private void setPetEmotion(String emotion, TextView label) {
        new Thread(() -> {
            try {
                org.json.JSONObject body = new org.json.JSONObject();
                body.put("emotion", emotion);
                this.post("/api/pet/emotion", body.toString());
                this.refresh();
                this.main.post(() -> {
                    label.setText((CharSequence)("它现在：" + this.petEmotionLabel(emotion)));
                    this.toast("它现在" + this.petEmotionLabel(emotion));
                });
            } catch (Exception e) {
                this.main.post(() -> this.toast("没换成，再试一次"));
            }
        }).start();
    }

    private void drawEmotionDot() {
    }

    private void finishWarmAction(int token) {
        if (token >= 0 && token != this.warmToken) {
            return;
        }
        if (this.petView != null && !this.hatching && !this.playing) {
            this.petView.endManualSprite();
        }
        this.warmBusy = false;
        String next = this.warmQueue.poll();
        if (next != null) {
            this.warmBusy = true;
            this.startWarmAction(next, false);
        }
    }

    private void openCollection() {
        this.closePanel();
        this.closeMenu();
        this.collectionType = "wardrobe";
        this.collectionFull = false;
        this.showCollectionOverlay();
    }

    private void showCollectionOverlay() {
        String[][] types;
        boolean wasFull = this.collectionFull;
        this.closeCollectionOverlay();
        this.collectionFull = wasFull;
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(12), this.dp(10), this.dp(12), this.dp(10));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(20));
        background.setColor(-1805);
        background.setStroke(this.dp(1), 869895336);
        card.setBackground((Drawable)background);
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)(this.collectionFull ? "\u6536\u85cf\u7ba1\u7406" : "\u6536\u85cf"));
        title.setTextSize(17.0f);
        title.setTextColor(-9745846);
        header.addView((View)title, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(32), 1.0f));
        if (!this.collectionFull) {
            TextView expand = new TextView((Context)this);
            expand.setText((CharSequence)"\u26f6");
            expand.setTextSize(20.0f);
            expand.setTextColor(-1548939);
            expand.setGravity(17);
            expand.setOnClickListener(v -> this.openCollectionFull());
            header.addView((View)expand, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(40), this.dp(32)));
        } else {
            TextView add = new TextView((Context)this);
            add.setText((CharSequence)"\uff0b");
            add.setTextSize(24.0f);
            add.setTextColor(-1548939);
            add.setGravity(17);
            add.setOnClickListener(v -> this.showCollectionEditor(null));
            header.addView((View)add, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(40), this.dp(32)));
        }
        TextView close = new TextView((Context)this);
        close.setText((CharSequence)"\u00d7");
        close.setTextSize(22.0f);
        close.setTextColor(-7710118);
        close.setGravity(17);
        close.setOnClickListener(v -> this.closeCollectionOverlay());
        header.addView((View)close, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(32), this.dp(32)));
        card.addView((View)header);
        LinearLayout tabs = new LinearLayout((Context)this);
        tabs.setOrientation(0);
        for (String[] type : types = new String[][]{{"wardrobe", "\u8863\u67dc"}, {"cosmetics", "\u5316\u5986"}, {"camera", "\u76f8\u673a"}}) {
            TextView tab = new TextView((Context)this);
            tab.setText((CharSequence)type[1]);
            tab.setTextSize(11.0f);
            tab.setGravity(17);
            tab.setTextColor(type[0].equals(this.collectionType) ? -1548939 : -7710118);
            tab.setAlpha(type[0].equals(this.collectionType) ? 1.0f : 0.5f);
            tab.setOnClickListener(v -> {
                this.collectionType = type[0];
                this.showCollectionOverlay();
            });
            tabs.addView((View)tab, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(30), 1.0f));
        }
        card.addView((View)tabs);
        ScrollView scroll = new ScrollView((Context)this);
        this.collectionList = new LinearLayout((Context)this);
        this.collectionList.setOrientation(1);
        scroll.addView((View)this.collectionList, new ViewGroup.LayoutParams(-1, -2));
        card.addView((View)scroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.collectionList.addView((View)this.hintText("\u52a0\u8f7d\u4e2d\u2026"));
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(this.collectionFull ? -1 : Math.min(this.dp(330), this.getResources().getDisplayMetrics().widthPixels - this.dp(20)), this.collectionFull ? -1 : Math.min(this.dp(460), this.getResources().getDisplayMetrics().heightPixels - this.dp(100)), this.overlayType(), 296, -3);
        params.gravity = this.collectionFull ? 0x800033 : 17;
        this.windowManager.addView((View)card, (ViewGroup.LayoutParams)params);
        this.collectionOverlay = card;
        new Thread(() -> {
            try {
                String raw = this.get("/api/collections?type=" + this.collectionType);
                JSONObject data = new JSONObject(raw);
                JSONArray items = data.optJSONArray("items");
                JSONArray status = data.optJSONArray("statuses");
                this.main.post(() -> {
                    this.collectionStatuses = status;
                    this.renderCollectionOverlay(items);
                });
            }
            catch (Exception e) {
                this.main.post(() -> {
                    if (this.collectionList != null) {
                        this.collectionList.removeAllViews();
                        this.collectionList.addView((View)this.hintText("\u6536\u85cf\u8bfb\u53d6\u5931\u8d25"));
                    }
                });
            }
        }).start();
    }

    private void renderCollectionOverlay(JSONArray items) {
        if (this.collectionList == null) {
            return;
        }
        if (this.collectionFull) {
            this.renderCollectionFull(items);
            return;
        }
        this.collectionList.removeAllViews();
        if (items == null || items.length() == 0) {
            this.collectionList.addView((View)this.hintText("\u8fd8\u6ca1\u6709\u6536\u85cf\n\u70b9 \u26f6 \u53bb\u6dfb\u52a0"));
            return;
        }
        LinearLayout row = null;
        for (int i = 0; i < items.length(); ++i) {
            JSONObject item;
            if (i % 2 == 0) {
                row = new LinearLayout((Context)this);
                row.setOrientation(0);
                this.collectionList.addView((View)row);
            }
            if ((item = items.optJSONObject(i)) == null) continue;
            LinearLayout cell = new LinearLayout((Context)this);
            cell.setOrientation(1);
            cell.setOnClickListener(v -> this.openCollectionFull());
            ImageView image = new ImageView((Context)this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackgroundColor(-3851);
            cell.addView((View)image, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(132)));
            this.loadCollectionImage(item.optString("image", ""), image);
            TextView name = new TextView((Context)this);
            name.setText((CharSequence)item.optString("name", "\u672a\u547d\u540d"));
            name.setTextSize(11.0f);
            name.setTextColor(-10861500);
            name.setMaxLines(1);
            name.setGravity(17);
            name.setPadding(0, this.dp(5), 0, this.dp(5));
            cell.addView((View)name);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            lp.setMargins(this.dp(3), this.dp(3), this.dp(3), this.dp(7));
            row.addView((View)cell, (ViewGroup.LayoutParams)lp);
        }
    }

    private void renderCollectionFull(JSONArray items) {
        this.collectionList.removeAllViews();
        this.collectionList.setPadding(this.dp(16), this.dp(10), this.dp(16), this.dp(20));
        if (items == null || items.length() == 0) {
            this.collectionList.addView((View)this.hintText("\u8fd8\u6ca1\u6709\u6536\u85cf"));
            return;
        }
        for (int i = 0; i < items.length(); ++i) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            LinearLayout row = new LinearLayout((Context)this);
            row.setOrientation(0);
            row.setGravity(16);
            row.setPadding(this.dp(8), this.dp(8), this.dp(8), this.dp(8));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius((float)this.dp(14));
            bg.setColor(-1);
            bg.setStroke(this.dp(1), 531201115);
            row.setBackground((Drawable)bg);
            ImageView image = new ImageView((Context)this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackgroundColor(-3851);
            row.addView((View)image, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(84), this.dp(84)));
            this.loadCollectionImage(item.optString("image", ""), image);
            LinearLayout info = new LinearLayout((Context)this);
            info.setOrientation(1);
            info.setPadding(this.dp(12), 0, 0, 0);
            TextView name = new TextView((Context)this);
            name.setText((CharSequence)item.optString("name", "\u672a\u547d\u540d"));
            name.setTextSize(16.0f);
            name.setTextColor(-11912646);
            info.addView((View)name);
            TextView price = new TextView((Context)this);
            price.setText((CharSequence)("\u00a5" + item.optDouble("price", 0.0) + "  \u00b7  " + item.optString("category", "\u672a\u5206\u7c7b")));
            price.setTextSize(11.0f);
            price.setTextColor(-7710118);
            price.setPadding(0, this.dp(4), 0, 0);
            info.addView((View)price);
            TextView status = new TextView((Context)this);
            status.setText((CharSequence)("\u25cf " + this.statusName(item.optString("statusId", "owned")) + (item.optBoolean("private") ? "  \u00b7  \u79c1\u5bc6" : "")));
            status.setTextSize(11.0f);
            status.setTextColor(-1548939);
            status.setPadding(0, this.dp(4), 0, 0);
            info.addView((View)status);
            row.addView((View)info, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(84), 1.0f));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = this.dp(8);
            row.setOnClickListener(v -> this.showCollectionEditor(item));
            this.collectionList.addView((View)row, (ViewGroup.LayoutParams)lp);
        }
    }

    private String statusName(String id) {
        if (this.collectionStatuses != null) {
            for (int i = 0; i < this.collectionStatuses.length(); ++i) {
                JSONObject status = this.collectionStatuses.optJSONObject(i);
                if (status == null || !id.equals(status.optString("id"))) continue;
                return status.optString("name", "\u5df2\u62e5\u6709");
            }
        }
        return "\u5df2\u62e5\u6709";
    }

    private TextView hintText(String text) {
        TextView hint = new TextView((Context)this);
        hint.setText((CharSequence)text);
        hint.setTextSize(12.0f);
        hint.setTextColor(-1718986150);
        hint.setGravity(17);
        hint.setPadding(0, this.dp(30), 0, 0);
        return hint;
    }

    private void loadCollectionImage(String url, ImageView view) {
        if (url == null || url.isEmpty()) {
            return;
        }
        Bitmap cached = this.collectionImages.get(url);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        new Thread(() -> {
            try {
                String full = url.startsWith("http") ? url : Config.BASE + url;
                Bitmap bitmap = BitmapFactory.decodeStream((InputStream)new URL(full).openStream());
                if (bitmap == null) {
                    return;
                }
                this.collectionImages.put(url, bitmap);
                this.main.post(() -> view.setImageBitmap(bitmap));
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private void showCollectionEditor(JSONObject item) {
        this.closeCollectionOverlay();
        this.closeCollectionEditor();
        this.editingCollectionItem = item;
        this.pickedImageUri = null;
        LinearLayout root = new LinearLayout((Context)this);
        root.setOrientation(1);
        root.setPadding(this.dp(16), this.dp(12), this.dp(16), this.dp(12));
        root.setBackgroundColor(-1805);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout form = new LinearLayout((Context)this);
        form.setOrientation(1);
        scroll.addView((View)form);
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)(item == null ? "\u6dfb\u52a0\u6536\u85cf" : "\u7f16\u8f91\u6536\u85cf"));
        title.setTextSize(20.0f);
        title.setTextColor(-9745846);
        header.addView((View)title, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(38), 1.0f));
        TextView close = new TextView((Context)this);
        close.setText((CharSequence)"\u00d7");
        close.setTextSize(24.0f);
        close.setTextColor(-7710118);
        close.setGravity(17);
        close.setOnClickListener(v -> {
            this.closeCollectionEditor();
            this.collectionFull = true;
            this.showCollectionOverlay();
        });
        header.addView((View)close, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(36), this.dp(38)));
        form.addView((View)header);
        this.editorImage = new ImageView((Context)this);
        this.editorImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        this.editorImage.setBackgroundColor(-3851);
        form.addView((View)this.editorImage, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(180)));
        if (item != null) {
            this.loadCollectionImage(item.optString("image", ""), this.editorImage);
        }
        Button pick = new Button((Context)this);
        pick.setText((CharSequence)"\u9009\u62e9\u7167\u7247");
        pick.setOnClickListener(v -> {
            Intent intent = new Intent((Context)this, ImagePickActivity.class);
            intent.addFlags(0x10000000);
            this.startActivity(intent);
        });
        form.addView((View)pick);
        EditText name = this.addCollectionField(form, "\u540d\u5b57", item == null ? "" : item.optString("name", ""));
        EditText price = this.addCollectionField(form, "\u4ef7\u683c\uff08\u53ef\u7a7a\uff09", item == null ? "" : String.valueOf(item.optDouble("price", 0.0)));
        EditText category = "wardrobe".equals(this.collectionType) ? this.addCollectionField(form, "\u5206\u7c7b\uff08Lo\u88d9 / \u978b / \u5176\u4ed6\uff09", item == null ? "" : item.optString("category", "")) : null;
        EditText note = this.addCollectionField(form, "\u5907\u6ce8", item == null ? "" : item.optString("note", ""));
        String[] statusId = new String[]{item == null ? "owned" : item.optString("statusId", "owned")};
        String[] statusName = new String[]{this.statusName(statusId[0])};
        Button statusButton = new Button((Context)this);
        statusButton.setText((CharSequence)(statusName[0] + "  \u25be"));
        statusButton.setOnClickListener(v -> {
            JSONObject next;
            if (this.collectionStatuses == null || this.collectionStatuses.length() == 0) {
                return;
            }
            int current = 0;
            for (int i = 0; i < this.collectionStatuses.length(); ++i) {
                JSONObject status = this.collectionStatuses.optJSONObject(i);
                if (status == null || !statusId[0].equals(status.optString("id"))) continue;
                current = i;
                break;
            }
            if ((next = this.collectionStatuses.optJSONObject((current + 1) % this.collectionStatuses.length())) != null) {
                statusId[0] = next.optString("id", "owned");
                statusName[0] = next.optString("name", "\u5df2\u62e5\u6709");
                statusButton.setText((CharSequence)(statusName[0] + "  \u25be"));
            }
        });
        form.addView((View)statusButton);
        CheckBox privateBox = new CheckBox((Context)this);
        privateBox.setText((CharSequence)"\u79c1\u5bc6\uff08keeper \u770b\u4e0d\u5230\uff09");
        privateBox.setChecked(item != null && item.optBoolean("private"));
        form.addView((View)privateBox);
        LinearLayout buttons = new LinearLayout((Context)this);
        buttons.setOrientation(0);
        Button save = new Button((Context)this);
        save.setText((CharSequence)"\u4fdd\u5b58");
        save.setOnClickListener(v -> {
            String nameText = name.getText().toString().trim();
            if (nameText.isEmpty()) {
                this.toast("\u540d\u5b57\u4e0d\u80fd\u7a7a");
                return;
            }
            if (this.pickedImageUri == null && (item == null || item.optString("image", "").isEmpty())) {
                this.toast("\u5148\u9009\u4e00\u5f20\u7167\u7247");
                return;
            }
            this.closeCollectionEditor();
            this.saveCollectionItem(item, nameText, price.getText().toString(), category == null ? "" : category.getText().toString(), note.getText().toString(), statusId[0], privateBox.isChecked());
        });
        buttons.addView((View)save, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(46), 1.0f));
        if (item != null) {
            Button delete = new Button((Context)this);
            delete.setText((CharSequence)"\u5220\u9664");
            delete.setOnClickListener(v -> {
                this.closeCollectionEditor();
                this.deleteCollectionItem(item.optInt("id", 0));
            });
            buttons.addView((View)delete, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(46), 1.0f));
        }
        Button cancel = new Button((Context)this);
        cancel.setText((CharSequence)"\u53d6\u6d88");
        cancel.setOnClickListener(v -> {
            this.closeCollectionEditor();
            this.collectionFull = true;
            this.showCollectionOverlay();
        });
        buttons.addView((View)cancel, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(46), 1.0f));
        form.addView((View)buttons);
        root.addView((View)scroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, this.overlayType(), 256, -3);
        params.gravity = 0x800033;
        params.softInputMode = 16;
        this.windowManager.addView((View)root, (ViewGroup.LayoutParams)params);
        this.collectionEditor = root;
    }

    private EditText addCollectionField(LinearLayout form, String hint, String value) {
        EditText field = new EditText((Context)this);
        field.setHint((CharSequence)hint);
        field.setText((CharSequence)value);
        field.setTextSize(14.0f);
        form.addView((View)field);
        return field;
    }

    private void saveCollectionItem(JSONObject item, String name, String priceText, String category, String note, String statusId, boolean privateItem) {
        new Thread(() -> {
            try {
                String image;
                String string = image = item == null ? "" : item.optString("image", "");
                if (this.pickedImageUri != null) {
                    image = this.uploadCollectionImage(this.pickedImageUri);
                }
                JSONObject body = new JSONObject();
                body.put("type", (Object)this.collectionType);
                body.put("name", (Object)name);
                body.put("price", this.parseCollectionPrice(priceText));
                body.put("category", (Object)category);
                body.put("note", (Object)note);
                body.put("statusId", (Object)statusId);
                body.put("private", privateItem);
                body.put("image", (Object)image);
                if (item != null) {
                    body.put("id", item.optInt("id", 0));
                }
                this.postLong("/api/collections", body.toString());
                this.main.post(() -> {
                    this.toast("\u5df2\u4fdd\u5b58");
                    this.collectionFull = true;
                    this.showCollectionOverlay();
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u4fdd\u5b58\u5931\u8d25\uff1a" + e.getMessage()));
            }
        }).start();
    }

    private String uploadCollectionImage(Uri uri) throws Exception {
        int height;
        Bitmap bitmap;
        try (InputStream input = this.getContentResolver().openInputStream(uri);){
            bitmap = BitmapFactory.decodeStream((InputStream)input);
        }
        if (bitmap == null) {
            throw new Exception("\u56fe\u7247\u8bfb\u4e0d\u51fa\u6765");
        }
        int max = 1400;
        int width = bitmap.getWidth();
        float scale = Math.min(1.0f, (float)max / (float)Math.max(width, height = bitmap.getHeight()));
        if (scale < 1.0f) {
            bitmap = Bitmap.createScaledBitmap((Bitmap)bitmap, (int)Math.round((float)width * scale), (int)Math.round((float)height * scale), (boolean)true);
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, (OutputStream)output);
        JSONObject body = new JSONObject();
        body.put("data", (Object)Base64.encodeToString((byte[])output.toByteArray(), (int)2));
        String raw = this.postLong("/api/collections/upload", body.toString());
        return new JSONObject(raw).optString("url", "");
    }

    private double parseCollectionPrice(String value) {
        try {
            return Double.parseDouble(value.trim());
        }
        catch (Exception e) {
            return 0.0;
        }
    }

    private void deleteCollectionItem(int id) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("id", id);
                this.postLong("/api/collections/delete", body.toString());
                this.main.post(() -> {
                    this.collectionFull = true;
                    this.showCollectionOverlay();
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u5220\u9664\u5931\u8d25\uff1a" + e.getMessage()));
            }
        }).start();
    }

    private void closeCollectionEditor() {
        if (this.collectionEditor != null) {
            try {
                this.windowManager.removeView(this.collectionEditor);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.collectionEditor = null;
        this.editorImage = null;
        this.editingCollectionItem = null;
        this.pickedImageUri = null;
    }

    private void openCollectionFull() {
        this.collectionFull = true;
        this.showCollectionOverlay();
    }

    private void closeCollectionOverlay() {
        if (this.collectionOverlay != null) {
            try {
                this.windowManager.removeView(this.collectionOverlay);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.collectionOverlay = null;
        this.collectionList = null;
        this.collectionFull = false;
    }

    private void openPhotoTool() {
        this.closePanel();
        try {
            Intent intent = new Intent((Context)this, PhotoToolActivity.class);
            intent.addFlags(0x10000000);
            this.startActivity(intent);
        }
        catch (Exception e) {
            this.toast("\u6539\u56fe\u6253\u4e0d\u5f00");
        }
    }

    private void addDetailAction(LinearLayout row, String text, Runnable action) {
        TextView view = this.pill(text);
        view.setTextSize(12.0f);
        view.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, this.dp(38));
        params.setMargins(0, this.dp(2), 0, this.dp(2));
        row.addView((View)view, (ViewGroup.LayoutParams)params);
    }

    private String moodLabel(int mood) {
        if (mood >= 85) {
            return "\u8d85\u5f00\u5fc3";
        }
        if (mood >= 65) {
            return "\u5f00\u5fc3";
        }
        if (mood >= 45) {
            return "\u4e00\u822c";
        }
        if (mood >= 25) {
            return "\u6709\u70b9\u4f4e\u843d";
        }
        return "\u59d4\u5c48";
    }

    private void editName(JSONObject profile) {
        EditText input = new EditText((Context)this);
        input.setText((CharSequence)profile.optString("name", "\u56e2\u5b50"));
        input.setSelection(input.getText().length());
        input.setSingleLine(true);
        AlertDialog dialog = new AlertDialog.Builder((Context)this).setTitle((CharSequence)"\u6539\u540d\u5b57\uff081\u20138 \u4e2a\u5b57\uff09").setView((View)input).setPositiveButton((CharSequence)"\u4fdd\u5b58", (d, which) -> {
            String value = input.getText().toString().trim();
            if (value.length() < 1 || value.length() > 8) {
                this.toast("\u540d\u5b57\u8981 1\u20138 \u4e2a\u5b57");
                return;
            }
            this.saveProfile("{\"name\":\"" + this.jsonEscape(value) + "\"}");
        }).setNegativeButton((CharSequence)"\u53d6\u6d88", null).create();
        this.showOverlayDialog(dialog);
    }

    private void editBio(JSONObject profile) {
        EditText input = new EditText((Context)this);
        input.setText((CharSequence)profile.optString("bio", ""));
        input.setSelection(input.getText().length());
        input.setSingleLine(false);
        input.setMaxLines(3);
        AlertDialog dialog = new AlertDialog.Builder((Context)this).setTitle((CharSequence)"\u6539\u7b80\u4ecb\uff08\u6700\u591a 40 \u4e2a\u5b57\uff09").setView((View)input).setPositiveButton((CharSequence)"\u4fdd\u5b58", (d, which) -> {
            String value = input.getText().toString().trim();
            if (value.length() > 40) {
                this.toast("\u7b80\u4ecb\u6700\u591a 40 \u4e2a\u5b57");
                return;
            }
            this.saveProfile("{\"bio\":\"" + this.jsonEscape(value) + "\"}");
        }).setNegativeButton((CharSequence)"\u53d6\u6d88", null).create();
        this.showOverlayDialog(dialog);
    }

    private void editAvatar() {
        CharSequence[] labels = new String[]{"\u86cb\u58f3", "\u5e7c\u5e74", "\u9752\u5e74", "\u5b8c\u5168\u4f53"};
        String[] values = new String[]{"egg", "bunny", "girl", "adult"};
        AlertDialog dialog = new AlertDialog.Builder((Context)this).setTitle((CharSequence)"\u6362\u5934\u50cf").setItems(labels, (d, which) -> this.saveProfile("{\"avatar\":\"" + values[which] + "\"}")).setNegativeButton((CharSequence)"\u53d6\u6d88", null).create();
        this.showOverlayDialog(dialog);
    }

    private String formLabel(int form) {
        if (form >= 3) {
            return "\u5b8c\u5168\u4f53";
        }
        if (form == 2) {
            return "\u9752\u5e74\u671f";
        }
        if (form == 1) {
            return "\u5e7c\u5e74\u671f";
        }
        return "\u86cb\u58f3\u671f";
    }

    private void editForm(int stage) {
        String[] allLabels = new String[]{"\u86cb\u58f3\u671f", "\u5e7c\u5e74\u671f", "\u9752\u5e74\u671f", "\u5b8c\u5168\u4f53"};
        CharSequence[] labels = new String[stage + 1];
        System.arraycopy(allLabels, 0, labels, 0, stage + 1);
        AlertDialog dialog = new AlertDialog.Builder((Context)this).setTitle((CharSequence)"\u5207\u6362\u5df2\u89e3\u9501\u5f62\u6001").setItems(labels, (d, which) -> this.saveProfile("{\"form\":" + which + "}")).setNegativeButton((CharSequence)"\u53d6\u6d88", null).create();
        this.showOverlayDialog(dialog);
    }

    private String personalityLabel(String value) {
        if ("calm".equals(value)) {
            return "\u9ad8\u51b7";
        }
        if ("chatty".equals(value)) {
            return "\u8bdd\u75e8";
        }
        return "\u6e29\u548c";
    }

    private void editPersonality(JSONObject profile) {
        CharSequence[] labels = new String[]{"\u9ad8\u51b7", "\u6e29\u548c", "\u8bdd\u75e8"};
        String[] values = new String[]{"calm", "warm", "chatty"};
        AlertDialog dialog = new AlertDialog.Builder((Context)this).setTitle((CharSequence)"\u5b83\u8bf4\u8bdd\u7684\u65b9\u5f0f").setItems(labels, (d, which) -> this.saveProfile("{\"personality\":\"" + values[which] + "\"}")).setNegativeButton((CharSequence)"\u53d6\u6d88", null).create();
        this.showOverlayDialog(dialog);
    }

    private void showOverlayDialog(AlertDialog dialog) {
        try {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setType(this.overlayType());
            }
            dialog.show();
        }
        catch (Exception e) {
            this.toast("\u6253\u4e0d\u5f00\u8f93\u5165\u6846");
        }
    }

    private String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private void saveProfile(String json) {
        new Thread(() -> {
            try {
                this.post("/api/profile", json);
                this.main.post(() -> {
                    this.profileFetchedAt = 0L;
                    this.toast("\u6539\u597d\u4e86");
                    this.showPetDetail();
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u4fdd\u5b58\u5931\u8d25"));
            }
        }).start();
    }

    private void touchPet() {
        new Thread(() -> {
            try {
                this.post("/api/touch", "{}");
                this.refresh();
                this.main.post(() -> {
                    this.feedback();
                    this.petBounce();
                    this.toast("\u5b83\u8e6d\u4e86\u8e6d\u4f60");
                    this.showPetDetail();
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u5b83\u6ca1\u7406\u4f60"));
            }
        }).start();
    }

    private void petBounce() {
        if (this.petView == null) {
            return;
        }
        this.petView.animate().scaleX(1.06f).scaleY(0.94f).setDuration(120L).withEndAction(() -> this.petView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(160L).start()).start();
    }

    private void playEat(String foodId) {
        if (this.petView == null || this.hatching || this.playing) {
            return;
        }
        int form = this.currentForm();
        if (form == 0) {
            return;
        }
        String kind = "eat";
        if (foodId != null && foodId.contains("milktea")) {
            kind = "drink";
        } else if (foodId != null && foodId.contains("strawberry")) {
            kind = "strawberry";
        }
        String suffix = form == 1 ? "_baby" : (form >= 3 ? "_adult" : "");
        String asset = kind + suffix;
        if (!this.petView.hasSprite(asset)) {
            asset = "eat" + suffix;
        }
        int token = ++this.eatToken;
        this.petView.setSprite(asset);
        this.main.postDelayed(() -> {
            if (token == this.eatToken && !this.hatching && !this.playing) {
                this.petView.endManualSprite();
            }
        }, 1200L);
    }

    private void playSleep() {
        if (this.petView == null || this.hatching || this.playing || this.stage == 0) {
            return;
        }
        this.sleeping = true;
        this.pauseWander();
        this.petView.setMoving(false);
        int form = this.currentForm();
        String asset = form == 1 ? "sleep_baby" : (form >= 3 ? "sleep_adult" : "sleep");
        this.petView.setSprite(asset);
        this.main.postDelayed(() -> {
            if (this.sleeping) {
                this.sleeping = false;
                this.petView.endManualSprite();
                this.scheduleWander();
            }
        }, 15000L);
    }

    private long nextBehaviorDelay() {
        return (long)((15 + this.behaviorRandom.nextInt(16)) * 60) * 1000L;
    }

    private int currentForm() {
        return this.displayForm >= 0 ? Math.min(this.displayForm, this.stage) : this.stage;
    }

    private void maybeAutoBehavior() {
        if (this.destroyed || this.hidden || this.behaviorDeciding || this.chatSession) {
            return;
        }
        if (this.chatRoot != null || this.menuOpen || this.panelOpen || this.playing || this.hatching) {
            return;
        }
        if (this.showingPoint || this.showingMessage || this.speechBubble != null || this.inviteBubble != null) {
            return;
        }
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power != null && !power.isInteractive()) {
            return;
        }
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(11);
        if (hour < 6) {
            return;
        }
        if (hour != this.behaviorHour) {
            this.behaviorHour = hour;
            this.behaviorCount = 0;
        }
        if (this.behaviorCount >= 3) {
            return;
        }
        if (System.currentTimeMillis() - this.lastBehaviorAt < 900000L) {
            return;
        }
        ArrayList<String> choices = new ArrayList<String>();
        if (this.roam && hour < 23) {
            if (this.propMap.containsKey("swing")) {
                choices.add("swing");
            }
            if (this.propMap.containsKey("ball")) {
                choices.add("ball");
            }
        }
        choices.add("sit");
        choices.add("wander");
        if (hour >= 23) {
            choices.add("sleep");
        }
        this.behaviorDeciding = true;
        JSONObject body = new JSONObject();
        try {
            JSONArray allowed = new JSONArray();
            for (String string : choices) {
                allowed.put((Object)string);
            }
            JSONArray placed = new JSONArray();
            for (String id : this.propMap.keySet()) {
                placed.put((Object)id);
            }
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("hour", hour);
            jSONObject.put("minute", calendar.get(12));
            jSONObject.put("stage", this.stage);
            jSONObject.put("mood", this.moodValue);
            jSONObject.put("satiety", this.satietyValue);
            jSONObject.put("roam", this.roam);
            jSONObject.put("placed", (Object)placed);
            body.put("allowed", (Object)allowed);
            body.put("context", (Object)jSONObject);
        }
        catch (Exception e) {
            this.behaviorDeciding = false;
            return;
        }
        String payload = body.toString();
        new Thread(() -> {
            try {
                String json = this.post("/api/behavior/decide", payload);
                JSONObject data = new JSONObject(json);
                String action = data.optString("action", "");
                String say = data.optString("say", "");
                if (!choices.contains(action)) {
                    action = (String)choices.get(this.behaviorRandom.nextInt(choices.size()));
                    say = "";
                }
                String finalAction = action;
                String finalSay = say;
                this.main.post(() -> this.executeBehavior(finalAction, finalSay));
            }
            catch (Exception e) {
                String action = (String)choices.get(this.behaviorRandom.nextInt(choices.size()));
                this.main.post(() -> this.executeBehavior(action, ""));
            }
        }).start();
    }

    private void executeBehavior(String action, String say) {
        String line;
        this.behaviorDeciding = false;
        this.lastBehaviorAt = System.currentTimeMillis();
        ++this.behaviorCount;
        boolean speak = this.behaviorRandom.nextBoolean();
        String string = line = say == null ? "" : say.trim();
        if (line.isEmpty()) {
            line = this.behaviorLine(action);
        }
        String speech = line;
        if ("sleep".equals(action)) {
            if (speak) {
                this.showSpeechBubble(speech, 3000);
            }
            this.playSleep();
            return;
        }
        if ("swing".equals(action) || "ball".equals(action)) {
            Prop prop = this.propMap.get(action);
            if (prop != null) {
                if (speak) {
                    this.main.postDelayed(() -> this.showSpeechBubble(speech, 3000), 700L);
                }
                this.playWith(prop);
                return;
            }
            action = "sit";
        }
        if (speak) {
            this.showSpeechBubble(speech, 3000);
        }
        if ("sit".equals(action)) {
            this.pauseWander();
            this.petView.setMoving(false);
            this.main.postDelayed(this::scheduleWander, 8000L);
        } else {
            this.main.post(this.wanderTask);
        }
    }

    private String behaviorLine(String action) {
        if ("swing".equals(action)) {
            return "\u6211\u53bb\u8361\u4f1a\u513f\u79cb\u5343\u3002";
        }
        if ("ball".equals(action)) {
            return "\u7403\u7403\uff0c\u6211\u6765\u5566\u3002";
        }
        if ("sit".equals(action)) {
            return "\u5750\u4e00\u4f1a\u513f\u3002";
        }
        if ("sleep".equals(action)) {
            return "\u6211\u6709\u70b9\u56f0\u4e86\u2026";
        }
        return "\u8d70\u8d70\u3002";
    }

    private void maybeInviteChat() {
        if (this.destroyed || this.hidden || this.inviting) {
            return;
        }
        if (this.chatRoot != null || this.menuOpen || this.panelOpen || this.playing || this.hatching) {
            return;
        }
        if (this.showingPoint || this.showingMessage || this.speechBubble != null || this.inviteBubble != null) {
            return;
        }
        PowerManager power = (PowerManager)this.getSystemService("power");
        if (power != null && !power.isInteractive()) {
            return;
        }
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(11);
        if (hour < 6 || hour >= 23) {
            return;
        }
        String today = this.dayKey();
        int count = this.prefs.getInt("inviteCount", 0);
        if (!today.equals(this.prefs.getString("inviteDay", ""))) {
            count = 0;
            this.prefs.edit().putString("inviteDay", today).putInt("inviteCount", 0).apply();
        }
        if (count >= 2) {
            return;
        }
        long last = this.prefs.getLong("lastInviteAt", 0L);
        if (System.currentTimeMillis() - last < 5400000L) {
            return;
        }
        this.inviting = true;
        int nextCount = count + 1;
        new Thread(() -> {
            try {
                String json = this.post("/api/chat/invite", "{}");
                JSONObject data = new JSONObject(json);
                boolean ok = data.optBoolean("ok", false);
                JSONObject message = data.optJSONObject("message");
                String text = message == null ? "" : message.optString("text", "");
                this.main.post(() -> {
                    this.inviting = false;
                    if (!ok || text.isEmpty()) {
                        return;
                    }
                    this.prefs.edit().putLong("lastInviteAt", System.currentTimeMillis()).putString("inviteDay", today).putInt("inviteCount", nextCount).apply();
                    this.showInviteBubble(text);
                });
            }
            catch (Exception e) {
                this.main.post(() -> {
                    this.inviting = false;
                });
            }
        }).start();
    }

    private void showInviteBubble(String text) {
        if (this.hidden || this.chatRoot != null || this.petView == null || this.petView.getParent() == null) {
            return;
        }
        this.dismissInviteBubble();
        String content = text;
        if (content.length() > 60) {
            content = content.substring(0, 60) + "\u2026";
        }
        PetBubbleView bubble = new PetBubbleView((Context)this, content);
        bubble.measure(0, 0);
        int width = bubble.getMeasuredWidth();
        int height = bubble.getMeasuredHeight();
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int petWidth = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int x = this.petParams.x + petWidth / 2 - width / 2;
        int y = this.petParams.y - height - this.dp(6);
        x = Math.max(0, Math.min(x, screenWidth - width));
        y = Math.max(this.dp(30), y);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(width, height, this.overlayType(), 8, -3);
        params.gravity = 0x800033;
        params.x = x;
        params.y = y;
        bubble.setOnClickListener(v -> {
            this.dismissInviteBubble();
            this.showChat();
        });
        bubble.setAlpha(0.0f);
        bubble.setScaleX(0.7f);
        bubble.setScaleY(0.7f);
        this.windowManager.addView((View)bubble, (ViewGroup.LayoutParams)params);
        this.inviteBubble = bubble;
        bubble.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(200L).start();
        this.main.postDelayed(this.inviteDismissTask, 12000L);
        this.feedback();
    }

    private void dismissInviteBubble() {
        this.main.removeCallbacks(this.inviteDismissTask);
        if (this.inviteBubble != null) {
            try {
                this.windowManager.removeView((View)this.inviteBubble);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.inviteBubble = null;
        }
    }

    private void showChat() {
        if (this.chatRoot != null) {
            return;
        }
        this.chatSession = true;
        this.chatUnread = false;
        this.chatThread = "pet";
        this.chatSending = false;
        this.chatExpanded = false;
        this.dismissInviteBubble();
        this.pauseWander();
        this.closeMenu();
        if (this.panelOpen) {
            this.closePanel();
        }
        this.dismissSpeechBubble();
        if (this.showingPoint) {
            this.dismissPointBubble();
        }
        if (this.showingMessage) {
            this.dismissMessageBubble();
        }
        this.buildChatView();
        this.loadChatConfig();
        this.loadPetChat();
        this.chatInput.requestFocus();
        this.chatInput.postDelayed(() -> {
            try {
                InputMethodManager imm = (InputMethodManager)this.getSystemService("input_method");
                if (imm != null) {
                    imm.showSoftInput((View)this.chatInput, 1);
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }, 250L);
    }

    private void buildChatView() {
        this.chatRoot = new FrameLayout((Context)this);
        this.chatRoot.setBackgroundColor(0);
        this.chatRoot.setFocusableInTouchMode(true);
        this.chatRoot.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
                this.closeChat();
                return true;
            }
            return false;
        });
        this.chatCard = new LinearLayout((Context)this);
        this.chatCard.setOrientation(1);
        this.chatCard.setOnClickListener(v -> { });
        this.chatDragX = 0f;
        this.chatDragY = 0f;
        this.chatCard.setPadding(this.dp(12), this.dp(10), this.dp(12), this.dp(10));
        this.chatCard.setBackground((Drawable)this.chatCardBackground(20));
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        this.chatPetTab = new TextView((Context)this);
        this.chatPetTab.setText((CharSequence)this.petChatName);
        this.chatPetTab.setTextSize(14.0f);
        this.chatPetTab.setPadding(this.dp(8), this.dp(6), this.dp(8), this.dp(6));
        this.chatPetTab.setOnClickListener(v -> this.switchChatThread("pet"));
        header.addView((View)this.chatPetTab);
        this.chatKeeperTab = new TextView((Context)this);
        this.chatKeeperTab.setText((CharSequence)"\u4ed6");
        this.chatKeeperTab.setTextSize(14.0f);
        this.chatKeeperTab.setPadding(this.dp(8), this.dp(6), this.dp(8), this.dp(6));
        this.chatKeeperTab.setOnClickListener(v -> this.switchChatThread("keeper"));
        header.addView((View)this.chatKeeperTab);
        TextView reset = new TextView((Context)this);
        reset.setText((CharSequence)"\u21ba");
        reset.setTextSize(16.0f);
        reset.setTextColor(-7710118);
        reset.setPadding(this.dp(6), this.dp(4), this.dp(6), this.dp(4));
        reset.setOnClickListener(v -> this.resetChatPosition());
        header.addView((View)reset);
        View spacer = new View((Context)this);
        header.addView(spacer, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, 1, 1.0f));
        TextView clearChat = new TextView((Context)this);
        clearChat.setText((CharSequence)"清空");
        clearChat.setTextSize(12.0f);
        clearChat.setTextColor(-7710118);
        clearChat.setPadding(this.dp(6), this.dp(4), this.dp(6), this.dp(4));
        clearChat.setOnClickListener(v -> this.confirmClearChat());
        header.addView((View)clearChat);
        this.chatExpand = new TextView((Context)this);
        this.chatExpand.setText((CharSequence)"\u26f6");
        this.chatExpand.setTextSize(18.0f);
        this.chatExpand.setTextColor(-7710118);
        this.chatExpand.setPadding(this.dp(8), this.dp(4), this.dp(8), this.dp(4));
        this.chatExpand.setOnClickListener(v -> this.toggleChatSize());
        header.addView((View)this.chatExpand);
        TextView close = new TextView((Context)this);
        close.setText((CharSequence)"\u00d7");
        close.setTextSize(22.0f);
        close.setTextColor(-7710118);
        close.setPadding(this.dp(8), 0, this.dp(4), 0);
        close.setOnClickListener(v -> this.closeChat());
        header.addView((View)close);
        TextView dragBar = new TextView((Context)this);
        dragBar.setText((CharSequence)"\u283f\u283f  按住这里拖动  \u21ba 归位");
        dragBar.setTextSize(12.0f);
        dragBar.setTextColor(0xCC8A5A7A);
        dragBar.setGravity(17);
        dragBar.setPadding(0, this.dp(8), 0, this.dp(8));
        GradientDrawable dragBg = new GradientDrawable();
        dragBg.setColor(0x22F3D9E4);
        dragBg.setCornerRadius(this.dp(10));
        dragBar.setBackground(dragBg);
        this.makeChatDraggable(dragBar);
        this.chatCard.addView((View)dragBar);
        this.makeChatDraggable(header);
        this.chatCard.addView((View)header);
        this.chatScroll = new ScrollView((Context)this);
        this.chatScroll.setFillViewport(true);
        this.chatMessages = new LinearLayout((Context)this);
        this.chatMessages.setOrientation(1);
        this.chatMessages.setPadding(0, this.dp(4), 0, this.dp(4));
        this.chatScroll.addView((View)this.chatMessages);
        this.chatCard.addView((View)this.chatScroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.chatQuickRow = new LinearLayout((Context)this);
        this.chatQuickRow.setOrientation(0);
        this.chatCard.addView((View)this.chatQuickRow);
        LinearLayout inputRow = new LinearLayout((Context)this);
        inputRow.setOrientation(0);
        inputRow.setGravity(16);
        inputRow.setPadding(0, this.dp(6), 0, 0);
        this.chatInput = new EditText((Context)this);
        this.chatInput.setTextSize(13.0f);
        this.chatInput.setTextColor(-11912646);
        this.chatInput.setHintTextColor(-1718986150);
        this.chatInput.setHint((CharSequence)("\u548c" + this.petChatName + "\u8bf4\u70b9\u4ec0\u4e48\u2026"));
        this.chatInput.setMaxLines(3);
        this.chatInput.setSingleLine(false);
        this.chatInput.setInputType(16385);
        this.chatInput.setPadding(this.dp(10), this.dp(6), this.dp(10), this.dp(6));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setCornerRadius((float)this.dp(16));
        inputBg.setColor(-528654);
        this.chatInput.setBackground((Drawable)inputBg);
        inputRow.addView((View)this.chatInput, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView send = this.pill("\u53d1\u9001");
        send.setOnClickListener(v -> {
            String text = this.chatInput.getText().toString().trim();
            if (!text.isEmpty()) {
                this.sendChatText(text);
            }
        });
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(this.dp(56), this.dp(38));
        sendParams.leftMargin = this.dp(6);
        TextView image = this.pill("图");
        image.setTextSize(12.0f);
        image.setOnClickListener(v -> {
            if (!"pet".equals(this.chatThread)) {
                this.toast("这里只能和团子发图片");
                return;
            }
            this.chatImagePick = true;
            Intent pick = new Intent((Context)this, ImagePickActivity.class);
            pick.putExtra("fromOverlay", true);
            pick.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            this.startActivity(pick);
        });
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(this.dp(42), this.dp(38));
        imageParams.leftMargin = this.dp(6);
        inputRow.addView((View)image, (ViewGroup.LayoutParams)imageParams);
        TextView mic = this.pill("\u8bed\u97f3");
        mic.setOnClickListener(v -> this.startVoiceInput());
        LinearLayout.LayoutParams micParams = new LinearLayout.LayoutParams(this.dp(48), this.dp(38));
        micParams.leftMargin = this.dp(6);
        inputRow.addView((View)mic, (ViewGroup.LayoutParams)micParams);
        inputRow.addView((View)send, (ViewGroup.LayoutParams)sendParams);
        this.chatCard.addView((View)inputRow);
        this.chatRoot.addView((View)this.chatCard, (ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
        this.chatParams = new WindowManager.LayoutParams(this.dp(330), this.dp(460), this.overlayType(),
                288 | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, -3);
        this.chatParams.gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;
        this.chatParams.x = chatCenterX();
        this.chatParams.y = Math.max(statusBarHeight() + this.dp(8), chatCenterY());
        this.chatParams.softInputMode = 18;
        this.chatRoot.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == 4 && event.getAction() == 1) {
                if (this.chatExpanded) {
                    this.toggleChatSize();
                } else {
                    this.closeChat();
                }
                return true;
            }
            return false;
        });
        this.windowManager.addView((View)this.chatRoot, (ViewGroup.LayoutParams)this.chatParams);
        this.setChatTabStyle();
        this.renderQuickReplies();
        this.applyChatSize();
        this.chatRoot.requestFocus();
    }

    private GradientDrawable chatCardBackground(int radiusDp) {
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(radiusDp));
        background.setColor(-1);
        background.setStroke(this.dp(1), 584682664);
        return background;
    }

    private void toggleChatSize() {
        this.chatExpanded = !this.chatExpanded;
        this.applyChatSize();
    }

    private void applyChatSize() {
        if (this.chatRoot == null || this.chatCard == null || this.chatParams == null) {
            return;
        }
        if (this.chatExpanded) {
            this.chatParams.width = -1;
            this.chatParams.height = -1;
            this.chatParams.gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;
            this.chatParams.x = 0;
            this.chatParams.y = 0;
            this.chatRoot.setBackgroundColor(-132872);
            this.chatCard.setLayoutParams((ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
            this.chatCard.setBackground((Drawable)this.chatCardBackground(0));
            this.chatExpand.setText((CharSequence)"\u25a2");
        } else {
            int chatWidth = Math.min(this.dp(330), this.getResources().getDisplayMetrics().widthPixels - this.dp(16));
            int chatHeight = Math.min(this.dp(460), this.getResources().getDisplayMetrics().heightPixels - this.dp(120));
            this.chatParams.width = chatWidth;
            this.chatParams.height = chatHeight;
            this.chatParams.gravity = android.view.Gravity.TOP | android.view.Gravity.LEFT;
            this.chatParams.x = chatCenterX();
            this.chatParams.y = chatCenterY();
            this.chatRoot.setBackgroundColor(0);
            this.chatCard.setLayoutParams((ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
            this.chatCard.setBackground((Drawable)this.chatCardBackground(20));
            this.chatExpand.setText((CharSequence)"\u26f6");
        }
        try {
            this.windowManager.updateViewLayout((View)this.chatRoot, (ViewGroup.LayoutParams)this.chatParams);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void setChatTabStyle() {
        boolean pet = "pet".equals(this.chatThread);
        if (this.chatPetTab != null) {
            this.chatPetTab.setTextColor(pet ? -1548939 : -1718986150);
        }
        if (this.chatKeeperTab != null) {
            this.chatKeeperTab.setTextColor(pet ? -1718986150 : -1548939);
        }
    }

    private void switchChatThread(String thread) {
        if ("keeper".equals(thread)) this.markAllMessagesSeen();
        if (thread.equals(this.chatThread)) {
            return;
        }
        this.chatThread = thread;
        if ("keeper".equals(thread)) {
            this.chatKeeperUnread = false;
            if (this.chatKeeperTab != null) {
                this.chatKeeperTab.setText((CharSequence)"\u4ed6");
            }
            this.markAllMessagesSeen();
        }
        this.setChatTabStyle();
        if (this.chatInput != null) {
            this.chatInput.setText((CharSequence)"");
            this.chatInput.setHint((CharSequence)("pet".equals(thread) ? "\u548c" + this.petChatName + "\u8bf4\u70b9\u4ec0\u4e48\u2026" : "\u56de" + this.keeperLabel + "\u4e00\u53e5\u2026"));
        }
        this.renderQuickReplies();
        if ("keeper".equals(thread) && this.keeperChat.length() == 0) {
            this.loadKeeperChat();
        } else {
            this.renderChat();
        }
    }

    private void confirmClearChat() {
        new AlertDialog.Builder((Context)this)
                .setTitle("清空和团子的聊天？")
                .setMessage("只清空聊天记录，不会清空成长、羁绊、收藏和他的转达消息。")
                .setPositiveButton("清空", (dialog, which) -> this.clearChatHistory())
                .setNegativeButton("取消", null)
                .show();
    }

    private void clearChatHistory() {
        new Thread(() -> {
            try {
                this.post("/api/chat/clear", "{}");
                this.main.post(() -> {
                    this.petChat = new JSONArray();
                    this.renderChat();
                    this.toast("聊天记录已清空");
                });
            } catch (Exception e) {
                this.main.post(() -> this.toast("清空失败，再试一次"));
            }
        }).start();
    }

    private void loadChatConfig() {
        new Thread(() -> {
            try {
                JSONObject config = new JSONObject(this.get("/api/chat/config"));
                String label = config.optString("label", "\u5b83");
                String name = config.optString("name", "\u56e2\u5b50");
                this.main.post(() -> {
                    this.keeperLabel = label;
                    this.petChatName = name;
                    if (this.chatPetTab != null) {
                        this.chatPetTab.setText((CharSequence)name);
                    }
                    if (this.chatInput != null && "pet".equals(this.chatThread)) {
                        this.chatInput.setHint((CharSequence)("\u548c" + name + "\u8bf4\u70b9\u4ec0\u4e48\u2026"));
                    }
                });
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private void loadEarlierPetChat(int before) {
        new Thread(() -> {
            try {
                JSONObject item;
                int i;
                JSONObject data = new JSONObject(this.get("/api/chat?thread=pet&before=" + before));
                JSONArray items = data.optJSONArray("items");
                if (items == null || items.length() == 0) {
                    this.main.post(() -> this.toast("\u6ca1\u6709\u66f4\u65e9\u7684\u8bb0\u5f55\u5566"));
                    return;
                }
                JSONArray merged = new JSONArray();
                for (i = 0; i < items.length(); ++i) {
                    item = items.optJSONObject(i);
                    if (item == null) continue;
                    merged.put((Object)item);
                }
                for (i = 0; i < this.petChat.length(); ++i) {
                    item = this.petChat.optJSONObject(i);
                    if (item == null) continue;
                    merged.put((Object)item);
                }
                this.main.post(() -> {
                    this.petChat = merged;
                    this.renderChat();
                    if (this.chatScroll != null) {
                        this.chatScroll.post(() -> this.chatScroll.scrollTo(0, 0));
                    }
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast("\u66f4\u65e9\u7684\u8bb0\u5f55\u8bfb\u53d6\u5931\u8d25"));
            }
        }).start();
    }

    private void loadPetChat() {
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject(this.get("/api/chat?thread=pet"));
                JSONArray items = data.optJSONArray("items");
                JSONArray loaded = items == null ? new JSONArray() : items;
                this.main.post(() -> {
                    this.petChat = loaded;
                    if (this.chatRoot != null && "pet".equals(this.chatThread)) {
                        this.renderChat();
                    }
                });
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private void loadKeeperChat() {
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject(this.get("/api/messages?since=0"));
                JSONArray items = data.optJSONArray("items");
                JSONArray loaded = items == null ? new JSONArray() : items;
                this.main.post(() -> {
                    this.keeperChat = loaded;
                    if (this.chatRoot != null && "keeper".equals(this.chatThread)) {
                        this.renderChat();
                        this.markAllMessagesSeen();
                    }
                });
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private void renderQuickReplies() {
        String[] replies;
        String[] stringArray;
        if (this.chatQuickRow == null) {
            return;
        }
        this.chatQuickRow.removeAllViews();
        if ("pet".equals(this.chatThread)) {
            String[] stringArray2 = new String[3];
            stringArray2[0] = "\u5728\u5462";
            stringArray2[1] = "\u62b1\u62b1";
            stringArray = stringArray2;
            stringArray2[2] = "\u665a\u5b89";
        } else {
            String[] stringArray3 = new String[3];
            stringArray3[0] = "\u6211\u4e5f\u60f3\u4f60";
            stringArray3[1] = "\u65e9\u7761\u5566";
            stringArray = stringArray3;
            stringArray3[2] = "\u62b1\u62b1";
        }
        for (String reply : replies = stringArray) {
            TextView button = this.pill(reply);
            button.setOnClickListener(v -> this.sendChatText(reply));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, this.dp(32), 1.0f);
            params.setMargins(this.dp(3), this.dp(4), this.dp(3), this.dp(2));
            this.chatQuickRow.addView((View)button, (ViewGroup.LayoutParams)params);
        }
    }

    private void renderChat() {
        if (this.chatMessages == null) {
            return;
        }
        this.chatMessages.removeAllViews();
        long lastTs = 0L;
        if ("pet".equals(this.chatThread)) {
            JSONObject item;
            int i;
            int oldestId = 0;
            for (i = 0; i < this.petChat.length(); ++i) {
                int id;
                item = this.petChat.optJSONObject(i);
                if (item == null || (id = item.optInt("id", 0)) <= 0 || oldestId != 0 && id >= oldestId) continue;
                oldestId = id;
            }
            if (oldestId > 0) {
                int beforeId = oldestId;
                TextView earlier = this.pill("\u52a0\u8f7d\u66f4\u65e9");
                earlier.setTextSize(10.0f);
                earlier.setOnClickListener(v -> this.loadEarlierPetChat(beforeId));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(this.dp(90), this.dp(28));
                lp.gravity = 1;
                lp.bottomMargin = this.dp(6);
                this.chatMessages.addView((View)earlier, (ViewGroup.LayoutParams)lp);
            }
            for (i = 0; i < this.petChat.length(); ++i) {
                item = this.petChat.optJSONObject(i);
                if (item == null || "ambient".equals(item.optString("kind", ""))) continue;
                long ts = this.parseIso(item.optString("createdAt", ""));
                lastTs = this.addChatDivider(lastTs, ts);
                String image = item.optString("image", "");
                if (!image.isEmpty()) this.addChatImage(image, "user".equals(item.optString("role", "pet")));
                else this.addChatBubble(item.optString("text", ""), "user".equals(item.optString("role", "pet")), -2233345, -3595, ts);
            }
            if (this.chatSending) {
                this.typingBubble = this.addChatBubble("\u6b63\u5728\u8f93\u5165\u2026", false, -3595, -3595);
            }
        } else {
            for (int i = 0; i < this.keeperChat.length(); ++i) {
                JSONObject item = this.keeperChat.optJSONObject(i);
                if (item == null) continue;
                long ts = this.parseIso(item.optString("createdAt", ""));
                lastTs = this.addChatDivider(lastTs, ts);
                this.addChatBubble("\uff08" + this.keeperLabel + "\uff09" + item.optString("text", ""), false, -5927, -5927, ts);
                String reply = item.optString("reply", "");
                if (item.isNull("reply") || reply.isEmpty()) continue;
                this.addChatBubble(reply, true, -2233345, -2233345, this.parseIso(item.optString("repliedAt", "")));
            }
            if (this.chatSending) {
                this.addChatBubble("\u6b63\u5728\u53d1\u9001\u2026", false, -2233345, -2233345);
            }
        }
        if (this.chatMessages.getChildCount() == 0) {
            TextView empty = new TextView((Context)this);
            empty.setText((CharSequence)"\u8fd8\u6ca1\u6709\u804a\u5929\uff0c\u8bf4\u70b9\u4ec0\u4e48\u5427\u3002");
            empty.setTextSize(11.0f);
            empty.setTextColor(-1718986150);
            empty.setGravity(17);
            empty.setPadding(0, this.dp(24), 0, 0);
            this.chatMessages.addView((View)empty);
        }
        if (this.chatScroll != null) {
            this.chatScroll.post(() -> this.chatScroll.fullScroll(130));
        }
    }

    private long addChatDivider(long lastTs, long ts) {
        if (ts <= 0L) {
            return lastTs;
        }
        if (lastTs > 0L && ts - lastTs > 1800000L) {
            TextView divider = new TextView((Context)this);
            divider.setText((CharSequence)("\u2014\u2014 " + this.formatChatTime(ts) + " \u2014\u2014"));
            divider.setTextSize(9.0f);
            divider.setTextColor(1720343130);
            divider.setGravity(17);
            divider.setPadding(0, this.dp(8), 0, this.dp(4));
            this.chatMessages.addView((View)divider);
        }
        return ts;
    }

    private TextView addChatBubble(String text, boolean right, int rightColor, int leftColor) {
        return this.addChatBubble(text, right, rightColor, leftColor, 0L);
    }

    private TextView addChatBubble(String text, boolean right, int rightColor, int leftColor, long ts) {
        if (text == null) text = "";
        if (text.isEmpty()) {
            return null;
        }
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        row.setGravity(right ? 0x800005 : 0x800003);
        row.setPadding(0, this.dp(3), 0, this.dp(3));
        LinearLayout column = new LinearLayout((Context)this);
        column.setOrientation(1);
        column.setGravity(right ? 0x800005 : 0x800003);
        TextView bubble = new TextView((Context)this);
        bubble.setText((CharSequence)text);
        bubble.setTextSize(13.0f);
        bubble.setTextColor(-11912646);
        bubble.setLineSpacing((float)this.dp(2), 1.0f);
        bubble.setPadding(this.dp(10), this.dp(7), this.dp(10), this.dp(7));
        bubble.setMaxWidth(this.dp(250));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(14));
        background.setColor(right ? rightColor : leftColor);
        bubble.setBackground((Drawable)background);
        column.addView((View)bubble, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-2, -2));
        if (ts > 0L) {
            TextView timeView = new TextView((Context)this);
            timeView.setText((CharSequence)this.formatChatTimestamp(ts));
            timeView.setTextSize(8.0f);
            timeView.setTextColor(1720343130);
            timeView.setPadding(this.dp(3), this.dp(2), this.dp(3), 0);
            column.addView((View)timeView);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMargins(this.dp(4), 0, this.dp(4), 0);
        row.addView((View)column, (ViewGroup.LayoutParams)params);
        this.chatMessages.addView((View)row, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, -2));
        return bubble;
    }

    private long parseIso(String value) {
        if (value == null || value.isEmpty()) {
            return 0L;
        }
        try {
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = parser.parse(value);
            return date == null ? 0L : date.getTime();
        }
        catch (Exception e) {
            return 0L;
        }
    }

    private String formatChatTime(long ts) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(ts);
        Calendar now = Calendar.getInstance();
        String hm = String.format(Locale.US, "%02d:%02d", then.get(11), then.get(12));
        if (this.sameDay(then, now)) {
            return hm;
        }
        return String.format(Locale.US, "%02d-%02d %s", then.get(2) + 1, then.get(5), hm);
    }

    private String formatChatTimestamp(long ts) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(ts);
        return String.format(Locale.US, "%02d-%02d %02d:%02d:%02d", then.get(2) + 1, then.get(5), then.get(11), then.get(12), then.get(13));
    }

    private void ensureChatForImage(Bitmap bitmap) {
        if (this.chatRoot == null) {
            this.showChat();
        } else {
            this.renderChat();
            try { this.chatRoot.bringToFront(); } catch (Exception ignored) {}
        }
    }

    private void addChatImageNow(Bitmap bitmap, boolean right) {
        if (this.chatMessages == null || bitmap == null) return;
        ImageView view = new ImageView((Context)this);
        view.setImageBitmap(bitmap);
        view.setAdjustViewBounds(true);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int w = Math.min(this.dp(180), bitmap.getWidth());
        int h = (int)((float)bitmap.getHeight() * w / Math.max(1, bitmap.getWidth()));
        LinearLayout row = new LinearLayout((Context)this);
        row.setGravity(right ? 0x800005 : 0x800003);
        row.addView(view, new LinearLayout.LayoutParams(w, h));
        this.chatMessages.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private void sendChatImage(Uri uri) {
        new Thread(() -> {
            try {
                Bitmap bitmap = BitmapFactory.decodeStream(getContentResolver().openInputStream(uri));
                if (bitmap == null) throw new Exception("bad image");
                JSONObject optimistic = new JSONObject();
                optimistic.put("id", -System.currentTimeMillis());
                optimistic.put("role", "user");
                optimistic.put("text", "[图片]");
                optimistic.put("image", uri.toString());
                optimistic.put("createdAt", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(new Date()));
                optimistic.put("temp", true);
                this.petChat.put(optimistic);
                this.chatImageCache.put(uri.toString(), bitmap);
                this.main.post(() -> this.ensureChatForImage(bitmap));
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
                String data = "data:image/jpeg;base64," + android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP);
                JSONObject body = new JSONObject();
                body.put("image", data);
                String json = this.post("/api/chat/image", body.toString());
                JSONObject reply = new JSONObject(json).optJSONObject("reply");
                String text = reply == null ? "" : reply.optString("text", "");
                if (!text.isEmpty()) {
                    JSONObject pet = new JSONObject();
                    pet.put("id", System.currentTimeMillis());
                    pet.put("role", "pet");
                    pet.put("text", text);
                    pet.put("createdAt", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(new Date()));
                    this.petChat.put(pet);
                }
                this.main.postDelayed(() -> {
                    if (this.chatMessages != null && !text.isEmpty()) {
                        this.addChatBubble(text, false, -3595, -3595);
                    }
                    if (!text.isEmpty()) this.speak(text);
                }, 1300L);
            } catch (Exception e) {
                this.main.post(() -> this.toast("图片没发出去"));
            }
        }).start();
    }

    private void addChatImage(String image, boolean right) {
        Bitmap cached = this.chatImageCache.get(image);
        if (cached != null) {
            this.addChatImageNow(cached, right);
            return;
        }
        new Thread(() -> {
            try {
                Bitmap bitmap;
                if (image.startsWith("content:") || image.startsWith("file:")) {
                    bitmap = BitmapFactory.decodeStream(getContentResolver().openInputStream(Uri.parse(image)));
                } else {
                    bitmap = BitmapFactory.decodeStream(new URL(Config.BASE + image).openStream());
                }
                if (bitmap == null) return;
                final Bitmap shown = bitmap;
                this.chatImageCache.put(image, shown);
                this.main.post(() -> this.addChatImageNow(shown, right));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void sendChatText(String text) {
        if (text == null || text.trim().isEmpty() || this.chatSending) {
            return;
        }
        if (this.chatInput != null) {
            this.chatInput.setText((CharSequence)"");
        }
        this.chatSending = true;
        JSONObject optimistic = new JSONObject();
        try {
            optimistic.put("id", -System.currentTimeMillis());
            optimistic.put("role", (Object)"user");
            optimistic.put("text", (Object)text.trim());
            optimistic.put("createdAt", (Object)new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(new Date()));
            optimistic.put("temp", true);
            this.petChat.put((Object)optimistic);
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.renderChat();
        String content = text.trim();
        new Thread(() -> {
            try {
                if ("pet".equals(this.chatThread)) {
                    this.streamingText = new StringBuilder();
                    this.postChatStream(content);
                } else {
                    int messageId;
                    int foundId = 0;
                    for (int i = this.keeperChat.length() - 1; i >= 0; --i) {
                        JSONObject item = this.keeperChat.optJSONObject(i);
                        if (item == null) continue;
                        foundId = item.optInt("id", 0);
                        break;
                    }
                    if ((messageId = foundId) == 0) {
                        this.main.post(() -> {
                            this.chatSending = false;
                            this.renderChat();
                            this.toast("\u8fd8\u6ca1\u6709\u4ed6\u7684\u6d88\u606f");
                        });
                        return;
                    }
                    String json = this.post("/api/messages/reply", "{\"id\":" + messageId + ",\"text\":\"" + this.jsonEscape(content) + "\"}");
                    JSONObject message = new JSONObject(json).optJSONObject("message");
                    this.main.post(() -> {
                        if (message != null) {
                            for (int i = this.keeperChat.length() - 1; i >= 0; --i) {
                                JSONObject item = this.keeperChat.optJSONObject(i);
                                if (item == null || item.optInt("id", 0) != messageId) continue;
                                try {
                                    item.put("reply", (Object)message.optString("reply", content));
                                }
                                catch (Exception exception) {}
                                break;
                            }
                        }
                        this.chatSending = false;
                        this.renderChat();
                        this.toast("\u56de\u7ed9\u4ed6\u4e86");
                    });
                }
            }
            catch (Exception e) {
                this.main.post(() -> {
                    this.removeTempMessages();
                    this.chatSending = false;
                    this.renderChat();
                    this.loadPetChat();
                    this.toast("\u6ca1\u53d1\u51fa\u53bb\uff0c\u518d\u8bd5\u4e00\u6b21");
                });
            }
        }).start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void postChatStream(String content) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection)new URL(Config.BASE + "/api/chat/stream").openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(70000);
            connection.setRequestProperty("Authorization", "Bearer <REDACTED_TOKEN>");
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "text/event-stream");
            JSONObject body = new JSONObject();
            body.put("text", (Object)content);
            try (OutputStream output = connection.getOutputStream();){
                output.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            int code = connection.getResponseCode();
            if (code != 200) {
                throw new IOException("HTTP " + code);
            }
            String action = "";
            String emotion = "";
            String replyText = "";
            boolean fallback = false;
            StringBuilder full = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));){
                String line;
                while ((line = reader.readLine()) != null) {
                    String payload;
                    if (!line.startsWith("data:") || (payload = line.substring(5).trim()).isEmpty()) continue;
                    JSONObject event = new JSONObject(payload);
                    String delta = event.optString("delta", "");
                    if (!delta.isEmpty()) {
                        full.append(delta);
                        if (!this.chatStreamRenderPosted) {
                            this.chatStreamRenderPosted = true;
                            this.main.postDelayed(() -> {
                                this.chatStreamRenderPosted = false;
                                if (this.typingBubble != null) {
                                    this.typingBubble.setText((CharSequence)full.toString());
                                    if (this.chatScroll != null) {
                                        this.chatScroll.post(() -> this.chatScroll.fullScroll(130));
                                    }
                                }
                            }, 50L);
                        }
                    }
                    if (!event.optBoolean("done", false)) continue;
                    action = event.optString("action", "");
                    emotion = event.optString("emotion", "");
                    JSONObject reply = event.optJSONObject("reply");
                    if (reply != null) {
                        replyText = reply.optString("text", "");
                    }
                    fallback = event.optBoolean("fallback", false);
                    break;
                }
            }
            String finalAction = action;
            String finalEmotion = emotion;
            String finalReply = replyText.isEmpty() ? full.toString() : replyText;
            boolean finalFallback = fallback;
            this.main.post(() -> {
                this.removeTempMessages();
                this.chatSending = false;
                this.typingBubble = null;
                this.comfortAfterChat = "sad".equals(finalEmotion);
                this.emotionAfterChat = finalEmotion;
                this.loadPetChat();
                if (finalFallback) {
                    this.toast("\u5b83\u73b0\u5728\u6709\u70b9\u7b28\u7b28\u7684");
                }
                if (!finalReply.isEmpty()) {
                    this.speak(finalReply);
                }
                if (!finalAction.isEmpty()) {
                    this.comfortAfterChat = false;
                    this.emotionAfterChat = "";
                    this.main.postDelayed(() -> {
                        this.closeChat();
                        this.playWarmAction(finalAction);
                    }, 900L);
                }
            });
        }
        catch (Exception e) {
            this.main.post(() -> {
                this.removeTempMessages();
                this.chatSending = false;
                this.typingBubble = null;
                this.loadPetChat();
                this.toast("\u6ca1\u53d1\u51fa\u53bb\uff0c\u518d\u8bd5\u4e00\u6b21");
            });
        }
        finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void makeChatDraggable(View handle) {
        handle.setOnTouchListener(new View.OnTouchListener() {
            float downX;
            float downY;
            int startX;
            int startY;
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getRawX();
                        downY = event.getRawY();
                        startX = chatParams.x;
                        startY = chatParams.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int screenW = getResources().getDisplayMetrics().widthPixels;
                        int screenH = getResources().getDisplayMetrics().heightPixels;
                        int maxX = Math.max(0, screenW - chatParams.width);
                        int maxY = Math.max(0, screenH - chatParams.height - dp(8));
                        chatParams.x = (int)Math.max(0, Math.min(maxX, startX + event.getRawX() - downX));
                        chatParams.y = (int)Math.max(statusBarHeight(), Math.min(maxY, startY + event.getRawY() - downY));
                        try {
                            windowManager.updateViewLayout(chatRoot, chatParams);
                        } catch (Exception ignored) {
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        return true;
                }
                return false;
            }
        });
    }

    private int chatCenterX() {
        return Math.max(0, (getResources().getDisplayMetrics().widthPixels - dp(330)) / 2);
    }

    private int chatCenterY() {
        return Math.max(statusBarHeight(), (getResources().getDisplayMetrics().heightPixels - dp(460)) / 2);
    }

    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? getResources().getDimensionPixelSize(id) : dp(48);
    }

    private void resetChatPosition() {
        if (chatParams == null || chatRoot == null) return;
        chatParams.width = Math.min(dp(330), getResources().getDisplayMetrics().widthPixels - dp(16));
        chatParams.height = Math.min(dp(460), getResources().getDisplayMetrics().heightPixels - dp(120));
        chatParams.x = chatCenterX();
        chatParams.y = chatCenterY();
        try {
            windowManager.updateViewLayout(chatRoot, chatParams);
        } catch (Exception ignored) {
        }
    }

    private void closeChat() {
        if (this.ttsPlayer != null && this.speakingText != null && !this.speakingText.isEmpty()) {
            this.dismissSpeechBubble();
            String rest = this.speakingText.length() > 90
                    ? this.speakingText.substring(0, 90) + "…" : this.speakingText;
            this.showSpeechBubble(rest, 6000, false);
        }
        if (this.chatRoot != null) {
            try {
                this.windowManager.removeView((View)this.chatRoot);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.chatRoot = null;
        this.chatCard = null;
        this.chatScroll = null;
        this.chatMessages = null;
        this.chatQuickRow = null;
        this.chatInput = null;
        this.chatPetTab = null;
        this.chatKeeperTab = null;
        this.chatExpand = null;
        this.chatParams = null;
        this.chatExpanded = false;
        this.chatSending = false;
        this.chatSession = false;
        if (this.ttsPlayer != null && this.speakingWantsBubble && !this.hidden
                && !this.speakingText.isEmpty()) {
            int remaining = Math.max(1800, this.ttsPlayer.getDuration() - this.ttsPlayer.getCurrentPosition());
            this.showSpeechBubble(this.speakingText, remaining, false);
        }
        boolean comfort = this.comfortAfterChat;
        String emotion = this.emotionAfterChat;
        this.comfortAfterChat = false;
        this.emotionAfterChat = "";
        this.scheduleWander();
        if (this.hidden) {
            return;
        }
        if (comfort) {
            this.main.postDelayed(() -> this.playWarmAction(this.behaviorRandom.nextBoolean() ? "hug" : "nuzzle", true), 450L);
        } else if ("happy".equals(emotion)) {
            this.main.postDelayed(() -> this.playWarmAction("hop", true), 450L);
        } else if ("shy".equals(emotion)) {
            this.main.postDelayed(() -> this.playWarmAction("bury", true), 450L);
        } else if ("tired".equals(emotion)) {
            this.main.postDelayed(() -> this.playWarmAction("lean", true), 450L);
        } else if ("miss".equals(emotion)) {
            this.main.postDelayed(() -> this.playWarmAction("nuzzle", true), 450L);
        }
    }

    private void logChatEvent(String text, String kind) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        new Thread(() -> {
            try {
                this.post("/api/chat/event", "{\"text\":\"" + this.jsonEscape(text) + "\",\"kind\":\"" + this.jsonEscape(kind) + "\"}");
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private void showShop() {
        if (this.stage == 0) {
            this.toast("\u957f\u5927\u4e00\u70b9\u518d\u901b\u5546\u57ce");
            return;
        }
        this.pauseWander();
        new Thread(() -> {
            try {
                JSONObject shop = new JSONObject(this.get("/api/shop"));
                this.main.post(() -> this.renderShop(shop));
            }
            catch (Exception e) {
                this.main.post(() -> {
                    this.toast("\u5546\u57ce\u6253\u4e0d\u5f00");
                    this.scheduleWander();
                });
            }
        }).start();
    }

    private void renderShop(JSONObject shop) {
        this.shopData = shop;
        LinearLayout card = this.card();
        card.setGravity(48);
        ImageView banner = new ImageView((Context)this);
        Bitmap bannerBitmap = this.loadContentAsset("shop_header.png");
        if (bannerBitmap != null) {
            banner.setImageBitmap(bannerBitmap);
        }
        banner.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(-1, this.dp(118));
        bannerParams.bottomMargin = this.dp(2);
        card.addView((View)banner, (ViewGroup.LayoutParams)bannerParams);
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u5546\u57ce");
        title.setTextSize(18.0f);
        title.setTextColor(-9745846);
        header.addView((View)title, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView balance = new TextView((Context)this);
        balance.setText((CharSequence)("\u6210\u957f\u503c " + shop.optInt("growthValue", 0)));
        balance.setTextSize(12.0f);
        balance.setTextColor(-1548939);
        header.addView((View)balance);
        this.shopBalance = balance;
        card.addView((View)header);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout list = new LinearLayout((Context)this);
        list.setOrientation(1);
        scroll.addView((View)list);
        this.shopList = list;
        this.buildShopGrid(list, shop);
        card.addView((View)scroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.showPanel((View)card, 330, 560);
    }

    private void buildShopRows(LinearLayout list, JSONObject shop) {
        list.removeAllViews();
        JSONObject owned = shop.optJSONObject("owned");
        Set<String> placed = this.toSet(shop.optJSONArray("placed"));
        JSONArray items = shop.optJSONArray("items");
        String[][] groups = new String[][]{{"food", "\u98df\u7269"}, {"toy", "\u73a9\u5177"}, {"furniture", "\u5bb6\u5177"}};
        if (items != null) {
            for (String[] group : groups) {
                boolean any = false;
                for (int i = 0; i < items.length(); ++i) {
                    JSONObject item = items.optJSONObject(i);
                    if (item == null || !group[0].equals(item.optString("type"))) continue;
                    if (!any) {
                        list.addView((View)this.sectionTitle(group[1]));
                        any = true;
                    }
                    this.addRow(list, this.shopRow(item, owned, placed, false));
                }
            }
        }
    }

    private void buildShopGrid(LinearLayout list, JSONObject shop) {
        list.removeAllViews();
        JSONObject owned = shop.optJSONObject("owned");
        Set<String> placed = this.toSet(shop.optJSONArray("placed"));
        JSONArray items = shop.optJSONArray("items");
        String[][] groups = new String[][]{{"theme", "\u8282\u65e5\u9650\u5b9a"}, {"food", "\u98df\u7269"}, {"toy", "\u73a9\u5177"}, {"furniture", "\u5bb6\u5177"}};
        if (items == null) {
            return;
        }
        for (String[] group : groups) {
            boolean any = false;
            boolean themeGroup = "theme".equals(group[0]);
            LinearLayout row = null;
            int column = 0;
            for (int i = 0; i < items.length(); ++i) {
                JSONObject item = items.optJSONObject(i);
                if (item == null) continue;
                String itemTheme = item.optString("theme", "");
                if (!themeGroup ? !itemTheme.isEmpty() || !group[0].equals(item.optString("type")) : itemTheme.isEmpty() || !itemTheme.equals(this.currentThemeKey())) continue;
                if (!any) {
                    list.addView((View)this.sectionTitle(group[1]));
                    any = true;
                }
                if (column == 0) {
                    row = new LinearLayout((Context)this);
                    row.setOrientation(0);
                    list.addView((View)row, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, -2));
                }
                View card = this.shopCard(item, owned, placed);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1.0f);
                params.setMargins(this.dp(4), this.dp(4), this.dp(4), this.dp(4));
                row.addView(card, (ViewGroup.LayoutParams)params);
                if (++column != 2) continue;
                column = 0;
                row = null;
            }
            if (column != 0 || row == null) continue;
            View spacer = new View((Context)this);
            row.addView(spacer, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        }
    }

    private View shopCard(JSONObject item, JSONObject owned, Set<String> placed) {
        String id = item.optString("id");
        String type = item.optString("type");
        String name = item.optString("name");
        String desc = item.optString("desc");
        String itemTheme = item.optString("theme", "");
        int price = item.optInt("price", 0);
        int count = owned == null ? 0 : owned.optInt(id, 0);
        boolean isPlaced = placed.contains(id);
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(8), this.dp(8), this.dp(8), this.dp(8));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(14));
        background.setColor(itemTheme.isEmpty() ? -1033 : -3851);
        background.setStroke(this.dp(1), itemTheme.isEmpty() ? 866745435 : 1441291637);
        card.setBackground((Drawable)background);
        card.setOnClickListener(v -> this.showItemDetail(item));
        ImageView icon = new ImageView((Context)this);
        Bitmap bitmap = this.loadContentAsset(item.optString("asset"));
        if (bitmap != null) {
            icon.setImageBitmap(bitmap);
        }
        icon.setPadding(this.dp(5), this.dp(5), this.dp(5), this.dp(5));
        GradientDrawable iconBackground = new GradientDrawable();
        iconBackground.setShape(1);
        iconBackground.setColor(this.categoryColor(type));
        icon.setBackground((Drawable)iconBackground);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.dp(56), this.dp(56));
        iconParams.gravity = 1;
        card.addView((View)icon, (ViewGroup.LayoutParams)iconParams);
        TextView nameView = new TextView((Context)this);
        nameView.setText((CharSequence)name);
        nameView.setTextSize(13.0f);
        nameView.setTextColor(-9745846);
        nameView.setGravity(17);
        nameView.setMaxLines(1);
        card.addView((View)nameView);
        TextView descView = new TextView((Context)this);
        descView.setText((CharSequence)desc);
        descView.setTextSize(9.0f);
        descView.setTextColor(-1718986150);
        descView.setGravity(17);
        descView.setMaxLines(1);
        card.addView((View)descView);
        TextView priceView = new TextView((Context)this);
        priceView.setText((CharSequence)(count > 0 ? "\u5df2\u62e5\u6709 " + count + (itemTheme.isEmpty() ? "" : " \u00b7 \u9650\u5b9a") : price + " \u6210\u957f\u503c" + (itemTheme.isEmpty() ? "" : " \u00b7 \u9650\u5b9a")));
        priceView.setTextSize(10.0f);
        priceView.setTextColor(-1548939);
        priceView.setGravity(17);
        card.addView((View)priceView);
        TextView action = this.pill("");
        if ("skin".equals(type)) {
            if (count <= 0) {
                action.setText((CharSequence)"购买");
                action.setOnClickListener(v -> this.showBuySheet(item));
            } else if (id.equals(this.equippedSkin)) {
                action.setText((CharSequence)"已穿戴");
                action.setOnClickListener(v -> this.toast("已经穿着啦"));
            } else {
                action.setText((CharSequence)"穿戴");
                action.setOnClickListener(v -> this.equipSkin(id));
            }
        } else if (count > 0 && !"food".equals(type)) {
            action.setText((CharSequence)(isPlaced ? "收起" : "放桌面"));
            action.setOnClickListener(v -> {
                if (isPlaced) {
                    this.unplaceItem(id);
                } else {
                    this.placeItem(id);
                }
            });
        } else {
            action.setText((CharSequence)"购买");
            action.setOnClickListener(v -> this.showBuySheet(item));
        }
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, this.dp(30));
        actionParams.topMargin = this.dp(3);
        card.addView((View)action, (ViewGroup.LayoutParams)actionParams);
        return card;
    }

    private void showItemDetail(JSONObject item) {
        String id = item.optString("id");
        String type = item.optString("type");
        String name = item.optString("name");
        String desc = item.optString("desc");
        String itemTheme = item.optString("theme", "");
        int price = item.optInt("price", 0);
        JSONObject owned = this.shopData == null ? null : this.shopData.optJSONObject("owned");
        int count = owned == null ? 0 : owned.optInt(id, 0);
        Set placed = this.shopData == null ? Collections.emptySet() : this.toSet(this.shopData.optJSONArray("placed"));
        boolean isPlaced = placed.contains(id);
        LinearLayout box = new LinearLayout((Context)this);
        box.setOrientation(1);
        box.setGravity(1);
        box.setPadding(this.dp(20), this.dp(14), this.dp(20), this.dp(8));
        ImageView icon = new ImageView((Context)this);
        Bitmap bitmap = this.loadContentAsset(item.optString("asset"));
        if (bitmap != null) {
            icon.setImageBitmap(bitmap);
        }
        icon.setPadding(this.dp(8), this.dp(8), this.dp(8), this.dp(8));
        GradientDrawable iconBackground = new GradientDrawable();
        iconBackground.setShape(1);
        iconBackground.setColor(this.categoryColor(type));
        icon.setBackground((Drawable)iconBackground);
        box.addView((View)icon, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(92), this.dp(92)));
        TextView nameView = new TextView((Context)this);
        nameView.setText((CharSequence)name);
        nameView.setTextSize(18.0f);
        nameView.setTextColor(-9745846);
        nameView.setGravity(17);
        nameView.setPadding(0, this.dp(6), 0, this.dp(2));
        box.addView((View)nameView);
        TextView descView = new TextView((Context)this);
        descView.setText((CharSequence)desc);
        descView.setTextSize(12.0f);
        descView.setTextColor(-1718986150);
        descView.setGravity(17);
        box.addView((View)descView);
        TextView priceView = new TextView((Context)this);
        priceView.setText((CharSequence)(price + " \u6210\u957f\u503c  \u00b7  " + (count > 0 ? "\u5df2\u62e5\u6709 " + count : "\u672a\u62e5\u6709") + (isPlaced ? "  \u00b7  \u5df2\u653e\u7f6e" : "") + (itemTheme.isEmpty() ? "" : "  \u00b7  \u8282\u65e5\u9650\u5b9a")));
        priceView.setTextSize(11.0f);
        priceView.setTextColor(-1548939);
        priceView.setGravity(17);
        priceView.setPadding(0, this.dp(6), 0, 0);
        box.addView((View)priceView);
        boolean skinType = "skin".equals(type);
        String actionLabel = skinType
                ? (count <= 0 ? "购买" : (id.equals(this.equippedSkin) ? "已穿戴" : "穿戴"))
                : (count > 0 && !"food".equals(type) ? (isPlaced ? "收起" : "放桌面") : "购买");
        AlertDialog dialog = new AlertDialog.Builder((Context)this).setView((View)box).setPositiveButton((CharSequence)actionLabel, (d, which) -> {
            if (skinType) {
                if (count <= 0) {
                    this.showBuySheet(item);
                } else if (id.equals(this.equippedSkin)) {
                    this.toast("已经穿着啦");
                } else {
                    this.equipSkin(id);
                }
            } else if (count > 0 && !"food".equals(type)) {
                if (isPlaced) {
                    this.unplaceItem(id);
                } else {
                    this.placeItem(id);
                }
            } else {
                this.showBuySheet(item);
            }
        }).setNegativeButton((CharSequence)"关闭", null).create();
        this.showOverlayDialog(dialog);
    }

    private void refreshShopRows(JSONObject shop) {
        this.shopData = shop;
        if (this.shopBalance != null) {
            this.shopBalance.setText((CharSequence)("\u6210\u957f\u503c " + shop.optInt("growthValue", 0)));
        }
        if (this.shopList != null) {
            this.buildShopGrid(this.shopList, shop);
        }
    }

    private void showBackpack() {
        if (this.stage == 0) {
            this.toast("\u957f\u5927\u4e00\u70b9\u518d\u6253\u5f00\u80cc\u5305");
            return;
        }
        this.pauseWander();
        new Thread(() -> {
            try {
                JSONObject shop = new JSONObject(this.get("/api/shop"));
                this.main.post(() -> this.renderBackpack(shop));
            }
            catch (Exception e) {
                this.main.post(() -> {
                    this.toast("\u80cc\u5305\u6253\u4e0d\u5f00");
                    this.scheduleWander();
                });
            }
        }).start();
    }

    private void renderBackpack(JSONObject shop) {
        String[][] groups;
        LinearLayout card = this.card();
        card.setGravity(48);
        JSONObject owned = shop.optJSONObject("owned");
        Set<String> placed = this.toSet(shop.optJSONArray("placed"));
        Map<String, JSONObject> catalog = this.catalogOf(shop);
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u80cc\u5305");
        title.setTextSize(18.0f);
        title.setTextColor(-9745846);
        header.addView((View)title, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView balance = new TextView((Context)this);
        balance.setText((CharSequence)("\u6210\u957f\u503c " + shop.optInt("growthValue", 0)));
        balance.setTextSize(12.0f);
        balance.setTextColor(-1548939);
        header.addView((View)balance);
        card.addView((View)header);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout list = new LinearLayout((Context)this);
        list.setOrientation(1);
        scroll.addView((View)list);
        int total = 0;
        for (String[] group : groups = new String[][]{{"toy", "\u73a9\u5177"}, {"furniture", "\u5bb6\u5177"}}) {
            Iterator keys;
            boolean any = false;
            Iterator iterator = keys = owned == null ? null : owned.keys();
            while (keys != null && keys.hasNext()) {
                String id = (String)keys.next();
                JSONObject item = catalog.get(id);
                if (item == null || !group[0].equals(item.optString("type")) || owned.optInt(id, 0) <= 0) continue;
                if (!any) {
                    list.addView((View)this.sectionTitle(group[1]));
                    any = true;
                }
                this.addRow(list, this.shopRow(item, owned, placed, true));
                ++total;
            }
        }
        if (total == 0) {
            TextView empty = new TextView((Context)this);
            empty.setText((CharSequence)"\u80cc\u5305\u7a7a\u7a7a\u7684\uff0c\u53bb\u5546\u57ce\u770b\u770b\u3002");
            empty.setTextSize(12.0f);
            empty.setTextColor(-1718986150);
            empty.setPadding(0, this.dp(16), 0, 0);
            list.addView((View)empty);
        }
        card.addView((View)scroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.showPanel((View)card, 330, 500);
    }

    private int categoryColor(String type) {
        if ("toy".equals(type)) {
            return -2100248;
        }
        if ("furniture".equals(type)) {
            return -1839367;
        }
        if ("clothing".equals(type)) {
            return -1186825;
        }
        if ("skin".equals(type)) {
            return -7188;
        }
        return -7188;
    }

    private View shopRow(JSONObject item, JSONObject owned, Set<String> placed, boolean backpack) {
        String id = item.optString("id");
        String name = item.optString("name");
        String desc = item.optString("desc");
        String type = item.optString("type");
        int price = item.optInt("price", 0);
        int count = owned == null ? 0 : owned.optInt(id, 0);
        LinearLayout row = new LinearLayout((Context)this);
        row.setOrientation(0);
        row.setGravity(16);
        row.setPadding(this.dp(8), this.dp(8), this.dp(8), this.dp(8));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(12));
        background.setColor(-1033);
        background.setStroke(this.dp(1), 866745435);
        row.setBackground((Drawable)background);
        ImageView icon = new ImageView((Context)this);
        Bitmap bitmap = this.loadContentAsset(item.optString("asset"));
        if (bitmap != null) {
            icon.setImageBitmap(bitmap);
        }
        icon.setPadding(this.dp(4), this.dp(4), this.dp(4), this.dp(4));
        GradientDrawable iconBackground = new GradientDrawable();
        iconBackground.setShape(1);
        iconBackground.setColor(this.categoryColor(type));
        icon.setBackground((Drawable)iconBackground);
        row.addView((View)icon, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(40), this.dp(40)));
        LinearLayout info = new LinearLayout((Context)this);
        info.setOrientation(1);
        info.setPadding(this.dp(10), 0, this.dp(8), 0);
        TextView nameView = new TextView((Context)this);
        nameView.setText((CharSequence)name);
        nameView.setTextSize(13.0f);
        nameView.setTextColor(-9745846);
        info.addView((View)nameView);
        TextView descView = new TextView((Context)this);
        descView.setText((CharSequence)desc);
        descView.setTextSize(10.0f);
        descView.setTextColor(-1718986150);
        info.addView((View)descView);
        row.addView((View)info, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView action = this.pill("");
        if (backpack) {
            if ("food".equals(type)) {
                action.setText((CharSequence)(count > 0 ? "\u5582 " + count : "\u5403\u5b8c"));
                action.setOnClickListener(v -> this.useFood(id));
            } else if (placed.contains(id)) {
                action.setText((CharSequence)"\u6536\u8d77");
                action.setOnClickListener(v -> this.unplaceItem(id));
            } else {
                action.setText((CharSequence)"\u653e\u684c\u9762");
                action.setOnClickListener(v -> this.placeItem(id));
            }
        } else if (count > 0 && !"food".equals(type)) {
            action.setText((CharSequence)"\u5df2\u62e5\u6709");
            action.setOnClickListener(v -> this.showBackpack());
        } else if ("food".equals(type)) {
            action.setText((CharSequence)("\u4e70 " + price));
            action.setOnClickListener(v -> this.showBuySheet(item));
        } else {
            action.setText((CharSequence)("\u4e70 " + price));
            action.setOnClickListener(v -> this.confirmPurchase(item, id));
        }
        row.addView((View)action, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(88), this.dp(38)));
        return row;
    }

    private TextView sectionTitle(String text) {
        TextView view = new TextView((Context)this);
        view.setText((CharSequence)text);
        view.setTextSize(13.0f);
        view.setTextColor(-7710118);
        view.setPadding(0, this.dp(12), 0, this.dp(4));
        return view;
    }

    private void addRow(LinearLayout list, View row) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = this.dp(6);
        list.addView(row, (ViewGroup.LayoutParams)params);
    }

    private Set<String> toSet(JSONArray array) {
        HashSet<String> set = new HashSet<String>();
        if (array != null) {
            for (int i = 0; i < array.length(); ++i) {
                set.add(array.optString(i));
            }
        }
        return set;
    }

    private Map<String, JSONObject> catalogOf(JSONObject shop) {
        HashMap<String, JSONObject> catalog = new HashMap<String, JSONObject>();
        JSONArray items = shop.optJSONArray("items");
        if (items != null) {
            for (int i = 0; i < items.length(); ++i) {
                JSONObject item = items.optJSONObject(i);
                if (item == null) continue;
                catalog.put(item.optString("id"), item);
            }
        }
        return catalog;
    }

    private void confirmPurchase(JSONObject item, String id) {
        int price = item.optInt("price", 0);
        if (price < 50) {
            this.buyItem(id, 1);
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder((Context)this).setTitle((CharSequence)"\u786e\u8ba4\u8d2d\u4e70").setMessage((CharSequence)(item.optString("name") + "  " + price + " \u6210\u957f\u503c")).setPositiveButton((CharSequence)"\u4e70", (d, which) -> this.buyItem(id, 1)).setNegativeButton((CharSequence)"\u53d6\u6d88", null).create();
        this.showOverlayDialog(dialog);
    }

    private void buyItem(String id, int quantity) {
        new Thread(() -> {
            try {
                String json = this.post("/api/shop/buy", "{\"itemId\":\"" + id + "\",\"quantity\":" + quantity + "}");
                JSONObject shop = new JSONObject(json).optJSONObject("shop");
                this.main.post(() -> {
                    if (shop != null) {
                        this.refreshShopRows(shop);
                    }
                    this.toast("\u4e70\u597d\u4e86 +" + quantity);
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast(this.friendly(e)));
            }
        }).start();
    }

    private void showBuySheet(JSONObject item) {
        this.removeBuySheet();
        String id = item.optString("id");
        String name = item.optString("name");
        int price = item.optInt("price", 0);
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(16), this.dp(14), this.dp(16), this.dp(12));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(18));
        background.setColor(-1);
        background.setStroke(this.dp(1), 584682664);
        card.setBackground((Drawable)background);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)name);
        title.setTextSize(16.0f);
        title.setTextColor(-9745846);
        card.addView((View)title);
        TextView unit = new TextView((Context)this);
        unit.setText((CharSequence)("\u5355\u4ef7 " + price + " \u00b7 \u6700\u591a 10 \u4e2a"));
        unit.setTextSize(10.0f);
        unit.setTextColor(-1718986150);
        unit.setPadding(0, this.dp(2), 0, this.dp(8));
        card.addView((View)unit);
        int[] qty = new int[]{1};
        LinearLayout stepper = new LinearLayout((Context)this);
        stepper.setOrientation(0);
        stepper.setGravity(16);
        TextView minus = this.pill("\u2212");
        TextView qtyView = this.pill("1");
        qtyView.setGravity(17);
        TextView plus = this.pill("+");
        TextView total = new TextView((Context)this);
        total.setTextSize(13.0f);
        total.setTextColor(-1548939);
        total.setGravity(17);
        Runnable sync = () -> {
            qtyView.setText((CharSequence)String.valueOf(qty[0]));
            total.setText((CharSequence)("\u5408\u8ba1 " + price * qty[0]));
        };
        minus.setOnClickListener(v -> {
            if (qty[0] > 1) {
                qty[0] = qty[0] - 1;
            }
            sync.run();
        });
        plus.setOnClickListener(v -> {
            if (qty[0] < 10) {
                qty[0] = qty[0] + 1;
            }
            sync.run();
        });
        stepper.addView((View)minus, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(44), this.dp(36)));
        stepper.addView((View)qtyView, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(48), this.dp(36)));
        stepper.addView((View)plus, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(44), this.dp(36)));
        stepper.addView((View)total, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(36), 1.0f));
        card.addView((View)stepper);
        LinearLayout buttons = new LinearLayout((Context)this);
        buttons.setOrientation(0);
        buttons.setPadding(0, this.dp(10), 0, 0);
        TextView confirm = this.pill("\u786e\u8ba4\u8d2d\u4e70");
        confirm.setOnClickListener(v -> {
            this.removeBuySheet();
            this.buyItem(id, qty[0]);
        });
        buttons.addView((View)confirm, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, this.dp(36), 1.0f));
        TextView cancel = this.pill("\u53d6\u6d88");
        cancel.setOnClickListener(v -> this.removeBuySheet());
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(this.dp(64), this.dp(36));
        cancelParams.leftMargin = this.dp(8);
        buttons.addView((View)cancel, (ViewGroup.LayoutParams)cancelParams);
        card.addView((View)buttons);
        sync.run();
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(this.dp(280), this.dp(190), this.overlayType(), 8, -3);
        params.gravity = 81;
        params.y = this.dp(18);
        try {
            this.windowManager.addView((View)card, (ViewGroup.LayoutParams)params);
            this.buySheetView = card;
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private void removeBuySheet() {
        if (this.buySheetView != null) {
            try {
                this.windowManager.removeView(this.buySheetView);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.buySheetView = null;
        }
    }

    private void useFood(String id) {
        new Thread(() -> {
            try {
                this.post("/api/use-food", "{\"itemId\":\"" + id + "\"}");
                this.refresh();
                this.fetchShop();
                this.main.post(() -> {
                    this.closePanel();
                    this.toast("\u597d\u5403");
                    this.feedback();
                    this.showBackpack();
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast(this.friendly(e)));
            }
        }).start();
    }

    private void placeItem(String id) {
        new Thread(() -> {
            try {
                this.post("/api/place", "{\"itemId\":\"" + id + "\"}");
                this.fetchShop();
                this.main.post(() -> {
                    this.closePanel();
                    this.toast(this.roam ? "\u653e\u597d\u4e86" : "\u653e\u597d\u4e86\uff0c\u6492\u6b22\u65f6\u80fd\u770b\u5230");
                    this.showBackpack();
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast(this.friendly(e)));
            }
        }).start();
    }

    private void equipSkin(String id) {
        this.closePanel();
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("itemId", id);
                this.post("/api/shop/equip", body.toString());
                this.main.post(() -> {
                    this.refresh();
                    this.toast("换好衣服啦");
                });
            } catch (Exception e) {
                this.main.post(() -> this.toast("换装失败，再试一次"));
            }
        }).start();
    }

    private void unplaceItem(String id) {
        new Thread(() -> {
            try {
                this.post("/api/unplace", "{\"itemId\":\"" + id + "\"}");
                this.fetchShop();
                this.main.post(() -> {
                    this.closePanel();
                    this.toast("\u6536\u8fdb\u80cc\u5305\u4e86");
                    this.showBackpack();
                });
            }
            catch (Exception e) {
                this.main.post(() -> this.toast(this.friendly(e)));
            }
        }).start();
    }

    private String friendly(Exception e) {
        String message;
        String string = message = e.getMessage() == null ? "" : e.getMessage();
        if (message.contains("not enough")) {
            return "\u6210\u957f\u503c\u4e0d\u591f";
        }
        if (message.contains("already owned")) {
            return "\u5df2\u7ecf\u62e5\u6709\u4e86";
        }
        if (message.contains("max 3")) {
            return "\u6700\u591a\u653e 3 \u4e2a";
        }
        if (message.contains("not owned")) {
            return "\u8fd8\u6ca1\u4e70";
        }
        if (message.contains("already placed")) {
            return "\u5df2\u7ecf\u653e\u7740\u4e86";
        }
        return "\u64cd\u4f5c\u5931\u8d25";
    }

    private void showDiary() {
        LinearLayout card = this.card();
        LinearLayout header = new LinearLayout((Context)this);
        header.setOrientation(0);
        header.setGravity(16);
        TextView title = new TextView((Context)this);
        title.setText((CharSequence)"\u6210\u957f\u65e5\u8bb0");
        title.setTextSize(16.0f);
        title.setTextColor(-9745846);
        header.addView((View)title, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView close = this.pill("\u5173\u95ed");
        close.setOnClickListener(v -> this.closePanel());
        header.addView((View)close, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(this.dp(64), this.dp(32)));
        card.addView((View)header);
        TextView status = new TextView((Context)this);
        status.setText((CharSequence)"\u52a0\u8f7d\u4e2d\u2026");
        status.setTextSize(11.0f);
        status.setTextColor(-1718986150);
        status.setPadding(0, this.dp(6), 0, this.dp(8));
        card.addView((View)status);
        ScrollView scroll = new ScrollView((Context)this);
        LinearLayout list = new LinearLayout((Context)this);
        list.setOrientation(1);
        scroll.addView((View)list);
        card.addView((View)scroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.showPanel((View)card, 300, 420);
        new Thread(() -> {
            try {
                JSONArray items = new JSONObject(this.get("/api/diary")).optJSONArray("items");
                this.main.post(() -> this.renderDiary(list, status, items));
            }
            catch (Exception e) {
                this.main.post(() -> status.setText((CharSequence)"\u8fde\u4e0d\u4e0a\u670d\u52a1\u5668"));
            }
        }).start();
    }

    private void renderDiary(LinearLayout list, TextView status, JSONArray items) {
        list.removeAllViews();
        if (items == null || items.length() == 0) {
            status.setText((CharSequence)"\u8fd8\u6ca1\u6709\u8bb0\u5f55\uff0c\u7b49\u4ed6\u7ed9\u4f60\u52a0\u5206\u3002");
            return;
        }
        status.setText((CharSequence)("\u5171 " + items.length() + " \u6761"));
        for (int i = 0; i < items.length(); ++i) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            String reason = item.optString("reason", "");
            int amount = item.optInt("amount", 0);
            String time = item.optString("createdAt", "");
            if (time.length() >= 16) {
                time = time.substring(0, 16).replace('T', ' ');
            }
            TextView entry = new TextView((Context)this);
            entry.setText((CharSequence)(reason + "   +" + amount + "\n" + time));
            entry.setTextSize(12.0f);
            entry.setTextColor(-9745846);
            entry.setLineSpacing((float)this.dp(3), 1.0f);
            entry.setPadding(this.dp(10), this.dp(8), this.dp(10), this.dp(8));
            GradientDrawable background = new GradientDrawable();
            background.setCornerRadius((float)this.dp(10));
            background.setColor(-1798);
            entry.setBackground((Drawable)background);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = this.dp(6);
            list.addView((View)entry, (ViewGroup.LayoutParams)lp);
        }
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout((Context)this);
        card.setOrientation(1);
        card.setPadding(this.dp(16), this.dp(16), this.dp(16), this.dp(16));
        card.setClickable(true);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(20));
        background.setColor(-1);
        background.setStroke(this.dp(1), 584682664);
        card.setBackground((Drawable)background);
        return card;
    }

    private TextView pill(String text) {
        TextView view = new TextView((Context)this);
        view.setText((CharSequence)text);
        view.setTextSize(12.0f);
        view.setTextColor(-863348134);
        view.setGravity(17);
        view.setPadding(this.dp(10), 0, this.dp(10), 0);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius((float)this.dp(18));
        background.setColor(-134668);
        view.setBackground((Drawable)background);
        return view;
    }

    private void showPanel(View card, int widthDp, int heightDp) {
        this.showPanelAt(card, widthDp, heightDp, 17);
    }

    private void showPanelAt(View card, int widthDp, int heightDp, int gravity) {
        this.pauseWander();
        if (this.panelOpen) {
            this.closePanel();
        }
        FrameLayout scrim = new FrameLayout((Context)this);
        scrim.setBackgroundColor(gravity == 81 ? 0x22000000 : 0x66000000);
        scrim.setOnClickListener(v -> this.closePanel());
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(this.dp(widthDp), this.dp(heightDp), gravity);
        if (gravity == 81) {
            lp.bottomMargin = this.dp(18);
        }
        scrim.addView(card, (ViewGroup.LayoutParams)lp);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, this.overlayType(), 264, -3);
        params.gravity = 0x800033;
        this.windowManager.addView((View)scrim, (ViewGroup.LayoutParams)params);
        this.panelView = scrim;
        this.panelOpen = true;
    }

    private void closePanel() {
        this.removeBuySheet();
        if (this.panelView != null) {
            try {
                this.windowManager.removeView(this.panelView);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.panelView = null;
        this.panelOpen = false;
        this.weatherCardOpen = false;
        this.weatherDetailView = null;
        this.weatherLineView = null;
        if (!this.menuOpen && !this.dragging) {
            this.applyPendingRoam();
            this.scheduleWander();
        }
    }

    private void feed(int requested) {
        int amount = Math.min(Math.max(requested, 1), this.growthValue);
        if (amount <= 0) {
            this.toast("\u8fd8\u6ca1\u6709\u6210\u957f\u503c\uff0c\u7b49\u4ed6\u5148\u52a0\u5206");
            return;
        }
        new Thread(() -> {
            try {
                this.post("/api/feed", "{\"amount\":" + amount + "}");
                this.refresh();
                this.toast("\u597d\u5403\uff01\u6210\u957f\u5ea6 +" + amount);
                this.main.post(this::feedback);
            }
            catch (Exception e) {
                this.toast("\u5582\u98df\u5931\u8d25\uff1a" + e.getMessage());
            }
        }).start();
    }

    private String get(String path) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + path).openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("Authorization", "Bearer <REDACTED_TOKEN>");
        int code = connection.getResponseCode();
        InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
        String body = this.read(stream);
        if (code != 200) {
            throw new IOException("HTTP " + code);
        }
        return body;
    }

    private String post(String path, String json) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + path).openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("Authorization", "Bearer <REDACTED_TOKEN>");
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        try (OutputStream output = connection.getOutputStream();){
            output.write(json.getBytes(StandardCharsets.UTF_8));
        }
        int code = connection.getResponseCode();
        InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
        String body = this.read(stream);
        if (code != 200) {
            throw new IOException("HTTP " + code + " " + body);
        }
        return body;
    }

    private void removeTempMessages() {
        for (int i = this.petChat.length() - 1; i >= 0; --i) {
            JSONObject item = this.petChat.optJSONObject(i);
            if (item == null || !item.optBoolean("temp")) continue;
            this.petChat.remove(i);
        }
    }

    private String postLong(String path, String json) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + path).openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty("Authorization", "Bearer <REDACTED_TOKEN>");
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        try (OutputStream output = connection.getOutputStream();){
            output.write(json.getBytes(StandardCharsets.UTF_8));
        }
        int code = connection.getResponseCode();
        InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
        String body = this.read(stream);
        if (code != 200) {
            throw new IOException("HTTP " + code + " " + body);
        }
        return body;
    }

    private String read(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));){
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line);
            }
        }
        return text.toString();
    }

    private void toast(String text) {
        this.main.post(() -> Toast.makeText((Context)this, (CharSequence)text, (int)0).show());
    }

    private int overlayType() {
        return Build.VERSION.SDK_INT >= 26 ? 2038 : 2002;
    }

    private int dp(int value) {
        return Math.round(this.density * (float)value);
    }

    private void centerPet() {
        if (this.petView == null || this.petView.getParent() == null) {
            return;
        }
        int screenWidth = this.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = this.getResources().getDisplayMetrics().heightPixels;
        int width = this.petView.getWidth() > 0 ? this.petView.getWidth() : this.dp(156);
        int height = this.petView.getHeight() > 0 ? this.petView.getHeight() : this.dp(190);
        this.petParams.x = Math.max(0, (screenWidth - width) / 2);
        this.petParams.y = Math.max(0, (screenHeight - height) / 2);
        try {
            this.windowManager.updateViewLayout((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.savePosition();
    }

    private void hidePet() {
        if (this.hidden) {
            return;
        }
        this.hidden = true;
        this.stopWandFollow(false);
        this.dismissSpeechBubble();
        if (this.showingMessage) {
            this.dismissMessageBubble();
        }
        this.dismissInviteBubble();
        this.stopBirthdayMusic();
        this.dismissEventOverlay();
        this.closeChat();
        this.closeMenu();
        this.closePanel();
        this.closeCollectionOverlay();
        this.pauseWander();
        if (this.pointBubble != null) {
            this.main.removeCallbacks(this.pointDismissTask);
            try {
                this.windowManager.removeView((View)this.pointBubble);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.pointBubble = null;
            if (this.currentPoint != null) {
                this.pointQueue.add(this.currentPoint);
                this.currentPoint = null;
            }
            this.showingPoint = false;
        }
        if (this.petView != null && this.petView.getParent() != null) {
            try {
                this.windowManager.removeView((View)this.petView);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        for (Prop prop : this.props) {
            if (prop.view.getParent() == null) continue;
            try {
                this.windowManager.removeView((View)prop.view);
            }
            catch (Exception exception) {}
        }
        this.updateNotification();
    }

    private void showPet() {
        if (this.userHidden || this.appMode || this.treeMode) {
            this.hidden = true;
            return;
        }
        if (!Settings.canDrawOverlays((Context)this)) {
            this.hidden = true;
            this.toast("\u5148\u5728 App \u91cc\u5141\u8bb8\u60ac\u6d6e\u7a97");
            return;
        }
        if (!this.hidden) {
            return;
        }
        this.hidden = false;
        for (Prop prop : this.props) {
            if (!this.roam || prop.view.getParent() != null) continue;
            try {
                this.windowManager.addView((View)prop.view, (ViewGroup.LayoutParams)prop.params);
            }
            catch (Exception exception) {}
        }
        if (this.petView != null && this.petView.getParent() == null) {
            try {
                this.windowManager.addView((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.petParams.x = this.prefs.getInt("x", this.petParams.x);
        this.petParams.y = this.prefs.getInt("y", this.petParams.y);
        if (this.petView != null && this.petView.getParent() != null) {
            try {
                this.windowManager.updateViewLayout((View)this.petView, (ViewGroup.LayoutParams)this.petParams);
            } catch (Exception ignored) {
            }
        }
        this.updateNotification();
        this.refresh();
        this.scheduleWander();
        this.main.postDelayed(this::maybeShowPoint, 800L);
        this.main.postDelayed(this::maybeShowMessage, 1100L);
    }

    private void updateNotification() {
        NotificationManager manager = (NotificationManager)this.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(1, this.buildNotification());
        }
    }

    private void feedback() {
        Vibrator vibrator;
        if (this.prefs.getBoolean("haptic", true) && (vibrator = (Vibrator)this.getSystemService("vibrator")) != null) {
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createOneShot((long)18L, (int)-1));
            } else {
                vibrator.vibrate(18L);
            }
        }
        if (this.prefs.getBoolean("sound", true) && !this.isQuietHours() && this.tone != null) {
            this.tone.startTone(24, 60);
        }
    }

    private void checkUpdateIfDue() {
        long interval = 21600000L;
        if (System.currentTimeMillis() - this.updateCheckedAt < interval) {
            return;
        }
        this.updateCheckedAt = System.currentTimeMillis();
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject(this.get("/api/app/version"));
                int latest = data.optInt("versionCode", 0);
                String url = data.optString("url", "");
                String notes = data.optString("notes", "");
                if (latest <= this.currentVersionCode() || latest == this.lastUpdateNotice) {
                    return;
                }
                this.lastUpdateNotice = latest;
                this.prefs.edit().putInt("lastUpdateNotice", latest).apply();
                String fullUrl = url.startsWith("http") ? url : Config.BASE + url;
                Intent open = new Intent((Context)this, MainActivity.class);
                open.addFlags(0x10000000);
                PendingIntent pending = PendingIntent.getActivity((Context)this, (int)2, (Intent)open, (int)0xC000000);
                Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder((Context)this, "pet_v2") : new Notification.Builder((Context)this);
                builder.setContentTitle((CharSequence)"\u4e91\u5ba0\u7269\u6709\u65b0\u7248\u672c").setContentText((CharSequence)(notes.isEmpty() ? "\u70b9\u8fd9\u91cc\u66f4\u65b0\uff0c\u4e0d\u7528\u91cd\u65b0\u627e\u5b89\u88c5\u5305" : notes)).setSmallIcon(17301634).setContentIntent(pending).setAutoCancel(true);
                NotificationManager manager = (NotificationManager)this.getSystemService(NotificationManager.class);
                if (manager != null) {
                    manager.notify(2, builder.build());
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }).start();
    }

    private int currentVersionCode() {
        try {
            return this.getPackageManager().getPackageInfo((String)this.getPackageName(), (int)0).versionCode;
        }
        catch (Exception e) {
            return 0;
        }
    }

    private Notification buildNotification() {
        String channelId = "pet_v2";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(channelId, (CharSequence)"宠物运行中", 2);
            NotificationManager manager = (NotificationManager)this.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
                manager.deleteNotificationChannel("pet");
            }
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder((Context)this, channelId) : new Notification.Builder((Context)this);
        Intent toggle = new Intent((Context)this, PetService.class).setAction(ACTION_TOGGLE);
        PendingIntent pending = PendingIntent.getService((Context)this, (int)0, (Intent)toggle, (int)0xC000000);
        return builder.setContentTitle((CharSequence)"云宠物").setContentText((CharSequence)(this.hidden ? "已收起，点这里显示" : "它在桌面上待着")).setSmallIcon(17301514).setLargeIcon(BitmapFactory.decodeResource(this.getResources(), R.drawable.ic_launcher)).setOngoing(true).addAction(17301591, (CharSequence)(this.hidden ? "显示" : "收起"), pending).build();
    }

    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_SHOW.equals(action)) {
                this.userHidden = false;
                this.prefs.edit().putBoolean("userHidden", false).apply();
                if (!this.appMode && !this.treeMode) this.showPet();
                this.updateNotification();
            } else if (ACTION_HIDE.equals(action)) {
                this.userHidden = true;
                this.prefs.edit().putBoolean("userHidden", true).apply();
                this.hidePet();
                this.updateNotification();
            } else if (ACTION_TOGGLE.equals(action)) {
                this.userHidden = !this.userHidden;
                this.prefs.edit().putBoolean("userHidden", this.userHidden).apply();
                if (this.userHidden) this.hidePet(); else this.showPet();
                this.updateNotification();
            } else if (ACTION_DETAIL.equals(action)) {
                if (this.hidden) {
                    this.showPet();
                }
                this.showPetDetail();
            } else if (ACTION_PLAY_ACTION.equals(action)) {
                String kind = intent.getStringExtra("action");
                if (kind != null && !kind.isEmpty()) {
                    if (this.appMode && this.hidden && !this.userHidden) {
                        this.showPet();
                        this.playWarmAction(kind, true);
                        this.main.postDelayed(() -> {
                            if (this.appMode) this.hidePet();
                        }, 7000L);
                    } else if (!this.hidden) {
                        this.playWarmAction(kind, true);
                    }
                }
            } else if (ACTION_FEED.equals(action)) {
                this.showFoodPanel();
            } else if (ACTION_SHOP.equals(action)) {
                this.showShop();
            } else if (ACTION_BAG.equals(action)) {
                this.showBackpack();
            } else if (ACTION_COLLECTION.equals(action)) {
                this.showCollectionOverlay();
            } else if (ACTION_ACTIONS.equals(action)) {
                this.showWarmActions();
            } else if (ACTION_CAMERA.equals(action)) {
                this.openPhotoTool();
            } else if (ACTION_CHAT.equals(action)) {
                if (Settings.canDrawOverlays((Context)this)) this.showChat();
                else this.toast("\u5148\u5728 App \u91cc\u5141\u8bb8\u60ac\u6d6e\u7a97");
            } else if (ACTION_SPEECH_TO_BUBBLE.equals(action)) {
                if (this.speakingText != null && !this.speakingText.isEmpty()) {
                    this.showSpeechBubble(this.speakingText.length() > 90
                            ? this.speakingText.substring(0, 90) + "…" : this.speakingText, 6000, false);
                }
            } else if (ACTION_STOP_SPEAK.equals(action)) {
                this.stopSpeaking();
            } else if (ACTION_BIRTHDAY_REPLAY.equals(action)) {
                this.birthdayReplay = true;
                boolean big = intent.getBooleanExtra("big", false);
                this.themeTitle = "生日";
                this.themeMessage = big ? "生日快乐。今天你是主角。" : "小生日快乐。今天也慢慢过。";
                this.applyThemeOutfit();
                this.applyThemeSkin();
                this.main.postDelayed(() -> {
                    this.themeTitle = "";
                    this.themeMessage = "";
                    this.applyThemeOutfit();
                    this.applyThemeSkin();
                }, 15000L);
                this.showEventOverlay(null, big ? "大生日" : "小生日",
                        big ? "生日快乐。今天你是主角。" : "小生日快乐。今天也慢慢过。");
            } else if (ACTION_SPEAK_TEXT.equals(action)) {
                String speech = intent.getStringExtra("text");
                if (speech != null && !speech.trim().isEmpty()) {
                    this.speakPrepared(speech, null);
                }
            } else if (ACTION_APP_OPEN.equals(action)) {
                this.appMode = true;
                if (!this.hidden) this.hidePet();
            } else if (ACTION_APP_CLOSE.equals(action)) {
                this.appMode = false;
                if (!this.userHidden && !this.treeMode) this.showPet();
            } else if (ACTION_TREE_OPEN.equals(action)) {
                this.treeMode = true;
                if (!this.hidden) this.hidePet();
            } else if (ACTION_TREE_CLOSE.equals(action)) {
                this.treeMode = false;
                if (!this.userHidden && !this.appMode) this.showPet();
            } else if (ACTION_CHECK_UPDATE.equals(action)) {
                this.updateCheckedAt = 0L;
                this.checkUpdateIfDue();
            } else if (ACTION_TEST_EVENT.equals(action)) {
                this.showEventOverlay("\u751f\u65e5\u5feb\u4e50", "\u4eca\u5929\u4f60\u662f\u4e3b\u89d2\uff0c\u8bb8\u4e2a\u613f\u5427\u3002");
            }
        }
        return 1;
    }

    public void onDestroy() {
        this.destroyed = true;
        this.main.removeCallbacks(this.behaviorTask);
        this.main.removeCallbacks(this.warmActionTask);
        if (this.tts != null) {
            this.tts.stop();
            this.tts.shutdown();
            this.tts = null;
        }
        if (this.voiceRecognizer != null) {
            this.voiceRecognizer.destroy();
            this.voiceRecognizer = null;
        }
        this.stopWandFollow(false);
        this.dismissSpeechBubble();
        this.dismissMessageBubble();
        this.dismissInviteBubble();
        this.dismissEventOverlay();
        this.closeChat();
        this.removeBuySheet();
        if (this.poller != null) {
            this.poller.shutdownNow();
            this.poller = null;
        }
        if (this.screenReceiver != null) {
            try {
                this.unregisterReceiver(this.screenReceiver);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.screenReceiver = null;
        }
        if (this.imagePickReceiver != null) {
            try {
                this.unregisterReceiver(this.imagePickReceiver);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.imagePickReceiver = null;
        }
        if (this.pointBubble != null) {
            this.main.removeCallbacks(this.pointDismissTask);
            try {
                this.windowManager.removeView((View)this.pointBubble);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.pointBubble = null;
        }
        if (this.tone != null) {
            this.tone.release();
            this.tone = null;
        }
        this.pauseWander();
        this.closeMenu();
        this.closePanel();
        for (ObjectAnimator animation : this.playAnimators) {
            animation.cancel();
        }
        this.playAnimators.clear();
        if (this.playScene != null) {
            try {
                this.windowManager.removeView(this.playScene);
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.playScene = null;
        }
        for (Prop prop : this.props) {
            if (prop.anim != null) prop.anim.cancel();
            if (prop.idleAnim != null) prop.idleAnim.cancel();
            try {
                this.windowManager.removeView((View)prop.view);
            }
            catch (Exception exception) {}
        }
        this.props.clear();
        if (this.petView != null) {
            this.petView.stop();
            if (this.petView.getParent() != null && this.windowManager != null) {
                this.windowManager.removeView((View)this.petView);
            }
        }
        super.onDestroy();
    }

    public IBinder onBind(Intent intent) {
        return null;
    }

    private static class Prop {
        String id;
        String name;
        String pose;
        int widthDp;
        int heightDp;
        int slot;
        int freeX;
        int freeY;
        float scale = 1f;
        android.view.ScaleGestureDetector scaleDetector;
        Bitmap bitmap;
        ImageView view;
        WindowManager.LayoutParams params;
        float downX;
        float downY;
        int startX;
        int startY;
        boolean moved;
        ValueAnimator anim;
        ValueAnimator idleAnim;

        private Prop() {
        }
    }

    private static class PointLog {
        final int id;
        final int amount;
        final String reason;
        final String message;

        PointLog(int id, int amount, String reason, String message) {
            this.id = id;
            this.amount = amount;
            this.reason = reason;
            this.message = message;
        }
    }

    private static class Message {
        final int id;
        final String text;
        final String createdAt;

        Message(int id, String text, String createdAt) {
            this.id = id;
            this.text = text;
            this.createdAt = createdAt;
        }
    }
}
