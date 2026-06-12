package com.example.quizapp_azzalizainab;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private TextView tvUserName, tvLastScore, tvViewAllCategories, tvProgressPercent;
    private ProgressBar progressBar;
    private DatabaseHelper db;
    private FirebaseAuth mAuth;
    private RecyclerView rvRecentQuiz;
    private RecentScoreAdapter recentAdapter;
    private List<RecentScore> recentScoresList;
    private BottomNavigationView bottomNavigationView;
    private String userEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DatabaseHelper(this);
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        tvUserName = findViewById(R.id.tvUserName);
        tvLastScore = findViewById(R.id.tvLastScore);
        tvViewAllCategories = findViewById(R.id.tvViewAllCategories);
        rvRecentQuiz = findViewById(R.id.rvRecentQuiz);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        progressBar = findViewById(R.id.progressBarAvancement);

        if (user != null) {
            userEmail = user.getEmail();
            tvUserName.setText(userEmail != null && userEmail.contains("@") ? userEmail.split("@")[0] : "Utilisateur");
        }

        rvRecentQuiz.setLayoutManager(new LinearLayoutManager(this));
        recentScoresList = new ArrayList<>();
        recentAdapter = new RecentScoreAdapter(recentScoresList);
        rvRecentQuiz.setAdapter(recentAdapter);

        loadHomeData();

        // Bottom Navigation Premium
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) return true;
                if (itemId == R.id.nav_search) {
                    startActivity(new Intent(this, CategoryActivity.class));
                    return true;
                } else if (itemId == R.id.nav_exams) {
                    Intent intent = new Intent(this, CategoryActivity.class);
                    intent.putExtra("isExamMode", true);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_social) {
                    startActivity(new Intent(this, SocialActivity.class));
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    return true;
                }
                return false;
            });
        }

        // Listeners Categories
        findViewById(R.id.btnCategoryCode).setOnClickListener(v -> startQuiz("Code de la Route"));
        findViewById(R.id.btnCategoryHistory).setOnClickListener(v -> startQuiz("Histoire"));
        findViewById(R.id.btnCategoryScience).setOnClickListener(v -> startQuiz("Science"));

        // Tools Premium - Synchronisation des IDs
        MaterialButton btnStats = findViewById(R.id.btnHomeStats);
        MaterialButton btnGPS = findViewById(R.id.btnHomeGPS);

        if (btnStats != null) {
            btnStats.setOnClickListener(v -> startActivity(new Intent(this, StatisticsActivity.class)));
        }
        if (btnGPS != null) {
            btnGPS.setOnClickListener(v -> startActivity(new Intent(this, SocialActivity.class)));
        }
        
        findViewById(R.id.btnStartQuickQuiz).setOnClickListener(v -> startQuiz("Général"));
        
        MaterialCardView cvProfile = findViewById(R.id.cvProfileHeader);
        if (cvProfile != null) {
            cvProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        }

        // Assistant IA (Chatbot)
        ExtendedFloatingActionButton fabChatAI = findViewById(R.id.fabChatAI);
        if (fabChatAI != null) {
            fabChatAI.setOnClickListener(v -> startActivity(new Intent(this, ChatAIActivity.class)));
        }
    }

    private void startQuiz(String category) {
        Intent intent = new Intent(this, Quiz1.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }

    private void loadHomeData() {
        Cursor cursor = db.getRecentScores(1, userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            tvLastScore.setText((cursor.getInt(1) * 20) + "%");
            cursor.close();
        } else {
            tvLastScore.setText("0%");
        }

        Cursor allScores = db.getAllScores(userEmail);
        int total = allScores != null ? allScores.getCount() : 0;
        if (allScores != null) allScores.close();
        
        int progress = Math.min(total * 10, 100);
        if (progressBar != null) progressBar.setProgress(progress);
        if (tvProgressPercent != null) tvProgressPercent.setText(progress + "% complété");

        recentScoresList.clear();
        Cursor listCursor = db.getRecentScores(5, userEmail);
        if (listCursor != null && listCursor.moveToFirst()) {
            do {
                recentScoresList.add(new RecentScore(listCursor.getString(2), listCursor.getInt(1), listCursor.getString(4)));
            } while (listCursor.moveToNext());
            listCursor.close();
        }
        recentAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHomeData();
        if (bottomNavigationView != null) bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }
}
