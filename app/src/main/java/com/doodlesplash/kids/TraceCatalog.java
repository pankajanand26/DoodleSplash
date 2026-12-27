package com.doodlesplash.kids;

import android.graphics.Path;
import android.graphics.RectF;
import java.util.ArrayList;
import java.util.List;

/**
 * Complete Trace & Learn catalog (94 templates):
 * - 6 Shapes (Star, Heart, Triangle, Circle, Square, Diamond)
 * - 26 Uppercase Letters (A-Z)
 * - 26 Lowercase Letters (a-z)
 * - 26 Cursive Letters (script A-Z)
 * - 10 Numbers (0-9)
 */
public final class TraceCatalog {
    public enum Category {
        SHAPES("Shapes"),
        LETTERS("A-Z"),
        LOWERCASE("a-z"),
        CURSIVE("Cursive"),
        NUMBERS("0-9");

        public final String label;
        Category(String label) { this.label = label; }
    }

    public static final class Item {
        public final Category category;
        public final String shortLabel;
        public final String title;
        public final String speechPrompt;
        public final int key;

        Item(Category category, String shortLabel, String title, String speechPrompt, int key) {
            this.category = category;
            this.shortLabel = shortLabel;
            this.title = title;
            this.speechPrompt = speechPrompt;
            this.key = key;
        }
    }

    public static final int SHAPES_START = 0;
    public static final int SHAPES_COUNT = 6;
    public static final int LETTERS_START = SHAPES_COUNT;
    public static final int LETTERS_COUNT = 26;
    public static final int LOWER_START = LETTERS_START + LETTERS_COUNT;
    public static final int LOWER_COUNT = 26;
    public static final int CURSIVE_START = LOWER_START + LOWER_COUNT;
    public static final int CURSIVE_COUNT = 26;
    public static final int NUMBERS_START = CURSIVE_START + CURSIVE_COUNT;
    public static final int NUMBERS_COUNT = 10;
    public static final int TOTAL_COUNT =
            SHAPES_COUNT + LETTERS_COUNT + LOWER_COUNT + CURSIVE_COUNT + NUMBERS_COUNT;

    private static final List<Item> ITEMS = buildItems();

    private TraceCatalog() {}

    private static List<Item> buildItems() {
        List<Item> list = new ArrayList<>(TOTAL_COUNT);
        // Shapes (0..5)
        String[] shapeNames = {"Star", "Heart", "Triangle", "Circle", "Square", "Diamond"};
        String[] shapeShort = {"\u2605", "\u2665", "\u25B3", "\u25CB", "\u25A1", "\u25C7"};
        for (int i = 0; i < shapeNames.length; i++) {
            list.add(new Item(Category.SHAPES, shapeShort[i], shapeNames[i],
                    "Trace the " + shapeNames[i] + "!", i));
        }
        // Uppercase Letters A-Z (6..31)
        for (int i = 0; i < 26; i++) {
            char ch = (char) ('A' + i);
            list.add(new Item(Category.LETTERS, String.valueOf(ch), "Letter " + ch,
                    "Trace the capital letter " + ch + "!", i));
        }
        // Lowercase Letters a-z (32..57)
        for (int i = 0; i < 26; i++) {
            char ch = (char) ('a' + i);
            list.add(new Item(Category.LOWERCASE, String.valueOf(ch), "Small " + ch,
                    "Trace lowercase " + ch + "!", i));
        }
        // Cursive script Letters (58..83)
        for (int i = 0; i < 26; i++) {
            char ch = (char) ('A' + i);
            list.add(new Item(Category.CURSIVE, String.valueOf((char) ('a' + i)),
                    "Cursive " + ch, "Trace cursive " + ch + "!", i));
        }
        // Numbers 0-9 (84..93)
        for (int i = 0; i < 10; i++) {
            list.add(new Item(Category.NUMBERS, String.valueOf(i), "Number " + i,
                    "Trace the number " + i + "!", i));
        }
        return list;
    }

    public static Item get(int globalIndex) {
        int safe = ((globalIndex % TOTAL_COUNT) + TOTAL_COUNT) % TOTAL_COUNT;
        return ITEMS.get(safe);
    }

    public static int getCategoryStart(Category category) {
        switch (category) {
            case LETTERS: return LETTERS_START;
            case LOWERCASE: return LOWER_START;
            case CURSIVE: return CURSIVE_START;
            case NUMBERS: return NUMBERS_START;
            default: return SHAPES_START;
        }
    }

    public static int getCategoryCount(Category category) {
        switch (category) {
            case LETTERS: return LETTERS_COUNT;
            case LOWERCASE: return LOWER_COUNT;
            case CURSIVE: return CURSIVE_COUNT;
            case NUMBERS: return NUMBERS_COUNT;
            default: return SHAPES_COUNT;
        }
    }

    public static int indexInCategory(int globalIndex) {
        return get(globalIndex).key;
    }

    public static Path buildPath(int globalIndex, float w, float h) {
        Item item = get(globalIndex);
        float s = Math.min(w, h) * 0.36f;
        float cx = w * 0.5f;
        float cy = h * 0.52f;
        Path p = new Path();

        switch (item.category) {
            case SHAPES:
                buildShapePath(p, item.key, cx, cy, s);
                break;
            case LETTERS:
                buildLetterPath(p, (char) ('A' + item.key), cx, cy, s);
                break;
            case LOWERCASE:
                buildLowercasePath(p, (char) ('a' + item.key), cx, cy, s);
                break;
            case CURSIVE:
                buildCursivePath(p, (char) ('a' + item.key), cx, cy, s);
                break;
            case NUMBERS:
                buildNumberPath(p, item.key, cx, cy, s);
                break;
        }
        return p;
    }

    private static void buildShapePath(Path p, int idx, float cx, float cy, float s) {
        switch (idx) {
            case 0: // Star
                StickerRenderer.buildStarPath(p, cx, cy, s * 0.96f, s * 0.43f, 5);
                break;
            case 1: // Heart
                p.moveTo(cx, cy + s * 0.85f);
                p.cubicTo(cx - s * 1.12f, cy + s * 0.12f, cx - s * 0.94f, cy - s * 0.85f,
                        cx, cy - s * 0.28f);
                p.cubicTo(cx + s * 0.94f, cy - s * 0.85f, cx + s * 1.12f, cy + s * 0.12f,
                        cx, cy + s * 0.85f);
                p.close();
                break;
            case 2: // Triangle
                p.moveTo(cx, cy - s * 0.84f);
                p.lineTo(cx + s * 0.88f, cy + s * 0.72f);
                p.lineTo(cx - s * 0.88f, cy + s * 0.72f);
                p.close();
                break;
            case 3: // Circle
                p.addCircle(cx, cy, s * 0.82f, Path.Direction.CW);
                break;
            case 4: // Square
                p.addRect(cx - s * 0.78f, cy - s * 0.78f, cx + s * 0.78f, cy + s * 0.78f,
                        Path.Direction.CW);
                break;
            default: // Diamond
                p.moveTo(cx, cy - s * 0.90f);
                p.lineTo(cx + s * 0.72f, cy);
                p.lineTo(cx, cy + s * 0.90f);
                p.lineTo(cx - s * 0.72f, cy);
                p.close();
                break;
        }
    }

    private static void buildLetterPath(Path p, char ch, float cx, float cy, float s) {
        float l = cx - s * 0.56f;
        float r = cx + s * 0.56f;
        float t = cy - s * 0.80f;
        float b = cy + s * 0.80f;
        float m = cy;

        switch (ch) {
            case 'A':
                p.moveTo(l - s * 0.08f, b);
                p.lineTo(cx, t);
                p.lineTo(r + s * 0.08f, b);
                p.moveTo(cx - s * 0.36f, cy + s * 0.16f);
                p.lineTo(cx + s * 0.36f, cy + s * 0.16f);
                break;
            case 'B':
                p.moveTo(l, t);
                p.lineTo(l, b);
                p.moveTo(l, t);
                p.cubicTo(r + s * 0.16f, t, r + s * 0.16f, m - s * 0.04f, l, m - s * 0.04f);
                p.cubicTo(r + s * 0.28f, m - s * 0.04f, r + s * 0.28f, b, l, b);
                break;
            case 'C':
                p.addArc(new RectF(l, t, r + s * 0.08f, b), 40, 280);
                break;
            case 'D':
                p.moveTo(l, t);
                p.lineTo(l, b);
                p.moveTo(l, t);
                p.cubicTo(r + s * 0.32f, t, r + s * 0.32f, b, l, b);
                break;
            case 'E':
                p.moveTo(r, t);
                p.lineTo(l, t);
                p.lineTo(l, b);
                p.lineTo(r, b);
                p.moveTo(l, m);
                p.lineTo(cx + s * 0.38f, m);
                break;
            case 'F':
                p.moveTo(r, t);
                p.lineTo(l, t);
                p.lineTo(l, b);
                p.moveTo(l, m);
                p.lineTo(cx + s * 0.36f, m);
                break;
            case 'G':
                p.addArc(new RectF(l, t, r + s * 0.04f, b), 320, -290);
                p.moveTo(cx + s * 0.08f, m + s * 0.04f);
                p.lineTo(r + s * 0.04f, m + s * 0.04f);
                p.lineTo(r + s * 0.04f, b - s * 0.22f);
                break;
            case 'H':
                p.moveTo(l, t);
                p.lineTo(l, b);
                p.moveTo(r, t);
                p.lineTo(r, b);
                p.moveTo(l, m);
                p.lineTo(r, m);
                break;
            case 'I':
                p.moveTo(cx - s * 0.36f, t);
                p.lineTo(cx + s * 0.36f, t);
                p.moveTo(cx, t);
                p.lineTo(cx, b);
                p.moveTo(cx - s * 0.36f, b);
                p.lineTo(cx + s * 0.36f, b);
                break;
            case 'J':
                p.moveTo(cx - s * 0.24f, t);
                p.lineTo(r, t);
                p.moveTo(cx + s * 0.26f, t);
                p.lineTo(cx + s * 0.26f, cy + s * 0.34f);
                p.cubicTo(cx + s * 0.26f, b + s * 0.06f, l - s * 0.02f, b + s * 0.06f,
                        l - s * 0.02f, cy + s * 0.38f);
                break;
            case 'K':
                p.moveTo(l, t);
                p.lineTo(l, b);
                p.moveTo(r, t);
                p.lineTo(l, m + s * 0.06f);
                p.lineTo(r + s * 0.04f, b);
                break;
            case 'L':
                p.moveTo(l, t);
                p.lineTo(l, b);
                p.lineTo(r, b);
                break;
            case 'M':
                p.moveTo(l - s * 0.12f, b);
                p.lineTo(l - s * 0.12f, t);
                p.lineTo(cx, m + s * 0.16f);
                p.lineTo(r + s * 0.12f, t);
                p.lineTo(r + s * 0.12f, b);
                break;
            case 'N':
                p.moveTo(l, b);
                p.lineTo(l, t);
                p.lineTo(r, b);
                p.lineTo(r, t);
                break;
            case 'O':
                p.addOval(new RectF(l - s * 0.06f, t, r + s * 0.06f, b), Path.Direction.CW);
                break;
            case 'P':
                p.moveTo(l, b);
                p.lineTo(l, t);
                p.cubicTo(r + s * 0.22f, t, r + s * 0.22f, m + s * 0.08f, l, m + s * 0.08f);
                break;
            case 'Q':
                p.addOval(new RectF(l - s * 0.06f, t, r + s * 0.06f, b), Path.Direction.CW);
                p.moveTo(cx + s * 0.12f, cy + s * 0.32f);
                p.lineTo(r + s * 0.16f, b + s * 0.08f);
                break;
            case 'R':
                p.moveTo(l, b);
                p.lineTo(l, t);
                p.cubicTo(r + s * 0.20f, t, r + s * 0.20f, m + s * 0.02f, l, m + s * 0.02f);
                p.moveTo(cx - s * 0.04f, m + s * 0.02f);
                p.lineTo(r + s * 0.08f, b);
                break;
            case 'S':
                p.moveTo(r, t + s * 0.22f);
                p.cubicTo(r - s * 0.08f, t - s * 0.10f, l - s * 0.10f, t - s * 0.04f,
                        l, t + s * 0.38f);
                p.cubicTo(l + s * 0.06f, m - s * 0.02f, r + s * 0.10f, m + s * 0.04f,
                        r + s * 0.04f, b - s * 0.36f);
                p.cubicTo(r - s * 0.02f, b + s * 0.08f, l - s * 0.08f, b + s * 0.08f,
                        l - s * 0.06f, b - s * 0.22f);
                break;
            case 'T':
                p.moveTo(l - s * 0.10f, t);
                p.lineTo(r + s * 0.10f, t);
                p.moveTo(cx, t);
                p.lineTo(cx, b);
                break;
            case 'U':
                p.moveTo(l, t);
                p.lineTo(l, cy + s * 0.24f);
                p.cubicTo(l, b + s * 0.08f, r, b + s * 0.08f, r, cy + s * 0.24f);
                p.lineTo(r, t);
                break;
            case 'V':
                p.moveTo(l - s * 0.06f, t);
                p.lineTo(cx, b);
                p.lineTo(r + s * 0.06f, t);
                break;
            case 'W':
                p.moveTo(l - s * 0.18f, t);
                p.lineTo(cx - s * 0.36f, b);
                p.lineTo(cx, cy + s * 0.04f);
                p.lineTo(cx + s * 0.36f, b);
                p.lineTo(r + s * 0.18f, t);
                break;
            case 'X':
                p.moveTo(l, t);
                p.lineTo(r, b);
                p.moveTo(r, t);
                p.lineTo(l, b);
                break;
            case 'Y':
                p.moveTo(l - s * 0.04f, t);
                p.lineTo(cx, m + s * 0.04f);
                p.lineTo(r + s * 0.04f, t);
                p.moveTo(cx, m + s * 0.04f);
                p.lineTo(cx, b);
                break;
            default: // Z
                p.moveTo(l, t);
                p.lineTo(r, t);
                p.lineTo(l, b);
                p.lineTo(r, b);
                break;
        }
    }

    /** Clean print lowercase letters a-z with proper ascenders and descenders. */
    private static void buildLowercasePath(Path p, char ch, float cx, float cy, float s) {
        float xL = cx - s * 0.44f;
        float xR = cx + s * 0.44f;
        float top = cy - s * 0.80f;      // ascender
        float mid = cy - s * 0.18f;      // x-height top
        float base = cy + s * 0.60f;     // baseline
        float desc = cy + s * 0.94f;     // descender
        float rx = s * 0.44f;

        switch (ch) {
            case 'a':
                p.addOval(new RectF(xL, mid, xR, base), Path.Direction.CW);
                p.moveTo(xR, mid);
                p.lineTo(xR, base);
                break;
            case 'b':
                p.moveTo(xL, top);
                p.lineTo(xL, base);
                p.addOval(new RectF(xL, mid, xR, base), Path.Direction.CW);
                break;
            case 'c':
                p.addArc(new RectF(xL, mid, xR, base), 45, 270);
                break;
            case 'd':
                p.addOval(new RectF(xL, mid, xR, base), Path.Direction.CW);
                p.moveTo(xR, top);
                p.lineTo(xR, base);
                break;
            case 'e':
                p.moveTo(xL, (mid + base) * 0.5f);
                p.lineTo(xR, (mid + base) * 0.5f);
                p.addArc(new RectF(xL, mid, xR, base), 0, -315);
                break;
            case 'f':
                p.moveTo(xR - s * 0.04f, top + s * 0.12f);
                p.cubicTo(cx - s * 0.08f, top - s * 0.12f, cx - s * 0.08f, top + s * 0.16f,
                        cx - s * 0.08f, base);
                p.moveTo(xL + s * 0.02f, mid + s * 0.04f);
                p.lineTo(xR - s * 0.06f, mid + s * 0.04f);
                break;
            case 'g':
                p.addOval(new RectF(xL, mid, xR, base), Path.Direction.CW);
                p.moveTo(xR, mid);
                p.lineTo(xR, desc - s * 0.12f);
                p.cubicTo(xR, desc + s * 0.08f, xL, desc + s * 0.08f, xL, desc - s * 0.18f);
                break;
            case 'h':
                p.moveTo(xL, top);
                p.lineTo(xL, base);
                p.moveTo(xL, mid + s * 0.18f);
                p.cubicTo(xL + s * 0.12f, mid - s * 0.06f, xR, mid - s * 0.06f, xR, mid + s * 0.22f);
                p.lineTo(xR, base);
                break;
            case 'i':
                p.moveTo(cx, mid);
                p.lineTo(cx, base);
                p.addCircle(cx, mid - s * 0.26f, s * 0.07f, Path.Direction.CW);
                break;
            case 'j':
                p.moveTo(cx + s * 0.10f, mid);
                p.lineTo(cx + s * 0.10f, desc - s * 0.10f);
                p.cubicTo(cx + s * 0.10f, desc + s * 0.08f, xL, desc + s * 0.08f, xL, desc - s * 0.16f);
                p.addCircle(cx + s * 0.10f, mid - s * 0.26f, s * 0.07f, Path.Direction.CW);
                break;
            case 'k':
                p.moveTo(xL, top);
                p.lineTo(xL, base);
                p.moveTo(xR, mid);
                p.lineTo(xL, (mid + base) * 0.52f);
                p.lineTo(xR, base);
                break;
            case 'l':
                p.moveTo(cx, top);
                p.lineTo(cx, base);
                break;
            case 'm':
                p.moveTo(xL - s * 0.14f, mid);
                p.lineTo(xL - s * 0.14f, base);
                p.moveTo(xL - s * 0.14f, mid + s * 0.16f);
                p.cubicTo(xL - s * 0.06f, mid - s * 0.08f, cx, mid - s * 0.08f, cx, mid + s * 0.20f);
                p.lineTo(cx, base);
                p.moveTo(cx, mid + s * 0.16f);
                p.cubicTo(cx + s * 0.08f, mid - s * 0.08f, xR + s * 0.14f, mid - s * 0.08f,
                        xR + s * 0.14f, mid + s * 0.20f);
                p.lineTo(xR + s * 0.14f, base);
                break;
            case 'n':
                p.moveTo(xL, mid);
                p.lineTo(xL, base);
                p.moveTo(xL, mid + s * 0.18f);
                p.cubicTo(xL + s * 0.12f, mid - s * 0.06f, xR, mid - s * 0.06f, xR, mid + s * 0.22f);
                p.lineTo(xR, base);
                break;
            case 'o':
                p.addOval(new RectF(xL, mid, xR, base), Path.Direction.CW);
                break;
            case 'p':
                p.moveTo(xL, mid);
                p.lineTo(xL, desc);
                p.addOval(new RectF(xL, mid, xR, base), Path.Direction.CW);
                break;
            case 'q':
                p.addOval(new RectF(xL, mid, xR, base), Path.Direction.CW);
                p.moveTo(xR, mid);
                p.lineTo(xR, desc);
                break;
            case 'r':
                p.moveTo(xL + s * 0.06f, mid);
                p.lineTo(xL + s * 0.06f, base);
                p.moveTo(xL + s * 0.06f, mid + s * 0.22f);
                p.cubicTo(xL + s * 0.16f, mid - s * 0.06f, xR, mid - s * 0.06f, xR, mid + s * 0.08f);
                break;
            case 's':
                p.moveTo(xR - s * 0.04f, mid + s * 0.12f);
                p.cubicTo(xR - s * 0.10f, mid - s * 0.08f, xL - s * 0.04f, mid - s * 0.02f,
                        xL + s * 0.04f, mid + s * 0.24f);
                p.cubicTo(xL + s * 0.10f, (mid + base) * 0.5f, xR, (mid + base) * 0.52f,
                        xR - s * 0.02f, base - s * 0.18f);
                p.cubicTo(xR - s * 0.06f, base + s * 0.08f, xL - s * 0.04f, base + s * 0.06f,
                        xL, base - s * 0.10f);
                break;
            case 't':
                p.moveTo(cx, top + s * 0.12f);
                p.lineTo(cx, base - s * 0.12f);
                p.cubicTo(cx, base + s * 0.06f, cx + s * 0.24f, base + s * 0.06f,
                        cx + s * 0.28f, base - s * 0.08f);
                p.moveTo(cx - rx * 0.65f, mid + s * 0.02f);
                p.lineTo(cx + rx * 0.65f, mid + s * 0.02f);
                break;
            case 'u':
                p.moveTo(xL, mid);
                p.lineTo(xL, base - s * 0.20f);
                p.cubicTo(xL, base + s * 0.08f, xR, base + s * 0.08f, xR, base - s * 0.20f);
                p.lineTo(xR, mid);
                p.lineTo(xR, base);
                break;
            case 'v':
                p.moveTo(xL, mid);
                p.lineTo(cx, base);
                p.lineTo(xR, mid);
                break;
            case 'w':
                p.moveTo(xL - s * 0.14f, mid);
                p.lineTo(cx - s * 0.28f, base);
                p.lineTo(cx, mid + s * 0.08f);
                p.lineTo(cx + s * 0.28f, base);
                p.lineTo(xR + s * 0.14f, mid);
                break;
            case 'x':
                p.moveTo(xL, mid);
                p.lineTo(xR, base);
                p.moveTo(xR, mid);
                p.lineTo(xL, base);
                break;
            case 'y':
                p.moveTo(xL, mid);
                p.lineTo(cx, base - s * 0.02f);
                p.moveTo(xR, mid);
                p.lineTo(cx - s * 0.26f, desc);
                break;
            default: // z
                p.moveTo(xL, mid);
                p.lineTo(xR, mid);
                p.lineTo(xL, base);
                p.lineTo(xR, base);
                break;
        }
    }

    /**
     * Flowing cursive script strokes with gentle entry/exit tails and slanted
     * loops so kids can practice smooth connected handwriting motion.
     */
    private static void buildCursivePath(Path p, char ch, float cx, float cy, float s) {
        float xL = cx - s * 0.42f;
        float xR = cx + s * 0.42f;
        float top = cy - s * 0.78f;
        float mid = cy - s * 0.14f;
        float base = cy + s * 0.56f;
        float desc = cy + s * 0.90f;
        float tailL = xL - s * 0.28f;
        float tailR = xR + s * 0.30f;

        // Slanted flowing lead-in/out for classic cursive feel
        switch (ch) {
            case 'a':
                p.moveTo(tailL, base);
                p.cubicTo(xL, mid - s * 0.08f, xR, mid - s * 0.06f, xR, mid + s * 0.14f);
                p.cubicTo(xR, base + s * 0.04f, xL - s * 0.04f, base + s * 0.04f, xL, (mid + base) * 0.52f);
                p.cubicTo(xL, mid - s * 0.02f, xR, mid - s * 0.02f, xR, mid + s * 0.14f);
                p.lineTo(xR - s * 0.04f, base - s * 0.06f);
                p.cubicTo(xR, base + s * 0.08f, tailR - s * 0.08f, base + s * 0.04f, tailR, base - s * 0.18f);
                break;
            case 'b':
                p.moveTo(tailL, base);
                p.cubicTo(cx - s * 0.08f, mid, cx + s * 0.18f, top - s * 0.10f, xL + s * 0.08f, top + s * 0.08f);
                p.cubicTo(xL - s * 0.12f, top + s * 0.30f, xL - s * 0.10f, base + s * 0.04f, xL + s * 0.12f, base);
                p.cubicTo(xR, base + s * 0.04f, xR + s * 0.06f, mid, xL + s * 0.16f, mid + s * 0.06f);
                p.cubicTo(xR - s * 0.08f, mid + s * 0.18f, tailR - s * 0.10f, mid + s * 0.10f, tailR, mid - s * 0.06f);
                break;
            case 'c':
                p.moveTo(tailL, base - s * 0.02f);
                p.cubicTo(xL + s * 0.06f, mid + s * 0.06f, xR, mid - s * 0.06f, xR, mid + s * 0.08f);
                p.cubicTo(cx - s * 0.10f, mid - s * 0.06f, xL - s * 0.08f, base + s * 0.04f, cx + s * 0.08f, base);
                p.cubicTo(xR, base + s * 0.04f, tailR - s * 0.10f, base - s * 0.04f, tailR, base - s * 0.22f);
                break;
            case 'e':
                p.moveTo(tailL, base - s * 0.02f);
                p.cubicTo(cx - s * 0.04f, mid + s * 0.10f, xR + s * 0.04f, mid - s * 0.12f, cx + s * 0.08f, mid);
                p.cubicTo(xL - s * 0.12f, mid + s * 0.10f, xL - s * 0.06f, base + s * 0.08f, cx + s * 0.08f, base);
                p.cubicTo(xR, base + s * 0.02f, tailR - s * 0.10f, base - s * 0.06f, tailR, base - s * 0.22f);
                break;
            case 'l':
                p.moveTo(tailL, base);
                p.cubicTo(cx, mid, cx + s * 0.30f, top - s * 0.10f, cx + s * 0.02f, top + s * 0.02f);
                p.cubicTo(xL - s * 0.08f, top + s * 0.26f, xL - s * 0.04f, base + s * 0.08f, cx + s * 0.08f, base);
                p.cubicTo(xR, base + s * 0.02f, tailR - s * 0.08f, base - s * 0.06f, tailR, base - s * 0.22f);
                break;
            case 'o':
                p.moveTo(tailL, base);
                p.cubicTo(xL, mid, xR, mid - s * 0.06f, cx + s * 0.06f, mid);
                p.cubicTo(xL - s * 0.08f, mid + s * 0.14f, xL - s * 0.06f, base + s * 0.08f, cx + s * 0.04f, base);
                p.cubicTo(xR + s * 0.08f, base, xR + s * 0.06f, mid + s * 0.06f, cx + s * 0.08f, mid + s * 0.08f);
                p.cubicTo(xR, mid + s * 0.20f, tailR - s * 0.06f, mid + s * 0.12f, tailR, mid - s * 0.04f);
                break;
            case 's':
                p.moveTo(tailL, base);
                p.cubicTo(xL + s * 0.16f, mid + s * 0.08f, cx, mid - s * 0.08f, cx + s * 0.06f, mid);
                p.cubicTo(xR + s * 0.14f, mid + s * 0.24f, xR + s * 0.08f, base + s * 0.08f, xL + s * 0.04f, base - s * 0.04f);
                p.cubicTo(xL + s * 0.24f, base + s * 0.06f, tailR - s * 0.08f, base - s * 0.06f, tailR, base - s * 0.22f);
                break;
            case 'u':
                p.moveTo(tailL, base - s * 0.08f);
                p.lineTo(xL + s * 0.06f, mid);
                p.lineTo(xL, base - s * 0.14f);
                p.cubicTo(xL, base + s * 0.08f, xR, base + s * 0.08f, xR, mid);
                p.lineTo(xR - s * 0.02f, base - s * 0.08f);
                p.cubicTo(xR, base + s * 0.08f, tailR - s * 0.08f, base + s * 0.02f, tailR, base - s * 0.20f);
                break;
            case 'f':
                p.moveTo(tailL, base - s * 0.06f);
                p.cubicTo(cx, mid, cx + s * 0.26f, top - s * 0.08f, cx + s * 0.02f, top + s * 0.02f);
                p.cubicTo(xL - s * 0.04f, top + s * 0.30f, xL - s * 0.04f, desc, cx - s * 0.10f, desc);
                p.cubicTo(cx + s * 0.22f, desc, cx + s * 0.18f, base - s * 0.06f, cx - s * 0.06f, base - s * 0.06f);
                p.cubicTo(xR, base - s * 0.06f, tailR - s * 0.06f, base - s * 0.16f, tailR, base - s * 0.26f);
                break;
            case 'g':
                p.moveTo(tailL, base);
                p.cubicTo(xL, mid, xR, mid, xR, mid + s * 0.14f);
                p.cubicTo(xR, base + s * 0.04f, xL, base + s * 0.04f, xL, (mid + base) * 0.5f);
                p.cubicTo(xL, mid, xR, mid, xR, mid + s * 0.14f);
                p.lineTo(xR - s * 0.04f, desc - s * 0.08f);
                p.cubicTo(xR - s * 0.12f, desc + s * 0.08f, xL - s * 0.04f, desc + s * 0.06f, xL + s * 0.06f, desc - s * 0.22f);
                p.cubicTo(cx, base + s * 0.04f, tailR - s * 0.08f, base - s * 0.06f, tailR, base - s * 0.24f);
                break;
            case 'y':
                p.moveTo(tailL, mid + s * 0.08f);
                p.lineTo(xL + s * 0.04f, mid);
                p.lineTo(xL, base - s * 0.12f);
                p.cubicTo(xL, base + s * 0.08f, xR, base + s * 0.08f, xR, mid);
                p.lineTo(xR - s * 0.02f, desc - s * 0.08f);
                p.cubicTo(xR - s * 0.10f, desc + s * 0.08f, xL - s * 0.04f, desc + s * 0.06f, xL + s * 0.06f, desc - s * 0.22f);
                p.cubicTo(cx, base + s * 0.04f, tailR - s * 0.08f, base - s * 0.06f, tailR, base - s * 0.24f);
                break;
            default: {
                // Build a smooth slanted cursive version of the remaining letters with lead-in/out tails
                Path basePath = new Path();
                buildLowercasePath(basePath, ch, cx, cy, s);
                android.graphics.Matrix m = new android.graphics.Matrix();
                m.setSkew(-0.22f, 0f, cx, base);
                basePath.transform(m);
                p.moveTo(tailL, base - s * 0.02f);
                p.quadTo(tailL + s * 0.18f, base - s * 0.02f, xL - s * 0.02f, base - s * 0.18f);
                p.addPath(basePath);
                p.moveTo(xR - s * 0.06f, base - s * 0.06f);
                p.quadTo(xR + s * 0.14f, base + s * 0.04f, tailR, base - s * 0.20f);
                break;
            }
        }
    }

    private static void buildNumberPath(Path p, int digit, float cx, float cy, float s) {
        float l = cx - s * 0.50f;
        float r = cx + s * 0.50f;
        float t = cy - s * 0.80f;
        float b = cy + s * 0.80f;
        float m = cy;

        switch (digit) {
            case 0:
                p.addOval(new RectF(l - s * 0.04f, t, r + s * 0.04f, b), Path.Direction.CW);
                break;
            case 1:
                p.moveTo(cx - s * 0.30f, cy - s * 0.42f);
                p.lineTo(cx + s * 0.05f, t);
                p.lineTo(cx + s * 0.05f, b);
                p.moveTo(cx - s * 0.40f, b);
                p.lineTo(cx + s * 0.46f, b);
                break;
            case 2:
                p.moveTo(l, cy - s * 0.34f);
                p.cubicTo(l + s * 0.02f, t - s * 0.14f, r + s * 0.12f, t - s * 0.10f,
                        r, cy - s * 0.22f);
                p.cubicTo(r - s * 0.10f, cy + s * 0.20f, l + s * 0.18f, cy + s * 0.48f,
                        l - s * 0.06f, b);
                p.lineTo(r + s * 0.08f, b);
                break;
            case 3:
                p.moveTo(l + s * 0.04f, cy - s * 0.46f);
                p.cubicTo(l + s * 0.16f, t - s * 0.14f, r + s * 0.14f, t - s * 0.06f,
                        r - s * 0.04f, cy - s * 0.26f);
                p.cubicTo(r - s * 0.14f, cy - s * 0.06f, cx - s * 0.08f, m, cx - s * 0.08f, m);
                p.cubicTo(r + s * 0.18f, m, r + s * 0.20f, b + s * 0.08f, l + s * 0.26f, b);
                p.cubicTo(l + s * 0.06f, b, l - s * 0.02f, b - s * 0.16f, l - s * 0.02f, b - s * 0.28f);
                break;
            case 4:
                p.moveTo(cx + s * 0.22f, b);
                p.lineTo(cx + s * 0.22f, t);
                p.lineTo(l - s * 0.06f, cy + s * 0.22f);
                p.lineTo(r + s * 0.10f, cy + s * 0.22f);
                break;
            case 5:
                p.moveTo(r, t);
                p.lineTo(l + s * 0.04f, t);
                p.lineTo(l, m - s * 0.06f);
                p.cubicTo(r + s * 0.22f, m - s * 0.18f, r + s * 0.24f, b + s * 0.06f,
                        cx - s * 0.06f, b);
                p.cubicTo(l + s * 0.04f, b, l - s * 0.04f, b - s * 0.14f, l - s * 0.04f, b - s * 0.22f);
                break;
            case 6:
                p.moveTo(r - s * 0.08f, t + s * 0.08f);
                p.cubicTo(l - s * 0.04f, t - s * 0.06f, l - s * 0.16f, b, cx, b);
                p.cubicTo(r + s * 0.18f, b, r + s * 0.18f, m - s * 0.02f, cx - s * 0.02f, m - s * 0.02f);
                p.cubicTo(l + s * 0.02f, m - s * 0.02f, l, cy + s * 0.34f, l, cy + s * 0.34f);
                break;
            case 7:
                p.moveTo(l - s * 0.04f, t);
                p.lineTo(r + s * 0.08f, t);
                p.lineTo(cx - s * 0.14f, b);
                break;
            case 8:
                p.addOval(new RectF(l + s * 0.08f, t, r - s * 0.08f, m - s * 0.02f), Path.Direction.CW);
                p.addOval(new RectF(l - s * 0.02f, m - s * 0.02f, r + s * 0.02f, b), Path.Direction.CW);
                break;
            default: // 9
                p.addOval(new RectF(l - s * 0.04f, t, r + s * 0.04f, m + s * 0.08f), Path.Direction.CW);
                p.moveTo(r + s * 0.04f, cy - s * 0.32f);
                p.lineTo(r + s * 0.04f, cy + s * 0.34f);
                p.cubicTo(r + s * 0.04f, b + s * 0.06f, l - s * 0.02f, b + s * 0.06f,
                        l + s * 0.02f, b - s * 0.18f);
                break;
        }
    }
}
