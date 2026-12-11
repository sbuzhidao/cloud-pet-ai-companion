package com.yunpet.keeper;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DownloadManager;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Environment;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends Activity {

    private static final String DEFAULT_TOKEN =
            "4715b5e99a9573cb8cbef4bc3e86fe8c87a27e7b0fb96771";
    private boolean updateDialogShowing = false;
    private long updateDownloadId = -1L;
    private ProgressDialog downloadProgress;
    private boolean installingUpdate = false;
    private boolean pendingInstallApk = false;
    private TextView relayPreview;
    private TextView relayDot;
    private long lastDownloadBytes = -1L;
    private int downloadStallTicks = 0;
    private final BroadcastReceiver updateDownloadReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) return;
            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
            if (id != updateDownloadId) return;
            DownloadManager manager = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
            if (manager == null) return;
            Cursor cursor = manager.query(new DownloadManager.Query().setFilterById(id));
            if (cursor == null) return;
            try {
                if (!cursor.moveToFirst()) return;
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                if (status != DownloadManager.STATUS_SUCCESSFUL) {
                    Toast.makeText(MainActivity.this, "下载失败，再打开重试", Toast.LENGTH_LONG).show();
                    return;
                }
                File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "keeper-update.apk");
                Uri apk = ApkFileProvider.uriFor(getPackageName(), file.getName());
                Intent install = new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(apk, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(install);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "安装器打不开：" + e.getMessage(), Toast.LENGTH_LONG).show();
            } finally {
                cursor.close();
            }
        }
    };
    private static final int REQ_CAKE_IMAGE = 1001;

    private EditText serverField;
    private EditText tokenField;
    private EditText amountField;
    private EditText reasonField;
    private EditText whisperField;
    private EditText messageField;
    private EditText cityField;
    private EditText labelField;
    private EditText memoryField;
    private TextView status;
    private SharedPreferences prefs;
    private final Handler main = new Handler(Looper.getMainLooper());
    private Dialog chatDialog;
    private String uploadName = "event_birthday_cake.png";
    private LinearLayout chatList;
    private ScrollView chatScroll;
    private EditText chatInput;
    private FrameLayout content;
    private View homeView;
    private LinearLayout detailsBox;
    private View chatView;
    private View eventsView;
    private View myView;
    private View meView;
    private final TextView[] tabViews = new TextView[4];
    private boolean chatActive = false;
    private int chatLoadSeq = 0;
    private LinearLayout homeList;
    private LinearLayout eventsList;
    private final Runnable chatPoll = new Runnable() {
        @Override
        public void run() {
            if (!chatActive) return;
            loadChat();
            main.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("keeper", MODE_PRIVATE);
        IntentFilter downloadFilter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(updateDownloadReceiver, downloadFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(updateDownloadReceiver, downloadFilter);
        }

        final Thread.UncaughtExceptionHandler previousHandler =
                Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            StringBuilder trace = new StringBuilder();
            trace.append(throwable.toString()).append("\n");
            for (StackTraceElement element : throwable.getStackTrace()) {
                trace.append("  at ").append(element).append("\n");
            }
            prefs.edit().putString("lastCrash", trace.toString()).apply();
            Log.e("KeeperCrash", "uncaught", throwable);
            if (previousHandler != null) {
                previousHandler.uncaughtException(thread, throwable);
            }
        });

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("云宠物 · 饲养员");
        title.setTextSize(24);
        root.addView(title);

        serverField = addField(root, "服务器",
                KeeperServer.base(this), false);
        if ("prod".equals(BuildConfig.FLAVOR)) serverField.setEnabled(false);
        tokenField = addField(root, "KEEPER_TOKEN", DEFAULT_TOKEN, true);
        TextView tokenHint = new TextView(this);
        tokenHint.setText("已内置测试 Token，直接点「加分」就行；正式版会换成登录。");
        tokenHint.setTextSize(12);
        root.addView(tokenHint);

        Button useDefault = new Button(this);
        useDefault.setText("用内置 Token");
        useDefault.setOnClickListener(v -> {
            tokenField.setText(DEFAULT_TOKEN);
            status.setText("已恢复内置 Token，点「刷新状态」。");
        });
        root.addView(useDefault, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        amountField = addField(root, "加分数量", "10", false);
        amountField.setInputType(InputType.TYPE_CLASS_NUMBER);
        reasonField = addField(root, "原因（会写进日记）", "今天早睡了", false);
        whisperField = addField(root, "悄悄话（可选，宠物会说给她）", "", false);

        Button paste = new Button(this);
        paste.setText("粘贴 Token");
        paste.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip()
                    && clipboard.getPrimaryClip() != null
                    && clipboard.getPrimaryClip().getItemCount() > 0) {
                CharSequence text = clipboard.getPrimaryClip()
                        .getItemAt(0).coerceToText(this);
                String token = normalizeToken(text.toString());
                tokenField.setText(token);
                status.setText("已粘贴 Token，长度 " + token.length()
                        + "。点「刷新状态」看身份。");
            } else {
                status.setText("剪贴板是空的");
            }
        });
        root.addView(paste, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button add = new Button(this);
        add.setText("加分");
        add.setOnClickListener(v -> addPoints());
        root.addView(add, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button refresh = new Button(this);
        refresh.setText("刷新状态");
        refresh.setOnClickListener(v -> getState());
        root.addView(refresh, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button prices = new Button(this);
        prices.setText("商品价格");
        prices.setOnClickListener(v -> managePrices());
        root.addView(prices, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button petStatus = new Button(this);
        petStatus.setText("宠物状态");
        petStatus.setOnClickListener(v -> checkPetStatus());
        root.addView(petStatus, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        messageField = addField(root, "想对她说", "想你喽，有没有早睡", false);
        Button sendMessage = new Button(this);
        sendMessage.setText("发消息");
        sendMessage.setOnClickListener(v -> sendMessage());
        root.addView(sendMessage, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button chat = new Button(this);
        chat.setText("聊天");
        chat.setOnClickListener(v -> showChat());
        root.addView(chat, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        cityField = addField(root, "天气城市（留空自动按 IP）",
                prefs.getString("city", ""), false);
        Button saveCity = new Button(this);
        saveCity.setText("保存城市");
        saveCity.setOnClickListener(v -> saveCity());
        root.addView(saveCity, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        labelField = addField(root, "我的称呼（她看到的）",
                prefs.getString("label", "它"), false);
        Button saveLabel = new Button(this);
        saveLabel.setText("保存称呼");
        saveLabel.setOnClickListener(v -> saveLabel());
        root.addView(saveLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        memoryField = addField(root, "新增记忆", "她喜欢草莓", false);
        Button addMemory = new Button(this);
        addMemory.setText("添加记忆");
        addMemory.setOnClickListener(v -> addMemory());
        root.addView(addMemory, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button memories = new Button(this);
        memories.setText("记忆列表");
        memories.setOnClickListener(v -> showMemories());
        root.addView(memories, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button events = new Button(this);
        events.setText("活动");
        events.setOnClickListener(v -> showEvents());
        root.addView(events, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        Button reset = new Button(this);
        reset.setText("清空测试数据");
        reset.setOnClickListener(v -> reset());
        root.addView(reset, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        status = new TextView(this);
        status.setTextSize(14);
        status.setPadding(0, dp(16), 0, 0);
        root.addView(status);

        setContentView(scroll);
        meView = scroll;
        buildShell();
        showTab(0);
        checkKeeperUpdate();
        if (tokenField.getText().toString().trim().isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN，再点「刷新状态」验证身份。");
        } else {
            getState();
        }
    }

    private void buildShell() {
        FrameLayout shell = new FrameLayout(this);
        shell.setBackgroundColor(0xFFFFF8F3);

        content = new FrameLayout(this);
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        contentParams.bottomMargin = dp(70);
        contentParams.topMargin = dp(48);
        shell.addView(content, contentParams);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setBackgroundColor(0xFFFFFDFB);

        String[] labels = {"聊天", "守护者小屋", "活动"};
        int[] indexes = {1, 0, 2};
        for (int i = 0; i < labels.length; i++) {
            TextView tab = new TextView(this);
            tab.setText(labels[i]);
            tab.setTextSize(i == 1 ? 15 : 13);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(0, dp(6), 0, dp(6));
            tab.setTextColor(i == 1 ? 0xFF8A5A5A : 0xFFA07A7A);
            if (i == 1) tab.setTypeface(Typeface.create("serif", Typeface.BOLD));
            final int index = indexes[i];
            tab.setOnClickListener(v -> showTab(index));
            tabViews[index] = tab;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, i == 1 ? 1.35f : 1f);
            bar.addView(tab, params);
        }

        TextView mine = new TextView(this);
        mine.setText("我的");
        mine.setTextSize(13);
        mine.setTextColor(0xFF8A5A5A);
        mine.setPadding(dp(14), dp(8), dp(14), dp(8));
        GradientDrawable mineBg = new GradientDrawable();
        mineBg.setCornerRadius(dp(18));
        mineBg.setColor(0xFFFFFDFB);
        mineBg.setStroke(dp(1), 0x22C9A45C);
        mine.setBackground(mineBg);
        mine.setOnClickListener(v -> showTab(3));
        FrameLayout.LayoutParams mineParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        mineParams.topMargin = dp(46);
        mineParams.rightMargin = dp(8);
        shell.addView(mine, mineParams);

        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(66), Gravity.BOTTOM);
        shell.addView(bar, barParams);
        setContentView(shell);
    }

    private void showTab(int index) {
        if (index != 1) {
            chatActive = false;
            main.removeCallbacks(chatPoll);
        }
        content.removeAllViews();

        if (index == 0) {
            if (homeView == null) homeView = buildHomeView();
            content.addView(homeView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            loadDashboard();
        } else if (index == 1) {
            if (chatView == null) chatView = buildChatView();
            content.addView(chatView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            chatActive = true;
            loadChat();
            main.removeCallbacks(chatPoll);
            main.postDelayed(chatPoll, 500);
        } else if (index == 2) {
            if (eventsView == null) eventsView = buildEventsView();
            content.addView(eventsView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            loadEventsInline();
        } else {
            if (myView == null) myView = buildMyView();
            content.addView(myView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }

        for (int i = 0; i < tabViews.length; i++) {
            if (tabViews[i] == null) continue;
            tabViews[i].setTextColor(i == index ? 0xFFE85D75 : 0xFF8A5A5A);
        }
    }

    private static String normalizeToken(String raw) {
        if (raw == null) return "";
        String token = raw.trim();
        if (token.toLowerCase().startsWith("bearer ")) {
            token = token.substring(7).trim();
        }
        if (token.startsWith("KEEPER_TOKEN=")) {
            token = token.substring("KEEPER_TOKEN=".length()).trim();
        }
        if (token.startsWith("OWNER_TOKEN=")) {
            token = token.substring("OWNER_TOKEN=".length()).trim();
        }
        token = token.replace("\"", "").replace("'", "");
        return token.replaceAll("\\s+", "");
    }

    private EditText addField(LinearLayout root, String label, String value, boolean password) {
        TextView title = new TextView(this);
        title.setText(label);
        title.setPadding(0, dp(12), 0, dp(4));
        root.addView(title);

        EditText edit = new EditText(this);
        edit.setText(value);
        if (password) {
            edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }
        root.addView(edit, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return edit;
    }

    private void save() {
        String token = normalizeToken(tokenField.getText().toString());
        if (!token.equals(tokenField.getText().toString())) {
            tokenField.setText(token);
        }
        prefs.edit()
                .putString("server", serverField.getText().toString().trim())
                .putString("token", token)
                .apply();
    }

    private void addPoints() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }
        int amount;
        try {
            amount = Integer.parseInt(amountField.getText().toString().trim());
        } catch (NumberFormatException e) {
            status.setText("数量要填数字");
            return;
        }
        String reason = reasonField.getText().toString().trim();
        if (reason.isEmpty()) {
            status.setText("原因不能空");
            return;
        }
        String whisper = whisperField.getText().toString().trim();
        if (whisper.length() > 120) {
            status.setText("悄悄话最多 120 个字");
            return;
        }
        save();
        status.setText("发送中…");

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("amount", amount);
                body.put("reason", reason);
                body.put("message", whisper);
                String result = request("POST", "/api/points", body);
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("失败：" + e.getMessage()));
            }
        }).start();
    }

    private void getState() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }
        save();
        new Thread(() -> {
            try {
                String who = request("GET", "/api/whoami", null);
                String state = request("GET", "/api/state", null);
                String role = "?";
                try {
                    int nl = who.indexOf('\n');
                    if (nl >= 0) {
                        role = new JSONObject(who.substring(nl + 1)).optString("role", "?");
                    }
                } catch (Exception ignored) {
                }
                final String roleText = role;
                main.post(() -> status.setText(
                        "当前身份：" + roleText + "\n\n" + who + "\n\n" + state));
            } catch (Exception e) {
                main.post(() -> status.setText("连不上：" + e.getMessage()));
            }
        }).start();
    }

    private void reset() {
        save();
        new Thread(() -> {
            try {
                String result = request("POST", "/api/reset", null);
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("失败：" + e.getMessage()));
            }
        }).start();
    }

    private void checkPetStatus() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }
        save();
        status.setText("读取状态…");

        new Thread(() -> {
            try {
                String statusRaw = request("GET", "/api/pet/status", null);
                String messagesRaw = request("GET", "/api/admin/messages", null);

                JSONObject pet = new JSONObject(afterNewline(statusRaw));
                JSONArray messages = new JSONObject(afterNewline(messagesRaw))
                        .optJSONArray("items");

                StringBuilder text = new StringBuilder();
                text.append(pet.optBoolean("online") ? "在线" : "离线");
                text.append(pet.optBoolean("visible") ? " · 桌面显示中" : " · 已收起");
                int battery = pet.optInt("battery", -1);
                if (battery >= 0) text.append(" · 电量 ").append(battery).append("%");
                text.append("\n最后在线：").append(pet.optString("lastSeen", "未知"));
                text.append("\n\n最近消息：");

                if (messages == null || messages.length() == 0) {
                    text.append("\n暂无");
                } else {
                    int start = Math.max(0, messages.length() - 6);
                    for (int i = start; i < messages.length(); i++) {
                        JSONObject item = messages.optJSONObject(i);
                        if (item == null) continue;
                        text.append("\n· ").append(item.optString("text", ""));
                        String seenValue = item.optString("seenAt", "");
                        String deliveredValue = item.optString("deliveredAt", "");
                        boolean seenOk = seenValue != null && !seenValue.isEmpty() && !"null".equals(seenValue);
                        boolean deliveredOk = deliveredValue != null && !deliveredValue.isEmpty() && !"null".equals(deliveredValue);
                        if (seenOk) {
                            text.append("  [已读]");
                        } else if (deliveredOk) {
                            text.append("  [已送达]");
                        } else {
                            text.append("  [已发送]");
                        }
                        String reply = item.optString("reply", "");
                        if (!reply.isEmpty()) {
                            text.append("\n  ↩ 她：").append(reply);
                        }
                    }
                }

                main.post(() -> status.setText(text.toString()));
            } catch (Exception e) {
                main.post(() -> status.setText("读取失败：" + e.getMessage()));
            }
        }).start();
    }

    private View buildHomeView() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFFF8F3);
        homeList = new LinearLayout(this);
        homeList.setOrientation(LinearLayout.VERTICAL);
        homeList.setPadding(dp(16), dp(16), dp(16), dp(16));
        scroll.addView(homeList, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void loadDashboard() {
        if (homeList == null) return;
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            homeList.removeAllViews();
            addHomeCard("首页", "先填 KEEPER_TOKEN。\n在「我的」里填服务器和 Token。");
            return;
        }

        new Thread(() -> {
            try {
                String raw = request("GET", "/api/admin/dashboard", null);
                JSONObject data = new JSONObject(afterNewline(raw));
                main.post(() -> renderDashboard(data));
            } catch (Exception e) {
                main.post(() -> {
                    if (homeList != null) {
                        homeList.removeAllViews();
                        addHomeCard("首页", "读取失败：" + e.getMessage());
                    }
                });
            }
        }).start();
    }

    private void renderDashboard(JSONObject data) {
        if (homeList == null) return;
        homeList.removeAllViews();

        TextView title = new TextView(this);
        title.setText("守护者小屋");
        title.setTextSize(23);
        title.setTextColor(0xFF6B4A4A);
        title.setPadding(0, 0, 0, dp(4));
        homeList.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("今天也来看它了。");
        subtitle.setTextSize(12);
        subtitle.setTextColor(0xFFA07A7A);
        subtitle.setPadding(0, 0, 0, dp(10));
        homeList.addView(subtitle);


        FrameLayout treeBox = new FrameLayout(this);
        ImageView treeHero = new ImageView(this);
        treeHero.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try (java.io.InputStream input = getAssets().open("tree_autumn_adult.png")) {
            treeHero.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (Exception ignored) {
        }
        treeBox.addView(treeHero, new FrameLayout.LayoutParams(-1, -1));

        ImageView miniPet = new ImageView(this);
        miniPet.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int heroStage = data.optJSONObject("state") == null ? 0 : data.optJSONObject("state").optInt("stage", 0);
        String heroPet = heroStage >= 3 ? "adult.png" : heroStage >= 2 ? "girl.png" : "bunny.png";
        try (java.io.InputStream input = getAssets().open(heroPet)) {
            miniPet.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (Exception ignored) {
        }
        FrameLayout.LayoutParams petMiniParams = new FrameLayout.LayoutParams(dp(92), dp(92),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        petMiniParams.bottomMargin = dp(14);
        treeBox.addView(miniPet, petMiniParams);

        TextView treeHint = new TextView(this);
        treeHint.setText("点树，看看小屋手账");
        treeHint.setTextSize(11);
        treeHint.setTextColor(0xFFA07A7A);
        treeHint.setGravity(Gravity.CENTER);
        treeHint.setPadding(0, dp(2), 0, dp(8));
        homeList.addView(treeHint);

        detailsBox = new LinearLayout(this);
        detailsBox.setOrientation(LinearLayout.VERTICAL);
        detailsBox.setVisibility(View.GONE);
        homeList.addView(detailsBox);

        treeBox.setOnClickListener(v -> {
            if (detailsBox != null) {
                detailsBox.setVisibility(detailsBox.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });
        LinearLayout.LayoutParams treeParams = new LinearLayout.LayoutParams(-1, dp(300));
        treeParams.setMargins(0, 0, 0, dp(8));
        homeList.addView(treeBox, treeParams);
        homeList.addView(buildTreeInfoCard(data));

        TextView leafEntry = new TextView(this);
        leafEntry.setText("看叶子  ›");
        leafEntry.setTextSize(13);
        leafEntry.setTextColor(0xFF8A5A5A);
        leafEntry.setGravity(Gravity.CENTER);
        leafEntry.setPadding(0, dp(9), 0, dp(9));
        GradientDrawable leafBg = new GradientDrawable();
        leafBg.setColor(0xFFFFFDFB);
        leafBg.setCornerRadius(dp(14));
        leafBg.setStroke(dp(1), 0x22C9A45C);
        leafEntry.setBackground(leafBg);
        leafEntry.setOnClickListener(v -> startActivity(new Intent(this, TreeActivity.class)));
        LinearLayout.LayoutParams leafParams = new LinearLayout.LayoutParams(-1, -2);
        leafParams.setMargins(0, 0, 0, dp(8));
        homeList.addView(leafEntry, leafParams);

        TextView dressEntry = new TextView(this);
        dressEntry.setText("她的搭配  ›");
        dressEntry.setTextSize(13);
        dressEntry.setTextColor(0xFF8A5A5A);
        dressEntry.setGravity(Gravity.CENTER);
        dressEntry.setPadding(0, dp(9), 0, dp(9));
        GradientDrawable dressBg = new GradientDrawable();
        dressBg.setColor(0xFFFFFDFB);
        dressBg.setCornerRadius(dp(14));
        dressBg.setStroke(dp(1), 0x22D98C9A);
        dressEntry.setBackground(dressBg);
        dressEntry.setOnClickListener(v -> startActivity(new Intent(this, DressUpViewActivity.class)));
        LinearLayout.LayoutParams dressParams = new LinearLayout.LayoutParams(-1, -2);
        dressParams.setMargins(0, 0, 0, dp(8));
        homeList.addView(dressEntry, dressParams);

        JSONObject weather = data.optJSONObject("weather");
        JSONObject settings = data.optJSONObject("settings");
        if (weather != null) {
            StringBuilder wb = new StringBuilder();
            wb.append(weather.optString("city", "未知地点"));
            wb.append(" · ").append(weather.optString("condition", "未知"));
            int temp = weather.optInt("temperature", Integer.MIN_VALUE);
            if (temp != Integer.MIN_VALUE) wb.append(" ").append(temp).append("°C");
            int feels = weather.optInt("apparentTemperature", Integer.MIN_VALUE);
            if (feels != Integer.MIN_VALUE) wb.append(" · 体感 ").append(feels).append("°C");
            int humidity = weather.optInt("humidity", Integer.MIN_VALUE);
            if (humidity != Integer.MIN_VALUE) wb.append(" · 湿度 ").append(humidity).append("%");
            int wind = weather.optInt("windSpeed", Integer.MIN_VALUE);
            if (wind != Integer.MIN_VALUE) wb.append(" · 风 ").append(wind).append("km/h");
            String updated = data.optString("weatherUpdatedAt", "");
            if (!updated.isEmpty()) wb.append("\n更新：").append(displayTime(updated));
            addHomeCard("她那边天气", wb.toString());
        } else {
            addHomeCard("她那边天气", "暂无天气数据\n等宠物联网后会自动更新");
        }

        JSONObject pet = data.optJSONObject("pet");
        JSONObject state = data.optJSONObject("state");
        JSONObject profile = data.optJSONObject("profile");
        JSONObject today = data.optJSONObject("today");
        JSONObject last = data.optJSONObject("last");
        JSONObject theme = data.optJSONObject("theme");
        JSONObject memories = data.optJSONObject("memories");
        JSONObject shop = data.optJSONObject("shop");

        if (pet != null) {
            StringBuilder sb = new StringBuilder();
            sb.append(pet.optBoolean("online") ? "在线" : "离线");
            sb.append(pet.optBoolean("visible") ? " · 桌面显示" : " · 已收起");
            sb.append(pet.optBoolean("screenOn") ? " · 亮屏" : " · 熄屏");
            int battery = pet.optInt("battery", -1);
            if (battery >= 0) sb.append(" · 电量 ").append(battery).append("%");
            if (pet.optBoolean("charging")) sb.append(" · 充电中");
            sb.append("\n最后在线：").append(displayTime(pet.optString("lastSeen", "")));
            sb.append("\n版本：").append(pet.optString("version", "未知"));
            long uptime = pet.optLong("uptime", 0);
            if (uptime > 0) sb.append(" · 已运行 ").append(duration(uptime));
            sb.append("\n").append(pet.optBoolean("roam") ? "撒欢" : "看家");
            addHomeCard("状态", sb.toString());
        }

        if (state != null) {
            StringBuilder sb = new StringBuilder();
            sb.append(state.optString("stageName", "蛋壳期"));
            sb.append(" · 成长 ").append(state.optInt("growthValue", 0));
            if (state.optInt("nextNeed", 0) > 0) {
                sb.append(" / ").append(state.optInt("nextNeed", 0));
            }
            sb.append("\n心情 ").append(state.optInt("mood", 70));
            sb.append(" · 饱食 ").append(state.optInt("satiety", 80));
            sb.append(" · 连续 ").append(state.optInt("streak", 0)).append(" 天");
            sb.append("\n陪伴 ").append(data.optInt("daysTogether", 1)).append(" 天");
            if (profile != null) {
                sb.append(" · 形态 ").append(profile.optInt("form", -1) < 0
                        ? "跟随成长" : "手动");
            }
            addHomeCard("成长", sb.toString());
        }

        if (today != null) {
            addHomeCard("今天", "加分 " + today.optInt("points", 0)
                    + " · 喂食 " + today.optInt("fed", 0)
                    + " · 消息 " + today.optInt("messages", 0)
                    + " · 回复 " + today.optInt("replies", 0)
                    + "\n主动行为 " + today.optInt("activeBehavior", 0)
                    + " · 摸摸 " + today.optInt("touches", 0));
        }

        if (theme != null) {
            JSONObject active = theme.optJSONObject("active");
            if (active != null) {
                addHomeCard("当前主题", active.optString("title", "")
                        + "\n" + shortDate(active.optString("start", ""))
                        + " ~ " + shortDate(active.optString("end", "")));
            } else {
                JSONObject next = theme.optJSONObject("next");
                addHomeCard("当前主题", next == null ? "日常模式"
                        : "下一个：" + next.optString("title", "")
                        + "\n" + shortDate(next.optString("start", "")));
            }
        }

        if (last != null) {
            JSONObject reply = last.optJSONObject("reply");
            String replyText = reply == null ? "暂无"
                    : reply.optString("reply", "暂无");
            addHomeCard("她的回应", "最近回复：" + replyText
                    + (reply == null ? "" : "\n" + displayTime(reply.optString("repliedAt", ""))));
        }

        JSONArray dates = data.optJSONArray("dates");
        if (dates != null && dates.length() > 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(3, dates.length()); i++) {
                JSONObject item = dates.optJSONObject(i);
                if (item == null) continue;
                if (sb.length() > 0) sb.append("\n");
                sb.append(item.optString("title", "日子"))
                        .append(" · ").append(item.optString("date", ""))
                        .append(" · ").append(dateDays(item.optString("date", "")));
            }
            addHomeCard("日子", sb.toString());
        }

        if (memories != null || shop != null) {
            StringBuilder sb = new StringBuilder();
            if (memories != null) {
                sb.append("记忆 ").append(memories.optInt("total", 0))
                        .append(" · 核心 ").append(memories.optInt("core", 0))
                        .append(" · 手动 ").append(memories.optInt("manual", 0));
            }
            if (shop != null) {
                if (sb.length() > 0) sb.append("\n");
                sb.append("已拥有 ").append(shop.optInt("owned", 0))
                        .append(" · 已放置 ").append(shop.optInt("placed", 0))
                        .append(" · 商品 ").append(shop.optInt("items", 0));
            }
            addHomeCard("收藏", sb.toString());
        }

        StringBuilder detail = new StringBuilder();
        if (state != null) {
            detail.append("成长度 ").append(state.optInt("growthProgress", 0));
            if (state.optInt("nextNeed", 0) > 0) {
                detail.append(" / ").append(state.optInt("nextNeed", 0));
            }
            detail.append(" · 羁绊 ").append(state.optInt("bond", 0));
            detail.append("\n她的情绪：").append(emotionLabel(state.optString("herEmotion", "calm")));
            detail.append(" · 它的情绪：").append(emotionLabel(state.optString("petEmotion", "calm")));
        }
        if (last != null) {
            detail.append("\n最近加分：").append(displayTime(last.optString("pointAt", "")));
            detail.append("\n最近喂食：").append(displayTime(last.optString("fedAt", "")));
            detail.append("\n最近互动：").append(displayTime(last.optString("playedAt", "")));
        }
        if (settings != null) {
            JSONObject reminders = settings.optJSONObject("reminders");
            JSONObject water = reminders == null ? null : reminders.optJSONObject("water");
            JSONObject stand = reminders == null ? null : reminders.optJSONObject("stand");
            detail.append("\n喝水提醒：").append(water != null && water.optBoolean("enabled") ? "开" : "关");
            detail.append(" · 久坐提醒：").append(stand != null && stand.optBoolean("enabled") ? "开" : "关");
            detail.append("\n提醒 AI：").append(settings.optBoolean("reminderAI") ? "开" : "关");
        }
        if (pet != null) {
            detail.append("\n宠物版本：").append(pet.optString("version", "未知"));
            detail.append(" · 最后在线：").append(displayTime(pet.optString("lastSeen", "")));
        }
        addHomeCard("更多详情", detail.toString());

        addHomeCard("操作", "加分、喂食、改资料在「我的」。\n活动在「活动」，聊天在「聊天」。");
    }

    private String emotionLabel(String emotion) {
        if ("happy".equals(emotion)) return "开心";
        if ("shy".equals(emotion)) return "害羞";
        if ("clingy".equals(emotion)) return "黏人";
        if ("sleepy".equals(emotion)) return "困";
        if ("sad".equals(emotion)) return "难过";
        if ("tired".equals(emotion)) return "累";
        if ("miss".equals(emotion)) return "想你";
        return "平静";
    }

    private LinearLayout buildTreeInfoCard(JSONObject data) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        bg.setColor(0xFFFFFDFB);
        bg.setStroke(dp(1), 0x22C9A45C);
        card.setBackground(bg);

        JSONObject weather = data.optJSONObject("weather");
        JSONObject pet = data.optJSONObject("pet");
        String weatherLine = "天气 · 暂无";
        if (weather != null) {
            weatherLine = "天气 · " + weather.optString("city", "这里")
                    + " " + weather.optString("condition", "")
                    + " " + weather.optInt("temperature", 0) + "°C";
        }
        String statusLine = "状态 · 未知";
        if (pet != null) {
            statusLine = "状态 · " + (pet.optBoolean("online") ? "在线" : "离线")
                    + (pet.optBoolean("visible") ? " · 桌面显示" : " · 已收起")
                    + " · 电量 " + pet.optInt("battery", 0) + "%";
        }
        TextView line1 = new TextView(this);
        line1.setText(weatherLine);
        line1.setTextSize(12);
        line1.setTextColor(0xFF6B4A4A);
        line1.setPadding(0, 0, 0, dp(4));
        card.addView(line1);
        TextView line2 = new TextView(this);
        line2.setText(statusLine);
        line2.setTextSize(12);
        line2.setTextColor(0xFF8A5A5A);
        card.addView(line2);

        JSONObject birthdayWishes = data.optJSONObject("birthdayWishes");
        if (birthdayWishes != null) {
            JSONObject current = birthdayWishes.optJSONObject(String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)));
            if (current != null) {
                JSONObject small = current.optJSONObject("small");
                JSONObject big = current.optJSONObject("big");
                if (small != null || big != null) {
                    TextView wishLine = new TextView(this);
                    String l = small == null ? "还没写" : small.optString("text", "还没写");
                    String so = big == null ? "还没写" : big.optString("text", "还没写");
                    wishLine.setText("她的生日愿望\n小生日：“" + l + "”\n大生日：“" + so + "”");
                    wishLine.setTextSize(12);
                    wishLine.setTextColor(0xFF8A5A5A);
                    wishLine.setPadding(0, dp(8), 0, 0);
                    card.addView(wishLine);
                }
            }
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(8));
        card.setLayoutParams(lp);
        return card;
    }

    private void addHomeCard(String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));

        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(14));
        background.setColor(0xFFFFFDFB);
        background.setStroke(dp(1), 0x1FA97C5B);
        card.setBackground(background);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(12);
        titleView.setTextColor(0xFFA07A7A);
        card.addView(titleView);

        TextView bodyView = new TextView(this);
        bodyView.setText(body);
        bodyView.setTextSize(13);
        bodyView.setTextColor(0xFF4A3A3A);
        bodyView.setLineSpacing(dp(2), 1f);
        bodyView.setPadding(0, dp(3), 0, 0);
        card.addView(bodyView);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(8);
        if (detailsBox != null) {
            detailsBox.addView(card, params);
            return;
        }
        homeList.addView(card, params);
    }

    private String displayTime(String iso) {
        String time = formatTime(iso);
        return time.isEmpty() ? "未知" : time;
    }

    private String duration(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0) return hours + "小时" + minutes + "分";
        return minutes + "分";
    }

    private void addRelayCard(LinearLayout root) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFFF0F4FB);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x337A93B8);
        card.setBackground(bg);
        card.setOnClickListener(v -> showRelay());

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView label = new TextView(this);
        label.setText("她的话");
        label.setTextSize(16);
        label.setTextColor(0xFF5A4650);
        head.addView(label);
        relayDot = new TextView(this);
        relayDot.setText(" ●");
        relayDot.setTextSize(13);
        relayDot.setTextColor(0xFFE0556A);
        relayDot.setVisibility(View.GONE);
        head.addView(relayDot);
        card.addView(head);

        relayPreview = new TextView(this);
        relayPreview.setText("点开看她留了什么");
        relayPreview.setTextSize(13);
        relayPreview.setTextColor(0xFF6B86A8);
        relayPreview.setPadding(0, dp(6), 0, 0);
        card.addView(relayPreview);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        root.addView(card, lp);
        loadRelayPreview();
    }

    private void loadRelayPreview() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/relay", null);
                JSONObject data = new JSONObject(afterNewline(raw));
                JSONObject relay = data.optJSONObject("relay");
                final String text = relay == null ? "" : relay.optString("ownerText", "");
                final boolean unread = relay != null && relay.optBoolean("keeperUnread", false);
                main.post(() -> {
                    if (relayPreview != null) {
                        relayPreview.setText(text == null || text.isEmpty() || "null".equals(text)
                                ? "点开看她留了什么" : "她说：“" + text + "”");
                    }
                    if (relayDot != null) relayDot.setVisibility(unread ? View.VISIBLE : View.GONE);
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private View buildMyView() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFFF8F3);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("我的");
        title.setTextSize(23);
        title.setTextColor(0xFF6B4A4A);
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("加分、发消息、记忆、收藏都在这里。\n服务器和 Token 收进了「高级设置」。");
        hint.setTextSize(12);
        hint.setTextColor(0x998A5A5A);
        hint.setPadding(0, dp(6), 0, dp(14));
        root.addView(hint);

        addRelayCard(root);

        addMyButton(root, "加分", this::showQuickPoints);
        addMyButton(root, "发消息", this::showQuickMessage);
        addMyButton(root, "记忆", this::showMemories);
        addMyButton(root, "收藏室", this::showCollection);
        addMyButton(root, "收藏管理", () ->
                startActivity(new Intent(this, CollectionActivity.class)));
        addMyButton(root, "日子", this::showDates);
        addMyButton(root, "活动", () -> showTab(2));
        addMyButton(root, "聊天", () -> showTab(1));
        addMyButton(root, "语音播报", this::toggleVoice);
        addMyButton(root, "云朵记忆树", () -> startActivity(new Intent(this, TreeActivity.class)));
        addMyButton(root, "提醒设置", this::showReminders);
        addMyButton(root, "立即提醒", this::showReminderActions);
        addMyButton(root, "她的话", this::showRelay);
        addMyButton(root, "灵魂档案", this::showSoulEditor);
        addMyButton(root, "宠物设定", this::showPetSettings);
        addMyButton(root, "重置宠物", this::confirmResetPet);
        addMyButton(root, "上传热更图", this::showCustomUpload);
        addMyButton(root, "备份数据", this::backupData);
        addMyButton(root, "上次崩溃", this::showLastCrash);
        addMyButton(root, "高级设置", this::showAdvanced);

        return scroll;
    }

    private void addMyButton(LinearLayout root, String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(15);
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        params.bottomMargin = dp(6);
        root.addView(button, params);
    }

    private void showQuickPoints() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(8));

        EditText amount = addFormField(form, "加分数量", "10", 1);
        amount.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText reason = addFormField(form, "原因（写进日记）", "今天早睡了", 1);
        EditText whisper = addFormField(form, "悄悄话（可选）", "", 2);

        new AlertDialog.Builder(this)
                .setTitle("加分")
                .setView(form)
                .setPositiveButton("发送", (dialog, which) -> {
                    int value;
                    try {
                        value = Integer.parseInt(amount.getText().toString().trim());
                    } catch (Exception e) {
                        status.setText("数量要填数字");
                        return;
                    }
                    String reasonText = reason.getText().toString().trim();
                    if (reasonText.isEmpty()) {
                        status.setText("原因不能空");
                        return;
                    }
                    String whisperText = whisper.getText().toString().trim();
                    new Thread(() -> {
                        try {
                            JSONObject body = new JSONObject();
                            body.put("amount", value);
                            body.put("reason", reasonText);
                            body.put("message", whisperText);
                            String result = request("POST", "/api/points", body);
                            main.post(() -> {
                                status.setText(result);
                                Toast.makeText(this, "加分已发送", Toast.LENGTH_SHORT).show();
                            });
                        } catch (Exception e) {
                            main.post(() -> status.setText("失败：" + e.getMessage()));
                        }
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showQuickMessage() {
        EditText input = new EditText(this);
        input.setHint("想对她说…");
        input.setSingleLine(false);
        input.setMaxLines(3);
        input.setPadding(dp(16), dp(12), dp(16), dp(12));

        new AlertDialog.Builder(this)
                .setTitle("发消息")
                .setView(input)
                .setPositiveButton("发送", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty()) return;
                    new Thread(() -> {
                        try {
                            JSONObject body = new JSONObject();
                            body.put("text", text);
                            String result = request("POST", "/api/messages", body);
                            main.post(() -> {
                                status.setText(result);
                                Toast.makeText(this, "消息已发送", Toast.LENGTH_SHORT).show();
                            });
                        } catch (Exception e) {
                            main.post(() -> status.setText("失败：" + e.getMessage()));
                        }
                    }).start();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void toggleVoice() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/settings", null);
                JSONObject settings = new JSONObject(afterNewline(raw));
                boolean next = !settings.optBoolean("voice", false);
                JSONObject body = new JSONObject();
                body.put("voice", next);
                request("POST", "/api/admin/voice", body);
                main.post(() -> Toast.makeText(this,
                        next ? "语音播报已开启" : "语音播报已关闭",
                        Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "语音设置失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showReminders() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/settings", null);
                JSONObject settings = new JSONObject(afterNewline(raw));
                JSONObject reminders = settings.optJSONObject("reminders");
                main.post(() -> buildReminderDialog(reminders));
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "提醒设置读取失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void buildReminderDialog(JSONObject reminders) {
        JSONObject water = reminders == null ? null : reminders.optJSONObject("water");
        JSONObject stand = reminders == null ? null : reminders.optJSONObject("stand");

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(8));

        CheckBox waterEnabled = new CheckBox(this);
        waterEnabled.setText("喝水提醒");
        waterEnabled.setChecked(water != null && water.optBoolean("enabled"));
        form.addView(waterEnabled);
        EditText waterInterval = addFormField(form, "喝水间隔（分钟）",
                String.valueOf(water == null ? 60 : water.optInt("interval", 60)), 1);
        EditText waterStart = addFormField(form, "喝水开始小时（0-23）",
                String.valueOf(water == null ? 9 : water.optInt("start", 9)), 1);
        EditText waterEnd = addFormField(form, "喝水结束小时（1-24）",
                String.valueOf(water == null ? 22 : water.optInt("end", 22)), 1);
        EditText waterMax = addFormField(form, "喝水每天最多次数",
                String.valueOf(water == null ? 8 : water.optInt("max", 8)), 1);

        CheckBox standEnabled = new CheckBox(this);
        standEnabled.setText("久坐提醒");
        standEnabled.setChecked(stand != null && stand.optBoolean("enabled"));
        form.addView(standEnabled);
        EditText standInterval = addFormField(form, "久坐间隔（分钟）",
                String.valueOf(stand == null ? 60 : stand.optInt("interval", 60)), 1);
        EditText standStart = addFormField(form, "久坐开始小时（0-23）",
                String.valueOf(stand == null ? 9 : stand.optInt("start", 9)), 1);
        EditText standEnd = addFormField(form, "久坐结束小时（1-24）",
                String.valueOf(stand == null ? 22 : stand.optInt("end", 22)), 1);
        EditText standMax = addFormField(form, "久坐每天最多次数",
                String.valueOf(stand == null ? 6 : stand.optInt("max", 6)), 1);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        new AlertDialog.Builder(this)
                .setTitle("提醒设置")
                .setView(scroll)
                .setPositiveButton("保存", (d, w) -> saveReminders(
                        waterEnabled.isChecked(), waterInterval, waterStart, waterEnd, waterMax,
                        standEnabled.isChecked(), standInterval, standStart, standEnd, standMax))
                .setNegativeButton("取消", null)
                .show();
    }

    private void saveReminders(boolean waterEnabled, EditText waterInterval,
                               EditText waterStart, EditText waterEnd, EditText waterMax,
                               boolean standEnabled, EditText standInterval,
                               EditText standStart, EditText standEnd, EditText standMax) {
        new Thread(() -> {
            try {
                JSONObject water = new JSONObject();
                water.put("enabled", waterEnabled);
                water.put("interval", intOf(waterInterval, 60));
                water.put("start", intOf(waterStart, 9));
                water.put("end", intOf(waterEnd, 22));
                water.put("max", intOf(waterMax, 8));

                JSONObject stand = new JSONObject();
                stand.put("enabled", standEnabled);
                stand.put("interval", intOf(standInterval, 60));
                stand.put("start", intOf(standStart, 9));
                stand.put("end", intOf(standEnd, 22));
                stand.put("max", intOf(standMax, 6));

                JSONObject body = new JSONObject();
                body.put("water", water);
                body.put("stand", stand);
                String raw = request("POST", "/api/admin/reminders", body);
                if (!raw.startsWith("HTTP 2")) {
                    throw new Exception(raw);
                }
                main.post(() -> Toast.makeText(this, "提醒设置已保存",
                        Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private int intOf(EditText field, int fallback) {
        try {
            return Integer.parseInt(field.getText().toString().trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private void showReminderActions() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/settings", null);
                JSONObject settings = new JSONObject(afterNewline(raw));
                main.post(() -> buildReminderActions(settings.optBoolean("reminderAI", false)));
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "提醒读取失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void buildReminderActions(boolean aiDefault) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(8));

        CheckBox ai = new CheckBox(this);
        ai.setText("启用 AI 随机");
        ai.setChecked(aiDefault);
        form.addView(ai);

        TextView hint = new TextView(this);
        hint.setText("关闭时从可爱台词里随机；开启时由 AI 生成。");
        hint.setTextSize(11);
        hint.setTextColor(0x998A5A5A);
        hint.setPadding(0, 0, 0, dp(8));
        form.addView(hint);

        Button water = new Button(this);
        water.setText("让团子提醒喝水");
        water.setOnClickListener(v -> sendReminder("water", ai.isChecked()));
        form.addView(water);

        Button stand = new Button(this);
        stand.setText("让团子提醒久坐");
        stand.setOnClickListener(v -> sendReminder("stand", ai.isChecked()));
        form.addView(stand);

        TextView customHint = new TextView(this);
        customHint.setText("自定义一句话（吃饭、睡觉、加衣、带伞…）");
        customHint.setTextSize(12);
        customHint.setTextColor(0xCC8A5A5A);
        customHint.setPadding(0, dp(12), 0, dp(2));
        form.addView(customHint);

        EditText customText = new EditText(this);
        customText.setHint("例如：今天降温，穿厚一点，带伞");
        customText.setSingleLine(false);
        customText.setMaxLines(3);
        form.addView(customText);

        Button custom = new Button(this);
        custom.setText("让团子这样说");
        custom.setOnClickListener(v -> {
            String text = customText.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "先写一句想让她听到的话", Toast.LENGTH_SHORT).show();
                return;
            }
            sendCustomReminder(text, ai.isChecked());
        });
        form.addView(custom);

        new AlertDialog.Builder(this)
                .setTitle("立即提醒")
                .setView(form)
                .setNegativeButton("关闭", null)
                .show();
    }

    private void sendCustomReminder(String text, boolean useAI) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("type", "custom");
                body.put("text", text);
                body.put("useAI", useAI);
                String raw = request("POST", "/api/reminders/send", body);
                if (!raw.startsWith("HTTP 2")) throw new Exception(raw);

                JSONObject aiBody = new JSONObject();
                aiBody.put("enabled", useAI);
                request("POST", "/api/admin/reminder-ai", aiBody);

                main.post(() -> Toast.makeText(this,
                        useAI ? "团子已经用它的方式说出口了" : "提醒已发送",
                        Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "提醒失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void sendReminder(String type, boolean useAI) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("type", type);
                body.put("useAI", useAI);
                String raw = request("POST", "/api/reminders/send", body);
                if (!raw.startsWith("HTTP 2")) throw new Exception(raw);

                JSONObject aiBody = new JSONObject();
                aiBody.put("enabled", useAI);
                request("POST", "/api/admin/reminder-ai", aiBody);

                main.post(() -> Toast.makeText(this,
                        useAI ? "AI 提醒已发送" : "可爱提醒已发送",
                        Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "提醒失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showRelay() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/relay", null);
                JSONObject data = new JSONObject(afterNewline(raw));
                JSONObject relay = data.optJSONObject("relay");
                final String ownerText = relay == null ? "" : relay.optString("ownerText", "");
                final String keeperText = relay == null ? "" : relay.optString("keeperText", "");
                final boolean unread = relay != null && relay.optBoolean("keeperUnread", false);
                main.post(() -> {
                    LinearLayout box = new LinearLayout(this);
                    box.setOrientation(LinearLayout.VERTICAL);
                    box.setPadding(dp(14), dp(8), dp(14), dp(8));
                    TextView hers = new TextView(this);
                    hers.setText(ownerText.isEmpty() ? "她还没留话。" : "她说：\"" + ownerText + "\"");
                    hers.setTextSize(15);
                    hers.setTextColor(0xFF6B4A4A);
                    box.addView(hers);
                    TextView mine = new TextView(this);
                    mine.setText(keeperText.isEmpty() ? "" : "你已回：\"" + keeperText + "\"");
                    mine.setTextSize(13);
                    mine.setTextColor(0xFF9E6B7D);
                    mine.setPadding(0, dp(8), 0, dp(8));
                    box.addView(mine);
                    EditText reply = new EditText(this);
                    reply.setHint("回她一句");
                    reply.setSingleLine(false);
                    reply.setMinLines(2);
                    box.addView(reply);
                    new AlertDialog.Builder(this)
                            .setTitle("她的话")
                            .setView(box)
                            .setPositiveButton("回复", (d, w) -> replyRelay(reply.getText().toString()))
                            .setNegativeButton("关闭", null)
                            .show();
                });
                if (unread) {
                    try {
                        JSONObject body = new JSONObject();
                        body.put("side", "keeper");
                        request("POST", "/api/relay/read", body);
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "读取她的话失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void replyRelay(String text) {
        if (text == null || text.trim().isEmpty()) return;
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("text", text.trim());
                request("POST", "/api/relay/keeper", body);
                main.post(() -> Toast.makeText(this, "已经回给她了", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "没发出去，再试一次", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showSoulEditor() {
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject(request("GET", "/api/soul", null));
                JSONArray facts = data.optJSONObject("soul") == null
                        ? new JSONArray() : data.optJSONObject("soul").optJSONArray("facts");
                StringBuilder text = new StringBuilder();
                if (facts != null) {
                    for (int i = 0; i < facts.length(); i++) {
                        JSONObject item = facts.optJSONObject(i);
                        if (item != null) text.append(item.optString("text", "")).append("\n");
                    }
                }
                main.post(() -> {
                    EditText editor = new EditText(this);
                    editor.setText(text.toString().trim());
                    editor.setHint("一行一条：生日、口味、爱好、重要的话、雷区");
                    editor.setMinLines(8);
                    editor.setGravity(Gravity.TOP | Gravity.START);
                    editor.setPadding(dp(12), dp(10), dp(12), dp(10));
                    new AlertDialog.Builder(this)
                            .setTitle("灵魂档案 · 永不清")
                            .setMessage("转世重修也保留。一行一条，删掉就是删除。")
                            .setView(editor)
                            .setPositiveButton("保存", (d, w) -> saveSoul(editor.getText().toString()))
                            .setNegativeButton("取消", null)
                            .show();
                });
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "读取灵魂档案失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void saveSoul(String text) {
        new Thread(() -> {
            try {
                JSONArray facts = new JSONArray();
                for (String line : text.split("\n")) {
                    String value = line.trim();
                    if (!value.isEmpty()) facts.put(value);
                }
                JSONObject body = new JSONObject();
                body.put("facts", facts);
                request("PUT", "/api/soul", body);
                main.post(() -> Toast.makeText(this, "灵魂档案已保存", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showPetSettings() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/profile", null);
                JSONObject data = new JSONObject(afterNewline(raw));
                JSONObject profile = data.optJSONObject("profile");
                main.post(() -> buildPetSettings(profile));
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "宠物设定读取失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void buildPetSettings(JSONObject profile) {
        if (profile == null) profile = new JSONObject();
        final String[] personality = {profile.optString("personality", "warm")};

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(8));

        EditText name = addFormField(form, "名字（1–8 字）",
                profile.optString("name", "团子"), 1);
        EditText bio = addFormField(form, "简介（最多 60 字）",
                profile.optString("bio", ""), 3);

        Button personalityButton = new Button(this);
        personalityButton.setText("性格：" + personalityLabel(personality[0]));
        personalityButton.setOnClickListener(v -> {
            if ("warm".equals(personality[0])) personality[0] = "calm";
            else if ("calm".equals(personality[0])) personality[0] = "chatty";
            else personality[0] = "warm";
            personalityButton.setText("性格：" + personalityLabel(personality[0]));
        });
        form.addView(personalityButton);

        EditText style = addFormField(form, "AI 说话风格（最多 300 字）",
                profile.optString("aiStyle", ""), 5);
        style.setHint("例如：短句、软、先接情绪，不急着讲道理");

        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        new AlertDialog.Builder(this)
                .setTitle("宠物设定")
                .setView(scroll)
                .setPositiveButton("保存", (d, w) -> {
                    String nameText = name.getText().toString().trim();
                    String bioText = bio.getText().toString().trim();
                    String styleText = style.getText().toString().trim();
                    if (nameText.isEmpty() || nameText.length() > 8) {
                        Toast.makeText(this, "名字要 1–8 个字", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (bioText.length() > 60 || styleText.length() > 300) {
                        Toast.makeText(this, "简介或风格太长", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    savePetSettings(nameText, bioText, personality[0], styleText);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private String personalityLabel(String value) {
        if ("calm".equals(value)) return "高冷";
        if ("chatty".equals(value)) return "话痨";
        return "温和";
    }

    private void savePetSettings(String name, String bio, String personality, String aiStyle) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("name", name);
                body.put("bio", bio);
                body.put("personality", personality);
                body.put("aiStyle", aiStyle);
                String raw = request("POST", "/api/admin/profile", body);
                if (!raw.startsWith("HTTP 2")) throw new Exception(raw);
                main.post(() -> Toast.makeText(this,
                        "宠物设定已保存，聊天风格立刻生效",
                        Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void confirmResetPet() {
        new AlertDialog.Builder(this)
                .setTitle("重置宠物")
                .setMessage("会把名字、简介、性格、AI 风格恢复默认。\n"
                        + "成长值、聊天、收藏不会删。确定吗？")
                .setPositiveButton("重置", (d, w) -> resetPetProfile())
                .setNegativeButton("取消", null)
                .show();
    }

    private void resetPetProfile() {
        new Thread(() -> {
            try {
                String raw = request("POST", "/api/admin/reset-profile",
                        new JSONObject());
                if (!raw.startsWith("HTTP 2")) throw new Exception(raw);
                main.post(() -> Toast.makeText(this,
                        "宠物名字/性格/风格已恢复默认",
                        Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "重置失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void checkKeeperUpdate() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/app/version?app=keeper", null);
                JSONObject data = new JSONObject(afterNewline(raw));
                int latest = data.optInt("versionCode", 0);
                if (latest <= currentVersionCode()) return;
                if (updateDialogShowing) return;
                String url = data.optString("url", "");
                if (url.isEmpty()) return;
                String full = url.startsWith("http") ? url : BuildConfig.BASE + url;
                String notes = data.optString("notes", "有新版本可以更新");
                main.post(() -> {
                    if (updateDialogShowing) return;
                    updateDialogShowing = true;
                    new AlertDialog.Builder(this)
                            .setTitle("饲养员有新版本")
                            .setMessage(notes + "\n\n下载后点安装即可，数据不会丢。")
                            .setPositiveButton("去下载", (d, w) -> {
                                updateDialogShowing = false;
                                startDownload(full);
                            })
                            .setNegativeButton("稍后", (d, w) -> updateDialogShowing = false)
                            .setOnCancelListener(d -> updateDialogShowing = false)
                            .show();
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private int currentVersionCode() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    private void startDownload(String url) {
        try {
            File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir == null) {
                Toast.makeText(this, "没有下载目录", Toast.LENGTH_SHORT).show();
                return;
            }
            File target = new File(dir, "keeper-update.apk");
            if (target.exists()) target.delete();
            DownloadManager manager = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
            if (manager == null) {
                Toast.makeText(this, "系统下载器不可用", Toast.LENGTH_SHORT).show();
                return;
            }
            long previousId = prefs.getLong("updateDownloadId", -1L);
            if (previousId > 0) {
                try { manager.remove(previousId); } catch (Exception ignored) { }
                prefs.edit().remove("updateDownloadId").apply();
            }
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setTitle("云宠物饲养员更新");
            request.setDescription("正在下载新版本");
            request.setMimeType("application/vnd.android.package-archive");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, "keeper-update.apk");
            updateDownloadId = manager.enqueue(request);
            prefs.edit().putLong("updateDownloadId", updateDownloadId).apply();
            lastDownloadBytes = -1L;
            downloadStallTicks = 0;
            showDownloadProgress();
            main.post(this::pollUpdateDownload);
        } catch (Exception e) {
            Toast.makeText(this, "系统下载失败，改用浏览器", Toast.LENGTH_LONG).show();
            openBrowserDownload(url);
        }
    }

    private void openBrowserDownload(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            Toast.makeText(this, "浏览器也打不开，请手动打开更新地址", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRelayPreview();
        if (pendingInstallApk && android.os.Build.VERSION.SDK_INT >= 26
                && getPackageManager().canRequestPackageInstalls()) {
            pendingInstallApk = false;
            installDownloadedApk();
        }
        resumeUpdateDownload();
        checkKeeperUpdate();
    }

    @Override
    protected void onDestroy() {
        try {
            unregisterReceiver(updateDownloadReceiver);
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }

    private void showDownloadProgress() {
        if (isFinishing()) return;
        if (downloadProgress == null) {
            downloadProgress = new ProgressDialog(this);
            downloadProgress.setTitle("正在下载更新");
            downloadProgress.setMessage("下载完成后会自动弹出安装");
            downloadProgress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
            downloadProgress.setMax(100);
            downloadProgress.setCancelable(true);
            downloadProgress.setButton(ProgressDialog.BUTTON_NEGATIVE, "取消", (d, w) -> cancelUpdateDownload());
            downloadProgress.setOnCancelListener(d -> cancelUpdateDownload());
        }
        downloadProgress.setProgress(0);
        downloadProgress.show();
    }

    private void resumeUpdateDownload() {
        long id = prefs.getLong("updateDownloadId", -1L);
        if (id <= 0) return;
        updateDownloadId = id;
        DownloadManager manager = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
        if (manager == null) return;
        Cursor cursor = manager.query(new DownloadManager.Query().setFilterById(id));
        if (cursor == null) return;
        try {
            if (!cursor.moveToFirst()) {
                prefs.edit().remove("updateDownloadId").apply();
                return;
            }
            int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                installDownloadedApk();
            } else if (status == DownloadManager.STATUS_FAILED) {
                prefs.edit().remove("updateDownloadId").apply();
            } else {
                showDownloadProgress();
                pollUpdateDownload();
            }
        } finally {
            cursor.close();
        }
    }

    private void pollUpdateDownload() {
        long id = prefs.getLong("updateDownloadId", -1L);
        if (id <= 0) return;
        DownloadManager manager = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
        if (manager == null) return;
        Cursor cursor = manager.query(new DownloadManager.Query().setFilterById(id));
        if (cursor == null) return;
        try {
            if (!cursor.moveToFirst()) {
                prefs.edit().remove("updateDownloadId").apply();
                dismissDownloadProgress();
                return;
            }
            int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            long done = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
            long total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
            if (done == lastDownloadBytes) {
                downloadStallTicks++;
            } else {
                lastDownloadBytes = done;
                downloadStallTicks = 0;
            }
            if (downloadStallTicks >= 10) {
                cancelUpdateDownload();
                Toast.makeText(this, "下载 10 秒没有进度，已取消，请重试", Toast.LENGTH_LONG).show();
                return;
            }
            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                dismissDownloadProgress();
                installDownloadedApk();
                return;
            }
            if (status == DownloadManager.STATUS_FAILED) {
                int reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
                dismissDownloadProgress();
                prefs.edit().remove("updateDownloadId").apply();
                Toast.makeText(this, "下载失败（" + reason + "），请检查网络后重试", Toast.LENGTH_LONG).show();
                return;
            }
            if (downloadProgress != null && downloadProgress.isShowing() && total > 0) {
                downloadProgress.setProgress((int)Math.min(100, done * 100 / total));
            }
            main.postDelayed(this::pollUpdateDownload, 1000L);
        } finally {
            cursor.close();
        }
    }

    private void cancelUpdateDownload() {
        long id = prefs.getLong("updateDownloadId", -1L);
        if (id > 0) {
            try {
                DownloadManager manager = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
                if (manager != null) manager.remove(id);
            } catch (Exception ignored) {
            }
        }
        prefs.edit().remove("updateDownloadId").apply();
        lastDownloadBytes = -1L;
        downloadStallTicks = 0;
        dismissDownloadProgress();
    }

    private void dismissDownloadProgress() {
        if (downloadProgress != null && downloadProgress.isShowing()) downloadProgress.dismiss();
    }

    private void installDownloadedApk() {
        if (installingUpdate) return;
        if (android.os.Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            pendingInstallApk = true;
            try {
                startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        android.net.Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "请允许安装未知应用，然后回来点更新", Toast.LENGTH_LONG).show();
            } catch (Exception ex) {
                Toast.makeText(this, "请在系统设置里允许“安装未知应用”", Toast.LENGTH_LONG).show();
            }
            return;
        }
        installingUpdate = true;
        try {
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "keeper-update.apk");
            if (!file.exists() || file.length() < 100000) {
                prefs.edit().remove("updateDownloadId").apply();
                Toast.makeText(this, "安装包还没下载好，再试一次", Toast.LENGTH_LONG).show();
                return;
            }
            Uri apk = ApkFileProvider.uriFor(getPackageName(), file.getName());
            Intent install = new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(apk, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(install);
            prefs.edit().remove("updateDownloadId").apply();
        } catch (Exception e) {
            Toast.makeText(this, "安装器打不开：" + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            main.postDelayed(() -> installingUpdate = false, 3000L);
        }
    }

    private void showLastCrash() {
        String trace = prefs.getString("lastCrash", "");
        if (trace.isEmpty()) {
            Toast.makeText(this, "还没有崩溃记录", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("上次崩溃")
                .setMessage(trace)
                .setPositiveButton("清除", (d, w) ->
                        prefs.edit().remove("lastCrash").apply())
                .setNegativeButton("关闭", null)
                .show();
    }

    private void backupData() {        new Thread(() -> {
            try {
                String result = request("POST", "/api/admin/backup", new JSONObject());
                main.post(() -> {
                    Toast.makeText(this, "备份已生成", Toast.LENGTH_SHORT).show();
                    status.setText(result);
                });
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this,
                        "备份失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showCollection() {        new Thread(() -> {
            try {
                String raw = request("GET", "/api/shop", null);
                JSONObject shop = new JSONObject(afterNewline(raw));
                JSONObject owned = shop.optJSONObject("owned");
                JSONArray items = shop.optJSONArray("items");

                StringBuilder text = new StringBuilder();
                int total = 0;
                if (owned != null && items != null) {
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.optJSONObject(i);
                        if (item == null) continue;
                        int count = owned.optInt(item.optString("id"), 0);
                        if (count <= 0) continue;
                        if (total > 0) text.append("\n");
                        text.append(item.optString("name", "?"))
                                .append(" ×").append(count);
                        total++;
                    }
                }

                String result = total == 0 ? "还没有收藏。先去商城买点东西吧。" : text.toString();
                final int totalCount = total;
                main.post(() -> new AlertDialog.Builder(this)
                        .setTitle("收藏室 · " + totalCount + " 件")
                        .setMessage(result)
                        .setPositiveButton("关闭", null)
                        .show());
            } catch (Exception e) {
                main.post(() -> status.setText("收藏室读取失败：" + e.getMessage()));
            }
        }).start();
    }

    private void showAdvanced() {
        if (meView == null) return;
        if (meView.getParent() != null) {
            ((ViewGroup) meView.getParent()).removeView(meView);
        }

        Dialog dialog = new Dialog(this);
        dialog.setContentView(meView);
        dialog.setOnDismissListener(d -> {
            if (meView.getParent() != null) {
                ((ViewGroup) meView.getParent()).removeView(meView);
            }
        });
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(620));
        }
    }

    private void showDates() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/dates", null);
                JSONArray items = new JSONObject(afterNewline(raw))
                        .optJSONArray("items");
                main.post(() -> showDateList(items));
            } catch (Exception e) {
                main.post(() -> status.setText("日子读取失败：" + e.getMessage()));
            }
        }).start();
    }

    private void showDateList(JSONArray items) {
        if (items == null || items.length() == 0) {
            new AlertDialog.Builder(this)
                    .setTitle("日子")
                    .setMessage("还没有日子。加一个生日或纪念日吧。")
                    .setPositiveButton("添加", (d, w) -> showDateEditor(null))
                    .setNegativeButton("关闭", null)
                    .show();
            return;
        }

        String[] labels = new String[items.length()];
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            labels[i] = item == null ? "?" : item.optString("title", "日子")
                    + "  " + item.optString("date", "")
                    + "  ·  " + dateDays(item.optString("date", ""));
        }

        new AlertDialog.Builder(this)
                .setTitle("日子 · 点一条编辑")
                .setItems(labels, (d, w) -> showDateEditor(items.optJSONObject(w)))
                .setPositiveButton("添加", (d, w) -> showDateEditor(null))
                .setNegativeButton("关闭", null)
                .show();
    }

    private void showDateEditor(JSONObject item) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(8));

        EditText title = addFormField(form, "名字，比如：她的生日",
                item == null ? "她的生日" : item.optString("title", ""), 1);
        EditText date = addFormField(form, "日期：yyyy-MM-dd",
                item == null ? "2026-11-26" : item.optString("date", ""), 1);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(item == null ? "添加日子" : "编辑日子")
                .setView(form)
                .setPositiveButton("保存", (d, w) -> {
                    String titleText = title.getText().toString().trim();
                    String dateText = date.getText().toString().trim();
                    if (titleText.isEmpty() || titleText.length() > 20) {
                        status.setText("名字要 1–20 个字");
                        return;
                    }
                    if (!dateText.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        status.setText("日期格式：2026-11-26");
                        return;
                    }
                    saveDate(item == null ? 0 : item.optInt("id", 0),
                            titleText, dateText,
                            item == null ? "custom" : item.optString("type", "custom"));
                })
                .setNegativeButton("取消", null);

        if (item != null) {
            builder.setNeutralButton("删除", (d, w) -> {
                JSONObject body = new JSONObject();
                try {
                    body.put("id", item.optInt("id", 0));
                } catch (Exception ignored) {
                }
                new Thread(() -> {
                    try {
                        String result = request("POST", "/api/dates/delete", body);
                        main.post(() -> {
                            status.setText(result);
                            showDates();
                        });
                    } catch (Exception e) {
                        main.post(() -> status.setText("删除失败：" + e.getMessage()));
                    }
                }).start();
            });
        }

        builder.show();
    }

    private void saveDate(int id, String title, String date, String type) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                if (id > 0) body.put("id", id);
                body.put("title", title);
                body.put("date", date);
                body.put("type", type);
                String result = request("POST", "/api/dates", body);
                main.post(() -> {
                    status.setText(result);
                    showDates();
                });
            } catch (Exception e) {
                main.post(() -> status.setText("保存失败：" + e.getMessage()));
            }
        }).start();
    }

    private String dateDays(String date) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
            Date target = format.parse(date);
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);
            if (target == null) return "";
            long days = (target.getTime() - today.getTimeInMillis()) / 86400000L;
            if (days == 0) return "今天";
            if (days > 0) return "还有 " + days + " 天";
            return "已过 " + (-days) + " 天";
        } catch (Exception e) {
            return "";
        }
    }

    private View buildEventsView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setBackgroundColor(0xFFFFF8F3);

        TextView title = new TextView(this);
        title.setText("活动");
        title.setTextSize(23);
        title.setTextColor(0xFF6B4A4A);
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("节日主题：生日、春节、万圣、圣诞。\n活动开始自动换形象，结束自动恢复。");
        hint.setTextSize(12);
        hint.setTextColor(0x998A5A5A);
        hint.setPadding(0, dp(6), 0, dp(10));
        root.addView(hint);

        Button birthdayBox = new Button(this);
        birthdayBox.setText("生日愿望 · 农历/阳历");
        birthdayBox.setTextSize(13);
        birthdayBox.setOnClickListener(v -> showBirthdayWishes());
        root.addView(birthdayBox, new LinearLayout.LayoutParams(-1, dp(46)));

        Button birthdayDates = new Button(this);
        birthdayDates.setText("生日日期设置");
        birthdayDates.setTextSize(13);
        birthdayDates.setOnClickListener(v -> showBirthdayDateEditor());
        root.addView(birthdayDates, new LinearLayout.LayoutParams(-1, dp(46)));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button refresh = new Button(this);
        refresh.setText("刷新");
        refresh.setTextSize(12);
        refresh.setOnClickListener(v -> loadEventsInline());
        actions.addView(refresh, new LinearLayout.LayoutParams(0, dp(44), 1f));
        Button create = new Button(this);
        create.setText("新建活动");
        create.setTextSize(12);
        create.setOnClickListener(v -> showEventEditor(null));
        actions.addView(create, new LinearLayout.LayoutParams(0, dp(44), 1f));
        root.addView(actions);

        Button uploadCake = new Button(this);
        uploadCake.setText("上传生日蛋糕图");
        uploadCake.setTextSize(12);
        uploadCake.setOnClickListener(v -> pickCakeImage());
        root.addView(uploadCake, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        Button uploadShop = new Button(this);
        uploadShop.setText("上传商城头图");
        uploadShop.setTextSize(12);
        uploadShop.setOnClickListener(v -> pickShopHeader());
        root.addView(uploadShop, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        ScrollView scroll = new ScrollView(this);
        eventsList = new LinearLayout(this);
        eventsList.setOrientation(LinearLayout.VERTICAL);
        eventsList.setPadding(0, dp(6), 0, dp(6));
        scroll.addView(eventsList, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        return root;
    }

    private void loadEventsInline() {
        if (eventsList == null) return;
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            eventsList.removeAllViews();
            addEventHint("先填 KEEPER_TOKEN。");
            return;
        }

        new Thread(() -> {
            try {
                String raw = request("GET", "/api/admin/events", null);
                JSONArray items = new JSONObject(afterNewline(raw))
                        .optJSONArray("items");
                main.post(() -> renderEventsInline(items));
            } catch (Exception e) {
                main.post(() -> {
                    if (eventsList != null) {
                        eventsList.removeAllViews();
                        addEventHint("读取失败：" + e.getMessage());
                    }
                });
            }
        }).start();
    }

    private void renderEventsInline(JSONArray items) {
        try {
            renderEventsInlineSafe(items);
        } catch (Throwable t) {
            Log.e("Keeper", "renderEventsInline failed", t);
            Toast.makeText(this, "活动列表渲染出错，已记录", Toast.LENGTH_SHORT).show();
            if (eventsList != null) {
                eventsList.removeAllViews();
                String where = "";
                StackTraceElement[] trace = t.getStackTrace();
                if (trace.length > 0) where = "\n" + trace[0];
                addEventHint("活动列表渲染失败：" + t.getClass().getSimpleName()
                        + " " + t.getMessage() + where);
            }
        }
    }

    private void renderEventsInlineSafe(JSONArray items) {
        if (eventsList == null) return;
        eventsList.removeAllViews();
        if (items == null || items.length() == 0) {
            addEventHint("还没有活动。点「新建活动」，选一个节日模板。");
            return;
        }

        for (int i = 0; i < items.length(); i++) {
            JSONObject event = items.optJSONObject(i);
            if (event == null) continue;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(14));
            bg.setColor(0xFFFFFDFB);
            bg.setStroke(dp(1), 0x1FA97C5B);
            card.setBackground(bg);
            card.setOnClickListener(v -> showEventEditor(event));

            TextView name = new TextView(this);
            name.setText(event.optString("title", "活动"));
            name.setTextSize(16);
            name.setTextColor(0xFF6B4A4A);
            card.addView(name);

            TextView range = new TextView(this);
            range.setText(shortDate(event.optString("start", ""))
                    + " ~ " + shortDate(event.optString("end", ""))
                    + "  ·  " + eventStatus(event));
            range.setTextSize(11);
            range.setTextColor(0xFF8A5A5A);
            range.setPadding(0, dp(4), 0, 0);
            card.addView(range);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(8);
            eventsList.addView(card, params);
        }
    }

    private void addEventHint(String text) {
        TextView hint = new TextView(this);
        hint.setText(text);
        hint.setTextSize(12);
        hint.setTextColor(0x998A5A5A);
        hint.setPadding(0, dp(12), 0, dp(12));
        eventsList.addView(hint);
    }

    private String eventStatus(JSONObject event) {
        JSONObject delivery = event.optJSONObject("delivery");
        String status = "待送达";
        if (delivery != null && !delivery.optString("shownAt", "").isEmpty()) {
            status = "已展示";
        } else if (delivery != null && !delivery.optString("receivedAt", "").isEmpty()) {
            status = "已发送";
        }
        long endTime = isoMillis(event.optString("end", ""));
        if (endTime > 0 && endTime < System.currentTimeMillis()) {
            status = "已结束";
        }
        return status;
    }

    private void showChat() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }
        save();
        showTab(1);
    }

    private void showCustomUpload() {
        EditText name = new EditText(this);
        name.setHint("例如 action_read_baby.png");
        name.setTextSize(14);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), dp(8));
        form.addView(name);

        TextView hint = new TextView(this);
        hint.setText("文件名要和 App 里的资源名一致；上传后会自动进热更 manifest。");
        hint.setTextSize(11);
        hint.setTextColor(0x998A5A5A);
        hint.setPadding(0, dp(6), 0, 0);
        form.addView(hint);

        new AlertDialog.Builder(this)
                .setTitle("上传热更图")
                .setView(form)
                .setPositiveButton("选图", (d, w) -> {
                    String value = name.getText().toString().trim();
                    if (!value.matches("^[A-Za-z0-9._-]+\\.png$")) {
                        Toast.makeText(this, "文件名只能是英文/数字/._-，并以 .png 结尾",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    pickImage(value);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void pickCakeImage() {
        pickImage("event_birthday_cake.png");
    }

    private void pickShopHeader() {
        pickImage("shop_header.png");
    }

    private void pickImage(String name) {
        uploadName = name;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(intent, REQ_CAKE_IMAGE);
        } catch (Exception e) {
            status.setText("打不开图片选择器：" + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CAKE_IMAGE
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {
            uploadCake(data.getData());
        }
    }

    private void uploadCake(Uri uri) {
        status.setText("处理图片…");
        new Thread(() -> {
            try {
                Bitmap bitmap;
                try (InputStream input = getContentResolver().openInputStream(uri)) {
                    bitmap = BitmapFactory.decodeStream(input);
                }
                if (bitmap == null) throw new Exception("图片读不出来");

                int max = 1024;
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                float scale = Math.min(1f, max / (float) Math.max(width, height));
                if (scale < 1f) {
                    bitmap = Bitmap.createScaledBitmap(bitmap,
                            Math.round(width * scale), Math.round(height * scale), true);
                }

                ByteArrayOutputStream output = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output);
                byte[] bytes = output.toByteArray();

                JSONObject body = new JSONObject();
                body.put("name", uploadName);
                body.put("data", Base64.encodeToString(bytes, Base64.NO_WRAP));

                main.post(() -> status.setText("上传中… " + (bytes.length / 1024) + "KB"));
                String result = request("POST", "/api/admin/content/upload", body);
                main.post(() -> {
                    status.setText(result + "\n宠物端 30 分钟内会同步新图。");
                    Toast.makeText(this, "图片已上传", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                main.post(() -> {
                    status.setText("上传失败：" + e.getMessage());
                    Toast.makeText(this, "上传失败", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private View buildChatView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(12));
        root.setBackgroundColor(0xFFFFF8F3);

        TextView title = new TextView(this);
        title.setText("和她聊天");
        title.setTextSize(19);
        title.setTextColor(0xFF6B4A4A);
        root.addView(title);

        chatScroll = new ScrollView(this);
        chatList = new LinearLayout(this);
        chatList.setOrientation(LinearLayout.VERTICAL);
        chatList.setPadding(0, dp(8), 0, dp(8));
        chatScroll.addView(chatList, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(chatScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        chatInput = new EditText(this);
        chatInput.setHint("想对她说…");
        chatInput.setSingleLine(true);
        inputRow.addView(chatInput, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button send = new Button(this);
        send.setText("发送");
        send.setOnClickListener(v -> sendChat());
        inputRow.addView(send);
        root.addView(inputRow);
        return root;
    }

    private void loadChat() {
        if (chatList == null || !chatActive) return;
        final int seq = ++chatLoadSeq;

        new Thread(() -> {
            try {
                String raw = request("GET", "/api/admin/messages", null);
                JSONArray items = new JSONObject(afterNewline(raw))
                        .optJSONArray("items");
                main.post(() -> {
                    if (seq == chatLoadSeq) {
                        renderChat(items);
                    }
                });
            } catch (Exception e) {
                main.post(() -> {
                    if (seq != chatLoadSeq) return;
                    if (chatList != null) {
                        chatList.removeAllViews();
                        addChatBubble("读取失败：" + e.getMessage(), false);
                    }
                });
            }
        }).start();
    }

    private void renderChat(JSONArray items) {
        if (chatList == null) return;

        chatList.removeAllViews();
        if (items == null || items.length() == 0) {
            addChatBubble("还没有消息。说一句吧。", false);
            return;
        }

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;

            String text = item.optString("text", "");
            String seenValue = item.optString("seenAt", "");
            String deliveredValue = item.optString("deliveredAt", "");
            boolean seenOk = seenValue != null && !seenValue.isEmpty() && !"null".equals(seenValue);
            boolean deliveredOk = deliveredValue != null && !deliveredValue.isEmpty() && !"null".equals(deliveredValue);
            String state = seenOk ? "已读" : deliveredOk ? "已送达" : "已发送";
            addChatBubble(text + "\n" + state, true,
                    formatTime(item.optString("createdAt", "")));

            String reply = item.optString("reply", "");
            if (!item.isNull("reply") && !reply.isEmpty()) {
                addChatBubble("她：" + reply, false,
                        formatTime(item.optString("repliedAt", "")));
            }
        }

        chatScroll.post(() -> {
            if (chatScroll != null) {
                chatScroll.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private void addChatBubble(String text, boolean mine) {
        addChatBubble(text, mine, "");
    }

    private void addChatBubble(String text, boolean mine, String time) {
        if (chatList == null) return;

        LinearLayout row = new LinearLayout(this);
        row.setGravity(mine ? Gravity.END : Gravity.START);
        row.setPadding(0, dp(3), 0, dp(3));

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(mine ? Gravity.END : Gravity.START);

        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(14);
        bubble.setTextColor(mine ? Color.WHITE : 0xFF6B4A4A);
        bubble.setPadding(dp(10), dp(8), dp(10), dp(8));
        bubble.setMaxWidth(dp(260));

        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(14));
        background.setColor(mine ? 0xFFE85D75 : 0xFFFFF1F5);
        bubble.setBackground(background);
        column.addView(bubble, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        if (time != null && !time.isEmpty()) {
            TextView timeView = new TextView(this);
            timeView.setText(time);
            timeView.setTextSize(9);
            timeView.setTextColor(0x998A5A5A);
            timeView.setPadding(dp(4), dp(2), dp(4), 0);
            column.addView(timeView);
        }

        row.addView(column, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        chatList.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void sendChat() {
        if (chatInput == null) return;

        String text = chatInput.getText().toString().trim();
        if (text.isEmpty()) return;

        save();
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("text", text);
                String result = request("POST", "/api/admin/message", body);
                if (!result.startsWith("HTTP 2")) {
                    main.post(() -> addChatBubble("发送失败：" + result, false));
                    return;
                }
                main.post(() -> {
                    if (chatInput != null) chatInput.setText("");
                    loadChat();
                });
            } catch (Exception e) {
                main.post(() -> addChatBubble("发送失败：" + e.getMessage(), false));
            }
        }).start();
    }

    private void sendMessage() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }

        String text = messageField.getText().toString().trim();
        if (text.isEmpty()) {
            status.setText("先写一句想说的话");
            return;
        }

        save();
        status.setText("发送中…");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("text", text);
                String result = request("POST", "/api/admin/message", body);
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("发送失败：" + e.getMessage()));
            }
        }).start();
    }

    private void saveCity() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }

        String city = cityField.getText().toString().trim();
        if (city.length() > 20) {
            status.setText("城市名太长了");
            return;
        }

        save();
        status.setText("保存城市…");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("city", city);
                String result = request("POST", "/api/admin/city", body);
                prefs.edit().putString("city", city).apply();
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("保存失败：" + e.getMessage()));
            }
        }).start();
    }

    private void saveLabel() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }

        String label = labelField.getText().toString().trim();
        if (label.isEmpty() || label.length() > 8) {
            status.setText("称呼要 1–8 个字");
            return;
        }

        save();
        status.setText("保存称呼…");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("label", label);
                String result = request("POST", "/api/admin/label", body);
                prefs.edit().putString("label", label).apply();
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("保存失败：" + e.getMessage()));
            }
        }).start();
    }

    private void addMemory() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }

        String text = memoryField.getText().toString().trim();
        if (text.isEmpty() || text.length() > 100) {
            status.setText("记忆要 1–100 个字");
            return;
        }

        save();
        status.setText("保存记忆…");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("text", text);
                String result = request("POST", "/api/admin/memory", body);
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("保存失败：" + e.getMessage()));
            }
        }).start();
    }

    private void showMemories() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }

        save();
        status.setText("读取记忆…");
        new Thread(() -> {
            try {
                String response = request("GET", "/api/admin/memories", null);
                JSONArray items = new JSONObject(afterNewline(response))
                        .optJSONArray("items");
                main.post(() -> showMemoryList(items));
            } catch (Exception e) {
                main.post(() -> status.setText("读取失败：" + e.getMessage()));
            }
        }).start();
    }

    private void showMemoryList(JSONArray items) {
        if (items == null || items.length() == 0) {
            status.setText("还没有记忆");
            return;
        }

        String[] labels = new String[items.length()];
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            labels[i] = item == null ? "?" : item.optString("text", "");
        }

        new AlertDialog.Builder(this)
                .setTitle("点一条编辑 / 删除")
                .setItems(labels, (dialog, which) -> {
                    JSONObject item = items.optJSONObject(which);
                    if (item != null) {
                        showMemoryActions(item);
                    }
                })
                .setNegativeButton("关闭", null)
                .show();
    }

    private void showMemoryActions(JSONObject item) {
        new AlertDialog.Builder(this)
                .setTitle(item.optString("text", ""))
                .setItems(new String[]{"编辑", "删除"}, (dialog, which) -> {
                    if (which == 0) {
                        showMemoryEditor(item);
                    } else {
                        confirmDeleteMemory(item.optInt("id", 0),
                                item.optString("text", ""));
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showMemoryEditor(JSONObject item) {
        EditText input = new EditText(this);
        input.setText(item.optString("text", ""));
        input.setSingleLine(false);
        input.setMaxLines(3);
        input.setPadding(dp(16), dp(12), dp(16), dp(12));

        new AlertDialog.Builder(this)
                .setTitle("编辑记忆")
                .setView(input)
                .setPositiveButton("保存", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty() || text.length() > 100) {
                        status.setText("记忆要 1–100 个字");
                        return;
                    }
                    updateMemory(item.optInt("id", 0), text,
                            item.optString("type", "manual"));
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void updateMemory(int id, String text, String type) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("id", id);
                body.put("text", text);
                body.put("type", type);
                String result = request("POST", "/api/admin/memory", body);
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("保存失败：" + e.getMessage()));
            }
        }).start();
    }

    private void confirmDeleteMemory(int id, String text) {
        new AlertDialog.Builder(this)
                .setTitle("删除这条记忆？")
                .setMessage(text)
                .setPositiveButton("删除", (dialog, which) -> deleteMemory(id))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteMemory(int id) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("id", id);
                String result = request("POST", "/api/admin/memory/delete", body);
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("删除失败：" + e.getMessage()));
            }
        }).start();
    }

    private void showBirthdayDateEditor() {
        int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        new Thread(() -> {
            String small = year + "-11-25";
            String big = year + "-11-26";
            try {
                String raw = request("GET", "/api/birthday/dates", null);
                JSONObject dates = new JSONObject(afterNewline(raw)).optJSONObject("dates");
                JSONObject current = dates == null ? null : dates.optJSONObject(String.valueOf(year));
                if (current != null) {
                    small = current.optString("small", small);
                    big = current.optString("big", big);
                }
            } catch (Exception ignored) {
            }
            final String fs = small;
            final String fb = big;
            main.post(() -> showBirthdayDatePanel(year, fs, fb));
        }).start();
    }

    private void showBirthdayDatePanel(int year, String small, String big) {
        final String[] values = { small, big };
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(12), dp(20), dp(4));

        TextView smallLabel = new TextView(this);
        smallLabel.setText("小生日 · 单层蛋糕\n" + values[0]);
        smallLabel.setTextSize(14);
        smallLabel.setTextColor(0xFF6B4A4A);
        smallLabel.setPadding(0, dp(6), 0, dp(8));
        smallLabel.setOnClickListener(v -> pickBirthdayDate(year, values[0], true, values[1], smallLabel, null, values));
        panel.addView(smallLabel);

        TextView bigLabel = new TextView(this);
        bigLabel.setText("大生日 · 双层蛋糕\n" + values[1]);
        bigLabel.setTextSize(14);
        bigLabel.setTextColor(0xFF6B4A4A);
        bigLabel.setPadding(0, dp(6), 0, dp(8));
        bigLabel.setOnClickListener(v -> pickBirthdayDate(year, values[1], false, values[0], null, bigLabel, values));
        panel.addView(bigLabel);

        TextView tip = new TextView(this);
        tip.setText("点上面任意一行改日期。小生日烟花少、无爱心；大生日烟花多、有爱心。");
        tip.setTextSize(11);
        tip.setTextColor(0xFF8A5A5A);
        tip.setPadding(0, dp(4), 0, dp(8));
        panel.addView(tip);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("生日日期设置 · " + year)
                .setView(panel)
                .setPositiveButton("保存", null)
                .setNegativeButton("取消", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            saveBirthdayDates(year, values[1], values[0]);
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void pickBirthdayDate(int year, String current, boolean small, String other,
                                  TextView smallLabel, TextView bigLabel, String[] values) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        try {
            String[] p = current.split("-");
            c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
        } catch (Exception ignored) {
        }
        DatePickerDialog picker = new DatePickerDialog(this, (view, y, m, d) -> {
            String value = String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            if (small) {
                values[0] = value;
                smallLabel.setText("小生日 · 单层蛋糕\n" + value);
            } else {
                values[1] = value;
                bigLabel.setText("大生日 · 双层蛋糕\n" + value);
            }
        }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH));
        picker.setTitle(small ? "选择小生日（单层蛋糕）" : "选择大生日（双层蛋糕）");
        picker.show();
    }

    private void saveBirthdayDates(int year, String big, String small) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("year", year);
                body.put("big", big);
                body.put("small", small);
                request("POST", "/api/birthday/dates", body);
                main.post(() -> Toast.makeText(this, "生日日期已保存", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showBirthdayWishes() {
        new Thread(() -> {
            try {
                String raw = request("GET", "/api/birthday/wishes", null);
                JSONObject data = new JSONObject(afterNewline(raw));
                JSONObject wishes = data.optJSONObject("wishes");
                JSONObject dates = data.optJSONObject("dates");
                StringBuilder text = new StringBuilder();
                java.util.Iterator<String> keys = wishes == null ? java.util.Collections.emptyIterator() : wishes.keys();
                java.util.List<String> years = new java.util.ArrayList<>();
                while (keys.hasNext()) years.add(keys.next());
                java.util.Collections.sort(years);
                for (String year : years) {
                    JSONObject item = wishes.optJSONObject(year);
                    JSONObject date = dates == null ? null : dates.optJSONObject(year);
                    text.append(year).append(" 年\n");
                    if (date != null) {
                        text.append("小生日：").append(date.optString("small", "未设置")).append("\n");
                        text.append("大生日：").append(date.optString("big", "未设置")).append("\n");
                    }
                    String small = item == null || item.optJSONObject("small") == null ? "还没写" : item.optJSONObject("small").optString("text", "还没写");
                    text.append("小生日：“").append(small).append("”\n");
                    String big = item == null || item.optJSONObject("big") == null ? "还没写" : item.optJSONObject("big").optString("text", "还没写");
                    text.append("大生日：“").append(big).append("”\n\n");
                }
                if (text.length() == 0) text.append("还没有生日愿望。");
                String out = text.toString();
                main.post(() -> new AlertDialog.Builder(this).setTitle("生日愿望")
                        .setMessage(out).setPositiveButton("关闭", null).show());
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "读取生日愿望失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showEvents() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }

        save();
        status.setText("读取活动…");
        new Thread(() -> {
            try {
                String response = request("GET", "/api/admin/events", null);
                JSONArray items = new JSONObject(afterNewline(response))
                        .optJSONArray("items");
                main.post(() -> {
                    try {
                        showEventList(items);
                    } catch (Throwable t) {
                        status.setText("活动列表错误：" + t.getClass().getSimpleName()
                                + " " + t.getMessage());
                    }
                });
            } catch (Exception e) {
                main.post(() -> status.setText("读取失败：" + e.getMessage()));
            }
        }).start();
    }

    private void showEventList(JSONArray items) {
        try {
            showEventListSafe(items);
        } catch (Throwable t) {
            status.setText("活动列表错误：" + t.getClass().getSimpleName()
                    + " " + t.getMessage());
        }
    }

    private void showEventListSafe(JSONArray items) {
        if (items == null || items.length() == 0) {
            new AlertDialog.Builder(this)
                    .setTitle("活动")
                    .setMessage("还没有活动")
                    .setPositiveButton("新建", (dialog, which) -> showEventEditor(null))
                    .setNegativeButton("关闭", null)
                    .show();
            return;
        }

        String[] labels = new String[items.length()];
        for (int i = 0; i < items.length(); i++) {
            labels[i] = eventLabel(items.optJSONObject(i));
        }

        new AlertDialog.Builder(this)
                .setTitle("活动（点一个编辑）")
                .setItems(labels, (dialog, which) ->
                        showEventEditor(items.optJSONObject(which)))
                .setPositiveButton("新建", (dialog, which) -> showEventEditor(null))
                .setNegativeButton("关闭", null)
                .show();
    }

    private String eventLabel(JSONObject event) {
        if (event == null) return "?";
        try {
            String title = event.optString("title", "活动");
            String start = shortDate(event.optString("start", ""));
            String end = shortDate(event.optString("end", ""));

            JSONObject delivery = event.optJSONObject("delivery");
            String status;
            if (delivery != null && !delivery.optString("shownAt", "").isEmpty()) {
                status = "已展示";
            } else if (delivery != null && !delivery.optString("receivedAt", "").isEmpty()) {
                status = "已发送";
            } else {
                status = "待送达";
            }

            long endTime = isoMillis(event.optString("end", ""));
            if (endTime > 0 && endTime < System.currentTimeMillis()) {
                status = "已结束";
            }

            return title + "  " + start + " ~ " + end + "  · " + status;
        } catch (Throwable t) {
            return event.optString("title", "活动");
        }
    }

    private void showEventEditor(JSONObject event) {
        try {
            showEventEditorSafe(event);
        } catch (Throwable t) {
            Log.e("Keeper", "showEventEditor failed", t);
            status.setText("活动编辑出错：" + t.getClass().getSimpleName()
                    + " " + t.getMessage());
            Toast.makeText(this, "活动编辑出错，已记录", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEventEditorSafe(JSONObject event) {
        final String eventId = event == null ? "" : event.optString("id", "");
        String defaultDay = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
                .format(new Date());

        final Dialog dialog = new Dialog(this);
        ScrollView scroll = new ScrollView(this);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(12), dp(16), dp(12));
        scroll.addView(form, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView header = new TextView(this);
        header.setText(eventId.isEmpty() ? "新建活动" : "编辑活动");
        header.setTextSize(20);
        header.setTextColor(0xFF6B4A4A);
        header.setPadding(0, 0, 0, dp(6));
        form.addView(header);

        EditText title = addFormField(form, "活动名，比如：生日",
                event == null ? "生日" : event.optString("title", ""), 1);
        EditText message = addFormField(form, "祝福文字（最多 100 字）",
                event == null ? "生日快乐。今天你是主角，许个愿吧。"
                        : event.optString("message", ""), 3);

        LinearLayout presets = new LinearLayout(this);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        String[][] presetData = {
                {"生日", "生日快乐。今天你是主角，许个愿吧。"},
                {"春节", "新年快乐。新的一年也要平平安安。"},
                {"万圣", "万圣节快乐。今天可以调皮一点。"},
                {"圣诞", "圣诞快乐。今天有礼物，也有我。"},
        };
        for (String[] preset : presetData) {
            Button presetButton = new Button(this);
            presetButton.setText(preset[0]);
            presetButton.setTextSize(10);
            presetButton.setPadding(0, 0, 0, 0);
            presetButton.setOnClickListener(v -> {
                title.setText(preset[0]);
                message.setText(preset[1]);
            });
            presets.addView(presetButton, new LinearLayout.LayoutParams(
                    0, dp(40), 1f));
        }
        form.addView(presets);

        EditText start = addFormField(form, "开始：yyyy-MM-dd HH:mm",
                event == null ? defaultDay + " 00:00"
                        : formatEventInput(event.optString("start", "")), 1);
        EditText end = addFormField(form, "结束：yyyy-MM-dd HH:mm",
                event == null ? defaultDay + " 23:59"
                        : formatEventInput(event.optString("end", "")), 1);

        CheckBox enabled = new CheckBox(this);
        enabled.setText("启用");
        enabled.setChecked(event == null || event.optBoolean("enabled", true));
        form.addView(enabled);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, dp(8), 0, 0);

        Button save = new Button(this);
        save.setText("保存");
        save.setTextSize(12);
        save.setOnClickListener(v -> {
            String titleText = title.getText().toString().trim();
            String messageText = message.getText().toString().trim();
            if (titleText.isEmpty() || titleText.length() > 20) {
                Toast.makeText(this, "活动名要 1–20 个字", Toast.LENGTH_SHORT).show();
                return;
            }
            if (messageText.isEmpty() || messageText.length() > 100) {
                Toast.makeText(this, "祝福要 1–100 个字", Toast.LENGTH_SHORT).show();
                return;
            }
            String startIso = parseEventDate(start.getText().toString());
            String endIso = parseEventDate(end.getText().toString());
            if (startIso == null || endIso == null) {
                Toast.makeText(this, "时间格式：2026-11-25 00:00", Toast.LENGTH_SHORT).show();
                return;
            }
            if (isoMillis(startIso) >= isoMillis(endIso)) {
                Toast.makeText(this, "开始时间要早于结束时间", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            saveEvent(eventId, titleText, messageText, startIso, endIso,
                    enabled.isChecked());
        });
        buttons.addView(save, new LinearLayout.LayoutParams(0, dp(44), 1f));

        if (!eventId.isEmpty()) {
            Button delete = new Button(this);
            delete.setText("删除");
            delete.setTextSize(12);
            delete.setOnClickListener(v -> {
                dialog.dismiss();
                deleteEvent(eventId);
            });
            buttons.addView(delete, new LinearLayout.LayoutParams(0, dp(44), 1f));
        }

        Button cancel = new Button(this);
        cancel.setText("取消");
        cancel.setTextSize(12);
        cancel.setOnClickListener(v -> dialog.dismiss());
        buttons.addView(cancel, new LinearLayout.LayoutParams(0, dp(44), 1f));
        form.addView(buttons);

        dialog.setContentView(scroll);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(620));
        }
    }

    private EditText addFormField(LinearLayout form, String hint, String value, int lines) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setText(value);
        if (lines > 1) {
            field.setSingleLine(false);
            field.setMaxLines(lines);
        }
        form.addView(field, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return field;
    }

    private void saveEvent(String id, String title, String message,
                           String start, String end, boolean enabled) {
        status.setText("保存活动…");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                if (!id.isEmpty()) body.put("id", id);
                body.put("title", title);
                body.put("message", message);
                body.put("start", start);
                body.put("end", end);
                body.put("enabled", enabled);
                body.put("effect", "cake_fireworks");
                String result = request("POST", "/api/admin/events", body);
                main.post(() -> {
                    status.setText(result);
                    if (eventsList != null) loadEventsInline();
                });
            } catch (Exception e) {
                main.post(() -> status.setText("保存失败：" + e.getMessage()));
            }
        }).start();
    }

    private void confirmDeleteEvent(String id) {
        new AlertDialog.Builder(this)
                .setTitle("删除这个活动？")
                .setPositiveButton("删除", (dialog, which) -> deleteEvent(id))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteEvent(String id) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("id", id);
                String result = request("POST", "/api/admin/events/delete", body);
                main.post(() -> {
                    status.setText(result);
                    if (eventsList != null) loadEventsInline();
                });
            } catch (Exception e) {
                main.post(() -> status.setText("删除失败：" + e.getMessage()));
            }
        }).start();
    }

    private String parseEventDate(String value) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);
            input.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            input.setLenient(false);
            Date date = input.parse(value.trim());
            SimpleDateFormat output = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
            output.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            return output.format(date);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatEventInput(String iso) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            Date date = parser.parse(iso);
            SimpleDateFormat output = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm", Locale.CHINA);
            output.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            return date == null ? iso : output.format(date);
        } catch (Exception e) {
            return iso;
        }
    }

    private String formatTime(String iso) {
        if (iso == null || iso.isEmpty()) return "";
        try {
            SimpleDateFormat parser = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = parser.parse(iso);
            SimpleDateFormat output = new SimpleDateFormat(
                    "MM-dd HH:mm:ss", Locale.CHINA);
            output.setTimeZone(TimeZone.getDefault());
            return date == null ? "" : output.format(date);
        } catch (Exception e) {
            return "";
        }
    }

    private long isoMillis(String iso) {
        if (iso == null || iso.isEmpty()) return 0;
        try {
            SimpleDateFormat parser = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            Date date = parser.parse(iso);
            return date == null ? 0 : date.getTime();
        } catch (Exception e) {
            return 0;
        }
    }

    private String shortDate(String iso) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            Date date = parser.parse(iso);
            SimpleDateFormat output = new SimpleDateFormat(
                    "MM-dd HH:mm", Locale.CHINA);
            output.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
            return date == null ? iso : output.format(date);
        } catch (Exception e) {
            return iso;
        }
    }

    private String afterNewline(String response) {
        int nl = response.indexOf('\n');
        return nl >= 0 ? response.substring(nl + 1) : response;
    }

    private void managePrices() {
        if (normalizeToken(tokenField.getText().toString()).isEmpty()) {
            status.setText("先粘贴 KEEPER_TOKEN");
            return;
        }
        save();
        status.setText("读取商品…");
        new Thread(() -> {
            try {
                String response = request("GET", "/api/shop", null);
                int nl = response.indexOf('\n');
                if (nl < 0) throw new Exception(response);
                JSONArray items = new JSONObject(response.substring(nl + 1))
                        .optJSONArray("items");
                main.post(() -> showPriceList(items));
            } catch (Exception e) {
                main.post(() -> status.setText("读取失败：" + e.getMessage()));
            }
        }).start();
    }

    private void showPriceList(JSONArray items) {
        if (items == null || items.length() == 0) {
            status.setText("没有商品");
            return;
        }

        String[] labels = new String[items.length()];
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            labels[i] = item == null
                    ? "?"
                    : item.optString("name") + "   " + item.optInt("price");
        }

        new AlertDialog.Builder(this)
                .setTitle("点一个商品改价格")
                .setItems(labels, (dialog, which) -> showPriceEditor(
                        items.optJSONObject(which)))
                .setNegativeButton("关闭", null)
                .show();
    }

    private void showPriceEditor(JSONObject item) {
        if (item == null) return;

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(item.optInt("price", 0)));
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
                .setTitle("改价：" + item.optString("name"))
                .setView(input)
                .setPositiveButton("保存", (dialog, which) -> {
                    int price;
                    try {
                        price = Integer.parseInt(input.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        status.setText("价格要填数字");
                        return;
                    }
                    if (price < 1 || price > 10000) {
                        status.setText("价格要在 1–10000 之间");
                        return;
                    }
                    savePrice(item.optString("id"), price);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void savePrice(String id, int price) {
        status.setText("保存中…");
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("itemId", id);
                body.put("price", price);
                String result = request("POST", "/api/admin/price", body);
                main.post(() -> status.setText(result));
            } catch (Exception e) {
                main.post(() -> status.setText("保存失败：" + e.getMessage()));
            }
        }).start();
    }

    private String request(String method, String path, JSONObject body) throws Exception {
        String base = serverField.getText().toString().trim();
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        String token = normalizeToken(tokenField.getText().toString());
        HttpURLConnection conn = (HttpURLConnection) new URL(base + path).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("Authorization", "Bearer " + token);

        if (body != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream out = conn.getOutputStream()) {
                out.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
        }

        int code = conn.getResponseCode();
        InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        StringBuilder text = new StringBuilder();
        if (stream != null) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) text.append(line);
            }
        }
        if (code == 401) {
            return "HTTP 401\nToken 不对：只复制 KEEPER_TOKEN= 后面那一串，"
                    + "不要带前缀、引号或空格。";
        }
        return "HTTP " + code + "\n" + text;
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
