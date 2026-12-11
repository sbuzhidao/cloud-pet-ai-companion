package com.yunpet.pet;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AestheticDiaryActivity extends Activity {
    private FrameLayout root;
    private boolean onlyFavorites = false;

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
        title.setText("审美日记");
        title.setTextSize(23);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        filters.setGravity(Gravity.CENTER);
        Button all = tab("全部", !onlyFavorites);
        all.setOnClickListener(v -> { onlyFavorites = false; render(); });
        filters.addView(all, new LinearLayout.LayoutParams(0, dp(38), 1f));
        Button favorites = tab("★ 收藏", onlyFavorites);
        favorites.setOnClickListener(v -> { onlyFavorites = true; render(); });
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        flp.leftMargin = dp(8);
        filters.addView(favorites, flp);
        LinearLayout.LayoutParams ffp = new LinearLayout.LayoutParams(-1, dp(38));
        ffp.topMargin = dp(10);
        page.addView(filters, ffp);

        List<MatchStore.Item> allMatches = MatchStore.list(this);
        addMilestones(page, allMatches);

        List<MatchStore.Item> matches = onlyFavorites
                ? MatchStore.favorites(this) : MatchStore.list(this);
        if (matches.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(onlyFavorites
                    ? "还没有收藏。\n点对局右上角的星标就能收藏。"
                    : "还没有搭配记录。\n去「开始搭配」玩一局，收下后会记在这里。");
            empty.setTextSize(13);
            empty.setTextColor(0xFFB08A9A);
            empty.setGravity(Gravity.CENTER);
            empty.setLineSpacing(dp(4), 1f);
            empty.setPadding(dp(20), dp(90), dp(20), dp(90));
            page.addView(empty);
        } else {
            TextView hint = new TextView(this);
            hint.setText("共 " + matches.size() + " 局");
            hint.setTextSize(12);
            hint.setTextColor(0xFFB08A9A);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(0, dp(8), 0, dp(6));
            page.addView(hint);
            SimpleDateFormat format = new SimpleDateFormat("MM月dd日 HH:mm", Locale.CHINA);
            for (MatchStore.Item item : matches) addEntry(page, item, format);
        }
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addMilestones(LinearLayout page, List<MatchStore.Item> matches) {
        if (matches.isEmpty()) return;
        List<String> labels = new ArrayList<>();
        labels.add("第一次搭配");
        boolean won = false;
        boolean high = false;
        boolean tuanziLiked = false;
        for (MatchStore.Item item : matches) {
            if ("player".equals(item.winner)) won = true;
            if (item.playerAverage >= 0.8 || item.tuanziAverage >= 0.8) high = true;
            if ("tuanzi".equals(item.winner)) tuanziLiked = true;
        }
        if (won) labels.add("第一次赢");
        if (high) labels.add("第一次 80+");
        if (tuanziLiked) labels.add("团子第一次说非常喜欢");
        if (matches.size() >= 10) labels.add("第 10 局");
        if (matches.size() >= 30) labels.add("第 30 局");

        TextView title = new TextView(this);
        title.setText("里程碑");
        title.setTextSize(13);
        title.setTextColor(0xFF8A5A5A);
        title.setPadding(dp(2), dp(14), 0, dp(6));
        page.addView(title);

        HorizontalScrollView scroller = new HorizontalScrollView(this);
        scroller.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (String label : labels) {
            TextView chip = new TextView(this);
            chip.setText(label);
            chip.setTextSize(11);
            chip.setTextColor(0xFF8A5A5A);
            chip.setPadding(dp(10), dp(6), dp(10), dp(6));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFFF1F5);
            bg.setCornerRadius(dp(14));
            bg.setStroke(dp(1), 0x33D98C9A);
            chip.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = dp(6);
            row.addView(chip, lp);
        }
        scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
        page.addView(scroller, new LinearLayout.LayoutParams(-1, dp(36)));
    }

    private void addEntry(LinearLayout page, MatchStore.Item item, SimpleDateFormat format) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x22D98C9A);
        card.setBackground(bg);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(10);
        page.addView(card, cp);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView date = new TextView(this);
        date.setText(format.format(new Date(item.createdAt)) + " · " + item.theme);
        date.setTextSize(12);
        date.setTextColor(0xFF8A5A5A);
        header.addView(date, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView favorite = new TextView(this);
        favorite.setText(item.favorite ? "★" : "☆");
        favorite.setTextSize(22);
        favorite.setTextColor(item.favorite ? 0xFFF2C14E : 0xCC8A5A5A);
        favorite.setGravity(Gravity.CENTER);
        favorite.setOnClickListener(v -> {
            MatchStore.setFavorite(this, item.id, !item.favorite);
            render();
        });
        header.addView(favorite, new LinearLayout.LayoutParams(dp(38), dp(38)));
        card.addView(header);

        LinearLayout images = new LinearLayout(this);
        images.setOrientation(LinearLayout.HORIZONTAL);
        images.setGravity(Gravity.CENTER);
        images.addView(thumb(item, true), new LinearLayout.LayoutParams(0, dp(210), 1f));
        TextView vs = new TextView(this);
        vs.setText("VS");
        vs.setTextSize(12);
        vs.setTextColor(0xFFD99A3A);
        vs.setGravity(Gravity.CENTER);
        images.addView(vs, new LinearLayout.LayoutParams(dp(36), dp(210)));
        images.addView(thumb(item, false), new LinearLayout.LayoutParams(0, dp(210), 1f));
        card.addView(images, new LinearLayout.LayoutParams(-1, dp(220)));

        String who = "tie".equals(item.winner) ? "平局"
                : ("player".equals(item.winner) ? "你赢了" : "团子赢了");
        TextView score = new TextView(this);
        score.setText(String.format(Locale.CHINA, "你 %d 分  ·  团子 %d 分  ·  %s",
                Math.round(item.playerAverage * 100), Math.round(item.tuanziAverage * 100), who));
        score.setTextSize(13);
        score.setTextColor(0xFF5A4650);
        score.setGravity(Gravity.CENTER);
        score.setPadding(0, dp(8), 0, dp(2));
        card.addView(score);

        TextView comments = new TextView(this);
        comments.setText("你：" + item.playerComment + "\n团子：" + item.tuanziComment);
        comments.setTextSize(11);
        comments.setTextColor(0xFFB08A9A);
        comments.setLineSpacing(dp(2), 1f);
        card.addView(comments);
    }

    private LinearLayout thumb(MatchStore.Item item, boolean player) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(BitmapFactory.decodeFile(player ? item.playerPath : item.tuanziPath));
        image.setOnClickListener(v -> showAnalysis(item, player));
        box.addView(image, new LinearLayout.LayoutParams(-1, dp(188)));
        TextView text = new TextView(this);
        text.setText(player ? "你" : "团子");
        text.setTextSize(10);
        text.setTextColor(0xFF8A5A5A);
        text.setGravity(Gravity.CENTER);
        box.addView(text);
        return box;
    }

    private void showAnalysis(MatchStore.Item item, boolean player) {
        Dialog dialog = new Dialog(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));
        content.setBackgroundColor(0xFFFFF8F3);
        scroll.addView(content);

        TextView title = new TextView(this);
        title.setText((player ? "你" : "团子") + " 的四维图");
        title.setTextSize(18);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        title.setGravity(Gravity.CENTER);
        content.addView(title);

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(BitmapFactory.decodeFile(player ? item.playerPath : item.tuanziPath));
        content.addView(image, new LinearLayout.LayoutParams(-1, dp(340)));

        FourDimView chart = new FourDimView(this);
        chart.setSingleData(player ? item.playerDims : item.tuanziDims,
                player ? 0xFFD98C9A : 0xFF8FAEC9);
        content.addView(chart, new LinearLayout.LayoutParams(-1, dp(300)));

        TextView score = new TextView(this);
        score.setText("平均分 " + Math.round((player ? item.playerAverage : item.tuanziAverage) * 100));
        score.setTextSize(14);
        score.setTextColor(0xFF8A5A5A);
        score.setGravity(Gravity.CENTER);
        content.addView(score);

        TextView words = new TextView(this);
        words.setText(player ? item.playerComment : item.tuanziComment);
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

    private void preview(String path) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(0xFF000000);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(BitmapFactory.decodeFile(path));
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        CloudSync.sync(this);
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
