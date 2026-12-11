package com.yunpet.pet;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class TaskActivity extends Activity {
    private LinearLayout list;
    private TextView summary;
    private TextView growth;
    private Button claimAll;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean loading = false;
    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            load();
            handler.postDelayed(this, 2500L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFF8F3);
        root.setPadding(dp(18), dp(18), dp(18), dp(18));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(28);
        back.setTextColor(0xFF8A5A5A);
        back.setPadding(dp(4), 0, dp(14), 0);
        back.setOnClickListener(v -> finish());
        header.addView(back);
        TextView title = new TextView(this);
        title.setText("今日任务");
        title.setTextSize(24);
        title.setTextColor(0xFF5A4650);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView close = new TextView(this);
        close.setText("×");
        close.setTextSize(26);
        close.setTextColor(0xFF9E6B7D);
        close.setOnClickListener(v -> finish());
        header.addView(close);
        root.addView(header);

        summary = new TextView(this);
        summary.setText("今天还没有开始");
        summary.setTextSize(13);
        summary.setTextColor(0xFF9E6B7D);
        summary.setPadding(0, dp(6), 0, dp(2));
        root.addView(summary);

        growth = new TextView(this);
        growth.setText("成长度 0");
        growth.setTextSize(12);
        growth.setTextColor(0xFFB08A9A);
        growth.setPadding(0, 0, 0, dp(14));
        root.addView(growth);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new ViewGroup.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        claimAll = new Button(this);
        claimAll.setText("领取全部");
        claimAll.setAllCaps(false);
        claimAll.setTextSize(14);
        claimAll.setTextColor(0xFFFFFFFF);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFF2C14E);
        bg.setCornerRadius(dp(24));
        claimAll.setBackground(bg);
        claimAll.setOnClickListener(v -> claimAll());
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(48));
        cp.topMargin = dp(8);
        root.addView(claimAll, cp);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setPetAppMode(PetService.ACTION_APP_OPEN);
        handler.removeCallbacks(refreshTask);
        handler.post(refreshTask);
    }

    @Override
    protected void onPause() {
        setPetAppMode(PetService.ACTION_APP_CLOSE);
        handler.removeCallbacks(refreshTask);
        super.onPause();
    }

    private void setPetAppMode(String action) {
        try {
            android.content.Intent intent = new android.content.Intent(this, PetService.class).setAction(action);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent);
            else startService(intent);
        } catch (Exception ignored) {
        }
    }

    private void load() {
        if (loading) return;
        loading = true;
        new Thread(() -> {
            try {
                JSONObject data = getJson("/api/tasks");
                runOnUiThread(() -> render(data));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "任务没加载出来", Toast.LENGTH_SHORT).show());
            } finally {
                loading = false;
            }
        }).start();
    }

    private void render(JSONObject data) {
        list.removeAllViews();
        JSONArray tasks = data.optJSONArray("tasks");
        int done = 0;
        if (tasks != null) {
            for (int i = 0; i < tasks.length(); i++) {
                JSONObject task = tasks.optJSONObject(i);
                if (task == null) continue;
                int progress = task.optInt("progress", 0);
                int target = task.optInt("target", 1);
                boolean claimed = task.optBoolean("claimed", false);
                boolean claimable = task.optBoolean("claimable", false);
                if (progress >= target) done++;
                list.addView(makeRow(task, progress, target, claimed, claimable));
            }
        }
        summary.setText("今日任务 " + done + "/" + (tasks == null ? 0 : tasks.length()));
        growth.setText("成长度 " + data.optInt("growth", 0));
        boolean canAll = data.optBoolean("allDone", false) && !data.optBoolean("allClaimed", false);
        claimAll.setEnabled(canAll);
        claimAll.setAlpha(canAll ? 1f : 0.45f);
    }

    private View makeRow(JSONObject task, int progress, int target, boolean claimed, boolean claimable) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(10), dp(10), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFDFB);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x22D98CA8);
        row.setBackground(bg);

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText(task.optString("title", ""));
        title.setTextSize(14);
        title.setTextColor(0xFF5A4650);
        text.addView(title);
        TextView sub = new TextView(this);
        sub.setText(progress + "/" + target + " · +" + task.optInt("growth", 0) + " 成长度");
        sub.setTextSize(11);
        sub.setTextColor(0xFFB08A9A);
        text.addView(sub);
        row.addView(text, new LinearLayout.LayoutParams(0, -2, 1f));

        Button action = new Button(this);
        action.setAllCaps(false);
        action.setTextSize(12);
        if (claimed) {
            action.setText("已领");
            action.setEnabled(false);
        } else if (claimable) {
            action.setText("领取");
            action.setEnabled(true);
            action.setOnClickListener(v -> claim(task.optString("id", "")));
        } else {
            action.setText("进行中");
            action.setEnabled(false);
        }
        GradientDrawable ab = new GradientDrawable();
        ab.setColor(claimable ? 0xFFF2C14E : 0xFFFFF0F5);
        ab.setCornerRadius(dp(16));
        action.setBackground(ab);
        action.setTextColor(claimable ? 0xFFFFFFFF : 0xFFB08A9A);
        row.addView(action, new LinearLayout.LayoutParams(dp(72), dp(36)));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(6);
        row.setLayoutParams(lp);
        return row;
    }

    private void claim(String id) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("id", id);
                JSONObject data = postJson("/api/tasks/claim", body.toString());
                runOnUiThread(() -> render(data.optJSONObject("task") != null ? data.optJSONObject("task") : data));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "领取失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void claimAll() {
        new Thread(() -> {
            try {
                JSONObject data = postJson("/api/tasks/claim-all", "{}");
                runOnUiThread(() -> render(data.optJSONObject("task") != null ? data.optJSONObject("task") : data));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "领取失败", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private JSONObject getJson(String path) throws Exception {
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

    private JSONObject postJson(String path, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + path).openConnection();
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("Content-Type", "application/json");
        c.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
        try (OutputStream out = c.getOutputStream()) {
            out.write(body.getBytes("UTF-8"));
        }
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

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
