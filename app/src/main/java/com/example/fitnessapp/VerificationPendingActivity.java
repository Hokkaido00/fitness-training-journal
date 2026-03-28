package com.example.fitnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerificationPendingActivity extends AppCompatActivity {

    private long currentUserId;
    private String userEmail;
    private ApiService apiService;


    private Button btnConfirmed;
    private TextView btnResend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_verification_pending);


        setupRetrofit();


        currentUserId = getIntent().getLongExtra("user_id", -1);
        userEmail = getIntent().getStringExtra("email");


        btnResend = findViewById(R.id.btnResend);
        btnConfirmed = findViewById(R.id.btnConfirmed);


        if (btnConfirmed == null) {
            Toast.makeText(this, "Ошибка: Кнопка не найдена в XML!", Toast.LENGTH_LONG).show();
            return;
        }

        btnConfirmed.setOnClickListener(v -> checkActivationAndProceed());

        if (btnResend != null) {
            btnResend.setOnClickListener(v -> resendVerificationEmail());
        }
    }

    private void setupRetrofit() {
        retrofit2.Retrofit retrofit = new retrofit2.Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(retrofit2.converter.scalars.ScalarsConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }

    private void checkActivationAndProceed() {
        if (currentUserId == -1) {
            Toast.makeText(this, "Ошибка: ID пользователя не найден", Toast.LENGTH_SHORT).show();
            return;
        }


        btnConfirmed.setEnabled(false);
        btnConfirmed.setText("Проверка...");

        apiService.checkActivation(currentUserId).enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                btnConfirmed.setEnabled(true);
                btnConfirmed.setText("Я уже подтвердил почту");

                if (response.isSuccessful()) {
                    Toast.makeText(VerificationPendingActivity.this, "✅ Подтверждение успешно!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(VerificationPendingActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else if (response.code() == 403) {
                    Toast.makeText(VerificationPendingActivity.this, "⚠️ Сначала подтвердите почту!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(VerificationPendingActivity.this, "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<String> call, Throwable t) {
                btnConfirmed.setEnabled(true);
                btnConfirmed.setText("Я уже подтвердил почту");
                Toast.makeText(VerificationPendingActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendVerificationEmail() {
        Toast.makeText(this, "Повторная отправка...", Toast.LENGTH_SHORT).show();
    }
}