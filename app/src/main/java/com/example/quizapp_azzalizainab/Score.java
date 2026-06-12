package com.example.quizapp_azzalizainab;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Score extends AppCompatActivity {

    Button bLogout, bTry;
    ProgressBar progressBar;
    TextView tvScore;
    DatabaseHelper db;

    int score;
    String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        db = new DatabaseHelper(this);
        tvScore = findViewById(R.id.tvScore);
        progressBar = findViewById(R.id.progressBar);
        bLogout = findViewById(R.id.bLogout);
        bTry = findViewById(R.id.bTry);

        // récupérer score et catégorie
        Intent intent = getIntent();
        score = intent.getIntExtra("score", 0);
        category = intent.getStringExtra("category");
        if (category == null) category = "Général";

        // Sauvegarder dans la base de données locale avec l'email de l'utilisateur
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            db.addScore(score, category, user.getEmail());
        }

        // calcul pourcentage
        int percentage = (100 * score) / 5;

        progressBar.setProgress(percentage);
        tvScore.setText(percentage + " %");

        Toast.makeText(this, "Score enregistré dans " + category, Toast.LENGTH_SHORT).show();

        bLogout.setOnClickListener(v -> finish());

        bTry.setOnClickListener(v -> {
            Intent intent1 = new Intent(Score.this, HomeActivity.class);
            intent1.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent1);
            finish();
        });
    }
}
