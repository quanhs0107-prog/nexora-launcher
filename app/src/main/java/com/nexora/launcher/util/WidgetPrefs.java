package com.nexora.launcher.util;

import android.content.Context;
import android.content.SharedPreferences;

public class WidgetPrefs {
    private static final String PREF_NAME = "nexora_widgets";
    private final SharedPreferences prefs;

    public WidgetPrefs(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isEnabled(String widgetId) {
        return prefs.getBoolean("enabled_" + widgetId, true);
    }

    public void setEnabled(String widgetId, boolean enabled) {
        prefs.edit().putBoolean("enabled_" + widgetId, enabled).apply();
    }

    public String getOrderCsv() {
        return prefs.getString("order", "clock,weather,music,connectivity,device,notifications");
    }

    public void setOrderCsv(String csv) {
        prefs.edit().putString("order", csv).apply();
    }
}
