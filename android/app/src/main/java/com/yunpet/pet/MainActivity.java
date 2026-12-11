package com.yunpet.pet;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Environment;
import android.os.Handler;
import android.widget.Toast;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.InputStream;
import java.util.Calendar;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    private TextView status;
    private ImageView petImage;
    private ImageView birthdayCake;
    private boolean birthdayIsBig = false;
    private boolean birthdayTheme = false;
    private LinearLayout giftCard;
    private TextView giftText;
    private Button giftAction;
    private TextView shelfBadge;
    private int shelfCount = 0;
    private LinearLayout relayCard;
    private TextView relayText;
    private TextView chatTab;
    private TextView growthLine;
    private Button taskEntry;
    private int chatUnreadCount = 0;
    private boolean permissionPromptShowing = false;
    private final Runnable homeRefresh = new Runnable() {
        @Override
        public void run() {
            fetchShelf();
            fetchRelay();
            fetchTasks();
            fetchUnreadBadge();
            mainHandler.postDelayed(this, 3000L);
        }
    };
    private TextView cloudCount;
    private AlertDialog actionDialog;
    private SharedPreferences prefs;
    private boolean updateDialogShowing = false;
    private long updateDownloadId = -1L;
    private ProgressDialog downloadProgress;
    private boolean installingUpdate = false;
    private boolean pendingInstallApk = false;
    private final BroadcastReceiver foodActionReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String id = intent == null ? "" : intent.getStringExtra("foodId");
            if (id == null || id.isEmpty()) return;
            String action = id.contains("milktea") ? "drink"
                    : id.contains("strawberry") ? "strawberry" : "eat";
            showHeroAction(action, false);
        }
    };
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
                    Toast.makeText(MainActivity.this, "下载失败，再打开 App 重试", Toast.LENGTH_LONG).show();
                    return;
                }
                File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "yunpet-update.apk");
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("pet", MODE_PRIVATE);
        IntentFilter downloadFilter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(updateDownloadReceiver, downloadFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(updateDownloadReceiver, downloadFilter);
        }
        IntentFilter foodFilter = new IntentFilter("com.yunpet.pet.FOOD_ACTION");
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(foodActionReceiver, foodFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(foodActionReceiver, foodFilter);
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
            Log.e("PetCrash", "uncaught", throwable);
            if (previousHandler != null) {
                previousHandler.uncaughtException(thread, throwable);
            }
        });

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFFFFF7FB);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(26), dp(22), dp(34));
        scroll.addView(root);

        TextView brand = new TextView(this);
        brand.setText("云宠物");
        brand.setTextSize(13);
        brand.setTextColor(0xFFE58AA6);
        brand.setLetterSpacing(0.18f);
        root.addView(brand);

        TextView hello = new TextView(this);
        hello.setText("她的小云朵");
        hello.setTextSize(28);
        hello.setTextColor(0xFF5A4650);
        hello.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        hello.setPadding(0, dp(2), 0, dp(16));
        root.addView(hello);

        LinearLayout hero = card(0xFFFFFDFF, 30);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(18), dp(18), dp(18), dp(20));

        petImage = new ImageView(this);
        petImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        refreshHeroImage();
        LinearLayout.LayoutParams petParams = new LinearLayout.LayoutParams(
                dp(300), dp(300));
        petParams.gravity = Gravity.CENTER_HORIZONTAL;
        hero.addView(petImage, petParams);

        TextView petName = new TextView(this);
        petName.setText("团子");
        petName.setTextSize(24);
        petName.setTextColor(0xFF5A4650);
        petName.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        petName.setGravity(Gravity.CENTER);
        petName.setPadding(0, dp(6), 0, dp(4));
        hero.addView(petName);

        TextView tagline = new TextView(this);
        tagline.setText("住在你桌面上的小云朵");
        tagline.setTextSize(12);
        tagline.setTextColor(0xFFB08A9A);
        tagline.setGravity(Gravity.CENTER);
        hero.addView(tagline);

        status = new TextView(this);
        status.setTextSize(11);
        status.setTextColor(0xFFE58AA6);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(10), 0, 0);
        hero.addView(status);
        root.addView(hero);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button show = pillButton("显示宠物", 0xFFF48FB1, Color.WHITE);
        show.setOnClickListener(v -> ensureOverlayAndStart(PetService.ACTION_SHOW));
        actions.addView(show, new LinearLayout.LayoutParams(0, dp(50), 1f));

        Button hide = pillButton("收起宠物", 0xFFFFF0F5, 0xFFB06A82);
        hide.setOnClickListener(v -> sendServiceAction(PetService.ACTION_HIDE));
        LinearLayout.LayoutParams hideParams = new LinearLayout.LayoutParams(
                0, dp(50), 1f);
        hideParams.leftMargin = dp(10);
        actions.addView(hide, hideParams);
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        actionParams.topMargin = dp(12);
        root.addView(actions, actionParams);

        Button detail = pillButton("看看它的详情", 0xFFFFFFFF, 0xFF9E6B7D);
        detail.setOnClickListener(v -> sendServiceAction(PetService.ACTION_DETAIL));
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        detailParams.topMargin = dp(10);
        root.addView(detail, detailParams);

        Button treeButton = pillButton("云朵记忆树", 0xFFFFF3F7, 0xFF9E6B7D);
        treeButton.setOnClickListener(v -> startActivity(new Intent(this, TreeActivity.class)));
        LinearLayout.LayoutParams treeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        treeParams.topMargin = dp(8);
        root.addView(treeButton, treeParams);

        root.addView(section("互动反馈", "它会轻轻回应你"));
        LinearLayout feedback = card(0xFFFFFFFF, 22);
        feedback.setPadding(dp(14), dp(8), dp(14), dp(8));

        CheckBox haptic = new CheckBox(this);
        haptic.setText("轻震动");
        haptic.setTextColor(0xFF6B5560);
        haptic.setChecked(prefs.getBoolean("haptic", true));
        haptic.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("haptic", checked).apply());
        feedback.addView(haptic);

        CheckBox sound = new CheckBox(this);
        sound.setText("提示音");
        sound.setTextColor(0xFF6B5560);
        sound.setChecked(prefs.getBoolean("sound", true));
        sound.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("sound", checked).apply());
        feedback.addView(sound);

        CheckBox rest = new CheckBox(this);
        rest.setText("久看提醒");
        rest.setTextColor(0xFF6B5560);
        rest.setChecked(prefs.getBoolean("restReminder", true));
        rest.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("restReminder", checked).apply());
        feedback.addView(rest);
        root.addView(feedback);

        root.addView(section("守护设置", "允许它一直陪着你"));
        LinearLayout care = card(0xFFFFFFFF, 22);
        care.setPadding(dp(10), dp(8), dp(10), dp(8));
        care.addView(settingButton("允许显示在其他应用上层", 0xFFFCE4EC,
                0xFF9E536A, v -> ensureOverlayAndStart(PetService.ACTION_SHOW)));
        care.addView(settingButton("加入电池白名单", 0xFFFCE4EC,
                0xFF9E536A, v -> requestBatteryWhitelist()));
        care.addView(settingButton("允许使用情况访问", 0xFFFCE4EC,
                0xFF9E536A, v -> startActivity(
                        new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))));
        root.addView(care);

        root.addView(section("关于", "有问题就回来看看"));
        LinearLayout about = card(0xFFFFFFFF, 22);
        about.setPadding(dp(10), dp(8), dp(10), dp(8));
        about.addView(settingButton("新手引导", 0xFFFFF0F5,
                0xFF9E6B7D, v -> showOnboarding(0)));
        TextView version = new TextView(this);
        version.setText("云宠物 · 慢慢陪着你");
        version.setTextSize(11);
        version.setTextColor(0xFFB08A9A);
        version.setGravity(Gravity.CENTER);
        version.setPadding(0, dp(12), 0, dp(4));
        about.addView(version);
        root.addView(about);

        setContentView(buildPetHome());
        RemoteAssets.init(this);
        ensurePermissions();
        updateStatus();

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 2);
        }

        if (!prefs.getBoolean("onboarded", false)) {
            showOnboarding(0);
        }

        String lastCrash = prefs.getString("lastCrash", "");
        if (!lastCrash.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("上次崩溃")
                    .setMessage(lastCrash)
                    .setPositiveButton("清除", (d, w) ->
                            prefs.edit().remove("lastCrash").apply())
                    .setNegativeButton("关闭", null)
                    .show();
        }
    }

    private View buildPetHome() {
        FrameLayout shell = new FrameLayout(this);
        shell.setBackgroundColor(0xFFFFF8F3);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        column.setPadding(dp(24), dp(30), dp(24), dp(120));

        ScrollView scroller = new ScrollView(this);
        scroller.setFillViewport(true);
        scroller.setVerticalScrollBarEnabled(true);
        scroller.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        FrameLayout.LayoutParams columnParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        shell.addView(scroller, columnParams);
        scroller.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView brand = new TextView(this);
        brand.setText("云宠物");
        brand.setTextSize(12);
        brand.setTextColor(0xFFE58AA6);
        brand.setLetterSpacing(0.18f);
        column.addView(brand);

        TextView title = new TextView(this);
        title.setText("我的小云朵");
        title.setTextSize(28);
        title.setTextColor(0xFF5A4650);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setPadding(0, dp(2), 0, dp(10));
        column.addView(title);



        petImage = new ImageView(this);
        petImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        refreshHeroImage();
        column.addView(petImage, new LinearLayout.LayoutParams(dp(258), dp(258)));

        TextView name = new TextView(this);
        name.setText("团子");
        name.setTextSize(25);
        name.setTextColor(0xFF4F3E3B);
        name.setGravity(Gravity.CENTER);
        name.setTypeface(Typeface.create("serif", Typeface.BOLD));
        name.setPadding(0, dp(4), 0, dp(2));
        column.addView(name);

        int stage = prefs.getInt("homeStage", 0);
        String stageName = stage >= 3 ? "完全体" : stage >= 2 ? "青年期" : stage >= 1 ? "幼年期" : "蛋壳期";
        TextView stageLine = new TextView(this);
        stageLine.setText(stageName + " · 在桌面上陪着你");
        stageLine.setTextSize(13);
        stageLine.setTextColor(0xFF8B6F68);
        stageLine.setGravity(Gravity.CENTER);
        column.addView(stageLine);

        growthLine = new TextView(this);
        growthLine.setText("成长度 0");
        growthLine.setTextSize(12);
        growthLine.setTextColor(0xFFB08A9A);
        growthLine.setGravity(Gravity.CENTER);
        growthLine.setPadding(0, dp(2), 0, dp(2));
        column.addView(growthLine);

        status = new TextView(this);
        status.setTextSize(11);
        status.setTextColor(0xFFA07A7A);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(4), 0, dp(12));
        column.addView(status);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button show = pillButton("显示宠物", 0xFFF48FB1, Color.WHITE);
        show.setOnClickListener(v -> ensureOverlayAndStart(PetService.ACTION_SHOW));
        actions.addView(show, new LinearLayout.LayoutParams(0, dp(48), 1f));
        Button hide = pillButton("收起宠物", 0xFFFFE8EF, 0xFFB06A82);
        hide.setOnClickListener(v -> sendServiceAction(PetService.ACTION_HIDE));
        LinearLayout.LayoutParams hideParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
        hideParams.leftMargin = dp(10);
        actions.addView(hide, hideParams);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(-1, -2);
        actionsParams.topMargin = dp(2);
        column.addView(actions, actionsParams);

        addToolRows(column);

        addGiftCard(column);
        addRelayCard(column);
        addTaskEntry(column);

        Button detail = pillButton("看看详情", 0xFFFFFFFF, 0xFF9E6B7D);
        detail.setOnClickListener(v -> sendServiceAction(PetService.ACTION_DETAIL));
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, dp(46));
        detailParams.topMargin = dp(9);
        column.addView(detail, detailParams);

        Button tree = pillButton("云朵记忆树", 0xFFFFF0F5, 0xFF9E6B7D);
        tree.setOnClickListener(v -> startActivity(new Intent(this, TreeActivity.class)));
        LinearLayout.LayoutParams treeParams = new LinearLayout.LayoutParams(-1, dp(46));
        treeParams.topMargin = dp(8);
        column.addView(tree, treeParams);
        birthdayCake = new ImageView(this);
        birthdayCake.setScaleType(ImageView.ScaleType.FIT_CENTER);
        birthdayCake.setVisibility(View.GONE);
        FrameLayout.LayoutParams cakeParams = new FrameLayout.LayoutParams(dp(78), dp(78),
                Gravity.TOP | Gravity.END);
        cakeParams.topMargin = dp(34);
        cakeParams.rightMargin = dp(14);
        shell.addView(birthdayCake, cakeParams);
        birthdayCake.setOnClickListener(v -> {
            birthdayTheme = true;
            refreshHeroImage();
            try {
                Intent intent = new Intent(this, PetService.class).setAction(PetService.ACTION_BIRTHDAY_REPLAY)
                        .putExtra("big", birthdayIsBig);
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent); else startService(intent);
            } catch (Exception ignored) {
            }
        });
        checkBirthday();
        fetchShelf();
        fetchRelay();
        fetchUnreadBadge();

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setBackgroundColor(0xFFFFFDFB);

        chatTab = new TextView(this);
        chatTab.setText("聊天");
        chatTab.setTextSize(13);
        chatTab.setTextColor(0xFFA07A7A);
        chatTab.setGravity(Gravity.CENTER);
        chatTab.setOnClickListener(v -> startActivity(new Intent(this, ChatActivity.class)));
        bar.addView(chatTab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        ImageView homeIcon = new ImageView(this);
        try (java.io.InputStream input = getAssets().open("nav_pet_house.png")) {
            homeIcon.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (Exception ignored) {
        }
        center.addView(homeIcon, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView homeLabel = new TextView(this);
        homeLabel.setText("小屋");
        homeLabel.setTextSize(11);
        homeLabel.setTextColor(0xFFD98C9A);
        homeLabel.setGravity(Gravity.CENTER);
        center.addView(homeLabel);
        bar.addView(center, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.3f));

        TextView dressTab = new TextView(this);
        dressTab.setText("搭配");
        dressTab.setTextSize(13);
        dressTab.setTextColor(0xFFA07A7A);
        dressTab.setGravity(Gravity.CENTER);
        dressTab.setOnClickListener(v -> startActivity(new Intent(this, DressUpActivity.class)));
        bar.addView(dressTab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        TextView giftWall = new TextView(this);
        giftWall.setText("礼物墙");
        giftWall.setTextSize(13);
        giftWall.setTextColor(0xFFA07A7A);
        giftWall.setGravity(Gravity.CENTER);
        giftWall.setOnClickListener(v -> startActivity(new Intent(this, GiftWallActivity.class)));
        bar.addView(giftWall, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(-1, dp(78), Gravity.BOTTOM);
        shell.addView(bar, barParams);

        return shell;
    }

    private void addToolRows(LinearLayout column) {
        String[][] rows = {
                {"喂食", "摸摸", "动作", "商城"},
                {"背包", "收藏", "相机", "更多"}
        };
        for (int r = 0; r < rows.length; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < rows[r].length; c++) {
                String label = rows[r][c];
                Button tool = new Button(this);
                tool.setText(label);
                tool.setTextSize(12);
                tool.setAllCaps(false);
                tool.setTextColor(0xFF8A5A5A);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xFFFFFDFB);
                bg.setCornerRadius(dp(18));
                bg.setStroke(dp(1), 0x22D98CA8);
                tool.setBackground(bg);
                tool.setOnClickListener(v -> onTool(label));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                row.addView(tool, lp);
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.topMargin = r == 0 ? dp(8) : dp(2);
            column.addView(row, rowParams);
        }
    }

    private void onTool(String label) {
        if ("喂食".equals(label)) {
            sendServiceAction(PetService.ACTION_FEED);
        }
        else if ("商城".equals(label)) sendServiceAction(PetService.ACTION_SHOP);
        else if ("背包".equals(label)) sendServiceAction(PetService.ACTION_BAG);
        else if ("收藏".equals(label)) sendServiceAction(PetService.ACTION_COLLECTION);
        else if ("动作".equals(label)) showActionPicker();
        else if ("相机".equals(label)) sendServiceAction(PetService.ACTION_CAMERA);
        else if ("摸摸".equals(label)) showPat();
        else if ("更多".equals(label)) startActivity(new Intent(this, MoreActivity.class));
        else sendServiceAction(PetService.ACTION_DETAIL);
    }

    private void showActionPicker() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(10), dp(16), dp(10));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        String[] categories = {"情绪", "日常", "互动"};
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        panel.addView(tabs);
        panel.addView(grid, new LinearLayout.LayoutParams(-1, -2));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("让它做一个动作")
                .setView(panel)
                .setNegativeButton("关闭", null)
                .create();

        for (int i = 0; i < categories.length; i++) {
            Button tab = new Button(this);
            tab.setText(categories[i]);
            tab.setTextSize(12);
            tab.setAllCaps(false);
            tab.setOnClickListener(v -> populateActions(grid, categories[((Button)v).getText().toString().equals("情绪") ? 0 : 1]));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
            lp.setMargins(dp(2), 0, dp(2), dp(6));
            tabs.addView(tab, lp);
        }
        tabs.getChildAt(0).setOnClickListener(v -> populateActions(grid, "情绪"));
        tabs.getChildAt(1).setOnClickListener(v -> populateActions(grid, "日常"));
        tabs.getChildAt(2).setOnClickListener(v -> populateActions(grid, "互动"));
        actionDialog = dialog;
        populateActions(grid, "情绪");
        dialog.show();
    }

    private void populateActions(LinearLayout grid, String category) {
        grid.removeAllViews();
        String[][] data;
        if ("日常".equals(category)) {
            data = new String[][]{{"吃饭", "eat"}, {"喝水", "drink"}, {"看书", "read"}, {"发呆", "daze"},
                    {"打滚", "roll"}, {"睡觉", "sleep"}};
        } else if ("互动".equals(category)) {
            data = new String[][]{{"抱抱", "hug"}, {"蹭蹭", "nuzzle"}, {"摸摸", "pat"}, {"招手", "nod"},
                    {"躲起来", "bury"}};
        } else {
            data = new String[][]{{"开心", "hop"}, {"难过", "lean"}, {"害羞", "cling"}, {"困", "daze"},
                    {"撒娇", "nuzzle"}};
        }
        for (int i = 0; i < data.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, data.length); j++) {
                Button b = new Button(this);
                b.setText(data[j][0]);
                b.setTextSize(12);
                b.setAllCaps(false);
                final String asset = data[j][1];
                b.setOnClickListener(v -> {
                    if (actionDialog != null) actionDialog.dismiss();
                    showHeroAction(asset);
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                row.addView(b, lp);
            }
            grid.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private void showHeroAction(String action) {
        showHeroAction(action, true);
    }

    private void showHeroAction(String action, boolean syncDesktop) {
        if (petImage == null) return;
        int stage = prefs.getInt("homeStage", 0);
        String suffix = stage == 1 ? "_baby" : (stage >= 3 ? "_adult" : "");
        String asset = "action_" + action + suffix + ".png";
        try (java.io.InputStream input = getAssets().open(asset)) {
            petImage.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (Exception e) {
            try (java.io.InputStream input = getAssets().open("action_" + action + ".png")) {
                petImage.setImageBitmap(BitmapFactory.decodeStream(input));
            } catch (Exception ignored) {
            }
        }
        if (syncDesktop) {
            try {
                Intent intent = new Intent(this, PetService.class)
                        .setAction(PetService.ACTION_PLAY_ACTION)
                        .putExtra("action", action);
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent); else startService(intent);
            } catch (Exception ignored) {
            }
        }
        mainHandler.postDelayed(this::refreshHeroImage, 7000L);
    }

    private void showPat() {
        if (petImage == null) return;
        int stage = prefs.getInt("homeStage", 0);
        String suffix = stage == 1 ? "_baby" : (stage >= 3 ? "_adult" : "");
        String asset = "action_pat" + suffix + ".png";
        try (java.io.InputStream input = getAssets().open(asset)) {
            petImage.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (Exception ignored) {
        }
        mainHandler.postDelayed(this::refreshHeroImage, 1800L);
    }


    private JSONObject apiGetJson(String path) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + path).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
        if (c.getResponseCode() != 200) throw new Exception("http");
        StringBuilder b = new StringBuilder();
        try (InputStream in = c.getInputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) b.append(new String(buf, 0, n, "UTF-8"));
        }
        c.disconnect();
        return new JSONObject(b.toString());
    }

    private JSONObject apiPostJson(String path) throws Exception {
        return apiPostJson(path, "{}");
    }

    private JSONObject apiPostJson(String path, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + path).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
        c.getOutputStream().write(body.getBytes("UTF-8"));
        if (c.getResponseCode() != 200) throw new Exception("http");
        StringBuilder b = new StringBuilder();
        try (InputStream in = c.getInputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) b.append(new String(buf, 0, n, "UTF-8"));
        }
        c.disconnect();
        return new JSONObject(b.toString());
    }

    private void addRelayCard(LinearLayout column) {
        relayCard = card(0xFFF0F4FB, 24);
        relayCard.setOrientation(LinearLayout.VERTICAL);
        relayCard.setPadding(dp(16), dp(12), dp(16), dp(12));

        TextView label = new TextView(this);
        label.setText("给他留一句");
        label.setTextSize(11);
        label.setTextColor(0xFF7A93B8);
        label.setGravity(Gravity.CENTER);
        relayCard.addView(label);

        relayText = new TextView(this);
        relayText.setTextSize(14);
        relayText.setTextColor(0xFF5A4650);
        relayText.setGravity(Gravity.CENTER);
        relayText.setPadding(0, dp(6), 0, dp(10));
        relayText.setText("他还不知道你今天怎么样。");
        relayCard.addView(relayText);

        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setGravity(Gravity.CENTER);
        String[] options = {"今天还好", "有点累", "想他了", "晚安"};
        int i = 0;
        for (String opt : options) {
            Button chip = pillButton(opt, 0xFFFFFFFF, 0xFF6B86A8);
            final String text = opt;
            chip.setOnClickListener(v -> sendRelay(text));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
            if (i++ > 0) lp.leftMargin = dp(6);
            chips.addView(chip, lp);
        }
        relayCard.addView(chips, new LinearLayout.LayoutParams(-1, -2));

        Button write = pillButton("写一句", 0xFFDCE7F4, 0xFF6B86A8);
        write.setOnClickListener(v -> writeRelay());
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, dp(40));
        wp.topMargin = dp(8);
        relayCard.addView(write, wp);

        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(12);
        column.addView(relayCard, cp);
    }

    private void fetchRelay() {
        new Thread(() -> {
            try {
                JSONObject data = apiGetJson("/api/relay");
                JSONObject relay = data.optJSONObject("relay");
                final String keeperText = relay == null ? "" : relay.optString("keeperText", "");
                final String ownerText = relay == null ? "" : relay.optString("ownerText", "");
                final String ownerAt = relay == null ? "" : relay.optString("ownerAt", "");
                final String keeperAt = relay == null ? "" : relay.optString("keeperAt", "");
                final boolean hasKeeper = keeperText != null && !keeperText.isEmpty()
                        && !"null".equals(keeperText) && keeperAt != null && !keeperAt.isEmpty()
                        && !"null".equals(keeperAt);
                final boolean ownerNewer = ownerAt != null && !ownerAt.isEmpty() && !"null".equals(ownerAt)
                        && (!hasKeeper || ownerAt.compareTo(keeperAt) > 0);
                final boolean unread = relay != null && relay.optBoolean("ownerUnread", false);
                runOnUiThread(() -> {
                    if (relayText == null) return;
                    if (hasKeeper && !ownerNewer) {
                        relayText.setText("他说：\"" + keeperText + "\"");
                    } else if (ownerText != null && !ownerText.isEmpty() && !"null".equals(ownerText)) {
                        relayText.setText("你留了：\"" + ownerText + "\" · 等他回");
                    } else {
                        relayText.setText("他还不知道你今天怎么样。");
                    }
                });
                if (unread && hasKeeper && !ownerNewer) {
                    try {
                        apiPostJson("/api/relay/read", "{\"side\":\"owner\"}");
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void sendRelay(String text) {
        if (text == null || text.trim().isEmpty()) return;
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("text", text);
                apiPostJson("/api/relay/owner", body.toString());
                runOnUiThread(() -> {
                    if (relayText != null) relayText.setText("你留了：\"" + text + "\" · 等他回");
                    Toast.makeText(this, "他会收到", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "没发出去，再试一次", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void writeRelay() {
        EditText input = new EditText(this);
        input.setHint("写一句想告诉他的话");
        input.setSingleLine(false);
        input.setMinLines(2);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        new AlertDialog.Builder(this)
                .setTitle("给他留一句")
                .setView(input)
                .setPositiveButton("留给他", (d, w) -> sendRelay(input.getText().toString()))
                .setNegativeButton("取消", null)
                .show();
    }

    private void addGiftCard(LinearLayout column) {
        giftCard = card(0xFFFFF2EC, 24);
        giftCard.setOrientation(LinearLayout.VERTICAL);
        giftCard.setPadding(dp(16), dp(12), dp(16), dp(12));

        TextView label = new TextView(this);
        label.setText("今天它带回来的");
        label.setTextSize(11);
        label.setTextColor(0xFFC99A6B);
        label.setGravity(Gravity.CENTER);
        giftCard.addView(label);

        giftText = new TextView(this);
        giftText.setTextSize(15);
        giftText.setTextColor(0xFF5A4650);
        giftText.setGravity(Gravity.CENTER);
        giftText.setPadding(0, dp(6), 0, dp(10));
        giftText.setText("团子今天还没回来，先等一等。");
        giftCard.addView(giftText);

        giftAction = pillButton("收下", 0xFFF2C14E, Color.WHITE);
        giftAction.setOnClickListener(v -> collectGift());
        giftCard.addView(giftAction, new LinearLayout.LayoutParams(-1, dp(44)));

        shelfBadge = new TextView(this);
        shelfBadge.setTextSize(10);
        shelfBadge.setTextColor(0xFFB08A9A);
        shelfBadge.setGravity(Gravity.CENTER);
        shelfBadge.setPadding(0, dp(8), 0, 0);
        shelfBadge.setOnClickListener(v -> startActivity(new Intent(this, GiftWallActivity.class)));
        giftCard.addView(shelfBadge);

        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(12);
        column.addView(giftCard, cp);
    }

    private void addTaskEntry(LinearLayout column) {
        taskEntry = pillButton("今日任务 0/6", 0xFFFFF7E8, 0xFF9E6B7D);
        taskEntry.setOnClickListener(v -> startActivity(new Intent(this, TaskActivity.class)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(42));
        lp.topMargin = dp(8);
        column.addView(taskEntry, lp);
    }

    private void markTaskVisit() {
        new Thread(() -> {
            try {
                apiPostJson("/api/tasks/visit");
            } catch (Exception ignored) {
            }
            fetchTasks();
        }).start();
    }

    private void fetchTasks() {
        new Thread(() -> {
            try {
                JSONObject data = apiGetJson("/api/tasks");
                JSONArray tasks = data.optJSONArray("tasks");
                int done = 0;
                boolean claimable = false;
                if (tasks != null) {
                    for (int i = 0; i < tasks.length(); i++) {
                        JSONObject task = tasks.optJSONObject(i);
                        if (task == null) continue;
                        if (task.optInt("progress", 0) >= task.optInt("target", 1)) done++;
                        if (task.optBoolean("claimable", false)) claimable = true;
                    }
                }
                final int doneCount = done;
                final int total = tasks == null ? 0 : tasks.length();
                final boolean hasClaim = claimable;
                runOnUiThread(() -> {
                    if (taskEntry == null) return;
                    taskEntry.setText(hasClaim
                            ? "今日任务 " + doneCount + "/" + total + " · 可领取"
                            : "今日任务 " + doneCount + "/" + total);
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void fetchShelf() {
        new Thread(() -> {
            try {
                JSONObject data = apiGetJson("/api/shelf");
                JSONObject gift = data.optJSONObject("gift");
                JSONArray items = data.optJSONArray("items");
                shelfCount = items == null ? 0 : items.length();
                final boolean collected = gift != null && gift.optBoolean("collected");
                final String icon = gift == null ? "" : gift.optString("icon", "");
                final String title = gift == null ? "" : gift.optString("title", "");
                final String text = gift == null ? "" : gift.optString("text", "");
                final int growth = data.optInt("growth", 0);
                runOnUiThread(() -> {
                    if (giftText == null) return;
                    if (growthLine != null) growthLine.setText("成长度 " + growth);
                    if (collected) {
                        giftText.setText("今天的「" + icon + " " + title + "」已经收进礼物墙了。");
                        if (giftAction != null) {
                            giftAction.setText("已收下");
                            giftAction.setEnabled(false);
                        }
                    } else {
                        giftText.setText(icon + " " + title + "\n" + text);
                        if (giftAction != null) {
                            giftAction.setText("收下");
                            giftAction.setEnabled(true);
                        }
                    }
                    if (shelfBadge != null) shelfBadge.setText("礼物墙里已经有 " + shelfCount + " 件小东西");
                    fetchTasks();
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void collectGift() {
        if (giftAction != null) giftAction.setEnabled(false);
        new Thread(() -> {
            try {
                JSONObject data = apiPostJson("/api/shelf/collect");
                JSONArray items = data.optJSONArray("items");
                shelfCount = items == null ? 0 : items.length();
                final int reward = data.optInt("reward", 0);
                final boolean first = data.optBoolean("first", false);
                final int growth = data.optInt("growth", 0);
                runOnUiThread(() -> {
                    if (giftText != null) {
                        giftText.setText(first ? "第一次遇见它，成长度 +" + reward : "又遇见一次，成长度 +" + reward);
                    }
                    if (growthLine != null) growthLine.setText("成长度 " + growth);
                    if (giftAction != null) {
                        giftAction.setText("已收下");
                        giftAction.setEnabled(false);
                    }
                    if (shelfBadge != null) shelfBadge.setText("礼物墙里已经有 " + shelfCount + " 件小东西");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (giftAction != null) giftAction.setEnabled(true);
                    Toast.makeText(this, "没收到，再试一次", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showShelf() {
        new Thread(() -> {
            try {
                JSONObject data = apiGetJson("/api/shelf");
                JSONArray items = data.optJSONArray("items");
                StringBuilder sb = new StringBuilder();
                if (items == null || items.length() == 0) {
                    sb.append("收藏架还空着。\n团子带回来的小东西会放在这里。");
                } else {
                    for (int i = items.length() - 1; i >= 0; i--) {
                        JSONObject it = items.optJSONObject(i);
                        if (it != null) {
                            sb.append(it.optString("icon", "")).append(" ")
                                    .append(it.optString("title", "")).append(" — ")
                                    .append(it.optString("text", "")).append("\n\n");
                        }
                    }
                }
                final String out = sb.toString();
                runOnUiThread(() -> new AlertDialog.Builder(this)
                        .setTitle("团子的收藏架")
                        .setMessage(out.trim())
                        .setPositiveButton("好", null)
                        .show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "收藏架没打开", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void ensurePermissions() {
        if (permissionPromptShowing) return;
        if (!Settings.canDrawOverlays(this)) {
            permissionPromptShowing = true;
            new AlertDialog.Builder(this)
                    .setTitle("需要悬浮窗权限")
                    .setMessage("团子要显示在桌面上，需要打开悬浮窗权限。")
                    .setPositiveButton("去打开", (d, w) -> {
                        permissionPromptShowing = false;
                        try {
                            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:" + getPackageName())));
                        } catch (Exception ignored) {
                        }
                    })
                    .setNegativeButton("稍后", (d, w) -> permissionPromptShowing = false)
                    .show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            permissionPromptShowing = true;
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 3002);
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            permissionPromptShowing = true;
            new AlertDialog.Builder(this)
                    .setTitle("需要安装更新权限")
                    .setMessage("为了以后直接在 App 里更新，需要允许安装未知应用。")
                    .setPositiveButton("去打开", (d, w) -> {
                        permissionPromptShowing = false;
                        try {
                            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:" + getPackageName())));
                        } catch (Exception ignored) {
                        }
                    })
                    .setNegativeButton("稍后", (d, w) -> permissionPromptShowing = false)
                    .show();
            return;
        }
        PowerManager power = (PowerManager)getSystemService("power");
        if (power != null && !power.isIgnoringBatteryOptimizations(getPackageName())) {
            permissionPromptShowing = true;
            new AlertDialog.Builder(this)
                    .setTitle("建议关闭电池限制")
                    .setMessage("不关闭的话，系统可能把桌面团子杀掉。")
                    .setPositiveButton("去设置", (d, w) -> {
                        permissionPromptShowing = false;
                        try {
                            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        } catch (Exception ignored) {
                        }
                    })
                    .setNegativeButton("稍后", (d, w) -> permissionPromptShowing = false)
                    .show();
        }
    }

    private void fetchUnreadBadge() {
        new Thread(() -> {
            try {
                JSONObject data = apiGetJson("/api/messages?since=0");
                final int unread = data.optInt("unread", 0);
                runOnUiThread(() -> {
                    chatUnreadCount = unread;
                    if (chatTab == null) return;
                    if (unread > 0) {
                        chatTab.setText("聊天 \u25CF");
                        chatTab.setTextColor(0xFFE0556A);
                    } else {
                        chatTab.setText("聊天");
                        chatTab.setTextColor(0xFFA07A7A);
                    }
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void checkBirthday() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + "/api/events/active").openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(8000);
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (c.getResponseCode() != 200) return;
                StringBuilder b = new StringBuilder();
                try (InputStream in = c.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) b.append(new String(buf, 0, n, "UTF-8"));
                }
                c.disconnect();
                JSONObject data = new JSONObject(b.toString());
                JSONObject event = data.optJSONObject("event");
                if (event == null || !event.optString("title", "").contains("生日")) return;
                birthdayTheme = true;
                boolean bigBirthday = event.optString("title", "").contains("大")
                        || Calendar.getInstance().get(Calendar.DAY_OF_MONTH) >= 26;
                birthdayIsBig = bigBirthday;
                String asset = bigBirthday ? "birthday_cake_26.png" : "birthday_cake_25.png";
                runOnUiThread(() -> {
                    try (InputStream in = getAssets().open(asset)) {
                        birthdayCake.setImageBitmap(BitmapFactory.decodeStream(in));
                        birthdayCake.setVisibility(View.VISIBLE);
                    } catch (Exception ignored) {
                    }
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void fetchCloudCount() {
        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + "/api/tree").openConnection();
                connection.setConnectTimeout(6000);
                connection.setReadTimeout(6000);
                connection.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (connection.getResponseCode() != 200) return;
                StringBuilder builder = new StringBuilder();
                try (InputStream input = connection.getInputStream()) {
                    byte[] buffer = new byte[4096];
                    int read;
                    while ((read = input.read(buffer)) > 0) builder.append(new String(buffer, 0, read, "UTF-8"));
                }
                connection.disconnect();
                JSONObject data = new JSONObject(builder.toString());
                JSONArray leaves = data.optJSONArray("leaves");
                int count = leaves == null ? 0 : leaves.length();
                mainHandler.post(() -> {
                    if (cloudCount != null) cloudCount.setText("☁ " + count + "  ·  一起攒下的云");
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void showMoreSettings() {
        String[] items = {"允许显示在其他应用上层", "加入电池白名单", "允许使用情况访问",
                "互动反馈", "新手引导", "检查更新", "关于"};
        new AlertDialog.Builder(this)
                .setTitle("更多设置")
                .setItems(items, (d, which) -> {
                    if (which == 0) startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName())));
                    else if (which == 1) requestBatteryWhitelist();
                    else if (which == 2) startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                    else if (which == 3) showFeedbackSettings();
                    else if (which == 4) showOnboarding(0);
                    else if (which == 5) checkUpdateDialog();
                    else new AlertDialog.Builder(this).setTitle("云宠物")
                            .setMessage("慢慢陪着你。\n\n" + "版本 " + BuildConfig.VERSION_NAME)
                            .setPositiveButton("好", null).show();
                })
                .show();
    }

    private void showFeedbackSettings() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(8));
        CheckBox haptic = new CheckBox(this);
        haptic.setText("轻震动");
        haptic.setChecked(prefs.getBoolean("haptic", true));
        haptic.setOnCheckedChangeListener((v, checked) -> prefs.edit().putBoolean("haptic", checked).apply());
        box.addView(haptic);
        CheckBox sound = new CheckBox(this);
        sound.setText("提示音");
        sound.setChecked(prefs.getBoolean("sound", true));
        sound.setOnCheckedChangeListener((v, checked) -> prefs.edit().putBoolean("sound", checked).apply());
        box.addView(sound);
        CheckBox rest = new CheckBox(this);
        rest.setText("久看提醒");
        rest.setChecked(prefs.getBoolean("restReminder", true));
        rest.setOnCheckedChangeListener((v, checked) -> prefs.edit().putBoolean("restReminder", checked).apply());
        box.addView(rest);
        new AlertDialog.Builder(this).setTitle("互动反馈").setView(box).setPositiveButton("好", null).show();
    }

    private LinearLayout card(int color, int radius) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        background.setStroke(dp(1), 0x22D98CA8);
        card.setBackground(background);
        return card;
    }

    private Button pillButton(String text, int background, int textColor) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setTextColor(textColor);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(background);
        shape.setCornerRadius(dp(24));
        shape.setStroke(dp(1), 0x26D98CA8);
        button.setBackground(shape);
        return button;
    }

    private Button settingButton(String text, int background, int textColor,
                                 android.view.View.OnClickListener listener) {
        Button button = pillButton(text, background, textColor);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        params.setMargins(0, dp(3), 0, dp(3));
        button.setLayoutParams(params);
        return button;
    }

    private TextView section(String title, String subtitle) {
        TextView view = new TextView(this);
        view.setText(title + "\n" + subtitle);
        view.setTextSize(13);
        view.setTextColor(0xFF8A6675);
        view.setLineSpacing(dp(2), 1f);
        view.setPadding(dp(4), dp(22), dp(4), dp(8));
        return view;
    }

    private void showOnboarding(int page) {
        String[] titles = {"它住在桌面上", "点它就能说话", "它也会陪着你"};
        String[] messages = {
                "先允许「显示在其他应用上层」，桌面上就会出现团子。\n"
                        + "可以拖着走，也可以让它贴边。",
                "点宠物 →「聊天」可以说话、听它回你。\n"
                        + "「动作」可以看它看书、盯你、伸懒腰、后空翻。",
                "「工具」里有天气、收藏、喝水提醒。\n"
                        + "难过的时候，不用一个人扛，先跟它说。",
        };
        new AlertDialog.Builder(this)
                .setTitle(titles[page])
                .setMessage(messages[page])
                .setPositiveButton(page < 2 ? "下一步" : "知道啦", (d, w) -> {
                    if (page < 2) {
                        showOnboarding(page + 1);
                    } else {
                        prefs.edit().putBoolean("onboarded", true).apply();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void ensureOverlayAndStart(String action) {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            status.setText("请先允许「显示在其他应用上层」，回来再点一次");
            return;
        }
        sendServiceAction(action);
        status.setText("已启动，看看桌面");
    }

    private void sendServiceAction(String action) {
        Intent intent = new Intent(this, PetService.class).setAction(action);
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void refreshHeroImage() {
        if (petImage == null) return;
        int stage = prefs.getInt("homeStage", 0);
        String asset = stage >= 3 ? "adult.png" : stage >= 2 ? "girl.png" : "bunny.png";
        if (birthdayTheme) {
            String form = stage >= 3 ? "adult" : stage >= 2 ? "youth" : "baby";
            asset = "theme_" + form + "_birthday.png";
        }
        try (java.io.InputStream input = getAssets().open(asset)) {
            petImage.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (Exception ignored) {
        }
    }

    private void updateStatus() {
        boolean overlay = Settings.canDrawOverlays(this);
        status.setText(overlay ? "" : "先允许悬浮窗，才能住到桌面");
    }

    private void requestBatteryWhitelist() {
        try {
            Intent intent = new Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        permissionPromptShowing = false;
        ensurePermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mainHandler.removeCallbacks(homeRefresh);
        mainHandler.post(homeRefresh);
        markTaskVisit();
        updateStatus();
        refreshHeroImage();
        ensurePermissions();
        sendServiceAction(PetService.ACTION_APP_OPEN);
        if (this.pendingInstallApk && Build.VERSION.SDK_INT >= 26
                && getPackageManager().canRequestPackageInstalls()) {
            this.pendingInstallApk = false;
            this.installDownloadedApk();
        }
        resumeUpdateDownload();
        sendServiceAction(PetService.ACTION_CHECK_UPDATE);
        checkUpdateDialog();
    }

    private void checkUpdateDialog() {
        if (this.updateDialogShowing) return;
        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection)new URL(Config.BASE + "/api/app/version").openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (connection.getResponseCode() != 200) return;
                StringBuilder builder = new StringBuilder();
                try (InputStream input = connection.getInputStream()) {
                    byte[] buffer = new byte[4096];
                    int read;
                    while ((read = input.read(buffer)) > 0) {
                        builder.append(new String(buffer, 0, read, "UTF-8"));
                    }
                }
                connection.disconnect();
                JSONObject data = new JSONObject(builder.toString());
                int latest = data.optInt("versionCode", 0);
                int current = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
                if (latest <= current) return;
                String versionName = data.optString("versionName", "");
                String notes = data.optString("notes", "有新版本可以更新");
                String url = data.optString("url", "");
                String full = url.startsWith("http") ? url : Config.BASE + url;
                this.mainHandler.post(() -> {
                    if (this.isFinishing() || this.updateDialogShowing) return;
                    this.updateDialogShowing = true;
                    new AlertDialog.Builder(this)
                            .setTitle("云宠物有新版本 " + versionName)
                            .setMessage(notes + "\n\n下载后点安装即可，数据不会丢。")
                            .setPositiveButton("去下载", (dialog, which) -> {
                                this.updateDialogShowing = false;
                                this.startDownload(full);
                            })
                            .setNegativeButton("稍后", (dialog, which) -> this.updateDialogShowing = false)
                            .setOnCancelListener(dialog -> this.updateDialogShowing = false)
                            .show();
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void startDownload(String url) {
        try {
            File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir == null) {
                Toast.makeText(this, "没有下载目录", Toast.LENGTH_SHORT).show();
                return;
            }
            File target = new File(dir, "yunpet-update.apk");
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
            request.setTitle("云宠物更新");
            request.setDescription("正在下载新版本");
            request.setMimeType("application/vnd.android.package-archive");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, "yunpet-update.apk");
            this.updateDownloadId = manager.enqueue(request);
            prefs.edit().putLong("updateDownloadId", this.updateDownloadId).apply();
            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 3001);
            }
            showDownloadProgress();
            mainHandler.post(this::pollUpdateDownload);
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
        if (this.installingUpdate) return;
        long id = prefs.getLong("updateDownloadId", -1L);
        if (id <= 0) return;
        this.updateDownloadId = id;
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
            mainHandler.postDelayed(this::pollUpdateDownload, 1000L);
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
        if (downloadProgress != null && downloadProgress.isShowing()) {
            downloadProgress.dismiss();
        }
    }

    private void installDownloadedApk() {
        if (this.installingUpdate) return;
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            this.pendingInstallApk = true;
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "请允许安装未知应用，然后回来点更新", Toast.LENGTH_LONG).show();
            } catch (Exception ex) {
                Toast.makeText(this, "请在系统设置里允许“安装未知应用”", Toast.LENGTH_LONG).show();
            }
            return;
        }
        this.installingUpdate = true;
        try {
            File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "yunpet-update.apk");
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
            mainHandler.postDelayed(() -> this.installingUpdate = false, 3000L);
        }
    }

    @Override
    protected void onPause() {
        mainHandler.removeCallbacks(homeRefresh);
        sendServiceAction(PetService.ACTION_APP_CLOSE);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        try {
            unregisterReceiver(foodActionReceiver);
        } catch (Exception ignored) {
        }
        try {
            unregisterReceiver(updateDownloadReceiver);
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }

    private final android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
