package com.doodlesplash.kids;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Core interactive kids drawing surface supporting:
 * - Crayon, Rainbow Magic, Neon Glow, Sparkle/Glitter, Paint Bucket, Eraser, Stickers
 * - 2-way horizontal mirror & 4-way kaleidoscope symmetry
 * - Coloring page outline overlay (so outlines stay sharp & guide flood-fill)
 * - Trace & Learn dotted paths with live completion tracking
 * - Undo/Redo bitmap history stack
 */
public class DrawingView extends View {
    public enum Mode {
        FREE_DRAW, COLORING, TRACE
    }

    public enum Tool {
        CRAYON, RAINBOW, NEON, SPARKLE, BUCKET, ERASER, STICKER
    }

    public enum Symmetry {
        NONE, MIRROR_X, KALEIDOSCOPE
    }

    public interface OnTraceProgressListener {
        void onProgress(int percent, boolean completedNow);
    }

    private static final int MAX_HISTORY = 14;
    private static final int[] BG_COLORS = {
            0xFFFFFFFF, // Pure white paper
            0xFFFFF8E7, // Warm cream sketchpad
            0xFFE8F6FF, // Sky pastel
            0xFF1F1D36  // Magic chalkboard night
    };

    private Mode mode = Mode.FREE_DRAW;
    private Tool tool = Tool.CRAYON;
    private Symmetry symmetry = Symmetry.NONE;
    private int templateIndex = 0;
    private int bgIndex = 0;
    private int brushColor = 0xFFFF5C8D;
    private float brushSizePx = 22f;
    private int selectedSticker = 0;

    private Bitmap drawBitmap;
    private Canvas drawCanvas;
    private Bitmap outlineBitmap;
    private Bitmap initialLoadBitmap;

    private final Deque<Bitmap> undoStack = new ArrayDeque<>();
    private final Deque<Bitmap> redoStack = new ArrayDeque<>();

    private final Paint drawPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint erasePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint guideLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sparklePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.DITHER_FLAG | Paint.FILTER_BITMAP_FLAG);

    private final Path activePath = new Path();
    private final Path tempStar = new Path();
    private final Random random = new Random();

    private float lastX, lastY;
    private float rainbowHue = 0f;
    private boolean isDrawing = false;
    private long lastSparkleSoundMs = 0L;

    // Trace & Learn state
    private Path tracePath;
    private List<float[]> traceCheckpoints = new ArrayList<>();
    private boolean[] traceHits = new boolean[0];
    private boolean traceCelebrated = false;
    private OnTraceProgressListener traceListener;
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

    public void configureSession(Mode mode, int templateIndex, Bitmap preload) {
        this.mode = mode;
        this.templateIndex = templateIndex;
        this.initialLoadBitmap = preload;
        this.traceCelebrated = false;
        if (getWidth() > 0 && getHeight() > 0) {
            rebuildBuffers(getWidth(), getHeight());
            invalidate();
        }
    }

    public void setTemplateIndex(int index) {
        this.templateIndex = index;
        this.traceCelebrated = false;
        undoStack.clear();
        redoStack.clear();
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
    public Symmetry getSymmetry() { return symmetry; }

    public Symmetry cycleSymmetry() {
        if (symmetry == Symmetry.NONE) symmetry = Symmetry.MIRROR_X;
        else if (symmetry == Symmetry.MIRROR_X) symmetry = Symmetry.KALEIDOSCOPE;
        else symmetry = Symmetry.NONE;
        invalidate();
        return symmetry;
    }

    public int cycleBackground() {
        bgIndex = (bgIndex + 1) % BG_COLORS.length;
        invalidate();
        return bgIndex;
    }

    public int getBackgroundColorValue() {
        return BG_COLORS[bgIndex];
    }

    public boolean isDarkBackground() {
        return bgIndex == 3;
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

        if (mode == Mode.TRACE) {
            tracePath = SceneTemplates.buildTracePath(templateIndex, w, h);
            traceCheckpoints = SceneTemplates.sampleTraceCheckpoints(tracePath, 42);
            traceHits = new boolean[traceCheckpoints.size()];
            traceCelebrated = false;
            if (traceListener != null) traceListener.onProgress(0, false);
        } else {
            tracePath = null;
            traceCheckpoints.clear();
            traceHits = new boolean[0];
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

    public boolean undo() {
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
        if (drawCanvas == null) return;
        pushUndoSnapshot();
        drawCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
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
        c.drawColor(BG_COLORS[bgIndex]);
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

        // Background sheet
        canvas.drawColor(BG_COLORS[bgIndex]);

        // Subtle polka paper texture on bright backgrounds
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

        // Trace guide sits behind user strokes so kids see their progress shine on top
        if (mode == Mode.TRACE && tracePath != null) {
            SceneTemplates.drawTraceGuide(canvas, tracePath, traceCheckpoints,
                    traceHits, isDarkBackground());
        }

        // Main drawing bitmap
        if (drawBitmap != null) {
            canvas.drawBitmap(drawBitmap, 0, 0, bitmapPaint);
        }

        // Coloring page outline always rendered freshly as crisp vector lines on top
        if (mode == Mode.COLORING) {
            SceneTemplates.drawColoringOutlineHighContrast(
                    canvas, templateIndex, w, h, isDarkBackground());
        }

        // Symmetry guide lines
        if (symmetry != Symmetry.NONE) {
            canvas.drawLine(w * 0.5f, 0, w * 0.5f, h, guideLinePaint);
            if (symmetry == Symmetry.KALEIDOSCOPE) {
                canvas.drawLine(0, h * 0.5f, w, h * 0.5f, guideLinePaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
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
                if (tool == Tool.BUCKET) {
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
                activePath.reset();
                activePath.moveTo(x, y);
                drawStrokeSegment(lastX, lastY, x + 0.1f, y + 0.1f);
                checkTraceHit(x, y);
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (!isDrawing) return true;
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
                lastX = x;
                lastY = y;
                invalidate();
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDrawing = false;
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
        StickerRenderer.drawSticker(drawCanvas, selectedSticker, x, y, radius, 0);
        if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
            StickerRenderer.drawSticker(drawCanvas, selectedSticker, w - x, y, radius, 0);
        }
        if (symmetry == Symmetry.KALEIDOSCOPE) {
            StickerRenderer.drawSticker(drawCanvas, selectedSticker, x, h - y, radius, 0);
            StickerRenderer.drawSticker(drawCanvas, selectedSticker, w - x, h - y, radius, 0);
        }
    }

    private void drawStrokeSegment(float x1, float y1, float x2, float y2) {
        float w = getWidth();
        float h = getHeight();

        if (tool == Tool.SPARKLE) {
            scatterSparkles(x2, y2);
            if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
                scatterSparkles(w - x2, y2);
            }
            if (symmetry == Symmetry.KALEIDOSCOPE) {
                scatterSparkles(x2, h - y2);
                scatterSparkles(w - x2, h - y2);
            }
            long now = System.currentTimeMillis();
            if (soundEffects != null && now - lastSparkleSoundMs > 260L) {
                lastSparkleSoundMs = now;
                soundEffects.playSparkle();
            }
            return;
        }

        if (tool == Tool.RAINBOW) {
            rainbowHue = (rainbowHue + 4.5f) % 360f;
        }

        drawSingleSegment(x1, y1, x2, y2);
        if (symmetry == Symmetry.MIRROR_X || symmetry == Symmetry.KALEIDOSCOPE) {
            drawSingleSegment(w - x1, y1, w - x2, y2);
        }
        if (symmetry == Symmetry.KALEIDOSCOPE) {
            drawSingleSegment(x1, h - y1, x2, h - y2);
            drawSingleSegment(w - x1, h - y1, w - x2, h - y2);
        }
    }

    private void drawSingleSegment(float x1, float y1, float x2, float y2) {
        if (tool == Tool.ERASER) {
            erasePaint.setStrokeWidth(brushSizePx * 1.9f);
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
        float hitRadius = Math.max(38f, brushSizePx * 1.7f);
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
            int pct = Math.min(100, Math.round((hits * 100f) / traceCheckpoints.size()));
            boolean completedNow = false;
            if (pct >= 78 && !traceCelebrated) {
                traceCelebrated = true;
                completedNow = true;
                pct = 100;
                for (int i = 0; i < traceHits.length; i++) traceHits[i] = true;
            }
            traceListener.onProgress(pct, completedNow);
        }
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
