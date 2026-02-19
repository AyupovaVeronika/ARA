package com.example.ara;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class ResultTestActivity extends AppCompatActivity {

    private TextView textViewScore, textViewTopic;
    private LinearLayout linearLayoutAnswers;
    private Button buttonBackToTopics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result_test);

        // Получаем данные из Intent
        ArrayList<UserAnswer> userAnswers = (ArrayList<UserAnswer>) getIntent().getSerializableExtra("user_answers");
        String topicName = getIntent().getStringExtra("topic_name");
        int totalQuestions = getIntent().getIntExtra("total_questions", 0);
        int scorePercent = getIntent().getIntExtra("score_percent", 0);

        initializeViews();

        setTitle("Результаты теста");
        textViewTopic.setText("Тема: " + topicName);

        // Подсчет правильных ответов (можно использовать переданный scorePercent)
        int correctCount = (scorePercent * totalQuestions) / 100;

        // Отображение общего результата
        DecimalFormat df = new DecimalFormat("#.##");
        textViewScore.setText(String.format("Правильных ответов: %d из %d ( %s%% )",
                correctCount, totalQuestions, df.format(scorePercent)));

        // Отображение разбора каждого вопроса
        if (userAnswers != null) {
            displayAnswerAnalysis(userAnswers);
        }

        buttonBackToTopics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void initializeViews() {
        textViewScore = findViewById(R.id.text_view_score);
        textViewTopic = findViewById(R.id.text_view_topic);
        linearLayoutAnswers = findViewById(R.id.linear_layout_answers);
        buttonBackToTopics = findViewById(R.id.button_back_to_topics);
    }

    private void displayAnswerAnalysis(ArrayList<UserAnswer> userAnswers) {
        for (int i = 0; i < userAnswers.size(); i++) {
            UserAnswer answer = userAnswers.get(i);
            Question question = answer.getQuestion();

            // Создаем контейнер для одного вопроса
            LinearLayout questionLayout = new LinearLayout(this);
            questionLayout.setOrientation(LinearLayout.VERTICAL);
            questionLayout.setPadding(16, 16, 16, 16);

            // Устанавливаем фон в зависимости от правильности ответа
            if (answer.isCorrect()) {
                questionLayout.setBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
            } else {
                questionLayout.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 8);
            questionLayout.setLayoutParams(params);

            // Номер вопроса
            TextView textViewQuestionNumber = new TextView(this);
            textViewQuestionNumber.setText("Вопрос " + (i + 1));
            textViewQuestionNumber.setTextSize(18);
            textViewQuestionNumber.setTypeface(null, android.graphics.Typeface.BOLD);
            textViewQuestionNumber.setTextColor(getResources().getColor(android.R.color.black));

            // Текст вопроса
            TextView textViewQuestion = new TextView(this);
            textViewQuestion.setText(question.getQuestionText());
            textViewQuestion.setTextSize(16);
            textViewQuestion.setTextColor(getResources().getColor(android.R.color.black));
            textViewQuestion.setPadding(0, 8, 0, 8);

            // Ответ пользователя
            TextView textViewUserAnswer = new TextView(this);
            String userAnswerText = "Ваш ответ: " + question.getOptions().get(answer.getSelectedAnswerIndex());
            if (answer.isCorrect()) {
                userAnswerText += " ✓";
            } else {
                userAnswerText += " ✗";
            }
            textViewUserAnswer.setText(userAnswerText);
            textViewUserAnswer.setTextSize(16);
            textViewUserAnswer.setTextColor(getResources().getColor(android.R.color.black));

            // Правильный ответ (если ответ неверный)
            TextView textViewCorrectAnswer = new TextView(this);
            if (!answer.isCorrect()) {
                String correctAnswerText = "Правильный ответ: " +
                        question.getOptions().get(question.getCorrectAnswerIndex());
                textViewCorrectAnswer.setText(correctAnswerText);
                textViewCorrectAnswer.setTextSize(16);
                textViewCorrectAnswer.setTextColor(getResources().getColor(android.R.color.black));
                textViewCorrectAnswer.setTypeface(null, android.graphics.Typeface.BOLD);
            }

            // Разбор ошибки
            TextView textViewExplanation = new TextView(this);
            textViewExplanation.setText("Разбор: " + question.getExplanation());
            textViewExplanation.setTextSize(14);
            textViewExplanation.setTextColor(getResources().getColor(android.R.color.darker_gray));
            textViewExplanation.setPadding(0, 8, 0, 0);

            // Добавляем все TextView в контейнер
            questionLayout.addView(textViewQuestionNumber);
            questionLayout.addView(textViewQuestion);
            questionLayout.addView(textViewUserAnswer);
            if (!answer.isCorrect()) {
                questionLayout.addView(textViewCorrectAnswer);
            }
            questionLayout.addView(textViewExplanation);

            // Добавляем контейнер в основной LinearLayout
            linearLayoutAnswers.addView(questionLayout);
        }
    }
}