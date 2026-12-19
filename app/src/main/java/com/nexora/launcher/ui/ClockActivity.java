package com.nexora.launcher.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextClock;

public class ClockActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm:ss");
        clock.setTextColor(0xFFFFFFFF);
        clock.setTextSize(46f);
        clock.setGravity(Gravity.CENTER);
        clock.setBackgroundColor(0xFF08090D);
        setContentView(clock);
    }
}
