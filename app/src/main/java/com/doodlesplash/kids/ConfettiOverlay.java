package com.doodlesplash.kids;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lightweight celebratory confetti particle overlay for saving art or
 * completing a Trace & Learn challenge.
 */
public class ConfettiOverlay extends View {
    private static final int[] COLORS = {
            0xFFFF5C8D, 0xFFFFC93C, 0xFF1EC6B6, 0xFF8B5CF6,
            0xFF3B82F6, 0xFFFF8A3D, 0xFF4ADE80
    };

    private static final class Particle {
        float x, y, vx, vy, size, angle, vAngle;
        int color, shape;
        float life, maxLife;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final Path starPath = new Path();
    private long lastFrameNs = 0L;

    public ConfettiOverlay(Context context) {
        super(context);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
    }

    public void burst() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float originX = w * 0.5f;
        float originY = h * 0.35f;
        for (int i = 0; i < 64; i++) {
            Particle p = new Particle();
            p.x = originX + (random.nextFloat() - 0.5f) * w * 0.35f;
            p.y = originY + (random.nextFloat() - 0.5f) * 60f;
            float angle = (float) (-Math.PI * 0.95 + random.nextFloat() * Math.PI * 0.9);
            float speed = 260f + random.nextFloat() * 520f;
            p.vx = (float) Math.cos(angle) * speed;
            p.vy = (float) Math.sin(angle) * speed - 120f;
            p.size = 10f + random.nextFloat() * 14f;
            p.angle = random.nextFloat() * 360f;
            p.vAngle = (random.nextFloat() - 0.5f) * 420f;
            p.color = COLORS[random.nextInt(COLORS.length)];
            p.shape = random.nextInt(3);
            p.life = 0f;
            p.maxLife = 1.6f + random.nextFloat() * 0.9f;
            particles.add(p);
        }
        lastFrameNs = System.nanoTime();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (particles.isEmpty()) return;

        long now = System.nanoTime();
        float dt = (lastFrameNs == 0L) ? 0.016f : Math.min(0.05f, (now - lastFrameNs) / 1e9f);
        lastFrameNs = now;

        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.life += dt;
            if (p.life >= p.maxLife) {
                particles.remove(i);
                continue;
            }
            p.vy += 680f * dt;
            p.vx *= (1f - 0.4f * dt);
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.angle += p.vAngle * dt;

            float alpha = 1f - (p.life / p.maxLife);
            alpha = Math.max(0f, Math.min(1f, alpha * 1.4f));
            paint.setColor(p.color);
            paint.setAlpha((int) (alpha * 255));

            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.angle);
            if (p.shape == 0) {
                canvas.drawRoundRect(-p.size * 0.6f, -p.size * 0.3f,
                        p.size * 0.6f, p.size * 0.3f, 4f, 4f, paint);
            } else if (p.shape == 1) {
                canvas.drawCircle(0, 0, p.size * 0.42f, paint);
            } else {
                StickerRenderer.buildStarPath(starPath, 0, 0, p.size * 0.65f, p.size * 0.3f, 5);
                canvas.drawPath(starPath, paint);
            }
            canvas.restore();
        }
        paint.setAlpha(255);
        paint.setColor(Color.WHITE);

        if (!particles.isEmpty()) {
            postInvalidateOnAnimation();
        } else {
            lastFrameNs = 0L;
        }
    }
}
