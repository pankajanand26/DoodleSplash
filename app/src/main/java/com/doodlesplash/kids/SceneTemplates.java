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
    public static final int COLORING_COUNT = 6;
    public static final String[] COLORING_NAMES = {
            "Rocket", "Dino", "House", "Fish", "Cat", "Butterfly"
    };

    public static final int TRACE_COUNT = 8;
    public static final String[] TRACE_NAMES = {
            "Star", "Heart", "Triangle", "Letter A", "Letter B",
            "Number 1", "Number 2", "Number 3"
    };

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
            default: { // Garden Butterfly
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
        }
        canvas.restore();
    }

    public static Path buildTracePath(int traceIndex, float w, float h) {
        float s = Math.min(w, h) * 0.36f;
        float cx = w * 0.5f;
        float cy = h * 0.52f;
        Path path = new Path();

        switch (traceIndex % TRACE_COUNT) {
            case 0: // Star
                StickerRenderer.buildStarPath(path, cx, cy, s * 0.98f, s * 0.44f, 5);
                break;
            case 1: // Heart
                path.moveTo(cx, cy + s * 0.85f);
                path.cubicTo(cx - s * 1.15f, cy + s * 0.12f, cx - s * 0.96f, cy - s * 0.85f,
                        cx, cy - s * 0.28f);
                path.cubicTo(cx + s * 0.96f, cy - s * 0.85f, cx + s * 1.15f, cy + s * 0.12f,
                        cx, cy + s * 0.85f);
                path.close();
                break;
            case 2: // Triangle
                path.moveTo(cx, cy - s * 0.85f);
                path.lineTo(cx + s * 0.90f, cy + s * 0.72f);
                path.lineTo(cx - s * 0.90f, cy + s * 0.72f);
                path.close();
                break;
            case 3: // Letter A
                path.moveTo(cx - s * 0.68f, cy + s * 0.82f);
                path.lineTo(cx, cy - s * 0.88f);
                path.lineTo(cx + s * 0.68f, cy + s * 0.82f);
                path.moveTo(cx - s * 0.38f, cy + s * 0.14f);
                path.lineTo(cx + s * 0.38f, cy + s * 0.14f);
                break;
            case 4: // Letter B
                path.moveTo(cx - s * 0.42f, cy - s * 0.82f);
                path.lineTo(cx - s * 0.42f, cy + s * 0.82f);
                path.moveTo(cx - s * 0.42f, cy - s * 0.82f);
                path.cubicTo(cx + s * 0.56f, cy - s * 0.82f, cx + s * 0.56f, cy - s * 0.04f,
                        cx - s * 0.42f, cy - s * 0.04f);
                path.cubicTo(cx + s * 0.68f, cy - s * 0.04f, cx + s * 0.68f, cy + s * 0.82f,
                        cx - s * 0.42f, cy + s * 0.82f);
                break;
            case 5: // Number 1
                path.moveTo(cx - s * 0.30f, cy - s * 0.42f);
                path.lineTo(cx + s * 0.05f, cy - s * 0.84f);
                path.lineTo(cx + s * 0.05f, cy + s * 0.82f);
                path.moveTo(cx - s * 0.40f, cy + s * 0.82f);
                path.lineTo(cx + s * 0.46f, cy + s * 0.82f);
                break;
            case 6: // Number 2
                path.moveTo(cx - s * 0.50f, cy - s * 0.34f);
                path.cubicTo(cx - s * 0.48f, cy - s * 0.96f, cx + s * 0.60f, cy - s * 0.94f,
                        cx + s * 0.48f, cy - s * 0.22f);
                path.cubicTo(cx + s * 0.38f, cy + s * 0.22f, cx - s * 0.30f, cy + s * 0.52f,
                        cx - s * 0.56f, cy + s * 0.82f);
                path.lineTo(cx + s * 0.58f, cy + s * 0.82f);
                break;
            default: // Number 3
                path.moveTo(cx - s * 0.46f, cy - s * 0.48f);
                path.cubicTo(cx - s * 0.30f, cy - s * 0.96f, cx + s * 0.62f, cy - s * 0.86f,
                        cx + s * 0.42f, cy - s * 0.28f);
                path.cubicTo(cx + s * 0.30f, cy - s * 0.06f, cx - s * 0.05f, cy - s * 0.02f,
                        cx - s * 0.05f, cy - s * 0.02f);
                path.cubicTo(cx + s * 0.62f, cy + s * 0.02f, cx + s * 0.66f, cy + s * 0.88f,
                        cx - s * 0.14f, cy + s * 0.84f);
                path.cubicTo(cx - s * 0.40f, cy + s * 0.82f, cx - s * 0.52f, cy + s * 0.64f,
                        cx - s * 0.52f, cy + s * 0.52f);
                break;
        }
        return path;
    }

    public static List<float[]> sampleTraceCheckpoints(Path path, int targetCount) {
        List<float[]> points = new ArrayList<>();
        PathMeasure pm = new PathMeasure(path, false);
        float totalLen = 0f;
        do {
            totalLen += pm.getLength();
        } while (pm.nextContour());

        if (totalLen <= 0f) return points;

        float step = Math.max(8f, totalLen / targetCount);
        pm.setPath(path, false);
        float[] pos = new float[2];
        do {
            float len = pm.getLength();
            for (float d = 0f; d <= len; d += step) {
                pm.getPosTan(d, pos, null);
                points.add(new float[]{pos[0], pos[1]});
            }
        } while (pm.nextContour());
        return points;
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
        for (int i = 0; i < checkpoints.size(); i++) {
            float[] pt = checkpoints.get(i);
            boolean hit = (i < hitFlags.length) && hitFlags[i];
            if (hit) {
                dot.setColor(0xFF1EC6B6);
                canvas.drawCircle(pt[0], pt[1], 11f, dot);
                dot.setColor(Color.WHITE);
                canvas.drawCircle(pt[0], pt[1], 4f, dot);
            } else {
                dot.setColor(darkBg ? 0x66FFC93C : 0x88FF8A3D);
                canvas.drawCircle(pt[0], pt[1], 6f, dot);
            }
        }
    }
}
