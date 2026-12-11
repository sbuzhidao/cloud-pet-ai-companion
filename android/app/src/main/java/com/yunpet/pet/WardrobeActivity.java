package com.yunpet.pet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class WardrobeActivity extends Activity {
    private FrameLayout root;
    private String tab = "game";
    private boolean selecting = false;
    private final Set<String> selected = new HashSet<>();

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
        root.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(18), dp(16), selecting ? dp(90) : dp(24));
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
        title.setText("我的衣橱");
        title.setTextSize(23);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setGravity(Gravity.CENTER);
        Button game = tab("游戏衣橱", "game".equals(tab));
        game.setOnClickListener(v -> {
            tab = "game";
            selecting = false;
            selected.clear();
            render();
        });
        tabs.addView(game, new LinearLayout.LayoutParams(0, dp(42), 1f));
        Button fitting = tab("试衣间衣橱", "fitting".equals(tab));
        fitting.setOnClickListener(v -> {
            tab = "fitting";
            selecting = false;
            selected.clear();
            render();
        });
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        fp.leftMargin = dp(8);
        tabs.addView(fitting, fp);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(42));
        tp.topMargin = dp(10);
        page.addView(tabs, tp);

        if ("game".equals(tab)) {
            java.util.List<MatchStore.Item> matches = MatchStore.list(this);
            if (matches.isEmpty()) {
                page.addView(empty("还没有游戏搭配成品。\n去「开始搭配」玩一局，收下后会进这里。"));
            } else {
                TextView label = new TextView(this);
                label.setText("游戏搭配 · " + matches.size());
                label.setTextSize(13);
                label.setTextColor(0xFF8A5A5A);
                label.setPadding(dp(2), dp(14), 0, dp(8));
                page.addView(label);
                addMatchGrid(page, matches);
            }
        } else {
            List<TryOnStore.Item> results = TryOnStore.list(this);
            if (results.isEmpty()) {
                page.addView(empty("还没有试衣间成品。\n试衣间生成的结果会进这里。"));
            } else {
                List<String> groups = TryOnStore.groups(this);
                if (groups.isEmpty()) {
                    TextView label = new TextView(this);
                    label.setText("试衣间成品 · " + results.size());
                    label.setTextSize(13);
                    label.setTextColor(0xFF8A5A5A);
                    label.setPadding(dp(2), dp(14), 0, dp(8));
                    page.addView(label);
                    addGrid(page, results);
                } else {
                    sortGroups(groups);
                    for (String group : groups) {
                        TextView label = new TextView(this);
                        label.setText(initialOf(group) + " · " + group);
                        label.setTextSize(14);
                        label.setTextColor(0xFF8A5A5A);
                        label.setPadding(dp(2), dp(14), 0, dp(6));
                        page.addView(label);
                        addGroupRow(page, TryOnStore.ofGroup(this, group));
                    }
                    List<TryOnStore.Item> ungrouped = TryOnStore.ungrouped(this);
                    if (!ungrouped.isEmpty()) {
                        TextView label = new TextView(this);
                        label.setText("未分组");
                        label.setTextSize(14);
                        label.setTextColor(0xFF8A5A5A);
                        label.setPadding(dp(2), dp(18), 0, dp(8));
                        page.addView(label);
                        addGrid(page, ungrouped);
                    }
                }
            }
        }

        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        if (selecting) addSelectionBar();
    }

    private void addMatchGrid(LinearLayout page, List<MatchStore.Item> items) {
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
            image.setImageBitmap(BitmapFactory.decodeFile(item.playerPath));
            card.addView(image, new FrameLayout.LayoutParams(-1, -1));
            TextView score = new TextView(this);
            score.setText(Math.round(item.playerAverage * 100) + " 分");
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

            card.setOnClickListener(v -> preview(item.playerPath));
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

    private List<TryOnStore.Item> ordered(List<TryOnStore.Item> items) {
        List<TryOnStore.Item> copy = new ArrayList<>(items);
        copy.sort((a, b) -> {
            if (a.favorite != b.favorite) return a.favorite ? -1 : 1;
            if (a.favorite && b.favorite) return Long.compare(b.favoriteAt, a.favoriteAt);
            return 0;
        });
        return copy;
    }

    private void addGroupRow(LinearLayout page, List<TryOnStore.Item> items) {
        HorizontalScrollView scroller = new HorizontalScrollView(this);
        scroller.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        for (TryOnStore.Item item : ordered(items)) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(150), dp(230));
            lp.setMargins(dp(5), 0, dp(5), 0);
            row.addView(card(item), lp);
        }
        scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
        page.addView(scroller, new LinearLayout.LayoutParams(-1, dp(240)));
    }

    private void addGrid(LinearLayout page, List<TryOnStore.Item> items) {
        items = ordered(items);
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
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(230), 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            row.addView(card(items.get(i)), lp);
        }
        if (items.size() % 2 == 1 && row != null) {
            FrameLayout spacer = new FrameLayout(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(230), 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            row.addView(spacer, lp);
        }
    }

    private FrameLayout card(TryOnStore.Item item) {
        FrameLayout card = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), selected.contains(item.id) ? 0xFFF2C14E : 0x22D98C9A);
        card.setBackground(bg);
        card.setPadding(dp(4), dp(4), dp(4), dp(4));

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(BitmapFactory.decodeFile(item.path));
        card.addView(image, new FrameLayout.LayoutParams(-1, -1));

        TextView check = new TextView(this);
        check.setText("✓");
        check.setTextSize(13);
        check.setTextColor(0xFFFFFFFF);
        check.setGravity(Gravity.CENTER);
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(0xFFF2C14E);
        cbg.setShape(GradientDrawable.OVAL);
        check.setBackground(cbg);
        check.setVisibility(selected.contains(item.id) ? android.view.View.VISIBLE : android.view.View.GONE);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(dp(24), dp(24),
                Gravity.TOP | Gravity.END);
        cp.topMargin = dp(6);
        cp.rightMargin = dp(6);
        card.addView(check, cp);

        TextView favorite = new TextView(this);
        favorite.setText(item.favorite ? "★" : "☆");
        favorite.setTextSize(20);
        favorite.setTextColor(item.favorite ? 0xFFF2C14E : 0xCC8A5A5A);
        favorite.setGravity(Gravity.CENTER);
        favorite.setOnClickListener(v -> {
            TryOnStore.setFavorite(this, item.id, !item.favorite);
            render();
        });
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(dp(28), dp(28),
                Gravity.TOP | Gravity.START);
        fp.topMargin = dp(4);
        fp.leftMargin = dp(4);
        card.addView(favorite, fp);

        card.setOnClickListener(v -> {
            if (selecting) toggle(item);
            else preview(item.path);
        });
        card.setOnLongClickListener(v -> {
            if (!selecting) {
                selecting = true;
                selected.clear();
            }
            toggle(item);
            return true;
        });
        return card;
    }

    private void toggle(TryOnStore.Item item) {
        if (selected.contains(item.id)) selected.remove(item.id);
        else selected.add(item.id);
        if (selected.isEmpty()) selecting = false;
        render();
    }

    private void addSelectionBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), 0x33D98C9A);
        bar.setBackground(bg);

        Button cancel = pill("取消", 0xFFFFF1F5, 0xFF8A5A5A);
        cancel.setOnClickListener(v -> {
            selecting = false;
            selected.clear();
            render();
        });
        bar.addView(cancel, new LinearLayout.LayoutParams(0, dp(44), 1f));

        Button group = pill("分组 (" + selected.size() + ")", 0xFFF2C14E, 0xFFFFFFFF);
        group.setOnClickListener(v -> askGroupName());
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(0, dp(44), 1.3f);
        gp.leftMargin = dp(8);
        bar.addView(group, gp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, dp(64), Gravity.BOTTOM);
        lp.leftMargin = dp(16);
        lp.rightMargin = dp(16);
        lp.bottomMargin = dp(14);
        root.addView(bar, lp);
    }

    private void askGroupName() {
        EditText input = new EditText(this);
        input.setHint("例如：粉色系 / 约会裙 / 奶油风");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        new AlertDialog.Builder(this)
                .setTitle("给这个分组起名")
                .setView(input)
                .setPositiveButton("创建", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "名字不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    TryOnStore.assignGroup(this, selected, name);
                    selecting = false;
                    selected.clear();
                    render();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void sortGroups(List<String> groups) {
        final Collator collator = Collator.getInstance(Locale.CHINA);
        Collections.sort(groups, (a, b) -> {
            int byInitial = initialOf(a).compareToIgnoreCase(initialOf(b));
            if (byInitial != 0) return byInitial;
            return collator.compare(a, b);
        });
    }

    private String initialOf(String name) {
        String value = name == null ? "" : name.trim();
        if (value.isEmpty()) return "#";
        char first = value.charAt(0);
        if ((first >= 'A' && first <= 'Z') || (first >= 'a' && first <= 'z')) {
            return String.valueOf(first).toUpperCase(Locale.ROOT);
        }
        try {
            android.icu.text.Transliterator transliterator =
                    android.icu.text.Transliterator.getInstance("Han-Latin");
            String latin = transliterator.transliterate(value.substring(0, 1));
            for (int i = 0; i < latin.length(); i++) {
                char c = latin.charAt(i);
                if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) {
                    return String.valueOf(c).toUpperCase(Locale.ROOT);
                }
            }
        } catch (Exception ignored) {
        }
        return "#";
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

    private TextView empty(String text) {
        TextView empty = new TextView(this);
        empty.setText(text);
        empty.setTextSize(13);
        empty.setTextColor(0xFFB08A9A);
        empty.setGravity(Gravity.CENTER);
        empty.setLineSpacing(dp(4), 1f);
        empty.setPadding(dp(20), dp(100), dp(20), dp(100));
        return empty;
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

    private Button pill(String text, int bg, int fg) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTextColor(fg);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bg);
        shape.setCornerRadius(dp(22));
        button.setBackground(shape);
        return button;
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
