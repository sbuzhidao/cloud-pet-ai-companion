package com.yunpet.pet;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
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
import java.util.HashMap;
import java.util.Map;

public class GachaActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, Bitmap> images = new HashMap<>();
    private FrameLayout root;
    private ImageView home;
    private TextView growthLine;
    private Button singleButton;
    private Button tenButton;
    private ImageView transitionVeil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFFFFF8F3);

        home = new ImageView(this);
        home.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap homeBitmap = asset("gacha/home.png");
        if (homeBitmap != null) home.setImageBitmap(homeBitmap);
        root.addView(home, new FrameLayout.LayoutParams(-1, -1));

        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(30);
        back.setTextColor(0xFF8A5A5A);
        back.setGravity(Gravity.CENTER);
        back.setPadding(dp(10), dp(4), dp(10), dp(4));
        FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(dp(50), dp(50),
                Gravity.TOP | Gravity.START);
        backParams.leftMargin = dp(12);
        backParams.topMargin = dp(16);
        back.setOnClickListener(v -> finish());
        root.addView(back, backParams);

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setGravity(Gravity.CENTER_HORIZONTAL);
        bottom.setPadding(dp(22), dp(14), dp(22), dp(18));
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(0xF7FFF8F3);
        panel.setCornerRadius(dp(26));
        bottom.setBackground(panel);

        TextView title = new TextView(this);
        title.setText("团子的礼物台");
        title.setTextSize(22);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        title.setGravity(Gravity.CENTER);
        bottom.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("团子去礼物堆里挑一件，挑到什么都给你。");
        subtitle.setTextSize(12);
        subtitle.setTextColor(0xFF9E6B7D);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(4), 0, dp(8));
        bottom.addView(subtitle);

        growthLine = new TextView(this);
        growthLine.setText("成长度 0");
        growthLine.setTextSize(12);
        growthLine.setTextColor(0xFFB08A9A);
        growthLine.setGravity(Gravity.CENTER);
        growthLine.setPadding(0, 0, 0, dp(10));
        bottom.addView(growthLine);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);
        singleButton = pill("单抽 · 20", 0xFFF2C14E, Color.WHITE);
        singleButton.setOnClickListener(v -> draw(1));
        buttons.addView(singleButton, new LinearLayout.LayoutParams(0, dp(48), 1f));
        tenButton = pill("十连 · 180", 0xFFDCE7F4, 0xFF5A6F8A);
        tenButton.setOnClickListener(v -> draw(10));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        tp.leftMargin = dp(10);
        buttons.addView(tenButton, tp);
        bottom.addView(buttons, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(-1, -2,
                Gravity.BOTTOM);
        panelParams.leftMargin = dp(14);
        panelParams.rightMargin = dp(14);
        panelParams.bottomMargin = dp(18);
        root.addView(bottom, panelParams);

        setContentView(root);
        loadGrowth();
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

    private void loadGrowth() {
        new Thread(() -> {
            try {
                JSONObject data = getJson("/api/giftwall");
                final int growth = data.optInt("growth", 0);
                final int pityLeft = data.optInt("pityLeft", 100);
                runOnUiThread(() -> growthLine.setText("成长度 " + growth + " · 还差 " + pityLeft + " 抽必出 UR"));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void draw(int count) {
        singleButton.setEnabled(false);
        tenButton.setEnabled(false);
        showTransition(() -> requestDraw(count));
    }

    private void showTransition(Runnable after) {
        transitionVeil = new ImageView(this);
        transitionVeil.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap bitmap = asset("gacha/transition.png");
        if (bitmap != null) transitionVeil.setImageBitmap(bitmap);
        transitionVeil.setAlpha(0f);
        transitionVeil.setScaleX(1.02f);
        transitionVeil.setScaleY(1.02f);
        root.addView(transitionVeil, new FrameLayout.LayoutParams(-1, -1));
        transitionVeil.animate().alpha(1f).scaleX(1.06f).scaleY(1.06f)
                .setDuration(650L).start();
        handler.postDelayed(after, 950L);
    }

    private void requestDraw(int count) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("count", count);
                JSONObject data = postJson("/api/gacha/draw", body.toString());
                JSONArray results = data.optJSONArray("results");
                final int growth = data.optInt("growth", 0);
                runOnUiThread(() -> {
                    singleButton.setEnabled(true);
                    tenButton.setEnabled(true);
                    growthLine.setText("成长度 " + growth);
                    showResults(results);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    singleButton.setEnabled(true);
                    tenButton.setEnabled(true);
                    if (transitionVeil != null) {
                        root.removeView(transitionVeil);
                        transitionVeil = null;
                    }
                    Toast.makeText(this, "成长度不够，或者网络没连上", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showResults(JSONArray results) {
        if (results == null || results.length() == 0) return;
        boolean single = results.length() == 1;
        String topRarity = "N";
        int newCount = 0;
        int duplicateCount = 0;
        int totalReward = 0;
        for (int i = 0; i < results.length(); i++) {
            JSONObject row = results.optJSONObject(i);
            if (row == null) continue;
            JSONObject item = row.optJSONObject("item");
            if (item != null) topRarity = higher(topRarity, item.optString("rarity", "N"));
            if (row.optBoolean("first", false)) newCount++;
            else {
                duplicateCount++;
                totalReward += row.optInt("reward", 0);
            }
        }

        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(0xFFFFF8F3);
        overlay.setAlpha(0f);
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        overlay.animate().alpha(1f).setDuration(520L).start();
        handler.postDelayed(() -> {
            if (transitionVeil != null) {
                root.removeView(transitionVeil);
                transitionVeil = null;
            }
        }, 620L);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(16), dp(28), dp(16), dp(16));

        ImageView tuanzi = new ImageView(this);
        Bitmap tuanziBitmap = asset("adult.png");
        if (tuanziBitmap != null) tuanzi.setImageBitmap(tuanziBitmap);
        tuanzi.setScaleType(ImageView.ScaleType.FIT_CENTER);
        page.addView(tuanzi, new LinearLayout.LayoutParams(dp(82), dp(82)));

        TextView title = new TextView(this);
        title.setText(single ? "团子把礼物递给你" : "团子把十件礼物递给你");
        title.setTextSize(single ? 21 : 20);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(2), 0, dp(2));
        page.addView(title);

        TextView summary = new TextView(this);
        summary.setText(single
                ? "卡背朝上，点一下翻开"
                : newCount + " 新 · " + duplicateCount + " 重复 · 成长度 +" + totalReward);
        summary.setTextSize(12);
        summary.setTextColor(0xFF9E6B7D);
        summary.setGravity(Gravity.CENTER);
        summary.setPadding(0, dp(2), 0, dp(6));
        page.addView(summary);

        FrameLayout stage = new FrameLayout(this);
        page.addView(stage, new LinearLayout.LayoutParams(-1, 0, 1f));

        int base = rarityColor(topRarity);
        GradientDrawable glow = new GradientDrawable();
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setColors(new int[]{
                (base & 0x00FFFFFF) | 0x33000000,
                (base & 0x00FFFFFF) | 0x12000000,
                0x00FFF8F3
        });
        glow.setGradientRadius(dp(single ? 210 : 330));
        View glowView = new View(this);
        glowView.setBackground(glow);
        int glowSize = single ? dp(380) : dp(620);
        FrameLayout.LayoutParams glowParams = new FrameLayout.LayoutParams(glowSize, glowSize,
                Gravity.CENTER);
        stage.addView(glowView, glowParams);
        addAmbient(stage, base);
        addSheen(stage);

        final java.util.ArrayList<FrameLayout> holders = new java.util.ArrayList<>();
        final java.util.ArrayList<JSONObject> rows = new java.util.ArrayList<>();
        final int[] rarePending = {0};

        if (single) {
            JSONObject row = results.optJSONObject(0);
            FrameLayout holder = makeBackCard(row, true, overlay, null);
            FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(dp(300), dp(300),
                    Gravity.CENTER);
            stage.addView(holder, cp);
            holders.add(holder);
            rows.add(row);

            TextView info = new TextView(this);
            info.setText("点一下卡背，翻开看看");
            info.setTextSize(12);
            info.setTextColor(0xFFB08A9A);
            info.setGravity(Gravity.CENTER);
            info.setPadding(0, dp(2), 0, dp(4));
            page.addView(info);
            holder.setOnClickListener(v -> {
                if ("face".equals(holder.getTag())) return;
                revealCard(holder, row, true, overlay, () -> {
                    JSONObject item = row == null ? null : row.optJSONObject("item");
                    String series = item == null ? "" : item.optString("series", "");
                    info.setText(series + (row != null && row.optBoolean("first", false)
                            ? "" : " · 重复 +" + (row == null ? 0 : row.optInt("reward", 0)) + " 成长度"));
                });
            });
        } else {
            LinearLayout grid = new LinearLayout(this);
            grid.setOrientation(LinearLayout.VERTICAL);
            grid.setGravity(Gravity.CENTER_HORIZONTAL);
            int screen = getResources().getDisplayMetrics().widthPixels;
            int side = Math.max(dp(86), (screen - dp(32) - dp(24)) / 3);
            LinearLayout rowView = null;
            for (int i = 0; i < results.length(); i++) {
                if (i % 3 == 0) {
                    rowView = new LinearLayout(this);
                    rowView.setOrientation(LinearLayout.HORIZONTAL);
                    rowView.setGravity(Gravity.CENTER);
                    grid.addView(rowView, new LinearLayout.LayoutParams(-1, -2));
                }
                JSONObject row = results.optJSONObject(i);
                final boolean rare = isRare(row);
                if (rare) rarePending[0]++;
                final FrameLayout holder = makeBackCard(row, false, overlay, null);
                if (rare) {
                    ValueAnimator pulse = ValueAnimator.ofFloat(1f, 1.035f);
                    pulse.setDuration(700L);
                    pulse.setRepeatCount(ValueAnimator.INFINITE);
                    pulse.setRepeatMode(ValueAnimator.REVERSE);
                    pulse.addUpdateListener(a -> {
                        float v = (float) a.getAnimatedValue();
                        holder.setScaleX(v);
                        holder.setScaleY(v);
                    });
                    pulse.start();
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(side, side);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                if (rowView != null) rowView.addView(holder, lp);
                holders.add(holder);
                rows.add(row);
            }
            FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER);
            stage.addView(grid, gp);

            // Auto-flip the ordinary cards; leave SSR/UR face-down for the player.
            int index = 0;
            for (int i = 0; i < holders.size(); i++) {
                JSONObject row = rows.get(i);
                if (isRare(row)) continue;
                final FrameLayout holder = holders.get(i);
                handler.postDelayed(() -> {
                    if (holder.getParent() != null) revealCard(holder, row, false, overlay, null);
                }, 2050L + index * 120L);
                index++;
            }
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);

        Button primary = pill("收下", 0xFFF2C14E, Color.WHITE);
        Button secondary = pill(single ? "再抽一次" : "再来十连", 0xFFDCE7F4, 0xFF5A6F8A);
        final boolean needManual = !single && rarePending[0] > 0;
        if (needManual) {
            primary.setText("全部翻开");
            primary.setOnClickListener(v -> {
                for (int i = 0; i < holders.size(); i++) {
                    FrameLayout holder = holders.get(i);
                    if (!"face".equals(holder.getTag())) {
                        holder.animate().cancel();
                        revealCard(holder, rows.get(i), false, overlay, null);
                    }
                }
                primary.setText("收下");
                primary.setOnClickListener(x -> {
                    root.removeView(overlay);
                    loadGrowth();
                });
            });
        } else {
            primary.setOnClickListener(v -> {
                root.removeView(overlay);
                loadGrowth();
            });
        }
        actions.addView(primary, new LinearLayout.LayoutParams(0, dp(46), 1f));
        final int count = results.length();
        secondary.setOnClickListener(v -> {
            root.removeView(overlay);
            draw(count);
        });
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, dp(46), 1f);
        ap.leftMargin = dp(10);
        actions.addView(secondary, ap);
        page.addView(actions, new LinearLayout.LayoutParams(-1, -2));

        overlay.addView(page, new FrameLayout.LayoutParams(-1, -1));
        page.setAlpha(0f);

        ImageView confetti = new ImageView(this);
        Bitmap confettiBitmap = asset("gacha/confetti_dark.png");
        if (confettiBitmap != null) confetti.setImageBitmap(confettiBitmap);
        confetti.setScaleType(ImageView.ScaleType.CENTER_CROP);
        confetti.setAlpha(0f);
        confetti.setScaleX(1.05f);
        confetti.setScaleY(1.05f);
        overlay.addView(confetti, new FrameLayout.LayoutParams(-1, -1));

        float burstAlpha = "UR".equals(topRarity) ? 1f
                : "SSR".equals(topRarity) ? 0.96f
                : "SR".equals(topRarity) ? 0.86f : 0.72f;
        int hold = "UR".equals(topRarity) ? 1000
                : "SSR".equals(topRarity) ? 780
                : "SR".equals(topRarity) ? 520 : 340;
        confetti.animate().alpha(burstAlpha).scaleX(1f).scaleY(1f)
                .setDuration(260L).start();
        handler.postDelayed(() -> confetti.animate().alpha(0f)
                .setDuration(430L).withEndAction(() -> {
                    overlay.removeView(confetti);
                    page.animate().alpha(1f).setDuration(420L).start();
                }).start(), 260L + hold);
    }

    private FrameLayout makeBackCard(JSONObject row, boolean large, FrameLayout overlay, Runnable after) {
        FrameLayout holder = new FrameLayout(this);
        holder.setTag("back");
        ImageView back = new ImageView(this);
        Bitmap bitmap = asset("gacha/card_back.png");
        if (bitmap != null) back.setImageBitmap(bitmap);
        back.setScaleType(ImageView.ScaleType.CENTER_CROP);
        holder.addView(back, new FrameLayout.LayoutParams(-1, -1));
        holder.setOnClickListener(v -> {
            if ("face".equals(holder.getTag())) return;
            revealCard(holder, row, large, overlay, after);
        });
        return holder;
    }

    private void revealCard(FrameLayout holder, JSONObject row, boolean large,
                            FrameLayout overlay, Runnable after) {
        if (holder == null || "face".equals(holder.getTag())) return;
        holder.setTag("face");
        holder.animate().cancel();
        holder.setScaleX(1f);
        holder.setScaleY(1f);
        final boolean rare = isRare(row);
        holder.animate().rotationY(90f).setDuration(150L).withEndAction(() -> {
            holder.removeAllViews();
            holder.addView(makeFaceCard(row, large), new FrameLayout.LayoutParams(-1, -1));
            holder.setRotationY(-90f);
            holder.animate().rotationY(0f).setDuration(190L).withEndAction(() -> {
                if (rare) flashRarity(overlay, row);
                if (after != null) after.run();
            }).start();
        }).start();
    }

    private void flashRarity(FrameLayout overlay, JSONObject row) {
        JSONObject item = row == null ? null : row.optJSONObject("item");
        String rarity = item == null ? "N" : item.optString("rarity", "N");
        if (!isRare(row)) return;

        View tint = new View(this);
        GradientDrawable tintBg = new GradientDrawable();
        tintBg.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        int c = rarityColor(rarity);
        tintBg.setColors(new int[]{
                (c & 0x00FFFFFF) | 0x33000000,
                0x00FFF8F3
        });
        tintBg.setGradientRadius(dp(520));
        tint.setBackground(tintBg);
        tint.setAlpha(0f);
        overlay.addView(tint, new FrameLayout.LayoutParams(-1, -1));
        tint.animate().alpha(1f).setDuration(320L).withEndAction(() ->
                tint.animate().alpha(0f).setDuration(700L).withEndAction(() ->
                        overlay.removeView(tint)).start()).start();

        ImageView burst = new ImageView(this);
        Bitmap bitmap = asset("gacha/fx_" + rarity + ".png");
        if (bitmap != null) burst.setImageBitmap(bitmap);
        burst.setScaleType(ImageView.ScaleType.CENTER_CROP);
        burst.setAlpha(0f);
        burst.setScaleX(0.92f);
        burst.setScaleY(0.92f);
        burst.setClickable(false);
        overlay.addView(burst, new FrameLayout.LayoutParams(-1, -1));
        burst.animate().alpha(0.78f).scaleX(1.08f).scaleY(1.08f)
                .setDuration(380L).withEndAction(() ->
                handler.postDelayed(() -> burst.animate().alpha(0f)
                        .setDuration(700L).withEndAction(() ->
                                overlay.removeView(burst)).start(), 850L));
    }

    private void addAmbient(FrameLayout stage, int color) {
        int dots = 24;
        for (int i = 0; i < dots; i++) {
            View dot = new View(this);
            int size = dp(3 + (i % 5));
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor((color & 0x00FFFFFF) | 0x99000000);
            dot.setBackground(bg);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.leftMargin = (int) (Math.random() * Math.max(1, getResources().getDisplayMetrics().widthPixels - size));
            lp.topMargin = (int) (Math.random() * Math.max(1, getResources().getDisplayMetrics().heightPixels - size));
            stage.addView(dot, lp);
            ValueAnimator drift = ValueAnimator.ofFloat(0f, 1f);
            drift.setDuration(2600L + (i % 5) * 300L);
            drift.setStartDelay((i % 6) * 220L);
            drift.setRepeatCount(ValueAnimator.INFINITE);
            drift.addUpdateListener(a -> {
                float t = (float) a.getAnimatedValue();
                dot.setAlpha(0.18f + 0.30f * (float) Math.sin(t * Math.PI));
                dot.setTranslationY(-dp(26) * t);
                dot.setTranslationX((float) Math.sin(t * Math.PI * 2) * dp(8));
            });
            drift.start();
        }
    }

    private void addSheen(FrameLayout stage) {
        View sheen = new View(this);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0x00FFFFFF, 0x44FFFFFF, 0x00FFFFFF});
        sheen.setBackground(bg);
        sheen.setRotation(-16f);
        sheen.setAlpha(0.30f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(80), dp(700));
        stage.addView(sheen, lp);
        ValueAnimator slide = ValueAnimator.ofFloat(-dp(220), dp(620));
        slide.setDuration(2600L);
        slide.setRepeatCount(ValueAnimator.INFINITE);
        slide.setStartDelay(500L);
        slide.addUpdateListener(a -> sheen.setTranslationX((float) a.getAnimatedValue()));
        slide.start();
    }

    private boolean isRare(JSONObject row) {
        JSONObject item = row == null ? null : row.optJSONObject("item");
        String rarity = item == null ? "N" : item.optString("rarity", "N");
        return "SSR".equals(rarity) || "UR".equals(rarity);
    }

    private View makeFaceCard(JSONObject result, boolean large) {
        JSONObject item = result == null ? null : result.optJSONObject("item");
        String name = item == null ? "" : item.optString("name", "");
        String rarity = item == null ? "N" : item.optString("rarity", "N");
        String imagePath = item == null ? "" : item.optString("image", "");
        boolean first = result != null && result.optBoolean("first", false);

        FrameLayout card = new FrameLayout(this);
        Bitmap bitmap = imagePath.isEmpty() ? null : asset(imagePath);
        if (bitmap != null) {
            ImageView art = new ImageView(this);
            art.setScaleType(ImageView.ScaleType.CENTER_CROP);
            art.setImageBitmap(bitmap);
            card.addView(art, new FrameLayout.LayoutParams(-1, -1));
        } else {
            card.setBackgroundColor(0xFFFFFDFB);
        }

        TextView badge = new TextView(this);
        badge.setText(rarity);
        badge.setTextSize(large ? 12 : 9);
        badge.setTextColor(rarityColor(rarity));
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE6FFF8F3);
        bg.setCornerRadius(dp(9));
        bg.setStroke(dp(1), rarityColor(rarity));
        badge.setBackground(bg);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        bp.topMargin = dp(large ? 12 : 6);
        card.addView(badge, bp);

        TextView nameView = new TextView(this);
        nameView.setText(name);
        nameView.setTextSize(large ? 15 : 9);
        nameView.setTextColor(0xFF4F3E3B);
        nameView.setGravity(Gravity.CENTER);
        nameView.setMaxLines(1);
        nameView.setPadding(dp(6), dp(2), dp(6), dp(2));
        GradientDrawable nbg = new GradientDrawable();
        nbg.setColor(0xE6FFF8F3);
        nbg.setCornerRadius(dp(9));
        nameView.setBackground(nbg);
        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(-1, -2,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        np.bottomMargin = dp(large ? 12 : 6);
        np.leftMargin = dp(large ? 18 : 6);
        np.rightMargin = dp(large ? 18 : 6);
        card.addView(nameView, np);

        if (!first && result != null && result.optInt("reward", 0) > 0) {
            TextView extra = new TextView(this);
            extra.setText("+" + result.optInt("reward", 0));
            extra.setTextSize(large ? 11 : 8);
            extra.setTextColor(0xFFD99A3A);
            extra.setGravity(Gravity.END | Gravity.TOP);
            extra.setPadding(0, dp(8), dp(8), 0);
            card.addView(extra, new FrameLayout.LayoutParams(-1, -1));
        }
        return card;
    }

    private class RibbonView extends View {
        private final String rarity;
        private final int count;
        private final int[] colors;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float progress = 0f;
        private Runnable onEnd;

        RibbonView(android.content.Context context, String rarity) {
            super(context);
            this.rarity = rarity;
            if ("UR".equals(rarity)) {
                count = 24;
                colors = new int[]{0xFFFF8FCB, 0xFFB58CFF, 0xFF6FD8FF, 0xFFFFC65C, 0xFFFFF1F8};
            } else if ("SSR".equals(rarity)) {
                count = 16;
                colors = new int[]{0xFFFFC44D, 0xFFFFE29A, 0xFFE2A53A, 0xFFFFF4D6};
            } else if ("SR".equals(rarity)) {
                count = 10;
                colors = new int[]{0xFFB58CFF, 0xFF7FCBFF, 0xFFE0C8FF, 0xFFFFE8F4};
            } else if ("R".equals(rarity)) {
                count = 6;
                colors = new int[]{0xFF72B7E8, 0xFFFF9FC4, 0xFFC8E8FF};
            } else {
                count = 3;
                colors = new int[]{0xFFE0A94E, 0xFFE8A7BD, 0xFF9BC8E8};
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setOnEnd(Runnable onEnd) {
            this.onEnd = onEnd;
        }

        void start() {
            ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(1050L + count * 22L);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(a -> {
                progress = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    animate().alpha(0f).setDuration(320L).withEndAction(() -> {
                        if (onEnd != null) onEnd.run();
                    }).start();
                }
            });
            animator.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            if (cx <= 0 || cy <= 0) return;
            float maxR = Math.max(getWidth(), getHeight()) * 0.62f;
            for (int i = 0; i < count; i++) {
                float angle = (float) (i * Math.PI * 2 / count + 0.18);
                float startR = maxR * (0.93f - 0.07f * (i % 3));
                float endR = Math.min(getWidth(), getHeight()) * 0.10f;
                float r = startR + (endR - startR) * progress;
                float x = cx + (float) Math.cos(angle) * r;
                float y = cy + (float) Math.sin(angle) * r;
                float tailR = r + maxR * 0.30f;
                float tx = cx + (float) Math.cos(angle) * tailR;
                float ty = cy + (float) Math.sin(angle) * tailR;
                float bend = maxR * 0.05f * (i % 2 == 0 ? 1f : -1f);
                float mx = (tx + x) / 2f + (float) Math.cos(angle + Math.PI / 2f) * bend;
                float my = (ty + y) / 2f + (float) Math.sin(angle + Math.PI / 2f) * bend;
                int color = colors[i % colors.length];
                int alpha = (int) (230 * (1f - Math.max(0f, progress - 0.78f) / 0.22f));
                int c = (color & 0x00FFFFFF) | (Math.max(0, alpha) << 24);
                Path path = new Path();
                path.moveTo(tx, ty);
                path.quadTo(mx, my, x, y);
                Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
                glow.setStyle(Paint.Style.STROKE);
                glow.setStrokeCap(Paint.Cap.ROUND);
                glow.setStrokeWidth(dp(7 + (i % 3)));
                glow.setColor((c & 0x00FFFFFF) | 0x55000000);
                canvas.drawPath(path, glow);
                paint.setStrokeWidth(dp(3 + (i % 3)));
                paint.setShader(new LinearGradient(tx, ty, x, y, c, 0x00FFFFFF, Shader.TileMode.CLAMP));
                canvas.drawPath(path, paint);
                if (progress > 0.2f) {
                    Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
                    head.setStyle(Paint.Style.FILL);
                    head.setShader(new RadialGradient(x, y, dp(7), c, 0x00FFFFFF, Shader.TileMode.CLAMP));
                    canvas.drawCircle(x, y, dp(7), head);
                }
            }
            if (progress > 0.55f) {
                float a = (progress - 0.55f) / 0.45f;
                Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
                glow.setStyle(Paint.Style.FILL);
                glow.setShader(new RadialGradient(cx, cy, dp(110),
                        new int[]{((int) (120 * a) << 24) | 0x00FFFFFF, 0x00FFFFFF},
                        null, Shader.TileMode.CLAMP));
                canvas.drawCircle(cx, cy, dp(110), glow);
            }
        }
    }

    private String higher(String a, String b) {
        String[] order = {"N", "R", "SR", "SSR", "UR"};
        int ia = 0, ib = 0;
        for (int i = 0; i < order.length; i++) {
            if (order[i].equals(a)) ia = i;
            if (order[i].equals(b)) ib = i;
        }
        return ib > ia ? b : a;
    }

    private int rarityColor(String rarity) {
        if ("UR".equals(rarity)) return 0xFFC56FAE;
        if ("SSR".equals(rarity)) return 0xFFC89A3C;
        if ("SR".equals(rarity)) return 0xFF9B7BD0;
        if ("R".equals(rarity)) return 0xFF5F93C0;
        return 0xFF7FA36B;
    }

    private Bitmap asset(String path) {
        Bitmap cached = images.get(path);
        if (cached != null) return cached;
        try (InputStream in = getAssets().open(path)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap != null) images.put(path, bitmap);
            return bitmap;
        } catch (Exception ignored) {
            return null;
        }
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
