package com.doodlesplash.kids;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides vector Coloring Fun pages (sharp outlines rendered on an overlay
 * layer so kids can color and flood-fill cleanly) and Trace & Learn dotted
 * challenges with checkpoint points for progress tracking.
 */
public final class SceneTemplates {
    public static final int COLORING_COUNT = 18;
    public static final String[] COLORING_NAMES = {
            "Rocket", "Dino", "House", "Fish", "Cat", "Butterfly",
            "Robot", "Cupcake", "Sailboat", "Ice Cream", "Teddy Bear", "Diya Lamp",
            "Elephant", "Lion", "UFO", "Car", "Kite", "Birthday Cake"
    };

    /** Hidden Picture Scratch Art options (-1 = pure rainbow, others map to COLORING_NAMES). */
    public static final int HIDDEN_PIC_COUNT = 7;
    public static final String[] HIDDEN_PIC_NAMES = {
            "Rainbow", "Dino", "Rocket", "Butterfly", "Elephant", "Diya Lamp", "Cake"
    };
    public static final int[] HIDDEN_PIC_COLORING_INDICES = {
            -1, 1, 0, 5, 12, 11, 17
    };

    public static final int TRACE_COUNT = TraceCatalog.TOTAL_COUNT;

    private SceneTemplates() {}

    public static void drawColoringOutline(Canvas canvas, int pageIndex, float w, float h) {
        drawColoringOutline(canvas, pageIndex, w, h, 0xFF0A0A0A, 0f);
    }

    /**
     * Draws a coloring page outline with an optional high-contrast halo so
     * black lines remain sharp even when dark colors are painted over them.
     */
    public static void drawColoringOutlineHighContrast(Canvas canvas, int pageIndex,
                                                       float w, float h, boolean darkBg) {
        float s = Math.min(w, h) * 0.42f;
        float baseWidth = Math.max(6f, s * 0.044f);
        float haloBoost = Math.max(3.5f, baseWidth * 0.42f);
        if (darkBg) {
            drawColoringOutline(canvas, pageIndex, w, h, 0xCC0F172A, haloBoost);
            drawColoringOutline(canvas, pageIndex, w, h, 0xFFF8FAFC, 0f);
        } else {
            drawColoringOutline(canvas, pageIndex, w, h, 0xE6FFFFFF, haloBoost);
            drawColoringOutline(canvas, pageIndex, w, h, 0xFF0A0A0A, 0f);
        }
    }

    public static void drawColoringOutline(Canvas canvas, int pageIndex, float w, float h,
                                           int color, float widthBoost) {
        float s = Math.min(w, h) * 0.42f;
        float cx = w * 0.5f;
        float cy = h * 0.5f;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(color);
        p.setStrokeWidth(Math.max(6f, s * 0.044f) + widthBoost);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        canvas.save();
        canvas.translate(cx, cy);

        switch (pageIndex % COLORING_COUNT) {
            case 0: { // Happy Rocket
                // Rocket body
                Path body = new Path();
                body.moveTo(0, -s * 0.92f);
                body.cubicTo(s * 0.48f, -s * 0.35f, s * 0.48f, s * 0.3f, s * 0.36f, s * 0.62f);
                body.lineTo(-s * 0.36f, s * 0.62f);
                body.cubicTo(-s * 0.48f, s * 0.3f, -s * 0.48f, -s * 0.35f, 0, -s * 0.92f);
                body.close();
                canvas.drawPath(body, p);
                // Nose cone stripe
                canvas.drawLine(-s * 0.30f, -s * 0.40f, s * 0.30f, -s * 0.40f, p);
                // Window
                canvas.drawCircle(0, -s * 0.02f, s * 0.22f, p);
                canvas.drawCircle(0, -s * 0.02f, s * 0.14f, p);
                // Fins
                Path lf = new Path();
                lf.moveTo(-s * 0.38f, s * 0.12f);
                lf.lineTo(-s * 0.78f, s * 0.66f);
                lf.lineTo(-s * 0.32f, s * 0.56f);
                lf.close();
                canvas.drawPath(lf, p);
                Path rf = new Path();
                rf.moveTo(s * 0.38f, s * 0.12f);
                rf.lineTo(s * 0.78f, s * 0.66f);
                rf.lineTo(s * 0.32f, s * 0.56f);
                rf.close();
                canvas.drawPath(rf, p);
                // Flames
                Path flame = new Path();
                flame.moveTo(-s * 0.24f, s * 0.62f);
                flame.lineTo(-s * 0.12f, s * 0.95f);
                flame.lineTo(0, s * 0.78f);
                flame.lineTo(s * 0.12f, s * 0.95f);
                flame.lineTo(s * 0.24f, s * 0.62f);
                canvas.drawPath(flame, p);
                // Planet & stars
                canvas.drawCircle(-s * 0.78f, -s * 0.62f, s * 0.22f, p);
                canvas.drawOval(new RectF(-s * 1.12f, -s * 0.70f, -s * 0.44f, -s * 0.54f), p);
                Path star1 = new Path();
                StickerRenderer.buildStarPath(star1, s * 0.78f, -s * 0.62f, s * 0.18f, s * 0.08f, 5);
                canvas.drawPath(star1, p);
                Path star2 = new Path();
                StickerRenderer.buildStarPath(star2, -s * 0.65f, -s * 0.05f, s * 0.13f, s * 0.06f, 5);
                canvas.drawPath(star2, p);
                break;
            }
            case 1: { // Friendly Dino
                // Tail & body
                Path dino = new Path();
                dino.moveTo(-s * 0.90f, s * 0.48f);
                dino.cubicTo(-s * 0.60f, s * 0.42f, -s * 0.42f, s * 0.05f, -s * 0.10f, s * 0.02f);
                dino.cubicTo(s * 0.18f, -s * 0.02f, s * 0.25f, -s * 0.38f, s * 0.28f, -s * 0.68f);
                dino.cubicTo(s * 0.46f, -s * 0.90f, s * 0.88f, -s * 0.78f, s * 0.85f, -s * 0.48f);
                dino.cubicTo(s * 0.82f, -s * 0.28f, s * 0.58f, -s * 0.30f, s * 0.48f, -s * 0.32f);
                dino.cubicTo(s * 0.45f, s * 0.10f, s * 0.55f, s * 0.42f, s * 0.42f, s * 0.68f);
                dino.lineTo(s * 0.42f, s * 0.88f);
                dino.lineTo(s * 0.14f, s * 0.88f);
                dino.lineTo(s * 0.14f, s * 0.68f);
                dino.lineTo(-s * 0.14f, s * 0.68f);
                dino.lineTo(-s * 0.14f, s * 0.88f);
                dino.lineTo(-s * 0.42f, s * 0.88f);
                dino.lineTo(-s * 0.42f, s * 0.65f);
                dino.cubicTo(-s * 0.62f, s * 0.68f, -s * 0.82f, s * 0.62f, -s * 0.90f, s * 0.48f);
                dino.close();
                canvas.drawPath(dino, p);
                // Eye & smile
                canvas.drawCircle(s * 0.56f, -s * 0.62f, s * 0.08f, p);
                canvas.drawArc(new RectF(s * 0.48f, -s * 0.52f, s * 0.82f, -s * 0.36f),
                        10, 140, false, p);
                // Spots
                canvas.drawCircle(-s * 0.18f, s * 0.30f, s * 0.10f, p);
                canvas.drawCircle(s * 0.10f, s * 0.42f, s * 0.12f, p);
                canvas.drawCircle(s * 0.25f, s * 0.18f, s * 0.08f, p);
                // Back spikes
                float[][] spikes = {{-0.32f, 0.14f}, {-0.12f, 0.02f}, {0.08f, -0.18f}, {0.18f, -0.45f}};
                for (float[] sp : spikes) {
                    Path tri = new Path();
                    tri.moveTo(sp[0] * s - s * 0.08f, sp[1] * s);
                    tri.lineTo(sp[0] * s - s * 0.02f, sp[1] * s - s * 0.18f);
                    tri.lineTo(sp[0] * s + s * 0.09f, sp[1] * s - s * 0.02f);
                    tri.close();
                    canvas.drawPath(tri, p);
                }
                // Ground hill
                canvas.drawLine(-s * 1.05f, s * 0.88f, s * 1.05f, s * 0.88f, p);
                break;
            }
            case 2: { // Sunny House
                // Roof
                Path roof = new Path();
                roof.moveTo(-s * 0.84f, -s * 0.06f);
                roof.lineTo(0, -s * 0.72f);
                roof.lineTo(s * 0.84f, -s * 0.06f);
                roof.close();
                canvas.drawPath(roof, p);
                // Chimney
                canvas.drawRect(s * 0.34f, -s * 0.62f, s * 0.56f, -s * 0.28f, p);
                // Walls
                canvas.drawRect(-s * 0.68f, -s * 0.06f, s * 0.68f, s * 0.78f, p);
                // Door
                canvas.drawRoundRect(-s * 0.18f, s * 0.26f, s * 0.18f, s * 0.78f,
                        s * 0.12f, s * 0.12f, p);
                canvas.drawCircle(s * 0.09f, s * 0.54f, s * 0.04f, p);
                // Windows
                canvas.drawRect(-s * 0.56f, s * 0.14f, -s * 0.28f, s * 0.42f, p);
                canvas.drawLine(-s * 0.42f, s * 0.14f, -s * 0.42f, s * 0.42f, p);
                canvas.drawLine(-s * 0.56f, s * 0.28f, -s * 0.28f, s * 0.28f, p);
                canvas.drawRect(s * 0.28f, s * 0.14f, s * 0.56f, s * 0.42f, p);
                canvas.drawLine(s * 0.42f, s * 0.14f, s * 0.42f, s * 0.42f, p);
                canvas.drawLine(s * 0.28f, s * 0.28f, s * 0.56f, s * 0.28f, p);
                // Attic window
                canvas.drawCircle(0, -s * 0.32f, s * 0.14f, p);
                // Sun
                canvas.drawCircle(-s * 0.72f, -s * 0.76f, s * 0.18f, p);
                // Ground
                canvas.drawLine(-s * 1.05f, s * 0.78f, s * 1.05f, s * 0.78f, p);
                // Bush
                canvas.drawCircle(-s * 0.84f, s * 0.64f, s * 0.14f, p);
                canvas.drawCircle(s * 0.84f, s * 0.64f, s * 0.14f, p);
                break;
            }
            case 3: { // Cute Fish
                // Body
                Path fish = new Path();
                fish.moveTo(-s * 0.72f, 0);
                fish.cubicTo(-s * 0.40f, -s * 0.58f, s * 0.35f, -s * 0.58f, s * 0.60f, 0);
                fish.cubicTo(s * 0.35f, s * 0.58f, -s * 0.40f, s * 0.58f, -s * 0.72f, 0);
                fish.close();
                canvas.drawPath(fish, p);
                // Tail
                Path tail = new Path();
                tail.moveTo(s * 0.55f, 0);
                tail.lineTo(s * 0.96f, -s * 0.44f);
                tail.lineTo(s * 0.84f, 0);
                tail.lineTo(s * 0.96f, s * 0.44f);
                tail.close();
                canvas.drawPath(tail, p);
                // Top fin
                Path topFin = new Path();
                topFin.moveTo(-s * 0.16f, -s * 0.40f);
                topFin.cubicTo(0, -s * 0.78f, s * 0.32f, -s * 0.72f, s * 0.28f, -s * 0.34f);
                canvas.drawPath(topFin, p);
                // Eye & smile
                canvas.drawCircle(-s * 0.38f, -s * 0.10f, s * 0.12f, p);
                canvas.drawCircle(-s * 0.41f, -s * 0.12f, s * 0.05f, p);
                canvas.drawArc(new RectF(-s * 0.66f, s * 0.02f, -s * 0.38f, s * 0.24f),
                        10, 140, false, p);
                // Stripes
                canvas.drawArc(new RectF(-s * 0.20f, -s * 0.40f, s * 0.10f, s * 0.40f),
                        -70, 140, false, p);
                canvas.drawArc(new RectF(s * 0.08f, -s * 0.34f, s * 0.36f, s * 0.34f),
                        -65, 130, false, p);
                // Bubbles
                canvas.drawCircle(-s * 0.84f, -s * 0.32f, s * 0.10f, p);
                canvas.drawCircle(-s * 0.72f, -s * 0.56f, s * 0.14f, p);
                canvas.drawCircle(-s * 0.92f, -s * 0.68f, s * 0.07f, p);
                break;
            }
            case 4: { // Sweet Cat
                // Ears
                Path le = new Path();
                le.moveTo(-s * 0.58f, -s * 0.26f);
                le.lineTo(-s * 0.66f, -s * 0.82f);
                le.lineTo(-s * 0.20f, -s * 0.52f);
                le.close();
                canvas.drawPath(le, p);
                Path re = new Path();
                re.moveTo(s * 0.58f, -s * 0.26f);
                re.lineTo(s * 0.66f, -s * 0.82f);
                re.lineTo(s * 0.20f, -s * 0.52f);
                re.close();
                canvas.drawPath(re, p);
                // Head
                canvas.drawOval(new RectF(-s * 0.66f, -s * 0.56f, s * 0.66f, s * 0.52f), p);
                // Eyes
                canvas.drawCircle(-s * 0.26f, -s * 0.10f, s * 0.13f, p);
                canvas.drawCircle(s * 0.26f, -s * 0.10f, s * 0.13f, p);
                canvas.drawCircle(-s * 0.26f, -s * 0.12f, s * 0.05f, p);
                canvas.drawCircle(s * 0.26f, -s * 0.12f, s * 0.05f, p);
                // Nose
                Path nose = new Path();
                nose.moveTo(-s * 0.09f, s * 0.10f);
                nose.lineTo(s * 0.09f, s * 0.10f);
                nose.lineTo(0, s * 0.22f);
                nose.close();
                canvas.drawPath(nose, p);
                // Mouth
                canvas.drawArc(new RectF(-s * 0.20f, s * 0.14f, 0, s * 0.34f), 0, 150, false, p);
                canvas.drawArc(new RectF(0, s * 0.14f, s * 0.20f, s * 0.34f), 30, 150, false, p);
                // Whiskers
                canvas.drawLine(-s * 0.42f, s * 0.12f, -s * 0.92f, s * 0.04f, p);
                canvas.drawLine(-s * 0.42f, s * 0.22f, -s * 0.92f, s * 0.28f, p);
                canvas.drawLine(s * 0.42f, s * 0.12f, s * 0.92f, s * 0.04f, p);
                canvas.drawLine(s * 0.42f, s * 0.22f, s * 0.92f, s * 0.28f, p);
                // Bowtie
                Path bowL = new Path();
                bowL.moveTo(0, s * 0.68f);
                bowL.lineTo(-s * 0.38f, s * 0.50f);
                bowL.lineTo(-s * 0.38f, s * 0.86f);
                bowL.close();
                canvas.drawPath(bowL, p);
                Path bowR = new Path();
                bowR.moveTo(0, s * 0.68f);
                bowR.lineTo(s * 0.38f, s * 0.50f);
                bowR.lineTo(s * 0.38f, s * 0.86f);
                bowR.close();
                canvas.drawPath(bowR, p);
                canvas.drawCircle(0, s * 0.68f, s * 0.10f, p);
                break;
            }
            case 5: { // Garden Butterfly
                // Upper wings
                canvas.drawOval(new RectF(-s * 0.96f, -s * 0.72f, -s * 0.08f, s * 0.08f), p);
                canvas.drawOval(new RectF(s * 0.08f, -s * 0.72f, s * 0.96f, s * 0.08f), p);
                // Lower wings
                canvas.drawOval(new RectF(-s * 0.76f, s * 0.04f, -s * 0.08f, s * 0.72f), p);
                canvas.drawOval(new RectF(s * 0.08f, s * 0.04f, s * 0.76f, s * 0.72f), p);
                // Wing patterns
                canvas.drawCircle(-s * 0.54f, -s * 0.32f, s * 0.20f, p);
                canvas.drawCircle(s * 0.54f, -s * 0.32f, s * 0.20f, p);
                canvas.drawCircle(-s * 0.44f, s * 0.36f, s * 0.14f, p);
                canvas.drawCircle(s * 0.44f, s * 0.36f, s * 0.14f, p);
                // Body
                canvas.drawRoundRect(-s * 0.13f, -s * 0.52f, s * 0.13f, s * 0.70f,
                        s * 0.13f, s * 0.13f, p);
                canvas.drawCircle(0, -s * 0.58f, s * 0.14f, p);
                // Antennae
                canvas.drawLine(-s * 0.06f, -s * 0.70f, -s * 0.26f, -s * 0.96f, p);
                canvas.drawLine(s * 0.06f, -s * 0.70f, s * 0.26f, -s * 0.96f, p);
                canvas.drawCircle(-s * 0.26f, -s * 0.96f, s * 0.06f, p);
                canvas.drawCircle(s * 0.26f, -s * 0.96f, s * 0.06f, p);
                break;
            }
            case 6: { // Happy Robot
                // Antenna
                canvas.drawLine(0, -s * 0.72f, 0, -s * 0.90f, p);
                canvas.drawCircle(0, -s * 0.94f, s * 0.08f, p);
                // Head
                canvas.drawRoundRect(-s * 0.44f, -s * 0.72f, s * 0.44f, -s * 0.20f,
                        s * 0.10f, s * 0.10f, p);
                // Ears
                canvas.drawRect(-s * 0.56f, -s * 0.56f, -s * 0.44f, -s * 0.36f, p);
                canvas.drawRect(s * 0.44f, -s * 0.56f, s * 0.56f, -s * 0.36f, p);
                // Eyes & grin
                canvas.drawCircle(-s * 0.18f, -s * 0.50f, s * 0.10f, p);
                canvas.drawCircle(s * 0.18f, -s * 0.50f, s * 0.10f, p);
                canvas.drawRoundRect(-s * 0.20f, -s * 0.36f, s * 0.20f, -s * 0.26f,
                        s * 0.04f, s * 0.04f, p);
                // Neck & Body
                canvas.drawRect(-s * 0.12f, -s * 0.20f, s * 0.12f, -s * 0.10f, p);
                canvas.drawRoundRect(-s * 0.50f, -s * 0.10f, s * 0.50f, s * 0.58f,
                        s * 0.10f, s * 0.10f, p);
                // Chest panel & buttons
                canvas.drawRect(-s * 0.32f, s * 0.04f, s * 0.32f, s * 0.38f, p);
                canvas.drawCircle(-s * 0.14f, s * 0.20f, s * 0.08f, p);
                canvas.drawCircle(s * 0.14f, s * 0.20f, s * 0.08f, p);
                // Arms
                canvas.drawRoundRect(-s * 0.78f, 0, -s * 0.50f, s * 0.42f, s * 0.08f, s * 0.08f, p);
                canvas.drawRoundRect(s * 0.50f, 0, s * 0.78f, s * 0.42f, s * 0.08f, s * 0.08f, p);
                // Legs & Feet
                canvas.drawRect(-s * 0.34f, s * 0.58f, -s * 0.12f, s * 0.88f, p);
                canvas.drawRect(s * 0.12f, s * 0.58f, s * 0.34f, s * 0.88f, p);
                canvas.drawRoundRect(-s * 0.44f, s * 0.80f, -s * 0.08f, s * 0.94f, s * 0.06f, s * 0.06f, p);
                canvas.drawRoundRect(s * 0.08f, s * 0.80f, s * 0.44f, s * 0.94f, s * 0.06f, s * 0.06f, p);
                break;
            }
            case 7: { // Yummy Cupcake
                // Cherry
                canvas.drawCircle(0, -s * 0.78f, s * 0.14f, p);
                canvas.drawArc(new RectF(0, -s * 1.02f, s * 0.30f, -s * 0.76f), 170, 90, false, p);
                // Top swirl frosting
                canvas.drawOval(new RectF(-s * 0.40f, -s * 0.66f, s * 0.40f, -s * 0.24f), p);
                // Main frosting cloud
                Path frost = new Path();
                frost.moveTo(-s * 0.74f, s * 0.06f);
                frost.cubicTo(-s * 0.82f, -s * 0.48f, s * 0.82f, -s * 0.48f, s * 0.74f, s * 0.06f);
                frost.cubicTo(s * 0.56f, s * 0.22f, s * 0.34f, s * 0.22f, s * 0.22f, s * 0.08f);
                frost.cubicTo(s * 0.08f, s * 0.22f, -s * 0.08f, s * 0.22f, -s * 0.22f, s * 0.08f);
                frost.cubicTo(-s * 0.34f, s * 0.22f, -s * 0.56f, s * 0.22f, -s * 0.74f, s * 0.06f);
                frost.close();
                canvas.drawPath(frost, p);
                // Sprinkles
                canvas.drawCircle(-s * 0.34f, -s * 0.16f, s * 0.05f, p);
                canvas.drawCircle(0, -s * 0.22f, s * 0.05f, p);
                canvas.drawCircle(s * 0.34f, -s * 0.14f, s * 0.05f, p);
                canvas.drawCircle(-s * 0.16f, -s * 0.46f, s * 0.045f, p);
                canvas.drawCircle(s * 0.18f, -s * 0.42f, s * 0.045f, p);
                // Cup wrapper
                Path cup = new Path();
                cup.moveTo(-s * 0.64f, s * 0.12f);
                cup.lineTo(-s * 0.44f, s * 0.86f);
                cup.lineTo(s * 0.44f, s * 0.86f);
                cup.lineTo(s * 0.64f, s * 0.12f);
                cup.close();
                canvas.drawPath(cup, p);
                // Pleats
                canvas.drawLine(-s * 0.34f, s * 0.18f, -s * 0.22f, s * 0.86f, p);
                canvas.drawLine(0, s * 0.18f, 0, s * 0.86f, p);
                canvas.drawLine(s * 0.34f, s * 0.18f, s * 0.22f, s * 0.86f, p);
                break;
            }
            case 8: { // Sailboat
                // Sun
                canvas.drawCircle(-s * 0.68f, -s * 0.68f, s * 0.20f, p);
                // Cloud
                canvas.drawCircle(s * 0.56f, -s * 0.68f, s * 0.16f, p);
                canvas.drawCircle(s * 0.74f, -s * 0.62f, s * 0.13f, p);
                // Mast
                canvas.drawLine(0, -s * 0.78f, 0, s * 0.26f, p);
                // Flag
                Path flag = new Path();
                flag.moveTo(0, -s * 0.78f);
                flag.lineTo(s * 0.30f, -s * 0.66f);
                flag.lineTo(0, -s * 0.54f);
                flag.close();
                canvas.drawPath(flag, p);
                // Big left sail
                Path sailL = new Path();
                sailL.moveTo(-s * 0.04f, -s * 0.64f);
                sailL.lineTo(-s * 0.68f, s * 0.20f);
                sailL.lineTo(-s * 0.04f, s * 0.20f);
                sailL.close();
                canvas.drawPath(sailL, p);
                // Right sail
                Path sailR = new Path();
                sailR.moveTo(s * 0.04f, -s * 0.48f);
                sailR.lineTo(s * 0.62f, s * 0.20f);
                sailR.lineTo(s * 0.04f, s * 0.20f);
                sailR.close();
                canvas.drawPath(sailR, p);
                // Hull
                Path hull = new Path();
                hull.moveTo(-s * 0.84f, s * 0.28f);
                hull.lineTo(s * 0.84f, s * 0.28f);
                hull.lineTo(s * 0.58f, s * 0.68f);
                hull.lineTo(-s * 0.58f, s * 0.68f);
                hull.close();
                canvas.drawPath(hull, p);
                // Portholes
                canvas.drawCircle(-s * 0.28f, s * 0.48f, s * 0.09f, p);
                canvas.drawCircle(0, s * 0.48f, s * 0.09f, p);
                canvas.drawCircle(s * 0.28f, s * 0.48f, s * 0.09f, p);
                // Waves
                Path waves = new Path();
                waves.moveTo(-s * 1.02f, s * 0.78f);
                waves.cubicTo(-s * 0.68f, s * 0.64f, -s * 0.34f, s * 0.90f, 0, s * 0.76f);
                waves.cubicTo(s * 0.34f, s * 0.64f, s * 0.68f, s * 0.90f, s * 1.02f, s * 0.76f);
                canvas.drawPath(waves, p);
                break;
            }
            case 9: { // Ice Cream Cone
                // Cherry
                canvas.drawCircle(0, -s * 0.84f, s * 0.13f, p);
                // Top scoop
                canvas.drawCircle(0, -s * 0.46f, s * 0.34f, p);
                // Bottom scoop
                canvas.drawCircle(0, -s * 0.06f, s * 0.46f, p);
                // Sprinkles on scoops
                canvas.drawCircle(-s * 0.18f, -s * 0.50f, s * 0.04f, p);
                canvas.drawCircle(s * 0.16f, -s * 0.42f, s * 0.04f, p);
                canvas.drawCircle(-s * 0.22f, -s * 0.06f, s * 0.045f, p);
                canvas.drawCircle(s * 0.18f, -s * 0.10f, s * 0.045f, p);
                // Waffle cone
                Path cone = new Path();
                cone.moveTo(-s * 0.44f, s * 0.08f);
                cone.lineTo(0, s * 0.94f);
                cone.lineTo(s * 0.44f, s * 0.08f);
                cone.close();
                canvas.drawPath(cone, p);
                // Waffle stripes
                canvas.drawLine(-s * 0.28f, s * 0.38f, s * 0.22f, s * 0.12f, p);
                canvas.drawLine(-s * 0.16f, s * 0.64f, s * 0.32f, s * 0.32f, p);
                canvas.drawLine(s * 0.28f, s * 0.38f, -s * 0.22f, s * 0.12f, p);
                canvas.drawLine(s * 0.16f, s * 0.64f, -s * 0.32f, s * 0.32f, p);
                break;
            }
            case 10: { // Cuddly Teddy Bear
                // Ears
                canvas.drawCircle(-s * 0.46f, -s * 0.68f, s * 0.20f, p);
                canvas.drawCircle(-s * 0.46f, -s * 0.68f, s * 0.10f, p);
                canvas.drawCircle(s * 0.46f, -s * 0.68f, s * 0.20f, p);
                canvas.drawCircle(s * 0.46f, -s * 0.68f, s * 0.10f, p);
                // Head
                canvas.drawCircle(0, -s * 0.34f, s * 0.46f, p);
                // Eyes & muzzle
                canvas.drawCircle(-s * 0.18f, -s * 0.42f, s * 0.06f, p);
                canvas.drawCircle(s * 0.18f, -s * 0.42f, s * 0.06f, p);
                canvas.drawOval(new RectF(-s * 0.22f, -s * 0.28f, s * 0.22f, -s * 0.02f), p);
                canvas.drawCircle(0, -s * 0.20f, s * 0.065f, p);
                canvas.drawArc(new RectF(-s * 0.14f, -s * 0.16f, s * 0.14f, -s * 0.04f),
                        10, 160, false, p);
                // Body & Tummy patch
                canvas.drawOval(new RectF(-s * 0.48f, s * 0.06f, s * 0.48f, s * 0.84f), p);
                canvas.drawOval(new RectF(-s * 0.28f, s * 0.22f, s * 0.28f, s * 0.68f), p);
                // Arms
                canvas.drawOval(new RectF(-s * 0.78f, s * 0.14f, -s * 0.38f, s * 0.44f), p);
                canvas.drawOval(new RectF(s * 0.38f, s * 0.14f, s * 0.78f, s * 0.44f), p);
                // Feet
                canvas.drawOval(new RectF(-s * 0.56f, s * 0.64f, -s * 0.12f, s * 0.96f), p);
                canvas.drawOval(new RectF(s * 0.12f, s * 0.64f, s * 0.56f, s * 0.96f), p);
                canvas.drawCircle(-s * 0.34f, s * 0.80f, s * 0.09f, p);
                canvas.drawCircle(s * 0.34f, s * 0.80f, s * 0.09f, p);
                break;
            }
            case 11: { // Festive Diya Lamp
                // Outer & inner flame
                Path flame = new Path();
                flame.moveTo(0, -s * 0.88f);
                flame.cubicTo(s * 0.38f, -s * 0.34f, s * 0.30f, s * 0.06f, 0, s * 0.10f);
                flame.cubicTo(-s * 0.30f, s * 0.06f, -s * 0.38f, -s * 0.34f, 0, -s * 0.88f);
                flame.close();
                canvas.drawPath(flame, p);
                Path innerFlame = new Path();
                innerFlame.moveTo(0, -s * 0.50f);
                innerFlame.cubicTo(s * 0.16f, -s * 0.24f, s * 0.14f, 0, 0, s * 0.04f);
                innerFlame.cubicTo(-s * 0.14f, 0, -s * 0.16f, -s * 0.24f, 0, -s * 0.50f);
                innerFlame.close();
                canvas.drawPath(innerFlame, p);
                // Diya bowl
                Path bowl = new Path();
                bowl.moveTo(-s * 0.90f, s * 0.16f);
                bowl.lineTo(s * 0.90f, s * 0.16f);
                bowl.cubicTo(s * 0.80f, s * 0.88f, -s * 0.80f, s * 0.88f, -s * 0.90f, s * 0.16f);
                bowl.close();
                canvas.drawPath(bowl, p);
                // Decorative rim band & gems
                canvas.drawArc(new RectF(-s * 0.82f, s * 0.06f, s * 0.82f, s * 0.52f), 15, 150, false, p);
                canvas.drawCircle(-s * 0.44f, s * 0.52f, s * 0.10f, p);
                canvas.drawCircle(0, s * 0.60f, s * 0.12f, p);
                canvas.drawCircle(s * 0.44f, s * 0.52f, s * 0.10f, p);
                // Base stand
                canvas.drawRoundRect(-s * 0.36f, s * 0.72f, s * 0.36f, s * 0.90f,
                        s * 0.08f, s * 0.08f, p);
                // Surrounding glow rays & stars
                Path s1 = new Path();
                StickerRenderer.buildStarPath(s1, -s * 0.72f, -s * 0.46f, s * 0.16f, s * 0.07f, 4);
                canvas.drawPath(s1, p);
                Path s2 = new Path();
                StickerRenderer.buildStarPath(s2, s * 0.72f, -s * 0.46f, s * 0.16f, s * 0.07f, 4);
                canvas.drawPath(s2, p);
                canvas.drawCircle(-s * 0.48f, -s * 0.76f, s * 0.07f, p);
                canvas.drawCircle(s * 0.48f, -s * 0.76f, s * 0.07f, p);
                break;
            }
            case 12: { // Cute Elephant
                // Big ears
                canvas.drawOval(new RectF(-s * 0.94f, -s * 0.64f, -s * 0.28f, s * 0.20f), p);
                canvas.drawOval(new RectF(s * 0.28f, -s * 0.64f, s * 0.94f, s * 0.20f), p);
                canvas.drawOval(new RectF(-s * 0.80f, -s * 0.48f, -s * 0.40f, s * 0.04f), p);
                canvas.drawOval(new RectF(s * 0.40f, -s * 0.48f, s * 0.80f, s * 0.04f), p);
                // Head
                canvas.drawCircle(0, -s * 0.22f, s * 0.46f, p);
                // Trunk
                Path trunk = new Path();
                trunk.moveTo(-s * 0.16f, -s * 0.02f);
                trunk.cubicTo(-s * 0.20f, s * 0.44f, s * 0.28f, s * 0.54f, s * 0.34f, s * 0.24f);
                trunk.cubicTo(s * 0.38f, s * 0.08f, s * 0.20f, s * 0.06f, s * 0.18f, s * 0.20f);
                trunk.cubicTo(s * 0.14f, s * 0.34f, s * 0.02f, s * 0.28f, s * 0.14f, -s * 0.02f);
                canvas.drawPath(trunk, p);
                // Eyes & smile
                canvas.drawCircle(-s * 0.18f, -s * 0.32f, s * 0.07f, p);
                canvas.drawCircle(s * 0.18f, -s * 0.32f, s * 0.07f, p);
                // Body & legs
                canvas.drawOval(new RectF(-s * 0.52f, s * 0.18f, s * 0.52f, s * 0.74f), p);
                canvas.drawRect(-s * 0.40f, s * 0.58f, -s * 0.14f, s * 0.90f, p);
                canvas.drawRect(s * 0.14f, s * 0.58f, s * 0.40f, s * 0.90f, p);
                break;
            }
            case 13: { // Friendly Lion
                // Fluffy mane (12 round bumps)
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI / 6.0;
                    canvas.drawCircle((float) Math.cos(a) * s * 0.62f,
                            -s * 0.14f + (float) Math.sin(a) * s * 0.62f, s * 0.24f, p);
                }
                // Face
                canvas.drawCircle(0, -s * 0.14f, s * 0.50f, p);
                // Ears
                canvas.drawCircle(-s * 0.36f, -s * 0.52f, s * 0.13f, p);
                canvas.drawCircle(s * 0.36f, -s * 0.52f, s * 0.13f, p);
                // Eyes, nose & smile
                canvas.drawCircle(-s * 0.18f, -s * 0.22f, s * 0.07f, p);
                canvas.drawCircle(s * 0.18f, -s * 0.22f, s * 0.07f, p);
                Path nose = new Path();
                nose.moveTo(-s * 0.10f, -s * 0.06f);
                nose.lineTo(s * 0.10f, -s * 0.06f);
                nose.lineTo(0, s * 0.06f);
                nose.close();
                canvas.drawPath(nose, p);
                canvas.drawArc(new RectF(-s * 0.20f, s * 0.02f, 0, s * 0.20f), 0, 150, false, p);
                canvas.drawArc(new RectF(0, s * 0.02f, s * 0.20f, s * 0.20f), 30, 150, false, p);
                // Whiskers
                canvas.drawLine(-s * 0.28f, -s * 0.02f, -s * 0.64f, -s * 0.08f, p);
                canvas.drawLine(-s * 0.28f, s * 0.08f, -s * 0.64f, s * 0.14f, p);
                canvas.drawLine(s * 0.28f, -s * 0.02f, s * 0.64f, -s * 0.08f, p);
                canvas.drawLine(s * 0.28f, s * 0.08f, s * 0.64f, s * 0.14f, p);
                // Crown or paws below
                canvas.drawOval(new RectF(-s * 0.36f, s * 0.62f, -s * 0.04f, s * 0.88f), p);
                canvas.drawOval(new RectF(s * 0.04f, s * 0.62f, s * 0.36f, s * 0.88f), p);
                break;
            }
            case 14: { // Playful UFO Spaceship
                // Glass dome
                canvas.drawArc(new RectF(-s * 0.44f, -s * 0.56f, s * 0.44f, s * 0.18f), 180, 180, false, p);
                // Cute alien inside dome
                canvas.drawCircle(0, -s * 0.26f, s * 0.18f, p);
                canvas.drawCircle(-s * 0.07f, -s * 0.28f, s * 0.04f, p);
                canvas.drawCircle(s * 0.07f, -s * 0.28f, s * 0.04f, p);
                // Saucer body
                canvas.drawOval(new RectF(-s * 0.88f, -s * 0.22f, s * 0.88f, s * 0.26f), p);
                // Lights
                canvas.drawCircle(-s * 0.52f, s * 0.04f, s * 0.09f, p);
                canvas.drawCircle(-s * 0.18f, s * 0.10f, s * 0.09f, p);
                canvas.drawCircle(s * 0.18f, s * 0.10f, s * 0.09f, p);
                canvas.drawCircle(s * 0.52f, s * 0.04f, s * 0.09f, p);
                // Tractor beam
                Path beam = new Path();
                beam.moveTo(-s * 0.34f, s * 0.24f);
                beam.lineTo(-s * 0.62f, s * 0.88f);
                beam.lineTo(s * 0.62f, s * 0.88f);
                beam.lineTo(s * 0.34f, s * 0.24f);
                beam.close();
                canvas.drawPath(beam, p);
                // Stars in space
                Path st1 = new Path();
                StickerRenderer.buildStarPath(st1, -s * 0.72f, -s * 0.62f, s * 0.16f, s * 0.07f, 5);
                canvas.drawPath(st1, p);
                Path st2 = new Path();
                StickerRenderer.buildStarPath(st2, s * 0.72f, -s * 0.58f, s * 0.14f, s * 0.06f, 5);
                canvas.drawPath(st2, p);
                break;
            }
            case 15: { // Happy Little Car
                // Sun
                canvas.drawCircle(-s * 0.72f, -s * 0.66f, s * 0.18f, p);
                // Car silhouette
                Path body = new Path();
                body.moveTo(-s * 0.86f, s * 0.42f);
                body.lineTo(-s * 0.86f, s * 0.02f);
                body.lineTo(-s * 0.50f, s * 0.02f);
                body.lineTo(-s * 0.30f, -s * 0.48f);
                body.lineTo(s * 0.32f, -s * 0.48f);
                body.lineTo(s * 0.52f, s * 0.02f);
                body.lineTo(s * 0.86f, s * 0.02f);
                body.lineTo(s * 0.86f, s * 0.42f);
                body.close();
                canvas.drawPath(body, p);
                // Windows
                canvas.drawRect(-s * 0.30f, -s * 0.36f, -s * 0.04f, -s * 0.02f, p);
                canvas.drawRect(s * 0.04f, -s * 0.36f, s * 0.30f, -s * 0.02f, p);
                // Wheels
                canvas.drawCircle(-s * 0.48f, s * 0.44f, s * 0.24f, p);
                canvas.drawCircle(-s * 0.48f, s * 0.44f, s * 0.11f, p);
                canvas.drawCircle(s * 0.48f, s * 0.44f, s * 0.24f, p);
                canvas.drawCircle(s * 0.48f, s * 0.44f, s * 0.11f, p);
                // Headlight
                canvas.drawCircle(s * 0.78f, s * 0.18f, s * 0.08f, p);
                // Road
                canvas.drawLine(-s * 1.04f, s * 0.68f, s * 1.04f, s * 0.68f, p);
                break;
            }
            case 16: { // Festive Kite
                // Diamond body
                Path kite = new Path();
                kite.moveTo(0, -s * 0.84f);
                kite.lineTo(s * 0.64f, -s * 0.16f);
                kite.lineTo(0, s * 0.42f);
                kite.lineTo(-s * 0.64f, -s * 0.16f);
                kite.close();
                canvas.drawPath(kite, p);
                // Cross spars
                canvas.drawLine(0, -s * 0.84f, 0, s * 0.42f, p);
                canvas.drawLine(-s * 0.64f, -s * 0.16f, s * 0.64f, -s * 0.16f, p);
                // Center circle emblem
                canvas.drawCircle(0, -s * 0.16f, s * 0.16f, p);
                // Flowing tail
                Path tail = new Path();
                tail.moveTo(0, s * 0.42f);
                tail.cubicTo(-s * 0.32f, s * 0.62f, s * 0.32f, s * 0.72f, 0, s * 0.96f);
                canvas.drawPath(tail, p);
                // Little bows on tail
                Path b1 = new Path();
                b1.moveTo(-s * 0.16f, s * 0.56f); b1.lineTo(s * 0.16f, s * 0.68f);
                b1.lineTo(-s * 0.16f, s * 0.68f); b1.lineTo(s * 0.16f, s * 0.56f);
                b1.close();
                canvas.drawPath(b1, p);
                // Clouds
                canvas.drawCircle(-s * 0.68f, -s * 0.68f, s * 0.18f, p);
                canvas.drawCircle(s * 0.70f, -s * 0.66f, s * 0.16f, p);
                break;
            }
            default: { // Birthday Cake
                // Candles & flames
                float[] cxPos = {-0.32f, 0f, 0.32f};
                for (float f : cxPos) {
                    canvas.drawRect(f * s - s * 0.06f, -s * 0.60f, f * s + s * 0.06f, -s * 0.24f, p);
                    canvas.drawOval(new RectF(f * s - s * 0.07f, -s * 0.84f, f * s + s * 0.07f, -s * 0.62f), p);
                }
                // Top tier
                canvas.drawRoundRect(-s * 0.52f, -s * 0.24f, s * 0.52f, s * 0.24f,
                        s * 0.08f, s * 0.08f, p);
                // Icing wave top tier
                canvas.drawArc(new RectF(-s * 0.52f, -s * 0.24f, -s * 0.16f, s * 0.06f), 0, 180, false, p);
                canvas.drawArc(new RectF(-s * 0.16f, -s * 0.24f, s * 0.16f, s * 0.06f), 0, 180, false, p);
                canvas.drawArc(new RectF(s * 0.16f, -s * 0.24f, s * 0.52f, s * 0.06f), 0, 180, false, p);
                // Bottom tier
                canvas.drawRoundRect(-s * 0.76f, s * 0.24f, s * 0.76f, s * 0.76f,
                        s * 0.08f, s * 0.08f, p);
                // Polka decorations
                canvas.drawCircle(-s * 0.42f, s * 0.50f, s * 0.10f, p);
                canvas.drawCircle(0, s * 0.50f, s * 0.10f, p);
                canvas.drawCircle(s * 0.42f, s * 0.50f, s * 0.10f, p);
                // Plate
                canvas.drawRoundRect(-s * 0.90f, s * 0.76f, s * 0.90f, s * 0.88f,
                        s * 0.06f, s * 0.06f, p);
                break;
            }
        }
        canvas.restore();
    }

    /**
     * Renders a glowing hidden picture underneath the Scratch Art rainbow foil!
     * Uses dark cutout contrast strokes plus crisp bright white linework so
     * scratching reveals a stunning rainbow illustration.
     */
    public static void drawHiddenScratchArt(Canvas canvas, int hiddenIdx, float w, float h) {
        int safe = Math.max(0, Math.min(HIDDEN_PIC_COUNT - 1, hiddenIdx));
        int coloringIdx = HIDDEN_PIC_COLORING_INDICES[safe];
        if (coloringIdx < 0) return; // Pure rainbow shimmer
        drawColoringOutline(canvas, coloringIdx, w, h, 0xCC111827, 14f);
        drawColoringOutline(canvas, coloringIdx, w, h, 0xEEFFFFFF, 0f);
    }

    public static Path buildTracePath(int traceIndex, float w, float h) {
        return TraceCatalog.buildPath(traceIndex, w, h);
    }

    public static final class TraceSample {
        public final List<float[]> points;
        public final int[] contourIds;
        public final int contourCount;

        public TraceSample(List<float[]> points, int[] contourIds, int contourCount) {
            this.points = points;
            this.contourIds = contourIds;
            this.contourCount = contourCount;
        }
    }

    public static List<float[]> sampleTraceCheckpoints(Path path, int targetCount) {
        return sampleTraceCheckpointsWithContours(path, targetCount).points;
    }

    /**
     * Samples checkpoints evenly along every contour (always including each
     * contour's start and exact end) and records each checkpoint's contour ID
     * so multi-stroke letters/numbers cannot finish while a stroke is skipped.
     */
    public static TraceSample sampleTraceCheckpointsWithContours(Path path, int targetCount) {
        List<float[]> points = new ArrayList<>();
        List<Integer> contours = new ArrayList<>();
        PathMeasure pm = new PathMeasure(path, false);
        float totalLen = 0f;
        int contourCount = 0;
        do {
            float len = pm.getLength();
            if (len > 1f) {
                totalLen += len;
                contourCount++;
            }
        } while (pm.nextContour());

        if (totalLen <= 0f || contourCount == 0) {
            return new TraceSample(points, new int[0], 0);
        }

        float step = Math.max(8f, totalLen / targetCount);
        pm.setPath(path, false);
        float[] pos = new float[2];
        int cIdx = 0;
        do {
            float len = pm.getLength();
            if (len <= 1f) continue;

            float lastD = -1f;
            for (float d = 0f; d < len; d += step) {
                pm.getPosTan(d, pos, null);
                points.add(new float[]{pos[0], pos[1]});
                contours.add(cIdx);
                lastD = d;
            }
            // Always include the exact end of every contour so stroke tips count!
            if (len - lastD > 1f) {
                pm.getPosTan(len, pos, null);
                points.add(new float[]{pos[0], pos[1]});
                contours.add(cIdx);
            }
            cIdx++;
        } while (pm.nextContour());

        int[] contourIds = new int[contours.size()];
        for (int i = 0; i < contours.size(); i++) contourIds[i] = contours.get(i);
        return new TraceSample(points, contourIds, cIdx);
    }

    public static void drawTraceGuide(Canvas canvas, Path path, List<float[]> checkpoints,
                                      boolean[] hitFlags, boolean darkBg) {
        Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);
        guide.setStyle(Paint.Style.STROKE);
        guide.setStrokeWidth(20f);
        guide.setStrokeCap(Paint.Cap.ROUND);
        guide.setStrokeJoin(Paint.Join.ROUND);
        guide.setColor(darkBg ? 0x55FFFFFF : 0x558B5CF6);
        guide.setPathEffect(new DashPathEffect(new float[]{18f, 26f}, 0f));
        canvas.drawPath(path, guide);

        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setStyle(Paint.Style.FILL);
        int nextUnHit = -1;
        for (int i = 0; i < checkpoints.size(); i++) {
            float[] pt = checkpoints.get(i);
            boolean hit = (i < hitFlags.length) && hitFlags[i];
            if (hit) {
                dot.setColor(0xFF1EC6B6);
                canvas.drawCircle(pt[0], pt[1], 11f, dot);
                dot.setColor(Color.WHITE);
                canvas.drawCircle(pt[0], pt[1], 4f, dot);
            } else {
                if (nextUnHit == -1) nextUnHit = i;
                dot.setColor(darkBg ? 0x66FFC93C : 0x88FF8A3D);
                canvas.drawCircle(pt[0], pt[1], 6f, dot);
            }
        }

        // Highlight the next un-traced dot clearly so kids know where to go next!
        if (nextUnHit >= 0) {
            float[] start = checkpoints.get(nextUnHit);
            dot.setColor(0xFF22C55E);
            canvas.drawCircle(start[0], start[1], 15f, dot);
            dot.setColor(Color.WHITE);
            canvas.drawCircle(start[0], start[1], 6f, dot);
        }
    }
}
