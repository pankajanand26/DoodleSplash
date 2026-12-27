package com.doodlesplash.kids;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Core interactive kids drawing surface supporting:
 * - Crayon, Rainbow Magic, Neon Glow, Sparkle/Glitter, Pattern Roller, Fireworks Brush, Paint Bucket, Eraser, Stickers
 * - Scratch-Off Rainbow Foil & Hidden Picture Scratch Art mode
 * - Color by Number leak-proof Region-based tap coloring
 * - 2-way mirror, 4-way kaleidoscope, 6-way & 8-way radial Rangoli symmetry
 * - Coloring page high-contrast vector overlay & Trace & Learn (94 packs: Shapes, A-Z, a-z, Cursive, 0-9)
 * - Undo/Redo history stack
 */
public class DrawingView extends View {
    public enum Mode {
        FREE_DRAW, COLORING, TRACE, SCRATCH_OFF, COLOR_BY_NUMBER
    }

    public enum Tool {
        CRAYON, RAINBOW, NEON, SPARKLE, ROLLER, FIREWORKS, BUCKET, ERASER, STICKER
    }

    public enum Symmetry {
        NONE, MIRROR_X, KALEIDOSCOPE, RANGOLI_6, RANGOLI_8
    }

    public interface OnTraceProgressListener {
        void onProgress(int percent, boolean completedNow);
    }

    public interface OnScratchProgressListener {
        void onProgress(int percent, boolean milestone50, boolean milestone80);
    }

    public interface OnColorByNumberProgressListener {
        void onProgress(int matched, int total, boolean completedNow);
    }

    private static final class ScratchSpark {
        float x, y, vx, vy, size, angle, vAngle, life, maxLife;
        int color;
        int kind; // 0=foil flake, 1=rainbow star, 2=glow dot
    }

    private static final class FireworkParticle {
        float x, y, vx, vy, size, life, maxLife;
        int color;
        boolean ring; // true = expanding ring dot, false = trailing spark
    }

    public static final int ROLLER_COUNT = 8;
    public static final String[] ROLLER_NAMES = {
            "Stars", "Hearts", "Flowers", "Paws", "Bubbles", "Diamonds", "Rainbows", "Leaves"
    };

    private static final int MAX_HISTORY = 14;
    private static final int MAX_SPARKS = 140;
    private static final int MAX_FIREWORKS = 240;
    private static final int[] BG_COLORS = {
            0xFFFFFFFF, // Pure white paper
            0xFFFFF8E7, // Warm cream sketchpad
            0xFFE8F6FF, // Sky pastel
            0xFF1F1D36  // Magic chalkboard night
    };
    private static final int[] SCRATCH_FOIL_COLORS = {
            0xFF17152B, // Midnight cosmic foil
            0xFF2E1A3B, // Plum velvet foil
            0xFF0F292E, // Emerald night foil
            0xFF262A36  // Silver slate foil
    };
    private static final int[] SCRATCH_SPARK_COLORS = {
            0xFFFF3B6B, 0xFFFFC93C, 0xFF4ADE80, 0xFF38BDF8,
            0xFFC084FC, 0xFFFFFFFF, 0xFFFF8A3D
    };
    private static final double[] RANGOLI6_COS = new double[6];
    private static final double[] RANGOLI6_SIN = new double[6];
    private static final double[] RANGOLI8_COS = new double[8];
    private static final double[] RANGOLI8_SIN = new double[8];
    static {
        for (int i = 0; i < 6; i++) {
            double a = i * (Math.PI / 3.0);
            RANGOLI6_COS[i] = Math.cos(a);
            RANGOLI6_SIN[i] = Math.sin(a);
        }
        for (int i = 0; i < 8; i++) {
            double a = i * (Math.PI / 4.0);
            RANGOLI8_COS[i] = Math.cos(a);
            RANGOLI8_SIN[i] = Math.sin(a);
        }
    }

    private Mode mode = Mode.FREE_DRAW;
    private Tool tool = Tool.CRAYON;
    private Symmetry symmetry = Symmetry.NONE;
    private int templateIndex = 0;
    private int bgIndex = 0;
    private int brushColor = 0xFFFF5C8D;
    private float brushSizePx = 22f;
    private int selectedSticker = 0;
    private int rollerPattern = 0;
    private int scratchPictureIdx = 0;

    private Bitmap drawBitmap;
    private Canvas drawCanvas;
    private Bitmap scratchRainbowBitmap;
    private Bitmap outlineBitmap;
    private Bitmap initialLoadBitmap;

    private final Deque<Bitmap> undoStack = new ArrayDeque<>();
    private final Deque<Bitmap> redoStack = new ArrayDeque<>();
    private final Deque<int[]> cbnUndoStack = new ArrayDeque<>();
    private final Deque<int[]> cbnRedoStack = new ArrayDeque<>();

    private final Paint drawPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint erasePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint guideLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sparklePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.DITHER_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint sparkFxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path activePath = new Path();
    private final Path tempStar = new Path();
    private final Random random = new Random();

    private float lastX, lastY;
    private float lastRollerX, lastRollerY;
    private float rainbowHue = 0f;
    private boolean isDrawing = false;
    private long lastSparkleSoundMs = 0L;
    private long lastFireworkStampMs = 0L;

    // Fireworks live burst particles
    private final List<FireworkParticle> fireworkParticles = new ArrayList<>();

    // Color by Number state
    private List<ColorByNumberPages.PaintRegion> cbnRegions = new ArrayList<>();
    private boolean cbnCelebrated = false;
    private OnColorByNumberProgressListener cbnListener;

    // Trace & Learn state
    private Path tracePath;
    private List<float[]> traceCheckpoints = new ArrayList<>();
    private int[] traceContourIds = new int[0];
    private int traceContourCount = 0;
    private boolean[] traceHits = new boolean[0];
    private boolean traceCelebrated = false;
    private OnTraceProgressListener traceListener;

    // Scratch-Off joyful animation & progress state
    private final List<ScratchSpark> scratchSparks = new ArrayList<>();
    private float[] twinkleX = new float[0];
    private float[] twinkleY = new float[0];
    private float[] twinklePhase = new float[0];
    private long lastFxFrameNs = 0L;
    private long lastScratchMeasureMs = 0L;
    private float shimmerPhase = 0f;
    private boolean recoatAnimating = false;
    private float recoatProgress = 0f;
    private boolean scratchMilestone50 = false;
    private boolean scratchMilestone80 = false;
    private OnScratchProgressListener scratchListener;

    private SoundEffects soundEffects;

    public DrawingView(Context context) {
        super(context);
        // Disable HW acceleration on this layer only so BlurMaskFilter & CLEAR xfermode work reliably
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStrokeJoin(Paint.Join.ROUND);

        corePaint.setStyle(Paint.Style.STROKE);
        corePaint.setStrokeCap(Paint.Cap.ROUND);
        corePaint.setStrokeJoin(Paint.Join.ROUND);
        corePaint.setColor(Color.WHITE);

        erasePaint.setStyle(Paint.Style.STROKE);
        erasePaint.setStrokeCap(Paint.Cap.ROUND);
        erasePaint.setStrokeJoin(Paint.Join.ROUND);
        erasePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));

        guideLinePaint.setStyle(Paint.Style.STROKE);
        guideLinePaint.setStrokeWidth(3f);
        guideLinePaint.setColor(0x448B5CF6);

        sparklePaint.setStyle(Paint.Style.FILL);
    }

    public void setSoundEffects(SoundEffects sfx) {
        this.soundEffects = sfx;
    }

    public void setOnTraceProgressListener(OnTraceProgressListener listener) {
        this.traceListener = listener;
    }

    public void setOnScratchProgressListener(OnScratchProgressListener listener) {
        this.scratchListener = listener;
    }

    public void setOnColorByNumberProgressListener(OnColorByNumberProgressListener listener) {
        this.cbnListener = listener;
    }

    public void configureSession(Mode mode, int templateIndex, Bitmap preload) {
        this.mode = mode;
        this.templateIndex = templateIndex;
        this.initialLoadBitmap = preload;
        this.traceCelebrated = false;
        this.cbnCelebrated = false;
        this.cbnUndoStack.clear();
        this.cbnRedoStack.clear();
        this.scratchMilestone50 = false;
        this.scratchMilestone80 = false;
        this.scratchSparks.clear();
        this.fireworkParticles.clear();
        if (getWidth() > 0 && getHeight() > 0) {
            rebuildBuffers(getWidth(), getHeight());
            invalidate();
        }
    }

    public void setTemplateIndex(int index) {
        this.templateIndex = index;
        this.traceCelebrated = false;
        this.cbnCelebrated = false;
        undoStack.clear();
        redoStack.clear();
        cbnUndoStack.clear();
        cbnRedoStack.clear();
        if (getWidth() > 0 && getHeight() > 0) {
            rebuildBuffers(getWidth(), getHeight());
            invalidate();
        }
    }

    public Mode getMode() { return mode; }
    public int getTemplateIndex() { return templateIndex; }
    public Tool getTool() { return tool; }
    public void setTool(Tool t) { this.tool = t; }
    public void setBrushColor(int color) { this.brushColor = color; }
    public int getBrushColor() { return brushColor; }
    public void setBrushSizePx(float px) { this.brushSizePx = px; }
    public void setSelectedSticker(int index) { this.selectedSticker = index; }
    public void setRollerPattern(int index) { this.rollerPattern = Math.max(0, Math.min(ROLLER_COUNT - 1, index)); }
    public int getRollerPattern() { return rollerPattern; }
    public int getScratchPictureIndex() { return scratchPictureIdx; }
    public Symmetry getSymmetry() { return symmetry; }

    public int cycleScratchPicture() {
        scratchPictureIdx = (scratchPictureIdx + 1) % SceneTemplates.HIDDEN_PIC_COUNT;
        if (mode == Mode.SCRATCH_OFF && getWidth() > 0 && getHeight() > 0) {
            buildScratchRainbowBitmap(getWidth(), getHeight());
            invalidate();
        }
        return scratchPictureIdx;
    }

    public void setSymmetry(Symmetry sym) {
        this.symmetry = sym;
        invalidate();
    }

    public Symmetry cycleSymmetry() {
        if (symmetry == Symmetry.NONE) symmetry = Symmetry.MIRROR_X;
        else if (symmetry == Symmetry.MIRROR_X) symmetry = Symmetry.KALEIDOSCOPE;
        else if (symmetry == Symmetry.KALEIDOSCOPE) symmetry = Symmetry.RANGOLI_6;
        else if (symmetry == Symmetry.RANGOLI_6) symmetry = Symmetry.RANGOLI_8;
        else symmetry = Symmetry.NONE;
        invalidate();
        return symmetry;
    }

    private int radialCount() {
        if (symmetry == Symmetry.RANGOLI_6) return 6;
        if (symmetry == Symmetry.RANGOLI_8) return 8;
        return 0;
    }

    private double[] radialCos() {
        return (symmetry == Symmetry.RANGOLI_6) ? RANGOLI6_COS : RANGOLI8_COS;
    }

    private double[] radialSin() {
        return (symmetry == Symmetry.RANGOLI_6) ? RANGOLI6_SIN : RANGOLI8_SIN;
    }

    public int cycleBackground() {
        bgIndex = (bgIndex + 1) % BG_COLORS.length;
        if (mode == Mode.SCRATCH_OFF && getWidth() > 0 && getHeight() > 0) {
            buildScratchRainbowBitmap(getWidth(), getHeight());
        }
        invalidate();
        return bgIndex;
    }

    public int getBackgroundColorValue() {
        return BG_COLORS[bgIndex];
    }

    public boolean isDarkBackground() {
        return mode == Mode.SCRATCH_OFF || bgIndex == 3;
    }

    public void setDarkBackground(boolean dark) {
        bgIndex = dark ? 3 : 0;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        rebuildBuffers(w, h);
    }

    private void rebuildBuffers(int w, int h) {
        drawBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawCanvas = new Canvas(drawBitmap);

        if (mode == Mode.SCRATCH_OFF) {
            buildScratchRainbowBitmap(w, h);
            fillScratchFoil(drawCanvas, w, h);
        } else {
            scratchRainbowBitmap = null;
        }

        if (initialLoadBitmap != null) {
            RectF dst = fitCenterRect(initialLoadBitmap.getWidth(), initialLoadBitmap.getHeight(), w, h);
            drawCanvas.drawBitmap(initialLoadBitmap, null, dst, bitmapPaint);
            initialLoadBitmap = null;
        }

        if (mode == Mode.COLORING) {
            outlineBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas oc = new Canvas(outlineBitmap);
            SceneTemplates.drawColoringOutline(oc, templateIndex, w, h, 0xFF000000, 0f);
        } else {
            outlineBitmap = null;
        }

        if (mode == Mode.COLOR_BY_NUMBER) {
            cbnRegions = ColorByNumberPages.buildPage(templateIndex, w, h);
            cbnCelebrated = false;
            cbnUndoStack.clear();
            cbnRedoStack.clear();
            if (cbnListener != null) cbnListener.onProgress(0, cbnRegions.size(), false);
        } else {
            cbnRegions.clear();
        }

        if (mode == Mode.TRACE) {
            tracePath = SceneTemplates.buildTracePath(templateIndex, w, h);
            SceneTemplates.TraceSample sample =
                    SceneTemplates.sampleTraceCheckpointsWithContours(tracePath, 72);
            traceCheckpoints = sample.points;
            traceContourIds = sample.contourIds;
            traceContourCount = sample.contourCount;
            traceHits = new boolean[traceCheckpoints.size()];
            traceCelebrated = false;
            if (traceListener != null) traceListener.onProgress(0, false);
        } else {
            tracePath = null;
            traceCheckpoints.clear();
            traceContourIds = new int[0];
            traceContourCount = 0;
            traceHits = new boolean[0];
        }
    }

    private void buildScratchRainbowBitmap(int w, int h) {
        scratchRainbowBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas rc = new Canvas(scratchRainbowBitmap);
        int[] gradColors;
        if (bgIndex == 1) {
            // Cotton candy pastel rainbow
            gradColors = new int[]{
                    0xFFFF9EC4, 0xFFFFD6A5, 0xFFFDFFB6, 0xFFCAFFBF, 0xFF9BF6FF, 0xFFBDB2FF, 0xFFFFC6FF
            };
        } else if (bgIndex == 2) {
            // Tropical aurora neon
            gradColors = new int[]{
                    0xFF00F5D4, 0xFF00BBF9, 0xFF9B5DE5, 0xFFF15BB5, 0xFFFEE440, 0xFF00F5D4
            };
        } else {
            // Classic vibrant spectrum rainbow
            gradColors = new int[]{
                    0xFFFF3B6B, 0xFFFF8A3D, 0xFFFFE03D, 0xFF4ADE80, 0xFF1EC6B6, 0xFF3B82F6, 0xFF9B5DE5, 0xFFFF5C8D
            };
        }
        Paint gp = new Paint(Paint.ANTI_ALIAS_FLAG);
        gp.setShader(new LinearGradient(0, 0, w, h, gradColors, null, Shader.TileMode.CLAMP));
        rc.drawRect(0, 0, w, h, gp);

        // Subtle glittering shimmer dots & tiny stars hidden in the rainbow
        Paint shimmer = new Paint(Paint.ANTI_ALIAS_FLAG);
        shimmer.setColor(Color.WHITE);
        Random r = new Random(42L + bgIndex);
        Path star = new Path();
        for (int i = 0; i < 65; i++) {
            float sx = r.nextFloat() * w;
            float sy = r.nextFloat() * h;
            float sr = 3f + r.nextFloat() * 7f;
            shimmer.setAlpha(70 + r.nextInt(110));
            if (i % 3 == 0) {
                StickerRenderer.buildStarPath(star, sx, sy, sr * 1.4f, sr * 0.55f, 4);
                rc.drawPath(star, shimmer);
            } else {
                rc.drawCircle(sx, sy, sr * 0.55f, shimmer);
            }
        }

        // Hidden Picture Scratch Art illustration beneath the foil!
        SceneTemplates.drawHiddenScratchArt(rc, scratchPictureIdx, w, h);

        // Animated twinkle stars drifting over revealed rainbow areas
        int twinkleCount = 18;
        twinkleX = new float[twinkleCount];
        twinkleY = new float[twinkleCount];
        twinklePhase = new float[twinkleCount];
        for (int i = 0; i < twinkleCount; i++) {
            twinkleX[i] = r.nextFloat() * w;
            twinkleY[i] = r.nextFloat() * h;
            twinklePhase[i] = r.nextFloat() * (float) (Math.PI * 2.0);
        }
    }

    private void fillScratchFoil(Canvas c, int w, int h) {
        c.drawColor(SCRATCH_FOIL_COLORS[bgIndex % SCRATCH_FOIL_COLORS.length]);
        // Faint starry speckles on top of the foil coat so it looks like real scratch paper!
        Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
        sp.setColor(Color.WHITE);
        Random r = new Random(77L + bgIndex);
        for (int i = 0; i < 55; i++) {
            sp.setAlpha(18 + r.nextInt(45));
            c.drawCircle(r.nextFloat() * w, r.nextFloat() * h, 1.5f + r.nextFloat() * 2.5f, sp);
        }
        // Subtle "Scratch me!" decorative tiny diamond sparkles
        sp.setAlpha(38);
        Path star = new Path();
        for (int i = 0; i < 10; i++) {
            float sx = (0.12f + r.nextFloat() * 0.76f) * w;
            float sy = (0.12f + r.nextFloat() * 0.76f) * h;
            StickerRenderer.buildStarPath(star, sx, sy, 10f, 4f, 4);
            c.drawPath(star, sp);
        }
    }

    private RectF fitCenterRect(int bw, int bh, int vw, int vh) {
        float scale = Math.min((float) vw / bw, (float) vh / bh);
        float rw = bw * scale;
        float rh = bh * scale;
        float left = (vw - rw) * 0.5f;
        float top = (vh - rh) * 0.5f;
        return new RectF(left, top, left + rw, top + rh);
    }

    private void pushUndoSnapshot() {
        if (drawBitmap == null) return;
        Bitmap copy = drawBitmap.copy(Bitmap.Config.ARGB_8888, true);
        if (copy != null) {
            undoStack.push(copy);
            while (undoStack.size() > MAX_HISTORY) {
                Bitmap oldest = undoStack.removeLast();
                if (oldest != null && !oldest.isRecycled()) oldest.recycle();
            }
        }
        for (Bitmap b : redoStack) {
            if (b != null && !b.isRecycled()) b.recycle();
        }
        redoStack.clear();
    }

    private int[] snapshotCbnColors() {
        int[] arr = new int[cbnRegions.size()];
        for (int i = 0; i < cbnRegions.size(); i++) arr[i] = cbnRegions.get(i).filledColor;
        return arr;
    }

    private void restoreCbnColors(int[] arr) {
        int n = Math.min(arr.length, cbnRegions.size());
        for (int i = 0; i < n; i++) cbnRegions.get(i).filledColor = arr[i];
        int matched = countCbnMatched();
        cbnCelebrated = (matched == cbnRegions.size() && !cbnRegions.isEmpty());
        if (cbnListener != null) cbnListener.onProgress(matched, cbnRegions.size(), false);
    }

    private int countCbnMatched() {
        int matched = 0;
        for (ColorByNumberPages.PaintRegion r : cbnRegions) {
            if (r.isCorrect()) matched++;
        }
        return matched;
    }

    private void pushCbnUndoSnapshot() {
        if (cbnRegions.isEmpty()) return;
        cbnUndoStack.push(snapshotCbnColors());
        while (cbnUndoStack.size() > MAX_HISTORY) cbnUndoStack.removeLast();
        cbnRedoStack.clear();
    }

    public boolean undo() {
        if (mode == Mode.COLOR_BY_NUMBER) {
            if (cbnUndoStack.isEmpty()) return false;
            cbnRedoStack.push(snapshotCbnColors());
            restoreCbnColors(cbnUndoStack.pop());
            invalidate();
            return true;
        }
        if (undoStack.isEmpty() || drawBitmap == null) return false;
        Bitmap current = drawBitmap.copy(Bitmap.Config.ARGB_8888, true);
        if (current != null) redoStack.push(current);
        Bitmap prev = undoStack.pop();
        drawBitmap = prev;
        drawCanvas = new Canvas(drawBitmap);
        invalidate();
        return true;
    }

    public boolean redo() {
        if (mode == Mode.COLOR_BY_NUMBER) {
            if (cbnRedoStack.isEmpty()) return false;
            cbnUndoStack.push(snapshotCbnColors());
            restoreCbnColors(cbnRedoStack.pop());
            invalidate();
            return true;
        }
        if (redoStack.isEmpty() || drawBitmap == null) return false;
        Bitmap current = drawBitmap.copy(Bitmap.Config.ARGB_8888, true);
        if (current != null) undoStack.push(current);
        Bitmap next = redoStack.pop();
        drawBitmap = next;
        drawCanvas = new Canvas(drawBitmap);
        invalidate();
        return true;
    }

    public void clearCanvas() {
        if (mode == Mode.COLOR_BY_NUMBER) {
            pushCbnUndoSnapshot();
            for (ColorByNumberPages.PaintRegion r : cbnRegions) r.filledColor = 0;
            cbnCelebrated = false;
            fireworkParticles.clear();
            if (cbnListener != null) cbnListener.onProgress(0, cbnRegions.size(), false);
            invalidate();
            return;
        }
        if (drawCanvas == null) return;
        pushUndoSnapshot();
        fireworkParticles.clear();
        if (mode == Mode.SCRATCH_OFF) {
            fillScratchFoil(drawCanvas, drawBitmap.getWidth(), drawBitmap.getHeight());
            scratchMilestone50 = false;
            scratchMilestone80 = false;
            scratchSparks.clear();
            recoatAnimating = true;
            recoatProgress = 0f;
            lastFxFrameNs = System.nanoTime();
            if (scratchListener != null) scratchListener.onProgress(0, false, false);
        } else {
            drawCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        }
        if (mode == Mode.TRACE) {
            traceHits = new boolean[traceCheckpoints.size()];
            traceCelebrated = false;
            if (traceListener != null) traceListener.onProgress(0, false);
        }
        invalidate();
    }

    public Bitmap exportCompositeBitmap() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return null;
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        if (mode == Mode.SCRATCH_OFF && scratchRainbowBitmap != null) {
            c.drawBitmap(scratchRainbowBitmap, 0, 0, null);
        } else {
            c.drawColor(BG_COLORS[bgIndex]);
        }
        if (mode == Mode.COLOR_BY_NUMBER) {
            ColorByNumberPages.drawRegions(c, cbnRegions, w, h);
        }
        if (drawBitmap != null) c.drawBitmap(drawBitmap, 0, 0, null);
        if (mode == Mode.COLORING) {
            SceneTemplates.drawColoringOutlineHighContrast(
                    c, templateIndex, w, h, isDarkBackground());
        }
        return out;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        boolean needsNextFrame = false;

        long nowNs = System.nanoTime();
        float dt = (lastFxFrameNs == 0L) ? 0.016f : Math.min(0.05f, (nowNs - lastFxFrameNs) / 1e9f);
        lastFxFrameNs = nowNs;

        // Background sheet (or hidden animated rainbow layer in Scratch-Off mode)
        if (mode == Mode.SCRATCH_OFF && scratchRainbowBitmap != null) {
            canvas.drawBitmap(scratchRainbowBitmap, 0, 0, bitmapPaint);
            drawRainbowShimmerAndTwinkles(canvas, w, h, dt);
            needsNextFrame = true;
        } else {
            canvas.drawColor(BG_COLORS[bgIndex]);

            // Subtle polka paper texture on Cream background
            if (bgIndex == 1) {
                Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
                dot.setColor(0x148B5CF6);
                int step = 48;
                for (int y = step / 2; y < h; y += step) {
                    for (int x = step / 2; x < w; x += step) {
                        canvas.drawCircle(x, y, 3f, dot);
                    }
                }
            }
        }

        // Color by Number vector regions sit cleanly beneath any optional decorations
        if (mode == Mode.COLOR_BY_NUMBER) {
            ColorByNumberPages.drawRegions(canvas, cbnRegions, w, h);
        }

        // Trace guide sits behind user strokes so kids see their progress shine on top
        if (mode == Mode.TRACE && tracePath != null) {
            SceneTemplates.drawTraceGuide(canvas, tracePath, traceCheckpoints,
                    traceHits, isDarkBackground());
        }

        // Main drawing bitmap (or scratchable foil layer in Scratch-Off mode)
        if (drawBitmap != null) {
            canvas.drawBitmap(drawBitmap, 0, 0, bitmapPaint);
        }

        // Coloring page outline always rendered freshly as crisp vector lines on top
        if (mode == Mode.COLORING) {
            SceneTemplates.drawColoringOutlineHighContrast(
                    canvas, templateIndex, w, h, isDarkBackground());
        }

        // Symmetry guide lines (1x, 2x, 4x, 6x Rangoli, 8x Rangoli)
        if (symmetry != Symmetry.NONE) {
            guideLinePaint.setColor(isDarkBackground() ? 0x55FFFFFF : 0x448B5CF6);
            guideLinePaint.setPathEffect(new DashPathEffect(new float[]{12f, 12f}, 0f));
            int rad = radialCount();
            if (rad > 0) {
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float maxR = (float) Math.hypot(cx, cy);
                double[] cos = radialCos();
                double[] sin = radialSin();
                int diameters = rad / 2;
                for (int i = 0; i < diameters; i++) {
                    float dx = (float) (cos[i] * maxR);
                    float dy = (float) (sin[i] * maxR);
                    canvas.drawLine(cx - dx, cy - dy, cx + dx, cy + dy, guideLinePaint);
                }
                // Delicate center lotus guide dot
                Paint centerDot = new Paint(Paint.ANTI_ALIAS_FLAG);
                centerDot.setStyle(Paint.Style.STROKE);
                centerDot.setStrokeWidth(3f);
                centerDot.setColor(isDarkBackground() ? 0x66FFC93C : 0x55FF5C8D);
                canvas.drawCircle(cx, cy, 18f, centerDot);
                centerDot.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, 5f, centerDot);
            } else {
                canvas.drawLine(w * 0.5f, 0, w * 0.5f, h, guideLinePaint);
                if (symmetry == Symmetry.KALEIDOSCOPE) {
                    canvas.drawLine(0, h * 0.5f, w, h * 0.5f, guideLinePaint);
                }
            }
            guideLinePaint.setPathEffect(null);
        }

        // Joyful flying foil flakes & rainbow sparkle particles
        if (!scratchSparks.isEmpty()) {
            drawScratchSparks(canvas, dt);
            needsNextFrame = true;
        }

        // Blooming animated fireworks explosions
        if (!fireworkParticles.isEmpty()) {
            drawFireworkParticles(canvas, dt);
            needsNextFrame = true;
        }

        // Playful golden sparkle curtain wipe on Re-coat
        if (recoatAnimating) {
            recoatProgress += dt * 2.3f;
            float sweepY = Math.min(1f, recoatProgress) * (h + 80f) - 40f;
            sparkFxPaint.setStyle(Paint.Style.FILL);
            sparkFxPaint.setShader(new LinearGradient(
                    0, sweepY - 50f, 0, sweepY + 30f,
                    new int[]{0x00FFC93C, 0xCCFFFFFF, 0xCCFFC93C, 0x00FFC93C},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, sweepY - 50f, w, sweepY + 30f, sparkFxPaint);
            sparkFxPaint.setShader(null);
            // Sparkle crest dots along the wipe bar
            for (int i = 0; i < 9; i++) {
                float sx = (i + 0.5f) * (w / 9f);
                float sy = sweepY + (float) Math.sin(recoatProgress * 14f + i) * 10f;
                sparkFxPaint.setColor(SCRATCH_SPARK_COLORS[i % SCRATCH_SPARK_COLORS.length]);
                sparkFxPaint.setAlpha((int) (255 * Math.max(0f, 1f - recoatProgress)));
                StickerRenderer.buildStarPath(tempStar, sx, sy, 14f, 6f, 4);
                canvas.drawPath(tempStar, sparkFxPaint);
            }
            sparkFxPaint.setAlpha(255);
            if (recoatProgress >= 1f) {
                recoatAnimating = false;
                recoatProgress = 0f;
            } else {
                needsNextFrame = true;
            }
        }

        if (needsNextFrame) {
            postInvalidateOnAnimation();
        }
    }

    private void drawRainbowShimmerAndTwinkles(Canvas canvas, int w, int h, float dt) {
        shimmerPhase += dt;
        // Soft diagonal light sheen slowly drifting behind the foil
        float bandX = ((shimmerPhase * 0.22f) % 1.8f - 0.4f) * w;
        sparkFxPaint.setStyle(Paint.Style.FILL);
        sparkFxPaint.setShader(new LinearGradient(
                bandX - 110f, 0, bandX + 110f, h * 0.65f,
                new int[]{0x00FFFFFF, 0x44FFFFFF, 0x00FFFFFF},
                null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, sparkFxPaint);
        sparkFxPaint.setShader(null);

        // Pulsing twinkling starlight over the rainbow
        for (int i = 0; i < twinkleX.length; i++) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(shimmerPhase * 3.4f + twinklePhase[i]);
            if (pulse > 0.35f) {
                float r = 6f + pulse * 10f;
                sparkFxPaint.setColor(Color.WHITE);
                sparkFxPaint.setAlpha((int) (pulse * 190));
                StickerRenderer.buildStarPath(tempStar, twinkleX[i], twinkleY[i], r, r * 0.38f, 4);
                canvas.drawPath(tempStar, sparkFxPaint);
            }
        }
        sparkFxPaint.setAlpha(255);
    }

    private void spawnScratchSparks(float cx, float cy, int count) {
        if (mode != Mode.SCRATCH_OFF) return;
        for (int i = 0; i < count; i++) {
            if (scratchSparks.size() >= MAX_SPARKS) {
                scratchSparks.remove(0);
            }
            ScratchSpark s = new ScratchSpark();
            s.x = cx + (random.nextFloat() - 0.5f) * 20f;
            s.y = cy + (random.nextFloat() - 0.5f) * 20f;
            double ang = random.nextDouble() * Math.PI * 2.0;
            float speed = 90f + random.nextFloat() * 240f;
            s.vx = (float) Math.cos(ang) * speed;
            s.vy = (float) Math.sin(ang) * speed - 95f;
            s.size = 7f + random.nextFloat() * 11f;
            s.angle = random.nextFloat() * 360f;
            s.vAngle = (random.nextFloat() - 0.5f) * 460f;
            s.life = 0f;
            s.maxLife = 0.45f + random.nextFloat() * 0.45f;
            s.kind = random.nextInt(3);
            if (s.kind == 0) {
                // Shiny metallic foil flake
                s.color = (random.nextBoolean()) ? 0xFFE2E8F0 : 0xFFFFE066;
            } else {
                s.color = SCRATCH_SPARK_COLORS[random.nextInt(SCRATCH_SPARK_COLORS.length)];
            }
            scratchSparks.add(s);
        }
    }

    private void drawScratchSparks(Canvas canvas, float dt) {
        sparkFxPaint.setStyle(Paint.Style.FILL);
        for (int i = scratchSparks.size() - 1; i >= 0; i--) {
            ScratchSpark s = scratchSparks.get(i);
            s.life += dt;
            if (s.life >= s.maxLife) {
                scratchSparks.remove(i);
                continue;
            }
            s.vy += 420f * dt;
            s.vx *= (1f - 1.5f * dt);
            s.x += s.vx * dt;
            s.y += s.vy * dt;
            s.angle += s.vAngle * dt;

            float t = s.life / s.maxLife;
            float alpha = Math.max(0f, 1f - t);
            float scale = 1f - 0.45f * t;
            sparkFxPaint.setColor(s.color);
            sparkFxPaint.setAlpha((int) (alpha * 255));

            canvas.save();
            canvas.translate(s.x, s.y);
            canvas.rotate(s.angle);
            float sz = s.size * scale;
            if (s.kind == 0) {
                canvas.drawRoundRect(-sz * 0.65f, -sz * 0.30f, sz * 0.65f, sz * 0.30f,
                        3f, 3f, sparkFxPaint);
            } else if (s.kind == 1) {
                StickerRenderer.buildStarPath(tempStar, 0, 0, sz * 0.9f, sz * 0.38f, 4);
                canvas.drawPath(tempStar, sparkFxPaint);
            } else {
                canvas.drawCircle(0, 0, sz * 0.48f, sparkFxPaint);
            }
            canvas.restore();
        }
        sparkFxPaint.setAlpha(255);
    }

    private void drawFireworkParticles(Canvas canvas, float dt) {
        sparkFxPaint.setStyle(Paint.Style.FILL);
        for (int i = fireworkParticles.size() - 1; i >= 0; i--) {
            FireworkParticle p = fireworkParticles.get(i);
            p.life += dt;
            if (p.life >= p.maxLife) {
                fireworkParticles.remove(i);
                continue;
            }
            float drag = p.ring ? 1.8f : 2.6f;
            p.vx *= (1f - drag * dt);
            p.vy *= (1f - drag * dt);
            p.vy += (p.ring ? 40f : 150f) * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;

            float t = p.life / p.maxLife;
            float alpha = Math.max(0f, 1f - t * t);
            float sz = p.size * (p.ring ? (1f - 0.35f * t) : (1f - 0.65f * t));
            sparkFxPaint.setColor(p.color);
            sparkFxPaint.setAlpha((int) (alpha * 255));
            if (p.ring) {
                canvas.drawCircle(p.x, p.y, Math.max(1.5f, sz), sparkFxPaint);
            } else {
                StickerRenderer.buildStarPath(tempStar, p.x, p.y, Math.max(2f, sz * 1.4f),
                        Math.max(1f, sz * 0.52f), 4);
                canvas.drawPath(tempStar, sparkFxPaint);
            }
        }
        sparkFxPaint.setAlpha(255);
    }

    private void handleColorByNumberTap(float x, float y) {
        int ix = (int) x;
        int iy = (int) y;
        // Iterate in reverse so smaller inner regions (windows, spots, gems) win over outer body
        for (int i = cbnRegions.size() - 1; i >= 0; i--) {
            ColorByNumberPages.PaintRegion r = cbnRegions.get(i);
            if (r.hitRegion.contains(ix, iy)) {
                if (r.filledColor == brushColor) {
                    if (soundEffects != null) soundEffects.playPop();
                    return;
                }
                pushCbnUndoSnapshot();
                r.filledColor = brushColor;
                int matched = countCbnMatched();
                int total = cbnRegions.size();
                boolean completedNow = false;
                if (matched == total && total > 0 && !cbnCelebrated) {
                    cbnCelebrated = true;
                    completedNow = true;
                } else if (soundEffects != null) {
                    if (r.isCorrect()) soundEffects.playSparkle();
                    else soundEffects.playPop();
                }
                if (cbnListener != null) cbnListener.onProgress(matched, total, completedNow);
                invalidate();
                return;
            }
        }
    }

    private void checkScratchProgress(boolean force) {
        if (mode != Mode.SCRATCH_OFF || drawBitmap == null || scratchListener == null) return;
        long now = System.currentTimeMillis();
        if (!force && now - lastScratchMeasureMs < 140L) return;
        lastScratchMeasureMs = now;

        int w = drawBitmap.getWidth();
        int h = drawBitmap.getHeight();
        int cols = 20;
        int rows = 20;
        int revealed = 0;
        int total = cols * rows;
        for (int r = 0; r < rows; r++) {
            int y = ((r * 2 + 1) * h) / (rows * 2);
            for (int c = 0; c < cols; c++) {
                int x = ((c * 2 + 1) * w) / (cols * 2);
                if (Color.alpha(drawBitmap.getPixel(x, y)) < 128) {
                    revealed++;
                }
            }
        }
        int pct = Math.min(100, Math.round((revealed * 100f) / total));
        boolean hit50 = false;
        boolean hit80 = false;
        if (pct >= 50 && !scratchMilestone50) {
            scratchMilestone50 = true;
            hit50 = true;
        }
        if (pct >= 80 && !scratchMilestone80) {
            scratchMilestone80 = true;
            hit80 = true;
        }
        scratchListener.onProgress(pct, hit50, hit80);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mode == Mode.COLOR_BY_NUMBER) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                getParent().requestDisallowInterceptTouchEvent(true);
                handleColorByNumberTap(event.getX(), event.getY());
            } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                    || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                getParent().requestDisallowInterceptTouchEvent(false);
            }
            return true;
        }
        if (drawCanvas == null) return false;
        float x = event.getX();
        float y = event.getY();

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                if (tool == Tool.STICKER) {
                    pushUndoSnapshot();
                    stampWithSymmetry(x, y);
                    if (soundEffects != null) soundEffects.playStamp();
                    invalidate();
                    return true;
                }
                if (tool == Tool.BUCKET && mode != Mode.SCRATCH_OFF) {
                    pushUndoSnapshot();
                    floodFill((int) x, (int) y, brushColor);
                    if (soundEffects != null) soundEffects.playFill();
                    invalidate();
                    return true;
                }
                pushUndoSnapshot();
                isDrawing = true;
                lastX = x;
                lastY = y;
                lastRollerX = x;
                lastRollerY = y;
                if (tool == Tool.ROLLER && mode != Mode.SCRATCH_OFF) {
                    stampRollerWithSymmetry(x, y, 0f);
                    if (soundEffects != null) soundEffects.playStamp();
                    checkTraceHit(x, y);
                    invalidate();
                    return true;
                }
                if (tool == Tool.FIREWORKS && mode != Mode.SCRATCH_OFF) {
                    launchFireworksWithSymmetry(x, y);
                    lastFireworkStampMs = System.currentTimeMillis();
                    checkTraceHit(x, y);
                    invalidate();
                    return true;
                }
                activePath.reset();
                activePath.moveTo(x, y);
                drawStrokeSegment(lastX, lastY, x + 0.1f, y + 0.1f);
                checkTraceHit(x, y);
                checkScratchProgress(false);
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (!isDrawing) return true;
                if (tool == Tool.ROLLER && mode != Mode.SCRATCH_OFF) {
                    stampRollerAlongSegment(x, y);
                    checkTraceHit(x, y);
                    lastX = x;
                    lastY = y;
                    invalidate();
                    return true;
                }
                if (tool == Tool.FIREWORKS && mode != Mode.SCRATCH_OFF) {
                    long now = System.currentTimeMillis();
                    float dist = (float) Math.hypot(x - lastX, y - lastY);
                    if (now - lastFireworkStampMs >= 115L || dist >= 72f) {
                        launchFireworksWithSymmetry(x, y);
                        lastFireworkStampMs = now;
                        lastX = x;
                        lastY = y;
                    }
                    checkTraceHit(x, y);
                    invalidate();
                    return true;
                }
                int history = event.getHistorySize();
                for (int i = 0; i < history; i++) {
                    float hx = event.getHistoricalX(i);
                    float hy = event.getHistoricalY(i);
                    drawStrokeSegment(lastX, lastY, hx, hy);
                    checkTraceHit(hx, hy);
                    lastX = hx;
                    lastY = hy;
                }
                drawStrokeSegment(lastX, lastY, x, y);
                checkTraceHit(x, y);
                checkScratchProgress(false);
                lastX = x;
                lastY = y;
                invalidate();
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDrawing = false;
                checkScratchProgress(true);
                getParent().requestDisallowInterceptTouchEvent(false);
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void stampWithSymmetry(float x, float y) {
        float w = getWidth();
        float h = getHeight();
        float radius = Math.max(36f, brushSizePx * 2.2f);
        int rad = radialCount();
        if (rad > 0) {
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float dx = x - cx;
            float dy = y - cy;
            double[] cos = radialCos();
            double[] sin = radialSin();
            float scale = (rad == 8) ? 0.78f : 0.86f;
            for (int k = 0; k < rad; k++) {
                float rx = (float) (cx + dx * cos[k] - dy * sin[k]);
                float ry = (float) (cy + dx * sin[k] + dy * cos[k]);
                StickerRenderer.drawSticker(drawCanvas, selectedSticker, rx, ry, radius * scale, 0);
            }
            return;
        }
        StickerRenderer.drawSticker(drawCanvas, selectedSticker, x, y, radius, 0);
        if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
            StickerRenderer.drawSticker(drawCanvas, selectedSticker, w - x, y, radius, 0);
        }
        if (symmetry == Symmetry.KALEIDOSCOPE) {
            StickerRenderer.drawSticker(drawCanvas, selectedSticker, x, h - y, radius, 0);
            StickerRenderer.drawSticker(drawCanvas, selectedSticker, w - x, h - y, radius, 0);
        }
    }

    private void stampRollerAlongSegment(float x, float y) {
        float spacing = Math.max(28f, brushSizePx * 1.45f);
        float dx = x - lastRollerX;
        float dy = y - lastRollerY;
        float dist = (float) Math.hypot(dx, dy);
        if (dist < spacing) return;

        float angleDeg = (float) Math.toDegrees(Math.atan2(dy, dx));
        int steps = (int) (dist / spacing);
        float ux = dx / dist;
        float uy = dy / dist;
        for (int i = 1; i <= steps; i++) {
            float sx = lastRollerX + ux * spacing * i;
            float sy = lastRollerY + uy * spacing * i;
            stampRollerWithSymmetry(sx, sy, angleDeg);
        }
        lastRollerX += ux * spacing * steps;
        lastRollerY += uy * spacing * steps;
        long now = System.currentTimeMillis();
        if (soundEffects != null && now - lastSparkleSoundMs > 220L) {
            lastSparkleSoundMs = now;
            soundEffects.playPop();
        }
    }

    private void stampRollerWithSymmetry(float x, float y, float angleDeg) {
        float w = getWidth();
        float h = getHeight();
        float r = Math.max(12f, brushSizePx * 0.72f);
        rainbowHue = (rainbowHue + 18f) % 360f;
        int tint = (rollerPattern == 6) ? Color.HSVToColor(new float[]{rainbowHue, 0.90f, 1.0f}) : brushColor;
        int rad = radialCount();
        if (rad > 0) {
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float dx = x - cx;
            float dy = y - cy;
            double[] cos = radialCos();
            double[] sin = radialSin();
            float stepAngle = 360f / rad;
            for (int k = 0; k < rad; k++) {
                float rx = (float) (cx + dx * cos[k] - dy * sin[k]);
                float ry = (float) (cy + dx * sin[k] + dy * cos[k]);
                drawRollerIcon(drawCanvas, rollerPattern, rx, ry, r * 0.92f, tint, angleDeg + k * stepAngle);
            }
            return;
        }
        drawRollerIcon(drawCanvas, rollerPattern, x, y, r, tint, angleDeg);
        if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
            drawRollerIcon(drawCanvas, rollerPattern, w - x, y, r, tint, 180f - angleDeg);
        }
        if (symmetry == Symmetry.KALEIDOSCOPE) {
            drawRollerIcon(drawCanvas, rollerPattern, x, h - y, r, tint, -angleDeg);
            drawRollerIcon(drawCanvas, rollerPattern, w - x, h - y, r, tint, 180f + angleDeg);
        }
    }

    public static void drawRollerIcon(Canvas canvas, int pattern, float cx, float cy,
                                      float r, int color, float angleDeg) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.FILL);
        Path path = new Path();
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(angleDeg * 0.35f);

        switch (pattern % ROLLER_COUNT) {
            case 0: // Stars
                StickerRenderer.buildStarPath(path, 0, 0, r * 1.1f, r * 0.48f, 5);
                canvas.drawPath(path, p);
                break;
            case 1: // Hearts
                path.moveTo(0, r * 0.85f);
                path.cubicTo(-r * 1.15f, r * 0.25f, -r * 0.95f, -r * 0.85f, 0, -r * 0.28f);
                path.cubicTo(r * 0.95f, -r * 0.85f, r * 1.15f, r * 0.25f, 0, r * 0.85f);
                path.close();
                canvas.drawPath(path, p);
                break;
            case 2: // Flowers
                for (int i = 0; i < 5; i++) {
                    double a = i * (Math.PI * 2.0 / 5.0);
                    canvas.drawCircle((float) Math.cos(a) * r * 0.56f,
                            (float) Math.sin(a) * r * 0.56f, r * 0.42f, p);
                }
                p.setColor(0xFFFFE03D);
                canvas.drawCircle(0, 0, r * 0.36f, p);
                break;
            case 3: // Paws
                canvas.drawOval(new RectF(-r * 0.58f, -r * 0.08f, r * 0.58f, r * 0.80f), p);
                canvas.drawCircle(-r * 0.55f, -r * 0.28f, r * 0.26f, p);
                canvas.drawCircle(-r * 0.18f, -r * 0.58f, r * 0.26f, p);
                canvas.drawCircle(r * 0.18f, -r * 0.58f, r * 0.26f, p);
                canvas.drawCircle(r * 0.55f, -r * 0.28f, r * 0.26f, p);
                break;
            case 4: // Bubbles
                p.setAlpha(155);
                canvas.drawCircle(0, 0, r * 0.92f, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(2.5f, r * 0.16f));
                p.setAlpha(240);
                canvas.drawCircle(0, 0, r * 0.92f, p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.WHITE);
                p.setAlpha(220);
                canvas.drawCircle(-r * 0.32f, -r * 0.32f, r * 0.26f, p);
                break;
            case 5: // Diamonds
                path.moveTo(0, -r * 1.05f);
                path.lineTo(r * 0.78f, 0);
                path.lineTo(0, r * 1.05f);
                path.lineTo(-r * 0.78f, 0);
                path.close();
                canvas.drawPath(path, p);
                p.setColor(0x99FFFFFF);
                path.reset();
                path.moveTo(0, -r * 0.52f);
                path.lineTo(r * 0.32f, 0);
                path.lineTo(0, r * 0.22f);
                path.lineTo(-r * 0.32f, 0);
                path.close();
                canvas.drawPath(path, p);
                break;
            case 6: { // Rainbows
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeCap(Paint.Cap.ROUND);
                float sw = Math.max(2.5f, r * 0.24f);
                p.setStrokeWidth(sw);
                int[] rb = {0xFFFF3B6B, 0xFFFFC93C, 0xFF1EC6B6, 0xFF8B5CF6};
                for (int i = 0; i < rb.length; i++) {
                    float rr = r * 0.95f - i * (sw * 0.88f);
                    if (rr <= 2f) break;
                    p.setColor(rb[i]);
                    canvas.drawArc(new RectF(-rr, -rr * 0.7f, rr, rr * 1.3f), 180, 180, false, p);
                }
                break;
            }
            default: // Leaves
                path.moveTo(-r * 0.85f, r * 0.40f);
                path.quadTo(-r * 0.10f, -r * 0.95f, r * 0.95f, -r * 0.45f);
                path.quadTo(r * 0.15f, r * 0.92f, -r * 0.85f, r * 0.40f);
                path.close();
                canvas.drawPath(path, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(2f, r * 0.12f));
                p.setColor(0xBBFFFFFF);
                canvas.drawLine(-r * 0.65f, r * 0.28f, r * 0.70f, -r * 0.30f, p);
                break;
        }
        canvas.restore();
    }

    private void launchFireworksWithSymmetry(float x, float y) {
        float w = getWidth();
        float h = getHeight();
        rainbowHue = (rainbowHue + 34f) % 360f;
        int c1 = Color.HSVToColor(new float[]{rainbowHue, 0.92f, 1.0f});
        int c2 = Color.HSVToColor(new float[]{(rainbowHue + 52f) % 360f, 0.88f, 1.0f});
        int rad = radialCount();
        if (rad > 0) {
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float dx = x - cx;
            float dy = y - cy;
            double[] cos = radialCos();
            double[] sin = radialSin();
            for (int k = 0; k < rad; k++) {
                float rx = (float) (cx + dx * cos[k] - dy * sin[k]);
                float ry = (float) (cy + dx * sin[k] + dy * cos[k]);
                drawFireworkStamp(rx, ry, c1, c2, 0.72f);
                if (k % 2 == 0) spawnFireworkBurst(rx, ry, c1, c2, 10);
            }
        } else {
            drawFireworkStamp(x, y, c1, c2, 1.0f);
            spawnFireworkBurst(x, y, c1, c2, 22);
            if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
                drawFireworkStamp(w - x, y, c2, c1, 0.95f);
                spawnFireworkBurst(w - x, y, c2, c1, 14);
            }
            if (symmetry == Symmetry.KALEIDOSCOPE) {
                drawFireworkStamp(x, h - y, c2, c1, 0.92f);
                drawFireworkStamp(w - x, h - y, c1, c2, 0.92f);
                spawnFireworkBurst(x, h - y, c2, c1, 8);
                spawnFireworkBurst(w - x, h - y, c1, c2, 8);
            }
        }
        long now = System.currentTimeMillis();
        if (soundEffects != null && now - lastSparkleSoundMs > 180L) {
            lastSparkleSoundMs = now;
            soundEffects.playSparkle();
        }
    }

    private void drawFireworkStamp(float cx, float cy, int c1, int c2, float scale) {
        float outerR = Math.max(26f, brushSizePx * 2.15f) * scale;
        float innerR = outerR * 0.48f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStrokeCap(Paint.Cap.ROUND);

        // Outer glowing rays
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(3f, brushSizePx * 0.22f) * scale);
        p.setMaskFilter(new BlurMaskFilter(Math.max(4f, brushSizePx * 0.30f), BlurMaskFilter.Blur.NORMAL));
        int rays = 12;
        for (int i = 0; i < rays; i++) {
            double a = i * (Math.PI * 2.0 / rays) + random.nextDouble() * 0.14;
            float rStart = outerR * 0.22f;
            float rEnd = outerR * (0.76f + random.nextFloat() * 0.28f);
            p.setColor(i % 2 == 0 ? c1 : c2);
            drawCanvas.drawLine(
                    cx + (float) Math.cos(a) * rStart, cy + (float) Math.sin(a) * rStart,
                    cx + (float) Math.cos(a) * rEnd, cy + (float) Math.sin(a) * rEnd, p);
        }
        p.setMaskFilter(null);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < rays; i++) {
            double a = i * (Math.PI * 2.0 / rays);
            float dotR = outerR * (i % 2 == 0 ? 0.94f : 0.68f);
            p.setColor(i % 2 == 0 ? c2 : Color.WHITE);
            if (!isDarkBackground() && p.getColor() == Color.WHITE) p.setColor(c1);
            drawCanvas.drawCircle(cx + (float) Math.cos(a) * dotR,
                    cy + (float) Math.sin(a) * dotR, Math.max(3f, outerR * 0.085f), p);
        }
        // Bright inner star core
        p.setColor(isDarkBackground() ? Color.WHITE : c1);
        StickerRenderer.buildStarPath(tempStar, cx, cy, innerR * 0.68f, innerR * 0.26f, 4);
        drawCanvas.drawPath(tempStar, p);
    }

    private void spawnFireworkBurst(float cx, float cy, int c1, int c2, int count) {
        int[] palette = {c1, c2, 0xFFFFE03D, 0xFFFFFFFF, brushColor};
        for (int i = 0; i < count; i++) {
            if (fireworkParticles.size() >= MAX_FIREWORKS) {
                fireworkParticles.remove(0);
            }
            FireworkParticle p = new FireworkParticle();
            double a = (i * Math.PI * 2.0 / count) + (random.nextDouble() - 0.5) * 0.25;
            boolean isRing = (i % 2 == 0);
            float speed = isRing
                    ? (130f + random.nextFloat() * 140f)
                    : (75f + random.nextFloat() * 210f);
            p.x = cx;
            p.y = cy;
            p.vx = (float) Math.cos(a) * speed;
            p.vy = (float) Math.sin(a) * speed;
            p.size = isRing ? (5f + random.nextFloat() * 5f) : (7f + random.nextFloat() * 8f);
            p.life = 0f;
            p.maxLife = isRing ? (0.48f + random.nextFloat() * 0.22f) : (0.55f + random.nextFloat() * 0.35f);
            p.ring = isRing;
            int col = palette[random.nextInt(palette.length)];
            if (!isDarkBackground() && col == Color.WHITE) col = c2;
            p.color = col;
            fireworkParticles.add(p);
        }
    }

    private void drawStrokeSegment(float x1, float y1, float x2, float y2) {
        float w = getWidth();
        float h = getHeight();
        int rad = radialCount();

        if (tool == Tool.SPARKLE) {
            if (rad > 0) {
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float dx = x2 - cx;
                float dy = y2 - cy;
                double[] cos = radialCos();
                double[] sin = radialSin();
                for (int k = 0; k < rad; k++) {
                    float rx = (float) (cx + dx * cos[k] - dy * sin[k]);
                    float ry = (float) (cy + dx * sin[k] + dy * cos[k]);
                    scatterSparkles(rx, ry);
                    if (mode == Mode.SCRATCH_OFF && k % 2 == 0) spawnScratchSparks(rx, ry, 2);
                }
            } else {
                scatterSparkles(x2, y2);
                if (mode == Mode.SCRATCH_OFF) spawnScratchSparks(x2, y2, 3);
                if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
                    scatterSparkles(w - x2, y2);
                    if (mode == Mode.SCRATCH_OFF) spawnScratchSparks(w - x2, y2, 2);
                }
                if (symmetry == Symmetry.KALEIDOSCOPE) {
                    scatterSparkles(x2, h - y2);
                    scatterSparkles(w - x2, h - y2);
                }
            }
            long now = System.currentTimeMillis();
            if (soundEffects != null && now - lastSparkleSoundMs > 250L) {
                lastSparkleSoundMs = now;
                soundEffects.playSparkle();
            }
            return;
        }

        if (tool == Tool.RAINBOW) {
            rainbowHue = (rainbowHue + 4.5f) % 360f;
        }

        if (rad > 0) {
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float dx1 = x1 - cx;
            float dy1 = y1 - cy;
            float dx2 = x2 - cx;
            float dy2 = y2 - cy;
            double[] cos = radialCos();
            double[] sin = radialSin();
            for (int k = 0; k < rad; k++) {
                float rx1 = (float) (cx + dx1 * cos[k] - dy1 * sin[k]);
                float ry1 = (float) (cy + dx1 * sin[k] + dy1 * cos[k]);
                float rx2 = (float) (cx + dx2 * cos[k] - dy2 * sin[k]);
                float ry2 = (float) (cy + dx2 * sin[k] + dy2 * cos[k]);
                drawSingleSegment(rx1, ry1, rx2, ry2);
                if (mode == Mode.SCRATCH_OFF && k % 2 == 0) spawnScratchSparks(rx2, ry2, 1);
            }
            maybePlayScratchChime();
            return;
        }

        drawSingleSegment(x1, y1, x2, y2);
        if (mode == Mode.SCRATCH_OFF) spawnScratchSparks(x2, y2, 3);
        if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
            drawSingleSegment(w - x1, y1, w - x2, y2);
            if (mode == Mode.SCRATCH_OFF) spawnScratchSparks(w - x2, y2, 2);
        }
        if (symmetry == Symmetry.KALEIDOSCOPE) {
            drawSingleSegment(x1, h - y1, x2, h - y2);
            drawSingleSegment(w - x1, h - y1, w - x2, h - y2);
            if (mode == Mode.SCRATCH_OFF) {
                spawnScratchSparks(x2, h - y2, 1);
                spawnScratchSparks(w - x2, h - y2, 1);
            }
        }
        maybePlayScratchChime();
    }

    private void maybePlayScratchChime() {
        if (mode != Mode.SCRATCH_OFF || soundEffects == null) return;
        long now = System.currentTimeMillis();
        if (now - lastSparkleSoundMs > 290L) {
            lastSparkleSoundMs = now;
            soundEffects.playSparkle();
        }
    }

    private void drawSingleSegment(float x1, float y1, float x2, float y2) {
        if (mode == Mode.SCRATCH_OFF || tool == Tool.ERASER) {
            float width = (mode == Mode.SCRATCH_OFF) ? brushSizePx * 1.45f : brushSizePx * 1.9f;
            erasePaint.setStrokeWidth(width);
            drawCanvas.drawLine(x1, y1, x2, y2, erasePaint);
        } else if (tool == Tool.NEON) {
            glowPaint.setColor(brushColor);
            glowPaint.setStrokeWidth(brushSizePx * 1.85f);
            glowPaint.setMaskFilter(new BlurMaskFilter(Math.max(8f, brushSizePx * 0.65f),
                    BlurMaskFilter.Blur.NORMAL));
            drawCanvas.drawLine(x1, y1, x2, y2, glowPaint);
            if (isDarkBackground()) {
                corePaint.setColor(Color.WHITE);
            } else {
                // Blend brush color with a touch of white so neon still pops on light paper
                int r = (Color.red(brushColor) * 65 + 255 * 35) / 100;
                int g = (Color.green(brushColor) * 65 + 255 * 35) / 100;
                int b = (Color.blue(brushColor) * 65 + 255 * 35) / 100;
                corePaint.setColor(Color.rgb(r, g, b));
            }
            corePaint.setStrokeWidth(Math.max(4f, brushSizePx * 0.50f));
            drawCanvas.drawLine(x1, y1, x2, y2, corePaint);
        } else if (tool == Tool.RAINBOW) {
            drawPaint.setColor(Color.HSVToColor(new float[]{rainbowHue, 0.90f, 1.0f}));
            drawPaint.setStrokeWidth(brushSizePx);
            drawCanvas.drawLine(x1, y1, x2, y2, drawPaint);
        } else {
            drawPaint.setColor(brushColor);
            drawPaint.setStrokeWidth(brushSizePx);
            drawCanvas.drawLine(x1, y1, x2, y2, drawPaint);
        }
    }

    private void scatterSparkles(float cx, float cy) {
        if (mode == Mode.SCRATCH_OFF) {
            // Scratch out twinkling star-shaped rainbow cutouts!
            Paint starClear = new Paint(Paint.ANTI_ALIAS_FLAG);
            starClear.setStyle(Paint.Style.FILL);
            starClear.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            float spread = brushSizePx * 1.6f;
            for (int i = 0; i < 2; i++) {
                float sx = cx + (random.nextFloat() - 0.5f) * spread * 2f;
                float sy = cy + (random.nextFloat() - 0.5f) * spread * 2f;
                float r = 10f + random.nextFloat() * Math.max(10f, brushSizePx * 0.7f);
                StickerRenderer.buildStarPath(tempStar, sx, sy, r, r * 0.42f, 5);
                drawCanvas.drawPath(tempStar, starClear);
            }
            return;
        }
        int[] sparklePalette = {
                brushColor, 0xFFFFC93C, 0xFFFFFFFF, 0xFFFF5C8D, 0xFF1EC6B6, 0xFF8B5CF6
        };
        float spread = brushSizePx * 1.9f;
        for (int i = 0; i < 3; i++) {
            float sx = cx + (random.nextFloat() - 0.5f) * spread * 2f;
            float sy = cy + (random.nextFloat() - 0.5f) * spread * 2f;
            float r = 6f + random.nextFloat() * Math.max(8f, brushSizePx * 0.55f);
            int c = sparklePalette[random.nextInt(sparklePalette.length)];
            sparklePaint.setColor(c);
            sparklePaint.setAlpha(200 + random.nextInt(56));
            if (random.nextBoolean()) {
                StickerRenderer.buildStarPath(tempStar, sx, sy, r, r * 0.4f, 4);
                drawCanvas.drawPath(tempStar, sparklePaint);
            } else {
                drawCanvas.drawCircle(sx, sy, r * 0.55f, sparklePaint);
            }
        }
        sparklePaint.setAlpha(255);
    }

    private void checkTraceHit(float x, float y) {
        if (mode != Mode.TRACE || traceCheckpoints.isEmpty()) return;
        if (tool == Tool.ERASER || tool == Tool.STICKER || tool == Tool.BUCKET) return;

        // Shape-proportional hit radius (never balloons with Big brush size!)
        float minDim = Math.min(getWidth(), getHeight());
        float hitRadius = Math.max(22f, Math.min(44f, minDim * 0.036f));
        float hitRadiusSq = hitRadius * hitRadius;
        int hits = 0;
        boolean newlyHit = false;
        for (int i = 0; i < traceCheckpoints.size(); i++) {
            if (traceHits[i]) {
                hits++;
                continue;
            }
            float[] pt = traceCheckpoints.get(i);
            float dx = x - pt[0];
            float dy = y - pt[1];
            if (dx * dx + dy * dy <= hitRadiusSq) {
                traceHits[i] = true;
                hits++;
                newlyHit = true;
            }
        }
        if (newlyHit && traceListener != null) {
            int rawPct = Math.round((hits * 100f) / traceCheckpoints.size());
            boolean allContoursDone = areAllContoursTraced();
            boolean completedNow = false;
            int displayPct;

            if (rawPct >= 92 && allContoursDone && !traceCelebrated) {
                traceCelebrated = true;
                completedNow = true;
                displayPct = 100;
                for (int i = 0; i < traceHits.length; i++) traceHits[i] = true;
            } else {
                displayPct = traceCelebrated ? 100 : Math.min(99, rawPct);
            }
            traceListener.onProgress(displayPct, completedNow);
        }
    }

    private boolean areAllContoursTraced() {
        if (traceContourCount <= 1 || traceContourIds.length != traceCheckpoints.size()) {
            return true;
        }
        int[] totalPerContour = new int[traceContourCount];
        int[] hitPerContour = new int[traceContourCount];
        for (int i = 0; i < traceContourIds.length; i++) {
            int c = traceContourIds[i];
            if (c >= 0 && c < traceContourCount) {
                totalPerContour[c]++;
                if (traceHits[i]) hitPerContour[c]++;
            }
        }
        for (int c = 0; c < traceContourCount; c++) {
            if (totalPerContour[c] == 0) continue;
            // Require at least 80% of every individual stroke/contour to be traced
            if (hitPerContour[c] * 100 < totalPerContour[c] * 80) {
                return false;
            }
        }
        return true;
    }

    /**
     * Fast iterative BFS scanline flood fill respecting coloring-page outlines.
     */
    private void floodFill(int startX, int startY, int replacementColor) {
        int w = drawBitmap.getWidth();
        int h = drawBitmap.getHeight();
        if (startX < 0 || startX >= w || startY < 0 || startY >= h) return;

        int[] pixels = new int[w * h];
        drawBitmap.getPixels(pixels, 0, w, 0, 0, w, h);

        int[] outlinePixels = null;
        if (outlineBitmap != null) {
            outlinePixels = new int[w * h];
            outlineBitmap.getPixels(outlinePixels, 0, w, 0, 0, w, h);
        }

        int startIdx = startY * w + startX;
        if (outlinePixels != null && Color.alpha(outlinePixels[startIdx]) > 64) {
            return;
        }

        int targetColor = pixels[startIdx];
        if (colorsClose(targetColor, replacementColor)) return;

        boolean[] visited = new boolean[w * h];
        int[] stackX = new int[w * h];
        int[] stackY = new int[w * h];
        int sp = 0;
        stackX[sp] = startX;
        stackY[sp] = startY;
        sp++;

        while (sp > 0) {
            sp--;
            int x = stackX[sp];
            int y = stackY[sp];
            int row = y * w;
            int idx = row + x;
            if (visited[idx]) continue;

            if (!canFill(pixels, outlinePixels, idx, targetColor)) continue;

            // Scan left
            int left = x;
            while (left > 0 && !visited[row + left - 1]
                    && canFill(pixels, outlinePixels, row + left - 1, targetColor)) {
                left--;
            }
            // Scan right
            int right = x;
            while (right < w - 1 && !visited[row + right + 1]
                    && canFill(pixels, outlinePixels, row + right + 1, targetColor)) {
                right++;
            }

            boolean pushUp = true;
            boolean pushDown = true;
            for (int px = left; px <= right; px++) {
                int pIdx = row + px;
                visited[pIdx] = true;
                pixels[pIdx] = replacementColor;

                if (y > 0) {
                    int upIdx = pIdx - w;
                    boolean ok = !visited[upIdx] && canFill(pixels, outlinePixels, upIdx, targetColor);
                    if (ok && pushUp && sp < stackX.length) {
                        stackX[sp] = px;
                        stackY[sp] = y - 1;
                        sp++;
                        pushUp = false;
                    } else if (!ok) {
                        pushUp = true;
                    }
                }
                if (y < h - 1) {
                    int dnIdx = pIdx + w;
                    boolean ok = !visited[dnIdx] && canFill(pixels, outlinePixels, dnIdx, targetColor);
                    if (ok && pushDown && sp < stackX.length) {
                        stackX[sp] = px;
                        stackY[sp] = y + 1;
                        sp++;
                        pushDown = false;
                    } else if (!ok) {
                        pushDown = true;
                    }
                }
            }
        }
        drawBitmap.setPixels(pixels, 0, w, 0, 0, w, h);
    }

    private boolean canFill(int[] pixels, int[] outlinePixels, int idx, int targetColor) {
        if (outlinePixels != null && Color.alpha(outlinePixels[idx]) > 64) {
            return false;
        }
        return colorsClose(pixels[idx], targetColor);
    }

    private boolean colorsClose(int c1, int c2) {
        int a1 = Color.alpha(c1);
        int a2 = Color.alpha(c2);
        if (a1 < 24 && a2 < 24) return true;
        return Math.abs(a1 - a2) <= 36
                && Math.abs(Color.red(c1) - Color.red(c2)) <= 36
                && Math.abs(Color.green(c1) - Color.green(c2)) <= 36
                && Math.abs(Color.blue(c1) - Color.blue(c2)) <= 36;
    }
}
