package com.example.quizapp_azzalizainab;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileEmail, tvTotalQuiz, tvBestScore;
    private ImageView badge1, badge2, badge3;
    private Button btnLogout;
    private DatabaseHelper db;
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = new DatabaseHelper(this);
        mAuth = FirebaseAuth.getInstance();
        
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvTotalQuiz = findViewById(R.id.tvTotalQuiz);
        tvBestScore = findViewById(R.id.tvBestScore);
        badge1 = findViewById(R.id.badge1);
        badge2 = findViewById(R.id.badge2);
        badge3 = findViewById(R.id.badge3);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        loadProfileData();

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_search) {
                    startActivity(new Intent(this, CategoryActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_exams) {
                    Intent intent = new Intent(this, CategoryActivity.class);
                    intent.putExtra("isExamMode", true);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_social) {
                    startActivity(new Intent(this, SocialActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    return true;
                }
                return false;
            });
        }

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadProfileData() {
        FirebaseUser user = mAuth.getCurrentUser();
        String userEmail = user != null ? user.getEmail() : "Utilisateur";
        tvProfileEmail.setText(userEmail);

        Cursor cursor = db.getAllScores(userEmail);
        int count = 0, maxScore = 0;
        if (cursor != null) {
            count = cursor.getCount();
            if (cursor.moveToFirst()) {
                do {
                    int score = cursor.getInt(1);
                    if (score > maxScore) maxScore = score;
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        tvTotalQuiz.setText(String.valueOf(count));
        tvBestScore.setText((maxScore * 20) + "%");

        if (count >= 1) badge1.setAlpha(1.0f);
        if (maxScore >= 4) badge2.setAlpha(1.0f);
        if (count >= 5) badge3.setAlpha(1.0f);
    }
}
