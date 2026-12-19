package com.nexora.launcher.ui;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import com.nexora.launcher.R;

/**
 * Hiển thị thông tin thật của máy đang chạy (SM-G532F khi cài trên J2 Prime).
 */
public class AboutActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        ((TextView) findViewById(R.id.about_brand)).setText("NEXORA");
        ((TextView) findViewById(R.id.about_author)).setText("designed by quan");
        ((TextView) findViewById(R.id.about_ui_version)).setText("One UI 8 Lite • v1.0.0");
        ((TextView) findViewById(R.id.about_android_version)).setText(
                "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
        );
        ((TextView) findViewById(R.id.about_model)).setText(Build.MODEL);
        ((TextView) findViewById(R.id.about_build)).setText(Build.DISPLAY);
    }
}
