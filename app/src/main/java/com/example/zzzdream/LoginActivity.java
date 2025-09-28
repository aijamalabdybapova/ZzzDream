package com.example.zzzdream;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private FirebaseAuth mAuth;
    private EditText emailEditText, passwordEditText;
    private TextInputLayout emailLayout, passwordLayout;
    private Button loginButton, registerButton;
    private TextView registerLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Инициализация Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Проверяем, не авторизован ли пользователь
        checkCurrentUser();

        initViews();
        setupClickListeners();
    }

    private void checkCurrentUser() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // Пользователь уже авторизован, переходим на главный экран
            Log.d(TAG, "User already signed in: " + currentUser.getEmail());
            startMainActivity();
        }
    }

    private void initViews() {
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        registerLink = findViewById(R.id.registerLink);
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> loginUser());
        registerButton.setOnClickListener(v -> goToRegister());
        registerLink.setOnClickListener(v -> goToRegister());
    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (validateInput(email, password)) {
            setButtonsEnabled(false);
            loginButton.setText("Вход...");

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // Вход успешен
                            Log.d(TAG, "signInWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            showMessage("Добро пожаловать!");
                            startMainActivity();
                        } else {
                            // Ошибка входа
                            Log.w(TAG, "signInWithEmail:failure", task.getException());
                            showMessage("Ошибка входа: " + getErrorMessage(task.getException()));
                            setButtonsEnabled(true);
                            loginButton.setText("Войти");
                        }
                    });
        }
    }

    private boolean validateInput(String email, String password) {
        boolean isValid = true;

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

        return isValid;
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
        } else if (errorMessage.contains("USER_NOT_FOUND") || errorMessage.contains("INVALID_PASSWORD")) {
            return "Неверный email или пароль";
        } else if (errorMessage.contains("NETWORK_ERROR")) {
            return "Проблемы с интернет-соединением";
        } else {
            return errorMessage;
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        registerLink.setEnabled(enabled);
    }

    private void showMessage(String message) {
        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
    }

    private void startMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void goToRegister() {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Сброс состояния кнопок при возвращении на экран
        setButtonsEnabled(true);
        loginButton.setText("Войти");
    }
}