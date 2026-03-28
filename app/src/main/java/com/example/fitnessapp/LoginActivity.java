package com.example.fitnessapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.User;
import com.google.android.material.textfield.TextInputEditText;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText editTextEmail, editTextPassword;
    private Button buttonLogin;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ❌ МЫ УДАЛИЛИ ПРОВЕРКУ user_id ЗДЕСЬ!
        // Теперь форма входа всегда будет отображаться.

        setContentView(R.layout.activity_login);
        initViews();
        setupRetrofit();

        editTextEmail.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);

        buttonLogin.setOnClickListener(v -> loginUser());
    }

    private void initViews() {
        editTextEmail = findViewById(R.id.editTextLoginEmail);
        editTextPassword = findViewById(R.id.editTextLoginPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
    }

    private void setupRetrofit() {
        // 1. Создаем клиент с ТАЙМАУТОМ 60 СЕКУНД (вместо стандартных 10)
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .build();

        // 2. Используем этот клиент при создании Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .client(client) // <--- ВАЖНО: подключаем наш клиент
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните email и пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest request = new LoginRequest(email, password);

        apiService.login(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Long userIdObj = response.body().getUserId();
                    if (userIdObj == null) {
                        Toast.makeText(LoginActivity.this, "Ошибка сервера: не получен ID", Toast.LENGTH_LONG).show();
                        return;
                    }
                    long userId = userIdObj;

                    SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
                    prefs.edit()
                            .putLong("user_id", userId)
                            .putString("email", email)
                            .putString("role", "user")

                            .putString("gender", prefs.getString("gender", "male"))
                            .putFloat("weight_kg", prefs.getFloat("weight_kg", 70f))
                            .putInt("height_cm", prefs.getInt("height_cm", 175))
                            .putInt("goal", prefs.getInt("goal", 3))
                            .putInt("age", prefs.getInt("age", 25))
                            .apply();


                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    String errorMsg = "Ошибка: " +
                            (response.code() == 401 ? "Неверный email или пароль" : response.code());
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Нет связи с сервером", Toast.LENGTH_LONG).show();
                Log.e("Login", "Network error", t);
            }
        });
    }

    private void loadUserDataAndGoToMain(long userId) {


        Log.d("Login", "✅ Вход успешен. Переходим на главный экран без доп. загрузки.");

        // Сразу переходим на главный экран
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    public void goToRegister(android.view.View view) {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
}