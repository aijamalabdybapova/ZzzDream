package com.example.zzzdream;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddSleepActivity extends AppCompatActivity {

    private static final String TAG = "AddSleepActivity";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private TextView dateText, durationText, interruptionsCount;
    private Button sleepTimeButton, wakeTimeButton, minusButton, plusButton, saveButton;
    private RatingBar qualityRating;
    private TextInputEditText notesEditText;

    private Calendar sleepTime, wakeTime;
    private int interruptions = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_sleep);

        // Инициализация Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupClickListeners();
        setDefaultTimes();
    }

    private void initViews() {
        dateText = findViewById(R.id.dateText);
        sleepTimeButton = findViewById(R.id.sleepTimeButton);
        wakeTimeButton = findViewById(R.id.wakeTimeButton);
        durationText = findViewById(R.id.durationText);
        qualityRating = findViewById(R.id.qualityRating);
        interruptionsCount = findViewById(R.id.interruptionsCount);
        minusButton = findViewById(R.id.minusButton);
        plusButton = findViewById(R.id.plusButton);
        notesEditText = findViewById(R.id.notesEditText);
        saveButton = findViewById(R.id.saveButton);

        // Устанавливаем текущую дату
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        dateText.setText(dateFormat.format(new Date()));
    }

    private void setupClickListeners() {
        sleepTimeButton.setOnClickListener(v -> showTimePicker(true));
        wakeTimeButton.setOnClickListener(v -> showTimePicker(false));
        minusButton.setOnClickListener(v -> decreaseInterruptions());
        plusButton.setOnClickListener(v -> increaseInterruptions());
        saveButton.setOnClickListener(v -> saveSleepRecord());
    }

    private void setDefaultTimes() {
        sleepTime = Calendar.getInstance();
        sleepTime.set(Calendar.HOUR_OF_DAY, 22);
        sleepTime.set(Calendar.MINUTE, 30);

        wakeTime = Calendar.getInstance();
        wakeTime.set(Calendar.HOUR_OF_DAY, 7);
        wakeTime.set(Calendar.MINUTE, 0);

        updateTimeButtons();
        calculateDuration();
    }

    private void showTimePicker(boolean isSleepTime) {
        Calendar currentTime = isSleepTime ? sleepTime : wakeTime;

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    if (isSleepTime) {
                        sleepTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        sleepTime.set(Calendar.MINUTE, minute);
                    } else {
                        wakeTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        wakeTime.set(Calendar.MINUTE, minute);
                    }
                    updateTimeButtons();
                    calculateDuration();
                },
                currentTime.get(Calendar.HOUR_OF_DAY),
                currentTime.get(Calendar.MINUTE),
                true
        );

        timePicker.show();
    }

    private void updateTimeButtons() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        sleepTimeButton.setText(timeFormat.format(sleepTime.getTime()));
        wakeTimeButton.setText(timeFormat.format(wakeTime.getTime()));
    }

    private void calculateDuration() {
        long durationMillis = wakeTime.getTimeInMillis() - sleepTime.getTimeInMillis();

        // Если время пробуждения раньше времени засыпания, значит сон перешел на следующий день
        if (durationMillis < 0) {
            wakeTime.add(Calendar.DAY_OF_YEAR, 1);
            durationMillis = wakeTime.getTimeInMillis() - sleepTime.getTimeInMillis();
            wakeTime.add(Calendar.DAY_OF_YEAR, -1); // Возвращаем обратно
        }

        long hours = durationMillis / (60 * 60 * 1000);
        long minutes = (durationMillis % (60 * 60 * 1000)) / (60 * 1000);

        String durationString = String.format(Locale.getDefault(),
                "Продолжительность: %dч %02dм", hours, minutes);
        durationText.setText(durationString);
    }

    private void increaseInterruptions() {
        interruptions++;
        interruptionsCount.setText(String.valueOf(interruptions));
    }

    private void decreaseInterruptions() {
        if (interruptions > 0) {
            interruptions--;
            interruptionsCount.setText(String.valueOf(interruptions));
        }
    }

    private void saveSleepRecord() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Валидация времени
        if (wakeTime.getTimeInMillis() <= sleepTime.getTimeInMillis()) {
            Toast.makeText(this, "Время пробуждения должно быть позже времени засыпания", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoadingState(true);

        // Создаем объект с данными о сне
        Map<String, Object> sleepRecord = new HashMap<>();
        sleepRecord.put("userId", user.getUid());
        sleepRecord.put("sleepTime", sleepTime.getTime());
        sleepRecord.put("wakeTime", wakeTime.getTime());
        sleepRecord.put("duration", calculateDurationInHours());
        sleepRecord.put("quality", qualityRating.getRating());
        sleepRecord.put("interruptions", interruptions);
        sleepRecord.put("notes", notesEditText.getText().toString().trim());
        sleepRecord.put("createdAt", new Date());

        // Сохраняем в Firestore
        db.collection("sleep_records")
                .add(sleepRecord)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Sleep record saved with ID: " + documentReference.getId());
                    Toast.makeText(AddSleepActivity.this, "Запись сохранена!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error saving sleep record", e);
                    Toast.makeText(AddSleepActivity.this, "Ошибка сохранения: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    setLoadingState(false);
                });
    }

    private float calculateDurationInHours() {
        long durationMillis = wakeTime.getTimeInMillis() - sleepTime.getTimeInMillis();
        if (durationMillis < 0) {
            wakeTime.add(Calendar.DAY_OF_YEAR, 1);
            durationMillis = wakeTime.getTimeInMillis() - sleepTime.getTimeInMillis();
            wakeTime.add(Calendar.DAY_OF_YEAR, -1);
        }
        return durationMillis / (60f * 60f * 1000f);
    }

    private void setLoadingState(boolean loading) {
        saveButton.setEnabled(!loading);
        if (loading) {
            saveButton.setText("Сохранение...");
        } else {
            saveButton.setText("Сохранить запись");
        }
    }
}