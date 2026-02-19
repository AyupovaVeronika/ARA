package com.example.ara;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import java.util.List;

public class TopicsAdapter extends ArrayAdapter<String> {

    private Context context;
    private List<String> topics;
    private ProgressManager progressManager;

    public TopicsAdapter(Context context, List<String> topics, ProgressManager progressManager) {
        super(context, R.layout.item_topic, topics);
        this.context = context;
        this.topics = topics;
        this.progressManager = progressManager;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.item_topic, parent, false);
        }

        String topicName = topics.get(position);
        ProgressManager.TopicProgress progress = progressManager.getTopicProgress(topicName);
        int overallProgress = progress.getOverallProgress();

        TextView textViewTopicName = convertView.findViewById(R.id.text_view_topic_name);
        TextView textViewProgress = convertView.findViewById(R.id.text_view_progress);
        ProgressBar progressBar = convertView.findViewById(R.id.progress_bar_topic_item);
        TextView textViewStatus = convertView.findViewById(R.id.text_view_status);

        textViewTopicName.setText(topicName);
        textViewProgress.setText(overallProgress + "%");
        progressBar.setProgress(overallProgress);

        // Устанавливаем цвет прогресс-бара в зависимости от прогресса
        if (overallProgress >= 80) {
            progressBar.setProgressTintList(ContextCompat.getColorStateList(context, android.R.color.holo_green_dark));
            textViewStatus.setText("🌟 Отлично");
            textViewStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
        } else if (overallProgress >= 50) {
            progressBar.setProgressTintList(ContextCompat.getColorStateList(context, android.R.color.holo_orange_dark));
            textViewStatus.setText("📚 В процессе");
            textViewStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
        } else if (overallProgress > 0) {
            progressBar.setProgressTintList(ContextCompat.getColorStateList(context, android.R.color.holo_blue_dark));
            textViewStatus.setText("📖 Начато");
            textViewStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_blue_dark));
        } else {
            progressBar.setProgressTintList(ContextCompat.getColorStateList(context, android.R.color.darker_gray));
            textViewStatus.setText("⏳ Не начато");
            textViewStatus.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
        }

        return convertView;
    }
}