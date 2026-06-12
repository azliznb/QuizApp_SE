package com.example.quizapp_azzalizainab;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    private RecyclerView rvCategories;
    private CategoryAdapter adapter;
    private List<Category> categoryList;
    private EditText etSearch;
    private TextView tvTitle;
    private BottomNavigationView bottomNavigationView;
    private boolean isExamMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        isExamMode = getIntent().getBooleanExtra("isExamMode", false);

        etSearch = findViewById(R.id.etSearchQuiz);
        rvCategories = findViewById(R.id.rvCategories);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        tvTitle = findViewById(R.id.tvCategoryTitle);
        
        if (isExamMode) {
            if (tvTitle != null) tvTitle.setText("Passer un Examen");
        }

        rvCategories.setLayoutManager(new LinearLayoutManager(this));

        initCategories();

        adapter = new CategoryAdapter(categoryList, category -> {
            Intent intent = new Intent(CategoryActivity.this, Quiz1.class);
            intent.putExtra("category", category.getName());
            intent.putExtra("isExam", isExamMode);
            startActivity(intent);
        });

        rvCategories.setAdapter(adapter);

        // Barre de Navigation
        bottomNavigationView.setSelectedItemId(isExamMode ? R.id.nav_exams : R.id.nav_search);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_search) {
                if (isExamMode) {
                    Intent intent = new Intent(this, CategoryActivity.class);
                    intent.putExtra("isExamMode", false);
                    startActivity(intent);
                    finish();
                }
                return true;
            } else if (itemId == R.id.nav_exams) {
                if (!isExamMode) {
                    Intent intent = new Intent(this, CategoryActivity.class);
                    intent.putExtra("isExamMode", true);
                    startActivity(intent);
                    finish();
                }
                return true;
            } else if (itemId == R.id.nav_social) {
                startActivity(new Intent(this, SocialActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });

        // Recherche dynamique
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void initCategories() {
        categoryList = new ArrayList<>();
        categoryList.add(new Category("Histoire", "Testez vos connaissances sur les grands événements.", R.drawable.baseline_lock_28));
        categoryList.add(new Category("Science", "Espace, Physique, Biologie... tout y est.", R.drawable.baseline_person_28));
        categoryList.add(new Category("Culture Générale", "Un mélange de tout pour les curieux.", R.drawable.baseline_mail_28));
        categoryList.add(new Category("Code de la Route", "Préparez votre permis avec nos tests.", R.drawable.baseline_lock_28));
        categoryList.add(new Category("Géographie", "Capitales, pays et monuments célèbres.", R.drawable.baseline_person_28));
    }
}
