package com.doodlesplash.kids;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides 6 crisp Color by Number pages with closed vector regions, exact
 * Region-based tap hit-testing (zero leaks!), numbered color keys, and live
 * match completion tracking.
 */
public final class ColorByNumberPages {
    public static final int PAGE_COUNT = 6;
    public static final String[] PAGE_NAMES = {
            "Flower", "Rocket", "House", "Butterfly", "Fish", "Diya Lamp"
    };

    /** 5 bright kid-friendly numbered paint buckets (1..5). */
    public static final int[] KEY_COLORS = {
            0xFFFF3B6B, // 1 - Pink Red
            0xFFFFC93C, // 2 - Sunny Yellow
            0xFF1EC6B6, // 3 - Teal Green
            0xFF3B82F6, // 4 - Sky Blue
            0xFF8B5CF6  // 5 - Grape Purple
    };

    public static final String[] KEY_NAMES = {
            "1", "2", "3", "4", "5"
    };

    public static final class PaintRegion {
        public final Path path;
        public final Region hitRegion;
        public final int targetNumber; // 1..5
        public final float labelX;
        public final float labelY;
        public int filledColor = 0; // 0 = unpainted

        PaintRegion(Path path, int targetNumber, float labelX, float labelY,
                    int canvasW, int canvasH) {
            this.path = path;
            this.targetNumber = targetNumber;
            this.labelX = labelX;
            this.labelY = labelY;
            this.hitRegion = new Region();
            Region clip = new Region(0, 0, Math.max(1, canvasW), Math.max(1, canvasH));
            this.hitRegion.setPath(path, clip);
        }

        public boolean isCorrect() {
            return filledColor == KEY_COLORS[targetNumber - 1];
        }
    }

    private ColorByNumberPages() {}

    public static List<PaintRegion> buildPage(int pageIndex, int w, int h) {
        List<PaintRegion> list = new ArrayList<>();
        float s = Math.min(w, h) * 0.41f;
        float cx = w * 0.5f;
        float cy = h * 0.50f;

        switch (pageIndex % PAGE_COUNT) {
            case 0: { // Sunny Flower
                // Stem & leaves (3 = Teal)
                Path stem = rectPath(cx - s * 0.08f, cy + s * 0.08f, cx + s * 0.08f, cy + s * 0.90f);
                add(list, stem, 3, cx, cy + s * 0.62f, w, h);
                Path leafL = ovalPath(cx - s * 0.52f, cy + s * 0.34f, cx - s * 0.06f, cy + s * 0.66f);
                add(list, leafL, 3, cx - s * 0.30f, cy + s * 0.50f, w, h);
                Path leafR = ovalPath(cx + s * 0.06f, cy + s * 0.34f, cx + s * 0.52f, cy + s * 0.66f);
                add(list, leafR, 3, cx + s * 0.30f, cy + s * 0.50f, w, h);
                // 6 Petals alternating Pink (1) and Purple (5)
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0 - Math.PI / 2.0;
                    float px = cx + (float) Math.cos(a) * s * 0.48f;
                    float py = cy - s * 0.08f + (float) Math.sin(a) * s * 0.48f;
                    int num = (i % 2 == 0) ? 1 : 5;
                    add(list, circlePath(px, py, s * 0.25f), num, px, py, w, h);
                }
                // Center (2 = Yellow)
                add(list, circlePath(cx, cy - s * 0.08f, s * 0.27f), 2, cx, cy - s * 0.08f, w, h);
                break;
            }
            case 1: { // Happy Rocket
                // Sky planet & star
                add(list, circlePath(cx - s * 0.72f, cy - s * 0.58f, s * 0.20f), 5,
                        cx - s * 0.72f, cy - s * 0.58f, w, h);
                Path st = new Path();
                StickerRenderer.buildStarPath(st, cx + s * 0.70f, cy - s * 0.58f, s * 0.20f, s * 0.09f, 5);
                add(list, st, 2, cx + s * 0.70f, cy - s * 0.58f, w, h);
                // Fins (1 = Pink)
                Path lf = triPath(cx - s * 0.36f, cy + s * 0.14f,
                        cx - s * 0.78f, cy + s * 0.64f, cx - s * 0.32f, cy + s * 0.54f);
                add(list, lf, 1, cx - s * 0.50f, cy + s * 0.48f, w, h);
                Path rf = triPath(cx + s * 0.36f, cy + s * 0.14f,
                        cx + s * 0.78f, cy + s * 0.64f, cx + s * 0.32f, cy + s * 0.54f);
                add(list, rf, 1, cx + s * 0.50f, cy + s * 0.48f, w, h);
                // Flame (2 = Yellow)
                Path flame = triPath(cx - s * 0.24f, cy + s * 0.58f,
                        cx + s * 0.24f, cy + s * 0.58f, cx, cy + s * 0.96f);
                add(list, flame, 2, cx, cy + s * 0.72f, w, h);
                // Lower body (4 = Blue)
                add(list, rectPath(cx - s * 0.34f, cy - s * 0.32f, cx + s * 0.34f, cy + s * 0.58f),
                        4, cx, cy + s * 0.34f, w, h);
                // Nose cone (1 = Pink)
                Path nose = triPath(cx, cy - s * 0.90f, cx + s * 0.34f, cy - s * 0.32f,
                        cx - s * 0.34f, cy - s * 0.32f);
                add(list, nose, 1, cx, cy - s * 0.52f, w, h);
                // Window (3 = Teal)
                add(list, circlePath(cx, cy - s * 0.04f, s * 0.19f), 3, cx, cy - s * 0.04f, w, h);
                break;
            }
            case 2: { // Little House
                // Sun (2 = Yellow)
                add(list, circlePath(cx - s * 0.70f, cy - s * 0.68f, s * 0.19f), 2,
                        cx - s * 0.70f, cy - s * 0.68f, w, h);
                // Chimney (5 = Purple)
                add(list, rectPath(cx + s * 0.32f, cy - s * 0.64f, cx + s * 0.54f, cy - s * 0.20f),
                        5, cx + s * 0.43f, cy - s * 0.46f, w, h);
                // Roof (1 = Pink)
                Path roof = triPath(cx, cy - s * 0.74f, cx + s * 0.84f, cy - s * 0.08f,
                        cx - s * 0.84f, cy - s * 0.08f);
                add(list, roof, 1, cx, cy - s * 0.30f, w, h);
                // Walls (2 = Yellow)
                add(list, rectPath(cx - s * 0.68f, cy - s * 0.08f, cx + s * 0.68f, cy + s * 0.76f),
                        2, cx, cy + s * 0.10f, w, h);
                // Door (5 = Purple)
                add(list, rectPath(cx - s * 0.18f, cy + s * 0.28f, cx + s * 0.18f, cy + s * 0.76f),
                        5, cx, cy + s * 0.54f, w, h);
                // Windows (4 = Blue)
                add(list, rectPath(cx - s * 0.54f, cy + s * 0.12f, cx - s * 0.26f, cy + s * 0.40f),
                        4, cx - s * 0.40f, cy + s * 0.26f, w, h);
                add(list, rectPath(cx + s * 0.26f, cy + s * 0.12f, cx + s * 0.54f, cy + s * 0.40f),
                        4, cx + s * 0.40f, cy + s * 0.26f, w, h);
                // Bushes (3 = Teal)
                add(list, circlePath(cx - s * 0.78f, cy + s * 0.62f, s * 0.17f), 3,
                        cx - s * 0.78f, cy + s * 0.62f, w, h);
                add(list, circlePath(cx + s * 0.78f, cy + s * 0.62f, s * 0.17f), 3,
                        cx + s * 0.78f, cy + s * 0.62f, w, h);
                break;
            }
            case 3: { // Butterfly
                // Upper wings (5 = Purple)
                add(list, ovalPath(cx - s * 0.94f, cy - s * 0.68f, cx - s * 0.12f, cy + s * 0.06f),
                        5, cx - s * 0.54f, cy - s * 0.42f, w, h);
                add(list, ovalPath(cx + s * 0.12f, cy - s * 0.68f, cx + s * 0.94f, cy + s * 0.06f),
                        5, cx + s * 0.54f, cy - s * 0.42f, w, h);
                // Lower wings (4 = Blue)
                add(list, ovalPath(cx - s * 0.74f, cy + s * 0.04f, cx - s * 0.12f, cy + s * 0.70f),
                        4, cx - s * 0.44f, cy + s * 0.24f, w, h);
                add(list, ovalPath(cx + s * 0.12f, cy + s * 0.04f, cx + s * 0.74f, cy + s * 0.70f),
                        4, cx + s * 0.44f, cy + s * 0.24f, w, h);
                // Upper wing spots (1 = Pink)
                add(list, circlePath(cx - s * 0.52f, cy - s * 0.28f, s * 0.18f), 1,
                        cx - s * 0.52f, cy - s * 0.28f, w, h);
                add(list, circlePath(cx + s * 0.52f, cy - s * 0.28f, s * 0.18f), 1,
                        cx + s * 0.52f, cy - s * 0.28f, w, h);
                // Lower wing spots (2 = Yellow)
                add(list, circlePath(cx - s * 0.44f, cy + s * 0.42f, s * 0.14f), 2,
                        cx - s * 0.44f, cy + s * 0.42f, w, h);
                add(list, circlePath(cx + s * 0.44f, cy + s * 0.42f, s * 0.14f), 2,
                        cx + s * 0.44f, cy + s * 0.42f, w, h);
                // Body & head (3 = Teal)
                add(list, ovalPath(cx - s * 0.13f, cy - s * 0.46f, cx + s * 0.13f, cy + s * 0.68f),
                        3, cx, cy + s * 0.10f, w, h);
                add(list, circlePath(cx, cy - s * 0.56f, s * 0.14f), 2, cx, cy - s * 0.56f, w, h);
                break;
            }
            case 4: { // Cute Fish
                // Tail (1 = Pink)
                Path tail = triPath(cx + s * 0.44f, cy, cx + s * 0.94f, cy - s * 0.46f,
                        cx + s * 0.94f, cy + s * 0.46f);
                add(list, tail, 1, cx + s * 0.76f, cy, w, h);
                // Top fin (2 = Yellow)
                Path fin = triPath(cx - s * 0.18f, cy - s * 0.34f, cx + s * 0.14f, cy - s * 0.78f,
                        cx + s * 0.32f, cy - s * 0.30f);
                add(list, fin, 2, cx + s * 0.10f, cy - s * 0.50f, w, h);
                // Fish body (4 = Blue)
                add(list, ovalPath(cx - s * 0.70f, cy - s * 0.46f, cx + s * 0.52f, cy + s * 0.46f),
                        4, cx - s * 0.02f, cy, w, h);
                // Head cheek stripe (2 = Yellow)
                add(list, circlePath(cx - s * 0.36f, cy + s * 0.02f, s * 0.18f), 2,
                        cx - s * 0.36f, cy + s * 0.02f, w, h);
                // Side fin (5 = Purple)
                add(list, ovalPath(cx - s * 0.12f, cy + s * 0.22f, cx + s * 0.26f, cy + s * 0.58f),
                        5, cx + s * 0.07f, cy + s * 0.40f, w, h);
                // Bubbles (3 = Teal)
                add(list, circlePath(cx - s * 0.78f, cy - s * 0.34f, s * 0.13f), 3,
                        cx - s * 0.78f, cy - s * 0.34f, w, h);
                add(list, circlePath(cx - s * 0.62f, cy - s * 0.62f, s * 0.16f), 3,
                        cx - s * 0.62f, cy - s * 0.62f, w, h);
                break;
            }
            default: { // Festive Diya Lamp
                // Outer flame (1 = Pink/Warm)
                Path flame = new Path();
                flame.moveTo(cx, cy - s * 0.88f);
                flame.cubicTo(cx + s * 0.40f, cy - s * 0.32f, cx + s * 0.32f, cy + s * 0.08f,
                        cx, cy + s * 0.12f);
                flame.cubicTo(cx - s * 0.32f, cy + s * 0.08f, cx - s * 0.40f, cy - s * 0.32f,
                        cx, cy - s * 0.88f);
                flame.close();
                add(list, flame, 1, cx, cy - s * 0.44f, w, h);
                // Inner flame (2 = Yellow)
                Path inner = new Path();
                inner.moveTo(cx, cy - s * 0.42f);
                inner.cubicTo(cx + s * 0.18f, cy - s * 0.18f, cx + s * 0.14f, cy + s * 0.04f,
                        cx, cy + s * 0.06f);
                inner.cubicTo(cx - s * 0.14f, cy + s * 0.04f, cx - s * 0.18f, cy - s * 0.18f,
                        cx, cy - s * 0.42f);
                inner.close();
                add(list, inner, 2, cx, cy - s * 0.14f, w, h);
                // Diya bowl (5 = Purple)
                Path bowl = new Path();
                bowl.moveTo(cx - s * 0.86f, cy + s * 0.16f);
                bowl.lineTo(cx + s * 0.86f, cy + s * 0.16f);
                bowl.cubicTo(cx + s * 0.76f, cy + s * 0.86f, cx - s * 0.76f, cy + s * 0.86f,
                        cx - s * 0.86f, cy + s * 0.16f);
                bowl.close();
                add(list, bowl, 5, cx, cy + s * 0.34f, w, h);
                // Gems (3 = Teal & 2 = Yellow)
                add(list, circlePath(cx - s * 0.42f, cy + s * 0.52f, s * 0.14f), 3,
                        cx - s * 0.42f, cy + s * 0.52f, w, h);
                add(list, circlePath(cx, cy + s * 0.58f, s * 0.16f), 2,
                        cx, cy + s * 0.58f, w, h);
                add(list, circlePath(cx + s * 0.42f, cy + s * 0.52f, s * 0.14f), 3,
                        cx + s * 0.42f, cy + s * 0.52f, w, h);
                // Flanking stars (4 = Blue)
                Path sl = new Path();
                StickerRenderer.buildStarPath(sl, cx - s * 0.70f, cy - s * 0.44f, s * 0.18f, s * 0.08f, 4);
                add(list, sl, 4, cx - s * 0.70f, cy - s * 0.44f, w, h);
                Path sr = new Path();
                StickerRenderer.buildStarPath(sr, cx + s * 0.70f, cy - s * 0.44f, s * 0.18f, s * 0.08f, 4);
                add(list, sr, 4, cx + s * 0.70f, cy - s * 0.44f, w, h);
                break;
            }
        }
        return list;
    }

    public static void drawRegions(Canvas canvas, List<PaintRegion> regions, float w, float h) {
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setStyle(Paint.Style.FILL);
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setColor(0xFF1F2937);
        stroke.setStrokeWidth(Math.max(5f, Math.min(w, h) * 0.011f));
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);

        Paint numBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        numBg.setStyle(Paint.Style.FILL);
        Paint numText = new Paint(Paint.ANTI_ALIAS_FLAG);
        numText.setTypeface(Typeface.DEFAULT_BOLD);
        numText.setTextAlign(Paint.Align.CENTER);
        float textSize = Math.max(22f, Math.min(w, h) * 0.044f);
        numText.setTextSize(textSize);
        Paint.FontMetrics fm = numText.getFontMetrics();
        float textOffsetY = -(fm.ascent + fm.descent) * 0.5f;

        for (PaintRegion r : regions) {
            fill.setColor(r.filledColor != 0 ? r.filledColor : 0xFFF8FAFC);
            canvas.drawPath(r.path, fill);
            canvas.drawPath(r.path, stroke);

            // Show number badge until matched with the right color!
            if (!r.isCorrect()) {
                numBg.setColor(r.filledColor == 0 ? 0xDDFFFFFF : 0xCC1F2937);
                canvas.drawCircle(r.labelX, r.labelY, textSize * 0.72f, numBg);
                numText.setColor(r.filledColor == 0 ? 0xFF334155 : Color.WHITE);
                canvas.drawText(String.valueOf(r.targetNumber),
                        r.labelX, r.labelY + textOffsetY, numText);
            }
        }
    }

    private static void add(List<PaintRegion> list, Path path, int num,
                            float lx, float ly, int w, int h) {
        list.add(new PaintRegion(path, num, lx, ly, w, h));
    }

    private static Path circlePath(float cx, float cy, float r) {
        Path p = new Path();
        p.addCircle(cx, cy, r, Path.Direction.CW);
        return p;
    }

    private static Path ovalPath(float l, float t, float r, float b) {
        Path p = new Path();
        p.addOval(new RectF(l, t, r, b), Path.Direction.CW);
        return p;
    }

    private static Path rectPath(float l, float t, float r, float b) {
        Path p = new Path();
        p.addRect(l, t, r, b, Path.Direction.CW);
        return p;
    }

    private static Path triPath(float x1, float y1, float x2, float y2, float x3, float y3) {
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        p.lineTo(x3, y3);
        p.close();
        return p;
    }
}
