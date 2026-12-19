package com.nexora.launcher.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class CalculatorActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF08090D);
        root.setPadding(32, 48, 32, 32);

        EditText a = new EditText(this);
        a.setHint("Số A");
        a.setTextColor(0xFFFFFFFF);
        a.setHintTextColor(0xFF64748B);

        EditText b = new EditText(this);
        b.setHint("Số B");
        b.setTextColor(0xFFFFFFFF);
        b.setHintTextColor(0xFF64748B);

        TextView out = new TextView(this);
        out.setTextColor(0xFF60A5FA);
        out.setTextSize(28f);
        out.setGravity(Gravity.CENTER);
        out.setPadding(0, 32, 0, 32);

        Button btnAdd = new Button(this);
        btnAdd.setText("Cộng (A + B)");
        btnAdd.setOnClickListener(v -> {
            try {
                double res = Double.parseDouble(a.getText().toString())
                        + Double.parseDouble(b.getText().toString());
                out.setText(String.valueOf(res));
            } catch (NumberFormatException e) {
                out.setText("Số không hợp lệ");
            }
        });

        root.addView(a);
        root.addView(b);
        root.addView(btnAdd);
        root.addView(out);
        setContentView(root);
    }
}
