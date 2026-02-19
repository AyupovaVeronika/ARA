package com.example.ara;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestActivity extends AppCompatActivity {

    private TextView textViewQuestion, textViewQuestionNumber;
    private RadioGroup radioGroupOptions;
    private RadioButton radioButton1, radioButton2, radioButton3, radioButton4;
    private Button buttonNext, buttonFinish;

    private List<Question> questions;
    private List<UserAnswer> userAnswers;
    private int currentQuestionIndex = 0;
    private String currentTopic;
    private boolean isTestFinished = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        currentTopic = getIntent().getStringExtra("topic_name");
        setTitle("Тест по теме: " + currentTopic);

        initializeViews();
        initializeQuestions();
        loadQuestion();

        setupListeners();
    }

    private void initializeViews() {
        textViewQuestion = findViewById(R.id.text_view_question);
        textViewQuestionNumber = findViewById(R.id.text_view_question_number);
        radioGroupOptions = findViewById(R.id.radio_group_options);
        radioButton1 = findViewById(R.id.radio_button_1);
        radioButton2 = findViewById(R.id.radio_button_2);
        radioButton3 = findViewById(R.id.radio_button_3);
        radioButton4 = findViewById(R.id.radio_button_4);
        buttonNext = findViewById(R.id.button_next);
        buttonFinish = findViewById(R.id.button_finish);
    }

    private void initializeQuestions() {
        questions = QuestionBank.getQuestionsForTopic(currentTopic);
        userAnswers = new ArrayList<>();

        // Проверка, что вопросы загружены
        if (questions.isEmpty()) {
            // Если нет вопросов для темы, добавляем тестовый вопрос
            questions.add(new Question(
                    "Вопросы по теме " + currentTopic + " временно отсутствуют",
                    Arrays.asList("Вернуться", "Повторить", "Выбрать другую тему", "Выйти"),
                    0,
                    "Пожалуйста, выберите другую тему",
                    currentTopic
            ));
        }
    }

    private void loadQuestion() {
        if (currentQuestionIndex < questions.size()) {
            Question currentQuestion = questions.get(currentQuestionIndex);

            textViewQuestionNumber.setText("Вопрос " + (currentQuestionIndex + 1) + " из " + questions.size());
            textViewQuestion.setText(currentQuestion.getQuestionText());

            List<String> options = currentQuestion.getOptions();
            radioButton1.setText(options.get(0));
            radioButton2.setText(options.get(1));
            radioButton3.setText(options.get(2));
            radioButton4.setText(options.get(3));

            radioGroupOptions.clearCheck();

            // Обновляем видимость кнопок
            if (currentQuestionIndex == questions.size() - 1) {
                buttonNext.setVisibility(View.GONE);
                buttonFinish.setVisibility(View.VISIBLE);
            } else {
                buttonNext.setVisibility(View.VISIBLE);
                buttonFinish.setVisibility(View.GONE);
            }
        }
    }

    private void setupListeners() {
        buttonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAnswer();
                if (!isTestFinished) {
                    currentQuestionIndex++;
                    loadQuestion();
                }
            }
        });

        buttonFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAnswer();
                if (!isTestFinished) {
                    isTestFinished = true;
                    goToResults();
                }
            }
        });
    }

    private void saveAnswer() {
        int selectedId = radioGroupOptions.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Пожалуйста, выберите ответ", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRadioButton = findViewById(selectedId);
        int selectedIndex = radioGroupOptions.indexOfChild(selectedRadioButton);

        Question currentQuestion = questions.get(currentQuestionIndex);
        boolean isCorrect = (selectedIndex == currentQuestion.getCorrectAnswerIndex());

        userAnswers.add(new UserAnswer(currentQuestion, selectedIndex, isCorrect));
    }

    private void goToResults() {
        // Подсчет правильных ответов
        int correctCount = 0;
        for (UserAnswer answer : userAnswers) {
            if (answer.isCorrect()) {
                correctCount++;
            }
        }

        int scorePercent = (correctCount * 100) / questions.size();

        Intent intent = new Intent(TestActivity.this, ResultTestActivity.class);

        // Важно: используем putExtra с правильным ключом
        intent.putExtra("user_answers", new ArrayList<>(userAnswers)); // Это работает благодаря Serializable
        intent.putExtra("topic_name", currentTopic);
        intent.putExtra("total_questions", questions.size());
        intent.putExtra("score_percent", scorePercent);

        // Отправляем результат обратно в ThemeActivity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("score_percent", scorePercent);
        setResult(RESULT_OK, resultIntent);

        startActivity(intent);
        finish();
    }
}