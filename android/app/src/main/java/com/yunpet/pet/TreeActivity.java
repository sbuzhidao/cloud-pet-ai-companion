package com.yunpet.pet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Shader;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.Window;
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
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class TreeActivity extends Activity {

    private TreeView treeView;
    private Button waterButton;
    private FrameLayout root;
    private FrameLayout roomLayer;
    private final java.util.Map<String, View> roomViews = new java.util.HashMap<>();
    private MoodCurveView moodView;
    private View leafBookOverlay;
    private final java.util.List<View> leafBookStack = new java.util.ArrayList<>();
    private final java.util.Map<String, Bitmap> leafCache = new java.util.HashMap<>();
    private final Handler main = new Handler(Looper.getMainLooper());
    private JSONArray leaves = new JSONArray();
    private JSONObject owned = new JSONObject();
    private JSONArray bubbles = new JSONArray();
    private JSONArray dayLeaves = new JSONArray();
    private JSONArray weekLeaves = new JSONArray();
    private JSONArray monthLeaves = new JSONArray();
    private JSONArray yearLeaves = new JSONArray();
    private boolean planted = false;
    private int roomStage = 3;
    private final Runnable treePoll = new Runnable() {
        @Override
        public void run() {
            if (isFinishing()) return;
            fetchTree();
            main.postDelayed(this, 15000L);
        }
    };

    private String base() {
        return Config.BASE;
    }

    private String token() {
        return Config.OWNER_TOKEN;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(0xFFFFF8FA);
        root = new FrameLayout(this);
        treeView = new TreeView(this);
        treeView.setOnLeaf(this::showLeaf);
        treeView.setOnRoomTap(this::showRoomItemMenu);
        treeView.setSimpleTree(true);
        root.addView(treeView, new FrameLayout.LayoutParams(-1, -1));
        roomLayer = new FrameLayout(this);
        roomLayer.setClipChildren(false);
        roomLayer.setClipToPadding(false);
        root.addView(roomLayer, new FrameLayout.LayoutParams(-1, -1));
        moodView = new MoodCurveView(this);
        FrameLayout.LayoutParams moodParams = new FrameLayout.LayoutParams(-1, dp(94),
                android.view.Gravity.TOP);
        moodParams.topMargin = dp(46);
        root.addView(moodView, moodParams);

        TextView title = new TextView(this);
        title.setText("云朵记忆树");
        title.setTextSize(18);
        title.setTextColor(0xFF6B4A4A);
        title.setPadding(dp(18), dp(18), dp(18), dp(8));
        root.addView(title);

        TextView close = new TextView(this);
        close.setText("×");
        close.setTextSize(24);
        close.setTextColor(0xFF8A5A5A);
        close.setPadding(dp(12), dp(8), dp(18), dp(8));
        close.setOnClickListener(v -> finish());
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.TOP | android.view.Gravity.END);
        root.addView(close, closeParams);

        Button leafBookButton = new Button(this);
        leafBookButton.setText("看叶子");
        leafBookButton.setTextSize(13);
        leafBookButton.setOnClickListener(v -> showLeafBook());
        FrameLayout.LayoutParams leafBookParams = new FrameLayout.LayoutParams(dp(100), dp(38),
                android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL);
        leafBookParams.bottomMargin = dp(28);
        leafBookButton.setVisibility(View.VISIBLE);
        root.addView(leafBookButton, leafBookParams);

        waterButton = new Button(this);
        waterButton.setText("浇水");
        waterButton.setOnClickListener(v -> water());
        FrameLayout.LayoutParams waterParams = new FrameLayout.LayoutParams(dp(120), dp(46),
                android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL);
        waterParams.bottomMargin = dp(34);
        root.addView(waterButton, waterParams);

        setContentView(root);
        try {
            startService(new Intent(this, PetService.class).setAction(PetService.ACTION_TREE_OPEN));
        } catch (Exception ignored) {
        }
        fetchTree();
    }

    @Override
    protected void onResume() {
        super.onResume();
        main.removeCallbacks(treePoll);
        main.postDelayed(treePoll, 15000L);
    }

    @Override
    protected void onPause() {
        main.removeCallbacks(treePoll);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        try {
            startService(new Intent(this, PetService.class).setAction(PetService.ACTION_TREE_CLOSE));
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }

    private void showRoomItemMenu(String id) {
        String name = "cloud_bed".equals(id) ? "小床"
                : "cloud_table".equals(id) ? "小桌"
                : "cloud_bookshelf".equals(id) ? "书架" : "窗";
        new AlertDialog.Builder(this)
                .setTitle(name)
                .setItems(new String[]{"玩一下", "收回背包"}, (dialog, which) -> {
                    if (which == 0) treeView.playRoomItem(id);
                    else treeView.removeRoomItem(id);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private String roomAsset(String id) {
        if ("cloud_bed".equals(id)) return "prop_cloud_bed.png";
        if ("cloud_table".equals(id)) return "prop_cloud_table.png";
        if ("cloud_bookshelf".equals(id)) return "prop_cloud_bookshelf.png";
        if ("cloud_window".equals(id)) return "prop_cloud_window.png";
        if ("swing".equals(id)) return "swing.png";
        if ("ball".equals(id)) return "ball.png";
        if ("wand".equals(id)) return "wand.png";
        return "";
    }

    private void buildRoomViews() {
        if (roomLayer == null) return;
        roomLayer.removeAllViews();
        roomViews.clear();
        String[] ids = {"cloud_bed", "cloud_table", "cloud_bookshelf", "cloud_window", "swing", "ball", "wand"};
        for (String id : ids) {
            if (owned.optInt(id, 0) > 0) addRoomView(id);
        }
        addPetView();
    }

    private void addPetView() {
        if (roomLayer == null || roomViews.containsKey("pet")) return;
        String asset = roomStage == 1 ? "bunny.png" : roomStage >= 3 ? "adult.png" : "girl.png";
        Bitmap bmp;
        try (InputStream in = getAssets().open(asset)) {
            bmp = BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return;
        }
        if (bmp == null) return;
        ImageView pet = new ImageView(this);
        pet.setImageBitmap(bmp);
        pet.setAdjustViewBounds(true);
        int w = dp(170);
        int h = (int)((float)bmp.getHeight() * w / Math.max(1, bmp.getWidth()));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, h);
        roomLayer.addView(pet, lp);
        SharedPreferences prefs = getSharedPreferences("tree", MODE_PRIVATE);
        pet.setX(prefs.getFloat("roomPetX", getResources().getDisplayMetrics().widthPixels * 0.32f));
        pet.setY(prefs.getFloat("roomPetY", getResources().getDisplayMetrics().heightPixels * 0.52f));
        float ps = prefs.getFloat("roomPetScale", 1f);
        pet.setScaleX(Math.max(0.5f, Math.min(2.2f, ps)));
        pet.setScaleY(Math.max(0.5f, Math.min(2.2f, ps)));
        roomViews.put("pet", pet);
        attachRoomTouch(pet, "pet");
    }

    private void addRoomView(String id) {
        if (roomLayer == null || roomViews.containsKey(id)) return;
        Bitmap bmp;
        try (InputStream in = getAssets().open(roomAsset(id))) {
            bmp = BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return;
        }
        if (bmp == null) return;
        ImageView view = new ImageView(this);
        view.setImageBitmap(bmp);
        view.setAdjustViewBounds(true);
        int base = "cloud_bed".equals(id) ? dp(120) : "cloud_table".equals(id) ? dp(100)
                : "cloud_bookshelf".equals(id) ? dp(100) : dp(90);
        int w = base;
        int h = (int)((float)bmp.getHeight() * w / Math.max(1, bmp.getWidth()));
        roomLayer.addView(view, new FrameLayout.LayoutParams(w, h));
        SharedPreferences prefs = getSharedPreferences("tree", MODE_PRIVATE);
        float x = prefs.getFloat("roomView_" + id + "_x", -1f);
        float y = prefs.getFloat("roomView_" + id + "_y", -1f);
        if (x < 0 || y < 0) {
            int index = roomViews.size();
            x = dp(18) + (index % 3) * dp(100);
            y = getResources().getDisplayMetrics().heightPixels * 0.52f + (index / 3) * dp(50);
        }
        view.setX(x);
        view.setY(y);
        float sc = prefs.getFloat("roomView_" + id + "_scale", 1f);
        view.setScaleX(Math.max(0.5f, Math.min(2.2f, sc)));
        view.setScaleY(Math.max(0.5f, Math.min(2.2f, sc)));
        roomViews.put(id, view);
        attachRoomTouch(view, id);
    }

    private void attachRoomTouch(View view, String id) {
        final float[] down = new float[4];
        final android.view.ScaleGestureDetector detector = new android.view.ScaleGestureDetector(this,
                new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(android.view.ScaleGestureDetector d) {
                        float s = Math.max(0.5f, Math.min(2.2f, view.getScaleX() * d.getScaleFactor()));
                        view.setScaleX(s);
                        view.setScaleY(s);
                        return true;
                    }
                });
        final boolean[] moved = {false};
        view.setOnTouchListener((v, event) -> {
            detector.onTouchEvent(event);
            if (detector.isInProgress()) return true;
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                down[0] = event.getRawX();
                down[1] = event.getRawY();
                down[2] = v.getX();
                down[3] = v.getY();
                moved[0] = false;
                return true;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
                float dx = event.getRawX() - down[0];
                float dy = event.getRawY() - down[1];
                if (Math.abs(dx) + Math.abs(dy) > dp(6)) moved[0] = true;
                v.setX(Math.max(-dp(40), Math.min(
                        getResources().getDisplayMetrics().widthPixels - v.getWidth() + dp(40), down[2] + dx)));
                v.setY(Math.max(0, Math.min(
                        getResources().getDisplayMetrics().heightPixels - v.getHeight(), down[3] + dy)));
                return true;
            }
            if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                SharedPreferences.Editor e = getSharedPreferences("tree", MODE_PRIVATE).edit();
                if ("pet".equals(id)) {
                    e.putFloat("roomPetX", v.getX()).putFloat("roomPetY", v.getY())
                            .putFloat("roomPetScale", v.getScaleX());
                } else {
                    e.putFloat("roomView_" + id + "_x", v.getX());
                    e.putFloat("roomView_" + id + "_y", v.getY());
                    e.putFloat("roomView_" + id + "_scale", v.getScaleX());
                }
                e.apply();
                if (!moved[0] && !"pet".equals(id)) showRoomMenu(v, id);
                return true;
            }
            return false;
        });
    }

    private void showRoomMenu(View anchor, String id) {
        String name = "cloud_bed".equals(id) ? "小床" : "cloud_table".equals(id) ? "小桌"
                : "cloud_bookshelf".equals(id) ? "书架" : "cloud_window".equals(id) ? "窗"
                : "swing".equals(id) ? "秋千" : "ball".equals(id) ? "球" : "逗猫棒";
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFDFB);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0x33C9A45C);
        card.setBackground(bg);
        TextView title = new TextView(this);
        title.setText(name);
        title.setTextSize(15);
        title.setTextColor(0xFF6B4A4A);
        title.setGravity(17);
        card.addView(title);
        TextView play = new TextView(this);
        play.setText("玩一下");
        play.setTextSize(14);
        play.setTextColor(0xFF8A5A5A);
        play.setGravity(17);
        play.setPadding(0, dp(10), 0, dp(10));
        play.setOnClickListener(v -> {
            playRoomAction(id, anchor);
            menuDismiss();
        });
        card.addView(play);
        TextView remove = new TextView(this);
        remove.setText("收起来");
        remove.setTextSize(14);
        remove.setTextColor(0xFF8A5A5A);
        remove.setGravity(17);
        remove.setPadding(0, dp(8), 0, dp(8));
        remove.setOnClickListener(v -> { removeRoomView(id); menuDismiss(); });
        card.addView(remove);
        menuPopup = new android.widget.PopupWindow(card,
                dp(150), android.view.ViewGroup.LayoutParams.WRAP_CONTENT, true);
        menuPopup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
        menuPopup.setOutsideTouchable(true);
        menuPopup.showAtLocation(root, Gravity.NO_GRAVITY,
                (int)anchor.getX(), (int)(anchor.getY() - dp(80)));
    }

    private void playRoomAction(String id, View anchor) {
        View petView = roomViews.get("pet");
        if (!(petView instanceof ImageView)) return;
        ImageView pet = (ImageView)petView;
        String suffix = roomStage == 1 ? "_baby" : roomStage >= 3 ? "_adult" : "";
        String base = "action_daze";
        if ("cloud_bed".equals(id)) base = "action_sleep";
        else if ("cloud_table".equals(id)) base = new String[]{"action_eat", "action_lean", "action_daze"}[new java.util.Random().nextInt(3)];
        else if ("cloud_bookshelf".equals(id)) base = "action_read";
        else if ("cloud_window".equals(id)) base = "action_watch";
        else if ("swing".equals(id)) base = "action_swing";
        else if ("ball".equals(id)) base = "action_ball";
        else if ("wand".equals(id)) base = "action_wand";
        final Bitmap original = ((android.graphics.drawable.BitmapDrawable)pet.getDrawable()).getBitmap();
        try (InputStream in = getAssets().open(base + suffix + ".png")) {
            pet.setImageBitmap(BitmapFactory.decodeStream(in));
        } catch (Exception ignored) {
            try (InputStream in = getAssets().open(base + ".png")) {
                pet.setImageBitmap(BitmapFactory.decodeStream(in));
            } catch (Exception ignored2) {}
        }
        final float oldX = pet.getX();
        final float oldY = pet.getY();
        pet.setX(anchor.getX() - pet.getWidth() * 0.5f);
        pet.setY(Math.max(dp(40), anchor.getY() - pet.getHeight() * 0.45f));
        pet.animate().scaleX(pet.getScaleX() * 1.04f).scaleY(pet.getScaleY() * 1.04f)
                .setDuration(180L).start();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (pet.getDrawable() instanceof android.graphics.drawable.BitmapDrawable) {
                pet.setImageBitmap(original);
            }
            pet.setX(oldX);
            pet.setY(oldY);
            pet.animate().scaleX(pet.getScaleX() / 1.04f).scaleY(pet.getScaleY() / 1.04f)
                    .setDuration(180L).start();
        }, 2600L);
    }

    private android.widget.PopupWindow menuPopup;
    private void menuDismiss() {
        if (menuPopup != null) { menuPopup.dismiss(); menuPopup = null; }
    }

    private void removeRoomView(String id) {
        View view = roomViews.remove(id);
        if (view != null) roomLayer.removeView(view);
        SharedPreferences.Editor e = getSharedPreferences("tree", MODE_PRIVATE).edit();
        e.remove("roomView_" + id + "_x");
        e.remove("roomView_" + id + "_y");
        e.remove("roomView_" + id + "_scale");
        e.apply();
    }

    private void showBackpack() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), dp(8));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        final AlertDialog[] holder = new AlertDialog[1];
        String[] ids = {"cloud_bed", "cloud_table", "cloud_bookshelf", "cloud_window"};
        String[] names = {"小床", "小桌", "书架", "窗"};
        boolean any = false;
        for (int i = 0; i < ids.length; i++) {
            final String id = ids[i];
            if (owned.optInt(id, 0) <= 0) continue;
            any = true;
            final boolean placed = roomViews.containsKey(id);
            Button row = new Button(this);
            row.setText(names[i] + (placed ? "  ·  收回" : "  ·  放置"));
            row.setTextSize(14);
            row.setOnClickListener(v -> {
                if (roomViews.containsKey(id)) removeRoomView(id);
                else addRoomView(id);
                if (holder[0] != null) holder[0].dismiss();
            });
            box.addView(row, new LinearLayout.LayoutParams(-1, dp(48)));
        }
        if (!any) {
            TextView empty = new TextView(this);
            empty.setText("背包里还没有可以摆放的道具。");
            empty.setTextSize(14);
            empty.setPadding(dp(8), dp(20), dp(8), dp(20));
            box.addView(empty);
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("背包 · 摆放道具")
                .setView(scroll)
                .setNegativeButton("关闭", null)
                .create();
        holder[0] = dialog;
        dialog.show();
    }

    private void fetchTree() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(base() + "/api/tree").openConnection();
                c.setRequestProperty("Authorization", "Bearer " + token());
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                if (c.getResponseCode() != 200) throw new Exception("http");
                String raw;
                try (InputStream in = c.getInputStream()) {
                    byte[] b = new byte[8192];
                    StringBuilder sb = new StringBuilder();
                    int n;
                    while ((n = in.read(b)) > 0) sb.append(new String(b, 0, n, "UTF-8"));
                    raw = sb.toString();
                }
                c.disconnect();
                JSONObject data = new JSONObject(raw);
                main.post(() -> {
                    planted = data.optBoolean("planted", false);
                    leaves = data.optJSONArray("leaves") == null ? new JSONArray() : data.optJSONArray("leaves");
                    owned = data.optJSONObject("owned") == null ? new JSONObject() : data.optJSONObject("owned");
                    bubbles = data.optJSONArray("bubbles") == null ? new JSONArray() : data.optJSONArray("bubbles");
                    dayLeaves = data.optJSONArray("dayLeaves") == null ? new JSONArray() : data.optJSONArray("dayLeaves");
                    weekLeaves = data.optJSONArray("weekLeaves") == null ? new JSONArray() : data.optJSONArray("weekLeaves");
                    monthLeaves = data.optJSONArray("monthLeaves") == null ? new JSONArray() : data.optJSONArray("monthLeaves");
                    yearLeaves = data.optJSONArray("yearLeaves") == null ? new JSONArray() : data.optJSONArray("yearLeaves");
                    int stage = data.optInt("stage", 0);
                    roomStage = stage;
                    treeView.setTree(stage, leaves, planted);
                    treeView.setOwned(owned);
                    treeView.setMood(data.optInt("mood", 70));
                    treeView.setBubbles(new JSONArray());
                    moodView.setHistory(data.optJSONArray("moodHistory"));
                    waterButton.setVisibility(planted ? View.GONE : View.VISIBLE);
                });
            } catch (Exception e) {
                main.post(() -> Toast.makeText(this, "树暂时打不开", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void water() {
        waterButton.setEnabled(false);
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)new URL(base() + "/api/tree/water").openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                c.setRequestProperty("Authorization", "Bearer " + token());
                c.getOutputStream().write("{}".getBytes("UTF-8"));
                c.getResponseCode();
                c.disconnect();
                main.post(() -> {
                    planted = true;
                    waterButton.setVisibility(View.GONE);
                    treeView.revealSprout();
                    Toast.makeText(this, "发芽啦", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                main.post(() -> {
                    waterButton.setEnabled(true);
                    Toast.makeText(this, "再试一次", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showYearReport(JSONObject year) {
        String titleText = year.optString("title", "这一年");
        int total = year.optInt("count", 0);
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(0xFFFFF7EF);
        ScrollView scroll = new ScrollView(this);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(18), dp(20), dp(18), dp(110));
        scroll.addView(column);

        LinearLayout cover = new LinearLayout(this);
        cover.setOrientation(LinearLayout.VERTICAL);
        cover.setPadding(dp(18), dp(18), dp(18), dp(16));
        GradientDrawable coverBg = new GradientDrawable();
        coverBg.setCornerRadius(dp(20));
        coverBg.setColor(0xFFFFFDFB);
        coverBg.setStroke(dp(1), 0x33C9A45C);
        cover.setBackground(coverBg);
        TextView coverYear = new TextView(this);
        coverYear.setText(titleText);
        coverYear.setTextSize(40);
        coverYear.setTextColor(0xFF5A4650);
        coverYear.setGravity(Gravity.CENTER);
        cover.addView(coverYear);
        TextView coverSub = new TextView(this);
        coverSub.setText("和团子一起的这一年");
        coverSub.setTextSize(13);
        coverSub.setTextColor(0xFFA07A7A);
        coverSub.setGravity(Gravity.CENTER);
        coverSub.setPadding(0, dp(2), 0, dp(8));
        cover.addView(coverSub);
        int days = year.optInt("days", 0);
        TextView coverStats = new TextView(this);
        coverStats.setText(total + " 片叶子" + (days > 0 ? " · " + days + " 天有记忆" : ""));
        coverStats.setTextSize(12);
        coverStats.setTextColor(0xFF8A5A5A);
        coverStats.setGravity(Gravity.CENTER);
        cover.addView(coverStats);
        column.addView(cover, new LinearLayout.LayoutParams(-1, -2));

        TextView report = new TextView(this);
        report.setText(year.optString("report", "这一年 · " + total + " 片叶子"));
        report.setTextSize(12);
        report.setTextColor(0xFF8A5A5A);
        report.setLineSpacing(dp(3), 1f);
        report.setPadding(0, dp(8), 0, dp(14));
        column.addView(report);

        JSONArray months = year.optJSONArray("children");
        if (months != null) {
            LinearLayout row = null;
            for (int i = 0; i < months.length(); i++) {
                JSONObject month = months.optJSONObject(i);
                if (month == null) continue;
                if (row == null || row.getChildCount() == 3) {
                    row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    column.addView(row);
                }
                TextView card = new TextView(this);
                card.setText(month.optString("title", "月份") + "\n" + month.optInt("count", 0) + " 片");
                card.setTextSize(12);
                card.setGravity(Gravity.CENTER);
                card.setTextColor(0xFF6B4A4A);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(14));
                bg.setColor(0xFFFFFDFB);
                bg.setStroke(dp(1), 0x22C9A45C);
                card.setBackground(bg);
                card.setPadding(dp(4), dp(8), dp(4), dp(8));
                final JSONObject target = month;
                card.setOnClickListener(v -> showMonthReport(target));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(72), 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                row.addView(card, lp);
            }
        }

        overlay.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        TextView back = new TextView(this);
        back.setText("‹ 返回");
        back.setTextSize(15);
        back.setGravity(Gravity.CENTER);
        back.setTextColor(0xFF6B4A4A);
        back.setBackgroundColor(0xCCFFFDFB);
        back.setOnClickListener(v -> closeLeafBook());
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-1, dp(50),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bp.leftMargin = dp(18);
        bp.rightMargin = dp(18);
        bp.bottomMargin = dp(34);
        overlay.addView(back, bp);

        leafBookOverlay = overlay;
        leafBookStack.add(overlay);
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showMonthReport(JSONObject month) {
        String date = month.optString("date", "");
        String[] parts = date.split("-");
        int year = parts.length > 0 ? parseInt(parts[0], 2026) : 2026;
        int mon = parts.length > 1 ? parseInt(parts[1], 1) : 1;
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(0xFFFFF8FA);
        ScrollView scroll = new ScrollView(this);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(18), dp(18), dp(18), dp(110));
        scroll.addView(column);

        TextView title = new TextView(this);
        title.setText(year + " 年 " + mon + " 月");
        title.setTextSize(22);
        title.setTextColor(0xFF5A4650);
        column.addView(title);

        TextView report = new TextView(this);
        int total = month.optInt("count", 0);
        report.setText(month.optString("report", "本月 · " + total + " 片叶子"));
        report.setTextSize(12);
        report.setTextColor(0xFF8A5A5A);
        report.setLineSpacing(dp(3), 1f);
        report.setPadding(0, dp(8), 0, dp(12));
        column.addView(report);

        String[] week = {"一", "二", "三", "四", "五", "六", "日"};
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        for (String day : week) {
            TextView cell = new TextView(this);
            cell.setText(day);
            cell.setTextSize(11);
            cell.setTextColor(0xFFA07A7A);
            cell.setGravity(Gravity.CENTER);
            header.addView(cell, new LinearLayout.LayoutParams(0, dp(28), 1f));
        }
        column.addView(header);

        java.util.Map<Integer, JSONObject> days = new java.util.HashMap<>();
        JSONArray children = month.optJSONArray("children");
        if (children != null) {
            for (int i = 0; i < children.length(); i++) {
                JSONObject day = children.optJSONObject(i);
                if (day == null) continue;
                String d = day.optString("date", "");
                if (d.length() >= 10) {
                    try { days.put(Integer.parseInt(d.substring(8, 10)), day); } catch (Exception ignored) { }
                }
            }
        }
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.clear();
        cal.set(year, mon - 1, 1);
        int first = cal.get(java.util.Calendar.DAY_OF_WEEK);
        int offset = (first + 5) % 7;
        int max = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        LinearLayout row = null;
        for (int i = 0; i < offset; i++) {
            if (row == null) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                column.addView(row);
            }
            row.addView(new TextView(this), new LinearLayout.LayoutParams(0, dp(44), 1f));
        }
        for (int d = 1; d <= max; d++) {
            if (row == null || row.getChildCount() == 7) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                column.addView(row);
            }
            TextView cell = new TextView(this);
            cell.setText(String.valueOf(d));
            cell.setTextSize(12);
            cell.setGravity(Gravity.CENTER);
            JSONObject day = days.get(d);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            if (day != null) {
                bg.setColor(0xFFFFE4EC);
                cell.setTextColor(0xFF9E5B70);
                final JSONObject target = day;
                cell.setOnClickListener(v -> {
                    JSONArray leavesOfDay = target.optJSONArray("children");
                    if (leavesOfDay != null && leavesOfDay.length() > 0) {
                        showLeafBook(leavesOfDay, target.optString("title", "这一天"));
                    }
                });
            } else {
                bg.setColor(0x00000000);
                cell.setTextColor(0xFF9A8A8A);
            }
            cell.setBackground(bg);
            row.addView(cell, new LinearLayout.LayoutParams(0, dp(44), 1f));
        }
        overlay.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        TextView back = new TextView(this);
        back.setText("‹ 返回");
        back.setTextSize(15);
        back.setGravity(Gravity.CENTER);
        back.setTextColor(0xFF6B4A4A);
        back.setBackgroundColor(0xCCFFFDFB);
        back.setOnClickListener(v -> closeLeafBook());
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-1, dp(50),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bp.leftMargin = dp(18);
        bp.rightMargin = dp(18);
        bp.bottomMargin = dp(34);
        overlay.addView(back, bp);

        leafBookOverlay = overlay;
        leafBookStack.add(overlay);
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
    }

    private int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s); } catch (Exception e) { return fallback; }
    }

    private void closeLeafBook() {
        if (!leafBookStack.isEmpty()) {
            View top = leafBookStack.remove(leafBookStack.size() - 1);
            root.removeView(top);
        }
        leafBookOverlay = leafBookStack.isEmpty() ? null : leafBookStack.get(leafBookStack.size() - 1);
    }

    @Override
    public void onBackPressed() {
        if (leafBookOverlay != null) {
            closeLeafBook();
            return;
        }
        super.onBackPressed();
    }

    private Bitmap birthdayCakeBitmap(String date) {
        String key;
        if (date != null && date.endsWith("-11-25")) key = "cake25";
        else if (date != null && date.endsWith("-11-26")) key = "cake26";
        else return null;
        Bitmap cached = leafCache.get(key);
        if (cached != null) return cached;
        try (InputStream in = getAssets().open("birthday_cake_" + (key.equals("cake25") ? "25" : "26") + ".png")) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap != null) leafCache.put(key, bitmap);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    private Bitmap leafBitmap(String color) {
        String key = color == null || color.isEmpty() ? "green" : color;
        Bitmap cached = leafCache.get(key);
        if (cached != null) return cached;
        try (InputStream in = getAssets().open("leaf_" + key + ".png")) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap != null) leafCache.put(key, bitmap);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    private void showLeafBook() {
        JSONArray groups = yearLeaves.length() > 0 ? yearLeaves
                : monthLeaves.length() > 0 ? monthLeaves
                : weekLeaves.length() > 0 ? weekLeaves : dayLeaves;
        showLeafBook(groups, "叶子册");
    }

    private void showLeafBook(JSONArray groups, String title) {
        FrameLayout book = new FrameLayout(this);
        book.setBackgroundColor(0xFFFFF8FA);
        LeafBookView view = new LeafBookView(this, leaves, groups);
        view.setOnLeaf(this::showLeaf);
        book.addView(view, new FrameLayout.LayoutParams(-1, -1));

        TextView bookTitle = new TextView(this);
        bookTitle.setText(title);
        bookTitle.setTextSize(18);
        bookTitle.setTextColor(0xFF6B4A4A);
        bookTitle.setPadding(dp(18), dp(18), dp(18), dp(8));
        book.addView(bookTitle);

        TextView bookClose = new TextView(this);
        bookClose.setText("×");
        bookClose.setTextSize(24);
        bookClose.setTextColor(0xFF8A5A5A);
        bookClose.setPadding(dp(12), dp(8), dp(18), dp(8));
        bookClose.setOnClickListener(v -> closeLeafBook());
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(-2, -2,
                android.view.Gravity.TOP | android.view.Gravity.END);
        book.addView(bookClose, closeParams);

        TextView back = new TextView(this);
        back.setText("‹ 返回");
        back.setTextSize(13);
        back.setTextColor(0xFF8A5A5A);
        back.setPadding(dp(16), dp(10), dp(16), dp(10));
        back.setOnClickListener(v -> closeLeafBook());
        FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(-2, -2,
                android.view.Gravity.TOP | android.view.Gravity.START);
        backParams.leftMargin = dp(14);
        backParams.bottomMargin = dp(14);
        book.addView(back, backParams);

        leafBookOverlay = book;
        leafBookStack.add(book);
        root.addView(book, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showLeaf(JSONObject leaf) {
        if (leaf == null) return;
        String leafType = leaf.optString("type");
        JSONArray children = leaf.optJSONArray("children");
        if ("year".equals(leafType)) {
            showYearReport(leaf);
            return;
        }
        if ("month".equals(leafType)) {
            showMonthReport(leaf);
            return;
        }
        if (children != null && children.length() > 0
                && ("year".equals(leafType) || "week".equals(leafType) || "day".equals(leafType))) {
            showLeafBook(children, leaf.optString("title", "回忆"));
            return;
        }
        String title = leaf.optString("title", "一片回忆");
        String text = leaf.optString("text", "");
        String date = leaf.optString("date", "");
        if (date.length() > 10) date = date.substring(0, 10);
        if (children != null && children.length() > 0) {
            StringBuilder extra = new StringBuilder(text);
            for (int i = 0; i < Math.min(children.length(), 6); i++) {
                JSONObject child = children.optJSONObject(i);
                if (child == null) continue;
                extra.append("\n· ").append(child.optString("title", "一件小事"));
            }
            text = extra.toString();
        }
        String message = (text.isEmpty() ? "" : text + "\n\n") + date;
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message.trim())
                .setPositiveButton("收好", null)
                .show();
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    private class LeafBookView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final JSONArray items;
        private float scroll;
        private float lastY;
        private boolean moved;
        private final List<LeafHit> hits = new ArrayList<>();
        private final List<LeafHit> bubbleHits = new ArrayList<>();
        private JSONArray bubbles = new JSONArray();
        private java.util.function.Consumer<JSONObject> onLeaf;
        private final int row = dp(96);
        private final JSONArray days;

        LeafBookView(Context context, JSONArray items, JSONArray days) {
            super(context);
            this.items = items == null ? new JSONArray() : items;
            this.days = days == null ? new JSONArray() : days;
            setBackgroundColor(0xFFFFF8FA);
        }

        void setOnLeaf(java.util.function.Consumer<JSONObject> callback) {
            onLeaf = callback;
        }

        private int worldHeight() {
            int count = days.length() > 0 ? days.length() : items.length();
            int step = days.length() > 0 ? dp(132) : row;
            return Math.max(getHeight(), count * step + dp(190));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            int wh = worldHeight();
            canvas.save();
            canvas.translate(0, -scroll);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(0xFFE6C9C9);
            float cx = w / 2f;
            canvas.drawLine(cx, dp(80), cx, wh - dp(70), paint);
            hits.clear();
            if (days.length() > 0) {
                int step = dp(132);
                for (int i = 0; i < days.length(); i++) {
                    JSONObject day = days.optJSONObject(i);
                    if (day == null) continue;
                    float y = dp(96) + i * step;
                    boolean left = i % 2 == 0;
                    float x = left ? cx - dp(92) : cx + dp(92);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1));
                    paint.setColor(0xFFE6C9C9);
                    canvas.drawLine(cx, y, x, y, paint);
                    String color = day.optString("color", "green");
                    String dayDate = day.optString("date", "");
                    Bitmap leaf = TreeActivity.this.leafBitmap(color);
                    Bitmap cake = TreeActivity.this.birthdayCakeBitmap(dayDate);
                    if (cake != null) {
                        canvas.drawBitmap(cake, null, new RectF(x - dp(20), y - dp(20), x + dp(20), y + dp(20)), paint);
                    } else if (leaf != null) {
                        canvas.drawBitmap(leaf, null, new RectF(x - dp(24), y - dp(18), x + dp(24), y + dp(18)), paint);
                    }
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(0xFF8A5A5A);
                    paint.setTextSize(dp(9));
                    String date = day.optString("date", "");
                    canvas.drawText(date, left ? x + dp(32) : x - dp(32) - paint.measureText(date), y - dp(20), paint);
                    paint.setColor(0xFF6B4A4A);
                    String type = day.optString("type", "");
                    String title = day.optString("title", "");
                    if (title.length() > 10) title = title.substring(0, 10);
                    if ("year".equals(type) || "month".equals(type)) {
                        paint.setTextSize(dp(13));
                        canvas.drawText(title, left ? x + dp(34) : x - dp(34) - paint.measureText(title), y + dp(2), paint);
                        int total = day.optInt("count", 0);
                        if (total > 0) {
                            paint.setTextSize(dp(9));
                            paint.setColor(0xFFB08A9A);
                            canvas.drawText(total + " 片", left ? x + dp(34) : x - dp(34) - paint.measureText(total + " 片"), y + dp(18), paint);
                        }
                    } else {
                        paint.setTextSize(dp(11));
                        if (title.length() > 8) title = title.substring(0, 8);
                        drawVerticalText(canvas, title, left ? x + dp(32) : x - dp(42), y - dp(6), paint);
                        int total = day.optInt("count", 0);
                        if (total > 0) {
                            paint.setTextSize(dp(9));
                            paint.setColor(0xFFB08A9A);
                            canvas.drawText(total + " 片", left ? x + dp(32) : x - dp(32) - paint.measureText(total + " 片"), y + dp(18), paint);
                        }
                    }
                    JSONArray children = day.optJSONArray("children");
                    int dots = children == null ? 0 : Math.min(children.length(), 5);
                    for (int d = 0; d < dots; d++) {
                        paint.setStyle(Paint.Style.FILL);
                        paint.setColor(0xFFD9B8BC);
                        canvas.drawCircle(x + (left ? dp(62) : -dp(62)), y + dp(4) + d * dp(7), dp(2), paint);
                    }
                    hits.add(new LeafHit(new RectF(x - dp(30), y - dp(24), x + dp(30), y + dp(24)), day));
                }
                canvas.restore();
                return;
            }
            if (items.length() == 0) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFFB08A9A);
                paint.setTextSize(dp(12));
                canvas.drawText("还没有叶子", cx - dp(34), h / 2f, paint);
                canvas.restore();
                return;
            }
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(items.length() - 1 - i);
                if (item == null) continue;
                float y = dp(92) + i * row;
                boolean left = i % 2 == 0;
                float x = left ? cx - dp(76) : cx + dp(76);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1));
                paint.setColor(0xFFE6C9C9);
                canvas.drawLine(cx, y, x, y, paint);
                String color = item.optString("color", "green");
                paint.setStyle(Paint.Style.FILL);
                Bitmap leaf = TreeActivity.this.leafBitmap(color);
                if (leaf != null) {
                    canvas.drawBitmap(leaf, null, new RectF(x - dp(18), y - dp(14), x + dp(18), y + dp(14)), paint);
                } else {
                    paint.setColor(color.equals("gold") ? 0xFFF4D58A
                            : color.equals("pink") ? 0xFFF2AABB : 0xFF9FC79A);
                    canvas.drawOval(new RectF(x - dp(14), y - dp(9), x + dp(14), y + dp(9)), paint);
                }
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1));
                paint.setColor(0x665A4650);
                canvas.drawOval(new RectF(x - dp(14), y - dp(9), x + dp(14), y + dp(9)), paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFF8A5A5A);
                paint.setTextSize(dp(9));
                String date = item.optString("date", "");
                if (date.length() > 10) date = date.substring(0, 10);
                float dateX = left ? x + dp(24) : x - dp(24) - paint.measureText(date);
                canvas.drawText(date, dateX, y - dp(18), paint);
                paint.setColor(0xFF6B4A4A);
                paint.setTextSize(dp(11));
                String title = item.optString("title", "");
                if (title.length() > 7) title = title.substring(0, 7);
                drawVerticalText(canvas, title, left ? x + dp(24) : x - dp(34), y - dp(2), paint);
                hits.add(new LeafHit(new RectF(x - dp(24), y - dp(18), x + dp(24), y + dp(18)), item));
            }
            canvas.restore();
        }

        private void drawVerticalText(Canvas canvas, String text, float x, float y, Paint paint) {
            float step = paint.getTextSize() + dp(1);
            for (int i = 0; i < text.length(); i++) {
                canvas.drawText(text.substring(i, i + 1), x, y + i * step, paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastY = event.getY();
                    moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dy = lastY - event.getY();
                    if (Math.abs(dy) > dp(4)) moved = true;
                    scroll += dy;
                    scroll = Math.max(0, Math.min(worldHeight() - getHeight(), scroll));
                    lastY = event.getY();
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!moved) {
                        float y = event.getY() + scroll;
                        for (LeafHit hit : hits) {
                            if (hit.rect.contains(event.getX(), y)) {
                                if (onLeaf != null) onLeaf.accept(hit.leaf);
                                return true;
                            }
                        }
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    private class MoodCurveView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private JSONArray history = new JSONArray();

        MoodCurveView(Context context) {
            super(context);
        }

        void setHistory(JSONArray value) {
            history = value == null ? new JSONArray() : value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xE6FFFDFB);
            canvas.drawRoundRect(new RectF(dp(14), dp(2), w - dp(14), h - dp(2)), dp(18), dp(18), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(0x22A97C5B);
            canvas.drawRoundRect(new RectF(dp(14), dp(2), w - dp(14), h - dp(2)), dp(18), dp(18), paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFA07A7A);
            paint.setTextSize(dp(10));
            canvas.drawText("最近的心情", dp(28), dp(20), paint);

            int count = history.length();
            int mood = 70;
            if (count > 0) {
                JSONObject last = history.optJSONObject(count - 1);
                if (last != null) mood = Math.max(0, Math.min(100, last.optInt("mood", 70)));
            }
            String word;
            String note;
            if (count == 0) {
                word = "今天心情 · 还不知道";
                note = "再陪它几天，就能看出变化。";
            } else if (mood < 35) {
                word = "今天心情 · 有点低落";
                note = "抱一抱，或者陪它玩一会儿。";
            } else if (mood < 55) {
                word = "今天心情 · 有点想你";
                note = "它没有生气，只是安静了一点。";
            } else if (mood < 75) {
                word = "今天心情 · 平静";
                note = "像一朵慢慢飘着的云。";
            } else {
                word = "今天心情 · 很好";
                note = "今天也被你照顾得很好。";
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFF6B4A4A);
            paint.setTextSize(dp(15));
            canvas.drawText(word, dp(28), dp(48), paint);
            paint.setColor(0xFFA07A7A);
            paint.setTextSize(dp(10));
            canvas.drawText(note, dp(28), dp(70), paint);
        }
    }

    private static class LeafHit {
        final RectF rect;
        final JSONObject leaf;
        LeafHit(RectF rect, JSONObject leaf) {
            this.rect = rect;
            this.leaf = leaf;
        }
    }

    private class TreeView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Bitmap tree;
        private int stage;
        private JSONArray items = new JSONArray();
        private boolean planted;
        private float scroll;
        private float scale = 1f;
        private float seedDrop = 1f;
        private float treeAlpha = 1f;
        private String lastTreeAsset = "";
        private JSONObject owned = new JSONObject();
        private Bitmap petBitmap;
        private Bitmap rideBitmap;
        private Bitmap swingBitmap;
        private boolean hasSwing;
        private boolean hasBall;
        private boolean hasWand;
        private Bitmap ballBitmap;
        private Bitmap wandBitmap;
        private final RectF swingRect = new RectF();
        private final RectF ballRect = new RectF();
        private final RectF wandRect = new RectF();
        private final java.util.Map<String, Bitmap> roomBitmaps = new java.util.HashMap<>();
        private final java.util.Map<String, RectF> roomRects = new java.util.HashMap<>();
        private final java.util.Map<String, float[]> roomPos = new java.util.HashMap<>();
        private final java.util.Map<String, Float> roomScale = new java.util.HashMap<>();
        private String roomDragId = null;
        private String roomScaleId = null;
        private java.util.function.Consumer<String> onRoomTap;
        private String toyScaleId = null;
        private int roomMood = 70;
        private float swingScale = 1f;
        private float ballScale = 1f;
        private float wandScale = 1f;
        private boolean childRoom = true;
        private boolean simpleTree = true;
        private static final String[] ROOM_IDS = {
                "cloud_bed", "cloud_table", "cloud_bookshelf", "cloud_window"
        };
        private String dragToy;
        private final RectF petRect = new RectF();
        private boolean dragPet;
        private float petX = -1f;
        private float petY = -1f;
        private float dragLastX;
        private float dragLastY;
        private float toySwingX = -1f;
        private float toySwingY = -1f;
        private float toyBallX = -1f;
        private float toyBallY = -1f;
        private float toyWandX = -1f;
        private float toyWandY = -1f;
        private String playingToy = "";
        private long playingUntil = 0L;
        private float newLeaf = 1f;
        private int previousLeafCount = -1;
        private float lastY;
        private boolean moved;
        private final List<LeafHit> hits = new ArrayList<>();
        private final List<LeafHit> bubbleHits = new ArrayList<>();
        private JSONArray bubbles = new JSONArray();
        private java.util.function.Consumer<JSONObject> onLeaf;
        private final ScaleGestureDetector scaleDetector;
        private final GestureDetector gestureDetector;

        TreeView(Context context) {
            super(context);
            setFocusable(true);
            setBackgroundColor(0xFFFFF8FA);
            scaleDetector = new ScaleGestureDetector(context,
                    new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                        @Override
                        public boolean onScale(ScaleGestureDetector detector) {
                            if (toyScaleId != null) {
                                if ("swing".equals(toyScaleId)) swingScale = Math.max(0.5f, Math.min(2.2f, swingScale * detector.getScaleFactor()));
                                else if ("ball".equals(toyScaleId)) ballScale = Math.max(0.5f, Math.min(2.2f, ballScale * detector.getScaleFactor()));
                                else wandScale = Math.max(0.5f, Math.min(2.2f, wandScale * detector.getScaleFactor()));
                                invalidate();
                                return true;
                            }
                            if (roomScaleId != null) {
                                float next = roomScale.getOrDefault(roomScaleId, 1f) * detector.getScaleFactor();
                                roomScale.put(roomScaleId, Math.max(0.5f, Math.min(2.2f, next)));
                                invalidate();
                                return true;
                            }
                            scale = Math.max(0.8f, Math.min(2f, scale * detector.getScaleFactor()));
                            clampScroll();
                            invalidate();
                            return true;
                        }
                    });
            gestureDetector = new GestureDetector(context,
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDoubleTap(MotionEvent e) {
                            scale = 1f;
                            scrollToBottom();
                            invalidate();
                            return true;
                        }
                    });
        }

        void setOnLeaf(java.util.function.Consumer<JSONObject> callback) {
            onLeaf = callback;
        }

        void setTree(int stage, JSONArray items, boolean planted) {
            int oldCount = this.items == null ? 0 : this.items.length();
            int newCount = items == null ? 0 : items.length();
            this.stage = stage;
            this.items = items == null ? new JSONArray() : items;
            this.planted = planted;
            if (oldCount > 0 && newCount > oldCount) {
                this.newLeaf = 0f;
                ValueAnimator grow = ValueAnimator.ofFloat(0f, 1f);
                grow.setDuration(700L);
                grow.addUpdateListener(a -> {
                    this.newLeaf = (float)a.getAnimatedValue();
                    invalidate();
                });
                grow.start();
            } else {
                this.newLeaf = 1f;
            }
            String season;
            int month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1;
            if (month >= 3 && month <= 5) season = "spring";
            else if (month >= 6 && month <= 8) season = "summer";
            else if (month >= 9 && month <= 11) season = "autumn";
            else season = "winter";
            String seasonal = stage >= 3 ? "tree_" + season + "_adult.png"
                    : stage >= 2 ? "tree_" + season + "_sapling.png" : "";
            String chosen = seasonal;
            this.tree = seasonal.isEmpty() ? null : load(seasonal);
            if (this.tree == null) {
                chosen = stage >= 3 ? "tree_adult.png" : stage >= 2 ? "tree_sapling.png"
                        : stage >= 1 ? "tree_sprout.png" : "tree_seed.png";
                this.tree = load(chosen);
            }
            boolean changed = !chosen.equals(this.lastTreeAsset);
            this.lastTreeAsset = chosen;
            if (changed && oldCount >= 0) {
                this.treeAlpha = 0f;
                ValueAnimator fade = ValueAnimator.ofFloat(0f, 1f);
                fade.setDuration(650L);
                fade.addUpdateListener(a -> {
                    this.treeAlpha = (float)a.getAnimatedValue();
                    invalidate();
                });
                fade.start();
            } else {
                this.treeAlpha = 1f;
            }
            scrollToTree();
            post(this::scrollToTree);
            if (!planted && stage == 0) {
                seedDrop = 0f;
                ValueAnimator drop = ValueAnimator.ofFloat(0f, 1f);
                drop.setDuration(900L);
                drop.addUpdateListener(a -> {
                    seedDrop = (float)a.getAnimatedValue();
                    invalidate();
                });
                drop.start();
            } else {
                seedDrop = 1f;
            }
            invalidate();
        }

        void scrollToRoot() {
            scroll = 0f;
            invalidate();
        }

        void scrollToTree() {
            scroll = 0f;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (tree != null) {
                scrollToTree();
            }
        }

        void scrollToCanopy() {
            scroll = 0f;
            invalidate();
        }

        void setBubbles(JSONArray value) {
            this.bubbles = value == null ? new JSONArray() : value;
            invalidate();
        }

        void setOnRoomTap(java.util.function.Consumer<String> callback) {
            this.onRoomTap = callback;
        }

        void setSimpleTree(boolean value) {
            this.simpleTree = value;
            this.childRoom = !value;
            invalidate();
        }

        void setMood(int value) {
            this.roomMood = value;
            invalidate();
        }

        void setOwned(JSONObject value) {
            this.owned = value == null ? new JSONObject() : value;
            this.hasSwing = this.owned.optInt("swing", 0) > 0;
            this.hasBall = this.owned.optInt("ball", 0) > 0;
            this.hasWand = this.owned.optInt("wand", 0) > 0;
            this.ballBitmap = this.hasBall ? load("ball.png") : null;
            this.wandBitmap = this.hasWand ? load("wand.png") : null;
            String suffix = stage == 1 ? "_baby" : (stage >= 3 ? "_adult" : "");
            this.petBitmap = load(stage == 1 ? "bunny.png" : stage >= 3 ? "adult.png" : "girl.png");
            this.rideBitmap = this.hasSwing ? load("action_swing" + suffix + ".png") : null;
            this.swingBitmap = this.hasSwing ? load("swing.png") : null;
            SharedPreferences toyPrefs = getContext().getSharedPreferences("tree", Context.MODE_PRIVATE);
            if (toyPrefs.contains("swingX")) toySwingX = toyPrefs.getFloat("swingX", -1f);
            if (toyPrefs.contains("swingY")) toySwingY = toyPrefs.getFloat("swingY", -1f);
            if (toyPrefs.contains("ballX")) toyBallX = toyPrefs.getFloat("ballX", -1f);
            if (toyPrefs.contains("ballY")) toyBallY = toyPrefs.getFloat("ballY", -1f);
            if (toyPrefs.contains("wandX")) toyWandX = toyPrefs.getFloat("wandX", -1f);
            if (toyPrefs.contains("wandY")) toyWandY = toyPrefs.getFloat("wandY", -1f);
            if (toyPrefs.contains("petX")) petX = toyPrefs.getFloat("petX", -1f);
            if (toyPrefs.contains("petY")) petY = toyPrefs.getFloat("petY", -1f);
            swingScale = toyPrefs.getFloat("swingScale", 1f);
            ballScale = toyPrefs.getFloat("ballScale", 1f);
            wandScale = toyPrefs.getFloat("wandScale", 1f);
            this.roomBitmaps.clear();
            this.roomRects.clear();
            this.roomPos.clear();
            this.roomScale.clear();
            for (String id : ROOM_IDS) {
                if (this.owned.optInt(id, 0) <= 0) continue;
                Bitmap bmp = load(roomAsset(id));
                if (bmp == null) continue;
                this.roomBitmaps.put(id, bmp);
                this.roomPos.put(id, new float[]{
                        toyPrefs.getFloat("room_" + id + "_x", -1f),
                        toyPrefs.getFloat("room_" + id + "_y", -1f)
                });
                this.roomScale.put(id, toyPrefs.getFloat("room_" + id + "_scale", 1f));
            }
            invalidate();
        }

        private String roomAsset(String id) {
            if ("cloud_bed".equals(id)) return "prop_cloud_bed.png";
            if ("cloud_table".equals(id)) return "prop_cloud_table.png";
            if ("cloud_bookshelf".equals(id)) return "prop_cloud_bookshelf.png";
            if ("cloud_window".equals(id)) return "prop_cloud_window.png";
            return "";
        }

        private String roomName(String id) {
            if ("cloud_bed".equals(id)) return "小床";
            if ("cloud_table".equals(id)) return "小桌";
            if ("cloud_bookshelf".equals(id)) return "书架";
            if ("cloud_window".equals(id)) return "窗";
            return "道具";
        }

        boolean hasRoomItem(String id) {
            return this.roomBitmaps.containsKey(id);
        }

        void placeRoomItem(String id) {
            Bitmap bmp = load(roomAsset(id));
            if (bmp == null) return;
            this.roomBitmaps.put(id, bmp);
            this.roomPos.put(id, new float[]{-1f, -1f});
            this.roomScale.put(id, 1f);
            saveRoomPositions();
            invalidate();
        }

        void playRoomItem(String id) {
            RectF r = this.roomRects.get(id);
            if (r == null) return;
            this.petX = r.centerX() - TreeActivity.this.dp(40);
            this.petY = Math.max(TreeActivity.this.dp(40), r.top - TreeActivity.this.dp(60));
            this.playingToy = "";
            saveToyPositions();
            invalidate();
        }

        void removeRoomItem(String id) {
            this.roomBitmaps.remove(id);
            this.roomPos.remove(id);
            this.roomScale.remove(id);
            this.roomRects.remove(id);
            saveRoomPositions();
            invalidate();
        }

        private void saveRoomPositions() {
            SharedPreferences.Editor editor = getContext()
                    .getSharedPreferences("tree", Context.MODE_PRIVATE).edit();
            for (String id : ROOM_IDS) {
                float[] p = this.roomPos.get(id);
                if (p == null) {
                    editor.remove("room_" + id + "_x");
                    editor.remove("room_" + id + "_y");
                    editor.remove("room_" + id + "_scale");
                    continue;
                }
                editor.putFloat("room_" + id + "_x", p[0]);
                editor.putFloat("room_" + id + "_y", p[1]);
                editor.putFloat("room_" + id + "_scale", this.roomScale.getOrDefault(id, 1f));
            }
            editor.apply();
        }

        void revealSprout() {
            seedDrop = 1f;
            stage = Math.max(1, stage);
            tree = load("tree_sprout.png");
            scale = 1f;
            scrollToBottom();
            invalidate();
        }

        private Bitmap load(String name) {
            try (InputStream in = getAssets().open(name)) {
                return BitmapFactory.decodeStream(in);
            } catch (Exception e) {
                return null;
            }
        }

        private int worldHeight() {
            return getHeight();
        }

        private void scrollToBottom() {
            scroll = Math.max(0, worldHeight() - getHeight());
            clampScroll();
            invalidate();
        }

        private void clampScroll() {
            float max = Math.max(0, worldHeight() - getHeight());
            scroll = Math.max(0, Math.min(max, scroll));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            paint.setShader(new LinearGradient(0, 0, 0, h,
                    new int[]{0xFFFFF5F8, 0xFFFFFDF8, 0xFFF9F0E8},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);

            canvas.save();
            canvas.translate(0, -scroll);
            int wh = worldHeight();
            int groundY = Math.round(h * 0.74f);
            float groundWidth = w * 0.82f;
            float groundLeft = (w - groundWidth) / 2f;
            paint.setColor(0xFFF1E2E3);
            canvas.drawOval(new RectF(groundLeft, groundY, groundLeft + groundWidth, groundY + dp(54)), paint);
            paint.setColor(0xFFFFFBFA);
            canvas.drawOval(new RectF(groundLeft + dp(12), groundY - dp(8),
                    groundLeft + groundWidth - dp(12), groundY + dp(38)), paint);

            if (tree == null) {
                canvas.restore();
                return;
            }
            float tw = w * (stage >= 2 ? 0.92f : 0.72f) * scale;
            float th = tw * tree.getHeight() / tree.getWidth();
            float left = (w - tw) / 2f;
            float top = groundY - th + dp(4);
            if (stage == 0 && seedDrop < 1f) {
                top -= (1f - seedDrop) * dp(260);
            }
            paint.setAlpha((int)(255 * this.treeAlpha));
            canvas.drawBitmap(tree, null, new RectF(left, top, left + tw, top + th), paint);
            paint.setAlpha(255);
            hits.clear();
            if (stage >= 2 && items.length() > 0) {
                int count = Math.min(items.length(), 6);
                int offset = Math.max(0, items.length() - count);
                for (int i = 0; i < count; i++) {
                    JSONObject item = items.optJSONObject(offset + i);
                    if (item == null) continue;
                    float fx = 0.18f + ((i * 37) % 64) / 100f;
                    float fy = 0.18f + ((i * 53) % 58) / 100f;
                    float x = left + tw * fx;
                    float y = top + th * fy;
                    String color = item.optString("color", "green");
                    boolean newest = i == count - 1 && this.newLeaf < 1f;
                    float grow = newest ? 0.35f + 0.65f * this.newLeaf : 1f;
                    if (newest) {
                        paint.setColor(0x33F2AABB);
                        canvas.drawCircle(x, y, dp(16) * grow, paint);
                    }
                    Bitmap leaf = TreeActivity.this.leafBitmap(color);
                    if (leaf != null) {
                        canvas.drawBitmap(leaf, null, new RectF(x - dp(10) * grow, y - dp(8) * grow,
                                x + dp(10) * grow, y + dp(8) * grow), paint);
                    } else {
                        paint.setColor(color.equals("gold") ? 0xFFF4D58A
                                : color.equals("pink") ? 0xFFF2AABB : 0xFF9FC79A);
                        paint.setStyle(Paint.Style.FILL);
                        canvas.drawOval(new RectF(x - dp(7) * grow, y - dp(4) * grow,
                                x + dp(7) * grow, y + dp(4) * grow), paint);
                    }
                    paint.setColor(0x665A4650);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1));
                    canvas.drawOval(new RectF(x - dp(7), y - dp(4), x + dp(7), y + dp(4)), paint);
                    hits.add(new LeafHit(new RectF(x - dp(12), y - dp(12), x + dp(12), y + dp(12)), item));
                }
            }
            inpaintLeaves(canvas, left, top, tw, th);
            if (!childRoom && !simpleTree) {
            int roomIndex = 0;
            for (String id : ROOM_IDS) {
                Bitmap bmp = this.roomBitmaps.get(id);
                if (bmp == null) continue;
                float base = tw * ("cloud_bed".equals(id) ? 0.28f
                        : "cloud_table".equals(id) ? 0.20f
                        : "cloud_bookshelf".equals(id) ? 0.22f : 0.20f);
                float rw = base * this.roomScale.getOrDefault(id, 1f);
                float rh = rw * bmp.getHeight() / Math.max(1, bmp.getWidth());
                float[] p = this.roomPos.get(id);
                float rx = p != null && p[0] >= 0 ? p[0]
                        : left + tw * (0.06f + 0.23f * roomIndex);
                float ry = p != null && p[1] >= 0 ? p[1]
                        : groundY - rh + dp(6) - roomIndex * dp(6);
                canvas.drawBitmap(bmp, null, new RectF(rx, ry, rx + rw, ry + rh), paint);
                RectF rect = new RectF(rx - dp(14), ry - dp(14),
                        rx + rw + dp(14), ry + rh + dp(14));
                this.roomRects.put(id, rect);
                roomIndex++;
            }
            }
            boolean playing = !playingToy.isEmpty() && SystemClock.uptimeMillis() < playingUntil;
            boolean playSwing = playing && "swing".equals(playingToy);
            Bitmap actor = childRoom ? null : playSwing && this.rideBitmap != null ? this.rideBitmap : this.petBitmap;
            float actorScale = playSwing ? swingScale
                    : "ball".equals(playingToy) ? ballScale
                    : "wand".equals(playingToy) ? wandScale : 1f;
            float ah = th * (playSwing ? 0.26f : 0.30f) * actorScale;
            float aw = actor == null ? 0 : ah * actor.getWidth() / actor.getHeight();
            float ax = petX >= 0 ? petX : left + tw * 0.30f;
            float ay = petY >= 0 ? petY : groundY - ah + dp(8);
            paint.setAlpha(255);
            if (playSwing) {
                ax = toySwingX >= 0 ? toySwingX : left + tw * 0.10f;
                ay = toySwingY >= 0 ? toySwingY : groundY - ah;
            } else if (playing && ("ball".equals(playingToy) || "wand".equals(playingToy))) {
                float tx = "ball".equals(playingToy) ? toyBallX : toyWandX;
                float ty = "ball".equals(playingToy) ? toyBallY : toyWandY;
                ax = tx >= 0 ? tx : left + tw * 0.65f;
                ay = (ty >= 0 ? ty : groundY - ah) + (float)Math.sin(SystemClock.uptimeMillis() / 120.0) * dp(4);
            }
            if (actor != null && roomMood >= 30) {
                canvas.save();
                if (playSwing) {
                    float phase = (float)Math.sin(SystemClock.uptimeMillis() / 700.0);
                    canvas.rotate(phase * 3.5f, ax + aw / 2, ay);
                }
                canvas.drawBitmap(actor, null, new RectF(ax, ay, ax + aw, ay + ah), paint);
                petRect.set(ax - dp(10), ay - dp(10), ax + aw + dp(10), ay + ah + dp(10));
                if (playSwing) swingRect.set(ax - dp(12), ay - dp(12), ax + aw + dp(12), ay + ah + dp(12));
                canvas.restore();
            }
            if (actor == null || roomMood < 30) petRect.setEmpty();
            if (!simpleTree && !childRoom && this.hasSwing && this.swingBitmap != null && !playSwing) {
                float sw = tw * 0.18f * swingScale;
                float sh = sw * this.swingBitmap.getHeight() / this.swingBitmap.getWidth();
                float sx = toySwingX >= 0 ? toySwingX : left + tw * 0.08f;
                float sy = toySwingY >= 0 ? toySwingY : groundY - sh;
                canvas.drawBitmap(this.swingBitmap, null, new RectF(sx, sy, sx + sw, sy + sh), paint);
                swingRect.set(sx - dp(14), sy - dp(14), sx + sw + dp(14), sy + sh + dp(14));
            } else if (!this.hasSwing) {
                swingRect.setEmpty();
            }
            if (!simpleTree && !childRoom && this.hasBall && this.ballBitmap != null) {
                float bs = tw * 0.11f * ballScale;
                float bx = toyBallX >= 0 ? toyBallX : left + tw * 0.78f;
                float by = toyBallY >= 0 ? toyBallY : groundY - bs;
                canvas.drawBitmap(this.ballBitmap, null, new RectF(bx, by, bx + bs, by + bs), paint);
                ballRect.set(bx - dp(16), by - dp(16), bx + bs + dp(16), by + bs + dp(16));
            } else {
                ballRect.setEmpty();
            }
            if (!simpleTree && !childRoom && this.hasWand && this.wandBitmap != null) {
                float ws = tw * 0.10f * wandScale;
                float wx = toyWandX >= 0 ? toyWandX : left + tw * 0.08f;
                float wy = toyWandY >= 0 ? toyWandY : groundY - ws * 1.4f;
                canvas.drawBitmap(this.wandBitmap, null, new RectF(wx, wy, wx + ws * 0.7f, wy + ws * 1.4f), paint);
                wandRect.set(wx - dp(16), wy - dp(16), wx + ws + dp(16), wy + ws * 1.4f + dp(16));
            } else {
                wandRect.setEmpty();
            }
            bubbleHits.clear();
            int bubbleCount = Math.min(bubbles.length(), 3);
            for (int i = 0; i < bubbleCount; i++) {
                JSONObject bubble = bubbles.optJSONObject(i);
                if (bubble == null) continue;
                float bx = left + tw * (0.22f + 0.28f * i);
                float by = top + th * (0.20f + 0.06f * (i % 2));
                String size = bubble.optString("size", "small");
                float r = dp("large".equals(size) ? 20 : "medium".equals(size) ? 14 : 9);
                String color = bubble.optString("color", "green");
                int base = color.equals("gold") ? 0xFFE2B85E
                        : color.equals("pink") ? 0xFFD98C9A : 0xFF9FB99A;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor((base & 0x00FFFFFF) | 0x66000000);
                canvas.drawCircle(bx, by, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1));
                paint.setColor((base & 0x00FFFFFF) | 0xCC000000);
                canvas.drawCircle(bx, by, r, paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFFFFFFFF);
                canvas.drawCircle(bx - r * 0.3f, by - r * 0.3f, Math.max(dp(2), r * 0.18f), paint);
                bubbleHits.add(new LeafHit(new RectF(bx - r - dp(10), by - r - dp(10),
                        bx + r + dp(10), by + r + dp(10)), bubble));
            }
            if (bubbleCount > 0) postInvalidateDelayed(80L);
            if (playing) invalidate();
            canvas.restore();
        }

        private void saveToyPositions() {
            SharedPreferences.Editor editor = getContext().getSharedPreferences("tree", Context.MODE_PRIVATE).edit();
            editor.putFloat("swingX", toySwingX);
            editor.putFloat("swingY", toySwingY);
            editor.putFloat("ballX", toyBallX);
            editor.putFloat("ballY", toyBallY);
            editor.putFloat("wandX", toyWandX);
            editor.putFloat("wandY", toyWandY);
            editor.putFloat("petX", petX);
            editor.putFloat("petY", petY);
            editor.putFloat("swingScale", swingScale);
            editor.putFloat("ballScale", ballScale);
            editor.putFloat("wandScale", wandScale);
            editor.apply();
        }

        private void inpaintLeaves(Canvas canvas, float left, float top, float tw, float th) {
            // reserved for future leaf decorations
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            scaleDetector.onTouchEvent(event);
            gestureDetector.onTouchEvent(event);
            if (scaleDetector.isInProgress()) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragToy = null;
                    roomDragId = null;
                    roomScaleId = null;
                    for (java.util.Map.Entry<String, RectF> entry : roomRects.entrySet()) {
                        if (entry.getValue().contains(event.getX(), event.getY())) {
                            roomDragId = entry.getKey();
                            roomScaleId = entry.getKey();
                            break;
                        }
                    }
                    dragPet = roomDragId == null && petRect.contains(event.getX(), event.getY());
                    if (dragPet) {
                        dragLastX = event.getX();
                        dragLastY = event.getY();
                        lastY = event.getY();
                        moved = false;
                        return true;
                    }
                    if (hasSwing && swingRect.contains(event.getX(), event.getY())) { dragToy = "swing"; toyScaleId = "swing"; }
                    else if (hasBall && ballRect.contains(event.getX(), event.getY())) { dragToy = "ball"; toyScaleId = "ball"; }
                    else if (hasWand && wandRect.contains(event.getX(), event.getY())) { dragToy = "wand"; toyScaleId = "wand"; }
                    if (dragToy == null) {
                        for (java.util.Map.Entry<String, RectF> entry : roomRects.entrySet()) {
                            if (entry.getValue().contains(event.getX(), event.getY())) {
                                roomDragId = entry.getKey();
                                roomScaleId = entry.getKey();
                                break;
                            }
                        }
                    }
                    dragLastX = event.getX();
                    dragLastY = event.getY();
                    lastY = event.getY();
                    moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getX() - dragLastX;
                    float dy = lastY - event.getY();
                    if (dragPet) {
                        if (Math.abs(event.getX() - dragLastX) > dp(4) || Math.abs(event.getY() - dragLastY) > dp(4)) moved = true;
                        petX = (petX < 0 ? petRect.left + dp(10) : petX) + dx;
                        petY = (petY < 0 ? petRect.top + dp(10) : petY) - dy;
                        dragLastX = event.getX();
                        dragLastY = event.getY();
                        lastY = event.getY();
                        invalidate();
                        return true;
                    }
                    if (roomDragId != null) {
                        if (Math.abs(event.getX() - dragLastX) > dp(4) || Math.abs(event.getY() - dragLastY) > dp(4)) moved = true;
                        float[] p = roomPos.get(roomDragId);
                        if (p == null) p = new float[]{roomRects.get(roomDragId).left + dp(14),
                                roomRects.get(roomDragId).top + dp(14)};
                        p[0] += dx;
                        p[1] -= dy;
                        roomPos.put(roomDragId, p);
                        dragLastX = event.getX();
                        dragLastY = event.getY();
                        lastY = event.getY();
                        invalidate();
                        return true;
                    }
                    if (dragToy != null) {
                        if (Math.abs(event.getX() - dragLastX) > dp(4) || Math.abs(event.getY() - dragLastY) > dp(4)) moved = true;
                        if ("swing".equals(dragToy)) {
                            toySwingX = (toySwingX < 0 ? swingRect.left + dp(12) : toySwingX) + dx;
                            toySwingY = (toySwingY < 0 ? swingRect.top + dp(12) : toySwingY) - dy;
                        } else if ("ball".equals(dragToy)) {
                            toyBallX = (toyBallX < 0 ? ballRect.left + dp(16) : toyBallX) + dx;
                            toyBallY = (toyBallY < 0 ? ballRect.top + dp(16) : toyBallY) - dy;
                        } else {
                            toyWandX = (toyWandX < 0 ? wandRect.left + dp(16) : toyWandX) + dx;
                            toyWandY = (toyWandY < 0 ? wandRect.top + dp(16) : toyWandY) - dy;
                        }
                        dragLastX = event.getX();
                        dragLastY = event.getY();
                        lastY = event.getY();
                        invalidate();
                        return true;
                    }
                    if (Math.abs(dy) > dp(4)) moved = true;
                    scroll += dy / scale;
                    clampScroll();
                    lastY = event.getY();
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                    if (dragPet) {
                        if (moved) saveToyPositions();
                        dragPet = false;
                        invalidate();
                        return true;
                    }
                    if (roomDragId != null) {
                        if (moved) saveRoomPositions();
                        else if (onRoomTap != null) onRoomTap.accept(roomDragId);
                        roomDragId = null;
                        roomScaleId = null;
                        invalidate();
                        return true;
                    }
                    if (dragToy != null) {
                        if (!moved) {
                            playingToy = dragToy;
                            playingUntil = SystemClock.uptimeMillis() + 2600L;
                        }
                        if (moved) saveToyPositions();
                        dragToy = null;
                        toyScaleId = null;
                        invalidate();
                        return true;
                    }
                    if (!moved) {
                        float wx = event.getX();
                        float wy = event.getY() + scroll;
                        for (LeafHit hit : bubbleHits) {
                            if (hit.rect.contains(wx, wy)) {
                                if (onLeaf != null) onLeaf.accept(hit.leaf);
                                return true;
                            }
                        }
                        for (LeafHit hit : hits) {
                            if (hit.rect.contains(wx, wy)) {
                                if (onLeaf != null) onLeaf.accept(hit.leaf);
                                return true;
                            }
                        }
                    }
                    return true;
                default:
                    return true;
            }
        }
    }
}
