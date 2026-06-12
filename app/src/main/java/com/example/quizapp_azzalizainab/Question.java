package com.example.quizapp_azzalizainab;

public class Question {
    private String text;
    private String optionA;
    private String optionB;
    private String correctAnswer;
    private String imagePath; // Resource name or URL

    public Question(String text, String optionA, String optionB, String correctAnswer, String imagePath) {
        this.text = text;
        this.optionA = optionA;
        this.optionB = optionB;
        this.correctAnswer = correctAnswer;
        this.imagePath = imagePath;
    }

    public String getText() { return text; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getCorrectAnswer() { return correctAnswer; }
    public String getImagePath() { return imagePath; }
}
