package com.yunpet.pet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class FourDimView extends View {
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint playerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tuanziPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] labels = {"主题", "配色", "细节", "故事"};
    private float[] player = {0, 0, 0, 0};
    private float[] tuanzi = {0, 0, 0, 0};
    private boolean single = false;
    private int singleColor = 0xFFD98C9A;

    public FourDimView(Context context) {
        super(context);
        init();
    }

    public FourDimView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(0x33B08A9A);
        playerPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        playerPaint.setStrokeWidth(dp(2));
        playerPaint.setColor(0xFFD98C9A);
        playerPaint.setAlpha(170);
        tuanziPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        tuanziPaint.setStrokeWidth(dp(2));
        tuanziPaint.setColor(0xFF8FAEC9);
        tuanziPaint.setAlpha(150);
        textPaint.setColor(0xFF7A5A62);
        textPaint.setTextSize(dp(11));
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(float[] player, float[] tuanzi) {
        this.player = player != null && player.length == 4 ? player : new float[4];
        this.tuanzi = tuanzi != null && tuanzi.length == 4 ? tuanzi : new float[4];
        this.single = false;
        invalidate();
    }

    public void setSingleData(float[] values, int color) {
        this.player = values != null && values.length == 4 ? values : new float[4];
        this.single = true;
        this.singleColor = color;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w / 2f;
        float cy = h / 2f + dp(4);
        float radius = Math.min(w, h) * 0.30f;

        for (int ring = 1; ring <= 4; ring++) {
            float r = radius * ring / 4f;
            Path path = new Path();
            for (int i = 0; i < 4; i++) {
                double angle = Math.PI / 2 + i * Math.PI / 2;
                float x = cx + (float) Math.cos(angle) * r;
                float y = cy + (float) Math.sin(angle) * r;
                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }
            path.close();
            canvas.drawPath(path, gridPaint);
        }
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI / 2 + i * Math.PI / 2;
            float x = cx + (float) Math.cos(angle) * radius;
            float y = cy + (float) Math.sin(angle) * radius;
            canvas.drawLine(cx, cy, x, y, gridPaint);
        }

        if (single) {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setStyle(Paint.Style.FILL_AND_STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(singleColor);
            paint.setAlpha(180);
            drawPolygon(canvas, cx, cy, radius, player, paint);
            drawLabels(canvas, cx, cy, radius, player, true);
        } else {
            drawPolygon(canvas, cx, cy, radius, player, playerPaint);
            drawPolygon(canvas, cx, cy, radius, tuanzi, tuanziPaint);
            drawLabels(canvas, cx, cy, radius, null, false);
        }
    }

    private void drawPolygon(Canvas canvas, float cx, float cy, float radius, float[] values, Paint paint) {
        Path path = new Path();
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI / 2 + i * Math.PI / 2;
            float r = radius * Math.max(0, Math.min(1, values[i]));
            float x = cx + (float) Math.cos(angle) * r;
            float y = cy + (float) Math.sin(angle) * r;
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawLabels(Canvas canvas, float cx, float cy, float radius,
                            float[] values, boolean withValues) {
        float offset = dp(18);
        String[] texts = withValues
                ? new String[]{
                    "主题 " + Math.round(values[0] * 100),
                    "配色 " + Math.round(values[1] * 100),
                    "细节 " + Math.round(values[2] * 100),
                    "故事 " + Math.round(values[3] * 100)}
                : labels;
        canvas.drawText(texts[0], cx, cy - radius - offset, textPaint);
        canvas.drawText(texts[1], cx + radius + offset, cy + dp(4), textPaint);
        canvas.drawText(texts[2], cx, cy + radius + offset, textPaint);
        canvas.drawText(texts[3], cx - radius - offset, cy + dp(4), textPaint);
    }

    private float dp(int value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
