package com.example.ara;

import java.io.Serializable;
import java.util.List;

public class Question implements Serializable { // Добавьте implements Serializable
    private String questionText;
    private List<String> options;
    private int correctAnswerIndex;
    private String explanation;
    private String topic;

    public Question(String questionText, List<String> options, int correctAnswerIndex, String explanation, String topic) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswerIndex = correctAnswerIndex;
        this.explanation = explanation;
        this.topic = topic;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getTopic() {
        return topic;
    }
}