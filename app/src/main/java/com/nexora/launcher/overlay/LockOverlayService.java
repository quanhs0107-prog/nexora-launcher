package com.nexora.launcher.overlay;

import android.app.KeyguardManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import com.nexora.launcher.R;
import com.nexora.launcher.util.WidgetPrefs;

/**
 * NEXORA Lock Screen Overlay — Không root, không giữ wakelock liên tục.
 * Tự động hủy view ngay sau khi mở khóa hoặc nhấn Thoát khẩn cấp để tránh kẹt màn hình.
 */
public class LockOverlayService extends Service {

    private WindowManager windowManager;
    private View overlayView;
    private BroadcastReceiver screenReceiver;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        registerScreenReceiver();
    }

    private void registerScreenReceiver() {
        screenReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                    maybeShowOverlay();
                } else if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                    removeOverlaySafe();
                }
            }
        };
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        registerReceiver(screenReceiver, filter);
    }

    private void maybeShowOverlay() {
        WidgetPrefs prefs = new WidgetPrefs(this);
        if (!prefs.isEnabled("lock_overlay")) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            return;
        }
        KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
        if (prefs.isEnabled("respect_keyguard") && km != null && km.isKeyguardLocked()) {
            return;
        }
        if (overlayView != null) return;

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD,
                PixelFormat.TRANSLUCENT
        );

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_lock_screen, null);
        Button btnUnlock = overlayView.findViewById(R.id.btn_overlay_unlock);
        Button btnEmergency = overlayView.findViewById(R.id.btn_overlay_emergency);

        btnUnlock.setOnClickListener(v -> removeOverlaySafe());
        btnEmergency.setOnClickListener(v -> {
            // Tắt công tắc an toàn để không tự bật lại nếu người dùng cần thoát khẩn cấp
            prefs.setEnabled("lock_overlay", false);
            removeOverlaySafe();
            stopSelf();
        });

        try {
            windowManager.addView(overlayView, lp);
        } catch (RuntimeException e) {
            overlayView = null;
        }
    }

    private void removeOverlaySafe() {
        if (overlayView != null && windowManager != null) {
            try {
                windowManager.removeViewImmediate(overlayView);
            } catch (IllegalArgumentException ignored) {
                // View đã được tháo trước đó
            }
            overlayView = null;
        }
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_MODERATE) {
            removeOverlaySafe();
        }
    }

    @Override
    public void onDestroy() {
        removeOverlaySafe();
        if (screenReceiver != null) {
            unregisterReceiver(screenReceiver);
            screenReceiver = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
