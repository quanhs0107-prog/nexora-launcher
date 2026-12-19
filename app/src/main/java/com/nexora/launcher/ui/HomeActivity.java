package com.nexora.launcher.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.nexora.launcher.NexoraApplication;
import com.nexora.launcher.R;
import com.nexora.launcher.connect.NexoraConnectCore;
import com.nexora.launcher.util.WidgetPrefs;

/**
 * Màn hình chính NEXORA Launcher (One UI 8 Dark Style — Ultra-Lite Mode).
 * Không chạy service nền; tự động hủy listener khi rời màn hình chính để tiết kiệm pin & RAM.
 */
public class HomeActivity extends Activity {

    private TextView txtConnectStatus;
    private NexoraConnectCore connectCore;
    private WidgetPrefs widgetPrefs;
    private boolean ultraLiteEnabled = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        widgetPrefs = new WidgetPrefs(this);
        txtConnectStatus = findViewById(R.id.txt_connect_status);
        connectCore = NexoraConnectCore.getInstance(getApplicationContext());
        ultraLiteEnabled = NexoraApplication.isLowRamDevice() || widgetPrefs.isEnabled("ultra_lite");

        bindDockActions();
        refreshWidgetVisibility();
    }

    private void bindDockActions() {
        findViewById(R.id.btn_open_drawer).setOnClickListener(v -> {
            startActivity(new Intent(this, AppDrawerActivity.class));
            if (ultraLiteEnabled) {
                overridePendingTransition(0, 0);
            } else {
                overridePendingTransition(R.anim.fade_in_fast, R.anim.fade_out_fast);
            }
        });
        findViewById(R.id.dock_browser).setOnClickListener(v ->
            startActivity(new Intent(this, LiteBrowserActivity.class))
        );
        findViewById(R.id.dock_clock).setOnClickListener(v ->
            startActivity(new Intent(this, ClockActivity.class))
        );
        findViewById(R.id.dock_calc).setOnClickListener(v ->
            startActivity(new Intent(this, CalculatorActivity.class))
        );
        findViewById(R.id.dock_files).setOnClickListener(v ->
            startActivity(new Intent(this, FileManagerActivity.class))
        );
        findViewById(R.id.btn_about_nexora).setOnClickListener(v ->
            startActivity(new Intent(this, AboutActivity.class))
        );
    }

    private void refreshWidgetVisibility() {
        View weatherCard = findViewById(R.id.widget_weather_card);
        View musicCard = findViewById(R.id.widget_music_card);
        if (weatherCard != null) {
            weatherCard.setVisibility(widgetPrefs.isEnabled("weather") ? View.VISIBLE : View.GONE);
        }
        if (musicCard != null) {
            musicCard.setVisibility(widgetPrefs.isEnabled("music") ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshWidgetVisibility();
        connectCore.setListener(state -> runOnUiThread(() -> {
            if (txtConnectStatus != null) {
                txtConnectStatus.setText(state.labelVi);
            }
        }));
    }

    @Override
    protected void onPause() {
        // Ngắt callback UI khi không ở màn hình chính -> 0 leak Activity
        connectCore.setListener(null);
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        // Launcher màn hình chính không thoát khi nhấn Back
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_UI_HIDDEN) {
            NexoraApplication.trimCachesAggressive();
        }
    }
}
