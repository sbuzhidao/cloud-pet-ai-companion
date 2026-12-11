package com.yunpet.pet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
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
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import org.json.JSONObject;

public class DressUpActivity extends Activity {
    private static final String[] THEMES = {"cream", "retro", "moon", "castle"};
    private static final String[] NAMES = {"奶油软萌", "复古浪漫", "清冷月白", "城堡风"};
    private static final String[] MODELS = {"桃桃", "茶茶", "月白", "紫曜"};
    private static final String[] SLOTS = {"head", "dress", "shoes", "acc"};
    private static final String[] SLOT_NAMES = {"头饰", "裙子", "鞋子", "配饰"};

    private final Random random = new Random();
    private final Map<String, Bitmap> images = new HashMap<>();
    private final List<PartCard> cards = new ArrayList<>();
    private FrameLayout root;
    private String theme;
    private final String[] selected = new String[4];
    private final String[] tuanziSelected = new String[4];
    private final float[] playerDims = new float[4];
    private final float[] tuanziDims = new float[4];
    private double playerAverage = 0;
    private double tuanziAverage = 0;
    private String playerComment = "";
    private String tuanziComment = "";
    private String winnerText = "";
    private String currentMatchId = "";
    private String currentWinner = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFFFFF8F3);
        setContentView(root);
        showHome();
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

    private void showHome() {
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
        title.setText("搭配间");
        title.setTextSize(24);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        TextView sub = new TextView(this);
        sub.setText("团子今天也在等你");
        sub.setTextSize(13);
        sub.setTextColor(0xFFB08A9A);
        sub.setGravity(Gravity.CENTER);
        page.addView(sub);

        ImageView hero = new ImageView(this);
        hero.setScaleType(ImageView.ScaleType.FIT_CENTER);
        String heroTheme = THEMES[random.nextInt(THEMES.length)];
        Bitmap heroBitmap = asset("dressup/styles/" + heroTheme + "/overall.jpg");
        if (heroBitmap != null) hero.setImageBitmap(heroBitmap);
        GradientDrawable heroBg = new GradientDrawable();
        heroBg.setColor(0xFFFFF1F5);
        heroBg.setCornerRadius(dp(24));
        hero.setBackground(heroBg);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(440));
        hp.topMargin = dp(16);
        page.addView(hero, hp);

        Button start = pill("开始搭配", 0xFFF2C14E, 0xFFFFFFFF);
        start.setOnClickListener(v -> startRound());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(50));
        sp.topMargin = dp(16);
        page.addView(start, sp);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER);
        addHomeButton(row1, "我的衣橱", () -> startActivity(new Intent(this, WardrobeActivity.class)));
        addHomeButton(row1, "团子的衣橱", () -> startActivity(new Intent(this, TuanziWardrobeActivity.class)));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, dp(48));
        rp.topMargin = dp(12);
        page.addView(row1, rp);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER);
        addHomeButton(row2, "搭配图库", () -> startActivity(new Intent(this, GalleryActivity.class)));
        addHomeButton(row2, "审美日记", () -> startActivity(new Intent(this, AestheticDiaryActivity.class)));
        LinearLayout.LayoutParams rp2 = new LinearLayout.LayoutParams(-1, dp(48));
        rp2.topMargin = dp(8);
        page.addView(row2, rp2);

        LinearLayout fitting = new LinearLayout(this);
        fitting.setOrientation(LinearLayout.VERTICAL);
        fitting.setGravity(Gravity.CENTER);
        fitting.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable fittingBg = new GradientDrawable();
        fittingBg.setColor(0xFFFFF1F5);
        fittingBg.setCornerRadius(dp(20));
        fittingBg.setStroke(dp(1), 0x55D98C9A);
        fitting.setBackground(fittingBg);
        fitting.setOnClickListener(v -> startActivity(new Intent(this, RealTryOnActivity.class)));
        TextView fittingTitle = new TextView(this);
        fittingTitle.setText("试衣间");
        fittingTitle.setTextSize(18);
        fittingTitle.setTypeface(Typeface.create("serif", Typeface.BOLD));
        fittingTitle.setTextColor(0xFF8A5A5A);
        fittingTitle.setGravity(Gravity.CENTER);
        fitting.addView(fittingTitle);
        TextView fittingSub = new TextView(this);
        fittingSub.setText("现实搭配 · 用你自己的衣服");
        fittingSub.setTextSize(11);
        fittingSub.setTextColor(0xFFB08A9A);
        fittingSub.setGravity(Gravity.CENTER);
        fitting.addView(fittingSub);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(70));
        fp.topMargin = dp(16);
        page.addView(fitting, fp);

        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addHomeButton(LinearLayout row, String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setTextColor(0xFF8A5A5A);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x33D9A7B0);
        button.setBackground(bg);
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        lp.setMargins(dp(4), 0, dp(4), 0);
        row.addView(button, lp);
    }

    private void startRound() {
        root.removeAllViews();
        cards.clear();
        theme = THEMES[random.nextInt(THEMES.length)];
        for (int i = 0; i < SLOTS.length; i++) {
            selected[i] = "";
            java.util.List<String> keys = DressupAssets.keysForSlot(i);
            tuanziSelected[i] = keys.get(random.nextInt(keys.size()));
        }
        showPick();
    }

    private void showPick() {
        root.removeAllViews();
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
        back.setOnClickListener(v -> showHome());
        top.addView(back);
        TextView title = new TextView(this);
        title.setText("抽到：" + nameOf(theme));
        title.setTextSize(20);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView model = new TextView(this);
        model.setText("纸偶模特：" + MODELS[indexOf(theme)] + " · 四类各选一件");
        model.setTextSize(12);
        model.setTextColor(0xFFB08A9A);
        model.setGravity(Gravity.CENTER);
        page.addView(model);

        ImageView preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap previewBitmap = asset("dressup/models/" + theme + ".png");
        if (previewBitmap != null) preview.setImageBitmap(previewBitmap);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(260));
        pp.topMargin = dp(10);
        page.addView(preview, pp);

        for (int slot = 0; slot < SLOTS.length; slot++) {
            TextView label = new TextView(this);
            label.setText(SLOT_NAMES[slot]);
            label.setTextSize(13);
            label.setTextColor(0xFF8A5A5A);
            label.setPadding(dp(2), dp(10), 0, dp(4));
            page.addView(label);

            HorizontalScrollView scroller = new HorizontalScrollView(this);
            scroller.setHorizontalScrollBarEnabled(false);
            LinearLayout options = new LinearLayout(this);
            options.setOrientation(LinearLayout.HORIZONTAL);
            options.setGravity(Gravity.CENTER_VERTICAL);
            for (String key : DressupAssets.keysForSlot(slot)) {
                addPartOption(options, slot, key, DressupAssets.name(key));
            }
            scroller.addView(options, new HorizontalScrollView.LayoutParams(-2, -2));
            page.addView(scroller, new LinearLayout.LayoutParams(-1, dp(190)));
        }

        Button lock = pill("锁定这套", 0xFFF2C14E, 0xFFFFFFFF);
        lock.setOnClickListener(v -> {
            for (int i = 0; i < selected.length; i++) {
                if (selected[i] == null || selected[i].isEmpty()) {
                    toast("四类各选一件才能锁定");
                    return;
                }
            }
            showReveal();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
        lp.topMargin = dp(16);
        page.addView(lock, lp);

        TextView note = new TextView(this);
        note.setText("四类各选一件 · 锁定后生成完整穿搭");
        note.setTextSize(11);
        note.setTextColor(0xFFB8A5A0);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(10), 0, 0);
        page.addView(note);

        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addPartOption(LinearLayout parent, int slot, String key, String tag) {
        Bitmap bitmap = asset(DressupAssets.path(key, slot));
        FrameLayout card = new FrameLayout(this);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (bitmap != null) image.setImageBitmap(bitmap);
        card.addView(image, new FrameLayout.LayoutParams(-1, -1));

        TextView label = new TextView(this);
        label.setText(tag);
        label.setTextSize(10);
        label.setTextColor(0xFF6B4A4A);
        label.setGravity(Gravity.CENTER);
        label.setBackgroundColor(0xCCFFF8F3);
        card.addView(label, new FrameLayout.LayoutParams(-1, dp(20), Gravity.BOTTOM));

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

        PartCard pc = new PartCard(slot, key, card, check);
        cards.add(pc);
        card.setOnClickListener(v -> {
            selected[slot] = key.equals(selected[slot]) ? "" : key;
            updateCardBorders();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(132), dp(170));
        lp.setMargins(dp(5), dp(3), dp(5), dp(3));
        parent.addView(card, lp);
        updateCardBorders();
    }

    private void updateCardBorders() {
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

    private void showReveal() {
        root.removeAllViews();
        LinearLayout loading = new LinearLayout(this);
        loading.setOrientation(LinearLayout.VERTICAL);
        loading.setGravity(Gravity.CENTER);
        loading.setBackgroundColor(0xFFFFF8F3);
        ProgressBar bar = new ProgressBar(this);
        loading.addView(bar);
        TextView text = new TextView(this);
        text.setText("正在给双方换装…");
        text.setTextSize(14);
        text.setTextColor(0xFF8A5A5A);
        text.setPadding(0, dp(16), 0, 0);
        loading.addView(text);
        root.addView(loading, new FrameLayout.LayoutParams(-1, -1));

        final String tuanziTheme = theme;
        new Thread(() -> {
            try {
                Bitmap player = generateLook(theme, selected);
                Bitmap tuanzi = generateLook(tuanziTheme, tuanziSelected);
                runOnUiThread(() -> renderReveal(player, tuanzi, tuanziTheme));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    root.removeAllViews();
                    LinearLayout error = new LinearLayout(this);
                    error.setOrientation(LinearLayout.VERTICAL);
                    error.setGravity(Gravity.CENTER);
                    error.setPadding(dp(28), dp(40), dp(28), dp(40));
                    TextView msg = new TextView(this);
                    msg.setText("这次搭配生成失败了。\n可能是网络波动，也可能是画图模型欠费了。\n记得提醒他给你充点。");
                    msg.setTextSize(14);
                    msg.setTextColor(0xFF8A5A5A);
                    msg.setGravity(Gravity.CENTER);
                    error.addView(msg);
                    Button retry = pill("再试一次", 0xFFF2C14E, 0xFFFFFFFF);
                    retry.setOnClickListener(v -> showReveal());
                    LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(dp(200), dp(46));
                    rp.topMargin = dp(18);
                    error.addView(retry, rp);
                    Button back = pill("返回搭配", 0xFFDCE7F4, 0xFF5A6F8A);
                    back.setOnClickListener(v -> startRound());
                    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(200), dp(44));
                    bp.topMargin = dp(8);
                    error.addView(back, bp);
                    root.addView(error, new FrameLayout.LayoutParams(-1, -1));
                });
            }
        }).start();
    }

    private Bitmap generateLook(String baseTheme, String[] parts) throws Exception {
        Bitmap board = buildOutfitBoard(parts);
        ByteArrayOutputStream boardBytes = new ByteArrayOutputStream();
        board.compress(Bitmap.CompressFormat.JPEG, 92, boardBytes);
        byte[] baseBytes = readAsset("dressup/models/" + baseTheme + ".png");
        JSONObject payload = new JSONObject();
        payload.put("base", "data:image/png;base64," + android.util.Base64.encodeToString(baseBytes, android.util.Base64.NO_WRAP));
        payload.put("board", "data:image/jpeg;base64," + android.util.Base64.encodeToString(boardBytes.toByteArray(), android.util.Base64.NO_WRAP));
        payload.put("theme", nameOf(baseTheme));
        org.json.JSONArray itemNames = new org.json.JSONArray();
        for (String part : parts) itemNames.put(DressupAssets.name(part));
        payload.put("items", itemNames);

        HttpURLConnection conn = (HttpURLConnection) new URL(Config.BASE + "/api/dressup/game").openConnection();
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
        return result;
    }

    private Bitmap buildOutfitBoard(String[] parts) {
        Bitmap board = Bitmap.createBitmap(1000, 1000, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(board);
        canvas.drawColor(0xFFFFFFFF);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[][] boxes = {{620, 40, 300, 300}, {240, 180, 520, 650}, {70, 680, 330, 280}, {670, 690, 300, 280}};
        for (int i = 0; i < 4; i++) {
            Bitmap original = asset(DressupAssets.path(parts[i], i));
            if (original == null) continue;
            Bitmap art = stripBlack(original);
            int[] box = boxes[i];
            float scale = Math.min((float) box[2] / art.getWidth(), (float) box[3] / art.getHeight());
            int w = Math.round(art.getWidth() * scale);
            int h = Math.round(art.getHeight() * scale);
            int x = box[0] + (box[2] - w) / 2;
            int y = box[1] + (box[3] - h) / 2;
            canvas.drawBitmap(art, null, new Rect(x, y, x + w, y + h), paint);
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

    private void shareLatest(Bitmap player, Bitmap tuanzi, JSONObject p, JSONObject t,
                              String winner, String tuanziLine) {
        new Thread(() -> {
            try {
                ByteArrayOutputStream pb = new ByteArrayOutputStream();
                ByteArrayOutputStream tb = new ByteArrayOutputStream();
                player.compress(Bitmap.CompressFormat.JPEG, 88, pb);
                tuanzi.compress(Bitmap.CompressFormat.JPEG, 88, tb);
                JSONObject data = new JSONObject();
                data.put("theme", nameOf(theme));
                data.put("winner", winner);
                data.put("playerAverage", p.optDouble("average"));
                data.put("tuanziAverage", t.optDouble("average"));
                data.put("playerComment", p.optString("comment"));
                data.put("tuanziComment", t.optString("comment"));
                data.put("tuanziLine", tuanziLine);
                data.put("playerDims", new org.json.JSONArray(p.optJSONArray("dims")));
                org.json.JSONArray pd = new org.json.JSONArray();
                pd.put(p.optDouble("theme")); pd.put(p.optDouble("color"));
                pd.put(p.optDouble("detail")); pd.put(p.optDouble("story"));
                data.put("playerDims", pd);
                org.json.JSONArray td = new org.json.JSONArray();
                td.put(t.optDouble("theme")); td.put(t.optDouble("color"));
                td.put(t.optDouble("detail")); td.put(t.optDouble("story"));
                data.put("tuanziDims", td);
                JSONObject payload = new JSONObject();
                payload.put("player", "data:image/jpeg;base64," + android.util.Base64.encodeToString(pb.toByteArray(), android.util.Base64.NO_WRAP));
                payload.put("tuanzi", "data:image/jpeg;base64," + android.util.Base64.encodeToString(tb.toByteArray(), android.util.Base64.NO_WRAP));
                payload.put("data", data);
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        Config.BASE + "/api/dressup/share").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(60000);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload.toString().getBytes("UTF-8"));
                }
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private String fetchTuanziLine(String themeKey, String winner, String playerComment,
                                   String tuanziComment, String details) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("theme", nameOf(themeKey));
            payload.put("winner", winner);
            payload.put("playerComment", playerComment);
            payload.put("tuanziComment", tuanziComment);
            payload.put("tuanziDetails", details);
            HttpURLConnection conn = (HttpURLConnection) new URL(
                    Config.BASE + "/api/dressup/tuanzi-line").openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(payload.toString().getBytes("UTF-8"));
            }
            if (conn.getResponseCode() != 200) {
                conn.disconnect();
                return "";
            }
            String body;
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int read;
                while ((read = in.read(chunk)) > 0) buffer.write(chunk, 0, read);
                body = buffer.toString("UTF-8");
            }
            conn.disconnect();
            return new JSONObject(body).optString("line");
        } catch (Exception e) {
            return "";
        }
    }

    private void renderReveal(Bitmap player, Bitmap tuanzi, String tuanziTheme) {
        root.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(16), dp(24), dp(16), dp(20));
        page.setBackgroundColor(0xFFFFF8F3);
        scroll.addView(page);

        TextView title = new TextView(this);
        title.setText("揭晓");
        title.setTextSize(24);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        page.addView(title);

        LinearLayout split = new LinearLayout(this);
        split.setOrientation(LinearLayout.HORIZONTAL);
        split.setGravity(Gravity.CENTER);
        addResultSide(split, "你", player);
        TextView vs = new TextView(this);
        vs.setText("VS");
        vs.setTextSize(18);
        vs.setTypeface(Typeface.create("serif", Typeface.BOLD));
        vs.setTextColor(0xFFD99A3A);
        split.addView(vs, new LinearLayout.LayoutParams(dp(54), dp(420)));
        addResultSide(split, "团子", tuanzi);
        page.addView(split, new LinearLayout.LayoutParams(-1, dp(450)));

        TextView note = new TextView(this);
        note.setText("正在请豆包评分…");
        note.setTextSize(13);
        note.setTextColor(0xFFB08A9A);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(10), 0, dp(4));
        page.addView(note);

        TextView judged = new TextView(this);
        judged.setTextSize(13);
        judged.setTextColor(0xFF8A5A5A);
        judged.setGravity(Gravity.CENTER);
        judged.setLineSpacing(dp(3), 1f);
        judged.setPadding(dp(6), dp(4), dp(6), dp(12));
        page.addView(judged);

        TextView voice = new TextView(this);
        voice.setTextSize(13);
        voice.setTextColor(0xFF8A5A5A);
        voice.setGravity(Gravity.CENTER);
        voice.setLineSpacing(dp(3), 1f);
        voice.setPadding(dp(10), dp(2), dp(10), dp(12));
        page.addView(voice);
        judgeLook(player, tuanzi, tuanziTheme, note, judged, voice);

        Button close = pill("收下", 0xFFF2C14E, 0xFFFFFFFF);
        close.setOnClickListener(v -> claimRewardThenHome());
        page.addView(close, new LinearLayout.LayoutParams(-1, dp(48)));
        Button again = pill("再来一局", 0xFFDCE7F4, 0xFF5A6F8A);
        again.setOnClickListener(v -> startRound());
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, dp(46));
        ap.topMargin = dp(8);
        page.addView(again, ap);

        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void claimRewardThenHome() {
        if (currentMatchId == null || currentMatchId.isEmpty()) {
            showHome();
            return;
        }
        Toast.makeText(this, "正在结算成长…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("matchId", currentMatchId);
                payload.put("winner", currentWinner);
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        Config.BASE + "/api/dressup/reward").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(30000);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload.toString().getBytes("UTF-8"));
                }
                String body;
                try (InputStream in = conn.getInputStream()) {
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] chunk = new byte[4096];
                    int read;
                    while ((read = in.read(chunk)) > 0) buffer.write(chunk, 0, read);
                    body = buffer.toString("UTF-8");
                }
                conn.disconnect();
                JSONObject data = new JSONObject(body);
                int reward = data.optInt("reward");
                String reason = data.optString("reason");
                String message;
                if (reward > 0) message = "成长 +" + reward;
                else if ("daily_cap".equals(reason)) message = "今日搭配成长已达上限 50";
                else if ("claimed".equals(reason)) message = "这一局已经结算过了";
                else message = "这局没有成长奖励";
                runOnUiThread(() -> {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    showHome();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "结算失败，稍后再试", Toast.LENGTH_SHORT).show();
                    showHome();
                });
            }
        }).start();
    }

    private void judgeLook(Bitmap player, Bitmap tuanzi, String tuanziTheme,
                           TextView note, TextView judged, TextView voice) {
        new Thread(() -> {
            try {
                ByteArrayOutputStream pb = new ByteArrayOutputStream();
                ByteArrayOutputStream tb = new ByteArrayOutputStream();
                player.compress(Bitmap.CompressFormat.JPEG, 90, pb);
                tuanzi.compress(Bitmap.CompressFormat.JPEG, 90, tb);
                JSONObject payload = new JSONObject();
                payload.put("player", "data:image/jpeg;base64," + android.util.Base64.encodeToString(pb.toByteArray(), android.util.Base64.NO_WRAP));
                payload.put("tuanzi", "data:image/jpeg;base64," + android.util.Base64.encodeToString(tb.toByteArray(), android.util.Base64.NO_WRAP));
                payload.put("theme", nameOf(theme));
                HttpURLConnection conn = (HttpURLConnection) new URL(Config.BASE + "/api/dressup/judge").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(120000);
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
                JSONObject data = new JSONObject(body);
                JSONObject p = data.getJSONObject("player");
                JSONObject t = data.getJSONObject("tuanzi");
                String winner = data.optString("winner");
                String who = "tie".equals(winner) ? "平局" : ("player".equals(winner) ? "你赢了" : "团子赢了");
                String text = String.format(Locale.CHINA,
                        "你  %d 分    vs    团子  %d 分\n%s\n\n你：%s\n团子：%s",
                        Math.round(p.optDouble("average") * 100),
                        Math.round(t.optDouble("average") * 100), who,
                        p.optString("comment"), t.optString("comment"));
                float[] pDims = new float[]{
                        (float) p.optDouble("theme"), (float) p.optDouble("color"),
                        (float) p.optDouble("detail"), (float) p.optDouble("story")};
                float[] tDims = new float[]{
                        (float) t.optDouble("theme"), (float) t.optDouble("color"),
                        (float) t.optDouble("detail"), (float) t.optDouble("story")};
                MatchStore.Item saved = MatchStore.save(this, player, tuanzi, data,
                        nameOf(theme), nameOf(tuanziTheme),
                        MODELS[indexOf(theme)], MODELS[indexOf(tuanziTheme)]);
                if (saved != null) {
                    currentMatchId = saved.id;
                    currentWinner = saved.winner;
                }
                StringBuilder details = new StringBuilder();
                for (int i = 0; i < SLOTS.length; i++) {
                    if (i > 0) details.append("、");
                    details.append(SLOT_NAMES[i]).append("：").append(nameOf(tuanziSelected[i]));
                }
                String tuanziLine = fetchTuanziLine(theme, winner, p.optString("comment"),
                        t.optString("comment"), details.toString());
                if (saved != null && !tuanziLine.isEmpty()) {
                    MatchStore.setTuanziLine(this, saved.id, tuanziLine);
                }
                final String line = tuanziLine;
                shareLatest(player, tuanzi, p, t, winner, line);
                runOnUiThread(() -> {
                    System.arraycopy(pDims, 0, playerDims, 0, 4);
                    System.arraycopy(tDims, 0, tuanziDims, 0, 4);
                    playerAverage = p.optDouble("average");
                    tuanziAverage = t.optDouble("average");
                    playerComment = p.optString("comment");
                    tuanziComment = t.optString("comment");
                    winnerText = who;
                    note.setText("豆包评分 · 满分 100");
                    judged.setText(text + "\n\n点击上方任意一张图查看四维图");
                    voice.setText(line.isEmpty() ? "" : "团子说：" + line);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    note.setText("豆包评分失败，可再试一次");
                    judged.setText("");
                });
            }
        }).start();
    }

    private void showLookDetail(String label, Bitmap bitmap, boolean isPlayer) {
        Dialog dialog = new Dialog(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));
        content.setBackgroundColor(0xFFFFF8F3);
        scroll.addView(content);

        TextView title = new TextView(this);
        title.setText(label + " 的四维图");
        title.setTextSize(18);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        title.setGravity(Gravity.CENTER);
        content.addView(title);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(bitmap);
        content.addView(image, new LinearLayout.LayoutParams(-1, dp(360)));

        FourDimView chart = new FourDimView(this);
        chart.setSingleData(isPlayer ? playerDims : tuanziDims,
                isPlayer ? 0xFFD98C9A : 0xFF8FAEC9);
        content.addView(chart, new LinearLayout.LayoutParams(-1, dp(300)));

        double avg = isPlayer ? playerAverage : tuanziAverage;
        String comment = isPlayer ? playerComment : tuanziComment;
        TextView score = new TextView(this);
        score.setText(avg <= 0 ? "评分中…" : "平均分 " + Math.round(avg * 100));
        score.setTextSize(14);
        score.setTextColor(0xFF8A5A5A);
        score.setGravity(Gravity.CENTER);
        content.addView(score);

        TextView words = new TextView(this);
        words.setText(comment);
        words.setTextSize(13);
        words.setTextColor(0xFFB08A9A);
        words.setGravity(Gravity.CENTER);
        words.setPadding(dp(8), dp(6), dp(8), dp(12));
        content.addView(words);

        Button close = pill("关闭", 0xFFF2C14E, 0xFFFFFFFF);
        close.setOnClickListener(v -> dialog.dismiss());
        content.addView(close, new LinearLayout.LayoutParams(-1, dp(46)));
        dialog.setContentView(scroll);
        dialog.show();
    }

    private void addResultSide(LinearLayout parent, String label, Bitmap bitmap) {
        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setGravity(Gravity.CENTER);
        TextView title = new TextView(this);
        title.setText(label);
        title.setTextSize(14);
        title.setTextColor(0xFF8A5A5A);
        side.addView(title);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(bitmap);
        image.setOnClickListener(v -> showLookDetail(label, bitmap, "你".equals(label)));
        side.addView(image, new LinearLayout.LayoutParams(dp(300), dp(400)));
        parent.addView(side, new LinearLayout.LayoutParams(0, dp(440), 1f));
    }

    private Bitmap makeBoard(String[] themes) {
        int size = 600;
        Bitmap board = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(board);
        canvas.drawColor(0xFFFFF8F3);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < 4; i++) {
            Bitmap bitmap = asset(DressupAssets.path(themes[i], i));
            if (bitmap == null) continue;
            int left = (i % 2) * size / 2;
            int top = (i / 2) * size / 2;
            Rect dst = new Rect(left + 6, top + 6, left + size / 2 - 6, top + size / 2 - 6);
            canvas.drawBitmap(bitmap, null, dst, paint);
        }
        return board;
    }

    private String nameOf(String key) {
        return DressupAssets.name(key);
    }

    private int indexOf(String key) {
        for (int i = 0; i < THEMES.length; i++) if (THEMES[i].equals(key)) return i;
        return 0;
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

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class PartCard {
        final int slot;
        final String key;
        final FrameLayout view;
        final TextView check;

        PartCard(int slot, String key, FrameLayout view, TextView check) {
            this.slot = slot;
            this.key = key;
            this.view = view;
            this.check = check;
        }
    }
}
