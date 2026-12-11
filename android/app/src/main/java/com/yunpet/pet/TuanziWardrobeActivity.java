package com.yunpet.pet;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public class TuanziWardrobeActivity extends Activity {
    private FrameLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFFFFF8F3);
        setContentView(root);
        render();
    }

    private void render() {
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
        back.setOnClickListener(v -> finish());
        top.addView(back);
        TextView title = new TextView(this);
        title.setText("团子的衣橱");
        title.setTextSize(23);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        List<MatchStore.Item> matches = MatchStore.list(this);
        if (matches.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("团子还没有搭配成品。\n去搭配间和她比一局吧。");
            empty.setTextSize(13);
            empty.setTextColor(0xFFB08A9A);
            empty.setGravity(Gravity.CENTER);
            empty.setLineSpacing(dp(4), 1f);
            empty.setPadding(dp(20), dp(100), dp(20), dp(100));
            page.addView(empty);
        } else {
            TextView hint = new TextView(this);
            hint.setText("团子的搭配 · " + matches.size());
            hint.setTextSize(13);
            hint.setTextColor(0xFF8A5A5A);
            hint.setPadding(dp(2), dp(14), 0, dp(6));
            page.addView(hint);
            addGrid(page, matches);
        }
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addGrid(LinearLayout page, List<MatchStore.Item> items) {
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
                rp.topMargin = dp(6);
                page.addView(row, rp);
            }
            MatchStore.Item item = items.get(i);
            FrameLayout card = new FrameLayout(this);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFFFFFF);
            bg.setCornerRadius(dp(16));
            bg.setStroke(dp(1), 0x22D98C9A);
            card.setBackground(bg);
            card.setPadding(dp(4), dp(4), dp(4), dp(4));

            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageBitmap(BitmapFactory.decodeFile(item.tuanziPath));
            card.addView(image, new FrameLayout.LayoutParams(-1, -1));

            TextView score = new TextView(this);
            score.setText(Math.round(item.tuanziAverage * 100) + " 分");
            score.setTextSize(10);
            score.setTextColor(0xFF8A5A5A);
            score.setGravity(Gravity.CENTER);
            score.setBackgroundColor(0xCCFFF8F3);
            card.addView(score, new FrameLayout.LayoutParams(-1, dp(20), Gravity.BOTTOM));

            TextView favorite = new TextView(this);
            favorite.setText(item.favorite ? "★" : "☆");
            favorite.setTextSize(22);
            favorite.setTextColor(item.favorite ? 0xFFF2C14E : 0xCC8A5A5A);
            favorite.setGravity(Gravity.CENTER);
            favorite.setOnClickListener(v -> {
                MatchStore.setFavorite(this, item.id, !item.favorite);
                render();
            });
            FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(dp(30), dp(30),
                    Gravity.TOP | Gravity.END);
            fp.topMargin = dp(4);
            fp.rightMargin = dp(4);
            card.addView(favorite, fp);

            card.setOnClickListener(v -> preview(item));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(230), 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            row.addView(card, lp);
        }
        if (items.size() % 2 == 1 && row != null) {
            FrameLayout spacer = new FrameLayout(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(230), 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            row.addView(spacer, lp);
        }
    }

    private void preview(MatchStore.Item item) {
        Dialog dialog = new Dialog(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));
        content.setBackgroundColor(0xFFFFF8F3);
        scroll.addView(content);

        TextView title = new TextView(this);
        title.setText("团子的搭配");
        title.setTextSize(18);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        title.setGravity(Gravity.CENTER);
        content.addView(title);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(BitmapFactory.decodeFile(item.tuanziPath));
        content.addView(image, new LinearLayout.LayoutParams(-1, dp(340)));

        FourDimView chart = new FourDimView(this);
        chart.setSingleData(item.tuanziDims, 0xFF8FAEC9);
        content.addView(chart, new LinearLayout.LayoutParams(-1, dp(300)));

        TextView score = new TextView(this);
        score.setText("平均分 " + Math.round(item.tuanziAverage * 100));
        score.setTextSize(14);
        score.setTextColor(0xFF8A5A5A);
        score.setGravity(Gravity.CENTER);
        content.addView(score);

        TextView words = new TextView(this);
        StringBuilder text = new StringBuilder();
        if (item.tuanziLine != null && !item.tuanziLine.isEmpty()) {
            text.append("团子说：").append(item.tuanziLine);
        } else {
            if ("tuanzi".equals(item.winner)) text.append("这套我非常喜欢\n");
            if (item.tuanziComment != null && !item.tuanziComment.isEmpty()) text.append(item.tuanziComment);
        }
        words.setText(text.toString());
        words.setTextSize(13);
        words.setTextColor(0xFFB08A9A);
        words.setGravity(Gravity.CENTER);
        words.setPadding(dp(8), dp(6), dp(8), dp(12));
        content.addView(words);

        TextView close = new TextView(this);
        close.setText("关闭");
        close.setTextSize(13);
        close.setTextColor(0xFFFFFFFF);
        close.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFF2C14E);
        bg.setCornerRadius(dp(22));
        close.setBackground(bg);
        close.setOnClickListener(v -> dialog.dismiss());
        content.addView(close, new LinearLayout.LayoutParams(-1, dp(46)));
        dialog.setContentView(scroll);
        dialog.show();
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

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
