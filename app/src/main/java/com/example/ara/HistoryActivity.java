package com.example.ara;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout linearLayoutHistory;
    private TextView textViewEmptyHistory;
    private Button buttonBackToHome;
    private ProgressManager progressManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Инициализация
        linearLayoutHistory = findViewById(R.id.linear_layout_history);
        textViewEmptyHistory = findViewById(R.id.text_view_empty_history);
        buttonBackToHome = findViewById(R.id.button_back_to_home);
        progressManager = new ProgressManager(this);

        setTitle("История освоения тем");

        // Загружаем историю
        loadHistory();

        // Кнопка возврата на главный экран
        buttonBackToHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadHistory() {
        // Получаем прогресс по всем темам
        Map<String, ProgressManager.TopicProgress> allProgress = progressManager.getAllProgress();

        if (allProgress.isEmpty()) {
            // Если нет истории, показываем сообщение
            textViewEmptyHistory.setVisibility(View.VISIBLE);
            linearLayoutHistory.setVisibility(View.GONE);
        } else {
            // Если есть история, скрываем сообщение и показываем список
            textViewEmptyHistory.setVisibility(View.GONE);
            linearLayoutHistory.setVisibility(View.VISIBLE);

            // Очищаем контейнер перед добавлением новых элементов
            linearLayoutHistory.removeAllViews();

            // Для каждой темы создаем карточку
            for (Map.Entry<String, ProgressManager.TopicProgress> entry : allProgress.entrySet()) {
                String topicName = entry.getKey();
                ProgressManager.TopicProgress progress = entry.getValue();

                // Создаем карточку темы
                View topicCard = createTopicCard(topicName, progress);
                linearLayoutHistory.addView(topicCard);

                // Добавляем разделитель
                if (!isLastTopic(topicName, allProgress)) {
                    View divider = createDivider();
                    linearLayoutHistory.addView(divider);
                }
            }
        }
    }

    private View createTopicCard(String topicName, ProgressManager.TopicProgress progress) {
        // Создаем основной контейнер
        LinearLayout cardLayout = new LinearLayout(this);
        cardLayout.setOrientation(LinearLayout.VERTICAL);
        cardLayout.setPadding(24, 24, 24, 24);
        cardLayout.setBackgroundResource(android.R.drawable.editbox_background);

        // Устанавливаем отступы
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(0, 8, 0, 8);
        cardLayout.setLayoutParams(layoutParams);

        // Название темы
        TextView textViewTopicName = new TextView(this);
        textViewTopicName.setText(topicName);
        textViewTopicName.setTextSize(20);
        textViewTopicName.setTypeface(null, android.graphics.Typeface.BOLD);
        textViewTopicName.setTextColor(ContextCompat.getColor(this, R.color.orange));
        textViewTopicName.setPadding(0, 0, 0, 16);

        // Статистика
        LinearLayout statsLayout = new LinearLayout(this);
        statsLayout.setOrientation(LinearLayout.HORIZONTAL);
        statsLayout.setPadding(0, 0, 0, 16);

        // Общий прогресс
        LinearLayout progressLayout = createStatItem(
                "Общий прогресс",
                progress.getOverallProgress() + "%",
                getProgressColor(progress.getOverallProgress())
        );

        // Теория
        LinearLayout theoryLayout = createStatItem(
                "Теория",
                progress.isTheoryRead() ? "✓ Прочитано" : "✗ Не прочитано",
                progress.isTheoryRead() ?
                        ContextCompat.getColor(this, android.R.color.holo_green_dark) :
                        ContextCompat.getColor(this, android.R.color.holo_red_dark)
        );

        // Лучший результат теста
        LinearLayout testLayout = createStatItem(
                "Лучший тест",
                progress.getBestTestScore() + "%",
                getScoreColor(progress.getBestTestScore())
        );

        // Количество пройденных тестов
        LinearLayout testsCountLayout = createStatItem(
                "Тестов пройдено",
                String.valueOf(progress.getTestsCompleted()),
                ContextCompat.getColor(this, R.color.orange)
        );

        // Добавляем статистику в горизонтальный контейнер
        statsLayout.addView(progressLayout);
        statsLayout.addView(theoryLayout);
        statsLayout.addView(testLayout);
        statsLayout.addView(testsCountLayout);

        // Прогресс-бар
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                40
        ));
        progressBar.setMax(100);
        progressBar.setProgress(progress.getOverallProgress());
        progressBar.setProgressTintList(ContextCompat.getColorStateList(this,
                getProgressColorResource(progress.getOverallProgress())));

        // Дата последнего взаимодействия (можно добавить если сохраняете)
        TextView textViewLastActive = new TextView(this);
        textViewLastActive.setText("Последнее посещение: " + getCurrentDateTime());
        textViewLastActive.setTextSize(12);
        textViewLastActive.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        textViewLastActive.setPadding(0, 16, 0, 0);

        // Кнопка "Продолжить изучение"
        Button buttonContinue = new Button(this);
        buttonContinue.setText("Продолжить изучение");
        buttonContinue.setTextSize(14);
        buttonContinue.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.orange));
        buttonContinue.setTextColor(ContextCompat.getColor(this, android.R.color.white));

        // Устанавливаем отступы для кнопки
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        buttonParams.setMargins(0, 16, 0, 0);
        buttonContinue.setLayoutParams(buttonParams);

        // Обработчик нажатия на кнопку
        buttonContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HistoryActivity.this, ThemeActivity.class);
                intent.putExtra("topic_name", topicName);
                intent.putExtra("topic_theory", getTheoryForTopic(topicName));
                startActivity(intent);
            }
        });

        // Собираем все вместе
        cardLayout.addView(textViewTopicName);
        cardLayout.addView(statsLayout);
        cardLayout.addView(progressBar);
        cardLayout.addView(textViewLastActive);
        cardLayout.addView(buttonContinue);

        return cardLayout;
    }

    private LinearLayout createStatItem(String label, String value, int color) {
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1 // вес для равномерного распределения
        );
        params.setMargins(4, 0, 4, 0);
        itemLayout.setLayoutParams(params);

        TextView textViewLabel = new TextView(this);
        textViewLabel.setText(label);
        textViewLabel.setTextSize(12);
        textViewLabel.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        textViewLabel.setPadding(0, 0, 0, 4);

        TextView textViewValue = new TextView(this);
        textViewValue.setText(value);
        textViewValue.setTextSize(16);
        textViewValue.setTypeface(null, android.graphics.Typeface.BOLD);
        textViewValue.setTextColor(color);

        itemLayout.addView(textViewLabel);
        itemLayout.addView(textViewValue);

        return itemLayout;
    }

    private View createDivider() {
        View divider = new View(this);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                2
        ));
        divider.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        return divider;
    }

    private boolean isLastTopic(String topicName, Map<String, ProgressManager.TopicProgress> allProgress) {
        int currentIndex = 0;
        int totalTopics = allProgress.size();
        for (String key : allProgress.keySet()) {
            if (key.equals(topicName)) {
                return currentIndex == totalTopics - 1;
            }
            currentIndex++;
        }
        return true;
    }

    private int getProgressColor(int progress) {
        if (progress >= 80) {
            return ContextCompat.getColor(this, android.R.color.holo_green_dark);
        } else if (progress >= 50) {
            return ContextCompat.getColor(this, android.R.color.holo_orange_dark);
        } else if (progress > 0) {
            return ContextCompat.getColor(this, android.R.color.holo_blue_dark);
        } else {
            return ContextCompat.getColor(this, android.R.color.darker_gray);
        }
    }

    private int getProgressColorResource(int progress) {
        if (progress >= 80) {
            return android.R.color.holo_green_dark;
        } else if (progress >= 50) {
            return android.R.color.holo_orange_dark;
        } else if (progress > 0) {
            return android.R.color.holo_blue_dark;
        } else {
            return android.R.color.darker_gray;
        }
    }

    private int getScoreColor(int score) {
        if (score >= 80) {
            return ContextCompat.getColor(this, android.R.color.holo_green_dark);
        } else if (score >= 50) {
            return ContextCompat.getColor(this, android.R.color.holo_orange_dark);
        } else {
            return ContextCompat.getColor(this, android.R.color.holo_red_dark);
        }
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String getTheoryForTopic(String topicName) {
        // Здесь должна быть загрузка теории для темы
        // Временно возвращаем заглушку
        switch (topicName) {
            case "Механика":
                return "МЕХАНИКА\n\n...";
            case "Молекулярная физика":
                return "МОЛЕКУЛЯРНАЯ ФИЗИКА\n\n...";
            case "Термодинамика":
                return "ТЕРМОДИНАМИКА\n\n...";
            case "Электродинамика":
                return "ЭЛЕКТРОДИНАМИКА\n\n...";
            case "Оптика":
                return "ОПТИКА\n\n...";
            case "Квантовая физика":
                return "КВАНТОВАЯ ФИЗИКА\n\n...";
            default:
                return "Теоретический материал по теме " + topicName;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем историю при возвращении на экран
        loadHistory();
    }
}