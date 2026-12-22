package com.doodlesplash.kids;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Handles internal gallery storage, optional export to public Pictures via
 * scoped MediaStore, and kid reward stars.
 */
public final class StorageHelper {
    private static final String PREFS_NAME = "doodle_splash_prefs";
    private static final String KEY_STARS = "earned_stars";
    private static final String DRAWINGS_DIR = "drawings";

    private StorageHelper() {}

    public static File getGalleryDir(Context context) {
        File dir = new File(context.getFilesDir(), DRAWINGS_DIR);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    public static File saveToInternalGallery(Context context, Bitmap bitmap) {
        File dir = getGalleryDir(context);
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
        File file = new File(dir, "doodle_" + stamp + ".png");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            return file;
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean exportToDevicePictures(Context context, Bitmap bitmap) {
        String filename = "DoodleSplash_"
                + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".png";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                values.put(MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/DoodleSplash");
                values.put(MediaStore.Images.Media.IS_PENDING, 1);

                Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) return false;
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                    out.flush();
                }
                values.clear();
                values.put(MediaStore.Images.Media.IS_PENDING, 0);
                resolver.update(uri, values, null, null);
                return true;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES), "DoodleSplash");
                if (!dir.exists() && !dir.mkdirs()) return false;
                File outFile = new File(dir, filename);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                    fos.flush();
                }
                return true;
            }
        } catch (Exception e) {
            return false;
        }
    }

    public static List<File> listGalleryFiles(Context context) {
        File dir = getGalleryDir(context);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".png"));
        List<File> result = new ArrayList<>();
        if (files != null) {
            Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
            result.addAll(Arrays.asList(files));
        }
        return result;
    }

    public static Bitmap decodeThumbnail(File file, int reqSize) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);

        int sample = 1;
        while ((bounds.outWidth / sample) > reqSize * 2
                || (bounds.outHeight / sample) > reqSize * 2) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        return BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
    }

    public static int getStars(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_STARS, 0);
    }

    public static int addStars(Context context, int delta) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int updated = prefs.getInt(KEY_STARS, 0) + delta;
        prefs.edit().putInt(KEY_STARS, updated).apply();
        return updated;
    }
}
