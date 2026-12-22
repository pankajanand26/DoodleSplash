package com.doodlesplash.kids;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Draws 10 cute vector stickers directly onto any Canvas so they scale cleanly
 * at any DPI and require no bitmap assets.
 */
public final class StickerRenderer {
    public static final int COUNT = 10;
    public static final String[] NAMES = {
            "Star", "Heart", "Smile", "Sun", "Cloud",
            "Flower", "Paw", "Butterfly", "Crown", "Rocket"
    };

    private StickerRenderer() {}

    public static void drawSticker(Canvas canvas, int index, float cx, float cy,
                                   float r, int tintColor) {
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setStyle(Paint.Style.FILL);
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeWidth(Math.max(2f, r * 0.085f));
        stroke.setColor(0xFF2B2340);

        canvas.save();
        canvas.translate(cx, cy);

        switch (index % COUNT) {
            case 0: { // Star
                Path star = new Path();
                buildStarPath(star, 0, 0, r, r * 0.45f, 5);
                fill.setColor(tintColor == 0 ? 0xFFFFC93C : tintColor);
                canvas.drawPath(star, fill);
                canvas.drawPath(star, stroke);
                fill.setColor(Color.WHITE);
                fill.setAlpha(150);
                canvas.drawCircle(-r * 0.2f, -r * 0.22f, r * 0.14f, fill);
                break;
            }
            case 1: { // Heart
                Path heart = new Path();
                heart.moveTo(0, r * 0.85f);
                heart.cubicTo(-r * 1.15f, r * 0.15f, -r * 1.0f, -r * 0.85f, 0, -r * 0.3f);
                heart.cubicTo(r * 1.0f, -r * 0.85f, r * 1.15f, r * 0.15f, 0, r * 0.85f);
                heart.close();
                fill.setColor(tintColor == 0 ? 0xFFFF5C8D : tintColor);
                canvas.drawPath(heart, fill);
                canvas.drawPath(heart, stroke);
                fill.setColor(Color.WHITE);
                fill.setAlpha(160);
                canvas.drawCircle(-r * 0.36f, -r * 0.26f, r * 0.15f, fill);
                break;
            }
            case 2: { // Smiley
                fill.setColor(tintColor == 0 ? 0xFFFFD93D : tintColor);
                canvas.drawCircle(0, 0, r * 0.9f, fill);
                canvas.drawCircle(0, 0, r * 0.9f, stroke);
                // Rosy cheeks
                fill.setColor(0x88FF6B9D);
                canvas.drawCircle(-r * 0.46f, r * 0.15f, r * 0.15f, fill);
                canvas.drawCircle(r * 0.46f, r * 0.15f, r * 0.15f, fill);
                // Eyes
                fill.setColor(0xFF2B2340);
                canvas.drawCircle(-r * 0.3f, -r * 0.18f, r * 0.12f, fill);
                canvas.drawCircle(r * 0.3f, -r * 0.18f, r * 0.12f, fill);
                // Big grin
                RectF smileRect = new RectF(-r * 0.45f, -r * 0.15f, r * 0.45f, r * 0.5f);
                canvas.drawArc(smileRect, 15, 150, false, stroke);
                break;
            }
            case 3: { // Sun
                stroke.setColor(0xFFFF9F1C);
                stroke.setStrokeWidth(Math.max(2.5f, r * 0.13f));
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    float x1 = (float) Math.cos(a) * r * 0.68f;
                    float y1 = (float) Math.sin(a) * r * 0.68f;
                    float x2 = (float) Math.cos(a) * r * 0.98f;
                    float y2 = (float) Math.sin(a) * r * 0.98f;
                    canvas.drawLine(x1, y1, x2, y2, stroke);
                }
                stroke.setColor(0xFF2B2340);
                stroke.setStrokeWidth(Math.max(2f, r * 0.08f));
                fill.setColor(0xFFFFD13B);
                canvas.drawCircle(0, 0, r * 0.55f, fill);
                canvas.drawCircle(0, 0, r * 0.55f, stroke);
                fill.setColor(0xFF2B2340);
                canvas.drawCircle(-r * 0.18f, -r * 0.1f, r * 0.08f, fill);
                canvas.drawCircle(r * 0.18f, -r * 0.1f, r * 0.08f, fill);
                canvas.drawArc(new RectF(-r * 0.24f, -r * 0.05f, r * 0.24f, r * 0.28f),
                        15, 150, false, stroke);
                break;
            }
            case 4: { // Cloud
                Path cloud = new Path();
                cloud.addRoundRect(-r * 0.85f, -r * 0.05f, r * 0.85f, r * 0.55f,
                        r * 0.3f, r * 0.3f, Path.Direction.CW);
                cloud.addCircle(-r * 0.42f, -r * 0.08f, r * 0.38f, Path.Direction.CW);
                cloud.addCircle(0, -r * 0.26f, r * 0.46f, Path.Direction.CW);
                cloud.addCircle(r * 0.44f, -r * 0.05f, r * 0.34f, Path.Direction.CW);
                fill.setColor(0xFFE0F2FE);
                canvas.drawPath(cloud, fill);
                stroke.setColor(0xFF60A5FA);
                canvas.drawCircle(-r * 0.42f, -r * 0.08f, r * 0.38f, stroke);
                canvas.drawCircle(0, -r * 0.26f, r * 0.46f, stroke);
                canvas.drawCircle(r * 0.44f, -r * 0.05f, r * 0.34f, stroke);
                fill.setColor(0xFFE0F2FE);
                canvas.drawRoundRect(-r * 0.78f, -r * 0.04f, r * 0.78f, r * 0.5f,
                        r * 0.26f, r * 0.26f, fill);
                fill.setColor(0xFF2B2340);
                canvas.drawCircle(-r * 0.22f, r * 0.14f, r * 0.07f, fill);
                canvas.drawCircle(r * 0.22f, r * 0.14f, r * 0.07f, fill);
                break;
            }
            case 5: { // Flower
                fill.setColor(tintColor == 0 ? 0xFFFF6EB4 : tintColor);
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    float px = (float) Math.cos(a) * r * 0.46f;
                    float py = (float) Math.sin(a) * r * 0.46f;
                    canvas.drawCircle(px, py, r * 0.36f, fill);
                    canvas.drawCircle(px, py, r * 0.36f, stroke);
                }
                fill.setColor(0xFFFFD93D);
                canvas.drawCircle(0, 0, r * 0.33f, fill);
                canvas.drawCircle(0, 0, r * 0.33f, stroke);
                break;
            }
            case 6: { // Paw Print
                fill.setColor(tintColor == 0 ? 0xFFA855F7 : tintColor);
                canvas.drawOval(new RectF(-r * 0.48f, -r * 0.05f, r * 0.48f, r * 0.72f), fill);
                canvas.drawOval(new RectF(-r * 0.48f, -r * 0.05f, r * 0.48f, r * 0.72f), stroke);
                float[][] toes = {
                        {-0.55f, -0.2f}, {-0.22f, -0.58f}, {0.22f, -0.58f}, {0.55f, -0.2f}
                };
                for (float[] toe : toes) {
                    canvas.drawCircle(toe[0] * r, toe[1] * r, r * 0.22f, fill);
                    canvas.drawCircle(toe[0] * r, toe[1] * r, r * 0.22f, stroke);
                }
                break;
            }
            case 7: { // Butterfly
                fill.setColor(tintColor == 0 ? 0xFF38BDF8 : tintColor);
                canvas.drawOval(new RectF(-r * 0.92f, -r * 0.68f, 0, r * 0.08f), fill);
                canvas.drawOval(new RectF(0, -r * 0.68f, r * 0.92f, r * 0.08f), fill);
                canvas.drawOval(new RectF(-r * 0.92f, -r * 0.68f, 0, r * 0.08f), stroke);
                canvas.drawOval(new RectF(0, -r * 0.68f, r * 0.92f, r * 0.08f), stroke);
                fill.setColor(0xFFFFC93C);
                canvas.drawOval(new RectF(-r * 0.72f, 0, 0, r * 0.66f), fill);
                canvas.drawOval(new RectF(0, 0, r * 0.72f, r * 0.66f), fill);
                canvas.drawOval(new RectF(-r * 0.72f, 0, 0, r * 0.66f), stroke);
                canvas.drawOval(new RectF(0, 0, r * 0.72f, r * 0.66f), stroke);
                fill.setColor(0xFF2B2340);
                canvas.drawRoundRect(-r * 0.14f, -r * 0.55f, r * 0.14f, r * 0.62f,
                        r * 0.14f, r * 0.14f, fill);
                canvas.drawLine(-r * 0.05f, -r * 0.52f, -r * 0.26f, -r * 0.85f, stroke);
                canvas.drawLine(r * 0.05f, -r * 0.52f, r * 0.26f, -r * 0.85f, stroke);
                break;
            }
            case 8: { // Crown
                Path crown = new Path();
                crown.moveTo(-r * 0.85f, r * 0.58f);
                crown.lineTo(-r * 0.92f, -r * 0.42f);
                crown.lineTo(-r * 0.36f, r * 0.02f);
                crown.lineTo(0, -r * 0.65f);
                crown.lineTo(r * 0.36f, r * 0.02f);
                crown.lineTo(r * 0.92f, -r * 0.42f);
                crown.lineTo(r * 0.85f, r * 0.58f);
                crown.close();
                fill.setColor(0xFFFFC93C);
                canvas.drawPath(crown, fill);
                canvas.drawPath(crown, stroke);
                fill.setColor(0xFFFF5C8D);
                canvas.drawCircle(0, r * 0.24f, r * 0.14f, fill);
                fill.setColor(0xFF1EC6B6);
                canvas.drawCircle(-r * 0.45f, r * 0.28f, r * 0.1f, fill);
                canvas.drawCircle(r * 0.45f, r * 0.28f, r * 0.1f, fill);
                break;
            }
            default: { // Rocket
                // Flame
                Path flame = new Path();
                flame.moveTo(-r * 0.24f, r * 0.55f);
                flame.lineTo(0, r * 1.0f);
                flame.lineTo(r * 0.24f, r * 0.55f);
                flame.close();
                fill.setColor(0xFFFF8A3D);
                canvas.drawPath(flame, fill);
                // Fins
                Path leftFin = new Path();
                leftFin.moveTo(-r * 0.32f, r * 0.1f);
                leftFin.lineTo(-r * 0.72f, r * 0.62f);
                leftFin.lineTo(-r * 0.3f, r * 0.55f);
                leftFin.close();
                Path rightFin = new Path();
                rightFin.moveTo(r * 0.32f, r * 0.1f);
                rightFin.lineTo(r * 0.72f, r * 0.62f);
                rightFin.lineTo(r * 0.3f, r * 0.55f);
                rightFin.close();
                fill.setColor(0xFFFF5C8D);
                canvas.drawPath(leftFin, fill);
                canvas.drawPath(rightFin, fill);
                canvas.drawPath(leftFin, stroke);
                canvas.drawPath(rightFin, stroke);
                // Body
                Path body = new Path();
                body.moveTo(0, -r * 0.92f);
                body.cubicTo(r * 0.45f, -r * 0.4f, r * 0.45f, r * 0.2f, r * 0.34f, r * 0.58f);
                body.lineTo(-r * 0.34f, r * 0.58f);
                body.cubicTo(-r * 0.45f, r * 0.2f, -r * 0.45f, -r * 0.4f, 0, -r * 0.92f);
                body.close();
                fill.setColor(0xFFF8FAFC);
                canvas.drawPath(body, fill);
                canvas.drawPath(body, stroke);
                // Window
                fill.setColor(0xFF38BDF8);
                canvas.drawCircle(0, -r * 0.1f, r * 0.2f, fill);
                canvas.drawCircle(0, -r * 0.1f, r * 0.2f, stroke);
                break;
            }
        }
        canvas.restore();
    }

    public static void buildStarPath(Path path, float cx, float cy,
                                     float outerR, float innerR, int points) {
        path.reset();
        double step = Math.PI / points;
        double angle = -Math.PI / 2.0;
        for (int i = 0; i < points * 2; i++) {
            float rad = (i % 2 == 0) ? outerR : innerR;
            float x = cx + (float) Math.cos(angle) * rad;
            float y = cy + (float) Math.sin(angle) * rad;
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
            angle += step;
        }
        path.close();
    }
}
