package com.nexora.launcher;

import android.app.ActivityManager;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;

/**
 * NEXORA Launcher Application — designed by quan
 * Tối ưu tối đa cho Samsung Galaxy J2 Prime (SM-G532F, 1.5GB RAM / 8GB ROM).
 */
public class NexoraApplication extends Application {

    private static LruCache<String, Bitmap> iconCache;
    private static boolean lowRamDevice = true;

    @Override
    public void onCreate() {
        super.onCreate();
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        lowRamDevice = am != null && am.isLowRamDevice();

        // Low-RAM (SM-G532F): trần cứng 2MB (2048KB); thiết bị thường: trần 4MB
        final int maxMemoryKb = (int) (Runtime.getRuntime().maxMemory() / 1024);
        final int ceilingKb = lowRamDevice ? 2048 : 4096;
        final int cacheSizeKb = Math.min(ceilingKb, Math.max(1024, maxMemoryKb / 16));

        iconCache = new LruCache<String, Bitmap>(cacheSizeKb) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount() / 1024;
            }
        };
    }

    /**
     * Decode icon bằng RGB_565 (giảm 50% RAM so với ARGB_8888) khi không cần alpha.
     */
    public static BitmapFactory.Options buildLiteBitmapOptions(int targetPx) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        opts.inDither = false;
        opts.inPurgeable = true;
        opts.inSampleSize = targetPx <= 72 ? 2 : 1;
        return opts;
    }

    public static LruCache<String, Bitmap> getIconCache() {
        return iconCache;
    }

    public static boolean isLowRamDevice() {
        return lowRamDevice;
    }

    public static void trimCachesAggressive() {
        if (iconCache != null) {
            iconCache.evictAll();
        }
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (iconCache == null) return;

        if (level >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE
                || level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE) {
            iconCache.evictAll();
        } else if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
                || level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            iconCache.trimToSize(Math.min(1024, iconCache.maxSize() / 2));
        }
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        trimCachesAggressive();
    }
}
