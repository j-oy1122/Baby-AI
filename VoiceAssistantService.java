package com.babyai.assistant;

import android.app.*;
import android.content.*;
import android.os.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.content.pm.PackageManager;
import java.util.*;

public class VoiceAssistantService extends Service implements TextToSpeech.OnInitListener {
    private static final String CHANNEL = "babyai_voice";
    private static final int NOTIFICATION_ID = 1001;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean listening = false;

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        tts = new TextToSpeech(this, this);
        startForeground(NOTIFICATION_ID, notification("BabyAI is starting"));
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            stopSelf();
            return START_NOT_STICKY;
        }
        startListening();
        return START_STICKY;
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Speech recognition is not available on this phone.");
            return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { updateNotification("Listening…"); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() { listening = false; }
            public void onError(int e) { listening = false; scheduleListen(); }
            public void onResults(Bundle b) {
                ArrayList<String> matches = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) handleCommand(matches.get(0));
                scheduleListen();
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
        try { listening = true; recognizer.startListening(i); }
        catch (Exception ex) { listening = false; scheduleListen(); }
    }

    private void scheduleListen() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (recognizer != null && !listening) startListening();
        }, 1200);
    }

    private void handleCommand(String raw) {
        String s = raw.toLowerCase(Locale.ROOT);
        if (s.contains("youtube")) {
            openPackage("com.google.android.youtube", "YouTube");
        } else if (s.contains("whatsapp")) {
            openPackage("com.whatsapp", "WhatsApp");
        } else if (s.contains("setting") || s.contains("সেটিং")) {
            Intent i = new Intent(android.provider.Settings.ACTION_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); speak("Opening settings");
        } else if (s.startsWith("search ") || s.startsWith("গুগল সার্চ")) {
            String q = raw.replaceFirst("(?i)^search\\s*", "");
            Intent i = new Intent(Intent.ACTION_WEB_SEARCH);
            i.putExtra(android.app.SearchManager.QUERY, q);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); speak("Searching");
        } else if (s.contains("call") || s.contains("কল")) {
            String number = raw.replaceAll("[^0-9+]", "");
            Intent i = new Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:" + number));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i);
            speak("Please check the number before calling.");
        } else if (s.contains("alarm") || s.contains("অ্যালার্ম")) {
            Intent i = new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); speak("Opening alarm");
        } else {
            speak("I heard: " + raw + ". Try saying open YouTube, open WhatsApp, or open settings.");
        }
    }

    private void openPackage(String pkg, String label) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); speak("Opening " + label);
        } else speak(label + " is not installed.");
    }

    private void speak(String text) {
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "babyai_reply");
    }

    @Override public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) tts.setLanguage(new Locale("bn", "BD"));
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CHANNEL, "BabyAI Voice", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
    }
    private Notification notification(String text) {
        return new Notification.Builder(this, CHANNEL)
            .setContentTitle("BabyAI").setContentText(text)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true).build();
    }
    private void updateNotification(String text) {
        getSystemService(NotificationManager.class).notify(NOTIFICATION_ID, notification(text));
    }
    @Override public void onDestroy() {
        if (recognizer != null) { recognizer.cancel(); recognizer.destroy(); recognizer = null; }
        if (tts != null) { tts.stop(); tts.shutdown(); tts = null; }
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent intent) { return null; }
}
