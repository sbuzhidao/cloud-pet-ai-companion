package com.yunpet.pet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public class PetBubbleView extends View {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float density;
    private String text;

    public PetBubbleView(Context context, String text) {
        super(context);
        this.text = text;
        density = getResources().getDisplayMetrics().density;

        fillPaint.setColor(0xFFFFF1F5);
        strokePaint.setColor(0xFFF0A8BC);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(1.5f * density);

        textPaint.setColor(0xFF8A5A5A);
        textPaint.setTextSize(11 * density);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        setClickable(true);
    }

    public void setText(String value) {
        text = value;
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float textWidth = textPaint.measureText(text);
        int maxWidth = (int)(220 * density);
        int width = Math.min(maxWidth, (int) Math.ceil(textWidth + 28 * density));
        int height = (int) Math.ceil(34 * density);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float tail = 7 * density;
        float radius = 13 * density;
        float bodyBottom = getHeight() - tail;

        path.reset();
        RectF body = new RectF(0, 0, getWidth(), bodyBottom);
        path.addRoundRect(body, radius, radius, Path.Direction.CW);

        float cx = getWidth() / 2f;
        path.moveTo(cx - tail, bodyBottom - 1);
        path.lineTo(cx, getHeight());
        path.lineTo(cx + tail, bodyBottom - 1);
        path.close();

        canvas.drawPath(path, fillPaint);
        canvas.drawPath(path, strokePaint);
        canvas.drawText(text, cx, bodyBottom / 2f + 4 * density, textPaint);
    }
}
