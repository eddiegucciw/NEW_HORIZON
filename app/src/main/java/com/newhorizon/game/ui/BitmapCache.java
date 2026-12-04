package com.newhorizon.game.ui;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.SparseArray;

/** Decoded art, shared by all screens. The loading screen fills it on a background thread. */
public final class BitmapCache {
    private static final SparseArray<Bitmap> cache = new SparseArray<>();

    private BitmapCache() {}

    public static Bitmap get(Resources res, int id) {
        synchronized (cache) {
            Bitmap b = cache.get(id);
            if (b != null) {
                return b;
            }
        }
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        Bitmap b = BitmapFactory.decodeResource(res, id, o);
        synchronized (cache) {
            cache.put(id, b);
        }
        return b;
    }
}
