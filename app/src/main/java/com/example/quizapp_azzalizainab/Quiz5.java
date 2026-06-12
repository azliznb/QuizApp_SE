package com.example.quizapp_azzalizainab;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class Quiz5 extends AppCompatActivity {

    RadioGroup rg;
    RadioButton rb;
    Button bNext, btnMicro;
    TextView tvTimer;
    PreviewView previewView;

    int score;
    String RepCorrect = "Non";
    CountDownTimer countDownTimer;
    SpeechRecognizer speechRecognizer;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz5);

        db = new DatabaseHelper(this);
        rg = findViewById(R.id.rg);
        bNext = findViewById(R.id.bNext);
        btnMicro = findViewById(R.id.btnMicro);
        tvTimer = findViewById(R.id.tvTimer);
        previewView = findViewById(R.id.previewView);

        score = getIntent().getIntExtra("score", 0);

        startCamera();
        startTimer();
        setupSpeechToText();

        bNext.setOnClickListener(v -> processNext());

        btnMicro.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            try {
                speechRecognizer.startListening(intent);
                Toast.makeText(this, "Dites 'Oui' ou 'Non'...", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview);
            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(30000, 1000) {
            public void onTick(long millisUntilFinished) {
                tvTimer.setText("00:" + String.format("%02d", millisUntilFinished / 1000));
                if (millisUntilFinished < 6000) tvTimer.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }
            public void onFinish() {
                processNext();
            }
        }.start();
    }

    private void setupSpeechToText() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onResults(Bundle results) {
                ArrayList<String> data = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (data != null && !data.isEmpty()) {
                    String voiceInput = data.get(0).toLowerCase();
                    if (voiceInput.contains("oui")) {
                        RadioButton rb1 = findViewById(R.id.rb1);
                        if(rb1 != null) rb1.setChecked(true);
                    } else if (voiceInput.contains("non")) {
                        RadioButton rb2 = findViewById(R.id.rb2);
                        if(rb2 != null) rb2.setChecked(true);
                    }
                }
            }
            @Override public void onReadyForSpeech(Bundle params) {}
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {}
            @Override public void onError(int error) {}
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });
    }

    private void processNext() {
        if (countDownTimer != null) countDownTimer.cancel();
        
        int selectedId = rg.getCheckedRadioButtonId();
        if (selectedId != -1) {
            rb = findViewById(selectedId);
            if (rb.getText().toString().equalsIgnoreCase(RepCorrect)) {
                score++;
            }
        }

        Intent intent = new Intent(Quiz5.this, Score.class);
        intent.putExtra("score", score);
        intent.putExtra("category", "Code de la Route");
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        if (speechRecognizer != null) {
            speechRecognizer.stopListening();
            speechRecognizer.destroy();
        }
    }
}
