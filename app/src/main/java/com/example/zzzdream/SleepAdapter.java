package com.example.zzzdream;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class SleepAdapter extends RecyclerView.Adapter<SleepAdapter.SleepViewHolder> {

    private List<SleepRecord> sleepRecords;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(SleepRecord sleepRecord);
    }

    public SleepAdapter(List<SleepRecord> sleepRecords) {
        this.sleepRecords = sleepRecords;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public SleepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sleep_record, parent, false);
        return new SleepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SleepViewHolder holder, int position) {
        SleepRecord record = sleepRecords.get(position);
        holder.bind(record);

        // Обработка клика по элементу
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return sleepRecords.size();
    }

    static class SleepViewHolder extends RecyclerView.ViewHolder {
        private TextView dateText, durationText, timeText, notesText;
        private RatingBar qualityRating;

        public SleepViewHolder(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.dateText);
            durationText = itemView.findViewById(R.id.durationText);
            timeText = itemView.findViewById(R.id.timeText);
            notesText = itemView.findViewById(R.id.notesText);
            qualityRating = itemView.findViewById(R.id.qualityRating);
        }

        public void bind(SleepRecord record) {
            // Дата
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            dateText.setText(dateFormat.format(record.getCreatedAt()));

            // Продолжительность
            int hours = (int) record.getDuration();
            int minutes = (int) ((record.getDuration() - hours) * 60);
            durationText.setText(String.format(Locale.getDefault(), "%dч %02dм", hours, minutes));

            // Время сна
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String sleepTime = timeFormat.format(record.getSleepTime());
            String wakeTime = timeFormat.format(record.getWakeTime());
            timeText.setText(sleepTime + " - " + wakeTime);

            // Качество
            qualityRating.setRating((float) record.getQuality());

            // Комментарии
            if (record.getNotes() != null && !record.getNotes().isEmpty()) {
                notesText.setText(record.getNotes());
                notesText.setVisibility(View.VISIBLE);
            } else {
                notesText.setVisibility(View.GONE);
            }
        }
    }
}