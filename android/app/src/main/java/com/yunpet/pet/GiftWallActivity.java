package com.yunpet.pet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class GiftWallActivity extends Activity {
    private LinearLayout grid;
    private TextView progress;
    private TextView growthLine;
    private TextView pityLine;
    private Button drawButton;
    private final java.util.Map<String, Bitmap> cardFrames = new java.util.HashMap<>();
    private final java.util.Map<String, Bitmap> itemImages = new java.util.HashMap<>();
    private int cardHeight = 0;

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
        title.setText("礼物墙");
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

        progress = new TextView(this);
        progress.setText("已点亮 0/24 · 还差 24 件");
        progress.setTextSize(13);
        progress.setTextColor(0xFF9E6B7D);
        progress.setPadding(0, dp(6), 0, dp(4));
        root.addView(progress);

        growthLine = new TextView(this);
        growthLine.setText("成长度 0");
        growthLine.setTextSize(12);
        growthLine.setTextColor(0xFFB08A9A);
        growthLine.setPadding(0, 0, 0, dp(2));
        root.addView(growthLine);

        pityLine = new TextView(this);
        pityLine.setText("还差 100 抽必出 UR");
        pityLine.setTextSize(11);
        pityLine.setTextColor(0xFFB08A9A);
        pityLine.setPadding(0, 0, 0, dp(8));
        root.addView(pityLine);

        drawButton = new Button(this);
        drawButton.setText("去抽一件 · 20 成长度");
        drawButton.setAllCaps(false);
        drawButton.setTextSize(14);
        drawButton.setTextColor(0xFFFFFFFF);
        GradientDrawable drawBg = new GradientDrawable();
        drawBg.setColor(0xFFF2C14E);
        drawBg.setCornerRadius(dp(24));
        drawButton.setBackground(drawBg);
        drawButton.setOnClickListener(v -> startActivity(new android.content.Intent(this, GachaActivity.class)));
        LinearLayout.LayoutParams drawParams = new LinearLayout.LayoutParams(-1, dp(44));
        drawParams.bottomMargin = dp(10);
        root.addView(drawButton, drawParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(grid, new ViewGroup.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        setContentView(root);
        load();
    }

    private void chooseDraw() {
        new AlertDialog.Builder(this)
                .setTitle("去抽一件")
                .setMessage("单抽 20 成长度\n十连 180 成长度")
                .setPositiveButton("单抽", (d, w) -> draw(1))
                .setNeutralButton("十连", (d, w) -> draw(10))
                .setNegativeButton("取消", null)
                .show();
    }

    private void draw(int count) {
        drawButton.setEnabled(false);
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("count", count);
                JSONObject data = postJson("/api/gacha/draw", body.toString());
                JSONArray results = data.optJSONArray("results");
                runOnUiThread(() -> {
                    drawButton.setEnabled(true);
                    showReveal(() -> {
                        showResults(results);
                        load();
                    });
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    drawButton.setEnabled(true);
                    Toast.makeText(this, "成长度不够，或者网络没连上", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showReveal(Runnable after) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xF7FFF8F3);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));

        ImageView pet = new ImageView(this);
        try (java.io.InputStream in = getAssets().open("adult.png")) {
            pet.setImageBitmap(BitmapFactory.decodeStream(in));
        } catch (Exception ignored) {
        }
        pet.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        root.addView(pet, new LinearLayout.LayoutParams(dp(180), dp(180)));

        TextView box = new TextView(this);
        box.setText("🎁");
        box.setTextSize(54);
        box.setGravity(Gravity.CENTER);
        root.addView(box);

        TextView label = new TextView(this);
        label.setText("团子去礼物堆里翻了一会儿…");
        label.setTextSize(14);
        label.setTextColor(0xFF8A5A5A);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(8), 0, 0);
        root.addView(label);

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT);
        }
        dialog.show();

        pet.setAlpha(0f);
        pet.setTranslationY(dp(18));
        pet.animate().alpha(1f).translationY(0f).setDuration(420L).start();
        box.setScaleX(0.55f);
        box.setScaleY(0.55f);
        box.animate().scaleX(1f).scaleY(1f).setDuration(650L).start();
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (dialog.isShowing()) dialog.dismiss();
            after.run();
        }, 1250L);
    }

    private void showResults(JSONArray results) {
        if (results == null || results.length() == 0) {
            Toast.makeText(this, "这次什么都没带回来", Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(10), dp(8), dp(10), dp(4));
        TextView intro = new TextView(this);
        intro.setText(results.length() > 1 ? "团子把礼物一件件递给你" : "团子把礼物递给你");
        intro.setTextSize(12);
        intro.setTextColor(0xFF9E6B7D);
        intro.setGravity(Gravity.CENTER);
        intro.setPadding(0, 0, 0, dp(8));
        box.addView(intro);

        java.util.ArrayList<View> cards = new java.util.ArrayList<>();
        LinearLayout row = null;
        for (int i = 0; i < results.length(); i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                box.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
            JSONObject result = results.optJSONObject(i);
            if (result == null) continue;
            View card = makeResultCard(result);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(118), 1f);
            lp.setMargins(dp(3), dp(3), dp(3), dp(3));
            row.addView(card, lp);
            cards.add(card);
        }
        for (int i = 0; i < cards.size(); i++) {
            View card = cards.get(i);
            card.setAlpha(0f);
            card.setScaleX(0.82f);
            card.setScaleY(0.82f);
            card.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setStartDelay(i * 90L).setDuration(240L).start();
        }
        new AlertDialog.Builder(this)
                .setTitle("团子带回来的")
                .setView(box)
                .setPositiveButton("收下", null)
                .show();
    }

    private View makeResultCard(JSONObject result) {
        JSONObject item = result.optJSONObject("item");
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(4), dp(8), dp(4), dp(6));
        String rarity = item == null ? "N" : item.optString("rarity", "N");
        Drawable frame = cardFrame(rarity);
        if (frame != null) {
            card.setBackground(frame);
        } else {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFFFDFB);
            bg.setCornerRadius(dp(16));
            bg.setStroke(dp(1), rarityColor(rarity));
            card.setBackground(bg);
        }

        TextView icon = new TextView(this);
        icon.setText(item == null ? "？" : item.optString("icon", "？"));
        icon.setTextSize(30);
        icon.setGravity(Gravity.CENTER);
        card.addView(icon);

        TextView name = new TextView(this);
        name.setText(item == null ? "" : item.optString("name", ""));
        name.setTextSize(11);
        name.setTextColor(0xFF5A4650);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(1);
        card.addView(name);

        TextView state = new TextView(this);
        boolean first = result.optBoolean("first", false);
        state.setText(first ? "新 · " + rarity : "重复 +" + result.optInt("reward", 0));
        state.setTextSize(9);
        state.setTextColor(first ? rarityColor(rarity) : 0xFFB08A9A);
        state.setGravity(Gravity.CENTER);
        card.addView(state);
        return card;
    }

    private JSONObject postJson(String path, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + path).openConnection();
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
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

    @Override
    protected void onResume() {
        super.onResume();
        setPetAppMode(PetService.ACTION_APP_OPEN);
    }

    @Override
    protected void onPause() {
        setPetAppMode(PetService.ACTION_APP_CLOSE);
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
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(Config.BASE + "/api/giftwall").openConnection();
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
                JSONObject data = new JSONObject(b.toString());
                JSONArray items = data.optJSONArray("items");
                final int owned = data.optInt("ownedCount", 0);
                final int total = data.optInt("total", 24);
                final int growth = data.optInt("growth", 0);
                final int pityLeft = data.optInt("pityLeft", 100);
                runOnUiThread(() -> render(items, owned, total, growth, pityLeft));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "礼物墙没打开", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void render(JSONArray items, int owned, int total, int growth, int pityLeft) {
        progress.setText("已点亮 " + owned + "/" + total + " · 还差 " + Math.max(0, total - owned) + " 件");
        growthLine.setText("成长度 " + growth);
        if (pityLine != null) {
            pityLine.setText(pityLeft > 0 ? "还差 " + pityLeft + " 抽必出 UR" : "下一抽必出 UR");
        }
        grid.removeAllViews();
        if (items == null) return;
        int size = (getResources().getDisplayMetrics().widthPixels - dp(36) - dp(24)) / 3;
        cardHeight = Math.max(dp(130), size);

        java.util.LinkedHashMap<String, java.util.ArrayList<JSONObject>> groups = new java.util.LinkedHashMap<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            String series = item.optString("series", "其他");
            java.util.ArrayList<JSONObject> list = groups.get(series);
            if (list == null) {
                list = new java.util.ArrayList<>();
                groups.put(series, list);
            }
            list.add(item);
        }

        for (java.util.Map.Entry<String, java.util.ArrayList<JSONObject>> entry : groups.entrySet()) {
            java.util.ArrayList<JSONObject> list = entry.getValue();
            int got = 0;
            for (JSONObject item : list) if (item.optInt("count", 0) > 0) got++;
            TextView header = new TextView(this);
            header.setText(entry.getKey() + "  " + got + "/" + list.size() + (got == list.size() ? "  ★" : ""));
            header.setTextSize(13);
            header.setTextColor(got == list.size() ? 0xFFD99A3A : 0xFF8A5A5A);
            header.setPadding(dp(4), dp(14), dp(4), dp(2));
            grid.addView(header);

            LinearLayout row = null;
            for (int i = 0; i < list.size(); i++) {
                if (i % 3 == 0) {
                    row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    grid.addView(row, new LinearLayout.LayoutParams(-1, -2));
                }
                row.addView(makeCard(list.get(i)), cardParams());
            }
            if (row != null) {
                while (row.getChildCount() < 3) {
                    row.addView(new View(this), cardParams());
                }
            }
        }
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, cardHeight > 0 ? cardHeight : dp(150), 1f);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        return lp;
    }

    private View makeCard(JSONObject item) {
        String name = item.optString("name", "");
        int count = item.optInt("count", 0);
        String rarity = item.optString("rarity", "N");
        boolean owned = count > 0;

        FrameLayout card = new FrameLayout(this);
        card.setBackgroundColor(0x00FFFFFF);

        Bitmap bitmap = itemImage(item);
        if (bitmap != null) {
            ImageView art = new ImageView(this);
            art.setScaleType(ImageView.ScaleType.CENTER_CROP);
            art.setImageBitmap(bitmap);
            art.setAlpha(owned ? 1f : 0.32f);
            card.addView(art, new FrameLayout.LayoutParams(-1, -1));
        } else {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(owned ? 0xFFFFFDFB : 0xFFF3EEEA);
            bg.setCornerRadius(dp(18));
            bg.setStroke(rarityStroke(rarity), owned ? rarityColor(rarity) : 0x228B6F68);
            card.setBackground(bg);
        }

        TextView badge = new TextView(this);
        badge.setText(rarity);
        badge.setTextSize(9);
        badge.setTextColor(owned ? rarityColor(rarity) : 0xFF9A8A86);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));
        if ("SP".equals(rarity)) {
            badge.setBackground(new IridescentDrawable());
            badge.setTextColor(owned ? 0xFF5A3A6A : 0xFF8A7A86);
        } else {
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(0xE6FFF8F3);
            badgeBg.setCornerRadius(dp(9));
            badgeBg.setStroke(dp(1), owned ? rarityColor(rarity) : 0x228B6F68);
            badge.setBackground(badgeBg);
        }
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        bp.topMargin = dp(8);
        card.addView(badge, bp);

        TextView countView = new TextView(this);
        countView.setText(owned ? "×" + count : "");
        countView.setTextSize(10);
        countView.setTextColor(owned ? rarityColor(rarity) : 0xFFB08A9A);
        countView.setGravity(Gravity.TOP | Gravity.END);
        countView.setPadding(0, dp(8), dp(10), 0);
        card.addView(countView, new FrameLayout.LayoutParams(-1, -2));

        TextView nameView = new TextView(this);
        nameView.setText(owned ? name : "还没遇见");
        nameView.setTextSize(11);
        nameView.setTextColor(owned ? 0xFF4F3E3B : 0xFF8A7A76);
        nameView.setGravity(Gravity.CENTER);
        nameView.setMaxLines(1);
        nameView.setPadding(dp(8), dp(2), dp(8), dp(2));
        GradientDrawable nameBg = new GradientDrawable();
        nameBg.setColor(0xE6FFF8F3);
        nameBg.setCornerRadius(dp(10));
        nameView.setBackground(nameBg);
        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(-1, -2,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        np.bottomMargin = dp(10);
        np.leftMargin = dp(12);
        np.rightMargin = dp(12);
        card.addView(nameView, np);

        card.setOnClickListener(v -> showDetail(item, owned));
        return card;
    }

    private Bitmap itemImage(JSONObject item) {
        String path = item.optString("image", "");
        if (path.isEmpty()) return null;
        Bitmap bitmap = itemImages.get(path);
        if (bitmap != null) return bitmap;
        try (java.io.InputStream in = getAssets().open(path)) {
            bitmap = BitmapFactory.decodeStream(in);
            if (bitmap != null) itemImages.put(path, bitmap);
        } catch (Exception ignored) {
        }
        return bitmap;
    }

    private void showDetail(JSONObject item, boolean owned) {
        String name = item.optString("name", "神秘礼物");
        String desc = item.optString("desc", "");
        String rarity = item.optString("rarity", "N");
        String series = item.optString("series", "");
        String condition = item.optString("condition", "");
        String reason = item.optString("reason", "");
        int count = item.optInt("count", 0);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(0xFFFFF8F3);
        box.setPadding(dp(18), dp(14), dp(18), dp(10));

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER);
        TextView badge = new TextView(this);
        badge.setText("SP".equals(rarity) ? "SP · 隐藏" : rarity + " · " + rarityName(rarity));
        badge.setTextSize(13);
        badge.setTypeface(Typeface.create("serif", Typeface.BOLD));
        badge.setTextColor(rarityColor(rarity));
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(14), dp(4), dp(14), dp(4));
        if ("SP".equals(rarity)) {
            badge.setBackground(new IridescentDrawable());
            badge.setTextColor(0xFF5A3A6A);
        } else {
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(raritySoftColor(rarity));
            badgeBg.setCornerRadius(dp(14));
            badgeBg.setStroke(dp(1), rarityColor(rarity));
            badge.setBackground(badgeBg);
        }
        head.addView(badge);
        box.addView(head, new LinearLayout.LayoutParams(-1, -2));

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setAdjustViewBounds(true);
        Bitmap bitmap = itemImage(item);
        if (bitmap != null) {
            image.setImageBitmap(bitmap);
            if (!owned) image.setAlpha(0.35f);
        } else {
            image.setVisibility(View.GONE);
        }
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, dp(300));
        ip.topMargin = dp(10);
        box.addView(image, ip);

        TextView title = new TextView(this);
        title.setText(owned ? name : "还没遇见");
        title.setTextSize(24);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(2));
        box.addView(title);

        TextView sub = new TextView(this);
        sub.setText(series + (owned
                ? ("SP".equals(rarity) ? " · 只能靠遇见" : " · 第 " + count + " 次遇见")
                : " · 还没遇见"));
        sub.setTextSize(12);
        sub.setTextColor(0xFFB08A9A);
        sub.setGravity(Gravity.CENTER);
        box.addView(sub);

        TextView description = new TextView(this);
        description.setText(desc);
        description.setTextSize(14);
        description.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        description.setTextColor(0xFF6B4A4A);
        description.setGravity(Gravity.CENTER);
        description.setLineSpacing(dp(3), 1f);
        description.setPadding(dp(8), dp(10), dp(8), dp(6));
        box.addView(description);

        if ("SP".equals(rarity)) {
            String label = owned
                    ? ("解锁原因：" + (reason.isEmpty() ? "已达成隐藏条件" : reason))
                    : ("获得条件：" + (condition.isEmpty() ? "待定" : condition));
            TextView conditionView = new TextView(this);
            conditionView.setText(label);
            conditionView.setTextSize(12);
            conditionView.setTextColor(0xFFD99A3A);
            conditionView.setGravity(Gravity.CENTER);
            conditionView.setPadding(dp(8), dp(4), dp(8), dp(4));
            box.addView(conditionView);
        }

        TextView footer = new TextView(this);
        String at = item.optString("at", "");
        String date = formatAt(at);
        footer.setText(owned
                ? "已拥有 ×" + count + (date.isEmpty() ? "" : " · 获得于 " + date)
                : "团子还在找它");
        footer.setTextSize(12);
        footer.setTextColor(0xFF9E6B7D);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(8), 0, 0);
        box.addView(footer);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(box)
                .setPositiveButton("关闭", null)
                .show();
        if (dialog.getButton(AlertDialog.BUTTON_POSITIVE) != null) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFF9E6B7D);
        }
    }

    private String formatAt(String iso) {
        if (iso == null || iso.isEmpty() || "null".equals(iso)) return "";
        if (iso.length() >= 10) return iso.substring(0, 10).replace("-", ".");
        return iso;
    }

    private int raritySoftColor(String rarity) {
        if ("SP".equals(rarity)) return 0x33D8B25A;
        if ("UR".equals(rarity)) return 0x33D98BBF;
        if ("SSR".equals(rarity)) return 0x33E4C06A;
        if ("SR".equals(rarity)) return 0x339B7BD0;
        if ("R".equals(rarity)) return 0x335F93C0;
        return 0x337FA36B;
    }

    private String rarityName(String rarity) {
        if ("UR".equals(rarity)) return "炫彩";
        if ("SSR".equals(rarity)) return "史诗";
        if ("SR".equals(rarity)) return "稀有";
        if ("R".equals(rarity)) return "精致";
        if ("SP".equals(rarity)) return "隐藏";
        return "普通";
    }

    private Drawable cardFrame(String rarity) {
        String name = "card_" + rarity + ".png";
        Bitmap bitmap = cardFrames.get(name);
        if (bitmap == null) {
            try (java.io.InputStream in = getAssets().open(name)) {
                bitmap = BitmapFactory.decodeStream(in);
                if (bitmap != null) cardFrames.put(name, bitmap);
            } catch (Exception ignored) {
            }
        }
        if (bitmap == null) return null;
        BitmapDrawable drawable = new BitmapDrawable(getResources(), bitmap);
        drawable.setGravity(Gravity.FILL);
        return drawable;
    }

    private int rarityStroke(String rarity) {
        if ("UR".equals(rarity)) return dp(3);
        if ("SSR".equals(rarity) || "SR".equals(rarity) || "R".equals(rarity)) return dp(2);
        return dp(1);
    }

    private int rarityColor(String rarity) {
        if ("SP".equals(rarity)) return 0xFFB08A3E;
        if ("UR".equals(rarity)) return 0xFFC56FAE;
        if ("SSR".equals(rarity)) return 0xFFC89A3C;
        if ("SR".equals(rarity)) return 0xFF9B7BD0;
        if ("R".equals(rarity)) return 0xFF5F93C0;
        return 0xFF7FA36B;
    }

    private class IridescentDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] colors = {
                0xFFFFD6E8, 0xFFD8C4FF, 0xFFBFE7FF,
                0xFFFFE6B8, 0xFFFFD6E8,
        };
        private float offset = 0f;
        private final ValueAnimator animator;

        IridescentDrawable() {
            paint.setStyle(Paint.Style.FILL);
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(3200L);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setRepeatMode(ValueAnimator.RESTART);
            animator.addUpdateListener(a -> {
                offset = (float) a.getAnimatedValue();
                invalidateSelf();
            });
            animator.start();
        }

        @Override
        public void draw(Canvas canvas) {
            RectF rect = new RectF(getBounds());
            float width = Math.max(1f, rect.width());
            float shift = offset * width * 2f;
            paint.setShader(new LinearGradient(
                    rect.left - width + shift, rect.top,
                    rect.left + shift, rect.bottom,
                    colors, null, Shader.TileMode.CLAMP));
            float radius = Math.min(rect.height() / 2f, dp(14));
            canvas.drawRoundRect(rect, radius, radius, paint);
            Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
            sheen.setColor(0x55FFFFFF);
            sheen.setShader(new LinearGradient(
                    rect.left + width * 0.15f, rect.top,
                    rect.left + width * 0.35f, rect.bottom,
                    0x00FFFFFF, 0x55FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, sheen);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
