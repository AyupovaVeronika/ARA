package com.example.ara;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class ProgressManager {
    private static final String PREF_NAME = "TopicProgress";
    private static final String KEY_PROGRESS = "progress_data";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public ProgressManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Класс для хранения прогресса по теме
    public static class TopicProgress {
        private boolean theoryRead;
        private int bestTestScore; // в процентах
        private int testsCompleted;

        public TopicProgress() {
            this.theoryRead = false;
            this.bestTestScore = 0;
            this.testsCompleted = 0;
        }

        public boolean isTheoryRead() {
            return theoryRead;
        }

        public void setTheoryRead(boolean theoryRead) {
            this.theoryRead = theoryRead;
        }

        public int getBestTestScore() {
            return bestTestScore;
        }

        public void setBestTestScore(int bestTestScore) {
            if (bestTestScore > this.bestTestScore) {
                this.bestTestScore = bestTestScore;
            }
        }

        public int getTestsCompleted() {
            return testsCompleted;
        }

        public void incrementTestsCompleted() {
            this.testsCompleted++;
        }

        // Вычисление общего прогресса по теме (100% = теория прочитана + тест на 100%)
        public int getOverallProgress() {
            int progress = 0;
            if (theoryRead) {
                progress += 50; // Теория дает 50%
            }
            progress += (bestTestScore * 50) / 100; // Тест дает до 50% в зависимости от результата
            return progress;
        }
    }

    // Сохранить прогресс по теме
    public void saveTopicProgress(String topicName, TopicProgress progress) {
        Map<String, TopicProgress> allProgress = getAllProgress();
        allProgress.put(topicName, progress);
        String json = gson.toJson(allProgress);
        sharedPreferences.edit().putString(KEY_PROGRESS, json).apply();
    }

    // Получить прогресс по теме
    public TopicProgress getTopicProgress(String topicName) {
        Map<String, TopicProgress> allProgress = getAllProgress();
        if (allProgress.containsKey(topicName)) {
            return allProgress.get(topicName);
        } else {
            return new TopicProgress();
        }
    }

    // Отметить, что теория прочитана
    public void markTheoryAsRead(String topicName) {
        TopicProgress progress = getTopicProgress(topicName);
        progress.setTheoryRead(true);
        saveTopicProgress(topicName, progress);
    }

    // Сохранить результат теста
    public void saveTestResult(String topicName, int scorePercent) {
        TopicProgress progress = getTopicProgress(topicName);
        progress.setBestTestScore(scorePercent);
        progress.incrementTestsCompleted();
        saveTopicProgress(topicName, progress);
    }

    // Получить весь прогресс (теперь public, чтобы использовать в HistoryActivity)
    public Map<String, TopicProgress> getAllProgress() {
        String json = sharedPreferences.getString(KEY_PROGRESS, "");
        if (json.isEmpty()) {
            return new HashMap<>();
        }
        Type type = new TypeToken<Map<String, TopicProgress>>(){}.getType();
        return gson.fromJson(json, type);
    }

    // Сбросить прогресс по теме
    public void resetProgress(String topicName) {
        Map<String, TopicProgress> allProgress = getAllProgress();
        allProgress.remove(topicName);
        String json = gson.toJson(allProgress);
        sharedPreferences.edit().putString(KEY_PROGRESS, json).apply();
    }

    // Получить все темы с прогрессом в процентах
    public Map<String, Integer> getAllTopicsProgress() {
        Map<String, TopicProgress> allProgress = getAllProgress();
        Map<String, Integer> progressPercentages = new HashMap<>();

        for (Map.Entry<String, TopicProgress> entry : allProgress.entrySet()) {
            progressPercentages.put(entry.getKey(), entry.getValue().getOverallProgress());
        }

        return progressPercentages;
    }

    // Проверить, есть ли прогресс по теме
    public boolean hasProgress(String topicName) {
        return getAllProgress().containsKey(topicName);
    }

    // Получить количество тем с прогрессом
    public int getTopicsWithProgressCount() {
        return getAllProgress().size();
    }

    // Удалить весь прогресс (для отладки)
    public void clearAllProgress() {
        sharedPreferences.edit().clear().apply();
    }
}