package com.nexora.launcher.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AppDrawerActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ListView listView = new ListView(this);
        listView.setBackgroundColor(0xFF08090D);
        setContentView(listView);

        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolved = pm.queryIntentActivities(mainIntent, 0);
        Collections.sort(resolved, new ResolveInfo.DisplayNameComparator(pm));

        List<String> labels = new ArrayList<>(resolved.size());
        for (ResolveInfo info : resolved) {
            labels.add(info.loadLabel(pm).toString());
        }

        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        listView.setOnItemClickListener((parent, view, pos, id) -> {
            String pkg = resolved.get(pos).activityInfo.packageName;
            Intent launch = pm.getLaunchIntentForPackage(pkg);
            if (launch != null) startActivity(launch);
        });
    }
}
