package com.doodlesplash.kids;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Playful home screen with animated floating doodles, star reward badge,
 * sound toggle, and 4 chunky game mode cards.
 */
public class MainActivity extends Activity {
    private SoundEffects sfx;
    private TextView starBadge;
    private TextView soundBtn;
    private FloatingDoodlesView bgView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.configureLightSystemBars(this);
        sfx = new SoundEffects(this);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFFFFF7E8);

        bgView = new FloatingDoodlesView(this);
        root.addView(bgView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int padH = UiUtils.dp(this, 20);
        int padV = UiUtils.dp(this, 16);
        UiUtils.applySystemBarInsets(content, padH, padV, padH, padV);

        // Top utility bar: Stars badge & Mute button
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        topBar.setLayoutParams(topLp);

        starBadge = new TextView(this);
        starBadge.setTextSize(16);
        starBadge.setTypeface(Typeface.DEFAULT_BOLD);
        starBadge.setTextColor(0xFF78350F);
        starBadge.setPadding(UiUtils.dp(this, 14), UiUtils.dp(this, 8),
                UiUtils.dp(this, 14), UiUtils.dp(this, 8));
        starBadge.setBackground(UiUtils.toyCard(this, 0xFFFFE066, 0xFFF59E0B, 22));
        topBar.addView(starBadge);

        View spacer = new View(this);
        topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        soundBtn = new TextView(this);
        soundBtn.setTextSize(15);
        soundBtn.setTypeface(Typeface.DEFAULT_BOLD);
        soundBtn.setTextColor(0xFF2B2340);
        soundBtn.setPadding(UiUtils.dp(this, 14), UiUtils.dp(this, 8),
                UiUtils.dp(this, 14), UiUtils.dp(this, 8));
        soundBtn.setBackground(UiUtils.toyCard(this, Color.WHITE, 0xFFD6CEE8, 22));
        UiUtils.attachBounce(soundBtn);
        soundBtn.setOnClickListener(v -> {
            sfx.toggleMute();
            refreshHeader();
        });
        topBar.addView(soundBtn);
        content.addView(topBar);

        // Hero title banner with rainbow doodle logo
        HeroLogoView heroLogo = new HeroLogoView(this);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(
                UiUtils.dp(this, 150), UiUtils.dp(this, 96));
        logoLp.topMargin = UiUtils.dp(this, 18);
        content.addView(heroLogo, logoLp);

        TextView title = new TextView(this);
        title.setText("Doodle Splash");
        title.setTextSize(36);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF2B2340);
        title.setShadowLayer(0f, 0f, UiUtils.dp(this, 3), 0x33FF5C8D);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = UiUtils.dp(this, 2);
        content.addView(title, titleLp);

        TextView subtitle = new TextView(this);
        subtitle.setText("Draw, color, trace & make magic!");
        subtitle.setTextSize(16);
        subtitle.setTextColor(0xFF6B5E86);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = UiUtils.dp(this, 4);
        subLp.bottomMargin = UiUtils.dp(this, 12);
        content.addView(subtitle, subLp);

        // 2x3 chunky mode grid
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        grid.setRowCount(3);
        grid.setUseDefaultMargins(false);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        content.addView(grid, gridLp);

        addModeCard(grid, 0, 0, "Free Draw", "Brushes & 24\ncute stickers",
                0xFFFF5C8D, 0xFFD9386B, ModeIconView.KIND_DRAW, v -> {
                    sfx.playPop();
                    Intent i = new Intent(this, DrawingActivity.class);
                    i.putExtra(DrawingActivity.EXTRA_MODE, DrawingView.Mode.FREE_DRAW.name());
                    startActivity(i);
                });

        addModeCard(grid, 0, 1, "Coloring Fun", "12 cute pages\nto paint & fill",
                0xFF1EC6B6, 0xFF0E9488, ModeIconView.KIND_COLOR, v -> {
                    sfx.playPop();
                    showColoringPicker();
                });

        addModeCard(grid, 1, 0, "Trace & Learn", "Shapes, full\nA\u2013Z & 0\u20139!",
                0xFF8B5CF6, 0xFF6D28D9, ModeIconView.KIND_TRACE, v -> {
                    sfx.playPop();
                    showTracePicker();
                });

        addModeCard(grid, 1, 1, "Scratch Art", "Scratch foil to\nreveal rainbow!",
                0xFFFF6F59, 0xFFD64531, ModeIconView.KIND_SCRATCH, v -> {
                    sfx.playPop();
                    Intent i = new Intent(this, DrawingActivity.class);
                    i.putExtra(DrawingActivity.EXTRA_MODE, DrawingView.Mode.SCRATCH_OFF.name());
                    startActivity(i);
                });

        addModeCard(grid, 2, 0, "Rangoli", "6\u00D7 & 8\u00D7 radial\nmandala magic",
                0xFFD946EF, 0xFFA21CAF, ModeIconView.KIND_RANGOLI, v -> {
                    sfx.playPop();
                    showRangoliPicker();
                });

        addModeCard(grid, 2, 1, "My Gallery", "See all your\nmasterpieces",
                0xFFFFB703, 0xFFD97706, ModeIconView.KIND_GALLERY, v -> {
                    sfx.playPop();
                    startActivity(new Intent(this, GalleryActivity.class));
                });

        // Bottom playful hint pill
        TextView footer = new TextView(this);
        footer.setText("Tip: Try 6\u00D7 & 8\u00D7 Rangoli with Scratch Art!");
        footer.setTextSize(13);
        footer.setTypeface(Typeface.DEFAULT_BOLD);
        footer.setTextColor(0xFF7C3AED);
        footer.setPadding(UiUtils.dp(this, 16), UiUtils.dp(this, 8),
                UiUtils.dp(this, 16), UiUtils.dp(this, 8));
        footer.setBackground(UiUtils.roundedRect(0xFFEDE9FE, UiUtils.dp(this, 20), 0xFFDDD6FE, UiUtils.dp(this, 1)));
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footLp.topMargin = UiUtils.dp(this, 10);
        footLp.bottomMargin = UiUtils.dp(this, 4);
        content.addView(footer, footLp);

        root.addView(content);
        setContentView(root);
        refreshHeader();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHeader();
        if (bgView != null) bgView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgView != null) bgView.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (sfx != null) sfx.release();
    }

    private void refreshHeader() {
        int stars = StorageHelper.getStars(this);
        starBadge.setText("\u2605 " + stars + " Stars");
        soundBtn.setText(sfx.isMuted() ? "Sound: OFF" : "Sound: ON");
    }

    private void addModeCard(GridLayout grid, int row, int col, String titleText,
                             String descText, int topColor, int lipColor,
                             int iconKind, View.OnClickListener listener) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        int pad = UiUtils.dp(this, 10);
        card.setPadding(pad, pad, pad, UiUtils.dp(this, 13));
        card.setBackground(UiUtils.toyCard(this, topColor, lipColor, 22));
        card.setOnClickListener(listener);
        UiUtils.attachBounce(card);

        ModeIconView icon = new ModeIconView(this, iconKind);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                UiUtils.dp(this, 56), UiUtils.dp(this, 56));
        iconLp.bottomMargin = UiUtils.dp(this, 6);
        card.addView(icon, iconLp);

        TextView t = new TextView(this);
        t.setText(titleText);
        t.setTextSize(17);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        card.addView(t);

        TextView d = new TextView(this);
        d.setText(descText);
        d.setTextSize(13);
        d.setTextColor(0xEEFFFFFF);
        d.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dLp.topMargin = UiUtils.dp(this, 4);
        card.addView(d, dLp);

        GridLayout.LayoutParams glp = new GridLayout.LayoutParams(
                GridLayout.spec(row, 1f),
                GridLayout.spec(col, 1f));
        glp.width = 0;
        glp.height = 0;
        int m = UiUtils.dp(this, 7);
        glp.setMargins(m, m, m, m);
        grid.addView(card, glp);
    }

    private void showRangoliPicker() {
        String[] options = {"6\u00D7 Lotus Rangoli", "8\u00D7 Mandala Rangoli"};
        new AlertDialog.Builder(this)
                .setTitle("Pick Rangoli Symmetry!")
                .setItems(options, (d, which) -> {
                    sfx.playPop();
                    Intent i = new Intent(this, DrawingActivity.class);
                    i.putExtra(DrawingActivity.EXTRA_MODE, DrawingView.Mode.FREE_DRAW.name());
                    i.putExtra(DrawingActivity.EXTRA_SYMMETRY,
                            which == 0
                                    ? DrawingView.Symmetry.RANGOLI_6.name()
                                    : DrawingView.Symmetry.RANGOLI_8.name());
                    startActivity(i);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showColoringPicker() {
        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        int p = UiUtils.dp(this, 12);
        grid.setPadding(p, p, p, p);
        scroll.addView(grid);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Pick a Coloring Page! (12)")
                .setView(scroll)
                .setNegativeButton("Cancel", null)
                .create();

        for (int i = 0; i < SceneTemplates.COLORING_COUNT; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            int ip = UiUtils.dp(this, 10);
            item.setPadding(ip, ip, ip, ip);
            item.setBackground(UiUtils.toyCard(this, 0xFFF0FDFA, 0xFF99F6E4, 18));
            UiUtils.attachBounce(item);

            TemplatePreviewView preview = new TemplatePreviewView(this, true, idx);
            item.addView(preview, new LinearLayout.LayoutParams(
                    UiUtils.dp(this, 104), UiUtils.dp(this, 104)));

            TextView label = new TextView(this);
            label.setText(SceneTemplates.COLORING_NAMES[i]);
            label.setTextSize(15);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setTextColor(0xFF2B2340);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = UiUtils.dp(this, 4);
            item.addView(label, llp);

            item.setOnClickListener(v -> {
                sfx.playPop();
                dialog.dismiss();
                Intent intent = new Intent(this, DrawingActivity.class);
                intent.putExtra(DrawingActivity.EXTRA_MODE, DrawingView.Mode.COLORING.name());
                intent.putExtra(DrawingActivity.EXTRA_TEMPLATE_INDEX, idx);
                startActivity(intent);
            });

            GridLayout.LayoutParams glp = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 2), GridLayout.spec(i % 2, 1f));
            glp.width = 0;
            int m = UiUtils.dp(this, 6);
            glp.setMargins(m, m, m, m);
            grid.addView(item, glp);
        }

        dialog.show();
    }

    private void showTracePicker() {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        int wp = UiUtils.dp(this, 12);
        wrapper.setPadding(wp, UiUtils.dp(this, 8), wp, UiUtils.dp(this, 4));

        // Category tabs: Shapes (6) | A-Z (26) | 0-9 (10)
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.bottomMargin = UiUtils.dp(this, 8);
        wrapper.addView(tabRow, trLp);

        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        int gp = UiUtils.dp(this, 4);
        grid.setPadding(gp, gp, gp, gp);
        scroll.addView(grid);
        wrapper.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dp(this, 360)));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Trace & Learn (42 Packs)")
                .setView(wrapper)
                .setNegativeButton("Cancel", null)
                .create();

        TraceCatalog.Category[] cats = TraceCatalog.Category.values();
        TextView[] tabBtns = new TextView[cats.length];

        Runnable[] populate = new Runnable[1];
        final TraceCatalog.Category[] activeCat = {TraceCatalog.Category.SHAPES};

        populate[0] = () -> {
            for (int c = 0; c < cats.length; c++) {
                boolean sel = cats[c] == activeCat[0];
                tabBtns[c].setBackground(UiUtils.toyCard(this,
                        sel ? 0xFF8B5CF6 : Color.WHITE,
                        sel ? 0xFF6D28D9 : 0xFFD6CEE8, 14));
                tabBtns[c].setTextColor(sel ? Color.WHITE : 0xFF2B2340);
            }
            grid.removeAllViews();
            int start = TraceCatalog.getCategoryStart(activeCat[0]);
            int count = TraceCatalog.getCategoryCount(activeCat[0]);
            for (int k = 0; k < count; k++) {
                final int globalIdx = start + k;
                TraceCatalog.Item info = TraceCatalog.get(globalIdx);
                LinearLayout item = new LinearLayout(this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setGravity(Gravity.CENTER);
                int ip = UiUtils.dp(this, 6);
                item.setPadding(ip, ip, ip, UiUtils.dp(this, 8));
                item.setBackground(UiUtils.toyCard(this, 0xFFF5F3FF, 0xFFDDD6FE, 14));
                UiUtils.attachBounce(item);

                TemplatePreviewView preview = new TemplatePreviewView(this, false, globalIdx);
                item.addView(preview, new LinearLayout.LayoutParams(
                        UiUtils.dp(this, 68), UiUtils.dp(this, 68)));

                TextView label = new TextView(this);
                label.setText(activeCat[0] == TraceCatalog.Category.SHAPES
                        ? info.title : info.shortLabel);
                label.setTextSize(13);
                label.setTypeface(Typeface.DEFAULT_BOLD);
                label.setTextColor(0xFF2B2340);
                item.addView(label);

                item.setOnClickListener(v -> {
                    sfx.playPop();
                    dialog.dismiss();
                    Intent intent = new Intent(this, DrawingActivity.class);
                    intent.putExtra(DrawingActivity.EXTRA_MODE, DrawingView.Mode.TRACE.name());
                    intent.putExtra(DrawingActivity.EXTRA_TEMPLATE_INDEX, globalIdx);
                    startActivity(intent);
                });

                GridLayout.LayoutParams glp = new GridLayout.LayoutParams(
                        GridLayout.spec(k / 3), GridLayout.spec(k % 3, 1f));
                glp.width = 0;
                int m = UiUtils.dp(this, 4);
                glp.setMargins(m, m, m, m);
                grid.addView(item, glp);
            }
            scroll.scrollTo(0, 0);
        };

        for (int c = 0; c < cats.length; c++) {
            final TraceCatalog.Category cat = cats[c];
            TextView tab = new TextView(this);
            tab.setText(cat.label + " (" + TraceCatalog.getCategoryCount(cat) + ")");
            tab.setTextSize(13);
            tab.setTypeface(Typeface.DEFAULT_BOLD);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(UiUtils.dp(this, 8), UiUtils.dp(this, 8),
                    UiUtils.dp(this, 8), UiUtils.dp(this, 11));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (c < cats.length - 1) lp.rightMargin = UiUtils.dp(this, 6);
            UiUtils.attachBounce(tab);
            tab.setOnClickListener(v -> {
                sfx.playPop();
                activeCat[0] = cat;
                populate[0].run();
            });
            tabBtns[c] = tab;
            tabRow.addView(tab, lp);
        }

        populate[0].run();
        dialog.show();
    }

    /** Animated background with gentle bobbing polka dots & stars. */
    private static class FloatingDoodlesView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path star = new Path();
        private boolean running = true;
        private float t = 0f;

        FloatingDoodlesView(Context ctx) {
            super(ctx);
        }

        void resume() {
            running = true;
            postInvalidateOnAnimation();
        }

        void pause() {
            running = false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            t += 0.025f;

            // Soft pastel circles in corners
            paint.setColor(0x28FF5C8D);
            canvas.drawCircle(w * 0.10f, h * 0.16f + (float) Math.sin(t) * 10f, w * 0.16f, paint);
            paint.setColor(0x241EC6B6);
            canvas.drawCircle(w * 0.90f, h * 0.24f + (float) Math.cos(t * 0.9f) * 12f, w * 0.18f, paint);
            paint.setColor(0x28FFC93C);
            canvas.drawCircle(w * 0.14f, h * 0.86f + (float) Math.cos(t * 0.8f) * 10f, w * 0.19f, paint);
            paint.setColor(0x228B5CF6);
            canvas.drawCircle(w * 0.88f, h * 0.82f + (float) Math.sin(t * 1.1f) * 12f, w * 0.15f, paint);

            // Floating mini stars
            int[] sc = {0x99FFC93C, 0x88FF5C8D, 0x881EC6B6, 0x888B5CF6};
            float[][] sp = {{0.18f, 0.26f}, {0.84f, 0.14f}, {0.08f, 0.56f}, {0.92f, 0.62f}};
            for (int i = 0; i < sp.length; i++) {
                float sx = w * sp[i][0];
                float sy = h * sp[i][1] + (float) Math.sin(t * 1.3f + i * 1.4f) * 9f;
                paint.setColor(sc[i]);
                canvas.save();
                canvas.translate(sx, sy);
                canvas.rotate((t * 18f) + i * 35f);
                StickerRenderer.buildStarPath(star, 0, 0, 20f, 9f, 5);
                canvas.drawPath(star, paint);
                canvas.restore();
            }

            if (running) {
                postInvalidateOnAnimation();
            }
        }
    }

    /** Cheerful rainbow + paintbrush emblem at top of home screen. */
    private static class HeroLogoView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        HeroLogoView(Context ctx) {
            super(ctx);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float baseY = h * 0.86f;

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            float stroke = Math.max(10f, h * 0.14f);
            paint.setStrokeWidth(stroke);

            int[] colors = {0xFFFF5C8D, 0xFFFFC93C, 0xFF1EC6B6, 0xFF8B5CF6};
            for (int i = 0; i < colors.length; i++) {
                float r = h * 0.72f - i * (stroke * 0.92f);
                paint.setColor(colors[i]);
                canvas.drawArc(new RectF(cx - r, baseY - r, cx + r, baseY + r),
                        180, 180, false, paint);
            }

            // Little fluffy clouds at rainbow feet
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            float cr = h * 0.18f;
            canvas.drawCircle(cx - h * 0.62f, baseY - cr * 0.25f, cr, paint);
            canvas.drawCircle(cx - h * 0.44f, baseY - cr * 0.45f, cr * 1.1f, paint);
            canvas.drawCircle(cx + h * 0.62f, baseY - cr * 0.25f, cr, paint);
            canvas.drawCircle(cx + h * 0.44f, baseY - cr * 0.45f, cr * 1.1f, paint);
        }
    }

    /** Crisp custom vector icons for each mode card. */
    private static class ModeIconView extends View {
        static final int KIND_DRAW = 0;
        static final int KIND_COLOR = 1;
        static final int KIND_TRACE = 2;
        static final int KIND_GALLERY = 3;
        static final int KIND_SCRATCH = 4;
        static final int KIND_RANGOLI = 5;
        private final int kind;

        ModeIconView(Context ctx, int kind) {
            super(ctx);
            this.kind = kind;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float r = Math.min(w, h) * 0.46f;

            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Color.WHITE);
            canvas.drawCircle(cx, cy, r, p);

            if (kind == KIND_DRAW) {
                // Playful tilted crayon
                canvas.save();
                canvas.translate(cx, cy);
                canvas.rotate(-35);
                p.setColor(0xFFFF5C8D);
                canvas.drawRoundRect(-r * 0.18f, -r * 0.44f, r * 0.18f, r * 0.50f, 8f, 8f, p);
                Path tip = new Path();
                tip.moveTo(-r * 0.18f, -r * 0.44f);
                tip.lineTo(0, -r * 0.78f);
                tip.lineTo(r * 0.18f, -r * 0.44f);
                tip.close();
                p.setColor(0xFFFFC93C);
                canvas.drawPath(tip, p);
                p.setColor(0xFF2B2340);
                canvas.drawRect(-r * 0.18f, -r * 0.12f, r * 0.18f, -r * 0.02f, p);
                canvas.drawRect(-r * 0.18f, r * 0.22f, r * 0.18f, r * 0.32f, p);
                canvas.restore();
            } else if (kind == KIND_COLOR) {
                // Rocket coloring icon
                StickerRenderer.drawSticker(canvas, 9, cx, cy, r * 0.68f, 0);
            } else if (kind == KIND_TRACE) {
                // Dotted star
                Path star = new Path();
                StickerRenderer.buildStarPath(star, cx, cy, r * 0.62f, r * 0.28f, 5);
                Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
                dash.setStyle(Paint.Style.STROKE);
                dash.setStrokeWidth(7f);
                dash.setStrokeCap(Paint.Cap.ROUND);
                dash.setColor(0xFF8B5CF6);
                dash.setPathEffect(new DashPathEffect(new float[]{10f, 10f}, 0f));
                canvas.drawPath(star, dash);
                p.setColor(0xFFFFC93C);
                canvas.drawCircle(cx, cy - r * 0.62f, r * 0.14f, p);
            } else if (kind == KIND_SCRATCH) {
                // Dark scratch foil card with a vibrant rainbow swipe revealed!
                p.setColor(0xFF1F1D36);
                canvas.drawCircle(cx, cy, r * 0.74f, p);
                Paint sw = new Paint(Paint.ANTI_ALIAS_FLAG);
                sw.setStyle(Paint.Style.STROKE);
                sw.setStrokeCap(Paint.Cap.ROUND);
                sw.setStrokeWidth(Math.max(6f, r * 0.20f));
                int[] rb = {0xFFFF3B6B, 0xFFFFC93C, 0xFF4ADE80, 0xFF38BDF8};
                for (int i = 0; i < rb.length; i++) {
                    float off = (i - 1.5f) * r * 0.20f;
                    sw.setColor(rb[i]);
                    canvas.drawLine(cx - r * 0.42f, cy + off + r * 0.16f,
                            cx + r * 0.42f, cy + off - r * 0.16f, sw);
                }
                p.setColor(Color.WHITE);
                Path st = new Path();
                StickerRenderer.buildStarPath(st, cx + r * 0.34f, cy - r * 0.42f, r * 0.18f, r * 0.08f, 4);
                canvas.drawPath(st, p);
            } else if (kind == KIND_RANGOLI) {
                // 8-petal vibrant mandala / rangoli lotus
                int[] petals = {
                        0xFFFF5C8D, 0xFFFFC93C, 0xFF1EC6B6, 0xFF8B5CF6,
                        0xFFFF5C8D, 0xFFFFC93C, 0xFF1EC6B6, 0xFF8B5CF6
                };
                for (int i = 0; i < 8; i++) {
                    canvas.save();
                    canvas.translate(cx, cy);
                    canvas.rotate(i * 45f);
                    p.setColor(petals[i]);
                    canvas.drawOval(new RectF(-r * 0.16f, -r * 0.68f, r * 0.16f, -r * 0.12f), p);
                    canvas.restore();
                }
                p.setColor(0xFFFFD93D);
                canvas.drawCircle(cx, cy, r * 0.22f, p);
                p.setColor(0xFFFF3B6B);
                canvas.drawCircle(cx, cy, r * 0.10f, p);
            } else {
                // Polaroid gallery preview
                p.setColor(0xFFE0F2FE);
                canvas.drawRoundRect(cx - r * 0.56f, cy - r * 0.48f,
                        cx + r * 0.56f, cy + r * 0.48f, 12f, 12f, p);
                p.setColor(0xFFFFC93C);
                canvas.drawCircle(cx - r * 0.24f, cy - r * 0.16f, r * 0.16f, p);
                Path hill = new Path();
                hill.moveTo(cx - r * 0.56f, cy + r * 0.48f);
                hill.lineTo(cx - r * 0.10f, cy + r * 0.04f);
                hill.lineTo(cx + r * 0.22f, cy + r * 0.30f);
                hill.lineTo(cx + r * 0.40f, cy + r * 0.12f);
                hill.lineTo(cx + r * 0.56f, cy + r * 0.48f);
                hill.close();
                p.setColor(0xFF1EC6B6);
                canvas.drawPath(hill, p);
                Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
                border.setStyle(Paint.Style.STROKE);
                border.setStrokeWidth(5f);
                border.setColor(0xFF2B2340);
                canvas.drawRoundRect(cx - r * 0.56f, cy - r * 0.48f,
                        cx + r * 0.56f, cy + r * 0.48f, 12f, 12f, border);
            }
        }
    }

    /** Mini vector preview thumbnail for the Coloring / Trace template picker. */
    private static class TemplatePreviewView extends View {
        private final boolean isColoring;
        private final int index;

        TemplatePreviewView(Context ctx, boolean isColoring, int index) {
            super(ctx);
            this.isColoring = isColoring;
            this.index = index;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (isColoring) {
                SceneTemplates.drawColoringOutline(canvas, index, w, h);
            } else {
                Path path = SceneTemplates.buildTracePath(index, w, h);
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(8f);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setColor(0xFF8B5CF6);
                p.setPathEffect(new DashPathEffect(new float[]{8f, 10f}, 0f));
                canvas.drawPath(path, p);
            }
        }
    }
}
