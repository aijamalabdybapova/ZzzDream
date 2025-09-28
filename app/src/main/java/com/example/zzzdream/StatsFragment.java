package com.example.zzzdream;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.Locale;

public class StatsFragment extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView avgDurationText, avgQualityText, totalRecordsText, bestSleepText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews(view);
        loadStatistics();

        return view;
    }

    private void initViews(View view) {
        avgDurationText = view.findViewById(R.id.avgDurationText);
        avgQualityText = view.findViewById(R.id.avgQualityText);
        totalRecordsText = view.findViewById(R.id.totalRecordsText);
        bestSleepText = view.findViewById(R.id.bestSleepText);
    }

    private void loadStatistics() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        db.collection("sleep_records")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalRecords = queryDocumentSnapshots.size();
                    double totalDuration = 0;
                    double totalQuality = 0;
                    double bestQuality = 0;

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Double duration = document.getDouble("duration");
                        Double quality = document.getDouble("quality");

                        if (duration != null) {
                            totalDuration += duration;
                        }
                        if (quality != null) {
                            totalQuality += quality;
                            if (quality > bestQuality) {
                                bestQuality = quality;
                            }
                        }
                    }

                    // Обновляем UI
                    if (totalRecords > 0) {
                        double avgDuration = totalDuration / totalRecords;
                        double avgQuality = totalQuality / totalRecords;

                        int avgHours = (int) avgDuration;
                        int avgMinutes = (int) ((avgDuration - avgHours) * 60);

                        avgDurationText.setText(String.format(Locale.getDefault(),
                                "%dч %02dм", avgHours, avgMinutes));
                        avgQualityText.setText(String.format(Locale.getDefault(),
                                "%.1f/5", avgQuality));
                        totalRecordsText.setText(String.valueOf(totalRecords));
                        bestSleepText.setText(String.format(Locale.getDefault(),
                                "%.1f/5", bestQuality));
                    } else {
                        avgDurationText.setText("Нет данных");
                        avgQualityText.setText("Нет данных");
                        totalRecordsText.setText("0");
                        bestSleepText.setText("Нет данных");
                    }
                })
                .addOnFailureListener(e -> {
                    avgDurationText.setText("Ошибка");
                    avgQualityText.setText("Ошибка");
                    totalRecordsText.setText("0");
                    bestSleepText.setText("Ошибка");
                });
    }
}