package com.doodlesplash.kids;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Full drawing studio game screen supporting Free Draw, Coloring Fun, and
 * Trace & Learn modes with playful brushes, stickers, symmetry mirror,
 * background switcher, undo/redo, clear, save + confetti, and live progress!
 */
public class DrawingActivity extends Activity {
    public static final String EXTRA_MODE = "mode";
    public static final String EXTRA_TEMPLATE_INDEX = "template_index";
    public static final String EXTRA_LOAD_FILE = "load_file";
    public static final String EXTRA_SYMMETRY = "symmetry";

    private static final int[] PALETTE = {
            0xFFFF3B6B, 0xFFFF8A3D, 0xFFFFC93C, 0xFF4ADE80,
            0xFF1EC6B6, 0xFF3B82F6, 0xFF8B5CF6, 0xFFEC4899,
            0xFF92400E, 0xFF64748B, 0xFF2B2340, 0xFFFFFFFF
    };

    private static final float[] BRUSH_SIZES = {12f, 24f, 40f};
    private static final String[] TOOL_LABELS = {
            "Crayon", "Rainbow", "Neon", "Sparkle", "Fill", "Eraser", "Stickers"
    };
    private static final DrawingView.Tool[] TOOLS = {
            DrawingView.Tool.CRAYON,
            DrawingView.Tool.RAINBOW,
            DrawingView.Tool.NEON,
            DrawingView.Tool.SPARKLE,
            DrawingView.Tool.BUCKET,
            DrawingView.Tool.ERASER,
            DrawingView.Tool.STICKER
    };
    private static final String[] SCRATCH_TOOL_LABELS = {
            "Scratch", "Star Cut", "Stickers"
    };
    private static final DrawingView.Tool[] SCRATCH_TOOLS = {
            DrawingView.Tool.CRAYON,
            DrawingView.Tool.SPARKLE,
            DrawingView.Tool.STICKER
    };

    private DrawingView drawingView;
    private ConfettiOverlay confetti;
    private SoundEffects sfx;
    private VoiceHelper voice;
    private DrawingView.Mode sessionMode = DrawingView.Mode.FREE_DRAW;
    private DrawingView.Tool[] activeTools = TOOLS;

    private TextView templateLabel;
    private ProgressBar traceBar;
    private TextView tracePctText;
    private TextView mirrorBtn;
    private TextView bgBtn;
    private TextView muteBtn;

    private HorizontalScrollView paletteScroll;
    private HorizontalScrollView stickerScroll;
    private final List<TextView> toolChips = new ArrayList<>();
    private final List<View> colorSwatches = new ArrayList<>();
    private final List<View> sizeButtons = new ArrayList<>();
    private final List<View> stickerButtons = new ArrayList<>();

    private int selectedColorIdx = 0;
    private int selectedSizeIdx = 1;
    private int selectedStickerIdx = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.configureLightSystemBars(this);
        sfx = new SoundEffects(this);
        voice = new VoiceHelper(this, sfx);

        String modeName = getIntent().getStringExtra(EXTRA_MODE);
        DrawingView.Mode mode = DrawingView.Mode.FREE_DRAW;
        if (modeName != null) {
            try {
                mode = DrawingView.Mode.valueOf(modeName);
            } catch (IllegalArgumentException ignored) {
            }
        }
        sessionMode = mode;
        activeTools = (mode == DrawingView.Mode.SCRATCH_OFF) ? SCRATCH_TOOLS : TOOLS;

        DrawingView.Symmetry startSymmetry = DrawingView.Symmetry.NONE;
        String symName = getIntent().getStringExtra(EXTRA_SYMMETRY);
        if (symName != null) {
            try {
                startSymmetry = DrawingView.Symmetry.valueOf(symName);
            } catch (IllegalArgumentException ignored) {
            }
        }

        int templateIndex = getIntent().getIntExtra(EXTRA_TEMPLATE_INDEX, 0);
        String loadPath = getIntent().getStringExtra(EXTRA_LOAD_FILE);
        Bitmap preload = null;
        if (loadPath != null && new File(loadPath).exists()) {
            preload = BitmapFactory.decodeFile(loadPath);
        }

        FrameLayout outer = new FrameLayout(this);
        outer.setBackgroundColor(0xFFFFF7E8);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        UiUtils.applySystemBarInsets(root,
                UiUtils.dp(this, 8), UiUtils.dp(this, 8),
                UiUtils.dp(this, 8), UiUtils.dp(this, 10));

        // --- TOP ACTION BAR ROW 1 (always visible, no horizontal scroll) ---
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        topRow.addView(makeActionPill("Home", 0xFFFFFFFF, 0xFFD6CEE8, 0xFF2B2340, v -> {
            sfx.playPop();
            finish();
        }), weightedPillLp(1.0f, true));
        topRow.addView(makeActionPill("Undo", 0xFFFFFFFF, 0xFFD6CEE8, 0xFF2B2340, v -> {
            if (drawingView.undo()) sfx.playUndo();
        }), weightedPillLp(0.9f, true));
        topRow.addView(makeActionPill("Redo", 0xFFFFFFFF, 0xFFD6CEE8, 0xFF2B2340, v -> {
            if (drawingView.redo()) sfx.playPop();
        }), weightedPillLp(0.9f, true));
        topRow.addView(makeActionPill(
                mode == DrawingView.Mode.SCRATCH_OFF ? "Re-coat" : "Clear",
                0xFFFEE2E2, 0xFFFCA5A5, 0xFFB91C1C, v -> {
            confirmClear();
        }), weightedPillLp(1.0f, true));
        topRow.addView(makeActionPill("Save \u2605", 0xFF1EC6B6, 0xFF0E9488, Color.WHITE, v -> {
            saveMasterpiece();
        }), weightedPillLp(1.15f, false));

        root.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // --- TOP OPTIONS ROW 2 (Mirror/Rangoli, Paper/Foil switcher, Sound always visible) ---
        LinearLayout optionsRow = new LinearLayout(this);
        optionsRow.setOrientation(LinearLayout.HORIZONTAL);
        optionsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams optLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        optLp.topMargin = UiUtils.dp(this, 6);

        mirrorBtn = makeActionPill("Mirror: 1\u00D7", 0xFFEDE9FE, 0xFFC4B5FD, 0xFF5B21B6, v -> {
            sfx.playPop();
            updateMirrorButton(drawingView.cycleSymmetry());
        });
        optionsRow.addView(mirrorBtn, weightedPillLp(1.15f, true));

        bgBtn = makeActionPill("Paper: White", 0xFFFFFFFF, 0xFF93C5FD, 0xFF1E3A8A, v -> {
            sfx.playPop();
            int bgIdx = drawingView.cycleBackground();
            updateBgButton(bgIdx);
        });
        optionsRow.addView(bgBtn, weightedPillLp(1.25f, true));

        muteBtn = makeActionPill(sfx.isMuted() ? "Sound: OFF" : "Sound: ON",
                0xFFFEF3C7, 0xFFFCD34D, 0xFF92400E, v -> {
                    boolean m = sfx.toggleMute();
                    if (m && voice != null) voice.stop();
                    muteBtn.setText(m ? "Sound: OFF" : "Sound: ON");
                });
        optionsRow.addView(muteBtn, weightedPillLp(1.0f, false));

        root.addView(optionsRow, optLp);

        // --- OPTIONAL TEMPLATE / TRACE PROGRESS BAR ---
        if (mode == DrawingView.Mode.COLORING || mode == DrawingView.Mode.TRACE) {
            LinearLayout subBar = new LinearLayout(this);
            subBar.setOrientation(LinearLayout.HORIZONTAL);
            subBar.setGravity(Gravity.CENTER_VERTICAL);
            subBar.setPadding(UiUtils.dp(this, 6), UiUtils.dp(this, 4),
                    UiUtils.dp(this, 6), UiUtils.dp(this, 4));

            subBar.addView(makeActionPill("\u25C0", 0xFFFFFFFF, 0xFFD6CEE8, 0xFF2B2340, v -> {
                sfx.playPop();
                int count = drawingView.getMode() == DrawingView.Mode.COLORING
                        ? SceneTemplates.COLORING_COUNT : SceneTemplates.TRACE_COUNT;
                int next = (drawingView.getTemplateIndex() - 1 + count) % count;
                drawingView.setTemplateIndex(next);
                updateTemplateLabel(true);
            }));

            templateLabel = new TextView(this);
            templateLabel.setTextSize(14);
            templateLabel.setTypeface(Typeface.DEFAULT_BOLD);
            templateLabel.setTextColor(0xFF2B2340);
            templateLabel.setGravity(Gravity.CENTER);
            templateLabel.setOnClickListener(v -> {
                if (drawingView.getMode() == DrawingView.Mode.TRACE && voice != null) {
                    TraceCatalog.Item item = TraceCatalog.get(drawingView.getTemplateIndex());
                    voice.speak(item.speechPrompt);
                }
            });
            subBar.addView(templateLabel, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (mode == DrawingView.Mode.TRACE) {
                traceBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                traceBar.setMax(100);
                traceBar.setProgress(0);
                LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(
                        UiUtils.dp(this, 82), UiUtils.dp(this, 12));
                pblp.rightMargin = UiUtils.dp(this, 6);
                subBar.addView(traceBar, pblp);

                tracePctText = new TextView(this);
                tracePctText.setText("0%");
                tracePctText.setTextSize(13);
                tracePctText.setTypeface(Typeface.DEFAULT_BOLD);
                tracePctText.setTextColor(0xFF0E9488);
                LinearLayout.LayoutParams pctLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pctLp.rightMargin = UiUtils.dp(this, 6);
                subBar.addView(tracePctText, pctLp);
            }

            subBar.addView(makeActionPill("\u25B6", 0xFFFFFFFF, 0xFFD6CEE8, 0xFF2B2340, v -> {
                sfx.playPop();
                int count = drawingView.getMode() == DrawingView.Mode.COLORING
                        ? SceneTemplates.COLORING_COUNT : SceneTemplates.TRACE_COUNT;
                int next = (drawingView.getTemplateIndex() + 1) % count;
                drawingView.setTemplateIndex(next);
                updateTemplateLabel(true);
            }));

            root.addView(subBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else if (mode == DrawingView.Mode.SCRATCH_OFF) {
            LinearLayout scratchBar = new LinearLayout(this);
            scratchBar.setOrientation(LinearLayout.HORIZONTAL);
            scratchBar.setGravity(Gravity.CENTER_VERTICAL);
            scratchBar.setPadding(UiUtils.dp(this, 10), UiUtils.dp(this, 5),
                    UiUtils.dp(this, 10), UiUtils.dp(this, 5));

            TextView sLabel = new TextView(this);
            sLabel.setText("Scratch to reveal rainbow!");
            sLabel.setTextSize(13);
            sLabel.setTypeface(Typeface.DEFAULT_BOLD);
            sLabel.setTextColor(0xFF6B21A8);
            scratchBar.addView(sLabel, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            traceBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            traceBar.setMax(100);
            traceBar.setProgress(0);
            LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(
                    UiUtils.dp(this, 96), UiUtils.dp(this, 12));
            pblp.rightMargin = UiUtils.dp(this, 6);
            scratchBar.addView(traceBar, pblp);

            tracePctText = new TextView(this);
            tracePctText.setText("0%");
            tracePctText.setTextSize(13);
            tracePctText.setTypeface(Typeface.DEFAULT_BOLD);
            tracePctText.setTextColor(0xFFD946EF);
            scratchBar.addView(tracePctText);

            root.addView(scratchBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // --- CANVAS CARD ---
        FrameLayout canvasFrame = new FrameLayout(this);
        canvasFrame.setBackground(UiUtils.roundedRect(Color.WHITE, UiUtils.dp(this, 18),
                0xFFE5DEF5, UiUtils.dp(this, 3)));
        int framePad = UiUtils.dp(this, 3);
        canvasFrame.setPadding(framePad, framePad, framePad, framePad);
        canvasFrame.setClipToOutline(true);

        drawingView = new DrawingView(this);
        drawingView.setSoundEffects(sfx);
        drawingView.setBrushColor(PALETTE[selectedColorIdx]);
        drawingView.setBrushSizePx(BRUSH_SIZES[selectedSizeIdx]);
        drawingView.setOnTraceProgressListener((pct, completedNow) -> {
            if (traceBar != null) traceBar.setProgress(pct);
            if (tracePctText != null) tracePctText.setText(pct + "%");
            if (completedNow) {
                int stars = StorageHelper.addStars(this, 1);
                sfx.playCelebration();
                confetti.burst();
                TraceCatalog.Item item = TraceCatalog.get(drawingView.getTemplateIndex());
                if (voice != null) voice.speak("Awesome! You traced the " + item.title + "!");
                Toast.makeText(this, "Yay! " + item.title + " complete! \u2605 Stars: " + stars,
                        Toast.LENGTH_SHORT).show();
            }
        });
        drawingView.setOnScratchProgressListener((pct, milestone50, milestone80) -> {
            if (traceBar != null) traceBar.setProgress(pct);
            if (tracePctText != null) tracePctText.setText(pct + "%");
            if (milestone50 || milestone80) {
                int stars = StorageHelper.addStars(this, 1);
                sfx.playCelebration();
                confetti.burst();
                if (milestone80) {
                    if (voice != null) voice.speak("Super scratch artist!");
                    Toast.makeText(this, "Super Scratch Artist! \u2605 Stars: " + stars,
                            Toast.LENGTH_SHORT).show();
                } else {
                    if (voice != null) voice.speak("Magic rainbow revealed!");
                    Toast.makeText(this, "Magic Rainbow Revealed! \u2605 Stars: " + stars,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
        drawingView.configureSession(mode, templateIndex, preload);
        if (startSymmetry != DrawingView.Symmetry.NONE) {
            drawingView.setSymmetry(startSymmetry);
            if (startSymmetry == DrawingView.Symmetry.RANGOLI_6
                    || startSymmetry == DrawingView.Symmetry.RANGOLI_8) {
                drawingView.setTool(DrawingView.Tool.RAINBOW);
            }
        }
        canvasFrame.addView(drawingView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout.LayoutParams canvasLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        canvasLp.topMargin = UiUtils.dp(this, 6);
        canvasLp.bottomMargin = UiUtils.dp(this, 8);
        root.addView(canvasFrame, canvasLp);

        if (templateLabel != null) updateTemplateLabel(true);

        // --- BOTTOM TOOLKIT ---
        LinearLayout toolRowWrap = new LinearLayout(this);
        toolRowWrap.setOrientation(LinearLayout.HORIZONTAL);
        toolRowWrap.setGravity(Gravity.CENTER_VERTICAL);

        HorizontalScrollView toolScroll = new HorizontalScrollView(this);
        toolScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout toolRow = new LinearLayout(this);
        toolRow.setOrientation(LinearLayout.HORIZONTAL);
        toolRow.setGravity(Gravity.CENTER_VERTICAL);
        toolScroll.addView(toolRow);

        String[] activeLabels = (mode == DrawingView.Mode.SCRATCH_OFF)
                ? SCRATCH_TOOL_LABELS : TOOL_LABELS;
        for (int i = 0; i < activeTools.length; i++) {
            final int idx = i;
            TextView chip = new TextView(this);
            chip.setText(activeLabels[i]);
            chip.setTextSize(13);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding(UiUtils.dp(this, 12), UiUtils.dp(this, 8),
                    UiUtils.dp(this, 12), UiUtils.dp(this, 8));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = UiUtils.dp(this, 6);
            UiUtils.attachBounce(chip);
            chip.setOnClickListener(v -> selectTool(idx));
            toolChips.add(chip);
            toolRow.addView(chip, clp);
        }

        toolRowWrap.addView(toolScroll, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // 3 brush size dots (Small / Medium / Big)
        LinearLayout sizeRow = new LinearLayout(this);
        sizeRow.setOrientation(LinearLayout.HORIZONTAL);
        sizeRow.setGravity(Gravity.CENTER_VERTICAL);
        sizeRow.setPadding(UiUtils.dp(this, 6), 0, 0, 0);
        int[] dotDp = {10, 16, 23};
        for (int i = 0; i < BRUSH_SIZES.length; i++) {
            final int idx = i;
            FrameLayout holder = new FrameLayout(this);
            int box = UiUtils.dp(this, 34);
            View dot = new View(this);
            int d = UiUtils.dp(this, dotDp[i]);
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(d, d, Gravity.CENTER);
            holder.addView(dot, dlp);
            holder.setOnClickListener(v -> {
                sfx.playPop();
                selectedSizeIdx = idx;
                drawingView.setBrushSizePx(BRUSH_SIZES[idx]);
                refreshSizeButtons();
            });
            UiUtils.attachBounce(holder);
            sizeButtons.add(holder);
            sizeRow.addView(holder, new LinearLayout.LayoutParams(box, box));
        }
        toolRowWrap.addView(sizeRow);
        root.addView(toolRowWrap);

        // --- COLOR PALETTE STRIP ---
        paletteScroll = new HorizontalScrollView(this);
        paletteScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout paletteRow = new LinearLayout(this);
        paletteRow.setOrientation(LinearLayout.HORIZONTAL);
        paletteRow.setGravity(Gravity.CENTER_VERTICAL);
        paletteRow.setPadding(UiUtils.dp(this, 2), UiUtils.dp(this, 8),
                UiUtils.dp(this, 2), UiUtils.dp(this, 2));
        paletteScroll.addView(paletteRow);

        for (int i = 0; i < PALETTE.length; i++) {
            final int idx = i;
            View swatch = new View(this);
            int s = UiUtils.dp(this, 38);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(s, s);
            slp.rightMargin = UiUtils.dp(this, 8);
            UiUtils.attachBounce(swatch);
            swatch.setOnClickListener(v -> {
                sfx.playPop();
                selectedColorIdx = idx;
                drawingView.setBrushColor(PALETTE[idx]);
                if (drawingView.getTool() == DrawingView.Tool.ERASER
                        || drawingView.getTool() == DrawingView.Tool.STICKER) {
                    selectTool(0);
                } else {
                    refreshColorSwatches();
                }
            });
            colorSwatches.add(swatch);
            paletteRow.addView(swatch, slp);
        }
        root.addView(paletteScroll);

        // --- STICKER STRIP (shown when Stickers tool is active) ---
        stickerScroll = new HorizontalScrollView(this);
        stickerScroll.setHorizontalScrollBarEnabled(false);
        stickerScroll.setVisibility(View.GONE);
        LinearLayout stickerRow = new LinearLayout(this);
        stickerRow.setOrientation(LinearLayout.HORIZONTAL);
        stickerRow.setGravity(Gravity.CENTER_VERTICAL);
        stickerRow.setPadding(UiUtils.dp(this, 2), UiUtils.dp(this, 8),
                UiUtils.dp(this, 2), UiUtils.dp(this, 2));
        stickerScroll.addView(stickerRow);

        for (int i = 0; i < StickerRenderer.COUNT; i++) {
            final int idx = i;
            StickerThumbView thumb = new StickerThumbView(this, idx);
            int s = UiUtils.dp(this, 44);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(s, s);
            slp.rightMargin = UiUtils.dp(this, 8);
            UiUtils.attachBounce(thumb);
            thumb.setOnClickListener(v -> {
                sfx.playPop();
                selectedStickerIdx = idx;
                drawingView.setSelectedSticker(idx);
                refreshStickerButtons();
            });
            stickerButtons.add(thumb);
            stickerRow.addView(thumb, slp);
        }
        root.addView(stickerScroll);

        outer.addView(root);

        confetti = new ConfettiOverlay(this);
        outer.addView(confetti, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(outer);
        updateBgButton(0);
        updateMirrorButton(drawingView.getSymmetry());
        if (sessionMode == DrawingView.Mode.SCRATCH_OFF) {
            paletteScroll.setVisibility(View.GONE);
            stickerScroll.setVisibility(View.GONE);
        }
        refreshToolChips();
        refreshColorSwatches();
        refreshSizeButtons();
        refreshStickerButtons();
    }

    private void selectTool(int idx) {
        sfx.playPop();
        DrawingView.Tool t = activeTools[idx];
        drawingView.setTool(t);
        if (t == DrawingView.Tool.STICKER) {
            paletteScroll.setVisibility(View.GONE);
            stickerScroll.setVisibility(View.VISIBLE);
        } else if (sessionMode == DrawingView.Mode.SCRATCH_OFF) {
            paletteScroll.setVisibility(View.GONE);
            stickerScroll.setVisibility(View.GONE);
        } else {
            paletteScroll.setVisibility(View.VISIBLE);
            stickerScroll.setVisibility(View.GONE);
        }
        refreshToolChips();
    }

    private void refreshToolChips() {
        DrawingView.Tool active = drawingView.getTool();
        for (int i = 0; i < toolChips.size(); i++) {
            TextView chip = toolChips.get(i);
            boolean sel = (activeTools[i] == active);
            if (sel) {
                chip.setBackground(UiUtils.toyCard(this, 0xFFFF5C8D, 0xFFD9386B, 16));
                chip.setTextColor(Color.WHITE);
            } else {
                chip.setBackground(UiUtils.toyCard(this, Color.WHITE, 0xFFD6CEE8, 16));
                chip.setTextColor(0xFF2B2340);
            }
        }
    }

    private void refreshColorSwatches() {
        for (int i = 0; i < colorSwatches.size(); i++) {
            View v = colorSwatches.get(i);
            boolean sel = (i == selectedColorIdx);
            int strokeColor = sel ? 0xFF2B2340 : 0x332B2340;
            int strokePx = UiUtils.dp(this, sel ? 3.5f : 1.5f);
            v.setBackground(UiUtils.circle(PALETTE[i], strokeColor, strokePx));
            v.setScaleX(sel ? 1.12f : 1f);
            v.setScaleY(sel ? 1.12f : 1f);
        }
    }

    private void refreshSizeButtons() {
        for (int i = 0; i < sizeButtons.size(); i++) {
            FrameLayout holder = (FrameLayout) sizeButtons.get(i);
            boolean sel = (i == selectedSizeIdx);
            holder.setBackground(sel
                    ? UiUtils.circle(0xFFEDE9FE, 0xFF8B5CF6, UiUtils.dp(this, 2))
                    : null);
            View dot = holder.getChildAt(0);
            dot.setBackground(UiUtils.circle(sel ? 0xFF8B5CF6 : 0xFF6B5E86, 0, 0));
        }
    }

    private void refreshStickerButtons() {
        for (int i = 0; i < stickerButtons.size(); i++) {
            View v = stickerButtons.get(i);
            boolean sel = (i == selectedStickerIdx);
            v.setBackground(UiUtils.roundedRect(
                    sel ? 0xFFFEF3C7 : Color.WHITE,
                    UiUtils.dp(this, 12),
                    sel ? 0xFFF59E0B : 0xFFE5DEF5,
                    UiUtils.dp(this, sel ? 2.5f : 1.5f)));
        }
    }

    private void updateMirrorButton(DrawingView.Symmetry sym) {
        if (mirrorBtn == null) return;
        if (sym == DrawingView.Symmetry.NONE) {
            mirrorBtn.setText("Mirror: 1\u00D7");
            mirrorBtn.setBackground(UiUtils.toyCard(this, 0xFFEDE9FE, 0xFFC4B5FD, 14));
            mirrorBtn.setTextColor(0xFF5B21B6);
        } else if (sym == DrawingView.Symmetry.MIRROR_X) {
            mirrorBtn.setText("Mirror: 2\u00D7");
            mirrorBtn.setBackground(UiUtils.toyCard(this, 0xFFDDD6FE, 0xFFA78BFA, 14));
            mirrorBtn.setTextColor(0xFF4C1D95);
        } else if (sym == DrawingView.Symmetry.KALEIDOSCOPE) {
            mirrorBtn.setText("Mirror: 4\u00D7");
            mirrorBtn.setBackground(UiUtils.toyCard(this, 0xFFE879F9, 0xFFC026D3, 14));
            mirrorBtn.setTextColor(Color.WHITE);
        } else if (sym == DrawingView.Symmetry.RANGOLI_6) {
            mirrorBtn.setText("Rangoli: 6\u00D7");
            mirrorBtn.setBackground(UiUtils.toyCard(this, 0xFFF43F5E, 0xFFBE123C, 14));
            mirrorBtn.setTextColor(Color.WHITE);
        } else {
            mirrorBtn.setText("Rangoli: 8\u00D7");
            mirrorBtn.setBackground(UiUtils.toyCard(this, 0xFFD946EF, 0xFFA21CAF, 14));
            mirrorBtn.setTextColor(Color.WHITE);
        }
    }

    private void updateTemplateLabel(boolean speakPrompt) {
        if (templateLabel == null) return;
        int idx = drawingView.getTemplateIndex();
        if (drawingView.getMode() == DrawingView.Mode.COLORING) {
            templateLabel.setText("Color: " + SceneTemplates.COLORING_NAMES[idx % SceneTemplates.COLORING_COUNT]);
        } else {
            TraceCatalog.Item item = TraceCatalog.get(idx);
            int catPos = TraceCatalog.indexInCategory(idx) + 1;
            int catTotal = TraceCatalog.getCategoryCount(item.category);
            templateLabel.setText(item.title + " (" + catPos + "/" + catTotal + ") \uD83D\uDD0A");
            if (speakPrompt && voice != null) {
                voice.speak(item.speechPrompt);
            }
        }
    }

    private void confirmClear() {
        sfx.playPop();
        boolean isScratch = (sessionMode == DrawingView.Mode.SCRATCH_OFF);
        new AlertDialog.Builder(this)
                .setTitle(isScratch ? "Re-coat Scratch Card?" : "Start Fresh?")
                .setMessage(isScratch
                        ? "Cover the card with fresh foil to scratch a new rainbow?"
                        : "Clear this drawing and start a new masterpiece?")
                .setPositiveButton(isScratch ? "Re-coat" : "Clear", (d, w) -> {
                    sfx.playClear();
                    drawingView.clearCanvas();
                })
                .setNegativeButton(isScratch ? "Keep Scratching" : "Keep Drawing", null)
                .show();
    }

    private void saveMasterpiece() {
        Bitmap bmp = drawingView.exportCompositeBitmap();
        if (bmp == null) return;
        File saved = StorageHelper.saveToInternalGallery(this, bmp);
        boolean exported = StorageHelper.exportToDevicePictures(this, bmp);
        bmp.recycle();

        if (saved != null) {
            int stars = StorageHelper.addStars(this, 1);
            sfx.playCelebration();
            confetti.burst();
            String msg = exported
                    ? "Saved to Gallery & Photos! \u2605 Stars: " + stars
                    : "Saved to My Gallery! \u2605 Stars: " + stars;
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Could not save drawing right now.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBgButton(int bgIdx) {
        if (sessionMode == DrawingView.Mode.SCRATCH_OFF) {
            String[] foilNames = {"Foil: Classic", "Foil: Pastel", "Foil: Aurora", "Foil: Silver"};
            int[] fills = {0xFF17152B, 0xFF4A2559, 0xFF0F3D42, 0xFF334155};
            int[] lips = {0xFF0B0A18, 0xFF2E1A3B, 0xFF072326, 0xFF1E293B};
            int i = Math.max(0, Math.min(foilNames.length - 1, bgIdx));
            bgBtn.setText(foilNames[i]);
            bgBtn.setBackground(UiUtils.toyCard(this, fills[i], lips[i], 14));
            bgBtn.setTextColor(Color.WHITE);
            return;
        }
        String[] names = {"Paper: White", "Paper: Cream", "Paper: Sky", "Paper: Night"};
        int[] fills = {0xFFFFFFFF, 0xFFFFF3C4, 0xFFD9F0FF, 0xFF2B2340};
        int[] lips = {0xFFD6CEE8, 0xFFE5C97B, 0xFF93C5FD, 0xFF151226};
        int[] texts = {0xFF2B2340, 0xFF78350F, 0xFF1E3A8A, Color.WHITE};
        int i = Math.max(0, Math.min(names.length - 1, bgIdx));
        bgBtn.setText(names[i]);
        bgBtn.setBackground(UiUtils.toyCard(this, fills[i], lips[i], 14));
        bgBtn.setTextColor(texts[i]);
    }

    private LinearLayout.LayoutParams weightedPillLp(float weight, boolean rightGap) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        if (rightGap) lp.rightMargin = UiUtils.dp(this, 5);
        return lp;
    }

    private TextView makeActionPill(String label, int topColor, int lipColor,
                                    int textColor, View.OnClickListener onClick) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextSize(12);
        btn.setSingleLine(true);
        btn.setGravity(Gravity.CENTER);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        btn.setPadding(UiUtils.dp(this, 8), UiUtils.dp(this, 8),
                UiUtils.dp(this, 8), UiUtils.dp(this, 11));
        btn.setBackground(UiUtils.toyCard(this, topColor, lipColor, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = UiUtils.dp(this, 5);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(onClick);
        UiUtils.attachBounce(btn);
        return btn;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (voice != null) voice.release();
        if (sfx != null) sfx.release();
    }

    private static class StickerThumbView extends View {
        private final int stickerIndex;

        StickerThumbView(Context ctx, int index) {
            super(ctx);
            this.stickerIndex = index;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float r = Math.min(getWidth(), getHeight()) * 0.36f;
            StickerRenderer.drawSticker(canvas, stickerIndex, getWidth() * 0.5f,
                    getHeight() * 0.5f, r, 0);
        }
    }
}
