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
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView userNameText, userEmailText, sleepGoalText, memberSinceText;
    private Button logoutButton, editProfileButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews(view);
        setupClickListeners();
        loadUserData();

        return view;
    }

    private void initViews(View view) {
        userNameText = view.findViewById(R.id.userNameText);
        userEmailText = view.findViewById(R.id.userEmailText);
        sleepGoalText = view.findViewById(R.id.sleepGoalText);
        memberSinceText = view.findViewById(R.id.memberSinceText);
        logoutButton = view.findViewById(R.id.logoutButton);
        editProfileButton = view.findViewById(R.id.editProfileButton);
    }

    private void setupClickListeners() {
        logoutButton.setOnClickListener(v -> logoutUser());
        editProfileButton.setOnClickListener(v -> editProfile());
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            userEmailText.setText(user.getEmail());

            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            String lastName = documentSnapshot.getString("lastName");
                            Long sleepGoal = documentSnapshot.getLong("sleepGoal");
                            Long createdAt = documentSnapshot.getLong("createdAt");

                            if (name != null && lastName != null) {
                                userNameText.setText(name + " " + lastName);
                            } else {
                                userNameText.setText("Пользователь");
                            }

                            if (sleepGoal != null) {
                                sleepGoalText.setText(sleepGoal + " часов");
                            } else {
                                sleepGoalText.setText("8 часов (по умолчанию)");
                            }

                            if (createdAt != null) {
                                java.text.SimpleDateFormat dateFormat =
                                        new java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault());
                                String date = dateFormat.format(new java.util.Date(createdAt));
                                memberSinceText.setText("Участник с " + date);
                            }
                        }
                    });
        }
    }

    private void logoutUser() {
        mAuth.signOut();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        startActivity(intent);
        getActivity().finish();
    }

    private void editProfile() {
        // Временная заглушка - позже реализуем редактирование профиля
        android.widget.Toast.makeText(getContext(), "Редактирование профиля скоро будет доступно",
                android.widget.Toast.LENGTH_SHORT).show();
    }
}