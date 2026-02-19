package com.example.ara;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ThemeActivity extends AppCompatActivity {

    private TextView textViewTheory;
    private TextView textViewProgressTitle;
    private TextView textViewProgressPercentage;
    private ProgressBar progressBarTopic;
    private Button buttonGoToTest;
    private Button buttonMarkAsRead;
    private ScrollView scrollViewTheory;

    private String topicName;
    private String topicTheory;
    private ProgressManager progressManager;
    private ProgressManager.TopicProgress topicProgress;

    private boolean isTheoryRead = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme);

        // Получаем данные из Intent
        topicName = getIntent().getStringExtra("topic_name");
        topicTheory = getIntent().getStringExtra("topic_theory");

        // Инициализируем менеджер прогресса
        progressManager = new ProgressManager(this);
        topicProgress = progressManager.getTopicProgress(topicName);

        // Устанавливаем заголовок
        setTitle(topicName);

        // Инициализация элементов
        initializeViews();

        // Отображаем теорию
        displayTheory();

        // Обновляем отображение прогресса
        updateProgressDisplay();

        // Настройка кнопок
        setupButtons();

        // Отслеживание прокрутки для отметки о прочтении
        setupScrollListener();
    }

    private void initializeViews() {
        textViewTheory = findViewById(R.id.text_view_theory);
        textViewProgressTitle = findViewById(R.id.text_view_progress_title);
        textViewProgressPercentage = findViewById(R.id.text_view_progress_percentage);
        progressBarTopic = findViewById(R.id.progress_bar_topic);
        buttonGoToTest = findViewById(R.id.button_go_to_test);
        buttonMarkAsRead = findViewById(R.id.button_mark_as_read);
        scrollViewTheory = findViewById(R.id.scroll_view_theory);
    }

    private void displayTheory() {
        if (topicTheory != null) {
            textViewTheory.setText(topicTheory);
        } else {
            textViewTheory.setText("Теоретический материал временно отсутствует");
        }
    }

    private void updateProgressDisplay() {
        int overallProgress = topicProgress.getOverallProgress();

        // Обновляем текст прогресса
        String progressText = "Общий прогресс: " + overallProgress + "%";
        textViewProgressPercentage.setText(progressText);

        // Обновляем ProgressBar
        progressBarTopic.setProgress(overallProgress);

        // Меняем цвет в зависимости от прогресса
        if (overallProgress >= 80) {
            progressBarTopic.setProgressTintList(ContextCompat.getColorStateList(this, android.R.color.holo_green_dark));
        } else if (overallProgress >= 50) {
            progressBarTopic.setProgressTintList(ContextCompat.getColorStateList(this, android.R.color.holo_orange_dark));
        } else {
            progressBarTopic.setProgressTintList(ContextCompat.getColorStateList(this, android.R.color.holo_red_dark));
        }

        // Обновляем статус кнопки "Отметить как прочитанное"
        if (topicProgress.isTheoryRead()) {
            buttonMarkAsRead.setText("Теория прочитана ✓");
            buttonMarkAsRead.setEnabled(false);
            buttonMarkAsRead.setAlpha(0.6f);
        } else {
            buttonMarkAsRead.setText("Отметить теорию как прочитанную");
            buttonMarkAsRead.setEnabled(true);
            buttonMarkAsRead.setAlpha(1.0f);
        }

        // Обновляем текст с деталями прогресса
        String detailsText = "Теория: " + (topicProgress.isTheoryRead() ? "✓" : "✗") +
                " | Лучший результат теста: " + topicProgress.getBestTestScore() + "%" +
                " | Тестов пройдено: " + topicProgress.getTestsCompleted();
        textViewProgressTitle.setText(detailsText);
    }

    private void setupButtons() {
        buttonGoToTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ThemeActivity.this, TestActivity.class);
                intent.putExtra("topic_name", topicName);
                startActivityForResult(intent, 1); // Используем startActivityForResult чтобы получить результат
            }
        });

        buttonMarkAsRead.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                markTheoryAsRead();
            }
        });
    }

    private void markTheoryAsRead() {
        progressManager.markTheoryAsRead(topicName);
        topicProgress = progressManager.getTopicProgress(topicName); // Обновляем данные
        updateProgressDisplay();

        Toast.makeText(this, "Теория отмечена как прочитанная! +50% к прогрессу", Toast.LENGTH_SHORT).show();

        // Анимация прогресс бара
        animateProgressBar();
    }

    private void animateProgressBar() {
        final int targetProgress = topicProgress.getOverallProgress();
        final int currentProgress = progressBarTopic.getProgress();

        if (currentProgress < targetProgress) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    int newProgress = currentProgress + 5;
                    if (newProgress > targetProgress) {
                        newProgress = targetProgress;
                    }
                    progressBarTopic.setProgress(newProgress);

                    if (newProgress < targetProgress) {
                        animateProgressBar();
                    }
                }
            }, 50);
        }
    }

    private void setupScrollListener() {
        scrollViewTheory.getViewTreeObserver().addOnScrollChangedListener(() -> {
            // Проверяем, достиг ли пользователь конца теории
            View view = scrollViewTheory.getChildAt(scrollViewTheory.getChildCount() - 1);
            int diff = (view.getBottom() - (scrollViewTheory.getHeight() + scrollViewTheory.getScrollY()));

            // Если пользователь проскроллил до конца и теория еще не отмечена как прочитанная
            if (diff <= 10 && !topicProgress.isTheoryRead()) {
                // Показываем подсказку
                Toast.makeText(this, "Вы дочитали до конца! Не забудьте отметить теорию как прочитанную",
                        Toast.LENGTH_LONG).show();

                // Подсвечиваем кнопку
                buttonMarkAsRead.setBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Получаем результат теста
            int scorePercent = data.getIntExtra("score_percent", 0);

            // Сохраняем результат
            progressManager.saveTestResult(topicName, scorePercent);
            topicProgress = progressManager.getTopicProgress(topicName); // Обновляем данные
            updateProgressDisplay();

            // Поздравляем с результатом
            String message;
            if (scorePercent == 100 && topicProgress.isTheoryRead()) {
                message = "Поздравляем! Вы полностью освоили тему! 🎉";
            } else if (scorePercent == 100) {
                message = "Отличный результат! Осталось отметить теорию как прочитанную";
            } else if (scorePercent >= 80) {
                message = "Хороший результат! Продолжайте в том же духе!";
            } else {
                message = "Попробуйте еще раз, у вас обязательно получится!";
            }

            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }
}