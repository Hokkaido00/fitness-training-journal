package com.example.fitnessapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns; // Стандартный паттерн Android для Email
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import okhttp3.OkHttpClient;
import java.util.concurrent.TimeUnit;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText editTextName, editTextEmail, editTextPassword, editTextConfirmPassword;
    private TextInputLayout layoutName, layoutEmail, layoutPassword, layoutConfirmPassword;
    private CheckBox checkBoxTerms;
    private Button buttonRegister;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Получаем данные из предыдущего экрана (настройки профиля)
        String gender = getIntent().getStringExtra("gender");
        float weightKg = getIntent().getFloatExtra("weight_kg", 70f);
        int heightCm = getIntent().getIntExtra("height_cm", 175);
        int goal = getIntent().getIntExtra("goal", 3);
        int age = getIntent().getIntExtra("age", 25); // Если передаешь возраст

        initViews();
        setupRetrofit();

        buttonRegister.setOnClickListener(v -> {
            // Сбрасываем старые ошибки
            clearErrors();

            // Запускаем валидацию
            if (validateInputs()) {
                registerUser(gender, weightKg, heightCm, goal, age);
            }
        });
    }

    private void initViews() {
        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        checkBoxTerms = findViewById(R.id.checkBoxTerms);
        buttonRegister = findViewById(R.id.buttonRegister);

        // Получаем Layouts для показа ошибок
        layoutName = findViewById(R.id.layoutName); // Убедись, что в XML у TextInputLayout есть этот ID
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirmPassword = findViewById(R.id.layoutConfirmPassword);

        TextInputLayout layoutEmail = findViewById(R.id.layoutEmail);
        TextInputEditText editTextEmail = findViewById(R.id.editTextEmail);

        // 🔹 Навешиваем слушатель потери фокуса на Email
        editTextEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) { // Если фокус ушел с поля
                String email = editTextEmail.getText().toString().trim();
                if (!email.isEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    checkEmailAvailability(email, layoutEmail);
                } else {
                    layoutEmail.setError(null); // Сброс ошибки, если email пустой или кривой
                }
            }
        });
    }


    // 🔹 Метод проверки наличия email на сервере
    private void checkEmailAvailability(String email, TextInputLayout layout) {
        apiService.checkEmailExists(email).enqueue(new Callback<EmailCheckResponse>() {
            @Override
            public void onResponse(Call<EmailCheckResponse> call, Response<EmailCheckResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isExists()) {
                        layout.setError("❌ Этот Email уже зарегистрирован");
                    } else {
                        layout.setError(null); // Email свободен! Можно ставить галочку ✅ (опционально)
                        // layout.setHint("Email ✓");
                    }
                }
            }

            @Override
            public void onFailure(Call<EmailCheckResponse> call, Throwable t) {
                // Если сети нет, не ругаемся, пусть сервер проверит при регистрации
                Log.w("EmailCheck", "Не удалось проверить email онлайн", t);
            }
        });
    }
    private void setupRetrofit() {
        // Создаем OkHttpClient с увеличенными таймаутами
        okhttp3.OkHttpClient okHttpClient = new okhttp3.OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS) // Время на подключение
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)    // Время на чтение ответа (увеличили до 60 сек!)
                .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)   // Время на отправку запроса
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .client(okHttpClient) // Передаем наш клиент с настройками
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    // 🔹 ГЛАВНЫЙ МЕТОД ВАЛИДАЦИИ
    private boolean validateInputs() {
        boolean isValid = true;

        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();

        // 1. Проверка Имени
        if (name.isEmpty()) {
            layoutName.setError("Введите ваше имя");
            isValid = false;
        } else if (name.length() < 2) {
            layoutName.setError("Имя должно быть не менее 2 символов");
            isValid = false;
        } else {
            layoutName.setError(null);
        }

        // 2. Проверка Email (используем встроенный паттерн Android)
        if (email.isEmpty()) {
            layoutEmail.setError("Введите Email");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Введите корректный Email (например, user@example.com)");
            isValid = false;
        } else {
            layoutEmail.setError(null);
        }

        // 3. Проверка Пароля (Сложный)
        if (password.isEmpty()) {
            layoutPassword.setError("Введите пароль");
            isValid = false;
        } else if (password.length() < 8) {
            layoutPassword.setError("Минимум 8 символов");
            isValid = false;
        } else if (!containsUppercase(password)) {
            layoutPassword.setError("Нужна заглавная буква (A-Z)");
            isValid = false;
        } else if (!containsDigit(password)) {
            layoutPassword.setError("Нужна цифра (0-9)");
            isValid = false;
        } else if (!containsSpecialChar(password)) {
            layoutPassword.setError("Нужен спецсимвол (!@#$%^&*)");
            isValid = false;
        } else {
            layoutPassword.setError(null);
        }

        // 4. Проверка Подтверждения пароля
        if (confirmPassword.isEmpty()) {
            layoutConfirmPassword.setError("Подтвердите пароль");
            isValid = false;
        } else if (!confirmPassword.equals(password)) {
            layoutConfirmPassword.setError("Пароли не совпадают");
            isValid = false;
        } else {
            layoutConfirmPassword.setError(null);
        }

        // 5. Чекбокс согласия
        if (!checkBoxTerms.isChecked()) {
            Toast.makeText(this, "Необходимо принять условия использования", Toast.LENGTH_LONG).show();
            isValid = false;
        }

        return isValid;
    }

    private void clearErrors() {
        layoutName.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirmPassword.setError(null);
    }

    // 🔹 Вспомогательные методы проверки пароля
    private boolean containsUppercase(String s) {
        for (char c : s.toCharArray()) {
            if (Character.isUpperCase(c)) return true;
        }
        return false;
    }

    private boolean containsDigit(String s) {
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) return true;
        }
        return false;
    }

    private boolean containsSpecialChar(String s) {
        String specialChars = "!@#$%^&*()-_=+[]{}|;:,.<>?";
        for (char c : s.toCharArray()) {
            if (specialChars.indexOf(c) != -1) return true;
        }
        return false;
    }

    private void registerUser(String gender, float weightKg, int heightCm, int goal, int age) {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();


        buttonRegister.setEnabled(false);
        buttonRegister.setText("Регистрация...");

        RegisterRequest request = new RegisterRequest(name, email, password, gender, weightKg, heightCm, goal);


        apiService.register(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                buttonRegister.setEnabled(true);
                buttonRegister.setText("Зарегистрироваться");


                if (response.isSuccessful() && response.body() != null) {
                    Long userId = response.body().getUserId();
                    if (userId == null) {
                        layoutEmail.setError("Такой Email уже зарегистрирован");
                        return;
                    }


                    SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
                    prefs.edit()
                            .putLong("user_id", userId)
                            .putString("gender", gender)
                            .putFloat("weight_kg", weightKg)
                            .putInt("height_cm", heightCm)
                            .putInt("goal", goal)
                            .putInt("age", age)
                            .putString("role", "user")
                            .apply();



                    Intent intent = new Intent(RegisterActivity.this, VerificationPendingActivity.class);
                    intent.putExtra("user_id", userId);
                    intent.putExtra("email", editTextEmail.getText().toString().trim());
                    startActivity(intent);


                    finish();

                    Toast.makeText(RegisterActivity.this, "Письмо отправлено! Проверьте почту.", Toast.LENGTH_LONG).show();

                } else {
                    String errorMsg = "Ошибка регистрации";
                    if (response.code() == 400 || response.code() == 409) {
                        layoutEmail.setError("Этот Email уже занят");
                    } else {
                        Toast.makeText(RegisterActivity.this, errorMsg + ": " + response.code(), Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                buttonRegister.setEnabled(true);
                buttonRegister.setText("Зарегистрироваться");




                String msg = "Нет связи с сервером";
                if (t.getMessage() != null) {
                    if (t.getMessage().contains("timeout")) {
                        msg = "Сервер не отвечает (Timeout). Проверь IP адрес (10.0.2.2?) и фаервол.";
                    } else if (t.getMessage().contains("Connection refused")) {
                        msg = "Соединение отклонено. Сервер запущен? Порт 8080 открыт?";
                    }
                }

                Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    public void goToLogin(android.view.View view) {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}