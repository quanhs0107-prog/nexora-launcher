package com.nexora.launcher.ui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileManagerActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ListView listView = new ListView(this);
        listView.setBackgroundColor(0xFF08090D);
        setContentView(listView);

        File dir = Environment.getExternalStorageDirectory();
        File[] files = dir != null ? dir.listFiles() : null;
        List<String> names = new ArrayList<>();
        if (files != null && files.length > 0) {
            for (File f : files) names.add(f.getName());
        } else {
            names.add("Không có quyền hoặc thư mục trống");
        }
        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }
}
