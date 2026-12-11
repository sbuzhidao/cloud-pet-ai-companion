package com.yunpet.pet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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
import android.widget.Toast;

import android.util.Base64;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class GalleryActivity extends Activity {
    private static final int PICK_IMAGE = 2001;
    private static final String[] THEMES = {"cream", "retro", "moon", "castle"};
    private static final String[] NAMES = {"奶油软萌", "复古浪漫", "清冷月白", "城堡风"};
    private static final String[] SLOTS = {"head", "dress", "shoes", "acc"};
    private static final String[] SLOT_NAMES = {"头饰", "裙子", "鞋子", "配饰"};

    private FrameLayout root;
    private String tab = "real";
    private boolean syncing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFFFFF8F3);
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFFFFF8F3);
        setContentView(root);
        RemoteAssets.init(this);
        render();
        syncKeeperMaterials();
        CloudSync.sync(this);
    }

    private void render() {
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
        back.setOnClickListener(v -> finish());
        top.addView(back);
        TextView title = new TextView(this);
        title.setText("搭配图库");
        title.setTextSize(23);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setTextColor(0xFF5A4650);
        top.addView(title);
        page.addView(top, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setGravity(Gravity.CENTER);
        Button game = tab("游戏素材", "game".equals(tab));
        game.setOnClickListener(v -> {
            tab = "game";
            render();
        });
        tabs.addView(game, new LinearLayout.LayoutParams(0, dp(42), 1f));
        Button real = tab("真实素材", "real".equals(tab));
        real.setOnClickListener(v -> {
            tab = "real";
            render();
        });
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        rp.leftMargin = dp(8);
        tabs.addView(real, rp);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(42));
        tp.topMargin = dp(10);
        page.addView(tabs, tp);

        if ("game".equals(tab)) {
            renderGame(page);
        } else {
            renderReal(page);
        }

        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    private void renderGame(LinearLayout page) {
        TextView hint = new TextView(this);
        hint.setText("游戏里的四风格素材");
        hint.setTextSize(12);
        hint.setTextColor(0xFFB08A9A);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(14), 0, dp(2));
        page.addView(hint);

        for (int slot = 0; slot < SLOTS.length; slot++) {
            TextView label = new TextView(this);
            label.setText(SLOT_NAMES[slot]);
            label.setTextSize(13);
            label.setTextColor(0xFF8A5A5A);
            label.setPadding(dp(2), dp(14), 0, dp(6));
            page.addView(label);

            HorizontalScrollView scroller = new HorizontalScrollView(this);
            scroller.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (String key : DressupAssets.keysForSlot(slot)) {
                addPreviewCard(row, loadAsset(DressupAssets.path(key, slot)), DressupAssets.name(key), null);
            }
            scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
            page.addView(scroller, new LinearLayout.LayoutParams(-1, dp(176)));
        }
    }

    private void renderReal(LinearLayout page) {
        Button add = pill("＋ 添加真实衣服", 0xFFF2C14E, 0xFFFFFFFF);
        add.setOnClickListener(v -> pickImage());
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, dp(46));
        ap.topMargin = dp(14);
        page.addView(add, ap);

        List<MaterialStore.Item> items = MaterialStore.list(this);
        if (items.isEmpty()) {
            page.addView(empty("还没有真实衣服\n请点击上面按钮拍照或选图添加"));
        } else {
            for (String category : MaterialStore.CATEGORIES) {
                List<MaterialStore.Item> list = MaterialStore.byCategory(this, category);
                if (list.isEmpty()) continue;
                TextView label = new TextView(this);
                label.setText(category + " · " + list.size());
                label.setTextSize(13);
                label.setTextColor(0xFF8A5A5A);
                label.setPadding(dp(2), dp(14), 0, dp(6));
                page.addView(label);

                HorizontalScrollView scroller = new HorizontalScrollView(this);
                scroller.setHorizontalScrollBarEnabled(false);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                for (MaterialStore.Item item : list) {
                    String state = item.cardPath != null && !item.cardPath.isEmpty()
                            ? category
                            : (item.failed ? "生成失败" : "生成中");
                    addPreviewCard(row, BitmapFactory.decodeFile(
                            item.cardPath != null && !item.cardPath.isEmpty() ? item.cardPath : item.path),
                            state, item);
                }
                scroller.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
                page.addView(scroller, new LinearLayout.LayoutParams(-1, dp(176)));
            }
        }
    }

    private void syncKeeperMaterials() {
        if (syncing) return;
        syncing = true;
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        Config.BASE + "/api/dressup/materials").openConnection();
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("Authorization", "Bearer " + Config.OWNER_TOKEN);
                if (conn.getResponseCode() != 200) {
                    syncing = false;
                    conn.disconnect();
                    return;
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
                org.json.JSONObject root = new org.json.JSONObject(body);
                org.json.JSONArray items = root.optJSONArray("items");
                org.json.JSONArray deleted = root.optJSONArray("deleted");
                boolean changed = false;
                if (deleted != null) {
                    for (int i = 0; i < deleted.length(); i++) {
                        if (MaterialStore.deleteByRemote(this, deleted.optString(i))) changed = true;
                    }
                }
                if (items == null) {
                    if (changed) runOnUiThread(this::render);
                    syncing = false;
                    return;
                }
                for (int i = 0; i < items.length(); i++) {
                    org.json.JSONObject remote = items.optJSONObject(i);
                    if (remote == null) continue;
                    String remoteId = remote.optString("id");
                    if (MaterialStore.hasRemote(this, remoteId)) {
                        MaterialStore.updateRemoteName(this, remoteId, remote.optString("name"));
                        continue;
                    }
                    String url = remote.optString("url");
                    if (url.isEmpty()) continue;
                    HttpURLConnection imageConn = (HttpURLConnection) new URL(
                            Config.BASE + url).openConnection();
                    imageConn.setConnectTimeout(12000);
                    imageConn.setReadTimeout(30000);
                    if (imageConn.getResponseCode() != 200) {
                        imageConn.disconnect();
                        continue;
                    }
                    File dir = new File(getCacheDir(), "keeper_materials");
                    dir.mkdirs();
                    File file = new File(dir, remoteId + ".jpg");
                    try (InputStream in = imageConn.getInputStream();
                         FileOutputStream out = new FileOutputStream(file)) {
                        byte[] chunk = new byte[8192];
                        int read;
                        while ((read = in.read(chunk)) > 0) out.write(chunk, 0, read);
                    }
                    imageConn.disconnect();
                    MaterialStore.Item added = MaterialStore.add(this, Uri.fromFile(file),
                            remote.optString("category", "裙子"),
                            remote.optString("name", "他送的衣服"),
                            remoteId, remote.optString("addedBy", "keeper"));
                    if (added != null) {
                        changed = true;
                        generateCard(added);
                    }
                }
                if (changed) {
                    CloudSync.sync(this);
                    runOnUiThread(this::render);
                }
            } catch (Exception ignored) {
            } finally {
                syncing = false;
            }
        }).start();
    }

    private void generateCard(MaterialStore.Item item) {
        new Thread(() -> {
            try {
                byte[] source = java.nio.file.Files.readAllBytes(new File(item.path).toPath());
                String data = "data:image/jpeg;base64," + Base64.encodeToString(source, Base64.NO_WRAP);
                JSONObject payload = new JSONObject();
                payload.put("category", item.category);
                payload.put("data", data);
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        Config.BASE + "/api/dressup/material/card").openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(180000);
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
                String cardUrl = new JSONObject(body).optString("cardUrl");
                if (cardUrl.isEmpty()) throw new Exception("no cardUrl");
                HttpURLConnection imageConn = (HttpURLConnection) new URL(
                        Config.BASE + cardUrl).openConnection();
                imageConn.setConnectTimeout(15000);
                imageConn.setReadTimeout(60000);
                if (imageConn.getResponseCode() != 200) throw new Exception("card download");
                File cardFile = new File(MaterialStore.dir(this), item.id + "_card.png");
                try (InputStream in = imageConn.getInputStream();
                     FileOutputStream out = new FileOutputStream(cardFile)) {
                    byte[] chunk = new byte[8192];
                    int read;
                    while ((read = in.read(chunk)) > 0) out.write(chunk, 0, read);
                }
                imageConn.disconnect();
                MaterialStore.attachCard(this, item.id, cardFile);
                runOnUiThread(() -> {
                    Toast.makeText(this, "黑底卡已生成", Toast.LENGTH_SHORT).show();
                    render();
                });
            } catch (Exception e) {
                MaterialStore.markFailed(this, item.id);
                runOnUiThread(() -> {
                    render();
                    showFailureDialog(item);
                });
            }
        }).start();
    }

    private android.graphics.Bitmap loadAsset(String path) {
        java.io.File remote = new java.io.File(path);
        if (remote.exists()) {
            return BitmapFactory.decodeFile(path);
        }
        try (InputStream in = getAssets().open(path)) {
            return BitmapFactory.decodeStream(in);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void addPreviewCard(LinearLayout row, android.graphics.Bitmap bitmap, String label, MaterialStore.Item item) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        FrameLayout card = new FrameLayout(this);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (bitmap != null) image.setImageBitmap(bitmap);
        card.addView(image, new FrameLayout.LayoutParams(-1, -1));
        card.setOnClickListener(v -> showPreview(bitmap, label));
        if (item != null) {
            card.setOnLongClickListener(v -> {
                showMaterialActions(item);
                return true;
            });
            TextView edit = new TextView(this);
            edit.setText("✎");
            edit.setTextSize(16);
            edit.setTextColor(0xFFFFFFFF);
            edit.setGravity(Gravity.CENTER);
            GradientDrawable editBg = new GradientDrawable();
            editBg.setColor(0x99000000);
            editBg.setShape(GradientDrawable.OVAL);
            edit.setBackground(editBg);
            edit.setOnClickListener(v -> showRename(item));
            FrameLayout.LayoutParams elp = new FrameLayout.LayoutParams(dp(26), dp(26),
                    Gravity.TOP | Gravity.START);
            elp.topMargin = dp(4);
            elp.leftMargin = dp(4);
            card.addView(edit, elp);

            TextView delete = new TextView(this);
            delete.setText("×");
            delete.setTextSize(16);
            delete.setTextColor(0xFFFFFFFF);
            delete.setGravity(Gravity.CENTER);
            GradientDrawable deleteBg = new GradientDrawable();
            deleteBg.setColor(0x99000000);
            deleteBg.setShape(GradientDrawable.OVAL);
            delete.setBackground(deleteBg);
            delete.setOnClickListener(v -> confirmDelete(item));
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(dp(26), dp(26),
                    Gravity.TOP | Gravity.END);
            dlp.topMargin = dp(4);
            dlp.rightMargin = dp(4);
            card.addView(delete, dlp);
        }
        tile.addView(card, new LinearLayout.LayoutParams(dp(132), dp(146)));
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextSize(10);
        name.setTextColor(0xFF6B4A4A);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(4), 0, 0);
        tile.addView(name, new LinearLayout.LayoutParams(dp(132), dp(22)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(142), dp(172));
        tile.setPadding(dp(5), 0, dp(5), 0);
        row.addView(tile, lp);
    }

    private void showMaterialActions(MaterialStore.Item item) {
        new AlertDialog.Builder(this)
                .setTitle(item.name == null || item.name.isEmpty() ? "素材" : item.name)
                .setItems(new String[]{"改名", "删除"}, (dialog, which) -> {
                    if (which == 0) showRename(item);
                    else confirmDelete(item);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showRename(MaterialStore.Item item) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(item.name == null ? "" : item.name);
        input.setSingleLine(true);
        new AlertDialog.Builder(this)
                .setTitle("给这件素材改名")
                .setView(input)
                .setPositiveButton("保存", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) name = item.category;
                    MaterialStore.rename(this, item.id, name);
                    render();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmDelete(MaterialStore.Item item) {
        new AlertDialog.Builder(this)
                .setTitle("删除这件素材？")
                .setMessage("删除后这张照片和黑底卡都会从本机移除。")
                .setPositiveButton("删除", (dialog, which) -> {
                    MaterialStore.delete(this, item);
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    render();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showFailureDialog(MaterialStore.Item item) {
        new AlertDialog.Builder(this)
                .setTitle("这次没生成好")
                .setMessage("不要伤心。可能是衣服涉及版权限制、图案太复杂、照片不够清晰，或网络波动。\n你可以换一张照片，或者删除这件素材。")
                .setPositiveButton("删除这件", (dialog, which) -> {
                    MaterialStore.delete(this, item);
                    render();
                })
                .setNegativeButton("保留", null)
                .show();
    }

    private void showPreview(android.graphics.Bitmap bitmap, String label) {
        if (bitmap == null) return;
        Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(0xFF000000);
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(bitmap);
        image.setOnClickListener(v -> dialog.dismiss());
        frame.addView(image, new FrameLayout.LayoutParams(-1, -1));
        TextView close = new TextView(this);
        close.setText(label + " · 点击关闭");
        close.setTextSize(12);
        close.setTextColor(0xCCFFFFFF);
        close.setGravity(Gravity.CENTER);
        close.setPadding(0, dp(14), 0, dp(24));
        frame.addView(close, new FrameLayout.LayoutParams(-1, dp(56), Gravity.BOTTOM));
        close.setOnClickListener(v -> dialog.dismiss());
        dialog.setContentView(frame);
        dialog.show();
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "选择真实衣服照片"), PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            new AlertDialog.Builder(this)
                    .setTitle("这是哪一类？")
                    .setItems(MaterialStore.CATEGORIES, (dialog, which) -> {
                        String category = MaterialStore.CATEGORIES[which];
                        MaterialStore.Item item = MaterialStore.add(this, uri, category,
                                "我的" + category + " " + (MaterialStore.byCategory(this, category).size() + 1));
                        if (item == null) {
                            Toast.makeText(this, "这张图读不出来，换一张试试", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "已加入真实素材 · 正在生成黑底卡", Toast.LENGTH_SHORT).show();
                            tab = "real";
                            render();
                            generateCard(item);
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        }
    }

    private TextView empty(String text) {
        TextView empty = new TextView(this);
        empty.setText(text);
        empty.setTextSize(13);
        empty.setTextColor(0xFFB08A9A);
        empty.setGravity(Gravity.CENTER);
        empty.setLineSpacing(dp(4), 1f);
        empty.setPadding(dp(20), dp(80), dp(20), dp(80));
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
        button.setTextSize(14);
        button.setTextColor(fg);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bg);
        shape.setCornerRadius(dp(24));
        button.setBackground(shape);
        return button;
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
}
