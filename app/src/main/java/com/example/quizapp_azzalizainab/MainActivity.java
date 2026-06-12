package com.example.quizapp_azzalizainab;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    EditText etLogin, etPassword;
    Button bLogin;
    TextView tvRegister;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_main);

            mAuth = FirebaseAuth.getInstance();

            // Si déjà connecté
            if (mAuth.getCurrentUser() != null) {
                startActivity(new Intent(MainActivity.this, HomeActivity.class));
                finish();
                return;
            }

            etLogin = findViewById(R.id.etLogin);
            etPassword = findViewById(R.id.etPassword);
            bLogin = findViewById(R.id.bLogin);
            tvRegister = findViewById(R.id.tvRegister);

            if (bLogin != null) {
                bLogin.setOnClickListener(view -> {
                    String email = etLogin.getText().toString().trim();
                    String password = etPassword.getText().toString().trim();

                    if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                        Toast.makeText(MainActivity.this, "Champs vides", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    mAuth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener(this, task -> {
                                if (task.isSuccessful()) {
                                    startActivity(new Intent(MainActivity.this, HomeActivity.class));
                                    finish();
                                } else {
                                    Toast.makeText(MainActivity.this, "Erreur : " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                });
            }

            if (tvRegister != null) {
                tvRegister.setOnClickListener(v -> {
                    startActivity(new Intent(MainActivity.this, Register.class));
                });
            }

        } catch (Exception e) {
            Toast.makeText(this, "Erreur au démarrage", Toast.LENGTH_LONG).show();
        }
    }
}
