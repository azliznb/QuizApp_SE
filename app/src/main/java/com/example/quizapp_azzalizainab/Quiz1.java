package com.example.quizapp_azzalizainab;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.material.card.MaterialCardView;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class Quiz1 extends AppCompatActivity {

    private static final String TAG = "Quiz1Premium";
    private RadioGroup rg;
    private RadioButton rb1, rb2;
    private Button bNext, btnMicro;
    private TextView tvTimer, tvQuestionTitle, tvQuestionText, tvCategoryTag;
    private ImageView ivQuestion;
    private PreviewView previewView;
    private MaterialCardView cvCamera, cvQuestionImage;
    
    private int score = 0;
    private int currentQuestionIndex = 0;
    private List<Question> questionList;
    private String category;
    private boolean isExam = false;
    
    private CountDownTimer countDownTimer;
    private SpeechRecognizer speechRecognizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz1);

        category = getIntent().getStringExtra("category");
        isExam = getIntent().getBooleanExtra("isExam", false);
        if (category == null) category = "Général";
        
        questionList = QuestionLibrary.getQuestions(category);

        rg = findViewById(R.id.rg);
        rb1 = findViewById(R.id.rb1);
        rb2 = findViewById(R.id.rb2);
        bNext = findViewById(R.id.bNext);
        btnMicro = findViewById(R.id.btnMicro);
        tvTimer = findViewById(R.id.tvTimer);
        tvQuestionTitle = findViewById(R.id.tvQuestionTitle);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        tvCategoryTag = findViewById(R.id.tvCategoryTag);
        ivQuestion = findViewById(R.id.ivQuestion);
        previewView = findViewById(R.id.previewView);
        cvCamera = findViewById(R.id.cvCamera);
        cvQuestionImage = findViewById(R.id.cvQuestionImage);

        previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);

        if (isExam) {
            tvCategoryTag.setText("MODE EXAMEN : " + category);
            cvCamera.setVisibility(View.VISIBLE);
            if (checkCameraPermission()) startCamera();
            else requestCameraPermission();
        } else {
            tvCategoryTag.setText("QUIZ : " + category);
            cvCamera.setVisibility(View.GONE);
        }
        
        setupSpeechToText();
        displayQuestion();

        bNext.setOnClickListener(v -> processNext());
        btnMicro.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startSpeechRecognition();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 102);
            }
        });
    }

    private void displayQuestion() {
        if (currentQuestionIndex < questionList.size()) {
            Question q = questionList.get(currentQuestionIndex);
            tvQuestionTitle.setText("Question " + (currentQuestionIndex + 1) + "/" + questionList.size());
            tvQuestionText.setText(q.getText());
            rb1.setText(q.getOptionA());
            rb2.setText(q.getOptionB());
            rg.clearCheck();
            
            // 1. Définir le Placeholder Premium par catégorie
            int fallbackIcon = R.drawable.logoo;
            String catLower = category.toLowerCase();
            if (catLower.contains("histoire")) fallbackIcon = R.drawable.ic_quiz_history;
            else if (catLower.contains("science")) fallbackIcon = R.drawable.ic_quiz_science;
            else if (catLower.contains("code")) fallbackIcon = R.drawable.ic_quiz_code;
            else if (catLower.contains("culture")) fallbackIcon = R.drawable.ic_quiz_culture;

            // 2. Nettoyer l'ancienne image et mettre le placeholder immédiatement
            ivQuestion.setImageResource(fallbackIcon);
            ivQuestion.setScaleType(ImageView.ScaleType.FIT_CENTER);
            ivQuestion.setPadding(60, 60, 60, 60);

            // 3. Charger l'image réelle de la question
            String imagePath = q.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                if (imagePath.startsWith("http")) {
                    Glide.with(this)
                            .load(imagePath)
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .placeholder(fallbackIcon)
                            .centerCrop()
                            .into(ivQuestion);
                    ivQuestion.setPadding(0, 0, 0, 0); // On retire le padding pour les vraies photos
                } else {
                    int resId = getResources().getIdentifier(imagePath, "drawable", getPackageName());
                    if (resId != 0) {
                        Glide.with(this).load(resId).centerCrop().into(ivQuestion);
                        ivQuestion.setPadding(0, 0, 0, 0);
                    }
                }
            }
            
            startTimer();
        } else {
            Intent intent = new Intent(Quiz1.this, Score.class);
            intent.putExtra("score", score);
            intent.putExtra("category", category);
            startActivity(intent);
            finish();
        }
    }

    private void startSpeechRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        speechRecognizer.startListening(intent);
    }

    private boolean checkCameraPermission() { return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED; }
    private void requestCameraPermission() { ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 101); }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) startCamera();
        else if (requestCode == 102 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) startSpeechRecognition();
    }

    private void startCamera() {
        previewView.post(() -> {
            ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
            cameraProviderFuture.addListener(() -> {
                try {
                    ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                    Preview preview = new Preview.Builder().build();
                    preview.setSurfaceProvider(previewView.getSurfaceProvider());
                    CameraSelector cameraSelector = cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ? CameraSelector.DEFAULT_FRONT_CAMERA : CameraSelector.DEFAULT_BACK_CAMERA;
                    cameraProvider.unbindAll();
                    cameraProvider.bindToLifecycle(this, cameraSelector, preview);
                } catch (Exception e) { Log.e(TAG, "Camera error", e); }
            }, ContextCompat.getMainExecutor(this));
        });
    }

    private void startTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = new CountDownTimer(30000, 1000) {
            public void onTick(long millisUntilFinished) { tvTimer.setText("00:" + String.format("%02d", millisUntilFinished / 1000)); }
            public void onFinish() { processNext(); }
        }.start();
    }

    private void setupSpeechToText() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onResults(Bundle results) {
                ArrayList<String> data = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (data != null && !data.isEmpty()) {
                    String input = data.get(0).toLowerCase();
                    if (input.contains(rb1.getText().toString().toLowerCase())) rb1.setChecked(true);
                    else if (input.contains(rb2.getText().toString().toLowerCase())) rb2.setChecked(true);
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
            RadioButton selectedRb = findViewById(selectedId);
            if (selectedRb.getText().toString().equals(questionList.get(currentQuestionIndex).getCorrectAnswer())) score++;
        }
        currentQuestionIndex++;
        displayQuestion();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        if (speechRecognizer != null) speechRecognizer.destroy();
    }
}
