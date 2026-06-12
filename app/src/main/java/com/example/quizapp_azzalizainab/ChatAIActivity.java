package com.example.quizapp_azzalizainab;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class ChatAIActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private ChatAdapter adapter;
    private List<ChatMessage> messageList;
    private EditText etMessage;
    private FloatingActionButton btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_ai);

        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        rvChat.setLayoutManager(new LinearLayoutManager(this));
        rvChat.setAdapter(adapter);

        // Message de bienvenue
        addBotMessage("Bonjour ! Je suis votre assistant IA. Posez-moi n'importe quelle question sur vos révisions ou sur l'application.");

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                addUserMessage(text);
                etMessage.setText("");
                simulateBotResponse(text);
            }
        });
    }

    private void addUserMessage(String message) {
        messageList.add(new ChatMessage(message, true));
        adapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);
    }

    private void addBotMessage(String message) {
        messageList.add(new ChatMessage(message, false));
        adapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);
    }

    private void simulateBotResponse(String userText) {
        // Simulation d'une IA (Peut être remplacé par un appel API Gemini/OpenAI)
        new Handler().postDelayed(() -> {
            String response;
            String query = userText.toLowerCase();
            
            if (query.contains("quiz") || query.contains("examen")) {
                response = "Pour réussir vos examens, je vous conseille de réviser régulièrement la catégorie 'Histoire' et 'Science'. N'oubliez pas que le mode examen utilise votre caméra pour garantir l'intégrité de l'épreuve !";
            } else if (query.contains("aide") || query.contains("help")) {
                response = "Je suis là pour vous aider. Vous pouvez explorer les thèmes, suivre votre progression sur l'accueil, ou retrouver des amis sur la carte GPS.";
            } else if (query.contains("bonjour") || query.contains("salut")) {
                response = "Bonjour ! Prêt pour un nouveau défi aujourd'hui ?";
            } else {
                response = "C'est une excellente question. En tant qu'IA de QuizApp, je vous suggère de continuer à pratiquer pour améliorer votre score de " + userText.length() + "% !";
            }
            addBotMessage(response);
        }, 1000);
    }
}
