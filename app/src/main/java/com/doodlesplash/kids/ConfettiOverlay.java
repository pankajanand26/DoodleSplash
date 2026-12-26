package com.doodlesplash.kids;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Celebratory confetti particle overlay with a joyful spinning sunburst,
 * bouncing golden star medallion, and triple confetti cannons for Trace & Learn
 * completions, saves, and Scratch Art milestones.
 */
public class ConfettiOverlay extends View {
    private static final int[] COLORS = {
            0xFFFF5C8D, 0xFFFFC93C, 0xFF1EC6B6, 0xFF8B5CF6,
            0xFF3B82F6, 0xFFFF8A3D, 0xFF4ADE80
    };

    private static final class Particle {
        float x, y, vx, vy, size, angle, vAngle;
        int color, shape; // 0=ribbon, 1=circle, 2=star, 3=heart
        float life, maxLife;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final Path tempPath = new Path();
    private long lastFrameNs = 0L;

    // Bouncy celebration badge state (shown on Trace & Learn completion)
    private boolean badgeActive = false;
    private float badgeTime = 0f;
    private float badgeDuration = 2.6f;
    private String badgeTitle = "";
    private String badgeSubtitle = "";

    public ConfettiOverlay(Context context) {
        super(context);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);

        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
        subTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        subTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void burst() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        spawnCannon(w * 0.5f, h * 0.35f, -Math.PI * 0.95, Math.PI * 0.90, 260f, 520f, 64, 1.6f);
        lastFrameNs = System.nanoTime();
        invalidate();
    }

    /**
     * Full joyful celebration: triple confetti/star/heart cannons + spinning
     * golden sunburst + bouncing star medallion banner.
     */
    public void celebrate(String title, String subtitle) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Triple cannon burst: left side, right side, and center crown!
        spawnCannon(w * 0.08f, h * 0.72f, -Math.PI * 0.45, Math.PI * 0.30, 460f, 820f, 38, 2.2f);
        spawnCannon(w * 0.92f, h * 0.72f, -Math.PI * 0.85, Math.PI * 0.30, 460f, 820f, 38, 2.2f);
        spawnCannon(w * 0.50f, h * 0.34f, -Math.PI * 0.98, Math.PI * 0.96, 280f, 580f, 48, 2.0f);

        badgeTitle = (title != null) ? title : "Awesome!";
        badgeSubtitle = (subtitle != null) ? subtitle : "+1 \u2605 Earned!";
        badgeActive = true;
        badgeTime = 0f;
        lastFrameNs = System.nanoTime();
        invalidate();
    }

    private void spawnCannon(float originX, float originY, double minAngle, double angleSpan,
                             float minSpeed, float maxSpeed, int count, float minLife) {
        int w = Math.max(320, getWidth());
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.x = originX + (random.nextFloat() - 0.5f) * Math.min(120f, w * 0.16f);
            p.y = originY + (random.nextFloat() - 0.5f) * 40f;
            float angle = (float) (minAngle + random.nextFloat() * angleSpan);
            float speed = minSpeed + random.nextFloat() * (maxSpeed - minSpeed);
            p.vx = (float) Math.cos(angle) * speed;
            p.vy = (float) Math.sin(angle) * speed - 80f;
            p.size = 11f + random.nextFloat() * 15f;
            p.angle = random.nextFloat() * 360f;
            p.vAngle = (random.nextFloat() - 0.5f) * 460f;
            p.color = COLORS[random.nextInt(COLORS.length)];
            p.shape = random.nextInt(4);
            p.life = 0f;
            p.maxLife = minLife + random.nextFloat() * 0.85f;
            particles.add(p);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (particles.isEmpty() && !badgeActive) return;

        long now = System.nanoTime();
        float dt = (lastFrameNs == 0L) ? 0.016f : Math.min(0.05f, (now - lastFrameNs) / 1e9f);
        lastFrameNs = now;

        if (badgeActive) {
            badgeTime += dt;
            if (badgeTime >= badgeDuration) {
                badgeActive = false;
            } else {
                drawCelebrationBadge(canvas, getWidth(), getHeight());
            }
        }

        drawParticles(canvas, dt);

        if (!particles.isEmpty() || badgeActive) {
            postInvalidateOnAnimation();
        } else {
            lastFrameNs = 0L;
        }
    }

    private void drawCelebrationBadge(Canvas canvas, int w, int h) {
        float cx = w * 0.5f;
        float cy = h * 0.44f;
        float density = getResources().getDisplayMetrics().density;

        // Back-out elastic entrance, smooth fade-out in final 0.5s
        float enterT = Math.min(1f, badgeTime / 0.42f);
        float c1 = 1.70158f;
        float c3 = c1 + 1f;
        float u = enterT - 1f;
        float scale = 1f + c3 * u * u * u + c1 * u * u;
        scale = Math.max(0.01f, scale);

        float alpha = 1f;
        float remaining = badgeDuration - badgeTime;
        if (remaining < 0.50f) {
            alpha = Math.max(0f, remaining / 0.50f);
        }
        int alphaInt = (int) (alpha * 255);

        // Soft glowing backdrop dim behind medallion
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF1F1D36);
        paint.setAlpha((int) (alpha * 70));
        canvas.drawRect(0, 0, w, h, paint);

        canvas.save();
        canvas.translate(cx, cy);
        canvas.scale(scale, scale);

        // Spinning radiant golden sunburst rays
        float rayR = Math.min(w, h) * 0.36f;
        paint.setColor(0xFFFFE066);
        paint.setAlpha((int) (alpha * 115));
        canvas.save();
        canvas.rotate(badgeTime * 42f);
        for (int i = 0; i < 12; i++) {
            canvas.rotate(30f);
            tempPath.reset();
            tempPath.moveTo(0, 0);
            tempPath.lineTo(-rayR * 0.14f, -rayR);
            tempPath.lineTo(rayR * 0.14f, -rayR);
            tempPath.close();
            canvas.drawPath(tempPath, paint);
        }
        canvas.restore();

        // Outer medal circle (toy lip shadow + crisp white ring + gold fill)
        float medalR = 54f * density;
        paint.setColor(0xFFD97706);
        paint.setAlpha(alphaInt);
        canvas.drawCircle(0, 6f * density, medalR, paint);

        paint.setColor(0xFFFFD93D);
        paint.setAlpha(alphaInt);
        canvas.drawCircle(0, 0, medalR, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5f * density);
        paint.setColor(Color.WHITE);
        paint.setAlpha(alphaInt);
        canvas.drawCircle(0, 0, medalR - 2.5f * density, paint);

        // Bouncing gleaming center star
        float starPulse = 1f + 0.08f * (float) Math.sin(badgeTime * 11f);
        canvas.save();
        canvas.scale(starPulse, starPulse);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setAlpha(alphaInt);
        StickerRenderer.buildStarPath(tempPath, 0, 0, medalR * 0.62f, medalR * 0.28f, 5);
        canvas.drawPath(tempPath, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3f * density);
        paint.setColor(0xFFD97706);
        paint.setAlpha(alphaInt);
        canvas.drawPath(tempPath, paint);
        canvas.restore();

        // Little flanking mini sparkles
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFF5C8D);
        paint.setAlpha(alphaInt);
        float bob = (float) Math.sin(badgeTime * 9f) * 6f * density;
        StickerRenderer.buildStarPath(tempPath, -medalR * 1.25f, -medalR * 0.45f + bob,
                14f * density, 6f * density, 4);
        canvas.drawPath(tempPath, paint);
        paint.setColor(0xFF1EC6B6);
        paint.setAlpha(alphaInt);
        StickerRenderer.buildStarPath(tempPath, medalR * 1.25f, -medalR * 0.45f - bob,
                14f * density, 6f * density, 4);
        canvas.drawPath(tempPath, paint);

        // Cheerful title pill banner below medal
        textPaint.setTextSize(22f * density);
        subTextPaint.setTextSize(15f * density);
        float textW = Math.max(textPaint.measureText(badgeTitle), subTextPaint.measureText(badgeSubtitle));
        float pillW = Math.min(w * 0.86f, Math.max(190f * density, textW + 44f * density));
        float pillH = 66f * density;
        float pillTop = medalR + 14f * density;
        RectF pillRect = new RectF(-pillW * 0.5f, pillTop, pillW * 0.5f, pillTop + pillH);

        paint.setColor(0xFF6D28D9);
        paint.setAlpha(alphaInt);
        canvas.drawRoundRect(pillRect.left, pillRect.top + 5f * density,
                pillRect.right, pillRect.bottom + 5f * density,
                22f * density, 22f * density, paint);

        paint.setColor(0xFF8B5CF6);
        paint.setAlpha(alphaInt);
        canvas.drawRoundRect(pillRect, 22f * density, 22f * density, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3f * density);
        paint.setColor(Color.WHITE);
        paint.setAlpha(alphaInt);
        canvas.drawRoundRect(pillRect, 22f * density, 22f * density, paint);

        textPaint.setColor(Color.WHITE);
        textPaint.setAlpha(alphaInt);
        canvas.drawText(badgeTitle, 0, pillTop + 29f * density, textPaint);

        subTextPaint.setColor(0xFFFFE066);
        subTextPaint.setAlpha(alphaInt);
        canvas.drawText(badgeSubtitle, 0, pillTop + 52f * density, subTextPaint);

        canvas.restore();
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(255);
    }

    private void drawParticles(Canvas canvas, float dt) {
        paint.setStyle(Paint.Style.FILL);
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.life += dt;
            if (p.life >= p.maxLife) {
                particles.remove(i);
                continue;
            }
            p.vy += 680f * dt;
            p.vx *= (1f - 0.45f * dt);
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.angle += p.vAngle * dt;

            float alpha = 1f - (p.life / p.maxLife);
            alpha = Math.max(0f, Math.min(1f, alpha * 1.45f));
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
            } else if (p.shape == 2) {
                StickerRenderer.buildStarPath(tempPath, 0, 0, p.size * 0.7f, p.size * 0.3f, 5);
                canvas.drawPath(tempPath, paint);
            } else {
                // Cute mini heart confetti!
                float r = p.size * 0.55f;
                tempPath.reset();
                tempPath.moveTo(0, r * 0.85f);
                tempPath.cubicTo(-r * 1.1f, r * 0.1f, -r * 0.95f, -r * 0.85f, 0, -r * 0.25f);
                tempPath.cubicTo(r * 0.95f, -r * 0.85f, r * 1.1f, r * 0.1f, 0, r * 0.85f);
                tempPath.close();
                canvas.drawPath(tempPath, paint);
            }
            canvas.restore();
        }
        paint.setAlpha(255);
        paint.setColor(Color.WHITE);
    }
}
