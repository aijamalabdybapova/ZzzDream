package com.example.zzzdream;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeFragment extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView welcomeText, lastSleepText, goalText;
    private Button addSleepButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews(view);
        setupClickListeners();
        loadUserData();
        loadLastSleepRecord();

        return view;
    }

    private void initViews(View view) {
        welcomeText = view.findViewById(R.id.welcomeText);
        lastSleepText = view.findViewById(R.id.lastSleepText);
        goalText = view.findViewById(R.id.goalText);
        addSleepButton = view.findViewById(R.id.addSleepButton);
    }

    private void setupClickListeners() {
        addSleepButton.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddSleepActivity.class);
            startActivity(intent);
        });
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            String lastName = documentSnapshot.getString("lastName");
                            Long sleepGoal = documentSnapshot.getLong("sleepGoal");

                            if (name != null && lastName != null) {
                                welcomeText.setText("Добро пожаловать, " + name + " " + lastName + "!");
                            }

                            if (sleepGoal != null) {
                                goalText.setText("Цель сна: " + sleepGoal + " часов");
                            }
                        }
                    });
        }
    }

    private void loadLastSleepRecord() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        db.collection("sleep_records")
                .whereEqualTo("userId", user.getUid())
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                        Double duration = document.getDouble("duration");
                        Double quality = document.getDouble("quality");

                        if (duration != null && quality != null) {
                            int hours = (int) duration.floatValue();
                            int minutes = (int) ((duration - hours) * 60);
                            lastSleepText.setText(String.format("Последний сон: %dч %02dм (%.1f/5)",
                                    hours, minutes, quality));
                        }
                    } else {
                        lastSleepText.setText("У вас еще нет записей о сне");
                    }
                });
    }
}