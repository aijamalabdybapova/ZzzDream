package com.example.zzzdream;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class DiaryFragment extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private RecyclerView recyclerView;
    private TextView emptyText;
    private SleepAdapter adapter;
    private List<SleepRecord> sleepRecords;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_diary, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews(view);
        setupRecyclerView();
        loadSleepRecords();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.sleepRecyclerView);
        emptyText = view.findViewById(R.id.emptyText);
    }

    private void setupRecyclerView() {
        sleepRecords = new ArrayList<>();
        adapter = new SleepAdapter(sleepRecords);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Добавлен обработчик клика по элементам
        adapter.setOnItemClickListener(record -> {
            // Показываем детали записи (можно реализовать позже)
            android.widget.Toast.makeText(getContext(),
                    "Детали записи от " + new java.text.SimpleDateFormat("dd.MM.yyyy",
                            java.util.Locale.getDefault()).format(record.getCreatedAt()),
                    android.widget.Toast.LENGTH_SHORT).show();
        });
    }

    private void loadSleepRecords() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        db.collection("sleep_records")
                .whereEqualTo("userId", user.getUid())
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    sleepRecords.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        SleepRecord record = document.toObject(SleepRecord.class);
                        record.setId(document.getId());
                        sleepRecords.add(record);
                    }

                    adapter.notifyDataSetChanged();

                    if (sleepRecords.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        emptyText.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    emptyText.setText("Ошибка загрузки данных");
                    emptyText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                });
    }
}