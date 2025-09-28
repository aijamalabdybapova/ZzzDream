package com.example.zzzdream;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText nameEditText, lastNameEditText, emailEditText, phoneEditText,
            passwordEditText, confirmPasswordEditText;
    private TextInputLayout nameLayout, lastNameLayout, emailLayout, phoneLayout,
            passwordLayout, confirmPasswordLayout;
    private Button registerButton;
    private TextView loginLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Инициализация Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        // Находим все EditText
        nameEditText = findViewById(R.id.nameEditText);
        lastNameEditText = findViewById(R.id.lastNameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);

        // Находим все TextInputLayout
        nameLayout = findViewById(R.id.nameLayout);
        lastNameLayout = findViewById(R.id.lastNameLayout);
        emailLayout = findViewById(R.id.emailLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        confirmPasswordLayout = findViewById(R.id.confirmPasswordLayout);

        // Кнопки и ссылки
        registerButton = findViewById(R.id.registerButton);
        loginLink = findViewById(R.id.loginLink);
    }

    private void setupClickListeners() {
        registerButton.setOnClickListener(v -> registerUser());
        loginLink.setOnClickListener(v -> goToLogin());
    }

    private void registerUser() {
        // Получаем данные из полей
        String name = nameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        // Валидация данных
        if (validateInput(name, lastName, email, phone, password, confirmPassword)) {
            setLoadingState(true);

            // Создаем пользователя в Firebase Auth
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // Регистрация в Auth успешна
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();

                            // Сохраняем дополнительные данные в Firestore
                            saveUserDataToFirestore(user.getUid(), name, lastName, email, phone);

                        } else {
                            // Ошибка регистрации
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            showMessage("Ошибка регистрации: " + getErrorMessage(task.getException()));
                            setLoadingState(false);
                        }
                    });
        }
    }

    private void saveUserDataToFirestore(String userId, String name, String lastName, String email, String phone) {
        // Создаем объект с данными пользователя
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("lastName", lastName);
        user.put("email", email);
        user.put("phone", phone);
        user.put("createdAt", System.currentTimeMillis());
        user.put("sleepGoal", 8); // Цель по умолчанию - 8 часов

        // Сохраняем в Firestore
        db.collection("users").document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User data saved to Firestore");
                    showMessage("Регистрация успешна!");
                    startMainActivity();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error saving user data", e);
                    showMessage("Ошибка сохранения данных. Попробуйте снова.");
                    setLoadingState(false);
                });
    }

    private boolean validateInput(String name, String lastName, String email, String phone,
                                  String password, String confirmPassword) {
        boolean isValid = true;

        // Валидация имени
        if (name.isEmpty()) {
            nameLayout.setError("Введите имя");
            isValid = false;
        } else if (name.length() < 2) {
            nameLayout.setError("Имя должно быть не менее 2 символов");
            isValid = false;
        } else {
            nameLayout.setError(null);
        }

        // Валидация фамилии
        if (lastName.isEmpty()) {
            lastNameLayout.setError("Введите фамилию");
            isValid = false;
        } else if (lastName.length() < 2) {
            lastNameLayout.setError("Фамилия должна быть не менее 2 символов");
            isValid = false;
        } else {
            lastNameLayout.setError(null);
        }

        // Валидация email
        if (email.isEmpty()) {
            emailLayout.setError("Введите email");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Введите корректный email");
            isValid = false;
        } else {
            emailLayout.setError(null);
        }

        // Валидация телефона
        if (phone.isEmpty()) {
            phoneLayout.setError("Введите телефон");
            isValid = false;
        } else if (!isValidPhone(phone)) {
            phoneLayout.setError("Введите корректный телефон");
            isValid = false;
        } else {
            phoneLayout.setError(null);
        }

        // Валидация пароля
        if (password.isEmpty()) {
            passwordLayout.setError("Введите пароль");
            isValid = false;
        } else if (password.length() < 6) {
            passwordLayout.setError("Пароль должен быть не менее 6 символов");
            isValid = false;
        } else {
            passwordLayout.setError(null);
        }

        // Валидация подтверждения пароля
        if (confirmPassword.isEmpty()) {
            confirmPasswordLayout.setError("Подтвердите пароль");
            isValid = false;
        } else if (!confirmPassword.equals(password)) {
            confirmPasswordLayout.setError("Пароли не совпадают");
            isValid = false;
        } else {
            confirmPasswordLayout.setError(null);
        }

        return isValid;
    }

    private boolean isValidPhone(String phone) {
        // Простая валидация телефона (можно улучшить)
        String phonePattern = "^[+]?[0-9]{10,13}$";
        return phone.matches(phonePattern);
    }

    private String getErrorMessage(Exception exception) {
        if (exception == null) return "Неизвестная ошибка";

        String errorMessage = exception.getMessage();
        if (errorMessage.contains("EMAIL_EXISTS")) {
            return "Этот email уже зарегистрирован";
        } else if (errorMessage.contains("INVALID_EMAIL")) {
            return "Неверный формат email";
        } else if (errorMessage.contains("WEAK_PASSWORD")) {
            return "Пароль слишком слабый";
        } else if (errorMessage.contains("NETWORK_ERROR")) {
            return "Проблемы с интернет-соединением";
        } else {
            return errorMessage;
        }
    }

    private void setLoadingState(boolean loading) {
        registerButton.setEnabled(!loading);
        if (loading) {
            registerButton.setText("Регистрация...");
        } else {
            registerButton.setText("Зарегистрироваться");
        }
    }

    private void showMessage(String message) {
        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
    }

    private void startMainActivity() {
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void goToLogin() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}