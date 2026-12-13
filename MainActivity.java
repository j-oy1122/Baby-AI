package com.babyai.assistant;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {
    private TextView status;
    private static final int REQ = 44;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setBackgroundColor(Color.rgb(10, 14, 30));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 70, 28, 28);

        TextView title = new TextView(this);
        title.setText("BABY AI"); title.setTextColor(Color.WHITE); title.setTextSize(34); title.setGravity(Gravity.CENTER);
        TextView sub = new TextView(this);
        sub.setText("Your Bengali + English voice assistant"); sub.setTextColor(Color.LTGRAY); sub.setTextSize(15); sub.setGravity(Gravity.CENTER);
        status = new TextView(this);
        status.setText("Ready. Tap Start Listening and allow microphone permission."); status.setTextColor(Color.WHITE); status.setTextSize(16); status.setGravity(Gravity.CENTER); status.setPadding(0, 50, 0, 40);

        Button start = new Button(this); start.setText("START BABY AI");
        start.setOnClickListener(v -> requestAndStart());
        Button stop = new Button(this); stop.setText("STOP ASSISTANT");
        stop.setOnClickListener(v -> { stopService(new Intent(this, VoiceAssistantService.class)); status.setText("Assistant stopped."); });
        TextView note = new TextView(this);
        note.setText("Commands: open YouTube / WhatsApp, call [number], search [topic], set alarm, open settings.\n\nThe microphone stays active only while the foreground service is running. Android shows a microphone notification. Continuous wake-word detection is not included in this free starter build.");
        note.setTextColor(Color.LTGRAY); note.setTextSize(13); note.setPadding(4, 40, 4, 0);

        root.addView(title); root.addView(sub); root.addView(status);
        root.addView(start, new LinearLayout.LayoutParams(-1, -2));
        root.addView(stop, new LinearLayout.LayoutParams(-1, -2)); root.addView(note);
        setContentView(root);
    }

    private void requestAndStart() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ); return;
        }
        startAssistant();
    }
    private void startAssistant() {
        Intent i = new Intent(this, VoiceAssistantService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        status.setText("BABY AI is listening. Speak in Bengali or English.");
    }
    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r,p,g);
        if (r == REQ && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) startAssistant();
        else status.setText("Microphone permission is required for voice commands.");
    }
}
