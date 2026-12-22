package com.doodlesplash.kids;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.util.List;

/**
 * Displays all kid drawings saved locally inside My Gallery. Tap any drawing
 * to keep painting on it, or delete old ones.
 */
public class GalleryActivity extends Activity {
    private SoundEffects sfx;
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UiUtils.configureLightSystemBars(this);
        sfx = new SoundEffects(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFF7E8);
        int p = UiUtils.dp(this, 16);
        UiUtils.applySystemBarInsets(root, p, p, p, p);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(this);
        back.setText("\u25C0 Home");
        back.setTextSize(15);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setTextColor(0xFF2B2340);
        back.setPadding(UiUtils.dp(this, 14), UiUtils.dp(this, 8),
                UiUtils.dp(this, 14), UiUtils.dp(this, 11));
        back.setBackground(UiUtils.toyCard(this, Color.WHITE, 0xFFD6CEE8, 18));
        UiUtils.attachBounce(back);
        back.setOnClickListener(v -> {
            sfx.playPop();
            finish();
        });
        topBar.addView(back);

        TextView title = new TextView(this);
        title.setText("My Gallery");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF2B2340);
        title.setGravity(Gravity.CENTER);
        topBar.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        View balance = new View(this);
        topBar.addView(balance, new LinearLayout.LayoutParams(UiUtils.dp(this, 78), 1));
        root.addView(topBar);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = UiUtils.dp(this, 14);
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(container);
        root.addView(scroll, slp);

        setContentView(root);
        populateGallery();
    }

    @Override
    protected void onResume() {
        super.onResume();
        populateGallery();
    }

    private void populateGallery() {
        container.removeAllViews();
        List<File> files = StorageHelper.listGalleryFiles(this);

        if (files.isEmpty()) {
            LinearLayout empty = new LinearLayout(this);
            empty.setOrientation(LinearLayout.VERTICAL);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(UiUtils.dp(this, 24), UiUtils.dp(this, 60),
                    UiUtils.dp(this, 24), UiUtils.dp(this, 40));

            TextView msg = new TextView(this);
            msg.setText("No drawings yet!");
            msg.setTextSize(22);
            msg.setTypeface(Typeface.DEFAULT_BOLD);
            msg.setTextColor(0xFF2B2340);
            empty.addView(msg);

            TextView hint = new TextView(this);
            hint.setText("Make something colorful and tap Save \u2605");
            hint.setTextSize(15);
            hint.setTextColor(0xFF6B5E86);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = UiUtils.dp(this, 6);
            hlp.bottomMargin = UiUtils.dp(this, 20);
            empty.addView(hint, hlp);

            TextView go = new TextView(this);
            go.setText("Start Drawing!");
            go.setTextSize(17);
            go.setTypeface(Typeface.DEFAULT_BOLD);
            go.setTextColor(Color.WHITE);
            go.setPadding(UiUtils.dp(this, 24), UiUtils.dp(this, 12),
                    UiUtils.dp(this, 24), UiUtils.dp(this, 16));
            go.setBackground(UiUtils.toyCard(this, 0xFFFF5C8D, 0xFFD9386B, 22));
            UiUtils.attachBounce(go);
            go.setOnClickListener(v -> {
                sfx.playPop();
                Intent i = new Intent(this, DrawingActivity.class);
                i.putExtra(DrawingActivity.EXTRA_MODE, DrawingView.Mode.FREE_DRAW.name());
                startActivity(i);
            });
            empty.addView(go);
            container.addView(empty);
            return;
        }

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        container.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        for (int i = 0; i < files.size(); i++) {
            File file = files.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(UiUtils.dp(this, 8), UiUtils.dp(this, 8),
                    UiUtils.dp(this, 8), UiUtils.dp(this, 12));
            card.setBackground(UiUtils.toyCard(this, Color.WHITE, 0xFFD6CEE8, 18));
            UiUtils.attachBounce(card);

            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setBackgroundColor(0xFFF8FAFC);
            Bitmap thumb = StorageHelper.decodeThumbnail(file, UiUtils.dp(this, 160));
            if (thumb != null) iv.setImageBitmap(thumb);
            card.addView(iv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, UiUtils.dp(this, 155)));

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.topMargin = UiUtils.dp(this, 8);

            TextView editBtn = new TextView(this);
            editBtn.setText("Paint");
            editBtn.setTextSize(13);
            editBtn.setTypeface(Typeface.DEFAULT_BOLD);
            editBtn.setTextColor(0xFF0E9488);
            actions.addView(editBtn, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView delBtn = new TextView(this);
            delBtn.setText("Delete");
            delBtn.setTextSize(13);
            delBtn.setTypeface(Typeface.DEFAULT_BOLD);
            delBtn.setTextColor(0xFFDC2626);
            delBtn.setOnClickListener(v -> {
                sfx.playPop();
                new AlertDialog.Builder(this)
                        .setTitle("Delete Drawing?")
                        .setMessage("Remove this drawing from your gallery?")
                        .setPositiveButton("Delete", (d, w) -> {
                            //noinspection ResultOfMethodCallIgnored
                            file.delete();
                            sfx.playClear();
                            populateGallery();
                        })
                        .setNegativeButton("Keep", null)
                        .show();
            });
            actions.addView(delBtn);
            card.addView(actions, alp);

            card.setOnClickListener(v -> {
                sfx.playPop();
                Intent intent = new Intent(this, DrawingActivity.class);
                intent.putExtra(DrawingActivity.EXTRA_MODE, DrawingView.Mode.FREE_DRAW.name());
                intent.putExtra(DrawingActivity.EXTRA_LOAD_FILE, file.getAbsolutePath());
                startActivity(intent);
            });

            GridLayout.LayoutParams glp = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 2), GridLayout.spec(i % 2, 1f));
            glp.width = 0;
            int m = UiUtils.dp(this, 6);
            glp.setMargins(m, m, m, m);
            grid.addView(card, glp);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (sfx != null) sfx.release();
    }
}
