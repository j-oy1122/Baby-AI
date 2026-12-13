package com.babyai.assistant;

import android.app.*;
import android.content.*;
import android.os.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.net.Uri;
import java.util.*;

public class VoiceAssistantService extends Service implements TextToSpeech.OnInitListener {
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean active = true;
    private boolean speaking = false;
    private static final String CHANNEL = "baby_ai_voice";

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        Notification n = new Notification.Builder(this, CHANNEL)
                .setContentTitle("BABY AI is active")
                .setContentText("Microphone is on for voice commands. Tap to open BABY AI.")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setOngoing(true).build();
        startForeground(7, n);
        tts = new TextToSpeech(this, this);
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle p) {}
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float r) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() {}
                public void onError(int e) { restartListening(900); }
                public void onResults(Bundle b) { handleResults(b); }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle p) {}
            });
            listen();
        } else speak("Speech recognition is not available on this phone.");
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CHANNEL, "BABY AI voice assistant", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
    }
    private void listen() {
        if (!active || recognizer == null || speaking) return;
        try {
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "bn-BD");
            i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
            recognizer.startListening(i);
        } catch (Exception e) { restartListening(1500); }
    }
    private void handleResults(Bundle b) {
        ArrayList<String> list = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (list != null && !list.isEmpty()) handleCommand(list.get(0));
        restartListening(650);
    }
    private void restartListening(long delay) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> listen(), delay);
    }
    private void speak(String text) {
        if (tts == null) return;
        speaking = true;
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "baby_ai_reply");
        new Handler(Looper.getMainLooper()).postDelayed(() -> { speaking = false; listen(); }, Math.max(1800, text.length() * 85L));
    }

    private void handleCommand(String raw) {
        String s = raw.toLowerCase(Locale.ROOT).trim();
        if (s.isEmpty()) return;
        if (s.contains("stop listening") || s.contains("বন্ধ করো") || s.contains("বন্ধ হও")) {
            speak("Okay. BABY AI is stopping."); stopSelf(); return;
        }
        if (s.contains("open youtube") || s.contains("ইউটিউব খোলো")) { openPackage("com.google.android.youtube", "YouTube"); return; }
        if (s.contains("open whatsapp") || s.contains("হোয়াটসঅ্যাপ খোলো") || s.contains("হোয়াটসঅ্যাপ ওপেন")) { openPackage("com.whatsapp", "WhatsApp"); return; }
        if (s.contains("open settings") || s.contains("সেটিংস খোলো")) {
            launch(new Intent(android.provider.Settings.ACTION_SETTINGS)); speak("Opening settings."); return;
        }
        if (s.startsWith("call ") || s.startsWith("কল ") || s.contains("কল করো")) {
            String number = s.replaceAll("[^0-9+]", "");
            if (number.length() >= 6) {
                Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number)); launch(i); speak("Opening phone dialer. Please confirm the call.");
            } else speak("Please say call followed by the phone number.");
            return;
        }
        if (s.startsWith("search ") || s.startsWith("সার্চ ") || s.startsWith("খুঁজে দাও ")) {
            String q = raw.replaceFirst("(?i)^(search|সার্চ|খুঁজে দাও)\\s*", "");
            launch(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(q)))); speak("Searching the web."); return;
        }
        if (s.contains("set alarm") || s.contains("alarm") || s.contains("অ্যালার্ম")) {
            Intent i = new Intent(android.provider.AlarmClock.ACTION_SET_ALARM);
            i.putExtra(android.provider.AlarmClock.EXTRA_MESSAGE, "BABY AI alarm");
            i.putExtra(android.provider.AlarmClock.EXTRA_HOUR, 7); i.putExtra(android.provider.AlarmClock.EXTRA_MINUTES, 0);
            if (i.resolveActivity(getPackageManager()) != null) { launch(i); speak("Opening alarm. Choose your time."); }
            else speak("Alarm app not found."); return;
        }
        if (s.contains("hello") || s.contains("হ্যালো") || s.contains("হাই")) { speak("Hello! আমি Baby AI. কী সাহায্য করতে পারি?"); return; }
        speak("আমি কমান্ডটি বুঝতে পারিনি। YouTube খোলো, WhatsApp খোলো, অথবা search বলুন।");
    }
    private void openPackage(String pkg, String label) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) { launch(i); speak("Opening " + label); }
        else speak(label + " is not installed.");
    }
    private void launch(Intent i) {
        try { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); }
        catch (Exception e) { speak("I could not open that app."); }
    }
    @Override public int onStartCommand(Intent i, int f, int id) { return START_STICKY; }
    @Override public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            int r = tts.setLanguage(new Locale("bn", "BD"));
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) tts.setLanguage(Locale.US);
        }
    }
    @Override public void onDestroy() {
        active = false;
        if (recognizer != null) { recognizer.cancel(); recognizer.destroy(); }
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
