package com.yunpet.pet;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class FireworksView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private final float density;
    private final int[] colors = {
            0xFFFFB7C9,
            0xFFFFD98A,
            0xFFFFF1F5,
            0xFFFFA8A8,
    };

    private boolean running = true;
    private long lastBurst = 0;
    private int mode = 0;
    private int burstCount = 0;

    public void setMode(int value) {
        mode = value;
        burstCount = 0;
    }

    public FireworksView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
    }

    public void start() {
        running = true;
        lastBurst = 0;
        burstCount = 0;
        postInvalidateOnAnimation();
    }

    public void stop() {
        running = false;
        particles.clear();
    }

    private static class Particle {
        float x;
        float y;
        float vx;
        float vy;
        int life;
        int maxLife;
        int color;
        float size;
    }

    private void burst(int width, int height) {
        int count = mode == 1 ? 42 + random.nextInt(22) : 18 + random.nextInt(8);
        float cx = width * (0.15f + random.nextFloat() * 0.7f);
        float cy = height * (0.2f + random.nextFloat() * 0.35f);

        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = (1.2f + random.nextFloat() * (mode == 1 ? 5.6f : 3.2f)) * density;

            Particle particle = new Particle();
            particle.x = cx;
            particle.y = cy;
            particle.vx = (float) Math.cos(angle) * speed;
            particle.vy = (float) Math.sin(angle) * speed;
            particle.maxLife = 40 + random.nextInt(30);
            particle.life = particle.maxLife;
            particle.color = colors[random.nextInt(colors.length)];
            particle.size = (1.2f + random.nextFloat() * 2.2f) * density;
            particles.add(particle);
        }
    }

    private void heartBurst(int width, int height) {
        float cx = width * (0.25f + random.nextFloat() * 0.5f);
        float cy = height * (0.22f + random.nextFloat() * 0.22f);
        float scale = Math.min(width, height) * 0.0019f;
        int count = 34;
        for (int i = 0; i < count; i++) {
            double t = Math.PI * 2 * i / count;
            float hx = (float)(16 * Math.pow(Math.sin(t), 3));
            float hy = (float)(13 * Math.cos(t) - 5 * Math.cos(2 * t)
                    - 2 * Math.cos(3 * t) - Math.cos(4 * t));
            Particle particle = new Particle();
            particle.x = cx;
            particle.y = cy;
            particle.vx = hx * scale;
            particle.vy = -hy * scale;
            particle.maxLife = 62 + random.nextInt(18);
            particle.life = particle.maxLife;
            particle.color = i % 3 == 0 ? 0xFFFFD98A : 0xFFFFB7C9;
            particle.size = (1.5f + random.nextFloat() * 1.4f) * density;
            particles.add(particle);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() == 0 || getHeight() == 0) return;

        long now = SystemClock.uptimeMillis();
        long interval = mode == 1 ? 520 : 900;
        if (now - lastBurst > interval) {
            if (mode == 1 && (burstCount == 0 || burstCount == 2 || burstCount == 4 || burstCount == 7)) {
                heartBurst(getWidth(), getHeight());
            } else {
                burst(getWidth(), getHeight());
            }
            burstCount++;
            lastBurst = now;
        }

        Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle particle = iterator.next();
            particle.x += particle.vx;
            particle.y += particle.vy;
            particle.vy += 0.08f * density;
            particle.vx *= 0.985f;
            particle.vy *= 0.985f;
            particle.life -= 1;

            if (particle.life <= 0) {
                iterator.remove();
                continue;
            }

            paint.setColor(particle.color);
            paint.setAlpha(Math.min(255, particle.life * 255 / particle.maxLife));
            canvas.drawCircle(particle.x, particle.y, particle.size, paint);
        }

        if (running) {
            postInvalidateOnAnimation();
        }
    }
}
