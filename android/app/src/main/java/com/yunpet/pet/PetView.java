package com.yunpet.pet;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntConsumer;

public class PetView extends View {

    private static final int LONG_PRESS_MS = 600;

    private final Paint spritePaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private final Map<String, Bitmap> sprites = new HashMap<>();

    private String spriteName = "egg";
    private boolean manualSprite = false;
    private int displayForm = -1;
    private Bitmap outfit;
    private Bitmap outfitBack;
    private Bitmap themeBitmap;
    private Bitmap skinBitmap;
    private float outfitAnchorX = 0.5f;
    private float outfitAnchorY = 0.02f;
    private float outfitScale = 0.48f;

    private int growthValue = 0;
    private int growthProgress = 0;
    private int stage = 0;
    private String stageName = "蛋";
    private String error = null;

    private int peekSide = 0;
    private boolean unread = false;

    private WindowManager windowManager;
    private WindowManager.LayoutParams params;

    private float downX;
    private float downY;
    private int startX;
    private int startY;
    private long downAt;
    private boolean dragging;
    private boolean dragNotified;

    private float angle;
    private float squash = 1f;
    private boolean running = true;
    private int facing = 1;
    private boolean moving = false;

    private Runnable onLongPress;
    private Runnable onTap;
    private Runnable onDrag;
    private Runnable onDragEnd;
    private IntConsumer onPeek;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            angle = (float) Math.sin(SystemClock.uptimeMillis() / 900.0) * 3.0f;
            squash += (1.0f - squash) * 0.12f;
            invalidate();
            postOnAnimation(this);
        }
    };

    public PetView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;

        textPaint.setTextSize(9 * density);
        textPaint.setColor(0xB38A5A5A);
        textPaint.setTextAlign(Paint.Align.CENTER);

        load("egg", "egg.png");
        load("egg_cracked", "egg_cracked.png");
        load("egg_hatching", "egg_hatching.png");
        load("egg_hood", "egg_hood.png");
        load("bunny", "bunny.png");
        load("girl", "girl.png");
        load("adult", "adult.png");
        load("sleep", "pose_sleep.png");
        load("sleep_baby", "action_sleep_baby.png");
        load("sleep_adult", "action_sleep_adult.png");
        load("eat", "action_eat.png");
        load("eat_baby", "action_eat_baby.png");
        load("eat_adult", "action_eat_adult.png");
        load("drink", "action_drink.png");
        load("drink_baby", "action_drink_baby.png");
        load("drink_adult", "action_drink_adult.png");
        load("strawberry", "action_strawberry.png");
        load("strawberry_baby", "action_strawberry_baby.png");
        load("strawberry_adult", "action_strawberry_adult.png");
        load("bath", "action_bath.png");
        load("bath_baby", "action_bath_baby.png");
        load("bath_adult", "action_bath_adult.png");
        load("ask", "action_ask.png");
        load("ask_baby", "action_ask_baby.png");
        load("ask_adult", "action_ask_adult.png");
        load("read", "action_read.png");
        load("read_baby", "action_read_baby.png");
        load("read_adult", "action_read_adult.png");
        load("watch", "action_watch.png");
        load("watch_baby", "action_watch_baby.png");
        load("watch_adult", "action_watch_adult.png");
        load("stretch", "action_stretch.png");
        load("stretch_baby", "action_stretch_baby.png");
        load("stretch_adult", "action_stretch_adult.png");
        load("hug", "action_hug.png");
        load("hug_baby", "action_hug_baby.png");
        load("hug_adult", "action_hug_adult.png");
        load("nuzzle", "action_nuzzle.png");
        load("nuzzle_baby", "action_nuzzle_baby.png");
        load("nuzzle_adult", "action_nuzzle_adult.png");
        load("lean", "action_lean.png");
        load("lean_baby", "action_lean_baby.png");
        load("lean_adult", "action_lean_adult.png");
        load("cling", "action_cling.png");
        load("cling_baby", "action_cling_baby.png");
        load("cling_adult", "action_cling_adult.png");
        load("pat", "action_pat.png");
        load("pat_baby", "action_pat_baby.png");
        load("pat_adult", "action_pat_adult.png");
        load("daze", "action_daze.png");
        load("daze_baby", "action_daze_baby.png");
        load("daze_adult", "action_daze_adult.png");
        load("roll", "action_roll.png");
        load("roll_baby", "action_roll_baby.png");
        load("roll_adult", "action_roll_adult.png");
        load("wave", "action_wave.png");
        load("wave_baby", "action_wave_baby.png");
        load("wave_adult", "action_wave_adult.png");
        load("nod", "action_nod.png");
        load("nod_baby", "action_nod_baby.png");
        load("nod_adult", "action_nod_adult.png");
        load("window", "action_window.png");
        load("window_baby", "action_window_baby.png");
        load("window_adult", "action_window_adult.png");
        load("wait", "action_wait.png");
        load("wait_baby", "action_wait_baby.png");
        load("wait_adult", "action_wait_adult.png");
        load("peek", "action_peek.png");
        load("peek_baby", "action_peek_baby.png");
        load("peek_adult", "action_peek_adult.png");
        load("trot", "action_trot.png");
        load("trot_baby", "action_trot_baby.png");
        load("trot_adult", "action_trot_adult.png");
        load("hop", "action_hop.png");
        load("hop_baby", "action_hop_baby.png");
        load("hop_adult", "action_hop_adult.png");
        load("bury", "action_bury.png");
        load("smallplay_bed_adult", "smallplay_bed_adult.png");
        load("smallplay_window_adult", "smallplay_window_adult.png");
        load("smallplay_bookshelf_adult", "smallplay_bookshelf_adult.png");
        load("smallplay_table_adult", "smallplay_table_adult.png");
        load("smallplay_table_blocks_adult", "smallplay_table_blocks_adult.png");
        load("smallplay_table_blocks_youth", "smallplay_table_blocks_youth.png");
        load("smallplay_table_blocks_baby", "smallplay_table_blocks_baby.png");
        load("smallplay_table_eat_adult", "smallplay_table_eat_adult.png");
        load("smallplay_table_eat_youth", "smallplay_table_eat_youth.png");
        load("smallplay_table_eat_baby", "smallplay_table_eat_baby.png");
        load("smallplay_swing_youth", "smallplay_swing_youth.png");
        load("smallplay_swing_adult", "smallplay_swing_adult.png");
        load("smallplay_swing_baby", "smallplay_swing_baby.png");
        load("smallplay_table_youth", "smallplay_table_youth.png");
        load("smallplay_table_baby", "smallplay_table_baby.png");
        load("smallplay_bookshelf_youth", "smallplay_bookshelf_youth.png");
        load("smallplay_bookshelf_baby", "smallplay_bookshelf_baby.png");
        load("smallplay_window_baby", "smallplay_window_baby.png");
        load("smallplay_window_youth", "smallplay_window_youth.png");
        load("smallplay_bed_baby", "smallplay_bed_baby.png");
        load("smallplay_bed_youth", "smallplay_bed_youth.png");
        load("bury_baby", "action_bury_baby.png");
        load("bury_adult", "action_bury_adult.png");
        load("flip", "action_flip.png");
        load("flip_baby", "action_flip_baby.png");
        load("flip_adult", "action_flip_adult.png");
        load("flip1", "action_flip1.png");
        load("flip1_baby", "action_flip1_baby.png");
        load("flip1_adult", "action_flip1_adult.png");
        load("flip2", "action_flip2.png");
        load("flip2_baby", "action_flip2_baby.png");
        load("flip2_adult", "action_flip2_adult.png");
        load("flip3", "action_flip3.png");
        load("flip3_baby", "action_flip3_baby.png");
        load("flip3_adult", "action_flip3_adult.png");
        load("peek_ball", "peek_ball.png");
        load("peek_ball_day", "peek_ball_day.png");
        load("wand", "action_wand.png");
        load("wand_baby", "action_wand_baby.png");
        load("wand_adult", "action_wand_adult.png");
        load("lie", "action_lie.png");

        postOnAnimation(tick);
    }

    private void load(String key, String asset) {
        AssetManager assets = getContext().getAssets();
        try (InputStream input = assets.open(asset)) {
            sprites.put(key, BitmapFactory.decodeStream(input));
        } catch (IOException ignored) {
        }
    }

    public void loadContentSprites(java.io.File dir) {
        if (dir == null || !dir.isDirectory()) return;
        java.io.File[] files = dir.listFiles();
        if (files == null) return;
        for (java.io.File file : files) {
            String name = file.getName();
            if (!name.startsWith("action_") || !name.endsWith(".png")) continue;
            String key = name.substring("action_".length(), name.length() - 4);
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) {
                sprites.put(key, bitmap);
            }
        }
        invalidate();
    }

    public void attach(WindowManager windowManager, WindowManager.LayoutParams params) {
        this.windowManager = windowManager;
        this.params = params;
    }

    public void setOnLongPress(Runnable onLongPress) {
        this.onLongPress = onLongPress;
    }

    public void setOnTap(Runnable onTap) {
        this.onTap = onTap;
    }

    public void setOnDrag(Runnable onDrag) {
        this.onDrag = onDrag;
    }

    public void setOnDragEnd(Runnable onDragEnd) {
        this.onDragEnd = onDragEnd;
    }

    public void setOnPeek(IntConsumer onPeek) {
        this.onPeek = onPeek;
    }

    public void setFacing(int value) {
        int next = value >= 0 ? 1 : -1;
        if (facing != next) {
            facing = next;
            invalidate();
        }
    }

    public void setMoving(boolean value) {
        if (moving != value) {
            moving = value;
            invalidate();
        }
    }

    public Bitmap currentBitmap() {
        return sprites.get(spriteName);
    }

    public boolean hasSprite(String name) {
        return sprites.containsKey(name);
    }

    public void setSprite(String name) {
        if (!sprites.containsKey(name)) return;
        spriteName = name;
        manualSprite = true;
        invalidate();
    }

    public void endManualSprite() {
        manualSprite = false;
        applySprite();
    }

    public void setForm(int form) {
        displayForm = form;
        applySprite();
    }

    public void setOutfit(Bitmap bitmap, float anchorX, float anchorY, float scale) {
        outfit = bitmap;
        outfitBack = null;
        outfitAnchorX = anchorX;
        outfitAnchorY = anchorY;
        outfitScale = scale;
        invalidate();
    }

    public void setOutfitLayers(Bitmap back, Bitmap front,
                                float anchorX, float anchorY, float scale) {
        outfitBack = back;
        outfit = front;
        outfitAnchorX = anchorX;
        outfitAnchorY = anchorY;
        outfitScale = scale;
        invalidate();
    }

    public void clearOutfit() {
        outfit = null;
        outfitBack = null;
        invalidate();
    }

    public void setSkinBitmap(Bitmap bitmap) {
        skinBitmap = bitmap;
        invalidate();
    }

    public void clearSkinBitmap() {
        skinBitmap = null;
        invalidate();
    }

    public void setThemeBitmap(Bitmap bitmap) {
        themeBitmap = bitmap;
        invalidate();
    }

    public void clearThemeBitmap() {
        themeBitmap = null;
        invalidate();
    }

    private void applySprite() {
        if (manualSprite) return;

        int form = displayForm >= 0 ? Math.min(displayForm, stage) : stage;
        if (form >= 3) {
            spriteName = "adult";
        } else if (form >= 2) {
            spriteName = "girl";
        } else if (form >= 1) {
            spriteName = "bunny";
        } else {
            spriteName = "egg";
        }
        invalidate();
    }

    public void setStatus(int value, int progress, int newStage, String name) {
        growthValue = value;
        growthProgress = progress;
        stage = newStage;
        stageName = name == null ? "" : name;
        error = null;
        applySprite();
    }

    public void setOffline() {
        error = "离线";
        invalidate();
    }

    public boolean isPeeking() {
        return peekSide != 0;
    }

    public void setUnread(boolean value) {
        if (unread == value) return;
        unread = value;
        invalidate();
    }

    public void setPeek(int side) {
        if (peekSide == side) return;
        peekSide = side;
        requestLayout();
        invalidate();
    }

    public void stop() {
        running = false;
        removeCallbacks(tick);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (peekSide != 0) {
            int size = Math.round(density * 96);
            setMeasuredDimension(size, size);
        } else {
            setMeasuredDimension(
                    Math.round(density * 156),
                    Math.round(density * 190));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        if (peekSide != 0) {
            drawPeek(canvas);
            return;
        }

        float spriteArea = getHeight();

        Bitmap bitmap = (!manualSprite && skinBitmap != null)
                ? skinBitmap
                : ((!manualSprite && themeBitmap != null) ? themeBitmap : sprites.get(spriteName));
        if (bitmap != null) {
            float scale = Math.min(
                    getWidth() / (float) bitmap.getWidth(),
                    spriteArea / (float) bitmap.getHeight());

            float bob = moving
                    ? (float) Math.sin(SystemClock.uptimeMillis() / 120.0) * 2f * density
                    : 0f;

            canvas.save();
            canvas.translate(getWidth() / 2f, spriteArea / 2f + bob);
            canvas.rotate(angle);
            canvas.scale(facing, 1f);
            canvas.scale(squash, 2f - squash);
            canvas.scale(scale, scale);
            canvas.translate(-bitmap.getWidth() / 2f, -bitmap.getHeight() / 2f);

            if (outfitBack != null && !manualSprite) {
                drawOutfitLayer(canvas, bitmap, outfitBack);
            }

            canvas.drawBitmap(bitmap, 0, 0, spritePaint);

            if (outfit != null && !manualSprite) {
                drawOutfitShadow(canvas, bitmap, outfit);
                drawOutfitLayer(canvas, bitmap, outfit);
            }
            canvas.restore();
        }
    }

    private void drawOutfitLayer(Canvas canvas, Bitmap base, Bitmap layer) {
        canvas.save();
        canvas.translate(
                base.getWidth() * outfitAnchorX,
                base.getHeight() * outfitAnchorY);
        float outfitSize = base.getWidth() * outfitScale / layer.getWidth();
        canvas.scale(outfitSize, outfitSize);
        canvas.drawBitmap(layer, -layer.getWidth() / 2f, -layer.getHeight(), spritePaint);
        canvas.restore();
    }

    private void drawOutfitShadow(Canvas canvas, Bitmap base, Bitmap layer) {
        canvas.save();
        canvas.translate(
                base.getWidth() * outfitAnchorX,
                base.getHeight() * outfitAnchorY);
        float outfitSize = base.getWidth() * outfitScale / layer.getWidth();
        canvas.scale(outfitSize, outfitSize);
        shadowPaint.setColor(0x22000000);
        canvas.drawOval(
                -layer.getWidth() * 0.44f,
                -layer.getHeight() * 0.06f,
                layer.getWidth() * 0.44f,
                layer.getHeight() * 0.04f,
                shadowPaint);
        canvas.restore();
    }

    private void drawPeek(Canvas canvas) {
        Bitmap bitmap = sprites.get(spriteName);
        if (bitmap == null) return;

        float size = Math.min(getWidth(), getHeight());
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        String ballName = hour >= 6 && hour < 22 ? "peek_ball_day" : "peek_ball";
        Bitmap ball = sprites.get(ballName);
        if (ball == null) ball = sprites.get("peek_ball");
        if (ball != null) {
            Rect dstBall = new Rect(0, 0, (int) size, (int) size);
            canvas.drawBitmap(ball, null, dstBall, spritePaint);
            if (unread) drawUnreadBadge(canvas, size);
            postInvalidateDelayed(60000L);
            return;
        }

        Rect src = new Rect(
                (int) (bitmap.getWidth() * 0.12f),
                0,
                (int) (bitmap.getWidth() * 0.88f),
                (int) (bitmap.getHeight() * 0.56f));
        Rect dst = new Rect(0, 0, (int) size, (int) size);

        canvas.save();
        canvas.rotate(peekSide < 0 ? 18 : -18, size / 2f, size / 2f);
        canvas.drawBitmap(bitmap, src, dst, spritePaint);
        canvas.restore();
        if (unread) drawUnreadBadge(canvas, size);
    }

    private void drawUnreadBadge(Canvas canvas, float size) {
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(0xFFF25555);
        float r = size * 0.09f;
        float cx = size - r - size * 0.06f;
        float cy = r + size * 0.06f;
        canvas.drawCircle(cx, cy, r, dot);
        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setColor(0xFFFFFFFF);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(size * 0.03f);
        canvas.drawCircle(cx, cy, r, ring);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (peekSide != 0) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP && onTap != null) {
                onTap.run();
            }
            return true;
        }

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getRawX();
                downY = event.getRawY();
                startX = params.x;
                startY = params.y;
                downAt = SystemClock.uptimeMillis();
                dragging = false;
                dragNotified = false;
                return true;

            case MotionEvent.ACTION_MOVE:
                float dx = event.getRawX() - downX;
                float dy = event.getRawY() - downY;
                if (Math.abs(dx) + Math.abs(dy) > 12) {
                    dragging = true;
                }
                if (dragging) {
                    if (!dragNotified) {
                        dragNotified = true;
                        if (onDrag != null) onDrag.run();
                    }
                    params.x = startX + (int) dx;
                    params.y = startY + (int) dy;
                    if (windowManager != null) {
                        windowManager.updateViewLayout(this, params);
                    }
                }
                return true;

            case MotionEvent.ACTION_UP:
                long duration = SystemClock.uptimeMillis() - downAt;
                if (!dragging) {
                    if (duration >= LONG_PRESS_MS) {
                        if (onLongPress != null) onLongPress.run();
                    } else {
                        squash = 1.18f;
                        invalidate();
                        if (onTap != null) onTap.run();
                    }
                } else if (onPeek != null) {
                    if (onDragEnd != null) onDragEnd.run();
                    int screenWidth = getResources().getDisplayMetrics().widthPixels;
                    if (params.x < dp(10)) {
                        onPeek.accept(-1);
                    } else if (params.x + getWidth() > screenWidth - dp(10)) {
                        onPeek.accept(1);
                    }
                }
                return true;

            default:
                return super.onTouchEvent(event);
        }
    }

    private int dp(int value) {
        return Math.round(density * value);
    }
}
