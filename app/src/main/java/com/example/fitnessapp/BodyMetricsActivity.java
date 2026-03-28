package com.example.fitnessapp;



import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BodyMetricsActivity extends AppCompatActivity {

    private EditText editTextWeight, editTextHeight;
    private Button buttonContinue;
    private String gender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_body_metrics);

        // Получаем пол из предыдущего экрана
        gender = getIntent().getStringExtra("gender");
        if (gender == null) {
            Toast.makeText(this, "Ошибка: пол не выбран", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        editTextWeight = findViewById(R.id.editTextWeight);
        editTextHeight = findViewById(R.id.editTextHeight);
        buttonContinue = findViewById(R.id.buttonContinue);
    }

    private void setupListeners() {
        buttonContinue.setOnClickListener(v -> {
            String weightStr = editTextWeight.getText().toString().trim();
            String heightStr = editTextHeight.getText().toString().trim();

            if (weightStr.isEmpty() || heightStr.isEmpty()) {
                Toast.makeText(this, "Заполните вес и рост", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                float weight = Float.parseFloat(weightStr);
                int height = Integer.parseInt(heightStr);

                if (weight <= 0 || height <= 0) {
                    Toast.makeText(this, "Вес и рост должны быть положительными", Toast.LENGTH_SHORT).show();
                    return;
                }

                // В BodyMetricsActivity.java, в обработчике кнопки:
                Intent intent = new Intent(this, GoalActivity.class);
                intent.putExtra("gender", gender);
                intent.putExtra("weight_kg", weight);
                intent.putExtra("height_cm", height);
                startActivity(intent);

                finish();


            } catch (NumberFormatException e) {
                Toast.makeText(this, "Введите корректные числа", Toast.LENGTH_SHORT).show();
            }
        });

    }
}