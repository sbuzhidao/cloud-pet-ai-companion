package com.yunpet.pet;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

public class RealTryOnActivity extends Activity {
    private static final String[] THEMES = {"cream", "retro", "moon", "castle"};
    private static final String[] NAMES = {"奶油软萌", "复古浪漫", "清冷月白", "城堡风"};
    private static final String[] SLOTS = {"head", "dress", "shoes", "acc"};
    private static final String[] SLOT_NAMES = {"头饰", "裙子", "鞋子", "配饰"};

    private final Map<String, Bitmap> images = new HashMap<>();
    private final List<PartCard> cards = new ArrayList<>();
    private final String[] selected = new String[4];
    private FrameLayout root;
    private String source = "game";
    private int currentSlot = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFFFFF8F3);
        setContentView(root);
        showIntro();
    }

    private void showIntro() {
        root.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(20), dp(18), dp(24));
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
        title.setText("试衣间");
        title.setTextSize(24);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView sub = new TextView(this);
        sub.setText("现实搭配 · 给自己搭一套");
        sub.setTextSize(13);
        sub.setTextColor(0xFFB08A9A);
        sub.setGravity(Gravity.CENTER);
        page.addView(sub);

        ImageView model = new ImageView(this);
        model.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try (InputStream in = getAssets().open("dressup/her_model.jpg")) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap != null) model.setImageBitmap(bitmap);
        } catch (Exception ignored) {
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFF1F5);
        bg.setCornerRadius(dp(24));
        model.setBackground(bg);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, dp(560));
        mp.topMargin = dp(12);
        page.addView(model, mp);

        Button enter = pill("进入搭配", 0xFFF2C14E, 0xFFFFFFFF);
        enter.setOnClickListener(v -> showPicker());
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, dp(50));
        ep.topMargin = dp(18);
        page.addView(enter, ep);

        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showPicker() {
        root.removeAllViews();
        cards.clear();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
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
        back.setOnClickListener(v -> showIntro());
        top.addView(back);
        TextView title = new TextView(this);
        title.setText("选择素材");
        title.setTextSize(22);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(50)));

        TextView sub = new TextView(this);
        sub.setText("任意搭配，至少选 1 件；游戏素材和我的素材可以混用");
        sub.setTextSize(12);
        sub.setTextColor(0xFFB08A9A);
        sub.setGravity(Gravity.CENTER);
        page.addView(sub);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setGravity(Gravity.CENTER);
        Button mine = tab("我的素材", source.equals("mine"));
        mine.setOnClickListener(v -> {
            source = "mine";
            showPicker();
        });
        tabs.addView(mine, new LinearLayout.LayoutParams(0, dp(42), 1f));
        Button game = tab("游戏素材", source.equals("game"));
        game.setOnClickListener(v -> {
            source = "game";
            showPicker();
        });
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        gp.leftMargin = dp(8);
        tabs.addView(game, gp);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(42));
        tp.topMargin = dp(12);
        page.addView(tabs, tp);

        if (source.equals("mine")) {
            List<MaterialStore.Item> all = MaterialStore.list(this);
            if (all.isEmpty()) {
                page.addView(emptyMine());
            } else {
                for (int slot = 0; slot < SLOTS.length; slot++) {
                    List<MaterialStore.Item> items = MaterialStore.byCategory(this, MaterialStore.CATEGORIES[slot]);
                    if (items.isEmpty()) continue;
                    TextView label = new TextView(this);
                    label.setText(SLOT_NAMES[slot]);
                    label.setTextSize(13);
                    label.setTextColor(0xFF8A5A5A);
                    label.setPadding(dp(2), dp(12), 0, dp(4));
                    page.addView(label);

                    HorizontalScrollView scroller = new HorizontalScrollView(this);
                    scroller.setHorizontalScrollBarEnabled(false);
                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    for (MaterialStore.Item item : items) addMinePart(row, slot, item);
                    scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
                    page.addView(scroller, new LinearLayout.LayoutParams(-1, dp(176)));
                }
            }
        } else {
            for (int slot = 0; slot < SLOTS.length; slot++) {
                TextView label = new TextView(this);
                label.setText(SLOT_NAMES[slot]);
                label.setTextSize(13);
                label.setTextColor(0xFF8A5A5A);
                label.setPadding(dp(2), dp(12), 0, dp(4));
                page.addView(label);

                HorizontalScrollView scroller = new HorizontalScrollView(this);
                scroller.setHorizontalScrollBarEnabled(false);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                for (String key : DressupAssets.keysForSlot(slot)) addGamePart(row, slot, key);
                scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
                page.addView(scroller, new LinearLayout.LayoutParams(-1, dp(176)));
            }
        }

        Button tryOn = pill("开始试穿", 0xFFF2C14E, 0xFFFFFFFF);
        tryOn.setOnClickListener(v -> startTryOn());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
        lp.topMargin = dp(16);
        page.addView(tryOn, lp);

        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private TextView emptyMine() {
        TextView empty = new TextView(this);
        empty.setText("还没有真实素材。\n去「搭配图库 → 我的素材」添加衣服照片。");
        empty.setTextSize(13);
        empty.setTextColor(0xFFB08A9A);
        empty.setGravity(Gravity.CENTER);
        empty.setLineSpacing(dp(4), 1f);
        empty.setPadding(dp(20), dp(60), dp(20), dp(60));
        return empty;
    }

    private void addGamePart(LinearLayout row, int slot, String key) {
        Bitmap bitmap = asset(DressupAssets.path(key, slot));
        FrameLayout card = new FrameLayout(this);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (bitmap != null) image.setImageBitmap(bitmap);
        card.addView(image, new FrameLayout.LayoutParams(-1, -1));

        TextView check = new TextView(this);
        check.setText("✓");
        check.setTextSize(13);
        check.setTextColor(0xFFFFFFFF);
        check.setGravity(Gravity.CENTER);
        GradientDrawable checkBg = new GradientDrawable();
        checkBg.setColor(0xFFF2C14E);
        checkBg.setShape(GradientDrawable.OVAL);
        check.setBackground(checkBg);
        check.setVisibility(View.GONE);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(dp(24), dp(24),
                Gravity.TOP | Gravity.END);
        cp.topMargin = dp(6);
        cp.rightMargin = dp(6);
        card.addView(check, cp);

        String cardKey = "game:" + key;
        PartCard pc = new PartCard(slot, cardKey, DressupAssets.name(key), bitmap, card, check);
        cards.add(pc);
        card.setOnClickListener(v -> {
            selected[slot] = cardKey.equals(selected[slot]) ? "" : cardKey;
            updateBorders();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(132), dp(166));
        lp.setMargins(dp(5), 0, dp(5), 0);
        row.addView(card, lp);
        updateBorders();
    }

    private void addMinePart(LinearLayout row, int slot, MaterialStore.Item item) {
        FrameLayout card = new FrameLayout(this);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap bitmap = BitmapFactory.decodeFile(
                item.cardPath != null && !item.cardPath.isEmpty() ? item.cardPath : item.path);
        if (bitmap != null) image.setImageBitmap(bitmap);
        card.addView(image, new FrameLayout.LayoutParams(-1, -1));

        TextView check = new TextView(this);
        check.setText("✓");
        check.setTextSize(13);
        check.setTextColor(0xFFFFFFFF);
        check.setGravity(Gravity.CENTER);
        GradientDrawable checkBg = new GradientDrawable();
        checkBg.setColor(0xFFF2C14E);
        checkBg.setShape(GradientDrawable.OVAL);
        check.setBackground(checkBg);
        check.setVisibility(View.GONE);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(dp(24), dp(24),
                Gravity.TOP | Gravity.END);
        cp.topMargin = dp(6);
        cp.rightMargin = dp(6);
        card.addView(check, cp);

        String key = "mine:" + item.id;
        PartCard pc = new PartCard(slot, key, item.name, bitmap, card, check);
        cards.add(pc);
        card.setOnClickListener(v -> {
            selected[slot] = key.equals(selected[slot]) ? "" : key;
            updateBorders();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(132), dp(166));
        lp.setMargins(dp(5), 0, dp(5), 0);
        row.addView(card, lp);
        updateBorders();
    }

    private void startTryOn() {
        int count = 0;
        for (String value : selected) if (value != null && !value.isEmpty()) count++;
        if (count == 0) {
            Toast.makeText(this, "至少选一件才能试穿", Toast.LENGTH_SHORT).show();
            return;
        }
        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("正在试穿…");
        progress.setCancelable(false);
        progress.show();
        new Thread(() -> {
            try {
                Bitmap board = buildBoard();
                ByteArrayOutputStream boardBytes = new ByteArrayOutputStream();
                board.compress(Bitmap.CompressFormat.JPEG, 92, boardBytes);
                byte[] baseBytes = readAsset("dressup/her_model.jpg");
                JSONArray items = new JSONArray();
                for (PartCard card : cards) {
                    if (!card.key.equals(selected[card.slot])) continue;
                    JSONObject item = new JSONObject();
                    item.put("category", SLOT_NAMES[card.slot]);
                    item.put("name", card.name);
                    items.put(item);
                }
                JSONObject payload = new JSONObject();
                payload.put("base", "data:image/jpeg;base64," + android.util.Base64.encodeToString(baseBytes, android.util.Base64.NO_WRAP));
                payload.put("board", "data:image/jpeg;base64," + android.util.Base64.encodeToString(boardBytes.toByteArray(), android.util.Base64.NO_WRAP));
                payload.put("items", items);

                HttpURLConnection conn = (HttpURLConnection) new URL(
                        Config.BASE + "/api/dressup/tryon").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(240000);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload.toString().getBytes("UTF-8"));
                }
                if (conn.getResponseCode() != 200) throw new Exception("http " + conn.getResponseCode());
                String body;
                try (InputStream in = conn.getInputStream()) {
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] chunk = new byte[8192];
                    int read;
                    while ((read = in.read(chunk)) > 0) buffer.write(chunk, 0, read);
                    body = buffer.toString("UTF-8");
                }
                conn.disconnect();
                String resultUrl = new JSONObject(body).optString("resultUrl");
                if (resultUrl.isEmpty()) throw new Exception("no result");

                HttpURLConnection imageConn = (HttpURLConnection) new URL(Config.BASE + resultUrl).openConnection();
                imageConn.setConnectTimeout(15000);
                imageConn.setReadTimeout(60000);
                if (imageConn.getResponseCode() != 200) throw new Exception("download");
                Bitmap result;
                try (InputStream in = imageConn.getInputStream()) {
                    result = BitmapFactory.decodeStream(in);
                }
                imageConn.disconnect();
                if (result == null) throw new Exception("decode");
                List<String> names = new ArrayList<>();
                for (PartCard card : cards) if (card.key.equals(selected[card.slot])) names.add(card.name);
                TryOnStore.save(this, result, names);
                CloudSync.sync(this);
                runOnUiThread(() -> {
                    progress.dismiss();
                    showResult(result);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progress.dismiss();
                    new android.app.AlertDialog.Builder(this)
                            .setTitle("这次试穿没成功")
                            .setMessage("可能是网络波动、图片太大，或这次搭配生成失败。可以再试一次。")
                            .setPositiveButton("知道了", null)
                            .show();
                });
            }
        }).start();
    }

    private byte[] readAsset(String path) throws Exception {
        java.io.File remoteFile = new java.io.File(path);
        if (remoteFile.exists()) {
            try (InputStream in = new java.io.FileInputStream(remoteFile)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                int read;
                while ((read = in.read(chunk)) > 0) out.write(chunk, 0, read);
                return out.toByteArray();
            }
        }
        try (InputStream in = getAssets().open(path)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = in.read(chunk)) > 0) out.write(chunk, 0, read);
            return out.toByteArray();
        }
    }

    private Bitmap buildBoard() {
        Bitmap board = Bitmap.createBitmap(1000, 1000, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(board);
        canvas.drawColor(0xFFF3EEE9);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[][] boxes = {{620, 40, 300, 300}, {240, 180, 520, 650}, {70, 680, 330, 280}, {670, 690, 300, 280}};
        int selectedCount = 0;
        for (String value : selected) if (value != null && !value.isEmpty()) selectedCount++;
        for (PartCard card : cards) {
            if (!card.key.equals(selected[card.slot]) || card.bitmap == null) continue;
            Bitmap art = stripBlack(card.bitmap);
            int[] box;
            if (selectedCount == 1) box = new int[]{200, 180, 600, 650};
            else box = boxes[card.slot];
            float scale = Math.min((float) box[2] / art.getWidth(), (float) box[3] / art.getHeight());
            int w = Math.round(art.getWidth() * scale);
            int h = Math.round(art.getHeight() * scale);
            int x = box[0] + (box[2] - w) / 2;
            int y = box[1] + (box[3] - h) / 2;
            canvas.drawBitmap(art, null, new android.graphics.Rect(x, y, x + w, y + h), paint);
        }
        return board;
    }

    private Bitmap stripBlack(Bitmap source) {
        int w = source.getWidth();
        int h = source.getHeight();
        int[] pixels = new int[w * h];
        source.getPixels(pixels, 0, w, 0, 0, w, h);
        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i];
            int r = (c >> 16) & 0xff;
            int g = (c >> 8) & 0xff;
            int b = c & 0xff;
            if (r < 22 && g < 22 && b < 22) pixels[i] = 0x00FFFFFF;
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(pixels, 0, w, 0, 0, w, h);
        return out;
    }

    private void showResult(Bitmap bitmap) {
        root.removeAllViews();
        FrameLayout page = new FrameLayout(this);
        page.setBackgroundColor(0xFF000000);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(bitmap);
        page.addView(image, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setGravity(Gravity.CENTER);
        bottom.setPadding(0, dp(10), 0, dp(20));
        GradientDrawable shade = new GradientDrawable();
        shade.setColor(0xB3000000);
        bottom.setBackground(shade);

        TextView done = new TextView(this);
        done.setText("试穿完成 · 已存入试衣间衣橱");
        done.setTextSize(14);
        done.setTextColor(0xFFFFFFFF);
        done.setGravity(Gravity.CENTER);
        bottom.addView(done, new LinearLayout.LayoutParams(-1, dp(36)));

        Button back = pill("再试一套", 0xFFF2C14E, 0xFFFFFFFF);
        back.setOnClickListener(v -> showIntro());
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(180), dp(44));
        bp.topMargin = dp(6);
        bottom.addView(back, bp);

        page.addView(bottom, new FrameLayout.LayoutParams(-1, dp(120), Gravity.BOTTOM));
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
    }

    private void updateBorders() {
        for (PartCard card : cards) {
            boolean active = card.key.equals(selected[card.slot]);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(active ? 0x22F2C14E : 0x00FFFFFF);
            bg.setCornerRadius(dp(14));
            bg.setStroke(active ? dp(3) : dp(1), active ? 0xFFF2C14E : 0x33FFFFFF);
            card.view.setBackground(bg);
            card.check.setVisibility(active ? View.VISIBLE : View.GONE);
        }
    }

    private Button tab(String text, boolean active) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setTextColor(active ? 0xFFFFFFFF : 0xFF8A5A5A);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? 0xFFD98C9A : 0xFFFFFFFF);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x33D98C9A);
        button.setBackground(bg);
        return button;
    }

    private String nameOf(String key) {
        for (int i = 0; i < THEMES.length; i++) if (THEMES[i].equals(key)) return NAMES[i];
        return key;
    }

    private Button pill(String text, int bgColor, int textColor) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(24));
        button.setBackground(bg);
        return button;
    }

    private Bitmap asset(String path) {
        Bitmap cached = images.get(path);
        if (cached != null) return cached;
        java.io.File remote = new java.io.File(path);
        if (remote.exists()) {
            Bitmap bitmap = BitmapFactory.decodeFile(path);
            if (bitmap != null) images.put(path, bitmap);
            return bitmap;
        }
        try (InputStream in = getAssets().open(path)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap != null) images.put(path, bitmap);
            return bitmap;
        } catch (Exception ignored) {
            return null;
        }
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
            Intent intent = new Intent(this, PetService.class).setAction(action);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent);
            else startService(intent);
        } catch (Exception ignored) {
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class PartCard {
        final int slot;
        final String key;
        final String name;
        final Bitmap bitmap;
        final FrameLayout view;
        final TextView check;

        PartCard(int slot, String key, String name, Bitmap bitmap, FrameLayout view, TextView check) {
            this.slot = slot;
            this.key = key;
            this.name = name;
            this.bitmap = bitmap;
            this.view = view;
            this.check = check;
        }
    }
}
