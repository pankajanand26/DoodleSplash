package com.doodlesplash.kids;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Draws 24 cute vector stickers directly onto any Canvas so they scale cleanly
 * at any DPI and require no bitmap assets.
 */
public final class StickerRenderer {
    public static final int COUNT = 24;
    public static final String[] NAMES = {
            "Star", "Heart", "Smile", "Sun", "Cloud", "Flower",
            "Paw", "Butterfly", "Crown", "Rocket", "Rainbow", "Moon",
            "Ice Cream", "Cupcake", "Balloon", "Donut", "Music", "Diamond",
            "Umbrella", "Car", "Teddy", "Ladybug", "Diya", "Frog"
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
            case 9: { // Rocket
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
            case 10: { // Rainbow
                Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
                arc.setStyle(Paint.Style.STROKE);
                arc.setStrokeCap(Paint.Cap.ROUND);
                float sw = Math.max(4f, r * 0.18f);
                arc.setStrokeWidth(sw);
                int[] rb = {0xFFFF3B6B, 0xFFFFC93C, 0xFF4ADE80, 0xFF38BDF8, 0xFF8B5CF6};
                for (int i = 0; i < rb.length; i++) {
                    float rad = r * 0.88f - i * (sw * 0.88f);
                    arc.setColor(rb[i]);
                    canvas.drawArc(new RectF(-rad, r * 0.36f - rad, rad, r * 0.36f + rad),
                            180, 180, false, arc);
                }
                fill.setColor(Color.WHITE);
                canvas.drawCircle(-r * 0.72f, r * 0.40f, r * 0.24f, fill);
                canvas.drawCircle(r * 0.72f, r * 0.40f, r * 0.24f, fill);
                break;
            }
            case 11: { // Crescent Moon
                Path moon = new Path();
                moon.addArc(new RectF(-r * 0.78f, -r * 0.82f, r * 0.78f, r * 0.82f), 45, 270);
                moon.cubicTo(-r * 0.10f, -r * 0.38f, -r * 0.10f, r * 0.38f,
                        r * 0.54f, r * 0.58f);
                moon.close();
                fill.setColor(0xFFFFE066);
                canvas.drawPath(moon, fill);
                canvas.drawPath(moon, stroke);
                fill.setColor(0xFFFFC93C);
                Path tiny = new Path();
                buildStarPath(tiny, r * 0.46f, -r * 0.24f, r * 0.24f, r * 0.10f, 5);
                canvas.drawPath(tiny, fill);
                canvas.drawPath(tiny, stroke);
                break;
            }
            case 12: { // Ice Cream Cone
                Path cone = new Path();
                cone.moveTo(-r * 0.44f, -r * 0.04f);
                cone.lineTo(0, r * 0.94f);
                cone.lineTo(r * 0.44f, -r * 0.04f);
                cone.close();
                fill.setColor(0xFFE0A96D);
                canvas.drawPath(cone, fill);
                canvas.drawPath(cone, stroke);
                fill.setColor(0xFFFF85B3);
                canvas.drawCircle(0, -r * 0.26f, r * 0.48f, fill);
                canvas.drawCircle(0, -r * 0.26f, r * 0.48f, stroke);
                fill.setColor(0xFF7DD3FC);
                canvas.drawCircle(0, -r * 0.60f, r * 0.28f, fill);
                canvas.drawCircle(0, -r * 0.60f, r * 0.28f, stroke);
                fill.setColor(0xFFFF3B6B);
                canvas.drawCircle(0, -r * 0.86f, r * 0.14f, fill);
                canvas.drawCircle(0, -r * 0.86f, r * 0.14f, stroke);
                break;
            }
            case 13: { // Cupcake
                Path cup = new Path();
                cup.moveTo(-r * 0.56f, r * 0.08f);
                cup.lineTo(-r * 0.40f, r * 0.82f);
                cup.lineTo(r * 0.40f, r * 0.82f);
                cup.lineTo(r * 0.56f, r * 0.08f);
                cup.close();
                fill.setColor(0xFFFDE047);
                canvas.drawPath(cup, fill);
                canvas.drawPath(cup, stroke);
                fill.setColor(0xFFFF6EB4);
                canvas.drawOval(new RectF(-r * 0.68f, -r * 0.46f, r * 0.68f, r * 0.22f), fill);
                canvas.drawOval(new RectF(-r * 0.68f, -r * 0.46f, r * 0.68f, r * 0.22f), stroke);
                canvas.drawCircle(0, -r * 0.44f, r * 0.34f, fill);
                canvas.drawCircle(0, -r * 0.44f, r * 0.34f, stroke);
                fill.setColor(0xFFFF3B6B);
                canvas.drawCircle(0, -r * 0.78f, r * 0.15f, fill);
                canvas.drawCircle(0, -r * 0.78f, r * 0.15f, stroke);
                break;
            }
            case 14: { // Balloon
                canvas.drawLine(0, r * 0.38f, 0, r * 0.94f, stroke);
                fill.setColor(tintColor == 0 ? 0xFFFF5C8D : tintColor);
                canvas.drawOval(new RectF(-r * 0.60f, -r * 0.88f, r * 0.60f, r * 0.42f), fill);
                canvas.drawOval(new RectF(-r * 0.60f, -r * 0.88f, r * 0.60f, r * 0.42f), stroke);
                fill.setColor(Color.WHITE);
                fill.setAlpha(155);
                canvas.drawOval(new RectF(-r * 0.34f, -r * 0.62f, -r * 0.12f, -r * 0.18f), fill);
                fill.setAlpha(255);
                break;
            }
            case 15: { // Donut
                fill.setColor(0xFFE0A96D);
                canvas.drawCircle(0, 0, r * 0.82f, fill);
                canvas.drawCircle(0, 0, r * 0.82f, stroke);
                fill.setColor(0xFFFF85B3);
                canvas.drawCircle(0, -r * 0.04f, r * 0.68f, fill);
                fill.setColor(Color.WHITE);
                canvas.drawCircle(0, 0, r * 0.28f, fill);
                canvas.drawCircle(0, 0, r * 0.28f, stroke);
                int[] spr = {0xFFFFE03D, 0xFF38BDF8, 0xFF4ADE80, 0xFFFFFFFF};
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    fill.setColor(spr[i % spr.length]);
                    canvas.drawCircle((float) Math.cos(a) * r * 0.50f,
                            (float) Math.sin(a) * r * 0.50f, r * 0.08f, fill);
                }
                break;
            }
            case 16: { // Music Note
                fill.setColor(0xFF8B5CF6);
                canvas.drawLine(-r * 0.24f, r * 0.44f, -r * 0.24f, -r * 0.58f, stroke);
                canvas.drawLine(r * 0.44f, r * 0.30f, r * 0.44f, -r * 0.72f, stroke);
                Path beam = new Path();
                beam.moveTo(-r * 0.26f, -r * 0.60f);
                beam.lineTo(r * 0.46f, -r * 0.74f);
                beam.lineTo(r * 0.46f, -r * 0.46f);
                beam.lineTo(-r * 0.26f, -r * 0.32f);
                beam.close();
                canvas.drawPath(beam, fill);
                canvas.drawPath(beam, stroke);
                canvas.drawOval(new RectF(-r * 0.64f, r * 0.26f, -r * 0.14f, r * 0.66f), fill);
                canvas.drawOval(new RectF(-r * 0.64f, r * 0.26f, -r * 0.14f, r * 0.66f), stroke);
                canvas.drawOval(new RectF(r * 0.04f, r * 0.12f, r * 0.54f, r * 0.52f), fill);
                canvas.drawOval(new RectF(r * 0.04f, r * 0.12f, r * 0.54f, r * 0.52f), stroke);
                break;
            }
            case 17: { // Diamond Gem
                Path gem = new Path();
                gem.moveTo(-r * 0.52f, -r * 0.58f);
                gem.lineTo(r * 0.52f, -r * 0.58f);
                gem.lineTo(r * 0.88f, -r * 0.14f);
                gem.lineTo(0, r * 0.86f);
                gem.lineTo(-r * 0.88f, -r * 0.14f);
                gem.close();
                fill.setColor(0xFF38BDF8);
                canvas.drawPath(gem, fill);
                canvas.drawPath(gem, stroke);
                fill.setColor(0x99FFFFFF);
                Path facet = new Path();
                facet.moveTo(-r * 0.52f, -r * 0.58f);
                facet.lineTo(0, -r * 0.14f);
                facet.lineTo(-r * 0.88f, -r * 0.14f);
                facet.close();
                canvas.drawPath(facet, fill);
                canvas.drawLine(-r * 0.88f, -r * 0.14f, r * 0.88f, -r * 0.14f, stroke);
                break;
            }
            case 18: { // Umbrella
                canvas.drawLine(0, -r * 0.10f, 0, r * 0.72f, stroke);
                canvas.drawArc(new RectF(-r * 0.30f, r * 0.52f, 0, r * 0.88f), 0, 180, false, stroke);
                Path dome = new Path();
                dome.addArc(new RectF(-r * 0.86f, -r * 0.76f, r * 0.86f, r * 0.56f), 180, 180);
                dome.close();
                fill.setColor(0xFF1EC6B6);
                canvas.drawPath(dome, fill);
                canvas.drawPath(dome, stroke);
                fill.setColor(0xFFFF5C8D);
                canvas.drawArc(new RectF(-r * 0.42f, -r * 0.76f, r * 0.42f, r * 0.56f), 180, 180, true, fill);
                canvas.drawArc(new RectF(-r * 0.42f, -r * 0.76f, r * 0.42f, r * 0.56f), 180, 180, true, stroke);
                break;
            }
            case 19: { // Cute Car
                Path car = new Path();
                car.moveTo(-r * 0.84f, r * 0.34f);
                car.lineTo(-r * 0.84f, -r * 0.04f);
                car.lineTo(-r * 0.46f, -r * 0.04f);
                car.lineTo(-r * 0.28f, -r * 0.52f);
                car.lineTo(r * 0.30f, -r * 0.52f);
                car.lineTo(r * 0.48f, -r * 0.04f);
                car.lineTo(r * 0.84f, -r * 0.04f);
                car.lineTo(r * 0.84f, r * 0.34f);
                car.close();
                fill.setColor(0xFFFF5C8D);
                canvas.drawPath(car, fill);
                canvas.drawPath(car, stroke);
                fill.setColor(0xFFBAE6FD);
                canvas.drawRect(-r * 0.24f, -r * 0.40f, r * 0.24f, -r * 0.06f, fill);
                canvas.drawRect(-r * 0.24f, -r * 0.40f, r * 0.24f, -r * 0.06f, stroke);
                fill.setColor(0xFF2B2340);
                canvas.drawCircle(-r * 0.46f, r * 0.38f, r * 0.24f, fill);
                canvas.drawCircle(r * 0.46f, r * 0.38f, r * 0.24f, fill);
                fill.setColor(Color.WHITE);
                canvas.drawCircle(-r * 0.46f, r * 0.38f, r * 0.10f, fill);
                canvas.drawCircle(r * 0.46f, r * 0.38f, r * 0.10f, fill);
                break;
            }
            case 20: { // Teddy Bear Face
                fill.setColor(0xFFB45309);
                canvas.drawCircle(-r * 0.56f, -r * 0.48f, r * 0.28f, fill);
                canvas.drawCircle(-r * 0.56f, -r * 0.48f, r * 0.28f, stroke);
                canvas.drawCircle(r * 0.56f, -r * 0.48f, r * 0.28f, fill);
                canvas.drawCircle(r * 0.56f, -r * 0.48f, r * 0.28f, stroke);
                canvas.drawCircle(0, r * 0.08f, r * 0.72f, fill);
                canvas.drawCircle(0, r * 0.08f, r * 0.72f, stroke);
                fill.setColor(0xFFFDE68A);
                canvas.drawOval(new RectF(-r * 0.34f, r * 0.06f, r * 0.34f, r * 0.56f), fill);
                canvas.drawOval(new RectF(-r * 0.34f, r * 0.06f, r * 0.34f, r * 0.56f), stroke);
                fill.setColor(0xFF2B2340);
                canvas.drawCircle(-r * 0.26f, -r * 0.10f, r * 0.09f, fill);
                canvas.drawCircle(r * 0.26f, -r * 0.10f, r * 0.09f, fill);
                canvas.drawCircle(0, r * 0.20f, r * 0.12f, fill);
                break;
            }
            case 21: { // Ladybug
                fill.setColor(0xFFEF4444);
                canvas.drawCircle(0, r * 0.12f, r * 0.70f, fill);
                canvas.drawCircle(0, r * 0.12f, r * 0.70f, stroke);
                fill.setColor(0xFF2B2340);
                canvas.drawArc(new RectF(-r * 0.46f, -r * 0.76f, r * 0.46f, -r * 0.12f), 180, 180, true, fill);
                canvas.drawLine(0, -r * 0.42f, 0, r * 0.80f, stroke);
                canvas.drawCircle(-r * 0.34f, r * 0.02f, r * 0.12f, fill);
                canvas.drawCircle(r * 0.34f, r * 0.02f, r * 0.12f, fill);
                canvas.drawCircle(-r * 0.26f, r * 0.42f, r * 0.10f, fill);
                canvas.drawCircle(r * 0.26f, r * 0.42f, r * 0.10f, fill);
                break;
            }
            case 22: { // Festive Diya Lamp
                Path flame = new Path();
                flame.moveTo(0, -r * 0.88f);
                flame.cubicTo(r * 0.36f, -r * 0.36f, r * 0.28f, r * 0.02f, 0, r * 0.08f);
                flame.cubicTo(-r * 0.28f, r * 0.02f, -r * 0.36f, -r * 0.36f, 0, -r * 0.88f);
                flame.close();
                fill.setColor(0xFFFF9F1C);
                canvas.drawPath(flame, fill);
                canvas.drawPath(flame, stroke);
                fill.setColor(0xFFFFF066);
                canvas.drawCircle(0, -r * 0.18f, r * 0.14f, fill);
                Path bowl = new Path();
                bowl.moveTo(-r * 0.86f, r * 0.16f);
                bowl.cubicTo(-r * 0.72f, r * 0.88f, r * 0.72f, r * 0.88f, r * 0.86f, r * 0.16f);
                bowl.close();
                fill.setColor(0xFFFF5C8D);
                canvas.drawPath(bowl, fill);
                canvas.drawPath(bowl, stroke);
                fill.setColor(0xFFFFC93C);
                canvas.drawCircle(0, r * 0.46f, r * 0.11f, fill);
                break;
            }
            default: { // Frog Face
                fill.setColor(0xFF4ADE80);
                canvas.drawCircle(-r * 0.44f, -r * 0.42f, r * 0.28f, fill);
                canvas.drawCircle(-r * 0.44f, -r * 0.42f, r * 0.28f, stroke);
                canvas.drawCircle(r * 0.44f, -r * 0.42f, r * 0.28f, fill);
                canvas.drawCircle(r * 0.44f, -r * 0.42f, r * 0.28f, stroke);
                canvas.drawOval(new RectF(-r * 0.78f, -r * 0.36f, r * 0.78f, r * 0.68f), fill);
                canvas.drawOval(new RectF(-r * 0.78f, -r * 0.36f, r * 0.78f, r * 0.68f), stroke);
                fill.setColor(Color.WHITE);
                canvas.drawCircle(-r * 0.44f, -r * 0.42f, r * 0.17f, fill);
                canvas.drawCircle(r * 0.44f, -r * 0.42f, r * 0.17f, fill);
                fill.setColor(0xFF2B2340);
                canvas.drawCircle(-r * 0.44f, -r * 0.42f, r * 0.08f, fill);
                canvas.drawCircle(r * 0.44f, -r * 0.42f, r * 0.08f, fill);
                canvas.drawArc(new RectF(-r * 0.46f, -r * 0.04f, r * 0.46f, r * 0.44f),
                        15, 150, false, stroke);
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
