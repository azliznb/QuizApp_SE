package com.example.quizapp_azzalizainab;

public class RecentScore {
    private String category;
    private int score;
    private String date;

    public RecentScore(String category, int score, String date) {
        this.category = category;
        this.score = score;
        this.date = date;
    }

    public String getCategory() { return category; }
    public int getScore() { return score * 20; } // Convert to percentage if score is out of 5
    public String getDate() { return date; }
}
