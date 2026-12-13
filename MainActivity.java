package com.babyai.assistant;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private static final int REQUEST_PERMISSIONS = 10;
    private TextView status;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 32);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("BabyAI");
        title.setTextSize(32);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("বাংলা + English Voice Assistant");
        subtitle.setTextSize(18);
        subtitle.setPadding(0, 16, 0, 32);
        layout.addView(subtitle);

        status = new TextView(this);
        status.setText("Ready. Press START BABY AI.");
        status.setTextSize(16);
        status.setPadding(0, 8, 0, 24);
        layout.addView(status);

        Button start = new Button(this);
        start.setText("START BABY AI");
        start.setOnClickListener(v -> requestAndStart());
        layout.addView(start);

        Button stop = new Button(this);
        stop.setText("STOP BABY AI");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, VoiceAssistantService.class));
            status.setText("BabyAI stopped.");
        });
        layout.addView(stop);

        TextView help = new TextView(this);
        help.setText("\nTry saying:\n• Open YouTube\n• Open WhatsApp\n• Open Settings\n• Search cats\n• Call 017...\n• Open alarm");
        help.setTextSize(15);
        layout.addView(help);
        setContentView(layout);
    }

    private void requestAndStart() {
        if (Build.VERSION.SDK_INT >= 23) {
            java.util.ArrayList<String> needed = new java.util.ArrayList<>();
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.RECORD_AUDIO);
            if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.POST_NOTIFICATIONS);
            if (!needed.isEmpty()) {
                requestPermissions(needed.toArray(new String[0]), REQUEST_PERMISSIONS);
                return;
            }
        }
        startBaby();
    }

    private void startBaby() {
        Intent intent = new Intent(this, VoiceAssistantService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent); else startService(intent);
        status.setText("BabyAI is running. Use the microphone notification to keep track.");
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_PERMISSIONS) {
            boolean mic = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
            if (mic) startBaby(); else status.setText("Microphone permission is required.");
        }
    }
}
