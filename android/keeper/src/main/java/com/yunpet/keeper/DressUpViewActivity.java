package com.yunpet.keeper;

import android.app.Activity;
import android.app.Dialog;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class DressUpViewActivity extends Activity {
    private static final String[] SECTIONS = {"game", "fitting", "materials", "diary"};
    private FrameLayout root;
    private LinearLayout page;
    private LinearLayout content;
    private String base;
    private String token;
    private JSONObject snapshot;
    private String section = "home";
    private boolean firstResume = true;
    private static final Map<String, Bitmap> IMAGE_CACHE = new HashMap<>();
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private boolean refreshing = false;
    private String updatedAt = "";
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            silentRefresh();
            refreshHandler.postDelayed(this, 2000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        SharedPreferences prefs = getSharedPreferences("keeper", MODE_PRIVATE);
        base = KeeperServer.base(this);
        token = prefs.getString("token", "");
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFFFFF8F3);
        setContentView(root);
        renderShell();
        load();
    }

    private void renderShell() {
        root.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(18), dp(16), dp(24));
        page.setBackgroundColor(0xFFFFF8F3);
        scroll.addView(page);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(30);
        back.setTextColor(0xFF8A5A5A);
        back.setPadding(dp(6), 0, dp(10), 0);
        back.setOnClickListener(v -> finish());
        top.addView(back);
        TextView title = new TextView(this);
        title.setText("她的搭配");
        title.setTextSize(23);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView hint = new TextView(this);
        hint.setText("衣橱和日记只读 · 真实素材可添加和删除");
        hint.setTextSize(12);
        hint.setTextColor(0xFFB08A9A);
        hint.setGravity(Gravity.CENTER);
        page.addView(hint);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        page.addView(content);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void load() {
        content.removeAllViews();
        if (token == null || token.trim().isEmpty()) {
            addEmpty("先在「我的」里保存 KEEPER_TOKEN。");
            return;
        }
        SharedPreferences cache = getSharedPreferences("keeper_dressup_cache", MODE_PRIVATE);
        String cached = cache.getString("snapshot", "");
        if (!cached.isEmpty()) {
            try {
                snapshot = new JSONObject(cached);
                updatedAt = snapshot.optString("updatedAt", "");
                if ("home".equals(section)) renderHome();
                else showSection(section);
            } catch (Exception ignored) {
            }
        }
        if (snapshot == null) {
            TextView loading = new TextView(this);
            loading.setText("正在读她的搭配…");
            loading.setTextSize(13);
            loading.setTextColor(0xFFB08A9A);
            loading.setGravity(Gravity.CENTER);
            loading.setPadding(0, dp(30), 0, dp(30));
            content.addView(loading);
        }
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(base + "/api/dressup/sync").openConnection();
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(30000);
                if (conn.getResponseCode() != 200) throw new Exception("http " + conn.getResponseCode());
                StringBuilder body = new StringBuilder();
                try (InputStream in = conn.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) body.append(new String(buf, 0, n, "UTF-8"));
                }
                conn.disconnect();
                JSONObject fresh = new JSONObject(body.toString()).optJSONObject("snapshot");
                if (fresh != null) {
                    updatedAt = fresh.optString("updatedAt", "");
                    cache.edit().putString("snapshot", fresh.toString()).apply();
                }
                runOnUiThread(() -> {
                    snapshot = fresh;
                    if ("home".equals(section)) renderHome();
                    else showSection(section);
                });
            } catch (Exception e) {
                if (snapshot == null) {
                    runOnUiThread(() -> {
                        content.removeAllViews();
                        addEmpty("读取失败：" + e.getMessage());
                    });
                }
            }
        }).start();
    }

    private void silentRefresh() {
        if (refreshing || token == null || token.trim().isEmpty()) return;
        refreshing = true;
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(base + "/api/dressup/sync").openConnection();
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(12000);
                if (conn.getResponseCode() != 200) {
                    conn.disconnect();
                    return;
                }
                StringBuilder body = new StringBuilder();
                try (InputStream in = conn.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) body.append(new String(buf, 0, n, "UTF-8"));
                }
                conn.disconnect();
                JSONObject fresh = new JSONObject(body.toString()).optJSONObject("snapshot");
                if (fresh == null) return;
                String stamp = fresh.optString("updatedAt", "");
                if (stamp.equals(updatedAt)) return;
                getSharedPreferences("keeper_dressup_cache", MODE_PRIVATE)
                        .edit().putString("snapshot", fresh.toString()).apply();
                updatedAt = stamp;
                runOnUiThread(() -> {
                    snapshot = fresh;
                    if ("home".equals(section)) renderHome();
                    else showSection(section);
                });
            } catch (Exception ignored) {
            } finally {
                refreshing = false;
            }
        }).start();
    }

    private void renderHome() {
        content.removeAllViews();
        section = "home";
        if (snapshot == null) {
            addEmpty("她还没有同步搭配。\n等她打开衣橱或日记后再来。");
            return;
        }
        String hero = randomWardrobeImage();
        if (!hero.isEmpty()) {
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFFF1F5);
            bg.setCornerRadius(dp(22));
            image.setBackground(bg);
            LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(520));
            hp.topMargin = dp(10);
            content.addView(image, hp);
            loadImage(image, hero);
        } else {
            addEmpty("她还放搭配进来。");
        }

        TextView subtitle = new TextView(this);
        subtitle.setText("随机一张 · 她的衣橱");
        subtitle.setTextSize(11);
        subtitle.setTextColor(0xFFB08A9A);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(8), 0, dp(10));
        content.addView(subtitle);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.addView(button("游戏衣橱", "她的 PK 成品", () -> showSection("game")),
                new LinearLayout.LayoutParams(0, dp(72), 1f));
        LinearLayout.LayoutParams r1 = new LinearLayout.LayoutParams(0, dp(72), 1f);
        r1.leftMargin = dp(8);
        row1.addView(button("试衣间衣橱", "真实试穿成品", () -> showSection("fitting")), r1);
        content.addView(row1, new LinearLayout.LayoutParams(-1, dp(72)));

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2 = new LinearLayout.LayoutParams(-1, dp(72));
        r2.topMargin = dp(8);
        row2.addView(button("她的素材", "真实衣服 · 可添加", () -> showSection("materials")),
                new LinearLayout.LayoutParams(0, dp(72), 1f));
        LinearLayout.LayoutParams r2b = new LinearLayout.LayoutParams(0, dp(72), 1f);
        r2b.leftMargin = dp(8);
        row2.addView(button("完整审美日记", "每一局都在这", () -> showSection("diary")), r2b);
        content.addView(row2, r2);
    }

    private void showSection(String target) {
        section = target;
        content.removeAllViews();

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(28);
        back.setTextColor(0xFF8A5A5A);
        back.setPadding(dp(4), 0, dp(10), 0);
        back.setOnClickListener(v -> renderHome());
        top.addView(back);
        TextView title = new TextView(this);
        title.setText(sectionTitle(target));
        title.setTextSize(18);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        content.addView(top, new LinearLayout.LayoutParams(-1, dp(44)));

        if ("game".equals(target)) addGrid(snapshot.optJSONArray("gameWardrobe"), true);
        else if ("fitting".equals(target)) addFitting(snapshot.optJSONArray("fittingWardrobe"));
        else if ("materials".equals(target)) addMaterials(snapshot.optJSONArray("materials"));
        else addDiary(snapshot.optJSONArray("diary"));
    }

    private String sectionTitle(String key) {
        if ("game".equals(key)) return "游戏衣橱";
        if ("fitting".equals(key)) return "试衣间衣橱";
        if ("materials".equals(key)) return "她的素材";
        return "完整审美日记";
    }

    private void addGrid(JSONArray items, boolean score) {
        if (items == null || items.length() == 0) {
            addSmallEmpty("还没有内容");
            return;
        }
        LinearLayout row = null;
        for (int i = 0; i < items.length(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
                rp.topMargin = dp(6);
                content.addView(row, rp);
            }
            JSONObject item = items.optJSONObject(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setPadding(dp(4), dp(4), dp(4), dp(4));
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(0xFFFFFFFF);
            cardBg.setCornerRadius(dp(16));
            cardBg.setStroke(dp(1), 0x22D98C9A);
            card.setBackground(cardBg);
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(image, new LinearLayout.LayoutParams(-1, dp(230)));
            loadImage(image, item.optString("image"));
            card.setOnClickListener(v -> previewImage(item.optString("image")));
            TextView label = new TextView(this);
            label.setText(score ? (item.optInt("score", 0) + " 分") : "成品");
            label.setTextSize(10);
            label.setTextColor(0xFF8A5A5A);
            label.setGravity(Gravity.CENTER);
            card.addView(label, new LinearLayout.LayoutParams(-1, dp(20)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(260), 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            row.addView(card, lp);
        }
    }

    private void addFitting(JSONArray items) {
        if (items == null || items.length() == 0) {
            addSmallEmpty("还没有试衣间成品");
            return;
        }
        java.util.LinkedHashMap<String, java.util.List<JSONObject>> grouped = new java.util.LinkedHashMap<>();
        java.util.List<JSONObject> ungrouped = new java.util.ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            String group = item.optString("group", "");
            if (group.isEmpty()) ungrouped.add(item);
            else {
                if (!grouped.containsKey(group)) grouped.put(group, new java.util.ArrayList<>());
                grouped.get(group).add(item);
            }
        }
        for (java.util.Map.Entry<String, java.util.List<JSONObject>> entry : grouped.entrySet()) {
            TextView title = new TextView(this);
            title.setText(entry.getKey() + " · " + entry.getValue().size());
            title.setTextSize(13);
            title.setTextColor(0xFF6B4A4A);
            title.setPadding(0, dp(14), 0, dp(4));
            content.addView(title);
            HorizontalScrollView scroller = new HorizontalScrollView(this);
            scroller.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (JSONObject item : entry.getValue()) addWardrobeCard(row, item, true);
            scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
            content.addView(scroller, new LinearLayout.LayoutParams(-1, dp(206)));
        }
        if (!ungrouped.isEmpty()) {
            TextView title = new TextView(this);
            title.setText("未分组 · " + ungrouped.size());
            title.setTextSize(13);
            title.setTextColor(0xFF6B4A4A);
            title.setPadding(0, dp(16), 0, dp(4));
            content.addView(title);
            LinearLayout row = null;
            for (int i = 0; i < ungrouped.size(); i++) {
                if (i % 2 == 0) {
                    row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER);
                    content.addView(row, new LinearLayout.LayoutParams(-1, -2));
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(196), 1f);
                lp.setMargins(dp(4), 0, dp(4), 0);
                addWardrobeCard(row, ungrouped.get(i), false);
            }
        }
    }

    private void addWardrobeCard(LinearLayout row, JSONObject item, boolean fixedWidth) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(4), dp(4), dp(4), dp(4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), 0x22D98C9A);
        card.setBackground(bg);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(image, new LinearLayout.LayoutParams(-1, dp(166)));
        loadImage(image, item.optString("image"));
        card.setOnClickListener(v -> previewImage(item.optString("image")));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                fixedWidth ? dp(140) : 0, dp(190), fixedWidth ? 0f : 1f);
        lp.setMargins(dp(4), 0, dp(4), 0);
        row.addView(card, lp);
    }

    private void addMaterials(JSONArray items) {
        Button add = pill("＋ 给她添加真实衣服", 0xFFF2C14E, 0xFFFFFFFF);
        add.setOnClickListener(v -> startActivity(new Intent(this, AddMaterialActivity.class)));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, dp(44));
        ap.topMargin = dp(6);
        content.addView(add, ap);

        if (items == null || items.length() == 0) {
            addSmallEmpty("还没有真实素材");
            return;
        }
        String[] categories = {"头饰", "裙子", "鞋子", "配饰"};
        for (String category : categories) {
            java.util.List<JSONObject> list = new java.util.ArrayList<>();
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                if (item != null && category.equals(item.optString("category", "裙子"))) {
                    list.add(item);
                }
            }
            if (list.isEmpty()) continue;

            TextView title = new TextView(this);
            title.setText(category + " · " + list.size());
            title.setTextSize(13);
            title.setTextColor(0xFF6B4A4A);
            title.setPadding(0, dp(14), 0, dp(5));
            content.addView(title);

            HorizontalScrollView scroller = new HorizontalScrollView(this);
            scroller.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (JSONObject item : list) addMaterialCard(row, item);
            scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
            content.addView(scroller, new LinearLayout.LayoutParams(-1, dp(206)));
        }
    }

    private void addMaterialCard(LinearLayout row, JSONObject item) {
        FrameLayout card = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), 0x22D98C9A);
        card.setBackground(bg);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(image, new FrameLayout.LayoutParams(-1, -1));
        loadImage(image, item.optString("image"));
        card.setOnClickListener(v -> previewImage(item.optString("image")));

        TextView materialName = new TextView(this);
        materialName.setText(item.optString("name", item.optString("category", "素材")));
        materialName.setTextSize(10);
        materialName.setTextColor(0xFF6B4A4A);
        materialName.setGravity(Gravity.CENTER);
        materialName.setBackgroundColor(0xCCFFF8F3);
        card.addView(materialName, new FrameLayout.LayoutParams(-1, dp(20), Gravity.BOTTOM));

        TextView edit = new TextView(this);
        edit.setText("✎");
        edit.setTextSize(16);
        edit.setTextColor(0xFFFFFFFF);
        edit.setGravity(Gravity.CENTER);
        GradientDrawable eb = new GradientDrawable();
        eb.setColor(0x99000000);
        eb.setShape(GradientDrawable.OVAL);
        edit.setBackground(eb);
        edit.setOnClickListener(v -> showRename(item));
        FrameLayout.LayoutParams elp = new FrameLayout.LayoutParams(dp(26), dp(26),
                Gravity.TOP | Gravity.START);
        elp.topMargin = dp(4);
        elp.leftMargin = dp(4);
        card.addView(edit, elp);

        TextView delete = new TextView(this);
        delete.setText("×");
        delete.setTextSize(18);
        delete.setTextColor(0xFFFFFFFF);
        delete.setGravity(Gravity.CENTER);
        GradientDrawable db = new GradientDrawable();
        db.setColor(0x99000000);
        db.setShape(GradientDrawable.OVAL);
        delete.setBackground(db);
        delete.setOnClickListener(v -> confirmDelete(item.optString("id")));
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(dp(30), dp(30),
                Gravity.TOP | Gravity.END);
        dlp.topMargin = dp(4);
        dlp.rightMargin = dp(4);
        card.addView(delete, dlp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(140), dp(196));
        lp.setMargins(dp(5), 0, dp(5), 0);
        row.addView(card, lp);
    }

    private void showRename(JSONObject item) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(item.optString("name", ""));
        input.setSingleLine(true);
        new AlertDialog.Builder(this)
                .setTitle("给这件素材改名")
                .setView(input)
                .setPositiveButton("保存", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) renameMaterial(item.optString("id"), name);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void renameMaterial(String id, String name) {
        new Thread(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("name", name);
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        base + "/api/dressup/materials/" + id + "/rename").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                try (java.io.OutputStream out = conn.getOutputStream()) {
                    out.write(payload.toString().getBytes("UTF-8"));
                }
                conn.getResponseCode();
                conn.disconnect();
                runOnUiThread(this::load);
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void addDiary(JSONArray items) {
        if (items == null || items.length() == 0) {
            addSmallEmpty("还没有对局记录");
            return;
        }
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(10), dp(8), dp(10), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFFFFFF);
            bg.setCornerRadius(dp(16));
            bg.setStroke(dp(1), 0x22D98C9A);
            card.setBackground(bg);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.topMargin = dp(8);
            content.addView(card, cp);

            TextView date = new TextView(this);
            date.setText(item.optString("theme", "搭配") + " · "
                    + ("player".equals(item.optString("winner")) ? "她赢了"
                    : "tuanzi".equals(item.optString("winner")) ? "团子赢了" : "平局"));
            date.setTextSize(12);
            date.setTextColor(0xFF8A5A5A);
            card.addView(date);

            LinearLayout images = new LinearLayout(this);
            images.setOrientation(LinearLayout.HORIZONTAL);
            ImageView player = new ImageView(this);
            player.setScaleType(ImageView.ScaleType.FIT_CENTER);
            images.addView(player, new LinearLayout.LayoutParams(0, dp(220), 1f));
            loadImage(player, item.optString("player"));
            player.setOnClickListener(v -> previewImage(item.optString("player")));
            TextView vs = new TextView(this);
            vs.setText("VS");
            vs.setTextSize(12);
            vs.setTextColor(0xFFD99A3A);
            vs.setGravity(Gravity.CENTER);
            images.addView(vs, new LinearLayout.LayoutParams(dp(36), dp(220)));
            ImageView tuanzi = new ImageView(this);
            tuanzi.setScaleType(ImageView.ScaleType.FIT_CENTER);
            images.addView(tuanzi, new LinearLayout.LayoutParams(0, dp(220), 1f));
            loadImage(tuanzi, item.optString("tuanzi"));
            tuanzi.setOnClickListener(v -> previewImage(item.optString("tuanzi")));
            card.addView(images);

            TextView score = new TextView(this);
            score.setText(String.format(java.util.Locale.CHINA, "她 %d 分 · 团子 %d 分",
                    Math.round(item.optDouble("playerAverage") * 100),
                    Math.round(item.optDouble("tuanziAverage") * 100)));
            score.setTextSize(13);
            score.setTextColor(0xFF5A4650);
            score.setGravity(Gravity.CENTER);
            card.addView(score);

            String line = item.optString("tuanziLine", "");
            if (!line.isEmpty()) {
                TextView voice = new TextView(this);
                voice.setText("团子说：" + line);
                voice.setTextSize(12);
                voice.setTextColor(0xFFB08A9A);
                card.addView(voice);
            }
        }
    }

    private String randomWardrobeImage() {
        if (snapshot == null) return "";
        java.util.List<String> urls = new java.util.ArrayList<>();
        addUrls(urls, snapshot.optJSONArray("gameWardrobe"));
        addUrls(urls, snapshot.optJSONArray("fittingWardrobe"));
        if (urls.isEmpty()) return "";
        return urls.get(new Random().nextInt(urls.size()));
    }

    private void addUrls(java.util.List<String> urls, JSONArray items) {
        if (items == null) return;
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            String url = item == null ? "" : item.optString("image");
            if (!url.isEmpty()) urls.add(url);
        }
    }

    private Button button(String title, String subtitle, Runnable action) {
        Button button = new Button(this);
        button.setText(title + "\n" + subtitle);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setTextColor(0xFF5A4650);
        button.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x22D98C9A);
        button.setBackground(bg);
        button.setOnClickListener(v -> action.run());
        return button;
    }

    private void confirmDelete(String id) {
        new AlertDialog.Builder(this)
                .setTitle("删除这件素材？")
                .setMessage("会从她的素材里移除。")
                .setPositiveButton("删除", (d, w) -> deleteMaterial(id))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteMaterial(String id) {
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        base + "/api/dressup/materials/" + id).openConnection();
                conn.setRequestMethod("DELETE");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.getResponseCode();
                conn.disconnect();
                runOnUiThread(this::load);
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void addSmallEmpty(String text) {
        TextView empty = new TextView(this);
        empty.setText(text);
        empty.setTextSize(12);
        empty.setTextColor(0xFFB08A9A);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, dp(18), 0, dp(18));
        content.addView(empty);
    }

    private void addEmpty(String text) {
        TextView empty = new TextView(this);
        empty.setText(text);
        empty.setTextSize(13);
        empty.setTextColor(0xFFB08A9A);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(80), dp(20), dp(80));
        content.addView(empty);
    }

    private void previewImage(String url) {
        if (url == null || url.isEmpty()) return;
        Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(0xFF000000);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setOnClickListener(v -> dialog.dismiss());
        frame.addView(image, new FrameLayout.LayoutParams(-1, -1));
        TextView close = new TextView(this);
        close.setText("点击关闭");
        close.setTextSize(12);
        close.setTextColor(0xCCFFFFFF);
        close.setGravity(Gravity.CENTER);
        close.setPadding(0, dp(14), 0, dp(24));
        close.setOnClickListener(v -> dialog.dismiss());
        frame.addView(close, new FrameLayout.LayoutParams(-1, dp(56), Gravity.BOTTOM));
        dialog.setContentView(frame);
        dialog.show();
        new Thread(() -> {
            try {
                String full = url.startsWith("http") ? url : base + url;
                HttpURLConnection conn = (HttpURLConnection) new URL(full).openConnection();
                if (conn.getResponseCode() == 200) {
                    android.graphics.Bitmap bitmap = BitmapFactory.decodeStream(conn.getInputStream());
                    if (bitmap != null) IMAGE_CACHE.put(url, bitmap);
                    runOnUiThread(() -> image.setImageBitmap(bitmap));
                }
                conn.disconnect();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void loadImage(ImageView image, String url) {
        if (url == null || url.isEmpty()) return;
        Bitmap cached = IMAGE_CACHE.get(url);
        if (cached != null) {
            image.setImageBitmap(cached);
            return;
        }
        new Thread(() -> {
            try {
                String full = url.startsWith("http") ? url : base + url;
                HttpURLConnection conn = (HttpURLConnection) new URL(full).openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(30000);
                if (conn.getResponseCode() == 200) {
                    android.graphics.Bitmap bitmap = BitmapFactory.decodeStream(conn.getInputStream());
                    runOnUiThread(() -> image.setImageBitmap(bitmap));
                }
                conn.disconnect();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private Button pill(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTextColor(fg);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bg);
        shape.setCornerRadius(dp(22));
        b.setBackground(shape);
        return b;
    }

    @Override
    public void onBackPressed() {
        if (!"home".equals(section)) {
            renderHome();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (firstResume) {
            firstResume = false;
        } else if ("materials".equals(section)) {
            load();
        }
        refreshHandler.removeCallbacks(refreshRunnable);
        refreshHandler.postDelayed(refreshRunnable, 2000);
    }

    @Override
    protected void onPause() {
        refreshHandler.removeCallbacks(refreshRunnable);
        super.onPause();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
