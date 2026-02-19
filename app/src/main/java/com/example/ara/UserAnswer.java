package com.example.ara;

import java.io.Serializable;

public class UserAnswer implements Serializable { // Добавьте implements Serializable
    private Question question;
    private int selectedAnswerIndex;
    private boolean isCorrect;

    public UserAnswer(Question question, int selectedAnswerIndex, boolean isCorrect) {
        this.question = question;
        this.selectedAnswerIndex = selectedAnswerIndex;
        this.isCorrect = isCorrect;
    }

    public Question getQuestion() {
        return question;
    }

    public int getSelectedAnswerIndex() {
        return selectedAnswerIndex;
    }

    public boolean isCorrect() {
        return isCorrect;
    }
}