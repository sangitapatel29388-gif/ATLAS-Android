package com.atlas.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.speech.SpeechRecognizer;
import android.speech.RecognizerIntent;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private TextView status;
    private TextView transcript;
    private boolean voiceReady = false;

    private final int BLUE = Color.rgb(0, 190, 255);
    private final int BG = Color.rgb(4, 10, 24);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 35, 28, 35);
        root.setBackgroundColor(BG);

        TextView title = new TextView(this);
        title.setText("A T L A S");
        title.setTextColor(BLUE);
        title.setTextSize(34);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView orb = new TextView(this);
        orb.setText("◉");
        orb.setTextColor(BLUE);
        orb.setTextSize(100);
        orb.setGravity(Gravity.CENTER);
        root.addView(orb);

        TextView subtitle = new TextView(this);
        subtitle.setText("PERSONAL ARTIFICIAL INTELLIGENCE");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        status = new TextView(this);
        status.setText("\nSYSTEM INITIALISING...");
        status.setTextColor(BLUE);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        transcript = new TextView(this);
        transcript.setText("\nGood day. I am ATLAS.\nYour assistant is ready.");
        transcript.setTextColor(Color.WHITE);
        transcript.setTextSize(16);
        transcript.setGravity(Gravity.CENTER);
        root.addView(transcript);

        Button talk = new Button(this);
        talk.setText("TALK TO ATLAS");
        root.addView(talk);

        Button test = new Button(this);
        test.setText("TEST VOICE");
        root.addView(test);

        setContentView(root);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.UK);
                voiceReady = true;
                status.setText("SYSTEM ONLINE");
                speak("Good day. ATLAS is online.");
            } else {
                status.setText("VOICE INITIALISATION FAILED");
            }
        });

        talk.setOnClickListener(v -> startListening());
        test.setOnClickListener(v -> speak("Voice systems are operational."));
    }

    private void speak(String message) {
        transcript.setText(message);
        if (tts != null && voiceReady) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ATLAS");
        }
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Speech recognition is not available on this device.");
            return;
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 100);
            return;
        }

        if (recognizer != null) recognizer.destroy();

        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle b) {
                status.setText("LISTENING...");
            }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {
                status.setText("PROCESSING...");
            }
            public void onError(int e) {
                status.setText("READY");
                speak("I did not catch that. Please try again.");
            }
            public void onResults(Bundle b) {
                ArrayList<String> results =
                    b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (results != null && !results.isEmpty()) {
                    processCommand(results.get(0));
                }
                status.setText("SYSTEM ONLINE");
            }
            public void onPartialResults(Bundle b) {}
            public void onEvent(int e, Bundle b) {}
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-GB");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        recognizer.startListening(intent);
    }

    private void processCommand(String command) {
        String c = command.toLowerCase(Locale.ROOT);
        String response;

        if (c.contains("hello") || c.contains("hi atlas")) {
            response = "Hello. How may I assist you?";
        } else if (c.contains("time")) {
            response = "The time is " +
                new SimpleDateFormat("h:mm a", Locale.UK).format(new Date());
        } else if (c.contains("date")) {
            response = "Today is " +
                new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.UK).format(new Date());
        } else if (c.contains("status")) {
            response = "All local systems are operational.";
        } else if (c.contains("your name") || c.contains("who are you")) {
            response = "I am ATLAS, your personal assistant.";
        } else {
            response = "I heard you say: " + command;
        }

        speak(response);
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
