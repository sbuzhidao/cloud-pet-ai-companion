package com.yunpet.pet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Toast;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MoreActivity extends Activity {
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("pet", MODE_PRIVATE);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFFF8F3);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(20), dp(22), dp(26));
        scroll.addView(root);

        TextView back = new TextView(this);
        back.setText("‹ 返回");
        back.setTextSize(15);
        back.setTextColor(0xFF8A5A5A);
        back.setOnClickListener(v -> finish());
        root.addView(back);

        TextView title = new TextView(this);
        title.setText("更多");
        title.setTextSize(26);
        title.setTextColor(0xFF5A4650);
        title.setPadding(0, dp(8), 0, dp(14));
        root.addView(title);

        addButton(root, "允许显示在其他应用上层", () ->
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()))));
        addButton(root, "加入电池白名单", () -> {
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            }
        });
        addButton(root, "允许使用情况访问", () ->
                startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        addButton(root, "试听声音", this::testVoice);
        addButton(root, "互动反馈", this::feedback);
        addButton(root, "新手引导", () -> {
            prefs.edit().putBoolean("onboarded", false).apply();
            finish();
        });
        addButton(root, "关于云宠物", () -> new AlertDialog.Builder(this)
                .setTitle("云宠物")
                .setMessage("慢慢陪着你。\n\n版本 " + BuildConfig.VERSION_NAME)
                .setPositiveButton("好", null)
                .show());
        CheckBox soundSwitch = new CheckBox(this);
        soundSwitch.setText("提示音");
        soundSwitch.setTextSize(14);
        soundSwitch.setChecked(prefs.getBoolean("sound", true));
        soundSwitch.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("sound", c).apply());
        root.addView(soundSwitch);

        if (Config.IS_TEST) {
            CheckBox observeSwitch = new CheckBox(this);
            observeSwitch.setText("测试观察（当前 App/时长/电量，不含聊天内容）");
            observeSwitch.setTextSize(13);
            observeSwitch.setChecked(prefs.getBoolean("testObserve", true));
            observeSwitch.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("testObserve", c).apply());
            root.addView(observeSwitch);

            CheckBox nightWishSwitch = new CheckBox(this);
            nightWishSwitch.setText("测试夜话（想两次才允许破例一次）");
            nightWishSwitch.setTextSize(13);
            nightWishSwitch.setChecked(prefs.getBoolean("nightWish", true));
            nightWishSwitch.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("nightWish", c).apply());
            root.addView(nightWishSwitch);
            addButton(root, "人格卡（测试）", this::showPersonaCard);
            addButton(root, "它记住了什么", this::showMemories);
        }
        CheckBox proactiveSwitch = new CheckBox(this);
        proactiveSwitch.setText("让团子偶尔自己出来");
        proactiveSwitch.setTextSize(14);
        proactiveSwitch.setChecked(prefs.getBoolean("proactive", true));
        proactiveSwitch.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("proactive", c).apply());
        root.addView(proactiveSwitch);

        CheckBox quietSwitch = new CheckBox(this);
        quietSwitch.setText("深夜静音（22:00–08:00）");
        quietSwitch.setTextSize(14);
        quietSwitch.setChecked(prefs.getBoolean("quietHours", true));
        quietSwitch.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("quietHours", c).apply());
        root.addView(quietSwitch);

        setContentView(scroll);
    }

    private void addButton(LinearLayout root, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(0xFF6B4A4A);
        button.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFDFB);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), 0x22C9A45C);
        button.setBackground(bg);
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
        lp.setMargins(0, dp(4), 0, dp(4));
        root.addView(button, lp);
    }

    private void showMemories() {
        new Thread(() -> {
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                        new java.net.URL(Config.BASE + "/api/memories").openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(10000);
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (c.getResponseCode() != 200) throw new Exception("http");
                java.io.InputStream in = c.getInputStream();
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close();
                c.disconnect();
                org.json.JSONObject data = new org.json.JSONObject(out.toString("UTF-8"));
                org.json.JSONArray items = data.optJSONArray("items");
                StringBuilder text = new StringBuilder();
                if (items == null || items.length() == 0) {
                    text.append("还没有新记忆。\n多聊几句，它会开始记住。");
                } else {
                    int start = Math.max(0, items.length() - 30);
                    for (int i = start; i < items.length(); i++) {
                        org.json.JSONObject item = items.optJSONObject(i);
                        if (item == null) continue;
                        text.append("core".equals(item.optString("type")) ? "重要 · " : "最近 · ")
                                .append(item.optString("text", "")).append("\n");
                    }
                }
                final String shown = text.toString().trim();
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("它记住的事")
                        .setMessage(shown).setPositiveButton("好", null).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "读取记忆失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showPersonaCard() {
        new Thread(() -> {
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                        new java.net.URL(Config.BASE + "/api/mind/persona").openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(8000);
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (c.getResponseCode() != 200) throw new Exception("http");
                java.io.InputStream in = c.getInputStream();
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                in.close();
                c.disconnect();
                org.json.JSONObject data = new org.json.JSONObject(out.toString("UTF-8"));
                org.json.JSONObject p = data.optJSONObject("persona");
                StringBuilder text = new StringBuilder();
                text.append("测试模式：").append(data.optBoolean("testMode") ? "是" : "否").append("\n\n");
                text.append("名字：").append(p == null ? "团子" : p.optString("name", "团子")).append("\n");
                if (p != null) {
                    text.append("性格：").append(p.optString("traits", "")).append("\n");
                    text.append("喜欢：").append(p.optString("likes", "")).append("\n");
                    text.append("不喜欢：").append(p.optString("dislikes", "")).append("\n");
                    text.append("说话：").append(p.optString("speech", "")).append("\n");
                }
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("团子的人格卡")
                        .setMessage(text.toString()).setPositiveButton("好", null).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "读取人格卡失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void testVoice() {
        android.media.AudioManager am = (android.media.AudioManager)getSystemService(AUDIO_SERVICE);
        if (am != null && am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) == 0) {
            new AlertDialog.Builder(this).setTitle("媒体音量是 0")
                    .setMessage("请先把手机媒体音量调大，再试听。")
                    .setPositiveButton("好", null).show();
            return;
        }
        new Thread(() -> {
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                        new java.net.URL(Config.BASE + "/api/tts").openConnection();
                c.setRequestMethod("POST");
                c.setConnectTimeout(8000);
                c.setReadTimeout(20000);
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                org.json.JSONObject body = new org.json.JSONObject();
                body.put("text", "我在呢。");
                body.put("style", "soft");
                try (java.io.OutputStream out = c.getOutputStream()) {
                    out.write(body.toString().getBytes("UTF-8"));
                }
                if (c.getResponseCode() != 200) throw new Exception("http " + c.getResponseCode());
                java.io.File file = new java.io.File(getCacheDir(), "voice_test.mp3");
                try (java.io.InputStream in = c.getInputStream();
                     java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
                c.disconnect();
                runOnUiThread(() -> {
                    try {
                        MediaPlayer player = new MediaPlayer();
                        player.setDataSource(file.getAbsolutePath());
                        player.prepare();
                        player.setVolume(1f, 1f);
                        player.start();
                        player.setOnCompletionListener(mp -> mp.release());
                    } catch (Exception e) {
                        new AlertDialog.Builder(this).setTitle("播放失败")
                                .setMessage(e.getMessage()).setPositiveButton("好", null).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("TTS 请求失败")
                        .setMessage(e.getMessage()).setPositiveButton("好", null).show());
            }
        }).start();
    }

    private void feedback() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(8));
        CheckBox haptic = new CheckBox(this);
        haptic.setText("轻震动");
        haptic.setChecked(prefs.getBoolean("haptic", true));
        haptic.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("haptic", c).apply());
        box.addView(haptic);
        CheckBox sound = new CheckBox(this);
        sound.setText("提示音");
        sound.setChecked(prefs.getBoolean("sound", true));
        sound.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("sound", c).apply());
        box.addView(sound);
        CheckBox rest = new CheckBox(this);
        rest.setText("久看提醒");
        rest.setChecked(prefs.getBoolean("restReminder", true));
        rest.setOnCheckedChangeListener((v, c) -> prefs.edit().putBoolean("restReminder", c).apply());
        box.addView(rest);
        new AlertDialog.Builder(this).setTitle("互动反馈").setView(box).setPositiveButton("好", null).show();
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
